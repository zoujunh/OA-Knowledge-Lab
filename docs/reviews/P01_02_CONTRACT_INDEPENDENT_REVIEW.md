# P01-02｜MVP 技术契约 V0.1 独立技术审查报告

- 审查对象：docs/design/P01_MVP_TECHNICAL_CONTRACT_CANDIDATE_V0.1.md
- 仓库：zoujunh/OA-Knowledge-Lab
- 固定审查 Commit：0ba4762bb82ae09eae55341db743655b2eb3b64e
- 核心文件 Blob：4ccf6e6525695d10a15e792502204adc236524f0
- 审查日期：2026-12-05
- 审查职责：03｜独立技术审查
- 审查模式：只读；未安装、未运行、未构建、未连接数据库、未调用模型/API
- 最终结论：**B｜有条件通过**
- 结论含义：整体技术路线不需要推翻，可进入负责人逐项决策；但不得将本报告解释为技术契约冻结、P01-03 数据集冻结、P02 开发或任何环境/数据库/模型操作授权。

## 1. 审查目标与范围

判断 P01-02 MVP 技术契约 V0.1 是否具备进入负责人逐项决策的质量。重点审查工程可行性、业务规则、T01–T08、F01–F06、权限与生命周期、Wiki/RAG、实验公平性、数据/API 契约完整度、资源约束和可复现性。

本次实际读取：

### 1.1 用户指定的核心资料

1. docs/design/P01_MVP_TECHNICAL_CONTRACT_CANDIDATE_V0.1.md
2. docs/DECISIONS.md
3. docs/PROJECT_STATUS.md
4. docs/handover/P00_TO_P01_HANDOVER.md
5. docs/research/OA_AI_R03_EMBEDDING_RESEARCH.md
6. docs/research/OA_AI_R04_CHUNKING_RESEARCH.md
7. docs/research/OA_AI_R05_VECTOR_STORAGE_RESEARCH.md
8. docs/research/OA_AI_R06_LLM_WIKI_RESEARCH.md
9. docs/research/OA_AI_R07_EXPERIMENT_DESIGN_RESEARCH.md
10. docs/reviews/MUSE_002_R07_CROSS_REVIEW.md
11. docs/reviews/MUSE_003_INDEPENDENT_REVIEW.md

### 1.2 扩展核验资料

- docs/deliveries/P01_01_ENV_CHECK_DELIVERY.md
- experiments/evidence/p01-env/01-hardware-os.txt
- experiments/evidence/p01-env/02-toolchains-services.txt
- experiments/evidence/p01-env/03-ports-network.txt
- experiments/evidence/p01-env/04-ollama-models.txt
- docs/research/OA_AI_R08_MVP_ARCHITECTURE_PROPOSAL.md
- docs/tasks/P01-02_MVP_CONTRACT.md
- datasets/OA-KB-Eval-V0.2/reports/V0_2_REVISION_NOTES.md
- datasets/OA-KB-Eval-V0.2/reports/DATASET_DESIGN.md
- datasets/OA-KB-Eval-V0.2/reports/BUSINESS_RULE_MAPPING.md
- datasets/OA-KB-Eval-V0.2/metadata/ACCESS_SCOPE_MATRIX.md
- datasets/OA-KB-Eval-V0.2/metadata/manifest.jsonl
- datasets/OA-KB-Eval-V0.2/questions/dev.jsonl
- datasets/OA-KB-Eval-V0.2/gold/dev.jsonl
- 关键语料原文：HR-004、LC-001、LC-003、LC-004、NT-003、AT-003、AT-007

未发现用户指定的 11 份核心文件缺失；均能在指定固定 Commit 读取。P01-01 报告及四份原始环境日志亦存在。

### 1.3 Git 基准核验

固定 Commit 存在，Commit 时间为 2026-12-05T08:17:19Z，父 Commit 为 49131a88e4494b1aa25cdf98d91163b1aa735a45。该 Commit 修改 DECISIONS、PROJECT_STATUS，并新增本次核心候选契约。

但用户指定的审查分支 review/p01-02-contract-v01 在本次核验时不存在，GitHub Branch API 返回 404。main 当前指向 6e50bbcc2002dd9b3abd046b39093d3cbe6af429，且未修改。审查以固定 Commit 内容为准，不把分支名视为已存在事实。

## 2. 总体结论

### 2.1 结论：B｜有条件通过

候选方案的总体方向合理：独立 Lab、Java 17/Spring Boot、MySQL 独立实验库、Lucene BM25、单一 Embedding 模型、Java exact cosine、单一生成模型、Raw/Wiki 分层、固定测试集隔离、先 CLI/API 后最小 UI。方案没有预设 Wiki 必须胜出，也没有要求引入完整 RAGFlow、向量数据库、微服务、Redis、消息队列或多 Agent。这些选择符合成本控制与适度设计原则。

