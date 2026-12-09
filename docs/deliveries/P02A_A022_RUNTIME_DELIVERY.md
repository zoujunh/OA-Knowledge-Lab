# P02a / A-02.2 集中实施交付

[Codex Plus/后端实施与验证] [P02a / A-02.2] [bd6d1e5349d7a6d4084e4c2a31a61fc159ee3181 起始基线]

2026-12-10（Asia/Shanghai）。本批交付状态为 **BLOCKED**，提交独立审查。实际应用 JDBC、冻结物理模型和合成事务验证已实施。P1-02 接收端持久化决策及 WP-08 §4.3 完整专项仍是退出阻断。

## 正式基线与实际差异

- 执行分支 `p02/a02-2-shared-transaction-runtime` 从 `bd6d1e5349d7a6d4084e4c2a31a61fc159ee3181` 开始，包含 L-027 固定 A-02.1 实施 Commit `579b272dea6a3c40b688025c2495d5fe86b9234e`。二者之间只增加决策、项目状态和工作日志。A-01 已验收的连接默认关闭及 Web 路由边界继续适用。正式规格和迁移 Blob 见证据清单。
- 既有 `ControlPlane`、`JdbcControlStore`、`OutboxEvent` 与 `OutboxDelivery` 提供静态实现。新增显式 Spring 配置将 Connector/J、HikariCP、逐物理会话核验、逐借出复核和真实 `JdbcControlStore` 连成应用路径。未给业务参数配置默认值，测试策略、操作名、授权返回值与事件键仅用于合成夹具。
- WP-06 V0.4 的会话门禁继承 L-016、L-025 和 L-027。驱动版本使用 A-02.1 已批准的 Connector/J 26.10.0 与 Spring Boot 3.2.5 管理的 HikariCP 5.0.1。测试实例、端口及 CA 固定，应用连接无系统信任回退、默认数据源或自动重连。Hikari 的替换连接从同一受验证来源重新建立。
- 业务运行路径仅在显式启用 `lab.a022.jdbc.enabled=true` 时装配。现有 `spring.datasource.*` 拒绝门禁生效。进程验证中健康端点返回 200，写入口样本返回 404，HTTP 监听仅为环回。

## 数据库身份、迁移和权限

在现有 MySQL84Lab `127.0.0.1:3307` 先核对安装身份和现有 schema、账号冲突，再创建空 `oa_knowledge_lab_a022`。一次性管理连接经本机输入和 TLS 验证。迁移会话按 9/9 文件执行 192 条 DDL，`FOREIGN_KEY_CHECKS=1`。只读鉴证连接的全量字典与冻结 SQL 对账为零差异，包括 63 表、604 列、129 外键（59 复合）、173 显式键、85 自动支撑索引、220 CHECK 及 4 STORED 生成列。

| 身份 | 最小边界及证据 |
| --- | --- |
| 既有安装管理账号 | 一次性授权并关闭；通过同会话 TLS、UUID、端口、主机、目录散列和页大小核验，日志遮蔽主体 |
| `oa_a022_migrator` | 本批唯一 DDL 登录，目标限定 A-02.2。初始化后撤销 schema 权限并锁定账号；成功退出的命令链证明管理操作已执行，本批未另行反复尝试锁后登录 |
| `oa_a022_runtime` | 仅 6 张测试所需表的 SELECT 及限定 INSERT/UPDATE，事务 Audit 仅追加；拒绝 CREATE 和 DELETE，拒绝读取 mysql.user，不能枚举三个受保护 schema |
| `oa_a022_observer` | 仅 A-02.2 schema SELECT；读回全量字典和实际 GRANT，DELETE 得到 1142 |
| 恢复 JVM | 使用同一 A-02.2 最小运行主体和独立进程、独立池、独立物理会话，未引入备份恢复管理账号 |

物理连接和每次借出都核对 SQL mode 六项精确集合、结果字符集、时区 UTC、排序规则、隔离级别、当前数据库及主体、来源会话和 TLS cipher。运行证据包含错误 UUID/schema/账号预期值拒绝、无信任锚握手拒绝、额外及缺失 SQL mode 拒绝、时区和排序规则漂移、真连接 abort 后重新入池。用于验证的是 MySQL 8.4.13 / Community Server，页大小 16 KiB，默认 Dynamic，最大包 64 MiB，会话 `REPEATABLE-READ`、`utf8mb4`、`utf8mb4_0900_ai_ci`。数据库物理表排序规则仍为冻结的 `utf8mb4_0900_bin`。

## 事务、故障与恢复

