# P01-02｜最小 API 契约 V0.2.7 修订补丁

- 修订基线：P01-02 V0.2.6 Candidate，固定 HEAD：f4dac0fcc468bba421950aad1dec035dadaf7af0。
- 分支：docs/p01-02-contract-v09。
- 状态：V0.2.7 候选 API 契约；未实现；待第九轮 03 独立复审。
- 适用范围：独立 OA Knowledge Lab。
- 本补丁以 V0.2.6 API 契约为直接上游；V0.2.7 §10～§16 对 API-01～API-21 的权限、API-04/TopicMapping 并发、API-18～API-21 Inventory/Scope 生命周期及相关错误语义作规范性覆盖。未被明确覆盖的 V0.2.6 及更早接口规则继续有效。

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

各 API 的步骤描述不得被解释为跳过统一锁序。写 API 先锁 IdempotencyRecord→IdempotencyAttempt，再按主契约 V0.2.7 §3 的三元键顺序锁定：

1. PolicyGuard / PrincipalMappingGuard；
2. 所有 source/target LogicalDocument 根记录，按 stable ID 全序；
3. DocumentVersion；
4. DocumentRelation（适用时）；
5. AccessScopeBinding / ACLVersion / PolicyVersion / PolicyDefinition；
6. DocumentReview / ClaimInventory / ClaimInventoryAttestation / AmendmentScope / ScopeReviewEvent；
7. WikiBuild；
8. TopicMappingManifest（lock layer 85，stable ID=topic_key）；
9. WikiContribution / BuildSourceSnapshot / BuildSourceSnapshotEntry / SourceTopicMapping / PrincipalMappingDependency / BuildSourceRef，按 entity_type_rank 与 stable ID 全序；
10. TopicGeneration；
11. SearchIndexGeneration；
12. 事务末尾追加 PublicationEvent / AuditEvent。

API-19 必须先锁 DocumentVersion 和所有受影响 DocumentRelation，再锁 ClaimInventory/Attestation；API-20 创建 Scope 引用前必须先取得两侧 DocumentVersion/DocumentRelation 与 Inventory 锁。API-19 不得在持有 Inventory 锁后反向申请 DocumentRelation 锁。

API-04/API-07/TopicMapping 更新必须在相关 WikiBuild 锁后、TopicMappingManifest 根锁之后，按顺序处理 Snapshot、SourceTopicMapping 和 BuildSourceRef。闭包变化整体回滚，从第一层重取锁；不得后补低序锁。

## 9. API-04 / API-07 的双输入快照与 TopicMappingManifest

1. API-04 创建候选 Build 时，服务端必须在完整 Guard/LogicalDocument 锁保护下读取目标 topic 的 TopicMappingManifest v1 与该映射集合内所有来源的 SourceMappingManifest v3。
2. BuildSourceSnapshot v3 必须同时捕获 topic_mapping_snapshot（topic_key、topic_mapping_version、topic_mapping_hash）和每个来源的 source_mapping_version/hash；sources 必须与 TopicMappingManifest 当前有效映射成员完全对应。
3. API-04 创建 BuildSourceSnapshot/BuildSourceRef 不改变 source_mapping_version/hash 或 topic_mapping_version/hash。
4. 任一授权的 SourceTopicMapping 成员新增、删除或绑定变化，必须在同一权威事务递增该 topic 的 topic_mapping_version、重算 topic_mapping_hash；受影响 Build 以不可变 BuildSourceSnapshot 按 topic_key 完整枚举，BuildSourceRef 仅作加速索引并与 Snapshot 双向核对。全部相关 WikiBuild 锁定后，才可取得 TopicMappingManifest 根锁；若锁后发现 Build 集合扩大/缩小或存在未锁 WikiBuild，整体回滚并从第一层重试。集合不完整时 fail closed。
5. API-07 发布前除校验所有 source_mapping_version/hash 外，必须校验 TopicMappingManifest 的 topic_mapping_version/hash。映射快照不一致返回 409 TOPIC_MAPPING_SNAPSHOT_STALE。
6. API-07 发布成功只写 WikiContribution、TopicGeneration、active_build_id、PublicationEvent，不改变两类输入 manifest 的版本/hash。
7. Build lifecycle 状态和发布输出不得被重新加入 SourceMappingManifest 或 TopicMappingManifest 的 JCS 输入。


