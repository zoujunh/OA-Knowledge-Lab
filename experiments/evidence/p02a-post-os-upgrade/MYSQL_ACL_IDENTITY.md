# ENV-09 服务主体和 ACL

sc qsidtype 两者均 NONE，sc showsid 能算出不同 SID，不代表实际生效。两服务的 Windows 登录主体均为 NetworkService，且无活动进程供令牌核验。Get-Acl 与 Lab auto.cnf 只读结果如下。

```text
config ACL protected=False ACE=4
ACE identity=NT AUTHORITY\NETWORK SERVICE rights=FullControl inherited=True type=Allow
ACE identity=NT AUTHORITY\SYSTEM rights=FullControl inherited=True type=Allow
ACE identity=BUILTIN\Administrators rights=FullControl inherited=True type=Allow
ACE identity=BUILTIN\Users rights=ReadAndExecute, Synchronize inherited=True type=Allow
config-parent ACL protected=False ACE=6
ACE identity=NT AUTHORITY\NETWORK SERVICE rights=FullControl inherited=False type=Allow
ACE identity=NT AUTHORITY\SYSTEM rights=FullControl inherited=True type=Allow
ACE identity=BUILTIN\Administrators rights=FullControl inherited=True type=Allow
ACE identity=<custom-principal> rights=268435456 inherited=True type=Allow
ACE identity=BUILTIN\Users rights=ReadAndExecute, Synchronize inherited=True type=Allow
ACE identity=BUILTIN\Users rights=Write inherited=True type=Allow
data ACL UnauthorizedAccessException
auto.cnf MethodInvocationException/UnauthorizedAccessException
```

配置父目录有 Users 写 ACE，实际覆盖权限未证实；datadir ACL 与 UUID 拒绝，log/tmp 有效路径不明。无实际跨实例访问、无业务或凭据读取。

[Microsoft 服务 SID](https://learn.microsoft.com/en-us/windows/desktop/api/winsvc/ns-winsvc-service_sid_info)
