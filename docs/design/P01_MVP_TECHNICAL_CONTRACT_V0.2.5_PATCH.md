# P01-02｜MVP 技术契约 V0.2.5 修订补丁

- 修订基线：V0.2.4 Candidate，固定父提交 84adc7f313de3799844decdc5ed060df309b0a8b。
- 上游：V0.2 + V0.2.1 + V0.2.2 + V0.2.3 + V0.2.4，必须按版本顺序累积阅读。
- 状态：**V0.2.5 Candidate；待第七轮 03 独立复审；未冻结、未实施。**
- 适用范围：独立 OA Knowledge Lab；不改变正式 OA。
- 本补丁只处理第六轮报告中的 R06-P1-01、R06-P2-01～05 所列问题，不重写总体架构。

## 1. P1-09｜PrincipalMappingDomain 依赖注册、注销与迁移保护

### 1.1 权威依赖关系

1. 新增权威逻辑关系 PrincipalMappingDependency，唯一键为 (principal_mapping_domain_key, logical_document_id)。
2. 该关系是按 PrincipalMappingDomain 反向枚举 LogicalDocument 的权威来源；不得只依赖非事务性缓存、搜索索引或异步物化视图。
3. 每个 LogicalDocument 的 principal_mapping_snapshots 必须与 PrincipalMappingDependency 一一对应，且记录相同的 mapping_version、mapping_hash。
4. 新增、删除或变更 PrincipalMappingDependency 与 LogicalDocument.principal_mapping_snapshots 必须在同一个权威事务中完成，并同步递增该 LogicalDocument 的 source_mapping_version、重算 source_mapping_hash。
5. 反向关系与快照不一致、存在未登记依赖、重复关系或无法完整枚举时，相关写操作必须 fail closed；不得按部分集合提交。

### 1.2 依赖关系写入必须取得共享保护

以下所有写路径均必须先取得对应 PrincipalMappingGuard 共享保护，再取得 LogicalDocument 根 guard：

- 新增 LogicalDocument 对 PrincipalMappingDomain 的依赖；
- 删除已有依赖；
- 修改依赖绑定、映射域归属或其他影响映射快照的属性；
- 导入、后台管理、批处理、异步任务及内部维护流程中的同类写入。

若一次变更涉及旧、新两个 PrincipalMappingDomain，必须先收集两个域，按 (guard_type_rank, UTF-8 guard_key bytes) 排序，一次性取得全部共享保护；随后取得 LogicalDocument guard。不得先持有 LogicalDocument guard 再补取映射域 guard。

修改 Principal/role/department 映射定义本身必须取得对应 PrincipalMappingGuard 排他保护。排他保护期间，服务端通过权威 PrincipalMappingDependency 反向枚举完整受影响 LogicalDocument 集合，按 logical_document_id 稳定升序取得根 guard，并锁后重新枚举、复核集合。

### 1.3 两种竞争交错的强制结果

- 映射定义更新先取得排他保护：依赖新增/删除/迁移事务必须等待；更新提交后，依赖写事务恢复并读取新 mapping_version/hash，再原子维护反向关系与 LogicalDocument 快照。
- 依赖新增/删除/迁移先取得共享保护：映射定义更新必须等待；依赖事务提交后，映射更新必须重新枚举并包含最新依赖集合。
- 若锁后 current-read 发现未持有 guard 的 LogicalDocument，必须整体回滚，扩展根集合并从 Guard 全序第一层重新取得锁；禁止持锁后补取更低序 guard。
- 删除依赖时，旧域的共享保护必须一直持有到反向关系和 LogicalDocument 快照均提交。
- 迁移依赖时，旧域和新域共享保护、反向关系移除/新增、快照移除/新增、source_mapping_version/hash 更新必须同事务提交。

### 1.4 与 AccessScope 保护的组合

PolicyGuard 与 PrincipalMappingGuard 均必须在 LogicalDocument guard 之前取得。多域、多类型 guard 的全序为 (guard_type_rank, guard_key UTF-8 无符号字节序)，PolicyGuard rank=10、PrincipalMappingGuard rank=20。先收集完整 guard 集合，再排序、一次性获取；不得在持有后序锁后补取前序锁。

