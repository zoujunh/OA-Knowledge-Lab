# P01-04 WP-05｜模型、Embedding 与 JCS 运行规格 V0.2

> **文档状态：V0.2 候选规格（DRAFT / NOT APPROVED）**  
> **工作包：** WP-05｜模型、Embedding 与 JCS 运行规格  
> **所属阶段：** P01-04｜MVP 实施规格编制  
> **修订日期：** 2026-12-07  
> **V0.1 原件 Blob：** 60dc3ece67372972c1ba15f59eb981350c67924f  
> **第一轮独立审查：** 2dd6282250f01177a749f99eab8afcd2c6416868  
> **修订分支：** chatgpt/wp05-v02-revision-20261207（候选交付）  
> **修订基线 HEAD：** 2dd6282250f01177a749f99eab8afcd2c6416868  
> **授权范围：** 负责人已授权 P01-04 的 WP-01～WP-09 规格编制，并于 2026-12-07 明确要求开启 WP-05。  
> **批准状态：** V0.2 Candidate；等待 Codex 独立审查及负责人裁定。模型、运行时、JCS 库、依赖版本和预算均未获最终批准。

---

## 0. 重要边界

本文件只形成模型、Embedding、推理运行时和 JCS 的实施候选规格，不是代码实现报告，也不是模型安装或推理验证报告。

本阶段允许：
- 阅读已归档研究、冻结契约、数据模型和 API 实施矩阵；
- 核对模型卡、官方运行时文档、Maven 元数据和开源实现源码；
- 形成模型/运行时比较、接口契约、版本身份规则、JCS 候选库分析和测试规格；
- 在 `docs/p01-04-implementation-spec` 及其基于该分支的独立修订/审查分支提交 Markdown 规格；通过 GitHub PR 交接，未经负责人授权不合并 main。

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

> V0.2 是对 V0.1 的定向候选修订。V0.1 原件与第一轮审查报告均保持不变；本文件不替代 P01-02 冻结契约。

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

### 1.1.1 冻结输入原件的补充核验记录

第一轮审查指出三份冻结资料不在 P01-04 当前分支 Tree 中。本次按任务书所列固定 Blob / 冻结提交直接读取原件：

| 原件 | 来源固定点 | 本次读取结果 |
|---|---|---|
| P01-02 负责人决策记录 V1.0 | 冻结提交 4297aada3f71bff1e6a23fb2153bf2bee7b3c1dc；Blob 0801407e80b793c3394b5c99e178d227610afcbc | 已读取；核实 D-13、D-14、D-17 |
| P01-02 技术契约 V0.2.7 修订补丁 | Blob adfdf96931238f8e0c4e924982dac55841eb90a4 | 已按任务书固定 Blob 读取 |
| P01-02 逻辑数据模型 V0.2.7 修订补丁 | Blob 02c42fc7a763d7c47b33d381ce0c52ec7aca252f | 已按任务书固定 Blob 读取 |
| P01-02 最小 API 契约 V0.2.7 修订补丁 | Blob 8481b36c53f5fc12aca29c0e8535796a7fdfad7d | 已按任务书固定 Blob 读取 |
| WP-02 物理数据模型 V0.2 R1 | Blob bfa8df926049c0146d8f0604d67476902b39224f | 已读取 ChunkRecord、ModelArtifact、EmbeddingRecord、ExperimentRun 字段定义 |

上述三个冻结补丁文件在 P01-04 当前分支目录中仍不可见；本次按任务书固定 Blob SHA 读取原件，不将它们复制到当前分支，也不修改冻结文件。

本次修订继承：
- D-13：Qwen3-Embedding-0.6B 仅为优先轻量可行性评估候选，不是最终选型。
- D-14：先完成检索层实验；生成模型和付费生成 API 不得提前启用。
- D-17：依赖版本、Maven Wrapper、构建入口、依赖树和 SBOM 后续锁定；本轮不新增已批准依赖。
- P01-02 V0.2.7 的五类 Manifest JCS schema、数组排序键、Hash 依赖图及 SHA-256 语义保持冻结。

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

### 2.6 部署级身份与启用门禁

1. 模型卡、Ollama 目录和公开源码只证明上游资料或目录项存在，不证明目标 Windows 环境可运行。
2. 模型 Tag 是请求入口，不是不可变身份。部署后必须取得完整模型制品文件清单和完整 SHA-256；不得用 12 位短前缀代替。
3. Qwen 候选必须使用明确的 qwen3-embedding:0.6b，禁止把未限定名称或 latest 当作 0.6B。
4. BGE-M3 首轮仅比较 Dense Embedding；不得由模型具备 Sparse/ColBERT 能力推导出本项目要实现这些路线。
5. BGE-small-zh-v1.5 目前仍缺少已核实的可复现目标后端；在固定后端、版本、Tokenizer 和实际输出行为前，只保留研究对照候选。
6. 只有在负责人另行批准安装/下载后，才能核验运行时版本、完整模型制品清单、Tokenizer 文件、量化、维度、Pooling 和真实输入上限。
7. 未取得完整 ModelArtifactManifest、Tokenizer 身份和 ModelRuntimeIdentity 前，不得创建可供正式索引使用的 ModelArtifact 记录或持久化 EmbeddingRecord。
8. 不得以本次规格修订为由安装 Ollama、下载模型、运行推理、调用外部/付费 API 或连接数据库。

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

