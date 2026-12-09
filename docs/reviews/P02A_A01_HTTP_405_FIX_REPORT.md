# P02a / A-01-RUN｜HTTP 405 最小修复与回归验证报告

`[Antigravity Pro/P02a A-01-RUN 定向修复] [P02a / A-01-RUN] [bfe00645063ad279285b537f94a6632b88902d73]`

- **日期**：2026-12-08
- **仓库**：`https://github.com/zoujunh/OA-Knowledge-Lab.git`
- **实施分支**：`p02/implementation-20261208`
- **修复前基线 Commit**：`bfe00645063ad279285b537f94a6632b88902d73`
- **任务边界**：仅针对 ChatGPT 独立审查指出的 `LabErrorController` HTTP `405/406/413/415` 状态码误映射问题执行最小代码修复、MockMvc 测试补充及真实 Tomcat HTTP / 负向启动回归；不涉及 `A-02`、MySQL、Ollama、Gold/Vault 或任何业务接口开发。

---

## 1. 问题描述与修复前后差异

### 1.1 问题根因

在修复前基线（`bfe00645`）中，`LabErrorController.classify(HttpServletRequest)` 将 Servlet 错误状态码 `400, 405, 406, 413, 415` 统一映射到 `HttpStatus.BAD_REQUEST`（`400`），导致真实 Tomcat 对 `POST /api/lab/v1/health` 等不被允许的 HTTP 方法错误返回 `400` 而非 `405`，且 `LabWebTest` 原先将 `405` 断言为 `400`。

### 1.2 冻结 API 契约核对说明（错误码对齐）

经只读检索 P01-02 冻结基线（`0bc14643f50d946971715ecdc9349a59d7d65605`）及 WP-03 V0.3（`docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md` §2.7 通用错误语义表），冻结契约中**未定义** `METHOD_NOT_ALLOWED`、`NOT_ACCEPTABLE`、`PAYLOAD_TOO_LARGE`、`UNSUPPORTED_MEDIA_TYPE` 错误码，仅定义了 `VALIDATION_ERROR`、`NOT_FOUND_OR_NOT_VISIBLE`、`INTERNAL_ERROR` 等通用错误码。

依据本次任务要求（"如果冻结契约没有定义某个错误码，优先保持现有错误码和响应结构，仅修正 HTTP 状态码，并在报告中说明"）：
- 保持 `error.code = "VALIDATION_ERROR"` 与 `ApiResponse.Failure`（`success`、`error.code`、`error.message`、`error.details`、`traceId`）统一结构不变；
- 仅修正 HTTP 响应状态码及安全静态 `error.message`：

| Servlet 错误状态 | 修复前 HTTP / code | 修复后 HTTP / code | 静态 `error.message` |
|---:|---|---|---|
| `400` | `400` / `VALIDATION_ERROR` | `400` / `VALIDATION_ERROR` | `Invalid request` |
| `405` | `400` / `VALIDATION_ERROR` | **`405`** / `VALIDATION_ERROR` | `Method not allowed` |
| `406` | `400` / `VALIDATION_ERROR` | **`406`** / `VALIDATION_ERROR` | `Not acceptable` |
| `413` | `400` / `VALIDATION_ERROR` | **`413`** / `VALIDATION_ERROR` | `Payload too large` |
| `415` | `400` / `VALIDATION_ERROR` | **`415`** / `VALIDATION_ERROR` | `Unsupported media type` |
| `404` | `404` / `NOT_FOUND_OR_NOT_VISIBLE` | `404` / `NOT_FOUND_OR_NOT_VISIBLE` | `Resource not found` |
| 其他 | `500` / `INTERNAL_ERROR` | `500` / `INTERNAL_ERROR` | `Request could not be completed` |

### 1.3 源码与测试最小差异

