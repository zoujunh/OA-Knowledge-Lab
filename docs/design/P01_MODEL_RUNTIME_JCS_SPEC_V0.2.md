# P01-04 WP-05｜模型、Embedding 与 JCS 运行规格 V0.2

> **文档状态：第三轮修订候选（CANDIDATE / NOT APPROVED）**
> **工作包：** WP-05｜模型、Embedding 与 JCS 运行规格
> **所属阶段：** P01-04｜MVP 实施规格编制
> **修订日期：** 2026-12-07
> **工作分支：** `docs/wp05-v02-revision`
> **修订父提交：** `c52a18b16cad678c07f3c85c2e3b8ddee4997e6c`
> **第二轮补丁固定对象：** `de39971bb0a5b4d1374b6c145c5b9458fbccb7a8`
> **修订记录：** [第三轮 Changelog](../reviews/WP-05_V0.2_REVISION_R3_CHANGELOG.md)
> **离线证据：** [R3 Golden Vector 复算](../reviews/WP-05_V0.2_GOLDEN_VECTOR_R3.md)
> **授权范围：** 负责人已授权 P01-04 的 WP-01～WP-09 规格编制，并于 2026-12-07 明确要求开启 WP-05。
> **批准状态：** 等待第三轮独立审查；模型、运行时、JCS 库、依赖版本和预算均未获最终批准。

---

## 0. 重要边界

本文件只形成模型、Embedding、推理运行时和 JCS 的实施候选规格，不是代码实现报告，也不是模型安装或推理验证报告。

本阶段允许：
- 阅读已归档研究、冻结契约、数据模型和 API 实施矩阵；
- 核对模型卡、官方运行时文档、Maven 元数据和开源实现源码；
- 形成模型/运行时比较、接口契约、版本身份规则、JCS 候选库分析和测试规格；
- 在 PR #4 的 `docs/wp05-v02-revision` 分支提交候选规格和审查证据。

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

沿用 V0.1 与第二轮只读核对的公开官方文档、上游仓库和 Maven Central 资料，记录日期为 2026-12-07。它们用于技术事实核对，不自动构成项目选型批准。链接和具体用途见 §13。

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

### 3.1 Tokenizer 身份和有效输入配置

按 §6.1 的完整 tokenizer_identity 固定名称、不可变 revision、文件集合摘要、实现及精确版本、normalizer、special-token 规则、padding/truncation 行为。Query 与 Document 分别绑定 §6.1 的模板和内容摘要，并固定实际有效输入包装。显式记录禁用的步骤；不可验证时保持候选停用。变换选项影响 Token IDs 时随 Profile 进入运行 digest，不使用模型名、Tag 或批次统计代替。分块器可独立使用不同的不可变 Chunker Profile，见 §3.4。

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

### 3.4 Chunk 计数、模型计数和执行证据

**ChunkRecord.token_count** 只对实际 Chunk 的规范化正文计数。用 chunker_version 指向的不可变 Chunker Profile，固定 Tokenizer 名称、不可变 revision、文件集合 SHA-256、库和版本、normalizer、预处理、special-token 规则及分块参数。add_special_tokens=false，不含 Query/Document Prefix，不截断。R04 结构感知递归、384 tokens / 0 overlap 是研究起点。R07 同一模型比较固定 Chunk 内容。分块行为变更须新建 chunker_version 和 Chunk；仅模型 tokenizer 变化且边界与分块 Profile 不变时可保留 Chunk，仍须重新生成 Embedding 与模型专属计数。

**model_input_token_count** 取一次实际执行中模型接收的完整 Token ID 向量长度，包括模型实际特殊位、模板/后端加入的标记及 padding。不能复用 Chunk 数、按请求体字节估算或把整批 prompt_eval_count 分摊。具体构造和审计点如下：

1. 根据 input_kind 取 Profile 对应精确 Prefix，和真实 canonical chunk 文本或经授权解引用的实际 query 字符串按 Prefix + 正文拼接，不自动加分隔符。应用该方向的不可变模板一次。
2. 用 Profile 的 tokenizer normalizer/实现对模板结果编码，按已证实规则插入 Special Tokens。若后端包含文本包装，必须在实际 tokenizer 编码**前**纳入被编码文本；若后端在编码后插入 BOS/EOS 等 token、包装或 padding，则以该已核验顺序合成最终序列。候选 Profile 顺序固定为前缀/正文 → 模板 → 后端文本包装 → tokenizer/特殊 token → 后端 token 包装与 padding，阶段可显式为空。不能把已入 Token IDs 的包装当作 UTF-8 字符串补到聚合摘要中。
3. actual_input_sha256 对**实际送入 tokenizer 的最终文本**直接按严格 UTF-8、无 BOM、不改换行/Unicode 后求 SHA-256；不对 HTTP JSON、token 序列或规范化后的中间 Token 字符串求该摘要。模板摘要、prefix_sha256 另按各自原始 UTF-8 bytes 计算。按最终 Token IDs 原顺序将每个非负 uint32 以 4 字节 little-endian 串接（token-u32-le-v1），SHA-256 形成 token_sequence_sha256，字节长度须等于 count×4。需另外固定影响模型语义的 mask/位置规则；不能验证有效规则时停用可复现路径。
4. 精确计数须由受控客户端凭可验证适配器执行记录确认实际提交且实际被使用的 Token IDs，或由可信后端逐输入回执/可验证等价记录证明 execution_id、item_index、有效模型身份、文本摘要、Token 序列摘要、计数及未截断。校验模型和实际回执而非仅本地重算；文本相同但 token 序列或有效配置不一致即不匹配。无法证明时 `evidence_status=not_reproducible`，可留输入/失败摘要，但 token_sequence_sha256 与 model_input_token_count 填 null，不计入精确统计，也不能用于要求可复现的持久化和索引启用。持久记录禁止保存题目正文、Gold、原始 Token IDs 或凭据，验证所需受限重放只在获授权的保管边界进行。

#### 3.4.1 运行证据目录与身份

```text
<受控且可审计的证据根>/
  runs/<run-key>/
    run-manifest.json
    embedding-token-counts.jsonl
    proofs/<execution-id>/<item-index>.json
  model-artifacts/sha256/<digest>/model-runtime-identity.json
  chunkers/<chunker-key>/chunker-profile.json
```

