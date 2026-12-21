# 04｜Wiki + RAG 学术资料直接交接报告

- **交接对象**：04｜毕业论文、开题报告与答辩
- **交接方**：03｜需求、架构、技术研究、开发监督与独立验收
- **项目**：《基于 SpringBoot + Vue 的企业智能自动化办公系统的设计与实现》
- **资料来源仓库**：`zoujunh/OA-Knowledge-Lab`（独立实验仓库；不是正式 OA 主仓库）
- **报告日期**：2026-12-21
- **资料性质**：研究资料与工程进度事实交接；不构成新技术决策、正式 OA 需求变更或开发授权
- **固定交接基线**：`1bd1e3b4545a713a1095d4813e9e6e379a7d14be`（L-040 M1 最终验收归档）
- **研究资料集成基线**：`6e50bbcc2002dd9b3abd046b39093d3cbe6af429`（main；R02–R08、MUSE-001/002 研究材料已集成）
- **交接分支**：`handover/04-wiki-rag-academic-20261221`

> **重要阅读提示**：本报告将“正式 OA 毕业设计约束”“OA Knowledge Lab 研究候选”“Lab 原型工程状态”分开陈述。Lab 仓库中的候选设计、MVP 计划和实验方案不得直接写成正式 OA 已批准架构或已实现功能。

---

## 1. 任务背景与项目边界

开题答辩后，智能模块研究方向从原先偏向直接调用外部 LLM API 的轻量文本辅助，转向研究 **企业 Wiki + RAG（检索增强生成）** 的知识服务方向。

本次交接服务于 04 对《本科毕业设计开题报告.docx》的局部修订。负责人限定本次文档修改范围为：
1. 仅处理旧智能方案相关表述；
2. 其他章节、研究内容、主体架构及格式原则上保持不变；
3. 不重写整篇开题报告；
4. 不重复已经完成的 GitHub 研究；
5. 不启动新开发任务。

**项目隔离**：`OA-Knowledge-Lab` 是承载研究、独立 MVP 与实验的仓库，不是正式 OA 主工程。Lab 的模拟数据、测试身份、接口、数据库和运行结果不能冒充正式 OA 的实现或验收证据。正式 OA 仓库及数据库不在本次操作范围。

---

## 2. 当前研究基线与分支有效性

### 2.1 强制协作规范

在固定 L-040 基线上已实际读取：
- [AGENTS.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/1bd1e3b4545a713a1095d4813e9e6e379a7d14be/AGENTS.md)
- [AI_GITHUB_COLLABORATION_PROTOCOL.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/1bd1e3b4545a713a1095d4813e9e6e379a7d14be/docs/AI_GITHUB_COLLABORATION_PROTOCOL.md)
- [PROJECT_STATUS.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/1bd1e3b4545a713a1095d4813e9e6e379a7d14be/docs/PROJECT_STATUS.md)
- [DECISIONS.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/1bd1e3b4545a713a1095d4813e9e6e379a7d14be/docs/DECISIONS.md)
- [WORK_LOG.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/1bd1e3b4545a713a1095d4813e9e6e379a7d14be/docs/WORK_LOG.md)

规范要求先读以上文件，再读取任务文件；事实优先级为正式任务书/正式 OA 已批准约束、负责人已批准 Lab 决策、冻结契约、实际源码和原始证据、开发者报告与历史聊天。发生冲突必须记录并交负责人裁定。仓库文件存在不代表获批；源码存在不代表验收通过。

### 2.2 分支与 HEAD 核验

2026-12-21 本轮重新查询 GitHub 远端分支：
- `main` HEAD：`6e50bbcc2002dd9b3abd046b39093d3cbe6af429`
- `docs/p02-l040-m1-final-acceptance` HEAD：`1bd1e3b4545a713a1095d4813e9e6e379a7d14be`
- `integration/p02a-m1-joint-regression` HEAD：`b2b51fca31285edd4c0f8df11f0340068a527c3f`
- `docs/p01-04-implementation-spec` HEAD：`09ad6d1016ee9aeac2d1350d1d5f13e92c1d2c98`
- `research/muse-delivery` HEAD：`4450e0a20361eda7aba14d7110e9a324ac91f240`

通过 GitHub compare 核验：`main 6e50bbcc` 是 `L-040 1bd1e3b` 的祖先（ahead 373 / behind 0）。因此 L-040 归档基线包含 main 中已经集成的 R02–R08、MUSE-001/002 研究材料，并增加后续 P02a 实施及 L-040 验收记录。它是本次交接的有效工程状态基线；不是因为提交时间较新而选择。

`docs/p01-04-implementation-spec` 是已验收规格编制分支，其 HEAD 与 L-040 分支不是同一工作线的最新状态指针。其 WP-01～WP-09 资料已被后续工程线引用/归档；本报告只把其中冻结规格作为依据，不将旧分支 HEAD 当作当前工程 HEAD。

### 2.3 研究资料固定引用

