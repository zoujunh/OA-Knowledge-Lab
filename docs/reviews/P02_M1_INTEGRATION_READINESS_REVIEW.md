# P02 / M1 基础设施集成前置核查报告

[Antigravity Pro / 正式验收归档与 M1 前置核查] [A-03.1 / L-039 / M1] [f1b68137bbb2888410e9363ea34acbedb10db989]

- **正式依据**：`WP-07 V0.3-R2`（`docs/tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md`）§8.1 依赖矩阵与 §8.2 里程碑退出凭据、`L-034`、`L-035～L-039`、`P01-02 V0.2.7` 冻结契约及 `DB-00～DB-06` 迁移文件。
- **核查性质**：本报告为**只读核查与静态分析结论**，未执行任何 `git merge`、`cherry-pick`、`rebase`、数据库操作或联合运行测试；**M1 当前状态仍为 `NOT ACCEPTED`**。

---

## 1. WP-07 §8.1 / §8.2 M1 前置依赖核验矩阵

依据 `WP-07 V0.3-R2` §8.2，M1 退出条件要求完成并实际验收：`A-01`、`A-02.1`、`A-02.2`、`A-03.1`、`A-04`（区分静态与真实 DB/JCS 证据），完成后方可进入 `A-05.1`（Raw 根与只读能力）及 `B-01` 组件（业务写仍关）。同时纳入 `C-01`（PR #14）作前端兼容性与保护参照。

| 依赖项 | 对应分支 / PR | 固定已验收 SHA | 当前状态 | 关键证据边界 |
|---|---|---|---|---|
| `A-01` | 已合入后续基线 | `bd6d1e5349d7a6d4084e4c2a31a61fc159ee3181` 祖先 | **OWNER ACCEPTED** | Maven 工程骨架与健康探针 |
| `A-02.1` | PR #10 / `p02/a02-1-g0-06-authorized` | `579b272dea6a3c40b688025c2495d5fe86b9234e`（`bd6d1e5` 为后续起点） | **OWNER ACCEPTED**（L-027） | 9 份冻结迁移 / 63 表零差异 / `MySQL84Lab` 恢复对账 |
| `A-02.2` | PR #13 / `p02/a02-2-shared-transaction-runtime` | `1c2c018ba608cf16b11b6a662be9957466648656` | **OWNER ACCEPTED**（L-034） | `DB-06`（`transactional_inbox`，64 表）、`A022JdbcConfiguration`、`JdbcTransactionalInbox`、`OutboxDelivery`、`LabRouteRegistrationTest` |
| `A-04` | PR #15 / `p02/a03-1-a04-foundations-20261210` | `5df9cc0cf77a98327d98d0c5590d7d1f27eddc24`（证据 `6e73df8d9c30cf2ccd79ecac2c2a9cfe138cb5ae`） | **OWNER ACCEPTED**（L-037） | Maven Wrapper 3.3.2（Windows）、161 测试、141 三语言、41,058 数值；`L-036` 风险门禁保留 |
| `A-03.1` | PR #15 / `p02/a03-1-a04-foundations-20261210` | `dbd08a2e2a527549253bc0b71ee7c5750c7f5cfa`（证据 `f1b68137bbb2888410e9363ea34acbedb10db989`） | **OWNER ACCEPTED**（L-039） | 167 测试、24 Policy/ACL 向量、`LIVE-01～08/09A～09K/10A～10H`、`C1～C3`；1213 死锁/正式 HTTP/M1 联合回归 `NOT RUN` |
| `C-01`（参照） | PR #14 / `p02/c01-frontend-shell` | `c032405c2256405d02344f6eb6a9d56340816772` | **OWNER ACCEPTED** | `frontend/*` 纯前端外壳，与后端文件 100% 不重叠 |

---

## 2. GitHub 实时引用与 G01 一致性核验

通过只读 `git ls-remote origin` 与 `git merge-base` 核验结果如下：

- `refs/heads/main`：`6e50bbcc2002dd9b3abd046b39093d3cbe6af429`（受保护，未修改）
- `refs/heads/p02/a02-2-shared-transaction-runtime` 与 `refs/pull/13/head`：**完全一致**，`1c2c018ba608cf16b11b6a662be9957466648656`
- `refs/heads/p02/c01-frontend-shell` 与 `refs/pull/14/head`：**完全一致**，`c032405c2256405d02344f6eb6a9d56340816772`
- `refs/heads/p02/a03-1-a04-foundations-20261210` 与 `refs/pull/15/head`：**完全一致**，`f1b68137bbb2888410e9363ea34acbedb10db989`（**G01 当前保持一致**；正式合并前仍须再次复核）
- 共同祖先 `merge-base(PR #13, PR #15)` = `merge-base(PR #14, PR #13)` = `merge-base(PR #14, PR #15)` = **`bd6d1e5349d7a6d4084e4c2a31a61fc159ee3181`**。

