# P02a / A-02.2｜L-028 续执行交付

[Codex Plus / 后端实施与验证] [P02a / A-02.2] [ce28df8f6d603a3eaad653bc053060326544b0eb]

基线 `f45f823e0629437c662faebc3db7eea1eaff33ae`。A-02.2 仍为 **BLOCKED**。本轮取得了非空领域合成子场景、InnoDB 锁鉴证、接收异常及授权收口证据。完整验收仍受正式 Release/证据锚点、未来事件契约和最新实库回归限制。

## 六项审查整改

| 项目 | 状态 | 证据 |
|---|---|---|
| R01 完整 RACE-15-D | BLOCKED | 实测非空 Snapshot/Entry/Ref、Policy/PrincipalMapping Guard、ACL、文档审核、Build 审核、四连接 InnoDB 阻塞、分段提交及同场景重投。正式 Contribution/EvidenceAnchor/Release 链和完整闭包仍缺。 |
| R02 权威失效及异步隔离 | PASS | 同一发布事务推进 generation 和双指针并使旧索引 stale。接收端测试的派生效果只将已失效旧索引标为 orphan。写入后故障回滚仍保留提交后的 stale 权威底线。 |
| R03 权威身份 | BLOCKED | 锁内读回主题、Build、活动和目标索引、Guard、PublicationEvent 以及合成来源快照。活动索引拒绝已实测。新增反例只编译。完整贡献闭包和全部负例待验证。 |
| R04 接收错误与恢复 | BLOCKED | 真实 1213、1205、应用级目标/非目标 1062、提交未知有/无终态、暂存 Outbox/PublicationEvent 不可见、非 replay-safe 及一尝试预算已取证。真实未来事件的批准契约仍缺，最新三个实库方法尚未执行。 |
| R05 限定非空恢复 | PASS | 先前 12 表恢复点字典及持久收件复验通过。证据覆盖既有接收样本。新增非空发布夹具没有完成全量恢复。 |
| R06 证据与交付 | PASS | 新目录归档首次失败、真实 MySQL 构建、无数据库最新构建、权限、宿主及包启动证据。历史文档和证据保持可追溯。 |

## 权威动作与接收动作

| 业务动作 | 权威事务 | 接收事务 | 正式规格 |
|---|---|---|---|
| 合成发布后的可服务身份 | 持领域锁提交 generation、活动 Build/Index 双指针和 PublicationEvent。旧 Build 与 Index 在本次合成事务中先转 stale | 只接受可验证的提交来源。锁内检查活动/目标身份，活动索引拒绝 | [WP-07 §4.1–4.2](../tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md)，[L-028 D02/D-R02](../DECISIONS.md) |
| 已失效索引的合成清理效果 | 派生工作发出前确保旧代次不可服务 | 只对已失效的非活动目标写入测试用的 orphan 状态，并原子写 Inbox。失败整笔回滚，重投读回既有收件。该写法仅绑定合成测试处理器 | [WP-02 表 39–40](../design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md)，[L-028 增量规格](../design/P02A_A022_L028_INBOX_SPEC_V1.0.md) |
| 恢复控制 | 先证实旧事务结束。旧 Attempt、唯一失败 Outcome、新 Attempt 单独提交 | 接收端使用独立事务及其专用数据库身份 | [WP-07 §5.3](../tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md)，[WP-08 §4.3](../acceptance/P01_IMPLEMENTATION_TEST_MATRIX_V0.2.md) |

## 连续交错与剩余正式约束

`L028ReceiverMysqlTest.syntheticPublicationRollsBackBeforeRecoveryAndDelivery` 加载了合成 Principal、角色成员、两个 Guard、已发布文档版本、独立审核者、访问绑定、ACL、Policy、来源和主题映射历史、两个非空 Build 快照及 Entry/Ref、Build 校验/审核与候选索引。各快照的 bytes 与 hash 从确定性合成投影计算，并经真实 FK 装载及锁中读回。测试载体仅用于隔离的非生产发布形状。

