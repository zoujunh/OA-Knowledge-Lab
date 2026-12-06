# WP-05｜模型、Embedding 与 JCS 运行规格 V0.1 独立技术审查报告

- 审查编号：WP05-IR-01
- 审查职责：03｜开发监督、独立审查与测试验收
- 审查日期：2026-12-07（UTC+08:00）
- 仓库：zoujunh/OA-Knowledge-Lab
- 工作分支：docs/p01-04-implementation-spec
- 固定审查 HEAD：fe80aeb309dada01c302c379f8f8c6164676a15a
- 审查对象：docs/design/P01_MODEL_RUNTIME_JCS_SPEC_V0.1.md
- 候选文件 Blob SHA：60dc3ece67372972c1ba15f59eb981350c67924f
- 最终结论：**REVISE REQUIRED**
- 缺陷统计：P0 0 项、P1 3 项、P2 3 项、P3 1 项
- 实施/模型/JCS 选型状态：未批准；本报告不构成批准或实施授权

---

## 1. 审查对象及 GitHub 固定版本

### 1.1 固定版本核验

| 核验项 | 实际结果 | 结论 |
|---|---|---|
| 仓库 | zoujunh/OA-Knowledge-Lab，private | PASS |
| 工作分支 | docs/p01-04-implementation-spec | PASS |
| 分支 HEAD | fe80aeb309dada01c302c379f8f8c6164676a15a | PASS |
| 指定 HEAD 匹配 | 完全一致 | PASS |
| 固定 Commit 信息 | docs(P01-04): qualify BGE-small pooling evidence | 已核实 |
| Commit 时间 | 2026-12-06T19:56:26Z | 已核实 |
| WP-05 文件 | 存在 | PASS |
| WP-05 Blob SHA | 60dc3ece67372972c1ba15f59eb981350c67924f | PASS |
| WP-05 文件大小 | 41,170 bytes | 已核实 |
| WP-05 行数 | 674 | 已核实 |
| 审查报告目标路径 | 固定 HEAD 中不存在 | 可新建 |

固定 HEAD 对应链接：
https://github.com/zoujunh/OA-Knowledge-Lab/commit/fe80aeb309dada01c302c379f8f8c6164676a15a

工作分支链接：
https://github.com/zoujunh/OA-Knowledge-Lab/tree/docs/p01-04-implementation-spec

本轮只在上述固定 HEAD 审查，不使用之后出现的其他 HEAD 替代本次对象。报告将在同一工作分支新增独立文件，不修改 WP-05 原文、冻结契约、数据集、决策或项目状态文件。

### 1.2 固定版本文件内容变化

固定 HEAD 的提交只修改 WP-05 文件，主要将 BGE-small 的 Pooling 描述从直接陈述 CLS 改为：

- CLS 是 BGE-v1.5 同系列参考路径；
- 该示例来自 large-zh-v1.5；
- 不得据此声称 small 已经在所选推理后端验证；
- small 的模型配置和实际推理后端仍须核验。

该修订符合证据分级原则，应保留。

---

## 2. 审查范围、资料与方法

### 2.1 从当前工作分支实际读取的项目文件

| 文件 | Blob SHA | 行数 | 读取结果 |
|---|---|---:|---|
| docs/design/P01_MODEL_RUNTIME_JCS_SPEC_V0.1.md | 60dc3ece67372972c1ba15f59eb981350c67924f | 674 | 完整读取 |
| docs/tasks/P01-04_IMPLEMENTATION_SPEC.md | e763ca24585c06482a571f45ba35d35c90913a4f | 243 | 完整读取 |
| docs/PROJECT_STATUS.md | e6f94203b2612814258b707832bc35f284f8bdaf | 95 | 完整读取 |
| docs/DECISIONS.md | a689fd0ca5b34085a0ce33b746b074293804ffe5 | 178 | 完整读取 |
| docs/design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md | bfa8df926049c0146d8f0604d67476902b39224f | 1,330 | 完整读取及相关表章节核对 |
| docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md | f42f5145b060c39a04414992c9c740335014b8e8 | 765 | 完整读取及权限/API-08 章节核对 |
| docs/research/OA_AI_R03_EMBEDDING_RESEARCH.md | a45af25b5aed99c7ff17d4653782fe80e323eeea | 94 | 完整读取 |
| docs/research/OA_AI_R05_VECTOR_STORAGE_RESEARCH.md | da65b047373d8c92fcd0a83e3f6a80090779a28f | 56 | 完整读取 |
| docs/research/OA_AI_R07_EXPERIMENT_DESIGN_RESEARCH.md | d61f1d4de8b5be7ad3e7bca9e773847a78140ca0 | 58 | 完整读取 |
| docs/research/OA_AI_R08_MVP_ARCHITECTURE_PROPOSAL.md | cf2f23b1c29a47013349811af7bc9395530d122a | 50 | 完整读取 |
| docs/design/P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.2-R1.md | bbafcf5e64c6c45d4ece727654c5b4642edc8db5 | 619 | 完整读取 |

### 2.2 冻结基线文件的读取方式

当前 P01-04 分支 Tree 中没有以下三个 P01-02 冻结文件：

- docs/acceptance/P01_02_OWNER_DECISIONS_V1.0.md
- docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md
- docs/design/P01_LOGICAL_DATA_MODEL_V0.2.7_PATCH.md

这不是假装已从当前分支读取。为完成兼容性审查，本轮另行从 P01-02 已冻结的不可变 Commit 0bc14643f50d946971715ecdc9349a59d7d65605 按精确路径读取：

| 文件 | 固定来源 Commit | Blob SHA |
|---|---|---|
| P01_02_OWNER_DECISIONS_V1.0.md | 0bc14643f50d946971715ecdc9349a59d7d65605 | 0801407e80b793c3394b5c99e178d227610afcbc |
| P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md | 0bc14643f50d946971715ecdc9349a59d7d65605 | adfdf96931238f8e0c4e924982dac55841eb90a4 |
| P01_LOGICAL_DATA_MODEL_V0.2.7_PATCH.md | 0bc14643f50d946971715ecdc9349a59d7d65605 | 02c42fc7a763d7c47b33d381ce0c52ec7aca252f |

