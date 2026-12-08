# P02a / A-02 ChatGPT 独立审查与集中补强 R2

- 日期：2026-12-08
- 仓库：`zoujunh/OA-Knowledge-Lab`
- PR #7 原始整改基线：`5c8caa41ece5a2f9486222825d5d866a5387cf39`
- 独立整改分支：`fix/p02a-chatgpt-review-r1`
- 本轮最新源码/测试提交：`448c4abb55f2c86d57429d46b7b32e9ac19e7516`
- 状态：`SOURCE CHANGES PUSHED / STATIC REVIEW IN PROGRESS / BUILD AND RUNTIME VALIDATION NOT RUN`

> 本报告只记录本轮实际回读的源码、测试和提交。所有尚未执行的构建、运行及真实环境验证均明确标为 Not Run。

## 1. 本轮新增发现与已实施补强

### 1.1 Outbox 物理数据边界与二进制持久化

确认 DB-05 表 56 的 `payload_bytes` 是 `MEDIUMBLOB`，不是 MySQL JSON 列。当前实现采用 UTF-8 `oa-outbox-event/v1` envelope，并按原始字节持久化。

已实施：
- `JdbcControlStore` 写入使用 `PreparedStatement.setBytes`，读取使用 `ResultSet.getBytes`。
- `payload_hash` 对完整 `MEDIUMBLOB` 原始字节计算 SHA-256；格式或字节发生变化时摘要不匹配。
- 严格 UTF-8 解码（malformed/unmappable 均拒绝）。
- 严格重复 JSON key 检查、拒绝尾随 JSON token。
- Base64 元数据要求标准 padded canonical encoding。
- 限制 envelope 不得超过 MEDIUMBLOB 的 16,777,215 字节上限。
- `outbox_event_id`、`event_key`、`aggregate_ref`、`event_type` 按 DB-05 物理列长度/字符集做边界校验。
- Lease 对 payload/hash/generation/attempt/fence/expiry、VARCHAR 长度和严格 UTF-8 做结构校验；Policy 对 null、lease、backoff 和 attempt budget 做校验；ControlPlane/Outbox lease 的 Instant 加法溢出显式拒绝。
- 对 Instant 加法溢出作显式拒绝，不让无效时间范围进入 Store。

新增测试源码覆盖物理列长度、ASCII 类型、超范围 generation、无效 UTF-8、非规范 Base64、无效 Lease/Policy 和 payload 字节变化拒绝。

### 1.2 JDBC 业务连接生命周期隔离

发现原 `Transaction.businessConnection()` 直接返回物理 JDBC Connection。业务仓储虽然在注释中被要求不得自行 commit/rollback/close 或改变会话参数，但原代码没有技术隔离；同时 Statement/ResultSet 的反向 accessor 可能泄露底层连接。

已实施受限 JDBC 视图：
- 业务代码取得的是 Connection 动态代理，而不是物理连接。
- 禁止 commit、rollback、close、abort、setAutoCommit、会话 set* 方法、savepoint 生命周期方法及 unwrap。
- 禁止通过 Connection.getMetaData() 暴露底层元数据连接。
- Statement/PreparedStatement/CallableStatement 返回受限代理；其 getConnection() 返回受限 Connection。
- ResultSet 返回受限代理；其 getStatement() 返回受限 Statement。
- Statement/ResultSet 的 unwrap 同样拒绝。
- 控制面自身仍使用物理连接执行锁定、写入、提交和关闭；业务写入继续共享同一物理事务。

新增测试源码覆盖业务 Connection 生命周期方法拒绝，以及 Statement/ResultSet accessor 无法泄露物理 Connection。

### 1.3 恢复证据读取与 Record 锁边界

发现原 `recover()` 和 `recordFailure()` 在持有 Record 行锁的控制事务内调用 `RecoveryEvidence.observe()`。如果证据源通过第二物理连接查询同一 Record，可能形成锁等待环；且原接口无 JDBC 权威读回适配器。

已实施：
- `RecoveryEvidence.observe` 允许抛出 `SQLException`，读回故障直接 fail closed。
- `recover()` 分成三步：第一短事务锁定并读取 Record→Attempt 后释放；事务外读取证据；第二短事务重新锁定并校验 hash、状态、lease 和 current_attempt 后才移交。
- `recordFailure()` 同样在独立失败控制事务前读取证据，再在控制事务内重验 owner。
- `JdbcControlStore` 实现 `ControlPlane.RecoveryEvidence`：在单独 `VerifiedConnections` 连接上对 Record 与 Attempt 执行 `SELECT ... FOR UPDATE`；仅当前 Record/Attempt 同 scope/hash/ID 且仍为 processing 时返回 `ENDED_WITHOUT_COMMIT`，已提交、缺失、错绑或不一致均返回 `UNCONFIRMED`。
- 新增控制面锁边界测试、Lease/Policy 边界测试、溢出租约拒绝测试与 JDBC 权威读回状态测试源码。

