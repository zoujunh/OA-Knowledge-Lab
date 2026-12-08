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


---

## Antigravity Pro 协同监督｜63 张表逐表交付追踪矩阵

`[Antigravity Pro/协同监督与交付管理] [P02a / A-02] [1d031c55957608b301bf877ac00801c938e68035]`

- **静态核验依据**：`node backend/db/verify-migrations.mjs`（退出码 `0`）与逐表解析 `DB-00～DB-05` SQL 文件，对照 WP-02 §3.1–3.3 与 WP-07 §5.1–5.2。
- **统计核对**：`DB-00`(16) + `DB-01`(8) + `DB-02`(12) + `DB-03`(13) + `DB-04`(11) + `DB-05`(3) = **63 张表**（含 #57–#63 共 7 张物理辅助表）；总出向 FK = **129 条**；含 4 个 `STORED` 生成列（#11 `active_document_version_id`、#53 `current_processing_record_id`、#55 `outcome_record_id` / `outcome_attempt_id`）；无 `FOREIGN_KEY_CHECKS` 禁用或破坏性 DDL。
- **真实 MySQL 状态**：`Not Run`（受 `G0-06 NOT AUTHORIZED` 约束）。

| 表编号 | 表名 | 批次 | DDL 文件 | PK/UK | FK 数量 | 静态核验 |
|---:|---|---|---|---|---:|---|
| 1 | `dataset_release` | `DB-00` | `backend/db/migrations/DB-00__stable_roots.sql` | PK(1) / UK(1) | 0 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 2 | `logical_document` | `DB-00` | `backend/db/migrations/DB-00__stable_roots.sql` | PK(1) / UK(1) | 0 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 3 | `document_version` | `DB-01` | `backend/db/migrations/DB-01__raw_document.sql` | PK(1) / UK(3) | 5 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 4 | `document_relation` | `DB-01` | `backend/db/migrations/DB-01__raw_document.sql` | PK(1) / UK(0) | 6 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 5 | `document_review` | `DB-01` | `backend/db/migrations/DB-01__raw_document.sql` | PK(1) / UK(2) | 2 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 6 | `section_version` | `DB-01` | `backend/db/migrations/DB-01__raw_document.sql` | PK(1) / UK(3) | 1 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 7 | `evidence_anchor` | `DB-01` | `backend/db/migrations/DB-01__raw_document.sql` | PK(1) / UK(1) | 3 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 8 | `access_scope` | `DB-00` | `backend/db/migrations/DB-00__stable_roots.sql` | PK(1) / UK(1) | 1 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 9 | `access_scope_member` | `DB-00` | `backend/db/migrations/DB-00__stable_roots.sql` | PK(1) / UK(0) | 1 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 10 | `access_scope_binding` | `DB-00` | `backend/db/migrations/DB-00__stable_roots.sql` | PK(1) / UK(1) | 2 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 11 | `acl_version` | `DB-00` | `backend/db/migrations/DB-00__stable_roots.sql` | PK(1) / UK(2) | 3 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 12 | `policy_guard` | `DB-00` | `backend/db/migrations/DB-00__stable_roots.sql` | PK(1) / UK(0) | 1 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 13 | `policy_version` | `DB-00` | `backend/db/migrations/DB-00__stable_roots.sql` | PK(1) / UK(1) | 1 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 14 | `policy_definition` | `DB-00` | `backend/db/migrations/DB-00__stable_roots.sql` | PK(1) / UK(1) | 1 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 15 | `policy_binding` | `DB-00` | `backend/db/migrations/DB-00__stable_roots.sql` | PK(1) / UK(0) | 2 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 16 | `principal_mapping_guard` | `DB-00` | `backend/db/migrations/DB-00__stable_roots.sql` | PK(1) / UK(0) | 1 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 17 | `principal_mapping_domain` | `DB-00` | `backend/db/migrations/DB-00__stable_roots.sql` | PK(1) / UK(1) | 0 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 18 | `experiment_principal` | `DB-00` | `backend/db/migrations/DB-00__stable_roots.sql` | PK(1) / UK(1) | 0 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 19 | `principal_membership` | `DB-00` | `backend/db/migrations/DB-00__stable_roots.sql` | PK(1) / UK(0) | 2 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 20 | `principal_mapping_dependency` | `DB-00` | `backend/db/migrations/DB-00__stable_roots.sql` | PK(1) / UK(0) | 2 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 21 | `source_mapping_manifest_snapshot` | `DB-01` | `backend/db/migrations/DB-01__raw_document.sql` | PK(1) / UK(1) | 1 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 22 | `topic_mapping_manifest` | `DB-02` | `backend/db/migrations/DB-02__mapping_and_scope.sql` | PK(1) / UK(0) | 0 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 23 | `source_topic_mapping` | `DB-02` | `backend/db/migrations/DB-02__mapping_and_scope.sql` | PK(1) / UK(2) | 2 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 24 | `topic_mapping_manifest_snapshot` | `DB-02` | `backend/db/migrations/DB-02__mapping_and_scope.sql` | PK(1) / UK(1) | 1 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 25 | `claim_inventory` | `DB-02` | `backend/db/migrations/DB-02__mapping_and_scope.sql` | PK(1) / UK(4) | 3 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 26 | `claim_inventory_section` | `DB-02` | `backend/db/migrations/DB-02__mapping_and_scope.sql` | PK(1) / UK(1) | 2 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 27 | `claim_inventory_claim` | `DB-02` | `backend/db/migrations/DB-02__mapping_and_scope.sql` | PK(1) / UK(1) | 2 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 28 | `claim_inventory_attestation` | `DB-02` | `backend/db/migrations/DB-02__mapping_and_scope.sql` | PK(1) / UK(3) | 2 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 29 | `amendment_scope` | `DB-02` | `backend/db/migrations/DB-02__mapping_and_scope.sql` | PK(1) / UK(4) | 4 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 30 | `amendment_scope_entry` | `DB-02` | `backend/db/migrations/DB-02__mapping_and_scope.sql` | PK(1) / UK(2) | 3 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 31 | `amendment_scope_evidence_ref` | `DB-02` | `backend/db/migrations/DB-02__mapping_and_scope.sql` | PK(1) / UK(0) | 2 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 32 | `scope_review_event` | `DB-02` | `backend/db/migrations/DB-02__mapping_and_scope.sql` | PK(1) / UK(2) | 2 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 33 | `wiki_page` | `DB-03` | `backend/db/migrations/DB-03__wiki.sql` | PK(1) / UK(2) | 2 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 34 | `wiki_build` | `DB-03` | `backend/db/migrations/DB-03__wiki.sql` | PK(1) / UK(3) | 7 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 35 | `build_source_snapshot` | `DB-03` | `backend/db/migrations/DB-03__wiki.sql` | PK(1) / UK(2) | 2 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 36 | `build_source_snapshot_entry` | `DB-03` | `backend/db/migrations/DB-03__wiki.sql` | PK(1) / UK(1) | 3 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 37 | `build_source_ref` | `DB-03` | `backend/db/migrations/DB-03__wiki.sql` | PK(1) / UK(0) | 1 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 38 | `wiki_contribution` | `DB-03` | `backend/db/migrations/DB-03__wiki.sql` | PK(1) / UK(1) | 3 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 39 | `topic_generation` | `DB-03` | `backend/db/migrations/DB-03__wiki.sql` | PK(1) / UK(0) | 2 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 40 | `search_index_generation` | `DB-03` | `backend/db/migrations/DB-03__wiki.sql` | PK(1) / UK(3) | 2 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 41 | `chunk_record` | `DB-04` | `backend/db/migrations/DB-04__retrieval_and_run.sql` | PK(1) / UK(0) | 3 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 42 | `model_artifact` | `DB-04` | `backend/db/migrations/DB-04__retrieval_and_run.sql` | PK(1) / UK(1) | 0 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 43 | `embedding_record` | `DB-04` | `backend/db/migrations/DB-04__retrieval_and_run.sql` | PK(1) / UK(1) | 2 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 44 | `experiment_config_version` | `DB-04` | `backend/db/migrations/DB-04__retrieval_and_run.sql` | PK(1) / UK(1) | 0 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 45 | `approved_scenario` | `DB-04` | `backend/db/migrations/DB-04__retrieval_and_run.sql` | PK(1) / UK(1) | 2 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 46 | `approved_scenario_revocation_event` | `DB-04` | `backend/db/migrations/DB-04__retrieval_and_run.sql` | PK(1) / UK(1) | 2 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 47 | `query_input_reference` | `DB-04` | `backend/db/migrations/DB-04__retrieval_and_run.sql` | PK(1) / UK(0) | 1 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 48 | `experiment_run` | `DB-04` | `backend/db/migrations/DB-04__retrieval_and_run.sql` | PK(1) / UK(0) | 4 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 49 | `query_run` | `DB-04` | `backend/db/migrations/DB-04__retrieval_and_run.sql` | PK(1) / UK(0) | 5 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 50 | `retrieval_candidate` | `DB-04` | `backend/db/migrations/DB-04__retrieval_and_run.sql` | PK(1) / UK(1) | 2 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 51 | `evidence_use` | `DB-04` | `backend/db/migrations/DB-04__retrieval_and_run.sql` | PK(1) / UK(0) | 3 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 52 | `idempotency_record` | `DB-00` | `backend/db/migrations/DB-00__stable_roots.sql` | PK(1) / UK(1) | 2 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 53 | `idempotency_attempt` | `DB-05` | `backend/db/migrations/DB-05__outcome_and_outbox.sql` | PK(1) / UK(2) | 2 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 54 | `publication_event` | `DB-03` | `backend/db/migrations/DB-03__wiki.sql` | PK(1) / UK(1) | 3 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 55 | `audit_event` | `DB-05` | `backend/db/migrations/DB-05__outcome_and_outbox.sql` | PK(1) / UK(2) | 2 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 56 | `transactional_outbox` | `DB-05` | `backend/db/migrations/DB-05__outcome_and_outbox.sql` | PK(1) / UK(1) | 0 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 57 | `release_version_member` | `DB-01` | `backend/db/migrations/DB-01__raw_document.sql` | PK(1) / UK(0) | 2 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 58 | `source_topic_mapping_version` | `DB-02` | `backend/db/migrations/DB-02__mapping_and_scope.sql` | PK(1) / UK(1) | 2 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 59 | `build_snapshot_source_version` | `DB-03` | `backend/db/migrations/DB-03__wiki.sql` | PK(1) / UK(0) | 2 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 60 | `wiki_build_validation_event` | `DB-03` | `backend/db/migrations/DB-03__wiki.sql` | PK(1) / UK(3) | 3 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 61 | `wiki_build_review_event` | `DB-03` | `backend/db/migrations/DB-03__wiki.sql` | PK(1) / UK(2) | 2 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 62 | `wiki_evidence_reference` | `DB-03` | `backend/db/migrations/DB-03__wiki.sql` | PK(1) / UK(1) | 1 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
| 63 | `raw_lifecycle_event` | `DB-01` | `backend/db/migrations/DB-01__raw_document.sql` | PK(1) / UK(1) | 4 | PASS（静态对齐 WP-02 / 真实 MySQL Not Run） |
