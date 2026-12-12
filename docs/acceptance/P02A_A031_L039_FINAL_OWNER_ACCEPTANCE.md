# P02a / A-03.1 正式验收归档记录（L-039）

[Antigravity Pro / 正式验收归档与 M1 前置核查] [A-03.1 / L-039 / M1] [f1b68137bbb2888410e9363ea34acbedb10db989]

- **仓库**：`https://github.com/zoujunh/OA-Knowledge-Lab`（依据 `L-037 D-A04-04` 由项目负责人主动公开；正式 OA 仓库与数据库严格保持私有隔离）
- **正式决策编号**：`L-039`（已核验 `f1b6813:docs/DECISIONS.md` 最新为 `L-038`，`L-039` 无编号冲突）
- **归档日期**：2026-12-12
- **归档分支与起点**：`docs/p02a-l039-a031-final-acceptance`（基于 `f1b68137bbb2888410e9363ea34acbedb10db989` 创建，仅归档管理文件、核查报告与结构化证据，零修改生产源码、测试源码、冻结 DDL/迁移、`LockPlan` 或其他分支）

---

## 1. 负责人正式验收原文与决策范围

- **项目负责人回复原文**：
  > 全部通过，批准下一阶段

- **对应独立审查结论**：ChatGPT（03）提交的 A-03.1 Stage B 最终独立审查结论：
  `A-03.1 STAGE B: TECHNICAL REVIEW PASSED WITH RESIDUAL CONDITIONS`

- **验收范围说明**（严格区分负责人回复原文与限定范围说明，不将展开说明伪称为负责人逐字回复）：
  - 在 `L-035`、`L-036`、`L-037`、`L-038` 限定范围内，正式验收 **A-03.1 Stage B**（用户身份与权限只读基础、Policy/ACL 正式解码、14 表物理读取闭包、双连接池 current-read、`C1～C3` 隔离实库验证及清理收口）。
  - 批准开展 **M1 基础设施集成前置核查与执行方案编制**；**M1 实际 Git 合并与跨分支实库联合回归仍须在通过前置核查与独立核验后另行确认授权**。
  - **不授权** `A-03.2` 正式权限写路径、`A-05.2`、`B-07` 或其他未满足依赖的开发任务，**不解除** `L-036` 正式发布安全门禁，**不提前将 `A-03` 顶层任务标记为已完成**。

---

## 2. 固定验收基线

| 对象 | 固定完整 SHA | 说明 |
|---|---|---|
| A-03.1 实际测试源码 | `dbd08a2e2a527549253bc0b71ee7c5750c7f5cfa` | Codex Plus 实施 L-038 双池 current-read、binding-aware 重授权与隔离 LIVE harness |
| A-03.1 最终证据交付 | `f1b68137bbb2888410e9363ea34acbedb10db989` | `p02/a03-1-a04-foundations-20261210` 及 `refs/pull/15/head` 当前 HEAD |
| L-035 正式归档 | `dabf6ad632089ddd0a9d443e12ed8774bf3a595a` | PolicyDefinition / ACL Snapshot 契约与 `oa_knowledge_lab_a031` 专项授权 |
| L-036 正式归档 | `7bec88f75cd86e25f9655bf43108c0ea0bfae371` | D-17 风险控制、Wrapper 授权与正式发布安全门禁 |
| L-037 正式归档 | `59f53b9ef746c2409fda7787f504ed4934676235` | A-04 正式验收（`5/29`）、`P02-D07` 本阶段关闭、A-03.1 Stage B 放行 |
| L-038 批准归档 | `e62b5ef926b43f5a410b3ae83550ff09ad794b4e` | 负责人批准方案 C 与 `C1～C3` 强制门禁归档 |
| L-038 已批准研究原件 | `1a9df45d60b5c0a1fcab28863116df89344e439e` | 修订版方案 C、R01～R05 整改及 `LIVE-09A～09K`/`LIVE-10A～10H` 设计 |

---

## 3. ChatGPT（03）独立审查结论与证据核验边界

