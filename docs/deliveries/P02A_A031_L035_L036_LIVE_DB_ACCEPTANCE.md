# A-03.1 隔离数据库验收状态

[Codex Plus / Stage B 实施及开发方验证] [L-035 / L-036 / L-037] [c7d29803e4f6f5775cb80d1242992519a936b821]

**BLOCKED**。冻结闭包需要在阶段 1 发现计划外键，同时禁止以范围锁定读先锁计划外记录。现有冻结结构下，取共享 Guard 前已提交的集合变化不能从已知主键的当前读或原有 Guard 版本推断。证据给出了依赖及 active binding 的两个静态反例。 [锁序与闭包差异证据](../../experiments/evidence/p02a-a031-l035-l036-execution/lock-order-contract-conflict.md)

| 数据库门禁 | 实际结果 |
|---|---|
| 宿主 | MySQL84Lab 显示 Running，`netstat` 观察到 `127.0.0.1:3307` LISTENING。该观察仅覆盖宿主状态。 |
| 连接身份 | **NOT RUN**。没有建立 MySQL 会话，UUID、CA、TLS VERIFY_IDENTITY 和 20 字段均未作本轮实库核验。 |
| 名称碰撞与委派 | **NOT RUN**。schema 及五账号名称碰撞尚未查询，未开启一次性管理委派。 |
| 冻结字典 | **PASS（静态）**。9 个迁移文件与 A-02.1 固定基线一致，验证器对账 63 表、129 个 RESTRICT 外键。实库迁移和数据字典对账 **NOT RUN**。 |
| 五账号权限及拒绝 | **NOT RUN**。没有 CREATE、GRANT、REVOKE、ACCOUNT LOCK 或 SHOW GRANTS。 |
| 数据与收口 | **NOT RUN**。本轮未装载合成测试数据、未清理和未核验数据库内零残留。 |

LIVE-01、LIVE-02A/B/C、LIVE-03A/B、LIVE-04A～I、LIVE-05、LIVE-06A/B、LIVE-07、LIVE-08 全部 **NOT RUN**。实际锁图、等待、撤销提交与回滚、越权负例、清理及锁定登录拒绝均待实施。Java 的 JDBC mock 测试仅验证协调器调用顺序和 Receipt 行为。 [冻结迁移与静态对账](../../experiments/evidence/p02a-a031-l035-l036-execution/g0-04-and-static-migrations.txt) · [L-035 五账号正式授权矩阵](../../experiments/evidence/p02a-a031-l035-contract-freeze/a031-l035-db-authorization-matrix.json)

待裁定的最小方案见锁序证据。确认集合复核协议后，再进入已授权的隔离库身份门禁和实库验证。
