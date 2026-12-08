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


---

## Antigravity Pro 协同监督｜129 条 FK 逐条追踪矩阵

`[Antigravity Pro/协同监督与交付管理] [P02a / A-02] [1d031c55957608b301bf877ac00801c938e68035]`

- **静态核验依据**：`node backend/db/verify-migrations.mjs`（退出码 `0`）与逐条解析 `FK-01`（102 条）、`FK-02`（15 条，六组循环基础边）、`FK-03`（12 条，可空指针与 Outcome 反向引用）SQL 文件，对照 WP-07 附录 A。
- **统计核对**：合计 **129 条** `ON DELETE RESTRICT ON UPDATE RESTRICT` 外键，其中复合 FK **59 条**（列顺序与父表 PK/UK 完全一致）。
- **真实 MySQL 字典核验状态**：`Not Run`（受 `G0-06 NOT AUTHORIZED` 约束）。

| FK 编号 | 子表/子列 | 父表/父列 | 复合 FK | 安装阶段 | 核验状态 |
|---|---|---|---|---|---|
| `fk_3_1` | `document_version(logical_document_id)` | `logical_document(logical_document_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_3_2` | `document_version(creator_principal_id)` | `experiment_principal(principal_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_3_3` | `document_version(access_scope_id)` | `access_scope(access_scope_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_4_1` | `document_relation(source_document_version_id)` | `document_version(document_version_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_4_2` | `document_relation(target_document_version_id)` | `document_version(document_version_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_4_3` | `document_relation(relation_evidence_id)` | `evidence_anchor(evidence_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_4_4` | `document_relation(scope_reviewed_by)` | `experiment_principal(principal_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_5_2` | `document_review(reviewer_principal_id)` | `experiment_principal(principal_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_6_1` | `section_version(document_version_id,canonical_text_sha256,normalization_version)` | `document_version(document_version_id,canonical_text_sha256,normalization_version)` | 是 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_7_1` | `evidence_anchor(release_id,document_version_id)` | `release_version_member(release_id,document_version_id)` | 是 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_7_2` | `evidence_anchor(document_version_id,section_version_id)` | `section_version(document_version_id,section_version_id)` | 是 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_7_3` | `evidence_anchor(document_version_id,canonical_text_sha256,normalization_version)` | `document_version(document_version_id,canonical_text_sha256,normalization_version)` | 是 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_8_1` | `access_scope(policy_domain_key,policy_version)` | `policy_version(policy_domain_key,policy_version)` | 是 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_9_1` | `access_scope_member(access_scope_id)` | `access_scope(access_scope_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_10_1` | `access_scope_binding(logical_document_id)` | `logical_document(logical_document_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_10_2` | `access_scope_binding(policy_domain_key,access_scope_id)` | `access_scope(policy_domain_key,access_scope_id)` | 是 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_11_1` | `acl_version(logical_document_id)` | `logical_document(logical_document_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_11_2` | `acl_version(policy_domain_key,access_scope_id)` | `access_scope(policy_domain_key,access_scope_id)` | 是 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_11_3` | `acl_version(policy_domain_key,policy_version,policy_hash)` | `policy_version(policy_domain_key,policy_version,policy_hash)` | 是 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_12_1` | `policy_guard(policy_domain_key,policy_version,policy_hash)` | `policy_definition(policy_domain_key,policy_version,policy_hash)` | 是 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_13_1` | `policy_version(created_by)` | `experiment_principal(principal_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_14_1` | `policy_definition(policy_domain_key,policy_version,policy_hash)` | `policy_version(policy_domain_key,policy_version,policy_hash)` | 是 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_15_1` | `policy_binding(access_binding_id,logical_document_id,policy_domain_key,access_scope_id)` | `access_scope_binding(binding_id,logical_document_id,policy_domain_key,access_scope_id)` | 是 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_15_2` | `policy_binding(acl_version_id,logical_document_id,policy_domain_key,access_scope_id,policy_version,policy_hash,acl_hash)` | `acl_version(acl_version_id,logical_document_id,policy_domain_key,access_scope_id,policy_version,policy_hash,acl_hash)` | 是 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_16_1` | `principal_mapping_guard(principal_mapping_domain_key)` | `principal_mapping_domain(principal_mapping_domain_key)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_19_1` | `principal_membership(principal_id)` | `experiment_principal(principal_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_19_2` | `principal_membership(domain_key)` | `principal_mapping_domain(principal_mapping_domain_key)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_20_1` | `principal_mapping_dependency(principal_mapping_domain_key)` | `principal_mapping_domain(principal_mapping_domain_key)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_20_2` | `principal_mapping_dependency(logical_document_id)` | `logical_document(logical_document_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_21_1` | `source_mapping_manifest_snapshot(logical_document_id)` | `logical_document(logical_document_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_23_1` | `source_topic_mapping(topic_key)` | `topic_mapping_manifest(topic_key)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_23_2` | `source_topic_mapping(logical_document_id,document_version_id)` | `document_version(logical_document_id,document_version_id)` | 是 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_24_1` | `topic_mapping_manifest_snapshot(topic_key)` | `topic_mapping_manifest(topic_key)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_25_2` | `claim_inventory(inventory_creator_principal_id)` | `experiment_principal(principal_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_26_1` | `claim_inventory_section(inventory_id,document_version_id)` | `claim_inventory(inventory_id,document_version_id)` | 是 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_26_2` | `claim_inventory_section(document_version_id,section_version_id)` | `section_version(document_version_id,section_version_id)` | 是 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_27_1` | `claim_inventory_claim(inventory_id,section_version_id,document_version_id)` | `claim_inventory_section(inventory_id,section_version_id,document_version_id)` | 是 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_27_2` | `claim_inventory_claim(document_version_id,section_version_id,evidence_anchor_id)` | `evidence_anchor(document_version_id,section_version_id,evidence_id)` | 是 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_28_2` | `claim_inventory_attestation(reviewer_principal_id)` | `experiment_principal(principal_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_29_2` | `amendment_scope(source_claim_inventory_id,source_inventory_version,source_claim_inventory_hash,source_inventory_attestation_id)` | `claim_inventory_attestation(inventory_id,inventory_version,inventory_manifest_hash,attestation_id)` | 是 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_29_3` | `amendment_scope(target_claim_inventory_id,target_inventory_version,target_claim_inventory_hash,target_inventory_attestation_id)` | `claim_inventory_attestation(inventory_id,inventory_version,inventory_manifest_hash,attestation_id)` | 是 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_29_4` | `amendment_scope(created_by)` | `experiment_principal(principal_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_30_1` | `amendment_scope_entry(scope_version_id)` | `amendment_scope(scope_version_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_30_2` | `amendment_scope_entry(source_inventory_id,source_section_version_id,source_claim_key,source_claim_text_sha256,source_document_version_id)` | `claim_inventory_claim(inventory_id,section_version_id,claim_key,claim_text_sha256,document_version_id)` | 是 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_30_3` | `amendment_scope_entry(target_inventory_id,target_section_version_id,target_claim_key,target_claim_text_sha256,target_document_version_id)` | `claim_inventory_claim(inventory_id,section_version_id,claim_key,claim_text_sha256,document_version_id)` | 是 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_31_1` | `amendment_scope_evidence_ref(scope_entry_id)` | `amendment_scope_entry(scope_entry_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_31_2` | `amendment_scope_evidence_ref(evidence_id)` | `evidence_anchor(evidence_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_32_2` | `scope_review_event(reviewer_principal_id)` | `experiment_principal(principal_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_33_2` | `wiki_page(access_scope_id)` | `access_scope(access_scope_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_34_3` | `wiki_build(created_by)` | `experiment_principal(principal_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_34_4` | `wiki_build(model_ref)` | `model_artifact(model_ref)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_35_2` | `build_source_snapshot(topic_key,topic_mapping_version,topic_mapping_hash)` | `topic_mapping_manifest_snapshot(topic_key,topic_mapping_version,topic_mapping_hash)` | 是 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_36_1` | `build_source_snapshot_entry(build_id,topic_key)` | `build_source_snapshot(build_id,topic_key)` | 是 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_36_2` | `build_source_snapshot_entry(mapping_id,mapping_version,topic_key,logical_document_id,document_version_id)` | `source_topic_mapping_version(mapping_id,mapping_version,topic_key,logical_document_id,document_version_id)` | 是 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_36_3` | `build_source_snapshot_entry(access_scope_id)` | `access_scope(access_scope_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_37_1` | `build_source_ref(build_id,mapping_id)` | `build_source_snapshot_entry(build_id,mapping_id)` | 是 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_38_1` | `wiki_contribution(build_id,topic_key)` | `wiki_build(build_id,topic_key)` | 是 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_38_2` | `wiki_contribution(logical_document_id,document_version_id)` | `document_version(logical_document_id,document_version_id)` | 是 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_38_3` | `wiki_contribution(document_version_id,source_section_version_id,evidence_id)` | `evidence_anchor(document_version_id,section_version_id,evidence_id)` | 是 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_40_2` | `search_index_generation(model_ref)` | `model_artifact(model_ref)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_41_1` | `chunk_record(document_version_id)` | `document_version(document_version_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_41_2` | `chunk_record(wiki_build_id)` | `wiki_build(build_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_41_3` | `chunk_record(document_version_id,section_version_id)` | `section_version(document_version_id,section_version_id)` | 是 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_43_1` | `embedding_record(chunk_id)` | `chunk_record(chunk_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_43_2` | `embedding_record(model_ref)` | `model_artifact(model_ref)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_45_1` | `approved_scenario(approved_by)` | `experiment_principal(principal_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_45_2` | `approved_scenario(config_version_id)` | `experiment_config_version(config_version_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_46_1` | `approved_scenario_revocation_event(scenario_version_id)` | `approved_scenario(scenario_version_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_46_2` | `approved_scenario_revocation_event(revoked_by)` | `experiment_principal(principal_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_47_1` | `query_input_reference(dataset_release_id)` | `dataset_release(release_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_48_1` | `experiment_run(dataset_release_id)` | `dataset_release(release_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_48_2` | `experiment_run(config_version_id)` | `experiment_config_version(config_version_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_48_3` | `experiment_run(model_ref)` | `model_artifact(model_ref)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_48_4` | `experiment_run(principal_id)` | `experiment_principal(principal_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_49_1` | `query_run(run_id)` | `experiment_run(run_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_49_2` | `query_run(query_input_ref_id)` | `query_input_reference(query_input_ref_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_49_3` | `query_run(config_version_id)` | `experiment_config_version(config_version_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_49_4` | `query_run(scenario_version_id)` | `approved_scenario(scenario_version_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_49_5` | `query_run(principal_id)` | `experiment_principal(principal_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_50_1` | `retrieval_candidate(query_run_id)` | `query_run(query_run_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_50_2` | `retrieval_candidate(chunk_id)` | `chunk_record(chunk_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_51_1` | `evidence_use(query_run_id)` | `query_run(query_run_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_51_2` | `evidence_use(evidence_id)` | `evidence_anchor(evidence_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_51_3` | `evidence_use(wiki_evidence_id)` | `wiki_evidence_reference(wiki_evidence_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_52_1` | `idempotency_record(principal_id)` | `experiment_principal(principal_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_54_1` | `publication_event(build_id,topic_key)` | `wiki_build(build_id,topic_key)` | 是 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_54_2` | `publication_event(index_generation_id,topic_key,build_id,source_epoch,publication_generation)` | `search_index_generation(index_generation_id,topic_key,build_id,source_epoch,target_publication_generation)` | 是 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_54_3` | `publication_event(actor_principal_id)` | `experiment_principal(principal_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_55_1` | `audit_event(actor_principal_id)` | `experiment_principal(principal_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_57_1` | `release_version_member(release_id)` | `dataset_release(release_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_57_2` | `release_version_member(document_version_id)` | `document_version(document_version_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_58_1` | `source_topic_mapping_version(topic_key,mapping_id)` | `source_topic_mapping(topic_key,mapping_id)` | 是 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_58_2` | `source_topic_mapping_version(logical_document_id,document_version_id)` | `document_version(logical_document_id,document_version_id)` | 是 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_59_1` | `build_snapshot_source_version(build_id)` | `build_source_snapshot(build_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_59_2` | `build_snapshot_source_version(logical_document_id,source_mapping_version,source_mapping_hash)` | `source_mapping_manifest_snapshot(logical_document_id,source_mapping_version,source_mapping_hash)` | 是 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_60_2` | `wiki_build_validation_event(validator_principal_id)` | `experiment_principal(principal_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_61_2` | `wiki_build_review_event(reviewer_principal_id)` | `experiment_principal(principal_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_62_1` | `wiki_evidence_reference(contribution_id,build_id,publication_generation)` | `wiki_contribution(contribution_id,build_id,publication_generation)` | 是 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_63_1` | `raw_lifecycle_event(document_version_id,canonical_text_sha256,normalization_version)` | `document_version(document_version_id,canonical_text_sha256,normalization_version)` | 是 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_63_2` | `raw_lifecycle_event(document_version_id,review_id)` | `document_review(document_version_id,review_id)` | 是 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_63_3` | `raw_lifecycle_event(actor_principal_id)` | `experiment_principal(principal_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_63_4` | `raw_lifecycle_event(audit_event_id)` | `audit_event(event_id)` | 否 | `FK-01` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_5_1` | `document_review(document_version_id)` | `document_version(document_version_id)` | 否 | `FK-02` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_25_1` | `claim_inventory(document_version_id,canonical_text_sha256,normalization_version)` | `document_version(document_version_id,canonical_text_sha256,normalization_version)` | 是 | `FK-02` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_28_1` | `claim_inventory_attestation(inventory_id,inventory_version,inventory_manifest_hash)` | `claim_inventory(inventory_id,inventory_version,inventory_manifest_hash)` | 是 | `FK-02` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_29_1` | `amendment_scope(relation_id)` | `document_relation(relation_id)` | 否 | `FK-02` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_32_1` | `scope_review_event(relation_id,scope_version_id,scope_manifest_hash)` | `amendment_scope(relation_id,scope_version_id,scope_manifest_hash)` | 是 | `FK-02` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_35_1` | `build_source_snapshot(build_id,topic_key,build_source_snapshot_hash)` | `wiki_build(build_id,topic_key,build_source_snapshot_hash)` | 是 | `FK-02` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_60_1` | `wiki_build_validation_event(build_id,output_hash,build_source_snapshot_hash)` | `wiki_build(build_id,output_hash,build_source_snapshot_hash)` | 是 | `FK-02` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_60_3` | `wiki_build_validation_event(build_id,build_source_snapshot_hash)` | `build_source_snapshot(build_id,build_source_snapshot_hash)` | 是 | `FK-02` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_61_1` | `wiki_build_review_event(build_id,output_hash,validation_event_id)` | `wiki_build_validation_event(build_id,output_hash,validation_event_id)` | 是 | `FK-02` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_33_1` | `wiki_page(topic_key)` | `topic_generation(topic_key)` | 否 | `FK-02` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_34_1` | `wiki_build(wiki_page_id,topic_key)` | `wiki_page(wiki_page_id,topic_key)` | 是 | `FK-02` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_34_2` | `wiki_build(topic_key)` | `topic_generation(topic_key)` | 否 | `FK-02` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_40_1` | `search_index_generation(build_id,topic_key)` | `wiki_build(build_id,topic_key)` | 是 | `FK-02` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_53_1` | `idempotency_attempt(idempotency_record_id)` | `idempotency_record(idempotency_record_id)` | 否 | `FK-02` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_55_2` | `audit_event(idempotency_record_id,attempt_id)` | `idempotency_attempt(idempotency_record_id,attempt_id)` | 是 | `FK-02` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_3_4` | `document_version(document_version_id,current_inventory_id,current_inventory_version)` | `claim_inventory(document_version_id,inventory_id,inventory_version)` | 是 | `FK-03` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_3_5` | `document_version(document_version_id,current_review_id)` | `document_review(document_version_id,review_id)` | 是 | `FK-03` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_25_3` | `claim_inventory(inventory_id,current_attestation_id,attestation_version)` | `claim_inventory_attestation(inventory_id,attestation_id,attestation_version)` | 是 | `FK-03` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_4_5` | `document_relation(relation_id,current_scope_version_id,current_scope_version)` | `amendment_scope(relation_id,scope_version_id,scope_version)` | 是 | `FK-03` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_4_6` | `document_relation(relation_id,current_scope_version_id,current_scope_review_event_id)` | `scope_review_event(relation_id,scope_version_id,scope_review_event_id)` | 是 | `FK-03` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_34_5` | `wiki_build(build_id,output_hash,build_source_snapshot_hash,current_validation_event_id)` | `wiki_build_validation_event(build_id,output_hash,build_source_snapshot_hash,validation_event_id)` | 是 | `FK-03` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_34_6` | `wiki_build(build_id,output_hash,current_validation_event_id,current_review_event_id)` | `wiki_build_review_event(build_id,output_hash,validation_event_id,review_event_id)` | 是 | `FK-03` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_34_7` | `wiki_build(candidate_index_generation_id,topic_key,build_id,candidate_index_hash)` | `search_index_generation(index_generation_id,topic_key,build_id,index_content_hash)` | 是 | `FK-03` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_39_1` | `topic_generation(active_build_id,topic_key)` | `wiki_build(build_id,topic_key)` | 是 | `FK-03` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_39_2` | `topic_generation(active_index_generation_id,topic_key,active_build_id,source_epoch,publication_generation)` | `search_index_generation(index_generation_id,topic_key,build_id,source_epoch,target_publication_generation)` | 是 | `FK-03` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_52_2` | `idempotency_record(idempotency_record_id,current_attempt_id)` | `idempotency_attempt(idempotency_record_id,attempt_id)` | 是 | `FK-03` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
| `fk_53_2` | `idempotency_attempt(outcome_audit_event_id,idempotency_record_id,attempt_id)` | `audit_event(event_id,outcome_record_id,outcome_attempt_id)` | 是 | `FK-03` | PASS（静态对齐 WP-07 附录 A / 真实 MySQL Not Run） |
