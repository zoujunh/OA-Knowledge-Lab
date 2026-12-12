# P02a / A-03.1｜14 表权限读取闭包与物理锁序冲突专项研究与候选解决方案

`[Antigravity Pro / 专项技术契约研究] [P02a / A-03.1 / 拟 L-038 候选] [d5e0494c0a7a370da290b3948dd4ffbda90f26f3]`

- **日期**：2026-12-12
- **仓库与研究分支**：`zoujunh/OA-Knowledge-Lab` · `research/p02a-a031-lock-closure-resolution`
- **固定研究基线**：
  - 实施分支 `p02/a03-1-a04-foundations-20261210` 最终证据与远端 HEAD：`d5e0494c0a7a370da290b3948dd4ffbda90f26f3`
  - 实际测试源码：`c7d29803e4f6f5775cb80d1242992519a936b821`
  - 冲突原件：`experiments/evidence/p02a-a031-l035-l036-execution/lock-order-contract-conflict.md`
  - 上游冻结与批准基线：P01-02 V0.2.7（`0bc1464`）、A-02.2（`1c2c018`）、L-035（`dabf6ad`）、L-036（`7bec88f`）、L-037（`59f53b9`）
- **状态声明**：**本文为候选技术研究方案，未获负责人批准生效，真实 MySQL 锁图与并发测试均 `NOT RUN`。** 保持 P02 顶层正式验收 `5/29`、A-03.1 `PARTIAL`。

---

## 1. 冻结契约冲突精准定位（静态反例确认成立）

经逐行核验 `DB-00__stable_roots.sql`、`FK-01__acyclic.sql`、`LockPlan.java`、`JdbcReadOnlyAuthority.java`、`P02A_A031_POLICY_ACL_CONTRACT_V1.0.md` §5.2 与 Codex 冲突原件，**确认冲突客观存在**：

1. **非主键集合发现谓词**：
   - `access_scope_binding`：PK `(binding_id)`，active 集合走非唯一索引 `ix_1(logical_document_id, status)`；
   - `policy_binding`：PK `(binding_id)`，active 集合走非唯一索引 `ix_2(logical_document_id, status)`；
   - `principal_mapping_dependency`：PK `(principal_mapping_domain_key, logical_document_id)`，单文档依赖全集走反向非唯一索引 `ix_1(logical_document_id, principal_mapping_domain_key)`；
   - 两张子成员表 `principal_membership`（PK 4 元组）与 `access_scope_member`（PK 3 元组）同样按前缀谓词发现成员全集。
