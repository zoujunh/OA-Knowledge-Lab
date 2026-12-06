# P01-02｜逻辑数据模型 V0.2.7 修订补丁

- 修订基线：P01-02 V0.2.6 Candidate，固定 HEAD：f4dac0fcc468bba421950aad1dec035dadaf7af0。
- 分支：docs/p01-02-contract-v09。
- 状态：V0.2.7 候选逻辑模型；与 V0.2～V0.2.6 累积阅读；非 DDL、未实施。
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
- build_source_refs：BuildSourceSnapshot 的派生反向索引；
- wiki_contributions：Wiki 发布输出；
- source_topic_mappings：TopicMappingManifest v1 的权威主题映射输入。
三者均不属于 SourceMappingManifest，但 source_topic_mappings 仍受独立 topic_mapping_version/hash 管理。不得将任一工作流 status 写入 source_mapping_hash。

### 1.2 BuildSourceSnapshot 与 BuildSourceRef

**BuildSourceSnapshot v3** 保持不可变，捕获：
- build_id、topic_key；
- topic_mapping_snapshot：topic_key、topic_mapping_version、topic_mapping_hash；
- source_mapping_snapshots：每个 LogicalDocument 的 logical_document_id、source_mapping_version、source_mapping_hash；
- sources：每个来源项固定内容字段、mapping_id、mapping_version、source_entry_key、relation_scope_refs 和 snapshot_entry_hash；
- 根 build_source_snapshot_hash。

每个 sources 项必须与一个 TopicMappingManifest 成员一一对应；source_entry_key 固定等于 mapping_id。mapping_id、mapping_version、logical_document_id、document_version_id 必须与映射成员完全相等。每个 topic 内 document_version_id 不得重复。空 sources 不合法，API-04 不得创建空来源 Build。

**BuildSourceRef** 是派生反向索引，字段至少包含 build_id、mapping_id、mapping_version、source_entry_key、logical_document_id、document_version_id、topic_key、index_state（derived / retired）。source_entry_key 必须等于 mapping_id；唯一键为 (build_id, mapping_id)。它与 Snapshot.sources 按 mapping_id 一一对应；索引与快照不一致时 fail closed。BuildSourceSnapshot 是 Build/topic 与来源映射集合的权威记录；来源变更和 topic mapping 变更时必须从 Snapshot 完整枚举后与 Ref 双向核对，不能只依赖 Ref。

BuildSourceRef.index_state、WikiBuild.build_status 均不进入 SourceMappingManifest v3 或 TopicMappingManifest v1，也不改变任一输入 version/hash。

## 1.3 TopicMappingManifest 与 SourceTopicMapping（R08-P1-01 修复）

TopicMappingManifest 是每个 topic_key 的权威映射根记录，JCS v1 字段固定为 schema_version、topic_key、topic_mapping_version、source_topic_mappings。SourceTopicMapping 是该 Manifest 的权威成员，不是 API-07 发布输出。

每个成员字段固定为 mapping_id、logical_document_id、document_version_id、mapping_version。约束：
- mapping_id 全局唯一、创建后不可变；
- mapping_version 从 1 开始单调递增；成员绑定变化时递增；
- 同一 topic_key 下 document_version_id 唯一，不允许重复映射；
- 同一 mapping_id 只对应一个 logical_document_id/document_version_id；
- source_topic_mappings 按 mapping_id UTF-8 无符号字节序排序；
- workflow status 不进入 TopicMappingManifest JCS；
- TopicMappingManifest 版本/hash 只由成员身份和绑定投影变化决定。

API-07 不创建、不修改、不删除 SourceTopicMapping。只有来源—主题映射写路径可变更成员，并必须在同一事务推进 topic_mapping_version/hash、失效受影响 Build 和 TopicGeneration。TopicGeneration.active_build_id 是查询服务的权威指针；WikiContribution 才是 API-07 发布输出。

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

## 3. 全局锁排序实体类型排名（R07-P2-01 / R08-P2-01）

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
| 85 | 0 | TopicMappingManifest |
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

TopicMappingManifest 的稳定 ID 为 topic_key；同一事务涉及多个 TopicMappingManifest 时按 topic_key UTF-8 无符号字节序升序。所有来源—主题映射变更必须先锁 TopicMappingManifest，再更新 SourceTopicMapping 成员与 BuildSourceRef；API-04 也必须在创建 Snapshot/Ref 前取得对应 TopicMappingManifest 锁。

新增实体必须分配所在层未使用的 rank，并同步更新主契约、API 锁序和验收测试。稳定 ID 在实体类型内唯一；复合 ID 使用无歧义长度前缀编码。

## 4. ClaimInventory 与 DocumentVersion 当前 Inventory 权威选择（R08-P2-04）

DocumentVersion 增加：
- inventory_sequence：候选 Inventory 版本分配序号，初始 0；
- current_inventory_id：当前 complete Attestation 已确认的 Inventory ID，初始 null；
- current_inventory_version：当前已选版本，初始 0。

ClaimInventory 增加：
- inventory_version：由 DocumentVersion.inventory_sequence CAS 分配的单调版本；
- attestation_version：安全整数，初始 0；
- current_attestation_id：初始 null；
- immutable inventory_manifest_hash。

API-18 仅创建不可变候选 Inventory，使用 expected_inventory_sequence CAS 递增 DocumentVersion.inventory_sequence；不得推进 current_inventory_id/current_inventory_version。API-19 对 result=complete 的 Attestation，必须额外使用 expected_current_inventory_version CAS，将该候选提升为当前 Inventory；inventory_version 必须大于当前值。incomplete/rejected 只保留在候选 Inventory 历史，不得替代当前 Inventory。