WP-02 V0.2 R1 的 ChunkRecord 只保留既定字段，不新增 tokenizer_ref、tokenizer_digest 或 model-specific token_count 列。

**ChunkRecord.token_count 的唯一语义：** 由该 Chunk 的 chunker_version 所绑定的 ChunkerProfile 指定的分块 Tokenizer，对该记录对应的完整 canonical chunk text 计算的 token ID 数量。若分块算法把标题/章节前缀纳入 Chunk 内容，则这些字符也属于计数输入。计数不包含 Embedding 模型专属 query/document prefix，且按 ChunkerProfile 固定的 special-token 规则执行。

因此，ChunkRecord.token_count 只描述该 chunk 在分块 Tokenizer 下的长度，不是 Qwen、BGE-M3、BGE-small 或其他模型的通用输入 token 数；不得直接用于判定任一 Embedding 模型是否超长，也不得被模型专属 token 计数回写覆盖。

### 3.5 ChunkerProfile 与模型专属 token 计数

#### 3.5.1 chunker_version 的不可变追溯

每个 chunker_version 必须唯一解析到一份不可变 ChunkerProfile。候选登记路径：

~~~text
experiments/chunker-profiles/<chunker_version>.json
~~~

ChunkerProfile 至少包含：

| 字段 | 规则 |
|---|---|
| schema_version | 固定 chunker-profile-jcs-v1 |
| chunker_version | 与 ChunkRecord.chunker_version 完全相等；必须匹配 ^[A-Za-z0-9][A-Za-z0-9._-]{0,127}$，以保证路径安全 |
| algorithm_id / algorithm_version | 分块算法及实现版本 |
| tokenizer.name / revision | Tokenizer 精确名称与不可变 revision |
| tokenizer.artifact_digest | Tokenizer 子制品清单 SHA-256，小写 64 位十六进制 |
| tokenizer.implementation / implementation_version | 实际实现及精确版本 |
| tokenization_profile | 预处理、Unicode、normalization 与 encode 行为版本 |
| add_special_tokens | ChunkRecord.token_count 固定为 false |
| truncation_policy | 固定 reject-no-truncate-v1 |

ChunkerProfile 禁止额外未登记字段；文件内容和 Blob SHA 应进入实验交付证据。任何分块算法、Tokenizer 文件、Tokenizer 实现版本或 tokenization_profile 变化，都必须创建新的 chunker_version，不得覆盖旧 Profile。

#### 3.5.2 ChunkRecord.token_count 计算

规范计算：

~~~text
token_count = length(tokenizer.encode(canonical_chunk_text, add_special_tokens=false))
~~~

canonical_chunk_text 必须与该 Chunk 的内容身份一致；不注入 query_prefix/document_prefix；不附加模型专属 BOS/EOS 等特殊 Token；不静默截断；token_count 使用非负安全整数。计数结果必须可由 chunker_version 对应的 Tokenizer 与 Profile 重现。

#### 3.5.3 Model-specific token count

每个 ModelArtifact 必须使用自身 ModelRuntimeIdentity.tokenizer 对实际请求输入重新计数。Document 输入先按 document_prefix 与 canonical chunk text 构造最终文本，再按模型 special_tokens_profile 计数；Query 输入同理使用 query_prefix。计数覆盖最终实际送入推理运行时的文本及特殊 Token，不得使用 ChunkRecord.token_count 代替。

若运行时在服务端额外插入不可见模板或特殊 Token，必须取得等价计数证据；无法准确计算时，该模型输入长度安全性视为未验证。

#### 3.5.4 模型专属计数的存放位置

WP-02 ExperimentRun 已有 run_id、model_ref、config_version_id 等字段，但没有为每个 chunk/model/input-kind 保存 token_count 的列。本规格不新增 DDL，采用版本化实验产物候选：

~~~text
experiments/runs/<run_id>/model-token-counts.jsonl
~~~

每行至少包含 run_id、query_run_id、query_input_ref_id、chunk_id、model_ref、model_runtime_digest、tokenizer_identity_digest、input_kind（query/document）、input_sha256、token_count、counting_profile。run_id 必须引用 ExperimentRun.run_id；model_runtime_digest 必须等于 ModelArtifact.digest；tokenizer_identity_digest 必须等于 ModelRuntimeIdentity.tokenizer.artifact_digest。对于 input_kind=document，chunk_id 必填，query_run_id/query_input_ref_id 必须为 null；对于 input_kind=query，query_run_id 和 query_input_ref_id 必填、chunk_id 必须为 null，且分别引用 QueryRun 与 QueryInputReference。input_sha256 对加入相应 query/document prefix 后、交给 Tokenizer 处理的最终 UTF-8 文本计算；special token 行为由 special_tokens_profile 固定。所有记录的 model_ref 必须与 ExperimentRun.model_ref 相等；涉及模型专属计数的 Embedding 实验不得使用 model_ref=null。该 JSONL 是实验产物，不是新增数据库表或正式 API。

#### 3.5.5 超长输入处理

