# P02a / A-02.1｜FK 静态核验报告

[Codex Plus/后端实施] [P02a / A-02] [847472c68d13cc7cbfbaa83faa04ed7a42de7ec6]

实施分支 `p02/implementation-20261208`，起始本地和远端 HEAD `847472c68d13cc7cbfbaa83faa04ed7a42de7ec6`。 [WP-07](https://github.com/zoujunh/OA-Knowledge-Lab/blob/847472c68d13cc7cbfbaa83faa04ed7a42de7ec6/docs/tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md) Blob `d54794c97ce5a046177bc6f4935b43ba41e987b1` · [WP-02](https://github.com/zoujunh/OA-Knowledge-Lab/blob/847472c68d13cc7cbfbaa83faa04ed7a42de7ec6/docs/design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md) Blob `bfa8df926049c0146d8f0604d67476902b39224f` · [WP-03](https://github.com/zoujunh/OA-Knowledge-Lab/blob/847472c68d13cc7cbfbaa83faa04ed7a42de7ec6/docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md) Blob `f42f5145b060c39a04414992c9c740335014b8e8` · [P01-02 V0.2.7](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md) 冻结 Commit `0bc14643f50d946971715ecdc9349a59d7d65605`。

执行 `node backend/db/verify-migrations.mjs`，退出码 0。校验器逐表读取 WP-02 目录，逐 FK 对照 WP-07 附录 A，而非仅统计 SQL 行数。129 条均为 UPDATE/DELETE RESTRICT，59 条复合子/父列全部同序；父键完整 PK/UK、两端类型及列排序规则静态一致，FK 名字唯一。37 条冻结示例 ALTER 与对应迁移逐项一致。没有未登记的辅助表和级联动作。

| 阶段 | 数量 | 内容 |
|---|---:|---|
| FK-01 | 102 | 不位于成环路径 |
| FK-02 | 15 | 六组循环基础边，均在建好 63 表后安装 |
| FK-03 | 12 | 最后安装的可空或反向 Outcome 约束 |

FK-03 序列可由 [实际 SQL](../../backend/db/migrations/FK-03__cycle_pointers.sql) 直接复查。非示例命名按 WP-02 §6.2 编号方案。子索引未在规格单列时按规格由 InnoDB 建立，生成列作为父索引、隐含 FK 锁和实际键长度仍需真实 MySQL 验证。请以 [迁移目录](../../backend/db/migrations) 的 129 条语句复查全部子列与父列；实际字典结果目前为 Not Run。
