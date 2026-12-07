# P01-04 / WP-06｜Windows 环境准备与安装运行手册 V0.1

> 文档状态：候选规格（DRAFT / NOT APPROVED）
> 所属阶段：P01-04｜MVP 实施规格编制
> 工作包：WP-06｜环境准备与安装运行手册（仅规格）
> 编制日期：2026-12-07
> 适用仓库：OA-Knowledge-Lab（独立私有实验仓库）
> 目标分支：`docs/p01-04-implementation-spec`
> 依据：P01-04 任务书 L-011、P01-01 历史环境核验、P01-02 V0.2.7、WP-02 V0.2 R1、WP-05 V0.2 R3
>
> 本文件只定义环境准备方案、安装顺序、检查命令和授权门禁。本文编制期间没有执行安装、环境变量修改、数据库连接、DDL/DML、模型下载/推理或外部 API 请求。

---

## 1. 目的与适用边界

本手册把后续获授权的 Windows 本地实验环境准备工作组织成可重复、可审计的步骤，覆盖：

1. Windows 主机与硬件资源检查；
2. JDK 17、Maven Wrapper 与 Spring Boot 3.x 构建环境；
3. Node.js / npm 前端工具链；
4. Python 虚拟环境与 pip；
5. MySQL 独立 Lab 数据库实例的候选要求；
6. Ollama 与 Embedding 模型的候选运行路线；
7. 端口、目录、配置、凭据和运行证据存储；
8. 安装顺序、启动顺序、验收门禁、回滚与故障处理。

**WP-06 不是安装授权。** P01-04 当前只允许规格编制和文档审查。所有命令均为未来获授权后的操作示例，不能因出现在手册中就视为已经获准执行。

### 1.1 本轮允许

- 阅读正式任务书、冻结契约和已批准工作包；
- 只读核验官方产品文档、版本兼容性和硬件要求；
- 编制安装步骤、只读检查命令、配置模板和风险清单；
- 提出候选版本与负责人决策项；
- 在 P01-04 专属分支提交文档并接受 Codex / ChatGPT 独立审查。

### 1.2 本轮禁止

- 修改 Windows 系统/用户环境变量或执行策略；
- 安装、卸载、升级或配置 JDK、Maven、Node、Python、MySQL、Ollama、驱动或其他软件；
- 下载模型、模型推理或调用任何外部/付费 API；
- 连接任何数据库、创建数据库/账号、执行 DDL/DML；
- 修改正式 OA 工程、正式 OA 数据库或 P01-02/P01-03 冻结基线；
- 编写 P02 业务代码或执行真实测试；
- 修改 `main`、force push、删除分支或重写历史。

---

## 2. 证据基线与当前环境事实

### 2.1 P01-01 历史实测快照

以下数据来自 P01-01 只读核验记录，时间为 2026-12-05。它们是历史事实，不是本轮当前状态，不得在安装前直接假设仍然成立。

| 项目 | 2026-12-05 历史记录 | WP-06 处理 |
|---|---|---|
| OS | Windows 11 Enterprise 10.0.22000 | 安装前重新只读核验版本、补丁和架构 |
| CPU | AMD Ryzen 7 6800H | 保留为历史硬件信息 |
| RAM | 15.25 GiB；当时可用 3.08 GiB | 安装/模型评估前重新检查可用内存 |
| GPU | NVIDIA RTX 3060 Laptop GPU，6 GiB VRAM | 重新核验驱动、显存和进程占用 |
| JDK | 17.0.12 | 核验实际 JDK 发行版、路径和补丁版本 |
| JAVA_HOME | 指向不存在的 `D:\\CPU-Z\\` | 不得直接覆盖全局变量；先识别项目级解决方案 |
| Maven | 全局 `mvn` 命令缺失 | 优先评估项目 Maven Wrapper |
| Node.js / npm | 24.15.0 / 11.12.1 | 重新核验；以仓库 package.json、lockfile 和 Vite 兼容性决定 |
| Python | 3.14.3 | 重新核验；依赖兼容性未验证 |
| pip | 命令未识别 | 检查 `py -3.14 -m pip`、`ensurepip` 和 venv |
| MySQL | 8.1.0 服务运行；P01-01 未连接数据库 | 不得将其视为 Lab 数据库；不连接、不改动 |
| Ollama | 未安装 | 安装和模型下载均未授权 |
| Docker | 未安装 | R08 轻量路线不以 Docker 为前置条件 |
| 历史空闲端口 | 18080、15173、11434 当时空闲 | 仅为候选端口；使用前重新只读检查 |

