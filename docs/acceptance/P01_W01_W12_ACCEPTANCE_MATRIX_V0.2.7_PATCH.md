# P01-02｜W01–W12 验收矩阵 V0.2.7 修订补丁

- 修订基线：P01-02 V0.2.6 Candidate，固定 HEAD：f4dac0fcc468bba421950aad1dec035dadaf7af0。
- 分支：docs/p01-02-contract-v09。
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
- API-07 发布输出仅更新 WikiContribution、TopicGeneration、active_build_id、PublicationEvent，不回写来源 hash；
- 来源更新必须以不可变 BuildSourceSnapshot 按 logical_document_id 完整枚举所有受影响 Build/topic，再与 BuildSourceRef 双向核对；BuildSourceRef 仅作派生加速索引，不能单独作为完整性权威；缺失、重复、额外或错绑时 fail closed。

## W09｜并发交错与全局锁序（R07-P2-01/02/07）

### W09-LOCK-ORDER｜实体类型严格全序
- 读取 V0.2.7 主契约 §3 锁序表，断言每个 lock_layer_rank 内 entity_type_rank 唯一。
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
4. 来源更新必须以不可变 BuildSourceSnapshot 按 logical_document_id 完整枚举 L1 对应 Build/topic，再与 BuildSourceRef 双向核对；BuildSourceRef 仅作派生加速索引。随后清空 active_build_id 并使 G11 不可服务；若 Snapshot/Ref 不一致必须 fail closed。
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

本补丁只增加验收设计。W01–W12、RACE-01～17 仍为 Not Run；没有实际程序、API、数据库锁等待、事务回滚、权限执行或性能测试证据。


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
- TopicMappingManifest 成员变化必须以不可变 BuildSourceSnapshot 按 topic_key 完整枚举该 topic 全部候选/已发布 Build，再与 BuildSourceRef.topic_key 集合双向核对；BuildSourceRef 仅作派生加速索引。全部相关 Build 锁定且集合完整后，才标记候选 stale、清空 active pointer 并使 generation unavailable；集合不一致或锁闭包变化时 fail closed 并整体重启。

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


---

# V0.2.7 新增验收设计（R08-P1-01 / R08-P2-01～07）

本节新增项均为测试设计，不代表程序、数据库、API 或并发测试已经执行。

## W05-CURRENT-INVENTORY｜DocumentVersion 当前 Inventory 选择（R08-P2-04）

- DocumentVersion.inventory_sequence 初始 0；API-18 使用 expected_inventory_sequence=0 创建 Inventory V1 后序号恰为 1。
- 两个 API-18 并发使用相同 expected_inventory_sequence，仅一个成功；另一个返回 INVENTORY_SEQUENCE_CONFLICT，不产生第二个同版本 Inventory。
- API-18 创建候选 Inventory 不推进 current_inventory_id/current_inventory_version，不改变 SourceMappingManifest。
- API-19 result=incomplete/rejected 只更新候选 Inventory 的 Attestation 历史，不改变 DocumentVersion 当前 Inventory 指针或当前来源 Manifest。
- API-19 result=complete 且 expected_current_inventory_version 匹配时才推进 current_inventory_id/current_inventory_version。
- 较旧候选 Inventory 在较新版本已经成为 current 后迟到完成，必须返回 INVENTORY_VERSION_STALE，不得回退指针。
- 两个 complete Inventory 并发提升使用相同 expected_current_inventory_version，仅一个成功；失败方不得写入部分 Manifest/Scope/TopicGeneration 变化。
- API-20 只接受 DocumentVersion.current_inventory_id 对应 Inventory 和其 current_attestation_id；不得引用候选、过期或非 current Inventory。

## W05-SCOPE-PROJECTION｜relations / amendment_scope_refs 双投影同步（R08-P2-05）

