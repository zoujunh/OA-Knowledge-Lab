# AI-R03｜Embedding 模型与中文语义检索专项研究

- 版本：V1.0，研究稿，待负责人审阅
- 日期：2026-12-04
- 项目：基于 SpringBoot + Vue 的企业智能自动化办公系统的设计与实现
- 职责：02｜需求分析、系统架构与 OpenSpec
- 前置：AI-R01、AI-R02；2026-12-03 指导教师交流及负责人确认的研究方向
- 边界：只读公开技术资料研究，不安装模型、不调用付费 API、不修改工程、数据库或正式决策。D-013、D-016 和 Task 0 基线继续有效；新增技术均待批准。

## 1. 研究目标与证据

研究中文企业制度、公文、公告与办公指南的文本嵌入、语义检索及可复现实验。模型卡和官方文档属于公开技术资料证据，论文摘要用于理论来源定位；未进行本机部署、源码固定版本核验或实测。以下参数不是最终契约，不能把公开榜单当作 OA 实验结果。

## 2. 技术原理

Tokenization 是模型内部文本编码；Chunking 是长文档分块；Text Embedding 将句子或文本块映射为稠密数值向量。与传统单词向量不同，本项目关注文本级语义表示。流程：文档解析 → 分块 → 文本向量化 → 保存向量及来源、权限、版本；查询 → 同一模型及匹配的查询预处理 → 权限和有效版本过滤 → 向量相似度排序 → Top-K → 上下文注入生成模型 → 带来源答案。

余弦相似度 = (A·B)/(||A||×||B||)，范围 [-1,1]；单位归一化后可使用点积排序。零向量、维度不一致、NaN/Infinity 应拒绝。向量分数不是正确率，不同模型分数不可直接横向比较。关键词检索对编号、精确术语可能更强，语义检索对同义表达可能更强，结论须实验检验。

## 3. 候选模型

| 模型 | 完整维度 | 最大输入 Token | 研究用途 |
|---|---:|---:|---|
| BAAI/bge-small-zh-v1.5 | 512 | 512 | 轻量中文对照 |
| BAAI/bge-base-zh-v1.5 | 768 | 512 | 中文中型备选 |
| BAAI/bge-large-zh-v1.5 | 1024 | 512 | 中文较大型备选 |
| BAAI/bge-m3 | 1024 | 8192 | 第一优先实测候选，先仅稠密检索 |
| Qwen/Qwen3-Embedding-0.6B | 1024 | 32768 | 同等优先候选，支持维度缩减 |
| Qwen3-Embedding-4B | 2560 | 32768 | 暂不纳入首轮 |
| Qwen3-Embedding-8B | 4096 | 32768 | 暂不纳入首轮 |
| text-embedding-3-small | 1536 | 8192 | 可选云端对照 |
| text-embedding-3-large | 3072 | 8192 | 暂不纳入首轮 |

最大输入长度为模型资料口径，不代表运行时配置或推荐分块长度。BGE-M3 支持 dense、sparse、multi-vector；Ollama 的普通嵌入接口不能据此推定支持全部三种模式。Qwen3 查询指令、池化、归一化等须按模型卡与实际推理后端核验；不要把生成模型当作嵌入模型。不同模型即使维度相同也不能混用向量空间。首轮不微调模型，不追求榜单最新最高分。

### 3.1 公开基准

BGE 官方模型卡历史 C-MTEB Retrieval 得分：large-zh-v1.5 70.46，base-zh-v1.5 69.49，small-zh-v1.5 61.77，multilingual-e5-large 63.66，m3e-base 56.91。仅为同表历史数据，不等同于 OA 准确率，不与不同协议的新版榜单直接比较。

## 4. 部署与架构兼容

候选一：Windows 原生 Ollama，通过 localhost:11434/api/embed 调用 BGE-M3 或 Qwen3-Embedding:0.6b；官方支持批量 input、truncate 参数和 dimensions 参数（具体模型支持须测）。建议实验使用 truncate=false，避免无声丢弃文本。固定模型 tag、实际 digest、运行器版本、量化方式、上下文配置、查询指令和硬件环境。

候选二：轻量模型在 Java/ONNX 内嵌推理，运行时兼容与 tokenizer、pooling 尚待验证。

候选三：云端 Embedding HTTP API，需网络、额度、数据授权，不能将生产隐私文本用于未经授权的实验。

Spring Boot 3.2.5 可考虑通过现有 HTTP 客户端或 RestClient 封装统一 EmbeddingClient，不因接入模型直接升级 Boot 或强行使用新版 AI Starter。Ollama 是额外推理进程，不是既有架构已批准组件。API Key 后端管理，限制超时、批量和访问权限；模型故障不阻塞 OA 核心业务启动。生成 LLM 若位于云端，检索上下文仍可能外发，必须独立评估。

## 5. 存储与检索初步估算

N 个 D 维 Float32 向量原始容量为 N×D×4 字节。5000×1024×4 = 20,480,000 字节，约 19.53 MiB。10000 条约 39.06 MiB。精确扫描复杂度 O(ND)，Top-K 可用小顶堆 O(N log K) 维护；实际延迟须测。该估算不含数据库、Java 对象、索引、原文或缓存开销。MySQL 持久化与 Java 内存检索仅为 R05 待验证方向，不新增表、不批准 DDL。

