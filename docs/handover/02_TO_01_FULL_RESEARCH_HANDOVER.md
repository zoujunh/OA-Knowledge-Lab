# OA Knowledge Lab｜02 → 01 全研究阶段正式交接 V1.0

- 交接日期：2026-12-06
- 交接方向：02｜需求分析、系统架构与 OpenSpec → 01｜项目总控与进度管理
- 交接性质：研究阶段完整历史恢复、决策与状态核对、后续管理责任移交
- 仓库：zoujunh/OA-Knowledge-Lab（独立私有实验仓库）
- 本文写入分支：handover/02-to-01-full-research-v1.0
- 本文基线：e6108b6bd292077da72cec4ef3abb37e67e518fb
- 正式 OA 工程：不在本次操作范围内
- 状态：研究阶段历史交接文档；不构成技术契约冻结、开发授权或最终项目验收

> 本文以负责人本次交接说明、当前可读取的历史对话/项目上下文，以及 OA Knowledge Lab GitHub 实际文件、Commit、Blob 和分支为依据。本文区分原始资料事实、负责人确认、历史执行方报告、独立审查结论和本次管理判断。任何未读取的二进制原件、缺失的 R01 原件或未执行的实验均明确标记，不补写成历史事实。

---

## 1. 交接目的与责任边界

本次不是仅接手 P01-02 V0.2.3 的候选修订，而是将 OA 智能化研究项目从最初的研究动因、R01–R08 技术研究、MUSE 研究协作、OA Knowledge Lab 建立、P00 多 AI GitHub 协作机制验收，直至 P01-01 环境核验及 P01-02 四轮技术契约审查的整体历史，移交给 01 统一管理。

### 1.1 接管目标

01 接管后应能够准确回答：

1. 为什么 OA 毕设需要将智能化重点从简单摘要/润色转向企业知识检索与知识增强；
2. RAG、Embedding、Chunking、向量存储、LLM Wiki 和实验评估之间如何逐步形成当前候选路线；
3. FastGPT、MaxKB、RAGFlow 等开源平台为何作为参考而非直接部署结论；
4. MUSE 在资料研究、知识组织、指标研究和模拟语料建设中的实际贡献与局限；
5. OA Knowledge Lab 和 P00 如何解决研究与正式 OA 隔离、多人协作和文件搬运问题；
6. P01-01 实际核验了什么，哪些工具和模型仍缺失；
7. P01-02 四轮候选契约各自解决了什么、为何仍未通过；
8. 哪些事项已由负责人批准，哪些只是候选建议，哪些必须另行授权；
9. 下一阶段应如何收敛风险，而不是继续无限增加研究文档。

### 1.2 角色与审批原则

- 用户：唯一项目负责人、最终决策者、任务授权者和最终验收人。
- 01：接管研究阶段总控、资料索引、状态维护、阶段规划、授权关口和跨成员协调。
- 02：原需求、架构与 OpenSpec 研究职责的历史成果保留；后续由负责人决定是否继续承担具体专业任务。不得把 03 的独立审查职责并入设计职责。
- 03：保持独立技术审查、源码/运行证据核验、测试验收和风险把关。
- 04：论文、开题报告、参考文献、实验结果和答辩材料。
- Antigravity Pro：前端、UI、集成、协作协调及交付资料管理。
- Codex Plus：获授权的后端、数据层、算法、自动化测试和实验程序。
- MUSE：独立研究、知识组织、模拟语料和实验辅助。

GitHub 是研究交付事实来源，但不是负责人审批渠道。仓库中存在文件、候选分支或交付报告，不等于已经批准、实施、测试或验收。

---

## 2. 本次实际核验范围与当前 Git 基线

本次已通过 GitHub 读取并核对仓库元信息、关键分支 HEAD、提交记录、目录树及下列文件内容。

### 2.1 当前核实的分支 HEAD

| 分支 | 本次读取到的 HEAD | 含义 |
|---|---|---|
| main | 6e50bbcc2002dd9b3abd046b39093d3cbe6af429 | P00 最终整合基线；没有合入后续 P01-02 审查分支 |
| verify/p01-env | 49131a88e4494b1aa25cdf98d91163b1aa735a45 | P01-01 环境只读核验交付 |
| docs/p01-02-contract-v04 | 864084296a6b790c28fdcdbe2835dc6c6e4104d6 | P01-02 V0.2.2 候选契约审查基线 |
| review/p01-02-v022-fourth-independent | e6108b6bd292077da72cec4ef3abb37e67e518fb | 第四轮独立审查报告及整改清单归档 |

重要说明：main 仍停留在 P00 最终整合提交。P01-01、P01-02 后续文件分布在独立分支；不能只读 main 就声称已经掌握 P01 的最新状态。本次交接文档分支从第四轮独立审查分支 HEAD e6108b6… 创建，不修改 main、不合并任何分支。

### 2.2 已读取的管理与协作文件

- AGENTS.md
- README.md
- docs/AI_GITHUB_COLLABORATION_PROTOCOL.md
- docs/PROJECT_STATUS.md
- docs/DECISIONS.md（读取第四轮审查分支版本，含 L-001～L-008）
- docs/handover/P00_TO_P01_HANDOVER.md
- docs/acceptance/P00_FINAL_ACCEPTANCE.md（从负责人决策记录分支读取）
- docs/acceptance/P01_02_OWNER_DECISIONS_V1.0.md

### 2.3 已读取的 R 系列资料

- docs/research/OA_AI_R02_OPEN_SOURCE_RESEARCH.md
- docs/research/OA_AI_R03_EMBEDDING_RESEARCH.md
- docs/research/OA_AI_R04_CHUNKING_RESEARCH.md
- docs/research/OA_AI_R05_VECTOR_STORAGE_RESEARCH.md
- docs/research/OA_AI_R06_LLM_WIKI_RESEARCH.md
- docs/research/OA_AI_R07_EXPERIMENT_DESIGN_RESEARCH.md
- docs/research/OA_AI_R08_MVP_ARCHITECTURE_PROPOSAL.md

### 2.4 已读取的 MUSE 资料

MUSE-001：
- docs/research/muse-001/MUSE_INITIAL_DELIVERY_REPORT.md
- docs/research/muse-001/MUSE_ENVIRONMENT_CAPABILITY_REPORT.md
- docs/reviews/MUSE_001_INDEPENDENT_REVIEW.md

MUSE-002：
- docs/research/muse-002/MUSE_RAG_EVALUATION_RESEARCH.md
- docs/research/muse-002/MUSE_EVALUATION_METRICS_REFERENCE.md
- docs/research/muse-002/MUSE_EXPERIMENT_DESIGN_RECOMMENDATIONS.md
- docs/reviews/MUSE_002_R07_CROSS_REVIEW.md

MUSE-003：
- docs/deliveries/MUSE_003_V0.2_DELIVERY.md
- docs/reviews/MUSE_003_INDEPENDENT_REVIEW.md
- datasets/OA-KB-Eval-V0.2/README.md
- V0.2 数据集验证报告、修订说明、覆盖报告及验证脚本对应交付记录

