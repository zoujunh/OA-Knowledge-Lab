# P01-02｜MVP 技术契约 V0.2.4 修订补丁

- 修订基线：`c1da680df2dcc1ef4fd5b7aee6122b2744aefb9b`
- 上游候选：V0.2 + V0.2.1 + V0.2.2 + V0.2.3 补丁，必须按版本顺序合并阅读。
- 状态：**V0.2.4 Candidate；待第六轮 03 独立复审；未冻结、未实施。**
- 适用范围：独立私有仓库 `OA-Knowledge-Lab`，不改变正式 OA。
- 本补丁只解决第五轮 P1-09、P2-09、P2-10、P2-12、P2-13、P2-15、P2-16、P2-17；不重写总体架构。

## 1. P1-09｜PolicyGuard 覆盖全部 AccessScope 关联写路径

### 1.1 稳定 Guard 身份

1. 每个 `AccessScope` 必须归属于一个稳定且不可变的 `policy_domain_key`；同一策略域内的 AccessScope 共享对应 `PolicyGuard`。
2. `PolicyGuard` 的身份为 `policy_domain_key`，不得仅以可能不存在的 AccessScope 子行作为并发保护对象。
3. V0.2.4 MVP 不支持把既有 AccessScope 从一个 `policy_domain_key` 迁移到另一个域。需要迁移时必须创建新 AccessScope 并走单独审查的迁移流程，不得在普通写 API 中直接改 guard 身份。
4. 一个事务涉及多个策略域时，必须在取得任何 `LogicalDocument` guard 之前，按 `(guard_type_rank, guard_key)` 全序取得全部 PolicyGuard / PrincipalMappingGuard。排序规则见 §2.2。

### 1.2 共享与排他保护语义

下列操作必须取得对应 `PolicyGuard`：

| 操作 | PolicyGuard 模式 | 必须同步处理 |
|---|---|---|
| 新建/删除/变更 `LogicalDocument` 与 `AccessScope` 的绑定 | 共享保护 | 锁定受影响 LogicalDocument；更新 source_mapping_version/hash；重算受影响主题并执行失效门禁 |
| 创建 DocumentVersion 并绑定 AccessScope | 共享保护 | 同上 |
| 修改文档版本的 ACL/AccessScope 关联 | 共享保护 | 同上 |
| 新建/删除/变更 WikiContribution、BuildSourceSnapshot 或 SourceTopicMapping 中携带的权限范围关联 | 共享保护 | 同上 |
| 修改 AccessScope 本身的允许角色、部门、正文/元数据可见性或其他策略定义 | 排他保护 | 在保护下重新枚举该策略域全部关联 LogicalDocument，并使完整受影响主题集合失效 |
| 任何需要依据策略域关联集合计算权限快照或 affected topic set 的来源撤回、候选构建、发布及失效写事务 | 共享保护 | 防止策略定义变更与该事务并发；仍须取得 LogicalDocument guard 并锁后 current-read |
| 批量修改同一策略域下多个 AccessScope 的策略定义 | 对全部相关 PolicyGuard 取得排他保护 | 完整枚举所有关联根并统一排序锁定 |

**强制规则：** 不存在“只锁 LogicalDocument、但不取得 PolicyGuard”的 AccessScope 关联写路径。所有 API、导入流程、内部管理流程和异步任务均适用；不能因为某操作被称为“元数据更新”而绕过该规则。

### 1.3 统一事务顺序

- 关联新增/删除/变更：先取得 PolicyGuard 共享保护，再取得涉及的 LogicalDocument 排他 guard，按 `logical_document_id` 稳定升序；锁后 current-read 重算关系、权限关联和完整 affected topic set。
- 策略定义变更：先取得 PolicyGuard 排他保护；在保护下 current-read 枚举该域全部 AccessScope 绑定的 LogicalDocument；再按稳定升序取得全部 LogicalDocument 排他 guard；锁后重新枚举并复核集合。
- 如果锁后重新枚举发现未持有 guard 的 LogicalDocument，必须整体回滚，扩展根集合后从全序第一层重新取得锁；禁止在持有较大 ID guard 后临时补锁较小 ID。
- 任何相关写事务都必须在同一权威事务中更新对应 `source_mapping_version`；策略定义变更影响多个 LogicalDocument 时，必须对全部受影响根递增版本。
- 失效事务必须对完整 affected topic set 的 TopicGeneration 全成全败；不能出现 AccessScope 已收紧但仍有受影响主题可服务的状态。

### 1.4 与 P1-09 来源映射哈希的关系

`source_mapping_hash` 必须覆盖 AccessScope 绑定身份、策略域、policy/ACL 版本与哈希，以及所有有效或仍可能发布的来源—主题依赖。其精确字段和哈希依赖图统一按 §3 执行。

## 2. P2-10｜两阶段幂等记录与全局锁序

### 2.1 两阶段 reservation 与业务事务