## 2. P2-10｜幂等 Attempt 生命周期与租约接管审计

### 2.1 独立 IdempotencyAttempt

在既有 IdempotencyRecord 之外，增加独立逻辑实体 IdempotencyAttempt。每次成功领取的 attempt_id 必须对应一条独立记录，记录至少包含：

- idempotency_record_id；
- attempt_id（不可变且不可猜测）；
- attempt_status：processing / succeeded / retryable_failure / terminal_failure / abandoned；
- started_at、finished_at；
- outcome_code；
- outcome_audit_event_id。

唯一约束为 (idempotency_record_id, attempt_id)。IdempotencyRecord.current_attempt_id 只指向当前 attempt；不得用当前记录覆盖或抹去历史 attempt 的最终结果。

### 2.2 锁顺序与事务边界

1. Reservation 控制事务仅锁 IdempotencyRecord，创建新的 IdempotencyAttempt(processing)，设置 current_attempt_id、attempt_count、lease_expires_at；不取得任何业务 Guard。
2. 业务事务开始后的第一项加锁操作必须是 IdempotencyRecord；随后锁定其 current_attempt_id 对应的 IdempotencyAttempt。两者均校验成功后，才可取得 PolicyGuard、PrincipalMappingGuard 和其他业务锁。
3. 业务成功时，在同一业务事务内将 Attempt 标记 succeeded、写入唯一 outcome AuditEvent，并将 IdempotencyRecord 标记 succeeded、保存不可变 result_ref。PublicationEvent 仅在实际成功发布时产生。
4. 业务事务回滚并释放所有锁后，失败控制事务按顺序锁 IdempotencyRecord、对应 IdempotencyAttempt。若该 attempt 仍为当前 processing attempt，则原子写入 retryable_failure 或 terminal_failure、完成时间和唯一 outcome AuditEvent；若 attempt 已被接管或已有终态，则不得重复写事件。
5. 失败控制事务自身失败时，不得声称失败状态或审计已经持久化；记录保持可恢复状态，由租约接管事务完成旧 attempt 的最终归档。
6. 每个已领取并完成的 attempt 恰有一条 outcome AuditEvent。逻辑唯一键为 (idempotency_record_id, attempt_id)，事件包含 outcome、attempt_id、request/idempotency 关联、时间和必要原因码。不得依赖事后人工补日志。

### 2.3 租约接管与失败控制事务竞争

租约恢复控制事务必须先锁 IdempotencyRecord，再锁旧 IdempotencyAttempt，并复核：

- IdempotencyRecord 仍指向该旧 attempt；
- 旧 attempt 仍为 processing；
- lease_expires_at 已到期；
- 当前业务事务已释放 IdempotencyRecord 行锁。

业务事务从入口到提交/回滚始终持有 IdempotencyRecord 行锁。因此，租约恢复事务只有在成功取得该行锁后，才可证明旧业务事务已结束；仅凭墙上时钟到期不得抢占仍持锁的业务事务。

若租约恢复事务先于旧 attempt 的失败控制事务取得锁，则必须在同一控制事务中：
1. 将旧 attempt 标记 abandoned；
2. 写入该旧 attempt 唯一的 outcome AuditEvent，outcome=abandoned；
3. 创建新的 IdempotencyAttempt(processing)；
4. 更新 IdempotencyRecord.current_attempt_id、attempt_count 和租约；
5. 原子提交。

若失败控制事务先取得锁，则先将旧 attempt 标记 retryable_failure/terminal_failure 并写唯一 AuditEvent；租约恢复事务随后只能基于已持久化状态领取新 attempt，不得再次为旧 attempt 写事件。

旧失败控制事务晚到时，必须读取 Attempt 的已完成状态并无副作用退出。不得覆盖新 attempt，不得重复 AuditEvent。

### 2.4 Attempt 与 AuditEvent 不变量

