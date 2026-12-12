# P02a / A-03.1｜14 表读取闭包与物理锁序冲突决策矩阵（R01～R05 修订版｜拟 L-038 候选）

`[Antigravity Pro / 候选决策矩阵修订] [P02a / A-03.1 / 拟 L-038 候选] [上一提交 b013e2c1aa7265b67da9195904b6aef422300ca8]`

- **修订日期**：2026-12-12（响应 ChatGPT 03 独立审查 `R01～R05`）
- **编号核验**：全仓既有最大正式决策编号为 `L-037`（`59f53b9ef746c2409fda7787f504ed4934676235`），拟登记 **`L-038`** 无冲突。
- **状态声明**：**本矩阵全部为 `CANDIDATE — PENDING SECOND INDEPENDENT REVIEW & OWNER APPROVAL`，尚未获得负责人批准，真实数据库测试全部 `NOT RUN`。** 不重复审批 `L-035`、`L-036`、`L-037`；P02 顶层正式验收维持 `5/29`，A-03.1 维持 `PARTIAL`。

---

## 1. 负责人集中裁定最小清单（拟 `L-038`：`D-L038-01～D-L038-05`）

| 候选编号 | 裁定事项 | 修订后推荐决定 | 边界与不变量 |
|---|---|---|---|
| **`D-L038-01`** | **批准修订后的方案 C（含 R01 事务访问模式与 R02 Layer 60 完整锁序）** | 批准 `T_auth` 使用服务器 `READ WRITE`（JDBC `setReadOnly(false)`、`REPEATABLE READ`、零 DML、由 `oa_a031_readonly` `SELECT`-only 权限兜底，获批后由 Codex 同步调整 `JdbcReadOnlyAuthority.java` L106），严格按 `LockPlan.ORDER` 与 R02 Layer 60 七表顺位执行主键等值 `FOR SHARE`；`T_disc`/`T_ver1`/`T_ver2` 于独立只读复核池 `verifierReadOnlyPool` 执行 `START TRANSACTION READ ONLY, WITH CONSISTENT SNAPSHOT` 仅复核主键集合，发现漂移整事务回滚重试（≤3）。 | 零 DDL、零迁移、零新增 `LockPlan` rank、零新增数据库账号或权限；全部 14 表权威字段 100% 源自 `T_auth` current-read。 |
| **`D-L038-02`** | **批准 A-03.1 合成写方排他屏障协议（含 R04 FK 隐含锁纪律）** | 批准将 L10/L20/L30 排他 `FOR UPDATE` 屏障及隐含 FK 锁验证作为 A-03.1 合成并发测试写方强制纪律。 | **仅限 A-03.1 隔离实库合成写测试**；不批准 A-03.2 或正式权限写路径。 |
| **`D-L038-03`** | **确认 R03 输出前重授权五阶段线性化边界** | 正式将真实线性化点 `t_lin` 锚定于 `t_eval`（`T_auth` 内 `FOR SHARE` 锁仍持有期间），严格区分 `t_eval → t_rcpt → t_rb → t_ret → t_out`；禁止在 `t_ret` 返回 `ALLOW` 前刷新受限字节；不宣称未接线的正式 HTTP 输出已验证。 | 不新增正式 HTTP 业务路由。 |
| **`D-L038-04`** | **批准增量实库验收测试（`LIVE-09A～09K` + R05 `LIVE-10A～10H`）** | 完整保留 L-035 `LIVE-01～08`（零删减），将 `LIVE-09A～09K` 与 `LIVE-10A～10H` 全部纳入 `oa_knowledge_lab_a031` 实库验收（附 `performance_schema.data_locks` / `data_lock_waits` 证据）。 | 唯一目标仍限 `MySQL84Lab` 下 `oa_knowledge_lab_a031` 与 L-035 五账号上限。 |
| **`D-L038-05`** | **正式记录 G01 引用一致性恢复** | 正式记录 `refs/pull/15/head` 与 `refs/heads/p02/a03-1-a04-foundations-20261210` 已一致指向 `d5e0494c0a7a370da290b3948dd4ffbda90f26f3`（零破坏性修复），G01 不再阻塞 A-03.1。 | 未来 M1 实际合并前仍须复查最新引用并另行取得负责人合并授权。 |

---

## 2. 仍未证明的风险（全部 `NOT RUN`）

1. MySQL 8.4.13 + Connector/J 26.10.0 在 `oa_a031_readonly` 下的实际 `START TRANSACTION READ ONLY` vs `READ WRITE` + `FOR SHARE` 实测行为及池归还会话复位（待 `LIVE-10G`）。
2. 真实 14 表并发下的 `performance_schema.data_locks` 锁图、隐含 FK 共享锁交互、缺失 PK 短暂 gap 锁与无计划外锁断言（待 `LIVE-10A～10F`）。
3. InnoDB 锁死锁（1213）、`max_connections`、连接/锁超时（1205）、异常连接驱逐清理与 `(t_rb, t_ret)` 撤销竞争实测（待 `LIVE-09I/J`、`LIVE-10H`）。
4. 未接线的正式 HTTP 响应输出链路端到端验证（超出 A-03.1 范围，`NOT VERIFIED`）。
