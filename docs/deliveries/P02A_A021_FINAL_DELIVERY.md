# P02a / A-02.1｜MySQL 8.4 Lab 执行交付（环境前置阻塞）

[Codex Plus/执行与取证] [P02a / A-02.1] [fbbe2cd5219152fcdcc9b1eab618ce14899845bf]

**结论：G0-04 基线核验、Windows 只读盘点、A-01 骨架构建及迁移静态对账已执行。真实部署和迁移停在前置门禁。本轮实际连接、SQL 执行、新服务及账号变更均为 0。**

## G0-04 与 A-01

- [PR #10](https://github.com/zoujunh/OA-Knowledge-Lab/pull/10) 接手基线 `fbbe2cd5219152fcdcc9b1eab618ce14899845bf`，分支 `p02/a02-1-g0-06-authorized`，原 Base `feat/p02a-a03-consolidated` @ `f67d55b514c4cd4ed607c84f4fbad5368e737b44`。接手时 GitHub 返回 Draft/Open、mergeable=true，工作树洁净。PR #7 → #8 → #9 → #10 为既有堆叠依赖，均为 Draft/Open，未合并。交付时最终 SHA 由 PR HEAD 与远端回读记录。
- WP-02 V0.2 R1 Blob `bfa8df926049c0146d8f0604d67476902b39224f`；WP-06 V0.4 `3a050117f79326ad4d261147c3bd8176ca152125`；WP-07 V0.3-R2 `d54794c97ce5a046177bc6f4935b43ba41e987b1`。附加核对 WP-03/04/05/08/09 及九份 SQL 的 GitHub Blob，共 17 个输入。适用 L-025，实施授权明确。
- Spring Boot 3.2.5 骨架、配置隔离和 Maven 工程已核验。Maven 3.9.9 / JDK 17.0.12 两次离线构建成功，136 项均通过，无失败/跳过，Boot JAR SHA-256 一致。DB 包、池、自动迁移库均未进入制品，真实接入门禁尚未满足。 [构建及实际证据](P02A_A021_MAVEN_BUILD_TEST_REPORT.md)

## 实际阻塞及影响

| 优先级 | 阻塞点 | 实证及处理 |
| --- | --- | --- |
| 阻断 | Windows 阶段 P1/P2 和 M2 注册服务 | 当前是 Windows 11 Enterprise 21H2 Build 22000.2176，Microsoft 已结束更新。当前会话未提升，`OpenSCManagerW` 只读 capability 探针在申请 CREATE_SERVICE 时返回 5。只请求 CONNECT 成功。无法在此会话建立任务要求的独立 Windows 服务。未尝试变更系统或绕行。 |
| 阻断 | A-01 真实驱动与 WP-06 M7 | POM 和打包 JAR 不含 MySQL 驱动或运行池。A-01 配置守卫拒绝现有 datasource 配置。已有指纹校验器缺真实 `PhysicalSource` / `OriginEvidence` 绑定。WP-07 §10.1 的精确驱动与参数需批准并实测；L-025 批准正常操作，技术版本待决仍生效。 |
| 待核 | 目标实例选址、制品和 ACL | 13306 快照未见占用，但仅候选。MySQL81 在运行，父 PID 和监听子 PID 已对照，旧配置 datadir已只读检查。未下载或验证部署包；新路径、专用服务身份、ACL 和目标指纹未登记。 |

[只读环境证据](P02A_A021_ENVIRONMENT_INVENTORY.md) · [安装制品及部署清单](P02A_A021_INSTALLATION_MANIFEST.md) · [WP-06](../design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.4.md) · [WP-07 §10.1](../tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md)

## D01–D13 交付对账

| ID | 状态 |
| --- | --- |
| D01 环境盘点 | 已执行。见环境报告及原始脱敏输出。 |
| D02 安装与部署 | 已核对官方制品元数据与当前宿主/权限。下载、签名、制品 SHA-256、实际安装 Not Run。 |
| D03 实例身份 | 新实例指纹、物理连接、UUID、M4/M5/M7 Not Run。 |
| D04 权限 | 引导、迁移、应用和探针的职责要求已核对。账号、GRANT、真实最小权限测试 Not Run。 |
| D05 九份 SQL 执行 | 已逐份核对 Blob、文件摘要和执行序。运行 0 条。 [明细](P02A_A021_MIGRATION_EXECUTION_REPORT.md) |
| D06 63 表结构 | 静态核对 63 表（含 7 辅助）、173 显式键和 4 个生成列。真实字典、CHECK、STORED、InnoDB、DYNAMIC、排序规则 Not Run。 |
| D07 129 FK 完整核验 | 静态核对 129 条 RESTRICT（59 复合）。真实逐条子列/父列/UK 数据字典 Not Run。 |
| D08 约束拒绝测试 | 所有合成 schema 的 FK、RESTRICT、UK、CHECK、生成列、复合身份和尾空格拒绝测试 Not Run。 |
| D09 Maven 与自动化测试 | 136/136，两次真实构建通过。物理连接、池/重连和数据库权限未验证。 |
| D10 备份恢复 | 迁移前库基线、备份及隔离恢复均 Not Run。无新库、已执行 DDL 或部分失败现场。 |
| D11 综合交付 | 本报告。 |
| D12、D13 | 项目状态和任务工作日志已更新。 |

工作已在前置阻塞处停止。继续执行需要负责人确定受支持、具独立服务权限的 Windows Lab 环境，及确定纳入 A-01 的 JDBC 驱动/连接池精确版本。届时继续沿 L-025 和 WP-06 主流程执行，无需重新批准常规操作。若在本机升级 Windows，须单独评估对已有 MySQL81 的影响。A-02.1 未申请验收，A-02.2 未启动。MySQL81、正式 OA、Gold/Vault、外发和 P1-02 边界继续保持。

[原始输出摘要清单](../../experiments/evidence/p02a-a021-preflight/SHA256SUMS.txt) · [项目状态](../PROJECT_STATUS.md) · [工作日志](../WORK_LOG.md)


## 续执行交付（2026-12-08）

本节记录 PR #10 最新接手后的实际执行，取代上面预检阶段的实时状态。接手 HEAD 为 `794155352f46c487a7a401e57792f37bd5d9f393`，候选源码及测试提交为 `d5b759c45565a2b5a5d1292feb7349b6bf6b53c1`。

| 项目 | 本次实际结果 | 证据 |
| --- | --- | --- |
| 实例识别及网络隔离 | MySQL84Lab 已运行。3307/33061 通配，防火墙配置文件停用，新旧服务共用 Windows 主体。当前无权写配置或读独立 UUID。 | [身份与网络](P02A_A021_MYSQL84_HOST_IDENTITY_AND_NETWORK.md) |
| JDBC/连接池 | 交付未接入应用的候选及测试。Connector/J 8.4.0、HikariCP 5.0.1 待选型确认。 | [选型及实现](P02A_A021_JDBC_POOL_CANDIDATE.md) |
| 自动化 | 离线 Maven verify 退出 0，141 项通过，0 失败、0 错误、0 跳过。 | [脱敏原始输出](../../experiments/evidence/p02a-a021-continuation/MAVEN_VERIFY.log) |
| 实库迁移及结构字典 | Not Run。数据库连接 0，执行迁移 0/9。63/173/129/59 为静态预期，未取得真实字典计数。 | [迁移执行](P02A_A021_MIGRATION_EXECUTION_REPORT.md) |
| 约束拒绝、真实身份漂移和厂商池集成 | Not Run。已执行替身测试。 | [候选验证说明](P02A_A021_JDBC_POOL_CANDIDATE.md) |
| 备份及隔离恢复 | Not Run。未创建实验 schema，未生成备份制品，也未验证恢复目标。需在迁移和字典验收后使用独立登记目标核验恢复后的结构及约束。 | [主机门禁](P02A_A021_MYSQL84_HOST_IDENTITY_AND_NETWORK.md) |

交付范围为三个 JDBC 相关 Java 源码、两个测试、主机与网络报告、JDBC 选型说明、两份脱敏取证和四份既有记录的追加。冻结 DDL、应用 POM、正式决策与上游规格未修改。未动 MySQL81、未安装软件、未重启服务、未触及正式 OA。A-02.1 尚不具备独立验收所需的实库证据。L-025 持续有效。恢复条件为通过主机隔离与独立身份登记、提供受控的 Lab 连接身份，并确认正式驱动与连接池版本。A-02.2 未启动。
