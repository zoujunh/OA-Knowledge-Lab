# P02a / A-03.1｜14 表读取闭包与物理锁序冲突决策矩阵（拟 L-038 候选）

`[Antigravity Pro / 候选决策矩阵] [P02a / A-03.1 / 拟 L-038 候选] [d5e0494c0a7a370da290b3948dd4ffbda90f26f3]`

- **日期**：2026-12-12
- **编号核验**：全仓既有最大正式决策编号为 `L-037`（`59f53b9ef746c2409fda7787f504ed4934676235`），拟登记 **`L-038`** 无冲突。
- **状态声明**：**所有候选事项均为 `CANDIDATE — PENDING INDEPENDENT REVIEW & OWNER APPROVAL`，未生效。** 不重复审批 `L-035`、`L-036`、`L-037` 已批准事项；P02 顶层正式验收维持 `5/29`，A-03.1 维持 `PARTIAL`。

---

## 1. 负责人集中裁定最小清单（拟 `L-038`：`D-L038-01～D-L038-05`）

| 候选编号 | 裁定事项 | 推荐决定 | 范围与不可逾越边界 |
|---|---|---|---|
| **`D-L038-01`** | **稳定屏障下的分层新鲜非锁定集合复核协议（方案 C）** | 批准在阶段 1 `T_auth`（严格按 `LockPlan.ORDER` 主键等值 `FOR SHARE`）持有 L20 屏障后执行 `T_ver1`、持有 L30 屏障后执行 `T_ver2`（均通过独立只读复核连接池 + `rollback()` + `START TRANSACTION READ ONLY, WITH CONSISTENT SNAPSHOT` 仅复核主键全集）；发现任何集合变化立即整事务回滚并重试（≤3）。 | 全部 14 表权威数据仍 100% 源自 `T_auth` `FOR SHARE` current-read；零 DDL、零迁移、零 LockPlan、零隔离级别、零新增账号/权限改动。 |
| **`D-L038-02`** | **写侧排他屏障协议约束** | 批准将 L10 `policy_guard` / L20 `principal_mapping_guard` & `experiment_principal` / L30 `logical_document` 排他 `FOR UPDATE` 屏障作为 A-03.1 合成 fixture 写方与并发测试的强制遵循协议。 | **仅限 A-03.1 隔离实库合成写测试**；严禁解释为批准 A-03.2 或任何正式权限写路径。 |
| **`D-L038-03`** | **输出前重授权线性化边界** | 确认 `revalidateBeforeOutput()` 建立点时刻线性化点 `t_reval`：所有提交早于 `t_reval` 的撤销必须阻断输出；`t_reval` 成功前严禁刷新受限字节；不宣称数据库锁跨越输出网络 I/O 持续持有。 | 不新增任何正式 HTTP 业务路由。 |
| **`D-L038-04`** | **增量实库证伪验收条件（`LIVE-09A～09K`）** | 在完整保留 L-035 `LIVE-01～08` 基础上，将 `LIVE-09A～09K`（含 `performance_schema.data_locks` / `data_lock_waits` 证据）纳入 A-03.1 实库退出验收。 | 唯一数据库目标仍限 `MySQL84Lab` 下 `oa_knowledge_lab_a031` 及 L-035 五账号权限上限。 |
| **`D-L038-05`** | **G01 恢复一致事实正式记录** | 正式记录 `refs/pull/15/head` 与 `refs/heads/p02/a03-1-a04-foundations-20261210` 已一致指向 `d5e0494c0a7a370da290b3948dd4ffbda90f26f3`（零破坏性修复），G01 不再阻塞 A-03.1。 | 未来 M1 实际合并前仍须重查最新引用并另行取得负责人合并授权。 |

---

## 2. 方案成立的必要前提与尚未证明的风险

### 2.1 方案 C 成立的四项必要前提

1. **写侧纪律成立**：所有修改 14 表集合成员的写事务必须按 `LockPlan.ORDER` 取得对应排他 `FOR UPDATE` 屏障（特别是修改 `principal_mapping_dependency` 与绑定时必须持 `logical_document(D)` `FOR UPDATE`）。
2. **复核快照严格新鲜**：`T_ver1`/`T_ver2` 必须在 `T_auth` 已持有屏障**之后**执行 `rollback()` + `START TRANSACTION READ ONLY, WITH CONSISTENT SNAPSHOT`，绝不复用旧 Read View。
3. **无环连接池隔离**：复核事务使用独立只读复核池（或单池 `Semaphore(floor(N/2))`），根除主池持锁等待次连接的池饥饿死锁。
4. **权威数据零降级**：`T_ver1`/`T_ver2` 仅核对主键集合，全部业务授权字段 100% 源自 `T_auth` 的主键等值 `FOR SHARE`。

### 2.2 尚未证明的风险（全部 `NOT RUN`）

- 真实 MySQL 8.4.13 InnoDB 在 14 表高并发下的实际 `performance_schema.data_locks` 锁图、隐含 FK 共享锁交互、缺失主键短暂 gap 锁影响及双连接池吞吐表现均**尚未实测（`NOT RUN`）**，须由 Codex 在 `L-038` 获批后通过 `LIVE-01～08` + `LIVE-09A～09K` 实证。

---

## 3. Codex 后续实施放行条件（待 ChatGPT 03 独立审查 + 负责人批准 L-038）

1. ChatGPT（03）完成对本提案与 7 份结构化证据的独立技术审查；
2. 项目负责人正式批准 `L-038`（`D-L038-01～D-L038-05`）并归档；
3. Codex 在既有实施分支基于 `d5e0494` 实现 14 表物理只读适配器（方案 C + 独立复核连接池），执行 L-035 `oa_knowledge_lab_a031` 隔离建库、9 份冻结迁移、五账号授权、`LIVE-01～08` + `LIVE-09A～09K` 全量实库验证、清理撤权与账号锁定，提交原始证据供 ChatGPT（03）独立审查。
