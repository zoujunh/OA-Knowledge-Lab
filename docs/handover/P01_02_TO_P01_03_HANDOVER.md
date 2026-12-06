# P01-02｜正式关闭与 P01-03 交接报告（V1.0）

- **[Antigravity Pro/阶段关闭与交接] [P01-02 -> P01-03] [0bc14643f50d946971715ecdc9349a59d7d65605]**
- **版本**：`V1.0`
- **日期**：`2026-12-06`
- **执行成员**：Antigravity Pro（文档整理、GitHub 归档与交接交付；独立审查由 ChatGPT 后续核验）
- **交接分支**：`handover/p01-02-close`（基于固定冻结 Commit `0bc14643f50d946971715ecdc9349a59d7d65605` 创建）
- **仓库**：`https://github.com/zoujunh/OA-Knowledge-Lab`（独立私有实验仓库）

---

## 1. 项目背景与交接目的

**OA Knowledge Lab** 是独立于正式 OA 工程与正式 OA 数据库的实验仓库，用于完成 AI 专项研究、契约设计、模拟评测数据集建设与独立 MVP 原型验证。正式 OA 任务书、V2.0 基线、九张核心表及既有决策（包括 `D-002`、`D-009`、`D-016`、`D-017`、`D-018`）均保持不变。

**P01-02** 的核心目标是在 P00 协作机制与 P01-01 只读环境核验基础上，完成 MVP 技术契约、逻辑数据模型、最小 API 契约与验收矩阵设计并冻结基线。负责人现已正式批准 P01-02 V0.2.7 第九轮独立审查结论（**B｜PASS WITH CONDITIONS**）及 V0.2.7 技术契约冻结，并明确推进路线：

> `P01-02 关闭交接 → P01-03 数据集修订 → P01-03 独立验收 → P01-04 实施规格 → P01-05 整体审查 → 负责人批准 P02`

本交接报告旨在一次性完成 P01-02 的历史演进归档、V0.2.7 冻结基线固定、遗留问题明确以及 P01-03 前置条件交接，避免后续重复研究、重复修订或历史资料丢失。

---

## 2. P01-02 完整研究与修订历史（V0.1～V0.2.7 与九轮独立审查演进）

### 2.1 契约演进与九轮审查总表

