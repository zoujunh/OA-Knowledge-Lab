# A-02.1 主机核验脱敏输出

采集日期 2026-12-08（Asia/Shanghai）。PID 为当次观测值。绝对路径、主机标识及用户目录以占位符替换。以下 PowerShell 为只读采集命令摘要。

```powershell
Get-CimInstance Win32_OperatingSystem | Select-Object Caption,Version,BuildNumber
Get-CimInstance Win32_Service -Filter "Name='MySQL81' OR Name='MySQL84Lab'"
Get-CimInstance Win32_Process -Filter "Name='mysqld.exe'"
Get-NetTCPConnection -State Listen | Where-Object LocalPort -in 3306,33060,3307,33061
Get-NetConnectionProfile
Get-NetFirewallProfile -PolicyStore ActiveStore
Get-NetFirewallRule -PolicyStore ActiveStore -Direction Inbound -Enabled True
Get-FileHash -Algorithm SHA256 -LiteralPath <LAB_BIN>,<LAB_CONFIG>
Get-AuthenticodeSignature -LiteralPath <LAB_BIN>
```

```text
Windows=Windows 11 Enterprise; Version=10.0.22000; Build=22000
SCM MySQL81    Running Auto   NetworkService  PID=6184  image=<MYSQL81_BIN> defaults-file=<MYSQL81_CONFIG>
SCM MySQL84Lab Running Manual NetworkService  PID=27828 image=<LAB_BIN>     defaults-file=<LAB_CONFIG>
CIM child PID=7336 parent=6184; PID=8784 parent=27828
Child actual ExecutablePath / CommandLine=unavailable for this principal
LISTEN :: 3306  PID=7336
LISTEN :: 33060 PID=7336
LISTEN :: 3307  PID=8784
LISTEN :: 33061 PID=8784
Lab binary and Lab configuration exist; neither is a reparse point
Lab registered image ProductVersion=8.4.13.1; Authenticode=Valid; signer present=True
Lab binary SHA256=2B9EE196D901F07B78497AA1814D0C5693F579FC0B77748D182C4CCBBB6D6430
Lab config SHA256=95E04FAEDA2B721D30C838658E2CAE07BE269FCA06E6AC05AA6AA8DAE0BBD657
Lab ini [client] port=3307; [mysqld] port=3307; mysqlx_port=33061
Lab ini [mysqld] bind-address=mysqlx=tmpdir=<unspecified individually>
Configured datadirs=<MYSQL81_DATA>,<LAB_DATA> (distinct configured paths)
Log file entries are relative; effective resolved log and tmp paths unverified
Lab config open for write access only (no bytes written)=access denied
Lab auto.cnf read=UnauthorizedAccessException
Present connection categories=Public
ActiveStore Domain  Enabled=False DefaultInbound=Block AllowInboundRules=True
ActiveStore Private Enabled=False DefaultInbound=Block AllowInboundRules=True
ActiveStore Public  Enabled=False DefaultInbound=Block AllowInboundRules=True
Enabled inbound rules observed=879; DisplayName filter mysql|3307|33061 returned none
Result=BLOCKED; no SQL session opened and no service or firewall changes applied
```

SCM 映像及启动参数是登记信息。实时子进程映像和参数因访问限制不可用。防火墙规则抽取使用名称筛选，三个有效配置文件均为禁用，因此不能将规则或默认动作当成已实施的网络隔离。已复查 Lab 两个监听结果一致。
