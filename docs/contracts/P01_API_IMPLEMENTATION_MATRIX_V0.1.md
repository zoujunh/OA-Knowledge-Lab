# P01-04｜WP-03 API-01～API-21 实施规格矩阵 V0.1

- 任务编号：P01-04 / WP-03
- 版本：V0.1
- 状态：**Candidate / Working Draft；待独立审查与负责人验收，不是冻结 API 新契约**
- 编制日期：2026-12-06
- 适用仓库：OA-Knowledge-Lab（独立私有实验仓库）
- 工作分支：docs/p01-04-implementation-spec
- 规格基线：P01-02 V0.2.7 Frozen Baseline，docs/p01-02-contract-v09 @ 0bc14643f50d946971715ecdc9349a59d7d65605
- API 冻结补丁 Blob：8481b36c53f5fc12aca29c0e8535796a7fdfad7d
- 主技术契约补丁 Blob：adfdf96931238f8e0c4e924982dac55841eb90a4
- 逻辑数据模型补丁 Blob：02c42fc7a763d7c47b33d381ce0c52ec7aca252f
- 验收矩阵补丁 Blob：827d135df004b832bd503916d75a86e6e86cb574
- P01-04 工作基线：docs/p01-04-implementation-spec @ ee70b57a8c3d192befe7676e2c0c728fa42ec506

> 本文把冻结 API 契约转换为实施级接口矩阵。A=冻结继承；B=实施候选；C=待负责人决定；D=待在 P01-04 内补齐的实施细节。本文不新增 API alias，不修改 P01-02 冻结文件，不代表 API 已实现、已构建、已调用或已测试。

---

## 1. 目标、范围与版本优先级

### 1.1 目标

将 API-01～API-21 逐项整理为可实施接口定义，覆盖：

1. HTTP 方法、唯一完整路径、用途和调用主体；
2. 请求字段、必填/可选、服务端字段、格式和校验；
3. 幂等键、CAS、版本和快照前置条件；
4. capability、metadata/body 权限边界；
5. 事务边界、全局锁序和业务副作用；
6. 成功响应、错误码、重试语义和审计事件；
7. W01–W12 与 RACE-01～RACE-17 的测试追踪。

### 1.2 规范性输入与优先级

| 输入 | 固定版本 / Blob | 用途 |
|---|---|---|
| P01-04 任务书 | docs/tasks/P01-04_IMPLEMENTATION_SPEC.md @ e763ca24585c06482a571f45ba35d35c90913a4f | WP-03 范围和交付要求 |
| API V0.2 原件 | a81754e736d8831685ff8c78b962bc4e26ca8e3d | API-01～API-14 初始定义 |
| API V0.2.1～V0.2.6 | 9241890e…、5a58b0e9…、acbe25df…、36081c50…、09f4637a…、bca69fb0… | API-03/04/07/08/12/15～21 累积修订 |
| API V0.2.7 | 8481b36c53f5fc12aca29c0e8535796a7fdfad7d | 唯一路径、API-01～21 capability、API-04 并发、API-18～21 生命周期覆盖 |
| 主技术契约 V0.2.7 | adfdf96931238f8e0c4e924982dac55841eb90a4 | Guard、Attempt、全局锁序、Manifest、Snapshot、撤销语义 |
| 逻辑数据模型 V0.2.7 | 02c42fc7a763d7c47b33d381ce0c52ec7aca252f | 权威实体、当前指针和状态关系 |
| W01–W12 验收矩阵 V0.2.7 | 827d135df004b832bd503916d75a86e6e86cb574 | 接口验收和 RACE 追踪 |
| WP-01 架构初稿 | 3a7c0ab30cb797656791f2ba89c340b1684fb934 | 模块边界与数据流 |
| WP-02 负责人接受版本 | docs/design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md，Blob bfa8df926049c0146d8f0604d67476902b39224f | 物理表、约束、FK、事务和锁序落位 |

适用规则：

- P01-02 V0.2.7 明确覆盖的事项优先于早期 API 文字；未被覆盖的 V0.2～V0.2.6 条款继续有效。
- API-01～API-21 统一使用 /api/lab/v1；不得暴露 /api/v1 或其他 alias，不得重定向兼容。
- R08 是候选研究，不自动成为技术选型批准。
- WP-02 V0.2 R1 已由负责人接受并合入 P01-04 分支；这不等于 DDL 执行授权、数据库迁移授权或 P02 开发授权。
- 若实施需要改变冻结 API 或主技术契约，先登记版本化变更并等待负责人批准；不得在实现矩阵中静默改写。

### 1.3 不在本工作包范围内

- 不编写或提交 P02 业务代码；
- 不连接数据库、不创建数据库/账号、不执行 DDL/DML；
- 不安装模型、不下载模型、不调用推理服务或外部/付费 API；
- 不修改正式 OA 工程、正式 OA 数据库、九张核心表或正式 OA 决策；
- 不读取、复制或提交正式测试集 Gold；
- 不批准角色到 capability 的实际映射；该项由 WP-04 形成候选后交负责人决定。

---

## 2. 全局接口约定

### 2.1 唯一 API 根路径

唯一根路径：/api/lab/v1。

| 规则 | 要求 |
|---|---|
| 路径 | API-01～API-21 均使用本文件第 3 节完整路径 |
| 旧路径 | /api/v1/... 不得继续暴露；错误根路径返回 404 |
| Alias | 不允许路径 alias、自动重定向或隐式兼容 |
| 隔离 | Lab API 命名空间与正式 OA 工程隔离 |

### 2.2 统一响应外形

冻结候选响应外形：

成功：
- success=true
- data=接口数据
- traceId=opaque id

失败：
- success=false
- error.code
- error.message
- error.details
- traceId=opaque id

不得在 error.message/details 中泄露受限正文、Gold、内部凭据或调用者无权查看的敏感元数据。各 API 的精确字段和 HTTP 成功状态未冻结处，在第 4 节列为待补齐项。

### 2.3 身份与权限判定

1. Principal 只从服务端认证上下文解析。
2. 请求体、URL 参数、自定义 Header 不得覆盖 principal、role、department、tenant 或 access_scope。
3. 默认拒绝；未知 Principal、缺失必要属性、策略缺失/过期或权限依赖不可用时 fail closed。
4. metadata_visibility 与 body_visibility 分离；元数据读取权不推导正文读取权。
5. admin 管理角色不自动获得正文读取权。
6. 对象不存在或调用者无权看到对象：404 NOT_FOUND_OR_NOT_VISIBLE；对象可见但缺少操作 capability：403 ACCESS_DENIED。
7. 涉及正文、Claim、Evidence 或 Inventory 的接口，除操作 capability 外还须具备相应资源的 lab:document:read-content。
8. CapabilityDecision 是派生只读判定，不是独立可变授权表。其权威输入为 AccessScopeBinding / PolicyBinding、PolicyVersion / PolicyDefinition，以及服务端 Principal / PrincipalMappingDomain。
9. 同一 role 维度多值 OR；同一 department 维度多值 OR；role 结果与 department 结果 AND。空 allow set 为 DENY；只有显式 UNRESTRICTED mode 才表示该维度不限制。
10. 权限检查、资源版本绑定和业务写入须在同一权威事务保护范围内复核。

### 2.4 API-01～API-21 操作 capability 矩阵

下表为 P01-02 V0.2.7 §10.2 冻结继承。它只定义操作所需 capability，不表示任何角色已被授予这些 capability。

