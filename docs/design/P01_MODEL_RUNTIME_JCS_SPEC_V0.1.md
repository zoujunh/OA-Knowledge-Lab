# P01-04 WP-05｜模型、Embedding 与 JCS 运行规格 V0.1

> **文档状态：候选规格初稿（DRAFT / NOT APPROVED）**  
> **工作包：** WP-05｜模型、Embedding 与 JCS 运行规格  
> **所属阶段：** P01-04｜MVP 实施规格编制  
> **编制日期：** 2026-12-07  
> **工作分支：** `docs/p01-04-implementation-spec`  
> **编制基线 HEAD：** `27b2c18644b0653becc5e20f27e3c283ed7f72bb`  
> **授权范围：** 负责人已授权 P01-04 的 WP-01～WP-09 规格编制，并于 2026-12-07 明确要求开启 WP-05。  
> **批准状态：** 尚未通过独立审查；模型、运行时、JCS 库、依赖版本和预算均未获最终批准。

---

## 0. 重要边界

本文件只形成模型、Embedding、推理运行时和 JCS 的实施候选规格，不是代码实现报告，也不是模型安装或推理验证报告。

本阶段允许：
- 阅读已归档研究、冻结契约、数据模型和 API 实施矩阵；
- 核对模型卡、官方运行时文档、Maven 元数据和开源实现源码；
- 形成模型/运行时比较、接口契约、版本身份规则、JCS 候选库分析和测试规格；
- 在 `docs/p01-04-implementation-spec` 分支提交 Markdown 规格。

本阶段禁止：
- 下载模型、安装或升级 Ollama、运行模型推理；
- 发起外部模型 API 请求或任何付费调用；
- 连接数据库、创建数据库/账号、执行 DDL/DML；
- 修改系统环境变量或安装软件；
- 修改 P01-02 冻结文件、P01-03 V0.3-R2 数据集、Gold、Manifest；
- 编写/提交 P02 业务代码或执行真实测试；
- 修改正式 OA 工程或数据库；
- 合并 `main`、强推、删除分支或重写历史。

本文件中的“建议”“候选”“应验证”均不代表负责人批准。任何规格若需要改变 P01-02 V0.2.7，必须先提出版本化变更，不得直接覆盖冻结契约。

## 1. 依据与追踪关系

### 1.1 已批准/冻结输入

| 输入 | 本规格继承的约束 |
|---|---|
| P01-02 技术契约 V0.2.7 | JCS、Manifest、SHA-256、API、事务与数据边界均冻结；WP-05 只能提供兼容实现 |
| P01-02 负责人决策 D-13 | Qwen3-Embedding-0.6B 仅为优先轻量可行性评估候选；不是最终选型；BGE-M3、BGE-small 保留研究对照/备选；未授权安装、下载和运行 |
| P01-02 负责人决策 D-14 | 先完成检索层实验；生成模型和付费生成 API 不得提前启用 |
| P01-02 负责人决策 D-17 | 后续锁定精确依赖版本、Maven Wrapper、构建入口、依赖树与 SBOM；不得擅改全局环境 |
| P01-03 V0.3-R2 | 作为已验收数据集基线；本阶段不读取/修改正式 Gold，不改变访问矩阵 |
| WP-03 API 矩阵 V0.3 | API-01～API-21 的 capability、请求/响应与错误边界保持不变 |
| WP-04 V0.2-R1 | Model/Embedding 不得绕过 Capability、来源正文权限和版本身份约束 |

### 1.2 研究输入

- `docs/research/OA_AI_R03_EMBEDDING_RESEARCH.md`：候选模型、Ollama/Java 路线、中文检索实验设计。
- `docs/research/OA_AI_R05_VECTOR_STORAGE_RESEARCH.md`：MySQL BLOB + Java 精确向量检索、Float32 容量、性能候选阈值。
- `docs/research/OA_AI_R07_EXPERIMENT_DESIGN_RESEARCH.md`：开发集先行、模型比较、固定分块、Top-K 与实验记录规则。
- `docs/research/OA_AI_R08_MVP_ARCHITECTURE_PROPOSAL.md`：Java MVP、Ollama HTTP 候选路线、模型替换需重建索引、拒绝静默截断。
- `docs/tasks/P01-04_IMPLEMENTATION_SPEC.md`：WP-05 范围、交付物、负责人决策边界及禁止事项。

### 1.3 本轮独立查阅的外部资料

本轮查阅的是公开官方文档/仓库和 Maven Central 页面，检索日期为 2026-12-07。它们用于技术事实核对，不自动构成项目选型批准。链接和具体用途见 §13。

## 2. 模型候选比较

### 2.1 候选总览

| 项目 | Qwen3-Embedding-0.6B | BGE-M3 | BGE-small-zh-v1.5 |
|---|---|---|---|
| 项目决策定位 | **D-13 优先轻量可行性评估候选** | 研究对照/备选 | 轻量中文对照，需可复现运行后端 |
| 模型规模 | 0.6B 参数 | Ollama 目录标记约 567M | BERT 小型中文模型 |
| 原生向量维度 | 1024；官方支持 MRL 32～1024 | 1024 | 512 |
| 官方最大序列长度 | 32K | 8192 | 512（模型配置 max_position_embeddings=512） |
| 语言/能力 | 100+ 语言；instruction-aware | 100+ 语言；dense/sparse/ColBERT 多功能 | 中文模型 |
| Pooling 参考 | Last-token pooling | FlagEmbedding dense 路径候选 CLS；实际推理后端须核验 | CLS（BGE-v1.5 同系列参考路径；small 后端仍须核验） |
| 归一化参考 | 官方示例 L2 normalize | FlagEmbedding 参考配置使用 normalize_embeddings | 官方示例 L2 normalize |
| Query 指令 | 有；官方示例为任务指令 + Query 前缀 | 官方说明检索无需额外 query instruction | 可对短 query 使用中文检索指令 |
| Document 指令 | 官方示例不添加 | 不添加 | 不添加 |
| 模型卡许可证元数据 | Apache-2.0 | MIT | MIT |
| Ollama 官方目录观察 | 有 `0.6b` tag | 有 `latest` / `567m` tag | 本轮未找到可核实的官方目录 tag |
| 当前可用性结论 | 仅目录/模型卡信息；未下载或运行 | 仅目录/模型卡信息；未下载或运行 | 运行路线待核实 |
| 最终选型 | **待负责人批准** | **待负责人批准** | **待负责人批准** |

