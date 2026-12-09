# ENV-02 硬件与动态采样

Get-CimInstance Win32_Processor、Win32_ComputerSystem、Win32_LogicalDisk、Win32_OperatingSystem、nvidia-smi、Get-Process。CPU、显存、磁盘空闲为采样值。进程工作集前五约 893/580/396/372/270 MiB，省略无关软件名称。

```text
### CPU
{"Name":"AMD Ryzen 7 6800H with Radeon Graphics         ","NumberOfCores":8,"NumberOfLogicalProcessors":16,"VirtualizationFirmwareEnabled":true,"VMMonitorModeExtensions":true,"SecondLevelAddressTranslationExtensions":true,"LoadPercentage":21}
### HOST
{"TotalPhysicalMemory":16371478528,"HypervisorPresent":false}
### DISK
[{"DeviceID":"C:","FileSystem":"NTFS","Size":487252627456,"FreeSpace":162110570496},{"DeviceID":"D:","FileSystem":"NTFS","Size":1000186310656,"FreeSpace":323976187904}]
```

```text
{"Caption":"Microsoft Windows 11 企业版","OSArchitecture":"64 位","LastBootUpTime":"2026-12-09T16:58:20.5+08:00","TotalVisibleMemorySize":15987772,"FreePhysicalMemory":6092612}
```

```text
NVIDIA GeForce RTX 3060 Laptop GPU, 595.97, 6144 MiB, 5439 MiB, 33 %
| NVIDIA-SMI 595.97                 Driver Version: 595.97         CUDA Version: 13.2     |
```

RAM 约 15.25 GiB，空闲 5.81 GiB；C/D 约 151/302 GiB 空闲。项目、隔离工作树、两套已配置 datadir 均在 C，Lab 二进制在 D。模型盘未登记。未做联合负载测试。