| 轮次 / 版本 | 修订分支与固定 Commit SHA | 审查分支与结论 / 证据载体 | 主要解决的问题与新发现 / 关闭状态 |
|---|---|---|---|
| **R1 / V0.1** | `docs/p01-02-contract`<br>`0ba4762bb82ae09eae55341db743655b2eb3b64e` | `review/p01-02-contract-v01`<br>`81cbeadc799c40f52dcae7c2bdb4b740279a775b`（含 `56d8871` 审查报告 + `bc0a2be` 问题清单） | 首次起草 `P01_MVP_TECHNICAL_CONTRACT_CANDIDATE_V0.1.md`，完成环境核验接纳；形成独立技术审查与问题决策清单，随后由负责人通过 `L-007`（`decisions/p01-02-owner-approval` @ `699f3f17834086ec59260c9c649cf306a8b3688d`）确认 12 项前置边界。 |
| **R2 / V0.2** | `docs/p01-02-contract-v02`<br>`2af8c33e2d9710cdbe46c169b85977e806099922` | `review/p01-02-v02-independent`<br>`14a0f8f994d25f5654bc46431e4841b6ca86cdfa`（含 `79d8b8a` 审查报告 + `16536a7` 整改清单） | 补齐逻辑数据模型、最小 API 草案、W01–W12 验收矩阵与决策追踪；第二轮独立审查发现并列出 P1-02～P1-07 等关键阻塞缺陷，未通过冻结。 |
| **R3 / V0.2.1** | `docs/p01-02-contract-v03`<br>`65e3356c0d120b43a556b84772b35c9ee80520b2` | `review/p01-02-v021-third-independent`<br>`f69c87b5ab708802c6b6fe8110e9a324ac91f240`（含 `679e8a6` 审查报告 + `a7b7896` 整改清单） | **结论：B｜有条件通过**。解决第二轮 P1-02～P1-07，但发现跨文件一致性及 `P2-14`（审核人与发布人职责）待决问题；随后负责人通过 `L-008` 批准 `P2-14` 方案 A（`reviewer != creator`、`publisher != creator`，允许审核人与发布人为同一非创建者）。 |
| **R4 / V0.2.2** | `docs/p01-02-contract-v04`<br>`864084296a6b790c28fdcdbe2835dc6c6e4104d6` | `review/p01-02-v022-fourth-independent`<br>`2e570bad0f7b381e2707315abed3e316a814ce37`（报告）<br>`e6108b6bd292077da72cec4ef3abb37e67e518fb`（整改清单） | **结论：C｜不通过**。落实 `L-008` 并补齐 V0.2.2 补丁，但第四轮独立复审通过并发交错推演暴露了来源身份清单、幂等恢复、全局锁序与授权/投影同步等阻塞问题。 |
| **R5 / V0.2.3** | `docs/p01-02-contract-v05`<br>`c1da680df2dcc1ef4fd5b7aee6122b2744aefb9b` | 独立 03 审查报告原件**未归档于仓库**；整改追踪见 `docs/reviews/P01_02_V0.2.3_REMEDIATION_BACKLOG.md` | 针对第四轮 C 级问题引入更严格的锁序、Guard 与来源/快照边界，仍存在后续轮次待闭环项。 |
| **R6 / V0.2.4** | `docs/p01-02-contract-v06`<br>`84adc7f313de3799844decdc5ed060df309b0a8b` | 独立 03 审查报告原件**未归档于仓库**；整改追踪见 `docs/reviews/P01_02_V0.2.4_REMEDIATION_BACKLOG.md` | 细化 JCS 规范化、`SourceMappingManifest` 字段类型/枚举与稳定排序规则，继续收敛跨文件不一致。 |
| **R7 / V0.2.5** | `docs/p01-02-contract-v07`<br>`3dc4037cf495dbc4b2158f8dcfeb621d0a8b8e40` | 独立 03 审查报告原件**未归档于仓库**；整改追踪见 `docs/reviews/P01_02_V0.2.5_REMEDIATION_BACKLOG.md` | 进一步收敛生命周期、Attempt/CAS 及验收矩阵，但 R07/R08 跨轮遗留问题仍未全部关闭。 |
| **R8 / V0.2.6** | `docs/p01-02-contract-v08`<br>`f4dac0fcc468bba421950aad1dec035dadaf7af0` | 独立 03 审查报告原件**未归档于仓库**（据 `V0.2.7` 交付报告记录第八轮为 C 级不通过，依据负责人提供的 `R08-P1-01`、`R08-P2-01～07` 摘要）；整改追踪见 `docs/reviews/P01_02_V0.2.6_REMEDIATION_BACKLOG.md` | 确立双输入快照架构雏形，但第八轮审查指出 `R08-P1-01`（`SourceTopicMapping` 归属）与 `R08-P2-01～07`（API-04 并发锁、Attempt 恢复、Inventory/Scope 投影、Capability 授权及 RACE-13～17 覆盖）等 1 个 P1 + 6 个冻结阻断 P2 + 1 项测试覆盖问题。 |
| **R9 / V0.2.7** | `docs/p01-02-contract-v09`<br>`0bc14643f50d946971715ecdc9349a59d7d65605` | 独立 03 审查报告原件（如 `P01_02_V0.2.7_NINTH_ROUND_INDEPENDENT_REVIEW_REPORT.md`）**未归档于仓库**；结论 **B｜PASS WITH CONDITIONS** 及冻结批准已记录于 `decisions/p01-02-v027-freeze` @ `4297aada3f71bff1e6a23fb2153bf2bee7b3c1dc`；整改清单见 `docs/reviews/P01_02_V0.2.7_REMEDIATION_BACKLOG.md` | 关闭第八轮全部冻结阻断项（P1 `1/1`、P2 `6/6`）；新发现 P0=0、P1=0、新增冻结阻断型 P2=0；`R08-P2-07` 部分关闭，保留非阻断测试补充项 `RACE-15-D`。负责人正式批准 V0.2.7 冻结。 |

### 2.2 历史资料缺失与状态分支差异说明（如实披露）