---

# V0.2.7 规范性覆盖条款（R08-P1-01 / R08-P2-01～06）

本节对本文件中 API-01～API-21 的权限、API-04 并发、API-18～API-21 Inventory/Scope 规则作规范性补充。若本文件前文与本节冲突，以本节为准；不改变 L-007、L-008 或正式 OA 决策。

## 10. API-01～API-21 完整 capability 权限矩阵（R08-P2-06）

### 10.1 通用权限原则

- Principal 必须由服务端认证上下文解析；请求体、URL 参数和自定义 Header 均不得覆盖 principal、role、department、tenant 或 access_scope。
- 所有权限默认拒绝。授权必须由服务端当前 PolicyVersion/PolicyDefinition、AccessScopeBinding/PolicyBinding 和 PrincipalMappingDomain 映射共同推导；不存在独立可变 CapabilityGrant 权威表。
- 同一 role 维度多个允许值 OR；同一 department 维度多个允许值 OR；role 维度结果与 department 维度结果 AND，严格遵守 L-007 D-03。
- metadata_visibility 与 body_visibility 分离。空 allow set 表示 DENY；只有显式 UNRESTRICTED mode 才表示该维度不限制。admin 管理角色不自动获得正文读取权。
- 读取正文、claim、evidence、inventory 内容的接口必须同时具备 lab:document:read-content 和对应操作 capability。仅读取元数据的接口不得因 metadata capability 推导正文读取权。
- 对象不存在或调用者无权看到对象时，使用 404 NOT_FOUND_OR_NOT_VISIBLE；对象可见但缺少操作 capability 时返回 403 ACCESS_DENIED。
- 权限判断、对象版本绑定和业务写入必须在同一权威事务保护范围内复核；不能先检查权限、后在未锁定状态下使用旧权限快照。
- PolicyDefinition/PolicyVersion 变化取得相关 PolicyGuard 排他保护；Principal/role/department 映射变化取得 PrincipalMappingGuard 排他保护。请求读取权限时取得对应共享保护。撤销与执行请求由 Guard 串行化。
- CapabilityDecision 是只读授权判定结果，必须绑定 principal、resource、capability、policy version/hash 和 principal mapping version/hash；不得接受客户端提交或覆盖。

### 10.2 API-01～API-21 操作权限登记

| API | 操作 | 必需操作 capability | 额外读取要求 | 说明 |
|---|---|---|---|---|
| API-01 | 导入 Raw 文档版本 | lab:document:import | 无；导入请求体不是对既有正文的读取授权 | 不自动发布 |
| API-02 | 创建新 DocumentVersion | lab:document:version:create | 若读取既有版本正文，另需 lab:document:read-content | 新版本不可覆盖旧版本 |
| API-03 | 撤回版本 | document_withdrawer | 仅必要元数据 | 继承既有 API-03 语义 |
| API-04 | 创建候选 Wiki Build | lab:wiki:build | 对完整来源集合逐一具备 lab:document:read-content | 不得裁剪服务端来源集合 |
| API-05 | 校验候选 Build | lab:wiki:validate | 对 Snapshot 全部来源具备 lab:document:read-content | 不可只校验局部来源 |
| API-06 | 审核 Wiki Build | lab:wiki:review | 对候选全部来源具备 lab:document:read-content | 审核人/结果由服务端绑定 |
| API-07 | 发布 Wiki Build | lab:wiki:publish | 对 Snapshot 全部来源具备 lab:document:read-content | 双输入快照和 generation 门禁 |
| API-08 | Search | lab:search:execute | 每个实际返回的正文候选必须通过 lab:document:read-content | 不得先检索受限正文再仅靠 prompt 过滤 |
| API-09 | Evidence Detail | lab:evidence:read | lab:document:read-content | 重新验证权限、hash、offset、generation |
| API-10 | QA | lab:qa:execute | lab:document:read-content | 生成层获批后才启用 |
| API-11 | 创建 ExperimentRun | lab:experiment:run:create | 仅实验元数据 | 不允许导入 Gold |
| API-12 | 记录 QueryRun | lab:experiment:query:record | 仅允许的 query/input ref 和实验元数据 | 不写入受限正文/Gold |
| API-13 | 查询 ExperimentRun | lab:experiment:run:read | 仅授权元数据和脱敏结果 | 不暴露正式测试题/Gold |
| API-14 | 文档元数据列表 | lab:document:read-metadata | 仅元数据 | 不推导正文读取权 |
| API-15 | 审核 Raw DocumentVersion | document_reviewer | lab:document:read-content | reviewer != creator |
| API-16 | 发布 Raw DocumentVersion | document_publisher | lab:document:read-content | publisher != creator |
| API-17 | 历史时点专项检索 | evaluator | lab:document:read-content，且受 approvedScenarioId 范围约束 | 仅受控 evaluator |
| API-18 | 创建 ClaimInventory | lab:claim-inventory:create | lab:document:read-content | 绑定不可变 DocumentVersion |
| API-19 | Attest ClaimInventory | lab:claim-inventory:attest | lab:document:read-content | reviewer 独立性与 current Inventory CAS |
| API-20 | 提交 AmendmentScope | lab:amendment-scope:submit | lab:document:read-content | 两侧当前 Inventory/Attestation |
| API-21 | 审核 AmendmentScope | lab:amendment-scope:review | lab:document:read-content | 当前 Scope 版本 CAS |

