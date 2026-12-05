# P01｜逻辑数据模型候选 V0.2

- 状态：候选设计，待 03 审查；非 DDL、未实施
- 依据：L-007、技术契约候选 V0.2
- 适用：独立 OA Knowledge Lab；不映射正式 OA 九张核心表

## 1. 建模原则

1. MySQL 仅作为 Lab 的权威元数据存储；Lucene、Dense Vector 和 Wiki 内容索引均可重建。
2. Raw 文档版本不可变；更新创建新版本，不覆盖旧版本。
3. 业务身份 ID、版本 ID、内容哈希、Git Object ID 各自独立。
4. 所有内容读取必须经过服务端 Principal、有效时间、权限和 generation 校验。
5. 本模型是逻辑实体建议，不锁定物理表数量、列类型、DDL、索引实现或迁移方式。
6. 不连接或修改正式 OA 数据库。

## 2. 核心实体

| 实体 | 主键建议 | 职责 | 关键属性 |
|---|---|---|---|
| DatasetRelease | release_id | 不可变数据集快照 | release_name、created_at、source_commit、manifest_hash、status |
| LogicalDocument | logical_document_id | 跨版本逻辑文档身份 | stable_doc_key、category、owner_domain、created_at |
| DocumentVersion | document_version_id | 不可变文档版本及生命周期 | logical_document_id、version_label、title、published_at、effective_from、valid_until_exclusive、withdrawn_at、lifecycle_status、access_scope_id、raw_blob_sha256、canonical_text_sha256、normalization_version、git_object_id、raw_location、canonical_location |
| DocumentRelation | relation_id | 版本间关系 | from_version_id、to_version_id、relation_type（full_supersedes/partial_amends/related）、effective_at、evidence_ref |
| AccessScope | access_scope_id | 实验访问范围 | role_allow_set、department_allow_set、metadata_visibility、body_visibility、policy_version |
| ExperimentPrincipal | principal_id | 服务端受控身份 | principal_key、role_set、department_set、enabled、mapping_version |
| SectionVersion | section_version_id | 稳定章节及版本定位 | logical_section_id、document_version_id、heading_path、section_order、canonical_text_sha256、start_cp、end_cp |
| EvidenceAnchor | evidence_id | 原文证据定位 | release_id、document_version_id、section_version_id、canonical_text_sha256、start_cp、end_cp、quote_hash、quote_text |
| WikiPage | wiki_page_id | 主题逻辑页面 | topic_key、title、access_scope_id、lifecycle_status |
| WikiBuild | build_id | 不可变构建快照 | wiki_page_id、generation、as_of、schema_version、prompt_version、model_ref、input_manifest_hash、status、output_hash、reviewed_by、reviewed_at |
| WikiContribution | contribution_id | Wiki 与来源版本贡献关系 | build_id、document_version_id、evidence_id、claim_key、contribution_type |
| TopicGeneration | topic_key | 权威主题发布代次 | active_generation、pending_generation、updated_at、invalid_reason |
| SearchIndexGeneration | index_generation_id | Lucene/Dense 派生索引快照 | generation、index_type、model_ref、analyzer_ref、build_id、status、created_at |
| EmbeddingRecord | embedding_id | 文本向量 | chunk_id、document_version_id/wiki_build_id、model_ref、dimension、vector_format、normalization、vector_bytes_ref、content_hash |
| ChunkRecord | chunk_id | 运行时检索片段 | source_type、source_version_ref、section_version_id、start_cp、end_cp、canonical_text_sha256、chunker_version、token_count |
| ExperimentRun | run_id | 实验运行元数据 | experiment_group、dataset_release_id、code_commit、config_hash、model_ref、prompt_hash、as_of、principal_id、started_at、status |
| QueryRun | query_run_id | 单次问题执行 | run_id、question_id、query_hash、principal_id、as_of、generation_snapshot、outcome、latency_ms、failure_code |
| RetrievalCandidate | candidate_id | 原始候选排序与来源 | query_run_id、rank、source_type、chunk_id、score、generation、selected |
| EvidenceUse | evidence_use_id | 最终 prompt/回答使用的证据 | query_run_id、evidence_id、included_in_prompt、citation_emitted、validation_status |
| ModelArtifact | model_ref | 模型与运行器不可变标识 | provider、model_name、digest、quantization、dimension、tokenizer、query_prefix、document_prefix、pooling、normalization |
| AuditEvent | event_id | 管理与生命周期审计 | actor_principal、action、target_type、target_id、request_id、before_hash、after_hash、result、occurred_at |
| IdempotencyRecord | idempotency_key | 写操作幂等 | operation、request_hash、result_ref、created_at、expires_at |

## 3. 关系与基数