- 按对应 ModelArtifact.max_input_tokens 检查最终输入（含 prefix 和 special tokens）；
- 超限必须明确失败并记录模型、Chunk、Tokenizer、实际 token_count 和限制值；
- 禁止静默截断或把截断后的向量标记为成功；
- 如需调整分块边界，使用新 chunker_version 重新生成 ChunkRecord 并重新生成相应 Embedding；
- 仅模型专属 Tokenizer 改变但分块 Profile 未变时，ChunkRecord 保持原身份，但受影响模型输入必须重新计数；
- 任何旧 Chunk/Embedding 不得被覆盖。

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

### 5.2 向量精度、归一化与字节序列化候选

| 字段 | V0.2 候选值/规则 |
|---|---|
| dimension | 必须与 ModelRuntimeIdentity.embedding.dimension 相等 |
| vector_format | float32-le-v1：IEEE-754 binary32，小端 |
| normalization | l2-f32-f64acc-v1：先转 binary32，使用 binary64 顺序累计平方和，再归一化 |
| vector_bytes | 恰为 dimension × 4 字节的二进制 Float32 |
| vector_sha256 | 对最终 vector_bytes 原始字节计算 SHA-256，小写 64 位十六进制 |
| content_hash | 绑定既有 Chunk 内容身份，不另造口径 |

V0.1 的 l2-f32-java-v1 仅是旧候选标识；V0.2 提议以语言无关的 l2-f32-f64acc-v1 取代，仍待独立审查和负责人批准。

#### 5.2.1 输入和拒绝条件

1. 推理响应必须是 JSON 数值数组，数组长度严格等于 ModelArtifact.dimension。
2. 每个分量必须是 JSON number；禁止字符串、布尔、null、对象或数组。
3. 原始 JSON 数字按 IEEE-754 binary64、round-to-nearest ties-to-even 解析；结果必须有限。非零十进制数若在 binary64 解析时下溢为零，拒绝。
4. 每个 binary64 分量转换为 IEEE-754 binary32，round-to-nearest ties-to-even。结果必须有限；非零 binary64 若转换为 binary32 零，拒绝。允许非零 binary32 subnormal。
5. 维度不符、空向量、非有限数、溢出、输入下溢、全零向量均拒绝，不写入 EmbeddingRecord。

#### 5.2.2 唯一归一化算法

设转换后的 binary32 分量为 x[0..D-1]。所有语言必须严格执行：

1. 按索引从 0 到 D-1 顺序处理，不得重排维度。
2. 初始化 binary64 sum = +0.0。
3. 对每个分量，将 binary32 精确提升为 binary64；计算 square = round64(x × x)，再计算 sum = round64(sum + square)。每次乘法和加法均按 IEEE-754 binary64 round-to-nearest ties-to-even；禁止 FMA、并行归约、重排、Kahan/补偿求和或扩展精度。
4. sum 必须有限且大于 0；norm = correctly-rounded-binary64-sqrt(sum)，采用 IEEE-754 round-to-nearest ties-to-even。Java 候选使用 StrictMath.sqrt；Node.js 与 Python 必须以 Golden Vector 验证 Math.sqrt / math.sqrt 结果一致。
5. 按原顺序计算 q = round64(x / norm)，除法采用 IEEE-754 binary64 round-to-nearest ties-to-even；再将 q 转为 binary32，round-to-nearest ties-to-even，得到 y。
6. y 必须有限。若 y 等于正零或负零，写出前统一规范为正零 +0.0；其他 subnormal 值保留。
7. 对最终 y 再按相同顺序累计方式计算 squared_norm；必须满足 abs(squared_norm - 1.0) <= 2^-20。此步骤只作验证，不得再次归一化。
8. 按维度顺序将每个 y 编码为 IEEE-754 binary32 little-endian，拼接为 vector_bytes。
9. 验证 vector_bytes.length == dimension × 4。
10. 对最终 vector_bytes 原始字节计算 SHA-256，输出小写 64 位十六进制 vector_sha256。

服务端对所有模型输出统一执行且只执行一次上述规范化流程；不得根据推理后端是否声称已归一化而切换算法分支。

#### 5.2.3 语言实现约束

| 语言 | binary32 转换 | little-endian 编码 | 约束 |
|---|---|---|---|
| Java 17 | double 到 float 的 IEEE-754 转换 | ByteBuffer 明确设置 LITTLE_ENDIAN | 不使用平台默认字节序或 FMA |
| Node.js | Math.fround | DataView.setFloat32(offset, value, true) | Number 作为 binary64；按索引顺序累加 |
| Python | struct.pack/unpack 的 IEEE-754 binary32 | struct 格式 <f | Python float 作为 binary64；按索引顺序累加 |

任何语言实现若不能复现相同 Golden Vector 的最终 bytes/hash，必须阻断该实现，不得放宽误差或改变算法标识。

#### 5.2.4 规范参考向量（待三语言独立复核）

以下期望字节按本节算法离线计算，是供 Codex 独立复算的参考值，不是项目运行测试结果，也不是三语言已通过证据。

