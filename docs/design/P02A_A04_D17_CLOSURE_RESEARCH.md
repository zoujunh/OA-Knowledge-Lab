# P02a / A-04｜D-17 供应链安全与依赖维护专项收口研究报告

`[Antigravity Pro / 专项研究与规格梳理] [P02a / A-04 / D-17] [365bdd1af4e782b2f4a35db38426cda98d59a027]`

- **日期**：2026-12-10
- **仓库**：`https://github.com/zoujunh/OA-Knowledge-Lab`（私有）
- **研究分支**：`research/p02a-a04-d17-closure`（独立研究 worktree）
- **固定研究基线**：
  - PR #15 本轮 A-04 最终交付：`365bdd1af4e782b2f4a35db38426cda98d59a027`
  - PR #15 实际复验源码：`a9f5d35400b58437cf750461536bbf744c4f456d`
  - PR #15 上一轮审查交付：`15b827d56a029fc00ef97e10d92f964b8d617662`
  - P01-02 V0.2.7 冻结契约：`0bc14643f50d946971715ecdc9349a59d7d65605`
  - PR #13 A-02.2 验收基线：`1c2c018ba608cf16b11b6a662be9957466648656`
  - L-035 A-03.1 正式归档基线：`research/p02a-a031-remaining-contract-db` @ `dabf6ad632089ddd0a9d443e12ed8774bf3a595a`（已于本任务启动前完成 GitHub 远端核验，本轮零触动）
- **当前状态声明**：**仅限专项研究与候选方案，不关闭 D-17 或 P02-D07，不自行批准依赖升级，不修改生产源码、`pom.xml`、构建脚本、冻结文件或数据库。** 移交 ChatGPT（03）独立审查及项目负责人裁定。

---

## 0. G0-04 启动核验摘要

- **仓库与远端**：`origin = https://github.com/zoujunh/OA-Knowledge-Lab.git`。
- **关键远端分支核验（`git ls-remote --heads origin`）**：
  - `origin/main`：`6e50bbcc2002dd9b3abd046b39093d3cbe6af429`（受保护）
  - `origin/p02/a02-2-shared-transaction-runtime`（PR #13）：`1c2c018ba608cf16b11b6a662be9957466648656`（受保护）
  - `origin/p02/c01-frontend-shell`（PR #14）：`c032405c2256405d02344f6eb6a9d56340816772`（受保护）
  - `origin/p02/a03-1-a04-foundations-20261210`（PR #15）：`365bdd1af4e782b2f4a35db38426cda98d59a027`（与任务书固定研究基线 100% 一致）
  - `origin/research/p02a-a031-remaining-contract-db`：`dabf6ad632089ddd0a9d443e12ed8774bf3a595a`（L-035 归档完好）
- **工作树隔离**：本轮在全新独立 worktree（`research/p02a-a04-d17-closure`）执行，桌面工作区历史未提交文件与 Codex 实施 worktree（`codex/l033-pr15-delivery` 等）均零触动。

---

## 1. Phase A｜D-17 正式要求逐项对账

原始 D-17 负责人决策原文位于 `0bc14643f50d946971715ecdc9349a59d7d65605:docs/acceptance/P01_02_OWNER_DECISIONS_V1.0.md`（经 `L-007` 于 2026-12-05 批准），并由 `WP-05 V0.2 §7.4.1` 与 `WP-06 V0.4 §5.2` 细化：

> **D-17 批准方案**：在后续实施规格中锁定精确依赖版本和构建入口：使用 Maven Wrapper 并固定 Maven 版本；锁定 MyBatis-Plus Spring Boot 3 专用 starter 及版本；锁定 Lucene、SmartChineseAnalyzer 等 artifact 版本；锁定 Vue、Vite、Element Plus 和 Node 版本；记录依赖树及必要的 SBOM；设计可重复构建验证。不修改系统全局环境变量。`JAVA_HOME` 修复、安装 Maven 或其他工具须按后续单独授权执行。

