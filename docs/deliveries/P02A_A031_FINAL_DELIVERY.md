# P02a / L-033｜A-03.1 开发交付

[Codex / 实施与自测] [L-033 / A-03.1] [起始 HEAD ffad9529c95fc9eb2ae5afc6dceb828eff12d506]

**状态 BLOCKED。** 本轮交付只读事务与 Guard 协调层、错误映射及基础负例。正式 PolicyDefinition / ACL Snapshot 序列化契约仍待冻结。已授权资料未给出可执行本轮 DML 和撤销竞争的独立预建 schema 或相应分离账号。生产装配、完整物理加载器和实库验收仍待交付。

## 物理读取闭包

以下 13 张权限表及适用父根是文档级读取闭包。按 DB-00 与 FK-01 核对复合身份，实际 MySQL 授权范围仍待实测。

| 表 | 身份和权威约束 |
|---|---|
| logical_document | 文档 PK、namespace/stable key UK、guard identity、owner domain 及来源映射代次 |
| experiment_principal | 主体 PK、主体键 UK、enabled |
| principal_membership | 主体、域、维度、成员复合 PK |
| principal_mapping_guard | 映射域 PK、当前 version/hash |
| principal_mapping_domain | 域 PK、域/version/hash UK，与 Guard 对账 |
| principal_mapping_dependency | 域/文档复合 PK，分别引用映射域和文档，核验完整集合及 version/hash |
| policy_guard | 策略域 PK、当前 version/hash |
| policy_version | 域/version PK，域/version/hash UK |
| policy_definition | 策略域/version/hash，定义 schema 版本及原始 JCS 字节 |
| access_scope | Scope PK 和域/Scope UK，策略版本、维度模式和可见性 |
| access_scope_member | Scope/维度/成员复合 PK，域和 Scope 经父表确认 |
| access_scope_binding | Binding PK 及 Binding/文档/域/Scope UK，active 状态及绑定版本 |
| acl_version | ACL PK、文档/ACL 版本 UK、供 PolicyBinding 使用的完整复合 UK，ACL 字节和 hash |
| policy_binding | Binding PK；两组复合 FK 同时绑定 AccessScopeBinding、ACL、文档、域、Scope 和两种 hash；核验 active 状态及冲突集 |

文档级最小权限为对上述表逐表 SELECT。当前代码的 Guard 查询触及两个 Guard 表。完整链路、最终列投影、实际授权及实库负例待核验。 [冻结迁移](../../backend/db/migrations/) · [MySQL 8.4 Locking Reads](https://dev.mysql.com/doc/refman/8.4/en/innodb-locking-reads.html).

## 验收矩阵

| 分项 | 结果 | 证据 |
|---|---|---|
| L-033 D04 | PASS（实施边界） | 候选协调层无 Spring 绑定、业务写入口或正式角色授予。Principal 来自受控组件调用方。 |
| A031-R01 | PASS（静态字典）；BLOCKED（权威加载） | 13 张权限表及文档父根已核对。完整物理加载器及绑定、ACL、映射依赖的当前读取待实现。 |
| A031-R02 | PASS（模拟 JDBC 协调）；BLOCKED（实库） | 调用 LabVerifiedConnections，启动只读事务，按 LockPlan 排序执行 PolicyGuard → PrincipalMappingGuard 的 FOR SHARE。模拟用例验证闭包变化回滚并从新连接再发现，身份失败不进入加载。实库 current-read、等待与撤销未执行。 |
| A031-R03 | PASS（组件级） | 401 PRINCIPAL_REQUIRED、403 ACCESS_DENIED、404 NOT_FOUND_OR_NOT_VISIBLE、503 DEPENDENCY_UNAVAILABLE。 |
| A031-R04 | PASS（共享字节机制和合成求值）；BLOCKED（正式 Profile） | 检查原始 SHA-256、Profile 身份及重新规范化字节；合成求值覆盖显式 metadata/body DENY 和空 ALLOW_SET。正式 Policy/ACL Profile 与完整复合身份接线未装配。 |
| INT-R01 | 部分核验 | A-04 提供已验证字节身份。Policy/ACL 实际解码、完整权威闭包、最小权限集成未执行。 |
| Permission | NOT RUN | 本轮宿主检查确认 MySQL84Lab 运行并监听 127.0.0.1:3307。数据库连接身份、SELECT-only 写入负例、撤销测试及最终 SHOW GRANTS 未执行。本轮数据库权限变更为零。 |

最小外部输入为已获准的预建隔离 fixture schema、最小 SELECT 运行与观察账号，以及专用于该 schema 的 fixture 装载和撤销写入授权。正式生产装配另需冻结 PolicyDefinition / ACL Snapshot JSON Schema 和适用 Capability 语义。
