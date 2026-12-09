# R2 第三方驱动与升级路径

读注册应用项（仅显示名、版本、发布者）、Win32_SystemDriver、文件版本、PNP/网络绑定、Windows 配置和 Windows 授权状态。仅计数用户 VPN 配置，未获取网络、账户、设备序列号或许可证密钥。

| 项 | 实际产品与使用状态 | 依赖及可恢复性 |
| --- | --- | --- |
| Microsoft Bluetooth PAN / MediaTek | 旧 Microsoft bthpan.inf 10.0.22000.1817，BthPan Running，设备 PnP OK/Problem 0、网络 Disconnected；目标 10.0.26100.8972。实体 MediaTek Bluetooth Adapter 为 oem108.inf/mtkbtfilter.inf 1.3.17.169，BTHUSB 和 MTKBTFilterx64 运行 | PAN 用于蓝牙网络。仅在负责人确认无需蓝牙网络且获批时验证停用单一 PAN 设备是否可恢复，保留实体无线电和其他蓝牙应用。目标驱动由 Windows 提供。 |
| MuMu | 卸载登记版本 6.8.8.0，虚拟显示 20.36.41.498，两内核服务 System/Running，后台进程存在 | 会影响模拟器和远程显示，保留实例数据与配套安装包。16:55 目标 219/10118 成对且已有同类历史。没有厂商对精确驱动/25H2 的兼容承诺。 |
| VirtualBox | 产品 5.2.44，Oracle 5.2.44.139111 的 VBoxNetLwf、VBoxNetAdp6、VBoxUSBMon 已加载，6 项 NDIS 绑定启用 | 网络桥接/Host-Only 与 USB passthrough 会受影响。未见 5.2.44 的 25H2 支持证据，Oracle 7.2 Win11 文档不能转用于 5.2。后续若需处理，先备份来宾、网络及 USB 规则。 |
| VMware | Workstation 17.0.0，VMnet 驱动 14.0.0.5，VMCI 9.8.18.0，NAT/DHCP 进程运行；7 个启用的 VMware bridge binding | 影响 VM NAT、DHCP 和桥接。Broadcom 支持表列 Win11 主机系列，缺此精确补丁与 25H2 的单独验证。保全虚机及虚拟网络后再做单项调整。 |
| VPN / WinPcap | Clash Verge 2.5.10 有服务进程，WireGuard LLC Wintun 0.14 停止，WinPcap 4.1.3 / NPF 4.1.0.2980 已加载。当前用户 Windows 原生 VPN profile 0 | 无证据确认 Clash 在用 Wintun 或发生使用中的隧道。WinPcap 官网明确不再支持。对抓包、代理和网络依赖先识别拥有者与可恢复配置，本次不并行整改。 |
| AMD 核显/芯片组 | 核显 31.0.12024.2005，目标 SetupAPI 有 SUCCESS。GPIO 2.2.0.130、I2C 1.2.0.119、PMF 22.0.2.4、PSP 5.19.0.0 对应服务运行 | 与混合显卡、热/电源、触控与平台启动耦合。保留 OEM 回退包，华硕/AMD 没有对本机精确组合提供本故障的修复承诺。 |

Enterprise 激活实测：EditionID=CompositionEditionID=Enterprise，Client/co_release，21H2 22000.2176，安装语言 0804（zh-CN），SoftwareLicensingProduct LicenseStatus=1，VOLUME_KMSCLIENT / Volume:GVLK。没有读取或保存密钥、KMS 地址或账户。GE25H2 Green，GStatus=2，GatedBlockId=None，受查 Windows Update 策略字段未返回固定版本/WSUS 证据，不能由此推断组织策略不存在。R1 遥测 SourceOsEditionId=Enterprise 与 TargetOsEditionId=Professional 是同次安装的不同字段，不代表已完成版本变更。官方许可管理员及“保留个人文件和应用”实际界面确认待下次获准维护窗口。

[ASUS FA507RM 驱动](https://www.asus.com/ca-en/supportonly/fa507rm/helpdesk_download/) · [AMD OEM 建议](https://www.amd.com/en/support/downloads/drivers.html/processors/ryzen/ryzen-6000-series/amd-ryzen-7-6800h.html) · [MuMu 发行说明](https://www.mumuplayer.com/update/) · [Oracle VirtualBox 支持表](https://docs.oracle.com/en/virtualization/virtualbox/7.2/user/Introduction.html) · [Broadcom Workstation](https://knowledge.broadcom.com/external/article?legacyId=90112) · [Wintun](https://www.wintun.net/) · [WinPcap 支持状态](https://www.winpcap.org/install/)