| 核对维度 | 正式要求来源 | 当前真实状态（`365bdd1`） | 依据与差距 |
|---|---|---|---|
| **精确版本锁定** | D-17、L-033 D03 | **PASS（当前范围）** | `backend/pom.xml` 锁定 Boot `3.2.5`、Java `17`、`mysql-connector-j 26.10.0`、Enforcer `3.4.1`（`[17,18)`、`[3.9.9]`）；`reference-identity.txt` 锁定 Node `24.24.0`、npm `11.21.3`、`canonicalize@5.1.0`、Python `3.14.3` 及提交 `32a48195`。MyBatis-Plus/Lucene 属后续任务尚未引入；Vue/Vite/Element Plus 已于 C-01 锁定。 |
| **Maven Wrapper** | D-17、WP-06 §5.2（ENV-05） | **GAP / PENDING OWNER DECISION** | `backend/` 下无 `mvnw`、`mvnw.cmd`、`.mvn/wrapper/`。核查 `L-001～L-035` 全部决策：**不存在任何正式豁免 Maven Wrapper 的决策**；A-01 仅按 `L-023` 准备了 SHA-512 校验通过的用户级独立 Maven 3.9.9，不能自动视作豁免 Wrapper。 |
| **构建入口** | D-17、WP-05 §7.4.1 | **PARTIAL PASS** | `backend/pom.xml` + `scripts/l033-a04-acceptance.ps1` 实现进程级 `JAVA_HOME` 隔离与 `-o -B` 离线验证，但缺少签入仓库的 Wrapper 入口。 |
| **依赖树** | D-17、WP-05 §7.4.1 | **PASS** | `dependencies.log` 已由固定 `maven-dependency-plugin:3.8.1` 完整记录 `dependency:tree`。 |
| **构建插件** | WP-05 §7.4.1 | **PASS（解析）/ MITIGATED WITH CONDITIONS（公告）** | `dependencies.log` 已记录 `dependency:resolve-plugins`；223 项构建/测试/打包坐标中 37 项 OSV 命中见 Phase E 完整矩阵。 |
| **SBOM** | D-17、WP-05 §7.4.1 | **PASS** | `backend-packaged-sbom.cdx.json` 为 CycloneDX SBOM，覆盖全部 32 个内嵌运行/layertools JAR（含 PURL、SHA-256、许可证）。 |
| **制品完整性** | WP-05 §7.4.1、L-033 D03 | **PASS** | `runtime-jar-provenance.json` 验证 32/32 内嵌 JAR 与 Maven Central SHA-256 100% 一致；`reference-identity.txt` 固定 8 项参考端 SHA-256；最终 JAR SHA-256 为 `ff9164a8c1a4a1bbbe102314688570d376611164d503c17a1cf86e82d2469311`。 |
| **许可证** | WP-05 §7.4.1 | **PARTIAL → 可由 Phase C 收口** | `resolved-licenses.json` 覆盖 254/258 坐标；缺失 4 项均为未打包且 `mvn clean verify` 不执行的 `maven-site-plugin:3.12.1` 传递依赖，Phase C 已逐项补齐证据。 |
| **安全公告** | D-17、WP-05 §7.4.1 | **PENDING OWNER DECISION** | 运行侧 86 条去重公告与构建/测试侧 37 项坐标命中已于 Phase D/E 完整归类，需结合 Phase F 维护路线由负责人正式裁定。 |
| **维护风险** | WP-05 §7.4.1 | **PENDING OWNER DECISION** | Spring Boot 3.2.x OSS 已于 `2024-12-31` 结束（3.4 于 `2025-12-31`、3.5 于 `2026-06-30` 结束），需负责人明确 Lab 隔离期风险接受与升级门禁。 |
| **可复现构建** | D-17 | **PASS（A-01 双目录实测；A-04 单次摘要已记）** | `backend/pom.xml` L24 固定 `project.build.outputTimestamp=2026-12-08T00:00:00Z`；A-01 已完成独立清洁目录双构建 SHA-256 100% 一致验证。 |

完整结构化对账见 `experiments/evidence/p02a-a04-d17-closure/d17-requirements-reconciliation.json`。

---

## 2. Phase B｜Maven Wrapper 最小收口候选方案（D17-R01）

### 2.1 仓库真实状态

经实查 `365bdd1`：`backend/` 及仓库根目录均无 `mvnw`、`mvnw.cmd`、`.mvn/wrapper/maven-wrapper.properties` 或 `maven-wrapper.jar`。当前实际构建依赖 `L-023` 阶段安装于 `[USERPROFILE]\AppData\Local\oa-knowledge-lab-tools\apache-maven-3.9.9` 的独立 Maven 3.9.9（官方 SHA-512 校验一致）。

### 2.2 推荐最小实施方案：`only-script` 模式（Maven Wrapper 3.3.2，零 Wrapper JAR）

