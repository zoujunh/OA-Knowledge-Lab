# P02a / A-01 第二轮整改与证据闭环正式交付报告

`[Antigravity Pro / 总体协调与独立运行验证] [P02a / A-01 第二轮证据闭环] [2483115dad6601e5011f3aa28a755b8bc6640a42]`

---

## 1. 工作目标

依据 ChatGPT（03）在 GitHub PR #8（Review ID `6260187281`）的审查意见及 `L-024` 正式批准的 HTTP 传输错误映射方案，在固定源码基线 `2483115dad6601e5011f3aa28a755b8bc6640a42` 上重新完成 Maven 构建、JUnit 全量测试、真实 Tomcat HTTP 回归、负向启动拒绝与端口生命周期验证，并修正历史报告版本追踪关系，使 A-01 达到可提交 ChatGPT 第二轮独立复审的状态。

> **关于 PR #8 Review ID `6260187281` 的读取边界说明**：本机未安装 `gh` CLI 且内置浏览器未登录 GitHub，无法直接通过 GitHub API 拉取 `6260187281` 原文；本轮依据任务书列明的全部技术核验要求、远端 `2483115dad6601e5011f3aa28a755b8bc6640a42` 实际源码与 `L-024` 正式决策执行闭环验证。

---

## 2. 实际执行内容

1. 基于 `2483115dad6601e5011f3aa28a755b8bc6640a42` 创建独立 Git Worktree 及整改分支 `fix/p02a-a01-r2-evidence-closure`（原主工作区 `review/p02a-a02-independent-review` 及其未提交/未跟踪文件 100% 保持原样）。
2. 在独立 Worktree 中使用 Oracle JDK `17.0.12` 与 Apache Maven `3.9.9` 重新执行 `mvn clean verify`，编译 13 个主源码文件与 7 个测试源码文件并运行全部 7 个测试类。
3. 使用本轮全新构建的 `lab-backend-0.1.0.jar`（SHA-256 `6CD06D6F61E7121E6FCFE2367605F15CF683599ADF65106F3543BE3997304D2E`）在隔离 Lab 配置下启动真实嵌入式 Tomcat（`127.0.0.1:18080`），完成真实 HTTP 回归与精确停止/端口释放核验。
4. 使用同一 `lab-backend-0.1.0.jar` 完成 7 项负向启动配置拒绝验证（`NEG-01～NEG-07`）。
5. 为历史 A-01 报告追加版本追踪与替代声明（保留历史原文），归档脱敏日志、Surefire XML 及完整 SHA-256 清单。

---

## 3. 本轮涉及的源码和文档修改

- **Java 源码与 SQL 修改**：**无（0 修改）**。`2483115dad6601e5011f3aa28a755b8bc6640a42` 中的 `LabErrorController.java` 与 `LabWebTest.java` 已实现 `L-024` 批准的新映射，本轮直接验证该固定源码版本。
- **文档与证据归档修改**：
  - 修改（仅尾部追加版本追踪声明）：`docs/deliveries/P02A_A01_BUILD_TEST_REPORT.md`
  - 修改（仅尾部追加版本追踪声明）：`docs/deliveries/P02A_A01_HTTP_RUNTIME_VERIFICATION.md`
  - 修改（仅尾部追加版本追踪声明）：`docs/reviews/P02A_A01_HTTP_405_FIX_REPORT.md`
  - 新增：`docs/deliveries/P02A_A01_SECOND_REVIEW_DELIVERY.md`（本报告）
  - 新增：`experiments/evidence/p02a-a01-r2/`（共 12 个证据与清单文件）

---

## 4. 修改前后的差异

| 维度 | 历史基线（`2f189268` / `847472c6`） | 当前验证基线（`2483115dad6601e5011f3aa28a755b8bc6640a42`） |
|---|---|---|
| `405` 错误码 | `VALIDATION_ERROR` | **`METHOD_NOT_ALLOWED`**（`L-024` 批准） |
| `406` 错误码 | `VALIDATION_ERROR` | **`NOT_ACCEPTABLE`**（`L-024` 批准） |
| `413` 错误码 | `VALIDATION_ERROR` | **`PAYLOAD_TOO_LARGE`**（`L-024` 批准） |
| `415` 错误码 | `VALIDATION_ERROR` | **`UNSUPPORTED_MEDIA_TYPE`**（`L-024` 批准） |
| Maven JUnit 范围 | `20/20`（`2f189268`）或 `23/23`（`847472c6`） | **`82/82`**（7 个测试类全量执行，其中 `LabWebTest` **22/22**） |
| 历史报告声明 | 易与最新源码混淆 | 已明确标注历史统计仅归属旧 SHA，不再冒充当前结果 |

---

## 5. 当前 Git 分支及 Commit SHA

- **独立整改分支**：`fix/p02a-a01-r2-evidence-closure`
- **固定源码基线 Commit**：`2483115dad6601e5011f3aa28a755b8bc6640a42`
- **PR #8 Base / Head 保留**：保留 `fix/p02a-chatgpt-review-r1`（`2483115dad6601e5011f3aa28a755b8bc6640a42`）及 PR #8 原有历史不改；本交付 Commit SHA 于推送后在最终回执及新 Draft PR 中固定。

