# P02a / A-02.1｜最小兼容性补丁精确 Diff（候选）

`[Antigravity Pro / 候选补丁编制] [P02a / A-02.1] [6c4f6edc960066f06e605a59150cffd4c3260983]`

- **状态**：**仅候选补丁建议（`CANDIDATE / PENDING APPROVAL`）**，本轮**未修改**冻结迁移文件 `backend/db/migrations/DB-04__retrieval_and_run.sql` 或正式规格 `WP-02` / `WP-07`。
- **目标文件**：`backend/db/migrations/DB-04__retrieval_and_run.sql`（仅第 195–196 行）
- **保持不变项**：
  - `rank` 列名不变（`BIGINT UNSIGNED NOT NULL`）；
  - 字段类型、表结构、主键、唯一键、普通索引不变；
  - `CHECK` 表达式业务含义不变（`<= 9007199254740991` 与 `> 0`）；
  - 约束名不变（`ck_50_1`、`ck_50_2`）；
  - 63 表 / 129 FK / 59 复合 FK / 173 显式键 / 4 生成列统计口径不变；
  - `WP-02` 冻结规格业务语义不变。

## 精确 Unified Diff（候选）

```diff
--- a/backend/db/migrations/DB-04__retrieval_and_run.sql
+++ b/backend/db/migrations/DB-04__retrieval_and_run.sql
@@ -192,8 +192,8 @@ CREATE TABLE `retrieval_candidate` (
   PRIMARY KEY (`candidate_id`),
   UNIQUE KEY uk_1 (`query_run_id`, `rank`),
   KEY ix_1 (`chunk_id`),
-  CONSTRAINT ck_50_1 CHECK (rank <= 9007199254740991),
-  CONSTRAINT ck_50_2 CHECK (rank>0),
+  CONSTRAINT ck_50_1 CHECK (`rank` <= 9007199254740991),
+  CONSTRAINT ck_50_2 CHECK (`rank`>0),
   CONSTRAINT ck_50_3 CHECK (generation <= 9007199254740991),
   CONSTRAINT ck_50_4 CHECK (selected IN (0,1))
 ) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;
```

## 配套静态校验联动说明

经检查 `backend/db/verify-migrations.mjs` 第 63 行与第 84 行：
- `verify-migrations.mjs` 对 `CHECK` 表达式使用 `norm(s) = s.replaceAll(/\s+/g, '')` 与 `WP-02` 规格正文逐字符比对。
- 若批准本最小补丁，实施时须同步确认：`verify-migrations.mjs` 是否允许在规格比对前规范化反引号（或按版本化修订同步更新 `WP-02` 对应两处反引号），否则 `verify-migrations.mjs` 第 86 行 `assert.deepEqual(checks, spec.checks.map(norm))` 会因多出反引号而报错。此联动已纳入续执行清单第 1 项。
