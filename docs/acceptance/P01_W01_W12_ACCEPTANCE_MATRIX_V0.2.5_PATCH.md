# P01-02｜W01–W12 验收矩阵 V0.2.5 修订补丁

- 修订基线：V0.2.4 Candidate，固定父提交 84adc7f313de3799844decdc5ed060df309b0a8b。
- 状态：测试设计，**Not Run；不得表述为已测试通过**。
- 与 V0.2～V0.2.4 矩阵累积阅读；本补丁只扩展 W05、W08、W09。

## W05｜ClaimInventory / Attestation / AmendmentScope API 生命周期（P2-17）

### W05-API18｜提交不可变 ClaimInventory
- 使用有权身份提交完整 section_inventory 与 claims。
- 服务端从 DocumentVersion 读取 canonical_text_sha256、normalization_version、全部 SectionVersion。
- 服务端绑定 inventory_creator_principal_id，计算 inventory_manifest_hash。
- 缺 section、重复 section/claim、offset 越界、逐 section claim_count 不一致、EvidenceAnchor hash/version 不一致均拒绝。
- 成功后 inventory 不可原地修改；重复相同请求幂等返回原 inventory，不生成第二份逻辑清单。

### W05-API19｜ClaimInventoryAttestation
- 对指定不可变 inventory 版本创建 complete/incomplete/rejected Attestation。
- reviewer 必须同时不同于 DocumentVersion creator 与 inventory creator；与 publisher 相同允许。
- reviewer、时间、inventory hash 由服务端绑定；客户端伪造字段必须拒绝或忽略并记录安全审计。
- complete 必须表示审核人已对照完整原文核验语义穷尽性；仅 hash 正确不得自动判定 complete。
- Attestation 纳入 SourceMappingManifest 后，所属 LogicalDocument 的 source_mapping_version 恰递增一次、hash 重算；失败回滚时两者均不改变。

### W05-API20｜提交 AmendmentScope
- 仅允许引用 DocumentRelation 对应的 source/target inventory。
- 两侧 inventory 均需不可变且各有 result=complete 的 Attestation。
- source/target claim 必须分别唯一、完整覆盖；mapped/carried_forward 一对一；split/merge、重复、遗漏、跨版本引用 fail closed。
- 服务端计算 scope_manifest_hash；scope_complete 客户端字段不得被接受；初始值必须为 false/unresolved。
- 成功时所有受影响 LogicalDocument 的 source_mapping_version/hash 同事务更新；同一 LogicalDocument 只递增一次。

### W05-API21｜ScopeReviewEvent
- reviewer 身份由服务端绑定，必须不同于目标 DocumentVersion creator；reviewer 可等于 publisher。
- approved 只有在服务端重新验证全部 scope_complete 条件后才可创建 ScopeReviewEvent，并派生 validated/true。
- approved 但缺少任何 inventory/attestation/claim/evidence/lineage 条件：409 SCOPE_NOT_COMPLETE，不得创建 approved event，不得变为 true。
- rejected 创建不可变 rejected event，scope_validation_status=rejected、scope_complete=false。
- ScopeReviewEvent 与关系状态引用变化必须同步更新所有相关 LogicalDocument 的 source_mapping_version/hash。

## W08｜Manifest 投影变化与版本/hash 一致性（P2-16）

对每一类 SourceMappingManifest 数组建立独立 fixture，逐一变更其权威投影字段或成员集合：
1. document_versions；
2. relations；
3. access_scope_bindings；
4. document_reviews；
5. claim_inventory_attestations；
6. amendment_scope_refs；
7. wiki_contributions；
8. build_source_refs；
9. source_topic_mappings；
10. policy_bindings；
11. principal_mapping_snapshots。

断言：
- 每次实际改变规范化 manifest 字节或成员集合，所属 LogicalDocument 的 source_mapping_version 恰递增一次，source_mapping_hash 与新 manifest 一致。
- 同一事务内改变同一 LogicalDocument 的多个投影字段，只递增一次。
- 多个 LogicalDocument 受影响时，全部版本/hash 和相关 TopicGeneration 失效全成全败。
- 无投影变化的幂等 no-op 不递增版本。
- 同一 source_mapping_version 不得对应两个不同 source_mapping_hash。
- hash 计算失败、反向依赖不完整、锁后集合扩展或失效失败时，权威事务全部回滚。
- build_source_refs 的 building→validated→pending_review→ready→active 每次转换均更新所有受影响 LogicalDocument；转为 failed/rejected/stale 等排除状态以及重新纳入也必须更新。
- API-19 Attestation、API-20 AmendmentScope、API-21 ScopeReviewEvent 被纳入 manifest 时，分别验证版本/hash 递增。
- API-18 创建尚未被 manifest 引用的 ClaimInventory 时，不应仅因清单创建而递增 source_mapping_version。

## W09｜新增并发交错（P1-09/P2-10/P2-13）

### RACE-10C｜PrincipalMappingDependency 注册与映射更新竞态

初始：PMD-1 mapping_version=4，L1 已依赖 PMD-1，L2 尚未登记。U=映射定义更新（排他保护）；P=新增 L2→PMD-1 依赖（共享保护）。

