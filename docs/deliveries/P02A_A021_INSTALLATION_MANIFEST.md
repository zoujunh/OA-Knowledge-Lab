# P02a / A-02.1｜安装制品与部署清单（停在前置核验）

[Codex Plus/部署核验] [P02a / A-02.1] [fbbe2cd5219152fcdcc9b1eab618ce14899845bf]

本轮从官方页面确认 Windows x64 MySQL Community Server 8.4.13.1 LTS MSI 与 ZIP 均列出。ZIP 是后续可评估的独立解包选项，便于把新二进制放入隔离目录并避免安装器替本机旧实例进行配置。当前尚未选定可部署制品、下载、验证签名或计算文件 SHA-256。确认目标环境并通过 A-01 后，按执行时的官方页面锁定精确版本，核验厂商签名与原始文件 SHA-256；在此之前安装参数均为待核。 [MySQL 下载页](https://dev.mysql.com/downloads/mysql/8.4.html?os=3) · [Windows 官方安装要求](https://dev.mysql.com/doc/refman/8.4/en/windows-installation.html)

| 物项 | 状态 |
| --- | --- |
| 新服务 | MySQL84Lab 仅为无同名冲突的候选。当前令牌对 SCM CREATE_SERVICE 返回 Win32 5。 |
| 端口/地址 | 13306 本次无监听观察。实值要在目标宿主再次核验；只允许回环，禁用未使用的 X Protocol，不回退 3306。 |
| 服务主体及目录 | 待选受支持隔离宿主并核验实际 ACL。二进制、配置、datadir、log、tmp、证据和备份与 MySQL81 分离。 |
| 实例登记 | Not Run。16 KiB 初始化、auto.cnf UUID、服务/PID/监听映射及独立指纹均未产生。 |
| 账号 | Not Run。引导、迁移、应用、只读探针独立；应用账号不得拥有 DDL 或管理权限。凭据经受控本地秘密注入。 |
| 部署状态 | WP-06 M1–M9 没有进入。现有 MySQL81 与正式 OA 未做任何连接或写入。 |

[A-02.1 环境盘点](P02A_A021_ENVIRONMENT_INVENTORY.md) · [WP-06 §8 与 §14](../design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.4.md)
