# P01-04｜WP-01 MVP 总体模块架构与实施边界 V0.2

- **任务阶段**：P01-04｜MVP 实施规格编制
- **工作包**：WP-01｜总体模块与实施边界
- **版本状态**：V0.2 Candidate；P01-05 定向一致性修订稿，待负责人验收；不是冻结架构
- **修订日期**：2026-12-08
- **修订基线**：V0.1 Blob `3a7c0ab30cb797656791f2ba89c340b1684fb934`，保留原件不覆盖
- **修订依据**：P01-02 V0.2.7、WP-02～WP-09 当前有效规格及 P01-05 跨工作包核验
- **编制日期**：2026-12-06
- **适用仓库**：OA-Knowledge-Lab（独立私有实验仓库）
- **任务分支**：docs/p01-04-implementation-spec
- **授权依据**：L-011
- **P01-02 冻结基线**：docs/p01-02-contract-v09 @ 0bc14643f50d946971715ecdc9349a59d7d65605
- **P01-03 接受基线**：fix/p01-03-v03-r2 @ 8120745c11c132034f3c2075398b558f92d0aac0

> 本文将既有技术契约和 R08 候选研究转化为模块边界与数据流说明，不新增技术选型、不修改冻结契约、不代表任何软件或组件已安装、已实现或已测试。

---

## 1. 编制依据与版本规则

### 1.1 规范性输入

| 输入 | 固定来源 | 本文用途 |
|---|---|---|
| P01-02 主技术契约 | V0.2 + V0.2.1～V0.2.7 累积版本；V0.2.7 固定 HEAD 0bc14643f50d946971715ecdc9349a59d7d65605 | 系统边界、权威数据、生命周期、并发与权限不变量 |
| P01-02 逻辑数据模型 | docs/design/P01_LOGICAL_DATA_MODEL_V0.2.7_PATCH.md，Blob SHA 02c42fc7a763d7c47b33d381ce0c52ec7aca252f；须与 V0.2～V0.2.6 累积阅读 | 领域实体、关系与逻辑职责 |
| P01-02 API 契约 | docs/contracts/P01_MINIMAL_API_CONTRACT_V0.2.7_PATCH.md，Blob SHA 8481b36c53f5fc12aca29c0e8535796a7fdfad7d；须与 V0.2～V0.2.6 累积阅读 | API-01～API-21 的外部用例边界 |
| 负责人决策 | L-007、L-008、L-009 | 保护已批准业务规则、职责分离与冻结基线 |
| R08 总体方案 | docs/research/OA_AI_R08_MVP_ARCHITECTURE_PROPOSAL.md，Blob SHA cf2f23b1c29a47013349811af7bc9395530d122a | MVP 范围、候选技术组件、P02 分批建议 |
| P01-01 环境快照 | verify/p01-env @ 49131a88e4494b1aa25cdf98d91163b1aa735a45 | 环境约束；仅代表 2026-12-05 只读检查时点 |
| P01-03 数据集 | fix/p01-03-v03-r2 @ 8120745c11c132034f3c2075398b558f92d0aac0 | 开发集输入基线；不读取或改变 Gold |

### 1.2 版本优先级

1. P01-02 V0.2.7 是负责人批准的 Frozen Baseline，但它是 V0.2～V0.2.6 的累积修订，不是独立重写。
2. V0.2.7 明确覆盖的事项以 V0.2.7 为准；未覆盖的旧规则继续有效。
3. 本文只做模块职责与依赖整理。若发现模块边界与冻结契约冲突，应登记问题并提出版本化变更，不能在本文中静默改写。
4. R08 是候选研究方案。它提出的框架、模型、组件、参数与分期安排不能自动转成已批准选型。

---

## 2. 系统目标与边界

### 2.1 系统目标

建立一个独立、可复现的 OA Knowledge Lab MVP，用于比较 Raw 检索与持久化 Wiki 编译层对多文档证据覆盖、答案正确性、引用支持和拒答质量的影响。实验组方向沿用 R08 / P01-02：

- A：不提供企业知识的通用模型基线（仅在生成层实验另行获批后执行）；
- B：Raw + BM25；
- C：Raw + Dense Retrieval；
- D：Raw + Wiki Dense Retrieval，Raw 与 Wiki 共用总候选额度。

不得预设 Wiki 必然优于 Raw RAG；必须保持知识范围、权限、模型、候选上限与上下文预算的可比性。

### 2.2 独立实验边界