### 2.2 事实、候选与批准状态

| 项目 | 当前分类 | 说明 |
|---|---|---|
| Java 17 | 冻结技术契约继承的运行基线 | 精确 JDK 发行版/补丁与构建依赖仍需核验 |
| Maven Wrapper | 优先候选 | Wrapper 版本须从项目构建文件/依赖锁定方案确定 |
| Node 24 | 当前环境历史实测 | 不等于项目已冻结 Node 24；须核对前端依赖 |
| Python 3.14 | 当前环境历史实测 | Python 依赖及生产适配器兼容性 Not Run |
| MySQL 8.4 LTS | 新建 Lab 实例优先评估候选 | 不批准升级现有 MySQL 8.1.0；须先核对 WP-02 DDL |
| Ollama Windows | 本地推理候选路线 | 不代表安装、模型或运行参数已批准 |
| Qwen3-Embedding-0.6B | D-13 优先轻量可行性评估候选 | 不是最终模型选型 |
| BGE-M3 | 对照/备选模型 | 不代表必须下载或运行 |
| BGE-small-zh-v1.5 | 轻量中文对照候选 | Ollama 路线及实际后端兼容性未验证 |
| Gold/运行证据根目录 | 待负责人决策 | WP-05 明确要求 WP-06 形成受控存储方案，但不得在本阶段启用 |

---

## 3. 总体环境架构与隔离原则

### 3.1 逻辑组件

| 层 | 组件 | 运行边界 |
|---|---|---|
| 开发工具 | Git、JDK、Maven Wrapper、Node/npm、Python | Windows 用户开发环境 |
| 后端 | Spring Boot 3.x | 本机独立 Lab 应用进程 |
| 前端 | Vue/Vite | 本机开发服务器 |
| 权威数据 | MySQL InnoDB | 独立 Lab 实例/独立 Lab 数据库，不复用正式 OA 数据库 |
| Embedding | Ollama HTTP（候选） | 本机回环接口，是否启用待批准 |
| 运行证据 | WP-05 run-manifest、sidecar、proof | 受控目录，需 ACL、备份、保留策略 |
| 评测数据 | 已验收开发集与未来受控 Gold | Gold 不进入共享仓库、Wiki 编译或调参上下文 |

### 3.2 隔离要求

1. OA Knowledge Lab 必须与正式 OA 本地工程、正式 OA 远程仓库及正式 OA 数据库隔离。
2. 不得把用户已有 MySQL 服务中的任何库默认认定为 Lab 库。
3. Lab 数据库名称、服务实例、数据目录、账号和凭据须单独决策与授权。
4. 生产/正式 OA 凭据不得复制到 Lab 配置。
5. 本地密钥、数据库密码、API Key、Gold 文件、运行证明和受限证据不得提交 GitHub。
6. 默认仅监听 `127.0.0.1`；任何局域网/公网监听必须另行安全评估与批准。
7. 不引入 Docker、Redis、MQ、微服务、pgvector、Milvus 或完整 RAG 平台作为 WP-06 前置条件。

---

## 4. Windows 主机准备与只读检查

### 4.1 安装前检查清单

未来执行前，应在 PowerShell 中逐项收集：

```powershell
Get-ComputerInfo | Select-Object WindowsProductName, WindowsVersion, OsBuildNumber, OsArchitecture
Get-CimInstance Win32_Processor | Select-Object Name, NumberOfCores, NumberOfLogicalProcessors
Get-CimInstance Win32_OperatingSystem | Select-Object TotalVisibleMemorySize, FreePhysicalMemory
Get-Volume | Select-Object DriveLetter, FileSystem, Size, SizeRemaining
Get-Command git, java, javac, mvn, node, npm, py, python, mysql, ollama -ErrorAction SilentlyContinue
nvidia-smi
```

