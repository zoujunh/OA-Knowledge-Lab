# P01-04 / WP-05 V0.2｜Codex Plus 第二轮独立技术审查

[Codex Plus／独立技术审查] [P01-04／WP-05] [de39971bb0a5b4d1374b6c145c5b9458fbccb7a8]

**结论：REVISE REQUIRED。** F32-01～03 的字节和摘要 3/3 独立复算一致，负责人提供的舍入临界向量也成立。阻断项是身份 Profile 尚不能表达后端预归一化与有效输入变换，模型专属计数和证据持久化仍存在追溯断点，舍入临界向量与三语言输入路径还未成为补丁的验收契约。

## 1. 固定对象、证据与边界

| 对象 | 核验身份 |
|---|---|
| 仓库、分支与 PR | `zoujunh/OA-Knowledge-Lab` · `docs/wp05-v02-revision` · [PR #4](https://github.com/zoujunh/OA-Knowledge-Lab/pull/4)，Open / Draft |
| 固定审查对象 | [V0.2 定向修订补丁](https://github.com/zoujunh/OA-Knowledge-Lab/blob/de39971bb0a5b4d1374b6c145c5b9458fbccb7a8/docs/reviews/WP-05_V0.2_REVISION_PATCH.md)，Commit `de39971bb0a5b4d1374b6c145c5b9458fbccb7a8`，Blob `b18a37aefebb7726f03ae1215a50f0eba7d90f50` |
| PR 工作分支交付前 HEAD | `cb7e46d45f023bdbc4aff3216e80187e9f97bce2`；固定对象之后仅新增审查任务书，Blob `a3343beb94929a622a03ab6200c981f7916bbd80` |
| 补充证据 | [负责人补充评论](https://github.com/zoujunh/OA-Knowledge-Lab/pull/4#issuecomment-7475224062) 的原始十进制临界向量与后端预归一化 Profile 两项。#3 仅为评论的比较来源 |
| 冻结 P01-02 | `0bc14643f50d946971715ecdc9349a59d7d65605`。技术、逻辑、API、验收、追踪、修订清单、交付七份固定文件 Blob 已按任务书核对 |
| 其余仓库资料 | 原始 V0.1、第一轮独立审查、WP-02 物理规格、WP-03 V0.3、协作规则、项目状态、任务书、决策及 R03/R05/R07/R08。读取实际 Git 对象 |
| 差异 | PR 基线 `2dd6282250f01177a749f99eab8afcd2c6416868` 到固定对象仅新增修订补丁；固定对象到工作分支 HEAD 仅新增任务书。未见冻结契约、数据集、DDL 或 API 变动 |
| 日期 | 2026-12-07（Asia/Shanghai） |

证据等级：A 为固定仓库契约、代码/规格或 PR 证据，B 为公开上游规范、文档和制品元数据，C 为本轮独立离线算术复算。C 限于文中的确定性输入；模型、Java/Node/Python 集成和库行为均未以运行测试验证。

## 2. 第一轮问题逐项状态

| 问题 | 结果 | 主要证据 |
|---|---|---|
| P1-01 ModelRuntimeIdentity | PARTIALLY CLOSED | A，补丁 §1 L26–108、§3.4 L197–199；WP-02 表 42 L484–489；负责人补证第 2 项 |
| P1-02 Chunk Tokenizer 与专属计数 | PARTIALLY CLOSED | A，补丁 §2 L110–164；WP-02 表 41/42/48/49；WP-03 API-11/12 |
| P1-03 Float32 L2 | PARTIALLY CLOSED | A/B/C，补丁 §3 L166–211、负责人补证第 1 项、下文 4 |
| P2-01 StrictJsonPrevalidator | PARTIALLY CLOSED | A/B，补丁 §4 L213–244、RFC 8785 §3.1、RFC 7493 §2，Jackson API 文档 |
| P2-02 三语言一致性 | CLOSED（规格要求） | A/B，补丁 §5 L246–269；三语言集成仍为 Not Run。新增数值路径由 P1-03 补齐 |
| P2-03 模型部署门禁 | CLOSED（规格要求） | A/B，补丁 §6 L271–279，L-007 D-13/D-14，官方 Tag 与模型卡。部署证据仍待授权 |
| P3-01 维护与依赖风险 | CLOSED（风险已登记） | A/B，补丁 §7 L281–287，Maven Central、上游提交与 Registry；D-17 仍是锁定门槛 |

OPEN 表示整项缺少可用的修订，本轮无此类。PARTIALLY CLOSED 项仍须处理，不能用于最终批准或启动实施。

## 3. 具体发现与最小修订

### P1-01 · Profile 闭合字段、持久化和 DDL 投影

补丁 §1 将 digest 定义为完整 JCS 前像的 SHA-256，并区分实际制品 artifact_digest、可缺的 weights_digest 和运行身份 ModelArtifact.digest。digest、model_ref 与寻址路径不进入前像，无自引用。null 限 weights_digest/quantization，空串仅用于无前缀，未知量化不得生成可用身份。这部分可保留。

**阻断。** §3.4 强制记录后端预归一化，§1.2 同时拒绝额外字段。现有 normalization 已固定为 Lab 侧 `l2-f32-java-v2`，它不表明后端输出是否先做 L2，或采用何算法。运行器版本、模型 revision 或 artifact_digest 也无法唯一承诺有效运行选项；在补丁当前字段约束下，两套行为不同的后端配置可能形成完全相同的合法前像。Ollama 官方公开文档说明 `/api/embed` 返回 L2-normalized 向量，这是上游行为说明，不能证明项目锁定的运行器/制品/配置已实测。[Ollama Embeddings](https://docs.ollama.com/capabilities/embeddings)

最小修订是在 §1.2 闭合字段表及示例加入必填的后端输出处理身份，例如 `backend_normalization` 的 `none`、`l2` 模式及对应规范算法/版本字段或确定性标识。未知或声明与有效运行参数不符时保持禁用。§1.3 明确其仅在不可变前像，参与 digest，DDL normalization 继续映射 Lab 算法。若已给旧 Profile 发布可用标识，须另版 Profile，旧前像/摘要保留，新身份建立新 model_ref，并按既有重建门禁处理；若候选从未启用，可先在冻结前定稿。不要默默把旧对象按新字段重算。§3.4 保持 Lab 对收到的输出始终规范化一次。预归一化不是可忽略属性，独立复算中 `[11,37]` 的首次 LE 为 `9fe7913ea362753f`，以其 binary32 结果再次归一化变为 `9fe7913ea462753f`。

**物理追溯。** WP-02 §3.1/表 42 的 provider、model_name、tokenizer 是 N（VARCHAR(191)），quantization、pooling、normalization 是 S（ASCII VARCHAR(64)），两个前缀是 M（MEDIUMTEXT）。补丁 §1.2–1.3 的非空字符串与不确定 tokenizer 显示表达并不保证可无损写入，model_repository + @ + revision 也可超长。固定投影编码与长度/字符界限，在制品登记前校验，不截断、改大小写或用显示值反推身份。应明确 artifact_digest 对哪份不可变运行制品或受控清单的哪些 bytes 求 hash，多文件制品须校验可重现清单及成员，给 tokenizer files_sha256 定义相应的确定性聚合与留存。证据前像以写稳、读回验 hash 后才允许登记或启用外键使用；寻址基址、权限、保留和恢复由 WP-06 明确，缺失 fail closed。无须增加数据库列。证据 A，补丁 L32–57、85–108，WP-02 L132–149、484–489、WP-03 API-11 L473–485。

### P1-02 · 计数分层成立，真实输入及证据关联未闭合

L114–122 为 ChunkRecord.token_count 规定了可实现的唯一语义，chunker_version 绑定不可变 tokenizer/分块 Profile，计数仅用 Chunk 内容、不加 special token、不截断。WP-02 表 41 可以容纳，保留 §2.4 重分块与仅换模型 tokenizer 的两条重建规则。

L126–155 要求计入 Prefix、模板和真实 special tokens，方向正确。可是 tokenizer 子对象只注明 name/revision/files_sha256，未把影响实际 Token IDs 的 tokenizer 实现版本、模板内容身份、special-token 注入阶段及请求有效选项绑定到不可变有效配置。最终输入 UTF-8 hash 能指认证据文本，不能证明后端添加了哪些非文本 Token 或是否执行了与本地 tokenizer 一致的包装。应绑定已核验的编码器版本、配置/模板内容摘要和 special-token 规则；明确 hash 是最终文本 bytes，额外用可验证的最终 token 序列摘要或后端等价证据证明真实输入。若后端不能确认，则该路径不可声称精确计数，也不得进入要求可复现的实验。Ollama 文档的 truncate 默认值为 true，获授权后的实际请求必须显式 false 并核对边界。批量的总体计数不能替代逐输入记录。[Ollama Embed API](https://docs.ollama.com/api/embed)

表 48 有 run_id/model_ref/config_version_id/config_hash，且 model_ref nullable，没有 artifact_ref。按 run_id 目录保存 sidecar 可以复用物理设计，但同一 QueryInputReference 可被多次执行，同一个 chunk 可有不同尝试或不同生成上下文，现有行没有执行/尝试身份。§2.3 应明确 `document_chunk` 对应非空 chunk_id 和空 query ref，`query` 反之，并将行唯一可追溯到 run 内的稳定执行身份，查询用已有 query_run_id 或受控执行引用。若每个 Run 保证同一模型，清单 model_ref 足够，须核对行 digest 与它一致，不得用 FK 可空推定绑定。定义确定性可审计的根目录和查找、manifest/sidecar 互验、完成后不可覆盖、故障恢复、访问记录、备份保留、缺失/损坏拒绝，并在 WP-06 把这些作为启用或宣称可复现的前置。证据 A，补丁 L124–164，WP-02 L476–504、529–543，WP-03 L473–501、§3.1，R03 §5/6、R07 §8。

### P1-03 · 算法大体确定，验收需封住两次舍入和维度路径

补丁 §3.2 已明确保留数字词法并直接舍入至 binary32。§3.3 固定 binary32 精确提升、从 +0.0 顺序按 binary64 乘加、正确舍入 sqrt、binary64 除法、最终 binary32、-0 归一至 +0、小端与 SHA-256。binary64 除法再转 binary32 是该规范有意指定的步骤，本轮发现的 double-rounding 是**输入解析**提前转 binary64。向量与原表均相符。补丁尚未包含能证伪两条解析路径的输入词法及语言适配器要求。若先经默认 JSON 解析，事后构造十进制对象将无法恢复已丢失的位。

最小修订：在 §3.2 写明只使用原始且严格合法的 JSON 数字 token；Java 可在严格 token 校验后用 JDK 17 `Float.parseFloat(token)`，或经独立向量验证的 `new BigDecimal(token).floatValue()`，禁止先调用 doubleValue。直接转换后检查有限性。保留/消除输入负零的规则要显式，最终输出统一 +0。Node 用保持原始 token 的 lexer 与 BigInt 有理数直接 RN-even，不能用普通 Number 或 JSON.parse 后的 Number 再 Math.fround。当值已是规范要求的 binary64 **除法结果**时才可 Math.fround。Python 可用 parse_int/parse_float 钩子保留原始词法，再以 Fraction/整数或等价算法直接 RN-even，禁止 `float(Decimal(token))` 再 pack binary32 作为输入解析。三语言按 Java 17 的正确舍入 sqrt 契约比较最终 bytes；锁定具体 Node/Python/宿主对照环境及 sqrt 行为。JCS 使用 RFC 8785 的 binary64 数字语义，Embedding 数字输入不能先过 JCS 再做 binary32。将第 4 节临界向量加到 §3.5，比较输入位型、中间或最终小端 bytes 和 hash。[JDK Float](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Float.html#valueOf(java.lang.String)) · [JDK Math.sqrt](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Math.html#sqrt(double)) · [ECMAScript Math.sqrt](https://tc39.es/ecma262/multipage/numbers-and-dates.html#sec-math.sqrt)

补齐零/不匹配维度、非数值及字节上限断言。应先核对 profile/config/实际长度，再用无溢出的宽类型计算 dimension × 4，按 Java 数组、应用响应上限和 WP-02 BLOB/packet 约束在分配前拒绝。DDL 的安全整数上限不代表可分配。显式说明允许单分量下溢为零及次正规数，全部为零后拒绝，近上界按正确舍入是否为 Infinity 拒绝。待发布须重新验证同 model_ref、dim、normalization、format 与 bytes hash；新算法与 V0.1 的候选 v1 分开，不混用旧向量。证据 A/C，补丁 L170–211，WP-02 表 43 L491–497、R05。

### P2-01 · 预校验应有完整字符/数值门禁和不可变输入边界

补丁 §4 已覆盖严格 UTF-8/BOM、JSON grammar、所有层级按解码名判重（含 null-first、escaped duplicate）、未配对代理、schema、各 Manifest 数组顺序与唯一性以及失败不产出摘要。Jackson 的 `StreamReadFeature.STRICT_DUPLICATE_DETECTION` 对应 streaming parser 的重复字段检查，默认不启用；它不能替代 UTF-8、I-JSON、schema、数值或数组校验。运行前按 D-17 固定版及配置：显式开启、闭合非标准 JSON 扩展、严格消费一份根直到 EOF、禁止绕过/不完全扫描，约束字节数、深度和词法长度。不同解析器的默认限制不能成为彼此冲突的批准协议。[Jackson 官方 API](https://fasterxml.github.io/jackson-core/javadoc/2.14/com/fasterxml/jackson/core/StreamReadFeature.html)

L225–226 只点名 surrogate，I-JSON §2.1 还排除 Unicode noncharacter（包括转义后解码的名称和值）。L226 的“可表达为 binary64”应明确为按 RFC 8785 的有限 binary64 数字语义，无须每个十进制实数都精确可表示。项目 integer 字段须对**原始词法的精确数学值**判断整性与范围再求值，不能先舍入，否则例如 `9007199254740991.1` 可能被当作安全整数。定义溢出、精度/下溢以及 schema 拒绝的统一失败分类。ValidatedJson 应持有不可变复制的原始字节/唯一解码结果与已验证 Profile 绑定；同一份输入才可交给只收 String 的 Java canonicalizer。Node/Python 可在严格扫描通过后按计划将同一输入映射成对象给其 canonicalizer。禁止从不受保护的原数组再读或先把未验证的对象/Map 重序列化来掩盖差异。添加嵌套重复、noncharacter、精确整数边界与被动输入变化等向量。证据 A/B，补丁 L215–244、第一轮 §4.4。[RFC 8785](https://www.rfc-editor.org/rfc/rfc8785.html#section-3.1) · [RFC 7493](https://www.rfc-editor.org/rfc/rfc7493.html#section-2.1)

### P2-02、P2-03、P3-01 · 已形成要求，部署和运行仍受前置条件约束

- **三语言。** §5 不再把 Python 当作可选。统一比较 Accept/Reject、错误类别、UTF-8 bytes 与 SHA-256，覆盖 RFC Appendix B、五类 Manifest、身份 Profile 与负例。Java 候选 Maven 坐标 1.1、Node npm 5.1.0 及 Apache-2.0 元数据、固定 Python Commit 下的实现说明均可核对。Python 对照实现接收 Python 对象，默认 json.loads 不可用于严格判重，应先使用解码后的键顺序检测，保留数值词法并拒绝非标准常量。Node 如使用对象输入，同样独立做原始输入校验。验收时用一套固定原始 fixture、同一失败类别字典并分开 JCS 与 F32 套件。Node/Python 仅对照，全部 Not Run。[Maven Central](https://central.sonatype.com/artifact/io.github.erdtman/java-json-canonicalization) · [npm 元数据](https://www.npmjs.com/package/canonicalize?activeTab=versions) · [Python 固定 Commit README](https://raw.githubusercontent.com/cyberphone/json-canonicalization/32a48195b9b20fe67b1795e39e4509f14d860b45/python3/README.md)
- **部署。** 公开目录可核对 `qwen3-embedding:0.6b` 与 `bge-m3:567m`，明确 tag 仅限定候选，不能防止同名 tag 后来漂移。实际部署启用前记录锁定运行器、不可变 model revision、完整制品 digest、tokenizer 与量化，加载前校验身份，不接受目录短前缀或从 latest 推断。BGE-small 的上游模型卡可核对，本轮没有找到可供本项目采用的官方精确 Ollama Tag，保留条件对照，禁止借此引入未批准的常驻服务。D-13 确立优先验证候选，D-14 暂缓付费生成，本轮没有可用模型实测。[Qwen 官方 Tag](https://ollama.com/library/qwen3-embedding:0.6b) · [BGE-M3 官方 Tag](https://ollama.com/library/bge-m3:567m) · [BGE-small 上游模型](https://huggingface.co/BAAI/bge-small-zh-v1.5)
- **依赖。** Java 固定候选提交的日期为 2020-08-10，改动为 JaCoCo 插件升级；这不是 Maven 1.1 制品与该源码提交完全等价的证据，也不足以断言上游已停止维护。Maven 1.1 发布 POM 仍使用较早的 draft 描述，声明 Apache 2.0，须独立核对真实制品与源树、发布 SHA、Java 17 兼容性、License/NOTICE、仓库来源及 SBOM。Node/Python 保留对照。依赖与构建验证走 D-17，Java 候选未通过则暂停并另报经批准的替代方案。[上游固定提交补丁](https://github.com/erdtman/java-json-canonicalization/commit/535ab0075405f6aafb96a4197f943838130666d3.patch) · [Maven Central POM](https://central.sonatype.com/artifact/io.github.erdtman/java-json-canonicalization)

## 4. Golden Vector 独立复算

用本机 Python 3.14.3 标准库经 stdin 执行一次性算术。原始 JSON 数字由 parse_float/parse_int 返回字面串，Fraction 表示精确十进制。对可用 binary32 位型做二分找相邻值，比较精确距离并用编码最低位实现 ties-to-even；绝对值达到溢出中点时拒绝。随后按序 binary64 乘加、sqrt、除法、转换回 binary32、清除输出负零并用 struct 小端编码，hashlib 对原始字节算 SHA-256。此复算没有调用项目实现、依赖库或模型。比较路径故意使用 float(token) 后才转换为 binary32，其他步骤相同。

| 输入与路径 | 初始 binary32 位型 | 最终 LE bytes | SHA-256 |
|---|---|---|---|
| F32-01 [3.0,4.0] | 40400000, 40800000 | `9a99193fcdcc4c3f` | `9d2c143dc5e2c8df311211d38cb9ed78357a179827854314aec553e5da319145` |
| F32-02 [1e-30,2e-30] | 0da24260, 0e224260 | `2ef9e43e2ef9643f` | `9862933ca4f722831d4a0f55b3980f9eeb94acd4f65fa02a5a8f241e8b202b03` |
| F32-03 [-0.0,-3.0,4.0] | 80000000, c0400000, 40800000 | `000000009a9919bfcdcc4c3f` | `2d7b6ab95364aa15b95d14aa00815e87e3ee41e8940081eba40ed5c29adac9d4` |
| 补证 [1.000000059604644775390625000001,1]，原始十进制直接舍入 | 3f800001, 3f800000 | `f404353ff204353f` | `0b9c1de2ff14c9d889d6ad3c0195e7f2c9684ed1df3907ae8585c56fe8896d60` |
| 同一补证，先 binary64 再 binary32（禁止路径） | 3f800000, 3f800000 | `f304353ff304353f` | `7cb5f8c71cacaf4bfe2dc09b040ae0b3ad1bcc3850a57a49abd1e16fe8f9aa5e` |

两相邻数的中点是 `1+2^-24 = 1.000000059604644775390625`。补证第一个数比中点大 `10^-30`，直接舍入取上界，先转 binary64 则落在中点，再按 ties-to-even 取下界。另复算精确中点、略低中点，均取下界。零向量、全部下溢或超溢出中点、NaN/±Infinity 拒绝，单分量下溢 `[1e-60,1]` 保留 `000000000000803f`，`[1e-45,2e-45]` 在输入阶段均舍至最小正 subnormal。维度不匹配、空向量及实现容量边界属于下一次适配器的必测负例，本次只审查其门禁。建议保留该算术表为独立复算证据，候选 Golden 版本仍须批准和实际三语言验证。

## 5. 退出条件与未验证事项

1. 优先修订 Profile 的后端输出身份和有效输入配置，明确 DDL 投影与前像、sidecar 的可核验生命周期。缺符合性证据的运行器保持停用。
2. 保持规范算法和现有三个 Golden 字节，加入精确临界词法、边界负例及三语言输入保持规则。同步明确 StrictJsonPrevalidator 的 I-JSON 与不可变输入门禁。
3. 复审建议把 V0.1 中被替换的候选 normalization、旧式“Java/Node 或 Python”措辞及测试退出条件整合为单一完整 V0.2，或附逐节替换/优先级索引。当前补丁 §1–7 优先于 V0.1 相应条款。不要借整理改动冻结契约。

未执行 Java/Node/Python 的 JCS adapter 或正式跨语言测试、模型安装/下载/推理、Ollama、外部或付费推理 API、数据库/DDL/DML、HTTP、性能、W/RACE 或业务代码开发。公共资料仅只读核对文档与制品元数据；离线算术不能证明运行时集成通过。负责人最终批准 **Pending**。本轮只交付独立审查报告，等待 ChatGPT 独立复核。
