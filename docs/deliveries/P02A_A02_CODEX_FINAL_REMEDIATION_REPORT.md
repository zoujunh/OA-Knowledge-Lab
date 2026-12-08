# P02a / A-02｜Codex 最终源码整改交付

[Codex Plus/后端整改和交付] [P02a / A-02] [e4db99763a0db571f03fbbcded9abaf39948fd4b]

**状态：源码整改已提交，真实验证与负责人验收待完成。A-03 未启动。**

- PR #8 接手基线 `e4db99763a0db571f03fbbcded9abaf39948fd4b`，Base 为 PR #7 `5c8caa41ece5a2f9486222825d5d866a5387cf39`。本轮源码、测试固定提交 [`18d5bc500fa1b448874c50157939d80749b87034`](https://github.com/zoujunh/OA-Knowledge-Lab/commit/18d5bc500fa1b448874c50157939d80749b87034)。最终报告提交及 PR HEAD 由 GitHub 交接记录固定。
- 规范依据 [WP-02 物理模型 §§5–7](../design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md) · [WP-03 §§2.5–2.7](../contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md) · [WP-06 §§8.4–8.5](../design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.4.md) · [WP-07 §§5、8.1、10](../tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md) · [WP-08 §§4.3、7](../acceptance/P01_IMPLEMENTATION_TEST_MATRIX_V0.2.md) · [L-022～L-024](../DECISIONS.md) · [ChatGPT R2 独立审查](../reviews/P02A_CHATGPT_INDEPENDENT_REVIEW_R2.md)。

## 缺陷与处理

| 项 | PR #8 基线发现 | 本轮处理与验证边界 |
| --- | --- | --- |
| R-02 HTTP | L-024 已批准保留 405/406/413/415，并定义传输层错误码。代码只处理 ERROR dispatch，400 仍专用。 | 核对控制器和 MockMvc 夹具，保留实现。真实容器、405 Allow 等头部和协商行为待验证。 |
| R-04 envelope | 字节经过严格 UTF-8 检查后，Jackson 仍从原始字节自动探测编码。独立身份 accessor 原先核对结构化投影而未核对原始字节摘要。 | Jackson 只解析严格 UTF-8 解码后的字符串。身份 accessor 和投递共享摘要与投影校验，UTF-16、错误摘要或投影不被接受。 |
| R-04 Lease 与死信 | 摘要字段形状损坏可能导致构造 Lease 失败后回滚并重复领取。替代 Store 也可能回错行。 | JDBC 在 PK 行锁内验证已存字段，坏数据写入 PAYLOAD_INTEGRITY 死信，预算/fence 耗尽写入 DELIVERY_BUDGET。活动 Lease 仍受 fence、到期和已持久化投影 CAS 约束。Pump 拒绝不匹配的行 ID，不发回执。时间值显式与 DATETIME(6) 对齐，拒绝舍入后无有效时长的租约。真实时钟、锁等待、重领和回执丢失待实测。 |
| JDBC 生命周期 | 原代理限制 JDBC API，但对象可越过回调或跨线程使用，业务代码也可尝试从 SQL 路径结束事务。 | 事务对象和子 JDBC 句柄仅在同线程回调内有效，仅允许已准备的单条 SELECT/INSERT/UPDATE/DELETE，阻断原始 Statement、CallableStatement 和替换已准备 SQL。此约束用于受信仓储，运行环境仍须最小授权账号及受审 SQL。未知 commit/rollback 及已确认提交后的 close 分类延续，并覆盖驱动抛出的 RuntimeException 分类。 |
| R-05 连接身份 | VerifiedConnections 只有注入契约，无 SQL 校验实现。 | 新增离线、未接线验核器，对每次取得的物理连接查询实例、schema、有效账号、登录身份、会话参数，并要求独立来源证据。不匹配即关闭，无回退。实际物理连接来源、独立证据提供者、可信配置与环境实证仍待专项授权。 |
| R4 恢复证据 | 第一短事务释放 Record 锁，证据事务再锁定，最终事务原先只比对 Attempt 标识，且有结果字段的异常 processing 形状仍可能取得证据。 | 权威读回拒绝结果或失败字段异常的 processing；恢复二次锁定比较 Record、Attempt、hash 与状态、租约；失败证据未确认返回 NO_OP。现有成功或终态仍按可见性重放。缺少实际旧事务结束与无残留的实验记录，RACE-11/15/15-D 未执行。 |
| P1-03 / P2-02 | L-024 已采用单次预算；全序锁 Key 私有构造和编码验证已在旧提交落位。 | 保留已批准路径及旧测试。锁次序保持 Record→Attempt→Guard→业务实体→事件，TopicMappingManifest (85,0)，未引入新层或参数默认。 |
| P1-02 / R1～R3、R5 | 发送端表 56 与接收端效果分属不同事务，生产 Admission、版本化 request_hash、幂等头策略和运行配置仍待裁定或接线。 | P1-02 保持阻塞，外部副作用关闭。现有 envelope 和唯一 event_key 能保留发送身份，不证明接收端持久化。需批准生产事件类型、元数据白名单、key 构造、历史行处理、租约/预算/退避及原生幂等或接收方账本方案。 |

