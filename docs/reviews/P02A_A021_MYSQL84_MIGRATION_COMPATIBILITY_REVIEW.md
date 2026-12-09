# P02a / A-02.1｜MySQL 8.4 实库迁移兼容性专项审查报告

`[Antigravity Pro / 只读兼容性排查与恢复准备] [P02a / A-02.1] [6c4f6edc960066f06e605a59150cffd4c3260983]`

- **审查时间**：`2026-12-10 00:02 +08:00`
- **固定接手基线**：`zoujunh/OA-Knowledge-Lab` 分支 `p02/a02-1-g0-06-authorized` @ `6c4f6edc960066f06e605a59150cffd4c3260983`（PR #10）
- **本轮边界**：纯只读仓库分析、官方 MySQL 8.4 规格核对、候选补丁编制及恢复计划准备；**未连接任何数据库、未执行 SQL/DDL/DML、未启停 MySQL 服务、未修改冻结 SQL 原件或 PR #10 分支**。

---

## 一、实库失败现场与证据核验（实际证据）

依据 `docs/deliveries/P02A_A021_CONSOLIDATED_EXECUTION_DELIVERY.md`、`experiments/evidence/p02a-a021-execution/REAL_MIGRATION_EXECUTION.log` 及 `PARTIAL_DICTIONARY.tsv`：

1. **目标实例与会话状态**：MySQL84Lab（`8.4.13`）独立宿主实例，`oa_a021_migrator` 会话 17 已通过同会话指纹核验（`timezone=+00:00`、`isolation=REPEATABLE-READ`、`charset=utf8mb4`、`collation=utf8mb4_0900_bin`、`fk_global=1`、`fk_session=1`）。
2. **已执行与阻断断点**：
   - `DB-00__stable_roots.sql`（16 条）、`DB-01__raw_document.sql`（8 条）、`DB-02__mapping_and_scope.sql`（12 条）、`DB-03__wiki.sql`（13 条）：**49 条 DDL 全部执行成功**。
   - `DB-04__retrieval_and_run.sql`：前 9 条（#1～#9）成功，**第 10 条（`DB-04__retrieval_and_run.sql#10`）失败**，日志记录 `STOP stage=DB-04__retrieval_and_run.sql#10 sqlstate=42000 errno=1064`（`exit=3`）。
   - `DB-04` 第 11 条（`evidence_use`）、`DB-05`（3 张表）及 `FK-01～FK-03`（129 条外键）均 **Not Run**。
3. **独立鉴证字典实测（`PARTIAL_DICTIONARY.tsv`）**：
   - `dictionary_counts`：`58` 张表、`0` 条外键、`0` 条复合外键、`157` 个索引键、`1` 个 `STORED` 生成列、`200` 个 `CHECK` 约束。
   - `keyword RANK 1`：独立鉴证连接在 `INFORMATION_SCHEMA.KEYWORDS` 实测返回 `RANK` 的 `RESERVED=1`。

---

## 二、专项任务 A：缺陷根因核验

### 2.1 `RANK` 保留字身份核验（实际证据 + 官方手册）

- **实测证据**：`PARTIAL_DICTIONARY.tsv` 第 3 行实测 `keyword	RANK	1`，证明目标 `MySQL 8.4.13` 实例的 `INFORMATION_SCHEMA.KEYWORDS` 将 `RANK` 标记为保留字（`RESERVED = 1`）。
- **官方手册对照**：根据 MySQL 8.4 Reference Manual §11.3 *Keywords and Reserved Words*（`https://dev.mysql.com/doc/refman/8.4/en/keywords.html`），`RANK`（自 MySQL 8.0 引入窗口函数 `RANK()` 起）为 **Reserved Keyword（`(R)`）**。保留字不得作为未加反引号（`` ` ``）的标识符使用。

### 2.2 `DB-04` 两个 `CHECK` 中的 `rank` 引用问题（静态分析）

核对 `backend/db/migrations/DB-04__retrieval_and_run.sql` 第 183–199 行（`retrieval_candidate`）：
- 第 187 行列定义：`\`rank\` BIGINT UNSIGNED NOT NULL,` — **已加反引号**；
- 第 193 行唯一键：`UNIQUE KEY uk_1 (\`query_run_id\`, \`rank\`),` — **已加反引号**；
- 第 195 行约束 `ck_50_1`：`CONSTRAINT ck_50_1 CHECK (rank <= 9007199254740991),` — **`rank` 未加反引号**；
- 第 196 行约束 `ck_50_2`：`CONSTRAINT ck_50_2 CHECK (rank>0),` — **`rank` 未加反引号**。

### 2.3 失败错误与语句的因果关联（静态分析 + 实测证据）

- `DB-04` 第 1～9 条共创建 9 张表，第 10 条（`#10`）即为起始于第 183 行的 `CREATE TABLE \`retrieval_candidate\``。
- MySQL 8.4 SQL 解析器在解析 `CHECK (rank <= 9007199254740991)` 时，将未加反引号的 `rank` 识别为保留关键字 `RANK`（期望窗口函数语法 `RANK() OVER (...)`）而非列名，从而在词法/语法分析阶段立即抛出 **Syntax Error：`errno=1064`、`SQLSTATE=42000`**，整条 `CREATE TABLE retrieval_candidate` 语句失败，表未创建。
- 该现象与 `PARTIAL_DICTIONARY.tsv` 实测结果完全吻合：`58` 张已建表 = `49`（DB-00～03）+ `9`（DB-04 #1～#9）；`200` 个已建 `CHECK` = 总计 `220` 减去未建成的 `retrieval_candidate`（4 个）、`evidence_use`（2 个）及 `DB-05`（14 个）。

### 2.4 证据边界严格区分

| 结论项 | 分类 | 说明 |
|---|---|---|
| `DB-04#10`（`retrieval_candidate`）在 MySQL `8.4.13` 触发 `1064 / 42000`；当前已落盘 58 表 / 0 FK / 157 索引 / 1 生成列 / 200 CHECK | **实际证据** | 来自 `REAL_MIGRATION_EXECUTION.log` 与 `PARTIAL_DICTIONARY.tsv` |
| `INFORMATION_SCHEMA.KEYWORDS` 中 `RANK` 的 `RESERVED=1` | **实际证据** | 来自 `PARTIAL_DICTIONARY.tsv` 第 3 行 |
| `DB-04` 第 195–196 行两个 `CHECK` 存在未引用 `rank` 标识符，且全量 9 份 SQL 中无其他未引用保留字 | **静态分析** | 基于 `6c4f6edc` 源码与静态脚本全量扫描 |
| 为两个 `rank` 加反引号后即可通过 `DB-04#10～#11`、`DB-05` 及 `FK-01～FK-03` 全部实库迁移 | **候选建议 / 未执行验证** | **尚未在 MySQL 8.4.13 上实库执行**，不得写成实库修复成功 |