以上 operation capability 是 Lab 权限契约标识，不表示任何角色已获授权。角色到 capability 的实际映射须由 P01-04 根据 L-007 D-02/D-03 和批准的 Lab AccessScope Matrix 形成候选，再由负责人批准；本补丁不推断或授予角色。API-15/16 继续遵守 L-008：reviewer != creator、publisher != creator；reviewer 可以等于 publisher。

## 11. API-04 与 TopicMapping 更新的确定性并发协议（R08-P2-01/02）

API-04 和任何 SourceTopicMapping 新增、删除、重绑、版本更新路径必须遵循以下统一规则：

1. **Tentative discovery**：无锁阶段只收集候选 TopicMappingManifest 版本/hash、完整成员元组集合（mapping_id、mapping_version、logical_document_id、document_version_id）、来源 Guard/实体闭包，以及按不可变 BuildSourceSnapshot 枚举的相关 WikiBuild 集合；该结果仅用于规划锁集合，不是权威状态。
2. **先锁前置闭包**：按全局锁序一次性取得全部相关 PolicyGuard/PrincipalMappingGuard、LogicalDocument、DocumentVersion、DocumentRelation、权限/审核/Inventory/Scope 实体和 WikiBuild 锁；随后才取得 TopicMappingManifest（lock layer 85）根锁。不得先锁根记录再补取 layer 80 或更早的锁。
3. **根锁后 current-read**：取得 TopicMappingManifest 根锁后，重新读取当前 topic_mapping_version/hash 和完整 source_topic_mappings 成员元组集合，并重新枚举不可变 BuildSourceSnapshot 对应的 Build 集合。
4. **API-04 发现结果失效时整体重启**：若当前 manifest version/hash、任一成员元组（包括 mapping_id/mapping_version，即使 LogicalDocument/DocumentVersion 集合没有变化）或所需来源实体闭包与 tentative discovery 不一致，必须整体回滚、释放全部锁，从第一层重新发现并取得完整锁集合；禁止只按旧映射继续，也禁止在当前事务补锁。重启后只能使用根锁下确认的当前完整成员集合构建 Snapshot。
5. **空来源拒绝**：TopicMappingManifest 当前有效成员集合为空时，API-04 返回 409 TOPIC_HAS_NO_SOURCES；不得创建 WikiBuild、BuildSourceSnapshot、BuildSourceRef 或 PublicationEvent。空 Manifest 可以存在，首条映射通过正常映射变更事务加入。
6. **映射更新的 Build 锁闭包**：映射更新事务锁定 TopicMappingManifest 根记录后，以不可变 BuildSourceSnapshot 按 topic_key 完整枚举相关 Build，并与 BuildSourceRef 反向集合双向核对。若 Snapshot 枚举出的 Build 集合与本事务已锁定的 WikiBuild 集合扩大或缩小（包括 API-04 在等待根锁期间新提交的 Build），必须整体回滚，从第一层重新发现并锁定完整集合；禁止持有 layer 85 根锁后补取 layer 80 WikiBuild 锁。Snapshot/Ref 缺失、重复、额外或错绑时返回 409 BUILD_SOURCE_REF_INTEGRITY_FAILURE 并整体回滚。
7. **Snapshot/Ref 一一对应**：API-04 创建 Snapshot 后，sources 与 TopicMappingManifest 当前成员按 mapping_id 一一对应；BuildSourceRef 按相同 mapping_id 一一对应。每项 mapping_id/mapping_version/logical_document_id/document_version_id 必须相等，source_entry_key=mapping_id。
8. **API-07 双输入发布门禁**：API-07 发布前同时验证所有 SourceMappingManifest、TopicMappingManifest 和 TopicGeneration CAS；任一输入过期均拒绝，不创建 PublicationEvent、不更新 active_build_id。
9. **映射变更原子失效**：映射成员变更、topic_mapping_version/hash 更新、全部受影响候选 Build stale、active_build_id 清空和 TopicGeneration unavailable 必须同一权威事务全成全败；闭包不完整时 fail closed。