未发现必须推翻总体架构的证据。Java 17 与 Spring Boot 3.2.5 的基础兼容关系成立；Lucene 9.12.x 的 Java 基线也与 JDK 17 相容。Ollama 官方模型库提供 BGE-M3 与 Qwen3-Embedding 0.6B 的 embedding 模型入口。但这只证明存在可调用的软件/模型路径，不证明当前 Windows 设备已能稳定运行，也不证明模型输出、内存/显存、中文检索质量和端到端成本满足目标。

当前不建议无条件通过的主要原因是：
1. V0.2 数据集中 F01/F02 的两组制度冲突仍未消解，且至少一条开发题 Gold 存在冲突依据。
2. F05 的外出地点事实未进入 DEV-Q15 的 Gold 必需事实。
3. T02 权限语义与 V0.2 权限矩阵的明确规则不完全对齐。
4. T03/F06 的生命周期元数据与原文有效期存在可证实不一致。
5. T04/T06/T07 的原始字节、规范化文本哈希和字符偏移坐标尚未形成无歧义契约。
6. T05 的 AND/OR 证据组合表达不足以明确表示“多个来源联合证明同一断言”。
7. MySQL 权威状态与 Lucene 派生索引的撤回/权限失效一致性仍缺少可执行的发布代次和查询门禁规则。
8. C/D 实验的检索候选预算、K 分配和 Wiki 证据扩展边界未完全定义。
9. P01-02 任务书承诺的逻辑数据模型、最小 API 草案和 W01–W12 验收矩阵未在当前 V0.1 文件中完整交付。
10. 依赖版本、构建工具链和模型运行配置尚未锁定，当前不能宣称已验证工程兼容。

这些问题可以通过局部修订、负责人决策和补充契约解决，无需推翻 Raw/Wiki + BM25/Dense + 单一 LLM 的总体路线。因此选择 B，而非 C。

### 2.2 允许进入与不允许进入的阶段

允许：
- 负责人对 T01–T08、F01–F06、模型候选、预算、测试集保管方式逐项讨论和作出决定；
- 02 根据负责人决定修订候选契约；
- 在修订后再次进行针对性独立复核。

不允许：
- 将 V0.1 标记为正式冻结；
- 将 OA-KB-Eval V0.2 升级为正式数据集；
- 开始 P01-03 正式数据修订，除非相关契约决定已批准；
- 启动 P02；
- 安装 Ollama、下载模型、修改 JAVA_HOME、安装 Maven；
- 连接/创建 MySQL 实验库或账号；
- 发起任何付费 API 请求；
- 修改正式 OA 工程、九张核心表或正式决策。

## 3. P0–P3 问题总表

| 编号 | 等级 | 对象 | 问题摘要 | 处理阶段 |
|---|---|---|---|---|
| P01-01 | P1 | F01/F02 | HR-004 与 LC-001 的病假证明、事假提前申请规则仍冲突 | 负责人决定语料处理口径后，P01-03 修订 |
| P01-02 | P1 | F05 | DEV-Q15 Gold 未将外出地点列为必需事实 | P01-03 修订 Gold/评分规则 |
| P01-03 | P1 | T02 | admin 读取权及角色/部门组合语义与 V0.2 矩阵未完全一致 | 负责人确认实验权限矩阵 |
| P01-04 | P1 | T03/F06 | NT-003 Manifest 仍 current 且无 expiry_date，正文却声明 8/31 自动失效 | P01-03 修订元数据；契约明确有效期语义 |
| P01-05 | P1 | T04/T06/T07 | Raw Blob、canonical text、SHA-256 与 Unicode offset 的基准对象不清 | 冻结前补充字节/字符坐标契约 |
| P01-06 | P1 | T05 | AND/OR 未明确支持完整证据组合（组内联合、组间替代） | 冻结前补充证据数据结构与评分规则 |
| P01-07 | P1 | Wiki/数据库 | MySQL 与 Lucene 派生索引撤回、权限变化、并发更新缺少明确代次门禁 | P01-04 规格前补齐 |
| P01-08 | P1 | 实验 C/D | Top-K 总量、Raw/Wiki 配额、候选合并和查询次数边界未完全定义 | 冻结实验协议前补齐 |
| P01-09 | P1 | 数据/API | 任务书承诺的逻辑数据模型、最小 API 和 W01–W12 矩阵未完整出现在交付文件 | 补齐 P01-02 交付 |
| P01-10 | P1 | 技术栈/环境 | Lucene、MyBatis-Plus、Vite 等版本未锁定；无 Maven Wrapper/构建基线 | P01-04 前锁定依赖和构建入口 |
| P01-11 | P1 | T08 | 正式测试集保管位置、角色和受限运行流程尚未确定 | 正式测试前必须决定 |
| P01-12 | P1 | 交付 | 指定 review 分支不存在 | 本次交付分支已按指定固定 Commit 创建 |

