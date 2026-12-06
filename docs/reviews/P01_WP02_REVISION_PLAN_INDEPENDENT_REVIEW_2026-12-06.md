# P01-WP02 Revision Plan 独立技术复审报告

[ChatGPT/03 独立技术审查] [P01-WP02-REVISION-PLAN] [f83baefc146861debe909f9cca6392264f231072]

| 元数据 | 值 |
|---|---|
| Task ID | P01-WP02-REVISION-PLAN-REVIEW |
| Deliverable Type | INDEPENDENT_REVIEW |
| Reviewer | ChatGPT（03｜开发监督、独立审查与测试验收） |
| Review Status | REVISION_REQUIRED_BEFORE_OWNER_APPROVAL |
| Repository | zoujunh/OA-Knowledge-Lab |
| Reviewed PR | #1（Draft / Open） |
| Reviewed Delivery Commit | f83baefc146861debe909f9cca6392264f231072 |
| Reviewed Artifact Blob | 2379a5d6d448f075239652688e73f1f46c29cc43 |
| Reviewed Artifact | docs/reviews/P01_WP02_REVISION_PLAN_2026-12-06.md |
| Base Branch / Commit | docs/p01-04-implementation-spec @ 535d6d57d697995208fb17e6d97e54a4fb2e4ed5 |
| Frozen Contract Branch / Commit | docs/p01-02-contract-v09 @ 0bc14643f50d946971715ecdc9349a59d7d65605 |
| Review Branch | chatgpt/p01-wp02-revision-plan-review-20261206 |
| Review Date | 2026-12-06 |
| Owner Approval | PENDING |
| Actual WP-02 Revision Authorization | NOT GRANTED |

> 本报告是对修订方案的独立静态文档审查，不是负责人批准，不授权创建 WP-02 V0.2 正式规格、修改冻结契约、执行 DDL/DML 或进入 P02。

## 1. 执行结论

**结论：修订方案覆盖面较完整，主要技术方向基本正确，但存在两项必须修正的关键缺口和若干重要澄清项，暂不建议负责人批准该方案进入实际修订。**

分项结论：

| 审查维度 | 结论 | 说明 |
|---|---|---|
| GitHub 交接真实性 | PASS | PR、Commit、Blob、唯一变更文件已独立核验 |
| 基线与冻结文件身份 | PASS | WP-02 基线及 V0.2.7 冻结分支与指定 SHA 一致 |
| 缺陷覆盖完整性 | PASS WITH CONDITIONS | 覆盖 P0、P1、P2、P3、O01～O10；覆盖不等于每项设计已闭合 |
| P0-01 JCS v2 | PASS | 字段映射正确，两个示例摘要已独立复算 |
| BuildSourceSnapshot / Ref | REVISION REQUIRED | 根字节、Entry 与 Ref 的权威关系仍有歧义 |
| 全局锁序 | REVISION REQUIRED | 摘要遗漏冻结排名中的 WikiContribution |
| Wiki 校验与审核事件 | REVISION REQUIRED | 物理持久化目标仍是二选一候选，没有形成可追溯 FK 目标 |
| 负责人决策与延期状态 | REVISION REQUIRED | O05/O07 状态标签与现有批准记录不一致 |
| DDL、数据库和并发实测 | NOT EXECUTED | 本轮未执行 DDL、数据库、构建或 RACE 测试 |

## 2. GitHub 交付核验

### 2.1 PR 与 Git 对象

直接读取 GitHub 后确认：

- PR #1 标题为 [AI-HANDOFF][P01-WP02] WP-02 Revision Plan。
- PR 状态为 Open，Draft 为 true，未合并。
- PR 声明 Base Branch 为 docs/p01-04-implementation-spec，Base Commit 为 535d6d57d697995208fb17e6d97e54a4fb2e4ed5。
- PR 声明 Delivery Branch 为 codex/p01-wp02-revision-plan-20261206，Delivery Commit 为 f83baefc146861debe909f9cca6392264f231072。
- 实际读取的交付文件 Blob 为 2379a5d6d448f075239652688e73f1f46c29cc43，与交付回执一致。
- PR 文件清单只有 docs/reviews/P01_WP02_REVISION_PLAN_2026-12-06.md。
- PR patch 是该文件从零新增的 416 行内容，没有显示其他文件修改。
- 对比结果显示 Base Branch 当前仍指向指定 Base Commit；Delivery Branch 当前与 Delivery Commit 完全一致；冻结分支仍与冻结 Commit 完全一致。
- 未发现 PR 审查评论或 Review Thread。

