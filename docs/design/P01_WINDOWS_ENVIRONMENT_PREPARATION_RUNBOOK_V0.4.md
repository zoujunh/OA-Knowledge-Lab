# P01-04 / WP-06｜Windows 环境准备与安装运行手册 V0.4

> 文档状态：候选规格（DRAFT / NOT APPROVED）
> 修订轮次：V0.2 第二轮 Codex 审查和 ChatGPT 独立复审后的定向修订
> 所属阶段：P01-04｜MVP 实施规格编制
> 工作包：WP-06｜Windows 环境准备与安装运行手册（仅规格）
> 编制日期：2026-12-07
> 适用仓库：OA-Knowledge-Lab（独立私有实验仓库）
> 目标分支：`docs/p01-04-implementation-spec`
> V0.1 基线 Commit：`0808443748c29083e72bdfa653d2b52ae5fa323c`
> V0.1 Blob：`905d188b9d49f4abad34f7b35f4af50b6bf8ec38`
> Codex 第一轮审查 Commit：`f455daf7e91554a931e16ab40282a4ac0bf124e3`
>
> V0.2 原件 Blob：`0eb454c7c5e17cc22bb6e9589b99e2f7661d89ec`。
> 本版本只定义候选环境基线、隔离设计、安装/启动流程、检查命令、验收门禁和风险处置。编制期间没有执行安装、环境变量修改、数据库连接、DDL/DML、模型下载/推理、ACL 修改、服务注册或外部 API 请求。

---

## 1. 目的、修订范围与授权边界

本手册为后续获授权的 Windows 本地实验环境准备建立可复现、可审计、可停止的操作规范，覆盖：

1. Windows 主机与硬件适用性；
2. JDK 17、IDEA、Maven Wrapper 与 Spring Boot 构建环境；
3. Node.js / npm / Vue/Vite 前端工具链；
4. Python 解释器、venv 与 pip；
5. 独立 MySQL 8.4 LTS Lab 实例；
6. Ollama Windows 服务与 Embedding 模型候选运行路线；
7. 端口、服务身份、目录、凭据、运行证据及 Gold 隔离；
8. 安装顺序、启动顺序、健康探针、故障停止、备份恢复和验收门禁。

### 1.1 本轮负责人批准的方案方向

负责人已明确同意 ChatGPT 与 Codex 提出的 MySQL 方案，并批准编制 WP-06 V0.2：

- 新建独立 MySQL 8.4 LTS Lab 实例，作为优先实施候选；
- 原有 MySQL 8.1.0 服务、数据目录、账号和数据库保持不变；
- 不升级、不迁移、不复用原 MySQL 8.1.0 实例；
- 新实例使用独立 Windows 服务名、独立配置文件、独立数据目录、独立回环端口和独立账号；
- 通过实例身份登记与连接后核验防止误连；
- MySQL 8.4 的精确补丁版本、安装包、服务参数、目录、端口和账号仍须在实际部署前形成执行清单。

**批准范围仅为 WP-06 V0.2 规格编制及 MySQL 8.4 独立实例方案方向，不是软件安装、服务注册、数据库连接、建库、账号创建、DDL/DML 或真实验收授权。**

### 1.2 本轮允许

- 读取已批准的项目规格、决策和历史环境证据；
- 核对官方文档与候选版本支持条件；
- 编制安装步骤、只读检查、配置模板和验收计划；
- 在 P01-04 专属分支提交 WP-06 文档及审查记录；
- 对 V0.1 的 6 项 P1、5 项 P2 作定向闭环。

### 1.3 本轮禁止

- 安装、卸载、升级、启动或停止任何软件/Windows 服务；
- 修改 Windows 环境变量、执行策略、服务注册、注册表、驱动或 ACL；
- 连接任何数据库，创建实例/数据库/账号，执行 DDL/DML；
- 下载模型、启动 Ollama、推理或调用外部/付费 API；
- 修改正式 OA 工程、正式 OA 数据库、P01-02 冻结文件或 P01-03 数据集/Gold/Manifest；
- 编写 P02 业务代码或执行真实环境测试；
- 合并 `main`、force push、删除分支或重写 Git 历史。

---

## 2. 依据、证据等级与历史环境事实

### 2.1 规范依据

| 依据 | 本手册继承内容 |
|---|---|
| P01-04 实施规格任务书 | WP-06 仅编制环境准备和安装运行手册；不隐含安装/开发授权 |
| P01-02 V0.2.7 冻结契约（L-009） | Java 17、Spring Boot 技术基线、数据库/模型运行边界、锁序和 fail-closed 语义 |
| WP-02 V0.2 R1（L-012） | 物理表、索引、外键、事务、锁序、DDL 创建/ALTER 顺序 |
| WP-03 V0.3 | API 路由、请求路径和前端代理边界 |
| WP-04 V0.2-R1（L-013） | capability 与角色候选仍有待决项；不得将文档验收解释为实际授权 |
| WP-05 V0.2 R3（L-014） | ModelArtifact、运行身份、Tokenizer、实际输入证明、run-manifest/sidecar/proof 和证据边界 |
| Codex WP-06 V0.1 第一轮审查 | 6 项 P1 阻断、5 项 P2 改进及静态核验结果 |
| P01-01 历史环境核验 | 仅作为历史快照，不代替当前环境检查 |

证据标签：
- **F（Frozen）**：已批准冻结契约或正式接受的工作包约束。
- **H（Historical）**：有历史证据，但不代表当前环境。
- **C（Candidate）**：本版本提出的候选配置。
- **D（Decision required）**：必须由负责人进一步决定。
- **N（Not Run）**：尚未执行的真实环境验证。

### 2.2 P01-01 历史实测快照

以下记录来自 2026-12-05 的 P01-01 历史核验，不可当作当前状态：

| 项目 | 历史记录 | WP-06 处理 |
|---|---|---|
| OS | Windows 11 Enterprise，Build 22000（21H2） | 当前是否升级及是否处于支持生命周期内必须重新核验；Ollama 当前官方支持条件需单独满足 |
| CPU | AMD Ryzen 7 6800H | 仅历史硬件事实 |
| RAM | 15.25 GiB；当时可用 3.08 GiB | 部署前重新核验可用内存 |
| GPU | NVIDIA RTX 3060 Laptop GPU，6 GiB VRAM | 重新核验驱动、显存、占用和温度/功耗限制 |
| JDK | 17.0.12 | 重新核验发行版、补丁、路径和 IDE 实际 JDK |
| JAVA_HOME | 曾指向不存在的 `D:\\CPU-Z\\` | 不直接覆盖全局变量；先查实际 JDK |
| Maven | 全局 `mvn` 命令缺失 | 优先项目 Maven Wrapper |
| Node/npm | 24.15.0 / 11.12.1 | 历史版本；须核对前端依赖与 lockfile |
| Python | 3.14.3 | 历史版本；须核对所有依赖是否提供兼容 Windows wheel |
| pip | `pip` 命令未识别 | 不代表 Python 内没有 pip；先查解释器及 venv |
| MySQL | MySQL81 Windows 服务；历史监听记录出现 3306/33060 IPv6 通配 | 保持不变；新 Lab 实例必须独立服务、目录、配置和端口 |
| Ollama | 未安装 | 不代表当前状态；仍未获安装授权 |
| Docker | 未安装 | 不作为当前 MVP 的前置条件 |

### 2.3 历史数据使用规则

1. 历史端口、驱动、RAM、OS Build、服务名均不能用于当前部署决策，必须重新只读检查。
2. 历史 MySQL 客户端版本不等于服务器版本；必须在获准连接后读取服务器身份。
3. 历史 Windows Enterprise Build 22000 不能证明当前 OS 仍受支持。
4. Codex 对 WP-02 的 129 条 FK、28 项锁序、最大索引键 2184 bytes 的核对是静态审查证据；不是 MySQL 8.4 实例 DDL/事务/并发测试。

---

## 3. 总体架构与隔离模型

### 3.1 逻辑组件

| 层 | 组件 | 目标边界 |
|---|---|---|
| 开发工具 | Git、JDK 17、IDEA、Maven Wrapper、Node/npm、Python | Windows 用户开发环境 |
| 后端 | Spring Boot 3.x | 本机 Lab 应用进程 |
| 前端 | Vue/Vite | 本机开发服务器 |
| 权威数据 | MySQL 8.4 LTS + InnoDB | 独立 Lab 服务实例与数据目录 |
| Embedding | Ollama 本机服务（候选） | 仅回环监听；未批准前不启用 |
| 运行证据 | WP-05 run-manifest、sidecar、proof、ModelArtifact/Chunker 引用 | Git 工作区外的受控证据根 |
| 评测数据 | 开发集与未来正式 Gold | Gold 单独访问域，不进入共享仓库和调参上下文 |

### 3.2 隔离要求

1. Lab 与正式 OA 工程、仓库、数据库、凭据完全隔离。
2. 新 MySQL 8.4 不与 MySQL81 共用服务名、配置文件、数据目录、日志目录或端口。
3. Lab 数据库不得通过默认地址、开发 profile 回退或隐式连接池配置指向正式 OA/旧 MySQL。
4. Ollama API 默认无本地 API 认证，必须限制在回环接口，不允许公网、局域网、反向代理或浏览器直连。
5. 模型缓存、数据库数据、运行证据、Gold 和备份均位于 Git 工作区外。
6. 不新增 Docker、Redis、MQ、Milvus、pgvector 或其他非冻结基础设施作为 WP-06 前置条件。
7. Gold 的托管与运行证据的托管分离；普通备份操作身份不自动获得 Gold 读取权限。

### 3.3 候选目录布局

以下仅为逻辑布局，真实盘符、路径、ACL 主体均待批准；不得据此创建目录。