- 使用独立仓库、工作目录、配置、端口、实验 schema、实验账号和模拟数据。
- 仅使用虚构或另行获准的模拟企业资料。
- 不读取、不连接正式 OA 工程、服务、配置或 oa_system。
- 不修改正式 OA Task 0、九张核心表、D-009/D-016/D-017/D-018 或其他正式决策。
- Lab 不替代正式 OA 的公文摘要与申请事由润色需求，也不得将其描述为已实现。
- 正式测试集题目与 Gold 不进入共享仓库、Wiki 编译或调参上下文。
- 服务默认仅绑定本机回环地址；实际端口与网络规则须在实施前重新核验并获准。

### 2.3 MVP 非目标

首轮不引入 GraphRAG、Redis、MQ、微服务、pgvector、Milvus、训练微调、多 Agent、ANN、复杂 Agent 工作流、缓存集群或完整 RAGFlow/FastGPT/MaxKB 部署。若 MVP 证据证明存在瓶颈，必须另提变更方案。

---

## 3. 总体逻辑架构

~~~mermaid
flowchart TB
    Client["研究 CLI / 受控模拟身份<br/>最小 Web UI（后续评估）"]
    API["Spring Boot API<br/>唯一根路径 /api/lab/v1"]
    Auth["Principal 解析与 CapabilityDecision<br/>PolicyGuard / PrincipalMappingGuard"]
    Raw["Raw 文档与版本域<br/>导入 / 规范化 / 审核 / 发布 / 撤回"]
    Claim["Claim Inventory 与 AmendmentScope<br/>Attestation / Scope Review"]
    Mapping["来源与主题映射域<br/>SourceMappingManifest v3<br/>TopicMappingManifest v1"]
    Wiki["Wiki 生命周期域<br/>Build / Validate / Review / Publish"]
    Snapshot["不可变 BuildSourceSnapshot v3<br/>BuildSourceRef 派生反向索引"]
    Retrieval["Retrieval Orchestrator"]
    Gate["时点 / 权限 / 生命周期 / Generation 门禁"]
    BM25["Lucene BM25"]
    Dense["Dense Exact Search"]
    Evidence["Evidence & Context Builder"]
    Final["响应前最终复核<br/>Principal / hash / 引用 / generation"]
    OptionalLLM["可选生成适配器<br/>须另行批准"]
    Experiment["ExperimentRun / QueryRun<br/>评分 / 原始结果 / 导出"]
    MySQL[("MySQL 权威元数据与事务状态")]
    Lucene[("Lucene 派生索引")]
    Vector[("Dense Vector 派生索引")]

    Client --> API
    API --> Auth
    API --> Raw
    API --> Claim
    API --> Mapping
    API --> Wiki
    API --> Retrieval
    API --> Experiment
    Auth --> MySQL
    Raw --> MySQL
    Claim --> MySQL
    Mapping --> MySQL
    Wiki --> Snapshot
    Wiki --> MySQL
    Snapshot --> MySQL
    Raw --> Lucene
    Wiki --> Lucene
    Raw --> Dense
    Wiki --> Dense
    Dense --> Vector
    Retrieval --> Gate
    Gate --> BM25
    Gate --> Dense
    BM25 --> Lucene
    Dense --> Vector
    BM25 --> Evidence
    Dense --> Evidence
    Evidence --> Final
    Final --> OptionalLLM
    Final --> API
    Experiment --> MySQL
~~~

**解释：**

1. Spring Boot API 是唯一外部应用入口；CLI 优先用于首轮验证，最小 Web UI 不构成当前规格阶段的前置条件。
2. MySQL 保存权威业务元数据、版本指针、策略、幂等状态、发布代次、审计和实验记录。
3. Lucene BM25 与 Dense Vector Index 是可重建派生索引，不得成为权限、生命周期、发布状态或来源完整性的权威。
4. Raw 文档是原始知识来源；Wiki 是绑定来源快照的派生知识，不具有高于来源文档的制度权威性。
5. Retrieval Orchestrator 先执行服务端时点、Principal、权限、生命周期与代次门禁，再执行检索和证据装配。
6. 可选 LLM 生成适配器仅是后续候选扩展；生成执行、供应商、模型、数据传输和预算均须单独批准。

---

## 4. 领域模块分解