因此，P01-02 基线不是本轮 P01-04 分支当前文件，而是单独引用并核验的冻结 Commit。该区分必须保留。

### 2.3 审查方法

1. 固定 GitHub HEAD、Tree、Blob SHA 和文件实际内容核验。
2. 对照 P01-04 任务书、项目状态、L-007 D-13/D-14/D-17 和 P01-02 L-009 冻结决议。
3. 对照物理数据模型的 ChunkRecord、ModelArtifact、EmbeddingRecord、SearchIndexGeneration。
4. 对照 API V0.3 的 CapabilityDecision、API-08、错误和权限边界。
5. 对照 WP-04 V0.2-R1 权限设计。
6. 查阅 RFC 8785、模型卡、模型配置、Ollama 官方 API/Tag 页面、FlagEmbedding 源码、Maven Central 和 Java JCS 上游源码。
7. 对模型身份、tokenizer、向量字节、归一化、JCS 输入解析、SHA-256 和模型切换进行静态一致性推演。
8. 不运行程序，不执行测试，不安装软件，不下载模型，不连接数据库。

---

## 3. 总体结论

**最终结论：REVISE REQUIRED。**

WP-05 V0.1 的总体技术方向是合理的，且大部分关键保护边界正确：模型仍为候选、Qwen3-Embedding-0.6B 没有被误写成已批准最终模型、BGE-M3 没有被扩大为必须实现 sparse/ColBERT、BGE-small Pooling 的证据边界得到修正、Ollama 禁止静默截断、向量模型空间隔离、模型替换重建索引、JCS 继承冻结 Manifest、SHA-256 使用原始字节、权限与数据外传门禁均有覆盖。

但仍有三项 P1 阻断 WP-05 验收：

1. ModelArtifact.digest 虽然声明绑定完整运行身份，却没有定义可复现的 ModelRuntimeIdentity 规范化字段集合和摘要算法。
2. ChunkRecord.token_count 要求绑定具体 Tokenizer，但物理模型只有一个 token_count 和 chunker_version，WP-05 没有明确这两个字段的绑定语义，也没有明确模型专属 token 计数的唯一存放位置。
3. Float32 向量归一化只给出 l2-f32-java-v1 名称，缺少运算精度、计算顺序、舍入、零值和最终字节编码前处理的规范性定义，不能保证跨实现稳定复现。

另外有三项 P2 和一项 P3，需要在规格修订或后续实施门禁中明确。

本结论不是否定整个方案，也不要求推翻 WP-05。建议只做下面列出的最小修订，不扩展系统架构、不改物理表结构、不新增 API、不批准模型。

---

## 4. P0/P1/P2/P3 问题清单

| 编号 | 等级 | 问题 | 结论 | 阻断 WP-05 验收 |
|---|---|---|---|---|
| WP05-P1-01 | P1 | ModelArtifact.digest 缺少确定性身份摘要 Profile | OPEN | 是 |
| WP05-P1-02 | P1 | ChunkRecord.token_count 与 Tokenizer 身份未形成可持久追溯映射 | OPEN | 是 |
| WP05-P1-03 | P1 | Float32 L2 Normalization 算法未精确定义 | OPEN | 是 |
| WP05-P2-01 | P2 | JCS Java 库前置严格解析防护尚未形成完整、可验收的输入门禁 | OPEN | 否；但阻断该库实际采用 |
| WP05-P2-02 | P2 | Python 跨语言 JCS 对照实现仍为可选，未达到三语言强制验证口径 | OPEN | 否；阻断跨语言验证完成声明 |
| WP05-P2-03 | P2 | 模型 Tag/Digest 和 BGE-small 可复现后端仍未达到部署级固定 | OPEN / 授权后核验 | 否；阻断实际模型启用 |
| WP05-P3-01 | P3 | JCS 候选库维护活跃度和上游构建插件偏旧 | OPEN | 否 |

### 4.1 WP05-P1-01｜ModelArtifact.digest 缺少确定性身份摘要 Profile

**等级：P1**

**证据位置：**
- WP-05 §6.1，约第 309–334 行。
- 物理数据模型 §42，约第 484–490 行。

**实际证据：**

WP-05 声明 digest 应绑定：
- provider/runtime version；
- 模型制品身份；
- quantization；
- tokenizer；
- dimension；
- query/document prefix；
- pooling；
- normalization。

但 §6.1 后续只提出“候选实现可使用 JCS 生成 ModelRuntimeIdentity 的摘要”，并明确其 schema 和字段尚待独立审查与负责人批准。

物理模型 ModelArtifact 的 digest 是唯一键，字段类型为 H。它不是普通备注字段。

当前没有明确：
- ModelRuntimeIdentity 的规范 schema/version；
- 参与摘要的字段完整清单；
- 每个字段的类型；
- 空字符串、null、缺失字段的语义；
- provider/runtime 版本的规范表达；
- weights_digest 缺失时的身份处理；
- digest 是否为 SHA-256(canonical UTF-8 bytes)；
- 摘要输入是否排除 digest 自身和 model_ref；
- 相同模型制品由不同 provider/runtime 加载时是否生成不同 digest。

**风险：**

不同实现者可能为同一模型配置生成不同 digest；也可能把运行时不同、Tokenizer 不同或量化不同的向量错误归到同一 ModelArtifact 身份。

由于 model_artifact.digest 是唯一键，embedding_record 又通过 model_ref 绑定该身份，身份摘要不确定将影响向量隔离、索引复现和模型替换。

**最小修复：**

