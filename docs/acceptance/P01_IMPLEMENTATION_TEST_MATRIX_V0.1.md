# P01-04｜WP-08 测试策略与验收矩阵 V0.1

- **任务编号**：P01-04 / WP-08
- **版本**：V0.1
- **状态**：Candidate / Working Draft；待 ChatGPT（03）独立审查及负责人验收
- **编制日期**：2026-12-07
- **仓库**：`zoujunh/OA-Knowledge-Lab`（独立私有实验仓库）
- **分支**：`docs/p01-04-implementation-spec`
- **基线分支 HEAD**：`docs/p01-04-implementation-spec` @ `0f8a9b3f233278fd4dc6252b3948e970865b6208`
- **规范性输入**：
  - P01-02 V0.2.7 Frozen Baseline：`docs/p01-02-contract-v09` @ `0bc14643f50d946971715ecdc9349a59d7d65605`
  - W01–W12 原始候选矩阵：`docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.md`，Blob `6afecfe4e0fca9a5b92ab200e76c823d5f446a4d`
  - W05/W08/W09 与 RACE-10～17 补充冻结矩阵：`docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.7_PATCH.md`，Blob `827d135df004b832bd503916d75a86e6e86cb574`
  - P01-02 技术契约补丁：`docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md`，Blob `adfdf96931238f8e0c4e924982dac55841eb90a4`
  - P01-02 逻辑数据模型补丁：`docs/design/P01_LOGICAL_DATA_MODEL_V0.2.7_PATCH.md`，Blob `02c42fc7a763d7c47b33d381ce0c52ec7aca252f`
  - P01-02 API 契约补丁：`docs/contracts/P01_MINIMAL_API_CONTRACT_V0.2.7_PATCH.md`，Blob `8481b36c53f5fc12aca29c0e8535796a7fdfad7d`
  - WP-02 物理数据模型：`docs/design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md`，Blob `bfa8df926049c0146d8f0604d67476902b39224f`
  - WP-03 API 实施矩阵：`docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md`，Blob `f42f5145b060c39a04414992c9c740335014b8e8`
  - WP-07 正式任务分解：`docs/tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md`，Blob `d54794c97ce5a046177bc6f4935b43ba41e987b1`
  - P01-04 任务书：`docs/tasks/P01-04_IMPLEMENTATION_SPEC.md`，Blob `e763ca24585c06482a571f45ba35d35c90913a4f`

> 本文件是 WP-08 的唯一测试策略与验收矩阵来源。它将冻结 W01–W12、RACE-01～RACE-17 及非阻断补充项 RACE-15-D 追踪到模块、API、数据实体、WP-07 任务与证据。不得修改七份 P01-02 冻结文件及其 Blob；不得将测试设计、脚本存在、模拟结果写成真实测试通过。

---

## 1. 目标、范围与判定原则

### 1.1 目标

将冻结测试标准转化为未来可执行、可审计、可复现的测试计划，建立以下追踪链：

`冻结要求 → W/RACE 断言 → 模块/API/数据实体 → WP-07 实施任务 → 测试夹具与执行步骤 → 原始证据 → 结果判定 → 缺陷/回归`

覆盖：
- W01–W12 的功能、数据、权限、生命周期、实验公平性与隔离；
- RACE-01～RACE-17 的事务交错、CAS、锁序、撤销/发布、权限复核与恢复；
- RACE-15-D 的旧事务回滚、Record 锁释放和恢复接管补充断言；
- API-01～API-21、WP-02 物理实体和 WP-07 A/B/C 任务分解；
- 单元、组件/模块、集成、API/HTTP、真实 MySQL、并发、故障注入、性能与安全测试。

### 1.2 规范优先级

1. P01-02 V0.2.7 冻结契约及七份冻结 Blob；
2. 负责人批准的 P01-04 决策和已验收工作包；
3. WP-02 负责人接受的物理模型、WP-03 当前实施矩阵、WP-07 V0.3-R2；
4. P01-02 W01–W12 原始矩阵与 V0.2.7 累积补丁；
5. 本文件的测试分层、证据模板和追踪组织。

若本文件与冻结断言冲突，以冻结断言为准并停止受影响测试设计，登记差异交负责人；不得通过改测试预期绕过冲突。WP-03 中仍为 Candidate/待决定/关闭的 API 语义只按其当前门禁测试，不得把候选响应或未批准路径当作已冻结功能。

### 1.3 明确不在范围内

- 不修改 P01-02 七份冻结文件、WP-02、WP-03、WP-07 或正式 OA；
- 不编写/运行 P02 业务代码、测试代码或迁移脚本；
- 不连接数据库、不创建数据库/账号、不执行 DDL/DML；
- 不安装、下载或运行模型，不发起推理或外部/付费 API；
- 不访问、复制、导入、提交正式测试集 Gold；
- 不读取受限 Vault、真实企业资料或私人 Wiki；
- 不把本文件的设计完成视为测试通过、P01-04 完成或 P02 授权。

---

## 2. 测试层级与测试类型

| 层级 | 目标 | 典型验证方式 | 通过证据 |
|---|---|---|---|
| L0 静态/契约 | 字段、路径、类型、FK/UK/CHECK、响应白名单、配置和追踪关系 | 文档/Schema/代码静态检查、Golden Vector 静态校验 | 固定输入 SHA、工具版本、完整输出、差异报告 |
| L1 单元 | 纯函数、规范化、哈希、日期边界、码点偏移、策略判定 | JUnit/单元测试，固定 fixture | 测试报告、失败详情、代码 Commit |
| L2 组件/模块 | Raw、Chunk、Embedding adapter、BM25、Dense、Wiki Build/Validate/Review、ACL 过滤 | 隔离模块测试、替身依赖；不得以 mock 替代后续真实 DB 证据 | 组件报告、输入输出、依赖版本 |
| L3 集成 | 模块协作、Manifest/Snapshot/Ref、QueryRun/Candidate/Evidence、事务边界 | 独立 Lab 数据库、真实持久层和应用服务 | DB 版本/隔离级别、schema SHA、SQL/事务日志、测试报告 |
| L4 API/HTTP | API-01～21 路径、状态码、DTO、认证、权限、幂等、错误语义 | HTTP 请求/响应、负向请求、路由探测 | 脱敏请求/响应、traceId、服务端日志、Commit |
| L5 并发/事务 | 锁序、CAS、竞争、回滚、死锁、幂等、恢复 | 多连接真实 MySQL、确定性 barrier、锁等待 observer、故障注入 | 事务时间线、连接/事务 ID、锁等待记录、提交/回滚证据 |
| L6 端到端/系统 | W01–W12 完整业务链、权限、检索、引用、UI 和失效传播 | 固定 Lab 数据与受控 principal 的 E2E | 端到端 trace、输入数据 release、代码/配置 SHA |
| L7 性能/容量/安全 | 延迟、吞吐、资源、Token/成本、越权、提示注入、日志泄漏 | 受批准负载、合成数据、安全用例 | 原始指标、环境快照、统计脚本、费用明细 |

