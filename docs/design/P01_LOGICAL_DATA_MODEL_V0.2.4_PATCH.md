# P01-02｜逻辑数据模型 V0.2.4 修订补丁

- 修订基线：`c1da680df2dcc1ef4fd5b7aee6122b2744aefb9b`
- 状态：候选逻辑模型；与 V0.2、V0.2.1、V0.2.2、V0.2.3 补丁合并阅读；非 DDL、未实施。
- 适用：独立 OA Knowledge Lab；不映射正式 OA 九张核心表。

## 1. PolicyGuard 与 AccessScope 关联（P1-09）

### PolicyGuard

| 属性 | 语义 |
|---|---|
| policy_domain_key | 稳定、不可变的策略域身份；作为 guard key |
| policy_version | 策略域当前单调递增版本 |
| policy_hash | 当前策略定义规范化 hash |
| updated_at | 服务端更新时间 |

每个 AccessScope 必须归属于一个不可变 `policy_domain_key`。同一策略域的所有 AccessScope 关联写入与策略定义变更共用一个 PolicyGuard。

### AccessScopeBinding（逻辑关系）

| 属性 | 语义 |
|---|---|
| binding_id | 稳定绑定身份 |
| logical_document_id | 关联的 LogicalDocument |
| access_scope_id | 被绑定 AccessScope |
| policy_domain_key | 对应 PolicyGuard 身份 |
| binding_version | 绑定关系版本 |
| status | active / removed |
| created_at / changed_at | 服务端时间 |

任何绑定新增、删除、变更均须先取得对应 PolicyGuard 共享保护，再取得涉及 LogicalDocument guard；策略定义修改须取得排他保护并枚举完整绑定集合。不得存在未受 PolicyGuard 保护的 AccessScope 关联写路径。

## 2. PrincipalMappingGuard 与 Guard 排序（P2-10）

| 实体 | 稳定键 | 用途 |
|---|---|---|
| PolicyGuard | policy_domain_key | AccessScope 策略定义及关联范围 |
| PrincipalMappingGuard | principal_mapping_domain_key | Principal / role / department 映射 |

多个 Guard 的全序为 `(guard_type_rank, guard_key UTF-8 bytes)`，其中 PolicyGuard rank=10、PrincipalMappingGuard rank=20；两类 domain key 均稳定且不可变。任何写事务若读取身份映射计算权限快照须取得 PrincipalMappingGuard 共享保护，修改身份映射须取得排他保护并枚举/失效完整受影响 LogicalDocument。`principal_mapping_snapshots` 是每个 LogicalDocument 对身份映射域的权威依赖登记，并须维护可按 domain key 反向枚举 LogicalDocument 的一致性索引/关系；反向关系与 source_mapping_version/hash 必须同事务维护。无法证明反向集合完整或两侧不一致时 fail closed。全部 Guard 必须在 LogicalDocument 根 guard 之前取得。一个事务涉及多个策略域/身份映射域时，先收集完整集合再按全序取得，不允许后补低序 Guard。

## 3. LogicalDocument 来源映射版本与哈希（P1-09/P2-16）

LogicalDocument 增加或明确：

| 属性 | 语义 |
|---|---|
| source_mapping_version | 来源关系、权限绑定、贡献与主题映射的单调递增版本 |
| source_mapping_hash | `source-mapping-manifest-jcs-v2` 的 SHA-256 |
| guard_identity | 对应稳定 LogicalDocument 根记录 |

以下任一关系新增、删除、变更或可用性变化，必须在同一权威事务递增相关 LogicalDocument 的 `source_mapping_version`：

- DocumentVersion / DocumentRelation；
- AccessScopeBinding、ACL、Policy 关联；
- DocumentReview、ClaimInventory、AmendmentScope；
- WikiContribution、BuildSourceSnapshot；
- SourceTopicMapping；
- Principal/role/department 映射变化且影响该 LogicalDocument 的有效权限范围；
- 来源发布、撤回、失效或影响其作为 Build 输入资格的状态。

`source_mapping_hash` 的字段集合与排除项以主技术契约 V0.2.4 §3 为准；manifest 同时记录 `principal_mapping_snapshots` 的 domain key、mapping version/hash。它可引用 BuildSourceSnapshot 的稳定身份和依赖关系，但不得包含 `snapshot_entry_hash` 或 `build_source_snapshot_hash`，从而避免循环依赖。

## 4. BuildSourceSnapshot 规范化实体（P2-16）