| 编号 | 等级 | 对象 | 问题摘要 | 处理建议 |
|---|---|---|---|---|
| P02-01 | P2 | Embedding | Qwen/BGE 运行器的 query instruction、pooling、归一化与模型 digest 仍待实测 | 单模型端到端验证后锁定 |
| P02-02 | P2 | 资源 | 可用 RAM 3.08 GiB 是检查时快照；模型包大小不等于运行内存 | 先单模型、CLI、离线批量，不并行常驻多模型 |
| P02-03 | P2 | 模型/API | Embedding/LLM 服务故障、超时、重试、限流和成本封顶未形成完整 API 级规则 | P01-04 明确，模型失败与拒答分开统计 |
| P02-04 | P2 | 导入 | 重复导入、幂等键、内容相同但版本/权限不同的去重规则不够具体 | 定义 idempotency key 和唯一性边界 |
| P02-05 | P2 | Lucene | SmartChineseAnalyzer 的版本与行为尚未固定；官方文档标注 API experimental | 固定 artifact 后对中文制度语料做 BM25 对照 |
| P02-06 | P2 | 评测 | A 组中立提示、云端模型快照、温度/采样参数应固定并记录 | 预登记生成配置 |
| P02-07 | P2 | 前端 | Vue/Vite/Element Plus 版本未固定，但 UI 可后置 | CLI/API 通过后再做最小 UI |
| P02-08 | P2 | 数据集 | Q18 的冲突另一方来自 LC-004 转述，原始第二份文件不在语料中 | 仅称“已知冲突处理”测试，不宣称自动冲突发现 |
| P02-09 | P2 | 时区 | 日期字段、半开区间和日期边界的时区/精度尚待确认 | 统一时间语义，不自行假设时区 |

| 编号 | 等级 | 对象 | 问题摘要 | 处理建议 |
|---|---|---|---|---|
| P03-01 | P3 | UI | 最小 Vue 页面可后置 | 保持 CLI/API 优先 |
| P03-02 | P3 | RAG 平台 | 当前不部署完整 RAGFlow 是合理的 | 仅在自主路线出现具体缺口时重新评估 |
| P03-03 | P3 | 评测框架 | 首版使用标准库脚本和人工评分可接受 | 暂不引入 RAGAS/DeepEval 等重依赖 |

## 4. T01–T08 逐项审查

