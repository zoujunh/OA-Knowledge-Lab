# P02a｜A-03.1 / A-04 联合实施任务分解与测试计划

`[Antigravity Pro / A-03.1 & A-04 联合实施计划] [研究分支 research/p02a-a031-a04-implementation-preparation] [基于 c032405c2256405d02344f6eb6a9d56340816772]`

- **已批准依据**：WP-07 V0.3-R2（§7.1、§8.1、§9、§10）、WP-08 V0.2、L-025、L-027、L-031。
- **执行职责**：Codex Plus 负责 Java 后端实施与测试；Antigravity 负责规格对齐、跨语言对照协同与集成准备；ChatGPT（03）独立审查；负责人最终裁定。
- **并行保护**：本计划基于 A-01 + A-02.1 已验收基线（`c032405c2256405d02344f6eb6a9d56340816772`），**不修改 PR #13（`56b96f8a30047e673ac88cdf757e5a2090597067`，仍 BLOCKED）**，不提前开启 A-03.2、B-01 或任何权威写 API。

---

## 1. WP-07 §8.1 依赖与实施前置门禁

| 任务 | WP-07 §8.1 必先完成（AND） | 本轮准备与启动条件 |
|---|---|---|
| **A-04**（JCS / Hash / 内容身份） | `A-01`（静态分项；真实持久化需 `A-02.1`） | A-01、A-02.1 均已验收。**待负责人批准 `P02-D07` JCS 选型与 WP-05 生产预算后**，Codex 可直接实施生产 Profile 装配与跨语言验证。 |
| **A-03.1**（Principal / Guard / Capability 只读基础） | `A-02.1`（已按 L-027 验收） | 仅限只读加载与评估，不依赖 `A-02.2` 或 `WP04-D01A`～`D08` 角色裁定；禁止写入业务表或开放正式写 API。 |
| **后续解锁（非本轮实施）** | `A-05.1` 依赖 `A-02.1` + `A-03.1` + `A-04`；`B-01` 依赖 `A-02.2` + `A-03.1` + `A-04` + `A-05.1` | 须待 `A-02.2`（PR #13）通过独立审查与负责人验收后方可进入 `B-01` / `A-03.2` / `A-05.2`。 |

---

## 2. Codex 实施工作包分解（供负责人批准后下发）

### 2.1 A-04 实施包（`com.oaknowledgelab.backend.content`）
1. **生产 Profile 与预算装配**：
   - 将已批准的 `8 MiB / 64 / 128 / 1,048,576` 生产预算与 5 类冻结 Manifest Profile（`claim-inventory-jcs-v2`、`amendment-scope-manifest-jcs-v2`、`source-mapping-manifest-jcs-v3`、`topic-mapping-manifest-jcs-v1`、`build-source-snapshot-jcs-v3`）及 `ModelRuntimeIdentity v2` 固化为不可变受控组件（禁止测试夹具覆盖生产配置）。
2. **数值与 Unicode 边界补强**：
   - 补充 `Double.MIN_VALUE`、`Double.MAX_VALUE`、`-0.0`、`1e+20`/`1e+21`、`10^-6`/`10^-7`、`Integer` 边界（`9007199254740991` / `9007199254740991.1`）单测。
3. **跨语言字节级对账（Java 17 vs Node.js 24.24.0 vs Python 3）**：
   - 使用独立参考实现（Node `canonicalize@5.1.0` + 独立严格预检、Python `cyberphone/json-canonicalization`）对 `jcs-golden-vectors.json` 全量正例比对 `canonicalHex` 与 `sha256`，负例比对拒绝类别与零持久化输出。

### 2.2 A-03.1 实施包（`com.oaknowledgelab.backend.readiness`）
1. **`JdbcReadOnlyAuthorityRepository`**：
   - 复用 `LabVerifiedConnections` / `LabPooledConnections`（严格身份与会话门禁），在只读事务中按顺序加载 `experiment_principal`、`policy_guard`、`policy_version`、`policy_definition`、`principal_mapping_guard`、`principal_mapping_domain`、`principal_membership`、`access_scope_binding(active)`、`policy_binding(active)`、`acl_version`、`access_scope`、`access_scope_member`。
   - 运行环境使用仅 `SELECT` 权限的隔离测试账号，禁止复用迁移或写账号。
2. **`PolicyAclSnapshotDecoder`**：
   - 强制先验 `ContentSha256.digest(bytes)` 匹配 `policy_hash`/`acl_hash`，再调用 A-04 `StrictJsonPrevalidator` 解码；任一不一致返回 `AUTHORITY_UNAVAILABLE`。