### 2.5 已读取的 P00、P01-01 和 P01-02 资料

P00：
- docs/deliveries/P00_REPOSITORY_INIT_DELIVERY.md
- docs/deliveries/P00_MUSE_DELIVERY.md
- docs/deliveries/P00_CODEX_DATASET_VERIFICATION.md
- docs/deliveries/P00_FINAL_INTEGRATION_DELIVERY.md
- docs/handover/P00_TO_P01_HANDOVER.md
- P00 最终验收记录

P01-01：
- docs/tasks/P01-01_ENV_CHECK.md
- docs/deliveries/P01_01_ENV_CHECK_DELIVERY.md
- experiments/evidence/p01-env/ 下四份原始只读日志

P01-02：
- 初始任务文件；
- V0.1 主契约、第一轮独立审查及问题清单；
- V0.2 主契约、第二轮独立审查、整改清单和修订交付；
- V0.2.1 主契约补丁、逻辑模型/API/W01–W12 补丁、第三轮独立审查、整改清单和交付；
- V0.2.2 主契约补丁、逻辑模型/API/W01–W12/追踪矩阵补丁、第四轮独立审查、整改清单和候选交付；
- L-007、L-008 负责人批准记录。

---

## 3. 研究阶段形成背景：OA 为什么需要 AI

### 3.1 最初的问题

根据负责人本次交接说明及已归档的 MUSE-001 初始交付报告，开题答辩反馈指出，原方案中的智能化体现不足：

1. 单纯公文摘要容易被普通摘要算法替代；
2. 只把 Prompt 发给通用大模型，难以体现系统自身的知识能力；
3. 应突出企业知识检索、Embedding、向量化和知识增强；
4. 可以研究 RAG 或 LLM Wiki；
5. 必须通过可复现的实验数据证明知识系统的实际价值。

R02 记录的研究输入提到 2026-12-03 指导教师交流；MUSE-001 对方案形成背景记载为 2026-12-04 答辩后。由于 R01 原始报告缺失，精确的最初讨论时间和完整原始表述仍应以原始聊天/答辩记录为准，不在本交接中擅自统一时间。

### 3.2 形成的方向变化

研究方向逐步收敛为：

- 保留正式 OA 的主体办公业务和既有技术基线；
- 智能化研究重点转向企业知识库、知识检索、证据追溯和知识增强问答；
- 普通公文摘要、请假事由润色等保留为辅助能力，不取代知识检索研究重点；
- 不预设 Wiki 或 RAG 必然优胜，必须通过对照实验验证；
- 不为证明“智能”而堆砌复杂技术。

### 3.3 正式 OA 约束

OA Knowledge Lab 是独立研究和 MVP 实验仓库，不是正式 OA 工程。Lab 决策不能自动修改正式 OA 任务书、V2.0 整体设计基线、D-009、D-013、D-016、D-017、D-018 或九张核心表口径。正式 OA 的功能与业务规则仍以正式文件和负责人已批准决策为准。

---

## 4. R01–R08 研究演进与结论

### 4.1 R01｜早期智能化方向研究

状态：原始独立研究报告未找到。

- 负责人确认的历史脉络：从摘要/润色智能化不足出发，转向企业知识检索、知识增强和实验验证。
- R02 等后续报告引用过 R01 的研究结论，但不能代替 R01 原件。
- 不得重写一份“R01 原报告”冒充历史原件。
- 后续如找到原始聊天、文件或报告，应作为补充证据单独归档，注明真实来源与日期。

### 4.2 R02｜开源项目与技术路线研究

原件：docs/research/OA_AI_R02_OPEN_SOURCE_RESEARCH.md，日期 2026-12-03。

研究对象及结论：
- LangChain4j：Java 文档处理、Embedding、检索和生成流程参考；
- Spring AI：Spring 生态抽象参考，但当时研究到的主版本与 Spring Boot 3.2.5 存在版本兼容风险；
- RAGFlow：文档解析、分块、知识编译和引用展示参考；
- MaxKB：中文企业知识库产品交互参考，需关注 GPLv3 许可；
- FastGPT：检索调试、混合检索、重排和评估交互参考，需关注其自定义许可证；
- QMD：Markdown、BM25、向量检索与重排的检索策略参考；
- Java-RAG：轻量 Java 流程与证据展示参考；
- 多个 LLM Wiki 项目：用于研究持久知识页、来源字段、增量索引和知识漂移。

证据限制：
- 本轮仅查看部分公开源码片段、官方文档、README 或搜索结果；
- 未固定所有公开项目的 Commit SHA；
- 未运行外部项目；
- 未做完整许可证审计或全仓源码审计。

结论：采用开源组件辅助自主开发，而不是把 FastGPT、MaxKB 或 RAGFlow 整套部署作为 MVP 前置条件。外部项目是参考对象，不是已批准的最终选型。

### 4.3 R03｜Embedding 与中文语义检索研究

原件：docs/research/OA_AI_R03_EMBEDDING_RESEARCH.md，日期 2026-12-04。

候选模型：
- BGE-M3：dense 优先研究候选，模型卡还支持 sparse/multi-vector，但不能据此推定当前运行器接口全部支持；
- Qwen3-Embedding-0.6B：轻量候选，需验证 query instruction、pooling、归一化和运行器兼容性；
- BGE-small-zh-v1.5：轻量中文对照；
- BGE-base/large、Qwen3 4B/8B 和云端 embedding 仅作为备选或暂缓项。

研究结论：
- 文本 Embedding 将文本映射到向量空间；相似度分数不是答案正确率；
- 关键词检索对精确编号、专有术语可能有优势，Dense 检索对语义改写可能有优势，需实验验证；
- 不同模型、模型版本、维度、前后缀、池化和归一化的向量不得混用；
- 首轮只选一个模型完成可行性验证，不微调模型，不追逐榜单分数；
- Ollama + Java HTTP 客户端是候选部署路径，不是已经部署的能力。

最终状态：没有模型被最终选定、安装或运行。L-007 后续仅批准将 Qwen3-Embedding-0.6B 作为优先轻量可行性评估候选，不代表最终选型或下载授权。

### 4.4 R04｜文本分块研究

原件：docs/research/OA_AI_R04_CHUNKING_RESEARCH.md，日期 2026-12-04。

方法比较：
- 固定 Token 长度：简单、可复现，作为基线；
- 递归分块：尽量保留段落和句子，作为对照；
- 结构感知分块：保留标题、条款、表格和层级关系，为主候选；
- 语义分块：可选扩展，额外引入模型和阈值；
- 重叠窗口、父子分块：可作为参数或后续候选。

候选起点：
- 结构感知 + 递归兜底；
- 384 Token、0 overlap 为候选起点；
- 128/256/384 Token 与 0/32/64 overlap 可在开发集单变量比较；
- Top-K=5 为候选；
- 必须使用真实 Embedding tokenizer 计算，不能用中文字符数代替 Token 数，不能静默截断。

最终状态：没有最终分块参数，没有真实 tokenizer 或检索实验。

### 4.5 R05｜向量存储与 Java 技术栈兼容性研究