| 编号 | 结论 | 已具备内容 | 缺口/边界 | 建议 |
|---|---|---|---|---|
| T01 历史时点与未来隔离 | 部分通过，P1 | 区分发布时间、生效时间、有效区间和撤回；未来文档不得进入当前检索/Wiki；历史题不进入首轮主评分 | “查询时点”由谁确定、默认 as_of、日期/时区精度、历史模式是否有 API/UI 未定；published_at 是发布时间还是系统可见时间需明确 | 首轮用户问答建议只用服务端当前时点；历史题保留为独立生命周期测试，不进入主指标；如需历史能力，使用受限评测入口并明确 as_of |
| T02 复合权限 | 部分通过，P1 | 服务端 principal、默认拒绝、权限前置过滤、生成前/响应前/引用详情复核、Wiki 权限不宽于来源权限 | V0.2 ACCESS_SCOPE_MATRIX 明确 admin 无正文读取权、“+”为同维度并集、角色与部门 AND；V0.1 对 admin 和 manager+hr 仍待确认，存在数据集/契约不一致 | 负责人决定实验身份矩阵；若沿用 V0.2，明确 admin 仅管理不读正文，manager+hr 为 OR，角色与部门 AND；不得把实验矩阵等同正式 OA RBAC |
| T03 有效期/替代/撤回 | 部分通过，P1 | 半开区间候选、替代关系、撤回事件独立建模；不以 status=current 代替时间判断 | NT-003 manifest 当前仍为 status=current、expiry_date=null，而正文明确 2026-08-31 自动失效；NT-006 effective_date 为 2026-12-18，status 却 current；日期边界和时区未定 | 有效性应由发布时间/生效/失效/撤回/权限组合计算；状态枚举不必强制增加 expired，可将过期作为派生判定；明确日期型 end date 转半开区间的规则 |
| T04 稳定 ID/版本/哈希 | 部分通过，P1 | 逻辑 ID、不可变版本、章节 ID、原始字节哈希、规范化文本哈希、dataset release 和 evidence ID 已区分 | section_id 跨版本映射策略、canonicalization 算法/版本、Git object ID 与文件内容 SHA-256 的区别未明确；替代链循环/断链策略不够具体 | 定义不可变版本快照；章节映射失败时拒绝自动继承；Git object ID 单独记录，SHA-256 明确对哪一串字节计算 |
| T05 AND/OR 证据与评分 | 部分通过，P1 | 必需事实 AND、同事实替代来源 OR；初始检索与最终 prompt 分开评分；空分母 N/A | 当前文字未明确表示“同一断言必须由多个证据联合证明”的 AND 证据集；EvidenceRecall、CompleteCoverage 的 group 满足规则和重复证据去重细则仍不够原子 | 推荐模型：每个 required assertion 对应一个或多个完整 evidence set；set 内证据 AND，多个 set 之间 OR；所有 required assertion 之间 AND。按实际证据内容充分性计分 |
| T06 Unicode 偏移 | 基本通过，P2 | code point、左闭右开、Java offsetByCodePoints、严格 UTF-8、非法序列/BOM/越界拒绝 | “原文”究竟是 raw bytes 解码文本还是 canonical text 尚需与 T07 统一；需真实 Java 导入器测试 | 偏移绑定明确的 canonical_text_sha256；测试补充平面字符、组合字符、CRLF/LF、空文本、非法 UTF-8、越界和摘录一致性 |
| T07 原始字节/换行 | 部分通过，P1 | 意识到 core.autocrlf=true 风险；不改全局 Git 配置；保留历史 blob | 候选写法同时出现 -text 与 text eol=lf，两者行为不同；“Git Blob SHA-256”可能与 Git object ID 混淆 | 按文件类别选定策略：需要仓库/工作区统一 LF 的文本用 text eol=lf；必须保留逐字节内容的文件用 -text。分别验证 Blob bytes、工作区 bytes 和 canonical text hash |
| T08 测试集/gold 隔离 | 方向通过，待决策 P1 | 不将正式 60 题/gold 放入共享仓库；构建器/调参不能读取；仅共享 hash、统计和受控聚合结果 | 保管位置、命题者、审核者、运行者、评分者和注入/回收流程未确定；正式测试集尚未生成 | 负责人指定独立保管位置及访问角色；测试问题、gold、日志和导出文件均按受限数据管理；开发集不得作为正式成绩 |

### T01–T08 总体判断

没有发现需要推翻这八项设计方向的问题，但 T01/T02/T03/T04/T05/T07 的契约表达还不足以直接转化为无歧义的实现与测试。T08 方向正确，但必须由负责人决定隔离机制。

## 5. F01–F06 逐项审查

| 编号 | 审查结果 | 证据与问题 | 建议 |
|---|---|---|---|
| F01 病假证明冲突 | 未关闭，P1 | HR-004 §2.2 规定 1 天及以上需证明；LC-001 §2.2 规定 3 天及以上。LC-001 §1.1/§8.5 明确完整替代 HR-001，不等于替代 HR-004。HR-004 仍为独立配套文件，两个规则存在重叠冲突。DEV-Q05 Gold 同时引用 EV-012 与 EV-013，不能消除规则冲突 | 负责人/语料负责人必须选择：明确 HR-004 相关条款被修订/替代；或保留冲突并把相应问题改为正确拒答。不得由模型或 03 擅自选边 |
| F02 事假提前申请冲突 | 未关闭，P1 | HR-004 §3.1 规定提前 1 个工作日；LC-001 §2.1 规定提前 2 个工作日。LC-001 未声明替代 HR-004 的该条款 | 与 F01 一并明确适用关系，或保留为冲突拒答测试；不得静默认定较新文档优先 |
| F03 请假审批与五态 | 通过，保留回归 | LC-001 §3.1/§3.2 与 D-009 的 ≤3 天主管终审、>3 天主管初审+人事复核一致；LC-001 §4.1 明确五态，§4.2 明确不增加第六态 | P01-03 保持 D-009 五态；不得新增第六种主状态。实验规则不得扩写正式 OA 的退回/重新提交规则 |
| F04 真正跨文档题 | 基本通过，P2 | V0.2 DEV-Q12～Q15 Gold 证据分别来自至少两份授权有效文档，且修订报告记录 cross-doc-real 检查 | 保持主实验题独立命题；不要因为 Wiki 产物调整题目。Q18 是已知冲突声明场景，第二方文件未入库，不应宣称系统主动发现冲突 |
| F05 外出申请证据 | 未完全关闭，P1 | AT-007 §2.1 明确外出登记包括外出事由、外出地点、预计返回时间；DEV-Q15 的题干询问核心时间内外出如何处理，但 Gold 的 reference_answer/required_facts 只写事由与预计返回时间，遗漏地点 | 若题目考查登记字段，Gold 必须包含地点；若不考查地点，应在题干/评分标准中明确缩小范围，保持题目、证据、Gold 一致 |
| F06 有效期/未来生效 | 未关闭，P1 | NT-003 正文载明 2026-08-31 自动失效，但 manifest status=current、expiry_date=null；NT-006 effective_date=2026-12-18，manifest status=current。V0.2 修订说明已将此问题留给 P01 | 明确日期有效区间、未来文档隔离及过期派生状态；不必为此擅自增加新的状态枚举。V0.3 重算元数据哈希并复核所有受影响证据 |

