# A-02.1 JDBC 与连接池候选

[Codex Plus/实施评估] [P02a / A-02.1] [d5b759c45565a2b5a5d1292feb7349b6bf6b53c1]

## 兼容性和依赖

| 层 | 精确版本和依据 | 许可及状态 |
| --- | --- | --- |
| 现有框架 | Spring Boot 3.2.5，Java 17。其 BOM 管理 Connector/J 8.3.0 和 HikariCP 5.0.1。 | 本轮 POM 无变化。BOM 提供版本管理，未构成项目选型审批。[Boot BOM](https://docs.spring.io/spring-boot/docs/3.2.5/reference/html/dependency-versions.html) |
| MySQL 驱动候选 | com.mysql:mysql-connector-j:8.4.0，JDBC 4.2，评估目标为 MySQL 8.4。POM 声明 protobuf-java 3.25.1，另有可选 OCI SDK 3.29.0。 | GPL v2 与 Universal FOSS Exception v1.0。候选须锁定许可、扫描补丁和实际依赖树。[版本说明](https://dev.mysql.com/doc/relnotes/connector-j/en/news-8-4-0.html) · [POM](https://central.sonatype.com/artifact/com.mysql/mysql-connector-j/8.4.0) |
| 连接池候选 | com.zaxxer:HikariCP:5.0.1。库 POM 声明 slf4j-api 1.7.30，Boot BOM 会参与应用的依赖版本决定。 | Apache 2.0。借出后使用活跃代理显式淘汰，须核验实际 Hikari 包装、重连和关闭路径。[POM](https://raw.githubusercontent.com/brettwooldridge/HikariCP/HikariCP-5.0.1/pom.xml) · [DataSource 接口实现](https://raw.githubusercontent.com/brettwooldridge/HikariCP/HikariCP-5.0.1/src/main/java/com/zaxxer/hikari/HikariDataSource.java) |

以上是声明依赖树。旧 POM 的应用构建已完成。新增驱动的最终有效依赖树、许可证清单、运行时兼容性与补丁扫描待明确选型后取证。

## 可审查的源码路径

- `LabMysqlSource` 接收显式 JDBC Driver，约束 127.0.0.1、非旧端口、显式 schema/身份、受控秘密及 truststore。要求 TLS VERIFY_IDENTITY，禁止自动重连、系统 truststore 回退、公钥自动获取和多语句。真实接入需提供可信证书、环回 IP SAN、受控 PKCS12 以及非管理员账户。引导阶段仍需独立授权身份和无 schema 的专用引导流程。
- `LabVerifiedConnections` 在实际连接上核验服务端、选定 schema、账户、来源及会话指纹，记录 CONNECTION_ID。原 A-01 守卫保留。
- `LabPooledConnections` 让候选池通过受控 DataSource 创建物理会话。借出时检查同一工厂的物理连接标记、会话指纹及 CONNECTION_ID。异常连接显式淘汰，淘汰失败则关闭并禁用候选池。未来 Hikari 绑定应使用该 DataSource，校验实际代理的 unwrap 和 evictConnection，禁用隐式建库、迁移和故障目标回退。
- 此候选没有绑定 Spring bean，也未修改生产启动路径。真实厂商连接池、连接来源的权威证据和身份漂移隔离环境集成测试由批准版本和 Lab 身份门禁决定。

## 实际验证

离线 Maven verify 退出码 0。合计 141 项通过、0 失败、0 错误、0 跳过。其中 5 项新测试覆盖物理新建与重建、逐次借出、漂移淘汰、未核验代理及淘汰故障、原始连接拒绝和固定端点。测试使用替身 JDBC 与替身池。真实 Connector/J、HikariCP 或 MySQL 集成测试均为 Not Run。

[完整 Maven 输出](../../experiments/evidence/p02a-a021-continuation/MAVEN_VERIFY.log)
