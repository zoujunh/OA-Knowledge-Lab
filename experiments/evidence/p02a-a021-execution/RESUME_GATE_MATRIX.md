# A-02.1｜重启后续执行与门禁检查点

[Codex Plus/执行与取证] [P02a / A-02.1] [a242c6bb6dce7ba293b725cac575a69061d9b68c]

2026-12-09 23:05 后从 CHECKPOINT.md 恢复。执行分支和 PR #10 HEAD 与固定基线一致，原工作区未切换。下表是阻断检查点，待完整实施后统一交付。

| 门禁或回归 | 状态 | 本次证据与实际动作 |
| --- | --- | --- |
| Windows 25H2 及更新终态 | BLOCKED | 已重启（23:02:10.500），Enterprise 25H2 26200.9457。未见所查 Setup 进程，Setup 状态均 0，WU 和 CBS 标志均已清除。PendingFileRenameOperations 仍为一对源和空目标，源为确实存在且签名有效的 Microsoft GamingServicesProxy 旧文件 gamingservicesproxy_17.dll.0。没有证据表明这是 25H2/CBS 操作；待办状态仍存在，按执行指令继续阻断。未删除文件或挂起标记。 |
| MySQL81 宿主侧保护回归 | PASS | 重启自动运行，SCM PID 7652→子 PID 9112→[::]:3306/33060。启动模式、注册登录主体、SID 类型、注册二进制、配置及配置内 datadir SHA-256 与前次相同。当前令牌无法读出实际运行映像路径，标记 UNKNOWN。只读比较，数据库层健康 NOT RUN。 |
| Bluetooth PAN、MediaTek | NOT RUN | 枚举状态 OK、问题码 0。实际连接/断开、数据/音频路径未执行；需要对应外围设备和使用者交互。 |
| AMDRyzenMaster | BLOCKED | 枚举 Degraded，问题码 0。没有证据指向 Lab，无系统操作。 |
| 管理员、服务主体/SID、ACL、Lab 目录 | BLOCKED | 会话未提权。Lab 仍 Manual/Stopped、NetworkService、SID 类型 NONE，已观察到独立运行主体条件未满足。未请求 UAC 或作写更改，集中管理员窗口待宿主放行。 |
| 网络与防火墙 | FAIL | 三个 ActiveStore 配置文件未启用。Lab 无运行监听；不能证明启动后回环或 X 禁用。既有 MySQL81 可达性影响尚不能证明，未改整机策略。 |
| 制品、UUID、初始化页大小、逐连接指纹 | BLOCKED | Lab 注册二进制、配置及配置内 datadir 字段摘要与重启前一致，缺实测身份与初始化证据，未启动、未连接。 |
| 项目级构建入口 | PASS | 新增 backend/build-local.ps1，可显式选择 JDK 17、Maven 3.9.9，不依赖全局 PATH 和 JAVA_HOME。执行 CheckOnly 正向及缺失 launcher 负向检查，确认环境变量恢复。上一轮同基线实构建 141/141 保留，不重跑套件。 |
| IDEA SDK/Importer/Runner、完整发行制品摘要 | NOT RUN | 历史实构建调用的是 IDEA 随附 Maven，GUI 项目配置及完整分发摘要未实证。 |
| WP-06 审批追溯、冻结迁移基线 | PASS | L-016 核对结果和 9 份静态结果继承自检查点；无规格或迁移改动。 |
| 真实迁移、字典、约束、隔离恢复 | NOT RUN | 0 连接、0/9 迁移。须待宿主与 Lab 各门禁、D09 和 JDBC/池选型定版。 |

目前只有 Gaming Services 的单项待删除仍挂起。恢复条件为重新取样确认挂起项消失，或负责人和 ChatGPT（03）对这一具体条目的准入适用性明确裁定。再次执行任何重启交由负责人。管理员窗口集中核证 Lab 主体、ACL/SDDL、数据源及策略覆盖，未证明 MySQL81 不受影响前保持防火墙策略原状。
