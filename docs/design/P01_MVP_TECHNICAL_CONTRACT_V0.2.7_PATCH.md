# P01-02｜MVP 技术契约 V0.2.7 修订补丁

- 修订基线：P01-02 V0.2.6 Candidate，固定 HEAD：f4dac0fcc468bba421950aad1dec035dadaf7af0。
- 分支：docs/p01-02-contract-v09。
- 状态：V0.2.7 Candidate；待第九轮 03 独立复审；未冻结、未实施。
- 适用范围：独立 OA Knowledge Lab；不改变正式 OA。
- 上游：V0.2、V0.2.1～V0.2.6；必须按版本顺序累积阅读。V0.2.7 仅覆盖本补丁明确列出的 R08 问题及对应契约。
- 本补丁集中处理 R08-P1-01、R08-P2-01～06 及 R08-P2-07 测试覆盖；保留 V0.2.6 双输入快照、CAS、Attempt 和权限原则，不重写总体架构。

## 0. 版本优先级

本补丁以 P01-02 V0.2.6 Candidate 固定 HEAD `f4dac0fcc468bba421950aad1dec035dadaf7af0` 为直接修订基线。必须将 V0.2、V0.2.1～V0.2.6 按版本顺序累积阅读；V0.2.7 不是独立重写，也不替代未覆盖的既有规则。

1. 本补丁 §1 与 §6.1 覆盖 SourceMappingManifest、TopicMappingManifest、BuildSourceSnapshot、BuildSourceRef、API-04/API-07 及来源/主题映射变更失效规则；与 V0.2.6 及更早版本在这些事项上的冲突，以本补丁为准。
2. 本补丁 §2 与 §6.3 覆盖 IdempotencyAttempt 终态、Record/Attempt 组合及租约恢复资格；与 V0.2.6 及更早版本冲突时，以本补丁为准。
3. 本补丁 §3 覆盖全局锁排序表及 entity_type_rank 唯一性；与 V0.2.6 及更早版本的锁排序表冲突时，以本补丁为准。
4. 本补丁 §4 与 §6.4～§6.5 覆盖当前 ClaimInventory 选择、Attestation 提升、AmendmentScope 版本和双投影同步；与 V0.2.6 及更早版本冲突时，以本补丁为准。
5. 本补丁 §6.6 覆盖 CapabilityGrant/CapabilityDecision 权威来源、权限撤销和 Guard 串行化；与 V0.2.6 及更早版本冲突时，以本补丁为准。
6. 配套最小 API 契约 V0.2.7 的 §10～§16 覆盖 API-01～API-21 权限矩阵、API-04/TopicMapping 并发、API-18～API-21 当前 Inventory/Scope 生命周期及相关错误语义；与 V0.2.6 及更早版本对应条款冲突时，以 V0.2.7 API 补丁为准。
7. 配套逻辑模型、验收矩阵、决策追踪和整改清单用于跨文件展开与验收映射；不得据此降低本主契约和 API 契约的规范性要求。
8. 未被 V0.2.7 明确覆盖的 V0.2.6 及更早规则继续有效；不得把未覆盖事项解释为自动删除或重新批准。

## 1. R07-P1-01 / R07-P2-03｜分离来源输入身份与 Wiki 构建/发布生命周期

### 1.1 根本边界

SourceMappingManifest 是构建输入的权威身份清单，不是 WikiBuild 工作流状态表，也不是已发布 Wiki 输出清单。必须分离：

- **来源输入投影**：由 SourceMappingManifest v3 决定来源版本、关系、权限和审核依据。
- **主题映射输入**：由 TopicMappingManifest v1 决定当前 source_topic_mappings 成员。
- **Build 生命周期**：building、validated、pending_review、ready、active、failed、rejected、stale 等状态。
- **Wiki 发布输出**：已发布 generation 对应的 WikiContribution。

后两类不得反向改变其所依赖的来源输入 hash。禁止把 Build 自身状态或 Build 产出的发布记录纳入 Build 自己验证的 source_mapping_hash。

### 1.2 SourceMappingManifest JCS v3 固定结构

source-mapping-manifest-jcs-v3 根对象必须且仅包含：

- schema_version，固定为 source-mapping-manifest-jcs-v3；
- logical_document_id；
- source_mapping_version；
- document_versions；
- relations；
- access_scope_bindings；
- document_reviews；
- claim_inventory_attestations；
- amendment_scope_refs；
- policy_bindings；
- principal_mapping_snapshots。

八个数组必须始终出现，即使为空也必须为 []。各数组沿用 V0.2.4 §3.2 已批准的字段类型、枚举、JCS、UTF-8 无 BOM、数组稳定排序和 SHA-256 规则；本补丁只改变数组归属，不擅自改写其余字段定义。