```text
<LAB_WORKSPACE>/
  OA-Knowledge-Lab/             # Git 工作区：代码与非敏感文档
<LAB_DATA_ROOT>/
  mysql84/
    data/                       # 新 Lab MySQL 数据目录
    logs/
    tmp/
    config/
  ollama-models/                # 获批模型缓存
  run-evidence/
    staging/                    # 暂存区
    sealed/                     # 封存区
    ledger/                     # 独立封存账本
    restore-quarantine/         # 恢复隔离区
  gold-controlled/               # 独立 Gold 访问域，不与普通证据备份共权
  backups/
  diagnostics/
```

---

## 4. Windows 主机与部署前置门禁

### 4.1 Windows 支持条件

Codex 第一轮审查指出，Ollama 当前 Windows 安装文档列出的系统条件包括 Windows 10 22H2 或更新版本，并且安装器的官方支持说明对 Windows Home/Pro 有明确描述；Enterprise 历史 Build 22000 属 Windows 11 21H2，已超出其生命周期。不能把历史 P01-01 的 Enterprise Build 22000 直接判定为当前 Ollama 支持环境。

本手册规定：

1. 安装前重新读取 OS Edition、DisplayVersion、Build、架构、补丁和生命周期状态。
2. 精确核对目标 Ollama 版本当日的官方 Windows 支持说明。
3. 如果当前仍是 Build 22000、OS 已结束服务，或 Enterprise edition 不在该版本官方支持说明内，则 **STOP**：不安装 Ollama；提交负责人决定升级受支持 Windows、调整模型运行路线或暂缓 WP-05 实验。
4. 不得为满足 Ollama 而擅自升级 OS、修改系统策略或安装驱动。
5. Ollama 安装器官方当前说明的安装空间要求至少 4 GB（模型空间另计）；执行前重新核对安装器版本的实际要求及数据盘容量。
6. 目标 OS 受支持、磁盘空间、驱动和硬件门禁必须分别留存证据，不能只凭安装器启动成功作为通过。

### 4.2 主机只读检查命令

**命令类别：本机只读查询；不安装、不联网下载、不修改环境。输出须脱敏。**

```powershell
Get-ComputerInfo | Select-Object WindowsProductName, WindowsEditionId, WindowsVersion, OsBuildNumber, OsArchitecture
Get-CimInstance Win32_OperatingSystem | Select-Object Caption, Version, BuildNumber, OSArchitecture, TotalVisibleMemorySize, FreePhysicalMemory
Get-CimInstance Win32_Processor | Select-Object Name, NumberOfCores, NumberOfLogicalProcessors
Get-Volume | Select-Object DriveLetter, FileSystem, Size, SizeRemaining
Get-Command git, java, javac, mvn, node, npm, py, python, mysql, ollama -ErrorAction SilentlyContinue
nvidia-smi
```

- 命令不存在应记录“不可识别/未安装”，不能推断设备不存在。
- 不输出完整环境变量、用户名、秘密路径或凭据。
- 当前系统 Build 与官方支持范围不符时，停止相关组件部署。

### 4.3 GPU 与驱动

- Ollama Windows 官方文档当前列出 NVIDIA 驱动至少 551.61 的要求；安装前必须按目标 Ollama 版本重新核对。
- 历史驱动版本只作 H 级证据，不能代替当前 `nvidia-smi`。
- 需要记录 GPU 型号、驱动版本、总显存、可用显存和占用进程；仅型号 RTX 3060 Laptop 6GB 不足以证明目标模型可运行。
- AMD/CPU 回退能力、VRAM 余量、RAM 峰值和延迟必须在单独获准的实验中测量。
- 不允许为了满足模型运行条件擅自升级驱动或 BIOS。

### 4.4 路径、空间和权限

- 代码、数据库、模型、证据、Gold、备份分别规划。
- 数据目录不得放在 Git 工作区或 OneDrive/自动同步目录中，除非经过数据完整性和锁文件行为审查并获负责人批准。
- 对路径长度、空格、非 ASCII 字符、ACL 继承和重解析点进行安装前审查。
- 安装器、Wrapper、npm、pip 的缓存与临时目录必须明确，禁止意外写入系统盘或仓库目录。

---

## 5. Java 17 / IDEA / Maven Wrapper

### 5.1 Java 基线

- 继承 P01-02 冻结的 Java 17 主版本，不擅自升级主版本。
- 具体发行版、Windows x64 包、补丁版本、许可、官方来源和 SHA-256 在实际部署前锁定。
- `java`、`javac`、`JAVA_HOME`、IDEA Project SDK、IDEA Maven Importer JDK、Maven Runner JRE、Maven Toolchains 必须指向同一批准 JDK 根。
- 优先使用 IDEA 项目级 SDK 或受控 PowerShell 进程级配置，不修改系统级 PATH/JAVA_HOME。
- 若 JAVA_HOME 为空、路径不存在、java/javac 不来自同一 JDK 根、IDEA/Maven 选择不同 JDK，停止构建。

**只读查询命令：**

```powershell
where.exe java
where.exe javac
java -version
javac -version
Test-Path "$env:JAVA_HOME\bin\java.exe"
```

命令输出中的个人路径应脱敏。不能将完整 `$env:JAVA_HOME` 直接放入公开审查报告。

### 5.2 Maven Wrapper

1. 首先检查仓库是否已有 `mvnw.cmd`、`.mvn/wrapper/maven-wrapper.properties` 和 Wrapper JAR/脚本；不得自行生成或覆盖。
2. 锁定 Wrapper 版本、Maven distribution 精确版本、HTTPS distribution URL 和 SHA-256。
3. 如所选 Wrapper 模式使用 Wrapper JAR，还必须核对该模式支持的 Wrapper JAR checksum 属性及 Windows 启动实现是否实际执行校验。
4. 明确区分 Wrapper 脚本版本、Wrapper JAR 版本、Maven distribution 版本，不能将单一 checksum 描述为覆盖所有组件。
5. 首次运行 Wrapper 可能下载 Maven distribution 并写入用户缓存；执行前必须取得依赖下载授权。
6. 不以全局 Maven 安装作为前置条件；不执行 `mvnw.cmd` 来“顺便检查版本”，除非下载/缓存写入已授权。

**只读查询命令：**

```powershell
Get-Command mvn -ErrorAction SilentlyContinue
Test-Path .\mvnw.cmd
Get-Content .\.mvn\wrapper\maven-wrapper.properties -ErrorAction SilentlyContinue
```

### 5.3 Spring Boot

- 保留 P01-02 技术契约中 Spring Boot 3.2.5 候选基线，不因 V0.1 误引 Spring Boot 3.5 文档而静默改变版本。
- 精确依赖版本必须来自获批准的项目构建文件；WP-06 不修改 POM、不升级 Spring Boot。
- 构建前核验 Spring Boot、JDK、Maven 插件及依赖版本一致性。
- 构建命令会下载依赖、执行插件并写入 target/cache，须单独授权。

### 5.4 IDEA 核验矩阵

| 检查项 | 通过条件 | 不通过处理 |
|---|---|---|
| Project SDK | 指向批准的 JDK 17 根 | 停止构建 |
| Language level | 与项目 JDK/编译配置一致 | 不自动修改 |
| Maven Importer JDK | 与批准 JDK 一致 | 停止导入/构建 |
| Maven Runner JRE | 与批准 JDK 一致 | 停止构建 |
| Maven Toolchains（如使用） | 显式指向批准 JDK | 不允许隐式选其他 JDK |
| 终端 PATH/JAVA_HOME | 解析结果与 IDE 一致 | 使用项目级/进程级修复方案，另行授权 |

---

## 6. Node.js / npm / Vue / Vite

### 6.1 版本策略

- P01-01 历史实测 Node 24.15.0 / npm 11.12.1。
- Codex 第一轮核对时，Node 24 为 Maintenance LTS，Node 26 为 Active LTS；发布状态会变化，安装前必须重新查询官方发布表。
- 本手册将 Node 24 作为兼容性首测候选，Node 26 仅在 Vue/Vite、插件、原生依赖和 lockfile 全部兼容后作为升级候选。
- 精确 Node/npm 补丁版本、Windows x64 发行包及哈希必须锁定；不能只写主版本或依赖 `engines`。
- 优先使用项目级版本声明/锁定方案；禁止同时混用多个安装来源或通过全局安装绕过项目依赖。

### 6.2 项目依赖复现门禁

必须从实际前端根目录读取：

- `package.json` 的 engines、scripts、dependencies、devDependencies；
- lockfile 类型与版本；
- Vite、Vue、插件和 Node 原生依赖；
- npm 项目级配置（只允许非敏感设置）；
- 安装生命周期脚本和构建脚本的副作用。

`npm ci` 只在 lockfile 与 package.json 一致、npm 版本/安装选项已锁定、生命周期脚本已审查、依赖下载授权已取得后执行。它会清理目标 node_modules、下载/安装包、写缓存并运行生命周期脚本。

若需要 node-gyp 或本机编译：
- 先识别哪个依赖触发；
- 先核对是否存在匹配 Windows x64 的预编译制品；
- 需要 Visual Studio Build Tools/Python 等额外工具时另列依赖并单独批准；
- 不得静默扩大安装范围。

### 6.3 构建与端口

- 检查项目是否确实定义 `scripts.build`，不能假设所有项目都有该命令。
- 构建前确认缓存、输出目录和临时目录可写；构建产物不提交，除非项目约定要求。
- Vite 端口使用 strictPort 候选，避免端口占用后自动递增导致代理和 API 地址偏离。
- 前端 API 请求只走获批准的 Lab API 路径，不允许浏览器直连 Ollama。

**只读查询命令：**

```powershell
where.exe node
where.exe npm
node --version
npm --version
npm config get prefix
npm config get cache
```

prefix/cache 的实际本机路径不得直接进入公开报告；`npm ci` 和 `npm run build` 均为写入/下载/执行脚本操作，不是只读检查。

---

## 7. Python / venv / pip

### 7.1 定位

Python 仅用于获批准的离线工具、数据核验和实验脚本；不把 Python 常驻服务引入 Java MVP 架构，也不允许其绕过 WP-05 的运行身份和证据要求。