模型卡参数、序列长度和许可证属于上游资料声明；不能替代本项目 Windows 环境下的实际内存、延迟、中文检索质量和兼容性证据。

### 2.2 Qwen3-Embedding-0.6B

已核对的公开资料：
- 模型卡声明 0.6B 参数、100+ 语言、32K context length、默认最高 1024 维，并支持 32～1024 的自定义输出维度。
- 模型支持自定义 instruction；官方示例对 query 使用 `Instruct: {task_description}\nQuery:{query}`，对 document 不添加 instruction。
- 官方 Transformers 示例采用 last-token pooling、左侧 padding，并执行 L2 normalization。
- 模型卡许可证元数据为 Apache-2.0。
- Ollama 官方模型 tag 页面显示 `qwen3-embedding:0.6b`：639 MB、32K context window；页面展示的 digest 前缀为 `ac6da0dfba84`。

**特别风险：禁止使用未限定的 `qwen3-embedding` / `latest` 作为 0.6B 的同义写法。** 本轮 Ollama tag 页面将 `latest` 指向 4.7 GB 的 8B 模型；0.6B 必须使用明确的 `0.6b` tag，并在未来获准安装后取得完整 digest。页面上的 12 位 digest 前缀不是完整 SHA-256，不足以冻结模型身份。

候选输入模板（尚待开发集验证）：

```text
Instruct: Given a web search query, retrieve relevant passages that answer the query
Query:{query}
```

上述英文指令是官方示例，不代表它已经适配企业 OA 的请假、考勤、制度和部门知识检索。可在开发集比较官方指令与经批准的 OA 域指令，但必须固定具体文本、版本和适用范围；query 与 document 两条路径不能混用。

### 2.3 BGE-M3

已核对的公开资料：
- BAAI 模型卡声明 1024 维、8192 tokens、100+ 工作语言。
- 模型支持 dense、sparse 和 multi-vector/ColBERT 三种检索表达。
- 官方说明 BGE-M3 的 embedding retrieval 不再要求额外 query instruction。
- BAAI 模型卡许可证元数据为 MIT。
- FlagEmbedding 参考代码以 `dense_vecs` 作为 dense 输出；其检索脚本存在 CLS pooling 和 normalize 配置。最终 pooling/normalization 必须绑定具体推理后端和版本，不能仅凭模型名称推断。
- Ollama 官方目录显示 `bge-m3:latest` / `bge-m3:567m`：约 1.2 GB、8K context window；本轮页面展示的 digest 前缀为 `790764642607`。

**MVP 范围建议只验证 dense embedding。** 不因模型本身具备 sparse/ColBERT 能力，就自动扩展当前冻结的数据模型、API、检索架构或存储方案。

### 2.4 BGE-small-zh-v1.5

已核对的公开资料：
- BAAI 模型卡许可证元数据为 MIT。
- 模型配置 `max_position_embeddings=512`，hidden size 为 512；C-MTEB 模型表列出的 embedding dimension 为 512。
- BGE-v1.5 官方使用示例（同系列页面中的代码示例使用 large-zh-v1.5）采用 CLS pooling 和 L2 normalization；本规格将其列为 small 的候选路径，仍须核对 small 的实际模型配置和所选推理后端，不能将同系列示例当成 small 已运行验证。
- 对短 query 检索长 passage，官方提供中文 query instruction：`为这个句子生成表示以用于检索相关文章：`；document/passages 不添加该指令。官方也说明 v1.5 在无 instruction 时仍可用，是否加指令应按具体任务验证。
- 本轮没有在 Ollama 官方模型目录中找到可核实的该模型 tag；这不等于证明模型不能通过 Ollama 或其他后端运行，只表示当前不能将其写成已验证的 Ollama 运行路线。

如果不能取得可固定版本、可复现且符合 Java MVP 架构的推理后端，BGE-small 只能保留为研究对照，不能为了完成模型比较而临时引入未批准的 Python 常驻服务或额外推理基础设施。

### 2.5 比较结论（不是最终选型）

1. 依 D-13，先将 Qwen3-Embedding-0.6B 作为轻量可行性验证的第一候选。
2. BGE-M3 作为 1024 维 dense 对照候选。
3. BGE-small-zh-v1.5 作为 512 维轻量中文对照；是否进入首轮取决于可复现后端、资源与统一实验条件。
4. R07 要求至少有两个实际可运行方案，才能声称完成了模型比较。只有模型卡、下载大小或公开排行榜，不能替代运行结果。
5. 所有模型必须使用相同语料、相同 Chunk 内容、相同问题、相同权限范围和相同 Top-K 配置；模型专属 tokenizer 与 query instruction 必须记录。公开榜单只作背景资料，不作为 OA 场景选型结论。

## 3. Tokenizer、Pooling、前缀与输入长度契约

### 3.1 Tokenizer 身份

每个候选模型必须固定：
- 模型仓库/名称；
- 不可变模型 revision/commit；
- tokenizer 名称、revision 和 tokenizer 文件 digest；
- tokenizer 实际行为及 special token 处理；
- padding side、截断方式和最大输入长度；
- 推理后端版本与模型制品 digest。