---

## 6. Maven 构建结果

- **工具链**：Oracle JDK `17.0.12`（`C:\Program Files\Java\jdk-17`）+ Apache Maven `3.9.9`（独立用户级目录）
- **命令**：`mvn clean verify`（`backend/`）
- **结果**：**`BUILD SUCCESS`**（Exit Code `0`，耗时 `14.204 s`）
- **Enforcer**：`RequireJavaVersion [17,18)` PASSED，`RequireMavenVersion [3.9.9]` PASSED
- **脱敏构建日志**：[mvn_clean_verify_sanitized.log](../../experiments/evidence/p02a-a01-r2/mvn_clean_verify_sanitized.log)

---

## 7. JUnit 测试统计（Surefire XML 实测逐类汇总）

| 测试类 | Tests | Failures | Errors | Skipped | 耗时 (s) | Surefire XML |
|---|---:|---:|---:|---:|---:|---|
| `LabConfigurationGuardTest` | 13 | 0 | 0 | 0 | 0.357 | [XML](../../experiments/evidence/p02a-a01-r2/TEST-com.oaknowledgelab.backend.config.LabConfigurationGuardTest.xml) |
| `ControlPlaneTest` | 16 | 0 | 0 | 0 | 0.446 | [XML](../../experiments/evidence/p02a-a01-r2/TEST-com.oaknowledgelab.backend.persistence.ControlPlaneTest.xml) |
| `JdbcControlStoreTest` | 13 | 0 | 0 | 0 | 2.138 | [XML](../../experiments/evidence/p02a-a01-r2/TEST-com.oaknowledgelab.backend.persistence.JdbcControlStoreTest.xml) |
| `LabVerifiedConnectionsTest` | 2 | 0 | 0 | 0 | 0.118 | [XML](../../experiments/evidence/p02a-a01-r2/TEST-com.oaknowledgelab.backend.persistence.LabVerifiedConnectionsTest.xml) |
| `LockPlanTest` | 6 | 0 | 0 | 0 | 0.046 | [XML](../../experiments/evidence/p02a-a01-r2/TEST-com.oaknowledgelab.backend.persistence.LockPlanTest.xml) |
| `OutboxDeliveryTest` | 10 | 0 | 0 | 0 | 0.137 | [XML](../../experiments/evidence/p02a-a01-r2/TEST-com.oaknowledgelab.backend.persistence.OutboxDeliveryTest.xml) |
| `LabWebTest` | **22** | 0 | 0 | 0 | 1.184 | [XML](../../experiments/evidence/p02a-a01-r2/TEST-com.oaknowledgelab.backend.web.LabWebTest.xml) |
| **合计** | **82** | **0** | **0** | **0** | **4.426** | **全部实测通过** |

> 说明：`LabWebTest` 的 22 次执行中，MockMvc `mapsServletErrorDispatchToSafeEnvelope` 覆盖 `400/404/405/406/413/415` 及 12 种未明确支持状态（`401/403/409/422/423/429/500/502/503/418/599/200 -> 500 INTERNAL_ERROR`）；MockMvc 证据不冒充真实 Tomcat 容器验证。

---

## 8. 真实 Tomcat HTTP 测试结果

使用 `2483115` 构建的 `lab-backend-0.1.0.jar` 在 `127.0.0.1:18080`（`PID=30536`）实测，原始报文见 [http_regression_sanitized.txt](../../experiments/evidence/p02a-a01-r2/http_regression_sanitized.txt)：

| 用例 | 请求 | 实测状态 | 关键响应头 | 实测 `error.code` / 结果 | 是否符合预期 |
|---|---|---:|---|---|---|
| `HTTP-01` | `GET /api/lab/v1/health` | `200` | `X-Trace-Id: 9ce2faa8-...` | `success=true`, `status=UP`, `scope=bootstrap`, `traceId` 头体一致 | **PASS** |
| `HTTP-02` | `GET /api/lab/v1/health`（伪造 `X-Trace-Id`） | `200` | `X-Trace-Id: 2872897a-...` | 拒绝客户端伪造值，服务端生成新 UUID | **PASS** |
| `HTTP-03` | 连续 2 次 `GET /api/lab/v1/health` | `200` × 2 | `860594ce-...` / `2bba467e-...` | 各自生成独立 UUID | **PASS** |
| `HTTP-04` | `GET /api/lab/v1/non-existent-route` | `404` | `X-Trace-Id: 6bee144a-...` | `NOT_FOUND_OR_NOT_VISIBLE` | **PASS** |
| `HTTP-05` | `GET /api/v1/health`（旧路径） | `404` | 无 `Location` | `NOT_FOUND_OR_NOT_VISIBLE` | **PASS** |
| `HTTP-06` | `GET /error`（直接访问） | `404` | `X-Trace-Id: 77ab2a3c-...` | `NOT_FOUND_OR_NOT_VISIBLE` | **PASS** |
| `HTTP-07a/b/c` | `POST`/`PUT`/`DELETE /api/lab/v1/health` | **`405`** | **`Allow: GET`** | **`METHOD_NOT_ALLOWED`**，无异常/堆栈/路径泄露 | **PASS** |
| `HTTP-08` | `GET /api/lab/v1/health`（`Accept: application/xml`） | **`406`** | **`Accept: application/json`** | **`NOT_ACCEPTABLE`**，`traceId` 头体一致 | **PASS** |
| `HTTP-09` | `POST /api/lab/v1/health`（`Content-Type: application/xml`） | `405` | `Allow: GET` | **受限验证（真实容器未触发 `415`）**：A-01 仅暴露 `GET` 探针，Spring MVC 先行拦截 `POST` 返回 `405`；`415` 映射由 `LabWebTest` MockMvc ERROR dispatch 覆盖 | **受限验证** |
| `HTTP-10` | `POST /api/lab/v1/health`（~3MB JSON Body） | `405` | `Allow: GET` | **受限验证（真实容器未触发 `413`）**：同上，A-01 无 `POST`/上传端点，容器在路由阶段返回 `405`；`413` 映射由 `LabWebTest` MockMvc ERROR dispatch 覆盖 | **受限验证** |

