# P02a / A-02.1｜L-026 集中整改、隔离恢复与真实 MySQL 8.4 验收最终交付报告

- **项目**：OA Knowledge Lab（`https://github.com/zoujunh/OA-Knowledge-Lab`）
- **阶段与任务**：P02a / A-02.1（依据 L-025、L-026）
- **执行分支**：`p02/a02-1-g0-06-authorized`（PR #10，保持 Draft）
- **临时接管执行方**：Antigravity Pro（接续 Codex Plus 额度耗尽后与 Phase A `826ef3a1de591872732620ad5bc2eff41a35b016` 之后全部剩余工作）
- **独立审查**：待 ChatGPT（03）独立技术复审
- **最终验收**：待项目负责人最终裁定（本报告不宣称已通过独立审查或负责人最终验收；A-02.2 保持未启动）

---

## 一、L-026 批准执行追踪与临时接管说明

1. **前置基线**：
   - Codex 实库失败基线：`6c4f6edc960066f06e605a59150cffd4c3260983`（`oa_knowledge_lab` 落盘 58 表，DB-04 第 10 条 `retrieval_candidate` 因 `RANK` 保留字报 `errno=1064 / SQLSTATE=42000`）。
   - Antigravity 兼容性研究基线：`c391e8166dec693c9bc4b7b34d82d8a7b13eae79`（5 份研究报告，ChatGPT 静态复审 `PASS WITH CONDITIONS`）。
   - L-026 正式批准基线：`4e44d9e77a5d0c3de67e8960a1cf46480ccd6dbf`（批准 D1～D4）。
   - Phase A 实施基线：`826ef3a1de591872732620ad5bc2eff41a35b016`（ChatGPT Phase A 审查 `PASS WITH CONDITIONS`，提出 R-05 与 R-06 两项集中补强）。
2. **本轮集中完成范围**：R-05、R-06 静态补强 + 一次性 UAC 权限解阻 + 受控本机 `root` 安全输入窗口建库授权 + Phase C～J 全部真实数据库迁移、物理字典逐项对账、真实约束与权限拒绝测试、迁移后备份与 `FOREIGN_KEY_CHECKS=1` 独立恢复及最终 `mvn clean verify`。

---

## 二、DB-04 兼容性修订与 Blob / SHA-256 对账（D1）

仅修改 `backend/db/migrations/DB-04__retrieval_and_run.sql` 第 195–196 行两个 `CHECK` 中的 `rank` 反引号引用；其余 8 份迁移 SQL、列名、类型、约束名、边界值及业务语义零变更。

| 对象 | 状态 | Git Blob / SHA-256 |
|---|---|---|
| `DB-04__retrieval_and_run.sql`（旧） | 历史原件 | Blob `9bb05956ba45b913d63cc04844d241dd42cabf27` · SHA-256 `C740011140A1F447E513C73567FD5BFA6AFDC934606F2E44C5924999023621C5` |
| `DB-04__retrieval_and_run.sql`（新） | L-026 修订 | Blob `16fb93b5e3fee2cc74cc53dcfd4b4d7b0f523d31` · SHA-256 `C7C36331DFBCCBF7B9CD3638D52A37A98ED4EC05656A28AF6985A7CEF0BF73C0` |
| 其余 8 份迁移 SQL | 保持原样 | 由 `verify-migrations.test.mjs` 第 10 项全量校验 SHA-256 一致，零变更 |

精确 diff：
```diff
-  CONSTRAINT ck_50_1 CHECK (rank <= 9007199254740991),
-  CONSTRAINT ck_50_2 CHECK (rank>0),
+  CONSTRAINT ck_50_1 CHECK (`rank` <= 9007199254740991),
+  CONSTRAINT ck_50_2 CHECK (`rank`>0),
```

---

## 三、R-05 / R-06 补强与最终静态回归结果（D2）