- 每个已领取 attempt 只有一个最终 outcome：succeeded、retryable_failure、terminal_failure 或 abandoned。
- 每个已完成 attempt 恰有一条 outcome AuditEvent；记录状态与事件必须在同一权威事务提交。
- 一个 attempt 不得同时具有两个不同终态。
- 幂等重放不创建新 attempt，也不重复写 outcome AuditEvent 或 PublicationEvent。
- 同 key、不同 request_hash 返回 409 IDEMPOTENCY_CONFLICT；其他 attempt 仍 processing 返回 409 IDEMPOTENCY_IN_PROGRESS。
- 租约恢复等待超时只能返回 in-progress/依赖不可用，不得假定旧事务已经结束。

### 2.5 全局锁序的确定性全序

所有写事务的锁排序键统一为：

(lock_layer_rank, entity_type_rank, stable_id_utf8_bytes)

其中：
- lock_layer_rank 决定跨业务层级顺序；
- entity_type_rank 是下表规定的固定整数，不使用实体名称的运行时字典序推断；
- stable_id_utf8_bytes 按 UTF-8 无符号字节序升序；
- 复合稳定 ID 使用长度前缀编码后的 UTF-8 字节序，禁止使用可能产生歧义的简单分隔符拼接；
- 同一事务同一逻辑行只锁一次；重复键拒绝或去重后验证。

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
| 60 | 30 | PolicyVersion / PolicyDefinition |
| 70 | 10 | DocumentReview |
| 70 | 20 | ClaimInventory |
| 70 | 30 | ClaimInventoryAttestation |
| 70 | 40 | AmendmentScope |
| 70 | 50 | ScopeReviewEvent |
| 80 | 0 | WikiBuild |
| 90 | 10 | WikiContribution |
| 90 | 20 | BuildSourceSnapshot / BuildSourceSnapshotEntry |
| 90 | 30 | SourceTopicMapping |
| 90 | 40 | PrincipalMappingDependency |
| 100 | 0 | TopicGeneration |
| 110 | 0 | SearchIndexGeneration |
| 120 | 10 | PublicationEvent |
| 120 | 20 | AuditEvent |

同一层存在多个实体类型时，先按 entity_type_rank，再按该类型 stable_id 排序。任何实现不得只按裸 ID 排序不同实体类型。多条记录必须先完成集合发现，再按完整复合键一次性排序取得锁。不得持有后序锁后补取前序锁。

## 3. P2-16｜SourceMappingManifest 变更与版本递增闭环

### 3.1 强制不变量

对每个 LogicalDocument：
1. source_mapping_version 是单调递增的权威版本。
2. source_mapping_hash 必须等于该版本对应完整 SourceMappingManifest 的规范化 SHA-256。
3. 任何会改变 SourceMappingManifest 规范化字节或数组成员集合的权威变更，必须在同一权威事务递增 source_mapping_version 并重算 source_mapping_hash。
4. 一个事务对同一 LogicalDocument 的多个 manifest 变更只递增一次；不得按行数重复递增。
5. 不改变 manifest 投影的幂等 no-op 不递增版本。
6. 同一 source_mapping_version 不允许对应不同 source_mapping_hash；版本、hash、关系写入和受影响主题失效必须原子提交。
7. hash 计算、关系枚举或完整性校验失败时，整个权威事务回滚并 fail closed。

### 3.2 Manifest 字段变更映射表

