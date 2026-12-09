# Windows 25H2 升级失败｜第二轮精准诊断

[Codex Plus/管理员取证与离线诊断] [P02a/A-02.1 Windows 25H2 R2] [159cf259f56bf6601557cae84b8453cb2980381c]

2026-12-09，Asia/Shanghai。按固定 SHA 从 GitHub 回读首轮主报告、三份证据及校验和，以及 ChatGPT 最新独立复审。仅补证同一次 21H2 → 25H2 失败。 [首轮报告](WINDOWS_25H2_UPGRADE_FAILURE_ROOT_CAUSE_REPORT.md) · [独立复审](https://github.com/zoujunh/OA-Knowledge-Lab/pull/10#pullrequestreview-6258301049)

## 结论

**已查明阻塞动作。** `0xC1900101 – 0x40021` 发生于第二次启动、`SYSPREP_RESPECIALIZE`。本机签名的 SetupDiag 离线匹配 `DeviceInstallHang`，在 `Pre OOBE Boot → Execute online actions` 中定位 **Microsoft Bluetooth PAN**（`BTH\MS_BTHPAN`，`bthpan.inf`，目标驱动 `10.0.26100.8972`）。独立读取的目标 EVTX 与 SetupAPI 都能复核到该设备。它进入设备重启步骤后缺少终态。这是当前最强的直接线索。**尚未查明设备为何挂起、最终是系统挂死还是无转储的 bugcheck，也不能确定是 Microsoft PAN 组件本身还是与蓝牙无线电、过滤器或 PnP 迁移状态的交互。** [SetupDiag 和 SetupAPI 证据](../../experiments/evidence/windows-25h2-upgrade-failure-r2/02_SETUPDIAG_OFFLINE.md) · [Microsoft 规则说明](https://learn.microsoft.com/en-us/windows/deployment/upgrade/setupdiag#rules)

SetupDiag 实际退出 **0**，18:26:01～18:28:36，1 项命中，XML 已产出，ZIP 为 0。使用 Windows Setup 自带 Microsoft 签名版本 `1.7.0.0`，未下载。需披露一项实际副作用：命令明确用了 `/LogsPath`、`/NoTel`、`/ZipLogs:False`，未传 `/AddReg` 或 `/RegPath`，但运行后默认 `HKLM\SYSTEM\Setup\MoSetup\Volatile\SetupDiag` 写入了与本次结果、结束时间一致的诊断登记。这与微软文档描述的离线默认行为不符。未清理该项，也未再运行工具。需要强制宿主零注册表写入时，把下一轮工具运行放在独立诊断来宾上。 [运行实录](../../experiments/evidence/windows-25h2-upgrade-failure-r2/02_SETUPDIAG_OFFLINE.md) · [Microsoft 参数](https://learn.microsoft.com/en-us/windows/deployment/upgrade/setupdiag#parameters)

## 管理员补证和证据等级

起始进程为非管理员且无法读取回滚目标 EVTX。负责人明确同意后，使用一次正常 UAC 提升，保全 **41 个文件、606,980,132 bytes，原件与副本 SHA-256 全匹配**。仅新建受限本机取证目录，源日志保留。目标 System、Application、Kernel-PnP、DeviceSetupManager 等已从副本读取；CodeIntegrity、WHEA Operational 在 16:54～16:56 无记录，WerKernel 等副本无匹配事件。System 最后一条在 16:55:19.603，早于 SetupAPI 尾部约 8 秒，不能用空白证明目标系统没有崩溃。 [保全与事件覆盖](../../experiments/evidence/windows-25h2-upgrade-failure-r2/01_PRESERVATION_AND_TARGET_EVTX.md)

| 证据层级 | 实际观测 | 结论 |
| --- | --- | --- |
| A，故障动作直接证据 | 目标 PnP 430 在 16:55:07.962 指向同一 PAN 实例。SetupAPI 1911～1968：16:55:19.559 开始，驱动选择与文件提交成功，16:55:27.388 返回 `0xBC3`，16:55:27.394 进入 Restarting Devices，缺少该段最终状态。 | `0xBC3` 是成功但需重启服务。安装停止的位置可以定位到 Bluetooth PAN 设备重启，启动机制与触发原因仍待确认。 |
| A，工具分类与日志吻合 | SetupDiag `DeviceInstallHang` 与此前 phase 4/op 33、进度 8/34、WinRE 回滚证据吻合。 | 定位至设备安装挂起。缺少有效 dump、栈和当时的完整事件，不能断言一个二进制有缺陷。 |
| B，相关设备与依赖 | PAN 是 Microsoft 内置网络 profile。实体 MediaTek 蓝牙是独立适配器，现场 `oem108.inf/mtkbtfilter.inf 1.3.17.169`。目标有 BTHUSB 18，当前实体无线电 OK；PAN 当前 PnP OK、Problem 0、网络 Disconnected。 | 第一整改对象是 **PAN 设备路径**，优先验证可逆隔离；保留实体蓝牙、Wi-Fi 和其他 profile。未验证 OEM 有针对本机确切包的 25H2 修复。 |
| B/C，其他设备和服务 | 目标 MuMu 已见 `219/10118` 成对，两次启动均出现；SetupAPI 报过设备启动。目标媒体应用服务有超时，VirtualBox/VMware 驱动与过滤器存在，未出现与 PAN 重启直连的终止记录。 | 更新 R1 的“仅回滚后”证据，MuMu 降为并行线索。VirtualBox、VMware、VPN、NPF、AMD 驱动的版本和恢复条件已记录，首轮整改不动这些组件。 |
| B，独立硬件线索 | 442 条纠正型 WHEA 17 全集中在 D 盘 WD_BLACK SN770 1 TB 的 PCIe 上游 `00:01.2`。 | 可定位到该链路。目标系统所在 C 盘 Samsung 使用不同根端口。无证据把链路告警并入 PAN 挂起。 |

[设备映射与第三方兼容性](../../experiments/evidence/windows-25h2-upgrade-failure-r2/04_DRIVERS_AND_ENTERPRISE_PATH.md) · [NVMe 和 WHEA](../../experiments/evidence/windows-25h2-upgrade-failure-r2/03_STORAGE_SMART_AND_PCIE.md) · [Microsoft Win32 3011](https://learn.microsoft.com/en-us/windows/win32/debug/system-error-codes--1700-3999-) · [Bluetooth PAN 驱动栈](https://learn.microsoft.com/en-us/windows-hardware/drivers/bluetooth/bluetooth-driver-stack)

## NVMe 健康与升级准入

- **C 盘** Samsung MZVL2512HCJQ-00B00 512 GB，固件 GXA7401Q，55°C；**D 盘** WD_BLACK SN770 1 TB，固件 731030WD，40°C。两盘直接读取 NVMe SMART 页，Critical Warning、介质及数据完整性错误、错误日志计数都是 0。StorageReliabilityCounter 的部分错误字段为 null，保留缺项；两盘当前均 Healthy / OK。
- 442 条均为可纠正 PCIe 事件，最新 **15:26:30**，未落在目标中断窗口。同一筛选范围内未见磁盘重置、I/O 超时或意外断开。累计 Unsafe Shutdowns 无升级前快照可比较。SanDisk 已公开的 SN770 HMB 升级问题列出的是 **2 TB** 受影响 SKU。当前 1 TB 盘不符合该公告，未实施固件更新。由于 D 盘承载软件和文件，重试前仍应完成其数据备份。若复制不稳定或新增介质错误、重置、掉盘，停止升级并交 ASUS 或 SSD 厂商。 [硬件证据](../../experiments/evidence/windows-25h2-upgrade-failure-r2/03_STORAGE_SMART_AND_PCIE.md) · [SanDisk SKU 公告](https://support-en.sandisk.com/app/answers/detailweb/a_id/51469/~/internal-ssd-critical-firmware-update-available-for-solving-bsod-on-windows-11)

## Enterprise 升级路径与实际阻拦

本机实测 **Windows 11 Enterprise（非 LTSC），21H2 22000.2176，Client / zh-CN / x64**，Windows 授权 `LicenseStatus=1`，`VOLUME_KMSCLIENT`。Microsoft 的版本升级规则允许一般可用通道跳版本升级到受支持版本；源 21H2 已过支持期，微软明确要求联系账户代表。此案应由组织许可/IT 管理方确认支持及激活，使用组织管理的 Windows Update/WSUS/Configuration Manager 推送或微软 365 管理中心的正确 **Enterprise x64 简体中文批量许可介质**。21H2 必须走完整功能升级路径，24H2→25H2 的 KB5054156 不能单独用于 21H2。 [官方升级路径](https://learn.microsoft.com/en-us/windows/deployment/upgrade/windows-upgrade-paths) · [企业 25H2 渠道](https://learn.microsoft.com/en-us/windows/whats-new/whats-new-windows-11-version-25h2) · [批量许可介质](https://learn.microsoft.com/en-us/microsoft-365/commerce/licenses/download-vl-products) · [启用包适用范围](https://support.microsoft.com/en-us/servicing/os/windows/docs/2025/02/kb5054156-feature-update-to-windows-11-version-25h2-by-using-an-enablement-package)

首轮 `SourceOsEditionId=Enterprise`、`TargetOsEditionId=Professional` 与本轮 `TargetOSVersion=26100.9457` 只是本次 Setup 的字段。它们不能确认最终所选 Edition，26100 也与 24H2/25H2 共用基底一致。先确认最终渠道提供 Enterprise，且获准启动安装程序后界面明确允许 **保留个人文件和应用**。任一项不符立即退出。GE25H2 指标 Green / GStatus=2 / GatedBlockId=None，首轮两条打印 INF 是迁移排除；未发现实际 safeguard hold 证据。**本次实际阻拦是安装过程的 PAN 设备挂起。** 无下载大型映像、无启动安装程序，未实测保留选项。 [本机版本证据](../../experiments/evidence/windows-25h2-upgrade-failure-r2/04_DRIVERS_AND_ENTERPRISE_PATH.md) · [Microsoft Safeguard Hold](https://learn.microsoft.com/en-us/windows/deployment/update/safeguard-holds)

## 最小、可逆整改方案

| 顺序 | 负责人参与与最小动作 | 验证与撤回 |
| --- | --- | --- |
| 1 保护与准入 | 负责人/管理员先把受限日志副本、系统与启动恢复分区映像、C/D 重要文件、正式 OA 和 Lab 工作树（含未暂存、未跟踪文件）、WSL/虚机备份复制到独立受控介质。确认 BitLocker 恢复材料和可读回性。MySQL81 与 MySQL84Lab 由有权限的负责人分别确认可恢复备份及配置，数据库本轮不接触。 | 抽样恢复与摘要核对完成；任何存储掉盘、复制失败或恢复材料缺失则暂停。 |
| 2 只验证 PAN 可逆隔离 | 负责人确认当前无需蓝牙网络共享、从本机控制且有有线或 Wi-Fi 连通。下一轮另行批准时仅临时停用设备管理器中精确对应 `BTH\MS_BTHPAN` 的 **Bluetooth Device (Personal Area Network)**，保留 Microsoft INF、实体 MediaTek、其他蓝牙 profile 与原状态。避免同时改 VirtualBox、VMware 或 MuMu。 | 核对 PnP 设备停用状态，验证 Wi-Fi/有线与实际使用的蓝牙音频/HID，完成一次常规重启后复核并验证可重新启用。仅把网络状态从 Disconnected 变更，或仅关蓝牙开关，不能证明目标安装不会重新枚举 PAN。影响日常连接或目标设备无法单独隔离则撤回。 |
| 3 批准一次升级 | 负责人/组织 IT 确认 Enterprise 目标、保留应用、有效备份和升级窗口。单一变量保留到试验时方能判断是否相关。 | 成功后确认 Enterprise 25H2 / 26200 系列与激活、检查 PnP、Bluetooth PAN 恢复和网络，再按各项目原有授权做验证。重遇同一故障则停止并保全新日志，请 Microsoft 与 ASUS 针对 PAN 设备重启取证。不得用下一次成功单独证明驱动根因。 |
| 4 条件性厂商修复 | 若单一 PAN 隔离仍复现或不可行，由 Microsoft/ASUS 确认对应 Windows 累积更新或精确 MediaTek OEM 蓝牙包是否修正该行为。获批后每轮只改一项，并先准备回退。 | 记录安装包、版本、设备枚举和错误对变化。没有明确适用性，不删系统 INF，不更新 BIOS/SSD 固件，不改存储模式，不重置 Windows。 |

本轮未卸载或停用驱动、未更新固件、未启动 Windows 安装程序、未操作数据库、未触及 Gold/Vault 或未提交工作。已知未决项为 PAN 底层触发机制、目标日志末段缺口、故障的确切复位方式、OEM 修复适用性、实际 Enterprise 介质选择及备份验收。**A-02.1 真实数据库实施仍阻塞，先由 ChatGPT 独立复审本报告，再由负责人裁定整改。**
