# P01-04｜WP-03 API-01～API-21 实施规格矩阵 V0.3

- 任务编号：P01-04 / WP-03
- 版本：V0.3
- 状态：**Candidate / Working Draft；V0.3 定向修订候选，待独立复审与负责人验收，不是冻结 API 新契约**
- 修订日期：2026-12-07
- 适用仓库：OA-Knowledge-Lab（独立私有实验仓库）
- 工作分支：docs/p01-04-implementation-spec
- 规格基线：P01-02 V0.2.7 Frozen Baseline，docs/p01-02-contract-v09 @ 0bc14643f50d946971715ecdc9349a59d7d65605
- API 冻结补丁 Blob：8481b36c53f5fc12aca29c0e8535796a7fdfad7d
- 主技术契约补丁 Blob：adfdf96931238f8e0c4e924982dac55841eb90a4
- 逻辑数据模型补丁 Blob：02c42fc7a763d7c47b33d381ce0c52ec7aca252f
- 验收矩阵补丁 Blob：827d135df004b832bd503916d75a86e6e86cb574
- P01-04 工作基线：docs/p01-04-implementation-spec @ c83b14eddd3053de98218ab473633887644164c9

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

不得在 error.message/details 中泄露受限正文、Gold、内部凭据或调用者无权查看的敏感元数据。各 API 的精确字段和 HTTP 成功状态未冻结处，见 §3 各接口的候选成功响应及 §5 启用门禁。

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

### 2.5 请求解析、幂等和 AuditEvent

所有业务创建或变更必须提交 Idempotency-Key。GET 查询不消费业务幂等键。API-08、API-17 如持久化执行事实，或 API-10 获批后持久化生成执行事实，同样走下列写协议。客户端正文、代理头及 URL 都不能覆盖 Principal、权限、权威状态或业务时间。字段按冻结拼写。严格 JSON 在 DTO 绑定前拒绝重复键（包括 escape 解码后相同的键），返回 400 VALIDATION_ERROR。业务校验之后才进入受保护读写。缺失幂等键或请求结构非法按既有 400 处理。

1. **请求身份。** 以 WP-02 表 52 的 (principal_id,operation,idempotency_key) 唯一键归属请求。服务端计算 request_hash，覆盖规范接口操作、目标路径参数及影响业务的请求字段/字节和前置期望值，适用的哈希编码与黄金向量待批准。request_hash 与 exact-utf8-v1 query_hash 各有用途，不共享同一字段。相同键不同 hash 返回 409 IDEMPOTENCY_CONFLICT，无新 Attempt。仍 processing 的同 hash 请求返回 409 IDEMPOTENCY_IN_PROGRESS。succeeded 复用原不可变 result_ref，terminal_failure 复用已持久化终态，均无新 Attempt。交付恢复出的响应前按 §2.9 重验当前可见性，已撤销的内容不重新交付，已提交结果及记录不改写。
2. **预约。** 短控制事务只处理 Record→Attempt。若可首次领取，写 processing Attempt 并原子更新 current_attempt_id、attempt_count 和租约。retryable_failure 只有同 hash、操作允许且预算有余才领取新 Attempt。业务事务首锁 Record、次锁对应 Attempt，锁下验证 request_hash、当前指针、状态与租约归属，随后才取 Guard。每个 HTTP 请求独立，事务锁不跨请求。
3. **成功。** 同一业务事务写权威结果、业务事件、必要 Outbox 和唯一 outcome AuditEvent，置 Attempt=succeeded、写 finished_at/outcome_audit_event_id、置 Record=succeeded 和不可变 result_ref。Raw 生命周期事件需要 AuditEvent 父行时，在已取得前序闭包后先追加 outcome 父行，再插 Raw 事件，随后完成 Attempt/Record，禁止公开未提交的结果。
4. **失败。** 确定性拒绝且没有部分业务写入时可同事务写唯一终态。已发生业务写入、死锁、锁超时或发现闭包变化时，权威事务整体回滚。随后在独立短控制事务按 Record→Attempt 校验 current_attempt_id、hash 和 processing owner，再写 retryable_failure/terminal_failure、唯一 outcome 和完成时点。旧处理者发现已置终态或指针已移交须 no-op。重启闭包须先释放全部锁，仍具有 ownership、同 key/hash 且策略允许时方可重发现并有界重试；已持久化失败须按重试资格领取新 Attempt。
5. **租约恢复。** 恢复事务取得 Record→旧 Attempt，确认旧业务事务真实结束且 Record 仍指向租约已到期的 processing Attempt。只有 replay_safe=true、hash 一致且预算有余时，原子写旧 Attempt=abandoned 和其唯一 outcome、新 Attempt=processing，更新 Record 当前指针、计数和租约。不可重放或预算耗尽时，旧 Attempt 与 Record 同转 terminal_failure，指针仍指旧 Attempt，分别记 RECOVERY_NOT_REPLAY_SAFE 或 RETRY_BUDGET_EXHAUSTED，禁止创建后继。终态不可互改。每个完成 Attempt 恰有一条同 Record/Attempt 的 outcome，使用表 53/55 的复合 FK 和条件 UK。
6. **外部副作用。** 权威事务只追加事务 Outbox。提交后投递用稳定 event_key、租约及 fence，接收方按 event_key 去重，迟到任务先核对权威代次。检索派生索引不可用或清理滞后不能代替权威失效。Raw/Canonical 的不可变内容是在业务发布前写稳并校验的前置输入，只有权威事务提交后才成为有效引用，回滚后的孤儿按 WP-02 §1 核对引用后回收。Outbox 不携带受限正文、Gold、凭据或 bearer URL。

重试预算、租约、退避，以及请求摘要编码的具体候选参数见 §5。授权失败和业务 CAS 冲突按既有语义退出，不盲目重放。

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

锁定步骤适用于全部业务写，接口矩阵仅裁剪无关实体，不产生新排名。

- **发现。** 无锁阶段只暂存策略/映射域、相关 LogicalDocument、关系端点、相关 Build、完全映射元组及版本/hash。先按顺序锁 Record/Attempt，再锁全部 PolicyGuard/PrincipalMappingGuard（权限读共享、修改排他，跨域锁旧和新），然后锁全部 LogicalDocument 根。关联新增、移除或变更都复用同一共享 Guard 保护。Guard 下重枚举授权权威表定位的完整来源集合，LogicalDocument Guard 下重枚举关系闭包和完整 affected topics。
- **失效闭包。** 来源输入变化按不可变 Snapshot 的来源反查枚举全部候选及已发布 Build，同时合并关系、关键贡献及权威主题映射识别的关联主题。映射变化按 topic_key 从根枚举 Build。BuildSourceRef 仅加速，必须与 Snapshot 双向核对：缺失、重复、额外或错绑返回 409 BUILD_SOURCE_REF_INTEGRITY_FAILURE，完整回滚。相关 Build 先于 TopicMappingManifest，随后按 90 层完整顺序处理涉及的贡献、根、Entry、Mapping、Dependency、Ref，再取 TopicGeneration 和 SearchIndexGeneration。
- **锁后复核。** 使用同一事务的 current-read 读当前版本/hash、完整集合、每个映射元组及 snapshot/ref；集合扩大或缩小、仅某个 mapping_version 变化、隐含 FK 父锁或已知稳定键/版本不匹配，整体回滚后从第一层重新发现，禁止持有 TopicGeneration 后补锁 LogicalDocument 或持层 85 后补层 80。锁保护已获取后才做 CAS。必要时按预分配稳定键或父根保护新增附属记录，确保其隐含父锁已经纳入闭包。
- **原子结果。** 权威来源八数组实际变化时，同一事务每 LogicalDocument 恰增一次版本、保存根 JCS 与 hash，并失效完整主题：相关可发布候选转 stale，当前 active build/index 指针成组清空，置 unavailable，退休派生 Ref。API-03/16 依冻结规则对全部 affected topics 同步推进 E、N。其他失效路径采用既有主题失效门禁，不因为生成历史辅助行而单独推进代次。TopicMapping 实际投影变化独立推进其版本/hash。Build 生命周期、候选快照、Ref 和 Wiki 发布输出不改两类输入 manifest。
- **事务结束。** 同一事务内全成全败写业务状态、适用发布事件、审计、幂等状态及 Outbox。索引异步工作只在提交后推进。依赖不可用为 503，业务版本或状态冲突为适用的 409，索引未 ready 依各接口 423，禁止降级到旧 Wiki。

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

先拒绝非法结构及重复 JSON key，再检查专用时点禁令。身份缺失 401。认证后的对象级访问以 404 隐藏不存在或不可见的对象；资源可见但缺操作 capability 返回 403，禁止在错误详情泄露对象信息。其他结构/类型 400、权威证据内容校验 422、CAS 409、不可服务 423、限流 429，权威存储或策略依赖不可用 503。若已领取 Attempt，按 §2.5 写终态；权威失败不写成功审计。非法参数、权限拒绝和确定的业务冲突不自动重试。死锁、超时及暂态权威故障仅在完整回滚且策略/预算允许时有界重试。

### 2.8 各接口事务检查矩阵

下表列出业务写或受保护读涉及的实体。写入一律在 §2.5 的 Record→Attempt 后进入 §2.6 同一全序。表中分组表示覆盖范围，实际取锁顺序以排名表为准。辅助行由父实体保护，涉及外键的父行也纳入计划。通用失败见 §2.7，领域失败见 §3。涉及 SourceMapping 变更的失效闭包使用同一套 §2.6 步骤。