固定链接：

- PR：https://github.com/zoujunh/OA-Knowledge-Lab/pull/1
- 交付文件：https://github.com/zoujunh/OA-Knowledge-Lab/blob/f83baefc146861debe909f9cca6392264f231072/docs/reviews/P01_WP02_REVISION_PLAN_2026-12-06.md
- 交付 Commit：https://github.com/zoujunh/OA-Knowledge-Lab/commit/f83baefc146861debe909f9cca6392264f231072

**交付真实性核验通过。** 该结论仅证明 GitHub 对象和文件身份一致，不代表方案技术验收通过。

### 2.2 实际读取的关键基线

本轮直接读取并对照了：

| 文件 | 固定身份 / 用途 |
|---|---|
| AGENTS.md | Base Commit 535d6d5 |
| docs/AI_GITHUB_COLLABORATION_PROTOCOL.md | Base Commit 535d6d5，V1.0 |
| docs/PROJECT_STATUS.md | Base Commit 535d6d5 |
| docs/DECISIONS.md | Base Commit 535d6d5 |
| docs/tasks/P01-04_IMPLEMENTATION_SPEC.md | Base Commit 535d6d5 |
| docs/design/P01_MVP_MODULE_ARCHITECTURE_V0.1.md | Base Commit 535d6d5 |
| docs/design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.1.md | Base Commit 535d6d5，Blob d6247a63129ea8b12777095720166abc55acd508 |
| docs/design/P01_LOGICAL_DATA_MODEL_V0.2.7_PATCH.md | Frozen Commit 0bc1464 |
| docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md | Frozen Commit 0bc1464 |
| docs/contracts/P01_MINIMAL_API_CONTRACT_V0.2.7_PATCH.md | Frozen Commit 0bc1464 |
| docs/acceptance/P01_02_V0.2.7_FREEZE_APPROVAL.md | Approval Commit 4297aada3f71bff1e6a23fb2153bf2bee7b3c1dc |

上一轮独立审查原件也可从当前 Project 文件资料读取，但该原件不是本次 GitHub PR 的文件，不把它误称为 GitHub 已提交证据。

## 3. 必须修正的问题

### F-01｜BLOCKER：全局锁序摘要遗漏 WikiContribution

**证据**

冻结技术契约 V0.2.7 第 3 节明确给出 28 个唯一锁排名。第 90 层的顺序为：

1. WikiContribution：entity_type_rank 10
2. BuildSourceSnapshot：entity_type_rank 20
3. BuildSourceSnapshotEntry：entity_type_rank 30
4. SourceTopicMapping：entity_type_rank 40
5. PrincipalMappingDependency：entity_type_rank 50
6. BuildSourceRef：entity_type_rank 60

Codex 方案第 6 节的全局顺序写为：

Build(80) → TopicMapping(85) → Snapshot/Entry/Mapping/Dependency/Ref(90) → Generation(100) → Index(110) → events(120)。

其中遗漏 WikiContribution(90,10)。但同一方案的 API-07 写路径又明确把 contribution 纳入候选发布闭包。因此全局锁序文字与 API-07 实际闭包不完整。

另外，方案将 PolicyGuard 与 PrincipalMappingGuard 合并写成 Policy/PrincipalGuard，没有显式写出冻结顺序 PolicyGuard(10,0) → PrincipalMappingGuard(20,0)，也没有展开第 60、70 层的 entity_type_rank 顺序。

**风险**

如果后续实施人员按该摘要而非完整冻结顺序规划 API-07，可能在同一层内遗漏或错误安排 WikiContribution 锁；这与“保留 28/28 排名”的声明不一致。

**要求修正**

- 在第 6 节完整列出冻结的 28 个实体类型及其 (lock_layer_rank, entity_type_rank)。
- 明确第 90 层 WikiContribution 必须先于 BuildSourceSnapshot。
- 明确 PolicyGuard 先于 PrincipalMappingGuard。
- 展开第 60、70 层的精确顺序。
- 逐个写路径列出的闭包必须映射到该全序，不得只写层号。
- API-07 必须明确 WikiContribution 与 PublicationEvent、TopicGeneration、SearchIndexGeneration 的锁和写入边界。

