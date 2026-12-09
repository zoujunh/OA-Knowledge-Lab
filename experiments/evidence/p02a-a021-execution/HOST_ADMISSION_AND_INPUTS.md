# 本轮宿主与前置证据

~~~text
2026-12-09 23:17:33 +08:00
{"Version":"10.0.26200","LastBootUpTime":"2026-12-09T23:02:10.5+08:00"}
{"edition":"Enterprise","display":"25H2","build":"26200.9457","CBS":false,"CBSInProgress":false,"WU":false,"setup":0,"phase":0,"oobe":0,"setupType":0}
[{"ProcessName":"TiWorker","Id":28980}]
{"wuaBusy":false,"wuaReboot":false}
{"nonEmpty":1,"pairCount":2,"emptyDestination":true,"secondListItems":0}
{"directory":"Windows\\System32","name":"gamingservicesproxy_17.dll.0","company":"Microsoft Corporation","original":"GamingServicesProxy.dll","signature":"Valid","sha256":"780D8ED1E659C7745BAF3C857BDA8655F9D8C44614D0C7C52C36A2A994A927C9"}
[{"LocalAddress":"::","LocalPort":33060,"OwningProcess":9112},{"LocalAddress":"::","LocalPort":3306,"OwningProcess":9112}]

{"pid":28980,"cpuReadable":false,"cpuDelta":null}
{"LastWriteTime":"2026-12-09T23:17:29.4926177+08:00","Length":1597862}
{"hasFinalize":0,"hasRestartRequired":0,"hasFail":0,"lastClock":"2026-12-09 23:17:29"}
[{"Name":"MySQL81","State":"Running","StartName":"NT AUTHORITY\\NetworkService","StartMode":"Auto","ProcessId":7652},{"Name":"MySQL84Lab","State":"Stopped","StartName":"NT AUTHORITY\\NetworkService","StartMode":"Manual","ProcessId":0}]

{"key":"port","declarations":2,"values":["port=3307","port=3307"]}
{"key":"bind-address","declarations":0,"values":null}
{"key":"mysqlx-port","declarations":1,"values":"mysqlx_port=33061"}
{"key":"mysqlx","declarations":0,"values":null}
{"key":"datadir","declarations":1,"values":null}
{"key":"log-error","declarations":1,"values":null}
{"key":"tmpdir","declarations":0,"values":null}
{"key":"innodb-page-size","declarations":0,"values":null}
{"key":"innodb-data-home-dir","declarations":0,"values":null}
{"key":"innodb-data-file-path","declarations":0,"values":null}
{"key":"named-pipe","declarations":0,"values":null}
{"key":"shared-memory","declarations":0,"values":null}
{"key":"require-secure-transport","declarations":0,"values":null}
{"Name":"Public","Count":1}
[{"Name":"Domain","Enabled":0,"DefaultInboundAction":4,"DefaultOutboundAction":2,"AllowLocalFirewallRules":1},{"Name":"Private","Enabled":0,"DefaultInboundAction":4,"DefaultOutboundAction":2,"AllowLocalFirewallRules":1},{"Name":"Public","Enabled":0,"DefaultInboundAction":4,"DefaultOutboundAction":2,"AllowLocalFirewallRules":1}]
[{"Name":"Local, Allow","Count":878},{"Name":"Local, Block","Count":15}]
2026-12-09 23:19:08, Info                  CBS    Session: 31295472_2714589928 finalized. Reboot required: no [HRESULT = 0x00000000 - S_OK]

{"name":"MySQL Server 8.4","version":"8.4.1301","publisher":"Oracle Corporation","windowsInstaller":1,"cachedMsiAccessible":true,"cachedMsiSha256":"D226C769FBC9E2FDB3DA05ECDA1409C6E44B58A3404E01EF2F524EEFF2DB627C"}
~~~

核对 L-016 已接受 WP-06 V0.4 当前 Blob。PR #12 已取得独立复审及负责人验收，链接见执行记录。受控主机采样不修改 Windows Update 或 Gaming Services。
