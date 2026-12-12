# P02a / A-03.1｜14 表权限读取闭包与物理锁序冲突专项研究与候选解决方案（R01～R05 独立审查修订版）

`[Antigravity Pro / 专项技术契约研究修订] [P02a / A-03.1 / 拟 L-038 候选] [上一提交 b013e2c1aa7265b67da9195904b6aef422300ca8]`

- **修订日期**：2026-12-12（响应 ChatGPT 03 独立审查 `PASS WITH REQUIRED REVISIONS` 全部五项 `R01～R05`）
- **仓库与研究分支**：`zoujunh/OA-Knowledge-Lab` · `research/p02a-a031-lock-closure-resolution`
- **固定基线**：实施分支 `d5e0494c0a7a370da290b3948dd4ffbda90f26f3`（测试源码 `c7d29803e4f6f5775cb80d1242992519a936b821`）、L-035（`dabf6ad`）、L-036（`7bec88f`）、L-037（`59f53b9`）、初版研究提交 `b013e2c1aa7265b67da9195904b6aef422300ca8`（历史保留不覆写）。
- **状态声明**：**本修订稿仍为候选方案，尚未获得负责人批准，真实 MySQL 数据库测试全部 `NOT RUN`，未修改任何 Java 源码、`LockPlan`、冻结迁移或数据库权限。**

---

## 0. R01～R05 独立审查问题修订对照表

| 编号 | 审查指出问题 | 本轮定向修订结果 | 对应章节与证据 |
|---|---|---|---|
| **R01** | `T_auth` 标为 `READ ONLY` 与 `FOR SHARE` 兼容性未澄清；未区分三层只读机制及 `JdbcReadOnlyAuthority.java` L106 现状 | 严格区分数据库 `SELECT`-only 账号权限、MySQL 事务访问模式（`READ WRITE` vs `READ ONLY`）与 JDBC `setReadOnly(...)`；`T_auth` 候选改用 `START TRANSACTION READ WRITE`（`setReadOnly(false)` + `REPEATABLE READ` + 零 DML + `oa_a031_readonly` 权限兜底），`T_disc`/`T_ver` 使用 `START TRANSACTION READ ONLY, WITH CONSISTENT SNAPSHOT`；增补池归还会话状态核验与 `LIVE-10G` 正反测试。 | §4.1、§6、`r01-r05-revision-reconciliation.json` |
| **R02** | Layer 60 中 `policy_binding` 置于 `POLICY_DEFINITION(60,40)` 之后，偏离 L-035 §5.2「紧随 `ACCESS_SCOPE_BINDING(60,10)` 后锁定」 | 严格对齐 L-035 §5.2 与 `LockPlan.java`（不新增任何 `LockPlan` rank）：`ACCESS_SCOPE_BINDING(60,10)` → `access_scope` → `access_scope_member` → `policy_binding` → `ACL_VERSION(60,20)` → `POLICY_VERSION(60,30)` → `POLICY_DEFINITION(60,40)`，逐表列出 SQL 计划、PK、比较器、隐含 FK 锁与禁止逆序。 | §3、§4.2、`14-table-protection-barrier-matrix.json` |
| **R03** | 将线性化点笼统放在 `revalidateBeforeOutput()` 返回处，混淆了锁释放（`rollback`）、方法返回与首个受限字节输出 | 严格按 `evaluateWithReceipt()` / `revalidateBeforeOutput()` / `AuthorizedRawReader.read()` 源码定义 5 阶段时序，将真实线性化点 `t_lin` 锁定于 `t_eval`（`T_auth` 内 `FOR SHARE` 锁仍有效持有期间）；单列 `(t_rb, t_ret)` 竞争窗口及 `LIVE-10H` 测试；明确未接线的正式 HTTP 输出 `NOT VERIFIED`。 | §5、§6、`connection-pool-and-linearization-analysis.json` |
| **R04** | 使用“根除死锁”“100% 保证”等绝对表述；需有条件证明并详列写侧排他屏障与 FK 隐含锁 | 全部替换为有条件证明：独立只读复核连接池可消除**同池借用饥饿死锁**（等待图 `primary -> verifier -> ∅` 无环），但明确保留 InnoDB 锁死锁（1213）、服务器 `max_connections` 上限、借用/锁超时（1205）与异常清理风险；逐项细化 7 类合成写方排他屏障及隐含 FK 共享锁。 | §4.3、§4.4、`connection-pool-and-linearization-analysis.json` |
| **R05** | 缺少缺失唯一主键锁、范围 vs PK 对照、FK 隐含锁、计划外锁断言、READ ONLY 兼容及 `(t_rb, t_ret)` 竞争等物理锁负例 | 完整保留 `LIVE-01～08` 与 `LIVE-09A～09K` 不删减，新增 `LIVE-10A～LIVE-10H` 八项物理锁负例与边界测试。 | §6、`incremental-live-test-matrix.json` |

