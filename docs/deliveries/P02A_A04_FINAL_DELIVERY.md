# P02a / L-033｜A-04 开发交付

`[Codex / 实施与自测] [L-033 / A-04] [起始 HEAD ffad9529c95fc9eb2ae5afc6dceb828eff12d506]`

本轮交付可复核的 Lab 候选实现。P02-D07 和正式部署预算仍待独立复审及负责人裁定。

## 组件与验收分项

| 分项 | 结果 | 实测或剩余事项 |
|---|---|---|
| L-033 D01、内容身份 | PASS（候选） | 保留 Java 自研严格验证、JCS、SHA-256。五类 Manifest 和 ModelRuntimeIdentity v2 通过指定入口选用固定 Profile。验证结果绑定输入快照、原始 SHA-256、封存树和 Profile 身份。装入产物的生产 JCS 第三方依赖为零。 |
| L-033 D02 | PASS（Java 候选预算） | 8 MiB、64 层、128 ASCII 数值字节、1,048,576 解码标量。每项验证上界和上界加一，字符串与属性名均覆盖，包含非 BMP 和转义输入。512 MiB heap 下执行七种压力输入，每种串行一次、并行两次。 |
| A04-R01 | PASS（本轮数值和向量范围） | Appendix B 的 26 个位型包括 NaN 和 Infinity 拒绝。独立参考先写出 41,058 个有限位型及预期，Java 再逐项比对。历史 41 条向量及预期保持原样。 |
| L-033 D03、A04-R02 | PASS（45 个已执行向量）；完整验收未关闭 | Node 和 Python 分别严格预验证历史 41 条，并对补充的 2 条 Manifest、2 条 WP-05 模型身份示例核对结果。两条模型示例在参考端比较字节和摘要，完整闭合 Profile 由 Java 验证。两套参考端都使用历史样例的合成 Profile 形状，完整正式约束及多错误组合尚缺三端逐项对账。 |
| A04-R03 | PASS（Java 分类触发与预算）；完整首错矩阵未关闭 | 16 个类别均有实际触发，`NUMBER_PROFILE_RANGE` 由明确标记的非零 fixture Profile 覆盖。多失败组合测试覆盖字节、解码、结构、Profile 阶段；仍缺 WP-05 全部冲突组合的对账。 |
| D-17 | 部分核验，正式启用保持关闭 | 记录本次构建产物的 32 项嵌套运行 JAR、各自 SHA-256 和可提取 Maven 坐标。公开公告做了 A-04 解析路径的相关性核对，整套传递组件的安全与来源签收仍待专项完成。 |
| P02-D07 | PENDING OWNER ACCEPTANCE | 待独立复审及负责人裁定。 |

## 正式对象与历史向量

- 五类 Manifest 的闭合字段取自冻结技术契约 V0.2.4～V0.2.7。ModelRuntimeIdentity v2 取自 WP-05 §6.1。Profile 实施字节内约束；对账真实权威记录、制品、内容与依赖的有效性属于对应下游门禁。
- 历史 `MAN-SOURCE` 的合成形状验证及摘要通过。正式 v3 Profile 拒绝它，因为 `validated partial_amends` 缺少对应的 `amendment_scope_refs`。新增 `L033-MAN-SOURCE` 补齐同一 scope 的 inventory、attestation、review 及摘要引用，`L033-MAN-BUILD` 同步使用新 SourceMapping 摘要。两条新预期由参考 Node 工具计算，并经独立 Python 和 Java 对账。
- Build 快照在固定输入身份下重算每个 entry 的投影摘要，篡改 `snapshot_entry_hash` 的用例拒绝。

## 工具、制品和执行记录

| 工具或文件 | 实际身份及完整性 |
|---|---|
| Java / Maven | Oracle JDK 17.0.12+8-LTS-286、Maven 3.9.9，使用已验收本机安装。Java 可执行文件 Authenticode 有效。构建脚本为 `backend/pom.xml`，Enforcer 3.4.1、Compiler 3.11.0、Surefire 3.1.2、Boot 3.2.5。 |
| Jackson | Boot 打包 `jackson-core`、`jackson-databind`、`jackson-annotations` 2.15.4，Apache-2.0。A-04 接收限长、严格解码的字符串，并通过同步字符输入解析。 |
| Node / npm | 便携式 Windows x64 Node 24.24.0、npm 11.21.3。已核对 Node ZIP 与 L-031 官方校验清单，SHA-256 `97cde0e6f2bfc44422cdb37ea507ca06f257b8bd70852ee532d44684e46561fc`，Node 可执行文件 Authenticode 有效。 |
| npm 参考 | `canonicalize@5.1.0`，Apache-2.0，无运行依赖。从官方 registry 取 tarball 并校验 SRI `sha512-bab9+WefZljqQ8jT0qRwVmTyzAUU63K97QIQD3agynIBrb6sa5M2eAy8Hv8K3p4V9+ONVYZKtGYl4Dg+/5Gumw==`。实际入口 `lib/canonicalize.js`，SHA-256 `c1d0195af2a0748454b06af8f218e5c90415c19d39154d0058fee8229c12d859`。 |
| Python 参考 | CPython 3.14.3 Windows AMD64，构建标签 `v3.14.3:323c59a`，可执行文件 Authenticode 有效。使用 `-I -B` 模式及标准库。参考仓库固定 `32a48195b9b20fe67b1795e39e4509f14d860b45`，入口 `python3/src/org/webpki/json/Canonicalize.py` SHA-256 `644508c81fa4afa50e8f6c7626a8cb6ddbd9515b39128c55484222ad336fad35`，`NumberToJson.py` SHA-256 `b8f78dab5bd7cf32cc620df39db18c8a55c777fa8acb69294d1a4d6702ee7e2a`，附 Apache-2.0 与 PSF 许可文件。 |

Jackson 的异步数词法约束公告及 DataInput 错误路径与本轮 A-04 调用入口不同。同步字符输入的名称长度公告列出的受影响范围自 2.16 起，本轮运行版本是 2.15.4。A-04 原始字节上界在创建解析器前应用。npm 参考在独立工具目录运行，没有进入应用依赖。 [Jackson 公告目录](https://github.com/FasterXML/jackson-core/security/advisories) · [字符解析器版本范围](https://github.com/FasterXML/jackson-core/security/advisories/GHSA-649p-m576-vr99) · [npm 发行](https://www.npmjs.com/package/canonicalize/v/5.1.0).

命令按先参考后 Java 执行，路径参数取本机验证过的工具和制品：

```powershell
& $node scripts/l033-compare-jcs-numbers.mjs $canonicalizeEntry $python $pythonSource $numericTsv
& $node scripts/l033-jcs-verify.mjs $canonicalizeEntry $python $pythonSource $fixtureJsonl
& $maven -o -f backend/pom.xml -B '-DargLine=-Xmx512m' "-Dl033.numericVectors=$numericTsv" clean verify
```

Maven 共 159 项，159 通过，0 失败，0 错误，0 跳过。以随机种子 `0x425e49d237d4ad31`、全部有限二进制指数层的临界位型及十进制切换点邻域生成数值样本。解压 TSV 的 SHA-256 为 `755e7a7ee3e921e5a31569d4d4836d45e57fa00a478a01d645f220bfbef4da41`。 [原始证据](../../experiments/evidence/p02a-a04-a031-execution/) · [RFC 8785 Appendix B](https://www.rfc-editor.org/rfc/rfc8785.html#appendix-B).