- **Wrapper 版本与模式**：`org.apache.maven.plugins:maven-wrapper-plugin:3.3.2`，`type=only-script`（3.3.0+ 官方默认）。
- **是否需要额外 Wrapper JAR**：**不需要**。`only-script` 不向 Git 提交任何二进制 `maven-wrapper.jar`，彻底消除 WP-06 §5.2(3) 所担心的 Wrapper JAR 完整性与校验缺失面。
- **未来获准实施时仅新增 3 个纯文本文件**：
  1. `backend/mvnw`（Unix 入口）
  2. `backend/mvnw.cmd`（Windows 入口，使用 PowerShell `Get-FileHash -Algorithm SHA256` 校验 `distributionSha256Sum`，不匹配即 fail-closed 退出）
  3. `backend/.mvn/wrapper/maven-wrapper.properties`：
     - `distributionUrl=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.9/apache-maven-3.9.9-bin.zip`
     - `distributionSha256Sum=4ec3f26fb1a692473aea0235c300bd20f0f9fe741947c82c1234cefd76ac3a3c`（实施前 Codex 须以本机已校验 SHA-512 的官方 `apache-maven-3.9.9-bin.zip` 复核 SHA-256 一致性）
- **离线构建与缓存条件**：首次运行属 WP-06 R3 下载/缓存写入（或由已核验的 A-01 本地 zip 预置至 `%USERPROFILE%\.m2\wrapper\dists\apache-maven-3.9.9\...`）；缓存就绪后可严格以 `-o -B` 离线执行，仍沿用进程级 `$env:JAVA_HOME`，不改全局环境变量。
- **验收脚本与既有证据兼容性**：`scripts/l033-a04-acceptance.ps1` 已参数化 `-Maven`，传入 `backend\mvnw.cmd` 完全兼容；`maven-enforcer-plugin:3.4.1`（`[3.9.9]`）零改动通过；对既有 Java 字节码、161 项 JUnit、141 项三语言向量与 32 项 SBOM **零影响**；实施后仅需补充 WP-06 `ENV-05` 证据（正确哈希通过 + 篡改哈希拒绝负例）。
- **备选方案**：若负责人决定在 Lab 阶段暂不签入 Wrapper，可由负责人正式登记一项**明确限定于 Lab 阶段的书面例外**（接受 SHA-512 校验通过的独立 Maven 3.9.9 + Enforcer `[3.9.9]`），直至 M1 或发布前补齐。**本报告推荐采用 `only-script` 直接收口**，成本极低且无需削弱 D-17/ENV-05 基线。

完整配置候选见 `experiments/evidence/p02a-a04-d17-closure/maven-wrapper-candidate-spec.json`。

---

## 3. Phase C｜4 项许可证缺口专项核验（D17-R02）

经核查 `dependencies.log`（第 698、735、800–810 行）与本机 `.m2/repository` 中已解析目标版本 JAR 的原始字节（只读核验），**全部 4 项缺失许可证声明的坐标均仅由 `org.apache.maven.plugins:maven-site-plugin:3.12.1` 传递引入**。该插件由父 POM 生命周期声明而被 `dependency:resolve-plugins` 解析，但**在 `mvn clean verify` 中从未执行，且 4 项均未进入运行、测试类路径或打包产物 `lab-backend-0.1.0.jar`**。