以下三个旧数组从 SourceMappingManifest 中移出，不再参与 source_mapping_version/hash：

- build_source_refs；
- wiki_contributions；
- source_topic_mappings。

其中 build_source_refs 是 BuildSourceSnapshot 的派生反向索引；wiki_contributions 是 Wiki 发布输出；source_topic_mappings 是独立 TopicMappingManifest v1 的权威主题映射输入。三者均不属于 SourceMappingManifest，但 source_topic_mappings 仍受独立 topic_mapping_version/hash 管理。任何旧文件中将三者列入 SourceMappingManifest 的内容，均由本条覆盖。

### 1.3 BuildSourceSnapshot 与 BuildSourceRef

1. BuildSourceSnapshot 是 API-04 创建候选 Build 时生成的不可变双输入快照，捕获 TopicMappingManifest 的 topic_mapping_version/hash、每个来源 LogicalDocument 的 source_mapping_version/hash，以及来源项自身固定内容字段和 snapshot_entry_hash。
2. 每条 sources 项必须包含 mapping_id、mapping_version、source_entry_key；source_entry_key 必须等于 mapping_id。mapping_id 与 mapping_version 必须与 TopicMappingManifest 对应成员完全相等。
3. 创建 BuildSourceSnapshot 不修改来源输入，不递增 source_mapping_version/hash 或 topic_mapping_version/hash。
4. BuildSourceSnapshot 创建后，其 topic_mapping_snapshot、source_mapping_snapshots、sources 和 hash 均不可原地修改；修订必须创建新的 Build。
5. build_source_refs 是派生反向索引，字段至少包含 build_id、mapping_id、mapping_version、source_entry_key、logical_document_id、document_version_id、topic_key、index_state。source_entry_key 必须等于 mapping_id。
6. BuildSourceRef 唯一键为 (build_id, mapping_id)，并与 BuildSourceSnapshot.sources 按 mapping_id 一一对应；mapping_version、logical_document_id、document_version_id、topic_key 必须完全相等。重复、缺失、额外或错绑均 fail closed。
7. BuildSourceRef 的派生索引状态不进入 SourceMappingManifest 或 TopicMappingManifest JCS 投影，不触发任一输入 version/hash 递增。

### 1.4 WikiContribution 与 SourceTopicMapping 的职责

1. WikiContribution 是 API-07 成功发布后的输出记录；SourceTopicMapping 是 TopicMappingManifest v1 的权威映射输入成员，不是发布输出。
2. WikiContribution 只在 API-07 发布事务中创建/替换，并与 TopicGeneration CAS、active_build_id、PublicationEvent 同一权威事务提交。
3. SourceTopicMapping 的当前有效成员由 TopicMappingManifest v1 规范化；其成员变化更新 topic_mapping_version/hash，不更新 source_mapping_version/hash。
4. WikiContribution 的状态不进入 SourceMappingManifest 或 TopicMappingManifest JCS 投影。TopicGeneration.active_build_id 是查询可服务性的权威指针；不能仅凭 WikiContribution 状态判定主题可服务。
5. 来源输入变更必须先以不可变 BuildSourceSnapshot 按 logical_document_id 完整枚举相关 Build/topic；主题映射变更必须按 topic_key 从不可变 BuildSourceSnapshot 完整枚举相关 Build。BuildSourceRef 仅是派生加速索引，必须与 Snapshot 集合双向核对，绝不得单独作为完整性权威；缺失、重复、额外或错绑均 fail closed。相关失效、active_build_id 清空与对应输入版本/hash 更新必须同一事务完成。
6. Build 创建、校验、审核、ready、失败或发布，不得把自己的工作流状态写回来源输入 manifest。

### 1.5 source_mapping_version/hash 的唯一递增条件

对每个 LogicalDocument，source_mapping_version/hash 仅由 §1.2 八个来源输入数组的规范化 JCS 投影决定：

- 八个数组的规范化字节或成员集合发生实际变化：同一权威事务递增一次并重算 hash；
- 同一事务修改多个来源输入字段：仍只递增一次；
- 幂等 no-op：不递增；
- Build 状态变化、BuildSourceSnapshot 创建、BuildSourceRef 索引状态变化、WikiContribution 发布或状态变化：不递增 source_mapping_version/hash；TopicMappingManifest 变化只递增 topic_mapping_version/hash；
- 同一 source_mapping_version 不得对应不同 source_mapping_hash；
- 来源输入变更、版本/hash 更新、完整受影响主题集合失效必须同一事务全成全败。

### 1.6 API-04 构建与 API-07 发布门禁

**API-04 创建候选 Build（完整集合锁定与空来源拒绝）：**

