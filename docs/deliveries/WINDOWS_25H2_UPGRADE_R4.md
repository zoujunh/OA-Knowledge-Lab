# Windows 11 25H2 R4 升级准备与下载 0% 专项诊断

**状态：诊断完成，升级未授权，等待 ChatGPT 独立审查。A-02.1 保持 BLOCKED。** 取证日期 2026-12-09，北京时间。

## 审查对象与本轮结论

以 PR #10 的 R3 交付 `f5931113c3df804560c045d6d74b05c868c4e6d5` 为起点，复核 R3 对 Bluetooth PAN 可逆性和 Windows/WP-06 隔离门禁的结论。用户随后确认设置页持续显示 25H2 下载 0%，本轮转为只读诊断。PAN 保持启用，问题码 0。 [PR #10 的 R3 独立复审](https://github.com/zoujunh/OA-Knowledge-Lab/pull/10#pullrequestreview-6258805041)

**已证实：功能更新当前处于暂停；25H2 当天的下载曾被取消，稍后已下载文件又通过 WUA 校验，之后同一部署任务在安装阶段被取消。采样时没有正在推进的下载字节，也无当前可安装 25H2 元数据或活跃安装。** 设置页的 0% 与取消后留存的状态或暂停后的展示一致，具体 UI 状态绑定未取得。由于更新曾验证有效缓存并推进到部署 20%，把 0% 归为“25H2 从未开始下载”不符合实测。现有证据也不支持把问题归为缓存损坏、BITS 故障或持续活动的后台升级。

## 可核验时间线

| 时间 | 证据和解释 |
| --- | --- |
| 16:58:54 | WindowsUpdateClient Event 20 记录已经回滚的首次失败。R2 的 SetupDiag 及回滚证据定位 `0xC1900101-0x40021`、SECOND_BOOT / SYSPREP_RESPECIALIZE、DeviceInstallHang；该历史失败独立于本轮 0% 判断。 |
| 17:25:59–17:26:01 | 暂停开始已写入。WUA 下载调用收到取消，同一更新修订 `.1` 的 UUP 下载记录 `0x8024000B`。时间差约 1–2 秒，是暂停与取消相关的直接时序证据，取消发起方未确认。 |
| 18:38:39–18:39:46 | 同一 25H2 的缓存文件均已下载且校验有效。MoUpdateOrchestrator 继续部署，并由 System Event 43 记录开始安装，任务随后报告 20% **部署**进度。此过程早于 R4，未证明触发者身份或最后安装阶段。 |
| 18:47:11–18:48:14 | 原部署任务从 Ongoing 转为 Abort Pending，WUA 服务预关停又记录取消，再初始化。未取得该任务最终 HRESULT。 |
| 18:57–19:03 | WUA 本地和联网元数据检索成功，均 0 个可安装软件更新。安装器 IsBusy=False、RebootRequired=False，Setup 注册状态为空闲，无 Setup 执行进程。两个 DO 采样中 50 项均无字节增量。 |
| 本轮读取 | PausedFeatureStatus=1，功能更新暂停至 **12 月 16 日 00:00**。暂停状态能影响新提供和队列恢复，但 18:38 已有任务继续进入部署，不能由暂停值单独解释当天所有历史。 |