1. **第 5–9 轮独立审查报告原件缺失**：在本次 `2026-12-06` 执行 `git fetch origin` 及 `git log --all -- docs/reviews/` 的实际核验范围内，仅检出第 1–4 轮（`review/p01-02-contract-v01` 至 `review/p01-02-v022-fourth-independent`）独立审查报告原件，未在已拉取的远端分支 `docs/reviews/` 路径下检出第 5–9 轮（含第九轮）独立 03 审查报告原件（`decisions/p01-02-v027-freeze` 的 `P01_02_V0.2.7_FREEZE_APPROVAL.md` 亦作相同标注；本次不补写冒充原件）。
2. **任务书引用核实勘误**：任务书提到的 `review/p01-02-v022-fourth-independent` 及 Commit `2e570bad0f7b381e2707315abed3e316a814ce37`、`e6108b6bd292077da72cec4ef3abb37e67e518fb`，经 Git 核验实际对应**第四轮（V0.2.2）**独立审查报告与整改清单，而非第九轮报告。
3. **分支间状态文档差异**：
   - `main`（`6e50bbcc...`）停留在 P00-05 归档状态；
   - `docs/p01-02-contract-v09`（`0bc14643...`）的 `DECISIONS.md` 停留在 `L-008`，`PROJECT_STATUS.md` 仍标为 Candidate；
   - `decisions/p01-02-v027-freeze`（`4297aada3f71bff1e6a23fb2153bf2bee7b3c1dc`）已由前置归档提交记录 `L-009`（V0.2.7 冻结批准）及 `docs/acceptance/P01_02_V0.2.7_FREEZE_APPROVAL.md`。
   - 遵循本任务禁止事项，本次不修改 `DECISIONS.md` 或 `PROJECT_STATUS.md`，也不擅自创建或推测新决策编号，仅如实记录上述跨分支状态差异。

---

## 3. V0.2.7 冻结基线

- **实际冻结分支**：`docs/p01-02-contract-v09`（注：任务书中写作 `docs/p01-03-contract-v09` 经核验为笔误，远端实际分支名为 `docs/p01-02-contract-v09`）
- **固定 Commit SHA**：`0bc14643f50d946971715ecdc9349a59d7d65605`
- **固定 Tree SHA**：`1cac24a0decee97986831a91c2ec79590d1e8bc0`
- **父提交 SHA**：`9e6b3cde0526fbfb3ccb47e7ffc538558e8546e7`
- **负责人正式批准状态**：**已批准冻结（Frozen Baseline，附带非阻断测试补充项 `RACE-15-D`）**；决议存档分支 `decisions/p01-02-v027-freeze` @ `4297aada3f71bff1e6a23fb2153bf2bee7b3c1dc`（`L-009`）。
- **第九轮独立审查结论**：`B｜PASS WITH CONDITIONS`（第九轮独立审查报告原件未归档于仓库；V0.2.7 整改清单已包含于下表第 6 项）。

### V0.2.7 七份冻结文件与完整 Git Blob SHA（严禁修改）

| 序号 | 文件路径 | 完整 Git Blob SHA |
|---:|---|---|
| 1 | `docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md` | `adfdf96931238f8e0c4e924982dac55841eb90a4` |
| 2 | `docs/design/P01_LOGICAL_DATA_MODEL_V0.2.7_PATCH.md` | `02c42fc7a763d7c47b33d381ce0c52ec7aca252f` |
| 3 | `docs/contracts/P01_MINIMAL_API_CONTRACT_V0.2.7_PATCH.md` | `8481b36c53f5fc12aca29c0e8535796a7fdfad7d` |
| 4 | `docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.7_PATCH.md` | `827d135df004b832bd503916d75a86e6e86cb574` |
| 5 | `docs/design/P01_DECISION_TRACEABILITY_V0.2.7_PATCH.md` | `932fce6933929e4eb726ccac0f27abb194b44b44` |
| 6 | `docs/reviews/P01_02_V0.2.7_REMEDIATION_BACKLOG.md` | `222f85249747259352f6483a714c9ff0a0964275` |
| 7 | `docs/deliveries/P01_02_V0.2.7_CANDIDATE_DELIVERY.md` | `a4821a1b607e1308be8a5ac3311e8f23d7f720d5` |