| 精确坐标 | 实际 JAR 大小 / SHA-256（本地 `.m2` 实测） | 许可证 | 证据强度与原始依据 | 传递依赖路径（`dependencies.log`） | 范围与打包 | 合规要求 |
|---|---|---|---|---|---|---|
| `commons-beanutils:commons-beanutils:1.7.0` | `188,671 B`<br>`24bcaa20ccbdc7c856ce0c0aea144566943403e2e9f27bd9779cda1d76823ef4` | **Apache-2.0** | **一级原始制品证据**：目标 JAR 内直接嵌入 `META-INF/LICENSE.txt`（11,358 B，完整 Apache License 2.0）与 `META-INF/NOTICE.txt`（101 B，ASF）。仅 POM 省略 `<licenses>`。 | `maven-site-plugin:3.12.1` → `doxia-site-renderer:1.11.1` → `velocity-tools:2.0` → `commons-beanutils:1.7.0`（L698, L800, L805–806） | 仅构建插件（`verify` 未执行）；**未打包** | 宽松许可；无再分发，无附加义务 |
| `oro:oro:2.0.8` | `65,261 B`<br>`e00ccdad5df7eb43fdee44232ef64602bf63807c2d133a7be83ba09fd49af26e` | **Apache-1.1** | **一级原始制品证据**：目标 JAR 内直接嵌入 `META-INF/LICENSE`（2,690 B，完整 Apache Software License Version 1.1，Copyright 2000–2002 ASF）。仅 POM 省略 `<licenses>`。 | `maven-site-plugin:3.12.1` → `doxia-site-renderer:1.11.1` → `velocity-tools:2.0` → `oro:2.0.8`（L698, L800, L805, L810） | 仅构建插件（`verify` 未执行）；**未打包** | 宽松许可；第 3 条致谢仅适用于再分发，未打包无触发 |
| `org.codehaus.plexus:plexus-i18n:1.0-beta-10` | `11,931 B`<br>`b87f25b512ffafcafbf4a05ab943812e9c6915291370c6b46016eb3836886c41` | **Apache-2.0** | **二级上游元数据**：JAR 无 `META-INF/LICENSE`；内嵌 POM 继承 `plexus-components:1.1.12` → `plexus:1.0.10`（未填 `<licenses>`，相邻版本 `plexus:1.0.11` 已声明 Apache-2.0）；上游 `codehaus-plexus/plexus-i18n` 与 Maven Central 登记为 Apache-2.0。`1.0-beta-10-sources.jar` 源码头本地 **NOT VERIFIED**。 | `maven-site-plugin:3.12.1` → `plexus-i18n:1.0-beta-10`（L698, L735） | 仅构建插件（`verify` 未执行）；**未打包** | 宽松许可；未打包且未执行 |
| `dom4j:dom4j:1.1` | `456,913 B`<br>`50bd5c21b5fbd27b8bbb5f8050544b53f49a4480fd347ce9c46d55c706015156` | **MetaStuff BSD-style（历史 5 条款）** | **二级上游元数据**：JAR 无 `META-INF/LICENSE`，`dom4j-1.1.pom` 为 5 行最小 stub；`META-INF/MANIFEST.MF` 证实 `Specification-Vendor: MetaStuff Ltd.`（注：MANIFEST 中版本字段为历史打包遗留 `1.2`）。Maven Central 未发布 `dom4j-1.1-sources.jar`，1.1 原始发布包 LICENSE 文件本地 **NOT VERIFIED**。 | `maven-site-plugin:3.12.1` → `doxia-site-renderer:1.11.1` → `velocity-tools:2.0` → `dom4j:1.1`（L698, L800, L805, L809） | 仅构建插件（`verify` 未执行）；**未打包** | 宽松 BSD 风格许可；未打包且未执行 |

完整逐项记录（含 URL 与精确字节/摘要）见 `experiments/evidence/p02a-a04-d17-closure/license-gap-4-artifacts.json`。

---

## 4. Phase D｜86 条去重运行时安全公告完整适用性矩阵（D17-R03 上半）

基于 `runtime-advisory-index.json`（86 条去重公告）、`runtime-osv-results.json`（11 个命中坐标，全部打包于 `backend-packaged-sbom.cdx.json`）、`backend/src/main/resources/application.properties` 与当前全部 Web 源码（`HealthController`、`LabErrorController`、`LabWebConfiguration`、`StrictJsonPrevalidator`）逐条核验。

### 4.1 分类汇总（86/86 全部覆盖，无遗漏）

