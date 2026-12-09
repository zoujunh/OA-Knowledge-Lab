# P02a / A-02.1｜R-07～R-11 最终独立复审补强与验收闭环交付报告

- **项目**：OA Knowledge Lab（`https://github.com/zoujunh/OA-Knowledge-Lab`）
- **执行分支**：`p02/a02-1-g0-06-authorized`（PR #10，保持 Draft）
- **上一基线**：`672627f4d5c49cc3a463c268816787d548ad0347`（ChatGPT 审查 `pullrequestreview-6264861041`：`PASS WITH CONDITIONS`，提出 R-07～R-11）
- **执行方**：Antigravity Pro
- **独立审查**：待 ChatGPT（03）最终复审
- **最终验收**：待项目负责人最终裁定（PR #10 保持 Draft，A-02.2 保持未启动）
- **脱敏说明**：本报告及新增证据均采用 `<HOST>`、`<USER>`、`<WORKTREE_ROOT>`、`<LOCAL_AUTH_ROOT>`、`<LAB_BACKUP_ROOT>` 占位符，不含凭据、私钥或本机个人目录明文。

---

## 一、R-07～R-11 整改对账表

| 编号 | 级别 | 补强内容 | 关键产物与回归结果 | 状态 |
|---|---|---|---|---|
| **R-07** | P1 | 完整物理数据字典对账工具正式化与 17 项变异测试 | `backend/db/reconcile-physical-dictionary.mjs` + `.test.mjs`；主目标与恢复目标 `63` 表 / `604` 列全部属性（类型、`IS_NULLABLE`、`COLUMN_DEFAULT`、字符集、排序规则、173 显式键 `SUB_PART`/`INDEX_TYPE`、85 FK 自动索引顺序与支撑关系、129 FK `CONSTRAINT_SCHEMA`/`REFERENCED_TABLE_SCHEMA`/真实父键唯一性/`RESTRICT`、220 `CHECK_CLAUSE` AST 等价与 `ENFORCED=YES`、4 `STORED` 生成列表达式、WP-02 物理参数）**零差异**；17/17 正反向变异测试 PASS | **CLOSED** |
| **R-08** | P1 | 统一逐物理连接身份门禁 `LabIdentityGuard` | `executed-tooling/LabIdentityGuard.java.txt`；在任何 SQL/字典查询/权限检查/HikariCP/恢复前强制校验固定 CA SHA-256、TLS `VERIFY_IDENTITY`、`Ssl_cipher`、版本、UUID、主机、端口、datadir、16 KiB、`DATABASE()`（含无库连接 `<none>`）、`CURRENT_USER()`、`sql_mode`、隔离级别及 `FOREIGN_KEY_CHECKS=1`；负向错误 schema 拒连 PASS；HikariCP 漂移淘汰（session 48 -> 49）PASS | **CLOSED** |
| **R-09** | P1 | 备份恢复能力边界明确与安全护栏补强 | `executed-tooling/L026PhaseHRestoreHardened.java.txt`；明确记录 **`EMPTY-SCHEMA BACKUP AND STRUCTURAL RESTORE`**（源与恢复目标 63 表均 0 行数据，dump 含 0 条 `INSERT`/`REPLACE`/`LOAD DATA`）；新增预期 SHA-256 校验、禁止执行 `FOREIGN_KEY_CHECKS=0`、拒绝 `INSERT`/`USE`/`DROP DATABASE`/未知语句，正反向 5/5 测试 + 实库恢复目标身份验证 PASS | **CLOSED** |
| **R-10** | P2 | 全表零残留完整核验与五角色最小权限 `SHOW GRANTS` | `ROLE_GRANTS_AND_ZERO_RESIDUAL.json`；对 `oa_knowledge_lab_a021` 与 `oa_knowledge_lab_a021_restore` **全部 63 张表**逐表执行 `COUNT(*)=0` 验证（0 非空表、0 残留探针对象）；采集 `bootstrap`/`provisioner`/`migrator`/`app`/`observer` 实际 `SHOW GRANTS`，确认最小权限与 `MySQL81`/正式 OA 零交集 | **CLOSED** |
| **R-11** | P2 | 证据脱敏、Group A/B 分组 SHA-256 清单与 `MySQL81`/58 表保护 | `MYSQL81_ENHANCED_PROTECTION.json` + `SHA256SUMS.txt`（Group A 26 项 GitHub 可重算 + Group B 4 项本机受控核验）；`MySQL81` 配置/datadir 摘要、PID、3306/33060 监听及 Public 防火墙保持未变；`oa_knowledge_lab` 仍为 58 表 / 0 FK | **CLOSED** |

---

## 二、R-07 完整物理字典对账与变异测试结果