| ID | 输入 JSON 数组 | 归一化后 binary32 | vector_bytes hex（小端） | vector_sha256 |
|---|---|---|---|---|
| VEC-01 | [3, 4] | [0.6000000238418579, 0.800000011920929] | 9a99193fcdcc4c3f | 9d2c143dc5e2c8df311211d38cb9ed78357a179827854314aec553e5da319145 |
| VEC-02 | [1e-30, 2e-30, -1e-30] | [0.40824830532073975, 0.8164966106414795, -0.40824830532073975] | ec05d13eec05513fec05d1be | 1ae835219416ce19fa3b3a26bc87a3cecb80a5448cc1bba80d92ca99f5ab7a01 |
| VEC-03 | [1, -1, -0] | [0.7071067690849304, -0.7071067690849304, +0.0] | f304353ff30435bf00000000 | 5fe0b65668e29a000fafcba738e9dff0de18b85f7a80b951fa0fdea4cedd3f0e |
| VEC-04 | [1.401298464324817e-45, 2.802596928649634e-45] | [0.4472135901451111, 0.8944271802902222] | 2ef9e43e2ef9643f | 9862933ca4f722831d4a0f55b3980f9eeb94acd4f65fa02a5a8f241e8b202b03 |

必须拒绝：[0,0]（零范数）；[3.5e38,1]（binary32 溢出）；[1e-50,1]（非零输入分量转换 binary32 时下溢为零）；维度不匹配。

Codex 必须独立复算全部 VEC-01～VEC-04 的最终字节和 SHA-256，并检查平方范数容差；若发现期望值错误，先在审查报告中给出最小反例、正确字节和 Hash，不得自行静默改写本候选规格。

#### 5.2.5 与物理模型的边界

以上只定义 embedding_record 既有字段的候选语义：dimension、vector_format、normalization、vector_bytes、vector_sha256。不新增列、不修改 WP-02 DDL、不改变 ModelArtifact/EmbeddingRecord 主外键或唯一约束。格式字符串及算法仍待独立审查与负责人批准。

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

### 6.1 ModelRuntimeIdentity JCS Profile 与物理模型映射

WP-02 V0.2 R1 的 ModelArtifact 既有字段为 model_ref、provider、model_name、digest、weights_digest、quantization、dimension、tokenizer、query_prefix、document_prefix、pooling、normalization。

WP-05 不新增列、不修改表、不改变唯一键或外键。V0.2 定义独立的 ModelRuntimeIdentity JCS Profile 候选：model-runtime-identity-jcs-v1。它是 ModelArtifact 自身的身份对象，不是 P01-02 五类冻结 Manifest 的第六种 Manifest，不改变任何冻结 Manifest schema 或 hash 依赖图。

#### 6.1.1 ModelArtifactManifest

完整模型制品必须先形成不可变文件清单：

~~~json
{
  "schema_version": "model-artifact-manifest-jcs-v1",
  "files": [
    {"path":"config.json","role":"config","size_bytes":1234,"sha256":"64位小写十六进制"}
  ]
}
~~~

规范要求：
1. files 必须非空；每项必须且仅包含 path、role、size_bytes、sha256。
2. path 为相对于制品根目录的 POSIX 路径，使用 /，不得以 / 开头，不得包含 . 或 .. 路径段；路径区分大小写，不做 Unicode NFC/NFD 转换。
3. role 只允许 weights、tokenizer、vocabulary、config、adapter、template、other。
4. size_bytes 为非负安全整数；sha256 为对应文件原始字节 SHA-256，小写 64 位十六进制。
5. path 不得重复；files 按 path 的 UTF-8 无符号字节序升序排列。
6. ModelArtifactManifest 不得包含自身 artifact_digest 字段。
7. artifact_digest = lowercase_hex(SHA-256(JCS(ModelArtifactManifest)))。

权重子清单使用 schema_version model-weights-manifest-jcs-v1，仅包含 role=weights 的文件项，并按同一排序规则计算 weights_digest。没有可单独识别的权重文件集合时，weights_digest 为 null；完整 artifact_digest 仍必须存在。Tokenizer 子清单使用 schema_version model-tokenizer-manifest-jcs-v1，包含 role=tokenizer 或 role=vocabulary 的文件项，按同一规则计算 tokenizer.artifact_digest；无法完整识别 Tokenizer 制品时，模型身份不完整，不得用于持久化向量。

候选不可变存放路径：

~~~text
experiments/model-artifact-manifests/sha256/<artifact_digest>.json
experiments/model-runtime-identities/sha256/<model_runtime_digest>.json
~~~

文件内容均为 JCS UTF-8 bytes，无 BOM、无尾随换行。实际运行环境若使用其他不可变制品库，必须在后续环境规格中明确等价的内容寻址、保留和读取规则。

#### 6.1.2 ModelRuntimeIdentity 固定 JSON 结构

根对象必须且仅包含以下字段，additionalProperties=false。所有字段必须出现：

~~~json
{
  "schema_version": "model-runtime-identity-jcs-v1",
  "provider": "string",
  "runtime": {
    "name": "string",
    "version": "string",
    "backend": "string",
    "backend_version": "string",
    "device_profile": "string",
    "precision_mode": "string"
  },
  "model": {
    "repository": "string",
    "revision": "immutable revision string",
    "requested_tag": "string",
    "artifact_digest": "64 lowercase hex",
    "source_digest": "string",
    "weights_digest": null,
    "quantization": "string"
  },
  "tokenizer": {
    "name": "string",
    "revision": "immutable revision string",
    "artifact_digest": "64 lowercase hex",
    "implementation": "string",
    "implementation_version": "string",
    "tokenization_profile": "string",
    "special_tokens_profile": "string"
  },
  "embedding": {
    "dimension": 1024,
    "query_prefix": "exact string",
    "document_prefix": "",
    "pooling": "exact algorithm and implementation identity",
    "normalization": "l2-f32-f64acc-v1",
    "vector_format": "float32-le-v1",
    "max_input_tokens": 8192,
    "truncation_policy": "reject-no-truncate-v1"
  }
}
~~~