| 接口 | 锁对象或权威读取 | 原子写入与失败 |
|---|---|---|
| API-01 | Release/namespace 稳定根，Policy/Principal Guard，LogicalDocument、DV、权限绑定、来源依赖 Build/topic/index | 内容写稳后同事务登记 Raw/Canonical 引用、Release 成员、版本、章、投影、Outcome；缺绑定或依赖不可用则整笔拒绝 |
| API-02 | Guard、旧新 LogicalDocument、关系两端 DV、Relation、旧新权限绑定、失效闭包 | 版本、关系证据、必要投影/失效及 Outcome 原子。错绑或闭包变化回滚 |
| API-03 | Guard、两侧来源 doc/DV/Relation、审核/Scope 依赖、完整 Build/Snapshot/Ref/topic/index | revision CAS、Raw 事件、来源投影与所有 E/N 双指针清空原子，越权/错代次/任一主题失败无撤回 |
| API-04 | 所有来源域 Guard、doc/DV/Relation、权限与审核/Inventory/Scope、现有 Build、TopicMapping、Snapshot/Entry/Mapping/Ref、TopicGeneration | 锁下捕获 E/N/B 与两种 manifest，同写候选、根、Entry/Ref。空源、错绑或闭包漂移无候选 |
| API-05 | 所有来源 Guard 与实体、Build、TopicMapping、Snapshot/Entry/Mapping/Ref、需要的 Generation/Index | 不可变 ValidationEvent、当前校验和必要清审核头同事务，根或 output 身份无法验证则回滚 |
| API-06 | 同候选的 Guard、文档及相关依赖、Build、TopicMapping 与快照闭包。事件由 Build 锁保护 | 锁下当前 valid 事件、唯一审核终态与当前审核头。重校验或竞争改变当前身份则 409 |
| API-07 | Guard、来源 doc/DV/Relation、权限/Scope、Build、TopicMapping、贡献、Snapshot/Entry/Mapping/Dependency/Ref、Generation、Index | E/N/B、当前事件和两个 manifest 同时通过才提交贡献、双指针、N+1、发布事件及 Outcome |
| API-08 | 初筛和响应前复核使用 Policy/Principal Guard 与来源域；读 DV、Build/快照、Generation/Index、受控配置与 Run/Input | 可持久化时在最终权威事务写同一 QueryRun 和候选/证据/Outcome。撤销或代次错配不得返回旧内容 |
| API-09 | Policy/Principal Guard，Raw DV/Anchor 或 Wiki 引用、贡献、Build/全来源根和 Topic/Index | 只读。最终复核失败返回适用 403/404/422/503，无正文 |
| API-10 | 当前只做拒绝前身份和 operation capability 判断。获批后复用 API-08/09 复核和运行记录事务 | 当前无生成、无 provider 调用、无生成记录。启用后也不跨模型调用持有数据库锁 |
| API-11 | 保护 Run 所属身份映射和范围，验证不可变 Release/config/model 引用 | 按受控配置原子创建 ExperimentRun、Outcome 和结果引用。不匹配不写半成品 |
| API-12 | Guard、受控 ExperimentRun/config、QueryInputReference、执行事实及关联 Candidate/Evidence 父行 | QueryRun 同一执行身份，原子记录证据、指标和 Outcome。拒绝伪造/不可核验映射 |
| API-13 | 当前权限下读取 ExperimentRun/QueryRun 与输入引用元数据 | 只读，响应前重验运行查看与脱敏字段权限 |
| API-14 | 当前 metadata policy、身份/ACL 版本，受保护分页视图 | 只读，过滤先于排序/分页/计数，撤销不能发出旧行 |
| API-15 | Guard、doc/DV、当前 DocumentReview、涉及的关系/来源与失效闭包 | revision CAS、不可变审核、当前审核头、必要投影和 Outcome 原子，O01 受阻时均不推进 |
| API-16 | Guard、doc/DV/Relation、选定 Raw Review、受影响 Build/TopicMapping/Ref、所有 Generation/Index | 同版审核与完整 epoch map 通过才写 Raw 发布事件、来源投影及多主题失效。任一不符均无发布 |
| API-17 | Policy/Principal Guard 与受控场景父行、撤销事实和 Run/config/Input，按 API-08 读取来源与代次 | 启用后仅真实引用可写 QueryRun；场景撤销、失权或证据不可验证时不交付内容 |
| API-18 | Guard、doc/DV、SectionVersion/EvidenceAnchor 父身份，新增 Inventory | CAS 分配序号，库存根/子项与 Outcome 原子。无当前 Inventory 或来源版本推进 |
| API-19 | Guard、双方 doc/DV、所属 DV 全部相关 Relation 后取 Inventory/Attestation/Scope，随后完整失效闭包 | 双 CAS，候选审核头或晋升/完整失效同事务。发现 F-06 需要未批准投影则整笔拒绝 |
| API-20 | Guard、关系两侧 doc/DV、Relation、两侧当前 Inventory/Attestation、Scope/Review、完整失效闭包 | CAS 创建不可变 Scope 并推进当前头，双投影/失效原子。旧 Inventory、半空 Claim 或证据错误无提交 |
| API-21 | API-20 同源闭包，另保护当前 Scope 与唯一终态事件的键 | 同事务插终态、更新当前审核投影与两侧摘要并失效主题。旧版/已审核/完整性不符禁止覆盖 |

### 2.9 授权与响应前复核

权限由当前权威 AccessScopeBinding/PolicyBinding、PolicyVersion/Definition、ACL 和 PrincipalMappingDomain 计算。初次鉴权后，在真正写入业务状态或交付受限响应前，重新在对应 PolicyGuard/PrincipalMappingGuard 共享保护下读取当前权威值。撤销持对应排他 Guard 并更新完整文档和主题闭包。分段执行时，初筛只产生暂定候选与 E/N/B；搜索、索引访问、证据装配或获批模型调用不跨请求持库锁，也不能将旧授权快照带入输出事务。最终阶段用 current-read 复查 Principal、映射版本、对象级权限、ACL/Policy、有效时间与撤回/替代关系、所有必要来源和代次。Wiki 引用按引用→贡献→Build→Root/Entry/Ref→全部来源验证，复算 JCS/hash，并验证服务索引代次。自然到期即使无任何写事件也要拒绝。

以最终受保护权威检查作为放行点。只读路径可在同一权威读事务内完成检查与安全投影，分段路径须在最终阶段重新取保护。禁止自动回退到已失效索引。结果失权、版本改变或内容不可验证时丢弃对应派生输出，并按该 API 的冻结错误语义返回。Wiki 证据不可见/不可验证为 404，依赖不可用为 503，检索主题不可服务为 423；已知可见但缺操作许可为 403。失败不记为普通无答案或正确拒答。审计记录判定和版本，禁止记录受限正文、输入 payload、凭据、Gold。API-13/14 同样以新鲜授权交付脱敏投影。最终释放锁后不再执行任何可能改变已复核字段的装配。

### 2.10 API 到 WP-02 字段的约定

本规格字段按冻结路径和拼写使用。未冻结的 DTO 字段名、HTTP 成功码、默认值均为 V0.2 候选，见 §5。✓ 表示字段必填，? 表示可省略，标记 nullable 才可传 JSON null。标量 version/epoch/offset 为非负安全整数，正版本遵守 WP-02 §3.3。摘要为小写 64 位十六进制 SHA-256，opaque ID 非空，时间由字段定义判断日期或 UTC 微秒时点。禁止客户端覆写权威值；冻结允许拒绝或忽略并审计的字段，本候选选择严格拒绝。通用响应 data 投影不填充未授权字段，不输出物理存储键、内部 Guard 版本凭据或日志内容。每节给出请求、绑定/写入、响应和专用失败。未列业务成功码的 GET/POST 建议按只读/变更 200、创建 201，仍为候选。

## 3. API-01～API-21 实施矩阵

### API-01｜导入 Raw 文档版本

- **方法 / 路径：** POST /api/lab/v1/documents/import
- **用途：** 导入原始文件字节并建立 Raw / Canonical 版本记录。
- **操作 capability：** lab:document:import；导入请求体不要求读取既有正文。

**请求与持久化**

| 请求或来源 | 必填性及校验 | WP-02 落位 |
|---|---|---|
| datasetReleaseId | ✓ 候选，必须命中受控 Release；不得自行创建或猜测 Release 状态 | dataset_release.release_id；release_version_member.release_id |
| sourceFileName | ✓，只作名称；拒绝路径分隔符、绝对路径及控制字符 | 使用导入解析上下文；已批准的标题提取规则生成 document_version.title，无独立文件名列 |
| rawBytesBase64、declaredRawSha256 | ✓，Base64 解码后限额与解析器白名单；服务端复算相等才接受 | document_version.raw_storage_key、raw_bytes_sha256 来自不可变实际字节 |
| logicalDocumentId | ?；存在时验证同 namespace、受控授权；省略则由导入上下文按稳定标识解析或创建 | logical_document.logical_document_id；document_version.logical_document_id |
| versionLabel | ✓；同 LogicalDocument 唯一 | document_version.version_label |
| metadata.effectiveFrom、metadata.validUntilExclusive | 前者候选可省略，后者可省略或显式 null；有截止时必须有生效且截止严格晚于生效 | document_version.effective_from、valid_until_exclusive |
| metadata.accessScopeId | ✓ 候选，服务端验证对应权威 Binding 与策略域 | document_version.access_scope_id，并维护经验证的 access_scope_binding/policy_binding 关系 |
| 认证、导入配置、解析结果 | 服务端决定创建者、时间、namespace、stable_doc_key、category、owner_domain、title、normalizationVersion、章节 | logical_document、document_version、section_version；初始 pending_review、revision=1，当前审核/Inventory 头依 WP-02 初值 |

**Release 写入门禁（D-RELEASE-01）。** WP-02 的 dataset_release.status 目前只有无约束字符串列，没有冻结的状态枚举、状态迁移或成员封存时点；同时 Release 被定义为不可变导入快照，release_version_member 是不可变成员历史。API-01 会新增 Release 成员，因此不能仅凭“受控 Release”推断其可追加。负责人批准 Release 生命周期前，API-01 的新增成员/导入成功路径保持关闭；不得自行引入 open、draft、sealed、published 等状态值，也不得更新 manifest_hash 或追加成员来试探状态。该门禁不改变既有表结构。

禁止客户端提交或覆盖 canonical text/hash、publishedAt、withdrawal 时间、Principal、权限快照、存储键。双字节分别写稳、验证 SHA-256 后才可形成权威引用；但在 D-RELEASE-01 未批准前，不提交 Release member、DocumentVersion、SectionVersion 或其投影。

**响应。** 只有 D-RELEASE-01 获负责人批准并明确允许追加的 Release 状态及封存规则后，才可启用候选 201 响应，data 为 documentVersionId、rawSha256、canonicalSha256、normalizationVersion、status。当前不得返回导入成功；不得为未批准的禁用状态自行新增对外错误码。

- **测试追踪：** W01、W04、W08、W09；RACE-08、RACE-09、RACE-10/10C/10D（适用时）。

### API-02｜创建 DocumentVersion

- **方法 / 路径：** POST /api/lab/v1/documents/{logicalDocumentId}/versions
- **用途：** 在既有 LogicalDocument 下创建不可变新版本，不覆盖旧版本。
- **操作 capability：** lab:document:version:create；若处理过程读取既有版本正文，另需 lab:document:read-content。

**请求与持久化**

| 请求或来源 | 必填性及校验 | WP-02 落位 |
|---|---|---|
| logicalDocumentId | ✓ 路径，既有可见文档；读旧正文须另外授权 | logical_document PK，document_version.logical_document_id FK |
| rawBytesBase64、declaredRawSha256、versionLabel | ✓ 候选编码与摘要字段；摘要复算及版本唯一性同 API-01 | document_version 双内容引用、双摘要、version_label |
| metadata | 同 API-01 的有效时间/accessScopeId 规则；title 从受控解析取得 | document_version 时间、title、access_scope_id |
| supersedesVersionId | ?；存在时必须指向同一 LogicalDocument 的既有旧版本，且与关系证据一致 | 对 full_supersedes / partial_amends，旧版本写入 document_relation.source_document_version_id，新建版本写入 target_document_version_id |
| relationEvidence | 与修订关系同时必需，候选对象含 relationType、effectiveAt、evidenceId；适用类型须有时间和证据 | document_relation.relation_type、effective_at、relation_evidence_id，经 evidence_anchor 验证归属及端点 |
| Principal、时钟、解析与权限配置 | 服务端绑定双摘要、normalization、版本 ID、创建者、章节与初始 revision/status | document_version、section_version；如需新增 release_version_member，必须通过 D-RELEASE-01 的已批准追加/封存规则 |

