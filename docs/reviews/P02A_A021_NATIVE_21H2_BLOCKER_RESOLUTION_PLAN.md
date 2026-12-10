# P02a / A-02.1｜Windows 21H2 原生 MySQL84Lab 阻塞解除规划与专项自审

[Codex Plus/只读研究与技术自审] [P02a / A-02.1] [61698917415d1269eec51ab3bc8c80adc003d515]

2026-12-09，北京时间。状态为 **方案 A 可继续研究，当前宿主实施 STOP，A-02.1 BLOCKED**。此文供 ChatGPT（03）独立审查和负责人裁定。L-025 提供常规 Lab 执行授权，本轮授权范围是只读研究和独立分支上的报告。

## 1. 结论与启动判据

| 负责人问题 | 结论 |
| --- | --- |
| 21H2 能否继续 MySQL 8.4 实验 | 历史上 8.4.13.1 已在该系统启动并监听，证明有限的技术可行性。21H2 已结束更新，Oracle 公开矩阵无法证明该精确版本组合受支持。只读准备可继续。受控实验仅能在宿主稳定、支持偏差获负责人明确接受且全部入场门禁通过后进行。当前窗口有 Setup 活动，禁止进入实施。 |
| Ollama 能否关闭 | 可以保持关闭。A-01→A-02.1 的数据库依赖链无 Ollama、模型或生成调用。WP-06 §4.1/O1 在 Build 22000 上继续 STOP。 |
| 管理员能否解决 SCM 和 ACL | 具有相关 Windows 权限的提升令牌可以申请 SCM 权限、配置 Lab 服务和授予 ACL。当前令牌未提升且 SCM CREATE_SERVICE 返回 5。现有服务优先原位整改，实际能力还需在提升会话重测 Lab 服务权限、目录有效访问和策略。 |
| 如何隔离 | 独立 Windows 运行主体和 SID，单独二进制/配置、data/log/tmp、受控 UUID，Classic 仅 IPv4 回环，禁用 X、命名管道及共享内存，验证有效防火墙和进程/监听归属。SQL 引导、迁移、应用、观察各用独立身份和证明链。 |
| 可原位整改什么 | Lab 服务账号、目录 ACL、配置、监听和日志路径，外加受控的主机防火墙。UUID 可独立取证时复用该实例。MySQL81 的原服务、配置、目录、账号、数据库和监听受保护。 |
| 何时需要重建或重装 | 仅当二进制/包来源无法补证或发现污染时才需要独立重部署二进制。发现 datadir 重叠、克隆、UUID 不可信、页大小错误或初始化参数不兼容时，保全原目录，另建全新 datadir 和身份。一般无需重装 Windows 或重新安装已核验的 Lab 二进制。 |
| JDBC 精确候选 | Java 17 / Spring Boot 3.2.5，Connector/J 26.10.0（一个明确版本覆盖），HikariCP 5.0.1（沿用 BOM）。真实兼容性、制品和变体测试待验收，技术选型待批准。 |
| 何时执行 DB-00 | 宿主状态稳定、D09 和依赖参数已定、WP-06 M1～M8 全部有真实证据、迁移原件和空库恢复点已固定、迁移器实际连接已核验时执行。按 L-025 在明确目标和清单内进行。 |
| 还剩多少退出条件 | §7 所列 15/15 仍开放，其中 5 项已有明确主机偏差或缺证，余项需要运行或恢复证据。迁移 0/9，结构和约束实测为 Not Run。 |
| 是否需要修改正式规格 | 未证实需要改 WP-02、WP-07 或冻结契约。21H2 继续做真实实验存在宿主支持偏差，且早期交付明确要求受支持宿主。须登记并由负责人裁定受控实验是否准入。若适用条款要求受支持宿主，则须由负责人版本化决定范围，再实施。 |

## 2. 基线、证据来源和只读结果

用 GitHub PR API、GitHub 递归树以及本地不可变 Git 对象交叉核对。部署基线来自 PR #10 的 head 分支 p02/a02-1-g0-06-authorized，PR #10 的 base 是 PR #9 的 head。研究分支 codex/research-p02a-a021-native-21h2-plan 从上述固定 SHA 分出。本地原目录位于较早的 review/p02a-a02-independent-review（HEAD 5a5d2afc17ff8bf429638cbe10e4d995b8bf9bd7，远端 2835a05019cb984deeb72b82adbac7d9fe3b1686），已有修改和未跟踪资料。本轮使用独立干净工作树，原工作树留存。PR #9、#10 回读均为 Draft/Open。[PR #9](https://github.com/zoujunh/OA-Knowledge-Lab/pull/9) · [PR #10](https://github.com/zoujunh/OA-Knowledge-Lab/pull/10) · [基线 GitHub 树](https://api.github.com/repos/zoujunh/OA-Knowledge-Lab/git/trees/61698917415d1269eec51ab3bc8c80adc003d515?recursive=1)

