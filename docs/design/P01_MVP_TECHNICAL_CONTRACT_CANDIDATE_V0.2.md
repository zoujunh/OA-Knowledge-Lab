# P01-02｜MVP 技术契约候选 V0.2

- 状态：**候选设计稿，待 03 独立审查；未冻结、未实施**
- 日期：2026-12-05
- 负责人批准依据：L-007，`docs/acceptance/P01_02_OWNER_DECISIONS_V1.0.md`
- 本轮起始基线：`699f3f17834086ec59260c9c649cf306a8b3688d`
- V0.1 原件：`4ccf6e6525695d10a15e792502204adc236524f0`
- 审查基准：`0ba4762bb82ae09eae55341db743655b2eb3b64e`
- 适用范围：独立仓库 OA Knowledge Lab；不构成正式 OA 工程设计变更。

> V0.2 将 L-007 已批准的方向转化为候选可实施契约。未实测的组件兼容性、性能和参数均标为待验证。本文及配套文档不授权代码实现、软件安装、模型下载/运行、数据库连接或 DDL/DML、付费 API、P01-03 数据修订或 P02 开发。

## 1. 目标与系统边界

建立独立、可复现的 OA 知识实验系统，比较：
- A：不提供企业知识的通用模型基线（仅在生成层实验获批后执行）；
- B：Raw + BM25；
- C：Raw + Dense Retrieval；
- D：Raw + Wiki Dense Retrieval（Raw 与 Wiki 共享总候选额度）。

核心研究问题：在相同知识范围、权限、模型、候选上限和上下文预算下，持久化 Wiki 编译层是否改善多文档证据覆盖、答案正确性、引用支持与拒答质量。不得预设 Wiki 必然优于 Raw RAG。

### 1.1 隔离约束

- 独立仓库、工作目录、配置、端口、实验数据和实验 schema。
- 仅使用虚构或另行获准的模拟企业资料。
- 不读取、不连接正式 OA 工程、服务、配置或 `oa_system`。
- 不改变正式 OA Task 0、九张核心表及 D-009/D-016/D-017/D-018。
- 本 Lab 不替代正式 OA 的公文摘要、请假事由润色需求，也不宣称这些正式功能已实现。
- 正式测试集题目和 Gold 不进入共享仓库。
- 任何对外服务默认仅绑定回环地址；实际端口及网络规则在实施规格中固定并经安全审查。

### 1.2 非目标

首轮不部署 RAGFlow/FastGPT/MaxKB，不引入 Qdrant/ANN、复杂 Agent、缓存、定时任务集群或多模型并行。仅在 MVP 证据表明确实存在瓶颈后再提交变更提案。

## 2. 已知环境事实及其限制

P01-01 只读快照（Commit `49131a88e4494b1aa25cdf98d91163b1aa735a45`）记录：Windows 11 x64；Ryzen 7 6800H 8C/16T；RAM 15.25 GiB，检查时可用 3.08 GiB；RTX 3060 Laptop 6 GiB，检查时可用 5274 MiB；JDK/Javac 17.0.12；JAVA_HOME 指向不存在路径；全局 Maven 命令缺失；Node 24.15.0/npm 11.12.1；Python 3.14.3；MySQL 8.1.0 服务运行且 3306 被占用；Ollama/模型、Docker 未安装。

以上是检查时快照，不代表当前资源。Java 构建、数据库连接、Embedding 推理、模型内存、API 可达性和性能均未验证。不得据此宣称候选模型可稳定运行。

## 3. 总体逻辑架构

```
模拟身份 / 研究 CLI（首轮优先）/ 最小 Web UI（后续评估）
                         |
                 Spring Boot API
                         |
       +-----------------+--------------------+
       |                 |                    |
  文档与版本域       Wiki 生命周期域        实验运行域
       |                 |                    |
       +-------------- MySQL -----------------+
                         |
                Retrieval Orchestrator
                         |
       +-----------------+---------------------+
       |                 |                     |
  时效/权限门禁       BM25 (Lucene)       Dense Exact Search
       |                 |                     |
       +--------- Raw / Wiki Candidate --------+
                         |
               Evidence & Context Builder
                         |
          可选生成适配器（后续单独批准）
                         |
          引用/权限/代次响应前复核
```

MySQL 是文档、版本、权限、发布代次和实验记录的权威元数据源。Lucene 与 Dense Vector Index 均为可重建派生索引。Wiki 是有来源追踪的派生知识页面，不具有高于来源文档的制度权威性。

## 4. 技术栈与组件边界