冻结依据：
https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md#L231-L262

被审方案：
https://github.com/zoujunh/OA-Knowledge-Lab/blob/f83baefc146861debe909f9cca6392264f231072/docs/reviews/P01_WP02_REVISION_PLAN_2026-12-06.md#L340-L360

### F-02｜BLOCKER：BuildSourceSnapshot 根、Entry 与 Ref 的权威关系未闭合

**证据**

冻结技术契约 V0.2.7 第 1.3 节规定：

- BuildSourceSnapshot 是 API-04 创建的不可变双输入快照。
- 根包含 topic_mapping_snapshot、source_mapping_snapshots、sources 和对应 hash。
- Snapshot 创建后不可原地修改。
- BuildSourceRef 是派生反向索引，不是 Build 集合发现的唯一权威。
- Ref 必须与 Snapshot.sources 一一对应；缺失、重复、额外或错绑均 fail closed。

Codex 方案第 5.6 节 #35 提到 Snapshot 根 bytes，第 5.6 节 #36 又保留 Entry 子表；但第 5.7 节 build_source_snapshot 项写成“明确 source 快照从 BLOB 或不可变子表取”。

**问题**

方案没有明确最终权威表示，也没有明确 BLOB、Entry、Ref 三者之间的完整一致性责任。若把“或”理解为只保留其中一种，会使根 hash、Entry 枚举和 Ref 反向索引之间缺少可验证的对应关系。

**要求修正**

必须明确选定并写入修订追踪矩阵：

- 哪个对象是 BuildSourceSnapshot 的规范化权威内容；
- 根 JCS bytes/hash 如何保存和复算；
- Entry 是根的规范化物化行还是独立权威数据；
- Ref 如何从 Entry 派生；
- API-04 创建时如何同事务写入并比较；
- 来源撤回、TopicMapping 变更时，如何以 Snapshot 完整枚举 Build，并与 Entry/Ref 双向差集核验；
- 若选择由子表重建根，必须定义无歧义的重建排序、字段 null 规则、字节编码和 hash 复算，不得只写“从子表读取”。

建议方向：保留不可变根 JCS bytes/hash 作为快照身份权威，Entry 作为可索引的规范化物化表示，Ref 作为派生反向索引；三者必须有可执行的一致性断言。若拟采用其他方式，必须证明等价并标明候选性质。

冻结依据：
https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md#L62-L79

被审方案：
https://github.com/zoujunh/OA-Knowledge-Lab/blob/f83baefc146861debe909f9cca6392264f231072/docs/reviews/P01_WP02_REVISION_PLAN_2026-12-06.md#L270-L290

## 4. 重要问题

### F-03｜IMPORTANT：API-05/API-06 校验与审核事件没有确定物理落位

方案第 5.4 节提出“专门事件表或定型审计子类型”，第 5.6 节 #34 又要求 WikiBuild 保存校验/审核事件 FK，但没有选定 FK 的实际目标，也没有列出完整的事件表结构。

必须在修订方案中选定推荐路径，或提供明确的二选一决策记录，至少定义：

- 事件身份和主键；
- Build 与候选 artifact/output hash 的绑定；
- API-05 校验结果的不可变字段；
- API-06 reviewer、decision、时间和被审核 hash；
- reviewer 与候选生成者的职责分离约束；
- 同一候选 hash 的重复校验/审核规则；
- WikiBuild 到事件的复合 FK/唯一键；
- 事件与 AuditEvent 的职责边界。

不得仅在 WikiBuild 中留一个未定义目标的“validation/review event FK”。

### F-04｜IMPORTANT：O05/O07 的状态标签没有批准依据

方案第 7 节将 O05、O07 标记为 DEFERRED_WITH_APPROVAL，但当前 DECISIONS.md 的 L-011 只批准 P01-04 的 WP-01～WP-09 规格编制，并没有批准 O05/O07 的延期决策。

同时，WP-05、WP-07 都属于当前 P01-04 工作包，不是已经批准跳过的后续阶段。

