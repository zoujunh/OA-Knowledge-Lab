# P02a / A-01-RUN｜真实 Spring Boot 启动、HTTP 与负向配置验证报告

`[Antigravity Pro/本机运行环境与集成测试] [P02a / A-01-RUN] [2f1892687c7defa011f04b03c3aff268c0ee2428]`

- **日期**：2026-12-08
- **仓库**：`https://github.com/zoujunh/OA-Knowledge-Lab.git`
- **实施分支**：`p02/implementation-20261208`
- **A-01 已验收源码 Commit**：`2f1892687c7defa011f04b03c3aff268c0ee2428`（`backend/` 零修改）
- **A-01 构建验收 Commit**：`4631fb5fdd7e1918813976f5e788a331042bad5d`
- **任务边界**：仅执行已验收 A-01 后端的真实 Spring Boot 启动、Tomcat HTTP 验证、负向启动拒绝与停止重启验证；不属于 WP-07 `A-02` 数据库实施任务。

---

## 1. 环境版本与前置核验

- **Windows 版本**：Windows 11 Enterprise（Build `22000.2176`）
- **JDK**：Oracle JDK `17.0.12+8-LTS-286`（`<JDK17_HOME>`；未修改系统级/用户级 `JAVA_HOME` 或 `PATH`）
- **Maven**：Apache Maven `3.9.9`（`<LOCAL_TOOLS>/apache-maven-3.9.9`）
- **启动前端口核验**：`Get-NetTCPConnection -LocalPort 18080` 返回为空（IPv4 与 IPv6 均无监听、无占用进程）；无其他运行中的 `java.exe`/`javaw.exe` 进程。
- **配置隔离核验**：仅在临时子进程作用域提供 `SPRING_PROFILES_ACTIVE=lab`、`OA_LAB_RUNTIME_IDENTITY=isolated-lab`、`OA_LAB_HTTP_PORT=18080`，未修改任何系统环境变量或正式配置文件。

---

## 2. 真实启动、监听与停止/重启验证

- **脱敏启动命令**：
  ```text
  <JDK17_HOME>\bin\java.exe -jar <REPO_ROOT>\backend\target\lab-backend-0.1.0.jar
  ```
  （临时进程环境变量：`SPRING_PROFILES_ACTIVE=lab`、`OA_LAB_RUNTIME_IDENTITY=isolated-lab`、`OA_LAB_HTTP_PORT=18080`）

| 轮次 | 进程 PID | 实际监听地址（`Get-NetTCPConnection -State Listen`） | 归属 PID 核验 | 通配/公网监听 | 精确停止与端口释放核验 | 脱敏启动日志 |
|---|---:|---|---|---|---|---|
| **轮次 1（首次启动）** | `2144` | `127.0.0.1:18080` | `OwningProcess == 2144`（一致） | **无**（无 `0.0.0.0` / `::`） | `Stop-Process -Id 2144` 退出；`Get-Process -Id 2144` 不存在；`ListenCount == 0` | [startup_run1_sanitized.log](../../experiments/evidence/p02a-a01-run/startup_run1_sanitized.log) |
| **轮次 2（同配置重启）** | `20996`（`!= 2144`） | `127.0.0.1:18080` | `OwningProcess == 20996`（一致） | **无**（无 `0.0.0.0` / `::`） | 再次健康探针 `200 UP`；`Stop-Process -Id 20996` 退出；`ListenCount == 0`（仅剩已关闭客户端 `TimeWait` `OwningProcess=0`） | [startup_run2_sanitized.log](../../experiments/evidence/p02a-a01-run/startup_run2_sanitized.log) |

> **边界声明**：启动成功仅证明 A-01 bootstrap 骨架与嵌入式 Tomcat 在隔离配置下可正常启停，**不表示**数据库、模型或业务接口已就绪。

---

## 3. 真实 Tomcat HTTP 测试矩阵（`HTTP-01～HTTP-10`，全部 PASS）

以下全部为针对真实 Tomcat `http://127.0.0.1:18080`（PID `2144`）的**真实 HTTP 请求与响应实测**，完整脱敏 JSON 见 [http_test_results_sanitized.json](../../experiments/evidence/p02a-a01-run/http_test_results_sanitized.json)。