同一测试先写旧 PublicationEvent/Audit/Outbox 并保持未提交，再以独立接收和读回连接验证来源不可见。观察连接从 `data_lock_waits`、`data_locks`、`threads`、`INNODB_TRX` 关联实际 Record UK 锁、两端事务、锁模式和记录身份。旧事务回滚并释放锁，恢复事务提交唯一失败 Outcome 与新 Attempt，后继事务另行提交。后继投递成功入账后注入丢失回执，真实 Outbox 在新租约上重投，持久账本返回 DUPLICATE，旧 fence CAS 拒绝，活动索引保持 ready。原始日志含同一 fixture、Record、Attempt、连接和事务 ID 及观察到的显式与隐式锁。完整 G0-10 发布闭包及其隐式锁尚未取得。

按 WP-07 §4.2 的正式发布写链，`wiki_contribution` 通过 `fk_38_3` 指向 `evidence_anchor`，后者经 `fk_7_1` 指向 `release_version_member`，该成员通过 `fk_57_1` 指向 `dataset_release`。本轮独立读回确认 Lab 没有 Release 行，G0-10 与 D-RELEASE-01 仍未裁定。任务禁止伪造 Release，因此未装载该贡献链。单文档无修订关系的子场景无 AmendmentScope/ScopeReview 适用行，也无 Claim/Attestation 的已授权发布贡献。要关闭完整门槛，需要已批准的合成 Release/成员/证据锚点方案，或正式明确该验收采用不要求贡献的发布形状。

未来代次的既有受控事件仅认已提交 `PublicationEvent`。当前权威事务对同一主题原子提交 PublicationEvent 和 TopicGeneration。本接收器从同一主库 current-read，所以正式可达状态中同主题已提交事件代次不会超前于权威代次。未来 RETRY 分支留在通用接收框架。实际达成该用例需要批准可在切换前独立提交的权威来源契约，或明确在当前事件契约下按不可达验证。

## 验证与环境

- 实库源码基线 `ce28df8f6d603a3eaad653bc053060326544b0eb`。JDK 17 / Maven 离线 `clean verify`，总计 168，166 通过，0 失败，0 错误，2 跳过，退出 0。跳过的是保护旧目标的 `A022DictionaryTest` 和 `A022MysqlRuntimeTest`。
- 接收 1213 的 SQLState 为 40001，日志记录真实死锁双方、受害连接、回滚与第三条物理连接重试。目标 UK 1062 以一次受控空收件读回注入进入实际 INSERT，MySQL 返回真实 23000/1062，旧事务回滚，新物理事务锁读已有 STALE。主键 1062 通过代入预先占用的主键触发实际 SQL 错误，无错误重试或效果残留。
- 未知提交无终态使用在 COMMIT 到达 MySQL 前失败的代理。代码先 abort 不确定连接，测试在新会话确认旧会话消失，锁读无 receipt，保留未知错误。后续由测试显式执行新的交付。提交后故障则从持久终态恢复。两种故障均为测试注入。
- 后续三个新增实库负例未运行。主机读回发现 MySQL84Lab 为 Stopped，3307 未监听。根账号连接返回 08S01，未开出新管理会话。最后一轮成功授权的真实 SHOW GRANTS 和收回记录完整。Windows 启动服务返回权限错误。MySQL81 仅做服务与监听检查，未连接。
- 最新源码离线 `clean verify` 总计 171，144 通过，27 跳过，0 失败，0 错误，退出 0。跳过 2 个旧目标类和受环境开关保护的 25 个实库方法。打包 JAR 在 JDBC 关闭配置下实启，环回健康 200，POST/PUT/PATCH/DELETE 均 405。MVC 枚举仍仅含 health/error。
- history63 与 inbox64 静态校验通过。迁移和字典变异校验以留存的真实字典重算，DB-06 及九份历史迁移保持原件。既有恢复库仍按 12 表快照报告，未将新 fixture 计入旧备份。

[最终退出矩阵](../../experiments/evidence/p02a-a022-l028-final-closure/GATE_MATRIX.md) · [SHA-256](../../experiments/evidence/p02a-a022-l028-final-closure/SHA256SUMS.txt)