所有变更 API 继续要求 `Idempotency-Key`。幂等记录的生命周期固定为：

1. **Reservation 控制事务：** 在一个独立、短控制事务中创建或取得 `(principal, operation, key)` 对应的 IdempotencyRecord，记录 `request_hash`、`attempt_id`、`attempt_count`、`lease_expires_at` 和 `processing` 状态；该控制事务不得取得 PolicyGuard、PrincipalMappingGuard、LogicalDocument 或其他业务行锁。
2. **业务事务入口：** 开始业务事务后，第一项加锁操作必须是按幂等唯一键锁定对应 IdempotencyRecord（逻辑上等价于 `SELECT ... FOR UPDATE`）。在取得该锁之前，不得取得任何 PolicyGuard、PrincipalMappingGuard、LogicalDocument 或业务实体锁。
3. **Reservation 校验：** 业务事务核对 principal、operation、key、request_hash、attempt_id 和状态。仅当当前请求持有该 attempt_id 且状态为 `processing` 时才可继续。
4. **业务写入：** 保持 IdempotencyRecord 行锁，随后按 §2.2 全序取得其余业务锁。
5. **成功提交：** 在同一业务事务内更新业务结果、AuditEvent/PublicationEvent 和 IdempotencyRecord=`succeeded` 及不可变 `result_ref`；该更新复用事务开始时已经持有的幂等行锁，不得在后序锁之后重新申请第一层锁。
6. **业务回滚：** 业务事务回滚并释放全部锁后，另起一个短控制事务；该事务只锁定 IdempotencyRecord，并以 `attempt_id` + `processing` 状态作条件更新，写入 `retryable_failure` 或 `terminal_failure`。不得把失败状态写入已经回滚的业务事务。
7. 如果失败状态控制事务也未能完成，记录保持 `processing`，由租约恢复规则处理；不得伪称失败状态已经持久化。

8. **终态拒绝与审计：** 若业务事务以 403/409 等终态结果正常结束且未发生部分业务变更，可在该事务内将 IdempotencyRecord 置为 `terminal_failure` 并写一条失败 AuditEvent；若事务必须回滚，则在回滚后的独立短控制事务内更新失败状态并写失败 AuditEvent。每个已领取且完成的写 attempt 恰有一条 AuditEvent；同 key 已完成结果的幂等重放不产生重复 AuditEvent/PublicationEvent。PublicationEvent 只为成功发布产生。

### 2.2 同键并发语义及 Guard 全序

同一 `(principal, operation, key)`：

- `request_hash` 不同：返回 `409 IDEMPOTENCY_CONFLICT`，不执行副作用。
- 已为 `succeeded`：返回原 `result_ref` 对应结果，不重复执行。
- 由其他 `attempt_id` 持有且仍为 `processing`：返回 `409 IDEMPOTENCY_IN_PROGRESS`，不进入业务事务。
- `terminal_failure`：返回已记录的终态失败，不自动重放。
- `retryable_failure`：仅在允许的最大尝试次数内，由短控制事务原子领取新 `attempt_id` 并递增 `attempt_count`，随后进入新的业务事务。
- `processing` 租约到期时，只有在控制事务成功锁定该记录、确认旧业务事务已释放其行锁并复核状态后才可领取新 attempt；不得仅凭墙上时钟直接抢占仍被业务事务锁定的记录。租约时长、最大次数和锁等待超时由 P01-04 锁定。

Guard 全序：

| rank | 锁层 | 稳定排序键 |
|---:|---|---|
| 0 | IdempotencyRecord | `(principal_id, operation, idempotency_key)` |
| 10 | PolicyGuard | `policy_domain_key` |
| 20 | PrincipalMappingGuard | `principal_mapping_domain_key` |
| 30 | LogicalDocument 根 guard | `logical_document_id` |
| 40 | DocumentVersion | `document_version_id` |
| 50 | DocumentRelation | `relation_id` |
| 60 | AccessScope / ACL / Policy 版本行 | 稳定 ID |
| 70 | DocumentReview / ClaimInventory / ClaimInventoryAttestation / AmendmentScope / ScopeReviewEvent | 稳定 ID |
| 80 | WikiBuild | `build_id` |
| 90 | WikiContribution / BuildSourceSnapshot / SourceTopicMapping | 实体类型，再按稳定 ID/复合键 |
| 100 | TopicGeneration | `topic_key` |
| 110 | SearchIndexGeneration | `index_generation_id` |
| 120 | PublicationEvent / AuditEvent | 事务末尾追加，不再申请前序锁 |