| 模块 | 核心职责 | 主要逻辑实体 / 权威数据 | 主要 API | 输出 / 下游 |
|---|---|---|---|---|
| M01 客户端与实验身份入口 | 提供研究 CLI、受控模拟身份入口及后续最小 UI；不信任客户端角色字段 | ExperimentPrincipal / PrincipalMappingDomain（服务端映射） | 所有 API；身份相关尤其 API-08、API-17 | 经服务端解析的 Principal 与请求上下文 |
| M02 API 与应用编排层 | 暴露唯一 API 根路径、请求校验、用例编排、统一错误与 traceId | API 契约、请求上下文、IdempotencyRecord / Attempt | API-01～API-21 | 调用各领域服务；统一响应 |
| M03 身份、策略与 Capability 域 | Principal 映射、策略读取/变更保护、元数据/正文分离、capability 判定与撤销 | PrincipalMappingDomain、PrincipalMappingDependency、PolicyVersion、PolicyDefinition、AccessScopeBinding、ACLVersion、PolicyGuard、PrincipalMappingGuard、CapabilityDecision | 全部受保护 API；API-08/09/10、API-15～21 | 允许/拒绝决策、受影响资源与主题失效集合 |
| M04 Raw 文档与版本生命周期域 | 原始字节接收、hash 校验、规范化、章节定位、版本关系、审核、发布、撤回和有效期 | DatasetRelease、LogicalDocument、DocumentVersion、DocumentRelation、SectionVersion、DocumentReview、Raw/Canonical hash | API-01、02、03、14、15、16 | 不可变来源版本、证据定位、SourceMappingManifest 更新事件 |
| M05 Claim Inventory 与部分修订域 | Claim 清单、独立 Attestation、当前 Inventory 选择、部分修订范围提交与审核 | ClaimInventory、ClaimInventoryAttestation、AmendmentScope、ScopeReviewEvent、DocumentRelation | API-18～21 | 当前有效 Claim/Scope 投影；修订冲突或 unresolved 门禁 |
| M06 来源映射与主题映射域 | 维护来源输入权威投影、主题成员映射、版本/hash 与变更失效闭包 | SourceMappingManifest v3、TopicMappingManifest v1、SourceTopicMapping、PrincipalMappingDependency | API-01～07、15～21 的权威事务依赖 | 来源/主题版本与 hash、完整受影响 Build/topic 集合 |
| M07 Wiki 构建与发布生命周期域 | 创建候选 Build、快照、校验、审核、ready、发布、失败、stale 和历史保留 | WikiBuild、BuildSourceSnapshot、BuildSourceSnapshotEntry、BuildSourceRef、WikiContribution、TopicGeneration、SearchIndexGeneration、PublicationEvent | API-04～07 | 当前 active generation、WikiContribution 与索引重建任务 |
| M08 检索编排域 | 统一查询入口、实验组选择、候选集合、排序/去重、Raw/Wiki 融合和失败分类 | QueryRun、RetrievalCandidate、TopicGeneration、SearchIndexGeneration | API-08、API-17 | 有权限且有效的 Raw/Wiki 候选集合 |
| M09 证据与回答边界域 | 证据详情、坐标/hash 校验、上下文装配、引用核验、拒答/无答案分类、最终复核 | EvidenceAnchor、EvidenceUse、QueryInputReference、BuildSourceSnapshot | API-09、API-10 | 可复核证据、受控上下文与引用；生成能力仅在获批后启用 |
| M10 实验与运行记录域 | 实验运行配置、单题运行、候选/证据/输出记录、成本与延迟统计、受控脱敏导出；仅承载获准 DEV/Lab 范围内的运行记录 | ExperimentRun、QueryRun、RetrievalCandidate、EvidenceUse、ModelArtifact、ApprovedScenario、AuditEvent | API-11～14、API-17 | Lab 运行记录与脱敏统计；正式 Gold 评分/裁决记录不落入本域，按 WP-09 独立隔离方案另行批准 |
| M11 权威持久化与事务控制域 | 维护 MySQL 权威状态、幂等 reservation/Attempt、锁序、CAS、事务原子性和审计 | 上述权威实体；IdempotencyRecord、IdempotencyAttempt、AuditEvent | 所有写 API | 全成全败的权威状态变更 |
| M12 派生索引与模型适配器域 | 文档分块、Embedding、BM25/Dense 索引构建、索引重建与模型服务适配 | ChunkRecord、EmbeddingRecord、SearchIndexGeneration、ModelArtifact | 由 API-01～08 的后台/应用流程触发 | 可重建索引；模型调用失败状态；不持有业务权威 |

### 4.1 领域边界说明