只记录模型显示名称或可变的 `latest` tag 不足以复现输入 tokenization。若 Ollama 模型包完整包含 tokenizer，则必须通过实际模型制品 digest 固定；若分块器在 Java 侧单独运行 tokenizer，则 tokenizer 必须有独立、不可变的身份。

### 3.2 Query / Document 前缀

| 模型 | Query 前缀候选 | Document 前缀候选 |
|---|---|---|
| Qwen3-Embedding-0.6B | 官方示例 `Instruct: ...\nQuery:`；完整指令文本作为配置 | 空 |
| BGE-M3 | 空 | 空 |
| BGE-small-zh-v1.5 | 可比较空前缀与官方中文指令前缀 | 空 |

要求：
- 前缀在 Embedding 适配层按 query/document 类型注入，不回写原始文档或 canonical text。
- 前缀变化会改变向量语义，必须形成新的 ModelArtifact 身份并重新生成相关向量。
- 前缀文本必须逐字节固定，包含空格、换行、冒号和语言。
- 不能将 query prefix 误加到 document，也不能把 document prefix 误加到 query。
- 不允许客户端传入前缀或任意覆盖模型身份。

### 3.3 最大输入长度与截断

| 模型 | 模型资料上限 | 规格要求 |
|---|---:|---|
| Qwen3-Embedding-0.6B | 32K | 32K 是模型资料上限，不是已批准的运行配置；官方示例使用过 8192 max_length，实际值需按硬件和开发集确定 |
| BGE-M3 | 8192 | 以所选推理后端实际 tokenizer 复核 |
| BGE-small-zh-v1.5 | 512 | 短上下文限制；必须验证分块、标题和前缀合计 token 数 |

Ollama `POST /api/embed` 的 `truncate` 默认值为 `true`；若不显式设置，超长输入可能被静默截断。候选契约要求请求显式使用 `truncate=false`，超长输入应返回错误并由上层按既定分块策略处理，禁止无声截断或将截断后的向量冒充完整文本向量。

`dimensions` 是可选请求字段，但不能假定所有模型都支持。固定维度模型不发送该字段；Qwen MRL 维度缩减仅在具体 Ollama 版本、模型 tag 和输出形状得到实际验证后，作为独立候选配置。

### 3.4 与 ChunkRecord 的关系

- R04 的结构感知递归、384 tokens / 0 overlap 是研究起点，不是冻结值。
- R07 的模型比较阶段要求固定 Chunk 内容；每个候选模型仍须使用自己的 tokenizer 检查所有 Chunk 与 query 是否在输入上限内。
- `ChunkRecord.token_count` 必须明确其所依据的 tokenizer 身份；不得把某模型的 token_count 误当成所有模型的通用长度。
- 在同一批模型比较中，各模型 token 计数可写入评测运行记录；核心 ChunkRecord 仍按已批准数据模型定义，不擅自新增字段或改 DDL。
- 若最终模型或 tokenizer 改变导致分块边界/长度契约改变，应产生新的 chunker/config 身份并重新构建相关 Chunk 与 Embedding；不得覆盖旧运行记录。

## 4. Embedding 推理运行时

### 4.1 首选验证路线候选：Ollama HTTP

R03/R08 已将 Windows 原生 Ollama + HTTP API 作为优先验证路线，但 Ollama 是独立推理进程，不是当前冻结技术栈中已批准的基础组件。

候选调用：

```http
POST http://127.0.0.1:11434/api/embed
Content-Type: application/json
```

候选请求：

```json
{
  "model": "qwen3-embedding:0.6b",
  "input": ["text-1", "text-2"],
  "truncate": false
}
```

说明：
- `input` 可为单条文本或文本数组；批量数组用于降低 HTTP 调用次数。
- `truncate=false` 是防止静默截断的必要候选设置。
- `dimensions` 仅在特定模型支持并完成验证后使用。
- 响应含 `model`、`embeddings`，以及 `total_duration`、`load_duration`、`prompt_eval_count` 等运行统计。
- API 返回的模型名称不是完整不可变 digest；必须另行固定完整制品/运行时身份。
- 本文件不授权实际调用该 API。

### 4.2 Java 集成边界

候选设计：
- 在现有 Spring Boot 服务中定义最小内部 `EmbeddingClient` 接口；
- 为本地路线提供 `OllamaEmbeddingClient` 适配器；
- 使用项目当前已批准的 Java/Spring 依赖和 HTTP 客户端；只有在当前 POM/实际 Spring Framework 版本确认后，才决定是否使用 `RestClient`；
- 不因 Embedding 接入升级 Spring Boot、引入完整 AI Starter、增加微服务、MQ、Redis 或新的向量数据库；
- 具体 HTTP 客户端和依赖版本留待 D-17 约束下核验。

本地服务地址候选限定 loopback（如 `127.0.0.1`），不得默认绑定公网或局域网地址。外部 API 适配器属于单独审批事项。

### 4.3 批处理与请求限制

候选配置项：
- `batch_size`：每次请求文本条数；
- `max_request_bytes`：单次请求体上限；
- `connect_timeout`、`read_timeout`；
- `max_retries`、退避上限；
- `max_input_tokens`；
- `model_keep_alive`（如部署确有需要）。

这些值目前均未测量、未批准，不在 V0.1 中写死具体数字。应在获准的本机实验中逐步测量，记录冷启动与热运行、单条与批量、CPU/GPU 分配、峰值内存和 P50/P95。

### 4.4 失败处理

