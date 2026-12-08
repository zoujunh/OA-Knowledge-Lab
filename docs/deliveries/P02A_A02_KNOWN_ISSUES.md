# P02a / A-02｜风险与实施前门禁

[Codex Plus/后端实施] [P02a / A-02] [847472c68d13cc7cbfbaa83faa04ed7a42de7ec6]

实施分支 `p02/implementation-20261208`，起始本地和远端 HEAD `847472c68d13cc7cbfbaa83faa04ed7a42de7ec6`。 [WP-07](https://github.com/zoujunh/OA-Knowledge-Lab/blob/847472c68d13cc7cbfbaa83faa04ed7a42de7ec6/docs/tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md) Blob `d54794c97ce5a046177bc6f4935b43ba41e987b1` · [WP-02](https://github.com/zoujunh/OA-Knowledge-Lab/blob/847472c68d13cc7cbfbaa83faa04ed7a42de7ec6/docs/design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md) Blob `bfa8df926049c0146d8f0604d67476902b39224f` · [WP-03](https://github.com/zoujunh/OA-Knowledge-Lab/blob/847472c68d13cc7cbfbaa83faa04ed7a42de7ec6/docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md) Blob `f42f5145b060c39a04414992c9c740335014b8e8` · [P01-02 V0.2.7](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md) 冻结 Commit `0bc14643f50d946971715ecdc9349a59d7d65605`。

1. **真实数据库验证阻塞。** 需 G0-06 批准精确目标、schema、账号及权限、逐物理连接身份验证、迁移执行/备份恢复和隔离合成测试。保持 A-01 隔离，旧 MySQL81 及正式 OA 禁用。
2. **真实 DDL 兼容性未证实。** MySQL 8.4 对生成列、复合索引/排序规则、CHECK 与 RESTRICT、索引长度及 DDL 原子边界须实测。失败先隔离，保持检查与约束，不以变更冻结规格、盲重试或自动 DROP 绕过。
3. **锁等待及不确定提交。** 生产接管证明要落实到 Record 真锁、事务结束、current-read 和旧所有权；闭包变化、隐含父锁、死锁与等待超时应通过 T1/T2/O/V 和 RACE-15-D 取证。真实测试 Not Run。
4. **运行参数与副作用。** [A-02.2 未决项](P02A_A022_OPEN_ISSUES.md) 仍未获批。未提供合格接收端前，Outbox 只交付离线实现和 Mock 证据。
5. **发布。** 本轮本地提交，远端推送另行批准；尚待独立审查和负责人验收。对应 G0-09～12 的关闭路径保持原状态。