- M04 负责 Raw 文档和不可变版本事实；M05 负责 Claim 级审核与局部修订证据；二者不能互相代替。
- M06 负责构建输入身份；M07 负责候选构建与发布输出。来源输入、主题映射、Build 工作流和发布贡献必须分离。
- M08 只编排候选检索，不自行决定权限；权限判断由 M03 的权威输入与服务端 Guard 支持。
- M09 不信任模型生成的引用；证据必须回到权威版本、哈希和坐标验证。
- M10 记录实验事实，不得成为正式测试 Gold 的共享入口。
- M11 是跨领域事务能力，不代表要将所有业务逻辑写成一个“大服务”；领域服务仍须保持职责分离。
- M12 只负责派生索引与模型适配，不可覆盖 MySQL 权威状态或绕过失效门禁。

---

## 5. 权威数据与派生数据边界

### 5.1 权威数据

MySQL 保存并裁决以下权威状态：

- LogicalDocument / DocumentVersion / DocumentRelation 的当前状态、版本、有效期、撤回和关系；
- 当前 Principal 映射、PolicyVersion / PolicyDefinition、AccessScopeBinding / ACL 及 Guard；
- ClaimInventory、Attestation、AmendmentScope、ScopeReviewEvent；
- SourceMappingManifest v3 与 TopicMappingManifest v1 的权威投影及 version/hash；
- WikiBuild 工作流、不可变 BuildSourceSnapshot、TopicGeneration 当前 active 指针；
- IdempotencyRecord / IdempotencyAttempt、PublicationEvent、AuditEvent；
- ExperimentRun / QueryRun 的实验元数据和复现记录。

### 5.2 派生数据

以下对象或状态不得作为权威来源：

- Lucene BM25 索引；
- Dense Vector Index 与 Embedding 缓存；
- ChunkRecord / 索引构建产物；
- BuildSourceRef（派生反向索引，不是 Build 集合的完整性权威）；
- SearchIndexGeneration 的 ready/failed 等候选索引状态（不得替代 TopicGeneration 的 active 指针）；
- 从来源数据生成的 Wiki 页面内容与检索缓存。

### 5.3 Wiki 与双输入快照不变量

1. SourceMappingManifest v3 只表达来源输入身份，固定八个数组；不包含 Build 状态、WikiContribution 或 SourceTopicMapping。
2. TopicMappingManifest v1 是每个 topic_key 的独立权威映射输入。
3. BuildSourceSnapshot v3 是 API-04 创建的不可变双输入快照，同时捕获 TopicMappingManifest 与所有来源 SourceMappingManifest 的 version/hash。
4. BuildSourceRef 是派生加速索引，必须与 Snapshot 按 mapping_id 双向核对；不能单独证明 Build 来源集合完整。
5. WikiBuild 保存候选产物与生命周期；WikiContribution 只在 API-07 发布事务成功后创建/替换。
6. TopicGeneration.active_build_id 是查询服务的权威指针；不能仅凭 WikiContribution 或 Lucene 文件状态判定主题可服务。
7. 来源输入、主题映射变化及受影响主题失效必须在同一权威事务全成全败；派生索引物理清理/重建可异步，但失效门禁立即生效。

---

## 6. 核心数据流

### 6.1 Raw 导入、审核、发布与撤回

1. API-01 导入 Raw 原始字节；服务端重新计算 raw SHA-256，不信任客户端 hash；由固定版本规范化器生成 Canonical 文本及 hash。
2. API-02 创建新 DocumentVersion；版本不可覆盖，完整替代和部分修订关系须显式记录。
3. 导入/新版本创建后进入 pending_review，不自动进入检索可见域。
4. API-15 审核创建不可变 DocumentReview；reviewer 必须符合与 creator 的职责分离约束。
5. API-16 发布只接受最新有效 approved review；published_at 由服务端生成；publisher 不得为该版本 creator。
6. 发布、撤回、权限或关系变更更新来源输入投影并按完整依赖集合使受影响主题不可服务；不得只异步清理索引而保留旧页面可读。
7. API-03 撤回时间由服务端生成；客户端不得指定 withdrawnAt 类时间字段。

### 6.2 Claim Inventory 与 AmendmentScope

