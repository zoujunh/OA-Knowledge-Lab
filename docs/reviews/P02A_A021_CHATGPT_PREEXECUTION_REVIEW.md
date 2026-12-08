# P02a / A-02.1｜ChatGPT 独立执行前静态复核

- **复核日期**：2026-12-08
- **复核分支**：`p02/a02-1-g0-06-authorized`
- **静态复核对象**：PR #9 固定 HEAD `f67d55b514c4cd4ed607c84f4fbad5368e737b44` 中的九份迁移 SQL
- **复核性质**：执行前有限静态核验；不是完整 WP-02 语义复审，不是 MySQL 构建/DDL/字典/事务测试，也不是 A-02.1 验收。

## 1. 复核结果

<badge>LIMITED STATIC CHECK PASS</badge>

独立回读九份 SQL 后，使用针对实际 SQL 文本的结构计数和危险语句扫描得到：

| 项目 | 实际静态结果 |
|---|---:|
| DB-00～DB-05 CREATE TABLE | 63 |
| DB-00～DB-05 ENGINE=InnoDB 声明 | 63 |
| FK-01 | 102 |
| FK-02 | 15 |
| FK-03 | 12 |
| FK 总数 | 129 |
| 复合 FK | 59 |
| FK 名称唯一数 | 129 |
| 缺少 ON DELETE RESTRICT | 0 |
| 缺少 ON UPDATE RESTRICT | 0 |
| 子列/父列数量不一致 | 0 |
| DROP/TRUNCATE 语句 | 0 |
| FOREIGN_KEY_CHECKS=0 | 0 |

DB-00～DB-05 的每个 CREATE TABLE 均带 ENGINE=InnoDB 声明；六个批次均包含 utf8mb4_0900_bin 排序规则声明。此处只确认文本中声明存在，不代表目标 MySQL 8.4 的实际有效配置或行为。

## 2. 九份迁移文件固定 Blob

| 文件 | Blob SHA |
|---|---|
| DB-00__stable_roots.sql | `2723be757e5eb29f95c920978c110de7f5cb1945` |
| DB-01__raw_document.sql | `68dd9e93d74420685603accf8ad8a7a118809ab7` |
| DB-02__mapping_and_scope.sql | `3ebdc63cf061cef5c566c8343ee879c163a049ed` |
| DB-03__wiki.sql | `2b8cdc0b45efd0692d0a7b2667838157a6f34e1f` |
| DB-04__retrieval_and_run.sql | `9bb05956ba45b913d63cc04844d241dd42cabf27` |
| DB-05__outcome_and_outbox.sql | `1e5d87c13288d95f926d11aa6fc903f853ec7e1a` |
| FK-01__acyclic.sql | `312d13bb455dbc3b1f4640896ea30f0815671013` |
| FK-02__cycle_base.sql | `db7d0a2530debc3b6cc913bfa3ff83d91489b49e` |
| FK-03__cycle_pointers.sql | `4ea90c88dbbfc2d0c3b2ffe4093c1da42ff830f9` |

## 3. 交叉核验与限制

- Codex 既有交付报告声明：`node backend/db/verify-migrations.mjs` 曾以退出码 0 结束，并静态核对 63 表、129 FK；本轮没有重新运行该脚本，不把开发者历史输出当作本轮独立执行证据。
- Codex 既有 FK 报告声明：102/15/12 分段及 59 条复合 FK；本轮独立文本解析复核了上述数量、列数配对、唯一名称和 RESTRICT 子句。
- 本轮没有逐列重新证明全部字段类型、默认值、生成列表达式、索引长度、父键真实存在性、字符集比较语义或 WP-02 所有约束等价；这些仍需完整规格对账及 MySQL 8.4 字典核验。
- 迁移 SQL 不含破坏性 DROP/TRUNCATE 和关闭 FK 检查语句；这不替代执行前的目标实例指纹核验、备份/恢复准备和逐批停止机制。

## 4. 未执行事项

真实 Windows 环境盘点、MySQL 8.4 安装/服务启动、datadir UUID 登记、数据库连接、schema/账号创建、九份 SQL 执行、63/129 字典核验、拒绝测试、备份恢复、Maven/Spring Boot 集成及事务/并发测试均为 **NOT RUN**。

## 5. 结论与下一步

**结论：有限静态预检通过，可进入 A-02.1 环境与实例准备执行；不代表数据库迁移可直接盲目运行。**

Codex 应按 `docs/tasks/P02A_A021_MYSQL84_LAB_EXECUTION.md` 执行：先完成 G0-04、A-01 前置和 Windows 只读盘点，再固定 MySQL 8.4 安装制品与实例清单，核验新实例身份后才创建 Lab schema/账号并按 DB-00～DB-05、FK-01～FK-03 顺序执行。每一步保存原始脱敏证据。任何实例身份、端口、目录、权限或规格不匹配均停止，不得回退至 MySQL81 或正式 OA。