- 同作用域幂等、不同请求摘要冲突、正在处理、已提交回放、不同 Record 和并发竞争均经真实数据库验证。两恢复者竞争获得唯一后继，两发件者竞争仅一租约获胜。重复稳定键以 MySQL 1062 拒绝，并回滚已写入的业务、成功 Outcome 和第一条 Outbox；旧事务解除后另起失败控制事务写唯一失败 Outcome，再按夹具预算重试。
- 合成连接持实际 Record 行锁，另一个连接得到 1205；反向锁序的隔离夹具得到 1213 并回滚受害者。捕获的两个错误均为 Connector/J `40001`，测试按 errno 区分。死锁夹具在验证旧事务回滚后，以有序锁重试成功。专项代码只对隔离实验数据构造反向锁序。
- 提交回执丢失代理先委托真实 MySQL commit，再断开旧会话并注入异常。通过新池和新物理连接权威读回提交，业务、Audit、Outbox 各一次。提交后 close 异常代理亦委托真实 commit，实际返回 `TransactionCommittedCloseFailure.committed() == true`。两项故障注入不代表实际网络丢包。
- 独立 JVM A 已实际写业务、Outcome、Outbox 且仍持 Record 后被强制终止。独立 JVM B 使用真实状态确认旧事务未提交、建立唯一后继，提交并回放。两个 JVM 无共享内存。业务输入为合成标识和非敏感夹具载荷。
- RACE-15-D 子场景使用 WP-08 §4.3。持锁旧事务已实际写业务、Outcome、Outbox，独立连接观察同 Record 的恢复锁读，独立读回确认三类未提交行不可见。故障触发后旧写入回滚，恢复方成功接管且拒绝迟到旧执行者。独立测试已证明这段交错，完整发布夹具、领域 Guard 和接收方去重断言仍未完成，专项状态为 BLOCKED。

## P1-02 正式决策阻断

L-024、L-027 和历史 63 表调查指出无合规既有接收落点。本次数据字典与源码再核对确认表 56 的 `event_key`、载荷摘要和租约均属发送端；`AtomicReceiver` 仍为未注入的契约。表 52/53/55 约束的是请求与 Attempt Outcome，表 54/63 约束发布和 Raw 生命周期事实。把这些表改作收件凭证会改变已冻结的语义。

需负责人确认真实接收者、效果、权威存储及唯一性作用域。若接收方具备可核验的原生持久幂等能力，可提交同键不同载荷拒绝和真实原子效果证据；若没有，需审批接收方同一事务内的独立收件账本及存储契约。测试必须覆盖并发重投、跨进程重启、效果前失败回滚和已应用但发送端未收到回执。当前外部实际效果、投递运行器及权威写入口维持关闭。 [L-024 调查](../reviews/L-024_P1_02_RECEIVER_STORAGE_ASSESSMENT.md)

## 数据保留与保护

本批保留有独立标识的合成夹具及失败检查残留，供审查读回。日志给出试验前的只读计数、测试中每个关键场景的真实 ID，以及最终 6 张表的计数。所有测试都位于新 schema。MySQL81 服务 PID、主体及原 3306/33060 监听未变，MySQL84Lab 仍只监听 127.0.0.1:3307，Public 防火墙在有效策略中维持开启。本批没有 MySQL81 SQL、Windows 整改或防火墙变更。正式 OA、现有三个 Lab schema、Gold/Vault、冻结规格和相关 PR 均在本批范围之外。

## 复核入口

- `experiments/a022/Provision.ps1` 保存实际初次初始化入口，发现已有本地授权目录或账号/schema 冲突即停。GitHub 交付仅含脚本和脱敏结果。
- `experiments/a022/Test-Runtime.ps1 -JdkHome <JDK 17> -MavenHome <Maven 3.9.9>` 调用 Maven 离线 `clean verify` 并启动打包应用作环回 HTTP 核验。需同机获授权的 DPAPI 凭据，运行会在 A-02.2 schema 追加可辨认的合成夹具。
- `node backend/db/reconcile-physical-dictionary.mjs <PHYSICAL_DICTIONARY.json> <输出 JSON>` 可纯离线重算与冻结 SQL 的对账结果。SHA-256 针对提交内 LF 文件字节，使用 `git cat-file blob <commit>:<path>` 可避免 Windows 检出换行转换。

[退出矩阵](../../experiments/evidence/p02a-a022-execution/GATE_MATRIX.md) · [证据及 SHA-256](../../experiments/evidence/p02a-a022-execution/SHA256SUMS.txt) · [真实运行日志](../../experiments/evidence/p02a-a022-execution/REAL_RUNTIME_BUILD.log) · [机器可读记录](../../experiments/evidence/p02a-a022-execution/RUNTIME_RESULTS.json)
