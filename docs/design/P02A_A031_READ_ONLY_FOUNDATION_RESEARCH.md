# P02a / A-03.1｜只读权限基础（Principal / Guard / Capability）专项技术研究报告

`[Antigravity Pro / A-03.1 实施准备研究] [研究分支 research/p02a-a031-a04-implementation-preparation] [基于 c032405c2256405d02344f6eb6a9d56340816772]`

- **已批准依据**：`AGENTS.md`、`docs/DECISIONS.md`（L-007、L-008、L-025、L-027、L-031）、WP-02 V0.2 R1（`DB-00__stable_roots.sql`）、WP-03 V0.3、WP-04 V0.2-R1、WP-06 V0.4、WP-07 V0.3-R2（§7.1、§8.1、§9、§10）、WP-08 V0.2。
- **实际核验对象**：`backend/db/migrations/DB-00__stable_roots.sql`、`backend/src/main/java/com/oaknowledgelab/backend/readiness/{ReadAuthorization.java,AuthorizedRawReader.java,DependencyRevalidation.java}`、`backend/src/test/java/com/oaknowledgelab/backend/readiness/ReadinessTest.java`、PR #13 (`56b96f8a30047e673ac88cdf757e5a2090597067`) 目录结构。
- **证据等级**：静态源码与冻结规格核验（未连接数据库，未执行 Maven 构建，未修改后端生产源码）。
- **是否需要负责人批准**：技术方案本身落入 L-025 持续授权下的只读基础准备范围；但 **WP-04 未决角色映射（`WP04-D01A`～`D08`）与正式认证机制** 仍须负责人后续裁定（见 `P02A_A031_A04_APPROVAL_MATRIX.md`）。

---

## 1. 现有物理表及字段映射（WP-02 `DB-00__stable_roots.sql`）

A-03.1 只读基础直接消费 A-02.1 已验收物理底座中的以下 12 张表（**零 DDL 变更、零业务写入**）：

| 物理表 | 主键 / 唯一键 | 核心只读字段与 CHECK 约束 | A-03.1 职责 |
|---|---|---|---|
| `experiment_principal` | PK(`principal_id`), UK(`principal_key`) | `enabled` (`CHECK enabled IN (0,1)`, 默认 `0`) | 核验主体存在且已启用 |
| `principal_membership` | PK(`principal_id, domain_key, dimension, member_key`) | `dimension IN ('ROLE','DEPARTMENT')` | 加载主体在指定域的 `ROLE`/`DEPARTMENT` 集合 |
| `principal_mapping_guard` | PK(`principal_mapping_domain_key`) | `mapping_version` (`1..2^53-1`), `mapping_hash` (`CHAR(64) ascii_bin`) | 当前有效 Principal 映射代次门禁 |
| `principal_mapping_domain` | PK(`principal_mapping_domain_key`), UK(`key, version, hash`) | `mapping_version`, `mapping_hash` | 与 `principal_mapping_guard` 一致性对账 |
| `principal_mapping_dependency` | PK(`principal_mapping_domain_key, logical_document_id`) | `mapping_version`, `mapping_hash` | 记录文档对映射域的依赖关系 |
| `policy_guard` | PK(`policy_domain_key`) | `policy_version` (`1..2^53-1`), `policy_hash` (`CHAR(64) ascii_bin`) | 当前有效 Policy 门禁 |
| `policy_version` | PK(`policy_domain_key, policy_version`), UK(`key, version, hash`) | `policy_hash`, `created_by` | Policy 版本不可变锚点 |
| `policy_definition` | PK(`policy_domain_key, policy_version`), UK(`key, version, hash`) | `schema_version`, `definition_jcs_bytes` (`MEDIUMBLOB`), `policy_hash` | 加载当前策略 JCS 定义与操作规则 |
| `access_scope` | PK(`access_scope_id`), UK(`policy_domain_key, access_scope_id`) | `role_mode`/`department_mode` (`ALLOW_SET`/`UNRESTRICTED`), `metadata_visibility`/`body_visibility` (`ALLOW`/`DENY`), `policy_version` | 资源访问范围与元数据/正文可见性 |
| `access_scope_member` | PK(`access_scope_id, dimension, member_key`) | `dimension IN ('ROLE','DEPARTMENT')` | 范围允许的角色/部门成员 |
| `access_scope_binding` | PK(`binding_id`), UK(`binding_id, logical_document_id, policy_domain_key, access_scope_id`) | `binding_version`, `status IN ('active','removed')` | 文档当前生效的访问范围绑定 |
| `acl_version` + `policy_binding` | `acl_version` UK(`logical_document_id, acl_version`); `policy_binding` PK(`binding_id`) | `acl_snapshot_jcs_bytes`, `acl_hash`, `policy_version`, `policy_hash`, `status IN ('active','removed')` | 文档当前生效 ACL 快照与策略绑定核验 |

---

## 2. 现有代码基线与缺口分析

