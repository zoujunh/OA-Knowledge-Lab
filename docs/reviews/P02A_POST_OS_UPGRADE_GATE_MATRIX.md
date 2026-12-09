# WP-06 V0.4 升级后门禁追踪矩阵

[Codex Plus/门禁复核] [P02a / A-02.1 ENV-14] [12f326a305f650dda86263ff175b6e9f3ff0bdeb]

PASS 表示已取得当前门禁范围所需证据。FAIL 指已观测条件不满足。BLOCKED 指受前置、权限或缺证阻断。NOT RUN 指未执行该操作；NOT APPLICABLE 指本专项不适用。2026-12-09，依据 [WP-06 V0.4](../design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.4.md) Blob 3a050117f79326ad4d261147c3bd8176ca152125、[WP-07](../tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md) 与 L-025。

| 规格/门禁 | 历史 | 当前实证或缺项 | 来源 | 判定 | 后续动作/未满足原因 | 决策/授权 |
| --- | --- | --- | --- | --- | --- | --- |
| Windows §4 / P1 §14 | 历史 22000 | CIM、注册表、WSL 均报告 22000.2176；微软生命周期已结束 | [系统](../../experiments/evidence/p02a-post-os-upgrade/WINDOWS_INVENTORY.md) | FAIL | 负责人确认功能升级后重验；只读复核可继续 | 需实际升级状态确认 |
| P2 §14 / §8.3 | 待决 | NetworkService 共用，SID NONE，防火墙停用，Lab 配置仍缺回环/X 禁用 | [ACL](../../experiments/evidence/p02a-post-os-upgrade/MYSQL_ACL_IDENTITY.md) [网络](../../experiments/evidence/p02a-post-os-upgrade/MYSQL_NETWORK_FIREWALL.md) | FAIL | 明确专用主体、ACL、端口、路径、工具摘要和秘密注入 | 需目标参数/主体决策 |
| P3 §14 / §§5–7 | 部分就绪 | JDK/Maven 缓存实际可用；JAVA_HOME 无效；IDE 配置未跑；Wrapper/前端无工程 | [工具](../../experiments/evidence/p02a-post-os-upgrade/TOOLCHAIN_INVENTORY.md) [Maven](../../experiments/evidence/p02a-post-os-upgrade/MAVEN_VERIFY.log) | BLOCKED | 工具链锁版本、修正本机配置仅在允许变更的后续阶段执行 | 禁止本轮安装或改配置 |
| M1 §14 | 负责人已安装 | Lab 注册二进制产品版本 8.4.13.1，签名 Valid，SHA 取证，无原安装包 SHA | [服务](../../experiments/evidence/p02a-post-os-upgrade/MYSQL_SERVICE_IDENTITY.md) | BLOCKED | 补齐安装包来源及摘要，验证受支持宿主 | 不默认重装 |
| M2 §14 / §8.4 A | 服务已注册 | 注册正常，初始页大小未核验，自动生成 UUID 读拒绝，独立 log/tmp 和 ACL 缺证 | [服务](../../experiments/evidence/p02a-post-os-upgrade/MYSQL_SERVICE_IDENTITY.md) [ACL](../../experiments/evidence/p02a-post-os-upgrade/MYSQL_ACL_IDENTITY.md) | BLOCKED | 管理员登记独立 UUID、数据初始化参数和受控目录 | 需宿主权限 |
| M3 §14 | 上次运行 | 当前 Lab 为 Stopped/Manual/1077，未执行启动 | [服务](../../experiments/evidence/p02a-post-os-upgrade/MYSQL_SERVICE_IDENTITY.md) | NOT RUN | 后续满足隔离前置后仅控制 Lab 服务 | 本轮禁止服务变更 |
| M4 §14 / §8.4 A | 监听与隔离失败 | 两服务停止且无端口；配置摘要相同，防火墙关闭和共享账号持续 | [网络](../../experiments/evidence/p02a-post-os-upgrade/MYSQL_NETWORK_FIREWALL.md) [ACL](../../experiments/evidence/p02a-post-os-upgrade/MYSQL_ACL_IDENTITY.md) | FAIL | 核对运行 PID+映像+参数、回环/X、实际路径、签名和 UUID | 需主机变更窗口 |
| M5 §14 / §8.4 A | 0 连接 | 未做无 schema 引导，UUID、端点与一次性最小身份未放行 | [服务](../../experiments/evidence/p02a-post-os-upgrade/MYSQL_SERVICE_IDENTITY.md) | NOT RUN | 先独立本机指纹，再核对同一物理会话 | 本轮不得连接 |
| M6 §14 / §8.4 A | 未执行 | 未创建 Lab schema 或探针、迁移、运行账号 | [服务](../../experiments/evidence/p02a-post-os-upgrade/MYSQL_SERVICE_IDENTITY.md) | NOT RUN | 独立授权主体，连接身份先核验，最小授权与回收 | 本轮不得修改 DB |
| M7 §14 / §8.4 B | 池候选 | 替身 7 项池/核验测试通过；无实际驱动或池接线 | [依赖](../../experiments/evidence/p02a-post-os-upgrade/JDBC_DEPENDENCY_REVIEW.md) [Maven](../../experiments/evidence/p02a-post-os-upgrade/MAVEN_VERIFY.log) | NOT RUN | 探针、迁移、应用池分别核验物理会话和来源，漂移关闭/淘汰 | 需定版依赖与凭据 |
| M8 §14 / §§11、15 | 未验收 | 仅 Git 脱敏日志；运行证据域、ACL、恢复责任未实测 | [ACL](../../experiments/evidence/p02a-post-os-upgrade/MYSQL_ACL_IDENTITY.md) | NOT RUN | 受控 staging/sealed/ledger 与独立备份，不接触 Gold | 需存储方案 |
| M9 §14 / §8.5 | 9 份静态 | Git Blob 一致；0/9 运行，字典、拒绝、备份恢复均未执行 | [Git](../../experiments/evidence/p02a-post-os-upgrade/GIT_BASELINE.md) | NOT RUN | 核对实库 63/173/129/59、行格式/排序规则/约束、恢复 | 本轮禁 DDL |
| M10 §14 / §8.5 | 未执行 | 替身验证通过，无真实事务、锁等待、死锁/CAS 或并发 | [Maven](../../experiments/evidence/p02a-post-os-upgrade/MAVEN_VERIFY.log) | NOT RUN | 按 WP-02/08 专项验证与保留实际锁证据 | 本轮禁 DML |
| O1 §14 / §§4、9 | OS 未达门槛 | 仍为 22000；驱动可见，未定位 Ollama 安装信息 | [系统](../../experiments/evidence/p02a-post-os-upgrade/WINDOWS_INVENTORY.md) [AI](../../experiments/evidence/p02a-post-os-upgrade/AI_RUNTIME_INVENTORY.md) | FAIL | 受支持主机和发行版、安装器版本/签名/hash、资源预检 | 需正式选型 |
| O2/O3 §14 / §9 | 未执行 | 未安装、启动或请求 Ollama；未见 11434 监听 | [AI](../../experiments/evidence/p02a-post-os-upgrade/AI_RUNTIME_INVENTORY.md) | NOT RUN | 安装/启动后证明回环、禁云和版本；不以推理测试替代探针 | G0-05/07 范围 |
| E1 / SEAL-FT §11/14 | 规格 | 未创建/探测真实证据域或 Gold | [ACL](../../experiments/evidence/p02a-post-os-upgrade/MYSQL_ACL_IDENTITY.md) | NOT RUN | 隔离 staging/sealed/ledger、独立哈希与 ACL；验证故障及恢复 | 需证据存储/授权 |
| O4/O5 §14 / WP-05 | 未执行 | 无官方制品身份与环境证据，无 Token 回执 | [AI](../../experiments/evidence/p02a-post-os-upgrade/AI_RUNTIME_INVENTORY.md) | NOT RUN | digest/Tokenizer/pooling/维度/归一化/truncate/真实回执 | G0-07 模型决策 |
| A1 §14 / §10 | 尚未放行 | 当前只有离线构建；未启动真实 API 或 Vite | [Maven](../../experiments/evidence/p02a-post-os-upgrade/MAVEN_VERIFY.log) | BLOCKED | 通过 M7/M9/M10 及所启用模型前置 | 无自动启用 |
| 密钥 §12 / §8.4 | 待落实 | 证据不含凭据，未配置也未检查真实秘密源 | [依赖](../../experiments/evidence/p02a-post-os-upgrade/JDBC_DEPENDENCY_REVIEW.md) | NOT RUN | 批准本机注入、TLS 信任、最小身份及脱敏检查 | 负责人/管理员 |
| G0-04 WP-07 §2 | 上一轮 PASS | 实际目标分支、PR、固定输入、隔离树、迁移 Blob 均核对 | [Git](../../experiments/evidence/p02a-post-os-upgrade/GIT_BASELINE.md) | PASS | 每次恢复再核对 | 本轮许可覆盖 |
| G0-05 WP-07 / L-025 | 适用操作总体授权 | 离线构建通过；不改系统/服务；宿主与工具变更未运行 | [Maven](../../experiments/evidence/p02a-post-os-upgrade/MAVEN_VERIFY.log) [系统](../../experiments/evidence/p02a-post-os-upgrade/WINDOWS_INVENTORY.md) | BLOCKED | 保留总体授权，满足具体门禁与任务范围后才执行 | 本轮写系统禁止 |
| G0-06 WP-07 / L-025 | 适用操作总体授权 | 实库身份失败，当前任务明确不连接 MySQL | [服务](../../experiments/evidence/p02a-post-os-upgrade/MYSQL_SERVICE_IDENTITY.md) | BLOCKED | 恢复需 WP-06 实测与未来任务范围 | 本轮零 SQL |
| G0-07 / G0-08 | 未获专项许可 | 无模型、外部 API 测试或费用 | [AI](../../experiments/evidence/p02a-post-os-upgrade/AI_RUNTIME_INVENTORY.md) | NOT APPLICABLE | 当前 A-02.1 环境盘点不启用模型；未来单独批准 | 需专项选择 |
| G0-09 / G0-10 / G0-12 | 待决 | 角色映射、Release/InputReference、Gold 无状态改变 | [正式状态](../PROJECT_STATUS.md) | BLOCKED | 相关路径继续 fail-closed | 需负责人裁决 |
| G0-11 / API-10 | 关闭 | 生成层无改动或启动 | [未决清单](../deliveries/P02A_A022_OPEN_ISSUES.md) | NOT APPLICABLE | 保持关闭；任何启用需未来批准 | 持续关闭 |
| P1-02 接收端/外发 | 阻塞 | 没有真实接收端持久去重运行证据 | [未决清单](../deliveries/P02A_A022_OPEN_ISSUES.md) | BLOCKED | 保持外部副作用关闭，等待持久化接收方案 | 需独立决策 |
| D-17 / WP-05 §7.4.1 | 候选依赖制品未核验 | JCS 官方制品、维护和 SBOM 未核验，离线替身通过 | [联合交付](../deliveries/P02A_JOINT_REMEDIATION_REPORT.md) | BLOCKED | 先审批并验证精确发行制品、传递依赖和安全状态 | 需选型 |