---

## 3. 跨分支源码、数据库、事务与依赖冲突分析

通过 `git merge-tree --write-tree --name-only 1c2c018ba608cf16b11b6a662be9957466648656 f1b68137bbb2888410e9363ea34acbedb10db989` 与逐文件 `git diff` 静态验证，得出以下精确结论：

### 3.1 文本合并冲突（仅 3 份管理文档，代码零文本冲突）

- `git merge-tree` 返回退出码 `1`，冲突文件**仅限以下 3 份治理文档**：
  1. `docs/DECISIONS.md`
  2. `docs/PROJECT_STATUS.md`
  3. `docs/WORK_LOG.md`
- `backend/`、`frontend/`、`experiments/` 目录**文本合并冲突数为 0**。但**零文本冲突不等于语义或编译兼容**，见 3.2 与 3.3 节静态发现的真实不兼容项。

### 3.2 关键语义/编译不兼容发现：`LabVerifiedConnections.OriginEvidence` 签名变更

- **PR #13（`1c2c018`）变更**：修改 `backend/src/main/java/com/oaknowledgelab/backend/persistence/LabVerifiedConnections.java` 第 104 行 `OriginEvidence.matches(...)` 第一参数由 `String serverUuid` 改为 `Connection connection`：
  `boolean matches(Connection connection, long connectionId, String loginIdentity) throws SQLException;`
- **PR #15（`f1b6813`）影响范围**：
  - `backend/src/main/java` 与 `backend/src/test/java` 中未直接构造 `OriginEvidence` lambda（`JdbcReadOnlyAuthorityTest` 仅 mock `LabVerifiedConnections`），因此 `backend` Maven 编译在静态签名上不受影响。
  - **但是 `experiments/a031/Live.java` 第 27 行**使用了 `(uuid,id,login)->hash(uuid).equals(UUID_HASH)&&id>0&&login.equals(R+"@localhost")`，按旧签名 `String uuid` 编译。若直接将 PR #13 与 PR #15 合并后编译 `experiments/a031/Live.java`，**将发生编译错误**，必须在集成适配时按 `Connection` 签名同步调整（通过 `LabMysqlSource` / 连接指纹或查询 `@@server_uuid`）。

### 3.3 数据库迁移双口径差异（9 份/63 表 vs 10 份/64 表）

- **PR #13（`1c2c018`）**：新增 `backend/db/migrations/DB-06__receiver_inbox.sql`（`transactional_inbox` 表），并同步更新 `backend/db/migration-version.mjs`、`verify-migrations.mjs`、`reconcile-physical-dictionary.mjs`、`audit-mysql84-compat.mjs` 及对应 `.test.mjs`。联合后数据库口径为 **10 份迁移、64 张表、129 条 FK**。
- **PR #15（`f1b6813`）**：未引入 `DB-06`，A-03.1 实库验证基于 `DB-00～DB-05` + `FK-01～FK-03` 共 **9 份冻结迁移、63 张表、129 条 FK**；`experiments/a031/Window.java` 对表数、清理与字典对账均按 63 表口径。
- **集成要求**：M1 联合集成必须统一使用 **10 份迁移（`DB-00～DB-06` + `FK-01～FK-03`）、64 张表** 口径验证字典与清理，不得在 64 表库上直接硬套 63 表断言，亦不得删除 `DB-06`。

### 3.4 兼容与无冲突组件核验