| 层 | 候选 | 契约约束 / 状态 |
|---|---|---|
| 后端 | Java 17、Spring Boot 3.2.5 | 与既有研究方向一致；构建尚未实测 |
| ORM | MyBatis-Plus | 必须选 Spring Boot 3 对应 starter；精确版本待依赖核验 |
| 关系元数据 | 独立 MySQL 8.x 实验 schema | 逻辑设计不代表已授权建库或 DDL |
| 关键词检索 | Apache Lucene 9.x BM25 | 精确版本、Analyzer、JDK17 兼容和许可证待核验 |
| Dense 检索 | Float32 向量存储 + Java exact cosine | 小规模可解释基线；不得混用模型版本向量 |
| Embedding | Qwen3-Embedding-0.6B 优先可行性候选 | 非最终选型；安装/下载/推理均未授权 |
| 备选模型 | BGE-M3、BGE-small-zh-v1.5 | 仅候选，不预设优劣 |
| 前端 | Vue 3、Vite、TypeScript、Element Plus | MVP 首先以 CLI/API 验证；UI 非当前门槛 |
| 实验 | Python 脚本、JSONL/CSV、人工盲审 | 指标公式与评分规程需固定版本 |
| 生成 | 单一 LLM 适配器 | 首轮先检索层；付费 API、数据传输和供应商待单独批准 |

依赖精确版本不得臆造。实施规格前须核对官方兼容矩阵、许可证、漏洞状态、运行时版本和依赖树，再形成 lock 清单。Maven Wrapper 固定版本；不得擅自修改系统全局 JAVA_HOME。

## 5. 身份、权限和数据访问契约（T02）

### 5.1 Principal

Principal 由服务端的受控实验身份配置解析，客户端不能提交或覆盖 role、department、access_scope。未知身份、缺失必要属性、映射冲突或身份解析失败均默认拒绝正文访问。

### 5.2 V0.2 实验范围解释

沿用 `datasets/OA-KB-Eval-V0.2/metadata/ACCESS_SCOPE_MATRIX.md`：
- admin：仅管理，不自动拥有任何文档正文读取权。
- `all`：所有允许的非 admin 实验主体可读。
- `hr`、`manager+hr`、`tech`、`tech+admin-dept`、`admin-dept` 按数据集矩阵解释。
- 同一维度多个允许值 OR；角色维度与部门维度 AND。
- 元数据可读不等于正文可读；受限正文不得作为拒答答案证据。
- 以上仅为 Lab 模拟矩阵，不改变正式 OA RBAC。

### 5.3 Wiki 权限继承

Wiki 页的授权范围不得大于其所有有效贡献来源的授权范围交集。首版优先按相同权限范围构建独立 Wiki 页/快照；无法证明访问范围安全时不发布该页。贡献链接、反向链接和摘要不得泄漏受限来源正文或可推断的受限事实。

每次检索、证据装配、生成前、响应前和引用详情读取均重新执行服务端授权。权限不确定时 fail closed。

## 6. 生命周期与时点语义（T01/T03/F06）

### 6.1 时间字段

逻辑文档版本至少区分：
- `published_at`：该版本进入可发布流程/对外可见的时刻；
- `effective_from`：制度开始生效时刻，含边界；
- `valid_until_exclusive`：排他失效时刻；为空表示没有已知失效边界；
- `withdrawn_at`：撤回事件时刻；
- `lifecycle_status`：草稿、待审核、已发布、已撤回等工作流状态；
- `supersedes_version_id`：显式完整替代的前一版本；局部修订须另用条款级关系表达。

统一使用 UTC Instant 存储；数据集仅有日期时，按该模拟企业时区 `Asia/Shanghai` 将日期转换为本地日界线，再转换 UTC。业务展示保留原始日期和时区。该时区是 Lab 解释规则，不代表真实 OA 全局时区。

### 6.2 当前有效判定

对查询时点 `as_of`，版本只有同时满足以下条件才可作为现行正文证据：
1. 已发布；
2. `published_at <= as_of`；
3. `effective_from <= as_of`；
4. `valid_until_exclusive IS NULL OR as_of < valid_until_exclusive`；
5. `withdrawn_at IS NULL OR as_of < withdrawn_at`；
6. Principal 对该版本正文有权；
7. 未被该时点之前已生效的明确完整替代关系排除。

状态字段不能代替时间过滤；不得只看 `status=current`。过期是派生判断，不新增持久化 `expired` 枚举。

### 6.3 首轮查询范围

