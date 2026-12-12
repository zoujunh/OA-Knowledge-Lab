# P02 / M1 基础设施非破坏性集成执行候选方案

[Antigravity Pro / 正式验收归档与 M1 前置核查] [A-03.1 / L-039 / M1] [f1b68137bbb2888410e9363ea34acbedb10db989]

> **状态声明：CANDIDATE PROPOSAL — PENDING INDEPENDENT REVIEW & OWNER AUTHORIZATION。**
> 本文件仅作为 M1 集成执行的候选方案提交独立审查与项目负责人裁定。**未经负责人明确书面授权，不得创建集成分支、执行 `git merge`、连接数据库或启动 `A-05.1`。**

---

## 1. 集成策略与受保护对象

- **推荐独立集成分支**：`integration/p02a-m1-joint-regression`
- **合并对象**（合并前须再次运行 `git ls-remote` 确认与本核查一致且 G01 未漂移）：
  - PR #13（`p02/a02-2-shared-transaction-runtime`）：`1c2c018ba608cf16b11b6a662be9957466648656`
  - PR #15（`p02/a03-1-a04-foundations-20261210`）：`f1b68137bbb2888410e9363ea34acbedb10db989`
- **受保护对象（集成过程中严禁修改）**：
  - `main`（`6e50bbcc2002dd9b3abd046b39093d3cbe6af429`）
  - PR #13、PR #14、PR #15 原分支及其既定提交历史
  - `L-035`、`L-036`、`L-037`、`L-038`、`L-039` 独立研究与归档分支
  - 正式 OA 仓库/数据库、`MySQL81`、历史 Lab schema、`P01-02 V0.2.7` 冻结原件及 `DB-00～DB-06`/`FK-01～FK-03` 迁移原件

---

## 2. 非破坏性 Git 集成步骤（候选）

1. **启动门禁 G0-04**：核验 `origin/main`、PR #13、PR #14、PR #15 最新 HEAD 与 `G01` 引用一致性。
2. **创建独立集成分支**：在独立 worktree 中以 PR #13（`1c2c018ba608cf16b11b6a662be9957466648656`）为起点创建 `integration/p02a-m1-joint-regression`。
3. **无损合入 PR #15**：执行 `git merge --no-ff f1b68137bbb2888410e9363ea34acbedb10db989`，完整保留双线提交历史与原始证据目录。
4. **精确解决 3 份治理文档冲突**：
   - 仅 `docs/DECISIONS.md`、`docs/PROJECT_STATUS.md`、`docs/WORK_LOG.md` 存在内容冲突。
   - 严格依据正式决策原件顺序整合（`L-001～L-034` + `L-035～L-039` 精确引入），不得遗漏 `L-032`/`L-034` 或覆盖 `L-035～L-039`。

---

## 3. 定向代码适配与零越权边界

1. **`experiments/a031/Live.java` 适配**：
   - 将第 27 行 `OriginEvidence` lambda 适配为 PR #13 的 `(connection, id, login)` 签名（在连接上核验 `@@server_uuid` SHA-256、`id > 0` 与 `login`）。
2. **迁移与字典口径统一**：
   - 若执行联合实库校验，采用 PR #13 合并后的 `backend/db/*.mjs` 10 份迁移（`DB-00～DB-06`、`FK-01～FK-03`、**64 表 / 129 FK**）口径；不修改任何已冻结 DDL 脚本或 `LockPlan.java`。
3. **禁止事项**：
   - 不修改 `backend/pom.xml` 或升级 Spring Boot `3.2.5`（继续遵守 `L-036` 隔离开发与发布门禁）。
   - 不开放任何业务写接口（`A-03.2`、`A-05.2` 保持关闭）。

---

## 4. 联合验证与隔离实库测试方案（候选）

### 4.1 离线与三语言全量回归

1. `backend/mvnw.cmd -B clean verify`（覆盖 PR #13 `A022*`/`L028*`/`LabRouteRegistrationTest` + PR #15 167 项全部测试，0 失败/0 错误/0 跳过）。
2. 复验 A-04 `141` 项 + Policy/ACL `24` 项三语言（Java / Node.js 24.24.0 / Python 3）一致性。
3. 运行 `backend/db/*.mjs` 静态与迁移校验测试。

### 4.2 联合实库验证（须另行取得负责人隔离库专项授权）

- **严格禁止复用 `L-035` 已锁定账号**（`oa_a031_migrator`、`oa_a031_fixture_writer`、`oa_a031_diagnostic`）。
- 须经负责人批准新建独立隔离库（如 `oa_knowledge_lab_m1`）与受控临时账号，执行：
  1. 10 份迁移（`DB-00～DB-06` + `FK-01～FK-03`）与 64 表物理字典零差异对账；
  2. PR #13 `A022MysqlRuntimeTest`、`L028InboxPhysicalTest`、`L028ReceiverMysqlTest`；
  3. A-03.1 `LIVE` 核心并发/锁序复验（验证适配后的 `OriginEvidence` 与双池在 64 表实例上无回归）；
  4. 联合清理 64 表零残留、临时账号撤权与 `ACCOUNT LOCK`。

---

## 5. 最小负责人待决清单

| 编号 | 待裁定事项 | 候选内容 |
|---|---|---|
| `D-M1-01` | M1 独立集成分支授权 | 授权创建 `integration/p02a-m1-joint-regression` 并以 `--no-ff` 合并 PR #13（`1c2c018`）与 PR #15（`f1b6813`） |
| `D-M1-02` | 跨分支接口与字典口径适配 | 授权适配 `experiments/a031/Live.java` `OriginEvidence` 签名及按 10 份迁移 / 64 表口径执行联合字典对账 |
| `D-M1-03` | M1 联合实库测试隔离库授权 | 授权在 `MySQL84Lab` 新建独立隔离库（如 `oa_knowledge_lab_m1`）及一次性受控临时账号执行联合实库回归并清理锁号 |
| `D-M1-04` | `C-01`（PR #14）集成时机 | 确认 M1 仅集成后端基础设施（PR #13 + PR #15），`C-01` 前端保持独立或后续联调时再合入 |

---

## 6. M1 退出与 `A-05.1` 解锁条件

仅当以下条件全部满足并由 ChatGPT（03）独立审查及负责人正式验收后，M1 方可登记为 `OWNER ACCEPTED`：
1. `integration/p02a-m1-joint-regression` 全量 Maven Wrapper 构建、三语言回归与 `LabRouteRegistrationTest` 全部通过；
2. 10 份迁移（64 表）与 A-02.2 + A-03.1 联合实库验证通过且完成清理锁号；
3. A-04 与 A-03.1 已验收能力零退化，`L-036` 发布安全门禁继续保持受控；
4. `A-05.1` 仍须在 M1 验收后依据 `WP-07` §8.1/§8.2 另行确认启动授权。