增加一个独立的 ModelRuntimeIdentity Profile（例如 model-runtime-identity-jcs-v1，名称仅为建议），明确：
1. 固定字段集合及字段类型；
2. runtime/provider、模型仓库与 revision、完整模型制品 digest、量化、Tokenizer 身份、维度、query/document prefix、pooling、normalization；
3. null/空字符串/缺失字段规则；
4. canonicalization 与 SHA-256 计算规则；
5. digest 不得自引用，不包含 model_ref；
6. 任一身份字段变化必须创建新的 ModelArtifact；
7. ModelArtifact.digest 与 weights_digest 的区别。

该 Profile 是 ModelArtifact 自身身份摘要，不得冒充或改变 P01-02 五类冻结 Manifest schema。

**阻断结论：** 未修复前，不应宣称 ModelArtifact 身份可完全复现，不应进入模型向量持久化实施验收。

### 4.2 WP05-P1-02｜ChunkRecord.token_count 与 Tokenizer 身份未形成可追溯映射

**等级：P1**

**证据位置：**
- WP-05 §3.1、§3.4，约第 137–184 行。
- 物理数据模型 §41，约第 476–483 行。

**实际证据：**

WP-05 要求：
- 每个模型固定 tokenizer 名称、revision 和文件 digest；
- ChunkRecord.token_count 必须明确其所依据的 tokenizer 身份；
- 不同模型不得错误共用 token 计数；
- 各模型 token 计数可以记录在评测运行记录中；
- 不允许擅自修改核心 ChunkRecord DDL。

但冻结物理模型 ChunkRecord 只有：
- chunker_version；
- token_count；
- chunk_content_hash；
- 内容定位等字段。

没有 tokenizer_ref/tokenizer_digest 字段。

WP-05 没有明确说明：
- token_count 是 chunker 使用的 tokenizer 计数，还是最终 Embedding 模型 tokenizer 计数；
- tokenizer 身份是否编码在 chunker_version 中；
- 如果同一 Chunk 被 Qwen 和 BGE-M3 分别处理，ChunkRecord.token_count 采用哪个 tokenizer；
- 模型专属 token_count 的正式运行记录字段/引用位置是什么。

**风险：**

同一个 ChunkRecord 只有一个 token_count，但不同模型 tokenizer 的分词结果可能不同。若将 Qwen 的 token_count 用于 BGE-small 的输入长度判断，可能漏掉 512 token 上限；反之亦然。

这会影响超长输入保护、分块复现和模型对比公平性。

**最小修复：**

在不修改冻结 DDL 的前提下明确：

1. ChunkRecord.token_count 的唯一含义，例如“由 chunker_version 所绑定的分块 tokenizer 计算的 token 数”；
2. chunker_version 必须能够追溯到 tokenizer 名称、revision、文件 digest 和 tokenization 规则；
3. 该 token_count 不得作为所有 Embedding 模型的通用输入 token 数；
4. 每个 ModelArtifact 必须独立使用其 tokenizer 对实际 query/document 输入（包括 prefix、special tokens）重新计数；
5. 模型专属 token 计数写入版本化实验/运行记录，明确字段和关联键；不新增 ChunkRecord 列；
6. 若某模型 token 上限不满足，必须按获批 chunker 配置重新生成 Chunk，不能静默截断。

**阻断结论：** 未修复前，模型输入长度与 ChunkRecord 的数据含义不够确定，不能通过 WP-05。

### 4.3 WP05-P1-03｜Float32 L2 Normalization 算法未精确定义

**等级：P1**

**证据位置：**
- WP-05 §5.2，约第 259–285 行。
- WP-05 §6.1，约第 309–334 行。
- 物理数据模型 §43，约第 491–496 行。

**实际证据：**

WP-05 候选字段为：
- vector_format = float32-le-v1；
- normalization = l2-f32-java-v1；
- vector_bytes 为 Float32 二进制；
- vector_sha256 对最终 vector_bytes 原始字节计算；
- 字节长度必须等于 dimension × 4。

这些方向正确，但 l2-f32-java-v1 只是一个算法标识字符串，没有定义：
- 模型 HTTP 返回的 JSON number 以什么精度进入计算；
- 是否先转换成 IEEE-754 binary32 再计算范数；
- 范数累计使用 float32 还是 float64；
- 累加顺序；
- sqrt 实现；
- 除法精度和最终 cast 时机；
- 是否规范化负零；
- 是否允许再次归一化已经由模型后端归一化的向量；
- 最终序列化前的有限值、范数误差范围。

**风险：**

相同原始向量在不同实现路径下可能产生不同 Float32 bytes，继而得到不同 vector_sha256。若 Java 版本、后端或未来其他语言实现采用不同归一化顺序，会影响向量身份、重建验证和检索结果。

**最小修复：**

明确一个唯一、版本化的规范算法，包括：
1. 输入向量数值解析与拒绝条件；
2. Float32 转换时机；
3. L2 范数累计精度与固定顺序；
4. sqrt/除法及最终 Float32 舍入规则；
5. 负零与非有限值处理；
6. 是否服务端统一重新归一化；
7. 归一化完成后的 little-endian IEEE-754 binary32 编码；
8. dimension × 4 和 vector_sha256 的最终验证顺序。

建议用固定测试向量和预期十六进制字节验证，而不是只验证“范数接近 1”。

**阻断结论：** 未修复前，Float32 持久化字节契约不能视为完整。

---

### 4.4 WP05-P2-01｜JCS Java 库前置严格解析防护尚未形成完整门禁

**等级：P2**

**证据位置：**
- WP-05 §7.4，约第 420–468 行。
- 上游 Java 源码：JsonCanonicalizer.java。
- 上游固定 Commit：535ab0075405f6aafb96a4197f943838130666d3。
- 源码 Blob：ddd7b9c11e77a47ecfb9443055d9fee8439e99a8。

**独立源码核查结果：**

本轮实际读取了候选库上游源码，不只依赖 WP-05 的自述。

源码位置：