### 7.2 解释器发现

Python 3.14.3 是历史实测，不代表其依赖兼容性已验证。Windows Python Install Manager 的 `py` 启动器可能根据安装管理器配置自动安装运行时，因此在调用带版本选择的启动命令前，必须先只读确认目标解释器的已安装绝对路径和自动安装策略。

**只读检查：**

```powershell
py -0p
Get-Command py, python -ErrorAction SilentlyContinue
where.exe python
```

对具体解释器使用其已核验的绝对路径调用 `--version`，不得在未确认已安装的情况下使用可能触发自动下载的启动命令。

### 7.3 venv 和 pip

- 在仓库忽略目录或独立实验目录创建 venv；不得在系统 Python 全局安装依赖。
- 优先使用新建 venv 自带的 pip。
- 如 venv 内 pip 缺失，才评估由该 venv 的解释器调用 `-m ensurepip`；禁止先对基础解释器执行 `ensurepip --default-pip`。
- venv 创建会写入目录和脚本；需确认目标路径不存在或明确允许重建。
- PowerShell 激活脚本会改变当前会话环境；可直接调用 venv Python，避免修改执行策略。
- Python 精确补丁、架构、ABI、Requires-Python、wheel 文件名和 hash 必须纳入依赖锁定。
- 若 Python 3.14 没有某依赖的受支持 Windows wheel，先提出另一受支持解释器版本的独立 venv 候选，交负责人批准；不降级系统 Python。

**获授权后的候选命令（会写本地 venv）：**

```powershell
# 先由获准执行人赋值为已核验的本机绝对路径。
if ([string]::IsNullOrWhiteSpace($VerifiedPythonExe) -or
    [string]::IsNullOrWhiteSpace($ApprovedVenvPath)) {
    throw 'Verified interpreter and approved venv paths are required.'
}
if ($VerifiedPythonExe -notmatch '^[A-Za-z]:[\\/]' -or
    $ApprovedVenvPath -notmatch '^[A-Za-z]:[\\/]') {
    throw 'Use approved absolute paths on local volumes.'
}
if (-not (Test-Path -LiteralPath $VerifiedPythonExe -PathType Leaf) -or
    (Test-Path -LiteralPath $ApprovedVenvPath)) {
    throw 'Interpreter missing or target already exists.'
}
& $VerifiedPythonExe -m venv $ApprovedVenvPath
if ($LASTEXITCODE -ne 0) { throw 'venv creation failed.' }
$VenvPython = Join-Path $ApprovedVenvPath 'Scripts/python.exe'
& $VenvPython --version
if ($LASTEXITCODE -ne 0) { throw 'venv Python check failed.' }
& $VenvPython -m pip --version
if ($LASTEXITCODE -ne 0) { throw 'venv pip check failed.' }
```

调用运算符以独立参数传递含空格路径。须先确认解释器不是 py 启动器、商店别名或安装管理器入口，并核对目标父目录的实际路径和权限。示例拒绝覆盖现有目录，重建另行授权。上述命令不得在本轮执行。依赖安装需额外授权并使用锁定版本/hash。

---

## 8. MySQL 8.4 LTS 独立 Lab 实例

### 8.1 已批准的方案方向

负责人已同意采用 MySQL 8.4 LTS 作为新建 Lab 数据库实例的优先方案。它是**独立新实例**，不是升级或改造原 MySQL 8.1.0。

以下内容仍需部署前锁定：8.4 的精确安全补丁版本、官方 Windows x64 安装包及 SHA-256、服务名、配置文件、数据目录、日志目录、端口、服务账号、数据库名和连接凭据。

### 8.2 现有 MySQL 保护规则

1. 保留现有 MySQL81 Windows 服务及其数据目录、配置、账号、库和监听行为。
2. 不执行旧服务 stop/restart、升级、卸载、重建或迁移。
3. 新实例不能复用旧实例服务名、配置文件、数据目录、日志目录、临时目录或端口。
4. 旧服务历史出现 3306/33060 IPv6 通配监听；新实例端口必须先重新检查 IPv4/IPv6 全部监听，不得假定某端口空闲。
5. 新实例只绑定回环地址；不暴露局域网/公网。
6. 新 Lab 应用配置不得包含旧服务连接串、正式 OA 凭据或默认 localhost:3306 回退值。

### 8.3 实例配置隔离清单

下表是候选设计，具体值在实施前另行批准：

| 配置项 | Lab 8.4 候选要求 | 约束 |
|---|---|---|
| Windows 服务名 | `MySQL84Lab`（候选名） | 与 MySQL81 不同；注册前检查冲突 |
| 配置文件 | 独立绝对路径 `my-lab-84.ini` | 服务启动参数显式指定，不读取含糊默认配置 |
| 数据目录 | 独立 `<LAB_DATA_ROOT>\mysql84\data` | 绝不复用/覆盖 MySQL81 datadir |
| 日志目录 | 独立目录 | 访问受限、脱敏 |
| 经典协议端口 | 候选 `13306` | 仅回环；必须重新确认无冲突 |
| X Protocol | 不需要则禁用 | 如启用必须独立绑定和端口核验 |
| bind address | `127.0.0.1` | 不允许通配/公网监听 |
| InnoDB page size | `16384`（16 KiB） | 仅初始化新数据目录时确定；不能事后修改 |
| 默认行格式 | DYNAMIC | 创建后逐表核验实际值 |
| 字符集 | utf8mb4 | 列级排序规则按 WP-02 |
| 运行账号 | 独立最小权限账号 | 不授予 DDL/管理权限 |
| 迁移账号 | 单独账号 | 仅在获授权 DDL 窗口使用 |
| 服务身份 | 独立 Windows 服务主体/权限 | 仅访问 Lab 数据与日志目录 |

服务名和 13306 只是候选值，不构成最终配置批准。

### 8.4 初次引导与常态连接身份

执行次序统一见 §14（M1～M10）。所有检查均 fail-closed，缺失、未知或不匹配即关闭实际连接并停止相关路径，无默认 3306、MySQL81、其他地址或凭据回退。

#### A. 初次引导（无 Lab schema）

1. 按批准清单核对 Windows 服务名和运行身份、二进制绝对路径及精确版本、安装包 SHA-256、服务启动参数和显式独立配置、data/log/tmp 实际解析路径及权限。核对 IPv4/IPv6 监听（含通配和 X 接口）、端口占用 PID 与服务映射。MySQL81 不参与。
2. 从仅由该新实例初始化生成并受控保管的 datadir UUID 记录（例如 `auto.cnf`）独立取得 UUID，核验目录与已登记服务绑定，连接前将其和批准的版本/发行版、主机标识、端口、目录、页大小绑定入受控登记。登记不可用即停止，禁止用首次 SQL 返回值建立信任。
3. 仅在单独获准后，以一次性、最小权限引导身份显式连接已核验回环地址和端口，不传默认数据库，不依赖 Lab 用户或 schema 已存在。引导读取身份不得自动使用 root 或全局管理权限。若平台初始化需管理员凭据，其配置/委派是另行授权的安装操作，不把该凭据交给引导探针、迁移器或应用。
4. 在同一物理连接，只读核验 `@@version`、`@@version_comment`、`@@server_uuid`、`@@port`、`@@hostname`、`@@datadir`、`@@innodb_page_size` 与登记完全一致，并核对有效身份及来源。成功后才由独立获准的建库/账号主体创建 Lab schema 与最小权限账户；该主体实际连接同样先核对已登记实例。引导凭据按批准的生命周期退出并留存脱敏记录。

#### B. 常态连接（已创建 Lab schema）

独立探针、迁移器和 Spring Boot 连接池各自核验自己的实际连接。每条真实物理会话在放行迁移或业务 SQL 前，比较实例登记指纹、实际选定 schema（`DATABASE()`）、有效授权账户（`CURRENT_USER()`）、实际来源 host（结合连接身份与受控服务端观测）、会话 SQL mode、时区、事务隔离及批准的字符集、排序规则与其他适用参数。身份和会话参数必须来自核验后将被使用的同一连接；如果参数不足以证明对应 WP-02 契约及批准清单，则拒绝。探针结果不能替代应用或迁移器证据。

连接池初始化、新建、失效重连、回收后重建均逐物理连接核验，不复用旧核验结果；会话重置或参数变化后在借出前重新核验。迁移器亦覆盖重连；失败连接不得放回池。应用保持业务入口关闭并禁止自动迁移/自动建库，身份及 §14 依赖门禁通过前不执行 DDL/DML 或 Repository/业务请求。独立记录探针、迁移、应用的脱敏指纹和拒绝证据，按 ENV-08～12 另行验收。

### 8.5 WP-02 物理模型与 MySQL 8.4 验收门禁

Codex V0.1 静态报告核对了：
- 63 个候选目录项（56 张原始候选表 + 7 张辅助表）；
- 173 个显式键条目；
- 129 条外键，其中 59 条复合外键；
- 14 个 CREATE 示例、37 个 ALTER 外键；
- 28/28 冻结锁序；
- 最大候选索引键 2184 bytes，低于 16 KiB / DYNAMIC 的 3072 bytes 上限。

这些是静态审查结果，不代表实际 MySQL 8.4 DDL、事务或并发通过。

未来获单独数据库测试授权后，必须按 WP-02 V0.2 R1 的完整目录、字段、约束和创建顺序进行验证，不能只执行 14 份示例 DDL。验收至少覆盖：

**实例和存储：**
- 精确 MySQL 8.4 补丁/发行版；
- InnoDB 可用；
- 初始化时 16 KiB page；
- 实际表行格式 DYNAMIC；
- 列级 charset/collation，含 `utf8mb4_0900_bin`；
- 严格 SQL mode、时区、事务隔离、max_allowed_packet；
- 生成列、CHECK、唯一键、索引前缀、外键约束实际行为。