run-key 是服务端 run_id 的完整原始 UTF-8 bytes 小写 hex，可逆且不含路径解释。其他业务 ID 不直接拼入路径，chunker-key 同样从 chunker_version 编码。execution-id 是适配器为每次实际发送分配的不可变 32 位小写 hex 128-bit ID，用受控 Run 域的唯一记录拒绝碰撞。重试或重执行用新 ID，重放原有结果复用原引用；批次条目从 0 按实际发送顺序固定。join 键为 (run_id,execution_id,item_index)，同一次请求多个条目不可共用 index。query 必须真实关联 query_run_id、query_input_ref_id，核对 QueryRun.run_id 与规范输入引用，chunk_id 为 null。document_chunk 必须有真实 chunk_id 并绑定 chunk_content_hash，query_run_id/query_input_ref_id 为 null。不得伪造尚未提交的 QueryRun。收尾可在既有 API-08/12 冻结执行身份下关联，无法确认真实父引用时证据不得被接纳为可复现。每个 Run 的模型边界必须非空绑定既有 ExperimentRun.model_ref，且与 ModelArtifact.digest、配置内容 hash、Profile 读回值及允许的 input_kind 一致；无模型组不产出模型计数记录，不引入跨模型混合 Run。

run-manifest 和 sidecar 是受控运行证据制品，不是 P01-02 冻结 Manifest/API。run-manifest 的 schema_version 为 `embedding-run-evidence-v1`，固定 run_id、config_version_id、config_hash、model_ref/digest、sidecar 文件名/sha256/row_count 及 proof 清单路径与 SHA-256。sidecar 每行至少含下列示例字段。counted_at 是受控时钟记录的 UTC RFC 3339 时间，不作为执行唯一键或模型身份；template_id/version 还须从对应输入方向的 Profile 与模板制品读回比对。query_input_ref_id 交叉核对原输入引用，actual_input_sha256 针对 Prefix/模板后的文本，二者摘要用途不同。verified 行必须有 proof_ref，对应受保护回执绑定相同执行元组和有效配置。可报 not_reproducible 的审计记录不得伪造 proof_ref，显示 null。

待 WP-06/运行授权明确受控根、访问记录、ACL、备份周期和保留期限前不启用。证据包先在同一受控存储暂存并逐文件校验，最后原子封存发布；根目录为只写一次/只读，校验 run-manifest 全部清单、逐行规范和唯一键与父 Run，且由受保护存储保存封存记录及不可变清单摘要。应用不能信任可替换路径中的自报摘要。缺文件、损毁、部分写入、未封存、身份不匹配或恢复时校验失败，整个证据包不进入可复现统计。备份须同一封存切点覆盖 Run 引用、包和所有已引用身份，恢复只从获授权备份写入新隔离根并逐项比对，不就地覆盖历史。访问、核验、恢复与到期审计用受控运行记录，保护内容及失败证据。

以下为合成闭合示例，run-key 为 `72756e2d66697874757265`。两次 Chunk 执行使用同一 chunk_id，两个 QueryRun 复用同一 query_input_ref_id，执行键始终不同。示例只验证结构与哈希，可用的 proof 仍需来源证明。sidecar 为 UTF-8、无 BOM，每行一个 JSON 对象且以 LF 结尾。下面 proof 示例为第一条，其它三条按各执行元组生成。proof 本体以单行 JCS、无尾随换行保存，此处格式化展示。生产 proof 必须使用批准且可验证的证明类型，`fixture-attestation` 仅用于示例。

**run-manifest.json**

```json
{
  "schema_version": "embedding-run-evidence-v1",
  "run_id": "run-fixture",
  "config_version_id": "config-fixture",
  "config_hash": "4fa1d567e8491f616e4d440035411b454e61d95e742fd008aa901514df021963",
  "model_ref": "model-fixture-a",
  "model_digest": "ffb18d606933681af310087514b30161f569084de2236cbe909876a801132cba",
  "sidecar": {
    "path": "embedding-token-counts.jsonl",
    "sha256": "18554f9be36796e3c553202e849fd4ed1cb16ba57e51cdcfc72c3aee6443e2fd",
    "row_count": 4
  },
  "proofs": [
    {
      "path": "proofs/00000000000000000000000000000001/0.json",
      "sha256": "a26f3136373476daf6788a7233acbea574999771837bf87e113c46e631c14616"
    },
    {
      "path": "proofs/00000000000000000000000000000002/0.json",
      "sha256": "e7d89683f0b3df0b51845ce20999d5ee303cee97ca7528df94b220e24049c235"
    },
    {
      "path": "proofs/00000000000000000000000000000003/0.json",
      "sha256": "9f4ca858f9e7a7a37fe5fd6b79bdc03d2ab0ac7c919495a53c721ddc0c7dc06a"
    },
    {
      "path": "proofs/00000000000000000000000000000004/0.json",
      "sha256": "9b918cb4275b2f2975acda1b5a93feb21276afc1094ef54f7d7e9ad15d29bbe1"
    }
  ]
}
```

**embedding-token-counts.jsonl**