候选行为：
- 模型未安装、服务不可达、模型加载失败或超时：返回既有 API 契约允许的依赖不可用语义，不泄露内部路径、模型文件或凭据。
- 输入超长、输入结构错误、维度不匹配、返回数量不匹配：作为确定性失败处理，不盲目重试。
- 网络中断、短暂服务过载等可恢复故障：仅允许有界重试；禁止无限重试、无限排队或请求风暴。
- 响应中的任一向量出现 NaN、Infinity、零范数或维度错误：整批拒绝，不写入部分 Embedding。
- 模型服务故障不得阻止 OA 核心业务启动；知识检索/Embedding 能力应按依赖可用状态降级，不得伪造检索成功结果。
- 不新增 API 错误码；所有对外错误映射遵守 WP-03 V0.3。

## 5. 向量表示、精度与相似度

### 5.1 维度与空间隔离

- Qwen3-Embedding-0.6B 默认候选维度：1024。
- BGE-M3 候选维度：1024。
- BGE-small-zh-v1.5 候选维度：512。
- 不进行零填充、裁剪或跨模型向量混合。
- Qwen MRL 若获准测试 512 等缩减维度，必须视为独立模型配置/ModelArtifact 身份，不能与 1024 维记录混用。
- 即使两个模型维度相同，也不代表向量空间兼容。

### 5.2 向量精度与序列化候选

R05 已提出 Float32 BLOB 持久化候选。本规格建议继续以 Float32 为首选评估格式：

| 字段 | 候选值/规则 |
|---|---|
| `dimension` | 与 ModelArtifact 的输出维度严格一致 |
| `vector_format` | `float32-le-v1`（候选；32-bit IEEE-754 binary32、小端字节序） |
| `normalization` | `l2-f32-java-v1`（候选；服务端统一 L2 归一化规则） |
| `vector_bytes` | 二进制 Float32 字节，不用 JSON 数组作为正式持久化格式 |
| `vector_sha256` | 对最终 vector_bytes 原始字节计算 SHA-256，小写 64 位十六进制 |
| `content_hash` | 绑定既有 Chunk 内容身份，沿用物理模型字段语义，不另造口径 |

候选校验：
- Float32 转换后每个分量必须有限；
- 向量维度必须等于模型身份维度；
- L2 范数必须有限且非零；
- 持久化字节长度必须等于 `dimension × 4`；
- 写入前后字节往返、hash 与维度必须一致；
- 不同 `model_ref` 的向量不得合并计算。

上述格式字符串和归一化算法尚待负责人批准，并须与 P01-02 物理模型中的 `embedding_record.vector_format`、`normalization`、`vector_bytes`、`vector_sha256` 对齐；不能借 WP-05 擅自修改表结构。

### 5.3 相似度

候选路线：
- 向量经 L2 归一化后，使用点积计算 cosine similarity；
- 保持 R05 的 Java exact Top-K 路线作为 MVP 优先验证对象；
- R07 首轮 Top-K=5 是实验候选，不自动扩展为正式 API 默认值；
- 同分时使用稳定的 Chunk ID 顺序，避免结果顺序随机；
- 不跨模型比较原始 score，也不使用一个模型的阈值套用另一个模型；
- 不以随机向量算术性能声称中文检索质量。

### 5.4 向量容量估算（理论值，不是实测）

Float32 原始数据容量：

`N × D × 4 bytes`

| Chunk 数 N | D=1024 | D=512 |
|---:|---:|---:|
| 1,000 | 3.91 MiB | 1.95 MiB |
| 5,000 | 19.53 MiB | 9.77 MiB |
| 10,000 | 39.06 MiB | 19.53 MiB |
| 50,000 | 195.31 MiB | 97.66 MiB |

不包含 MySQL 行开销、索引、Java 对象、原文、缓存、模型内存和并发临时空间。

## 6. ModelArtifact 身份与模型替换

### 6.1 物理模型既有字段

WP-02 V0.2 的 `model_artifact` 已定义：

`model_ref, provider, model_name, digest, weights_digest, quantization, dimension, tokenizer, query_prefix, document_prefix, pooling, normalization`

WP-05 只解释这些字段的候选语义，不新增列、不改表、不改变唯一键或外键。

| 字段 | 候选语义 |
|---|---|
| `provider` | 推理服务/运行器名称及必要的精确运行器版本身份 |
| `model_name` | 精确模型仓库、不可变 tag/revision；不得只写可变 latest |
| `digest` | 完整运行身份摘要，不能只等同权重文件 hash |
| `weights_digest` | 可获得时记录模型权重制品的 SHA-256 |
| `quantization` | 精确量化类型/制品变体，如 q8_0、fp16；不明确时不得猜 |
| `dimension` | 最终输出维度 |
| `tokenizer` | tokenizer 名称、revision 与文件 digest 的可复现身份 |
| `query_prefix` | 精确 query 指令文本；无前缀时为空字符串 |
| `document_prefix` | 精确 document 指令文本；无前缀时为空字符串 |
| `pooling` | 具体 pooling 方法及其实现身份 |
| `normalization` | 归一化算法/版本 |

候选原则：`digest` 必须绑定完整运行身份（provider/runtime version、模型制品身份、量化、tokenizer、维度、query/document 前缀、pooling、normalization），而不只是权重 digest。若该身份中的任一参数变化，应创建新的不可变 ModelArtifact/model_ref；不得更新旧记录来“覆盖升级”。

候选实现可使用 JCS 生成 ModelRuntimeIdentity 的摘要，但其 schema 和字段必须先经独立审查与负责人批准，不能将它冒充为 P01-02 已冻结的 Manifest schema。运行批量、超时等实验参数属于版本化运行配置，须绑定对应实验配置 hash，不应悄悄塞入模型名称。

### 6.2 模型替换规则

任何模型、tokenizer、query/document 前缀、pooling、normalization、维度或量化变更，都视为新的模型身份。

