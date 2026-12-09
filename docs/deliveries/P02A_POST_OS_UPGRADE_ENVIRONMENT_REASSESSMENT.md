# P02a / A-02.1｜Windows 升级后专项环境复核与部署再评估

[Codex Plus/只读取证与离线验证] [P02a / A-02.1 ENV-01～15] [12f326a305f650dda86263ff175b6e9f3ff0bdeb]

2026-12-09（Asia/Shanghai）。**结论：BLOCKED，A-02.1 尚不能恢复真实数据库实施。** 当前启动会话仍是 Windows 11 Enterprise **21H2，22000.2176，x64**。Microsoft 的专项公告确认该版本于 2024-10-08 结束更新。当天两个 KB 登记、重新启动和存在待处理文件操作，均不能证明当前已切换到受支持的功能版本。需由负责人确认升级目标及重启后的实际系统，再复核主机硬门禁。[Microsoft 结束更新公告](https://learn.microsoft.com/en-us/lifecycle/announcements/windows-11-21h2-end-of-updates-enterprise-education) · [支持版本表](https://learn.microsoft.com/windows/release-health/supported-versions-windows-client)

基线为 PR #10 实际接手 HEAD。读取项目授权与状态、P01-02 V0.2.7 固定契约、WP-02 V0.2 R1、WP-05 V0.2 R3、WP-06 V0.4、WP-07 V0.3-R2、A-02.1 任务、上一轮交付、P01-01 历史报告和日志、最新 PR 独立复审与 A-02.2 未决清单。受保护的桌面工作树未纳入交付。仅在已存在且干净的独立工作树构建及整理证据。

## ENV-01～15 执行结果

| 编号 | 实际结果与判定 | 证据 |
| --- | --- | --- |
| ENV-01 Windows | FAIL。启动时间 12 月 9 日 16:58:20 +08，KB5044032 与 KB5011050 当天出现。Windows Update 服务为 Manual/Stopped，BITS/UsoSvc Running；查询未见 CBS/WU reboot 标记，但有 PendingFileRenameOperations。Defender 和实时保护启用。Secure Boot 注册表为 1，固件直接验证、TPM 与 BitLocker 权限不足。版本仍超生命周期。 | [Windows](../../experiments/evidence/p02a-post-os-upgrade/WINDOWS_INVENTORY.md) |
| ENV-02 资源 | 盘点完成，容量验收 NOT RUN。Ryzen 7 6800H 8C/16T、约 15.25 GiB 内存、RTX 3060 Laptop 6 GiB；空闲内存 5.81 GiB、显存 5439 MiB 是单点采样。C/D 约 151/302 GiB 空闲，项目与配置中的 datadir 在 C。 | [硬件](../../experiments/evidence/p02a-post-os-upgrade/HARDWARE_RESOURCES.md) |
| ENV-03 权限/虚拟化 | 部分可证。PowerShell 非管理员，SCM 查询可用。硬件虚拟化/SLAT 开启。WSL 2 元件和一个停止的发行版存在；HypervisorPresent=false 为采样，未启动来宾。完整 Hyper-V 和 Sandbox 的 CIM 状态为 Disabled，Docker 未定位。 | [权限](../../experiments/evidence/p02a-post-os-upgrade/PRIVILEGE_VIRTUALIZATION.md) |
| ENV-04 Git | PASS。PR #6～#10 堆叠均 Draft/Open，#10 HEAD 与本地一致，git fsck 退出 0。九份迁移、冻结规格、POM 和关键配置保持原基线。桌面 review 工作树存在历史未提交文件，保留。 | [Git 基线](../../experiments/evidence/p02a-post-os-upgrade/GIT_BASELINE.md) |
| ENV-05 工具链 | 离线 Java/Maven 可用，系统 JAVA_HOME 仍无效。JDK 17.0.12、Maven 3.9.9、Node 24.15.0/npm 11.12.1、Python 3.14.3/pip 25.3、PowerShell 7.6.9。两套 IDEA 安装路径可定位，项目 JDK 和 Maven 配置尚未验证。Wrapper、前端项目/锁文件未跟踪。 | [工具链](../../experiments/evidence/p02a-post-os-upgrade/TOOLCHAIN_INVENTORY.md) |
| ENV-06 旧实例 | 主机保护性复核已执行。MySQL81 为 Stopped/Automatic、PID 0、SCM 退出 0，3306/33060 无监听；停止原因未确认，留给负责人单独处理。本轮无 MySQL81 连接、启动、配置修改或业务读取。 | [服务](../../experiments/evidence/p02a-post-os-upgrade/MYSQL_SERVICE_IDENTITY.md) |
| ENV-07 Lab | BLOCKED。MySQL84Lab 为 Stopped/Manual、PID 0、SCM 退出 1077。注册二进制 ProductVersion 8.4.13.1，签名 Valid。两套 defaults-file 与配置 datadir 路径分离；Lab 配置与二进制摘要无变化。实际运行路径、log/tmp、16 KiB 与独立 UUID 尚无证据。 | [服务](../../experiments/evidence/p02a-post-os-upgrade/MYSQL_SERVICE_IDENTITY.md) |
| ENV-08 网络 | FAIL。指定端口均无监听，包括候选 Lab 13306、API 18080、Vite 15173、Ollama 11434。Lab 已知配置仍缺回环与 X 禁用。Public 接口存在，三个 ActiveStore 配置文件均停用，旧端口还有任意来源允许规则。启动后的隔离仍需实际验证。 | [防火墙](../../experiments/evidence/p02a-post-os-upgrade/MYSQL_NETWORK_FIREWALL.md) |
| ENV-09 Windows 主体/ACL | FAIL。均以 NetworkService 注册，SID 类型均 NONE。Lab 配置继承共享主体 FullControl，父目录有 Users 写 ACE。datadir 拒绝读取 ACL，log/tmp 实际路径及有效访问尚未确认。未观测数据泄漏。 | [ACL](../../experiments/evidence/p02a-post-os-upgrade/MYSQL_ACL_IDENTITY.md) |
| ENV-10 JDBC/池 | BLOCKED。现有候选守卫和替身测试可用。首选评估 Connector/J 26.10.0，连接池以 BOM 原配 HikariCP 5.0.1 作为对照，并验证维护线 7.1.0。实际生效依赖树、兼容与安全扫描待决，版本均未批准。 | [JDBC 评估](../../experiments/evidence/p02a-post-os-upgrade/JDBC_DEPENDENCY_REVIEW.md) |
| ENV-11 本地 AI | BLOCKED。NVIDIA 驱动 595.97；驱动 CUDA 能力 13.2，未定位 Toolkit、Ollama 或默认模型目录。未执行模型/服务测试。 | [AI 运行时](../../experiments/evidence/p02a-post-os-upgrade/AI_RUNTIME_INVENTORY.md) |
| ENV-12 构建 | PASS（离线）。JDK 17.0.12/Maven 3.9.9，clean verify 退出 0，141/141，通过数与上一轮一致；0 失败、0 错误、0 跳过。测试用 Mockito/JDBC 替身、MockMvc 和纯计算，不使用真实数据库或模型，未启动 Spring Boot 服务。前端 NOT APPLICABLE。 | [完整命令、类级计数、时点及制品摘要](../../experiments/evidence/p02a-post-os-upgrade/MAVEN_VERIFY.log) |
| ENV-13 路线 | 对比完成。首选为受支持宿主上的原生独立 Lab；独立 VM 作为需强隔离时的备选。当前三条路线均未通过可部署门禁。 | 见下 |
| ENV-14 门禁 | 追踪完成。WP-06 的 M4、P2、O1 及后续依赖仍存在失败/阻塞。 | [门禁矩阵](../reviews/P02A_POST_OS_UPGRADE_GATE_MATRIX.md) |
| ENV-15 综合 | 复核完成。12 月 8 日的服务注册障碍已解除；本轮两服务停止，主机不受支持、隔离及 UUID 缺证持续。G0-09/G0-10/G0-12、D-17 和接收端 P1-02 仍未解决，API-10 和外部副作用继续关闭。 | [环境差异](../../experiments/evidence/p02a-post-os-upgrade/ENVIRONMENT_DIFF.md) |

## ENV-09 服务主体候选

| 候选 | 隔离、成本与验收条件 |
| --- | --- |
| A 专用虚拟服务账户 | 优先候选。单独 SCM 登录主体，避免人工密码轮换。需管理员确认 MySQL 服务支持、服务登录策略、程序/配置读取和 Lab data/log/tmp 独立读写，检查域上机器身份/网络访问，删除共享访问之前验证 Lab 和旧实例的有效访问。 |
| B NetworkService + 受限 SID | Windows 支持，写入约束可细化；实际共享登录主体和读取面仍需核验。SID 隔离不能自动代替 WP-06 的专用主体。只有负责人确认符合约束或批准变更，且令牌和有效权限实测后方可评估。 |
| C 独立低权限本地账户 | 原生备选，职责清晰。需最小服务登录权、受控秘密注入和轮换流程、禁止交互登录、实证 ACL 及失效恢复。不得复用 MySQL81 主体或凭据。 |
| D 独立来宾 | 容器/WSL 的宿主访问面与共享内核范围需明确，独立 VM 提供更清晰的来宾边界。均需负责人批准 WP-06 等效控制和证据保全。 |

[Microsoft 服务 SID](https://learn.microsoft.com/en-us/windows/desktop/api/winsvc/ns-winsvc-service_sid_info) · [登录账户与 SID 区别](https://devblogs.microsoft.com/oldnewthing/20231004-00/?p=108849)

## ENV-13 部署路线与资源

| 路线 | 安全、WP-06 与旧实例 | 资源、复现、恢复与演示 |
| --- | --- | --- |
| **A Windows 原生** | 唯一直接沿用 WP-06 原生控制的优先路线。要求受支持 Windows、Lab 专用主体/ACL、明确 127.0.0.1、禁 X、有效防火墙、独立 UUID；保护旧服务和数据目录。 | 复用已安装二进制，额外常驻开销最低，开发/演示最快。记录安装签名、固定配置、端口及备份隔离恢复；版本化参数可复现，主机故障时仍同一故障域。 |
| **B Docker / WSL 2** | WSL 有安装痕迹，Docker 未定位。当前宿主版本不足以作为支持凭证。容器使用独立卷、限制宿主转发与回环、复查 Linux/Windows 两侧防火墙和 WSL 文件挂载，不能共享旧 MySQL 目录。需批准 WP-06 等效控制。 | 容器配方/镜像 digest 易复现，启动和备份需额外管理 WSL 卷；宿主资源及并发磁盘 IO 增加。GPU 透传未证实，数据库不依赖 GPU。仅在宿主升级且原生路线依赖无法安全落位，同时接受容器运维时考虑。 |
| **C 独立 VM** | 备选。隔离网络、存储、进程和服务账户更清晰，限制共享盘及宿主回调。来宾与宿主均需受支持。完整 Hyper-V 当前未启用，虚机与网络另行选型。 | 来宾 OS/内存占用最高，开发连接和演示步骤较多。固定镜像与运行手册可复现，快照仅为辅助，仍需逻辑备份及隔离恢复。原生无法证明访问隔离而且内存/运维预算获准时切换。 |

**容量估算，非压测。** Spring Boot、Vite、两套 MySQL、IDE 与 AI 工具可以分阶段验证，当前约 5.81 GiB 空闲 RAM 无法保证全部并发运行。用于排程的估算为原生 Java/Vite/两库合计约 2–4 GiB，WSL 或 VM 会额外消耗约 2–4 GiB 或更多，取决于缓冲、工作集和来宾配额。GPU 供 Embedding 独立使用，6 GiB 显存不能由下载大小直接推导吞吐或容量。演示先复用确定性向量和冻结研究证据，后续经批准以小批量验证小模型候选再评估 BGE-M3 等更大配置。真实模型必须绑定 digest、tokenizer、维度、pooling、归一化、truncate=false 和 WP-05 真实 Token 证据；证据不足走 not_reproducible 拒绝/降级路径。Dense Retrieval 在模型/索引身份未齐时保持禁用。三条路线复用相同 DDL、冻结契约和验收断言，不改变研究结果。

[Docker 宿主要求](https://docs.docker.com/desktop/setup/install/windows-install/) · [Microsoft WSL](https://learn.microsoft.com/en-us/windows/wsl/install) · [Ollama Windows](https://docs.ollama.com/windows)

## ENV-15 恢复顺序与停止条件

| 顺序与责任 | 交付与验证标准 | 停止条件 |
| --- | --- | --- |
| 1 负责人/管理员确认实际功能升级 | 本机重启后的 Edition/Build/UBR、受支持生命周期和更新状态；另行确认旧服务为何停止 | 仍为 22000 或主机指纹无法核验 |
| 2 管理员按批准方案隔离 Lab，Codex 复核 | 原生先做专用账户、ACL、明确 datadir/log/tmp、Classic 回环、关闭 X、有效防火墙；仅在后续授权批次控制 Lab 服务。取证 PID、活动令牌、签名及独立 UUID，旧实例不干预 | 共享授权、非回环、身份或 ACL 不明 |
| 3 负责人定版，Codex 验证候选 | 确认数据库端口、Windows 账户、Connector/J/Hikari、版本及许可、依赖树、证书 IP SAN、独立受限凭据与证据域。实际 vendor `unwrap` / 淘汰 / 重连必须实测 | 依赖不兼容、身份可漂移、自动初始化或目标回退 |
| 4 Codex 在适用授权下执行 A-02.1 | 先独立登记与最小权限引导、再各自验证实际物理连接；九份冻结 SQL 逐个执行，独立对账 63 表/173 键/129 FK/59 复合 FK，保存拒绝、封存和备份恢复证据 | 任一指纹不匹配、SQL 失败、约束/摘要差异 |
| 5 ChatGPT 独立复审，负责人验收 | GitHub 固定 SHA、脱敏原证和明确的 Not Run。后续事务/并发和 A-02.2 依正式门禁 | 证据不齐、项目门禁未解除 |

**本轮 Not Run**：系统变更、服务控制、端点连接、SQL、schema/账号、迁移、结构/事务/并发、厂商 JDBC/池集成、真实备份恢复、文件封存故障注入、模型推理、前端构建和组合压力测试。G0-05/G0-06 的总体授权由 L-025 保留，本专项只读边界仍有效。正式 OA、Gold/Vault 未触及。下一步由 ChatGPT 独立复审本次证据，再由负责人决定恢复路线。
