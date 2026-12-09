# ENV-10 JDBC 依赖与实现复核

接手 SHA 12f326a305f650dda86263ff175b6e9f3ff0bdeb，Spring Boot 3.2.5 / JDK 17。源码静态核对了 LabMysqlSource、LabVerifiedConnections、LabPooledConnections、LabConfigurationGuard 和 JDBC 候选测试。应用 POM 当前没有驱动或池实际依赖，没有 Spring Bean 绑定。已有来源限制 IPv4 回环、拒绝 3306 和 33060、要求经批准的 schema/身份与 VERIFY_IDENTITY；物理创建校验、借出重验及淘汰在候选端口中。初次无 schema 引导须另用专用受控身份。没有实际 Connector/J 或 Hikari 集成运行。

| 层 | 精确版本与定位 | 维护、安全与许可 |
| --- | --- | --- |
| 已管理 BOM | Connector/J 8.3.0，HikariCP 5.0.1，均非项目已批准接入。 | Spring Boot 3.2.x 已结束 OSS 支持，冻结 3.2.5 在本轮保留。运行前需评估框架安全与独立升级决定。[Boot BOM](https://docs.spring.io/spring-boot/docs/3.2.5/reference/html/dependency-versions.html) · [Spring 维护公告](https://spring.io/blog/2024/11/21/spring-boot-3-2-12-available-now/) |
| 历史候选 | Connector/J 8.4.0 + HikariCP 5.0.1，Java 17 可作为兼容基线候选。 | Connector/J 为 GPLv2 + Universal FOSS Exception 1.0；Hikari Apache-2.0。驱动历史 POM 声明 protobuf-java 3.25.1，落在 CVE-2024-7254 范围。实际受影响面随最终依赖树和使用路径而变，不能以未用 X Plugin 作为依赖安全证明。旧组合不建议直接定版。[8.4.0 POM](https://central.sonatype.com/artifact/com.mysql/mysql-connector-j/8.4.0) · [安全公告](https://github.com/advisories/GHSA-735f-pc8j-v9w8) |
| 驱动优先送审 | Connector/J **26.10.0**，官方 GA、支持 MySQL 8.4+、JDBC 4.2、Java 8+。POM 声明 protobuf-java 4.36.1，OCI SDK 3.95.2 可选。 | 同一 GPLv2/FOSS Exception 许可。不能从较新版本推导没有漏洞；复核 Oracle 通告、实际解析 SBOM、镜像和分发许可。[Oracle 版本](https://docs.oracle.com/cd/E17952_01/connector-j-relnotes-en/news-26-10-0.html) · [兼容性](https://dev.mysql.com/doc/connector-j/en/connector-j-versions.html) · [Maven POM](https://central.sonatype.com/artifact/com.mysql/mysql-connector-j/26.10.0) |
| 连接池评估 | HikariCP **5.0.1** 为原 BOM 对照。维护线候选 **7.1.0**，上游 Java 11+，POM 声明 SLF4J 2.0.17，需与 3.2.5 的依赖管理版本和 API 验证。 | Apache-2.0。本次公开资料无法保证 5.0.1 继续维护或无已知漏洞。正式运行包应按精确 GAV 与生效依赖重新扫描。[维护线和许可](https://github.com/brettwooldridge/HikariCP) · [7.1.0 POM](https://central.sonatype.com/artifact/com.zaxxer/HikariCP/7.1.0) |

最小兼容候选为 26.10.0 + 5.0.1，优先同 26.10.0 + 7.1.0 做隔离比较。仅 POM 文献依赖可见，无新增实际解析树或运行实证。需负责人确认精确 GAV、BOM 覆盖、许可/扫描和框架策略。验证应核对 API/SLF4J 链接、TLS IP SAN、无地址回退、实际池 unwrap 标记、可验证的主动淘汰、重连/会话漂移、实际来源与证据摘要。若无法证明同一物理连接身份，停止接线。真实依赖下载、部署、数据库连接本轮均为 Not Run。
