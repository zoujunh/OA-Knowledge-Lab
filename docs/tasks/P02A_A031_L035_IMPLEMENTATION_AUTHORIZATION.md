# P02a / A-03.1｜L-035 隔离实库与后端专项实施授权书（供 Codex 实施依据）

- **授权依据**：负责人决策 `L-035`（`D-A031-01`～`D-A031-06` 及独立审查附加条件 `D-01`～`D-04`，2026-12-10），继承持续有效的 `L-025`、`L-033`、`L-034`
- **主责实施方**：Codex Plus（后端 Java 实现、隔离实库执行、三语言与实库测试取证）
- **独立技术审查方**：ChatGPT（03）
- **最终验收人**：项目负责人
- **当前状态**：`AUTHORIZATION ARCHIVED — AWAITING INDEPENDENT ARCHIVE VERIFICATION & A-04 CLOSURE`（本文件由 Antigravity 归档；本轮零生产代码改动、零数据库连接）

---

## 1. 隔离数据库专项授权上限（D-A031-05）

> **精确授权边界**：本授权**仅限** `MySQL84Lab` (`127.0.0.1:3307`) 下的唯一新库 `oa_knowledge_lab_a031`，**绝不扩张为整个 `MySQL84Lab` 的任意操作授权**。严禁触及 `MySQL81`、正式 OA 及既有 6 个历史 Lab schema（`oa_knowledge_lab`、`oa_knowledge_lab_a021`、`oa_knowledge_lab_a021_restore`、`oa_knowledge_lab_a022`、`oa_knowledge_lab_a022_l028`、`oa_knowledge_lab_a022_l028_restore`）。
> **DDL 性质声明**：`CREATE DATABASE oa_knowledge_lab_a031` 及执行既有 9 份冻结迁移（`DB-00`～`DB-05` + `FK-01`～`FK-03`，63 表 / 129 FK）属于**已获负责人批准的限定 DDL**，不得称为“零 DDL 操作”；但严禁新增或修改任何迁移脚本。

- **执行主体**：由受控一次性管理委派窗口（`installation-delegate`，凭据仅内存传递、不落盘/不入 Git/日志）执行 `CREATE DATABASE`、`CREATE USER`、`GRANT`、`REVOKE`、`ACCOUNT LOCK`。
- **5 个分离账号批准上限**（全部 `@'127.0.0.1' REQUIRE SSL`，详见 `experiments/evidence/p02a-a031-l035-contract-freeze/a031-l035-db-authorization-matrix.json`）：
  1. **`oa_a031_migrator`**：仅一次性建表窗口内 `CREATE, ALTER, INDEX, REFERENCES, SELECT ON oa_knowledge_lab_a031.*`；9 份冻结迁移与 63 表/129 FK 字典零差异对账后立即 `REVOKE ALL` + `ACCOUNT LOCK`（实证 `errno=3118`）。
  2. **`oa_a031_readonly`**（A-03.1 被测运行账号）：仅对 `oa_knowledge_lab_a031` 内 **14 张闭包表逐表 `SELECT`**（`logical_document`, `experiment_principal`, `principal_membership`, `principal_mapping_guard`, `principal_mapping_domain`, `principal_mapping_dependency`, `policy_guard`, `policy_version`, `policy_definition`, `access_scope`, `access_scope_member`, `access_scope_binding`, `acl_version`, `policy_binding`）；零 `.*` 通配、零写/DDL/LOCK TABLES。
  3. **`oa_a031_fixture_writer`**（仅测试窗口合成装载/并发撤销/清理）：
     - 8 张可变表（`logical_document`, `experiment_principal`, `policy_guard`, `principal_mapping_guard`, `principal_mapping_domain`, `principal_mapping_dependency`, `access_scope_binding`, `policy_binding`）：`SELECT, INSERT, UPDATE, DELETE`；
     - 3 张成员/范围表（`principal_membership`, `access_scope`, `access_scope_member`）：`SELECT, INSERT, DELETE`（不授 `UPDATE`）；
     - 3 张不可变历史快照表（`policy_version`, `policy_definition`, `acl_version`）：`SELECT, INSERT, DELETE`（**物理禁止 `UPDATE`**；`DELETE` 仅用于本次隔离测试合成数据清理）；
     - 测试结束并验证 63 表 `COUNT(*)=0` 后立即 `REVOKE ALL` + `ACCOUNT LOCK`。
  4. **`oa_a031_observer`**：仅 `SELECT ON oa_knowledge_lab_a031.*`（常态单库只读鉴证）。
  5. **`oa_a031_diagnostic`**：仅锁图取证窗口内 `SELECT ON performance_schema.data_locks`, `performance_schema.data_lock_waits`；窗口结束立即 `REVOKE ALL` + `ACCOUNT LOCK`。
