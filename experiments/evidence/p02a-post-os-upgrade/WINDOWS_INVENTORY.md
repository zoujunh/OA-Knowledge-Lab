# ENV-01 Windows 主机

Get-CimInstance Win32_OperatingSystem、CurrentVersion 注册表、Get-HotFix、Get-MpComputerStatus、Confirm-SecureBootUEFI、Get-Tpm、Get-BitLockerVolume 和 Get-WinEvent。注册表 ProductName 是兼容字段，CIM Caption 和 Build 确认 Windows 11 Enterprise。

```text
### WIN
{"ProductName":"Windows 10 Enterprise","EditionID":"Enterprise","DisplayVersion":"21H2","CurrentBuild":"22000","UBR":2176}
### OS
{"Caption":"Microsoft Windows 11 企业版","OSArchitecture":"64 位","LastBootUpTime":"2026-12-09T16:58:20.5+08:00","TotalVisibleMemorySize":15987772,"FreePhysicalMemory":6092612}
### PATCH
[{"HotFixID":"KB5044032","Description":"Update","InstalledOn":"2026-12-09T00:00:00"},{"HotFixID":"KB5011050","Description":"Update","InstalledOn":"2026-12-09T00:00:00"},{"HotFixID":"KB5044023","Description":"Update","InstalledOn":"2026-07-31T00:00:00"},{"HotFixID":"KB5011048","Description":"Update","InstalledOn":"2026-07-31T00:00:00"},{"HotFixID":"KB5014832","Description":"Update","InstalledOn":"2026-07-31T00:00:00"}]
### PENDING
{"CBS":false,"WU":false,"PendingRename":true}
### UPDATE
[{"Name":"BITS","Status":4,"StartType":2},{"Name":"UsoSvc","Status":4,"StartType":2},{"Name":"WinDefend","Status":4,"StartType":2},{"Name":"wuauserv","Status":1,"StartType":3}]
### DEFENDER
{"AntivirusEnabled":true,"RealTimeProtectionEnabled":true,"AntivirusSignatureLastUpdated":"2026-12-09T02:03:31+08:00","AMRunningMode":"Normal"}
SECURE_BOOT 无法设置正确的权限。访问被拒绝。
### TPM
{"TpmPresent":null,"TpmReady":null,"TpmEnabled":null}
```

```text
BITLOCKER 拒绝访问
```

```text
Update events: No events were found that match the specified selection criteria.
TPM CIM: 拒绝访问
{"UEFISecureBootEnabled":1}
```

```text
{"SystemSetupInProgress":0,"SetupPhase":0,"SetupType":0,"Upgrade":null,"SetupSupported":1}
```

服务状态 4=Running，1=Stopped，启动类型 2=Automatic，3=Manual。PendingRename 原因未知，直接验证 UEFI 被拒，注册表指示启用，TPM 和 BitLocker 未证实。
