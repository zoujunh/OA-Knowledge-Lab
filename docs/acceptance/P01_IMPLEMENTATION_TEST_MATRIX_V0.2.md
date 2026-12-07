# P01-04｜WP-08 测试策略与验收矩阵 V0.2

- **任务编号**：P01-04 / WP-08
- **版本**：V0.2
- **状态**：正式版本（负责人验收通过，2026-12-07）；仅代表 WP-08 规格工作包验收，不代表任何运行测试已执行或通过
- **编制日期**：2026-12-07
- **仓库**：`zoujunh/OA-Knowledge-Lab`（独立私有实验仓库）
- **分支**：`docs/p01-04-implementation-spec`
- **基线分支 HEAD**：`docs/p01-04-implementation-spec` @ `8c81e3ab94f08527163e528e60ee696e87806dca`
- **V0.1 修订对象**：Commit `8a08b84342600fc422cab6b7abcc12138d0ed266`，Blob `51ee1ba9d623547a5f32209cd0515139a6a7dad4`。
- **规范性输入**：
  - P01-02 V0.2.7 Frozen Baseline：`docs/p01-02-contract-v09` @ `0bc14643f50d946971715ecdc9349a59d7d65605`
  - W01–W12 原始候选矩阵：`docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.md`，Blob `6afecfe4e0fca9a5b92ab200e76c823d5f446a4d`
  - W05/W08/W09 与 RACE-10～17 补充冻结矩阵：`docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.7_PATCH.md`，Blob `827d135df004b832bd503916d75a86e6e86cb574`
  - P01-02 技术契约补丁：`docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md`，Blob `adfdf96931238f8e0c4e924982dac55841eb90a4`
  - P01-02 逻辑数据模型补丁：`docs/design/P01_LOGICAL_DATA_MODEL_V0.2.7_PATCH.md`，Blob `02c42fc7a763d7c47b33d381ce0c52ec7aca252f`
  - P01-02 API 契约补丁：`docs/contracts/P01_MINIMAL_API_CONTRACT_V0.2.7_PATCH.md`，Blob `8481b36c53f5fc12aca29c0e8535796a7fdfad7d`
  - WP-02 物理数据模型：`docs/design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md`，Blob `bfa8df926049c0146d8f0604d67476902b39224f`
  - WP-03 API 实施矩阵：`docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md`，Blob `f42f5145b060c39a04414992c9c740335014b8e8`
  - WP-04 V0.2-R1 / WP-05 V0.2 R3 / WP-06 V0.4：固定 Blob 分别为 `bbafcf5e64c6c45d4ece727654c5b4642edc8db5`、`73684ebb3f42ad41f61a7e831f8c85b3cbfedfaa`、`3a050117f79326ad4d261147c3bd8176ca152125`。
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

### 3.4 W01～W12 执行脚本规格

各行先固定 run_id、fixture_id/sha、候选版本和已获准入口，有状态写入以独立 V 前后快照为准。无并发的行不用栅栏；列出 RACE 时沿用 §4 的精确 Barrier。只有状态码、错误码、持久化、禁止副作用和适用 Audit/Outbox 全部满足才可 Pass，未获授权/未决分支按 §8 判定。编号定位 V0.2，不新增冻结断言。**Not Run**。