- DatasetRelease 1:N DocumentVersion（一个发布快照引用一组不可变版本）。
- LogicalDocument 1:N DocumentVersion；同一逻辑文档可有多个版本。
- DocumentVersion N:M DocumentVersion，经 DocumentRelation 表达替代、局部修订或关联；完整替代不得由时间先后自动推断。
- AccessScope 1:N DocumentVersion；一个文档版本绑定一个明确正文访问范围。
- DocumentVersion 1:N SectionVersion；SectionVersion 1:N EvidenceAnchor。
- WikiPage 1:N WikiBuild；WikiBuild N:M DocumentVersion，经 WikiContribution 关联来源。
- WikiBuild 1:N WikiContribution；贡献必须引用具体 DocumentVersion 和可验证 EvidenceAnchor。
- TopicGeneration 1:N WikiPage/Index generation（以 topic_key 和 generation 对齐）。
- DocumentVersion/ WikiBuild 1:N ChunkRecord；ChunkRecord 1:N EmbeddingRecord（不同模型版本分别保存）。
- ExperimentRun 1:N QueryRun；QueryRun 1:N RetrievalCandidate/EvidenceUse。
- ExperimentPrincipal 1:N QueryRun/AuditEvent。
- ModelArtifact 1:N EmbeddingRecord/ExperimentRun。

## 4. 关键唯一性与完整性约束

1. `stable_doc_key` 在数据集命名空间内唯一；版本 ID 全局唯一且不可复用。
2. DocumentVersion 的 raw_blob_sha256、canonical_text_sha256 分别校验；二者不得互相代替。
3. EvidenceAnchor 必须绑定 document_version_id + canonical_text_sha256 + normalization_version；偏移采用 0-based Unicode code point 半开区间。
4. EvidenceAnchor 的 quote_text 必须与 canonical 文本区间精确相等；quote_hash 对 UTF-8 quote bytes 计算。
5. supersedes/partial_amends 关系须有显式证据及生效时间；禁止自指和循环；局部修订不能自动使整份来源失效。
6. 同一 topic_key 的 active_generation 单调递增；不能回退到较小 generation。
7. WikiBuild 仅当来源快照、权限、主题 Schema、generation 均匹配时可标记 active。
8. EmbeddingRecord 必须与 ModelArtifact 的 digest、维度、tokenizer、前后缀、池化和归一化契约匹配。
9. RetrievalCandidate 排名需有确定性 tie-break，记录原始 score 与最终排序。
10. ExperimentRun 固定 dataset release、代码 Commit、配置哈希、模型、prompt、principal 和 as_of。
11. IdempotencyRecord 对相同 key 的不同 request_hash 必须拒绝，不能复用旧结果。
12. 受限正文和 Gold 不写入普通应用日志；审计仅保存必要引用、哈希和动作元数据。

## 5. 生命周期状态（逻辑）

DocumentVersion 工作流状态候选：draft → pending_review → published → withdrawn。撤回不可逆；恢复必须创建新版本或新发布事件，不得把已撤回版本直接改回 current。是否允许 archived 状态留待实施规格。到期不是持久化状态，依据时间派生。

WikiBuild：building → validated → pending_review → active；失败状态 failed/rejected。新 generation 激活前旧 generation 先在权威层失效，故可能出现短暂不可服务窗口；不允许旧代次回退。

SearchIndexGeneration：building → ready → active / stale / failed。索引 active 仍需与 TopicGeneration 当前值一致，索引状态不能覆盖权威权限/有效期校验。

## 6. 权限模型逻辑

AccessScope 由 role_allow_set 与 department_allow_set 表达：
- 空集合语义必须显式区分“无限制”与“无主体可读”，禁止以 NULL 模糊表示；
- 同维度 allow values OR；
- role 与 department 维度 AND；
- admin 具有管理权限不意味着 body_read；
- metadata_visibility 与 body_visibility 分离；
- Wiki access scope 不超过全部来源 scope 的交集；
- 查询主体由 ExperimentPrincipal 服务端解析，客户端不可覆盖。

## 7. 证据与坐标

规范化文本固定 UTF-8/LF；`start_cp`/`end_cp` 是 0-based Unicode code point 半开区间。Java 侧必须用 codePointCount/offsetByCodePoints 显式转换到 UTF-16 index。所有坐标绑定 canonical hash 与 normalization version；哈希不匹配、越界或摘录不一致均使证据无效。

## 8. 索引与失效

MySQL TopicGeneration/DocumentVersion/AccessScope 是权威。Lucene、Dense Vector 和 Wiki build 内容为派生。撤回、权限收紧、来源版本更新或时效变化先递增 generation 并使旧代次不可服务，再异步清理/重建。检索命中需携带 generation，装配证据和响应前复核；任何不一致 fail closed。

## 9. 未决物理设计

以下不在本逻辑模型中定案：物理表数量、字段 SQL 类型、JSON 与关联表取舍、索引列、外键级联策略、事务隔离级别、锁策略、分区、Blob 存储介质、向量字节序最终值、精确索引结构、数据保留期。须在 P01-04 实施规格中进一步设计并由 03 审查，任何 DDL 另需负责人授权。