## 6. 总体架构与技术兼容性

### 6.1 总体架构

候选架构是适度的，组件职责基本清晰：

- Spring Boot：文档/Wiki 生命周期、权限与时效过滤、检索编排、实验记录。
- MySQL：实验数据和生命周期元数据权威存储。
- Lucene：BM25 关键词检索派生索引。
- Ollama：本机 Embedding HTTP 运行器。
- Java exact cosine：小规模 Dense 排序。
- 单一云端 LLM：统一生成模型。
- Vue：在 API/CLI 闭环后补最小 UI。

不建议首轮引入 RAGFlow 全平台、Qdrant、Milvus、pgvector、Redis、MQ、微服务或复杂 Agent。RAGFlow 可作为源码参考，不应因参考价值而成为必须部署组件。

### 6.2 Java/Spring/Lucene/MyBatis-Plus

官方资料核对：
- Spring Boot 3.2.5 要求 Java 17，Maven 3.6.3 或更高版本；本机 JDK 17.0.12 满足 Java 版本要求，但 JAVA_HOME 无效、全局 Maven 缺失。
- Lucene 9.12.x 的 Java 基线为 Java 11+，与 JDK 17 基本兼容。
- MyBatis-Plus 官方区分 Spring Boot 3 专用 starter：mybatis-plus-spring-boot3-starter。不能仅凭“MyBatis-Plus”名称推断具体依赖树无冲突。
- SmartChineseAnalyzer 在 Lucene 9.12.3 API 文档中存在，但文档提示 API experimental；中文切词效果仍需在本项目模拟制度语料中比较。

当前没有 OA Knowledge Lab pom.xml、依赖锁定文件或真实构建，因此只能给出“基础版本关系未发现冲突”，不能声称整个依赖组合已编译通过。

建议冻结前锁定：
- Spring Boot 3.2.5；
- MyBatis-Plus Spring Boot 3 starter 的精确版本；
- Lucene 精确版本及 lucene-analysis-smartcn 依赖版本；
- Maven Wrapper 版本；
- Node/Vite/TypeScript/Element Plus 版本；
- Ollama 版本、模型 tag 和 digest；
- Embedding 维度、查询指令、池化/归一化、tokenizer 与分块配置。

### 6.3 模型与本机资源

P01-01 实测快照：
- RAM 总量 15.25 GiB，可用 3.08 GiB；
- RTX 3060 Laptop 独显 6144 MiB，检查时可用 5274 MiB；
- Ollama 未安装；
- 无模型实例；
- 没有执行推理、tokenizer 或吞吐测试。

官方 Ollama 模型库显示：
- BGE-M3 模型包约 1.2GB；
- Qwen3-Embedding 0.6B 模型包约 639MB。

模型文件大小不是运行时 RAM/VRAM 峰值。不能据此断言二者都能在 IDE、MySQL、Spring Boot、Vite 并行运行时稳定工作。

建议：
1. 首轮只选择一个 Embedding 模型。
2. 若负责人希望优先降低模型磁盘占用，可将 Qwen3-Embedding 0.6B 作为先行实测候选，但不代表它一定更省运行内存或检索效果更好。
3. 先 CLI/API 批量向量化，避免同时常驻完整前后端和多个模型。
4. Ollama Embed API 默认 truncate 为 true；实现时显式设置 truncate=false，超长输入返回错误并记录，避免静默截断。
5. 模型 digest、量化、维度、query instruction、pooling、normalization 任一变化均创建独立索引版本。

### 6.4 数据存储与 Lucene

Float32 BLOB + Java exact cosine 适合小规模可解释基线。按 1024 维计算，单向量原始数据为 4096 bytes；10,000 条约 39.06 MiB，不含对象、元数据、索引、缓存和并发开销。

首轮不需要 ANN。Lucene 先仅承担 BM25，避免把 Lucene 向量字段的维度限制与 MySQL BLOB + Java exact cosine 混为一谈。