```jsonl
{"actual_input_sha256":"f530a7eb9d5ca0b7d90e95fa56d73a8889f1ebe390a75515d658dc26f44fe032","chunk_content_hash":"f530a7eb9d5ca0b7d90e95fa56d73a8889f1ebe390a75515d658dc26f44fe032","chunk_id":"chunk-fixture","config_hash":"4fa1d567e8491f616e4d440035411b454e61d95e742fd008aa901514df021963","counted_at":"2026-12-07T08:00:00Z","evidence_status":"verified","execution_id":"00000000000000000000000000000001","input_kind":"document_chunk","item_index":0,"model_digest":"ffb18d606933681af310087514b30161f569084de2236cbe909876a801132cba","model_input_token_count":2,"model_ref":"model-fixture-a","prefix_sha256":"e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855","proof_ref":"proofs/00000000000000000000000000000001/0.json","query_input_ref_id":null,"query_run_id":null,"run_id":"run-fixture","template_id":"identity-document","template_sha256":"5e1df29a7d7beef047a35ef479a50051377d9a8e5865c3683667fe66e025c542","template_version":"1","token_format":"token-u32-le-v1","token_sequence_sha256":"34fb5c825de7ca4aea6e712f19d439c1da0c92c37b423936c5f618545ca4fa1f","tokenizer_digest":"de55a735d0b3dec5d98a05b14a61766212c2b3bedf21741c9ebf0f527cb27636"}
{"actual_input_sha256":"f530a7eb9d5ca0b7d90e95fa56d73a8889f1ebe390a75515d658dc26f44fe032","chunk_content_hash":"f530a7eb9d5ca0b7d90e95fa56d73a8889f1ebe390a75515d658dc26f44fe032","chunk_id":"chunk-fixture","config_hash":"4fa1d567e8491f616e4d440035411b454e61d95e742fd008aa901514df021963","counted_at":"2026-12-07T08:00:01Z","evidence_status":"verified","execution_id":"00000000000000000000000000000002","input_kind":"document_chunk","item_index":0,"model_digest":"ffb18d606933681af310087514b30161f569084de2236cbe909876a801132cba","model_input_token_count":2,"model_ref":"model-fixture-a","prefix_sha256":"e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855","proof_ref":"proofs/00000000000000000000000000000002/0.json","query_input_ref_id":null,"query_run_id":null,"run_id":"run-fixture","template_id":"identity-document","template_sha256":"5e1df29a7d7beef047a35ef479a50051377d9a8e5865c3683667fe66e025c542","template_version":"1","token_format":"token-u32-le-v1","token_sequence_sha256":"34fb5c825de7ca4aea6e712f19d439c1da0c92c37b423936c5f618545ca4fa1f","tokenizer_digest":"de55a735d0b3dec5d98a05b14a61766212c2b3bedf21741c9ebf0f527cb27636"}
{"actual_input_sha256":"e2a30671eb0f966e8170afe77d244918431ab1a71c9d650f4f69d75ea72f37b4","chunk_content_hash":null,"chunk_id":null,"config_hash":"4fa1d567e8491f616e4d440035411b454e61d95e742fd008aa901514df021963","counted_at":"2026-12-07T08:00:02Z","evidence_status":"verified","execution_id":"00000000000000000000000000000003","input_kind":"query","item_index":0,"model_digest":"ffb18d606933681af310087514b30161f569084de2236cbe909876a801132cba","model_input_token_count":3,"model_ref":"model-fixture-a","prefix_sha256":"7a2801cbe1c7321bfcb32ae1e378c2f66119f4a8bc879be7bcf2035755e00c1b","proof_ref":"proofs/00000000000000000000000000000003/0.json","query_input_ref_id":"query-input-fixture","query_run_id":"query-run-1","run_id":"run-fixture","template_id":"identity-query","template_sha256":"5e1df29a7d7beef047a35ef479a50051377d9a8e5865c3683667fe66e025c542","template_version":"1","token_format":"token-u32-le-v1","token_sequence_sha256":"ce99ae045c8b2a2a8a58fd1a2120956e74e90322eef45f7dfe1ca73eefe655d4","tokenizer_digest":"de55a735d0b3dec5d98a05b14a61766212c2b3bedf21741c9ebf0f527cb27636"}
{"actual_input_sha256":"e2a30671eb0f966e8170afe77d244918431ab1a71c9d650f4f69d75ea72f37b4","chunk_content_hash":null,"chunk_id":null,"config_hash":"4fa1d567e8491f616e4d440035411b454e61d95e742fd008aa901514df021963","counted_at":"2026-12-07T08:00:03Z","evidence_status":"verified","execution_id":"00000000000000000000000000000004","input_kind":"query","item_index":0,"model_digest":"ffb18d606933681af310087514b30161f569084de2236cbe909876a801132cba","model_input_token_count":3,"model_ref":"model-fixture-a","prefix_sha256":"7a2801cbe1c7321bfcb32ae1e378c2f66119f4a8bc879be7bcf2035755e00c1b","proof_ref":"proofs/00000000000000000000000000000004/0.json","query_input_ref_id":"query-input-fixture","query_run_id":"query-run-2","run_id":"run-fixture","template_id":"identity-query","template_sha256":"5e1df29a7d7beef047a35ef479a50051377d9a8e5865c3683667fe66e025c542","template_version":"1","token_format":"token-u32-le-v1","token_sequence_sha256":"ce99ae045c8b2a2a8a58fd1a2120956e74e90322eef45f7dfe1ca73eefe655d4","tokenizer_digest":"de55a735d0b3dec5d98a05b14a61766212c2b3bedf21741c9ebf0f527cb27636"}
```

**proofs/00000000000000000000000000000001/0.json**

```json
{
  "run_id": "run-fixture",
  "execution_id": "00000000000000000000000000000001",
  "item_index": 0,
  "model_ref": "model-fixture-a",
  "model_digest": "ffb18d606933681af310087514b30161f569084de2236cbe909876a801132cba",
  "config_hash": "4fa1d567e8491f616e4d440035411b454e61d95e742fd008aa901514df021963",
  "actual_input_sha256": "f530a7eb9d5ca0b7d90e95fa56d73a8889f1ebe390a75515d658dc26f44fe032",
  "token_format": "token-u32-le-v1",
  "token_sequence_sha256": "34fb5c825de7ca4aea6e712f19d439c1da0c92c37b423936c5f618545ca4fa1f",
  "model_input_token_count": 2,
  "kind": "fixture-attestation",
  "truncated": false
}
```

合成重算输入分别为 `fixture document` 和 `Q: fixture query`，演示 Token IDs 分别为 [1,2] 与 [3,4,5]。tokenizer_digest 在 sidecar 中取 ModelArtifact.tokenizer 的 `sha256:` 后缀，即完整 tokenizer_identity 的 JCS hash；files_sha256 是另一个独立摘要。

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

部署前核验显式 Tag `qwen3-embedding:0.6b` 或候选对照 `bge-m3:567m`，再独立核验 Ollama 版本、不可变 model revision、实际加载的完整制品 digest、Tokenizer、量化、包装及后端归一化。Tag 与完整 digest 各自记录并检查对应关系，禁止 latest、隐式 Tag、短摘要以及制品漂移后的原身份启动。BGE-small 仅在存在获授权且可固定的精确后端后纳入对照，不能借此启用新增服务。部署证据与核验均为 Not Run。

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

这些值目前均未测量、未批准，不在本规格中冻结具体数字。应在获准的本机实验中逐步测量，记录冷启动与热运行、单条与批量、CPU/GPU 分配、峰值内存和 P50/P95。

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

### 5.2 候选 Float32 L2 合同

沿用 R05 Float32 BLOB 与 WP-02 表 43，字段保持 dimension、vector_format、normalization、vector_bytes、vector_sha256、content_hash。候选固定格式 `float32-le-v1` 和 Lab 算法 `l2-f32-java-v2`。content_hash 保持 Chunk 内容身份，不改为向量摘要。不得以同维度、不同 model_ref 的记录混合计算。

