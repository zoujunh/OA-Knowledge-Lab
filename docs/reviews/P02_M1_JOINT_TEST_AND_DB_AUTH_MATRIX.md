# P02 / M1 联合测试接线、L-039 证据引入与数据库最小权限矩阵

[Antigravity Pro / M1 集成方案定向修订] [P02 / M1 / M1-R01～R03] [基线 4e35e584ba25e09bb5b095703438d1bf6c5ab70b]

> **状态声明：CANDIDATE PROPOSAL V1.1 — PENDING SECOND INDEPENDENT REVIEW & OWNER AUTHORIZATION。**
> 本矩阵与 [P02_M1_INTEGRATION_EXECUTION_PROPOSAL.md](../tasks/P02_M1_INTEGRATION_EXECUTION_PROPOSAL.md) 配套，所有实库运行状态当前均为 `NOT RUN`。

---

## 1. M1-R01｜既有 JDBC/测试复用与 M1 专用接线矩阵

| 组件 / 文件 | 来源分支 | 当前绑定与约束 | M1 复用结论 | M1 专用接线方案 |
|---|---|---|---|---|
| `A022JdbcConfiguration.java` | PR #13 | 硬编码 `SCHEMA=oa_knowledge_lab_a022`、`USER=oa_a022_runtime`、环境变量 `OA_A022_*` | **配置类本身不直接复用**；静态工具方法 `verifyOriginAndTls(conn,id,login,user,schema)`、`verifyTrustStore`、`fingerprint()`、`newPool()` **可复用** | `M1JdbcAdapter` 调用 `verifyOriginAndTls(..., user, "oa_knowledge_lab_m1")` 并覆写 `fingerprint()` 的库名/账号字段 |
| `A022MysqlRuntimeTest.java` | PR #13 | `@EnabledIfEnvironmentVariable(OA_A022_RUN_MYSQL)`；`startApplication()` 绑定 `A022JdbcConfiguration` | **不可直接复用**于 `oa_knowledge_lab_m1`；跳过不得算通过 | 测试场景逻辑（漂移驱逐、锁超时、Deadlock、ControlStore/Outbox）由 `M1JointMysqlRuntimeTest` 通过 `m1A022Pool` 显式执行 |
| `L028DictionaryTest.java` | PR #13 | `SCHEMA=oa_knowledge_lab_a022_l028`；提供 3 参数 `verified(schema, user, credVar)` | **3 参数 `verified(...)` 可复用** | 由 `M1JdbcAdapter` 传入 `("oa_knowledge_lab_m1", "oa_m1_receiver", ...)` |
| `L028InboxPhysicalTest.java` & `L028ReceiverMysqlTest.java` | PR #13 | `@EnabledIfEnvironmentVariable(OA_L028_RUN_*)`；内部 `receiver()` 硬编码 `oa_l028_receiver` 与旧库 | **不可直接复用** | 由 `M1JointMysqlRuntimeTest` 通过 `m1ReceiverPool` 复现 `transactional_inbox` `ck_64_*` / `uk_1` / `PRIMARY` / 去重 / `stale` / 回滚测试 |
| `experiments/a031/Window.java` & `Live.java` | PR #15 | 硬编码 `oa_knowledge_lab_a031`、5 个 `oa_a031_*` 账号、9 迁移/63 表；`Live.java:27` `OriginEvidence` 使用旧 `String` 首参 | **不可直接复用**（存在编译不兼容与 63 表口径差异） | 由 `M1JdbcAdapter` 将 `OriginEvidence` 适配为 `(conn, id, login)`，并由 `M1JointMysqlRuntimeTest` 使用 `m1A031PrimaryPool`/`m1A031VerifierPool` 执行 C1～C3 与双池并发 |
| 生产核心类（`LabMysqlSource`、`LabVerifiedConnections`、`LabPooledConnections`、`JdbcControlStore`、`OutboxDelivery`、`JdbcTransactionalInbox`、`JdbcReadOnlyAuthority`、`PhysicalAuthorityRows`、`ReadAuthorization`、`PolicyAclSnapshotDecoder`、`LockPlan`） | PR #13 + PR #15 | 无旧库名硬编码；`LabRouteRegistrationTest` 仅保护 `/api/lab/v1/health` 与 `/error` | **全部直接复用**（零修改生产代码） | 在 `M1JointMysqlRuntimeTest` 中联合运行 A-02.2 写入与 A-03.1 双池只读并发用例 |