原件：docs/research/OA_AI_R05_VECTOR_STORAGE_RESEARCH.md，日期 2026-12-04。

比较方案：
- MySQL + Java 精确余弦检索；
- MySQL + Lucene 9.x BM25；
- PostgreSQL + pgvector；
- MySQL + Qdrant；
- MySQL + Milvus。

研究倾向：
- 小规模 MVP 优先验证 MySQL 持久化 Float32 BLOB + Java exact cosine；
- Lucene 9.x BM25 作为关键词检索对照候选；
- 暂不引入 ANN、Qdrant、Milvus 或第二关系数据库；
- 数据量较小时，精确检索更容易解释和复现；
- 若实测瓶颈明确，再根据 exact Top-K 对照结果评估 ANN 或专用向量库。

研究中的容量、延迟、内存等数字均为估算或候选验收目标，不是实测结果。未执行 PoC、未连接数据库、未做 DDL。

### 4.6 R06｜LLM Wiki 研究

原件：docs/research/OA_AI_R06_LLM_WIKI_RESEARCH.md，日期 2026-12-04。

核心概念：
- Raw：原始制度、公告、办公指南及其不可变版本，是事实和制度权威来源；
- Wiki：LLM 根据固定主题和有效授权来源编译的持久化 Markdown 派生知识页；
- Schema：Wiki 的维护规则、页面结构、引用和校验约束，不等于数据库 Schema；
- Ingest：导入、解析、分块、识别受影响主题、重建候选 Wiki、校验、人工审核和发布；
- Query：权限/时效过滤、Wiki 检索、原文证据补充、去重、预算控制、生成、引用复核；
- Lint：检查失效来源、断链、缺引用、权限不一致和旧版本。

关键边界：
- Wiki 不能成为高于原始制度的权威来源；
- 新增、修订、撤回或权限变化必须使相关派生页面失效或重建；
- 页面必须保留原文版本、证据位置和权限；
- 发生冲突时不得让模型自行裁决；
- Wiki 不可用时可以 Raw-only 降级，但必须记录，不能悄悄改变实验组；
- 首版不做自动把对话写回 Wiki。

RAGFlow v1.0 做过局部源码抽查，涉及贡献关系、增量状态、dirty 任务和 Wiki 查询；不是全仓审计，也不是本项目部署结果。

### 4.7 R07｜实验设计研究

原件：docs/research/OA_AI_R07_EXPERIMENT_DESIGN_RESEARCH.md，日期 2026-12-04。

主实验组：
- A：纯 LLM，不提供企业知识；
- B：Raw + BM25 + LLM；
- C：Raw + Dense RAG + LLM；
- D：Raw + Wiki Dense 联合检索 + 同一 LLM。

研究问题：
1. 企业知识检索是否优于通用模型直答；
2. Dense 检索相对 BM25 的作用；
3. 结构感知分块是否有收益；
4. Wiki 编译层是否带来额外证据覆盖和答案价值；
5. 权限、版本、撤回、引用和失效是否可靠。

关键实验原则：
- 检索层与生成层分开评价；
- 多文档题优先看证据覆盖率，而不是只看 Hit@K/MRR；
- 金标准按文档、章节、原文片段或断言标注，不能用 Chunk ID；
- C/D 控制语料、模型、权限、原文分块、检索算法、提示词和上下文 Token 预算；
- 对照实验与消融实验必须区分；
- 正确拒答率与错误拒答率成对报告；
- 记录知识编译、增量更新、查询、Token、费用和人工审核成本；
- 正式测试集与 Gold 不进入 Wiki 编译或调参上下文。

MUSE-002 交叉审查对 R07 作了重要收敛：
- 最初 MUSE 报告建议 100–150 题，50 题为试点下限；交叉审查指出这些不是统计学硬门槛，功效数字来自未充分核验的二手来源，不能机械引用；
- 项目最终候选规模收敛为 40 份模拟文档、20 道开发题、60 道锁定测试题；
- 四组主实验共 4×60=240 份回答；
- 60 题分布为直查 12、改写 12、边界 10、综合 12、无答案 8、时效 6；
- 具体样本规模仍需根据预算和负责人批准，不得先看正式测试结果再缩减。

### 4.8 R08｜MVP 总体架构研究

原件：docs/research/OA_AI_R08_MVP_ARCHITECTURE_PROPOSAL.md。

候选主路线：
- Java 17 + Spring Boot 3.x；
- Vue 3 + TypeScript + Element Plus；
- 独立 MySQL 实验 Schema；
- Lucene 9.x BM25；
- Float32 BLOB + Java exact cosine；
- Ollama Embedding 候选；
- 单一生成模型，先检索层再生成层；
- CLI/API 先跑通，再补最小 UI；
- Raw/Wiki 分层、版本/权限/时效门禁、引用追溯、实验记录。

非目标：
- 不部署完整 RAGFlow/FastGPT/MaxKB；
- 不预先引入 Qdrant/Milvus/ANN；
- 不引入 Redis、消息队列、复杂微服务、多 Agent；
- 不以大规模压力测试作为首版前置；
- 不复制正式 OA 工程或改动九张核心表。

批准状态：
- L-003 记录 R08-01～R08-04 已获负责人确认；
- R08-05 按负责人后续指示调整为研究优先；
- L-003 同时明确“先完成研究与独立 MVP 原型验收，再讨论正式 OA 开发”；
- 这些确认不等于最终技术选型、模型安装、数据库操作或 P02 开发授权。

---

## 5. 开源平台研究结论

| 项目 | 已研究的价值 | 当前结论 |
|---|---|---|
| FastGPT | 检索调试、混合检索、重排、检索测试交互 | 参考，不直接作为 MVP 平台 |
| MaxKB | 中文企业知识库管理与问答交互 | 参考；GPLv3 许可义务需在复用前核验 |
| RAGFlow | 文档解析、分块、知识编译、Wiki 贡献关系、增量更新 | 重点源码参考；不要求部署完整系统 |
| LangChain4j | Java RAG 流水线与组件示例 | Java 流程参考；Boot Starter 兼容性须锁定版本 |
| Spring AI | Spring 生态抽象 | 研究时发现主版本与 Boot 3.2.5 存在兼容风险，不因研究擅自升级 |
| QMD | Markdown、BM25、向量与重排 | 检索策略参考，非 Java |
| Java-RAG | 轻量 Java 流程和证据展示 | 参考；README 演示不等于实际语义检索验证 |
| LLM Wiki 插件/项目 | 持久知识页、来源、增量和维护流程 | 用于概念比较，不等于 OA 已具备 RAG |

最终原则：借鉴开源组件和实现机制，但保留自主开发与可解释实验；不把“部署一个成熟平台”当作研究成功，也不把参考过某平台写成已经采用。

---

## 6. MUSE 研究与交付成果

### 6.1 MUSE-001｜LLM Wiki 原始资料与能力核验

已读取：
- MUSE_INITIAL_DELIVERY_REPORT.md
- MUSE_ENVIRONMENT_CAPABILITY_REPORT.md
- MUSE_001_INDEPENDENT_REVIEW.md