| 编号 | 请求方法与路径 | 实测 HTTP 状态码 | 实测响应头 `X-Trace-Id` | 实测响应体（摘要/完整 JSON） | 结果 |
|---|---|---|---|---|---|
| `HTTP-01`～`05` | `GET /api/lab/v1/health` | `200` | `2a5f4128-e096-41eb-a5ac-aacda257c09b` | `{"data":{"status":"UP","scope":"bootstrap"},"traceId":"2a5f4128-e096-41eb-a5ac-aacda257c09b","success":true}`（`success=true`、`scope=bootstrap`、`traceId` 非空且与 `X-Trace-Id` 一致） | **PASS** |
| `HTTP-06` | `GET /api/lab/v1/health`（携带伪造 `X-Trace-Id: client-forged-trace-id-001`） | `200` | `d8ecb7f0-ab52-4c64-a34c-56bd7ff07060` | 服务端拒绝采用客户端伪造值，生成全新 `traceId` `d8ecb7f0-ab52-4c64-a34c-56bd7ff07060` | **PASS** |
| `HTTP-07` | `GET /api/lab/v1/non-existent-route` 及 `GET /api/v1/health` | `404` / `404` | `0b6d9a6a-...` / `caa1e31e-...` | `{"error":{"code":"NOT_FOUND_OR_NOT_VISIBLE","message":"Resource not found","details":{}},"traceId":"...","success":false}` | **PASS** |
| `HTTP-08` | `GET /error`（直接访问错误路径） | `404` | `696c370f-afe0-4c4b-ac96-3ea9bd293937` | `{"error":{"code":"NOT_FOUND_OR_NOT_VISIBLE","message":"Resource not found","details":{}},"traceId":"696c370f-afe0-4c4b-ac96-3ea9bd293937","success":false}` | **PASS** |
| `HTTP-09` | 连续 3 次 `GET /api/lab/v1/health` | `200` × 3 | `8d018e94-...`、`34ea6027-...`、`d52abeac-...` | 3 次响应 `traceId` 两两互不相同，均为独立生成 UUID | **PASS** |
| `HTTP-10` | `POST /api/lab/v1/health`（真实 Tomcat 错误分派）及 `404`/`/error` 检查 | `400` | `d43b6ea8-424e-4ae3-bc50-66d74b784c83` | `{"error":{"code":"VALIDATION_ERROR","message":"Invalid request","details":{}},"traceId":"d43b6ea8-424e-4ae3-bc50-66d74b784c83","success":false}`；**不含任何异常类名、Java 堆栈或本机路径** | **PASS** |

（补充：重启轮次 2 PID `20996` 复测 `GET /api/lab/v1/health` 返回 `200`，`traceId=a8aec7e9-90a5-49c3-9996-452ed23cde00`，`success=true`，`scope=bootstrap`。）

---

## 4. 负向启动测试（`NEG-01～NEG-07`，7/7 PASS）

每次使用独立临时 `java -jar` 进程执行，不修改正式配置文件，零真实数据库连接。完整脱敏日志见 [negative_startup_results_sanitized.log](../../experiments/evidence/p02a-a01-run/negative_startup_results_sanitized.log)。

| 编号 | 注入错误配置 | 退出码 | Tomcat 是否启动 | 实测拒绝原因（`LabConfigurationGuard`） | 结果 |
|---|---|---:|---|---|---|
| `NEG-01` | 缺少 `lab` profile | `1` | `False`（容器创建前拒绝） | `Lab configuration rejected: the only active profile must be lab` | **PASS** |
| `NEG-02` | 缺少 Lab 标识（`OA_LAB_RUNTIME_IDENTITY=""`） | `1` | `False`（容器创建前拒绝） | `Lab configuration rejected: missing or unsupported setting: lab.runtime.identity` | **PASS** |
| `NEG-03` | 错误 Lab 标识（`wrong-identity`） | `1` | `False`（容器创建前拒绝） | `Lab configuration rejected: missing or unsupported setting: lab.runtime.identity`（未泄露错误输入值） | **PASS** |
| `NEG-04` | 非回环地址（`--server.address=0.0.0.0`） | `1` | `False`（容器创建前拒绝） | `Lab configuration rejected: missing or unsupported setting: server.address` | **PASS** |
| `NEG-05` | 缺少端口（`OA_LAB_HTTP_PORT=""`） | `1` | `False`（容器创建前拒绝） | `Lab configuration rejected: server.port must be an explicit TCP port from 1 to 65535` | **PASS** |
| `NEG-06` | 非法端口（`OA_LAB_HTTP_PORT="0"`） | `1` | `False`（容器创建前拒绝） | `Lab configuration rejected: server.port must be an explicit TCP port from 1 to 65535` | **PASS** |
| `NEG-07` | 数据源配置意外出现（临时 `SPRING_DATASOURCE_URL`） | `1` | `False`（容器创建前拒绝） | `Lab configuration rejected: data source settings are outside the A-01 scope`（零 DB 连接，未泄露 URL） | **PASS** |