**关系方向（IR-04 修复）。** API-02 的 supersedesVersionId 表示“被新版本替代/修订的旧版本”。创建新 DV 时，DocumentRelation 的 source_document_version_id 固定为该旧 DV，target_document_version_id 固定为本次新 DV。partial_amends 的该方向与冻结技术契约 V0.2.2 的 source=被修订旧版本、target=修订新版本完全一致；full_supersedes 沿用 supersedesVersionId 的旧版本语义，不得反向写入。不得根据关系图遍历结果、版本号大小或创建时间反推端点。

**Release member 门禁。** 若 API-02 事务需要将新 DV 加入 release_version_member，该追加与 API-01 共用 D-RELEASE-01；负责人未批准 Release 可追加状态及封存规则前，不写 Release member。若当前 API-02 业务路径要求 Release membership 才算成功，则整个 API-02 成功路径保持关闭；不得擅自创建“未入 Release 但视为已完成”的替代语义。

新版本不可覆盖旧版本。full_supersedes 需显式且可验证，partial_amends 禁止自动解释为完整替代。已有关联与新增端点均纳入 Guard/关系闭包，验证同版证据和无环。只创建新稳定版本及关系，不引入未冻结的 API-02 CAS 请求字段，靠父 Guard、锁后读及版本 UK 拒绝竞争。禁止覆写服务端发布时间、撤回时间、Principal、内容哈希和权限。权威输入投影变化与完整失效原子提交。

**响应。** 候选 201，data 为 documentVersionId、rawSha256、canonicalSha256、normalizationVersion、status。非法输入 400，证据不符依适用的 400/422，重复身份、关系竞争 409，依赖不可用 503。

- **测试追踪：** W01、W03、W04、W08、W09；RACE-08、RACE-09、RACE-10/10C/10D（适用时）。

### API-03｜撤回 DocumentVersion

- **方法 / 路径：** POST /api/lab/v1/documents/{documentVersionId}/withdraw
- **用途：** 撤回 Raw 版本，并在权威事务中使全部受影响主题立即不可服务。
- **操作 capability：** document_withdrawer；仅必要元数据，不以撤回操作推导正文读取权。

**请求。** 路径 documentVersionId，reasonCode ✓、说明 ?、expectedVersion ✓、expectedGeneration ✓（冻结单值字段，见 §5）。拒绝客户端提交 withdrawnAt、withdrawalEventAt、withdrawalEffectiveAt、对应数据库列名及别名。

**绑定与事务。** 在完整失效闭包下，expectedVersion 比较 document_version.lifecycle_revision。锁下生成 withdrawal_event_at，首版 withdrawal_effective_at 与之相同。按 WP-02 表 3 校验撤回前状态，绑定 Raw 身份与已有发布时间，不构造补发日期。同一权威事务推进 revision、写 withdrawn，先追加本 Attempt 的 outcome AuditEvent，再插入同版 raw_lifecycle_event（event_kind=withdrawn，包括版本/新 revision、actor、双摘要、normalization、occurred_at、audit_event_id，review_id 可空）。重写来源投影、推进全部受影响 E/N、清双指针并置 unavailable。§5 中 expectedGeneration 绑定未裁定或无法唯一验证时，相关路径保持禁用，不能将该值只与随意选定的一个主题比较。索引与派生引用持久状态按 §2.6，索引物理清理提交后处理。

**响应。** 冻结 200 WITHDRAWAL_COMMITTED，data 包含 withdrawal_event_at、withdrawal_effective_at、受影响 topic keys、source_mapping_version/hash，外层 traceId。CAS 或闭包重试耗尽 409 VERSION_CONFLICT，依赖故障 503。没有提交就无成功撤回事件。

- **测试追踪：** W03、W04、W08、W09；RACE-01、RACE-06、RACE-07、RACE-08、RACE-09。

### API-04｜创建候选 Wiki Build

- **方法 / 路径：** POST /api/lab/v1/wiki/builds
- **用途：** 创建不可变双输入来源快照及候选 Build；不得直接成为 Active。
- **操作 capability：** lab:wiki:build；对服务端完整来源集合逐一具备 lab:document:read-content。

**请求。** topicKey ✓（冻结规范小写 ASCII 1～64 bytes）、expectedGeneration ✓、schemaVersion ✓、promptVersion ?、sourceVersionIds（非空 topic 的完整集合期望，候选必填，拒绝 null、空集、重复和遗漏）。历史示例 asOf 只登记为待决定字段。候选口径允许它作为服务端固定 as_of 的精确断言，不能选时点或覆盖配置；在字段兼容裁定前，携带历史字段的路径保持关闭。无权威时点配置时不构建。schemaVersion/promptVersion 仅可选择受控配置内身份，不代表批准模型调用。

**绑定与事务。** 按 §2.6 锁全部来源、相关 Build，再取 TopicMappingManifest 根。根锁后逐项比较 (mapping_id,mapping_version,logical_document_id,document_version_id)、topic version/hash 与 Build/来源闭包。空有效集合返回 409 TOPIC_HAS_NO_SOURCES，无 Build/Snapshot/Ref。非空集合与客户端期望不同返回 409 TOPIC_MAPPING_SET_MISMATCH。锁下从 TopicGeneration 读 E=source_epoch、N=publication_generation、B=active_build_id。V0.3 候选仍将 expectedGeneration 解释为 N 的前置断言，差异为 409 VERSION_CONFLICT；该解释属于 §5 D-API04-01/02，未获负责人批准前，不启用依赖这一解释的 Build/Publish 入口。E/N/B 分别写 WikiBuild.captured_source_epoch、expected_publication_generation、expected_active_build_id。

在同一事务逐来源校验当前权限、时点、撤回、完整替代/Scope，保存服务端配置时点与权限快照，按 WP-02 §2.3 写 Build、不可变 BuildSourceSnapshot v3 权威根、来源 Manifest 版本行、Entry、Ref。根必须同时捕获 TopicMapping version/hash 与每个来源 SourceMapping version/hash；按 mapping_id 双向比较根/Entry/Ref，逐字段复验，source_entry_key=mapping_id。错绑、缺失或额外 409 BUILD_SOURCE_REF_INTEGRITY_FAILURE。任何时点和守卫条件不确定即拒绝。目标 Build 只进入候选，不生成贡献，不变更两类输入 manifest。生成未获单独批准时只做非生成式准备或校验，不调用模型。

**响应与 API-07 If-Match 交接（IR-01 修复）。** 候选 201 的 data 必须包含 buildId、capturedSourceEpoch、expectedPublicationGeneration、expectedActiveBuildId（无 active build 时显式 JSON null）、sourceManifestHash、permissionPolicyHash、status。所有值均由本次提交的权威行返回：
- capturedSourceEpoch = WikiBuild.captured_source_epoch = 创建时 TopicGeneration.source_epoch（E）；
- expectedPublicationGeneration = WikiBuild.expected_publication_generation = 创建时 TopicGeneration.publication_generation（N）；
- expectedActiveBuildId = WikiBuild.expected_active_build_id = 创建时 TopicGeneration.active_build_id（B，可空）；
- sourceManifestHash = WikiBuild.build_source_snapshot_hash，即完整 build-source-snapshot-jcs-v3 根的 SHA-256，包含 TopicMappingManifest v1、全部 SourceMappingManifest v3 版本/hash 和完整 sources；它与旧响应名 snapshotHash 是同一个摘要，不另造第二种 aggregate hash；
- permissionPolicyHash = WikiBuild.policy_hash。它只表示该 Build 捕获的策略 hash，不替代 source_acl_snapshot_hashes_jcs 或 final_access_scope_snapshot_jcs。

buildId 同时是 candidateBuildId，后续 API-07 路径参数必须与其相等。API-04 响应中的这些字段只是 API-07 的客户端 If-Match 期望值，不授权客户端决定来源集合、权限范围或权威代次。

- **测试追踪：** W04、W08、W09、W10；W08-C、W08-D、W05-API-PATH；RACE-12、RACE-12B、RACE-13、RACE-14。

### API-05｜Validate Wiki Build

- **方法 / 路径：** POST /api/lab/v1/wiki/builds/{buildId}/validate
- **用途：** 校验候选 Build 的来源、内容、权限、快照和代次完整性。
- **操作 capability：** lab:wiki:validate；必须对 Snapshot 全部来源具备 lab:document:read-content。

**请求。** buildId ✓ 路径；候选为无业务字段的空对象。不得提交 output、Snapshot、ACL、generation 或校验事实。校验对全部来源执行，不裁剪为单个证据。

**事务。** 锁下读取候选不可替换的 artifact_ref/output_hash、根 bytes、Entry、Ref 和两类来源快照，精确复算 bytes 的 hash 和双向差集，并校验证据、权限、时效、代次与固定 schema。根/候选产物缺失、错绑、不可复算，或权威依赖异常时回滚事件/指针写入。结构可证但确有内容缺陷的候选可记录 immutable invalid 和安全 issues，不可标记通过。向 wiki_build_validation_event 写 (build_id,output_hash,build_source_snapshot_hash) 对 Build 的 FK，同时命中真实根的 (build_id,build_source_snapshot_hash)；锁下分配 validation_seq，保存 result/result_hash、验证人、时间。四列 FK 选择实际 current_validation_event_id。受工作流允许的重校验创建新事件并原子清当前审核头，原事件保留。同键重放不新增事件。表 34/35/60/61 的详细身份链见 §3 API-06/07 与 WP-02 §4.2。

**候选索引交接。** 成功响应前必须确认 WikiBuild.candidate_index_generation_id 与 candidate_index_hash 均非空，且对应 SearchIndexGeneration 的 index_generation_id、topic_key、build_id、source_epoch、target_publication_generation、index_content_hash 完全匹配并且 status=ready。索引尚未 ready、缺失或错绑时返回冻结适用的 423，不推进 ValidationEvent/current_validation_event_id；调用方可在异步索引准备完成后重试 API-05。该条件保证成功响应能够交付 API-07 所需的 candidateIndexGenerationId。

**响应。** 候选 200，data 为 buildId、validationEventId、result、issues[]、status、candidateIndexGenerationId。candidateIndexGenerationId 必须来自 WikiBuild.candidate_index_generation_id，不由客户端提交或推导；candidateIndexHash 由服务端从 SearchIndexGeneration 读取并在 API-07 再次验证，不要求客户端回传。issues 仅授权可见的 code、定位引用与安全描述。权威源过期或身份变化 409，证据校验按 422，产物或索引未就绪按适用 423，依赖不可用 503。

- **测试追踪：** W02、W04、W08、W09；W05-API-PATH、W08-D；RACE-12、RACE-12B、RACE-14。

### API-06｜Review Wiki Build

- **方法 / 路径：** POST /api/lab/v1/wiki/builds/{buildId}/review
- **用途：** 对已校验候选执行人工批准或拒绝。
- **操作 capability：** lab:wiki:review；审核人须对候选全部来源具备 lab:document:read-content。

