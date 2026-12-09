# 驱动、设备与固件映射

使用 Win32_ComputerSystem、Win32_BIOS、Win32_PnPSignedDriver、Win32_SystemDriver、pnputil /enum-drivers、Get-NetAdapterBinding 和 INF 内 DriverVer/服务字段。fltmc filters 返回 0x80070005。硬件序列号、完整设备路径、网络名不落盘。

| 设备/组件 | OEM INF 与原始包 | 本机版本、供方和证据 |
| --- | --- | --- |
| ASUS TUF Gaming A15 FA507RM | BIOS FA507RM.315 | AMI。SMBIOS 日期 2022-11-30，ASUS 下载页 315 发布 2023-04-14；比较版本号，公开页未见针对该回滚的更高版本。 |
| MuMu Virtual Display Adapter | 旧 oem55.inf，目标 oem92.inf，mumuidddriver.inf | MuMu 20.36.41.498；旧系统签名 true，INF 列 WUDFRd/MuMuIddDriver.dll。MuMuNxSup、MuMuVMMDrv 当前 System/Running。 |
| AMD Radeon 核显 | oem17.inf / u0383113.inf | AMD 31.0.12024.2005，amdwddmg；目标 SetupAPI 有 SUCCESS 段。 |
| NVIDIA RTX 3060 Laptop | oem96.inf / nvami.inf | NVIDIA 32.0.15.9597（595.97），nvlddmkm；未见升级窗口具体失败。 |
| AMD 芯片组 | oem63/64/65/67/68/69.inf | AMD GPIO 2.2.0.130、I2C 1.2.0.119、SMBus 5.12.0.38、Micro PEP 1.0.35.0、PMF 22.0.2.4、PPM 8.0.0.13。另盘到 oem23.inf Crash Defender 22.20.0.2 和 oem39.inf RyzenMaster 1.9.0.0。 |
| NVMe 与 PCIe 根端口 | stornvme.inf / pci.inf | Microsoft 10.0.22000.2124 / 10.0.22000.1641。WHEA 17 关联 PCIe 端口与下游 NVMe，未证实存储介质或驱动损坏。 |
| VirtualBox Host-Only / Bridged | oem16.inf / vboxnetadp6.inf；oem34.inf / vboxnetlwf.inf（目标 oem56） | Oracle 5.2.44.0。CIM Host-Only IsSigned=false，目标网络过滤器日志显示 Oracle 签名；两个对象分开。VBoxNetLwf、VBoxUSBMon 当前运行，存在 NDIS 绑定。 |
| VMware Host-Only 与 NAT | oem78.inf / netadapter.inf，目标 VMnet1 段 alias oem17.inf | VMware 14.0.0.5，VMnet1/8；VMnetBridge / VMnetuserif 当前运行。另 oem79.inf / vmci.inf 9.8.18.0。别用跨系统 oem 编号推断设备一致性。 |
| MediaTek Wi-Fi / Realtek GbE | oem107.inf / mtkwl6ex.inf；oem32.inf | MediaTek MT7921 3.0.1.1338 / Realtek 1168.11.1206.2022。未见窗口内具体失败段。 |
| VPN/网络捕获 | wintun.sys、npf.sys | Wintun 停止，NPF 自动/运行，当前未验证安装包精确版本或 VPN 会话，未见因果。 |
| Xbox 存储/设备 | Xvdd oem50.inf；另两个 Xbox INF 名见事件 | Xbox Xvdd 10.0.22030.1。现有 USB/Xbox INF 错误在回滚后，和 Xvdd 不是同一包。 |