- `guard_type_rank` 固定为 PolicyGuard=10、PrincipalMappingGuard=20；多 guard 按 `(rank, UTF-8 guard_key bytes)` 排序。
- `policy_domain_key` 与 `principal_mapping_domain_key` 均为稳定、不可变 Guard 身份。
- 任何写事务若读取 Principal/role/department 映射以计算权限快照或 affected topic set，必须取得对应 PrincipalMappingGuard 共享保护；修改 Principal/role/department 映射本身必须取得排他保护，并在保护下通过权威反向依赖关系重新枚举该映射域关联的全部 LogicalDocument，按稳定顺序锁定并失效完整主题集合。反向依赖关系无法完整读取、与各 LogicalDocument 的 principal_mapping_snapshots 不一致或发现未登记依赖时，必须 fail closed，不得仅按部分集合提交。
- `source_mapping_hash` 的 `principal_mapping_snapshots` 必须记录所依赖的全部身份映射域 key、mapping_version 和 mapping_hash；映射变化必须在同一权威事务递增全部受影响 LogicalDocument 的 source_mapping_version，并重算 source_mapping_hash、失效受影响主题。
- 可以跳过不涉及的层级，但不得持有后序锁后申请前序锁。
- 一个事务只处理一个 IdempotencyRecord；若未来确需批量处理多个记录，必须先按完整幂等键排序后一次性取得，另行审查。
- P01-04 可确定具体 SQL、隔离级别、锁超时和租约恢复实现，但不得改变本节逻辑顺序。

## 3. P2-16｜无循环、可跨语言复算的 Manifest Hash

### 3.1 哈希依赖有向无环图

固定以下依赖关系：

1. `ClaimInventory` 与 `AmendmentScope` 的规范化内容先分别计算自己的 hash。
2. `source_mapping_hash` 由 `SourceMappingManifest` 计算；其中可以引用 `BuildSourceSnapshot` 的稳定身份/依赖字段，但**不得包含** `snapshot_entry_hash` 或 `build_source_snapshot_hash`。
3. 每个来源项的 `snapshot_entry_hash` 仅由该来源项自身固定字段计算，不包含 `build_source_snapshot_hash`。
4. `build_source_snapshot_hash` 最后由根 manifest 计算；根 manifest 引用 `source_mapping_version` 与 `source_mapping_hash`，并包含各来源项 `snapshot_entry_hash`。

因此依赖方向只能是：

`ClaimInventory / AmendmentScope hash → source_mapping_hash → build_source_snapshot_hash`

以及：

`Raw/Canonical/ACL/Validity snapshot fields → snapshot_entry_hash → build_source_snapshot_hash`

禁止任何反向引用；不得形成 `source_mapping_hash → build_source_snapshot_hash → source_mapping_hash` 循环。

### 3.2 SourceMappingManifest 固定结构

`source-mapping-manifest-jcs-v2` 根对象必须包含且只包含以下字段：

- `schema_version`：固定字符串；
- `logical_document_id`：字符串；
- `source_mapping_version`：安全整数；
- `document_versions`、`relations`、`access_scope_bindings`、`document_reviews`、`claim_inventory_attestations`、`amendment_scope_refs`、`wiki_contributions`、`build_source_refs`、`source_topic_mappings`、`policy_bindings`、`principal_mapping_snapshots`：数组，即使为空也必须出现。

每个数组元素的字段集合固定如下，不允许额外字段；可空字段必须显式 `null`：

- `document_versions`：`document_version_id`、`logical_document_id`、`lifecycle_state`、`published_at`、`effective_from`、`valid_until_exclusive`、`withdrawal_event_at`、`raw_bytes_sha256`、`canonical_text_sha256`、`normalization_version`。其中 `published_at`、`effective_from`、`valid_until_exclusive`、`withdrawal_event_at` 按各自字段定义允许 null；hash 与 normalization_version 不允许 null。
- `relations`：`relation_id`、`source_document_version_id`、`target_document_version_id`、`relation_type`、`effective_at`、`validation_status`、`scope_manifest_hash`。`effective_at` 对 `full_supersedes/partial_amends` 必须非 null、对 `related` 可为 null；`scope_manifest_hash` 仅对 `related/full_supersedes` 可为 null，`partial_amends` 在 `validation_status=validated` 时必须非 null 且与对应 amendment_scope_refs 一致，未验证时不得进入可发布依赖。
- `access_scope_bindings`：`binding_id`、`logical_document_id`、`access_scope_id`、`policy_domain_key`、`binding_version`、`status`。
- `document_reviews`：`review_id`、`document_version_id`、`reviewed_content_hash`、`decision`、`reviewer_principal_id`、`reviewed_at`。
- `claim_inventory_attestations`：`attestation_id`、`inventory_id`、`inventory_version`、`inventory_manifest_hash`、`reviewer_principal_id`、`attested_at`、`result`、`review_note_hash`。`result` 取 `complete / incomplete / rejected`；attestation 不进入其自身 inventory hash。
- `amendment_scope_refs`：`relation_id`、`source_claim_inventory_hash`、`target_claim_inventory_hash`、`source_inventory_attestation_id`、`target_inventory_attestation_id`、`scope_manifest_hash`、`scope_review_event_id`、`scope_validation_status`。
- `wiki_contributions`：`contribution_id`、`build_id`、`document_version_id`、`logical_document_id`、`topic_key`、`contribution_type`、`status`、`relation_scope_refs`。`relation_scope_refs` 是按 `(relation_id, scope_manifest_hash)` 排序的对象数组；每项固定且仅含这两个非空 string 字段，引用该关系的完整、已验证 scope manifest。
- `build_source_refs`：`build_id`、`source_entry_key`、`document_version_id`、`logical_document_id`、`topic_key`、`dependency_status`。它们只表示稳定依赖身份，**不得包含** `snapshot_entry_hash`、`build_source_snapshot_hash` 或任何以其为输入的摘要。
- `source_topic_mappings`：`mapping_id`、`logical_document_id`、`document_version_id`、`topic_key`、`mapping_version`、`status`。
- `policy_bindings`：`binding_id`、`logical_document_id`、`access_scope_id`、`policy_domain_key`、`policy_version`、`policy_hash`、`acl_hash`、`status`。
- `principal_mapping_snapshots`：`principal_mapping_domain_key`、`mapping_version`、`mapping_hash`；每个身份映射域只允许一项。该数组同时构成 LogicalDocument 对身份映射域的权威依赖登记；系统必须提供按 principal_mapping_domain_key 反向枚举 LogicalDocument 的一致性索引/关系，且该反向关系必须与 source_mapping_version/hash 在同一权威事务维护。

