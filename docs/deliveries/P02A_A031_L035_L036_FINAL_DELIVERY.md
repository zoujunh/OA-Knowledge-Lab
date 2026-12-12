# A-03.1 用户身份与权限读取交付

[Codex Plus / Stage B 实施及开发方验证] [A-03.1 / L-035～L-038] [dbd08a2e2a527549253bc0b71ee7c5750c7f5cfa]

## 2026-12-12 L-038 续行结果

**A-03.1 STAGE B: IMPLEMENTATION + LIVE DB VERIFICATION — READY FOR INDEPENDENT REVIEW**

从 `d5e0494c0a7a370da290b3948dd4ffbda90f26f3` 续行。已按 Blob 对齐 L-038 正式记录，未合并研究或归档分支。[完整源码差异](https://github.com/zoujunh/OA-Knowledge-Lab/compare/d5e0494c0a7a370da290b3948dd4ffbda90f26f3...dbd08a2e2a527549253bc0b71ee7c5750c7f5cfa) · [逐路径清单](../../experiments/evidence/p02a-a031-l035-l036-execution/l038/source-paths.tsv) · [验收矩阵](../../experiments/evidence/p02a-a031-l035-l036-execution/l038/acceptance-matrix.json) · [证据摘要](../../experiments/evidence/p02a-a031-l035-l036-execution/l038/SHA256SUMS.txt)

| 开发方核验 | 实施结果与证据 |
|---|---|
| D-A031-01/02、R04 | PASS。Policy 与 ACL 保留闭合 Schema、22/4 独立 Profile、规范字节与原始哈希校验。[24 条对账](../../experiments/evidence/p02a-a031-l035-l036-execution/l038/a031-three-language-results.jsonl)及实库损坏负例。 |
| D-A031-03/04、R03、F-01/03 | PASS。只支持恰好一个有效映射域。失效主体 401、对象或所需层不可见 404、可见但缺能力 403、权威异常或多域 503。缺少正文读取能力与缺 operation 分开执行。 |
| R01/R02、F-02/04 | PASS。PhysicalAuthorityRows 按完整 PK 锁行。V1、V2 新鲜快照发现计划漂移，先回滚再重试，三次用尽拒绝。冻结 LockPlan、DDL 和历史测试不变。 |
| F-05/06、C2 | PASS。13 字段 Receipt 外单独保留两种 binding 主键、版本及 scope。deliverBody 在锁外复制并核验受控输入摘要，重读权威后比对凭据及绑定。触发撤销、同 ACL 绑定版本变化或摘要不匹配时均无输出。 |
| D-A031-05、C1/C3 | PASS。[实库报告](P02A_A031_L035_L036_LIVE_DB_ACCEPTANCE.md)覆盖五账号、9 个等待边、合成清理与临时撤权。 |
| D-A031-06 | M1 仍未授权。[回归及限制](P02A_A031_L035_L036_INTEGRATION_ACCEPTANCE.md)仅针对本实施分支。 |

提交给 ChatGPT（03）独立复核。A-03.1 仍待负责人验收，顶层计数维持 5/29。

## 早期交付原始记录（以下为 L-038 放行前的状态）

[Codex Plus / Stage B 实施及开发方验证] [L-035 / L-036 / L-037] [c7d29803e4f6f5775cb80d1242992519a936b821]

**A-03.1 L-035/L-036/L-037: PARTIAL — 14 表物理读取闭包 BLOCKED**

L-037 已正式放行 Stage B。实施分支通过 Policy/ACL 及授权求值的离线验证。真实权威读取闭包的物理锁序需要裁定，实库验收及负责人验收仍待完成。P02 顶层正式验收维持 5/29。

| 固定对象 | SHA |
|---|---|
| L-035 冻结契约及数据库授权 | `dabf6ad632089ddd0a9d443e12ed8774bf3a595a` |
| L-036 构建供应链风险控制 | `7bec88f75cd86e25f9655bf43108c0ea0bfae371` |
| L-037 正式验收与启动授权 | `59f53b9ef746c2409fda7787f504ed4934676235` |
| A-04 正式验收源码 | `5df9cc0cf77a98327d98d0c5590d7d1f27eddc24` |
| A-04 验收证据及本轮起点 | `6e73df8d9c30cf2ccd79ecac2c2a9cfe138cb5ae` |
| 实际测试源码 | `c7d29803e4f6f5775cb80d1242992519a936b821` |

采用现有实施分支 `p02/a03-1-a04-foundations-20261210`。G0-04 核对工作树、固定基线、冻结规格、迁移和远端引用。按固定归档逐 Blob 引入 L-037 文件及管理记录，保留 L-035/L-036 决策来源。G01 以 L-037 D-A04-03 临时例外交付，PR #15 保持 Draft/Open。 [开工及冻结核验](../../experiments/evidence/p02a-a031-l035-l036-execution/g0-04-and-static-migrations.txt) · [逐路径变更](../../experiments/evidence/p02a-a031-l035-l036-execution/tested-source-paths.tsv) · [推送前远端引用](../../experiments/evidence/p02a-a031-l035-l036-execution/remote-refs-pre-push.txt)

| 核验项 | 分项结果 |
|---|---|
| B1 / A031-R04 | **PASS（离线）**。PolicyDefinition 与 ACL 复用 A-04 预验证和 JCS；22/4 构造期能力档隔离、闭合 Schema、精确整数、UTF-8 顺序、原始摘要、规范字节和传入关系对象对账。保留冻结向量。真实关系来源 **BLOCKED**。 |
| F-01 | **PASS（离线）**。正文及元数据分别判定可见性，正文不可见时返回 404，再独立判定正文读取门禁和 operation。 |
| F-02 / F-04 | **PARTIAL**。协调器已在取得 Guard 前结束独立探索事务，并在闭包变化时回滚及重试。14 表实际闭包、附属锁序和 current-read 实测 **BLOCKED**。 |
| F-03 | **PARTIAL**。求值器覆盖主体、可见层、能力及失效权威分类，数据库查无主体、无文档、多域及缺依赖的实际行映射 **NOT RUN**。 |
| F-05 / F-06 | **PARTIAL**。现有协调入口可返回 13 字段 Receipt 并在输出前重新取授权；定向测试验证 ACL 漂移拒绝。实库身份来源和有撤销竞争的实际输出链 **BLOCKED**。 |
| B3 / A031-R01–R02 | **BLOCKED**。冻结主键逐键锁定与发现计划外闭包之间的冲突详见锁序证据。 |
| B4–B6 | **NOT RUN**。没有建立数据库会话、创建 schema 或账号、授权、执行合成数据或清理操作。 |
| B7 | **PASS（离线）**。Windows Wrapper `clean verify` 167 项零失败、错误或跳过；A-04 141 项及固定 41,058 位型通过，本轮 Policy/ACL 24 项三语言一致。真实 DB 及 M1 联合回归 **NOT RUN**。 |
| A-03.1 正式验收 | **PENDING OWNER ACCEPTANCE**。本次提供阶段性独立复核资料，未达到最终送验条件。 |

[D-17 与回归](P02A_A031_L035_L036_INTEGRATION_ACCEPTANCE.md) · [实库验收状态](P02A_A031_L035_L036_LIVE_DB_ACCEPTANCE.md) · [锁序冲突证据](../../experiments/evidence/p02a-a031-l035-l036-execution/lock-order-contract-conflict.md) · [证据校验摘要](../../experiments/evidence/p02a-a031-l035-l036-execution/SHA256SUMS.txt)