实际 Wiki：
- Markdown 文件式知识库；
- 7 个知识页面（含 index）、3 份人工 Lint 记录；
- Raw 层只有 7 项来源登记表，没有保存全部原始来源；
- Schema 规则写在 AGENTS.md；
- Ingest/Lint 由人工触发；
- Query 主要依靠模型读 Markdown 全文和人工链接；
- 没有 Embedding、向量索引或程序化检索。

因此必须坚持：**Markdown Wiki 不等于已经实现 RAG。** 真正的 RAG 还需要解析、分块、Embedding、索引、检索、权限过滤、证据装配和引用校验。

MUSE-001 同时交付了 2026-12-04 的 OA 智能模块 Word 方案摘要。该方案包含传统 RAG、API 优先、本地模型备选、MySQL/pgvector 候选和 A/B/C 三组实验，但没有真实实验结果；独立审查指出它没有设计持久化跨文档 Wiki 编译层，因此应作为传统 Raw RAG 基线/降级候选，而不是替代 R06。

### 6.2 MUSE 环境快照（与用户 Windows 环境分开）

MUSE-001 环境报告记录：
- Ubuntu 24.04.5 LTS；
- 可见 CPU 4 核；
- RAM 总量 7.7 GiB，核验时可用 1.5 GiB；
- Java、Maven、Docker 未安装；
- Python 3.12.3、Node 24.22.1；
- 临时本地 HTTP 服务返回 200；
- 当时不具备直接运行 RAGFlow 的条件。

这是 MUSE 的独立受管 Linux 环境快照，不是用户 Windows 机器，也不代表当前实时资源。

### 6.3 MUSE-002｜评估指标和实验方法

核心成果：
- 检索层：Hit@K、Precision@K、Recall@K、MRR、nDCG@K、MAP@K、证据覆盖率；
- 生成层：Answer Correctness、Faithfulness/Groundedness、Answer Relevancy；
- 引用：Citation Recall、Citation Precision、无引用断言占比；
- 拒答：正确拒答率、错误拒答率和 2×2 混淆矩阵；
- 人工评分一致性：Cohen's Kappa 等；
- 统计：逐题配对差值、Bootstrap 95% CI，二值配对结果可考虑 McNemar；
- 成本：Wiki 编译、增量更新、全量重建、查询延迟、Token、费用和人工审核时间。

重要修正：
- Hit@K 只说明至少命中一条，不足以衡量多证据综合；
- Faithfulness 不等于 Answer Correctness；
- Wiki 引用到某来源，不等于检索结果已经覆盖该来源的必需证据；
- 检索候选覆盖与最终 Prompt 实际覆盖应分别记录；
- RAGAS/DeepEval 非强制依赖，首版可由确定性脚本计算检索指标、人工断言评分；
- 不得混用不同框架同名指标；
- 不得把未经核验的功效数字或二手成本数字写成论文事实。

### 6.4 MUSE-003｜OA-KB-Eval 数据集建设与修订

V0.1：
- 55 个文本文件；
- 40 份模拟文档；
- 20 道开发题及 Gold；
- 31 条证据；
- 原始数据集保留作为历史基线/负对照。

V0.2：
- 58 个文本文件；
- 40 份模拟文档；
- 20 道开发题；
- 42 条证据；
- 验证脚本 33 项检查；
- 22 份文档有修改，18 份未动；
- 仍没有正式锁定测试集；
- 仍未编译 Wiki、运行 Embedding 或进行 RAG 实验。

修订目标包括：有效版本证据、身份与权限、拒答依据、时效/撤回标注、断言与证据映射、跨文档题必要性、术语和覆盖统计。

### 6.5 对 33/33、9/9、42/42 的正确解释

Codex P00-04 报告记录：
- 从 Git 原始字节提取后，MUSE V0.2 验证脚本 33/33 通过；
- 独立结构检查 9/9 通过；
- JDK 17 原文定位探针 42/42 片段匹配；
- V0.1 负对照为 25 项通过、8 项预期失败。

这些结果证明对应脚本和探针所覆盖的结构、哈希、引用和字符偏移检查通过，不等于：
- 全部制度语义正确；
- 全部跨文档题确实必须跨文档；
- Gold 没有逻辑错误；
- 正式实验集已经冻结；
- Java 业务导入器已经实现；
- RAG/Wiki/Embedding 已经运行。

Codex 独立核验特别指出：Q12、Q13 虽然 Gold 标注了两个来源，但答案仍可能由单一文档完整推出；自动检查的来源数量不能证明跨文档必要性。另有 HR-004/LC-001 冲突、DEV-Q15 外出地点遗漏、NT-003/NT-006 时效问题。

---

## 7. P00｜OA Knowledge Lab 与多 AI GitHub 协作机制

### 7.1 建立目的

负责人决定先建立独立私有研究仓库，而不是立即建立正式 OA 开发仓库，以实现：
- 研究与正式 OA 工程隔离；
- 统一保存研究报告、模拟语料、证据和审查记录；
- 让 ChatGPT、Codex、Antigravity、MUSE 通过 GitHub 直接交付；
- 减少负责人反复上传、下载和转发文件；
- 先完成研究和独立 MVP 验证，再决定正式 OA 集成。

仓库：https://github.com/zoujunh/OA-Knowledge-Lab

### 7.2 协作协议

《OA Knowledge Lab 多 AI GitHub 协作协议 V1.0》已由负责人正式批准，适用于独立 Lab。关键规则：
- 每次接手先读 AGENTS、协作协议、PROJECT_STATUS、DECISIONS 和任务指定资料；
- 核对仓库、分支、基线 SHA、任务授权；
- 负责人批准 > 冻结契约 > 实际源码/执行证据 > 交付自述；
- 任务分支独立写入，默认不直接推送 main；
- 禁止 force push、删除分支、未经批准合并和覆盖他人成果；
- 正式测试题和 Gold 不进入 Wiki 编译或调参上下文；
- 独立审查、开发测试、负责人验收是不同关口。

### 7.3 P00 关键提交

| 内容 | Commit |
|---|---|
| P00 初始归档基线 | 7586b37e62fb4ad47b396c1fcca775238c3aeadd |
| ChatGPT 7 份研究 + 3 份审查归档 | ad2581275fc2da9b33825238f3e53e52a803affc |
| MUSE 交付与数据集归档 | 4450e0a20361eda7aba14d7110e9a324ac91f240 |
| Codex 数据集验证 | 71c800e1cc4c37fd21c024d23549731d0c80bb54 |
| P00 最终整合 main | 6e50bbcc2002dd9b3abd046b39093d3cbe6af429 |

### 7.4 P00 最终验收状态

负责人于 2026-12-05 明确确认：

“我正式确认 P00 多 AI GitHub 协作机制建设最终验收通过，批准关闭 P00，进入 P01 MVP 开发准备阶段。”

L-005 已记录此决定，P00 正式关闭。

P00 最终整合报告和 PROJECT_STATUS.md 仍保留“等待 ChatGPT 最终独立核验”的历史文字。该文字已被后续负责人最终批准覆盖，不能继续作为当前状态。