**完整 DDL：**
- 按 WP-02 的候选目录展开所有启用表和辅助表；
- 按其 CREATE / ALTER 顺序处理循环 FK 和父唯一键；
- 保持默认 FK checks 开启，不以关闭检查规避顺序/数据问题；
- 逐项核对 FK 精确父键列顺序和唯一性；
- AuditEvent 的 outcome 生成列按 WP-02 规格的 STORED 语义实际验证；
- 检查 ASCII binary 与 utf8mb4_0900_bin 的尾空格/NO PAD 语义；
- MySQL collation 不替代应用 JCS/UTF-8 stable ID 排序。

**事务和并发：**
- CAS 成功/失败及并发竞争；
- 发布、失效、审核、证据引用的同事务边界；
- 父键隐式锁与显式锁集合；
- 全局 28 项锁序与多实体写操作；
- 事务回滚、约束拒绝、死锁和锁等待；
- 仅对允许的可重试错误按规格执行有界重试；
- 重试后状态、审计事件和幂等键一致；
- 生成列、复合唯一键、CHECK 和外键拒绝路径；
- W/RACE 对应测试及跨连接并发结果。

**门禁结论：**
- 静态 DDL 审查 PASS ≠ MySQL 8.4 实际 DDL PASS；
- DDL 安装 PASS ≠ 事务/并发 PASS；
- 事务测试 PASS ≠ P02 业务验收；
- 所有真实验证必须有环境指纹、执行命令、测试输入、结果和日志摘要。
- 任一约束不符或测试失败，停止数据库验收，保留隔离实例和证据，提交修订，不得修改 WP-02 冻结设计自行绕过。

### 8.6 数据库账号与迁移

- 应用运行账号仅拥有获批准 Lab schema 的必要 DML 权限。
- DDL/迁移账号与应用运行账号分离，默认不在应用启动时执行自动迁移。
- 探针账号只拥有读取身份变量和必要元数据的最小权限。
- 不使用 root/admin 作为应用连接账号。
- 凭据通过受控本地秘密注入方式提供，不进入 Git、命令参数、日志或 PR。
- 账号名、host 限制、GRANT 精确权限、密码轮换和备份主体由数据库权限矩阵及负责人另行批准；本手册不提供可直接执行的建库/授权 SQL。

---

## 9. Ollama Windows 与 Embedding 环境

### 9.1 服务支持和安装前置

Ollama 是否可安装，必须同时满足：
1. 当前 Windows Edition/Build 在目标 Ollama 版本官方支持范围内；
2. 安装器签名、来源、精确版本和 SHA-256 已核验；
3. 至少满足安装器要求的磁盘空间（当前官方说明至少 4 GB，模型另计；执行时重新确认）；
4. NVIDIA 驱动满足该版本要求（当前 Windows 文档列出至少 551.61，执行时重新确认）；
5. RAM/VRAM/磁盘有足够余量；
6. 服务启动方式、自动更新策略、模型目录和监听配置已批准。

历史 Enterprise Build 22000 不构成支持证明。若当前 OS 不符合官方明确支持范围，停止 Ollama 部署并交负责人决策。

### 9.2 Ollama 安全边界

- Ollama 本机 API 默认不提供 API 认证，不能把它当作受信任的网络服务。
- 仅允许回环访问；不得设置为 0.0.0.0、局域网、反向代理或公网监听。
- 浏览器不得直接调用 Ollama；前端只能访问 Lab 后端受控 API。
- 不启用 Ollama Cloud、远程模型服务或付费 API；任何云能力需另行明确批准。
- Windows 安装器可能启动后台服务，安装后必须核对服务/进程/监听地址，不允许未经核验直接认为“安装完成”。
- 记录目标 Ollama 版本、安装包摘要、服务启动方式和更新策略；自动更新可能导致版本漂移，必须禁用或通过受控升级流程管理。
- 模型 pull、模型加载、推理分别视为独立操作，不因安装 Ollama 自动获准。

### 9.3 模型候选和身份绑定

候选定位继承 WP-05 V0.2 R3：
- Qwen3-Embedding 0.6B：优先轻量可行性评估候选，Ollama tag 候选 `qwen3-embedding:0.6b`；
- BGE-M3：dense 对照候选，Ollama tag 候选 `bge-m3:567m`；
- BGE-small-zh-v1.5：轻量中文对照候选，必须先确认获准的固化后端和完整身份，不因名称而假设 Ollama 支持。

Tag 不是不可变模型身份。任何实际运行前必须将完整制品 digest 与 WP-05 ModelArtifact 前像绑定，记录：
- 模型 tag 和完整模型 digest；
- tokenizer 文件集合、版本和 digest；
- 模型配置、维度、最大输入长度；
- backend、运行器版本和有效参数；
- 后端预归一化 mode、算法、精度、实现及 backend/runtime 精确版本；与实际有效运行行为逐项核验，未知或不符即阻止可复现路径；
- Lab 侧 normalization；
- pooling、输出数据类型与字节序；
- truncate 行为（必须按 WP-05 要求显式 `truncate=false`）；
- 运行身份 JCS bytes/hash；
- 实际请求输入的受控摘要及可验证的执行证明；在批准边界内比对 ModelArtifact 与不可变 Profile，按其 JCS bytes/hash 校验绑定。

不得只用模型名称、tag 或下载大小充当 ModelArtifact 身份。

### 9.4 Token 证据与 not_reproducible

继承 WP-05 V0.2 R3 §3.4 与 L-014。逐输入绑定实际请求、模型身份、执行 ID/条目、Token 摘要、计数和未截断。实际 Token IDs 与适用的 attention mask、position IDs 由可信运行器证明或可验证等价执行记录证实；本地 tokenizer 推导只作预估。不能证明时同时设定：

- `evidence_status = not_reproducible`
- `model_input_token_count = null`
- `token_sequence_sha256 = null`

该执行排除于精确 Token 统计、可复现正式评测、Gold 统计、verified 标记和要求可复现证据的持久化；禁止启用依赖该证据的索引或相关功能。可保存受控失败摘要，禁止伪装为完整执行证明。正常证据不保存题目正文、Gold、原始 Token IDs、凭据或不必要的敏感输入；真实验证只在获准保管边界进行。

### 9.5 资源和延迟门禁

获准运行模型前，先确认：
- 单条输入长度与 WP-05 限制一致；
- 无静默截断；
- 低并发/单条基线；
- RAM、VRAM、CPU fallback、模型缓存、磁盘峰值；
- 冷启动、热运行延迟及错误行为；
- 资源不足时停止而不是静默切换模型、维度或后端。

模型实际资源需求无法仅凭模型文件大小推断。RTX 3060 Laptop 6GB 是否适用须实测，当前为 Not Run。

---

## 10. 端口、服务与启动流程

### 10.1 候选端口表

所有端口都是候选值，须在目录/服务/端口批准阶段重新检查：

| 组件 | 候选地址 | 约束 |
|---|---|---|
| Spring Boot Lab API | `127.0.0.1:18080` | 只回环；不得与正式 OA API 混淆 |
| Vue/Vite | `127.0.0.1:15173` | strictPort；冲突即停止，不自动递增 |
| Ollama | `127.0.0.1:11434` | 默认本机端口候选；服务身份核验 |
| MySQL 8.4 classic | `127.0.0.1:13306` | 候选；与 MySQL81 3306/33060 隔离 |
| MySQL X Protocol | 不启用 | 除非后续明确需要并单独批准 |

### 10.2 端口只读检查

**类别：本机只读查询。探测失败必须与“端口空闲”区分。**

```powershell
$ports = 18080,15173,11434,13306
Get-NetTCPConnection -State Listen -ErrorAction Stop |
  Where-Object { $ports -contains $_.LocalPort } |
  Select-Object LocalAddress, LocalPort, OwningProcess
```

随后按 PID 只读映射进程与 Windows 服务，覆盖 IPv4/IPv6 回环、通配监听。命令异常、权限不足、查询中断或返回不完整均标记 UNKNOWN，不可当作空闲。端口确认后启动服务，再次核对实际监听地址和 PID。

### 10.3 分阶段授权

§13 规定副作用与授权，所有阶段按 §14 唯一主流程执行。只读盘点授权不覆盖写入、安装、服务访问或测试。

### 10.4 启动依赖

§14 定义启动及依赖顺序。数据库身份或功能门禁、模型身份、证据存储或端口任一失败时，依赖功能保持关闭；不得回退至旧库、默认端口、其他模型或云 API。前端仅代理 WP-03 的 `/api/lab/v1` 至获批 Lab 后端，禁止浏览器直连 Ollama。

### 10.5 健康探针分层

不得以“进程存在”代表服务可用。至少区分：

- **ProcessAlive**：已登记的服务进程/服务状态存在；
- **ListenerBound**：预期 PID 在批准回环地址和端口监听；
- **ConfigReady**：版本、配置文件、服务身份与登记清单一致；
- **DependencyReady**：数据库身份探针通过；模型服务仅在启用时检查；
- **FunctionalReady**：获准的最小功能测试通过。

探针必须有超时、错误码和脱敏证据。端点不存在、连接超时、身份不匹配、返回结构异常均为 FAIL/UNKNOWN，不得自动换地址或重试其他服务。禁止浏览器直连 Ollama；前端通过后端 API 代理。

### 10.6 失败关停

每个组件必须登记启动主体、启动命令/服务名、PID/服务 ID、端口、数据目录、日志位置和停止对象。

- 只停止本轮明确启动且身份匹配的 Lab 进程/服务。
- 不得使用宽泛 `taskkill /IM mysqld.exe`、停止所有 MySQL/Ollama 进程或按端口盲目 kill。
- 服务身份不确定时不执行停止命令，先隔离依赖功能并上报。
- MySQL 实例故障时不自动切换 MySQL81。
- Ollama 故障时不自动切换云 API 或其他模型。
- Vite 端口被占用时不自动递增端口；停止并报告冲突。
- 任何数据/证据校验失败时隔离，不覆盖历史文件。

