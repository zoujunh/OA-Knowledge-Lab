# P02 / M1 基础设施非破坏性集成执行候选方案（V1.1 定向修订版）

[Antigravity Pro / M1 集成方案定向修订] [P02 / M1 / M1-R01～R03] [基线 4e35e584ba25e09bb5b095703438d1bf6c5ab70b]

> **状态声明：CANDIDATE PROPOSAL V1.1 — PENDING SECOND INDEPENDENT REVIEW & OWNER AUTHORIZATION。**
> 本文件基于 ChatGPT（03）对 `4e35e584ba25e09bb5b095703438d1bf6c5ab70b` 的审查结论（`L-039 OWNER ACCEPTANCE ARCHIVE: INDEPENDENT REVIEW PASSED` / `M1 INTEGRATION PROPOSAL: REVISIONS REQUIRED BEFORE EXECUTION AUTHORIZATION`）完成定向修订。**保留 `L-039` 正式验收归档原件完全不变；未经负责人明确授权，不得执行 `git merge`、连接数据库、执行 DDL/DML、创建账号或启动 `A-05.1`。**

---

## 0. M1-R01～M1-R03 定向修订对照摘要

| 修订项 | 审查要求 | 本版（V1.1）修订落地 |
|---|---|---|
| **M1-R01** | 新隔离库与真实测试接线 | 逐项核验 PR #13（`A022JdbcConfiguration`、`A022MysqlRuntimeTest`、`L028*`）与 PR #15（`Window.java`、`Live.java`），明确可复用与不可直接复用边界；设计专用测试范围适配器 `M1JdbcAdapter` 与强制门禁入口 `M1JointMysqlRuntimeTest`，在同一 `oa_knowledge_lab_m1`（64 表）库联合覆盖 A-02.2 事务/Outbox/Inbox 与 A-03.1 Guard/双连接池读取；严禁将环境变量跳过的测试报为已执行。 |
| **M1-R02** | `L-039` 归档进入集成证据链 | 在保留 PR #13 与 PR #15 原始提交图的同时，使用 `git merge --no-ff 4e35e584ba25e09bb5b095703438d1bf6c5ab70b` 引入 `L-039` 完整提交与冻结 Blob；精确拼接 `L-001～L-039` 决策链，并通过 `git ls-tree` 逐 Blob 核验与 `4e35e58` 100% 一致，绝不以重写摘要替代原始归档。 |
| **M1-R03** | 独立数据库授权矩阵 | 为唯一新隔离库 `oa_knowledge_lab_m1`（`MySQL84Lab` 8.4.13，`127.0.0.1:3307`）制定 7 个临时账号上限的逐表最小权限矩阵、TLS/会话门禁、单次受控运行窗口、10 迁移/64 表对账、强制清理/`REVOKE`/`ACCOUNT LOCK`（3118）、失败回滚及 7 个历史 Lab 库/`MySQL81`/正式 OA 保护边界。 |

---

## 1. 集成策略与受保护对象

- **推荐独立集成分支**：`integration/p02a-m1-joint-regression`
- **受保护对象（集成过程中严禁修改）**：
  - `main`（`6e50bbcc2002dd9b3abd046b39093d3cbe6af429`）
  - PR #13（`p02/a02-2-shared-transaction-runtime` & `refs/pull/13/head`：`1c2c018ba608cf16b11b6a662be9957466648656`）
  - PR #14（`p02/c01-frontend-shell` & `refs/pull/14/head`：`c032405c2256405d02344f6eb6a9d56340816772`）
  - PR #15（`p02/a03-1-a04-foundations-20261210` & `refs/pull/15/head`：`f1b68137bbb2888410e9363ea34acbedb10db989`）
  - `L-039` 正式验收归档分支 `docs/p02a-l039-a031-final-acceptance`（`4e35e584ba25e09bb5b095703438d1bf6c5ab70b`）及 `L-035～L-038` 分支
  - 正式 OA 仓库/数据库、`MySQL81`、7 个历史 Lab schema、所有冻结 DDL/迁移与 `LockPlan.java`

---

## 2. M1-R02｜保留历史并引入 `L-039` 正式归档的非破坏性 Git 集成步骤