P00 验收只代表协作机制建设完成，不代表 P01-02 技术契约冻结、V0.2 数据集冻结、模型安装、数据库操作或 P02 开发获准。

### 7.5 P00 遗留项

- R01 原件缺失；
- MUSE 的三个历史二进制文件未通过 GitHub 文本通道保真上传；
- Codex Python 检查程序和 Java 探针源码未随 P00 归档；
- main 当时未启用 GitHub 分支保护；
- 正式测试集独立保管位置尚未明确。

这些遗留项不阻止 P00 已完成验收，但应继续作为研究可复现性和资料管理风险记录。

---

## 8. P01-01｜环境只读核验

### 8.1 固定证据

- 分支：verify/p01-env
- Commit：49131a88e4494b1aa25cdf98d91163b1aa735a45
- 报告：docs/deliveries/P01_01_ENV_CHECK_DELIVERY.md
- 原始日志：experiments/evidence/p01-env/ 四份文件
- 负责人批准：L-006 记录 P01-01 环境核验验收通过，并允许进入 P01-02 候选契约设计阶段。

### 8.2 用户 Windows 环境检查时快照

| 项目 | 检查时实测 |
|---|---|
| 操作系统 | Windows 11 企业版，Build 22000，64 位 |
| CPU | AMD Ryzen 7 6800H，8 物理核 / 16 逻辑线程 |
| RAM | 总量 15.25 GiB；检查时可用 3.08 GiB |
| GPU | NVIDIA RTX 3060 Laptop，6 GiB；检查时可用 5274 MiB |
| 磁盘 C 盘 | 可用约 143.63 GiB |
| JDK | Java/Javac 17.0.12 |
| JAVA_HOME | 当时指向 D:\\CPU-Z\\，路径不存在 |
| Maven | 全局 mvn 命令缺失 |
| Node/npm | Node 24.15.0 / npm 11.12.1 |
| Python | 3.14.3；pip 命令未识别 |
| MySQL | 8.1.0 服务运行，3306 端口占用 |
| Ollama | 未安装，无本地模型 |
| Docker | 未安装 |
| WSL | 3.0.1.0 已安装 |

当时 5173、8080、11434、15173、18080 等候选端口为空闲。该状态仅是 2026-12-05 核验快照，不能当作 2026-12-06 或未来的实时环境状态。

### 8.3 核验结论与禁止误读

- P01-01 是只读环境盘点，不是安装或部署；
- 没有运行 Embedding、LLM、RAG 或 Wiki；
- 没有执行 Java/Maven 构建；
- 没有连接 MySQL 或执行 SQL；
- 没有验证 API 连通、模型性能或并发；
- Docker 缺失不是当前候选轻量路线的必然阻塞；
- 本机 RAM 检查时可用量偏紧，模型与 IDE/数据库/服务并行运行需要后续实测。

---

## 9. P01-02｜四轮技术契约审查完整演进

P01-02 目标是为独立 OA Knowledge Lab MVP 建立可审查的技术契约、逻辑数据模型、最小 API、验收矩阵和决策追踪。它不是正式 OA 工程开发，也不自动授权 P01-03、P01-04 或 P02。

### 9.1 V0.1｜第一轮独立审查

- 固定候选基线：0ba4762bb82ae09eae55341db743655b2eb3b64e
- 审查分支：review/p01-02-contract-v01
- 结论：B｜有条件通过
- 缺陷统计：报告列出多项 P1/P2/P3 问题；本交接不重复统计，具体编号和原文以第一轮独立审查报告为准。

主要问题：
1. F01/F02：HR-004 与 LC-001 病假证明、事假提前申请规则冲突；
2. F05：DEV-Q15 Gold 漏掉外出地点；
3. T02：实验权限矩阵与 principal/角色/部门组合语义未完全对齐；
4. T03/F06：NT-003 到期、NT-006 未来生效的时间语义不完整；
5. T04/T06/T07：原始字节、Canonical Text、哈希和 Unicode 偏移基准未完全统一；
6. T05：AND/OR 证据集合表达不足；
7. MySQL 权威状态与 Lucene 派生索引在撤回、权限变化时缺少可执行代次门禁；
8. C/D 实验 K、候选合并与上下文预算公平性不足；
9. 逻辑数据模型、最小 API 和 W01–W12 验收矩阵尚未完整交付；
10. 依赖版本和构建入口尚未锁定；
11. 正式测试集与 Gold 隔离责任未确定；
12. 指定审查分支最初不存在，后按固定 SHA 创建独立审查分支。

结论含义：整体技术路线无需推翻，可进入负责人逐项决策；不能据此冻结契约或启动后续开发。

### 9.2 负责人 L-007｜D-01～D-18 三批决策批准

负责人于 2026-12-05 明确批准三批推荐方案，全部按推荐方向执行。审批记录：docs/acceptance/P01_02_OWNER_DECISIONS_V1.0.md。

主要决策：
- D-01：首轮主问答仅支持固定实验时点的当前有效知识；历史查询留内部专项；
- D-02/D-03：沿用 V0.2 实验权限矩阵；admin 只有管理能力，不自动读正文；同维度 OR、角色/部门跨维度 AND；默认拒绝；
- D-04：HR-004 与 LC-001 冲突保留为冲突识别/正确拒答，不推断替代关系，不由模型裁决；
- D-05：DEV-Q15 补齐外出地点，并同步 reference answer、required facts、证据映射和评分；
- D-06：NT-003 失效日期和 NT-006 生效日期必须按明确时间边界处理，Manifest/原文/Gold 一致；
- D-07：保护正式 OA D-009：不超过 3 天部门主管终审；超过 3 天主管初审后增加人事复核；请假主状态五态不变；
- D-08：到期状态派生，不增加 expired 持久化枚举；
- D-09：Raw 原始字节和 Canonical Text 双重保存，分别 SHA-256，Git Object ID 独立记录；证据偏移为 0-based Unicode code point 半开区间；
- D-10：evidence-set 组内 AND、组间 OR、不同必需断言之间 AND；
- D-11：MySQL 权威状态 + generation/version 门禁；撤回和权限变化先权威失效，旧代次不得继续服务，失败时 fail closed；
- D-12：C/D 首轮统一总候选额度 K_total=5；
- D-13：Qwen3-Embedding-0.6B 仅为优先轻量可行性评估候选，不是最终模型选型；
- D-14：先检索层实验，生成 API/付费调用暂缓；
- D-15：正式测试题和 Gold 不进入共享仓库；
- D-16：P01-02 必须交付逻辑数据模型、最小 API、W01–W12 和追踪矩阵；
- D-17：后续实施规格锁定精确依赖版本、Maven Wrapper 和构建可复现性；
- D-18：暂缓完整 UI、RAGFlow、Qdrant/ANN、RAGAS/DeepEval、复杂定时任务、多 Agent、缓存和 50k 压测。

L-007 明确不冻结 V0.1/V0.2，不授权 P01-03 数据修改、P01-04 安装/模型/数据库/代码实现或 P02。

### 9.3 V0.2｜第二轮独立审查

