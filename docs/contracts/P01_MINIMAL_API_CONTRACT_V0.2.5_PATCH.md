# P01-02｜最小 API 契约 V0.2.5 修订补丁

- 修订基线：V0.2.4 Candidate，固定父提交 84adc7f313de3799844decdc5ed060df309b0a8b。
- 状态：候选 API 契约，未实现；与 V0.2～V0.2.4 累积阅读。
- 适用范围：独立 OA Knowledge Lab。

## 1. 所有写 API 的新增幂等要求（P2-10）

继承 V0.2.4 所有写 API 的 Idempotency-Key、业务事务首锁和 Guard 全序规则，并增加 IdempotencyAttempt：
- Reservation 控制事务创建独立 Attempt 记录并设置 current_attempt_id。
- 业务事务第一项锁 IdempotencyRecord，第二项锁对应 IdempotencyAttempt，之后才取得业务 Guard。
- 成功在同一业务事务内完成 Attempt=succeeded、唯一 outcome AuditEvent、IdempotencyRecord=succeeded。
- 回滚后的失败控制事务按 Record → Attempt 锁序写 retryable_failure/terminal_failure 和唯一 AuditEvent。
- 租约接管先按 Record → Attempt 锁定旧 Attempt；若仍 processing 且租约到期，原子写 abandoned outcome AuditEvent、创建新 Attempt 并更新 current_attempt_id。
- 旧失败控制事务晚到时若发现 Attempt 已 abandoned 或其他终态，必须 no-op，不得重复审计或覆盖新 Attempt。
- 每个完成 Attempt 恰有一个 outcome AuditEvent；幂等重放不产生新 Attempt 或重复事件。

## 2. PrincipalMappingDependency 写入保护（P1-09）

任何新增、删除、修改或迁移 PrincipalMappingDependency 的 API、导入、内部管理和异步路径，必须先取得所有涉及 PrincipalMappingDomain 的 PrincipalMappingGuard 共享保护，再取得 LogicalDocument guard。映射定义更新取得排他保护，并在保护下重新枚举权威反向依赖集合。

新增/删除/迁移关系、LogicalDocument.principal_mapping_snapshots、source_mapping_version/hash 必须同一权威事务提交。迁移时旧、新映射域 Guard 均须先取得并按全序排序。反向关系和快照不一致时 fail closed。

## 3. 新增 API-18～API-21：ClaimInventory 与 AmendmentScope 生命周期（P2-17）

所有以下接口均为写 API，必须使用 Idempotency-Key，并遵守 §1 的 Attempt 生命周期与主契约全局锁序。所有 creator、reviewer、attestor、时间戳、scope_complete 和 validation status 均由服务端绑定或派生，客户端不得自报。

### API-18｜提交不可变 ClaimInventory

**请求**

POST /api/v1/document-versions/{documentVersionId}/claim-inventories

请求体只包含：
- schema_version；
- section_inventory；
- claims。

documentVersionId、canonical_text_sha256、normalization_version 由服务端根据不可变 DocumentVersion 读取，不接受客户端覆盖。inventory_creator_principal_id 由已认证 principal 写入。服务端校验全部 SectionVersion、section_count/claim_count、逐 section claim_count、claim offset、EvidenceAnchor 绑定和 hash 规则，计算 inventory_manifest_hash。

**成功响应**

201 CREATED，返回：
- inventory_id；
- inventory_version；
- inventory_manifest_hash；
- document_version_id；
- inventory_creator_principal_id；
- immutable=true。

ClaimInventory 一经提交不可变；修订必须创建新 inventory 版本。API-18 只创建尚未被来源 Manifest 引用的清单，不因清单本体创建单独递增 source_mapping_version。

**失败语义**

- DocumentVersion 不存在/无权访问：统一不可见响应；
- SectionVersion 缺失、重复、越界、hash 不符：400 VALIDATION_ERROR；
- 已存在相同不可变版本且 request hash 相同：幂等返回原结果；
- 同 key 不同 request hash：409 IDEMPOTENCY_CONFLICT。

### API-19｜创建 ClaimInventoryAttestation

**请求**

POST /api/v1/claim-inventories/{inventoryId}/attestations

请求体：
- result：complete / incomplete / rejected；
- review_note_hash。

服务端从不可变 inventory 读取 document_version_id、inventory_manifest_hash、inventory_creator_principal_id，并绑定 reviewer_principal_id、attested_at。reviewer 必须不同于 DocumentVersion.creator_principal_id 和 inventory_creator_principal_id；允许 reviewer 等于 publisher，遵守 L-008。result=complete 表示审核人已对照完整原文确认 inventory 穷尽性，不表示 hash 自动证明语义完整。

Attestation 创建后不可变。该 Attestation 被纳入 SourceMappingManifest 的 claim_inventory_attestations 数组，因此 API-19 必须在同一权威事务更新所属 LogicalDocument 的 source_mapping_version/hash，并执行必要的来源失效门禁。

**成功响应**

201 CREATED，返回 attestation_id、inventory_id、inventory_version、inventory_manifest_hash、reviewer_principal_id、result、attested_at。