---

## 2. M1-R02｜`L-039` 归档进入集成证据链校验表

1. **合并序列**（起点 PR #13 `1c2c018ba608cf16b11b6a662be9957466648656`）：
   - `git merge --no-ff f1b68137bbb2888410e9363ea34acbedb10db989`（PR #15）
   - `git merge --no-ff 4e35e584ba25e09bb5b095703438d1bf6c5ab70b`（L-039 正式归档）
2. **三份冲突治理文档合并规则**：仅 `docs/DECISIONS.md`、`docs/PROJECT_STATUS.md`、`docs/WORK_LOG.md` 允许人工按原文顺序整合，必须完整包含 `L-001～L-034`（PR #13）+ `L-035～L-038`（PR #15）+ `L-039`（`4e35e58`）全部决策正文，禁止摘要替代。
3. **冻结来源 Blob 对账清单（须与 `4e35e58` 100% 一致）**：

| 文件路径 | `4e35e58` 冻结 Blob SHA |
|---|---|
| `docs/acceptance/P02A_A031_L039_FINAL_OWNER_ACCEPTANCE.md` | `5ef6e1dfbc1deae0f3b92b09724837838a82923d` |
| `docs/reviews/P02_M1_INTEGRATION_READINESS_REVIEW.md` | `92fff95792ba451aa5e6766ac480785e380a3d64` |
| `experiments/evidence/p02a-a031-l039-m1-readiness/l039-owner-acceptance-record.json` | `ed79cb30e45cca6eb7531f52c648fcd7f548f7ba` |
| `experiments/evidence/p02a-a031-l039-m1-readiness/m1-git-refs-and-merge-tree-check.json` | `f1b4bfdf04a61c517b382343a328cc57e984219c` |
| `experiments/evidence/p02a-a031-l039-m1-readiness/m1-prerequisite-and-conflict-matrix.json` | `d41029e3e79f2b3fcb695e53a32a3720dbadeaca` |
| `experiments/evidence/p02a-a031-l039-m1-readiness/SHA256SUMS.txt` | `7b7e45f2f27210ff056c83af7df18d7d42aa5d90` |

---

## 3. M1-R03｜`oa_knowledge_lab_m1` 7 账号最小权限与收口矩阵

- **目标实例**：`MySQL84Lab`（8.4.13），`127.0.0.1:3307`，`server_uuid` SHA-256 `26c7505239b19f383389ab11cddd87e528352ba712da09ee8af46a31012b7e8b`，`datadir` SHA-256 `fe84ec1f3dd5e7474b54749f3258c067646c8bff18c94d251866fdfc7369de27`。
- **唯一目标 Schema**：`oa_knowledge_lab_m1`（`utf8mb4` / `utf8mb4_0900_bin`，10 份迁移 / 64 张表 / 129 条 FK）。
- **连接与凭据纪律**：所有 7 个临时账号均为 `@'127.0.0.1'`、`REQUIRE SSL`、`sslMode=VERIFY_IDENTITY`、PKCS12 `oa-lab-ca`（`CA_DER_SHA256=e79c2cf08355c72dbfb3fa0b42925ab4bf4938890408c8ba48a04f958afce300`）、内存随机口令（禁止落盘/提交 Git）、零 `WITH GRANT OPTION`。