> V0.2.7 为对 V0.2～V0.2.6 的累积修订补丁，未被 V0.2.7 明确覆盖的既有规则继续按版本优先级有效。

---

## 4. 最终技术契约结论（忠实于 V0.2.7 冻结原件）

1. **`SourceTopicMapping` 职责（`R08-P1-01` / `R08-P2-02`）**：
   - `SourceTopicMapping` 是 `TopicMappingManifest` v1 的权威输入成员，**不是** `API-07` 的发布输出（`API-07` 仅更新 `WikiContribution`、`TopicGeneration/active_build_id` 与 `PublicationEvent`）。
   - 每个 `TopicMappingManifest` 成员必须拥有全局唯一、不可变的 `mapping_id` 和单调递增的 `mapping_version`；同一 topic 不允许重复 `document_version_id`。
2. **`TopicMappingManifest` 与 `BuildSourceSnapshot`（`R07-P1-01` / `R08-P2-01/02`）**：
   - `SourceMappingManifest` v3 仅保留 8 个来源输入数组（`document_versions`、`relations`、`access_scope_bindings`、`document_reviews`、`claim_inventory_attestations`、`amendment_scope_refs`、`policy_bindings`、`principal_mapping_snapshots`）；将 `build_source_refs`、`wiki_contributions`、`source_topic_mappings` 移出，防止 Build 生命周期或输出自失效。
   - `TopicMappingManifest` v1 独立管理 `source_topic_mappings` 与 `topic_mapping_version/hash`。
   - `BuildSourceSnapshot` 为不可变完整枚举，其 `sources` 项与 `mapping_id` 一一对应（`source_entry_key` 固定为 `mapping_id`）；`BuildSourceRef` 仅作派生反向加速索引，三者按 `mapping_id` 双向集合相等；任一差异或双向核对失败均 `fail closed`（`BUILD_SOURCE_REF_INTEGRITY_FAILURE`）；空来源 topic 拒绝创建 Build（`409 TOPIC_HAS_NO_SOURCES`）。
3. **`API-04` 并发锁机制（`R07-P2-01` / `R08-P2-01`）**：
   - 全局锁严格全序，每个 `lock_layer_rank` 内的 `entity_type_rank` 唯一；`TopicMappingManifest` 固定位于 Layer `85`（`entity_type_rank=0`, `stable_id=topic_key`）。
   - `API-04`、映射写路径与 `API-07` 均须先无锁 tentative discovery 完整闭包，再按全局序取得全部前置锁，最后锁定 `TopicMappingManifest` 并执行 `current-read` 复核；若闭包扩大或缩小，必须整体回滚重试，不得后补低序锁。
4. **`Generation` / `CAS`（`R07-P2-03/04` / `R08-P2-04/05`）**：
   - `API-18` 使用 `expected_inventory_sequence` CAS 分配候选 Inventory 版本，不推进当前指针；`API-19` 在 `result=complete` 且满足 `expected_current_inventory_version` CAS 及版本单调条件时提升 `current_inventory_id`/`current_inventory_version`（失败返回 `409 INVENTORY_SEQUENCE_CONFLICT` / `CURRENT_INVENTORY_VERSION_CONFLICT` / `INVENTORY_VERSION_STALE`）。
   - `API-20` 提交 `expected_scope_version` CAS 创建不可变 `AmendmentScope` 新版本（冲突返回 `409 SCOPE_VERSION_CONFLICT`）；`API-21` 提交 `scope_version_id` 与 `expected_scope_version` CAS 写入唯一终态 `ScopeReviewEvent`（`approved`/`rejected`，冲突返回 `409 SCOPE_ALREADY_REVIEWED` / `SCOPE_VERSION_STALE`）。
5. **`Attempt` 终态与租约恢复（`R07-P2-02` / `R08-P2-03`）**：
   - 仅当 `replay_safe=true`、旧业务事务已结束、重试预算可用且在同一恢复事务中创建后继 `Attempt` 时，旧 `Attempt` 才能进入 `abandoned`。
   - 否则旧 `Attempt` 与 `Record` 同事务进入 `terminal_failure`，`current_attempt_id` 保持指向旧 `Attempt`，并记录 `RECOVERY_NOT_REPLAY_SAFE` 或 `RETRY_BUDGET_EXHAUSTED`；不得出现无后继的 `abandoned` Attempt。