1. 无锁阶段只做 tentative discovery：读取目标 topic 的 TopicMappingManifest 版本/hash 和完整 mapping_id 集合，并据此收集来源 LogicalDocument、DocumentVersion、PolicyGuard、PrincipalMappingGuard、相关关系、现有 BuildSourceSnapshot/BuildSourceRef 与候选 Build。
2. 按完整全序一次性取得全部前置锁：PolicyGuard / PrincipalMappingGuard → LogicalDocument → DocumentVersion → DocumentRelation → 权限/审核/Inventory/Scope 实体 → 相关 WikiBuild → TopicMappingManifest（lock layer 85）→ BuildSourceSnapshot / BuildSourceSnapshotEntry / SourceTopicMapping / BuildSourceRef → TopicGeneration（如需读取或 CAS）。不得持有 TopicMappingManifest 锁后补取任何更早层级的锁。
3. 取得 TopicMappingManifest 根锁后执行 current-read，重新读取 topic_mapping_version/hash 和完整成员集合；必须与 tentative discovery 的版本/hash、mapping_id 集合及来源 DocumentVersion 集合完全一致。
4. 若成员新增、删除、重绑、版本变化，或发现任何尚未锁定的 LogicalDocument/DocumentVersion/Guard，必须整体回滚，释放全部锁，从第一层重新发现并重取完整集合；禁止在当前事务中补锁或只按旧集合继续。
5. TopicMappingManifest 当前有效成员集合为空时，API-04 返回 409 TOPIC_HAS_NO_SOURCES；不得创建 WikiBuild、BuildSourceSnapshot、BuildSourceRef 或 PublicationEvent。空 TopicMappingManifest 可以存在，首条映射通过正常映射变更事务加入。
6. 非空集合下，客户端 sourceVersionIds 仅作为完整集合期望值，必须与服务端集合完全相等，否则返回 409 TOPIC_MAPPING_SET_MISMATCH；客户端不得裁剪来源或决定权限范围。
7. 对完整集合中每个来源重新验证权限、有效时间、撤回、关系和 SourceMappingManifest v3；随后创建不可变 BuildSourceSnapshot v3。sources 每项携带 mapping_id、mapping_version，且 source_entry_key=mapping_id。
8. 在同一权威事务创建 BuildSourceRef；提交前按 mapping_id 对 Snapshot.sources 与 BuildSourceRef 做双向集合比较，所有字段完全相等。失败整体回滚并返回 BUILD_SOURCE_REF_INTEGRITY_FAILURE。
9. 快照同时捕获 topic_mapping_version/hash 与所有 source_mapping_version/hash；API-04 不改变任一输入 manifest。

**API-07 发布 Build：**

1. 按既有锁序取得所有来源 Guard、LogicalDocument、WikiBuild、TopicMappingManifest 和目标 TopicGeneration 锁。
2. 锁后重新读取 BuildSourceSnapshot v3、当前 TopicMappingManifest v1 和所有来源的 SourceMappingManifest v3。
3. 对每个来源 LogicalDocument，当前 source_mapping_version/hash 必须与 BuildSourceSnapshot 捕获值一致；否则返回 409 SOURCE_SNAPSHOT_STALE。
4. 当前 topic_mapping_version/hash 必须与 BuildSourceSnapshot.topic_mapping_snapshot 一致；否则返回 409 TOPIC_MAPPING_SNAPSHOT_STALE。
5. TopicGeneration 必须通过 expected generation / CAS 门禁；不匹配返回 409 VERSION_CONFLICT。
6. 全部通过后，在同一权威事务创建/替换 WikiContribution，更新 active_build_id 和 TopicGeneration，写唯一 PublicationEvent，并将 WikiBuild 标记 active。SourceTopicMapping 不在发布时创建；它由 TopicMappingManifest 管理。
7. API-07 发布输出不改变 source_mapping_version/hash 或 topic_mapping_version/hash；不得用发布后重新计算 hash 的方式掩盖快照失配。

### 1.7 构建与来源变更的确定性交错

- **发布先提交**：API-07 在来源 hash 匹配时发布；随后来源变更取得相同来源 Guard，递增来源版本/hash，并在同一事务清空受影响主题 active_build_id。最终旧 generation 不可继续服务。
- **来源变更先提交**：来源变更递增版本/hash 并失效主题；API-07 随后发现 BuildSourceSnapshot 版本/hash 过期，返回 SOURCE_SNAPSHOT_STALE，不得发布。
- **Build 普通状态先后变化**：building→validated→pending_review→ready 不改变来源 manifest；ready→active 仅在 API-07 发布事务更新输出与 TopicGeneration，不改变来源 manifest。
- **Build 失败/拒绝**：只更新 WikiBuild 状态并按规则移除其派生反向索引；不改变来源输入 hash，也不得影响其他 Build 的快照。
- 禁止使用增加重试次数、忽略 hash 差异或在发布后回写快照的方式规避上述门禁。

