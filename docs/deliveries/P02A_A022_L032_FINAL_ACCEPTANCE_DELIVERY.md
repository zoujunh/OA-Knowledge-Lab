# P02a / A-02.2｜L-032 最终实库执行交付

[Codex Plus / 后端实施与验证] [P02a / A-02.2] [6930d379d4a20adfec53bab3099b0d131d602fa7]

管理基线 `02985bb6560678a802bf228d65f2a50fc736be16`。执行状态 **READY FOR FINAL INDEPENDENT REVIEW**，待 ChatGPT（03）独立复审及负责人验收。正式 B-07 发布及完整 Release 贡献链的后续门禁沿用原规格。

## D01～D05 执行对账

| 决策 | 实际结果 |
|---|---|
| D01 | 真实合成 RACE-15-D，通过非空来源、适用闭包、锁及连续事务证据。Release、EvidenceAnchor、WikiContribution、适用 Claim/Attestation 与修订 Scope 属正式业务验收，当前单来源合成场景无其适用记录。 |
| D02 | 09A～09D 分项通过。证据类型依次为同库真实交错、实库错误来源负例、受控组件注入与真实回滚、实库发送预算。 |
| D03 | 回读已启动服务与实际监听，逐物理连接核验身份，三个此前未运行的方法全部通过。最终权限以实际 SHOW GRANTS 回读收口。 |
| D04 | [V1.1 补充规格](../design/P02A_A022_L028_INBOX_SPEC_V1.1.md) 和本轮矩阵已版本化，V1.0 原件和历史证据保留。 |
| D05 | 原 PR #13 集中交付，现有结构及正式业务门禁受保护。 |

## 合成 RACE-15-D 与 INBOX-09

`L028ReceiverMysqlTest.syntheticPublicationRollsBackBeforeRecoveryAndDelivery` 使用 `L028SourceClosure` 装载已批准的合成 Principal、Policy/PrincipalMapping Guard、文档版本、Scope/ACL/Policy、审核、映射、WikiBuild 及非空 Snapshot/Entry/Ref。真实 InnoDB 锁图关联旧事务、等待者、Record 的唯一键和实际锁模式。独立连接在旧事务未提交、回滚接管及后继发布后分别读回代次和事件关系。恢复请求重试保留同一个后继 Attempt。独立读回确认旧 Attempt 为 abandoned、后继为 succeeded、Record 指向后继。迟到旧 owner 无法写入。

同一 fixture 在发布后独立提交 Inbox 收件与派生效果。第一条成功回执通过代理故障丢弃，实际发送租约到期后以同一键与摘要重投。持久账本返回 DUPLICATE，旧 fence 被拒绝，Outbox 最终 delivered，现行活动索引保持 ready，旧索引在发布事务已停用后才进入合成 orphan。真实连接及事务号见实库日志。

| 用例 | 实际证据 |
|---|---|
| INBOX-09A | 同一 RACE 场景检验暂存事件不可见、回滚后 publication generation 为 1、后继提交后为 2、已提交事件无大于主题当前代次的行。后续独立用例还推进到 3，旧收件保持 DUPLICATE/STALE。 |
| INBOX-09B | `futureClaimWithCommittedOutboxButWrongAuthorityIsRejected` 持久化真实 Outbox，对声称未来代次但指向代次 2 的权威事件拒绝，零收件、零接收效果。 |
| INBOX-09C | `injectedLowerAuthorityTriggersOneRollbackAndRetry` 令测试 Domain 返回 1，实际事件 2。接收事务回滚一次，RETRY，无 apply 及收件。权威代次差异为受控注入。 |
| INBOX-09D | `realOutboxBackoffAndBudgetRejectExpiredFence` 真实 Outbox 在 backoff 内拒绝领取，第二次使用相同键/hash 和增长 fence，旧 fence 被拒绝，耗尽后为 `DEAD_LETTER / DELIVERY_BUDGET`。回执为受控 RETRY。 |

## 构建、权限与范围

- `Test-Fixture.ps1 -LocalStandardInput -FullBuild` 使用既有固定 JDK 17、Maven 3.9.9 离线执行 `clean verify`。176 总计，174 通过，0 失败，0 错误，2 跳过，退出 0。跳过 `A022DictionaryTest` 与 `A022MysqlRuntimeTest` 以保护历史目标，既有证据保留。新目标适用用例均已执行。跨主题负例首轮因 fixture Outbox 键重叠提前失败，失败日志已保留，修正后同时配置合法已提交错主题权威来源并通过。
- MySQL84Lab 8.4.13 在 127.0.0.1:3307，使用固定 CA 和 TLS VERIFY_IDENTITY。按连接和会话验证 UUID、版本、端口、路径指纹、账号、page size、Schema、SQL mode、时区、隔离级和 FK checks。当前实施/恢复字典均零差异。历史63表与扩展64表静态和变异测试通过。无需新增 DDL。
- Fixture 与 Diagnostic 已撤权并锁定，Receiver 保留 Inbox SELECT/INSERT 及 Outbox SELECT。真实 Inbox UPDATE/DELETE 均拒绝。Restore 写身份维持锁定，Observer 与 Restore 读取者只读。同一实库运行前后读取实际 grants，历史六表账号保持原授权范围。
- 恢复验证覆盖早前的 12 个实有数据表及恢复点。重新核验恢复库字典、既有收件及派生效果，并在独立 JVM 读回持久终态。该恢复点的覆盖范围截止于历史快照。
- 实际 MVC 只注册 health/error。打包启用与关闭 JDBC 配置均受控启动，环回健康 200，写方法返回 405。关闭 JDBC 配置的应用进程未建立 3307 连接。两次临时应用均停止，MySQL84Lab 继续运行。
- 目标 UK1062 依旧通过首次空收件观察注入来触发真实 MySQL INSERT 冲突。未知提交为 JDBC 代理故障注入。abort 失败路径实测继续返回未知，禁止读回和重放。

[最终退出矩阵](../../experiments/evidence/p02a-a022-l032-final-closure/GATE_MATRIX.md) · [实库构建](../../experiments/evidence/p02a-a022-l032-final-closure/LIVE_MAVEN.log) · [SHA-256](../../experiments/evidence/p02a-a022-l032-final-closure/SHA256SUMS.txt)