6. **`Inventory` 版本选择（`R07-P2-03` / `R08-P2-04`）**：
   - `DocumentVersion` 仅通过 `API-19`（`result=complete` + 双 CAS）提升 `current_inventory_id`；已选 `current` 不可替换 Attestation（`409 CURRENT_INVENTORY_IMMUTABLE`）。
   - `API-20` 仅允许引用两侧 `current_inventory_id` 及其 `result=complete` 的 `current_attestation_id`；新 `current` 替代旧版本时，同事务使引用旧 Inventory 的当前 `AmendmentScope` 失效并置 `unresolved`，同时使受影响 `TopicGeneration` 失效。
7. **`Scope` 双投影（`R08-P2-05`）**：
   - 已创建过 `AmendmentScope` 的 `partial_amends` 关系，`relations` 与 `amendment_scope_refs` 为同一当前/最近 Scope 状态的双投影（`relation_id`、`scope_manifest_hash`、`validation_status`、`scope_review_event_id` 严格同事务原子同步）。
   - 首次尚无 Scope 时，`relations` 投影为 `unresolved`/`null`，`amendment_scope_refs` 数组中**不存在该 relation 成员**（缺项表示 `null` 投影）；`API-20` 首次创建时原子创建成员。
   - 因当前 Inventory 被替代而失效时，`DocumentRelation.current_scope_version_id` 置 `null`、`current_scope_version` 保留，保留 `amendment_scope_refs` 成员及最后 Scope hash 作历史定位并置两侧为 `unresolved`。
8. **`Capability` 权限控制（`R08-P2-06`）**：
   - 唯一 API 根路径为 `/api/lab/v1`；`CapabilityGrant` 为判定结果而非独立授权表，权威来源为 `AccessScopeBinding`/`PolicyBinding`、`PolicyVersion`/`PolicyDefinition` 及服务端 `Principal`/`PrincipalMappingDomain`。
   - 按 `L-007 D-03` 计算有效授权：同 role 维度 OR、同 department 维度 OR、role 与 department 维度 AND；metadata 与 body 分离；空 allow set 表示 DENY；默认拒绝。
   - 授权检查生成只读 `CapabilityDecision`；策略/身份映射新增或撤销取得 `PolicyGuard`/`PrincipalMappingGuard` 排他保护，API 读取取得对应共享保护并在同一权威事务中复核权限与写入；撤销后使受影响域失效。具体角色-capability 映射待 `P01-04` 形成候选并经负责人批准。
9. **`RACE-01～17` 验收设计（`R07-P2-07` / `R08-P2-07`）**：
   - 验收矩阵包含 `W01–W12` 与 `RACE-01～17`（其中 V0.2.7 新增 `RACE-13-A～D` 及 `RACE-14～17`，覆盖根锁等待期间闭包扩大、`mapping_id` 替换、空主题首条映射、Attempt 恢复、Inventory 提升与 Scope 双投影等）；**以上均为静态验收设计，目前全部为 `Not Run`**。

---

## 5. 剩余问题（严禁将 PASS WITH CONDITIONS 写成程序测试通过）

> **明确声明**：第九轮审查结论 `B｜PASS WITH CONDITIONS` 及负责人对 V0.2.7 的冻结批准，**仅表示技术契约设计基线冻结**，**不等于**程序已实现、构建已通过或并发测试已通过。

1. **`RACE-15-D`（非阻断测试补充项）**：
   - V0.2.7 冻结决议（`L-009`）明确保留该项作为后续测试规格补充，需验证：旧业务事务实际回滚 → 业务写入/Outbox/发布事件均未提交 → 锁释放后恢复控制事务获取 Record 锁 → `replay_safe=false` 或预算耗尽时同事务进入 `terminal_failure` → 不创建后继 Attempt、`current_attempt_id` 指向旧 Attempt → 仅产生一个 outcome AuditEvent 且无重复副作用。
   - 该项尚未写入冻结版 V0.2.7 验收矩阵，后续须以独立测试补充记录管理，不得修改七份冻结 Blob。