- 初始无 Scope：relations.validation_status=unresolved、scope_manifest_hash=null；amendment_scope_refs 不存在。
- API-20 创建 Scope 后，relations 与 amendment_scope_refs 的 relation_id、scope_manifest_hash、validation status 必须一致；review_event_id 显式 null。
- API-21 approved 后，两侧状态均为 validated、hash 相同，review_event_id 指向唯一 approved ReviewEvent。
- API-21 rejected 后，两侧状态均为 rejected、hash 相同，review_event_id 指向唯一 rejected ReviewEvent。
- API-20 新版本替代旧版本时，两侧原子替换为新 hash/unresolved/null review event；旧 Scope/ReviewEvent 保留历史。
- API-19 将新 Inventory 提升为 current 并使旧 Scope 失效时，DocumentRelation.current_scope_version_id 清空、计数保留；两侧投影均 unresolved 且 hash 相同。
- 对任意单侧更新故障注入，整个事务回滚；不得出现 relations 与 amendment_scope_refs 一侧成功、一侧失败。
- 同一 LogicalDocument 在同一事务中多条 relation 投影变化，source_mapping_version 恰递增一次。

## W05-AUTH-API01-21｜全 API capability 正负测试（R08-P2-06）

对 API-01～API-21 每个接口分别使用其 V0.2.7 §10.2 operation capability 执行：
- 具备 operation capability 且资源范围匹配的主体按接口契约成功；
- 缺少 operation capability 时 403 ACCESS_DENIED；
- 对需要正文读取的 API，缺少 lab:document:read-content 时拒绝；
- 仅具备 metadata read 时不得读取正文、claim、evidence 或 inventory；
- 仅具备 admin 管理角色但无正文读取权时不得读取正文；
- 不存在或不可见对象统一 404 NOT_FOUND_OR_NOT_VISIBLE；
- 客户端伪造 principal/role/department/tenant/access_scope/grant 均不得改变服务端授权结果；
- API-15/16 验证 reviewer != creator、publisher != creator，reviewer 可等于 publisher；
- API-17 仅 evaluator 且 approvedScenarioId 有效时允许历史专项；
- 所有拒绝不得产生部分业务副作用、Scope/Attestation/current pointer 或 TopicGeneration 变更。

权限撤销并发：
- 写请求持有共享 Guard 时，策略撤销必须等待或按数据库锁序串行；
- 撤销事务先提交时，后续请求不得使用旧 PolicyVersion/PrincipalMappingVersion；
- 策略版本、映射版本、SourceMappingManifest 和 TopicGeneration 变更须原子一致。

## W08-D｜TopicMappingManifest / Snapshot / Ref 映射身份完整性（R08-P2-02）

- mapping_id 全局唯一且不可变；mapping_version 从 1 起，成员绑定变化时递增。
- 同一 topic_key 内 document_version_id 重复必须拒绝。
- 每个 TopicMappingManifest 成员恰有一个 BuildSourceSnapshot.sources 项；每项 mapping_id/mapping_version/logical_document_id/document_version_id 完全一致。
- source_entry_key 必须等于 mapping_id。
- 每个 Snapshot.sources 项恰有一个 BuildSourceRef；Ref 字段与 Snapshot 项完全相等。
- 反向检查：不得有多余 Ref、重复 Ref、缺失 Ref、错 topic、错 DocumentVersion、错 mapping_version。
- 多个不同 mapping_id 不得合并成一个 source entry；一个 mapping_id 不得拆成多个 source entries。
- 任一差异 fail closed，禁止发布或提交映射更新。

## W09-LOCK-ORDER-V027｜TopicMappingManifest 锁层与闭包重启

