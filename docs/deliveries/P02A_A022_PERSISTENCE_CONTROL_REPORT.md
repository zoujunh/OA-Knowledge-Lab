# P02a / A-02.2｜共享事务持久化控制面

[Codex Plus/后端实施] [P02a / A-02] [847472c68d13cc7cbfbaa83faa04ed7a42de7ec6]

实施分支 `p02/implementation-20261208`，起始本地和远端 HEAD `847472c68d13cc7cbfbaa83faa04ed7a42de7ec6`。 [WP-07](https://github.com/zoujunh/OA-Knowledge-Lab/blob/847472c68d13cc7cbfbaa83faa04ed7a42de7ec6/docs/tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md) Blob `d54794c97ce5a046177bc6f4935b43ba41e987b1` · [WP-02](https://github.com/zoujunh/OA-Knowledge-Lab/blob/847472c68d13cc7cbfbaa83faa04ed7a42de7ec6/docs/design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md) Blob `bfa8df926049c0146d8f0604d67476902b39224f` · [WP-03](https://github.com/zoujunh/OA-Knowledge-Lab/blob/847472c68d13cc7cbfbaa83faa04ed7a42de7ec6/docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md) Blob `f42f5145b060c39a04414992c9c740335014b8e8` · [P01-02 V0.2.7](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md) 冻结 Commit `0bc14643f50d946971715ecdc9349a59d7d65605`。

代码提交 `782a0177f5645bf5ef528f043ef9abf52986032e`。新增文件全部位于后端 `persistence/` 源码和测试目录，没有改变 POM、A-01 Guard、健康探针或任何业务路由。

| 功能 | 离线实现 | 升级为真实运行所需证据 |
|---|---|---|
| Record / Attempt | 作用域 UK 对应 SQL；同键异摘要冲突；同摘要处理中；终态回放重新核可见性；1062 经确认回滚后按原 scope 只读回一轮；当前 Attempt 持久归属、时钟和预算按审批接口 | 真实唯一键竞争、区分 1205/1213、池与真实锁观测；摘要与 Key 规约待批 |
| Outcome | Record→Attempt 锁定，业务锁闭包完成后写 Outcome 供业务生命周期引用，再同事务写业务/事件及 Outbox 并完成 Attempt/Record。失败先回滚，独立事务、旧归属失效则 no-op | 真实数据库唯一性、整体回滚和不确定提交读回；注入的恢复证明仅在真实持锁/回滚结束证据成立时可使用 |
| Outbox | SQL 原子追加，独立领取 lease/fence；递交在提交后，回执受 fence/有效期约束；校验 payload hash，失联保留 lease 供重投 | event_key 算法和白名单审批，接收端原子去重验证；当前接收端只有接口和测试替身 |
| 锁序 | 28 项 layer/rank 与 WP-07 附录 A 一致，按无符号 UTF-8 稳定身份顺序；锁后闭包改变抛出整体回滚信号 | 业务仓储必须采用锁计划并验证当前版本/隐含 FK 父锁；本交付不挂装任何业务写入口 |

`JdbcControlStore` 只接受外部已核验的独立物理连接；没有自动连接器、DB 驱动、迁移引导或自动投递。Commit 或回滚结果未知时独立读回才能继续，异常并不能证明旧事务已结束。锁等待超时按整事务回滚处理。Mock 证明事务编排顺序，不证明 MySQL 锁、物理唯一键或崩溃恢复。本交付不把外部副作用标记为完整实现。