### BuildSourceSnapshot

| 属性 | 语义 |
|---|---|
| build_id | 所属不可变 WikiBuild |
| schema_version | 固定 `build-source-snapshot-jcs-v2` |
| topic_key | 规范 topic key |
| source_mapping_snapshots | 每项仅含 logical_document_id（非空 string）、source_mapping_version（正安全整数）、source_mapping_hash（SHA-256）；按 logical_document_id 排序且唯一的对象数组 |
| build_source_snapshot_hash | 完整根 manifest 的 SHA-256 |

### BuildSourceSnapshotEntry

| 属性 | 语义 |
|---|---|
| source_entry_key | build 内稳定来源项键 |
| document_version_id / logical_document_id | 来源版本及逻辑文档 |
| raw_bytes_sha256 / canonical_text_sha256 | 原始字节与规范化文本 hash |
| normalization_version | 规范化算法版本 |
| captured_source_epoch | 构建捕获的来源代次 |
| access_scope_id / policy_version / policy_hash / acl_hash | 权限快照 |
| published_at / effective_from / valid_until_exclusive / withdrawal_event_at | 生命周期快照 |
| relation_scope_refs | 完整关系范围引用；每项仅含 relation_id、scope_manifest_hash，引用完整且已验证的关系范围清单；按二元组排序且 relation_id 不重复 |

BuildSourceSnapshotEntry 的 `source_entry_key` 在 build 内唯一；`captured_source_epoch` 为 0 至 2^53-1 的安全整数，`policy_version` 为正安全整数，所有内容/策略 hash 为 64 位小写 SHA-256；`published_at/effective_from` 必须为规范化 UTC Instant，`valid_until_exclusive` 可为空，构建时 `withdrawal_event_at` 必须为空。
| snapshot_entry_hash | 除自身外固定字段的 SHA-256 |

`snapshot_entry_hash` 先计算；根 `build_source_snapshot_hash` 再引用所有 entry hash 与 `source_mapping_snapshots`。所有字段、排序、时间和 JCS 规则遵守主技术契约 V0.2.4 §3。逻辑模型不定义物理表、SQL 类型或 DDL。

## 5. IdempotencyRecord 两阶段状态（P2-10/P2-13）

| 属性 | 语义 |
|---|---|
| principal_id / operation / idempotency_key | 唯一作用域 |
| request_hash | 请求语义 hash |
| status | processing / succeeded / retryable_failure / terminal_failure |
| attempt_id | 当前执行尝试的不可猜测标识 |
| attempt_count | 已领取尝试次数 |
| lease_expires_at | reservation 恢复租约 |
| result_ref | 成功时不可变结果引用 |
| failure_code | 失败状态码，不含受限正文 |
| created_at / updated_at | 服务端时间 |

控制事务只持久化 reservation；业务事务开始时首先锁定该 IdempotencyRecord，再取得任何业务 Guard。成功状态与业务副作用同一事务提交；失败状态在业务回滚后由独立短控制事务条件更新。租约、最大重试次数和具体恢复机制留待 P01-04。

## 6. QueryInputReference / QueryRun（P2-12）

`QueryInputReference` 字段：

- `query_input_ref_id`
- `input_domain`：shared_development_dataset / restricted_external_vault
- `dataset_release_id`、`question_id`、`question_version_id`（开发集引用）
- `external_opaque_ref`（受限输入引用；不可为 bearer URL/token）
- `payload_sha256`：仅为 JSON 解码后的 query 字符串 UTF-8 bytes SHA-256
- `query_canonicalization_version`：`exact-utf8-v1`
- `access_policy_ref`
- `created_at`

`QueryRun` 增加/明确：

- `query_input_ref_id`
- `query_canonicalization_version`
- `resolved_payload_sha256`
- `query_hash`（必须等于 resolved payload hash）
- `replayability`：replayable / restricted / not_replayable / unavailable
- `dereference_result`、`dereferenced_at`

HTTP JSON 请求体 hash 不等于 query hash，也不作为 `payload_sha256`。受限外部存储的地点、供应商、访问 evaluator、保管责任人和密钥管理未获批准，继续 Deferred。

## 7. ClaimInventory 与 AmendmentScope 完整范围证明（P2-17）

### ClaimInventory

