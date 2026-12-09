# P02a / A-02.2｜RACE-15-D 完整领域夹具与依赖闭环设计

- **依据**：WP-08 V0.2 §4.3（`RACE-15-D`）、WP-07 V0.3-R2 §4.5 & §5.3、PR #13 `A022MysqlRuntimeTest` 已有交错证据
- **状态**：DESIGN CANDIDATE（Not Run）

---

## 1. 已有实测基线与剩余缺口

- **已证明（PR #13 `3b3b794`）**：`T_old` 持 `idempotency_record` 行锁并写入合成业务、`audit_event`、`transactional_outbox`（未提交）；`T_recovery` 真实锁等待；故障注入后 `T_old` 回滚；独立读回确认未提交行不可见；`T_recovery` 接管并创建唯一后继 Attempt，拒绝迟到 `T_old`。
- **剩余缺口（WP-08 §4.3）**：
  1. 完整领域 `Guard` 与 `LockPlan` 锁序：`Record(0) -> Attempt(5) -> PolicyGuard(10) -> TopicGeneration(100) -> SearchIndexGeneration(110) -> PublicationEvent(120,10) -> AuditEvent(120,20) -> transactional_outbox`。
  2. 适用 `publication_event` 写入与回滚零残留验证。
  3. 接收端 `transactional_inbox` 持久化效果去重验证（首次 `APPLIED` + 故障/重投 `DUPLICATE` + 无重复效果）。

---

## 2. 上游领域依赖分析（不降低验收条件）

`publication_event` 与 `topic_generation` 的生产业务写入属于 `B-07`（API-07），而 `B-07` 依赖 `A-02.2`、`A-03.2`、`A-05.2`、`B-01`～`B-06` 等能力。若要求 `A-02.2` 等待 `B-07` 生产接口，将产生循环依赖。

依据 **WP-07 V0.3-R2 §4.5**（*"若需候选/旧发布形状，使用明确授权的隔离 fixture 预置合规根/Entry/Ref 和代次关系，走同一约束/校验，不经 B-07 正式接口发布"*）：
1. **A-02.2 可直接完成全部 `RACE-15-D` 断言**：在隔离 Lab schema 中通过测试夹具预置合规上游父行，使用生产 `LockPlan`、`ControlPlane`、`JdbcControlStore`、`OutboxDelivery` 与 `TransactionalInbox` 验证完整锁序、`publication_event` 同事务原子性/回滚与接收端去重，**不提前开放 `API-07` 或任何正式发布写入口**。
2. **不调整 WP-07 依赖顺序**：`B-07` 集成验收仍按 WP-07 §8.1 在所有前置任务完成后执行。

---

## 3. 最小合规真实夹具设计

### 3.1 所需已有表与预置父行（全 `FOREIGN_KEY_CHECKS=1`）
- **预置父行**（使用合成标识 `race15d-*`，不含 Gold/真实数据）：
  1. `experiment_principal`（合成主体 `race15d-principal`）
  2. `policy_guard` + `policy_version` + `access_scope`（合成策略根与 Guard）
  3. `topic_generation`（`topic_key='race15d-topic'`, `source_epoch=1`, `publication_generation=1`, `availability_state='available'`）
  4. `wiki_page` + `model_artifact` + `wiki_build`（`workflow_status='ready'`）
  5. `search_index_generation`（`status='ready'`，作为 `B-08` 接收端 DB 效果目标）
- **事务写与恢复参与表**：
  - `idempotency_record`、`idempotency_attempt`、`topic_generation`（代次更新或锁读）、`publication_event`、`audit_event`、`transactional_outbox`、`transactional_inbox`、`search_index_generation`。

### 3.2 四方连接与锁等待取证
- **连接 1（`T_old`）**：`oa_a022_runtime`（经 `LabIdentityGuard` / `LabVerifiedConnections` 核验）。
- **连接 2（`T_recovery`）**：独立连接池/物理连接，`oa_a022_runtime`。
- **连接 3（`Observer O`）**：只读 `oa_a022_observer`（或具备 `PROCESS`/`SELECT ON performance_schema.data_lock_waits` 权限的专用诊断只读视图/会话），**通过查询 `performance_schema.data_lock_waits` 与 `information_schema.INNODB_TRX` 证明真实行锁等待，严禁用 `sleep` 替代**。
- **连接 4（`Readback V`）**：独立 `oa_a022_observer` 只读连接，在 `REPEATABLE-READ` 下独立读回已提交态，证明未提交行不可见及回滚后零残留。

### 3.3 精确故障注入点与通过断言
1. **`T_old` 执行并持锁未提交**：按 `LockPlan` 锁定 `Record -> Attempt -> PolicyGuard -> TopicGeneration -> SearchIndexGeneration`，写入 `publication_event`、`audit_event`、`transactional_outbox`，在 `commit()` 前通过受控测试钩子停顿并等待 `Observer O` 观测到 `T_recovery` 真实阻塞在 `idempotency_record` 行锁上。
2. **故障触发与真实回滚**：向 `T_old` 注入故障使其执行 `ROLLBACK`；`Observer O` 确认 `T_old` 事务结束且锁已释放；`Readback V` 确认 `publication_event`、`audit_event`、`transactional_outbox` 均 **0 行增量**。
3. **恢复接管与唯一后继**：`T_recovery` 获得 `Record` 锁并按 `Record -> Attempt` current-read 后，标记旧 Attempt `abandoned`、创建唯一后继 Attempt `processing` 并完成提交（写 `publication_event`、`audit_event`、`transactional_outbox`）；迟到 `T_old` 再次尝试写/提交被 `current_attempt_id` 门禁拒绝（no-op）。
4. **接收端去重闭环**：`OutboxDelivery` 领租约投递至 `TransactionalInbox`，首次返回 `APPLIED`（`transactional_inbox` 落盘 1 条 `applied`，`search_index_generation` 更新 1 次）；模拟回执丢失后重投同一 `Lease`，接收端返回 `DUPLICATE`，`search_index_generation` 无第二次变更，发送端 `transactional_outbox` 推进为 `delivered`。
5. **证据留存与清理**：测试使用独立 `race15d-*` 前缀标识，保留测试日志与脱敏 ID 清单，不污染主库/A-02.1 三个受保护 schema。