1. JsonCanonicalizer.java 第 43 行：

   byte[] 构造路径通过 new String(jsonData, "utf-8") 解码。

   Java String 构造器对 malformed input 使用替换行为，不能作为严格 UTF-8 拒绝策略。调用前必须使用配置为 REPORT 的严格 CharsetDecoder；随后应调用 String 构造路径，不能绕过预验证直接使用 byte[] 构造器。

2. JsonCanonicalizer.java 第 199–213 行：

   parseObject 使用 TreeMap，并通过 dict.put(name, parseElement()) != null 检查重复属性。

   若第一次同名属性值为 JSON null，第二次 put 返回的旧值仍为 null，重复属性检查可能漏报。这是真实源码问题，不是推测。

3. JsonCanonicalizer.java 第 248 行附近：

   JSON number 被解析为 Double。项目必须在进入 canonicalizer 前执行 schema 数值校验，并拒绝超出项目安全整数约束的数据。

4. JsonCanonicalizer.java 第 144 行附近：

   NUMBER_PATTERN 允许以 0 开头的多位整数形式；严格 JSON grammar 不允许非零数字前导零。必须由前置严格 JSON parser 拒绝非法数值词法，不能让自定义解析器将非法 JSON 归一化为合法数字。

5. JsonCanonicalizer.java 第 258–315 行附近：

   字符串解析器将 Unicode escape 解析为 Java char，但没有完整验证 surrogate pair。必须由前置 Unicode 校验拒绝未配对 surrogate。

6. JsonCanonicalizer.java 的 TreeMap<String, Object> 对象属性排序使用 Java String 自然顺序；Java String 比较基于 UTF-16 code unit，这与 RFC 8785 的属性排序方向一致。该点不属于本轮缺陷。

**是否可以通过前置严格 JSON 校验解决？**

可以。当前证据不足以要求立即更换 JCS 库。一个严格前置校验器可以防护上述问题，但必须满足：

- 严格 UTF-8 decoder；
- 严格 JSON grammar；
- 对象所有层级的 duplicate detection；
- 转义解码后相同属性名也必须判重；
- null-first duplicate 必须拒绝；
- surrogate pair 合法性检查；
- I-JSON/IEEE-754 与项目安全整数检查；
- schema 字段集合、null/缺失、数组排序键检查；
- 校验原始 JSON 输入，不得通过“先反序列化成 Map 再重新序列化”掩盖重复属性；
- 只有校验成功后，才把同一份已验证内容交给 canonicalizer。

**最小修复：**

WP-05 应明确前置 parser 的接口行为和失败门禁；具体库及版本可以按 D-17 在依赖审批时决定。增加以下拒绝测试：
- {"x":null,"x":1}
- {"x":1,"\u0078":2}
- {"n":01}
- malformed UTF-8
- unpaired high/low surrogate
- 嵌套对象重复 key

**结论：** 目前 JCS 库只能保持候选，不得直接作为生产唯一解析/规范化入口。该问题不单独阻断规格验收，但阻断该库实际采用。

### 4.5 WP05-P2-02｜Python 跨语言验证仍为可选

**等级：P2**

**证据位置：** WP-05 §8.3，约第 487–500 行。

WP-05 将 Java 17 和 Node.js 列入候选最小验证矩阵，但 Python 只写为“可作为第二独立参考实现”。

本任务要求核查 Java、Node.js、Python 字节级一致性。五类冻结 Manifest 的 hash 属于跨语言权威契约，不能只把 Python 留作可选。

**最小修复：**
- Java、Node.js、Python 三者都纳入必测矩阵；
- 分别固定 canonicalizer 仓库、版本和依赖；
- 对所有 RFC 与项目 Golden Vector 比较 canonical UTF-8 bytes、SHA-256 和 accept/reject；
- 不允许仅比较解析后的对象结构；
- 若 Python 作为生成参考，必须由另一语言独立复核 expected bytes/hash。

**结论：** 非阻断文档补充，但未完成前不得声明三语言一致性已验证。

### 4.6 WP05-P2-03｜模型 Tag/Digest 与 BGE-small 后端仍未达到部署级固定

**等级：P2**

**证据位置：**
- WP-05 §2.1–2.5；
- WP-05 §3.1；
- WP-05 §4.1；
- WP-05 §10.1；
- WP-05 §11。

**实际核验：**

- Qwen3-Embedding-0.6B：Ollama 目录存在明确的 qwen3-embedding:0.6b tag；页面显示 639 MB、32K context，展示的 digest 仅为短前缀 ac6da0dfba84。
- Qwen3-Embedding 的 latest 页面对应 4.7 GB、40K 的模型；不能把 qwen3-embedding:latest 当成 0.6B。
- BGE-M3：Ollama 目录存在 bge-m3:latest / bge-m3:567m，显示约 1.2 GB、8K context，页面同样只展示短 digest 前缀。
- BGE-small-zh-v1.5：本轮没有找到可核实的 Ollama 官方 tag；这不等于证明不能运行，但当前没有可固定的 Ollama 运行路线。
- 三个模型均未在项目目标环境下载或运行，完整运行时 digest 未实测。

**结论：**

WP-05 已正确把模型选型留给负责人，没有伪称已运行。该状态可以保留为候选规格，但在实际模型启用前必须补齐：
- 精确 tag；
- 完整制品 digest；
- 量化变体；
- Ollama 版本；
- 模型返回维度；
- tokenizer 与模型包身份；
- BGE-small 的可复现后端（若继续保留为实际比较对象）。

不得以模型卡或 Ollama 页面短 digest 前缀冻结运行身份。

### 4.7 WP05-P3-01｜JCS 候选库维护活跃度和构建插件偏旧

**等级：P3**

**证据位置：**
- WP-05 §7.4；
- 上游 Java JCS 仓库 POM；
- 上游 Commit 535ab0075405f6aafb96a4197f943838130666d3。

源码仓库最近可见提交时间为 2020-10-13，POM 中包含较旧 Maven 插件版本，例如 maven-compiler-plugin 3.8.0、maven-source-plugin 2.2.1、maven-javadoc-plugin 2.9.1、JaCoCo 0.8.5。

