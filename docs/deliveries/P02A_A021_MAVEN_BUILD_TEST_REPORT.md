# P02a / A-02.1｜现有 A-01 骨架构建与测试

[Codex Plus/构建取证] [P02a / A-02.1] [fbbe2cd5219152fcdcc9b1eab618ce14899845bf]

在独立任务工作树以本机构建记录中的 Oracle JDK 17.0.12 和现有 Maven 3.9.9 运行 `-o --batch-mode --no-transfer-progress -f backend/pom.xml verify`，再清理该工作树自己的构建输出进行 `clean verify`。使用进程级 JAVA_HOME，无依赖下载或持久环境修改。Maven 归档 SHA-512 与 A-01 既有记录一致。 [A-01 历史构建](P02A_A01_BUILD_TEST_REPORT.md)

| 项 | 实际结果 |
| --- | --- |
| 两次命令 | Exit 0；编译、Enforcer、Surefire、Boot 打包均成功。 |
| Surefire | 136 / 136 通过，0 失败，0 错误，0 跳过。包含 Lab 配置、MockMvc、content/readiness 和 JDBC/Outbox 替身。 |
| 两次 Boot JAR | SHA-256 均为 `8bf1f517b1d9bcef240fc7e6e9f7ade072ede02cd1606263861364d260b971af`。 |
| 包内运行依赖 | MySQL 驱动、HikariCP、自动迁移库各 0。 |
| 真实集成 | MySQL 8.4 连接/池、每条物理连接及重连核验、拒绝路径、账号最小权限、服务启动全部 **Not Run**。 |

现有应用显式排除 `DataSourceAutoConfiguration`，配置守卫拒绝 datasource 配置。 `LabVerifiedConnections` 工厂适配器需要 `PhysicalSource` 与 `OriginEvidence`，本分支缺少实际绑定。WP-07 §10.1 要求精确驱动与参数获批并实测，当前未锁定或批准生产驱动版本。构建已通过，真实 MySQL 集成前置尚未满足。

[脱敏完整 clean verify 日志](../../experiments/evidence/p02a-a021-preflight/MAVEN_CLEAN_VERIFY.log) · [WP-07 §10.1](../tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md)