当前仓库 `com.oaknowledgelab.backend.readiness` 已存在三个离线候选类（`ReadAuthorization`、`AuthorizedRawReader`、`DependencyRevalidation`）及 `ReadinessTest`：
- **已实现（纯内存求值）**：
  - `ReadAuthorization.evaluate(Request, Snapshot)` 已实现 Fail-Closed 决策树：`PRINCIPAL_REQUIRED` -> `NOT_VISIBLE` -> `AUTHORITY_UNAVAILABLE`（核对 `policyGuard == policyDefinition` 且 `mappingGuard == domainMembership.mapping`）-> `metadata.matches(membership)` -> `operations.get(op).matches(membership)` + `readsBody -> body.matches(membership)` -> `ALLOW`。
  - `Rule.matches(Membership)` 已正确实现“同维度 OR、跨维度 AND”及 `UNRESTRICTED` 语义。
- **A-03.1 核心缺口（待 Codex 实施）**：
  1. **缺少 JDBC 只读加载器（Read-Only Authority Loader）**：尚无从 MySQL84Lab 读取上述 12 张表并组装 `ReadAuthorization.Snapshot` 的受控 JDBC 组件。
  2. **缺少策略/ACL JCS 定义解析绑定**：`policy_definition.definition_jcs_bytes` 与 `acl_version.acl_snapshot_jcs_bytes` 需通过 A-04 `StrictJsonPrevalidator` + SHA-256 核验后解析为 `ReadAuthorization.Rule` 与操作映射，防止数据库字节与 `policy_hash`/`acl_hash` 不一致时静默放行。
  3. **缺少统一 HTTP 错误码映射桥接**：`Decision` 到 WP-03 冻结 HTTP 状态/错误码的确定性映射：
     - `PRINCIPAL_REQUIRED` -> `401 UNAUTHORIZED`
     - `NOT_VISIBLE` -> `404 NOT_FOUND_OR_NOT_VISIBLE`（不泄露资源存在性）
     - `DENIED` -> `403 FORBIDDEN`
     - `AUTHORITY_UNAVAILABLE` -> `503 SERVICE_UNAVAILABLE`
  4. **缺少与 `LabVerifiedConnections` / `LabPooledConnections` 的受控只读接线**：所有 JDBC 查询必须在已通过身份与会话契约门禁的只读连接（或仅 `SELECT` 权限账号）上执行。

---

## 3. 建议 Java 包及组件划分（仅只读基础，严禁写路径）

保持现有 `com.oaknowledgelab.backend.readiness` 包结构，建议新增最小只读组件（不修改 A-01 `web/*` 与 PR #13 `persistence/A022*` / `JdbcTransactionalInbox`）：

1. `ReadOnlyAuthorityRepository`（接口）与 `JdbcReadOnlyAuthorityRepository`（实现）：
   - 仅执行 `SELECT`（使用 `READ ONLY` 事务或只读应用连接），按冻结顺序加载：
     1. `experiment_principal`（核验 `enabled = 1`）；
     2. `policy_guard` JOIN `policy_version` JOIN `policy_definition`（核验 `version` 与 `policy_hash` 精确相等）；
     3. `principal_mapping_guard` JOIN `principal_mapping_domain`（核验 `version` 与 `mapping_hash` 精确相等）及 `principal_membership`；
     4. `access_scope_binding(status='active')` JOIN `policy_binding(status='active')` JOIN `acl_version` JOIN `access_scope` + `access_scope_member`。
   - 任一 Guard 与 Version/Definition/Domain 不一致、存在多条 `active` 冲突绑定或缺失时，立即返回 `AUTHORITY_UNAVAILABLE`（绝不降级放行）。
2. `PolicyAclSnapshotDecoder`：
   - 校验 `ContentSha256.digest(definition_jcs_bytes).equals(policy_hash)` 与 `ContentSha256.digest(acl_snapshot_jcs_bytes).equals(acl_hash)`，并通过 A-04 `StrictJsonPrevalidator`（绑定对应 Profile）解析规则。
3. `PrincipalContext`（服务端可信主体载体）：
   - 仅允许由服务端受控入口或隔离测试夹具注入 `serverPrincipalId`；**严禁**从客户端未认证 HTTP Header/Query/Body 信任主体身份，**严禁**与 C-01 无认证外壳混淆。
4. `ReadAuthorizationEvaluator`（包装 `ReadAuthorization.evaluate` + 领域门禁）：
   - 强制执行 `admin` 不自动获得 `lab:document:read-content`、默认拒绝（未配置即 `DENIED`）、未知 `operation` 拒绝。

---

## 4. 明确边界与未来接口衔接

| 边界维度 | 允许（A-03.1） | 严格禁止（等待后续门禁） |
|---|---|---|
| **数据库操作** | 对 12 张权限/Guard 表执行只读 `SELECT` | 任何 `INSERT`/`UPDATE`/`DELETE`/DDL；禁止修改 `principal_mapping_guard` 或 `policy_guard` |
| **角色与 Capability** | 实现通用评估引擎 + 合成测试主体（如 `fixture-reader`） | 擅自批准 `WP04-D01A`～`D08`；擅自启用 `admin`/`hr`/`manager`/`employee`/`evaluator` 业务写权限 |
| **与 A-02.2 / B-01 / A-03.2 衔接** | 为 `A-05.1`（只读 Raw）、`B-01`（只读投影对账）提供 `ReadAuthorization.Snapshot` 与 Guard 读数；未来 `A-03.2` 在 `B-01` 与 `A-02.2` 验收后接管写路径与同事务失效 | 提前实现 `A-03.2` Policy/ACL 变更 API；绕过 `PR #13`（A-02.2）启用任何权威写入口 |
