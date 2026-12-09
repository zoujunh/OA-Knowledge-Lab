# R2 SetupDiag 离线执行与匹配

- 来源为本次 Windows Setup 暂存的 Sources/SetupDiag.exe，文件及产品版本均 1.7.0.0。Authenticode Valid，签名主体 Microsoft Corporation。原件与运行副本 SHA-256 为 `36AEF1B47C94F83244A06DE7FA4DCF1C5231BC607DB947380D2F8D9F2336BED3`。Microsoft Learn 指向官方最新版下载并展示 1.7.0.0 输出示例；本轮未下载或独立比对下载入口的二进制。
- 参数实录（路径脱敏）为 `SetupDiag.exe /LogsPath:"<LOCAL_CASE>\LogCopies" /Output:"<LOCAL_CASE>\ToolRun\SetupDiagResults.xml" /Format:xml /NoTel /ZipLogs:False`。未传 /AddReg 和 /RegPath，未设 /Mode。微软文档说明指定 LogsPath 即离线模式，NoTel 关闭诊断遥测。未采集网络抓包。
- 18:26:01.416 → 18:28:36.577，进程退出 0，未超时，命中 1 项，stderr 0 bytes，生成 XML，ZIP 0。原始 XML 仅本机，SHA-256 `2588988A136CE459B361DB5C6CFFBB271E5D8A040D74C6EB6211A59D5C4B0032`。
- **异常副作用**：手工运行前未传任何登记参数，Microsoft 文档写明离线默认不登记。但事后发现 `HKLM\SYSTEM\Setup\MoSetup\Volatile\SetupDiag` 留有 DateTime=2026-12-09 18:28:36、DeviceInstallHang、相同错误及设备版本，证明本次运行产生诊断登记。自动位置 Results 仍不存在。没有追加或清理注册表，已向负责人披露，后续若要求严格无宿主注册表写入，应在独立诊断来宾中运行。

```text
ProfileName: DeviceInstallHang
Rule: 37BB1C3A-4D79-40E8-A556-FDA126D40BC6
Setup360Result: 0xC1900101
Setup360Extended: 0x40021
LastSetupPhase: Pre OOBE Boot (16:55:12, incomplete)
LastSetupOperation: Execute online actions (16:55:19, incomplete)
Device: Bluetooth Device (Personal Area Network)
Hardware ID family: BTH\MS_BTHPAN
Inf: bthpan.inf
Target driver version: 10.0.26100.8972
Target image build in tool result: 10.0.26100.9457
```

交叉验证 Rollback/setupapi/setupapi.dev.log 1911～1968。1913 CM_PROB_NOT_CONFIGURED 触发安装，1923 选择 INF 返回 0，1948 服务创建返回 0，1957 文件提交返回 0，1960 返回 0x00000BC3，1961 请求重启使用此驱动的设备，1966 记录 Restarting Devices，随后该设备段无终态。0xBC3 为成功但需重启服务（不是失败 HRESULT）。后续其他设备仍有 SUCCESS，说明并行队列不能按文件行序单独确定全局最后动作。当前设备清单的旧系统 Microsoft bthpan.inf 为 10.0.22000.1817，PnP OK/Problem 0、网络 Disconnected。物理 MediaTek Bluetooth Adapter 是另一个设备，oem108.inf/mtkbtfilter.inf 1.3.17.169，当前 OK。

[Microsoft SetupDiag](https://learn.microsoft.com/en-us/windows/deployment/upgrade/setupdiag) · [Win32 3011](https://learn.microsoft.com/en-us/windows/win32/debug/system-error-codes--1700-3999-) · [Microsoft Bluetooth 驱动栈](https://learn.microsoft.com/en-us/windows-hardware/drivers/bluetooth/bluetooth-driver-stack)