### 1.8 来源变更时 Build 反向依赖失效的原子范围

当 SourceMappingManifest 八数组投影变化时，事务必须：
1. 对全部受影响 LogicalDocument 取得既有 Guard 和根锁，并锁定相关 DocumentVersion/Relation/权限/Inventory/Scope 实体。
2. 通过不可变 BuildSourceSnapshot 按 logical_document_id 完整枚举所有候选/已发布 Build；BuildSourceRef 仅为派生加速索引，必须与 Snapshot 集合双向核对，不得仅依赖 Ref。
3. 同时发现所有受影响 topic_key，并按全序锁定相关 WikiBuild；随后锁定对应 TopicMappingManifest 根记录（layer 85），再锁定 Snapshot/Ref 与 TopicGeneration。
4. 锁后 current-read 重新枚举 Snapshot/Ref、TopicMappingManifest 和受影响主题集合；若 Build 集合、topic 集合或任何前置锁闭包扩大/缩小，整体回滚并从全序第一层重取锁，禁止后补低序锁。
5. 将所有尚未发布或尚未终结的相关候选 Build 标记 stale；对已发布 Build 清除对应 active_build_id 并使 TopicGeneration unavailable。
6. 退休对应 BuildSourceRef 派生索引项，并与来源版本/hash 更新、完整主题失效在同一权威事务提交。
7. 任一 Snapshot/Ref 缺失、重复、额外、错绑或 TopicMappingManifest 关系无法证明完整时 fail closed；不得只失效已发现的部分主题。

### 1.9 候选内容与已发布贡献的边界

候选阶段生成的 Wiki 内容、校验结果和人工审核材料属于 WikiBuild 的候选产物/引用，不提前写入 WikiContribution。只有 API-07 发布事务成功时，才创建或替换当前 generation 对应的 WikiContribution；SourceTopicMapping 由独立 TopicMappingManifest v1 管理。该边界确保候选内容不会被查询层误认为已发布内容，也避免候选 Build 的生成/审核状态改变来源输入 hash。


### 1.10 规范性补充：TopicMappingManifest 与双输入快照

本节对 §1.2～§1.9 作进一步规范化；与此前关于 source_topic_mappings 归属的任何表述冲突时，以本节为准。

**source_topic_mappings 不丢弃，也不属于 Wiki 发布输出。** 它从 SourceMappingManifest 移出，单独构成 TopicMappingManifest，作为 Build 的第二类权威输入。

TopicMappingManifest JCS v1 根对象必须且仅包含：
- schema_version，固定 topic-mapping-manifest-jcs-v1；
- topic_key；
- topic_mapping_version；
- source_topic_mappings。

source_topic_mappings 仅包含当前有效映射成员；每项必须且仅包含 mapping_id、logical_document_id、document_version_id、mapping_version。mapping_id 全局唯一且不可变；mapping_version 从 1 开始单调递增。对同一 topic_key，document_version_id 不得重复；一个 mapping_id 只能指向一个 DocumentVersion。数组按 mapping_id UTF-8 无符号字节序排序且不得重复。workflow status 不进入该 manifest；成员新增、删除、logical_document_id/document_version_id 绑定变化或 mapping_version 改变才改变其规范化投影。

对每个 topic_key，topic_mapping_version 单调递增；实际投影变化在同一权威事务恰递增一次并重算 topic_mapping_hash；no-op 不递增。同一 topic_mapping_version 不得对应不同 topic_mapping_hash。TopicMappingManifest 是 topic 级权威根记录，必须取得其排他行锁后才能变更成员。映射成员变化时，以不可变 BuildSourceSnapshot 按 topic_key 完整枚举 Build，并与 BuildSourceRef 反向集合核对，再失效该 topic 的候选 Build 和当前 TopicGeneration；不得仅依赖可能缺失的 BuildSourceRef.

**BuildSourceSnapshot 升级为 build-source-snapshot-jcs-v3**，根对象必须且仅包含：
- schema_version；
- build_id；
- topic_key；
- topic_mapping_snapshot：topic_key、topic_mapping_version、topic_mapping_hash；
- source_mapping_snapshots：每个来源 LogicalDocument 的 logical_document_id、source_mapping_version、source_mapping_hash；
- sources：不可变来源项及 snapshot_entry_hash。

API-04 创建候选 Build 时，必须在同一保护范围内读取 TopicMappingManifest 和所有来源 SourceMappingManifest；sources 必须与该 topic 当前 source_topic_mappings 成员集合完全对应，不能只抽取子集。随后创建 BuildSourceSnapshot 和 BuildSourceRef 派生索引，不修改两类输入 manifest。

