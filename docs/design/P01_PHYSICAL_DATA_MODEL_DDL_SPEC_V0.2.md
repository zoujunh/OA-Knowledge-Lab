# P01-04｜WP-02 物理数据模型与 DDL 规格 V0.2

[Codex/物理数据模型修订] [P01-04·WP-02] [535d6d57d697995208fb17e6d97e54a4fb2e4ed5]

**候选规格 · R1 · 2026-12-06 · 待 ChatGPT（03）独立复审和负责人验收**

| 输入 | 固定身份 |
|---|---|
| 实施基线 | docs/p01-04-implementation-spec @ 535d6d57d697995208fb17e6d97e54a4fb2e4ed5 |
| 冻结契约 | docs/p01-02-contract-v09 @ 0bc14643f50d946971715ecdc9349a59d7d65605，L-009，按 V0.2～V0.2.7 累积解释 |
| V0.1 原件 | docs/design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.1.md，Blob d6247a63129ea8b12777095720166abc55acd508 |
| 已接受修订方案 | docs/reviews/P01_WP02_REVISION_PLAN_2026-12-06.md @ f83baefc146861debe909f9cca6392264f231072，Blob 2379a5d6d448f075239652688e73f1f46c29cc43 |
| 独立技术意见 | eb373d653caad96e6f7b550ca48d771265af35a2，Blob 7110ad58d776c5359c118250b40c05ea9eae71ae |
| 实施授权 | PR #1 评论及负责人后续对话确认 F-01 为冻结排名 |
| R1 审查基线 | PR #2，Commit `7b50810f73e6a2dcad2ca1248bd32da038d5b635`，Blob `93de9033242a30c0029d84f0a97eb878abc674b1`，审查意见见 §9.1 |

本规格保留 V0.1 原件。内容用于独立 OA Knowledge Lab 候选数据库。DDL、迁移、部署、模型、正式 OA 及 P02 开发均须各自授权。A 表示冻结规则，B 表示候选物理实现，C 表示负责人待裁定，D 表示后续工作包细节。本文中所有物理类型和建表语句为 B，含待裁定项的路径由 C 门禁保护。

## 1. 数据与存储原则

- MySQL/InnoDB 保存权威 Raw 版本、审核、策略、快照、事务与审计。Lucene、Dense、BuildSourceRef 是可重建派生数据。候选数据路径与正式 OA 的工程、数据库、角色和九表隔离。
- Raw 及规范化内容分别保存与计算 SHA-256。Git OID 独立。规范化文本以版本绑定为准，证据坐标为 Unicode 码点半开区间，应用重新按原文和 hash 核对；资料、身份、密钥和 Gold 隔离。
- 外部内容先写稳并校验长度、hash，权威事务再提交不可变 opaque key，拒绝 bearer URL/绝对路径。回滚留下未引用对象只能在核对引用后回收。备份对同一一致切点验证 DB、对象及索引代次；缺失或摘要不符 fail closed。禁止用默认时间、截断字符串或重序列化 SQL JSON 修补哈希。
- 类型合同见 §3。日期/时点不隐式互换，事件由服务器同一权威时钟写入 UTC 微秒。普通查询使用受控实验配置时点，历史专项由有效 ApprovedScenario 提供。过期判定实时进行，代次未变化不代表可用。
- 稳定身份不使用自增顺序替代。版本原文、快照、绑定的审核事件和发布历史保留。仅当前指针、受控状态和派生索引允许按事务转移。应用执行层对权限、完整性、握有锁的状态和循环图进行校验，FK/UK/CHECK 覆盖可表达的行内与引用约束。

