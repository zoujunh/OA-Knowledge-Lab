# R2 管理员保全与目标事件

2026-12-09 Asia/Shanghai。起始 Administrator=False，目标 System.evtx 文件句柄 UnauthorizedAccessException。负责人批准一次标准 UAC，18:25:53 确认可用的提升令牌。仅在新建的本机取证目录设置受限 DACL（当前用户、SYSTEM、Administrators）；源文件及源 ACL 保持。保全 Panther、UnattendGC、Rollback、SetupAPI、MoSetup 和相关目标 EVTX。41 份副本、606,980,132 bytes，逐项以 Get-FileHash SHA-256 核对，41 份匹配。自动 SetupDiag XML 未找到。文件及总清单仅留本机。下表为关键副本字段。

```text
MoSetup\BlueBox.log 35958 66F0968E4BD45B665455404B796B5951CDE71B5BE72BC2B3F44AE443E1265EA6 Match=True
OldOS-SetupAPI\setupapi.dev.log 31106 3FF1907A2D92E867D4345E6DF2B23E1FC7FDC54FA540772191A5E69A2D818490 Match=True
Panther\setupact.log 570760821 E3A5937E088E06A4E1FB6E689DB584BC7F36C914491B9972B7DEDEDB68252A01 Match=True
Panther\setuperr.log 13196 6B4495C86C8BC62A06B8CE920194DA658987BE3011FAB2286983B8A0B17DE696 Match=True
Panther\UnattendGC\setupact.log 6501 554291D0E4A8E5D38DF29FEAB763F3AF48ADD496466E6FC92CBF263745E730BF Match=True
Panther\UnattendGC\setuperr.log 0 E3B0C44298FC1C149AFBF4C8996FB92427AE41E4649B934CA495991B7852B855 Match=True
Rollback\evtlogs\Application.evtx 1118208 EA8516270BE66840CC4B24D7D0F7F4B4873DFF90853DA2057A5921C1F6002D09 Match=True
Rollback\evtlogs\System.evtx 1118208 08BF2AFC17C41D48176C7BA81AA61AE83FF5F15E5D7024F7CA6AA8EAD9827041 Match=True
Rollback\setupact.log 6416179 D65ECCD17A36D3C95C7D3C1A7C84762125174AECCC1A0A64E2DAFA5A948A742B Match=True
Rollback\setupapi\setupapi.dev.log 273702 C7E7D48FAAD6DC4228FA787BB089DF1CF9089F87CD5F304CF28768CF48530546 Match=True
Rollback\setupapi\setupapi.offline.log 4149038 18499C3946774D711C19688B03B5B5786C4668CE72F11E29FF7625C8F66C61A6 Match=True
Rollback\setupapi\setupapi.upgrade.log 4461909 6D1A36FC3DFD3A52EAFAA062DAD48B4400A588F56BCF03C3664ECD7D1AEC9309 Match=True
Rollback\setuperr.log 1979 1CA409EB3C4D99C1753D87486F44C17D2C42EEF04BF93E5D0926003DFE1D83DA Match=True
```

从副本执行 Get-WinEvent -Path / FilterXPath，范围 08:54:00Z ≤ t < 08:57:00Z。System 263（最后 16:55:19.603），Application 21（最后 16:55:13.467），Kernel-PnP Configuration 121，Kernel-PnP Device Management 1，DeviceSetupManager Admin 1。CodeIntegrity/Kernel-Boot/WHEA Operational 可读，但该窗口为 0。WerKernel、Kernel-WHEA Errors、Driver Watchdog、HardwareEvents、DeviceSetupManager Operational、Setup 副本查询无匹配记录。各日志末尾不同；该窗口没有捕获 bugcheck 1001、Kernel-Power 41 或明确存储超时/重置，不能据此排除。

| 2026-12-09 +08 | 来源 | 最小证据 |
| --- | --- | --- |
| 16:54:14.471 | 目标 DeviceSetupManager 109 | 记录存在，未发现关联 PAN 的直接错误字段 |
| 16:54:46.932 | 目标 User32 1074 | winlogon.exe，0x80020003。先前的计划重启 |
| 16:55:03.563 / .564 | 目标 DriverFrameworks-UserMode 10118 / Kernel-PnP 219 | 相邻 1 ms，ROOT DISPLAY → WUDFRd，Status=3221226341。16:53:13 也有同一组合 |
| 16:55:07.812 | 目标 System BTHUSB 18 | 蓝牙 USB 层事件，未记录 PAN 驱动故障结论 |
| 16:55:07.962 | 目标 Kernel-PnP Configuration 430 | BTH/MS_BTHPAN 设备需要进一步安装；省略完整实例标识 |
| 16:55:13～15 | 目标 SCM、Application/WER | 两项媒体应用服务启动超时，AppStoreService 7023 / 1064；VMware 服务有记录。无日志将这些服务故障接到 PAN 的设备重启 |
| 16:55:19.559 / 16:55:27.394 | Rollback/setupapi/setupapi.dev.log 1911～1968 | Microsoft bthpan.inf 的同一 PAN 安装段进入 Restarting Devices，缺少该段终态 |
| 16:56:28 | Rollback/setupact.log 1、10～18 | OOBEBoot,Start、phase 4 / op 33；进入回滚 |

已比较 R1 的回滚后 ROOT DISPLAY 219。目标系统也出现此事件，且与 UMDF 10118 配对。Microsoft 文档将这一组合列为可能的启动时序与重试现象，现场不能据此认定 MuMu 导致升级回滚。 [Microsoft 219/10118](https://learn.microsoft.com/en-us/troubleshoot/windows-client/setup-upgrade-and-drivers/event-id-219-when-device-plugged-in-windows-system)