**要求修正**

- 若只是等待同一 P01-04 内的工作包完成，改为 PENDING_WP-05、PENDING_WP-07。
- 若确实需要把事项延期到 P01-04 之外，改为 NEEDS_OWNER_DECISION，并提交延期影响和批准点。
- 只有获得明确负责人批准后，才能标记 DEFERRED_WITH_APPROVAL。

依据：
https://github.com/zoujunh/OA-Knowledge-Lab/blob/535d6d57d697995208fb17e6d97e54a4fb2e4ed5/docs/DECISIONS.md#L138-L147
https://github.com/zoujunh/OA-Knowledge-Lab/blob/535d6d57d697995208fb17e6d97e54a4fb2e4ed5/docs/PROJECT_STATUS.md#L73-L87

被审方案：
https://github.com/zoujunh/OA-Knowledge-Lab/blob/f83baefc146861debe909f9cca6392264f231072/docs/reviews/P01_WP02_REVISION_PLAN_2026-12-06.md#L381-L390

### F-05｜IMPORTANT：O01 候选 B 尚不能作为语义完整的安全方案

方案建议把 approved 和 rejected 都投影为 pending_review，并依赖 document_reviews 区分真实审核结论。

该方案只有在 pending_review 被明确重新定义为“已进入发布前流程但尚未发布的可见性状态”，且所有消费者都不得把它解释为“仍等待审核”时，才可能成立。

当前方案尚未完整规定：

- 已批准但未发布时，pending_review 的精确定义；
- 已驳回时，为什么仍保持 pending_review；
- 驳回后是否进入 draft、重新提交如何推进 review 序号；
- 哪些消费者可以只读取 Manifest，哪些必须同时读取 document_reviews；
- 旧 v3 快照和新投影如何区分。

**要求修正**

保留方案 A 作为当前推荐方向；方案 B 需补齐上述语义和消费者约束后，才能称为合理候选。否则应撤下方案 B，或改为独立 review_decision 投影并明确 lifecycle_state 的职责。最终选择仍由负责人决定。

### F-06｜IMPORTANT：Scope 失效后的 ReviewEvent 投影必须在矩阵中保持待决状态

方案第 3 节明确把失效 Scope 的 scope_review_event_id 是置 null 还是保留历史 ID 列为负责人待决事项；但第 4.2 节失效行直接写“当前审核指针 NULL”。

冻结逻辑模型要求失效后保留最近 Scope hash、将两侧状态置为 unresolved，并保留 ReviewEvent 的不可变历史引用。API 契约也要求旧 ReviewEvent 保留历史。

**要求修正**

- 将第 4.2 节失效行的 scope_review_event_id 标记为“待负责人决定”，不要让状态矩阵看起来像已经选择 null。
- 明确区分 DocumentRelation.current_scope_version_id（当前 Scope 指针）与 Manifest 中 scope_review_event_id（Scope 版本的审核事件引用）。
- 无论投影字段最终选 null 还是保留 ID，旧 Scope 和 ReviewEvent 记录必须不可变保留。
- 在冻结 T/L/API 补丁前不得固定该字段语义。

冻结依据：
https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/design/P01_LOGICAL_DATA_MODEL_V0.2.7_PATCH.md#L151-L173
https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/contracts/P01_MINIMAL_API_CONTRACT_V0.2.7_PATCH.md#L280-L297

## 5. 建议补强项

### S-01｜Mapping 历史元组的物理存储路径

方案已经正确识别 O09：mapping_id 重绑和删除后重新加入需要负责人裁定。

但“不可变历史 tuple”还需要明确存储位置：

- 是保留在不可变 TopicMappingManifest snapshot BLOB 中；
- 还是建立独立 append-only mapping history 表；
- 若两者都存在，哪个是权威、哪个是索引；
- 旧 BuildSourceSnapshot 如何按 mapping_id + mapping_version 找到原始绑定；
- 退休 ID 是否允许复用。

在 O09 决策前可以保留候选，但 WP-02 V0.2 不应留下无物理定位方式的“历史 tuple”。

### S-02｜复合索引长度和 MySQL page size

方案已注意到 8 KiB page 下 1536 字节索引上限与候选复合键长度冲突，这是正确的风险提示。