说明：
- 上述命令用于读取状态；命令不存在时记录“未安装/不可识别”，不得自动安装。
- `nvidia-smi` 不存在时，记录 NVIDIA 驱动工具不可用并人工核验设备管理器；不得将其解释为没有 GPU。
- 不输出凭据、环境变量完整值或个人目录中的敏感文件。
- 检查报告应记录执行时间、PowerShell 版本、命令退出码和脱敏输出。

### 4.2 路径与磁盘

建议将代码工作区、模型缓存、数据库数据目录、运行证据目录分开规划；具体盘符和绝对路径待负责人确认。

候选目录布局（仅示意，不创建）：

```text
<LAB_WORKSPACE>/
  OA-Knowledge-Lab/       # Git 工作区，只放受控源码和公开文档
<LAB_DATA_ROOT>/
  mysql/                  # Lab 数据目录
  ollama-models/          # 获批模型缓存
  run-evidence/           # WP-05 封存证据
  backups/                # 数据库与证据备份
  logs/                   # 脱敏运行日志
```

不得将数据库数据目录、模型缓存、Gold 或受限运行证据放入 Git 仓库目录。

### 4.3 PowerShell 执行策略

- 不在本手册中要求执行 `Set-ExecutionPolicy`。
- 如未来某个激活脚本因策略受阻，先评估使用 CMD 激活脚本或直接调用 venv 中的解释器。
- 若确需调整策略，必须明确作用域、回滚方式并取得单独授权；禁止为方便而修改 LocalMachine 级策略。

---

## 5. Java / Spring Boot / Maven 环境

### 5.1 Java 基线

- P01-02 冻结契约继承 Java 17 基线，WP-06 不擅自升级主版本。
- P01-01 历史检测到 JDK 17.0.12，但 `JAVA_HOME` 曾指向不存在的路径；安装前必须重新核验 `java.exe`、`javac.exe`、实际发行版和路径。
- 不能仅凭 `java -version` 判断 JDK 完整可用；必须同时检查 `javac -version`。
- 不得直接永久覆盖 Windows 系统级 `JAVA_HOME` 或 PATH。
- 优先评估 IntelliJ 项目 SDK、Maven Runner JRE 或项目启动脚本中的进程级环境设置。具体方式由 Codex 根据仓库结构复核。

只读检查命令：

```powershell
where.exe java
where.exe javac
java -version
javac -version
$env:JAVA_HOME
Test-Path "$env:JAVA_HOME\bin\java.exe"
```

### 5.2 Maven 与 Wrapper

优先采用仓库提交的 Maven Wrapper（`mvnw.cmd`），原因是它能将 Maven 版本绑定到项目，减少不同成员机器的 Maven 漂移。Apache 官方 Wrapper 文档明确支持 Windows 的 `mvnw.cmd`。

候选检查命令：

```powershell
Get-Command mvn -ErrorAction SilentlyContinue
Test-Path .\mvnw.cmd
Get-Content .\.mvn\wrapper\maven-wrapper.properties -ErrorAction SilentlyContinue
```

规则：
- 先检查仓库是否已有 Wrapper，不得自行生成或改写 Wrapper 文件。
- Wrapper 精确版本、distribution URL/checksum、Maven 插件版本必须由项目构建文件和依赖锁定方案确定。
- Wrapper 首次运行可能下载 Maven 分发包；只有在依赖下载/网络访问获得授权后才可执行。
- 不以全局 Maven 安装作为强制前置条件。

### 5.3 Spring Boot

- 目标技术路线为 Spring Boot 3.x，Java 17 是兼容基线。
- 不在 WP-06 单独升级 Spring Boot 或 Spring Framework。
- 精确版本必须来自已批准的构建依赖，不得使用动态版本或 `latest`。
- 构建命令应使用仓库已有 Wrapper 和既定 profile；WP-06 不执行 Maven build 或测试。

---

## 6. Node.js / npm / Vue 前端环境

### 6.1 当前候选

P01-01 在 2026-12-05 记录 Node.js 24.15.0 / npm 11.12.1。Node.js 24 在当前查阅的发布计划中处于 Maintenance LTS；Node.js 26 已进入 Active LTS。版本状态变化不构成升级授权。

