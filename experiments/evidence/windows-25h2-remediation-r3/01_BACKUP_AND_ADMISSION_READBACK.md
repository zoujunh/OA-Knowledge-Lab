# R3 备份与升级准入取证

2026-12-09，Asia/Shanghai。起始会话 Administrator=False。负责人收到备份定位/恢复验证请求后明确回复跳过备份、直接执行。该决策不证明已有备份，也不替代恢复测试。

| 对象 | 本轮观察 | 备份及恢复状态 |
| --- | --- | --- |
| C/D 重要文件 | 逻辑盘只枚举到两块内部 NVMe 的 C、D，没有看到独立备份卷；对少量候选根做浅层目录检查，只找到 OS 恢复目录与未分类目录 | 未确认外部/云副本，未抽样恢复 |
| 正式 OA 与 OA Knowledge Lab | 仅检查 Git 状态和数量。正式 OA 工作树未跟踪 76 项，Lab 桌面 review 工作树未跟踪 12 项。隔离任务工作树在固定基线 | 未确认独立副本，GitHub 不覆盖未提交/未跟踪文件 |
| MySQL81 与 MySQL84Lab | 仅查询 SCM 和监听，未执行数据库操作 | 未获外部配置/数据备份清单和恢复证据 |
| WSL、VM、模拟器 | WSL 登记 1 个发行版；未启动来宾或读取其数据 | 未确认导出、备份或独立恢复 |
| 系统恢复介质与 BitLocker | Windows 有系统与恢复分区，ReAgent.xml 中 InstallState=1，路径字段非空；未启动恢复环境。wbadmin get versions 非管理员 Exit=-2，reagentc /info Exit=5，BitLocker 状态查询权限不足 | 未证明有可启动的独立恢复介质，没有核验恢复材料，也未读取密钥 |

已查 Windows Backup、WindowsBackup ActionCenter、FileHistory 筛选渠道均无匹配。该结果和浅层目录扫描只是可见范围，不能排除其他备份工具或异地副本。未制作本机副本或触碰业务数据。

```text
C: free 162622951424 bytes / NTFS
D: free 323976646656 bytes / NTFS
AC Online; battery 100% at sampling
Enterprise / 21H2 / 22000.2176 / x64 / InstallLanguage 0804
Volume:GVLK / LicenseStatus 1
GE25H2: Green / GStatus 2 / GatedBlockId None
R3 NVMe health page 02h: Samsung C CriticalWarning=0 MediaAndDataIntegrityErrors=0 ErrorLogEntries=0 TempK=326
R3 NVMe health page 02h: WD D CriticalWarning=0 MediaAndDataIntegrityErrors=0 ErrorLogEntries=0 TempK=315
R3 storage/WHEA event filter since R2 18:28:36 through 18:40:49: 0 matching events
```

Get-Disk / Get-PhysicalDisk 两盘 Online/Healthy。只读 API IOCTL_STORAGE_QUERY_PROPERTY / StorageDeviceProtocolSpecificProperty 能返回 NVMe 页；本次 StorageReliabilityCounter 在普通令牌下拒绝。该采样未见相对 R2 新增介质错误；没有执行备份复制或压力测试。Windows 激活状态不证明实际许可证权利，未核验 Enterprise 25H2 目标介质或实际“保留个人文件和应用” UI，未运行 Setup 或正式兼容扫描。留待组织管理员核对。

[Microsoft 升级路径](https://learn.microsoft.com/en-us/windows/deployment/upgrade/windows-upgrade-paths) · [批量授权介质](https://learn.microsoft.com/en-us/microsoft-365/commerce/licenses/download-vl-products) · [25H2 已知问题](https://learn.microsoft.com/en-us/windows/release-health/status-windows-11-25h2)