候选完整替换流程：
1. 新建不可变 ModelArtifact/model_ref；固定模型制品、运行器、tokenizer、参数和 digest。
2. 为目标 Chunk 集合生成新 model_ref 对应的全部 EmbeddingRecord；不覆盖旧向量。
3. 校验覆盖数量、chunk 内容 hash、维度、Float32 字节长度、有限值、归一化和 vector_sha256。
4. 生成新的 SearchIndexGeneration，并绑定新 model_ref；候选索引必须完整构建和验证。
5. 使用冻结契约已有的 generation/CAS/发布边界切换服务指针；不新增未经批准的切换 API 或数据库字段。
6. 切换成功后保留旧代作为受控历史/回滚候选；只有旧代仍符合当前权威权限、来源版本和有效性要求时才可回滚。
7. 来源撤回、权限撤销、代次失效或依赖不完整时，旧索引不得因“回滚”而重新暴露失效内容。

禁止：
- 在同一索引代中混合不同模型/维度/前缀/归一化身份的向量；
- 只替换模型 tag、不重建向量；
- 将模型升级描述为普通配置热更新；
- 通过旧索引绕过来源撤销和当前权限复核。

## 7. JCS 规范化与 SHA-256

### 7.1 冻结规则

JCS 规范依据 RFC 8785；RFC 8785 属于 Informational RFC，不是 Internet Standards Track 标准。项目既有冻结契约已采用该规范，本阶段不得替换为其他“Canonical JSON”方案。

实现必须保持：
- JSON 对象属性名按 RFC 8785 的 UTF-16 code unit 规则递归排序；
- JSON 数字按 ECMAScript/JCS 规则序列化，并遵守 I-JSON / IEEE-754 约束；
- JSON 字符串按 RFC 8785 转义规则输出；
- UTF-8 编码、无 BOM；
- 不附加尾随换行或平台相关字节；
- 不对字符串做 NFC/NFD 等 Unicode normalization；
- 对象属性重复、无效 Unicode 或不符合项目 schema 的输入必须拒绝；
- JCS 不负责重排数组。数组必须先按对应冻结 schema 的排序键构造/验证；不能擅自使用一个全局排序规则。

项目中 ID、版本、计数和偏移等数值遵守冻结契约的安全整数范围（不超过 2^53−1）；若未来需要更大精度，必须版本化 schema 并按契约使用字符串表达，不能让 Java Double 静默舍入。

### 7.2 现有冻结对象，不得重新定义

| 对象 | 冻结 schema / 依据 | WP-05 实现责任 |
|---|---|---|
| SourceMappingManifest | `source-mapping-manifest-jcs-v3`；八类来源输入数组 | 严格按逻辑模型 V0.2.7 与技术契约字段构建、排序和 hash |
| TopicMappingManifest | `topic-mapping-manifest-jcs-v1` | `source_topic_mappings` 按 `mapping_id` UTF-8 无符号字节序；版本/hash 语义不变 |
| BuildSourceSnapshot | `build-source-snapshot-jcs-v3` | 同时固定 TopicMappingManifest 与来源 SourceMappingManifest 两类输入；不改双输入 hash 链 |
| ClaimInventory | `claim-inventory-jcs-v1` | 沿用既有字段、数组排序、完整性与 attestation 边界 |
| AmendmentScope | `amendment-scope-manifest-jcs-v2` | 沿用既有字段、排序、scope hash 与 review event 解耦规则 |

SourceMappingManifest v3 根对象必须且仅包含：
- `schema_version`；
- `logical_document_id`；
- `source_mapping_version`；
- `document_versions`；
- `relations`；
- `access_scope_bindings`；
- `document_reviews`；
- `claim_inventory_attestations`；
- `amendment_scope_refs`；
- `policy_bindings`；
- `principal_mapping_snapshots`。

八个数组始终出现，空值写 `[]`。`build_source_refs`、`wiki_contributions`、`source_topic_mappings` 不得重新塞回 SourceMappingManifest v3。

TopicMappingManifest v1 根对象必须且仅包含 `schema_version`、`topic_key`、`topic_mapping_version`、`source_topic_mappings`。BuildSourceSnapshot v3 必须同时保留 `topic_mapping_snapshot`、`source_mapping_snapshots` 和完整 `sources`。

具体字段类型、null/缺失、数组排序键、hash 依赖顺序和禁止循环引用，以 P01-02 冻结技术契约 V0.2.7 与逻辑模型 V0.2.7 为准；本表不是对冻结 schema 的替代。

### 7.3 SHA-256 计算

候选 Java 实现：
- 使用 JDK 自带 `MessageDigest.getInstance("SHA-256")`；
- 输入必须是 JCS 输出的 UTF-8 无 BOM 原始字节；
- 输出固定为小写 64 位十六进制；
- JDK 17 可用 `HexFormat` 完成小写十六进制编码；
- 不使用平台默认 charset；
- 不混用 Git Object ID、文件字节 hash、canonical text hash、Manifest hash 和 vector bytes hash。

对任一 Manifest：
1. 按冻结 schema 构造并校验字段；
2. 按该 schema 的既定数组键排序并拒绝重复排序键；
3. 执行 RFC 8785 JCS；
4. 取得无 BOM UTF-8 bytes；
5. 对该 byte[] 计算 SHA-256；
6. 将摘要以小写 64 位十六进制保存；
7. 按冻结依赖图顺序计算子对象 hash、来源 hash、BuildSourceSnapshot hash；禁止循环引用。

### 7.4 JCS Java 库候选与源码审查

本轮核对候选：

`io.github.erdtman:java-json-canonicalization:1.1`

公开证据：
- Maven Central 页面列出版本 1.1，许可证 Apache-2.0；
- 上游 `erdtman/java-json-canonicalization` README 声明实现 RFC 8785；
- RFC 8785 Appendix G 将该仓库列为 Java JCS 实现；
- 上游仓库最近可见提交为 `535ab0075405f6aafb96a4197f943838130666d3`（2020-08-10）；POM 仍使用较旧 Maven 插件版本，发布版本为 1.1。