1. 从模型原始响应中按严格 JSON 语法保留每一个 number 的原始十进制 token。禁止从 binary64 解析结果、JSON.parse 的 Number、JCS 数字序列化或其他丢失词法的 AST 恢复十进制。按数学值直接一次 RN-even 舍入至 IEEE-754 binary32，允许次正规数及单组件下溢为有符号零。舍入至无穷拒绝，NaN/±Infinity 或其他非 JSON 数字词法按语法/类型拒绝。
2. 在向量缓冲分配前，从已批准 ModelArtifact 取得正安全整数维度，对流式数组逐项计数并查实际一致。空数组、维度不匹配整向量拒绝。以有符号 64 位 checked multiplication 计算 dimension×4，配置应用、运行器与 DB/packet 字节上限，取最低适用值。候选预检基线 4096 分量、16384 字节，可覆盖现有 512/1024 维与余量；仅示范边界，实际由 WP-06 和负责人授权后锁定。维度须不超过对应模型的批准值，也不得按攻击性或损坏输入的长度直接分配。
3. 输入 binary32 各分量精确提升至 binary64。从 +0.0 按原索引逐项执行 binary64 乘法和加法，步步 RN-even。禁止重排、并行 reduction、补偿求和、FMA 或改变舍入顺序的 SIMD。对有限非零平方和用正确舍入 binary64 sqrt（Java 17 Math.sqrt 语义），norm 为零或非有限即失败。
4. 每项按原索引做 binary64 除法 RN-even，再把该**计算结果**转 binary32 RN-even。所有输出零复写为 +0.0（0x00000000），非有限拒绝。输出原始小端 binary32，每项恰 4 字节；无头、换行或分隔符。校验总长并对原始 bytes 算 SHA-256（小写 hex），写前和读回验证 dimension/format/normalization/hash 与 model_ref。整批策略沿用 §4.4。
5. 若后端已预归一化，其有效算法由 §6.1 身份固定。Lab 对**收到的**向量总是执行以上归一化一次，不按范数阈值做跳过，也不试图逆推后端原始向量。后端行为变化生成新身份，不混用旧算法/旧索引。

#### 5.2.1 三语言数值路径

| 语言 | 从已验证的原始数字 token 到 binary32 | 运算与序列化 |
|---|---|---|
| Java 17 | streaming lexer 保存 token，经严格 JSON 语法验证。候选 Float.parseFloat(token) 或 new BigDecimal(token).floatValue() 必须先通过临界向量；禁止 doubleValue 再 cast。如 BigDecimal 路径丢失词法负零，以 token 符号恢复输入零符号 | 顺序 double 乘加、Math.sqrt、double 除法、float RN-even cast；Float 原始位型按 little-endian 写入，输出零先规范化 |
| Node.js | 用保留词法的严格 tokenizer 解析数字，以 BigInt 表示十进制分子/分母，按 binary32 相邻位型及中点作 RN-even；禁止用 JSON.parse 的 Number 或 Number 再 Math.fround 代替输入舍入 | 使用独立 JS number 浮点操作按顺序计算，sqrt 必须与 Java 17 正确舍入一致。可用验证通过的运行器或以整数/有理数比较二进制中点平方确定 sqrt；Math.fround 仅用于规范的 binary64 除法结果。DataView 显式 LE |
| Python | 安全解码与保留数字串，可用 parse_int/parse_float 钩子及 parse_constant 拒绝非标准常量，经独立前置校验后用 Fraction/整数比较 RN-even 轮廓，禁止 float(Decimal(token)) 再 pack 作为输入算法 | 固定 IEEE binary64 环境、逐项操作，sqrt 用候选平台实现须核对正确舍入，必要时采用精确中点平方比较；输出位型用 struct 显式 LE。不得用数组库的向量归约代替序列 |

跨语言语义为比较十进制数学值到两个相邻可表示值的距离，正中点选择低有效位为偶数的位型，并保留负零输入。语言库候选须用同一位级结果核验。内部失败类别为 JSON_GRAMMAR、VALUE_TYPE、BINARY32_OVERFLOW、DIMENSION_ZERO、DIMENSION_MISMATCH、LENGTH_OVERFLOW、BYTE_LIMIT、ZERO_NORM、NONFINITE_INTERMEDIATE。若同时触发多个条件，采用 §7.4 严格文法/类型 → 已信任配置维度 → checked 长度与预算 → 实际数组形状（先空，后维度不符）→ 按索引核验和舍入分量 → 范数/结果。流式处理不得因后续形状检查而跨越分配门禁。这些是内部验收类别，不增加任何 Lab API 错误码。

#### 5.2.2 统一 Float32 Golden Vector

输入位型用十六进制字显示，输出列为小端存储 bytes。F32-01～03 沿用第二轮已核对值；F32-04-NEGCTRL 仅用来检验错误路径的差异。§8.3 要求三语言都运行正例、拒绝例及隔离负控制，当前语言适配器验收均 Not Run。离线算术过程见 [R3 复算报告](../reviews/WP-05_V0.2_GOLDEN_VECTOR_R3.md)。