- 第二轮固定审查 Commit：2af8c33e2d9710cdbe46c169b85977e806099922
- L-007 负责人决策记录 Commit：699f3f17834086ec59260c9c649cf306a8b3688d
- 审查分支：review/p01-02-v02-independent
- 结论：B｜有条件通过
- 缺陷统计：P0 0、P1 7、P2 8、P3 2。

实际新增/补齐的工件：
- P01_MVP_TECHNICAL_CONTRACT_CANDIDATE_V0.2.md
- P01_LOGICAL_DATA_MODEL_V0.2.md
- P01_MINIMAL_API_CONTRACT_V0.2.md
- P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.md
- P01_DECISION_TRACEABILITY_V0.2.md

七项 P1：
- P1-01：DEV-Q05 与 D-04 冲突处理不一致。契约/W05 要求冲突拒答，但 Gold 仍将 Q05 标为可回答并按 LC-001 单边答案评分；
- P1-02：Raw 文档审核/发布 API 生命周期缺失；
- P1-03：历史查询 asOf 服务端门禁缺失；
- P1-04：撤回时间不应由客户端直接控制；
- P1-05：自然到期时 Wiki 来源失效机制缺失；
- P1-06：Generation/CAS 和多主题失效原子性不足；
- P1-07：WikiBuild 缺少不可变权限快照字段。

该轮已将 L-007 的决策方向转化为较完整候选契约，但仍是设计文件，不是程序实现或测试通过。

### 9.4 V0.2.1｜第三轮独立技术复审

- 审查基线：65e3356c0d120b43a556b84772b35c9ee80520b2
- 审查分支：review/p01-02-v021-third-independent
- 结论：B｜有条件通过
- 主要复审结论：仍有 4 项 P1 开放。

修订补丁已实质补充：
- Raw Document Version 审核与发布状态机；
- 普通 /search 禁止客户端控制 asOf，历史专项使用 evaluator；
- 撤回事件时间由服务端生成；
- Wiki 自然到期时重新验证全部来源；
- source_epoch 与 publication_generation 分离；
- 双条件 CAS、active build 指针和多主题原子失效；
- WikiBuild 保存不可变权限快照；
- W09 设计 RACE-01～RACE-07。

第三轮发现：
- P1-05 未完全关闭：Wiki Evidence Detail 仍可能绕过整页完整来源门禁；
- P1-06 未完全关闭：候选索引应绑定 publication_generation=N 还是 N+1 不明确；
- P1-08 新增：partial_amends 未落实到 Wiki claim/section 级失效，局部修订可能让旧规则继续服务；
- P1-01 DEV-Q05 数据/Gold 问题仍等待 P01-03。

因此 4 项开放 P1 为 P1-01、P1-05、P1-06、P1-08。P2 还包括全局锁序、RACE 测试细节、QueryRun 审计和复现、asOf 多通道等问题。

特别说明：第三轮固定 Commit 65e3356… 是空提交，GitHub API 显示 tree 与父提交相同、files=[]；五份补丁已存在于该固定 tree。审查报告明确记录了这一事实，没有把空提交描述成包含文件变更。

### 9.5 V0.2.2｜第四轮独立技术复审

- 审查基线分支：docs/p01-02-contract-v04
- 固定审查 Commit：864084296a6b790c28fdcdbe2835dc6c6e4104d6
- 第四轮审查报告 Commit：2e570bad0f7b381e2707315abed3e316a814ce37
- 第四轮整改清单 Commit：e6108b6bd292077da72cec4ef3abb37e67e518fb
- 审查分支：review/p01-02-v022-fourth-independent
- 最终结论：**C｜不通过**

V0.2.2 对第三轮问题的设计层修订：
- P1-05：Wiki Evidence Detail 和最终引用都必须从 evidence 反查 build 并重验完整 BuildSourceSnapshot；
- P1-06：候选索引 expected=N、target=N+1，ready 与 active 分离，CAS 成功后才切换 active 指针，失败候选 stale；
- P1-08：partial_amends 建立旧/新 section/claim 映射，未决范围 fail closed；
- P2-14：按负责人 L-008 方案 A 落实审核人与发布人职责。

新增阻塞项 P1-09：
- 撤回事务先读取 affected topic set；
- 读取后、权威锁定前，并发 Wiki Build 可能将同一来源新增到另一个主题；
- 撤回事务随后只清理旧集合，遗漏新主题；
- 新主题的旧 Wiki/索引可能仍显示 active；
- 这破坏 D-11 要求的权威先失效、所有受影响主题全量失效和旧代次不可服务不变量。

建议修订方向：
1. 统一来源版本、关系、ACL/Policy、WikiContribution、BuildSourceSnapshot 和 topic mapping 的写锁/版本保护；
2. 在同一事务或一致性快照内计算完整 affected topic set；
3. 锁定后复核集合版本/hash；
4. 所有新增/删除来源—claim—topic 映射的发布路径使用相同权威锁/版本协议；
5. 无法证明集合完整时拒绝操作并 fail closed；
6. 新增 RACE-08，专门测试撤回先发现映射、并发发布新增 topic contribution、撤回恢复的交错。

第四轮仍有 P2：
- P2-10：全局锁序未覆盖所有可变权威映射及集合发现；
- P2-12：QueryRun 只有 query_hash 不能独立恢复原始查询，需要受控输入引用或明确复现边界；
- P2-13：RACE-01/03/05/07 的屏障、HTTP、审计和回滚断言还需细化；
- P2-15：asOf header 名称/别名和逐通道负向测试未闭环；
- P2-16：BuildSourceSnapshot 集合级完整性 hash 和 required source 清单校验不够具体；
- P2-17：多次 partial_amends 的 claim identity 和 scope 链规则不完整。

第四轮结论 C 是设计文件审查 + 逻辑/并发交错推演，不是实际程序并发测试。03 明确没有运行 Java、API、MySQL、事务、锁、Lucene、Embedding 或 W01–W12。

### 9.6 当前 P01-02 结论

- V0.1：B；
- V0.2：B；
- V0.2.1：B；
- V0.2.2：C；
- V0.2.3：尚未开始；
- 技术契约：未冻结；
- W01–W12：全部 Not Run；
- RACE-01～RACE-07：仅测试设计/逻辑推演，无实际执行证据；
- RACE-08：第四轮提出的新增测试建议，尚未写入已审查契约，也没有执行证据；
- P01-03：未获实际数据修订授权；
- P01-04：未形成正式完整实施规格；
- P02：未获授权。

---

## 10. 负责人批准决策与必须保护的边界

### 10.1 Lab 决策 L-001～L-008

| 决策 | 内容 | 状态 |
|---|---|---|
| L-001 | 批准 OA Knowledge Lab 多 AI GitHub 协作协议 V1.0，并授权 P00 初始化 | 已完成 |
| L-002 | 建立独立私有实验仓库，与正式 OA 工程/数据库隔离 | 已批准 |
| L-003 | R08-01～04 确认；R08-05 调整为研究优先；先研究与独立 MVP，再讨论正式 OA 开发 | 已批准 |
| L-004 | 批准 P00-05 归档、V0.2 保持候选、P01 准入条件 | 已批准 |
| L-005 | P00 最终验收通过并正式关闭，进入 P01 开发准备 | 已批准 |
| L-006 | P01-01 只读环境核验验收；允许 P01-02 候选契约设计 | 已批准 |
| L-007 | D-01～D-18 三批技术决策全部批准 | 已批准；不等于契约冻结 |
| L-008 | 方案 A：creator 与 reviewer/publisher 分离；reviewer 可等于 publisher；仅适用于 Lab | 已批准 |