---

## 11. WP-05 运行证据封存、ACL、审计与恢复

### 11.1 数据类别隔离

| 数据类别 | 存储域 | 访问原则 |
|---|---|---|
| 普通应用日志 | diagnostics/logs | 脱敏、有限保留 |
| run-manifest / sidecar / proof | run-evidence | 受控写入、封存后只读 |
| ModelArtifact / Tokenizer / Chunker 引用 | run-evidence 元数据域 | 与运行身份绑定 |
| Gold | gold-controlled 独立访问域 | 仅评测授权主体 |
| 数据库备份 | backups/db | 不包含未授权 Gold/秘密 |
| 证据备份 | backups/evidence | 同一封存切点，独立备份身份 |

目录分开不自动等于权限隔离。必须显式核验 NTFS DACL 继承、组成员、服务主体、备份主体、管理员边界和重解析点。

### 11.2 角色与权限矩阵（候选）

| 主体 | staging | sealed | ledger | evidence backup | Gold |
|---|---|---|---|---|---|
| 运行写入主体 | 创建/写入 | 无修改权 | 无修改权 | 无 | 无 |
| 封存验证主体 | 读取/校验 | 原子发布/登记 | 追加记录 | 无 | 无 |
| 审查主体 | 按授权读取 | 只读 | 只读 | 无默认权限 | 无默认权限 |
| 备份主体 | 无 | 读取封存副本 | 读取封存记录 | 写入备份目标 | **无读取权限** |
| 恢复主体 | 无 | 不覆盖源 | 读取账本 | 读取备份 | 无默认权限 |
| Gold 评测主体 | 无 | 无 | 无 | 无 | 按任务授权读取 |
| 系统管理员 | 按 Windows 管理边界 | 特权能力需审计 | 特权能力需审计 | 特权能力需审计 | 单独授权 |

以上为权限设计，不代表已经创建账号、ACL 或安全组。具体 Windows 主体、账号和访问策略由负责人后续批准。

### 11.3 封存提交与故障恢复

本节定义封存对象与账本的逻辑提交协议。任何实现只有在目标 Windows/NTFS 环境通过 §15 中 SEAL-FT 故障注入验收后才可启用。下述协议是实施约束，不代表已安装、已配置或已验证。

#### 11.3.1 身份、账本对象与提交语义

1. seal_id 由受保护的登记主体生成，使用足够随机的 128-bit 标识；登记操作采用独占创建（CREATE_NEW 语义），重复 ID 一律拒绝，不允许覆盖或复用。登记记录至少绑定 seal_id、run_id、manifest_sha256、file_inventory_sha256、object_count、total_bytes、policy_version、writer_principal、sealer_principal、created_at_utc、previous_ledger_record_hash。
2. 每个 seal_id 对应一条不可变 LedgerRecord 和一条不可变 CommitMarker。LedgerRecord 使用固定 schema、严格 UTF-8、JCS、无 BOM、无尾随换行；记录自身 hash 不包含自身 hash 字段。CommitMarker 绑定 seal_id、LedgerRecord SHA-256、前一条已提交记录 hash、提交主体、UTC 时间和 ledger schema version，并以同一规范方式计算摘要。
3. **唯一提交判定：** 只有 LedgerRecord 完整、CommitMarker 完整、二者摘要与 seal_id 一致、previous hash 指向当前唯一有效账本尾部、sealed 包与记录双向匹配，且两项均通过持久化读回验证时，seal 才是 LEDGER_COMMITTED。目录存在、文件名存在、写 API 返回成功或单边 hash 匹配均不构成提交。
4. 账本按单一逻辑写入者串行提交。写入者必须持有受保护的全局 ledger lock；锁需具备进程异常退出自动释放能力，并在提交前重新读取并验证当前尾记录，禁止两个并发提交者基于同一 previous hash 产生分叉。无法取得锁、锁身份不明或尾记录不连续即停止提交并隔离。
5. LedgerRecord 和 CommitMarker 分别采用“同卷私有临时文件 → 完整写入 → FlushFileBuffers 成功 → 关闭 → 同卷、禁止覆盖的发布操作 → 重新打开读回并核验摘要”的流程。发布操作必须保证目标不存在时才成功，禁止 REPLACE_EXISTING；临时文件与最终对象必须位于同一 NTFS 卷。若目标已经存在，只能读取并验证是否为同一 seal_id、同一内容；同 ID 异内容立即隔离。
6. 发布 API 的原子可见性、write-through 和断电持久性不是仅凭函数名推定的属性。候选 Windows 实现可评估 CreateFile/CREATE_NEW、FlushFileBuffers、MoveFileEx 的同卷发布与 MOVEFILE_WRITE_THROUGH；必须依据 Microsoft 文档及目标系统故障注入验证。若无法证明发布操作不出现半成品可见、不可覆盖且在成功返回后达到本项目要求的持久性，则不得启用该文件账本实现，必须改用经负责人批准且具备事务提交语义的受保护账本后端。不得把普通追加文本文件、单次 WriteFile、多扇区写入或仅依赖 ACL 的文件当成原子账本。
7. 每个已提交记录形成 hash chain：previous_ledger_record_hash 指向前一条已提交 LedgerRecord 的 SHA-256；首条使用固定 genesis 值。恢复时从受控 checkpoint 向前验证每一条记录、CommitMarker、唯一 seal_id、previous hash、时间/策略字段与封存包引用。账本记录只追加，不原位修改或删除；隔离、撤销和修复以新事件追加，不改写旧记录。
8. seal_id 登记与账本提交是不同阶段。登记只预留身份，不赋予读取权限；LEDGER_COMMITTED 是唯一消费授权点。所有失败均 fail-closed。

#### 11.3.2 两阶段提交顺序与崩溃窗口

| 阶段 | 必须完成的动作 | 崩溃后的唯一处理 |
|---|---|---|
| L0 ID_RESERVED | 独占登记 seal_id 与预期 run/manifest 身份 | 仅登记存在：保持不可消费；核验无冲突后可续做同一 ID |
| L1 RECORD_DURABLE | LedgerRecord 完整发布、FlushFileBuffers、关闭、读回 hash 校验 | 临时文件可隔离清理；最终记录存在则验证完整性，缺 CommitMarker 仍不可消费 |
| L2 PACKAGE_PUBLISHED | sealed 包完成无覆盖发布并全量读回核验 | 存在但无 CommitMarker：孤儿包隔离，不对普通读取主体可见 |
| L3 MARKER_DURABLE | CommitMarker 完整发布、持久化并读回核验 | Marker 缺失/不完整：不可消费；只允许恢复主体验证原对象并续做同 ID 同内容提交 |
| L4 COMMIT_CONFIRMED | 重读 LedgerRecord、CommitMarker、sealed 包和前一账本记录，全部一致 | 全部一致则确认原提交完成，不重复追加；任一不一致则追加隔离事件并拒绝 |
| L5 READ_ENABLED | 读取服务每次按 seal_id 验证已提交状态和包身份后提供读取 | 账本不可达、校验失败、身份不符或状态不确定时立即拒绝 |

上述顺序中，CommitMarker 的成功持久化并不单独充分；L4 的完整读回核验成功才允许对外宣告提交。恢复主体不得通过重写 LedgerRecord、替换 sealed 包或覆盖 Marker 来“修复”历史。

#### 11.3.3 WRITE_FROZEN：写者隔离、句柄排空与快照锁定

WRITE_FROZEN 必须由封存验证主体取得可验证的排他控制，而不是仅设置只读属性或修改 ACL。

1. 停止接收该 run 的新写任务，将 run 状态切换为冻结中；写入入口拒绝新请求。通过受控登记确认唯一 writer process/service identity、PID、启动时间、进程实例标识、job/service 归属及本次 run 的 staging 根。
2. 请求写入主体完成最后一次写入并关闭文件；随后停止对应进程/服务或将其隔离在不可再写的受控 Job/服务边界。等待进程真实退出并核对 PID 与进程实例身份，防止 PID 重用误判。不能终止或无法证明退出的写者，立即停止封存。
3. 在写者退出后撤销所有非封存主体对 staging 根的新增/写入/追加/删除/重命名权限，并核对有效 DACL；SACL 审计作为检测证据，不替代访问控制。ACL 应显式处理继承、组成员资格、所有者、备份/恢复特权主体和 reparse point，不能只检查单个目录的表面 ACL。
4. 封存主体逐文件打开 staging 内容，使用拒绝其他写入/删除共享的句柄模式建立读锁定；任何现存写句柄、共享冲突或文件无法独占锁定都导致失败。对所有文件及目录建立受控句柄清单，锁定句柄在快照复制、校验和发布完成前持续保持。禁止以“进程列表中看不到写者”替代句柄冲突核验。
5. 拒绝符号链接、junction、mount point、其他 reparse point、路径逃逸及不能证明归属的硬链接；对每个对象记录卷序列号、File ID、相对路径、类型、长度和最后写入元数据。发现对象在清单构造与复制期间变化、对象数变化或 File ID/长度不一致，立即隔离。
6. 封存主体在同一受控目标卷建立私有 snapshot staging，将冻结源逐文件复制到目标卷；复制时不允许跨卷 rename 冒充原子移动。复制结束后关闭写句柄、重新打开只读核验，重新计算每个文件 SHA-256、JCS、对象数、总字节数和引用闭包，并与冻结前 manifest 逐项比较。复制前后清单不一致则整个包隔离。
7. 目标卷 snapshot staging 完成后，封存主体将其发布为 sealed 对象；发布采用同卷、禁止覆盖的目录/对象命名规则。发布后重新读取 sealed 实际对象，再次验证文件清单摘要、manifest hash、ACL、目录项和引用闭包。发布前后的内容摘要必须完全一致。
8. 在账本 CommitMarker 完成并通过 §11.3.2 L4 复核前，sealed 对象对普通消费主体不可见；封存主体与恢复主体可按职责受限读取。只有 L4 成功后才开放只读消费。
9. 任一进程未退出、句柄冲突、ACL 不完整、路径身份不明、reparse point、硬链接风险、快照前后差异、目标卷不一致或复核失败，均进入 QUARANTINED；不允许降低门禁继续封存。

