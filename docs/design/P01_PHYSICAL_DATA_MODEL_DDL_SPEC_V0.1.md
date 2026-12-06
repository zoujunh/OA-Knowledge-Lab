# P01-04｜WP-02 物理数据模型与 DDL 规格 V0.1

- **工作包**：WP-02｜逻辑模型到物理数据模型 / DDL 规格
- **版本状态**：Candidate / Working Draft；待 WP-02 独立审查、P01-04 整体审查及负责人验收
- **编制日期**：2026-12-06
- **适用仓库**：`zoujunh/OA-Knowledge-Lab`
- **任务分支**：`docs/p01-04-implementation-spec`
- **授权依据**：L-011
- **上游架构**：WP-01 `P01_MVP_MODULE_ARCHITECTURE_V0.1.md`（Blob SHA `3a7c0ab30cb797656791f2ba89c340b1684fb934`）
- **逻辑模型冻结基线**：P01-02 V0.2.7，`docs/p01-02-contract-v09` @ `0bc14643f50d946971715ecdc9349a59d7d65605`
- **核心逻辑模型 Blob SHA**：`02c42fc7a763d7c47b33d381ce0c52ec7aca252f`
- **核心技术契约 Blob SHA**：`adfdf96931238f8e0c4e924982dac55841eb90a4`
- **P01-03 输入基线**：`fix/p01-03-v03-r2` @ `8120745c11c132034f3c2075398b558f92d0aac0`

> 本文提出独立 Lab 数据库的候选物理映射、字段类型、约束、索引、存储方式与事务边界。它不修改冻结逻辑模型，不定义正式 OA 九张核心表，不是已批准 DDL，也不表示数据库已创建或连接。本文中的 SQL 仅供评审，严禁直接执行。

---

## 1. 设计目标与边界

### 1.1 本工作包需要回答的问题

1. 将 P01-02 V0.2～V0.2.7 累积逻辑实体映射到独立 Lab 物理表。
2. 为每个字段提出 SQL 类型、可空性、默认值和语义约束。
3. 明确主键、外键、唯一约束、查询索引及不可变历史记录策略。
4. 明确 JCS manifest、SHA-256、原始/规范化内容和 Float32 向量的存储方式。
5. 将幂等、CAS、全局锁序、事务原子性、Outbox 与 fail-closed 规则落实到物理设计。
6. 记录当前逻辑基线中尚未解决的语义冲突，不擅自选择或静默修正。

### 1.2 强制隔离边界

- 仅用于独立 OA Knowledge Lab 数据库/schema；不连接、不读取、不修改正式 OA 的 `oa_system` 或其他正式数据库。
- 不映射、不复用、不迁移正式 OA 九张核心表。
- 不修改 P01-02 七份冻结文件、P01-03 V0.3 数据集、Gold、Manifest 或历史版本。
- 本阶段不创建数据库、不创建账号、不连接数据库、不执行 DDL/DML、不安装依赖。
- 所有表名、字段名、类型、索引和 SQL 均为候选设计；不得因写入 GitHub 而视为负责人批准。
- P01-04 完成不自动授权 P02；本文件不授权实际数据库操作。

### 1.3 规范输入及优先级

| 输入 | 固定身份 | 对本设计的约束 |
|---|---|---|
| P01-02 冻结批准 | L-009；固定 HEAD `0bc14643f50d946971715ecdc9349a59d7d65605` | V0.2.7 是 V0.2～V0.2.6 的累积补丁；未覆盖旧条款继续有效 |
| 逻辑数据模型 V0.2 | Blob `2d039b92a2d875eaaa4aa83b2fd550492884aee2` | 初始实体、关系、证据坐标、权限和实验记录 |
| 逻辑模型 V0.2.1～V0.2.6 | 冻结分支对应版本文件 | DocumentReview、TopicGeneration、Guard、Inventory、Scope、IdempotencyAttempt 等累积修订 |
| 逻辑模型 V0.2.7 | Blob `02c42fc7a763d7c47b33d381ce0c52ec7aca252f` | SourceMappingManifest v3、TopicMappingManifest v1、双输入 Snapshot、Attempt 终态、当前 Inventory/Scope 规则 |
| 技术契约 V0.2.7 | Blob `adfdf96931238f8e0c4e924982dac55841eb90a4` | 全局锁排序、API-04/API-07 并发、事务原子性、权限撤销与失效门禁 |
| API 契约 V0.2.7 | Blob `8481b36c53f5fc12aca29c0e8535796a7fdfad7d` | API-01～API-21 的写入、CAS、幂等、权限和错误语义 |
| 负责人决策 | L-007、L-008、L-009、L-011 | OR/AND 权限语义、职责分离、冻结基线与本阶段授权边界 |
| R08 候选研究 | Blob `cf2f23b1c29a47013349811af7bc9395530d122a` | MySQL 独立实验库、Float32 BLOB、轻量 MVP；均不自动成为最终选型 |
| WP-01 | Blob `3a7c0ab30cb797656791f2ba89c340b1684fb934` | 12 个模块边界、权威数据/派生索引分离 |

### 1.4 版本冲突处理

V0.2.7 明确覆盖的字段和规则优先；未覆盖内容按 V0.2～V0.2.6 累积继承。若发现旧补丁之间存在未被明确覆盖的矛盾，必须登记为开放问题，不得在 DDL 中自行选边。

---

## 2. 候选数据库方言与类型约定

### 2.1 数据库候选

- **候选引擎**：MySQL 8.x + InnoDB。
- **候选字符集**：`utf8mb4`。
- **候选排序规则**：`utf8mb4_0900_bin`；若最终运行版本不支持，须在 WP-06 重新比较，不得静默改为大小写不敏感排序。
- **候选事务隔离**：InnoDB；具体隔离级别、锁等待超时、死锁重试与连接池参数尚未批准，留待 WP-06 / P02 前置核验。
- **候选 schema 名**：`oa_knowledge_lab`（仅名称建议，未创建、未批准）。
- P01-01 记录的 MySQL 8.1.0 是 2026-12-05 环境快照，不代表当前服务版本或兼容性已经复核。

不在本阶段锁定精确 MySQL patch 版本、驱动版本、字符集 collation、连接池、隔离级别或生产部署方式。

### 2.2 通用字段类型

| 逻辑类型 | 候选 SQL 类型 | 规则 |
|---|---|---|
| 稳定 ID / Key | `VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin` | 非空；大小写敏感；不得依赖数据库自增 ID 表达业务身份 |
| Hash | `CHAR(64) CHARACTER SET ascii COLLATE ascii_bin` | 64 位小写 SHA-256 hex；非空，除逻辑明确允许 null |
| 版本号 / JCS 安全整数 | `BIGINT UNSIGNED` | 对进入 JCS 的数值增加 `CHECK (value <= 9007199254740991)`；按实体规则要求 >=0 或 >=1 |
| UTC 时间瞬时值 | `DATETIME(6)` | 应用层统一 UTC；读写不得依赖服务器本地时区；JCS 输出固定六位微秒 `...ffffffZ` |
| 纯日期 | `DATE` | 不转换为 UTC 午夜 |
| 布尔值 | `TINYINT(1)` | 仅 0/1，并增加 CHECK |
| 状态 / 枚举 | `VARCHAR(32)` 或 `VARCHAR(64)` | 采用 CHECK 或应用层固定枚举；不建议使用 MySQL ENUM 造成升级耦合 |
| 短文本 | `VARCHAR(n)` | 标题、类型、错误码等；长度上限须与 API 契约一致 |
| 长文本 | `MEDIUMTEXT` | 仅用于非 JCS 原文片段/候选内容；不得用于存储密钥或 Gold |
| 精确 JCS 字节 | `MEDIUMBLOB` | 存储规范化后的 UTF-8 无 BOM 字节；hash 对该字节计算 |
| 向量字节 | `LONGBLOB` 或按容量评估的 BLOB | Float32 binary payload；dimension、format、normalization 和 vector hash 必须单独记录 |
| JSON 非哈希配置 | `JSON`（可选） | 不允许直接将 MySQL JSON 序列化字节当作 JCS/hash 输入 |

### 2.3 标识符和排序

1. 主键使用逻辑模型中的稳定字符串 ID；不以自增整数代替 document_version_id、build_id、relation_id、mapping_id、attempt_id 等业务身份。
2. 内部纯技术行可使用稳定 ID；如未来确需 BIGINT surrogate key，必须同时保留逻辑 ID 的唯一约束，不得改变 API 和 manifest 身份。
3. 依赖 UTF-8 无符号字节序的排序，必须在应用层以 UTF-8 bytes 执行；不能假定任意数据库 collation 排序与 JCS 规则完全等价。
4. 复合 ID 的锁排序编码必须使用冻结契约规定的无歧义长度前缀编码。
5. 所有 ID/hash 的比较、唯一性和索引必须大小写敏感；不得将 hash 转为大写或忽略大小写。

### 2.4 删除与更新策略

- `access_scope_member` 是 AccessScope 的物理子项，不是新的独立锁排序实体；其增删改只能在对应 PolicyGuard 排他保护下完成，并与 ACLVersion / PolicyBinding / 来源投影的更新处于同一权威事务。
- `principal_membership` 是 PrincipalMappingDomain 的物理子项；其增删改只能在 PrincipalMappingGuard 排他保护下完成，并与 PrincipalMappingDependency 及受影响 LogicalDocument / TopicGeneration 的更新处于同一权威事务。
- 其他无独立锁层的子项（ClaimInventory sections/claims、AmendmentScope entries/evidence refs、WikiContribution relation refs）必须在其父逻辑实体已按冻结锁序取得锁后写入，不得自行创建反向锁序。

- `principal_mapping_guard` 与 `principal_mapping_domain` 虽分别承担锁保护和当前映射域状态，但其 mapping_version/hash 必须在同一权威事务保持一致；任何不一致均 fail closed。
- `policy_guard` 当前 policy_version/hash 必须与对应 `policy_version` / `policy_definition` 当前记录一致；不得使用旧缓存策略继续授权。
- CapabilityDecision / CapabilityGrant 是从 AccessScopeBinding、PolicyBinding、PolicyVersion/PolicyDefinition 和当前 Principal 映射派生的只读判定结果；**不建立独立可变 capability_grant 权威表**。


