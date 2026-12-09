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