该情况说明维护活跃度较低，不能单凭此认定库不符合 RFC 8785 或存在可利用漏洞。

**建议：**
- 继续作为候选；
- 审查发布 JAR 与源码一致性、依赖树、SBOM、许可证和漏洞；
- 运行完整 RFC 与项目 Golden Vector；
- 不为该库单独升级 Spring Boot/JDK 或引入大型依赖；
- 若前置校验器和测试无法建立足够信心，再比较替代实现。

---

## 5. 逐项技术审查结果

### 5.1 WP05-01｜Embedding 模型选型

| 项目 | Qwen3-Embedding-0.6B | BGE-M3 | BGE-small-zh-v1.5 |
|---|---|---|---|
| 参数/规模 | 模型卡声明 0.6B；Ollama 0.6b tag 639 MB | Ollama 567m 标记，约 1.2 GB | BERT small |
| 输出维度 | 1024，支持 MRL 32–1024 | 1024 | 512 |
| 最大输入长度 | 32K | 8192 | 512 |
| Pooling | Last-token，左侧 padding | FlagEmbedding dense 路径受 sentence_pooling_method 配置影响；候选 CLS，后端须固定 | CLS 为同系列参考；small 后端仍须核验 |
| 归一化 | 官方示例 L2 | FlagEmbedding dense normalize 配置 | 官方同系列示例 L2 |
| Query Prefix | Instruct + Query 模板 | 无额外 instruction | 短 query 可评估中文指令 |
| Document Prefix | 无 | 无 | 无 |
| 许可证元数据 | Apache-2.0 | MIT | MIT |
| Ollama | 明确 0.6b tag | latest/567m | 未找到可核实官方 tag |
| 项目实际运行 | 未运行 | 未运行 | 未运行 |

判断：

1. Qwen3-Embedding-0.6B 作为 D-13 优先可行性评估候选，符合批准决策；没有被写成最终选型。
2. Qwen3 的 latest 与 0.6b 区分正确。Ollama 官方 Tag 页面中 latest 指向 4.7 GB 的 8B 模型，而 0.6b 是 639 MB、32K。
3. BGE-M3 具有 dense、sparse、ColBERT 多种能力，但 WP-05 只建议 MVP 验证 dense，符合 D-18 和冻结范围，没有强制引入 sparse/ColBERT。
4. BGE-M3 的 FlagEmbedding dense pooling 是可配置的，不能只凭模型名称假定所有后端都是 CLS。WP-05 将 CLS 作为候选并要求实际后端核验，表述可接受。
5. BGE-small 的 CLS 证据已正确降级为同系列参考；不能把 large-zh-v1.5 的示例当成 small 的实测。
6. 所有模型卡/模型目录参数都被标注为上游声明，未伪称项目实测。
7. 模型文件大小没有被当成 RAM/VRAM；资源和延迟均保留为未知/待实测。
8. 许可证元数据不等于完整法律审查，WP-05 要求后续核查模型、Tokenizer、量化制品、运行器和传递依赖许可证，方向正确。

**结论：总体 PASS；模型身份和归一化的 P1 问题另行阻断验收。**

### 5.2 WP05-02｜Tokenizer 与输入处理

通过项：
- 要求固定 tokenizer 名称、revision、文件 digest；
- 区分 query 与 document prefix；
- prefix 变化生成新 ModelArtifact；
- 将 prefix、special tokens 和实际 token 数纳入长度判断；
- 明确 Ollama truncate 默认 true，候选请求必须显式 truncate=false；
- 超长输入 fail closed；
- 不同模型独立检查 token 上限；
- 模型/tokenizer 改变后根据 chunker/config 身份重新构建相关 Chunk/Embedding。

问题：
- ChunkRecord.token_count 与 tokenizer 身份的持久化关联未定义，见 WP05-P1-02。

**结论：有实质设计，待 P1-02 修复。**

### 5.3 WP05-03｜Ollama 与 Java 集成

通过项：
- /api/embed 路径正确；
- input 支持单条字符串或文本数组；
- truncate=false 是有效参数；
- dimensions 为可选字段，不能假设模型全部支持；
- 响应包含 model、embeddings 和运行统计字段；
- 不把响应 model 字符串当成完整制品 digest；
- loopback 地址优先；
- 通过内部 EmbeddingClient 抽象；
- 复用现有 HTTP/Spring 依赖；
- 不升级 Spring Boot，不引入微服务、Redis、MQ、新向量数据库；
- 有界重试，确定性输入/维度错误不盲目重试；
- 模型服务故障不得阻止 OA 核心业务启动；
- 不新增 API 错误码，遵守 WP-03 V0.3。

待实施验证：
- 当前 POM、Spring Framework 版本与 HTTP 客户端尚未实核；
- Ollama 批量响应顺序需要 EMB-01 实测；
- 超时、模型未安装、加载失败和整批错误需真实故障注入；
- 不得因本轮审查提前安装或调用。

**结论：静态契约 PASS；运行时 Not Verified。**

### 5.4 WP05-04｜向量存储与数据一致性

对照物理数据模型：

- ModelArtifact：§42，model_ref、provider、model_name、digest、weights_digest、quantization、dimension、tokenizer、query_prefix、document_prefix、pooling、normalization。
- EmbeddingRecord：§43，model_ref、chunk_id、dimension、vector_format、normalization、vector_bytes、content_hash、vector_sha256。
- SearchIndexGeneration：§40，model_ref 可绑定索引代次。

WP-05 字段没有擅自增加数据库列，也没有改变表唯一键或外键。

通过项：
- Float32 binary32；
- little-endian；
- vector_bytes 长度 dimension × 4；
- vector_sha256 对最终字节计算；
- 不同 model_ref/维度/前缀/归一化身份不混用；
- L2 归一化后使用点积计算 cosine similarity；
- 同分使用稳定 Chunk ID 顺序；
- 不跨模型比较原始 score；
- 模型替换创建新的 ModelArtifact、EmbeddingRecord 和 SearchIndexGeneration；
- 不覆盖旧向量；
- 旧索引回滚必须重新满足当前权限、来源版本和有效性。

