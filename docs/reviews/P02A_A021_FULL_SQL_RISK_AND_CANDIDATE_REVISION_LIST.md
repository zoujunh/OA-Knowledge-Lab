# P02a / A-02.1｜九份 SQL 全量 MySQL 8.4 兼容性风险与候选修订清单

`[Antigravity Pro / 只读全量静态排查] [P02a / A-02.1] [6c4f6edc960066f06e605a59150cffd4c3260983]`

- **排查时间**：`2026-12-10 00:02 +08:00`
- **排查范围**：`backend/db/migrations/` 下全部 9 份迁移文件（`DB-00`～`DB-05`、`FK-01`～`FK-03`），覆盖 **63 张表、220 个 `CHECK`、4 个 `GENERATED` 列、173 个显式键（63 PK + 73 UK + 37 KEY）、129 条外键（含 59 条复合外键）**。
- **验证基线**：静态工具 `backend/db/verify-migrations.mjs` 执行通过 + 全量 MySQL 8.4 保留字/索引字节/约束静态扫描脚本通过；**未连接真实 MySQL 8.4 执行 `DB-04#10～#11`、`DB-05` 与 `FK-01～FK-03`（`Not Run`）**。

---

## 一、全量排查维度总览

| 排查维度 | 静态核查结果 | 风险等级 | 说明 |
|---|---|---|---|
| 1. MySQL 8.4 保留字与标识符引用 | **发现 1 处阻断缺陷**（2 行） | **P0 阻断** | 仅 `DB-04` 第 195–196 行 `CHECK` 中的 `rank` 未加反引号；其余 62 张表及所有 `CREATE`/`COLUMN`/`UK`/`KEY`/`GENERATED` 均无未引用保留字 |
| 2. `CHECK` 表达式限制 | **220/220 静态合规** | 无已知阻塞 | 全部 `CHECK` 仅使用确定性比较、`IN (...)`、布尔逻辑与整数字面量，无子查询、非确定性函数或存储函数；`DB-00～03` 及 `DB-04#1～9` 共 200 个已在 `8.4.13` 实测落盘 |
| 3. 生成列语法与限制 | **4/4 静态合规（3 个待实库验证）** | 低（待实库验证） | 4 个生成列均为 `VARCHAR(128) GENERATED ALWAYS AS (CASE WHEN ... THEN ... ELSE NULL END) STORED`；`DB-02` 的 `active_document_version_id` 已在 `8.4.13` 实测落盘；`DB-05` 的 3 个生成列尚未执行 |
| 4. 外键父键合法性 | **129/129 合规（待实库验证）** | 中（待实库验证） | 129 条 FK 引用的父表列组均与父表 `PK` 或 `UK` 精确匹配；因全量 `FK-01～03` 均未执行，需实库复验 |
| 5. 复合外键列顺序 | **59/59 合规（待实库验证）** | 中（待实库验证） | `verify-migrations.mjs` 逐一核对 59 条复合 FK 列顺序与父键列顺序 100% 一致 |
| 6. 字段类型及排序规则匹配 | **129/129 合规（待实库验证）** | 低 | 所有子键与父键 SQL 类型、字符集及 `utf8mb4_0900_bin`/`ascii_bin` 排序规则逐列一致 |
| 7. 索引键长度 | **173/173 合规** | 无阻塞 | 实算最大显式索引为 `DB-00:89` `acl_version`（7 列合计 `2184` bytes），远低于 InnoDB `ROW_FORMAT=DYNAMIC` `3072` bytes 上限 |
| 8. 循环引用及 `ALTER` 顺序 | **27 条循环 FK 分批合规（待实库验证）** | 中（待实库验证） | `FK-01`（102 非循环）、`FK-02`（15 循环基础）、`FK-03`（12 循环指针）全部使用 `ON DELETE RESTRICT ON UPDATE RESTRICT` |
| 9. InnoDB 8.4 兼容性 | **58 表已实测通过；5 表 + 129 FK 待测** | 低～中 | 全表显式指定 `ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin` |

---

## 二、实际发现的风险与候选修订清单

### 风险 1（P0 阻断｜已实测触发）：`retrieval_candidate` 两个 `CHECK` 中的未引用保留字 `rank`

- **文件与行号**：`backend/db/migrations/DB-04__retrieval_and_run.sql` 第 195–196 行
  - L195：`CONSTRAINT ck_50_1 CHECK (rank <= 9007199254740991),`
  - L196：`CONSTRAINT ck_50_2 CHECK (rank>0),`
- **证据**：`REAL_MIGRATION_EXECUTION.log` L84（`STOP stage=DB-04__retrieval_and_run.sql#10 sqlstate=42000 errno=1064`）+ `PARTIAL_DICTIONARY.tsv` L3（`keyword RANK 1`）+ MySQL 8.4 手册 §11.3。
- **候选修订建议**：仅将 `ck_50_1` 与 `ck_50_2` 表达式中的 `rank` 加反引号为 `` `rank` ``（详见最小补丁 diff 文档），保持列名、类型、语义、约束名不变。

### 风险 2（P2 提示｜需实库复验）：`FK-03` 引用 `audit_event` 的 `STORED` 生成列

- **文件与行号**：
  - `backend/db/migrations/DB-05__outcome_and_outbox.sql` 第 40–41、44 行（`outcome_record_id`、`outcome_attempt_id` 为 `STORED` 生成列，参与 `UNIQUE KEY uk_2`）
  - `backend/db/migrations/FK-03__cycle_pointers.sql` 第 25 行：`fk_53_2` 引用 `audit_event (event_id, outcome_record_id, outcome_attempt_id) ON DELETE RESTRICT ON UPDATE RESTRICT`
- **静态分析**：依据 MySQL 8.4 手册 §15.1.20.8 与 §15.6.6，InnoDB 支持外键引用 `STORED` 生成列（仅限 `RESTRICT` / `NO ACTION`，禁止 `CASCADE`/`SET NULL`）。本仓库 `fk_53_2` 使用 `ON DELETE RESTRICT ON UPDATE RESTRICT`，静态合规。
- **修订建议**：**暂不修改 SQL**；因 `DB-05` 与 `FK-03` 尚未实库运行，列为续执行必测项。

### 风险 3（P2 提示｜需实库复验）：`DB-04#11`、`DB-05`（3 表）及 `FK-01～FK-03`（129 条 FK）尚未实库执行

- **文件范围**：`DB-04__retrieval_and_run.sql` L201–L213、`DB-05__outcome_and_outbox.sql` 全文、`FK-01__acyclic.sql`、`FK-02__cycle_base.sql`、`FK-03__cycle_pointers.sql`。
- **静态分析**：已通过 `verify-migrations.mjs` 逐列类型/排序规则/父键/顺序核验及 InnoDB 索引字节上限核验（最高 2184 bytes）；但真实 InnoDB 外键子键自动索引创建、循环 FK 顺序与运行时约束检查仍为 **`Not Run`**。
- **修订建议**：**不修改这些文件**，在 `DB-04` 最小补丁获批并执行恢复方案后实库全量验证。
