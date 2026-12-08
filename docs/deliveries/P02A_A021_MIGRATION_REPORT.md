# P02a / A-02.1｜迁移报告

[Codex Plus/后端实施] [P02a / A-02] [847472c68d13cc7cbfbaa83faa04ed7a42de7ec6]

实施分支 `p02/implementation-20261208`，起始本地和远端 HEAD `847472c68d13cc7cbfbaa83faa04ed7a42de7ec6`。 [WP-07](https://github.com/zoujunh/OA-Knowledge-Lab/blob/847472c68d13cc7cbfbaa83faa04ed7a42de7ec6/docs/tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md) Blob `d54794c97ce5a046177bc6f4935b43ba41e987b1` · [WP-02](https://github.com/zoujunh/OA-Knowledge-Lab/blob/847472c68d13cc7cbfbaa83faa04ed7a42de7ec6/docs/design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md) Blob `bfa8df926049c0146d8f0604d67476902b39224f` · [WP-03](https://github.com/zoujunh/OA-Knowledge-Lab/blob/847472c68d13cc7cbfbaa83faa04ed7a42de7ec6/docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md) Blob `f42f5145b060c39a04414992c9c740335014b8e8` · [P01-02 V0.2.7](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md) 冻结 Commit `0bc14643f50d946971715ecdc9349a59d7d65605`。

已编制 [九份离线 SQL](../../backend/db/migrations) 及 [迁移顺序和恢复说明](../../backend/db/README.md)。全量定义来自 WP-02 §3.1～3.3，14 份示例 CREATE 的对应字段、索引和 CHECK 与生成结果逐项静态核对一致。归档批次及七辅助表来自 WP-07 §5。

| 批次 | 表编号 | 表数 | 出向 FK |
|---|---|---:|---:|
| DB-00 | 1–2、8–20、52 | 16 | 19 |
| DB-01 | 3–7、21、57、63 | 8 | 24 |
| DB-02 | 22–32、58 | 12 | 25 |
| DB-03 | 33–40、54、59–62 | 13 | 33 |
| DB-04 | 41–51 | 11 | 24 |
| DB-05 | 53、55–56 | 3 | 4 |
| 合计 | 63 唯一编号 | 63 | 129 |

先建全表及父键，后按非循环、六组循环基础边、最后指针及 Outcome 反向引用加 FK。保留默认/可空性、CHECK、安全整数边界、IA/IP/IOR/IOA 生成列及 InnoDB DYNAMIC 的字符集和排序规则。软删除/归档只采用规格已有的状态字段。真实失败恢复须以独立证据账与字典快照对账，SQL 不含破坏性回滚、禁用检查、迁移元表或数据装载。

迁移文件本地 commit `12ce423120c04c04f28c8382006fcf7ed5e16114`。本轮只作静态核验，DDL 执行和数据库字典验收均 Not Run。