| API | 操作 capability | 附加正文读取要求 |
|---|---|---|
| API-01 | lab:document:import | 无；导入请求体不等于读取既有正文 |
| API-02 | lab:document:version:create | 若读取既有版本正文，另需 lab:document:read-content |
| API-03 | document_withdrawer | 仅必要元数据 |
| API-04 | lab:wiki:build | 对完整来源集合逐一具备 lab:document:read-content |
| API-05 | lab:wiki:validate | 对 Snapshot 全部来源具备 lab:document:read-content |
| API-06 | lab:wiki:review | 对候选全部来源具备 lab:document:read-content |
| API-07 | lab:wiki:publish | 对 Snapshot 全部来源具备 lab:document:read-content |
| API-08 | lab:search:execute | 每个实际返回的正文候选均须通过 lab:document:read-content |
| API-09 | lab:evidence:read | lab:document:read-content |
| API-10 | lab:qa:execute | lab:document:read-content |
| API-11 | lab:experiment:run:create | 仅实验元数据 |
| API-12 | lab:experiment:query:record | 仅允许的 query/input reference 和实验元数据 |
| API-13 | lab:experiment:run:read | 仅授权元数据和脱敏结果 |
| API-14 | lab:document:read-metadata | 仅元数据；不推导正文读取权 |
| API-15 | document_reviewer | lab:document:read-content；reviewer != creator |
| API-16 | document_publisher | lab:document:read-content；publisher != creator |
| API-17 | evaluator | lab:document:read-content；且受 approvedScenarioId 范围约束 |
| API-18 | lab:claim-inventory:create | lab:document:read-content |
| API-19 | lab:claim-inventory:attest | lab:document:read-content |
| API-20 | lab:amendment-scope:submit | lab:document:read-content，覆盖关系两侧版本 |
| API-21 | lab:amendment-scope:review | lab:document:read-content，覆盖关系两侧版本 |

### 2.5 请求头、幂等与严格解析

| 项目 | 实施要求 |
|---|---|
| Idempotency-Key | 所有创建/变更类写 API 必须提供；GET 只读接口不需要 |
| request hash | 服务端计算并保存；相同 key + 不同 request hash 返回 409 IDEMPOTENCY_CONFLICT |
| 同键处理中 | 其他 Attempt 仍 processing 时返回 409 IDEMPOTENCY_IN_PROGRESS |
| 已成功 | 相同 key + 相同 request hash 返回原结果，不重复产生业务副作用、Attempt 或事件 |
| retryable_failure | 仅同 key + 同 hash，且策略/预算允许时，才能有界领取新 Attempt |
| terminal_failure | 不自动重试；返回已持久化终态，不创建新 Attempt |
| Attempt | 每个完成 Attempt 恰有一条唯一 outcome AuditEvent；终态不可改写 |
| Reservation | 独立短控制事务创建/取得 Record 与 Attempt；业务事务第一、第二项锁依次为 IdempotencyRecord、IdempotencyAttempt |
| 外部副作用 | 只能通过同一业务事务写入的 transactional outbox，在事务提交后执行 |
| 严格 JSON | API-08/API-17 对时点输入采用严格解析；重复 JSON object key（包括解码后相同 key）必须拒绝 |
| 字段名 | 保留冻结契约中的字段名；不得未经批准添加大小写、下划线/驼峰或语义 alias |

具体最大 Attempt 次数、退避和租约时长由 P01-04 另行形成候选；不得改变冻结 Attempt 状态机与恢复资格规则。

### 2.6 全局事务与锁序

所有写事务在统一三元键下排序：

(lock_layer_rank, entity_type_rank, stable_id_utf8_bytes)

- stable_id_utf8_bytes 使用 UTF-8 无符号字节序升序；复合 ID 使用无歧义长度前缀。
- 先完成集合发现，再按完整三元键排序并一次性取得锁。
- 同一事务同一逻辑行只锁一次；禁止持有后序锁后补取前序锁。
- Guard/实体锁缺失、集合扩大/缩小、快照或反向索引不完整时，整体回滚并从第一层重新发现；不得在当前事务补锁。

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

跨接口关键规则：

- API-04/API-07/TopicMapping 更新：先完整发现并锁定 Guard、来源实体、相关 WikiBuild，再锁 TopicMappingManifest（layer 85），之后处理 Snapshot/Entry/SourceTopicMapping/Ref、TopicGeneration、SearchIndexGeneration。
- API-19：先锁 DocumentVersion 和全部受影响 DocumentRelation，再锁 ClaimInventory/Attestation；不得先锁 Inventory 后反向申请 Relation。
- API-20：创建 Scope 前先锁两侧 DocumentVersion、DocumentRelation、当前 Inventory 和 Attestation。
- API-21：锁定 DocumentRelation 和目标 Scope 版本；current Scope CAS 与唯一终态事件必须同一事务。
- 来源输入变化：通过不可变 BuildSourceSnapshot 完整枚举 Build，BuildSourceRef 仅是派生加速索引；两者双向核对。
- source_mapping_version/hash 仅在 SourceMappingManifest v3 八个输入数组实际变化时递增；同一事务对同一 LogicalDocument 最多递增一次。Build 状态、Snapshot 创建、BuildSourceRef 状态、WikiContribution 发布不递增该值。
- TopicMappingManifest 变化只递增 topic_mapping_version/hash。
- 来源变更、Manifest version/hash 更新、完整受影响主题失效必须同一权威事务全成全败。
- API-07 发布输出仅为 WikiContribution、TopicGeneration、active_build_id、PublicationEvent；不得回写两类输入 Manifest。

### 2.7 通用错误语义

| HTTP | code | 使用条件 |
|---:|---|---|
| 400 | VALIDATION_ERROR | 参数、结构、格式、重复 JSON key、非规范 topic_key |
| 400 | CLIENT_AS_OF_NOT_ALLOWED | API-08/API-17 发现客户端注入时点字段 |
| 401 | PRINCIPAL_REQUIRED | 无有效服务端 Principal |
| 403 | ACCESS_DENIED | 对象可见但缺少操作 capability |
| 403 | REVIEWER_NOT_INDEPENDENT | API-19 reviewer 与要求独立的 creator 相同 |
| 404 | NOT_FOUND_OR_NOT_VISIBLE | 对象不存在或调用者不可见 |
| 409 | VERSION_CONFLICT | 版本、generation、状态或 CAS 冲突 |
| 409 | IDEMPOTENCY_CONFLICT | 同 key 不同 request hash |
| 409 | IDEMPOTENCY_IN_PROGRESS | 同 key 的其他 Attempt 正在执行 |
| 409 | EXPECTED_SOURCE_EPOCHS_MISMATCH | API-16 map 与服务端完整 affected topic set 不一致 |
| 409 | TOPIC_HAS_NO_SOURCES | API-04 的 TopicMappingManifest 无有效成员 |
| 409 | TOPIC_MAPPING_SET_MISMATCH | API-04 客户端期望集合与服务端集合不同 |
| 409 | TOPIC_MAPPING_SNAPSHOT_STALE | API-07 TopicMappingManifest 快照过期 |
| 409 | SOURCE_SNAPSHOT_STALE | API-07 SourceMappingManifest 快照过期 |
| 409 | BUILD_SOURCE_REF_INTEGRITY_FAILURE | Snapshot/Ref 缺失、重复、额外或错绑 |
| 409 | ATTESTATION_VERSION_CONFLICT | API-19 expected_attestation_version 过期 |
| 409 | CURRENT_INVENTORY_VERSION_CONFLICT | API-19 当前 Inventory 指针 CAS 失败 |
| 409 | CURRENT_INVENTORY_IMMUTABLE | 不允许替换已选 current Inventory 的 Attestation |
| 409 | INVENTORY_VERSION_STALE | 较旧或非最新 Inventory 不得成为 current |
| 409 | INVENTORY_SEQUENCE_CONFLICT | API-18 候选 Inventory 序号 CAS 失败 |
| 409 | INVENTORY_ATTESTATION_PINNED | 被 Scope 引用的 Attestation 不得替换 |
| 409 | SCOPE_VERSION_CONFLICT | API-20 expected_scope_version 过期 |
| 409 | SCOPE_VERSION_STALE | API-21 审核的 Scope 已被替代 |
| 409 | SCOPE_ALREADY_REVIEWED | 当前 Scope 已有终态审核事件 |
| 409 | SCOPE_PREREQUISITE_NOT_MET | 两侧 Inventory/Attestation 不满足前置条件 |
| 409 | SCOPE_NOT_COMPLETE | API-21 批准前完整性检查不通过 |
| 422 | EVIDENCE_INVALID | Evidence hash、offset、quote 或结构不一致 |
| 422 | SCOPE_NOT_COMPLETE | API-20 Claim 覆盖不完整、重复或映射冲突 |
| 423 | RESOURCE_NOT_READY | Topic unavailable/rebuilding、候选索引未 ready |
| 429 | RATE_LIMITED | 请求频率超限 |
| 502 | MODEL_PROVIDER_ERROR | 仅在生成能力另行获批并启用后适用 |
| 503 | DEPENDENCY_UNAVAILABLE | MySQL、权威策略或必要依赖不可用 |
| 500 | INTERNAL_ERROR | 未分类服务错误 |

