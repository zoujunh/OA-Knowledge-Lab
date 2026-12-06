# P01-02｜W01–W12 验收矩阵 V0.2.6 修订补丁

- 修订基线：P01-02 V0.2.5 Candidate，固定 HEAD：3dc4037cf495dbc4b2158f8dcfeb621d0a8b8e40。
- 状态：测试设计，**Not Run**；不得表述为测试通过。
- 本补丁扩展 W05、W08、W09；不替代其他既有测试。

## W05｜API-18～API-21 生命周期、权限与 CAS（R07-P2-03/04/05/06）

### W05-API18｜ClaimInventory 创建
- 具备 lab:document:read-content + lab:claim-inventory:create 的身份可以创建；缺任一 capability 时拒绝。
- 普通 admin 管理角色但无正文读取 capability 时不得读取正文或创建 Inventory。
- 客户端伪造 inventory_creator_principal_id、canonical hash、normalization_version 或服务端时间不得生效。
- 同一请求幂等重放返回原 Inventory，不生成第二份清单。

### W05-API19｜Attestation 当前指针与 CAS
- 初始 attestation_version=0、current_attestation_id=null。
- expected_attestation_version 匹配时创建不可变 Attestation、版本恰加一、当前指针同步更新。
- 两个并发请求使用相同 expected_attestation_version：仅一个成功，另一个返回 ATTESTATION_VERSION_CONFLICT。
- reviewer 等于 DocumentVersion creator 或 inventory creator：403 REVIEWER_NOT_INDEPENDENT。
- incomplete/rejected 当前 Attestation 不得用于 API-20；未被 Scope 引用时可经下一次 CAS 替代。
- Attestation 被 Scope 引用后，API-19 替换返回 INVENTORY_ATTESTATION_PINNED。
- 不同 Attestation 历史事件不可被覆盖或删除。

### W05-API20｜AmendmentScope 版本 CAS
- source/target Attestation ID 必须显式提交，并分别匹配两侧 Inventory 当前指针且 result=complete。
- 不匹配、过期或非 complete 的 Attestation 均拒绝；不得按时间戳选择“最新 complete”。
- expected_scope_version=0 时仅允许首次创建；后续必须匹配当前版本。
- 两个并发 API-20 请求使用相同 expected_scope_version：仅一个推进 current_scope_version/current_scope_version_id，另一个返回 SCOPE_VERSION_CONFLICT。
- 新版本不可变；旧版本和旧 ReviewEvent 保留；新版本当前指针推进后，旧版本不可再审核。
- 新版本未审核前相关 scope 处于 unresolved，相关主题不可服务。
- 两侧 LogicalDocument 相同只递增一次；不同则各自恰递增一次，所有更新和失效全成全败。

### W05-API21｜Scope 审核 CAS 与终态
- 只能审核 current_scope_version_id 对应版本。
- 两个不同幂等键并发提交 approved/rejected：仅一个成功创建 ReviewEvent；另一个返回 SCOPE_ALREADY_REVIEWED。
- 已被替代的旧版本返回 SCOPE_VERSION_STALE。
- approved 只有在所有完整性条件通过时派生 validated/true；rejected 派生 rejected/false。
- 客户端伪造 reviewer、reviewed_at、scope_complete、validation status 均不得生效。
- reviewer 与目标 DocumentVersion creator 相同必须拒绝；reviewer 可等于 publisher，遵守 L-008。
- 每个 scope_version_id 最多一条终态 ScopeReviewEvent。

### W05-AUTH｜权限矩阵
对 API-18～API-21 分别覆盖：
- 具备全部 capability 的合法主体成功；
- 缺少 document:read-content；
- 仅具备 admin 管理权限但无正文读取权；
- 具有正文读取权但缺少对应 create/attest/submit/review capability；
- 资源不存在或无可见权限时统一 NOT_FOUND_OR_NOT_VISIBLE；
- 客户端伪造 principal、role、department、tenant 或 access_scope。
所有拒绝均不得产生业务副作用、Scope/Attestation 指针变更或成功审计事件；按幂等规则记录可审计结果。

## W08｜SourceMappingManifest v3 与 Build 快照生命周期（R07-P1-01）

### W08-A｜八个来源输入数组
SourceMappingManifest v3 仅覆盖：
1. document_versions；
2. relations；
3. access_scope_bindings；
4. document_reviews；
5. claim_inventory_attestations；
6. amendment_scope_refs；
7. policy_bindings；
8. principal_mapping_snapshots。

每个数组独立 fixture 验证实际投影字段/成员变化：
- source_mapping_version 恰递增一次；
- source_mapping_hash 等于新 manifest 的 JCS SHA-256；
- 同一事务多个字段变化只递增一次；
- 幂等 no-op 不递增；
- hash/反向关系/锁后集合/主题失效任一步失败，全事务回滚；
- 同一版本不允许出现两个 hash。