#### 11.3.4 账本与封存故障恢复

- **发布前崩溃：** staging 不可消费；恢复主体按 seal_id 核对登记与对象清单。只有原写者已确认退出、源对象身份仍一致且可重新取得完整冻结锁时才可继续；否则隔离并保留证据。
- **LedgerRecord 已发布、sealed 包未发布：** 记录不构成提交。验证临时对象和登记，恢复主体可继续相同 seal_id 的后续步骤；不允许生成第二条不同内容的 LedgerRecord。
- **sealed 包已发布、CommitMarker 未发布：** 识别为孤儿包，普通主体拒绝读取。恢复主体重算完整摘要并核对 LedgerRecord；完全一致时可幂等补交同一 CommitMarker，否则隔离。
- **CommitMarker 存在但进程未收到成功返回：** 不根据进程退出码猜测结果；恢复主体重新读取 Marker、Record、前一账本记录和 sealed 包。全部一致时只确认完成，不重复追加；任一不一致时隔离。
- **Marker 临时文件残缺或最终文件不完整：** 绝不原位修补或覆盖。保留原件作为失败证据；若最终路径尚不存在，恢复主体在取得账本锁并核验无冲突后可生成新的唯一临时尝试文件；若最终路径已存在但不完整，整个 seal_id 隔离并申请负责人裁定。
- **账本分叉、previous hash 断链、重复 seal_id 或同 ID 异内容：** 停止所有后续提交与消费，保留全部对象，追加可行的独立隔离事件；不得自动选择“最长链”或删除冲突记录。
- **账本记录已提交但包缺失/损坏：** 立即撤销该 seal_id 的读取授权，追加隔离事件；按 §11.5 从同一检查点备份恢复到全新隔离根。原记录和原包不得覆盖。
- **恢复再次崩溃：** 重启后按 seal_id、登记、Record、Marker、包摘要和 checkpoint 重新判定；全量一致只确认，不重复提交；不完整保持隔离；同 ID 异内容永不自动覆盖。

### 11.4 防篡改边界

- NTFS DACL 控制普通主体读写；SACL/Windows Object Access Auditing 记录访问事件，但必须有正确审计策略、日志容量和日志保护。
- 封存过程通过写者停止、ACL 收敛、拒绝写入/删除共享句柄、受控目标卷快照及发布后重算摘要，降低普通运行主体修改风险。
- 账本 Record/Marker 采用不可覆盖、内容摘要绑定和 hash chain；该机制可检测缺失、替换、重复与断链，但不能单独抵御拥有本机管理员、备份特权或账本根目录完全控制权的攻击者。
- 只读属性不是安全边界；本机管理员/备份特权主体可能改变 ACL 或文件。
- 外部不可变副本、签名密钥保管和独立管理域仍须由负责人决策；未完成前不得宣称抵御本机管理员或备份管理员篡改。
- 访问审计、账本记录和普通应用日志分开；日志不能替代 proof。

### 11.5 备份与恢复

- 备份以同一已提交 checkpoint 的 sealed 文件、manifest、sidecar、proof、ModelArtifact/Chunker 引用、LedgerRecord、CommitMarker 和 ledger checkpoint 为单位。
- 备份主体只读证据封存域，不能读取 Gold。
- 备份目标、加密、密钥保管、异地副本、频率、保留期限和销毁审批均待负责人决定。
- 恢复到全新隔离根/restore-quarantine，绝不覆盖原 sealed 目录或原账本。
- 恢复后重新计算全部摘要、JCS 身份、文件清单、引用闭包、LedgerRecord/CommitMarker、previous hash 链和 ledger checkpoint；全部通过后才可标记恢复验证通过。
- 部分文件、摘要不符、账本断链、路径逃逸、重复 ID、Marker 缺失或引用缺失时整包隔离，不允许部分恢复接入业务。
- 备份检查点必须原子绑定已提交账本尾 hash 与该切点之前全部 sealed 包；不允许备份主体分别读取“最新账本”和“稍后变化的包目录”拼成不一致切点。

### 11.6 待决项

- 具体运行/封存/审查/备份/恢复 Windows 主体；
- ACL/DACL/SACL 模板和审计日志保护；
- 文件账本发布原语在目标 Windows/NTFS 版本上的故障注入结果；若不满足 §11.3 保证，替代事务账本技术与审批；
- 账本签名/密钥保管及外部不可变副本；
- 备份频率、RPO/RTO、保留期限、销毁审批；
- Gold 的独立存储主体和访问审批。

这些事项与 WP-09 的 Gold 隔离方案协同设计，不由 WP-06 擅自批准。待决项不放宽 fail-closed 规则；在实现与测试通过前不得启用封存消费链路。

## 12. 密钥、配置与日志脱敏

### 12.1 配置分层

| 配置类别 | 存放位置 | Git |
|---|---|---|
| 非敏感默认配置 | 受版本控制模板 | 可提交 |
| 本地 Lab 覆盖配置 | ignored 本地文件 | 禁止提交 |
| DB 密码/API Key | 受控秘密注入渠道 | 禁止提交 |
| Gold/运行 proof/sidecar | 受控数据根 | 禁止提交 |
| 公开模型 digest/规格身份 | 经批准的非敏感规格 | 可按项目约定提交 |
| 备份加密密钥 | 独立秘密管理域 | 禁止提交 |

### 12.2 输出和日志规则

- 公开报告只记录发行版、版本、脱敏路径标记、错误码和 hash；不得输出用户名、完整本地路径、连接串、密码、token、API Key。
- 不在命令行参数、PowerShell 历史、IDE run configuration、日志、异常栈或 GitHub Issue/PR 中放置秘密。
- npm prefix/cache、JAVA_HOME、MySQL 配置、Ollama 模型目录等可能含个人路径，提交前脱敏。
- `.gitignore` 不是秘密管理工具；提交前检查 staged diff 和追踪文件。
- 任何秘密泄漏按撤销/轮换/事件记录处理，不以删除 Git 当前文件代替泄漏处置。

---

## 13. 命令副作用与授权分类总表

| 类别 | 示例 | 副作用 | 授权要求 |
|---|---|---|---|
| R0 本机只读 | Get-ComputerInfo、Get-CimInstance、Get-Volume、Get-NetTCPConnection、where.exe、Test-Path、Get-Content | 查询本机信息 | 单独只读环境检查授权；输出脱敏 |
| R1 会话临时变更 | PowerShell 变量、激活 venv | 改当前 Shell 会话 | 明确提示；不改系统 |
| R2 本地写入 | venv 创建、目录/ACL 创建、构建产物 | 写文件/权限 | 对应目录/权限专项授权 |
| R3 下载/安装 | Wrapper 首次运行、npm ci、pip install、安装器 | 联网、写缓存、执行脚本/安装软件 | 下载/安装专项授权 |
| R4 服务/系统变更 | Windows 服务注册、启动/停止、驱动、环境变量 | 系统级变更 | 每个组件专项授权 |
| R5 数据库连接 | MySQL 身份探针、Workbench 连接 | 建立数据库连接；只读查询仍是连接操作 | 数据库连接专项授权 |
| R6 数据库写操作 | 建库/账号/GRANT/DDL/DML/迁移 | 修改数据库状态 | 明确 DDL/DML 授权 |
| R7A 本机服务访问 | Ollama HTTP 版本/模型清单 | 访问已运行服务，不启动、不拉取、不推理 | 本机 HTTP 访问专项授权 |
| R7B 模型下载 | ollama pull | 写模型制品且可能联网 | 具体模型下载及适用网络/本地写入授权 |
| R8 模型推理 | embed API / 实际模型调用 | 模型加载、计算、生成运行证据 | 模型推理专项授权 |
| R9 外部服务 | 外部/付费 API、云模型 | 数据外发及费用 | 单独明确批准；默认禁止 |

命令同时涉及多个副作用类别时，必须同时满足所有适用类别的授权要求；任何一项授权缺失均不得执行。只读数据库探针属于 R5，不是 R0。Wrapper、npm/pip 可能隐式下载或执行脚本，不可标为纯只读。

### 13.1 已出现命令的具体定性

| 命令 | 分类 | 注意事项 |
|---|---|---|
| Get-ComputerInfo / Get-CimInstance / Get-Volume | R0 | 只读主机元数据，脱敏 |
| Get-Command / where.exe / Test-Path / Get-Content | R0 | 不启动命令目标，不修改文件 |
| java/javac/node/npm --version | R0（在已核验二进制路径后） | 先核验可执行文件来源 |
| nvidia-smi | R0 | 调用本机 NVIDIA 工具查询；不代表 GPU 推理 |
| npm config get prefix/cache | R0 | 可能暴露个人路径，输出脱敏 |
| py 启动器 | R0/R3 不确定 | 先核对已安装解释器及自动安装策略，避免自动下载 |
| venv 创建 | R2 | 写目录/脚本 |
| venv 内 ensurepip | R2 | 修改 venv，不修改基础解释器 |
| venv 激活 | R1 | 仅修改当前会话 |
| Maven Wrapper 首次运行 | R3 | 可能下载 Maven distribution 并写缓存 |
| npm ci | R3 | 清理 node_modules、下载包、运行生命周期脚本 |
| npm run build | R2/R3 视脚本 | 执行项目脚本并写构建产物，脚本可能联网 |
| MySQL 连接/身份探针 | R5 | 即使 SELECT 也是数据库连接 |
| MySQL 初始化/服务注册 | R4/R2 | 新数据目录初始化和系统服务变更，单独授权 |
| MySQL DDL/DML | R6 | 必须有明确数据库写操作授权 |
| Ollama 安装/启动 | R3/R4 | 安装和自动启动均须事先分别授权 |
| Ollama HTTP 探针 | R7A | 访问本机服务，不代表推理 |
| ollama pull | R7A/R7B/R2/R3 | 下载模型，需具体模型批准 |
| embedding 请求 | R7A/R8（写证据时另需 R2） | 实际推理及证据生成 |
| 外部 API | R9 | 默认禁止 |