类型及语义：
- schema_version：固定 Profile ID。
- provider、runtime.name/version/backend/backend_version/device_profile/precision_mode：必填非空字符串；无独立 backend 时 backend 与 backend_version 均写 none。
- model.repository：规范仓库或注册表名称；model.revision 必须不可变，不得只填 latest/分支别名；无上游 revision 时使用 artifact:<artifact_digest>。
- model.requested_tag：精确请求 Tag；不适用时空字符串。
- model.artifact_digest：必填，ModelArtifactManifest 的完整 SHA-256。
- model.source_digest：上游原始 digest；不可获得时空字符串，不得把短前缀冒充完整摘要。
- model.weights_digest：权重子清单 SHA-256；只有无法独立识别权重子集时允许 null。
- model.quantization：未量化固定写 none，否则写精确变体。
- tokenizer.name/revision/implementation/implementation_version/tokenization_profile/special_tokens_profile：必填非空；revision 不可变。
- tokenizer.artifact_digest：必填，Tokenizer 子清单 SHA-256。
- embedding.dimension/max_input_tokens：正安全整数；max_input_tokens 必须是实际运行配置上限，不得直接抄模型卡最大值。
- query_prefix/document_prefix：精确 Unicode 字符串；无前缀使用空字符串。
- pooling：必须标识算法、层/输出选择及实现版本。
- normalization/vector_format/truncation_policy：固定候选标识。

统一语义：
- 所有字符串必须是合法 Unicode scalar sequence；禁止未配对 surrogate；不做 NFC/NFD 转换。
- 除 model.weights_digest 外，任何字段不得为 null；所有字段都必须存在。
- requested_tag、source_digest、query_prefix、document_prefix 无值时用空字符串；quantization 无量化时用 none；backend 不独立时用 none。
- artifact_digest 与 tokenizer.artifact_digest 必须是完整 SHA-256，小写 64 位十六进制。
- model.weights_digest 与 model.artifact_digest 不得混用；前者只覆盖权重子集，后者覆盖完整模型制品清单。
- provider、runtime、backend、device、precision、revision、量化、Tokenizer、维度、prefix、pooling、normalization、vector_format 或输入长度策略任一变化，均产生新的身份摘要。

#### 6.1.3 digest 计算与防自引用

规范计算：

~~~text
ModelArtifact.digest = lowercase_hex(SHA-256(UTF8(JCS(ModelRuntimeIdentity))))
~~~

1. 先按 6.1.2 校验字段、类型、空值和安全整数。
2. 对 ModelRuntimeIdentity 执行 RFC 8785 JCS。
3. 输出 UTF-8 bytes，无 BOM、无尾随换行。
4. 对原始 bytes 计算 SHA-256，存为小写 64 位十六进制。
5. 摘要不包含 model_ref、digest 自身、数据库 created_at 或其他数据库行状态字段。
6. 将规范身份对象 JCS bytes 写入内容寻址路径；读回后必须重新计算并得到同一 digest。
7. ModelArtifact 行只有在身份对象、制品清单和摘要均可读回验证时才能创建。

ModelRuntimeIdentity 不进入 SourceMappingManifest、TopicMappingManifest、BuildSourceSnapshot、ClaimInventory 或 AmendmentScope。

#### 6.1.4 与既有 ModelArtifact 列的投影

| ModelArtifact 列 | 唯一映射 |
|---|---|
| provider | ModelRuntimeIdentity.provider |
| model_name | model.repository（展示字段；revision 由 digest 对应的身份对象确定） |
| digest | ModelRuntimeIdentity JCS UTF-8 bytes 的 SHA-256 |
| weights_digest | model.weights_digest；允许 null |
| quantization | model.quantization |
| dimension | embedding.dimension |
| tokenizer | tokenizer.name（revision、实现和文件 digest 由身份对象确定） |
| query_prefix | embedding.query_prefix |
| document_prefix | embedding.document_prefix |
| pooling | embedding.pooling |
| normalization | embedding.normalization |

model_ref 是数据库主键，不参与身份摘要。model_name/tokenizer 是可读投影，不得被当作完整身份；digest 及其内容寻址身份对象才是完整身份权威来源。任何投影字段与身份对象不一致时必须拒绝写入。

#### 6.1.5 不可变规则

- 相同完整 ModelRuntimeIdentity 只能得到相同 digest。
- 任一身份字段变化必须生成新的 digest 和新的 model_ref。
- 不得更新旧 ModelArtifact 以覆盖模型、Tokenizer、运行时或归一化升级。
- 若完整 artifact_digest 或 tokenizer.artifact_digest 尚不可得，只能保留研究候选，不得创建用于持久化向量的 ModelArtifact。
- digest 冲突但身份对象 bytes 不同，视为完整性故障并 fail closed。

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