- 锁表每个 lock_layer_rank 内 entity_type_rank 唯一；TopicMappingManifest 固定 layer=85/rank=0，stable ID=topic_key。
- TopicMappingManifest 必须在所有 Policy/Principal/LogicalDocument/DocumentVersion/DocumentRelation/权限/审核/Inventory/Scope/WikiBuild 前置锁之后取得。
- TopicMappingManifest 取得后不得申请任何更早层级锁；若锁后 current-read 发现集合扩张/收缩，必须整体回滚并从第一层重新获取。
- 多个 TopicMappingManifest 按 topic_key UTF-8 无符号字节序排序。
- 使用真实 DB lock observer/barrier 验证锁等待；不得以 sleep 推断无死锁。

## RACE-13｜API-04 创建 Snapshot 与 TopicMapping 更新竞争（R08-P2-01）

初始：topic T 的 TopicMappingManifest version/hash=V10/H10，成员 M1→L1/DV1。所有交错均使用真实事务屏障/锁等待观察，不使用 sleep 推断顺序。

**交错 A：映射更新先提交，API-04 必须重新发现**
1. API-04 无锁发现 V10/H10 和完整成员 M1→L1/DV1。
2. 映射事务新增 M2→L2/DV2，取得完整前置锁及 TopicMappingManifest 根锁，提交 V11/H11。
3. API-04 取得锁后 current-read 发现 V11/H11 和 M1、M2 完整成员集合。
4. API-04 整体回滚，不创建 Build/Snapshot/Ref；从第一层重新发现并锁定 L1/L2。
5. 最终 Snapshot.sources 与 V11/H11 当前映射成员一一对应。

**交错 B：映射更新在等待根锁期间，API-04 提交了新 Build**
前置条件：topic T 尚无已提交的 WikiBuild、BuildSourceSnapshot 或 BuildSourceRef，因此映射更新 tentative discovery 得到的 WikiBuild 锁集合为空。
1. 映射更新完成 tentative discovery（现有 WikiBuild 锁集合为空），随后等待被 API-04 持有的 TopicMappingManifest 根锁。
2. API-04 在根锁保护下创建 Build B-new、Snapshot 和 Ref，并提交。
3. 映射更新取得根锁后 current-read，按 Snapshot 重新枚举发现 B-new 不在本事务已锁定的 WikiBuild 集合中。
4. 映射更新必须整体回滚并释放全部锁；从第一层重新 discovery，将 B-new 纳入 WikiBuild 锁集合后重新执行。
5. 重试成功后，映射更新与 topic_mapping_version/hash 变更、全部相关 Build stale、active pointer 清空和 TopicGeneration unavailable 同事务提交；不得留下未失效 Build。

**交错 C：映射身份变化但来源文档集合不变**
1. API-04 tentative discovery 发现 M1→L1/DV1，mapping_id=M1。
2. 并发映射事务保持同一 L1/DV1，但删除 M1 并新增全新、不可变 mapping_id=M2；TopicMappingManifest version/hash 随成员变化而更新。
3. API-04 current-read 发现 manifest version/hash 或成员元组与 tentative discovery 不同；即使 LogicalDocument/DocumentVersion 集合仍为 {L1/DV1}，也必须整体回滚并重新发现。
4. 重试后 Snapshot.sources、BuildSourceRef 与当前 TopicMappingManifest 的 mapping_id/mapping_version/来源身份完全一致；不得引用已删除的 M1。

**交错 D：初始映射为空，第一条映射并发加入**
- API-04 若先锁根记录并读到空集合，返回 TOPIC_HAS_NO_SOURCES，不创建任何 Build 对象；
- 映射更新若先提交第一条映射，API-04 必须检测 manifest version/hash 变化并从第一层重试；
- 不得创建空 sources Build 或无 Ref 的 Build。

## RACE-14｜BuildSourceRef 缺失/重复/错绑与空来源反向索引（R08-P2-01/02）

逐一注入：
- Snapshot.sources 有 mapping_id，但 BuildSourceRef 缺失；
- BuildSourceRef 重复；
- Ref 存在但 Snapshot.sources 无对应 mapping_id；
- Ref 的 mapping_version/document_version_id/topic_key 错误；
- Snapshot.sources 中 mapping_id 重复；
- 同一 topic 下 document_version_id 重复；
- 旧空来源 Build（若历史数据中存在）没有 BuildSourceRef。

