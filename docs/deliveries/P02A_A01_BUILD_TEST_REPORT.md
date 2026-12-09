# P02a / A-01｜工具链准备、Maven 构建与自动化测试验收报告

`[Antigravity Pro/本机环境与构建验证] [P02a / A-01] [2f1892687c7defa011f04b03c3aff268c0ee2428]`

- **日期**：2026-12-08
- **仓库**：`https://github.com/zoujunh/OA-Knowledge-Lab.git`
- **实施分支**：`p02/implementation-20261208`
- **A-01 源码基线 Commit**：`2f1892687c7defa011f04b03c3aff268c0ee2428`（父级基线 `ccd6a0f691c2475e48ca69c1f35314b99704f7b4`）
- **正式授权依据**：`docs/DECISIONS.md` → `L-023`；负责人本轮专项授权（工具链准备、Maven 构建与自动化测试）

---

## A. 环境信息

| 检查项 | 实测结果 | 说明 / 校验结论 |
|---|---|---|
| **Windows 版本** | Windows 11 Enterprise（Build `22000.2176`，注册表 `ProductName=Windows 10 Enterprise`、`DisplayVersion=21H2`） | 本机实测 |
| **Git 版本** | `git version 2.51.0.windows.1` | 本机实测 |
| **JDK 发行版与精确版本** | Oracle JDK `17.0.12+8-LTS-286`（`Java(TM) SE Runtime Environment` / `Java HotSpot(TM) 64-Bit Server VM`） | 满足 `pom.xml` `[17,18)` 要求，未安装或替换系统 JDK |
| **JDK 实际路径** | `java.home = C:\Program Files\Java\jdk-17`（PATH 入口：`C:\Program Files\Common Files\Oracle\Java\javapath\java.exe` 与 `javac.exe`） | `java -version` 与 `javac -version` 均为 `17.0.12` |
| **`JAVA_HOME` 状态** | 系统环境原值为无效路径 `D:\CPU-Z\`（未修改系统级/用户级环境变量）；仅在 Maven 执行进程作用域内临时设置 `$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"` | 不污染系统环境变量 |
| **全局 Maven / Wrapper** | 未安装全局 `mvn`，仓库无 Maven Wrapper | 按任务书准备独立用户级 Maven |
| **独立 Maven 3.9.9 安装路径** | `C:\Users\sakura\AppData\Local\oa-knowledge-lab-tools\apache-maven-3.9.9`（可执行入口 `bin\mvn.cmd`） | 位于项目仓库目录之外 |
| **Maven 官方下载地址** | `https://archive.apache.org/dist/maven/maven-3/3.9.9/binaries/apache-maven-3.9.9-bin.zip`；校验文件 `https://archive.apache.org/dist/maven/maven-3/3.9.9/binaries/apache-maven-3.9.9-bin.zip.sha512` | Apache 官方永久归档 |
| **Maven SHA-512 校验结果** | 官方值与实测值均为 `8BEAC8D11EF208F1E2A8DF0682B9448A9A363D2AD13CA74AF43705549E72E74C9378823BF689287801CBBFC2F6EA9596201D19CCACFDFB682EE8A2FF4C4418BA` | **Match: True（100% 一致）** |
| **`mvn -version` 核验** | `Apache Maven 3.9.9 (8e8579a9e76f7d015ee5ec7bfcdc97d260186937)`；`Java version: 17.0.12, vendor: Oracle Corporation, runtime: C:\Program Files\Java\jdk-17` | 确认 Maven 实际使用 JDK 17.0.12 |

---

## B. 构建记录

- **工作目录**：`C:\Users\sakura\Desktop\OA Knowledge Lab\backend`
- **完整执行命令**：
  ```powershell
  $env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
  & "C:\Users\sakura\AppData\Local\oa-knowledge-lab-tools\apache-maven-3.9.9\bin\mvn.cmd" clean verify
  ```
- **开始时间**：`2026-12-08T02:18:11.503+08:00`
- **结束时间**：`2026-12-08T02:18:27.679+08:00`（总耗时 `16.18 s`，Maven 计时 `14.801 s`）
- **退出码**：`0`（`BUILD SUCCESS`）
- **编译与插件执行结果**：
  - `maven-clean-plugin:3.3.2:clean`：成功
  - `maven-enforcer-plugin:3.4.1:enforce (require-reproducible-toolchain)`：通过（Java `[17,18)` 与 Maven `[3.9.9]` 校验通过）
  - `maven-compiler-plugin`：主代码与测试代码全部编译通过，无修改源码
  - `maven-surefire-plugin:3.1.2:test`：20 项用例（10 个测试方法）全部通过
  - `maven-jar-plugin:3.3.0:jar` & `spring-boot-maven-plugin:3.2.5:repackage`：打包成功