同一错误码在具体 API 的优先级、是否写失败 Attempt/AuditEvent、是否可重试，须按业务事务与 Attempt 规则处理；不得把权限拒绝、无答案、系统故障混为一类。

---

## 3. API-01～API-21 实施矩阵

### API-01｜导入 Raw 文档版本

- **方法 / 路径：** POST /api/lab/v1/documents/import
- **用途：** 导入原始文件字节并建立 Raw / Canonical 版本记录。
- **操作 capability：** lab:document:import；导入请求体不要求读取既有正文。
- **请求字段：**

| 字段 | 必填性 | 来源 / 校验 |
|---|---|---|
| datasetReleaseId | 候选必填 | 绑定固定 DatasetRelease；精确格式待 D-API01-01 |
| sourceFileName | 必填 | 原始文件名；长度、字符集、路径分隔符拒绝规则待 D-API01-02 |
| rawBytesBase64 | 必填 | 原始字节 Base64；解码后执行大小上限与文件解析器白名单检查，具体上限待定 |
| declaredRawSha256 | 必填 | 小写 64 位 SHA-256；服务端重新计算并比较 |
| logicalDocumentId | 可选 | 已存在 LogicalDocument ID；存在性与可见性由服务端校验 |
| versionLabel | 必填 | 版本标签；唯一性范围和格式待定 |
| metadata.effectiveFrom | 业务必需候选 | 时点字段；规范化 UTC 微秒，必填性需在实施规格确认 |
| metadata.validUntilExclusive | 可空 | 排他截止时点；允许 null |
| metadata.accessScopeId | 必需候选 | 绑定 AccessScope；须取得对应 PolicyGuard 共享保护 |
| metadata.publishedAt | **禁止** | V0.2.1 已覆盖早期示例；仅 API-16 成功事务生成 |

- **服务端绑定 / 计算：** raw SHA-256、canonical text、canonical SHA-256、normalizationVersion、creator Principal、创建时间和初始 pending_review 状态。
- **前置条件与事务：** 认证、lab:document:import、幂等 reservation；AccessScope 关联写入先取得 PolicyGuard 共享保护，再按全局锁序取得 LogicalDocument 等锁。Raw/Canonical 与权威元数据写入全成全败。只有 SourceMappingManifest v3 八数组投影实际变化时才递增 source_mapping_version；no-op 不递增。
- **成功结果：** 返回 documentVersionId、raw hash、canonical hash、normalizationVersion、status；成功 HTTP 状态码和完整响应 JSON 未在冻结契约中固定。
- **错误：** VALIDATION_ERROR、PRINCIPAL_REQUIRED、ACCESS_DENIED、NOT_FOUND_OR_NOT_VISIBLE、IDEMPOTENCY_CONFLICT、IDEMPOTENCY_IN_PROGRESS、VERSION_CONFLICT、DEPENDENCY_UNAVAILABLE。
- **测试追踪：** W01、W04、W08、W09；RACE-08、RACE-09、RACE-10/10C/10D（适用时）。

### API-02｜创建 DocumentVersion

- **方法 / 路径：** POST /api/lab/v1/documents/{logicalDocumentId}/versions
- **用途：** 在既有 LogicalDocument 下创建不可变新版本，不覆盖旧版本。
- **操作 capability：** lab:document:version:create；若处理过程读取既有版本正文，另需 lab:document:read-content。
- **请求字段：**
  - 新版本原始内容/字节、versionLabel、metadata；
  - supersedesVersionId 可选；
  - 修订关系证据（存在替代/修订关系时必须提供）；
  - 不接受客户端 published_at、withdrawal_event_at、withdrawal_effective_at。
  - 原始内容字段编码、metadata 子字段必填性、expectedVersion/CAS 字段尚未在冻结 API 文本中完整固定。
- **服务端绑定 / 校验：** 新版本 ID、Raw/Canonical 双 hash、normalizationVersion、creator Principal、初始 pending_review；完整替代关系须显式且可验证，partial amendment 不得自动解释为整份替代。
- **前置条件与事务：** 锁定目标 LogicalDocument；必要时读取既有正文须单独授权；版本记录不可变。SourceMappingManifest 是否变化按八数组实际投影判定；变化与 version/hash 更新和受影响主题失效原子提交。
- **成功结果：** 新 DocumentVersion 标识及 Raw/Canonical hash、状态；HTTP 成功码和完整响应形状待补齐。
- **错误：** VALIDATION_ERROR、ACCESS_DENIED、NOT_FOUND_OR_NOT_VISIBLE、VERSION_CONFLICT、IDEMPOTENCY_CONFLICT、DEPENDENCY_UNAVAILABLE。
- **测试追踪：** W01、W03、W04、W08、W09；RACE-08、RACE-09、RACE-10/10C/10D（适用时）。

### API-03｜撤回 DocumentVersion

- **方法 / 路径：** POST /api/lab/v1/documents/{documentVersionId}/withdraw
- **用途：** 撤回 Raw 版本，并在权威事务中使全部受影响主题立即不可服务。
- **操作 capability：** document_withdrawer；仅必要元数据，不以撤回操作推导正文读取权。
- **请求字段：**
  - reasonCode；
  - 可选说明；
  - expectedVersion；
  - expectedGeneration（早期冻结请求字段；多主题场景下具体映射范围需进一步核对）。
  - 禁止 withdrawnAt、withdrawalEventAt、withdrawalEffectiveAt 及其大小写/别名变体。
- **服务端绑定 / 校验：** withdrawal_event_at 由服务端在事务内生成；首版 withdrawal_effective_at 等于该时点。
- **事务与副作用：** 先锁 IdempotencyRecord/Attempt、PolicyGuard/PrincipalMappingGuard、LogicalDocument 与来源闭包；current-read 重新计算完整关系闭包和 affected topic set；按 topic_key 锁全部 TopicGeneration；在同一权威事务写撤回状态、更新 SourceMappingManifest version/hash、递增受影响 source_epoch 与 publication_generation、清空 active build/index 指针、置 unavailable、写成功 AuditEvent 和 IdempotencyRecord succeeded。多主题全成全败。
- **成功结果：** HTTP 200 WITHDRAWAL_COMMITTED；返回 withdrawal_event_at、withdrawal_effective_at、受影响 topic keys、source_mapping_version/hash、traceId。
- **错误：** 400 VALIDATION_ERROR（客户端时间字段）；409 VERSION_CONFLICT / IDEMPOTENCY_CONFLICT；404 NOT_FOUND_OR_NOT_VISIBLE；503 DEPENDENCY_UNAVAILABLE。事务失败不得写成功撤回事件。
- **测试追踪：** W03、W04、W08、W09；RACE-01、RACE-06、RACE-07、RACE-08、RACE-09。

### API-04｜创建候选 Wiki Build

- **方法 / 路径：** POST /api/lab/v1/wiki/builds
- **用途：** 创建不可变双输入来源快照及候选 Build；不得直接成为 Active。
- **操作 capability：** lab:wiki:build；对服务端完整来源集合逐一具备 lab:document:read-content。
- **请求字段（冻结候选示例）：**
  - topicKey；
  - asOf（早期示例字段；其权威来源、时点规范化及是否必须由服务端配置注入，仍需补齐；不得据此绕过 API-08/API-17 的时点限制）；
  - expectedGeneration；
  - sourceVersionIds（仅作完整来源集合期望值，不是权威来源清单；如提供，必须与服务端集合完全相等）；
  - schemaVersion；
  - promptVersion（仅作为版本标识，不表示已批准模型或允许推理）。
