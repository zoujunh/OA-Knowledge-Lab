# Windows 11 25H2 升级回滚专项根因报告

[Codex Plus/只读根因诊断] [P02a/A-02.1 Windows 25H2] [0f219117f14cc87898697d2ac07745d427c9fb24]

2026-12-09，Asia/Shanghai。诊断仅针对当日 Windows Update 25H2 尝试。读取现有安装、回滚、事件和驱动记录，未执行 SetupDiag、系统修复、服务操作、升级、数据库连接或访问项目业务数据。

## 结论

**完整错误为 `0xC1900101 – 0x40021`。失败发生在第二次启动 `SECOND_BOOT`，操作 `SYSPREP_RESPECIALIZE`。** 本机回滚日志记录 `OOBEBoot,Start`、phase 4、op 33（十进制），并回报该错误对。Panther 最后一项是 `Execute online actions` 内的 SYSPRP/SPPNP 等待设备安装，当时完成 34 项中的 8 项。随后安装未完成，WinRE 启动回滚。**触发异常重启或中断的具体组件尚未证实。** 回滚代码、阶段和最后动作有直接证据。现有数据不支持指定某个驱动为根因。 [日志定位及行号](../../experiments/evidence/windows-25h2-upgrade-failure/01_SETUP_AND_ROLLBACK.md) · [Microsoft 结果码和扩展码](https://learn.microsoft.com/en-us/windows/deployment/upgrade/upgrade-error-codes) · [同错误对的安装界面命名记录](https://learn.microsoft.com/en-us/answers/questions/3977322/win11-update-from-win10-error-code-0xc1900101-0x40)

Windows Update 事件 20 确认目标是 25H2。BlueBox 与回滚遥测中的 26100 是 Setup/基础映像版本，Panther 明确排队 25H2 启用包 KB5054156。微软说明 24H2/25H2 共用系统核心。另有一处应在重试前确认的差异：源 Edition 为 Enterprise，Setup 遥测里的映像目标字段为 Professional。该字段不证明最终 Edition，也无证据将它与 16:55 的中断建立因果。应从管理渠道核对实际目标 Enterprise、zh-CN、x64，以及“保留个人文件和应用”是否可选。 [25H2 启用包](https://support.microsoft.com/en-us/servicing/os/windows/docs/2025/02/kb5054156-feature-update-to-windows-11-version-25h2-by-using-an-enablement-package) · [Windows 升级路径](https://learn.microsoft.com/en-us/windows/deployment/upgrade/windows-upgrade-paths)

## 证据等级与候选原因

A 为故障窗口内的直接日志，B 为可关联同一对象的旁证，C 为时间或环境线索。B/C 均不足以归因。

| 等级 | 线索与设备 | 结论及反证 |
| --- | --- | --- |
| A | Panther 16:55:19～20、Rollback 16:56:28、回滚后事件 6008/Windows Update 20 | 第二次启动的设备安装等待未完成；Windows 将上次关机标为异常。日志未给出失败子操作 HRESULT、确切设备或蓝屏模块。6008 内嵌时间与安装日志有数秒差异。无法区分挂死、复位、断电或未留转储的 bugcheck。 |
| B | MuMu 虚拟显示，`mumuidddriver.inf`，旧 `oem55.inf`、目标 `oem92.inf`，MuMu 20.36.41.498，`MuMuIddDriver.dll`、`WUDFRd.sys` | 第一项建议核对的第三方设备。旧系统在 16:58:22 的事件 219 可精确映射到同一设备，但该事件发生在回滚后，且前几天也发生；目标 SetupAPI 323 行曾记录配置并启动。需验证是否是 Microsoft 说明的 UMDF 启动重试情形，以及目标系统是否另有未读取的终止记录。 |
| B | AMD 平台 PCIe 根端口 00:01.2、1022:14B8，`pci.inf`；其下游标准 NVMe `stornvme.inf` | 15:26:30 有 WHEA 17 可纠正事件，过去约一周事件筛选共 442 个 ID 17；同端口早已有记录，故障窗口内未见关联的磁盘 reset、timeout 或不可纠正 WHEA。属于独立硬件稳定性风险，需查清再承担数据写入密集升级。 |
| C | VirtualBox NDIS/Host-Only，`vboxnetlwf.inf`（旧 oem34）、`vboxnetadp6.inf`（旧 oem16），Oracle 5.2.44.0；VMware `netadapter.inf`（旧 oem78），14.0.0.5；MuMu 内核、Wintun、NPF | 虚拟和过滤驱动确有安装或加载，VirtualBox 旧版兼容性待核验。目标 VMware VMnet1 有 SUCCESS，VirtualBox 目标日志未见失败终结。候选需要逐项检查，当前不能归因。 |
| C | AMD 核显 `u0383113.inf`（oem17，31.0.12024.2005），NVIDIA `nvami.inf`（oem96，595.97），AMD 芯片组与 MediaTek/Realtek | AMD 核显目标 SetupAPI 安装段成功，未见对应 NVIDIA、网络或芯片组错误。保留双显卡/OEM 电源控制作为兼容评估对象；不建议批量改动。 |
| C | 两个打印 INF 的 BlockMigration=True、PITR.dll 缺失、Xbox INF 错误、用户态 WER、回滚 mutex | 打印包是两个 Microsoft 包的迁移排除，Appraiser 当前 25H2 为 Green、GStatus=2，Setup 实际进入 OOBE。PITR 报错后仍继续。Xbox 和 CMedia 错误在回滚后。AppStoreServer.exe 的 WER 在目标侧留存，但缺少它引发系统复位的证据。 |

[事件与 SetupAPI](../../experiments/evidence/windows-25h2-upgrade-failure/02_EVENTS_AND_DEVICE_LOG.md) · [INF、版本和设备映射](../../experiments/evidence/windows-25h2-upgrade-failure/03_DRIVER_AND_FIRMWARE_MAP.md) · [Microsoft 事件 219 说明](https://learn.microsoft.com/en-us/troubleshoot/windows-client/setup-upgrade-and-drivers/event-id-219-when-device-plugged-in-windows-system)

## 兼容性核对

- **MuMu** 的官方要求和发行说明未为现场 `20.36.41.498` 虚拟显示包提供明确的 25H2 认证或本错误的修复公告。后续应向厂商提交版本、时序与设备类别，保留厂商确认、模拟器数据和可恢复方案。 [官方系统要求](https://www.mumuplayer.com/help/win/minimum-system-request-mumu-windows.html) · [MuMu 发行说明](https://www.mumuplayer.com/update/)
- **FA507RM 与 AMD/NVIDIA**：机器为 FA507RM，BIOS `FA507RM.315` 与 ASUS 下载页列出的最高版本号相同。ASUS 明确列出当前 AMD 核显版本及 Win11 21H2 最低要求，最低要求不能证明现场包完成了 25H2 验证。AMD 对移动平台建议 OEM 驱动。NVIDIA 595.97 官方列表包含 Windows 11 与 RTX 3060 Laptop，未独立证明本机的混合显卡和 25H2 迁移链。 [ASUS 驱动](https://www.asus.com/supportonly/fa507rm/helpdesk_download/) · [ASUS BIOS](https://www.asus.com/supportonly/fa507rm/helpdesk_bios/) · [AMD 6800H](https://www.amd.com/en/support/downloads/drivers.html/processors/ryzen/ryzen-6000-series/amd-ryzen-7-6800h.html) · [NVIDIA 595.97](https://www.nvidia.com/en-gb/geforce/drivers/details/266134/)
- **网络虚拟化**：Oracle VirtualBox 7.2 文档列出 Windows 11 x64 宿主，不覆盖本机 5.2.44.0 包。Broadcom 的 Workstation 要求需按实际产品版本核验，VMnet 驱动版本不足以识别整个产品版本。现有 Wintun/NPF 只定位到驱动名与状态。 [Oracle 宿主支持表](https://docs.oracle.com/en/virtualization/virtualbox/7.2/user/Introduction.html) · [Broadcom Workstation 要求](https://knowledge.broadcom.com/external/article?legacyId=90112)
- **25H2 已知问题**：查阅 Release Health 及本机 Appraiser 只读指标。未发现与证据对应的明确已知阻拦；例如官方记录的 PxHlpa64.sys 问题在标准文件路径及同名服务未找到。Green 是当前本机指标，并不保证下一次升级成功。 [25H2 Release Health](https://learn.microsoft.com/en-us/windows/release-health/status-windows-11-25h2) · [Microsoft Safeguard Hold](https://learn.microsoft.com/en-us/windows/deployment/update/safeguard-holds)

## SetupDiag 与证据缺口

自动 SetupDiag 在回滚后被启动，设定 90 秒等待，结果 `0x800705B4`（超时）；XML 和登记项均未找到。本机残留 SetupDiag `1.7.0.0` 的 Authenticode 为 Valid，本轮未运行。回滚的 EVTX 直接读取、Get-WinEvent 和 wevtutil 均被拒；Setup 自身找不到有效 dump/signature，常规位置未定位到 setupmem.dmp，也未进行调试。BlueBox、Panther、Rollback、当前及回滚 SetupAPI 和当前系统事件已读取，旧日期日志排除。

**进一步运行官方 SetupDiag 有必要。** 建议下一步由具备正常读取权限的管理员，先在加密的外置证据位置保全现场，再使用官方签名版本对副本运行离线规则。若确需下载或执行，先说明来源、签名/摘要、输出目录和副作用并取得同意。明确指定 LogsPath、Output、NoTel、ZipLogs=False，避免自动上传，避免在线模式默认写诊断注册项。先核对相关 EVTX；如仍无施害设备证据，升级为 Microsoft/ASUS 支持诊断。报告只交付脱敏字段。 [Microsoft SetupDiag](https://learn.microsoft.com/en-us/windows/deployment/upgrade/setupdiag) · [升级日志指南](https://learn.microsoft.com/en-us/windows/deployment/upgrade/log-files)

## 分级处理与再次升级

| 风险 | 建议动作及退出条件 |
| --- | --- |
| 低 | 保全证据和可恢复备份；核对 Enterprise 目标、语言、架构、激活与保留应用选项；管理员复核离线 EVTX/SetupDiag。升级窗口前让 ASUS 或 SSD 厂商结合 NVMe 与 PCIe 事件检查健康，先读取 SMART/可靠性和系统事件。若 NVMe 有重置、不可纠正错误或复制不稳定，先处理存储。 |
| 低 | 在获准的下一次尝试前减小干扰，保持电源、可用空间和恢复介质，安全移除无关外设，正常关闭模拟器、VM、VPN 和 IDE。关闭应用不保证其内核过滤器退出。先完成可恢复性核验再开始升级。 |
| 中 | 若离线事件或厂商确认将问题收敛到 MuMu，先备份模拟器，再只用官方方案升级或通过产品卸载流程临时移除相关虚拟设备组件。每轮只调整一组，重启验证 Windows 状态和日志。若证据改指 VirtualBox / VMware / VPN，优先由其厂商维护流程更新对应单一组件，避开同时破坏 WSL 或网络。 |
| 中 | 在观察到具体 OEM 设备故障后，按 ASUS 推荐逐个匹配 AMD 芯片组/核显或 NVIDIA 版本，保留可回退安装包。图形驱动变更要核对混合显卡、外屏及 CUDA。备份和证据未齐，不做清洁启动后盲目反复重试。 |
| 高 | NVMe 固件或 BIOS 变更仅在厂商确认精确型号、修复公告和必要性后另行审批。当前 BIOS 315 没有证据要求重刷。保护恢复密钥和恢复介质，不以切换控制器模式、关闭安全功能、跳过兼容阻拦或重装作为首选。 |

下一次只使用获批的 Windows Update 或正确的 Enterprise 部署介质，核对可保留应用和文件、没有 safeguard hold，确认能恢复后再尝试一次。21H2 不能直接用 24H2 专用的启用包单独升级。若再次回滚，保留新旧日志，记录变更与精确时点，停止连续尝试并提交相应厂商。若升级成功，检查实际 Enterprise 25H2 / 26200 系列和设备状态，再按下表恢复业务验证。 [Microsoft 25H2 适用范围](https://support.microsoft.com/en-us/servicing/os/windows/docs/2025/02/kb5054156-feature-update-to-windows-11-version-25h2-by-using-an-enablement-package)

## 升级前备份与环境影响

备份动作仅作计划。管理员应在独立、加密、可读回的介质保全原始升级记录、系统盘与启动/恢复分区的可恢复映像、BitLocker 恢复材料及关键项目数据。先核实恢复介质可启动、备份摘要、可用空间和恢复责任。不要只依赖系统回滚。 [Microsoft BitLocker FAQ](https://learn.microsoft.com/en-us/windows/security/operating-system-security/data-protection/bitlocker/bitlocker-overview-and-requirements-faq)

| 环境 | 升级前保存与升级后验证 |
| --- | --- |
| MySQL81 / 正式 OA 数据库 | 独立保存现有配置、服务配置和授权备份，先核验可恢复；热运行的 datadir 不能当成一致性文件备份，数据库验证须另有授权。升级后先看 SCM、实际路径、身份和监听，避免误把旧实例改成 Lab 或自动执行迁移。 |
| MySQL84Lab | 单独保存配置、datadir 身份、证书/ACL 方案、可能已有的实验备份。升级后继续 WP-06 的 UUID、权限、回环、防火墙核验。此次升级诊断不解除实库门禁。 |
| 正式 OA 毕业设计与 OA Knowledge Lab | 各自备份工作目录、项目配置、必要依赖/制品引用和 Git 元数据，密钥走独立受控渠道；禁止把两套项目或库的配置合并。升级后先对比固定 SHA、配置和项目路径，再按授权恢复。 |
| Git 未提交文件 | 分别记录各工作树分支与 HEAD，备份暂存、未暂存与未跟踪文件。保留整个工作树和 Git 元数据，单独验证 untracked 清单和可读回性。Git 远端或 bundle 无法保存未提交内容。原桌面工作区已有变更，未触碰。 |
| Java、Maven、Python、Node.js | 记录真实解释器、用户/系统 PATH 的必要项目、版本、依赖锁和缓存位置；只保存秘密引用。升级后先做版本和路径检查，然后在独立目录离线构建回归。 |
| WSL 2、VM、VPN | 在批准窗口保全发行版导出、虚机磁盘/设置和 VPN 配置；验证副本后方可重试。升级后先确认虚拟化和 WSL 版本，再验证来宾、桥接和端口，防止网络改动扩大暴露。 [Microsoft WSL 备份](https://learn.microsoft.com/en-us/windows/wsl/faq#how-can-i-back-up-my-wsl-distributions) |
| NVIDIA GPU | 保存已验证的驱动版本、OEM 包摘要与可回退方式，重启后先核实 nvidia-smi、设备状态、驱动/CUDA 能力及双显卡，实际模型按项目独立授权。 |

**仍未核实**：具体触发器、目标 EVTX 详情、最终生效的安装 Edition、独立硬件健康检查、厂商对现场精确驱动版本的 25H2 实证，以及备份、再次升级和恢复的实际结果。本轮只形成可独立复审的证据和处理顺序。