字段类型与枚举：

- 所有 `*_id`、`*_key`、`*_ref`、`*_hash`、`status`、`state`、`decision`、`type`、`schema_version`、`normalization_version` 字段均为非空 JSON string；hash 为 64 位小写十六进制 SHA-256。
- `source_mapping_version`、`binding_version`、`policy_version`、`mapping_version`、`inventory_version` 均为大于等于 1 的安全整数。
- `published_at`、`effective_from`、`valid_until_exclusive`、`withdrawal_event_at`、`effective_at`、`reviewed_at`、`attested_at` 均为按 §3.4 规范化的时间戳 string 或显式 null（仅当该字段业务上允许未设置）；`effective_at` 对 full_supersedes/partial_amends 必须存在，对 related 可为 null。
- `lifecycle_state` 取 `draft / pending_review / published / withdrawn`；`relation_type` 取 `full_supersedes / partial_amends / related`；`validation_status` 与 `scope_validation_status` 取 `validated / unresolved / rejected`；AccessScopeBinding/PolicyBinding 状态取 `active / removed`；review decision 取 `approved / rejected`；WikiContribution/SourceTopicMapping 状态取 `active / candidate / stale / removed`；build dependency status 取 `active / building / validated / pending_review / ready`。
- `wiki_contributions[].relation_scope_refs` 每项仅含 `relation_id`、`scope_manifest_hash` 两个非空 string 字段；同一 relation_id 在一个 contribution 中不得重复。

数组稳定排序键固定为：

| 数组 | 排序键 |
|---|---|
| document_versions | `document_version_id` |
| relations | `relation_id` |
| access_scope_bindings | `binding_id` |
| document_reviews | `review_id` |
| claim_inventory_attestations | `attestation_id` |
| amendment_scope_refs | `relation_id` |
| wiki_contributions | `contribution_id` |
| build_source_refs | `(build_id, source_entry_key)` |
| source_topic_mappings | `mapping_id` |
| policy_bindings | `binding_id` |
| principal_mapping_snapshots | `principal_mapping_domain_key` |
| relation_scope_refs | `(relation_id, scope_manifest_hash)` |

排序均按 UTF-8 无符号字节序；排序键重复即拒绝。对象属性排序仍由 RFC 8785 JCS 负责。仅纳入 Active 或仍可能发布的候选 Build 依赖；排除 failed/rejected/stale 等不可发布候选。

### 3.3 BuildSourceSnapshot 固定根对象与来源项

根对象 `build-source-snapshot-jcs-v2` 必须包含：

- `schema_version`
- `build_id`
- `topic_key`
- `source_mapping_snapshots`
- `sources`

`source_mapping_snapshots` 是对象数组，每项必须且仅包含 `logical_document_id`、`source_mapping_version`、`source_mapping_hash` 三个字段；按 `logical_document_id` UTF-8 字节序排序，logical_document_id 不得重复。不得再使用两个可能错位的平行数组。

每条 source entry 必须包含固定字段：

- `source_entry_key`
- `document_version_id`
- `logical_document_id`
- `raw_bytes_sha256`
- `canonical_text_sha256`
- `normalization_version`
- `captured_source_epoch`
- `access_scope_id`
- `policy_version`
- `policy_hash`
- `acl_hash`
- `published_at`
- `effective_from`
- `valid_until_exclusive`
- `withdrawal_event_at`
- `relation_scope_refs`
- `snapshot_entry_hash`