**禁止替代关系：**
- 单元测试通过不能替代真实 MySQL FK/事务/锁测试；
- H2、mock、sleep、内存锁不能替代真实 MySQL 并发与锁等待证据；
- API 单测不能替代 HTTP 路由/认证/序列化验证；
- 模拟模型输出不能替代真实 tokenizer、模型维度、dtype、归一化和实际 Token 证据；
- 开发集通过不能替代正式测试集评测；
- 构建成功不能替代功能验收；
- 测试用例存在不能写为测试已执行。

---

## 3. W01–W12 验收矩阵

下表的断言沿用 P01-02 原矩阵；V0.2.7 Patch 对 W05、W08、W09 的增补作为累积要求同时适用。补充子项不覆盖同编号原始 W 项。

| ID | 测试目标与冻结断言 | 主要模块 / API | 主要实体 | WP-07 任务 | 测试层级与核心步骤 | 通过判据 / 失败条件 |
|---|---|---|---|---|---|---|
| W01 | 原始导入与双哈希：UTF-8/LF 与 CRLF 对照；raw bytes SHA-256、canonical hash、Git OID 分开；Raw 不改写 | Raw ingest；API-01/02 | DatasetRelease、ReleaseVersionMember、LogicalDocument、DocumentVersion、Raw bytes | A-02、A-04、A-05 | L0/L1/L3/L4：固定原始字节、LF/CRLF 负例、声明摘要，核验导入后原件和 canonical 结果 | 输入 raw SHA 与存储一致；canonical hash 等于规范结果；Git OID 单独记录；错 hash 不得接受、不得静默改写 Raw |
| W02 | Unicode 证据定位：0-based Unicode code point 半开区间；Java UTF-16 换算；quote 与 canonical hash 精确绑定 | Section/Chunk/Evidence；API-05/09 | SectionVersion、Chunk、EvidenceAnchor、EvidenceUse、Wiki evidence refs | A-04、A-06、A-11 | L0/L1/L2/L3/L4：中文、补充平面字符、换行、标点、越界 offset；往返抽取 quote | start/endCp 正确，UTF-16 转换后 substring 与 quote 完全一致；越界、错位、hash/quote 不匹配必须拒绝 |
| W03 | 生命周期与固定时点：published、有效区间、撤回、明确替代链；未来版本不可进入当前结果 | Raw lifecycle、Query、Evidence；API-02/03/08/09/17 | DocumentVersion、DocumentRelation、RawLifecycleEvent、QueryRun、EvidenceAnchor | A-05、A-10、A-11、A-12.3 | L1/L3/L4/L6：asOf 边界（生效前、起始时刻、最后有效日、排他失效、撤回前后）、替代/部分修订 | 仅有效、未撤回且未被明确替代的版本进入结果；不得只凭 current 状态返回未来/过期/撤回内容 |
| W04 | 权限隔离与默认拒绝：同维度 OR、跨维度 AND；metadata/body 分离；空 allow set DENY；admin 不自动有正文权；客户端身份伪造无效 | Auth/ACL/Policy/Principal mapping；API-01～21 | ExperimentPrincipal、PrincipalMappingDomain/Snapshot、PolicyBinding、AccessScopeBinding、PolicyGuard、PrincipalMappingGuard | A-03、A-05、A-10、A-11、A-12、B-02、C-01～04 | L1/L3/L4/L6/L7：合法主体、缺操作 capability、缺 read-content、仅 metadata、admin、未知 principal、伪造 role/department/tenant/scope、撤销并发 | 允许主体仅访问批准范围；拒绝按冻结 403/404/503 语义；无越权候选/引用/正文；拒绝不产生部分副作用 |
| W05 | F01/F02 冲突识别与拒答；不得擅自裁决来源冲突；同时适用 W05-API18～21、AUTH、API 路径、跨接口竞争等 V0.2.7 增补 | Retrieval/QA/Claim inventory/Scope review；API-08/10/18～21 | Evidence、ClaimInventory、Attestation、AmendmentScope、ScopeReviewEvent、AuditEvent | A-03、A-10、A-11、A-12.4、B-02、C-01～04 | L1/L3/L4/L6：原始 HR-004/LC-001 冲突样例；另以独立 fixture 覆盖 API-18～21 CAS、pin、审核、自审、双投影与权限矩阵 | 冲突明确指出不可裁决，不选择一方；W05 新增子项逐条符合冻结 CAS/权限/投影断言；不将子项误并入原 W05 Gold 口径 |
| W06 | F05 外出登记完整事实：事由、地点、预计返回时间均有有效证据 | Retrieval/Evidence/QA；API-08/09/10 | DocumentVersion、SectionVersion、EvidenceAnchor、QueryRun | A-06、A-10、A-11、C-01～04 | L1/L6：按冻结开发题与证据集验证三项事实；缺一项构造负例 | 三项事实均被覆盖并有正确证据；缺地点仍判满分为失败 |
| W07 | Evidence Set AND/OR 与 assertion coverage；组内 AND、组间 OR；initial/final prompt coverage 分开 | Retrieval/Answer evaluation；API-08/09/10 | EvidenceAnchor、EvidenceUse、RetrievalCandidate、QueryRun | A-10、A-11、A-12.4、C-01～04 | L1/L2/L6：完整/部分/错误证据组、多 assertion、等价 OR 集合、无答案对照 | 每个 assertion 达成一个完整可接受 Evidence Set；部分覆盖不得判 complete；组间备选不得误判全都必需 |
| W08 | Wiki 来源、权限继承、快照/审核/发布；同时适用 W08-A/B/C/D、八数组 SourceMappingManifest、TopicMappingManifest 双输入、Snapshot/Ref 双向完整性 | Wiki lifecycle；API-04～07、15/16、18～21 | SourceMappingManifest、TopicMappingManifest、WikiBuild、BuildSourceSnapshot/Entry/Ref、ValidationEvent、ReviewEvent、WikiContribution | A-02、A-03、A-04、A-05、B-01～B-07 | L0/L3/L4/L5/L6：多来源/混合权限/冲突样例；八数组独立变化；主题映射变化；状态 no-op；Snapshot/Ref 差异注入；校验/审核/发布 | Build 固定双输入快照；Ref 与 Snapshot 一一对应；Wiki 权限不宽于来源交集；未批准/过期/错绑/失效候选不得发布；manifest/hash 和发布输出边界正确 |
| W09 | generation 发布竞态与撤回失效；权威层先推进代次，旧命中拒绝，失败不回退旧索引；同时适用 W09 锁序及 TopicMapping 根锁规则 | Raw/Wiki invalidation、Index、Publish、Search；API-03～09、15/16、18～21 | Guard、LogicalDocument、TopicGeneration、SearchIndexGeneration、Build/Ref、RawLifecycleEvent、PublicationEvent | A-02、A-03、A-05、A-09、B-01～B-09 | L0/L3/L5/L6：真实 MySQL barrier 与锁等待 observer；正/反交错；闭包扩张/收缩、反向锁序、死锁、回滚 | 遵守冻结全序；锁后集合变化整体重启；失效和代次同事务；旧代次不可服务；禁止 sleep 推断无死锁 |
| W10 | C/D 公平候选预算与可审计 trace：C/D K_total=5；D Raw+Wiki 合并去重后不超过 5；上下文预算、模型/配置/权限一致 | BM25/Dense/Wiki retrieval；API-04/05/07/08/16 | SearchIndexGeneration、RetrievalCandidate、QueryRun、ModelArtifact、Embedding/Vector | A-07～A-10、A-12.4、B-03～B-05 | L2/L3/L6/L7：固定 query、Run、principal、asOf、模型/配置；分别导出 C/D 候选数、来源数、调用数和 trace | C/D 共享受控变量；总候选不超 5；去重规则一致；调用数/Token/上下文可审计；不得将候选预算扩大却不记录 |
| W11 | 引用式问答、冲突/无答案/越权拒答与系统失败区分；每个事实有支持引用，响应前复核权限/代次 | QA/generation/evidence gate；API-08～10 | QueryRun、EvidenceUse、EvidenceAnchor、AuditEvent | A-10、A-11、C-01～04 | L1/L6/L7：仅在生成层另获批准后执行；准备可答、冲突、无答案、越权、超时、撤销/代次变化 fixture | 事实均有支持引用；冲突/无答案正确拒答；系统超时单列 system failure；越权不泄漏；生成层未批准时 N/A / Not Run，零模型调用 |
| W12 | 实验可复现与正式测试集隔离：Run 固定 Commit/release/config/model/prompt/asOf/principal；共享仓库/普通日志无 Gold；未经授权读取失败 | Experiment orchestration/Run/QueryRun/export；API-08/11～13/17 | ExperimentRun、ExperimentConfigVersion、DatasetRelease、QueryInputReference、QueryRun、AuditEvent | A-02、A-04、A-12、B-02、C-01～04 | L0/L3/L4/L6/L7：仅使用获批开发集；核对运行元数据和脱敏导出；Gold 隔离只审查方案/权限证据，不访问 Gold | 复现元数据完整；共享仓库/普通日志无题目/答案/Gold；未经授权读取拒绝；只归档脱敏聚合；Gold 实际访问测试待授权 |

