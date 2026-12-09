# 系统事件和设备安装回执

必需数据从 Get-WinEvent 的当前 System、Application、Setup、Kernel-PnP Configuration 和 Windows Update 渠道核对。主筛选窗口 14:35～17:15，第二轮对齐 16:45～17:04。保存 provider、ID、时点和必要枚举，未保存账户、序列号、完整事件、转储或 WER 桶。

| 时间 | 来源 | 证据与限制 |
| --- | --- | --- |
| 15:26:30.069 | WHEA-Logger 17 | Corrected PCIe 报错，12 月 2 日起探针范围合计 442 个 ID 17、未见 18/19。该次 BDF 00:01.2，1022:14B8，当前父子拓扑指向 Microsoft PCIe 根端口及其下游标准 NVMe 控制器。既往有相同端口报错，离 OOBE 中断约 89 分钟。 |
| 16:48:37.356 | User32 1074 | MoNotificationUx.exe 计划重启，理由码 0x80020010。与后续异常关机分别记录。 |
| 16:53:14.792 | Rollback/setupapi/setupapi.dev.log 12～77 | 第三方 VirtualBox NDIS6 filter 安装片段，目标 INF oem56.inf/vboxnetlwf.inf。未从该记录发现终结失败。 |
| 16:55:12 | EventLog 6008 的嵌入上次关机时点 | 系统把上次关机标记为意外。与 Panther/SetupAPI 的 16:55:19～20 存在秒级时钟/记录差异；不能据此逆转顺序或判定电源中断。 |
| 16:55:19～20 | Rollback/setupapi/setupapi.dev.log | 323 行，目标系统标记 MuMu ROOT DISPLAY 已 configured and started，INF 为 oem92.inf；825 行 VMware VMnet1 和 1756 行 AMD 显卡相关段结束 SUCCESS；2293 与 2300 行最后记录 SUCCESS。 |
| 16:55:16 附近 | Rollback/WER/Report.wer 文件时间 | CLR20r3、AppStoreServer.exe，名称不足以证明发行者或与系统重启的因果。 |
| 16:58:22.842 | Kernel-PnP 219，已回到旧系统 | ROOT DISPLAY 设备的 WUDFRd 加载警告，原始状态为十进制 3221226341。用事件设备键与 Win32_PnPSignedDriver 精确匹配到 MuMu oem55.inf 20.36.41.498。12 月 2 日起同一设备 ID 219 共 8 条，早于本次升级也有记录。 |
| 16:58:30.624 | EventLog 6008 | 当前旧系统记录异常关机，不能据此区分挂死、复位、断电或 bugcheck。 |
| 16:58:36 及 18:04:33 | Windows/INF/setupapi.dev.log 269、277、400、408 | xboxaccessoriesservice.inf 和 xboxgamecontrollerdriver.inf 报 FAILURE(0x00000002)。发生于回滚返回旧系统后。 |
| 17:01 | 当前 Application WER 1001 | CMediaAudioControlPanel.exe 用户态报告，发生于回滚之后。 |

Rollback/setupapi 三份文件仅统计 12 月 9 日的段：dev 25 个段、offline 217 个段、upgrade 1 个段，未见与日期匹配的失败终结行。段计数不是驱动成功计数，日志可能中断。upgrade 文件中有历史 FAILURE，另日期排除。当前针对性事件筛选未见可关联内核 bugcheck 1001 或 Kernel-Power 41，也未见与中断绑定的 NVMe reset/timeout。Rollback 的 System、Application、CodeIntegrity、Kernel-PnP、WerKernel、WHEA 与 DeviceSetupManager EVTX 可列文件元数据，但 Get-WinEvent -Path、wevtutil /lf:true 及直接文件句柄均拒绝，未读取事件正文。