| # | 临时账号（`@'127.0.0.1'`） | 授权对象与逐表最小权限 | 用途与负例保护 | 生命周期与收口 |
|---|---|---|---|---|
| 1 | `oa_m1_migrator` | `oa_knowledge_lab_m1.*`：`CREATE, ALTER, INDEX, REFERENCES, SELECT` | 仅执行 `DB-00～DB-06` + `FK-01～FK-03` 共 10 份冻结迁移 | 建表与字典核验后**立即** `REVOKE` + `ACCOUNT LOCK`（3118） |
| 2 | `oa_m1_a022_runtime` | `idempotency_record`, `idempotency_attempt`, `transactional_outbox`, `logical_document`：`SELECT, INSERT, UPDATE`；`audit_event`：`SELECT, INSERT` | A-02.2 控制面、Outbox 与漂移驱逐；保留 `audit_event` `DELETE` 返回 `1142` 负例 | 窗口结束（含 `finally`）撤权 + `ACCOUNT LOCK`（3118） |
| 3 | `oa_m1_receiver` | `transactional_inbox`：`SELECT, INSERT`；`transactional_outbox`, `search_index_generation`：`SELECT, UPDATE`；`topic_generation`, `publication_event`, `policy_guard`：`SELECT` | L-028 收件端幂等去重、`stale` 判定与 `ck_64_*`/`uk_1`/`PRIMARY` 物理测试 | 窗口结束（含 `finally`）撤权 + `ACCOUNT LOCK`（3118） |
| 4 | `oa_m1_a031_readonly` | 仅 14 张 A-03.1 读取表（`policy_guard`, `policy_definition`, `policy_version`, `policy_binding`, `acl_version`, `access_scope`, `access_scope_member`, `access_scope_binding`, `principal_mapping_guard`, `principal_mapping_domain`, `experiment_principal`, `principal_membership`, `principal_mapping_dependency`, `logical_document`）：`SELECT` | A-03.1 双连接池 current-read 与 `C1` `1142` 越权负例 | 窗口结束（含 `finally`）撤权 + `ACCOUNT LOCK`（3118） |
| 5 | `oa_m1_fixture_writer` | 可变测试表（`policy_guard`, `policy_binding`, `access_scope`, `access_scope_member`, `access_scope_binding`, `principal_mapping_guard`, `principal_mapping_domain`, `experiment_principal`, `principal_membership`, `principal_mapping_dependency`, `logical_document`, `idempotency_record`, `idempotency_attempt`, `transactional_outbox`, `search_index_generation`, `topic_generation`）：`SELECT, INSERT, UPDATE, DELETE`；不可变历史表（`acl_version`, `policy_version`, `policy_definition`, `audit_event`, `publication_event`, `transactional_inbox`）：`SELECT, INSERT, DELETE`（无 `UPDATE`） | 装载/撤销并发测试数据并在结束时清空全部测试表；不可变历史表禁 `UPDATE` | 清理 64 表后撤权 + `ACCOUNT LOCK`（3118） |
| 6 | `oa_m1_observer` | `oa_knowledge_lab_m1.*`：`SELECT` | 导出 64 表物理字典零差异报告 & 清理后逐表核验 `COUNT(*)=0` | 确认 64 表全零后撤权 + `ACCOUNT LOCK`（3118） |
| 7 | `oa_m1_diagnostic` | `performance_schema.data_locks`, `performance_schema.data_lock_waits`：`SELECT` | 联合并发锁图、`C3` 物理锁序与等待边取证 | 窗口结束（含 `finally`）撤权 + `ACCOUNT LOCK`（3118） |

- **受保护环境（严禁触及或查询业务表）**：`MySQL81`、正式 OA 仓库与数据库、`oa_knowledge_lab`、`oa_knowledge_lab_a021`、`oa_knowledge_lab_a021_restore`、`oa_knowledge_lab_a022`、`oa_knowledge_lab_a022_l028`、`oa_knowledge_lab_a022_l028_restore`、`oa_knowledge_lab_a031` 以及 `L-035` 已锁定账号。