待修复：
- L2 归一化算法不够精确，见 WP05-P1-03。

说明：
- 物理 DDL 的 dimension × 4、有限值、vector_sha256 等仍需应用层验证；本轮没有要求修改冻结 DDL。
- Float32 容量公式 N × D × 4 bytes 正确，但它不等于数据库/Java 堆总内存。

**结论：数据结构兼容；归一化规范未完成。**

### 5.5 WP05-05｜ModelArtifact 与模型替换

通过项：
- 字段语义覆盖完整；
- digest 与 weights_digest 区分；
- 模型、Tokenizer、前缀、Pooling、Normalization、维度、量化变化产生新身份；
- 新模型重建 Embedding；
- 新 SearchIndexGeneration 与 model_ref 绑定；
- 使用冻结 CAS/发布边界；
- 不因回滚绕过来源撤回和权限撤销。

问题：
- digest 缺少确定性 ModelRuntimeIdentity Profile，见 WP05-P1-01。

**结论：模型替换架构正确，身份摘要需补齐。**

### 5.6 WP05-06｜JCS 与 SHA-256

**冻结兼容性判断：**

WP-05 §7.2 与 P01-02 V0.2.7 的五类对象职责一致：

| 对象 | 冻结 schema | WP-05 处理 | 结论 |
|---|---|---|---|
| SourceMappingManifest | source-mapping-manifest-jcs-v3 | 保留八个数组，空数组必须出现 | 一致 |
| TopicMappingManifest | topic-mapping-manifest-jcs-v1 | mapping_id UTF-8 无符号字节排序 | 一致 |
| BuildSourceSnapshot | build-source-snapshot-jcs-v3 | 保留 topic_mapping_snapshot、source_mapping_snapshots、sources | 一致 |
| ClaimInventory | claim-inventory-jcs-v1 | 沿用字段、数组排序和 Attestation 边界 | 一致 |
| AmendmentScope | amendment-scope-manifest-jcs-v2 | 沿用字段、排序和 review event 解耦 | 一致 |

WP-05 没有擅自更改冻结 Manifest 字段、数组归属、Hash 依赖或版本号。

RFC 8785 规则判断：
- 对象属性递归排序；
- 属性名按 UTF-16 code unit；
- 数组内对象属性照常排序，但数组元素顺序不由 JCS 改变；
- 不做 NFC/NFD；
- UTF-8 无 BOM；
- 无尾随换行；
- JSON 数字按 ECMAScript/IEEE-754 规则；
- duplicate property names 必须拒绝；
- SHA-256 输入为 JCS 输出原始 UTF-8 bytes；
- 项目安全整数不超过 2^53−1。

这些规则正确，未发现与冻结契约的冲突。

Java JCS 候选库：
- 坐标：io.github.erdtman:java-json-canonicalization:1.1；
- Maven Central 声明 Apache-2.0；
- 上游 README 声明 RFC 8785；
- RFC 8785 Appendix G 将该项目列为 Java 实现；
- 本轮已读取固定上游源码，而非只阅读 README；
- duplicate-null、UTF-8 replacement、Double 解析和非法数值词法风险已识别。

WP-05 已提出严格前置解析器的防护方向，因此目前没有足够依据要求立即换库。但该库不能直接成为唯一 JSON parser/canonicalizer 入口。

**结论：冻结规则 PASS；库候选只能在严格预验证、完整 Golden Vector 通过后采用。**

### 5.7 WP05-07｜Golden Vector 与跨语言验证

通过项：
- RFC 标准向量；
- UTF-16 非 ASCII 排序；
- Unicode 和补充平面字符；
- 浮点数和 -0；
- duplicate key；
- null 与缺失；
- malformed UTF-8；
- unpaired surrogate；
- 五类 Manifest；
- SHA-256；
- Hash dependency chain；
- canonical bytes 字节级比较；
- accept/reject 一致性；
- 测试状态全部 Not Run，没有伪称通过。

待补：
- Python 当前是可选实现，应改为必测；
- JCS-NEG-03 增加非法 JSON 数字词法（如 01）；
- 明确嵌套 duplicate key 和 null-first duplicate 的拒绝预期；
- Golden Vector 正式文件及 expected hash 仍待后续生成和独立复核，当前不得伪造。

**结论：测试设计总体充分，但三语言要求和少量负例需补齐。**

---

## 6. 与 WP-03 API V0.3、WP-04 权限设计兼容性

### 6.1 WP-03 API V0.3

已核对 API 矩阵 V0.3：
- CapabilityDecision 是派生只读判定；
- 权威来源为 AccessScopeBinding、PolicyBinding、PolicyVersion、PolicyDefinition、服务端 Principal/PrincipalMappingDomain；
- API-08 需要 lab:search:execute；
- 每个实际返回正文候选还必须有 lab:document:read-content；
- API-04/05/06/07 对完整来源集合要求正文读取权；
- API-08 在检索前执行有效时点、生命周期、撤回/替代、来源权限和代次过滤；
- API 错误沿用现有 API V0.3 语义。

WP-05 没有增加 API 路径、请求字段、Capability 名称或角色映射；没有把 Embedding 模型调用变成绕过 API-08 权限门禁的通道。

建议实施时明确：内部 EmbeddingClient 不对客户端暴露任意 model_ref/prefix/provider 选择；所有文档 Embedding 构建仍须处于 API-04 完整来源权限保护下；检索结果在 API-08 返回前继续执行当前权限和来源有效性复核。

**结论：未发现 API 契约冲突。**

### 6.2 WP-04 V0.2-R1

WP-04 规格已由项目状态记录为通过第二轮独立复审并经负责人验收关闭（2026-12-07）。