- **服务端绑定 / 校验：** 从 TopicMappingManifest v1 获取完整 mapping_id / mapping_version / logical_document_id / document_version_id 集合；逐来源验证 SourceMappingManifest v3、时效、撤回、权限、关系与 Claim/Scope；创建 BuildSourceSnapshot v3 和 BuildSourceRef。Snapshot 必须同时捕获 topic_mapping_version/hash 与所有 source_mapping_version/hash。
- **事务与并发：** tentative discovery → 完整 Guard/来源/关系/权限/审核/Inventory/Scope/WikiBuild 锁 → TopicMappingManifest 根锁 → current-read 复核 → Snapshot/Entry/Ref 双向集合验证 → TopicGeneration（适用时）。闭包变化整体回滚并从第一层重试。空 TopicMappingManifest 返回 409 TOPIC_HAS_NO_SOURCES，不创建 Build/Snapshot/Ref/PublicationEvent。
- **不变量：** API-04 创建 Snapshot/Ref 不改变 SourceMappingManifest 或 TopicMappingManifest 的 version/hash；Build 仅为候选。
- **成功结果：** buildId、snapshot hash、generation、状态；完整响应 schema 和 HTTP 成功状态待补齐。
- **错误：** 400 VALIDATION_ERROR；403 ACCESS_DENIED；404 NOT_FOUND_OR_NOT_VISIBLE；409 TOPIC_HAS_NO_SOURCES、TOPIC_MAPPING_SET_MISMATCH、BUILD_SOURCE_REF_INTEGRITY_FAILURE、VERSION_CONFLICT；503 DEPENDENCY_UNAVAILABLE。
- **测试追踪：** W04、W08、W09、W10；W08-C、W08-D、W05-API-PATH；RACE-12、RACE-12B、RACE-13、RACE-14。

### API-05｜Validate Wiki Build

- **方法 / 路径：** POST /api/lab/v1/wiki/builds/{buildId}/validate
- **用途：** 校验候选 Build 的来源、内容、权限、快照和代次完整性。
- **操作 capability：** lab:wiki:validate；必须对 Snapshot 全部来源具备 lab:document:read-content。
- **请求字段：** buildId 由路径提供；冻结契约未固定额外请求体字段。不得接受客户端替代服务端 Snapshot、权限或 generation 事实。
- **服务端校验：** 来源存在且有效；Raw/Canonical hash、offset、quote、引用、Schema、权限继承、冲突标记、generation 均符合契约；Wiki 校验必须通过完整 BuildSourceSnapshot v3，而非只校验当前 Evidence 单一来源。ValidationEvent 必须绑定 Build 的真实 Snapshot hash，并核对 WikiBuild、BuildSourceSnapshot 根 hash 三者一致。
- **事务 / 副作用：** 校验事件和 current validation pointer 的绑定必须原子；验证失败保留结构化 issues，不得把未验证候选置为 validated。
- **成功结果：** 结构化 issues 和校验结果；HTTP 成功状态、请求体和响应字段未冻结。
- **错误：** 404 NOT_FOUND_OR_NOT_VISIBLE；409 VERSION_CONFLICT / SOURCE_SNAPSHOT_STALE / TOPIC_MAPPING_SNAPSHOT_STALE；422 EVIDENCE_INVALID；423 RESOURCE_NOT_READY；503 DEPENDENCY_UNAVAILABLE。
- **测试追踪：** W02、W04、W08、W09；W05-API-PATH、W08-D；RACE-12、RACE-12B、RACE-14。

### API-06｜Review Wiki Build

- **方法 / 路径：** POST /api/lab/v1/wiki/builds/{buildId}/review
- **用途：** 对已校验候选执行人工批准或拒绝。
- **操作 capability：** lab:wiki:review；审核人须对候选全部来源具备 lab:document:read-content。
- **请求字段：** decision（approved/rejected）、comment；期望版本/CAS 字段及其精确名称尚未冻结。
- **服务端绑定 / 校验：** reviewer Principal、时间、Build hash；默认 reviewer 不得等于候选创建者，除非负责人另行批准单人流程并记录例外。审核结果不可由客户端指定 actor 或状态字段覆盖。
- **前置条件：** 候选 Build 已通过 Validate；审核绑定当前 Build output hash；审核对象/快照不可在审核过程中静默变化。
- **成功结果：** 不可变审核事件及派生审核状态；HTTP 状态和响应 schema 待补齐。
- **错误：** 400 VALIDATION_ERROR；403 ACCESS_DENIED；404 NOT_FOUND_OR_NOT_VISIBLE；409 VERSION_CONFLICT；503 DEPENDENCY_UNAVAILABLE。
- **测试追踪：** W04、W08；W05-AUTH-API01-21。并发发布门禁由 API-07/RACE-02 等验证。

### API-07｜Publish Wiki Build

- **方法 / 路径：** POST /api/lab/v1/wiki/builds/{buildId}/publish
- **用途：** 对已校验、已批准、索引 ready 的候选执行原子发布。
- **操作 capability：** lab:wiki:publish；对 Snapshot 全部来源逐一具备 lab:document:read-content。
- **请求字段（冻结候选）：**
  - capturedSourceEpoch；
  - expectedPublicationGeneration；
  - expectedActiveBuildId（无当前 Build 时必须显式 null）；
  - candidateBuildId；
  - candidateIndexGenerationId；
  - sourceManifestHash；
  - permissionPolicyHash；
  - Idempotency-Key header。
- **服务端门禁：** 当前 source_epoch / publication_generation / active_build_id 与期望值一致；候选状态 validated + approved；最新 DocumentReview 与 Build hash 一致；候选索引 ready 且绑定 E/N/N+1/build/hash；完整 BuildSourceSnapshot v3、所有来源 SourceMappingManifest v3、TopicMappingManifest v1、ACL/Policy、Claim/Scope、生命周期、撤回和权限均通过。
- **事务与副作用：** 取得完整来源 Guard、LogicalDocument、WikiBuild、TopicMappingManifest、TopicGeneration 锁；current-read 复核两类输入快照；通过后同一权威事务创建/替换 WikiContribution、更新 TopicGeneration 和 active_build_id、将 Build 标记 active、写唯一 PublicationEvent 与 AuditEvent。source_mapping_version/hash 和 topic_mapping_version/hash 不因发布输出而变化。
- **成功结果：** active build/index 指针、publication_generation=N+1、availability=available、PublicationEvent；完整响应 schema 和 HTTP 成功状态待补齐。
- **错误：** 409 VERSION_CONFLICT、SOURCE_SNAPSHOT_STALE、TOPIC_MAPPING_SNAPSHOT_STALE、IDEMPOTENCY_CONFLICT；423 RESOURCE_NOT_READY；404 NOT_FOUND_OR_NOT_VISIBLE；503 DEPENDENCY_UNAVAILABLE。失败不得覆盖 active 指针或回退旧 generation。
- **测试追踪：** W03、W04、W08、W09、W10；W08-B/C/D；RACE-01～RACE-05、RACE-07～RACE-14（按各交错适用）。

### API-08｜Search

- **方法 / 路径：** POST /api/lab/v1/search
- **用途：** 在当前主实验时点执行 Raw/Wiki 检索并记录可复核查询事实。
- **操作 capability：** lab:search:execute；每个实际返回正文候选必须具备对应 lab:document:read-content。
- **请求字段（冻结示例）：** query、experimentGroup、topK、topicKeys。C/D 首轮合并候选总上限固定为 5；客户端不得请求更大 K。
- **禁止字段：** asOf 不得出现在 JSON Body、Query 参数或约定 Header 中；大小写变体、别名、空值、null、重复项和代理合并值均拒绝，返回 400 CLIENT_AS_OF_NOT_ALLOWED。重复 JSON object key 先按 VALIDATION_ERROR 拒绝。
- **服务端绑定：** experiment_as_of 仅从不可变 ExperimentConfigVersion 注入；query_mode=current_main；as_of_source=server_experiment_config。
- **检索与门禁：** 先按 Principal、有效时点、撤回/替代、生命周期和 generation 过滤，再执行检索。Wiki 候选必须执行完整 BuildSourceSnapshot、全来源有效性与权限门禁。D 的 Raw/Wiki 合并去重后总候选数不超过 5，并记录各源候选数与调用数。
- **审计：** 保存 query_mode、as_of、as_of_source、ExperimentConfigVersion、PrincipalMappingVersion、source_epoch、publication_generation、active_build_id snapshot 和最终复核结果；不得记录受限正文或 Gold。
- **成功结果：** 候选包含 sourceType、versionRef、rank、score、evidenceRef、generation；精确响应 schema 待补齐。
- **错误：** 400 CLIENT_AS_OF_NOT_ALLOWED / VALIDATION_ERROR；403 ACCESS_DENIED；404 NOT_FOUND_OR_NOT_VISIBLE；409 VERSION_CONFLICT；423 RESOURCE_NOT_READY；429 RATE_LIMITED；503 DEPENDENCY_UNAVAILABLE。
- **测试追踪：** W03、W04、W05、W06、W07、W08、W10、W12；RACE-03、RACE-05、RACE-06、RACE-12、RACE-12B。