API-07 发布前必须同时验证：
1. 每个来源 LogicalDocument 的 source_mapping_version/hash 与 BuildSourceSnapshot 一致；
2. 当前 TopicMappingManifest 的 topic_mapping_version/hash 与 topic_mapping_snapshot 一致；
3. TopicGeneration expected generation/CAS 匹配。

任一不一致均拒绝发布，分别返回 SOURCE_SNAPSHOT_STALE 或 TOPIC_MAPPING_SNAPSHOT_STALE，不创建 PublicationEvent、不更新 active_build_id。发布只更新 WikiContribution、TopicGeneration、active_build_id 和 PublicationEvent，不修改 SourceMappingManifest 或 TopicMappingManifest。

BuildSourceRef 是加速反向索引，不是 Build 集合的唯一发现权威。来源输入变化时，先从不可变 BuildSourceSnapshot 按 logical_document_id 完整枚举所有 Build，再与 BuildSourceRef 的对应集合双向核对；TopicMappingManifest 变化时，从不可变 BuildSourceSnapshot 按 topic_key 完整枚举所有 Build，再与 BuildSourceRef 的 topic_key 集合双向核对。缺失、重复、额外或错绑均 fail closed，不得只失效已发现的部分集合。

最终边界：
- SourceMappingManifest v3：八类来源输入；
- TopicMappingManifest v1：当前来源—主题映射输入；
- BuildSourceSnapshot v3：同时固定两类输入的版本/hash；
- WikiBuild：候选工作流与候选产物；
- WikiContribution：发布输出；
- BuildSourceRef：派生反向索引。
以上五类对象职责不得混淆。Build 生命周期和发布输出不得改变其自身依赖的两类输入 hash。


## 2. R07-P2-02｜Attempt 终态与租约恢复规则

### 2.1 Attempt 状态机

每个 IdempotencyAttempt 只能按以下规则转换：

- processing → succeeded；
- processing → retryable_failure；
- processing → terminal_failure；
- processing → abandoned。

四种结果均为 Attempt 的不可变终态；终态 Attempt 不得被更新为另一终态。每个已完成 Attempt 恰有一条唯一 outcome AuditEvent，事件与 Attempt 终态在同一权威控制/业务事务提交。

### 2.2 重试资格

1. retryable_failure：仅在相同 request_hash、操作重试策略允许且 attempt_count 未超过配置上限时，才能领取新 Attempt。
2. terminal_failure：绝不自动重试；相同幂等键的后续请求返回已持久化终态结果，不创建新 Attempt。
3. abandoned：只允许在租约恢复已确认旧业务事务结束、Record 仍指向旧 processing Attempt、replay_safe=true 且重试预算尚有余额，并且同一恢复事务将创建下一 Attempt 时产生。abandoned 表示旧 Attempt 被新 Attempt 替代，不得用于没有后继 Attempt 的终止失败。
4. P01-02 写 API 必须保证业务副作用仅在同一数据库业务事务提交时生效；外部副作用必须通过同事务写入的 transactional outbox 在提交后执行。
5. 若 replay_safe=false 或重试预算耗尽，不创建新 Attempt；旧 processing Attempt 直接在恢复控制事务中转换为 terminal_failure，Record 同事务转换为 terminal_failure，outcome_code 分别为 RECOVERY_NOT_REPLAY_SAFE 或 RETRY_BUDGET_EXHAUSTED，并写入唯一 outcome AuditEvent。此路径不得先标记 abandoned。
6. 失败控制事务先完成并持久化 terminal_failure 时，后续租约恢复只能返回终态，不得创建新 Attempt。失败控制事务晚到且旧 Attempt 已 abandoned/终态时必须 no-op。
7. 具体最大尝试次数、退避和租约时长由 P01-04 另行确定；本节已冻结的逻辑规则不得被 P01-04 改变。

### 2.3 IdempotencyRecord 与 Attempt 的一致性

- Record.status=succeeded 时 current Attempt 必须为 succeeded，并有唯一 result_ref。
- Record.status=retryable_failure 时 current Attempt 必须为 retryable_failure；只有策略和预算允许才可领取下一 Attempt。
- Record.status=terminal_failure 时 current Attempt 必须为 terminal_failure，不得再领取 Attempt。
- Record.status=processing 时必须且只能有一个 current Attempt 处于 processing。
- 租约恢复符合重试资格时，旧 Attempt=abandoned、新 Attempt=processing、Record=processing、current_attempt_id 和 attempt_count 必须同一控制事务提交。
- 若恢复资格不满足，旧 Attempt=terminal_failure、Record=terminal_failure、current_attempt_id 仍指向该旧 Attempt，且 outcome_code 与唯一 outcome AuditEvent 同一控制事务提交；不得出现 Record=terminal_failure 而 current Attempt=abandoned/processing 的组合。
- 每个 Attempt 的 outcome AuditEvent 唯一键为 (idempotency_record_id, attempt_id)；幂等重放不重复产生审计事件或 PublicationEvent。