`relation_scope_refs` 每项必须且仅包含 `relation_id`、`scope_manifest_hash` 两个非空 string 字段，引用该关系完整、已验证的 scope manifest；不再沿用旧版 `scope_id` 单条目引用。计算 `snapshot_entry_hash` 时，使用除 `snapshot_entry_hash` 本身外的上述固定字段；计算根 `build_source_snapshot_hash` 时，再把 `snapshot_entry_hash` 纳入 sources 数组。`sources` 按 `document_version_id` UTF-8 字节序排序，document_version_id 不得重复；`relation_scope_refs` 按 `(relation_id, scope_manifest_hash)` UTF-8 字节序排序，relation_id 不得重复。

`BuildSourceSnapshot` 的 schema 类型与约束固定如下：根对象字段必须且仅为上述五项；`schema_version/build_id/topic_key` 为非空 string，`source_mapping_snapshots/sources` 为数组。每个 `source_mapping_snapshots` 项的 `logical_document_id` 为非空 string，`source_mapping_version` 为大于等于 1 的安全整数，`source_mapping_hash` 为 64 位小写十六进制 SHA-256。每个 source entry 的 `source_entry_key/document_version_id/logical_document_id/access_scope_id/normalization_version` 为非空 string；`source_entry_key` 在同一 build 内唯一；`raw_bytes_sha256/canonical_text_sha256/policy_hash/acl_hash/snapshot_entry_hash` 均为 64 位小写十六进制 SHA-256；`captured_source_epoch` 为 0 至 2^53-1 的安全整数；`policy_version` 为大于等于 1 的安全整数。`published_at/effective_from` 必须是 §3.4 规范化的非空 UTC Instant；`valid_until_exclusive` 可为同格式 UTC Instant 或 null；`withdrawal_event_at` 在可构建来源快照中必须为 null。`relation_scope_refs` 必须出现，即使为空也用 `[]`；每项字段按前述规则校验。来源项仅允许引用已发布、在构建时点已生效、未撤回且权限可验证的来源；不满足时不得生成可发布快照。所有字段不得缺失、不得额外扩展，null/缺失严格区分。

### 3.4 规范化规则

- JSON Canonicalization Scheme：RFC 8785；对象属性名排序严格按 RFC 8785 的 UTF-16 code unit 规则。
- 所有输入文本先按 UTF-8 解码；无效 UTF-8、孤立 surrogate、重复 JSON object key 均拒绝。
- 字符串不做 trim、大小写折叠或 Unicode NFC/NFD 归一化；保留精确 Unicode 字符序列。
- 所有 schema 字段必须出现；可空字段显式为 `null`；缺失字段、额外字段和重复字段均拒绝。
- 数字字段仅允许整数且必须在 IEEE-754 安全整数范围内；禁止浮点数、NaN、Infinity。需要精确小数的业务值以规范十进制字符串表达，不进入 JSON 浮点数。
- 数组按本节指定的稳定键，以 UTF-8 无符号字节序升序排序；重复稳定键拒绝。
- 时间戳字段必须带时区。接受合法 RFC 3339 offset 输入后，先转换为 UTC，再输出固定格式 `YYYY-MM-DDTHH:mm:ss.ffffffZ`（始终六位微秒；不足补零；超过六位直接拒绝，不舍入、不截断）；拒绝 leap second。
- 日期型字段保持 `YYYY-MM-DD`，不得擅自转换为 UTC 午夜。若业务需要把日期转换为瞬时值，必须在独立字段中明确已批准的 IANA 时区与转换规则；不得由实现默认猜测。
- 规范化后以 UTF-8、无 BOM 字节序列计算 SHA-256。Git Object ID 仍独立记录，不与文件内容 SHA-256 混用。

### 3.5 最小跨语言 Golden Vector

以下对象仅用于验证 JCS 对象排序、紧凑序列化和 SHA-256 实现；字符串均为 ASCII，数字均为安全整数：

```json
{
  "schema_version": "source-mapping-manifest-jcs-v2",
  "logical_document_id": "LD-001",
  "source_mapping_version": 1,
  "document_versions": [
    {
      "document_version_id": "DV-001",
      "logical_document_id": "LD-001",
      "lifecycle_state": "published",
      "published_at": "2026-12-05T12:00:00.000000Z",
      "effective_from": "2026-12-05T12:00:00.000000Z",
      "valid_until_exclusive": null,
      "withdrawal_event_at": null,
      "raw_bytes_sha256": "0000000000000000000000000000000000000000000000000000000000000000",
      "canonical_text_sha256": "1111111111111111111111111111111111111111111111111111111111111111",
      "normalization_version": "canonical-text-v1"
    }
  ],
  "relations": [],
  "access_scope_bindings": [],
  "document_reviews": [],
  "claim_inventory_attestations": [],
  "amendment_scope_refs": [],
  "wiki_contributions": [],
  "build_source_refs": [],
  "source_topic_mappings": [],
  "policy_bindings": [],
  "principal_mapping_snapshots": []
}
```