- **构建产物清单（`backend/target/`，未提交 Git）**：
  - `backend/target/lab-backend-0.1.0.jar`（`19,779,117` bytes，SHA-256：`6AE2226A26D0FE77BBFCE843BBD067B0D79387749DC8A734AA07D196E5F24A63`）
  - `backend/target/lab-backend-0.1.0.jar.original`（`17,651` bytes，SHA-256：`289C6D29A172036722412159F922B5D5CB2328E34851B9326AC3B595C7408D34`）
- **独立清洁目录重复构建与 SHA-256 比对**：
  - 在独立清洁目录 `%TEMP%\oa-a01-clean-rebuild\backend`（基于 A-01 基线 `2f189268` 创建的 detached worktree）使用相同工具链再次执行 `mvn clean verify`（起止 `2026-12-08T02:24:31.108+08:00`～`02:24:39.461+08:00`，退出码 `0`，测试 `20/20 PASS`）。
  - 两次构建产出的 `lab-backend-0.1.0.jar` 与 `lab-backend-0.1.0.jar.original` SHA-256 **100% 一致**（详见 [REPRODUCIBLE_BUILD_SHA256.md](../../experiments/evidence/p02a-a01/REPRODUCIBLE_BUILD_SHA256.md)）。
- **完整构建原始日志与归档**：
  - 第 1 次构建完整日志：[build1_mvn_clean_verify.log](../../experiments/evidence/p02a-a01/build1_mvn_clean_verify.log)
  - 第 2 次清洁目录构建完整日志：[build2_clean_dir_mvn_clean_verify.log](../../experiments/evidence/p02a-a01/build2_clean_dir_mvn_clean_verify.log)

---

## C. 测试记录

- **Surefire 报告目录**：`backend/target/surefire-reports/`（已归档至 `experiments/evidence/p02a-a01/`）
  - [TEST-com.oaknowledgelab.backend.config.LabConfigurationGuardTest.xml](../../experiments/evidence/p02a-a01/TEST-com.oaknowledgelab.backend.config.LabConfigurationGuardTest.xml)
  - [TEST-com.oaknowledgelab.backend.web.LabWebTest.xml](../../experiments/evidence/p02a-a01/TEST-com.oaknowledgelab.backend.web.LabWebTest.xml)
- **总计统计**：**10 个测试方法 / 20 次实际 JUnit 执行**（含 `@ParameterizedTest` 展开）：
  - **执行总数**：`20`
  - **成功数**：`20`
  - **失败数**：`0`
  - **错误数**：`0`
  - **跳过数**：`0`

### 测试方法与用例明细

1. `LabConfigurationGuardTest`（6 个测试方法 / 13 次执行，耗时 `0.274 s`）：
   - `rejectsNonLoopbackAndChangedApiBase` — PASS (`0.174 s`)
   - `rejectsDatasourceConfigurationWithoutExposingItsValue(String)[1..2]` — PASS (`0.020 s` / `0.002 s`)
   - `rejectsImplicitProfileAndMixedProfiles` — PASS (`0.001 s`)
   - `rejectsMissingRandomOrInvalidPort(String)[1..7]` — PASS (`0.002 s` / `0.001 s` ×4 / `0.000 s` ×2)
   - `acceptsExplicitLabConfiguration` — PASS (`0.001 s`)
   - `rejectsUnconfirmedIdentityWithoutExposingItsValue` — PASS (`0.001 s`)
2. `LabWebTest`（4 个测试方法 / 7 次执行，耗时 `0.921 s`）：
   - `reportsOnlyBootstrapHealthAndUsesServerTraceId` — PASS (`0.215 s`)
   - `preservesTraceAcrossDispatchAndRestoresMdcOnFailure` — PASS (`0.003 s`)
   - `mapsServletErrorDispatchToSafeEnvelope(int, int, String)[1..4]` — PASS (`0.034 s` / `0.007 s` / `0.007 s` / `0.005 s`)
   - `hasNoLegacyOrBusinessRouteAndDirectErrorPathDoesNotTrustStatusAttributes` — PASS (`0.013 s`)

---

## D. 文件变化与历史文件保护核验