## 3. R07-P2-01｜全局锁序严格全序

所有写事务在既有 lock_layer_rank 顺序下，使用三元排序键：

(lock_layer_rank, entity_type_rank, stable_id_utf8_bytes)

要求：

1. entity_type_rank 在同一 lock_layer_rank 内必须唯一；不得让不同实体类型共用 rank。
2. stable_id_utf8_bytes 按 UTF-8 无符号字节序升序；复合 ID 使用无歧义长度前缀编码。
3. 同一实体类型的 stable ID 必须唯一；同一事务同一逻辑行只锁一次。
4. 先完成集合发现，再按完整三元键排序并一次性取得锁；禁止持有后序锁后补取前序锁。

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

本表中每个 lock_layer_rank 内的 entity_type_rank 均唯一。任何后续新增实体必须分配该层未使用的 rank，并同步更新模型、API、验收矩阵；不得复用现有 rank。

## 4. R07-P2-03/04｜Attestation 与 AmendmentScope 版本权威性

### 4.1 DocumentVersion 当前 ClaimInventory 选择与 Attestation

DocumentVersion 增加 inventory_sequence（候选 Inventory 版本分配序号，初始 0）、current_inventory_id（当前 complete Attestation 已确认的 Inventory ID，初始 null）和 current_inventory_version（当前已选版本，初始 0）。

API-18 使用 expected_inventory_sequence CAS 分配候选版本；候选创建不推进 current_inventory_id/current_inventory_version。API-19 仅允许对非 current 候选创建 Attestation；若该 Inventory 已是 current_inventory_id，返回 409 CURRENT_INVENTORY_IMMUTABLE，需修订时必须创建新 Inventory。result=incomplete/rejected 仅保留候选审核历史，不改变当前指针或当前来源 Manifest。

API-19 result=complete 时必须同时满足 expected_current_inventory_version 匹配、candidate.inventory_version 等于 DocumentVersion.inventory_sequence 且大于 current_inventory_version；否则回滚并返回 CURRENT_INVENTORY_VERSION_CONFLICT 或 INVENTORY_VERSION_STALE。成功才提升 current_inventory_id/current_inventory_version。

ClaimInventory 增加 attestation_version（初始 0）与 current_attestation_id（初始 null）。每个 Attestation 创建后不可变；current_attestation_id 唯一指向该 Inventory 当前 Attestation。SourceMappingManifest 的 claim_inventory_attestations 当前投影只包含 DocumentVersion.current_inventory_id 对应 Inventory 的 current_attestation_id；非 current 候选、历史 Attestation 和被替代 Inventory 的 Attestation 保留不可变审计历史，不进入当前来源输入投影。

API-20 只能引用 DocumentVersion.current_inventory_id 对应的 Inventory，且 Attestation ID 必须等于该 Inventory.current_attestation_id、result=complete。不能从多个 Inventory 中按时间戳或“最新 complete”自行挑选。被任何 Scope 引用的 Attestation pinned，不得替换；需要修订审核依据时创建新的 ClaimInventory。

提升 current Inventory 时，DocumentVersion 指针、current Inventory 的 current Attestation、所属 LogicalDocument 的 claim_inventory_attestations 投影、旧 current Inventory 所引用的全部当前 AmendmentScope 失效，以及受影响 TopicGeneration 失效必须同一权威事务全成全败。旧 Inventory/Attestation/Scope 均保留不可变历史；旧 Scope 不再是当前有效 Scope，DocumentRelation.current_scope_version_id 置 null、current_scope_version 计数保留，relations 与 amendment_scope_refs 同步投影为 unresolved.

### 4.2 AmendmentScope 版本

1. DocumentRelation 增加 current_scope_version（初始 0）与 current_scope_version_id（初始 null）。
2. 每个 AmendmentScope 版本不可变，包含 scope_id、scope_version、scope_version_id、两侧 Inventory ID/version/hash、两侧 Attestation ID、scope_manifest_hash、初始 scope_complete=false、scope_validation_status=unresolved。
3. API-20 必须提交 expected_scope_version（无既有版本时为 0）和两侧 Attestation ID。服务端锁定 DocumentRelation 并 CAS；匹配时创建 scope_version=expected+1 的新不可变版本并更新 current_scope_version/current_scope_version_id。
4. CAS 失败返回 409 SCOPE_VERSION_CONFLICT。并发提交只有一个版本能成功成为 current；不得 last-write-wins。
5. 新版本可替代当前版本，包括此前已审核版本；旧版本及其 ScopeReviewEvent 永久保留为不可变历史。current_scope_version_id 更新后，旧版本不再可被 API-21 审核或作为当前有效 scope。新版本未通过 API-21 前，关系 scope 状态为 unresolved，相关主题必须 fail closed/失效。
6. API-20 更新当前 Scope 指针、relations 与 amendment_scope_refs 两侧当前投影、所有相关 LogicalDocument 的 source_mapping_version/hash 与受影响 TopicGeneration 失效必须同一事务全成全败.