### 10.2 正式 OA 约束

- D-009：请假审批保持五态，不得增加第六种主状态；不超过 3 天部门主管终审，超过 3 天主管初审后增加人事复核。
- D-016、D-017、D-018 及正式 OA V2.0 基线继续有效。
- D-013 当前正式 OA 智能化范围未因 Lab 研究自动改变。
- 九张核心表统计口径不由 Lab 重新定义。
- Task 0 已验收基础能力不得被后续研究或实现破坏。

### 10.3 不可越过的阶段关口

必须继续区分：
- 研究结论；
- 候选技术方案；
- 负责人已批准的决策；
- 候选规格已完成；
- 独立审查通过；
- 技术契约正式冻结；
- 获得实施授权；
- 实际代码已实现；
- 构建/自动化测试通过；
- 真实环境测试通过；
- 03 独立核验通过；
- 负责人最终验收通过。

任何状态不得相互替代。

---

## 11. 当前研究状态总表

| 阶段 | 当前状态 | 关键说明 |
|---|---|---|
| R01 | 原始报告缺失 | 仅保留后续研究引用和负责人历史说明 |
| R02–R07 | 已研究并归档 | 原件在 GitHub main 的 P00 归档基线 |
| R08 | 研究方向及批准范围已记录 | R08-01～04 已确认，R08-05 研究优先；技术选型仍未冻结 |
| MUSE-001 | 文本资料和审查记录已归档 | 三个历史二进制原件未进入仓库 |
| MUSE-002 | 指标、实验方法和交叉审查已归档 | 研究建议已收敛，未执行实验 |
| MUSE-003 | V0.2 候选交付 | 40 文档/20 开发题/42 证据/33 检查；未冻结 |
| P00 | **正式验收通过并关闭** | L-005 和负责人明确确认优先于旧状态文字 |
| P01-01 | 环境只读核验已交付并验收 | 仅检查时快照，不是当前实时环境 |
| P01-02 V0.1 | 第一轮 B｜有条件通过 | 12 P1、9 P2、3 P3 |
| P01-02 V0.2 | 第二轮 B｜有条件通过 | 7 P1、8 P2、2 P3 |
| P01-02 V0.2.1 | 第三轮 B｜有条件通过 | 4 项 P1 开放 |
| P01-02 V0.2.2 | 第四轮 C｜不通过 | P1-09 阻塞冻结 |
| P01-02 V0.2.3 | 尚未开始 | 未批准、未授权 |
| P01-03 | 待后续负责人授权 | 数据/Gold/Manifest/语料修订与 V0.3 独立审查 |
| P01-04 | 未定稿 | 完整实施规格/OpenSpec 尚未冻结 |
| P02 | 未授权 | 不得启动正式 Lab MVP 开发 |

---

## 12. 当前主要风险、遗留事项与缺失资料

### 12.1 最高优先级技术风险

1. P1-09 affected topic set 的发现与权威锁定之间存在竞态窗口，阻塞 P01-02 冻结。
2. P2-10 全局锁序覆盖实体不完整，必须与 P1-09 一并处理。
3. P2-13 RACE-01/03/05/07 的实施级断言不完整，并需新增 RACE-08。
4. P2-15 asOf header/alias 的完整拒绝规则和负向测试不足。
5. P2-16 BuildSourceSnapshot 集合完整性 hash/required source 清单校验不足。
6. P2-17 多次 partial_amends 的 claim identity、scope 链和重叠冲突规则不足。
7. P2-12 query_hash 不能独立恢复原始查询，需要受控输入引用或明确复现范围。
8. P1-01 DEV-Q05 与 D-04 的冲突/Gold 不一致属于 P01-03 数据修订事项，不应在 P01-02 直接修改数据集。

### 12.2 数据集遗留

- F01/F02：HR-004 与 LC-001 病假证明、事假提前申请规则冲突，必须按 D-04 保留冲突识别/拒答，不推断替代；
- F03：严格遵守 D-009 的请假审批阈值与五态；
- F04：DEV-Q12/Q13 的跨文档必要性不足，不能仅凭两个来源 ID 就算真正跨文档；
- F05：DEV-Q15 需补外出地点必需事实，并保证题干、Gold、证据和评分一致；
- F06：NT-003 最后有效日/排他失效边界与 NT-006 未来生效必须统一原文、Manifest 和 Gold。
- V0.2 保持原样，不得擅自覆盖或冻结。

### 12.3 资料缺失与可复现性

- R01 原始报告未找到；
- MUSE 的 llm-wiki-original-files.zip、oa-llm-wiki-plan.docx、OA-KB-Eval-V0.1.zip 三个历史二进制原件未通过当时 GitHub 文本通道保真归档；
- V0.1 的 55 个解压文本文件已保留，但 ZIP 本体未归档；
- Codex Python 检查程序与 Java 探针源码未随 P00 归档，只有报告和原始输出；
- P00 ChatGPT 归档由 ad258127… 的 10 份研究/审查文件及 Git Commit 证明；未在当前 main docs/deliveries 中找到单独的 ChatGPT 归档交付报告；
- 当前 PROJECT_STATUS.md 与 README.md 仍记录 P00 等待最终核验，属于状态文件过时，不能覆盖 L-005；
- main 当时未启用分支保护；
- 当前没有真实 RAG/Wiki/Embedding/MVP 运行结果。

### 12.4 运行与资源风险

- P01-01 Windows 快照显示检查时可用 RAM 3.08 GiB；
- Ollama、Embedding 模型未安装；
- Maven 全局命令缺失，JAVA_HOME 当时异常；
- MySQL 8.1 正在运行，但 Lab 独立 schema/账号未创建；
- 生成模型供应商、数据传输、预算和付费 API 未确定；
- 所有性能目标均为候选目标，尚无实际测量。

---

## 13. 下一阶段建议（仅供负责人决定，不构成授权）

原则：不再为了形式完整无限增加研究文档。优先关闭会破坏安全不变量的设计问题；可以通过低成本 PoC 或后续实现测试验证的问题，不要继续只用文字堆叠。

### 13.1 第一步：由负责人决定是否授权 P01-02 V0.2.3 候选修订

若负责人批准，应将修订范围限定为：
- P1-09：affected topic set 的一致性锁定/版本化复核；
- P2-10：完整权威实体锁序与映射读取/写入保护；
- P2-13：RACE-01/03/05/07 的 Given/When/Then、事务屏障、HTTP、审计和回滚断言；
- 新增 RACE-08：撤回与并发新增 topic contribution 的竞态；
- P2-15：asOf header 名称、别名、代理转发和逐通道负向测试；
- P2-16：BuildSourceSnapshot 集合级完整性 hash 和 required source 校验；
- P2-17：partial_amends 连续修订链、claim identity 和重叠范围处理；
- P2-12：受控原始 query 输入引用或明确 QueryRun 复现边界。