---

## 1. 冻结契约冲突定位与五套候选方案对比（A～E）

经核验 `DB-00__stable_roots.sql`、`LockPlan.java`、`P02A_A031_POLICY_ACL_CONTRACT_V1.0.md` §5.2 与 `lock-order-contract-conflict.md`：**冲突客观成立**。`access_scope_binding`、`policy_binding`、`principal_mapping_dependency` 及子成员表均走非主键索引发现集合；阶段 0 回滚后至阶段 1 屏障建立前提交的新增主键无法仅靠已知主键等值读检出（方案 A 拒绝），而范围 `FOR SHARE` 违背 V2.0 §21（方案 B 拒绝）；改表破坏冻结 DDL（方案 D 拒绝）；`SERIALIZABLE`/表锁破坏 `REPEATABLE READ` 会话契约（方案 E 拒绝）。**推荐候选仍为修订后的方案 C**（零 DDL、零迁移、零 `LockPlan`、零新增账号或权限）。

---

## 2. 全部 14 张表保护屏障与 R02 Layer 60 完整锁序

### 2.1 R02｜Layer 60 七张表精确锁序（严格对齐 L-035 §5.2 与 `LockPlan.java`，零新增 rank）

| 顺位 | 表名 | 冻结 `LockPlan` 归属 | 实际主键与比较器 | 计划 SQL（仅主键等值 `FOR SHARE`） | 隐含 FK 关联 |
|---:|---|---|---|---|---|
| 1 | `access_scope_binding` | `ACCESS_SCOPE_BINDING(60,10,1)` | `(binding_id)`；`LockPlan.ORDER`（UTF-8 无符号） | `WHERE binding_id = ? FOR SHARE` | `fk_10_1`→`logical_document`、`fk_10_2`→`access_scope` |
| 2 | `access_scope` | L60 附属（紧随 `60,10` 后，无新 rank） | `(access_scope_id)`；UTF-8 无符号 | `WHERE access_scope_id = ? FOR SHARE` | `fk_8_1`→`policy_version` |
| 3 | `access_scope_member` | L60 附属（紧随 `access_scope` 后） | `(access_scope_id, dimension, member_key)`；4B 长度前缀 UTF-8 元组 | 逐键 `WHERE access_scope_id=? AND dimension=? AND member_key=? FOR SHARE` | `fk_9_1`→`access_scope` |
| 4 | `policy_binding` | L60 附属（紧随 `access_scope_member` 后、**位于 `ACL_VERSION(60,20)` 之前**） | `(binding_id)`；UTF-8 无符号 | `WHERE binding_id = ? FOR SHARE` | `fk_15_1`→`access_scope_binding`(4元组)、`fk_15_2`→`acl_version`(7元组) |
| 5 | `acl_version` | `ACL_VERSION(60,20,1)` | `(acl_version_id)`；`LockPlan.ORDER` | `WHERE acl_version_id = ? FOR SHARE` | `fk_11_1/2/3` |
| 6 | `policy_version` | `POLICY_VERSION(60,30,2)` | `(policy_domain_key, policy_version)`；`LockPlan.Key.composite`（4B 长度前缀） | `WHERE policy_domain_key=? AND policy_version=? FOR SHARE` | `fk_13_1`→`experiment_principal` |
| 7 | `policy_definition` | `POLICY_DEFINITION(60,40,2)` | `(policy_domain_key, policy_version)`；`LockPlan.Key.composite`（4B 长度前缀） | `WHERE policy_domain_key=? AND policy_version=? FOR SHARE` | `fk_14_1`→`policy_version` |

