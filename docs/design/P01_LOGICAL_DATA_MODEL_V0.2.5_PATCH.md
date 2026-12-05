# P01-02｜逻辑数据模型 V0.2.5 修订补丁

- 修订基线：V0.2.4 Candidate，固定父提交 84adc7f313de3799844decdc5ed060df309b0a8b。
- 状态：候选逻辑模型；与 V0.2～V0.2.4 累积阅读；非 DDL、未实施。
- 适用范围：独立 OA Knowledge Lab；不映射正式 OA 九张核心表。

## 1. PrincipalMappingDependency 权威关系（P1-09）

新增逻辑实体 PrincipalMappingDependency：

| 属性 | 语义 |
|---|---|
| principal_mapping_domain_key | PrincipalMappingDomain 稳定身份 |
| logical_document_id | 依赖该映射域的 LogicalDocument |
| mapping_version | 该 LogicalDocument 快照所采用的映射版本 |
| mapping_hash | 对应映射快照 hash |
| created_at / changed_at | 服务端时间 |

约束：
- 唯一键为 (principal_mapping_domain_key, logical_document_id)。
- 该关系是 PrincipalMappingDomain 反向枚举 LogicalDocument 的权威关系。
- LogicalDocument.principal_mapping_snapshots 与该关系必须一一对应，domain key、mapping_version、mapping_hash 必须相等。
- 新增、删除、变更或迁移依赖关系时，必须在同一权威事务维护正向快照、反向关系和 source_mapping_version/hash。
- 依赖关系写入取得相关 PrincipalMappingGuard 共享保护；映射定义变更取得排他保护。
- 迁移依赖时同时取得旧、新 domain 的共享 Guard，按 guard_type_rank 与 UTF-8 guard_key 全序排序。
- 发现缺失、重复或不一致关系时 fail closed，不得使用不完整反向集合。

## 2. IdempotencyAttempt（P2-10）

新增逻辑实体：

| 属性 | 语义 |
|---|---|
| idempotency_record_id | 所属 IdempotencyRecord |
| attempt_id | 不可变、不可猜测的 attempt 身份 |
| attempt_status | processing / succeeded / retryable_failure / terminal_failure / abandoned |
| started_at | 服务端领取时间 |
| finished_at | 终态时间；processing 时为空 |
| outcome_code | 结果/失败原因码 |
| outcome_audit_event_id | 唯一 outcome AuditEvent 引用 |

唯一约束：(idempotency_record_id, attempt_id)。

IdempotencyRecord 增加或明确 current_attempt_id。历史 Attempt 不因新 Attempt 领取而覆盖。每个完成的 Attempt 恰有一个 outcome AuditEvent，逻辑唯一键为 (idempotency_record_id, attempt_id)。

锁序新增：
- lock_layer_rank=0：IdempotencyRecord；
- lock_layer_rank=5：IdempotencyAttempt；
- 其后才允许 PolicyGuard、PrincipalMappingGuard 和业务实体锁。

业务事务第一项锁仍必须是 IdempotencyRecord；随后锁对应 Attempt。失败控制事务与租约恢复事务均按相同顺序锁 Record → Attempt，保证两者串行化。租约恢复只有成功取得 Record 行锁并确认旧业务事务已释放后，才可将旧 Attempt 标记 abandoned 并创建新 Attempt。

## 3. source_mapping_version/hash 变更覆盖（P2-16）

source_mapping_version/hash 由 SourceMappingManifest 的实际规范化投影决定，不再使用不完整的手工实体清单。

以下投影变化均须在同一权威事务更新：
- document_versions：生命周期、时间、原始/规范化 hash、normalization_version；
- relations：关系字段、scope hash、validation status；
- access_scope_bindings：绑定身份、域、版本、状态；
- document_reviews：纳入投影的审核事件；
- claim_inventory_attestations：纳入投影的 Attestation；
- amendment_scope_refs：inventory/attestation/scope/review event 引用及状态；
- wiki_contributions：贡献身份、主题、来源引用、关系 scope 引用、状态；
- build_source_refs：build/source/topic 身份、dependency_status 及成员集合；
- source_topic_mappings：映射身份、主题、版本、状态；
- policy_bindings：策略/ACL 版本、hash、状态；
- principal_mapping_snapshots：依赖域成员及 mapping_version/hash。

对同一 LogicalDocument 的一次权威事务中，若规范化投影发生变化，source_mapping_version 恰好递增一次，并在同一事务重算 source_mapping_hash。无投影变化的 no-op 不递增；同一版本不得对应不同 hash。涉及多个 LogicalDocument 时全部原子更新。

build_source_refs 的 building、validated、pending_review、ready、active 状态互转，以及进入/退出可纳入集合的状态变化，均视为投影变化。ClaimInventory 本体在未被 manifest 引用时不单独改变 hash；其 Attestation 被纳入 manifest 时、AmendmentScope 引用创建时、ScopeReviewEvent 引用/状态创建或变化时按上述规则递增。

Guard 顺序：相关 PolicyGuard / PrincipalMappingGuard 在 LogicalDocument 之前；依赖关系新增/删除/迁移使用共享保护，映射定义修改使用排他保护；全部关系和快照在同一事务更新。

## 4. ClaimInventory 审计身份与生命周期（P2-17）

ClaimInventory 增加：
- inventory_creator_principal_id：由服务端从已认证 principal 写入；
- created_at：服务端时间；
- immutable_version：提交后不可变。

inventory_manifest_hash 必须覆盖 inventory_creator_principal_id，以绑定清单编制责任。修订必须创建新的 inventory 版本，不得原地修改已提交清单。

ClaimInventoryAttestation：
- reviewer_principal_id、attested_at、result、review_note_hash 由服务端/受控流程绑定；
- reviewer 必须不同于 DocumentVersion.creator_principal_id 和 inventory_creator_principal_id；
- reviewer 可以等于 publisher，遵守 L-008 的 reviewer/publisher 关系；
- attestation 一经创建不可变。

AmendmentScope：
- 由 API-20 创建不可变版本；
- scope_complete 只能由服务端派生，客户端不得写入；
- ScopeReviewEvent 独立不可变，绑定两侧 inventory hash、两侧 attestation ID、scope_manifest_hash；
- reviewer 与目标 DocumentVersion creator 不同；reviewer 可以等于 publisher，遵守 L-008。

## 5. 不变约束

- 本补丁不定义物理表数量、SQL 类型、索引实现、DDL 或迁移脚本。
- 不修改 L-007、L-008、正式 OA D-009、V2.0 基线、任务书或九张核心表。
- 本补丁不代表 API 已实现、W/RACE 已执行或技术契约冻结。