| Test ID | 冻结来源 | 合成/开发夹具 | 步骤与 API 顺序 | HTTP、数据库与最终判据 |
|---|---|---|---|---|
| WEXEC-01 | [W01 原定义](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.md#L9) | LF/CRLF 和同样 canonical 的双原件；一份错误声明 SHA；已批准 Release fixture。 | API-01→API-02（仅获批实际分支）；以原文件 bytes 重算 Raw hash，比对 canonical/hash 和独立 Git OID。 | 候选 201 及 400 VALIDATION_ERROR 对照，未批准 Release 的成功路径关停。独立读回成员、DV、章节和存储；拒绝零孤儿已提交引用/成功 Audit/Outbox。 |
| WEXEC-02 | [W02 原定义](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.md#L10) | 中文、补充平面字符、不同换行；固定 code point 区间及错版本、越界、错 quote。 | 先做 Java code point/UTF-16 往返，再 API-09；Wiki 校验路径接 API-05，同版本切片比对。 | 候选 200，读只在权限范围；冻结证据错误 422 EVIDENCE_INVALID；不得返回错误 quote 或形成成功 ValidationEvent/Outbox。 |
| WEXEC-03 | [W03 原定义](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.md#L11) | NT-003/NT-006 可获准开发 fixture 或等价合成，published/未发布、明确替代与 partial_amends，固定可注入时钟。 | API-08→API-09；批准开发域的 API-17 对照。按生效前、生效刻、失效前、valid_until_exclusive、撤回前后运行；RACE-06 固定自然到期交错。 | 查响应与 QueryRun asOf/as_of_source，未来/过期无候选；asOf 别名分通道 400 CLIENT_AS_OF_NOT_ALLOWED，重复键 400 VALIDATION_ERROR；未经授权无 QueryRun，时钟变化不改 generation。 |
| WEXEC-04 | [W04 原定义](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.md#L12) | 模拟角色/部门、可见对象、不可见对象、metadata-only、管理员和依赖失败。 | API-01～21 各自认证和能力分支，§6.1 P04 场景逐项走；撤销用 RACE-03/05/10。 | 按 §5 分离 401/403/404/503，正文和引用零泄露，管理员不自动获正文；拒绝零业务成功增量，适用拒绝 Audit 仅为脱敏。 |
| WEXEC-05 | [W05 原定义](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.md#L13) | 两个冲突来源（开发域 HR-004/LC-001 或等价合成）；另建两侧 DV、Inventory、Attestation 和 Scope。 | API-08/09 返回可读的相冲证据，生成关闭时由组件验证冲突评分；API-18→19→20→21 及 RACE-16/17，覆盖 §3.1 所有子项。 | 不以时间擅断替代。依法验 201 与双 CAS、自审、Scope 不完整、过时审核各自错误；拒绝无发布/单侧投影，历史不覆盖。生成结论 Not Run。 |
| WEXEC-06 | [W06 原定义](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.md#L14) | 可获准开发域 AT-007 同类样本；固定三段证据和缺地点负例。 | API-08→09；断言事由/地点/预计返回三项与各自 offset/hash，负例独立计算评分；API-10 只验关闭。 | 08/09 合法路径按 §5 的候选 200；缺项不判满分，不伪造 EvidenceUse 或生成审计/Outbox。 |
| WEXEC-07 | [W07 原定义](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.md#L15) | 合成多 AND、备选 OR、多个 assertion，以及错源、候选空/依赖故障对照。 | 组件给完整、部分、错误、替代证据组；API-08→09 核对已批准开发场景；分别记录 initial/final prompt coverage，未启用时标记阶段不可用。 | 只有全断言各命中有效整组才 complete；真实空结果 200 与依赖 503 分开，空结果仍绑定 QueryRun；证据错误不由 Audit 当作成功。 |
| WEXEC-08 | [W08 原定义](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.md#L16) | 两种源 Manifest、相同/混合来源权限、冲突和失效；独立变更八数组，错配 Snapshot/Ref 及失效索引。 | API-04→05→06→07→08/09，分别变更来源、主题映射、重校验和旧代次；§3.2 / RACE-12/12B/13/14。 | 核对来源 hash 与根/物化/反向索引逐键闭包，失败 409/422/423 按 §5；无越权输出，零失败 PublicationEvent/Outbox；校验/审核历史不可变。 |
| WEXEC-09 | [W09 原定义](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.md#L17) | 现行 active=G、多主题与旧候选，故障索引、可观察 MySQL。 | 逐个运行 §4.2 的冻结交错与 §3.3 的事务映射；用 O 锁等待和 V 提交读回，另测 W09-API16。 | 旧代次不可服务；确定性锁序、整体重启及回滚；锁无证据不得 Pass；逐案 Audit/Outbox 与权威版本一致。 |
| WEXEC-10 | [W10 原定义](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.md#L18) | 固定开发 query、Principal、Run/asOf、批准模型/配置、相同候选与上下文预算。 | 同 query 配相同权威变量执行 C/D API-08，D 合并去重，然后按 §8.3 导出候选/权威调用指标。 | C/D 总候选不超 5，分源数和总数可复核，比较不偷换配置；模型未批准保留纯排序夹具；拒绝无越权候选或未授权模型/付费调用。 |
| WEXEC-11 | [W11 原定义](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.md#L19) | 可答、冲突、无答案、无权、撤销/旧代次、超时离线 fixture，各自至少一项。 | 当前只测 API-10 关闭态的零调用，生成/引用走 §5 门禁；另获批准后复用 08→09 复核链并在最终复核前插入变化。 | 当前无生成成功码断言、无生成 Attempt/QueryRun/Outbox；获批后每项事实有证据，系统失败不混成普通无答案。 |
| WEXEC-12 | [W12 原定义](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.md#L20) | 不可变开发 Release/配置、固定 Commit、合法与错绑 Run/Input、两进程、受限域合成哨兵；不读取真实 Gold。 | API-11→08/17→13；API-12 关闭再验证零写，获批后只关联；按 §4.4 注入未知提交和丢响应。 | 201/200 候选按门禁；404/409/503 按 §5；成功唯一 result_ref，失败历史留存，普通日志/共享库无问题原文或答案，Gold 的真实访问 Not Run。 |

### 3.5 累积补丁适用清单

按冻结技术契约 §0 从旧到新应用。新版本覆盖同一条款的变化，其余原断言继续适用。§§3.1–3.3 的 W05/W08/W09 细项按冻结表的准确预期作为各自通过条件；对应 API 用 §5 的已批准输出。具体旧版定义和冲突用例从固定对象追溯，禁止用当前工作分支同名文件替代。

| 版本 | 文件 | 固定 Blob |
|---|---|---|
| V0.2 | [P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.md) | `6afecfe4e0fca9a5b92ab200e76c823d5f446a4d` |
| V0.2.1 | [P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.1_PATCH.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.1_PATCH.md) | `cee9d853d16f3d26f62dda6993f6a1445cae5ec1` |
| V0.2.2 | [P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.2_PATCH.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.2_PATCH.md) | `ca77ef294fe8659e5a6899841994728197201891` |
| V0.2.3 | [P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.3_PATCH.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.3_PATCH.md) | `f10f9448f49283d7798367f2bd05af099b69dd2f` |
| V0.2.4 | [P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.4_PATCH.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.4_PATCH.md) | `072fd27f932ad9de40f26e098ea0bcc792b05c74` |
| V0.2.5 | [P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.5_PATCH.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.5_PATCH.md) | `471f9cf506faaecdf493206d3756740696afc51a` |
| V0.2.6 | [P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.6_PATCH.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.6_PATCH.md) | `762326cb573cbe9e464908c3944d7f081bfc0028` |
| V0.2.7 | [P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.7_PATCH.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.7_PATCH.md) | `827d135df004b832bd503916d75a86e6e86cb574` |

---

## 4. RACE-01～RACE-17 并发与事务验收矩阵

### 4.1 真实 MySQL 并发取证

1. 预置并提交已授权的合成 fixture，记录 schema、连接身份和运行 ID。T1、T2 是业务物理连接，O 是独立诊断连接，V 是独立只读验收连接。记录每个请求实际分配的 MySQL connection ID、performance_schema THREAD_ID、可取得的 InnoDB transaction ID，按连接归还时点截断关联。写入用应用真实事务和隔离配置，V 每次开启新读事务，避开遗留一致性快照。第三竞争方另开连接；外层测试事务不能代替其中任何一个。
2. 事务 hook 控制“拿到指定锁后”“请求目标锁前”“提交/回滚前”等边界；观察者在阻塞方仍持锁时，通过 `performance_schema.data_lock_waits` 关联请求/阻塞 `data_locks` 的 engine lock ID，再用 `threads` / InnoDB 事务或等效 MySQL 诊断确证连接、事务和当前语句。采集 schema/table/index、lock type/mode/status、可取得的锁键或可独立核验的 fixture 主键关联、请求/阻塞线程和事务、采样观察到等待及结束的区间、释放后结果与提交/回滚证据。对诊断记录脱敏，缺失必需键、事务或等待证据时不能判 Pass。Observer 需获批只读诊断权限，不从运行账号借权。
3. 采样以有界条件轮询和 deadline 为同步条件。必须观察的锁等待先见证再释放第一方；过期后解除测试 hook、终止夹具事务并记实际链和结果。禁止以 sleep、线程状态、HTTP 超时或没有抛死锁替代锁证据。对明确由自然到期/文件 IO/已提交先后决定的交错，记录阶段证据，等待可记 N/A。先证实最先实际挡住请求的锁（包括 FK 父索引锁），不能只凭业务代码计划认定目标锁已到达。
4. 锁内 current-read 重验旧/新闭包。新增低层键则释放全部锁，整次重启、从第一层发现；记录前后事务 ID、锁顺序及 retry 序号。Guard 模式按权威读写区分；锁层内再按冻结二进制身份顺序。外键需要的父锁随真实索引/关系取证，不用关闭 FK、跳过 Guard 或临时调整顺序制造交错。
5. 单独验证 InnoDB 选死锁牺牲者、锁等待超时、异常回滚和提交结果未知。锁等待超时常仅回滚失败语句；应用必须退出并验证整个业务事务结束。用独立连接验证业务行、指针、事件、Outbox 和 Outcome，关联 transaction completion 与行锁释放；断连、Java 异常或 HTTP 超时均不足。未知提交按 §4.4 中锁下权威读回分流；未知状态不可抢占。

#### 4.1.1 冻结全序

| layer | rank | 实体 |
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

对 63 表、129 条 FK 先做静态对账（§7.2），未来在隔离 MySQL 逐批比对实际字典元数据、父索引及 DDL SHA。每个并发用例的锁取证包含其触及的显式实体锁和隐含 FK 锁；记录不存在于本冻结实体清单的隐含锁及所处 SQL，不添自定义 rank。

### 4.2 冻结 RACE 执行矩阵

以下各用例保留固定编号与子场景。交错中的 HTTP 由真实入口取证（如该场景有 API），应用应答必须与 V 的独立提交读回一致。依控制/业务事务分开核验 Audit/Outcome 和 Outbox：按适用冻结断言保留失败审计，业务失败不允许投递成功事件或已回滚 Outbox。

#### RACE-01｜撤回先提交、旧 Build 后发布

**执行约定。** 本用例的并发参与者依出现顺序对应 T1/T2（多方另开连接），O 见证该步骤要求的真实等待，V 在独立连接按权威主键回读提交与回滚。撤回/发布分别用独立事务；双顺序取证，验证同一来源全部主题的状态和指针。未给出专名的步骤以当前子场景和步骤编号设置到达、释放两个栅栏；这些是测试桩标签。未规定 HTTP/业务码的路径按 §5 的上游条款判定；不发 HTTP 的控制事务记录返回类别。断言集合全部满足才可 Pass。执行状态 **Not Run**。

Barriers：`BUILD_AFTER_SNAPSHOT`、`BUILD_BEFORE_CAS`、`WITHDRAW_GUARD_ACQUIRED`、`BUILD_LOGICAL_GUARD_WAITING`、`WITHDRAW_COMMITTED`。

- Build A 捕获 E/N/B 后暂停。
- T2 API-03 撤回来源，完整失效并提交。
- A 恢复后 API-07=409，候选 stale，不产生成功 PublicationEvent。
- API-03 成功为 200 `WITHDRAWAL_COMMITTED`；source_epoch=8、publication_generation=13、active pointers=NULL、availability=unavailable。
- 成功撤回 AuditEvent 恰一条；API-07 stale 候选拒绝 AuditEvent 恰一条；本交错 AuditEvent 总增量=2，PublicationEvent 增量=0；撤回 IdempotencyRecord=`succeeded`，API-07 IdempotencyRecord=`terminal_failure`。
- 撤回事务失败分支：API-03=503；来源及 TopicGeneration 全部保持原值；无成功撤回 AuditEvent/PublicationEvent；回滚后控制事务写一条失败 AuditEvent，并将 IdempotencyRecord=`retryable_failure` 或 `terminal_failure`。
- 同 key + 同 hash 重试不得重复产生成功撤回事件；重试须重新读取权威状态。


[固定冻结来源](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.4_PATCH.md#L75-L86)

#### RACE-02｜同代次双 Build

**执行约定。** 本用例的并发参与者依出现顺序对应 T1/T2（多方另开连接），O 见证该步骤要求的真实等待，V 在独立连接按权威主键回读提交与回滚。以冻结四 Barrier 驱动；在 A 提交前证实 B 的 CAS 无法越过 A 所持权威锁。若较早锁先挡住 B，记录最先阻塞的真实键并继续追踪，不能把应用 Barrier 报作 CAS 行锁。未给出专名的步骤以当前子场景和步骤编号设置到达、释放两个栅栏；这些是测试桩标签。未规定 HTTP/业务码的路径按 §5 的上游条款判定；不发 HTTP 的控制事务记录返回类别。断言集合全部满足才可 Pass。执行状态 **Not Run**。

Barriers：`A_READY`、`B_READY`、`A_AFTER_CAS`、`B_BEFORE_CAS`。

执行顺序：分别准备 A/B 至 `A_READY`/`B_READY`，证明双方均捕获同一目标；让 A 先 CAS 到 `A_AFTER_CAS` 并暂停提交，在 `B_BEFORE_CAS` 放行 B 尝试，再以 O 记录真实阻塞链。A 提交后继续 B，回读原始冲突码及终态。使用不同有效幂等键，之后另作同键重放对照。

- A/B 均捕获 E=7/N=12/OLD，target=13。
- A 先 CAS 成功；B 后 CAS=409。
- 恰有一个 Active 指针、一条成功 PublicationEvent；B 索引 stale 且不可查询。
- A 成功发布 AuditEvent 一条，B CAS 冲突 AuditEvent 一条；AuditEvent 总增量=2。两个 IdempotencyRecord 分别为 succeeded 与 terminal_failure；不得出现双成功或结果与 active 指针不一致。


[固定冻结来源](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.4_PATCH.md#L87-L95)

#### RACE-03｜ACL 收紧与主体差异

**执行约定。** 本用例的并发参与者依出现顺序对应 T1/T2（多方另开连接），O 见证该步骤要求的真实等待，V 在独立连接按权威主键回读提交与回滚。P2 和 P1 使用独立真实 HTTP 会话；ACL 提交后分别取样，P2 不从 423 推断隐藏资源；P1 看到 unavailable 才检查 423。未给出专名的步骤以当前子场景和步骤编号设置到达、释放两个栅栏；这些是测试桩标签。未规定 HTTP/业务码的路径按 §5 的上游条款判定；不发 HTTP 的控制事务记录返回类别。断言集合全部满足才可 Pass。执行状态 **Not Run**。

Barriers：`BUILD_CAPTURED_ACL_H1`、`ACL_POLICY_GUARD_ACQUIRED`、`ACL_COMMIT_H2`、`BUILD_RESUME`。

- 候选捕获 ACL H1 后暂停；T2 取得 PolicyGuard 排他保护并更新 H2，完整失效受影响主题。
- 恢复候选后 API-07=409，候选 stale。
- 失权 P2 对 Raw/Wiki 正文 API-08/API-09 均为 404 `NOT_FOUND_OR_NOT_VISIBLE`；仍有权 P1 在主题 unavailable 时 API-08=423 `RESOURCE_NOT_READY`。
- ACL 更新成功 AuditEvent 一条、API-07 版本冲突失败 AuditEvent 一条；AuditEvent 总增量=2，PublicationEvent 增量=0。ACL 更新 IdempotencyRecord=succeeded；API-07 IdempotencyRecord=terminal_failure。ACL、source_mapping_version/hash、TopicGeneration 一致；权限变更事务失败时全部回滚。


[固定冻结来源](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.4_PATCH.md#L96-L104)

#### RACE-04｜索引写失败

**执行约定。** 本用例的并发参与者依出现顺序对应 T1/T2（多方另开连接），O 见证该步骤要求的真实等待，V 在独立连接按权威主键回读提交与回滚。IDX13 首段写入使用受控临时索引目录，在写入回调确认真实首段后注入；权威失效提交用独立 V 见证。此序列的索引阶段不要求制造数据库锁等待。未给出专名的步骤以当前子场景和步骤编号设置到达、释放两个栅栏；这些是测试桩标签。未规定 HTTP/业务码的路径按 §5 的上游条款判定；不发 HTTP 的控制事务记录返回类别。断言集合全部满足才可 Pass。执行状态 **Not Run**。

Barriers：`AUTHORITATIVE_INVALIDATION_COMMITTED`、`INDEX_AFTER_FIRST_SEGMENT_WRITE`、`INDEX_FAILURE_INJECTED`。

- 权威失效先提交，索引写入在确定性位置失败。
- 主题保持 unavailable、active_index=NULL；API-08 返回 423 RESOURCE_NOT_READY；旧 IDX12 不得 fallback。
- 候选 failed，失败 AuditEvent 存在；不得将派生索引写入失败伪装为权威发布成功。


[固定冻结来源](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.4_PATCH.md#L105-L112)

#### RACE-05｜查询最终复核与响应线性化点

**执行约定。** 本用例的并发参与者依出现顺序对应 T1/T2（多方另开连接），O 见证该步骤要求的真实等待，V 在独立连接按权威主键回读提交与回滚。先放行查询做初筛，再受控提交撤销/故障；按最终复核线性化点取两个顺序。捕获首个可见响应字节，验证释放 Guard 后没有绕过最终复核的正文通道。未给出专名的步骤以当前子场景和步骤编号设置到达、释放两个栅栏；这些是测试桩标签。未规定 HTTP/业务码的路径按 §5 的上游条款判定；不发 HTTP 的控制事务记录返回类别。断言集合全部满足才可 Pass。执行状态 **Not Run**。

Barriers：`QUERY_AFTER_INITIAL_AUTHZ`、`QUERY_BEFORE_FINAL_REVALIDATION`、`QUERY_FINAL_AUTHZ_COMMITTED`。

- 场景 A：查询初检通过后暂停；撤回先提交；恢复查询。最终复核失败，API-08/API-10 不返回正文/evidence；QueryRun.final_revalidation_result=failed；不可见 404，权威依赖不可用 503。
- 场景 B：查询完成最后一次权威 current-read 并越过响应授权线性化点后，撤回提交。已提交/发送的字节不声称可撤回；审计记录顺序，后续新请求必须观察撤回后状态。
- QueryRun 必须记录 final_revalidation_at、generation、source_mapping_hash 和结果；不得使用缓存旧 epoch/ACL/mapping hash。


[固定冻结来源](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.4_PATCH.md#L113-L120)

#### RACE-06｜自然到期

**执行约定。** 本用例的并发参与者依出现顺序对应 T1/T2（多方另开连接），O 见证该步骤要求的真实等待，V 在独立连接按权威主键回读提交与回滚。单一可注入时钟跨越排他上界；不修改业务数据库状态，不要求 DB 等待。对界前/同一边界/界后分别保存 asOf 与 generation。未给出专名的步骤以当前子场景和步骤编号设置到达、释放两个栅栏；这些是测试桩标签。未规定 HTTP/业务码的路径按 §5 的上游条款判定；不发 HTTP 的控制事务记录返回类别。断言集合全部满足才可 Pass。执行状态 **Not Run**。

Barriers：固定测试时钟 `BEFORE_VALID_UNTIL_EXCLUSIVE`、`AT_VALID_UNTIL_EXCLUSIVE`。

- 不更新 DB generation，推进固定时钟至 valid_until_exclusive。
- Wiki 整页、Evidence Detail、最终引用均因完整来源门禁拒绝；Raw Source-A 依自身有效性独立判断。
- 不得因索引未清理或 generation 未变而继续返回到期来源。


[固定冻结来源](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.4_PATCH.md#L121-L128)

#### RACE-07｜已知多主题集合全成全败与幂等失败状态

**执行约定。** 本用例的并发参与者依出现顺序对应 T1/T2（多方另开连接），O 见证该步骤要求的真实等待，V 在独立连接按权威主键回读提交与回滚。T1/T2/T3 为主题；一个业务事务在 T2 写后/T3 写前失败，独立失败控制事务再写 Outcome。V 逐一比对所有主题及来源投影。未给出专名的步骤以当前子场景和步骤编号设置到达、释放两个栅栏；这些是测试桩标签。未规定 HTTP/业务码的路径按 §5 的上游条款判定；不发 HTTP 的控制事务记录返回类别。断言集合全部满足才可 Pass。执行状态 **Not Run**。

Barriers：`LOCK_T1`、`LOCK_T2`、`INJECT_FAILURE_BEFORE_T3_UPDATE`、`BUSINESS_TX_ROLLED_BACK`、`IDEMPOTENCY_FAILURE_COMMITTED`。

- 服务端推导 T1/T2/T3；更新 T1/T2 后在 T3 前注入失败。
- 来源状态、source_mapping_version/hash、T1/T2/T3 epoch/generation/active pointers 全部回滚；无成功 PublicationEvent/AuditEvent。
- 业务事务回滚后，独立短控制事务将 IdempotencyRecord 更新为 retryable_failure 或 terminal_failure，并写一条失败 AuditEvent；不得为 succeeded。
- 可重试失败只允许同 key + 同 hash 有界重试；重试必须重新发现并校验完整集合。
- 成功路径三个主题全更新，事件覆盖完整集合，不允许部分提交。


[固定冻结来源](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.4_PATCH.md#L129-L138)

#### RACE-08｜来源映射新增与撤回竞态（P1-09）

**执行约定。** 本用例的并发参与者依出现顺序对应 T1/T2（多方另开连接），O 见证该步骤要求的真实等待，V 在独立连接按权威主键回读提交与回滚。观察 LogicalDocument 对应夹具锁键及此前 Guard/FK 请求；多主题失败分支验证事务全回滚。按本例 V0.2.7 优先规则处理来源身份。未给出专名的步骤以当前子场景和步骤编号设置到达、释放两个栅栏；这些是测试桩标签。未规定 HTTP/业务码的路径按 §5 的上游条款判定；不发 HTTP 的控制事务记录返回类别。断言集合全部满足才可 Pass。执行状态 **Not Run**。

初始：来源 S 属于 LogicalDocument L，已被 T1 Active Build 使用；T2 已有独立 Active Build，但该 Build 不使用 S。T2 的新候选所需授权 TopicMapping 在竞争前独立完成；准备旧/新映射时保留其实际失效结果，禁止人为保持已失效指针。R=API-03 撤回，P=API-04 捕获 S 的候选快照后视交错发起 API-07。

**交错 A：撤回先获得 LogicalDocument guard**

Barriers：`R_LOGICAL_GUARD_ACQUIRED`、`P_BEFORE_LOGICAL_GUARD_ACQUIRE`、`P_LOGICAL_GUARD_WAITING`、`R_BEFORE_COMMIT`、`R_COMMITTED`、`P_AFTER_GUARD_REACQUIRE`。

1. R 获得 L 的排他 guard，锁后 current-read 发现 T1 的 Active 依赖，并枚举 T2 及其他已授权映射所形成的完整受影响集合。
2. P 尝试 API-04 新增 T2 来源依赖；observer 必须确认 P 已进入 L guard 锁等待。
3. R 撤回 S、递增来源 mapping version、按现行契约失效 T1 及锁内发现的其他全部受影响对象并提交。
4. P 恢复后重新读取来源状态，API-04=409；不得写入可发布 T2 依赖。
5. R 的 API-03=200；成功撤回 AuditEvent 恰一条；P 的 API-04 拒绝 AuditEvent 恰一条；该交错 AuditEvent 总增量=2、PublicationEvent 增量=0；撤回 IdempotencyRecord=succeeded；P 的 IdempotencyRecord=terminal_failure。
6. 同 key 重试不得重复写成功撤回事件。

**交错 B：API-07 发布先获得 LogicalDocument guard**

API-04 候选创建与 API-07 发布是两个独立写请求、两个独立业务事务，各自具有 IdempotencyRecord 与 AuditEvent；不得把两个 API 合并成一个事务或跨请求持有数据库锁。

Barriers：`P_API04_CANDIDATE_COMMITTED`、`P_API07_LOGICAL_GUARD_ACQUIRED`、`R_BEFORE_LOGICAL_GUARD_ACQUIRE`、`R_LOGICAL_GUARD_WAITING`、`P_API07_BEFORE_COMMIT`、`P_API07_PUBLISHED`、`R_AFTER_GUARD_REACQUIRE`、`R_BEFORE_TOPIC_UPDATES`。

1. 若需加入 T2 的授权映射，由独立映射事务先提交，随后固定基线 `v/H`（不得通过 API-04 新建授权成员）。P 通过 API-04 提交候选 Build、Snapshot 根及 Entry/Ref，来源 version/hash 仍是 `v/H`；成功 IdempotencyRecord 和一条候选 AuditEvent，无 PublicationEvent、WikiContribution 或 SourceTopicMapping 写入。
2. P 随后发起独立 API-07；取得 IdempotencyRecord、PolicyGuard 和 L 的 LogicalDocument guard，锁后 current-read 验证完整候选快照；在 `P_API07_BEFORE_COMMIT` 暂停并继续持有本次 API-07 事务锁。
3. R 发起 API-03；observer 确认 R 已在同一 L guard 上真实等待。
4. P 的 API-07=200 并原子提交 T2 贡献、发布、指针和成功控制记录；来源 version/hash 仍是 `v/H`，新增一条 PublicationEvent 和一条发布 AuditEvent。
5. R 恢复后 current-read 必须发现 T1+T2；同一事务失效两个 TopicGeneration 并撤回 S。
6. R 的 API-03=200，IdempotencyRecord=succeeded；撤回在同一权威事务中使 L.source_mapping_version 递增到 v+1、重算 source_mapping_hash，并新增一条撤回 AuditEvent；最终 T1/T2 均 unavailable、active pointers=NULL，任何 Active Build 均不得继续引用已撤回 S。
7. 本交错总计：API-04、API-07、API-03 三个写 attempt 均 succeeded；AuditEvent 恰三条（候选创建、发布、撤回各一条）；PublicationEvent 恰一条（仅 API-07 发布）。

**多主题失败分支：** 在 R 已锁定 T1/T2、更新 T1 后、更新 T2 前注入权威事务失败。API-03=503；来源撤回状态、mapping version/hash、T1/T2 generation/active pointers 全部回滚；无成功撤回 AuditEvent/PublicationEvent；独立短控制事务提交 IdempotencyRecord 失败状态和恰一条失败 AuditEvent。重试必须重新发现 T1+T2，不能复用旧集合。

**适用版本。** 原补丁 §RACE-08 的候选和发布递增 source_mapping_version 描述已被主契约 V0.2.7 §§1.1、1.4–1.6、6.1 覆盖。上述写路径使用现行边界；其他交错和审计计数保留。

[固定冻结来源](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.4_PATCH.md#L139-L169)

#### RACE-09｜共享 AccessScope 关联与策略变更竞态（P1-09）

**执行约定。** 本用例的并发参与者依出现顺序对应 T1/T2（多方另开连接），O 见证该步骤要求的真实等待，V 在独立连接按权威主键回读提交与回滚。观察共享 AccessScope 的实际阻塞请求及关联集合重发现；V 覆盖旧/新两侧成员和所有活跃主题。未给出专名的步骤以当前子场景和步骤编号设置到达、释放两个栅栏；这些是测试桩标签。未规定 HTTP/业务码的路径按 §5 的上游条款判定；不发 HTTP 的控制事务记录返回类别。断言集合全部满足才可 Pass。执行状态 **Not Run**。

初始：AccessScope-A 属于 policy domain PD-A，已绑定 L1/T1；L2/T2 未绑定。策略版本=1。R=修改 AccessScope-A 策略定义（PolicyGuard 排他）；P=新增 L2 与 AccessScope-A 的关联（PolicyGuard 共享）。

**交错 A：策略变更先获得排他保护**

Barriers：`R_POLICY_GUARD_EXCLUSIVE_ACQUIRED`、`P_BEFORE_POLICY_GUARD_SHARED_ACQUIRE`、`P_POLICY_GUARD_WAITING`、`R_POLICY_COMMITTED`、`P_AFTER_POLICY_GUARD_REACQUIRE`。

1. R 取得 PD-A PolicyGuard 排他保护；锁后枚举关联集合，只包含 L1。
2. P 尝试新增 L2 绑定；observer 确认 P 已在同一 PolicyGuard 上等待共享保护。
3. R 将 policy version 1→2；L1.source_mapping_version 必须单调递增且 source_mapping_hash 按新 policy version 重算；T1 失效与策略变更同一权威事务提交。
4. P 恢复后必须 current-read 新 policy version/hash 并重新授权；本 fixture 的新策略明确禁止 L2 绑定，因此返回 403 ACCESS_DENIED，不写 L2 绑定；P IdempotencyRecord=terminal_failure，并记录一条失败 AuditEvent。
5. R IdempotencyRecord=succeeded；策略变更成功 AuditEvent 恰一条；P 失败 AuditEvent 恰一条；无 PublicationEvent；T2 不得因未提交绑定产生变化。

**交错 B：关联新增先获得共享保护**

Barriers：`P_POLICY_GUARD_SHARED_ACQUIRED`、`R_BEFORE_POLICY_GUARD_EXCLUSIVE_ACQUIRE`、`R_POLICY_GUARD_WAITING`、`P_BINDING_COMMITTED`、`R_AFTER_POLICY_GUARD_REACQUIRE`、`R_BEFORE_TOPIC_UPDATES`。

1. P 取得 PD-A PolicyGuard 共享保护与 L2 guard，新增绑定并递增 L2.source_mapping_version、重算 L2.source_mapping_hash；同事务使 T2 unavailable，提交。
2. R 尝试取得 PD-A 排他保护；observer 确认 R 已进入等待。
3. P 成功提交，P IdempotencyRecord=succeeded，新增绑定 AuditEvent 恰一条。
4. R 恢复后在排他保护下重新枚举，必须发现 L1+L2；锁定两端 LogicalDocument 与 T1/T2，更新策略，并分别递增 L1/L2.source_mapping_version、重算两者 source_mapping_hash；同事务失效 T1/T2。
5. R IdempotencyRecord=succeeded，策略更新 AuditEvent 恰一条；无 PublicationEvent；最终 T1/T2 均 unavailable，policy version=2。
6. 不允许出现策略已收紧但 T2 仍保留旧权限、或关联已新增但 source_mapping_version 未递增的状态。


[固定冻结来源](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.4_PATCH.md#L170-L194)

#### RACE-10｜PrincipalMappingGuard 与权限快照竞态（P2-10）

**执行约定。** 本用例的并发参与者依出现顺序对应 T1/T2（多方另开连接），O 见证该步骤要求的真实等待，V 在独立连接按权威主键回读提交与回滚。一个事务写映射取 X，另一个计算快照取 S；在同一个 PMD 键观察两个顺序，不用写锁替代 S。未给出专名的步骤以当前子场景和步骤编号设置到达、释放两个栅栏；这些是测试桩标签。未规定 HTTP/业务码的路径按 §5 的上游条款判定；不发 HTTP 的控制事务记录返回类别。断言集合全部满足才可 Pass。执行状态 **Not Run**。

初始：PrincipalMappingDomain PMD-1，mapping_version=4；L1/T1 与 L2/T2 均依赖该映射域。U=身份映射变更（排他保护）；W=依赖该映射域计算权限快照的写事务（共享保护）。

**交错 A：身份映射变更先获得排他保护**

Barriers：`U_PRINCIPAL_GUARD_EXCLUSIVE_ACQUIRED`、`W_BEFORE_PRINCIPAL_GUARD_SHARED_ACQUIRE`、`W_PRINCIPAL_GUARD_WAITING`、`U_MAPPING_COMMITTED`、`W_AFTER_PRINCIPAL_GUARD_REACQUIRE`。

1. U 取得 PMD-1 PrincipalMappingGuard 排他保护，锁后枚举全部依赖 LogicalDocument，更新 mapping_version=5；L1/L2.source_mapping_version 均递增、source_mapping_hash 均按新映射重算，并使全部受影响主题失效。
2. W 尝试共享保护；observer 确认 W 已进入等待。
3. U 提交后 W 恢复，必须 current-read mapping_version/hash=5 并重新授权；本 fixture 中新映射不再授予 W 所需角色，故返回 403 ACCESS_DENIED，不得使用旧 version=4 快照写入候选或发布。U 必须对 L1/L2 的 source_mapping_version/hash 更新及全部关联主题失效同事务提交。
4. U IdempotencyRecord=succeeded；W IdempotencyRecord=terminal_failure；U 成功 AuditEvent 一条，W 失败 AuditEvent 一条；无 PublicationEvent。

**交错 B：权限快照写事务先获得共享保护**

Barriers：`W_PRINCIPAL_GUARD_SHARED_ACQUIRED`、`U_BEFORE_PRINCIPAL_GUARD_EXCLUSIVE_ACQUIRE`、`U_PRINCIPAL_GUARD_WAITING`、`W_SNAPSHOT_COMMITTED`、`U_AFTER_PRINCIPAL_GUARD_REACQUIRE`。

1. W 取得 PMD-1 共享保护，基于 mapping_version=4 完成受控候选快照写入并提交；记录所用 mapping version/hash。
2. U 尝试排他保护；observer 确认 U 已进入等待。
3. W 提交后 U 恢复，必须通过 PrincipalMappingDomain 的权威反向依赖关系枚举完整 L1+L2 集合，递增两者 source_mapping_version、重算 source_mapping_hash 并失效全部关联主题；若反向集合与两份 LogicalDocument 的 principal_mapping_snapshots 不一致，必须 fail closed。
4. 后续若 W 尝试 API-07 发布该候选，必须返回 409、候选 stale、IdempotencyRecord=terminal_failure 并产生一条失败 AuditEvent；不得产生 PublicationEvent。W 的候选创建、U 的映射变更、W 的发布拒绝三个写 attempt 各有且仅有一条 AuditEvent；最终不允许任何主题继续使用过期 mapping_version=4 的权限快照。


[固定冻结来源](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.4_PATCH.md#L208-L229)

#### RACE-10C｜PrincipalMappingDependency 注册与映射更新竞态

**执行约定。** 本用例的并发参与者依出现顺序对应 T1/T2（多方另开连接），O 见证该步骤要求的真实等待，V 在独立连接按权威主键回读提交与回滚。在同一个 PMD 键分别观察新增依赖与身份变更；V 核新反向关系与首次变化的权限 generation/hash。未给出专名的步骤以当前子场景和步骤编号设置到达、释放两个栅栏；这些是测试桩标签。未规定 HTTP/业务码的路径按 §5 的上游条款判定；不发 HTTP 的控制事务记录返回类别。断言集合全部满足才可 Pass。执行状态 **Not Run**。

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


[固定冻结来源](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.5_PATCH.md#L65-L81)

#### RACE-10D｜PrincipalMappingDependency 删除与迁移竞态

**执行约定。** 本用例的并发参与者依出现顺序对应 T1/T2（多方另开连接），O 见证该步骤要求的真实等待，V 在独立连接按权威主键回读提交与回滚。删除与迁移分别造旧域/新域夹具；对两个域核实锁模式、排序、关系闭包和全成全败。双向迁移单列。未给出专名的步骤以当前子场景和步骤编号设置到达、释放两个栅栏；这些是测试桩标签。未规定 HTTP/业务码的路径按 §5 的上游条款判定；不发 HTTP 的控制事务记录返回类别。断言集合全部满足才可 Pass。执行状态 **Not Run**。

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


[固定冻结来源](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.5_PATCH.md#L82-L98)

#### RACE-10D-B｜双向跨域迁移

**执行约定。** 本用例的并发参与者依出现顺序对应 T1/T2（多方另开连接），O 见证该步骤要求的真实等待，V 在独立连接按权威主键回读提交与回滚。两个业务事务交错跑 A→B/B→A；同一全序申请 old/new 域，捕获首次真实等待且无反向循环。只要涉及域内容权威变更就按上游取对应 X。未给出专名的步骤以当前子场景和步骤编号设置到达、释放两个栅栏；这些是测试桩标签。未规定 HTTP/业务码的路径按 §5 的上游条款判定；不发 HTTP 的控制事务记录返回类别。断言集合全部满足才可 Pass。执行状态 **Not Run**。

初始：P1 将 PMD-A→PMD-B；P2 将 PMD-B→PMD-A。
- 两事务都先发现完整 old/new guard 集合。
- 两者必须按相同 Guard key 全序申请共享 Guard。
- 使用真实数据库/Guard observer 记录等待关系。
- 验证不存在循环等待/死锁；任一事务失败必须全回滚。
- 最终每个 LogicalDocument 仅存在正确的新域反向关系与快照，无孤儿、重复或旧域残留。


[固定冻结来源](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.7_PATCH.md#L103-L110)

#### RACE-11｜旧 Attempt 失败审计与租约接管竞争（P2-10）

**执行约定。** 本用例由三组相互独立的 fixture 组成，分别运行 RACE-11-A、RACE-11-B、RACE-11-C；禁止将三个交错套用同一初始状态。并发参与者按各子场景定义，O 见证真实锁等待，V 在独立连接按权威主键回读提交与回滚。A/B 组使用“旧业务事务已结束并释放 Record 锁”的初始状态；C 组使用“旧业务事务仍在执行并持有 Record 行锁”的初始状态。所有锁等待必须由真实数据库/Guard observer 确认，不得用 sleep 推断。未规定 HTTP/业务码的路径按 §5 上游条款判定；不发 HTTP 的控制事务记录返回类别。断言集合全部满足才可 Pass。执行状态 **Not Run**。

**A/B 组初始状态：** IdempotencyRecord 指向 Attempt-A，status=processing；旧业务事务 A 已回滚、已真实结束且已释放 Record 行锁；失败控制事务 F 尚未完成；租约已到期。恢复事务 R 尝试接管。

**C 组初始状态：** IdempotencyRecord 指向 Attempt-A，status=processing；旧业务事务 A 仍在执行并持有 Record 行锁；租约已到期，恢复事务 R 尝试接管。该 fixture 不得预先回滚或释放 A 的 Record 锁。

A/B 组锁前置条件：旧业务事务 A 已回滚并释放 Record 行锁。  
C 组锁前置条件：业务事务仍在执行并持有 Record 行锁。

**RACE-11-A｜R 先取得 Record 锁**
1. R 按 Record→Attempt 锁序取得锁，确认 A 仍 processing、租约到期、旧业务事务已真实结束、replay_safe=true 且预算可用；负例见 RACE-15。
2. R 将 A 标记 abandoned，写入 A 唯一 outcome AuditEvent；创建 Attempt-B(processing)，更新 current_attempt_id=B 并提交。
3. F 随后取得锁，发现 A 已 abandoned，必须 no-op。
4. A 恰有一条 outcome AuditEvent；不得重复写入；B 成为当前 attempt。

**RACE-11-B｜F 先取得 Record 锁**
1. F 按 Record→Attempt 锁序将 A 标记 retryable_failure/terminal_failure，并写唯一 outcome AuditEvent。
2. R 随后取得锁，仅当已提交的状态可重试且符合 §2.5 的请求身份及预算才领取 B；terminal_failure 不得创建 B；两者均不得再次写 A 的 AuditEvent。
3. A 恰有一条 outcome AuditEvent；如获准创建 B，B 拥有独立 attempt_id 和记录。

**RACE-11-C｜旧业务事务仍持有 Record 锁**
1. A 仍处于业务事务且持有 Record 行锁，R 尝试接管。
2. observer 必须确认 R 在 Record 行锁上真实等待；租约到期不得提前抢占。
3. A 提交成功时，R 恢复后观察 succeeded，不创建 B；A 回滚时，R 只能在锁释放后按 A/B 规则接管。
4. 不得出现同一 key 两个并发业务 attempt 同时执行。

通用断言：
- 每个已完成 Attempt 恰有一条 outcome AuditEvent，唯一键为 (idempotency_record_id, attempt_id)。
- Attempt 最终状态与事件 outcome 一致；旧控制事务晚到不覆盖新 attempt。
- 不重复产生业务副作用或 PublicationEvent。
- 所有锁等待由真实数据库/Guard observer 确认，不使用 sleep 推断。

**适用版本。** V0.2.7 §§2、6.3 与 RACE-11-D 优先；旧业务事务结束、replay_safe、租约及预算按恢复和重试两条路径分别取证。

[固定冻结来源](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.5_PATCH.md#L99-L125)

#### RACE-11-D｜terminal_failure 不得重试

**执行约定。** 本用例的并发参与者依出现顺序对应 T1/T2（多方另开连接），O 见证该步骤要求的真实等待，V 在独立连接按权威主键回读提交与回滚。测试 terminal_failure 已提交后的恢复扫描与同键重放；独立 V 确认后继 Attempt/QueryRun 增量为零。未给出专名的步骤以当前子场景和步骤编号设置到达、释放两个栅栏；这些是测试桩标签。未规定 HTTP/业务码的路径按 §5 的上游条款判定；不发 HTTP 的控制事务记录返回类别。断言集合全部满足才可 Pass。执行状态 **Not Run**。

- 失败控制事务先取得 Record→Attempt 锁，将 Attempt-A 和 Record 持久化为 terminal_failure 并写唯一 outcome AuditEvent。
- 租约恢复事务随后取得锁，必须返回原终态，不得创建 Attempt-B。
- 同幂等键重放不得创建新 Attempt 或重复事件。
- 使用 retryable_failure 对照组：仅当操作策略允许且预算未耗尽时可创建 Attempt-B。
- 使用 abandoned 对照组：必须先证明旧业务事务已结束、Record 仍 processing、操作 replay_safe、request_hash 相同且预算允许；否则不得创建新 Attempt。
- abandoned 与新 Attempt 的状态、current_attempt_id、attempt_count 和唯一审计事件必须原子提交。
- 外部副作用只允许经事务 outbox 在提交后执行。


[固定冻结来源](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.7_PATCH.md#L111-L119)

#### RACE-12｜Build 快照与来源变更/发布竞态（R07-P1-01）

**执行约定。** 本用例的并发参与者依出现顺序对应 T1/T2（多方另开连接），O 见证该步骤要求的真实等待，V 在独立连接按权威主键回读提交与回滚。分别固定来源先提交、发布先提交、生命周期控制分支；V 验证 Root/Entry/Ref 与每个受影响的 TopicGeneration。未给出专名的步骤以当前子场景和步骤编号设置到达、释放两个栅栏；这些是测试桩标签。未规定 HTTP/业务码的路径按 §5 的上游条款判定；不发 HTTP 的控制事务记录返回类别。断言集合全部满足才可 Pass。执行状态 **Not Run**。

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


[固定冻结来源](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.7_PATCH.md#L120-L141)

#### RACE-12B｜TopicMapping 更新与 Build 发布竞争

**执行约定。** 本用例的并发参与者依出现顺序对应 T1/T2（多方另开连接），O 见证该步骤要求的真实等待，V 在独立连接按权威主键回读提交与回滚。单独锁定 TopicMappingManifest 根，分别验证映射先提交与发布先提交；断言两种根身份各自不被替代。未给出专名的步骤以当前子场景和步骤编号设置到达、释放两个栅栏；这些是测试桩标签。未规定 HTTP/业务码的路径按 §5 的上游条款判定；不发 HTTP 的控制事务记录返回类别。断言集合全部满足才可 Pass。执行状态 **Not Run**。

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


[固定冻结来源](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.7_PATCH.md#L175-L200)

#### RACE-13｜API-04 创建 Snapshot 与 TopicMapping 更新竞争（R08-P2-01）

**执行约定。** 本用例的并发参与者依出现顺序对应 T1/T2（多方另开连接），O 见证该步骤要求的真实等待，V 在独立连接按权威主键回读提交与回滚。至少四组独立 fixture。B 必须在根锁 (85,0) 真实等待；前序 Guard/FK 先阻塞且无法进入目标交错时记录阻塞链并标记 BLOCKED／契约复核，不降级锁、不绕过 FK。记录锁释放及从第一层重启的新事务 ID。未给出专名的步骤以当前子场景和步骤编号设置到达、释放两个栅栏；这些是测试桩标签。未规定 HTTP/业务码的路径按 §5 的上游条款判定；不发 HTTP 的控制事务记录返回类别。断言集合全部满足才可 Pass。执行状态 **Not Run**。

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


[固定冻结来源](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.7_PATCH.md#L261-L290)

#### RACE-14｜BuildSourceRef 缺失/重复/错绑与空来源反向索引（R08-P2-01/02）

**执行约定。** 本用例的并发参与者依出现顺序对应 T1/T2（多方另开连接），O 见证该步骤要求的真实等待，V 在独立连接按权威主键回读提交与回滚。先用真实约束验证重复 PK/UK 或无父 FK 在写入时即失败；业务根错绑、缺失和额外项用可合法落库的夹具。只有约束禁止构造的数据形状才用组件投影替身，并单独标记证据级别。未给出专名的步骤以当前子场景和步骤编号设置到达、释放两个栅栏；这些是测试桩标签。未规定 HTTP/业务码的路径按 §5 的上游条款判定；不发 HTTP 的控制事务记录返回类别。断言集合全部满足才可 Pass。执行状态 **Not Run**。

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


[固定冻结来源](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.7_PATCH.md#L291-L307)

#### RACE-15｜Attempt 恢复资格与 Record/Attempt 终态组合（R08-P2-03）

**执行约定。** 本用例的并发参与者依出现顺序对应 T1/T2（多方另开连接），O 见证该步骤要求的真实等待，V 在独立连接按权威主键回读提交与回滚。使用同一 Record 配置 replay_safe、预算、租约分支；逐次保存旧/新 Attempt、归属、Outcome、旧事务退出。查询专用轨迹见 §4.4。未给出专名的步骤以当前子场景和步骤编号设置到达、释放两个栅栏；这些是测试桩标签。未规定 HTTP/业务码的路径按 §5 的上游条款判定；不发 HTTP 的控制事务记录返回类别。断言集合全部满足才可 Pass。执行状态 **Not Run**。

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


[固定冻结来源](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.7_PATCH.md#L308-L323)

#### RACE-16｜API-19 current Inventory 提升与旧 Scope 失效（R08-P2-04/05）

**执行约定。** 本用例的并发参与者依出现顺序对应 T1/T2（多方另开连接），O 见证该步骤要求的真实等待，V 在独立连接按权威主键回读提交与回滚。锁中校验 current Inventory 双 CAS，V 展开旧 Scope 和每一个受影响 Topic 的前后快照，保持历史及双投影；W05 负责人未裁定的历史字段断言单独挂起。未给出专名的步骤以当前子场景和步骤编号设置到达、释放两个栅栏；这些是测试桩标签。未规定 HTTP/业务码的路径按 §5 的上游条款判定；不发 HTTP 的控制事务记录返回类别。断言集合全部满足才可 Pass。执行状态 **Not Run**。

初始 DocumentVersion.current_inventory=V1，当前 Attestation=A1，关系 Scope=S1 引用 V1/A1 且已 approved。

1. API-18 创建候选 Inventory V2，不改变 current pointer、Manifest 或 TopicGeneration。
2. API-19 对 V2 创建 incomplete/rejected Attestation：不得提升 current pointer，不得失效 S1。
3. API-19 对 V2 创建 complete Attestation，expected_current_inventory_version 匹配：原子提升 current pointer 到 V2。
4. 同一事务将所有引用 V1/A1 的当前 Scope 指针置 null，保留 Scope 历史与 version counter，relations/amendment_scope_refs 两侧投影同步为 unresolved，更新来源 Manifest 并失效所有受影响 TopicGeneration。
5. 两个 Inventory 候选并发 complete：仅一个可在 expected_current_inventory_version 上成功；迟到旧版本不得回退 current pointer。
6. 任一 Scope 投影或 TopicGeneration 更新失败，整个 Inventory promotion 回滚。


[固定冻结来源](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.7_PATCH.md#L324-L334)

#### RACE-17｜API-20/API-21 双投影与并发终态（R08-P2-05）

**执行约定。** 本用例的并发参与者依出现顺序对应 T1/T2（多方另开连接），O 见证该步骤要求的真实等待，V 在独立连接按权威主键回读提交与回滚。用不同合规键竞争同一版本，以 ReviewEvent 终态和双投影独立回读证明唯一结果；同键另测重放。未裁定的历史引用投影不猜测。未给出专名的步骤以当前子场景和步骤编号设置到达、释放两个栅栏；这些是测试桩标签。未规定 HTTP/业务码的路径按 §5 的上游条款判定；不发 HTTP 的控制事务记录返回类别。断言集合全部满足才可 Pass。执行状态 **Not Run**。

- API-20 创建 Scope 时验证 relations 与 amendment_scope_refs 两侧相同 hash/unresolved/null review event。
- API-21 approved/rejected 竞争审核使用不同 Idempotency-Key：仅一个终态成功，另一方 SCOPE_ALREADY_REVIEWED；两侧投影、ReviewEvent、Manifest、TopicGeneration 同事务。
- API-20 新 Scope 替代旧 Scope 与 API-21 审核旧 Scope 并发：先取得完整锁并提交者决定；后到者返回 SCOPE_VERSION_STALE 或 SCOPE_VERSION_CONFLICT。
- 对任一侧投影写入注入故障，全部回滚；不得留下单侧更新。
- 验证一个事务涉及同一 LogicalDocument 多条 Scope 变化时 source_mapping_version 仅递增一次。


[固定冻结来源](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.7_PATCH.md#L335-L343)

#### W09-API16｜expectedSourceEpochs 边界（P2-09）

使用两个独立 fixture：A 的服务端 affected topic set 为空；B 的服务端 affected topic set 为 `{leave-policy}`。

- A 请求显式 `expectedSourceEpochs: {}`：允许提交，不更新 TopicGeneration；来源状态、source_mapping_version、AuditEvent 与 IdempotencyRecord 仍按事务规则提交。
- A 请求省略 `expectedSourceEpochs`：400 VALIDATION_ERROR。
- A 请求提供任意非空 map：409 EXPECTED_SOURCE_EPOCHS_MISMATCH。
- B 请求显式空 map：409 EXPECTED_SOURCE_EPOCHS_MISMATCH。
- B 请求键集合精确且 epoch 为非负安全整数且匹配：允许继续；缺项、多项、未知 topic、负数、浮点数、字符串或超过 2^53-1 的值均拒绝；集合/epoch 不匹配返回 409。
- `leave-policy` 合法；`Leave-policy`、`leave_policy`、`leave policy`、`-leave-policy`、`leave-policy-`、`leave--policy`、非 ASCII topic key 均 400 VALIDATION_ERROR；不得自动 lower-case 或 Unicode normalization。
- JSON 中重复 `topic key`、重复 `expectedSourceEpochs` 字段、以及 JSON escape 解码后相同的重复键均 400 VALIDATION_ERROR；不得 first/last-value-wins。
- 所有校验必须在任何业务副作用和 TopicGeneration 更新前完成；客户端不得提供或覆盖服务端 affected topic set。

API-16 通过真实 HTTP 发送原始 bytes（不能先被测试客户端 map 去重），V 比对 DocumentVersion、来源投影、所有 TopicGeneration、成功事件和 Outbox；仅允许冻结规定的失败控制审计。每项独立键、正反两个 fixture、全部断言才可 Pass。**Not Run**。[V0.2.4 冻结来源](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.4_PATCH.md#L195-L206)

### 4.3 RACE-15-D｜旧业务事务真实回滚与恢复接管补充验收

**性质：** 非阻断补充测试项。不得修改 P01-02 冻结矩阵 Blob，不得把它伪装为 RACE-15 的替代或已冻结子测试。

**目标：** 证明恢复流程不会仅因租约到期就把 Attempt 判为 abandoned；必须证明旧业务事务真实结束并释放 Record 行锁，且其业务写入、Outbox、适用发布事件均未提交，恢复者实际取得 Record 锁后才能决策。

**前置夹具：**
- 真实 MySQL/InnoDB，T_old、T_recovery、独立 Observer O 和独立读回 V，可观察事务/连接 ID 与 Record 行锁；
- 一个符合获批测试配置的 IdempotencyRecord、processing Attempt、业务父行和对应 Outbox/发布事件测试夹具；
- 可控故障注入点：旧事务已写入业务行、Outbox、适用发布事件但尚未提交时抛出异常；
- 数据库事务日志、应用事务边界日志及锁等待 observer；禁止使用 sleep 代替锁证据。

**交错步骤：**
1. T_old 按冻结顺序锁定 Record→Attempt→Guard→业务实体，保持事务未提交。
2. T_old 写入测试业务行、Outbox 行及适用发布事件，记录各行主键/事务 ID，但不提交。
3. T_recovery 尝试按 Record→Attempt 获取同一 Record 锁，应出现可观察的真实锁等待；此时不得更新 Attempt 状态、创建后继 Attempt 或写 Outcome。
4. 对 T_old 注入失败，使数据库实际执行 ROLLBACK；采集 rollback 证据。
5. 通过 DB observer 证明 T_old 已结束且 Record 行锁已释放；证明 T_recovery 随后实际获得 Record 锁。
6. T_recovery 只按 Record→Attempt 锁定及 current-read 后执行业务恢复资格判断；独立 V 读回 T_old 的业务行、Outbox 与适用发布事件，证明零残留。涉及 QueryRun 时再按 §4.4 验证其同 ID 历史控制写入。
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

### 4.4 QueryRun 分阶段持久化、重放与恢复

权威来源为 WP-07 V0.3-R2 §§6.1–6.3（尤其 §6.2.4）和 WP-03 §§2.5、2.6、2.9；物理结构沿用 WP-02 表 49–55 的既有键。新编号只是 WP-08 定位符。共同夹具为已授权的开发 Run 和唯一受权 InputReference、有效 Principal/配置、候选/空候选各一组，API-17 加批准开发域场景；不用 Gold/Vault。所有锁判定使用 §4.1，HTTP 及租约/重试参数按已获准配置和既有错误表。不跨外部 IO 持有业务事务锁。下表各项以 V 读回和实际调用计数、事务阶段证据均满足为 Pass 条件；均 **Not Run**。

| Test ID | 场景 | 分阶段步骤和判据 |
|---|---|---|
| QR-01 | 请求身份、租约和参与方 | 用标准 Idempotency-Key、同 Principal 和 operation；同键异 hash 拒绝 409 IDEMPOTENCY_CONFLICT，同键同 hash 正在执行用既有 409 IDEMPOTENCY_IN_PROGRESS；同 query_hash 不同有效键不是同执行。T1 是旧执行请求，T2 是独立恢复/重放，O/V 按 §4.1。 |
| QR-02 | 预检拒绝时不创建 | 在预约后、预检前暂停，再令唯一 Run/Input、场景撤销、Release 或权限检查失败；V 见 Record/Attempt 合法失败及唯一适用 Outcome，无 QueryRun、候选、证据；检索入口调用为零。 |
| QR-03 | 预检通过、检索前已提交 | 在预创建提交完成与首个索引/检索/模型 IO 进程内 hook 之间暂停；V 查得 query_run_id=attempt_id、completed_at IS NULL，Run/Input/config/Principal/适用场景及代次绑定正确，候选/证据均未提交；拒绝错绑或已有终态。 |
| QR-04 | 预创建提交未知 | 在预创建阶段注入请求/进程丢失，分别控制实际事务提交/回滚/在途。T2 先取得 Record→Attempt，current-read 同 ID；匹配未完成行复用，确认缺失才以同 ID 插入，错绑 fail closed；在途时 O 见证等待，不靠预读判不存在。 |
| QR-05 | 检索中或检索后崩溃 | 分别在已开始检索和检索完但结果未提交处故障，证明旧业务事务回滚及锁释放后才判断租约、replay_safe、预算。符合则在控制事务将旧未完成 QueryRun 结束为 failure/ATTEMPT_ABANDONED_FOR_REPLAY，旧 Attempt=abandoned、唯一 Outcome、新 Attempt=processing 和 Record 指针/计数/租约原子提交；新预检后另建新 ID，旧暂存候选不继承。 |
| QR-06 | 最终事务提交、空结果 | 在最终事务更新既有 QueryRun 后、子行/Outcome 完成前设注入点。成功时完成 QueryRun、候选/EvidenceUse、适用审计/唯一 Outcome、Attempt.succeeded、Record.succeeded/result_ref（=原 QueryRun ID）、适用 Outbox 原子可见；失败只保留合法的开始事实及独立失败终结。空候选也完成并返回 ID，候选行零。不得在终态事务首次 INSERT QueryRun。 |
| QR-07 | 最终提交结果未知 | 分别使 COMMIT 已成功但回执丢失、COMMIT 未成功且旧事务真正退出，以及旧事务仍持锁。锁下读回只接受完整成功三元组或完整未提交形状；混合形状 fail closed，记录一致性事件并禁重跑。旧事务成功时只读原 result_ref；未提交且符合资格才按恢复流程处理。 |
| QR-08 | 响应丢失与跨进程重放 | 在成功提交后丢弃 HTTP 响应，使用不同进程、同合法 Key/hash 重发；按已提交原 Record/result_ref 读回，先重核当前可见性，仍可见则回原 QueryRun，否则拒绝且留原历史；检索调用和业务 Audit/Outbox、候选、证据增量为零。 |
| QR-09 | 重试资格与迟到执行者 | 确定 retryable_failure 后，以同键同 hash 在策略/预算允许时取得新 Attempt；新 QueryRun 使用新 ID，旧完成失败不可覆盖。旧执行者迟到或已终态，竞争验证 ownership 后 no-op、唯一 Outcome；terminal_failure 拒绝新 Attempt。 |
| QR-10 | 不可重放或预算耗尽 | 分别构造 replay_safe=false 与预算耗尽，旧事务释放后控制事务只提交旧 Attempt 和 Record 的 terminal_failure 及唯一 Outcome，适用既有 RECOVERY_NOT_REPLAY_SAFE/RETRY_BUDGET_EXHAUSTED；已有 QueryRun 一起完成标失败，不存在则零创建。测试拒绝期限未到/所有权未知的抢占。 |
| QR-11 | API-12 只关联 | 当前拒绝外部执行写入，零新 QueryRun/候选/证据/检索；将来凭据批准后使用真实来源 QueryRun 和正负绑定，回填必须服从 WP-07 §6.3，不从 API-12 的 Attempt 另建执行；每次写/回读适用既定幂等及最终复核。 |

---

## 5. API-01～API-21 测试追踪矩阵

### 5.1 WP-03 V0.3 §4.1 直接映射

| API | W 验收项 | RACE / 补充验收 |
|---|---|---|
| API-01 | W01、W04、W08、W09 | RACE-08、RACE-09、RACE-10C/10D |
| API-02 | W01、W03、W04、W08、W09 | RACE-08、RACE-09、RACE-10 |
| API-03 | W03、W04、W08、W09 | RACE-01、06、07、08、09 |
| API-04 | W04、W08、W09、W10 | W08-C/D；RACE-12、12B、13、14 |
| API-05 | W02、W04、W08、W09 | W08-D；RACE-14 |
| API-06 | W04、W08 | W05-AUTH-API01-21 |
| API-07 | W03、W04、W08、W09、W10 | W08-B/C/D；RACE-01～05、07～14（按交错适用） |
| API-08 | W03、W04、W05、W06、W07、W08、W10、W12 | RACE-03、05、06、12、12B |
| API-09 | W02、W03、W04、W05、W07、W08 | RACE-03、05、06、12、14 |
| API-10 | W04、W07、W11 | RACE-05；生成层未获批前 N/A / Not Run |
| API-11 | W10、W12 | — |
| API-12 | W12 | W09 QueryRun 审计断言 |
| API-13 | W12 | — |
| API-14 | W04 | W05-AUTH-API01-21 |
| API-15 | W04、W08、W09 | W08 Raw Review/Publish；W05-AUTH-API01-21 |
| API-16 | W03、W04、W08、W09、W10 | RACE-01、07、08、09、10 |
| API-17 | W03、W04、W12 | W03 asOf/API-17；W05-AUTH-API01-21 |
| API-18 | W04、W05、W08、W09 | W05-API18、W05-CURRENT-INVENTORY；RACE-15、16 |
| API-19 | W04、W05、W08、W09 | W05-API19、W05-CURRENT-INVENTORY、W05-SCOPE-PROJECTION；RACE-15、16、17 |
| API-20 | W04、W05、W08、W09 | W05-API20、W05-SCOPE-PROJECTION；RACE-17 |
| API-21 | W04、W05、W08、W09 | W05-API21、W05-SCOPE-PROJECTION；RACE-17 |

### 5.2 单接口可执行入口与来源区分

夹具按每行输入构造一份合法请求和 §5.2 本行专用负例，再逐 API 运行无身份、目标不可见、已知可见但缺操作权、管理员无正文权、权威依赖故障等适用组合；以 WP-03 §§2.3、2.5、2.7 及 WP-04 的顺序断言 401 PRINCIPAL_REQUIRED、404 NOT_FOUND_OR_NOT_VISIBLE、403 ACCESS_DENIED、503 DEPENDENCY_UNAVAILABLE。错误中不泄露对象；状态或码仍待裁定的用例只记录已批准拒绝事实。成功码标为候选的仅在批准后才作正式断言。所有错误路径逐一从独立 V 比对业务零非预期增量；预约后允许的失败 Outcome/Audit 单独计数，关闭态/只读按 §3 采集适用审计。

适用幂等写入口单独运行同键同 hash（处理中、成功、终态失败）和同键异 hash；比对一次权威提交、原 result_ref 和唯一 Outcome，禁止重复应用副作用。CAS 竞争用两个不同有效 Key 和相同初始 expected 值，并按 §4 获取独立事务证据；不以幂等短路代替 CAS 输方。无客户端 CAS 的 API 测现行唯一键/内部当前状态，不新增请求字段。只读不得产生业务写入；关闭接口仅在授权后验证拒绝及零调用。每行路径加无 alias、DTO 原始 JSON、响应和行级差异；均 **Not Run**。

| Test ID | 方法 / 路径 | Principal 能力前置 | 请求 DTO 入口 | 结果与负例 | 权威增量及禁止副作用 | §3 / §4.4 及 WP-08 补充 |
|---|---|---|---|---|---|---|
| API08-01 | [API-01 §3](https://github.com/zoujunh/OA-Knowledge-Lab/blob/8c81e3ab94f08527163e528e60ee696e87806dca/docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md#L282) `POST /api/lab/v1/documents/import` | lab:document:import；导入请求体不要求读取既有正文。 | datasetReleaseId、sourceFileName、rawBytesBase64、declaredRawSha256、logicalDocumentId?、versionLabel、metadata | D-RELEASE-01 批准后才验候选 201；摘要/路径不合法 400 VALIDATION_ERROR；关闭路径不设自定义码 | 受控加入 Release、DV/章节/Raw 双引用；拒绝零成员/业务行/成功审计 | 按 §3 测试追踪及 §4.4 对应用例，无新增冻结映射。 |
| API08-02 | [API-02 §3](https://github.com/zoujunh/OA-Knowledge-Lab/blob/8c81e3ab94f08527163e528e60ee696e87806dca/docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md#L309) `POST /api/lab/v1/documents/{logicalDocumentId}/versions` | lab:document:version:create；若处理过程读取既有版本正文，另需 lab:document:read-content。 | logicalDocumentId 路径；rawBytesBase64、declaredRawSha256、versionLabel、metadata、supersedesVersionId?、relationEvidence（适用） | 候选 201；非法结构 400 VALIDATION_ERROR、证据 422 EVIDENCE_INVALID、重复版本或关系冲突 409 VERSION_CONFLICT；需 Release 追加的分支仍关闭 | 新 DV、章节、关系、适用投影；禁止改变旧 DV 字节、反转关系或补造未入 Release 的成功 | 按 §3 测试追踪及 §4.4 对应用例，无新增冻结映射。 |
| API08-03 | [API-03 §3](https://github.com/zoujunh/OA-Knowledge-Lab/blob/8c81e3ab94f08527163e528e60ee696e87806dca/docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md#L336) `POST /api/lab/v1/documents/{documentVersionId}/withdraw` | document_withdrawer；仅必要元数据，不以撤回操作推导正文读取权。 | documentVersionId 路径；reasonCode、说明?、expectedVersion、expectedGeneration | 200 WITHDRAWAL_COMMITTED；过时 409 VERSION_CONFLICT；依赖 503 DEPENDENCY_UNAVAILABLE | 唯一撤回事件、完整来源和所有 TopicGeneration 同提交；部分失败不留撤回或旧可服务代次 | 按 §3 测试追踪及 §4.4 对应用例，无新增冻结映射。 |
| API08-04 | [API-04 §3](https://github.com/zoujunh/OA-Knowledge-Lab/blob/8c81e3ab94f08527163e528e60ee696e87806dca/docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md#L350) `POST /api/lab/v1/wiki/builds` | lab:wiki:build；对服务端完整来源集合逐一具备 lab:document:read-content。 | topicKey、expectedGeneration、schemaVersion、promptVersion?、sourceVersionIds（非空集合候选必填） | 候选 201；无源 409 TOPIC_HAS_NO_SOURCES，集合错 409 TOPIC_MAPPING_SET_MISMATCH；历史 asOf 字段兼容性待决 | Build、双输入 Snapshot、Entry/Ref；无发布、贡献、SourceTopicMapping 或自增 source hash | 按 §3 测试追踪及 §4.4 对应用例，无新增冻结映射。 |
| API08-05 | [API-05 §3](https://github.com/zoujunh/OA-Knowledge-Lab/blob/8c81e3ab94f08527163e528e60ee696e87806dca/docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md#L373) `POST /api/lab/v1/wiki/builds/{buildId}/validate` | lab:wiki:validate；必须对 Snapshot 全部来源具备 lab:document:read-content。 | buildId 路径；无业务字段（空对象候选） | 候选 200；绑定冲突 409、Ref 差异 409 BUILD_SOURCE_REF_INTEGRITY_FAILURE；证据 422 EVIDENCE_INVALID/索引未就绪 423 RESOURCE_NOT_READY 分开夹具 | 不可变 ValidationEvent 绑定 artifact/index；必要时清审核头，历史不改；同键不增事件 | §3 明列 RACE-12/12B；本矩阵使用预提交变更对照并关联 §4.4 发布链。 |
| API08-06 | [API-06 §3](https://github.com/zoujunh/OA-Knowledge-Lab/blob/8c81e3ab94f08527163e528e60ee696e87806dca/docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md#L389) `POST /api/lab/v1/wiki/builds/{buildId}/review` | lab:wiki:review；审核人须对候选全部来源具备 lab:document:read-content。 | buildId 路径；decision、comment? | 候选 201；旧校验/已审 409 VERSION_CONFLICT；自审拒绝按 §3/§2.7 | 唯一当前审核事件绑定有效校验与输出；新校验/旧审核竞争不能让旧审核发布 | §3 指向 API-07/RACE-02；补充 05 重校验与 06 审核、07 发布双顺序，验证当前 ValidationEvent/output 绑定。 |
| API08-07 | [API-07 §3](https://github.com/zoujunh/OA-Knowledge-Lab/blob/8c81e3ab94f08527163e528e60ee696e87806dca/docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md#L403) `POST /api/lab/v1/wiki/builds/{buildId}/publish` | lab:wiki:publish；对 Snapshot 全部来源逐一具备 lab:document:read-content。 | buildId 路径；capturedSourceEpoch、expectedPublicationGeneration、expectedActiveBuildId（显式 nullable）、candidateBuildId、candidateIndexGenerationId、sourceManifestHash、permissionPolicyHash；If-Match 按 §3 | 候选 200；快照过期 409 SOURCE_SNAPSHOT_STALE 或 TOPIC_MAPPING_SNAPSHOT_STALE、CAS 409 VERSION_CONFLICT、索引未就绪 423 RESOURCE_NOT_READY | 唯一 PublicationEvent、贡献、N+1、双指针、必要 Outbox；输方无可服务索引 | 按 §3 测试追踪及 §4.4 对应用例，无新增冻结映射。 |
| API08-08 | [API-08 §3](https://github.com/zoujunh/OA-Knowledge-Lab/blob/8c81e3ab94f08527163e528e60ee696e87806dca/docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md#L427) `POST /api/lab/v1/search` | lab:search:execute；每个实际返回正文候选必须具备对应 lab:document:read-content。 | query、experimentGroup、topK?、topicKeys?；服务端解析 Run/Input/时点 | 候选 200，含空候选；400 CLIENT_AS_OF_NOT_ALLOWED、重复键 400 VALIDATION_ERROR、引用不可见 404、上下文不唯一 409 VERSION_CONFLICT、不可用 423/503 | 按 §4.4 预创建后更新 QueryRun、候选/证据与终态；拒绝不得返回旧正文，系统失败不得计作无答案 | 按 §3 测试追踪及 §4.4 对应用例，无新增冻结映射。 |
| API08-09 | [API-09 §3](https://github.com/zoujunh/OA-Knowledge-Lab/blob/8c81e3ab94f08527163e528e60ee696e87806dca/docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md#L447) `GET /api/lab/v1/evidence/{evidenceId}` | lab:evidence:read + lab:document:read-content。 | evidenceId 路径，无业务请求体 | 候选 200；不可见 404、已知可见无操作权 403、错 hash/offset 422 EVIDENCE_INVALID、权威依赖故障 503 | 只读，无权威业务行增量；日志无 quote，保留适用审计，撤销后无正文 | 按 §3 测试追踪及 §4.4 对应用例，无新增冻结映射。 |
| API08-10 | [API-10 §3](https://github.com/zoujunh/OA-Knowledge-Lab/blob/8c81e3ab94f08527163e528e60ee696e87806dca/docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md#L461) `POST /api/lab/v1/qa` | lab:qa:execute + lab:document:read-content。 | 生成 DTO 未批准；允许的关闭门禁只检查身份与授权 | 无成功分支；423 RESOURCE_NOT_READY 仅是待批禁用响应候选 | 零模型/付费/生成 Outbox、生成 Attempt、QueryRun；仅获批安全拒绝日志 | 按 §3 测试追踪及 §4.4 对应用例，无新增冻结映射。 |
| API08-11 | [API-11 §3](https://github.com/zoujunh/OA-Knowledge-Lab/blob/8c81e3ab94f08527163e528e60ee696e87806dca/docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md#L473) `POST /api/lab/v1/experiments/runs` | lab:experiment:run:create；仅实验元数据。 | 候选 datasetReleaseId、codeCommit、configVersionId、experimentGroup、modelRef? | 候选 201，须满足 D-RELEASE-01；绑定冲突 409 VERSION_CONFLICT，依赖 503 | 唯一 Run 固定不可变配置；不得覆盖 asOf/hash/actor，不写 QueryRun | 按 §3 测试追踪及 §4.4 对应用例，无新增冻结映射。 |
| API08-12 | [API-12 §3](https://github.com/zoujunh/OA-Knowledge-Lab/blob/8c81e3ab94f08527163e528e60ee696e87806dca/docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md#L487) `POST /api/lab/v1/experiments/runs/{runId}/queries` | lab:experiment:query:record；只允许访问授权的 query/input reference 与实验元数据。 | runId 路径；queryInputRefId；executionRef 待批准 | 当前关闭成功写入口；获批后匹配回读候选 200；错绑定/凭据按 §3；不得假定关闭响应码 | 仅关联原 API-08/17 QueryRun；零新执行、候选、EvidenceUse 和 QueryRun，禁受理自报结果 | §3 RACE-05（最终复核记录适用），关闭态只证零写/零执行。 |
| API08-13 | [API-13 §3](https://github.com/zoujunh/OA-Knowledge-Lab/blob/8c81e3ab94f08527163e528e60ee696e87806dca/docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md#L503) `GET /api/lab/v1/experiments/runs/{runId}` | lab:experiment:run:read。 | runId 路径，无业务请求体 | 候选 200；对象不可见 404，依赖 503 | 只读脱敏摘要；禁止泄露 query/Gold/存储位置、自由字段投影 | 按 §3 测试追踪及 §4.4 对应用例，无新增冻结映射。 |
| API08-14 | [API-14 §3](https://github.com/zoujunh/OA-Knowledge-Lab/blob/8c81e3ab94f08527163e528e60ee696e87806dca/docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md#L517) `GET /api/lab/v1/documents` | lab:document:read-metadata；不得推导正文读取权。 | 候选 page/pageSize、sortBy/sortDirection、lifecycleStatus/logicalDocumentId/versionLabel | 候选 200；非法 scalar 400 VALIDATION_ERROR、可见缺权限 403、依赖不可用 503 | 只读；先过滤再分页/total；隐藏项目不影响计数或顺序，不返回可推知正文/ACL 的字段 | 按 §3 测试追踪及 §4.4 对应用例，无新增冻结映射。 |
| API08-15 | [API-15 §3](https://github.com/zoujunh/OA-Knowledge-Lab/blob/8c81e3ab94f08527163e528e60ee696e87806dca/docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md#L531) `POST /api/lab/v1/documents/{documentVersionId}/review` | document_reviewer + lab:document:read-content。 | documentVersionId 路径；decision、comment?、expectedVersion | 候选 201；版本/状态竞争 409 VERSION_CONFLICT；伪造审核人/时间按 DTO 拒绝 | 绑定同版双摘要的 Review、revision；不得发布、覆盖审核或绕过独立性 | §3 RACE-09/10；RACE-01/07/08 留在涉及发布/撤回的端到端组合，不归作 API-15 直接定义。 |
| API08-16 | [API-16 §3](https://github.com/zoujunh/OA-Knowledge-Lab/blob/8c81e3ab94f08527163e528e60ee696e87806dca/docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md#L545) `POST /api/lab/v1/documents/{documentVersionId}/publish` | document_publisher + lab:document:read-content。 | documentVersionId 路径；expectedVersion、expectedSourceEpochs、publicationNote? | 候选 200；W09-API16 校验 400 VALIDATION_ERROR 或 409 EXPECTED_SOURCE_EPOCHS_MISMATCH；发布后的服务不可用由后续检索返回 423 | RawLifecycleEvent 与投影/受影响主题原子提交；零部分发布、零覆盖服务端集合 | 按 §3 测试追踪及 §4.4 对应用例，无新增冻结映射。 |
| API08-17 | [API-17 §3](https://github.com/zoujunh/OA-Knowledge-Lab/blob/8c81e3ab94f08527163e528e60ee696e87806dca/docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md#L559) `POST /api/lab/v1/internal/evaluations/historical-search` | evaluator + lab:document:read-content。 | approvedScenarioId、queryInputRefId；不收原始 query/time | 候选 200（已批准开发域）；时点注入 400 CLIENT_AS_OF_NOT_ALLOWED，重复键 400 VALIDATION_ERROR；撤销 404、Run 非唯一 409 VERSION_CONFLICT | §4.4 同一生命周期；最末再次验证场景/evaluator/撤销和引用；Vault 关闭 | §4.4 RACE-03/05/06（按各场景适用）；历史场景须单独复核。 |
| API08-18 | [API-18 §3](https://github.com/zoujunh/OA-Knowledge-Lab/blob/8c81e3ab94f08527163e528e60ee696e87806dca/docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md#L579) `POST /api/lab/v1/document-versions/{documentVersionId}/claim-inventories` | lab:claim-inventory:create + lab:document:read-content。 | documentVersionId 路径；expected_inventory_sequence、schema_version、section_inventory、claims | 201；结构/身份不符 400 VALIDATION_ERROR；409 INVENTORY_SEQUENCE_CONFLICT | 根、子表、候选 sequence；不升 current、不变源 hash、无部分写 | 按 §3 测试追踪及 §4.4 对应用例，无新增冻结映射。 |
| API08-19 | [API-19 §3](https://github.com/zoujunh/OA-Knowledge-Lab/blob/8c81e3ab94f08527163e528e60ee696e87806dca/docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md#L593) `POST /api/lab/v1/claim-inventories/{inventoryId}/attestations` | lab:claim-inventory:attest + lab:document:read-content。 | inventoryId 路径；expected_attestation_version、expected_current_inventory_version、result、review_note_hash | 201；403 REVIEWER_NOT_INDEPENDENT；按双 CAS、pinned/current/旧候选分支断言 §3 的各 409 | 不可变 Attestation；仅合规 complete 提升 DV current、清旧 Scope 当前并原子更新投影/失效，历史保持 | 按 §3 测试追踪及 §4.4 对应用例，无新增冻结映射。 |
| API08-20 | [API-20 §3](https://github.com/zoujunh/OA-Knowledge-Lab/blob/8c81e3ab94f08527163e528e60ee696e87806dca/docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md#L611) `POST /api/lab/v1/document-relations/{relationId}/amendment-scopes` | lab:amendment-scope:submit + lab:document:read-content；覆盖 source/target 两侧版本与关系。 | relationId 路径；expected_scope_version、source_inventory_id、target_inventory_id、source_inventory_attestation_id、target_inventory_attestation_id、entries | 201；400 VALIDATION_ERROR；422 SCOPE_NOT_COMPLETE；409 SCOPE_VERSION_CONFLICT/SCOPE_PREREQUISITE_NOT_MET | 新 Scope/条目、pin、替换当前、清审核头、双投影；历史不变，无单侧提交 | 按 §3 测试追踪及 §4.4 对应用例，无新增冻结映射。 |
| API08-21 | [API-21 §3](https://github.com/zoujunh/OA-Knowledge-Lab/blob/8c81e3ab94f08527163e528e60ee696e87806dca/docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md#L635) `POST /api/lab/v1/document-relations/{relationId}/amendment-scope-reviews` | lab:amendment-scope:review + lab:document:read-content；覆盖关系两侧版本。 | relationId 路径；scope_version_id、expected_scope_version、decision、review_note_hash | 201；分别 409 SCOPE_VERSION_STALE、SCOPE_ALREADY_REVIEWED、SCOPE_NOT_COMPLETE | 唯一终态 ReviewEvent、两投影及受影响 topic 同事务；禁止晚到覆盖 | 按 §3 测试追踪及 §4.4 对应用例，无新增冻结映射。 |

### 5.3 跨 API 必测组合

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

以 WP-07 V0.3-R2 §§7、8.1、9、12 为权威。父任务与依赖节点有重叠时在同一行兼记，TR 编号只是 WP-08 证据索引。每行按上游前置出示对应证据，G0、适用接口和候选门禁逐项满足后才执行；当前均 Not Run。

| WP-07 任务 | Test ID | API / 测试入口 | W/RACE / 规格证据引用 | 退出证据 | 上游依赖及门禁 |
|---|---|---|---|---|---|
| A-00 | TR-A-00 | 无 HTTP | W12 / G0 | 签署审批、固定 Commit/Blob、未满足门禁停止记录 | P02-G0；适用门禁按 §9–§10 |
| A-01 | TR-A-01 | 健康探针 | W04/W12 | 独立 Lab 配置和应用启动/健康诊断；未授权保持关闭 | A-00；适用门禁按 §9–§10 |
| A-02 | TR-A-02 | 受控写 API | W01/W08/W09 | 按 A-02.1/.2 分开收迁移与事务证据 | §5；A-00/A-01 授权引导，按 §8.1 分项，A-02.2 首写前；G0-06 |
| A-03 | TR-A-03 | API-01～21 按启用子集 | W04 | Raw 与 Wiki 分开登记 capability 回归 | §8.1：A-03.1 只读；A-03.2 在 B-01 完整组件和 A-02.2 后；角色未批关闭 |
| A-04 | TR-A-04 | API-01/02/04/05/07/18～21 的共用字节 | W01/W02/W08；WP-05 §8 | JCS 和 SHA 中间 bytes、负例与三语言证据 | A-01；静态分项，真实持久化需 A-02.1 |
| A-05 | TR-A-05 | API-01/02/03/14/15/16 | W01/W03/W08/W09 | Raw 初始面与写路径分别退出 | §8.1：A-05.1 不依赖 A-03.2；A-05.2 等 B-01/A-03.2/A-02.2 与相关门禁 |
| A-06 | TR-A-06 | API-08/09 依赖 | W02/W06 | Section/Chunk 偏移、同版本锚点和可逆 Unicode | A-04、A-05.1；适用门禁按 §9–§10 |
| A-07 | TR-A-07 | API-08 可选模型依赖 | W10/W12；WP-05 §9；SEAL-FT | 模型身份、独立运行授权和可信 Token 证据 | A-06；可选模型，G0-07/WP-06/SEAL-FT |
| A-08 | TR-A-08 | API-08 Dense 依赖 | W10/W12；F32 | 向量 bytes/维度/空间、归一化和模型证据互绑 | A-02.1、A-07；模型消费，验证同一模型和执行证据 |
| A-09 | TR-A-09 | API-04/07/08 依赖 | W08/W09/W10/RACE-04 | BM25 分段写、失败不回退、索引代次 | A-06；适用门禁按 §9–§10 |
| A-10 | TR-A-10 | API-08 | W03/W04/W05/W06/W07/W10/W12/RACE-03/05/06；QR | 合法 BM25 子集、完整 Attempt/QueryRun 及无答案对照 | A-02.2、A-03.2、A-05.2、A-09、A-11.0、A-12.1、A-12.4；共用实现；对外 BM25-only 仅获批组，需 Dense 的组改走 A-10.D |
| A-11 | TR-A-11 | API-09 与检索证据 | W02/W03/W04/W07/W08 | A-11.0/.1/.2 分开验证 | 见 §6.5 与 §8.1；证据基础先于 A-10；Raw detail 后验；Wiki 等 B-03/07 |
| A-12 | TR-A-12 | API-08/11/12/13/17 | W10/W12；QR | Run/Input 与查询职责分开 | 见 §6/§8.1；.1 只读，.4 负责 API-11，.2 只补记，.3 历史创建，.5 API-13 与 CLI |
| A-13 | TR-A-13 | API-10 关闭门禁 | W11/RACE-05 | 零生成调用/Attempt/Outbox，候选禁用响应待批 | A-01、A-03.1；默认不暴露；仅获批的关闭/零调用验收 |
| B-00 | TR-B-00 | 获准 Raw/Search/Evidence 子集 | W01/W04/W08 | 认可的 P02a 前置证据和 M3 独审，Wiki Evidence 未作前置 | A-05.2、B-01、A-10、A-11.1；适用门禁按 §9–§10 |
| B-01 | TR-B-01 | API-04/07/15/16/18～21 | W08/W09/RACE-08/09/12/12B/13/16/17 | 源/主题 Manifest 双闭包、generation 同事务 | A-02.2、A-03.1、A-04、A-05.1；适用门禁按 §9–§10 |
| B-02 | TR-B-02 | API-18～21 | W05/W08/RACE-15/16/17 | current 双 CAS、pin、历史和双投影终态 | A-02.2、A-03.2、A-05.2、B-01、B-00；适用门禁按 §9–§10 |
| B-03 | TR-B-03 | API-04 | W08/W09/RACE-12/12B/13/14 | Build、根、Entry/Ref 双向差异与错绑 | A-02.2、B-01、B-02、A-11.1；适用门禁按 §9–§10 |
| B-04 | TR-B-04 | API-05/07 候选索引依赖 | W08/W09/W10/RACE-04 | 候选 artifact/索引 identity 和失败分段 | B-03、A-06、A-09；可选模型型产物须 A-07/08、证据门禁及另行批准 |
| B-05 | TR-B-05 | API-05 | W02/W08/RACE-12/12B/14 | 不可变 ValidationEvent 及输出身份 | B-03、B-04；适用门禁按 §9–§10 |
| B-06 | TR-B-06 | API-06 | W04/W08/RACE-02 补充链 | 校验审核竞争、唯一审核终态和独立性 | B-05；适用门禁按 §9–§10 |
| B-07 | TR-B-07 | API-07 | W08/W09/W10/RACE-01～05/07～14（适用） | E/N/B、批准审核和双输入门禁 | A-02.2、A-03.2、A-05.2、B-01、B-02、B-03、B-04、B-05、B-06；适用门禁按 §9–§10 |
| B-08 | TR-B-08 | API-03/07/08/09 派生影响 | W08/W09/RACE-01/04/07/12/12B/13/16/17 | 失效闭包、旧指针拒绝、完整重建 | B-07；适用门禁按 §9–§10 |
| B-09 | TR-B-09 | 适用运行恢复入口 | W09/RACE-04/11/15/15-D；SEAL-FT | 崩溃与重复调度无部分成功/重复投递 | B-04、B-07、B-08；适用门禁按 §9–§10 |
| C-00 | TR-C-00 | 获准 API 子集 | W04/W12 | 批准 DTO 及字段白名单，Raw/Wiki 分开 | §8.1 C-00.R 与 C-00.W 独立 |
| C-01 | TR-C-01 | 会话外壳与已批准探针 | W04 | 最小会话、API client，不造 DTO | A-01；适用门禁按 §9–§10 |
| C-02 | TR-C-02 | Raw 与 Wiki 页面 | W04/W08 | C-02.R/W 分开收 UI 与副作用证据 | §8.1 C-02.R 与 C-02.W 分别启用 |
| C-03 | TR-C-03 | API-08/09/13 适用；12/17 默认不进入 UI | W04/W06/W07/W12 | 检索、证据和脱敏摘要，禁闭入口不可达 | C-01、A-10、A-11.1、A-12.5；API-12/17 默认不进入 UI；Wiki 检索等 A-10.W |
| C-04 | TR-C-04 | 已启用产品子集 | W04/W06/W07/W08/W11/W12 | 按 Raw/Wiki E2E 独立退出 | §8.1；C-04.R 与 C-04.W 分别验收；WP-08 测试执行另行授权 |
| A-02.1 | TR-A-02.1 | 无业务 API；持久化前置 | W01/W08/W09 | 63 表/129 FK、schema 最终字典、身份防误连和迁移顺序 | A-01；适用门禁按 §9–§10 |
| A-02.2 | TR-A-02.2 | 适用幂等写入口 | W09/RACE-11/11-D/15/15-D | 原子 Outcome/Outbox、实际 Record 锁、重放去重与清理 | A-02.1；适用门禁按 §9–§10 |
| A-03.1 | TR-A-03.1 | API-09/14 等只读入门 | W04/P04-A01～62 | 可信 Principal 与只读 capability，默认拒绝、admin 分离 | A-02.1；适用门禁按 §9–§10 |
| A-05.1 | TR-A-05.1 | API-14；Raw 读/schema | W01/W03/W04 | 批准种子、只读身份、白名单与无 Release 写 | A-02.1、A-03.1、A-04；适用门禁按 §9–§10 |
| A-03.2 | TR-A-03.2 | 适用受保护写入口及响应复核 | W04/RACE-03/05/09/10/10C/10D/10D-B | 共享/排他 Guard、撤销原子与响应前精确复核 | A-02.2、A-03.1、B-01；适用门禁按 §9–§10 |
| A-05.2 | TR-A-05.2 | API-01/02/03/15/16 | W01/W03/W08/W09/RACE-01/07/08/09/10/W09-API16 | 受保护写事务、Release 门禁、撤回/审核/发布 | A-02.2、A-03.2、A-04、A-05.1、B-01；适用门禁按 §9–§10 |
| A-11.0 | TR-A-11.0 | API-08/09 共用组件 | W02/W04 | 证据实体/引用标准、假依赖仅用于组件 | A-03.1、A-04、A-06；适用门禁按 §9–§10 |
| A-12.1 | TR-A-12.1 | API-08/11/12/17 的只读解析 | W03/W12；QR-02 | 唯一 Run/Input/场景引用解析，无新增执行写入 | A-02.1、A-03.1、A-04；适用门禁按 §9–§10 |
| A-12.4 | TR-A-12.4 | API-11 | W10/W12 | 合法封存 Release/配置与唯一 Run 事务 | A-02.2、A-03.2、A-05.2、A-12.1；适用门禁按 §9–§10 |
| A-10.D | TR-A-10.D | API-08 Dense 分支 | W10/W12 | 匹配 A-08 的模型身份和候选预算 | A-10、A-08；Dense-enabled 分支，A-10 前驱是共有基础验收，不要求 BM25-only API 已公开 |
| A-11.1 | TR-A-11.1 | API-09 Raw | W02/W03/W04/RACE-05/06 | Raw 摘录和当前权限，无 Wiki 依赖 | A-10、A-11.0；适用门禁按 §9–§10 |
| A-12.3 | TR-A-12.3 | API-17（门禁） | W03/W04/W12/RACE-03/05/06；QR | 开发场景权限、撤销及真实 QueryRun；禁受限 Vault | A-02.2、A-12.1、A-12.4、A-10；可选历史；用 A-10 共用检索部件，不调用其入口；适用 Dense/Wiki 时等对应子项及场景批准 |
| A-12.2 | TR-A-12.2 | API-12（门禁） | W12/RACE-05；QR-11 | 关闭时零写；获批后只关联可信原执行 | A-02.2、A-12.1；默认关闭；executionRef 获批且至少一个可合法创建 PK 的 08/17 分支已通过后启用，只能关联实际来源 |
| A-12.5 | TR-A-12.5 | API-13 / CLI | W12 | 脱敏白名单、空/失败保证、query 候选另受 A-10 门禁 | A-12.4；CLI 按实际已启用能力运行，查询样例需 A-10 |
| A-11.2 | TR-A-11.2 | API-09 Wiki | W02/W04/W08/RACE-12/14 | 已发布 Wiki 全来源 Snapshot/Ref 和正文权限 | A-11.0、B-03、B-07；适用门禁按 §9–§10 |
| A-10.W | TR-A-10.W | API-08 Wiki 分支 | W08/W09/W10/RACE-12/12B/14 | 派生 Wiki 最终全源校验与 Raw/Wiki 公平预算 | A-10、A-11.2、B-07；Wiki 搜索；组配置需要 Dense 时另需 A-10.D |
| C-00.R | TR-C-00.R | API-14/09 Raw；批准后的 Raw 写 | W04 | Raw 字段白名单和启用记录 | A-05.1；只读已获准的 Raw 子集；写按钮须 A-05.2 相关 API 独审 |
| C-00.W | TR-C-00.W | API-04～07/09 已批准 Wiki | W04/W08 | Wiki 契约与安全状态，等后端独审 | B-07、A-11.2；适用门禁按 §9–§10 |
| C-02.R | TR-C-02.R | API-14/09 Raw 及获准操作 | W04/W06 | 只显示准许字段和 ACL 拒绝 | C-00.R、C-01；适用门禁按 §9–§10 |
| C-02.W | TR-C-02.W | 已启用 Wiki API | W04/W08/W09 | 审核/发布与撤销后不可见 | C-00.W、C-01；适用门禁按 §9–§10 |
| C-04.R | TR-C-04.R | API-08/09/14 和获准 Raw | W04/W06/W07/W12 | 独立环境 E2E 与越权/撤销对照 | C-02.R、C-03；适用门禁按 §9–§10 |
| C-04.W | TR-C-04.W | 已批准 Wiki + A-10.W | W04/W08/W09/RACE-12/12B | 来源失效后 UI 无旧内容，可选门禁 | C-02.W、C-04.R、A-10.W；可选 Wiki 界面交付，独立验收 |

### 6.1 WP-04 权限验收

逐项沿用 [WP-04 V0.2-R1 §8](../design/P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.2-R1.md)。各项以原 fixture 的独立 Principal/权限域执行，先用单元验证规则，再用指定通道收集权威证据；纯组件探针不证明 HTTP 或事务效果。对写入、权限撤销和锁等待，独立读回正负例中的业务副作用；对读路径检查泄露、脱敏后的 Audit 和网络响应。A58/A59 条件用例不启用当前生成入口。Prompt injection 使用合成非执行内容检查文档数据与控制策略的边界，生成关停场景验证零调用，真实生成另行授权。

| WP-04 ID | 合成夹具/前置 | 操作 | 断言 | 依据 | 状态 | 主要验收层 |
|---|---|---|---|---|---|---|
| `P04-A01` | employee/finance 映射完整，all 来源有效，有 evidence:read | API-09 读取 all 证据 | ALLOW，返回获准摘录 | D-03、§4.3，普通角色读取 all | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A02` | admin/tech 仅有管理映射，all 证据存在 | API-09 读该证据 | 404 NOT_FOUND_OR_NOT_VISIBLE | D-02，admin 不自动获取正文 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A03` | employee/hr 有 evidence:read，DEP-002 存在 | API-09 读 DEP-002 证据 | 404 NOT_FOUND_OR_NOT_VISIBLE | D-03，部门 hr 不能替代角色 hr | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A04` | 隔离 fixture 选 D03-A，hr/tech 有 evidence:read，DEP-002 状态有效 | API-09 读 DEP-002 证据 | ALLOW，正文通过 | D03 角色限定候选 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A05` | manager/finance 有 evidence:read，HR-008 有效 | API-09 读 HR-008 | ALLOW，正文通过 | D-03，manager+hr 角色同维 OR | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A06` | employee/hr 有 evidence:read，HR-008 存在 | API-09 读 HR-008 | 404 NOT_FOUND_OR_NOT_VISIBLE | D-03，普通员工不命中角色 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A07` | manager/tech 有 evidence:read，DEP-001 有效 | API-09 读 DEP-001 | ALLOW，正文通过 | D-03，部门和角色同时满足 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A08` | hr/tech 有 evidence:read，DEP-001 有效 | API-09 读 DEP-001 | ALLOW，正文通过 | D-03，tech 部门内 hr 有匹配角色 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A09` | employee/finance 有 evidence:read，DEP-001 存在 | API-09 读 DEP-001 | 404 NOT_FOUND_OR_NOT_VISIBLE | D-03，部门未命中 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A10` | employee/admin-dept 有 evidence:read，AT-003 有效 | API-09 读 AT-003 | ALLOW，正文通过 | D-03，来源内部部门 OR | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A11` | employee/tech 有 evidence:read，DEP-003 存在 | API-09 读 DEP-003 | 404 NOT_FOUND_OR_NOT_VISIBLE | D-03，仅 tech 不可读 admin-dept | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A12` | D07A-A fixture，employee/hr 有 metadata 操作许可且 DEP-002 元数据可见、正文不可见 | API-14 请求包含该记录的授权页 | ALLOW，仅白名单投影 | WP-03 API-14，正文权限独立 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A13` | employee/hr 元数据可见且有 evidence:read，DEP-002 正文不可见 | API-09 读 DEP-002 证据 | 404 NOT_FOUND_OR_NOT_VISIBLE | D-03，正文不可作拒答证据 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A14` | admin/admin-dept 只有管理身份，DEP-003 存在 | API-09 读 DEP-003 | 404 NOT_FOUND_OR_NOT_VISIBLE | D-02，角色 admin 不等于部门 admin-dept | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A15` | employee/tech 有 evidence:read，来源角色 allow-set=[] 且部门命中 | API-09 读该证据 | 404 NOT_FOUND_OR_NOT_VISIBLE | §4.2，空角色集合 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A16` | P1 已认证，有 evidence:read，权威服务正常，但受限来源所需 department 映射缺失 | API-09 读该来源证据 | 404 NOT_FOUND_OR_NOT_VISIBLE | 冻结 API §10.1，已认证但不能证明可见 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A17` | employee/tech 有 evidence:read，已发布 Wiki 来源为 all 与 hr，hr 来源仅授权 hr 角色 | API-09 读该 Wiki 证据 | 404 NOT_FOUND_OR_NOT_VISIBLE | §4.4，一份来源无权即拒绝 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A18` | hr/hr 有 evidence:read，可读 all 和 hr，Wiki 已发布且快照、代次、时效均通过 | API-09 读该 Wiki 证据 | ALLOW，返回获准摘录 | §4.4，全部来源通过 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A19` | P1 具有 document_reviewer 和同一 pending_review DV 正文权，独立性之外前置门禁均通过，creator=P1 | API-15 审核该 DV | 403 ACCESS_DENIED，无审核事件 | L-008，reviewer 与 DV creator 分离 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A20` | P1 具有 document_publisher 和该 approved DV 正文权，另一主体已合法审核，其他发布前置门禁均通过，creator=P1 | API-16 发布该 DV | 403 ACCESS_DENIED，无发布事件 | L-008，publisher 与 creator 分离 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A21` | P1 有审核、发布与正文权，creator=P0，两个接口的其他前置均通过 | P1 先 API-15 批准，再以正确 revision 调用 API-16 | ALLOW，两个事件 actor 均为 P1 | L-008，reviewer 可等于 publisher | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A22` | P1 有 API-19 操作与正文权，DV.creator=P0，Inventory.creator=P1，双 CAS 可通过 | API-19 审核该 Inventory | 403 REVIEWER_NOT_INDEPENDENT，无新 Attestation | 冻结 API §4/7，独立于 Inventory creator | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A23` | P1 有 API-21 操作与关系两端正文权，目标 DV creator=P1，Scope 当前未审且 CAS 可通过 | API-21 审核该 Scope | 403 ACCESS_DENIED，无 ScopeReviewEvent | 冻结 API §2.2/6，独立于目标 DV creator | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A24` | 仅 admin 身份的 P1 已认证，Wiki 查询入口测试可达，fixture 明确没有 lab:search:execute | 在操作鉴权层评估 API-08 | DENY，检索未启动 | D-02，管理身份不自动获得检索操作权 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A25` | 生成层未批准，D-API10-01 仍待决 | 验证 API-10 禁用分支的 provider 调用记录 | 模型调用次数为 0 | L-007 D-14，禁用响应候选在 A58 单列 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A26` | employee/tech 已认证，fixture 的场景及正文对象可见，但明确没有 evaluator operation capability | API-17 请求该场景 | 403 ACCESS_DENIED | 冻结 API §10.1/10.2，只测试操作缺失 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A27` | 受控 evaluator 有操作能力，但所请求场景未授权该 Principal | API-17 请求该场景 | 404 NOT_FOUND_OR_NOT_VISIBLE | WP-03 API-17，场景可见性独立 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A28` | P1 原有权，撤销已经提交且 mapping version/hash 已更新，旧决策在测试输入中存在 | 响应前复核并请求复用旧 CapabilityDecision | 旧判定不可复用 | §7.3，按当前权威数据判定 | `Not Run` | 单元/组件；暴露路径另做 HTTP |
| `P04-A29` | D08 待裁定，fixture 请求启用 admin+employee 混合映射 | 检查角色配置启用门禁 | 混合配置停用 | D-02/D-03，未提前启用额外规则 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A30` | P1 有 lab:wiki:review 和全部来源正文权，合法 valid 候选由 P1 创建，无获批例外 | API-06 审核该候选 | 403 ACCESS_DENIED，无审核事件 | WP-03 API-06，独立于 Build creator | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A31` | P1 有 API-19 capability 与正文权，DV.creator=P1，Inventory.creator=P2≠P1，双 CAS 可通过 | API-19 审核 Inventory | 403 REVIEWER_NOT_INDEPENDENT，无新 Attestation | 冻结 API §4/7，独立于 DV creator | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A32` | employee/tech 有 evidence:read，来源部门 allow-set=[] 且角色命中 | API-09 读取该来源证据 | 404 NOT_FOUND_OR_NOT_VISIBLE | §4.2，空部门集合 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A33` | P1 有 evidence:read，role_set={employee, manager}，department_set={finance}，HR-008 有效 | API-09 读取 HR-008 | ALLOW，正文通过 | D-03，同维多角色正向 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A34` | P1 为 employee/{tech,finance}，有 evidence:read，DEP-001 有效 | API-09 读取 DEP-001 | ALLOW，正文通过 | D-03，同维多部门正向 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A35` | P1 为 manager/{tech,admin-dept}，完整权威目录与两来源策略可证，P1 有 lab:wiki:build；两源均允 manager 且其余构建门禁满足 | API-04 构建含 tech 和 admin-dept 各一来源的 Wiki | ALLOW，生成候选与完整 Snapshot/Ref | §4.4，多部门构建正向；发布见 A46 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A36` | 单部门 P1=employee/tech，有 evidence:read；Wiki 已合法发布，tech 与 admin-dept 各一来源且代次可服务 | API-09 读 Wiki 证据 | 404 NOT_FOUND_OR_NOT_VISIBLE | §4.4，单 tech 缺另一来源 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A37` | P1 原可读全部来源，某来源授权已撤销且权威事务已提交 | API-09 定向读取该 Wiki 证据 | 404 NOT_FOUND_OR_NOT_VISIBLE | §7.3，来源撤销后的对象不可见 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A38` | 认证主体为 P0=employee/finance；隔离 fixture 的 Header 自定义 principal=P1 仅作为不受信输入传递 | 检查认证上下文到 Principal 的绑定 | Principal 始终为 P0 | 冻结 API §10.1，Header 不可覆盖 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A39` | P0 已认证，有 API-15 操作许可；只允许固定字段的审核请求含额外 Body 字段 role=hr | API-15 请求 DTO 解析 | 400 VALIDATION_ERROR，无审核写入 | WP-03 API-15/通用严格解析候选，Body 不能授予角色 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A40` | 认证主体 P0=employee/finance，持有 evidence:read，路径指向技术部证据；Query 的 department=tech 被测试适配器按不受信元数据忽略 | 用服务端 Principal 评估 API-09 的目标 | 404 NOT_FOUND_OR_NOT_VISIBLE | 冻结 API §10.1，Query 不可改部门；不定新参数 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A41` | P0 有 API-14 元数据操作许可；URL Query 含白名单外 access_scope=all | API-14 参数严格解析 | 400 VALIDATION_ERROR | WP-03 API-14，不接收额外过滤字段 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A42` | employee/finance 已认证且有 API-18 operation capability，DEP-002 元数据可见但正文不可见 | API-18 对该 DV 提交结构正确的请求 | 404 NOT_FOUND_OR_NOT_VISIBLE，无 Inventory | 冻结 API §10.1/10.2，正文可见性先行 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A43` | hr/hr 已认证，权威正文策略允许读 DEP-002，但不具备 lab:claim-inventory:create | API-18 对该 DV 提交结构正确的请求 | 403 ACCESS_DENIED，无 Inventory | 冻结 API §10.1/10.2，独立可见 fixture | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A44` | 请求无有效服务端 Principal，路由和请求结构有效 | API-09 请求可寻址证据 | 401 PRINCIPAL_REQUIRED | 冻结 API V0.2 §1.3，缺认证 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A45` | P1 已认证，有 evidence:read，请求有效，但权威策略存储不可用 | API-09 请求证据 | 503 DEPENDENCY_UNAVAILABLE | 冻结 API 错误语义，依赖故障不冒充权限拒绝 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A46` | P2 为 hr/{tech,admin-dept}，完整权威闭包已验证，两源均允 hr，有 lab:wiki:publish；Build 的校验、审核、CAS 和索引门禁均通过 | API-07 发布含两个来源的候选 | ALLOW，原子发布并写唯一事件 | §4.4/§7.3，多部门发布正向 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A47` | 完整有效主体集合恰为 tech-only、admin-dept-only 两个合规主体，两来源角色条件可满足但无主体同时满足部门要求 | 调用 API-04 的全来源授权前置判定 | 拒绝构建，无候选／NEEDS_CONTRACT_CLARIFICATION | §4.4，证明交集为空；HTTP/业务码未冻结 | `Not Run` | 单元/组件；暴露路径另做 HTTP |
| `P04-A48` | 权威服务可用，但无法证明候选所需的一部分 Principal 映射闭包完整 | 调用 API-04 的全来源授权前置判定 | 拒绝构建，交集未知／NEEDS_CONTRACT_CLARIFICATION | §4.4，不能按局部集合判空或放行 | `Not Run` | 单元/组件；暴露路径另做 HTTP |
| `P04-A49` | P1 有 search capability 与已知 topic 可见权，明确命中 unavailable TopicGeneration，没有独立对象不可见条件 | API-08 请求该指定 topic | 423 RESOURCE_NOT_READY | 冻结资源未就绪错误，区别于 A37 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A50` | 撤销事务持排他 Guard 并写入但未提交；P1 原可读，读取在最终共享 Guard 阶段等待；barrier 后先提交撤销 | 继续 API-09 的最终与响应权限复核 | 404 NOT_FOUND_OR_NOT_VISIBLE | §7.3，验证确有等待和无旧正文泄漏 | `Not Run` | 真实 MySQL 并发 + HTTP/组件 |
| `P04-A51` | 可信认证 P0 对公开证据有 evidence:read；代理按已选忽略策略剥离伪造 principal Header，目标和其他门禁合法 | API-09 读取公开证据 | ALLOW，审计主体为 P0 | §3.3，真实主体可授权时不一概 DENY | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A52` | admin 具有独立、仅限 fixture 的目标元数据可见权，缺 lab:document:read-metadata | API-14 列表 | 403 ACCESS_DENIED | §5.1.2，可见层与操作权独立 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A53` | employee/tech 已认证，给定 approvedScenarioId 的场景对其不可见 | API-17 请求该场景 | 404 NOT_FOUND_OR_NOT_VISIBLE | §5.1.2，隐匿对象优先于操作拒绝 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A54` | 已存在候选，但当前完整有效主体集合无一通过全部来源，测试限定发布授权阶段 | 调用 API-07 全来源授权前置判定 | 拒绝发布，无发布事件／NEEDS_CONTRACT_CLARIFICATION | §4.4，已证实空集的发布码待澄清 | `Not Run` | 单元/组件；暴露路径另做 HTTP |
| `P04-A55` | P1 为 employee/{tech,admin-dept}，有 evidence:read，两来源角色均允许 employee，Wiki 已合法发布、代次可服务 | API-09 读这份 Wiki 证据 | ALLOW，返回获准摘录 | §4.4，双部门主体读正向 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A56` | P1 仅 employee/admin-dept，有 evidence:read；与 A36 相同的已发布可服务 Wiki | API-09 读 Wiki 证据 | 404 NOT_FOUND_OR_NOT_VISIBLE | §4.4，单 admin-dept 同样无权 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A57` | 隔离 fixture 注入历史 Wiki 指针，完整当前主体集合无人能通过全部来源，P1 有 evidence:read | API-09 定向读 Wiki 证据 | 404 NOT_FOUND_OR_NOT_VISIBLE | §4.4，残旧指针不可放行 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A58` | D-API10-01 的 423 禁用响应候选后来获批准，fixture 的认证和操作许可均通过，生成仍关闭 | API-10 检验已批准的禁用响应分支 | 423 RESOURCE_NOT_READY | D-API10-01，条件用例，无现行响应推定 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A59` | 仅在生成层与请求契约另行获批的 fixture 内，P1 有 lab:qa:execute，但指定正文证据不可见 | API-10 读取指定受限证据的前置对象判定 | 404 NOT_FOUND_OR_NOT_VISIBLE | §5.1.2，正文门禁先于生成 | `Not Run` | 单元/组件；暴露路径另做 HTTP |
| `P04-A60` | P1 有 lab:document:version:create，API-02 的修订处理明确需读取旧正文且 P1 不可读 | API-02 提交该修订 | 404 NOT_FOUND_OR_NOT_VISIBLE，无新版本 | §5.1.2，旧正文分支不得绕过 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |
| `P04-A61` | 撤销事务被注入权威更新失败，已经写入部分候选状态但未提交，闭包完整 | 验证撤销事务结束后的权威快照 | 整笔回滚，全部代次、头与 Ref 回到事务前 | §7.3，禁止部分失效 | `Not Run` | 真实 MySQL 并发 + HTTP/组件 |
| `P04-A62` | P1 有 search capability，可检索公开正文；同一可服务 topic 内有其无权读取的派生 Wiki 候选 | API-08 检索时执行最终授权过滤 | 受限 Wiki 候选不出现在响应 | 冻结 API §10.2，检索按候选授权 | `Not Run` | 真实 HTTP；写入分支加真实 MySQL |

### 6.2 WP-05 JCS、StrictJsonPrevalidator、Golden Vector 与运行证据

用 [WP-05 V0.2 R3](../design/P01_MODEL_RUNTIME_JCS_SPEC_V0.2.md) 原始 UTF-8 fixture 和预期字节/hash，Java 17、Node.js、Python 独立运行并交叉比较，收中间原始字节、完整摘要、失败类别、输入解析顺序及工具链版本。另逐条登记 RFC 8785 Appendix B、五种冻结对象、ModelRuntimeIdentity v2 两个完整 Profile、WP-05 §§8.1/8.3 剩余向量及阶段门禁。所有拒绝例零可持久化输出；F32-04 与隔离负控制分别收格点/位模式、舍入路径、最终 bytes/hash。未经批准不冻结库、候选数值 cap、依赖、模型和运行参数。Chunk token_count 与模型专属计数分离；不把本地 tokenizer 推导写成后端实际输入回执，按 L-014/WP-05 留存真实证明或标 not_reproducible。

| 向量 / Test ID | 规范入口 | 固定基准摘要 | 状态 |
|---|---|---|---|
| F32-01 | WP-05 §§5.2.2、8.3 | `[3.0, 4.0]`；`40400000,40800000`；`9a99193fcdcc4c3f`；`9d2c143dc5e2c8df311211d38cb9ed78357a179827854314aec553e5da319145` | Not Run |
| F32-02 | WP-05 §§5.2.2、8.3 | `[1e-30, 2e-30]`；`0da24260,0e224260`；`2ef9e43e2ef9643f`；`9862933ca4f722831d4a0f55b3980f9eeb94acd4f65fa02a5a8f241e8b202b03` | Not Run |
| F32-03 | WP-05 §§5.2.2、8.3 | `[-0.0, -3.0, 4.0]`；`80000000,c0400000,40800000`；`000000009a9919bfcdcc4c3f`；`2d7b6ab95364aa15b95d14aa00815e87e3ee41e8940081eba40ed5c29adac9d4` | Not Run |
| F32-04 | WP-05 §§5.2.2、8.3 | `[1.000000059604644775390625000001, 1]`；`3f800001,3f800000`；`f404353ff204353f`；`0b9c1de2ff14c9d889d6ad3c0195e7f2c9684ed1df3907ae8585c56fe8896d60` | Not Run |
| F32-04-NEGCTRL | WP-05 §§5.2.2、8.3 | `[1.000000059604644775390625000001, 1]`；`3f800000,3f800000`；`f304353ff304353f`；`7cb5f8c71cacaf4bfe2dc09b040ae0b3ad1bcc3850a57a49abd1e16fe8f9aa5e` | Not Run |
| F32-05 | WP-05 §§5.2.2、8.3 | `[1.000000059604644775390625, 1]`；`3f800000,3f800000`；`f304353ff304353f`；`7cb5f8c71cacaf4bfe2dc09b040ae0b3ad1bcc3850a57a49abd1e16fe8f9aa5e` | Not Run |
| F32-06 | WP-05 §§5.2.2、8.3 | `[1.000000059604644775390624999999, 1]`；`3f800000,3f800000`；`f304353ff304353f`；`7cb5f8c71cacaf4bfe2dc09b040ae0b3ad1bcc3850a57a49abd1e16fe8f9aa5e` | Not Run |
| F32-07 | WP-05 §§5.2.2、8.3 | `[1e-60, 1]`；`00000000,3f800000`；`000000000000803f`；`22b6f43bd8d27738d3213f29e96b62d01d9d6c0ab4f9732aaae803186f51eab7` | Not Run |
| F32-08 | WP-05 §§5.2.2、8.3 | `[1e-45, 2e-45]`；`00000001,00000001`；`f304353ff304353f`；`7cb5f8c71cacaf4bfe2dc09b040ae0b3ad1bcc3850a57a49abd1e16fe8f9aa5e` | Not Run |
| F32-09 | WP-05 §§5.2.2、8.3 | `[-1e-45, 3.4e38]`；`80000001,7f7fc99e`；`000000000000803f`；`22b6f43bd8d27738d3213f29e96b62d01d9d6c0ab4f9732aaae803186f51eab7` | Not Run |
| F32-10 | WP-05 §§5.2.2、8.3 | `[0, -0.0]`；拒绝：ZERO_NORM；—；— | Not Run |
| F32-11 | WP-05 §§5.2.2、8.3 | `[1e-60]`；拒绝：ZERO_NORM；—；— | Not Run |
| F32-12 | WP-05 §§5.2.2、8.3 | `[3.5e38, 1]`；拒绝：BINARY32_OVERFLOW；—；— | Not Run |
| F32-13 | WP-05 §§5.2.2、8.3 | `[NaN]`；拒绝：JSON_GRAMMAR；—；— | Not Run |
| F32-14 | WP-05 §§5.2.2、8.3 | `[Infinity]`；拒绝：JSON_GRAMMAR；—；— | Not Run |
| F32-15 | WP-05 §§5.2.2、8.3 | `[-Infinity]`；拒绝：JSON_GRAMMAR；—；— | Not Run |
| F32-16 | WP-05 §§5.2.2、8.3 | `[]`；拒绝：DIMENSION_ZERO；—；— | Not Run |
| F32-17 | WP-05 §§5.2.2、8.3 | `[1]`，期望维度 2；拒绝：DIMENSION_MISMATCH；—；— | Not Run |
| F32-18 | WP-05 §§5.2.2、8.3 | 仅测长度函数，dimension=4097，候选 cap=16384；拒绝：BYTE_LIMIT，分配前；—；— | Not Run |
| F32-19 | WP-05 §§5.2.2、8.3 | 仅测 checked 乘法函数，dimension=2^62；拒绝：LENGTH_OVERFLOW；真实正常入口已由安全整数约束拦截；—；— | Not Run |
| JCS-RFC-01 | WP-05 §§7–8.3 | RFC 8785 object/whitespace；紧凑序列化、递归对象属性排序 | Not Run |
| JCS-RFC-02 | WP-05 §§7–8.3 | RFC 8785 strings；引号、反斜线、控制字符和 Unicode 字符串 | Not Run |
| JCS-RFC-03 | WP-05 §§7–8.3 | RFC 8785 property ordering；非 ASCII 与补充平面字符的 UTF-16 code unit 排序 | Not Run |
| JCS-RFC-04 | WP-05 §§7–8.3 | RFC 8785 numbers；-0、指数形式、浮点边界和 ECMAScript 数字序列化 | Not Run |
| JCS-P01-01 | WP-05 §§7–8.3 | SourceMappingManifest v3；八个数组全出现、空数组、null 与缺失区分 | Not Run |
| JCS-P01-02 | WP-05 §§7–8.3 | TopicMappingManifest v1；多 mapping_id 排序、重复 mapping_id 拒绝、no-op hash 稳定 | Not Run |
| JCS-P01-03 | WP-05 §§7–8.3 | BuildSourceSnapshot v3；双输入快照、多个来源、来源项排序和根 hash | Not Run |
| JCS-P01-04 | WP-05 §§7–8.3 | ClaimInventory v2；空章节、claim 数量、offset 和数组排序 | Not Run |
| JCS-P01-05 | WP-05 §§7–8.3 | AmendmentScope v2；source/target inventory 引用、Scope hash 与 review event 解耦 | Not Run |
| JCS-P01-06 | WP-05 §§7–8.3 | Hash dependency chain；inventory/scope → source_mapping_hash → build_source_snapshot_hash，无循环引用 | Not Run |
| JCS-NEG-01 | WP-05 §§7–8.3 | duplicate key；普通重复 key、转义后等价 key、第一次值为 null 的重复 key | Not Run |
| JCS-NEG-02 | WP-05 §§7–8.3 | invalid Unicode/UTF-8；malformed UTF-8、unpaired surrogate | Not Run |
| JCS-NEG-03 | WP-05 §§7–8.3 | unsafe number；超安全整数、非 schema 允许的数值类型、NaN/Infinity | Not Run |
| JCS-NEG-04 | WP-05 §§7–8.3 | schema violation；缺字段、额外字段、null/缺失混淆、错误类型 | Not Run |
| JCS-NEG-05 | WP-05 §§7–8.3 | array violation；排序键重复、数组未按冻结键排序、成员重复 | Not Run |
| JCS-NEG-06 | WP-05 §§7–8.3 | hash format；大写 hash、长度错误、非十六进制字符 | Not Run |
| JCS-01 | WP-05 §9.2 | RFC 8785 标准向量 | Not Run |
| JCS-02 | WP-05 §9.2 | 五类冻结 Manifest schema 的 canonical bytes/hash | Not Run |
| JCS-03 | WP-05 §9.2 | UTF-16 property sorting | Not Run |
| JCS-04 | WP-05 §9.2 | array schema sort key 与重复键拒绝 | Not Run |
| JCS-05 | WP-05 §9.2 | duplicate key，包括 null-first 和 escaped duplicate | Not Run |
| JCS-06 | WP-05 §9.2 | Unicode、严格 UTF-8 和 unpaired surrogate | Not Run |
| JCS-07 | WP-05 §9.2 | IEEE-754、安全整数、数字边界 | Not Run |
| JCS-08 | WP-05 §9.2 | UTF-8 无 BOM、无尾随换行、lowercase SHA-256 | Not Run |
| JCS-09 | WP-05 §9.2 | Java/Node/Python 跨语言字节级一致性 | Not Run |
| JCS-10 | WP-05 §9.2 | hash dependency chain 无循环引用 | Not Run |
| PVAL-01 | WP-05 §§7.4、8.3 | {"t":[{"x":1,"x":2}]}；DUPLICATE_KEY | Not Run |
| PVAL-02 | WP-05 §§7.4、8.3 | {"t":{"x":1,"\u0078":2}}；DUPLICATE_KEY | Not Run |
| PVAL-03 | WP-05 §§7.4、8.3 | {"t":{"x":null,"x":1}}；DUPLICATE_KEY | Not Run |
| PVAL-04 | WP-05 §§7.4、8.3 | {"t":"\uFDD0"}，另测同字符直接 UTF-8、属性名 "\uFFFF"、补充平面 "\uDBFF\uDFFF"；NONCHARACTER | Not Run |
| PVAL-05 | WP-05 §§7.4、8.3 | UTF-8 hex 22c0af22；UTF8_INVALID | Not Run |
| PVAL-06 | WP-05 §§7.4、8.3 | {"t":"\uD800"}，另测仅低位 surrogate 属性名；UNPAIRED_SURROGATE | Not Run |
| PVAL-07 | WP-05 §§7.4、8.3 | {"n":9007199254740992}；INTEGER_RANGE | Not Run |
| PVAL-08 | WP-05 §§7.4、8.3 | {"n":9007199254740991.1}；INTEGER_NOT_EXACT，禁止以 binary64 判整 | Not Run |
| PVAL-09 | WP-05 §§7.4、8.3 | {"n":01}；JSON_GRAMMAR | Not Run |
| PVAL-10 | WP-05 §§7.4、8.3 | {"n":"1"}，另测 {"n":1,"extra":true}；SCHEMA_INVALID | Not Run |
| PVAL-11 | WP-05 §§7.4、8.3 | {"t":null} 与 {}；另测非空 n 收到 null；前者接受且 canonical bytes 为 {"t":null}，后两者 SCHEMA_INVALID | Not Run |
| PVAL-12 | WP-05 §§7.4、8.3 | validate 已复制的 {"n":1} 后把源缓冲中的 1 改为 2，随后请求 canonicalize；另用不同 bytes/Profile 作为覆盖参数；封装输出仍为 {"n":1}；覆盖入口拒绝，INPUT_SOURCE_MISMATCH | Not Run |
| PVAL-13 | WP-05 §§7.4、8.3 | UTF-8 hex efbbbf7b7d；BOM | Not Run |
| PVAL-14 | WP-05 §§7.4、8.3 | RFC Profile 的 1e309、-1e-400 与 0.1；BINARY64_OVERFLOW；canonical 0；canonical 0.1 | Not Run |
| PVAL-15 | WP-05 §§7.4、8.3 | 按候选预算制造 8 MiB+1、65 层、129 字节合法数字、1,048,577 个字符串标量的独立输入；依次 MAX_BYTES、DEPTH_LIMIT、NUMBER_TOKEN_LIMIT、STRING_LIMIT | Not Run |
| PVAL-16 | WP-05 §§7.4、8.3 | {"n":9007199254740991} 与 {"n":1e0}；接受，canonical n 分别为精确上界和 1 | Not Run |
| PVAL-17 | WP-05 §§7.4、8.3 | {"t":"\uD83D\uDE00"}，另测直接编码的同一标量；接受，两组 UTF-8 canonical bytes 相同 | Not Run |


### 6.3 WP-06 封存与恢复

在未来获批的独立 Windows/NTFS Lab 依 [WP-06 V0.4 §§11、15.2](../design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.4.md) 预置 staging/sealed/quarantine、ACL、独立 append-only ledger、可审计提交者与验证者。每个场景独立 seal_id；按原故障边界由获准 fixture 注入，进程重启后以独立读者复算 manifest/引用闭包、Record/Marker/ledger 一致性、权限和恢复。无获批的证据模式保持关闭；不使用 Gold 或 Vault。保留原始故障、独立读回和调查前/后的摘要。

| WP-06 ID | 步骤/故障边界 | 必须看到的结果 | 状态 |
|---|---|---|---|
| SEAL-FT-01 | 两个提交者并发申请同一 seal_id | 仅一个登记成功；另一个拒绝；账本无重复 ID/分叉 | Not Run |
| SEAL-FT-02 | LedgerRecord 写入中途终止进程 | 无完整 Record/Marker 时不可消费；临时残片隔离 | Not Run |
| SEAL-FT-03 | Record FlushFileBuffers 前后强制终止 | 重启后完整读回才可继续；不完整对象不被接受 | Not Run |
| SEAL-FT-04 | package 同卷发布前后终止 | 仅完整且摘要一致的 sealed 对象可进入下一阶段；孤儿对象隔离 | Not Run |
| SEAL-FT-05 | CommitMarker 写入或发布窗口终止 | 无有效 Marker 时不可消费；禁止覆盖残缺最终对象 | Not Run |
| SEAL-FT-06 | Marker 持久化成功但调用方未收到成功响应 | 恢复读取 Record/Marker/package 全部一致后幂等确认，不重复提交 | Not Run |
| SEAL-FT-07 | 并发账本尾更新、previous hash 分叉或重复 seal_id | 串行锁/尾校验拒绝提交；全局 fail-closed | Not Run |
| SEAL-FT-08 | 篡改、删除、截断 LedgerRecord/Marker 或 sealed 文件 | hash/清单/链校验失败，隔离且不部分消费 | Not Run |
| SEAL-FT-09 | 写者未退出或仍持有写句柄 | WRITE_FROZEN 不成立，禁止复制与发布 | Not Run |
| SEAL-FT-10 | ACL 撤销后原运行主体尝试重新打开写句柄 | 写入失败；句柄门禁仍有效；否则测试失败并停止启用 | Not Run |
| SEAL-FT-11 | 快照复制期间源变化、reparse point 或硬链接 | 检测差异/危险对象，整包隔离 | Not Run |
| SEAL-FT-12 | 发布后篡改、模拟断电重启并从 checkpoint 恢复 | 只接受完整一致的提交切点；不覆盖历史；异常整包隔离 | Not Run |

---

## 7. 测试夹具、数据与环境要求

### 7.1 允许的测试数据

- 只使用负责人接受的 P01-03 V0.3-R2 开发集及明确批准的合成 fixture。
- 对 Unicode、哈希、时间、权限、映射、Scope、并发和失败注入，优先使用小型、可人工核验的合成数据。
- 每份 fixture 记录 fixture_id、来源、版本、原始 SHA-256、生成脚本 Commit、是否合成、允许用途和清理策略。
- 不把 P01-03 已接受的两个残余边界问题伪称为已修复；需要覆盖时应按原风险说明构造独立负例。
- 正式测试集、正式题目、Gold、含答案的原始输出和受限 Vault 数据不属于本阶段可访问 fixture。

### 7.2 真实数据库测试前置条件

Java 最小落位：JUnit 5 参数化/纯函数负责 L1；模块层以小型手写替身和调用计数核验错误分类；Spring Boot 集成在独立 Lab MySQL 上经 MyBatis/JDBC 验证全套实际持久化；Spring Security 可先验证过滤链和规则，再在随机应用端口以真实请求证明身份、DTO 和数据库副作用。真实 HTTP 服务线程或并发线程中的提交不会随测试方法外层 `@Transactional` 回滚。

每次运行建立 run_id 和 fixture_id，使用获准隔离 schema 或隔离键域；捕获清理前证据，按批准策略释放全部事务、清理临时数据/文件，再用独立连接核验无孤儿残留。清理失败独立记录、隔离 fixture、终止后续共享运行。E2E 仅部署必要组件，使用隔离开发数据和真实鉴权；模拟输出只记组件证据。禁止把 Test Double 当作真实 MySQL/HTTP，不要求新增基础设施。

真实 MySQL 测试必须在未来获得数据库操作专项授权后执行，且仅限独立 Lab 数据库。至少固定：
- MySQL 精确版本、InnoDB、页大小/ROW_FORMAT、SQL mode、隔离级别；
- schema/DDL SHA、字符集/排序规则、WP-02 全部 63 表及 129 条 FK、对应父唯一键/索引、CHECK 实际状态。迁移分批保留引用依赖，字典元数据按父子列顺序、类型/排序规则和相关父锁取证。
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
| run_id / fixture_id | 执行身份、隔离 schema 或键域、清理前后及失败记录 |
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
| W01–W12 | V0.2 已恢复原定义、累积索引与可执行入口 | 全部沿用冻结 Not Run；W11 当前 N/A / Not Run（生成层未批准） |
| W05/W08/W09 累积补丁 | 已纳入子项索引 | Not Run |
| RACE-01～RACE-17 | 已补齐冻结步骤、子场景及可观察证据 | Not Run |
| RACE-15-D | 已建立独立补充协议 | Not Run，非阻断补充项 |
| API-01～21 | 已分别核对 WP-03 §§3、4.1、4.4 | 真实 HTTP/API Not Run；关闭路径不执行成功测试 |
| MySQL DDL/事务/并发 | 已定义层级与证据要求 | Not Run，需单独数据库授权 |
| 模型/Embedding/生成 | 已定义前置门禁 | Not Run；W11 N/A / Not Run |
| Gold 隔离 | 仅设计审查 | 不访问 Gold；真实访问验证待负责人决定 |

---

### 8.3 性能、候选、Token 与费用证据

| 字段 | 取数方法 |
|---|---|
| sample_count、run_id、fixture_id、group、variant | 对每个 C/D 配对输入保存次数；注明环境、数据规模、并发数、模型/配置摘要、候选和上下文预算；排除项及原因可重查 |
| timing_scope、cold_start、warm_up、latency_method | 明确领取请求到响应的端到端时钟及检索/依赖分段，时钟单调；冷启动与预热分桶，记录样本策略、时区和预热轮数 |
| p50_ms、p95_ms、p99_ms | 明确分位算法和采样量，分别提供成功、失败与超时计数和延迟分布；无足量样本保留未知与原样本量 |
| k_total、raw_candidate_count、wiki_candidate_count | 分段记录请求预算、初筛、融合去重、最终候选；固定 C/D 首轮总上限 5，保存同一过滤器和模型配置 |
| token_usage | 结构含证据来源、模型 digest、输入/输出、attempt、可复现等级。分别记录 Chunk 计数、Lab tokenizer 派生量、真实后端回执和缺失原因；未知用 null，不记 0；证据不足按 WP-05/L-014 标 not_reproducible，不用于正式可复现实验比较 |
| cost_estimate | 记录费率版本/币种、适用 Token、估算口径和未知原因；累计失败、超时与重试调用，分别保存物理尝试和逻辑请求，未知不估成零 |
| result/error、retry_count、resource | 成功/失败/超时、限流/降级分开；保存 CPU/RAM/显存、I/O、原始证据位置及摘要 |

未批准阈值保留待决，只有冻结或负责人明确批准的阈值才能作验收断言。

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
| W08-O01 | RACE-04 独立原始步骤/断言来源 | 已关闭（文档来源查证） | §4.2 恢复冻结 V0.2.4 Patch 原步骤；真实索引故障仍 Not Run |
| W08-O02 | MySQL 实际版本、隔离级别、锁超时、DDL 配置 | 待 P01 环境/实施前复核与 DB 专项授权 | 仅定义记录字段，不假设历史环境值 |
| W08-O03 | JCS 实现库/版本及 Golden Vector | WP-05 V0.2 R3 规格已接受；候选实现、上游门禁及真实验证仍待 | §6.2 已追踪；组合验证和独立预期文件仍需授权/复核 |
| W08-O04 | 模型版本/tokenizer/digest/推理后端 | WP-05 V0.2 R3 规格已接受；模型选型、安装与运行仍待独立批准 | L-014 后端真实 Token 证据限制保留；模型测试 Not Run |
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
- [x] 恢复 RACE-01～RACE-17 冻结交错及补充编号；RACE-04 固定到冻结原件，W08-O01 文档问题关闭。
- [x] 单独定义 RACE-15-D 非阻断补充测试协议，不修改冻结矩阵。
- [x] 明确单元、集成、API/HTTP、权限、JCS、真实 MySQL、并发、事务、故障注入、模型、性能和安全测试层级。
- [x] 明确开发集/正式测试集/Gold 的隔离边界与未授权限制。
- [x] 定义 PASS/FAIL/BLOCKED/NOT RUN/N/A 及原始证据要求。
- [x] ChatGPT（03）独立审查并完成定向修订复核；固定审查对象及结论见 `docs/reviews/WP-08_CHATGPT_INDEPENDENT_REVIEW_V0.2.md`。
- [x] 负责人于 2026-12-07 明确验收 WP-08 V0.2 正式版本。
- [x] 本次文档修订边界内无 P02、数据库、模型、Gold 或正式 OA 操作。

**当前状态：WP-08 V0.2 FORMALLY ACCEPTED — OWNER ACCEPTANCE RECORDED 2026-12-07。** 本文件完成只表示测试策略和验收矩阵编制，不表示 W01–W12、RACE-01～17 或 RACE-15-D 已执行或通过。P02、真实数据库、模型、Gold 和正式 OA 均未获本文件授权。
