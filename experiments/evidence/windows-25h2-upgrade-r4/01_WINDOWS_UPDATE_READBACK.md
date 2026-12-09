# R4 Windows Update 元数据及主机读回

2026-12-09，Asia/Shanghai。基线 `f5931113c3df804560c045d6d74b05c868c4e6d5`，PR #10 Draft。筛选仅限 Windows 版本、激活状态、Windows Update 元数据、历史和主机只读状态。没有读许可证密钥、数据库或业务文件，也没有执行下载、安装、重启或任何设备变更。

## 命令与结果

| 命令/接口 | 脱敏实测 |
| --- | --- |
| Microsoft.Update.Session / CreateUpdateSearcher / Search | `ServerSelection=0` 使用本机默认注册服务；ServiceManager 显示 Windows Update 为 DefaultAU=true、Managed=false。Microsoft Update 和 DCat Flighting 存在，未切换服务。 |
| 缓存搜索 | Online=false、CanAutomaticallyUpgradeService=false，查询 `IsInstalled=0 and IsHidden=0 and Type='Software'`，ResultCode=2、软件项 0。 |
| 同一筛选联网搜索 | Online=true、CanAutomaticallyUpgradeService=false，18:57:52.534 至 18:58:02.452，ResultCode=2、软件项 0。无 25H2，也无 26H2 可候选。未创建下载器、接受 EULA 或调用安装。查询允许 WUA 刷新元数据。 |
| WUA QueryHistory | 25H2 Revision 1，16:47:29 的记录标记失败 `0xC1900101`，17:26:01 的记录标记取消 `0x8024000B`。历史日期字段不同于事件最终写入时间。 |
| WindowsUpdateClient / System | 16:48:48 Event 218 与 16:51:45 Event 216 是该更新提交的阶段事件；16:58:54 Event 20 确认历史失败。18:38:45 Event 43 又记录 25H2 开始安装，早于 R4；未观察到对应成功或失败终态，不推断其触发方。 |
| ISystemInformation.RebootRequired / IUpdateInstaller.IsBusy | False / False；SetupHost、SetupPrep、WindowsUpdateBox、SetupPlatform 活动进程数 0；SystemSetupInProgress=0。 |
| 当前运行版本与许可证状态 | Enterprise / 21H2 22000.2176 / x64 / 安装语言 0804。LicenseStatus=1 / Volume:GVLK；JoinedToAD=False。本机激活状态不提供许可权属，也不能推断 Entra/组织订阅。 |
| 更新配置 | 查询的 TargetReleaseVersion、TargetReleaseVersionInfo、ProductVersion、UseWUServer 和 FeatureSource 没有有效值；GE25H2 Green、GStatus=2、GatedBlockId=None。 |
| 现有介质初查与残留 | C/D 根、下载、桌面及 Setup 根的浅检未发现 ISO 或 install.wim/esd/swm；Sources 存在 SetupHost.exe/SetupPlatform.exe，不能当作已核验的企业版安装介质。 |
| PAN 准入前身份 | 同一已知实例哈希校验通过；设备问题码 0。没有重新停用。 |
| 受保护对象 | MySQL81 Running/Automatic；MySQL84Lab Stopped/Manual；只读。正式 OA 工作树未跟踪 76 项，Lab 桌面树未跟踪 12 项，未读取内容。C/D 仍只见两块本地卷，未观察到外置备份卷。 |

R4 检查时旧 Rollback/setupact.log 已不在原路径，R2 的受限副本和 GitHub 历史仍保留。当前 Panther/setupact.log 大小 1,090,050 bytes，最后写入 18:38:31，setuperr.log 最后写入 18:37:59；普通令牌读取返回 Win32 5，未改变权限。此处没有证据可判定 18:38 的背景安装是否曾跨入 OOBE，也没有 R4 新失败尝试可取证。

[Microsoft WUA Search 属性](https://learn.microsoft.com/en-us/windows/win32/wua_sdk/iupdatesearcher-properties) · [Microsoft WU 错误码](https://learn.microsoft.com/en-us/windows/deployment/update/windows-update-error-reference)