| SourceMappingManifest 数组 | 会改变投影的权威变更 | source_mapping_version | Guard 要求 |
|---|---|---|---|
| document_versions | 版本生命周期、发布时间、生效/失效时间、撤回时间、raw/canonical hash、normalization_version 或成员变化 | 同事务递增 | 对应 Policy/Principal 共享保护（如读取其范围）+ LogicalDocument |
| relations | 关系新增/删除、source/target、relation_type、effective_at、validation_status、scope_manifest_hash 变化 | 同事务递增 | 相关 LogicalDocument 及映射域 Guard |
| access_scope_bindings | 绑定新增/删除、access_scope_id、policy_domain_key、binding_version、status 变化 | 同事务递增 | 对应 PolicyGuard 共享保护 + LogicalDocument |
| document_reviews | 审核事件新增、审核结论/内容 hash 等被纳入投影的字段变化 | 同事务递增 | 对应 LogicalDocument |
| claim_inventory_attestations | 纳入 manifest 的 attestation 创建、替换引用或状态投影变化 | 同事务递增 | 对应 Policy/Principal 共享保护（如参与授权）+ LogicalDocument |
| amendment_scope_refs | inventory hash/attestation ID、scope hash、ScopeReviewEvent ID、scope_validation_status 或成员变化 | 同事务递增 | source/target LogicalDocument + 对应映射域 Guard |
| wiki_contributions | contribution 新增/移除、topic、来源版本、relation_scope_refs、status 变化 | 同事务递增 | 对应 Policy/Principal 共享保护 + LogicalDocument |
| build_source_refs | source/build/topic 身份、dependency_status 或成员变化 | 同事务递增 | 所有涉及 LogicalDocument + 对应映射域 Guard |
| source_topic_mappings | mapping 新增/删除、topic、版本或 status 变化 | 同事务递增 | 对应 LogicalDocument |
| policy_bindings | policy/ACL 绑定、policy_version/hash、acl_hash、status 或成员变化 | 同事务递增 | 对应 PolicyGuard；策略定义变更使用排他保护 |
| principal_mapping_snapshots | 映射域依赖新增/删除/迁移、mapping_version/hash 或成员变化 | 同事务递增 | 对应 PrincipalMappingGuard；依赖关系写入共享，映射定义变更排他 |

特别规则：
- build_source_refs 中 building、validated、pending_review、ready、active 之间的任何状态转换都会改变 manifest 投影，必须更新每个受影响 LogicalDocument 的版本/hash。
- build_source_refs 从可纳入状态转为 failed、rejected、stale 等排除状态，或反向重新纳入，均属于成员集合变化，必须更新版本/hash。
- ClaimInventory 本体创建但尚未被 manifest 引用时，不单独改变 source_mapping_hash；API-19 创建并纳入 claim_inventory_attestations 的 Attestation、API-20 创建 amendment_scope_refs、API-21 绑定 ScopeReviewEvent/validation status 时，必须按本表更新。
- BuildSourceSnapshot 的快照内容不可变；其纳入/移除或 dependency_status 变化通过 build_source_refs 投影反映。不得把 snapshot_entry_hash 或 build_source_snapshot_hash 反向塞入 source_mapping_hash。
- 涉及多个 LogicalDocument 时，所有版本/hash 更新和 affected topic set 失效必须同一权威事务全成全败。

### 3.3 统一写事务流程

1. 从权威关系读取变更前后可能涉及的 PolicyGuard / PrincipalMappingGuard 集合。
2. 先取得完整 guard 集合并按全序加锁；映射定义变更取得排他保护，依赖关系新增/删除/迁移取得共享保护。
3. 再锁定全部 LogicalDocument 根记录及后续业务实体。
4. 锁后 current-read 重新计算完整 manifest 依赖和 affected topic set；与已锁集合不一致时整体回滚并从第一层重试。
5. 应用权威关系变更，生成规范化 manifest；对每个发生投影变化的 LogicalDocument 恰好递增一次版本并重算 hash。
6. 同一事务完成相关 TopicGeneration 失效；全部成功后提交。
7. 任一校验、hash、锁或失效步骤失败，所有权威变更回滚；失败 attempt 的最终审计按 §2.2～2.4 的独立 Attempt 规则处理。

## 4. P2-17｜ClaimInventory 审核与 AmendmentScope API 生命周期

V0.2.4 已定义的数据模型继续有效。本补丁新增最小 API 生命周期，具体请求/响应见 V0.2.5 最小 API 契约：