[授权原文](https://github.com/zoujunh/OA-Knowledge-Lab/pull/1#issuecomment-7458761653) · [冻结技术契约](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md) · [冻结逻辑模型](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/design/P01_LOGICAL_DATA_MODEL_V0.2.7_PATCH.md) · [冻结 API](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/contracts/P01_MINIMAL_API_CONTRACT_V0.2.7_PATCH.md)

## 2. JCS、Manifest 与证据身份
### 2.1 ClaimInventory v2 精确根

| A 固定字段 | B 数据来源和物理落位 |
|---|---|
| schema_version | API-18 只接受 claim-inventory-jcs-v2，服务器以该常量输出，claim_inventory.schema_version 非空 |
| inventory_id | 服务端分配，claim_inventory PK |
| inventory_version | DV.inventory_sequence CAS 后分配，claim_inventory.inventory_version 正安全整数 |
| document_version_id | 路径经锁内读取 DV，claim_inventory.document_version_id FK |
| inventory_creator_principal_id | 服务端认证 Principal，claim_inventory 同名非空 FK，拒绝客户端覆盖 |
| canonical_text_sha256 | 锁内以 DV.canonical_text_sha256 校验并固化 |
| normalization_version | 锁内以 DV.normalization_version 校验并固化 |
| section_inventory | 锁内核对 API-18 清单和完整 SectionVersion 集合，持久化 claim_inventory_section，字段 section_version_id、canonical_text_sha256、start_cp、end_cp、claim_count |
| claims | 验证 API-18 claim 从属及 EvidenceAnchor 后写 claim_inventory_claim，字段 section_version_id、claim_key、start_cp、end_cp、claim_text_sha256、evidence_anchor_id |
| section_count | 由 section_inventory 长度计算，claim_inventory.section_count |
| claim_count | 由 claims 长度计算，claim_inventory.claim_count |

以下规范化规则共同适用：对象属性按 RFC 8785 UTF-16 排序；章按 section_version_id、claim 按 (section_version_id,claim_key) 无符号 UTF-8 排序；无 claim 章节留行，空数组为 []；拒绝重复及多余/缺字段；明确可空字段才输出 null，当前 v2 根及两类固定成员不接受任意 null。偏移为半开 Unicode code point，核对章区间、同版 canonical hash/normalization 和原文 quote bytes。根摘要排除 hash、created_at、Attestation 和当前头，保存无 BOM 的精确 UTF-8 BLOB。待修版按 T V0.2.5 §4.1 覆盖 T V0.2.4 §6.1 的旧根。

合成向量使用 canonical 正文 abc，单章 sec-1，零 claim。以下已按所示紧凑 ASCII 规范字节在本地用 .NET SHA-256 复算，无换行，替换编制者后仅变该字段。该证据限摘要复算，完整 RFC 8785 实现、跨语言和真实 API 待验。

```json
{"canonical_text_sha256":"ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad","claim_count":0,"claims":[],"document_version_id":"dv-1","inventory_creator_principal_id":"p-a","inventory_id":"inv-1","inventory_version":1,"normalization_version":"canonical-text-v1","schema_version":"claim-inventory-jcs-v2","section_count":1,"section_inventory":[{"canonical_text_sha256":"ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad","claim_count":0,"end_cp":3,"section_version_id":"sec-1","start_cp":0}]}
```

- p-a SHA-256: `39cf877e57dc6f137afc6b13f5a146b65be152ea307f23e01cdec2aee0e13302`
- p-b SHA-256: `7f7225eb1a778c1d856b71d40b295f522bdc213911a3cd278a289899dc6296d1`
- 负断言：增加 created_at、删除编制者、v1 schema、章节漏项、UTF-16 偏移代替 code point 或客户端发送编制者均失败。API-19 用 Principal 与 DV 创建者及 Inventory 编制者分别比较，两次均不等方可成功。非创建者兼任发布者按 L-008 判定，历史审核事件保持原字节。

### 2.2 Scope 双投影

N 为已分配最新的正序号，S 为当前 Scope 版本 ID，H 为该版本根的摘要，E 为该版本唯一的终态审核事件。表中字段均为 `document_relation` 权威行列，最后一列说明 Manifest 投影。在候选物理模型中，`scope_reviewed_by` 和 `scope_reviewed_at` 仅是**当前**事件的冗余投影，取自 E 的 `reviewer_principal_id` 与 `reviewed_at`。事件记录保存审核历史。

| 生命周期 | scope_complete | scope_validation_status | scope_manifest_hash | current_scope_version | current_scope_version_id | current_scope_review_event_id | scope_reviewed_by | scope_reviewed_at | SourceMappingManifest v3 |
|---|---:|---|---|---:|---|---|---|---|---|
| 首次无 Scope | 0 | unresolved | NULL | 0 | NULL | NULL | NULL | NULL | relations 为 unresolved/null hash，amendment_scope_refs 无此 relation 成员 |
| API-20 创建、待审核 | 0 | unresolved | H新 | N旧+1 | S新 | NULL | NULL | NULL | 两数组相同 H新/unresolved，refs 写新 Inventory/Attestation 及显式 null 事件 ID |
| API-21 批准 | 1 | validated | H | N | S | E批准 | E审核人 | E时间 | 两数组同 H/validated，refs 写 E批准 |
| API-21 驳回 | 0 | rejected | H | N | S | E驳回 | E审核人 | E时间 | 两数组同 H/rejected，refs 写 E驳回 |
| API-19 替换当前 Inventory，已有 Scope 失效 | 0 | unresolved | H最近 | N保留 | NULL | NULL | NULL | NULL | 两数组同 H最近/unresolved，保留 refs 成员与原 Inventory/Attestation，历史事件 ID 取值见 §8 F-06 |
| API-20 失效后重建或替换 | 0 | unresolved | H新 | N旧+1 | S新 | NULL | NULL | NULL | 原子替换为新 refs 及相同 H新/unresolved，refs 事件 ID 显式 null |

**行内条件。** §3.2 表 4 与 §6.1 的 CHECK 同时约束初次/已分配头形状、当前审核元数据和 complete/状态。拒绝零序号带 ID 或 hash、正序号缺 hash、unresolved 带当前审核 ID/人/时间、任一终态缺当前 Scope 或审核字段、validated/0 和 rejected/1。非空列与 `IS [NOT] NULL` 令这些形状检查得到确定的布尔结果。

**同事务条件。** 按 §5 的现有锁闭包读取两侧 DV、Relation、Inventory/Attestation、Scope 与事件等权威行。在当前 Scope 非空时，核对 (relation_id,N,S,H) 与不可变 Scope 根，存在审核时按唯一 `scope_version_id` 核对事件同属该 relation/Scope、decision 与 complete/status 一致、审核人/时间与投影完全相等。等待审核的头要求不存在该 Scope 的终态事件。NULL 头且 N>0 时以 (relation_id,N) 定位最近不可变版本并核对 H，历史事件仍有效留存，当前有效 Scope 查询返回空。FK 可保证指定父行存在，摘要及事件内容比较由同事务执行。

API-20 按 expected_scope_version CAS，核验两侧当前且 complete 的 Attestation，推进序号并原子清空当前审核列。API-21 对 (current_scope_version_id,expected_scope_version,无既有事件) 做 CAS，同事务插入唯一事件并更新当前投影，approved 仍需完整覆盖和防环验证。过期 Scope 返回冻结的 SCOPE_VERSION_STALE，过期提交版本返回 SCOPE_VERSION_CONFLICT，不完整批准返回 SCOPE_NOT_COMPLETE，竞争或重复审核沿用冻结冲突及幂等口径。API-19 使当前 Scope 失效时，原子清当前 Scope 和当前审核 ID/人/时间，保留 N、H、不可变 Scope/ReviewEvent，联动两侧来源及受影响 Topic。任一验证失败、任一侧投影失败或写入冲突整体回滚。当前审核列的清空不决定 Manifest 的 `scope_review_event_id`，该历史引用的序列化仍由 §8 F-06 门禁保护。依据 T7 §§4、6.5、L7 §5 与 A7 §§5–7、13–14。

Scope JCS v2 根含 schema_version、relation_id、两侧 inventory ID/hash、两侧 attestation ID、两侧 claim_count、entries。entry 固定使用 T V0.2.4 §6.2 列表。entries 以 scope_entry_id，evidence_anchor_refs 以 evidence_id 排序。mapped/carried_forward 两侧均非空，后者 hash 相等。unchanged/removed 仅 source，added 仅 target。不适用侧固定字段全部显式 null。每侧 Claim 恰好一次且证据属相同版本，完整身份见表 27/30。Scope hash 排除审核事件及自身。W05-SCOPE-PROJECTION 与 RACE-16/17 应覆盖各行、任一侧写入失败及跨来源失效。

### 2.3 双输入与 SourceMapping

A SourceMappingManifest v3 根只有 schema_version、logical_document_id、source_mapping_version 和八数组。固定字段见 W §3.2.1 与 T V0.2.4 §3.2，累积覆盖见 T V0.2.7 §1.2/§6.5。采用共同的 UTF-8 排序键、显式 null、空数组 [] 并拒绝额外字段。每次规范数组实际变化，相关来源恰增一次并同事务保存不可变 bytes/hash。

| 投影数组 | 主键排序与权威来源 |
|---|---|
| document_versions | document_version_id，DV 归属/生命周期/时点/双内容 hash，O01 决策后映射 |
| relations | relation_id，关系端点、类型、effective_at、当前状态和最近 Scope hash |
| access_scope_bindings | binding_id，作用域、策略域、绑定版本及状态 |
| document_reviews | review_id，文档版本、审核内容 hash、决定、Principal、UTC 时间 |
| claim_inventory_attestations | attestation_id，只读 DV 当前 Inventory 所指 complete 当前审核事件，候选历史排除 |
| amendment_scope_refs | relation_id，依 §2.2，首次缺成员与存在成员且值为 null 区分 |
| policy_bindings | binding_id，域版本、ACL/policy hash、状态，由 §4 验证 |
| principal_mapping_snapshots | principal_mapping_domain_key，权威正反依赖和版本/hash |

BuildSourceRef、WikiContribution、SourceTopicMapping、工作流与 Build snapshot hash 排除。TopicMappingManifest v1 根固定 schema_version、topic_key、topic_mapping_version、source_topic_mappings；成员固定 mapping_id、logical_document_id、document_version_id、mapping_version，按 mapping_id 排序。member_state、时间等物理列排除。端点不能错绑，active 同 topic/doc_version 唯一，历史保留。空根允许，API-04 空源拒绝。

BuildSourceSnapshot v3 根精确六字段：

- schema_version=build-source-snapshot-jcs-v3、build_id、topic_key。
- topic_mapping_snapshot = topic_key、topic_mapping_version、topic_mapping_hash。
- source_mapping_snapshots = logical_document_id、source_mapping_version、source_mapping_hash 的数组，按 doc ID 去重排序。
- sources 为非空数组，按 document_version_id 排序且唯一。固定 19 字段为 source_entry_key、mapping_id、mapping_version、document_version_id、logical_document_id、raw_bytes_sha256、canonical_text_sha256、normalization_version、captured_source_epoch、access_scope_id、policy_version、policy_hash、acl_hash、published_at、effective_from、valid_until_exclusive、withdrawal_event_at、relation_scope_refs、snapshot_entry_hash。

source_entry_key 等于 mapping_id；relation_scope_refs 为 (relation_id,scope_manifest_hash) 且 relation_id 唯一、空数组显式 []，仅收完整已验证关系。published_at/effective_from 非空，截止允许 null，withdrawal_event_at 固定 null。先对每项排除自身 entry hash 计算，再对含全部 entry hash 的精确根计算 SHA-256，根 hash 不在根。时间为 UTC 六位微秒。物理落位固定采用三部分：

1. 根表 build_source_snapshot 保存权威 JCS bytes/hash，与 Build/topic 及历史 Topic 版本绑定。来源 Manifest 历史元组逐行物化在 build_snapshot_source_version，引用不可变 Source 快照。
2. build_source_snapshot_entry 保存由根解析得到的确定性物化行，携带物理 topic_key，排除该辅助列后严格重投影固定 19 字段。行内 bytes、hash 与历史 mapping tuple 精确绑定，来源项来自完整非空 topic 映射。
3. build_source_ref 只从物化 Entry 派生，用同一事务创建。冷读、发布和失效均以根 bytes→物化行双向无差异复算，然后核对 Entry↔Ref 双向集合和所有复制字段。Snapshot 连接历史 mapping 和历史 manifests，绝不更新历史根或引用可变当前版本。

具体执行：取得完整冻结锁闭包后读取当前两种输入，拒绝重复键/null 歧义。从同一次固定投影生成规范化根、source-version 行、Entry、Ref。写入全部行后按 (build_id,mapping_id) 对两边做左差集，比较计数、topic/doc/version、mapping 版本、source_entry_key 与 hash，再从物化行重算根 bytes/hash 并与存储字节完全相等。任一空来源、重复、缺失、额外、错绑或 hash 不符导致整事务回滚并拒绝服务。终态 Ref 可转 retired 保留元组，权威失效枚举聚焦所有可能发布及服务的 Build，并核对 retired 状态及审计，不删除历史。来源撤回按 Entry(logical_document_id,build_id) 查询到根及 Build；主题变化按根(topic_key,build_id) 完整查询。反查需要 current-read，发现闭包变化整体重开事务。

### 2.4 八数组精确字段

根名称为 source-mapping-manifest-jcs-v3。每个数组只输出以下字段，排序键为首字段，amendment_scope_refs 亦用 relation_id。全部数组必须出现，空数组 []。关系时点、撤回与截止、历史 Scope 引用的 null/缺成员按 §2.2 和冻结 T V0.2.4 §3.2。日期分别按 UTC 六位微秒或纯日期规范输出。

| 数组 | 字段 |
|---|---|
| document_versions | document_version_id、logical_document_id、lifecycle_state、published_at、effective_from、valid_until_exclusive、withdrawal_event_at、raw_bytes_sha256、canonical_text_sha256、normalization_version |
| relations | relation_id、source_document_version_id、target_document_version_id、relation_type、effective_at、validation_status、scope_manifest_hash |
| access_scope_bindings | binding_id、logical_document_id、access_scope_id、policy_domain_key、binding_version、status |
| document_reviews | review_id、document_version_id、reviewed_content_hash、decision、reviewer_principal_id、reviewed_at |
| claim_inventory_attestations | attestation_id、inventory_id、inventory_version、inventory_manifest_hash、reviewer_principal_id、attested_at、result、review_note_hash |
| amendment_scope_refs | relation_id、source_claim_inventory_hash、target_claim_inventory_hash、source_inventory_attestation_id、target_inventory_attestation_id、scope_manifest_hash、scope_review_event_id、scope_validation_status |
| policy_bindings | binding_id、logical_document_id、access_scope_id、policy_domain_key、policy_version、policy_hash、acl_hash、status |
| principal_mapping_snapshots | principal_mapping_domain_key、mapping_version、mapping_hash |

文档审核内容 hash 的组成与 API 审核的版本绑定一致，物理另保存两摘要和 normalization_version 供复核。不可从 mutable 头重算任一历史访问快照。对于待裁定投影，见 §8。

## 3. 物理目录与约束

### 3.1 类型片段与通用约束

目录使用下面的可展开类型。普通列无后缀时 NOT NULL、无默认；? 表示 NULL DEFAULT NULL；= 明示默认。生成列不接收客户端写入。所有未单列声明的字符串列使用 utf8mb4_0900_bin。主键、UK、普通索引和 FK 单独列明；FK 子键若无同序前缀，安装 FK 时由 InnoDB 建索引。哈希一律应用校验小写 ASCII 64 hex，SID/Key 必须非空且无损解码；topic_key 还需冻结模式小写 ASCII 字母、数字和单连字符，拒绝大写、连续或首尾连字符。所有 V 限安全整数，业务正版本需大于零，显式 0 是代次/序号/空头初值。日期为日历日期，T 不接受时区缺失或超过六位微秒。R1 两侧 Claim 五列键各 2112 字节，ValidationEvent 四列父键和 Build 的当前校验子键各 1152 字节。全量复合键预算仍为 2184 字节，候选前提为 InnoDB 16 KiB 页及 DYNAMIC 格式（3072 字节）。小页或不同引擎配置需在 WP-06 验证，不能降低唯一性。JCS 只对精确字节计算哈希，MEDIUMBLOB/LOB 容量、packet、堆及备份策略须受实测限制。

| 类型 | SQL / 生成表达式 |
|---|---|
| I | `VARCHAR(128)` |
| N | `VARCHAR(191)` |
| K | `VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin` |
| G | `VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin` |
| S | `VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin` |
| O | `VARCHAR(128) CHARACTER SET ascii COLLATE ascii_bin` |
| X | `VARCHAR(512)` |
| H | `CHAR(64) CHARACTER SET ascii COLLATE ascii_bin` |
| T | `DATETIME(6)` |
| V | `BIGINT UNSIGNED` |
| B | `TINYINT UNSIGNED` |
| M | `MEDIUMTEXT` |
| J | `MEDIUMBLOB` |
| Z | `LONGBLOB` |
| Q | `DOUBLE` |
| IA | `VARCHAR(128)` · `CASE WHEN member_state='active' THEN document_version_id ELSE NULL END` |
| IP | `VARCHAR(128)` · `CASE WHEN attempt_status='processing' THEN idempotency_record_id ELSE NULL END` |
| IOR | `VARCHAR(128)` · `CASE WHEN event_kind='attempt_outcome' THEN idempotency_record_id ELSE NULL END` |
| IOA | `VARCHAR(128)` · `CASE WHEN event_kind='attempt_outcome' THEN attempt_id ELSE NULL END` |

[MySQL InnoDB 限制](https://dev.mysql.com/doc/refman/8.0/en/innodb-limits.html) · [外键即时检查和索引规则](https://dev.mysql.com/doc/refman/8.0/en/create-table-foreign-keys.html) · [RFC 8785](https://www.rfc-editor.org/rfc/rfc8785.html)

### 3.2 原 56 项与 7 张辅助表

编号 1～56 为 V0.1 的原始领域覆盖，主题和来源快照、权威输入及派生输出的职责延续。57～63 为实现既有冻结约束所需的辅助持久化，物理数量仍是候选。以下列、约束及其共同类型规则是候选字段字典。

#### 1. `dataset_release` · DatasetRelease
API 01,11，依据 L0 §3。
- 列 `release_id:I`、`release_name:N`、`source_commit:G`、`manifest_hash:H`、`status:S`、`created_at:T`。
- PK `release_id`。 UK `release_name`。
- 维护及验证 release_id PK，release_name UK，source_commit OID、manifest_hash HASH、created_at UTC；独立 release_version_member 双 FK；不可变导入快照。

#### 2. `logical_document` · LogicalDocument
API 01–04,07,15–21，依据 T7 §1。
- 列 `logical_document_id:I`、`namespace:I`、`stable_doc_key:N`、`category:S`、`owner_domain:I`、`source_mapping_version:V=1`、`source_mapping_hash:H`、`guard_identity:I`、`created_at:T`。
- PK `logical_document_id`。 UK `namespace,stable_doc_key`。 索引 `source_mapping_version,logical_document_id`。
- CHECK `guard_identity = logical_document_id`；`source_mapping_version <= 9007199254740991`；`source_mapping_version>0`。
- 维护及验证 logical_document_id PK，namespace+stable_doc_key UK，guard_identity 同根，source_mapping_version VER/hash，与快照原子推进。

#### 3. `document_version` · DocumentVersion
API 01–03,14–16,18–20，依据 A1 §§2–5。
- 列 `document_version_id:I`、`logical_document_id:I`、`version_label:S`、`title:X`、`lifecycle_status:S`、`creator_principal_id:I`、`lifecycle_revision:V=1`、`published_at:T?`、`effective_from:T?`、`valid_until_exclusive:T?`、`withdrawal_event_at:T?`、`withdrawal_effective_at:T?`、`access_scope_id:I`、`raw_bytes_sha256:H`、`canonical_text_sha256:H`、`normalization_version:S`、`git_object_id:G?`、`raw_storage_key:X`、`canonical_storage_key:X`、`inventory_sequence:V=0`、`current_inventory_id:I?`、`current_inventory_version:V=0`、`current_review_id:I?`、`created_at:T`。
- PK `document_version_id`。 UK `logical_document_id,version_label`、`logical_document_id,document_version_id`、`document_version_id,canonical_text_sha256,normalization_version`。 索引 `logical_document_id,lifecycle_status`、`effective_from,valid_until_exclusive`、`canonical_text_sha256`。
- FK（RESTRICT） `logical_document_id` → `logical_document(logical_document_id)`、`creator_principal_id` → `experiment_principal(principal_id)`、`access_scope_id` → `access_scope(access_scope_id)`、`document_version_id,current_inventory_id,current_inventory_version` → `claim_inventory(document_version_id,inventory_id,inventory_version)`、`document_version_id,current_review_id` → `document_review(document_version_id,review_id)`。
- CHECK `lifecycle_status IN ('draft','pending_review','approved','rejected','published','withdrawn')`；`(current_inventory_id IS NULL AND current_inventory_version=0) OR (current_inventory_id IS NOT NULL AND current_inventory_version>0 AND current_inventory_version<=inventory_sequence)`；`(withdrawal_event_at IS NULL AND withdrawal_effective_at IS NULL) OR (withdrawal_event_at IS NOT NULL AND withdrawal_effective_at IS NOT NULL AND withdrawal_event_at=withdrawal_effective_at)`；`(lifecycle_status='withdrawn') = (withdrawal_event_at IS NOT NULL)`；`(lifecycle_status NOT IN ('published','withdrawn')) OR published_at IS NOT NULL`；`valid_until_exclusive IS NULL OR (effective_from IS NOT NULL AND valid_until_exclusive>effective_from)`；`lifecycle_revision <= 9007199254740991`；`lifecycle_revision>0`；`inventory_sequence <= 9007199254740991`；`current_inventory_version <= 9007199254740991`。
- 维护及验证 DV PK、doc/version_label UK、(doc,DV) UK，FK doc/creator；revision VER、时间列 nullable、双 hash/storage key，复合 current Inventory 和 Review 指针。

#### 4. `document_relation` · DocumentRelation
API 02,03,20,21，依据 T4 §6,T7 §6.5。
- 列 `relation_id:I`、`source_document_version_id:I`、`target_document_version_id:I`、`relation_type:S`、`effective_at:T?`、`relation_evidence_id:I?`、`scope_complete:B=0`、`scope_manifest_hash:H?`、`scope_validation_status:S='unresolved'`、`scope_reviewed_by:I?`、`scope_reviewed_at:T?`、`current_scope_version:V=0`、`current_scope_version_id:I?`、`current_scope_review_event_id:I?`。
- PK `relation_id`。 索引 `source_document_version_id,relation_type`、`target_document_version_id,relation_type`。
- FK（RESTRICT） `source_document_version_id` → `document_version(document_version_id)`、`target_document_version_id` → `document_version(document_version_id)`、`relation_evidence_id` → `evidence_anchor(evidence_id)`、`scope_reviewed_by` → `experiment_principal(principal_id)`、`relation_id,current_scope_version_id,current_scope_version` → `amendment_scope(relation_id,scope_version_id,scope_version)`、`relation_id,current_scope_version_id,current_scope_review_event_id` → `scope_review_event(relation_id,scope_version_id,scope_review_event_id)`。
- CHECK `source_document_version_id <> target_document_version_id`；`relation_type IN ('full_supersedes','partial_amends','related')`；`relation_type='related' OR (effective_at IS NOT NULL AND relation_evidence_id IS NOT NULL)`；`(current_scope_version=0 AND current_scope_version_id IS NULL AND scope_manifest_hash IS NULL) OR (current_scope_version>0 AND scope_manifest_hash IS NOT NULL)`；`(scope_validation_status='unresolved' AND current_scope_review_event_id IS NULL AND scope_reviewed_by IS NULL AND scope_reviewed_at IS NULL) OR (scope_validation_status IN ('validated','rejected') AND current_scope_version_id IS NOT NULL AND current_scope_review_event_id IS NOT NULL AND scope_reviewed_by IS NOT NULL AND scope_reviewed_at IS NOT NULL)`；`(scope_validation_status='validated' AND scope_complete=1) OR (scope_validation_status IN ('unresolved','rejected') AND scope_complete=0)`；`current_scope_version <= 9007199254740991`。
- 维护及验证两端证据匹配及防环。按 §2.2 检查当前 Scope 根和事件投影的全身份，审核人/时间是可清空的当前事件镜像。历史从 Scope/ReviewEvent 查询。

#### 5. `document_review` · DocumentReview
API 15,16，依据 A1 §§3–4。
- 列 `review_id:I`、`document_version_id:I`、`review_seq:V`、`reviewer_principal_id:I`、`decision:S`、`reviewed_content_hash:H`、`raw_bytes_sha256:H`、`canonical_text_sha256:H`、`normalization_version:S`、`comment:M?`、`reviewed_at:T`、`trace_id:I`。
- PK `review_id`。 UK `document_version_id,review_seq`、`document_version_id,review_id`。 索引 `document_version_id,reviewed_at`。
- FK（RESTRICT） `document_version_id` → `document_version(document_version_id)`、`reviewer_principal_id` → `experiment_principal(principal_id)`。
- CHECK `decision IN ('approved','rejected')`；`review_seq <= 9007199254740991`；`review_seq>0`。
- 维护及验证 review_id PK、(DV,review_seq) UK；reviewer FK、hash/decision/time/trace，服务端追加不可变，DV 当前审核指针。

#### 6. `section_version` · SectionVersion
API 01,02,09,18，依据 L0 §7,T4 §6.1。
- 列 `section_version_id:I`、`document_version_id:I`、`logical_section_id:I`、`heading_path:J`、`section_order:V`、`canonical_text_sha256:H`、`normalization_version:S`、`start_cp:V`、`end_cp:V`。
- PK `section_version_id`。 UK `document_version_id,logical_section_id`、`document_version_id,section_version_id`、`document_version_id,section_order`。
- FK（RESTRICT） `document_version_id,canonical_text_sha256,normalization_version` → `document_version(document_version_id,canonical_text_sha256,normalization_version)`。
- CHECK `section_order <= 9007199254740991`；`start_cp <= 9007199254740991`；`end_cp <= 9007199254740991`；`start_cp < end_cp`。
- 维护及验证 section_version_id PK，(DV,logical_section_id) UK，(DV,section_version_id) UK，章序索引；规范 hash/坐标、不可变。

#### 7. `evidence_anchor` · EvidenceAnchor
API 09,10,18–21，依据 T4 §6。
- 列 `evidence_id:I`、`release_id:I`、`document_version_id:I`、`section_version_id:I`、`canonical_text_sha256:H`、`normalization_version:S`、`start_cp:V`、`end_cp:V`、`quote_hash:H`、`quote_text:M`。
- PK `evidence_id`。 UK `document_version_id,section_version_id,evidence_id`。 索引 `document_version_id,section_version_id,start_cp,end_cp`。
- FK（RESTRICT） `release_id,document_version_id` → `release_version_member(release_id,document_version_id)`、`document_version_id,section_version_id` → `section_version(document_version_id,section_version_id)`、`document_version_id,canonical_text_sha256,normalization_version` → `document_version(document_version_id,canonical_text_sha256,normalization_version)`。
- CHECK `start_cp <= 9007199254740991`；`end_cp <= 9007199254740991`；`start_cp < end_cp`。
- 维护及验证 evidence_id PK，复合 DV/section FK、release membership 验证；quote bytes/hash/normalization，坐标索引与正文能力。

#### 8. `access_scope` · AccessScope
API 01,02,08,14，依据 T7 §6.6。
- 列 `access_scope_id:I`、`policy_domain_key:I`、`role_mode:S`、`department_mode:S`、`metadata_visibility:S`、`body_visibility:S`、`policy_version:V`。
- PK `access_scope_id`。 UK `policy_domain_key,access_scope_id`。
- FK（RESTRICT） `policy_domain_key,policy_version` → `policy_version(policy_domain_key,policy_version)`。
- CHECK `role_mode IN ('ALLOW_SET','UNRESTRICTED')`；`department_mode IN ('ALLOW_SET','UNRESTRICTED')`；`metadata_visibility IN ('ALLOW','DENY')`；`body_visibility IN ('ALLOW','DENY')`；`policy_version <= 9007199254740991`；`policy_version>0`。
- 维护及验证 scope PK、domain FK/UK，ROLE/DEPARTMENT mode 和 metadata/body 可见性拆分，明确 DENY 默认。

#### 9. `access_scope_member` · AccessScope allow-set 子项
API 08,14，依据 T7 §6.6。
- 列 `access_scope_id:I`、`dimension:S`、`member_key:I`。
- PK `access_scope_id,dimension,member_key`。
- FK（RESTRICT） `access_scope_id` → `access_scope(access_scope_id)`。
- CHECK `dimension IN ('ROLE','DEPARTMENT')`。
- 维护及验证 scope/dimension/member 复合 PK、ROLE/DEPARTMENT CHECK，索引反查，父 PolicyGuard 内写。

#### 10. `access_scope_binding` · AccessScopeBinding
API 01,02,08，依据 L4 §1。
- 列 `binding_id:I`、`logical_document_id:I`、`access_scope_id:I`、`policy_domain_key:I`、`binding_version:V`、`status:S`、`created_at:T`、`changed_at:T`。
- PK `binding_id`。 UK `binding_id,logical_document_id,policy_domain_key,access_scope_id`。 索引 `logical_document_id,status`、`policy_domain_key,logical_document_id`。
- FK（RESTRICT） `logical_document_id` → `logical_document(logical_document_id)`、`policy_domain_key,access_scope_id` → `access_scope(policy_domain_key,access_scope_id)`。
- CHECK `status IN ('active','removed')`；`binding_version <= 9007199254740991`；`binding_version>0`。
- 维护及验证 binding PK、同域复合 scope/LogicalDocument 归属，binding_version VER、status；(domain,doc) 索引和 current 唯一。

#### 11. `acl_version` · ACLVersion
API 01,02,04,08，依据 T7 §6.6。
- 列 `acl_version_id:I`、`logical_document_id:I`、`access_scope_id:I`、`policy_domain_key:I`、`acl_version:V`、`acl_hash:H`、`acl_snapshot_jcs_bytes:J`、`policy_version:V`、`policy_hash:H`、`created_at:T`。
- PK `acl_version_id`。 UK `logical_document_id,acl_version`、`acl_version_id,logical_document_id,policy_domain_key,access_scope_id,policy_version,policy_hash,acl_hash`。
- FK（RESTRICT） `logical_document_id` → `logical_document(logical_document_id)`、`policy_domain_key,access_scope_id` → `access_scope(policy_domain_key,access_scope_id)`、`policy_domain_key,policy_version,policy_hash` → `policy_version(policy_domain_key,policy_version,policy_hash)`。
- CHECK `acl_version <= 9007199254740991`；`acl_version>0`；`policy_version <= 9007199254740991`；`policy_version>0`。
- 维护及验证 ACL PK、(doc,acl_version) UK，binding/域/策略版本完整键，snapshot bytes 与 acl_hash 不可变。

#### 12. `policy_guard` · PolicyGuard
API 01–21，依据 T7 §3/6.6。
- 列 `policy_domain_key:I`、`policy_version:V`、`policy_hash:H`、`updated_at:T`。
- PK `policy_domain_key`。
- FK（RESTRICT） `policy_domain_key,policy_version,policy_hash` → `policy_definition(policy_domain_key,policy_version,policy_hash)`。
- CHECK `policy_version <= 9007199254740991`；`policy_version>0`。
- 维护及验证 domain PK 根、当前 version/hash、updated_at；同域当前定义复核及 S/X。

#### 13. `policy_version` · PolicyVersion
API 01–21，依据 T7 §3/6.6。
- 列 `policy_domain_key:I`、`policy_version:V`、`policy_hash:H`、`created_at:T`、`created_by:I`。
- PK `policy_domain_key,policy_version`。 UK `policy_domain_key,policy_version,policy_hash`。
- FK（RESTRICT） `created_by` → `experiment_principal(principal_id)`。
- CHECK `policy_version <= 9007199254740991`；`policy_version>0`。
- 维护及验证 域/版本 PK、hash/created_by/time，不可变，父 Guard 锁关联；同定义一一。

#### 14. `policy_definition` · PolicyDefinition
API 01–21，依据 T7 §3/6.6。
- 列 `policy_domain_key:I`、`policy_version:V`、`schema_version:S`、`definition_jcs_bytes:J`、`policy_hash:H`。
- PK `policy_domain_key,policy_version`。 UK `policy_domain_key,policy_version,policy_hash`。
- FK（RESTRICT） `policy_domain_key,policy_version,policy_hash` → `policy_version(policy_domain_key,policy_version,policy_hash)`。
- CHECK `policy_version <= 9007199254740991`；`policy_version>0`。
- 维护及验证 域/版本 PK 与 PolicyVersion FK，schema、定义 bytes/hash，来源一致性检验。

#### 15. `policy_binding` · PolicyBinding
API 01–21，依据 T7 §6.6。
- 列 `binding_id:I`、`access_binding_id:I`、`logical_document_id:I`、`access_scope_id:I`、`policy_domain_key:I`、`acl_version_id:I`、`policy_version:V`、`policy_hash:H`、`acl_hash:H`、`status:S`。
- PK `binding_id`。 索引 `policy_domain_key,logical_document_id`、`logical_document_id,status`。
- FK（RESTRICT） `access_binding_id,logical_document_id,policy_domain_key,access_scope_id` → `access_scope_binding(binding_id,logical_document_id,policy_domain_key,access_scope_id)`、`acl_version_id,logical_document_id,policy_domain_key,access_scope_id,policy_version,policy_hash,acl_hash` → `acl_version(acl_version_id,logical_document_id,policy_domain_key,access_scope_id,policy_version,policy_hash,acl_hash)`。
- CHECK `status IN ('active','removed')`；`policy_version <= 9007199254740991`；`policy_version>0`。
- 维护及验证 binding PK，同 scope/domain/doc 配对，ACL/PolicyVersion 复合 FK，活动状态唯一及反查。

#### 16. `principal_mapping_guard` · PrincipalMappingGuard
API 01–21，依据 T7 §6.6。
- 列 `principal_mapping_domain_key:I`、`mapping_version:V`、`mapping_hash:H`、`updated_at:T`。
- PK `principal_mapping_domain_key`。
- FK（RESTRICT） `principal_mapping_domain_key` → `principal_mapping_domain(principal_mapping_domain_key)`。
- CHECK `mapping_version <= 9007199254740991`；`mapping_version>0`。
- 维护及验证 域 PK 稳定 Guard，映射 VER/hash，更新时间，跨域按全序。

#### 17. `principal_mapping_domain` · PrincipalMappingDomain
API 01–21，依据 L5 §1,T7 §6.6。
- 列 `principal_mapping_domain_key:I`、`mapping_version:V`、`mapping_hash:H`、`updated_at:T`。
- PK `principal_mapping_domain_key`。 UK `principal_mapping_domain_key,mapping_version,mapping_hash`。
- CHECK `mapping_version <= 9007199254740991`；`mapping_version>0`。
- 维护及验证 域 PK，当前 mapping version/hash 同 Guard 维护；合并仅经等价证明后再评估。

#### 18. `experiment_principal` · ExperimentPrincipal
API 01–21，依据 A7 §10。
- 列 `principal_id:I`、`principal_key:N`、`enabled:B=0`、`created_at:T`、`updated_at:T`。
- PK `principal_id`。 UK `principal_key`。
- CHECK `enabled IN (0,1)`。
- 维护及验证 principal_id PK、principal_key UK、enabled 布尔默认拒绝、时间；认证只读服务端，禁绕域锁更新。

#### 19. `principal_membership` · Principal role/department membership
API 01–21，依据 A7 §15。
- 列 `principal_id:I`、`domain_key:I`、`dimension:S`、`member_key:I`。
- PK `principal_id,domain_key,dimension,member_key`。 索引 `domain_key,principal_id`。
- FK（RESTRICT） `principal_id` → `experiment_principal(principal_id)`、`domain_key` → `principal_mapping_domain(principal_mapping_domain_key)`。
- CHECK `dimension IN ('ROLE','DEPARTMENT')`。
- 维护及验证 principal/domain/dimension/member PK，FK principal/domain，域成员索引用于撤销查询。

#### 20. `principal_mapping_dependency` · PrincipalMappingDependency
API 01–21，依据 L5 §1。
- 列 `principal_mapping_domain_key:I`、`logical_document_id:I`、`mapping_version:V`、`mapping_hash:H`、`created_at:T`、`changed_at:T`。
- PK `principal_mapping_domain_key,logical_document_id`。 索引 `logical_document_id,principal_mapping_domain_key`。
- FK（RESTRICT） `principal_mapping_domain_key` → `principal_mapping_domain(principal_mapping_domain_key)`、`logical_document_id` → `logical_document(logical_document_id)`。
- CHECK `mapping_version <= 9007199254740991`；`mapping_version>0`。
- 维护及验证 domain/doc PK与 doc/domain 反查，版本/hash，正反全集同事务。

#### 21. `source_mapping_manifest_snapshot` · SourceMappingManifest v3 历史快照（技术支撑表）
API 01–04,07,15–21，依据 T7 §1。
- 列 `logical_document_id:I`、`source_mapping_version:V`、`schema_version:S`、`source_mapping_hash:H`、`manifest_jcs_bytes:J`、`created_at:T`。
- PK `logical_document_id,source_mapping_version`。 UK `logical_document_id,source_mapping_version,source_mapping_hash`。
- FK（RESTRICT） `logical_document_id` → `logical_document(logical_document_id)`。
- CHECK `source_mapping_version <= 9007199254740991`；`source_mapping_version>0`。
- 维护及验证 doc/version PK，schema、bytes/hash/time；不可变快照，active 根比对。

#### 22. `topic_mapping_manifest` · TopicMappingManifest v1 根
API 04,07，依据 T7 §6.1。
- 列 `topic_key:K`、`topic_mapping_version:V=0`、`topic_mapping_hash:H`、`updated_at:T`。
- PK `topic_key`。
- CHECK `CHAR_LENGTH(topic_key) BETWEEN 1 AND 64`；`topic_mapping_version <= 9007199254740991`。
- 维护及验证 topic PK，mapping VER/hash，初始空 JCS 根与版本绑定，layer 85。

#### 23. `source_topic_mapping` · SourceTopicMapping
API 04,07，依据 L7 §7。
- 列 `mapping_id:I`、`topic_key:K`、`logical_document_id:I`、`document_version_id:I`、`mapping_version:V`、`member_state:S='active'`、`created_at:T`、`changed_at:T`、`active_document_version_id:IA`。
- PK `mapping_id`。 UK `topic_key,active_document_version_id`、`topic_key,mapping_id`。
- FK（RESTRICT） `topic_key` → `topic_mapping_manifest(topic_key)`、`logical_document_id,document_version_id` → `document_version(logical_document_id,document_version_id)`。
- CHECK `member_state IN ('active','removed')`；`CHAR_LENGTH(topic_key) BETWEEN 1 AND 64`；`mapping_version <= 9007199254740991`；`mapping_version>0`。
- 维护及验证 mapping_id PK，doc/version 复合 FK，active 生成列 UK，历史成员版本、topic 反查。

#### 24. `topic_mapping_manifest_snapshot` · TopicMappingManifest v1 历史快照（技术支撑表）
API 04,07，依据 T7 §1.10。
- 列 `topic_key:K`、`topic_mapping_version:V`、`schema_version:S`、`topic_mapping_hash:H`、`manifest_jcs_bytes:J`、`created_at:T`。
- PK `topic_key,topic_mapping_version`。 UK `topic_key,topic_mapping_version,topic_mapping_hash`。
- FK（RESTRICT） `topic_key` → `topic_mapping_manifest(topic_key)`。
- CHECK `CHAR_LENGTH(topic_key) BETWEEN 1 AND 64`；`topic_mapping_version <= 9007199254740991`。
- 维护及验证 topic/version PK 与 hash 完整父键、bytes，topic FK，不可变。

#### 25. `claim_inventory` · ClaimInventory
API 18,19，依据 T5 §4.1。
- 列 `inventory_id:I`、`document_version_id:I`、`inventory_version:V`、`schema_version:S`、`inventory_creator_principal_id:I`、`canonical_text_sha256:H`、`normalization_version:S`、`section_count:V`、`claim_count:V`、`inventory_manifest_hash:H`、`inventory_manifest_jcs_bytes:J`、`attestation_version:V=0`、`current_attestation_id:I?`、`created_at:T`。
- PK `inventory_id`。 UK `document_version_id,inventory_version`、`document_version_id,inventory_id,inventory_version`、`inventory_id,inventory_version,inventory_manifest_hash`、`inventory_id,document_version_id`。
- FK（RESTRICT） `document_version_id,canonical_text_sha256,normalization_version` → `document_version(document_version_id,canonical_text_sha256,normalization_version)`、`inventory_creator_principal_id` → `experiment_principal(principal_id)`、`inventory_id,current_attestation_id,attestation_version` → `claim_inventory_attestation(inventory_id,attestation_id,attestation_version)`。
- CHECK `schema_version='claim-inventory-jcs-v2'`；`(current_attestation_id IS NULL AND attestation_version=0) OR (current_attestation_id IS NOT NULL AND attestation_version>0)`；`inventory_version <= 9007199254740991`；`inventory_version>0`；`section_count <= 9007199254740991`；`claim_count <= 9007199254740991`；`attestation_version <= 9007199254740991`。
- 维护及验证 Inventory PK 与 DV/version UK，JCS v2 编制者与计数，Attestation pointer 与不可变主体区分。

#### 26. `claim_inventory_section` · ClaimInventory.section_inventory 子项
API 18，依据 T4 §6.1。
- 列 `inventory_id:I`、`document_version_id:I`、`section_version_id:I`、`canonical_text_sha256:H`、`start_cp:V`、`end_cp:V`、`claim_count:V`。
- PK `inventory_id,section_version_id`。 UK `inventory_id,section_version_id,document_version_id`。
- FK（RESTRICT） `inventory_id,document_version_id` → `claim_inventory(inventory_id,document_version_id)`、`document_version_id,section_version_id` → `section_version(document_version_id,section_version_id)`。
- CHECK `start_cp <= 9007199254740991`；`end_cp <= 9007199254740991`；`claim_count <= 9007199254740991`；`start_cp < end_cp`。
- 维护及验证 inventory/section PK，DV/Section 复合归属，计数/偏移/摘要与全章节核对。

#### 27. `claim_inventory_claim` · ClaimInventory.claims 子项
API 18,20，依据 T4 §6。
- 列 `inventory_id:I`、`section_version_id:I`、`document_version_id:I`、`claim_key:I`、`start_cp:V`、`end_cp:V`、`claim_text_sha256:H`、`evidence_anchor_id:I`。
- PK `inventory_id,section_version_id,claim_key`。 UK `inventory_id,section_version_id,claim_key,claim_text_sha256,document_version_id`。
- FK（RESTRICT） `inventory_id,section_version_id,document_version_id` → `claim_inventory_section(inventory_id,section_version_id,document_version_id)`、`document_version_id,section_version_id,evidence_anchor_id` → `evidence_anchor(document_version_id,section_version_id,evidence_id)`。
- CHECK `start_cp <= 9007199254740991`；`end_cp <= 9007199254740991`；`start_cp < end_cp`。
- 维护及验证 inventory/section/claim PK，FK inventory section 与 anchor，偏移/摘要验证，不可变。

#### 28. `claim_inventory_attestation` · ClaimInventoryAttestation
API 19,20，依据 A7 §13。
- 列 `attestation_id:I`、`inventory_id:I`、`inventory_version:V`、`inventory_manifest_hash:H`、`attestation_version:V`、`reviewer_principal_id:I`、`attested_at:T`、`result:S`、`review_note_hash:H`。
- PK `attestation_id`。 UK `inventory_id,attestation_version`、`inventory_id,attestation_id,attestation_version`、`inventory_id,inventory_version,inventory_manifest_hash,attestation_id`。
- FK（RESTRICT） `inventory_id,inventory_version,inventory_manifest_hash` → `claim_inventory(inventory_id,inventory_version,inventory_manifest_hash)`、`reviewer_principal_id` → `experiment_principal(principal_id)`。
- CHECK `result IN ('complete','incomplete','rejected')`；`inventory_version <= 9007199254740991`；`inventory_version>0`；`attestation_version <= 9007199254740991`；`attestation_version>0`。
- 维护及验证 attestation_id PK、inventory/version/attestation 元组，creator 独立性、结果与时间，不可变。

#### 29. `amendment_scope` · AmendmentScope 不可变版本根
API 20,21，依据 T7 §§4,6.5。
- 列 `scope_version_id:I`、`scope_id:I`、`relation_id:I`、`scope_version:V`、`schema_version:S`、`source_claim_inventory_id:I`、`source_inventory_version:V`、`source_claim_inventory_hash:H`、`source_inventory_attestation_id:I`、`target_claim_inventory_id:I`、`target_inventory_version:V`、`target_claim_inventory_hash:H`、`target_inventory_attestation_id:I`、`source_claim_count:V`、`target_claim_count:V`、`scope_manifest_hash:H`、`scope_manifest_jcs_bytes:J`、`created_by:I`、`created_at:T`。
- PK `scope_version_id`。 UK `relation_id,scope_version`、`relation_id,scope_version_id,scope_version`、`relation_id,scope_version_id,scope_manifest_hash`、`scope_version_id,source_claim_inventory_id,target_claim_inventory_id`。 索引 `source_claim_inventory_id,relation_id`、`target_claim_inventory_id,relation_id`。
- FK（RESTRICT） `relation_id` → `document_relation(relation_id)`、`source_claim_inventory_id,source_inventory_version,source_claim_inventory_hash,source_inventory_attestation_id` → `claim_inventory_attestation(inventory_id,inventory_version,inventory_manifest_hash,attestation_id)`、`target_claim_inventory_id,target_inventory_version,target_claim_inventory_hash,target_inventory_attestation_id` → `claim_inventory_attestation(inventory_id,inventory_version,inventory_manifest_hash,attestation_id)`、`created_by` → `experiment_principal(principal_id)`。
- CHECK `schema_version='amendment-scope-manifest-jcs-v2'`；`scope_version <= 9007199254740991`；`scope_version>0`；`source_inventory_version <= 9007199254740991`；`target_inventory_version <= 9007199254740991`；`source_claim_count <= 9007199254740991`；`target_claim_count <= 9007199254740991`。
- 维护及验证 scope_version_id PK，relation/version UK，两侧 Inventory/Attestation 完整身份与 hash，状态由独立事件投影。

#### 30. `amendment_scope_entry` · AmendmentScope.entries
API 20,21，依据 T4 §6.2。
- 列 `scope_entry_id:I`、`scope_version_id:I`、`relation_id:I`、`disposition:S`、`source_inventory_id:I?`、`source_document_version_id:I?`、`source_section_version_id:I?`、`source_claim_key:I?`、`source_claim_text_sha256:H?`、`target_inventory_id:I?`、`target_document_version_id:I?`、`target_section_version_id:I?`、`target_claim_key:I?`、`target_claim_text_sha256:H?`、`reason_code:S?`、`validation_status:S`。
- PK `scope_entry_id`。 UK `scope_version_id,source_inventory_id,source_section_version_id,source_claim_key`、`scope_version_id,target_inventory_id,target_section_version_id,target_claim_key`。
- FK（RESTRICT） `scope_version_id` → `amendment_scope(scope_version_id)`、`source_inventory_id,source_section_version_id,source_claim_key,source_claim_text_sha256,source_document_version_id` → `claim_inventory_claim(inventory_id,section_version_id,claim_key,claim_text_sha256,document_version_id)`、`target_inventory_id,target_section_version_id,target_claim_key,target_claim_text_sha256,target_document_version_id` → `claim_inventory_claim(inventory_id,section_version_id,claim_key,claim_text_sha256,document_version_id)`。
- CHECK `disposition IN ('mapped','carried_forward','unchanged','removed','added')`；`((disposition='added') AND source_inventory_id IS NULL AND source_document_version_id IS NULL AND source_section_version_id IS NULL AND source_claim_key IS NULL AND source_claim_text_sha256 IS NULL) OR ((disposition<>'added') AND source_inventory_id IS NOT NULL AND source_document_version_id IS NOT NULL AND source_section_version_id IS NOT NULL AND source_claim_key IS NOT NULL AND source_claim_text_sha256 IS NOT NULL)`；`(disposition IN ('unchanged','removed') AND target_inventory_id IS NULL AND target_document_version_id IS NULL AND target_section_version_id IS NULL AND target_claim_key IS NULL AND target_claim_text_sha256 IS NULL) OR (disposition IN ('mapped','carried_forward','added') AND target_inventory_id IS NOT NULL AND target_document_version_id IS NOT NULL AND target_section_version_id IS NOT NULL AND target_claim_key IS NOT NULL AND target_claim_text_sha256 IS NOT NULL)`；`disposition<>'carried_forward' OR source_claim_text_sha256=target_claim_text_sha256`。
- 维护及验证每侧的五列 FK 强制 Claim 的 Inventory、SectionVersion、Claim key、文本 hash 与 DocumentVersion 一致。原 disposition、成组 NULL 和每侧唯一性保持。缺省侧五列全 NULL 才允许跳过 FK，存在侧五列必须全非空。API-20 写入、API-21 核验时，在原有冻结闭包中用 Scope 根及 Relation 核对 `relation_id`、各侧 Inventory/Attestation 与来源/目标 DV，校验两侧覆盖、hash、偏移和证据；FK 不校验某个合法 Claim 是否属于**该 Scope 的指定侧**。
- 断言：完整 mapped 且两侧各五列匹配对应 Claim 时通过 FK；固定 source 前四列只换其 DV 必须被 source FK 拒绝；固定 target 前四列只换其 DV 必须被 target FK 拒绝。若五列一起改成其他合法 Claim，但其 Inventory/DV 与 Scope 根/关系不符，由事务检查拒绝。半空身份在行内拒绝。

#### 31. `amendment_scope_evidence_ref` · AmendmentScope evidence_anchor_refs
API 20,21，依据 T4 §6.3。
- 列 `scope_entry_id:I`、`evidence_id:I`。
- PK `scope_entry_id,evidence_id`。
- FK（RESTRICT） `scope_entry_id` → `amendment_scope_entry(scope_entry_id)`、`evidence_id` → `evidence_anchor(evidence_id)`。
- 维护及验证 entry/evidence PK 双 FK，重复拒绝，证据范围同侧检查，规范排序。

#### 32. `scope_review_event` · ScopeReviewEvent
API 21，依据 A7 §§6,14。
- 列 `scope_review_event_id:I`、`relation_id:I`、`scope_version_id:I`、`reviewer_principal_id:I`、`reviewed_at:T`、`source_claim_inventory_hash:H`、`target_claim_inventory_hash:H`、`source_inventory_attestation_id:I`、`target_inventory_attestation_id:I`、`scope_manifest_hash:H`、`decision:S`、`review_note_hash:H`。
- PK `scope_review_event_id`。 UK `scope_version_id`、`relation_id,scope_version_id,scope_review_event_id`。
- FK（RESTRICT） `relation_id,scope_version_id,scope_manifest_hash` → `amendment_scope(relation_id,scope_version_id,scope_manifest_hash)`、`reviewer_principal_id` → `experiment_principal(principal_id)`。
- CHECK `decision IN ('approved','rejected')`。
- 维护及验证 review_event PK，scope_version_id UK，同 Relation/Scope FK，actor/时间/hashes/ids，不可变。

#### 33. `wiki_page` · WikiPage / topic metadata
API 04,06,08，依据 T7 §1.4。
- 列 `wiki_page_id:I`、`topic_key:K`、`title:X`、`access_scope_id:I`、`lifecycle_status:S`。
- PK `wiki_page_id`。 UK `topic_key`、`wiki_page_id,topic_key`。
- FK（RESTRICT） `topic_key` → `topic_generation(topic_key)`、`access_scope_id` → `access_scope(access_scope_id)`。
- CHECK `CHAR_LENGTH(topic_key) BETWEEN 1 AND 64`。
- 维护及验证 page PK、topic UK，与 Build 同 topic；scope 显示快照不独立授权。

#### 34. `wiki_build` · WikiBuild
API 04–07，依据 A2 §API-07,T7 §1.4。
- 列 `build_id:I`、`wiki_page_id:I`、`topic_key:K`、`captured_source_epoch:V`、`expected_publication_generation:V`、`expected_active_build_id:I?`、`schema_version:S`、`prompt_version:S?`、`model_ref:I?`、`as_of:T`、`build_source_snapshot_hash:H`、`policy_version:V`、`policy_hash:H`、`source_acl_snapshot_hashes_jcs:J`、`final_access_scope_snapshot_jcs:J`、`principal_mapping_version:V`、`artifact_ref:X?`、`output_hash:H?`、`candidate_index_generation_id:I?`、`candidate_index_hash:H?`、`current_validation_event_id:I?`、`current_review_event_id:I?`、`workflow_status:S`、`created_by:I`、`created_at:T`。
- PK `build_id`。 UK `build_id,topic_key`、`build_id,output_hash,build_source_snapshot_hash`、`build_id,topic_key,build_source_snapshot_hash`。 索引 `topic_key,workflow_status,created_at`。
- FK（RESTRICT） `wiki_page_id,topic_key` → `wiki_page(wiki_page_id,topic_key)`、`topic_key` → `topic_generation(topic_key)`、`created_by` → `experiment_principal(principal_id)`、`model_ref` → `model_artifact(model_ref)`、`build_id,output_hash,build_source_snapshot_hash,current_validation_event_id` → `wiki_build_validation_event(build_id,output_hash,build_source_snapshot_hash,validation_event_id)`、`build_id,output_hash,current_validation_event_id,current_review_event_id` → `wiki_build_review_event(build_id,output_hash,validation_event_id,review_event_id)`、`candidate_index_generation_id,topic_key,build_id,candidate_index_hash` → `search_index_generation(index_generation_id,topic_key,build_id,index_content_hash)`。
- CHECK `workflow_status IN ('building','validated','pending_review','ready','active','failed','rejected','stale')`；`(artifact_ref IS NULL) = (output_hash IS NULL)`；`(candidate_index_generation_id IS NULL) = (candidate_index_hash IS NULL)`；`current_validation_event_id IS NULL OR output_hash IS NOT NULL`；`current_review_event_id IS NULL OR current_validation_event_id IS NOT NULL`；`CHAR_LENGTH(topic_key) BETWEEN 1 AND 64`；`captured_source_epoch <= 9007199254740991`；`expected_publication_generation <= 9007199254740991`；`policy_version <= 9007199254740991`；`policy_version>0`；`principal_mapping_version <= 9007199254740991`；`principal_mapping_version>0`。
- 维护及验证 build_id PK、build/topic UK；校验/审核事件 FK、候选 hash、E/N/B 与 index 绑定，内容不可变。

#### 35. `build_source_snapshot` · BuildSourceSnapshot v3 根
API 04,07，依据 T7 §1.10。
- 列 `build_id:I`、`schema_version:S`、`topic_key:K`、`topic_mapping_version:V`、`topic_mapping_hash:H`、`build_source_snapshot_hash:H`、`manifest_jcs_bytes:J`、`created_at:T`。
- PK `build_id`。 UK `build_id,topic_key`、`build_id,build_source_snapshot_hash`。 索引 `topic_key,build_id`。
- FK（RESTRICT） `build_id,topic_key,build_source_snapshot_hash` → `wiki_build(build_id,topic_key,build_source_snapshot_hash)`、`topic_key,topic_mapping_version,topic_mapping_hash` → `topic_mapping_manifest_snapshot(topic_key,topic_mapping_version,topic_mapping_hash)`。
- CHECK `schema_version='build-source-snapshot-jcs-v3'`；`CHAR_LENGTH(topic_key) BETWEEN 1 AND 64`；`topic_mapping_version <= 9007199254740991`。
- 维护及验证 build_id PK、同 topic 完整 FK，topic/version/hash 历史绑定，topic/build 索引、根 bytes，历史只读。

#### 36. `build_source_snapshot_entry` · BuildSourceSnapshot.sources
API 04,07，依据 T7 §1.10。
- 列 `build_id:I`、`topic_key:K`、`mapping_id:I`、`mapping_version:V`、`source_entry_key:I`、`logical_document_id:I`、`document_version_id:I`、`raw_bytes_sha256:H`、`canonical_text_sha256:H`、`normalization_version:S`、`captured_source_epoch:V`、`access_scope_id:I`、`policy_version:V`、`policy_hash:H`、`acl_hash:H`、`published_at:T`、`effective_from:T`、`valid_until_exclusive:T?`、`withdrawal_event_at:T?`、`relation_scope_refs_jcs:J`、`snapshot_entry_hash:H`。
- PK `build_id,mapping_id`。 UK `build_id,document_version_id`。 索引 `logical_document_id,build_id`。
- FK（RESTRICT） `build_id,topic_key` → `build_source_snapshot(build_id,topic_key)`、`mapping_id,mapping_version,topic_key,logical_document_id,document_version_id` → `source_topic_mapping_version(mapping_id,mapping_version,topic_key,logical_document_id,document_version_id)`、`access_scope_id` → `access_scope(access_scope_id)`。
- CHECK `source_entry_key=mapping_id`；`withdrawal_event_at IS NULL`；`valid_until_exclusive IS NULL OR valid_until_exclusive>effective_from`；`CHAR_LENGTH(topic_key) BETWEEN 1 AND 64`；`mapping_version <= 9007199254740991`；`mapping_version>0`；`captured_source_epoch <= 9007199254740991`；`policy_version <= 9007199254740991`；`policy_version>0`。
- 维护及验证 build/mapping PK、build/document_version UK，历史成员 FK 与复制值校验，doc/build 反查；19 字段。

#### 37. `build_source_ref` · BuildSourceRef（派生反向索引）
API 04,07，依据 L7 §7。
- 列 `build_id:I`、`mapping_id:I`、`mapping_version:V`、`source_entry_key:I`、`logical_document_id:I`、`document_version_id:I`、`topic_key:K`、`index_state:S`。
- PK `build_id,mapping_id`。 索引 `logical_document_id,topic_key,build_id`、`topic_key,build_id`。
- FK（RESTRICT） `build_id,mapping_id` → `build_source_snapshot_entry(build_id,mapping_id)`。
- CHECK `source_entry_key=mapping_id`；`index_state IN ('derived','retired')`；`mapping_version <= 9007199254740991`；`mapping_version>0`；`CHAR_LENGTH(topic_key) BETWEEN 1 AND 64`。
- 维护及验证 build/mapping PK 同 Entry FK，复制元组和索引双向核验，仅派生。

#### 38. `wiki_contribution` · WikiContribution
API 07,09,10，依据 T2 §4,T7 §1.4。
- 列 `contribution_id:I`、`build_id:I`、`document_version_id:I`、`logical_document_id:I`、`topic_key:K`、`publication_generation:V`、`source_section_version_id:I`、`evidence_id:I`、`claim_key:I?`、`contribution_type:S`、`status:S`、`relation_scope_refs_jcs:J`。
- PK `contribution_id`。 UK `contribution_id,build_id,publication_generation`。 索引 `build_id`、`document_version_id`。
- FK（RESTRICT） `build_id,topic_key` → `wiki_build(build_id,topic_key)`、`logical_document_id,document_version_id` → `document_version(logical_document_id,document_version_id)`、`document_version_id,source_section_version_id,evidence_id` → `evidence_anchor(document_version_id,section_version_id,evidence_id)`。
- CHECK `CHAR_LENGTH(topic_key) BETWEEN 1 AND 64`；`publication_generation <= 9007199254740991`；`publication_generation>0`。
- 维护及验证 contribution PK，build/section/evidence 同版归属、发布 generation 与不可变发布输出绑定。

#### 39. `topic_generation` · TopicGeneration
API 03,07,08,16,19–21，依据 A2 §API-07。
- 列 `topic_key:K`、`source_epoch:V=0`、`publication_generation:V=0`、`active_build_id:I?`、`active_index_generation_id:I?`、`availability_state:S='unavailable'`、`updated_at:T`、`invalid_reason:N?`。
- PK `topic_key`。 索引 `availability_state,topic_key`。
- FK（RESTRICT） `active_build_id,topic_key` → `wiki_build(build_id,topic_key)`、`active_index_generation_id,topic_key,active_build_id,source_epoch,publication_generation` → `search_index_generation(index_generation_id,topic_key,build_id,source_epoch,target_publication_generation)`。
- CHECK `availability_state IN ('available','unavailable','rebuilding')`；`(active_build_id IS NULL) = (active_index_generation_id IS NULL)`；`(availability_state='available') = (active_build_id IS NOT NULL)`；`CHAR_LENGTH(topic_key) BETWEEN 1 AND 64`；`source_epoch <= 9007199254740991`；`publication_generation <= 9007199254740991`。
- 维护及验证 topic PK，E/N VER、双 active 指针、availability、时间与失效原因；§5.1。

#### 40. `search_index_generation` · SearchIndexGeneration
API 04,07,08，依据 T2 §3。
- 列 `index_generation_id:I`、`topic_key:K`、`build_id:I`、`expected_publication_generation:V`、`target_publication_generation:V`、`source_epoch:V`、`expected_active_build_id:I?`、`index_content_hash:H`、`index_type:S`、`model_ref:I?`、`analyzer_ref:I?`、`status:S`、`artifact_ref:X`、`created_at:T`。
- PK `index_generation_id`。 UK `topic_key,build_id,target_publication_generation,index_type`、`index_generation_id,topic_key,build_id,source_epoch,target_publication_generation`、`index_generation_id,topic_key,build_id,index_content_hash`。 索引 `topic_key,status,target_publication_generation`。
- FK（RESTRICT） `build_id,topic_key` → `wiki_build(build_id,topic_key)`、`model_ref` → `model_artifact(model_ref)`。
- CHECK `target_publication_generation=expected_publication_generation+1`；`status IN ('building','ready','failed','stale','orphan')`；`CHAR_LENGTH(topic_key) BETWEEN 1 AND 64`；`expected_publication_generation <= 9007199254740991`；`target_publication_generation <= 9007199254740991`；`source_epoch <= 9007199254740991`。
- 维护及验证 index PK、topic/build/N/index_type UK，候选 N+1 和 ready/hash、复合 active 父键，产物引用。

#### 41. `chunk_record` · ChunkRecord
API 08,12，依据 L0 §§2–4。
- 列 `chunk_id:I`、`source_type:S`、`source_version_ref:I`、`document_version_id:I?`、`wiki_build_id:I?`、`section_version_id:I?`、`start_cp:V`、`end_cp:V`、`canonical_text_sha256:H`、`chunker_version:S`、`token_count:V`、`chunk_content_hash:H`。
- PK `chunk_id`。 索引 `document_version_id,section_version_id,start_cp`、`wiki_build_id,chunker_version`。
- FK（RESTRICT） `document_version_id` → `document_version(document_version_id)`、`wiki_build_id` → `wiki_build(build_id)`、`document_version_id,section_version_id` → `section_version(document_version_id,section_version_id)`。
- CHECK `(source_type='raw' AND document_version_id IS NOT NULL AND wiki_build_id IS NULL AND section_version_id IS NOT NULL AND source_version_ref=document_version_id) OR (source_type='wiki' AND wiki_build_id IS NOT NULL AND document_version_id IS NULL AND section_version_id IS NULL AND source_version_ref=wiki_build_id)`；`start_cp <= 9007199254740991`；`end_cp <= 9007199254740991`；`token_count <= 9007199254740991`；`start_cp < end_cp`。
- 维护及验证 chunk PK，Raw/Wiki owner 外键互斥，section/偏移/内容 hash、token_count、chunker，来源查索引。

#### 42. `model_artifact` · ModelArtifact
API 08,11，依据 L0 §4。
- 列 `model_ref:I`、`provider:N`、`model_name:N`、`digest:H`、`weights_digest:H?`、`quantization:S?`、`dimension:V`、`tokenizer:N`、`query_prefix:M`、`document_prefix:M`、`pooling:S`、`normalization:S`。
- PK `model_ref`。 UK `digest`。
- CHECK `dimension <= 9007199254740991`；`dimension>0`。
- 维护及验证 model_ref PK，完整运行 digest 与参数身份，单权重摘要不足，tokenizer/pooling/prefix。

#### 43. `embedding_record` · EmbeddingRecord
API 08，依据 L0 §4。
- 列 `embedding_id:I`、`chunk_id:I`、`model_ref:I`、`dimension:V`、`vector_format:S`、`normalization:S`、`vector_bytes:Z`、`content_hash:H`、`vector_sha256:H`。
- PK `embedding_id`。 UK `model_ref,chunk_id`。 索引 `chunk_id`。
- FK（RESTRICT） `chunk_id` → `chunk_record(chunk_id)`、`model_ref` → `model_artifact(model_ref)`。
- CHECK `dimension <= 9007199254740991`；`dimension>0`。
- 维护及验证 embedding PK、(model_ref,chunk_id) UK 及双 FK，格式/维度/归一化/bytes/hash；反序索引按查询决定。

#### 44. `experiment_config_version` · ExperimentConfigVersion
API 08,11,12，依据 L2 §4。
- 列 `config_version_id:I`、`config_key:I`、`version:V`、`experiment_as_of:T`、`config_hash:H`、`config_jcs_bytes:J`、`created_at:T`。
- PK `config_version_id`。 UK `config_key,version`。
- CHECK `version <= 9007199254740991`；`version>0`。
- 维护及验证 config_version PK 与 key/version UK，固定 as_of/Top-K/hash/bytes，不可变。

#### 45. `approved_scenario` · ApprovedScenarioVersion
API 17，依据 A4 §6。
- 列 `scenario_version_id:I`、`scenario_id:I`、`version:V`、`approved_by:I`、`approved_at:T`、`as_of:T`、`purpose:X`、`allowed_evaluator_ids_jcs:J`、`config_version_id:I`、`config_hash:H`。
- PK `scenario_version_id`。 UK `scenario_id,version`。
- FK（RESTRICT） `approved_by` → `experiment_principal(principal_id)`、`config_version_id` → `experiment_config_version(config_version_id)`。
- CHECK `version <= 9007199254740991`；`version>0`。
- 维护及验证 scenario_version PK+scenario/version UK，批准状态/time/evaluator/config FK 与 as_of，Vault 启用前完整。

#### 46. `approved_scenario_revocation_event` · ApprovedScenario revocation event（技术事件）
API 17，依据 L2 §4。
- 列 `revocation_event_id:I`、`scenario_version_id:I`、`revoked_by:I`、`revoked_at:T`、`reason_code:S`。
- PK `revocation_event_id`。 UK `scenario_version_id`。
- FK（RESTRICT） `scenario_version_id` → `approved_scenario(scenario_version_id)`、`revoked_by` → `experiment_principal(principal_id)`。
- 维护及验证 撤销事件 PK、scenario_version UK FK、actor/time/reason，锁下查 revoke 事实。

#### 47. `query_input_reference` · QueryInputReference
API 12,17，依据 L4 §6。
- 列 `query_input_ref_id:I`、`input_domain:S`、`dataset_release_id:I?`、`question_id:I?`、`question_version_id:I?`、`external_opaque_ref:X?`、`payload_sha256:H`、`query_canonicalization_version:S`、`access_policy_ref:I`、`created_at:T`。
- PK `query_input_ref_id`。
- FK（RESTRICT） `dataset_release_id` → `dataset_release(release_id)`。
- CHECK `query_canonicalization_version='exact-utf8-v1'`；`(input_domain='shared_development_dataset' AND dataset_release_id IS NOT NULL AND question_id IS NOT NULL AND question_version_id IS NOT NULL AND external_opaque_ref IS NULL) OR (input_domain='restricted_external_vault' AND dataset_release_id IS NULL AND question_id IS NULL AND question_version_id IS NULL AND external_opaque_ref IS NOT NULL)`。
- 维护及验证 ref PK，双域互斥、release/question/version 或 opaque ref，exact-utf8-v1、payload hash 与 policy。

#### 48. `experiment_run` · ExperimentRun
API 11,13，依据 A0 §§11–13。
- 列 `run_id:I`、`experiment_group:S`、`dataset_release_id:I`、`code_commit:G`、`config_version_id:I`、`config_hash:H`、`model_ref:I?`、`prompt_hash:H?`、`as_of:T`、`principal_id:I`、`principal_mapping_version:V`、`started_at:T`、`completed_at:T?`、`status:S`。
- PK `run_id`。 索引 `dataset_release_id,experiment_group,started_at`。
- FK（RESTRICT） `dataset_release_id` → `dataset_release(release_id)`、`config_version_id` → `experiment_config_version(config_version_id)`、`model_ref` → `model_artifact(model_ref)`、`principal_id` → `experiment_principal(principal_id)`。
- CHECK `principal_mapping_version <= 9007199254740991`；`principal_mapping_version>0`。
- 维护及验证 run PK，release/config/model/principal FK，commit/prompt hash、映射版本、开始结束、状态。

#### 49. `query_run` · QueryRun
API 08,10,12,13,17，依据 L4 §6。
- 列 `query_run_id:I`、`run_id:I`、`query_input_ref_id:I`、`config_version_id:I`、`scenario_version_id:I?`、`query_mode:S`、`as_of:T`、`as_of_source:S`、`principal_id:I`、`principal_mapping_version:V`、`generation_snapshots_jcs:J`、`final_revalidation_result:S?`、`final_revalidated_at:T?`、`result_class:S?`、`failure_code:S?`、`query_hash:H?`、`query_canonicalization_version:S`、`resolved_payload_sha256:H?`、`replayability:S`、`dereference_result:S?`、`dereferenced_at:T?`、`started_at:T`、`completed_at:T?`、`latency_ms:V?`、`input_tokens:V?`、`output_tokens:V?`、`cost_decimal:S?`、`output_opaque_ref:X?`。
- PK `query_run_id`。 索引 `run_id,started_at`、`query_input_ref_id`。
- FK（RESTRICT） `run_id` → `experiment_run(run_id)`、`query_input_ref_id` → `query_input_reference(query_input_ref_id)`、`config_version_id` → `experiment_config_version(config_version_id)`、`scenario_version_id` → `approved_scenario(scenario_version_id)`、`principal_id` → `experiment_principal(principal_id)`。
- CHECK `query_canonicalization_version='exact-utf8-v1'`；`(resolved_payload_sha256 IS NULL) = (query_hash IS NULL)`；`query_hash IS NULL OR query_hash=resolved_payload_sha256`；`replayability IN ('replayable','restricted','not_replayable','unavailable')`；`principal_mapping_version <= 9007199254740991`；`latency_ms <= 9007199254740991`；`input_tokens <= 9007199254740991`；`output_tokens <= 9007199254740991`；`principal_mapping_version>0`。
- 维护及验证 query PK，run/input/scenario/config FK，解引用全字段、hash、最终重验、latency，run/time 索引。

#### 50. `retrieval_candidate` · RetrievalCandidate
API 08,12，依据 L0 §4。
- 列 `candidate_id:I`、`query_run_id:I`、`chunk_id:I`、`rank:V`、`source_type:S`、`score:Q`、`generation:V?`、`selected:B=0`。
- PK `candidate_id`。 UK `query_run_id,rank`。 索引 `chunk_id`。
- FK（RESTRICT） `query_run_id` → `query_run(query_run_id)`、`chunk_id` → `chunk_record(chunk_id)`。
- CHECK `rank <= 9007199254740991`；`rank>0`；`generation <= 9007199254740991`；`selected IN (0,1)`。
- 维护及验证 candidate PK、query/rank UK，chunk FK，score 及最终序/代次，应用同分 tie-break。

#### 51. `evidence_use` · EvidenceUse
API 09,10,12，依据 L0 §2,T2 §2。
- 列 `evidence_use_id:I`、`query_run_id:I`、`evidence_id:I`、`wiki_evidence_id:I?`、`included_in_prompt:B=0`、`citation_emitted:B=0`、`validation_status:S`。
- PK `evidence_use_id`。 索引 `query_run_id,evidence_id`。
- FK（RESTRICT） `query_run_id` → `query_run(query_run_id)`、`evidence_id` → `evidence_anchor(evidence_id)`、`wiki_evidence_id` → `wiki_evidence_reference(wiki_evidence_id)`。
- CHECK `included_in_prompt IN (0,1)`；`citation_emitted IN (0,1)`。
- 维护及验证 use PK，query/evidence FK 与普通索引；多次使用允许，区分派生引用和最终校验。

#### 52. `idempotency_record` · IdempotencyRecord
API 全部写，依据 T7 §2。
- 列 `idempotency_record_id:I`、`principal_id:I`、`operation:O`、`idempotency_key:N`、`request_hash:H`、`status:S`、`current_attempt_id:I?`、`attempt_count:V=0`、`lease_expires_at:T?`、`result_ref:X?`、`failure_code:N?`、`created_at:T`、`updated_at:T`。
- PK `idempotency_record_id`。 UK `principal_id,operation,idempotency_key`。 索引 `status,lease_expires_at`。
- FK（RESTRICT） `principal_id` → `experiment_principal(principal_id)`、`idempotency_record_id,current_attempt_id` → `idempotency_attempt(idempotency_record_id,attempt_id)`。
- CHECK `status IN ('processing','succeeded','retryable_failure','terminal_failure')`；`(status='succeeded') = (result_ref IS NOT NULL)`；`(status IN ('retryable_failure','terminal_failure')) = (failure_code IS NOT NULL)`；`(status='processing') = (lease_expires_at IS NOT NULL)`；`(current_attempt_id IS NULL) = (attempt_count=0)`；`current_attempt_id IS NOT NULL OR status='processing'`；`attempt_count <= 9007199254740991`。
- 维护及验证 Record PK、scope UK、current Attempt 复合 FK，request_hash、租约、状态/结果/计数，§6 fence。

#### 53. `idempotency_attempt` · IdempotencyAttempt
API 全部写，依据 T7 §2。
- 列 `attempt_id:I`、`idempotency_record_id:I`、`attempt_status:S`、`started_at:T`、`finished_at:T?`、`outcome_code:N?`、`outcome_audit_event_id:I?`、`replay_safe:B`、`current_processing_record_id:IP`。
- PK `attempt_id`。 UK `idempotency_record_id,attempt_id`、`current_processing_record_id`。
- FK（RESTRICT） `idempotency_record_id` → `idempotency_record(idempotency_record_id)`、`outcome_audit_event_id,idempotency_record_id,attempt_id` → `audit_event(event_id,outcome_record_id,outcome_attempt_id)`。
- CHECK `attempt_status IN ('processing','succeeded','retryable_failure','terminal_failure','abandoned')`；`(attempt_status='processing') = (finished_at IS NULL)`；`(attempt_status='processing') = (outcome_audit_event_id IS NULL)`；`(attempt_status='processing') = (outcome_code IS NULL)`；`finished_at IS NULL OR finished_at>=started_at`；`replay_safe IN (0,1)`。
- 维护及验证 Attempt PK、record/attempt UK，唯一 processing 生成列、outcome 父键，终态字段约束。

#### 54. `publication_event` · PublicationEvent
API 07，依据 T7 §1.6。
- 列 `publication_event_id:I`、`topic_key:K`、`prior_publication_generation:V`、`publication_generation:V`、`build_id:I`、`index_generation_id:I`、`source_epoch:V`、`actor_principal_id:I`、`request_id:I`、`occurred_at:T`、`result_hash:H`。
- PK `publication_event_id`。 UK `topic_key,publication_generation`。
- FK（RESTRICT） `build_id,topic_key` → `wiki_build(build_id,topic_key)`、`index_generation_id,topic_key,build_id,source_epoch,publication_generation` → `search_index_generation(index_generation_id,topic_key,build_id,source_epoch,target_publication_generation)`、`actor_principal_id` → `experiment_principal(principal_id)`。
- CHECK `CHAR_LENGTH(topic_key) BETWEEN 1 AND 64`；`prior_publication_generation <= 9007199254740991`；`publication_generation <= 9007199254740991`；`source_epoch <= 9007199254740991`；`publication_generation>0`。
- 维护及验证 event PK、topic/generation UK，build/index FK，旧/新 E/N、actor/time/hash，发布后不可变。

#### 55. `audit_event` · AuditEvent
API 全部写，依据 T7 §2。
- 列 `event_id:I`、`event_kind:S`、`actor_principal_id:I`、`action:S`、`target_type:S`、`target_id:I`、`request_id:I`、`before_hash:H?`、`after_hash:H?`、`result:S`、`reason_code:N?`、`occurred_at:T`、`trace_id:I`、`idempotency_record_id:I?`、`attempt_id:I?`、`outcome_record_id:IOR`、`outcome_attempt_id:IOA`。
- PK `event_id`。 UK `outcome_record_id,outcome_attempt_id`、`event_id,outcome_record_id,outcome_attempt_id`。 索引 `target_type,target_id,occurred_at`、`actor_principal_id,occurred_at`。
- FK（RESTRICT） `actor_principal_id` → `experiment_principal(principal_id)`、`idempotency_record_id,attempt_id` → `idempotency_attempt(idempotency_record_id,attempt_id)`。
- CHECK `(idempotency_record_id IS NULL) = (attempt_id IS NULL)`；`event_kind<>'attempt_outcome' OR (idempotency_record_id IS NOT NULL AND attempt_id IS NOT NULL)`。
- 维护及验证 audit PK，actor/target/time 索引；事件种类与 outcome 条件唯一，同 Attempt 归属，白名单。

#### 56. `transactional_outbox` · Transactional Outbox（技术支撑表）
API 有外发的写，依据 T7 §2.2。
- 列 `outbox_event_id:I`、`event_key:I`、`event_type:S`、`aggregate_ref:I`、`aggregate_generation:V?`、`payload_bytes:J`、`payload_hash:H`、`created_at:T`、`delivery_status:S='pending'`、`attempt_count:V=0`、`next_attempt_at:T`、`lease_expires_at:T?`、`lease_fence:V=0`、`delivered_at:T?`、`last_error_code:S?`。
- PK `outbox_event_id`。 UK `event_key`。 索引 `delivery_status,next_attempt_at`。
- CHECK `delivery_status IN ('pending','leased','delivered','dead_letter')`；`(delivery_status='leased') = (lease_expires_at IS NOT NULL)`；`(delivery_status='delivered') = (delivered_at IS NOT NULL)`；`aggregate_generation <= 9007199254740991`；`attempt_count <= 9007199254740991`；`lease_fence <= 9007199254740991`。
- 维护及验证 Outbox PK、event_key UK，delivery 状态/lease/fence/next_attempt，payload/hash 使用定型白名单。

#### 57. `release_version_member` · Release 成员
辅助表由对应父流程同一事务维护，除冻结例外均为不可变历史。
- 列 `release_id:I`、`document_version_id:I`。
- PK `release_id,document_version_id`。
- FK（RESTRICT） `release_id` → `dataset_release(release_id)`、`document_version_id` → `document_version(document_version_id)`。

#### 58. `source_topic_mapping_version` · 历史映射成员
辅助表由对应父流程同一事务维护，除冻结例外均为不可变历史。
- 列 `mapping_id:I`、`mapping_version:V`、`topic_key:K`、`logical_document_id:I`、`document_version_id:I`、`recorded_at:T`。
- PK `mapping_id,mapping_version`。 UK `mapping_id,mapping_version,topic_key,logical_document_id,document_version_id`。
- FK（RESTRICT） `topic_key,mapping_id` → `source_topic_mapping(topic_key,mapping_id)`、`logical_document_id,document_version_id` → `document_version(logical_document_id,document_version_id)`。
- CHECK `mapping_version <= 9007199254740991`；`mapping_version>0`；`CHAR_LENGTH(topic_key) BETWEEN 1 AND 64`。

#### 59. `build_snapshot_source_version` · 快照来源版本物化
辅助表由对应父流程同一事务维护，除冻结例外均为不可变历史。
- 列 `build_id:I`、`logical_document_id:I`、`source_mapping_version:V`、`source_mapping_hash:H`。
- PK `build_id,logical_document_id`。
- FK（RESTRICT） `build_id` → `build_source_snapshot(build_id)`、`logical_document_id,source_mapping_version,source_mapping_hash` → `source_mapping_manifest_snapshot(logical_document_id,source_mapping_version,source_mapping_hash)`。
- CHECK `source_mapping_version <= 9007199254740991`；`source_mapping_version>0`。

#### 60. `wiki_build_validation_event` · 候选校验事件
辅助表由对应父流程同一事务维护，除冻结例外均为不可变历史。
- 列 `validation_event_id:I`、`build_id:I`、`output_hash:H`、`validation_seq:V`、`build_source_snapshot_hash:H`、`result:S`、`result_hash:H`、`reason_code:N?`、`validator_principal_id:I`、`validated_at:T`。
- PK `validation_event_id`。 UK `build_id,output_hash,validation_event_id`、`build_id,validation_seq`、`build_id,output_hash,build_source_snapshot_hash,validation_event_id`。
- FK（RESTRICT） `build_id,output_hash,build_source_snapshot_hash` → `wiki_build(build_id,output_hash,build_source_snapshot_hash)`、`validator_principal_id` → `experiment_principal(principal_id)`、`build_id,build_source_snapshot_hash` → `build_source_snapshot(build_id,build_source_snapshot_hash)`。
- CHECK `result IN ('valid','invalid')`；`validation_seq <= 9007199254740991`；`validation_seq>0`。

#### 61. `wiki_build_review_event` · 候选审核事件
辅助表由对应父流程同一事务维护，除冻结例外均为不可变历史。
- 列 `review_event_id:I`、`build_id:I`、`output_hash:H`、`validation_event_id:I`、`reviewer_principal_id:I`、`decision:S`、`review_note_hash:H`、`reviewed_at:T`。
- PK `review_event_id`。 UK `build_id,output_hash,validation_event_id,review_event_id`、`validation_event_id`。
- FK（RESTRICT） `build_id,output_hash,validation_event_id` → `wiki_build_validation_event(build_id,output_hash,validation_event_id)`、`reviewer_principal_id` → `experiment_principal(principal_id)`。
- CHECK `decision IN ('approved','rejected')`。

#### 62. `wiki_evidence_reference` · Wiki 派生证据身份
辅助表由对应父流程同一事务维护，除冻结例外均为不可变历史。
- 列 `wiki_evidence_id:I`、`contribution_id:I`、`build_id:I`、`publication_generation:V`。
- PK `wiki_evidence_id`。 UK `contribution_id,build_id,publication_generation`。
- FK（RESTRICT） `contribution_id,build_id,publication_generation` → `wiki_contribution(contribution_id,build_id,publication_generation)`。
- CHECK `publication_generation <= 9007199254740991`；`publication_generation>0`。

#### 63. `raw_lifecycle_event` · Raw 生命周期不可变事件
辅助表由对应父流程同一事务维护，除冻结例外均为不可变历史。
- 列 `event_id:I`、`document_version_id:I`、`lifecycle_revision:V`、`event_kind:S`、`actor_principal_id:I`、`review_id:I?`、`raw_bytes_sha256:H`、`canonical_text_sha256:H`、`normalization_version:S`、`occurred_at:T`、`audit_event_id:I`。
- PK `event_id`。 UK `document_version_id,lifecycle_revision`。
- FK（RESTRICT） `document_version_id,canonical_text_sha256,normalization_version` → `document_version(document_version_id,canonical_text_sha256,normalization_version)`、`document_version_id,review_id` → `document_review(document_version_id,review_id)`、`actor_principal_id` → `experiment_principal(principal_id)`、`audit_event_id` → `audit_event(event_id)`。
- CHECK `event_kind IN ('published','withdrawn')`；`event_kind<>'published' OR review_id IS NOT NULL`；`lifecycle_revision <= 9007199254740991`；`lifecycle_revision>0`。

### 3.3 版本、代次及 Epoch 约束（R4）

下表覆盖目录中数值版本、代次、Epoch、修订号及版本分配序号。各列仍适用 §3.1 的安全整数上界。业务版本从 1 分配。计数头、捕获值、期望值和事件历史引用按各自语义判断 0。版本标签（包括 schema、normalization、prompt、tokenizer 与 canonicalization）属于字符串标识。含 version/generation 的 ID 列是稳定引用，按 FK 和 NULL 规则解释。

| 物理字段 | 允许 0 | 约束实现 | 依据 |
|---|---|---|---|
| `logical_document.source_mapping_version` | 否 | `CHECK (source_mapping_version>0)` | §2.3；SourceMapping 根从 1，实际投影变化递增 |
| `document_version.lifecycle_revision` | 否 | `CHECK (lifecycle_revision>0)` | §4.1、§5，Raw 生命周期修订序号 |
| `document_version.inventory_sequence` | 是 | 默认 0；API-18 在锁内校验期望序号后递增 | T7 §4.1、A7 §§12–13 |
| `document_version.current_inventory_version` | 仅无当前 Inventory | CHECK 与 NULL 头成组；非空头正值且不超过分配序号 | T7 §4.1 |
| `document_relation.current_scope_version` | 仅尚无 Scope | 默认 0；CHECK 与 ID/hash 同行约束，失效保留正值 | T7 §§4.2、6.5，§2.2 |
| `document_review.review_seq` | 否 | `CHECK (review_seq>0)` | §4.1，DocumentReview 事件正序号 |
| `access_scope.policy_version` | 否 | `CHECK (policy_version>0)` | §4.1，已分配 Policy/ACL/Binding 正版本 |
| `access_scope_binding.binding_version` | 否 | `CHECK (binding_version>0)` | §4.1，已分配 Policy/ACL/Binding 正版本 |
| `acl_version.acl_version` | 否 | `CHECK (acl_version>0)` | §4.1，已分配 Policy/ACL/Binding 正版本 |
| `acl_version.policy_version` | 否 | `CHECK (policy_version>0)` | §4.1，已分配 Policy/ACL/Binding 正版本 |
| `policy_guard.policy_version` | 否 | `CHECK (policy_version>0)` | §4.1，已分配 Policy/ACL/Binding 正版本 |
| `policy_version.policy_version` | 否 | `CHECK (policy_version>0)` | §4.1，已分配 Policy/ACL/Binding 正版本 |
| `policy_definition.policy_version` | 否 | `CHECK (policy_version>0)` | §4.1，已分配 Policy/ACL/Binding 正版本 |
| `policy_binding.policy_version` | 否 | `CHECK (policy_version>0)` | §4.1，已分配 Policy/ACL/Binding 正版本 |
| `principal_mapping_guard.mapping_version` | 否 | `CHECK (mapping_version>0)` | §4.1 PrincipalMapping 权威正版本（候选物理表示） |
| `principal_mapping_domain.mapping_version` | 否 | `CHECK (mapping_version>0)` | §4.1 PrincipalMapping 权威正版本（候选物理表示） |
| `principal_mapping_dependency.mapping_version` | 否 | `CHECK (mapping_version>0)` | §4.1 PrincipalMapping 权威正版本（候选物理表示） |
| `source_mapping_manifest_snapshot.source_mapping_version` | 否 | `CHECK (source_mapping_version>0)` | §2.3；SourceMapping 根从 1，实际投影变化递增 |
| `topic_mapping_manifest.topic_mapping_version` | 是 | 初始空根默认 0；实际改变规范数组时递增 | §2.3 物理初值，T7 §1.10 输入门禁 |
| `source_topic_mapping.mapping_version` | 否 | `CHECK (mapping_version>0)` | §2.3，SourceTopicMapping 成员历史正版本 |
| `topic_mapping_manifest_snapshot.topic_mapping_version` | 是 | 允许初始空根的不可变历史行；锁内验证该历史元组 | §2.3 同一根的历史投影 |
| `claim_inventory.inventory_version` | 否 | `CHECK (inventory_version>0)` | T7 §4，Inventory/审核/Scope 已分配版本 |
| `claim_inventory.attestation_version` | 仅无当前 Attestation | CHECK 与 NULL 头成组，非空头正值 | T7 §4.1 |
| `claim_inventory_attestation.inventory_version` | 否 | `CHECK (inventory_version>0)` | T7 §4，Inventory/审核/Scope 已分配版本 |
| `claim_inventory_attestation.attestation_version` | 否 | `CHECK (attestation_version>0)` | T7 §4，Inventory/审核/Scope 已分配版本 |
| `amendment_scope.scope_version` | 否 | `CHECK (scope_version>0)` | T7 §4，Inventory/审核/Scope 已分配版本 |
| `amendment_scope.source_inventory_version` | 否 | 非空 FK 继承表 28 的正版本 CHECK | T7 §4.2，两侧审核身份 |
| `amendment_scope.target_inventory_version` | 否 | 非空 FK 继承表 28 的正版本 CHECK | T7 §4.2，两侧审核身份 |
| `wiki_build.captured_source_epoch` | 是 | 受锁读取得 E；允许初始计数器 | T2 §3、A2 API-07 |
| `wiki_build.expected_publication_generation` | 是 | 受锁读取得 N；首发的期望值可为 0 | T2 §3、A2 API-07 |
| `wiki_build.policy_version` | 否 | `CHECK (policy_version>0)` | §4.1，已分配 Policy/ACL/Binding 正版本 |
| `wiki_build.principal_mapping_version` | 否 | `CHECK (principal_mapping_version>0)` | §4.1 PrincipalMapping 权威正版本（候选物理表示） |
| `build_source_snapshot.topic_mapping_version` | 列允许；空映射不可建 Build | FK 精确引用 Mapping 历史；API-04 仍拒绝空来源 | §2.3、T7 §1.10 |
| `build_source_snapshot_entry.mapping_version` | 否 | `CHECK (mapping_version>0)` | §2.3，SourceTopicMapping 成员历史正版本 |
| `build_source_snapshot_entry.captured_source_epoch` | 是 | 保存来源捕获值；根字节与物化列锁内一致 | §2.3，T7 Snapshot v3 |
| `build_source_snapshot_entry.policy_version` | 否 | `CHECK (policy_version>0)` | §4.1，已分配 Policy/ACL/Binding 正版本 |
| `build_source_ref.mapping_version` | 否 | `CHECK (mapping_version>0)` | §2.3，SourceTopicMapping 成员历史正版本 |
| `wiki_contribution.publication_generation` | 否 | `CHECK (publication_generation>0)` | T2 §3、L7 §1.4，已发布输出绑定 N+1 |
| `topic_generation.source_epoch` | 是 | 默认 0；失效时随权威输入变化推进 | T2 §3，§5 |
| `topic_generation.publication_generation` | 是 | 默认 0；active 五列 FK 绑定索引的正目标代次；成功发布推进 N+1 | T2 §3，§5 |
| `search_index_generation.expected_publication_generation` | 是 | 候选期望 N；首发前可为 0 | T2 §3、A2 API-07 |
| `search_index_generation.target_publication_generation` | 否 | CHECK target = expected + 1；expected 为非负 | T2 §3、A2 API-07 |
| `search_index_generation.source_epoch` | 是 | 绑定候选捕获的 E；初值可为 0 | T2 §3、A2 API-07 |
| `experiment_config_version.version` | 否 | `CHECK (version>0)` | §3.1 候选业务版本，从 1 分配 |
| `approved_scenario.version` | 否 | `CHECK (version>0)` | §3.1 候选业务版本，从 1 分配 |
| `experiment_run.principal_mapping_version` | 否 | `CHECK (principal_mapping_version>0)` | §4.1 PrincipalMapping 权威正版本（候选物理表示） |
| `query_run.principal_mapping_version` | 否 | `CHECK (principal_mapping_version>0)` | §4.1 PrincipalMapping 权威正版本（候选物理表示） |
| `retrieval_candidate.generation` | 按来源可为 0 或 NULL | 可空观测值；若属于已发布 Wiki，服务时另验正的 active publication generation | L0 §4 与 §4.2 权威门禁 |
| `publication_event.prior_publication_generation` | 是 | 事件旧 N 与发布 CAS 同事务；首发旧值 0 | T2 §3、A2 API-07 |
| `publication_event.publication_generation` | 否 | `CHECK (publication_generation>0)` | T2 §3、L7 §1.4，已发布输出绑定 N+1 |
| `publication_event.source_epoch` | 是 | 只复用发布时的 E；FK 匹配候选索引 | T2 §3、A2 API-07 |
| `transactional_outbox.aggregate_generation` | 按事件可为 0 或 NULL | 随聚合/事件类型校验；允许记录合法初值或无代次 | §3.2 表 56 候选 Outbox 元数据 |
| `source_topic_mapping_version.mapping_version` | 否 | `CHECK (mapping_version>0)` | §2.3，SourceTopicMapping 成员历史正版本 |
| `build_snapshot_source_version.source_mapping_version` | 否 | `CHECK (source_mapping_version>0)` | §2.3；SourceMapping 根从 1，实际投影变化递增 |
| `wiki_build_validation_event.validation_seq` | 否 | `CHECK (validation_seq>0)` | §4.2，Build 锁内分配事件正序号 |
| `wiki_evidence_reference.publication_generation` | 否 | `CHECK (publication_generation>0)` | T2 §3、L7 §1.4，已发布输出绑定 N+1 |
| `raw_lifecycle_event.lifecycle_revision` | 否 | `CHECK (lifecycle_revision>0)` | §4.1、§5，Raw 生命周期修订序号 |

请求中的 expected_inventory_sequence、expected_current_inventory_version、expected_scope_version 可携带相应的 0 初值，expected_publication_generation 可为首发前的 0。均在冻结锁闭包内与当前值精确比较，版本或目标发布代次的正值由成功写入时分配。正值字段验证 0 拒绝、1 可进入后续校验。空 Topic 双头带 E/N=0、首发候选 expected=0 且 target=1 应通过形状检查；target=0、已发布 Contribution/事件/证据的代次 0 应失败。

## 4. 权威关系和 API 依赖

### 4.1 Raw 和权限权威链（A/B）

Release 写不可变 release_version_member(release_id,document_version_id) FK/PK，允许同一不可变 DV 被多个快照引用，按 doc 命名空间与 stable_doc_key 唯一。DV 内容、normalization、原始及规范化双摘要仅新版本写；生命周期 revision 单调，API-03/15/16 expectedVersion 比对 revision，成功恰一行。DocumentReview 以 review_seq 和 (DV,review_id) 确定选中事件，校验双 hash 和 normalization。Raw 发布/撤回各保留不可变事件与同版 hash，审核与发布均须不同于 creator，同一非 creator 可任两者。DocumentRelation 对 supersedes/amends 强制有效时点与证据、端点/anchor/原文归属，禁止自环；事务锁闭包后重验全相关图，禁止环和竞争，不推断替代。

当前授权只有一条 join：服务端启用 Principal/域映射 → 活动 AccessScopeBinding 与相配 PolicyBinding → 同域 Scope、ACLVersion、PolicyVersion/Definition 以及各 Guard 的当前 version/hash，读取 binding 与 policy 的同域唯一有效身份并验证 ACL hash。DV.access_scope_id 若保留只作经核验的绑定引用或历史快照，不能单列授予权限。Policy/Principal 域从稳定根开始 S/X 保护。角色允许项内部 OR、部门内部 OR，两维 AND，空集合 DENY，显式 UNRESTRICTED 才不限制。metadata/body 分开，admin 无自动正文权。membership/域/Principal enabled 的变化同事务提升 mapping，正向依赖与域反向枚举校验完全相等，跨域锁旧与新。策略撤销同事务更新 ACL/策略绑定、相关 SourceManifest 与全部 TopicGeneration。角色具体名单留 WP-04。

### 4.2 Wiki 产物、审核、索引证据（A/B）

候选 artifact_ref/output_hash 在 Build 事务内从 NULL 一次性写定，随后不可替换；替换需要新 Build。API-04 同事务写 Build、不可变 Snapshot 根及物化成员。API-05 和 API-06 使用专门的不可变业务事件，AuditEvent 只记录操作、失败或 outcome。

- **物理绑定。** §3.2 表 34、35、60 的精确父 UK 形成闭环。Snapshot 的 (build_id,topic_key,build_source_snapshot_hash) FK 固定其 Build 及主题。ValidationEvent 的 (build_id,output_hash,build_source_snapshot_hash) FK 固定候选，其 (build_id,build_source_snapshot_hash) FK 必须命中真实 Snapshot 根。WikiBuild 的 (build_id,output_hash,build_source_snapshot_hash,current_validation_event_id) FK 绑定当前校验事件，非空事件指针必须有非空 output_hash。ReviewEvent 的 (build_id,output_hash,validation_event_id) FK 绑定同一不可变校验事件，WikiBuild 的四字段当前审核 FK 再约束审核与当前选中的校验一致。
- **API-05 校验。** 使用 §5 已冻结的事务闭包。Record→Attempt→Policy/Principal Guard→全部来源文档及权限/关系依赖→WikiBuild (80,0)→TopicMappingManifest (85,0)→Snapshot/Entry/Mapping/Dependency/Ref 依各自 (90,rank) 顺序。其他适用实体同 §5。辅助事件由 Build 锁保护，无新增 rank。按稳定键 current-read 一份实际根及其成员，在插入 ValidationEvent 或挂当前指针前核对 Build/root 的 build_id、topic_key、snapshot hash、候选产物 bytes 对应的 output_hash，以及精确根 JCS bytes 重新计算的 SHA-256 和 §2.3 双向差集。校验覆盖全部来源。枚举发现额外或更早锁时，回滚重开闭包。任何身份错绑、根缺失或重复、无法复算、来源校验失败时 fail closed，回滚该次候选事件/指针的权威写入，不产生可用结果；沿用冻结接口已适用的候选/权限/快照失败口径，不另定义对外错误码。FK 强制身份及存在性，字节复算、授权和完整性由事务强制检查。合法且可核验的输入仍可按既有校验规则记录 invalid 结论。
- **审核及发布。** validation_event_id 为 PK，UK(build_id,validation_seq) 阻止重复序号，Build 锁内分配；事件保存不可变的 result、result_hash、validator 与 UTC 时间。相同幂等键按原语义回放；允许重校验的候选阶段以新序号记录并原子清当前审核头。API-06 在原闭包核对选中的 valid 事件、候选 output/snapshot 三元组与当前选择，审核 PK 为 review_event_id，每个 validation_event_id 最多一条终态，固定 decision、reviewer、UTC 时间；reviewer≠creator，重复审核按原冲突/回放规则。API-07 在切 active 指针前按原闭包复跑 §2.3 权威核验、事件绑定、权限和索引 ready。来源、TopicMapping 版本过期分别按冻结 SOURCE_SNAPSHOT_STALE 和 TOPIC_MAPPING_SNAPSHOT_STALE 处理，E/N/B CAS 成功才设置 active_build/index、availability、N+1 并写 PublicationEvent。
- **负断言。** Build ID 与 output hash 正确但事件 snapshot hash 错误时，Build 三元组 FK 拒绝。用合法事件作为其他 Snapshot 身份的 current_validation_event_id 时，四字段指针 FK 拒绝。缺根时根 FK 拒绝；即使所有 FK 匹配，根 bytes 无法复算或与 Entry/Ref 不一致仍由 API-05/07 权威校验拒绝，无可用校验或发布推进。

search_index_generation 的 index_type 为服务视图类型，artifact_ref 可指该视图的不可变索引清单。一个 active 指针代表该已批准视图；并行多个 active 视图仍须批准版本化能力，不能产生第二权威指针。Raw Evidence 可单源；Wiki 派生引用 ID 解出 build_id+generation+contribution+anchor，FK 或同事务验证全部同属；查询在响应前逐源重验权限、到期、撤回与 hash。

### 4.3 QueryRun 与历史专项（A/B/D）

query_input_reference 定义 shared_development_dataset 要求 release/question/question_version 非空且 external_opaque_ref=NULL；restricted_external_vault 反向互斥，必须有 policy ref，禁止 bearer URL/token。QueryRun 保存 query_input_ref_id、query_canonicalization_version、resolved_payload_sha256、query_hash、replayability、dereference_result/dereferenced_at，解析成功则三个摘要（payload、resolved、query）相等。按 JSON 解码后的 query 字符串 UTF-8 计算 exact-utf8-v1，不用 HTTP 请求外壳。ApprovedScenarioVersion 按 scenario/version 留不可变受控 as_of/config/允许 evaluator，唯一 ApprovedScenarioRevocationEvent 在同一事务保护下判是否有效。API-17 仅受控 evaluator 和该场景/输入，延期仅关闭 API-17/受限输入能力，Raw 开发集 QueryRun 仍完整。WP-09 决定 Vault，普通日志/Outbox/存档禁止受限输入正文、Gold 及凭据。

### 4.4 API 物理落位

| API | 物理落位与约束 |
|---|---|
| API-01 | Release member、DV、Section、原始及规范化 hash，pending_review，幂等审计 |
| API-02 | 同 doc 创建新 DV、版本标签、关系证据与受影响闭包 |
| API-03 | revision、服务器双撤回时点、SourceManifest、Topic E/N 双指针清空 |
| API-04 | 双输入 Snapshot/Entry/Ref，同事务并拒绝空集合 |
| API-05 | Build 校验事件，固定候选 output/Snapshot 根双重 FK，完整来源和精确字节验证（§4.2） |
| API-06 | Build 审核事件，绑定当前校验及其候选/Snapshot 身份（§4.2） |
| API-07 | TopicGeneration CAS、index ready、WikiContribution 和 PublicationEvent |
| API-08 | Candidate、固定配置、受控 as_of、鉴权及代次，C/D 合并上限 5 |
| API-09 | Raw Anchor 或带 Build/generation 的派生引用，全来源复核 |
| API-10 | QueryRun/EvidenceUse，额外生成审批后才开放，仍需最终校验 |
| API-11 | Run 绑定 Release/config/model/principal/版本与代码 |
| API-12 | QueryRun 绑定不可变 InputReference、解析 Hash 及 Candidate |
| API-13 | 只读取获准的 Run/QueryRun 脱敏元数据 |
| API-14 | 独立 metadata 权限下的文档投影 |
| API-15 | revision、DocumentReview、当前审核身份、actor 独立 |
| API-16 | approved + exact review hash + 非 creator + 全部 expectedSourceEpochs |
| API-17 | 场景/撤销/evaluator 与受限输入 guard，暂不提前启用 |
| API-18 | DV 序号 CAS、v2 inventory 和章/claim 子表 |
| API-19 | 双 CAS、最新候选、current 与失效 Scope 投影 |
| API-20 | 当前两侧 Inventory/Attestation、Scope CAS、不可变版本 |
| API-21 | Scope 当前版本/唯一终态审核、两投影及失效提交 |

## 5. 事务与并发

冻结全序的首键为 layer、次键为 entity_type_rank，最后按无符号 UTF-8 stable ID 升序。复合键无歧义长度前缀。负责人确认 F-01 的 Guard 编号按冻结表执行。

| layer | type rank | 冻结实体 |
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

统一 B 协议：无锁发现只做暂定闭包和 versions；依排名规划 Record→Attempt→Policy/PrincipalGuard(S 读取/X 更新)→全部 LogicalDocument、DV/Relation 及政策审核依赖→Build(80)→TopicMapping(85)→WikiContribution/Snapshot/Entry/Mapping/Dependency/Ref(90)→Generation(100)→Index(110)→事件(120)。表中列的是各用例在这条全序上需要取的闭包，省略无关实体，事件、附属表与 Outbox 以父行保护或仅末端追加，不给它们新增冻结 rank。

用已规划的主键/唯一键点锁取得 S/X，显式 current-read 重查全部版本/hash 和正反集合。拟读新成员或更早父行时回滚重开完整事务，不后补低序锁。索引范围只在已持稳定根保护且索引方向明确时用于枚举；把对子表 INSERT 的隐含 FK 父锁、唯一冲突和间隙取锁纳入计划，避免隐式反向锁。缺失根先采用获批稳定键初始化路径。CAS 必须 null-safe 比较当前 ID，按唯一键、expected version/hash 与状态比较，成功状态变更恰一行；幂等无变化由冻结错误/成功回放定义处理。MySQL deadlock/lock timeout 都对整事务明确回滚，再以同 key/hash 有界重发现；业务冲突按冻结错误退出。未经权威校验的缓存读仅可提示锁集合或检索候选。

| 写路径 | 闭包与同事务写入 | 条件冲突及测试断言 |
|---|---|---|
| API-01/02 Raw | Release/namespace 稳定根、Principal/Policy Guard、doc/DV、新版本、涉及关系/证据、旧/新 ACL 和所有来源依赖 Build/topic。双字节先写稳后切元数据，保存章、候选状态、Release 成员、必要来源投影与幂等审计。 | 不得绕过审核；hash 不符或存储不可读全回滚，未持锁新依赖触发重发现。 |
| API-15/16 审核和发布 | 受保护 DV、审核事件/指针、关联来源和受影响关系/Build/topic/index。锁下读角色与内容、revision；API-16 同事务发布时间、状态、完整 epoch map、失效及发布审计。 | 相同时间不按随机顺序选 review，错误 hash 或 creator 拒绝，漏 topic 无发布。 |
| API-03 Raw 撤回 | DV、来源关系、双输入快照枚举的所有关联 Build/topic/index；同事务写服务器事件、来源 hash、E/N 与双指针/availability。 | 撤回先提交则旧候选 stale；发布先提交则撤回仍发现新关联候选并失效，晚清索引无正文。 |
| Policy/Principal 撤销 | 域稳定 Guard X、旧/新域、active binding/ACL/version 或 membership/dependency 的完整正反关系、全部受影响 doc/build/topic。 | 映射迁移漏一个旧域或策略变更后查询沿旧 cache 均拒；新请求锁下读取当前。 |
| TopicMapping 更新 | 旧新映射涉及 doc/Guard/DV，权威 Snapshot 完整 Build 集（80），再锁 85/90 与代次。写成员历史、topic 版本/hash 和完整失效。 | API-04 先建 B2 导致闭包扩大则整事务重开，禁 layer 85 后补 layer 80。 |
| API-04 Snapshot | 完整映射元组的 Guard/doc/DV/关系/审核、相关 Build 方可锁 Topic 根；随后写快照/Entry/Ref，必要时读取 Generation，按根后 current-read 比对。 | 仅 mapping_version 变化也重开；空源 409，无 Build/事件；错绑或 Ref 差集不提交。 |
| API-07 Wiki 发布 | 两输入/全部来源、候选 Build/审核/快照/贡献、Topic 根和候选索引，权威锁下复验 E/N/B、N+1、ready/hash。发布原子切换双指针和可用状态以及 PublicationEvent。 | 任一输入 stale、权限定案变化、旧 E/N/B 或索引未 ready 均无发布。 |
| API-18 Inventory | Guard/doc/DV、完整 Section/Anchor 与新 Inventory。expected_inventory_sequence CAS，新版本组和 v2 bytes/hash 同事务。 | CAS 错误无新行，不推进 current 或源版本。 |
| API-19 Attestation | Guard、两侧 doc/DV、全部相关 Relation 先于 Inventory/Attestation/Scope，后接失效 Build/topic/index。 | 双 CAS 和最新门禁见下表；无效 Scope 两侧同事务，fail closed。 |
| API-20 Scope | 源/目标 Guard+doc+DV、Relation、两侧 current Inventory/Attestation、Scope 及所有依赖 topic/build。锁下 expected scope 序号和 claim 完整性。 | 新版本及双 unresolved 投影同事务，失效前不允许公开；失败两端无变化。 |
| API-21 Scope 审核 | 与 API-20 相同共同父闭包，加当前 Scope 与终态事件唯一键。 | current ID+expected 序号+未审核，晚来 stale/已审，禁止覆盖历史。 |
| 幂等恢复 | 短预约/失败/恢复均 Record→Attempt，业务从相同锁开头核对 ownership。 | 验 RACE-15 和 15-D，旧事务真实回滚并释放 Record 后方可判断恢复。 |
| Outbox 读取与投递 | 业务中只追加并提交；独立投递短事务按 event_key 或 ready 索引领取 lease/fence，释放后调用接收端；后置状态条件更新。 | crash after send 重投由接收端 event_key 去重，旧代次任务应用前验权威；无幂等接收能力的副作用保持禁用。 |

API-19 乱序验收 I1/I2/I3：

| 当前与输入 | 必须结果 |
|---|---|
| current=I1，sequence=3，I2 complete，两个 expected 正确 | INVENTORY_VERSION_STALE，零新 Attestation |
| current=I1，I2 incomplete/rejected，expected 均正确 | 仅该候选 Attestation 头递增，current I1 与来源 hash 不变 |
| current=I1，I3 complete，expected current 错 | CURRENT_INVENTORY_VERSION_CONFLICT，无事件 |
| current=I1，I3 complete，expected attestation 错 | ATTESTATION_VERSION_CONFLICT，无事件 |
| current=I1，I3 complete，均正确且 actor 独立 | 晋升 I3，I1 相关所有当前 Scope（含跨 doc）失效，双方 Manifest/Generation 原子提交 |
| current=I3，对 I3 再审核或 I2 晚到 | CURRENT_INVENTORY_IMMUTABLE 或契约对应的 stale/current conflict，无替代事件 |
| I3 晋升时注入任一投影写错误 | 两边、所有代次和指针保持原事务前版本 |

Record 四态 processing/succeeded/retryable_failure/terminal_failure，Attempt 五态在此基础外另有 abandoned。MySQL 以 CASE 生成列将每条 processing 映射其 record_id，其他映射 NULL 后加 UNIQUE。处理时必须有唯一 current processing。终态 Attempt 有 finished_at 与 outcome_audit_event_id，通过同 Record/Attempt/Audit 的复合键与 kind 校验保证属于自己；给 Audit 用 CASE 条件唯一键，并以同事务终态非空和匹配行验“恰一”。成功同业务提交 Record/Attempt、审计、必要发布与 Outbox；失败先回滚，再独立条件写失败与审计。same key/different hash 409；相同成功请求回放原结果，terminal 不自动重试。租约到期只有获得旧 Record 等旧事务真结束才处理。replay_safe/预算允许时一事务 A1 abandoned + outcome + A2 processing + 指针/计数，否则 A1 与 Record terminal_failure 且指针仍是 A1；迟到失败标记必须 no-op。崩溃重投只确认消息被至少投递，稳定 event_key 和接收方效果去重才保证无重复效果。

发布获取 WikiContribution (90,10) 的稳定实体锁后才可获取同层 Snapshot/Entry/Mapping/Dependency/Ref。随后获取 TopicGeneration (100,0)、SearchIndexGeneration (110,0)，末尾写 PublicationEvent/AuditEvent。贡献记录、TopicGeneration 指针和发布事件同事务提交，插入类操作按预先分配的稳定键规划。任何 FK 可能申请更低层的父锁须先纳入闭包；发现新父行回滚重查。API-05/06 的辅助事件归 WikiBuild 父保护，按锁内序号写，不新增层。Topic 代次和索引的当前指针与历史父键一并校验。

发布门禁还包含幂等、快照双向校验、候选 hash、有效审核决策及 generation 期望。失效与发布都在同一来源屏障串行化，发生冲突时全回滚。查询入口先检查 capability 与有效来源、响应前在新鲜权威数据上再核所有摘要/代次；API-09/10 的 Wiki 证据经不可变 wiki_evidence_reference 唯一定位贡献及 Build，继承全部来源限制。自然到期虽无写事件，运行时仍拒旧内容。内容缺失、Outbox 迟到、权限不完整时禁止回落到无权值。断言分别落到 W05/W08/W09 和 RACE（包括 13～17、15-D），真实测试另授权。

## 6. 创建顺序、即时外键与 14 条候选 DDL

先建目录定义的全部必要父表/子表及 PK/UK，再添加 FK；可按批只创建启用能力的完整依赖闭包。建表顺序从身份、Release、LogicalDocument、TopicGeneration、Record 等稳定根开始。接着建文档版本/关系、ACL/策略版本、审核、Inventory/Attestation、Scope/事件、Mapping/历史、Build/校验/审核/Index、Snapshot/Entry/Ref、Attempt/Audit 及其余子表。循环 FK 列随表建，引用约束延后加。Build 子链的 Snapshot→Build、ValidationEvent→Build/Snapshot、ReviewEvent→ValidationEvent 等子到父约束先安装，最后安装 WikiBuild 的可空当前事件/索引指针 FK。先建全体表和父 UK，所列安装顺序不要求任何提前写入或暂时禁用外键。按 §3.2 声明先加非循环引用，最后依下列组加循环引用（示例后的 ALTER 给出涉及示例子表的确切外键列）。所有 ALTER 在任何业务写入前生效，不关闭 FOREIGN_KEY_CHECKS。既有数据先查 NULL 形状、孤儿、重复与键长；有冲突停止迁移。DDL 候选未运行。

| 指针组 | 父/子初始化与条件 |
|---|---|
| DV→Inventory / DocumentReview | DV 以 NULL/0 插入，同事务插子再 CAS 头。复合键同时校验 DV/ID/版本，review 必须同版服务端身份。 |
| Inventory→Attestation | 以 NULL/0 建 Inventory，写 Attestation 再 CAS。同 Inventory/ID/版本可核验。 |
| Relation→Scope/Review | 初次 NULL/0，先子再用 CAS 指当前。失效时两指针清空、Scope 计数保留，历史沿 (relation_id,scope_version) 回查。 |
| Build→Snapshot→Validation/Review/Index | API-04 先插 Build（当前事件/索引指针为 NULL），同事务插 Snapshot 根和物化数据。确定候选 output_hash 后，API-05 必须先验证已存在的 Snapshot 根再插 ValidationEvent，之后才可更新当前校验指针。ReviewEvent/Index 同样先子后挂头，审核必须属于当前 validation。 |
| TopicGeneration→Build/Index | 先空双指针、unavailable。Index target 必须绑定同 Topic/Build/E/N+1；发布同事务成功才换双指针。失效同一行清空两者。 |
| Record→Attempt→Outcome | Record 初值临时空并有租约、Attempt 先写 processing 再设置 current。Audit 终态提交前先插，再更新 Attempt/Record，所有行同事务。 |

### 6.1 候选 CREATE TABLE（与目录使用同一字段、键、类型与 CHECK）

```sql
-- 候选规格，禁止执行。非示例表按 §3.2 定义。
CREATE TABLE `logical_document` (
  `logical_document_id` VARCHAR(128) NOT NULL,
  `namespace` VARCHAR(128) NOT NULL,
  `stable_doc_key` VARCHAR(191) NOT NULL,
  `category` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `owner_domain` VARCHAR(128) NOT NULL,
  `source_mapping_version` BIGINT UNSIGNED NOT NULL DEFAULT 1,
  `source_mapping_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `guard_identity` VARCHAR(128) NOT NULL,
  `created_at` DATETIME(6) NOT NULL,
  PRIMARY KEY (`logical_document_id`),
  UNIQUE KEY uk_1 (`namespace`, `stable_doc_key`),
  KEY ix_1 (`source_mapping_version`, `logical_document_id`),
  CONSTRAINT ck_2_1 CHECK (guard_identity = logical_document_id),
  CONSTRAINT ck_2_2 CHECK (source_mapping_version <= 9007199254740991),
  CONSTRAINT ck_2_3 CHECK (source_mapping_version>0)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `document_version` (
  `document_version_id` VARCHAR(128) NOT NULL,
  `logical_document_id` VARCHAR(128) NOT NULL,
  `version_label` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `title` VARCHAR(512) NOT NULL,
  `lifecycle_status` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `creator_principal_id` VARCHAR(128) NOT NULL,
  `lifecycle_revision` BIGINT UNSIGNED NOT NULL DEFAULT 1,
  `published_at` DATETIME(6) NULL DEFAULT NULL,
  `effective_from` DATETIME(6) NULL DEFAULT NULL,
  `valid_until_exclusive` DATETIME(6) NULL DEFAULT NULL,
  `withdrawal_event_at` DATETIME(6) NULL DEFAULT NULL,
  `withdrawal_effective_at` DATETIME(6) NULL DEFAULT NULL,
  `access_scope_id` VARCHAR(128) NOT NULL,
  `raw_bytes_sha256` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `canonical_text_sha256` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `normalization_version` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `git_object_id` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NULL DEFAULT NULL,
  `raw_storage_key` VARCHAR(512) NOT NULL,
  `canonical_storage_key` VARCHAR(512) NOT NULL,
  `inventory_sequence` BIGINT UNSIGNED NOT NULL DEFAULT 0,
  `current_inventory_id` VARCHAR(128) NULL DEFAULT NULL,
  `current_inventory_version` BIGINT UNSIGNED NOT NULL DEFAULT 0,
  `current_review_id` VARCHAR(128) NULL DEFAULT NULL,
  `created_at` DATETIME(6) NOT NULL,
  PRIMARY KEY (`document_version_id`),
  UNIQUE KEY uk_1 (`logical_document_id`, `version_label`),
  UNIQUE KEY uk_2 (`logical_document_id`, `document_version_id`),
  UNIQUE KEY uk_3 (`document_version_id`, `canonical_text_sha256`, `normalization_version`),
  KEY ix_1 (`logical_document_id`, `lifecycle_status`),
  KEY ix_2 (`effective_from`, `valid_until_exclusive`),
  KEY ix_3 (`canonical_text_sha256`),
  CONSTRAINT ck_3_1 CHECK (lifecycle_status IN ('draft','pending_review','approved','rejected','published','withdrawn')),
  CONSTRAINT ck_3_2 CHECK ((current_inventory_id IS NULL AND current_inventory_version=0) OR (current_inventory_id IS NOT NULL AND current_inventory_version>0 AND current_inventory_version<=inventory_sequence)),
  CONSTRAINT ck_3_3 CHECK ((withdrawal_event_at IS NULL AND withdrawal_effective_at IS NULL) OR (withdrawal_event_at IS NOT NULL AND withdrawal_effective_at IS NOT NULL AND withdrawal_event_at=withdrawal_effective_at)),
  CONSTRAINT ck_3_4 CHECK ((lifecycle_status='withdrawn') = (withdrawal_event_at IS NOT NULL)),
  CONSTRAINT ck_3_5 CHECK ((lifecycle_status NOT IN ('published','withdrawn')) OR published_at IS NOT NULL),
  CONSTRAINT ck_3_6 CHECK (valid_until_exclusive IS NULL OR (effective_from IS NOT NULL AND valid_until_exclusive>effective_from)),
  CONSTRAINT ck_3_7 CHECK (lifecycle_revision <= 9007199254740991),
  CONSTRAINT ck_3_8 CHECK (lifecycle_revision>0),
  CONSTRAINT ck_3_9 CHECK (inventory_sequence <= 9007199254740991),
  CONSTRAINT ck_3_10 CHECK (current_inventory_version <= 9007199254740991)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `document_relation` (
  `relation_id` VARCHAR(128) NOT NULL,
  `source_document_version_id` VARCHAR(128) NOT NULL,
  `target_document_version_id` VARCHAR(128) NOT NULL,
  `relation_type` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `effective_at` DATETIME(6) NULL DEFAULT NULL,
  `relation_evidence_id` VARCHAR(128) NULL DEFAULT NULL,
  `scope_complete` TINYINT UNSIGNED NOT NULL DEFAULT 0,
  `scope_manifest_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NULL DEFAULT NULL,
  `scope_validation_status` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL DEFAULT 'unresolved',
  `scope_reviewed_by` VARCHAR(128) NULL DEFAULT NULL,
  `scope_reviewed_at` DATETIME(6) NULL DEFAULT NULL,
  `current_scope_version` BIGINT UNSIGNED NOT NULL DEFAULT 0,
  `current_scope_version_id` VARCHAR(128) NULL DEFAULT NULL,
  `current_scope_review_event_id` VARCHAR(128) NULL DEFAULT NULL,
  PRIMARY KEY (`relation_id`),
  KEY ix_1 (`source_document_version_id`, `relation_type`),
  KEY ix_2 (`target_document_version_id`, `relation_type`),
  CONSTRAINT ck_4_1 CHECK (source_document_version_id <> target_document_version_id),
  CONSTRAINT ck_4_2 CHECK (relation_type IN ('full_supersedes','partial_amends','related')),
  CONSTRAINT ck_4_3 CHECK (relation_type='related' OR (effective_at IS NOT NULL AND relation_evidence_id IS NOT NULL)),
  CONSTRAINT ck_4_4 CHECK ((current_scope_version=0 AND current_scope_version_id IS NULL AND scope_manifest_hash IS NULL) OR (current_scope_version>0 AND scope_manifest_hash IS NOT NULL)),
  CONSTRAINT ck_4_5 CHECK ((scope_validation_status='unresolved' AND current_scope_review_event_id IS NULL AND scope_reviewed_by IS NULL AND scope_reviewed_at IS NULL) OR (scope_validation_status IN ('validated','rejected') AND current_scope_version_id IS NOT NULL AND current_scope_review_event_id IS NOT NULL AND scope_reviewed_by IS NOT NULL AND scope_reviewed_at IS NOT NULL)),
  CONSTRAINT ck_4_6 CHECK ((scope_validation_status='validated' AND scope_complete=1) OR (scope_validation_status IN ('unresolved','rejected') AND scope_complete=0)),
  CONSTRAINT ck_4_7 CHECK (current_scope_version <= 9007199254740991)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `claim_inventory` (
  `inventory_id` VARCHAR(128) NOT NULL,
  `document_version_id` VARCHAR(128) NOT NULL,
  `inventory_version` BIGINT UNSIGNED NOT NULL,
  `schema_version` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `inventory_creator_principal_id` VARCHAR(128) NOT NULL,
  `canonical_text_sha256` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `normalization_version` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `section_count` BIGINT UNSIGNED NOT NULL,
  `claim_count` BIGINT UNSIGNED NOT NULL,
  `inventory_manifest_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `inventory_manifest_jcs_bytes` MEDIUMBLOB NOT NULL,
  `attestation_version` BIGINT UNSIGNED NOT NULL DEFAULT 0,
  `current_attestation_id` VARCHAR(128) NULL DEFAULT NULL,
  `created_at` DATETIME(6) NOT NULL,
  PRIMARY KEY (`inventory_id`),
  UNIQUE KEY uk_1 (`document_version_id`, `inventory_version`),
  UNIQUE KEY uk_2 (`document_version_id`, `inventory_id`, `inventory_version`),
  UNIQUE KEY uk_3 (`inventory_id`, `inventory_version`, `inventory_manifest_hash`),
  UNIQUE KEY uk_4 (`inventory_id`, `document_version_id`),
  CONSTRAINT ck_25_1 CHECK (schema_version='claim-inventory-jcs-v2'),
  CONSTRAINT ck_25_2 CHECK ((current_attestation_id IS NULL AND attestation_version=0) OR (current_attestation_id IS NOT NULL AND attestation_version>0)),
  CONSTRAINT ck_25_3 CHECK (inventory_version <= 9007199254740991),
  CONSTRAINT ck_25_4 CHECK (inventory_version>0),
  CONSTRAINT ck_25_5 CHECK (section_count <= 9007199254740991),
  CONSTRAINT ck_25_6 CHECK (claim_count <= 9007199254740991),
  CONSTRAINT ck_25_7 CHECK (attestation_version <= 9007199254740991)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `claim_inventory_attestation` (
  `attestation_id` VARCHAR(128) NOT NULL,
  `inventory_id` VARCHAR(128) NOT NULL,
  `inventory_version` BIGINT UNSIGNED NOT NULL,
  `inventory_manifest_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `attestation_version` BIGINT UNSIGNED NOT NULL,
  `reviewer_principal_id` VARCHAR(128) NOT NULL,
  `attested_at` DATETIME(6) NOT NULL,
  `result` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `review_note_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  PRIMARY KEY (`attestation_id`),
  UNIQUE KEY uk_1 (`inventory_id`, `attestation_version`),
  UNIQUE KEY uk_2 (`inventory_id`, `attestation_id`, `attestation_version`),
  UNIQUE KEY uk_3 (`inventory_id`, `inventory_version`, `inventory_manifest_hash`, `attestation_id`),
  CONSTRAINT ck_28_1 CHECK (result IN ('complete','incomplete','rejected')),
  CONSTRAINT ck_28_2 CHECK (inventory_version <= 9007199254740991),
  CONSTRAINT ck_28_3 CHECK (inventory_version>0),
  CONSTRAINT ck_28_4 CHECK (attestation_version <= 9007199254740991),
  CONSTRAINT ck_28_5 CHECK (attestation_version>0)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `topic_mapping_manifest` (
  `topic_key` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `topic_mapping_version` BIGINT UNSIGNED NOT NULL DEFAULT 0,
  `topic_mapping_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `updated_at` DATETIME(6) NOT NULL,
  PRIMARY KEY (`topic_key`),
  CONSTRAINT ck_22_1 CHECK (CHAR_LENGTH(topic_key) BETWEEN 1 AND 64),
  CONSTRAINT ck_22_2 CHECK (topic_mapping_version <= 9007199254740991)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `source_topic_mapping` (
  `mapping_id` VARCHAR(128) NOT NULL,
  `topic_key` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `logical_document_id` VARCHAR(128) NOT NULL,
  `document_version_id` VARCHAR(128) NOT NULL,
  `mapping_version` BIGINT UNSIGNED NOT NULL,
  `member_state` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL DEFAULT 'active',
  `created_at` DATETIME(6) NOT NULL,
  `changed_at` DATETIME(6) NOT NULL,
  `active_document_version_id` VARCHAR(128) GENERATED ALWAYS AS (CASE WHEN member_state='active' THEN document_version_id ELSE NULL END) STORED,
  PRIMARY KEY (`mapping_id`),
  UNIQUE KEY uk_1 (`topic_key`, `active_document_version_id`),
  UNIQUE KEY uk_2 (`topic_key`, `mapping_id`),
  CONSTRAINT ck_23_1 CHECK (member_state IN ('active','removed')),
  CONSTRAINT ck_23_2 CHECK (CHAR_LENGTH(topic_key) BETWEEN 1 AND 64),
  CONSTRAINT ck_23_3 CHECK (mapping_version <= 9007199254740991),
  CONSTRAINT ck_23_4 CHECK (mapping_version>0)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `wiki_build` (
  `build_id` VARCHAR(128) NOT NULL,
  `wiki_page_id` VARCHAR(128) NOT NULL,
  `topic_key` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `captured_source_epoch` BIGINT UNSIGNED NOT NULL,
  `expected_publication_generation` BIGINT UNSIGNED NOT NULL,
  `expected_active_build_id` VARCHAR(128) NULL DEFAULT NULL,
  `schema_version` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `prompt_version` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NULL DEFAULT NULL,
  `model_ref` VARCHAR(128) NULL DEFAULT NULL,
  `as_of` DATETIME(6) NOT NULL,
  `build_source_snapshot_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `policy_version` BIGINT UNSIGNED NOT NULL,
  `policy_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `source_acl_snapshot_hashes_jcs` MEDIUMBLOB NOT NULL,
  `final_access_scope_snapshot_jcs` MEDIUMBLOB NOT NULL,
  `principal_mapping_version` BIGINT UNSIGNED NOT NULL,
  `artifact_ref` VARCHAR(512) NULL DEFAULT NULL,
  `output_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NULL DEFAULT NULL,
  `candidate_index_generation_id` VARCHAR(128) NULL DEFAULT NULL,
  `candidate_index_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NULL DEFAULT NULL,
  `current_validation_event_id` VARCHAR(128) NULL DEFAULT NULL,
  `current_review_event_id` VARCHAR(128) NULL DEFAULT NULL,
  `workflow_status` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `created_by` VARCHAR(128) NOT NULL,
  `created_at` DATETIME(6) NOT NULL,
  PRIMARY KEY (`build_id`),
  UNIQUE KEY uk_1 (`build_id`, `topic_key`),
  UNIQUE KEY uk_2 (`build_id`, `output_hash`, `build_source_snapshot_hash`),
  UNIQUE KEY uk_3 (`build_id`, `topic_key`, `build_source_snapshot_hash`),
  KEY ix_1 (`topic_key`, `workflow_status`, `created_at`),
  CONSTRAINT ck_34_1 CHECK (workflow_status IN ('building','validated','pending_review','ready','active','failed','rejected','stale')),
  CONSTRAINT ck_34_2 CHECK ((artifact_ref IS NULL) = (output_hash IS NULL)),
  CONSTRAINT ck_34_3 CHECK ((candidate_index_generation_id IS NULL) = (candidate_index_hash IS NULL)),
  CONSTRAINT ck_34_4 CHECK (current_validation_event_id IS NULL OR output_hash IS NOT NULL),
  CONSTRAINT ck_34_5 CHECK (current_review_event_id IS NULL OR current_validation_event_id IS NOT NULL),
  CONSTRAINT ck_34_6 CHECK (CHAR_LENGTH(topic_key) BETWEEN 1 AND 64),
  CONSTRAINT ck_34_7 CHECK (captured_source_epoch <= 9007199254740991),
  CONSTRAINT ck_34_8 CHECK (expected_publication_generation <= 9007199254740991),
  CONSTRAINT ck_34_9 CHECK (policy_version <= 9007199254740991),
  CONSTRAINT ck_34_10 CHECK (policy_version>0),
  CONSTRAINT ck_34_11 CHECK (principal_mapping_version <= 9007199254740991),
  CONSTRAINT ck_34_12 CHECK (principal_mapping_version>0)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `build_source_snapshot` (
  `build_id` VARCHAR(128) NOT NULL,
  `schema_version` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `topic_key` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `topic_mapping_version` BIGINT UNSIGNED NOT NULL,
  `topic_mapping_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `build_source_snapshot_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `manifest_jcs_bytes` MEDIUMBLOB NOT NULL,
  `created_at` DATETIME(6) NOT NULL,
  PRIMARY KEY (`build_id`),
  UNIQUE KEY uk_1 (`build_id`, `topic_key`),
  UNIQUE KEY uk_2 (`build_id`, `build_source_snapshot_hash`),
  KEY ix_1 (`topic_key`, `build_id`),
  CONSTRAINT ck_35_1 CHECK (schema_version='build-source-snapshot-jcs-v3'),
  CONSTRAINT ck_35_2 CHECK (CHAR_LENGTH(topic_key) BETWEEN 1 AND 64),
  CONSTRAINT ck_35_3 CHECK (topic_mapping_version <= 9007199254740991)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `build_source_snapshot_entry` (
  `build_id` VARCHAR(128) NOT NULL,
  `topic_key` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `mapping_id` VARCHAR(128) NOT NULL,
  `mapping_version` BIGINT UNSIGNED NOT NULL,
  `source_entry_key` VARCHAR(128) NOT NULL,
  `logical_document_id` VARCHAR(128) NOT NULL,
  `document_version_id` VARCHAR(128) NOT NULL,
  `raw_bytes_sha256` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `canonical_text_sha256` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `normalization_version` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `captured_source_epoch` BIGINT UNSIGNED NOT NULL,
  `access_scope_id` VARCHAR(128) NOT NULL,
  `policy_version` BIGINT UNSIGNED NOT NULL,
  `policy_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `acl_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `published_at` DATETIME(6) NOT NULL,
  `effective_from` DATETIME(6) NOT NULL,
  `valid_until_exclusive` DATETIME(6) NULL DEFAULT NULL,
  `withdrawal_event_at` DATETIME(6) NULL DEFAULT NULL,
  `relation_scope_refs_jcs` MEDIUMBLOB NOT NULL,
  `snapshot_entry_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  PRIMARY KEY (`build_id`, `mapping_id`),
  UNIQUE KEY uk_1 (`build_id`, `document_version_id`),
  KEY ix_1 (`logical_document_id`, `build_id`),
  CONSTRAINT ck_36_1 CHECK (source_entry_key=mapping_id),
  CONSTRAINT ck_36_2 CHECK (withdrawal_event_at IS NULL),
  CONSTRAINT ck_36_3 CHECK (valid_until_exclusive IS NULL OR valid_until_exclusive>effective_from),
  CONSTRAINT ck_36_4 CHECK (CHAR_LENGTH(topic_key) BETWEEN 1 AND 64),
  CONSTRAINT ck_36_5 CHECK (mapping_version <= 9007199254740991),
  CONSTRAINT ck_36_6 CHECK (mapping_version>0),
  CONSTRAINT ck_36_7 CHECK (captured_source_epoch <= 9007199254740991),
  CONSTRAINT ck_36_8 CHECK (policy_version <= 9007199254740991),
  CONSTRAINT ck_36_9 CHECK (policy_version>0)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `build_source_ref` (
  `build_id` VARCHAR(128) NOT NULL,
  `mapping_id` VARCHAR(128) NOT NULL,
  `mapping_version` BIGINT UNSIGNED NOT NULL,
  `source_entry_key` VARCHAR(128) NOT NULL,
  `logical_document_id` VARCHAR(128) NOT NULL,
  `document_version_id` VARCHAR(128) NOT NULL,
  `topic_key` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `index_state` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  PRIMARY KEY (`build_id`, `mapping_id`),
  KEY ix_1 (`logical_document_id`, `topic_key`, `build_id`),
  KEY ix_2 (`topic_key`, `build_id`),
  CONSTRAINT ck_37_1 CHECK (source_entry_key=mapping_id),
  CONSTRAINT ck_37_2 CHECK (index_state IN ('derived','retired')),
  CONSTRAINT ck_37_3 CHECK (mapping_version <= 9007199254740991),
  CONSTRAINT ck_37_4 CHECK (mapping_version>0),
  CONSTRAINT ck_37_5 CHECK (CHAR_LENGTH(topic_key) BETWEEN 1 AND 64)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `topic_generation` (
  `topic_key` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `source_epoch` BIGINT UNSIGNED NOT NULL DEFAULT 0,
  `publication_generation` BIGINT UNSIGNED NOT NULL DEFAULT 0,
  `active_build_id` VARCHAR(128) NULL DEFAULT NULL,
  `active_index_generation_id` VARCHAR(128) NULL DEFAULT NULL,
  `availability_state` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL DEFAULT 'unavailable',
  `updated_at` DATETIME(6) NOT NULL,
  `invalid_reason` VARCHAR(191) NULL DEFAULT NULL,
  PRIMARY KEY (`topic_key`),
  KEY ix_1 (`availability_state`, `topic_key`),
  CONSTRAINT ck_39_1 CHECK (availability_state IN ('available','unavailable','rebuilding')),
  CONSTRAINT ck_39_2 CHECK ((active_build_id IS NULL) = (active_index_generation_id IS NULL)),
  CONSTRAINT ck_39_3 CHECK ((availability_state='available') = (active_build_id IS NOT NULL)),
  CONSTRAINT ck_39_4 CHECK (CHAR_LENGTH(topic_key) BETWEEN 1 AND 64),
  CONSTRAINT ck_39_5 CHECK (source_epoch <= 9007199254740991),
  CONSTRAINT ck_39_6 CHECK (publication_generation <= 9007199254740991)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `idempotency_record` (
  `idempotency_record_id` VARCHAR(128) NOT NULL,
  `principal_id` VARCHAR(128) NOT NULL,
  `operation` VARCHAR(128) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `idempotency_key` VARCHAR(191) NOT NULL,
  `request_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `status` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `current_attempt_id` VARCHAR(128) NULL DEFAULT NULL,
  `attempt_count` BIGINT UNSIGNED NOT NULL DEFAULT 0,
  `lease_expires_at` DATETIME(6) NULL DEFAULT NULL,
  `result_ref` VARCHAR(512) NULL DEFAULT NULL,
  `failure_code` VARCHAR(191) NULL DEFAULT NULL,
  `created_at` DATETIME(6) NOT NULL,
  `updated_at` DATETIME(6) NOT NULL,
  PRIMARY KEY (`idempotency_record_id`),
  UNIQUE KEY uk_1 (`principal_id`, `operation`, `idempotency_key`),
  KEY ix_1 (`status`, `lease_expires_at`),
  CONSTRAINT ck_52_1 CHECK (status IN ('processing','succeeded','retryable_failure','terminal_failure')),
  CONSTRAINT ck_52_2 CHECK ((status='succeeded') = (result_ref IS NOT NULL)),
  CONSTRAINT ck_52_3 CHECK ((status IN ('retryable_failure','terminal_failure')) = (failure_code IS NOT NULL)),
  CONSTRAINT ck_52_4 CHECK ((status='processing') = (lease_expires_at IS NOT NULL)),
  CONSTRAINT ck_52_5 CHECK ((current_attempt_id IS NULL) = (attempt_count=0)),
  CONSTRAINT ck_52_6 CHECK (current_attempt_id IS NOT NULL OR status='processing'),
  CONSTRAINT ck_52_7 CHECK (attempt_count <= 9007199254740991)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `idempotency_attempt` (
  `attempt_id` VARCHAR(128) NOT NULL,
  `idempotency_record_id` VARCHAR(128) NOT NULL,
  `attempt_status` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `started_at` DATETIME(6) NOT NULL,
  `finished_at` DATETIME(6) NULL DEFAULT NULL,
  `outcome_code` VARCHAR(191) NULL DEFAULT NULL,
  `outcome_audit_event_id` VARCHAR(128) NULL DEFAULT NULL,
  `replay_safe` TINYINT UNSIGNED NOT NULL,
  `current_processing_record_id` VARCHAR(128) GENERATED ALWAYS AS (CASE WHEN attempt_status='processing' THEN idempotency_record_id ELSE NULL END) STORED,
  PRIMARY KEY (`attempt_id`),
  UNIQUE KEY uk_1 (`idempotency_record_id`, `attempt_id`),
  UNIQUE KEY uk_2 (`current_processing_record_id`),
  CONSTRAINT ck_53_1 CHECK (attempt_status IN ('processing','succeeded','retryable_failure','terminal_failure','abandoned')),
  CONSTRAINT ck_53_2 CHECK ((attempt_status='processing') = (finished_at IS NULL)),
  CONSTRAINT ck_53_3 CHECK ((attempt_status='processing') = (outcome_audit_event_id IS NULL)),
  CONSTRAINT ck_53_4 CHECK ((attempt_status='processing') = (outcome_code IS NULL)),
  CONSTRAINT ck_53_5 CHECK (finished_at IS NULL OR finished_at>=started_at),
  CONSTRAINT ck_53_6 CHECK (replay_safe IN (0,1))
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;
```

### 6.2 示例表的即时 FK ALTER

以下 37 条覆盖 14 张 CREATE 示例的全部出向 FK。§3.2 共 129 条 FK，ValidationEvent 指向 Snapshot 的新 FK 属于目录表 60，在全量建表时实施，未计入本示例。

在全部父、子表及完整 UK 建成之后，按 §6 顺序加。非示例子表使用 §3.2 同样的命名、索引与条件。对同一 FK 不使用延迟校验。

```sql
-- 候选规格，禁止执行。
ALTER TABLE `document_version` ADD CONSTRAINT fk_3_1 FOREIGN KEY (`logical_document_id`) REFERENCES `logical_document` (`logical_document_id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `document_version` ADD CONSTRAINT fk_3_2 FOREIGN KEY (`creator_principal_id`) REFERENCES `experiment_principal` (`principal_id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `document_version` ADD CONSTRAINT fk_3_3 FOREIGN KEY (`access_scope_id`) REFERENCES `access_scope` (`access_scope_id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `document_version` ADD CONSTRAINT fk_3_4 FOREIGN KEY (`document_version_id`, `current_inventory_id`, `current_inventory_version`) REFERENCES `claim_inventory` (`document_version_id`, `inventory_id`, `inventory_version`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `document_version` ADD CONSTRAINT fk_3_5 FOREIGN KEY (`document_version_id`, `current_review_id`) REFERENCES `document_review` (`document_version_id`, `review_id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `document_relation` ADD CONSTRAINT fk_4_1 FOREIGN KEY (`source_document_version_id`) REFERENCES `document_version` (`document_version_id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `document_relation` ADD CONSTRAINT fk_4_2 FOREIGN KEY (`target_document_version_id`) REFERENCES `document_version` (`document_version_id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `document_relation` ADD CONSTRAINT fk_4_3 FOREIGN KEY (`relation_evidence_id`) REFERENCES `evidence_anchor` (`evidence_id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `document_relation` ADD CONSTRAINT fk_4_4 FOREIGN KEY (`scope_reviewed_by`) REFERENCES `experiment_principal` (`principal_id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `document_relation` ADD CONSTRAINT fk_4_5 FOREIGN KEY (`relation_id`, `current_scope_version_id`, `current_scope_version`) REFERENCES `amendment_scope` (`relation_id`, `scope_version_id`, `scope_version`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `document_relation` ADD CONSTRAINT fk_4_6 FOREIGN KEY (`relation_id`, `current_scope_version_id`, `current_scope_review_event_id`) REFERENCES `scope_review_event` (`relation_id`, `scope_version_id`, `scope_review_event_id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `claim_inventory` ADD CONSTRAINT fk_25_1 FOREIGN KEY (`document_version_id`, `canonical_text_sha256`, `normalization_version`) REFERENCES `document_version` (`document_version_id`, `canonical_text_sha256`, `normalization_version`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `claim_inventory` ADD CONSTRAINT fk_25_2 FOREIGN KEY (`inventory_creator_principal_id`) REFERENCES `experiment_principal` (`principal_id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `claim_inventory` ADD CONSTRAINT fk_25_3 FOREIGN KEY (`inventory_id`, `current_attestation_id`, `attestation_version`) REFERENCES `claim_inventory_attestation` (`inventory_id`, `attestation_id`, `attestation_version`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `claim_inventory_attestation` ADD CONSTRAINT fk_28_1 FOREIGN KEY (`inventory_id`, `inventory_version`, `inventory_manifest_hash`) REFERENCES `claim_inventory` (`inventory_id`, `inventory_version`, `inventory_manifest_hash`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `claim_inventory_attestation` ADD CONSTRAINT fk_28_2 FOREIGN KEY (`reviewer_principal_id`) REFERENCES `experiment_principal` (`principal_id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `source_topic_mapping` ADD CONSTRAINT fk_23_1 FOREIGN KEY (`topic_key`) REFERENCES `topic_mapping_manifest` (`topic_key`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `source_topic_mapping` ADD CONSTRAINT fk_23_2 FOREIGN KEY (`logical_document_id`, `document_version_id`) REFERENCES `document_version` (`logical_document_id`, `document_version_id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `wiki_build` ADD CONSTRAINT fk_34_1 FOREIGN KEY (`wiki_page_id`, `topic_key`) REFERENCES `wiki_page` (`wiki_page_id`, `topic_key`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `wiki_build` ADD CONSTRAINT fk_34_2 FOREIGN KEY (`topic_key`) REFERENCES `topic_generation` (`topic_key`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `wiki_build` ADD CONSTRAINT fk_34_3 FOREIGN KEY (`created_by`) REFERENCES `experiment_principal` (`principal_id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `wiki_build` ADD CONSTRAINT fk_34_4 FOREIGN KEY (`model_ref`) REFERENCES `model_artifact` (`model_ref`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `wiki_build` ADD CONSTRAINT fk_34_5 FOREIGN KEY (`build_id`, `output_hash`, `build_source_snapshot_hash`, `current_validation_event_id`) REFERENCES `wiki_build_validation_event` (`build_id`, `output_hash`, `build_source_snapshot_hash`, `validation_event_id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `wiki_build` ADD CONSTRAINT fk_34_6 FOREIGN KEY (`build_id`, `output_hash`, `current_validation_event_id`, `current_review_event_id`) REFERENCES `wiki_build_review_event` (`build_id`, `output_hash`, `validation_event_id`, `review_event_id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `wiki_build` ADD CONSTRAINT fk_34_7 FOREIGN KEY (`candidate_index_generation_id`, `topic_key`, `build_id`, `candidate_index_hash`) REFERENCES `search_index_generation` (`index_generation_id`, `topic_key`, `build_id`, `index_content_hash`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `build_source_snapshot` ADD CONSTRAINT fk_35_1 FOREIGN KEY (`build_id`, `topic_key`, `build_source_snapshot_hash`) REFERENCES `wiki_build` (`build_id`, `topic_key`, `build_source_snapshot_hash`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `build_source_snapshot` ADD CONSTRAINT fk_35_2 FOREIGN KEY (`topic_key`, `topic_mapping_version`, `topic_mapping_hash`) REFERENCES `topic_mapping_manifest_snapshot` (`topic_key`, `topic_mapping_version`, `topic_mapping_hash`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `build_source_snapshot_entry` ADD CONSTRAINT fk_36_1 FOREIGN KEY (`build_id`, `topic_key`) REFERENCES `build_source_snapshot` (`build_id`, `topic_key`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `build_source_snapshot_entry` ADD CONSTRAINT fk_36_2 FOREIGN KEY (`mapping_id`, `mapping_version`, `topic_key`, `logical_document_id`, `document_version_id`) REFERENCES `source_topic_mapping_version` (`mapping_id`, `mapping_version`, `topic_key`, `logical_document_id`, `document_version_id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `build_source_snapshot_entry` ADD CONSTRAINT fk_36_3 FOREIGN KEY (`access_scope_id`) REFERENCES `access_scope` (`access_scope_id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `build_source_ref` ADD CONSTRAINT fk_37_1 FOREIGN KEY (`build_id`, `mapping_id`) REFERENCES `build_source_snapshot_entry` (`build_id`, `mapping_id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `topic_generation` ADD CONSTRAINT fk_39_1 FOREIGN KEY (`active_build_id`, `topic_key`) REFERENCES `wiki_build` (`build_id`, `topic_key`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `topic_generation` ADD CONSTRAINT fk_39_2 FOREIGN KEY (`active_index_generation_id`, `topic_key`, `active_build_id`, `source_epoch`, `publication_generation`) REFERENCES `search_index_generation` (`index_generation_id`, `topic_key`, `build_id`, `source_epoch`, `target_publication_generation`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `idempotency_record` ADD CONSTRAINT fk_52_1 FOREIGN KEY (`principal_id`) REFERENCES `experiment_principal` (`principal_id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `idempotency_record` ADD CONSTRAINT fk_52_2 FOREIGN KEY (`idempotency_record_id`, `current_attempt_id`) REFERENCES `idempotency_attempt` (`idempotency_record_id`, `attempt_id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `idempotency_attempt` ADD CONSTRAINT fk_53_1 FOREIGN KEY (`idempotency_record_id`) REFERENCES `idempotency_record` (`idempotency_record_id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `idempotency_attempt` ADD CONSTRAINT fk_53_2 FOREIGN KEY (`outcome_audit_event_id`, `idempotency_record_id`, `attempt_id`) REFERENCES `audit_event` (`event_id`, `outcome_record_id`, `outcome_attempt_id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
```

## 7. 分批实施、运行限制与核验

P02a 候选切片为 1～21 中 Raw、策略、证据和源 Manifest 所需根及历史，41～44、47～51 中已启用的检索与实验，52～53、55～56 与其必要辅助表。首批可以关闭 Wiki、局部修订、历史专项和生成，依赖其 FK 的表或列须与实际能力一起通过完整依赖门禁；统一预建引用所需根，或在启用前的版本化迁移中增加对应外键并验证，不能在可访问阶段开放半套约束。P02b 启用 22～40 和所需 54 及 Snapshot、审核、派生证据辅助表前，须完成双输入、Scope、并发及隐含锁验收。45～46 历史专项和受限 Vault 独立评估。冻结中局部修订或权限语义缺失时直接拒绝相关查询和发布。具体批次、最终表数与性能预算待 WP-07 和负责人。无领域实体因分期删除。

DB 能直接保证唯一性、字段域、部分空值组合、同父复合键、不可误关联已定义历史键。服务端事务必须保证活动绑定可唯一解释、关系图无环、Attestation 完整、Scope 每项覆盖、Root/Entry/Ref 完整等值、代次不倒退和前后置审核一致。ACLVersion 在当前 scope 的契约内生成不可变 bytes/hash；当 scope 成员变动，历史字节继续保留，当前授权仅按同域当前绑定和 Guard 计算。Domain/PrincipalMappingGuard 的稳定域 FK 与当前 mapping version/hash 等值由同一权威事务维护，避免通过 FK 指向可变当前版本造成双方无法先更新的循环。PolicyGuard 则绑定不可变政策历史。候选唯一活动绑定通过父锁和同事务读取检测零条或歧义，未裁定多个 scope 是否可组合前拒绝歧义。相关约束对应 L-007/08、W05、W08、W09 与 RACE-13～17。数据和 Gold 仍受 WP-09 隔离约束。

### 静态及运行验收断言

1. 按 §3 的类型、列、PK、UK、FK 和 CHECK 静态展开 14 份 CREATE，所有复合目标存在、顺序一致、索引可放入候选配置。负例包括 FK 错父、同 ID 错版本、半空复合键、终态审计空值、两条 processing。DDL 运行验收另授权。
2. 从冻结表逐行比对 28 个 (layer,rank,entity)，验证同层 60/70/90 的顺序，API-07 contribution 排在 Snapshot 前。使用可控 barrier 而非 sleep，断言 API-04/API-07、撤回、TopicMapping 更新的锁后闭包变化触发完整回滚。
3. 用 §2.1 的合成字节复算仅改变 creator 的摘要。拒绝篡改内容、重复键、超范围数值、错误偏移、两种自审。真实跨语言 JCS 由 WP-05，需覆盖 Unicode/JCS 属性排序与项目自定义数组排序的区别。
4. API-04 验空映射、漏成员、多成员、错绑、Ref 差集、历史版本错绑、根与 Entry bytes 不一致。每次失败不得产生可发布 Build 或已提交输出；发布与失效均重新读权威输入。
5. 权限测试覆盖空集合、未知身份、只有 metadata 能力、admin、旧策略缓存、映射域迁移、撤回和自然过期，验证最终响应不含正文。Gold、答案、凭据或 bearer URL 禁入共享路径和日志。
6. API-19 跑 I1/I2/I3；Scope 验已审版本、指针清空、保留计数及旧事件、更新任一侧失败整体回滚。两个未裁定投影均准备候选向量但不锁定产出字节。
7. 恢复验真实旧事务释放 Record 行锁、RACE-15-D 未提交业务/Outbox/发布、不可重放或耗尽预算只生成一条终态、发送成功后重投接收端无重复效果。

## 8. 开放事项与负责人关口

| 项 | 状态 | 实施边界 |
|---|---|---|
| WP02-O01 | NEEDS_OWNER_DECISION | document_version.lifecycle_status 保留 draft/pending_review/approved/rejected/published/withdrawn。API-15 可明确写审核终态，API-16 的 approved 门禁保持。V0.2.7 来源 Manifest 只允许四个投影枚举。候选 A 为负责人版本化批准六态 schema 且兼容旧 bytes；候选 B 为四状态可见性投影并明确审核状态和 document_reviews 的独立身份、入列条件及历史重放规则。当前无 approved/rejected 到 pending_review 的默认映射。未决期间相关投影写路径与依赖它的发布功能未达到可启用条件，无省略状态或沿用旧摘要。 |
| WP02-O02 | 物理关系已编制，WP-04 待评估 | Guard、Binding、ACL 与 Policy 同域验证和 fail-closed 已落位，角色/capability 具体配置待批准。 |
| WP02-O03 | WP-06 待评估 | 外部字节写稳和权威引用边界已定义。介质、备份恢复及孤儿保留参数待定。 |
| WP02-O04 | WP-06 待评估 | 最低能力、索引预算和即时 FK 已说明。实际 MySQL、驱动、页大小、SQL 模式和隔离需复核。 |
| WP02-O05 | WP-05 待评估 | 维数、格式、归一化、模型运行身份和资源预算待评估。字段已留位，未批准延期。 |
| WP02-O06 | 逻辑已编制，WP-03/08 定参数 | 最多一次终态与恢复事务已定义，租约、重试、退避和锁超时待实测后决策。 |
| WP02-O07 | 候选目录，WP-07 待评估 | 56 个原候选职责全部保留，另有 7 张物理辅助表；分期、合并与最终表数待审，未批准延期。 |
| WP02-O08 | 候选规格已编制 | §3、§6 给出完整 FK/UK、循环顺序和即时 ALTER。实际迁移与数据库测试未运行。 |
| WP02-O09 | NEEDS_OWNER_DECISION | 保留 mapping_id 和不可变 mapping_version 历史、active 唯一。同 ID 重绑或退休后以新 ID 再加入的业务规则待审批，启用相关变更前裁定。 |
| WP02-O10 | WP-05/06 待评估 | JCS/双内容/向量均按 bytes/hash，容量、packet 和备份运行参数待核定。 |
| Scope 历史审核引用（F-06） | NEEDS_OWNER_DECISION | 当前指针和当前 review 头清空，最后 Scope hash、计数与历史终态事件保留。失效后 Manifest scope_review_event_id 写 null 或保留历史 ID 均未获批。不能发布该未确定投影或绕过 fail-closed。 |

状态仅表示候选规格中的处理结果。第二阶段实施测试以及 WP-03～09 启动由负责人决定。

## 9. 修订闭环索引

| 项 | 候选处理状态及证据 |
|---|---|
| P0-01 | 已落实候选字节契约 §2.1，保留编制者及完整身份审查，两个摘要有合成样例。 |
| P1-01 | 待裁定，§8 O01。 |
| P1-02 | 状态转换、历史重建与双投影已落实 §2.2；失效时 Manifest 历史审核 ID 待裁定。 |
| P1-03 | 已落实 Root/Entry/Ref、不可变双输入与差集门禁 §2.3。 |
| P1-04 | 已落候选复合键和循环顺序 §3、§6。 |
| P1-05 | 已落 Release 成员、namespace、revision、确定审核头及 Raw 生命周期事件 §3、§4.1、§5。 |
| P1-06 | 已落唯一当前权威路径、同域 join、Guard 与撤销 §3、§4.1、§5。 |
| P1-07 | 已落校验与终态业务事件、active index 和派生证据 §3、§4.2、§5。 |
| P1-08 | 已落幂等 Reservation/Attempt、Audit 与 Outbox 投递 §3、§5。 |
| P1-09 | 已落复现/历史专项字段、双域互斥与 revocation §3、§4.3。Vault 和启用时机待批。 |
| P1-10 | 已落 28/28 锁序、current-read、隐含锁规划与 CAS §5。 |
| P1-11 | 已落最新序号、双 CAS、跨来源失效和 I1/I2/I3 §5。 |
| P2-01 | 已定义 ASCII topic key、稳定类型和长度/字节约束 §3。 |
| P2-02 | 安全整数检查、HASH 格式的应用强校验、UTC 语义 §1、§3。 |
| P2-03 | Scope 成员复合引用、唯一性/成组 null 及范围检查 §2、§3。 |
| P2-04 | 当前唯一、不可变历史行 §2.3/§3；重绑策略仍待裁定。 |
| P2-05 | 双内容写稳后引用、回滚、脱敏、备份与容量边界 §1、§3、§8。 |
| P2-06 | 模型完整 identity、chunk 型别与服务索引视图/快照 §3、§4.2。参数待 WP-05。 |
| P2-07 | 向量一条 UK 与按需反查，贡献明确 section，AuditEvent 明确 target_type/id §3。 |
| P3-01 | 本版自洽编号与代码围栏，原稿留存。 |

F-01 依 §5 完整冻结表。F-02 见 §2.3。F-03 见 §4.2 专门业务事件与复合 FK。F-04 见 §8 O05/O07。F-05/O01 和 F-06 按 §8 明确待裁定。

### 9.1 R1 独立审查问题修订记录

[Codex Plus/物理规格修订] [P01-04·WP-02 R1] [7b50810f73e6a2dcad2ca1248bd32da038d5b635]

| 审查项 | 本轮修订 | 静态复核位置 |
|---|---|---|
| R1（P1） | 补齐 Scope 六行状态矩阵与三组行内约束，事件决定、审核投影、根摘要和历史指针由事务校验。 | §2.2、§3.2 表 4、§6.1 |
| R2（P1） | 绑定 Build、真实 Snapshot 根、校验事件及当前指针，事务复算根 JCS 并验证完整成员。 | §2.3、§3.2 表 34/35/60/61、§4.2、§6 |
| R3（P2） | 两侧 Claim FK 包含真实 DocumentVersion，保留 disposition、成组 NULL 与唯一性。 | §3.2 表 27/30 |
| R4（P2） | 补齐业务版本及已发布代次正值 CHECK，逐列说明可为 0 的初值、捕获值和期望值。 | §3.3、§6.1 |

O01、F-06、O09 继续标为 NEEDS_OWNER_DECISION。O05/O07 继续分别由 WP-05/WP-07 评估，见 §8。[ChatGPT（03）独立审查原文](https://github.com/zoujunh/OA-Knowledge-Lab/pull/2#pullrequestreview-6211321079)

本轮文档静态自检：用解析程序逐表比对原目录和实际 CREATE/ALTER，56 张候选表、7 张辅助表、14 个 CREATE、37 个示例 ALTER、129 个 FK（其中复合 59）一致。所有父键为同序完整 PK/UK，列类型与排序规则兼容，未发现全部非空 FK 组成的插入循环。按候选页配置计算索引上限为 2184 字节。对照冻结文件通过 28/28 锁排名和 21/21 API 落位核对。模拟矩阵与 CHECK 的 1536 个局部组合全部一致（9 个取值组合命中合法行，1527 个被拒绝），另有 38 个身份、状态和数值边界断言通过；版本表覆盖 57 个数值字段。这些结果来自文本解析与内存断言。

未实际执行 SQL、数据库连接/迁移、Java/HTTP、并发、完整 JCS 库、模型、W/RACE 或性能测试。ChatGPT（03）独立复审及负责人验收均待完成。
