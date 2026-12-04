# AI-R02｜OA 智能知识库与 RAG 开源项目专项调研

- 版本：V1.0（初步调研稿，待负责人审阅）
- 日期：2026-12-03
- 职责：02｜需求分析、系统架构与 OpenSpec
- 授权：负责人同意开展 AI-R02 研究；不包含业务开发、依赖变更、数据库操作或正式决策变更。
- 输入：2026-12-03 指导教师交流记录；AI-R01 研究结论；现行 D-013、D-016 和 Task 0 验收基线（本轮沿用既有确认，不重新认证源码）。

## 1. 目标与方法

寻找可借鉴的 Java RAG 实现、完整知识库产品、轻量算法实现、LLM Wiki 知识维护模式。优先保留 Spring Boot 3.2.5、Java 17、Vue 3、MySQL 8 现有底座。重点考察分块、Embedding、检索、生成、来源追溯及对照/消融实验能力。

证据等级：A = 本轮实际查看相关源码片段；B = 官方技术文档或示例说明；C = 仓库 README 或搜索结果中的项目自述；D = 本报告针对 OA 的推论或候选建议。A 仅覆盖具体文件和片段，不代表全仓审计或运行验证。浏览的是公开分支页面，未固定 commit SHA；不提供未经核验的星数、维护排名、测试通过率或性能数据。

## 2. 主参考项目

| 项目 | 主要价值 | 证据等级 | OA 适用建议 | 限制 |
|---|---|---|---|---|
| LangChain4j | Java 文档处理、Embedding、检索与生成 | A/B | 首选 Java 流水线学习对象 | 当前 Starter 与 Boot 3.2.5 兼容性不能假定；示例并非生产实现 |
| Spring AI | Spring 生态模型与检索接口 | B/C | 参考接口抽象与模块化设计 | 当前主版本要求更高 Boot 版本，暂不引入 |
| RAGFlow | 文档分块可视化、阈值、引用 | B/C | 文档处理与证据展示产品参考 | 整套系统部署与运维超出当前必要范围 |
| MaxKB | 企业知识库与问答产品 | C | 中文办公产品交互参考 | GPLv3 许可义务，未核验完整代码与权限实现 |
| FastGPT | 检索测试、混合检索、重排序、多向量映射 | B/C | 检索调试与评估界面参考 | 自定义许可证，不能按无附加条件 Apache-2.0 处理 |
| QMD | Markdown 检索、BM25、向量、重排序 | A/B | 检索策略抽象、实验开关 | 非 Java；中文适配和权限隔离未实测 |
| Java-RAG | 纯 Java、显式 RAG 流程、证据展示 | C | 轻量实现与可解释性参考 | README 的默认演示不等于真实 LLM 或语义模型验证；Apache-2.0 仓库标注 |

## 3. LLM Wiki 专项候选

| 项目 | 公开描述 | 本项目研究价值 | 证据 |
|---|---|---|---|
| ddsyasas/llm-wiki | Markdown、SQLite/FTS5、知识更新 | 持久知识页面维护 | C |
| biks2013-tools/llm-wiki | TypeScript、PDF/DOCX、Embedding 配置 | Wiki 与向量结合 | C；仓库详情打开失败，仅检索摘要 |
| praneybehl/llm-wiki-plugin | Markdown、FastEmbed、BM25、RRF、内容哈希增量索引 | 来源字段、增量索引及知识漂移风险 | C，已查看 README 相应段落 |
| NiharShrotri/llm-wiki | Ollama、Qwen3、QMD | 本地 Wiki + 混合检索 | C |

不将 Markdown 文件集合自动称为 LLM Wiki：若采用这一名称，应明确知识整理、跨页引用、增量更新、来源验证与维护流程。Wiki 派生内容不能取代原始制度作为权威依据。不得将未授权原始文档综合生成面向全员的 Wiki 页面。

## 4. 源码证据与复核路径

### 4.1 LangChain4j 官方示例（A）

文件：`rag-examples/src/main/java/_2_naive/Naive_RAG_Example.java`，公开 main 分支页面。

实际可见组件：`DocumentSplitters.recursive(300, 0)`、`EmbeddingModel.embedAll()`、`InMemoryEmbeddingStore`、`EmbeddingStoreContentRetriever`（maxResults=2、minScore=0.5）、`AiServices`。示例使用 BgeSmallEnV15QuantizedEmbeddingModel。此为示例参数和英文模型，不作为 OA 中文语料最终参数。内存存储示例也不等于持久化方案。

另有 metadata filtering 与 multiple retrievers 官方示例可供后续核验；本轮不宣称其权限隔离已经充分验证。

### 4.2 QMD（A）

文件：`src/index.ts`，公开 main 分支页面。接口实际区分 `searchLex()`、`searchVector()`、`search()`，包含集合筛选、结果上限等选项。借鉴其独立检索入口；尚未审查底层 BM25、向量计算或重排序完整实现。

### 4.3 Java-RAG（C）

README 说明其可展示文档名、Chunk ID、相似度及 Top-K 原文。默认演示存在抽取式生成器，可选 Ollama 生成模式。不可将 README 中的演示与实际语义检索实验混同。本轮未运行其测试。

### 4.4 Wiki 插件（C）

README 的 How it scales 部分描述 Markdown 分节检索、RRF、内容哈希缓存、来源字段及知识漂移问题。尚未查看 wiki_search.py 实现，不认定其增量索引或安全性已通过验证。

