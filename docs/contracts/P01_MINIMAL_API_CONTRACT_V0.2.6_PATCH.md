# P01-02｜最小 API 契约 V0.2.6 修订补丁

- 修订基线：P01-02 V0.2.5 Candidate，固定 HEAD：3dc4037cf495dbc4b2158f8dcfeb621d0a8b8e40。
- 状态：候选 API 契约；未实现；待第八轮 03 独立复审。
- 适用范围：独立 OA Knowledge Lab。
- 本补丁覆盖 V0.2.5 API-18～API-21 的版本/审核生命周期、权限矩阵和 API 根路径；其余接口契约继续有效。

## 1. 唯一 API 根路径（R07-P2-06）

1. OA Knowledge Lab 的唯一 API 根路径为 /api/lab/v1。
2. API-01～API-21 的所有接口均必须使用该根路径；历史 API 清单中未带根路径的相对路径，统一在前面添加 /api/lab/v1。
3. V0.2.5 中出现的 /api/v1/... 路径全部由本条覆盖；不得同时暴露 /api/v1 与 /api/lab/v1 两套别名。
4. 不提供自动重定向或兼容别名；错误根路径返回 404。正式 OA 工程与 Lab API 命名空间隔离。

API-18～API-21 最终路径：

| ID | Method | 唯一路径 |
|---|---|---|
| API-18 | POST | /api/lab/v1/document-versions/{documentVersionId}/claim-inventories |
| API-19 | POST | /api/lab/v1/claim-inventories/{inventoryId}/attestations |
| API-20 | POST | /api/lab/v1/document-relations/{relationId}/amendment-scopes |
| API-21 | POST | /api/lab/v1/document-relations/{relationId}/amendment-scope-reviews |

## 2. API-18～API-21 权限矩阵（R07-P2-05）

### 2.1 通用权限原则

- Principal 必须由服务端认证上下文解析；请求体、URL 参数和自定义 Header 均不得覆盖 principal、role、department、tenant 或 access_scope。
- 所有权限默认拒绝。授权必须是针对 Lab 资源的服务端有效 capability grant；不得仅因 principal 具有 admin 管理角色就自动授予正文读取权或下列业务操作权。
- 所有涉及正文、claim、evidence 或 inventory 内容的操作，必须同时满足 lab:document:read-content 对相应 DocumentVersion 的授权。
- 对象不存在或调用者无权看到对象时，使用 404 NOT_FOUND_OR_NOT_VISIBLE，避免资源枚举；对象可见但缺少操作 capability 时返回 403 ACCESS_DENIED。
- 权限判断、对象版本绑定和业务写入必须在同一权威事务保护范围内复核；不能先检查权限、后在未锁定状态下使用旧权限快照。
- API-18～API-21 的 actor 身份与时间均由服务端绑定。客户端提交 creator/reviewer/attestor/publisher、scope_complete、validation status 或服务端时间字段必须拒绝或忽略并记录安全审计。

### 2.2 最小 capability 矩阵

| API | 必须具备的 capability | 资源范围与附加约束 |
|---|---|---|
| API-18 | lab:document:read-content + lab:claim-inventory:create | 对目标 DocumentVersion；inventory creator 由认证 principal 绑定 |
| API-19 | lab:document:read-content + lab:claim-inventory:attest | 对 Inventory 绑定的 DocumentVersion；reviewer 不同于 DocumentVersion creator 与 inventory creator |
| API-20 | lab:document:read-content + lab:amendment-scope:submit | 对 DocumentRelation 的 source/target 两侧版本及关系；提交者由服务端绑定 |
| API-21 | lab:document:read-content + lab:amendment-scope:review | 对关系两侧版本；reviewer 不同于目标 DocumentVersion creator；reviewer 可等于 publisher，遵守 L-008 |

capability 名称是 Lab 候选权限契约，不预设某个角色必然拥有这些权限。具体角色到 capability 的授权映射须在 P01-04 根据已批准的 Lab 权限模型落实；不得在本补丁中推断或授予角色。