规范化 UTF-8 字节（单行、无空格）：

```json
{"access_scope_bindings":[],"amendment_scope_refs":[],"build_source_refs":[],"claim_inventory_attestations":[],"document_reviews":[],"document_versions":[{"canonical_text_sha256":"1111111111111111111111111111111111111111111111111111111111111111","document_version_id":"DV-001","effective_from":"2026-12-05T12:00:00.000000Z","lifecycle_state":"published","logical_document_id":"LD-001","normalization_version":"canonical-text-v1","published_at":"2026-12-05T12:00:00.000000Z","raw_bytes_sha256":"0000000000000000000000000000000000000000000000000000000000000000","valid_until_exclusive":null,"withdrawal_event_at":null}],"logical_document_id":"LD-001","policy_bindings":[],"principal_mapping_snapshots":[],"relations":[],"schema_version":"source-mapping-manifest-jcs-v2","source_mapping_version":1,"source_topic_mappings":[],"wiki_contributions":[]}
```

预期 SHA-256：

`1a653a102819b99bbe5dc39b2c90d53eea4ff0a4ce50673770de735981944426`.
时间规范化向量：`2026-12-05T20:00:00+08:00`、`2026-12-05T12:00:00Z` 与 `2026-12-05T12:00:00.000Z` 均规范化为 `2026-12-05T12:00:00.000000Z`。

## 4. P2-12｜QueryInputReference 哈希语义

- `QueryInputReference.payload_sha256` 的 payload **仅指 JSON 解码后的实际 `query` 字符串**，不指 HTTP JSON 请求体，也不包含 `experimentGroup`、`topicKeys`、principal、时点或其他元数据。
- `QueryRun.query_hash` 与 `QueryInputReference.payload_sha256` 必须对同一字节序列计算，二者必须相等。
- `exact-utf8-v1`：对 JSON 解码后的 query Unicode 字符串直接 UTF-8 编码，再计算 SHA-256；不 trim、不改大小写、不合并空白、不做 Unicode normalization、不做 query preprocessing。
- JSON 转义写法不同但解码后字符串完全相同的输入具有相同 hash；解码后字符序列不同的输入具有不同 hash。
- 拒绝无效 Unicode/孤立 surrogate；服务端必须在执行检索前完成哈希复核。
- 开发集输入引用不可变 `dataset_release_id + question_id + question_version_id`；受限输入只保留外部 opaque reference、payload hash 和访问策略引用。
- 无受控引用的临时输入标记 `not_replayable`，不得纳入精确复现实验统计。
- 外部受限存储位置、供应商、访问 evaluator、保管责任人、密钥管理和访问审计仍为 **Deferred，须负责人另行指定**。本补丁不选择或创建外部存储，不生成 bearer URL/token。

## 5. P2-15｜API-17 与 W03 统一字段语义

- API-17 历史专项请求的业务字段固定为 `approvedScenarioId` 与 `queryInputRefId`。
- `approvedScenarioId` 是唯一允许的**时点控制字段**；服务端据此解析有效 ApprovedScenarioVersion 的 `as_of`。
- `queryInputRefId` 是唯一允许的**查询内容输入引用字段**；API-17 不接收原始 query 文本。
- API-17 不接受任何客户端 asOf/date 字段、Query 参数或 asOf Header。
- W03 的“只接受 approvedScenarioId”统一解释为“只允许 approvedScenarioId 控制查询时点”，不再表述为整个请求只能有一个字段。

## 6. P2-17｜partial_amends 的 Claim Inventory 完整性证明

### 6.1 不可变 ClaimInventory

每个参与 `partial_amends` 的 source/target DocumentVersion 必须分别绑定不可变 `ClaimInventory`。

`claim-inventory-jcs-v1` 根对象固定包含：

- `schema_version`
- `inventory_id`
- `inventory_version`
- `document_version_id`
- `canonical_text_sha256`
- `normalization_version`
- `section_inventory`
- `claims`
- `section_count`
- `claim_count`

`inventory_version`、`section_count`、`claim_count` 为非负安全整数（inventory_version 必须大于等于 1）；所有 hash 为 64 位小写十六进制 SHA-256。`section_inventory` 每项固定包含 `section_version_id`、`canonical_text_sha256`、`start_cp`、`end_cp`、`claim_count`；section_version_id 为非空 string，offset/count 为非负安全整数；必须覆盖该 DocumentVersion 的全部 SectionVersion，没有 claim 的章节也必须列出且 `claim_count=0`。数组按 `section_version_id` UTF-8 字节序升序排列，section_version_id 不得重复；根 `section_count` 必须等于 section_inventory 项数，根 `claim_count` 必须等于 claims 项数，每个 section 的 claim_count 必须等于 claims 中该 section 的实际条数。