- Raw DocumentVersion、DocumentReview、ClaimInventory、Attestation、AmendmentScope、ScopeReviewEvent、BuildSourceSnapshot、PublicationEvent、AuditEvent、IdempotencyAttempt 等不可变记录不得物理覆盖或删除。
- 需要撤回、替代、退休时使用冻结状态/版本语义；不使用级联删除历史。
- 外键默认 `ON DELETE RESTRICT`，不采用 `ON DELETE CASCADE` 清除业务历史。
- 稳定 ID 不允许更新；版本推进创建新版本或事件。
- 派生索引可重建，但重建不能成为权限或生命周期的权威依据。

---

## 3. JCS、JSON、BLOB 与内容存储决策

### 3.1 JCS 字节必须单独保存

以下哈希对象的权威 hash 必须对 RFC 8785 JCS + UTF-8 无 BOM 的规范化字节计算。ACLVersion 也应保存其 ACL 快照的规范化字节（候选字段 acl_snapshot_jcs_bytes），使 acl_hash 可复核。候选物理存储使用 BLOB 保存确切字节，不使用 MySQL JSON 字段的内部存储或重新序列化结果作为 hash 输入：

- SourceMappingManifest v3；
- TopicMappingManifest v1；
- BuildSourceSnapshot v3；
- ClaimInventory JCS；
- AmendmentScope Manifest；
- ExperimentConfigVersion / ApprovedScenario 中若纳入 hash 的规范化配置。

每个 JCS 根记录至少保存：schema/version、owner ID、版本号、hash、canonical bytes、created_at。BLOB 保存原始规范化字节；hash 列保存其 SHA-256。每次写入后需校验 `SHA256(canonical_bytes) == stored_hash`。

### 3.2 SourceMappingManifest v3 的八数组投影

物理模型必须支持且只允许以下八个来源输入数组进入 SourceMappingManifest v3：

1. `document_versions` → DocumentVersion；
2. `relations` → DocumentRelation 当前关系投影；
3. `access_scope_bindings` → AccessScopeBinding；
4. `document_reviews` → DocumentReview 纳入当前投影的审核事件；
5. `claim_inventory_attestations` → 当前 Inventory 的 current Attestation；
6. `amendment_scope_refs` → 当前 AmendmentScope / ScopeReviewEvent 投影；
7. `policy_bindings` → PolicyBinding；
8. `principal_mapping_snapshots` → PrincipalMappingDependency。

以下对象不得进入 SourceMappingManifest v3 或其 hash：

- BuildSourceRef（派生反向索引）；
- WikiContribution（Wiki 发布输出）；
- SourceTopicMapping（独立 TopicMappingManifest v1 的权威输入）；
- WikiBuild workflow status；
- BuildSourceSnapshot 的 snapshot_entry_hash / build_source_snapshot_hash。

建议以 `logical_document` 保存当前 `source_mapping_version/hash`，以 `source_mapping_manifest_snapshot` 保存每个版本的不可变 JCS bytes 和 hash。后者是历史/复现快照，不替代八类权威关系表。

### 3.2.1 SourceMappingManifest v3 固定字段投影

以下字段集合直接继承 V0.2.4 主契约 §3.2；V0.2.7 只调整数组归属，不允许物理实现自行扩展或省略字段。可空字段必须在 JCS 中显式输出 null；数组即使为空也必须出现。

| 数组 | 固定成员字段 |
|---|---|
| document_versions | document_version_id、logical_document_id、lifecycle_state、published_at、effective_from、valid_until_exclusive、withdrawal_event_at、raw_bytes_sha256、canonical_text_sha256、normalization_version |
| relations | relation_id、source_document_version_id、target_document_version_id、relation_type、effective_at、validation_status、scope_manifest_hash |
| access_scope_bindings | binding_id、logical_document_id、access_scope_id、policy_domain_key、binding_version、status |
| document_reviews | review_id、document_version_id、reviewed_content_hash、decision、reviewer_principal_id、reviewed_at |
| claim_inventory_attestations | attestation_id、inventory_id、inventory_version、inventory_manifest_hash、reviewer_principal_id、attested_at、result、review_note_hash |
| amendment_scope_refs | relation_id、source_claim_inventory_hash、target_claim_inventory_hash、source_inventory_attestation_id、target_inventory_attestation_id、scope_manifest_hash、scope_review_event_id、scope_validation_status |
| policy_bindings | binding_id、logical_document_id、access_scope_id、policy_domain_key、policy_version、policy_hash、acl_hash、status |
| principal_mapping_snapshots | principal_mapping_domain_key、mapping_version、mapping_hash |

字段/枚举/排序的补充约束：

- ID、Key、Hash、Status、Decision、Type、Schema Version、Normalization Version 均为非空 JSON string；SHA-256 为 64 位小写十六进制。
- source_mapping_version、binding_version、policy_version、mapping_version、inventory_version 均为大于等于 1 的 JCS 安全整数。
- 时间戳输出为固定 UTC 六位微秒格式；日期型值不得转换为 UTC 午夜。
- relations.effective_at 对 full_supersedes/partial_amends 必须非 null；related 可为 null。
- relations.scope_manifest_hash 仅在 related/full_supersedes 可为 null；partial_amends 的 validated 状态必须非 null 且与 amendment_scope_refs 对应成员一致。
- SourceMappingManifest v3 数组排序键分别为 document_version_id、relation_id、binding_id、review_id、attestation_id、relation_id、binding_id、principal_mapping_domain_key；全部按 UTF-8 无符号字节序升序。
- build_source_refs、wiki_contributions、source_topic_mappings 均不得进入此 manifest；任何旧版本将其放入来源 manifest 的定义均被 V0.2.7 覆盖。

### 3.3 TopicMappingManifest v1

- 根记录以 `topic_key` 唯一定位。
- JCS 根对象固定包含 `schema_version`、`topic_key`、`topic_mapping_version`、`source_topic_mappings`。
- 成员仅包含 `mapping_id`、`logical_document_id`、`document_version_id`、`mapping_version`。
- 当前成员表 `source_topic_mapping` 负责权威成员集合；Manifest snapshot 保存历史规范化字节。
- `status/member_state` 等物理生命周期辅助字段不得进入 JCS 成员。
- `mapping_id` 全局唯一且不可变；`mapping_version` 单调递增；同一 topic 内 document_version_id 不重复。
- 空 TopicMappingManifest 可以存在，但 API-04 不得据此创建 Build。

**TopicMappingManifest v1 固定结构：**

- 根对象仅含 `schema_version`、`topic_key`、`topic_mapping_version`、`source_topic_mappings`。
- 每个成员仅含 `mapping_id`、`logical_document_id`、`document_version_id`、`mapping_version`；mapping_id 全局唯一，按 mapping_id UTF-8 字节序排序。
- 物理字段 `member_state`、created_at、changed_at 不属于 JCS；只能用于成员保留/撤销管理，不得改变 manifest 字段集合。
- 主题映射成员变更只递增 topic_mapping_version/hash；不得顺带递增来源 LogicalDocument.source_mapping_version/hash，除非同一事务另有独立来源数组发生变化。

### 3.4 BuildSourceSnapshot v3

- `build_source_snapshot` 为不可变根记录，捕获 topic_mapping_snapshot、source_mapping_snapshots、sources 和根 hash。
- `build_source_snapshot_entry` 按 mapping_id 一一保存来源项；`source_entry_key=mapping_id`。
- 每个 entry 必须记录 mapping_id、mapping_version、logical_document_id、document_version_id、原始/规范化 hash、normalization_version、权限/有效期快照、relation_scope_refs 和 snapshot_entry_hash。
- 同一 topic 的 document_version_id 不得重复。
- `build_source_ref` 是派生反向索引；必须与 Snapshot.sources 按 mapping_id 双向核对；不能作为 Build 集合完整性的唯一权威。
- Snapshot / Ref 任意缺失、重复、额外或错绑，均 fail closed。

**BuildSourceSnapshot v3 固定结构：**

- 根对象：`schema_version`、`build_id`、`topic_key`、`topic_mapping_snapshot`、`source_mapping_snapshots`、`sources`。
- `topic_mapping_snapshot` 绑定 topic_key、topic_mapping_version、topic_mapping_hash。
- `source_mapping_snapshots` 每项仅含 logical_document_id、source_mapping_version、source_mapping_hash；按 logical_document_id UTF-8 字节序排序且不得重复。
- 每个 sources entry 至少包含 source_entry_key、mapping_id、mapping_version、document_version_id、logical_document_id、raw_bytes_sha256、canonical_text_sha256、normalization_version、captured_source_epoch、access_scope_id、policy_version、policy_hash、acl_hash、published_at、effective_from、valid_until_exclusive、withdrawal_event_at、relation_scope_refs、snapshot_entry_hash。
- source_entry_key 必须等于 mapping_id；sources 按 document_version_id UTF-8 字节序排序且不得重复；relation_scope_refs 按 (relation_id, scope_manifest_hash) 排序且 relation_id 不重复。
- source entry 的 snapshot_entry_hash 不包含自身；根 build_source_snapshot_hash 在 entry hash 计算完成后再计算。JCS 字节、时间戳、null/缺失和额外字段校验均继承冻结契约。
- 仅允许已发布、构建时点已生效、未撤回且权限可验证的来源进入可发布快照；withdrawal_event_at 在可构建来源快照中必须为 null。

### 3.5 原始字节与规范化文本

L-007 要求原始字节与规范化文本分别保存、分别计算 SHA-256，Git Object ID 独立记录。候选设计：

- DocumentVersion 元数据保存 `raw_bytes_sha256`、`canonical_text_sha256`、`normalization_version`、`git_object_id`。
- 同时保存 `raw_location`、`canonical_location` 对应的 opaque storage key（候选字段名 `raw_storage_key` / `canonical_storage_key`）。
- 原始文件和规范化文本的实际存储介质（独立本地 content-addressed 文件目录、对象存储或 MySQL LOB）尚未批准；WP-06 需根据备份、权限、原子写入和可用磁盘评估后提出方案。
- 不将本机绝对路径、外部 URL、访问令牌写入 manifest 或普通日志。
- EvidenceAnchor 的 quote_text 属于受限正文数据，必须经过正文 capability 校验；不能因其位于元数据表就默认可读。

### 3.6 Embedding 向量