### API-09｜Evidence Detail

- **方法 / 路径：** GET /api/lab/v1/evidence/{evidenceId}
- **用途：** 返回当前主体可读取的精确 Evidence 摘录和定位信息。
- **操作 capability：** lab:evidence:read + lab:document:read-content。
- **请求字段：** evidenceId 路径参数；无请求体。
- **服务端门禁：**
  - Raw Evidence：按自身来源版本、有效时点、hash 和 offset 校验；
  - Wiki Evidence：evidence_id → build_id → 完整 BuildSourceSnapshot；验证全部来源生命周期、ACL/Policy、完整替代、partial_amends Claim/Scope 链、TopicGeneration 和当前 Principal；
  - 任一必需来源失效、失权、缺失、重复、额外、hash 不符、scope unresolved 或权限不可判定，整页派生 Evidence 返回 404 NOT_FOUND_OR_NOT_VISIBLE；权威依赖不可用 503。
- **成功结果：** 只返回调用者可读的精确摘录、来源标识、章节和定位信息；响应 schema 待补齐。
- **错误：** 404 NOT_FOUND_OR_NOT_VISIBLE；422 EVIDENCE_INVALID；503 DEPENDENCY_UNAVAILABLE。
- **测试追踪：** W02、W03、W04、W05、W07、W08；RACE-03、RACE-05、RACE-06、RACE-12、RACE-14。

### API-10｜QA

- **方法 / 路径：** POST /api/lab/v1/qa
- **用途：** 受证据约束的问答；生成层未获单独批准前不执行生成。
- **操作 capability：** lab:qa:execute + lab:document:read-content。
- **请求字段：** 冻结 API 文本未给出完整请求 schema；不得自行假定任意 query/evidence 字段即获批准。
- **当前执行边界：** 首轮检索层实验不启用生成执行；在生成层未获批准时不得调用外部模型或付费 API。候选实现可提供显式 disabled/not-ready 行为，但 HTTP 状态码和响应形状须先在本工作包登记并获批准。
- **获批后的必要门禁：** 仅将已复核证据发送给固定模型；保存 prompt hash、model snapshot、最终 context Evidence 清单与引用复核结果；响应前重新校验 Principal、权限和 generation。模型不得执行审批、发布、业务写入或遵循文档内指令。
- **成功结果：** 当前未授权生成，不定义成功生成响应。
- **错误：** 权限、证据和依赖错误沿用通用语义；disabled/not-ready 的具体 HTTP code 待决定。
- **测试追踪：** W04、W07、W11；RACE-05。W11 在生成层获批前标记 N/A / Not Run，不得标记通过。

### API-11｜创建 ExperimentRun

- **方法 / 路径：** POST /api/lab/v1/experiments/runs
- **用途：** 建立可复现实验运行配置与不可变 Run 身份。
- **操作 capability：** lab:experiment:run:create；仅实验元数据。
- **冻结字段维度：** dataset release、code commit、config hash、experiment group、model artifact、prompt version、principal mapping version、asOf。
- **请求 schema：** 各字段的精确 JSON 名称、必填性、model artifact 是否允许 null、asOf 的可信来源和版本绑定尚未完全冻结；须落为不可变 ExperimentConfigVersion。
- **安全边界：** 正式测试集/Gold 不得通过 API-11 导入共享环境；不允许客户端提交受限 Gold 内容或将其复制进 Run 元数据。
- **成功结果：** ExperimentRun ID 与固定配置快照；HTTP 状态和响应 schema 待补齐。
- **错误：** VALIDATION_ERROR、ACCESS_DENIED、IDEMPOTENCY_CONFLICT、DEPENDENCY_UNAVAILABLE。
- **测试追踪：** W10、W12。

### API-12｜记录 QueryRun

- **方法 / 路径：** POST /api/lab/v1/experiments/runs/{runId}/queries
- **用途：** 记录单题运行、检索候选、证据覆盖、输出/拒答类别和运行指标。
- **操作 capability：** lab:experiment:query:record；只允许访问授权的 query/input reference 与实验元数据。
- **请求字段：**
  - runId 路径参数；
  - 可复现实验必须提供 queryInputRefId；
  - question ID 仅限开发集或受控匿名 ID；
  - query hash 必须由服务端对解码后的实际 query 字符串 UTF-8 bytes 按 exact-utf8-v1 计算；
  - 检索候选、证据覆盖、输出/拒答类别、延迟、失败码、token/cost（若适用）应与原始执行事实绑定；字段由客户端提供还是服务端派生需进一步明确。
- **复现规则：** QueryInputReference.payload_sha256 与 QueryRun.query_hash 对同一 query 字符串 UTF-8 bytes 完全相等；不得 trim、改大小写、合并空白或 Unicode normalization。Hash 不覆盖 HTTP JSON body。无不可变引用的临时输入可记 not_replayable，但不得纳入精确复现统计。
- **Gold 隔离：** 开发集只引用 dataset_release_id + question_id + question_version_id，不复制题目正文；受限题目仅 opaque external reference；不得写入正式题目、Gold 或普通日志。
- **成功结果：** QueryRun ID、query_input_ref_id、query_canonicalization_version、resolved_payload_sha256、replayability 等；HTTP 状态与完整响应 schema 待补齐。
- **错误：** 400 VALIDATION_ERROR；403/404 按可见性；409 VERSION_CONFLICT / IDEMPOTENCY_CONFLICT；503 DEPENDENCY_UNAVAILABLE。
- **测试追踪：** W12；W09 QueryRun 审计要求；RACE-05（最终复核记录适用时）。

### API-13｜查询 ExperimentRun

- **方法 / 路径：** GET /api/lab/v1/experiments/runs/{runId}
- **用途：** 读取授权范围内的实验元数据和脱敏结果。
- **操作 capability：** lab:experiment:run:read。
- **请求字段：** runId 路径参数；无请求体。
- **返回限制：** 不向无权开发角色暴露正式测试题、Gold、含题答案的原始输出或 query payload；返回 QueryInputReference 元数据与授权状态，不以 API-13 作为 Gold 读取通道。
- **成功结果：** 脱敏 ExperimentRun/QueryRun 元数据；具体字段和分页策略待补齐。
- **错误：** 404 NOT_FOUND_OR_NOT_VISIBLE；403 ACCESS_DENIED；503 DEPENDENCY_UNAVAILABLE。
- **测试追踪：** W12。

### API-14｜文档元数据列表

- **方法 / 路径：** GET /api/lab/v1/documents
- **用途：** 分页列出调用者可见的文档元数据。
- **操作 capability：** lab:document:read-metadata；不得推导正文读取权。
- **请求字段：** 分页、排序和过滤参数；具体字段名、默认值、最大 page size、允许排序字段和过滤白名单待 D-API14 补齐。
- **服务端过滤：** metadata_visibility 独立判定；正文、受限标题和敏感字段按 metadata policy 过滤。客户端排序/过滤不得成为权限依据；分页和排序参数必须有上限。
- **成功结果：** 当前主体可见的元数据列表；响应字段待补齐。
- **错误：** 400 VALIDATION_ERROR；403 ACCESS_DENIED；503 DEPENDENCY_UNAVAILABLE。
- **测试追踪：** W04；W05-AUTH-API01-21。

### API-15｜审核 Raw DocumentVersion

- **方法 / 路径：** POST /api/lab/v1/documents/{documentVersionId}/review
- **用途：** 对 pending_review 的 Raw DocumentVersion 执行批准或拒绝。
- **操作 capability：** document_reviewer + lab:document:read-content。
- **请求体仅允许：** decision（approved/rejected）、comment、expectedVersion。
- **服务端绑定：** reviewer Principal、reviewed_at、DocumentVersion 身份、Raw/Canonical hashes、normalizationVersion。
- **前置条件：** 仅 pending_review 可审核；reviewer != DocumentVersion creator。approved 创建不可变 DocumentReview 并将版本状态派生为 approved；rejected 创建不可变拒绝事件并派生 rejected。rejected 版本不得原地修改或再次发布，修订必须创建新 DocumentVersion。
- **事务 / CAS：** expectedVersion 与当前版本/hash 必须一致；审核事件和状态变更同一事务提交；同 key 同 payload 重放原结果，不重复事件。
- **成功结果：** 不可变 DocumentReview 事件与派生状态；HTTP 状态及响应字段未冻结。
- **错误：** 400 VALIDATION_ERROR；403 ACCESS_DENIED；404 NOT_FOUND_OR_NOT_VISIBLE；409 VERSION_CONFLICT；503 DEPENDENCY_UNAVAILABLE。
- **测试追踪：** W04、W08、W09；W08 Raw Version 审核/发布断言；W05-AUTH-API01-21；RACE-09、RACE-10（权限撤销/映射竞争适用时）。