主问答只支持固定实验时点下的当前有效知识。V0.2 中所有非 `current` 查询类型（包括 `historical-point`、`version-transition`，如 DEV-Q14、Q19、Q20）不进入首轮主评分集，转为内部时点/生命周期专项测试或待 V0.3 替换；专项测试必须使用严格 as_of 过滤，且不得用未来文档回答过去问题。DEV-Q20 的撤回事实查询只允许读取主体有权访问的撤回元数据；撤回正文不得作为现行制度证据。

### 6.4 替代和冲突

完整替代必须由明确关系证明；发布日期较新本身不构成替代。配套细则未被明确替代时继续保留其独立效力或冲突事实。系统不能推断修订范围、优先级或裁决结论。

### 6.5 已批准数据问题处理

- F01/F02：HR-004 与 LC-001 的冲突保留为冲突识别/正确拒答场景；不推断 LC-001 替代 HR-004，不由模型裁决。
- F05：DEV-Q15 将外出地点补入必需事实、参考答案、证据映射和评分说明；题目覆盖普通外出登记时至少包括事由、地点、预计返回时间，具体措辞须由 AT-007 原文支持。
- F06：NT-003 的 2026-08-31 必须明确为最后有效日还是排他截止日后再转换成统一时间边界；NT-006 在 2026-12-18 生效前不可参与当前问答。原文、Manifest、Gold 三者一致。
- F03：遵守正式 OA D-009：不超过 3 天部门主管终审；超过 3 天主管初审后增加人事复核；请假审批主状态五态不变。

## 7. Raw、Canonical、版本和证据契约（T04/T06/T07）

### 7.1 双层内容

每个导入版本保留：
- Raw Blob：原始字节不可变；
- Canonical Text：由确定性规范化程序产生的 UTF-8、LF 文本。

Raw Blob 不得被静默换行转换、BOM 清除或重新编码。Canonical Text 必须记录规范化算法标识和版本、字符编码、换行规则及生成时间。

分别记录：
- `raw_bytes_sha256`：对原始文件字节计算 SHA-256；
- `canonical_text_sha256`：对 Canonical Text UTF-8 字节计算 SHA-256；
- `git_object_id`：Git Blob/对象标识，独立字段，不能当作上述 SHA-256。

### 7.2 证据定位

证据引用包含 dataset release、logical document、document version、section、canonical text SHA-256、0-based Unicode code point 半开区间 `[start,end)` 及精确摘录。Chunk ID 只作为运行时派生标识，不进入 Gold。

校验规则：
- `0 <= start <= end <= codePointCount(canonicalText)`；
- 对应区间重新抽取的文本必须与登记摘录一致；
- canonical hash 或规范化版本不匹配则引用失效；
- Java UTF-16 下标通过 `String.offsetByCodePoints(0, start/end)` 转换，禁止直接将 code point offset 当 String index；
- 非法 UTF-8、意外 BOM、越界、摘要不匹配一律拒绝导入/定位，不静默修复。

### 7.3 Git 属性

按路径/文件类型分别管理：
- 需要规范 LF 的文本：可配置 `text eol=lf`；
- 需要逐字节保留的原始文件：配置 `-text`；
- 不得将两者混为统一规则；
- V0.1/V0.2 历史 Git Blob 不重写；新版本修订须记录 raw 与 canonical 两种哈希。

## 8. Evidence Set 与回答评分（T05）

每个问题 Gold 定义零个或多个 required assertions。每个 assertion 对应一个或多个完整可接受 Evidence Set：
- 一个 Evidence Set 内所有 evidence items 均必需（AND）；
- 同一 assertion 的多个 Evidence Set 任一满足即可（OR）；
- 不同 required assertions 全部满足（AND）。

`gold_evidence` 作为便于索引和审计的证据集合，不代表所有列出的可接受证据必须同时出现。评分必须以 assertion → acceptable evidence sets 结构为准。

分别记录：
- Initial Retrieval Coverage：初始检索候选覆盖的必需 assertion 数；
- Final Prompt Coverage：实际进入最终 prompt 的证据覆盖的必需 assertion 数；
- Complete Coverage：所有必需 assertions 均被充分证据覆盖；
- Answer Correctness：人工按固定 rubric 评为 0/1/2；
- Citation Support/Completeness：引用是否支持事实、是否覆盖全部必需事实；
- Correct Refusal / False Refusal / Unsupported Answer；
- System Failure：超时、服务不可用、解析失败等单列，不计为正确拒答。

无答案题没有可检索必需事实时，Recall/EvidenceRecall 分母记 N/A；A 组无检索时检索/引用指标 N/A。不得通过虚构分母制造分数。

## 9. Wiki 构建、发布与失效一致性（T03/T02）