### 6.2 版本选择规则

1. 先读取仓库 `package.json` 的 `engines`、Vite、Vue、构建插件和 lockfile。
2. 以项目依赖兼容矩阵决定 Node 主版本，不因“Active LTS 更新”而直接升级。
3. 精确 Node/npm 版本由 WP-07 依赖锁定任务提出并经负责人批准。
4. 安装时优先使用官方 Windows 安装包或经审查的版本管理器；不得同时混用多个 Node 安装来源。
5. 不提交本机绝对路径、全局 npm 配置或用户级缓存信息。

只读检查命令：

```powershell
where.exe node
where.exe npm
node --version
npm --version
npm config get prefix
npm config get cache
```

未来安装后的项目验证命令（仅在获准后执行）：

```powershell
npm ci
npm run build
```

`npm ci` 依赖 lockfile 并会写入 node_modules；它不是只读检查，本轮不得执行。

---

## 7. Python / venv / pip 环境

### 7.1 定位

Python 用于离线数据核验、Golden Vector 辅助复算、评测工具或经批准的实验脚本。不得未经批准将 Python 常驻服务加入 Java MVP 架构，也不得用 Python 服务绕过 WP-05 对 Java/运行时身份的约束。

### 7.2 pip 检查与恢复候选

历史环境中 `pip` 命令未识别，但不能据此认定 Python 没有 pip。未来可先检查：

```powershell
py -0p
py -3.14 --version
py -3.14 -m pip --version
py -3.14 -m ensurepip --version
```

若经授权后确认 pip 缺失，可评估：

```powershell
py -3.14 -m ensurepip --default-pip
py -3.14 -m pip --version
```

### 7.3 虚拟环境

未来每个 Python 工具/实验工作区使用独立 `.venv`，不向系统 Python 全局安装依赖：

```powershell
py -3.14 -m venv .venv
.\.venv\Scripts\python.exe --version
.\.venv\Scripts\python.exe -m pip --version
```

PowerShell 激活方式：

```powershell
.\.venv\Scripts\Activate.ps1
```

CMD 激活方式：

```bat
.venv\Scripts\activate.bat
```

若 PowerShell 执行策略阻止激活，不要求全局修改策略；可以直接调用 `.venv\Scripts\python.exe`。

### 7.4 Python 版本兼容性门禁

Python 3.14.3 是历史实测版本，不是所有依赖已支持 3.14 的证据。Codex 必须检查 WP-05 生产适配器、评测依赖和所需 wheel 的 Python 版本支持。若某个依赖不支持 3.14，应提出独立 venv 使用受支持 Python 版本的候选方案，不得降级系统 Python 或改动全局 PATH。

---

## 8. MySQL 独立 Lab 数据库环境

### 8.1 版本与隔离

历史环境中存在 MySQL 8.1.0 服务，但 P01-01 未连接数据库。MySQL 官方将 8.1 归为 Innovation 系列，且 8.1 开发线已结束；8.4 属于 LTS 系列。因此：

- **候选建议**：新建 Lab 独立实例优先评估 MySQL 8.4 LTS。
- **不构成批准**：本建议不授权安装 8.4、升级 8.1、停止现有服务或访问任何现有数据库。
- 不将 8.1.0 现有服务/数据目录改造成 Lab 数据库。
- 不得连接正式 OA 数据库或复用正式 OA 凭据。
- 最终版本需 Codex 核验 WP-02 V0.2 R1 的全部 DDL、索引、外键和 MySQL 版本兼容性，并由负责人决定。

### 8.2 WP-02 物理约束的环境前置检查

WP-02 V0.2 R1 的复合索引预算以 InnoDB 16 KiB page、DYNAMIC row format 为候选前提，使用 3072-byte 最大索引键前缀预算。MySQL 官方文档说明，DYNAMIC/COMPRESSED 在 16 KiB 页配置下索引键前缀上限为 3072 bytes；8 KiB 和 4 KiB 页配置的上限按比例降低。

未来获授权后，至少核验：