1. API-18 为固定 DocumentVersion 创建不可变候选 ClaimInventory，按 inventory_sequence CAS 分配候选版本。
2. API-19 创建不可变 Attestation；只有 complete 且满足 expected_current_inventory_version CAS 的候选才能成为 DocumentVersion 当前 Inventory。
3. API-20 提交不可变 AmendmentScope 新版本；必须引用两侧当前 Inventory 与 complete Attestation，不允许服务端按时间戳自行选择。
4. API-21 对当前 Scope 版本执行唯一终态审核；approved/rejected 均不可覆盖。
5. relations 与 amendment_scope_refs 对已存在 Scope 的当前投影必须保持一致；Scope unresolved 或 Inventory 被替代时相关主题 fail closed。
6. 该领域的版本、审核和投影变化更新 SourceMappingManifest 并使相关 TopicGeneration 失效。

### 6.3 主题映射与 Wiki 构建/发布

1. SourceTopicMapping 由 TopicMappingManifest v1 管理；mapping_id 全局唯一、不可变，mapping_version 单调递增。
2. API-04 先无锁发现完整来源与主题映射集合，再按冻结锁序一次性取得锁，锁后 current-read 复核集合。
3. TopicMappingManifest 当前成员为空时，返回 TOPIC_HAS_NO_SOURCES，不创建 Build 或快照。
4. API-04 在同一权威事务创建不可变 BuildSourceSnapshot v3 与 BuildSourceRef；Snapshot.sources 与 Ref 必须双向一致。
5. 候选 Wiki 内容生成、索引准备、结构校验与人工审核不提前创建 WikiContribution。
6. API-07 发布前同时校验来源 manifest、TopicMappingManifest、完整 Snapshot、权限/生命周期与 TopicGeneration CAS。
7. 发布成功时，在同一权威事务创建/替换 WikiContribution、更新 TopicGeneration.active_build_id 与 generation，并写唯一 PublicationEvent；发布不修改两类输入 manifest。
8. 任一来源/映射/权限/快照条件不满足时拒绝发布；不得回退旧索引或用重算 hash 掩盖快照失配。

### 6.4 检索、证据与可选问答

1. API-08 普通主实验检索使用服务端受控 experiment_as_of；客户端 body/query/header 中出现 asOf 均须拒绝。
2. API-17 仅受控 evaluator 可按 approvedScenarioId 执行历史时点专项，不接受客户端任意指定时间。
3. M03 在检索前执行服务端身份、capability、metadata/body visibility、有效时点、撤回、替代关系和 generation 门禁。
4. M08 根据实验组调用 Raw BM25、Raw Dense 或 Wiki Dense 检索；C/D 首轮共用总 Top-K=5 的批准方向，具体参数须与冻结实验配置一致。
5. M09 对候选证据执行 hash、章节、偏移、quote 和完整 Wiki Build 来源快照校验；任何不可验证的 Wiki 派生证据 fail closed。
6. 响应前重新校验 Principal 权限、来源有效性、引用和 TopicGeneration；不能因索引尚未物理清理而返回旧内容。
7. API-10 的生成执行尚未获批准；只有在后续单独批准模型、供应商、数据传输、预算和生成实验后，才可将已复核证据交给固定生成适配器。模型不得拥有业务写能力。

### 6.5 实验记录与复现

1. API-11 创建 ExperimentRun，固定 dataset release、代码 commit、配置 hash、实验组、模型 artifact（若启用）、prompt version、Principal mapping version 与 asOf 来源。
2. API-08/API-17 在各自检索事务中创建并持久化唯一 QueryRun；API-12 不是 QueryRun 的首次创建入口，只能在满足 WP-03 的 executionRef、Run/InputReference 绑定和授权门禁后，将既有 QueryRun 关联到 ExperimentRun 并补记允许的执行事实。不得通过 API-12 重建、覆盖或伪造 QueryRun、候选及 EvidenceUse。
3. API-13 仅向有权主体返回实验元数据与脱敏结果，不向开发角色暴露正式测试题和 Gold。
4. API-14 只列出调用者可见的文档元数据，不隐含正文访问权。
5. Lab 运行输出、配置、数据 hash、代码 SHA、失败与成本记录应形成可复现链；正式测试题、Gold、正式评分/裁决及其可反推制品不得进入 M10 的普通 Lab 共享持久化域，按 WP-09 独立授权边界处理。

---

## 7. 横切控制与全局不变量