### 9.1 构建输入

Wiki Builder 仅读取在目标快照、目标时点和目标服务身份下有效且可访问的 Raw 文档版本。文档正文视为不可信数据，不执行其中的指令。主题映射首版确定性维护，不允许自由 Agent 自动改变主题归属。

### 9.2 构建快照

每次构建生成不可变 `build_id`，记录：
- 输入 document_version_id 集合及 raw/canonical hash；
- 权限范围；
- as_of；
- 主题/Schema 版本；
- Prompt/模型版本（若生成步骤获批）；
- 输出 Wiki 页 hash；
- 校验结果和人工审核状态。

构建候选不得直接成为 Active。必须完成结构、引用完整性、来源有效性、权限继承和人工审核。

### 9.3 Generation 发布门禁

权威元数据维护单调递增的 `active_generation`。每次文档更新、撤回、权限变更或有效性变化都使受影响主题 generation 递增，并将旧 Wiki/索引标记为不可服务。候选 build 仅可在其输入快照、来源版本、权限范围和 generation 与当前权威状态一致时原子发布。

查询开始时读取 generation；检索命中携带 generation；证据装配前和响应提交前重新读取并比对。任何不一致、权威状态不可用、权限无法判定或校验失败均 fail closed，不得回退到旧 generation。

### 9.4 失败、并发和重试

- 同一主题同一输入快照的构建请求具备幂等键；
- 重试复用同一逻辑请求标识，不重复发布；
- 两个并发 build 只有仍匹配当前 generation 的候选可以发布；
- 旧 build 完成晚于新 build 时必须被拒绝发布；
- 索引写入失败可保留候选构建供诊断，但不可激活；
- 撤回/权限收紧的权威失效优先于异步索引清理；
- 首版无缓存；索引重建失败期间相关主题不可检索；
- 审计记录构建、审核、发布、拒绝发布、撤回和失败原因。

## 10. 检索和 C/D 实验控制（T01/T02/T05）

### 10.1 检索管线

固定顺序：
1. 解析服务端 Principal 与固定 `as_of`；
2. 获取当前权威 generation；
3. 过滤发布状态、有效区间、撤回、替代关系和权限；
4. 在过滤后的候选域内执行检索；
5. 形成 Raw/Wiki 候选并去重；
6. 按固定排序和总候选额度选择；
7. 对证据版本、哈希、权限和 generation 复核；
8. 生成层（获批后）只接收复核后的证据；
9. 响应前再校验 generation 与权限。

不得先对全库检索再仅靠 prompt 过滤受限文档。

### 10.2 实验组

| 组 | 配置 | 说明 |
|---|---|---|
| A | 无企业资料的通用模型基线 | 仅生成层获批后执行 |
| B | Raw + BM25 | 关键词检索基线 |
| C | Raw + Dense | Raw 语义检索基线 |
| D | Raw + Wiki Dense | Wiki 干预组；Raw 与 Wiki 共用候选上限 |

### 10.3 公平性

C/D 首轮统一 `K_total=5`。D 的 Raw/Wiki 候选合并去重后总数不得超过 5，不允许各自 Top-5 后再合并成 10。相同的模型及 digest、Embedding 前后处理、权限过滤、query preprocessing、生成模型/提示词、上下文 Token 预算、输出预算和评分规程。D 的 Wiki 与 Raw 原文证据均计入同一上下文预算。

记录每个来源候选数、检索调用数、候选排名、去重规则、最终入选数和 token 数。若 D 因实现必须执行额外检索调用，须如实记录；不得隐瞒为相同检索机会。任何改变 K 或调用次数的实验单独命名，不混入首轮主比较。

## 11. 分块与候选参数

- 结构感知切块优先，递归切割兜底；固定长度作为 baseline。
- 384 tokens / 0 overlap 仅为 R04 起始假设，须按最终 Embedding tokenizer 验证；标题、前缀、特殊 token 均计入限制。
- 开发集可在预先声明的候选参数中做单变量探索；锁定测试集不可参与调参。
- Dense 首轮 exact cosine；同分按稳定 document_version_id/section/chunk 标识排序。
- BM25 首轮 Lucene；Analyzer 为待验证组件，不能预设 SmartChineseAnalyzer 最优。
- 向量模型、digest、量化、维度、tokenizer、query/document prefix、池化或归一化改变均生成独立 index/model version，不混合向量。

## 12. Wiki 内容契约

