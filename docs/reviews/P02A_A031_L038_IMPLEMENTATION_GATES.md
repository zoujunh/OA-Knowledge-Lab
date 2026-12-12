# P02a / L-038｜A-03.1 实施门禁与最终验收核验矩阵

`[Antigravity Pro / 强制实施门禁矩阵] [P02a / A-03.1 / L-038] [1a9df45d60b5c0a1fcab28863116df89344e439e]`

- **日期**：2026-12-12
- **关联文件**：`docs/acceptance/P02A_A031_L038_OWNER_APPROVAL.md`、`docs/tasks/P02A_A031_L038_STAGE_B_RESUME.md`
- **当前总状态**：**L-038 归档完成待独立核验；A-03.1 仍为 `PARTIAL`；全部实库 `LIVE` 测试均 `NOT RUN`；P02 顶层已验收计数维持 `5/29`。**

---

## 1. 负责人批准与 `C1～C3` 强制门禁核验矩阵

| 门禁 / 决策项 | 正式要求与退出标准 | 本归档阶段状态 | 责任方 |
|---|---|---|---|
| **负责人批准原文** | 原样保存 `“批准，进入下一阶段”`，以关联决策矩阵解释范围，不伪称展开内容为逐字回复 | **PASS（已归档）** | Antigravity Pro |
| **`D-L038-01` 方案 C 实现** | 修订版方案 C（R01 事务模式、R02 Layer 60 七表顺位、V1/V2 新鲜集合复核、独立复核池），零 DDL/迁移/LockPlan/账号权限改动 | **PENDING IMPLEMENTATION** | Codex Plus |
| **`D-L038-02` 写侧屏障** | 合成写方严格执行 L10/L20/L30 `FOR UPDATE` 屏障与 FK 隐含锁纪律（仅限隔离合成测试） | **PENDING IMPLEMENTATION** | Codex Plus |
| **`D-L038-03` + `C2` 输出重授权** | 精确区分 `t_eval` → 锁内 Receipt 构造 → `t_rb` → 锁外 Receipt 比较 `t_cmp` → `t_ret` → `t_out`；如实记录撤销竞争窗口；不宣称未接线正式 HTTP 输出已通过 | **PENDING LIVE PROOF (`NOT RUN`)** | Codex Plus |
| **`C1` 事务与数据库权限** | `T_auth` 采用适合 `FOR SHARE` 的服务器事务模式 + `oa_a031_readonly` `SELECT`-only；实测 JDBC 行为、DML 报 `1142` 拒绝、`REPEATABLE READ` 及池化会话复位 | **PENDING LIVE PROOF (`NOT RUN`)** | Codex Plus |
| **`C3` 物理锁序多维联合核验** | 以真实 SQL 序列、同步闩锁、事务身份、`performance_schema.data_locks` 与 `data_lock_waits` 联合证明零计划外锁、隐含 FK 锁与零逆序补锁 | **PENDING LIVE PROOF (`NOT RUN`)** | Codex Plus |
| **`D-L038-04` 全部实库测试** | `LIVE-01～08` + `LIVE-09A～09K` + `LIVE-10A～10H` 全部在 `oa_knowledge_lab_a031` 实测通过并完成清理/撤权/账号锁定 | **`NOT RUN`** | Codex Plus |
| **`D-L038-05` G01 恢复记录** | `refs/heads/p02/a03-1-a04-foundations-20261210` == `refs/pull/15/head` == `d5e0494c0a7a370da290b3948dd4ffbda90f26f3`（零破坏性修复；M1 合并前再核验） | **PASS（已实查归档）** | Antigravity Pro |

---

## 2. 归档后强制状态不变量核验

| 状态项 | 必须保持的正式状态 | 本轮核验 |
|---|---|---|
| A-03.1 模块状态 | **`PARTIAL`**（不得宣布 Stage B 完成或验收） | **MATCH** |
| P02 顶层已验收计数 | **`5/29`**（`A-00`、`A-01`、`A-02`、`A-04`、`C-01`） | **MATCH** |
| M1 联合回归与合并 | **尚未验收 / 未授权合并** | **MATCH** |
| L-036 正式发布安全门禁 | **继续关闭** | **MATCH** |
| A-03.2 与正式权限写路径 | **未获授权** | **MATCH** |
| 数据库授权范围 | **严格限定 L-035 `oa_knowledge_lab_a031` 原有专项授权** | **MATCH** |
| 全部 `LIVE-01～08` / `09A～09K` / `10A～10H` | **全部保留 `NOT RUN`** | **MATCH** |