- MySQL 精确版本与发行版；
- InnoDB 存储引擎；
- `innodb_page_size`；
- 默认/实际 `ROW_FORMAT`；
- 字符集与排序规则（特别是 `utf8mb4_0900_bin` 可用性）；
- 外键检查行为、唯一键和索引长度；
- `max_allowed_packet`、连接数、事务隔离级别；
- 数据目录、日志目录、备份空间和磁盘余量。

**特别禁止：** `innodb_page_size` 只能在初始化 MySQL 数据目录时设置，不能在已有实例上随意修改。不得为了满足索引长度预算而重建现有实例或调整用户现有数据库。

### 8.3 Lab 数据库与账号

以下全部为待批准的配置模板，不是已批准的库名或账号：

| 项目 | 方案状态 |
|---|---|
| 独立实例 | 候选，待负责人决定是否复用独立新实例 |
| Lab 数据库名 | 待负责人决定 |
| Lab 运行账号 | 待负责人决定 |
| 迁移/DDL 执行账号 | 应与运行账号分离，待权限设计与批准 |
| 数据目录 | 待负责人指定独立位置 |
| 备份目录与周期 | 待负责人决定 |
| 密码/凭据 | 仅本地安全配置，不入 GitHub |

最小权限原则：应用运行账号仅获得获批 Lab 库内的必要 DML 权限；DDL/迁移账号单独控制，不把管理员账号配置给应用。具体 GRANT 必须在 WP-02 DDL、WP-04 capability 与负责人决策完成后形成，不在本轮给出可直接执行的建库/授权 SQL。

---

## 9. Ollama 与 Embedding 运行环境

### 9.1 当前状态与候选边界

P01-01 历史核验显示 Ollama 未安装。WP-05 V0.2 R3 将 Qwen3-Embedding-0.6B 列为 D-13 优先轻量可行性评估候选，BGE-M3 为对照/备选，BGE-small-zh-v1.5 为轻量中文对照。模型最终选型、tag、完整 digest、tokenizer、维度、pooling、归一化、输入长度与运行参数仍按 WP-05 及负责人批准边界管理。

WP-06 不下载任何模型，也不把候选写成最终选型。

### 9.2 Windows / GPU 条件

本轮查阅的 Ollama Windows 官方说明：
- 支持 Windows 原生运行；
- 支持 NVIDIA GPU；
- 当前文档要求 NVIDIA 驱动 551.61 或更新版本；
- 默认本机 API 地址为 `http://localhost:11434`；
- 模型与配置默认位于用户目录下的 `.ollama`。

这些要求会随 Ollama 版本更新，安装前必须再次核对官方文档。RTX 3060 Laptop 6GB 是否适合目标模型、并发和上下文长度，不能仅凭显卡名称判断，必须在获授权后做显存/内存/延迟实测。

### 9.3 资源策略

1. 先只读记录 GPU 驱动、显存总量/可用量、系统 RAM 和磁盘空间。
2. 先评估单条、低并发、固定输入长度的可行性，不预设批量或并发。
3. 资源不足时先降低实验并发/批量或暂停，不自动更换模型、维度或推理后端。
4. 禁止静默截断；Ollama embedding 请求必须按 WP-05 要求显式控制 `truncate=false`，超长输入应失败并交由上层处理。
5. 不将模型文件下载大小等同于推理所需 RAM/VRAM。
6. 不启用生成模型或付费生成 API；遵守 D-14 先做检索层实验。

### 9.4 网络监听

- 默认候选仅使用本机回环地址 `127.0.0.1`。
- 不开放局域网/公网监听，不配置反向代理或公网隧道。
- 不在日志、命令历史或 Git 中记录密钥和用户正文。
- Ollama 是否安装、是否使用 GPU、模型目录迁移和服务启动方式均需单独批准。

---

## 10. 端口与服务启动规划

P01-01 历史快照中以下端口当时空闲；这不是当前空闲状态，也不是固定端口批准。

| 组件 | 候选监听地址 | 历史状态 | 约束 |
|---|---|---|---|
| Spring Boot API | `127.0.0.1:18080` | 当时空闲 | 需重新检查；不得与其他服务冲突 |
| Vue/Vite | `127.0.0.1:15173` | 当时空闲 | 需核对 Vite 配置与代理路径 |
| Ollama | `127.0.0.1:11434` | 当时空闲 | 使用官方默认本机端口候选；需重新检查 |

