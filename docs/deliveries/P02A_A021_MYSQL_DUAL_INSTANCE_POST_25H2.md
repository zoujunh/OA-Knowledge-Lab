# A-02.1｜25H2 升级后 MySQL 双实例身份与隔离

**结论：MySQL81 主机侧状态 PASS，数据库层健康 NOT RUN。MySQL84Lab 隔离 BLOCKED。** 按 WP-06 §8、WP-07 与 L-025 采集主机证据，未连接任何实例。

| 核验项 | MySQL81 | MySQL84Lab |
| --- | --- | --- |
| SCM 与制品 | PASS：Running / Automatic，SCM PID 5468、退出码 0；服务配置对应 mysqld.exe 文件版本 8.1.0.0。 | PASS（枚举）：Stopped / Manual，PID 0，服务码 1077；配置指向 mysqld.exe 文件版本 8.4.13.1。服务未启动，精确运行服务器版本 UNKNOWN。 |
| 进程与监听 | PASS（归属）：mysqld.exe 监听子进程 7096 的父进程为 5468，创建次序吻合；3306、33060 为 IPv4/IPv6 通配。普通令牌未读到实际命令行或进程映像路径。 | BLOCKED：未观察到 3307、33061 或候选 13306 监听。配置为 3307 和 X 33061，未见 Classic bind-address、X 回环绑定或显式禁用 X。停机状态无法证明未来实际绑定。13306 仍是候选。 |
| 运行主体与服务 SID | 服务主体 NetworkService，SID 类型 NONE。 | FAIL：仍为同一 NetworkService，SID 类型 NONE。两个服务名称均能解析不同服务 SID，类型 NONE 无法证明 SID 加入各自运行令牌。 |
| 配置和数据根 | 配置路径与 Lab 字符串比较不同，datadir 字符串不同。只查看配置目标，未读正式 datadir 内容。 | datadir 本机元数据可见，观测的目录节点未标记 reparse point。不同路径字符串不足以证明全部父链、最终路径、日志与临时目录隔离。两者 log_error 文本值相同且 Lab 是相对值，不能据此判定共享文件；Lab tmpdir 未显式设置。 |
| Lab ACL | 正式实例 ACL 未做权限变更或反向访问测试。 | FAIL/BLOCKED：配置文件继承共享 NetworkService FullControl，并允许 Users 读执行；配置完整性无专用服务主体隔离。二进制目录可读，datadir DACL 读取拒绝；日志路径相对、tmp 未显式，未验证有效 ACL 和跨主体访问。 |
| Lab UUID 和 page size | 正式 UUID 未读取。 | BLOCKED：auto.cnf 元数据/内容读取拒绝，未取得 server_uuid。配置未显式声明 innodb_page_size。默认值不能证实 datadir 初始化页大小，运行值和 16 KiB 要求尚未对账。 |
| 有效防火墙策略 | ActiveStore 的 Domain、Private、Public 快照均停用，本机观察到 Public 类别。生产通配绑定已记录，未做外部探测或生产变更。 | FAIL：当前没有启用的 Windows 防火墙配置文件可支撑 Lab 隔离。现有端口空闲仅反映未运行。第三方过滤或实际可达性未验证。 |
| 会话与数据 | NOT RUN：没有 SQL、连接、账号、schema 或应用级探针。 | NOT RUN：没有连接、SQL、逐连接身份、真实字典、DDL/DML、事务或备份恢复。 |

**放行证据。** 在另行批准窗口，先核准专用主体及最小 DACL、完整路径和日志/临时目录、回环 Classic 与 X 策略、启用的防火墙及预期规则。由适当权限的人员只读登记 Lab UUID、核对初始化 page size 并证明资源隔离。随后按 WP-06 §8.4 核对活跃监听及逐物理连接身份。本轮不启动 Lab；生产实例保持原状。

[WP-06 V0.4](../design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.4.md) · [执行任务书](../tasks/P02A_A021_MYSQL84_LAB_EXECUTION.md) · [MySQL InnoDB 启动参数](https://dev.mysql.com/doc/refman/8.4/en/innodb-parameters.html) · [脱敏证据](../../experiments/evidence/p02a-a021-g004-post-25h2/01_POST_UPGRADE_READBACK.md)