2. **窗口反例成立**：阶段 0（`T_disc`）探索文档 `D` 的依赖 `M1` 和绑定 `B1` 后回滚；在阶段 1（`T_auth`）取得 `FOR SHARE` 屏障前，写事务可取得排他屏障，向 `D` 插入新域依赖 `M2`（**即使写方递增 `M2` 的 Guard，阶段 0 根本不知道 `M2` 存在，阶段 1 未锁 `M2`**）或新 active 绑定 `B2` 后提交。
3. **两难根源**：
   - 仅对阶段 0 已知主键逐键 `FOR SHARE` **无法发现**新提交的 `M2`/`B2`/成员；
   - 若在阶段 1 直接对非唯一索引做范围 `SELECT ... FOR SHARE`，InnoDB 会按二级索引顺序先取得计划外记录锁和间隙锁（[MySQL 8.4 RefMan §17.7.3](https://dev.mysql.com/doc/refman/8.4/en/innodb-locks-set.html)），违背 V2.0 §21 与 L-035 §5.2（`LockPlan.ORDER` 逐键主键等值加锁，不得先锁计划外记录再事后回滚）。

---

## 2. 五套候选方案系统对比（A～E）

| 方案 | 完整性 | 权限安全 | 物理锁序 | 并发与死锁 | DB / 权限 / 契约改动 | 结论 |
|---|---|---|---|---|---|---|
| **A. 仅已有主键 `FOR SHARE`** | FAIL（漏检新增 `M2`/`B2`/成员） | FAIL（漏检多域/双 active） | PASS | FAIL | 无 | **拒绝** |
| **B. 稳定根下范围 `FOR SHARE`** | PASS | PASS | FAIL（二级索引先锁计划外行与 gap，违背 V2.0 §21） | 高间隙锁争用与死锁风险 | 需推翻 V2.0 §21 | **拒绝** |
| **C. 分层稳定屏障 + 独立新鲜非锁定集合复核 + 冻结主键 `FOR SHARE`（推荐）** | **PASS**（在写侧排他屏障前提下） | **PASS**（全部权威数据仍来自阶段 1 `FOR SHARE`） | **PASS**（100% 保持 `LockPlan.ORDER` 主键等值 `FOR SHARE`，零范围锁、零逆序补锁） | **PASS**（配独立复核连接池消除池饥饿死锁） | **零 DDL、零迁移、零 LockPlan、零新增账号/权限** | **推荐候选（待审查及 L-038 批准）** |
| **D. 表结构新增集合版本/摘要列** | PASS | PASS | PASS | PASS | 破坏冻结 `DB-00` DDL 与 9 份迁移 | **拒绝** |
| **E. `SERIALIZABLE` 或表级 `READ LOCK`** | PASS | PASS | FAIL（破坏 `REPEATABLE READ` 会话契约与并发性） | 极高锁竞争 | 破坏 `LabIdentityGuard` | **拒绝** |

---

## 3. 全部 14 张权威读取表逐表保护屏障矩阵

| 序号 | 表名（`LockPlan` 层级） | 主键 / 反查索引 | 空集合 / 增删 PK | 稳定保护根与读写屏障 | 复核与 Current-Read 时机 | 锁类型与错误/重试语义 |
|---:|---|---|---|---|---|---|
| 1 | `policy_guard` (`10,0`) | PK `(policy_domain_key)` | 可 / 可 | 自身 PK；读 L10 `S` / 写 L10 `X` | 阶段 1 L10 直接 PK `FOR SHARE` | PK S 锁（缺行短暂 gap）；缺失或版本/哈希漂移 → 回滚重试（≤3）→ `503` |
| 2 | `principal_mapping_guard` (`20,0`) | PK `(principal_mapping_domain_key)` | 可 / 可 | 自身 PK；读 L20 `S` / 写 L20 `X` | 阶段 1 L20 直接 PK `FOR SHARE` | PK S 锁；缺失或漂移 → 回滚重试 → `503` |
| 3 | `principal_mapping_domain` (L20 附属) | PK `(principal_mapping_domain_key)`；`uk_1` | 可 / 可 | `principal_mapping_guard` | 阶段 1 L20 紧随 Guard 后 PK `FOR SHARE` | PK S 锁；校验 version/hash == Guard，不等 → `503` |
| 4 | `experiment_principal` (L20 附属，**跨域共享**) | PK `(principal_id)`；`uk_1(principal_key)` | 可 / 可 | **自身 PK（不依赖单一映射域）**；读 L20 `S` / 写 L20 `X` | 阶段 1 L20 直接 PK `FOR SHARE` | PK S 锁串行化跨域 `enabled` 切换；缺失或 `enabled=0` → **`401`** |
| 5 | `principal_membership` (L20 附属) | PK `(principal_id, domain_key, dimension, member_key)`；`ix_1(domain_key, principal_id)` | **可** / 可 | `principal_mapping_guard(M1)` + `experiment_principal(P)` | **检查点 V1**（持 L20 屏障后 `T_ver1` 复核 PK 集）→ 阶段 1 按序 PK `FOR SHARE` | 漂移 → 整事务回滚重试；健康域空集合合法（按 `P04-A16` 返 **`404`**） |
| 6 | `logical_document` (`30,0`) | PK `(logical_document_id)`；`uk_1` | 可 / 可 | **自身 PK，且兼任 L60/L90 文档集合屏障**；读 L30 `S` / 写 L30 `X` | 阶段 1 L30 直接 PK `FOR SHARE`（**在 V2 前取得**） | 缺行短暂 PK gap 锁随即回滚 → **`404`** |
| 7 | `access_scope_binding` (`60,10`) | PK `(binding_id)`；`ix_1(logical_document_id, status)` | 可 / 可 | `policy_guard` [L10] + `logical_document(D)` [L30] | **检查点 V2**（持 L30 屏障后 `T_ver2` 复核 active PK 集）→ 阶段 1 PK `FOR SHARE` | 零范围 `FOR SHARE`；漂移 → 回滚重试；稳定计数 `!=1` → `503` |
| 8 | `access_scope` (L60 附属) | PK `(access_scope_id)`；`uk_1` | 否 / 否 | `policy_guard` [L10] | 阶段 1 L60 PK `FOR SHARE` | PK S 锁；校验 `policy_domain_key`/`policy_version` |
| 9 | `access_scope_member` (L60 附属) | PK `(access_scope_id, dimension, member_key)` | **可** / 可 | `policy_guard` [L10] | **检查点 V2**（`T_ver2` 复核 PK 集）→ 阶段 1 按序 PK `FOR SHARE` | 空集合合法（`UNRESTRICTED` 或空 `ALLOW_SET`）；与 ACL JSON 双向全等对账 |
| 10 | `acl_version` (`60,20`) | PK `(acl_version_id)`；`uk_1`、`uk_2`（7 元组） | 否 / 否 | 历史不可变；有效指针受 L10+L30 保护 | 阶段 1 L60 PK `FOR SHARE` | PK S 锁；SHA-256 + 规范 JCS + 14 字段对账 |
| 11 | `policy_version` (`60,30`, 复合) | PK `(policy_domain_key, policy_version)` | 否 / 否 | `policy_guard` [L10]；历史不可变 | 阶段 1 L60 复合 PK `FOR SHARE`（长度前缀排序） | 复合 PK S 锁；校验 `policy_hash` |
| 12 | `policy_definition` (`60,40`, 复合) | PK `(policy_domain_key, policy_version)` | 否 / 否 | `policy_guard` [L10]；历史不可变 | 阶段 1 L60 复合 PK `FOR SHARE` | 复合 PK S 锁；SHA-256 + 规范 JCS + 22/4 白名单解码 |
| 13 | `policy_binding` (L60 附属) | PK `(binding_id)`；`ix_2(logical_document_id, status)` | 可 / 可 | `policy_guard` [L10] + `logical_document(D)` [L30] | **检查点 V2**（`T_ver2` 复核 active PK 集）→ 阶段 1 PK `FOR SHARE` | 零范围 `FOR SHARE`；漂移 → 回滚重试；稳定计数 `!=1` 或漂移 → `503` |
| 14 | `principal_mapping_dependency` (`90,50`, 复合) | PK `(principal_mapping_domain_key, logical_document_id)`；`ix_1(logical_document_id, domain_key)` | 可 / 可 | `principal_mapping_guard` [L20] + **`logical_document(D)` [L30]** | **检查点 V2**（持 L30 屏障后 `T_ver2` 复核 `D` 的全量依赖 PK）→ 阶段 1 复合 PK `FOR SHARE` | **关键证明**：写方插新域 `M2` 必持 `logical_document(D)` X 锁，故 V2 在 L30 后必能检出 `M2`；多域/0 域 → `503` |

完整 14 表结构化 JSON 见 `experiments/evidence/p02a-a031-lock-closure-research/14-table-protection-barrier-matrix.json`。

---

## 4. 方案 C 候选协议细则（§9.1～§9.6）

### 4.1 三类事务职责与分层复核时序（§9.1、§9.2）

1. **阶段 0 探索事务（`T_disc`）**：`REPEATABLE READ`、`READ ONLY`、普通非锁定 `SELECT` 发现 14 表预规划主键闭包，随即 `rollback()` 并归还连接。
2. **阶段 1 权威事务（`T_auth`，主连接池 `C1`）**：`REPEATABLE READ`、`READ ONLY`，**全程仅执行主键等值 `SELECT ... FOR SHARE`**，严格遵循 `LockPlan.ORDER`（L10 → L20 → L30 → L60 → L90），**全部 14 表权威字段 100% 源自 `T_auth` current-read**。
3. **独立新鲜集合复核事务（`T_ver1`、`T_ver2`，独立复核连接池 `C2`）**：仅读取集合主键列、零加锁，不得作为授权数据来源：
   - **检查点 V1（紧随 L20 `principal_mapping_guard` + `experiment_principal` `FOR SHARE` 后、进入 L30 前）**：`T_ver1` 复核 `principal_membership(P, M1)` 主键全集；若与阶段 0 不一致，**立即整体回滚 `T_auth` 并重试**；一致后 `T_auth` 按排序逐键 `FOR SHARE`。
   - **检查点 V2（紧随 L30 `logical_document(D)` `FOR SHARE` 后、进入 L60 前）**：`T_ver2` 一次性复核 `principal_mapping_dependency(D)`、`active access_scope_binding(D)`、`active policy_binding(D)` 与 `access_scope_member(scope_id)` 主键全集；**任何集合变化（含空→非空、新域 `M2`、新绑定 `B2`、策略域迁移）一律立即整体回滚 `T_auth` 并从阶段 0 重试，严禁持 L30 锁逆序补取 L10/L20 锁**。

### 4.2 写侧必要排他屏障（§9.3，仅限 A-03.1 合成 fixture 写方）

| 写操作场景 | 必须取得的排他屏障（严格遵循 `LockPlan.ORDER`） |
|---|---|
| 插入/删除/切换 active `access_scope_binding` 或 `policy_binding` | `policy_guard`（涉及新旧域按 UTF-8 升序）[L10] `FOR UPDATE` → `logical_document(D)` [L30] `FOR UPDATE` → 绑定 DML [L60] |
| 新增/删除 `access_scope_member` | `policy_guard(domain)` [L10] `FOR UPDATE` → 成员 DML [L60] |
| 启用/禁用 `experiment_principal` | `experiment_principal(P)` [L20] `FOR UPDATE` |
| 变更 `principal_membership` | `principal_mapping_guard(domain)` [L20] `FOR UPDATE` → `experiment_principal(P)` [L20] `FOR UPDATE` → 成员 DML |
| 新增/删除/迁移 `principal_mapping_dependency`（含空集合首次插入、单域→多域） | `principal_mapping_guard`（涉及全部域按 UTF-8 升序）[L20] `FOR UPDATE` → `logical_document(D)` [L30] `FOR UPDATE` → 依赖 DML [L90] |

> 本表仅约束 A-03.1 隔离实库合成 fixture 写方及未来写协议候选，**不批准 A-03.2 或任何正式权限写路径**。

### 4.3 快照新鲜性与 MySQL 8.4 官方依据（§9.4）

- 依据 [MySQL 8.4 RefMan §17.7.2.3 Consistent Nonlocking Reads](https://dev.mysql.com/doc/refman/8.4/en/innodb-consistent-read.html) 与 [§15.3.1 START TRANSACTION](https://dev.mysql.com/doc/refman/8.4/en/commit.html)：在 `REPEATABLE READ` 下，复用连接池连接若残留旧事务状态将读到旧 Read View。
- 因此 `T_ver1`/`T_ver2` 必须在 `T_auth` **已成功持有对应 `FOR SHARE` 屏障之后**，显式执行 `conn.rollback()` + `START TRANSACTION READ ONLY, WITH CONSISTENT SNAPSHOT`，建立严格晚于屏障获取时刻的新鲜 Read View，从而数学保证观测到所有在屏障建立前已提交的集合变更；查询完毕立即 `rollback()` 归还连接。

### 4.4 连接池资源死锁防护与错误分类（§9.5、§9.6）

- **连接池死锁根除**：严禁 `T_auth` 持有主池连接 `C1` 后从**同一个**有界连接池借用 `C2`（并发数等于池大小时必然发生 100% 池饥饿死锁）。推荐配置**独立有界只读复核池 `verifierReadOnlyPool`**（复用同一 `oa_a031_readonly` 账号与 `LabVerifiedConnections`，零新增数据库账号、零全局配置变更，短 `connectionTimeout` 如 `2000 ms`），使资源等待图严格无环（`primary -> verifier -> ∅`）。单池单测场景则前置 `Semaphore(floor(poolSize / 2))`。
- **精确错误与重试边界**：主体缺失/禁用 → `401`；文档不存在或正文/元数据不可见或健康域缺成员映射 → `404`；缺正文读取能力或 operation 能力 → `403`；多域/缺依赖/权威损坏/持续漂移超 3 次/死锁（1213）/锁超时（1205）→ 整事务回滚后按 `MAX_ATTEMPTS=3` 重试，耗尽返 `503 AUTHORITY_UNAVAILABLE`。

---

## 5. 输出前重授权线性化与安全边界（§10）

审查 `JdbcReadOnlyAuthority.revalidateBeforeOutput()`（L132–138）与 `AuthorizedRawReader.read()`（L35–50）：
- `evaluateWithReceipt()` 在返回 `Evaluation` 前已在 `finally` 中 `rollback()` 释放 `FOR SHARE` 锁；
- 因此 `revalidateBeforeOutput()` 返回 `ALLOW` 建立的是**点时刻线性化点 `t_reval`**（证明初次授权 `t_first` 与内容校验后的 `t_reval` 具备完全一致的 13 字段 `CapabilityDecisionReceipt`）；
- **精确时序语义**：
  - 撤销提交于 `t_revoke < t_reval`：**必须被 `t_reval` 拦截**（`404`/`403`/`503`），零受限字节输出；
  - 撤销提交于 `t_revoke > t_reval`：读操作按线性化语义定格于 `t_reval`，**不得将 `revalidateBeforeOutput()` 返回 `ALLOW` 夸大为“数据库锁跨越后续网络输出全程持续持有”**；唯一强制边界是**在 `t_reval` 成功前严禁向输出流刷新任何受限字节**。

---

## 6. 增量实库证伪测试矩阵（§11，`LIVE-09A～LIVE-09K`）

完整保留 L-035 已批准的 `LIVE-01～LIVE-08`（零删减），新增 **11 项**专门证伪方案 C 的实库场景（全部要求 `performance_schema.data_locks` / `data_lock_waits` 原始证据；本轮仅设计，全部 `NOT RUN`）：
- `LIVE-09A`（阶段 0 后、L10/30 前插新绑定 `B2`）、`LIVE-09B`（插新映射域依赖 `M2`）、`LIVE-09C`（删除/切换已有绑定）、`LIVE-09D`（空集合首次插入）、`LIVE-09E`（发现更早锁层新关系，验证零逆序补锁）、`LIVE-09F`（复核连接故意省略新鲜快照的负例对照）、`LIVE-09G`（复核期间合规写方被 `FOR SHARE` 阻塞）、`LIVE-09H`（跨域共享 `experiment_principal` 并发禁用）、`LIVE-09I`（主池饱和与复核池耗尽）、`LIVE-09J`（连续漂移超 `MAX_ATTEMPTS=3`）、`LIVE-09K`（`t_revoke < t_reval` 拦截 vs `t_revoke > t_reval` 线性化边界）。

详见 `experiments/evidence/p02a-a031-lock-closure-research/incremental-live-test-matrix.json`。

---

## 7. G01 恢复一致实际核验（§13）

于 `2026-12-12T16:21+08:00` 实际执行只读 `git ls-remote origin` 核验：
- `refs/heads/p02/a03-1-a04-foundations-20261210` = **`d5e0494c0a7a370da290b3948dd4ffbda90f26f3`**
- `refs/pull/15/head` = **`d5e0494c0a7a370da290b3948dd4ffbda90f26f3`**
- **结论**：**G01 已自然恢复一致**（ChatGPT 03 实查 PR #15 commits 共 19 条），未执行任何破坏性 Git 修复；**不再将 G01 视为当前 A-03.1 阻塞**；未来 M1 实际合并前仍须再次核验最新引用并另行取得负责人授权。