MySQL 8.1.0 是本机当前服务版本，正式 OA 目标仍是 MySQL 8.0；Lab 必须独立 schema/账号，不触及 oa_system。不要使用仅在 MySQL 8.1/HeatWave 才有的能力作为 MVP 必需条件。

## 7. Wiki/RAG 生命周期与安全审查

### 7.1 设计合理部分

- Raw 原文不可变，Wiki 是持久化主题知识页，Schema 是维护规范。
- Wiki 由固定主题与同权限来源构建，不做自由 Agent 自动分类和自动发布。
- LLM 候选生成后做结构、来源、权限检查和人工审核。
- 更新时从受影响主题全部有效来源重新构建。
- 发布前检查来源版本、权限和主题版本；过期候选拒绝。
- Wiki 不决定制度优先级，不覆盖原始制度。
- 文档内容作为不可信数据，不执行文档内指令。
- LLM 无业务写能力。
- Wiki 不可用可 Raw-only 回退，并保留原实验组标签及回退记录。

### 7.2 必须补充的可执行契约

MySQL 是权威状态、Lucene 是派生索引时，必须明确：
1. 每个 Wiki/索引发布代次绑定来源快照和权限快照；
2. 发布指针只指向完全构建并通过校验的 generation；
3. 撤回/权限变化先使旧 generation 在权威状态层不可用，再异步清理 Lucene/向量/缓存；
4. 查询候选必须在权威元数据层重新校验文档版本、有效期、权限和 generation；
5. 如果 Lucene 返回旧候选，但 MySQL 已撤回或权限已变化，必须丢弃，不能进入 prompt；
6. 查询生成期间来源状态变化，响应前复核失败则丢弃结果或拒答；
7. 构建失败不得自动回退到已失效旧 Wiki；
8. 旧缓存不能绕过权威状态校验。

V0.1 已表达 fail closed 和响应前复核方向，但还没有给出足够明确的 generation/state 规则及对应 W 用例。这是实现前的 P1。

### 7.3 Wiki 是否值得保留

当前设计正确地把 Wiki 当作实验变量，而不是预设结论。

如果 D 组在相同上下文预算下没有稳定改善证据覆盖、回答正确性或引用质量，或者构建/审核/更新成本明显过高，应允许缩小 Wiki 范围或退回 Raw RAG。不能为了证明 Wiki 有效而修改问题、测试集或评分标准。

## 8. 检索和实验设计

### 8.1 A/B/C/D 组

| 组 | 设计 | 审查意见 |
|---|---|---|
| A | 纯 LLM，无企业资料 | 作为无知识基线合理；提示词必须中立，不能强迫引用不存在的资料 |
| B | Raw + BM25 + LLM | 关键词基线合理；固定 Lucene 版本、Analyzer、字段和 BM25 参数 |
| C | Raw + Dense RAG + LLM | 语义检索基线合理 |
| D | Raw + Wiki Dense 联合检索 + LLM | Wiki 整体干预合理，但必须定义检索候选预算与 Raw/Wiki 合并规则 |

### 8.2 C/D 公平性

V0.1 已要求相同模型、语料、权限、原文分块、K、提示词协议和总上下文预算，方向正确。

尚需补充：
- K=5 是 C/D 各自总候选数，还是 Raw=5、Wiki=5 后合并；
- D 的 Wiki 候选和 Raw 补充原文是否共同受同一个总 K 约束；
- 去重后空位是否补召回；
- 是否允许 D 多一次检索请求或额外 query rewrite；
- 两组是否使用同一 exact cosine、相同 query instruction 和相同候选权限集合；
- 同一生成模型的精确版本、参数、超时和重试如何锁定。

建议首轮定义固定总候选上限 K_total=5，并明确 Raw/Wiki 的分配及合并算法；所有 Wiki 与原文证据计入同一上下文 Token 预算。如果希望 D 采用额外检索步骤，应把它定义为“Wiki-assisted 系统整体干预”，不得将差异全部归因于 Wiki 文本本身。

### 8.3 指标与统计

指标方向充分：
- EvidenceRecall@K；
- CompleteCoverage@K；
- Hit@K、MRR@K；
- 回答 0/1/2、满分率；
- 引用支持准确率、引用完整率、缺失率；
- 正确拒答率、错误拒答率；
- P50/P95、Token、费用、失败率；
- Wiki 构建、更新、人工审核成本。

需要将主指标预先指定，辅助指标探索性报告；空分母 N/A；A 组检索/引用指标 N/A；超时/服务故障不得算正确拒答。C/D 逐题配对，按题族/文档簇 bootstrap；簇数量不足时仅描述性分析。第二评分人不能安排时如实披露，不虚报 Cohen's κ。