ChunkRecord 物理表只保存来源身份、章节/字符坐标、chunker_version、token_count 和 chunk_content_hash。chunk_text 属于可重建派生索引内容，优先由 Lucene/Dense 索引或原始 canonical 内容提供；不将它作为新的权威逻辑字段。若 MVP 为性能增加数据库缓存，必须标记为派生缓存、受正文权限保护且可删除重建。

R08 候选为 Float32 BLOB + Java exact cosine；具体模型、向量维度、dtype、字节序、归一化和 tokenizer 尚未批准，归 WP-05。候选字段：

- `dimension`；
- `vector_format`（例如 float32-le，候选值）；
- `normalization`；
- `vector_bytes`；
- `vector_sha256`；
- `model_ref`、`chunk_id`、`content_hash`。

向量长度必须等于 `dimension × 4 bytes（仅在 float32 候选被批准后）；NaN、Infinity、全零或维度不符向量拒绝入库。不得在 WP-02 将 float32-le、模型维度或模型版本写成最终冻结选型。

---

## 4. 物理表目录（候选）

以下表名使用 snake_case。表数量是当前候选分解结果，不是冻结要求；如需合并表，必须证明不丢失不可变历史、唯一约束、反向枚举、事务锁序和审计能力，并在独立审查中说明。

### 4.1 Raw 文档、版本与证据

| # | 物理表 | 对应逻辑实体 | 主键 / 唯一键 | 关键字段与职责 |
|---:|---|---|---|---|
| 1 | `dataset_release` | DatasetRelease | PK `release_id`；UK `release_name` | release_name、created_at、source_commit、manifest_hash、status |
| 2 | `logical_document` | LogicalDocument | PK `logical_document_id`；UK `stable_doc_key` | category、owner_domain、source_mapping_version/hash、guard_identity、created_at |
| 3 | `document_version` | DocumentVersion | PK `document_version_id`；UK (`logical_document_id, version_label`) | raw/canonical hash、normalization_version、storage keys、git_object_id、生命周期、有效期、withdrawal 事件、creator、inventory_sequence/current_inventory 指针 |
| 4 | `document_relation` | DocumentRelation | PK `relation_id` | source/target document version、relation_type、effective_at、relation_evidence_id、scope 状态、current_scope_version/id |
| 5 | `document_review` | DocumentReview | PK `review_id` | document_version_id、decision、reviewer、reviewed_content_hash、comment、reviewed_at、trace_id；不可变事件 |
| 6 | `section_version` | SectionVersion | PK `section_version_id`；UK (`document_version_id, logical_section_id`) | heading_path、section_order、canonical hash、start_cp/end_cp |
| 7 | `evidence_anchor` | EvidenceAnchor | PK `evidence_id` | release、document/section version、canonical hash、start_cp/end_cp、quote_hash、quote_text、normalization_version |

### 4.2 身份、权限与策略

| # | 物理表 | 对应逻辑实体 | 主键 / 唯一键 | 关键字段与职责 |
|---:|---|---|---|---|
| 8 | `access_scope` | AccessScope | PK `access_scope_id` | policy_domain_key、role_mode、department_mode、metadata_visibility、body_visibility、policy_version |
| 9 | `access_scope_member` | AccessScope allow-set 子项 | PK (`access_scope_id, dimension, member_key`) | 将 role_allow_set / department_allow_set 规范化；空集合 DENY，显式 UNRESTRICTED 由 mode 表达 |
| 10 | `access_scope_binding` | AccessScopeBinding | PK `binding_id` | logical_document_id、access_scope_id、policy_domain_key、binding_version、status、created_at/changed_at |
| 11 | `acl_version` | ACLVersion | PK `acl_version_id`；UK (`logical_document_id, acl_version`) | logical_document_id、access_scope_id、acl_hash、acl_snapshot_jcs_bytes、policy_version/hash、created_at；不可变权限快照 |
| 12 | `policy_guard` | PolicyGuard | PK `policy_domain_key` | 当前 policy_version/hash、updated_at；稳定锁行 |
| 13 | `policy_version` | PolicyVersion | PK (`policy_domain_key, policy_version`) | policy_hash、created_at、created_by；版本历史 |
| 14 | `policy_definition` | PolicyDefinition | PK (`policy_domain_key, policy_version`) | schema_version、definition_jcs_bytes、policy_hash；不可变规范化策略定义 |
| 15 | `policy_binding` | PolicyBinding | PK `binding_id` | logical_document_id、access_scope_id、policy_domain_key、policy_version/hash、acl_hash、status |
| 16 | `principal_mapping_guard` | PrincipalMappingGuard | PK `principal_mapping_domain_key` | mapping_version/hash、updated_at；稳定锁行 |
| 17 | `principal_mapping_domain` | PrincipalMappingDomain | PK `principal_mapping_domain_key` | mapping_version/hash、updated_at；当前映射域状态 |
| 18 | `experiment_principal` | ExperimentPrincipal | PK `principal_id`；UK `principal_key` | 服务端受控身份、enabled、created_at/updated_at |
| 19 | `principal_membership` | Principal role/department membership | PK (`principal_id, domain_key, dimension, member_key`) | dimension=ROLE/DEPARTMENT；服务端维护，不接受客户端覆盖 |
| 20 | `principal_mapping_dependency` | PrincipalMappingDependency | PK (`principal_mapping_domain_key, logical_document_id`) | mapping_version/hash、created_at/changed_at；权威反向枚举关系 |

### 4.3 Manifest、Claim Inventory 与 AmendmentScope

| # | 物理表 | 对应逻辑实体 | 主键 / 唯一键 | 关键字段与职责 |
|---:|---|---|---|---|
| 21 | `source_mapping_manifest_snapshot` | SourceMappingManifest v3 历史快照（技术支撑表） | PK (`logical_document_id, source_mapping_version`) | source_mapping_hash、manifest_jcs_bytes、created_at；精确保存八数组 JCS 字节 |
| 22 | `topic_mapping_manifest` | TopicMappingManifest v1 根 | PK `topic_key` | topic_mapping_version/hash、updated_at；稳定锁根 |
| 23 | `source_topic_mapping` | SourceTopicMapping | PK `mapping_id` | topic_key、logical_document_id、document_version_id、mapping_version、物理 member_state；JCS 仅输出规范四字段 |
| 24 | `topic_mapping_manifest_snapshot` | TopicMappingManifest v1 历史快照（技术支撑表） | PK (`topic_key, topic_mapping_version`) | topic_mapping_hash、manifest_jcs_bytes、created_at |
| 25 | `claim_inventory` | ClaimInventory | PK `inventory_id`；UK (`document_version_id, inventory_version`) | inventory_manifest_hash/bytes、canonical hash、normalization_version、section_count/claim_count、creator、attestation_version/current_attestation_id |
| 26 | `claim_inventory_section` | ClaimInventory.section_inventory 子项 | PK (`inventory_id, section_version_id`) | canonical hash、start_cp/end_cp、claim_count |
| 27 | `claim_inventory_claim` | ClaimInventory.claims 子项 | PK (`inventory_id, section_version_id, claim_key`) | start_cp/end_cp、claim_text_sha256、evidence_anchor_id |
| 28 | `claim_inventory_attestation` | ClaimInventoryAttestation | PK `attestation_id`；UK (`inventory_id, attestation_version`) | inventory version/hash、reviewer、attested_at、result、review_note_hash；不可变 |
| 29 | `amendment_scope` | AmendmentScope 不可变版本根 | PK `scope_version_id`；UK (`relation_id, scope_version`) | scope_id、source/target Inventory/Attestation IDs 与 hashes、counts、scope_manifest_hash/bytes、scope_complete、scope_validation_status |
| 30 | `amendment_scope_entry` | AmendmentScope.entries | PK `scope_entry_id`；UK (`scope_version_id, scope_entry_id`) | disposition、source/target document/section/claim identity 与 hash、reason_code、validation_status |
| 31 | `amendment_scope_evidence_ref` | AmendmentScope evidence_anchor_refs | PK (`scope_entry_id, evidence_id`) | scope entry 与 EvidenceAnchor 多对多引用 |
| 32 | `scope_review_event` | ScopeReviewEvent | PK `scope_review_event_id`；UK `scope_version_id` | relation、scope version、reviewer、reviewed_at、两侧 inventory hash/attestation、scope hash、decision、review_note_hash |

### 4.4 Wiki 构建、快照、发布与索引代次

| # | 物理表 | 对应逻辑实体 | 主键 / 唯一键 | 关键字段与职责 |
|---:|---|---|---|---|
| 33 | `wiki_page` | WikiPage / topic metadata | PK `wiki_page_id`；UK `topic_key` | title、access_scope_id、lifecycle_status |
| 34 | `wiki_build` | WikiBuild | PK `build_id` | topic_key、captured_source_epoch、expected_publication_generation、expected_active_build_id、schema/prompt/model refs、as_of、source snapshot hash、policy/ACL/principal mapping snapshots、artifact_ref、output_hash、candidate index ref、workflow status |
| 35 | `build_source_snapshot` | BuildSourceSnapshot v3 根 | PK `build_id` | schema_version、topic_key、topic mapping version/hash、source_mapping_snapshots、build_source_snapshot_hash、manifest_jcs_bytes |
| 36 | `build_source_snapshot_entry` | BuildSourceSnapshot.sources | PK (`build_id, mapping_id`)；UK (`build_id, document_version_id`) | mapping identity 即 source_entry_key；source document/version、raw/canonical hash、normalization、ACL/policy/validity snapshot、relation_scope_refs、snapshot_entry_hash |
| 37 | `build_source_ref` | BuildSourceRef（派生反向索引） | PK (`build_id, mapping_id`) | mapping_version、source_entry_key、logical_document_id、document_version_id、topic_key、index_state；不作为权威完整性来源 |
| 38 | `wiki_contribution` | WikiContribution | PK `contribution_id` | build、document version、logical document、topic、evidence、claim_key、contribution_type、status、relation_scope_refs |
| 39 | `topic_generation` | TopicGeneration | PK `topic_key` | source_epoch、publication_generation、active_build_id、active_index_generation_id、availability_state、updated_at、invalid_reason |
| 40 | `search_index_generation` | SearchIndexGeneration | PK `index_generation_id`；UK (`topic_key, build_id, target_publication_generation, index_type`) | expected/target generation、source_epoch、expected_active_build_id、index_content_hash、index_type、model/analyzer ref、status |

### 4.5 分块、Embedding 与实验记录

| # | 物理表 | 对应逻辑实体 | 主键 / 唯一键 | 关键字段与职责 |
|---:|---|---|---|---|
| 41 | `chunk_record` | ChunkRecord | PK `chunk_id` | source_type、source_version_ref、document_version_id/wiki_build_id、section_version_id、start_cp/end_cp、canonical hash、chunker_version、token_count、chunk_content_hash；不将 chunk_text 作为权威业务字段 |
| 42 | `model_artifact` | ModelArtifact | PK `model_ref`；UK `digest`（按批准模型标识策略） | provider、model_name、digest、quantization、dimension、tokenizer、query/document prefix、pooling、normalization |
| 43 | `embedding_record` | EmbeddingRecord | PK `embedding_id`；UK (`chunk_id, model_ref`) | dimension、vector_format、normalization、vector_bytes、content_hash、vector_sha256 |
| 44 | `experiment_config_version` | ExperimentConfigVersion | PK `config_version_id`；UK (`config_key, version`) | config_hash、config_jcs_bytes、created_at；不可变 |
| 45 | `approved_scenario` | ApprovedScenarioVersion | PK `scenario_version_id`；UK (`scenario_id, version`) | approved_by/at、as_of、purpose、allowed evaluator IDs JCS、config_hash；版本不可变 |
| 46 | `approved_scenario_revocation_event` | ApprovedScenario revocation event（技术事件） | PK `revocation_event_id`；UK `scenario_version_id` | revoked_by/at、reason_code；撤销不可覆盖历史版本 |
| 47 | `query_input_reference` | QueryInputReference | PK `query_input_ref_id` | input_domain、dataset/question refs 或 external_opaque_ref、payload_sha256、exact-utf8-v1、access_policy_ref、created_at |
| 48 | `experiment_run` | ExperimentRun | PK `run_id` | experiment_group、dataset_release_id、code_commit、config_hash/version、model_ref、prompt_hash、as_of、principal/mapping version、started_at、status |
| 49 | `query_run` | QueryRun | PK `query_run_id` | run/input refs、query_mode、as_of/as_of_source、approved scenario、config version、principal/mapping version、generation snapshots、final revalidation、result/failure、query_hash、started/completed、latency |
| 50 | `retrieval_candidate` | RetrievalCandidate | PK `candidate_id`；UK (`query_run_id, rank`) | source_type、chunk_id、score、generation、selected |
| 51 | `evidence_use` | EvidenceUse | PK `evidence_use_id`；INDEX (`query_run_id, evidence_id`) | query_run、evidence、included_in_prompt、citation_emitted、validation_status；不预设同一证据在一次 QueryRun 中只能出现一条使用记录 |

### 4.6 幂等、发布、审计与事务外发

| # | 物理表 | 对应逻辑实体 | 主键 / 唯一键 | 关键字段与职责 |
|---:|---|---|---|---|
| 52 | `idempotency_record` | IdempotencyRecord | PK `idempotency_record_id`；UK (`principal_id, operation, idempotency_key`) | request_hash、status、current_attempt_id、attempt_count、lease_expires_at、result_ref、failure_code、created_at/updated_at |
| 53 | `idempotency_attempt` | IdempotencyAttempt | PK `attempt_id`；UK (`idempotency_record_id, attempt_id`) | attempt_status、started_at/finished_at、outcome_code、outcome_audit_event_id、replay_safe |
| 54 | `publication_event` | PublicationEvent | PK `publication_event_id`；UK (`topic_key, publication_generation`) | old/new generation、build/index ID、source_epoch、actor、request_id、event time、result hash |
| 55 | `audit_event` | AuditEvent | PK `event_id`；Attempt outcome 事件采用条件唯一键 | actor、action、target、request_id、before/after hash、result、occurred_at、trace_id；禁止正文/Gold |
| 56 | `transactional_outbox` | Transactional Outbox（技术支撑表） | PK `outbox_event_id`；UK `event_key` | event_type、aggregate_ref、payload bytes/hash、created_at、delivery_status、attempt_count、next_attempt_at、delivered_at |

**候选规模：56 张物理表。** 这是为了表达当前逻辑实体、不可变子项、反向索引和审计而得到的归一化候选数量，不是负责人批准的最终表数量。任何合并/拆分需在 P01-04 整体审查前说明语义保持方式。

**分批实施边界（仅供 WP-07 继续细化）：** 56 张表是全系统候选逻辑覆盖目录，不代表 P02a 首批必须一次性全部建表。P02a 应只创建 Raw 导入/版本、最小权限、分块/Embedding、检索、实验记录与必要幂等/审计所需的最小集合；Wiki 双输入快照、Claim Inventory/AmendmentScope、发布代次和完整失效闭包按 P02b 依赖另行实施。准确的建表批次、迁移顺序和每批退出条件由 WP-07 结合 WP-03/WP-04/WP-08 再给出，不在 WP-02 中提前冻结。

---

## 5. 关键字段与约束细化

### 4.2.1 AccessScope / Capability 物理语义

- `access_scope_member.dimension=ROLE` 的多个 allow 值按 OR；`dimension=DEPARTMENT` 的多个 allow 值按 OR；ROLE 维度结果与 DEPARTMENT 维度结果按 AND 组合，继承 L-007 D-03。
- 空 allow set 必须判 DENY；只有显式 `UNRESTRICTED` mode 才表示该维度不限制。不得把空集合解释为全员可见。
- `metadata_visibility` 与 `body_visibility` 独立存储、独立计算；metadata 可见不推导正文可见。
- Lab admin 管理身份不自动获得正文读取权。
- CapabilityDecision 是服务端只读派生结果；不创建独立可变 CapabilityGrant 权威表。
- AccessScope 的成员行是物理子项，所有变更必须在 PolicyGuard 排他保护下进行；PolicyVersion/PolicyDefinition/ACLVersion、PolicyBinding、AccessScopeBinding 与受影响来源 manifest / TopicGeneration 必须按冻结事务边界一致更新。

### 5.1 DocumentVersion 与 DocumentRelation

**审核/发布职责分离（L-008）**：DocumentReview.reviewer_principal_id 与目标 DocumentVersion.creator_principal_id 必须不同；发布者也必须不同于 creator；reviewer 可以等于 publisher。该规则由同一权威事务中的服务端 Principal 校验，不能只依赖前端或审计日志。

**DocumentVersion**

- PK：`document_version_id`。
- FK：`logical_document_id → logical_document.logical_document_id`。
- 唯一键候选：(`logical_document_id, version_label`)。
- 必需字段：`raw_bytes_sha256`、`canonical_text_sha256`、`normalization_version`、`creator_principal_id`、`lifecycle_status`。
- 生命周期时间：`published_at`、`effective_from`、`valid_until_exclusive`、`withdrawal_event_at`、`withdrawal_effective_at`；可空规则沿用冻结契约。
- 候选 Inventory 指针：`inventory_sequence` 初始 0；`current_inventory_id` 初始 null；`current_inventory_version` 初始 0。
- `raw_storage_key` / `canonical_storage_key` 仅为物理存储定位，不替代原始/规范化 SHA-256。
- `git_object_id` 单独保存，绝不与 SHA-256 混用。

**DocumentRelation**

- PK：`relation_id`；source/target FK 分别指向 DocumentVersion。
- relation_type 只允许冻结契约定义的 `full_supersedes / partial_amends / related`。
- `effective_at` 对 full_supersedes/partial_amends 必须非空，对 related 可空。
- `scope_complete` 为服务端派生字段；客户端不得写入。
- `current_scope_version` 初始 0；`current_scope_version_id` 初始 null。
- 当前 Scope 状态必须与 relations / amendment_scope_refs 两侧 manifest 投影一致；首次无 Scope 时 relations.validation_status=unresolved、scope_manifest_hash=null，amendment_scope_refs 不存在该 relation 成员。
- 禁止通过级联删除、last-write-wins 或时间戳“自动挑选”改变关系与 Scope 当前指针。

### 5.2 ClaimInventory / Attestation

- ClaimInventory 一经创建不可变；修订创建新 inventory_version。
- DocumentVersion.inventory_sequence 使用 expected_inventory_sequence CAS 分配候选版本。
- 只有 result=complete 且 expected_current_inventory_version CAS 成功时才提升 DocumentVersion.current_inventory_id/current_inventory_version。
- incomplete/rejected Attestation 保留候选历史，不得提升 current Inventory。
- current Inventory 的 current_attestation_id 由 API-19 双 CAS 维护；已成为 current 的 Inventory 不允许再被替换 Attestation。
- ClaimInventory JCS 根字段、section_inventory、claims 的字段、排序、offset、hash 语义完全继承 V0.2.4 / V0.2.7；不能以 SQL row count 代替 manifest hash 校验。
- claim_inventory_section 必须覆盖 DocumentVersion 全部 SectionVersion；无 claim 章节也必须有一行，claim_count=0。
- claim_inventory_claim 的 claim 区间必须落在对应 section 区间内；claim_key 仅在精确 DocumentVersion/SectionVersion 范围内唯一。

**ClaimInventory 固定 JCS 字段：**

- 根对象：schema_version、inventory_id、inventory_version、document_version_id、canonical_text_sha256、normalization_version、section_inventory、claims、section_count、claim_count。
- section_inventory 每项：section_version_id、canonical_text_sha256、start_cp、end_cp、claim_count；必须覆盖该 DocumentVersion 全部 SectionVersion，无 claim 章节也必须记录。
- claims 每项：section_version_id、claim_key、start_cp、end_cp、claim_text_sha256、evidence_anchor_id；claim 区间必须位于对应 section 区间内。
- inventory_manifest_hash 对根对象（不含 hash 自身）按 RFC 8785 JCS + UTF-8 无 BOM 计算。ClaimInventory / section / claim 子行创建后不可变。

**ClaimInventoryAttestation 固定字段：** attestation_id、inventory_id、inventory_version、inventory_manifest_hash、reviewer_principal_id、attested_at、result（complete/incomplete/rejected）、review_note_hash。Attestation 不回写 Inventory hash；只有 complete + current inventory CAS 成功才可提升当前指针。

### 5.3 AmendmentScope / ScopeReviewEvent

- ScopeReviewEvent.reviewer_principal_id 必须不同于目标 DocumentVersion.creator_principal_id；reviewer 可等于 publisher，遵守 L-008。

- `amendment_scope` 每个 scope_version_id 对应一个不可变根对象。
- `amendment_scope_entry` 保存逐 Claim disposition；source/target 不适用字段必须显式 null。
- `amendment_scope_evidence_ref` 保存 evidence_anchor_refs，防止引用丢失或重复。
- `scope_review_event` 对每个 scope_version_id 建立唯一约束；approved/rejected 均为终态。
- API-20 推进 DocumentRelation.current_scope_version/current_scope_version_id 与两侧 manifest 投影必须同事务。
- API-21 的终态事件、当前指针、relations 与 amendment_scope_refs 投影、SourceMappingManifest 更新和主题失效必须同事务。
- current Inventory 被替代时，相关当前 Scope 指针置 null、计数保留，relations 与 amendment_scope_refs 均置 unresolved；旧 Scope/ReviewEvent 保留不可变历史。

**AmendmentScope 固定 JCS 字段：**

- 根对象：schema_version、relation_id、source_claim_inventory_id/hash、source_inventory_attestation_id、target_claim_inventory_id/hash、target_inventory_attestation_id、source_claim_count、target_claim_count、entries。
- 每条 entry：scope_entry_id、relation_id、disposition、source_document_version_id、source_section_version_id、source_claim_key、source_claim_text_sha256、target_document_version_id、target_section_version_id、target_claim_key、target_claim_text_sha256、evidence_anchor_refs、reason_code、validation_status。
- 不适用的一侧字段必须显式 null；disposition 取 mapped、carried_forward、unchanged、removed、added，逐 Claim 覆盖约束继承 V0.2.4 §6.2。
- `scope_manifest_hash` 不包含自身；ScopeReviewEvent 作为独立不可变审核事件绑定 scope_version_id/hash，不回写 Scope hash。

### 5.4 TopicMappingManifest / SourceTopicMapping

- `topic_mapping_manifest` 以 topic_key 为稳定根记录，锁层 85。
- `source_topic_mapping` 保存当前成员；mapping_id 全局唯一、创建后不可变；mapping_version 单调递增。
- 同一 topic_key 下 document_version_id 唯一；同一 mapping_id 仅绑定一个 logical_document_id/document_version_id。
- `member_state` 是物理生命周期辅助字段，不进入 TopicMappingManifest JCS；Manifest 当前数组仅包含有效成员。
- 主题映射更新必须在同一权威事务推进 topic_mapping_version/hash、保存 manifest snapshot、失效完整受影响 Build 和 TopicGeneration。
- 空 Manifest 可以存在；API-04 遇到空成员集合返回 TOPIC_HAS_NO_SOURCES，不创建 Build/Snapshot/Ref/PublicationEvent。

### 5.5 WikiBuild / 双输入 Snapshot / Ref

- WikiBuild 只持有候选 artifact、validation/review 状态和 workflow status；候选阶段不得创建对外可服务 WikiContribution。
- BuildSourceSnapshot v3 是不可变双输入快照：同时捕获 TopicMappingManifest 与每个 LogicalDocument SourceMappingManifest 的 version/hash。
- Snapshot.sources 必须与 TopicMappingManifest 当前成员按 mapping_id 一一对应；source_entry_key=mapping_id。
- BuildSourceRef 是派生反向索引，唯一键 (build_id,mapping_id)，与 Snapshot.sources 按 mapping_id 双向完全相等。
- 来源变更必须从不可变 BuildSourceSnapshot 按 logical_document_id 完整枚举 Build；主题映射变更必须按 topic_key 完整枚举 Build；再与 Ref 双向核对。
- API-07 发布时同时校验来源 manifest、TopicMappingManifest、Snapshot 完整性、权限/生命周期和 TopicGeneration CAS。
- 发布成功同一事务创建/替换 WikiContribution、更新 TopicGeneration.active_build_id / generation 并写唯一 PublicationEvent；不改变两类输入 Manifest hash。
- `WikiBuild.active_index_generation_id` 不作为当前权威指针；当前指针只保存在 TopicGeneration。

### 5.6 TopicGeneration / SearchIndexGeneration

- TopicGeneration 是主题可服务性的权威根；`source_epoch` 与 `publication_generation` 不可互相替代。
- `active_build_id`、`active_index_generation_id` 可空；availability_state 至少表达 available / unavailable / rebuilding。
- SearchIndexGeneration 为派生索引代次；ready 不等于 active；只有与 TopicGeneration 当前指针、source_epoch、publication_generation 完全一致时可参与查询。
- CAS 失败候选置 stale/orphan，不得回退旧索引或使用较小 generation。

### 5.7 IdempotencyRecord / Attempt

- 唯一作用域为 principal + operation + idempotency_key；相同 key 不同 request_hash 返回 409。
- IdempotencyRecord 与 IdempotencyAttempt 分表；Attempt 历史不可覆盖。
- 每个完成 Attempt 恰有一个 outcome AuditEvent；通过唯一键防止重复。
- Record=processing 时必须且只能有一个 current Attempt=processing。
- Record=terminal_failure 时 current_attempt_id 必须指向 terminal_failure Attempt；不得指向 processing/abandoned。
- terminal_failure 永不自动重试；abandoned 只有在 replay_safe=true、旧业务事务已结束、request_hash 相同且预算有余额时才可与后继 Attempt 在同一恢复事务创建。
- 最大 attempt 次数、租约时长和退避仍是 P01-04 候选参数，需另行确认，不在本文件冻结。

---

## 6. 主外键、唯一约束与索引建议

### 6.1 关键外键

| 子表字段 | 引用 | 约束说明 |
|---|---|---|
| document_version.logical_document_id | logical_document.logical_document_id | 逻辑文档版本归属 |
| document_relation.source_document_version_id / target_document_version_id | document_version.document_version_id | 两端版本必须存在；禁止自指 |
| document_review.document_version_id | document_version.document_version_id | 审核事件归属不可变版本 |
| section_version.document_version_id | document_version.document_version_id | 章节归属版本 |
| evidence_anchor.document_version_id / section_version_id | document_version / section_version | 证据坐标必须绑定同一版本和 canonical hash |
| access_scope_binding.logical_document_id / access_scope_id | logical_document / access_scope | 绑定关系 |
| policy_binding.logical_document_id / access_scope_id / policy_domain_key+version | logical_document / access_scope / policy_definition | policy hash 必须与版本定义一致 |
| principal_mapping_dependency.logical_document_id / domain_key | logical_document / principal_mapping_domain | 反向依赖必须完整 |
| claim_inventory.document_version_id | document_version | Inventory 归属固定版本 |
| claim_inventory_section.inventory_id / section_version_id | claim_inventory / section_version | section 必须属于对应 DocumentVersion |
| claim_inventory_claim.inventory_id / section_version_id / evidence_anchor_id | claim_inventory / section_version / evidence_anchor | claim 定位与证据引用 |
| claim_inventory_attestation.inventory_id | claim_inventory | Attestation 绑定固定 Inventory |
| amendment_scope.relation_id / inventory refs | document_relation / claim_inventory | 两侧 Inventory 必须匹配 relation source/target |
| amendment_scope_entry.scope_version_id / evidence refs | amendment_scope / evidence_anchor | Scope entries 与证据引用 |
| scope_review_event.scope_version_id | amendment_scope.scope_version_id | 每个 scope version 唯一终态 |
| source_topic_mapping.topic_key / document_version_id / logical_document_id | topic_mapping_manifest / document_version / logical_document | 主题映射来源 |
| wiki_build.topic_key / wiki_page_id | topic_generation/wiki_page | Build 属于唯一主题 |
| build_source_snapshot.build_id | wiki_build.build_id | 每个 Build 一个不可变 Snapshot |
| build_source_snapshot_entry.build_id / mapping_id | build_source_snapshot / source_topic_mapping | entry 对应真实 mapping 成员 |
| build_source_ref.build_id / mapping_id | build_source_snapshot / source_topic_mapping | 派生索引对应 Snapshot |
| wiki_contribution.build_id / document_version_id / evidence_id | wiki_build / document_version / evidence_anchor | 发布输出来源 |
| topic_generation.active_build_id | wiki_build.build_id | 当前 Build 指针；需复合 topic_key 校验 |
| search_index_generation.build_id / topic_key | wiki_build / topic_generation | 索引候选绑定 Build 与主题 |
| embedding_record.chunk_id / model_ref | chunk_record / model_artifact | 向量来源和模型身份 |
| experiment_run.dataset_release_id / model_ref | dataset_release / model_artifact | 实验固定输入与模型 |
| query_run.run_id / query_input_ref_id | experiment_run / query_input_reference | 单题执行输入 |
| retrieval_candidate.query_run_id / chunk_id | query_run / chunk_record | 检索候选 |
| evidence_use.query_run_id / evidence_id | query_run / evidence_anchor | 最终证据使用 |
| idempotency_attempt.idempotency_record_id | idempotency_record | Attempt 归属 Record |
| publication_event.topic_key / build_id | topic_generation / wiki_build | 发布事件 |
| audit_event.actor_principal_id | experiment_principal | actor 必须是服务端 Principal（系统事件可用固定 system principal） |

循环当前指针（DocumentVersion.current_inventory_id、ClaimInventory.current_attestation_id、DocumentRelation.current_scope_version_id、TopicGeneration.active_build_id / active_index_generation_id）应在建表完成后用 ALTER TABLE 增加复合外键；插入顺序先建根记录，再在同一事务设置当前指针。MySQL 不支持 DEFERRABLE FK，不得假设存在延迟约束。

### 6.2 唯一约束

至少需要以下唯一性约束：

- LogicalDocument.stable_doc_key；
- DocumentVersion(logical_document_id, version_label)；
- SectionVersion(document_version_id, logical_section_id)；
- ClaimInventory(document_version_id, inventory_version)；
- ClaimInventoryAttestation(inventory_id, attestation_version)；
- DocumentRelation(relation_id)；
- AmendmentScope(relation_id, scope_version)；
- ScopeReviewEvent(scope_version_id)；
- TopicMappingManifest(topic_key)；
- SourceTopicMapping(mapping_id)；同一 topic 当前 document_version_id 唯一；
- BuildSourceSnapshot(build_id)；
- BuildSourceSnapshotEntry(build_id, mapping_id) 与 (build_id, document_version_id)；
- BuildSourceRef(build_id, mapping_id)；
- WikiPage(topic_key)；
- TopicGeneration(topic_key)；
- SearchIndexGeneration(topic_key, build_id, target_publication_generation, index_type)；
- EmbeddingRecord(chunk_id, model_ref)；
- ExperimentConfigVersion(config_key, version)；
- ApprovedScenario(scenario_id, version)；
- QueryRun(query_run_id)；
- RetrievalCandidate(query_run_id, rank)；
- EvidenceUse(evidence_use_id)；另建普通索引 (query_run_id, evidence_id)，不擅自限制同一证据多次使用；
- IdempotencyRecord(principal_id, operation, idempotency_key)；
- IdempotencyAttempt(idempotency_record_id, attempt_id)；
- PublicationEvent(topic_key, publication_generation)；
- Attempt outcome AuditEvent：仅对 event_kind=attempt_outcome 的行建立条件唯一键 (idempotency_record_id, attempt_id)；其他 AuditEvent 不受该唯一性限制。MySQL 可用两个生成列（非 outcome 行返回 NULL）实现条件唯一。

### 6.3 查询索引候选

| 表 | 索引候选 | 用途 |
|---|---|---|
| logical_document | `(source_mapping_version, logical_document_id)` | 来源版本定位；按主键读取为主 |
| document_version | `(logical_document_id, lifecycle_status)`、`(effective_from, valid_until_exclusive)`、`(canonical_text_sha256)` | 版本与时效筛选、hash 校验 |
| document_relation | `(source_document_version_id, relation_type)`、`(target_document_version_id, relation_type)` | 关系和 Scope 依赖枚举 |
| document_review | `(document_version_id, reviewed_at)` | 查找版本审核历史及最新审核 |
| section_version | `(document_version_id, section_order)` | 按文档顺序读取章节 |
| evidence_anchor | `(document_version_id, section_version_id, start_cp, end_cp)` | 证据坐标定位 |
| access_scope_binding | `(logical_document_id, status)`、`(policy_domain_key, logical_document_id)` | 来源 ACL 绑定与 Guard 依赖 |
| policy_binding | `(logical_document_id, policy_domain_key, status)` | 当前策略绑定 |
| principal_mapping_dependency | `(principal_mapping_domain_key, logical_document_id)` | 身份域反向枚举 |
| source_mapping_manifest_snapshot | `(logical_document_id, source_mapping_version)` UNIQUE | 历史来源 manifest 复现 |
| source_topic_mapping | `(topic_key, document_version_id)` UNIQUE（当前成员） | topic 成员集合 |
| claim_inventory | `(document_version_id, inventory_version)` UNIQUE | Inventory CAS/当前选择 |
| claim_inventory_claim | `(inventory_id, section_version_id, claim_key)` UNIQUE | claim 定位 |
| amendment_scope | `(relation_id, scope_version)` UNIQUE | Scope 历史与当前版本 |
| wiki_build | `(topic_key, workflow_status, created_at)`、`(topic_key, build_id)` | Build 列表、发布准备 |
| build_source_snapshot_entry | `(logical_document_id, build_id)`、`(topic_key, build_id)` | 来源/主题变更完整 Build 枚举 |
| build_source_ref | `(logical_document_id, topic_key, build_id)` | 派生反向查找；必须与 Snapshot 对照 |
| topic_generation | `(availability_state, topic_key)` | 当前主题服务状态 |
| search_index_generation | `(topic_key, status, target_publication_generation)` | 索引候选与代次 |
| chunk_record | `(document_version_id, section_version_id, start_cp)`、`(wiki_build_id, chunker_version)` | chunk 来源定位 |
| embedding_record | `(model_ref, chunk_id)` UNIQUE | 精确向量检索的批量加载 |
| experiment_run | `(dataset_release_id, experiment_group, started_at)` | 实验查询 |
| query_run | `(run_id, started_at)`、`(query_input_ref_id)` | 单题运行追踪 |
| retrieval_candidate | `(query_run_id, rank)` UNIQUE、`(chunk_id)` | 候选排序与追溯 |
| audit_event | `(target_type, target_id, occurred_at)`、`(actor_principal_id, occurred_at)` | 审计查询 |
| transactional_outbox | `(delivery_status, next_attempt_at)`、`(event_key)` UNIQUE | 待投递事件扫描 |

索引不得为了追求“覆盖所有查询”而无依据堆叠。最终索引应基于 API-01～API-21 查询计划、数据规模与真实 EXPLAIN 结果在 P02 实施前再次确认。

---

## 7. 全局锁序、CAS 与事务边界

### 7.1 统一全序（不得由物理设计另造顺序）

所有写事务统一遵循冻结三元键：

`(lock_layer_rank, entity_type_rank, stable_id_utf8_bytes)`

| lock_layer_rank | entity_type_rank | 物理表/实体 |
|---:|---:|---|
| 0 | 0 | idempotency_record |
| 5 | 0 | idempotency_attempt |
| 10 | 0 | policy_guard |
| 20 | 0 | principal_mapping_guard |
| 30 | 0 | logical_document |
| 40 | 0 | document_version |
| 50 | 0 | document_relation |
| 60 | 10 | access_scope_binding |
| 60 | 20 | acl_version |
| 60 | 30 | policy_version |
| 60 | 40 | policy_definition |
| 70 | 10 | document_review |
| 70 | 20 | claim_inventory |
| 70 | 30 | claim_inventory_attestation |
| 70 | 40 | amendment_scope |
| 70 | 50 | scope_review_event |
| 80 | 0 | wiki_build |
| 85 | 0 | topic_mapping_manifest |
| 90 | 10 | wiki_contribution |
| 90 | 20 | build_source_snapshot |
| 90 | 30 | build_source_snapshot_entry |
| 90 | 40 | source_topic_mapping |
| 90 | 50 | principal_mapping_dependency |
| 90 | 60 | build_source_ref |
| 100 | 0 | topic_generation |
| 110 | 0 | search_index_generation |
| 120 | 10 | publication_event |
| 120 | 20 | audit_event |

注意：

- 表名不是锁序本身；必须按逻辑实体类型和稳定 ID 排序。
- 同一 lock_layer_rank 内 entity_type_rank 不得重复；稳定 ID 按 UTF-8 无符号字节序升序。
- 先无锁发现完整实体闭包，再一次性按全序取得锁；禁止持有后序锁后补取前序锁。
- API-04 / TopicMapping 更新先锁前置闭包与 WikiBuild，再锁 TopicMappingManifest（layer 85），再锁 Snapshot / SourceTopicMapping / Ref，最后 TopicGeneration。
- API-19 先锁 DocumentVersion 和所有相关 DocumentRelation，再锁 ClaimInventory / Attestation。
- 所有写 API 先锁 IdempotencyRecord → IdempotencyAttempt，再取得 Guard 与业务实体锁。
- Outbox 是事务内追加的技术投递记录，不得被用于绕过上述业务锁序；若未来需要锁定 Outbox 行，必须单独说明锁序和幂等语义。

### 7.2 事务边界

| 用例 / API | 必须在同一权威事务内提交的内容 | 禁止行为 |
|---|---|---|
| API-01 / 02 Raw 导入与新版本 | DocumentVersion、LogicalDocument 相关来源投影、source_mapping_version/hash、完整受影响主题失效、AuditEvent、幂等成功状态 | 先发布后审核；只更新 hash 不失效主题 |
| API-03 撤回 | withdrawal 事件时间、DocumentVersion 状态、来源 manifest 版本/hash、完整 Build/topic 失效、TopicGeneration unavailable、审计与幂等结果 | 先异步清索引再允许旧页查询 |
| API-15 / 16 审核/发布 | DocumentReview 或发布状态、reviewer/publisher 职责校验、source manifest 更新、受影响主题失效、AuditEvent | reviewer=creator 或 publisher=creator；审核事件可被覆盖 |
| API-18 / 19 Inventory | Inventory sequence CAS、不可变 Inventory/Attestation、current Inventory 指针提升、旧 Scope 失效、relations/amendment_scope_refs 双投影、来源 hash 与主题失效 | 按时间戳挑选 latest complete；Attestation 被引用后替换 |
| API-20 / 21 Scope | Scope 版本 CAS、不可变 Scope/ReviewEvent、current pointer、双投影、source manifest 与 TopicGeneration 失效 | last-write-wins；审核已被替代的旧 Scope |
| API-04 Build Snapshot | WikiBuild、完整双输入 Snapshot、Snapshot entries、BuildSourceRef 双向校验 | 空来源 Build；只保存子集；快照创建改变输入 manifest |
| API-07 发布 | WikiContribution、TopicGeneration CAS、active_build_id、publication_generation、PublicationEvent、WikiBuild active 状态、幂等和审计 | 发布时重算 hash 掩盖过期快照；发布时修改 SourceTopicMapping |
| SourceTopicMapping 变更 | TopicMappingManifest version/hash、成员变化、完整受影响 Build stale、TopicGeneration unavailable、Manifest snapshot、AuditEvent | 只按 BuildSourceRef 部分失效 |
| Policy / Principal mapping 变更 | Guard 排他保护、版本/hash、完整受影响 LogicalDocument 与 TopicGeneration 失效 | 权限撤销提交后仍使用旧缓存授权 |
| API-08 / 09 / 10 查询 | 服务端 Principal/capability、时点、生命周期、generation 与响应前最终复核 | 只依赖 Lucene/向量索引判权；客户端指定任意 asOf |
| 幂等恢复 | Record/Attempt 状态、current_attempt_id、attempt_count、唯一 outcome AuditEvent 同一控制事务 | terminal_failure 自动重试；无后继 Attempt 的 abandoned |
| 外部副作用 | 同业务事务写 transactional_outbox；提交后异步投递 | 在数据库事务提交前发送不可回滚外部副作用 |

### 7.3 CAS 字段与唯一索引

| 实体 | CAS 字段 | 物理保障 |
|---|---|---|
| LogicalDocument | source_mapping_version | 更新条件包含旧版本；同一事务版本恰增一次 |
| TopicMappingManifest | topic_mapping_version | topic_key 根行锁 + 旧版本比较 |
| DocumentVersion Inventory | inventory_sequence / current_inventory_version | 旧序号比较；候选版本不能迟到覆盖 |
| ClaimInventory | attestation_version | inventory_id + 旧 attestation_version |
| DocumentRelation Scope | current_scope_version / current_scope_version_id | relation 根锁 + expected_scope_version |
| TopicGeneration | publication_generation / active_build_id / source_epoch | topic_key 根行锁 + expected generation/build |
| IdempotencyRecord | status / current_attempt_id / attempt_count | Record → Attempt 顺序锁定和条件更新 |
| SearchIndexGeneration | expected/target publication generation | 派生索引候选，不可独立激活 |

CAS 冲突必须返回冻结 API 契约定义的 409 错误；不能在服务端悄悄覆盖新值或自动选择“最新”实体。

---

## 8. 候选 DDL 片段（仅供审查，禁止执行）

以下是展示关键类型、约束和指针关系的候选 SQL 片段，不是完整初始化脚本；表名/列名仍待独立审查和负责人批准。执行前必须在 P02 单独批准数据库名称、账号、备份、迁移和 DDL 计划。

~~~sql
-- CANDIDATE ONLY — DO NOT EXECUTE.
-- MySQL 8.x / InnoDB dialect proposal.

CREATE TABLE logical_document (
  logical_document_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  stable_doc_key VARCHAR(191) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  category VARCHAR(64) NOT NULL,
  owner_domain VARCHAR(128) NOT NULL,
  source_mapping_version BIGINT UNSIGNED NOT NULL DEFAULT 1,
  source_mapping_hash CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  guard_identity VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  created_at DATETIME(6) NOT NULL,
  PRIMARY KEY (logical_document_id),
  UNIQUE KEY uk_logical_document_stable_key (stable_doc_key),
  CONSTRAINT ck_ld_source_mapping_version CHECK (source_mapping_version >= 1 AND source_mapping_version <= 9007199254740991)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE document_version (
  document_version_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  logical_document_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  version_label VARCHAR(64) NOT NULL,
  title VARCHAR(512) NOT NULL,
  lifecycle_status VARCHAR(32) NOT NULL,
  creator_principal_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  published_at DATETIME(6) NULL,
  effective_from DATETIME(6) NULL,
  valid_until_exclusive DATETIME(6) NULL,
  withdrawal_event_at DATETIME(6) NULL,
  withdrawal_effective_at DATETIME(6) NULL,
  access_scope_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  raw_bytes_sha256 CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  canonical_text_sha256 CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  normalization_version VARCHAR(64) NOT NULL,
  git_object_id VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NULL,
  raw_storage_key VARCHAR(512) NOT NULL,
  canonical_storage_key VARCHAR(512) NOT NULL,
  inventory_sequence BIGINT UNSIGNED NOT NULL DEFAULT 0,
  current_inventory_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL,
  current_inventory_version BIGINT UNSIGNED NOT NULL DEFAULT 0,
  created_at DATETIME(6) NOT NULL,
  PRIMARY KEY (document_version_id),
  UNIQUE KEY uk_doc_version_label (logical_document_id, version_label),
  KEY idx_doc_version_lifecycle (logical_document_id, lifecycle_status),
  KEY idx_doc_version_effective (effective_from, valid_until_exclusive),
  KEY idx_doc_version_canonical_hash (canonical_text_sha256),
  CONSTRAINT fk_dv_logical_document FOREIGN KEY (logical_document_id)
    REFERENCES logical_document(logical_document_id) ON DELETE RESTRICT,
  CONSTRAINT ck_dv_inventory_sequence CHECK (inventory_sequence <= 9007199254740991),
  CONSTRAINT ck_dv_current_inventory_version CHECK (current_inventory_version <= 9007199254740991)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE document_relation (
  relation_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  source_document_version_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  target_document_version_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  relation_type VARCHAR(32) NOT NULL,
  effective_at DATETIME(6) NULL,
  relation_evidence_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL,
  scope_complete TINYINT(1) NOT NULL DEFAULT 0,
  scope_manifest_hash CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NULL,
  scope_validation_status VARCHAR(32) NOT NULL DEFAULT 'unresolved',
  scope_reviewed_by VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL,
  scope_reviewed_at DATETIME(6) NULL,
  current_scope_version BIGINT UNSIGNED NOT NULL DEFAULT 0,
  current_scope_version_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL,
  PRIMARY KEY (relation_id),
  KEY idx_relation_source (source_document_version_id, relation_type),
  KEY idx_relation_target (target_document_version_id, relation_type),
  CONSTRAINT fk_relation_source FOREIGN KEY (source_document_version_id)
    REFERENCES document_version(document_version_id) ON DELETE RESTRICT,
  CONSTRAINT fk_relation_target FOREIGN KEY (target_document_version_id)
    REFERENCES document_version(document_version_id) ON DELETE RESTRICT,
  CONSTRAINT ck_relation_not_self CHECK (source_document_version_id <> target_document_version_id),
  CONSTRAINT ck_relation_type CHECK (relation_type IN ('full_supersedes','partial_amends','related')),
  CONSTRAINT ck_relation_scope_complete CHECK (scope_complete IN (0,1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE claim_inventory (
  inventory_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  document_version_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  inventory_version BIGINT UNSIGNED NOT NULL,
  canonical_text_sha256 CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  normalization_version VARCHAR(64) NOT NULL,
  section_count BIGINT UNSIGNED NOT NULL,
  claim_count BIGINT UNSIGNED NOT NULL,
  inventory_manifest_hash CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  inventory_manifest_jcs_bytes MEDIUMBLOB NOT NULL,
  inventory_creator_principal_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  attestation_version BIGINT UNSIGNED NOT NULL DEFAULT 0,
  current_attestation_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL,
  created_at DATETIME(6) NOT NULL,
  PRIMARY KEY (inventory_id),
  UNIQUE KEY uk_inventory_version (document_version_id, inventory_version),
  UNIQUE KEY uk_inventory_owner (inventory_id, document_version_id),
  CONSTRAINT fk_inventory_document_version FOREIGN KEY (document_version_id)
    REFERENCES document_version(document_version_id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE claim_inventory_attestation (
  attestation_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  inventory_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  inventory_version BIGINT UNSIGNED NOT NULL,
  inventory_manifest_hash CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  attestation_version BIGINT UNSIGNED NOT NULL,
  reviewer_principal_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  attested_at DATETIME(6) NOT NULL,
  result VARCHAR(16) NOT NULL,
  review_note_hash CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  PRIMARY KEY (attestation_id),
  UNIQUE KEY uk_attestation_version (inventory_id, attestation_version),
  UNIQUE KEY uk_attestation_owner (attestation_id, inventory_id),
  CONSTRAINT fk_attestation_inventory FOREIGN KEY (inventory_id)
    REFERENCES claim_inventory(inventory_id) ON DELETE RESTRICT,
  CONSTRAINT ck_attestation_result CHECK (result IN ('complete','incomplete','rejected'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE topic_mapping_manifest (
  topic_key VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  topic_mapping_version BIGINT UNSIGNED NOT NULL DEFAULT 0,
  topic_mapping_hash CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  PRIMARY KEY (topic_key),
  CONSTRAINT ck_topic_mapping_version CHECK (topic_mapping_version <= 9007199254740991)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE source_topic_mapping (
  mapping_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  topic_key VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  logical_document_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  document_version_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  mapping_version BIGINT UNSIGNED NOT NULL,
  member_state VARCHAR(16) NOT NULL DEFAULT 'active',
  created_at DATETIME(6) NOT NULL,
  changed_at DATETIME(6) NOT NULL,
  active_document_version_id VARCHAR(128) GENERATED ALWAYS AS
    (CASE WHEN member_state = 'active' THEN document_version_id ELSE NULL END) STORED,
  PRIMARY KEY (mapping_id),
  UNIQUE KEY uk_topic_active_document (topic_key, active_document_version_id),
  KEY idx_mapping_logical_document (logical_document_id, topic_key),
  CONSTRAINT fk_mapping_topic FOREIGN KEY (topic_key)
    REFERENCES topic_mapping_manifest(topic_key) ON DELETE RESTRICT,
  CONSTRAINT fk_mapping_logical_document FOREIGN KEY (logical_document_id)
    REFERENCES logical_document(logical_document_id) ON DELETE RESTRICT,
  CONSTRAINT fk_mapping_document_version FOREIGN KEY (document_version_id)
    REFERENCES document_version(document_version_id) ON DELETE RESTRICT,
  CONSTRAINT ck_mapping_state CHECK (member_state IN ('active','removed')),
  CONSTRAINT ck_mapping_version CHECK (mapping_version >= 1 AND mapping_version <= 9007199254740991)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE wiki_build (
  build_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  wiki_page_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  topic_key VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  captured_source_epoch BIGINT UNSIGNED NOT NULL,
  expected_publication_generation BIGINT UNSIGNED NOT NULL,
  expected_active_build_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL,
  schema_version VARCHAR(64) NOT NULL,
  prompt_version VARCHAR(64) NULL,
  model_ref VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL,
  as_of DATETIME(6) NOT NULL,
  build_source_snapshot_hash CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  policy_version BIGINT UNSIGNED NOT NULL,
  policy_hash CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  source_acl_snapshot_hashes_jcs MEDIUMBLOB NOT NULL,
  final_access_scope_snapshot_jcs MEDIUMBLOB NOT NULL,
  principal_mapping_version BIGINT UNSIGNED NOT NULL,
  artifact_ref VARCHAR(512) NULL,
  output_hash CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NULL,
  candidate_index_generation_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL,
  candidate_index_hash CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NULL,
  workflow_status VARCHAR(32) NOT NULL,
  created_by VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  created_at DATETIME(6) NOT NULL,
  PRIMARY KEY (build_id),
  UNIQUE KEY uk_build_topic (build_id, topic_key),
  KEY idx_build_topic_status (topic_key, workflow_status, created_at),
  CONSTRAINT ck_build_source_epoch CHECK (captured_source_epoch <= 9007199254740991),
  CONSTRAINT ck_build_status CHECK (workflow_status IN ('building','validated','pending_review','ready','active','failed','rejected','stale'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE build_source_snapshot (
  build_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  schema_version VARCHAR(64) NOT NULL,
  topic_key VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  topic_mapping_version BIGINT UNSIGNED NOT NULL,
  topic_mapping_hash CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  build_source_snapshot_hash CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  manifest_jcs_bytes MEDIUMBLOB NOT NULL,
  created_at DATETIME(6) NOT NULL,
  PRIMARY KEY (build_id),
  CONSTRAINT fk_snapshot_build FOREIGN KEY (build_id)
    REFERENCES wiki_build(build_id) ON DELETE RESTRICT,
  CONSTRAINT fk_snapshot_topic FOREIGN KEY (topic_key)
    REFERENCES topic_mapping_manifest(topic_key) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE build_source_snapshot_entry (
  build_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  mapping_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  mapping_version BIGINT UNSIGNED NOT NULL,
  source_entry_key VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  logical_document_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  document_version_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  raw_bytes_sha256 CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  canonical_text_sha256 CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  normalization_version VARCHAR(64) NOT NULL,
  captured_source_epoch BIGINT UNSIGNED NOT NULL,
  access_scope_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  policy_version BIGINT UNSIGNED NOT NULL,
  policy_hash CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  acl_hash CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  published_at DATETIME(6) NOT NULL,
  effective_from DATETIME(6) NOT NULL,
  valid_until_exclusive DATETIME(6) NULL,
  withdrawal_event_at DATETIME(6) NULL,
  relation_scope_refs_jcs MEDIUMBLOB NOT NULL,
  snapshot_entry_hash CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  PRIMARY KEY (build_id, mapping_id),
  UNIQUE KEY uk_snapshot_doc_version (build_id, document_version_id),
  KEY idx_snapshot_logical_document (logical_document_id, build_id),
  CONSTRAINT fk_snapshot_entry_root FOREIGN KEY (build_id)
    REFERENCES build_source_snapshot(build_id) ON DELETE RESTRICT,
  CONSTRAINT ck_snapshot_source_entry_key CHECK (source_entry_key = mapping_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE build_source_ref (
  build_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  mapping_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  mapping_version BIGINT UNSIGNED NOT NULL,
  source_entry_key VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  logical_document_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  document_version_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  topic_key VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  index_state VARCHAR(16) NOT NULL,
  PRIMARY KEY (build_id, mapping_id),
  KEY idx_ref_logical_document (logical_document_id, topic_key, build_id),
  KEY idx_ref_topic (topic_key, build_id),
  CONSTRAINT fk_ref_snapshot_entry FOREIGN KEY (build_id, mapping_id)
    REFERENCES build_source_snapshot_entry(build_id, mapping_id) ON DELETE RESTRICT,
  CONSTRAINT ck_ref_entry_key CHECK (source_entry_key = mapping_id),
  CONSTRAINT ck_ref_index_state CHECK (index_state IN ('derived','retired'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE topic_generation (
  topic_key VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  source_epoch BIGINT UNSIGNED NOT NULL,
  publication_generation BIGINT UNSIGNED NOT NULL,
  active_build_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL,
  active_index_generation_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL,
  availability_state VARCHAR(16) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  invalid_reason VARCHAR(128) NULL,
  PRIMARY KEY (topic_key),
  CONSTRAINT ck_topic_availability CHECK (availability_state IN ('available','unavailable','rebuilding')),
  CONSTRAINT ck_topic_generations CHECK (source_epoch <= 9007199254740991 AND publication_generation <= 9007199254740991)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE idempotency_record (
  idempotency_record_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  principal_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  operation VARCHAR(128) NOT NULL,
  idempotency_key VARCHAR(191) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  request_hash CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  status VARCHAR(24) NOT NULL,
  current_attempt_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL,
  attempt_count BIGINT UNSIGNED NOT NULL DEFAULT 0,
  lease_expires_at DATETIME(6) NULL,
  result_ref VARCHAR(512) NULL,
  failure_code VARCHAR(128) NULL,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  PRIMARY KEY (idempotency_record_id),
  UNIQUE KEY uk_idempotency_scope (principal_id, operation, idempotency_key),
  KEY idx_idempotency_lease (status, lease_expires_at),
  CONSTRAINT ck_idempotency_status CHECK (status IN ('processing','succeeded','retryable_failure','terminal_failure'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE idempotency_attempt (
  attempt_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  idempotency_record_id VARCHAR(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  attempt_status VARCHAR(24) NOT NULL,
  started_at DATETIME(6) NOT NULL,
  finished_at DATETIME(6) NULL,
  outcome_code VARCHAR(128) NULL,
  outcome_audit_event_id VARCHAR(128) NULL,
  replay_safe TINYINT(1) NOT NULL,
  PRIMARY KEY (attempt_id),
  UNIQUE KEY uk_attempt_record (idempotency_record_id, attempt_id),
  CONSTRAINT fk_attempt_record FOREIGN KEY (idempotency_record_id)
    REFERENCES idempotency_record(idempotency_record_id) ON DELETE RESTRICT,
  CONSTRAINT ck_attempt_status CHECK (attempt_status IN ('processing','succeeded','retryable_failure','terminal_failure','abandoned')),
  CONSTRAINT ck_attempt_replay_safe CHECK (replay_safe IN (0,1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;
~~~

**重要说明：** 上述 DDL 片段并非完整可执行 schema。循环当前指针外键、复合外键、部分唯一索引、CHECK 兼容性、表创建顺序、索引长度和事务锁实现，均需在 WP-02 定向审查后形成完整候选 SQL；不得直接运行本节代码。

---

## 9. 尚未冻结的物理设计参数与开放问题

| 编号 | 问题 | 当前候选 | 状态 / 后续责任 |
|---|---|---|---|
| WP02-O01 | DocumentVersion.lifecycle_status 与 SourceMappingManifest lifecycle_state 的枚举是否一致 | V0.2.1 写入 draft/pending_review/approved/rejected/published/withdrawn；V0.2.4 manifest 投影列出 draft/pending_review/published/withdrawn | **待澄清**；不得自行映射 approved/rejected |
| WP02-O02 | AccessScope / ACLVersion / PolicyDefinition 的最终字段与 canonical policy 结构 | AccessScope role/department allow sets + metadata/body visibility；PolicyDefinition 保存 JCS bytes | 依冻结契约补充核对；角色映射留 WP-04 |
| WP02-O03 | 原始字节与 canonical text 的存储介质 | opaque storage key + 独立内容存储适配器 | 待 WP-06 资源、备份、权限评估；未授权安装/创建存储 |
| WP02-O04 | MySQL 精确版本、collation、隔离级别、锁超时、驱动 | MySQL 8.x / InnoDB 候选 | WP-06 重新只读核验；未最终选型 |
| WP02-O05 | Float32 vector_format、endianness、dimension、归一化 | Float32 BLOB 候选 | WP-05 评估；不得先定模型或维度 |
| WP02-O06 | Idempotency 最大 attempt 次数、lease duration、退避 | 配置化候选参数 | 逻辑状态机冻结；具体参数待 WP-03 / WP-08 补齐测试与错误语义后提交负责人决定 |
| WP02-O07 | 56 张物理表是否需要合并/拆分 | 当前按不可变实体和子集合归一化 | 候选数量，不冻结；需 03 审查实现复杂度 |
| WP02-O08 | 外键循环指针与 MySQL DDL 创建顺序 | 建表后 ALTER TABLE 加复合 FK | 待独立 SQL 静态审查；MySQL 不支持 DEFERRABLE |
| WP02-O09 | source_topic_mapping 的历史版本留存方式 | 当前成员表 + TopicMappingManifest 历史 JCS snapshot | 待确认删除/重绑审计是否足够；不得复用 mapping_id |
| WP02-O10 | content blob、manifest BLOB 和 vector BLOB 的备份/容量策略 | 独立备份和 hash 校验候选 | WP-06 / WP-05 评估 |

### 9.1 WP02-O01 特别说明

当前累积逻辑资料存在一个需明确的字段语义差异：

- V0.2.1 逻辑模型对 DocumentVersion.lifecycle_status 列出 `draft / pending_review / approved / rejected / published / withdrawn`。
- V0.2.4 技术契约的 SourceMappingManifest `lifecycle_state` 枚举列出 `draft / pending_review / published / withdrawn`。
- V0.2.7 逻辑模型明确保留 DocumentVersion 生命周期投影，但未在本补丁中重新列出上述枚举映射规则。

因此本物理设计暂将 DocumentVersion.lifecycle_status 设为 `VARCHAR(32)`，不添加会排除合法值的 CHECK，也不擅自把 approved/rejected 转换为 pending_review。须在 WP-03 API 实施矩阵或单独澄清记录中明确后，再补齐枚举约束和 manifest 投影规则；不得静默解决。

### 9.2 需要后续确认但不阻塞本工作包形成候选稿的事项

- 角色到 capability 的具体映射不在 WP-02 决定，归 WP-04 候选矩阵并由负责人批准。
- JCS 库、版本与跨语言 Golden Vector 归 WP-05。
- 模型、向量维度、tokenizer、模型文件 digest 归 WP-05。
- Gold 外部存储、评测人员和密钥责任归 WP-09；本文件不读取 Gold。
- 实际 DDL、数据库/schema/账号、迁移、备份和连接均需负责人另行授权。

---

## 10. WP-02 自检与交付状态

- [x] 已读取 P01-02 V0.2～V0.2.7 累积逻辑模型相关补丁和 V0.2.7 主技术/API 契约。
- [x] 已将主要逻辑实体映射到候选物理表。
- [x] 已明确 SourceMappingManifest v3 八数组与 TopicMappingManifest v1 的分离。
- [x] 已区分 BuildSourceSnapshot 权威快照与 BuildSourceRef 派生反向索引。
- [x] 已覆盖 Inventory / Attestation、AmendmentScope / ReviewEvent、IdempotencyRecord / Attempt 的版本和状态约束。
- [x] 已提出 MySQL 类型、PK/FK/UK/索引、JCS/BLOB、向量 BLOB 和事务边界候选。
- [x] 已保留 DocumentVersion 生命周期枚举差异为开放问题，没有静默改写。
- [x] 未修改冻结文件、P01-03 数据集、Gold、Manifest 或正式 OA。
- [x] 未连接数据库、未执行 DDL/DML、未安装软件、未下载模型、未执行代码或真实测试。

**WP-02 当前结论：** 已形成 V0.1 候选物理数据模型与 DDL 设计稿，可进入独立定向审查和后续 WP-03 交叉核对；尚未完成 WP-02 最终验收、P01-04 整体审查或负责人冻结批准。本文不是数据库初始化脚本，不构成任何数据库操作授权。