每个 Inventory 可保留多条历史 Attestation，但 current_attestation_id 唯一指向该 Inventory 当前 Attestation。API-20 只能引用 DocumentVersion.current_inventory_id 对应的 Inventory，且 Attestation ID 必须等于该 Inventory.current_attestation_id、result=complete。不能从多个 Inventory 中按时间戳或“最新 complete”自行挑选。

当前 Inventory/Attestation 被新 complete Inventory 替代时，引用旧 Inventory 的当前 AmendmentScope 必须失效；旧 Scope/ReviewEvent 保留不可变历史。相关 DocumentRelation.current_scope_version_id 清空、current_scope_version 计数保留，关系 Manifest 投影同步为 unresolved。

## 5. AmendmentScope 版本与审核状态（R07-P2-04 / R08-P2-05）

DocumentRelation 增加：
- current_scope_version：安全整数，初始 0；
- current_scope_version_id：安全字符串或 null，初始 null。

AmendmentScope 每个版本不可变，至少包含 scope_id、scope_version、scope_version_id、两侧 Inventory IDs/versions/hashes、两侧 Attestation IDs、scope_manifest_hash、scope_complete、scope_validation_status。

API-20 通过 expected_scope_version CAS 创建新版本并推进 DocumentRelation 当前指针。旧版本保留为历史，不原地修改；新版本替代当前版本后，旧版本不得再被 API-21 审核。新版本审核通过前关系 scope 为 unresolved，相关主题 fail closed。

ScopeReviewEvent 增加 scope_version_id，且对每个 scope_version_id 最多存在一条终态审核事件。API-21 通过 current_scope_version_id + expected_scope_version + 无既有 review event 三重条件 CAS；approved/rejected 均为终态。重复或竞争审核不得覆盖既有结果。

### 5.1 relations 与 amendment_scope_refs 的当前投影一致性

对每个 partial_amends DocumentRelation，relations 与 amendment_scope_refs 是同一当前/最近 Scope 状态的双投影，必须保持：
- relation_id 一致；
- relations.scope_manifest_hash = amendment_scope_refs.scope_manifest_hash；
- relations.validation_status = amendment_scope_refs.scope_validation_status；
- scope_review_event_id 指向该 Scope 版本唯一终态 ReviewEvent；未审核时显式 null。

首次没有 Scope 时，relations.validation_status=unresolved、scope_manifest_hash=null，amendment_scope_refs 不存在。API-20 创建 Scope 后，两侧在同一事务写入相同 scope_manifest_hash 和 unresolved 状态；API-21 approved/rejected 后，两侧同步写入相同状态、hash 和 review event。当前 Inventory 被替代而使旧 Scope 失效时，DocumentRelation.current_scope_version_id 置 null、current_scope_version 计数保留；两侧保留最近 scope_manifest_hash 作为历史定位，但均置 unresolved，review event 保留为历史引用。任何一侧更新失败，整个事务回滚。

SourceMappingManifest 的 relations 与 amendment_scope_refs 投影必须在同一事务重算；一个事务涉及同一 LogicalDocument 多项变更时 source_mapping_version 只递增一次。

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


## 7. TopicMappingManifest 与 BuildSourceSnapshot/Ref 的身份约束（R08-P2-02）

TopicMappingManifest JCS v1 按 topic_key 唯一定位，source_topic_mappings 每项必须且仅包含 mapping_id、logical_document_id、document_version_id、mapping_version。

唯一性与映射规则：
- mapping_id 全局唯一、不可变；
- mapping_version 为正安全整数，成员绑定变化时递增；
- 同一 topic_key 内 document_version_id 唯一；
- 每个 BuildSourceSnapshot.sources 项必须且仅对应一个 mapping_id；
- sources 项的 mapping_id/mapping_version/logical_document_id/document_version_id 必须与 TopicMappingManifest 成员完全相等；
- source_entry_key 固定等于 mapping_id；
- BuildSourceRef 必须包含相同 mapping_id/mapping_version/source_entry_key 和来源身份字段；
- Snapshot.sources 与 TopicMappingManifest 成员集合、BuildSourceRef 集合按 mapping_id 双向相等。

不得将多个 mapping 合并成一个 source entry，也不得将一个 mapping 拆成多个 source entry。重复、缺失、额外、重绑不一致、错版或 document_version_id 重复均 fail closed。

## 8. CapabilityDecision 权限权威来源（R08-P2-06）

CapabilityGrant 是有效授权判定结果，不是独立可变授权表或第二权威来源。其唯一权威来源为 AccessScopeBinding / PolicyBinding、当前 PolicyVersion / PolicyDefinition 中的 capability 规则，以及服务端 Principal 与 PrincipalMappingDomain 的当前 role/department 映射。

CapabilityDecision 是只读计算结果，至少包含 principal_id、resource_id、capability、policy_domain_key、policy_version/hash、principal_mapping_domain_key/version/hash、decision。不得接受客户端提交 grant 或覆盖 decision。

权限组合严格遵守 L-007 D-03：同一 role 维度多个允许值 OR；同一 department 维度多个允许值 OR；role 维度结果与 department 维度结果 AND。元数据读取与正文读取分离；空 allow set 表示 DENY，只有显式 UNRESTRICTED mode 才表示不限制。未知 principal、缺少必要属性、策略缺失/过期或无法取得完整映射时默认拒绝。

策略授权新增/撤销通过 PolicyGuard 排他保护和 PolicyVersion 递增；Principal/role/department 映射变化通过 PrincipalMappingGuard 排他保护和 mapping version/hash 递增。API 授权读取使用共享保护，并在同一权威事务复核。权限变更影响的 LogicalDocument、SourceMappingManifest 与 TopicGeneration 同事务失效。

具体角色与 capability 的对应名单不在本候选中预先授予，须在 P01-04 形成候选并经负责人批准。