**请求。** buildId ✓ 路径，decision ✓（approved/rejected）、comment ?。冻结未规定额外 expectedVersion；服务端的有效审核身份由锁内 CAS 判断，禁止自报 reviewer/时间/候选摘要或追加未经批准的别名。

**事务。** 在相同来源和 Build 保护下，检查候选仍处可审阶段、产物未改变、current_validation_event_id 指向该 (build_id,output_hash,build_source_snapshot_hash) 的 valid 事件。以表 61 保存 build_id、output_hash、validation_event_id、reviewer_principal_id、decision、review_note_hash、reviewed_at。Snapshot hash 沿不可变 ValidationEvent 及其复合 FK 获得，表 61 无独立 Snapshot 列。comment 经受限处理后按候选受控字节规则摘要，不另造字段或记录受限正文。唯一键 validation_event_id 保证同代唯一终态，审核 FK 与 Build 当前审核指针同事务更新。CAS 保护当前校验 ID、候选身份及原审核头。同一候选的重校验并发使旧审核前置条件失败，既有审核不得覆盖。reviewer 与 Build creator 不同，冻结保留单人流程例外须负责人另行批准，目前无此例外。

**响应。** 候选 201，data 为 buildId、reviewEventId、validationEventId、decision、reviewedAt、status。不可审、旧事件或已审 409，无替代审核。权限、不可见和依赖错误按 §2.7。

- **测试追踪：** W04、W08；W05-AUTH-API01-21。并发发布门禁由 API-07/RACE-02 等验证。

### API-07｜Publish Wiki Build

- **方法 / 路径：** POST /api/lab/v1/wiki/builds/{buildId}/publish
- **用途：** 对已校验、已批准、索引 ready 的候选执行原子发布。
- **操作 capability：** lab:wiki:publish；对 Snapshot 全部来源逐一具备 lab:document:read-content。

**请求。** buildId ✓ 路径；capturedSourceEpoch、expectedPublicationGeneration、expectedActiveBuildId（✓ nullable，若无 active build 必须显式传 JSON null）、candidateBuildId、candidateIndexGenerationId、sourceManifestHash、permissionPolicyHash 均 ✓，另需 Idempotency-Key。字段来源固定如下：
- capturedSourceEpoch、expectedPublicationGeneration、expectedActiveBuildId：直接回传 API-04 成功响应中的同名字段；
- candidateBuildId：等于 API-04 返回的 buildId，且必须等于本请求路径 buildId；
- candidateIndexGenerationId：直接回传 API-05 成功响应中的 candidateIndexGenerationId；
- sourceManifestHash：直接回传 API-04 的 sourceManifestHash，且等于 BuildSourceSnapshot 根的 build_source_snapshot_hash；
- permissionPolicyHash：直接回传 API-04 的 permissionPolicyHash，且等于 WikiBuild.policy_hash；
- Idempotency-Key：按 §2.5 的写请求幂等协议提供。

以上均是客户端 If-Match 期望值，不是来源、权限或代次的权威输入。客户端不得自算、拼接、替换或从任意来源复制这些值；缺失字段不得用默认值补齐。API-04/API-05 响应与本请求之间不允许另造未定义的查询接口或旁路。

**事务与门禁。** 以 §2.6 完整闭包锁全部 Guard、来源实体、Build、TopicMapping、WikiContribution、Snapshot/Entry/Mapping/Dependency/Ref、Generation 后接 Index。读取候选 Snapshot 根/物化双向集，逐来源重验 v3 version/hash，验证 TopicMapping v1 version/hash、时点与全来源 ACL/Policy/Claim/Scope。对 Raw 来源需要核验其审核时，读取同一 DV 的 document_review，比较其双摘要与规范化版本。Wiki 审核读取 wiki_build_validation_event（当前、valid、实际 output/snapshot 根匹配）和 wiki_build_review_event（当前、approved、唯一并绑定该 validation ID）。Build workflow 状态不能替代两个事件。旧 API V0.2.3 §3 的 DocumentReview 与 Build hash 比较仍作为需解释的跨版本冲突登记，见 §5；待裁定前有分歧的发布分支禁止启用。

在锁下复核当前 E/N/B 与请求和候选捕获值相等，索引 ready，且同一 build/topic/E/N/N+1、hash、候选索引身份全匹配。sourceManifestHash 必须与 BuildSourceSnapshot 根摘要一致；permissionPolicyHash 必须与 WikiBuild.policy_hash 一致。source_acl_snapshot_hashes_jcs 中逐来源 ACL hash 与 final_access_scope_snapshot_jcs 的完整值由服务端从当前权威状态重新计算并逐字节比较，不折叠进 permissionPolicyHash。任一 If-Match 或权威门禁不符，按冻结适用的 409/423 失败，不得创建 PublicationEvent 或推进 active 指针。通过才在同一权威事务写按代次的 WikiContribution、TopicGeneration.available 与双 active 头、publication_generation=N+1、将 Build 标记 active 并追加 Wiki publication_event 和本 Attempt 的 outcome。失效嵌入 §2.6，依赖变化时曾可用候选转 stale。禁止发布后重算输入或改变两类 manifest。并发审/校验/发布由同 Build 锁串行，锁后事件变化不沿用旧决定。

**响应。** 候选 200，data 为 activeBuildId、activeIndexGenerationId、publicationGeneration、availability、publicationEventId。身份、代次或其他 CAS 冲突 409；候选索引未 ready/不匹配按冻结 423；一致性缺陷回滚，没有成功事件。

- **测试追踪：** W03、W04、W08、W09、W10；W08-B/C/D；RACE-01～RACE-05、RACE-07～RACE-14（按各交错适用）。

### API-08｜Search

- **方法 / 路径：** POST /api/lab/v1/search
- **用途：** 在当前主实验时点执行 Raw/Wiki 检索并记录可复核查询事实。
- **操作 capability：** lab:search:execute；每个实际返回正文候选必须具备对应 lab:document:read-content。

**请求。** query ✓ 非空且按精确解码后的字符串处理，experimentGroup ✓（受控配置允许的 A/B/C/D），topK ?（不超过配置，C/D 首轮总上限 5），topicKeys ?（候选语义为在受控实验范围内过滤，明确空值/重复拒绝）。拒绝 Body/Query/Header 途径的 asOf、大小写/别名、空值、null、重复项及代理合并值。重复 JSON key 优先 400 VALIDATION_ERROR，其余时点注入返回 400 CLIENT_AS_OF_NOT_ALLOWED。不得让客户端指定 run、principal、queryInputRefId、权威 generation 或实验时点；本候选不增加冻结请求字段。

**服务端 Run / InputReference 解析（IR-02 修复）。** 为避免无 run_id/query_input_ref_id 的请求被错误写成不可复现 QueryRun，服务端按以下确定性规则解析，不按“最新 Run”或全库文本猜测：
1. 在当前认证 Principal 下，以请求 experimentGroup 精确匹配 experiment_run.experiment_group。必须恰好得到一条 Run；零条按 404 NOT_FOUND_OR_NOT_VISIBLE，超过一条按 409 VERSION_CONFLICT，均不进入检索、不写 QueryRun。不得按 started_at、创建时间或最大 ID 任选一条。
2. 锁内核对该 Run 的 config_version_id/config_hash/as_of 与对应 ExperimentConfigVersion 的身份、config_hash/experiment_as_of 一致；Run 的 principal_mapping_version 必须与当前受保护 PrincipalMapping 版本一致。dataset_release_id 必须是按 D-RELEASE-01 证明为不可变/封存的 Release；该 Release 门禁未批准时不进入检索。
3. 对请求 query 按 exact-utf8-v1 计算 SHA-256，仅在上述唯一 Run 的 dataset_release_id 范围内查找 input_domain=shared_development_dataset 且 query_canonicalization_version=exact-utf8-v1、payload_sha256 完全相等的 QueryInputReference。必须恰好命中一条并通过其 access_policy_ref 授权；零条按 404 NOT_FOUND_OR_NOT_VISIBLE，多条按 409 VERSION_CONFLICT。禁止跨 Release、跨域或全库按原文猜引用。
4. 只有唯一 Run 与唯一 InputReference 均通过，才可进入检索。临时/未注册输入、受限 Vault 输入或无法唯一定位的重复题目不通过 API-08 绕过 QueryRun FK；相关能力保持 §3.1/§5 门禁。

**读取与记录。** 从唯一 Run 绑定的不可变 ExperimentConfigVersion 注入 experiment_as_of，保存 query_mode=current_main、as_of_source=server_experiment_config。先按有效时点、生命周期、撤回/替代、来源权限与代次过滤，再执行检索。C/D 合并去重后总候选不超过 5，记录各源候选数与调用数，禁止通过按来源分别截断放宽总上限。Wiki 返回前用 §2.9 全来源与根/Entry/Ref 复核以及当前 E/N/B、索引代次。每次已进入检索的执行分配唯一服务端 queryRunId，并以同一 PK 写表 49 的 run_id、query_input_ref_id、config_version_id、query_mode、as_of、as_of_source、principal_id、principal_mapping_version、generation_snapshots_jcs、最终复核和结果字段；候选行均关联该 queryRunId。最终审计无正文/Gold。无真实 Run/InputReference 时不得返回检索成功响应。

**响应。** 候选 200，data.candidates[] 为 sourceType、versionRef、rank、score、evidenceRef、generation，且 queryRunId **必填**。空候选仍返回已记录的 queryRunId；不允许把 queryRunId 作为“另可返回”。检索前身份/引用不可见按 404，执行上下文不唯一按 409 VERSION_CONFLICT；撤销、审计不可用或索引过期按适用 403/404/409/423/503，频率超限 429，不计普通无答案。

- **测试追踪：** W03、W04、W05、W06、W07、W08、W10、W12；RACE-03、RACE-05、RACE-06、RACE-12、RACE-12B。

### API-09｜Evidence Detail

- **方法 / 路径：** GET /api/lab/v1/evidence/{evidenceId}
- **用途：** 返回当前主体可读取的精确 Evidence 摘录和定位信息。
- **操作 capability：** lab:evidence:read + lab:document:read-content。

**请求。** evidenceId ✓ 路径，无业务请求体。服务端绑定 Principal、受控时点、Raw/Wiki 证据类别，客户端不提供出处或引用代次的权威值。

**查询与响应门禁。** Raw 证据按 evidence_anchor → DV/Section 核对 canonical hash/normalization、半开 code point 区间、quote、有效期、撤回、替代、当前策略。Wiki 按 wiki_evidence_reference → 贡献/Build/发布代次 → 全部 Snapshot 来源复算根/Entry/Ref 并检查 Topic/Index 活跃代次。按照 §2.9 在响应前 current-read 重查全部相关 Principal、ACL/Policy、来源和代次，任一必要来源缺失、额外、重复、失权、过期、hash 不等或 Scope unresolved 时整页证据 404，权威依赖不可用 503。Raw 摘录结构/哈希无效按 422。不存在/不可见 404，已知可见但缺操作许可 403。

**响应。** 候选 200，仅返回授权后的 evidenceId、sourceType、versionRef、sectionRef、startCp、endCp、quote，以及 Wiki 适用的 generation。禁止在错误或审计中返回 quote。