**本轮源码审查发现的必须处理风险：**
1. `JsonDecoder.parseObject()` 使用 `dict.put(name, parseElement()) != null` 检查重复属性。如果第一次出现的属性值为 JSON `null`，第二次出现同名属性时 `put` 返回的旧值也是 null，重复属性检查可能漏报。不能直接将该库作为唯一的重复键防线。
2. 解析器将 JSON 数字读为 Java `Double`；必须在进入 canonicalizer 前按项目 schema 验证数值范围和类型，避免超出安全整数范围时发生精度损失。
3. byte[] 构造路径使用 UTF-8 字符串解码；调用前应使用严格 UTF-8 decoder 拒绝 malformed input，不能接受替换字符继续算 hash。
4. 必须对未配对 surrogate、转义后重复属性名、数字边界、Unicode 属性名排序和 RFC 8785 Appendix B 数字向量补充测试。
5. 上游测试目录有 arrays/french/structures/values/weird 五组测试；仅凭现有测试数量不能证明它覆盖了本项目所有冻结 schema 和边界。

因此该库仅列为**候选实现**，不是已批准依赖，也不能未经封装直接投入正式运行。候选防护方案：
- 在调用库前执行严格 UTF-8 解码；
- 使用具备 strict duplicate detection 的 JSON parser 预验证原始 JSON（含转义后同名 key）；
- 对 schema、字段集合、null/缺失、Unicode、数值安全范围和数组排序做显式校验；
- 对已验证输入再调用 JCS canonicalizer；
- 用 RFC 8785 与项目 Golden Vector 做 Java/Node 或 Python 跨语言比对；
- 若发现库无法满足完整向量，应暂停采用，另行提出依赖替换或经批准的修复/fork 方案。

不能仅因为 Maven Central 可下载或 RFC 列出该仓库，就宣称已完成本项目兼容性测试。

## 8. Golden Vector 与跨语言一致性验证

### 8.1 Golden Vector 必须记录的字段

每个向量至少包含：
- vector_id；
- schema_version / RFC 章节；
- 原始 JSON UTF-8 输入字节；
- 预期 canonical JSON 字符串；
- 预期 canonical UTF-8 bytes（必要时提供 hex）；
- 预期 SHA-256；
- accept/reject 预期；
- 若拒绝，唯一的失败类别；
- 生成来源、参考实现和人工复核记录。

本轮不伪造任何尚未计算的 expected hash；正式向量文件必须通过独立实现生成并由另一实现复核。

### 8.2 建议向量目录

| ID | 类别 | 验证目标 |
|---|---|---|
| JCS-RFC-01 | RFC 8785 object/whitespace | 紧凑序列化、递归对象属性排序 |
| JCS-RFC-02 | RFC 8785 strings | 引号、反斜线、控制字符和 Unicode 字符串 |
| JCS-RFC-03 | RFC 8785 property ordering | 非 ASCII 与补充平面字符的 UTF-16 code unit 排序 |
| JCS-RFC-04 | RFC 8785 numbers | -0、指数形式、浮点边界和 ECMAScript 数字序列化 |
| JCS-P01-01 | SourceMappingManifest v3 | 八个数组全出现、空数组、null 与缺失区分 |
| JCS-P01-02 | TopicMappingManifest v1 | 多 mapping_id 排序、重复 mapping_id 拒绝、no-op hash 稳定 |
| JCS-P01-03 | BuildSourceSnapshot v3 | 双输入快照、多个来源、来源项排序和根 hash |
| JCS-P01-04 | ClaimInventory v1 | 空章节、claim 数量、offset 和数组排序 |
| JCS-P01-05 | AmendmentScope v2 | source/target inventory 引用、Scope hash 与 review event 解耦 |
| JCS-P01-06 | Hash dependency chain | inventory/scope → source_mapping_hash → build_source_snapshot_hash，无循环引用 |
| JCS-NEG-01 | duplicate key | 普通重复 key、转义后等价 key、第一次值为 null 的重复 key |
| JCS-NEG-02 | invalid Unicode/UTF-8 | malformed UTF-8、unpaired surrogate |
| JCS-NEG-03 | unsafe number | 超安全整数、非 schema 允许的数值类型、NaN/Infinity |
| JCS-NEG-04 | schema violation | 缺字段、额外字段、null/缺失混淆、错误类型 |
| JCS-NEG-05 | array violation | 排序键重复、数组未按冻结键排序、成员重复 |
| JCS-NEG-06 | hash format | 大写 hash、长度错误、非十六进制字符 |

### 8.3 跨语言执行

候选最小验证矩阵：
- Java 17：生产候选实现；
- Node.js：使用 RFC 8785 Appendix G 的 JavaScript `canonicalize` 实现作为独立对照；
- Python：可作为第二独立参考实现，但需固定其实现仓库和版本。

每个向量要求：
- canonical JSON 字节逐字节一致；
- SHA-256 完全一致；
- accept/reject 判定一致；
- 不以“解析后的对象看起来相同”替代字节级比较。

既有 P01-02 V0.2.4 的 JCS 样例与预期 hash 作为历史回归向量保留；不能把旧 schema 的样例误标成 SourceMappingManifest v3 向量。

## 9. 测试与验收规格（均未执行）

### 9.1 Embedding 测试