## A-02 分项及实际证据

| 分项 | 已完成 | 未执行或未达到 |
| --- | --- | --- |
| A-02.1 | 只读命令 `node backend/db/verify-migrations.mjs` 退出 0。DB-00～05 为 16/8/12/13/11/3；63 表含 7 辅助，核对字段、CHECK、PK/UK/索引与 4 生成列。FK-01～03 为 102/15/12；129 RESTRICT FK，59 复合，父 UK、顺序、类型和 WP-07 附录一致。 | MySQL 8.4 实际 CREATE/ALTER、字典、循环 FK 和中断恢复 Not Run。DDL 批次已定义，部分成功后需对账恢复。 |
| A-02.2 | Record/Attempt、唯一 Audit Outcome、事务 Outbox、投递摘要、Lease/CAS 和恢复源码已复核。Node 文本检核退出 0，WP-07 实现锁表 28/28，Audit 与 Outbox SQL 绑定数 14、12。 | 真实事务、锁竞争、回滚、未知提交和跨进程恢复 Not Run。P1-02 未实现；未接线业务 API、调度器、真实连接或 receiver。 |
| Java 测试及构建 | 新增 9 个测试方法。覆盖 Record 换绑、连接会话核验、逃逸句柄、原始 SQL 生命周期、损坏记录死信、UTF-16、摘要校验与错绑 Lease。补充已有亚微秒用例。 `git diff --check` 已执行。 | Maven、Wrapper、依赖下载、Java 编译、JUnit、Spring Boot 与真实容器 HTTP 均 Not Run。历史测试报告只作为旧版本记录。 |
| 环境验证 | Git 基线、源码与规格对账完成。 | Windows 实例配置、真实连接/重连、DDL/DML、真实并发、真实外部效果及数据操作均 Not Run。G0-05、G0-06 尚未授予本轮专项操作。 |

## A-03 启动前置核对

| 前置项 | 当前结论 |
| --- | --- |
| A-02.1 退出，A-02 阶段负责人验收及适用 G0 门禁 | 未满足。本次交付供 ChatGPT 最终独立复审，真实验证与验收待完成。 |
| A-03.1 只读范围 | WP-07 §8.1 直接依赖 A-02.1。验收和适用许可后仅实现 Principal、Guard、Policy/ACL 读取及 Capability 派生，按 WP-04 对未批准映射默认拒绝。 |
| A-03.2 写路径 | 等 A-02.2、A-03.1、B-01 组件验收。需 WP-04 对应角色映射批准、完整正反依赖与同事务同步失效证据。未满足前写入口关闭。 |

## 完整变更清单

相对于本轮接手基线，共 12 个文件。PR #7 与 ChatGPT 原审查报告作为历史依据。

- `backend/src/main/java/com/oaknowledgelab/backend/persistence/ControlPlane.java`
- `backend/src/main/java/com/oaknowledgelab/backend/persistence/JdbcControlStore.java`
- `backend/src/main/java/com/oaknowledgelab/backend/persistence/LabVerifiedConnections.java`
- `backend/src/main/java/com/oaknowledgelab/backend/persistence/OutboxDelivery.java`
- `backend/src/main/java/com/oaknowledgelab/backend/persistence/OutboxEvent.java`
- `backend/src/test/java/com/oaknowledgelab/backend/persistence/ControlPlaneTest.java`
- `backend/src/test/java/com/oaknowledgelab/backend/persistence/JdbcControlStoreTest.java`
- `backend/src/test/java/com/oaknowledgelab/backend/persistence/LabVerifiedConnectionsTest.java`
- `backend/src/test/java/com/oaknowledgelab/backend/persistence/OutboxDeliveryTest.java`
- `docs/PROJECT_STATUS.md`
- `docs/deliveries/P02A_A022_OPEN_ISSUES.md`
- `docs/deliveries/P02A_A02_CODEX_FINAL_REMEDIATION_REPORT.md`

[未决事项](P02A_A022_OPEN_ISSUES.md) · [历史测试报告](P02A_A02_TEST_REPORT.md) · [PR #8](https://github.com/zoujunh/OA-Knowledge-Lab/pull/8)
