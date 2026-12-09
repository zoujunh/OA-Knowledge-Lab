# ENV-06 / ENV-07 实例身份

Get-CimInstance Win32_Service/Win32_Process、sc.exe query、Get-FileHash、Get-AuthenticodeSignature 和 defaults-file 的 [mysqld] 白名单读取。以下记录用盘符替代机器绝对路径。

```text
MySQL81 state=Stopped start=Auto principal=NT AUTHORITY\NetworkService scmpid=0
SERVICE_SID_TYPE:  NONE
registeredBinaryDrive=C ProductVersion=8.1.0.0
MySQL81 defaultsFileDrive=C:\
cfgSHA256=2274E2C7D83342B2052D77DBA82EAB30693FD5DC6D4C24E548E4C01791667DFF
port=3306
bind-address=<unset>
bind_address=<unset>
mysqlx=<unset>
mysqlx_port=<unset>
mysqlx-bind-address=<unset>
innodb_page_size=<unset>
datadir=set mode=C:\
tmpdir=<unset>
log-error=set mode=relative
log-bin=set mode=relative
general_log_file=set mode=relative
slow_query_log_file=set mode=relative
MySQL84Lab state=Stopped start=Manual principal=NT AUTHORITY\NetworkService scmpid=0
SERVICE_SID_TYPE:  NONE
registeredBinaryDrive=D ProductVersion=8.4.13.1
LabBinSHA256=2B9EE196D901F07B78497AA1814D0C5693F579FC0B77748D182C4CCBBB6D6430 Authenticode=Valid
MySQL84Lab defaultsFileDrive=C:\
cfgSHA256=95E04FAEDA2B721D30C838658E2CAE07BE269FCA06E6AC05AA6AA8DAE0BBD657
port=3307
bind-address=<unset>
bind_address=<unset>
mysqlx=<unset>
mysqlx_port=33061
mysqlx-bind-address=<unset>
innodb_page_size=<unset>
datadir=set mode=C:\
tmpdir=<unset>
log-error=set mode=relative
log-bin=set mode=relative
general_log_file=set mode=relative
slow_query_log_file=set mode=relative
auto.cnf MethodInvocationException/UnauthorizedAccessException
```

```text
[{"Name":"MySQL81","State":"Stopped","ProcessId":0,"StartMode":"Auto","ExitCode":0},{"Name":"MySQL84Lab","State":"Stopped","ProcessId":0,"StartMode":"Manual","ExitCode":1077}]
MySQL81 config readable=True
MySQL84Lab config readable=True
```

```text
Matching WP06/MySQL listeners=0
distinct configured datadirs=True
```

两套配置和 datadir 路径不同；log 参数相对，tmp 未指定，实际路径未验证。停止期间没有进程映像、令牌和实际 defaults-file 证据。MySQL81 退出 0、Lab 1077，无已证实停机原因。UUID 未读，数据库连接 0。
