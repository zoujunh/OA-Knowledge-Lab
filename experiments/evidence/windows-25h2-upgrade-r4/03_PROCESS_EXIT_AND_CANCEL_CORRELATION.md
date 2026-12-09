# R4 补充脱敏取证｜服务、进程与取消调用

时间均为 2026-12-09 北京时间。日志中机器名、账户、命令行、更新及任务 GUID 未收录。PID、调用编号和时间仅用于同一启动会话中的关联，跨重启可能重复分配。

## 系统日志、WUA ETW 和 R3 执行记录

| 时间 | 只读数据与结果 |
| --- | --- |
| 16:58:20.860 | Kernel-General ID 12，版本 22000.2176。16:58:54.220，WindowsUpdateClient ID 20，Windows 11 version 25H2，0xC1900101。扩展码与 R2 的历史原件对照。 |
| 17:08:49.754 | 已保全的 WindowsUpdate ETL 解码行 160，WUA Agent 发出进程 PID 11396，搜索 ExitCode 0x00000000。 |
| 17:09:58.341 | System / Service Control Manager ID 7034，Windows Update，意外终止计数 1。该事件未给出被结束进程的 PID、退出状态、父进程或操作者。 |
| 17:17:40.099 | WUA 解码行 170，PID 23860，InitializeSus。搜索结束至下一次初始化的日志间隔不能用作进程退出时间。 |
| 17:25:59.933–17:26:00.967 | WUA 行 263–266，PID 23860，Download Call ID 1：Cancel Request context=2，DownloadManager 取消目标修订，UUP 返回 0x8024000B。同期功能暂停开始时间 17:25:59。Context 值仅作为日志字段，不用来推断操作者。 |
| 18:03:40.487–18:04:18.852 | User32 1074，RuntimeBroker.exe 请求重启；EventLog 停止后 Kernel-General ID 12 确认 22000.2176 启动。时间晚于 17:26。 |
| 18:38:39.100–18:39:46.645 | WUA 行 10121、10160–10164、10218：下载文件校验有效；MoUpdateOrchestrator 启动 Deploy call 221；该部署向目标更新报告 20%。WindowsUpdateClient ID 43 时间为 18:38:45.326。 |
| 18:47:08.411、18:47:08.435 | R3 历史执行记录显示获准的常规重启已发出。System / User32 ID 1074 映像 shutdown.exe、动作重启、原因码 0x800000ff。 |
| 18:47:11.856–18:47:21.253 | WUA 行 10303–10320，事件发出进程 PID 4580，Deploy call 221 收到取消，Ongoing → Abort Pending。进入 DoServicePreShutdown 后同一任务再次收到取消。 |
| 18:47:37.030–18:48:13.819 | SCM ID 7043 Windows Update 预关停未正常完成；随后 EventLog 停止、Kernel-General 关机并于 18:48:03.858 从 22000.2176 启动。WUA 行 10323，PID 4560，InitializeSus。 |

## 进程审计及传输日志读回

| 入口 | 实测读回 |
| --- | --- |
| `wevtutil qe Security`（4688/4689 筛选） | Access is denied，退出 5。`auditpol /get` 查询创建/终止子类别退出 1314，缺少权限。无法确认事故时是否采集进程审计。 |
| Kernel-Process Analytic、Sysmon、Application | Analytic 当前禁用，读取窗口没有匹配记录；未找到可读的 Sysmon Operational 通道。Application 的 1000/1001/1002 过滤得 76 条，字段中未匹配本轮筛选的更新相关进程。 |
| USO/UX | 18 份非空 System ETL、11 份非空 User ETL，用 Get-WinEvent -Path -Oldest 读取。所查事件的可呈现内容未提供任务管理器终止目标的记录。 |
| BITS Operational | 17:10:38.767 Event 5 取消、17:10:38.769 Event 3 创建，BITS ETW PID 31460，两个事件的客户端 PID 均为 4120，标题未含 25H2。17:10:40.774 ID 310 对等模块错误 0x80070032。同样不能把客户端 PID 当作已识别的任务管理器操作者。 |
| DO ETL 与实时队列 | 默认服务日志目录拒绝访问；Get-DeliveryOptimizationLog 未加 Flush，返回 PermissionDenied。实时队列 36 Caching、11 Complete、3 Paused，未对应到 25H2。 |
| Win32_Service 和暂停状态 | 非管理员取样时 wuauserv、UsoSvc、DoSvc 均 Running，BITS Stopped（服务退出码 0）。此时 PausedFeatureStatus=1。未触发构建、更新搜索、服务控制或升级。 |

[原 R4 ETL 解码方法](02_DOWNLOAD_QUEUE_AND_TRACE.md) · [R3 重启执行记录](../windows-25h2-remediation-r3/02_PAN_CYCLE_AND_RESTART.md) · [Microsoft DO 历史日志读取要求](https://learn.microsoft.com/powershell/module/deliveryoptimization/get-deliveryoptimizationlog)
