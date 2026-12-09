# Windows 只读停止判据｜脱敏证据

[Codex Plus/宿主只读取证] [P02a / A-02.1 G0-04] [61698917415d1269eec51ab3bc8c80adc003d515]

执行命令按实际查询顺序列出，省略仅负责 JSON 格式化的管道。

~~~powershell
Get-Date -Format 'yyyy-MM-dd HH:mm:ss zzz'
Get-ItemProperty 'HKLM:\SOFTWARE\Microsoft\Windows NT\CurrentVersion' |
  Select-Object EditionID,DisplayVersion,CurrentBuild,UBR,BuildLabEx
Get-CimInstance Win32_OperatingSystem |
  Select-Object Version,OSArchitecture,OSLanguage,LastBootUpTime
Get-Process -Name SetupHost,SetupPlatform,SetupPrep,WindowsUpdateBox,wuauclt,MoUsoCoreWorker -ErrorAction SilentlyContinue |
  Select-Object Name,Id,CPU
Get-ItemProperty 'HKLM:\SYSTEM\Setup' |
  Select-Object SystemSetupInProgress,SetupPhase,SetupType,OOBEInProgress
Test-Path -LiteralPath 'HKLM:\SOFTWARE\Microsoft\Windows\CurrentVersion\WindowsUpdate\Auto Update\RebootRequired'
Test-Path -LiteralPath 'HKLM:\SOFTWARE\Microsoft\Windows\CurrentVersion\Component Based Servicing\RebootPending'
[bool](Get-ItemProperty -LiteralPath 'HKLM:\SYSTEM\CurrentControlSet\Control\Session Manager' -Name PendingFileRenameOperations -ErrorAction SilentlyContinue).PendingFileRenameOperations
Get-WinEvent -FilterHashtable @{LogName='System';ProviderName='Microsoft-Windows-WindowsUpdateClient';Id=19,20,21,43,44;StartTime=(Get-Date).AddHours(-12)} -MaxEvents 12 -ErrorAction SilentlyContinue |
  Select-Object Id,TimeCreated
~~~

结果只含筛选字段，无事件消息、注册表重命名列表或机器身份。命令批次退出码为 0。

~~~text
2026-12-09 20:56:06 +08:00
{"EditionID":"Enterprise","DisplayVersion":"21H2","CurrentBuild":"22000","UBR":2176,"BuildLabEx":"22000.1.amd64fre.co_release.210604-1628"}
{"Version":"10.0.22000","OSArchitecture":"64 位","OSLanguage":2052,"LastBootUpTime":"2026-12-09T18:48:03.5+08:00"}
[{"Name":"MoUsoCoreWorker","Id":22964,"CPU":null},{"Name":"SetupHost","Id":10248,"CPU":null},{"Name":"WindowsUpdateBox","Id":20696,"CPU":null},{"Name":"wuauclt","Id":5804,"CPU":null}]
{"SystemSetupInProgress":0,"SetupPhase":0,"SetupType":0,"OOBEInProgress":0}
RebootRequired=False
RebootPending=False
PendingFileRenameOperations=True
[{"Id":44,"TimeCreated":"2026-12-09T19:57:55.6401263+08:00"},{"Id":44,"TimeCreated":"2026-12-09T19:57:50.5981209+08:00"},{"Id":44,"TimeCreated":"2026-12-09T19:57:50.598118+08:00"},{"Id":43,"TimeCreated":"2026-12-09T19:18:12.9507824+08:00"},{"Id":43,"TimeCreated":"2026-12-09T18:38:45.3269301+08:00"},{"Id":19,"TimeCreated":"2026-12-09T18:18:03.6520876+08:00"},{"Id":43,"TimeCreated":"2026-12-09T18:18:01.5316443+08:00"},{"Id":44,"TimeCreated":"2026-12-09T18:17:08.305216+08:00"},{"Id":44,"TimeCreated":"2026-12-09T18:17:08.3052144+08:00"},{"Id":44,"TimeCreated":"2026-12-09T18:17:05.8777776+08:00"},{"Id":19,"TimeCreated":"2026-12-09T18:15:02.1822446+08:00"},{"Id":43,"TimeCreated":"2026-12-09T18:14:53.8940631+08:00"}]
~~~

此次进程 CPU 字段为 null，不能由此推断其占用为零，也不能定位功能更新子阶段。两个特定重启标记未见，通用文件重命名标志存在。20:56 采样结束后停止其余宿主采集。
