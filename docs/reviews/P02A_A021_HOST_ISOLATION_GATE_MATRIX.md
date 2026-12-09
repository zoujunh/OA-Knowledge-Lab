# A-02.1 G0-04｜宿主隔离门禁矩阵

[Codex Plus/宿主只读取证] [P02a / A-02.1 G0-04] [61698917415d1269eec51ab3bc8c80adc003d515]

2026-12-09 20:56:06（北京时间）采样。**G0-04 整体 BLOCKED。** 状态描述门禁结果。FAIL 表示有直接证据不满足，BLOCKED 表示前置条件使门禁无法判断或不能继续，NOT RUN 表示采集未执行，UNKNOWN 表示字段尚无可信结论。

| 编号 | 检查项目 | 当前证据 | 状态 | 风险 | 下一步 |
| --- | --- | --- | --- | --- | --- |
| G0-04-01 | Windows 版本 | Enterprise 21H2 10.0.22000.2176，zh-CN，AMD64，已结束更新 | FAIL | 支持偏差 | 宿主稳定后重新核验版本；仍为 21H2 时登记负责人准入裁定 |
| G0-04-02 | 系统稳定性 | SetupHost、WindowsUpdateBox、wuauclt 在场；近期 WU 事件；PendingFileRenameOperations 存在 | BLOCKED | 更新终态及重启需求未证实 | 只读复核更新终态、稳定性事件和重启标志 |
| G0-04-03 | MySQL81 身份 | 本轮未采集 SCM、进程、文件、监听 | NOT RUN | 当前运行状态、端点 UNKNOWN | 只读回读 SCM、进程与路径，保护既有实例 |
| G0-04-04 | MySQL84Lab 身份 | 本轮未采集 SCM、进程、文件、监听 | NOT RUN | 当前运行状态、实际映像 UNKNOWN | 核对注册映像和运行映像、版本、SHA |
| G0-04-05 | 服务主体隔离 | 未复测 StartName、SID 或 token | NOT RUN | 是否仍共用主体 UNKNOWN | 从 SCM 到实际进程令牌逐层验证 |
| G0-04-06 | 目录 ACL | 未读取实际 data/log/tmp ACL 和有效权限 | NOT RUN | 继承和跨实例有效访问 UNKNOWN | 获取有效访问，定位数据、配置、日志及临时目录 |
| G0-04-07 | 数据目录与 UUID | 未取证数据来源和 auto.cnf | NOT RUN | 目录来路和 UUID UNKNOWN，身份不能登记 | 查明初始化来源、独立目录与受控 UUID |
| G0-04-08 | InnoDB page size | 本轮无有效的初始化或运行证据 | NOT RUN | 实际页大小 UNKNOWN | 先核验初始化原证；无法证明时维持门禁 |
| G0-04-09 | 网络与防火墙 | 未重采网络、监听、ActiveStore；无法证明不会影响 MySQL81 | BLOCKED | 策略状态、外部规则、可达性依赖 UNKNOWN | 取得当前 PID/端口与有效规则、策略来源、既有依赖后再评估 |
| G0-04-10 | GitHub 基线完整性 | 工作树基线、PR #9 祖先、PR #9/#10/#12、规范文档与 9 个 SQL Blob 均交叉验证 | PASS | 远端引用可能变化 | 下次实施前重核 HEAD、工作区和冻结输入 |

[宿主报告](../deliveries/P02A_A021_G004_ENVIRONMENT_REASSESSMENT.md) · [双实例报告](../deliveries/P02A_A021_MYSQL_INSTANCE_IDENTITY_REPORT.md) · [证据清单](../../experiments/evidence/p02a-a021-g004/SHA256SUMS.txt)

交接顺序为 Antigravity Pro 复核证据包完整性并整理交付，ChatGPT（03）按固定交付 SHA 独立复审。两项均待外部角色执行。