1. `backend/src/main/java/com/oaknowledgelab/backend/web/LabErrorController.java`：将 `case 400, 405, 406, 413, 415` 拆分为 5 个独立分支，分别返回对应 `HttpStatus`（`400/405/406/413/415`）及静态安全提示。
2. `backend/src/test/java/com/oaknowledgelab/backend/web/LabWebTest.java`：
   - 更新 `@CsvSource` 为 `400,400`、`404,404`、`405,405`、`406,406`、`413,413`、`415,415`、`500,500` 共 7 组参数化用例；
   - 在错误属性中注入合成敏感消息与本机路径模式（`synthetic-sensitive-message C:\Users\synthetic\secret.txt` 与 `RuntimeException("synthetic-sensitive-cause")`）；
   - 对每组状态码均校验：HTTP 状态码、`$.success == false`、`$.error.code`、非空 `$.error.message`、`$.error.details` 为空、`$.data` 不存在、`$.traceId` 与 `X-Trace-Id` 响应头及合法 UUID 一致，且不泄露异常类名、堆栈、合成敏感消息或本机路径。

---

## 2. 实际执行事实

- **工具链**：Oracle JDK `17.0.12+8-LTS-286`（进程内临时指定 `JAVA_HOME=<JDK17_HOME>`）+ Apache Maven `3.9.9`（`<LOCAL_TOOLS>/apache-maven-3.9.9`），未修改系统级 `JAVA_HOME` 或 `PATH`。
- **构建与单测执行**：在 `backend/` 目录执行 `mvn clean verify`，退出码 `0`，生成 `backend/target/lab-backend-0.1.0.jar`。
- **真实 Tomcat 启动与停止**：
  - 启动前检查 `18080` 端口 `ListenCount = 0`；
  - 使用隔离配置（`SPRING_PROFILES_ACTIVE=lab`、`OA_LAB_RUNTIME_IDENTITY=isolated-lab`、`OA_LAB_HTTP_PORT=18080`）启动 `lab-backend-0.1.0.jar`，进程 PID 为 `29768`；
  - `Get-NetTCPConnection -LocalPort 18080 -State Listen` 确认仅监听 `127.0.0.1:18080`（`OwningProcess=29768`，无 `0.0.0.0` 或 `::`）；
  - 测试完成后执行 `Stop-Process -Id 29768`，复核 `ProcessExists=False` 且 `PostStopListenCount=0`。
- **负向启动进程执行**：7 组错误配置分别以独立进程启动 `lab-backend-0.1.0.jar`，均在容器启动前退出。

---

## 3. 测试结果（自动化测试 + 真实 Tomcat HTTP + 负向启动）

### 3.1 Maven / Surefire 自动化测试（`23/23 PASS`）

| 测试类 | 执行数 | 失败 | 错误 | 跳过 | 原始证据 |
|---|---:|---:|---:|---:|---|
| `LabConfigurationGuardTest` | 13 | 0 | 0 | 0 | [TEST-LabConfigurationGuardTest.xml](../../experiments/evidence/p02a-a01-run-fix/TEST-com.oaknowledgelab.backend.config.LabConfigurationGuardTest.xml) |
| `LabWebTest` | 10 | 0 | 0 | 0 | [TEST-LabWebTest.xml](../../experiments/evidence/p02a-a01-run-fix/TEST-com.oaknowledgelab.backend.web.LabWebTest.xml) |
| **合计** | **23** | **0** | **0** | **0** | [mvn_clean_verify_sanitized.log](../../experiments/evidence/p02a-a01-run-fix/mvn_clean_verify_sanitized.log) |

### 3.2 真实 Tomcat HTTP 回归测试（`http://127.0.0.1:18080`，`11/11 PASS`）