| 核验维度 | 核验结论 | 依据 |
|---|---|---|
| `backend/pom.xml` 与 `application.properties` | **零差异、零依赖冲突** | PR #13 与 PR #15 相对 `bd6d1e5` 均未修改 `pom.xml` 或 `src/main/resources` |
| `LabMysqlSource` 与 `LabPooledConnections` | **签名兼容** | PR #13 仅增强会话属性（`allowLoadLocalInfile=false`、UTC、`utf8mb4`）与 `loginTimeoutSeconds` 支持，兼容 `JdbcReadOnlyAuthority` 与 `Live.java` 调用 |
| Spring Bean 与 MVC 路由 | **零碰撞** | PR #15 未新增 `@Controller`/`@Configuration`；PR #13 的 `A022JdbcConfiguration` 与 `LabRouteRegistrationTest`（仅允许 `/api/lab/v1/health` 与 `/error`）不受破坏 |
| `LockPlan` 与 `JdbcReadOnlyAuthority` | **兼容** | PR #13 未修改 `LockPlan.java`；`JdbcReadOnlyAuthority` 仅依赖 `LabPooledConnections` 与 `LockPlan` |
| Maven Wrapper `3.3.2`（PR #15） | **兼容** | PR #13 遗留无 Wrapper 状态，合并后统一以 `backend/mvnw.cmd`（`only-script`，Maven 3.9.9）作为构建入口，可同时覆盖 PR #13 与 PR #15 测试 |
| 前端 `C-01`（PR #14） | **文件完全不相交** | 仅涉及 `frontend/*`；前端代理策略与 `/api/lab/v1/health` 保持兼容 |

---

## 4. M1 联合测试与 A-04 / A-03.1 成果保护要求

当前两分支各自的构建与测试证据**只能证明各自独立分支通过**，**不能代替跨分支合并后的联合回归**。M1 实施分支必须新增或联合执行以下验证：

1. **全量构建与离线回归保护**：使用 `backend/mvnw.cmd -B clean verify` 执行合并后的完整测试集（预期覆盖 PR #13 新增的 `A022*`/`L028*`/`LabRouteRegistrationTest` 与 PR #15 的 167 项，包括 A-04 `141` 三语言 + `41,058` 数值位型 + Policy/ACL `24` 向量，严禁回归）。
2. **双口径迁移与物理字典验证**：运行合并后 `backend/db/*.mjs` 测试，并在全新隔离测试库上完成 **10 份迁移（64 表）** 零差异对账。
3. **A-02.2 + A-03.1 跨模块实库联合运行测试**：在同一受控 `MySQL84Lab` 隔离库中，验证共享 `LabMysqlSource`、`LabVerifiedConnections`（新 `OriginEvidence` 签名）、`LabPooledConnections` 与 `JdbcReadOnlyAuthority` 双池并发协作，验证 A-02.2 事务/Outbox/Inbox 写入与 A-03.1 只读 Guard 并发共存且无池化状态污染或未授权表访问。
4. **MVC 路由保护**：`LabRouteRegistrationTest` 保持 PASS，确保未意外暴露业务路由或写入口。

---

## 5. M1 完成后 `A-05.1` 启动门禁检查（依据 WP-07 §8.1 / §8.2）

- `WP-07` §8.1 规定 `A-05.1`（Raw 根与只读能力）依赖 `A-02.1` + `A-03.1` + `A-04`。
- `WP-07` §8.2 明确 M1 退出凭据后方可进入 `A-05.1` 与 `B-01` 组件，且**业务写入口（`A-05.2`、`A-03.2`）继续关闭**。
- 因此，**`A-05.1` 启动仍需同时满足**：
  1. 本次 M1 集成执行通过联合回归与实库联合测试并获独立审查及负责人验收；
  2. `P02-G0` 及 `WP-07` §9、§10 适用门禁核验；
  3. 负责人对 `A-05.1` 的明确启动授权（不得仅凭 M1 准备或合并自行启动 `A-05.1`）。

---

## 6. M1 前置核查总结论

- **明确结论**：**满足开展授权后非破坏性 M1 集成准备与执行方案的条件（`CONDITIONALLY READY FOR AUTHORIZED M1 EXECUTION`），但当前 `M1` 仍为 `NOT ACCEPTED`，尚不满足直接合并 `main` 或宣布 M1 完成的条件。**
- **实际执行 M1 集成前仍需满足的前置条件**：
  1. 负责人批准独立集成分支创建与非破坏性合并 PR #13 + PR #15（`D-M1-01`）；
  2. 负责人批准 `experiments/a031/Live.java` `OriginEvidence` 签名适配及 64 表校验口径统一（`D-M1-02`）；
  3. 负责人专项批准 M1 联合实库测试的目标隔离 schema（如新建 `oa_knowledge_lab_m1`）与临时最小账号授权窗口，**严禁复用 `L-035` 已锁定账号**（`D-M1-03`）；
  4. 明确 `PR #14`（`C-01` 前端）是否同期纳入联合或继续保持独立（`D-M1-04`）。
