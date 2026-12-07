# P01-04｜WP-07 P02 实施任务分解与依赖顺序 V0.3-R2

- **工作包**：WP-07｜P02 实施任务分解与依赖顺序
- **版本**：V0.3-R2
- **状态**：**正式版本 / Owner Accepted（负责人于 2026-12-07 明确验收）**
- **编制日期**：2026-12-07
- **仓库**：`zoujunh/OA-Knowledge-Lab`（独立私有实验仓库）
- **分支**：`docs/p01-04-implementation-spec`
- **本次修订与验收授权**：负责人于 2026-12-07 明确授权 ChatGPT 修复 V0.3-R1 最后一项 P1，并将修订版本作为 WP-07 正式版本提交；上位规格编制范围仍受 L-011 约束，P02 未获授权
- **修订输入**：
  - WP-07 V0.3-R1：Commit `02294ee5a4a2ef5f08aff68c9ae01919a2aeff4b`，Blob `28844fb660962679906e151f5198726b55e6100c`（本次直接修订基线）。
  - WP-07 V0.3：Commit `aa3167bd21e78e0ab7e8bbf39dac1d22437eb0d5`，Blob `3f46b60a5f29a6b4caea51d7528f67c9a8b459c2`。
  - WP-07 V0.2：接手 HEAD `24dd254b59ee155c081fb82dc3f820b5475d6de1`，Blob `1789813e31c12a1a95dc476dd061fce2e57a6f5a`，Codex 第二轮报告 Blob `e5ab7a9bac21e0d40fbec37748a89ae6c1bf6b11`
  - WP-07 V0.1：Commit `c2fce8a22ef23dd592c4821940e9a6b5586c1ff8`，Blob `c0420b815ecdd2dfbf9f321bc899ffe8a313a3ed`
  - Codex 技术审查：Commit `a42f673cbefa7bf4dfca0fa4f65c361d207f6548`，Blob `9d68dc46dd49004a236e9975a92e4a1cc579aa29`
  - ChatGPT 独立复核：Commit `0d71dfd4068ff04888941545f8aeff273349094a`，Blob `0dd3e0b3ae75e034a603b13836a4b144050f2c4f`
- **冻结/接受输入**：P01-02 V0.2.7、P01-03 V0.3-R2、WP-02 V0.2 R1、WP-03 V0.3、WP-04 V0.2-R1、WP-05 V0.2 R3、WP-06 V0.4；WP-01 V0.1 仍为待 P01-04 整体审查的初稿
- **重要声明**：本文件仅重构未来 P02 候选实施任务、依赖和门禁。它不授权 P02 开发、安装/启动软件或服务、数据库连接/建库/账号/DDL/DML、模型下载/推理、外部/付费 API、Gold 访问、正式 OA 变更或合并 `main`。

> V0.3 保留 V0.1 的 29 个任务编号（A-00～A-13、B-00～B-09、C-00～C-04），不通过新增任务编号掩盖依赖问题。任务内部的子交付编号（如 A-02.1）只是同一任务的验收分项，不构成第 30 个任务。V0.1 原件和两份审查报告均保留，不覆盖历史。

---

## 1. 修订目标与核心原则

V0.1 的 29 个任务、18 项待决登记和 API-01～API-21 名义落点保留为追踪基础。本版针对 Codex 记录的 5 项 P1、4 项 P2 及 ChatGPT 独立复核结果，重构写入前置、权威失效、共享持久化、QueryRun 执行链、启用门禁、任务责任和里程碑。

### 1.1 必须满足的实施不变量

1. **先有可证明的权威状态，再开放依赖写入口。** Raw 生命周期、Source/Topic Mapping、ACL/Policy、PrincipalMapping、Claim/Scope 和 Wiki Publish 任何一个写事务，只要会改变可服务来源、权限或代次，就必须在同一权威事务中提交完整受影响闭包及失效/指针更新；不能把同步权威失效推迟到后续异步任务。
2. **异步索引清理不等于权威失效。** Lucene/向量派生索引的删除、重建、孤儿回收、恢复可异步；权威 Manifest、Epoch/Generation/Availability、当前指针和拒旧门禁必须先提交。派生清理未完成时，查询必须拒绝旧代次。
3. **第一个业务写入口前先交付共用持久化控制面。** 迁移表闭包、外键、幂等 Record/Attempt、终态 AuditEvent、TransactionalOutbox、稳定 event_key 和接收端效果去重必须有明确任务所有者、真实验证和准入门槛。
4. **API-08 是唯一普通检索 QueryRun 创建入口。** Run/InputReference 解析是先行只读能力；API-08 对一次检索创建且仅创建一个 QueryRun（包括零候选、失败结果按冻结契约归属）；API-12 只关联已存在 QueryRun；API-17 是独立受控历史专项，不混入普通 Raw Retrieval。
5. **每个 API 分支都有明确状态。** “存在任务落点”不代表接口可启用。必须区分：未暴露/禁用、冻结契约已定义的拒绝分支、候选响应待批准、允许实施但仍需专项执行授权。
6. **WP-02 的 63 张候选表完整保留。** 56 张原领域表与 7 张辅助表不得因分批而删除、合并或更改统计口径；迁移批次必须按实际 FK 父 UK、循环 FK、延后 ALTER 和完整引用闭包安排。
7. **不修改上游冻结契约。** 若实施方案需要改变 API 字段/摘要语义、状态投影、锁序或数据结构，先登记冲突并提出版本化变更，等待负责人批准；不得在 WP-07 内自行定案。
8. **所有真实测试状态保持真实。** 本版是静态规格，不代表构建、SQL、数据库、HTTP、模型、Windows、SEAL-FT、W/RACE 或性能测试通过。

### 1.2 任务状态术语

| 状态 | 含义 |
|---|---|
| PLANNED | 候选计划，未获该任务执行授权 |
| BLOCKED_BY_DECISION | 有负责人待决事项，受影响分支保持关闭 |
| READY_AFTER_GATE | 规格前置满足，但仍须负责人针对任务授权 |
| IN_PROGRESS | 已获得明确任务授权且实际开始 |
| IMPLEMENTED | 实际源码存在 |
| BUILT | 有真实构建证据 |
| TESTED | 有真实测试执行记录 |
| INDEPENDENTLY_REVIEWED | 独立审查方核验实际源码/运行证据 |
| OWNER_ACCEPTED | 负责人明确验收 |

以上状态不得相互替代。本文件编制时全部 P02 任务仍为 PLANNED 或 BLOCKED_BY_DECISION。

---

## 2. 规范性输入、优先级与版本基线

| 输入 | 固定对象/状态 | WP-07 V0.3 使用边界 |
|---|---|---|
| P01-02 | V0.2.7 冻结 HEAD `0bc14643f50d946971715ecdc9349a59d7d65605` | 权威数据、生命周期、API、权限、锁序、幂等、CAS、失效和安全不变量 |
| P01-03 | V0.3-R2 Commit `8120745c11c132034f3c2075398b558f92d0aac0` | 当前开发集输入；不包含 Gold 使用授权 |
| WP-01 | `P01_MVP_MODULE_ARCHITECTURE_V0.1.md` Blob `3a7c0ab30cb797656791f2ba89c340b1684fb934` | 模块边界和数据流；仍待 P01-04 整体审查 |
| WP-02 | `P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md` Blob `bfa8df926049c0146d8f0604d67476902b39224f` | 63 张候选表、FK/UK、事务、锁序、CAS、迁移和开放事项 |
| WP-03 | `P01_API_IMPLEMENTATION_MATRIX_V0.3.md` Blob `f42f5145b060c39a04414992c9c740335014b8e8` | API-01～API-21 请求/响应、持久化、错误、锁序和禁用门禁 |
| WP-04 | `P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.2-R1.md` Blob `bbafcf5e64c6c45d4ece727654c5b4642edc8db5` | Capability 不变量及待决角色映射；不授权实际角色 |
| WP-05 | `P01_MODEL_RUNTIME_JCS_SPEC_V0.2.md` Blob `73684ebb3f42ad41f61a7e831f8c85b3cbfedfaa` | 模型身份、Token 证据、向量/JCS、Golden Vector 和运行门禁 |
| WP-06 | `P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.4.md` Blob `3a050117f79326ad4d261147c3bd8176ca152125` | Windows、MySQL 8.4 独立实例、服务、ACL、Ollama、封存和恢复门禁 |
| R08 | `OA_AI_R08_MVP_ARCHITECTURE_PROPOSAL.md` Blob `cf2f23b1c29a47013349811af7bc9395530d122a` | 仅研究候选，不覆盖冻结/接受输入 |

优先级：正式 OA 任务书及正式约束 > 负责人已批准的 Lab 决策（L-001～L-016）> P01-02 冻结契约 > 已接受 WP-02～WP-06 > WP-01 初稿 > R08 候选研究 > 历史讨论。发生冲突必须记录并停止受影响分支，不得静默选边。

---

## 3. P02 启动总门禁（P02-G0）

任何 P02 代码任务开始前必须重新检查适用门禁；本文件和负责人批准本次 WP-07 文档修订均不满足这些门禁。

| 门禁 | 要求 | 当前状态 |
|---|---|---|
| G0-01 | WP-01～WP-09 规格齐备，P01-04 整体审查及负责人验收完成 | BLOCKED |
| G0-02 | P01-05 整体审查完成并取得负责人决定 | NOT STARTED |
| G0-03 | 负责人另行明确批准 P02 业务代码开发范围、任务、责任成员 | NOT AUTHORIZED |
| G0-04 | 核对仓库、分支、HEAD、冻结 Blob、工作树和任务范围 | 每次启动时执行 |
| G0-05 | 软件/工具链安装、服务注册/启动、路径、端口、ACL、环境变量分别授权 | NOT AUTHORIZED |
| G0-06 | MySQL 8.4 Lab 实例、服务、schema、账号、迁移、DDL/DML 和备份分别授权 | NOT AUTHORIZED |
| G0-07 | 模型名称、精确版本/digest、下载、推理后端、资源预算分别批准 | NOT AUTHORIZED |
| G0-08 | 外部 API 的供应商、数据传输、费用上限、密钥管理和调用范围批准 | NOT AUTHORIZED |
| G0-09 | WP-04 实际影响启用路径的角色/capability 待决项已裁定；否则对应分支关闭 | PENDING |
| G0-10 | Release 生命周期、成员封存及历史 InputReference 规则可验证 | PENDING |
| G0-11 | API-10 生成层保持关闭，除非未来单独批准 | CLOSED |
| G0-12 | Gold 独立隔离方案、访问责任和密钥管理获批；未批准不得接触 Gold | PENDING |

G0-01～G0-04 是 P02 总体进入门槛；G0-05～G0-12 按具体任务逐项适用。通过一个门禁不自动授权其他操作。禁止“先实施后补审批”。

---

## 4. 权威写路径、事务所有者与失效屏障

### 4.1 术语和责任边界

- **权威状态**：MySQL 中的业务根、版本、Manifest、Guard、Generation/Availability、当前指针和不可变业务事件。
- **同步权威失效**：同一业务写事务内，对完整受影响对象集合推进权威版本/代次、更新来源/主题 Manifest、清空或推进当前指针、标记 unavailable/拒旧，并写入所需审计和 Outbox。
- **异步派生清理**：在权威事务提交后，清理/重建 Lucene、向量索引、缓存、文件派生物和孤儿对象。该工作可重试，不得使旧代次重新可服务。
- **来源屏障**：对同一权威来源/主题变更与发布进行锁序串行化。使用 WP-02 已冻结的 28/28 layer/rank 顺序；不能自行增设锁层或改变排名。

### 4.2 权威写路径责任矩阵

| 权威写入口/变化 | 唯一事务所有者 | 同事务必须提交 | 依赖任务/启用门槛 |
|---|---|---|---|
| Policy/ACL/PrincipalMapping 变更或撤销 | A-03.2 | Guard、旧/新域、完整正反依赖、相关 SourceManifest/TopicGeneration/Availability、审计与 Outbox | A-02、A-03.1、B-01；WP-04 对应映射批准；未完整枚举则拒绝 |
| Raw DocumentVersion/Review/Publish/Withdraw/Relation 写入 | A-05.2 | Raw 事件、版本/审核指针、Release membership（适用时）、SourceMappingManifest、全部受影响 TopicGeneration/双指针/Availability、审计与 Outbox | A-02、A-03.2、A-04、B-01 权威闭包、O01/D-RELEASE 适用决策；未完成前写 API 保持关闭 |
| SourceTopicMapping / TopicMappingManifest 变化 | B-01 | 不可变成员历史、MappingManifest 根/hash/version、完整旧/新主题闭包、TopicGeneration/Availability、审计与 Outbox | A-02.2、A-03.1、A-04、A-05.1 Raw 根/版本只读对象；O09 未批准时对应重绑/退休后重加关闭 |
| ClaimInventory / Attestation / AmendmentScope / ScopeReview 写入 | B-02 | 两侧 Claim/Scope 权威根、历史事件、双侧投影、全部关联 TopicGeneration/Availability、审计与 Outbox | A-02～A-04、B-01；O01/F-06 未裁定时相关状态投影关闭 |
| Wiki Build / Validate / Review | B-03～B-06 | 只创建不可变候选、校验/审核事件；不得提前改变 active publication pointer | 需来源闭包完整；审核权限待决时 B-06 关闭 |
| Wiki Publish | B-07 | 来源屏障下复核全部输入、来源/权限/Scope/审核/索引与 E/N/B CAS；同事务写 Contribution、TopicGeneration 双指针、PublicationEvent、Audit/Outbox | A-02～A-05、B-01/B-02、B-03～B-06、全部发布待决关闭 |
| 派生索引清理/重建 | B-08/B-09 | 只更新派生任务/索引状态；不得替代或补做权威事务 | 必须消费已提交权威代次；失败保持 unavailable |