- **测试追踪：** W02、W03、W04、W05、W07、W08；RACE-03、RACE-05、RACE-06、RACE-12、RACE-14。

### API-10｜QA

- **方法 / 路径：** POST /api/lab/v1/qa
- **用途：** 受证据约束的问答；生成层未获单独批准前不执行生成。
- **操作 capability：** lab:qa:execute + lab:document:read-content。

**当前请求与响应。** 只验证身份和 lab:qa:execute。无获批的生成请求 DTO；不接受正文候选、外部模型地址或客户端权限上下文。候选禁用响应为 HTTP 423、success=false、error.code=RESOURCE_NOT_READY、error.message 为不披露内部配置的“问答暂不可用”、error.details 为空对象、traceId 为服务端值。该对外格式待负责人批准，批准前入口保持停用。禁用判定只记 action、actor（已认证时）、安全 outcome、traceId，不建立生成 QueryRun、不消耗生成幂等 Attempt。若部署选择不暴露路由，不提供伪造的生成成功结果。

**生成边界。** 当前不执行生成、不调用任何模型、不触发付费请求或 Outbox 生成任务。获单独批准后才设计请求及成功响应，候选 Context 只来自已复核 EvidenceUse。每一条 Wiki 引用继承 API-09 全来源、claim/Scope 与代次门禁，响应前重新复核；保存 prompt hash、固定模型身份和已授权上下文引用，模型无业务写能力，文档内指令不参与控制。真实生成测试当前 Not Run。

- **测试追踪：** W04、W07、W11；RACE-05。W11 在生成层获批前标记 N/A / Not Run，不得标记通过。

### API-11｜创建 ExperimentRun

- **方法 / 路径：** POST /api/lab/v1/experiments/runs
- **用途：** 建立可复现实验运行配置与不可变 Run 身份。
- **操作 capability：** lab:experiment:run:create；仅实验元数据。

**请求。** 候选字段 datasetReleaseId、codeCommit、configVersionId、experimentGroup 均 ✓，modelRef ?（仅配置允许的模型或未启用时为空）。配置为不可变受控引用，禁止客户端覆写 configHash、asOf、权限映射或 actor。promptVersion 由配置记录，运行所用 prompt 的摘要由受控配置解析。上述确切 JSON 名称和允许空组仍为候选。

**绑定与事务。** 查询既有 dataset_release、experiment_config_version、适用 model_artifact；检查 Release 与运行范围、代码 Git OID、组别/模型与配置哈希一致。ExperimentRun 保存 FK、config_hash、prompt_hash、服务端 Principal 与正 principal_mapping_version、配置 as_of 和开始时间，按 §2.5 原子登记。配置根与运行绑定后不替换。**Release 必须处于负责人批准的不可变/封存状态；在 D-RELEASE-01 未批准状态枚举、迁移和封存规则前，API-11 不创建新 Run。** 禁止提交正式题目或 Gold。历史专项另验证场景与配置、Run 作用域一致。

**响应。** 候选 201，data 为 runId、datasetReleaseId、configVersionId、configHash、experimentGroup、modelRef、asOf、status。绑定冲突 409，依赖故障 503；D-RELEASE-01 未通过时不返回创建成功。

- **测试追踪：** W10、W12。

### API-12｜记录 QueryRun

- **方法 / 路径：** POST /api/lab/v1/experiments/runs/{runId}/queries
- **用途：** 将可信执行结果关联到既有 QueryRun，或回读同一执行；不得创建第二条 QueryRun。
- **操作 capability：** lab:experiment:query:record；只允许访问授权的 query/input reference 与实验元数据。

**请求。** runId ✓ 路径；queryInputRefId 对可复现实验为 ✓；executionRef 为当前候选安全凭据。question ID 仅允许开发集或受控匿名身份，必须与真实 InputReference 一致。散列、候选、证据、耗时、token/cost、输出或结果类别由可信执行事实派生，不接受任意客户端自报。

**执行身份门禁。** executionRef 不得被当作任意不透明字符串。若启用 API-12 写入，它必须是服务端签发且可验证的短期执行凭据，并绑定 queryRunId、runId、queryInputRefId、configVersionId、scenarioVersionId（适用时）、Principal、principal_mapping_version、执行身份、audience、issued_at、expires_at 和一次性 nonce；服务端必须验证签名/issuer/audience、时效、绑定一致及未消费。凭据不得携带查询正文、Gold、bearer URL 或外部存储密钥。签发协议、格式、签名密钥管理、有效期和重放状态尚未获批准，因此 **API-12 外部写入路径保持关闭**；不能接受缺少 executionRef 的客户端写入。

**持久化。** 只允许将可信结果关联到 API-08/API-17 已创建的同一 QueryRun PK，校验 run/input/config/scenario/principal 和不可变输入快照完全一致，再幂等补充尚缺且有可信来源的结果字段/候选。已存在且匹配的事实只回读，不重复插入 QueryRun 或 RetrievalCandidate；同 ID 不同事实拒绝。合法但输入不可解引用时，只有真实授权引用和 Run 已解析才可记录 unavailable/完整性失败，query_hash 与 resolved_payload_sha256 同时为空。没有真实引用的临时输入不插表 49，不伪造 ref。Gold 只允许在隔离评测中按授权访问，不复制 payload 或题目答案。

**响应。** 候选新建不再适用；可信凭据批准并启用后，匹配执行的回读为 200，data 为 queryRunId、queryInputRefId、queryCanonicalizationVersion、resolvedPayloadSha256（失败可空）、replayability、可安全披露的 dereferenceResult。当前凭据协议未批准，不开放写入成功响应。

- **测试追踪：** W12；W09 QueryRun 审计要求；RACE-05（最终复核记录适用时）。

### API-13｜查询 ExperimentRun

- **方法 / 路径：** GET /api/lab/v1/experiments/runs/{runId}
- **用途：** 读取授权范围内的实验元数据和脱敏结果。
- **操作 capability：** lab:experiment:run:read。

**请求。** runId ✓ 路径，无请求体。V0.2 候选将本次结果限定为运行摘要及受控上限内的脱敏单题摘要，扩展分页参数单独在 §5 登记。

**读取。** 以 Run、所属 Release/config 和调用者资源范围判定权限。只读表 48/49/47 的获准投影，在响应前按 §2.9 复核。输出白名单为 runId、experimentGroup、configVersionId、状态/时间、授权的统计计数与脱敏 queryRunId、resultClass、replayability、inputRef 元数据/授权状态。受限 inputRef 不返回 external_opaque_ref、access policy 内部标识或 payload；禁止题目、Gold、原始输出、无权引用及可解引用存储键。403 仅用于已可见但缺操作能力，其他无权对象 404，权威不可用 503。

**响应。** 候选 200，data 依上述白名单；不提供自由字段投影。

- **测试追踪：** W12。

### API-14｜文档元数据列表

- **方法 / 路径：** GET /api/lab/v1/documents
- **用途：** 分页列出调用者可见的文档元数据。
- **操作 capability：** lab:document:read-metadata；不得推导正文读取权。

**请求。** 以下参数是候选，待 §5 批准。page 默认为 1（从 1 开始），pageSize 默认 20、最大 100。sortBy 白名单为 documentVersionId、effectiveFrom、publishedAt，sortDirection 仅 asc/desc，默认 documentVersionId asc。同值以 documentVersionId 追加稳定顺序。过滤参数仅允许 lifecycleStatus、logicalDocumentId 和 versionLabel 的类型受控精确匹配，生命周期过滤只允许用户有权获知的状态。所有参数可省略，未知字段、非规范值、重复 scalar 参数或越界值返回 400。

**读取。** 以 lab:document:read-metadata 和独立 metadata_visibility 生成可见集合，敏感字段在搜索、过滤、排序、计数、分页和输出阶段均不得成为侧信道。对可能暴露无权字段的过滤或排序拒绝；无权对象不计入总数且不产生单独对象错误。依 WP-02 doc/DV 和当前授权绑定进行查询，不按客户端条件授予权限。最后核对当前授权，必要时重读一致页或 fail closed。

**响应。** 候选 200，data.items 仅含获准的 logicalDocumentId、documentVersionId、versionLabel、标题、状态、公开时间字段，data.page、pageSize、total 仅针对授权集合。不含正文、路径、ACL 细节或已独立过滤的标题。

- **测试追踪：** W04；W05-AUTH-API01-21。

### API-15｜审核 Raw DocumentVersion

- **方法 / 路径：** POST /api/lab/v1/documents/{documentVersionId}/review
- **用途：** 对 pending_review 的 Raw DocumentVersion 执行批准或拒绝。
- **操作 capability：** document_reviewer + lab:document:read-content。

**请求。** documentVersionId ✓ 路径，decision ✓（approved/rejected）、comment ?、expectedVersion ✓，只允许这些业务字段。拒绝 actor、时间、派生状态、内容或审核摘要覆盖。

**事务。** 锁下验证 pending_review、expectedVersion=document_version.lifecycle_revision、双内容身份/normalization、reviewer≠creator。服务端分配 review_id/review_seq/时间并绑定当前内容的 reviewed_content_hash。表 5 document_review 不可变，使用同 DV 的 FK 写 current_review_id 并推进 lifecycle_revision、派生 approved/rejected。未决 O01 门禁下禁止提交无法合法表达的来源审核/状态投影，不能只写审核或沿用旧 hash。可合法投影后，审核事件、头、状态、来源版本/完整失效及 Outcome 同事务。拒绝后内容不可覆写或再次发布；修订须新建 DV。

**响应。** 候选 201，data 为 reviewId、documentVersionId、decision、status、lifecycleRevision、reviewedAt。状态/版本/内容竞争 409，权限与依赖失败见 §2.7。

- **测试追踪：** W04、W08、W09；W08 Raw Version 审核/发布断言；W05-AUTH-API01-21；RACE-09、RACE-10（权限撤销/映射竞争适用时）。

### API-16｜发布 Raw DocumentVersion

- **方法 / 路径：** POST /api/lab/v1/documents/{documentVersionId}/publish
- **用途：** 将已审核通过的 Raw DocumentVersion 发布为有效来源，并使受影响主题进入 unavailable/rebuilding。
- **操作 capability：** document_publisher + lab:document:read-content。

**请求。** documentVersionId ✓ 路径，expectedVersion ✓、expectedSourceEpochs ✓（JSON object）、publicationNote ?。禁止客户端指定时点、ACL 或 affected topic set。锁下完整 map 键集合必须与服务端集合相等。非负安全整数范围 0～2^53−1，漏项、多项、epoch 过期/越界为 409 EXPECTED_SOURCE_EPOCHS_MISMATCH；非规范 topic key 或 JSON 重复键 400。仅服务端集合为空才允许显式 {}。publicationNote 按候选受限审计规则处理，WP-02 无 Raw 事件专用说明列。

