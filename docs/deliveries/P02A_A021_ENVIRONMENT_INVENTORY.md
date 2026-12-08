# P02a / A-02.1｜Windows 只读盘点

[Codex Plus/环境核验] [P02a / A-02.1] [fbbe2cd5219152fcdcc9b1eab618ce14899845bf]

| 项 | 2026-12-08 实测 |
| --- | --- |
| OS | Windows 11 Enterprise 21H2，x64，22000.2176；Microsoft 已于 2024-10-08 结束此版本更新。Oracle 的 MySQL Windows 客户端平台支持表只列最近两代。升级本机可能影响既有 MySQL81，需由负责人先确定受支持的隔离环境。 |
| 资源 | Ryzen 7 6800H，8 核 16 线程，可见内存 15.25 GiB；C: NTFS 剩余 152.34 GiB，D: NTFS 剩余 296.37 GiB。 |
| 旧实例 | MySQL81 为 Auto/Running，运行主体 NetworkService。服务 PID 6184，监听进程 PID 7336，PIDs 的父子关系与 CIM 输出相符，监听为 IPv6 通配 `::` 的 3306/33060。只读取得服务指定配置、配置 datadir 与程序路径。进程层可执行文件与命令行因当前权限不可读，未通过数据库探针推断身份。 |
| 候选隔离 | `Get-NetTCPConnection -State Listen` 成功，未见 13306/13360 监听。不存在 `MySQL84Lab` 服务。C:/D: 卷根 ACL 可读，候选目录尚未创建，实际服务主体有效权限待现场检验。端口只记录快照，启动前重查 IPv4/IPv6 与 PID。 |
| 服务权限 | 当前会话未提升。只读打开 SCM 的 CONNECT 返回 0；同时要求 CREATE_SERVICE 返回 **Win32 5（拒绝访问）**。本次没有尝试注册服务。 |
| JDK 和 Maven | Oracle JDK 17.0.12，java/javac 同版且目标 JDK 根都有二进制。持久环境 JAVA_HOME 不可用；构建仅在本进程指定已验证 JDK。Maven 3.9.9 的原有隔离安装可运行，仓库没有 Wrapper。 |
| IDEA | 本机登记的 Oracle 17.0.12 SDK 指向同一 JDK；项目 importer / Runner 未得到本轮运行证据。 |
| VC++ Runtime | 注册表 x64 v14 runtime 显示 Installed=1，版本 v14.50.35719.00。此次未启动或验证 MySQL 8.4 可执行文件。 |

[脱敏原始输出和命令口径](../../experiments/evidence/p02a-a021-preflight/READ_ONLY_PREFLIGHT.md) · [Microsoft 生命周期公告](https://learn.microsoft.com/en-us/lifecycle/announcements/windows-11-21h2-end-of-updates-enterprise-education) · [Oracle 平台支持](https://www.mysql.com/support/supportedplatforms/database.html)