### W08-B｜输出与 Build 生命周期不得自失效
验证以下操作均不改变 source_mapping_version/hash：
- API-04 创建 Build；
- 创建不可变 BuildSourceSnapshot 和 BuildSourceRef 派生索引；
- building→validated；
- validated→pending_review；
- pending_review→ready；
- ready→active（必须经 API-07 原子发布）；
- Build failed/rejected/stale；
- API-07 创建/替换 WikiContribution 并更新 active_build_id；SourceTopicMapping 属于 TopicMappingManifest v1，按 W08-C 单独验证；
- BuildSourceRef 索引退休。

同时断言：
- BuildSourceSnapshot 的来源版本/hash 与八数组 manifest 一致；
- BuildSourceRef 与 snapshot.sources 一一对应；
- BuildSourceRef 不一致时 fail closed；
- API-07 发布前重新验证所有来源 hash 与 TopicGeneration CAS；
- 来源 hash 不匹配返回 SOURCE_SNAPSHOT_STALE，不产生 PublicationEvent，不更新 active_build_id；
- API-07 发布输出仅更新 TopicGeneration/active_build_id/PublicationEvent，不回写来源 hash；
- 来源更新必须通过完整 BuildSourceRef 反向集合找到所有受影响 Build/topic 并失效；反向集合不完整时 fail closed。

## W09｜并发交错与全局锁序（R07-P2-01/02/07）

### W09-LOCK-ORDER｜实体类型严格全序
- 读取 V0.2.6 主契约锁序表，断言每个 lock_layer_rank 内 entity_type_rank 唯一。
- 对所有实体类型构造相同 stable_id 的测试键，验证不同类型仍可排序且排序结果稳定。
- 复合 ID 使用长度前缀编码；包含分隔符、Unicode 和前缀重叠的 ID 不得产生相同编码。
- 两个事务按完整排序键取得多实体锁，不产生反向锁序；禁止持锁后补取低序锁。

### RACE-10D-B｜双向跨域迁移
初始：P1 将 PMD-A→PMD-B；P2 将 PMD-B→PMD-A。
- 两事务都先发现完整 old/new guard 集合。
- 两者必须按相同 Guard key 全序申请共享 Guard。
- 使用真实数据库/Guard observer 记录等待关系。
- 验证不存在循环等待/死锁；任一事务失败必须全回滚。
- 最终每个 LogicalDocument 仅存在正确的新域反向关系与快照，无孤儿、重复或旧域残留。

### RACE-11-D｜terminal_failure 不得重试
- 失败控制事务先取得 Record→Attempt 锁，将 Attempt-A 和 Record 持久化为 terminal_failure 并写唯一 outcome AuditEvent。
- 租约恢复事务随后取得锁，必须返回原终态，不得创建 Attempt-B。
- 同幂等键重放不得创建新 Attempt 或重复事件。
- 使用 retryable_failure 对照组：仅当操作策略允许且预算未耗尽时可创建 Attempt-B。
- 使用 abandoned 对照组：必须先证明旧业务事务已结束、Record 仍 processing、操作 replay_safe、request_hash 相同且预算允许；否则不得创建新 Attempt。
- abandoned 与新 Attempt 的状态、current_attempt_id、attempt_count 和唯一审计事件必须原子提交。
- 外部副作用只允许经事务 outbox 在提交后执行。

### RACE-12｜Build 快照与来源变更/发布竞态（R07-P1-01）
初始：LogicalDocument L1 source_mapping_version/hash=V10/H10；TopicGeneration=G10；Build B 的不可变 BuildSourceSnapshot 捕获 V10/H10。

**交错 A：发布先于来源变更**
1. API-07 锁定完整来源 Guard、L1 和 TopicGeneration。
2. 验证 snapshot=V10/H10 与当前输入一致，CAS 发布 G10→G11，写 active_build_id 与唯一 PublicationEvent。
3. 来源更新事务随后取得相同 Guard，改变来源输入并递增至 V11/H11。
4. 来源更新必须通过完整 BuildSourceRef 反向集合发现 L1 对应 topic，清空 active_build_id 并使 G11 不可服务。
5. 最终不得继续提供基于 H10 的旧 generation。

**交错 B：来源变更先于发布**
1. 来源更新先提交 V11/H11，并失效受影响 TopicGeneration。
2. API-07 随后读取当前 V11/H11，发现 B 快照仍为 V10/H10。
3. API-07 返回 409 SOURCE_SNAPSHOT_STALE；不得创建 PublicationEvent，不得更新 active_build_id。
4. 必须重新构建新快照后才可发布。