### 7.5 JCS 严格前置 JSON 校验门禁

第一轮审查确认 Java 候选库存在 null-first duplicate 检测漏洞及 byte[] UTF-8 替换解码风险。V0.2 不更换既有候选库，但禁止将其直接作为原始输入解析器。

#### 7.5.1 规范接口

候选接口：

~~~text
StrictJsonPrevalidator.validate(rawUtf8Bytes, schemaProfile)
~~~

成功时返回只读 ValidatedJsonInput，保留原始 UTF-8 bytes、严格解码得到的原始 JSON 字符串、按 schema 验证的只读解析结果和 schemaProfile ID。失败时必须在 canonicalization/hash/persistence 前终止，不得生成部分 canonical bytes 或 hash。

JCS canonicalizer 必须接收同一份已验证的原始 JSON 字符串。不得把解析结果先转成普通 Map/Dictionary/Object 再重新序列化后交给 canonicalizer；预解析对象只用于验证，不替换原始输入。

#### 7.5.2 必须执行的校验顺序

1. 对原始 bytes 执行严格 UTF-8 解码，malformed/unmappable 输入必须 REPORT 并拒绝。
2. 执行严格 JSON grammar：禁止注释、单引号、未加引号属性名、尾随逗号、前导加号、非法前导零、NaN、Infinity、缺失值及尾随第二个 JSON 根值。
3. 在所有对象层级执行 duplicate key detection；属性名必须先按 JSON escape 解码再判重，因此 x 与 \u0078 等价。
4. duplicate detection 必须在第一次值为 null 时仍拒绝第二次同名属性。
5. 校验所有字符串值和属性名的 Unicode scalar sequence；拒绝未配对高位/低位 surrogate；不得执行 NFC/NFD。
6. 校验数字词法、IEEE-754 binary64 可表示性、非有限值、项目安全整数范围及 schema 数值类型。
7. 按目标 schema 校验字段集合、required、additionalProperties、类型、null/缺失语义和枚举。
8. 对每个数组按其冻结 schema 的既有排序键验证升序、唯一性和成员约束；不得由 JCS 自动重排数组。
9. 所有步骤通过后，才把原始已验证字符串交给 JCS canonicalizer。

#### 7.5.3 Java 候选实现边界

- UTF-8：CharsetDecoder 必须配置 CodingErrorAction.REPORT。
- JSON parser：Jackson Core streaming parser 可作为候选；必须启用 StreamReadFeature.STRICT_DUPLICATE_DETECTION，并保持非标准 JSON 扩展关闭。
- 对 FIELD_NAME 和 VALUE_STRING 检查解析后的 UTF-16 序列，拒绝未配对 surrogate。
- 对 integer schema 字段检查精确整数值和绝对值不超过 2^53−1；其他 number 按 schema 和 RFC 8785/I-JSON 检查有限 binary64。
- 完成校验后调用 java-json-canonicalization 1.1 的 String 输入路径；禁止直接调用其 byte[] 构造路径。
- Jackson 版本按项目 BOM/D-17 后续锁定；本文件不批准新增或升级依赖。

#### 7.5.4 JavaScript / Python 独立验证边界

- Node.js：必须在 JSON.parse 丢失重复键信息前，使用保留对象成员序列的严格原始 JSON 解析/扫描层完成 duplicate 检测；不能依赖 JSON.parse reviver 补救。
- Python：严格 UTF-8 decode；json.loads 使用 object_pairs_hook 在每层对象构建前判重，parse_constant 必须拒绝 NaN/Infinity；解析后校验所有字符串 surrogate 和 schema 数值约束。
- 三种语言均须对同一组原始 bytes 执行 accept/reject；不能先由某一种语言解析成对象后把对象传给其他语言。

#### 7.5.5 必须拒绝的负例

| ID | 原始输入/情形 | 预期 |
|---|---|---|
| JCS-NEG-01A | {"x":null,"x":1} | duplicate key；null-first 不得漏检 |
| JCS-NEG-01B | {"x":1,"\u0078":2} | escape 解码后属性名重复 |
| JCS-NEG-01C | 嵌套对象任意层级重复 key | duplicate key |
| JCS-NEG-02A | 非法 UTF-8 bytes C3 28 | strict UTF-8 decode failure |
| JCS-NEG-02B | 字符串包含未配对 \uD800 | invalid Unicode surrogate |
| JCS-NEG-02C | 字符串包含未配对 \uDC00 | invalid Unicode surrogate |
| JCS-NEG-03A | {"n":01} | invalid JSON number grammar |
| JCS-NEG-03B | NaN / Infinity / -Infinity | non-standard/non-finite number |
| JCS-NEG-03C | 超过 2^53−1 的项目整数 | unsafe integer |
| JCS-NEG-04 | 缺字段、额外字段、错误类型、null 与缺失混淆 | schema violation |
| JCS-NEG-05 | 数组排序键重复或未按冻结键排序 | array/schema violation |
| JCS-NEG-06 | 合法 JSON 后追加第二个根值或非空尾随数据 | trailing content |

该门禁是采用 Java JCS 候选库的必要前置条件。严格前置校验及全部负例未通过前，不得批准该库进入生产依赖；若其他 RFC 8785 Golden Vector 仍不一致，应暂停采用并单独提出替换或修复方案。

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

