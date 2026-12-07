# WP-07 V0.1｜ChatGPT 独立规格复核报告

[ChatGPT（03 / 独立技术审查）] [P01-04 / WP-07] [审查对象：c2fce8a22ef23dd592c4821940e9a6b5586c1ff8]

- **复核日期**：2026-12-07
- **仓库**：\`zoujunh/OA-Knowledge-Lab\`
- **分支**：\`docs/p01-04-implementation-spec\`
- **复核基线**：WP-07 原件 Commit \`c2fce8a22ef23dd592c4821940e9a6b5586c1ff8\`
- **WP-07 原件 Blob**：\`c0420b815ecdd2dfbf9f321bc899ffe8a313a3ed\`
- **Codex 审查报告**：Commit \`a42f673cbefa7bf4dfca0fa4f65c361d207f6548\`；Blob \`9d68dc46dd49004a236e9975a92e4a1cc579aa29\`
- **复核结论**：**REVISE REQUIRED**
- **审查范围**：文档、冻结规格、决策、任务依赖和静态可实施性；不构成 P02 授权。

---

## 1. 结论摘要

ChatGPT 已重新读取仓库根目录 \`AGENTS.md\`、协作协议 V1.0、项目状态、决策记录、WP-07 V0.1 原件、Codex 独立技术审查报告，以及 WP-02、WP-03、WP-04、WP-05、WP-06 和 R08 中与本次问题直接相关的条款。

**复核确认 Codex 的 5 项 P1、4 项 P2 均有实际规格依据，问题成立。** 这些问题不是文档措辞或编号层面的轻微缺陷，而是会影响开发准入、权威事务先后、接口执行链和测试可验证性的实施阻断。

复核没有发现足以推翻 Codex 审查结论的证据，也不建议在当前 V0.1 上仅做文字润色后直接排期。应以 Codex 报告为修订输入，重新整理任务边界、权威写路径和里程碑，再进行一次独立复核。

| 审查维度 | ChatGPT 结论 |
|---|---|
| 29 个任务编号唯一性 | 静态核对通过；不代表任务覆盖完整 |
| 18 项待决编号连续性 | 静态核对通过；登记内容仍有遗漏 |
| API-01～API-21 名义映射 | 存在映射；不等于有完整、可启用的实施任务 |
| 依赖图与里程碑一致性 | **不通过** |
| 权威失效先于写入/发布 | **不通过** |
| 共用持久化控制面 | **不通过** |
| QueryRun / Run / InputReference 执行链 | **不通过** |
| 待决事项与启用门禁覆盖 | **不通过** |
| 真实构建、数据库、模型和环境测试 | Not Run |

## 2. 对 Codex 五项 P1 的独立核验

### P1-01｜里程碑退出条件与任务依赖不一致

**结论：确认，阻断。**

WP-07 §5 中 A-11 依赖 A-10；§8.1 的依赖图也规定 A-10 → A-11。但 §8.2 的 M2 将 A-11 列为 Raw 纵向切片退出条件，同时 M2 之后才允许考虑 A-07/A-08/A-10。由此形成里程碑层面的前置闭环：M2 要求的任务在 M2 完成前不能启动。

这不是 Mermaid 图自身存在有向环，而是“任务依赖图”和“里程碑准入规则”不能同时满足。Codex 对问题性质的描述准确。

另外，图中 B-07 → C-00，而 C-00 的目标是 UI/API 范围冻结，C-01/C-02 同时覆盖 Raw 与 Wiki UI。该安排把 Raw-only UI 也绑定到 Wiki 发布闭环之后，和 P02a 的 Raw 纵向切片目标不协调。

**修订要求：**

1. 将 API-09 的检索前证据坐标/hash 校验能力与检索后的候选证据组装/详情读取拆开；或明确把完整 A-11 移至 A-10 之后，并重订 M2/M3。
2. 为 Raw-only UI 和 Wiki UI 分别设定可独立满足的契约入口，不让 Raw UI 无条件依赖 B-07。
3. 依赖图、任务卡、里程碑表和退出条件必须由同一依赖清单生成或逐项交叉核验。

### P1-02｜权威失效顺序倒置

**结论：确认，最高优先级阻断之一。**

WP-07 A-05 将 Raw 生命周期、来源映射投影和失效事件放在同一任务中；B-01 又在 A-05 之后实现 SourceMappingManifest / TopicMappingManifest 权威管理。B-02 的 Claim/Scope 晋升依赖 B-01，且其结果本身需要相关 Topic 失效。B-08 则排在 B-07 发布之后，才交付 Raw、TopicMapping、ACL/Policy、PrincipalMapping、Claim/Scope 变化的完整失效传播。

但 WP-02 V0.2 §4.1 明确要求策略撤销同事务更新 ACL/策略绑定、相关 SourceManifest 和全部 TopicGeneration；§4.2 要求 API-07 发布前重新核验权威来源；§6 的发布门禁要求失效与发布在同一来源屏障串行化。也就是说，完整的**同步权威失效能力**必须先于依赖它的 Raw/Claim/Scope 写入口及 Wiki 发布入口。

将权威失效整体留到 B-07 之后，会产生先开放写入/发布、后补失效闭包的时间窗。即使 B-08 的异步索引清理是后置工作，也不能把权威失效本身延后。

**修订要求：**

1. 将失效分成两个明确层次：
   - **同步权威失效底座**：同一权威事务内更新 Manifest、Epoch/Generation/Availability、清空或推进当前指针；必须在对应写 API 启用前交付。
   - **异步派生清理与重建**：Lucene/向量索引清理、重建、孤儿回收和恢复；可在后续任务交付，但不能影响旧代次拒绝。
2. 明确 A-03、A-05、B-01、B-02 和 B-08 对各类权威写事务的唯一所有者，避免多任务都“负责失效”却没有明确入口。
3. 在 Raw 写 API、Claim/Scope 晋升 API、Wiki Publish API 各自的准入条件中，逐项绑定已交付的同步失效能力。
4. 明确空 Wiki/无关联主题时的闭包证明与启用后完整闭包证明，不能用空集测试代替真实关联闭包。
5. 保持 WP-02 约束：Snapshot 根为权威，Entry 为规范化物化，Ref 为派生索引；双向对账不一致必须拒绝，不能用异步重建修补权威不一致。

### P1-03｜共用持久化控制面没有明确的首个交付任务

**结论：确认，阻断。**

A-02 目前把 Lab 迁移、权威持久化、连接核验和广义事务测试放在一个宽泛任务中。§10 的追踪只提及“56 表候选目录”，没有明确按 WP-02 的完整物理目录、辅助表、父 UK、循环 FK、延后 ALTER 和 FK 闭包划分迁移批次。

更重要的是，WP-02 对 Record/Attempt/AuditEvent/TransactionalOutbox 的语义不是普通的“后期恢复”能力：唯一 processing Attempt、幂等键/请求摘要、终态 outcome audit、业务写入与 Outbox 原子提交、发送端稳定 event_key 与接收端效果去重，都属于写入口正确性的基础。A-05、B-02、B-07 等任务已规划写 API，却没有在第一个写入口前指定一个任务交付并验证这套共享控制面。

Codex 指出 B-09 的恢复不能替代早期写入口的幂等/Attempt/审计/Outbox 底座，判断正确。

**修订要求：**

1. 将 A-02 拆成可验收子项：独立实例身份核验、迁移批次/表闭包、FK 与父 UK 生效证据、运行/迁移连接身份区分。
2. 明确 WP-02 全部业务表与辅助表的数量、名称、FK 父子闭包及每批创建顺序；不能仅引用一个总表数。
3. 在任何业务写 API 启用前，设置共享事务控制任务，至少覆盖 IdempotencyRecord、Attempt reservation/current pointer、Outcome AuditEvent、TransactionalOutbox、稳定 event_key 和接收端去重契约。
4. 将 RACE-15-D 的实际旧事务回滚、锁释放后恢复事务取得 Record 锁、业务写入/Outbox/发布事件未提交断言纳入该任务的测试退出条件。
5. WP-06 引导身份、迁移连接、运行时连接和具体环境/DDL 执行授权必须分开记录。不得因规格需要而默认采用 Testcontainers、关闭 FK 或扩大环境操作范围。

### P1-04｜Run / InputReference / QueryRun 执行链职责未拆清

**结论：确认，阻断。**

A-12 当前同时承担 ExperimentRun、QueryRun、InputReference 解析和记录；A-10 又依赖 A-12 的“受控 Run/Input 解析”，并把 QueryRun 绑定纳入 Retrieval Orchestrator。这样一来，如果按 A-12 整包退出，QueryRun 的唯一创建和实际检索执行边界就不清楚；如果先让 A-10 运行，又缺少 A-12 作为前置的解析能力。

WP-03 API-08 要求服务端解析唯一 Run/InputReference，并在执行入口生成唯一 QueryRun；空候选结果也应归属于同一 QueryRun。API-12 不是创建第二个 QueryRun 的入口，只能按已批准 executionRef 关联既有运行。API-17 是受控 evaluator、批准场景、撤销事件和历史时点的专项入口，不应简单混在普通 Raw Retrieval 中。

**修订要求：**

1. 将 A-12 的只读 Run/config/InputReference 解析与唯一性检查拆成先行基础能力。
2. 明确 API-08 的 QueryRun 由检索执行入口创建且仅创建一次；失败/空候选/重放语义均绑定该 QueryRun。
3. API-12 单列为受控关联任务：executionRef 协议未批准前关闭写入；批准后只关联 API-08/API-17 已存在的 QueryRun，不创建第二条。
4. API-17 单列历史专项，明确 ApprovedScenarioVersion、唯一撤销事件、唯一 Run、受限 InputReference、响应前再次核验和 Vault 访问授权。
5. API-11 的 Release 封存门禁必须同时影响 API-08 与 API-17 的 Run 解析；不能只写在 D-RELEASE-01 的 API-01/02 描述中。
6. 为后续 Wiki 检索指定明确任务所有者，完成 Raw/Wiki 候选融合、Evidence Detail、全部来源响应前复核，避免 API-09 只完成 Raw 部分。

### P1-05｜启用门禁和待决登记未逐接口闭合

**结论：确认，阻断。**

§11 的 18 项登记并非完全错误，但与 WP-03 §5 的逐项待决门禁没有形成可执行的“事项—接口分支—任务—批准证据—负向测试”闭环。

至少存在以下缺口：

- O01 的 Raw 生命周期状态与 SourceMappingManifest 四态投影冲突，影响 API-15/16；目前任务矩阵仍可能让 Raw 审核/发布路径被误排为可启用。
- F-06 的 Scope 历史审核引用语义影响 API-19/20/21 的投影，不能只在 B-02 依赖说明中笼统提及。
- O09 影响 TopicMapping 成员重绑/退休后重加及 API-04/07。
- D-API03-01 影响多主题失效时 expectedGeneration 的完整 CAS 语义。
- C-ATTEST-ERROR、C-QUERY-RUN 分别影响 API-19/20 与 API-08/12/17 的错误/唯一 Run 分支。
- API-12 executionRef 的签发、受众、有效期、重放和跨入口绑定未批准前必须关闭。
- C-WIKI-REVIEW 中 API-07 的 sourceManifestHash / Snapshot 根摘要语义冲突未闭环；发布路径必须保持关闭。
- D-API10-01 只登记了生成启用待决，但 A-13 把“关闭/拒绝行为”写成确定交付，容易把尚未批准的 423/RESOURCE_NOT_READY 响应变成事实契约。

**修订要求：**

建立逐 API 门禁矩阵，至少包含：

\`API / 分支或场景 / 当前状态 / 依赖任务 / 未决编号 / 必须批准的证据 / 禁止副作用 / 负向测试\`

特别区分：
- 路由/能力完全不暴露；
- 已定义但保持禁用；
- 冻结契约规定的拒绝语义；
- 尚未获批的候选 HTTP/业务响应。

不得把候选 423、错误码、Raw 状态映射或摘要算法写成已经批准的响应契约。

## 3. 对 Codex 四项 P2 的独立核验

| Codex 编号 | ChatGPT 结论 | 复核意见 |
|---|---|---|
| WP07-F05-01 | 确认 | DTO 真源、前端类型消费、共享文件单一写入责任和集成责任人未明确；需补责任矩阵。 |
| WP07-F06-01 | 确认 | Chunker Profile 不应隐式绑定 Embedding 模型；Raw BM25 小切片只能在 API/实验契约允许且负责人批准后单独启用，不能推定替代 A/B/C/D 完整检索。 |
| WP07-F04-02 | 确认 | A-07 产生、A-08 消费模型运行证据，但 WP-06 SEAL-FT/环境故障注入门禁没有在两任务上明确闭合；容器和替代账本不得默认采用。 |
| WP07-F01-02 | 确认 | 最小 CLI/实验驱动、脱敏运行记录、TopicMapping 初始成员管理和历史维护缺少明确任务所有者；不得为补交互而擅自新增 API。 |

P2 项目不一定全部阻止最小 Raw/BM25 原型，但必须在任务拆分中明确边界和后续准入条件；不得将其悄悄降为“以后再说”而使交付范围失去可追踪性。

## 4. 对 Codex 审查报告本身的评价

1. 报告固定了 WP-07 原件 SHA/Blob，并回读了主要输入版本，审查对象可追溯。
2. 5 项 P1、4 项 P2 的问题定位与 WP-07 实际任务、依赖图、里程碑及上游契约相互印证。
3. Codex 明确说明仅进行了 GitHub 文档读取和静态审阅；构建、数据库、模型、HTTP、W/RACE、SEAL-FT 和性能均 Not Run，没有把规格审查冒充为程序验证。
4. 本次 ChatGPT 复核同样没有执行代码、数据库或环境测试。上述结论是对规格和任务逻辑的静态独立复核，不代表实际运行通过。
5. Codex 提出的 Raw/BM25 小切片、任务拆分等是修订建议，不是已批准技术路线。修订时必须再次对照冻结 API、实验组和 R08 范围，不能直接把建议当成决策。

## 5. 修订顺序建议

建议按以下顺序修订 WP-07 V0.2，避免先调整编号、后再次推翻依赖：

1. **先画权威事务边界**：列出 Raw 生命周期、SourceManifest、TopicMapping、ACL/Policy、Claim/Scope、TopicGeneration 的权威写入口；为每个入口指定唯一事务所有者、锁闭包和同步失效责任。
2. **先交付共用持久化底座**：补齐迁移表闭包、辅助表、FK/UK 安装顺序，以及幂等/Attempt/Audit/Outbox 的首个写入口前置条件。
3. **重拆 QueryRun 执行链**：Run/InputReference 解析、API-08 QueryRun 创建与检索、API-12 关联、API-17 历史专项分别定义。
4. **重排 Raw 与 Wiki 批次**：先定义可独立验收的 Raw-only 路径；Wiki 写入和发布必须依赖同步权威失效已交付；异步索引清理/重建后置。
5. **统一任务图和里程碑**：从修订后的依赖关系重新生成 Mermaid、任务前置、退出条件和 M0～M6，逐项检查不存在前置倒置。
6. **补逐 API 启用门禁**：将 O01、F-06、O09、D-API03-01、C-ATTEST-ERROR、C-QUERY-RUN、C-WIKI-REVIEW、D-API10-01、D-RELEASE-01 等逐条绑定。
7. **补责任与最小交互路径**：明确 Codex、Antigravity、ChatGPT 的唯一文件所有者、DTO 真源、交接版本、集成责任人；明确 CLI/实验驱动与 TopicMapping 管理任务。
8. **复核上游一致性**：不得修改 P01-02 冻结契约、WP-02～WP-06 已接受文件或正式决策。若确需改变接口或数据语义，单独提出版本化变更并等待负责人批准。

## 6. 状态与授权边界

| 项目 | 当前状态 |
|---|---|
| Codex 技术审查 | REVISE REQUIRED |
| ChatGPT 独立规格复核 | **REVISE REQUIRED** |
| WP-07 V0.1 原件 | 保持不变，作为历史审查对象 |
| WP-07 V0.2 修订 | 尚未开始，须按负责人触发的修订任务执行 |
| WP-08 / WP-09 | 尚未完成 |
| P01-04 整体验收 | 未完成 |
| P01-05 | 未开始 |
| P02 业务代码开发 | 未授权 |
| 真实构建/数据库/模型/环境测试 | Not Run |

本报告仅记录 ChatGPT 对 WP-07 V0.1 的独立规格审查意见。依据 L-011，本报告属于 P01-04 文档审查交付范围；不授权 P02 代码开发、软件安装、环境变量修改、数据库连接/DDL/DML、模型下载/运行、外部/付费 API、Gold 访问、正式 OA 修改或合并 \`main\`。

**最终结论：REVISE REQUIRED。请先由负责人确认是否按上述顺序修订 WP-07 V0.2；在修订和复审闭环前，不应把 WP-07 标记为通过或进入 P02。**

---

## 7. 复核输入清单

- \`AGENTS.md\`（仓库根目录）
- \`docs/AI_GITHUB_COLLABORATION_PROTOCOL.md\` V1.0
- \`docs/PROJECT_STATUS.md\`
- \`docs/DECISIONS.md\`（重点 L-009～L-016）
- \`docs/tasks/P01-04_IMPLEMENTATION_SPEC.md\`
- \`docs/tasks/P02_IMPLEMENTATION_BREAKDOWN_DRAFT.md\`（WP-07 V0.1）
- \`docs/reviews/WP-07_CODEX_TECHNICAL_REVIEW_V0.1.md\`
- \`docs/design/P01_MVP_MODULE_ARCHITECTURE_V0.1.md\`
- \`docs/design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md\`（WP-02 V0.2 R1）
- \`docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md\`（WP-03 V0.3）
- \`docs/design/P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.2-R1.md\`（WP-04 V0.2-R1）
- \`docs/design/P01_MODEL_RUNTIME_JCS_SPEC_V0.2.md\`（WP-05 V0.2 R3）
- \`docs/design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.4.md\`（WP-06 V0.4）
- \`docs/research/OA_AI_R08_MVP_ARCHITECTURE_PROPOSAL.md\`（R08 候选研究）