2. **`W01–W12` 尚无实际执行证据**：全部工作流验收用例处于 `Not Run`。
3. **`RACE-01～17` 尚无实际程序执行证据**：全部并发交错与故障注入用例处于 `Not Run`。
4. **未完成真实环境验证**：尚未完成真实 MySQL 8.1 锁等待、死锁、事务回滚、故障注入、API/HTTP 权限、JCS Golden Vector 或性能测试。

---

## 6. P01-03 前置条件

1. **整体推进授权状态**：负责人已正式批准 V0.2.7 冻结，并批准进入 **`P01-02 关闭交接 → P01-03 数据集修订 → P01-03 独立验收 → P01-04 实施规格 → P01-05 整体审查 → 负责人批准 P02`** 的整体推进流程（本交接任务仅完成 P01-02 关闭交接，不提前启动 P01-03 数据集修改）。
2. **唯一输入数据集**：以 `main` 上已归档的 `datasets/OA-KB-Eval-V0.2/`（58 份文本文件，当前保持**候选状态**、未冻结）为输入。
3. **明确工作范围**：
   - 依据 V0.2.7 冻结契约与 `P00_TO_P01_HANDOVER.md`，处理已确认的六项缺陷 **`F01–F06`**；
   - 形成 **`OA-KB-Eval V0.3`** 候选数据集；
   - 保留 `V0.1`、`V0.2` 原始数据及完整版本追踪，不得覆盖历史原件；
   - 建立完整的数据验证脚本与脱敏原始证据链，并提交 ChatGPT 独立验收。
4. **L-009 原始数据保护边界与三类数据对象区分（仍然有效）**：
   - **开发集 `gold/dev.jsonl`**：位于 `datasets/OA-KB-Eval-V0.2/gold/dev.jsonl`；P01-03 阶段仅允许在新建 `datasets/OA-KB-Eval-V0.3/` 候选目录中修订，严禁修改 `V0.1`/`V0.2` 原件。
   - **正式测试集 Gold**：**不进入共享仓库**，严禁进入 Wiki 编译或调参上下文；**严禁将开发集 `gold/dev.jsonl` 与正式测试集 Gold 混淆**。
   - **`metadata/manifest.jsonl`**：`V0.1`/`V0.2` 的 `metadata/manifest.jsonl` 原件保持不可变；`V0.3` 须在新版本目录中独立维护 `metadata/manifest.jsonl` 及完整版本/哈希追踪，不得覆盖历史原件。
5. **当前边界**：本次交接**未提前执行**任何数据集修改，未读取或改动 `gold/dev.jsonl`、正式测试集 Gold 与 `metadata/manifest.jsonl`。

---

## 7. 阶段边界

- **`P01-02`**：技术契约（V0.2.7）**已冻结**，本报告提交并经 ChatGPT 独立核验后完成关闭交接。
- **后续整体推进路线（已获负责人批准进入）**：`P01-02 关闭交接 → P01-03 数据集修订 → P01-03 独立验收 → P01-04 实施规格 → P01-05 整体审查 → 负责人批准 P02`；其中 `L-009` 原始数据保护边界仍然有效。
- **`P01-03`**：**尚未完成**数据集修订与独立验收（本交接任务不启动数据集修改）。
- **`P01-04`**：**尚未完成**实施规格（含环境修复/安装、模型与 DDL 规格等）。
- **`P01-05`**：**尚未进行** P01 整体审查。
- **`P02`**：**尚未获得**启动授权。
- **正式 OA 边界**：正式 OA 工程、正式 OA 数据库、九张核心表及既有正式决策完全未触及。

---

## 8. 资料索引

