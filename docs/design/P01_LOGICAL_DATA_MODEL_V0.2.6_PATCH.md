# P01-02｜逻辑数据模型 V0.2.6 修订补丁

- 修订基线：P01-02 V0.2.5 Candidate，固定 HEAD：3dc4037cf495dbc4b2158f8dcfeb621d0a8b8e40。
- 状态：候选逻辑模型；与 V0.2～V0.2.5 累积阅读；非 DDL、未实施。
- 适用范围：独立 OA Knowledge Lab；不映射正式 OA 九张核心表。
- 优先级：本补丁覆盖 V0.2.5 中对应实体字段和 SourceMappingManifest 11 数组定义；其他未冲突内容继续有效。

## 1. SourceMappingManifest v3｜仅表达来源输入身份（R07-P1-01）

### 1.1 固定根对象

SourceMappingManifest JCS v3 仅包含八个来源输入数组：

1. document_versions
2. relations
3. access_scope_bindings
4. document_reviews
5. claim_inventory_attestations
6. amendment_scope_refs
7. policy_bindings
8. principal_mapping_snapshots

根对象字段：schema_version、logical_document_id、source_mapping_version、上述八个数组。数组必须始终出现；空数组使用 []。

以下旧数组不再属于 SourceMappingManifest，也不得进入 source_mapping_hash：
- build_source_refs；
- wiki_contributions；
- source_topic_mappings。

它们分别为 Build 反向依赖索引和 Wiki 发布输出。不得再将其工作流 status 写入 source_mapping_hash。

### 1.2 BuildSourceSnapshot 与 BuildSourceRef

**BuildSourceSnapshot** 保持不可变，捕获：
- build_id、topic_key；
- source_mapping_snapshots：每个 LogicalDocument 的 logical_document_id、source_mapping_version、source_mapping_hash；
- sources：每个来源项固定内容字段、relation_scope_refs 和 snapshot_entry_hash；
- 根 build_source_snapshot_hash。

BuildSourceSnapshot 的来源字段和 JCS 计算规则继承 V0.2.4 §3.3；source_mapping_snapshots 必须对应 SourceMappingManifest v3。创建快照不修改来源 manifest。

**BuildSourceRef** 是 BuildSourceSnapshot 的派生反向索引，字段至少包含：
- build_id；
- source_entry_key；
- logical_document_id；
- document_version_id；
- topic_key；
- index_state（derived / retired）。

唯一键为 (build_id, source_entry_key)。BuildSourceRef 必须与 BuildSourceSnapshot.sources 一一对应，在创建/退休快照的同一权威事务维护；不得作为独立事实来源。source 变更时通过该反向索引枚举完整受影响 Build 和 topic。索引与快照不一致时 fail closed。

BuildSourceRef.index_state、WikiBuild.build_status 均不进入 SourceMappingManifest v3，也不改变 source_mapping_version/hash。

### 1.3 Wiki 发布输出

WikiContribution 与 SourceTopicMapping 是 API-07 的发布输出，按 build_id/topic_key 与 TopicGeneration 关联。二者不属于来源输入 manifest。TopicGeneration.active_build_id 是查询服务的权威指针；输出记录不能单独决定主题是否可服务。

API-07 发布、撤回或来源失效时，输出记录与 TopicGeneration/active_build_id/PublicationEvent 在同一权威事务维护。它们的状态变化不递增 source_mapping_version/hash。

## 2. IdempotencyAttempt｜重试状态与审计

IdempotencyAttempt 固定字段至少包括：
- idempotency_record_id；
- attempt_id；
- attempt_status：processing / succeeded / retryable_failure / terminal_failure / abandoned；
- started_at、finished_at；
- outcome_code；
- outcome_audit_event_id；
- replay_safe（由服务端按 operation policy 派生，不接受客户端提交）。

唯一键：(idempotency_record_id, attempt_id)。

状态约束：
- processing 只能转换为 succeeded、retryable_failure、terminal_failure 或 abandoned；
- 上述终态不可再转换；
- 每个完成 Attempt 恰有一个 outcome AuditEvent；
- terminal_failure 永不自动重试；
- retryable_failure 仅在操作策略允许且预算未耗尽时可领取新 Attempt；
- abandoned 仅在租约恢复已取得 IdempotencyRecord 锁并证明旧业务事务结束后产生；P01-02 写 API 的副作用必须事务化或通过 transactional outbox 延迟执行，确保未提交事务不产生外部副作用。满足 replay_safe 且预算允许时可创建新 Attempt，否则记录 terminal_failure 并停止自动恢复。

IdempotencyRecord.current_attempt_id 必须指向唯一当前 Attempt。Record 与 Attempt 的状态、attempt_count、current_attempt_id、outcome AuditEvent 在同一权威事务维护。

## 3. 全局锁排序实体类型排名（R07-P2-01）

所有写事务统一使用 (lock_layer_rank, entity_type_rank, stable_id_utf8_bytes)。同一 lock_layer_rank 内 entity_type_rank 不得重复。