| 结论分类 | 数量 | 代表组件与核心依据 |
|---|---:|---|
| **`NOT APPLICABLE`** | **54** | 涉及未引入/已关闭组件：Tomcat 独立 Windows 安装器、HTTP/2（默认关闭）、TLS（未启用）、AJP/WebDAV/CGI/RewriteValve/WebSocket/JsonAccessLogValve/容器 Realm 认证、可写 DefaultServlet（`spring.web.resources.add-mappings=false`）；Spring 静态资源/JSP/XSLT/ScriptView/SSE/SpEL/AntPathMatcher/Spring Security/DataBinder；Spring Boot Actuator；Jackson Core 异步与 DataInput 解析器（A-04 使用独立顺序扫描器，Spring MVC 用阻塞流）；Log4j `MapMessage`。 |
| **`MITIGATED WITH CONDITIONS`** | **23** | 已装载但当前无对应业务入口或受配置约束：Jackson Databind（12 条，当前零 `@RequestBody` 入口且 A-04 不用 `ObjectMapper`，未来 API-01～21 须禁多态并升级）；Logback Core（6 条，无自定义 `logback.xml`/Janino/SocketReceiver，但 `logback-core` 实际装载）；Tomcat Multipart（3 条：`CVE-2025-48988/61795/52520`，当前无上传接口，启用文档上传 API 前**必须整改**）；Spring MVC Multipart（`CVE-2026-41853`）与条件请求 DoS（`CVE-2024-38809`）。 |
| **`REQUIRES REMEDIATION`** | **2** | 处于当前实际 HTTP/1.1 运行路径，**不得以回环监听宣称不可利用**：<br>1. `CVE-2026-24880`（`GHSA-563x-q5rq-57qp`，Tomcat 10.1.20 HTTP 请求/响应走私）；<br>2. `CVE-2025-55754`（`GHSA-vfww-5hm6-hx2j`，Tomcat Windows 控制台 ANSI 转义注入）。 |
| **`UNKNOWN`** | **7** | Tomcat 10.1.20 的 7 条 2026 年通用摘要公告（`CVE-2026-24734`、`25854`、`34487`、`55276`、`55956`、`55957`、`65182`）：OSV 摘要仅含通用 CWE 描述，在未逐条对照 Apache Tomcat 官方详细通告证明其触发器在嵌入式默认 HTTP/1.1 路径绝对不存在前，**严禁伪造为 `NOT APPLICABLE`**，如实标记 `UNKNOWN`。 |
| **合计** | **86** | 100% 对应 `runtime-advisory-index.json` 全部 86 条去重公告。 |

> **逐条 86 项完整 JSON 矩阵**（含每条 GHSA/CVE、坐标、打包/装载/可达/触发条件/当前配置/回环说明/未来业务影响/结论）归档于 `experiments/evidence/p02a-a04-d17-closure/runtime-advisory-applicability-matrix.json`。

---

## 5. Phase E｜构建、测试与打包侧 37 项安全风险分析（D17-R03 下半）

基于 `build-and-packaging-osv-results.json`（223 项查询坐标、37 项命中、61 条去重公告）与 `dependencies.log` 精确反查所属插件及执行路径：

| 执行路径分类 | 坐标数 | 典型坐标与所属范围 | 构建/测试/制品/凭据/运行影响评估 | 结论 |
|---|---:|---|---|---|
| **`ACTIVE_BUILD_AND_REPACKAGE_PATH`** | **8** | `jackson-core/databind:2.14.2`、`commons-io:2.13.0`、`commons-compress:1.21`、`httpclient5/httpcore5/h2`、`plexus-utils:1.5.8`（`spring-boot-maven-plugin:3.2.5`） | 在 `spring-boot:repackage` 期间执行；**不进入最终 JAR**（仅注入 `spring-boot-jarmode-layertools:3.2.5`，其 OSV 命中为 **0**）。在离线 `-o` 受控本地源码构建下不处理外部不可信输入，但须随 Spring Boot 升级一并更新。 | `MITIGATED WITH CONDITIONS` |
| **`ACTIVE_BUILD_PLUGIN_PATH`** | **13** | `guava:16.0.1`、`maven-core:3.2.5`、`commons-io:2.6/2.11/2.12`、`commons-lang3:3.12/3.13`、`plexus-archiver:4.4.0`、`plexus-utils:3.4.2/3.5.0/3.5.1/4.0.0`、`snappy:0.4`（`clean`/`enforcer`/`resources`/`compiler`/`surefire`/`jar`） | 在 `mvn clean verify` 期间处理本仓库受信任源码与资源；不进入打包 JAR；无本地凭据外泄路径，但属构建链陈旧传递依赖，后续随 Maven 插件与 Boot 父 POM 统一更新。 | `MITIGATED WITH CONDITIONS` |
| **`TEST_EXECUTION_PATH`** | **3** | `net.minidev:json-smart:2.5.1`（`GHSA-pq2g-wx69-c263`）、`org.assertj:assertj-core:3.24.2`（`GHSA-rqfh-9r24-8c9r`）、`org.xmlunit:xmlunit-core:2.9.1`（`GHSA-chfm-68vv-pvw5`） | 仅 `project:test` 范围，在 JUnit 期间运行于受控仓库测试夹具，不进入打包 JAR。禁止在测试中将不可信外部 XML/JSON 直接传入上述断言解析器；随 Boot 升级更新。 | `MITIGATED WITH CONDITIONS` |
| **`PLUGIN_TREE_ONLY_UNUSED_IN_VERIFY`** | **13** | `maven-site-plugin:3.12.1` 独有依赖（`jetty-*:9.4.46`、`commons-beanutils:1.7.0`、`dom4j:1.1`、`velocity:1.7/tools:2.0`、`jsoup:1.10.2`、`commons-compress:1.20` 等） | `mvn clean verify` **从未调用** `maven-site-plugin`，既不进入构建执行路径也不进入运行制品。 | `NOT APPLICABLE` |
| **合计** | **37** | 全部 37 项均 `packaged_in_uber_jar = false` | 未将构建命中等同于零风险，已按实际执行路径严格区分。 | — |