1. **启动门禁 G0-04**：执行 `git ls-remote origin` 复核 `main`、PR #13、PR #14、PR #15、`4e35e58` 引用与 `G01` 一致性。
2. **创建独立集成分支**：在独立 worktree 中以 PR #13（`1c2c018ba608cf16b11b6a662be9957466648656`）为起点创建 `integration/p02a-m1-joint-regression`。
3. **无损合入 PR #15**：执行 `git merge --no-ff f1b68137bbb2888410e9363ea34acbedb10db989`，完整保留 PR #13 与 PR #15 双线提交历史。
4. **无损引入 `L-039` 正式归档（`4e35e58`）**：
   - 执行 `git merge --no-ff 4e35e584ba25e09bb5b095703438d1bf6c5ab70b`（因 `4e35e58` 以 `f1b6813` 为直接父提交，可无损带入 `L-039` 全部原始文件与结构化证据提交历史）。
5. **精确解决 3 份治理文档合并冲突（保留 `L-001～L-039` 完整决策链）**：
   - 仅 `docs/DECISIONS.md`、`docs/PROJECT_STATUS.md`、`docs/WORK_LOG.md` 存在文本冲突。
   - `docs/DECISIONS.md` 严格按顺序完整保留 PR #13 的 `L-001～L-034` + PR #15 的 `L-035～L-038` + `4e35e58` 的 `L-039` 原文，不得改写或删减任何条目。
6. **强制 Blob 一致性校验**：合并后必须执行 `git ls-tree HEAD` 核验以下 6 个文件的 Git Blob SHA 与 `4e35e58` 完全一致：
   - `docs/acceptance/P02A_A031_L039_FINAL_OWNER_ACCEPTANCE.md` == `5ef6e1dfbc1deae0f3b92b09724837838a82923d`
   - `docs/reviews/P02_M1_INTEGRATION_READINESS_REVIEW.md` == `92fff95792ba451aa5e6766ac480785e380a3d64`
   - `experiments/evidence/p02a-a031-l039-m1-readiness/l039-owner-acceptance-record.json` == `ed79cb30e45cca6eb7531f52c648fcd7f548f7ba`
   - `experiments/evidence/p02a-a031-l039-m1-readiness/m1-git-refs-and-merge-tree-check.json` == `f1b4bfdf04a61c517b382343a328cc57e984219c`
   - `experiments/evidence/p02a-a031-l039-m1-readiness/m1-prerequisite-and-conflict-matrix.json` == `d41029e3e79f2b3fcb695e53a32a3720dbadeaca`
   - `experiments/evidence/p02a-a031-l039-m1-readiness/SHA256SUMS.txt` == `7b7e45f2f27210ff056c83af7df18d7d42aa5d90`

---

## 3. M1-R01｜既有 JDBC/测试复用审计与 M1 专用联合测试接线

详细逐项矩阵见配套文件 [P02_M1_JOINT_TEST_AND_DB_AUTH_MATRIX.md](../reviews/P02_M1_JOINT_TEST_AND_DB_AUTH_MATRIX.md)。核心审计与接线设计如下：

1. **不可直接复用的旧测试类（因硬编码旧 schema/旧账号或签名不兼容）**：
   - `A022MysqlRuntimeTest`：受 `@EnabledIfEnvironmentVariable(named="OA_A022_RUN_MYSQL", matches="true")` 门控，且 `startApplication()` 加载 `A022JdbcConfiguration` 硬编码 `oa_knowledge_lab_a022` / `oa_a022_runtime`（不可直接用于 `oa_knowledge_lab_m1`）。
   - `L028InboxPhysicalTest` & `L028ReceiverMysqlTest`：受 `OA_L028_RUN_MYSQL` / `OA_L028_RUN_FIXTURE` 门控，且无参 `receiver()` 绑定 `L028DictionaryTest.SCHEMA = "oa_knowledge_lab_a022_l028"` 与 `oa_l028_receiver`。
   - `experiments/a031/Window.java` & `Live.java`：`Window.java` 硬编码 `oa_knowledge_lab_a031`、5 个已锁定/留存的 `oa_a031_*` 账号、9 份迁移及 63 表校验；且 `Live.java:27` 的 `OriginEvidence` 3 参 lambda 仍按旧 `String` 首参编写，与 PR #13 `OriginEvidence(Connection, long, String)` 编译不兼容。