### 8.3 跨语言必测实现与版本固定

Java、Node.js、Python 三种语言全部为必测，不得把 Python 标注为可选参考实现。

| 语言 | 候选实现 | 固定版本 / 源码基线 | 环境要求 | 角色 |
|---|---|---|---|---|
| Java 17 | io.github.erdtman:java-json-canonicalization | Maven 1.1；上游 Commit 535ab0075405f6aafb96a4197f943838130666d3 | Java 17 | Java 生产候选；必须先通过 §7.5 StrictJsonPrevalidator |
| Node.js | erdtman/canonicalize | npm 5.1.0；源码 Commit 31fb117afde3ef305b2e1d99bde539bf6300bc62 | Node.js >=22；项目 Node 24 候选 | 独立对照，不代表生产依赖批准 |
| Python | trailofbits/rfc8785.py | Python package 0.1.4；源码 Commit 65be666d0a1cb10045df20854eecd96c58a37a07 | Python >=3.10；上游声明无运行时依赖 | 独立对照，不代表生产依赖批准 |

上述版本是本轮审查可复核的参考实现固定点，不等于项目依赖已批准或已安装。实际依赖锁定仍按 D-17 单独执行。

每个实现必须对完全相同的原始 UTF-8 输入 bytes 比较：StrictJsonPrevalidator 的 accept/reject、canonical UTF-8 bytes（逐字节相等）、SHA-256（小写 64 位十六进制完全相等）、拒绝用例的规范失败类别。

不能只比较解析后的对象结构、canonical 字符串视觉结果或 JSON 语义相等。Java/Node/Python 各自先完成本语言原始 JSON 严格前置校验，再调用对应 canonicalizer。Python 和 Node 不能通过从 Java 复制 canonical bytes 来伪装独立实现。

### 8.4 必测跨语言对象

必须覆盖 RFC 8785 标准向量及 Appendix B 数字边界、SourceMappingManifest v3、TopicMappingManifest v1、BuildSourceSnapshot v3、ClaimInventory v1、AmendmentScope v2、ModelArtifactManifest JCS v1、ModelRuntimeIdentity JCS v1，以及所有 §7.5 负向输入。

五类 P01-02 冻结 Manifest 的字段、排序键、null/缺失语义和 hash 依赖关系以冻结 Blob 为唯一依据。新增的 ModelArtifactManifest / ModelRuntimeIdentity 是 WP-05 自身候选身份对象，不得反向改变五类冻结对象。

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
| EMB-13 | chunker_version 唯一解析到不可变 ChunkerProfile | Not Run |
| EMB-14 | ChunkRecord.token_count 只计 chunker tokenizer，不被当成模型通用 token 数 | Not Run |
| EMB-15 | 每个 ModelArtifact 独立计数 query/document 最终输入（含 prefix 与 special tokens） | Not Run |
| EMB-16 | 模型输入超限拒绝且无静默截断 | Not Run |
| EMB-17 | tokenizer/chunker 变更触发新身份及正确重建范围 | Not Run |
| EMB-18 | VEC-01～VEC-04 最终 Float32 bytes/hash 与参考向量一致 | Not Run |
| EMB-19 | 负零统一为正零，subnormal、overflow、underflow、zero-norm 边界 | Not Run |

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
| JCS-11 | StrictJsonPrevalidator 的 UTF-8、grammar、duplicate、surrogate、数字与 schema 门禁 | Not Run |
| JCS-12 | ModelArtifactManifest JCS v1 与 artifact_digest | Not Run |
| JCS-13 | ModelRuntimeIdentity JCS v1 与 ModelArtifact.digest | Not Run |
| JCS-14 | Java/Node/Python 对全部 RFC、五类冻结 Manifest 和 WP-05 身份对象逐字节一致 | Not Run |
| JCS-15 | §7.5 全部负例三语言 accept/reject 一致 | Not Run |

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

### 11.1 V0.2 修订状态与未决边界

| 审查项 | V0.2 文档处理状态 | 尚未完成事项 |
|---|---|---|
| WP05-P1-01 | 已补充 ModelArtifactManifest、ModelRuntimeIdentity JCS Profile、固定字段类型、null/empty/absent 规则、digest 计算及防自引用 | Codex 独立复算 Profile；负责人批准；实际制品 digest 需获准部署后获取 |
| WP05-P1-02 | 已定义 ChunkRecord.token_count 唯一语义、ChunkerProfile 追溯、模型专属计数和 JSONL 运行产物位置 | Codex 核对与 ExperimentRun 既有字段映射；实际 tokenizer 计数未运行 |
| WP05-P1-03 | 已定义 l2-f32-f64acc-v1 运算顺序、精度、舍入、负零、编码和四组参考向量 | Codex 必须独立复算 bytes/hash；Java/Node/Python 尚未执行 |
| WP05-P2-01 | 已定义 StrictJsonPrevalidator 接口、Java 候选门禁及拒绝矩阵 | Parser 依赖版本未批准；负例均 Not Run |
| WP05-P2-02 | 已固定 Java/Node/Python 三个参考实现的候选版本与源码 Commit | 三语言字节级比较未执行 |
| WP05-P2-03 | 已明确模型 Tag、完整制品 digest、BGE-small 后端及部署授权门禁 | Ollama/模型未安装或下载；完整 digest 未取得 |
| WP05-P3-01 | 保留 Java JCS 1.1 维护活跃度、旧构建插件和依赖风险说明 | 后续依赖/SBOM 审查 |