完整 37 项坐标矩阵见 `experiments/evidence/p02a-a04-d17-closure/build-test-advisory-matrix.json`。

---

## 6. Phase F｜Spring Boot 官方生命周期核验与维护路线对比（D17-R04）

### 6.1 官方 OSS 支持生命周期（核验日期：`2026-12-10`，来源：`spring.io` / `endoflife.date`）

| Spring Boot 版本线 | Java 最低基线 | 官方 OSS 支持截止日 | 最终 OSS 补丁 | 截至 `2026-12-10` 状态 |
|---|---|---|---|---|
| **3.2.x**（当前 `3.2.5`） | Java 17 | `2024-12-31` | `3.2.12` | **OSS EOL（已超期约 2 年）** |
| **3.4.x** | Java 17 | `2025-12-31` | `3.4.13` | **OSS EOL** |
| **3.5.x** | Java 17 | `2026-06-30` | `3.5.16` | **OSS EOL**（仅商业扩展支持） |
| **4.0.x** | Java 17 | `2026-12-31` | 4.0.x | **21 天内 OSS EOL** |
| **4.1.x** | Java 17 | **`2027-07-31`** | 4.1.x | **当前活跃 OSS 支持线** |

### 6.2 三套维护路线多维度对比

| 比较维度 | 方案 A：维持 `3.2.5`（仅受控隔离 Lab 开发 + 严格发布禁止门禁） | 方案 B：Spring Boot 3.x 最小安全升级（如 `3.5.16` + 关键补丁） | 方案 C：迁移至活跃支持线 Spring Boot `4.1.x` |
|---|---|---|---|
| **Java 17 兼容性** | 已实测通过（Oracle JDK 17.0.12） | 兼容 Java 17 | 兼容 Java 17（Boot 4.1 保持 Java 17 基线） |
| **Spring / Tomcat / Jackson / 日志** | 冻结于 6.1.6 / 10.1.20 / 2.15.4 / Logback 1.4.14（86 命中） | 升至 6.2.x / 10.1.x / 2.19.x / Logback 1.5.x，消除 2024–2026 上半年大部分 CVE，但 3.5.x 自身已于 2026-06-30 OSS EOL | 升至 Spring Framework 7 / Jakarta EE 11 / **Jackson 3（`tools.jackson.*` 包名破坏性变更）**，彻底消除 OSS EOL |
| **MySQL 驱动 / HikariCP / 插件** | `mysql-connector-j 26.10.0` + HikariCP 5.0.1 已于 A-02.1/A-02.2 实库验收 | 高度兼容，需重跑实库连接与事务回归 | 需核验 Boot 4.1 与 Hikari/MySQL 驱动及插件全兼容 |
| **MyBatis-Plus（D-17 约束）** | 完全符合 D-17「MyBatis-Plus Spring Boot 3 专用 starter」 | 完全符合 D-17 Spring Boot 3 starter | **可能与 D-17 冲突**，须先核验 MyBatis-Plus Boot 4 starter 并由负责人修订 D-17 |
| **对已验收 A-02.2 / A-04 / 后续 A-03.1 影响** | **零破坏**，可直接收口 A-04 并推进 A-03.1 与 M1 联合回归 | 中等：须重跑 A-02.2 实库、A-04 161+141 测试及新 SBOM/OSV | **高**：须修改 Web/Jackson/测试代码并重验 A-01、A-02.2、A-04 全部基线 |
| **冻结 API 与事务契约** | 100% 保持不变 | 保持不变 | 契约语义不变，但 HTTP/序列化适配层需重测 |
| **推荐定位** | **A-04 与 M1 当前阶段推荐采用（附强制硬门禁）** | 若 M2 阶段 MyBatis-Plus 尚不支持 Boot 4，作为过渡安全升级备选 | **发布前 / 外部暴露前 / M2 文档上传启用前的最终目标路线** |

