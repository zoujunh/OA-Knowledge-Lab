# P02a / A-02.2｜P1-02 接收端真实效果与持久化存储分析

- **研究基线**：`p02/a02-2-shared-transaction-runtime` @ `3b3b794bbd9f1d398dff1f9d2efe9332422f486a`（PR #13，ChatGPT 审查 `pullrequestreview-6266015205`）
- **状态**：DESIGN CANDIDATE（仅静态分析与源码/规格核验；未连接数据库、未修改冻结 SQL、未启用写入口）

---

## 1. 源码与既有 63 表事实核验

1. **发送端与控制面现状**：
   - `JdbcControlStore.Session.enqueue` 在业务发送事务内写入表 56（`transactional_outbox`）；`claim` 与 `finish` 分别是发送侧租约与回执事务。
   - `OutboxEvent.Identity` 包含 `type`、`aggregateRef`、`generation`、`immutableEventRef`，经 `OutboxEvent.PersistedPayload`（`oa-outbox-event/v1`）编码为 `payload_bytes`（`MEDIUMBLOB`）并计算 `payload_hash`。
   - `OutboxDelivery.deliver` 在事务外调用未注入的 `@FunctionalInterface AtomicReceiver.receiveOnce(Lease)`；当前测试仍仅验证发送端行为，**不存在真实接收端持久化实现**。
2. **既有 63 表复核（继承 `L-024`）**：
   - 表 52/53/55 约束入站 HTTP 请求幂等与 Attempt 唯一终态审计，不可改作异步投递收件账本。
   - 表 54/63（`publication_event`、`raw_lifecycle_event`）及表 39/40（`topic_generation`、`search_index_generation`）属权威业务或索引代次表，缺独立收件键、载荷摘要比对与消费作用域隔离。
   - 表 56（`transactional_outbox`）属发送侧发件箱，不能以发送完成状态冒充接收端效果提交。

---

## 2. 真实接收者、效果分类与权威存储分析

依据 WP-07 V0.3-R2 §4.5、§5.3、§8.1 与 WP-02 V0.2 R1，将 Lab 中所有潜在效果严格区分为五类：

| 类别 | 具体路径 / 组件 | 实际效果 | 权威存储资源 | 与发送端是否共享 DB 事务 | 原生持久幂等 / 关闭策略 |
|---|---|---|---|---|---|
| **1. 权威业务状态** | `A-03.2`、`A-05.2`、`B-01`、`B-02`、`B-07` | 策略/ACL、Raw、Mapping、Claim/Scope、WikiPublish 状态提交 | MySQL `oa_knowledge_lab_*` | 自身即为发送端权威事务 | 不经过异步接收；必须在同一本地事务内提交 |
| **2. 同步权威失效** | `A-03.2`、`A-05.2`、`B-01`、`B-02` | 同事务将受影响 `topic_generation` 置 `unavailable` 等权威失效 | MySQL `oa_knowledge_lab_*` | 自身即为发送端权威事务 | **严禁以 B-08 异步清理替代**；未具备同步失效能力前对应写入口保持关闭 |
| **3. 异步派生清理（DB 部分）** | **`B-08` Derived Invalidation Worker** | 消费已提交 `publication_event`/失效事件后，将受影响 `search_index_generation` 标记 `stale`/`orphan` 并记录清理完成 | **MySQL `oa_knowledge_lab_*`** | 跨事务（独立接收事务，同一物理 MySQL 实例） | **推荐方案 B（`transactional_inbox`）**：在同一接收端 MySQL 事务内原子提交收件记录与 `search_index_generation` 状态更新 |
| **4. 异步派生清理（非 DB 文件/缓存）** | **`B-08` / `B-09` Lucene、向量索引、文件系统、内存缓存** | 磁盘索引段清理、目录切换、缓存驱逐 | 本地文件系统 / 索引目录 / 进程内存 | **否**（跨持久资源，DB 事务无法覆盖文件系统） | **方案 C（保持关闭）**：在 `B-09` `SEAL-FT` 与原子版本化目录切换验证通过前，不允许以 DB 收件账本伪装跨资源原子性 |
| **5. 实验合成控制面效果** | A-02.2 / `RACE-15-D` 合成接收测试 | 在隔离合成夹具中验证 DB 接收事务、重复拒绝、冲突拒绝与代次判断 | MySQL `oa_knowledge_lab_a022` | 跨事务（独立接收事务） | **方案 B（`transactional_inbox`）**：用于 A-02.2 真实数据库闭环验证 |

---

## 3. 候选方案对比结论

| 方案 | 适用对象 | 当前可证明性 | 结论 |
|---|---|---|---|
| **方案 A：接收端原生持久幂等** | 任意接收方 | 现有 63 表无收件账本；文件系统/`B-09` `SEAL-FT` 为 `Not Run` | **当前不可用于 DB 效果**；未来若某外部系统能自证原子持久幂等且经审查批准可改用 |
| **方案 B：`TransactionalInbox`（第 64 张辅助表 `transactional_inbox`）** | `B-08` DB 派生状态更新及 A-02.2 控制面接收测试 | 与目标 DB 效果共享同一 MySQL 实例与接收事务，可严格证明原子提交 | **推荐作为 A-02.2 与 DB 驻留异步效果的唯一落地路径**（需负责人批准新增第 64 张辅助表） |
| **方案 C：保持关闭** | 跨持久资源效果（Lucene/向量磁盘文件、外部 HTTP/Webhook） | MySQL 事务无法覆盖磁盘文件或远端调用 | **必须继续保持关闭**，直到对应资源具备可验证的原子切换/原生幂等并通过 `B-09` 验收 |