- **独立审查结论**：`A-03.1 STAGE B: TECHNICAL REVIEW PASSED WITH RESIDUAL CONDITIONS`。
- **明确核验边界（严禁夸大）**：
  1. ChatGPT（03）基于固定 GitHub 提交（源码 `dbd08a2` 与证据 `f1b6813`）开展独立源码与结构化证据审查，**未在 Windows 主机或 MySQL84Lab 本机重新运行构建或实库测试**；不得将开发方原始测试记录描述为 ChatGPT 本机重跑。
  2. ChatGPT（03）对 `experiments/evidence/p02a-a031-l035-l036-execution/l038/SHA256SUMS.txt` 中的 **7 份关键证据文件**独立复算了 SHA-256 摘要，**未对全部 38 份文件逐一独立复算**；不得将 7 份关键摘要复算写成 38 份全部独立复算。

---

## 4. 开发方实际测试与 C1～C3 实库验证记录（Codex Plus 交付）

以下均为开发方 Codex Plus 在 `dbd08a2e2a527549253bc0b71ee7c5750c7f5cfa` / `f1b68137bbb2888410e9363ea34acbedb10db989` 提交的原始运行与日志证据：

### 4.1 离线构建与三语言回归

| 验证项 | 开发方实测结果 | 证据来源 |
|---|---|---|
| Maven Wrapper `clean verify` | **167/167 PASS**（0 失败、0 错误、0 跳过） | `l038/maven-clean-verify.log` |
| Policy / ACL 三语言向量 | **24/24 PASS**（Java / Node / Python 一致） | `l038/a031-three-language-results.jsonl` |
| A-04 JCS 三语言向量 | **141/141 PASS** | `l038/three-language-results.jsonl` |
| 有限 binary64 数值位型 | **41,058 PASS** | `l038/numeric-run.log` |
| 63 表字典静态/实库对账 | **0 差异**（63 表、604 列、258 索引、129 FK、220 CHECK） | `l038/dictionary.json`, `l038/diff.json` |

### 4.2 隔离实库 LIVE 套件与 C1～C3 证据

- **唯一目标实例**：`MySQL84Lab`（8.4.13），`127.0.0.1:3307`，隔离测试库 `oa_knowledge_lab_a031`（CA SHA-256 `b519b8d48f291ef335e7ef770a6b0d80c73a91bb26d46c81f037de72c2552e31`，规范化路径复测通过 `preflight-normalized.txt`）。
- **覆盖用例**（`l038/acceptance-matrix.json` & `l038/live7.log`）：
  - 原有 `LIVE-01`、`LIVE-02A～02C`、`LIVE-03A～03B`、`LIVE-04A～04I`、`LIVE-05`、`LIVE-06A～06B`、`LIVE-07`、`LIVE-08`：全部 **PASS**。
  - 新增 `LIVE-09A～09K` 与 `LIVE-10A～10H`：全部 **PASS**。
- **`C1`（事务模式与数据库权限）**：`T_auth` 使用 `READ WRITE` + `REPEATABLE READ`，`T_disc`/`T_ver` 使用 `READ ONLY + WITH CONSISTENT SNAPSHOT`；`oa_a031_readonly` 执行三类 DML、建表、越界 `SELECT` 及写方对 3 张历史不可变表 `UPDATE` 均触发 MySQL `1142` 拒绝；双池复借复位（RR、读写标识 0、autocommit 1）与漂移驱逐验证通过，终态两池 `active=0`。
- **`C2`（输出前重授权五阶段线性化）**：日志以单调纳秒记录 `t_eval`（线性化点）→ 锁内 Receipt 构造 → `t_rb` → 锁外 `t_cmp` → `t_ret` → `t_out`；提前撤销经 `V1` 重试后 `NOT_VISIBLE`（0 字节）；晚撤销在 `t_rb` 后提交时当前输出 1 个合成字节且下一读拒绝；未宣称锁覆盖外部 I/O 或已接线正式 HTTP 输出。
- **`C3`（物理锁序与等待图）**：基于同一 `THREAD_ID` 与 `ENGINE_TRANSACTION_ID` 对照 `performance_schema.data_locks` 与 `data_lock_waits`，正常路径均为 `PRIMARY` `S,REC_NOT_GAP`；覆盖 `L10 policy_guard` → `L20` → `L30` → `L60` 七表顺位（`access_scope_binding → access_scope → access_scope_member → policy_binding → acl_version → policy_version → policy_definition`）→ `L90 dependency`；实测 9 个真实等待边与 `1205` 锁超时。