## 6. 候选选型实验（设计，未执行）

建议首轮：BGE-M3 dense、Qwen3-Embedding-0.6B，以及 BGE-small-zh-v1.5（若可获得一致可复现的推理后端）；BM25 为非向量对照。云端 small 为可选，不强制付费。若硬件不足则先缩减到两个可运行模型。

- 数据：建议先建立 30–50 份合成或获授权的中文 OA 文档、60–100 个问题，覆盖精确术语、同义改写、数字/否定条件、跨条款、无答案、历史版本和权限隔离；数量为计划，不是现有数据。包含请假、考勤、公告等正式规则时须依据 decisions.md，未批准规则不得伪装成正式制度。
- 标注：每题记录标准答案、证据文档及原文段落范围、相关性等级、可访问角色；人工复核。开发集选参，独立测试集冻结，避免测试集泄漏。所有模型用相同文档、文本块、问题、候选范围及 K；分块须适应最短候选上下文，按各 tokenizer 检查；模型专属查询指令按官方规范固定。对无答案题单列拒答指标，不强行计算未定义的召回率。
- 指标：Recall@K = 命中相关证据数/全部相关证据数；Precision@K = 命中相关证据数/K（结果不足 K 时明确口径）；MRR@K = 首个相关结果倒数排名的均值（未命中为零）；有分级标注时使用 nDCG@K。建议 K=1/3/5；跨条款题同时记录全部必要证据覆盖率。模型选择看准确性、P50/P95、批量索引速度、峰值内存、启动耗时及故障率。
- 运行：固定模型版本、量化、维度、硬件、线程、batch、分块、检索实现，区分冷启动和预热后的耗时；每项重复测量，报告样本量和波动。模型对比与检索方式对比并非严格消融；后续 R07 在固定完整方案上逐项去除 Wiki、混合检索或重排等真正存在的组件。
- 记录：query_id、model_id、revision、dimension、chunk_id、rank、score、relevance、latency_ms、错误/无答案状态；禁止编造测试值。

示例问题（未运行）：家里有事想休息五天怎么办？（语义改写）；请假恰好三天需不需要 HR 复核？（边界）；请假已被驳回还能原单重提吗？（否定）；查找指定公文编号（精确检索）；公司是否提供宠物医疗报销？（在测试语料明确不存在时作为无答案）；普通员工查询无权访问的人事通知（权限隔离）。

## 7. 质量与安全约束

权限必须在向量候选检索和上下文注入前生效；不得因 Wiki 汇总混合不同权限文档导致泄露。记录 document_id、chunk_id、文档版本、索引状态、内容哈希、模型标识、维度及预处理版本。模型、分块或内容变更须重新生成对应索引，避免新旧向量混用；撤回/删除/过期知识须及时从可检索集合排除。相似度阈值在开发集校准，不固定使用任意 0.8 阈值。错误、低相关性、无证据时拒绝编造答案；原始来源可追溯。后续 OpenSpec 才冻结字段、API、授权及失败处理。

## 8. 初步结论

建议将 BGE-M3 与 Qwen3-Embedding-0.6B 作为并列优先实测候选，BGE-small-zh-v1.5 为轻量对照；不直接选 4B/8B，不自动引入向量数据库或升级 Spring Boot。Ollama + Java HTTP 客户端是优先验证的部署路径，但实际硬件、模型下载可达性、量化影响、推理性能、许可证及 API 兼容性尚未核验。R03 文献与选型设计完成，实验未执行；最终模型未选定。下一步 R04 文本分块策略研究，R05 存储兼容核验，R07 统一实验设计，R08/R09 方案汇总与负责人审批。

## 9. 原始资料索引

以下链接为本轮公开资料定位入口；论文仅核对摘要页及相关模型卡，不宣称完成全文精读。正式论文引用须核对出版版本与完整著录信息。

1. BGE 官方模型卡：https://huggingface.co/BAAI/bge-small-zh-v1.5
2. BGE C-MTEB 历史对照表：https://huggingface.co/BAAI/bge-large-zh-v1.5
3. BGE-M3 官方模型卡：https://huggingface.co/BAAI/bge-m3
4. C-Pack 论文：https://arxiv.org/abs/2309.07597
5. BGE M3-Embedding 论文：https://arxiv.org/abs/2402.03216
6. Qwen3 Embedding 官方仓库：https://github.com/QwenLM/Qwen3-Embedding
7. Qwen3-Embedding-0.6B 模型卡：https://huggingface.co/Qwen/Qwen3-Embedding-0.6B
8. Qwen3 Embedding 论文：https://arxiv.org/abs/2506.05176
9. OpenAI Embeddings 文档：https://developers.openai.com/api/docs/guides/embeddings
10. Ollama Windows 文档：https://docs.ollama.com/windows
11. Ollama Embed API：https://docs.ollama.com/api/embed
12. Ollama 模型目录：https://ollama.com/library/bge-m3 和 https://ollama.com/library/qwen3-embedding

## 10. 交接与变更记录

新增本研究报告（建议路径 docs/research/OA_AI_R03_EMBEDDING_RESEARCH.md）；无其他工程文件修改、无 Git 提交、无数据库操作、无正式决策变更。交 01 登记研究进度；后续若获授权开展隔离实测，可交 Codex 执行并由 03 独立核验。研究结论不等同于开发授权。