| ID | 原始输入 | 输入舍入位型或拒绝原因 | LE bytes | SHA-256 |
|---|---|---|---|---|
| F32-01 | `[3.0, 4.0]` | `40400000,40800000` | `9a99193fcdcc4c3f` | `9d2c143dc5e2c8df311211d38cb9ed78357a179827854314aec553e5da319145` |
| F32-02 | `[1e-30, 2e-30]` | `0da24260,0e224260` | `2ef9e43e2ef9643f` | `9862933ca4f722831d4a0f55b3980f9eeb94acd4f65fa02a5a8f241e8b202b03` |
| F32-03 | `[-0.0, -3.0, 4.0]` | `80000000,c0400000,40800000` | `000000009a9919bfcdcc4c3f` | `2d7b6ab95364aa15b95d14aa00815e87e3ee41e8940081eba40ed5c29adac9d4` |
| F32-04 | `[1.000000059604644775390625000001, 1]` | `3f800001,3f800000` | `f404353ff204353f` | `0b9c1de2ff14c9d889d6ad3c0195e7f2c9684ed1df3907ae8585c56fe8896d60` |
| F32-04-NEGCTRL | `[1.000000059604644775390625000001, 1]` | `3f800000,3f800000` | `f304353ff304353f` | `7cb5f8c71cacaf4bfe2dc09b040ae0b3ad1bcc3850a57a49abd1e16fe8f9aa5e` |
| F32-05 | `[1.000000059604644775390625, 1]` | `3f800000,3f800000` | `f304353ff304353f` | `7cb5f8c71cacaf4bfe2dc09b040ae0b3ad1bcc3850a57a49abd1e16fe8f9aa5e` |
| F32-06 | `[1.000000059604644775390624999999, 1]` | `3f800000,3f800000` | `f304353ff304353f` | `7cb5f8c71cacaf4bfe2dc09b040ae0b3ad1bcc3850a57a49abd1e16fe8f9aa5e` |
| F32-07 | `[1e-60, 1]` | `00000000,3f800000` | `000000000000803f` | `22b6f43bd8d27738d3213f29e96b62d01d9d6c0ab4f9732aaae803186f51eab7` |
| F32-08 | `[1e-45, 2e-45]` | `00000001,00000001` | `f304353ff304353f` | `7cb5f8c71cacaf4bfe2dc09b040ae0b3ad1bcc3850a57a49abd1e16fe8f9aa5e` |
| F32-09 | `[-1e-45, 3.4e38]` | `80000001,7f7fc99e` | `000000000000803f` | `22b6f43bd8d27738d3213f29e96b62d01d9d6c0ab4f9732aaae803186f51eab7` |
| F32-10 | `[0, -0.0]` | 拒绝：ZERO_NORM | — | — |
| F32-11 | `[1e-60]` | 拒绝：ZERO_NORM | — | — |
| F32-12 | `[3.5e38, 1]` | 拒绝：BINARY32_OVERFLOW | — | — |
| F32-13 | `[NaN]` | 拒绝：JSON_GRAMMAR | — | — |
| F32-14 | `[Infinity]` | 拒绝：JSON_GRAMMAR | — | — |
| F32-15 | `[-Infinity]` | 拒绝：JSON_GRAMMAR | — | — |
| F32-16 | `[]` | 拒绝：DIMENSION_ZERO | — | — |
| F32-17 | `[1]`，期望维度 2 | 拒绝：DIMENSION_MISMATCH | — | — |
| F32-18 | 仅测长度函数，dimension=4097，候选 cap=16384 | 拒绝：BYTE_LIMIT，分配前 | — | — |
| F32-19 | 仅测 checked 乘法函数，dimension=2^62 | 拒绝：LENGTH_OVERFLOW；真实正常入口已由安全整数约束拦截 | — | — |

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

### 6.1 ModelRuntimeIdentity JCS Profile 与物理投影

候选 schema_version 为 `model-runtime-identity-jcs-v2`。R3 使用新版本显式区分历史补丁 v1 的闭合字段；这是模型身份文件，独立于五类冻结 Manifest。根与所有内嵌对象严格固定字段、禁止额外/缺失属性。所有字符串按输入原始有效 Unicode 保留，不做 NFC/NFD；通用拒绝条件见 §7.4。下表为全部根字段：

| 字段 | 类型与含义 |
|---|---|
| schema_version | string，固定 model-runtime-identity-jcs-v2 |
| provider、runtime_name、runtime_version | 非空 string，提供方、运行器、已核验精确版本 |
| model_repository、model_revision | 非空 string，仓库实际坐标和不可变上游 revision，Tag 单独用于定位候选 |
| artifact_kind、artifact_digest | artifact_kind 为 single-file 或 file-set-jcs-v1；artifact_digest 为有效运行制品的完整小写 SHA-256 |
| weights_digest、quantization | 各为 string 或 null；仅无法独立取得权重摘要用 null，未经量化用 quantization=null，未知量化禁止启用 |
| tokenizer_identity | 闭合对象，字段 name、revision、files_sha256、implementation、implementation_version、normalizer、special_tokens、padding、truncation。头五项均为非空 string，文件 sha 为小写 64 hex；后四项为非空版本化行为 ID，或显式 none（适用时），须能解引用下文定义 |
| input_templates | 闭合对象 query、document。每项闭合为 id、version、content_sha256，值均为非空 string，摘要为精确模板 UTF-8 文件 hash；无模板使用固定 identity 模板并 hash 其实际内容 |
| runtime_input_transform | 闭合对象 text_wrapper_sha256、token_wrapper_sha256、mask_and_position_rules_sha256、max_input_tokens；前三项小写 64 hex，分别指实际版本化配置的规范化字节；无包装需显式空配置制品摘要。max_input_tokens 为正安全整数 |
| dimension | 正安全整数；实际可分配与部署上限见 §5.2 |
| query_prefix、document_prefix | 精确 Unicode 字符串，可为空。禁止 null，禁止擅自增减空白 |
| pooling | ASCII 非空的精确算法版本 ID |
| backend_normalization | 闭合对象 mode、algorithm、precision、implementation、implementation_version。mode 只允许 none 或 l2；none 时其余四字段必须显式 null。l2 时 algorithm/implementation/implementation_version 非空版本化 string；precision 为闭合对象 input、accumulation、output，使用明确精度 ID，例如 binary32/binary64，算法 ID 要能追溯顺序、sqrt 和舍入 |
| normalization | Lab 侧算法，当前候选 l2-f32-java-v2，独立于 backend_normalization |

后端 mode 声明与实际有效运行器、制品、请求和输出核验不一致，或无法证明算法/精度/实现版本时，拒绝成为可用 ModelArtifact。公开文档所称 L2 或样本范数接近 1 不构成这项证明。

#### 6.1.1 制品可验证性与摘要

single-file 的 artifact_digest 对实际加载制品完整 bytes 求 SHA-256；file-set-jcs-v1 对闭合证据清单 `{schema_version,files}` 的 JCS bytes 求 SHA-256，schema_version 固定 file-set-jcs-v1，每项只含 path、size_bytes、sha256，按规范相对路径 UTF-8 无符号字节升序且唯一。路径为仓库/制品根相对的稳定 `/` 分隔 Unicode，禁止绝对、空段、`.`、`..`、反斜线、控制字符及符号链接跳转；实际加载成员逐一比对，不得缺失、额外或错绑。本清单是制品证据，不能替代已有冻结 Manifest。Tokenizer 文件集合用同一可验证清单独立计算 files_sha256，嵌入模型包时仍需可验证绑定。weights_digest 只指独立权重制品（多文件权重使用受控权重集合清单）校验值；它不等于整个后端制品或运行身份。Tokenizer 的行为 ID 与包装摘要须能通过受控不可变文件解析出精确生效规则，包括定义文件、Unicode normalization、special-token 阶段、padding side/长度规则、truncate=false，及后端 mask/位置规则。模板保存精确版本和 UTF-8 bytes，校验 id/version/hash 一致。不可验证任何必要输入变换时不启用。