| 控制 | 适用范围 | 架构要求 |
|---|---|---|
| 服务端 Principal | 全部 API | role/department/access_scope 不接受客户端覆盖 |
| Capability 默认拒绝 | 全部正文与业务操作 | 同维度 OR；role 维度与 department 维度 AND；metadata/body 分离；空 allow set=DENY |
| Admin 权限边界 | 全系统 | admin 管理角色不自动获得正文读取权 |
| Policy / Principal Guard | 权限读取与策略/映射变更 | 读取共享保护、变更排他保护；撤销提交后不得使用旧授权快照 |
| 幂等 Record / Attempt | 所有写 API | 两阶段 reservation、request_hash、不可变 Attempt 终态与唯一 outcome AuditEvent |
| 全局锁序 | 所有多实体写事务 | 使用冻结模型定义的 (lock_layer_rank, entity_type_rank, stable_id_utf8_bytes) 全序；不得按模块自创锁顺序 |
| CAS / 版本门禁 | 文档、Inventory、Scope、TopicGeneration | 期望版本不匹配返回冲突；禁止 last-write-wins |
| 事务原子性 | 来源、权限、映射、失效与发布 | 权威输入变化和完整受影响主题失效同事务提交；多主题更新全成全败 |
| JCS / SHA-256 | Manifest、Snapshot、内容与证据 | 使用冻结契约定义的规范化和 hash 语义；具体物理实现由 WP-02/WP-05 细化 |
| Fail closed | 权限、来源完整性、索引/权威状态不一致 | 权威数据缺失或不可用时拒绝返回敏感内容；不回退旧 generation |
| 审计与可复现 | 写操作、权限拒绝、发布、实验 | 记录 actor、target、前后 hash、时间、结果、失败原因和 traceId；不得写入密钥/Gold |

### 7.1 冻结锁序实体层次（模块视角）

冻结逻辑模型的锁序按层组织如下；该表用于模块依赖识别，不替代后续 WP-02 的物理 DDL 与 SQL 设计。

| 锁层 | 实体类别 |
|---:|---|
| 0 / 5 | IdempotencyRecord / IdempotencyAttempt |
| 10 / 20 | PolicyGuard / PrincipalMappingGuard |
| 30 / 40 / 50 | LogicalDocument / DocumentVersion / DocumentRelation |
| 60 | AccessScopeBinding / ACLVersion / PolicyVersion / PolicyDefinition |
| 70 | DocumentReview / ClaimInventory / ClaimInventoryAttestation / AmendmentScope / ScopeReviewEvent |
| 80 / 85 | WikiBuild / TopicMappingManifest |
| 90 | WikiContribution / BuildSourceSnapshot / BuildSourceSnapshotEntry / SourceTopicMapping / PrincipalMappingDependency / BuildSourceRef |
| 100 / 110 | TopicGeneration / SearchIndexGeneration |
| 120 | PublicationEvent / AuditEvent |

同一层内仍须遵守冻结的 entity_type_rank 与 stable_id 排序；不得仅按此摘要表直接编写 SQL。

---

## 8. 模块依赖与禁止反向依赖

### 8.1 依赖方向

- M02 API 层调用 M03～M10 应用用例；不直接绕过领域服务写数据库。
- M04/M05/M06/M07 的权威写事务通过 M11 执行统一幂等、Guard、锁序、CAS 和审计控制。
- M07 生成的 Wiki 内容与索引输入来自 M04/M05/M06 的受控快照；不能修改来源事实。
- M08 依赖 M03 的授权决策、M04/M06/M07 的当前权威状态和 M12 的派生检索能力。
- M09 依赖 M03 的权限复核、M04 的版本/证据事实、M07 的完整 BuildSourceSnapshot 和 M08 的候选记录。
- M10 记录 M08/M09 的运行事实；不能控制业务授权或改写来源数据。
- M12 订阅/响应权威变更并构建派生索引；不得成为事务成功与否的最终裁决者。

### 8.2 禁止反向依赖

- Lucene/Dense 索引不得决定文档是否 published、是否有效或是否有权访问。
- WikiContribution 不得反向修改 SourceMappingManifest 或 TopicMappingManifest。
- Build 状态、BuildSourceRef.index_state 不得进入两类 Manifest hash。
- 模型输出不得直接变更 DocumentVersion、DocumentRelation、Policy、Inventory、Scope 或 TopicGeneration。
- 客户端不得提供受影响主题集合、Principal、role、department、权限快照或服务端事件时间。
- 评测脚本不得读取正式测试 Gold 后再回写 Wiki、提示词或开发集。

---

## 9. 候选部署形态与组件边界

以下均为 R08/P01-02 候选方向；不是本文件批准的安装或最终选型：