### 3.1 W05 累积补丁子项索引

以下子项均为冻结矩阵补丁中的额外验收设计，不改变 W05 原始冲突识别题的定义或评分口径：

| 子项 | 主题 | 核心断言 | 主要 API / RACE |
|---|---|---|---|
| W05-API18 | ClaimInventory 创建 | capability、read-content、服务端字段、幂等重放 | API-18 |
| W05-API19 | Attestation 当前指针与 CAS | 版本推进、并发仅一胜、自审拒绝、pinned 后不可替换 | API-19；RACE-15/16/17 |
| W05-API20 | AmendmentScope 版本 CAS | 双侧 Attestation 显式匹配、expected version CAS、旧版不可审核 | API-20；RACE-17 |
| W05-API21 | Scope 审核 CAS 与终态 | 仅当前版本审核、不同幂等键唯一终态、reviewer 约束 | API-21；RACE-17 |
| W05-AUTH | API-18～21 权限矩阵 | capability 缺失、admin 无正文权、对象不可见、客户端伪造身份均拒绝 | API-18～21 |
| W05-API-PATH | 唯一 API 根路径 | 仅 /api/lab/v1；旧路径 404 且无副作用 | API-01～21 |
| W05-API19/20/21-COMPETITION | 跨接口指针竞争 | Inventory 锁串行；pin/替换、Scope 版本推进/审核无双 current/双终态 | API-19/20/21 |
| W05-CURRENT-INVENTORY | 当前 Inventory 选择 | candidate 与 current pointer 分离；双 CAS；迟到候选不得回退 | API-18/19/20；RACE-16 |
| W05-SCOPE-PROJECTION | 双投影同步 | relations 与 amendment_scope_refs 的 hash/status/review event 同事务 | API-19/20/21；RACE-16/17 |
| W05-AUTH-API01-21 | 全 API capability 正负测试 | API-01～21 逐接口正反权限；撤销并发；拒绝无副作用 | API-01～21 |

### 3.2 W08 累积补丁子项索引

| 子项 | 主题 | 核心断言 |
|---|---|---|
| W08-A | SourceMappingManifest v3 八数组 | 每数组独立 fixture；变化恰递增一次；no-op 不递增；失败全回滚 |
| W08-B | 输出与 Build 生命周期不得自失效 | Build/Snapshot/状态/发布输出不得改变 SourceMappingManifest |
| W08-C | TopicMappingManifest v1 第二输入 | source_topic_mappings 独立 version/hash；Snapshot 捕获双输入；发布前双验证 |
| W08-D | TopicMapping/Snapshot/Ref 身份完整性 | mapping_id 唯一；Snapshot.sources 与 Ref 双向一一对应；差异 fail closed |
| W08-B 术语修正 | Wiki 发布输出边界 | WikiContribution/TopicGeneration/active_build_id/PublicationEvent 是发布输出；SourceTopicMapping 是输入 |

### 3.3 W09 累积补丁子项索引

