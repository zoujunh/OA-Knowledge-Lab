# A-02.1 G0-04｜MySQL 双实例身份报告

[Codex Plus/宿主只读取证] [P02a / A-02.1 G0-04] [61698917415d1269eec51ab3bc8c80adc003d515]

采样窗口 2026-12-09 20:56:06（北京时间）。Windows 更新活动未排除，宿主采集按停止条件收口。**MySQL81 与 MySQL84Lab 本轮实时状态均 UNKNOWN。** 下表中的 UNKNOWN 表示该字段无本轮证据，采集步骤为 NOT RUN。历史启动或停止状态不用于填表。

| 字段 | MySQL81 本轮结果 | MySQL84Lab 本轮结果 |
| --- | --- | --- |
| Windows 服务名称 | MySQL81（任务书标识，SCM 本轮未回读） | MySQL84Lab（任务书标识，SCM 本轮未回读） |
| 服务状态、启动类型、注册 ImagePath | UNKNOWN | UNKNOWN |
| 服务登录主体、SCM PID、父子进程 PID | UNKNOWN | UNKNOWN |
| 实际进程映像路径、注册及运行二进制版本与 SHA-256 | UNKNOWN | UNKNOWN |
| TCP 监听地址、端口和所属 PID | UNKNOWN | UNKNOWN |
| 配置文件路径、datadir、日志与 tmp 目录 | UNKNOWN | UNKNOWN |
| 专用虚拟账户、服务 SID、实际进程安全上下文 | — | UNKNOWN |
| datadir 初始化来源、独立 UUID、InnoDB page size | — | UNKNOWN |
| 目录 ACL 和实际主体有效访问 | — | UNKNOWN |
| Classic 监听范围、X Protocol、意外外部监听 | — | UNKNOWN |

## 网络与访问边界

网络配置文件、三个 ActiveStore 防火墙配置文件、入站规则及有效 Port/Application/AddressFilter、GPO/MDM 规则来源，本轮均 NOT RUN。MySQL81 客户端依赖、是否有对外放行规则、两实例是否共享访问边界均 UNKNOWN。防火墙整改为 **BLOCKED**，当前无法证明启用配置文件或变更规则后，既有服务和预期可达性仍可维持。

恢复只读采集时使用 Get-CimInstance Win32_Service、Get-CimInstance Win32_Process、sc.exe qsidtype 和 Get-NetTCPConnection，将服务、父子 PID、映像与监听关联。配置文件只抽取允许字段，注册路径和运行映像分别核验版本及 SHA-256。用 Get-Acl 与实际令牌的有效访问核对路径边界。通过可读的独立 datadir 初始化记录和 auto.cnf 证明来源与 UUID，页大小须有可靠初始化证据，配置缺省值不作为实证。权限不足继续记 UNKNOWN。本轮不连接任一实例。

[宿主停止证据](../../experiments/evidence/p02a-a021-g004/01_WINDOWS_STOP_EVIDENCE.md) · [门禁矩阵](../reviews/P02A_A021_HOST_ISOLATION_GATE_MATRIX.md)
