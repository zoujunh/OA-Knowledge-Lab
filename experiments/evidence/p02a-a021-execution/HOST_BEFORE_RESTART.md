# 重启前脱敏主机证据

固定基线 a242c6bb6dce7ba293b725cac575a69061d9b68c。读取 OS CIM/注册表及更新挂起标志，按 SCM、注册配置、PID/子 PID 和监听归属采样，只记录 data 路径摘要和文件摘要。过程无服务控制或数据库连接。

~~~text
2026-12-09 22:53:47 +08:00
{"Version":"10.0.26200","LastBootUpTime":"2026-12-09T22:05:42.5+08:00"}
{"EditionID":"Enterprise","DisplayVersion":"25H2","CurrentBuild":"26200","UBR":9457}
RebootRequired=False
RebootPending=True
PendingRenameEntries=16
Elevated=False
[{"Name":"MySQL81","State":"Running","StartMode":"Auto","StartName":"NT AUTHORITY\\NetworkService","ProcessId":5468},{"Name":"MySQL84Lab","State":"Stopped","StartMode":"Manual","StartName":"NT AUTHORITY\\NetworkService","ProcessId":0}]

2026-12-09 22:55:30 +08:00
{"name":"MySQL81","state":"Running","startMode":"Auto","startName":"NT AUTHORITY\\NetworkService","scmPid":5468,"registeredBinarySha256":"E9BFB44921FA15CE3EAC76ADF6F098C3DA70FCF1C3CE7DDD947D341913230C9B","configSha256":"2274E2C7D83342B2052D77DBA82EAB30693FD5DC6D4C24E548E4C01791667DFF","configDatadirValueSha256":"992f4321bfd6083e1997ac5693855c799df9e6c6155edf04d81d8d02e9f0446e","processes":[{"ProcessId":5468,"ParentProcessId":1456,"Name":"mysqld.exe"},{"ProcessId":7096,"ParentProcessId":5468,"Name":"mysqld.exe"}],"listeners":[{"LocalAddress":"::","LocalPort":33060,"OwningProcess":7096},{"LocalAddress":"::","LocalPort":3306,"OwningProcess":7096}]}
[SC] QueryServiceConfig2 SUCCESS

SERVICE_NAME: MySQL81
SERVICE_SID_TYPE:  NONE
{"name":"MySQL84Lab","state":"Stopped","startMode":"Manual","startName":"NT AUTHORITY\\NetworkService","scmPid":0,"registeredBinarySha256":"2B9EE196D901F07B78497AA1814D0C5693F579FC0B77748D182C4CCBBB6D6430","configSha256":"95E04FAEDA2B721D30C838658E2CAE07BE269FCA06E6AC05AA6AA8DAE0BBD657","configDatadirValueSha256":"2a8040731516f0ba6b0a574f7b31639440da3ac7648f903a8f4ea28de778cb3f","processes":null,"listeners":[]}
[SC] QueryServiceConfig2 SUCCESS

SERVICE_NAME: MySQL84Lab
SERVICE_SID_TYPE:  NONE
[{"Name":"Domain","Enabled":0},{"Name":"Private","Enabled":0},{"Name":"Public","Enabled":0}]
~~~

对 ActiveStore 启用入站规则的只读分组取得 Local Allow=878、Local Block=15；活动网络分类为 Public，三个入站配置文件仍为 Disabled。按显示名筛选 MySQL 返回 0，规则仍可能由通用端口或程序筛选命中，结果不足以证明 3306/33060 的既有可达性依赖已覆盖。未实施更改。