| 子项 | 主题 | 核心断言 |
|---|---|---|
| W09-LOCK-ORDER | 实体类型全序 | 每层 entity_type_rank 唯一；稳定 ID 编码可排序；不得反向补锁 |
| W09-LOCK-ORDER-V027 | TopicMappingManifest 锁层 | layer=85/rank=0；根锁后不得申请更早层级；集合变化整体重启 |

---

## 4. RACE-01～RACE-17 并发与事务验收矩阵

### 4.1 统一执行规则

- 每个并发场景使用独立真实数据库连接/事务；明确事务开始、持锁、等待、提交/回滚和释放时间。
- 使用 CountDownLatch、数据库可观察锁等待、事务 observer 或等效确定性 barrier；**禁止用 sleep 推断执行先后或“没有死锁”**。
- 每个交错至少验证成功方与失败方的完整权威行、FK/UK、当前指针、Manifest/Generation、Attempt/Outcome/AuditEvent。
- 对失败路径执行故障注入，验证同一权威事务全成全败；不允许部分失效、半空引用、重复终态、孤儿或旧代次继续服务。
- 记录 MySQL 版本、InnoDB、隔离级别、autocommit、连接池、锁等待/死锁超时、schema SHA 和测试代码 Commit。
- 若某冻结 RACE 原始步骤在当前可访问来源中未完整呈现，只能按冻结引用与 WP-03 明确追踪执行；不得自行补造其业务语义，须登记待补齐来源。

### 4.2 RACE 用例追踪

| ID | 主题与交错 | 主要 API / 模块 | 核心可观察断言 | 来源与状态 |
|---|---|---|---|---|
| RACE-01 | 撤回/Raw 生命周期变化与候选发布交错 | API-03/07；Raw/Wiki/Guard | 先撤回则旧候选发布失败；先发布则后续撤回完整失效所有相关主题；失败方无部分失效 | WP-03 §4.4；W08/W09；待执行 |
| RACE-02 | Wiki 并发发布门禁（冻结引用） | API-07；Build/Review/Generation | 按冻结发布竞争规则只允许契约定义的唯一当前代次推进；旧审核/校验不得覆盖新头 | WP-03 API-07 测试追踪明确引用；具体原始步骤以冻结 RACE 定义为准，不在本文件重写；待核验/执行 |
| RACE-03 | 查询初筛后权限/Principal 撤销、自然到期与响应放行交错 | API-08/09/10/17；ACL/Policy/Query | 响应前读到新权威状态；失权正文/旧代次不得返回；423/404/503 不计无答案 | WP-03 §4.4；待执行 |
| RACE-04 | 冻结 RACE 编号追踪保留项 | 按 P01-02 冻结定义 | 当前 WP-03 V0.3 可访问文本未给出 RACE-04 独立描述；不推断、不重命名、不删除。正式执行前需从冻结原件补齐步骤和断言 | 待补齐原始定义；Not Run |
| RACE-05 | 查询/证据/问答路径的最终复核与幂等审计交错 | API-07～10/12/17；QueryRun/Evidence/Audit | 最终复核记录与查询执行一致；API-10 未批准时零模型调用；系统故障不冒充无答案；同执行不重复写 QueryRun/Audit | WP-03 API-07/08/09/10/12 测试追踪及 §4.4；待执行 |
| RACE-06 | 撤回/权限/代次变化与查询响应交错 | API-03/08/09/17；Raw lifecycle/Generation | 撤回/失权/代次更新先提交则响应拒绝旧内容；输出门禁按新状态 fail closed | WP-03 §4.1/§4.4；待执行 |
| RACE-07 | Raw/Wiki 发布与来源变更交错 | API-03/07/15/16 | 发布前变更则候选 stale；发布先成功则后续失效包含新发布主题 | WP-03 §4.4；待执行 |
| RACE-08 | Source/DocumentVersion 变更与快照/发布的闭包竞争 | API-01/02/03/07 | 锁等待期间新增/变更受影响来源时，完整闭包重发现；不得漏失效 | WP-03 API-01/02/03/07 测试追踪；待执行 |
| RACE-09 | 权限/映射更新与候选发布/失效竞争 | API-01/02/03/07/15/16 | Guard 与来源/主题闭包一致；旧权限或映射下的候选不得发布/服务；失败全回滚 | WP-03 API-01/02/03/07/15/16；待执行 |
| RACE-10 | 全局锁序及跨域/映射并发家族 | API-01/02/03/07/15/16；Guard/Mapping | 完整实体类型全序稳定；不得反向补锁；并发失败无死锁/部分提交 | WP-02 锁序验收；WP-03 API trace |
| RACE-10C | 跨域映射/身份变化交错（冻结子编号） | Mapping/Guard/Raw/Wiki | 以冻结定义核对旧/新域完整 Guard 集合、锁序与最终反向关系；不得仅按文档集合不变忽略 mapping 身份变化 | WP-03 API-01/02 trace；RACE-10C |
| RACE-10D | 双向跨域迁移交错 | Mapping/Guard | P1 A→B 与 P2 B→A；完整 old/new Guard 集合按同序申请；真实 observer 验证无循环等待；失败全回滚 | 冻结矩阵 RACE-10D-B；待执行 |
| RACE-11-D | terminal_failure 不得重试（补充子项） | IdempotencyRecord/Attempt/Recovery | terminal_failure 后租约恢复和同键重放不得创建新 Attempt；retryable_failure 对照组仅在策略/预算允许时重试；abandoned 需满足安全条件 | 冻结矩阵 RACE-11-D；待执行 |
| RACE-12 | SourceMappingManifest v3 与 Build Snapshot/Publish 竞争 | API-04/07；SourceManifest/Build | 先变更则旧 Snapshot 发布 SOURCE_SNAPSHOT_STALE；先发布则来源更新完整失效；不改变输入 hash 的错误路径必须失败 | 冻结矩阵 RACE-12；待执行 |
| RACE-12B | TopicMappingManifest v1 与 Build Publish 竞争 | API-04/07；TopicManifest/Build | 先映射更新则旧 Snapshot 发布 TOPIC_MAPPING_SNAPSHOT_STALE；先发布则后续映射更新失效 generation | 冻结矩阵 RACE-12B；待执行 |
| RACE-13 | API-04 Snapshot 与 TopicMapping 更新竞争（A/B/C/D） | API-04/07；TopicManifest/Build/Snapshot/Ref | 包括映射先提交、根锁等待期间新 Build、mapping_id 替换、空映射首成员竞争；集合变化整体重开，禁止 layer 85 后补 layer 80 锁 | 冻结矩阵 RACE-13；待执行 |
| RACE-14 | BuildSourceRef 缺失/重复/错绑与空来源反向索引 | API-04/05/07；Snapshot/Entry/Ref | Snapshot 与 Ref 双向集合严格一致；任何差异 fail closed；新空来源 Build 不得创建 | 冻结矩阵 RACE-14；待执行 |
| RACE-15 | Attempt 恢复资格与 Record/Attempt 终态组合（A/B/C） | 全部幂等写路径/恢复控制 | replay_safe=false、预算耗尽→terminal_failure 且不建后继；可重放→旧 abandoned、新 processing 原子移交；唯一 outcome，迟到恢复 no-op | 冻结矩阵 RACE-15；WP-02/WP-03；待执行 |
| RACE-16 | current Inventory 提升与旧 Scope 失效 | API-18/19/20；Inventory/Attestation/Scope/Manifest | 仅符合双 CAS 的 complete Attestation 可升 current；旧 Scope 指针清空、历史保留、双投影/Manifest/TopicGeneration 原子一致 | 冻结矩阵 RACE-16；待执行 |
| RACE-17 | Scope 版本替代、审核终态竞争与双投影 | API-20/21；Scope/ReviewEvent/Manifest | 仅当前版本唯一终态；替代先行则旧审核 stale；两侧投影同 hash/status；失败无单侧更新 | 冻结矩阵 RACE-17；待执行 |