### 4.3 API-21 审核的 CAS 与终态

1. API-21 必须提交 scope_version_id 与 expected_scope_version。
2. 服务端锁定 DocumentRelation 和目标 Scope 版本，确认 scope_version_id 等于 current_scope_version_id、版本号匹配且尚无 ScopeReviewEvent。
3. approved/rejected 均为该 Scope 版本唯一终态；ScopeReviewEvent 对 scope_version_id 建立唯一约束。
4. 两个不同幂等键并发审核同一 Scope 时，先取得权威锁并成功 CAS 的请求成为唯一终态；后到请求返回 409 SCOPE_ALREADY_REVIEWED，不得覆盖既有决定或创建第二条审核事件。
5. 对已被新版本替代的旧 Scope 审核，返回 409 SCOPE_VERSION_STALE。
6. approved 仅在完整性条件全部通过时派生 scope_validation_status=validated、scope_complete=true；rejected 派生 rejected/false。客户端不得提供或覆盖派生状态。
7. ScopeReviewEvent、current review pointer、Scope 状态派生、relations.validation_status/scope_manifest_hash、amendment_scope_refs.scope_validation_status/scope_manifest_hash/scope_review_event_id、SourceMappingManifest 更新和受影响主题失效同一权威事务全成全败.

### 4.4 Current Scope 的 Manifest 投影边界

- SourceMappingManifest v3 的 amendment_scope_refs 对每个 DocumentRelation 只投影其 current_scope_version_id 指向的当前 Scope 版本及其当前 ScopeReviewEvent 引用/validation status。
- 被 superseded 的历史 Scope 与历史 ScopeReviewEvent 保留在不可变审计历史中，不作为当前来源输入投影成员；历史版本不得被 API-21 再次审核。
- API-20 推进 current_scope_version_id 时，必须用新当前版本原子替换该 relation 的 amendment_scope_refs 投影；API-21 写入当前版本唯一终态 ReviewEvent 时，原子更新该投影。
- 当前 Scope 指针为空或当前 Scope 未经 approved 审核时，关系不得被视为 validated；相关主题 fail closed。


## 5. 不变约束与阶段边界

- L-007 D-01～D-18、L-008 原义不变；不修改正式决策或负责人审批原件。
- L-008 的 Raw Document Version reviewer/publisher 关系不变；本补丁不扩大或削弱已批准规则。
- 正式 OA D-009 五态、3 天阈值、D-016 V2.0、D-017、D-018、九张核心表和正式任务书均不变。
- P01-01 DEV-Q05/Gold 冲突仍留给 P01-03；本轮不读取、修改或冻结 Gold、Manifest、数据集。
- 本补丁不定义物理 DDL、SQL、数据库隔离级别、锁超时、具体租约时长或最大重试次数。
- W01–W12、RACE-01～17 均为测试设计；本补丁不声称测试已执行。
- 本补丁不代表技术契约冻结，不授权 P01-03、P01-04 或 P02。






## 6. R08-P2-01～06｜V0.2.7 跨文件闭环补充

### 6.1 TopicMappingManifest 锁与 API-04/API-07/映射变更统一边界

TopicMappingManifest 是每个 topic_key 的权威根记录，锁排序固定为 (lock_layer_rank=85, entity_type_rank=0, stable_id=topic_key)。所有新增、删除、重绑 SourceTopicMapping 的写路径，及 API-04 创建快照、API-07 发布、来源撤回/失效路径，均须按主契约完整锁序处理。

API-04、映射变更和 API-07 均须先无锁发现完整闭包，再取得全部前置锁，最后锁定 TopicMappingManifest 并 current-read 复核。闭包扩大或缩小时整体回滚重试，不得后补低序锁。空映射 topic 不允许创建 Build；因此任何 BuildSourceSnapshot 均至少包含一个来源映射成员。

TopicMappingManifest 成员变更的受影响 Build 集合必须从不可变 BuildSourceSnapshot 按 topic_key 完整枚举；BuildSourceRef 只作反向索引加速。来源输入变化则按 logical_document_id 从不可变 Snapshot 完整枚举。两类场景均需对比 Ref 集合；不一致时 fail closed。

### 6.2 SourceTopicMapping 身份一一对应

