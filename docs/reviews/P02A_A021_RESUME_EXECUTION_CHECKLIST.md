# P02a / A-02.1｜Codex 额度恢复后续执行统一检查清单

`[Antigravity Pro / 续执行准备] [P02a / A-02.1] [6c4f6edc960066f06e605a59150cffd4c3260983]`

> **说明**：本清单专为 Codex Plus 恢复额度后的 A-02.1 续执行准备，**不重复**已完成的 Windows 宿主诊断、MySQL 8.4.13 安装、服务 SID/ACL 加固及 `MySQL81` 保护性检查。所有真实数据库操作仅在 Codex 恢复且按批准恢复路径推进时执行。

---

## 续执行 11 步统一清单

| 序号 | 检查阶段 | 具体核验与执行动作 | 预期通过标准（Exit Gate） |
|---:|---|---|---|
| **1** | **补丁批准与版本化** | 1. 经负责人批准并由 ChatGPT 复核 `DB-04` 最小补丁（仅第 195–196 行 `` `rank` `` 加反引号）。<br>2. 同步确认 `backend/db/verify-migrations.mjs` 对反引号的静态校验处理。<br>3. 重新运行 `node backend/db/verify-migrations.mjs` 并记录新 SHA-256。 | 补丁已版本化提交；`verify-migrations.mjs` 退出码 `0`；新 `DB-04` SHA-256 已登记。 |
| **2** | **恢复目标身份核验** | 1. 按批准的恢复方案（方案 C 独立恢复目标或方案 A 新建空 schema）完成目标初始化。<br>2. 以 `oa_a021_migrator` 与 `oa_a021_observer` 分别执行同会话指纹核验（`@@version=8.4.13`、`@@server_uuid`、`@@port=3307`、`DATABASE()`、`CURRENT_USER()`、`time_zone=+00:00`、`utf8mb4_0900_bin`、`fk_global=1`、`fk_session=1`）。 | 目标为空 schema（0 表）；双账号同会话指纹 `PASS`；原失败现场按要求保留。 |
| **3** | **九份迁移完整执行** | 按 `DB-00`→`DB-01`→`DB-02`→`DB-03`→`DB-04`→`DB-05`→`FK-01`→`FK-02`→`FK-03` 严格顺序逐语句执行全部 9 份文件（共 `63 + 129 = 192` 条 DDL），全程保持 `FOREIGN_KEY_CHECKS = 1`。 | 9/9 文件全部成功；`REAL_MIGRATION_EXECUTION` 退出码 `0`；零错误跳过。 |
| **4** | **63 张表实际结构对账** | 使用只读鉴证连接 `oa_a021_observer` 查询 `INFORMATION_SCHEMA.TABLES` 与 `COLUMNS`，核对表数量、表名、引擎 `InnoDB`、行格式 `Dynamic`、默认排序规则 `utf8mb4_0900_bin`。 | `tables = 63`（含 7 张辅助表），100% 匹配 WP-02 V0.2 R1。 |
| **5** | **129 条外键与 59 条复合外键核验** | 查询 `INFORMATION_SCHEMA.REFERENTIAL_CONSTRAINTS` 与 `KEY_COLUMN_USAGE`，逐条核对外键总数、复合外键数、`DELETE_RULE=RESTRICT`、`UPDATE_RULE=RESTRICT` 及列顺序（含 `FK-03` 的 `fk_53_2` 引用 `audit_event` 生成列）。 | `fk_total = 129`、`composite_fk = 59`、全部 `RESTRICT`、列序 100% 匹配 WP-07 附录 A。 |
| **6** | **173 个显式键条目与 4 个生成列核验** | 查询 `INFORMATION_SCHEMA.STATISTICS`、`TABLE_CONSTRAINTS` 与 `COLUMNS.GENERATION_EXPRESSION`，核对 63 PK + 73 UK + 37 KEY、`220` 个 `CHECK` 约束及 4 个 `STORED` 生成列（`active_document_version_id`、`current_processing_record_id`、`outcome_record_id`、`outcome_attempt_id`）。 | 173 显式键条目、220 CHECK、4 STORED 生成列全部实库匹配。 |
| **7** | **真实约束拒绝测试** | 在隔离测试事务/回滚或专用测试数据后清理的前提下，实库触发并留证：`retrieval_candidate` 的 `ck_50_1`/`ck_50_2`（`rank=0` 及超 `9007199254740991` 拒绝）、代表性 `FK RESTRICT` 拒绝、`UNIQUE KEY` 拒绝、生成列不可直接写入拒绝。 | 全部负向约束均由 MySQL 8.4.13 真实报错拒绝，且留存 SQLSTATE/errno 原始日志。 |
| **8** | **应用账号 DDL 拒绝测试** | 使用 `oa_a021_app` 尝试执行 `CREATE TABLE` / `ALTER TABLE` / `DROP TABLE` 及越权访问 `mysql.user`。 | 全部被 MySQL 8.4.13 拒绝（`sqlstate=42000, errno=1142`），留存原始拒绝证据。 |
| **9** | **JDBC 真实接线剩余问题** | 复核 `HikariCP 5.0.1` + `Connector/J 26.10.0` 同会话身份核验器与漂移淘汰（如时区/字符集/isolation 漂移）在完整 63 表目标上的表现；确认应用主启动路径仍保持关闭，不提前开启 A-02.2 业务写入。 | 连接池漂移淘汰与替换连接再核验 `PASS`；应用入口仍受控隔离。 |
| **10** | **备份及独立恢复验证** | 在完整 63 表/129 FK 落盘后执行真实备份，记录备份制品 SHA-256；使用该备份恢复至独立验证目标并用 `oa_a021_observer` 复核 `63 / 129 / 59 / 173 / 4 / 220` 字典计数一致。 | 备份 SHA-256 留证；独立恢复目标全量字典核验 100% 一致。 |
| **11** | **最终构建回归与证据归档** | 在最终源码树执行 `mvn clean verify`（确认无未授权变更），更新 `SHA256SUMS.txt`、执行日志、字典 TSV 与 `P02A_A021_CONSOLIDATED_EXECUTION_DELIVERY.md`，提交至执行分支供 ChatGPT 独立复审与负责人验收。 | Maven 构建全绿；全部交付与原始证据 SHA-256 一致；交由 ChatGPT 复审。 |