- **连接与安全负例规则**：逐物理连接经 `LabVerifiedConnections` 核验 TLS `VERIFY_IDENTITY` 与完整会话契约；**严禁主动查询受保护历史 schema**，通过运行前后 `SHOW GRANTS`、`mysql.user.account_locked` 及新库内部非 14 表（如 `audit_event`）和写/DDL `errno=1142` 证明最小权限边界。

---

## 2. Codex 后端实施与 F-01～F-06 必改清单

按 L-033 D06 实施顺序（A-04 核心验收后衔接 A-03.1），须严格遵循 `docs/contracts/P02A_A031_POLICY_ACL_CONTRACT_V1.0.md` 完成：

1. **F-01（`D-A031-04` 确认必改缺陷）**：修正 `ReadAuthorization.evaluate`，按 D-04 所需可见层独立判定；`readsBody=true` 且正文不可见优先返 `Decision.NOT_VISIBLE` (`404`)；Layer 1 通过后同时检查正文读取门禁 capability（Layer 2）与具体 API operation capability（Layer 3），缺任一返 `Decision.DENIED` (`403`)；修正 `ReadinessTest` 错误断言并补齐 `P04-A13`/`A42`/`A43` 及四组合（`metadata`/`body`）回归。
2. **F-02 & F-04（物理加载器与解码器）**：实现 `PolicyAclSnapshotDecoder`（落实 D-01 严格 WP-05 §7.4 首错顺序 + 外层哈希/规范字节/关系身份分离、D-02 `1`/`1.0`/`1e0`/`1.5` 四态、22/4 构造期白名单隔离）与 `JdbcAuthorityRows`（独立探索事务 `rollback()` + 14 表全量 `FOR SHARE` 读写一致物理锁序 + `LockPlan.Key.composite` 长度前缀编码 + 逐键主键加锁）。
3. **F-03（精准错误分类）**：区分 `401`（主体无效/禁用）、`404`（文档不存在或健康映射域内主体缺成员 [`P04-A16`]）与 `503`（多映射域未启用、缺权威依赖、权威数据损坏或重试超限）。
4. **F-05 & F-06（审计凭证与输出前重授权）**：返回绑定 WP-04 §7.2 全部冻结字段的 `CapabilityDecisionReceipt`（含 `principalId`/`resourceId`/`capability`/`policyDomainKey`/`policyVersion`/`policyHash`/`principalMappingDomainKey`/`principalMappingVersion`/`principalMappingHash`/`decision` 等）及 `revalidateBeforeOutput(...)` 入口。
5. **实测验证要求**：
   - **三语言正式验收（D-03）**：在 L-033 批准环境（Java 17 + Node.js `24.24.0` / npm `11.21.3` / `canonicalize@5.1.0` + Python 3 @ `32a48195b9b20fe67b1795e39e4509f14d860b45`）独立运行全部 24 条正式向量（`a031-l035-golden-vectors.json`）。
   - **8 组真实 MySQL 并发与权限测试**：`A031-LIVE-01`（`data_locks` 物理锁序取证）、`A031-LIVE-02A/02B/02C`（Policy/Mapping 撤销竞争与 `data_lock_waits` 真实等待 + 回滚对照）、`A031-LIVE-03A/03B`（闭包变化重试与超限 503）、`A031-LIVE-04A`～`04I`（篡改/非规范/`1.0`/`1e0`/`1.5`/跨表漂移/多 active/缺依赖/多域/`P04-A16` 404/F-01 404/禁用 401）、`A031-LIVE-05`（内容输出前重授权）、`A031-LIVE-06A/06B`（14 表最小权限 `errno=1142` 与身份漂移拒绝）、`A031-LIVE-07`（幻影 `active` binding 保护）、`A031-LIVE-08`（跨映射域共享 `experiment_principal` 并发撤销零死锁）。

---

## 3. M1 集成方向与前置门禁（D-A031-06｜本轮不执行合并）

- **推荐独立分支**：`integration/p02a-m1-joint-regression`（**当前未创建、未授权立即合并**）。
- **必须先满足的前置条件**：(1) A-04 模块级独立审查与负责人验收；(2) A-03.1 模块级独立审查与负责人验收；(3) 核验 PR #13 与 PR #15 届时最终验收固定 SHA；(4) 取得负责人针对实际 Git 集成操作的**另行明确授权**。
- **M1 联合回归强制退出证据**（绝不以文件零冲突或接口签名兼容替代）：完整 Maven 构建、A-02.2 真实运行时回归、A-03.1 隔离实库回归、A-04 正式三语言与预算回归、63/64 表双口径核验、应用路由边界（仅 `health`/`error`）。