| 编号 | 请求 | 实测 HTTP | 实测 `error.code` / 结果 | 实测 `X-Trace-Id` | 结论 |
|---|---|---:|---|---|---|
| `HTTP-01` | `GET /api/lab/v1/health` | `200` | `success=true`, `status=UP`, `scope=bootstrap` | `4d8c6154-2591-44a9-a361-32a3e9fa13ab` | **PASS** |
| `HTTP-02` | `POST /api/lab/v1/health` | **`405`** | `VALIDATION_ERROR` (`Method not allowed`) | `47337958-578c-4f02-8a43-53c6815d8f2f` | **PASS** |
| `HTTP-03a` | `GET /api/lab/v1/non-existent-route` | `404` | `NOT_FOUND_OR_NOT_VISIBLE` | `3abe9002-38f1-4e95-868a-b505f7ecf524` | **PASS** |
| `HTTP-03b` | `GET /api/v1/health` | `404` | `NOT_FOUND_OR_NOT_VISIBLE` | `4de8f593-ed9a-4e11-9592-9fd72de2c0a0` | **PASS** |
| `HTTP-04` | `GET /error` | `404` | `NOT_FOUND_OR_NOT_VISIBLE` | `2ee021af-935f-4da3-9299-5d3da5f0e6e2` | **PASS** |
| `HTTP-05` | `GET /api/lab/v1/health`（伪造 `X-Trace-Id`） | `200` | 服务端忽略伪造值并生成新 UUID | `21bcc253-1aff-4a9e-97c0-fc3874daca8a` | **PASS** |
| `HTTP-06` | 连续 3 次 `GET /api/lab/v1/health` | `200` × 3 | 3 个独立 UUID（`distinct=3`） | `acfeffd8-...` / `1eac62e3-...` / `26fc5722-...` | **PASS** |
| `HTTP-07a` | `PUT /api/lab/v1/health` | **`405`** | `VALIDATION_ERROR` (`Method not allowed`) | `35d5d3fa-c61f-4799-bf5a-bbe0edf752c3` | **PASS** |
| `HTTP-07b` | `DELETE /api/lab/v1/health` | **`405`** | `VALIDATION_ERROR` (`Method not allowed`) | `025d3ecf-b700-40a6-8b5d-d6084edef37a` | **PASS** |

完整脱敏 JSON 证据见 [http_regression_results_sanitized.json](../../experiments/evidence/p02a-a01-run-fix/http_regression_results_sanitized.json)。

### 3.3 负向启动回归测试（`NEG-01～NEG-07`，`7/7 PASS`）

7 项负向配置均在 Tomcat 启动前退出（`ExitCode=1`、`TomcatStarted=False`、`Lab configuration rejected`），零数据库连接。证据见 [negative_startup_results_sanitized.log](../../experiments/evidence/p02a-a01-run-fix/negative_startup_results_sanitized.log)。

---

## 4. 静态检查

- **历史未跟踪文件保护**：`P01-03-final-cumulative.patch`、`P01-03-final-fix2.patch`、`docs/reviews/P01_WP02_PHYSICAL_DATA_MODEL_INDEPENDENT_REVIEW.md` 均未修改、未移动、未暂存。
- **脱敏与构建产物检查**：所有交付证据文件均已脱敏本机用户名与绝对路径；`backend/target/` 未纳入 Git 暂存区；`git diff --check` 无空白错误。

---

## 5. 未执行事项（Not Run）

- `WP-07 A-02`（MySQL 独立库、DDL/DML 迁移、事务与锁序）：`Not Run`
- `A-03～A-13` 及业务接口 `API-01～API-21`：`Not Run`
- Ollama 安装/运行、Embedding 模型下载与推理、外部付费 API：`Not Run`
- 正式测试集 Gold / 受限 Vault 访问：`Not Run`

---

`P02a / A-01-RUN — FIX COMPLETED — WAITING FOR CHATGPT INDEPENDENT REVIEW`

---

## 6. 版本追踪与历史证据替代声明（2026-12-09，基于 L-024 与 `2483115`）

- 本报告正文的 `23/23` 测试记录及 `405/406/413/415 -> VALIDATION_ERROR` 映射仅对应历史基线 `847472c68d13cc7cbfbaa83faa04ed7a42de7ec6`。
- `L-024` 正式批准后，`LabErrorController.java` 与 `LabWebTest.java` 已在 `2483115dad6601e5011f3aa28a755b8bc6640a42` 更改为独立传输错误码（`METHOD_NOT_ALLOWED`、`NOT_ACCEPTABLE`、`PAYLOAD_TOO_LARGE`、`UNSUPPORTED_MEDIA_TYPE`）。因此，本报告的历史 `23/23` 与 `405 -> VALIDATION_ERROR` 运行结果**不得继续作为当前版本验证证据**；最新证据见 [P02A_A01_SECOND_REVIEW_DELIVERY.md](../deliveries/P02A_A01_SECOND_REVIEW_DELIVERY.md)。