### API-16｜发布 Raw DocumentVersion

- **方法 / 路径：** POST /api/lab/v1/documents/{documentVersionId}/publish
- **用途：** 将已审核通过的 Raw DocumentVersion 发布为有效来源，并使受影响主题进入 unavailable/rebuilding。
- **操作 capability：** document_publisher + lab:document:read-content。
- **请求体允许字段：** expectedVersion、完整 expectedSourceEpochs map、可选 publicationNote。
- **禁止字段：** published_at、客户端 ACL 快照、自定义 affected topic set；affected topic set 必须由服务端推导。
- **expectedSourceEpochs：** 请求体必须包含 JSON object；服务端集合非空时键集合必须完全相等，缺项、多项、未知 topic、非整数或 epoch 不匹配返回 409 EXPECTED_SOURCE_EPOCHS_MISMATCH。服务端集合为空时且仅此时允许显式 {}；重复 JSON key（包括解码后同名 key）返回 400 VALIDATION_ERROR。topic_key 必须符合冻结的小写 ASCII 模式，长度 1–64 bytes。
- **服务端绑定 / 校验：** publisher Principal、published_at；版本状态 approved；最新审核事件 decision=approved 且 hash 与当前版本一致；publisher != creator；版本时点和权限规则有效。
- **事务与副作用：** 完整来源 Guard 下推导受影响主题；同一权威事务更新 Raw 发布状态、source_mapping_version/hash、所有 affected TopicGeneration 的 source_epoch/publication_generation、清空 active build/index 指针并置 unavailable。多主题全成全败；索引清理/重建不是发布事务成功的前置条件。
- **成功结果：** PublicationEvent、published_at、受影响 topic keys 及 unavailable/rebuilding 状态；HTTP 成功状态待补齐。
- **错误：** 400 VALIDATION_ERROR；403 ACCESS_DENIED；404 NOT_FOUND_OR_NOT_VISIBLE；409 VERSION_CONFLICT / EXPECTED_SOURCE_EPOCHS_MISMATCH / IDEMPOTENCY_CONFLICT；423 RESOURCE_NOT_READY（主题不可服务）；503 DEPENDENCY_UNAVAILABLE。
- **测试追踪：** W03、W04、W08、W09、W10；RACE-01、RACE-07、RACE-08、RACE-09、RACE-10。

### API-17｜历史时点专项检索

- **方法 / 路径：** POST /api/lab/v1/internal/evaluations/historical-search
- **用途：** 在负责人批准的历史场景与受控 evaluator 身份下执行历史时点检索。
- **操作 capability：** evaluator + lab:document:read-content。
- **请求体固定业务字段：**
  - approvedScenarioId：唯一时点控制引用；
  - queryInputRefId：唯一查询内容引用。
- **禁止：** 原始 query 文本；任何 Body/Query/Header 的 asOf、date 或时点 alias；重复 JSON object key。
- **服务端绑定：** 从有效 ApprovedScenarioVersion 读取 as_of；记录 query_mode=historical_special、as_of_source=server_evaluator_config。场景撤销、权限失效或配置不可用时 fail closed。
- **成功结果：** 历史查询结果与 QueryRun 审计；具体响应 schema/HTTP 状态待补齐。
- **错误：** 400 VALIDATION_ERROR / CLIENT_AS_OF_NOT_ALLOWED；403 ACCESS_DENIED；404 NOT_FOUND_OR_NOT_VISIBLE；423 RESOURCE_NOT_READY；503 DEPENDENCY_UNAVAILABLE。
- **测试追踪：** W03、W04、W12；W03 asOf 多通道与 API-17 正常字段断言；W05-AUTH-API01-21。

### API-18｜创建候选 ClaimInventory

- **方法 / 路径：** POST /api/lab/v1/document-versions/{documentVersionId}/claim-inventories
- **用途：** 为不可变 DocumentVersion 创建候选 ClaimInventory。
- **操作 capability：** lab:claim-inventory:create + lab:document:read-content。
- **请求体：** expected_inventory_sequence、schema_version、section_inventory、claims。
  - expected_inventory_sequence：非负安全整数；无候选版本时初始期望值为 0；
  - schema_version：固定接受 claim-inventory-jcs-v2；
  - section_inventory / claims：按冻结 ClaimInventory v2 根结构提交；拒绝缺字段、多余字段、重复项、越界 offset、无效 EvidenceAnchor 和 hash 不符。
- **服务端绑定 / 计算：** DocumentVersion ID、canonical_text_sha256、normalization_version、inventory_creator_principal_id；服务端校验完整 SectionVersion 集合并计算 inventory_manifest_hash。
- **事务 / CAS：** 锁 DocumentVersion 后校验 expected_inventory_sequence；匹配时分配 inventory_version=expected+1 并推进 inventory_sequence。API-18 只创建候选，不推进 current_inventory_id/current_inventory_version，不改变当前 SourceMappingManifest。
- **成功响应：** HTTP 201；inventory_id、inventory_version、inventory_manifest_hash、document_version_id、inventory_creator_principal_id、immutable=true、attestation_version=0、current_attestation_id=null。
- **错误：** 400 VALIDATION_ERROR；403 ACCESS_DENIED；404 NOT_FOUND_OR_NOT_VISIBLE；409 INVENTORY_SEQUENCE_CONFLICT / IDEMPOTENCY_CONFLICT；503 DEPENDENCY_UNAVAILABLE。
- **测试追踪：** W04、W05-API18、W05-CURRENT-INVENTORY、W05-AUTH-API01-21；RACE-15、RACE-16。

### API-19｜创建 ClaimInventoryAttestation

- **方法 / 路径：** POST /api/lab/v1/claim-inventories/{inventoryId}/attestations
- **用途：** 对候选 ClaimInventory 创建不可变 Attestation；complete 且满足双 CAS 时才提升当前 Inventory 指针。
- **操作 capability：** lab:claim-inventory:attest + lab:document:read-content。
- **请求体：** expected_attestation_version、expected_current_inventory_version、result（complete/incomplete/rejected）、review_note_hash。
- **服务端绑定：** reviewer_principal_id、attested_at、inventory version/hash、DocumentVersion creator、inventory creator。
- **独立性：** reviewer 必须不同于 DocumentVersion.creator_principal_id 和 inventory_creator_principal_id；否则 403 REVIEWER_NOT_INDEPENDENT。reviewer 可等于 publisher，遵守 L-008。
- **事务 / CAS：**
  1. 先锁 DocumentVersion 和所有受影响 DocumentRelation，再锁 ClaimInventory/Attestation；
  2. expected_current_inventory_version 必须匹配 DocumentVersion.current_inventory_version；
  3. 已是 current_inventory_id 的 Inventory 不得替换 Attestation，返回 CURRENT_INVENTORY_IMMUTABLE；
  4. expected_attestation_version 必须匹配；否则 ATTESTATION_VERSION_CONFLICT；
  5. incomplete/rejected 只写候选审核历史，不推进 DocumentVersion current Inventory，不进入当前 SourceMappingManifest；
  6. complete 仅当候选 inventory_version 等于 DocumentVersion.inventory_sequence 且大于 current_inventory_version 时，创建不可变 Attestation 并提升 current_inventory_id/current_inventory_version；
  7. 被任何 Scope 引用的 Attestation pinned，替换返回 INVENTORY_ATTESTATION_PINNED；
  8. 新 current Inventory 替代旧版本时，旧 Scope 失效、关系两侧投影 unresolved、相关来源 Manifest 与 TopicGeneration 失效同一事务全成全败。