### 4.3 RACE-15-D｜旧业务事务真实回滚与恢复接管补充验收

**性质：** 非阻断补充测试项。不得修改 P01-02 冻结矩阵 Blob，不得把它伪装为 RACE-15 的替代或已冻结子测试。

**目标：** 证明恢复流程不会仅因租约到期就把 Attempt 判为 abandoned；必须证明旧业务事务真实结束并释放 Record 行锁，且其业务写入、Outbox、适用发布事件均未提交，恢复者实际取得 Record 锁后才能决策。

**前置夹具：**
- 真实 MySQL/InnoDB 与两个独立连接（旧业务事务 T_old、恢复事务 T_recovery），可观察事务/连接 ID 与 Record 行锁；
- 一个符合获批测试配置的 IdempotencyRecord、processing Attempt、业务父行和对应 Outbox/发布事件测试夹具；
- 可控故障注入点：旧事务已写入业务行、Outbox、适用发布事件但尚未提交时抛出异常；
- 数据库事务日志、应用事务边界日志及锁等待 observer；禁止使用 sleep 代替锁证据。

**交错步骤：**
1. T_old 按冻结顺序锁定 Record→Attempt→Guard→业务实体，保持事务未提交。
2. T_old 写入测试业务行、Outbox 行及适用发布事件，记录各行主键/事务 ID，但不提交。
3. T_recovery 尝试按 Record→Attempt 获取同一 Record 锁，应出现可观察的真实锁等待；此时不得更新 Attempt 状态、创建后继 Attempt 或写 Outcome。
4. 对 T_old 注入失败，使数据库实际执行 ROLLBACK；采集 rollback 证据。
5. 通过 DB observer 证明 T_old 已结束且 Record 行锁已释放；证明 T_recovery 随后实际获得 Record 锁。
6. T_recovery 重新 current-read Record/Attempt 和业务行、Outbox、发布事件；按 WP-03 §2.5 与 WP-07 恢复资格规则决定 terminal_failure 或 abandoned+新 Attempt。
7. 重放恢复控制请求及迟到旧执行者请求，验证唯一 outcome 与当前 Attempt 所有权。

**通过断言：**
- T_old 未提交的业务行、Outbox、发布事件均不存在；无“部分提交”。
- 旧业务事务未真实结束/Record 锁未释放前，恢复事务不能接管、不能置 abandoned、不能创建后继 Attempt。
- 恢复事务确实获得 Record 锁后，才按 Record→Attempt 再读并做资格判定。
- 恢复控制事务最多写入一个 outcome；current_attempt_id、attempt_count、Attempt 状态和 Record 状态组合符合冻结规则。
- 迟到旧执行者失去 current Attempt 归属后 no-op，不重复副作用。
- 若最终决策为可重放，旧 Attempt abandoned 与新 Attempt processing、Record 指针/计数/租约同事务；若不可重放或预算耗尽，旧 Attempt 与 Record 同事务 terminal_failure。
- Outbox 仅在业务事务提交后可投递；投递重试由接收端幂等键保证不产生重复外部效果。

**失败判定：**
- 仅凭租约时间推断旧事务已终止；
- 未观察到实际 ROLLBACK/锁释放便执行恢复；
- 旧事务回滚后仍残留业务/Outbox/发布事件；
- 两个 outcome、双 Attempt、指针错绑或旧执行者迟到写入；
- 使用 sleep 代替事务/锁等待证据。

**执行状态：** Not Run。执行需在 P02 与数据库操作分别获批后进行。

---

## 5. API-01～API-21 测试追踪矩阵

以下 W/RACE 关联直接沿用 WP-03 V0.3 §4.1；不扩大 API 范围，不启用当前关闭接口。