每个 TopicMappingManifest 成员必须拥有全局唯一、不可变 mapping_id 和单调 mapping_version。每个 BuildSourceSnapshot.sources 项与一个 mapping_id 一一对应，并将 source_entry_key 固定为 mapping_id。BuildSourceRef 必须复制 mapping_id/mapping_version 和来源身份字段。TopicMappingManifest 成员集合、Snapshot.sources 和 BuildSourceRef 三者按 mapping_id 双向集合相等；同一 topic 不允许重复 document_version_id。任一差异均为完整性失败。

### 6.3 Attempt 恢复资格与终态映射

只有 replay_safe=true 且重试预算可用时，旧 Attempt 才能进入 abandoned，并且必须在同一恢复事务创建后继 Attempt。否则旧 Attempt 与 Record 一起进入 terminal_failure，current_attempt_id 保持指向旧 Attempt，并记录 RECOVERY_NOT_REPLAY_SAFE 或 RETRY_BUDGET_EXHAUSTED。不得产生 abandoned Attempt 却没有后继 Attempt。

### 6.4 当前 Inventory 选择与 Attestation

DocumentVersion 的 inventory_sequence 用于候选版本分配；current_inventory_id/current_inventory_version 仅指向已取得 result=complete Attestation 的当前 Inventory。API-18 仅创建候选，API-19 complete + expected_current_inventory_version CAS 才提升当前指针。API-20 只接受两侧当前 Inventory 与其 current Attestation。新当前 Inventory 替代旧版本时，引用旧 Inventory 的当前 Scope 必须失效并进入 unresolved，相关来源映射与主题失效原子提交。

### 6.5 relations 与 amendment_scope_refs 当前投影一致性

对**已经创建过 AmendmentScope** 的 partial_amends relation，relations 与 amendment_scope_refs 是同一当前/最近 Scope 状态的双投影，必须保持：
- relation_id 一致；
- relations.scope_manifest_hash = amendment_scope_refs.scope_manifest_hash；
- relations.validation_status = amendment_scope_refs.scope_validation_status；
- amendment_scope_refs.scope_review_event_id 指向当前 Scope 版本的唯一终态 ReviewEvent；尚未审核时显式 null。
- API-20 创建新版本时，两侧原子替换为新 hash/unresolved/null review event；API-21 approved/rejected 时，两侧原子同步状态和 review event。

首次尚无 Scope 时，relations 投影为 validation_status=unresolved、scope_manifest_hash=null；amendment_scope_refs 数组中**不存在该 relation 的成员**，该缺项明确表示 null 投影，不代表遗漏写入。API-20 首次创建 Scope 时，必须在同一事务首次创建该成员并写入相同 hash、unresolved 状态和 null review event。

当前 Inventory 被替代而使既有 Scope 失效时，DocumentRelation.current_scope_version_id 置 null、current_scope_version 计数保留；保留 amendment_scope_refs 成员及最后 Scope hash 作为历史定位，但 relations 与 amendment_scope_refs 两侧均置 unresolved，历史 ReviewEvent 仅保留为不可变历史引用。任何一侧更新失败，整个事务回滚。

SourceMappingManifest 的 relations 与 amendment_scope_refs 投影必须在同一事务重算；一个事务涉及同一 LogicalDocument 多项变更时 source_mapping_version 只递增一次。

### 6.6 CapabilityGrant 权威来源与撤销串行化

CapabilityGrant 是有效授权判定结果，不是独立可变授权表或第二权威来源。其唯一权威来源为 AccessScopeBinding / PolicyBinding、当前 PolicyVersion / PolicyDefinition 中的 capability 规则，以及服务端 Principal 与 PrincipalMappingDomain 的当前 role/department 映射。

有效授权按 L-007 D-03 计算：同一 role 维度多个允许值 OR；同一 department 维度多个允许值 OR；role 维度结果与 department 维度结果 AND。元数据读取与正文读取分离；空 allow set 表示 DENY，不表示 unrestricted；不受限制必须由显式 UNRESTRICTED mode 表达。未知 principal、缺少必要属性、策略缺失/过期或无法取得完整映射时默认拒绝。

授权检查形成只读 CapabilityDecision，至少绑定 principal_id、resource_id、capability、policy_domain_key、policy_version/hash、principal_mapping_domain_key/version/hash、decision。不得接受客户端提交 grant 或覆盖 decision。

策略授权新增/撤销必须取得相关 PolicyGuard 排他保护，并递增 PolicyVersion；Principal/role/department 映射变化必须取得 PrincipalMappingGuard 排他保护。API 执行读取授权时取得对应共享保护，且在同一权威事务中复核资源、权限、业务写入。撤销与正在执行的写请求由 Guard 串行化；撤销提交后，后续请求不得使用旧授权快照。授权变更影响的 LogicalDocument、SourceMappingManifest 和 TopicGeneration 必须完整失效。

具体哪个角色被授予哪个 capability 不在本补丁中擅自批准；P01-04 只能按上述模型形成角色映射候选，待负责人批准后实施。