1. API-18 提交不可变 ClaimInventory；服务端绑定 DocumentVersion、canonical hash、normalization_version 和 inventory creator 身份，计算 inventory_manifest_hash。
2. API-19 对特定不可变 inventory 版本创建独立 ClaimInventoryAttestation；服务端绑定 reviewer 身份、时间、inventory hash 和结果。attestor 必须不同于 DocumentVersion creator 及 inventory creator；允许与 publisher 相同，保持 L-008 的 reviewer/publisher 关系规则。
3. API-20 提交完整 AmendmentScope；服务端校验 source/target inventory、attestation、所有 claim 的唯一处置和 hash，生成 scope_manifest_hash；scope_complete 初始为 false，validation_status 初始为 unresolved。
4. API-21 创建独立 ScopeReviewEvent；服务端绑定 reviewer、时间、两侧 inventory hash、attestation ID 和 scope hash。reviewer 与目标 DocumentVersion creator 不同；reviewer 可等于 publisher，遵守 L-008。
5. 客户端不得写入 scope_complete、scope_validation_status、reviewer、attestor、creator 或服务端时间。
6. 只有 API-21 的 approved 决定且服务端完整性条件全部通过时，scope_validation_status 才可成为 validated、scope_complete 才可派生为 true；rejected 或任何未满足条件均保持 false 并 fail closed。
7. API-19/20/21 导致 SourceMappingManifest 投影变化时，必须按 §3 同事务更新全部相关 LogicalDocument 的 source_mapping_version/hash。

## 5. 测试补充与不变约束

- W05 增加 API-18～API-21 的生命周期、身份分离、不可变性、scope_complete 服务端派生和失败路径断言。
- W08 增加每类 Manifest 投影变更的版本/hash 对照测试，覆盖 build_source_refs 状态转换。
- W09 增加 RACE-10C（依赖注册）和 RACE-10D（依赖删除/迁移）以及 RACE-11（失败审计与租约接管竞争）。
- 所有 W/RACE 项仍是未来验收标准；本补丁没有执行程序、API、数据库或并发测试。

## 6. 决策保护与授权边界

- L-007 D-01～D-18、L-008 原义不变；不修改 docs/DECISIONS.md 或负责人审批记录。
- L-008 仍为 reviewer != creator、publisher != creator，reviewer 可以等于 publisher；本补丁对 ClaimInventoryAttestation 增加 inventory creator 独立性，不改变 Raw Document Version 工作流的已批准规则。
- 正式 OA D-009 五态及 3 天阈值、D-016 V2.0、D-017、D-018、九张核心表、正式任务书均不变。
- P1-01 DEV-Q05/Gold 冲突仍留 P01-03；本轮不读取或修改 Gold、Manifest、数据集。
- 不定义物理表、DDL、SQL、隔离级别、具体租约时长或最大重试次数。
- 不代表测试已执行、契约已冻结或 P01-03/P01-04/P02 获得授权。


## 4.1 ClaimInventory 规范化根对象身份字段补充（P2-17）

本节明确覆盖并替代 V0.2.4 主契约 §6.1 中 ClaimInventory 的旧根对象字段清单，避免逻辑模型、API 与哈希输入不一致。

- schema_version 升级为固定值 claim-inventory-jcs-v2。
- 根对象必须且仅包含：schema_version、inventory_id、inventory_version、document_version_id、inventory_creator_principal_id、canonical_text_sha256、normalization_version、section_inventory、claims、section_count、claim_count。
- inventory_creator_principal_id 是创建 API-18 时由服务端从已认证 principal 绑定的非空身份标识，必须纳入 inventory_manifest_hash 的 JCS 输入；客户端不得提供或覆盖。
- created_at 是服务端审计元数据，保存在 ClaimInventory 记录中，但不进入规范化内容 hash；避免同一内容因传输/提交时间差异改变内容身份。
- inventory_version 为大于等于 1 的安全整数；inventory_creator_principal_id 为非空 JSON string；其余字段类型、数组排序、offset、计数和 SHA-256 规则继承 V0.2.4 §6.1。
- 相同 canonical 内容由不同编制者创建时，因为 inventory_creator_principal_id 不同而具有不同 inventory_manifest_hash；这使编制责任被不可变清单身份覆盖。
- API-19 的 attestor 必须同时不同于 DocumentVersion.creator_principal_id 与 inventory_creator_principal_id；attestor 可等于 publisher。该约束仅用于 ClaimInventory 完整性 attestation，不改变 L-008 对 Raw Document Version reviewer/publisher 的规则。