| API | W 项 | RACE / 补充项 | 关键实体/模块 | 当前门禁 |
|---|---|---|---|---|
| API-01 | W01/W04/W08/W09 | RACE-08/09/10C/10D | Release、Raw、DV、Manifest、Guard | D-RELEASE-01 未批准时导入/Release member 写路径关闭 |
| API-02 | W01/W03/W04/W08/W09 | RACE-08/09/10 | DocumentVersion、Relation、Manifest | Release member 门禁未批准时相关成功路径关闭 |
| API-03 | W03/W04/W08/W09 | RACE-01/06/07/08/09 | RawLifecycleEvent、Manifest、TopicGeneration | 按冻结撤回和完整失效闭包；依赖未决则关闭相关路径 |
| API-04 | W04/W08/W09/W10 | W08-C/D、RACE-12/12B/13/14 | WikiBuild、Snapshot/Entry/Ref、TopicMapping | 双输入、锁序、快照完整性及待决门禁通过前不启用 |
| API-05 | W02/W04/W08/W09 | W08-D、RACE-14 | ValidationEvent、Artifact、IndexGeneration | 只校验已获准候选；索引未 ready 不推进校验头 |
| API-06 | W04/W08 | W05-AUTH-API01-21 | ReviewEvent、Build | reviewer != creator；仅当前有效 ValidationEvent |
| API-07 | W03/W04/W08/W09/W10 | W08-B/C/D、RACE-01～05/07～14（按适用） | WikiContribution、TopicGeneration、PublicationEvent | D-API04/07、来源审核/Release/索引门禁未决项保持关闭 |
| API-08 | W03/W04/W05/W06/W07/W08/W10/W12 | RACE-03/05/06/12/12B | QueryRun、InputReference、Candidate、EvidenceUse、Index | 只使用获批开发集 Run/InputReference；查询前/响应前复核 |
| API-09 | W02/W03/W04/W05/W07/W08 | RACE-03/05/06/12/14 | EvidenceAnchor、EvidenceUse、Snapshot/Ref | 证据与全来源权限/代次复核；拒绝不得泄露 quote |
| API-10 | W04/W07/W11 | RACE-05 | QA/Generation/EvidenceUse | 生成层未获独立批准前 N/A / Not Run，零模型调用 |
| API-11 | W10/W12 | — | ExperimentRun、Config、Release | 仅实验元数据；Release/配置门禁 |
| API-12 | W12 | W09 QueryRun 审计断言 | executionRef、QueryRun | executionRef 凭据协议未批准，写入路径关闭 |
| API-13 | W12 | — | ExperimentRun、脱敏结果 | 仅白名单元数据/脱敏输出；禁止 Gold 泄漏 |
| API-14 | W04 | W05-AUTH-API01-21 | Document metadata、Policy | metadata read 不推导正文权 |
| API-15 | W04/W08/W09 | W08 Raw Review/Publish、W05-AUTH-API01-21、RACE-01/07/08/09/10 | DocumentReview、Raw lifecycle、Manifest | reviewer != creator；未决状态投影保持关闭 |
| API-16 | W03/W04/W08/W09/W10 | RACE-01/07/08/09/10 | Publish/Policy/Manifest | publisher != creator；Release/审核/来源闭包门禁 |
| API-17 | W03/W04/W12 | W03 asOf、W05-AUTH-API01-21 | ApprovedScenarioVersion、QueryRun、Vault refs | 仅批准 evaluator 和非 Gold 开发域；Vault/Gold 未批准不访问 |


| API-18 | W04/W05/W08/W09 | W05-API18、W05-CURRENT-INVENTORY、W05-AUTH-API01-21；RACE-15/16 | ClaimInventory、Attestation、DocumentVersion | 当前 Inventory candidate 创建；不推进 current pointer |
| API-19 | W04/W05/W08/W09 | W05-API19、W05-CURRENT-INVENTORY、W05-SCOPE-PROJECTION、W05-AUTH-API01-21；RACE-15/16/17 | Attestation、Inventory pointer、Scope、Manifest | complete + 双 CAS 才能提升；pinned 历史不可替换 |
| API-20 | W04/W05/W08/W09 | W05-API20、W05-SCOPE-PROJECTION、W05-AUTH-API01-21；RACE-17 | AmendmentScope、relations、amendment_scope_refs | Scope version CAS、双侧 Attestation、双投影原子一致 |
| API-21 | W04/W05/W08/W09 | W05-API21、W05-SCOPE-PROJECTION、W05-AUTH-API01-21；RACE-17 | ScopeReviewEvent、AmendmentScope、Manifest | 当前 Scope 唯一终态审核，reviewer 约束及双投影 |

### 5.1 跨 API 必测组合

1. API-03 撤回与 API-07 发布：撤回先提交，旧候选发布失败；发布先提交，后续撤回完整失效新发布主题。
2. API-04 与 TopicMapping 更新：Snapshot 同时捕获 TopicMapping v1 与 SourceMapping v3；变化导致整体重新发现。
3. API-07 与 API-08/API-09：发布和读取均复核完整 Snapshot；索引落后/来源失效时 fail closed。
4. API-15 与 API-16：审核 hash 与发布版本一致；reviewer != creator、publisher != creator，reviewer 可等于 publisher。
5. API-18 与 API-19：候选 Inventory sequence CAS；只有 complete Attestation 与 expected_current_inventory_version 双 CAS 才提升 current pointer。
6. API-19 与 API-20：被 Scope 引用的 Attestation pinned；Inventory 锁串行化竞争。
7. API-20 与 API-21：Scope version CAS、唯一终态审核、双投影与 Manifest 同事务。
8. API-19 current Inventory 提升与旧 Scope 失效：current pointer、旧 Scope unresolved、Manifest、TopicGeneration 同事务。
9. API-08 与 API-17：拒绝客户端 asOf 多通道注入；API-17 仅从 ApprovedScenarioVersion 读取时点。
10. API-11～API-13：Run/QueryRun 可复现；正式 Gold 不进入共享仓库、普通日志或无权读取路径。

---

## 6. WP-07 实施任务追踪矩阵