| 部件 | 候选职责 | 状态 / 待核验项 |
|---|---|---|
| Java 17 + Spring Boot 3.x | 单体模块化 API 与领域应用服务 | Java 已在 P01-01 快照中发现；具体 Spring Boot 版本、构建与兼容性仍待核验 |
| MyBatis-Plus | Java 持久化访问层 | Spring Boot 3 对应 starter、精确版本、事务行为待核验 |
| MySQL 8.x 独立实验 schema | 权威元数据、状态、事务与审计 | 未创建 Lab 库/账号；DDL 与隔离级别须 WP-02 规格并另行授权 |
| Lucene 9.x BM25 | 关键词检索派生索引 | 精确版本、Analyzer、JDK 17 兼容和许可证待核验 |
| Float32 + Java exact cosine | 小规模 Dense 检索基线 | 向量维度、dtype、归一化、持久化与性能待 WP-05 核验 |
| Embedding 运行时 | 将 Raw/Wiki chunks 转成向量 | Qwen3-Embedding-0.6B、BGE-M3、BGE-small-zh-v1.5 均为候选；无最终选型或安装授权 |
| Python 评测脚本 | 统计、人工评分整理、JSONL/CSV 导出 | Python/pip/venv 兼容性和依赖待核验 |
| Vue 3 / Vite / TypeScript / Element Plus | 后续最小 Web UI | 首轮 CLI/API 优先；Node 24 兼容性待核验 |
| LLM Provider Adapter | 后续生成问答 | 生成层暂缓；供应商、数据传输、费用和调用均未批准 |

### 9.1 环境事实限制

P01-01 记录的 RAM 可用量、端口占用、JAVA_HOME、Maven、Ollama、Python/pip 等都是 2026-12-05 历史快照。不得在当前规格中将其表述为实时状态；实际实施前须重新只读核验并取得对应授权。

---

## 10. 后续 P02 分批实施的架构映射（仅草案）

R08 提出的分批方向仅用于安排依赖，不构成 P02 授权：

| 候选批次 | 主要模块 | 候选交付 | 前置条件 |
|---|---|---|---|
| P02a｜Raw / Retrieval 后端 | M01～M04、M08～M12 的最小子集 | 3～5 份模拟文档的 Raw 导入、版本、分块、BM25/Dense 检索与证据定位 | P01-04 完成、技术选型与 DDL/模型/环境分别获批 |
| P02b｜Wiki 生命周期与权限 | M03～M07、M09、M11～M12 | 双来源构建、贡献追踪、审核发布、generation/CAS、来源变更失效与权限门禁 | P02a 基础接口可用；角色映射、锁序与并发测试设计获批 |
| P02c｜最小 UI 与集成 | M01～M02、M08～M10 | 最小资料管理、Wiki 浏览、问答/检索与实验记录界面 | API 契约稳定、前后端联调范围获批 |
| P03｜实际实验与独立测试 | M08～M12 | 真实运行记录、盲评、性能/成本、安全与复现证据 | P02 实现完成并通过独立代码/构建/运行审查，测试与 Gold 隔离获批 |
| P04｜原型验收 | 全系统 | 原型验收报告与 R09 实证结论 | P03 证据完整，负责人单独验收 |

---

## 11. 架构风险与待后续工作包细化

| 风险 | 当前状态 | 当前限制 / 安全处置 | 后续处理 |
|---|---|---|---|
| WP-02 物理表/DDL、WP-03 API 实施矩阵已形成规格，但含负责人待决路径 | 规格已交付；DDL/HTTP/数据库运行未执行 | 对应 O/D 事项关闭前，相关实施路径保持禁用 | WP-02 / WP-03；按原登记逐项裁定 |
| WP-04 角色到 capability 的具体映射 | 候选矩阵已验收，具体角色方案仍待逐项裁定 | 未获授权；不向任何主体实际授予 capability | WP-04；按 L-013 及原候选决策逐项处理 |
| WP-05 模型/JCS 运行 | 规格交付已验收；模型、依赖、生产 Token 回执与跨语言集成仍未验证 | 部分候选、Not Run；P1-02 后端证据边界为负责人接受的残余风险 | WP-05；按 L-014 和 WP05-O01～O12 管理 |
| WP-06 Windows/MySQL/Ollama/封存环境 | V0.4 手册已验收；ENV-01～22、SEAL-FT-01～12 未执行 | Not Run / Not Authorized；不安装、不启动、不操作 ACL 或数据库 | WP-06；安装、服务、ACL、DB 操作分别授权 |
| WP-07 P02 任务分解 | V0.3-R2 已验收；P02-G0-01～12 仍按任务适用 | P02 未授权 | WP-07；不得据此启动业务代码开发 |
| WP-08 W/RACE/API/权限/封存验收 | V0.2 矩阵已验收；真实 MySQL、HTTP、并发、崩溃恢复等未执行 | Not Run；测试设计不等于测试通过 | WP-08；按真实环境与逐项授权执行 |
| WP-09 DEV/正式测试集/Gold 隔离 | V0.2 规格已验收；P2-12/G0-12 与配套事项仍待决 | Gold/Vault 不可访问；组件及端到端测试 Not Run | WP-09；待隔离方案与访问责任获批后再推进 |
| API-10 生成层 | 冻结门禁与 WP-03 保持关闭 | 未授权；生成路径维持关闭 | 仅在独立审批后版本化启用；不作为当前检索层前置 |

