# P02a / A-02.2｜事务控制面静态自检更新

[Codex Plus/事务控制面静态自检] [P02a / A-02.2] [2835a05019cb984deeb72b82adbac7d9fe3b1686]

## 已核对的实现

- `ControlPlane.reserve/recover/current/succeed` 先锁 Record 再按 Record/Attempt 复合身份取得当前 Attempt，校验 request hash、记录状态和租约。不同 hash 冲突，成功/终态经过可见性复核再回放。成功在同一 JDBC 事务中写 Outcome、业务效果、Outbox、Attempt 和 Record。新 Attempt 由旧锁和唯一 processing 约束保护。 [ControlPlane L109–225](https://github.com/zoujunh/OA-Knowledge-Lab/blob/cb759da09e7cd5e6d88042da2648a2f2f0d711ac/backend/src/main/java/com/oaknowledgelab/backend/persistence/ControlPlane.java#L109-L225)
- `JdbcControlStore.inTransaction` 要求空闲已核验连接，失败回滚，COMMIT 或 rollback 未获确认时抛出 `TransactionOutcomeUnknown`。锁定 SQL 使用 FOR UPDATE；Outbox claim/finish 分成独立事务，接收调用在其外部，重投有效性依赖接收端。 [JdbcControlStore L19–105](https://github.com/zoujunh/OA-Knowledge-Lab/blob/cb759da09e7cd5e6d88042da2648a2f2f0d711ac/backend/src/main/java/com/oaknowledgelab/backend/persistence/JdbcControlStore.java#L19-L105) · [R-04](P02A_R04_OUTBOX_EVENT_IDENTITY_REMEDIATION.md)
- 逐项比对 WP-07 附录 A 的 28 个实体、layer/rank 和实现，TopicMappingManifest = (85, 0)，五类复合 key，维护闭包差异整笔回滚、禁止反向补锁。P2-02 私有构造器、严格 UTF-8、复合长度与 arity 检查及原测试仍保留。P1-03 历史 guard 保留，non-replay-safe 和预算耗尽与 retryAllowed=false 的充足预算分支互不冒用。 [LockPlan L18–105、L193–235](https://github.com/zoujunh/OA-Knowledge-Lab/blob/cb759da09e7cd5e6d88042da2648a2f2f0d711ac/backend/src/main/java/com/oaknowledgelab/backend/persistence/LockPlan.java#L18-L105) · [WP-07 附录 A](../tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md#附录-a固定-fk-与锁序静态对账)

## 剩余缺陷与复现条件

下列为源码推演，场景未实际运行。本轮未发现需按 P0 停止当前离线交付的新增问题。

| 优先级 / 项 | 源码位置 | 最小复现条件与影响 | 关闭或待决 |
| --- | --- | --- | --- |
| P1 / R-04、R5 | OutboxEvent.Identity/prepare L10–52；JdbcControlStore.enqueue/claim L161–201；OutboxDelivery.Lease/deliver L17–85 | 用分别有 immutableEventRef 的合法事件经 enqueue→claim；Lease 只能看到持久化投影，独立 ref 缺失。可检测的身份冲突回执也缺少。 | 发送端完成 CAS 已加固，R5 需批准规范和历史行策略，外发闭锁。 |
| P1 / P1-02 | OutboxDelivery.AtomicReceiver/deliver L35–84 | 让接收效果提交后丢失回执或进程退出，发送端只能在重领时重复调用。接收方接口不能证明业务效果和去重同事务。 | 审议接收方账本和权威边界，未来真实两会话验证。 |
| P1 / R4 | JdbcControlStore.inTransaction L54–81；ControlPlane.recover L144–182 | COMMIT 返回成功后 close 报错，现有 try-with-resources 仍可能返回 SQLException；COMMIT 应答丢失或回滚应答丢失只有异常分类，缺少权威读回协调者。 | 区分已提交后的资源清理失败与未知提交，按已核验独立连接读终态并确认旧事务结束。 |
| P1 / P1-03 | ControlPlane.recover L163–180 | 已过租约，确认旧事务结束，replaySafe=true，预算未尽而 retryAllowed=false。既有 guard 返回 RETRY_BLOCKED、不新建 Attempt，Record 仍 processing。常规 reserve 此后可继续读到 IN_PROGRESS。 | 保留历史修复；待负责人批准终态码、状态优先级及对外映射。 |
| P1 / R1–R3 | ControlPlane.Scope/Request/Policy/Approval L17–53、reserve L109–142；OutboxDelivery.Policy L44–57 | 接口输入尚未有生产入口绑定。提交格式正确但采用不同请求编码的 hash、格式不合法的 key 或无策略版本时，现有类型无法落实生产规则。 | 待版本化编码/键口径、版本和参数裁定，再接线并补向量。 |
| P2 / 权威锁接线 | ControlPlane.BusinessWrite L82–86、succeed L186–206；LockPlan.acquireBusinessClosure L214–234 | 提供未按 LockPlan 发现与锁闭包的调用者；接口要求不能证明 SQL 仓储、隐含 FK 锁和全事务重启确实走统一路径。 | 按每个应用入口接线，真实 MySQL 记录持锁会话和闭包变化。 |
| P2 / Lease 时钟证据 | ControlPlane.succeed L186–206；JdbcControlStore.claim/finish L173–227、instant L237–240 | 业务在 Guard 锁等待期间跨过租约边界，或 Java 亚微秒时点落到 DATETIME(6) 精度边缘。Record 锁阻止同时接管，但需要界定跨期限完成规则和同一时钟/舍入语义。 | 版本化规则后做同边界时刻、长等待和漂移测试，勿用 sleep 作正确性证据。 |
| P3 / 可观测性 | OutboxDelivery.deliver L65–84 | 无行可领、过期、回执 CAS 失败都可表现为 false。后续运维无法仅凭返回值区分状态。 | 后续批准监控时记录脱敏分类和回执/重领关联。 |

新增测试源码位于 `OutboxDeliveryTest.java`、`JdbcControlStoreTest.java`，仅用测试替身。B 项锁排名/arity 和 SQL 参数文本检查通过。构建、单测执行、真实 MySQL、并发及崩溃恢复为 Not Run。G0-05 与 G0-06 未授权。 [冻结 WP-03](../contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md) · [L-024 七项评估](../reviews/L-024_CODEX_FEASIBILITY_REVIEW.md)
