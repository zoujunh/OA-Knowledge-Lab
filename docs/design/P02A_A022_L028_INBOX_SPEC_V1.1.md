# L-032｜Transactional Inbox 验收补充 V1.1

V1.1 补充 [V1.0](P02A_A022_L028_INBOX_SPEC_V1.0.md) 的验收边界。正式依据为 [L-032 D01～D05](../DECISIONS.md)、WP-07 §5.3/5.4 与 WP-08 §4.3。

| 验收对象 | A-02.2 | B-07 与适用正式入口 |
|---|---|---|
| Record/Attempt/Outcome、Guard 与实际锁闭包 | 真实事务及完整适用合成闭包 | 集成共享控制面，核验完整正式业务锁闭包 |
| 非空 Snapshot/Entry/Ref、PublicationEvent、同步失效 | 合规合成来源及真实原子提交，覆盖旧事务整笔回滚 | 按入口合同核验正式身份与发布事件 |
| Inbox/Outbox | 同库合成效果、接收账本及回执重投 | 正式来源、消费权限和派生效果另验 |
| Release、EvidenceAnchor、WikiContribution、InputReference | 适用合成范围之外 | G0-10、D-RELEASE-01、适用正式贡献链为强制门禁 |

合成 RACE-15-D 以同一 fixture 实测 Record 阻塞、锁释放、恢复资格与唯一终态、后继独立业务提交、已提交收件、回执丢失及租约重投。独立读回验证当前归属、旧业务零残留、同步失效和唯一派生效果。

| 用例 | 证据类型与通过要求 |
|---|---|
| INBOX-09A | 契约不变量加实库交错。已提交的合法 PublicationEvent 与 TopicGeneration 在同库原子推进。单调代次及权威 current-read 保证事件代次至多等于当前代次。实测暂存不可见、回滚零残留、提交共同可见及历史代次关系。 |
| INBOX-09B | 真实已提交 Outbox 携带合法编码的未来代次但缺匹配权威事件。来源核验后拒绝，收件与效果均为零。 |
| INBOX-09C | 已核验数据库事务与显式测试 Domain 注入。通用 Inbox 进入未来分支，回滚并返回 RETRY。调用一次，无效果或收件。 |
| INBOX-09D | 真实 Outbox 发送状态机，加受控 RETRY 回执。核验 backoff、同键同摘要、更新 fence、预算耗尽死信及无账本副作用。 |

既有 12 表非空恢复仅证明实际恢复点。L-028 物理模型与十份迁移原件继续适用。Release、正式 B-07/B-08、未批准写入口、API-10 及跨资源效果保持关闭。
