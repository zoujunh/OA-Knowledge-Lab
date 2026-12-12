# P02a / A-03.1｜L-038 Stage B 续行实施与实库验收放行任务书

`[Antigravity Pro / 正式续行放行归档] [P02a / A-03.1 / L-038] [1a9df45d60b5c0a1fcab28863116df89344e439e]`

- **正式授权依据**：`docs/DECISIONS.md` → `L-038`（`D-L038-01～D-L038-05` 及强制条件 `C1～C3`），承接持续有效的 `L-035`、`L-036`、`L-037`
- **实施责任方**：Codex Plus（分支 `p02/a03-1-a04-foundations-20261210`，起点 `d5e0494c0a7a370da290b3948dd4ffbda90f26f3`）
- **独立审查方**：ChatGPT（03）
- **启动门禁**：待本轮 `L-038` 正式批准归档通过 ChatGPT（03）独立核验后，Codex 即按本文与 `1a9df45` 方案续行 Stage B；**本归档任务本身未修改源码、未连接数据库、未执行任何 LIVE 测试**。

---

## 1. 获准实施内容（解除 14 表物理读取闭包 BLOCKED）

1. **方案 C 物理只读适配器与双池实现（`D-L038-01`）**：
   - 在 `JdbcReadOnlyAuthority` 及新增 14 表物理只读适配器中落实修订后的方案 C：阶段 0 `T_disc` + 阶段 1 `T_auth`（严格按 `LockPlan.ORDER` 与 R02 Layer 60 七表顺位执行主键等值 `FOR SHARE`）+ 检查点 V1（L20 后）与检查点 V2（L30 后）的新鲜非锁定主键集合复核 `T_ver1`/`T_ver2`；
   - 按 `C1` 将 `T_auth` 事务模式调整为适合 `FOR SHARE` 的服务器 `READ WRITE` 模式（`JdbcReadOnlyAuthority.java` L106 改用 `setReadOnly(false)`，保持 `REPEATABLE READ` 与零 DML），同时以 `oa_a031_readonly` 账号 `SELECT`-only 权限作为数据库层硬防线；`T_disc`/`T_ver` 使用独立复核连接池 `verifierReadOnlyPool` + `START TRANSACTION READ ONLY, WITH CONSISTENT SNAPSHOT`；
   - 保持零 DDL、零迁移修改、零新增 `LockPlan` rank、零新增数据库账号或权限。
2. **合成写方排他屏障纪律（`D-L038-02`）**：
   - A-03.1 隔离实库合成测试写方必须遵循 L10/L20/L30 排他 `FOR UPDATE` 屏障与 FK 隐含锁纪律；严禁扩展为 A-03.2 或正式权限写路径。
3. **全量实库验证与收口（`D-L038-04`）**：
   - 严格限定于 L-035 原有专项授权：`MySQL84Lab`（`127.0.0.1:3307`）唯一新库 `oa_knowledge_lab_a031`、9 份冻结迁移、五账号上限；
   - 完整执行 **`LIVE-01～08` + `LIVE-09A～09K` + `LIVE-10A～10H`**（当前全部 **`NOT RUN`**）；
   - 测试完成后执行 100% 合成数据清理、权限撤回（`REVOKE`）与账号锁定（`ACCOUNT LOCK`），保护 `MySQL81`、正式 OA 及既有 6 个历史 Lab schema。

---

## 2. 必须落实的三项强制条件（`C1～C3`）

### `C1`｜事务与数据库权限
- `T_auth` 使用适合 `FOR SHARE` 的服务器事务模式（`READ WRITE`），保留 `oa_a031_readonly` `SELECT`-only 数据库账号，零新增权限；
- 必须实测验证：JDBC 行为、服务器权限拒绝（DML 报 MySQL `1142`）、`REPEATABLE READ` 隔离级别以及连接池借出/归还后的会话状态复位（`@@transaction_isolation`、`@@transaction_read_only`）；
- **未经实测不得宣称通过**。

### `C2`｜输出前重授权
- 必须精确区分六个时间节点：
  1. `t_eval`（`T_auth` 持全部 `FOR SHARE` 锁期间的最后一次权威判断 = 真实线性化点 `t_lin`）；
  2. 锁内 `CapabilityDecisionReceipt` 构造；
  3. `t_rb`（`connection.rollback()` 释放全部 `FOR SHARE` 锁）；
  4. `t_cmp`（锁外 `revalidateBeforeOutput()` 执行 `previous.equals(current.receipt())` 比较）；
  5. `t_ret`（`revalidateBeforeOutput()` 返回 `Decision.ALLOW`）；
  6. `t_out`（首个受限字节输出）；
- 必须如实记录并实测撤销发生在 `t_eval` 之前与 `(t_rb, t_ret)` 之间的竞争窗口，**不得宣称未接线的正式 HTTP 输出已经验证通过**。

### `C3`｜物理锁序
- 必须通过**真实 SQL 执行序列、同步闩锁、事务身份（`TRX_ID` / `THREAD_ID`）、`performance_schema.data_locks` 与 `performance_schema.data_lock_waits`** 五类证据共同核验物理锁序；
- 必须覆盖：计划外锁检测、隐含 FK 共享锁、以及严禁持后层锁逆序补取前层锁。

---

## 3. 仍然关闭的门禁

- **不授权 M1 合并**（不合并 PR #13/#14/#15）；
- **不关闭 L-036 正式发布安全门禁**；
- **不授权 A-03.2、正式权限写路径、WP-04 待决正式角色映射、正式认证、Release/InputReference、API-10、模型或 Gold/Vault**；
- **不扩大 L-035 数据库账号与权限上限**。