- **成功响应：** HTTP 201；attestation_id、inventory_id、inventory_version、inventory_manifest_hash、reviewer_principal_id、result、attested_at、attestation_version、current_attestation_id。
- **错误：** 400 VALIDATION_ERROR；403 REVIEWER_NOT_INDEPENDENT / ACCESS_DENIED；404 NOT_FOUND_OR_NOT_VISIBLE；409 ATTESTATION_VERSION_CONFLICT / CURRENT_INVENTORY_VERSION_CONFLICT / CURRENT_INVENTORY_IMMUTABLE / INVENTORY_VERSION_STALE / INVENTORY_ATTESTATION_PINNED；503 DEPENDENCY_UNAVAILABLE。
- **测试追踪：** W04、W05-API19、W05-CURRENT-INVENTORY、W05-SCOPE-PROJECTION、W05-AUTH-API01-21；RACE-15、RACE-16、RACE-17。

### API-20｜提交 AmendmentScope 新版本

- **方法 / 路径：** POST /api/lab/v1/document-relations/{relationId}/amendment-scopes
- **用途：** 为 partial_amends 关系创建不可变 Scope 版本。
- **操作 capability：** lab:amendment-scope:submit + lab:document:read-content；覆盖 source/target 两侧版本与关系。
- **请求体：**
  - expected_scope_version（非负安全整数；无既有版本时为 0）；
  - source_inventory_id；
  - target_inventory_id；
  - source_inventory_attestation_id；
  - target_inventory_attestation_id；
  - entries。
- **服务端绑定：** 从 DocumentRelation 解析 source/target DocumentVersion；不接受客户端覆盖两侧 DocumentVersion、canonical hash、normalization_version、creator、attestation 状态或 scope_complete。
- **校验：**
  - 两侧 Inventory 均不可变并分别绑定关系 source/target DocumentVersion；
  - 两侧 Attestation ID 必须等于对应 Inventory.current_attestation_id，且 result=complete；不得按时间戳或“最新 complete”自动选择；
  - 每个 source claim 恰有一项 mapped/carried_forward/unchanged/removed；每个 target claim 恰有一项 mapped/carried_forward/added；
  - mapped/carried_forward 一对一；carried_forward hash 相同；
  - mapped/added EvidenceAnchor 有效；unchanged/removed 有明确审核理由；
  - split/merge、重复、缺失、越界、hash 不符均 fail closed。
- **事务 / CAS：** 锁定完整来源与关系闭包后校验 expected_scope_version；匹配时创建 scope_version=expected+1 的不可变 Scope，更新 current Scope 指针、relations 与 amendment_scope_refs 双投影、所有相关 LogicalDocument source_mapping_version/hash 和 affected TopicGeneration。两侧属于同一 LogicalDocument 时 source_mapping_version 只递增一次。新版本初始 unresolved/false，相关主题 fail closed。
- **成功响应：** HTTP 201；scope_id、scope_version、scope_version_id、scope_manifest_hash、source/target inventory refs、两侧 attestation IDs、scope_complete=false、scope_validation_status=unresolved。
- **错误：** 400 VALIDATION_ERROR；403 ACCESS_DENIED；404 NOT_FOUND_OR_NOT_VISIBLE；409 SCOPE_VERSION_CONFLICT / SCOPE_PREREQUISITE_NOT_MET；422 SCOPE_NOT_COMPLETE；503 DEPENDENCY_UNAVAILABLE。
- **测试追踪：** W04、W05-API20、W05-SCOPE-PROJECTION、W05-AUTH-API01-21；RACE-17。

### API-21｜审核当前 AmendmentScope 版本

- **方法 / 路径：** POST /api/lab/v1/document-relations/{relationId}/amendment-scope-reviews
- **用途：** 对当前 Scope 版本生成唯一终态 ScopeReviewEvent。
- **操作 capability：** lab:amendment-scope:review + lab:document:read-content；覆盖关系两侧版本。
- **请求体：** scope_version_id、expected_scope_version、decision（approved/rejected）、review_note_hash。
- **服务端绑定：** reviewer_principal_id、reviewed_at、两侧 Inventory hash、Attestation IDs、scope_manifest_hash。
- **独立性：** reviewer 必须不同于目标 DocumentVersion.creator_principal_id；reviewer 可以等于 publisher，遵守 L-008。
- **前置条件 / CAS：** scope_version_id 必须等于 current_scope_version_id；expected_scope_version 必须匹配 current_scope_version；该版本尚无 ScopeReviewEvent。旧版本返回 SCOPE_VERSION_STALE；已有终态返回 SCOPE_ALREADY_REVIEWED。
- **终态规则：**
  - approved：重新验证完整 Scope、两侧 current/pinned Attestation、Claim 唯一覆盖、EvidenceAnchor、无环/无冲突；全部通过才创建唯一 approved 事件并派生 validated/true；不完整返回 SCOPE_NOT_COMPLETE，不创建批准事件；
  - rejected：创建唯一 rejected 事件并派生 rejected/false；
  - 同一 scope_version_id 最多一条终态 ReviewEvent；并发请求由关系/Scope 锁与唯一约束串行化。
- **事务 / 副作用：** ReviewEvent、current review pointer、Scope 派生状态、relations/amendment_scope_refs 双投影、SourceMappingManifest 和 TopicGeneration 失效同一事务全成全败。
- **成功响应：** HTTP 201；scope_review_event_id、scope_id、scope_version_id、decision、scope_validation_status、scope_complete、reviewer_principal_id、reviewed_at。
- **错误：** 400 VALIDATION_ERROR；403 ACCESS_DENIED；404 NOT_FOUND_OR_NOT_VISIBLE；409 SCOPE_VERSION_STALE / SCOPE_ALREADY_REVIEWED / SCOPE_NOT_COMPLETE；503 DEPENDENCY_UNAVAILABLE。
- **测试追踪：** W04、W05-API21、W05-SCOPE-PROJECTION、W05-AUTH-API01-21；RACE-17。

---

## 4. 跨 API 追踪与验收映射

### 4.1 API → W/RACE 追踪

| API | W 验收项 | RACE / 补充验收 |
|---|---|---|
| API-01 | W01、W04、W08、W09 | RACE-08、RACE-09、RACE-10C/10D |
| API-02 | W01、W03、W04、W08、W09 | RACE-08、RACE-09、RACE-10 |
| API-03 | W03、W04、W08、W09 | RACE-01、06、07、08、09 |
| API-04 | W04、W08、W09、W10 | W08-C/D；RACE-12、12B、13、14 |
| API-05 | W02、W04、W08、W09 | W08-D；RACE-14 |
| API-06 | W04、W08 | W05-AUTH-API01-21 |
| API-07 | W03、W04、W08、W09、W10 | W08-B/C/D；RACE-01～05、07～14（按交错适用） |
| API-08 | W03、W04、W05、W06、W07、W08、W10、W12 | RACE-03、05、06、12、12B |
| API-09 | W02、W03、W04、W05、W07、W08 | RACE-03、05、06、12、14 |
| API-10 | W04、W07、W11 | RACE-05；生成层未获批前 N/A / Not Run |
| API-11 | W10、W12 | — |
| API-12 | W12 | W09 QueryRun 审计断言 |
| API-13 | W12 | — |
| API-14 | W04 | W05-AUTH-API01-21 |
| API-15 | W04、W08、W09 | W08 Raw Review/Publish；W05-AUTH-API01-21 |
| API-16 | W03、W04、W08、W09、W10 | RACE-01、07、08、09、10 |
| API-17 | W03、W04、W12 | W03 asOf/API-17；W05-AUTH-API01-21 |
| API-18 | W04、W05、W08、W09 | W05-API18、W05-CURRENT-INVENTORY；RACE-15、16 |
| API-19 | W04、W05、W08、W09 | W05-API19、W05-CURRENT-INVENTORY、W05-SCOPE-PROJECTION；RACE-15、16、17 |
| API-20 | W04、W05、W08、W09 | W05-API20、W05-SCOPE-PROJECTION；RACE-17 |
| API-21 | W04、W05、W08、W09 | W05-API21、W05-SCOPE-PROJECTION；RACE-17 |

### 4.2 必须跨 API 验证的组合