未来只读端口检查：

```powershell
$ports = 18080,15173,11434
Get-NetTCPConnection -State Listen -ErrorAction SilentlyContinue |
  Where-Object { $ports -contains $_.LocalPort } |
  Select-Object LocalAddress, LocalPort, OwningProcess
```

端口被占用时先识别进程，不得直接终止进程或更改其他软件配置。端口变更需同步 API、Vite proxy、Ollama 配置和运行手册，并经负责人批准。

### 10.1 未来启动顺序（仅规划）

1. 核验 Lab 独立 MySQL 实例健康状态（获授权后）；
2. 启动 Ollama 并核验获批模型身份（获授权后）；
3. 启动 Spring Boot Lab 后端；
4. 启动 Vue/Vite 前端；
5. 通过只读健康检查验证各组件；
6. 执行获授权的集成/验收测试。

数据库未就绪、模型身份不匹配、证据存储不可用或权限策略无法验证时，相关功能必须 fail closed，不得通过跳过检查来启动业务路径。

---

## 11. 配置、密钥与目录管理

### 11.1 配置分层

| 配置类别 | 存放位置 | 是否提交 Git |
|---|---|---|
| 默认非敏感配置 | 项目配置模板 | 可以 |
| 本地开发覆盖配置 | 本地 ignored 文件 | 不可以 |
| DB 密码、API Key | Windows 凭据管理器或受控秘密存储候选 | 不可以 |
| 模型身份与公开 digest | 受版本控制的非敏感规格 | 经批准后可以 |
| Gold 与受限评测资料 | 独立受控存储 | 不可以 |
| WP-05 proof / sidecar | 受控运行证据根 | 不可以 |

不得将真实密钥写入 `.env.example`、Markdown、PowerShell 命令行参数、GitHub Issue/PR 或测试日志。

### 11.2 WP-05 运行证据根目录

WP-05 V0.2 R3 明确要求在启用可复现运行证据前，确定受控证据根、访问记录、ACL、备份周期和保留期限。WP-06 必须形成候选方案，但不得实际创建目录或启用封存。

最低设计要求：

- 位于 Git 工作区之外的独立数据根；
- NTFS ACL 仅授权必要的运行主体、审查主体和备份主体；
- 运行证据根只写一次/只读，封存后不可就地覆盖；
- run-manifest、sidecar、proof 与引用身份在同一封存切点校验；
- 备份覆盖 Run 引用、证据包、模型身份和 Chunker Profile；
- 恢复写入新的隔离根并逐项校验，不覆盖历史；
- 访问、封存、校验、恢复、到期和删除均有审计记录；
- 具体 ACL 主体、备份频率、异地副本、保留期限和销毁审批均待负责人决策。

### 11.3 日志

- 记录时间、组件、版本、trace/run ID、错误码和脱敏诊断字段；
- 不记录正文、Gold、原始 Token IDs、密码、API Key 或可重放敏感输入；
- 规定日志大小轮转、保留期限和访问控制；
- 证据 proof 与普通应用日志分离，不能以日志替代 WP-05 不可变证明。

---

## 12. 安装与配置顺序（未来获授权后）

以下是候选顺序，不是当前执行清单：

| 顺序 | 工作 | 前置门禁 | 验证方式 |
|---:|---|---|---|
| 0 | 重新只读盘点 OS、磁盘、RAM、GPU、驱动、端口 | 负责人授权只读环境复核 | 脱敏环境报告 |
| 1 | 确定 Java 17 精确发行版/补丁 | WP-02/WP-03 构建约束核对 | `java -version`、`javac -version` |
| 2 | 核对 Maven Wrapper 与构建文件 | 仓库 Wrapper/依赖锁定核验 | Wrapper 配置、依赖树、构建结果 |
| 3 | 确定 Node/npm 版本 | package.json、lockfile、Vite 兼容矩阵 | node/npm 版本、安装与构建结果 |
| 4 | 确定 Python 版本和 venv 依赖 | WP-05 适配器依赖兼容矩阵 | venv、pip、wheel 安装验证 |
| 5 | 批准 Lab MySQL 版本/实例/数据目录/账号 | WP-02 DDL 与负责人批准 | 独立实例只读配置核验、授权后 DDL 测试 |
| 6 | 批准 Ollama 版本、模型 tag/digest 与资源预算 | WP-05 模型身份及负责人选型批准 | 模型身份、显存/内存、输入输出验证 |
| 7 | 批准端口、目录、ACL、备份与保留策略 | WP-05 证据治理决策 | 目录权限、备份/恢复演练 |
| 8 | 启动后端、前端与模型服务 | 各组件分别通过门禁 | 健康检查与集成测试 |

