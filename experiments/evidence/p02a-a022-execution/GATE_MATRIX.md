# P02a / A-02.2 退出条件矩阵

[Codex Plus/后端实施与验证] [P02a / A-02.2] [bd6d1e5349d7a6d4084e4c2a31a61fc159ee3181 起始基线]

| 验收领域 | 状态 | 当前证据或剩余边界 |
| --- | --- | --- |
| Git 基线 | PASS | L-027 指定实施 SHA 可达；分支、冻结规格及九份 SQL Blob 核对 |
| 独立目标 | PASS | 三个受保护 schema 未参与；单独目标；专属角色和回环 3307 |
| 物理模型 | PASS | 63 表、604 列、129 FK、59 复合、173 显式键、220 CHECK、4 STORED；字典零差异 |
| 应用 JDBC | PASS | Spring Boot 装配已起真实 Connector/J、HikariCP、JdbcControlStore；打包后启动验证 |
| 连接身份 | PASS | CA/TLS cipher、来源、精确会话指纹、错误预期、漂移淘汰、断线后复验 |
| Record | PASS | 合成作用域内冲突、处理中、竞争与回放 |
| Attempt | PASS | 单活动项、到期接管、唯一后继与迟到执行者拒绝 |
| AuditEvent | PASS | 合成操作成功/失败各语义及复合身份；失败控制独立 |
| Outbox | PASS | 合成业务、Outcome、Outbox 同事务；两发件者竞争；过期 fencing |
| event_key | PASS | 合成事件稳定键、1062 真实拒绝、相同身份/摘要重投；正式生产 payload/白名单待批准 |
| 接收端去重 P1-02 | BLOCKED | 无获批接收者持久化落点；外部发送保持关闭 |
| 锁序 | BLOCKED | 已证实合成路径 Record→Attempt 及业务行，完整领域 Guard 与发布路径待验证 |
| 并发 | PASS | 同 Record 和异 Record、恢复者、回放和 Outbox 的真实竞争 |
| 死锁 | PASS | 1213、受害者零增量、排序重试；1205 独立超时取证 |
| 回滚 | PASS | 已回滚的合成业务、成功 Outcome、Outbox 零残留，另起失败控制 |
| 未知提交 | PASS | 已提交回执丢失代理，新物理连接权威读回，未重做写操作 |
| 提交后关闭异常 | PASS | 真实 commit + close 代理故障，committed=true |
| RACE-15-D 全部断言 | BLOCKED | 旧事务回滚和锁释放交错已实测；适用发布事件与 P1-02 接收方断言未获完整证据 |
| 跨进程恢复 | PASS | 两独立 JVM，旧进程强制退出，新进程权威读回和恢复 |
| 权限 | PASS | 管理会话关闭，迁移权限撤销并锁定；逐表运行权限及鉴证只读 |
| 安全门禁 | PASS | HTTP 健康 200、写入样本 404、仅环回；外部副作用保持关闭 |
| 最终构建 | PASS | 最新 `clean verify` 和真实 JUnit 日志 |
| 证据 | PASS | 字典、机器可读结果、脱敏日志、SHA-256 清单 |

**退出状态 BLOCKED。** 继续等候 P1-02 及领域发布专项决策和集中独立审查。