本轮读取了 WP-04 V0.2-R1 文件，确认其仍强调：
- capability 与资源正文权限分离；
- admin 不自动获得正文读取权；
- 默认拒绝；
- Wiki 来源权限交集；
- 撤销/失效后旧索引不得返回；
- 未决角色映射不得擅自授予。

WP-05 的模型与向量存储方案没有扩大权限，也没有通过模型缓存或旧 SearchIndexGeneration 规避权限检查。

**结论：未发现 WP-04 权限设计冲突。**

---

## 7. D-13、D-14、D-17 和项目授权边界

### 7.1 D-13

Qwen3-Embedding-0.6B 只是优先轻量可行性评估候选，不是最终模型批准。

WP-05 保留 BGE-M3 和 BGE-small 对照/备选，符合 D-13。

### 7.2 D-14

先完成检索层实验；生成模型和付费生成 API 不得提前启用。

WP-05 未将外部生成 API 作为默认退路，明确外部 Embedding API 也需单独审批，符合 D-14。

### 7.3 D-17

精确依赖版本、Maven Wrapper、依赖树和 SBOM 留待后续核验；不得擅改系统全局环境。

WP-05 未擅自锁定或升级 Spring Boot、JDK、HTTP 客户端，符合 D-17。

### 7.4 本轮未执行的操作

本轮没有：
- 修改 P01-02 冻结契约；
- 修改 P01-03 V0.3-R2 数据集、Gold、Manifest；
- 修改正式 OA 九张核心表；
- 新增 API；
- 批准模型或 JCS 库；
- 安装 Ollama；
- 下载模型；
- 发起模型推理；
- 发起外部或付费 API；
- 连接或修改数据库；
- 启动 P02 业务开发；
- 修改 PROJECT_STATUS.md 或 DECISIONS.md。

---

## 8. 可以保留的内容

以下内容不建议重新设计：

1. D-13 候选模型优先级和未批准状态。
2. Qwen latest 与 0.6b 的区分。
3. BGE-M3 只在 MVP 验证 dense，不自动引入 sparse/ColBERT。
4. BGE-small Pooling 证据边界。
5. 模型 tokenizer、prefix、pooling、normalization 进入模型身份。
6. 禁止 Ollama 静默截断，显式 truncate=false。
7. Java EmbeddingClient 抽象和 Ollama HTTP 适配器。
8. 不升级 Spring Boot、不增加 Redis/MQ/微服务/向量数据库。
9. Float32 BLOB、小端字节、dimension × 4、vector_sha256 的总体方向。
10. 不同模型空间隔离，模型替换重建 Embedding 和 SearchIndexGeneration。
11. 旧索引回滚仍受当前权限、来源版本和有效性约束。
12. JCS 对象属性 UTF-16 排序、数组排序由冻结 schema 决定。
13. 五类 Manifest schema 与 SHA-256 继承冻结规则。
14. Java JCS 候选库加严格前置校验，而不是直接信任库自身解析器。
15. Golden Vector 与跨语言字节级比较设计。
16. 资源、费用、许可证和实测/理论值区分。
17. 未安装、未运行、Not Run 的状态记录。

---

## 9. 最小修订清单

| 编号 | 修订对象 | 必须补充 |
|---|---|---|
| WP05-P1-01 | §6.1 | ModelRuntimeIdentity 的精确 JCS Profile 和 digest 计算规则 |
| WP05-P1-02 | §3.1、§3.4 | ChunkRecord.token_count 唯一语义、chunker_version 与 tokenizer 的追溯关系、模型专属 token_count 存放位置 |
| WP05-P1-03 | §5.2 | Float32 L2 normalization 精确算法、精度、舍入、负零和最终字节规则 |
| WP05-P2-01 | §7.4、§8.2 | 严格 JSON/UTF-8 前置校验接口、非法数字词法、surrogate 和嵌套 duplicate 测试 |
| WP05-P2-02 | §8.3 | Python 变为必测，并固定实现仓库/版本 |
| WP05-P2-03 | §2、§4、§11 | 明确 Tag/Digest 是授权后部署门禁；BGE-small 后端无证据时仅保留研究候选 |
| WP05-P3-01 | §7.4 | 保留 JCS 库维护活跃度/旧插件风险说明，后续做 SBOM/依赖审查 |

修订原则：
- 只修改 WP-05 候选规格；
- 不改 P01-02 冻结契约；
- 不改 WP-02 DDL；
- 不新增 API；
- 不修改 WP-03 权限矩阵；
- 不批准模型、依赖或安装；
- 不扩大 P02 范围。

---

## 10. 运行时、数据库和测试未验证事项

以下全部为 Not Verified / Not Run：

| 项目 | 状态 |
|---|---|
| Ollama 安装和版本 | Not Run |
| 三个模型下载 | Not Run |
| 完整模型 digest 获取 | Not Run |
| 模型实际输出维度 | Not Run |
| 模型 Pooling/Normalization 后端行为 | Not Run |
| Tokenizer 实际 tokenization | Not Run |
| Qwen MRL dimensions 参数 | Not Run |
| Ollama batch 返回顺序 | Not Run |
| truncate=false 超长错误 | Not Run |
| Java EmbeddingClient 构建 | Not Run |
| Float32 字节往返与 vector_sha256 | Not Run |
| MySQL BLOB 持久化 | Not Run |
| ModelArtifact/EmbeddingRecord 写入 | Not Run |
| SearchIndexGeneration 模型切换 | Not Run |
| RFC 8785 Golden Vector 执行 | Not Run |
| Java/Node/Python 字节级一致性 | Not Run |
| JCS strict parser 负例 | Not Run |
| 实际性能、CPU/RAM/GPU/VRAM | Not Verified |
| 外部 API 成本/数据传输 | Not Run |
| SBOM/漏洞扫描/完整许可证审查 | Not Run |

本轮不声称任何程序、模型、数据库或测试通过。

---

## 11. 参考资料与外部证据

### 11.1 RFC 与 JCS