任一步骤失败，停止后续依赖步骤，保留日志和环境快照；不得通过跳过门禁或更换未批准版本继续。

---

## 13. 验证矩阵

以下是 WP-06 验收规格，不表示任何检查已执行。

| ID | 验证内容 | 预期证据 | 当前状态 |
|---|---|---|---|
| ENV-01 | OS/架构/补丁 | 脱敏系统信息 | Not Run |
| ENV-02 | CPU/RAM/磁盘余量 | 硬件与卷信息 | Not Run |
| ENV-03 | NVIDIA 驱动/GPU/VRAM | nvidia-smi 或设备信息 | Not Run |
| ENV-04 | JDK/JAVA_HOME 一致性 | java/javac 路径和版本 | Not Run |
| ENV-05 | Maven Wrapper 版本锁定 | Wrapper properties 与 checksum | Not Run |
| ENV-06 | Node/npm 与 lockfile 兼容 | engines、版本和构建证据 | Not Run |
| ENV-07 | Python/venv/pip 可复现 | Python 版本、pip、依赖 wheel | Not Run |
| ENV-08 | MySQL 版本/实例隔离 | 独立实例身份与配置证据 | Not Run |
| ENV-09 | InnoDB 页大小/行格式/索引预算 | 配置读数及 WP-02 DDL 静态核验 | Not Run |
| ENV-10 | 数据库账号最小权限 | 授权矩阵和权限测试证据 | Not Run |
| ENV-11 | Ollama 版本/监听/GPU | 服务信息与本机接口检查 | Not Run |
| ENV-12 | 模型 digest/维度/tokenizer | WP-05 ModelArtifact/Profile 对照 | Not Run |
| ENV-13 | 端口占用与监听地址 | Get-NetTCPConnection 输出 | Not Run |
| ENV-14 | 配置与密钥不入库 | git status/ignore 与秘密扫描 | Not Run |
| ENV-15 | 运行证据 ACL/封存/备份/恢复 | ACL、封存清单、恢复演练 | Not Run |
| ENV-16 | 资源与延迟基线 | CPU/RAM/VRAM/磁盘/延迟记录 | Not Run |
| ENV-17 | 正式 OA 与 Lab 隔离 | 配置审查、连接目标核对 | Not Run |
| ENV-18 | 组件启动与健康检查 | 获授权的本机健康检查 | Not Run |

---

## 14. 回滚与故障处理原则

1. 不执行自动清理、卸载或删除用户现有软件。
2. 不修改现有 MySQL 数据目录、服务注册、账号或数据库。
3. 不在未确认数据目录和备份前迁移模型缓存或数据库文件。
4. 安装失败时保存安装器版本、错误码、日志和环境差异；暂停后续步骤。
5. 版本冲突时回到锁定版本决策，不使用 `latest` 或临时升级。
6. 端口冲突时只识别占用进程，不擅自终止进程。
7. 证据包校验失败时整体隔离，不接纳部分文件，不覆盖历史包。
8. 任何回滚涉及系统环境变量、Windows 服务、数据库数据或凭据时，必须先取得单独授权。

---

## 15. 待负责人决策事项

