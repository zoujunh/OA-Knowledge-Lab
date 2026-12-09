# R3 单一 PAN 停用、常规重启与恢复

负责人明确授权本次可逆测试。实际 PnP 当前存在一个 Microsoft Bluetooth Device (Personal Area Network)，硬件族 BTH/MS_BTHPAN，签名 Microsoft，bthpan.inf / 10.0.22000.1817。下列 SHA-256 是实际实例标识的 UTF-8 哈希，真实实例标识与恢复映射仅留在经权限收敛的本机记录。测试前核对本地活动 Console、Wi-Fi 接口 5 默认路由，PAN 接口 19 Disconnected。只对该经过完整身份比对的实例调用 PnPUtil /disable-device 和 /enable-device。

两次初始联网探针没有通过脚本保护条件，停在操作前，未调用停用。正常会话验证可用的替代探针为绑定 Wi-Fi IPv4 的 TCP 443 和 GitHub HTTPS HEAD。实际成功周期在普通会话另行核对两个探针结果。以下为 Cycle 日志和重启后读回的脱敏选段。

```text
LastBoot=2026-12-09T18:48:03.5000000+08:00
PreBoot=2026-12-09T18:04:18.5000000+08:00
{"At":"2026-12-09T18:46:01.5177794+08:00","Phase":"before","Data":{"WiFi":"Up","DefaultIf":[5],"Radio":"OK","RadioCount":1,"Wire":"Disconnected","Problem":0}}
{"At":"2026-12-09T18:46:01.6611155+08:00","Phase":"disable","Data":{"Exit":0}}
{"At":"2026-12-09T18:46:03.0319181+08:00","Phase":"disabled","Data":{"WiFi":"Up","DefaultIf":[5],"Radio":"OK","RadioCount":1,"Wire":"Disconnected","Problem":22}}
{"At":"2026-12-09T18:46:03.0394164+08:00","Phase":"manual-window","Data":{"Ends":"2026-12-09T18:49:03.0382606+08:00"}}
{"At":"2026-12-09T18:47:08.4114579+08:00","Phase":"restart","Data":"Approved regular restart issued with PAN disabled"}
{"At":"2026-12-09T18:47:08.4402708+08:00","Phase":"finished","Data":{"RestartRequested":true}}
PAN pnp=Error problem=22 sha=a8fa57cb6605cebf268764c12dfe4a3319a50f10ad5a3cbdacece2214932dc07
WiFi=Up
Wire=Disconnected
Radio=OK
Wi-Fi IPv4-bound TCP 443=True, HTTPS HEAD=200 while PAN disabled, before reboot
{"At":"2026-12-09T18:51:14.0247379+08:00","InstanceSHA256":"a8fa57cb6605cebf268764c12dfe4a3319a50f10ad5a3cbdacece2214932dc07","WiFi":"Up","Exit":0,"DriverVersion":"10.0.22000.1817","After":0,"PhysicalBluetooth":"OK","Wired":"Disconnected","Inf":"bthpan.inf","Before":22}
[{"Name":"MySQL81","State":"Running","StartMode":"Auto"},{"Name":"MySQL84Lab","State":"Stopped","StartMode":"Manual"}]
33060 loopback=False
3306 loopback=False
{"EditionID":"Enterprise","DisplayVersion":"21H2","CurrentBuild":"22000","UBR":2176}
Wi-Fi boundTCP=True HTTPS=200
```

负责人在 PAN 已停用时确认实际使用的外设正常、工作已保存，并单独同意立即常规重启。18:47:08 发出常规重启，18:48:03 已启动，同一设备实例仍为问题码 22；18:51:14 PnPUtil 重新启用退出 0，同一实例问题码恢复为 0。MediaTek 实体蓝牙一直保持 OK（各检查点观测）。Wi-Fi 显示 Up，停用期间和恢复后 TCP/HTTPS 实际通过。有线网卡各次均为 Disconnected，未接入链路，实际有线通信 Not Run。人工确认仅覆盖负责人当时使用的外设，不逐一外推到全部音频/HID。

系统仍是 21H2。未删除 bthpan.inf、未改实体蓝牙及其他驱动、未手动控制 MySQL 服务、未再次运行 SetupDiag 或清理旧诊断登记。MySQL81 常规重启后 Running/Auto，3306/33060 非回环；MySQL84Lab Stopped/Manual。