---

## 14. 唯一安装、启动与验收主流程

下表为唯一执行次序。§8、§9、§10、§11、§13 和 §16 分别定义门禁或停止条件。只有已明确批准的操作可执行。模型路线未批准时跳过 O 阶段，仅可开展获批且不依赖 Embedding 的功能。

| 阶段 | 按序执行 | 前置与取证 |
|---|---|---|
| P1 | 只读核对 OS Edition/Build、CPU、RAM、GPU/驱动、磁盘、已有服务和端口 | 只读专项授权；历史快照不代替现况 |
| P2 | 批准目录、服务主体、ACL、回环端口和秘密注入；锁定工具链来源/版本/hash | 仅方案获批不执行任何写入 |
| P3 | 按授权安装工具链，建立 venv、准备依赖或构建缓存 | 分别批准安装、写入、脚本或下载 |
| M1 | 安装独立 MySQL 8.4 二进制 | 确认原 MySQL81 隔离，安装器不得自动操作旧服务或未经批准启动 |
| M2 | 初始化全新 16 KiB datadir，登记受控指纹，注册 Windows 服务 | 初始化、服务注册与目录权限分别授权 |
| M3 | 启动 Lab MySQL 服务 | 专项启动授权 |
| M4 | 核对实际主机侧服务、配置、路径、监听和 PID | §8.4 A，失败禁止连接 |
| M5 | 无默认 schema 的一次性引导身份核验已登记实例 | 独立连接授权，§8.4 A |
| M6 | 创建 Lab schema 与受限探针、迁移和应用账号 | 专项数据库写入授权；在实际执行连接先核验实例 |
| M7 | 分别核验独立探针、迁移器和应用池的实际常态连接 | §8.4 B，保持应用请求和自动初始化关闭 |
| M8 | 准备无 Gold 的独立数据库验收证据域并验 ACL | 专项存储/ACL 授权；如提前准备亦按本行验收 |
| M9 | 验收 WP-02 完整 DDL | §8.5，专项 DDL 授权 |
| M10 | 验收事务和并发 | 专项 DML/测试授权 |
| O1 | 核对目标 Ollama 官方支持、资源、安装器来源、签名、版本和 SHA-256 | §4、§9；Build 22000 等不合格即停止 |
| O2 | 安装 Ollama；按已批准方式启动 | 分别批准安装和启动；预先处理自动启动、更新、回环与禁云，不能约束时停 |
| O3 | 核对版本、进程、实际监听回环、禁云/回退配置；按批准执行版本或清单 HTTP 探针 | 探针属于独立服务访问，不自动启动服务或调用模型 |
| E1 | 准备受控证据根及主体，配置 staging/sealed/ledger，验证有效 ACL、提交/隔离机制和备份策略批准状态 | §11，专项授权；不得在任一模型运行取证之后补建 |
| O4 | 下载获批的具体模型，确认完整 digest 后构建并核对 ModelArtifact/Profile | 单独授权具体下载，版本和摘要不符则停止 |
| O5 | 单独批准推理，验证实际执行证据及资源 | E1、O3、O4 均须通过；§9.4 不可复现路径限制生效 |
| A1 | 启动/放行获批后端及前端，按需要做集成验收 | M7/M9/M10 与启用的模型依赖须就绪；保持 strictPort、原 API 前缀、回环与既有授权 |

## 15. 验收矩阵

以下是候选验收规格，所有真实环境项目当前均 Not Run。

| ID | 验证内容 | 通过证据 | 当前状态 |
|---|---|---|---|
| ENV-01 | OS edition/build/lifecycle | 当前系统信息及官方支持矩阵 | Not Run |
| ENV-02 | CPU/RAM/磁盘空间 | 硬件与卷信息 | Not Run |
| ENV-03 | GPU/驱动/VRAM | nvidia-smi 与官方驱动要求 | Not Run |
| ENV-04 | JDK/IDEA/Maven 实际 JDK 一致 | 路径、版本、IDEA 设置核验 | Not Run |
| ENV-05 | Wrapper/JAR/distribution checksum | 锁定配置及校验行为证据 | Not Run |
| ENV-06 | Node/npm/lockfile/原生依赖 | package/lock、安装和构建记录 | Not Run |
| ENV-07 | Python/venv/pip/wheel 兼容 | 解释器绝对路径、ABI、wheel/hash | Not Run |
| ENV-08 | MySQL 8.4 服务与目录隔离 | 服务名、二进制、配置、datadir、端口映射 | Not Run |
| ENV-09 | MySQL 连接后实例身份 | server_uuid、版本、端口、datadir、schema、账号 | Not Run |
| ENV-10 | InnoDB/page/row format/collation/sql mode | 实例配置和表级元数据 | Not Run |
| ENV-11 | WP-02 完整 DDL 与 129 FK | 全目录安装报告及外键核对 | Not Run |
| ENV-12 | 事务/CAS/锁序/死锁/回滚 | WP-02/W-RACE 实际测试证据 | Not Run |
| ENV-13 | Ollama OS/驱动/安装器/服务 | OS 支持、签名/hash、版本、监听 PID | Not Run |
| ENV-14 | ModelArtifact/Tokenizer/实际 Token 证据 | WP-05 身份前像与执行证据；不足时 not_reproducible | Not Run |
| ENV-15 | 资源与延迟基线 | RAM/VRAM/CPU/磁盘/延迟测量 | Not Run |
| ENV-16 | 端口/strictPort/代理/回环监听 | PID、地址、端口和路由核验 | Not Run |
| ENV-17 | staging→sealed→ledger 完整性 | 文件清单、摘要、账本、拒绝路径 | Not Run |
| ENV-18 | ACL/SACL/审计和主体分离 | ACL 导出、审计事件和主体矩阵 | Not Run |
| ENV-19 | 备份/恢复隔离 | 新根恢复及全量摘要/引用验证 | Not Run |
| ENV-20 | 密钥、Gold 与日志脱敏 | staged diff、秘密扫描、访问矩阵 | Not Run |
| ENV-21 | 分层健康探针和故障关停 | Process/Listener/Config/Dependency/Functional 证据 | Not Run |
| ENV-22 | Lab 与正式 OA 完全隔离 | 连接目标、凭据、路径、仓库审查 | Not Run |

### 15.1 验收状态不得混用

- 静态规格完成：文档结构和约束齐全；
- 静态审查通过：源码/DDL/配置文本的静态检查通过；
- 已安装：安装器和软件真实安装完成；
- 已配置：服务/路径/账号/端口等真实配置完成；
- 已测试：测试真实执行并有结果；
- 已独立核验：由非实施者检查实际源码/运行证据；
- 已验收：负责人明确确认。

任何一个状态不能替代另一个状态。

---

### 15.2 SEAL-FT 封存协议故障注入矩阵（新增规格）

以下为规格测试，不代表已执行。测试环境必须是负责人另行批准的隔离 Lab 环境；禁止在正式 OA、现有 MySQL81 数据或 Gold 上执行。

| ID | 注入点/场景 | 必须观察到的结果 | 状态 |
|---|---|---|---|
| SEAL-FT-01 | 两个提交者并发申请同一 seal_id | 仅一个登记成功；另一个拒绝；账本无重复 ID/分叉 | Not Run |
| SEAL-FT-02 | LedgerRecord 写入中途终止进程 | 无完整 Record/Marker 时不可消费；临时残片隔离 | Not Run |
| SEAL-FT-03 | Record FlushFileBuffers 前后强制终止 | 重启后完整读回才可继续；不完整对象不被接受 | Not Run |
| SEAL-FT-04 | package 同卷发布前后终止 | 仅完整且摘要一致的 sealed 对象可进入下一阶段；孤儿对象隔离 | Not Run |
| SEAL-FT-05 | CommitMarker 写入或发布窗口终止 | 无有效 Marker 时不可消费；禁止覆盖残缺最终对象 | Not Run |
| SEAL-FT-06 | Marker 持久化成功但调用方未收到成功响应 | 恢复读取 Record/Marker/package 全部一致后幂等确认，不重复提交 | Not Run |
| SEAL-FT-07 | 并发账本尾更新、previous hash 分叉或重复 seal_id | 串行锁/尾校验拒绝提交；全局 fail-closed | Not Run |
| SEAL-FT-08 | 篡改、删除、截断 LedgerRecord/Marker 或 sealed 文件 | hash/清单/链校验失败，隔离且不部分消费 | Not Run |
| SEAL-FT-09 | 写者未退出或仍持有写句柄 | WRITE_FROZEN 不成立，禁止复制与发布 | Not Run |
| SEAL-FT-10 | ACL 撤销后原运行主体尝试重新打开写句柄 | 写入失败；句柄门禁仍有效；否则测试失败并停止启用 | Not Run |
| SEAL-FT-11 | 快照复制期间源变化、reparse point 或硬链接 | 检测差异/危险对象，整包隔离 | Not Run |
| SEAL-FT-12 | 发布后篡改、模拟断电重启并从 checkpoint 恢复 | 只接受完整一致的提交切点；不覆盖历史；异常整包隔离 | Not Run |

每项必须保存：测试主机/Windows/NTFS/存储设备版本、注入方法与时点、运行主体、进程实例及句柄观察、原始文件清单、SHA-256、Record/Marker hash、previous hash 链、重启后状态和恢复动作。不能获取足够原始证据时测试记为 Blocked/Not Run，不得记为 Pass。

## 16. 故障停止、回滚与恢复

此节仅定义 §14 主流程的停止与恢复条件。