| 编号 | 决策事项 | 当前状态 | 候选/建议 | 影响 |
|---|---|---|---|---|
| WP06-D01 | 新建 Lab MySQL 是否采用 8.4 LTS | 待负责人决定 | 优先评估 8.4 LTS；先核验 WP-02 DDL | 决定数据库实例基线 |
| WP06-D02 | Lab MySQL 独立实例还是独立服务实例 | 待负责人决定 | 与现有 8.1 服务/数据目录完全隔离 | 影响端口、数据目录和资源 |
| WP06-D03 | JDK 17 精确发行版与补丁 | 待核验/待批准 | 先盘点已有 JDK，再锁定受支持补丁 | 影响构建可复现 |
| WP06-D04 | Maven Wrapper 精确版本 | 待核验/待批准 | 以仓库构建文件及 D-17 依赖锁定为准 | 影响构建一致性 |
| WP06-D05 | Node/npm 精确版本 | 待核验/待批准 | 比较 Node 24 与 26 对现有依赖的兼容性 | 影响前端构建 |
| WP06-D06 | Python 运行版本 | 待核验/待批准 | 先验证 3.14 依赖支持；不兼容时独立 venv 候选 | 影响工具脚本 |
| WP06-D07 | Ollama 版本/是否采用本机服务 | 待负责人决定 | WP-05 候选路线；不自动安装 | 影响模型运行 |
| WP06-D08 | 模型 tag、digest 与资源预算 | 待负责人决定 | 继承 WP-05 候选，不自行选型 | 影响模型可复现 |
| WP06-D09 | 代码、模型、DB、证据目录的实际盘符路径 | 待负责人决定 | 分离工作区与数据根 | 影响磁盘空间与隔离 |
| WP06-D10 | WP-05 运行证据 ACL 主体 | 待负责人决定 | 最小权限、只写一次/只读封存 | 影响证据可信性 |
| WP06-D11 | 运行证据备份周期、保留期限和销毁审批 | 待负责人决定 | 先评估存储容量与研究周期 | 影响恢复和审计 |
| WP06-D12 | Gold 独立存储与评测人员权限 | 待负责人决定 | 不进入共享仓库/调参上下文 | 影响正式评测可信性 |
| WP06-D13 | 端口最终分配 | 待核验/待批准 | 18080 / 15173 / 11434 仅为历史候选 | 影响本机服务路由 |

---

## 16. 官方资料与核验来源

以下资料用于本轮技术事实核对；下载/安装前必须重新确认最新版本、系统要求和安全公告。

1. Spring Boot 3.5 System Requirements：<https://docs.spring.io/spring-boot/3.5/system-requirements.html>
2. Apache Maven Wrapper：<https://maven.apache.org/tools/wrapper/>
3. Node.js Release Schedule：<https://github.com/nodejs/release>
4. Python 3.14 venv：<https://docs.python.org/3.14/library/venv.html>
5. Python Installing Modules / pip：<https://docs.python.org/3.14/installing/>
6. MySQL Releases (Innovation / LTS)：<https://dev.mysql.com/doc/refman/8.4/en/mysql-releases.html>
7. MySQL 8.4 General FAQ：<https://dev.mysql.com/doc/refman/8.4/en/faqs-general.html>
8. MySQL InnoDB Limits：<https://dev.mysql.com/doc/refman/8.4/en/innodb-limits.html>
9. MySQL InnoDB Row Format：<https://dev.mysql.com/doc/refman/8.4/en/innodb-row-format.html>
10. Ollama Windows：<https://docs.ollama.com/windows>
11. Ollama Embeddings API：<https://docs.ollama.com/api/embed>
12. RFC 8785 JCS：<https://www.rfc-editor.org/rfc/rfc8785.html>

---

## 17. 交付状态

- **文档版本**：V0.1 候选规格。
- **编制状态**：初稿。
- **Codex 技术核查**：Pending。
- **ChatGPT 独立复审**：Pending。
- **负责人验收**：Pending。
- **软件安装/环境变量修改**：Not Run / Not Authorized。
- **模型下载/推理**：Not Run / Not Authorized。
- **数据库连接/建库/账号/DDL/DML**：Not Run / Not Authorized。
- **外部/付费 API**：Not Run / Not Authorized。
- **P02 业务代码开发**：Not Authorized。

WP-06 只有在候选手册完成 Codex 技术核查、ChatGPT 独立复审并由负责人验收后，才可标记为文档工作包关闭。实际安装、模型、数据库和运行操作仍需分别授权。