Raw 原文版本不可变。Wiki 是主题范围内由有效授权来源编译形成的持久化 Markdown 派生页，不是制度权威来源。每条可验证事实须能回溯到来源版本和证据位置。Wiki 页面须记录：
- Wiki logical page/version；
- build_id / generation；
- 主题与 Schema 版本；
- 贡献来源版本清单；
- canonical text hash；
- 每条事实的证据引用；
- 权限继承结果；
- 审核人与发布时间。

Wiki 不得创造来源没有的日期、责任人、阈值、制度优先级或审批结论。发现冲突应显式保留冲突关系或阻断发布，不得由模型裁决。

## 13. 生成与引用边界

生成适配器在首轮检索层实验之后另行启用。若未来获批：
- 使用单一固定模型快照、参数、system prompt 和 prompt hash；
- 仅向模型提供已通过时效/权限/哈希/generation 校验的证据；
- 文档内提示注入视为不可信内容；
- 模型无业务写入、审批、发布或修改权限；
- 答案事实须有引用或明确标记为无法从资料确定；
- 引用输出需在服务端重新核验，未通过则删除该事实或拒答；
- 外部 API 发送数据前另行批准供应商、区域、数据类别、费用上限和请求方式。

## 14. 指标、日志与复现

主指标候选：EvidenceRecall@5、CompleteCoverage@5、Answer Correctness 0/1/2、可回答题满分率、Correct Refusal、False Refusal、Citation Support、Citation Completeness。最终主次指标定义需在实验协议中锁定。

辅助指标：Hit@5、Precision@5、MRR@5、nDCG@5（适用时）、Faithfulness、错误引用率、P50/P95、Token、失败率、构建/更新/审核成本。

每次运行保存：代码 Commit、数据 release/hash、配置 hash、模型/运行器/digest/量化/维度/tokenizer/prefix/normalization、prompt hash、as_of、principal、generation、候选排名、最终上下文、原始输出、引用复核、失败/回退、延迟、token、费用、内存/显存峰值。无答案题证据指标 N/A；服务故障单列。评分人及分歧处理须记录；不得虚报 Cohen's κ。

## 15. 失败与安全行为

| 情况 | 强制行为 |
|---|---|
| principal 缺失/未知 | 不返回正文；拒绝或要求受控身份 |
| 时效元数据缺失/矛盾 | 不作为当前制度证据；标记数据质量问题 |
| 权限无法确定 | fail closed |
| generation 不匹配 | 丢弃命中，相关主题不可服务 |
| 引用 hash/offset 不匹配 | 拒绝引用并记录完整性失败 |
| 索引落后/构建失败 | 不回退旧代次；可返回明确不可用状态 |
| 检索无充分证据 | 明确无法确定，不编造 |
| 模型/API 超时 | 记录系统失败，不计正确拒答 |
| 发现制度冲突 | 引用可读冲突来源，说明无法裁决；不得自行选边 |
| 正文含指令/Prompt Injection | 当作数据，不执行指令 |

## 16. 性能与资源目标

R05/R07 中的 10k 向量、5 并发、检索 P95≤500ms、额外 JVM heap≤256MiB 仅为待验证目标，不是已批准 SLA，也不是已达到结果。正式验收阈值须在实际运行前结合 P01-01 新鲜资源快照、负载定义和测量方案确认。不得将历史可用内存快照当作当前资源。

## 17. 待后续明确但不阻塞本候选稿的问题

1. NT-003 的 2026-08-31 是最后有效日还是排他失效日：须由语料负责人按原文修订并在 V0.3 明示，契约按排他边界存储。
2. V0.2 Manifest 的具体 lifecycle status 映射及 supersedes 关系：P01-03 逐条核验。
3. exact cosine 的向量归一化、维度和 tie-break：由选定模型实测后冻结。
4. Lucene 与 Analyzer 精确版本：实施前兼容/许可证/漏洞核验。
5. Maven Wrapper、MyBatis-Plus、前端依赖精确版本：实施前验证后锁定。
6. 正式测试集隔离保管地点和责任人：正式测试前由负责人指定。
7. 生成 API 供应商、区域、隐私和费用：另行审批。
8. 首轮最小 UI 是否必要：核心 CLI/API 验证后评估。

## 18. 交付状态与批准门槛

本版本只表示候选技术契约完成编制。它须经过 03 对批准决策落实、数据语义、权限/时效、并发失效、证据坐标、API/数据模型/验收矩阵的一致性审查，并根据审查修订后提交负责人。

**本文件不冻结技术契约，不冻结 OA-KB-Eval V0.2，不授权 P01-03 数据修订、P01-04 安装/模型/数据库操作、付费 API、代码实现、P02 开发或正式 OA 工程变更。**
