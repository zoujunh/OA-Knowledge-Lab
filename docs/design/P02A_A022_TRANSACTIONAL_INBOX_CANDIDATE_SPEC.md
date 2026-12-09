# P02a / A-02.2｜Transactional Inbox 候选技术规范（第 64 张辅助表与 11 步契约）

- **状态**：CANDIDATE FOR OWNER APPROVAL（本轮不修改冻结 SQL，不执行 DDL）
- **适用范围**：MySQL 驻留异步接收效果（`B-08` DB 派生索引状态更新及 A-02.2 共享事务控制面验证）；跨持久资源外部副作用仍按方案 C 保持关闭。

---

## 1. 物理统计口径与版本关系声明

- **历史冻结基线保留**：`DB-00`～`DB-05` + `FK-01`～`FK-03`（56 张领域表 + 7 张原始辅助表 = **63 张表**，129 条 FK）保持原样与固定 Blob，**不改写已有 9 份迁移文件**。
- **候选扩展口径**：若负责人批准本方案，将通过新增独立增量迁移 `DB-06__receiver_inbox.sql` 引入第 64 张表 `transactional_inbox`（属于**技术辅助表**，非领域业务表）：
  - 新物理总数：**56 张领域表 + 8 张辅助表 = 64 张表**。
  - 新增显式键：**+3**（1 PK + 1 UK + 2 KEY = 4 显式键条目？精确统计：1 PK + 1 UK + 2 KEY = **+4** 显式键条目，总计 `173 -> 177`）。
  - 新增 CHECK：**+4**（总计 `220 -> 224`）。
  - 新增 FK：**0**（接收账本与发送端 `transactional_outbox` 解耦，避免跨端锁耦合与历史保留冲突）。
  - 新增 STORED 生成列：**0**（维持 `4`）。

---

## 2. 候选 DDL（`DB-06__receiver_inbox.sql` 草案）