1. RFC 8785 — JSON Canonicalization Scheme（2020-06，Informational）：
   https://www.rfc-editor.org/rfc/rfc8785.html
2. RFC 8785 对对象属性 UTF-16 code unit 排序、数组元素不重排、重复属性和 IEEE-754/I-JSON 的要求：
   https://www.rfc-editor.org/rfc/rfc8785.html#section-3.2.3
3. Java JCS 上游仓库：
   https://github.com/erdtman/java-json-canonicalization
4. 本轮审查的固定上游 Commit：
   https://github.com/erdtman/java-json-canonicalization/commit/535ab0075405f6aafb96a4197f943838130666d3
5. JsonCanonicalizer.java：
   https://github.com/erdtman/java-json-canonicalization/blob/535ab0075405f6aafb96a4197f943838130666d3/src/main/java/org/erdtman/jcs/JsonCanonicalizer.java
6. POM：
   https://github.com/erdtman/java-json-canonicalization/blob/535ab0075405f6aafb96a4197f943838130666d3/pom.xml
7. Maven Central：
   https://central.sonatype.com/artifact/io.github.erdtman/java-json-canonicalization

### 11.2 模型官方资料

1. Qwen3-Embedding-0.6B 模型卡：
   https://huggingface.co/Qwen/Qwen3-Embedding-0.6B
2. Qwen3-Embedding-0.6B config：
   https://huggingface.co/Qwen/Qwen3-Embedding-0.6B/blob/main/config.json
3. Qwen3 Embedding 官方仓库：
   https://github.com/QwenLM/Qwen3-Embedding
4. Qwen3-Embedding Ollama tags：
   https://ollama.com/library/qwen3-embedding/tags
5. BGE-M3 模型卡：
   https://huggingface.co/BAAI/bge-m3
6. BGE-M3 config：
   https://huggingface.co/BAAI/bge-m3/blob/main/config.json
7. BGE-M3 Ollama tags：
   https://ollama.com/library/bge-m3/tags
8. BGE-small-zh-v1.5 模型卡：
   https://huggingface.co/BAAI/bge-small-zh-v1.5
9. BGE-small-zh-v1.5 config：
   https://huggingface.co/BAAI/bge-small-zh-v1.5/blob/main/config.json
10. FlagEmbedding BGE-M3 modeling source：
    https://github.com/FlagOpen/FlagEmbedding/blob/master/research/BGE_M3/modeling.py

### 11.3 Ollama 官方资料

1. Embed API：
   https://docs.ollama.com/api/embed
2. 官方 OpenAPI schema：
   https://github.com/ollama/ollama/blob/main/docs/openapi.yaml
3. Windows 文档：
   https://docs.ollama.com/windows

### 11.4 项目内部资料

- P01-02 V0.2.7 固定 Commit：
  https://github.com/zoujunh/OA-Knowledge-Lab/commit/0bc14643f50d946971715ecdc9349a59d7d65605
- P01-04 当前固定审查 Commit：
  https://github.com/zoujunh/OA-Knowledge-Lab/commit/fe80aeb309dada01c302c379f8f8c6164676a15a

---

## 12. WP-05 验收建议

### 12.1 当前是否通过

**不通过，REVISE REQUIRED。**

阻断理由仅为三项 P1：
- ModelArtifact.digest 不可确定性复现；
- ChunkRecord.token_count 与 Tokenizer 身份未形成持久化语义闭环；
- Float32 L2 Normalization 字节算法不够精确。

### 12.2 下一步最小工作

1. 由 WP-05 编写者仅针对三项 P1 修订规格。
2. 同时补齐 P2-01 的 JCS 严格前置校验与负例要求。
3. 将 Python 纳入必测跨语言矩阵。
4. 保留模型 Tag/Digest、BGE-small 后端为实际运行授权后的核验事项。
5. 提交新候选版本供 03 独立复审。

不建议重新开展一轮模型选型大调研，不建议修改 P01-02 冻结契约，不建议更换整个向量存储架构，也不建议在当前阶段批准任何模型下载或安装。

### 12.3 最终授权边界

本报告只代表 WP-05 V0.1 独立技术审查。

不代表：
- 负责人已批准模型选型；
- 负责人已批准 Ollama；
- 负责人已批准 JCS Java 库；
- 依赖版本已冻结；
- 已授权安装、下载、推理；
- 已授权数据库连接、DDL/DML；
- 已授权外部/付费 API；
- 已授权 P02 业务开发；
- 已完成运行时或测试验收。

最终决策权属于项目负责人。

---

## 13. 审查执行记录

| 项目 | 状态 |
|---|---|
| 仓库、分支、HEAD 核验 | 完成 |
| WP-05 固定 Blob 读取 | 完成 |
| P01-04 任务书/状态/决策读取 | 完成 |
| P01-02 三份冻结基线精确 Commit 读取 | 完成 |
| 物理 DDL 对照 | 完成 |
| API V0.3 对照 | 完成 |
| WP-04 权限设计对照 | 完成 |
| R03/R05/R07/R08 研究资料读取 | 完成 |
| RFC 8785 查阅 | 完成 |
| 三个模型官方资料核查 | 完成 |
| Ollama API/Tag 核查 | 完成 |
| Java JCS 上游源码读取 | 完成 |
| Maven POM/许可证核查 | 完成 |
| 程序测试 | 未执行 |
| 数据库操作 | 未执行 |
| 模型安装/下载/推理 | 未执行 |
| 外部/付费 API | 未调用 |
| P02 开发 | 未启动 |
| 冻结文件/数据集/Gold 修改 | 未执行 |

**审查固定 HEAD：** fe80aeb309dada01c302c379f8f8c6164676a15a  
**WP-05 Blob SHA：** 60dc3ece67372972c1ba15f59eb981350c67924f  
**审查结论：** REVISE REQUIRED  
**P0/P1/P2/P3：** 0 / 3 / 3 / 1

---

**报告结束。**
