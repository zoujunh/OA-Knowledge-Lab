# P02a / A-02.2｜共享事务持久化控制面

[Codex Plus/后端实施] [P02a / A-02] [847472c68d13cc7cbfbaa83faa04ed7a42de7ec6]

实施分支 `p02/implementation-20261208`，起始本地和远端 HEAD `847472c68d13cc7cbfbaa83faa04ed7a42de7ec6`。 [WP-07](https://github.com/zoujunh/OA-Knowledge-Lab/blob/847472c68d13cc7cbfbaa83faa04ed7a42de7ec6/docs/tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md) Blob `d54794c97ce5a046177bc6f4935b43ba41e987b1` · [WP-02](https://github.com/zoujunh/OA-Knowledge-Lab/blob/847472c68d13cc7cbfbaa83faa04ed7a42de7ec6/docs/design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md) Blob `bfa8df926049c0146d8f0604d67476902b39224f` · [WP-03](https://github.com/zoujunh/OA-Knowledge-Lab/blob/847472c68d13cc7cbfbaa83faa04ed7a42de7ec6/docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md) Blob `f42f5145b060c39a04414992c9c740335014b8e8` · [P01-02 V0.2.7](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md) 冻结 Commit `0bc14643f50d946971715ecdc9349a59d7d65605`。

代码提交 `782a0177f5645bf5ef528f043ef9abf52986032e`。新增文件全部位于后端 `persistence/` 源码和测试目录，没有改变 POM、A-01 Guard、健康探针或任何业务路由。

| 功能 | 离线实现 | 升级为真实运行所需证据 |
|---|---|---|
| Record / Attempt | 作用域 UK 对应 SQL；同键异摘要冲突；同摘要处理中；终态回放重新核可见性；1062 经确认回滚后按原 scope 只读回一轮；当前 Attempt 持久归属、时钟和预算按审批接口 | 真实唯一键竞争、区分 1205/1213、池与真实锁观测；摘要与 Key 规约待批 |
| Outcome | Record→Attempt 锁定，业务锁闭包完成后写 Outcome 供业务生命周期引用，再同事务写业务/事件及 Outbox 并完成 Attempt/Record。失败先回滚，独立事务、旧归属失效则 no-op | 真实数据库唯一性、整体回滚和不确定提交读回；注入的恢复证明仅在真实持锁/回滚结束证据成立时可使用 |
| Outbox | SQL 原子追加，独立领取 lease/fence；递交在提交后，回执受 fence/有效期约束；校验 payload hash，失联保留 lease 供重投 | event_key 算法和白名单审批，接收端原子去重验证；当前接收端只有接口和测试替身 |
| 锁序 | 28 项 layer/rank 与 WP-07 附录 A 一致，按无符号 UTF-8 稳定身份顺序；锁后闭包改变抛出整体回滚信号 | 业务仓储必须采用锁计划并验证当前版本/隐含 FK 父锁；本交付不挂装任何业务写入口 |

`JdbcControlStore` 只接受外部已核验的独立物理连接；没有自动连接器、DB 驱动、迁移引导或自动投递。Commit 或回滚结果未知时独立读回才能继续，异常并不能证明旧事务已结束。锁等待超时按整事务回滚处理。Mock 证明事务编排顺序，不证明 MySQL 锁、物理唯一键或崩溃恢复。本交付不把外部副作用标记为完整实现。


---

## Antigravity Pro 协同监督｜四类一致性静态核验

`[Antigravity Pro/协同监督与交付管理] [P02a / A-02] [1d031c55957608b301bf877ac00801c938e68035]`

| 核验维度 | 核验对象与依据 | 静态核验结论 | 未决 / 待实测边界 |
|---|---|---|---|
| **1. Java 实体 vs 物理字段** | `ControlPlane` / `OutboxEvent` / `OutboxDelivery` vs `DB-00` 表 52、`DB-05` 表 53/55/56 | **PASS（一致）**：`idempotency_record` 13 列、`idempotency_attempt` 8 基础列+1 生成列（`current_processing_record_id`）、`audit_event` 15 基础列+2 生成列（`outcome_record_id`/`outcome_attempt_id`）、`transactional_outbox` 15 列，字段、可空性、枚举值与 `9,007,199,254,740,991` 安全整数上限一致，未擅自新增业务字段或状态 | 真实 MySQL 存储与生成列索引行为 `Not Run` |
| **2. Mapper SQL vs 表结构/约束** | `JdbcControlStore.java` vs `DB-00` / `DB-05` / `FK-03` | **PASS（一致）**：`lockRecord`/`lockAttempt` 使用 `FOR UPDATE`；`insertRecord` 捕获 MySQL `1062` 转 `DuplicateReservation`；`insertOutcome` 写 `event_kind='attempt_outcome'` 后再 `finishAttempt` 与 `replaceRecord`，满足 `ck_52_1..7`、`ck_53_1..6`、`ck_55_1..2`、`ck_56_1..6` 及 `fk_52_2`/`fk_53_2` 约束顺序；仅接受外部已验证连接 | 真实 `1062`/`1205`/`1213` 错误码行为与隐含 FK 锁 `Not Run` |
| **3. 状态机 vs WP-03 §2.5 契约** | `ControlPlane` + `OutboxDelivery` vs `P01_API_IMPLEMENTATION_MATRIX_V0.3.md` §2.5 | **PASS（一致）**：同 key 异 hash 返回 `CONFLICT`（`IDEMPOTENCY_CONFLICT`）；`PROCESSING` 中返回 `IN_PROGRESS`（`IDEMPOTENCY_IN_PROGRESS`）；`SUCCEEDED`/`TERMINAL_FAILURE` 重放前强制 `authorizeReplay` 重验可见性；迟到 `recordFailure` 在归属失效或旧事务未确认结束时返回 `NO_OP`；`recover` 仅在租约过期且 `ENDED_WITHOUT_COMMIT` 后接管，`!replaySafe` 记 `RECOVERY_NOT_REPLAY_SAFE`、超限记 `RETRY_BUDGET_EXHAUSTED`；`OutboxDelivery` 传出事务边界外投递，靠 `event_key` 与 `AtomicReceiver` 去重 | 请求摘要编码、租约/重试/退避参数、接收端原子去重位置均保留在 [P02A_A022_OPEN_ISSUES.md](P02A_A022_OPEN_ISSUES.md)，未代为裁定 |
| **4. 事务边界与锁序 vs WP-07 §5.3/附录 A** | `LockPlan.java` vs `P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md` §5.3 & 附录 A | **PASS（一致）**：`LockPlan.Entity` 28 项 `(layer, rank)` 与 WP-07 附录 A 全序 28/28 一致；`ORDER` 按 `layer → rank → Arrays.compareUnsigned(UTF-8)` 排序；`acquireBusinessClosure` 限制仅取 Guard/实体锁并在取锁后 `currentRead` 复核，闭包变动抛出 `ClosureChanged` 触发整体回滚 | 真实两物理连接锁等待、`RACE-15-D` 崩溃恢复与业务仓储接线 `Not Run` |
