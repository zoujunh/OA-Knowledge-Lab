# R6 脱敏原始证据｜实时进程、部署任务和设备

2026-12-09，北京时间。取证仅收录关键字段，父进程按同次启动且创建时间较早的可见进程核对。原始命令行不可见的条目保留为不可访问；没有用缺失字段推断参数。CPU 和 I/O 是进程累计计数，I/O 增量不等同于物理磁盘吞吐或网络字节。

## 实时状态

- 19:42:23，Edition=Enterprise、Version=21H2、Build=22000.2176、Arch=X64、InstallLanguage=0804、Boot=18:48:03.500。SetupPhase=0、SetupType=0、SystemSetupInProgress=0、OOBEInProgress=0。
- 19:42:23，Microsoft.Update.Session / IUpdateInstaller.IsBusy=False，Microsoft.Update.SystemInfo.RebootRequired=False；19:44:47 后重复同样结果。WindowsUpdate Auto Update/RebootRequired 与 CBS RebootPending 读取均为 ItemNotFoundException。
- WUA Search 设置 Online=false、CanAutomaticallyUpgradeService=false。指定未安装未隐藏软件筛选成功（ResultCode=2），0 项。WUA 历史目标为同一修订 1，只返回之前 16:47:29（历史字段）0xC1900101 和 17:26:01 0x8024000B。DO 50 项：Complete 11、Caching 36、Paused 3，合计 7,497,057,560。未发起在线搜索或下载。
- 功能暂停 PausedFeatureStatus=1，FeatureStart=09:25:59Z、FeatureEnd=12 月 15 日 16:00Z，对应北京时间 17:25:59 至 12 月 16 日 00:00。

| 进程或托管服务 | PID / 父进程 ID 和映像 | 启动时间 | 两次采样活动 |
| --- | --- | --- | --- |
| SetupHost/SetupPlatform/SetupPrep/setup/WindowsUpdateBox/UsoClient | 所查未观测 | 不适用 | 19:42 两次无上述进程；19:44 专项复取未见 SetupHost/SetupPlatform/SetupPrep/WindowsUpdateBox。 |
| MoUsoCoreWorker.exe | 22964 / 32848 svchost.exe | 18:50:17.449 | 19:42 两次、19:44 两次均无 CPU 和读写增量。 |
| TiWorker.exe | 27800 / 1468 svchost.exe | 19:18:34.476 | 19:42 两次无 CPU 和读写增量。 |
| TrustedInstaller.exe | 18852 / 1292 services.exe | 19:18:34.445 | 19:42 两次无 CPU 和读写增量。 |
| wuauserv / svchost.exe | 4560 / 1292 services.exe | 18:48:13.787 | Running；19:42:25→19:42:33，CPU +1.53125 秒，读 +770,048，写 +40,960 字节。 |
| DoSvc / svchost.exe | 4580 / 1292 services.exe | 18:48:13.787 | Running；同期 CPU +0.015625 秒，读写无增量。 |
| UsoSvc / svchost.exe | 32848 / 1292 services.exe | 18:50:17.256 | Running；同期无 CPU 与读写增量。 |
| BITS / svchost.exe | 26864 / 1292 services.exe | 19:36:38.944 | Running；同期无 CPU 与读写增量。 |
| wuauclt.exe（ETW 安装处理器） | 5804 / 4560 svchost.exe | 19:18:12.419 | 19:44:40.338→19:44:47.692，CPU +6.03125 秒，读 +33,246,374，写 +33,246,374 字节。线程数 5，无发现匹配的 Setup 子进程。 |

使用 Win32_Process 对上述定向进程采样。普通令牌无法取得采样进程命令行；BlueBox 只提取历史调用中 PreDownload/Package 等已出现的参数，不作为正在运行的进程命令行。以窗口前后两次取样记录，不推断进程在间隔之外的活动。

## 部署身份与窗口

- System / WindowsUpdateClient Event 43 两条：18:38:45.326、19:18:12.950。两条事件中的 Update ID 归一化后 SHA-256 均为 `54f9aa360e1876564f8eec6d69a0f81b65142855de07c0f88170f5cc9888a4db`，修订号 1。原始 GUID 保留本机。
- R4 旧任务 ID 摘要 `b128f1e77f27c58c6ab5c4f2b98dd07ddefa6a6691770ec7d41becfb497b4e63`；R6 新任务 ID 摘要 `db987633022687c2f4a7e2eec27f634a2b39f00560de8f7aa9c2a34441db068d`。从同一已核验更新的部署 ETW 关联，原始任务 ID 比较不等。
- 只读复制三份 ETL 后，`Get-WindowsUpdateLog -ETLPath <本地副本> -LogPath <本地记录>` 退出 0，输出 148,883 bytes，975 行，最后可见 19:42:26。未用 ForceFlush。
- ETW 摘录：19:18:04.472 缓存文件全部有效（L713）；19:18:07.605 创建新 job（L748）；19:18:09.669 从 Not Processed 进入 Ongoing（L759–761）；19:18:15.137 Handler install（L795–798，PID 5804）；19:18:15.690 UpdatePriority 返回 C190040F（L810–811）；19:19:21.047 目标进度 20%、reboot unspecified（L812–816）。未找到对应终态。
- 19:05 后 USO/UX 可读非空 ETL：System 1 份（105 条），User 2 份（126、239 条）；读取元数据。无法从中绑定设置页具体绘制时点。WindowsUpdateClient/Operational 4 条；Setup 所查窗口无匹配记录。System 未见新 25H2 成败或 User32 重启请求。
- Panther/setupact.log 1,143,664 bytes，19:17:58.646；setuperr.log 1,653 bytes，18:37:59.032。两者正文访问拒绝。所查 Rollback/setupact.log 与常规 Panther 路径无文件。BlueBox 19:17:54 PreDownload，19:17:58 返回 0x0。SetupAPI 可读，最后写入 18:48:17.763，尾部 5 个本次启动后的段，无 PAN 匹配。Kernel-PnP/Configuration 与 DeviceSetupManager/Admin 所读窗口未发现 PAN 安装匹配。PAN 同一 R3 实例，OK、问题码 0、bthpan.inf、10.0.22000.1817。

参考 [R4 下载与部署证据](../windows-25h2-upgrade-r4/02_DOWNLOAD_QUEUE_AND_TRACE.md) 和 [R4 进程退出补充](../windows-25h2-upgrade-r4/03_PROCESS_EXIT_AND_CANCEL_CORRELATION.md)。

## 19:46 复取样

19:46:27.353，同一 wuauclt.exe PID 5804 仍在，累计读 6,843,641,296、写 1,264,599,575 字节，较 19:44 继续增长。所查 SetupHost/SetupPlatform/SetupPrep/WindowsUpdateBox 均未出现；WUA Busy=False / RebootRequired=False，Panther 最后写入仍为 19:17:58.646。未见新 25H2 终态或重启请求。