建议将每个新增复合 UK/FK 索引的最大字节预算列成表，并明确：

- 哪些键在 16 KiB page 下可行；
- 哪些键在 8 KiB page 下不可行；
- 是否需要缩短 SID、改用紧凑二进制 ID 或调整键结构；
- 目标 MySQL 配置由 WP-06 实际核验。

不能仅保留“WP-06 后续验证”，而不让 WP-02 给出受影响索引清单。

### S-03｜O01 版本化兼容边界

方案 A 的方向较清晰。正式提交负责人前，建议增加 schema_version 迁移矩阵：旧 v3 快照如何验证、哪些新数据使用新版本、旧字节是否完全保留、Manifest hash 与相关 Build/TopicGeneration 如何原子失效。

## 6. 独立验证通过项

### 6.1 ClaimInventory JCS v2

已按方案中展示的紧凑 JSON 字节独立计算 SHA-256：

- p-a：39cf877e57dc6f137afc6b13f5a146b65be152ea307f23e01cdec2aee0e13302
- p-b：7f7225eb1a778c1d856b71d40b295f522bdc213911a3cd278a289899dc6296d1

两者与 Codex 方案给出的摘要一致。该验证只证明这两个展示样例的字节摘要正确，不代表 RFC 8785 实现、跨语言一致性、API 身份覆盖或真实事务已通过。

### 6.2 其他核验

- P0-01 的 11 个根字段与冻结 V0.2.5 ClaimInventory v2 契约方向一致。
- API-19 将审核人分别与 DocumentVersion 创建者、Inventory 编制者比较的方向正确。
- BuildSourceSnapshot v3 六字段根对象及 sources 19 字段方向与冻结契约一致。
- O01 的四态投影与 API-15/API-16 业务状态之间确有冻结语义冲突。
- API-19 最新候选与双 CAS 的修订方向正确。
- 方案覆盖 20 项缺陷、10 个开放问题、56 张候选表、14 条 DDL 示例及 API-01～API-21，覆盖矩阵可追踪。
- 方案没有声称已执行 DDL、数据库或 RACE 测试，这一状态表述正确。

## 7. 修订后重新提交要求

Codex 不应覆盖当前历史交付文件。建议新增修订版本，例如：

docs/reviews/P01_WP02_REVISION_PLAN_2026-12-06_R1.md

修订至少应关闭：

1. F-01：补齐全部 28 个冻结锁排名及 WikiContribution。
2. F-02：明确 Snapshot 根、Entry、Ref 的权威与派生关系。
3. F-03：明确 API-05/API-06 事件持久化方案及完整 FK/唯一约束。
4. F-04：修正 O05/O07 状态标签。
5. F-05：补齐 O01 候选 B 语义或撤下该候选。
6. F-06：在 Scope 状态矩阵中保留明确的负责人待决标记。

重新提交时必须：

- 使用新的专用交付分支或按协作协议提交新版本；
- 保留 PR #1、Commit f83baefc... 和原 Blob；
- 新报告记录修订前后差异；
- 不修改 WP-02 V0.1 和 P01-02 V0.2.7 冻结文件；
- 不合并 PR；
- 不执行 DDL、数据库操作或业务开发。

## 8. 最终状态

| 项目 | 状态 |
|---|---|
| GitHub 交接真实性 | PASS |
| 修订方案独立审查 | REVISION_REQUIRED_BEFORE_OWNER_APPROVAL |
| P0-01 合成摘要复算 | PASS（仅两个展示样例） |
| WP-02 V0.1 是否修改 | NO |
| P01-02 冻结契约是否修改 | NO |
| DDL / 数据库测试 | NOT EXECUTED |
| 实际 WP-02 V0.2 修订 | NOT AUTHORIZED |
| 负责人审批 | PENDING |

**最终建议：先让 Codex 修订方案本身，不要直接开始 WP-02 V0.2 文档修改。** 修订方案经 ChatGPT 再次独立复审后，再由负责人决定是否批准实际规格修订。

STATUS: REVISION_REQUIRED_BEFORE_OWNER_APPROVAL
GITHUB_REVIEW_REPORT: COMMITTED（最终 Commit/Blob 见推送后交接回执）
WP02_IMPLEMENTATION: NOT_AUTHORIZED
