# P02a / A-01/A-02｜Codex 集中整改交付报告

[Codex Plus/后端整改与静态自检] [P02a / R-02、R-04] [2835a05019cb984deeb72b82adbac7d9fe3b1686]

## 四项结果

| 范围 | 修改或结论 | 固定交付证据 |
| --- | --- | --- |
| R-02 | 仅保留 400 的 VALIDATION_ERROR；405/406/413/415 暂走通用 500。统一 envelope 和服务端 traceId 保留。正式 4xx 传输策略待负责人确认。 | [R-02 Commit bb195b7](https://github.com/zoujunh/OA-Knowledge-Lab/commit/bb195b78c46395256e42b85422f71629c19d5ea9) · [矩阵和测试](P02A_R02_HTTP_ERROR_MAPPING_REMEDIATION.md) |
| R-04 | 回执 CAS 增加已持久化事件身份投影。独立 immutableEventRef 无法可靠从现有行恢复；仍有技术阻塞。候选方案见专题文档。 | [R-04 Commit cb759da](https://github.com/zoujunh/OA-Knowledge-Lab/commit/cb759da09e7cd5e6d88042da2648a2f2f0d711ac) · [生命周期和阻塞](P02A_R04_OUTBOX_EVENT_IDENTITY_REMEDIATION.md) |
| A-02.1 | 静态对照九份 SQL，63 张表（56 + 7）、129 条 FK（59 条复合）、4 个生成列；迁移顺序与恢复边界已记录。 | [迁移自检](P02A_A021_STATIC_REVIEW_UPDATE.md) |
| A-02.2 | 静态核对 28 项锁排名、5 类复合 key、Attempt、恢复、事务和 Outbox；P1-03 与 P2-02 历史整改保留。剩余缺陷按严重度登记。 | [事务控制面自检](P02A_A022_STATIC_REVIEW_UPDATE.md) |

## 实际改动及状态

| 分类 | 内容 | 状态 |
| --- | --- | --- |
| A 测试代码 | LabWebTest 覆盖错误派发和未知状态；OutboxDeliveryTest、JdbcControlStoreTest 覆盖重投、过期、隔离、投影绑定与 JDBC mock。 | 已编写 |
| B 静态检查 | node backend/db/verify-migrations.mjs 退出 0；Node 只读文本对账退出 0，覆盖 HTTP 映射、12 个回执绑定、28 项锁排名；git diff --check。 | 已执行 |
| C Maven 与自动化测试 | Maven、Wrapper、依赖下载、编译、JUnit 实际执行、Spring Boot 启动。 | Not Run |
| D MySQL 与外部效果 | MySQL、DDL/DML、真实并发/事务/恢复、真实接收端、外部 API 和 Outbox 外部副作用。 | Not Run |

三个生产 Java 文件、三个测试 Java 文件和五份整改文档构成交付。生产变更限于 `LabErrorController.java`、`JdbcControlStore.java` 和 `OutboxDelivery.java`。SQL、WP-02～WP-09、正式决策、已存在的 review 分支及原检出中的未跟踪文件均未改动。新分支从固定基线创建，最终文档 Commit 由 GitHub 回读和交接回执记录。

## 待决与停止条件

R-02 需要负责人批准缺省状态的正式传输策略。R-04 需要批准事件身份/白名单、旧行兼容和接收方事务边界，外部副作用继续关闭。下一步由 ChatGPT 独立复审。G0-05、G0-06 尚无专项授权，A-03 未启动。
