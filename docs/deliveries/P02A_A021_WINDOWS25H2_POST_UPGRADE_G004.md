# A-02.1｜Windows 25H2 升级后环境复核

[Codex Plus/宿主只读取证] [P02a / A-02.1 G0-04] [b14e5ec74eb76d28916f28196a012dd9e0afd01b]

2026-12-09，北京时间。**Windows 25H2 已确认运行。G0-04 的仓库与冻结输入核对 PASS，升级后宿主准入及 A-02.1 继续 BLOCKED。** 这次以新系统实测替代上一轮宿主停止状态，保留上一轮报告及证据。

| 检查 | 状态 | 判定 |
| --- | --- | --- |
| 真实 Windows 版本和更新终态 | PASS | EditionID/CompositionEditionID=Enterprise，DisplayVersion=25H2，Build=26200.9457，x64，安装语言 0804（zh-CN）。当前启动时间 22:05:42。WUA 历史记录 22:09:25 成功、HRESULT 0x00000000、Revision 1；System Event 19 于 22:09:30 记录 25H2 成功。 |
| Windows 安装活动 | PASS（采样） | SystemSetupInProgress/SetupPhase/OOBEInProgress 均 0；未见所查 Setup 进程，WUA IsBusy=False。 |
| 待重启与更新稳定性 | BLOCKED | WUA RebootRequired=False、WU 专用标志缺失，但 CBS RebootPending=True 在 22:30 和 22:33 均存在，PendingFileRenameOperations 15 项。不能判定干净重启状态；不把这些文件操作直接归因于 25H2。功能暂停状态仍为 1，记录到期北京时间 2027-01-13 22:29:53。未发起更新扫描。 |
| SetupDiag / Panther | UNKNOWN | 活跃系统所查 XML 和注册表键未找到；Windows.old 所查对应 XML 未找到。Panther 文件元数据可见，正文拒绝访问；未运行 SetupDiag。 |
| Bluetooth PAN / MediaTek | PASS（设备枚举） | PAN 同一 R3 实例，OK、问题码 0、bthpan.inf 10.0.26100.8972。MediaTek 蓝牙 OK、问题码 0、oem13.inf 1.3.17.169。所取新 Kernel-PnP 411/442 记录不匹配这两设备；蓝牙音频和输入回归 NOT RUN。 |
| 设备与稳定性 | UNKNOWN | 254 个在场设备中 1 个非 OK，即 AMDRyzenMaster Device 为 Degraded，CM_PROB_NONE。AMD、NVIDIA 显示驱动均报告签名。自本次启动至采样时所检 System 窗口未见 WHEA、BugCheck 或 Critical Kernel-Power 命中；短窗口不足以证明长期稳定。C、D 逻辑卷报告 Healthy/OK。 |
| GitHub 和工作区 | PASS（范围核验） | 当前 PR #10 远端基线是旧交付的后继，PR #9 是其祖先。PR #9/#10/#12 入场均 Draft/Open。正式 OA 与 Lab 桌面树存在本地改动，均只读；交付使用独立干净工作树。WP-02/06/07 及七份冻结 Blob 核对一致，九份迁移静态检查退出 0，真实迁移 0/9。 |
| MySQL 和工具链 | BLOCKED | MySQL81 主机侧进程和生产端口可核对；MySQL84Lab 隔离门禁未通过。JDK 与独立 Maven 版本实测可用，当前默认 JAVA_HOME 无效。 |

后续首先由负责人决定待重启处理窗口，再重新采集 CBS/Setup/设备状态。MySQL84Lab 继续保持停止，直到 WP-06 主体、ACL、绑定及防火墙证据具备，随后另按授权执行实例身份验收。本轮未更改 Windows、驱动、账户、ACL、防火墙或系统环境变量，未控制 MySQL 服务、连接数据库或执行 SQL。

[MySQL 双实例报告](P02A_A021_MYSQL_DUAL_INSTANCE_POST_25H2.md) · [工具链报告](P02A_A021_TOOLCHAIN_POST_25H2.md) · [G0-04 门禁矩阵](../reviews/P02A_A021_G004_POST_25H2_GATE_MATRIX.md) · [脱敏证据](../../experiments/evidence/p02a-a021-g004-post-25h2/01_POST_UPGRADE_READBACK.md) · [Microsoft SetupDiag](https://learn.microsoft.com/en-us/windows/deployment/upgrade/setupdiag)
