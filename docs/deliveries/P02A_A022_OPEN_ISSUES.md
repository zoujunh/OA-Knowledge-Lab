# P02a / A-02.2｜未决参数与接收端决策

[Codex Plus/后端实施] [P02a / A-02] [847472c68d13cc7cbfbaa83faa04ed7a42de7ec6]

实施分支 `p02/implementation-20261208`，起始本地和远端 HEAD `847472c68d13cc7cbfbaa83faa04ed7a42de7ec6`。 [WP-07](https://github.com/zoujunh/OA-Knowledge-Lab/blob/847472c68d13cc7cbfbaa83faa04ed7a42de7ec6/docs/tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md) Blob `d54794c97ce5a046177bc6f4935b43ba41e987b1` · [WP-02](https://github.com/zoujunh/OA-Knowledge-Lab/blob/847472c68d13cc7cbfbaa83faa04ed7a42de7ec6/docs/design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md) Blob `bfa8df926049c0146d8f0604d67476902b39224f` · [WP-03](https://github.com/zoujunh/OA-Knowledge-Lab/blob/847472c68d13cc7cbfbaa83faa04ed7a42de7ec6/docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md) Blob `f42f5145b060c39a04414992c9c740335014b8e8` · [P01-02 V0.2.7](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md) 冻结 Commit `0bc14643f50d946971715ecdc9349a59d7d65605`。

| 待决项 | 已有约束 | 候选及影响 | 当前状态 |
|---|---|---|---|
| 请求摘要、编码与规范化 | 服务端覆盖操作、路径、业务字段及期望值；WP-02 CHAR(64)；与 exact-utf8-v1 query_hash 分开 | 负责人批准版本化编码、适用载荷与向量，沿 WP-03 做严格 DTO 前解析；新旧版本关联和兼容策略需先设计 | 仅接受已审批上游提供的摘要；生成及入口阻塞 |
| Idempotency-Key 格式及长短 | 已冻结 Header、作用域查重及物理列 VARCHAR(191) | 审批允许字符、长度单位、透明解析及边界，避免出现别名或 silent trim | 不把物理长度当接口格式；由获批入口核验，未启用 |
| 租约、尝试、退避和时钟 | 首次 Attempt 计数 +1，后来每次合法领取 +1，回放 +0；重试预算及操作策略必须核验 | 注入审批后的策略、时钟与按操作参数；退避和死锁重发现按对应策略 | 无缺省策略；租约时长、总上限、退避和具体探针待批准 |
| 失败、未知提交与 Outcome 码 | 迟到 no-op，成功重放需当前可见性，失败控制仅在旧事务有确证后；弃置只允许存在后继 | 指定哪些操作可重放及审批拒绝/终止/弃置分类，明确传入可信旧事务证明的路径 | 确认未知状态保持不接管；没有在线接线，未指定额外 API 对外码 |
| event_key 构造、事件白名单和接收端去重 | 表 56 event_key UK、payload hash、租约/fence；同 key 重投须由接收端抵消重复效果 | 类型与稳定业务身份绑定、可版本化编码；接收端使用其受权存储的唯一键与单事务效果，或支持核验相同键和摘要的原生幂等接口 | 未决。无新增持久去重表或默认接收端；真实副作用禁用 |

所有候选先经负责人决定再进入接线和真实验收。测试夹具中的计时、码值、事件编码和去重集合仅供单元测试。

## P1-02 接收端持久化去重未交付说明（2026-12-08）

- **现状**：`OutboxDelivery.AtomicReceiver` 当前仅定义接口契约；`OutboxDeliveryTest` 中的 `HashSet` 仅为内存测试替身，用于验证发送端至少一次重投与 `event_key` 复用，**不代表**真实接收端已实现“业务效果与稳定 `event_key` 在同一持久化事务内原子提交”。
- **约束**：不得擅自新增数据库表、不得改变 WP-02 63 张表统计口径，也不得假定某种接收端存储方案已获批。
- **状态**：接收端持久化去重维持**未完成 / 待负责人决策**；在获批并完成真实持久化去重验证之前，所有缺乏接收端幂等保障的外部副作用保持**关闭**。

## P1-03 恢复路径 `retryAllowed=false` 且预算有余量待决说明（2026-12-08）

- **问题**：当 `recover()` 遇到 `retryAllowed=false`、`replaySafe=true`、`attempt_count < maximumAttempts`、租约已过期且旧事务已确认结束时，WP-03 V0.3 §2.5 仅定义了 `RECOVERY_NOT_REPLAY_SAFE` 与 `RETRY_BUDGET_EXHAUSTED` 两个恢复终态码，未定义“策略禁止重试但预算未耗尽”的终态 Outcome 码。
- **当前安全处理**：`ControlPlane.recover()` 拒绝创建新 `Attempt`、拒绝伪造 `RETRY_BUDGET_EXHAUSTED`、拒绝擅自永久终止 Record/Attempt，返回 `Result.RETRY_BLOCKED` 保持安全阻塞（fail-closed）。
- **候选裁定方案（供负责人选择）**：
  - **方案 A（推荐｜版本化补充终态码）**：在 WP-03 后续版本中批准专用终态码（如 `RECOVERY_RETRY_DISALLOWED`），允许 `recover()` 在旧事务确认结束后将 Record/Attempt 置为 `terminal_failure` 并记录真实审计原因。影响：需变更 WP-03 枚举契约并补齐相应 API/审计测试。
  - **方案 B（策略约束规避）**：在审批操作策略时强制规定：凡 `retryAllowed=false` 的操作，其 `maximumAttempts` 必须配置为 `1`（或 `replaySafe=false`），使所有禁止重试操作在恢复时自然命中 `RETRY_BUDGET_EXHAUSTED` 或 `RECOVERY_NOT_REPLAY_SAFE`。影响：无需改 WP-03 契约，但需在 `Approval.policyFor()` 入口加校验。
  - **方案 C（保持阻塞等待人工/原处理者）**：维持当前 `RETRY_BLOCKED` 阻塞语义，不自动终止 Record。影响：若原进程崩溃，需人工运维介入解锁。

## 负责人授权集中整改 R1（2026-12-08）

负责人在本对话明确授权对集中整改事项全部推进，并要求不再逐项询问。以下为已采用的实现决策及其边界：

- **P1-03 / retryAllowed=false：** 采用方案 B。`Policy` 在 replaySafe=true 且 retryAllowed=false 时强制 maximumAttempts=1；replaySafe=false 仍按 `RECOVERY_NOT_REPLAY_SAFE` 终止。禁止策略与多余重试预算不再形成运行时悬挂组合。对应源码及单元测试已补充。
- **R-02：** 对 405/406/413/415 保留原 HTTP 状态，并使用明确的传输层错误码；不复用 400 `VALIDATION_ERROR`。WP-03 冻结原件未改。
- **R-04 发送端身份：** 在表 56 既有 `payload_bytes` 列中存储 UTF-8 `oa-outbox-event/v1` JSON envelope（当前迁移类型为 `MEDIUMBLOB`），持久化并读回 immutableEventRef；不增加表/列、不改变 63 表统计。
- **R-04 接收端去重：** 仍未完成。现有 63 张表没有可安全承担接收方“event_key + 业务效果同事务提交”的位置，也没有真实接收端实现。不得把发送端 envelope、内存 HashSet 或接口契约写成接收端持久化去重。所有外部副作用继续关闭。
- **JDBC 事务关闭异常：** 已补充 commit 成功后 close 失败的 `TransactionCommittedCloseFailure` 分类，防止调用方把已提交事务误认为可安全重试；已增加回归测试源码。

本轮仅进行 GitHub 分支源码/测试/文档修改。Maven/JUnit、真实 MySQL、真实并发、容器传输头、接收端持久化副作用仍未执行；G0-05/G0-06 的精确环境和数据库操作授权继续按 WP-07 专项门禁执行。

## ChatGPT 独立复审 R2 补充（2026-12-08）

- **恢复证据锁边界**：`ControlPlane.recover()` 先在短事务中取得并释放 Record→Attempt，再调用 RecoveryEvidence，最后重新取得 Record→Attempt 并复核 current_attempt/lease/状态；`recordFailure()` 也在独立失败控制事务前读取证据。避免在持有 Record 行锁时用第二物理连接读取同一 Record 造成锁等待环。
- **JDBC 权威读回适配器**：`JdbcControlStore` 已实现 `ControlPlane.RecoveryEvidence`，使用 `VerifiedConnections` 在独立连接上按 Record→Attempt 执行 `SELECT ... FOR UPDATE`；只有同一 scope/hash/record/current_attempt 均仍为 processing 才返回 `ENDED_WITHOUT_COMMIT`，其他形状 fail closed。
- **验证边界**：新增 JDBC 读回状态测试与 evidence 锁边界测试源码；Maven/JUnit 仍 Not Run。实际 `VerifiedConnections` provider、WP-06 物理身份验证、重连、双连接及 RACE-15-D 仍待 G0-05/G0-06 专项授权与真实环境执行。
- **P1-02 不变**：接收端持久化去重仍无安全既有落点/真实接收端；所有真实外部副作用继续关闭。

## Codex 最终源码整改后的未决事项（2026-12-08）

源码/测试固定提交 `18d5bc500fa1b448874c50157939d80749b87034`。前面的 P1-03 方案分析是历史记录，L-024 已批准并保留方案 B。R-02 的传输状态由 L-024 决定，仍需真实容器验证。

- **P1-02** 保持未关闭。真实接收端、原生幂等或接收方事务账本仍待裁定和验证。表 56 及测试替身能验证发送投影，外部副作用保持关闭。
- **R-05 / R4** `LabVerifiedConnections` 已实现验核逻辑。实际物理连接来源、独立来源证据和受控配置均未接线。真实连接、重连、旧事务结束、零残留和权威结果读回需 G0-06 与 RACE 证据。业务回调只能使用受控 JDBC 句柄和经审 SQL。
- **R1–R3 / R5** 仍须批准摘要编码和值匹配向量、幂等 Header 字符与长度、运行策略与时钟、event_key 构造、Admission 白名单和旧行策略。未启用业务 API、调度或实际接收端。
- **退出门禁** 真实 A-02.1 A-02.2 验收及负责人批准未完成。Maven/JUnit、MySQL 与并发均 Not Run，A-03 未启动。 [本轮交付及前置核对](P02A_A02_CODEX_FINAL_REMEDIATION_REPORT.md)