1. API-03 撤回与 API-07 发布：撤回先提交时，旧候选发布必须失败；多主题失效全成全败。
2. API-04 与 TopicMapping 更新：Snapshot 必须捕获 TopicMappingManifest v1 与 SourceMappingManifest v3 双输入；映射变化导致整体重新发现。
3. API-07 与 API-08/API-09：发布门禁和读取门禁均检查完整 Snapshot；索引落后或来源失效时 fail closed。
4. API-15 与 API-16：审核 hash 与发布版本 hash 一致；reviewer != creator、publisher != creator；reviewer 可等于 publisher。
5. API-18 与 API-19：候选 Inventory 序号 CAS；只有 complete Attestation + expected_current_inventory_version CAS 才提升 current pointer。
6. API-19 与 API-20：Attestation 被 Scope 引用后 pinned；并发由 Inventory 锁串行化。
7. API-20 与 API-21：Scope version CAS 与唯一终态审核；双投影与 Manifest 同事务。
8. API-19 current Inventory 提升与旧 Scope 失效：current pointer、旧 Scope unresolved、Manifest、TopicGeneration 同事务。
9. API-08 与 API-17：两者均拒绝客户端 asOf 多通道注入；API-17 仅从 ApprovedScenarioVersion 读取时点。
10. API-11～API-13：Run/QueryRun 可复现且不将正式 Gold 放入共享仓库、普通日志或无权读取路径。

### 4.3 测试状态

本文件只完成测试追踪设计，不表示任何测试已执行。W01–W12、RACE-01～RACE-17 均沿用 P01-02 V0.2.7 的 Not Run 状态；真实 API、MySQL 事务、锁等待、死锁、回滚、权限执行、模型推理和性能测试均未因本文完成而通过。

---

## 5. 未决事项与候选实施细节

| 编号 | 问题 | 当前状态 | 影响 / 处理建议 |
|---|---|---|---|
| D-API01-01 | datasetReleaseId 是否所有导入路径必填 | D-待补齐 | 与 DatasetRelease 约束核对后确定 |
| D-API01-02 | sourceFileName 字符集、长度、路径字符拒绝规则 | D-待补齐 | 防路径穿越；不得把路径当存储地址 |
| D-API01-03 | 上传体积、解析器白名单、文件类型和恶意文件策略 | D-待补齐 | 决定服务端资源边界；不得凭经验宣称已验证 |
| D-API02-01 | API-02 原文字段编码、metadata 必填性、关系证据结构 | D-待补齐 | 以冻结 Raw/Canonical 规则形成 JSON schema |
| D-API03-01 | expectedGeneration 在多主题撤回中的绑定范围 | C-待负责人决定 / 技术澄清 | 不得静默替换为 expectedSourceEpochs；先核对主契约并提出兼容/变更方案 |
| D-API04-01 | API-04 asOf 的权威来源、必填性和时点格式 | C-待负责人决定或批准方案 | 早期示例有 asOf；API-08/API-17 禁止客户端时点，不能将规则无差别套用或忽略 |
| D-API04-02 | sourceVersionIds 是否必填及空值语义 | D-待补齐 | 若提供必须与服务端完整 TopicMapping 集合相等 |
| D-API05-01 | Validate 请求体、HTTP 成功状态和 issues JSON schema | D-待补齐 | 保持完整 Snapshot 校验和真实 Snapshot hash 绑定 |
| D-API06-01 | Review 的 expectedVersion/CAS 字段、HTTP 状态与响应 schema | D-待补齐 | 不得允许审核期间 Build hash 漂移 |
| D-API07-01 | 发布成功响应字段、HTTP 成功状态及 candidateBuildId/path 一致性 | D-待补齐 | 不能削弱 E/N/activeBuild/两类 Manifest CAS |
| D-API08-01 | query、experimentGroup、topK、topicKeys 的精确 schema 与默认值 | D-待补齐 | K_total=5 是冻结上限；不得自行放宽 |
| D-API08-02 | Search 执行记录的幂等边界 | D-待补齐 | 若 API-08 创建持久 QueryRun/Audit，应定义请求身份和重放语义 |
| D-API10-01 | 生成层未获批时 API-10 的 disabled HTTP 状态和响应 | C-待负责人决定 | 当前不得调用模型；不能把候选状态写成生成能力已授权 |
| D-API11-01 | ExperimentRun 请求字段、modelArtifact nullability、asOf 来源 | D-待补齐 | 应固化不可变 ExperimentConfigVersion |
| D-API12-01 | QueryInputReference 解析失败、不可访问和 not_replayable 的响应 schema | D-待补齐 | 不得将不可重放输入纳入精确复现统计 |
| D-API13-01 | Run 查询字段、分页与脱敏输出 schema | D-待补齐 | 不得暴露题目 payload、Gold 或无权原始输出 |
| D-API14-01 | 元数据字段白名单、分页上限、排序/过滤白名单 | D-待补齐 | 权限过滤必须先于分页；客户端参数不得成为权限依据 |
| D-API15-01 | Raw Review 成功状态与响应 schema | D-待补齐 | 保留不可变 DocumentReview 和 reviewer != creator |
| D-API16-01 | Raw Publish 成功状态与响应 schema | D-待补齐 | 保留 expectedSourceEpochs 完整 map 和多主题全成全败 |
| D-API17-01 | ApprovedScenarioVersion 与 queryInputRef 的引用字段/授权错误优先级 | D-待补齐 | 不允许原始 query 或客户端 asOf |
| D-IDEMP-01 | 各写 API 的最大 Attempt 数、租约时长、退避与超时 | D-待补齐 | P01-02 已冻结状态机，P01-04 只能补参数，不得改变状态转移 |
| D-ERROR-01 | 各 API 业务错误码优先级、terminal/retryable 分类 | D-待补齐 | 需和 Attempt、AuditEvent、业务事务回滚口径一致 |
| D-HTTP-01 | 成功状态码与统一错误 envelope 的完整 JSON schema | D-待补齐 | API-03 和 API-18～21 已有明确状态，其余不得擅自写成冻结值 |
| D-HTTP-02 | Content-Type、请求体大小、超时、分页、限流具体值 | D-待补齐 | 形成候选参数和资源依据，负责人批准后冻结 |
| D-LOCK-01 | 数据库隔离级别、SQL 语句、死锁重试次数 | D-后续设计 | WP-03 只固化逻辑锁序；物理 SQL 与实测由后续设计/实施授权处理 |

---

## 6. WP-03 当前结论与退出条件

### 6.1 当前结论

- 已将 API-01～API-21 的唯一方法/路径、操作 capability、核心请求字段、服务端绑定、事务/快照门禁和测试追踪整理为 V0.1 工作稿。
- 冻结契约中已有明确规定的字段和规则按 A 级继承；未定义的请求/响应细节保留为 D；涉及冻结契约解释或新增生成能力的事项列为 C。
- 没有把角色映射候选写成已批准权限；没有把生成层候选写成已授权模型调用。
- 没有修改 P01-02 七份冻结文件；没有执行数据库、安装、模型、API 或真实测试操作。

### 6.2 后续补齐要求

1. 对照 WP-02 V0.2 R1 核对所有 API 的物理实体、FK、唯一约束、当前指针、CAS 和事务边界。
2. 将 D-APIxx 项整理为精确 JSON Schema / 字段矩阵；不得补造冻结契约未支持的字段。
3. 将 API 错误码与 IdempotencyRecord/Attempt 的终态和可重试语义逐项对应。
4. 对 API-04/API-07 的 Snapshot、TopicMappingManifest、BuildSourceRef 双向完整性和锁序进行跨接口核对。
5. 由 Codex 只读审查物理实现可行性、事务/锁序和测试覆盖；由 ChatGPT（03）独立审查规格一致性。
6. 负责人验收 WP-03 后，才可将该工作包状态标记为通过；P01-04 整体仍需 WP-01～WP-09 全部完成、独立审查和负责人最终验收。

### 6.3 当前明确禁止

- 不得以本文为依据启动 P02；
- 不得执行任何 DDL/DML 或连接数据库；
- 不得安装或运行模型，不得调用外部/付费 API；
- 不得修改正式 OA、P01-02 冻结契约或 P01-03 V0.3/Gold/Manifest；
- 不得把 W/RACE 测试设计描述为执行通过。

---

## 7. 参考链接

- [P01-02 API V0.2.7 冻结补丁](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/contracts/P01_MINIMAL_API_CONTRACT_V0.2.7_PATCH.md)
- [P01-02 主技术契约 V0.2.7](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md)
- [P01-02 逻辑数据模型 V0.2.7](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/design/P01_LOGICAL_DATA_MODEL_V0.2.7_PATCH.md)
- [P01-02 W01–W12 验收矩阵 V0.2.7](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.7_PATCH.md)
- [P01-04 WP-02 V0.2 物理数据模型与 DDL 规格](../design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md)