---

## 5. 三类证据严格区分

| 证据类别 | 覆盖内容 | 来源与状态 |
|---|---|---|
| **真实 HTTP / 容器证据** | 本报告 §2～§4：真实 Tomcat 启停、`127.0.0.1:18080` 监听与 PID 核验、`HTTP-01～10`、重启复测、`NEG-01～07` | **本轮实测通过**（`10/10` HTTP + `7/7` 负向启动） |
| **MockMvc / JUnit 单元测试证据** | `LabConfigurationGuardTest`（13 次执行）与 `LabWebTest`（7 次执行） | 已于 `4631fb5fdd7e1918813976f5e788a331042bad5d` 实测通过（`20/20`） |
| **静态检查证据** | POM XML 解析、配置模板敏感模式扫描、两次清洁目录 JAR SHA-256 比对 | 已于 `2f189268` 与 `4631fb5f` 完成 |

---

## 6. 未执行事项（Not Run）与已知风险

- **未执行事项（Not Run）**：
  - `WP-07 A-02`（MySQL 独立库、Schema/DDL 迁移、事务与锁序）：`Not Run`
  - `A-03～A-13`、业务 API（`API-01～API-21`）：`Not Run`
  - Ollama 安装/启动、Embedding 模型下载与推理、外部付费 API：`Not Run`
  - 正式测试集 Gold / 受限 Vault 访问：`Not Run`