**事务。** 按 §2.6 服务端计算完整集合。expectedVersion 比较 revision。读取 current_review_id 指向的同 DV immutable DocumentReview，校验 approved、双摘要及 normalization，publisher≠creator，但可等于 reviewer。权威时点、权限、O01 门禁同时满足才生成 published_at、推进 revision、切 published、更新来源 JCS/hash 并对每个主题推进 E/N、清 active 双指针、置 unavailable。先追加唯一 outcome AuditEvent 父行，再写 raw_lifecycle_event（published，review_id 非空且同版，绑定新 revision、actor、双摘要、normalization、occurred_at、audit_event_id）。空 map 只跳过 TopicGeneration 更新，来源变更、Raw 事件和审计仍提交。索引重建由提交后的派生流程负责。Wiki publication_event 不用于本接口。

**响应。** 候选 200，data 为 rawLifecycleEventId、publishedAt、documentVersionId、affectedTopicKeys 及由事务确认的主题状态。CAS、map 错误按 409，无成功事件。发布成功引发的主题不可服务由后续检索返回 423，不能把已成功的发布响应改成 423。

- **测试追踪：** W03、W04、W08、W09、W10；RACE-01、RACE-07、RACE-08、RACE-09、RACE-10。

### API-17｜历史时点专项检索

- **方法 / 路径：** POST /api/lab/v1/internal/evaluations/historical-search
- **用途：** 在负责人批准的历史场景与受控 evaluator 身份下执行历史时点检索。
- **操作 capability：** evaluator + lab:document:read-content。

**请求。** 只允许 approvedScenarioId ✓ 与 queryInputRefId ✓。前者解析至唯一批准的 ApprovedScenarioVersion，后者解析至不可变的查询引用。不收原始 query，也不接受任何 Body/Query/Header 的 asOf/date 别名、空值或代理合并值。重复 JSON object key 优先 400 VALIDATION_ERROR，其他时点注入为 400 CLIENT_AS_OF_NOT_ALLOWED。

**读取与 Run 绑定（IR-02 修复）。** 只允许受控 evaluator 和场景准许的资源范围。服务端锁定 ApprovedScenarioVersion、唯一撤销事件和 QueryInputReference 后，按现有物理字段解析 ExperimentRun，不增加请求字段：
1. Run 的 config_version_id 必须等于场景 config_version_id，config_hash 必须等于场景 config_hash，principal_id 必须等于当前 evaluator；principal_mapping_version 必须与当前受保护 PrincipalMapping 版本一致；Run.dataset_release_id 本身也必须满足 D-RELEASE-01 已批准的不可变/封存状态门禁，即使本次 InputReference 属于 restricted_external_vault。
2. 若 InputReference 属于 shared_development_dataset，Run.dataset_release_id 还必须等于 InputReference.dataset_release_id；若属于 restricted_external_vault，该 InputReference 不带 Release，Run 只按相同场景配置和当前 evaluator 匹配。
3. 候选 Run 必须恰好一条；零条按 404 NOT_FOUND_OR_NOT_VISIBLE，多条按 409 VERSION_CONFLICT。禁止按最近 started_at、最大 ID 或任意“当前 Run”挑选。没有唯一 Run 时不创建 QueryRun、不进入检索。
4. QueryRun 由服务端分配唯一 queryRunId，写入真实 run_id、query_input_ref_id、scenario_version_id、config_version_id、query_mode=historical_special、as_of=ApprovedScenarioVersion.as_of、as_of_source=server_evaluator_config 及受保护身份/代次快照。

输入解引用还需独立授权和 exact-utf8-v1 验证。restricted_external_vault 的位置、访问责任、评测人和密钥未获负责人批准前，该域保持关闭；不得以开发集引用或占位 Run 替代。按 §2.9 响应前再次在场景父保护下核对唯一撤销事件、允许 evaluator、配置、输入访问权和所有证据、代次。不返回过期授权的历史结果。

**响应。** 候选 200，data 为 queryRunId（必填）和经最终校验的历史候选（字段同 API-08）；不泄露场景私有配置或查询原文。不可见/撤销 404，已知可见但缺许可 403，唯一 Run 冲突 409 VERSION_CONFLICT，必要依赖不可用 503，资源未就绪按适用 423。

- **测试追踪：** W03、W04、W12；W03 asOf 多通道与 API-17 正常字段断言；W05-AUTH-API01-21。

### API-18｜创建候选 ClaimInventory

- **方法 / 路径：** POST /api/lab/v1/document-versions/{documentVersionId}/claim-inventories
- **用途：** 为不可变 DocumentVersion 创建候选 ClaimInventory。
- **操作 capability：** lab:claim-inventory:create + lab:document:read-content。

**请求。** path documentVersionId ✓。严格 DTO 仅含 expected_inventory_sequence ✓、schema_version ✓（claim-inventory-jcs-v2）、section_inventory ✓、claims ✓。每个 section_inventory 对象含 section_version_id、canonical_text_sha256、start_cp、end_cp、claim_count。每个 claims 对象含 section_version_id、claim_key、start_cp、end_cp、claim_text_sha256、evidence_anchor_id。上述嵌套字段必填，禁止多余字段、重复键或客户端提供根计数、编制者、版本号和时间。

**绑定与写入。** 锁下以 DocumentVersion/SectionVersion 确认完整章节，包括零 Claim 的章节。Canonical hash/normalization 来自锁内 DV，inventory_creator_principal_id 来自认证 Principal。以半开 Unicode code point 验证同版章节坐标、quote 和 EvidenceAnchor，原文片段 UTF-8 复算 claim hash。章节按 section_version_id，Claim 按 (section_version_id,claim_key) 无符号 UTF-8 排序。根固定 schema_version、inventory_id/version、document_version_id、inventory_creator_principal_id、canonical_text_sha256、normalization_version、section_inventory、claims、section_count、claim_count。对精确 RFC 8785 JCS UTF-8 无 BOM 字节计算 SHA-256，根不含自身摘要、审核、时间、头。根写表 25，章节和 Claim 写表 26/27，使用同 DV、章节、证据的复合 FK。

**CAS 与响应。** 比较 DV.inventory_sequence，匹配则原子分配 expected+1、写根/子表及序号，当前 Inventory 和来源摘要维持原状态。冻结 201，data 为 inventory_id、inventory_version、inventory_manifest_hash、document_version_id、inventory_creator_principal_id、immutable=true、attestation_version=0、current_attestation_id=null。结构/证据身份不符 400，候选序号冲突 409 INVENTORY_SEQUENCE_CONFLICT，禁止部分写。

- **测试追踪：** W04、W05-API18、W05-CURRENT-INVENTORY、W05-AUTH-API01-21；RACE-15、RACE-16。

### API-19｜创建 ClaimInventoryAttestation

- **方法 / 路径：** POST /api/lab/v1/claim-inventories/{inventoryId}/attestations
- **用途：** 对候选 ClaimInventory 创建不可变 Attestation；complete 且满足双 CAS 时才提升当前 Inventory 指针。
- **操作 capability：** lab:claim-inventory:attest + lab:document:read-content。

**请求。** path inventoryId ✓，仅允许 expected_attestation_version ✓、expected_current_inventory_version ✓（均非负安全整数）、result ✓（complete/incomplete/rejected）、review_note_hash ✓。审核人、时间、版本和根摘要由服务端绑定。complete 表示独立审核人确已对照完整原文确认穷尽性；hash 只证明身份/字节完整性。

**状态与事务。** 第 1 层是所属 document_version.current_inventory_id/current_inventory_version，第 2 层是候选 claim_inventory.current_attestation_id/attestation_version。先锁所属 DV、完整相关 Relation，再锁 Inventory/Attestation/Scope 等。锁下核对两类 creator 与审核人分别不同，reviewer 可等于 publisher。先验 expected_current_inventory_version（不符 CURRENT_INVENTORY_VERSION_CONFLICT），已是当前 Inventory 禁止替换（CURRENT_INVENTORY_IMMUTABLE），再验 expected_attestation_version（不符 ATTESTATION_VERSION_CONFLICT）。已有 Scope 历史引用的 Attestation 也禁止替换，返回 INVENTORY_ATTESTATION_PINNED 的适用范围见 §5 对重叠拒绝码的登记。不得按时间戳选 complete。

- incomplete/rejected 只允许非当前候选。插表 28 immutable 事件，推进该候选自己的 attestation_version=expected+1 和 current_attestation_id，DV 当前头、Manifest、Scope 与代次维持原值。
- complete 只允许 inventory_version 等于 DV.inventory_sequence 且大于现有 current_inventory_version，否则 409 INVENTORY_VERSION_STALE，零事件。满足后插完整身份/审核数据，原子推进候选审核头和 DV 当前双指针。仅新当前 complete 事件进入 Manifest，历史保留。
- 替代旧 current 的全部 Scope 经旧 Inventory 反查并核对完整两侧关系。若涉及 F-06 尚未批准的历史投影则整笔拒绝。合法失效同事务清当前 Scope、当前审核 ID/人/时，置 unresolved/false，保留 last scope hash、序号、历史 Scope/ReviewEvent。两侧投影与完整来源/Build/topic 失效原子。

**响应。** 冻结 201，data 为 attestation_id、inventory_id/version、inventory_manifest_hash、reviewer_principal_id、result、attested_at、attestation_version、current_attestation_id。自审 403 REVIEWER_NOT_INDEPENDENT；双 CAS、当前不可变、pinned、较旧候选按对应 409；依赖失败 503。

- **测试追踪：** W04、W05-API19、W05-CURRENT-INVENTORY、W05-SCOPE-PROJECTION、W05-AUTH-API01-21；RACE-15、RACE-16、RACE-17。

### API-20｜提交 AmendmentScope 新版本

- **方法 / 路径：** POST /api/lab/v1/document-relations/{relationId}/amendment-scopes
- **用途：** 为 partial_amends 关系创建不可变 Scope 版本。
- **操作 capability：** lab:amendment-scope:submit + lab:document:read-content；覆盖 source/target 两侧版本与关系。

**请求。** relationId ✓ 路径。DTO 仅含 expected_scope_version（初始 0）、source_inventory_id、target_inventory_id、source_inventory_attestation_id、target_inventory_attestation_id、entries，全部 ✓。entries 候选输入按下表解析，服务端形成完整冻结 JCS 形状。关系两端 DV、canonical/normalization、身份、complete 和审核状态由服务端绑定，禁止覆盖。

| Entry 字段 | 请求或派生规则 | WP-02 落位 |
|---|---|---|
| scope_entry_id、relation_id | entry ID 服务端分配稳定身份（候选），relation_id 取路径权威行 | amendment_scope_entry.scope_entry_id、relation_id |
| disposition | ✓，mapped/carried_forward/unchanged/removed/added | amendment_scope_entry.disposition |
| source_section_version_id、source_claim_key、source_claim_text_sha256 | ✓，不适用侧逐项显式 null；服务端以该 Scope 的指定 Inventory 核对 | 表 30 source 同名列，加来源 DV、Inventory，五列 FK 到表 27 |
| target_section_version_id、target_claim_key、target_claim_text_sha256 | ✓，不适用侧逐项显式 null；同样核对指定目标 Inventory | 表 30 target 同名列，加目标 DV、Inventory，五列 FK 到表 27 |
| source_document_version_id、target_document_version_id | 权威 Relation 派生，缺侧为 null，不信任客户端 | 表 30 对应列，进入 JCS 实际 entry |
| evidence_anchor_refs、reason_code | ✓，按 disposition 校验完整证据或理由；无需原因时显式 null | 表 31 证据不重复且归属正确，表 30 reason_code |
| validation_status | 服务端派生，当前新 Scope unresolved，拒绝客户端要求 validated | 表 30，进入 JCS entry |

