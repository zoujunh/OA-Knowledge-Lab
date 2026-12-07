# P01-04｜WP-07 P02 实施任务分解与依赖顺序 V0.2

- **工作包**：WP-07｜P02 实施任务分解与依赖顺序
- **版本**：V0.2
- **状态**：Candidate / Working Draft；待 Codex 技术可行性审查、ChatGPT 修订后独立复核及负责人验收
- **编制日期**：2026-12-07
- **仓库**：\`zoujunh/OA-Knowledge-Lab\`（独立私有实验仓库）
- **分支**：\`docs/p01-04-implementation-spec\`
- **本次编制授权**：负责人在 2026-12-07 明确批准 ChatGPT 牵头编制 WP-07 V0.2；上位文档授权仍为 L-011
- **修订输入**：
  - WP-07 V0.1：Commit \`c2fce8a22ef23dd592c4821940e9a6b5586c1ff8\`，Blob \`c0420b815ecdd2dfbf9f321bc899ffe8a313a3ed\`
  - Codex 技术审查：Commit \`a42f673cbefa7bf4dfca0fa4f65c361d207f6548\`，Blob \`9d68dc46dd49004a236e9975a92e4a1cc579aa29\`
  - ChatGPT 独立复核：Commit \`0d71dfd4068ff04888941545f8aeff273349094a\`，Blob \`0dd3e0b3ae75e034a603b13836a4b144050f2c4f\`
- **冻结/接受输入**：P01-02 V0.2.7、P01-03 V0.3-R2、WP-02 V0.2 R1、WP-03 V0.3、WP-04 V0.2-R1、WP-05 V0.2 R3、WP-06 V0.4；WP-01 V0.1 仍为待 P01-04 整体审查的初稿
- **重要声明**：本文件仅重构未来 P02 候选实施任务、依赖和门禁。它不授权 P02 开发、安装/启动软件或服务、数据库连接/建库/账号/DDL/DML、模型下载/推理、外部/付费 API、Gold 访问、正式 OA 变更或合并 \`main\`。

> V0.2 保留 V0.1 的 29 个任务编号（A-00～A-13、B-00～B-09、C-00～C-04），不通过新增任务编号掩盖依赖问题。任务内部的子交付编号（如 A-02.1）只是同一任务的验收分项，不构成第 30 个任务。V0.1 原件和两份审查报告均保留，不覆盖历史。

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

| 输入 | 固定对象/状态 | WP-07 V0.2 使用边界 |
|---|---|---|
| P01-02 | V0.2.7 冻结 HEAD \`0bc14643f50d946971715ecdc9349a59d7d65605\` | 权威数据、生命周期、API、权限、锁序、幂等、CAS、失效和安全不变量 |
| P01-03 | V0.3-R2 Commit \`8120745c11c132034f3c2075398b558f92d0aac0\` | 当前开发集输入；不包含 Gold 使用授权 |
| WP-01 | \`P01_MVP_MODULE_ARCHITECTURE_V0.1.md\` Blob \`3a7c0ab30cb797656791f2ba89c340b1684fb934\` | 模块边界和数据流；仍待 P01-04 整体审查 |
| WP-02 | \`P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md\` Blob \`bfa8df926049c0146d8f0604d67476902b39224f\` | 63 张候选表、FK/UK、事务、锁序、CAS、迁移和开放事项 |
| WP-03 | \`P01_API_IMPLEMENTATION_MATRIX_V0.3.md\` Blob \`f42f5145b060c39a04414992c9c740335014b8e8\` | API-01～API-21 请求/响应、持久化、错误、锁序和禁用门禁 |
| WP-04 | \`P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.2-R1.md\` Blob \`bbafcf5e64c6c45d4ece727654c5b4642edc8db5\` | Capability 不变量及待决角色映射；不授权实际角色 |
| WP-05 | \`P01_MODEL_RUNTIME_JCS_SPEC_V0.2.md\` Blob \`73684ebb3f42ad41f61a7e831f8c85b3cbfedfaa\` | 模型身份、Token 证据、向量/JCS、Golden Vector 和运行门禁 |
| WP-06 | \`P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.4.md\` Blob \`3a050117f79326ad4d261147c3bd8176ca152125\` | Windows、MySQL 8.4 独立实例、服务、ACL、Ollama、封存和恢复门禁 |
| R08 | \`OA_AI_R08_MVP_ARCHITECTURE_PROPOSAL.md\` Blob \`cf2f23b1c29a47013349811af7bc9395530d122a\` | 仅研究候选，不覆盖冻结/接受输入 |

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
| Raw DocumentVersion/Review/Publish/Withdraw/Relation 写入 | A-05 | Raw 事件、版本/审核指针、Release membership（适用时）、SourceMappingManifest、全部受影响 TopicGeneration/双指针/Availability、审计与 Outbox | A-02～A-04、B-01 权威闭包、O01/D-RELEASE 适用决策；未完成前写 API 保持关闭 |
| SourceTopicMapping / TopicMappingManifest 变化 | B-01 | 不可变成员历史、MappingManifest 根/hash/version、完整旧/新主题闭包、TopicGeneration/Availability、审计与 Outbox | A-02～A-04、A-05.1 Raw 根/版本只读对象；O09 未批准时对应重绑/退休后重加关闭 |
| ClaimInventory / Attestation / AmendmentScope / ScopeReview 写入 | B-02 | 两侧 Claim/Scope 权威根、历史事件、双侧投影、全部关联 TopicGeneration/Availability、审计与 Outbox | A-02～A-04、B-01；O01/F-06 未裁定时相关状态投影关闭 |
| Wiki Build / Validate / Review | B-03～B-06 | 只创建不可变候选、校验/审核事件；不得提前改变 active publication pointer | 需来源闭包完整；审核权限待决时 B-06 关闭 |
| Wiki Publish | B-07 | 来源屏障下复核全部输入、来源/权限/Scope/审核/索引与 E/N/B CAS；同事务写 Contribution、TopicGeneration 双指针、PublicationEvent、Audit/Outbox | A-02～A-05、B-01/B-02、B-03～B-06、全部发布待决关闭 |
| 派生索引清理/重建 | B-08/B-09 | 只更新派生任务/索引状态；不得替代或补做权威事务 | 必须消费已提交权威代次；失败保持 unavailable |

**重要：B-08 不再拥有同步权威失效的首要责任。** 同步失效由产生权威变化的事务所有者 A-03.2/A-05.2/B-01/B-02 完成；B-07 负责发布时的权威 CAS/双指针切换。B-08 仅负责提交后的异步派生清理、重试和一致性巡检；B-09 负责受控重建/恢复。若某写路径尚未具备完整同步失效能力，该写路径不得启用，不能依赖未来 B-08 补救。

### 4.3 Raw 与 Wiki 分阶段启用边界

A-03 与 A-05 均采用先基础、后写路径的内部验收分项，避免依赖闭环：

- **A-03.1 Principal/Guard/Capability 基础**：完成 Principal 解析、Guard 锁序、授权计算和只读策略读取；不开放 Policy/ACL/PrincipalMapping 变更 API。
- **B-01** 依赖 A-03.1，交付 Topic/Source Mapping 完整权威闭包。
- **A-03.2 Policy/ACL/PrincipalMapping 写路径**：依赖 B-01，在完整主题闭包可枚举后，才开放获批策略/映射变更；撤销与所有相关 TopicGeneration/Availability 同事务提交。

A-05 拆为同一任务内的三个验收分项：

- **A-05.1 Raw 根/内容存储与只读准备**：完成 Raw schema、内容双字节/hash、不可变版本和只读读取/验证能力；不启用任何会改变可服务来源的写 API。
- **B-01 Topic/Source Mapping 权威闭包**：建立来源/主题映射权威根、历史成员、完整旧/新主题枚举和同步失效能力。
- **A-05.2 Raw 权威写 API**：只有 B-01 完整闭包已验证、A-03.2 撤销闭包可用、共享事务控制面就绪、Release/O01 等适用待决已关闭后，才允许启用 API-01/02/03/15/16 的获批分支。Raw 写与相关 TopicGeneration 失效必须同事务完成。

Raw BM25 可以先对负责人批准的只读、固定开发集 fixture 做可重建检索切片；该切片不开放 Raw 生命周期写入口、不伪造 Release 成员、不宣称 API-01/02 可用。任何 fixture 装载方式仍须单独环境/数据库授权。

### 4.4 Wiki Publish 的前置屏障

B-07 不得早于以下所有能力：

1. A-02 的完整迁移、共享写控制面和真实事务验证；
2. A-03.2 Policy/ACL/PrincipalMapping 撤销与全主题同步失效；
3. A-05 Raw 生命周期写入与来源失效闭包；
4. B-01 TopicMapping/SourceMapping 权威变更与全主题同步失效；
5. B-02 Claim/Scope 双侧写入与全主题同步失效；
6. B-03 Snapshot 根、Entry、Ref 双向一致性；
7. B-04 候选 artifact/索引；
8. B-05 ValidationEvent；
9. B-06 有效 ReviewEvent 与批准角色；
10. API-07 的 sourceManifestHash / Snapshot root 摘要语义、Release 摘要冲突、D-API03-01 expectedGeneration 等全部待决项已解决。

在以上门禁未全部满足前，API-07 不得暴露成功发布路径。不能用“先发布，后由 B-08 失效”作为过渡方案。

### 4.5 空闭包与完整闭包证明

- **空 Wiki/无关联主题**：只可证明该 fixture 的权威 TopicMapping/SourceMapping 根确实为空、双向查询结果均为空、闭包边界完整；空集不能证明非空生产闭包算法正确。
- **完整闭包启用**：必须用有 Raw→Topic、Topic→多来源、跨主题共享来源、ACL/Principal/Scope 变更和并发发布的受控 fixture，证明旧/新集合无遗漏、无关主题不变、事务失败整体回滚。
- 任一枚举不完整、双向对账不一致、锁后出现新父对象或来源成员变化，必须整笔回滚并从冻结锁序起点重新发现；不能在已持有高层锁时补取低层锁。

---

## 5. 共用持久化与迁移交付（A-02 强制拆分）

### 5.1 WP-02 63 张表完整清单

WP-02 的物理候选口径是 **56 张原领域表 + 7 张辅助表 = 63 张**。下列名称作为迁移闭包清单，不代表本版批准 DDL 执行或变更表结构。

**原 56 张领域表：**

1. \`dataset_release\`
2. \`logical_document\`
3. \`document_version\`
4. \`document_relation\`
5. \`document_review\`
6. \`section_version\`
7. \`evidence_anchor\`
8. \`access_scope\`
9. \`access_scope_member\`
10. \`access_scope_binding\`
11. \`acl_version\`
12. \`policy_guard\`
13. \`policy_version\`
14. \`policy_definition\`
15. \`policy_binding\`
16. \`principal_mapping_guard\`
17. \`principal_mapping_domain\`
18. \`experiment_principal\`
19. \`principal_membership\`
20. \`principal_mapping_dependency\`
21. \`source_mapping_manifest_snapshot\`
22. \`topic_mapping_manifest\`
23. \`source_topic_mapping\`
24. \`topic_mapping_manifest_snapshot\`
25. \`claim_inventory\`
26. \`claim_inventory_section\`
27. \`claim_inventory_claim\`
28. \`claim_inventory_attestation\`
29. \`amendment_scope\`
30. \`amendment_scope_entry\`
31. \`amendment_scope_evidence_ref\`
32. \`scope_review_event\`
33. \`wiki_page\`
34. \`wiki_build\`
35. \`build_source_snapshot\`
36. \`build_source_snapshot_entry\`
37. \`build_source_ref\`
38. \`wiki_contribution\`
39. \`topic_generation\`
40. \`search_index_generation\`
41. \`chunk_record\`
42. \`model_artifact\`
43. \`embedding_record\`
44. \`experiment_config_version\`
45. \`approved_scenario\`
46. \`approved_scenario_revocation_event\`
47. \`query_input_reference\`
48. \`experiment_run\`
49. \`query_run\`
50. \`retrieval_candidate\`
51. \`evidence_use\`
52. \`idempotency_record\`
53. \`idempotency_attempt\`
54. \`publication_event\`
55. \`audit_event\`
56. \`transactional_outbox\`

**7 张辅助表：**

57. \`release_version_member\`
58. \`source_topic_mapping_version\`
59. \`build_snapshot_source_version\`
60. \`wiki_build_validation_event\`
61. \`wiki_build_review_event\`
62. \`wiki_evidence_reference\`
63. \`raw_lifecycle_event\`

不得将辅助表排除在迁移、备份、FK、审计和验收口径之外。完整列/键/FK 定义以 WP-02 Blob 为唯一来源，本表仅用于确认迁移清单闭包。

### 5.2 A-02.1｜迁移批次、FK 闭包和连接身份

必须在迁移实施前形成逐表依赖清单，至少包括：表名、父 UK/PK、子 FK、同序列、循环 FK、延后 ALTER、隐含父锁、所属迁移批次、回滚/重建策略。分批不是“每批只建自己用到的表”即可；任何批次必须满足其启用 API 所需的**完整父子闭包**，不允许先开放写入口再补 FK。

迁移次序遵守 WP-02 §6/§7：

1. 创建全部获批批次需要的表与 PK/UK；循环指针允许按 WP-02 规定先空值初始化。
2. 创建所有非循环 FK，并确保父键已存在且列顺序、类型、字符集/排序规则一致。
3. 在任何业务写入前安装 WP-02 要求的延后循环 FK/ALTER；禁止关闭 \`FOREIGN_KEY_CHECKS\`。
4. 执行迁移后静态 catalog 对账：63 张表清单、列/PK/UK/FK/CHECK、父 UK、索引键长、引擎/页配置和 SQL mode。
5. 对每批输出 FK 闭包报告、孤儿/重复/NULL 形状扫描和迁移 SHA；任何差异停止，不得现场临时删 FK 或改唯一性。
6. 区分 WP-06 引导身份、迁移身份、运行应用身份、只读核验身份；每条实际连接在查询/DDL 前核验 host/port/server UUID/schema/service identity。实例身份不符 fail closed。

**迁移批次建议（表归属必须由 Codex 按 WP-02 FK 图逐项展开，不得仅凭下表顺序猜测）：**

| 批次 | 目的 | 允许进入的实体域 | 准入条件 |
|---|---|---|---|
| DB-00 | 身份、Guard、Policy/Principal、Release 与幂等父根 | 以 WP-02 FK 图确认的根表/父 UK | 不开放业务写 API |
| DB-01 | Raw 文档、版本、关系、审核、章节、证据、ACL/Policy 子项 | Raw 完整 FK 闭包 | A-02.1 静态对账通过 |
| DB-02 | Topic/Source Mapping、Claim/Scope 历史及事件 | Mapping/Claim/Scope 完整 FK 闭包 | 相关待决项仍可使 API 禁用 |
| DB-03 | Wiki Build、Snapshot/Entry/Ref、Validation/Review、Contribution/Generation/Index/Event | Wiki 完整 FK 闭包 | 所有循环 FK 在任何写入前安装 |
| DB-04 | Chunk/Embedding/Experiment/QueryRun/候选/EvidenceUse | 检索和实验完整 FK 闭包 | 模型相关表可建不等于模型获批 |
| DB-05 | 辅助持久化控制面、Outbox/审计及恢复关系核验 | 63 表全量最终闭包 | 共享写控制面验收完成 |

DB-00～DB-05 是迁移验收批次，不是新 P02 任务编号；最终批次可按 FK 图合并，但不得破坏闭包和证据。

### 5.3 A-02.2｜首个写入口前的共享事务控制面

在任何 API-01/02/03/04/05/06/07/15/16/18/19/20/21 业务写入口启用前，必须有一个明确、独立可验收的共享控制面交付，至少包括：

- **IdempotencyRecord**：幂等键、请求摘要、状态、租约/所有者、回放结果和冲突语义；same key/different hash 按冻结契约拒绝。
- **IdempotencyAttempt**：唯一 current processing Attempt、租约/重试/abandoned 语义、终态状态和 Attempt 历史；唯一性约束按 WP-02 生成列/UK 设计实现。
- **Outcome AuditEvent**：成功/失败终态与 Record/Attempt 的复合身份一致，恰一条终态审计；业务事务失败后的失败审计遵循冻结事务边界。
- **TransactionalOutbox**：业务状态、Audit、必要发布事件和 Outbox 在规定事务内原子提交；Outbox 不得用“稍后补写”替代事务一致性。
- **稳定 event_key 与接收端去重**：发送端可至少一次重投；接收端以稳定 event_key 保证效果幂等。没有接收端去重能力的外部副作用保持关闭。
- **恢复协议**：锁序始终 Record→Attempt→Guard→业务实体→事件；旧业务事务必须真实回滚并释放 Record 锁后才能判断租约恢复。RACE-15-D 的断言纳入该任务退出条件。

**首个写入口**是最早任何可能持久化业务状态、生命周期、映射、审核、Scope、Build、Review 或 Publication 的 API。A-02.2 不通过，相关写 API 一律关闭。不能把幂等/审计/Outbox 推迟给 B-09，也不能把异步投递当作业务事务已提交的证据。

### 5.4 A-02 退出条件

- 63 张表逐项对账，7 张辅助表与外键闭包无遗漏；
- 每批 FK 父键、循环 FK 和延后 ALTER 有静态清单及真实实例验证证据；
- 不关闭 FK、不降低唯一性、不更改 WP-02 统计口径；
- 迁移、运行、引导和只读连接身份分别可验证；
- 共享幂等/Attempt/Audit/Outbox/event_key/接收端去重有明确交付、故障断言和 RACE-15-D 证据；
- 真实 MySQL DDL、事务、锁、死锁、回滚、连接池重连测试通过；仅静态解析不能标记 A-02 完成。

---

## 6. Run / InputReference / QueryRun 执行链（A-12 与 A-10 重定责）

### 6.1 A-12.1｜只读 Run/config/InputReference 解析和 Release 门禁

A-12 先交付只读解析服务：校验唯一 ExperimentRun、配置版本、PrincipalMapping 版本、InputReference 的不可变身份、Release 身份、范围/有效性和权限；不在本子项创建普通检索 QueryRun。API-11 的 Release 封存和配置/模型作用域门禁必须作为 API-08 与 API-17 的共同前置，不得只写在 API-11 的说明中。

Release 未封存、身份不唯一、输入不在批准 Release、跨 Release 猜测或权限不可证明时，解析失败并保持零副作用。D-RELEASE-01 和 D17 未批准时，API-08/17 相关 Run 路径关闭。

### 6.2 A-10｜API-08 唯一 QueryRun 创建者

A-10 是普通检索执行入口。一次 API-08 请求在完成 A-12.1 解析和权限/代次预检后，在冻结事务/幂等协议下创建**恰好一个** QueryRun，再执行该次检索并将候选、证据和终态关联到同一 QueryRun。零候选、无答案、受控拒绝和失败分支必须按 WP-03 对应语义归属于该次 QueryRun；不能在重试或空结果时额外生成第二条 QueryRun。若事务失败，则遵循 WP-02 Attempt/Outbox 规则，不留半成品业务状态。

API-08 的最终响应前仍须重新读取新鲜权威状态，复核 Principal/Policy、Release、来源、TopicGeneration、索引代次和全部候选授权；任何一项变化都拒绝旧结果。

### 6.3 A-12.2｜API-12 受控外部关联（默认关闭）

API-12 不是 QueryRun 创建入口，不执行第二次检索，不创建第二条 QueryRun。只有负责人批准 executionRef 的签发主体、受众、有效期、绑定 Run/Principal/InputReference、重放策略、撤销和审计语义，并完成契约追踪后，API-12 才可启用。启用后只能关联 API-08 或 API-17 已创建的唯一 QueryRun 主键；不得接受客户端任意 QueryRun ID 或通过 API-12 重放检索。

未批准前：路由保持关闭/不暴露；不自行承诺 403/404/409/423 或新业务码，不创建记录、不触发外部副作用。

### 6.4 A-12.3｜API-17 历史专项（与普通检索隔离）

API-17 必须单独实现和验收：ApprovedScenarioVersion、唯一有效撤销事件、唯一受控 ExperimentRun、受限 InputReference、Release 封存、历史时点、Vault/受限存储访问授权、响应前再次核验及独立审计。它不能复用普通 Raw Retrieval 的“任意输入”路径，也不能通过 API-12 代替自身创建唯一 QueryRun。P2-12 Gold 隔离未批准时不得接触 Gold；API-17 只能使用明确批准的非 Gold 受控场景夹具，且不得把夹具扩展为 Gold 访问权。

### 6.5 A-11｜API-09 证据链拆分

A-11 在同一任务内分为：
- A-11.1 Raw 证据坐标/hash/原文读取与响应前复核，可作为 Raw Retrieval 切片的前置；
- A-11.2 Wiki 证据必须绑定不可变 Snapshot 根、Entry、Ref、Contribution/Build 和全部来源限制，只有 B-03 的 Snapshot/Entry/Ref 双向一致性完成后才可启用。

API-09 不得仅因 Raw 证据通过就宣称 Wiki 证据通过。每条证据都必须可定位到原文不可变版本；失效、撤回、权限变化、hash/坐标不符或闭包不完整时不得返回正文。

---

## 7. 29 个实施任务目录（编号保持不变）

本节给出每个任务的唯一责任、交付边界、关键依赖和启用条件。候选文件范围仍按 V0.1 对应任务路径；本节没有授权创建任何代码文件。

### 7.1 P02a｜Raw 与 Retrieval 后端

| ID | 任务及唯一责任 | 交付/范围 | 关键依赖与关闭条件 |
|---|---|---|---|
| A-00 | 实施准入/基线核验；负责人批准，ChatGPT 核对 | 授权清单、仓库/分支/Blob、回滚/停止记录 | P02-G0；不满足即停止 |
| A-01 | Lab 后端骨架；Codex | Spring Boot 工程、配置隔离、统一响应、健康探针、构建证据 | A-00；工具链/启动授权 |
| A-02 | 迁移与共享持久化底座；Codex | A-02.1 63 表迁移/FK 闭包；A-02.2 幂等/Attempt/Audit/Outbox/event_key/去重；连接身份与真实事务证据 | A-00/A-01；G0-06；A-02 未通过前禁止所有业务写入口 |
| A-03 | Principal/Capability/Policy/PrincipalMapping；Codex | A-03.1 Principal/Guard/Capability 只读基础；A-03.2 Policy/ACL/PrincipalMapping 写路径、完整正反依赖及同事务全主题同步失效 | A-02；A-03.2 依赖 B-01；WP-04 角色待决；映射不完整则相关路径关闭 |
| A-04 | JCS/Hash/内容身份；Codex | StrictJsonPrevalidator、JCS、SHA-256、字节级 Golden Vector 集成 | A-01；持久化依赖 A-02；库/版本待批时写路径关闭 |
| A-05 | Raw 存储与生命周期；Codex | A-05.1 Raw 根/内容双字节/Hash/只读准备；A-05.2 Raw 写 API、Release/Review/Relation 与完整来源/主题同步失效 | A-02/A-03.2/A-04；A-05.2 还依赖 B-01 完整闭包及 O01/D-RELEASE 等待决；未满足时只允许只读路径 |
| A-06 | Chunk 规范化/分块；Codex | Chunker Profile、章节/坐标映射、确定性摘要；与 ModelArtifact 解耦 | A-04/A-05.1；参数须批准；R08 384/0 仅候选 |
| A-07 | Embedding Runtime；Codex | 模型适配、真实执行身份、Token 证据、模型失败语义 | A-06；WP-05 与 WP-06 模型/SEAL-FT 门禁、G0-07；未通过不得持久化可复现向量 |
| A-08 | Dense 检索；Codex | Float32 向量、模型空间隔离、exact cosine 与重建 | A-02/A-07；模型参数批准；不引入未批 ANN |
| A-09 | BM25 检索；Codex | Raw BM25 派生索引、Analyzer/版本、重建 | A-05.1/A-06；Lucene 版本/许可证批准；只读 fixture 可先做 |
| A-10 | API-08 Retrieval Orchestrator 与唯一 QueryRun 创建；Codex | A/B/C/D 受控路由、候选预算、API-08 唯一 QueryRun、查询前/响应前权威复核 | A-03/A-08/A-09/A-12.1；D-RELEASE、配置和模型门禁；QueryRun 只由此任务创建 |
| A-11 | API-09 Evidence Builder；Codex | A-11.1 Raw 证据；A-11.2 Wiki 证据与全来源响应前复核 | A-03/A-04/A-05.1/A-10；Wiki 子项依赖 B-03 |
| A-12 | Run/InputReference/历史专项；Codex | A-12.1 只读解析与 Release 门禁；A-12.2 API-12 executionRef 关联（默认关闭）；A-12.3 API-17 历史专项（Gold/Vault 待批） | A-02～A-04；WP-09；API-12/17 待决；不得创建 API-08 QueryRun |
| A-13 | API-10 生成门禁；Codex 仅做已批准禁用契约的最小处理 | 生成能力关闭记录、路由/权限/零调用验证 | API-10 未获独立批准；不承诺候选 423 或其他未批响应，不安装/调用 provider |

### 7.2 P02b｜Wiki 生命周期与失效闭环

| ID | 任务及唯一责任 | 交付/范围 | 关键依赖与关闭条件 |
|---|---|---|---|
| B-00 | P02a 输出与 Wiki 入口核验；ChatGPT 组织、Codex 提证据 | 前置审查、缺陷和允许启用 API 清单 | A-00～A-12 适用项已独立审查；A-05.2 写入门禁通过 |
| B-01 | Source/Topic Mapping 权威投影；Codex | Manifest 根/hash/version、成员历史、旧/新闭包枚举、同事务 TopicGeneration/Availability 同步失效 | A-02、A-03.1、A-04、A-05.1；B-01 必须在 A-03.2、A-05.2 写 API、B-02 和 B-07 前完成；O09 未决分支关闭 |
| B-02 | Claim/Attestation/Scope/Review；Codex | Inventory/Attestation、Scope 双投影、历史事件、同事务所有关联 Topic 同步失效 | A-02、A-03.2、A-04、B-01；O01/F-06/角色待决分支关闭 |
| B-03 | API-04 Build/Snapshot；Codex | WikiBuild、Snapshot 根、Entry 规范化物化、Ref 派生索引；双向差集校验 | A-02～A-04、A-11.1、B-01/B-02；完整闭包 |
| B-04 | Wiki 内容/候选索引；Codex | 候选 artifact、hash、SearchIndexGeneration；非生成路径优先 | B-03/A-06～A-09；模型/索引参数批准；未 ready 不进入 Validate |
| B-05 | API-05 Validate；Codex | 不可变 ValidationEvent、校验摘要/当前指针 | B-03/B-04；幂等与 FK 约束 |
| B-06 | API-06 Review；Codex | ReviewEvent、审核人与创建人分离、当前审核指针 | B-05；WP-04 审核角色批准；无权则关闭 |
| B-07 | API-07 Publish；Codex | 来源屏障、全来源/权限/Scope/Release/索引复核、E/N/B CAS、Contribution/双指针/Event 同事务 | A-02～A-05.2、B-01/B-02/B-03～B-06；全部待决关闭；不可依赖 B-08 补权威失效 |
| B-08 | 派生失效清理；Codex | Lucene/向量/缓存/派生对象清理、可重试队列、旧代次不可服务证明 | A-03/A-05/B-01/B-02/B-07 权威事务已交付；本任务不得承担同步权威失效 |
| B-09 | Rebuild/IndexGeneration/恢复；Codex | 派生重建、崩溃恢复、巡检、孤儿处理 | B-04/B-07/B-08；WP-06 SEAL-FT 真实故障注入通过；文件账本未通过不得启用 |

### 7.3 P02c｜最小 UI 与集成

| ID | 任务及唯一责任 | 交付/范围 | 关键依赖与关闭条件 |
|---|---|---|---|
| C-00 | API/UI 范围冻结；Antigravity | 仅对已稳定且获准 API 定义页面、DTO、字段白名单、权限投影 | Raw UI 与 Wiki UI 分别准入；不再让 Raw-only UI 依赖 B-07 |
| C-01 | Vue 工程/会话外壳；Antigravity | Vue/TS/Vite、API client、路由、错误/traceId | C-00、Node/安装授权；不复用正式 OA 会话 |
| C-02 | Raw/Wiki 浏览管理；Antigravity | 已启用 Raw 和 Wiki API 的列表/详情/操作视图 | C-01；Raw 页面可先于 Wiki 发布页面，但只呈现实际启用能力 |
| C-03 | 检索/证据/实验界面；Antigravity | API-08/09/11/12/13 已批准子集、脱敏展示 | C-01、A-10/A-11/A-12；API-12 默认不展示，Gold 不可见 |
| C-04 | 集成回归；Antigravity 集成唯一责任人 | E2E、DTO/错误/权限/失效回归证据 | C-01～C-03、环境与 WP-08 测试执行授权 |

**唯一文件责任原则：** Codex 唯一负责后端源码、迁移和后端 DTO 实现；Antigravity 唯一负责前端源码及消费端类型；WP-03 已批准 API 矩阵是传输语义真源。DTO 变更必须先版本化修改 WP-03 并获批，不得双方各自维护不同字段表。共享配置/迁移路径一次只允许一个写入者；ChatGPT 审查固定 SHA，不与开发者自检混同。Antigravity 是前后端集成责任人；负责人是唯一批准/验收人。

---

## 8. 修订后的依赖图与里程碑

### 8.1 依赖图

\`\`\`mermaid
flowchart TD
  G0["P02-G0 + 专项授权"] --> A01["A-01 工程骨架"]
  A01 --> A02["A-02.1 63 表迁移闭包"]
  A01 --> A04["A-04 JCS / Hash"]
  A02 --> A03["A-03.1 Principal / Guard / Capability 基础"]
  A02 --> A05a["A-05.1 Raw 根与只读内容"]
  A04 --> A05a
  A03 --> A05a
  A05a --> B01["B-01 Source/Topic Mapping + 同步失效"]
  A02 --> B01
  A03 --> B01
  A04 --> B01
  A02 --> A02b["A-02.2 幂等 / Attempt / Audit / Outbox"]
  B01 --> A032["A-03.2 Policy/Principal 写路径 + 同步失效"]
  A02b --> A032
  A032 --> A05b["A-05.2 Raw 写 API + 同步失效"]
  B01 --> A05b
  A05a --> A06["A-06 Chunker"]
  A06 --> A09["A-09 BM25"]
  A06 --> A07["A-07 Embedding Runtime"]
  A07 --> A08["A-08 Dense"]
  A03 --> A12["A-12.1 Run/Input/Release 解析"]
  A02b --> A10["A-10 API-08 + 唯一 QueryRun"]
  A12 --> A10
  A09 --> A10
  A08 --> A10
  A05b --> A10
  A10 --> A11r["A-11.1 Raw Evidence"]
  A05b --> B02["B-02 Claim/Scope + 同步失效"]
  A032 --> B02
  B01 --> B02
  B02 --> B03["B-03 Build/Snapshot/Entry/Ref"]
  B01 --> B03
  A11r --> B03
  B03 --> A11w["A-11.2 Wiki Evidence"]
  B03 --> B04["B-04 Wiki Artifact/Index"]
  B04 --> B05["B-05 Validate"]
  B05 --> B06["B-06 Review"]
  B06 --> B07["B-07 Publish + CAS"]
  A032 --> B07
  A05b --> B07
  B01 --> B07
  B02 --> B07
  B07 --> B08["B-08 异步派生清理"]
  B08 --> B09["B-09 重建/恢复"]
  A10 --> C00R["C-00 Raw UI 契约"]
  C00R --> C01["C-01 UI Shell"]
  C01 --> C02["C-02 Raw UI"]
  B07 --> C00W["C-00 Wiki UI 契约"]
  C00W --> C01
  C01 --> C03["C-03 Retrieval/UI"]
  C02 --> C04["C-04 集成"]
  C03 --> C04
\`\`\`

说明：
- 图中 A-02.1/A-02.2、A-05.1/A-05.2、A-12.1～.3、A-11.1/.2 是原任务内验收分项，不新增任务编号。
- A-05.1 只读准备先于 B-01；B-01 先建立 Source/Topic 完整闭包；A-05.2 才能开放会影响来源的 Raw 写 API，消除 Raw 写路径与 Mapping 闭包之间的循环。
- A-03.2、A-05.2、B-01、B-02 分别拥有自己的同步权威失效事务；B-08 不再作为这些写入口的前置或替代。
- API-08 QueryRun 由 A-10 唯一创建；A-12.1 只读解析先行，API-12/API-17 子项各自受限。
- Raw-only UI 与 Wiki UI 使用 C-00 的两个独立契约准入；Raw UI 不要求等待 Wiki Publish。

### 8.2 修订后里程碑

| 里程碑 | 完成条件 | 之后允许考虑 | 明确禁止 |
|---|---|---|---|
| M0｜准入 | P02-G0 及本批次专项授权 | A-01 | 未批准环境操作 |
| M1｜工程/迁移/共享控制面 | A-01、A-02.1、A-02.2、A-03.1、A-04 适用项通过独立审查和真实验证 | A-05.1、B-01 准备 | 任何业务写 API |
| M2｜Raw 权威输入与检索准备 | A-05.1 只读根/内容、B-01 完整 Source/Topic 闭包、A-03.2 与 A-05.2 同步失效/写路径门禁满足；A-06/A-09 Raw BM25 只读切片完成 | 经单独批准后开放受影响 Raw 写 API；再考虑 A-07/A-08/A-10 | 未解决 O01/Release/角色门禁时不得宣称 API-01/02/15/16 可用 |
| M3｜Raw Retrieval 可复现 | A-07/A-08（若获批）/A-10/A-12.1/A-11.1 适用路径通过真实测试；QueryRun 唯一 | B-02/B-03 | API-12/17 不能因 M3 自动启用 |
| M4｜Wiki 权威输入与候选可验证 | B-02 同步失效、B-03 Snapshot/Entry/Ref、B-04 Artifact/Index、B-05 Validate 完成 | B-06 | 不得发布 |
| M5｜Wiki 审核发布闭环 | B-06/B-07 全部待决关闭；发布 CAS/权威屏障/全来源复核通过 | B-08/B-09、Wiki UI | 不得以异步清理代替同步失效 |
| M6｜最小 UI 集成 | Raw UI、Wiki UI、检索 UI 各自已启用 API 完成联调与回归 | P03（仍需另行授权） | 不得将 UI 完成视为 P03 或 P04 授权 |

**里程碑退出以任务子项实际状态为准。** M2 不再要求一个依赖 M2 后任务的 A-11；M2 的 A-11.1 Raw Evidence 依赖 A-10，故 M2 不得要求 A-11.1 完成。M2 仅完成 Raw 原文定位/哈希基础校验的前置能力（A-05.1/A-04），完整 API-09 Raw Evidence Builder 归 M3 的 A-11.1。Wiki Evidence A-11.2 在 B-03 后。

### 8.3 并行规则

- A-04 与 A-02.1 的静态文档/接口准备可并行；真实 DB 集成依赖 A-02。
- A-08 Dense 与 A-09 BM25 可在 A-06、ModelArtifact 和索引身份边界稳定后并行；BM25 只读 fixture 可先行。
- A-03/A-05/B-01/B-02 的共享锁序和失效接口必须先定义；代码实现可分支进行，但同一事务边界、迁移脚本和共享配置必须单一写入者。
- WP-08 测试细化可并行，测试执行需单独授权。
- C-02 Raw UI 与 Wiki UI 可分别在对应 API 稳定后推进；C-00 不强制全部 UI 等到 B-07。
- 不得并行修改同一 DTO、迁移脚本、锁序实现或共享配置。

---

## 9. 逐 API 启用门禁矩阵（API-01～API-21）

本表是任务分解门禁，不修改 WP-03 契约。状态“关闭”意味着未暴露成功路径或不执行该操作；不等于可自行选定 HTTP/业务错误码。实际响应严格继承 WP-03 已冻结语义，候选语义待批准。

| API | 任务所有者/落点 | 当前准入条件 | 未满足时行为 |
|---|---|---|---|
| API-01 | A-05.2 | A-02 共享控制面、A-03/A-05/B-01 同步闭包、Release D-RELEASE-01、O01 状态投影、权限映射均通过 | 导入成功路径关闭；不得创建 Release 外成员 |
| API-02 | A-05.2 | 同 API-01；旧正文读取权限、版本/关系/hash/CAS 和 Release 追加语义通过 | 修订成功路径关闭；不创建半成品版本 |
| API-03 | A-05.2 + A-03 | 多主题 expectedGeneration 完整集合、撤回与所有关联主题同事务推进/清空指针，权限闭包可证明 | 撤回写入关闭；不得仅写 Raw 状态不失效 |
| API-04 | B-03 | B-01/B-02 权威输入、O09、全来源授权闭包、锁后 current-read、Snapshot/Entry/Ref 双向一致 | Build 创建关闭；空来源/不完整闭包按 WP-03 语义拒绝 |
| API-05 | B-05 | B-03 根/Entry/Ref 已核验、候选 artifact/hash/index ready、共享幂等审计 | Validate 关闭；失败不写当前头 |
| API-06 | B-06 | API-05 当前有效 ValidationEvent、批准的 reviewer capability、reviewer != creator | Review 关闭；不得接受客户端 reviewer/time/hash |
| API-07 | B-07 | A-03.2/A-05.2/B-01/B-02 同步失效先行；B-03～06 完成；Release、E/N/B CAS、摘要语义和全来源复核全部获批 | Publish 成功路径关闭；不得使用 B-08 后补权威失效 |
| API-08 | A-10 + A-12.1 | Run/InputReference 唯一解析、API-11 Release 封存、实验配置/模型作用域、权限/来源/Generation 查询前和响应前复核；A-10 恰建一个 QueryRun | QueryRun/检索路径关闭；不得由 API-12 代建 |
| API-09 | A-11.1/.2 | Raw 坐标/hash；Wiki Snapshot root/Entry/Ref/Contribution/Build 和全来源权限闭包；响应前复核 | 未完成来源类型的证据路径分别关闭，不以 Raw 通过推定 Wiki 通过 |
| API-10 | A-13 | 生成能力始终关闭；只有未来单独批准生成方案和禁用/启用响应契约后才可变更 | 不调用 provider、不创建生成 Run；不擅自承诺 423/RESOURCE_NOT_READY |
| API-11 | A-12.1 | Release 状态/封存、配置版本、模型作用域和 Principal/权限可验证 | Run 解析失败/关闭；D-RELEASE 未决则 API-08/17 同步关闭 |
| API-12 | A-12.2 | executionRef 签发、受众、有效期、Run/Input/Principal 绑定、重放/撤销/审计全部批准 | 路由关闭，不创建 QueryRun、不接受任意 ID |
| API-13 | A-12.1/.3 | 运行记录读取权限、字段脱敏白名单、分页/导出规则批准；Gold 永不进入普通输出 | 受限读取关闭；不得泄露输入正文/凭据 |
| API-14 | A-05 | metadata/body 分离、字段白名单、分页及授权语义按 WP-03 | 未批准字段不返回；metadata 权限不推导正文权 |
| API-15 | A-05.2 | O01 Raw lifecycle 六态与 SourceManifest 四态投影冲突裁定；审核事件、内容 hash、reviewer capability、完整失效 | API-15 状态写入关闭；不擅自将 approved/rejected 映射为某个四态 |
| API-16 | A-05.2 | O01 决策、发布人/审核人规则、Release/SourceManifest 摘要与全部受影响 Topic 失效同事务 | 发布写路径关闭；不绕过 Raw 状态投影冲突 |
| API-17 | A-12.3 | ApprovedScenarioVersion、唯一撤销事件、唯一 Run、受限 InputReference、Release、Vault/Gold 访问批准、响应前复核 | 历史专项关闭；普通 Retrieval 不能替代 |
| API-18 | B-02 | Inventory CAS、完整 Section/Anchor、不可变新版本、共享事务控制面；当前投影保持契约语义 | 写入关闭；CAS 失败零副作用 |
| API-19 | B-02 | 两侧 Document/Inventory、双 CAS、Attestation 完整性、O01/F-06 历史引用语义、完整失效闭包 | 对应晋升/审核分支关闭；不猜历史引用 ID/null 投影 |
| API-20 | B-02 | 两侧 Scope 根/Entry/EvidenceRef、双投影、历史引用、完整关联 Topic 失效 | 写入关闭；不能仅更新单侧 |
| API-21 | B-02 | 当前 Scope 身份、唯一终态 ReviewEvent、当前指针与历史事件规则、完整失效 | 审核关闭；不得覆盖历史 |

---

## 10. 待决事项登记（保留 18 项，逐项映射）

以下编号沿用 V0.1 的 P02-D01～P02-D18；本版补充影响 API、任务、启用条件和负向验证。状态不因任务分解自动改变。

| 编号 | 待决事项 | 影响任务/API | 未批准时必须关闭 | 解除条件/证据 |
|---|---|---|---|---|
| P02-D01 | WP-04 角色/capability 候选矩阵 D01A/B、D02～D05、D07A/B、D08 | A-03/A-05/B-02/B-06/B-07；API-01～07、14～21 | 对应写/审/发 capability | 负责人逐项批准并更新决策记录 |
| P02-D02 | D-RELEASE-01：Release 可追加状态、封存时点、成员不可变 | A-05/A-12.1/A-10；API-01/02/08/11/17 | Release 写入及依赖 Run | 明确 Release 状态机/成员规则并更新 WP-03 追踪 |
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
| P02-D17 | Release 与历史 QueryInputReference 唯一绑定策略 | A-12.1/A-10/A-12.3；API-08/11/17 | 普通及历史 Run 解析 | 与 D02 一起闭环，明确唯一 Release、历史时点和输入身份 |
| P02-D18 | 文件存储路径、备份、恢复和密钥托管 | A-04/A-05/A-12/B-04/B-09 | 外部内容写、封存和恢复 | 负责人批准存储/备份/密钥方案与操作权限 |

### 10.1 必须单独列入门禁但不另增待决编号的冲突

- **O01**：Raw lifecycle 六态与 SourceMappingManifest 四态投影冲突；API-15/16 及依赖发布保持关闭，直至负责人裁定。
- **F-06**：Scope 历史审核引用应保留历史 ID 还是在当前投影置 null 未获批准；API-19/20/21 对应投影保持关闭。
- **O09**：TopicMapping 成员重绑、退休后是否允许以新 ID 再加入未获批准；对应 API-04/07 与 B-01 分支关闭。
- **D-API03-01**：多主题失效时 expectedGeneration 完整 CAS 语义待裁定；API-03 对应分支关闭。
- **C-ATTEST-ERROR / C-QUERY-RUN**：错误语义和 QueryRun 唯一性需按 WP-03 追踪，API-19 与 API-08/12/17 不得自行补码。
- **C-WIKI-REVIEW**：API-07 的 sourceManifestHash、Snapshot 根摘要、Raw Review hash 和发布摘要冲突未闭环；API-07 关闭。
- **D-API10-01**：423/RESOURCE_NOT_READY 仅候选，不得作为确定响应实现；API-10 保持关闭。
- **API-12 executionRef**：签发、受众、有效期、重放/撤销/审计未批准，API-12 保持关闭。
- **API-17 Vault/Gold**：访问授权和隔离方案未批准，API-17 保持关闭。
- **Release 摘要冲突**：Release manifest/hash 与 Snapshot root/hash 不得由实施方自行选择或互换；与 D02/D04/C-WIKI-REVIEW 共同处理。

---

## 11. Codex 五项 P1 与四项 P2 修订闭环矩阵

| 审查编号 | 原问题 | V0.2 修订位置 | 关闭证据要求 |
|---|---|---|---|
| P1-01 / WP07-F01-01 | M2 要求 A-11，A-11 依赖 A-10，A-10 被推迟至 M2 后；Raw UI 被 Wiki Publish 阻塞 | §6.5、§7 A-11、§8.1～8.3 | 任务图、任务依赖、里程碑退出条件逐项一致；Raw UI/Wiki UI 独立准入 |
| P1-02 / WP07-F02-01 | Raw/Claim/Scope/Publish 写入口早于完整权威失效 | §4.1～4.5、§7 A-03/A-05/B-01/B-02/B-07/B-08、§8 | 每种权威写入口唯一事务所有者；同事务完整失效；B-08 仅异步清理；正反闭包和并发回滚测试 |
| P1-03 / WP07-F02-02 | 迁移辅助表/FK 闭包和共享幂等/审计/Outbox 无首个写入口前交付 | §5、§7 A-02、§8 M1 | 63/63 表清单、每批 FK 父 UK/循环 ALTER 闭包、共享控制面、RACE-15-D 真实证据 |
| P1-04 / WP07-F03-01 | Run/InputReference/QueryRun/API-12/API-17 职责混乱 | §6、§7 A-10/A-12、§9 API-08/11/12/13/17 | API-08 恰创建一条 QueryRun；API-12 只关联；API-17 独立专项；Release 同时约束 08/17 |
| P1-05 / WP07-F04-01 | 18 项登记未覆盖所有 API 分支和批准门禁 | §9、§10、§10.1 | 21/21 API 有任务所有者、门禁和关闭行为；所有候选响应不冒充批准 |
| P2 / WP07-F05-01 | DTO 真源、文件所有权、集成责任不清 | §7 唯一文件责任原则、C-00～C-04 | WP-03 是传输真源；Codex/Antigravity 唯一职责；Antigravity 单一集成责任 |
| P2 / WP07-F06-01 | Chunker 与 Embedding 绑定、BM25 小切片未拆清 | §7 A-06～A-09、§8 | Chunker Profile 与 ModelArtifact 分离；BM25 fixture 仅限只读/获批范围；Dense 独立门禁 |
| P2 / WP07-F04-02 | A-07/A-08 模型证据与 WP-06 SEAL-FT 门禁未闭合 | §7 A-07/A-08/A-12/B-09、§10 P02-D06/D10 | A-07 证据生产、A-08 消费、A-12 封存、B-09 恢复都绑定 WP-06 门禁；Not Run 不伪称通过 |
| P2 / WP07-F01-02 | CLI/实验驱动、TopicMapping 初始管理责任不清 | §7 A-00/A-12/B-01、§8.3 | 受控 CLI/实验驱动纳入 A-12.1/A-10 验收；TopicMapping 初始化和变更由 B-01 管理，不新增 API |

---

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
| A-12 | API-11/12/13/17 | ExperimentRun、QueryInputReference、ApprovedScenario | Release 唯一性、executionRef 重放、历史撤销、脱敏、Gold 隔离 |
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
| \`backend/**\` | Codex | Java API、领域服务、事务、数据库、模型客户端、后端测试 |
| \`frontend/**\` | Antigravity | Vue 页面、组件、路由、API client、前端测试 |
| \`datasets/**\` | 负责人批准的数据任务 | V0.3-R2 只读；Gold/Manifest 不写入共享路径 |
| \`docs/implementation/**\` | ChatGPT（02）牵头 | 实施记录、契约追踪、变更建议 |
| \`docs/reviews/**\` | 对应独立审查方 | Codex 技术自检/审查与 ChatGPT 独立复核分开 |
| \`docs/deliveries/**\` | 实际交付责任人 | 记录 SHA、测试原始证据、未验证事项 |

- 本阶段只编制文档；P02 分支须在未来取得 P02 明确授权后再创建。
- 任务分支仅限 \`docs/p01-04-implementation-spec\`；不合并 \`main\`。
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
| WP-07 V0.2 | 本文件候选草案，待 Codex 技术可行性审查、ChatGPT 修订后复核、负责人验收 |
| 任务编号 | 29 个原编号全部保留 |
| 待决事项 | 18 项编号保留，并补充接口/任务门禁映射 |
| API | API-01～API-21 均有任务所有者和准入条件；不表示已启用 |
| P02 代码 | Not Started / Not Authorized |
| 软件安装/环境变量/服务操作 | Not Run / Not Authorized |
| 数据库连接/建库/账号/DDL/DML | Not Run / Not Authorized |
| 模型下载/推理/外部 API | Not Run / Not Authorized |
| Gold 访问 | Not Run / Not Authorized |
| 构建、HTTP、W/RACE、SEAL-FT、性能 | Not Run |

### 16.2 WP-07 V0.2 退出条件

- [x] 保留 V0.1 29 个任务编号和 18 项待决编号。
- [x] 明确同步权威失效由每个权威写事务所有者负责，B-08 仅处理异步派生清理。
- [x] 明确 A-02 迁移 63 张表（56+7）、FK 闭包及首个写入口前共享持久化控制面。
- [x] 明确 A-12.1 Run/Input 解析、A-10 唯一 QueryRun 创建、A-12.2 API-12 关联、A-12.3 API-17 历史专项。
- [x] 逐项绑定 API-01～API-21 的任务所有者、门禁和关闭条件。
- [x] 单列 O01、F-06、O09、D-API03-01、C-ATTEST-ERROR、C-QUERY-RUN、C-WIKI-REVIEW、D-API10-01、Release 摘要冲突。
- [x] 修正 M2/M3/M4/M5 依赖顺序，并拆分 Raw UI/Wiki UI 准入。
- [x] 明确 DTO 真源、唯一文件责任和集成责任人。
- [x] 将 WP-06 SEAL-FT 门禁绑定模型证据生产/消费和恢复任务。
- [ ] Codex 对 V0.2 实际文件进行技术可行性审查。
- [ ] ChatGPT 对 Codex 审查后的 V0.2 修订进行独立复核。
- [ ] 负责人最终验收 WP-07。

### 16.3 授权边界

本次负责人批准仅授权 ChatGPT 在 P01-04 专属分支编制 WP-07 V0.2 文档。它不授权 P02 业务代码、软件安装、环境变量修改、服务注册/启动、数据库连接/建库/账号/DDL/DML、模型下载/运行、外部/付费 API、Gold 访问、真实环境测试、正式 OA 工程/数据库变更或合并 \`main\`。P01-04 整体仍须完成 WP-01～WP-09、整体独立审查和负责人验收；P02 仍须单独明确授权。

**V0.2 当前结论：Candidate / Awaiting Codex Technical Review。** 任何审查发现的新依赖冲突必须先修订本文件并保留历史，不得以本版已提交为由跳过审查。

---

## 17. 依据与参考

1. \`docs/AGENTS.md\`（仓库根目录 AGENTS.md）及 \`docs/AI_GITHUB_COLLABORATION_PROTOCOL.md\` V1.0。
2. \`docs/DECISIONS.md\`：L-009～L-016，尤其 L-011、L-012、L-013、L-014、L-016。
3. \`docs/tasks/P01-04_IMPLEMENTATION_SPEC.md\`：WP-07 任务范围、交付物、职责和 P01-04 退出条件。
4. \`docs/tasks/P02_IMPLEMENTATION_BREAKDOWN_DRAFT.md\` V0.1：历史任务分解及 29 个任务编号。
5. \`docs/reviews/WP-07_CODEX_TECHNICAL_REVIEW_V0.1.md\`：5 项 P1、4 项 P2 技术审查。
6. \`docs/reviews/WP-07_CHATGPT_INDEPENDENT_REVIEW_V0.1.md\`：ChatGPT 独立规格复核。
7. \`docs/design/P01_MVP_MODULE_ARCHITECTURE_V0.1.md\`：模块职责和数据流。
8. \`docs/design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md\`：63 张候选表、FK/UK、事务、锁序、迁移及 O01/O09/F-06。
9. \`docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md\`：API-01～API-21 实施矩阵及待决语义。
10. \`docs/design/P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.2-R1.md\`：Capability 规则和待决角色映射。
11. \`docs/design/P01_MODEL_RUNTIME_JCS_SPEC_V0.2.md\`：模型身份、Token 证据、JCS/Golden Vector。
12. \`docs/design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.4.md\`：MySQL/Windows/模型/封存与 SEAL-FT 门禁。
13. \`docs/research/OA_AI_R08_MVP_ARCHITECTURE_PROPOSAL.md\`：仅候选研究方向。