## 5. 技术兼容性与风险

当前 LangChain4j 官方 Spring Boot 集成文档列出 Boot 3.5+ Starter；Spring AI 仓库 README 列出 1.1.x 对应 Boot 3.5.x、2.x 对应 Boot 4.x。不能直接将最新 Starter 安装到现有 Boot 3.2.5。后续研究纯 Java 核心库、兼容历史版本和现有 HTTP 客户端轻量实现；需要锁定依赖树并验证编译、启动、认证、回归。禁止为研究擅自升级 Boot。

向量存储、Embedding 模型、分块参数均未选定。对于小规模语料可研究 Java 精确余弦检索与持久化向量缓存，不必预先采购或部署专用向量数据库。向量缓存及索引的版本、维度、持久化、一致性、性能须在 AI-R05 核验。中文 BM25 分词需独立设计，不可用英文示例直接推导效果。

权限：检索必须先限定用户可见资料，再执行排序/Top-K 和上下文注入；缓存、Wiki 派生页和引用需继承权限并支持撤回及更新失效。文档中的提示词是非可信数据。生成结果仅辅助，不改变正式审批规则，不自动发布、不自动执行业务写入。真实公司敏感资料不得未经授权传给外部 API；实验可使用明确标记的合成企业制度语料。

许可证：Java-RAG 仓库显示 Apache-2.0；MaxKB 声明 GPLv3；FastGPT 声明 FastGPT Open Source License。其余许可及具体文件/依赖许可需在复用前固定版本核验。本轮仅参考设计，未复制外部源码到 OA。

## 6. 候选模块边界（D，非冻结契约）

- 知识源管理：原始公文、规章、办公指南、已授权公告；原文与派生知识分离。
- 文档处理：解析、标题/段落分块、来源标识、Embedding 及索引更新。
- 检索层：统一输入输出抽象，支持规则/关键词、BM25、向量，后续视实验需要增加混合检索。
- 知识组织：可选 Wiki 派生页面，保留原始来源和版本；是否加入正式范围由实验与负责人决定。
- 问答生成：使用授权检索证据构造上下文，引用可追溯；无充分证据时拒答或说明不足。
- 实验工具：可切换检索策略、记录命中 ID/排名/分数/耗时，保存可复核数据；不必全部开放给普通员工。

以上不是 API 路由、DDL 或开发任务。主体 OA 继续按原任务书完成基础核心功能，后续按实际缺口扩展。

## 7. 对照实验初步路线（待 AI-R07）

A：通用 LLM 无企业知识；B：BM25 + 同一 LLM；C：向量检索 + 同一 LLM；D：若最终采用 Wiki，控制检索/模型等变量后比较 Wiki 增量价值。可另设 C 与 C+混合检索、不同分块策略等消融组，不必全部实施。A 无检索，不能计算检索召回率；B/C/D 采用共同原始来源证据标注，避免 Wiki 改变检索单元造成不公平比较。保持语料版本、问题集、模型、生成参数、上下文预算一致或记录差异；调参集和测试集隔离。候选指标 Recall@K、Precision@K、MRR、答案正确性、引用正确性、耗时及成本。严禁预设优胜结果或虚构数据。

## 8. 结论与后续

建议主参考组合：LangChain4j 官方示例（Java 流程）、QMD（可切换检索）、RAGFlow（文档分块与证据展示）、FastGPT（检索测试）、Wiki 插件（知识组织研究）。Spring AI、Java-RAG、MaxKB 作为补充。无需直接引入任一整套平台。

本轮完成公开资料筛选和两处源码片段初核，未完成固定 SHA 全仓审计、依赖兼容测试、许可证全面检查、模型/检索实验、运行测试。下一轮 AI-R03：中文 Embedding 模型与语义检索。重点比较模型许可、中文语义能力、维度、部署/API 成本、Java 接入、隐私和可复现实验；不提前锁定供应商。

现行 D-013/D-016 仍有效；新增 RAG/Wiki 技术边界需负责人正式批准后方可纳入开发。本轮没有变更正式决策、业务代码、OpenSpec、数据库、依赖或 Git 状态。建议 01 号登记研究进度，不登记为开发授权。

## 9. 可复核原始链接（本轮公开网页）

1. https://github.com/langchain4j/langchain4j
2. https://github.com/langchain4j/langchain4j-examples/blob/main/rag-examples/src/main/java/_2_naive/Naive_RAG_Example.java
3. https://docs.langchain4j.dev/tutorials/spring-boot-integration/
4. https://github.com/spring-projects/spring-ai/blob/main/README.md
5. https://github.com/infiniflow/ragflow/blob/main/docs/guides/agent/agent_workflow/basic_component.md
6. https://github.com/1Panel-dev/MaxKB
7. https://github.com/labring/FastGPT/blob/main/document/content/guide/dataset/dataset_engine.en.mdx
8. https://github.com/labring/FastGPT/blob/main/README_en.md
9. https://github.com/tobi/qmd/blob/main/src/index.ts
10. https://github.com/ChinaYiqun/java-rag
11. https://github.com/ddsyasas/llm-wiki
12. https://github.com/biks2013-tools/llm-wiki
13. https://github.com/praneybehl/llm-wiki-plugin
14. https://github.com/NiharShrotri/llm-wiki

注：本报告为项目内部 Markdown 技术调研记录，不是正式学术研究报告提交版；仓库链接为技术参考，不替代论文正式参考文献。