ModelArtifact.digest = lowercase_hex(SHA-256(RFC8785-JCS(profile)))。JCS 输出是 UTF-8、无 BOM、无尾随换行。文件路径、创建时点、model_ref、ModelArtifact.digest 本身不进 Profile。以完整 digest 使用既有唯一约束，重复摘要须核对同一规范前像及现有 model_ref。按 `model-artifacts/sha256/<digest>/model-runtime-identity.json` 保存规范字节，附受控制品清单、配置和模板。先不可变写稳并再读全量摘要校验后才准登记或启用；每次加载核对 Profile schema、路径摘要、ModelArtifact 投影、运行配置与实际成员。缺失、摘要不符、路径/制品错绑时隔离记录，不能持久化为可复现向量或发布索引。保留与恢复见 §3.4.1。

#### 6.1.2 既有 DDL 字段映射

| WP-02 现有列 | 唯一投影和写入校验 |
|---|---|
| model_ref | 既有唯一 PK，服务端分配，使用 `I` 类型限制，非空，不参与 digest |
| provider | Profile.provider，按 `N` VARCHAR(191) 字符约束与有效 UTF-8 无损持久化 |
| model_name | model_repository + `@` + model_revision 的精确衔接，二者禁止内含 @，符合 `N` VARCHAR(191)；不从显示值重建前像 |
| digest、weights_digest | 各自精确小写 64 hex，`H` CHAR(64) ASCII，weights_digest 允许 SQL NULL |
| tokenizer | `sha256:` + JCS(tokenizer_identity) 的 SHA-256，ASCII 71 字符；满足 `N`，完整子对象以身份前像校验 |
| quantization、pooling、normalization | 对应 Profile 字段，`S` 为 ASCII VARCHAR(64)，quantization 可 SQL NULL；normalization 始终指 Lab 侧 |
| dimension | Profile.dimension，`V` 已有 BIGINT UNSIGNED 兼安全正整数，另按 §5.2 校验 |
| query_prefix、document_prefix | 精确 Profile 字符串，`M` MEDIUMTEXT 的实际字节边界及受控应用/packet 上限均须通过 |

后端归一化、运行器、模板、Tokenizer 完整子对象与制品核验材料保留在不可变前像或其内容寻址证据。model_ref 查 digest 后定位前像是权威追溯链。映射判错时拒绝，不截断、不大小写转换、不回退到默认值。既有列、PK/UK/FK、DDL 及 API 均无变更。运行批量和超时仍由已有版本化运行配置绑定，不写入 model_name。

#### 6.1.3 完整示例与历史兼容

示例 A 是完整 Profile，使用合成 ASCII 字段、两维及无后端预归一化。格式化展示，计算时使用 JCS canonical bytes。

```json
{
  "schema_version": "model-runtime-identity-jcs-v2",
  "provider": "local-fixture",
  "runtime_name": "fixture-runtime",
  "runtime_version": "1.0.0",
  "model_repository": "fixtures/embedding",
  "model_revision": "0123456789abcdef0123456789abcdef01234567",
  "artifact_kind": "single-file",
  "artifact_digest": "828952d9cad7a0046f7cc2e721abbd561248a6bdc2bdbd76e4d4553e1cb9c9d3",
  "weights_digest": "828952d9cad7a0046f7cc2e721abbd561248a6bdc2bdbd76e4d4553e1cb9c9d3",
  "quantization": null,
  "tokenizer_identity": {
    "name": "fixture-tokenizer",
    "revision": "fedcba9876543210fedcba9876543210fedcba98",
    "files_sha256": "f6f0a6eeea417634b2977010313db690fa63340100eb651dc8fa90aca422d31f",
    "implementation": "fixture-tokenizer",
    "implementation_version": "1.0.0",
    "normalizer": "none",
    "special_tokens": "none",
    "padding": "none",
    "truncation": "none"
  },
  "input_templates": {
    "query": {
      "id": "identity-query",
      "version": "1",
      "content_sha256": "5e1df29a7d7beef047a35ef479a50051377d9a8e5865c3683667fe66e025c542"
    },
    "document": {
      "id": "identity-document",
      "version": "1",
      "content_sha256": "5e1df29a7d7beef047a35ef479a50051377d9a8e5865c3683667fe66e025c542"
    }
  },
  "runtime_input_transform": {
    "text_wrapper_sha256": "44136fa355b3678a1146ad16f7e8649e94fb4fc21fe77e8310c060f61caaff8a",
    "token_wrapper_sha256": "44136fa355b3678a1146ad16f7e8649e94fb4fc21fe77e8310c060f61caaff8a",
    "mask_and_position_rules_sha256": "44136fa355b3678a1146ad16f7e8649e94fb4fc21fe77e8310c060f61caaff8a",
    "max_input_tokens": 8
  },
  "dimension": 2,
  "query_prefix": "Q: ",
  "document_prefix": "",
  "pooling": "mean-v1",
  "backend_normalization": {
    "mode": "none",
    "algorithm": null,
    "precision": null,
    "implementation": null,
    "implementation_version": null
  },
  "normalization": "l2-f32-java-v2"
}
```

A 的 ModelArtifact.digest 为 `ffb18d606933681af310087514b30161f569084de2236cbe909876a801132cba`，tokenizer 投影为 `sha256:de55a735d0b3dec5d98a05b14a61766212c2b3bedf21741c9ebf0f527cb27636`。

示例 B 继承 A 全部字段，仅把完整 backend_normalization 对象替换为下列对象。用替换后完整 Profile 计算，digest 为 `ed68c3e6014c5654bd5cf21f180b12884affdf4fae7903acb575a3d3d1e12109`。因此相同权重、Tokenizer 和 Lab 归一化仍形成两个隔离身份及两个 model_ref。

```json
{
  "mode": "l2",
  "algorithm": "l2-sequential-rne-v1",
  "precision": {
    "input": "binary32",
    "accumulation": "binary64",
    "output": "binary32"
  },
  "implementation": "fixture-backend",
  "implementation_version": "1.0.0"
}
```

上述示例只示意闭合字段及 hash 区分，不是下载、已部署或已批准的模型身份。若 v1 从未启用，可在最终冻结前整合到 v2 候选；若 v1 已发布或有历史引用，保留原字节、原 hash、原 model_ref 和向量身份。获批准后创建新 Profile/digest/model_ref，完整重建再走 §6.2。禁止以新字段重算旧 digest，或将旧向量与 v2 混用。

### 6.2 模型替换规则

任何模型、tokenizer、query/document 前缀、模板、后端有效输入包装、pooling、后端或 Lab 归一化、维度或量化变更，都视为新的模型身份。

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
| ClaimInventory | `claim-inventory-jcs-v2` | 沿用既有字段、数组排序、完整性与 attestation 边界 |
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

### 7.4 StrictJsonPrevalidator 和 JCS 实现门禁