**状态转换负向断言**
- B 的 building/validated/pending_review/ready 状态变化不改变 V10/H10。
- API-07 成功发布后也不改变 V10/H10。
- Build failed/rejected/stale 不改变来源 hash。
- 任何实现若因 Build 自身状态或发布输出改变其输入 hash，测试必须失败。

## 执行状态

本补丁只增加验收设计。W01–W12、RACE-01～12 仍为 Not Run；没有实际程序、API、数据库锁等待、事务回滚、权限执行或性能测试证据。


### W05-API-PATH｜API 根路径一致性
- 静态检查 API-01～API-21 的所有最终路径均以 /api/lab/v1 开头。
- 对应接口不存在 /api/v1 的并行 alias、redirect 或兼容路由。
- 使用 /api/v1 调用任一 API-18～API-21 路径均返回 404，且不得触发业务副作用或创建成功审计事件。
- 正式 OA 的 API 路径与 Lab 路径保持隔离。


### W05-API19/20/21-COMPETITION｜跨接口指针竞争
- API-19 替换 Attestation 与 API-20 pin 同一 Attestation 并发：Inventory 锁保证串行；若 API-19 先成功，API-20 使用旧 ID 必须失败；若 API-20 先成功 pin，API-19 必须返回 INVENTORY_ATTESTATION_PINNED。
- API-20 推进 Scope 版本与 API-21 审核旧当前版本并发：API-20 先提交则 API-21 返回 SCOPE_VERSION_STALE；API-21 先提交则 API-20 只有在 expected_scope_version 仍匹配时才可创建新版本，并使旧批准版本历史化、当前新版本 unresolved。
- 两类竞争均验证不存在死锁、last-write-wins、双 current pointer 或双终态事件；失败方不得产生部分 manifest/hash/TopicGeneration 更新。


### W08-C｜TopicMappingManifest v1 与 Build 第二输入快照

本节进一步明确：source_topic_mappings 不被丢弃，也不属于 Wiki 发布输出；它是独立 TopicMappingManifest v1 的权威输入成员。

- 对同一 topic_key 的 source_topic_mappings 成员新增、删除、logical_document_id/document_version_id/topic_key/mapping_version 变化，topic_mapping_version 恰递增一次，topic_mapping_hash 重算。
- 无投影变化的 no-op 不递增；同一 topic_mapping_version 不得对应两个 hash。
- BuildSourceSnapshot v3 必须捕获 topic_mapping_version/hash；sources 与当前 TopicMappingManifest 成员完全对应。
- API-04 创建 Build/Snapshot/BuildSourceRef 不改变 source_mapping_version/hash 或 topic_mapping_version/hash。
- Build 的 building/validated/pending_review/ready/active/failed/rejected/stale 状态变化不改变两类输入 manifest。
- API-07 发布前必须同时验证来源 SourceMappingManifest 与 TopicMappingManifest；任一过期均拒绝且不产生 PublicationEvent。
- API-07 成功只创建/替换 WikiContribution、TopicGeneration、active_build_id 和 PublicationEvent；不改变两类输入 manifest。
- TopicMappingManifest 成员变化必须通过 BuildSourceRef.topic_key 反向枚举该 topic 全部候选/已发布 Build，标记候选 stale、清空 active pointer 并使 generation unavailable；反向集合不完整时 fail closed。

**W08-B 术语修正：** API-07 发布输出仅包括 WikiContribution、TopicGeneration、active_build_id 与 PublicationEvent。SourceTopicMapping 是 TopicMappingManifest v1 的权威输入成员，不是发布输出；其变化按 W08-C 验证。

### RACE-12B｜TopicMapping 更新与 Build 发布竞争

初始：topic T 的 TopicMappingManifest version/hash=V20/H20；Build B 的 BuildSourceSnapshot v3 捕获 V20/H20。

**交错 A：映射更新先提交**
1. TopicMapping 更新取得完整相关 Guard、LogicalDocument、WikiBuild/BuildSourceRef 与 TopicGeneration 锁。
2. 更新 source_topic_mappings 成员，topic_mapping_version/hash 变为 V21/H21；标记旧候选 Build stale、清空 active_build_id、使 generation unavailable 后提交。
3. API-07 随后发现 B 快照仍为 V20/H20，返回 TOPIC_MAPPING_SNAPSHOT_STALE；不得发布。

**交错 B：发布先提交**
1. API-07 验证 V20/H20 与当前一致并成功 CAS 发布。
2. TopicMapping 更新随后取得同一 topic 的保护，推进到 V21/H21，标记相关 Build stale、清空 active_build_id 并使新 generation unavailable。
3. 最终不得继续服务基于旧 TopicMappingManifest 的 generation。

**通用断言**
- Build lifecycle 状态和 API-07 发布输出不改变 topic_mapping_version/hash。
- 映射成员变化必须改变 topic_mapping_version/hash。
- 真实 observer/barrier 验证锁等待与串行结果，不使用 sleep 推断。