1. 当前 OS 不满足官方支持条件时，停止对应软件安装；不得绕过检查。
2. MySQL 服务、配置、datadir、端口或连接后身份任一不匹配时，停止所有数据库操作；不得尝试默认端口或旧服务回退。
3. MySQL DDL/事务/并发验收失败时，保留隔离实例和失败证据，提交 WP-02 兼容性报告；不得修改冻结 DDL 规避问题。
4. Ollama 版本、监听、模型 digest、Tokenizer 或运行身份不匹配时，不发起 embedding 请求。
5. Token 证据不足时执行 §9.4 的全部降级与拒绝规则。
6. staging/封存校验失败时整体隔离，不允许部分封存或覆盖历史包。
7. 备份恢复失败时不覆盖原数据，不将不完整恢复根接入业务。
8. 停止/回滚只针对本轮明确启动且身份已核验的 Lab 服务；不对同名或同类系统进程执行宽泛终止。
9. 任何回滚涉及 Windows 服务、系统变量、驱动、数据库目录或凭据时，必须取得单独授权。
10. 不使用未批准模型、云 API、旧 MySQL、默认端口或其他后端作为自动降级方案。

---

## 17. 待负责人决策事项

| 编号 | 决策事项 | 当前状态 | 影响 |
|---|---|---|---|
| WP06-D01 | MySQL 8.4 LTS 作为独立 Lab 实例方向 | **负责人已同意方案方向** | 精确补丁/安装包仍待部署前批准 |
| WP06-D02 | MySQL 服务名 `MySQL84Lab` 与端口 13306 | 候选，待部署前批准 | 不能影响 MySQL81 |
| WP06-D03 | MySQL 数据/日志/配置实际路径和服务主体 | 待负责人决定 | 服务隔离与权限 |
| WP06-D04 | MySQL 运行/迁移/探针账号与权限 | 待负责人决定 | 最小权限 |
| WP06-D05 | 当前 Windows Edition/Build 是否满足目标 Ollama 支持范围 | 待重新核验 | 不满足则停止 Ollama 部署 |
| WP06-D06 | JDK 17 发行版/补丁及 Maven Wrapper 版本 | 待核验/批准 | 构建可复现 |
| WP06-D07 | Node/npm 精确版本 | 待核验/批准 | 前端依赖兼容 |
| WP06-D08 | Python 精确版本和 wheel 依赖集 | 待核验/批准 | 离线工具兼容 |
| WP06-D09 | Ollama 版本、自动更新策略与服务启动主体 | 待负责人决定 | 服务漂移与本机安全 |
| WP06-D10 | 最终模型 tag/digest、Tokenizer 和资源预算 | 待负责人决定 | WP-05 ModelArtifact |
| WP06-D11 | 代码、模型、DB、证据、Gold 和备份的实际路径 | 待负责人决定 | 磁盘与隔离 |
| WP06-D12 | staging/sealed/ledger ACL、SACL 和审计主体 | 待负责人决定 | 证据防篡改 |
| WP06-D13 | 账本签名/外部不可变副本及密钥保管 | 待负责人决定 | 管理员威胁边界 |
| WP06-D14 | 备份频率、RPO/RTO、保留期限和销毁审批 | 待负责人决定 | 恢复与合规 |
| WP06-D15 | Gold 独立托管和评测主体 | WP-09 协同决定 | 评测隔离 |
| WP06-D16 | API、Vite、Ollama、MySQL 最终端口 | 候选值待核验 | 服务路由 |

负责人同意 MySQL 8.4 方向，不等于已决定上述具体安装参数、账号、目录、端口或数据库操作。

---

## 18. 官方资料

以下为本轮审查依据。执行安装前必须重新核对目标精确版本的官方要求、签名、hash 和安全公告。

1. Spring Boot 3.2.5 System Requirements：<https://docs.spring.io/spring-boot/docs/3.2.5/reference/html/getting-started.html#getting-started.system-requirements>
2. Apache Maven Wrapper：<https://maven.apache.org/tools/wrapper/>
3. IntelliJ IDEA JDK selection：<https://support.jetbrains.com/hc/en-us/articles/40252201177618-Which-JDK-is-IntelliJ-IDEA-using-for-your-project>
4. Node.js Release Schedule：<https://github.com/nodejs/Release#release-schedule>
5. npm ci：<https://docs.npmjs.com/cli/v11/commands/npm-ci/>
6. node-gyp Windows：<https://github.com/nodejs/node-gyp#on-windows>
7. Python Windows Install Manager：<https://docs.python.org/3.14/using/windows.html>
8. Python venv：<https://docs.python.org/3.14/library/venv.html>
9. Python ensurepip：<https://docs.python.org/3.14/library/ensurepip.html>
10. MySQL 8.4 Releases：<https://dev.mysql.com/doc/refman/8.4/en/mysql-releases.html>
11. MySQL 8.4 Multiple Windows Servers：<https://dev.mysql.com/doc/refman/8.4/en/multiple-windows-servers.html>
12. MySQL InnoDB Limits：<https://dev.mysql.com/doc/refman/8.4/en/innodb-limits.html>
13. MySQL Foreign Keys：<https://dev.mysql.com/doc/refman/8.4/en/create-table-foreign-keys.html>
14. MySQL Binary Collations：<https://dev.mysql.com/doc/refman/8.4/en/charset-binary-collations.html>
15. MySQL Password Security：<https://dev.mysql.com/doc/refman/8.4/en/password-security-user.html>
16. Ollama Windows：<https://docs.ollama.com/windows>
17. Ollama GPU：<https://docs.ollama.com/gpu>
18. Ollama FAQ：<https://docs.ollama.com/faq>
19. Ollama Embeddings API：<https://docs.ollama.com/api/embed>
20. Ollama API Authentication：<https://docs.ollama.com/api/authentication>
21. Microsoft Windows 11 Enterprise Lifecycle：<https://learn.microsoft.com/en-us/lifecycle/products/windows-11-enterprise-and-education>
22. Microsoft Windows 11 Release Information：<https://learn.microsoft.com/en-us/windows/release-health/windows11-release-information>
23. Microsoft icacls：<https://learn.microsoft.com/en-us/windows-server/administration/windows-commands/icacls>
24. Microsoft Audit File System：<https://learn.microsoft.com/en-us/windows/security/threat-protection/auditing/basic-audit-object-access>
25. Vite server options / strictPort：<https://vite.dev/config/server-options.html#server-strictport>

---

## 19. V0.4 定向修订追踪

| 问题 | 修订位置 | 状态 |
|---|---|---|
| R2-01 首次与常态连接 | §8.4、§14 M1～M10 | 继承 V0.3，规格闭环；数据库 Not Run |
| R2-02 Token 与归一化 | §9.3–§9.4、§16 | 继承 WP-05，运行 Not Run |
| R2-03-A 账本提交原子性与持久性 | §11.3.1–§11.3.2 | 增加 Record/Marker 双对象提交、持久化读回、hash chain、单写者锁与 fail-closed；目标环境故障注入 Not Run |
| R2-03-B 写入冻结与快照一致性 | §11.3.3 | 增加写者停机、ACL 收敛、拒绝写/删共享句柄、reparse/hardlink 拒绝、同卷快照复制及发布前后摘要复核；实际 ACL/句柄/快照 Not Run |
| R2-03-C 崩溃恢复 | §11.3.4、§11.5 | 补齐各提交窗口与幂等恢复规则；恢复测试 Not Run |
| R2-04 顺序与授权 | §10、§13、§14、§16 | 继承 V0.3，唯一主流程与累积授权不变 |
| R2-05 解释器路径 | §7.2–§7.3 | 继承 V0.3，命令 Not Run |

Windows API 的 FlushFileBuffers、CreateFile 写入共享语义及 MoveFileEx MOVEFILE_WRITE_THROUGH 仅作为候选实现依据，不能替代目标 Windows/NTFS、存储设备和故障注入验证。若原子可见性、禁止覆盖或持久性无法被证明，文件账本路线保持禁用并提交替代方案，不得降低提交门禁。

完整修订见 [V0.4 修订说明](../reviews/WP-06_V0.4_REVISION_REPORT.md)及 [修订后复核记录](../reviews/WP-06_CHATGPT_POST_REVISION_REVIEW_V0.4.md)。

## 20. 交付状态与停止条件

- **版本**：WP-06 V0.4 候选规格。
- **V0.1 / V0.2 / V0.3**：历史原件保留，不覆盖。
- **V0.3 复审**：R2-01、R2-02、R2-04、R2-05 达到规格要求；R2-03 要求补充账本原子提交/持久性及写入冻结/快照协议。
- **V0.4 修订**：补充 Record/CommitMarker 两阶段账本协议、hash chain、独占写者冻结、句柄门禁、同卷快照、崩溃窗口及 SEAL-FT 故障注入规格。
- **修订后复核**：ChatGPT 对 V0.4 的文本与内部一致性进行复核；因修订与复核由同一 ChatGPT 执行，不将其描述为不同主体的独立审查。
- **Codex 独立复核**：待执行；不得以 ChatGPT 自检替代。
- **负责人验收**：Pending。
- **MySQL 8.4 方案方向**：负责人已同意；具体安装参数与实际安装仍未批准。
- **OS/驱动/工具链安装**：Not Run / Not Authorized。
- **MySQL 服务注册/连接/建库/账号/DDL/DML**：Not Run / Not Authorized。
- **Ollama 安装/模型下载/推理**：Not Run / Not Authorized。
- **ACL/SACL/封存/账本/备份/恢复实际配置**：Not Run / Not Authorized。
- **SEAL-FT-01～SEAL-FT-12**：仅新增验收规格，全部 Not Run。
- **P02 业务代码开发**：Not Authorized。

本轮只完成规格修订和静态复核，不代表账本实现、NTFS 原子性、断电持久性、ACL、快照、备份或恢复已在真实环境通过。等待 Codex 复核及负责人最终验收；环境准备、WP-07 及 P02 仍受各自授权约束。