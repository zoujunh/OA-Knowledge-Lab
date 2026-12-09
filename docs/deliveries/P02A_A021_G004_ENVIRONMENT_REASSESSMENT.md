# A-02.1 G0-04｜Windows 宿主环境复核

[Codex Plus/宿主只读取证] [P02a / A-02.1 G0-04] [61698917415d1269eec51ab3bc8c80adc003d515]

**BLOCKED。** 2026-12-09 20:56:06（北京时间），本机仍运行 Windows 11 Enterprise 21H2，完整版本 10.0.22000.2176。发现 SetupHost、WindowsUpdateBox、wuauclt 与 MoUsoCoreWorker 在场，且当前启动会话有新的 Windows Update 事件。部署终态未证实，触发本轮停止条件。以下只记录已取得证据；双实例当前状态及其隔离关系仍 UNKNOWN。

| 项目 | 状态 | 本次证据 |
| --- | --- | --- |
| Edition、DisplayVersion、Build | PASS | 注册表 Enterprise、21H2、22000 + UBR 2176，CIM 版本 10.0.22000。PASS 表示识别成功；宿主支持门禁见矩阵。 |
| 系统语言与架构 | PASS | Win32_OperatingSystem.OSLanguage=2052（zh-CN），OSArchitecture=64 位，BuildLabEx 标识 amd64。 |
| 激活渠道与激活状态 | NOT RUN | 触发停止条件后未查询 SoftwareLicensingProduct。 |
| Setup 与更新 | BLOCKED | 四个相关进程在场。所取 System 事件含 19:18:12 的 ID 43，以及 19:57:50–55 的 ID 44。采样只取事件时间和 ID，具体更新任务、处理子阶段和终态 UNKNOWN。 |
| 待重启 | UNKNOWN | WU RebootRequired 与 CBS RebootPending 键未见，Setup 四个标志为 0；PendingFileRenameOperations 存在。该组合不足以确认功能更新是否待重启或宿主稳定。 |
| 系统稳定性 | BLOCKED | 最近启动 18:48:03.500。本次只有更新事件子集。Kernel-Power、WHEA、BugCheck、存储异常事件的专项检查 NOT RUN。 |
| 磁盘余量和卷状态 | NOT RUN | 停止后未采集。 |
| BitLocker 和 WinRE | NOT RUN | 停止后未采集。 |

21H2 Enterprise 已于 2024-10-08 结束更新。当前版本偏差保留在准入矩阵，Ollama STOP 保留。历史 25H2 故障、较早的 MySQL 状态都没有作为本轮动态证据。[Microsoft 生命周期](https://learn.microsoft.com/en-us/lifecycle/announcements/windows-11-21h2-end-of-updates-enterprise-education) · [Windows Update 日志](https://learn.microsoft.com/en-us/windows/deployment/update/windows-update-logs)

## GitHub 与受保护范围

用户指定的执行分支与 PR #10 HEAD 一致，自固定 PR #9 HEAD 派生。桌面检出为另一审查分支，落后两笔，存在 1 个修改、11 个未跟踪文件。本次使用从远端固定 HEAD 建立的独立干净工作树。PR #9、#10、#12 的入场状态均为 Draft/Open，未合并。WP-06 V0.4 §8.1–8.6/§14、WP-07 V0.3-R2 §5.2/§5.4/§8.1/附录 A、WP-02 V0.2 R1 §6、L-025、执行任务书和九份迁移的 GitHub Blob 与本地固定对象在证据中逐项登记。节点校验器静态通过，真实迁移 0/9。

本轮实测范围是宿主版本和更新状态的最小只读采样。没有发起更新搜索、重启或系统变更。MySQL 服务控制、数据库连接、SQL、模型操作和构建均为 0。静态校验退出码为 0，数据库或应用运行验收 NOT RUN。

宿主出现明确更新终态并稳定后，先重新复核版本、活动进程、重启标志、稳定性事件、磁盘/卷、激活、BitLocker/WinRE，再采集双实例和有效防火墙策略。G0-04 及独立复审通过前维持当前阶段。

[宿主命令及脱敏结果](../../experiments/evidence/p02a-a021-g004/01_WINDOWS_STOP_EVIDENCE.md) · [GitHub 与冻结输入](../../experiments/evidence/p02a-a021-g004/02_GITHUB_BASELINE.md) · [SHA-256 清单](../../experiments/evidence/p02a-a021-g004/SHA256SUMS.txt) · [实例身份报告](P02A_A021_MYSQL_INSTANCE_IDENTITY_REPORT.md) · [门禁矩阵](../reviews/P02A_A021_HOST_ISOLATION_GATE_MATRIX.md)
