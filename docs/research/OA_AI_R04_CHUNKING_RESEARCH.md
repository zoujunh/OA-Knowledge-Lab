# AI-R04 文本分块算法与参数选择专项研究

- 版本：V1.0
- 日期：2026-12-04
- 状态：阶段性研究完成；候选设计，未批准、未实施、未实测
- 前置：AI-R01～R03；指导教师答辩后意见

## 1. 目标与边界

保留 OA 核心业务及 Task 0 基线，研究 LLM Wiki 知识组织与 Embedding 检索所需的文本分块。分块是独立于模型向量化的预处理环节，不自行训练词向量。原有 D-013 等正式决策仍有效。本报告不授权安装依赖、变更数据库或开发。

## 2. 方法比较

| 方法 | 优点 | 局限 | 定位 |
|---|---|---|---|
| 固定 Token 长度 | 简单、可复现 | 切断句子或条件 | 基线 |
| 递归分块 | 尽量保留自然段与句子 | 依赖分隔符、中文适配 | 对照 |
| 结构感知 | 保留标题、条款、表格关系 | 依赖解析质量 | 主候选 |
| 语义分块 | 可捕捉主题变化 | 额外模型计算与阈值 | 可选扩展 |
| 重叠窗口 | 可减轻边界丢失 | 重复证据及索引成本 | 参数变量 |
| 父子分块 | 小块检索、大块补充上下文 | 关系维护及预算开销 | 后续候选 |

## 3. 文献与证据

- LangChain4j 官方 RAG 教程及 DocumentSplitters API：递归分块支持段落优先与长度、重叠限制。https://docs.langchain4j.dev/tutorials/rag/ ; https://docs.langchain4j.dev/apidocs/dev/langchain4j/data/document/splitter/DocumentSplitters.html
- Karpathy, LLM Wiki, 2026-04-04，原始构想而非学术论文：维护持久、关联的 Markdown 知识页面。https://gist.github.com/karpathy/442a6bf555914893e9891c11519de94f
- Adaptive Chunking: Optimizing Chunking-Method Selection for RAG, LREC 2026：按文档特性选择分块方法。https://aclanthology.org/2026.lrec-1.903/
- Bennani & Moslonka, A Systematic Analysis of Chunking Strategies for Reliable Question Answering, 2026：Natural Questions、SPLADE 与 Mistral 条件下，重叠未显示收益；不能直接泛化到中文 OA。https://arxiv.org/abs/2601.14123
- The Impact of Chunking Strategies on Domain-Specific Information Retrieval in RAG Systems, COINS 2025：学术文本实验中句子分块与较大重叠组合表现较好。https://ieeexplore.ieee.org/abstract/document/11125724
- Chroma, Evaluating Chunking Strategies for Retrieval, 2024，技术报告：使用原文 Token 级证据评价召回、精确率与 IoU。https://www.trychroma.com/research/evaluating-chunking
- Is Semantic Chunking Worth the Computational Cost?, Findings of NAACL 2025，候选精读资料；本轮仅见摘要搜索结果。https://aclanthology.org/2025.naacl-findings.114/

证据限制：以公开原始技术说明、官方文档、论文摘要及可见 HTML 内容为主；未进行完整论文精读、固定版本源码审计或运行试验。外部实验结果不是本项目结果。

## 4. 候选设计：双层结构感知 + 递归兜底

Raw 保留原始文档及规范化文本；Wiki 为经治理的主题知识页面，保留原文版本与条款级引用。两层采用相同检索技术，但分别保存来源类型与标识。不强制两套数据库或索引服务。

1. 解析文档并保留章节、标题、条款、段落、列表、表格、版本与来源定位；扫描件/OCR 等范围待批准。
2. 识别 Markdown 标题或中文章/节/条/款，保留标题路径。纯文本缺乏结构时退化为段落、句子分块。
3. 在同一章节内合并相邻短语义单元；不得跨权限、文档版本或不同文档合并。
4. 超长单元按段落、中文句末标点（。！？；等按需配置）、更细边界递归切割，最后按真实模型 Token 预算兜底，避免 Unicode 破坏和静默截断。条款中的否定、数值条件与例外尽量一起保留。
5. 将标题路径与正文组成 embeddingText，预算包含标题、特殊 Token 及模型要求的文档前缀；展示正文与向量输入分离。模型查询指令独立处理。
6. 可配置同节重叠，默认实验从 0 开始；去除重复证据，保留必要原文定位。
7. 保存分块元数据、模型与分块配置版本；文档更新、撤回、权限变化时索引失效或重建；查询前执行权限及有效版本过滤。Wiki 不得扩大来源权限；多源页面按来源粒度授权或采用最严格权限，具体方案 R06 确定。
8. Wiki 与原文矛盾时不自动覆盖制度；有效正式来源优先，未决冲突明确提示。

