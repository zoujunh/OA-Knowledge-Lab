# P02a / A-02｜静态检查与测试结果

[Codex Plus/后端实施] [P02a / A-02] [847472c68d13cc7cbfbaa83faa04ed7a42de7ec6]

实施分支 `p02/implementation-20261208`，起始本地和远端 HEAD `847472c68d13cc7cbfbaa83faa04ed7a42de7ec6`。 [WP-07](https://github.com/zoujunh/OA-Knowledge-Lab/blob/847472c68d13cc7cbfbaa83faa04ed7a42de7ec6/docs/tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md) Blob `d54794c97ce5a046177bc6f4935b43ba41e987b1` · [WP-02](https://github.com/zoujunh/OA-Knowledge-Lab/blob/847472c68d13cc7cbfbaa83faa04ed7a42de7ec6/docs/design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md) Blob `bfa8df926049c0146d8f0604d67476902b39224f` · [WP-03](https://github.com/zoujunh/OA-Knowledge-Lab/blob/847472c68d13cc7cbfbaa83faa04ed7a42de7ec6/docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md) Blob `f42f5145b060c39a04414992c9c740335014b8e8` · [P01-02 V0.2.7](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md) 冻结 Commit `0bc14643f50d946971715ecdc9349a59d7d65605`。

| 命令/检查 | 类型 | 实际结果 |
|---|---|---|
| `node backend/db/verify-migrations.mjs` | 只读静态 | 退出 0；63/7/129/59；4 个生成列，批次 16/8/12/13/11/3，FK 102/15/12 |
| `mvn -o --batch-mode --no-transfer-progress -f backend/pom.xml clean verify` | 离线构建 + JUnit 5、Mockito、MockMvc | Maven 3.9.9、Java 17；退出 0；39 通过，0 失败，0 错误，0 跳过 |
| Java 锁表与 WP-07 附录 A 提取比较 | 只读静态 | 28/28 layer、rank 和实体相同 |
| `git diff --check`（指定基线到交付） | Git 静态 | 通过；文件范围见交接报告 |

构建前检查 POM 与 Spring 资源基线无差异。构建无 JDBC 驱动，无 Testcontainers、Flyway/Liquibase 或 DB 测试 profile。新增测试使用内存事务替身、Mockito 的 `Connection` 或内存接收端；既有 HTTP 回归使用 MockMvc。仅在 Maven 子进程指定已有 JDK，系统配置未改。真实输出节选：

```text
[INFO] Tests run: 13, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.216 s -- in com.oaknowledgelab.backend.config.LabConfigurationGuardTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.065 s -- in com.oaknowledgelab.backend.persistence.ControlPlaneTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.285 s -- in com.oaknowledgelab.backend.persistence.JdbcControlStoreTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.027 s -- in com.oaknowledgelab.backend.persistence.LockPlanTest
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.019 s -- in com.oaknowledgelab.backend.persistence.OutboxDeliveryTest
[INFO] Tests run: 10, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.875 s -- in com.oaknowledgelab.backend.web.LabWebTest
[INFO] Tests run: 39, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

新增 16 例用于 Record/Attempt 幂等状态和重读、失败与原子提交编排、不确定事务、锁比较和闭包拒绝、Outbox 重投与接收端去重契约。真实数据库连接、DDL/DML、迁移/回滚、字典查询、RACE-11/15/15-D、两物理连接锁等待、崩溃恢复、外部投递及服务器 HTTP 均 Not Run。实际数据库操作数 0。