P1-01 DEV-Q05 不在 V0.2.3 文档修订中擅自修改数据集，应保留给获授权的 P01-03。

### 13.2 第二步：03 独立复审

- 固定 V0.2.3 审查 Commit；
- 03 直接读取实际文件和跨文件契约；
- 不接受 02 的自述作为整改通过证据；
- 逻辑设计审查与实际并发测试分开记录；
- 03 出具新审查结论后，由负责人决定是否冻结。

### 13.3 第三步：获授权后执行 P01-03 数据集修订

- 保留 V0.1/V0.2 历史原件；
- 新建 V0.3 候选版本；
- 按负责人批准的 D-04/D-05/D-06/D-07 处理 F01–F06；
- DEV-Q05 的 expected behavior、question_type、Gold assertions、evidence sets 和评分统一；
- 真正验证 Q12/Q13 是否必须跨文档；
- DEV-Q15 必需事实包含外出地点；
- 统一 NT-003/NT-006 时间元数据；
- Codex 验证脚本和独立结构检查之外，增加人工语义核验；
- 03 独立复审后再提请负责人批准冻结。
- 未获授权前不修改 Gold、Manifest、语料或验证脚本。

### 13.4 第四步：P01-04 完整实施规格与 OpenSpec

只有在技术契约和数据集达到相应批准状态后，再完成：
- 精确依赖版本与 Maven Wrapper；
- 物理数据模型、事务/锁和索引代次；
- API 错误码、认证身份、权限矩阵、幂等和审计；
- Wiki BuildSourceSnapshot 完整性；
- W01–W12 与 RACE-01～08 可执行测试设计；
- 模型/生成 API 的数据范围和预算；
- 本地资源、安装、模型下载、实验库 DDL 等各自授权清单。

### 13.5 第五步：P02 开发

P02 只有在负责人明确授权后启动。安装软件、下载模型、创建实验数据库/账号、调用付费 API、运行模型和业务代码开发，仍须分别遵守各自授权边界。03 独立核验实际源码和测试结果，不能以候选规格或开发报告代替验收。

---

## 14. 证据等级与事实边界

本交接采用以下证据等级：

| 等级 | 定义 | 示例 |
|---|---|---|
| A｜原始工件/固定 Git 证据 | 本次直接读取 GitHub 文件、Commit、Blob、Tree 或原始日志 | P01-02 四轮报告、R02–R08、L-007/L-008 |
| B｜原始执行输出/第三方执行证据 | 仓库保存的实际命令输出或测试结果，但本次未重新执行 | Codex 33/33、9/9、42/42；P01-01 环境日志 |
| C｜交付自述/历史状态 | 执行方报告、README、旧 PROJECT_STATUS 或历史聊天声明 | P00 最终集成报告的历史状态字段 |
| D｜分析推论/后续建议 | 根据 A/B/C 资料作出的风险判断或推荐 | P1-09 修复方向、后续阶段规划 |

特别声明：
- 本次直接核验的是 GitHub 文件内容和提交/分支元数据，不是运行 P01-02 程序；
- 本次没有构建或执行 RAG/Wiki/Embedding；
- 本次没有运行 W01–W12 或 RACE 测试；
- Codex、Antigravity、MUSE 的执行结果按其保存的原始输出和报告引用，不冒充本次独立复跑；
- 设计层“已关闭”不等于实现、测试或负责人验收通过。

---

## 15. 关键资料索引与 Commit SHA

### 15.1 P00

- 初始归档：7586b37e62fb4ad47b396c1fcca775238c3aeadd
- ChatGPT 研究/审查归档：ad2581275fc2da9b33825238f3e53e52a803affc
- MUSE 交付：4450e0a20361eda7aba14d7110e9a324ac91f240
- Codex 数据验证：71c800e1cc4c37fd21c024d23549731d0c80bb54
- P00 最终整合 main：6e50bbcc2002dd9b3abd046b39093d3cbe6af429

### 15.2 数据集

- V0.1 原始文本归档：60f9f97297fe54b6967f7043530e93bff057c5dd
- V0.2 修订候选：ec48220fbda09f7ca57de9451184ee38ccb458ac
- Codex 验证最终交付：71c800e1cc4c37fd21c024d23549731d0c80bb54

### 15.3 P01-01

- 环境核验交付：49131a88e4494b1aa25cdf98d91163b1aa735a45

### 15.4 P01-02

- V0.1 候选基线：0ba4762bb82ae09eae55341db743655b2eb3b64e
- V0.2 第二轮审查 Commit：2af8c33e2d9710cdbe46c169b85977e806099922
- L-007 负责人决策记录 Commit：699f3f17834086ec59260c9c649cf306a8b3688d
- V0.2.1 第三轮固定审查 Commit：65e3356c0d120b43a556b84772b35c9ee80520b2
- V0.2.2 第四轮审查基线：864084296a6b790c28fdcdbe2835dc6c6e4104d6
- 第四轮审查报告：2e570bad0f7b381e2707315abed3e316a814ce37
- 第四轮整改清单：e6108b6bd292077da72cec4ef3abb37e67e518fb

### 15.5 当前交接分支

- 分支：handover/02-to-01-full-research-v1.0
- 基线：e6108b6bd292077da72cec4ef3abb37e67e518fb
- 本文件：docs/handover/02_TO_01_FULL_RESEARCH_HANDOVER.md
- 本文件提交 SHA：以 GitHub 写入后回执和远端回读为准。

---

## 16. 正式交接结论

1. OA 智能化研究已从概念探索发展到 R01–R08 研究归档、MUSE 评估方法和数据集建设、OA Knowledge Lab 协作机制验收，以及 P01-02 多轮技术契约审查。
2. P00 已由负责人正式验收通过并关闭；README 和 PROJECT_STATUS 中“等待 P00 最终核验”的旧文字应视为过时状态。
3. P01-01 环境只读核验已交付并验收，但不代表模型、RAG 或后端环境已经部署。
4. P01-02 V0.2.2 第四轮独立审查结论为 C｜不通过；P1-09 是当前技术契约冻结的阻塞问题。
5. P01-02 V0.2.3 尚未开始，未获批准；P01-03、P01-04 尚未完成相应阶段授权；P02 未获开发授权。
6. OA-KB-Eval V0.2 仍是候选数据集，不能作为已冻结正式实验输入。
7. 本次只建立研究阶段交接文档分支，不修改 main、正式 OA 工程、数据库、模型或数据集，不合并任何分支。

**本次交接是研究阶段管理职责和历史资料的交接，不代表 P01-02 技术契约通过，不代表技术契约冻结，不代表 P01-03/P01-04 实施授权，也不代表 P02 开发获得授权。**

---

*交接文件由 01 接管方基于当前可访问资料编制；任何后续更正均应保留本版本和更正依据，不覆盖历史研究原件。*
