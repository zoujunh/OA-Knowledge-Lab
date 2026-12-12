# A-03.1 隔离数据库验收状态

[Codex Plus / Stage B 实施及开发方验证] [A-03.1 / L-035～L-038] [dbd08a2e2a527549253bc0b71ee7c5750c7f5cfa]

## 2026-12-12 L-038 续行结果

**开发方 C1、C2、C3 通过，独立复核待办。** [逐例行号索引](../../experiments/evidence/p02a-a031-l035-l036-execution/l038/acceptance-matrix.json) · [最终全程 SQL、锁图与输出时序](../../experiments/evidence/p02a-a031-l035-l036-execution/l038/live7.log) · [迁移、授权、两次逐表计数及收口](../../experiments/evidence/p02a-a031-l035-l036-execution/l038/window1.log)

唯一目标为 MySQL84Lab 8.4.13，127.0.0.1:3307，oa_knowledge_lab_a031。服务进程 29564 的子进程 21604 持有该回环监听。VERIFY_IDENTITY 的 CA SHA-256 为 `b519b8d48f291ef335e7ef770a6b0d80c73a91bb26d46c81f037de72c2552e31`。首次 PowerShell 缺 Get-FileHash，改用 .NET SHA256。第一次 [SQL 预检](../../experiments/evidence/p02a-a031-l035-l036-execution/l038/preflight.txt) 以原始目录字符串比对，门禁拒绝。按原路径规范化规则[复测](../../experiments/evidence/p02a-a031-l035-l036-execution/l038/preflight-normalized.txt)后 UUID、目录、TLS、版本、端口和空目标相符。两文件末两行为库及五账号碰撞数。建库前 JDBC 独立复核 20 字段，建库后按账号与 schema 核验。未访问历史业务表。

- **C1**。LabMysqlSource 经 LabVerifiedConnections 及两个独立 LabPooledConnections 借用。权威事务 RR、READ WRITE，探索与 V1/V2 使用 READ ONLY 和一致性快照。1142 拒绝了三类 DML、建表、越界 SELECT 及写方对三张历史表的 UPDATE。只读事务对照允许 FOR SHARE，FOR UPDATE 返回 1142。复借时 RR、读写标识 0、自动提交 1，漂移连接被驱逐。终态两个池 active=0。
- **C2**。日志首列为 JVM 单调时钟纳秒。提前撤销导致 V1 重试后 NOT_VISIBLE，0 字节。晚撤销在锁内 t_eval、receipt、t_rb 后提交，随后 t_cmp、t_ret、t_out 输出 1 个合成字节，下一读拒绝。授权线性化点为 t_eval。未证明锁会覆盖外部 I/O。
- **C3**。同一 THREAD_ID 和 ENGINE_TRANSACTION_ID 的记录锁逐步与表及实际 LOCK_DATA 核对。正常路径均为 PRIMARY S,REC_NOT_GAP。L10 policy_guard，L20 mapping Guard、domain、principal、membership，L30 document，L60 access_scope_binding → access_scope → access_scope_member → policy_binding → acl_version → policy_version → policy_definition，最后 L90 dependency。V1/V2 写入屏障及读写双方先行均有闩锁和真实等待边。范围读仅用于负对照。FK 写锁图含父表共享锁，已持有的 X 屏障可覆盖父行的 S 请求。实测 1205，未诱发 1213，不能外推永久无死锁。

[执行工具](../../experiments/a031) 的 Window 使用一次性委派与内存随机口令。迁移后 [字典](../../experiments/evidence/p02a-a031-l035-l036-execution/l038/dictionary.json) 对账 [零差异](../../experiments/evidence/p02a-a031-l035-l036-execution/l038/diff.json)，63 表、604 列、258 索引、129 FK、220 CHECK。migrator 先撤权锁定。observer 确认清理后 63 表为零，fixture_writer 与 diagnostic 再撤权锁定。三个登录均拒绝 3118。readonly 仅 14 表 SELECT，observer 仅本库 SELECT，两者按批准保留，未持久化随机凭据。后续复验须另有合规委派，不得直接重放初建程序接管已有对象。

live1 为 C1，live2 为逐键，live3 增加负例。**live4 FAIL**，角色撤销后探针仍假定 14 个记录锁，导致观察到 503。live5 按撤销后的 13 个实际键复验。接入正文摘要时首次 javac 提示 t_ret 探针 SQLException 未处理，经 fail-closed 修正后 live6 通过。live7 使用固定版本并增加跨域、成员排序与 policy_binding 首次恢复。早期试跑保留原始日志，不作为最终版本通过依据。

## 早期交付原始记录（以下为 L-038 放行前的状态）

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
