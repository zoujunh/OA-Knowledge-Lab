# P01-02｜逻辑数据模型 V0.2.2 修订补丁
- 基线：`65e3356c0d120b43a556b84772b35c9ee80520b2`；候选逻辑模型，非 DDL、未实施。

## 1. TopicGeneration / SearchIndexGeneration
TopicGeneration 权威字段：topic_key、source_epoch、publication_generation、active_build_id、active_index_generation_id、availability_state、updated_at。SearchIndexGeneration 增加 expected_publication_generation、target_publication_generation、source_epoch、expected_active_build_id、build_id、index_content_hash、status。target=expected+1；ready 不等于 active；CAS 失败置 stale/orphan，不可查询。唯一性候选键：(topic_key, build_id, target_publication_generation, index_type)。

## 2. WikiBuild 不可变性（P2-11）
WikiBuild 保存不可变构建快照：build_id、topic_key、captured_source_epoch、expected_publication_generation、expected_active_build_id、BuildSourceSnapshot hash、policy version/hash、逐来源 ACL hash、principal_mapping_version、as_of、schema/prompt/model ref（若获批）、output_hash、candidate_index_generation_id/hash、review state 引用。删除发布后才写入的 active_index_generation_id。active 指针仅在 TopicGeneration；历史激活关系用不可变 PublicationEvent。发布前后 WikiBuild immutable hash 不变。

## 3. AmendmentScope 与 BuildSourceSnapshot（P1-08/P1-05）
DocumentRelation 明确 source_document_version_id（旧）→target_document_version_id（新）、relation_type、effective_at、relation_evidence_id、scope_status。partial_amends 关联 1:N AmendmentScope：scope_id、relation_id、source_section_version_id、source_claim_key、target_section_version_id、target_claim_key、effective_at、evidence_anchor_id、scope_hash、validation_status。范围不完整为 unresolved，相关 topic fail closed。
WikiContribution 增加 claim_key、source_section_version_id、evidence_anchor_id、contribution_type、relation_scope_refs。BuildSourceSnapshot 是不可变实体，记录 build_id、document_version_id、raw/canonical hash、normalization_version、source_epoch、access_scope_id、policy version/hash、ACL hash、validity snapshot、required_for_build；整体 hash 绑定 WikiBuild。

## 4. QueryRun / ApprovedScenario（P2-12/16）
QueryRun 增加 query_mode、as_of、as_of_source、approved_scenario_version_id、experiment_config_version、principal_mapping_version、principal_id、source_epoch_snapshot、publication_generation_snapshot、active_build_id_snapshot、final_revalidation_result/at、result_class、failure_code、query_hash、started_at/completed_at。不得保存受限正文、正式题目或 Gold。
ApprovedScenario 不可变版本：scenario_id/version_id、approved_by/at、as_of、purpose、allowed_evaluator_principal_ids、status、config_hash、revocation event。撤销后新请求不可使用。ExperimentConfigVersion 不可变保存 experiment_as_of、实验组、K、预算及配置 hash；QueryRun 引用版本。

## 5. 幂等与审计
IdempotencyRecord 作用域为 principal+operation+key；同 key 不同 request hash 返回 409。PublicationEvent 不可变记录 topic、旧/新 generation、build/index ID、source_epoch、actor、request_id、时间及结果 hash。AuditEvent 不记录受限正文/Gold。以上均为逻辑实体，不定义物理表、SQL 类型、索引、外键或 DDL。