微软将 0x8024000B 定义为操作取消。本轮没有找到首次回滚自动设置暂停的证据，也没有证明同一任务始终卡在 0%。 [R2 首次回滚取证](WINDOWS_25H2_UPGRADE_FAILURE_DIAGNOSIS_R2.md) · [元数据与主机读回](../../experiments/evidence/windows-25h2-upgrade-r4/01_WINDOWS_UPDATE_READBACK.md) · [队列与 ETL 摘录](../../experiments/evidence/windows-25h2-upgrade-r4/02_DOWNLOAD_QUEUE_AND_TRACE.md) · [Microsoft 更新错误码](https://learn.microsoft.com/en-us/windows/deployment/update/windows-update-error-reference)

### 排除项与权限缺口

- BITS 的手动启动状态和当前 Stopped 不能证明故障。当前用户无 BITS 任务，全用户队列因权限未读。Event 310 的对等模块警告缺少和该 25H2 的绑定。
- Windows Update、Update Orchestrator、Delivery Optimization 和 Cryptographic Services 在取样时运行。UpdateOrchestrator 任务目录存在但不可枚举。DO 队列有缓存及暂停项，无法仅凭字节量确定目标更新映射。18:38 的 WUA 整体校验通过，取样时未发现指向 25H2 缓存损坏的证据。
- R2 保留了旧日志证据。本轮未清理。18:38 的 Panther 正文因当前令牌访问被拒而未读取，无法核实取消之后的 Setup 内部阶段。用户报告的设置页状态未取到对应 UI 队列记录。没有修改 ACL 或触发 UAC。

## 目标版本、许可与官方渠道

| 项目 | 实测结论 |
| --- | --- |
| 本机版本与激活 | Windows 11 Enterprise 21H2，22000.2176，x64，安装语言 0804 / zh-CN。Volume:GVLK，LicenseStatus=1。激活状态已核对，组织许可资格和未来激活路径待确认。 |
| 历史 WU 目标 | Windows Update 标题为 Windows 11, version 25H2，Revision 1，ETL 部署使用 amd64，首轮记录也有 KB5054156-x64。首轮 Setup 遥测显示源 Enterprise 和目标映像字段 Professional，字段不足以确认最终 Edition；本轮没有可读取的新 offer 来确认目标 Edition 或安装语言。 |
| 当前渠道与包 | 当前 WUA 默认服务为 Windows Update，所查 WSUS 和目标版本策略无有效值。功能更新处于暂停且两种检索均无 25H2，不能验证当前设置页对应一份可安装的 Enterprise zh-CN x64 包。本机浅层盘点没有发现可验的完整介质。 |
| 保留文件和应用 | 通用就地升级存在保留路径。须在合法 Enterprise 渠道核实获批 25H2，以及匹配语言、架构、Edition 和实际保留选项。GE25H2 为 Green、无 GatedBlockId 只说明当前指标中未见阻拦，无法替代 Setup 判定。 |

优先保留原 Windows Update 路径，待组织和维护窗口就绪后核对适用的正式提供。21H2 已过支持期，微软升级路径要求此类源版本联系组织客户代表确认支持安排。若 Windows Update 无法明确提供正确目标，备选是组织批准的受管 25H2 部署或官方批量许可介质。KB5054156 的独立启用包要求源为 24H2，不能拿来直接升级 21H2。本轮无新介质下载、无兼容性绕过。 [Windows 升级路径](https://learn.microsoft.com/en-us/windows/deployment/upgrade/windows-upgrade-paths) · [企业 25H2 渠道](https://learn.microsoft.com/en-us/windows/whats-new/whats-new-windows-11-version-25h2) · [批量许可介质](https://learn.microsoft.com/en-us/microsoft-365/commerce/licenses/download-vl-products) · [KB5054156](https://support.microsoft.com/en-us/servicing/os/windows/docs/2025/02/kb5054156-feature-update-to-windows-11-version-25h2-by-using-an-enablement-package) · [Safeguard Holds](https://learn.microsoft.com/en-us/windows/deployment/update/safeguard-holds)

## 最小修复建议与关键风险

1. 先保留当前暂停和日志，维持 PAN 当前状态。若继续观察，可对照设置页记录同一时刻的 WUA、USO、DO 取样。在暂停结束前决定是否进入维护窗口，避免把暂停到期或手动恢复当作无副作用的元数据检查。 [Microsoft 暂停更新说明](https://support.microsoft.com/en-gb/windows/deployment/updates-lifecycle/pause-updates-in-windows)
2. 正式升级前，分别确认下列备份完成、可读取及恢复演练结果。负责人本轮明确未验证独立恢复副本，R3 对 PAN 测试的备份决定不延伸到系统升级。不要在 PR 存放备份、密钥或原始日志。
3. 待确认企业授权、备份与独立审查后，由负责人批准受控的更新窗口。若采用 WU，恢复更新可能继续多笔挂起更新，也可能重新进入部署；先明确这一影响。按实际 offer 或介质核定 Enterprise 25H2、zh-CN、x64 和保留应用；任一项不明则暂停。正式升级另取明确授权。如之后仍出现 0% 且无新进度，先按新任务 ID 追踪 WUA/USO 及 DO，再针对确证故障单独提出修复。当前无需重置 Windows Update 或清缓存。

| 未验证的恢复对象 | 升级或再次回滚的风险与核验方式 |
| --- | --- |
| C/D 个人文件、正式 OA 与 Lab 工作区 | 本地文件与未跟踪项可能不在远端。使用独立受控副本，抽样还原并核对两套工作区的工作树和未跟踪清单。 |
| MySQL81、MySQL84Lab | 服务配置与数据需分开保护。由获授权人员确认各自独立配置及一致性备份，并在隔离目标验证可恢复。本轮仅查看 Windows 服务状态。 |
| WSL、虚机、MuMu 等本地状态 | 确认独立导出可读取，并在隔离位置验证恢复。 |
| 系统恢复介质、BitLocker 材料及开发环境 | 本地保管恢复材料并先验证恢复介质可启动。记录 JDK/Maven/Python/Node、GPU、WSL 的版本和应用配置，供升级后逐项核对。 |

## 本轮操作状态

下列为 **Not Run**：修改更新状态、服务、注册表、缓存、权限、防火墙或驱动；重新停用 PAN；下载安装介质；触发正式升级；验证保留应用选项；备份或还原演练；数据库访问；升级后回归。只使用查询接口、系统自带 ETL 解码和脱敏证据。正式升级准入尚未通过，继续保持 A-02.1 BLOCKED，等待独立审查与负责人决策。
