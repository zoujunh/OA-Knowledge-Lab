# P01-01｜目标开发环境与资源只读核验报告

- **[Antigravity Pro/环境只读核验] [P01-01] [5aa932aa71016f7d77694a30e992945080c3c587]**
- **任务编号**：`P01-01`
- **执行成员**：Antigravity Pro
- **任务分支**：`verify/p01-env`
- **任务发布固定 SHA**：`5aa932aa71016f7d77694a30e992945080c3c587`（`docs/p01-kickoff`）
- **P00 最终归档 `main` 基线**：`6e50bbcc2002dd9b3abd046b39093d3cbe6af429`
- **核验日期**：`2026-12-05`
- **核验性质**：严格只读环境核验（未安装软件、未下载模型、未连接数据库、未发送 API 请求、未修改系统设置）

---

## 1. 只读核验总表

| 项目 | 命令 | 实际输出摘要 | 判定（已核验/缺失/未验证） | 影响 | 后续建议 |
|---|---|---|---|---|---|
| 操作系统 | `Get-CimInstance Win32_OperatingSystem` | Windows 11 企业版 `10.0.22000` (Build 22000, 64 位) | **已核验** | 满足 Java/Node/Python/Ollama 运行要求 | 保持系统环境不动 |
| CPU | `Get-CimInstance Win32_Processor` | AMD Ryzen 7 6800H，8 物理核心 / 16 逻辑线程，3201 MHz | **已核验** | 满足本地 Java MVP 编译、Lucene 检索及轻量并发 | 可支撑小规模实验 |
| 内存 (RAM) | `Get-CimInstance Win32_OperatingSystem` | 总量 `15.25 GiB`，当前实际可用 `3.08 GiB` | **已核验** | **当前可用内存偏紧**；同时运行 IDE + MySQL + Spring Boot + Ollama 存在内存压力 | 建议关闭无关应用释放内存；优先选用轻量 Embedding 或外部 API |
| 磁盘 (C 盘) | `Get-PSDrive C` / `Get-Volume -DriveLetter C` | `PSDrive C` 已用 `310.16 GiB`、剩余 `143.63 GiB`（`Get-Volume` 报 ObjectNotFound） | **已核验** | `143.63 GiB` 空间充足，可容纳依赖包、实验库与候选模型 | 无需额外扩容 |
| GPU / 显存 | `Get-CimInstance Win32_VideoController` + `nvidia-smi` | 独显 NVIDIA GeForce RTX 3060 Laptop GPU：实测 `6144 MiB` 独立显存，可用 `5274 MiB`（驱动 595.97）；另有 AMD Radeon 核显（WMI 512 MiB 共享） | **已核验** | `5.15 GiB` 可用独立显存可支撑本地 `BGE-M3`（FP16/量化）或 `BGE-small-zh-v1.5` 推理 | 若后续获准安装 Ollama，可优先利用独显加速 Embedding |
| JDK 17 | `java -version` / `javac -version` | `java 17.0.12 LTS`、`javac 17.0.12`（exit 0） | **已核验** | 满足 `R08` Java 17 / Spring Boot 3.x 要求 | 可直接用于 Java 17 编译与运行 |
| `JAVA_HOME` | `$env:JAVA_HOME` / `Test-Path` | `D:\CPU-Z\`，`JAVA_HOME_EXISTS=False` | **已核验（配置异常）** | **关键阻塞**：Maven/Gradle/部分 Java 工具依赖 `JAVA_HOME` 将失败 | 后续需负责人授权修正 `JAVA_HOME` 指向真实 JDK 17 目录 |
| Maven | `mvn -version` | `'mvn' is not recognized`（exit 1） | **缺失** | 无法直接使用系统全局 `mvn` 构建 Java 项目 | 后续获准后安装 Maven 或使用项目内 `mvnw`（Maven Wrapper） |
| Node / npm | `node -v` / `npm -v` | `node v24.15.0`、`npm 11.12.1`（exit 0） | **已核验** | 满足 Vue 3 / TypeScript / Element Plus 前端构建与开发 | 后续 P02 前端构建需确认项目依赖对 Node 24 的兼容性 |
| Python / pip | `python --version` / `py --version` / `pip --version` | `Python 3.14.3`（exit 0）；`pip` 未识别（exit 1） | **部分已核验（`pip` 命令缺失）** | 无法直接调用全局 `pip`，需确认 `python -m pip` 或使用 `venv` | 若运行 Python 评测脚本（`RAGAS` 等），需先行验证 `venv` 与依赖 |
| Git | `git --version` / `git config` | `git 2.51.0.windows.1`、`init.defaultBranch=main`、`core.autocrlf=true`、`credential.helper=manager` | **已核验** | `core.autocrlf=true` 会转换工作区 LF→CRLF（已在 P00-04/05 暴露） | 建议 P01 技术契约（`T07`）制定 `.gitattributes` 规范 |
| MySQL | `mysql --version` / `Get-Service *mysql*` | `mysql 8.1.0 for Win64`（exit 0）；服务 `MySQL81` 状态 `Running` (`Automatic`) | **已核验** | 本地 MySQL 8.1 可用（未连接、未执行 SQL） | 为 Lab 单独规划独立实验库与独立账号，严禁触及 `oa_system` |
| Ollama | `ollama --version` / `Get-Process` / `Get-Service` | `'ollama' is not recognized`（exit 1），无进程、无服务 | **缺失** | 当前无法运行本地 `BGE-M3` 等 Embedding 模型 | 须待负责人授权安装 Ollama 并拉取选定模型 |
| Ollama 本地模型 | `ollama list` | 因 Ollama 缺失未执行（`BGE-M3`、`Qwen3-Embedding-0.6B`、`BGE-small-zh-v1.5` 均不可用） | **缺失** | 阻塞本地 Embedding 向量化实验 | 获准安装 Ollama 后按 P01 选型拉取，或改用经批准的外部 API |
| LLM API | 未读取密钥、未发请求 | 按 P01-01 禁止事项未读取环境变量或发送测试请求 | **未验证** | 无法确认外部生成/Embedding API 的连通性、配额与延迟 | 须在 P01 确定预算上限并获负责人授权后执行最小连通性验证 |
| Docker / WSL | `docker --version` / `wsl --version` | `docker` 未识别（exit 1）；`WSL 3.0.1.0` 已安装（exit 0） | **Docker 缺失 / WSL 已核验** | `R08` 不要求全套 Docker/RAGFlow，故 Docker 缺失**非阻塞** | 坚持轻量本地 Java + MySQL + Ollama/API 路线，不引入 RAGFlow |
| 端口占用 | `Get-NetTCPConnection -State Listen` | `3306`/`33060` 被 MySQL 占用；`18080`/`15173`/`11434` 等候选端口均 `FREE` | **已核验** | 可为 Lab 分配完全独立的本机回环端口，避免与正式 OA 冲突 | 采用 `127.0.0.1` 绑定策略（见第 2 节） |

---

## 2. 端口占用与独立 Lab 隔离规划（仅规划，未执行）

- **实测监听状态**（脱敏后，详见 `experiments/evidence/p01-env/03-ports-network.txt`）：
  - `3306`（`::`）、`33060`（`::`）：已被本地 `MySQL81` 服务占用。
  - `5173`、`5174`、`5175`、`8080`、`8081`、`8082`、`8088`、`8090`、`11434`、`15173`、`18080`、`18081`：全部处于 **`FREE`** 状态。
- **独立 Lab 隔离规划（未创建库/账号/配置）**：
  - **后端候选端口**：`127.0.0.1:18080`（仅绑定本机回环，避开常见 `8080`）。
  - **前端候选端口**：`127.0.0.1:15173`（仅绑定本机回环，避开默认 `5173`）。
  - **Ollama 候选端口**：`127.0.0.1:11434`（默认回环端口，当前空闲）。
  - **独立实验库规划**：在获得负责人 DDL/账号授权后，于本地 MySQL 8.1 创建独立库（如 `oa_knowledge_lab`）与独立受限账号（如 `oa_lab_dev@127.0.0.1`），配置文件仅存放于 Lab 本地（`.env` 已在 `.gitignore` 排除），不读写 `oa_system`，不复用正式 OA 密钥。

---

## 3. Ollama 本地模型与 LLM API 状态

- **Ollama 本地模型**：因本机未安装 Ollama（`ollama --version` 返回 exit 1），本地不存在可用的 `BGE-M3`、`Qwen3-Embedding-0.6B` 或 `BGE-small-zh-v1.5` 模型实例。
- **LLM API**：遵循 P01-01 禁止事项，本次未读取任何 API Key、未发送任何模型推理或测试请求，实际连通性、延迟与额度状态均为 **`未验证`**。

---

## 4. R08 候选依赖兼容性、资源估算与轻量退路

> **声明**：以下明确区分 **实测** 与 **估算**；本次未执行任何 Embedding 推理、tokenizer 校验、JVM 编译或并发负载测试。

| 候选技术栈 | 实测基线 | 资源与兼容性估算（非实测） | 轻量退路 |
|---|---|---|---|
| Java 17 + Spring Boot 3.x + Lucene 9.x | JDK `17.0.12` 已安装；`JAVA_HOME` 异常；Maven 缺失 | **估算**：Spring Boot 3.x + Lucene 9.x + 10k 向量内存计算额外堆 `<= 256 MiB`，进程常驻约 `350–600 MiB` RAM，兼容性良好 | 若不全局安装 Maven，可在项目中内置 `mvnw`；修正 `JAVA_HOME` 即可 |
| Vue 3 + TypeScript + Element Plus | Node `v24.15.0`、npm `11.12.1` 已安装 | **估算**：开发态 Vite 进程约 `200–400 MiB` RAM；需在 P02 前确认 Element Plus / Vite 插件在 Node 24 下无原生编译报错 | `R08` 允许先 API/CLI 跑通，后补最小界面 |
| MySQL 8.1 独立实验库 + Float32 BLOB | MySQL `8.1.0` 运行中，3306 端口可用 | **估算**：40–100 篇模拟文档与数千分块 Float32 BLOB 占用磁盘 `< 50 MiB`，兼容 MySQL 8.1 | 初期也可先内存验证检索逻辑，再实测持久化 |
| Ollama HTTP + `BGE-M3` (dense) | Ollama 缺失；RTX 3060 Laptop 可用显存 `5274 MiB`；系统可用 RAM `3.08 GiB` | **估算**：`BGE-M3`（FP16 约 `1.2–2.3 GiB` / Q4 约 `0.6–1.2 GiB`）可放入 5.15 GiB 独显，但系统可用内存仅 `3.08 GiB`，同时开 IDE+Boot+Vite+Ollama 易触发换页 | **退路 1**：优先选用更轻量的 `BGE-small-zh-v1.5`（约 `~100–200 MiB`）或 `Qwen3-Embedding-0.6B`；**退路 2**：改用经批准的外部 Embedding API，零本地显存/内存占用 |

---

## 5. 缺失软件/模型、预计占用与后续分项授权清单

> 最小可行候选方案：**Java 17 (修正 `JAVA_HOME` + `mvnw`) + MySQL 8.1 独立实验库 + Node 24 + 轻量本地 Ollama (`BGE-small-zh-v1.5` 或 `BGE-M3`) 或经批准 API**。无需部署 Docker 或全套 RAGFlow。

| 缺失/异常项 | 预计磁盘/内存/显存占用（估算） | 后续所需独立授权 | 是否 P01/P02 关键阻塞 |
|---|---|---|---|
| `JAVA_HOME` 指向错误（`D:\CPU-Z\`） | `0`（仅环境变量配置） | 负责人授权修改系统/用户 `JAVA_HOME` 环境变量 | **是**（阻塞 Java 构建工具） |
| Maven (`mvn`) 缺失 | 约 `15–30 MiB` 磁盘（或随项目 `mvnw`） | 负责人授权安装 Maven 或允许使用 `mvnw` | **否**（可用 `mvnw` 绕过） |
| Ollama 未安装 | 程序约 `0.5–1.5 GiB` 磁盘；运行内存 `0.5–2.5 GiB` | 负责人授权安装 Ollama | **视模型路线而定**（若走本地 Embedding 则阻塞） |
| Embedding 模型缺失（`BGE-M3` / `Qwen3-Embedding-0.6B` / `BGE-small-zh-v1.5`） | `BGE-M3` 约 `1.2–2.3 GiB`；`Qwen3-0.6B` 约 `0.6–1.2 GiB`；`BGE-small-zh` 约 `0.1–0.2 GiB` | 负责人明确模型选型并授权下载对应模型 | **是**（阻塞向量化与检索实验） |
| `pip` 命令缺失 | Python 已装，仅需确认 `python -m pip` 或 `venv` | 若需安装评测包（如 `ragas`），需负责人授权 | **否**（纯标准库脚本可运行） |
| MySQL 独立实验库与账号 | `< 100 MiB` 磁盘 | 负责人单独授权独立库 DDL 与实验账号创建 | **P02 前置阻塞** |
| LLM / Embedding 外部 API 连通与额度 | 无本地占用，按量计费 | 负责人批准预算上限并授权单次连通性验证 | **是**（阻塞生成问答验证） |

---

## 6. 原始证据清单与脱敏说明

全部原始只读核验输出与退出码已保存至 `experiments/evidence/p01-env/`：

- [01-hardware-os.txt](../../experiments/evidence/p01-env/01-hardware-os.txt) — OS、CPU、RAM、磁盘 C 盘与 GPU/`nvidia-smi` 实测输出
- [02-toolchains-services.txt](../../experiments/evidence/p01-env/02-toolchains-services.txt) — JDK、JAVA_HOME、Maven、Node/npm、Python/pip、Git、MySQL 服务、Ollama、Docker/WSL 版本与退出码
- [03-ports-network.txt](../../experiments/evidence/p01-env/03-ports-network.txt) — 本机监听端口及候选端口可用性核验
- [04-ollama-models.txt](../../experiments/evidence/p01-env/04-ollama-models.txt) — Ollama CLI/模型缺失记录及 LLM API 未验证声明

**脱敏说明**：已将系统用户名替换为 `<USER>`、主机名替换为 `<HOST>`、非回环监听地址替换为 `<NON_LOOPBACK_REDACTED>`；未采集或提交设备序列号、UUID、MAC 地址、Git 邮箱或任何 API 密钥/凭据。

---

## 7. 范围检查与禁止事项核对

- 未安装任何软件、未下载任何模型、未修改系统设置或环境变量、未启停任何系统服务；
- 未读取正式 OA 配置或源码、未连接数据库、未执行任何 SQL/DDL/DML；
- 未发起任何模型推理或付费 API 请求；
- 未创建任何业务代码，未修改 `main` 或其他分支，仅向 `verify/p01-env` 提交本报告与脱敏原始证据；
- **当前状态**：等待 ChatGPT 独立核验；未启动 `P01-02` 或 `P02`。
