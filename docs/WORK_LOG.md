# OA Knowledge Lab 工作日志

## 2026-12-08｜P02a / A-02.1 执行前置

[Codex Plus/执行记录] [P02a / A-02.1] [fbbe2cd5219152fcdcc9b1eab618ce14899845bf]

- 回读 PR #7～#10、九份迁移和八份适用规格。核验 L-025 与 PR #10 原 Base。
- 执行 Windows、现有服务、端口和 SCM 只读盘点。CONNECT 成功，CREATE_SERVICE 返回 Win32 5。
- 核验现有 Maven 3.9.9 归档摘要，使用 JDK 17.0.12 离线构建两次，136 项通过，Boot JAR 摘要一致。
- 九份冻结 SQL 静态对账通过。实际安装、连库、DDL/DML、字典验收和备份恢复 Not Run。缺少受支持且有服务权限的目标环境及获批 JDBC/连接池接入。
- [执行交付](deliveries/P02A_A021_FINAL_DELIVERY.md) · [脱敏原始证据](../experiments/evidence/p02a-a021-preflight/READ_ONLY_PREFLIGHT.md)


## 2026-12-08｜P02a / A-02.1 续执行

[Codex Plus/执行记录] [P02a / A-02.1] [794155352f46c487a7a401e57792f37bd5d9f393]

- 取证 MySQL84Lab 已运行，SCM 服务、子进程和端口关联成立。复核通配、X 协议、防火墙有效策略、共用服务主体与权限拒绝，暂停实库操作。
- `d5b759c45565a2b5a5d1292feb7349b6bf6b53c1` 实施独立 JDBC 来源、物理连接核验及借出拒绝淘汰候选，离线 Maven verify 退出 0，141 项测试通过。
- SQL 连接 0，迁移 0/9。真实字典、约束拒绝、身份漂移和备份恢复 Not Run。[交付](deliveries/P02A_A021_FINAL_DELIVERY.md)

## 2026-12-09｜P02a / A-02.1 Windows 升级后专项复核

[Codex Plus/只读取证与离线验证] [P02a / A-02.1 ENV-01～15] [12f326a305f650dda86263ff175b6e9f3ff0bdeb]

- 核验 PR #10 固定输入与九份 SQL；仅在干净隔离工作树运行离线 clean verify，141 项通过。
- 本机当前仍为 Enterprise 21H2 22000.2176。两套 MySQL 均停止，Lab 配置、主体和防火墙未达到门禁，未进入实库流程。
- 输出 ENV-01～15 证据及原生/WSL/VM 路线比较；P1-02、D-17、相关 G0 和 API-10 保持现有状态。等待独立复审。[交付](deliveries/P02A_POST_OS_UPGRADE_ENVIRONMENT_REASSESSMENT.md)

## 2026-12-10｜P02a / A-02.1 L-026 集中整改与实库验收交付

[Antigravity Pro/临时接管执行] [P02a / A-02.1] [L-026]

- 接续 Phase A（`826ef3a1de591872732620ad5bc2eff41a35b016`），完成 R-05（反引号内部空白严格校验 + 12/12 正反向回归）与 R-06（未知列类型拒绝对 0 字节静默放行 + 实库 262 保留字 100% 对齐）。
- 完成一次性 UAC 提权暂存公共 CA/空恢复点及受控 `root` 安全输入窗口建库授权（采用 D3 备选方案 A：`oa_knowledge_lab_a021`、`oa_knowledge_lab_a021_restore`，完整保留 `oa_knowledge_lab` 58 表失败现场）。
- 完成 9/9 迁移（192/192 DDL，`FOREIGN_KEY_CHECKS=1`）、63/129/59/173/220/4 物理字典零差异对账（含 85 FK 自动支撑索引）、HikariCP 漂移淘汰、RANK 边界与物理约束/权限负向测试、`mysqldump` 备份及 `FOREIGN_KEY_CHECKS=1` 独立恢复对账、最终 `mvn clean verify`（141/141 PASS）及 `MySQL81` 保护核验。
- 等待 ChatGPT（03）独立审查及项目负责人最终验收，PR #10 保持 Draft。[最终集中交付报告](deliveries/P02A_A021_L026_FINAL_CONSOLIDATED_DELIVERY.md)

## 2026-12-10｜P02a / A-02.1 R-07～R-11 补强闭环

[Antigravity Pro/执行记录] [P02a / A-02.1] [L-026 R-07～R-11]