3. **契约错误映射与服务端主体边界**：
   - 建立 `ReadAuthorization.Decision` -> WP-03 HTTP 状态映射（`401` / `404` / `403` / `503`），不引入未批准角色映射或认证 Token。

---

## 3. 完整正反向测试矩阵（本轮全部 `NOT RUN`）

### 3.1 A-03.1 只读权限基础测试矩阵（`NOT RUN`）

| 用例编号 | 场景与输入 | 预期结果 | 测试类型 | 当前状态 |
|---|---|---|---|---|
| `A031-UNIT-01` | `serverPrincipalId` 为空或 `enabled=0` | `PRINCIPAL_REQUIRED`（HTTP `401`） | JUnit 单元测试 | **NOT RUN** |
| `A031-UNIT-02` | `policy_guard` 与 `policy_definition` 版本或 hash 不一致 | `AUTHORITY_UNAVAILABLE`（HTTP `503`） | JUnit 单元测试 | **NOT RUN** |
| `A031-UNIT-03` | `principal_mapping_guard` 与 `principal_membership` 域/版本/hash 不一致 | `AUTHORITY_UNAVAILABLE`（HTTP `503`） | JUnit 单元测试 | **NOT RUN** |
| `A031-UNIT-04` | 元数据不可见（部门或角色不匹配） | `NOT_VISIBLE`（HTTP `404 NOT_FOUND_OR_NOT_VISIBLE`） | JUnit 单元测试 | **NOT RUN** |
| `A031-UNIT-05` | 元数据可见但无对应操作或无 `body_visibility` 读取正文 | `DENIED`（HTTP `403 FORBIDDEN`） | JUnit 单元测试 | **NOT RUN** |
| `A031-UNIT-06` | `admin` 角色无显式正文权限请求 `readsBody=true` | `DENIED`（L-007 D-02 禁止自动读正文） | JUnit 单元测试 | **NOT RUN** |
| `A031-UNIT-07` | 同维度多值 `OR` + 跨维度 `ROLE AND DEPARTMENT` + `UNRESTRICTED` | 按冻结布尔规则精确判定 | JUnit 单元测试 | **NOT RUN** |
| `A031-DB-01` | MySQL84Lab 隔离只读夹具加载 12 张表并组装 `Snapshot` | `ALLOW` / `NOT_VISIBLE` / `DENIED` 与真库数据一致 | 实库只读集成 | **NOT RUN** |
| `A031-DB-02` | 数据库 `acl_snapshot_jcs_bytes` 被篡改与 `acl_hash` 不符 | `PolicyAclSnapshotDecoder` 拒绝并返回 `AUTHORITY_UNAVAILABLE` | 实库只读负例 | **NOT RUN** |
| `A031-DB-03` | 只读应用账号尝试写入/更新 `policy_guard` 或 `experiment_principal` | MySQL 拒绝（零写权限） | 实库权限负例 | **NOT RUN** |

### 3.2 A-04 JCS 与预验证测试矩阵（`NOT RUN`）

| 用例编号 | 场景与输入 | 预期结果 | 测试类型 | 当前状态 |
|---|---|---|---|---|
| `A04-UNIT-01` | `jcs-golden-vectors.json` 全部 41 项正负向量 | 正例 `canonicalHex` & `sha256` 匹配；负例精确 `Rejected.Category` | JUnit 回归（须在最终源码重跑） | **NOT RUN**（本轮未运行 Maven） |
| `A04-UNIT-02` | `Double.MIN_VALUE`、`Double.MAX_VALUE`、`-0.0`、`1e+20`/`1e+21`、`1e-6`/`1e-7` | 精确匹配 RFC 8785 §3.2.2.3 输出 | JUnit 新增回归 | **NOT RUN** |
| `A04-UNIT-03` | 首个值为 `null` 的重复键、Unicode 转义等价重复键（如 `"\u0061"` 与 `"a"`） | `DUPLICATE_KEY` 拒绝，零输出 | JUnit 回归 | **NOT RUN** |
| `A04-UNIT-04` | 生产预算边界（`8 MiB`、深度 `64`、数字 `128`、标量 `1,048,576`） | 边界通过，超 1 字节/1 层拒绝 | JUnit 新增回归 | **NOT RUN** |
| `A04-XVAL-01` | Java 17 vs Node.js 24.24.0 (`canonicalize@5.1.0`) vs Python 3 (`rfc8785`) 跨语言对账 | 全部正例 canonical UTF-8 bytes 与 `sha256` 100% 一致；负例零输出 | 跨语言实测 | **NOT RUN** |