1. **R-05（`backend/db/verify-migrations.mjs` + `verify-migrations.test.mjs`）**：
   - 将 `norm(s)` 修订为 `s.replaceAll(/(`[^`]*`)|\s+/g, (m, q) => q ?? '')`，仅归一化反引号外部空白，严格保留反引号内部空白；`` ` rank` ``、`` `rank ` ``、`` `r ank` `` 均会被拒绝。
   - 在 `verify-migrations.test.mjs` 中新增变异生效断言（`assert.notEqual(next, prev)`）及预期错误正则匹配（`/must use approved backtick-quoted rank/` 等），共 12 项正反向测试 + 8 份 SQL SHA-256 校验，**12/12 + SHA-256 全部 PASS**（退出码 `0`）。
2. **R-06（`backend/db/audit-mysql84-compat.mjs`）**：
   - 明确记录保留字来源与版本（`MySQL 8.4.13 INFORMATION_SCHEMA.KEYWORDS (RESERVED=1, 262 words)`）与静态扫描免责声明（仅辅助正则扫描，非完整 MySQL SQL 解析器）。
   - 修复未知列类型静默按 `0` 字节放行漏洞：未知类型直接抛错；显式不可索引大字段（如 `MEDIUMBLOB`/`LONGTEXT`/`JSON`）返回 `null`，若出现在索引定义中则直接断言失败。
   - Phase F 实库交叉核验确认：实库 `MySQL 8.4.13` `INFORMATION_SCHEMA.KEYWORDS WHERE RESERVED=1` 共 `262` 词，补充 `TABLESAMPLE` 后与静态脚本 `MYSQL84_RESERVED`（`262` 词）**100% 对齐**（`missing=[]`, `extra=[]`）。
   - 最终运行：`220` CHECK、`4` STORED 生成列、`173` 显式键（`63` PK / `73` UK / `37` KEY，最大索引键 `2184` 字节 <= `3072`）、`129` FK、`0` 未引用保留字，退出码 `0`。

---

## 四、一次性权限解阻与隔离恢复目标登记（Phase C / D）

1. **一次性 UAC 提权解阻（`ADMIN_UNBLOCK_EVIDENCE.json`）**：
   - 通过受控一次性提权脚本（`UAC_EXIT=0`，`LAPTOP-A0AJ41O9\sakura`，`isAdministrator=true`），仅复制公共 CA 证书 `ca-cert.pem`（SHA-256 `B519B8D48F291EF335E7EF770A6B0D80C73A91BB26D46C81F037DE72C2552E31`）与空恢复点 `A021-empty-schema.sql`（SHA-256 `07DF34AB57A82399AEE12F1DD90637D56052F2FA8066E6736DF3F7A8FC54DE7F`）至受限 ACL 本地暂存目录 `C:\Users\sakura\AppData\Local\OA-A021-Local-Authorization\lab-staging`。
   - **未复制任何私钥**（`privateKeysCopied=false`），**未修改源目录 ACL**（`sourceAclsModified=false`），复制前后 SHA-256 完全一致。
2. **恢复路线决策（D3：采用备选方案 A 的精确原因）**：
   - 核验 `A021-empty-schema.sql` 内容为单条 `CREATE DATABASE `oa_knowledge_lab` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin */ /*!80016 DEFAULT ENCRYPTION='N' */;`。
   - 因 `oa_knowledge_lab` 现存 58 表失败现场必须按 C-04 完整保留，直接执行 `A021-empty-schema.sql` 会冲突或触及原失败现场，故按 L-026 D3 / C-02 启用**备选方案 A**（同实例 schema 级隔离，明确不冒称独立物理实例）。
3. **受控本机 `root` 安全输入窗口建库授权（`SCHEMA_PROVISIONING.log`）**：
   - 因既有 `oa_a021_provisioner` 仅获授 `oa_knowledge_lab.*` 权限，无法创建新 schema，故通过本机 `Read-Host -AsSecureString` 安全窗口输入 `MySQL84Lab` `root@127.0.0.1` 密码（不落盘、不回显、执行后立即关闭连接），创建两个隔离空 schema 并按最小权限授权给 `oa_a021_migrator` / `oa_a021_app` / `oa_a021_observer`：
     - 主迁移验收目标：`oa_knowledge_lab_a021`（`utf8mb4` / `utf8mb4_0900_bin`）
     - Phase H 独立恢复目标：`oa_knowledge_lab_a021_restore`（`utf8mb4` / `utf8mb4_0900_bin`）
4. **物理连接身份与 HikariCP 5.0.1 回归（`REAL_MIGRATION_EXECUTION.log`）**：
   - 全部连接使用 `sslMode=VERIFY_IDENTITY`、`fallbackToSystemTrustStore=false`、`PKCS12` 固定 CA（`TLS_AES_256_GCM_SHA384`）、`8.4.13`、`@@innodb_page_size=16384`、`@@port=3307`、`@@server_uuid` 与 `@@datadir` 摘要与登记基线一致、`FOREIGN_KEY_CHECKS=1`。
   - HikariCP 5.0.1 真实连接池测试在 `oa_knowledge_lab_a021` 上验证成功：初始会话 `session=27`（`+00:00`）注入时区漂移 `+01:00` 后被立即淘汰（`business_sql=0`），重建替换连接 `session=28`（`+00:00`，TLS 正常）。

---

## 五、九份真实迁移与物理数据字典验收（Phase E / F）

1. **完整 9/9 迁移执行（`REAL_MIGRATION_EXECUTION.log`）**：
   - 在单一 `oa_a021_migrator` 物理会话（`session=29`，`FOREIGN_KEY_CHECKS=1`）上按冻结顺序完整执行 `DB-00`（16）、`DB-01`（8）、`DB-02`（12）、`DB-03`（13）、`DB-04`（11，含修订后 `retrieval_candidate`）、`DB-05`（3）、`FK-01`（102）、`FK-02`（15）、`FK-03`（12，含 `fk_53_2` 引用 `audit_event` STORED 生成列），**192/192 条规定 DDL 全部 PASS**，退出码 `0`。
2. **全量物理数据字典逐项对账（`PHYSICAL_DICTIONARY.json` + `DICTIONARY_RECONCILIATION.json`）**：
   - 使用只读鉴证账号 `oa_a021_observer` 导出并逐项比对 `oa_knowledge_lab_a021`：
     - 表：`63/63`（56 领域表 + 7 辅助表，全部 `InnoDB`、`Dynamic`、`utf8mb4_0900_bin`）
     - 列：`604/604`
     - 显式键条目：`173/173`（`63` PK + `73` UK + `37` KEY）
     - MySQL FK 自动支撑索引：**单独登记 `85` 个**（物理总索引 `258 = 173 + 85`，无缺失显式键、无未解释索引）
     - 外键：`129/129`（含 `59/59` 复合外键），全部 `DELETE_RULE=RESTRICT` / `UPDATE_RULE=RESTRICT` 且父键唯一
     - CHECK：`220/220`（全部 `ENFORCED=YES`）
     - STORED 生成列：`4/4`
     - 结构差异：`diffs = []`（零差异）

---

## 六、真实约束拒绝与最小权限负向测试（Phase G）

证据见 `PHASE_G_CONSTRAINT_AND_PERMISSION_TESTS.log`（测试在单一 `autocommit=false` 事务内完成并全量 `ROLLBACK`，`zero_residual_rows_verified=PASS`）：

- **RANK 边界专项（`retrieval_candidate`）**：
  - `rank = 1`：PASS（允许插入）
  - `rank = 9007199254740991`：PASS（允许插入）
  - `rank = 0`：REJECTED（`SQLSTATE=HY000`, `errno=3819`, `Check constraint 'ck_50_2' is violated.`）
  - `rank = 9007199254740992`：REJECTED（`SQLSTATE=HY000`, `errno=3819`, `Check constraint 'ck_50_1' is violated.`）
- **其他物理约束**：
  - PK 重复 / UK 重复：`errno=1062` (`SQLSTATE=23000`) 拒绝
  - FK 缺失父键 (`fk_48_1`)：`errno=1452` (`SQLSTATE=23000`) 拒绝
  - 复合 FK 跨对错配 (`fk_34_1` `(wiki_page_id, topic_key)`)：`errno=1452` (`SQLSTATE=23000`) 拒绝
  - 父键 `RESTRICT` 删除拒绝 (`fk_13_1`)：`errno=1451` (`SQLSTATE=23000`) 拒绝
  - `STORED` 生成列直接写入 (`audit_event.outcome_record_id`)：`errno=3105` (`SQLSTATE=HY000`) 拒绝
  - `utf8mb4_0900_bin` `NO PAD` 尾空格语义：`'nopad'` 与 `'nopad '` 作为独立 `principal_key` 均被接受
- **最小权限负向测试（专用不存在对象 `__l026_perm_probe`，不触及 63 张表）**：
  - `oa_a021_app` 执行 `CREATE TABLE` / `ALTER TABLE` / `DROP TABLE` / `SELECT ... FROM mysql.user`：4/4 返回 `errno=1142` (`SQLSTATE=42000`) 拒绝
  - `oa_a021_observer` 执行 `INSERT` / `CREATE TABLE` / `DROP TABLE`：3/3 返回 `errno=1142` (`SQLSTATE=42000`) 拒绝

---

## 七、迁移后备份与独立目标恢复验收（Phase H）

证据见 `PHASE_H_BACKUP_AND_RESTORE.log`、`PHYSICAL_DICTIONARY_RESTORE.json`、`DICTIONARY_RECONCILIATION_RESTORE.json`：

1. **迁移后备份**：使用 `D:\MySql8.4\bin\mysqldump.exe`（`--ssl-mode=VERIFY_IDENTITY`，临时配置立即销毁，未提交敏感备份至 GitHub）导出 `oa_knowledge_lab_a021` 完整备份 `oa_knowledge_lab_a021_post_migration.sql`，SHA-256：`8F1B05CE104CDCDF980371ADD0D3DA3FB85C51CB73F95E2EC68780235218B8F9`。
2. **禁止 `FOREIGN_KEY_CHECKS=0` 的分阶段恢复**：检测到 `mysqldump` 默认输出含 `FOREIGN_KEY_CHECKS=0` 及按表名字母序内联外键，严格遵循 L-026 H-03 规定，从已核验备份中拆分提取 `63` 条建表语句与 `129` 条 `ALTER TABLE ... ADD CONSTRAINT fk_...` 语句，在保持 `@@SESSION.foreign_key_checks = 1` 条件下于独立空目标 `oa_knowledge_lab_a021_restore` 分两阶段完整恢复成功。
3. **恢复后全量对账**：`oa_knowledge_lab_a021_restore` 经 `oa_a021_observer` 导出核验：`63` 表、`604` 列、`173` 显式键、`85` FK 自动支撑索引、`129` 外键（`59` 复合）、`220` CHECK、`4` STORED 生成列，`diffs = []`。

---

## 八、最终构建回归与保护性核验（Phase I / J）

1. **最终 `mvn clean verify`（`MAVEN_CLEAN_VERIFY.log`）**：
   - JDK `17.0.12` + Maven `3.9.9`，`BUILD SUCCESS`，**`Tests run: 141, Failures: 0, Errors: 0, Skipped: 0`**，退出码 `0`。
   - 新构建制品 `backend/target/lab-backend-0.1.0.jar` SHA-256：`90083B7400D6F55D56EB9FF99279A944BBB6B833FE6A5A893256C67C3BEFE7F7`。
2. **原 58 表失败现场保全**：实库查询核验 `oa_knowledge_lab` 仍为 `58` 表、`0` 外键，未删除、未清理、未断点续跑。
3. **`MySQL81` 主机侧保护性回归（`MYSQL81_AND_LAB_FINAL_PROTECTION.json`）**：`MySQL81`（`PID=9112`，`NT AUTHORITY\NetworkService`，监听 `[::]:3306` / `[::]:33060`）与 `MySQL84Lab`（`PID=29348`，`NT SERVICE\MySQL84Lab`，仅监听 `127.0.0.1:3307`）状态未受影响；全程未连接 `MySQL81` 或正式 OA。
4. **证据清单**：完整 SHA-256 清单见 `experiments/evidence/p02a-a021-l026-execution/SHA256SUMS.txt`（33 项制品与证据文件）。

---

## 九、A-02.1 最终退出条件门禁矩阵

| 验收项目 | 通过条件 | 本轮实测状态 | 证据文件 |
|---|---|---|---|
| L-026 修订 | 严格限定批准范围 | **PASS**（仅 DB-04 L195–196） | `DB-04__retrieval_and_run.sql` |
| 静态校验 | 正反向回归通过 | **PASS**（R-05 12/12 + R-06 262 词对齐） | `STATIC_VERIFY_TEST.log`, `STATIC_COMPAT_AUDIT.log` |
| 实例身份 | 同物理会话完整验证 | **PASS**（8.4.13 / UUID / datadir / 16 KiB） | `REAL_MIGRATION_EXECUTION.log` |
| TLS | 保持完整身份校验 | **PASS**（`VERIFY_IDENTITY`, `TLS_AES_256_GCM_SHA384`） | `REAL_MIGRATION_EXECUTION.log` |
| 恢复路线 | 独立目标安全建立 | **PASS**（方案 A：`oa_knowledge_lab_a021`） | `SCHEMA_PROVISIONING.log` |
| 原失败现场 | 完整保留 | **PASS**（`oa_knowledge_lab` 58 表 / 0 FK） | `REAL_MIGRATION_EXECUTION.log` |
| 迁移文件 | 9/9 | **PASS**（`DB-00..05`, `FK-01..03`） | `REAL_MIGRATION_EXECUTION.log` |
| 规定迁移 DDL | 192/192 | **PASS**（`FOREIGN_KEY_CHECKS=1`） | `REAL_MIGRATION_EXECUTION.log` |
| 表结构 | 63/63 | **PASS**（604 列, InnoDB/Dynamic/0900_bin） | `DICTIONARY_RECONCILIATION.json` |
| 外键 | 129/129 | **PASS**（全 RESTRICT, 父键唯一） | `DICTIONARY_RECONCILIATION.json` |
| 复合外键 | 59/59 | **PASS**（59 复合 + 85 FK 自动索引单独登记） | `DICTIONARY_RECONCILIATION.json` |
| 显式键 | 173/173 | **PASS**（63 PK + 73 UK + 37 KEY） | `DICTIONARY_RECONCILIATION.json` |
| CHECK | 220/220 | **PASS**（全部 `ENFORCED=YES`） | `DICTIONARY_RECONCILIATION.json` |
| STORED 生成列 | 4/4 | **PASS** | `DICTIONARY_RECONCILIATION.json` |
| 真实约束拒绝 | 全部适用项目通过 | **PASS**（rank/PK/UK/FK/复合FK/RESTRICT/生成列/NO PAD） | `PHASE_G_CONSTRAINT_AND_PERMISSION_TESTS.log` |
| 账号权限 | 最小权限及正反向验证通过 | **PASS**（app 4/4 + observer 3/3 `errno=1142`） | `PHASE_G_CONSTRAINT_AND_PERMISSION_TESTS.log` |
| JDBC/HikariCP | 适用真实运行验证通过 | **PASS**（漂移淘汰 session 27 -> 28） | `REAL_MIGRATION_EXECUTION.log` |
| 迁移后备份 | 实际生成并核验 | **PASS**（SHA-256 `8F1B05CE...`） | `PHASE_H_BACKUP_AND_RESTORE.log` |
| 独立恢复 | 真实执行及结构对账通过 | **PASS**（`oa_knowledge_lab_a021_restore` 63/129/59/173/220/4 零差异） | `DICTIONARY_RECONCILIATION_RESTORE.json` |
| MySQL81 保护 | 未发生未授权变更 | **PASS**（PID 9112 / 3306,33060 原样运行） | `MYSQL81_AND_LAB_FINAL_PROTECTION.json` |
| 最终构建 | 实际 `clean verify` 通过 | **PASS**（`141/141`, exit 0） | `MAVEN_CLEAN_VERIFY.log` |
| GitHub 交付 | 完整回读验证 | **随本提交推送后完成回读** | `SHA256SUMS.txt` |

---

## 十、结论与下一步

- **当前状态**：A-02.1 全部技术实施与 22 项退出条件自检证据已齐备，**待 ChatGPT（03）独立审查及项目负责人最终验收**。
- **未关闭约束**：PR #10 保持 Draft；A-02.2 尚未启动；正式 OA、Gold/Vault、MySQL81 均未触及。
