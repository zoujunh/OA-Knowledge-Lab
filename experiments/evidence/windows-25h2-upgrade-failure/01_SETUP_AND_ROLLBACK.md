# 25H2 升级与回滚日志摘录

18 时段取证，事件时间为 2026-12-09 Asia/Shanghai。命令使用 Get-Item、Get-Content 和 rg 只读查询。下表仅保留必要字段，省略相关 ID、用户路径、随机文件夹和产品键数据。行号对应现场文件，整份原始日志留在本机。

| 来源 | 定位 | 留存值 |
| --- | --- | --- |
| WindowsUpdateClient / System | 16:58:54.220，Event 20 | Windows 11 version 25H2；0xC1900101 |
| MoSetup/BlueBox.log | 329、364 | Setup BuildInfo 10.0.26100.9457 |
| Panther/setupact.log | 12183、30307、30310 | 25H2 启用包 Windows11.0-KB5054156-x64.cab 已列入/排队 |
| Panther/setupact.log | 2828884～2828886、2828913 | 已启动 online actions 所需服务；进入 Execute online actions；保证 OOBE 启动服务的下一动作仍在队列 |
| Panther/setupact.log | 文件末尾 16:55:19～16:55:20 | SYSPRP SPPNP Installing devices，Waiting for pending device installs，最后记录 34 项中完成 8 项。末尾未见失败 HRESULT 或包名 |
| Rollback/setupact.log | 1、10～18，16:56:28 | Initiating rollback；OOBEBoot,Start；phase=4；op=33（十进制）；result=Unknown；bugcheck 字符串 NULL。单独文本字段 Current op string 为 148,Start，不用它代替扩展码 |
| Rollback/setupact.log | 22～26 | 无有效 dump/signature，0x00000490；无 last-crash-dump 注册项，0x00000002 |
| Rollback/setupact.log | 26473、26486～26487、26626～26627，16:58:35 | 0xC1900101 / 0x40021；0xC1900108 是遥测内部重映射 |
| Rollback/setupact.log | 26597、26615、26619 | staged base build 26100；SourceOsEditionId=Enterprise；TargetOsEditionId=Professional。字段差异需要介质/渠道核实，未证实为回滚触发 |
| Rollback/setupact.log | 26649～26654、26957～26959 | 自动 SetupDiag 请求 XML 和注册表写入，等待 90000 ms，结果 0x800705B4 |
| Rollback/setuperr.log | 1、3～11 | 回滚启动后出现目录移动拒绝、Setup mutex 与回滚子步骤错误，时序晚于触发 |
| Panther/setuperr.log | 95～96 | 16:51:06 PITR.dll not found / 快照移除 0x80070490，其后安装进入 OOBE；未建立因果 |
| CompatData 15:21:23 | DriverPackages | BlockMigration=True：oem44.inf 和 oem45.inf。PnPUtil 映射为 Microsoft 打印包 prnms009.inf 与 prnms001.inf，10.0.22000.1；这两个标志不等于 OS 功能升级 hard block |
| AppCompatFlags（只读） | GWX 与 GE25H2 | GStatus=2，GE25H2 Green / GatedBlockId=None；仅代表本机读回的指标 |

SetupDiagResults.xml 不存在，HKLM/SYSTEM/Setup/SetupDiag/Results 与核验的 MoSetup/Volatile/SetupDiag 子路径未找到。留存的 SetupDiag.exe 1.7.0.0 签名 Valid，本轮未执行。Panther、Rollback、Windows/Panther 的已读搜寻范围中未找到 setupmem.dmp，当前 Windows MEMORY.DMP 或 Minidump 根未见。Windows/Panther/NewOs 内的旧尝试文件按日期排除。WinRE 临时盘符可能重映射，不从日志盘符推断实际磁盘。
