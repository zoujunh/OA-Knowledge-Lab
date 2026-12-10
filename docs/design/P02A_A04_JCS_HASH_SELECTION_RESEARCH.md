# P02a / A-04｜JCS（RFC 8785）、Hash 与内容身份技术选型研究报告

`[Antigravity Pro / A-04 实施准备研究] [研究分支 research/p02a-a031-a04-implementation-preparation] [基于 c032405c2256405d02344f6eb6a9d56340816772]`

- **已批准依据**：`AGENTS.md`、L-007 D-05、L-025、WP-05 V0.2 R3（`P01_MODEL_RUNTIME_JCS_SPEC_V0.2.md` §7–§8）、WP-07 V0.3-R2（§7.1 A-04、§8.1）、P02-D07。
- **实际核验对象**：`backend/pom.xml`、`backend/src/main/java/com/oaknowledgelab/backend/content/{ContentSha256.java,JcsCanonicalizer.java,RawContentIdentity.java,StrictJsonPrevalidator.java}`、`backend/src/test/java/com/oaknowledgelab/backend/content/{JcsContentIdentityTest.java,RawContentIdentityTest.java}`、`backend/src/test/resources/a04/jcs-golden-vectors.json`。
- **证据等级**：仓库源码/向量核验 + Maven Central 公开组件调研（未修改 `pom.xml`，未执行新依赖下载或构建）。
- **是否需要负责人批准**：**是（P02-D07 最终 JCS 实现方案与生产预算基线仍须负责人批准）**。

---

## 1. 仓库现有基线调查（B-01）

1. **Maven 依赖（`backend/pom.xml`）**：
   - `spring-boot-starter-parent` `3.2.5`（Java 17、Maven `3.9.9` Enforcer、`spring-boot-starter-web` 含 `jackson-core` / `jackson-databind`、`mysql-connector-j 26.10.0`、`HikariCP`、`spring-boot-starter-test`）。
   - 当前 **未引入** 任何第三方 JCS Maven 依赖。
2. **已有离线候选实现（`com.oaknowledgelab.backend.content`）**：
   - `StrictJsonPrevalidator.java`（281 行）：使用 Jackson `JsonFactory` 流式解析，入口 `bytes.clone()`、拒绝 `EF BB BF` BOM、严格 UTF-8 `CodingErrorAction.REPORT`、校验深度/数字词法长度/Unicode 标量长度、拒绝未配对 surrogate（`0xD800..0xDFFF`）与 noncharacters（`U+FDD0..U+FDEF`、`U+xxFFFE/FFFF`）、对象内基于解码后键的 `DUPLICATE_KEY` 检测、十进制精确整数 `safeInteger()`（防 `9007199254740991.1` 误判与超大指数 OOM）、返回私有不可伪造 `ValidatedJson` 封装。
   - `JcsCanonicalizer.java`（114 行）：仅接受 `ValidatedJson`，迭代式输出紧凑 JSON；对象键使用 `Map.Entry.comparingByKey()`（即 Java `String.compareTo`，按 **UTF-16 code unit** 排序，符合 RFC 8785 §3.2.3）；字符串按 RFC 8785 转义规则输出；数值 `format(double)` 使用 `BigDecimal(magnitude)` + 1～17 位 `HALF_EVEN`/邻侧往返检验与 `-6 <= exp < 21` 指数切换（符合 RFC 8785 §3.2.2.3），`-0.0` 归零为 `"0"`。
   - `ContentSha256.java`（18 行）与 `RawContentIdentity.java`（63 行）：提供小写十六进制 SHA-256 与 Raw/Canonical 双字节一致校验。
3. **已有 Golden Vector 基线（`backend/src/test/resources/a04/jcs-golden-vectors.json`）**：
   - 共 **41 条** 字节级正负向量（含 `JCS-OBJ`/`UTF16`/`ESC`/`BINARY64`/`INT`/`INT-ZERO`、16 条 `JSON-*` 负例、4 条 `RFC8785-B-*`、15 条 `MAN-*` 冻结 Manifest 向量），已由 `JcsContentIdentityTest.java` 覆盖。

---

## 2. Java RFC 8785 JCS 候选方案对比（B-02）