1. 检查原始字节预算，立即取得独占快照。检查开头 EF BB BF 并拒绝 BOM，然后用严格 UTF-8 解码，拒绝替换字符式错误恢复。合法显式 U+FFFD 仍可保留。
2. 仅接受 RFC 8259 的一个完整 JSON 值及合法尾随空白。禁用注释、非标准常量、前导零、尾逗号和剩余输入。流式检查深度、数字 token 长度和字符串标量数，先于构造无界对象和任意精度整数。保留数字的完整原始词法。
3. 解开 JSON 字符串转义后，属性名与值都检查标量。拒绝未配对的 surrogate 以及 U+FDD0–U+FDEF、每个平面的 U+xxFFFE/U+xxFFFF（上至 U+10FFFF）。实际 UTF-8 解码的字符与转义字符执行相同检查，允许有效 surrogate pair。对每个对象独立维护按解码后 UTF-16 字符串相等规则比较的键集合，先查存在再插入，覆盖所有嵌套对象、转义等价及第一次值为 null 的重复键，禁止 Unicode 归一化后比较。
4. 按白名单 Profile 检查字段集合、类型、数组先后顺序、成员唯一性、null/Missing 和所有业务约束。对整数字段先以原始十进制数学值判断是否整除。用整数系数、净十进制指数和去除尾零的界限比较，禁止先舍入到 binary64 才判断整性或安全范围，也禁止因短词法巨大指数分配巨型整数或零串。整性通过后应用该字段冻结的正、非负或有符号范围，且默认最大绝对值不超过 2^53−1。超范围时拒绝。需要更大整数时仅遵循合同明确允许且版本化的字符串形式。精确值 9007199254740991.1 即使 binary64 显示为安全整数也返回 INTEGER_NOT_EXACT。
5. 一般 JCS 数值按十进制数学值以 RN-even 转 binary64，舍入为 ±Infinity 或非有限时拒绝，有限次正规数保留。通用 RFC 数值允许有限的表示精度损失和下溢至有符号零，JCS 输出数值零统一为 0。若项目 Profile 对相应字段规定精确域、规模或非零要求，按原始词法精确核验并拒绝违反约束的舍入。项目冻结整数字段以第 4 步核验，不因通用 JCS 规则放宽。Embedding 独立使用 §5.2 的原始词法模式，不应用这里的 binary64 数值转换。
6. 只有成功时返回不可伪造的 ValidatedJson 封装，由校验器私下构造，绑定独占原始 bytes、其 SHA-256、已解码文本或从该文本生成的封存树、已经验明的 Profile ID/版本及配置摘要、校验结果。canonicalize 只接受此封装，不开放用独立 bytes、对象或 Profile 覆盖的入口。绑定或类型校验失败一律拒绝。对外只返回标量或副本。

| 失败阶段 | 内部类别 |
|---|---|
| 原始字节预算、BOM 与严格解码 | MAX_BYTES、BOM、UTF8_INVALID |
| 文法、标量与重复键 | JSON_GRAMMAR、DEPTH_LIMIT、NUMBER_TOKEN_LIMIT、STRING_LIMIT、UNPAIRED_SURROGATE、NONCHARACTER、DUPLICATE_KEY |
| Profile、字段及数值 | SCHEMA_INVALID、INTEGER_NOT_EXACT、INTEGER_RANGE、BINARY64_OVERFLOW、NUMBER_PROFILE_RANGE |
| 封装或调用源不匹配 | INPUT_SOURCE_MISMATCH |

解析按字节门禁 → 解码 → 从左至右的严格词法和结构校验 → 按固定 schema 字段序的语义验证 → canonicalization 顺序执行。对同一 token，先核验词法及预算，再做 Unicode/重复键检查。对同一数值，先验字段类型，再验精确整性及范围或一般数值的有限性。负面用例隔离首个失败；内部类别不改变冻结 API 错误码。所有失败不输出可持久化 canonical bytes 或 hash。

| 候选预算（Pending） | 限额和理由 |
|---|---|
| 输入 | 8 MiB，设定快照、解码与树根总输入上界，并为多记录 Manifest 保留余量 |
| 深度 | 64，根容器为 1，对象/数组每嵌套一层增 1。冻结 schema 浅层，留余量且限制栈空间 |
| 数值词法 | 128 个 ASCII 字节，涵盖当前精确临界向量；超大指数用有界比较处理 |
| 单字符串 | 1,048,576 个解码后 Unicode scalar，含属性名，控制单次分配；整体仍受输入字节限额 |

预算仅为待批准的测试和部署基线。WP-06 在实际数据规模、平台及并发资源核验后确认。冻结对象若超过候选限额，暂停启用并申请扩大受支持预算，不得按候选限额重新定义冻结 schema。

| 语言 | 候选严格路径和不可变边界 |
|---|---|
| Java 17 | 入口防御性复制 byte[]，私有且不返回；CharsetDecoder 配置 REPORT，构造不可变 String。Jackson streaming 严格检测重复保留原始数字串，并检查根 EOF、Unicode、范围和 schema。JCS String 构造入口只读封装内同一个 String，禁止从原对象重新序列化。 |
| Node.js | Buffer.from(inputBuffer) 复制入口字节，不共享 ArrayBuffer/切片，不返回私有 Buffer。自定义严格词法/结构扫描保留数字字符串，TextDecoder fatal 且先检查原始 BOM。对同一解码输入构造深度封存的普通树或无原型字典，拒绝 getter、toJSON 和 Proxy 注入，JCS 只接受封装内该树。 |
| Python | bytes(输入) 捕获 bytearray/memoryview，使用 strict UTF-8。严格词法检查与 object_pairs_hook 查重复；数值 hooks 保存词法，验证后形成私有树，冻结为只读结构或由封装方法以相同已验输入产生 JCS 专用树，禁止对外暴露可变子树。拒绝 parse_constant，禁止 json.dumps 作为生产 JCS 的后备。 |

#### 7.4.1 依赖维护及启用