| 测试组 | 验证内容 | 当前状态 |
|---|---|---|
| EMB-01 | 单条输入返回一条向量，批量输入返回数量一致且顺序稳定 | Not Run |
| EMB-02 | 返回模型名、模型身份和配置匹配 | Not Run |
| EMB-03 | 1024/512 维度与 ModelArtifact 一致 | Not Run |
| EMB-04 | Float32 转换、有限值、非零范数、L2 normalization | Not Run |
| EMB-05 | BGE/Qwen query prefix 与 document prefix 严格区分 | Not Run |
| EMB-06 | tokenizer 计数、最大长度和前缀 token 数 | Not Run |
| EMB-07 | `truncate=false` 超长输入明确失败，不静默截断 | Not Run |
| EMB-08 | 批量边界、空输入、单项错误和整批失败语义 | Not Run |
| EMB-09 | 服务不可达、模型缺失、超时和有界重试 | Not Run |
| EMB-10 | 向量字节长度、ByteOrder、往返与 vector_sha256 | Not Run |
| EMB-11 | 不同 model_ref / dimension / prefix 的向量隔离 | Not Run |
| EMB-12 | 模型更换后完整重建索引，不复用旧向量 | Not Run |

### 9.2 JCS/SHA-256 测试

| 测试组 | 验证内容 | 当前状态 |
|---|---|---|
| JCS-01 | RFC 8785 标准向量 | Not Run |
| JCS-02 | 五类冻结 Manifest schema 的 canonical bytes/hash | Not Run |
| JCS-03 | UTF-16 property sorting | Not Run |
| JCS-04 | array schema sort key 与重复键拒绝 | Not Run |
| JCS-05 | duplicate key，包括 null-first 和 escaped duplicate | Not Run |
| JCS-06 | Unicode、严格 UTF-8 和 unpaired surrogate | Not Run |
| JCS-07 | IEEE-754、安全整数、数字边界 | Not Run |
| JCS-08 | UTF-8 无 BOM、无尾随换行、lowercase SHA-256 | Not Run |
| JCS-09 | Java/Node/Python 跨语言字节级一致性 | Not Run |
| JCS-10 | hash dependency chain 无循环引用 | Not Run |

### 9.3 模型比较验收

- 仅使用获准开发集，不读取正式测试集 Gold；
- 至少两个模型实际可运行，才可声称完成比较；
- 相同语料、Chunk、问题、权限和 Top-K；
- 记录模型完整身份、tokenizer、前缀、量化、维度、延迟、内存、失败率和检索指标；
- 模型质量与存储/检索性能分开报告；
- 所有测试原始结果保留，不预填论文指标，不用公开榜单替代本项目结果。

以上均为测试设计，当前全部 Not Run。不得将测试设计写成测试通过。

## 10. 资源、延迟、费用与许可证

### 10.1 当前可证实的资源信息

| 项目 | 公开目录观察 | 不可据此推断 |
|---|---|---|
| Qwen3-Embedding-0.6B Ollama tag | 639 MB 制品显示大小 | 不等于实际 RAM/VRAM 峰值 |
| BGE-M3 Ollama tag | 1.2 GB 制品显示大小 | 不等于实际 RAM/VRAM 峰值 |
| BGE-small-zh-v1.5 | 当前未核实 Ollama tag | 不推测本地安装大小或内存 |

Ollama Windows 官方文档列出 Windows 10 22H2+；NVIDIA 551.61+ 驱动；AMD ROCm v7/HIP7 或 Vulkan 路线。Ollama 程序安装空间与模型制品存储空间应分开估算。上述为公开系统要求，不代表已核验本机硬件。

本轮可访问项目资料没有提供足以完成模型推理资源估算的 CPU、RAM、GPU/VRAM、驱动和目标模型实测结果。不得用模型文件大小代替运行内存预算。

### 10.2 延迟与性能

R05 的 10k Chunk、1024 维、5 并发、数据库+Java P95≤500ms、额外 Java 峰值堆≤256 MiB 是**待批准的候选性能目标**，且不含模型推理耗时；不是正式 SLA，也没有实测。

WP-05 应分别记录：
- 模型加载冷启动；
- 单条与批量 Embedding；
- 输入 token 数与批大小；
- CPU/GPU 使用和内存峰值；
- 每条/每批延迟 P50/P95；
- 失败率、超时和重试；
- 模型生成向量耗时与数据库/检索耗时分开统计。

### 10.3 费用与数据边界

- 本地模型不等于零成本：仍有硬件、磁盘、电力和运维成本。
- 外部 API 可能产生调用费用，并涉及企业原文/查询内容出境或第三方处理。
- 任何外部 Embedding API 都必须先有负责人批准的供应商、模型版本、预算、数据分类、传输区域、保留策略、密钥管理和访问控制。
- D-14 的“先完成检索层实验”仍然有效；本阶段不调用付费生成 API，也不以外部 API 作为默认退路。
- 不得将 P01-03 正式 Gold、受限 OA 正文或个人敏感信息发送给未经批准的外部服务。

### 10.4 许可证

本轮公开模型卡元数据：
- Qwen3-Embedding-0.6B：Apache-2.0；
- BGE-M3：MIT；
- BGE-small-zh-v1.5：MIT；
- Java JCS 候选库：Apache-2.0。

许可证元数据核对不等于完成法律审查。最终交付仍需检查模型文件、Tokenizer、量化制品、运行器、依赖传递许可证和适用使用条款，并形成 SBOM/许可证清单。

## 11. WP-05 未决事项登记