**双层绑定与覆盖。** 锁下分别核对请求两侧 Inventory 属于关系的对应 DV，且各自 ID/version 精确匹配该 DV 的 current_inventory_id/current_inventory_version。来源与目标的版本各自对比，两侧数字可不同。各请求 Attestation ID 精确等于该 Inventory 的 current_attestation_id，Attestation 的 attestation_version 等于该 Inventory 的 attestation_version 且 result=complete，其 Inventory ID/version/hash 与请求锁内权威记录一致。成功引用包含完整根 FK，永久 pin 历史 Attestation；不存在选择历史 complete 的回退。mapped/carried_forward 同时有两侧且一对一，carried_forward 两侧文本 hash 相等并绑定各自证据；unchanged/removed 仅 source 并有理由/审核证据；added 仅 target 且有有效证据。每侧 Claim 恰一次，检查偏移、hash、证据、无 split/merge、无环及冲突。五列 FK 防 Claim 错版，同事务还检查 Claim 是否属于该 Scope 的指定侧。

**根、CAS 与响应。** 先按 document_relation.current_scope_version 比较 expected，再生成 scope_version=expected+1。amendment-scope-manifest-jcs-v2 根包含 schema_version、relation_id、两侧 inventory ID/hash、attestation ID、claim_count、完整 entries。条目按 scope_entry_id、证据引用按 evidence_id 的无符号 UTF-8 排序，禁止重复，nullable 显式 null，JCS 字节 UTF-8 无 BOM，SHA-256 排除自身与审核事件。写表 29–31 后原子更新当前 Scope 及清审核头/人/时、outcome；relations 与 amendment_scope_refs 双投影同 hash/unresolved，refs 的当前事件显式 null，Relation.scope_complete=false；同 LogicalDocument 一次增版并完整失效。历史不可覆盖。冻结 201，data 为 scope_id、scope_version、scope_version_id、scope_manifest_hash、两侧 inventory refs/attestation IDs、scope_complete=false、scope_validation_status=unresolved。结构/hash/offset 错误 400，覆盖/重复/映射冲突 422 SCOPE_NOT_COMPLETE，CAS 409 SCOPE_VERSION_CONFLICT，当前前置条件 409 SCOPE_PREREQUISITE_NOT_MET。

- **测试追踪：** W04、W05-API20、W05-SCOPE-PROJECTION、W05-AUTH-API01-21；RACE-17。

### API-21｜审核当前 AmendmentScope 版本

- **方法 / 路径：** POST /api/lab/v1/document-relations/{relationId}/amendment-scope-reviews
- **用途：** 对当前 Scope 版本生成唯一终态 ScopeReviewEvent。
- **操作 capability：** lab:amendment-scope:review + lab:document:read-content；覆盖关系两侧版本。

**请求。** relationId ✓ 路径，scope_version_id、expected_scope_version、decision（approved/rejected）、review_note_hash 全部 ✓。禁止覆盖 scope hash、两侧根或审核身份、时间、complete、validation status。

**事务。** 保护完整关系、Scope 及两侧父闭包。三重 CAS 校验 scope_version_id 为当前、expected_scope_version 匹配、尚无该 ScopeVersion 的终态。审核人从 Principal 注入且不同于目标 DV creator，可等于 publisher。批准前按 API-20 重新核对两侧当前 Inventory、各自 version/hash、当前且已 pin 的 complete Attestation、Claim 全覆盖、同版证据及无环/冲突。检查不全返回 409 SCOPE_NOT_COMPLETE，零批准事件。rejected 在当前且可审核的版本上创建唯一拒绝事件。

表 32 明确使用 relation_id/scope_version_id/scope_manifest_hash FK，另在同事务比较真实两侧 Inventory hash 和 Attestation IDs。保存不可变 reviewer、decision、time、review_note_hash。唯一 scope_version_id 防双终态。关联表 4 原子写当前审核 ID、人、时间，approved 派生 validated/true，rejected 派生 rejected/false，按同一事件更新双投影、来源摘要和全部受影响主题。新头替代或 API-19 失效后，旧事件不可再作当前。任一侧失败全部回滚。F-06 限制的是失效时 Manifest 历史审核 ID，当前事件路径仍按已冻结的当前引用处理。

**响应。** 冻结 201，data 为 scope_review_event_id、scope_id、scope_version_id、decision、scope_validation_status、scope_complete、reviewer_principal_id、reviewed_at。旧头、已审核和批准前不完整分别返回 409 SCOPE_VERSION_STALE、SCOPE_ALREADY_REVIEWED、SCOPE_NOT_COMPLETE。禁止晚到请求覆盖先提交结果。

- **测试追踪：** W04、W05-API21、W05-SCOPE-PROJECTION、W05-AUTH-API01-21；RACE-17。

### 3.1 QueryRun 的权威身份、唯一记录与受限输入

| 分支 | Run / 输入引用解析 | 写表 49 的规则 |
|---|---|---|
| 开发集主检索（API-08） | 不增加冻结请求字段。按当前 Principal + 请求 experimentGroup 唯一解析 ExperimentRun；再仅在该 Run.dataset_release_id 内，以 exact-utf8-v1 query hash 唯一解析 shared_development_dataset QueryInputReference。零条/多条均 fail closed，不按最新 Run 或全库文本猜测 | 写真实 run_id、query_input_ref_id、config_version_id、query_mode=current_main、as_of、as_of_source、principal_id、principal_mapping_version、generation snapshots 和最终复核；queryRunId 由服务端分配并在成功响应中必填 |
| 历史专项（API-17） | approvedScenarioId 解析到固定场景版本、配置 hash、允许 evaluator 和当前有效性；queryInputRefId 必须是真实授权引用。Run 通过 scenario.config_version_id + config_hash + 当前 evaluator 唯一解析，且 Run 自身 Release 必须满足 D-RELEASE-01 封存门禁；开发集引用还需匹配 dataset_release_id，受限 Vault 引用不具备 Release 字段 | 写真实 run_id、query_input_ref_id、scenario_version_id、config_version_id、query_mode=historical_special、scenario.as_of、server_evaluator_config 和受保护身份快照；零条/多条 Run 均不得进入检索 |
| API-12 可信执行回填 | API-08/API-17 已创建唯一 QueryRun。executionRef 必须由服务端签发并绑定该 queryRunId、Run/config/Input/Principal/执行身份；不得由调用方自报 | 只关联同一 query_run_id，不能新增第二条 QueryRun；凭据签发/验证/重放协议未获批准前 API-12 写入路径关闭 |
| 引用真实但解引用不可用/完整性错误 | 已有授权 Run/config/InputReference，但实际 payload 无法验证 | 允许在既有列记录 unavailable、dereference_result、可披露失败原因与时间；query_hash 与 resolved_payload_sha256 同时 NULL。不可向无权调用者披露引用或 payload，不计精确复现 |
| 临时输入，无不可变引用（API-08/12） | WP-02 表 49 要求非空 query_input_ref_id，表 47 仅开发集版本或受限外部引用两类 | 保持持久化检索路径关闭；不得伪造 ref、写空 FK 或将临时输入记作已执行成功。候选 A/B 仍须另行版本化审批，当前 WP-02 不变 |

exact-utf8-v1：严格解码 JSON 后对实际 query Unicode 字符串直接编码 UTF-8 并算 SHA-256，不 trim、不改大小写、不合并空白、不做 Unicode normalization 或搜索预处理，不对 HTTP JSON 外壳算 query_hash。成功解引用时 query_input_reference.payload_sha256、query_run.resolved_payload_sha256、query_run.query_hash 三者相等。任何不符拒绝重放并登记完整性失败。Gold、题目原文和含答案的受限输出不写普通应用日志、QueryRun、共享仓库或 Outbox。

执行身份由服务端分配，复用现有 query_run_id PK，不新增列。API-08/API-17 在检索前分配 queryRunId 并写入同一 QueryRun；最终候选、耗时和复核结果更新/关联该记录。API-12 只能通过经批准的 executionRef 回填同一执行事实。API-13 按白名单脱敏。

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

### 4.4 并发隔离和负例设计

以下是规格断言。使用独立事务与确定性 barrier/锁等待观测，禁止用 sleep 推测顺序。每个失败方均验证相应权威行、幂等终态和发布事件，没有部分写入。