**重要：B-08 不再拥有同步权威失效的首要责任。** 同步失效由产生权威变化的事务所有者 A-03.2/A-05.2/B-01/B-02 完成；B-07 负责发布时的权威 CAS/双指针切换。B-08 仅负责提交后的异步派生清理、重试和一致性巡检；B-09 负责受控重建/恢复。若某写路径尚未具备完整同步失效能力，该写路径不得启用，不能依赖未来 B-08 补救。

### 4.3 Raw、权限与 Wiki 的启用次序

A-03.1 只读加载已登记 Principal、Policy/ACL 与 Guard，按当前状态计算 Capability。A-05.1 交付 Raw 根、双字节与只读校验；两者均无正式业务写权限。B-01 使用 A-02.2、A-03.1、A-04、A-05.1 建立来源与主题闭包，按 §4.5 在隔离 fixture 中证明。A-03.2 依赖 B-01 的组件验收，再实现 Policy/ACL/PrincipalMapping 写及撤销闭包。A-05.2 依赖 A-03.2、B-01、A-02.2，负责 Raw 写。B-02、B-07 接续；任一生产入口在其同事务验收与自身决策获批前关闭。

迁移身份、一次性测试装载身份、探针、应用身份分开。权限迁移同时锁旧域和新域，按 PolicyGuard→PrincipalMappingGuard；对 PolicyBinding、AccessScopeBinding、PrincipalMappingDependency 与现有权威快照做正反校验，包含 FK 隐式父锁。锁后 current-read 发现闭包变化即整笔回滚重取。失效与权威源/策略/映射的新版本、审计、适用 Outbox 同事务；B-08 只在提交后清理派生索引。

Raw BM25 可先在批准的只读开发 fixture 上验证，不得把该验证当成 API-08 已开放或完整 A/B/C/D 实验。

### 4.4 Wiki Publish 的前置屏障

B-07 不得早于以下所有能力：

1. A-02 的完整迁移、共享写控制面和真实事务验证；
2. A-03.2 Policy/ACL/PrincipalMapping 撤销与全主题同步失效；
3. A-05.2 Raw 生命周期写入与来源失效闭包；
4. B-01 TopicMapping/SourceMapping 权威变更与全主题同步失效；
5. B-02 Claim/Scope 双侧写入与全主题同步失效；
6. B-03 Snapshot 根、Entry、Ref 双向一致性；
7. B-04 候选 artifact/索引；
8. B-05 ValidationEvent；
9. B-06 有效 ReviewEvent 与批准角色；
10. API-07 的 sourceManifestHash / Snapshot root 摘要语义、Release 摘要冲突、D-API03-01 expectedGeneration 等全部待决项已解决。

在以上门禁未全部满足前，API-07 不得暴露成功发布路径。不能用“先发布，后由 B-08 失效”作为过渡方案。

### 4.5 首次非空闭包引导与两层验收

**环境与授权。** Codex（B-01）设计并交付可重复、版本固定的 fixture 装载清单和一次性测试入口。负责人分别批准隔离 Lab 验证实例身份、临时 schema、测试主体、装载命令及 DML 范围、输入树/哈希、清理与证据范围。A-02.1 先验证连接与完整 FK/UK，A-02.2 的共享事务组件就绪；测试身份限本次 fixture schema，禁用正式业务 HTTP、外部副作用和生产凭据，禁止访问正式 OA、Gold 或未授权 Manifest。未获批准只可编制规格。

**第一层（B-01 组件验收）。** 在空测试 schema 内由受控装载器按父→子和延后 FK 已生效的顺序，使用获准的合成样本建立两个独立权限域及 Principal、membership、Policy/ACL/Guard，写稳 Raw/Canonical 字节后装载 LogicalDocument/DV/章节/证据；建立三个主题（两主题共享一来源，第三无关）、至少两个来源版本、映射版本与历史、初始 unavailable 代次。先建获准父根，再使用 B-01 共用校验与事务路径建立 Topic/Source 出入关系及 JCS 根；核对固定八数组、排序、前后版本/hash、不可变历史、旧新域/成员与双向集合。若需候选/旧发布形状，使用明确授权的隔离 fixture 预置合规根/Entry/Ref 和代次关系，走同一约束/校验，不经 B-07 正式接口发布。装载不能关闭 FK、插入不合法状态、伪造 Release 或用测试身份获得正式写能力；尚未批准的 Release、状态投影以非生产形状测试共用算法，不冒充真实可服务结果。若无法构造符合上游的测试状态，相应路径停用。测试覆盖空闭包、非空共享来源、迁出/迁入、撤销差集、双向漏项/多项/错绑、锁后变化回滚重取。保留期望集合、实测差集和事务证据；只跑空集不退出。

**第二层（各入口集成验收）。** A-03.2、A-05.2、B-02、B-07 各由自己的事务所有者，在分别获批的业务形状中接入已验闭包组件，验证并发撤销与发布、Claim/Scope 双投影、Release 成员、双指针/Availability、无关主题不变和失败整笔回滚。跨入口发布竞争是 M5 集成证据，不是 B-01 先决。未签发生产启用授权前，测试入口只在隔离环境使用。

## 5. 共用持久化与迁移交付（A-02 强制拆分）

### 5.1 WP-02 63 张表完整清单

WP-02 的物理候选口径是 **56 张原领域表 + 7 张辅助表 = 63 张**。下列名称作为迁移闭包清单，不代表本版批准 DDL 执行或变更表结构。

**原 56 张领域表：**

1. `dataset_release`
2. `logical_document`
3. `document_version`
4. `document_relation`
5. `document_review`
6. `section_version`
7. `evidence_anchor`
8. `access_scope`
9. `access_scope_member`
10. `access_scope_binding`
11. `acl_version`
12. `policy_guard`
13. `policy_version`
14. `policy_definition`
15. `policy_binding`
16. `principal_mapping_guard`
17. `principal_mapping_domain`
18. `experiment_principal`
19. `principal_membership`
20. `principal_mapping_dependency`
21. `source_mapping_manifest_snapshot`
22. `topic_mapping_manifest`
23. `source_topic_mapping`
24. `topic_mapping_manifest_snapshot`
25. `claim_inventory`
26. `claim_inventory_section`
27. `claim_inventory_claim`
28. `claim_inventory_attestation`
29. `amendment_scope`
30. `amendment_scope_entry`
31. `amendment_scope_evidence_ref`
32. `scope_review_event`
33. `wiki_page`
34. `wiki_build`
35. `build_source_snapshot`
36. `build_source_snapshot_entry`
37. `build_source_ref`
38. `wiki_contribution`
39. `topic_generation`
40. `search_index_generation`
41. `chunk_record`
42. `model_artifact`
43. `embedding_record`
44. `experiment_config_version`
45. `approved_scenario`
46. `approved_scenario_revocation_event`
47. `query_input_reference`
48. `experiment_run`
49. `query_run`
50. `retrieval_candidate`
51. `evidence_use`
52. `idempotency_record`
53. `idempotency_attempt`
54. `publication_event`
55. `audit_event`
56. `transactional_outbox`

**7 张辅助表：**

57. `release_version_member`
58. `source_topic_mapping_version`
59. `build_snapshot_source_version`
60. `wiki_build_validation_event`
61. `wiki_build_review_event`
62. `wiki_evidence_reference`
63. `raw_lifecycle_event`

不得将辅助表排除在迁移、备份、FK、审计和验收口径之外。完整列/键/FK 定义以 WP-02 Blob 为唯一来源，本表仅用于确认迁移清单闭包。

### 5.2 A-02.1｜迁移批次、FK 闭包和连接身份

按 WP-06 独立 MySQL 8.4 方案，旧 MySQL81 不参与。首次引导、迁移器实际连接、应用池逐物理连接及只读探针分别验证，连接失败不回退。操作分别授权；DDL 部署验收不预设兼容结果。

| 批次 | 逐表归属（§5.1 编号） | 允许动作 |
|---|---|---|
| DB-00 | 1–2、8–20、52 | 建表、列、PK/UK；未齐父表的 FK 延后，零写入口 |
| DB-01 | 3–7、21、57、63 | 同上 |
| DB-02 | 22–32、58 | 同上 |
| DB-03 | 33–40、54、59–62 | 同上 |
| DB-04 | 41–51 | 同上 |
| DB-05 | 53、55–56 | 到齐 63 张；统一安装 FK 并核对后才可确认物理门禁 |

本候选采用全量建表后统一 ALTER 的保守排期，批次仅切分物理准备；不以临时缺 FK 的 schema 启用业务、fixture 或模型写入。所有 parent PK/UK 先存在；在全表后先补非循环 FK，再按 WP-02 §6 安装循环约束：DV/Review/Inventory/Attestation，Relation/Scope/ScopeReview，WikiPage/Build/Snapshot/Validation/Review/Generation/Index，Record/Attempt/Audit。当前可空指针最后挂 FK；保留 RESTRICT、生成列与同序复合引用。不得关闭 FOREIGN_KEY_CHECKS。任一 ALTER 失败保持隔离，记录已应用迁移，按获批方案重新初始化独立测试库或恢复；不能用“DDL 事务自动整体回滚”作为恢复依据。所有批次以附录 A 核对并以获批 MySQL 的真实验证为退出。

### 5.3 A-02.2｜首个写入口前的共享事务控制面

在任何 API-01/02/03/04/05/06/07/08/11/12/15/16/17/18/19/20/21 的权威写或执行事实持久化入口启用前，必须有由 Codex A-02.2 唯一维护的共享控制面交付（API-08/17 持久化执行事实时必须按 WP-03 §2.5 领取 Record/Attempt，API-12 获准写入后也受同一全局协议约束），至少包括：

- **IdempotencyRecord**：幂等键、请求摘要、状态、租约/所有者、回放结果和冲突语义；same key/different hash 按冻结契约拒绝。
- **IdempotencyAttempt**：唯一 current processing Attempt、租约/重试/abandoned 语义、终态状态和 Attempt 历史；唯一性约束按 WP-02 生成列/UK 设计实现。
- **Outcome AuditEvent**：成功/失败终态与 Record/Attempt 的复合身份一致，恰一条终态审计；业务事务失败后的失败审计遵循冻结事务边界。
- **TransactionalOutbox**：业务状态、Audit、必要发布事件和 Outbox 在规定事务内原子提交；Outbox 不得用“稍后补写”替代事务一致性。
- **稳定 event_key 与接收端去重**：发送端可至少一次重投；接收端以稳定 event_key 保证效果幂等。没有接收端去重能力的外部副作用保持关闭。
- **恢复协议**：锁序始终 Record→Attempt→Guard→业务实体→事件；恢复在确认旧业务事务已回滚或未开始且释放 Record 锁后才可接管。若已提交则只回放其终态。RACE-15-D 的断言纳入该任务退出条件。

**首个写入口**是最早任何可能持久化业务状态、生命周期、映射、审核、Scope、Build、Review 或 Publication 的 API。A-02.2 不通过，相关写 API 一律关闭。不能把幂等/审计/Outbox 推迟给 B-09，也不能把异步投递当作业务事务已提交的证据。

### 5.4 A-02 退出条件

- 63 张表逐项对账，7 张辅助表与外键闭包无遗漏；
- 每批 FK 父键、循环 FK 和延后 ALTER 有静态清单及真实实例验证证据；
- 不关闭 FK、不降低唯一性、不更改 WP-02 统计口径；
- 迁移、运行、引导和只读连接身份分别可验证；
- 共享幂等/Attempt/Audit/Outbox/event_key/接收端去重有明确交付、故障断言和 RACE-15-D 证据；
- 真实 MySQL DDL、事务、锁、死锁、回滚、连接池重连测试通过；仅静态解析不能标记 A-02 完成。

---

## 6. Run、QueryRun 与证据链

### 6.1 A-12.1｜只读解析；A-12.4｜API-11 写入

A-12.1 只读解析真实 Run/config/InputReference，与当前受保护 PrincipalMapping、服务端配置时点、显式范围及已证明不可变封存的 Release 绑定。普通路径按 WP-03 的 Principal + group 唯一 Run 和同 Release 开发域的 exact-utf8-v1 摘要唯一输入；零条 404、多条 409，随后检查权限，不选最近记录，不跨库猜测，不创建任何行。

A-12.4 由 Codex 独占 API-11 命令服务和 ExperimentRun 写入。首次 Run 依赖 A-05.2 的获准 Release 装配/封存、受控配置版本、开发域引用与角色；如采用已有获准封存 Release，先验证其真实装载与摘要，不推断状态枚举。A-12.4 负责受控实验配置与开发域引用准备/对账（按已批准的供给与操作授权，不增加 API），禁止私自装载 Gold 或造占位 Run。保护 PrincipalMapping 和权威父行，按 WP-03 验证 Release、config 版本/hash、服务端 asOf、group、模型作用域、代码 OID 和调用 capability。共享写控制面保证 ExperimentRun、成功 Outcome/Audit 与结果引用原子；同键同摘要回放、异摘要拒绝，失败按 WP-03 终态审计且不留下 Run 或部分父绑定。唯一 Run 是读取侧按契约校验的条件，禁止为简化运行增加 UK 或改选最近一条。

### 6.2 A-10 / A-12.3｜QueryRun 与既有全局幂等协议

A-10 独占 API-08 普通 QueryRun 创建；A-12.3 独占 API-17 历史 QueryRun 创建。两个持久化入口均继承 WP-03 V0.3 §2.5 的标准 HTTP `Idempotency-Key`，使用 A-02.2 的共享控制面。保留原 API 路径及请求 JSON，客户端无需执行 ID。请求唯一键为已认证的 `(principal_id, operation, idempotency_key)`，普通与历史使用各自规范 operation；`request_hash` 按 WP-03 覆盖规范操作、目标路径参数及影响业务的请求字段/字节与期望值，编码与 Golden Vector 仍走上游批准。不得以 query_hash 或输入文本摘要替代。不同键在相同作用域内是不同请求，相同输入不合并；操作/Principal 不同的键互不共享。

