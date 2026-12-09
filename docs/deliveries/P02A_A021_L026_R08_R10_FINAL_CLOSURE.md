# P02a / A-02.1｜R-08 连接安全门禁与 R-10 最小权限收口最终整改报告

- **项目**：OA Knowledge Lab（`https://github.com/zoujunh/OA-Knowledge-Lab`）
- **执行分支**：`p02/a02-1-g0-06-authorized`（PR #10，保持 Draft）
- **上一基线**：`82256869e4eaaf7a28157454eb2148ba7b93e437`（ChatGPT 审查 `pullrequestreview-6265046591`）
- **执行方**：Antigravity Pro
- **独立审查**：待 ChatGPT（03）最终复审
- **最终验收**：待项目负责人最终裁定（PR #10 保持 Draft，A-02.2 保持未启动）

---

## 一、任务 A：R-08 统一连接身份门禁最终闭环

### 1.1 `LabIdentityGuard` 精确会话契约修订
- 引入显式 `SessionContract`（`expectedUser`、`expectedSchema`、`expectedTimeZone`、`expectedCharset`、`expectedCollation`、`expectedIsolation`、`requiredSqlModes`），严格要求全部 6 项 `sql_mode`（`ONLY_FULL_GROUP_BY`, `STRICT_TRANS_TABLES`, `NO_ZERO_IN_DATE`, `NO_ZERO_DATE`, `ERROR_FOR_DIVISION_BY_ZERO`, `NO_ENGINE_SUBSTITUTION`）、精确 `time_zone='+00:00'`、精确 `charset='utf8mb4'`、精确 `collation='utf8mb4_0900_ai_ci'`、`isolation='REPEATABLE-READ'`、`GLOBAL/SESSION.foreign_key_checks=1`、`DATABASE()`（含无库连接 `null`）、固定 CA/TLS `VERIFY_IDENTITY`、`Ssl_cipher`、版本、UUID、端口、主机及 datadir。
- 严格 fail-closed 顺序：**全部断言通过后才打印 `identity_guard=PASS`**；任何属性不匹配立即抛出 `IDENTITY_GUARD_FAIL:<reason>` 并关闭/淘汰连接，漂移连接不再先输出 `identity_guard=PASS`。

### 1.2 已建立安全连接上的 R-08 负向回归结果（`FINAL_R08_R10_VERIFY.log`）
| 测试项 | 触发方式 | 实际结果 |
|---|---|---|
| 错误预期 schema | 在已连接 `oa_knowledge_lab_a021` 的会话上调用 Guard 预期 `oa_knowledge_lab_a021_restore` | Guard 自身拒绝：`IDENTITY_GUARD_FAIL:schema-mismatch` |
| 字符集漂移 | `SET NAMES latin1` 后调用 Guard | Guard 拒绝：`IDENTITY_GUARD_FAIL:charset-mismatch` |
| 排序规则漂移 | `SET SESSION collation_connection = 'utf8mb4_general_ci'` 后调用 Guard | Guard 拒绝：`IDENTITY_GUARD_FAIL:collation-mismatch` |
| SQL mode 漂移 | `SET SESSION sql_mode = ''` 后调用 Guard | Guard 拒绝：`IDENTITY_GUARD_FAIL:sql-mode-mismatch` |
| FK checks 漂移 | `SET SESSION foreign_key_checks = 0` 后调用 Guard | Guard 拒绝：`IDENTITY_GUARD_FAIL:fk-checks-disabled` |
| HikariCP 时区漂移淘汰 | `+01:00` 漂移后直接拒绝（无 `PASS` 输出），淘汰 `session=65`，重建 `session=66` 通过 | PASS |

### 1.3 物理字典 Script Tokenizer 与会话参数补强
- `backend/db/reconcile-physical-dictionary.mjs` 的 `canonicalizeExpr` 已增加连续偏移校验（`m.index === lastIndex` 且 `lastIndex === s.length`），遇到任何未知字符立即报错而非静默跳过；同时补齐 `time_zone`、`charset_server`、`charset_connection`、`collation_server`、`collation_connection` 核验。
- `backend/db/reconcile-physical-dictionary.test.mjs` 新增第 18 项未知字符负向测试，**18/18 PASS**。