| WP-07 任务 | 测试范围 | 主要证据 | 前置依赖 |
|---|---|---|---|
| A-02 | W01/W08/W09；RACE-10/11/15/15-D/16/17 | DDL 静态差异、真实 FK/UK、事务日志、锁等待、回滚、CAS、唯一 Outcome/Outbox | WP-02 DDL 候选获批且 DB 操作授权 |
| A-03 | W04/W05 AUTH；RACE-03/06/09 | principal/policy/ACL/Guard fixture、拒绝响应、响应前复核 trace | 角色/capability 映射获批 |
| A-04 | W01/W02/W08；Golden Vector | 原始字节、JCS bytes、hash、重复 key/Unicode/数值负例 | WP-05 JCS 实现与 Golden Vector 获批 |
| A-05 | W01/W03/W08/W09；RACE-01/06/07/08/09 | Raw/DV/Review/Release/Relation/Event 时间线与失效闭包 | D-RELEASE-01、WP02-O01 等相关门禁 |
| A-06 | W02/W06 | Chunk 坐标、Unicode code point、EvidenceAnchor 往返证据 | 固定数据 fixture |
| A-07/A-08 | W10；模型相关 W12 | 模型 digest、tokenizer、维度/dtype/归一化、实际 Token 输入/输出证据 | 模型路线、环境、费用与安装授权 |
| A-09 | W03/W08/W09/W10；RACE-12/12B/13/14 | Lucene 完全重建、IndexGeneration、旧代次拒绝 | WP-02/WP-05 索引规格获批 |
| A-10 | W03/W04/W05/W07/W10/W11/W12；RACE-03/05/06/12/12B | QueryRun、Top-K、候选、A/B/C/D、前后复核、空结果/失败 trace | API-08 路径与检索依赖门禁 |
| A-11 | W02/W03/W04/W07/W08；RACE-03/05/06/14 | quote/offset/hash、证据来源、撤回/失权后拒绝 | A-06/A-10 |
| A-12.2/.3/.4/.5 | W10/W12；API-11/12/13/17 | Run/QueryInputReference/ApprovedScenario、executionRef、脱敏、历史撤销 | API-12、API-17 与 Gold/Vault 门禁 |
| B-01 | W08/W09；RACE-01/07/08/09/10/12/12B/13/16/17 | Source/Topic Manifest 完整闭包、旧/新集合、CAS、同步失效 | WP-02 全序与映射规则 |
| B-02 | W04/W05/W08/W09；RACE-15/16/17 | Inventory/Attestation/Scope/ReviewEvent、双 CAS/双投影 | 权限与 Scope 未决事项 |
| B-03 | W08/W09；RACE-12/12B/13/14 | Build/Snapshot/Entry/Ref 双向完整性、Root/hash | TopicMapping/SourceMapping 双输入 |
| B-04/B-05 | W08/W09 | Artifact、ValidationEvent、IndexGeneration、幂等/重校验 | 索引和校验规格 |
| B-06 | W04/W08 | ReviewEvent、唯一终态、reviewer != creator | 当前 ValidationEvent |
| B-07 | W03/W04/W08/W09/W10；RACE-01～05/07～14（适用） | E/N/B CAS、并发发布、摘要、全来源屏障 | API-07 所有待决门禁 |
| B-08/B-09 | W03/W08/W09；RACE-01～17 适用项、RACE-15-D | 派生索引、Generation、恢复记录、崩溃恢复、SEAL-FT | 真实事务/恢复环境获批 |
| C-01～04 | W04/W06/W07/W11/W12 | E2E、字段白名单、错误展示、权限、失效后 UI 不展示旧内容 | API/后端能力可用且经批准 |

> 任务编号、职责与 API 映射继承 WP-07 V0.3-R2；本表只补充测试追踪，不新增或重排任务。

---

## 7. 测试夹具、数据与环境要求

### 7.1 允许的测试数据

- 只使用负责人接受的 P01-03 V0.3-R2 开发集及明确批准的合成 fixture。
- 对 Unicode、哈希、时间、权限、映射、Scope、并发和失败注入，优先使用小型、可人工核验的合成数据。
- 每份 fixture 记录 fixture_id、来源、版本、原始 SHA-256、生成脚本 Commit、是否合成、允许用途和清理策略。
- 不把 P01-03 已接受的两个残余边界问题伪称为已修复；需要覆盖时应按原风险说明构造独立负例。
- 正式测试集、正式题目、Gold、含答案的原始输出和受限 Vault 数据不属于本阶段可访问 fixture。

### 7.2 真实数据库测试前置条件

真实 MySQL 测试必须在未来获得数据库操作专项授权后执行，且仅限独立 Lab 数据库。至少固定：
- MySQL 精确版本、InnoDB、页大小/ROW_FORMAT、SQL mode、隔离级别；
- schema/DDL SHA、字符集/排序规则、FK/UK/CHECK 实际状态；
- JDBC driver、连接池、autocommit、事务超时、锁等待/死锁参数；
- 连接身份、数据库名、最小权限账号，不记录密码或连接凭据；
- 数据初始化快照 SHA、每项测试的清理/回滚方式。

H2/mock 只能用于早期快速反馈，不能作为 MySQL DDL、FK、锁、隔离级别、死锁和事务原子性的验收证据。

### 7.3 模型与检索测试前置条件

模型测试须先获得模型路线、精确版本/digest、tokenizer、推理后端、资源预算及安装/运行授权。未批准时：
- 不下载/运行模型，不调用外部 API；
- 可设计 BM25、Dense、融合与 rerank fixture，但不声称检索效果；
- 任何 mock embedding 不得证明模型维度、dtype、归一化、tokenizer 或实际 Token 输入；
- W11 生成层保持 N/A / Not Run；
- API-10 不得调用模型，需验证零调用边界时只在获批测试环境做可观察性验证。

---

## 8. 测试执行证据规范

每条测试执行记录至少包含：

| 字段 | 要求 |
|---|---|
| test_id | W/RACE 子项唯一编号；不擅自重用/重编号 |
| requirement_ref | 冻结契约条款、WP-03/WP-02/WP-07 路径与版本 |
| source_sha | 实际被测代码/规格的完整 Commit SHA |
| fixture_id/hash | 输入夹具 ID 与原始 SHA-256；不得含 Gold 内容 |
| environment | OS、JDK、MySQL、Node、模型等适用版本 |
| command/request | 精确命令、HTTP 方法/路径、脱敏请求 |
| identity | 执行主体/Principal 和 capability fixture |
| start/end | 带时区时间、耗时 |
| raw_evidence | 原始日志、请求响应、事务/锁 observer、测试报告位置及 SHA |
| outcome | PASS / FAIL / BLOCKED / NOT RUN / N/A |
| defect_ref | 失败问题 ID、复现步骤、责任人、修复 Commit |
| retest | 原失败证据与修复后回归证据，不覆盖首次失败 |

### 8.1 状态定义

- **NOT RUN**：未执行；默认状态。
- **N/A**：当前因冻结门禁明确不适用（例如未批准生成层的 W11），仍须说明原因，不等于通过。
- **BLOCKED**：有明确测试计划，但缺少授权、依赖、环境或数据，暂不能执行。
- **FAIL**：执行后未满足断言，必须保留原始失败证据。
- **PASS**：指定版本、环境和夹具下全部断言通过，证据可复核。
- **PASS WITH CONDITIONS**：仅可由负责人/审查流程对明确残余风险作正式裁定，不由执行者自行降级断言。

不得以整体“测试通过”掩盖逐项 Not Run/Blocked/Fail。首次失败不得删除；回归通过要引用原失败与修复 SHA。

### 8.2 本阶段设计状态