| 同一作用域的现有 Record | 行为 |
|---|---|
| 同 key、不同 hash | 按 §2.5 返回 409 IDEMPOTENCY_CONFLICT，不领取 Attempt。 |
| 同 hash、processing | 普通重试返回既有 409 IDEMPOTENCY_IN_PROGRESS。只有满足下述租约恢复条件的控制事务可接管。 |
| 同 hash、succeeded | 读取不可变 result_ref，重验可见性，复用已提交结果；不重跑检索或新建 Attempt/QueryRun。 |
| 同 hash、retryable_failure | 仅操作策略允许、hash 相同且预算有余才领取新 Attempt；否则按既有失败处理。 |
| 同 hash、terminal_failure | 返回已持久化终态，绝不领取新 Attempt。 |

#### 6.2.1 从预约、预创建 QueryRun 到原子终态

1. **请求、预约与 Attempt。** 先认证及解析严格 JSON、操作和标准 Header；缺键按 WP-03 既有 400。通过基本校验后，在短控制事务按 Record→Attempt 预约，依作用域唯一键处理竞争，同事务登记唯一 processing Attempt、current_attempt_id、attempt_count 和租约。每个 Attempt 的 attempt_id 由服务端分配且全局不重复于其他 Attempt；对 API-08/API-17，**query_run_id 固定等于该 Attempt 的 attempt_id**。两列均为 WP-02 已有稳定身份类型 I；这是应用层 1:1 身份映射，不新增字段、表、FK、API 请求字段或 ID 生成器。由于 API-08/API-17 是唯一 QueryRun 创建入口，API-12 只关联既有 QueryRun，API-10 当前禁用且明确不建立生成 QueryRun，因此该映射覆盖所有当前创建路径。每个 Attempt 至多对应一条 QueryRun；不同 Attempt 使用不同 QueryRun。不得按 query_hash 合并不同幂等请求。replay_safe 按批准的操作策略及实际副作用决定，不能证明安全时不得按可重放处理。
2. **受保护预检。** 按 §2.6 先核对 Record、当前 Attempt、hash、处理归属与租约，再取 Guard 和所需父行。API-08 按 §6.1 验唯一 Run、获准封存 Release、服务端配置/时点及同一 Release 的唯一受权 InputReference。API-17 先在场景父保护下核对唯一有效 ApprovedScenarioVersion、撤销事实、evaluator 与正文权，再核对该场景绑定的唯一 Run、封存 Release 和真实 InputReference；开发域须同 Release，Vault 独立获批才解引用。预检拒绝不创建 QueryRun；已预约失败按第 6 步处理。
3. **检索前持久化 QueryRun。** 仅在预检全部通过、唯一 Run/InputReference 和权限已确认后，服务端取 queryRunId=当前 attempt_id。进入检索前执行独立短权威事务：首锁 Record、次锁当前 Attempt，核验 request_hash、current_attempt_id、processing 状态及租约归属；按 WP-03 §2.6 取得本次必要 Guard/父行并 current-read 复核 Run、InputReference、配置、场景、Principal、权限和代次。若同一 query_run_id 已存在，必须核对其全部父身份、query_mode、Principal 与当前 Attempt 一致；完全一致且 completed_at IS NULL 才允许继续，缺失可插入，错绑/已终态/重复均 fail closed。首次插入表 49，写真实 run_id、query_input_ref_id、config_version_id、scenario_version_id（适用时）、query_mode、as_of、as_of_source、principal_id、principal_mapping_version、generation_snapshots_jcs、query_canonicalization_version、可验证的 query_hash/resolved_payload_sha256/replayability/dereference 字段及 started_at；尚无最终结果时 result_class、failure_code、final_revalidation_result、completed_at 等保持符合 WP-02 可空约束的未完成形状。**该事务必须在任何检索、索引、模型或外部 IO 开始前提交**。QueryRun 以 completed_at IS NULL 表示执行尚未终结；执行归属由同 ID 的 processing Attempt 权威确定，不增加 QueryRun 状态列。QueryRun 不是新增的独立全局锁层：其创建/更新只能在已按 WP-03 §2.6 取得 Record→Attempt 及所需前序权威锁后进行，Attempt 所有权串行化该 QueryRun；禁止先锁 QueryRun 再取 Record/Attempt，也不得改变 WP-02/WP-03 既有锁序。若 QueryRun 插入提交结果未知，必须先确认旧事务真实结束并重新取得 Record→Attempt 锁，再按 query_run_id=attempt_id current-read：存在且父身份匹配则复用该未完成行，不存在则插入；不得猜测或生成第二个 ID。
4. **执行。** QueryRun 预创建事务提交后，释放全部数据库事务锁，再按已获准的 BM25/Dense/Wiki 范围执行检索并形成候选和证据引用。不得跨检索、模型、索引或外部 IO 持有业务事务锁；候选和 EvidenceUse 暂存于进程内，不提前写权威结果。空候选仍是合法执行结果。恢复后的新 Attempt 使用自己的新 attempt_id/query_run_id，不继承旧 Attempt 未提交的候选。
5. **最终成功事务。** 重新发现闭包，首锁 Record、次锁该 Attempt；校验 hash、current_attempt_id、processing 与租约归属，旧执行者失去归属即不得写入。按冻结全序取得 Guard 和资源，current-read 复核 Principal/权限、Run/Input/Release/配置、来源、证据及代次。API-17 再核对场景、撤销事实、evaluator 及输入域。必须先定位并核验同 ID 的既有未完成 QueryRun，禁止首次 INSERT 或改用其他 query_run_id。复核后同一事务更新该 QueryRun 的最终复核、结果类别、耗时、Token/成本及 completed_at；插入实际 RetrievalCandidate/EvidenceUse；写唯一 outcome AuditEvent；将 Attempt 置 succeeded 并写完成时间/outcome 引用；将 Record 置 succeeded，result_ref 精确指向该 QueryRun ID；以及适用审计和其他冻结写入。如确有获准外部副作用，只同事务追加必要 Outbox，提交后投递。以现有表 49/50/51 的 PK/FK 与候选 (query_run_id,rank) UK 约束关联；按表 52/53/55 的复合 FK 和条件唯一键绑定 Attempt/Audit，附件行按父键存在顺序写。QueryRun 更新、候选/证据、Attempt/Record 成功终态必须同一事务提交；结果只有提交后可返回。
6. **失败与失败 QueryRun。** 预检阶段（QueryRun 尚未创建）发生确定性拒绝或依赖失败时，不创建 QueryRun；在 WP-03 允许的失败控制事务按 Record→Attempt 写唯一失败 Outcome、Attempt/Record 对应失败终态及完成时间。QueryRun 已创建后发生检索失败、最终复核拒绝、死锁、超时或闭包漂移时，权威结果事务整体回滚；随后在独立短控制事务按 Record→Attempt 核验同 hash、当前 processing 归属及 QueryRun ID=attempt_id。若该 Attempt 仍为当前所有者，则将既有 QueryRun 写入失败结果（result_class='failure'、failure_code 为该次真实失败码、completed_at 为服务端时间；保留真实 started_at、输入身份和已验证快照），并与 Attempt/Record 失败状态、唯一 outcome AuditEvent 同事务提交。retryable_failure 的 QueryRun 是该失败 Attempt 的不可变历史；后续获准重试领取新 Attempt，并在其预检通过后创建新的 QueryRun。terminal_failure 不再重试。旧执行者已失去归属或 Attempt 已终态时必须 no-op，不得改写 QueryRun。确定性拒绝、不可见、撤销、失权或代次漂移不得返回旧正文。
7. **完成行不可变与重放。** QueryRun 一旦 completed_at 非空即成为该 Attempt 的不可变执行记录；禁止覆盖已完成的失败 QueryRun、把失败改成功或用重放重写历史。Record succeeded 的 result_ref 必须等于成功 Attempt 的 query_run_id；重放从 Record.result_ref 读取原 QueryRun，并按 WP-03 §2.9 重新核验当前可见性。缺失、错绑、不唯一或 Record/Attempt/QueryRun 终态组合不一致均 fail closed，不得重新检索补齐。空候选成功仍写 QueryRun.completed_at、合法 result_class 和成功 result_ref。

#### 6.2.2 result_ref、跨进程重放与可见性

API-08/17 的 QueryRun 在检索前持久化，且 query_run_id=创建该执行的 attempt_id。该映射使当前 Record.current_attempt_id 可在 processing 阶段唯一定位当前 Attempt 对应的 QueryRun，无需新增 WP-02 列或辅助表；Record.result_ref 只在 succeeded 时写入，且必须等于成功 QueryRun ID。API-08/17 的成功 result_ref 使用现有 Record 字段定位已提交的唯一 QueryRun 主键，由已验证的 operation 解释。

重放时按同一作用域和 hash 读取该 Record、succeeded Attempt 与 result_ref 指向的原 QueryRun；复核 query_run_id=成功 Attempt.attempt_id、Run/Input/config/scenario/Principal/query_mode 等父身份及 QueryRun.completed_at/result_class，按 WP-03 §2.9 以新鲜权威状态复核原结果可见性，必要时拒绝交付，保持原历史记录不变。数据库最终成功事务已提交而响应丢失时，跨请求、跨进程用标准 Header 命中原 result_ref，不重跑检索、不新建 Attempt/QueryRun、不重复写候选、EvidenceUse、AuditEvent 或 Outbox。引用缺失、错绑或不唯一依现有一致性/依赖错误关闭，禁止重新检索补齐。

不同 Idempotency-Key 即使 query_hash 相同，仍创建不同 Record/Attempt/QueryRun；同一 Key 的 retryable_failure 若按既有策略领取新 Attempt，则新 Attempt 使用新 query_run_id，旧失败 QueryRun 保留为不可变历史；terminal_failure 不领取新 Attempt。API-12 获批后只能通过 executionRef 回填其绑定的既有 QueryRun，不得因 API-12 自身幂等 Attempt ID 而创建或替换 QueryRun。

#### 6.2.3 崩溃及不确定提交

| 发现状态 | 处理 |
|---|---|
| 预约后、预检前崩溃，尚无 QueryRun | 确认旧事务真实结束并取得 Record→Attempt 锁。按租约、replay_safe 与预算规则决定恢复；若可重放，旧 Attempt 按冻结规则 abandoned 并原子创建新 Attempt，新 Attempt 重新预检；QueryRun 只在新 Attempt 预检通过后、检索前创建。不可安全重放或预算耗尽则直接终态失败，不创建 QueryRun。 |
| QueryRun 预创建提交未知 | QueryRun 插入事务与 Record→Attempt 锁同生命周期。恢复者必须先证明旧事务已结束并实际取得 Record 锁，再按 query_run_id=旧 attempt_id current-read。存在且父身份匹配、completed_at IS NULL，表示预创建已提交；不存在表示未提交，可在当前合法 Attempt 继续创建。错绑、已完成但 Record/Attempt 仍 processing、或父身份不一致均为完整性故障，fail closed。不得在旧事务仍在途时判定“不存在”或接管。 |
| QueryRun 已创建，检索未完成或检索已完成但最终事务未提交 | QueryRun 是旧 Attempt 的持久化开始记录，但未提交的候选不是权威结果。租约恢复按 WP-03 §2.5；若可重放，旧 QueryRun 在同一恢复控制事务中写 result_class='failure'、failure_code='ATTEMPT_ABANDONED_FOR_REPLAY'、completed_at，并与旧 Attempt=abandoned、唯一 Outcome、新 Attempt=processing、Record 当前指针/计数/租约原子提交。新 Attempt 取得新 query_run_id，重新预检并在检索前创建新 QueryRun。 |
| 最终成功事务提交结果未知 | 成功事务原子更新 QueryRun.completed_at、候选/EvidenceUse、唯一 Outcome、Attempt=succeeded、Record=succeeded/result_ref。恢复者取得 Record→Attempt 锁后若 Record=succeeded，核对 result_ref=Attempt.attempt_id=QueryRun.query_run_id 且 QueryRun 已完成，按原结果重放；若 Record/Attempt 仍 processing 且 QueryRun.completed_at IS NULL，则最终事务未提交，按上一行恢复；任何混合终态均为一致性故障。 |
| 不可安全重放或预算用尽 | 按 WP-03 §2.5 在同一控制事务将旧 Attempt 与 Record 置 terminal_failure，指针留在旧 Attempt，写唯一 Outcome 与 RECOVERY_NOT_REPLAY_SAFE 或 RETRY_BUDGET_EXHAUSTED。若旧 Attempt 已有未完成 QueryRun，则同时将其 completed_at 写入并设置 result_class='failure'、failure_code 为相同恢复终态码；若预检前尚无 QueryRun，则不创建。不得先置 abandoned，不建后继 Attempt。 |
| 已成功提交或旧 Attempt 已终态 | 成功只复用已提交 result_ref；retryable_failure 仅按既有资格领取新 Attempt；terminal_failure 返回已持久化终态；abandoned 旧 Attempt 永不复活。迟到控制事务核验当前指针，不能覆盖后来结果或已完成 QueryRun。 |

全局协议覆盖请求跨进程关联和已提交结果恢复，也覆盖检索前已持久化的 QueryRun 执行身份。它不保证从未提交的外部检索步骤可断点续跑；缺乏安全证明时沿用既有不可重放终态。QueryRun 的失败/abandoned 记录只表示对应 Attempt 的执行事实，不构成成功检索、候选或证据；未提交候选不得恢复为成功结果。租约、预算、退避和 request_hash 编码仍按 WP-03 待决参数独立批准。