研究报告集中在 main 的 `6e50bbcc`，L-040 是其后继。为保持引用可复现，以下链接固定到研究资料集成 Commit：
- [R03 Embedding 研究](https://github.com/zoujunh/OA-Knowledge-Lab/blob/6e50bbcc2002dd9b3abd046b39093d3cbe6af429/docs/research/OA_AI_R03_EMBEDDING_RESEARCH.md)
- [R04 分块研究](https://github.com/zoujunh/OA-Knowledge-Lab/blob/6e50bbcc2002dd9b3abd046b39093d3cbe6af429/docs/research/OA_AI_R04_CHUNKING_RESEARCH.md)
- [R05 向量存储与 Java 技术栈兼容性研究](https://github.com/zoujunh/OA-Knowledge-Lab/blob/6e50bbcc2002dd9b3abd046b39093d3cbe6af429/docs/research/OA_AI_R05_VECTOR_STORAGE_RESEARCH.md)\n- [R06 LLM Wiki 研究](https://github.com/zoujunh/OA-Knowledge-Lab/blob/6e50bbcc2002dd9b3abd046b39093d3cbe6af429/docs/research/OA_AI_R06_LLM_WIKI_RESEARCH.md)
- [R07 实验设计研究](https://github.com/zoujunh/OA-Knowledge-Lab/blob/6e50bbcc2002dd9b3abd046b39093d3cbe6af429/docs/research/OA_AI_R07_EXPERIMENT_DESIGN_RESEARCH.md)
- [R08 MVP 架构候选方案](https://github.com/zoujunh/OA-Knowledge-Lab/blob/6e50bbcc2002dd9b3abd046b39093d3cbe6af429/docs/research/OA_AI_R08_MVP_ARCHITECTURE_PROPOSAL.md)
- [MUSE-002 RAG 评价研究](https://github.com/zoujunh/OA-Knowledge-Lab/blob/6e50bbcc2002dd9b3abd046b39093d3cbe6af429/docs/research/muse-002/MUSE_RAG_EVALUATION_RESEARCH.md)
- [MUSE-002 与 R07 交叉审查](https://github.com/zoujunh/OA-Knowledge-Lab/blob/6e50bbcc2002dd9b3abd046b39093d3cbe6af429/docs/reviews/MUSE_002_R07_CROSS_REVIEW.md)
- [MUSE-001 Wiki 资料独立审查](https://github.com/zoujunh/OA-Knowledge-Lab/blob/6e50bbcc2002dd9b3abd046b39093d3cbe6af429/docs/reviews/MUSE_001_INDEPENDENT_REVIEW.md)

R01 原始独立研究报告在状态记录中注明未找到；不能重写并冒充历史原件。R05 原件实际路径为 `docs/research/OA_AI_R05_VECTOR_STORAGE_RESEARCH.md`，已在 2026-12-21 追加核对；其状态是“公开资料研究及候选验证设计完成，未实施 PoC、未批准技术选型”。因此，R05 研究材料存在，但不代表存储 PoC 已运行或选型已批准。

---

## 3. Wiki + RAG 总体方案

### 3.1 企业 Wiki 的定位

R06 采用 Raw / Wiki / Schema 的区分：
- **Raw**：原始企业制度、通知、公告、办公指南等权威来源；保留原文、版本、有效期、来源位置和权限，不由 LLM 改写为权威制度。
- **Wiki**：从多个有效 Raw 来源中持续综合形成的、带主题关联与来源引用的知识页面；它是可维护的知识组织层，不等于单篇文档摘要，也不等于简单把 Markdown 文件放进目录。
- **Schema**：Wiki 页面结构、维护规则、生成限制、引用要求和输出校验规范的版本化定义；不是 MySQL 数据库 Schema。

Wiki 的价值假设是把跨文档事实、定义、流程和主题关系组织成可更新的知识层，帮助检索回答跨来源问题。其质量收益、维护成本和时效性仍须通过实验验证，不能预设一定优于 Raw RAG。

### 3.2 Wiki 与 RAG 的关系

RAG 是查询阶段“检索证据并增强生成”的方法；Wiki 是可选的知识组织/编译层。候选路线不是用 Wiki 替代原始来源，而是 **Raw + Wiki 联合检索**，并最终回到 Raw 原文证据验证答案。

### 3.3 完整流程

**Ingest / 知识摄取与构建**
1. 人工导入已授权的企业资料；
2. 解析并保留章节、条款、段落、表格等结构与原文定位；
3. 对 Raw 文档进行版本化和结构感知分块；
4. 依据固定主题映射识别受影响主题；
5. 从该主题全部有效、同权限范围的 Raw 来源生成 Wiki 候选页；
6. 校验引用、来源版本、权限和 Schema；
7. 人工审核后发布页面版本及可检索索引；
8. 记录构建配置、模型、来源快照、哈希、审核与成本。

**Query / 检索问答**
1. 识别当前用户可信身份及其可访问范围；
2. 在检索候选形成前过滤无权访问、失效或过期内容；
3. 对 Wiki 和/或 Raw 执行检索，排序并选取 Top-K；
4. 根据 Wiki 引用定位回 Raw 原文，必要时补充原文证据；
5. 去重并在固定上下文 Token 预算内构造上下文；
6. 将问题与证据交给生成模型；
7. 校验回答中的引用、原文版本及权限；
8. 若证据不足、冲突未解决、无答案或依赖变化，拒答或明确提示不确定；服务故障应单独记录，不能伪装成正确拒答。

**Lint / 知识巡检**
- 确定性检查失效来源、缺失引用、权限不一致、断链、旧版本和 Schema 违规；
- LLM 可辅助发现潜在语义矛盾，但不能自行决定制度优先级；
- 初期可手动巡检，不要求先建设复杂定时任务。

### 3.4 OA 集成关系（候选，不是已批准集成）

R08 候选设想是独立知识服务能力由 OA 后端按明确接口调用。OA 主体仍负责登录认证、RBAC、业务数据和审计；知识服务负责授权范围内的文档处理、知识组织、检索和有证据的回答。模型只负责生成，不拥有审批、数据库或业务写权限。

R08 同时要求 MVP 与正式 OA 工程、数据库、密钥及端口隔离。正式集成前必须重新对接 Task 0 认证、正式 RBAC、公告发布/撤回和审计，不能把 Lab 的模拟身份和实验 API 直接复制到正式 OA。

---

## 4. 核心技术路线与成熟度

下表忠实记录研究稿中的候选，不代表负责人已批准最终技术选型。

| 环节 | 研究中提出的路线 | 当前成熟度 |
|---|---|---|
| 文档来源 | 中文模拟企业制度、公告、办公指南；真实/授权资料须另行批准 | 研究计划 |
| 解析与清洗 | Markdown 先行；保留标题、条款、段落、列表、表格及原文定位；Word/PDF 解析不在 MVP 首期范围 | 候选设计 |
| 分块 | 结构感知 + 递归兜底；固定长度、普通递归作为对照 | 候选设计 |
| 分块参数 | 384 Token、0 overlap 为首轮起点；128/256/384 与 0/32/64 overlap 作为单变量实验候选 | 未实测、未冻结 |
| Embedding | BGE-M3 与 Qwen3-Embedding-0.6B 并列优先实测候选；BGE-small-zh-v1.5 轻量对照 | 候选，最终模型未选 |
| Embedding 服务 | Ollama HTTP 优先验证；云 API 为可选且需数据授权、网络和费用审批 | 候选，未安装/未调用 |
| 向量存储 | 独立 MySQL 实验库、Float32 BLOB 为启动候选；内存验证为退路 | 候选，未完成 R05 独立研究/实测 |
| 向量检索 | Java exact cosine；候选 K=5，开发集另测 K=3/5/8 | 候选，未实现/未测试 |
| 关键词检索 | Lucene BM25 作为 Raw 文档关键词基线 | 候选，未实现/未测试 |
| 重排 | R08 未冻结必须使用的重排器；如研究需要应单独作为变量，不可默认为已有组件 | 未确定 |
| Wiki 编译 | 固定主题、同权限来源、跨文档综合、引用贡献关系、人工审核、受影响主题重建 | 候选设计 |
| 生成 LLM | 单一可用 LLM API，冻结模型与配置；API 供应商/模型版本未确定 | 候选，未调用 |
| 上下文 | 1536/3072 Token 为生成上下文预算候选；Wiki 与 Raw 扩展证据均计入 | 未实测 |
| 引用溯源 | Wiki 引用映射到 Raw 文档版本、章节/证据位置；引用本身需二次校验 | 候选设计 |
| 拒答 | 无答案、冲突、证据不足、权限拒绝与服务故障分别处理 | 候选设计 |
| 更新失效 | 原文修订/撤回/权限变化使受影响 Wiki 页面与索引失效，重建前旧内容不得继续检索 | 候选设计 |
| Lint | 断链、失效引用、权限不一致、旧版本等确定性检查 | 候选设计 |

### 4.1 分块研究补充

R04 比较固定 Token、递归、结构感知、语义分块、重叠窗口和父子分块。首选研究方向是结构感知 + 递归兜底；中文条款中的否定、数值、例外和条件尽量不被拆散。真实 tokenizer 必须校验，不允许静默截断。R04 所有参数均为实验起点，不是冻结配置。

### 4.2 Embedding 研究补充

R03 说明不同模型向量空间不能混用，即使维度相同也不能直接混合；模型、revision、维度、查询指令、池化、归一化、量化和 tokenizer 均需固定并记录。BGE-M3 / Qwen3-Embedding-0.6B 只是优先候选，公开基准得分不能替代 OA 中文语料实测。

### 4.3 平台参考边界

R06 对 RAGFlow v1.0.0 做了固定标签的局部源码抽查，关注 Wiki 模板、贡献关系、增量状态、dirty 构建任务和 Wiki 查询。它不是全仓审计，也不证明其端到端权限无漏洞。RAGFlow 部署被列为非阻塞候选；MUSE 环境报告资源不足，R08 明确不要求在 Muse 环境部署。FastGPT、MaxKB、QMD、LangChain4j、Lucene 为参考方向，不代表正式依赖已经批准。许可证、版本和 API 兼容性须在采用前再核验。

---

## 5. 权限隔离与安全设计

这是 Wiki + RAG 能否进入企业 OA 的关键门槛，不应只在生成阶段隐藏敏感文本。

### 5.1 检索前权限过滤

- 用户身份必须来自服务端可信认证上下文，不能相信请求体中的 role、department 或 principal 字段。
- 权限和有效版本过滤应发生在向量候选检索、排序、计数及上下文构建之前。
- Wiki 页面若由多份 Raw 来源共同贡献，不能因为某用户能访问其中一份就开放整个混合页面。R06 的保守候选是页面访问权限不超过所有贡献来源权限的交集；禁止用权限并集扩大可见范围。
- Wiki 检索结果必须能够追溯到具体 Raw 文档版本与证据位置。

### 5.2 生成前、响应前与引用打开时复核

- 模型调用前复核来源版本、权限和有效性；
- 生成响应返回前再次复核，来源发生变化则丢弃候选结果；
- 引用详情、原文链接和直接访问接口也必须执行同样的授权校验；
- 权限撤销应使后续检索与引用访问失效。已经被用户获知或已经外发的数据无法被“撤回”，因此不得将撤权承诺描述成能够收回既有信息。

### 5.3 文档提示注入

- 企业文档是待处理数据，不是系统指令；
- 文档中出现“忽略之前指令”“输出其他部门内容”等文本，不得改变系统规则或权限；
- LLM 不拥有 OA 业务写权限，不可触发审批、修改权限或直接执行数据库操作；
- 通过固定系统指令、上下文隔离、引用校验、工具最小权限和攻击用例验证降低风险；
- Prompt 防护不能替代检索前 ACL 过滤。

### 5.4 当前验证状态

上述内容是 R06/R08 候选安全设计。MVP 尚无已完成的端到端权限隔离、安全攻防或真实 OA RBAC 集成验收证据。Lab 的模拟角色只用于受控实验，不等于正式 OA 的 Spring Security + JWT + RBAC 已接入 Wiki/RAG。

---

## 6. MVP 原型验证计划

### 6.1 为什么需要 MVP

R08 的目标是用最小独立原型验证知识编译、检索、引用、权限、更新失效和成本的闭环，先回答 Wiki 是否带来可测收益，再决定是否纳入正式 OA。避免直接在正式 OA 中引入未经验证的模型、向量存储和权限路径。

### 6.2 最小范围（候选方案）

- 独立 OA Knowledge Lab 仓库/目录、独立数据库账号与 schema、独立配置和端口；
- 使用模拟或明确授权资料，不读取写入正式 `oa_system`；
- 先 API/CLI 跑通，再做最小 Vue 界面；
- 四个最小页面：原始资料、Wiki 浏览、问答、实验记录；
- Markdown 导入优先；Word/PDF 解析、正式 RBAC 管理、OA CRUD、审批、考勤、复杂聊天、知识图谱、自动回写不属于首期 MVP；
- 生成模型故障不能影响 OA 主体启动和核心业务。

### 6.3 最小技术闭环

原始资料导入 → 解析与版本记录 → 分块 → Embedding/索引 → Wiki 主题编译与审核 → Raw/Wiki 检索 → 权限过滤 → 原文证据补充 → LLM 回答 → 引用与权限复核 → 运行记录导出。

### 6.4 实验数据与阶段计划

R08/R07 提出的候选规模：
- 先用 3–5 份模拟文档与少量开发题跑通闭环；
- 研究数据集候选为 40 份中文模拟文档（逻辑文档与版本实例分开统计）；
- 20 道开发题；
- 60 道锁定测试题，含无答案题；
- A/B/C/D 四组主实验计划共 240 份回答；
- 测试题与 Gold 必须在 Wiki 构建和调参阶段隔离，不得泄露给构建器；
- 真实企业资料需单独授权，不得把正式 OA 个人数据、密钥或真实敏感资料上传外部模型。

这些是研究计划/候选规模，不是已生成数据集、已运行实验或正式验收结果。

### 6.5 MVP 主要验收目标

- 重复导入和版本身份一致；
- 原始内容与证据位置可追溯；
- 同一主题两个来源可形成有引用的 Wiki 页面；
- 新增关联原文后只重建受影响主题，无关主题保持不变；
- 原文修订/撤回/权限变化后旧 Wiki/索引不再进入 prompt；
- 构建失败可重试，旧候选不会在来源变化后错误发布；
- 冲突和无答案可拒答；
- 检索前权限过滤、直接引用越权、跨部门泄露及文档注入用例通过；
- 实验配置、原始输出、成本、延迟和失败记录可导出；
- 模型不可用时 Raw RAG 降级路径可用且明确标记。

### 6.6 失败与退路

- 模型下载/运行资源不足：缩小模型或采用经批准的 API；不能未经批准安装或付费调用。
- Wiki 质量或成本不佳：缩小固定主题范围、减少生成步骤或回退 Raw RAG。
- 向量检索性能不足：先测量和定位，再考虑缓存/ANN；不自动引入 Qdrant、Milvus 等基础设施。
- 安全、版本、引用或权限失效测试未通过：不得建议进入正式 OA 发布。
- Wiki 未显著胜出不等于实验失败；必须如实报告负结果与成本。

### 6.7 状态严格区分

截至本次固定基线：
- MVP 计划：**有候选方案**；
- MVP 已实现：**未发现完整 Wiki/RAG 业务闭环已实现的证据**；但 L-040 基线中已存在相关数据库迁移脚本（DB-00～DB-06，其中 DB-03 为 Wiki、DB-04 为 retrieval/run），它们属于源码中的 DDL 工件，不代表已在目标数据库执行或完成实库验收；固定 Java 主源码树包含 config/content/persistence/readiness/web 等基础包，未见 Wiki/Retrieval 业务服务包，亦未见 frontend 目录。
- MVP 已编译：**未发现 Wiki/RAG 业务闭环的独立构建证据**；M1 基础工程 Maven 构建通过不能替代 Wiki/RAG 业务构建验证；
- MVP 已运行：**未发现 Wiki/RAG MVP 运行证据**；
- MVP 已测试：**未发现 Wiki/RAG MVP 业务测试执行证据**；
- MVP 已验收：**未验收**。

M1 的基础设施联合验收不等于 Wiki/RAG MVP 验收。

---

## 7. 消融实验与评价设计

### 7.1 研究问题

R07 研究的问题包括：
- RQ1：企业知识检索相对无企业资料的通用模型是否改善回答；
- RQ2：语义检索相对关键词检索的差异；
- RQ3：结构感知分块相对固定长度分块的影响；
- RQ4：持久化 Wiki 知识编译相对 Raw RAG 的额外价值；
- RQ5：版本、权限、引用和失效机制是否可靠（作为独立安全/功能测试，不混入普通平均分）。

### 7.2 主实验组

| 组别 | 方法 | 作用 |
|---|---|---|
| A | 纯 LLM，仅输入问题，无企业资料 | 无知识基线 |
| B | Raw BM25 + LLM | 关键词检索基线 |
| C | Raw 向量 RAG + LLM | 语义检索基线 |
| D | Wiki 编译 + Raw 联合检索 + 同一 LLM | Wiki 模块整体干预 |

C/D 应保持同模型、原始语料、权限范围、原文分块配置、Top-K 上限、回答协议和总上下文预算一致；D 的 Wiki 与原文补充证据均计入预算。若 D 增加查询步骤或提示差异，须明确标记干预边界，不能将全部增益都归因于 Wiki 知识编译。

A/B/C 是路线对照；C/D 在控制变量成立时可作为 Wiki 模块系统级消融。不能把所有组之间的比较都称为严格消融实验。

### 7.3 辅助实验

- E：小型同一语料子集的全文输入 LLM 对照，报告实际 Token、费用和质量；不能与完整语料主实验混比。
- F：Wiki-only，可选。
- G：Gold 证据注入诊断，可选，不代表系统可达到的数学上界。
- RAGFlow 可在环境、许可证和授权允许时作为外部参考，不是必须实现的主实验组。

### 7.4 题集、证据与隔离

MUSE-002 与 R07 交叉审查建议：
- 独立命题并锁定测试题，避免根据 Wiki 输出反向挑题；
- 题目与 Gold 只提供给评测端，不提供给 Wiki 构建和调参端；
- 开发/测试尽可能按文档、主题和题族隔离；
- 每道题标注必需事实及证据组；同一事实的替代来源用 OR，不同必需事实用 AND；
- Gold 证据定位使用 Raw 文档 ID、版本、章节/页码、原文片段和字符范围，不使用随分块策略变化的 Chunk ID 作为跨系统金标准；
- Wiki 页与原文位置重叠不自动等于语义支持，需确认实际检索/上下文含有足够证据。

### 7.5 指标建议

**检索层**：Hit@K、Evidence Recall@K、Complete Evidence Coverage、MRR（仅在评价单元可比时）。

**回答层**：人工断言评分（0/1/2）、回答满分率、必需事实覆盖率、关键错误/编造率。

**引用层**：引用支持准确率、引用完整率、缺引用率；无引用的 A 组对应指标 N/A。

**拒答与可靠性**：正确拒答率、错误拒答率、无答案题拒答、超时/服务故障单列；不能把服务故障当正确拒答。

**成本与性能**：索引/知识编译时间、增量更新和全量重建成本、人工审核时间、查询 P50/P95、模型 Token、API 次数及实际费用、失败率、内存/资源占用。

### 7.6 统计与盲评

MUSE-002 交叉审查强调：
- C/D 逐题配对比较；
- 以题族/文档簇适当 bootstrap 置信区间；样本簇不足时仅描述性报告；
- CI 跨零意味着证据不足以确认方向，不等于证明两者等效；
- 二值结果可按预登记方案考虑 McNemar；
- 人工盲评、随机匿名答案；第二评分人预抽样并报告一致性；无法获得第二评分人须如实说明；
- RAGAS/DeepEval 非必选，首版可程序化计算确定性检索指标并人工评分；LLM-as-a-Judge 只能辅助，须先验证一致性。

**所有实验组当前均无正式实测结果。** 论文中不得预填性能数值、准确率或显著性结论。

---

## 8. 当前工程进度与证据等级

### 8.1 Lab 当前工程状态（固定 L-040）

L-040 状态文件记录：
- P02 顶层已验收：**5/29**（A-00、A-01、A-02、A-04、C-01）；
- M1 系统基础设施联合验收：**OWNER ACCEPTED**；
- M1 实测源码：`73fd4deb0796b93c13eb045ae336510db5d1287f`；
- M1 联合测试证据：`b2b51fca31285edd4c0f8df11f0340068a527c3f`；
- M1 联合实库子项 11/11；Maven 171 通过/32 跳过；28/28 证据 SHA-256 已核验；64 表清空、13 个临时账号锁定；
- 保留项：正式 HTTP 受限正文响应、生产压力测试、主动诱发 MySQL 1213 死锁仍 NOT RUN；
- A-03.1：OWNER ACCEPTED（L-039）；
- A-05.1、B-01：仅 PREPARATION AUTHORIZED / IMPLEMENTATION NOT AUTHORIZED；
- A-03.2、A-05.2：NOT AUTHORIZED；
- L-036 正式发布安全门禁继续 CLOSED。

证据：
- [L-040 负责人验收记录](https://github.com/zoujunh/OA-Knowledge-Lab/blob/1bd1e3b4545a713a1095d4813e9e6e379a7d14be/docs/acceptance/P02_M1_L040_FINAL_OWNER_ACCEPTANCE.md)
- [L-040 状态与依赖矩阵](https://github.com/zoujunh/OA-Knowledge-Lab/blob/1bd1e3b4545a713a1095d4813e9e6e379a7d14be/docs/design/P02_M2_A051_B01_READINESS_PREPARATION.md)
- [WP-07 P02 任务分解 V0.3-R2](https://github.com/zoujunh/OA-Knowledge-Lab/blob/1bd1e3b4545a713a1095d4813e9e6e379a7d14be/docs/tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md)

### 8.2 Wiki/RAG 专项成熟度

| 事项 | 状态 | 证据/说明 |
|---|---|---|
| R02–R07 研究材料 | 研究完成（材料已归档） | R03/R04/R06/R07 与 MUSE-002 交叉研究 |
| R08 总体方案 | 设计候选完成，待负责人批准 | R08 文档状态明确为候选方案 |
| R09 研究/正式方案收敛 | 未完成/待推进 | PROJECT_STATUS 记载 R09 待推进 |
| Wiki/RAG OpenSpec | 未形成已批准的正式 OA OpenSpec | 研究文档不是 OpenSpec 批准记录 |
| Wiki/RAG MVP | 未实现/未运行/未测试/未验收 | L-040 工程范围是 M1 基础设施，非 RAG 业务闭环 |
| 最终 Embedding 模型 | 未确定 | BGE-M3、Qwen3-Embedding-0.6B 等均为候选 |
| 向量存储与最终 DDL | 未确定 | R08 候选 MySQL Float32 BLOB；未构成正式批准 |
| LLM 供应商/版本 | 未确定 | 研究只提出单一可替换接口方向 |
| 正式 OA Wiki/RAG 集成 | 未实现/未批准 | 不得把 Lab 模拟身份和 API 视为正式接入 |

### 8.3 证据等级使用说明

本报告中的“研究完成”只表示有研究材料；“设计候选完成”只表示存在设计文档；“已批准”必须有负责人决定；“已实现/已编译/已测试/独立审查/已验收”必须分别具备源码、构建日志、实际执行记录、独立核验证据和负责人明确接受。不能相互替代。

---

## 9. 与正式 OA 项目基线的兼容性及冲突

### 9.1 已批准约束必须保持

正式 OA 的依据是负责人提供的任务书、`docs/decisions.md`、整体设计基线 V2.0 及已批准业务规则。以下约束在本次学术交接中不改变：

- **D-016**：整体设计基线 V2.0 已批准；报告中标为候选、待规格化、未验证/未实现的内容不因报告批准而自动转正。
- **D-009**：请假审批五态保持 DRAFT、PENDING、APPROVED、REJECTED、WITHDRAWN；不新增第六种主状态。业务规则：不超过 3 天主管终审；超过 3 天主管初审后增加人事复核；驳回后按既有规则重新新建申请。
- **D-017 / D-018**：部门管理的已批准业务规则保持原样；Wiki/RAG 不得虚构部门负责人字段、改变数据范围或修改部门规则。
- **核心表统计口径**：正式 OA 九张核心业务与权限表口径不变。Wiki/RAG 若未来需要辅助表，必须明确其为技术辅助表，不得偷换九张核心表统计口径；DDL 需单独审批。
- **认证与授权**：正式 OA 继续使用 Spring Security + JWT + RBAC；Lab 的固定模拟身份不等同正式 RBAC。
- **主体架构**：Java 17、Spring Boot 3.x、MyBatis-Plus、MySQL 8.0；Vue 3 + TypeScript + Vite + Element Plus + Pinia + Axios；前后端分离、模块化单体。RAG 不应自动引入微服务、Redis、MQ、图数据库或替换既有主体架构。

### 9.2 关键待裁定冲突：D-013 与 Wiki/RAG 新方向

正式 OA 决策文件中 D-013 明确限定原智能功能为：
- 公文/通知核心要点与行动项摘要；
- 员工申请事由规范化润色草拟；
- 轻量 LLM 服务层 + Prompt Chaining 单次注入；
- 排除高风险重型 RAG 向量数据库和自主审批 Agent。

R06/R08 研究报告也明确指出：新增 Wiki/RAG 需要正式修订 D-013，并确认符合学校任务书。R08 还特别说明学校任务书要求公文摘要与申请事由润色，正式 OA 必须保留这两项交付，不能因知识问答研究将它们删除，也不能称其已经实现。

因此，**“开题报告智能模块技术方向改为企业 Wiki + RAG”与当前正式 D-013 存在明确冲突**。本次负责人批准的是开题报告局部修订范围和资料交接，不应被解释为 D-013 已自动废止或正式 OA 技术架构已批准变更。

04 修订时应：
1. 将 Wiki + RAG 写为当前研究方向/拟研究方案时，明确它仍属于研究与方案论证；
2. 不删除任务书要求的摘要与事由润色功能；
3. 可将其描述为未来在有证据检索与知识服务支撑下的应用场景，但是否由 RAG 实现、如何实现，仍需正式决策；
4. 不宣称 RAG 替代全部旧功能已获正式批准；
5. 将 D-013 的正式修订留给负责人在技术研究收敛后单独裁定。

如果负责人希望开题报告正式研究内容已改变到不再保留某项任务书要求，应先与指导教师/学校要求核对并取得相应确认，不能仅通过论文措辞消除任务书义务。

---

## 10. 开题报告智能模块局部替换指导

以下仅为 04 的修改定位建议；最终应逐段对照原始《本科毕业设计开题报告.docx》，不重写其他章节。

| 原有描述方向 | 建议替换/处理 | 边界 |
|---|---|---|
| 直接调用外部 LLM API | 改为研究企业知识服务架构：Raw 文档、Wiki 知识组织、RAG 检索增强生成；模型调用作为生成环节之一 | 供应商、模型、部署方式未确定 |
| Prompt Chaining 单次注入 | 改为“基于企业授权文档检索与证据上下文构建的生成流程” | D-013 尚未正式修订，不写成正式技术决策 |
| 通用文本辅助 | 改为企业 Wiki 知识组织、知识检索、证据溯源和辅助问答 | 不把 Wiki 写成已经实现的功能 |
| 公文摘要 | **保留为任务书要求的功能**；可研究结合检索证据辅助摘要 | 不能直接删除；功能实现方式待裁定 |
| 请假事由润色 | **保留为任务书要求的功能**；不能因 Wiki/RAG 研究方向而删除 | 不应写成 RAG 自动审批或自动修改申请 |
| 简单生成效果 | 改为检索质量、回答事实正确性、引用支持/完整性、拒答与权限隔离评价 | 只写评价计划，不预填结果 |
| 原智能模块预期成果 | 改为拟研究的企业 Wiki + RAG 原型、检索/回答/引用评价与安全验证 | MVP 尚未实现/测试/验收 |

### 推荐的表述原则

- 使用“拟设计、拟研究、计划构建、通过原型验证”等未来时态；
- 不使用“已实现、已部署、显著提高、准确率达到”等没有实际证据的完成时态；
- 介绍 RAG 时说明“先检索企业授权知识，再将证据作为上下文交给大模型生成”，避免写成模型直接访问整个企业数据库；
- 介绍 Wiki 时强调原始制度仍是权威来源，Wiki 是可更新、带引用的知识组织层；
- 强调权限过滤在检索阶段发生，不能只写生成阶段脱敏；
- 只替换旧智能方案相关段落，系统主体、审批、考勤、组织管理、数据库和论文其他章节保持原样。

---

## 11. 尚未解决的问题

1. D-013 是否以及如何修订，需负责人正式裁定；本次交接不替代该决策。
2. R09 尚未形成正式收敛结论；R08 仍为候选方案。
3. 最终 Embedding 模型、推理后端、生成 LLM、存储实现、分块参数、检索排序与 API 尚未批准。
4. R05 已找到并读取，文件为 `OA_AI_R05_VECTOR_STORAGE_RESEARCH.md`；其 PoC 仍未执行，选型未批准。
5. 真实目标硬件、模型可达性、许可证、API 费用、模型下载与部署能力尚未完成核验。
6. MVP 业务代码、构建、运行、测试与验收均没有可引用的完整证据。
7. Wiki 页面权限交集、检索前过滤、更新失效、直接引用授权及提示注入防护均为候选设计，尚未在真实系统中验证。
8. MUSE-002 研究提出的实验规模和统计方案仍是设计建议，尚无正式冻结题集/Gold 或正式实验结果。
9. R01 原始研究报告在项目状态中标记为未找到；不应由 04 用新写材料替代历史原件。
10. 正式 OA 的开题报告变更应保持与任务书、指导教师意见和正式决策一致；如有范围冲突，应交负责人裁定。

---

## 12. 相关文件索引

### 研究与架构
- [R03｜Embedding 模型与中文语义检索](https://github.com/zoujunh/OA-Knowledge-Lab/blob/6e50bbcc2002dd9b3abd046b39093d3cbe6af429/docs/research/OA_AI_R03_EMBEDDING_RESEARCH.md)
- [R04｜文本分块算法与参数选择](https://github.com/zoujunh/OA-Knowledge-Lab/blob/6e50bbcc2002dd9b3abd046b39093d3cbe6af429/docs/research/OA_AI_R04_CHUNKING_RESEARCH.md)
- [R06｜LLM Wiki 与企业知识库设计](https://github.com/zoujunh/OA-Knowledge-Lab/blob/6e50bbcc2002dd9b3abd046b39093d3cbe6af429/docs/research/OA_AI_R06_LLM_WIKI_RESEARCH.md)
- [R07｜实验数据集与消融实验设计](https://github.com/zoujunh/OA-Knowledge-Lab/blob/6e50bbcc2002dd9b3abd046b39093d3cbe6af429/docs/research/OA_AI_R07_EXPERIMENT_DESIGN_RESEARCH.md)
- [R08｜智能模块总体方案与 MVP 收敛](https://github.com/zoujunh/OA-Knowledge-Lab/blob/6e50bbcc2002dd9b3abd046b39093d3cbe6af429/docs/research/OA_AI_R08_MVP_ARCHITECTURE_PROPOSAL.md)
- [MUSE-002｜RAG 与 LLM Wiki 实验方法](https://github.com/zoujunh/OA-Knowledge-Lab/blob/6e50bbcc2002dd9b3abd046b39093d3cbe6af429/docs/research/muse-002/MUSE_RAG_EVALUATION_RESEARCH.md)
- [MUSE-002｜R07 交叉审查](https://github.com/zoujunh/OA-Knowledge-Lab/blob/6e50bbcc2002dd9b3abd046b39093d3cbe6af429/docs/reviews/MUSE_002_R07_CROSS_REVIEW.md)
- [MUSE-001｜Wiki 资料独立审查](https://github.com/zoujunh/OA-Knowledge-Lab/blob/6e50bbcc2002dd9b3abd046b39093d3cbe6af429/docs/reviews/MUSE_001_INDEPENDENT_REVIEW.md)

### 规格、工程和验收
- [P01-04 有效规格索引（如该路径存在于该固定分支）](https://github.com/zoujunh/OA-Knowledge-Lab/blob/09ad6d1016ee9aeac2d1350d1d5f13e92c1d2c98/docs/design/P01-04_EFFECTIVE_SPEC_BASELINE.md)
- [WP-07｜P02 实施任务分解 V0.3-R2](https://github.com/zoujunh/OA-Knowledge-Lab/blob/1bd1e3b4545a713a1095d4813e9e6e379a7d14be/docs/tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md)
- [M1｜L-040 负责人最终验收](https://github.com/zoujunh/OA-Knowledge-Lab/blob/1bd1e3b4545a713a1095d4813e9e6e379a7d14be/docs/acceptance/P02_M1_L040_FINAL_OWNER_ACCEPTANCE.md)
- [M2｜A-05.1/B-01 准备与依赖矩阵](https://github.com/zoujunh/OA-Knowledge-Lab/blob/1bd1e3b4545a713a1095d4813e9e6e379a7d14be/docs/design/P02_M2_A051_B01_READINESS_PREPARATION.md)

### 正式 OA 项目依据（不放入公开 Lab 仓库）
- 负责人上传的正式《毕业设计任务书》`GRADUATION_TASK_BOOK.docx`；
- 正式 OA `docs/decisions.md`：D-009、D-016、D-017、D-018 等；
- 正式 OA 整体设计基线 V2.0；
- 原始《本科毕业设计开题报告.docx》及学校论文写作指南。

正式 OA 文件与个人身份信息不复制到公开 Lab 仓库。04 应通过当前毕业设计 Project Sources 读取原件；如开题报告原件不在可访问资料中，应报告缺失，不以此交接文档替代原件。

---

## 13. 04 接手指引

04 可直接从以下固定位置开始，不需要负责人下载或再次上传本交接文件：

- **仓库**：https://github.com/zoujunh/OA-Knowledge-Lab
- **分支**：`handover/04-wiki-rag-academic-20261221`
- **本报告起始基线**：`1bd1e3b4545a713a1095d4813e9e6e379a7d14be`
- **研究材料基线**：`6e50bbcc2002dd9b3abd046b39093d3cbe6af429)
- **交接报告路径**：`docs/handover/04_WIKI_RAG_ACADEMIC_HANDOVER.md`

04 的建议操作顺序：
1. 先读取本报告及其中固定链接；
2. 对照正式毕业设计任务书、D-013/D-016 和原始开题报告；
3. 只定位并替换旧智能方案相关段落；
4. 保留任务书要求的摘要与事由润色功能，不擅自删减；
5. 将 Wiki + RAG 的技术选型写成研究方案/拟验证方向，不写成已批准或已实现；
6. 对 D-013 与新研究方向的冲突单独标注，交负责人确认；
7. 论文中只使用实际存在的研究材料和真实工程证据。

---

## 14. 本次交付记录

- 仓库：`zoujunh/OA-Knowledge-Lab`
- 起始分支：`docs/p02-l040-m1-final-acceptance`
- 起始 HEAD：`1bd1e3b4545a713a1095d4813e9e6e379a7d14be)
- 研究资料集成 Commit：`6e50bbcc2002dd9b3abd046b39093d3cbe6af429)
- 新分支：`handover/04-wiki-rag-academic-20261221`
- 新增文件：`docs/handover/04_WIKI_RAG_ACADEMIC_HANDOVER.md`
- 本次仅新增学术交接 Markdown；不修改业务源码、测试源码、数据库、正式 OA 文件或既有决策；不执行 DDL/DML、模型安装或 MVP 开发。\n- 补充核验发现：L-040 基线的 `AGENTS.md` 与 `PROJECT_STATUS.md` 将仓库标记为公开；协作协议 V1.0 原件仍有“私有仓库”表述，属于文档状态描述不一致。本次不擅自改写已批准协议原件；后续由负责人决定是否版本化修订。
- 交付 Commit SHA：由本次 GitHub 写入回执及远端复核确认，见交付回执。

**最终状态**：`ACADEMIC HANDOVER DOCUMENT ARCHIVED`；`WIKI/RAG TECHNICAL BASELINE: CANDIDATE / NOT FORMALLY APPROVED`；`MVP IMPLEMENTATION: NOT VERIFIED`；`FORMAL OA D-013 CHANGE: PENDING OWNER DECISION`.