---

## 9. 启动、停止与负向配置验证

- **启动监听核验**：`Get-NetTCPConnection -LocalPort 18080 -State Listen` 实测仅监听 `127.0.0.1:18080`（`OwningProcess=30536`，无 `0.0.0.0` 或 `::`）。
- **停止与端口释放**：执行 `Stop-Process -Id 30536` 后，`ProcessExists=False` 且 `PostStopListenCount=0`（端口完全释放）。
- **负向启动拒绝（`NEG-01～NEG-07`，7/7 PASS）**：缺少 `lab` profile、空/错误 `lab.runtime.identity`、非回环 `server.address=0.0.0.0`、空/0 端口、意外 `SPRING_DATASOURCE_URL` 均在 Tomcat 启动前被 `LabConfigurationGuard` 拒绝（`ExitCode=1`、`TomcatStarted=False`）。详见 [negative_startup_sanitized.txt](../../experiments/evidence/p02a-a01-r2/negative_startup_sanitized.txt)。

---

## 10. SHA-256 证据清单

完整清单见 [SHA256_MANIFEST.md](../../experiments/evidence/p02a-a01-r2/SHA256_MANIFEST.md)：
- `lab-backend-0.1.0.jar`：`6CD06D6F61E7121E6FCFE2367605F15CF683599ADF65106F3543BE3997304D2E`
- `lab-backend-0.1.0.jar.original`：`A244EBC4AAC027533745276E3E9C2E3A8181391E0E9E7A6777A951C34F778C7F`
- `mvn_clean_verify_sanitized.log`：`B2E385EAFFEF2870C89FD9160B1B61621D11E020D2785C0056B7886B942F2094`
- `tomcat_startup_sanitized.log`：`9890E62F74E056E6D3D6442BADFF454FE51B163623C1AA624E56050941B88148`
- `http_regression_sanitized.txt`：`91515985035F5F8310244F51731CB1F80D3B2FE83920742AD009962072D022B8`
- `negative_startup_sanitized.txt`：`DEB88E0592C1E048F12F2B53A2931ECC6191F6E5596A6380263EC9051EDEDB01`
- 7 份 Surefire XML 哈希见 `SHA256_MANIFEST.md`。

---

## 11. 未完成事项

- 真实 Tomcat 容器中的 `413 PAYLOAD_TOO_LARGE` 与 `415 UNSUPPORTED_MEDIA_TYPE` 实际触发（因 A-01 仅暴露 `GET /api/lab/v1/health`，当前为受限验证，待后续包含 `POST` 写接口的阶段再补充容器实测）。
- GitHub PR #8 Review ID `6260187281` 原始网页全文直读（本机无 `gh` CLI 且浏览器未登录）。
- `WP-07 A-02` 真实 MySQL 8.4 连接/迁移/并发测试（`G0-06 = NOT AUTHORIZED`，本轮未执行）。
- ChatGPT（03）第二轮独立审查及负责人最终验收。

---

## 12. 已知风险

1. 本机系统级 `JAVA_HOME` 仍为无效路径 `D:\CPU-Z\`（本轮未修改系统环境变量，仅在受控进程内绑定 JDK 17）。
2. A-01 仅含 `GET /api/lab/v1/health` 探针，真实容器的 `413/415` 路径依赖 `LabErrorController` 的 ERROR dispatch 逻辑与 `LabWebTest` MockMvc 覆盖。

---

## 13. 最终状态

- **代码已验证版本**：`2483115dad6601e5011f3aa28a755b8bc6640a42`
- **Maven `clean verify` 与 JUnit**：`82/82` PASS
- **真实 Tomcat HTTP & 负向启动**：核心路径与 `405/406` 实测 PASS，`413/415` 受限验证，`NEG-01～07` 7/7 PASS
- **独立审查状态**：**等待 ChatGPT（03）第二轮独立审查（不代表已独立审查通过或负责人最终验收通过）**