| 范围 | 设计状态 | 执行状态 |
|---|---|---|
| W01–W12 | 本文件 V0.1 已建立追踪矩阵 | 全部沿用冻结 Not Run；W11 当前 N/A / Not Run（生成层未批准） |
| W05/W08/W09 累积补丁 | 已纳入子项索引 | Not Run |
| RACE-01～RACE-17 | 已建立追踪与来源边界；RACE-04 原始步骤待补齐 | Not Run |
| RACE-15-D | 已建立独立补充协议 | Not Run，非阻断补充项 |
| API-01～21 | 已按 WP-03 §4.1 映射 | 真实 HTTP/API Not Run；关闭路径不执行成功测试 |
| MySQL DDL/事务/并发 | 已定义层级与证据要求 | Not Run，需单独数据库授权 |
| 模型/Embedding/生成 | 已定义前置门禁 | Not Run；W11 N/A / Not Run |
| Gold 隔离 | 仅设计审查 | 不访问 Gold；真实访问验证待负责人决定 |

---

## 9. 性能、安全与质量门槛

### 9.1 性能与资源

- 不在本文件自行设定新的延迟、吞吐、召回率、准确率或费用阈值；沿用已批准阈值，缺失项列为待负责人批准。
- 性能报告必须给出数据规模、硬件/软件环境、模型/配置 SHA、并发数、预热策略、重复轮数、P50/P95/P99、错误率、CPU/RAM/显存、磁盘和 Token/费用。
- C/D 比较必须固定同一 query、principal、asOf、模型、配置、候选上限与上下文预算；差异变量只能是契约允许的检索来源/路径。
- Wiki 构建、更新、审核、发布和失效成本分别统计，不将一次成功查询代表全生命周期性能。
- 不得以少量人工样例推断统计显著性或总体效果。

### 9.2 安全与隐私

至少覆盖：
- 默认拒绝、最小权限、metadata/body 分离、admin 无自动正文权；
- 客户端伪造 Principal/role/department/tenant/scope/capability；
- 权限撤销、自然过期、来源撤回、Topic/Index 旧代次；
- Prompt injection：文档正文中的指令不得改变系统/开发者控制策略、权限或工具调用；
- 错误消息、Audit、QueryRun、Outbox、普通日志不得泄漏正文、Gold、答案、凭据或 bearer URL；
- API-14 元数据侧信道：权限过滤必须先于分页/total 统计；
- API-13 脱敏白名单；API-12 executionRef 未批准时关闭写入；
- 真实企业资料、私人 Wiki 和 Gold 不进入共享 Lab 或普通 AI 上下文。

---

## 10. 失败处理、缺陷与回归

1. 任一冻结断言失败，先保留原始输入、日志、事务/HTTP 证据和被测 SHA；不得先修改断言。
2. 涉及冻结契约冲突时立即停止受影响测试，登记差异并交负责人裁定；不在 WP-08 中静默改冻结契约。
3. 涉及 DB 数据不一致、FK/UK 破坏、权限泄漏、旧代次可服务、Gold 泄漏、重复副作用或非法 Attempt 终态，按阻断级处理并停止相关任务。
4. 修复必须形成新 Commit；回归记录同时引用首次失败 SHA、修复 SHA、测试 fixture 和完整原始证据。
5. 不允许以重跑覆盖首次失败，不允许删测试、放宽阈值或将失败改记 N/A。
6. 任何数据库恢复、数据清理或重置操作均须专项授权；测试执行者不得自行操作正式 OA 或未经批准的 Lab 数据。

---

## 11. 未决事项与负责人关口

| ID | 事项 | 当前状态 | WP-08 处理 |
|---|---|---|---|
| W08-O01 | RACE-04 独立原始步骤/断言来源 | 待从冻结原件补齐；当前 WP-03 V0.3 可访问文本未独立描述 | 保留编号；不推断语义；正式执行前补齐精确来源 |
| W08-O02 | MySQL 实际版本、隔离级别、锁超时、DDL 配置 | 待 P01 环境/实施前复核与 DB 专项授权 | 仅定义记录字段，不假设历史环境值 |
| W08-O03 | JCS 实现库/版本及 Golden Vector | WP-05 候选/待负责人决定 | 以冻结字节断言为准；跨语言真实测试待选型 |
| W08-O04 | 模型版本/tokenizer/digest/推理后端 | WP-05 候选/待负责人决定 | 不下载/运行；模型测试 Not Run |
| W08-O05 | API-10 生成层启用与 W11 | 未获独立批准 | W11 N/A / Not Run；零模型调用 |
| W08-O06 | API-12 executionRef 凭据协议 | 未批准 | API-12 写入关闭；只保留静态追踪 |
| W08-O07 | API-17 历史专项/Vault/Gold 访问 | evaluator/场景及受限域授权未齐 | 仅非 Gold 开发域方案审查；不访问 Vault/Gold |
| W08-O08 | P2-12 Gold 外部隔离位置、访问责任人、密钥管理 | 待负责人决定 | 不提交、不读取、不声称隔离已实现 |
| W08-O09 | 性能、延迟、Token/费用阈值 | 待 WP-05 与负责人批准 | 只列指标和采集方法，不编造阈值 |
| W08-O10 | RACE-15-D 真实 DB 故障注入 | 非阻断补充测试；需 DB 操作授权 | 保留为补充项，未执行不阻塞规格编制 |

---

## 12. WP-08 交付退出条件

- [x] 读取并固定 P01-02 V0.2.7 W01–W12 原始矩阵及累积补丁 Blob。
- [x] 将 W01–W12 映射到模块、API、数据实体和 WP-07 任务。
- [x] 纳入 W05/W08/W09 累积补丁子项，不改变冻结矩阵。
- [x] 将 RACE-01～RACE-17 与 WP-03/WP-02 可访问定义建立追踪；对未取得独立原始定义的 RACE-04 显式登记，不臆造。
- [x] 单独定义 RACE-15-D 非阻断补充测试协议，不修改冻结矩阵。
- [x] 明确单元、集成、API/HTTP、权限、JCS、真实 MySQL、并发、事务、故障注入、模型、性能和安全测试层级。
- [x] 明确开发集/正式测试集/Gold 的隔离边界与未授权限制。
- [x] 定义 PASS/FAIL/BLOCKED/NOT RUN/N/A 及原始证据要求。
- [ ] ChatGPT（03）独立审查本文件固定 SHA。
- [ ] 负责人验收 WP-08 正式版本。
- [ ] 不触及 P02、数据库、模型、Gold 或正式 OA。

**当前状态：V0.1 Candidate / Working Draft。** 本文件完成只表示测试策略和验收矩阵编制，不表示 W01–W12、RACE-01～17 或 RACE-15-D 已执行或通过。P02、真实数据库、模型、Gold 和正式 OA 均未获本文件授权。