### 4.3 第四次失败试跑与后续复验历史（完整保留）

- `live1.log` 验证 `C1`、`live2.log` 验证逐键读取、`live3.log` 增加负对照。
- **`live4.log`（第 4 次试跑）FAIL**：角色撤销后测试探针仍假定存在 14 个记录锁，导致观察到 `503`（探针假设偏差已保留在 `live4.log` 与 `acceptance-matrix.json: "run4": "FAIL test probe, see live4.log"`）。
- `live5.log` 按撤销后实际 13 个键复验；接入正文摘要时首次 `javac` 提示 `t_ret` 探针 `SQLException` 未处理，经 fail-closed 修正后 `live6.log` 通过；`live7.log` 使用最终源码并通过全部回归与新增跨域/排序/首次恢复用例。早期失败与试跑日志完整保留，不篡改历史记录。

### 4.4 63 表清理、账号撤权与锁定记录

- 证据 `l038/window1.log` 记录：`oa_a031_observer` 核验 `oa_knowledge_lab_a031` 全部 **63 张表行数为 0**。
- `oa_a031_migrator` 先撤权并 `ACCOUNT LOCK`；清理确认后 `oa_a031_fixture_writer` 与 `oa_a031_diagnostic` 撤权并 `ACCOUNT LOCK`；三个临时账号登录均验证返回 `3118` 拒绝。
- `oa_a031_readonly`（仅 14 张读取表 `SELECT`）与 `oa_a031_observer`（仅 `oa_knowledge_lab_a031` `SELECT`）按 `L-035` 保留权限，内存随机口令未持久化。**严禁再次使用已清理并锁定的临时账号。**

---

## 5. 必须保留的残余风险与未完成事项

1. **MySQL `1213` 死锁未主动诱发**（`acceptance-matrix.json`：`deadlock1213: NOT RUN`）；实测覆盖 `1205` 超时，但不能外推永久无死锁。
2. **正式 HTTP 受限内容输出未接线**（`productionHTTP: NOT RUN`）；回环冒烟仅验证 `/api/lab/v1/health` 200 与未开放路由 404。
3. **M1 跨分支联合回归未执行**（PR #13 A-02.2 与 PR #15 A-03.1/A-04 尚未集成测试）。
4. **生产环境吞吐与并发压测未验证**。
5. **后续正式写方（A-03.2 等）仍必须遵守 `L-038` 已批准的排他屏障与外键隐含锁协议**，当前未批准任何正式权限写路径。
6. **`L-036` 正式发布安全门禁继续关闭**：保留 Spring Boot `3.2.5` 隔离开发限制、2 项 `REQUIRES REMEDIATION`、7 项 `UNKNOWN` 公告及 2 项许可证原文 `NOT VERIFIED` 记录。

---

## 6. 正式验收状态汇总（L-039 不变量）

| 项目 | 正式状态 | 说明 |
|---|---|---|
| **A-03.1（用户身份与权限读取）** | **`OWNER ACCEPTED`** | 依据 `L-039` 在 `L-035～L-038` 限定范围内正式验收通过 |
| **A-03.2（权限权威写路径）** | **`NOT AUTHORIZED`** | 尚未授权启动 |
| **A-03（顶层任务）** | **`INCOMPLETE`** | 仅完成 `A-03.1`，不得因 `A-03.1` 验收将 `A-03` 整体标为已完成 |
| **P02 已验收顶层任务计数** | **`5/29`** | `A-00`、`A-01`、`A-02`、`A-04`、`C-01`（维持不变） |
| **M1（系统基础设施联合验收）** | **`NOT ACCEPTED`** | 已进入前置核查与方案准备，尚未集成与联合验收 |
| **正式发布安全门禁（L-036）** | **`CLOSED`** | 仍禁止正式业务入口、非回环暴露与对外发布 |