历史源码审查定位到 Java 候选 io.github.erdtman:java-json-canonicalization:1.1 上游固定提交 535ab0075405f6aafb96a4197f943838130666d3。其 JsonDecoder.parseObject 使用 put 返回旧值判断重复，旧值为 null 时漏判，且数值先读入 Double。严格前置校验为采用之前的必要条件，发行二进制与固定源码的对应尚待核验，历史报告同时记录上游构建插件陈旧。历史补丁的对照候选为 Node `canonicalize@5.1.0` 和 Python `cyberphone/json-canonicalization/python3` 固定提交 `32a48195b9b20fe67b1795e39e4509f14d860b45`，仅作对照，同样要锁实现及制品校验值，避免不同实现共同复用同一个待测预验证器而掩盖缺陷。保留历史审查的维护风险及可再评估选择。D-17 下须先核验维护与许可证、依赖树、构建插件、SBOM、构建入口、制品完整性及三语言全向量。如某候选无法满足或缺乏可接受的维护方案，暂停启用，提交有批准边界的替代方案。本轮没有引入新依赖。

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
| JCS-P01-04 | ClaimInventory v2 | 空章节、claim 数量、offset 和数组排序 |
| JCS-P01-05 | AmendmentScope v2 | source/target inventory 引用、Scope hash 与 review event 解耦 |
| JCS-P01-06 | Hash dependency chain | inventory/scope → source_mapping_hash → build_source_snapshot_hash，无循环引用 |
| JCS-NEG-01 | duplicate key | 普通重复 key、转义后等价 key、第一次值为 null 的重复 key |
| JCS-NEG-02 | invalid Unicode/UTF-8 | malformed UTF-8、unpaired surrogate |
| JCS-NEG-03 | unsafe number | 超安全整数、非 schema 允许的数值类型、NaN/Infinity |
| JCS-NEG-04 | schema violation | 缺字段、额外字段、null/缺失混淆、错误类型 |
| JCS-NEG-05 | array violation | 排序键重复、数组未按冻结键排序、成员重复 |
| JCS-NEG-06 | hash format | 大写 hash、长度错误、非十六进制字符 |

### 8.3 Java、Node.js、Python 强制验收矩阵

Java 17、Node.js、Python 分别独立运行所有下表用例、RFC 8785 Appendix B、五种冻结 JCS 对象、完整 ModelRuntimeIdentity v2 Profile 两例及 §8.2 全部回归。JCS 正例分别比较 canonical UTF-8 bytes 和 SHA-256，拒绝例对齐唯一失败类别并确认无可持久化输出。§8.1 的正式冻结对象预期文件须在获准实现后生成并独立复核。P01-02 V0.2.4 的历史样例继续作为其所属旧 schema 回归。以下 t/n 指合成测试 Profile：根对象恰有必填 t（可 null 的 string/array/object）或必填 n（非负安全整数），测试通用数值时明确切换 RFC Profile。JSON 代码片段呈现具体字符和 JSON 转义。

| ID | 输入或测试动作 | 三种语言共同预期 |
|---|---|---|
| PVAL-01 | {"t":[{"x":1,"x":2}]} | DUPLICATE_KEY |
| PVAL-02 | {"t":{"x":1,"\u0078":2}} | DUPLICATE_KEY |
| PVAL-03 | {"t":{"x":null,"x":1}} | DUPLICATE_KEY |
| PVAL-04 | {"t":"\uFDD0"}，另测同字符直接 UTF-8、属性名 "\uFFFF"、补充平面 "\uDBFF\uDFFF" | NONCHARACTER |
| PVAL-05 | UTF-8 hex 22c0af22 | UTF8_INVALID |
| PVAL-06 | {"t":"\uD800"}，另测仅低位 surrogate 属性名 | UNPAIRED_SURROGATE |
| PVAL-07 | {"n":9007199254740992} | INTEGER_RANGE |
| PVAL-08 | {"n":9007199254740991.1} | INTEGER_NOT_EXACT，禁止以 binary64 判整 |
| PVAL-09 | {"n":01} | JSON_GRAMMAR |
| PVAL-10 | {"n":"1"}，另测 {"n":1,"extra":true} | SCHEMA_INVALID |
| PVAL-11 | {"t":null} 与 {}；另测非空 n 收到 null | 前者接受且 canonical bytes 为 {"t":null}，后两者 SCHEMA_INVALID |
| PVAL-12 | validate 已复制的 {"n":1} 后把源缓冲中的 1 改为 2，随后请求 canonicalize；另用不同 bytes/Profile 作为覆盖参数 | 封装输出仍为 {"n":1}；覆盖入口拒绝，INPUT_SOURCE_MISMATCH |
| PVAL-13 | UTF-8 hex efbbbf7b7d | BOM |
| PVAL-14 | RFC Profile 的 1e309、-1e-400 与 0.1 | BINARY64_OVERFLOW；canonical 0；canonical 0.1 |
| PVAL-15 | 按候选预算制造 8 MiB+1、65 层、129 字节合法数字、1,048,577 个字符串标量的独立输入 | 依次 MAX_BYTES、DEPTH_LIMIT、NUMBER_TOKEN_LIMIT、STRING_LIMIT |
| PVAL-16 | {"n":9007199254740991} 与 {"n":1e0} | 接受，canonical n 分别为精确上界和 1 |
| PVAL-17 | {"t":"\uD83D\uDE00"}，另测直接编码的同一标量 | 接受，两组 UTF-8 canonical bytes 相同 |

| Float32 IDs | Java 17 | Node.js | Python |
|---|---|---|---|
| F32-01～F32-09 | §5.2.1 Java 候选逐条比对 §5.2.2 输入位型、逐项运算及最终 bytes/hash，F32-04 必须输出 f404353ff204353f | 原始词法 BigInt 路径与已验证正确舍入 sqrt，比对同一输入位型、逐项运算及最终 bytes/hash，F32-04 同左 | 原始词法 Fraction/整数路径与已验证正确舍入 sqrt，比对同一输入位型、逐项运算及最终 bytes/hash，F32-04 同左 |
| F32-04-NEGCTRL | 隔离 double→float 控制必须复现 f304353ff304353f 及其 hash，正式输入路径出现此输出即失败 | 隔离 Number→Math.fround 控制必须复现相同错误 bytes/hash，正式路径出现即失败 | 隔离 float→binary32 控制必须复现相同错误 bytes/hash，正式路径出现即失败 |
| F32-10～F32-17 | 对齐 §5.2.2 的失败类别，无可持久化输出 | 同一拒绝矩阵 | 同一拒绝矩阵 |
| F32-18～F32-19 | checked 长度测试分配前失败，确认无 buffer 分配 | 使用 BigInt/checked 长度测试确认同一门禁 | 使用任意精度整数模拟 int64 上界，确认同一门禁 |

三语言适配器、完整 JCS、模型响应采集与真实部署均为 Not Run。R3 复算使用软件有理数产生候选参考位型，证据见 §5.2.2 所链报告。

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
| WP05-O09 | Golden Vector 的正式文件和预期 hash | RFC + 五类冻结 Manifest + 负例 + 跨语言 | 本轮 Float32 候选已离线复算；正式 JCS 预期文件及跨语言测试待实现和复核 |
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
