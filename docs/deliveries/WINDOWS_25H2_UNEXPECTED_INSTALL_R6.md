# R6-URGENT｜Windows 25H2 意外重新进入安装状态

[Codex Plus/只读诊断] [Windows 25H2 R6-URGENT] [6c49210f33d4f7ce8fb9866b7d8343c889e9839a]

2026-12-09，北京时间。采样 19:42–19:46。**结论：Windows Update 重新启动了一个新的 25H2 部署任务，复用了 R4 的同一更新修订与已有缓存。** 19:18 的任务 ID 与 18:38 的任务 ID 不同。19:19:21 新任务确实报告 20%，19:44 关联的安装处理进程仍有 CPU 和读写活动。当前可确认到了 Windows Update 的安装处理阶段；无法确认已进入 Setup 内部的哪个具体子阶段。

## 已证实的时间线

| 时间 | 实际证据 |
| --- | --- |
| 18:38–18:47（R4） | 更新修订 .1 经缓存校验后由旧部署 ID 开始处理，报告过 20%。随后在 R3 常规重启期间进入 Abort Pending。 |
| 18:48:03 | 原系统 22000.2176 启动。此后 19:42 本机仍为 Enterprise 21H2、22000.2176、zh-CN、x64，启动时间未改变。 |
| 19:17:54–19:17:58 | BlueBox 显示 SetupHost 以 PreDownload 启动并返回 0x0。Panther/setupact.log 元数据最后写入 19:17:58.646。这里只确认这次预下载阶段调用退出。 |
| 19:18:04 | WUA 对同一 Update ID + Revision 1 报告全部文件已下载且有效。下载调用成功。19:01 已有内部搜索记录命中同一修订。 |
| 19:18:07–19:18:12 | MoUpdateOrchestrator 创建新 deployment job，内部部署调用 104。日志对这个刚创建的任务执行 Resume，状态 Not Processed → Ongoing。两个 System Event 43 的 Update ID 和修订一致，部署任务 ID 不同。 |
| 19:18:15–19:19:21 | 安装处理器进入 Install，日志发出进程 PID 5804；一条内部设置 UpdatePriority 失败为 0xC190040F，之后同一任务仍报告 20%。未取得终态 HRESULT，内部失败不能直接等同整次安装失败。 |
| 19:42–19:46 | SetupHost/SetupPlatform/SetupPrep/WindowsUpdateBox 未观测到，SetupPhase 和 OOBEInProgress 为 0。安装处理器 PID 5804 经核对为本次启动的 wuauclt.exe，仍有 CPU 和 I/O 增量。19:46 复取仍有同一处理器，WUA IsBusy=False、RebootRequired=False。 |

[R4 旧任务证据](../../experiments/evidence/windows-25h2-upgrade-r4/02_DOWNLOAD_QUEUE_AND_TRACE.md) · [R6 实时与 ETL 证据](../../experiments/evidence/windows-25h2-unexpected-install-r6/01_LIVE_DIAGNOSTIC_READBACK.md)

## 当前阶段与风险

| 分类或问题 | 结论与证据等级 |
| --- | --- |
| A · UI 单独显示安装 | **排除仅有 UI 的解释。** 新任务独立记录 20%，对应处理器仍有活动。截图的精确采集时间未由本机证据独立验证。 |
| B · 文件准备 | **已证实完成这一阶段。** 目标有效载荷复用了缓存。日志没有显示整包重新下载，DO 聚合与 R4 相同；系统范围的其他网络活动和个别辅助组件流量未判定。 |
| C · 安装执行 | **已证实部署进入 Windows Update 安装处理，且对应处理器在取样时仍活动。** SetupHost 在预下载时确实运行过；取样时未见独立 SetupHost/SetupPlatform，也无权限读取新 Panther 正文。因此无法确定是否仍在下层 Setup 操作、是否已经进入具体 Downlevel 子步骤，或 20% 后已推进多少。 |
| D · 待重启 | **尚未观察到。** WUA RebootRequired=False，两个所查重启标志不存在，本次最后一个进度回调是 reboot required=unspecified、commit required=No。未来若部署进入待重启，仍可能按系统策略触发重启，不能以本次采样保证。 |
| E · 第二次启动或配置 | **未发现证据。** 启动时间仍为 18:48:03，正常会话运行旧版系统，Setup/OOBE 标志为 0。 |
| F · 新失败或回滚 | **未知终态。** 未发现 19:18 之后同一更新的正式失败、成功或回滚事件。不能把 0xC190040F 内部属性错误或第一次 0xC1900101-0x40021 移作此次终态。 |
| 功能更新暂停 | **已证实在登记暂停窗口内创建了新任务。** 暂停开始 17:25:59，结束 12 月 16 日 00:00；19:42 仍为 PausedFeatureStatus=1。调用者是 MoUpdateOrchestrator；为何调度、是否有更早的用户或系统请求、暂停政策例外及是否曾短时改变均未知。 |
| PAN 风险 | **现况已证实，前景属风险判断。** R3 同一 PAN 实例启用、问题码 0，bthpan.inf / 10.0.22000.1817。所查新窗口无匹配安装失败。若此次最终进入相同的设备安装阶段，原故障条件是否复现仍未知。 |
| 可用更新与安装状态 | **不同视图。** WUA 本地筛选返回 0 项，历史只有之前的失败和取消。该搜索不列出当前部署的权威运行状态，不能据此否定 ETW 任务。只执行本地元数据搜索。 |

[Microsoft WUA 属性](https://learn.microsoft.com/en-us/windows/win32/wua_sdk/iupdateinstaller-properties) · [Microsoft Windows Update 日志](https://learn.microsoft.com/en-us/windows/deployment/update/windows-update-logs) · [Microsoft 自动重启策略说明](https://learn.microsoft.com/en-us/windows/deployment/update/waas-restart)

## 现场行动与权限边界

负责人当前可保存打开的工作、保持通电，观察系统是否出现明确的重启提示。无需点击立即安装、终止进程或手动重启。如果后续需要确认 Setup 内部子阶段或诊断新失败，请负责人在另行授权的只读取证窗口保全新 Panther、Rollback 与 SetupAPI，或由负责人提权读取对应日志的脱敏摘录。当前 Panther 正文访问拒绝后停止，未触发 UAC。

R6 没有启动、暂停或恢复更新，没有改动服务、驱动、注册表、缓存或数据库。没有改变 R5 的许可和数据保护判断。PR #10 保持 Draft，A-02.1 保持 BLOCKED，等待 ChatGPT 独立复核。