**失败语义**

- reviewer 与 DocumentVersion creator 或 inventory creator 相同：403 REVIEWER_NOT_INDEPENDENT；
- inventory 不存在/无权访问：统一不可见响应；
- 重复或不合法结果：400 VALIDATION_ERROR；
- 版本/hash 在锁后复核不一致：409 VERSION_CONFLICT。

### API-20｜提交完整 AmendmentScope

**请求**

POST /api/v1/document-relations/{relationId}/amendment-scopes

请求体：
- source_inventory_id；
- target_inventory_id；
- entries。

服务端根据 DocumentRelation 解析 source/target DocumentVersion，不接受客户端指定或覆盖两侧 DocumentVersion、canonical hash、normalization_version、creator、attestation 状态或 scope_complete。服务端验证：
- 两侧 inventory 均不可变且对应关系的 source/target DocumentVersion；
- 两侧均存在 result=complete 的有效 ClaimInventoryAttestation；
- 每个 source claim 恰有一项 mapped/carried_forward/unchanged/removed；
- 每个 target claim 恰有一项 mapped/carried_forward/added；
- mapped/carried_forward 一对一，carried_forward hash 相同；
- mapped/added EvidenceAnchor 有效；unchanged/removed 有明确审核理由；
- split/merge、重复、缺失、越界或 hash 不符均 fail closed。

服务端生成 scope_manifest_hash，创建不可变 AmendmentScope 版本。初始 scope_complete=false、scope_validation_status=unresolved；客户端不得提供这两个字段。

该操作改变 SourceMappingManifest.amendment_scope_refs，必须在同一权威事务更新 source/target 所属全部 LogicalDocument 的 source_mapping_version/hash；若两侧属于同一 LogicalDocument，只递增一次。

**成功响应**

201 CREATED，返回 scope_id、scope_version、scope_manifest_hash、source/target inventory refs、scope_complete=false、scope_validation_status=unresolved。

**失败语义**

- inventory 或 attestation 缺失/不匹配：409 SCOPE_PREREQUISITE_NOT_MET；
- claim 覆盖不完整、重复或映射冲突：422 SCOPE_NOT_COMPLETE；
- 结构、hash、offset 错误：400 VALIDATION_ERROR；
- 权限不足：统一不可见响应。

### API-21｜审核 AmendmentScope 并生成 ScopeReviewEvent

**请求**

POST /api/v1/document-relations/{relationId}/amendment-scope-reviews

请求体：
- scope_id；
- decision：approved / rejected；
- review_note_hash。

reviewer_principal_id、reviewed_at、两侧 inventory hash、attestation IDs、scope_manifest_hash 均由服务端从当前不可变对象绑定。reviewer 必须不同于目标 DocumentVersion.creator_principal_id；reviewer 可以等于 publisher，遵守 L-008。

**approved：**
- 服务端重新校验全部 scope_complete 条件、两侧 Attestation、inventory 与关系绑定、claim 唯一覆盖、EvidenceAnchor、无环/无冲突；
- 全部通过才创建 decision=approved 的不可变 ScopeReviewEvent，并将 scope_validation_status=validated、scope_complete=true；
- 任一条件未满足，返回 409 SCOPE_NOT_COMPLETE，不创建 approved ScopeReviewEvent，不允许客户端强制置 true。

**rejected：**
- 创建 decision=rejected 的不可变 ScopeReviewEvent；
- scope_validation_status=rejected、scope_complete=false；
- 相关 claim lineage/topic 保持 fail closed。

该操作改变 SourceMappingManifest.amendment_scope_refs 中的 scope_review_event_id / scope_validation_status，必须同一权威事务更新全部相关 LogicalDocument 的 source_mapping_version/hash。

**成功响应**

201 CREATED，返回 scope_review_event_id、scope_id、decision、scope_validation_status、scope_complete、reviewer_principal_id、reviewed_at。

## 4. 跨接口事务和审计约束

- API-18 创建 ClaimInventory，不改变 SourceMappingManifest 投影时不递增 source_mapping_version。
- API-19 创建被 manifest 纳入的 ClaimInventoryAttestation，必须更新所属 LogicalDocument 的版本/hash。
- API-20 创建 AmendmentScope 引用，必须更新 source/target LogicalDocument 的版本/hash。
- API-21 创建 ScopeReviewEvent 引用和 validation status，必须更新 source/target LogicalDocument 的版本/hash。
- API-19～API-21 涉及多个 LogicalDocument 时全部更新与主题失效全成全败。
- 四个 API 均是独立请求、独立 IdempotencyRecord/Attempt、独立业务事务；不得跨请求持有数据库锁。
- 每个完成 attempt 恰有一条 outcome AuditEvent；PublicationEvent 不适用于这些审核操作。
- 本补丁只定义逻辑请求/响应和事务边界，不定义 SQL、DDL、物理表、隔离级别或实现库。

## 5. 边界

API-18～API-21 仍为候选接口，未实现、未调用、未测试。它们不授权 P01-04、P01-03 或 P02，也不修改正式 OA。