错误语义：
- 409 TOPIC_HAS_NO_SOURCES：topic 没有有效映射成员；
- 409 TOPIC_MAPPING_SET_MISMATCH：客户端期望集合与服务端权威集合不一致；
- 409 TOPIC_MAPPING_SNAPSHOT_STALE：Build 捕获的 TopicMappingManifest 已过期；
- 409 BUILD_SOURCE_REF_INTEGRITY_FAILURE：Snapshot/Ref 反向索引缺失、重复、额外或错绑。

## 12. API-18｜候选 Inventory 版本分配（覆盖本文件原 API-18）

API-18 请求体增加 expected_inventory_sequence，初始为 0。

1. 业务事务按统一锁序锁定 DocumentVersion 后，CAS 检查 expected_inventory_sequence。
2. 匹配时创建不可变 ClaimInventory，inventory_version=expected_inventory_sequence+1，并推进 DocumentVersion.inventory_sequence。
3. API-18 仅创建候选 Inventory，不推进 DocumentVersion.current_inventory_id/current_inventory_version。
4. 候选 Inventory 未经 API-19 complete Attestation 提升为 current 前，不能被 API-20 引用，也不进入当前 SourceMappingManifest 投影。
5. CAS 失败返回 409 INVENTORY_SEQUENCE_CONFLICT；不创建 Inventory、不更新指针。

## 13. API-19｜Attestation 与当前 Inventory 双 CAS（覆盖本文件原 API-19）

API-19 请求体必须包含 expected_attestation_version 与 expected_current_inventory_version。

1. 先锁所属 DocumentVersion，再锁该版本涉及的全部 DocumentRelation（按 relation_id 全序），之后才锁 ClaimInventory/Attestation；禁止先锁 Inventory 后反向申请 DocumentRelation。
2. 锁后检查 expected_current_inventory_version 与 DocumentVersion.current_inventory_version；不匹配返回 409 CURRENT_INVENTORY_VERSION_CONFLICT，不创建 Attestation。
3. 已经是 DocumentVersion.current_inventory_id 的 Inventory 不允许再创建替代 Attestation，返回 409 CURRENT_INVENTORY_IMMUTABLE；需要修订必须通过 API-18 创建新 Inventory。
4. 检查 expected_attestation_version 与 ClaimInventory.attestation_version；不匹配返回 409 ATTESTATION_VERSION_CONFLICT。
5. result=incomplete/rejected：只对非 current 候选 Inventory 创建不可变 Attestation，推进该候选的 attestation_version/current_attestation_id；不推进 DocumentVersion.current_inventory_id/current_inventory_version，不更新当前来源 Manifest。
6. result=complete：候选 inventory_version 必须等于 DocumentVersion.inventory_sequence 且大于 current_inventory_version；否则返回 409 INVENTORY_VERSION_STALE，且不创建 Attestation。满足后在同一事务创建不可变 complete Attestation、推进候选 current_attestation_id，并提升 DocumentVersion.current_inventory_id/current_inventory_version。
7. 新 current Inventory 替代旧版本时，所有引用旧 Inventory 的当前 AmendmentScope 必须失效：DocumentRelation.current_scope_version_id 置 null、current_scope_version 计数保留；relations 与 amendment_scope_refs 两侧投影同步置 unresolved。旧 Scope/ReviewEvent 保留不可变历史。
8. SourceMappingManifest 的 claim_inventory_attestations 当前投影只包含 DocumentVersion.current_inventory_id 对应 Inventory 的 current_attestation_id；非 current 候选及历史 Attestation 不进入当前投影。
9. current Inventory 指针、当前 Attestation 投影、所有相关 LogicalDocument source_mapping_version/hash、完整受影响 Build/topic 失效和 TopicGeneration 失效必须同一权威事务全成全败。任一更新失败整体回滚。