| 类别 | 分支 / 路径 | Commit / Blob SHA | GitHub 链接 |
|---|---|---|---|
| 仓库根目录规则 | `main` / `AGENTS.md` | `6e50bbcc2002dd9b3abd046b39093d3cbe6af429` | https://github.com/zoujunh/OA-Knowledge-Lab/blob/6e50bbcc2002dd9b3abd046b39093d3cbe6af429/AGENTS.md |
| 协作协议 V1.0 原件 | `main` / `docs/AI_GITHUB_COLLABORATION_PROTOCOL.md` | `6e50bbcc2002dd9b3abd046b39093d3cbe6af429` | https://github.com/zoujunh/OA-Knowledge-Lab/blob/6e50bbcc2002dd9b3abd046b39093d3cbe6af429/docs/AI_GITHUB_COLLABORATION_PROTOCOL.md |
| P00→P01 交接清单（含 `F01–F06`/`T01–T08`） | `main` / `docs/handover/P00_TO_P01_HANDOVER.md` | `6e50bbcc2002dd9b3abd046b39093d3cbe6af429` | https://github.com/zoujunh/OA-Knowledge-Lab/blob/6e50bbcc2002dd9b3abd046b39093d3cbe6af429/docs/handover/P00_TO_P01_HANDOVER.md |
| P01-01 只读环境核验报告 | `verify/p01-env` / `docs/deliveries/P01_01_ENV_CHECK_DELIVERY.md` | `49131a88e4494b1aa25cdf98d91163b1aa735a45` | https://github.com/zoujunh/OA-Knowledge-Lab/blob/49131a88e4494b1aa25cdf98d91163b1aa735a45/docs/deliveries/P01_01_ENV_CHECK_DELIVERY.md |
| V0.2.7 冻结基线（7 份文件） | `docs/p01-02-contract-v09` | `0bc14643f50d946971715ecdc9349a59d7d65605` | https://github.com/zoujunh/OA-Knowledge-Lab/tree/0bc14643f50d946971715ecdc9349a59d7d65605 |
| V0.2.7 冻结批准决议（`L-009`） | `decisions/p01-02-v027-freeze` / `docs/acceptance/P01_02_V0.2.7_FREEZE_APPROVAL.md` | `4297aada3f71bff1e6a23fb2153bf2bee7b3c1dc` | https://github.com/zoujunh/OA-Knowledge-Lab/blob/4297aada3f71bff1e6a23fb2153bf2bee7b3c1dc/docs/acceptance/P01_02_V0.2.7_FREEZE_APPROVAL.md |
| `L-007` 负责人决策归档 | `decisions/p01-02-owner-approval` | `699f3f17834086ec59260c9c649cf306a8b3688d` | https://github.com/zoujunh/OA-Knowledge-Lab/tree/699f3f17834086ec59260c9c649cf306a8b3688d |
| R1 审查（V0.1） | `review/p01-02-contract-v01` | `81cbeadc799c40f52dcae7c2bdb4b740279a775b` | https://github.com/zoujunh/OA-Knowledge-Lab/blob/81cbeadc799c40f52dcae7c2bdb4b740279a775b/docs/reviews/P01_02_CONTRACT_INDEPENDENT_REVIEW.md |
| R2 审查（V0.2） | `review/p01-02-v02-independent` | `14a0f8f994d25f5654bc46431e4841b6ca86cdfa` | https://github.com/zoujunh/OA-Knowledge-Lab/blob/14a0f8f994d25f5654bc46431e4841b6ca86cdfa/docs/reviews/P01_02_V0.2_INDEPENDENT_REVIEW.md |
| R3 审查（V0.2.1） | `review/p01-02-v021-third-independent` | `f69c87b5ab708802c6b6fe8110e9a324ac91f240` | https://github.com/zoujunh/OA-Knowledge-Lab/blob/f69c87b5ab708802c6b6fe8110e9a324ac91f240/docs/reviews/P01_02_V0.2.1_THIRD_INDEPENDENT_REVIEW.md |
| R4 审查（V0.2.2） | `review/p01-02-v022-fourth-independent` | `2e570bad0f7b381e2707315abed3e316a814ce37`（报告） / `e6108b6bd292077da72cec4ef3abb37e67e518fb`（清单） | https://github.com/zoujunh/OA-Knowledge-Lab/blob/2e570bad0f7b381e2707315abed3e316a814ce37/docs/reviews/P01_02_V0.2.2_FOURTH_INDEPENDENT_REVIEW.md |
| R5–R9 整改清单（原件审查报告未归档） | `docs/p01-02-contract-v05` ～ `v09` | `c1da680d...` ～ `0bc14643...` | https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/reviews/P01_02_V0.2.7_REMEDIATION_BACKLOG.md |