| lock_layer_rank | entity_type_rank | 实体 |
|---:|---:|---|
| 0 | 0 | IdempotencyRecord |
| 5 | 0 | IdempotencyAttempt |
| 10 | 0 | PolicyGuard |
| 20 | 0 | PrincipalMappingGuard |
| 30 | 0 | LogicalDocument |
| 40 | 0 | DocumentVersion |
| 50 | 0 | DocumentRelation |
| 60 | 10 | AccessScopeBinding |
| 60 | 20 | ACLVersion |
| 60 | 30 | PolicyVersion |
| 60 | 40 | PolicyDefinition |
| 70 | 10 | DocumentReview |
| 70 | 20 | ClaimInventory |
| 70 | 30 | ClaimInventoryAttestation |
| 70 | 40 | AmendmentScope |
| 70 | 50 | ScopeReviewEvent |
| 80 | 0 | WikiBuild |
| 90 | 10 | WikiContribution |
| 90 | 20 | BuildSourceSnapshot |
| 90 | 30 | BuildSourceSnapshotEntry |
| 90 | 40 | SourceTopicMapping |
| 90 | 50 | PrincipalMappingDependency |
| 90 | 60 | BuildSourceRef |
| 100 | 0 | TopicGeneration |
| 110 | 0 | SearchIndexGeneration |
| 120 | 10 | PublicationEvent |
| 120 | 20 | AuditEvent |

新增实体必须分配所在层未使用的 rank，并同步更新主契约、API 锁序和验收测试。稳定 ID 在实体类型内唯一；复合 ID 使用无歧义长度前缀编码。

## 4. ClaimInventoryAttestation 权威选择（R07-P2-03）

ClaimInventory 增加：
- attestation_version：安全整数，初始 0；
- current_attestation_id：初始 null。

ClaimInventoryAttestation 保持不可变。每个 inventory 版本可保留多条历史 Attestation，但 current_attestation_id 唯一指向当前权威 Attestation。

API-19 使用 expected_attestation_version 做 CAS。新 Attestation 创建和当前指针更新必须同一事务提交。API-20 必须显式引用 source/target 两侧 Attestation ID，并校验它们分别等于对应 Inventory 的 current_attestation_id，且 result=complete。

当前 Attestation 被任何 AmendmentScope 版本引用后即 pinned，不得再被替换；需要改变审核依据时创建新的 ClaimInventory 版本。未被引用的 incomplete/rejected Attestation 可通过下一次 API-19 CAS 被替代，但旧事件仍保留。

## 5. AmendmentScope 版本与审核状态（R07-P2-04）

DocumentRelation 增加：
- current_scope_version：安全整数，初始 0；
- current_scope_version_id：初始 null。

AmendmentScope 每个版本不可变，至少包含 scope_id、scope_version、scope_version_id、source/target inventory IDs 和 hashes、source/target attestation IDs、scope_manifest_hash、scope_complete、scope_validation_status。

API-20 通过 expected_scope_version CAS 创建新版本并推进 DocumentRelation 当前指针。旧版本保留为历史，不原地修改；新版本替代当前版本后，旧版本不得再被 API-21 审核。新版本审核通过前关系 scope 为 unresolved，相关主题 fail closed。

ScopeReviewEvent 增加 scope_version_id，且对每个 scope_version_id 最多存在一条终态审核事件。API-21 通过 current_scope_version_id + expected_scope_version + 无既有 review event 三重条件 CAS；approved/rejected 均为终态。重复或竞争审核不得覆盖既有结果。

## 6. 不变约束

- 本补丁仅为逻辑模型，不定义物理表数量、SQL 类型、索引实现或 DDL。
- 不改变 L-007、L-008、正式 OA D-009、D-016、D-017、D-018、V2.0 设计基线、任务书或九张核心表。
- 本补丁不代表 API 已实现、测试已执行或技术契约冻结。


### 1.1.1 WikiBuild 候选产物

WikiBuild 持有候选生成内容的 artifact_ref、validation/review 结果和 workflow status。候选产物在 API-07 成功前不作为 WikiContribution 或 SourceTopicMapping 对外服务。API-07 成功后才把候选产物转换为当前 generation 的发布输出记录；TopicGeneration.active_build_id 是唯一服务指针。


## 7. TopicMappingManifest 与双输入快照（R07-P1-01 补充）

新增 TopicMappingManifest JCS v1，按 topic_key 唯一定位，字段为 schema_version、topic_key、topic_mapping_version、source_topic_mappings。source_topic_mappings 当前有效成员每项固定包含 mapping_id、logical_document_id、document_version_id、mapping_version；不含 workflow status。成员/绑定变化时 topic_mapping_version 恰递增一次并重算 topic_mapping_hash。

SourceTopicMapping 是 TopicMappingManifest 的权威映射成员，不是 Wiki 发布输出。其新增、删除或绑定变化必须通过 topic_key 反向索引失效该主题候选 Build 与 TopicGeneration。

BuildSourceSnapshot 升级为 build-source-snapshot-jcs-v3，增加 topic_mapping_snapshot（topic_key、topic_mapping_version、topic_mapping_hash），并保留 source_mapping_snapshots 和不可变 sources。sources 必须与当前 TopicMappingManifest 的有效成员集合完全对应。

BuildSourceRef 是按 logical_document_id 和 topic_key 可反向枚举的派生索引，必须与 snapshot.sources 一一对应；其索引状态不进入任一输入 manifest hash。

WikiContribution 仍是 API-07 发布输出。Build 创建/验证/审核/ready/active、BuildSourceRef 索引状态和 WikiContribution 发布不改变 source_mapping_version/hash 或 topic_mapping_version/hash。