本表中的“已补充”只表示候选规格文字已补齐，不表示实现、构建、测试或实际环境验证通过。

## 12. WP-05 退出条件

WP-05 规格工作包需满足以下条件后，才能提交负责人验收：

1. 三个指定模型的模型卡、许可证、维度、序列长度、Tokenizer、Pooling、归一化、前缀和运行后端比较完整，并明确区分公开资料、候选和实测。
2. Ollama HTTP 请求/响应、批量、超时、截断和失败语义可实施且不改变冻结 API。
3. ModelArtifact 与 EmbeddingRecord 字段语义可追溯至 WP-02 DDL；ModelRuntimeIdentity Profile、artifact manifest、digest、tokenizer、chunker 与向量身份之间无未解释冲突。
4. ChunkRecord.token_count 唯一含义明确；每个模型的最终输入 token_count 独立计算并有版本化运行证据位置；未新增 DDL。
5. Float32 归一化算法具有精确可复现的运算顺序、精度、舍入、零值和最终字节规则；全部参考向量经 Java、Node、Python 独立复算一致。
6. JCS 严格前置解析门禁覆盖 UTF-8、JSON grammar、全层级重复属性、转义后重复、null-first duplicate、surrogate、数值及 schema。
7. Java、Node、Python 对 RFC 8785、五类冻结 Manifest 和 WP-05 自身身份对象完成 canonical bytes、SHA-256 与 accept/reject 一致性验证。
8. JCS Java 库候选风险明确；严格前置校验与 Golden Vector 未通过前不得批准生产采用。
9. 模型 Tag、完整 artifact digest、Tokenizer 文件、BGE-small 后端等部署级事项均设有明确授权后门禁。
10. 资源、延迟、成本和许可证证据明确区分公开资料、理论值、实测结果和未知项。
11. 所有未决事项均有编号、候选、影响和批准状态。
12. 无安装、模型下载/运行、外部/付费 API、数据库操作、代码开发或真实测试。
13. 完成独立审查及问题闭环。
14. 负责人明确验收 WP-05 交付。

以上测试当前仍全部 Not Run。WP-05 V0.2 的规格文字修订不代表任何测试通过。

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
5. Node.js canonicalize 5.1.0 固定源码：https://github.com/erdtman/canonicalize/tree/31fb117afde3ef305b2e1d99bde539bf6300bc62
6. Python rfc8785 0.1.4 固定源码：https://github.com/trailofbits/rfc8785.py/tree/65be666d0a1cb10045df20854eecd96c58a37a07


## 14. V0.2 修订追踪矩阵

| 第一轮问题 | V0.2 落位 | 修订结果 | 证据状态 |
|---|---|---|---|
| WP05-P1-01 | §6.1.1～§6.1.5 | 固定 ModelArtifactManifest 与 ModelRuntimeIdentity JCS Profile、字段类型、摘要规则、存储寻址和不可变性 | 规格已写；待 Codex 复算及负责人批准 |
| WP05-P1-02 | §3.4～§3.5 | 固定 ChunkRecord.token_count 语义、chunker_version 对应 ChunkerProfile、模型专属计数和运行产物字段 | 规格已写；未执行 tokenizer |
| WP05-P1-03 | §5.2.1～§5.2.5 | 固定 binary32 输入转换、binary64 顺序累计、sqrt/division、负零、字节序和 SHA-256 | 规格已写；四组参考向量待 Codex 独立复算 |
| WP05-P2-01 | §7.5 | 固定严格 UTF-8、JSON grammar、duplicate、surrogate、数值、schema 和数组门禁 | 规格已写；所有负例 Not Run |
| WP05-P2-02 | §8.3～§8.4 | Python 从可选提升为必测；固定 Java/Node/Python 参考实现 Commit/版本 | 规格已写；跨语言比较 Not Run |
| WP05-P2-03 | §2.6、§11.1 | 固定 Tag/完整 digest/后端的部署级启用门禁 | 规格已写；无部署授权 |
| WP05-P3-01 | §7.4、§11.1 | 保留候选 JCS 库维护活跃度和构建插件风险 | 风险保留；后续 SBOM 审查 |

V0.2 只新增候选规格文件和修订说明，不修改 V0.1 原件、P01-02 冻结 Blob、WP-02 DDL、WP-03 API、WP-04 权限映射或 P01-03 数据集。

---

**当前结论：** WP-05 V0.2 Candidate，完成第一轮审查问题的定向规格修订。  
**第一轮独立审查：** REVISE REQUIRED（V0.1）。  
**第二轮独立审查：** 等待 Codex。  
**负责人技术选型批准：** Pending；V0.2 不冻结任何模型、运行时或依赖。  
**模型下载/安装/推理：** Not Authorized。  
**外部/付费 API：** Not Authorized。  
**数据库/DDL/DML：** Not Authorized。  
**P02 业务开发：** Not Authorized。  
**测试执行：** Not Run；VEC-01～VEC-04 仅为待跨语言复核的规范参考向量。