- 基于 `672627f4d5c49cc3a463c268816787d548ad0347` 完成 R-07（全物理属性逐项对账脚本与 17/17 变异测试）、R-08（`LabIdentityGuard` 统一连接门禁与 HikariCP 回归）、R-09（`EMPTY-SCHEMA BACKUP AND STRUCTURAL RESTORE` 边界确认与恢复护栏 5/5 测试）、R-10（全 63 表零残留与五角色 `SHOW GRANTS`）、R-11（脱敏占位符、Group A/B `SHA256SUMS.txt` 与 `MySQL81` 增强保护核验）。
- 提交 ChatGPT（03）最终独立复审及项目负责人最终验收；PR #10 保持 Draft，A-02.2 未启动。[R-07～R-11 补强交付报告](deliveries/P02A_A021_L026_R07_R11_REMEDIATION_DELIVERY.md)

## 2026-12-10｜P02a / A-02.1 R-08 与 R-10 最终定向整改

[Antigravity Pro/执行记录] [P02a / A-02.1] [L-026 R-08/R-10]

- 完成 `LabIdentityGuard` 精确会话契约与 fail-closed 负向验证（错误 schema、latin1 字符集、排序规则、SQL mode、FK checks 禁用及 HikariCP `+01:00` 漂移均直接拒绝），并补强 `reconcile-physical-dictionary.mjs` tokenizer 未知字符拒绝（18/18 PASS）。
- 完成 R-10 最小权限收口（`provisioner` 回收旧库、`app` 仅留 `oa_knowledge_lab_a021.*` DML、`migrator` 回收三库并 `ACCOUNT LOCK`），三库结构与全表零残留完整保持。
- 提交 ChatGPT（03）最终独立复审及项目负责人最终验收；PR #10 保持 Draft，A-02.2 未启动。[R-08/R-10 最终闭环报告](deliveries/P02A_A021_L026_R08_R10_FINAL_CLOSURE.md)

## 2026-12-10｜L-027 A-02.1 正式验收与 A-02.2 授权

[负责人决定 / ChatGPT 03 归档] [579b272dea6a3c40b688025c2495d5fe86b9234e]

- 负责人接受最终独立审查及 RR-01～05，A-02.1 限定范围正式验收；决策 L-027，归档提交 `ced3685a42711a5791e696f15cc107f4add34d07`。
- PR #10 保持 Draft/Open，不合并；A-02.1 临时接管结束，A-02.2 按 WP-07 §5.3、§5.4、§8.1 获准实施。尚未执行新任务，不宣称真实事务或接收端去重通过。
- 本轮仅更新管理文档，无源码或数据库操作。

## 2026-12-10｜A-02.2 首轮交付、专项复审与 L-028 批准

[负责人决定 / ChatGPT 02/03 归档]

- PR #13 实施 `3b3b794bbd9f1d398dff1f9d2efe9332422f486a`：真实JDBC及事务运行证据、143/143测试；P1-02和完整RACE-15-D仍BLOCKED，独立审查6266015205。
- Antigravity五份专项设计 `80106b3f778a7bf06558bd4314947dc7659b5860`，独立设计复审7560607394，20项新验收NOT RUN。
- 负责人批准L-028 D01～D12及D-R01～D-R08，决策提交 `9c63841150de34211a585faf93ac246b1043de24`；Codex主责增量规格、DB-06、Inbox及实库闭环。历史63表和A-02.1保护对象保持原样。本轮归档仅管理文档，无源码或数据库操作。

## 2026-12-10｜L-028 实施与阶段证据

[Codex Plus / 后端实施与验证] [P02a / A-02.2] [e34d95be773ed15fe95f29b01c39c684babce906]

独立 schema 执行 193 条 DDL，扩展物理字典零差异。实际 Inbox 事务、提交回执代理故障、发送租约重投、四连接发布交错子场景和限定非空恢复已取证。clean verify 157 通过、2 跳过。完整 RACE-15-D、剩余接收矩阵及负责人验收仍未完成。

### L-028 接收补测

[Codex Plus / 后端实施与验证] [P02a / A-02.2] [5af17327e948cdba716d46804184fb3c388b3304]

真实 CONFLICT、收件后回滚、接收 1205 重试耗尽、独立 JVM 恢复读回通过。最终 clean verify 为 161 通过、2 跳过。完整退出状态保持 BLOCKED。

## 2026-12-10｜A-02.2 L-028 续执行

[Codex Plus / 后端实施与验证] [P02a / A-02.2] [ce28df8f6d603a3eaad653bc053060326544b0eb]

新增非空来源快照、真实 InnoDB 交错和同场景重投证据。完成接收 1213、实际目标/非目标 1062、提交未知无终态和真实权限收口。实库构建 166 通过、2 跳过。服务停止后离线构建 144 通过、27 跳过。完整领域验收继续 BLOCKED。