`claim-inventory-jcs-v1` 根对象固定包含 `schema_version`、`inventory_id`、`inventory_version`、`document_version_id`、`canonical_text_sha256`、`normalization_version`、`section_inventory`、`claims`、`section_count`、`claim_count`。inventory_version 为正安全整数，section_count/claim_count 为非负安全整数，所有 hash 为 64 位小写 SHA-256。

- `section_inventory` 每项：`section_version_id`、`canonical_text_sha256`、`start_cp`、`end_cp`、`claim_count`；必须列出全部 SectionVersion，无 claim 的 section 也以 `claim_count=0` 表示；按 `section_version_id` UTF-8 字节序升序排列且不得重复。根 `section_count`/`claim_count` 必须分别等于 section_inventory/claims 数组长度；每个 section 的 claim_count 必须等于该 section 实际 claims 数。
- `claims` 每项：`section_version_id`、`claim_key`、`start_cp`、`end_cp`、`claim_text_sha256`、`evidence_anchor_id`；offset 为非负安全整数，按 `(section_version_id, claim_key)` UTF-8 字节序排序；必须引用已列入 section_inventory 的 section_version_id，且 claim 区间须落在对应 section 区间内。
- `inventory_manifest_hash` 对上述根对象按 RFC 8785 JCS + UTF-8 无 BOM 计算；hash 不包含自身。
- inventory 由受控维护者逐项对照原文确认，不得直接将模型抽取结果视为完整清单；一经用于关系审核即不可变。

### ClaimInventoryAttestation

独立不可变事件，固定字段：`attestation_id`、`inventory_id`、`inventory_version`、`inventory_manifest_hash`、`reviewer_principal_id`、`attested_at`、`result`（complete / incomplete / rejected）、`review_note_hash`。该事件不回写 inventory hash；attestor 必须不同于对应 DocumentVersion creator，可等于 publisher，遵守 L-008。

### AmendmentScope

每条 scope entry 固定字段：

`scope_entry_id`、`relation_id`、`disposition`、`source_document_version_id`、`source_section_version_id`、`source_claim_key`、`source_claim_text_sha256`、`target_document_version_id`、`target_section_version_id`、`target_claim_key`、`target_claim_text_sha256`、`evidence_anchor_refs`、`reason_code`、`validation_status`。

不适用的一侧字段必须显式 null。处置语义：

| disposition | source claim | target claim | 约束 |
|---|---|---|---|
| mapped | 必须 | 必须 | 修订映射，一对一 |
| carried_forward | 必须 | 必须 | 原 claim 原样保留，一对一且 claim hash 相同 |
| unchanged | 必须 | null | 旧 claim 未重述，但审核确认继续适用 |
| removed | 必须 | null | 旧 claim 被明确删除/终止 |
| added | null | 必须 | 新版本新增 claim |

DocumentRelation 增加/明确：

- `source_claim_inventory_id/hash`
- `target_claim_inventory_id/hash`
- `source_inventory_attestation_id`
- `target_inventory_attestation_id`
- `source_claim_count`
- `target_claim_count`
- `scope_manifest_hash`
- `scope_complete`（服务端派生布尔值；仅 `scope_validation_status=validated` 且完整性条件全部通过时为 true，不允许客户端写入）
- `scope_validation_status`
- `scope_review_event_id`

每个 source claim 必须且只能由 mapped/carried_forward/unchanged/removed 覆盖；每个 target claim 必须且只能由 mapped/carried_forward/added 覆盖。

### ScopeReviewEvent

独立不可变事件，固定字段：`scope_review_event_id`、`relation_id`、`reviewer_principal_id`、`reviewed_at`、source/target inventory hash、source/target inventory attestation IDs、`scope_manifest_hash`、`decision`（approved/rejected）、`review_note_hash`。该事件绑定 scope hash，但不进入 scope hash 本身。此处 creator 明确定义为目标 DocumentVersion 的 `creator_principal_id`；reviewer 与 publisher 均须不同于该 creator，reviewer 可等于 publisher，遵守 L-008。

`scope_complete` 还要求有权审核人明确确认 inventory 已对照完整原文穷尽；ScopeReviewEvent 中的 creator 明确定义为目标 DocumentVersion 的 creator_principal_id，reviewer 与 publisher 均须不同于该 creator；hash 只能证明已登记清单的完整性，不能自动证明语义穷尽。

## 8. 不变约束

- 不改变 L-007 D-01～D-18、L-008 和正式 OA D-009。
- 不定义物理表数量、SQL 类型、DDL、索引或迁移。
- 不表示任何 API、数据库或并发测试已执行。