| 编号 | 未决事项 | 候选/建议 | 状态与影响 |
|---|---|---|---|
| WP05-O01 | 最终 Embedding 模型 | Qwen3-0.6B 优先可行性评估；BGE-M3 对照；BGE-small 条件对照 | 待负责人批准；未运行 |
| WP05-O02 | Ollama 精确版本与模型 tag/digest | 只使用显式 tag；完整 digest 必须实际核验 | 待授权安装后核验；当前只有目录短 digest 前缀 |
| WP05-O03 | Qwen query instruction | 官方示例 vs OA 域指令 | 待开发集比较；不能先冻结 |
| WP05-O04 | tokenizer、最大输入长度与 chunker 联动 | 固定 tokenizer revision/digest；禁止静默截断 | 待模型和分块实验 |
| WP05-O05 | Vector format 与 normalization | Float32 little-endian + L2 normalization 候选 | 待与冻结物理模型字段和负责人决策核对 |
| WP05-O06 | Ollama / Java HTTP 客户端版本 | 复用现有 Spring/HTTP 依赖，不自动升级 | 待当前 POM/依赖树核验与 D-17 |
| WP05-O07 | ModelArtifact.digest 精确身份对象 | 以完整运行身份而非仅 weights digest 为原则；JCS profile 仅候选 | 待独立审查；不得改 DDL |
| WP05-O08 | JCS Java 库 | `io.github.erdtman:java-json-canonicalization:1.1` 加严格前置校验 | 候选；源码存在 duplicate-null 检查风险，未通过本项目向量 |
| WP05-O09 | Golden Vector 的正式文件和预期 hash | RFC + 五类冻结 Manifest + 负例 + 跨语言 | 待实现/复核；本文件只定义清单 |
| WP05-O10 | 批量、超时、重试与 keep-alive | 有界、可观测、确定性失败不重试 | 待本机实测 |
| WP05-O11 | 本机资源、预算与外部 API 备选 | 先本地可行性；外部服务单独审批 | 待硬件/预算/数据边界核验 |
| WP05-O12 | BGE-small 运行后端 | 找到可固定、可复现且不扩大基础设施的后端 | 待核验；未发现可直接采用的 Ollama 官方 tag |

本登记表不是新的正式决策记录；没有任何 WP05-O 项被本文件自动批准。

## 12. WP-05 退出条件

WP-05 规格工作包需满足以下条件后，才能提交负责人验收：

1. 三个指定模型的模型卡、许可证、维度、序列长度、tokenizer、pooling、归一化、前缀和运行后端比较完整；
2. Ollama HTTP 请求/响应、批量、超时、截断和失败语义可实施且不改变冻结 API；
3. ModelArtifact 与 EmbeddingRecord 字段语义可追溯至 WP-02 DDL，模型身份、向量格式和模型替换规则无冲突；
4. JCS 方案严格继承 P01-02 V0.2.7，未改变 Manifest、排序键、hash 依赖图和 SHA-256 语义；
5. JCS Java 库候选风险明确，Golden Vector 和跨语言验证计划完整；
6. 资源、延迟、成本和许可证证据明确区分公开资料、实测结果和未知项；
7. 所有未决事项均有编号、候选、影响和批准状态；
8. 无安装、模型下载/运行、外部/付费 API、数据库操作、代码开发或真实测试；
9. 完成 ChatGPT（03）独立规格审查及问题闭环；
10. 负责人明确验收 WP-05 交付。

WP-05 验收仅代表规格文档被接受，不等于模型选型批准、依赖冻结、安装授权、模型推理授权、数据库授权、P02 开发授权或真实测试通过。

## 13. 参考资料

### 13.1 项目内基线

1. `docs/tasks/P01-04_IMPLEMENTATION_SPEC.md`
2. `docs/acceptance/P01_02_OWNER_DECISIONS_V1.0.md`（D-13、D-14、D-17）
3. `docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md`
4. `docs/design/P01_LOGICAL_DATA_MODEL_V0.2.7_PATCH.md`
5. `docs/design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md`
6. `docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md`
7. `docs/research/OA_AI_R03_EMBEDDING_RESEARCH.md`
8. `docs/research/OA_AI_R05_VECTOR_STORAGE_RESEARCH.md`
9. `docs/research/OA_AI_R07_EXPERIMENT_DESIGN_RESEARCH.md`
10. `docs/research/OA_AI_R08_MVP_ARCHITECTURE_PROPOSAL.md`

### 13.2 模型与运行时官方资料

1. Qwen3-Embedding-0.6B 模型卡：https://huggingface.co/Qwen/Qwen3-Embedding-0.6B
2. Qwen3 Embedding 官方仓库：https://github.com/QwenLM/Qwen3-Embedding
3. Ollama Qwen3 Embedding tags：https://ollama.com/library/qwen3-embedding/tags
4. BGE-M3 模型卡：https://huggingface.co/BAAI/bge-m3
5. BGE-M3 Ollama 模型页：https://ollama.com/library/bge-m3
6. BGE-M3 Ollama tags：https://ollama.com/library/bge-m3/tags
7. BGE-small-zh-v1.5 模型卡：https://huggingface.co/BAAI/bge-small-zh-v1.5
8. BGE-small-zh-v1.5 config：https://huggingface.co/BAAI/bge-small-zh-v1.5/raw/main/config.json
9. FlagEmbedding 官方仓库：https://github.com/FlagOpen/FlagEmbedding
10. Ollama Embed API：https://docs.ollama.com/api/embed
11. Ollama Windows 文档：https://docs.ollama.com/windows

### 13.3 JCS / SHA-256 资料

1. RFC 8785：https://www.rfc-editor.org/rfc/rfc8785.html
2. Java JCS 上游实现：https://github.com/erdtman/java-json-canonicalization
3. Java JCS Maven Central：https://central.sonatype.com/artifact/io.github.erdtman/java-json-canonicalization
4. JCS 参考实现与测试数据：https://github.com/cyberphone/json-canonicalization

---

**当前结论：** WP-05 V0.1 候选规格初稿。  
**独立审查：** Pending。  
**负责人技术选型批准：** Pending。  
**模型下载/安装/推理：** Not Authorized。  
**外部/付费 API：** Not Authorized。  
**数据库/DDL/DML：** Not Authorized。  
**P02 业务开发：** Not Authorized。  
**测试执行：** Not Run。
