# Windows 25H2 升级失败｜R3 最小可逆整改

[Codex Plus/单项整改与准入核验] [P02a/A-02.1 Windows 25H2 R3] [7cd03ec68a7157fe52e5e6d4abacc6b667c2619c]

2026-12-09（Asia/Shanghai）。按固定 SHA 回读 R2、四份证据及 ChatGPT 独立复审，核验 PR #10 原分支与干净隔离工作树。R2 定位到第二次启动期间 Microsoft Bluetooth PAN 的设备安装重启步骤未完成，未确认底层触发机制。本轮只改变 PAN 这一项，并已恢复原状态。[R2 报告](WINDOWS_25H2_UPGRADE_FAILURE_DIAGNOSIS_R2.md) · [独立复审](https://github.com/zoujunh/OA-Knowledge-Lab/pull/10#pullrequestreview-6258540084)

## 交付状态

| 事项 | 判定 |
| --- | --- |
| PAN 整改已提出 | 是。只验证停用与恢复精确的 Microsoft PAN 设备实例 |
| PAN 整改已获批准 | 是。负责人明确授权执行，随后另行确认外设正常、工作已保存并同意常规重启。UAC 正常确认 |
| PAN 停用已验证 | 是。确认 Microsoft / bthpan.inf，停用命令退出 0，问题码 0 → 22；常规重启后同一实例仍为 22 |
| PAN 恢复已验证 | 是。重新启用命令退出 0，问题码 22 → 0，bthpan.inf 10.0.22000.1817 保留。当前 PAN 已重新启用 |
| 升级准入 | **未通过**。实际 Enterprise 25H2 目标、许可权属和保留文件及应用选项未验证，备份与恢复也未验证 |
| Windows 25H2 升级 | **Not Run**。本轮启动的仍为 Enterprise 21H2 22000.2176 |
| 升级后开发环境回归 | **Not Run**。普通重启后只核对相关主机、网络和工作树状态 |
| A-02.1 | **BLOCKED**。Windows 和 WP-06 隔离门禁均未放行 |

## 1. 备份与恢复

核查了可见卷、若干已知目录及 Windows 备份渠道、恢复分区配置、正式 OA 和 Lab Git 工作树、MySQL 服务及 WSL 登记。未看到独立备份卷，普通会话不能读取 WBAdmin 备份版本、官方 WinRE 状态或 BitLocker 保护状态。未能核实 C/D 个人文件、两套 OA 工程及本地改动、两套 MySQL、WSL/虚机/模拟器的独立备份；系统恢复介质、BitLocker 恢复材料和抽样恢复也未证实。负责人明确豁免备份并授权直接进行可逆 PAN 测试。这里的豁免不记为“备份完成”或“恢复通过”。本轮未制作备份、未接触数据库或个人文件内容，GitHub 只承载项目 Git 历史及本次脱敏记录。 [备份与准入证据](../../experiments/evidence/windows-25h2-remediation-r3/01_BACKUP_AND_ADMISSION_READBACK.md)

## 2. 单一 PAN 整改与复原

试验只使用 PnPUtil 对实际存在且经签名驱动/实例 SHA-256 双重核对的 Microsoft PAN 实例操作。实体 MediaTek 蓝牙适配器各检查点为 OK。实际工作会话使用 Wi-Fi，PAN 初始未连接。停用与恢复后分别实测绑定 Wi-Fi 的 TCP 443 连接和 HTTPS HEAD 200。负责人在停用期间确认实际使用的外设正常。有线网卡在观测点无物理链路，故实际有线通信 Not Run。

18:46:01 停用命令退出 0，18:46:03 读到 `CM_PROB_DISABLED=22`。获准常规重启后，18:48:03 启动并确认同一实例仍为 22。18:51:14 重新启用退出 0，问题码 0、原 INF 与版本保持。设备状态跨此次普通重启保留，功能升级期间是否保留仍未验。任何获准的升级试验若需要维持单一变量，须重新执行同一设备停用及即时验证。 [命令与重启读回](../../experiments/evidence/windows-25h2-remediation-r3/02_PAN_CYCLE_AND_RESTART.md) · [Microsoft PnPUtil 命令](https://learn.microsoft.com/en-us/windows-hardware/drivers/devtest/pnputil-command-syntax)

## 3. 25H2 准入与后续授权

| 核验项 | 当前实证 |
| --- | --- |
| 版本、架构、语言 | 当前 Enterprise 一般可用客户端，x64，安装语言 0804 / zh-CN。目标须经组织渠道确认为 Enterprise 25H2、相同架构/语言。旧摘要有 Enterprise 源、Professional 目标映像字段的差异，未确认最终将选中的映像 |
| 许可 | 当前激活可读，LicenseStatus=1，Volume:GVLK。目标 Enterprise 许可资格、KMS/受管激活路径尚未核实 |
| 渠道 | 可使用组织受管的 Windows Update 或 Microsoft 批量授权渠道。微软允许 GA 版本跨版本升级，已过支持期的源版本需与组织支持方核实。21H2 不应单独使用 24H2→25H2 启用包 |
| 保留文件和应用 | 目标介质及实际“保留个人文件和应用”界面未验证，未启动安装程序 |
| 兼容性 | 本机 Appraiser GE25H2=Green、GStatus=2、无 GatedBlockId。实际安装前兼容性阻拦和 PAN 是否被重新枚举仍待验证。不得绕过 Safeguard Hold |
| 电源和存储 | 采样接交流电、100% 电量，C/D 约 151/302 GiB 空闲。NVMe SMART 两盘报警、介质/数据完整性错误和错误日志计数为 0，短窗口未见新增筛选事件。未执行备份复制，因此没有“复制成功”的证据 |
| 备份及恢复 | 负责人豁免备份，未核验恢复性；不当作通过 |

当前无可提交的正式升级申请。待确认目标 Enterprise 授权渠道、实际保留应用选项和兼容性，并就已豁免的恢复保障作风险决定后，集中提交一次正式升级申请。本轮的常规重启授权仅用于 PAN 持久与恢复验证。若将来获准正式升级，一次尝试后验证 26200 系列、Enterprise 激活、文件与应用、PAN/其他设备、MySQL 主机状态和 Git/工具链。再次失败时保全日志、停止连续重试。 [微软升级路径](https://learn.microsoft.com/en-us/windows/deployment/upgrade/windows-upgrade-paths) · [企业批量许可介质](https://learn.microsoft.com/en-us/microsoft-365/commerce/licenses/download-vl-products) · [25H2 Release Health](https://learn.microsoft.com/en-us/windows/release-health/status-windows-11-25h2)

未卸载或删除驱动包、未停用实体蓝牙、未改变 BIOS/固件/存储模式、未清理历史日志和诊断注册表记录。MySQL81 普通重启后 Running/Automatic，旧端口 3306/33060 非回环；MySQL84Lab Stopped/Manual。仅主机侧读取，没有发送数据库连接或服务控制命令。保护正式 OA、Lab、Gold/Vault 与原工作树。提交 PR #10 供独立复审。
