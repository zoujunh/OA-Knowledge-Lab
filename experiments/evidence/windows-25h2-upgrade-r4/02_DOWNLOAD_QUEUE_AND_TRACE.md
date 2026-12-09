# R4 下载队列、任务及 ETL 摘录

目标窗口为 2026-12-09，时间均为北京时间。原始 ETL、解码全文、更新与任务标识留在本机。表中为去标识的输出和摘要。`[25H2-update].1` 表示与 WUA 25H2 历史精确匹配的同一更新和修订号，`[same-deployment]` 表示同一部署任务。

## 下载队列、服务与缓存

| 只读入口 | 输出 |
| --- | --- |
| WindowsUpdate UpdatePolicy/Settings 与 UX/Settings | PausedFeatureStatus=1。PauseUpdatesStartTime 与 PauseFeatureUpdatesStartTime 都为 2026-12-09T09:25:59Z，结束均为 2026-12-15T16:00:00Z。 |
| Windows Update 缓存附查 | Online=false，已隐藏和未隐藏的未安装软件分别查询，均 0 项。 |
| 服务状态 | wuauserv Running/Manual，UsoSvc Running/Automatic，DoSvc Running/Automatic，CryptSvc Running/Automatic，BITS 和 WaaSMedicSvc Stopped/Manual，服务退出码为 0。 |
| Get-BitsTransfer / Get-BitsTransfer -AllUsers | 当前用户 0 项。全用户查询报 GetBitsTransferAuthException，系统账户队列未查。BITS Operational Event 310（17:10:40）说明对等帮助程序模块初始化失败，0x80070032，缺少与 25H2 更新标识的关联。 |
| Get-DeliveryOptimizationStatus | 19:02:58.748 和 19:03:05.855，各 50 项，Caching 36、Complete 11、Paused 3。两次汇总已下载字节均为 7,497,057,560，按任务比对 50 项均无增量。队列状态没有证实哪一项是该 25H2。 |
| Get-ScheduledTask / Get-ScheduledTaskInfo，任务目录读取 | WindowsUpdate/Scheduled Start 为 Ready，最近运行 12 月 8 日 22:44:44、结果 0x0。UpdateOrchestrator 目录存在，当前令牌不能枚举其任务。 |
| 更新缓存目录元数据 | SoftwareDistribution/Download 顶层 30 项，5 项在 16:30 后有最后写入。DataStore.edb 111,935,488 bytes，最后写入 18:48:14，未读取其数据库内容。系统 BITS 缓存目录不可读。缓存存在本身不能判断损坏。 |
| WindowsUpdateClient / TaskScheduler / USO | 系统日志确认 25H2 的 Event 43。TaskScheduler Operational 所查窗口未取到记录。另用 Get-WinEvent 从 12 份非空 USO/UX ETL 读取事件元数据，未得到能直接对应设置页 0% 的状态。 |

## Windows Update 和 Setup 事件摘录

ETL 只读复制到本机取证目录，运行系统自带的 `Get-WindowsUpdateLog -ETLPath <副本> -LogPath <本地输出>`，命令退出 0，导出 2,061,599 bytes，未使用 `-ForceFlush`。同一更新标识通过 WUA 历史关联。同一部署任务按日志中的 deployment job ID 关联。

| 时间 | 提供者和消息 |
| --- | --- |
| 17:25:59.933 | Agent Download Call 的 Cancel Request。 |
| 17:26:00.495 | DownloadManager Cancelling update [25H2-update].1。 |
| 17:26:00.967 | Handler 记录 [25H2-update].1 的 UUP 下载以 0x8024000B 取消。WUA 历史同一更新返回同码。 |
| 18:36:47、18:38:31 | MoSetup BlueBox 启动过已有更新的 PreDownload 处理，SetupHost 局部返回 0x0。 |
| 18:38:39.100、18:38:39.405 | DownloadManager：All files for update [25H2-update].1 were already downloaded and are valid。ComApi：Download call complete，succeeded=1、failed=0、cancelled=0。 |
| 18:38:41.406、18:38:44.937 | MoUpdateOrchestrator 创建并开始 [same-deployment]，把 [25H2-update].1 交给 OSInstaller。同一任务记录了 Client.OS.RS2.amd64。 |
| 18:38:45、18:39:46.645 | WindowsUpdateClient Event 43 记下 25H2 开始安装。相同部署任务对 [25H2-update].1 报告 Update progress 20%。这是部署进度。 |
| 18:47:11.856、18:47:11.917 | [same-deployment] 收到取消，状态 Ongoing → Abort Pending。 |
| 18:47:21.228–18:47:21.253 | WUA 进入服务预关停。同一任务再次收到取消，状态 Abort Pending；随后记录 UUP deployment session is not running。 |
| 18:48:13.820 | WUA 重新初始化。 |
| 18:57:52–18:58:02 | WUA 两次搜索成功，当前返回 0 个可安装软件更新；随后检查 Installer 非忙、无需重启、无活动 Setup 进程。 |

18:47 取消发起方、最终部署 HRESULT、设置页状态来源未取证。ETL 可确认任务生命周期到 Abort Pending，现态探针仅确认采样时刻空闲。

[Microsoft Windows Update 日志](https://learn.microsoft.com/en-us/windows/deployment/update/windows-update-logs) · [Get-WindowsUpdateLog](https://learn.microsoft.com/en-us/powershell/module/windowsupdate/get-windowsupdatelog?view=windowsserver2022-ps) · [Delivery Optimization 采样接口](https://learn.microsoft.com/en-us/powershell/module/deliveryoptimization/get-deliveryoptimizationstatus)