断言：
- 以不可变 BuildSourceSnapshot 的 topic_key/logical_document_id 完整枚举为权威集合；
- BuildSourceRef 与 Snapshot 双向集合不一致时，映射更新/来源失效/发布全部 fail closed；
- 不得部分失效、不创建 PublicationEvent、不更新 active_build_id；
- 空来源 Build 不允许新建；历史空来源 Build 必须标记为不可发布并进入受控人工清理/迁移计划，不得被默认为完整。

## RACE-15｜Attempt 恢复资格与 Record/Attempt 终态组合（R08-P2-03）

**交错 A：replay_safe=false**
1. Record=processing，Attempt-A=processing，租约到期且旧业务事务已结束。
2. 恢复事务取得 Record→Attempt 锁，发现 replay_safe=false。
3. Attempt-A 与 Record 同事务转 terminal_failure，outcome_code=RECOVERY_NOT_REPLAY_SAFE，写唯一 AuditEvent。
4. 不创建 Attempt-B；current_attempt_id 仍指向 Attempt-A；不得先将 Attempt-A 标记 abandoned。

**交错 B：预算耗尽**
- 同样处理，outcome_code=RETRY_BUDGET_EXHAUSTED；不创建新 Attempt。

**交错 C：具备重试资格**
- replay_safe=true、request_hash 相同、预算未耗尽、旧业务事务已结束；旧 Attempt-A=abandoned、新 Attempt-B=processing、Record=processing、current_attempt_id/attempt_count 和 AuditEvent 原子提交。

所有路径断言无 Record=terminal_failure + current Attempt=abandoned/processing 的非法组合，无双 outcome event、无重复业务副作用。

## RACE-16｜API-19 current Inventory 提升与旧 Scope 失效（R08-P2-04/05）

初始 DocumentVersion.current_inventory=V1，当前 Attestation=A1，关系 Scope=S1 引用 V1/A1 且已 approved。

1. API-18 创建候选 Inventory V2，不改变 current pointer、Manifest 或 TopicGeneration。
2. API-19 对 V2 创建 incomplete/rejected Attestation：不得提升 current pointer，不得失效 S1。
3. API-19 对 V2 创建 complete Attestation，expected_current_inventory_version 匹配：原子提升 current pointer 到 V2。
4. 同一事务将所有引用 V1/A1 的当前 Scope 指针置 null，保留 Scope 历史与 version counter，relations/amendment_scope_refs 两侧投影同步为 unresolved，更新来源 Manifest 并失效所有受影响 TopicGeneration。
5. 两个 Inventory 候选并发 complete：仅一个可在 expected_current_inventory_version 上成功；迟到旧版本不得回退 current pointer。
6. 任一 Scope 投影或 TopicGeneration 更新失败，整个 Inventory promotion 回滚。

## RACE-17｜API-20/API-21 双投影与并发终态（R08-P2-05）

- API-20 创建 Scope 时验证 relations 与 amendment_scope_refs 两侧相同 hash/unresolved/null review event。
- API-21 approved/rejected 竞争审核使用不同 Idempotency-Key：仅一个终态成功，另一方 SCOPE_ALREADY_REVIEWED；两侧投影、ReviewEvent、Manifest、TopicGeneration 同事务。
- API-20 新 Scope 替代旧 Scope 与 API-21 审核旧 Scope 并发：先取得完整锁并提交者决定；后到者返回 SCOPE_VERSION_STALE 或 SCOPE_VERSION_CONFLICT。
- 对任一侧投影写入注入故障，全部回滚；不得留下单侧更新。
- 验证一个事务涉及同一 LogicalDocument 多条 Scope 变化时 source_mapping_version 仅递增一次。