```sql
CREATE TABLE `transactional_inbox` (
  `inbox_entry_id` VARCHAR(128) NOT NULL,
  `consumer_scope` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `event_key` VARCHAR(128) NOT NULL,
  `event_type` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `aggregate_ref` VARCHAR(128) NOT NULL,
  `immutable_event_ref` VARCHAR(128) NOT NULL,
  `aggregate_generation` BIGINT UNSIGNED NULL DEFAULT NULL,
  `payload_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `envelope_schema` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `disposition` VARCHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `effect_ref` VARCHAR(128) NULL DEFAULT NULL,
  `received_at` DATETIME(6) NOT NULL,
  `completed_at` DATETIME(6) NOT NULL,
  PRIMARY KEY (`inbox_entry_id`),
  UNIQUE KEY uk_1 (`consumer_scope`, `event_key`),
  KEY ix_1 (`aggregate_ref`, `aggregate_generation`),
  KEY ix_2 (`completed_at`),
  CONSTRAINT ck_64_1 CHECK (aggregate_generation <= 9007199254740991),
  CONSTRAINT ck_64_2 CHECK (envelope_schema = 'oa-outbox-event/v1'),
  CONSTRAINT ck_64_3 CHECK (disposition IN ('applied','stale')),
  CONSTRAINT ck_64_4 CHECK ((disposition <> 'applied') OR (effect_ref IS NOT NULL))
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;
```

### 关键设计说明
1. **逻辑唯一键候选 `(consumer_scope, event_key)`**：
   - 将不同消费者域（如 `b08.search_index_cleanup` 与 `a022.synthetic_receiver`）严格隔离，同一事件键在不同作用域互不阻塞；同一作用域内通过唯一索引强制至多一次语义。
   - 该键在负责人正式批准前**仅作设计候选**。
2. **禁止挪用既有表语义**：不借用 `idempotency_record`、`idempotency_attempt`、`audit_event`、`publication_event` 或 `transactional_outbox`。
3. **最小权限矩阵**：
   - 运行接收角色（如 `oa_a022_runtime`）：`SELECT, INSERT` ON `transactional_inbox`（终态只追加，不授予 `UPDATE`、`DELETE`、`ALTER`、`DROP`）。
   - 只读鉴证角色（`observer`）：`SELECT` ON `transactional_inbox`。
4. **保留与清理策略**：`transactional_inbox` 行在保留期内不可删除；归档清理仅允许在超过批准保留窗口（如 >= 30 天）且对应 `Outbox` 已终态归档后，由独立受控维护窗口执行（需另行审批，A-02.2 不启用自动清理）。

---

## 3. 接收端 11 步事务与恢复契约（Task D）

接收端必须在**单一 MySQL 事务**（`REPEATABLE-READ`、`FOREIGN_KEY_CHECKS=1`）内执行以下步骤：

1. **校验信封与完整身份**：调用 `OutboxEvent.verifyPayload(payload, payloadHash, key, type, aggregateRef, generation)`，提取并校验 `immutableEventRef` 与 `envelope_schema = 'oa-outbox-event/v1'`；格式非法直接拒绝。
2. **独立复算载荷摘要**：对接收字节独立计算 `SHA-256`，与 `Lease.payloadHash` 比对；不匹配拒绝。
3. **竞争收件记录**：在事务内执行 `SELECT ... FROM transactional_inbox WHERE consumer_scope=? AND event_key=? FOR UPDATE`（若不存在，则在步骤 8 执行 `INSERT` 并在并发撞键 `errno=1062` 时立即**回滚并重启事务读回终态**，或在同一事务预检后提交）。
4. **读取已存在持久终态**：若 `(consumer_scope, event_key)` 已存在持久行，进入步骤 5 冲突校验。
5. **同键不同身份或载荷冲突处理**：
   - 若已存行与当前事件的 `event_type`、`aggregate_ref`、`immutable_event_ref`、`aggregate_generation`、`payload_hash`、`envelope_schema` **完全一致**：
     - 若已存 `disposition = 'applied'` -> 返回 `DUPLICATE`（零二次效果，即使当前聚合代次已前进）。
     - 若已存 `disposition = 'stale'` -> 返回 `STALE`（零效果）。
   - 若上述任一字段不一致 -> **严禁覆盖或执行效果**；必须抛出专用脱敏冲突异常 / 返回专用冲突信号。
   - **待批准枚举事项（WP-03 / OutboxDelivery）**：现有 `OutboxDelivery.Acknowledgement` 仅含 `{APPLIED, DUPLICATE, STALE, RETRY}`，不含冲突类别。候选方案：**新增 `CONFLICT`（对应发送端写 `DEAD_LETTER` 并记录脱敏冲突原因），或由接收端抛出专用受检异常使 `OutboxDelivery` 直接转入 `DEAD_LETTER`**——须负责人明确批准其一。
6. **锁内核对实际权威代次**：按 `LockPlan` 顺序对权威代次实体（如 `topic_generation` / `search_index_generation` 或授权隔离夹具实体）执行 `SELECT ... FOR UPDATE`（current-read）。
   - **旧代次（`event.generation < authoritative_generation`）**：不执行效果；写入 `transactional_inbox(disposition='stale', effect_ref=NULL)`（或直接返回 `STALE`，待负责人确认是否持久化 stale 落盘），提交并返回 `STALE`。
   - **未来代次（`event.generation > authoritative_generation`）**：不执行效果、不写入终态；回滚并返回 `RETRY`（或按策略拒绝）。
7. **同事务执行业务效果**：在接收端同一 MySQL 事务内写入 DB 业务/派生效果（如更新 `search_index_generation` 状态或隔离测试实体状态），记录 `effect_ref`。
8. **持久化收件结果**：`INSERT INTO transactional_inbox (..., disposition='applied', effect_ref=...)`；若遇并发 `1062` 唯一键冲突，整笔回滚业务效果并在新事务中按步骤 3–5 权威读回。
9. **真实提交后返回回执**：仅在 `connection.commit()` 成功返回后，才向 `OutboxDelivery` 返回 `APPLIED`。
10. **提交结果未知（`TransactionOutcomeUnknown` / `TransactionCommittedCloseFailure`）**：严禁按失败重试覆盖；必须通过新建立并经身份门禁校验的连接对 `(consumer_scope, event_key)` 与完整身份元组执行权威读回：若已存在匹配终态则返回对应 `DUPLICATE`/`STALE`，仅在确认无终态且旧事务已结束时才允许重新竞争。
11. **发送端未收到回执后重投**：发送端租约过期后再次投递同一 `Lease`，接收端经步骤 3–5 命中已提交行并返回 `DUPLICATE`，`OutboxDelivery.finish` 推进发送侧至 `DELIVERED`，不产生重复效果。
