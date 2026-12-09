# GitHub 入场基线和规范性输入｜脱敏证据

[Codex Plus/宿主只读取证] [P02a / A-02.1 G0-04] [61698917415d1269eec51ab3bc8c80adc003d515]

- 仓库 origin 与任务指定的私有仓库匹配。原桌面工作树 HEAD 5a5d2afc17ff8bf429638cbe10e4d995b8bf9bd7，分支 review/p02a-a02-independent-review，落后 2，有 1 个修改和 11 个未跟踪文件。
- 研究方案位于 [PR #11 固定提交](https://github.com/zoujunh/OA-Knowledge-Lab/blob/532a47be986a2777c778e3ede89d5eca33b8dbb4/docs/reviews/P02A_A021_NATIVE_21H2_BLOCKER_RESOLUTION_PLAN.md)，独立回读 Blob 6d5ea50ecd3f398d101be9db18826926738f8191。
- git remote get-url origin、git --no-optional-locks status --short --branch、git rev-parse HEAD、git ls-remote、GitHub pulls/{number} 和 git/trees/{sha}?recursive=1 均已读。git merge-base --is-ancestor 验证 PR #9 HEAD 是执行基线祖先，退出 0。独立工作树入场无待提交文件。

| PR | 状态 | HEAD | Base |
| --- | --- | --- | --- |
| #9 | Draft / open | f67d55b514c4cd4ed607c84f4fbad5368e737b44 | fix/p02a-chatgpt-review-r1 @ 2483115dad6601e5011f3aa28a755b8bc6640a42 |
| #10 | Draft / open | 61698917415d1269eec51ab3bc8c80adc003d515 | feat/p02a-a03-consolidated @ f67d55b514c4cd4ed607c84f4fbad5368e737b44 |
| #12 | Draft / open | 8e2b529f1bc4c8ef022fef86dc336dcddbf53c1e | fix/p02a-consolidated-r02-r04 @ 5c8caa41ece5a2f9486222825d5d866a5387cf39 |

| 路径 | GitHub 固定树 Blob SHA，与 git ls-tree -r 一致 |
| --- | --- |
| backend/db/migrations/DB-00__stable_roots.sql | 2723be757e5eb29f95c920978c110de7f5cb1945 |
| backend/db/migrations/DB-01__raw_document.sql | 68dd9e93d74420685603accf8ad8a7a118809ab7 |
| backend/db/migrations/DB-02__mapping_and_scope.sql | 3ebdc63cf061cef5c566c8343ee879c163a049ed |
| backend/db/migrations/DB-03__wiki.sql | 2b8cdc0b45efd0692d0a7b2667838157a6f34e1f |
| backend/db/migrations/DB-04__retrieval_and_run.sql | 9bb05956ba45b913d63cc04844d241dd42cabf27 |
| backend/db/migrations/DB-05__outcome_and_outbox.sql | 1e5d87c13288d95f926d11aa6fc903f853ec7e1a |
| backend/db/migrations/FK-01__acyclic.sql | 312d13bb455dbc3b1f4640896ea30f0815671013 |
| backend/db/migrations/FK-02__cycle_base.sql | db7d0a2530debc3b6cc913bfa3ff83d91489b49e |
| backend/db/migrations/FK-03__cycle_pointers.sql | 4ea90c88dbbfc2d0c3b2ffe4093c1da42ff830f9 |
| docs/DECISIONS.md | 5baf2ac929ef4fc5ff36c256fde4794d2a229549 |
| docs/PROJECT_STATUS.md | 9035c9bd432f7a70aa600aceed037a5b9877951a |
| docs/design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md | bfa8df926049c0146d8f0604d67476902b39224f |
| docs/design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.4.md | 3a050117f79326ad4d261147c3bd8176ca152125 |
| docs/tasks/P02A_A021_MYSQL84_LAB_EXECUTION.md | bfed6b062ab19bae0606a26477e6eb2afdc0af30 |
| docs/tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md | d54794c97ce5a046177bc6f4935b43ba41e987b1 |

## 冻结依赖与静态检查

执行任务书引用 WP-06 §8.1–8.6、§14 和 WP-07 §5.2、§5.4、§8.1，物理定义来自 WP-02 V0.2 R1 §6。L-025 不替代 G0-04 证据，任务当轮范围限定为只读。九份 SQL 的固定顺序为 DB-00 至 DB-05，之后 FK-01 至 FK-03。node backend/db/verify-migrations.mjs 在基线工作树退出 0，输出如下。

~~~text
PASS: DB-00..05 = 16/8/12/13/11/3; 63 tables, 7 auxiliary; all columns, CHECK, PK/UK/indexes and 4 generated columns match.
PASS: FK-01..03 = 102/15/12; 129 RESTRICT FK, 59 composite; WP-07 Appendix A, parent key, type and column order match.
~~~

这两条输出来自文件解析和冻结清单对账。本轮没有 SQL 执行、真实约束测试或迁移结果。

P01-02 V0.2.7 的七份冻结契约位于独立固定 ref 0bc14643f50d946971715ecdc9349a59d7d65605。GitHub 递归树回读与 A-00 登记 7/7 一致。

- adfdf96931238f8e0c4e924982dac55841eb90a4 · docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md
- 02c42fc7a763d7c47b33d381ce0c52ec7aca252f · docs/design/P01_LOGICAL_DATA_MODEL_V0.2.7_PATCH.md
- 8481b36c53f5fc12aca29c0e8535796a7fdfad7d · docs/contracts/P01_MINIMAL_API_CONTRACT_V0.2.7_PATCH.md
- 827d135df004b832bd503916d75a86e6e86cb574 · docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.7_PATCH.md
- 932fce6933929e4eb726ccac0f27abb194b44b44 · docs/design/P01_DECISION_TRACEABILITY_V0.2.7_PATCH.md
- 222f85249747259352f6483a714c9ff0a0964275 · docs/reviews/P01_02_V0.2.7_REMEDIATION_BACKLOG.md
- a4821a1b607e1308be8a5ac3311e8f23d7f720d5 · docs/deliveries/P01_02_V0.2.7_CANDIDATE_DELIVERY.md
