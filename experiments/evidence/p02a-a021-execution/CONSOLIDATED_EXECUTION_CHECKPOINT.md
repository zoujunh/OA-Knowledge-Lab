# A-02.1｜集中实施记录与后续门禁

[Codex Plus/执行与取证] [P02a / A-02.1] [a242c6bb6dce7ba293b725cac575a69061d9b68c]

此文件记录恢复检查点后的实际变更。A-02.1 尚未申请验收。

| 项目 | 状态 | 实际证据 |
| --- | --- | --- |
| A-01 前置 | PASS | PR #12 固定 8e2b529f1bc4c8ef022fef86dc336dcddbf53c1e，独立复审 6260410541 与负责人验收评论 7551477608。保留 413/415 容器场景等限制。 |
| WP-06 V0.4 | PASS | L-016 接受的同一 Blob 3a050117f79326ad4d261147c3bd8176ca152125。历史候选标记保留。 |
| 宿主准入 | PASS | RESIDUAL_RISK_ACCEPTED — SCOPED GAMING SERVICES PENDING DELETE。Windows 25H2 26200.9457，WU/CBS 标记及待安装包标记均无，WUA Busy=False，CBS 最近一次日志记录成功完成且无需重启。单一状态为 Microsoft 签名有效的 GamingServicesProxy 旧文件待删除，第二列表为空。按新任务书限定接受。 |
| MySQL81 保护回归 | PASS | 自动运行，SCM PID 7652、监听子 PID 9112，运行映像与注册二进制 SHA 匹配，3306/33060 归属与修改前一致。未连接旧实例或读取业务数据。 |
| Lab 制品及初始化 | PASS | Oracle 签名有效的 8.4.13.1 官方 MSI 与实际 Windows Installer 缓存 SHA-256 一致。Lab 当前签名二进制、独立 datadir、auto.cnf UUID 摘要及 InnoDB 系统表空间页 0 的 16 KiB 均有证据。SQL 同会话确认另列。 |
| Lab 服务、ACL | PASS | 服务主体 NT SERVICE\MySQL84Lab，SID 类型 UNRESTRICTED，实际父子进程 SID 和映像一致。180 个 datadir 对象重读零差异，Lab 配置、日志、临时、备份、证据、TLS 目录实施保护。MySQL81 配置只读有效访问核验通过 S4U 得到拒绝；MySQL81 data/log ACL 只读审查无 Lab 专用授权，保留原 DACL。 |
| 网络隔离 | PASS | 仅启用当前 Public，有效入站 Block、出站 Allow、规则数量维持 1425。80/902/912 本机连通回归通过。Lab 仅 127.0.0.1:3307，一个实际监听者。IPv6 回环及本机非回环 IPv4/IPv6 地址 TCP 探测拒绝，X 33061 无监听。未从另一台物理机器发起探测。 |
| TLS | BLOCKED | 受保护的 Lab TLS 目录、IP SAN 127.0.0.1、服务端必须使用安全传输配置、服务正常启动。真正 JDBC TLS 和逐物理连接另列。 |
| 构建 | PASS | 负责人批准 Connector/J 26.10.0、HikariCP 5.0.1。POM 保持 Boot 3.2.5 父版本，显式排除仅 X DevAPI 使用的 protobuf；依赖元数据与制品摘要留证。JDK 17.0.12 / Maven 3.9.9 最新实际 clean verify 141/141，JAR 实际含两项精确制品，SHA-256 90083b7400d6f55d56eb9ff99279a944bbb6b833fe6a5a893256c67c3befe7f7。 |
| 蓝牙实际连接和 IDEA GUI | NOT RUN | Bluetooth PAN、MediaTek 枚举状态正常。无线连接/音频设备及 IDEA Project SDK、Importer、Runner 实际 GUI 回归未执行。 |
| 安装委派、正式引导、数据库迁移 | BLOCKED | 独立账号尚待本机授权凭据录入后创建。无真实迁移结果。 |
| 字典、约束和实际恢复 | NOT RUN | 0/9 迁移，WP-02 真实字典及恢复验证仍需执行。 |

## 回滚和范围

原始 SCM、配置、权限和主机防火墙回滚资料保存在本机受控位置，Git 证据仅记录 SHA、脱敏输出及本地备份标记。服务旧身份变更的回滚点记录于 ADMIN_SERVICE_IDENTITY_CHANGE.json；Lab 配置和 TLS 更新前快照分别可见 ADMIN_LAB_CONFIG_CHANGE.json 和 ADMIN_LAB_TLS.json；完整旧数据 ACL 已在 ADMIN_LAB_DATA_ACL.json 对应快照保存。Public 原状态可恢复到禁用，避免整份防火墙策略覆盖同时发生的其他改动。未访问正式 OA、Gold/Vault、MySQL81 业务数据或冻结 DDL。
