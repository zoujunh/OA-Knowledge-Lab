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

> 本轮验证已完成并立即停止，等待 ChatGPT 独立审查及负责人最终决定。