#### 6.2.4 QueryRun 生命周期验收断言（新增规格，不代表已执行）

后续 WP-08/WP-02 实际测试应至少验证以下断言；编号沿用既有 W12、RACE-15 系列，不创建新的冻结测试编号：

- 同一 Attempt 的 `query_run_id=attempt_id)，最多一条 QueryRun；任意父身份错绑或 ID 不相等均 fail closed。
- Run/InputReference/场景/权限预检失败时，不存在 QueryRun；预检通过时，QueryRun 必须在首个检索/索引/模型 IO 前已提交。
- QueryRun 预创建提交未知时，恢复必须等待旧事务结束并取得 Record→Attempt 锁；存在未完成行则复用，不存在才可插入，禁止第二个 ID。
- 最终成功提交时，只更新既有 QueryRun；QueryRun.completed_at、候选/EvidenceUse、唯一 Outcome、Attempt.succeeded、Record.succeeded/result_ref 原子全成全败。
- 空候选仍有已完成 QueryRun 和成功 result_ref；候选行数为零不等于没有 QueryRun。
- QueryRun 创建后失败时，QueryRun 失败完成字段与 Attempt/Record 失败终态及唯一 Outcome 同一控制事务提交；预检前失败不得补造 QueryRun。
- retryable_failure 后新 Attempt 使用新 QueryRun ID，旧 QueryRun 不变；terminal_failure 不产生新 Attempt/QueryRun。
- 可重放崩溃恢复时旧 QueryRun 以 abandoned-for-replay 失败事实结束，新 Attempt 使用新 ID；不可重放或预算耗尽时旧 QueryRun（若存在）、旧 Attempt 和 Record 一起终态失败。
- 最终事务提交未知时，只允许完整成功三元组（QueryRun 完成、Attempt succeeded、Record succeeded/result_ref 对齐）或完整未提交形状；任何混合状态均 fail closed。
- 同键成功重放不重新检索、不新建 QueryRun、不重复写候选/EvidenceUse/Outcome；不同 Idempotency-Key 即使 query_hash 相同仍是不同执行。

### 6.3 A-12.2｜API-12 外部补记

executionRef 未批准前外部写关闭，不承诺未批禁用错误。获准后验证服务端签发、签名/issuer/audience、时效/nonce/未消费、Run/Input/config/scenario/Principal/映射版本及执行身份；按自身规范 operation 和标准 Idempotency-Key 走 A-02.2 控制面，只关联 A-10 或 A-12.3 已合法创建的同一 PK，且按可信执行凭据与不可变父身份核实已提交来源（原执行成功时再核对其 Record/result_ref；失败终态不伪造 result_ref）；不能借用原查询的 Record、领取其执行重试或改写其终态，精确匹配的已有事实回读，受控缺失事实的补记按 WP-03 同事务验证并审计。拒绝任意客户端 ID、第二条 QueryRun、检索、执行重试和非真源结果。

### 6.4 A-12.5｜API-13、最小 CLI 与脱敏记录

Codex 负责普通 Run 读取与获批接口的最小 CLI/实验驱动，独立于 API-17 的 Vault 分支。固定代码、Release、配置、模型和 chunker/analyzer 版本，使用受控开发输入，保留版本、失败原因、queryRunId 及脱敏记录；不暴露正文、密钥、Gold 或原始 Token IDs。只调用既有获批 API，不提供旁路数据操作。退出需可重复的获批开发样例、空候选/失败记录和授权反例，格式/分页服从 WP-03。真实验收另行授权。

### 6.5 A-11｜Raw 与 Wiki 证据

A-11.0 为 Raw 不可变坐标、hash 和受权证据引用部件，先于 A-10；A-11.1 是完整 Raw API-09 detail 与响应前复核，在 A-10 的持久化证据就绪后验收。A-11.2 是 Wiki API-09，依赖 A-11.0、B-03 和 B-07 的已发布指针，对根/Entry/Ref、Contribution/Build 及所有来源复核。A-10.W 扩展 Wiki 检索，继承同一 A-10 QueryRun 所有者，不另外创建记录。原文/摘要/坐标/权限或代次失败时按 WP-03 拒绝，不泄露证据正文。

## 7. 29 个实施任务目录（编号保持不变）

本节给出每个任务的唯一责任、交付边界、关键依赖和启用条件。候选文件范围仍按 V0.1 对应任务路径；本节没有授权创建任何代码文件。

### 7.1 P02a｜Raw 与 Retrieval 后端

| ID | 任务及唯一责任 | 交付/范围 | 关键依赖与关闭条件 |
|---|---|---|---|
| A-00 | 实施准入/基线核验；负责人批准，ChatGPT 核对 | 授权清单、仓库/分支/Blob、回滚/停止记录 | P02-G0；不满足即停止 |
| A-01 | Lab 后端骨架；Codex | Spring Boot 工程、配置隔离、统一响应、健康探针、构建证据 | A-00；工具链/启动授权 |
| A-02 | 迁移与共享持久化底座；Codex | A-02.1 63 表迁移/FK 闭包；A-02.2 幂等/Attempt/Audit/Outbox/event_key/去重；连接身份与真实事务证据 | §5；A-00/A-01 授权引导，按 §8.1 分项，A-02.2 首写前；G0-06 |
| A-03 | Principal/Capability/Policy/PrincipalMapping；Codex | A-03.1 Principal/Guard/Capability 只读基础；A-03.2 Policy/ACL/PrincipalMapping 写路径、完整正反依赖及同事务全主题同步失效 | §8.1：A-03.1 只读；A-03.2 在 B-01 完整组件和 A-02.2 后；角色未批关闭 |
| A-04 | JCS/Hash/内容身份；Codex | StrictJsonPrevalidator、JCS、SHA-256、字节级 Golden Vector 集成 | A-01；持久化依赖 A-02；库/版本待批时写路径关闭 |
| A-05 | Raw 存储与生命周期；Codex | A-05.1 Raw 根/内容双字节/Hash/只读准备；A-05.2 Raw 写 API、Release/Review/Relation 与完整来源/主题同步失效 | §8.1：A-05.1 不依赖 A-03.2；A-05.2 等 B-01/A-03.2/A-02.2 与相关门禁 |
| A-06 | Chunk 规范化/分块；Codex | Chunker Profile、章节/坐标映射、确定性摘要；与 ModelArtifact 解耦 | A-04/A-05.1；参数须批准；R08 384/0 仅候选 |
| A-07 | Embedding Runtime；Codex | 模型适配、真实执行身份、Token 证据、模型失败语义 | A-06；WP-05/06、SEAL-FT-01～12 适用验收，G0-05/07/08；安装、具体下载、推理及资源各须授权 |
| A-08 | Dense 检索；Codex | Float32 向量、模型空间隔离、exact cosine 与重建 | A-02.1/A-07；只消费同一经批准的 ModelArtifact 及可验证实际执行/Token 证据；不足标记 not_reproducible，model_input_token_count 与 token_sequence_sha256 均为空，禁入精确统计及可复现持久化/索引 |
| A-09 | BM25 检索；Codex | Raw BM25 派生索引、Analyzer/版本、重建 | A-05.1/A-06；Lucene 版本/许可证批准；只读 fixture 可先做 |
| A-10 | API-08 Retrieval Orchestrator 与唯一 QueryRun 创建；Codex | A/B/C/D 受控路由、候选预算、API-08 唯一 QueryRun、查询前/响应前权威复核 | 见 §6 与 §8.1；共有 A-10，Dense 后加 A-10.D，Wiki 后加 A-10.W，合法 BM25-only 不依赖 A-08 |
| A-11 | API-09 Evidence Builder；Codex | A-11.0 证据部件；A-11.1 Raw detail；A-11.2 Wiki detail 与全来源响应前复核 | 见 §6.5 与 §8.1；证据基础先于 A-10；Raw detail 后验；Wiki 等 B-03/07 |
| A-12 | Run/InputReference/历史专项；Codex | A-12.1 只读解析与 Release 门禁；A-12.2 API-12 executionRef 关联（默认关闭）；A-12.3 API-17 历史专项；A-12.4 API-11 Run 创建；A-12.5 API-13/CLI | 见 §6/§8.1；.1 只读，.4 负责 API-11，.2 只补记，.3 历史创建，.5 API-13 与 CLI |
| A-13 | API-10 生成门禁；Codex 仅做已批准禁用契约的最小处理 | 生成能力关闭记录、路由/权限/零调用验证 | API-10 未获独立批准；不承诺候选 423 或其他未批响应，不安装/调用 provider |

### 7.2 P02b｜Wiki 生命周期与失效闭环

| ID | 任务及唯一责任 | 交付/范围 | 关键依赖与关闭条件 |
|---|---|---|---|
| B-00 | P02a 输出与 Wiki 入口核验；ChatGPT 组织、Codex 提证据 | 前置审查、缺陷和允许启用 API 清单 | §8.1；A-05.2/B-01/A-10/A-11.1 的适用能力及 M3 独审；不等待 Wiki Evidence |
| B-01 | Source/Topic Mapping 权威投影；Codex | Manifest 根/hash/version、成员历史、旧/新闭包枚举、同事务 TopicGeneration/Availability 同步失效 | §4.5/§8.1；A-02.2、A-03.1、A-04、A-05.1；O09 未批路径关闭 |
| B-02 | Claim/Attestation/Scope/Review；Codex | Inventory/Attestation、Scope 双投影、历史事件、同事务所有关联 Topic 同步失效 | §8.1；B-00、B-01、A-05.2/A-03.2；O01/F-06/角色门禁 |
| B-03 | API-04 Build/Snapshot；Codex | WikiBuild、Snapshot 根、Entry 规范化物化、Ref 派生索引；双向差集校验 | §8.1；B-01/02、A-02.2、A-11.1；完整权威闭包及 API-04 门禁 |
| B-04 | Wiki 内容/候选索引；Codex | 候选 artifact、hash、SearchIndexGeneration；非生成路径优先 | B-03/A-06/A-09；按已批准非生成路径先做；依赖模型才等 A-07/08 与证据门禁 |
| B-05 | API-05 Validate；Codex | 不可变 ValidationEvent、校验摘要/当前指针 | B-03/B-04；幂等与 FK 约束 |
| B-06 | API-06 Review；Codex | ReviewEvent、审核人与创建人分离、当前审核指针 | B-05；WP-04 审核角色批准；无权则关闭 |
| B-07 | API-07 Publish；Codex | 来源屏障、全来源/权限/Scope/Release/索引复核、E/N/B CAS、Contribution/双指针/Event 同事务 | A-02～A-05.2、B-01/B-02/B-03～B-06；全部待决关闭；不可依赖 B-08 补权威失效 |
| B-08 | 派生失效清理；Codex | Lucene/向量/缓存/派生对象清理、可重试队列、旧代次不可服务证明 | A-03/A-05/B-01/B-02/B-07 权威事务已交付；本任务不得承担同步权威失效 |
| B-09 | Rebuild/IndexGeneration/恢复；Codex | 派生重建、崩溃恢复、巡检、孤儿处理 | B-04/B-07/B-08；WP-06 SEAL-FT 真实故障注入通过；文件账本未通过不得启用 |

### 7.3 P02c｜最小 UI 与集成

| ID | 任务及唯一责任 | 交付/范围 | 关键依赖与关闭条件 |
|---|---|---|---|
| C-00 | API/UI 范围冻结；Antigravity | 仅对已稳定且获准 API 定义页面、DTO、字段白名单、权限投影 | §8.1 C-00.R 与 C-00.W 独立 |
| C-01 | Vue 工程/会话外壳；Antigravity | Vue/TS/Vite、API client、路由、错误/traceId | A-01；批准工具链、独立 Lab 会话；具体 API 接入等待各自 C-00 契约 |
| C-02 | Raw/Wiki 浏览管理；Antigravity | 已启用 Raw 和 Wiki API 的列表/详情/操作视图 | §8.1 C-02.R 与 C-02.W 分别启用 |
| C-03 | 检索/证据/实验界面；Antigravity | API-08/09/11/12/13 已批准子集、脱敏展示 | §8.1；只接已启用接口；API-12 默认不展示；Gold 不可见 |
| C-04 | 集成回归；Antigravity 集成唯一责任人 | E2E、DTO/错误/权限/失效回归证据 | §8.1；C-04.R 与 C-04.W 分别验收；WP-08 测试执行另行授权 |

**唯一文件责任原则：** Codex 唯一负责后端源码、迁移和后端 DTO 实现；Antigravity 唯一负责前端源码及消费端类型；WP-03 已批准 API 矩阵是传输语义真源。DTO 变更必须先版本化修改 WP-03 并获批，不得双方各自维护不同字段表。共享配置/迁移路径一次只允许一个写入者；ChatGPT 审查固定 SHA，不与开发者自检混同。Antigravity 是前后端集成责任人；负责人是唯一批准/验收人。

---

## 8. 实施依赖与里程碑

### 8.1 同一依赖矩阵和图

下表每行的前置均为 AND，条件分支另列。内部子项仍计入原 29 项；适用的 P02-G0、§9 及 §10 门禁始终生效。§7 的交付与启用范围按此矩阵排期。仍可只规划而不批准任何分支。C-01 为共用外壳，Raw 和 Wiki 契约分别批准。A-10 共用检索实现可先用受控 fixture 验收，具体组的对外启用另过 §9。

| 子项 | 必须先完成 | 条件 |
|---|---|---|
| A-00 | P02-G0 | 适用门禁按 §9–§10 |
| A-01 | A-00 | 适用门禁按 §9–§10 |
| A-02.1 | A-01 | 适用门禁按 §9–§10 |
| A-02.2 | A-02.1 | 适用门禁按 §9–§10 |
| A-03.1 | A-02.1 | 适用门禁按 §9–§10 |
| A-04 | A-01 | 静态分项，真实持久化需 A-02.1 |
| A-05.1 | A-02.1、A-03.1、A-04 | 适用门禁按 §9–§10 |
| B-01 | A-02.2、A-03.1、A-04、A-05.1 | 适用门禁按 §9–§10 |
| A-03.2 | A-02.2、A-03.1、B-01 | 适用门禁按 §9–§10 |
| A-05.2 | A-02.2、A-03.2、A-04、A-05.1、B-01 | 适用门禁按 §9–§10 |
| A-06 | A-04、A-05.1 | 适用门禁按 §9–§10 |
| A-07 | A-06 | 可选模型，G0-07/WP-06/SEAL-FT |
| A-08 | A-02.1、A-07 | 模型消费，验证同一模型和执行证据 |
| A-09 | A-06 | 适用门禁按 §9–§10 |
| A-11.0 | A-03.1、A-04、A-06 | 适用门禁按 §9–§10 |
| A-12.1 | A-02.1、A-03.1、A-04 | 适用门禁按 §9–§10 |
| A-12.4 | A-02.2、A-03.2、A-05.2、A-12.1 | 适用门禁按 §9–§10 |
| A-10 | A-02.2、A-03.2、A-05.2、A-09、A-11.0、A-12.1、A-12.4 | 共用实现；对外 BM25-only 仅获批组，需 Dense 的组改走 A-10.D |
| A-10.D | A-10、A-08 | Dense-enabled 分支，A-10 前驱是共有基础验收，不要求 BM25-only API 已公开 |
| A-11.1 | A-10、A-11.0 | 适用门禁按 §9–§10 |
| A-12.3 | A-02.2、A-12.1、A-12.4、A-10 | 可选历史；用 A-10 共用检索部件，不调用其入口；适用 Dense/Wiki 时等对应子项及场景批准 |
| A-12.2 | A-02.2、A-12.1 | 默认关闭；executionRef 获批且至少一个可合法创建 PK 的 08/17 分支已通过后启用，只能关联实际来源 |
| A-12.5 | A-12.4 | CLI 按实际已启用能力运行，查询样例需 A-10 |
| A-13 | A-01、A-03.1 | 默认不暴露；仅获批的关闭/零调用验收 |
| B-00 | A-05.2、B-01、A-10、A-11.1 | 适用门禁按 §9–§10 |
| B-02 | A-02.2、A-03.2、A-05.2、B-01、B-00 | 适用门禁按 §9–§10 |
| B-03 | A-02.2、B-01、B-02、A-11.1 | 适用门禁按 §9–§10 |
| B-04 | B-03、A-06、A-09 | 可选模型型产物须 A-07/08、证据门禁及另行批准 |
| B-05 | B-03、B-04 | 适用门禁按 §9–§10 |
| B-06 | B-05 | 适用门禁按 §9–§10 |
| B-07 | A-02.2、A-03.2、A-05.2、B-01、B-02、B-03、B-04、B-05、B-06 | 适用门禁按 §9–§10 |
| B-08 | B-07 | 适用门禁按 §9–§10 |
| B-09 | B-04、B-07、B-08 | 适用门禁按 §9–§10 |
| A-11.2 | A-11.0、B-03、B-07 | 适用门禁按 §9–§10 |
| A-10.W | A-10、A-11.2、B-07 | Wiki 搜索；组配置需要 Dense 时另需 A-10.D |
| C-00.R | A-05.1 | 只读已获准的 Raw 子集；写按钮须 A-05.2 相关 API 独审 |
| C-00.W | B-07、A-11.2 | 适用门禁按 §9–§10 |
| C-01 | A-01 | 适用门禁按 §9–§10 |
| C-02.R | C-00.R、C-01 | 适用门禁按 §9–§10 |
| C-02.W | C-00.W、C-01 | 适用门禁按 §9–§10 |
| C-03 | C-01、A-10、A-11.1、A-12.5 | API-12/17 默认不进入 UI；Wiki 检索等 A-10.W |
| C-04.R | C-02.R、C-03 | 适用门禁按 §9–§10 |
| C-04.W | C-02.W、C-04.R、A-10.W | 可选 Wiki 界面交付，独立验收 |

实线为共同前置；表中按能力、凭据和场景触发的专项前置不得省略。

```mermaid
flowchart TD
  A_00 --> A_01
  A_01 --> A_02_1
  A_02_1 --> A_02_2
  A_02_1 --> A_03_1
  A_01 --> A_04
  A_02_1 --> A_05_1
  A_03_1 --> A_05_1
  A_04 --> A_05_1
  A_02_2 --> B_01
  A_03_1 --> B_01
  A_04 --> B_01
  A_05_1 --> B_01
  A_02_2 --> A_03_2
  A_03_1 --> A_03_2
  B_01 --> A_03_2
  A_02_2 --> A_05_2
  A_03_2 --> A_05_2
  A_04 --> A_05_2
  A_05_1 --> A_05_2
  B_01 --> A_05_2
  A_04 --> A_06
  A_05_1 --> A_06
  A_06 --> A_07
  A_02_1 --> A_08
  A_07 --> A_08
  A_06 --> A_09
  A_03_1 --> A_11_0
  A_04 --> A_11_0
  A_06 --> A_11_0
  A_02_1 --> A_12_1
  A_03_1 --> A_12_1
  A_04 --> A_12_1
  A_02_2 --> A_12_4
  A_03_2 --> A_12_4
  A_05_2 --> A_12_4
  A_12_1 --> A_12_4
  A_02_2 --> A_10
  A_03_2 --> A_10
  A_05_2 --> A_10
  A_09 --> A_10
  A_11_0 --> A_10
  A_12_1 --> A_10
  A_12_4 --> A_10
  A_10 --> A_10_D
  A_08 --> A_10_D
  A_10 --> A_11_1
  A_11_0 --> A_11_1
  A_02_2 --> A_12_3
  A_12_1 --> A_12_3
  A_12_4 --> A_12_3
  A_10 --> A_12_3
  A_02_2 --> A_12_2
  A_12_1 --> A_12_2
  A_12_4 --> A_12_5
  A_01 --> A_13
  A_03_1 --> A_13
  A_05_2 --> B_00
  B_01 --> B_00
  A_10 --> B_00
  A_11_1 --> B_00
  A_02_2 --> B_02
  A_03_2 --> B_02
  A_05_2 --> B_02
  B_01 --> B_02
  B_00 --> B_02
  A_02_2 --> B_03
  B_01 --> B_03
  B_02 --> B_03
  A_11_1 --> B_03
  B_03 --> B_04
  A_06 --> B_04
  A_09 --> B_04
  B_03 --> B_05
  B_04 --> B_05
  B_05 --> B_06
  A_02_2 --> B_07
  A_03_2 --> B_07
  A_05_2 --> B_07
  B_01 --> B_07
  B_02 --> B_07
  B_03 --> B_07
  B_04 --> B_07
  B_05 --> B_07
  B_06 --> B_07
  B_07 --> B_08
  B_04 --> B_09
  B_07 --> B_09
  B_08 --> B_09
  A_11_0 --> A_11_2
  B_03 --> A_11_2
  B_07 --> A_11_2
  A_10 --> A_10_W
  A_11_2 --> A_10_W
  B_07 --> A_10_W
  A_05_1 --> C_00_R
  B_07 --> C_00_W
  A_11_2 --> C_00_W
  A_01 --> C_01
  C_00_R --> C_02_R
  C_01 --> C_02_R
  C_00_W --> C_02_W
  C_01 --> C_02_W
  C_01 --> C_03
  A_10 --> C_03
  A_11_1 --> C_03
  A_12_5 --> C_03
  C_02_R --> C_04_R
  C_03 --> C_04_R
  C_02_W --> C_04_W
  C_04_R --> C_04_W
  A_10_W --> C_04_W