2. **可复用的底层生产与辅助组件**：
   - `LabMysqlSource`、`LabVerifiedConnections`、`LabPooledConnections`、`JdbcControlStore`、`OutboxDelivery`、`JdbcTransactionalInbox`、`JdbcReadOnlyAuthority`、`PhysicalAuthorityRows`、`ReadAuthorization`、`PolicyAclSnapshotDecoder`、`LockPlan`。
   - `A022JdbcConfiguration.verifyOriginAndTls(Connection, long, String, String expectedUser, String expectedSchema)`、`verifyTrustStore(Path)`、`fingerprint()`（复制并覆写 `schema_name` / `effective_account` / `login_identity`）及 `L028DictionaryTest.verified(schema, user, credVar)`。
3. **M1 专用联合测试适配器与入口（测试范围，不改变生产入口）**：
   - **`M1JdbcAdapter`（`backend/src/test/java/...`）**：严格绑定 `oa_knowledge_lab_m1`、使用 `A022JdbcConfiguration.verifyOriginAndTls(..., "oa_knowledge_lab_m1")` 与 `CA_DER_SHA256` 校验，为 4 个运行角色分别构建独立隔离池：`m1A022Pool`（`oa_m1_a022_runtime`）、`m1ReceiverPool`（`oa_m1_receiver`）、`m1A031PrimaryPool`（`oa_m1_a031_readonly`）、`m1A031VerifierPool`（`oa_m1_a031_readonly`），并将 A-03.1 `OriginEvidence` 适配为 PR #13 的 `Connection` 签名。
   - **`M1JointMysqlRuntimeTest`（显式执行门禁）**：必须显式核验运行计数 `> 0` 且不得将环境变量跳过的测试计为已执行；在同一 `oa_knowledge_lab_m1`（64 表）库中联合执行：（1）10 迁移 / 64 表物理字典零差异校验；（2）A-02.2 控制面、Outbox、锁超时与连接漂移驱逐；（3）L-028 `transactional_inbox` 约束、去重与回滚；（4）A-03.1 14 表 Guard/双连接池 current-read 与 C1～C3 复验；（5）**跨模块并发场景**：A-02.2 事务写入 `idempotency_record`/`transactional_outbox` 与 A-03.1 `JdbcReadOnlyAuthority` 双池并发读取同一库，验证零池污染与互不越权。

---

## 4. M1-R03｜`oa_knowledge_lab_m1` 独立数据库专项授权矩阵摘要

- **唯一目标实例**：`MySQL84Lab`（MySQL 8.4.13），`127.0.0.1:3307`，`server_uuid` SHA-256 `26c7505239b19f383389ab11cddd87e528352ba712da09ee8af46a31012b7e8b`，`datadir` SHA-256 `fe84ec1f3dd5e7474b54749f3258c067646c8bff18c94d251866fdfc7369de27`。
- **唯一新建隔离库**：`oa_knowledge_lab_m1`（`CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin`），执行全部 **10 份**冻结迁移（`DB-00～DB-06` + `FK-01～FK-03` = **64 张表、129 条 FK**）。
- **新建临时账号上限（共 7 个，全部 `@'127.0.0.1'` + `REQUIRE SSL` + 内存随机口令，零持久化）**：
  1. `oa_m1_migrator`：仅 `oa_knowledge_lab_m1.*` `CREATE, ALTER, INDEX, REFERENCES, SELECT`（建表完成后立即撤权并 `ACCOUNT LOCK`）。
  2. `oa_m1_a022_runtime`：`idempotency_record`、`idempotency_attempt`、`transactional_outbox`、`logical_document` 的 `SELECT, INSERT, UPDATE`，以及 `audit_event` 的 `SELECT, INSERT`（保留 `1142` 越权负例）。
  3. `oa_m1_receiver`：`transactional_inbox` 的 `SELECT, INSERT`，`transactional_outbox`、`search_index_generation` 的 `SELECT, UPDATE`，`topic_generation`、`publication_event`、`policy_guard` 的 `SELECT`。
  4. `oa_m1_a031_readonly`：仅 14 张 A-03.1 权威读取表的 `SELECT`（保留 `C1` `1142` 负例）。
  5. `oa_m1_fixture_writer`：A-03.1 与 A-02.2/L-028 可变测试表的 `SELECT, INSERT, UPDATE, DELETE`；不可变历史表（`acl_version`、`policy_version`、`policy_definition`、`audit_event`、`publication_event`、`transactional_inbox`）仅 `SELECT, INSERT, DELETE`（禁止 `UPDATE`）。
  6. `oa_m1_observer`：`oa_knowledge_lab_m1.*` `SELECT`（用于 64 表字典对账与清理后 64 表 `COUNT(*)=0` 审计）。
  7. `oa_m1_diagnostic`：`performance_schema.data_locks` 与 `performance_schema.data_lock_waits` `SELECT`。
