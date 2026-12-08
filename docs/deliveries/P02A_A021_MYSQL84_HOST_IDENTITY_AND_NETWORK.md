# A-02.1 主机、实例身份与网络核验

[Codex Plus/实施核验] [P02a / A-02.1] [794155352f46c487a7a401e57792f37bd5d9f393]

2026-12-08 核对 WP-06 V0.4 §8.3–8.4、§14 和 L-025。负责人手动安装的 MySQL84Lab 已运行，服务注册不再是阻塞。当前结论为 **BLOCKED AT HOST GATE**。

| 核验项 | 实际结果 |
| --- | --- |
| 服务到监听映射 | MySQL84Lab 的 SCM PID 27828 对应子进程 8784 和端口 3307、33061。MySQL81 的 SCM PID 6184 对应子进程 7336 和端口 3306、33060。 |
| 实例文件 | 注册的二进制、显式 defaults-file、配置的 datadir 均分属不同路径。Lab 已登记映像的产品版本为 8.4.13.1，Authenticode 为 Valid。实际进程映像、安装包证据和 SQL 服务端版本仍待核实。 |
| 日志、临时目录、运行主体 | 两实例都使用 NetworkService，独立 Windows 主体和目录 ACL 尚未满足。配置的相对日志路径、实际 tmpdir、目录隔离和数据库运行凭据均无充分证据。 |
| Classic 与 X 协议 | Lab 3307 和 33061 均绑定 IPv6 通配地址。配置未显式限制 bind-address 或禁用 X Protocol。 |
| 防火墙 | ActiveStore 的 Public、Private、Domain 均停用。当前连接分类为 Public。未证明入站隔离实际生效。 |
| 实例登记 | 非管理员会话写入 Lab 配置被拒绝，读取 Lab datadir 的 auto.cnf 被拒绝。未基于第一次 SQL 回执建立信任，也未连接 3306 或 3307。 |
| Windows | 仍为 Enterprise Build 22000，支持生命周期偏差需保留在环境验收记录。 |

恢复核验需要管理员仅收紧 MySQL84Lab 的 Classic 回环绑定（127.0.0.1）并禁用 X Protocol（mysqlx=0），配置专用服务主体及 data/log/tmp ACL，确认有效防火墙及必要的规则范围，仅重启 MySQL84Lab。变更后复核旧实例 PID/监听不受影响，独立登记 Lab UUID、实际映像、配置摘要、路径、端口和页大小，再按 §8.4 以 Lab 的独立最小权限身份进行引导和常态连接核验。实际生产接线仍需明确驱动/连接池版本及本机受控凭据交付。

[脱敏主机取证](../../experiments/evidence/p02a-a021-continuation/HOST_READBACK.md) · [MySQL bind-address](https://dev.mysql.com/doc/refman/8.4/en/server-system-variables.html#sysvar_bind_address) · [MySQL X Plugin 禁用](https://docs.oracle.com/cd/E17952_01/mysql-8.4-en/x-plugin-disabling.html)