- **禁止的逆序行为**：严禁持 Layer 60 锁后回取 Layer 10/20/30 锁；严禁持 `ACL_VERSION`/`POLICY_VERSION`/`POLICY_DEFINITION` 锁后回取 `ACCESS_SCOPE_BINDING` 或三张 L60 附属表锁；发现任何计划外主键一律整事务 `rollback()` 重试。

*(其余 7 张表：L10 `policy_guard(10,0)`；L20 `principal_mapping_guard(20,0)` → `principal_mapping_domain` → 跨域共享 `experiment_principal` → `principal_membership`；L30 `logical_document(30,0)`；L90 `principal_mapping_dependency(90,50)`，完整 14 表结构见 `14-table-protection-barrier-matrix.json`。)*

---

## 3. 方案 C 修订后的完整协议与时序（落实 R01、R02、R04）

### 3.1 R01｜三层只读机制区分与事务访问模式配置

依据 MySQL 8.4 官方手册（[§15.3.1 START TRANSACTION](https://dev.mysql.com/doc/refman/8.4/en/commit.html)、[§10.5.3 InnoDB Read-Only Transactions](https://dev.mysql.com/doc/refman/8.4/en/innodb-performance-ro-txn.html)、[§17.7.2.4 Locking Reads](https://dev.mysql.com/doc/refman/8.4/en/innodb-locking-reads.html)）：
1. **数据库账号权限层（真正写禁止防线）**：`oa_a031_readonly` 仅拥有 14 张权威表的 `SELECT` 权限，任何 DML 均会被 MySQL 权限层以错误 `1142` 物理拒绝。
2. **JDBC `Connection.setReadOnly(true)` 层**：MySQL Connector/J 会发送 `SET SESSION TRANSACTION READ ONLY`。现状核验：`JdbcReadOnlyAuthority.java` L106 当前在执行 `FOR SHARE` 之前调用了 `connection.setReadOnly(true)`（本轮研究不修改源码，留待 L-038 批准后由 Codex 调整）。
3. **MySQL 服务器事务访问模式层**：
   - **`T_auth`（主池 `primaryReadOnlyPool`）**：采用 **`START TRANSACTION READ WRITE`**（JDBC `setReadOnly(false)`、`autoCommit=false`、`REPEATABLE READ`），使 InnoDB `FOR SHARE` 锁定读与 `TRX_ID` 锁跟踪语义完全明确；不执行任何 DML，由 Java 代码与 `oa_a031_readonly` 账号权限双重兜底。
   - **`T_disc` 与 `T_ver1`/`T_ver2`（独立只读复核池 `verifierReadOnlyPool`）**：采用 **`START TRANSACTION READ ONLY, WITH CONSISTENT SNAPSHOT`**（JDBC `setReadOnly(true)`、`autoCommit=false`、`REPEATABLE READ`），零加锁且建立新鲜 MVCC Read View（[§17.7.2.3](https://dev.mysql.com/doc/refman/8.4/en/innodb-consistent-read.html)）。
   - **池化连接归还会话核验**：所有事务结束必执行 `rollback()`；归还与借出时核验 `@@transaction_isolation = 'REPEATABLE-READ'` 与对应池的 `@@transaction_read_only`（主池 `0`、复核池 `1`），漂移即 `evict()`。

### 3.2 修订后的方案 C 完整 9 步时序

1. **Step 0（`T_disc`，`READ ONLY + WITH CONSISTENT SNAPSHOT`）**：非锁定探索 14 表主键计划 → `rollback()` 归还。
2. **Step 1（`T_auth`，`READ WRITE`，Layer 10）**：PK `FOR SHARE` 锁 `policy_guard`，校验 `version`/`hash`。
3. **Step 2（`T_auth`，Layer 20）**：PK `FOR SHARE` 依次锁 `principal_mapping_guard` → `principal_mapping_domain` → `experiment_principal(P)`（缺行或 `enabled=0` → `401`）。
4. **Step 3（检查点 V1，`T_ver1` 于复核池，`READ ONLY + WITH CONSISTENT SNAPSHOT`）**：非锁定复核 `principal_membership(P, M1)` 主键全集 → `rollback()` `T_ver1`。若漂移，整事务回滚 `T_auth` 并重试（≤3）；若一致，`T_auth` 按排序逐键 `FOR SHARE` 锁 `principal_membership`。
5. **Step 4（`T_auth`，Layer 30）**：PK `FOR SHARE` 锁 `logical_document(D)`（缺行 → 回滚并返 `404`）。
6. **Step 5（检查点 V2，`T_ver2` 于复核池，`READ ONLY + WITH CONSISTENT SNAPSHOT`）**：非锁定复核 `principal_mapping_dependency(D)`、`active access_scope_binding(D)`、`active policy_binding(D)` 与 `access_scope_member(scope_id)` 主键全集 → `rollback()` `T_ver2`。若任一集合变化，立即整事务回滚 `T_auth` 并从 Step 0 重试（≤3），严禁逆序补锁。
7. **Step 6（`T_auth`，Layer 60，按 R02 精确顺位）**：PK `FOR SHARE` 依次锁 `access_scope_binding` → `access_scope` → `access_scope_member`（排序）→ `policy_binding` → `acl_version` → `policy_version` → `policy_definition`。
8. **Step 7（`T_auth`，Layer 90）**：PK `FOR SHARE` 锁 `principal_mapping_dependency`。
9. **Step 8（`t_eval` 线性化点 → `t_rb` 释放）**：**在全部 `FOR SHARE` 锁仍有效持有期间**完成 JCS 解码、14 表关系与成员双向全等对账、`ReadAuthorization.evaluate()` 及 13 字段 `CapabilityDecisionReceipt` 构造，随后在 `finally` 执行 `connection.rollback()` 释放全部锁。

### 3.3 R04｜写侧排他屏障纪律与双连接池有条件证明

- **合成写方排他屏障（含隐含 FK 共享锁）**：所有 A-03.1 合成写方必须按 `LockPlan.ORDER` 先持排他屏障（绑定/迁移：L10 `policy_guard` 按 UTF-8 升序 `X` → L30 `logical_document(D)` `X` → L60 DML；`access_scope_member`：L10 `policy_guard` `X` → L60 DML；共享主体禁用：L20 `experiment_principal(P)` `X`；成员变更：L20 `principal_mapping_guard` `X` → `experiment_principal(P)` `X` → DML；映射域依赖新增/空集合首次插入/跨域迁移：L20 涉及全部 `principal_mapping_guard` 升序 `X` → L30 `logical_document(D)` `X` → L90 DML）。InnoDB 在写方插入/更新子表时会对父表隐含加 S 锁（`fk_10_1/2`、`fk_15_1/2`、`fk_19_1/2`、`fk_20_1/2`），由于写方已按升序先行取得上层 `X` 锁，与读方 `LockPlan.ORDER` 不构成已知层间反转（仍须 `LIVE-10D` 实库验证）。
- **双连接池有条件证明**：独立的 `verifierReadOnlyPool` 使连接借用等待图严格无环（`primary -> verifier -> ∅`），因此**可消除同池借用饥饿死锁**；但**明确保留以下残余运行风险**：InnoDB 锁死锁（1213）、MySQL `max_connections` 服务器上限、连接借用或锁等待超时（1205）、以及异常连接清理/驱逐失败（均须回滚并 fail-closed `503`）。

---

## 4. R03｜输出前重授权五阶段时间边界与真实线性化点

逐行核验 `JdbcReadOnlyAuthority.evaluateWithReceipt()`（L97–129）、`revalidateBeforeOutput()`（L132–138）与 `AuthorizedRawReader.read()`（L35–50），严格区分 5 个时间点：

| 阶段 | 时间点 | 数据库锁状态 | 精确语义与竞争结论 |
|---:|---|---|---|
| 1 | **`t_eval`（真实线性化点 `t_lin`）** | **全部 L10/20/30/60/90 `FOR SHARE` 锁仍有效持有** | `T_auth` 内最后一次权威判断。任何提交早于 `t_eval` 的撤销必被拦截（`404`/`403`/`503`）。 |
| 2 | `t_rcpt` | Receipt 在 `T_auth` 内构造（持锁）；`previous.equals(current.receipt())` 在返回后比对（已释锁） | 校验初次授权与二次授权 13 字段 Receipt 全等。 |
| 3 | `t_rb` | **`connection.rollback()` 释放全部 `FOR SHARE` 锁** | 保护锁正式终止。 |
| 4 | `t_ret` | 无数据库锁 | `revalidateBeforeOutput()` 向调用方返回 `Decision.ALLOW`。 |
| 5 | `t_out` | 无数据库锁 | 调用方输出首个受限字节（强制约束：`t_ret` 返回 `ALLOW` 前严禁刷新任何受限字节）。 |

- **显式竞争边界**：提交落在 `(t_rb, t_ret)` 或 `(t_ret, t_out)` 的并发撤销发生在真实线性化点 `t_eval` 与锁释放 `t_rb` 之后，`revalidateBeforeOutput()` 不会回溯拒绝该次已线性化的 `ALLOW`；必须由 `LIVE-10H` 实测并如实文档化，且**不宣称当前尚未接线的正式 HTTP 输出流程已验证通过**。

---

## 5. R05｜物理锁负例与边界测试矩阵（`LIVE-10A～LIVE-10H`）

完整保留 L-035 `LIVE-01～08` 与初版 `LIVE-09A～09K`（零删减），新增 8 项物理锁负例（全部 `NOT RUN`，要求 `performance_schema.data_locks` / `data_lock_waits` 原始证据）：
- **`LIVE-10A`**：缺失唯一主键（不存在的 `logical_document` / `policy_guard`）的短暂 PK gap S 锁及回滚释放；
- **`LIVE-10B`**：空集合首次插入（`0 -> 1`）跨成员/绑定/依赖竞争；
- **`LIVE-10C`**：非唯一索引范围 `FOR SHARE` 与方案 C 主键等值 `FOR SHARE` 的 `data_locks` 逐行对照；
- **`LIVE-10D`**：合成写方 `fk_10_1/2`、`fk_15_1/2`、`fk_19_1/2`、`fk_20_1/2` 隐含 FK 共享锁实测；
- **`LIVE-10E`**：计划外锁自动化断言（证明 `T_auth` 零计划外主键锁、零二级索引范围/间隙锁）；
- **`LIVE-10F`**：完整物理锁序对账（验证 L10 → L20 → L30 → R02 L60 七表顺位 → L90）；
- **`LIVE-10G`**：MySQL 8.4 `READ ONLY` vs `READ WRITE` + `FOR SHARE` 兼容正反测试（含 `oa_a031_readonly` 拒绝 DML 报错 `1142` 及池归还会话状态复核）；
- **`LIVE-10H`**：撤销提交分别落在 `t_eval` 之前与 `(t_rb, t_ret)` 之间的精确竞争测试。