`claims` 每项固定包含 `section_version_id`、`claim_key`、`start_cp`、`end_cp`、`claim_text_sha256`、`evidence_anchor_id`；claim_key/evidence_anchor_id 为非空 string，offset 为非负安全整数，claim_text_sha256 为 64 位小写十六进制 SHA-256。claim text hash 对 canonical text 中该 claim 的 `[start_cp,end_cp)` 精确 code-point 区间对应的 UTF-8 bytes 计算；EvidenceAnchor 必须绑定相同 canonical hash 与 normalization version。claims 按 `(section_version_id, claim_key)` UTF-8 字节序排序；重复键拒绝。每个 claim 必须引用 section_inventory 中存在的 section_version_id；`start_cp/end_cp` 必须满足 `0 <= start_cp < end_cp <= code_point_length`，且 claim 区间必须位于对应 section 的区间内。

`inventory_manifest_hash` 对上述固定根对象（不含 hash 字段自身）按 RFC 8785 JCS + UTF-8 无 BOM 计算 SHA-256。完整性审核记录是独立、不可变的 attestation event，绑定 `inventory_id/version/hash`、审核人和时间，不回写或重算 inventory hash。

inventory 由受控维护者逐项核对原文形成，不得把模型自动抽取结果直接视为完整 inventory。inventory 一经用于关系审核即不可变；源文本/章节变化必须生成新版本 inventory。

### 6.2 AmendmentScope 逐 Claim 处置

V0.2.4 将 `AmendmentScope` 解释为完整逐 Claim 处置清单。每个 scope entry 固定包含：

- `scope_entry_id`
- `relation_id`
- `disposition`
- `source_document_version_id`
- `source_section_version_id`
- `source_claim_key`
- `source_claim_text_sha256`
- `target_document_version_id`
- `target_section_version_id`
- `target_claim_key`
- `target_claim_text_sha256`
- `evidence_anchor_refs`
- `reason_code`
- `validation_status`

不适用的一侧字段必须显式 `null`，不得省略。`disposition` 取值：

| disposition | source claim | target claim | 语义 |
|---|---|---|---|
| `mapped` | 必须 | 必须 | 旧 claim 被新 claim 修订，一对一 |
| `carried_forward` | 必须 | 必须 | 原 claim 在新版本继续保留，一对一且两侧 claim hash 相同 |
| `unchanged` | 必须 | 必须为 null | 旧 claim 未在新版本重述，但经审核确认继续适用 |
| `removed` | 必须 | 必须为 null | 旧 claim 被明确删除/终止，不再继续适用 |
| `added` | 必须为 null | 必须 | 新版本新增 claim，无旧 claim 来源 |

`mapped / carried_forward` 必须一对一；`mapped` 的目标 claim 必须有有效 EvidenceAnchor；`carried_forward` 两侧 claim hash 必须相同且均绑定各自 EvidenceAnchor；`unchanged` 必须有明确审核 disposition 和理由引用；`removed` 必须有明确移除理由/审核证据；`added` 必须有目标 EvidenceAnchor。split/merge、多对一和一对多均 unresolved 并 fail closed。

### 6.3 AmendmentScope Manifest 与审核事件

`amendment-scope-manifest-jcs-v2` 根对象固定包含：

- `schema_version`
- `relation_id`
- `source_claim_inventory_id`
- `source_claim_inventory_hash`
- `source_inventory_attestation_id`
- `target_claim_inventory_id`
- `target_claim_inventory_hash`
- `target_inventory_attestation_id`
- `source_claim_count`
- `target_claim_count`
- `entries`

`entries` 每项使用 §6.2 的完整 AmendmentScope 固定字段；`evidence_anchor_refs` 按 evidence_id UTF-8 字节序排序；`entries` 按 `scope_entry_id` UTF-8 字节序排序。重复 scope_entry_id、重复 source/target claim identity 或重复 evidence ref 均拒绝。所有 nullable 字段必须显式 null。

`scope_manifest_hash` 对上述根对象（不含 hash 字段自身）按 RFC 8785 JCS + UTF-8 无 BOM 计算 SHA-256。

另有独立不可变 `ScopeReviewEvent`，固定包含 `scope_review_event_id`、`relation_id`、`reviewer_principal_id`、`reviewed_at`、source/target inventory hash、source/target inventory attestation IDs、`scope_manifest_hash`、`decision`（approved/rejected）、`review_note_hash`。该事件引用 scope hash，不进入 scope hash 本身，避免循环。此处 `creator` 明确定义为该 partial_amends 目标 DocumentVersion 的 `creator_principal_id`；reviewer 必须与该 creator 不同，publisher 也必须与该 creator 不同，reviewer 可等于 publisher，遵守 L-008。

### 6.4 scope_complete 派生门禁

`scope_complete` 是服务端派生的布尔值，不允许客户端写入；仅当以下条件全部满足且 `scope_validation_status=validated` 时才可为 `true`。任一条件未满足时 `scope_complete=false`，并将 `scope_validation_status` 设为 `unresolved` 或 `rejected`：