**交错 A：U 先取得排他保护**
1. U 取得 PMD-1 排他 Guard，反向枚举得到 L1。
2. P 尝试新增 L2 依赖；observer 确认 P 在 PMD-1 共享 Guard 上真实等待。
3. U 将 mapping_version 4→5，在同一事务更新 L1 的 PrincipalMappingDependency、principal_mapping_snapshots、source_mapping_version/hash 并失效 L1 相关主题后提交。
4. P 恢复后必须读取 mapping_version/hash=5；若权限允许，原子新增 L2 反向关系和快照，递增 L2 source_mapping_version/hash 并使相关主题按规则失效；若权限不允许则拒绝且不写关系。
5. 最终反向集合与 L1/L2 快照完全一致；不得出现 L2 仍使用 version=4 的新依赖。

**交错 B：P 先取得共享保护**
1. P 取得共享 Guard，新增 L2 依赖、反向关系和 version=4 快照，并递增 L2 source_mapping_version/hash 后提交。
2. U 尝试排他 Guard，observer 确认真实等待。
3. P 提交后 U 恢复，必须枚举 L1+L2，将二者映射快照更新为 version=5、重算版本/hash 并失效完整主题集合。
4. 最终不得遗漏 L2；所有变更同事务全成全败。

### RACE-10D｜PrincipalMappingDependency 删除与迁移竞态

使用独立 fixture 验证删除和迁移两种路径。删除需取得旧域共享 Guard；迁移需同时取得旧、新域共享 Guard，并按固定全序排序。

**交错 A：依赖删除/迁移先取得共享保护**
1. P 取得旧域共享 Guard（迁移时同时取得新域共享 Guard）及 LogicalDocument guard。
2. P 删除旧域依赖，或原子地从 PMD-1 迁移到 PMD-2；同步更新反向关系、principal_mapping_snapshots、source_mapping_version/hash。
3. U 尝试 PMD-1 排他 Guard 并真实等待。
4. P 提交后 U 恢复，必须从权威反向关系枚举；被删除/迁移的 LogicalDocument 不得仍出现在 PMD-1 依赖集合中。
5. 迁移后的 PMD-2 快照必须使用锁后 current-read 的最新 mapping_version/hash。

**交错 B：U 先取得旧域排他保护**
1. U 锁定 PMD-1 并完成映射版本更新。
2. P 尝试删除/迁移并在旧域共享 Guard 上真实等待。
3. U 提交后 P 恢复，必须读取更新后的旧/新域映射版本，再原子删除或迁移关系与快照。
4. 最终两个域的反向集合、LogicalDocument 快照和 source_mapping_version/hash 完全一致；不得存在孤儿依赖或旧 hash。

### RACE-11｜旧 Attempt 失败审计与租约接管竞争（P2-10）

初始：IdempotencyRecord 指向 Attempt-A，status=processing；业务事务 A 已回滚并释放 Record 行锁；失败控制事务 F 尚未完成；租约已到期。恢复事务 R 尝试接管。

**交错 A：R 先取得 Record 锁**
1. R 按 Record→Attempt 锁序取得锁，确认 A 仍 processing 且租约到期。
2. R 将 A 标记 abandoned，写入 A 唯一 outcome AuditEvent；创建 Attempt-B(processing)，更新 current_attempt_id=B 并提交。
3. F 随后取得锁，发现 A 已 abandoned，必须 no-op。
4. A 恰有一条 outcome AuditEvent；不得重复写入；B 成为当前 attempt。

**交错 B：F 先取得 Record 锁**
1. F 按 Record→Attempt 锁序将 A 标记 retryable_failure/terminal_failure，并写唯一 outcome AuditEvent。
2. R 随后取得锁，只能基于已提交状态领取 B，不得再次写 A 的 AuditEvent。
3. A 恰有一条 outcome AuditEvent；B 拥有独立 attempt_id 和记录。

**交错 C：旧业务事务仍持有 Record 锁**
1. A 仍处于业务事务且持有 Record 行锁，R 尝试接管。
2. observer 必须确认 R 在 Record 行锁上真实等待；租约到期不得提前抢占。
3. A 提交成功时，R 恢复后观察 succeeded，不创建 B；A 回滚时，R 只能在锁释放后按 A/B 规则接管。
4. 不得出现同一 key 两个并发业务 attempt 同时执行。

通用断言：
- 每个已完成 Attempt 恰有一条 outcome AuditEvent，唯一键为 (idempotency_record_id, attempt_id)。
- Attempt 最终状态与事件 outcome 一致；旧控制事务晚到不覆盖新 attempt。
- 不重复产生业务副作用或 PublicationEvent。
- 所有锁等待由真实数据库/Guard observer 确认，不使用 sleep 推断。

## 执行状态

本补丁只新增验收设计。W01–W12、RACE-01～11 均 Not Run；没有执行程序、API、数据库、并发、权限、索引或性能测试。


### W05-API18 补充｜编制者身份与 Inventory Hash 绑定

- API-18 的 inventory_creator_principal_id 必须由服务端从认证身份写入，客户端提交同名字段必须拒绝或忽略并记录安全审计。
- ClaimInventory 的 claim-inventory-jcs-v2 根对象必须包含 inventory_creator_principal_id；对该字段做任何变化都必须改变 inventory_manifest_hash。
- created_at 仅为服务端审计元数据，不进入 inventory_manifest_hash。
- 使用相同 inventory 内容、不同认证编制者建立两个独立 fixture，断言两份 inventory hash 不同。
- API-19 attestor 与 DocumentVersion creator 或 inventory creator 任一相同均返回 403 REVIEWER_NOT_INDEPENDENT；两者均不同时允许继续按完整性审核流程。