---

## 12. WP-01 自检与退出条件

- [x] 明确 Lab 独立实验边界与正式 OA 保护边界。
- [x] 给出总体逻辑架构和 12 个模块的职责边界。
- [x] 区分 MySQL 权威数据与 Lucene/Dense 派生索引。
- [x] 体现 Raw、Claim/Scope、双 Manifest、Build Snapshot、Wiki 发布、检索证据和实验记录的数据流。
- [x] 将 API-01～API-21 归入相应领域模块。
- [x] 明确 Capability、Guard、幂等、CAS、锁序、事务原子性与 fail-closed 横切控制。
- [x] 区分冻结契约、负责人已接受输入、候选研究与待批准选型。
- [x] 未将模型、数据库、生成 API 或 UI 候选写成已安装/已批准。
- [x] 未执行软件安装、模型下载、数据库连接/DDL/DML、代码开发或真实测试。

**WP-01 V0.2 当前结论：** 已按 P01-05 发现的跨工作包差异修正 API-12/QueryRun 责任、M10 正式评分隔离边界及后续工作包状态。该版本仍为候选架构，不构成负责人最终验收、任何 capability 授予、环境/模型/数据库操作或 P02 授权。

---

## 13. 来源文件与固定身份

1. docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md — Blob SHA adfdf96931238f8e0c4e924982dac55841eb90a4。
2. docs/design/P01_LOGICAL_DATA_MODEL_V0.2.7_PATCH.md — Blob SHA 02c42fc7a763d7c47b33d381ce0c52ec7aca252f。
3. docs/contracts/P01_MINIMAL_API_CONTRACT_V0.2.7_PATCH.md — Blob SHA 8481b36c53f5fc12aca29c0e8535796a7fdfad7d。
4. docs/acceptance/P01_02_V0.2.7_FREEZE_APPROVAL.md — L-009 冻结批准决议。
5. docs/research/OA_AI_R08_MVP_ARCHITECTURE_PROPOSAL.md — R08 候选架构研究，非技术选型批准。
6. docs/DECISIONS.md — L-007、L-008、L-009、L-010、L-011。


## 14. P01-05 定向一致性修订（V0.2）

| 修订编号 | 原位置 | 修订内容 | 依据 |
|---|---|---|---|
| P05-WP01-01 | §6.5 API-12 | 明确 QueryRun 由 API-08/API-17 在检索事务中创建；API-12 仅按 WP-03/WP-07 关联既有 QueryRun，不得创建/伪造/覆盖 | WP-03 V0.3 §2.5、API-08/12/17；WP-07 V0.3-R2 §6 |
| P05-WP01-02 | M10、§6.5 | 将普通 Lab 运行记录与 WP-09 正式 Gold 评分/裁决隔离，M10 不承载正式 Gold 评分权威记录 | WP-09 V0.2 §§3、5、7；L-019 |
| P05-WP01-03 | §11 | 将 WP-02～WP-09 的“待细化”历史描述更新为当前交付状态、待决与 Not Run 边界 | GitHub 当前有效规格及 L-012～L-019 |
| P05-WP01-04 | §10 | 明确 Dense/模型能力仍受 WP-05 真实身份与 Token 证据门禁约束，不能因列入批次而默认启用 | WP-05 V0.2 R3；L-014；WP-07 §7 |

**修订边界：** 本次不修改 P01-02 V0.2.7 冻结文件、P01-03 V0.3-R2 数据集/Gold/Manifest、WP-02～WP-09 已验收原件、正式 OA 工程或数据库。V0.1 保留为历史原件。