60 道正式测试题尚未生成。当前仓库只有 20 道开发题和 dev gold；没有发现正式 test/gold 文件。这符合 T08 的隔离方向，不构成测试集已完成的证据。

## 9. 数据模型与 API 契约完整性

V0.1 及 R06/R08 已提出概念实体：
- RawDocument / RawVersion
- WikiPage / WikiVersion
- SourceReference
- WikiLink
- ChunkEmbedding
- BuildRecord
- ExperimentRun

但 P01-02 任务文件还要求逻辑数据模型、最小 API 草案和 W01–W12 验收矩阵。当前固定 Commit 中只有一份候选契约文档，没有独立交付的 API/数据模型/W 矩阵完整工件。

建议至少明确下列接口能力，不要求本阶段编写完整 DDL：
- 文档导入及导入结果；
- 文档版本/有效性/权限元数据读取；
- Wiki 构建任务创建、状态查询、失败重试；
- Wiki 候选审核、发布、撤回；
- 文档更新/撤回与受影响主题失效；
- Raw/Wiki 检索；
- 问答及拒答；
- 引用详情（重新鉴权）；
- 实验运行创建、结果导出；
- 巡检和索引重建。

逻辑模型应明确版本唯一性、来源引用、权限快照、索引代次、构建状态、人工审核记录、撤回事件、幂等键和实验配置哈希。

## 10. 安全及数据风险

| 风险 | 当前设计 | 尚需测试 |
|---|---|---|
| 默认拒绝 | 已提出 | 空身份、未知角色、缺部门、多个角色/部门组合 |
| Wiki 权限扩张 | 来源权限交集 | 混合来源、来源撤权、旧 Wiki 和旧引用 |
| 撤回旧索引 | 已要求失效 | Lucene stale hit、缓存、并发查询 |
| 引用越权 | 打开时重新校验 | 直接调用引用 API、猜测 ID、权限变更后重放 |
| Prompt injection | 文档视为不可信数据 | 文档要求泄密、忽略系统指令、诱导工具调用 |
| 云端外发 | 仅模拟数据；真实敏感资料需批准 | API 供应商、区域、留存、训练使用、账单与密钥 |
| 模型服务失败 | 有 Raw-only Wiki 退路 | Embedding 不可用、LLM 超时、网络中断、限流、重试 |
| 旧模型向量 | 版本变化重建索引 | 模型 tag 不变但 digest 变化、维度/前缀/归一化变化 |
| 重复导入 | 有内容去重方向 | 同字节、不同版本、权限不同、并发重复提交 |
| 数据/索引不同步 | Lucene 为派生索引 | DB commit 后索引失败、重建中断、过期 generation |

## 11. 尚未验证的事项

本轮没有运行任何实验或软件。以下均未验证：
- Java 项目依赖树和 Maven 构建；
- MyBatis-Plus 与 Spring Boot 3.2.5 的实际依赖兼容；
- Lucene 9.x 具体版本、SmartChineseAnalyzer 和中文检索效果；
- Ollama 安装及 BGE-M3/Qwen3 推理；
- 实际 RAM/VRAM 峰值、批量吞吐和延迟；
- Tokenizer 截断行为；
- MySQL 实验 schema、账号和 SQL；
- Float32 BLOB 往返、字节序和 exact cosine；
- 数据库/Lucene 一致性、撤回和并发；
- API 连通、云端费用、供应商数据政策；
- 任何 RAG/Wiki 实验结果；
- C/D 指标、人工评分、统计区间；
- W01–W12 实际测试。

任何开发者报告中的历史验证数字只证明其报告所述执行，不替代本轮独立复测。

## 12. 修订建议与决策入口

负责人逐项决策前，建议 02 对 V0.1 做一次小范围修订，不需要重新进行 R03–R07 全套研究，也不需要推翻架构：

1. 明确 F01/F02 采用“修订优先”还是“保留冲突并拒答”；
2. 补齐 F05 地点事实；
3. 将 V0.2 admin/角色/部门规则与 T02 对齐；
4. 明确 NT-003 失效边界和 NT-006 未来生效；
5. 统一 raw bytes、canonical text、Git object ID、SHA-256 和 code point offset；
6. 定义 assertion 的证据组合结构；
7. 明确 generation 门禁与撤回/权限失效顺序；
8. 固定 C/D 总候选预算与模型配置；
9. 补齐逻辑数据模型、最小 API 和 W01–W12 矩阵；
10. 固定依赖和构建工具链。

负责人可以先对本报告第 3 节的 P1 决策逐项确认，再由 02 修订契约。所有候选仍须明确标注，不能将审查建议直接写成已批准决定。