1. **主目标与恢复目标重对账**（[DICTIONARY_RECONCILIATION.json](../../experiments/evidence/p02a-a021-l026-remediation/DICTIONARY_RECONCILIATION.json) · [DICTIONARY_RECONCILIATION_RESTORE.json](../../experiments/evidence/p02a-a021-l026-remediation/DICTIONARY_RECONCILIATION_RESTORE.json)）：
   - `oa_knowledge_lab_a021`：`63` 表、`604` 列、`173` 显式键、`85` FK 自动支撑索引、`129` FK（`59` 复合）、`220` CHECK、`4` STORED 生成列，`diffs = []`。
   - `oa_knowledge_lab_a021_restore`：`63` 表、`604` 列、`173` 显式键、`85` FK 自动支撑索引、`129` FK（`59` 复合）、`220` CHECK、`4` STORED 生成列，`diffs = []`。
2. **17 项正反向变异测试**（[RECONCILE_DICTIONARY_TEST.log](../../experiments/evidence/p02a-a021-l026-remediation/RECONCILE_DICTIONARY_TEST.log)）：
   - 覆盖列类型、`IS_NULLABLE`、`COLUMN_DEFAULT`、列字符集、排序规则、CHECK 运算符、CHECK 边界值、CHECK `ENFORCED=NO`、生成列表达式、索引列顺序、`SUB_PART` 前缀、FK 引用 schema、FK 父键非唯一、缺失对象及多余索引，**17/17 PASS**。

---

## 三、R-08 / R-09 / R-10 / R-11 实测结果摘要

1. **R-08 统一连接门禁回归**（[R08_R10_IDENTITY_AND_RESIDUAL.log](../../experiments/evidence/p02a-a021-l026-remediation/R08_R10_IDENTITY_AND_RESIDUAL.log)）：
   - 错误预期 schema 拒连 PASS；`observer`（`oa_knowledge_lab_a021` / `oa_knowledge_lab_a021_restore` / `oa_knowledge_lab`）、`app` HikariCP（漂移淘汰 `session=48` -> `session=49`）、`bootstrap`/`provisioner`（无库 `<none>`）及 `migrator`（`oa_knowledge_lab_a021`）全部通过 `LabIdentityGuard`。
2. **R-09 空结构备份与恢复边界**（[RESTORE_HARDENING_TEST.log](../../experiments/evidence/p02a-a021-l026-remediation/RESTORE_HARDENING_TEST.log)）：
   - 明确声明本次备份恢复范围为 **`EMPTY-SCHEMA BACKUP AND STRUCTURAL RESTORE`**（非任意非空业务数据灾难恢复验证）。
   - 备份 SHA-256 `8F1B05CE104CDCDF980371ADD0D3DA3FB85C51CB73F95E2EC68780235218B8F9` 核验通过；SHA 错配、注入 `INSERT`、注入 `USE`、未知 `CREATE VIEW` 均被拒绝。
3. **R-10 全表零残留与五角色权限清单**（[ROLE_GRANTS_AND_ZERO_RESIDUAL.json](../../experiments/evidence/p02a-a021-l026-remediation/ROLE_GRANTS_AND_ZERO_RESIDUAL.json)）：
   - 主目标与恢复目标 `63/63` 表逐表 `COUNT(*)=0`，无 `__l026_perm_probe` 残留；原失败现场 `oa_knowledge_lab` 保持 `58` 表 / `0` FK。
   - 五角色 `SHOW GRANTS` 与批准边界一致；`oa_a021_app` 仅限 DML，`oa_a021_observer` 仅限 `SELECT`。
4. **R-11 保护性回归与构建说明**（[MYSQL81_ENHANCED_PROTECTION.json](../../experiments/evidence/p02a-a021-l026-remediation/MYSQL81_ENHANCED_PROTECTION.json)）：
   - `MySQL81` 未连接（`sqlConnected=false`），配置 SHA-256 `2274E2C7...`、datadir SHA-256 `992F4321...`、监听 `3306/33060`（PID `9112`）与 Public 防火墙（`Enabled=1`, `DefaultInbound=4 Block`）保持完整。
   - 本轮未修改任何 Java 生产代码或 `pom.xml`，沿用既已通过的 `141/141` Maven `clean verify` 构建证据（`lab-backend-0.1.0.jar` SHA-256 `90083B7400D6F55D56EB9FF99279A944BBB6B833FE6A5A893256C67C3BEFE7F7`），并完成全部静态校验与新增测试回归。
   - 完整摘要见 [SHA256SUMS.txt](../../experiments/evidence/p02a-a021-l026-remediation/SHA256SUMS.txt)（Group A 26 项可从 GitHub Commit 独立重算；Group B 4 项为本机受控核验制品）。

---

## 四、A-02.1 最终验收申请

R-07～R-11 五项复审意见已全部关闭，A-02.1 全部 22 项退出条件及本轮补强证据已齐备，现正式提交 **ChatGPT（03）最终独立复审及项目负责人最终验收**。在正式验收通过前，PR #10 保持 Draft，A-02.2 不启动。