1. source 与 target ClaimInventory 均不可变、hash 正确，且各自存在 result=complete 的独立 ClaimInventoryAttestation；inventory attestor 必须不同于对应 DocumentVersion creator，attestor 可等于 publisher，遵守 L-008；
2. source/target inventory 的 DocumentVersion、SectionVersion、canonical hash 和 normalization version 与 DocumentRelation 完全一致；
3. 所有 source claims 与 target claims 均被 AmendmentScope 逐项且唯一覆盖，覆盖数量分别等于两侧 inventory 的 claim_count；
4. 所有 `mapped / carried_forward` 均为一对一；`carried_forward` 的 claim hash 相同；inventory 的 section_count、claim_count 及逐 section claim_count 均通过与实际数组/引用关系的等值校验；
5. 每个 mapped/added target claim 有有效 EvidenceAnchor；unchanged/removed 有明确审核 disposition 与证据/理由引用；
6. scope reviewer 必须不同于目标 DocumentVersion 的 `creator_principal_id`；publisher 也必须不同于该 creator，reviewer 可等于 publisher；
7. `scope_manifest_hash` 与完整 inventory refs + 两侧 inventory attestation IDs + 所有 AmendmentScope entries + disposition + evidence refs 的规范化集合一致，scope review event 绑定 source/target inventory hash、两侧 attestation IDs 和 scope manifest hash；
8. 不存在环、竞争映射、重叠、缺失中间边或 unresolved split/merge。

任一条件缺失时，状态为 `unresolved` 或 `rejected`，相关 claim lineage/topic fail closed。Hash 只能证明已登记清单的完整性与未被篡改；inventory 是否穷尽原文语义范围必须由有权审核人对照完整文档作出可审计 attestation，不能声称仅靠 hash 自动证明。

## 7. P2-13｜并发验收补充

- RACE-01 成功撤回必须断言 IdempotencyRecord=`succeeded`；事务失败后必须断言 `retryable_failure` 或 `terminal_failure`；同 key 重试不得重复成功撤回 AuditEvent。
- RACE-07 回滚后 IdempotencyRecord 必须通过独立短控制事务更新；同 key 重试必须重新发现完整 affected topic set。
- RACE-08 必须使用确定性 guard-wait observer 和明确的 barrier，补齐 HTTP、PublicationEvent、AuditEvent、IdempotencyRecord 及多主题失败分支。
- 新增 RACE-09 专门验证共享 AccessScope 关联写入与策略变更共用 PolicyGuard；RACE-10 验证 PrincipalMappingGuard 的共享/排他保护及权限快照失效，详见验收矩阵 V0.2.4。
- 所有并发测试必须使用独立 fixture、固定时钟、确定性 barrier；禁止 sleep 推断锁等待顺序。

## 8. P2-09｜expectedSourceEpochs 空集合与 topic_key

- `expectedSourceEpochs` 是 API-16 请求体中必需的 JSON object 字段，不能省略。
- 服务端推导的 affected topic set 非空时，map 的键集合必须与服务端集合完全相等；缺项、多项、未知 topic、不属于非负安全整数范围（0 至 2^53-1）、epoch 不匹配均返回 `409 EXPECTED_SOURCE_EPOCHS_MISMATCH`。
- 服务端推导的 affected topic set 为空时，且仅此时，允许显式空对象 `{}`；不产生 TopicGeneration 更新，但仍须完成来源状态、版本、审计和幂等事务。
- 服务端集合非空而客户端提交 `{}`，或服务端集合为空而客户端提交非空 map，均返回 409。
- `topic_key` 固定为 1–64 个 ASCII 字符，格式 `^[a-z][a-z0-9]*(?:-[a-z0-9]+)*$`；仅小写 ASCII 字母、数字和单连字符。拒绝大写、下划线、空白、非 ASCII、首尾连字符和连续连字符。
- 不对 topic_key 做隐式 lower-case、Unicode normalization 或其他有损转换；非规范输入直接返回 `400 VALIDATION_ERROR`。服务端比较规范化格式校验后的精确键集合。
- 严格 JSON parser 必须拒绝所有重复 object key；包括 JSON escape 解码后相同的重复键。不得采用 first-value-wins 或 last-value-wins。

## 9. 不变约束与授权边界

- L-007 D-01～D-18、L-008 原义不变；本补丁不新增负责人决策。
- 正式 OA D-009 请假审批阈值与五态完全不变；不修改正式 OA RBAC、正式任务书、V2.0 基线、九张核心表或正式数据库。
- P1-01 DEV-Q05/Gold 冲突仍留 P01-03；本轮不读取或修改数据集、Gold、Manifest。
- 不定义物理表数量、SQL 类型、DDL、数据库隔离级别或实际锁 SQL。
- 本补丁不代表 W/RACE 测试已执行，不构成技术契约冻结、P01-03/P01-04/P02 授权、模型安装授权、数据库操作授权、付费 API 授权或正式 OA 变更授权。