| 固定输入 | GitHub Blob SHA |
| --- | --- |
| [WP-06 V0.4](../design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.4.md) | 3a050117f79326ad4d261147c3bd8176ca152125 |
| [WP-07 V0.3-R2](../tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md) | d54794c97ce5a046177bc6f4935b43ba41e987b1 |
| [WP-02 V0.2 R1](../design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md) | bfa8df926049c0146d8f0604d67476902b39224f |
| [A-02.1 执行任务书](../tasks/P02A_A021_MYSQL84_LAB_EXECUTION.md) | bfed6b062ab19bae0606a26477e6eb2afdc0af30 |
| [决策 L-025](../DECISIONS.md#l-025负责人授权-p02-全阶段实施及适用专项门禁执行) | 5baf2ac929ef4fc5ff36c256fde4794d2a229549 |
| [项目状态](../PROJECT_STATUS.md) | 9035c9bd432f7a70aa600aceed037a5b9877951a |
| [原 A-02.1 交付](../deliveries/P02A_A021_FINAL_DELIVERY.md) | 569e10936e6ab17ec4c38142f60fc0a867c90605 |
| [原主机与网络核验](../deliveries/P02A_A021_MYSQL84_HOST_IDENTITY_AND_NETWORK.md) | cfdb85814dd3ff181f32ca257b42a497352728d3 |
| [原 JDBC 候选报告](../deliveries/P02A_A021_JDBC_POOL_CANDIDATE.md) | 45681191ea145bb8c9d32a3cd9754f7cdddc2a95 |
| [原迁移执行报告](../deliveries/P02A_A021_MIGRATION_EXECUTION_REPORT.md) | 0107637d75a2968b9dfd14fb4f81ea09473eba21 |
| [后端 POM](../../backend/pom.xml) | edf7eac7fc8f8b45c1b11eb8d589bd0ca89a8f92 |

P01-02 七份冻结文件在独立冻结 ref docs/p01-02-contract-v09 @ 0bc14643f50d946971715ecdc9349a59d7d65605 回读，与 A-00 登记的七个 Blob 全部一致。PR #10 树内引用该冻结 ref，七个路径均位于冻结 ref，未在研究分支复制。WP-02/06/07 的 Blob 与正式记录一致。L-025 与 A-02.1 状态匹配，A-02.2 未启动。[A-00 基线](../implementation/P02A_BASELINE_AND_AUTHORIZATION.md) · [冻结 ref 树](https://api.github.com/repos/zoujunh/OA-Knowledge-Lab/git/trees/0bc14643f50d946971715ecdc9349a59d7d65605?recursive=1)

| 证据分类 | 脱敏摘要 |
| --- | --- |
| 本轮实测，约 20:05 | 注册表与 CIM 报 OS Enterprise、21H2、22000.2176、x64，启动时间 18:48:03。20:05 和 20:12 均观察到 SetupHost 与 wuauclt。更新终态未知，功能版本仍为 21H2。 |
| 本轮实测，Windows 令牌 | Interactive=True，TokenElevation=0，TokenElevationType=3（受限令牌），有效 Administrators 角色 False。以 OpenSCManagerW 请求 CONNECT（0x1）成功，请求 CONNECT 加 CREATE_SERVICE（0x3）Win32=5。成功句柄即时关闭，服务创建调用 0。 |
| 本轮实测，服务/监听 | MySQL81 Running/Auto，SCM PID 7188，mysqld 子 PID 8540 持有 [::]:3306、[::]:33060。MySQL84Lab Stopped/Manual，SCM PID 0，无 3307、13306、33061 监听。两者注册 StartName 为 NetworkService，均为 SERVICE_SID_TYPE_NONE。 |
| 本轮实测，防火墙/配置 | 有 Public 网络分类，ActiveStore 三个配置文件 Enabled=False。只读 Lab 配置显示 3307、mysqlx_port=33061，未匹配 Classic bind-address 和 X 禁用参数。配置 SHA-256 见下。20:12 补查没有显式 tmpdir 或 innodb_page_size，程序/配置 ACL 可读且均有 NetworkService ACE。Lab datadir ACL 和 auto.cnf 均访问拒绝。配置文字不证明有效参数。 |
| 本轮实测，登记映像 | SCM 显式引用的文件元数据 ProductVersion/FileVersion 均为 8.4.13.1，Authenticode Valid，SHA-256 如下。安装原包、已运行 Lab 映像、SQL 版本、独立 UUID 和完整有效 ACL 仍待证明。 |
| 历史证据 | 12-08 Lab 启动后 3307/33061 曾通配，配置写入及读取 auto.cnf 被拒。12-09 较早状态记录为两个服务均停止，本轮 MySQL81 已运行，以本轮时间戳为准。19:46 的 R6 记录有新 25H2 部署活动，不能用旧进度推断本轮终态。 |
| 本轮静态复算 | 在固定工作树执行 node backend/db/verify-migrations.mjs，退出 0。63 表（含 7 辅助）、173 显式键、220 CHECK、4 STORED 生成列、129/59 FK 逐项静态核对，见 §6。220 为本轮迁移文本的 CHECK 计数。 |
| 本轮未执行 | 软件/驱动/依赖安装或下载、Maven 构建、服务/防火墙/系统修改、连接/账号/DDL/DML、真实池、拒绝与恢复实验均 Not Run。Vendor POM 仅获取文本元数据。历史的 141 项 Maven 通过基于替身，不作为本轮结果。 |

~~~text
SCM registered Lab image SHA256  2b9ee196d901f07b78497aa1814d0c5693f579fc0b77748d182c4ccbbb6d6430
Lab option file SHA256            95e04faeda2b721d30c838658e2cae07be269fca06e6ac05aa6aa8dae0bbd657
~~~

[升级后原始证据索引](../reviews/P02A_POST_OS_UPGRADE_GATE_MATRIX.md) · [R6 安装诊断](../deliveries/WINDOWS_25H2_UNEXPECTED_INSTALL_R6.md)

## 3. WP-A｜宿主兼容性与实验边界

Microsoft 明确 Windows 11 Enterprise 21H2 于 2024-10-08 结束更新。Oracle 现行平台矩阵对 Windows 客户端列出 x86_64 和最新两个主要发行版，对此精确 21H2 Build 无明确支持承诺。MySQL 8.4 Windows x64 需要 Visual C++ 2019 Redistributable。已观测到签名有效的 8.4.13.1 本地映像，发行说明可对上版本，安装原件、架构及 VC 运行库须在 M1 补证。历史启动说明程序曾可加载，不能证明 SQL、页大小、TLS、可靠性或补丁支持。所查 8.4.13/8.4.13.1 发布说明未定位到特指 21H2 Build 22000 的兼容故障，仍须实测服务、日志、连接及恢复。 [Microsoft 生命周期](https://learn.microsoft.com/en-us/lifecycle/announcements/windows-11-21h2-end-of-updates-enterprise-education) · [Oracle 支持矩阵](https://www.mysql.com/support/supportedplatforms/database.html) · [Windows 安装要求](https://dev.mysql.com/doc/refman/8.4/en/windows-installation.html) · [8.4.13](https://dev.mysql.com/doc/relnotes/mysql/8.4/en/news-8-4-13.html) · [8.4.13.1](https://dev.mysql.com/doc/relnotes/mysql/8.4/en/news-8-4-13-1.html)

| 类别 | 适用条件和允许范围 |
| --- | --- |
| 可以继续 | 只读盘点、源码和制品元数据复核、冻结 SQL 的静态逐项对账、方案编制。 |
| 有条件继续 | 若仍为 21H2，支持偏差经负责人明确接受，Windows 无活动的功能升级/待重启，批准的独立 Lab、仅合成数据、仅回环、有效防火墙、干净恢复点、已核实 MySQL81 业务影响为零，方可进入受控 Lab 实施。宿主风险包括系统不再获得安全更新以及故障难以获得上游支持。风险接受限本实验窗口。 |
| 必须停止 | 安装/重启状态未确认，宿主支持偏差未裁定，主机身份或防火墙门禁失败，需越过旧实例保护边界，或证据与批准清单不符时停在当前步骤。若 OS 版本因既有升级任务改变，重新建立只读基线后再审，不能复用 21H2 现场证据。 |

本案不调整 OS 安装任务、策略或驱动。WP-06 §14 允许跳过未获准的 O 阶段。A-02.1 任务书 §3–8 的 DB/身份验证可以在 Ollama 全程关闭的条件下推进。对 22000 的 Ollama STOP 保留。 [WP-06 §4、§8、§14](../design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.4.md) · [Ollama Windows 要求](https://docs.ollama.com/windows)

## 4. WP-B/C｜原位隔离候选与操作矩阵

### 4.1 Windows 主体、权限和前置保护

推荐让 **MySQL84Lab 的实际登录主体**改为虚拟账户 NT SERVICE\MySQL84Lab，使用专用 SID 验证和目录授权。本机管理员负责当前服务配置、路径、ACL、防火墙等操作，常态 mysqld 不使用该管理员令牌。以 SCM Log On 属性或受控 ChangeServiceConfigW 指定服务账户。实施人员可用提升后的 services.msc，仅进入 MySQL84Lab 属性的「登录」页，输入 NT SERVICE\MySQL84Lab 并保持虚拟账户密码为空，保存后先回读 SCM，再按 M3 启动。虚拟账户自身的 TokenUser 与 sc.exe qsidtype 表示的附加服务 SID 是两项不同观测。核对实际父子进程 TokenUser、组 SID、权限与访问检查。StartName 或单独添加服务 SID 不足以证明实际主体已迁移。若目标版本未通过虚拟账户试验，备选为单独本机非管理员服务用户，仅授予服务登录权，拒绝交互/远程交互且秘密由 Windows SCM 的受控入口管理。策略无法限定时停止，保留 MySQL81 现有主体。 [Microsoft 服务账号](https://learn.microsoft.com/en-us/windows/security/identity-protection/access-control/service-accounts) · [SCM 权限](https://learn.microsoft.com/en-us/windows/win32/services/service-security-and-access-rights) · [Service SID 类型](https://learn.microsoft.com/en-us/windows/win32/api/winsvc/ns-winsvc-service_sid_info)

管理员执行前先保存 Lab SCM 配置及服务安全描述符、注册映像和配置 SHA-256、datadir 当前标识、Lab 路径 SDDL、有效防火墙策略及旧实例服务/进程/监听快照。保存 MySQL81 配置的脱敏哈希和目录访问边界，限只读。对 MySQL81 目录权限以 ACL 与实际 Lab token 的 AccessCheck 检验拒绝，不向旧目录写试验文件，不连接旧实例。Lab datadir 来路、保护边界和有效访问不清楚就停止。管理员重新运行两种 OpenSCManagerW 只读句柄测试，并以 OpenServiceW 测 Lab 的 QUERY_CONFIG、CHANGE_CONFIG、START、STOP 与 READ_CONTROL 适用权。重新注册只在服务注册本身不可修复并确有 CREATE_SERVICE 时另行实施。

### 4.2 整改矩阵和恢复动作

| 当前偏差 | 待批准目标和变更依赖 | 验收命令或方法（下轮） | 风险与回滚 |
| --- | --- | --- | --- |
| NetworkService 共用，SID NONE | 提升会话固定当前服务停止状态，核对可用的虚拟账号和服务登录权，仅变更 MySQL84Lab。复用已有服务注册。 | sc.exe qc MySQL84Lab、sc.exe qsidtype MySQL84Lab、Get-CimInstance Win32_Service。通过 OpenProcessToken/GetTokenInformation 核验运行主体与服务 SID，关联 SCM 父 PID 和真正监听子进程。记录旧实例同一时段对照。 | 账号/登录权不符可出现 1069。保持 Lab 停止并恢复该服务原配置的已核验内容；恢复的是配置快照，原共享主体的 Lab 不得带着旧风险启动。 |
| ACL 不完整，日志/临时目录缺证 | 对 Lab 专用程序、DLL、配置和证书仅赋予读/执行；专用 data/log/tmp 赋予核准的修改权限。管理员/SYSTEM 保留管理，按最小范围移除 Lab 根的无关继承授权。备份和证据由各自账号管理，DB 服务不获得写入证据库权限。检查父目录、硬链接/重解析、同步目录以及配置实际解析路径。 | Get-Acl、icacls /verify、Resolve-Path、文件顶层与子树 ACL 采样。用 Windows 有效访问核对 Lab token 可读/写清单，验证 Lab 对旧目录无业务数据的读写访问、旧 NetworkService 及普通用户无法写 Lab。 | 改错根目录会影响旧业务。只对登记的 Lab 路径生效；核对路径和卷身份后按快照恢复 Lab ACL，保持旧目录原样。 |
| Classic 历史为 [::]:3307 | 显式配置 bind-address=127.0.0.1。端口推荐保留已登记的 3307（需正式批准、全地址族重验无冲突），13306 是仅备用的待批候选。命名管道和共享内存保持禁用。 | 启动前审查准确 mysqld 与 --defaults-file；获准后验证配置。启动后 Get-NetTCPConnection -State Listen，按实际进程树筛出所有关联端口，只允许 127.0.0.1:批准端口。重复检查 NIC 地址、0.0.0.0、::、::1 以及意外端口。 | 固定端口冲突或回落到默认配置即停止 Lab。重新审查目标端口，不选 3306 或无记录的临时端口。 |
| X 历史为 [::]:33061 | 在独立配置 [mysqld] 设置 mysqlx=0，核对配置语法及版本；去除或归档原 Lab 专用 X 相关设置。 | 按全部 Lab PID 查监听，确认无 33060/33061 及其他 X 端点；旧 MySQL81 的 33060 以父子 PID 识别。身份门禁后的只读 SQL 核对 mysqlx 插件非 ACTIVE。 | X 仍在监听即保持 Lab 停用；如有未来启用需求，另行审批独立回环端口和隔离证明。 |
| 有效防火墙配置文件停用 | 先审查 GPO/MDM 来源、现行规则和旧 MySQL81 依赖，再按获批主机策略恢复相关配置文件，保留原规则。Lab 无外部入站放行；确需额外阻断时只用可核对的 Lab 二进制/端口/接口规则。 | Get-NetConnectionProfile、Get-NetFirewallProfile -PolicyStore ActiveStore、Get-NetFirewallRule -PolicyStore ActiveStore 及对应 Port/Application/AddressFilter。复核策略来源、所有可用网络配置文件、无 Lab 宽泛 Allow。授权后用受控独立测试机仅做 Lab 端口的 IPv4/IPv6 TCP 阴性验证，本机回环正例；无 MySQL81 探测。 | 恢复配置文件会改变整机过滤，包括现有 3306/33060。若无法在不修改 MySQL81 及其预期可达性的条件下验证，或需要覆盖 GPO，停在 Lab 启动前提请裁定。变更失败时保持 Lab 停止，管理员按批准的差异清单回退本轮策略变更。 |
| 未核验 Lab UUID、16 KiB、目录来路 | 管理员从已解析的独立 datadir 的 auto.cnf 提取 server-uuid，登记 UUID、目录卷/文件标识、创建来源、已知初始化参数和配置/制品摘要。确认并非复制旧实例，单独保留登记。 | Get-Item、Resolve-Path、Get-FileHash 与受控读取 auto.cnf；第一条合规 SQL 后核对 @@server_uuid、@@datadir、@@innodb_page_size 等。公共报告只存标记或摘要。 | UUID 缺失、派生自复制、目录重叠或 page size 错误时保持 Lab 停止。保全原件另建新 Lab datadir，不手编 UUID、不改旧 datadir。 |
| 实际运行映像未证实 | 将已批准制品与源 MSI/ZIP 摘要、签名、绝对路径、SCM CommandLine、运行映像及配置摘要对齐。 | Get-CimInstance Win32_Process 追踪 PID/ParentProcessId/CreationDate/ExecutablePath/CommandLine，结合 Get-AuthenticodeSignature、Get-FileHash 和 Get-NetTCPConnection。运行映像与注册映像证据同时保留，映像/参数读取拒绝即门禁未过。 | 路径或签名不符先停止 Lab，保全原证据。若签名有效但包摘要缺失，先向安装人补原包和安装记录，不能用哈希二进制代作包摘要。 |
| 缺引导和常态连接身份 | 按 §4.3 / §5，主机旁证先于连接。为每条实际连接建立服务器身份和会话来源证明。 | 首次连接先验证独立登记，常态在同一物理会话重复核对。检查探针、迁移器和 Hikari 的各自日志及阴性路径。 | 任一缺项立即关闭物理会话，隔离池和迁移器，回退到主机证据排查，不执行后续写入。 |

[Windows 命名服务和独立配置](https://dev.mysql.com/doc/refman/8.4/en/multiple-windows-services.html) · [MySQL 配置文件顺序](https://dev.mysql.com/doc/refman/8.4/en/windows-start-service.html) · [禁用 X Plugin](https://dev.mysql.com/doc/refman/8.4/en/x-plugin-disabling.html) · [ActiveStore 定义](https://learn.microsoft.com/en-us/powershell/module/netsecurity/get-netfirewallprofile)

### 4.3 顺序、首次引导与证据

1. 先确认 25H2 部署状态稳定、本机版本、更新终态/待重启、Lab 目标获准、受控管理员和恢复计划。核准 MySQL84Lab 保持 Manual 启动，先证明 M1 制品，再在 Lab 停止时完成 M2 的主体、路径、目录权限、配置和独立指纹。datadir 已有时查明来源与初始化参数，合格才复用；新建时明确 16384 字节 page、批准的 lower_case_table_names、InnoDB 持久化参数。现有配置 lower_case_table_names=1 属已读配置值，须与初始化证据核对，不在现有 datadir 上改写。
2. 先恢复并验收有效防火墙策略，再进入 M3 仅启动 MySQL84Lab。M4 对照 ServiceName→受控 RunAs/TokenUser→SCM/子进程→实际映像/参数→配置及路径/权限→双栈监听→独立 UUID。任一失败仅停 Lab，保存日志并修复。MySQL81 前后复测只读状态。配置检查可在获准后用精确版本的 mysqld --defaults-file="<Lab ini>" --validate-config，并检查错误日志和退出值，实际运行证据仍必须齐全。
3. M5 引导账户使用一次性最小登录权限、独立秘密、不选默认 schema、单地址单端口及强制 TLS。首次 SQL 只读查询实例属性与独立登记比对，DATABASE() 预期 NULL、账号与来源符合批准记录。安装环节需要预置最低权限探针时，由明确授权的 Lab 安装管理员采用经审查的独立初始化流程提供。该流程须先固定服务/文件/端点，管理员 SQL 仍受每连接身份验证，管理凭据仅用于必要账户委派。现有初始化来源无法证明或无法按批准引导策略安全交付探针时停止。
4. M6 使用另一已核验连接建立目标 Lab schema 与受限角色。区分引导、建库/授权管理员、迁移、只读字典鉴证和应用账号。管理员凭据和一次性引导凭据及时回收。审查源身份与 MySQL 账户 host 匹配、防止匿名/宽泛账号；应用只具有所需 Lab DML，迁移只在窗口授权必要 DDL，观察账号只读且必须能看到全套目标 schema 字典。不得向 Git、命令参数、历史或日志输出秘密。
5. M7 按 §5 分别在独立探针、迁移器和应用池验证实际连接，业务与自动初始化入口继续关闭。M8 准备独立本地证据域、访问控制和恢复点，Git 只存脱敏副本。按 §6 执行 M9。M10 的真实事务、锁竞争、死锁、并发与恢复属于 A-02.2，按后续门禁。

下一轮拟归档脱敏文件：host-before.json、host-after.json、scm-token-and-image.json、artifact-provenance.json、paths-acl-and-boundary.json、listeners-firewall.json、lab-identity-redacted.json、bootstrap-connection.json、steady-connections-and-negative-cases.json、migration-ledger.jsonl、dictionary-results.json、constraint-oracles.json、backup-restore.json、rollback-log.jsonl 及 SHA256SUMS。控制机完整的 SID/ACL、实际路径、UUID、证书材料、运行命令仅存本机受控域。前后证据附采集者、时间、固定 Git SHA、批准清单版次、命令退出状态、Lab 实例及日志哈希。

## 5. WP-D｜JDBC 定版评估与测试

| 项 | 本轮核对 | 候选决定 |
| --- | --- | --- |
| Boot 3.2.5 BOM | BOM 管理 com.mysql:mysql-connector-j:8.3.0 与 com.zaxxer:HikariCP:5.0.1。现有 Boot 父 POM、JDK 17、Maven 3.9.9。应用直接依赖 Web 和 Test，无 JDBC starter、驱动、连接池和自动迁移运行依赖。 | 保持 Boot 父 POM。显式声明两项坐标，利用 mysql.version=26.10.0 覆盖驱动，池沿用 BOM 的 5.0.1。在真实批准后的构建以 effective-pom、dependency:tree、可执行 JAR、SBOM 和哈希确认。 |
| MySQL Connector/J 26.10.0 | Oracle 发布并列为 9.7 后继，支持 MySQL 8.0+、Java 8+、JDBC 4.2，覆盖 Java 17/MySQL 8.4 的厂商基线。从 Maven Central POM 核实 protobuf-java 4.36.1，OCI common 3.95.2 可选。原 8.4.0 支持 8.4 系列用途，但较旧，依赖 protobuf 3.25.1。 | 候选优先采用 26.10.0，具体覆写须单独审批。确认 BOM 不压低 protobuf、未引入 OCI 可选分支，审查许可证、签名/摘要及漏洞。 |
| HikariCP 5.0.1 | Boot 版本受管，库 POM 申明 SLF4J 1.7.30，应用依赖应由 Boot 选单一 SLF4J 2.x 及唯一实现。DataSource 注入、代理 unwrap 与 evict 有上游 API。 | 候选保留 5.0.1，降低额外 BOM 覆写。确认日志绑定、供应链状态、SPI/API 与驱动行为。可接受的厂商组合需由真实包装、初建和回收重建验证。 |
| 依赖边界 | 静态 POM 中无直接 JDBC/池/Protobuf 冲突，候选源码未接入。历史 141 项替身测试尚未覆盖厂商实现。 | 核验依赖收敛、服务加载、编译域和装包域一致；禁止因引入 starter 启动默认 DataSource、Flyway/Liquibase 或自动迁移。真实版本选择依 WP-07 §10.1。 |

[Boot 3.2.5 BOM](https://docs.spring.io/spring-boot/docs/3.2.5/reference/html/dependency-versions.html) · [Connector/J 26.10.0](https://dev.mysql.com/doc/relnotes/connector-j/en/news-26-10-0.html) · [Java 和服务器兼容性](https://dev.mysql.com/doc/connector-j/en/connector-j-versions.html) · [Connector/J 精确 POM](https://repo.maven.apache.org/maven2/com/mysql/mysql-connector-j/26.10.0/mysql-connector-j-26.10.0.pom) · [HikariCP 精确 POM](https://raw.githubusercontent.com/brettwooldridge/HikariCP/HikariCP-5.0.1/pom.xml) · [HikariDataSource](https://raw.githubusercontent.com/brettwooldridge/HikariCP/HikariCP-5.0.1/src/main/java/com/zaxxer/hikari/HikariDataSource.java)

候选接线沿用 LabMysqlSource、LabVerifiedConnections、LabPooledConnections。显式驱动和单个 jdbc:mysql://127.0.0.1:批准端口/已批准库约束，分别传入受控账号，无默认地址和凭据回退。TLS 使用 VERIFY_IDENTITY、环回 IP SAN、Lab 受控信任库，检验有效期与 TLS 会话证据；关闭自动重连、多语句、重复驱动 URL、自动建库、公钥自动获取和系统 truststore 回退。引导采用同等 TLS 约束的独立无 schema 接口。对内建于 Datadir 的自签证书只有完整信任链、IP SAN 与批准身份均成立时才使用。

物理连接创建后，在任何业务 SQL 前读取同一会话的 version/version_comment/server_uuid/port/hostname/datadir/innodb_page_size、DATABASE()/CURRENT_USER()/USER()/CONNECTION_ID()、sql_mode/time_zone/isolation、会话 charset/collation、max_allowed_packet、foreign_key_checks；加独立 endpoint 和服务端连接观察。受控鉴证视角以已验证的观察连接，将 server_uuid + CONNECTION_ID 与客户端本地端点及 PROCESSLIST 的用户、来源和端口（按实际参数归一化）关联。历史替身 OriginEvidence 不能作为旁证，观察者自身身份先按 M5/M7 核验，缺少权限或观测有歧义时拒绝。可独立验证会话 UTC、严格 mode、批准隔离级别与 packet 上限。TIME_ZONE 和 SQL mode 等有变更的会话先于放行重新验证。

Hikari 的物理 DataSource 只允许经过上述校验的单身份来源；启动预检与池初始化使用有限超时、遇失败不对应用开放，禁止业务获取原始 driver handle。借出校验物理标记的池 owner、会话号和新读回指纹。失效时明确淘汰代理，不能证实淘汰则关闭池并停止。上线前以真实厂商池核对初始化 SQL、isValid、默认隔离/autocommit、重置与包裹 API 的实际顺序，避免池初始化或归还时改变已核验会话。重新创建池时拒绝旧所有者/旧会话标记，从已登记来源创建新连接。迁移器应独立使用已核验连接，不借用应用池，不盲重试 DDL。

| 真实集成用例（均 Not Run） | 可观察断言 |
| --- | --- |
| 初建、正常借还、扩容、idle 回收、连接故障、实例重启、池重建 | 逐个出现会话号及唯一池标记；每条新物理会话单独核验；新的池拒绝旧物理标记；每次借出会话参数一致。 |
| 实验用第二个独立本地 Lab、错误 UUID、schema、账号、来源 | 靶场仅用另建受控 Lab 或隔离测试替身。为错误 UUID 设计同网络模式且 TLS 正确的隔离负例，证明拒绝发生在身份层。业务和迁移语句计数为零，连接关闭/淘汰，3306 无打开尝试。 |
| TLS SAN/信任链错误、缺连接旁证、会话漂移或包装绕路 | TLS/来源/会话各自负例均 fail-closed。改变 Lab 测试会话参数后再次借出即拒绝；尝试直接 DriverManager、unwrap 旁路和多个数据源的配置均不能让业务获得连接。 |
| 厂商淘汰失败、并发关闭、连接中断或提交结果未知 | 不再借出可疑物理会话；池关闭或隔离并留痕。迁移停止、核对字典和已生效对象；A-02.2 再验证业务事务的未知提交。 |

## 6. WP-E｜九份迁移、真实字典与恢复准备

### 6.1 冻结文件和顺序

GitHub 树的九个 Blob 与本轮工作树及原报告一致。六个 DB 批次总计 63 CREATE，最后一个 DB 批次之后依序附加三个 FK 文件。SQL 脚本保持原字节，作业启动再对实际执行文件计算 SHA-256，固定换行策略并按记录的工作树值对账。当前所有行均为 Not Run。

| 文件 | GitHub Blob SHA | 语句数 | 批次约束 |
| --- | --- | ---: | --- |
| DB-00__stable_roots.sql | 2723be757e5eb29f95c920978c110de7f5cb1945 | 16 | 1–2、8–20、52 |
| DB-01__raw_document.sql | 68dd9e93d74420685603accf8ad8a7a118809ab7 | 8 | 3–7、21、57、63 |
| DB-02__mapping_and_scope.sql | 3ebdc63cf061cef5c566c8343ee879c163a049ed | 12 | 22–32、58 |
| DB-03__wiki.sql | 2b8cdc0b45efd0692d0a7b2667838157a6f34e1f | 13 | 33–40、54、59–62 |
| DB-04__retrieval_and_run.sql | 9bb05956ba45b913d63cc04844d241dd42cabf27 | 11 | 41–51 |
| DB-05__outcome_and_outbox.sql | 1e5d87c13288d95f926d11aa6fc903f853ec7e1a | 3 | 53、55–56 |
| FK-01__acyclic.sql | 312d13bb455dbc3b1f4640896ea30f0815671013 | 102 | 全部父表及 PK/UK 落盘后，装非循环 FK |
| FK-02__cycle_base.sql | db7d0a2530debc3b6cc913bfa3ff83d91489b49e | 15 | 循环基础边，按 WP-02 §6 与 WP-07 附录 A |
| FK-03__cycle_pointers.sql | 4ea90c88dbbfc2d0c3b2ffe4093c1da42ff830f9 | 12 | 最后安装可空的当前头/审核/发布或 Outcome 指针 |

静态脚本逐个按有序全列精确匹配父 PK/UK，核对子父类型/排序规则及 FK 集合双向相等，检查循环 15/12 分组。Lab 实测须在 FK-01 前用字典再跑全量父键对账。默认标准唯一父键要求保持开启，FOREIGN_KEY_CHECKS 全程为 1（验证 Global 和每条 Session），保留 RESTRICT/RESTRICT、生成列和可空指针。延后指延后添加 DDL，MySQL/InnoDB 在写入时即时检查。目标补丁以完整冻结 SQL 实测，特别关注 FK 与 CHECK 同列及 STORED 生成列相交处。已经定位到 document_version 当前 inventory 指针及 idempotency_attempt→audit_event Outcome 三元组等组合。Oracle 手册对 CHECK 与引用动作的表述较宽。比对 8.4.13 上游 sql_table.cc 的新增与既存外键校验，3823 拒绝分支覆盖会改变列的动作，包括 SET NULL、SET DEFAULT 和 ON UPDATE CASCADE，未包含 RESTRICT。现有 SQL 全为 RESTRICT，未确认存在这一规格冲突；仍在实际 8.4.13.1 上复核并保留任何 3823 原始错误。 [静态校验源码](../../backend/db/verify-migrations.mjs) · [FOREIGN KEY](https://dev.mysql.com/doc/refman/8.4/en/create-table-foreign-keys.html) · [CHECK](https://dev.mysql.com/doc/refman/8.4/en/create-table-check-constraints.html) · [8.4.13 对应源码](https://github.com/mysql/mysql-server/blob/mysql-8.4.13/sql/sql_table.cc#L6345-L6364)

### 6.2 未来执行和隔离恢复

DB-00 前，从经核验的独立观察连接记录批准的 schema 无表、无视图、routine、event、trigger，确认账户/UUID 和实例策略。将初始恢复点、九文件哈希、预期语句数与字典预期登记。保持 Lab 停止业务并限制到唯一迁移器写入窗口。迁移器读取冻结 SQL 字节，用支持 MySQL 引号与语句边界的受审工具顺序提交原语句；单条 Statement，禁多语句、禁 force、禁自动重连、禁顺手添加 SQL 或重写文件。字典查询作为独立受审动作，避免迁移账号误选 schema。每文件前后保存同一会话指纹、FK checks 和完成对象快照。语句台账追加 run ID、迁移文件 Blob/SHA256、批次、语句序号/摘要、对象、开始结束时间、会话标识、SQLState/MySQL errno、warnings、脱敏 stdout/stderr、退出码和下一个恢复点。写入前记意图，返回后记结果。证据写失败即停止，保持现状以字典对账。

DDL 的原子性以单条为单位。连接中断、执行错误、意外警告、结构差异或未知结果时立即停止后续语句及批次，熔断写入口，冻结本次账本和现场，从独立鉴证会话读取实际对象。禁止全批回滚的承诺、按日志盲续、IF NOT EXISTS 掩盖差异以及清空原现场。默认恢复路径是另建独立登记的洁净目标，从验证过的空基线或受控备份恢复，重放同样的九文件；仅当负责人接受逐项字典证明和明确续跑边界时，才考虑在隔离副本续跑。恢复使用独立端口、主体、账号及 UUID，禁止复制 auto.cnf 或恢复到原实例。比较恢复前后对象、生成列及代表性拒绝测试，保留备份加密/访问控制、工具精确版本、制品摘要、恢复耗时与清理记录。MySQL dump/恢复工具可能产生 FOREIGN_KEY_CHECKS=0，使用符合本任务约束的逻辑恢复方案，先审查实际备份语句并作准入验证；任何关闭 FK 的脚本不执行。空 schema 的逻辑恢复制品采用九份原件、空库设定/字典基线及清单。完成迁移后对备份恢复设计一组独立的合成记录作为恢复见证，以已核验只读账号导出结构清单和受控数据，恢复时按父子依赖先后、可空指针最后回填，参数化写入并验证字典和记录摘要。含真实业务数据的恢复不在本任务范围。 [MySQL 隐式提交](https://dev.mysql.com/doc/refman/8.4/en/implicit-commit.html)

### 6.3 独立字典验收 SQL（此轮未执行）

由独立鉴证连接以参数绑定把 S 指向登记的单一 Lab schema。以下所有命名参数由查询运行器绑定，不作为 MySQL CLI 的直接参数语法。表/外键全量对账使用两个来源：WP-02 有效目录和 WP-07 附录 A 产出期望清单，真实 MySQL 的 INFORMATION_SCHEMA 与 SHOW CREATE TABLE 产出观察清单。按二进制标识和 ordinal 排序比对集合，报告缺项/额外项/不同项。单纯计数无法通过。业务/真实字典授权未到位即停止。

~~~sql
SELECT COUNT(*) AS base_tables
FROM information_schema.tables
WHERE BINARY table_schema = BINARY :S AND table_type = 'BASE TABLE';

SELECT table_name, engine, row_format, table_collation, table_type
FROM information_schema.tables
WHERE BINARY table_schema = BINARY :S
ORDER BY BINARY table_name;

WITH fk_sizes AS (
    SELECT constraint_schema, table_name, constraint_name, COUNT(*) AS arity
    FROM information_schema.key_column_usage
    WHERE BINARY constraint_schema = BINARY :S
      AND BINARY table_schema = BINARY :S
      AND referenced_table_name IS NOT NULL
    GROUP BY constraint_schema, table_name, constraint_name
)
SELECT COUNT(*) AS foreign_keys, SUM(arity > 1) AS composite_foreign_keys
FROM fk_sizes;

SELECT k.table_name, k.constraint_name, k.ordinal_position, k.column_name,
       k.referenced_table_schema, k.referenced_table_name,
       k.referenced_column_name, k.position_in_unique_constraint,
       r.unique_constraint_schema, r.unique_constraint_name,
       r.update_rule, r.delete_rule
FROM information_schema.key_column_usage AS k
JOIN information_schema.referential_constraints AS r
  ON BINARY r.constraint_schema = BINARY k.constraint_schema
 AND BINARY r.table_name = BINARY k.table_name
 AND BINARY r.constraint_name = BINARY k.constraint_name
WHERE BINARY k.table_schema = BINARY :S
  AND BINARY k.constraint_schema = BINARY :S
  AND k.referenced_table_name IS NOT NULL
ORDER BY BINARY k.table_name, BINARY k.constraint_name, k.ordinal_position;

SELECT table_name, ordinal_position, column_name, column_type, is_nullable,
       column_default, character_set_name, collation_name, extra,
       generation_expression, datetime_precision
FROM information_schema.columns
WHERE BINARY table_schema = BINARY :S
ORDER BY BINARY table_name, ordinal_position;

SELECT table_name, index_name, non_unique, seq_in_index, column_name, sub_part,
       collation, index_type, expression, is_visible
FROM information_schema.statistics
WHERE BINARY table_schema = BINARY :S
ORDER BY BINARY table_name, BINARY index_name, seq_in_index;

SELECT t.table_name, t.constraint_name, t.constraint_type, t.enforced, c.check_clause
FROM information_schema.table_constraints AS t
LEFT JOIN information_schema.check_constraints AS c
  ON BINARY c.constraint_schema = BINARY t.constraint_schema
 AND BINARY c.constraint_name = BINARY t.constraint_name
 AND t.constraint_type = 'CHECK'
WHERE BINARY t.table_schema = BINARY :S
ORDER BY BINARY t.table_name, BINARY t.constraint_name;

SELECT collation_name, character_set_name, pad_attribute
FROM information_schema.collations
WHERE collation_name IN ('ascii_bin', 'utf8mb4_0900_bin');

SELECT (_ascii'a ' COLLATE ascii_bin = _ascii'a' COLLATE ascii_bin) AS ascii_pad_equal,
       (_utf8mb4'a ' COLLATE utf8mb4_0900_bin =
        _utf8mb4'a' COLLATE utf8mb4_0900_bin) AS utf8_nopad_equal,
       (CAST(_ascii'a ' AS BINARY) = CAST(_ascii'a' AS BINARY)) AS bytes_equal;

SELECT @@version, @@version_comment, @@server_uuid, @@hostname, @@port, @@datadir,
       @@innodb_page_size, @@lower_case_table_names, @@SESSION.sql_mode,
       @@SESSION.time_zone, @@SESSION.transaction_isolation,
       @@SESSION.character_set_client, @@SESSION.character_set_connection,
       @@SESSION.character_set_results, @@SESSION.collation_connection,
       @@character_set_server, @@collation_server, @@SESSION.max_allowed_packet,
       @@GLOBAL.foreign_key_checks, @@SESSION.foreign_key_checks,
       @@SESSION.restrict_fk_on_non_standard_key,
       DATABASE(), CURRENT_USER(), USER(), CONNECTION_ID();
~~~

校验器按 (child schema, child table, FK) 收集键列，断言序号连续、父列顺序和 POSITION_IN_UNIQUE_CONSTRAINT 一致、父 schema=目标 S。再将父列序列与 STATISTICS 的父 PK/UK 匹配，要求全列等长、按 SEQ_IN_INDEX 同序、NON_UNIQUE=0、SUB_PART 为 NULL、无表达式并复核字典所报父键。核对两个 RESTRICT 规则，跨库引用和未登记表、视图、例程或触发器均视为差异。SHOW CREATE TABLE 以经白名单核对的 63 个表名逐表执行，识别隐式默认值和表达式的服务器规范化。先对账 173 个显式键（PK/UK/普通索引），再独立记录可由 FK 解释的隐式支持索引及其覆盖关系。记录索引前缀、类型、可见性、列类型、引擎、行格式、生成列 STORED、CHECK ENFORCED、排序规则及页大小，缺项逐条定位到 WP-02。ASCII 二进制排序和尾空格需分别测，预计 ascii_bin 为 PAD SPACE，utf8mb4_0900_bin 为 NO PAD；合同的原始字节身份在输入层另行验收。 [MySQL 二进制排序规则](https://dev.mysql.com/doc/refman/8.4/en/charset-binary-collations.html)

### 6.4 约束行为验收（此轮均 Not Run）

负例放到同精确补丁、同初始化参数、独立已登记验证 schema，将冻结九份迁移先完整加装，再运行纯合成最小 fixture。每个用例配合法正例，确认错误码、失败前后行数/值、事务回滚以及其他引用关系保持一致。固定下列样本，同时依据 FK/键清单生成逐项扩展断言。

| 行为 | 代表断言 |
| --- | --- |
| 单列/复合 FK | 构造各分量均存在但组合指向别的父记录，插入/更新应 1452；有效精确父元组可用。对仍被引用的父记录删除和变更键应 1451。 |
| 循环和可空指针 | 例如 document_version→claim_inventory 先插入符合 CHECK 的空指针，再建父记录及闭包，合法同一版本指针可挂接。跨 document_version 的复合引用、非空形状错误分别触发 FK 或 CHECK，观察实际报错。 |
| PK/UK、排序和尾空格 | 重复 PK/UK 为 1062；复合唯一键对完整元组有效。用短 ASCII 与 UTF-8 字段并排做大小写与尾空格正负例，区分字节比较与 SQL collation 的行为；验证受控输入拒绝不合法 ID，避免把 SQL ASCII 比较视为原始字节比较。 |
| CHECK 和 STORED | 零/越界版本、状态指针形状错误应拒绝（常见 3819），再验证临界值、NULL 和默认值。对四个生成列核对字典、正确投影、禁止手工赋非 DEFAULT 值，核对 AuditEvent Outcome 双生成列及其复合 FK/UK。 |
| 权限与会话 | 应用账号的 DDL、迁移窗口外的写入、探针越权访问、外部入口、错误身份均应按最小权限拒绝。发现外部、正式或旧实例路径时不发包并停止。 |

## 7. WP-F｜十五项退出条件

| 项 | 当前状态 | 通过证据 |
| --- | --- | --- |
| 1. Lab 独立服务身份 | FAIL，已登记共用 | SCM 主体、运行 token/SID 和只读旧实例前后对照 |
| 2. 独立目录 ACL | BLOCKED | data/log/tmp、程序与配置权限和双向有效访问证明 |
| 3. 仅回环 Classic | BLOCKED，历史偏差 | Lab 实际运行 PID 的 IPv4/IPv6 监听明细 |
| 4. 禁用或批准隔离 X | BLOCKED，历史偏差 | 实际 X 监听及插件状态 |
| 5. 防火墙有效策略 | FAIL，ActiveStore 配置文件停用 | 目标策略来源、配置文件、规则过滤项及实测结果 |
| 6. 独立 UUID 登记 | NOT RUN | 受控文件证据、目录身份、SQL 同值 |
| 7. 真实二进制与映像核验 | 部分实证，未通过 | 原包签名/摘要、版本、PID 父子链、进程映像、配置与哈希 |
| 8. 引导身份 | NOT RUN | 无默认库的一次性会话、独立指纹、ACL/权限记录 |
| 9. 常态身份 | NOT RUN | 探针、迁移器、应用池的逐物理连接及负例，含淘汰/重建 |
| 10. 九份迁移全部成功 | 0/9，NOT RUN | 九文件退出和语句/对象台账 |
| 11. 63 表独立字典 | NOT RUN | 63/63，含 7 辅助，集合和列定义一致 |
| 12. 129 FK 独立字典 | NOT RUN | 129/129，父键、命名和双向 RESTRICT |
| 13. 59 复合 FK 列序 | NOT RUN | 59/59 有序 tuple 对账，含 POSITION_IN_UNIQUE_CONSTRAINT |
| 14. WP-02 其他物理约束 | NOT RUN | 173 显式键、220 CHECK、4 STORED、InnoDB/16 KiB/DYNAMIC、字符集/会话、真实拒绝测试 |
| 15. 备份与隔离恢复 | NOT RUN | 备份哈希及可读性、独立 UUID 恢复目标、结构和抽样行为一致 |

1～5 记录已观察偏差或已知的主机隔离缺证，6～15 项需补齐登记、运行或恢复证据。15 项均保持未通过。执行方证据经 ChatGPT（03）独立审查，并由负责人验收后方可关闭 A-02.1。A-02.2 继续受 WP-07 AND 依赖与后续事务门禁约束。

## 8. 风险、裁定项与技术自审

- **阻塞｜宿主支持和状态。** 新 25H2 任务已出现 SetupHost，不能并行更改服务或开始迁移。宿主稳定后定版本，21H2 的实验支持偏差须明确裁定。若任务书 §3.4 的受支持制品/宿主要求无法满足，保持真实实施 STOP，登记需负责人澄清或版本化的冲突。方案 A 的研究选择仅提供方向。
- **阻塞｜主机防火墙的共享影响。** 恢复主机策略可能改变 MySQL81 或其他业务可达性，即便未直接配置旧服务。须先拿到适用 GPO 来源、旧实例网络基线和获批准的影响核验证据。如果两项保护约束无法同时满足，保持 Lab 不启动。
- **阻塞｜D09 和精确依赖/参数。** 待明确 MySQL 精确包与授权端口、主体、目录、TLS、秘密管理、引导方式、角色、超时、隔离级别、证据与备份域。L-025 已批准正常操作，候选参数、驱动和池版本仍依 WP-07 定版。无轮询安装、下载、切换 OS 或盲目改默认值。
- **重要｜物理执行差异。** CHECK/FK 和 STORED 组合、隐式索引、排序及句法是否被精确 MySQL 8.4.13.1 接受仍有物理风险。如果实际出现冲突，保存对应语句、版本、错误码、字典与最小合成用例，再提变更候选。当前 DDL、约束和统计口径以 WP-02 为准。
- **重要｜候选运行证据。** 替身测试没有证明 TLS、服务端连接来源、厂商代理、池逐连接准入和失败淘汰。先完成批准的实际绑定，再用 §5 的正负例决定是否放行。
- **自审结论｜执行计划可送审，运行验收阻塞。** 已核对 L-025、WP-06 M1～M9、WP-07 §5/§8/§10 和九个 Blob，复算静态 DDL，登记了配置、服务和版本的实际证据边界。宿主支持裁定、隔离整改、实际权限、JDBC 接线、迁移、拒绝和恢复均未获实测验收。独立审查请优先复核宿主准入、恢复防火墙对 MySQL81 的影响、引导最小权限、实际池物理连接保证及迁移/恢复证据的独立性。