## 14. API-20/API-21｜relations 与 amendment_scope_refs 原子同步（覆盖本文件原 API-20/API-21 对应状态投影）

首次尚无 AmendmentScope 时，relations.validation_status=unresolved、scope_manifest_hash=null；amendment_scope_refs 数组中不存在该 relation 的成员，该缺项明确表示 null 投影。API-20 首次创建 Scope 时，必须在同一事务首次创建对应 amendment_scope_refs 成员。

API-20 创建新 Scope 版本时，在同一权威事务：
- 推进 DocumentRelation.current_scope_version/current_scope_version_id；
- 更新 relations.validation_status=unresolved、scope_manifest_hash=新 Scope hash；
- 创建或更新 amendment_scope_refs 成员，设置 scope_validation_status=unresolved、scope_manifest_hash=同一 hash、scope_review_event_id=null；
- 更新所有相关 LogicalDocument source_mapping_version/hash；
- 失效受影响 TopicGeneration。

API-21 approved/rejected 时，在同一权威事务同步：
- relations.validation_status 与 amendment_scope_refs.scope_validation_status；
- relations.scope_manifest_hash 与 amendment_scope_refs.scope_manifest_hash；
- amendment_scope_refs.scope_review_event_id；
- ScopeReviewEvent 唯一终态、current review pointer、SourceMappingManifest 和 TopicGeneration 失效。

必须满足已存在 Scope 引用时 relation_id、scope hash、validation status 双投影完全一致。任一侧写入失败，整个事务回滚。若当前 Inventory 被替代，旧 Scope 指针清空且两侧均置 unresolved；旧 Scope 本体不可修改，旧 ReviewEvent 保留历史。

## 15. 权限撤销与 API 执行的事务语义（R08-P2-06）

API-01～API-21 的权限决策必须使用 §10 的 operation capability matrix，并从当前 PolicyVersion/PolicyDefinition、AccessScopeBinding/PolicyBinding 和 PrincipalMappingDomain 计算。所有角色映射均由 P01-04 提出候选并经负责人批准；本契约不预设任何角色默认获权。

权限读取取得 PolicyGuard/PrincipalMappingGuard 共享保护；权限新增/撤销取得对应排他保护。策略或身份映射变更必须在保护下重新枚举完整受影响 LogicalDocument，更新 version/hash 并失效所有受影响 TopicGeneration。请求在同一权威事务中完成权限复核与业务写入；撤销先提交后，任何新请求均不得使用旧授权快照。

## 16. 新增错误语义

| HTTP | code | 语义 |
|---|---|---|
| 409 | TOPIC_HAS_NO_SOURCES | 空来源主题不得创建 Build |
| 409 | TOPIC_MAPPING_SET_MISMATCH | 客户端期望映射集合与服务端权威集合不一致 |
| 409 | BUILD_SOURCE_REF_INTEGRITY_FAILURE | Snapshot 与 Ref 双向集合不一致 |
| 409 | INVENTORY_SEQUENCE_CONFLICT | API-18 候选 Inventory 序号 CAS 失败 |
| 409 | CURRENT_INVENTORY_VERSION_CONFLICT | API-19 当前 Inventory 指针 CAS 失败 |
| 409 | CURRENT_INVENTORY_IMMUTABLE | 不允许替换已选 current Inventory 的 Attestation |
| 409 | INVENTORY_VERSION_STALE | 较旧或非最新候选 Inventory 不得成为 current |
| 409 | TOPIC_MAPPING_SNAPSHOT_STALE | Build 捕获的 TopicMappingManifest 版本/hash 已过期 |