D-009 示例（概念文本，不是实际公文）：不超过3天主管终审，超过3天主管初审后人事复核；不能割裂条件和结论。相邻短条款可合并。

## 5. 参数初步建议

所有数值均为实验起点，不是批准默认配置。

- Token 长度上限候选 128、256、384；以 384 作为首轮候选，先验证模型真实 tokenizer 及特殊 Token 开销；绝不超过模型输入上限。512 Token 模型用于 R03 对照时尤其注意。
- 重叠候选 0、32、64 Token（固定最大长度 384 时比较），不得超过块长；结构边界优先。长度比较时固定重叠为 0。
- Top-K 先固定 5，另做 3/5/8 的独立实验；生成侧上下文预算先候选 1536/3072 Token（使用生成模型 tokenizer，包含标题及引用，提示词与输出另预留）。
- 不能把中文字符数等同 Token 数；无法获取精确 tokenizer 时，估算仅供初筛，需验证实际 API 不截断。

## 6. 分块算法实验设计

先固定一个 R03 候选模型与语料快照，不把模型选型、分块、Wiki、混合检索等变量同时改变。

| 阶段 | 配置 | 目的 |
|---|---|---|
| S1 | 固定长度、递归、结构感知+递归，统一 384、0 重叠 | 比较方法 |
| S2 | 选定候选方法，128/256/384，0 重叠 | 比较长度 |
| S3 | 选定长度，0/32/64（若长度允许） | 比较重叠 |
| S4 可选 | 语义分块或父子扩展 | 仅有必要时验证额外收益 |
| S5 R07 | Raw RAG vs Raw+Wiki；固定其它配置，统一上下文预算 | 验证 Wiki 贡献 |

使用 R03 规划的 30～50 份模拟或授权文档、60～100 道人工核验问题。先划分开发/测试集，参数仅在开发集选择；冻结后测试。不要将不同分块算法生成的 Chunk ID 当成共同金标准。人工标注稳定原文证据 ID/字符区间，记录可接受替代证据和多条必需证据。Wiki 证据映射到原文，区别命中与事实正确。按证据单元计算 Recall@K、MRR、完整证据覆盖率；可补充原文位置级 IoU 和重复率，禁止重复计分。固定 Top-K 与固定上下文 Token 预算分别报告；记录索引耗时、块数、检索延迟、答案正确性及引用准确性。无答案与越权问题独立统计，不混入普通召回分母。没有任何实测结果，不能承诺结构分块或 Wiki 胜出。

## 7. Java 实现方向（非 API 契约）

候选职责：DocumentParser、StructureAwareChunker、RecursiveChunker、TokenCounter、EmbeddingClient。元数据概念字段：sourceType、sourceId、sourceVersion、headingPath、chunkId、正文、embeddingText、原文证据范围/引用、权限标识、chunkConfigVersion、embeddingModelVersion、tokenCount。数据库及接口细节留待 R05/R06/R08。优先简单实现；不强制引入 LangChain4j Starter，不升级现有 Spring Boot。模型不可用时不影响 OA 核心功能。

## 8. 测试风险与交接

边界：空文本、单个超长条款、中文标点及编号、Markdown 代码围栏/表格、列表跨块、重复标题、条件否定及数值、文档更新和撤回、权限变化、索引重建、跨文档引用。需检验不遗漏正文、无静默截断、来源可回溯、配置确定性、重叠去重及权限隔离。不得未经授权外发企业文本。

R04 结论：结构感知+递归为主候选，固定长度与普通递归为对照，重叠及块长通过实验选择；LLM Wiki 仍是重点研究方向。未决定模型、存储、最终分块参数或 Wiki 发布规则。下一步 R05 向量存储与 Java 技术栈兼容性研究；R06 Wiki 知识构建与维护；R07 实验；R08 总体方案；R09 审批。未修改仓库、正式决策或数据库。