## 3. API-18｜提交不可变 ClaimInventory

POST /api/lab/v1/document-versions/{documentVersionId}/claim-inventories

请求体只包含：
- schema_version；
- section_inventory；
- claims。

服务端读取不可变 DocumentVersion 的 canonical_text_sha256、normalization_version 和全部 SectionVersion；inventory_creator_principal_id 从认证 principal 绑定。服务端计算 inventory_manifest_hash。创建权限按 §2.2 校验。

成功响应 201：inventory_id、inventory_version、inventory_manifest_hash、document_version_id、inventory_creator_principal_id、immutable=true、attestation_version=0、current_attestation_id=null。

ClaimInventory 一经提交不可变；修订必须创建新 inventory 版本。API-18 创建尚未被 SourceMappingManifest 引用的清单，不因清单本体创建而递增 source_mapping_version。

## 4. API-19｜创建 ClaimInventoryAttestation（R07-P2-03）

POST /api/lab/v1/claim-inventories/{inventoryId}/attestations

请求体：
- expected_attestation_version：非负安全整数；
- result：complete / incomplete / rejected；
- review_note_hash。

处理规则：
1. 校验 lab:document:read-content 与 lab:claim-inventory:attest。
2. 锁定 ClaimInventory，核对 expected_attestation_version 与当前值；不匹配返回 409 ATTESTATION_VERSION_CONFLICT。
3. reviewer_principal_id、attested_at、inventory version/hash、inventory creator 均由服务端绑定。
4. reviewer 必须不同于 DocumentVersion.creator_principal_id 与 inventory_creator_principal_id；否则 403 REVIEWER_NOT_INDEPENDENT。reviewer 可等于 publisher，不改变 L-008。
5. 创建不可变 Attestation，并在同一事务将 ClaimInventory.attestation_version 加一、current_attestation_id 指向新事件。
6. 当前 Attestation 已被任何 AmendmentScope 版本引用时，禁止替换，返回 409 INVENTORY_ATTESTATION_PINNED；需创建新的 ClaimInventory 版本后重新审核。
7. 当前 Attestation 未被引用时，incomplete/rejected 可通过下一次 expected_attestation_version CAS 被新 Attestation 替代；历史事件不删除、不修改。
8. 被 SourceMappingManifest v3 纳入的当前 Attestation 引用变化，必须按主契约 §1 的规则更新相关 LogicalDocument source_mapping_version/hash 并执行主题失效门禁。

成功响应 201：attestation_id、inventory_id、inventory_version、inventory_manifest_hash、reviewer_principal_id、result、attested_at、attestation_version、current_attestation_id。

## 5. API-20｜提交 AmendmentScope 版本（R07-P2-04）

POST /api/lab/v1/document-relations/{relationId}/amendment-scopes

请求体：
- expected_scope_version：非负安全整数；无既有版本时为 0；
- source_inventory_id；
- target_inventory_id；
- source_inventory_attestation_id；
- target_inventory_attestation_id；
- entries。

