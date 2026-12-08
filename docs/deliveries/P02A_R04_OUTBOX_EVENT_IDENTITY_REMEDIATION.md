# P02a / A-02.2｜R-04 Outbox 事件身份整改

> 本文前部为 Codex 原始基线评估；其“immutableEventRef 仍阻塞”描述已由文末 ChatGPT 独立整改 R1 补充修正。当前发送端身份已进入版本化 payload envelope，接收端持久化去重仍阻塞。

[Codex Plus/整改执行] [P02a / R-04] [2835a05019cb984deeb72b82adbac7d9fe3b1686]

**结果：发送端回执绑定已补强，完整 immutableEventRef 仍阻塞。** P1-02 接收端持久化无安全既有落位。Outbox 外部副作用保持关闭。 [P1-02 存储调查](../reviews/L-024_P1_02_RECEIVER_STORAGE_ASSESSMENT.md)

| 环节 | 当前行为与边界 |
| --- | --- |
| 创建 | `OutboxEvent.Identity` 包含 type、aggregateRef、generation 和 immutableEventRef，后者非 null。没有生产 Admission 或获批编码保证其稳定性、非空白、命名空间、分类及跨版本一致。不能从测试 Admission 推断正式 key 等于或可逆地包含该值。 |
| 持久化 | `ControlPlane.succeed` 将业务写、审计、旧 Attempt 终态及 `JdbcControlStore.Session.enqueue` 放在同一发送事务。表 56 保存主键、唯一 event_key、type、aggregate_ref、generation、payload bytes/hash，没有独立 immutableEventRef。payload 不保证包含或可还原该值。 |
| 投递任务和 Lease | 同一持久化行作为任务，`claim` 按 PK 加锁读取投影，增加 attempts/fence 并提交。Lease 携带行主键、已落库身份投影和内容摘要。独立 immutableEventRef 在此已不可见。 |
| 重试和恢复 | RETRY 使已有行回到 pending；不确定回执保留 Lease；到期可重领同一行并增加 fence。未发生存储篡改时继续携带原始已持久化投影。Attempt 恢复不重造已提交事件，旧事务真实回滚和终态读回仍依赖权威证据。 |
| 最终结果 | `finish` 原按行 ID、状态、活动 fence 及到期时间做 CAS。本轮在同一 UPDATE 中同时绑定 event_key、event_type、aggregate_ref、null-safe generation 与 payload_hash。旧 fence 或投影错绑时更新零行。发送前仍复核 payload hash。 |
| 接收与并发 | PK/UK 及发送端行锁能约束发送行和领取竞争。它们无法证明接收端原子去重、generation 权威或回执真实性。接收端没有生产实现，且当前回执枚举没有独立的身份冲突结果。 |

## 最小修复候选

1. 先批准 R5 事件白名单及不可变身份规范，明确身份元组、canonical bytes、版本、摘要范围、历史行、键冲突、受限字段。一种可审议方案是在现有 payload bytes 的版本化受控 envelope 内带入身份，再同已持久化结构化列、event_key 和 payload_hash 作交叉验证；变更前必须确认 WP-02/WP-03 的投影与元数据白名单允许。若无法满足，提出版本化的独立列设计并由负责人批准。两种方案均禁止从现有 key 或行 ID 猜测旧行身份，旧行无法可信解码时阻断投递。
2. 获批后将独立身份一路带入 Lease 提取、重领、发送和回执验证，并为同键异身份/摘要定义确定拒绝。用原始向量与真实两个会话验证存储键、CAS 与错绑。
3. P1-02 仍须让去重账本与接收端效果共享权威事务，或证明等效原生保证。本任务仅检验至少一次发送的边界，不承担恰好一次副作用承诺。

## 源码、测试与授权

- `JdbcControlStore.java` 改写发送方 `finish` 的 WHERE 与绑定参数；`OutboxDelivery.java` 更新 Store 完成约定。冻结迁移、事件创建、Attempt 协议均未改动。
- `OutboxDeliveryTest.java` 用脚本化回执覆盖同一事件重投、RETRY、Lease 到期与重领、其他事件隔离和回执异常。没有持久接收端替身。 `JdbcControlStoreTest.java` 使用 JDBC mocks 覆盖入队绑定、过期领取读列、投影与 fence 绑定及 0 行回执。两处夹具只能验证 Java 控制流和参数；真实往返、独立 immutableEventRef、锁竞争、回执丢失及接收方效果均待验证。
- A 测试源码已编写。B 静态差异及空白检查通过。C Maven 构建及测试执行 Not Run。D MySQL、DDL/DML、真实并发与外部副作用 Not Run。G0-05 与 G0-06 均未授权。
- 本项修订 Commit 与最终交付参见 [集中整改报告](P02A_CODEX_CONSOLIDATED_REMEDIATION_REPORT.md)。 [WP-03 §2.5](../contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md) · [WP-02 表 56](../design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md) · [表 56 的实际 DDL](../../backend/db/migrations/DB-05__outcome_and_outbox.sql#L51-L78)

## ChatGPT 独立整改 R1（2026-12-08）

负责人已授权集中整改。为避免增加表、修改 WP-02 物理模型或猜测旧行身份，本轮采用版本化的发送端 payload envelope：

- `payload_bytes` 继续使用表 56 既有列，不新增物理列或表；本轮按仓库迁移 `DB-05__outcome_and_outbox.sql` 的 `MEDIUMBLOB` 实现，将 UTF-8 JSON envelope 作为原始字节写入/读回。`
- 新 envelope schema 为 `oa-outbox-event/v1`，固定字段包含 `event_key`、event type、aggregate ref、generation、`immutableEventRef` 和 Base64 编码的 Admission 元数据字节。
- `payload_hash` 对实际写入 `MEDIUMBLOB` 的完整 envelope 原始字节计算 SHA-256；JDBC 使用 `setBytes/getBytes` 保证逐字节往返，任何字节变化（包括 JSON 格式变化）都会导致摘要不匹配。
- `Lease.immutableEventRef()` 从持久化 envelope 读回身份；发送前严格解析并校验 schema、重复 JSON 字段、尾随数据、事件键及表 56 已持久化的 type/ref/generation 投影。身份不匹配按完整性失败拒绝发送。
- 现有 `finish` CAS 继续绑定 event key、type、aggregate ref、generation、payload hash、lease fence 和状态。

**本轮边界：** 该修复关闭发送端“immutableEventRef 未持久化/无法读回”的缺口，不证明接收端已具备原子持久化去重。P1-02 的接收端去重仍没有获批的既有存储位置或实际接收端实现；所有外部副作用继续关闭，直到接收端在其业务效果事务中持久化 event_key 与身份/摘要并完成真实验证。新增源码测试覆盖 JSON envelope 读回、重复字段/尾随数据拒绝、结构化投影错配、原始字节摘要变化拒绝及 JDBC `setBytes` 绑定；当前未执行 Maven/JUnit、MySQL 或外部副作用测试。