- **修改文件**：无（`backend/` 源码、`pom.xml`、P01-02 冻结文件、P01-03 数据集、WP-02～WP-09 均零修改）。
- **新增文件**：
  - `docs/deliveries/P02A_A01_BUILD_TEST_REPORT.md`（本报告）
  - `experiments/evidence/p02a-a01/build1_mvn_clean_verify.log`
  - `experiments/evidence/p02a-a01/build2_clean_dir_mvn_clean_verify.log`
  - `experiments/evidence/p02a-a01/TEST-com.oaknowledgelab.backend.config.LabConfigurationGuardTest.xml`
  - `experiments/evidence/p02a-a01/TEST-com.oaknowledgelab.backend.web.LabWebTest.xml`
  - `experiments/evidence/p02a-a01/REPRODUCIBLE_BUILD_SHA256.md`
- **构建产物排除情况**：`backend/.gitignore` 已配置 `/target/`，经 `git status --short` 核验，`backend/target/` 与 `C:\Users\sakura\.m2\repository` 均未进入 Git 暂存区或工作区变更列表。
- **三个历史受保护未跟踪文件 SHA-256 前后对比**：

| 文件路径 | 操作前 SHA-256 | 操作后 SHA-256 | 字节数 | 结果 |
|---|---|---|---|---|
| `P01-03-final-cumulative.patch` | `9583C1CA78680B3742479A392B4F1AC7EB51714A8C63474A21D71E8218EE9D93` | `9583C1CA78680B3742479A392B4F1AC7EB51714A8C63474A21D71E8218EE9D93` | 25,181 | **完全一致，未入提交** |
| `P01-03-final-fix2.patch` | `ACBEABFCDB17CD5BB8DF1C7610255F2BF9EC1D870E12979049794180269192F9` | `ACBEABFCDB17CD5BB8DF1C7610255F2BF9EC1D870E12979049794180269192F9` | 18,001 | **完全一致，未入提交** |
| `docs/reviews/P01_WP02_PHYSICAL_DATA_MODEL_INDEPENDENT_REVIEW.md` | `0367B074700F35C51587D2999149B1E45E718417E7ECB913E7095D67DECDAAD8` | `0367B074700F35C51587D2999149B1E45E718417E7ECB913E7095D67DECDAAD8` | 127,063 | **完全一致，未入提交** |

---

## E. 未执行事项（Not Run）

- **Spring Boot 服务启动**：`Not Run`
- **真实 HTTP 端到端测试**：`Not Run`
- **MySQL 连接 / 建库 / 账号 / DDL / DML**：`Not Run`
- **Ollama 安装与启动**：`Not Run`
- **模型下载与推理 / 外部付费 API**：`Not Run`
- **正式测试集 Gold / 受限 Vault 访问**：`Not Run`

---

## F. 当前状态

- **环境准备完成**：**是**（独立 Maven 3.9.9 官方 SHA-512 校验通过，JDK 17.0.12 进程级绑定验证通过，未改系统环境变量）。
- **已构建**：**是**（`mvn clean verify` exit code `0`，生成 `lab-backend-0.1.0.jar`）。
- **已测试**：**是**（10 个测试方法 / 20 次 JUnit 用例全部真实执行通过，`0` 失败、`0` 错误、`0` 跳过）。
- **已独立审查**：**否**（等待 ChatGPT 对本轮构建/测试证据开展独立复审）。
- **负责人最终验收**：**否**（待 ChatGPT 独立审查后由负责人最终决定）。

> 当前已按要求立即停止，未启动 Spring Boot 服务，未开展 A-02 数据库实施或任何未授权操作。

---

## G. 版本追踪与历史证据替代声明（2026-12-09）

- 本报告正文的 `20/20` 测试统计与 JAR SHA-256 仅对应历史源码基线 `2f1892687c7defa011f04b03c3aff268c0ee2428`（已被后续 `847472c6` 及 `L-024` 批准后的 `2483115dad6601e5011f3aa28a755b8bc6640a42` 替代），**不得**作为最新源码的构建测试结果。
- 基于最新源码基线 `2483115dad6601e5011f3aa28a755b8bc6640a42` 的全新 `mvn clean verify`（7 个测试类、82/82 PASS，其中 `LabWebTest` 22/22 PASS）及完整 SHA-256 证据清单，见 [P02A_A01_SECOND_REVIEW_DELIVERY.md](P02A_A01_SECOND_REVIEW_DELIVERY.md)。
