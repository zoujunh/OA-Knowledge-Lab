# Windows 25H2 R4 补充｜回滚后进程退出与更新取消

[Codex Plus/只读诊断] [Windows 25H2 R4 补充] [89e4208b6de2987735aaad75ff11d228a6a37dbe]

2026-12-09，北京时间。PR #10 补充审查证据。被复核的 R4 原件保留。 [R4 主报告](WINDOWS_25H2_UPGRADE_R4.md) · [本轮脱敏证据](../../experiments/evidence/windows-25h2-upgrade-r4/03_PROCESS_EXIT_AND_CANCEL_CORRELATION.md)

## 因果结论

**首次升级回滚与回滚后的取消是不同事件。** 首次升级在第二次启动阶段失败，R2 的 SetupDiag 和 SetupAPI 定位到 PAN 设备安装挂起。负责人补充的操作发生在回滚、返回桌面以后，因此该操作不能解释第一次失败。负责人记得曾在任务管理器结束一个 Windows Update 相关进程，未提供精确时间、进程映像或 PID。 [R2 报告](WINDOWS_25H2_UPGRADE_FAILURE_DIAGNOSIS_R2.md)

| 时间 | 可确认事实 | 对用户操作的归因 |
| --- | --- | --- |
| 16:58:20–16:58:54 | 回滚后系统已启动到 22000.2176；WindowsUpdateClient Event 20 记录首次升级失败。 | 用户操作发生在首次回滚之后。 |
| 17:09:58.341 | Service Control Manager 7034 确认 Windows Update 服务意外终止。此前 WUA 由 PID 11396 在 17:08:49 发出成功搜索记录，17:17:40 由 PID 23860 初始化。 | **最值得核查的对应事件，未证实。** 7034 没有提供被结束进程的退出状态、父进程或操作方。WUA PID 是事件发出方，无法据此确认任务管理器结束的对象。 |
| 17:25:59–17:26:01 | 功能更新暂停开始时间为 17:25:59。已初始化的 WUA PID 23860 收到下载调用取消，接着该 25H2 修订的下载返回 0x8024000B。 | 17:09 意外终止后 WUA 已恢复，且相隔约 16 分钟。暂停时间与取消紧邻；暂停和下载取消的发起方及直接调用链仍未证实。 |
| 18:38:39–18:39:46 | 同一 25H2 修订的缓存文件通过校验，后续部署进入安装并报告 20%。 | 17:26 的下载取消未持续阻断后续部署。20% 是这次部署进度。 |
| 18:47:08–18:48:14 | **R3 获准常规重启** 在 18:47:08.411 发出，User32 1074 在 18:47:08.435 记录 `shutdown.exe` 请求重启。3.4 秒后，同一 25H2 部署收到取消并进入 Abort Pending；随后 WUA 预关停再次取消。SCM 7043 记录 WUA 预关停未正常完成。18:48:03 系统重启回 22000.2176，18:48:13 WUA 初始化。 | 取消与获准重启的关停流程高度吻合。这条证据补充了 R4 对 18:47 背景的描述。最初取消请求的直接发出方和最终部署 HRESULT 仍未取得。当前没有关联这次部署取消与先前任务管理器操作的证据。 |

[队列与既有 ETL](../../experiments/evidence/windows-25h2-upgrade-r4/02_DOWNLOAD_QUEUE_AND_TRACE.md) · [R3 常规重启执行记录](../../experiments/evidence/windows-25h2-remediation-r3/02_PAN_CYCLE_AND_RESTART.md)

## 是否可能产生持续异常

如果手动结束的是承载 WUA 或更新协调工作的进程，当时运行的调用可能中断；这与 17:09 的服务意外终止相容。现有日志没有把这一动作与 17:26 的具体 UUP 下载调用关联，也没有把它与 18:47 的部署取消关联。

WUA 17:17 和 18:48 均重新初始化，18:38 目标文件校验通过，R4 后续检索成功。本次复取样时 WUA、UsoSvc 和 DoSvc 运行，功能更新仍暂停。BITS 有 17:10 的另一条任务取消，未见与 25H2 绑定；DO 实时队列有暂停项和缓存项，历史 DoSvc ETL 无权读取。**未发现手动结束进程造成持续服务故障、缓存破坏或设置页 0% 的证据。** 现有采样无法证明再次提供或安装 25H2 一定正常。

Security 4688/4689 直接查询拒绝访问，进程审计设置读取也因权限失败。Kernel-Process Analytic 当前禁用，未找到 Sysmon 通道；所查应用事件和 USO/UX ETL 未给出相符的退出证据。本轮无法取得被终止进程的确定 PID、父进程、退出时间及退出码。即便后续取得 4688/4689，也需区分创建者与结束操作者，并在同一次启动会话内匹配 PID。 [Microsoft 4688](https://learn.microsoft.com/en-us/windows/security/threat-protection/auditing/event-4688) · [Microsoft 4689](https://learn.microsoft.com/en-us/previous-versions/windows/it-pro/windows-10/security/threat-protection/auditing/event-4689)

## 执行边界与交接

仅查询事件日志、服务、既有 ETL、暂停状态和 DO 状态。未触发 UAC 或更新搜索，未清理缓存、重置 Windows Update、修改注册表或服务、恢复更新或启动升级。A-02.1 保持 BLOCKED。没有基于本线索的系统修复动作，等待 ChatGPT 独立复核。