真实 `VerifiedConnections` provider、WP-06 物理连接身份验证和 RACE-15-D 仍未实测。

### 1.4 前序整改保留

- commit 已确认但 Connection.close 失败时，使用 `TransactionCommittedCloseFailure`，暴露 `committed() == true`；rollback 后 close 异常作为 suppressed。
- replaySafe=true 且 retryAllowed=false 的策略要求 maximumAttempts=1。
- HTTP 405/406/413/415 保留原传输状态和专用传输错误码。
- Outbox 事件身份 envelope、结构化投影核对、payload hash 和 lease fence CAS 保留。

## 2. 变更文件

本轮源代码与测试改动：
- `backend/src/main/java/com/oaknowledgelab/backend/persistence/OutboxEvent.java`
- `backend/src/main/java/com/oaknowledgelab/backend/persistence/OutboxDelivery.java`
- `backend/src/main/java/com/oaknowledgelab/backend/persistence/JdbcControlStore.java`
- `backend/src/test/java/com/oaknowledgelab/backend/persistence/OutboxDeliveryTest.java`
- `backend/src/test/java/com/oaknowledgelab/backend/persistence/JdbcControlStoreTest.java`

本报告本身是本轮新增审查记录。未修改 DB-00～DB-05 SQL、WP-02～WP-09 冻结规格或正式 OA 工程。

## 3. 仍未关闭的硬阻塞

### P1-02 接收端持久化去重

仍未解决。既有调查对 63 张表未找到安全、语义匹配的接收端收件账本位置；当前 `AtomicReceiver` 仍只是接口契约，测试替身不是持久化接收端。按 L-024，不新增表/列、不改变 63 表统计口径。因此不得声称端到端 exactly-once，也不得启用真实外部副作用。

可关闭此项的路径只有：
1. 接收方已有可核验的原生幂等 API，能够以稳定 event_key + immutableEventRef + payload hash 进行持久化去重，并将去重判断与业务效果原子提交；或
2. 负责人批准版本化数据模型变更，设计接收方拥有的持久化收件账本，并在同一权威事务提交收件键与业务效果。

在上述证据出现前，外部副作用继续关闭。

### 权威读回与真实连接身份

已补充 `JdbcControlStore.observe(Claim)` 作为 `ControlPlane.RecoveryEvidence` 的 JDBC 权威读回实现：在独立 `VerifiedConnections` 物理连接上按 Record→Attempt 执行 `SELECT ... FOR UPDATE`，仅当同一 scope/hash/record/current_attempt 仍为 processing 且 Attempt 同样 processing 时才返回 `ENDED_WITHOUT_COMMIT`；已提交终态、错绑、缺失或状态不一致均返回 `UNCONFIRMED`。同时将 `recover()` 的证据读取移到第一段 Record 锁事务释放之后，再开启第二段控制事务重新锁定并复核 Attempt 所有权；`recordFailure()` 也在独立控制事务之前读取证据，避免证据读取使用第二物理连接时与持有 Record 锁的调用事务形成锁等待环。新增 JDBC 读回状态测试及“证据读取发生在锁事务之外”的控制面测试源码。

仍未完成的是运行时证明：`VerifiedConnections` 仍是注入接口，尚无经 WP-06 证明的实际连接提供者；真实连接身份、重连和双物理连接、未知提交、RACE-15-D 仍待 G0-06 专项环境验证。

### 真实验证门禁

- Maven/JUnit：Not Run。
- Spring Boot/容器 HTTP：Not Run。
- MySQL 8.4 DDL/字典/FK：Not Run。
- 双物理连接、锁竞争、死锁、回滚、未知提交、跨进程恢复：Not Run。
- 真实接收端持久化去重及副作用：Not Run。
- 当前分支未发现关联 GitHub Actions workflow run；commit combined status 无状态检查记录。

G0-05/G0-06 仍按 L-022/L-023/WP-07 专项门禁执行。本轮没有安装工具、下载依赖、执行 Maven、启动服务、连接数据库或执行 DDL/DML。

## 4. 当前结论

本轮已补强：
- Outbox BLOB 原始字节和物理列边界；
- envelope 严格解码；
- Lease/Policy 参数边界；
- JDBC 业务连接生命周期防绕过。

但 P1-02、权威读回真实接线和所有真实环境测试仍未关闭。因此当前只能判定为：

`SOURCE REMEDIATION ADVANCED / NOT BUILD-VERIFIED / NOT RUNTIME-VERIFIED / NOT ACCEPTED`

不得合并 PR #7/#8，不得启动 A-03，不得启用外部副作用。后续先在 G0-05 获批范围内完成构建和 JUnit，再按 G0-06 专项批准执行 MySQL 与真实并发/恢复验收，最后由负责人决定 P1-02 的接收端原子去重方案并最终验收。