处理规则：
1. 校验 lab:document:read-content 与 lab:amendment-scope:submit，且调用者对 relation 及 source/target 版本均有权。
2. 服务端根据 DocumentRelation 解析 source/target DocumentVersion，不接受客户端覆盖。
3. 锁定 DocumentRelation，核对 expected_scope_version 与 current_scope_version；不匹配返回 409 SCOPE_VERSION_CONFLICT。
4. 两侧 inventory 必须不可变且分别绑定关系的 source/target DocumentVersion。
5. 请求显式给出的两侧 Attestation ID 必须分别等于对应 Inventory.current_attestation_id，且 result=complete、inventory version/hash 一致；不得由服务端任意选择“最新 complete”。不满足返回 409 SCOPE_PREREQUISITE_NOT_MET。
6. 两侧 Attestation 一旦被本次 Scope 引用即 pinned；API-19 不得再替换其当前指针。
7. 服务端验证 claim 唯一覆盖、mapped/carried_forward 一对一、EvidenceAnchor、hash、offset、无 split/merge 和无冲突，生成 scope_manifest_hash。
8. 创建新的不可变 Scope 版本，scope_version=expected_scope_version+1；服务端推进 DocumentRelation.current_scope_version/current_scope_version_id。旧 Scope 和旧 ReviewEvent 保留为不可变历史。
9. 新版本替代旧版本后，旧版本不得再被 API-21 审核。新版本尚未获批前，当前关系 scope 为 unresolved，相关 topic fail closed。
10. Scope 指针、amendment_scope_refs、全部相关 LogicalDocument source_mapping_version/hash 和 affected TopicGeneration 失效必须同一事务全成全败；同一 LogicalDocument 只递增一次。

成功响应 201：scope_id、scope_version、scope_version_id、scope_manifest_hash、source/target inventory refs、两侧 attestation IDs、scope_complete=false、scope_validation_status=unresolved。

错误：
- 400 VALIDATION_ERROR：结构、hash、offset 或字段非法；
- 403 ACCESS_DENIED：对象可见但缺少操作 capability；
- 404 NOT_FOUND_OR_NOT_VISIBLE：对象不存在或不可见；
- 409 SCOPE_VERSION_CONFLICT：expected_scope_version 不匹配；
- 409 SCOPE_PREREQUISITE_NOT_MET：Inventory/Attestation 不匹配或非 complete；
- 422 SCOPE_NOT_COMPLETE：claim 覆盖不完整、重复或映射冲突。

## 6. API-21｜审核当前 AmendmentScope 版本（R07-P2-04）

POST /api/lab/v1/document-relations/{relationId}/amendment-scope-reviews

请求体：
- scope_version_id；
- expected_scope_version；
- decision：approved / rejected；
- review_note_hash。

处理规则：
1. 校验 lab:document:read-content 与 lab:amendment-scope:review。
2. reviewer_principal_id、reviewed_at、两侧 inventory hash、attestation IDs、scope_manifest_hash 均由服务端绑定。
3. reviewer 必须不同于目标 DocumentVersion.creator_principal_id；reviewer 可以等于 publisher，遵守 L-008。
4. 锁定 DocumentRelation 和 Scope 版本，核对 scope_version_id=current_scope_version_id、expected_scope_version=current_scope_version、该版本尚无 ScopeReviewEvent。
5. 旧版本已被替代：409 SCOPE_VERSION_STALE。当前版本已审核：409 SCOPE_ALREADY_REVIEWED。
6. approved：服务端重新验证完整 scope、两侧 current/pinned Attestation、claim 唯一覆盖、EvidenceAnchor、无环/无冲突；全部通过才创建唯一 approved ScopeReviewEvent，并派生 scope_validation_status=validated、scope_complete=true。不完整返回 409 SCOPE_NOT_COMPLETE，不创建事件。
7. rejected：创建唯一 rejected ScopeReviewEvent，并派生 scope_validation_status=rejected、scope_complete=false。
8. 每个 scope_version_id 最多一条终态 ScopeReviewEvent。并发请求由关系/Scope 锁与唯一约束串行化；第一个成功提交者决定终态，后续请求返回 409，不得 last-write-wins。
9. ReviewEvent、current review pointer、Scope 派生状态、SourceMappingManifest 更新和受影响 TopicGeneration 失效同一事务全成全败。

成功响应 201：scope_review_event_id、scope_id、scope_version_id、decision、scope_validation_status、scope_complete、reviewer_principal_id、reviewed_at。

## 7. 幂等、事务与错误码补充

API-18～API-21 均为写 API，必须使用 Idempotency-Key，并遵守统一的 Record→Attempt→Guard→业务实体锁序。每个 API 请求独立业务事务，不跨请求持有数据库锁。