## 13. 与正式 OA 基线的边界

- 本次对象是独立 OA Knowledge Lab 仓库，不是正式 OA 仓库。
- 不修改正式 OA 九张核心表。
- 不修改 Task 0。
- D-009 五态和请假审批阈值继续有效。
- D-013 未因本次审查而修订。
- D-016、D-017、D-018 等正式决策不变。
- Lab 模拟权限矩阵不能替代正式 OA RBAC。
- Lab MVP 不能被描述为正式 OA 智能模块已实现。

## 14. 证据与参考来源

### GitHub 固定 Commit

- 核心契约：https://github.com/zoujunh/OA-Knowledge-Lab/blob/0ba4762bb82ae09eae55341db743655b2eb3b64e/docs/design/P01_MVP_TECHNICAL_CONTRACT_CANDIDATE_V0.1.md
- 决策记录：https://github.com/zoujunh/OA-Knowledge-Lab/blob/0ba4762bb82ae09eae55341db743655b2eb3b64e/docs/DECISIONS.md
- 项目状态：https://github.com/zoujunh/OA-Knowledge-Lab/blob/0ba4762bb82ae09eae55341db743655b2eb3b64e/docs/PROJECT_STATUS.md
- P01-01 环境报告：https://github.com/zoujunh/OA-Knowledge-Lab/blob/0ba4762bb82ae09eae55341db743655b2eb3b64e/docs/deliveries/P01_01_ENV_CHECK_DELIVERY.md
- MUSE-002：https://github.com/zoujunh/OA-Knowledge-Lab/blob/0ba4762bb82ae09eae55341db743655b2eb3b64e/docs/reviews/MUSE_002_R07_CROSS_REVIEW.md
- MUSE-003：https://github.com/zoujunh/OA-Knowledge-Lab/blob/0ba4762bb82ae09eae55341db743655b2eb3b64e/docs/reviews/MUSE_003_INDEPENDENT_REVIEW.md
- V0.2 修订说明：https://github.com/zoujunh/OA-Knowledge-Lab/blob/0ba4762bb82ae09eae55341db743655b2eb3b64e/datasets/OA-KB-Eval-V0.2/reports/V0_2_REVISION_NOTES.md
- V0.2 权限矩阵：https://github.com/zoujunh/OA-Knowledge-Lab/blob/0ba4762bb82ae09eae55341db743655b2eb3b64e/datasets/OA-KB-Eval-V0.2/metadata/ACCESS_SCOPE_MATRIX.md
- V0.2 Gold：https://github.com/zoujunh/OA-Knowledge-Lab/blob/0ba4762bb82ae09eae55341db743655b2eb3b64e/datasets/OA-KB-Eval-V0.2/gold/dev.jsonl

### 官方技术资料（本次外部核验）

- Spring Boot 3.2.5 系统要求：https://docs.spring.io/spring-boot/docs/3.2.5/reference/html/getting-started.html
- Lucene 9.12.3 系统要求与发行版：https://lucene.apache.org/core/9_12_3/SYSTEM_REQUIREMENTS.html
- Lucene SmartChineseAnalyzer：https://lucene.apache.org/core/9_12_3/analysis/smartcn/org/apache/lucene/analysis/cn/smart/SmartChineseAnalyzer.html
- MyBatis-Plus Spring Boot 3 starter：https://baomidou.com/en/getting-started/install/
- Ollama BGE-M3：https://ollama.com/library/bge-m3
- Ollama Qwen3-Embedding：https://ollama.com/library/qwen3-embedding
- Ollama Embed API：https://docs.ollama.com/api/embed
- Qwen3-Embedding 官方模型卡：https://huggingface.co/Qwen/Qwen3-Embedding-0.6B
- Git 属性及换行规则：https://git-scm.com/docs/gitattributes
- Git 对象哈希格式：https://git-scm.com/docs/hash-function-transition

### 证据等级

- A：固定 Commit 的实际文件、GitHub 原始内容、P01-01 原始日志和 V0.2 语料原文。
- B：官方技术文档、官方模型库/模型卡。
- C：MUSE/02/Codex/Antigravity 交付报告和研究声明；仅证明其报告内容。
- D：未实测的经验推断或待验证假设。

## 15. 最终审查声明

**最终结论：B｜有条件通过。**

总体架构可保留，允许进入负责人逐项决策；F01/F02、F05、T02、T03、T04/T06/T07、T05、索引一致性、实验公平性、数据/API 交付完整度和依赖锁定必须显式处理。

本次未修改业务代码、数据库、正式 OA、正式决策或原始数据集；未运行构建、模型、SQL 或实验。审查报告不等于技术契约批准，也不等于 P01-02 验收或 P02 开发授权。