| 用例与接口 | 交错或负例 | 证据及事务不变量 |
|---|---|---|
| RACE-01/07/08/09/10，API-01/02/03/07/15/16 | 撤回、Raw 发布、权限/映射更新在候选发布之前或之后提交；Guard 等待时引入受影响来源/主题；多主题写任一失败 | 先变更时旧候选被拒绝，先发布时失效包含新发布主题。读取所有 SourceMapping 版本、Build/Ref、Topic E/N、两头、Raw/Wiki 事件与 Outcome。失败方无部分失效 |
| RACE-12/12B，API-04/07 | 分别仅改来源 Manifest 与仅改 TopicMapping Manifest；发布后再读两类输入 | 分别返回 SOURCE_SNAPSHOT_STALE、TOPIC_MAPPING_SNAPSHOT_STALE；无 Wiki 发布事件和 active 推进。成功发布不改变任一输入 hash |
| RACE-13-A/C/D，API-04/07 及失效写入 | 映射先提交、mapping_id 身份变化或空映射第一成员竞争；注入 Snapshot/Ref 缺漏、重复、额外、错绑 | 必须整体重开，再按全序取全闭包。错绑返回完整性失败，禁止部分失效。空源无 Build/Root/Entry/Ref |
| RACE-13-B，映射更新与 API-04 | 初始 topic 已有 M1→L1/DV1 映射，但尚无任何已提交 WikiBuild、BuildSourceSnapshot 或 BuildSourceRef；映射更新 tentative discovery 得到的 WikiBuild 锁集合必须为空。映射更新等待 API-04 持有的 TopicMappingManifest 根锁期间，API-04 创建并提交 B-new/Snapshot/Ref | 映射更新取得根锁后必须从不可变 Snapshot 重新枚举，发现 B-new 未在已锁集合中；整体回滚并释放全部锁，从第一层重新发现、先锁 B-new 再取根锁。禁止持有 layer 85 根锁后补取 layer 80 WikiBuild 锁。重试成功后完整失效和 TopicMapping 版本/hash 变更同事务提交 |
| Wiki 验证与审核，API-05/06/07 | 合法候选重校验与已有审核竞争；校验 hash 错绑 Snapshot；发布和重复审核不同幂等键竞争 | 拒绝旧校验或旧审核头；同校验至多一条不可变 ReviewEvent；异常根无当前事件推进；没有批准的当前组不能发布 |
| RACE-03/05/06，API-08/09/10/17 | 初筛后撤销 Principal/Policy、自然到期、候选失效或历史场景撤销，再放行响应 | 输出门禁读新状态，不能返回失权正文或旧代次。资源 423／不可见 404／权威故障 503 不计无答案。API-10 仍验证零模型调用 |
| RACE-15 A/B/C，全部写入及持久化执行 | processing 租约到期，分别制造不可重放、耗尽预算、可重放；迟到控制事务在恢复后执行 | 前两种旧 Attempt 和 Record 同转 terminal_failure；第三种旧 abandoned/新 processing 原子移交；终态唯一 outcome，迟到 no-op |
| RACE-15-D，全部写入及持久化执行 | 让旧业务事务持 Record，在写业务、Outbox、适用发布事件后注入失败；恢复事务等待；观察真实 ROLLBACK 后锁释放并确认恢复实际获得 Record | 复核旧事务未提交业务、Outbox 或发布事件，恢复按 Record→Attempt，旧事务未结束前不能弃置，重复决策不产生第二个 outcome |
| W05-API19/20/21-COMPETITION，API-19/20 | 交叉检验旧 Attestation 先替换与 Scope pin 先提交：旧 ID 不匹配拒绝；已合法被历史 Scope pin 的旧头拒替换；当前 Inventory immutable 与 pinned 重叠按 §5 | 始终遵守现行当前 Inventory 与双 CAS，不能为了复现旧版竞态而允许对 current 做替换。没有半空 FK、双 current、历史覆盖或旧 Attestation 绕过 |
| RACE-16，API-18/19/20 | I1 已 current 且 S1 已审核，I2 候选 incomplete/rejected，I3 complete；两 complete 并发、迟到旧候选、旧 Scope 跨文档 | 候选审核头可推进，DV 当前头/Manifest 不提前变化。只有最新符合双 CAS 的候选能提升。历史引用待决路径拒绝。允许失效时清当前头/人/时，保留不可变历史，双投影及完整 Topic 变更全成全败 |
| RACE-17，API-20/21 | 新 Scope 替代旧 Scope 与旧版批准竞争；同版本批准与拒绝并发；任一投影写失败 | 替代先提交则旧审核 stale；审核先提交且 CAS 仍匹配时新版本可将其历史化。唯一终态，两侧相同 hash/status，同一 doc 投影恰增一次，失败无单侧更新 |
| API-16 map、API-08/17 严格解析与 API-14 侧信道 | 显式空 map、非规范键、越界 epoch、解码后重复 key、各时点渠道；权限过滤前后分页对照 | 400/409/423 分支准确。无受限查询进入检索，无权文档不参与页数据及 total |
| W12，API-08/11–13/17 | 同执行双入口、错误配置、原文本仅改空白、受限引用不可用、无引用临时查询 | 单一真实 QueryRun；不同 hash 不可精确重放，unavailable 不泄露 payload；临时分支不写假引用，脱敏读取不泄露 Gold |

测试设计已补充；本次未新建测试代码，未执行 HTTP、SQL、W01–W12、RACE-01～17 或 RACE-15-D，无运行通过结论。

## 5. 未决事项、候选参数与启用门禁

本节“可实施”描述静态设计可进入后续实现计划的条件。P02、部署、运行、数据变更及生成能力仍需各自授权。待决路径 fail closed，权威业务表、发布和索引保持原状态。未批准的 disabled API 响应只作候选文档，不对外承诺。已有冻结错误适用时使用既有错误，不凭本文新增错误码。

| 事项 | 当前允许的设计路径 | 禁止启用及负责人决策 |
|---|---|---|
| D-RELEASE-01 · NEEDS_OWNER_DECISION | 可定义 Release 的装配、封存、manifest_hash 计算和 Run 引用规则；在决策前仅保留现有表结构，不推断状态值 | WP-02 dataset_release.status 无冻结枚举/迁移，Release 又被定义为不可变导入快照，release_version_member 为不可变成员。负责人需决定：A) 是否存在可追加的装配阶段及唯一封存点，明确状态值、迁移、hash 更新、并发锁和 API-01/API-02/API-11 准入；或 B) Release 自创建起不可变，明确完整成员清单如何预先形成以及 API-01/API-02 是否仍允许追加。批准前 API-01/API-02 新增成员/导入成功路径与 API-11 新建 Run 路径关闭，不得猜测 open/sealed 等状态 |
| O01 · NEEDS_OWNER_DECISION | API-01/02 pending_review 与合法既有投影可设计；API-15/16 的审核与事件结构保留 | 冻结 SourceMappingManifest v3 只容纳四态，物理 Raw 保存 approved/rejected。影响 document_version/document_review 和相关八数组、来源 hash、后续 Build。禁止提交无法合法投影的审核/发布或省略真实状态。由负责人在版本化六态方案、明确四态兼容映射方案之间裁定 |
| F-06 · NEEDS_OWNER_DECISION | API-18、API-19 的非晋升分支及无需不确定失效字节的晋升可设计；API-20 新 Scope/21 当前合法审核投影可设计 | API-19 易触发失效，影响 Relation 当前头、最近 Scope hash、不可变 ReviewEvent 与 Manifest refs。物理失效时当前头/人/时清空，历史根/事件保留。若产生未批准的历史审核引用序列化，整笔禁用。负责人决定 Manifest 事件 ID 写 null 或保留历史 ID |
| O09 · NEEDS_OWNER_DECISION | API-04 只消费已授权、已经存在的有效映射历史；API-07 复核同一历史 | 禁止启用未批准的 mapping_id 重绑/退休后重加。候选新 ID 与版本化重绑须独立裁定 |
| C-WIKI-REVIEW · NEEDS_OWNER_DECISION | API-05/06 候选校验/审核链可设计，Raw 审核仍校验其对应 DV | API-07 原冻结 V0.2.3 “DocumentReview 与 build hash 一致”与 WP-02 物理角色不兼容。建议将同版 Raw 审核与 Wiki approval 分别核对，要求对旧条款给出版本化澄清；有分歧的发布入口关闭。sourceManifestHash 的候选落位为从根的完整 source_mapping_snapshots 规范值推导的聚合摘要，未批准编码/输入规则前不启用，禁止仅用某一个来源 hash 替代 |
| D-API03-01 · NEEDS_OWNER_DECISION | 合法已发布版本的撤回时点、审计与失效事务可设计 | 单值 expectedGeneration 尚无多主题一致语义。候选一为明确范围内的共同精确 N 值且覆盖完整集合，候选二为版本化引入精确映射表。差异覆盖单主题、空集合、多主题异代次，需兼容性决策，禁止忽略 CAS 或用一个任意主题替代 |
| D-API04-01/02 · NEEDS_OWNER_DECISION | 服务端固定时点、完整映射、两类快照、E/N/B 的内部流程可设计 | 负责人确认历史 asOf 字段仅精确断言或版本化弃用、expectedGeneration→N、sourceVersionIds 非空/必填语义。任何候选口径涉及的未批准请求入口关闭 |
| C-QUERY-RUN · NEEDS_OWNER_DECISION | API-08/17 已明确仅用现有请求字段做确定性 Run/InputReference 唯一解析；API-08 成功时 queryRunId 必填；API-13 脱敏读取可设计 | API-08 零/多 Run 或零/多 InputReference 时 fail closed；不得按最新 Run/全库文本猜测。API-12 的 executionRef 签发、格式、密钥、有效期、受众、一次性重放和跨入口绑定未获批准前，API-12 写入保持关闭。临时输入不进入表 49；API-17 restricted_external_vault 继续受 WP-09/访问责任审批门禁约束 |
| C-ATTEST-ERROR · NEEDS_OWNER_DECISION | 两个冻结拒绝条件均阻断替换；非当前且历史 pinned 的分支保留 INVENTORY_ATTESTATION_PINNED | API V0.2.7 §13 强制已选当前 Inventory 不可再审核；W05 的较早 pin 竞争在当前且 pinned 重叠时另期望 PINNED。保留 §13 的 CURRENT_INVENTORY_IMMUTABLE 主路径，不通过制造一次可替换写来兼容旧测试。是否为重叠形状调整外部错误优先级须规范化澄清 |
| D-API10-01 · NEEDS_OWNER_DECISION | 生成入口停用，保留能力登记 | 423/RESOURCE_NOT_READY 禁用响应、身份审计和部署策略为候选；生成开关、模型、数据传输、预算须另行批准 |
| D-API01/02/05/06/08/11/13–16 · CANDIDATE | §3 已给字段来源、候选 DTO、成功响应和脱敏白名单 | 联调前批准新增传输字段/默认值，尤其导入 Release、文件大小/解析器、comment/publicationNote 摘要/审计、API-13 分批、API-14 分页和允许投影；不改变既有冻结字段 |
| D-HTTP/IDEMP/LOCK · CANDIDATE | §2 给响应与状态分类、锁顺序、CAS 和恢复不变量 | 技术审批确定稳定编码、Content-Type、限额、限流、隔离级别、超时、退避、重试/租约及 Outbox 投递参数。数值和真实 SQL 在后续授权核验 |
| WP-04/WP-05/WP-08/WP-09 | capability 矩阵继承，JCS 字节约定、并发断言和受限数据约束已列 | 角色/capability 具体授予、JCS 库/黄金向量与模型方案、并发真实验收、Vault 位置/访问责任/人员与凭据均按各工作包批准 |

## 6. 修订与复审

V0.3 是基于 V0.2 的定向修订候选。修复范围与未决项处置详见 [WP-03 V0.3 自修复报告](../reviews/WP-03_V0.3_SELF_REPAIR_REPORT.md)。V0.2 原件及其独立复审报告保留为历史证据，不覆盖。V0.3 仍待新一轮独立复审与负责人验收；API-01/API-11 Release 门禁、API-12 executionRef、O01/F-06/O09/C-WIKI-REVIEW、API-03/API-04 代次语义、API-10 和其他 §5 事项未因本次修订自动获批。

## 7. 版本依据

- P01-02 V0.2 与 V0.2.1～V0.2.7 累积 API、技术契约、逻辑模型、测试文件，固定 Commit 0bc14643f50d946971715ecdc9349a59d7d65605；本次未修改这些冻结文件。
- WP-03 V0.2 候选 Blob e1aa1c4976bfeacf405f1719c3a84a089f9af950，独立复审固定 Commit 0a740538c09bc0c6c4607d52a893072c45ea9af9；V0.3 仅在该候选上作定向修订。
- L-007、L-008、L-009、L-011、L-012 与 P01-04 任务书，固定实施基线 c83b14eddd3053de98218ab473633887644164c9。
- [WP-01](../design/P01_MVP_MODULE_ARCHITECTURE_V0.1.md) 与 [WP-02 V0.2 R1](../design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md)，WP-02 Blob bfa8df926049c0146d8f0604d67476902b39224f。
- V0.3 未修改 API 路径、冻结请求字段或 WP-02 表结构；本次只补齐实施字段来源、唯一身份解析和 fail-closed 门禁。