| HTTP | code | 语义 |
|---|---|---|
| 403 | REVIEWER_NOT_INDEPENDENT | API-19 reviewer 与任一要求独立的 creator 相同 |
| 409 | ATTESTATION_VERSION_CONFLICT | API-19 expected_attestation_version 过期 |
| 409 | INVENTORY_ATTESTATION_PINNED | 已被 Scope 引用的 Attestation 不得替换 |
| 409 | SCOPE_VERSION_CONFLICT | API-20 expected_scope_version 过期 |
| 409 | SCOPE_VERSION_STALE | API-21 请求审核的版本已被替代 |
| 409 | SCOPE_ALREADY_REVIEWED | 当前 Scope 版本已有终态审核事件 |
| 409 | SOURCE_SNAPSHOT_STALE | API-07 的来源输入快照已过期 |



## 8. API-18～API-21 的全局锁序补充

各 API 的步骤描述不得被解释为跳过统一锁序。凡需更新 SourceMappingManifest 或 affected TopicGeneration，必须先发现并锁定完整的相关 Guard 集合，再按主契约 V0.2.6 §3 顺序执行：

1. 相关 PolicyGuard / PrincipalMappingGuard；
2. 所有 source/target LogicalDocument 根记录，按 stable ID 全序；
3. DocumentVersion；
4. DocumentRelation（适用时）；
5. ClaimInventory；
6. ClaimInventoryAttestation；
7. AmendmentScope；
8. ScopeReviewEvent；
9. WikiBuild / BuildSourceSnapshot / BuildSourceRef（适用时）；
10. TopicGeneration；
11. 事务末尾追加 PublicationEvent / AuditEvent。

API-19 的 Attestation pin 检查通过 ClaimInventory 锁串行化；任何 API-20 在创建 Scope 引用前必须先取得相同 Inventory 锁。API-19 不得在持有 Inventory 锁后反向申请 DocumentRelation 锁。

API-20 的 Scope 版本 CAS、API-21 的审核 CAS 与来源 manifest 更新必须在同一事务中完成。若 API-20 与 API-21 竞争，先取得完整前置锁并成功提交的一方决定 current_scope_version；后到方按 SCOPE_VERSION_CONFLICT 或 SCOPE_VERSION_STALE 失败，不得反向补锁或覆盖。


## 9. API-04 / API-07 的双输入快照与 TopicMappingManifest

1. API-04 创建候选 Build 时，服务端必须在完整 Guard/LogicalDocument 锁保护下读取目标 topic 的 TopicMappingManifest v1 与该映射集合内所有来源的 SourceMappingManifest v3。
2. BuildSourceSnapshot v3 必须同时捕获 topic_mapping_snapshot（topic_key、topic_mapping_version、topic_mapping_hash）和每个来源的 source_mapping_version/hash；sources 必须与 TopicMappingManifest 当前有效映射成员完全对应。
3. API-04 创建 BuildSourceSnapshot/BuildSourceRef 不改变 source_mapping_version/hash 或 topic_mapping_version/hash。
4. 任一授权的 SourceTopicMapping 成员新增、删除或绑定变化，必须在同一权威事务递增该 topic 的 topic_mapping_version、重算 topic_mapping_hash，并通过 BuildSourceRef 按 topic_key 完整枚举、标记该 topic 的候选 Build stale、清空 active_build_id、使 TopicGeneration unavailable。集合不完整时 fail closed。
5. API-07 发布前除校验所有 source_mapping_version/hash 外，必须校验 TopicMappingManifest 的 topic_mapping_version/hash。映射快照不一致返回 409 TOPIC_MAPPING_SNAPSHOT_STALE。
6. API-07 发布成功只写 WikiContribution、TopicGeneration、active_build_id、PublicationEvent，不改变两类输入 manifest 的版本/hash。
7. Build lifecycle 状态和发布输出不得被重新加入 SourceMappingManifest 或 TopicMappingManifest 的 JCS 输入。