- **已知风险**：
  - 本机系统全局 `JAVA_HOME` 仍保持历史无效值 `D:\CPU-Z\`（本轮严格遵守边界未改系统环境变量）；后续运行仍需在受控进程内显式指定 JDK 17。
  - 当前 `18080` 端口仅完成单实例 HTTP 探针与启停验证，不代表数据库、并发锁或业务认证已就绪。

---

## 7. HTTP 405 定向修复回归验证（2026-12-08）

针对 ChatGPT 独立审查指出的 `LabErrorController` 将 HTTP `405/406/413/415` 误映射为 HTTP `400` 问题，已完成最小范围修复（[LabErrorController.java](../../backend/src/main/java/com/oaknowledgelab/backend/web/LabErrorController.java) 与 [LabWebTest.java](../../backend/src/test/java/com/oaknowledgelab/backend/web/LabWebTest.java)）及全量回归验证，详细修复说明与冻结契约核对见 [P02A_A01_HTTP_405_FIX_REPORT.md](../reviews/P02A_A01_HTTP_405_FIX_REPORT.md)。

- **错误码契约对齐说明**：经只读核对 P01-02 V0.2.7（`0bc14643f50d946971715ecdc9349a59d7d65605`）与 WP-03 V0.3（`docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md` §2.7），冻结契约未定义 `METHOD_NOT_ALLOWED`、`NOT_ACCEPTABLE`、`PAYLOAD_TOO_LARGE`、`UNSUPPORTED_MEDIA_TYPE`，仅定义 `VALIDATION_ERROR`、`NOT_FOUND_OR_NOT_VISIBLE`、`INTERNAL_ERROR`。因此本次保持 `error.code = "VALIDATION_ERROR"` 与统一 `ApiResponse.Failure` 响应结构不变，仅将 HTTP 响应状态码修正为 `405` / `406` / `413` / `415`。
- **Maven 自动化测试回归**：在 `backend/` 执行 `mvn clean verify`（`JAVA_HOME=<JDK17_HOME>`、Maven `3.9.9`），退出码 `0`、`BUILD SUCCESS`，合计 `23/23` PASS（`LabConfigurationGuardTest` 13 次 + `LabWebTest` 10 次，覆盖 `400/404/405/406/413/415/500` 参数化测试）。证据见 [mvn_clean_verify_sanitized.log](../../experiments/evidence/p02a-a01-run-fix/mvn_clean_verify_sanitized.log)。
- **真实 Tomcat 启动与端口生命周期**：PID `29768` 仅监听 `127.0.0.1:18080`（`OwningProcess=29768`，无通配监听）；测试完成后经 `Stop-Process -Id 29768` 精确停止，复核 `ProcessExists=False` 且 `PostStopListenCount=0`。证据见 [startup_and_port_lifecycle_sanitized.log](../../experiments/evidence/p02a-a01-run-fix/startup_and_port_lifecycle_sanitized.log)。
- **真实 Tomcat HTTP 回归（`HTTP-01～HTTP-07`，全部 PASS）**：
  - `HTTP-01`：`GET /api/lab/v1/health` -> `200`（`success=true`、`scope=bootstrap`、`traceId=4d8c6154-2591-44a9-a361-32a3e9fa13ab`）。
  - `HTTP-02`：`POST /api/lab/v1/health` -> **`405`**（不再返回 `400`），`error.code="VALIDATION_ERROR"`、`error.message="Method not allowed"`、`error.details={}`、`traceId=47337958-578c-4f02-8a43-53c6815d8f2f`，无异常类名/堆栈/本机路径泄露。
  - `HTTP-03`：`GET /api/lab/v1/non-existent-route` 与 `GET /api/v1/health` -> `404`（`NOT_FOUND_OR_NOT_VISIBLE`）。
  - `HTTP-04`：`GET /error` -> `404`（`NOT_FOUND_OR_NOT_VISIBLE`）。
  - `HTTP-05`：`GET /api/lab/v1/health`（携带 `X-Trace-Id: client-forged-trace-id-001`）-> `200`，服务端拒绝伪造值并生成新 UUID `21bcc253-1aff-4a9e-97c0-fc3874daca8a`。
  - `HTTP-06`：连续 3 次 `GET /api/lab/v1/health` -> `200` × 3，3 个 `traceId` 互不相同。
  - `HTTP-07`：`PUT /api/lab/v1/health` 与 `DELETE /api/lab/v1/health` -> 均返回 `405`（`VALIDATION_ERROR`、`Method not allowed`），安全信封与 `traceId` 一致。
  - 完整脱敏 JSON 见 [http_regression_results_sanitized.json](../../experiments/evidence/p02a-a01-run-fix/http_regression_results_sanitized.json)。
- **负向启动回归（`NEG-01～NEG-07`，7/7 PASS）**：全部 `ExitCode=1`、`TomcatStarted=False`，证据见 [negative_startup_results_sanitized.log](../../experiments/evidence/p02a-a01-run-fix/negative_startup_results_sanitized.log)。

`P02a / A-01-RUN — FIX COMPLETED — WAITING FOR CHATGPT INDEPENDENT REVIEW`

---

## 8. 版本追踪与历史证据替代声明（2026-12-09，基于 L-024 与 `2483115`）

- 本报告第 1～6 节对应历史源码 `2f189268`（`405 -> 400 VALIDATION_ERROR`），第 7 节对应历史源码 `847472c6`（`23/23` 测试与 `405 -> VALIDATION_ERROR`），**均已过期，不得继续作为当前 `L-024` 批准后最新源码的验证证据**。
- 依据已批准的 `L-024` 决策及源码基线 `2483115dad6601e5011f3aa28a755b8bc6640a42`，最新 HTTP 错误映射已更新为：`400 -> VALIDATION_ERROR`、`404 -> NOT_FOUND_OR_NOT_VISIBLE`、`405 -> METHOD_NOT_ALLOWED`、`406 -> NOT_ACCEPTABLE`、`413 -> PAYLOAD_TOO_LARGE`、`415 -> UNSUPPORTED_MEDIA_TYPE`、`其他 -> INTERNAL_ERROR`。
- 基于 `2483115dad6601e5011f3aa28a755b8bc6640a42` 重新执行的 `mvn clean verify`（`82/82` PASS）与真实 Tomcat HTTP 回归结果（`405 -> METHOD_NOT_ALLOWED` 含 `Allow: GET`、`406 -> NOT_ACCEPTABLE`；`413/415` 真实容器受限说明），见 [P02A_A01_SECOND_REVIEW_DELIVERY.md](P02A_A01_SECOND_REVIEW_DELIVERY.md)。