```

### 8.2 里程碑与退出凭据

| 里程碑 | 必须完成与实际验收 | 下一步与禁止 |
|---|---|---|
| M0 | A-00 核验 P02-G0，任务授权与 Git 基线记录 | 可排 A-01；无专项授权无操作 |
| M1 | A-01、A-02.1/.2、A-03.1、A-04（区分静态与真实 DB/JCS 证据） | 进入 Raw 根及 B-01 组件；业务写仍关 |
| M2 | A-05.1/B-01 非空 fixture 层、A-03.2/A-05.2 获准能力及同事务门禁、A-06/A-09/A-11.0 | 允许按审批打开独立 Raw 分支；可启动 A-12.4 与普通检索；不等 A-11.1 |
| M3 | A-12.1/.4、获准的 A-10 共同底座及 BM25-only（若该组获批）或 A-10.D、A-11.1；空/失败/重试与失效证据 | 可进入 B-00；模型未批准且无可合法启用 BM25 的组则相关检索保持关闭；不自动启用 12/17 |
| M4 | B-00、B-02～05，使用真实受控父闭包及候选索引/审核事件前置 | 可审核；不得发布 |
| M5 | B-06/B-07 及 §4.5 第二层并发闭环；对相应切片独立取证 | 可排 B-08/B-09 和 Wiki 读取/页面；不能用异步清理补权威失效 |
| M6 | Raw：C-04.R 独立验证；Wiki：实际启用才等 C-04.W；各自合格证据 | 可提交对应 UI 联调；API 验收、P03/P04 及负责人批准各自独立 |

Raw UI 的只读路由和 C-01 可按 §8.1 在 Wiki 发布前准备；完整 Raw 检索 UI 只依赖 Raw 检索及证据。没有获批模型，不得用关键词原型证明 Dense、Wiki 或 A/B/C/D 都已完成。并行任务仍须按 §13 保持单一文件责任与真实环境互斥。

## 9. 逐 API 启用门禁矩阵（API-01～API-21）

本表是任务分解门禁，不修改 WP-03 契约。状态“关闭”意味着未暴露成功路径或不执行该操作；不等于可自行选定 HTTP/业务错误码。实际响应严格继承 WP-03 已冻结语义，候选语义待批准。

| API | 任务所有者/落点 | 当前准入条件 | 未满足时行为 |
|---|---|---|---|
| API-01 | A-05.2 | A-02 共享控制面、A-03/A-05/B-01 同步闭包、Release D-RELEASE-01、O01 状态投影、权限映射均通过 | 导入成功路径关闭；不得创建 Release 外成员 |
| API-02 | A-05.2 | 同 API-01；旧正文读取权限、版本/关系/hash/CAS 和 Release 追加语义通过 | 修订成功路径关闭；不创建半成品版本 |
| API-03 | A-05.2（撤销事务调用 A-03.2 Guard/Policy 保护能力） | 多主题 expectedGeneration 完整集合、撤回与所有关联主题同事务推进/清空指针，权限闭包可证明 | 撤回写入关闭；不得仅写 Raw 状态不失效 |
| API-04 | B-03 | B-01/B-02 权威输入、O09、全来源授权闭包、锁后 current-read、Snapshot/Entry/Ref 双向一致 | Build 创建关闭；空来源/不完整闭包按 WP-03 语义拒绝 |
| API-05 | B-05 | B-03 根/Entry/Ref 已核验、候选 artifact/hash/index ready、共享幂等审计 | 结构可信但内容不合格时记录不可变 invalid，不得提升为 valid；未 ready 用 WP-03 适用 423 且无事件/头变更；身份错绑或根不可信整笔回滚，沿用 WP-03 适用错误 |
| API-06 | B-06 | API-05 当前有效 ValidationEvent、批准的 reviewer capability、reviewer != creator | Review 关闭；不得接受客户端 reviewer/time/hash |
| API-07 | B-07 | A-03.2/A-05.2/B-01/B-02 同步失效先行；B-03～06 完成；Release、E/N/B CAS、摘要语义和全来源复核全部获批 | Publish 成功路径关闭；不得使用 B-08 后补权威失效 |
| API-08 | A-10（按需 .D/.W）+ A-12.1 | BM25-only 组批准且 A-09 就绪；Dense 组另需 A-08；Wiki 另需 A-10.W；Run/InputReference 唯一解析、API-11 Release 封存、实验配置/模型作用域、权限/来源/Generation 查询前和响应前复核；标准 Idempotency-Key 按 §6.2 唯一预约；A-10 最终事务原子绑定 QueryRun/result_ref | 无键按既有错误；同键重放复用结果或拒绝，不得由 API-12 代建 |
| API-09 | A-11.1/.2 | Raw 坐标/hash；Wiki Snapshot root/Entry/Ref/Contribution/Build 和全来源权限闭包；响应前复核 | 未完成来源类型的证据路径分别关闭，不以 Raw 通过推定 Wiki 通过 |
| API-10 | A-13 | 生成能力始终关闭；只有未来单独批准生成方案和禁用/启用响应契约后才可变更 | 不调用 provider、不创建生成 Run；不擅自承诺 423/RESOURCE_NOT_READY |
| API-11 | A-12.4 | §6.1：封存 Release、配置、模型作用域、权限与共享控制面；事务写 Run 与 Outcome | 未决不创建 Run；不得旁路支撑 08/17 |
| API-12 | A-12.2 | 自身 Idempotency-Key 及对已提交 QueryRun 的执行凭据绑定；executionRef 签发、受众、有效期、Run/Input/Principal 绑定、重放/撤销/审计全部批准 | 路由关闭，不创建 QueryRun、不接受任意 ID |
| API-13 | A-12.5 | 运行记录读取权限、字段脱敏白名单、分页/导出规则批准；Gold 永不进入普通输出 | 受限读取关闭；不得泄露输入正文/凭据 |
| API-14 | A-05 | metadata/body 分离、字段白名单、分页及授权语义按 WP-03 | 未批准字段不返回；metadata 权限不推导正文权 |
| API-15 | A-05.2 | O01 Raw lifecycle 六态与 SourceManifest 四态投影冲突裁定；审核事件、内容 hash、reviewer capability、完整失效 | API-15 状态写入关闭；不擅自将 approved/rejected 映射为某个四态 |
| API-16 | A-05.2 | O01 决策、发布人/审核人规则、Release/SourceManifest 摘要与全部受影响 Topic 失效同事务 | 发布写路径关闭；不绕过 Raw 状态投影冲突 |
| API-17 | A-12.3 | 标准 Idempotency-Key、§6.2 最终事务、独立 historical_special；ApprovedScenarioVersion、唯一撤销事件、唯一 Run、受限 InputReference、Release、按输入域审批；非 Gold 开发域独立授权，Vault/Gold 按 P2-12 另批；响应前复核 | 未批准的输入域和执行分支关闭；普通 Retrieval 不能替代 |
| API-18 | B-02 | Inventory CAS、完整 Section/Anchor、不可变新版本、共享事务控制面；当前投影保持契约语义 | 写入关闭；CAS 失败零副作用 |
| API-19 | B-02 | 两侧 Document/Inventory、双 CAS、Attestation 完整性、O01/F-06 历史引用语义、完整失效闭包 | 对应晋升/审核分支关闭；不猜历史引用 ID/null 投影 |
| API-20 | B-02 | 两侧 Scope 根/Entry/EvidenceRef、双投影、历史引用、完整关联 Topic 失效 | 写入关闭；不能仅更新单侧 |
| API-21 | B-02 | 当前 Scope 身份、唯一终态 ReviewEvent、当前指针与历史事件规则、完整失效 | 审核关闭；不得覆盖历史 |

---

### 9.1 逐接口最小负向证据（均 Not Run）

| API | 拒绝或降级验收 |
|---|---|
| 01 | 未封存规则不明时无版本或成员 |
| 02 | 旧正文不可见时无新版本 |
| 03 | 多主题 CAS 任一失败全部回滚 |
| 04 | 根/Ref 差集失败无 Build |
| 05 | 结构可信 invalid 与未 ready、错绑产生不同可观察结果 |
| 06 | 旧校验审核或自审无新事件 |
| 07 | 过期来源或索引错绑无发布事件 |
| 08 | 零/多 Run 或无权输入无 QueryRun；测缺键、同键异 hash、并发处理中、响应丢失回放、空结果唯一 PK、不同键隔离及撤权不回旧正文 |
| 09 | 任一来源无权无 Wiki 正文 |
| 10 | 生成关闭无 provider 调用 |
| 11 | 未封存 Release 无 Run |
| 12 | 凭据未批关闭；获批后独立幂等，不得创建或重试 QueryRun；错绑或凭据重放无新增事实 |
| 13 | 越权 Run 无披露 |
| 14 | 仅 metadata 权不返回正文 |
| 15 | 候选投影未批准无写 |
| 16 | 审核绑定错版无发布 |
| 17 | 场景已撤销或 Vault 未获批无内容；测提交未知、租约未释放、已成功复用及不可重放/预算耗尽无后继 |
| 18 | 序号冲突无候选 |
| 19 | 双 CAS 失败、未决历史投影无晋升 |
| 20 | 任一侧 Scope 无法投影即全回滚 |
| 21 | 旧 Scope 或已审核拒绝替换 |

## 10. 待决事项登记（保留 18 项，逐项映射）

以下编号沿用 V0.1 的 P02-D01～P02-D18；本版补充影响 API、任务、启用条件和负向验证。状态不因任务分解自动改变。

| 编号 | 待决事项 | 影响任务/API | 未批准时必须关闭 | 解除条件/证据 |
|---|---|---|---|---|
| P02-D01 | WP-04 角色/capability 候选矩阵 D01A/B、D02～D05、D07A/B、D08 | A-03/A-05/B-02/B-06/B-07；API-01～07、14～21 | 对应写/审/发 capability | 负责人逐项批准并更新决策记录 |
| P02-D02 | D-RELEASE-01：Release 可追加状态、封存时点、成员不可变 | A-05/A-12.1/.4/A-10；API-01/02/08/11/17 | Release 写入及依赖 Run | 明确 Release 状态机/成员规则并更新 WP-03 追踪 |
| P02-D03 | API-04/API-07 generation / expectedGeneration 语义 | B-03/B-07；API-04/07 | Build/Publish 成功路径 | 负责人批准解释或版本化契约变更 |
| P02-D04 | API-07 Raw DocumentReview 与 Build hash 比较跨版本冲突 | B-07；API-07/15/16 | Publish | 统一比较对象、摘要来源和版本绑定，形成批准记录 |
| P02-D05 | API-04/API-07 全来源授权主体为空或闭包不完整的错误语义 | A-03/B-03/B-07；API-04/07 | 相关来源 Build/Publish | 冻结明确拒绝语义；未明确时零副作用 |
| P02-D06 | WP-05 ModelArtifact 与真实 Token 执行证据边界 | A-07/A-08/A-10/B-04；API-08 | 依赖真实可复现模型身份的 Dense/索引 | 真实后端证据；不足按 not_reproducible 和 null 字段规则 |
| P02-D07 | JCS 实现库/精确版本及生产适配器跨语言验证 | A-04/B-01/B-03；API-01～09/18～21 | 所有依赖 JCS 身份的写路径 | 负责人批准库/版本并通过 Golden Vector 集成 |
| P02-D08 | Embedding 模型精确版本/digest、运行后端、资源/费用 | A-07/A-08/B-04；API-08/09 | Dense 和依赖模型的 Wiki 路径 | 逐项批准；下载/推理另行授权 |
| P02-D09 | MySQL 8.4 实例精确补丁、路径、服务名、端口、主体、ACL | A-02；全部 DB 任务 | 任何连接/迁移/DDL/DML | 只读环境核验、具体配置批准和执行授权 |
| P02-D10 | WP-06 文件账本封存协议与真实故障注入 | A-07/A-08/A-12/B-09；API-08/17 | 依赖封存证据的模型/历史运行 | SEAL-FT-01～12 真实通过；否则禁用文件账本并另提事务账本方案 |
| P02-D11 | admin/角色重叠、审核与发布职责映射 | A-03/B-06/B-07；API-06/07/15/16 | 审核/发布角色路径 | 负责人批准具体映射；reviewer/publisher 不得等同 creator |
| P02-D12 | Gold 外部存储、访问责任、评测人员、密钥管理 | A-12.3/C-03/WP-09；API-13/17 | Gold 读取/评测/导出 | 负责人批准隔离方案与最小访问；未批准不接触 Gold |
| P02-D13 | API-10 provider、数据传输、费用和启用 | A-13；API-10 | 全部生成调用 | 独立方案、风险/预算/数据审查及负责人明确批准 |
| P02-D14 | 正式 OA 与 Lab 隔离边界 | 全部任务 | 任何跨边界访问或变更 | 默认禁止；如需改变须另行立项和批准 |
| P02-D15 | Lucene 精确版本、Analyzer 与许可证 | A-09/B-04 | 对应索引构建 | 兼容性/许可证核验和负责人接受 |
| P02-D16 | Vue/Node 精确版本与部署方式 | C-01～C-04 | 前端安装/构建/部署 | 版本核验和安装/运行授权 |
| P02-D17 | Release 与历史 QueryInputReference 唯一绑定策略 | A-12.1/.3/.4/A-10；API-08/11/17 | 普通及历史 Run 解析 | 与 D02 一起闭环，明确唯一 Release、历史时点和输入身份 |
| P02-D18 | 文件存储路径、备份、恢复和密钥托管 | A-04/A-05/A-12/B-04/B-09 | 外部内容写、封存和恢复 | 负责人批准存储/备份/密钥方案与操作权限 |

### 10.1 必须单独列入门禁但不另增待决编号的冲突

- **QueryRun 恢复参数**：跨进程请求身份由 WP-03 标准 Idempotency-Key 及 Record/result_ref 提供。未提交外部步骤、lease/预算/退避和编码均按 §6.2 与 WP-03 审批；不增 QueryRun 预提交或断点续跑协议。
- **D-HTTP/IDEMP/LOCK 与依赖锁**：精确 JDK/Wrapper、连接驱动、隔离级别、timeout、lease/retry/backoff、Outbox 投递/接收去重配置与证据预算均需批准、真实试验；本任务不指定数值。

- **O01**：Raw lifecycle 六态与 SourceMappingManifest 四态投影冲突；API-15/16 及依赖发布保持关闭，直至负责人裁定。
- **F-06**：Scope 历史审核引用应保留历史 ID 还是在当前投影置 null 未获批准；API-19/20/21 对应投影保持关闭。
- **O09**：TopicMapping 成员重绑、退休后是否允许以新 ID 再加入未获批准；对应 API-04/07 与 B-01 分支关闭。
- **D-API03-01**：多主题失效时 expectedGeneration 完整 CAS 语义待裁定；API-03 对应分支关闭。
- **C-ATTEST-ERROR / C-QUERY-RUN**：错误语义和 QueryRun 唯一性需按 WP-03 追踪，API-19 与 API-08/12/17 不得自行补码。
- **C-WIKI-REVIEW**：API-07 的 sourceManifestHash、Snapshot 根摘要、Raw Review hash 和发布摘要冲突未闭环；API-07 关闭。
- **D-API10-01**：423/RESOURCE_NOT_READY 仅候选，不得作为确定响应实现；API-10 保持关闭。
- **API-12 executionRef**：签发、受众、有效期、重放/撤销/审计未批准，API-12 保持关闭。
- **API-17 Vault/Gold**：受限域访问授权和隔离方案未批准，该域保持关闭；批准的非 Gold 开发域仍须符合受控历史场景全部门禁。
- **Release 摘要冲突**：Release manifest/hash 与 Snapshot root/hash 不得由实施方自行选择或互换；与 D02/D04/C-WIKI-REVIEW 共同处理。

---

## 11. V0.3-R2 修订与验收追踪

| 问题 | 修订位置 | 证据要求 |
|---|---|---|
| R1 P1-01 QueryRun 全局幂等 | §5.3、§6.2–6.3、§9–10 | 标准 Header、原子结果、跨进程回放和租约恢复；R1 的预创建时点冲突由 R2 §6.2 修复 |
| R2-01 / WP07-F01-01 | §6.5、§7–9 | Mermaid/任务/里程碑一致，Raw UI 不等 Wiki，Dense 可选 |
| R2-02 / WP07-F02-01、F02-02 | §4–5、§8、附录 A | 非空组件与业务集成分层；先迁移和共享控制面，后权威写 |
| R2-03 / WP07-F03-01 | §6.1、§7–9 | API-11 写入与只读解析独立，API-13 读取与历史隔离 |
| R2-04 / WP07-F03-01、F04-01 | §6.2–6.3、§9–10 | 同一 PK、最终权威事务、失败/崩溃、有适用授权才启用 |
| P2-01 / WP07-F05-01 | §7.3、§13 | 单一契约、单写者、独立复核、集成基线 |
| P2-02 / WP07-F06-01 | §4.3、§7–8 | Chunker/Analyzer/ModelArtifact 分开，BM25 与 Dense 分验 |
| P2-03 / WP07-F04-02 | §7 A-07/08、§10 | 生产/消费真实后端证据及 SEAL-FT |
| P2-04 / WP07-F01-02 | §4.5、§6.4、§7 | B-01 初始化/历史；CLI/脱敏记录由 A-12.5 验收 |
| P2-05 / R2-05 | §9 API-05/17 | invalid、未 ready、错绑分开，历史输入域分别审批 |

所有真实验证仍 Not Run。详见 [V0.3-R2 修订说明](../reviews/WP-07_V0.3-R2_REVISION_REPORT.md)、[ChatGPT 修订后规格一致性核验](../reviews/WP-07_CHATGPT_POST_REVISION_REVIEW_V0.3-R2.md)、[V0.3-R1 修订说明](../reviews/WP-07_V0.3-R1_REVISION_REPORT.md) 和 [Codex 自检](../reviews/WP-07_CODEX_SELF_REVIEW_V0.3-R1.md)。

## 12. 任务—API—数据—测试追踪

WP-08 是 W01–W12、RACE-01～17 和 RACE-15-D 的唯一测试矩阵来源。本节只给 WP-07 任务追踪方向，不重新定义测试编号或断言。

| 任务 | API | 数据域 | 必须追踪的测试类别 |
|---|---|---|---|
| A-02 | 所有写 API | 63 表、FK/UK、Record/Attempt/Audit/Outbox | DDL 闭包、FK、连接身份、事务回滚、CAS、死锁、RACE-15、15-D |
| A-03 | API-01～21 授权路径 | Principal、Policy/ACL、Guard、Mapping | 默认拒绝、OR/AND、空集合、撤销竞态、响应前复核、metadata/body |
| A-04 | API-01～09、18～21 | JCS、Hash、Manifest、Snapshot、Evidence | Golden Vector、重复 key、Unicode/数值边界、跨语言字节、hash 错误 |
| A-05 | API-01/02/03/14/15/16 | Raw、DV、Review、Release、Relation、RawEvent | 原始/规范化双摘要、版本不可变、Release、审核/发布、撤回和全主题失效 |
| A-06 | API-01/02/04/08/09/18～21 | Section/Chunk/EvidenceAnchor | 确定性分块、坐标往返、超长/截断、原文定位 |
| A-07/A-08 | API-08，模型依赖 API-04/05 | ModelArtifact、Embedding、Vector | 模型 digest、实际 Token 输入证据、维度/dtype/归一化、异常向量 |
| A-09 | API-08 | Lucene/SearchIndexGeneration | 完全重建、撤回/更新、权限过滤、旧代次拒绝 |
| A-10 | API-08 | Retrieval、QueryRun、Generation | 唯一 QueryRun、Top-K、A/B/C/D、查询前/响应前复核、失败/空候选 |
| A-11 | API-09 | EvidenceAnchor/Use、Snapshot/Entry/Ref | quote/offset/hash、来源类型、越权/撤回/失效后拒绝 |
| A-12.4/.2/.5/.3 | API-11/12/13/17 | ExperimentRun、QueryInputReference、ApprovedScenario | Release 唯一性、executionRef 重放、历史撤销、脱敏、Gold 隔离 |
| B-01 | API-04/07/15/16/18～21 | Source/Topic Mapping Manifest | 完整成员闭包、旧/新集合、CAS、O09、同步失效 |
| B-02 | API-18～21 | Inventory/Attestation/Scope/ReviewEvent | 双 CAS、历史引用、双投影、跨主题失效、RACE 并发 |
| B-03 | API-04 | WikiBuild、Snapshot/Entry/Ref | 锁序、双向完整性、根/hash、漏项/多项/错绑 |
| B-04/B-05 | API-05 | Artifact、ValidationEvent、IndexGeneration | 输出身份、FK、幂等、重校验、索引 ready |
| B-06 | API-06 | ReviewEvent | 当前 ValidationEvent、唯一终态、reviewer != creator |
| B-07 | API-07 | Contribution、TopicGeneration、PublicationEvent | E/N/B CAS、并发发布、摘要、全来源屏障、全成全败 |
| B-08/B-09 | API-03/07/15/16/19～21 | 派生索引、Generation、恢复记录 | 异步重试、旧代次拒绝、崩溃恢复、SEAL-FT |
| C-01～04 | 已启用 API 子集 | Vue/API client/UI | E2E、字段白名单、错误展示、权限、失效后 UI 不展示旧内容 |

---

## 13. 文件范围与 GitHub 协作

| 路径 | 唯一主要责任 | 约束 |
|---|---|---|
| `backend/**` | Codex | Java API、领域服务、事务、数据库、模型客户端、后端测试 |
| `frontend/**` | Antigravity | Vue 页面、组件、路由、API client、前端测试 |
| `datasets/**` | 负责人批准的数据任务 | V0.3-R2 只读；Gold/Manifest 不写入共享路径 |
| `docs/implementation/**` | ChatGPT（02）牵头 | 实施记录、契约追踪、变更建议 |
| `docs/reviews/**` | 对应独立审查方 | Codex 技术自检/审查与 ChatGPT 独立复核分开 |
| `docs/deliveries/**` | 实际交付责任人 | 记录 SHA、测试原始证据、未验证事项 |

- 后端按 WP-03 的已接受 Blob 和获准字段清单提供传输形状，Antigravity 使用同一固定快照校验或生成前端类型。契约变更须按版本获批，再由 Antigravity 负责集成、同步记录两端消费 SHA；共享配置每次变更登记单一写入者。CI 和自检只提供证据。
- 本阶段只编制文档；P02 分支须在未来取得 P02 明确授权后再创建。
- 任务分支仅限 `docs/p01-04-implementation-spec`；不合并 `main`。
- 每项交付记录任务 ID、基线 SHA、文件清单、测试证据和状态。
- 不 force push、不删除分支、不破坏性 reset、不未经批准 merge。
- Codex 在本阶段只做技术可行性审查，不写业务代码；ChatGPT 独立审查固定 SHA；Antigravity 不执行安装或系统修改。

---

## 14. 缺陷、变更与停止规则

1. 冻结契约冲突：停止受影响任务，形成差异说明和版本化变更建议，未经批准不得改 P01-02。
2. WP-02 DDL 与目标 MySQL 不兼容：停止迁移，先提交 DDL 变更/影响/回滚方案；不得临时删 FK、降低唯一性或关闭 FK 检查。
3. 任一权威写路径无法枚举完整来源/主题/权限/Scope 闭包：默认拒绝并关闭相关 API。
4. 同步权威失效未在同一事务完成：不得以 B-08 异步清理代替，不得启用 Raw/Claim/Scope/Publish 写路径。
5. Snapshot/Entry/Ref、Manifest、Audit/Outbox、事件 FK 或双投影不一致：事务失败并 fail closed；不得自动重算权威根掩盖差异。
6. API/DTO 不一致：停止集成；先版本化修改 WP-03 并获批准。
7. 模型身份/Token 证据不足：遵守 WP-05 not_reproducible/null 规则，不得把本地推导冒充后端实际回执。
8. Release/O01/F-06/O09/D-API03-01/C-WIKI-REVIEW/D-API10-01/API-12/API-17 等未决项未关闭：对应分支保持关闭，不猜测状态、摘要或错误码。
9. 环境、数据库、费用或 Gold 访问超出授权：立即停止，不以测试需要扩大权限。
10. 正式 OA 或 Gold 被误触及：停止相关任务、保全证据并报告负责人；不得自行清理历史。
11. 任务依赖、API 语义或责任边界变化：先更新本任务分解及追踪，经负责人批准后再执行。

---

## 15. 任务交付与验收证据

未来每个 P02 任务必须提交：
- 任务 ID、目标、负责人授权引用、输入基线和完整 SHA；
- 实际修改文件、Git diff、源码 Commit/Blob；
- 构建命令、完整退出码和原始日志；
- 测试 ID、命令、环境、时间、通过/失败/跳过数；
- 迁移版本、目标实例身份、DDL/FK/事务/回滚证据（适用时）；
- 并发、权限、失效闭包、幂等/Attempt/Outbox 证据；
- 模型身份/Token/封存证据（适用时）；
- 已知缺陷、未解决事项、风险和停止条件；
- 与 WP-02～WP-08 的追踪关系；
- Implemented / Built / Tested / Independently Reviewed / Owner Accepted 分栏记录。

开发自述不代替源码；静态规格不代替构建；测试设计不代替测试执行；独立审查不代替负责人验收。

---

## 16. 当前状态、退出条件与授权边界

### 16.1 当前状态

| 项目 | 状态 |
|---|---|
| WP-07 V0.1 | 保留为历史候选，不覆盖 |
| Codex V0.1 技术审查 | REVISE REQUIRED；5 P1、4 P2 |
| ChatGPT V0.1 独立复核 | REVISE REQUIRED |
| WP-07 V0.2 | 历史原件；第二轮 FAIL |
| WP-07 V0.3 | 历史原件 |
| WP-07 V0.3-R1 | 历史候选；本版审查发现 QueryRun 创建时点冲突，保留不覆盖 |
| WP-07 V0.3-R2 | 正式版本；负责人已于 2026-12-07 验收 |
| 任务编号 | 29 个原编号全部保留 |
| 待决事项 | 18 项编号保留，并补充接口/任务门禁映射 |
| API | API-01～API-21 均有任务所有者和准入条件；不表示已启用 |
| P02 代码 | Not Started / Not Authorized |
| 软件安装/环境变量/服务操作 | Not Run / Not Authorized |
| 数据库连接/建库/账号/DDL/DML | Not Run / Not Authorized |
| 模型下载/推理/外部 API | Not Run / Not Authorized |
| Gold 访问 | Not Run / Not Authorized |
| 构建、HTTP、W/RACE、SEAL-FT、性能 | Not Run |

### 16.2 WP-07 V0.3-R2 退出条件

- [x] 保留 V0.1 29 个任务编号和 18 项待决编号。
- [x] 明确同步权威失效由每个权威写事务所有者负责，B-08 仅处理异步派生清理。
- [x] 明确 A-02 迁移 63 张表（56+7）、FK 闭包及首个写入口前共享持久化控制面。
- [x] 明确 A-12.1 Run/Input 解析、A-10 唯一 QueryRun 创建、A-12.2 API-12 关联、A-12.3 API-17 历史专项。
- [x] 逐项绑定 API-01～API-21 的任务所有者、门禁和关闭条件。
- [x] 单列 O01、F-06、O09、D-API03-01、C-ATTEST-ERROR、C-QUERY-RUN、C-WIKI-REVIEW、D-API10-01、Release 摘要冲突。
- [x] 修正 M2/M3/M4/M5 依赖顺序，并拆分 Raw UI/Wiki UI 准入。
- [x] 明确 DTO 真源、唯一文件责任和集成责任人。
- [x] 将 WP-06 SEAL-FT 门禁绑定模型证据生产/消费和恢复任务。
- [x] Codex 第二轮审查已固定；V0.3 的静态自检单独留证。
- [x] 修复 R1 的 QueryRun 创建时点冲突：预检后、检索前持久化既有 QueryRun，并在最终事务更新同一行。
- [x] 通过 query_run_id=attempt_id 建立无新增字段/表的 Attempt—QueryRun 稳定映射，闭合重试、失败与崩溃恢复定位。
- [x] ChatGPT 完成跨 WP-03/WP-02 静态一致性核验；修订与复核为同一主体，不冒充第三方独立审查。
- [x] 负责人于 2026-12-07 明确验收 WP-07 V0.3-R2 为正式版本。

### 16.3 授权边界

本次负责人批准授权 ChatGPT 在 P01-04 专属分支修订 WP-07 V0.3-R1，并明确验收 V0.3-R2 为 WP-07 正式规格版本。它不授权 P02 业务代码、软件安装、环境变量修改、服务注册/启动、数据库连接/建库/账号/DDL/DML、模型下载/运行、外部/付费 API、Gold 访问、真实环境测试、正式 OA 工程/数据库变更或合并 `main`。P01-04 整体仍须完成 WP-01～WP-09、整体独立审查和负责人验收；P02 仍须单独明确授权。

**V0.3-R2 当前状态：正式版本 / Owner Accepted（2026-12-07）。** V0.3-R1 保留为历史候选，不覆盖。WP-07 正式验收不等于 P01-04 整体验收，不启动 P01-05，不授权 P02 开发、环境安装、数据库操作、模型下载/运行、Gold 访问、真实测试或合并 main。后续若发现新的上游冲突，必须提出版本化修订并保留本版历史。

---

## 17. 依据与参考

1. `AGENTS.md`（仓库根目录）及 `docs/AI_GITHUB_COLLABORATION_PROTOCOL.md` V1.0。
2. `docs/DECISIONS.md`：L-009～L-017，尤其 L-011、L-012、L-013、L-014、L-016、L-017。
3. `docs/tasks/P01-04_IMPLEMENTATION_SPEC.md`：WP-07 任务范围、交付物、职责和 P01-04 退出条件。
4. `docs/tasks/P02_IMPLEMENTATION_BREAKDOWN_DRAFT.md` V0.1：历史任务分解及 29 个任务编号。
5. `docs/reviews/WP-07_CODEX_TECHNICAL_REVIEW_V0.1.md`：5 项 P1、4 项 P2 技术审查。
6. `docs/reviews/WP-07_CHATGPT_INDEPENDENT_REVIEW_V0.1.md`：ChatGPT 独立规格复核。
7. `docs/design/P01_MVP_MODULE_ARCHITECTURE_V0.1.md`：模块职责和数据流。
8. `docs/design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md`：63 张候选表、FK/UK、事务、锁序、迁移及 O01/O09/F-06。
9. `docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md`：API-01～API-21 实施矩阵及待决语义。
10. `docs/design/P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.2-R1.md`：Capability 规则和待决角色映射。
11. `docs/design/P01_MODEL_RUNTIME_JCS_SPEC_V0.2.md`：模型身份、Token 证据、JCS/Golden Vector。
12. `docs/design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.4.md`：MySQL/Windows/模型/封存与 SEAL-FT 门禁。
13. `docs/research/OA_AI_R08_MVP_ARCHITECTURE_PROPOSAL.md`：仅候选研究方向。

## 附录 A｜固定 FK 与锁序静态对账

父列均对应 WP-02 同序 PK/UK。类型码继承 WP-02 §3.1；生成列 IA/IP/IOR/IOA 对应 VARCHAR(128) 的 I 基型。该矩阵用于迁移复核，零个 SQL 被执行。

| 子表 | 子列 | 父表 | 父唯一列 | 子类型 → 父类型 |
|---|---|---|---|---|
| document_version | logical_document_id | logical_document | logical_document_id | I → I |
| document_version | creator_principal_id | experiment_principal | principal_id | I → I |
| document_version | access_scope_id | access_scope | access_scope_id | I → I |
| document_version | document_version_id,current_inventory_id,current_inventory_version | claim_inventory | document_version_id,inventory_id,inventory_version | I/I/V → I/I/V |
| document_version | document_version_id,current_review_id | document_review | document_version_id,review_id | I/I → I/I |
| document_relation | source_document_version_id | document_version | document_version_id | I → I |
| document_relation | target_document_version_id | document_version | document_version_id | I → I |
| document_relation | relation_evidence_id | evidence_anchor | evidence_id | I → I |
| document_relation | scope_reviewed_by | experiment_principal | principal_id | I → I |
| document_relation | relation_id,current_scope_version_id,current_scope_version | amendment_scope | relation_id,scope_version_id,scope_version | I/I/V → I/I/V |
| document_relation | relation_id,current_scope_version_id,current_scope_review_event_id | scope_review_event | relation_id,scope_version_id,scope_review_event_id | I/I/I → I/I/I |
| document_review | document_version_id | document_version | document_version_id | I → I |
| document_review | reviewer_principal_id | experiment_principal | principal_id | I → I |
| section_version | document_version_id,canonical_text_sha256,normalization_version | document_version | document_version_id,canonical_text_sha256,normalization_version | I/H/S → I/H/S |
| evidence_anchor | release_id,document_version_id | release_version_member | release_id,document_version_id | I/I → I/I |
| evidence_anchor | document_version_id,section_version_id | section_version | document_version_id,section_version_id | I/I → I/I |
| evidence_anchor | document_version_id,canonical_text_sha256,normalization_version | document_version | document_version_id,canonical_text_sha256,normalization_version | I/H/S → I/H/S |
| access_scope | policy_domain_key,policy_version | policy_version | policy_domain_key,policy_version | I/V → I/V |
| access_scope_member | access_scope_id | access_scope | access_scope_id | I → I |
| access_scope_binding | logical_document_id | logical_document | logical_document_id | I → I |
| access_scope_binding | policy_domain_key,access_scope_id | access_scope | policy_domain_key,access_scope_id | I/I → I/I |
| acl_version | logical_document_id | logical_document | logical_document_id | I → I |
| acl_version | policy_domain_key,access_scope_id | access_scope | policy_domain_key,access_scope_id | I/I → I/I |
| acl_version | policy_domain_key,policy_version,policy_hash | policy_version | policy_domain_key,policy_version,policy_hash | I/V/H → I/V/H |
| policy_guard | policy_domain_key,policy_version,policy_hash | policy_definition | policy_domain_key,policy_version,policy_hash | I/V/H → I/V/H |
| policy_version | created_by | experiment_principal | principal_id | I → I |
| policy_definition | policy_domain_key,policy_version,policy_hash | policy_version | policy_domain_key,policy_version,policy_hash | I/V/H → I/V/H |
| policy_binding | access_binding_id,logical_document_id,policy_domain_key,access_scope_id | access_scope_binding | binding_id,logical_document_id,policy_domain_key,access_scope_id | I/I/I/I → I/I/I/I |
| policy_binding | acl_version_id,logical_document_id,policy_domain_key,access_scope_id,policy_version,policy_hash,acl_hash | acl_version | acl_version_id,logical_document_id,policy_domain_key,access_scope_id,policy_version,policy_hash,acl_hash | I/I/I/I/V/H/H → I/I/I/I/V/H/H |
| principal_mapping_guard | principal_mapping_domain_key | principal_mapping_domain | principal_mapping_domain_key | I → I |
| principal_membership | principal_id | experiment_principal | principal_id | I → I |
| principal_membership | domain_key | principal_mapping_domain | principal_mapping_domain_key | I → I |
| principal_mapping_dependency | principal_mapping_domain_key | principal_mapping_domain | principal_mapping_domain_key | I → I |
| principal_mapping_dependency | logical_document_id | logical_document | logical_document_id | I → I |
| source_mapping_manifest_snapshot | logical_document_id | logical_document | logical_document_id | I → I |
| source_topic_mapping | topic_key | topic_mapping_manifest | topic_key | K → K |
| source_topic_mapping | logical_document_id,document_version_id | document_version | logical_document_id,document_version_id | I/I → I/I |
| topic_mapping_manifest_snapshot | topic_key | topic_mapping_manifest | topic_key | K → K |
| claim_inventory | document_version_id,canonical_text_sha256,normalization_version | document_version | document_version_id,canonical_text_sha256,normalization_version | I/H/S → I/H/S |
| claim_inventory | inventory_creator_principal_id | experiment_principal | principal_id | I → I |
| claim_inventory | inventory_id,current_attestation_id,attestation_version | claim_inventory_attestation | inventory_id,attestation_id,attestation_version | I/I/V → I/I/V |
| claim_inventory_section | inventory_id,document_version_id | claim_inventory | inventory_id,document_version_id | I/I → I/I |
| claim_inventory_section | document_version_id,section_version_id | section_version | document_version_id,section_version_id | I/I → I/I |
| claim_inventory_claim | inventory_id,section_version_id,document_version_id | claim_inventory_section | inventory_id,section_version_id,document_version_id | I/I/I → I/I/I |
| claim_inventory_claim | document_version_id,section_version_id,evidence_anchor_id | evidence_anchor | document_version_id,section_version_id,evidence_id | I/I/I → I/I/I |
| claim_inventory_attestation | inventory_id,inventory_version,inventory_manifest_hash | claim_inventory | inventory_id,inventory_version,inventory_manifest_hash | I/V/H → I/V/H |
| claim_inventory_attestation | reviewer_principal_id | experiment_principal | principal_id | I → I |
| amendment_scope | relation_id | document_relation | relation_id | I → I |
| amendment_scope | source_claim_inventory_id,source_inventory_version,source_claim_inventory_hash,source_inventory_attestation_id | claim_inventory_attestation | inventory_id,inventory_version,inventory_manifest_hash,attestation_id | I/V/H/I → I/V/H/I |
| amendment_scope | target_claim_inventory_id,target_inventory_version,target_claim_inventory_hash,target_inventory_attestation_id | claim_inventory_attestation | inventory_id,inventory_version,inventory_manifest_hash,attestation_id | I/V/H/I → I/V/H/I |
| amendment_scope | created_by | experiment_principal | principal_id | I → I |
| amendment_scope_entry | scope_version_id | amendment_scope | scope_version_id | I → I |
| amendment_scope_entry | source_inventory_id,source_section_version_id,source_claim_key,source_claim_text_sha256,source_document_version_id | claim_inventory_claim | inventory_id,section_version_id,claim_key,claim_text_sha256,document_version_id | I/I/I/H/I → I/I/I/H/I |
| amendment_scope_entry | target_inventory_id,target_section_version_id,target_claim_key,target_claim_text_sha256,target_document_version_id | claim_inventory_claim | inventory_id,section_version_id,claim_key,claim_text_sha256,document_version_id | I/I/I/H/I → I/I/I/H/I |
| amendment_scope_evidence_ref | scope_entry_id | amendment_scope_entry | scope_entry_id | I → I |
| amendment_scope_evidence_ref | evidence_id | evidence_anchor | evidence_id | I → I |
| scope_review_event | relation_id,scope_version_id,scope_manifest_hash | amendment_scope | relation_id,scope_version_id,scope_manifest_hash | I/I/H → I/I/H |
| scope_review_event | reviewer_principal_id | experiment_principal | principal_id | I → I |
| wiki_page | topic_key | topic_generation | topic_key | K → K |
| wiki_page | access_scope_id | access_scope | access_scope_id | I → I |
| wiki_build | wiki_page_id,topic_key | wiki_page | wiki_page_id,topic_key | I/K → I/K |
| wiki_build | topic_key | topic_generation | topic_key | K → K |
| wiki_build | created_by | experiment_principal | principal_id | I → I |
| wiki_build | model_ref | model_artifact | model_ref | I → I |
| wiki_build | build_id,output_hash,build_source_snapshot_hash,current_validation_event_id | wiki_build_validation_event | build_id,output_hash,build_source_snapshot_hash,validation_event_id | I/H/H/I → I/H/H/I |
| wiki_build | build_id,output_hash,current_validation_event_id,current_review_event_id | wiki_build_review_event | build_id,output_hash,validation_event_id,review_event_id | I/H/I/I → I/H/I/I |
| wiki_build | candidate_index_generation_id,topic_key,build_id,candidate_index_hash | search_index_generation | index_generation_id,topic_key,build_id,index_content_hash | I/K/I/H → I/K/I/H |
| build_source_snapshot | build_id,topic_key,build_source_snapshot_hash | wiki_build | build_id,topic_key,build_source_snapshot_hash | I/K/H → I/K/H |
| build_source_snapshot | topic_key,topic_mapping_version,topic_mapping_hash | topic_mapping_manifest_snapshot | topic_key,topic_mapping_version,topic_mapping_hash | K/V/H → K/V/H |
| build_source_snapshot_entry | build_id,topic_key | build_source_snapshot | build_id,topic_key | I/K → I/K |
| build_source_snapshot_entry | mapping_id,mapping_version,topic_key,logical_document_id,document_version_id | source_topic_mapping_version | mapping_id,mapping_version,topic_key,logical_document_id,document_version_id | I/V/K/I/I → I/V/K/I/I |
| build_source_snapshot_entry | access_scope_id | access_scope | access_scope_id | I → I |
| build_source_ref | build_id,mapping_id | build_source_snapshot_entry | build_id,mapping_id | I/I → I/I |
| wiki_contribution | build_id,topic_key | wiki_build | build_id,topic_key | I/K → I/K |
| wiki_contribution | logical_document_id,document_version_id | document_version | logical_document_id,document_version_id | I/I → I/I |
| wiki_contribution | document_version_id,source_section_version_id,evidence_id | evidence_anchor | document_version_id,section_version_id,evidence_id | I/I/I → I/I/I |
| topic_generation | active_build_id,topic_key | wiki_build | build_id,topic_key | I/K → I/K |
| topic_generation | active_index_generation_id,topic_key,active_build_id,source_epoch,publication_generation | search_index_generation | index_generation_id,topic_key,build_id,source_epoch,target_publication_generation | I/K/I/V/V → I/K/I/V/V |
| search_index_generation | build_id,topic_key | wiki_build | build_id,topic_key | I/K → I/K |
| search_index_generation | model_ref | model_artifact | model_ref | I → I |
| chunk_record | document_version_id | document_version | document_version_id | I → I |
| chunk_record | wiki_build_id | wiki_build | build_id | I → I |
| chunk_record | document_version_id,section_version_id | section_version | document_version_id,section_version_id | I/I → I/I |
| embedding_record | chunk_id | chunk_record | chunk_id | I → I |
| embedding_record | model_ref | model_artifact | model_ref | I → I |
| approved_scenario | approved_by | experiment_principal | principal_id | I → I |
| approved_scenario | config_version_id | experiment_config_version | config_version_id | I → I |
| approved_scenario_revocation_event | scenario_version_id | approved_scenario | scenario_version_id | I → I |
| approved_scenario_revocation_event | revoked_by | experiment_principal | principal_id | I → I |
| query_input_reference | dataset_release_id | dataset_release | release_id | I → I |
| experiment_run | dataset_release_id | dataset_release | release_id | I → I |
| experiment_run | config_version_id | experiment_config_version | config_version_id | I → I |
| experiment_run | model_ref | model_artifact | model_ref | I → I |
| experiment_run | principal_id | experiment_principal | principal_id | I → I |
| query_run | run_id | experiment_run | run_id | I → I |
| query_run | query_input_ref_id | query_input_reference | query_input_ref_id | I → I |
| query_run | config_version_id | experiment_config_version | config_version_id | I → I |
| query_run | scenario_version_id | approved_scenario | scenario_version_id | I → I |
| query_run | principal_id | experiment_principal | principal_id | I → I |
| retrieval_candidate | query_run_id | query_run | query_run_id | I → I |
| retrieval_candidate | chunk_id | chunk_record | chunk_id | I → I |
| evidence_use | query_run_id | query_run | query_run_id | I → I |
| evidence_use | evidence_id | evidence_anchor | evidence_id | I → I |
| evidence_use | wiki_evidence_id | wiki_evidence_reference | wiki_evidence_id | I → I |
| idempotency_record | principal_id | experiment_principal | principal_id | I → I |
| idempotency_record | idempotency_record_id,current_attempt_id | idempotency_attempt | idempotency_record_id,attempt_id | I/I → I/I |
| idempotency_attempt | idempotency_record_id | idempotency_record | idempotency_record_id | I → I |
| idempotency_attempt | outcome_audit_event_id,idempotency_record_id,attempt_id | audit_event | event_id,outcome_record_id,outcome_attempt_id | I/I/I → I/IOR/IOA |
| publication_event | build_id,topic_key | wiki_build | build_id,topic_key | I/K → I/K |
| publication_event | index_generation_id,topic_key,build_id,source_epoch,publication_generation | search_index_generation | index_generation_id,topic_key,build_id,source_epoch,target_publication_generation | I/K/I/V/V → I/K/I/V/V |
| publication_event | actor_principal_id | experiment_principal | principal_id | I → I |
| audit_event | actor_principal_id | experiment_principal | principal_id | I → I |
| audit_event | idempotency_record_id,attempt_id | idempotency_attempt | idempotency_record_id,attempt_id | I/I → I/I |
| release_version_member | release_id | dataset_release | release_id | I → I |
| release_version_member | document_version_id | document_version | document_version_id | I → I |
| source_topic_mapping_version | topic_key,mapping_id | source_topic_mapping | topic_key,mapping_id | K/I → K/I |
| source_topic_mapping_version | logical_document_id,document_version_id | document_version | logical_document_id,document_version_id | I/I → I/I |
| build_snapshot_source_version | build_id | build_source_snapshot | build_id | I → I |
| build_snapshot_source_version | logical_document_id,source_mapping_version,source_mapping_hash | source_mapping_manifest_snapshot | logical_document_id,source_mapping_version,source_mapping_hash | I/V/H → I/V/H |
| wiki_build_validation_event | build_id,output_hash,build_source_snapshot_hash | wiki_build | build_id,output_hash,build_source_snapshot_hash | I/H/H → I/H/H |
| wiki_build_validation_event | validator_principal_id | experiment_principal | principal_id | I → I |
| wiki_build_validation_event | build_id,build_source_snapshot_hash | build_source_snapshot | build_id,build_source_snapshot_hash | I/H → I/H |
| wiki_build_review_event | build_id,output_hash,validation_event_id | wiki_build_validation_event | build_id,output_hash,validation_event_id | I/H/I → I/H/I |
| wiki_build_review_event | reviewer_principal_id | experiment_principal | principal_id | I → I |
| wiki_evidence_reference | contribution_id,build_id,publication_generation | wiki_contribution | contribution_id,build_id,publication_generation | I/I/V → I/I/V |
| raw_lifecycle_event | document_version_id,canonical_text_sha256,normalization_version | document_version | document_version_id,canonical_text_sha256,normalization_version | I/H/S → I/H/S |
| raw_lifecycle_event | document_version_id,review_id | document_review | document_version_id,review_id | I/I → I/I |
| raw_lifecycle_event | actor_principal_id | experiment_principal | principal_id | I → I |
| raw_lifecycle_event | audit_event_id | audit_event | event_id | I → I |

| 层 | 排名 | 实体 |
|---|---|---|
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

依冻结 stable ID 及字节排序处理同层；完整闭包含隐含 FK 父锁，锁后变化整笔重取。附录仅复用排名。
