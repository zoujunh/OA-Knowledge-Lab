# 重启后宿主原始脱敏结果

来源为 Win32_OperatingSystem、注册表、Get-Process、Get-WinEvent、Win32_PnPEntity、Win32_Service/Process、sc.exe qsidtype、Get-NetTCPConnection、Get-NetFirewallProfile，及软件签名检查。RegisteredImageMatch=false 在原查询中可能由不可见路径转换产生，后续显式回读取证 imageObservable=false，实际镜像匹配状态为 UNKNOWN。前一次未归一化路径的 present=false 由后续归一化及 Get-Item 纠正，文件实际存在。

~~~text
2026-12-09 23:05:20 +08:00
{"Version":"10.0.26200","LastBootUpTime":"2026-12-09T23:02:10.5+08:00"}
{"EditionID":"Enterprise","DisplayVersion":"25H2","CurrentBuild":"26200","UBR":9457}
RebootRequired=False
RebootPending=False
PendingRenameEntries=1
[]
Elevated=False
[{"Name":"MySQL81","State":"Running","StartMode":"Auto","StartName":"NT AUTHORITY\\NetworkService","ProcessId":7652},{"Name":"MySQL84Lab","State":"Stopped","StartMode":"Manual","StartName":"NT AUTHORITY\\NetworkService","ProcessId":0}]

2026-12-09 23:05:54 +08:00
{"sha256":"cc12f1428dbb101ec7c31ea63c22673d8b6a10ac867cc3e5f3ca1d3c8f44061b","systemOwned":true,"updateDirectory":false,"labOrMysql":false,"ext":".0","profile":false,"nameKnownTemporary":false}
{"SystemSetupInProgress":0,"SetupPhase":0,"SetupType":0,"OOBEInProgress":0}
RebootRequired=False
RebootPending=False
[{"Name":"Microsoft-Windows-DistributedCOM, 10010","Count":2},{"Name":"Microsoft-Windows-Eventlog, 22","Count":2},{"Name":"Service Control Manager, 7000","Count":1},{"Name":"Service Control Manager, 7009","Count":1}]
[{"Name":"Bluetooth Device (Personal Area Network)","Status":"OK","ConfigManagerErrorCode":0},{"Name":"MediaTek Bluetooth Adapter","Status":"OK","ConfigManagerErrorCode":0},{"Name":"AMDRyzenMaster Device","Status":"Degraded","ConfigManagerErrorCode":0}]
{"name":"MySQL81","state":"Running","startMode":"Auto","startName":"NT AUTHORITY\\NetworkService","scmPid":7652,"registeredBinarySha256":"E9BFB44921FA15CE3EAC76ADF6F098C3DA70FCF1C3CE7DDD947D341913230C9B","configSha256":"2274E2C7D83342B2052D77DBA82EAB30693FD5DC6D4C24E548E4C01791667DFF","configDatadirValueSha256":"992f4321bfd6083e1997ac5693855c799df9e6c6155edf04d81d8d02e9f0446e","processes":[{"ProcessId":7652,"ParentProcessId":1772,"Name":"mysqld.exe","RegisteredImageMatch":false},{"ProcessId":9112,"ParentProcessId":7652,"Name":"mysqld.exe","RegisteredImageMatch":false}],"listeners":[{"LocalAddress":"::","LocalPort":33060,"OwningProcess":9112},{"LocalAddress":"::","LocalPort":3306,"OwningProcess":9112}]}
[SC] QueryServiceConfig2 SUCCESS

SERVICE_NAME: MySQL81
SERVICE_SID_TYPE:  NONE
{"name":"MySQL84Lab","state":"Stopped","startMode":"Manual","startName":"NT AUTHORITY\\NetworkService","scmPid":0,"registeredBinarySha256":"2B9EE196D901F07B78497AA1814D0C5693F579FC0B77748D182C4CCBBB6D6430","configSha256":"95E04FAEDA2B721D30C838658E2CAE07BE269FCA06E6AC05AA6AA8DAE0BBD657","configDatadirValueSha256":"2a8040731516f0ba6b0a574f7b31639440da3ac7648f903a8f4ea28de778cb3f","processes":null,"listeners":[]}
[SC] QueryServiceConfig2 SUCCESS

SERVICE_NAME: MySQL84Lab
SERVICE_SID_TYPE:  NONE
[{"Name":"Domain","Enabled":0},{"Name":"Private","Enabled":0},{"Name":"Public","Enabled":0}]

{"property":"PendingFileRenameOperations","index":0,"directory":"other","file":"<redacted>","present":false}
{"property":"PendingFileRenameOperations","index":1,"empty":true}
PendingFileRenameOperations2 absent or unreadable
{"id":7000,"time":"2026-12-09T23:02:27.2992781+08:00","mentionsMySQL81":false,"mentionsLab":false}
{"id":7009,"time":"2026-12-09T23:02:27.2982806+08:00","mentionsMySQL81":false,"mentionsLab":false}

{"pendingStringCount":2,"sourceExists":true,"destinationEmpty":true,"filename":"gamingservicesproxy_17.dll.0","fileCompany":"Microsoft Corporation","originalName":"GamingServicesProxy.dll","fileVersion":"10.0.26100.9681 (WinBuild.160101.0800)","signature":"Valid"}
[{"ID":19,"Time":"2026-12-09T22:32:27.554113+08:00","mentions25H2":false},{"ID":43,"Time":"2026-12-09T22:32:27.3584118+08:00","mentions25H2":false},{"ID":19,"Time":"2026-12-09T22:32:27.31159+08:00","mentions25H2":false},{"ID":43,"Time":"2026-12-09T22:32:27.2018297+08:00","mentions25H2":false},{"ID":44,"Time":"2026-12-09T22:31:09.2749031+08:00","mentions25H2":false},{"ID":44,"Time":"2026-12-09T22:31:09.2748999+08:00","mentions25H2":false},{"ID":44,"Time":"2026-12-09T22:31:09.2748977+08:00","mentions25H2":false},{"ID":19,"Time":"2026-12-09T22:31:01.7296799+08:00","mentions25H2":false},{"ID":43,"Time":"2026-12-09T22:31:01.5227326+08:00","mentions25H2":false},{"ID":44,"Time":"2026-12-09T22:30:50.186602+08:00","mentions25H2":false},{"ID":19,"Time":"2026-12-09T22:29:54.4566371+08:00","mentions25H2":false},{"ID":43,"Time":"2026-12-09T22:29:53.2208809+08:00","mentions25H2":false},{"ID":19,"Time":"2026-12-09T22:29:47.1749543+08:00","mentions25H2":false},{"ID":43,"Time":"2026-12-09T22:29:46.2876997+08:00","mentions25H2":false},{"ID":44,"Time":"2026-12-09T22:29:45.7511116+08:00","mentions25H2":false},{"ID":44,"Time":"2026-12-09T22:29:45.7511099+08:00","mentions25H2":false}]

{"pid":7652,"imageObservable":false,"matchesRegistered":null,"imageHash":null}
{"pid":9112,"imageObservable":false,"matchesRegistered":null,"imageHash":null}
~~~
