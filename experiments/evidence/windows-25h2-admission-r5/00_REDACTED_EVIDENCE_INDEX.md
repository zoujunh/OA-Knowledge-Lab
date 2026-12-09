# R5｜脱敏证据索引与读回结果

2026-12-09 北京时间约 19:27–19:30。证据为本轮 PowerShell/Git 真实输出字段摘录与路径级摘要，保留判断需用的状态、数量和版本。用户名、个人目录明细、物理磁盘序列、虚机名称、数据库路径、组织标识、密钥、产品 ID 均排除。本轮不收录完整原始日志。

| 编号 | 只读入口 | 结果与限制 |
| --- | --- | --- |
| R5-E01 磁盘与目录 | Get-CimInstance Win32_LogicalDisk，Get-Disk，Get-Partition，Get-Volume，Get-Item / 顶层 Get-ChildItem | C、D 为固定卷 NTFS，分别 151.6/301.7 GiB 空闲；两个 NVMe GPT 磁盘 Online，两卷 Healthy/OK。分区类型计数 Basic=3、Recovery=1、Reserved=2、System=1。桌面、文档、下载、图片、视频、D 顶层可枚举。没有外部卷。D 根一个备份样式目录可枚举，顶层 1 项、常见备份扩展名文件 0。OneDrive 目录存在。 |
| R5-E02 工作区 | 以 GIT_OPTIONAL_LOCKS=0 执行 git status --porcelain=v1 -uall；rev-parse | 两个工作区状态查询退出 0。OA 桌面树：暂存 0、未暂存 15、未跟踪 76；Lab 桌面树：暂存 0、未暂存 1、未跟踪 12。交付隔离树初始干净。未列出文件名及内容。 |
| R5-E03 MySQL | Win32_Service 服务元数据；从明确配置参数读取 datadir 键与目标目录存在性 | MySQL81 Running/Auto；MySQL84Lab Stopped/Manual。两者各自配置文件及所指目录元数据存在。未登录、未调用 MySQL 客户端、未读数据目录内容、未执行备份或恢复。 |
| R5-E04 备份与恢复 | Recovery/WinRE 配置文件元数据；Get-WinEvent -ListLog；当前令牌身份 | 非管理员。Recovery / ReAgent.xml 存在；C/D 根的 WindowsImageBackup 未找到。Microsoft-Windows-Backup 启用、记录 0；所查 FileHistory 日志元数据不可用。未执行需要管理员权限的 BitLocker、reagentc、wbadmin 和恢复流程。 |
| R5-E05 平台与激活 | CurrentVersion 和 NLS 只读；SoftwareLicensingProduct 裁剪字段；dsregcmd /status 只提取布尔字段 | Enterprise/Enterprise，21H2，22000.2176，X64，0804。VOLUME_KMSCLIENT、LicenseStatus=1。AzureAdJoined/EnterpriseJoined/DomainJoined=NO，WorkplaceJoined=YES。未读取或留存许可密钥。 |
| R5-E06 目标媒体、状态 | 五处浅层介质扩展名枚举；GE25H2 和 UpdatePolicy 只读 | C/D 根、下载、桌面、已存 Setup Sources 各 0 个 ISO/WIM/ESD/SWM 文件。UpgEx=Green，GStatus=2，无可见 GatedBlockId；PausedFeatureStatus=1。未调用更新检测接口。 |
| R5-E07 PAN 与电源 | Get-PnpDevice / DEVPKEY_Device_ProblemCode、R3 实例摘要比较、Win32_Battery | PAN 与 R3 实例匹配，Class=Net / Status=OK / Problem=0。电池采样 100%。未执行设备变化。 |
| R5-E08 工具与 GPU | Get-Command，仅查看文件版本、JAVA_HOME 和解释器登记；Win32_PnPSignedDriver | Java/Javac 17.0.12.0；JAVA_HOME bin 未发现 javac；PATH 未解析 mvn，MAVEN_HOME 未设置。Node 24.15.0、npm 文件可定位。Python 命中 WindowsApps 别名；另有 3.9、3.10、3.14 登记。显示驱动 AMD 31.0.12024.2005、NVIDIA RTX 3060 Laptop 32.0.15.9597、MuMu Virtual Display 20.36.41.498。未运行工具链、GPU 负载或构建。 |
| R5-E09 虚拟环境 | HKCU Lxss；已安装软件登记；常见数据目录元数据 | WSL 2 登记 1，存储和 ext4.vhdx 可见。VirtualBox 5.2.44、VMware 17.0.0、MuMu 6.8.8.0 各一安装登记。VirtualBox 默认目录无直接子目录，所查 VMware/MuMu 默认候选不存在。未确定实际来宾、快照和导出范围，未启动来宾。 |

历史材料供交叉检查： [R3 恢复准备证据](../windows-25h2-remediation-r3/01_BACKUP_AND_ADMISSION_READBACK.md) · [R3 PAN 证据](../windows-25h2-remediation-r3/02_PAN_CYCLE_AND_RESTART.md) · [R4 只读回读](../windows-25h2-upgrade-r4/01_WINDOWS_UPDATE_READBACK.md) · [R4 补充](../windows-25h2-upgrade-r4/03_PROCESS_EXIT_AND_CANCEL_CORRELATION.md)。历史结果未标为本轮复跑。
