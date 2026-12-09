# R2 NVMe SMART 与 PCIe 证据

使用 Get-PhysicalDisk、Get-StorageReliabilityCounter、Win32_DiskDrive、Get-Disk 与 Get-Partition 核对型号、固件、卷和计数；使用 Get-PnpDeviceProperty 逐层追溯控制器与根端口。使用微软 IOCTL_STORAGE_QUERY_PROPERTY，以 0 访问位打开物理设备，只读 StorageDeviceProtocolSpecificProperty=50 / NVMe Log Page 02h（512 bytes，验证返回类型和长度）。不执行扫描写入、重置、自检压力或固件操作。

| 设备 | 角色和路径 | 固件 | NVMe Critical Warning / Media and Data Integrity / Error Log | 温度 / 历史最高 | 备用 / 阈值 / Percentage Used | Unsafe Shutdowns |
| --- | --- | --- | --- | --- | --- | --- |
| Disk 0 WD_BLACK SN770 1 TB | D:，非系统盘；控制器 02:00.0 15B7:5017 → 根端口 00:01.2 AMD 1022:14B8 | 731030WD | 0 / 0 / 0 | 40°C / 84°C | 100% / 10% / 0% | 114 |
| Disk 1 Samsung MZVL2512HCJQ-00B00 512 GB | C:，Boot + System；控制器 05:00.0 144D:A80A → 根端口 00:02.4 AMD 1022:14BA | GXA7401Q | 0 / 0 / 0 | 55°C / 81°C | 100% / 10% / 9% | 104 |

两盘 Get-PhysicalDisk 为 Healthy / OK。StorageReliabilityCounter 温度 40/55、Wear 0/0；PowerOnHours、Read/WriteErrorsTotal、Read/WriteErrorsUncorrected 未返回，不能作零。NVMe Percentage Used 与 StorageReliabilityCounter 的 Wear 含义及取值路径不同，保留两者。历史最高不是故障瞬时温度；没有上轮前值，Unsafe Shutdowns 累计值不能定位本次。

System/WHEA Logger 12 月 2 日 00:00～12 月 9 日 17:15 +08，ID 17/18/19 分组实测：442 条均为 ID 17，Bus 0 / Device 1 / Function 2，Vendor 1022 / Device 14B8、ErrorSource=4、SecondaryDeviceName 空。最早 12 月 3 日 09:50:30，最后 12 月 9 日 15:26:30。Samsung 路径没有出现在这 442 条中。过滤 disk/stornvme/storahci/storport/iaStor/Ntfs/volmgr 及相关事件编号，只有 12 月 3 日 volmgr 161，未见时间窗内存储重置、I/O 超时或异常断开。目标 EVTX 截止早于部分安装日志，结论仅限采集覆盖。

结论：纠正错误集中于通往 WD 数据盘的 PCIe 链路。当前 SMART 未显示介质故障或 NVMe 报警。固件兼容问题、驱动安装挂起与链路稳定性作为三个不同结论处理。SanDisk HMB 公告的 WD_BLACK SN770 项目针对 2 TB SKU，本机 1 TB 不匹配其列出的受影响型号，不据此刷固件。

[Microsoft NVMe 只读查询](https://learn.microsoft.com/en-us/windows/win32/fileio/working-with-nvme-devices) · [NVMe SMART 字段](https://learn.microsoft.com/windows/win32/api/nvme/ns-nvme-nvme_health_info_log) · [SanDisk 受影响 SKU](https://support-en.sandisk.com/app/answers/detailweb/a_id/51469/~/internal-ssd-critical-firmware-update-available-for-solving-bsod-on-windows-11)
