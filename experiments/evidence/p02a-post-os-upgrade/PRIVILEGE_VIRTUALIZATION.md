# ENV-03 权限与虚拟化

Get-WindowsOptionalFeature 要求提升，CIM 替代查询以 1 表示 Enabled、2 表示 Disabled。非管理员，SCM 状态、配置和服务 DACL 可读，Lab datadir 和身份文件权限不足。

```text
ADMIN False
FEATURE Microsoft-Hyper-V-All 请求的操作需要提升。

### FEATURE-CIM
{"Name":"Microsoft-Hyper-V-All","InstallState":2}
FEATURE VirtualMachinePlatform 请求的操作需要提升。

### FEATURE-CIM
{"Name":"VirtualMachinePlatform","InstallState":1}
FEATURE Microsoft-Windows-Subsystem-Linux 请求的操作需要提升。

### FEATURE-CIM
{"Name":"Microsoft-Windows-Subsystem-Linux","InstallState":1}
FEATURE Containers-DisposableClientVM 请求的操作需要提升。

### FEATURE-CIM
{"Name":"Containers-DisposableClientVM","InstallState":2}
```

```text
SCM MySQL81
readSD rc=0
descriptor accessible=True
SCM MySQL84Lab
readSD rc=0
descriptor accessible=True
```

wsl --version 为 3.0.5.0，内核 6.18.58.1-1，报告主机 10.0.22000.2176。wsl --list --verbose 有一个已停止的 WSL 2 发行版，名称省略；未实际启动。HypervisorPresent=false（采样）。未定位 Docker Desktop；完整 Hyper-V 和 Sandbox 未启用。