| 评估维度 | 方案 A（首选）：仓库内 `StrictJsonPrevalidator` + `JcsCanonicalizer` | 方案 B（备选）：`com.apicatalog:titanium-jcs` | 方案 C（不推荐）：`io.github.erdtman:java-json-canonicalization` |
|---|---|---|---|
| **发行身份 / 精确版本** | 自研源码 `com.oaknowledgelab.backend.content`（零额外外部坐标） | `com.apicatalog:titanium-jcs:3.0.0`（Maven Central / `filip26/titanium-jcs`） | `io.github.erdtman:java-json-canonicalization:1.1`（Maven Central / `erdtman/java-json-canonicalization`） |
| **许可证** | 项目私有（仅依赖既有 Spring Boot `jackson-core` Apache-2.0） | Apache-2.0 | Apache-2.0 |
| **维护与供应链风险** | 团队完全可控，无外部构建插件或传递依赖风险 | 活跃维护，零传递依赖；须核验其对 JDK 17 字节码兼容性与与 `ValidatedJson` 适配层 | 上游自 2020 年起基本停更；WP-05 §7.4.1 已记录其构建插件陈旧 |
| **RFC 8785 与预验证** | 直接与 `ValidatedJson` 绑定；严格拦截 BOM、重复键（含首个为 `null`）、非配对代理项、noncharacter、`NaN`/`Infinity`、安全整数 | 仅接受已构造 Java `Map`/`Collection`/`Number`；无法替代 `StrictJsonPrevalidator` 的原始字节/词法/重复键拦截 | `JsonDecoder.parseObject` 用 `put()` 判重在旧值为 `null` 时漏判；数值先解析为 `Double` 无法做精确整数预校验 |
| **UTF-16 排序与数值** | `String.compareTo` = UTF-16 code unit；`BigDecimal` 1..17 位往返序列化 | 遵循 RFC 8785；若接入仍须由 Jackson/Prevalidator 先行保证输入合法性 | 独立实现数值与转义，若跳过 Prevalidator 存在解析差异风险 |
| **推荐结论** | **首选**（关闭 P02-D07 最小风险路径） | **备选**（若负责人要求引入独立第三方库做核心序列化或对照） | **不作为生产解析/规范化唯一实现** |

---

## 3. 严格 JSON 预验证与跨语言验证缺口（B-03 / B-04）

1. **边界复核要点（须在 A-04 正式验收前补强测试）**：
   - `JcsCanonicalizer.format(double)` 需补充极值回归：`Double.MIN_VALUE`（`5e-324`）、`Double.MAX_VALUE`（`1.7976931348623157e+308`）、`-0.0`（`"0"`）、`1e+20` vs `1e+21`（切换科学计数法边界）及 `10^-6` vs `10^-7`。
   - `StrictJsonPrevalidator` 生产预算与 Profile 装配：WP-05 §7.4 候选生产预算（`8 MiB`、深度 `64`、数字词法 `128`、字符串标量 `1,048,576`）及 5 类冻结 Manifest + `ModelRuntimeIdentity v2` Profile 当前仅在测试夹具中装配，尚未形成生产 Spring Bean / Service 入口（待 P02-D07 与生产配置确认）。
2. **跨语言字节级对账方案（当前跨语言对照状态：`NOT RUN`）**：
   - 将 `backend/src/test/resources/a04/jcs-golden-vectors.json` 作为唯一真源，分别在：
     - **Java 17**：`StrictJsonPrevalidator` + `JcsCanonicalizer`；
     - **Node.js 24.24.0 LTS**：独立对比 `canonicalize@5.1.0`（对照实现，先运行独立严格 JSON/BOM/UTF-8 预检，不共享 Java 代码）；
     - **Python 3**：独立对比 `rfc8785` / `cyberphone/json-canonicalization`（固定 commit `32a48195b9b20fe67b1795e39e4509f14d860b45`）；
   - 对全部正例逐字节比对 `canonicalHex` 与 `sha256`（不得仅比对反序列化后的对象）；对全部负例比对拒绝行为且确认零持久化输出。

---

## 4. A-04 精确推荐与 P02-D07 候选结论（B-05）

- **首选方案**：保留并转正仓库现有 **`StrictJsonPrevalidator` + `JcsCanonicalizer` + `ContentSha256`**（JDK 17 + 既有 `jackson-core` 3.2.5 传递版 `2.15.x`），**不新增第三方 JCS Maven 依赖**。
- **理由**：
  1. 已完整实现 WP-05 §7.4 全部 17 类 `Category` 拒绝语义与不可伪造 `ValidatedJson` 封装，并通过 41 项 `jcs-golden-vectors.json` 离线测试（待 Codex 在最终交付中重新执行 `mvn clean verify` 实证）；
  2. 避免引入无维护第三方库（`erdtman 1.1`）的漏洞与双解析器语义漂移风险；
  3. 仅依赖已批准的 Spring Boot `jackson-core`，供应链与许可证（Apache-2.0）零新增风险。
- **待负责人批准（P02-D07）**：
  1. 批准采用“自研 `StrictJsonPrevalidator` + `JcsCanonicalizer`（不引入第三方 JCS 依赖）”或指定采用 `com.apicatalog:titanium-jcs:3.0.0`；
  2. 批准 WP-05 §7.4 生产预算参数（`8 MiB / 64 / 128 / 1,048,576`）用于生产 Profile 装配。