> **明确建议（分阶段两步走，不自行决策升级）**：
> 1. **当前 A-04 / M1 收口阶段**：推荐负责人批准**方案 A**（正式风险接受，严格限定单机回环 `127.0.0.1` 隔离 Lab 开发，禁止外部暴露、禁止 multipart 上传、禁止静态资源与多态 JSON，设立硬性发布阻断门禁），避免在 M1 前破坏已验收的 A-02.2（`1c2c018`）或提前引入 Boot 4 破坏性迁移。
> 2. **启用文档上传 API（API-01/02）、跨机/非回环运行或任何发布前**：强制启动独立授权的依赖升级任务，优先评估**方案 C（Spring Boot 4.1.x）**（待核验 MyBatis-Plus 兼容性并修订 D-17），若生态阻塞则以**方案 B（3.5.16+）**作为受控过渡基线。

---

## 7. Phase G｜JCS 内部实现调整技术记录

- **对象**：`backend/src/main/java/com/oaknowledgelab/backend/content/StrictJsonPrevalidator.java`（源码基线 `a9f5d35400b58437cf750461536bbf744c4f456d`）。
- **实际变化**：内部解析器由 WP-05 §7.4 候选表所列「Jackson streaming」调整为类内私有**有界顺序扫描器** `Scanner`（L220–L373），在读取冒号与值之前先完成对象键解码、Unicode 校验与重复键检查。
- **变更原因**：Jackson 流式解析器在部分状态下会预读值 token 后才暴露字段名/重复键错误，导致重复键、非法键与后续坏值共存时无法稳定满足 WP-05 §7.4 强制要求的从左至右首错顺序。
- **规范一致性核对**：
  1. **WP-05 §7.4 首错顺序与 16 种 `Category` 枚举**：100% 保持一致（L18–L22）。
  2. **L-033 D01 核心组件与封存边界**：`StrictJsonPrevalidator`、`JcsCanonicalizer`、`ContentSha256` 及私有 `ValidatedJson` 封装边界不变。
  3. **L-033 D02 预算硬限制**：8 MiB 输入、64 层深度（`Limits` 构造器 L37 硬上限）、128 字节数字词法、1,048,576 标量字符串全部严格执行。
  4. **三语言与压力证据**：已由 161/161 Maven 测试、141/141 三语言逐项一致、41,058/41,058 数值差分及 5 组 3 线程并发压力测试覆盖；**生产第三方 JCS 依赖仍为零**；现有 Spring Web Jackson 路径未受影响。
- **治理动作**：仅需作为最小技术记录附注存档，**不修改 WP-05 V0.2 冻结原件**，不重新设计已通过阶段技术复审的 JCS 核心。

---

## 8. Phase H｜最少必要负责人集中裁定清单

详见 `docs/reviews/P02A_A04_D17_DECISION_MATRIX.md` 与 `experiments/evidence/p02a-a04-d17-closure/owner-decision-checklist.json`。核心仅需 **4 项** 最小裁定：
1. **`D-D17-01`（已有/最小授权实施）**：批准 Codex 签入 `only-script` Maven Wrapper 3.3.2（零 JAR，固定 Maven 3.9.9 + SHA-256）并补齐 `ENV-05` 证据（或备选：登记 Lab 阶段 Wrapper 正式例外）。
2. **`D-D17-02`（纯证据收口）**：接受 Phase C 对 4 项未打包且 `verify` 未执行的 `maven-site-plugin:3.12.1` 传递依赖许可证核验结论。
3. **`D-D17-03`（正式风险接受 + 发布门禁）**：批准**方案 A** 作为 A-04/M1 隔离回环 Lab 开发期基线，同时确立硬性发布与业务入口门禁（启用上传 API / 非回环暴露 / 发布前须另行授权执行方案 B 或 C 升级）。
4. **`D-D17-04`（技术记录确认）**：确认 `StrictJsonPrevalidator` 由 Jackson streaming 改为内部有界顺序扫描器的技术说明，不修改 WP-05 V0.2 冻结原件。