- **收口、失败回滚与保护**：受控单次窗口结束（包括任何异常失败路径的 `finally` 块）必须清空全部 64 张表（`oa_m1_observer` 逐表确认 `COUNT(*)=0`），对全部 7 个临时账号执行 `REVOKE ALL PRIVILEGES, GRANT OPTION` 与 `ALTER USER ... ACCOUNT LOCK` 并验证登录返回 `3118`。严格保护 `MySQL81`、正式 OA 及全部 7 个历史 Lab schema。

---

## 5. 最小负责人待决清单（D-M1-01～D-M1-04 最终候选）

| 编号 | 待裁定事项 | 最终候选决策范围 |
|---|---|---|
| `D-M1-01` | M1 独立集成分支与 `L-039` 引入授权 | 授权创建 `integration/p02a-m1-joint-regression`，按 `M1-R02` 以 `--no-ff` 依次合并 PR #13（`1c2c018`）、PR #15（`f1b6813`）与 `L-039`（`4e35e58`），拼接 `L-001～L-039` 并校验 6 个冻结 Blob 一致性。 |
| `D-M1-02` | M1 联合测试适配器与 64 表口径授权 | 授权新增测试范围 `M1JdbcAdapter` 与 `M1JointMysqlRuntimeTest`（适配 `OriginEvidence(Connection, ...)` 签名、统一 10 迁移 / 64 表口径、禁止把跳过测试计为通过）；不修改历史验收分支、冻结 DDL、`LockPlan` 或 `pom.xml`。 |
| `D-M1-03` | `oa_knowledge_lab_m1` 专项数据库授权 | 授权在 `MySQL84Lab`（`127.0.0.1:3307`）新建唯一隔离库 `oa_knowledge_lab_m1` 与最多 7 个临时账号（按 `M1-R03` 逐表最小权限），在单次受控窗口完成 10 迁移、64 表对账与联合测试后强制清表、撤权并全部 `ACCOUNT LOCK`（3118）；严禁复用 `L-035` 旧账号。 |
| `D-M1-04` | `C-01`（PR #14）集成边界 | 确认 M1 仅集成后端基础设施（PR #13 + PR #15 + `L-039`），`C-01` 前端（PR #14，`c032405`）继续保持独立，仅保留 `/api/lab/v1/health` 路由兼容与 `LabRouteRegistrationTest` 回归保护，待后续 UI 联调再行集成。 |

---

## 6. M1 退出与 `A-05.1` 解锁条件

仅当 `integration/p02a-m1-joint-regression` 完成全量 `mvnw.cmd -B clean verify`、三语言回归（`141 + 24`）、10 迁移 / 64 表字典对账、`M1JointMysqlRuntimeTest` 联合实库回归与清理锁号，并经 ChatGPT（03）独立审查及负责人正式验收后，`M1` 方可由 `NOT ACCEPTED` 更新为 `OWNER ACCEPTED`；`A-05.1` 仍须依据 `WP-07` §8.1/§8.2 另行确认启动授权，业务写路径（`A-03.2`、`A-05.2`）与 `L-036` 发布安全门禁继续保持关闭。
