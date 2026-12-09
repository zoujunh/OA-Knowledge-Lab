# P02a / A-01/A-02｜Codex 集中整改交付报告

[Codex Plus/后端整改与静态自检] [P02a / R-02、R-04] [2835a05019cb984deeb72b82adbac7d9fe3b1686]

## 四项结果

| 范围 | 修改或结论 | 固定交付证据 |
| --- | --- | --- |
| R-02 | 仅保留 400 的 VALIDATION_ERROR；405/406/413/415 暂走通用 500。统一 envelope 和服务端 traceId 保留。正式 4xx 传输策略待负责人确认。 | [R-02 Commit bb195b7](https://github.com/zoujunh/OA-Knowledge-Lab/commit/bb195b78c46395256e42b85422f71629c19d5ea9) · [矩阵和测试](P02A_R02_HTTP_ERROR_MAPPING_REMEDIATION.md) |
| R-04 | 回执 CAS 增加已持久化事件身份投影。独立 immutableEventRef 无法可靠从现有行恢复；仍有技术阻塞。候选方案见专题文档。 | [R-04 Commit cb759da](https://github.com/zoujunh/OA-Knowledge-Lab/commit/cb759da09e7cd5e6d88042da2648a2f2f0d711ac) · [生命周期和阻塞](P02A_R04_OUTBOX_EVENT_IDENTITY_REMEDIATION.md) |
| A-02.1 | 静态对照九份 SQL，63 张表（56 + 7）、129 条 FK（59 条复合）、4 个生成列；迁移顺序与恢复边界已记录。 | [迁移自检](P02A_A021_STATIC_REVIEW_UPDATE.md) |
| A-02.2 | 静态核对 28 项锁排名、5 类复合 key、Attempt、恢复、事务和 Outbox；P1-03 与 P2-02 历史整改保留。剩余缺陷按严重度登记。 | [事务控制面自检](P02A_A022_STATIC_REVIEW_UPDATE.md) |

## 测试报告与实际改动

| 分类 | 内容 | 状态 |
| --- | --- | --- |
| A 测试代码 | LabWebTest 覆盖错误派发和未知状态；OutboxDeliveryTest、JdbcControlStoreTest 覆盖重投、过期、隔离、投影绑定与 JDBC mock。 | 已编写 |
| B 静态检查 | node backend/db/verify-migrations.mjs 退出 0；Node 只读文本对账退出 0，覆盖 HTTP 映射、12 个回执绑定、28 项锁排名；git diff --check。 | 已执行 |
| C Maven 与自动化测试 | Maven、Wrapper、依赖下载、编译、JUnit 实际执行、Spring Boot 启动。 | Not Run |
| D MySQL 与外部效果 | MySQL、DDL/DML、真实并发/事务/恢复、真实接收端、外部 API 和 Outbox 外部副作用。 | Not Run |

三个生产 Java 文件、三个测试 Java 文件和五份整改文档构成交付。生产变更限于 `LabErrorController.java`、`JdbcControlStore.java` 和 `OutboxDelivery.java`。SQL、WP-02～WP-09、正式决策、已存在的 review 分支及原检出中的未跟踪文件均未改动。新分支从固定基线创建，最终文档 Commit 由 GitHub 回读和交接回执记录。

## ChatGPT 独立复审索引

本轮整改相对于 `review/p02a-a02-independent-review` 固定基线 `2835a05019cb984deeb72b82adbac7d9fe3b1686` 审查。既有九份 SQL、控制面及冻结规格随整改分支完整提供。以下链接在固定 Commit 打开本报告时解析到同一快照。

| 范围 | 实际文件 |
| --- | --- |
| R-02 | [LabErrorController](../../backend/src/main/java/com/oaknowledgelab/backend/web/LabErrorController.java) · [LabWebTest](../../backend/src/test/java/com/oaknowledgelab/backend/web/LabWebTest.java) |
| R-04 | [OutboxEvent](../../backend/src/main/java/com/oaknowledgelab/backend/persistence/OutboxEvent.java) · [OutboxDelivery](../../backend/src/main/java/com/oaknowledgelab/backend/persistence/OutboxDelivery.java) · [JdbcControlStore](../../backend/src/main/java/com/oaknowledgelab/backend/persistence/JdbcControlStore.java) · [OutboxDeliveryTest](../../backend/src/test/java/com/oaknowledgelab/backend/persistence/OutboxDeliveryTest.java) · [JdbcControlStoreTest](../../backend/src/test/java/com/oaknowledgelab/backend/persistence/JdbcControlStoreTest.java) |
| A-02.1 | [DB-00](../../backend/db/migrations/DB-00__stable_roots.sql) · [DB-01](../../backend/db/migrations/DB-01__raw_document.sql) · [DB-02](../../backend/db/migrations/DB-02__mapping_and_scope.sql) · [DB-03](../../backend/db/migrations/DB-03__wiki.sql) · [DB-04](../../backend/db/migrations/DB-04__retrieval_and_run.sql) · [DB-05](../../backend/db/migrations/DB-05__outcome_and_outbox.sql) · [FK-01](../../backend/db/migrations/FK-01__acyclic.sql) · [FK-02](../../backend/db/migrations/FK-02__cycle_base.sql) · [FK-03](../../backend/db/migrations/FK-03__cycle_pointers.sql) · [只读核对器](../../backend/db/verify-migrations.mjs) |
| A-02.2 | [ControlPlane](../../backend/src/main/java/com/oaknowledgelab/backend/persistence/ControlPlane.java) · [LockPlan](../../backend/src/main/java/com/oaknowledgelab/backend/persistence/LockPlan.java) · [ControlPlaneTest](../../backend/src/test/java/com/oaknowledgelab/backend/persistence/ControlPlaneTest.java) · [LockPlanTest](../../backend/src/test/java/com/oaknowledgelab/backend/persistence/LockPlanTest.java) |
| WP-02 | [物理模型 V0.2 R1](../design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md)，迁移对照、表 52～56、事务和锁序 |
| WP-03 | [API 实施矩阵 V0.3](../contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md)，§2.2、§2.5～§2.7、§2.9 |
| WP-06 | [Windows 环境手册 V0.4](../design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.4.md)，§5 构建门禁、§8 Lab 实例身份与数据库验收、§13 命令授权 |
| WP-07 | [实施分解 V0.3-R2](../tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md)，§5 迁移与事务控制、§10 专项授权、附录 A 的 FK 与锁序 |

历史 A-02 构建记录保留供追溯，当前整改没有运行 Maven 或 JUnit。 [原 A-02 测试报告](P02A_A02_TEST_REPORT.md)

## 待决与停止条件

R-02 需要负责人批准缺省状态的正式传输策略。R-04 需要批准事件身份/白名单、旧行兼容和接收方事务边界，外部副作用继续关闭。下一步由 ChatGPT 独立复审。G0-05、G0-06 尚无专项授权，A-03 未启动。

## ChatGPT 独立整改 R1｜代码补强与状态重判（2026-12-08）

> 本节为本轮独立补强后的有效状态；文档前部 Codex 初始交付汇总保留为历史基线，不能覆盖本节。

负责人已明确授权集中整改。本轮从 PR #7 固定交付 HEAD `5c8caa41ece5a2f9486222825d5d866a5387cf39` 派生独立分支 `fix/p02a-chatgpt-review-r1`，保留 PR #7 原始分支和提交历史。

### 实际修改

| 问题 | 本轮处理 | 证据文件 |
|---|---|---|
| JDBC commit 后 close 异常 | commit 已确认后若 Connection.close 失败，抛出 `TransactionCommittedCloseFailure`（committed=true），禁止将已提交事务误判为可重试；rollback 后 close 异常附加为 suppressed，不覆盖原始业务异常 | `JdbcControlStore.java`、`JdbcControlStoreTest.java` |
| retryAllowed=false 与剩余预算不一致 | 采用方案 B：replaySafe=true 且 retryAllowed=false 时，Policy 强制 maximumAttempts=1；无效策略在预约前 fail-fast。replaySafe=false 仍使用既有终态码 | `ControlPlane.java`、`ControlPlaneTest.java` |
| Outbox immutableEventRef 不可读回 | 使用表 56 既有 `payload_bytes` 存储列持久化 UTF-8 `oa-outbox-event/v1` JSON envelope；当前迁移将列定义为 `MEDIUMBLOB`，JDBC 以 `setBytes/getBytes` 原样往返；payload_hash 对完整原始字节计算 SHA-256；JDBC 使用 `setBytes/getBytes`；测试源码覆盖字节篡改拒绝、重复字段/尾随 JSON 和投影错配 | `OutboxEvent.java`、`OutboxDelivery.java`、`OutboxDeliveryTest.java` |
| HTTP 405/406/413/415 被错误降为 500 | 保留原传输状态，分别使用明确的传输层错误码；不复用 400 `VALIDATION_ERROR`；未修改冻结 WP-03 原件 | `LabErrorController.java`、`LabWebTest.java` |

### 当前证据边界

- 新增/调整了回归测试源码，但本轮未运行 Maven、JUnit 或 Spring Boot。
- GitHub Actions 对本轮 head commit 未返回 workflow run；不能声称 CI 通过。
- 未连接 MySQL，未执行 DDL/DML、迁移、真实事务、并发或恢复测试。
- 未调用真实接收端或外部 API。

### 仍未关闭的硬阻塞

1. **P1-02 接收端持久化去重仍未完成。** 当前没有获批的接收端存储位置，也没有真实接收端实现。发送端 envelope 不能代替“接收端 event_key 与业务效果在同一权威事务原子提交”。所有外部副作用继续关闭。
2. **G0-05 环境/构建门禁**与 **G0-06 MySQL 实例、schema、账号、迁移、DDL/DML、备份门禁**继续按 WP-07 专项授权执行。本轮未进行本机环境或数据库操作。
3. 405 的 `Allow`、406 内容协商及 413/415 容器/代理链路仍需真实 Servlet 容器验证。
4. A-02.1 的 63 表/129 FK 目前仍只有静态证据；A-02.2 仍缺真实 MySQL 事务、锁竞争、死锁与恢复证据。

### 状态结论

本轮代码整改已提交至独立分支，**不等于已构建、已测试、独立审查通过或负责人最终验收**。在 Maven/JUnit 回归、接收端持久化去重决策与实现、G0-06 真实数据库验证完成前，不将 P02a/A-02 标记为可正式启动下一依赖阶段。