---

## 二、任务 B：R-10 最小权限最终收口

### 2.1 收口前后权限矩阵与 `SHOW GRANTS` 对比
| 角色 | 收口前权限（`ROLE_GRANTS_AND_ZERO_RESIDUAL.json`） | 收口执行动作（`PERMISSION_LOCKDOWN.log`） | 收口后状态（`POST_LOCKDOWN_GRANTS_AND_VERIFY.json`） |
|---|---|---|---|
| `oa_a021_bootstrap` | `GRANT USAGE ON *.*` | 保持不变 | `GRANT USAGE ON *.*` |
| `oa_a021_provisioner` | `CREATE USER ON *.*` + `oa_knowledge_lab.* WITH GRANT OPTION` | 回收 `oa_knowledge_lab.*` 全部权限及 `GRANT OPTION` | 仅保留 `CREATE USER ON *.*` |
| `oa_a021_migrator` | `oa_knowledge_lab.*` / `_a021.*` / `_a021_restore.*` DDL+SELECT | 回收全部三个 schema 权限并 `ACCOUNT LOCK` | **迁移窗口关闭**（登录拒绝 `errno=3118`） |
| `oa_a021_app` | `oa_knowledge_lab.*` / `_a021.*` / `_a021_restore.*` DML | 回收 `oa_knowledge_lab.*` 与 `oa_knowledge_lab_a021_restore.*` 全部权限 | **仅保留 `oa_knowledge_lab_a021.*` 的 `SELECT, INSERT, UPDATE, DELETE`** |
| `oa_a021_observer` | `oa_knowledge_lab.*` / `_a021.*` / `_a021_restore.*` `SELECT` | 保持只读鉴证能力 | 仅保留三库只读 `SELECT` |

### 2.2 收口后实库正反向验证结果
- `oa_a021_migrator` 登录：`errno=3118` 拒绝（迁移窗口已关闭）。
- `oa_a021_app` 访问 `oa_knowledge_lab`（58 表失败现场）：`SELECT`/`INSERT`/`CREATE TABLE` 均 `errno=1142` 拒绝。
- `oa_a021_app` 访问 `oa_knowledge_lab_a021_restore`（恢复目标）：`SELECT`/`INSERT`/`CREATE TABLE` 均 `errno=1142` 拒绝。
- `oa_a021_app` 访问 `oa_knowledge_lab_a021`（正式运行目标）：受控事务内 `INSERT`+`SELECT` 通过并全量 `ROLLBACK`；`CREATE TABLE` `errno=1142` 拒绝。
- `oa_a021_observer` 写拒绝：`INSERT` 返回 `errno=1142` 拒绝。

---

## 三、最终保护性核验与构建说明

1. **三库结构与零残留**：`oa_knowledge_lab`（58 表 / 0 FK）、`oa_knowledge_lab_a021`（63 表 / 129 FK / 全部 63 表 0 行）、`oa_knowledge_lab_a021_restore`（63 表 / 129 FK / 全部 63 表 0 行）完整保持。
2. **`MySQL81` 保护说明**：`MYSQL81_ENHANCED_PROTECTION.json` 中非提权 `Get-Process` 读取的 `binaryPath=null` 准确反映标准非管理员会话对跨服务进程路径的只读边界，未连接 `MySQL81`，其服务状态、配置摘要（`2274E2C7...`）、datadir 摘要（`992F4321...`）、`3306/33060` 监听与 Public 防火墙均未受影响。
3. **构建与静态回归**：本轮未修改 Java 生产源码及 `pom.xml`，复用既有 `141/141` Maven `clean verify` 证据；`verify-migrations.mjs`、`verify-migrations.test.mjs`（12/12）、`audit-mysql84-compat.mjs`、`reconcile-physical-dictionary.test.mjs`（18/18）全部通过。

---

## 四、A-02.1 最终验收申请

R-08 与 R-10 已完成最终定向闭环，现提交 **ChatGPT（03）最终独立复审及项目负责人最终验收**；PR #10 保持 Draft，不合并 `main`，不启动 A-02.2。
