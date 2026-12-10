# P02a / A-03.1｜PolicyDefinition 与单文档 ACL Snapshot 正式补充契约（V1.0｜L-035 冻结）

- **契约编号**：`P02A-A031-CONTRACT-V1.0`
- **批准依据**：项目负责人决策 `L-035`（`D-A031-01`～`D-A031-04` 及独立审查附加条件 `D-01`～`D-04`，批准日期 `2026-12-10`）
- **上游继承**：P01-02 V0.2.7 冻结契约（`0bc14643f50d946971715ecdc9349a59d7d65605`）、WP-02 V0.2 R1、WP-03 V0.3、WP-04 V0.2-R1、WP-05 V0.2 R3、WP-06 V0.4、WP-07 V0.3-R2、WP-08 V0.2、L-033（`D01`～`D06` 及 `A031-R01`～`R04`）
- **补充契约边界**：本文件为冻结补充契约，**不修改、不覆盖** P01-02 冻结原件、WP-02～WP-08 原件或 `DB-00`～`FK-03` 冻结迁移脚本；**不授予任何正式角色权限**。
- **配套版本化制品**：`experiments/evidence/p02a-a031-l035-contract-freeze/`（Schema、24 条正式向量、白名单与数据库授权上限矩阵）

---

## 1. 三层独立权限检查与所需可见层（落实 D-A031-01 / D-A031-04 / D-04）

### 1.1 三层独立门禁

请求授权评估必须按以下三层彼此独立、不可互推的门禁依次执行：

1. **Layer 1｜该操作所需的资源可见层**（来自 `access_scope` + `access_scope_member` + `acl_version.acl_snapshot_jcs_bytes`）：判断目标资源对该 Principal 在**该操作所需可见层**是否可见。不通过（或资源不存在）一律返回 **`404 NOT_FOUND_OR_NOT_VISIBLE` (`Decision.NOT_VISIBLE`)**，优先于所有 capability 检查（防止枚举）。
2. **Layer 2｜独立正文读取门禁 Capability**（生产：`lab:document:read-content`；A-03.1 隔离测试等价项：`fixture:op:read-content`，来自 `policy_definition.definition_jcs_bytes`）：仅对需要读取正文的请求（`readsBody=true`）在 Layer 1 通过后检查。缺失或不匹配返回 **`403 ACCESS_DENIED` (`Decision.DENIED`)**。**不得将正文读取 capability 自动推导为某项 API operation capability**。
3. **Layer 3｜具体 API Operation Capability**（来自 `policy_definition.definition_jcs_bytes`）：在 Layer 1（及适用时的 Layer 2）通过后检查主体是否具备目标操作许可。缺失或不匹配返回 **`403 ACCESS_DENIED` (`Decision.DENIED`)**（API-19 自审除外用 `403 REVIEWER_NOT_INDEPENDENT`）。

### 1.2 所需可见层精确对账（落实附加条件 D-04）

严格继承 WP-04 V0.2-R1 §5.1.2（L182）与 WP-03 V0.3 §2.3/§2.4，按操作类型决定其所需可见层，**严禁擅自新增“所有正文操作必须同时具备 `metadata_visibility='ALLOW'`”的额外业务门禁**：

| 操作类别 | 适用 API（WP-04 §5.1.2） | 所需资源可见层 | 附加正文读取 Capability |
|---|---|---|---|
| **元数据层操作**（`readsBody=false`） | `API-03`（仅必要元数据）、`API-14`（元数据列表投影） | `metadata_visibility` + Scope 规则 | 不需要 |
| **正文层操作**（`readsBody=true`） | `API-02`（读旧正文分支）、`API-04`～`API-09`、`API-10`（获批后读正文分支）、`API-15`～`API-21` | `body_visibility` + Scope 规则 | **必须同时具备** `lab:document:read-content`（隔离测试：`fixture:op:read-content`） |
| **纯非正文/实验元数据操作** | `API-01`（导入请求体不等于读既有正文）、`API-11`～`API-13` | 按各 API 冻结规格与场景边界 | 不需要 |

**`metadata_visibility` 与 `body_visibility` 四种组合独立对账表（假设主体匹配 Scope 成员规则）**：

| `metadata_visibility` | `body_visibility` | 元数据操作 (`readsBody=false`) Layer 1 结果 | 正文操作 (`readsBody=true`) Layer 1 结果 | 依据 |
|---|---|---|---|---|
| `ALLOW` | `ALLOW` | 可见（进入 Layer 3） | 可见（进入 Layer 2 & 3） | WP-04 §4.3 |
| `ALLOW` | `DENY` | 可见（进入 Layer 3） | **不可见 → `404 NOT_FOUND_OR_NOT_VISIBLE`**（即使同时缺 operation 亦优先返 `404`，落实 F-01） | WP-04 `P04-A13`/`A42`、D07B |
| `DENY` | `ALLOW` | **不可见 → `404 NOT_FOUND_OR_NOT_VISIBLE`** | **可见**（按 `body_visibility` 独立判定，进入 Layer 2 & 3；不强加未冻结的 `metadata` 前置门禁） | D-04、WP-04 §5.1.2 |
| `DENY` | `DENY` | **不可见 → `404 NOT_FOUND_OR_NOT_VISIBLE`** | **不可见 → `404 NOT_FOUND_OR_NOT_VISIBLE`** | WP-04 §4.3 |

*(注：若未来某具体 API 的冻结修订明确要求同时具备两个可见层，须由该接口的正式冻结契约单独声明；通用 `ReadAuthorization` 求值器严格按操作所需可见层独立判定。)*

---

## 2. `PolicyDefinition` 正式补充契约（`policy-definition-jcs-v1`）

**权威 Schema 文件**：`experiments/evidence/p02a-a031-l035-contract-freeze/policy-definition-jcs-v1.schema.json`
**白名单制品**：`experiments/evidence/p02a-a031-l035-contract-freeze/a031-l035-capability-whitelists.json`

### 2.1 闭合字段与约束（禁止额外字段、禁止缺失、禁止 `null`）

| 路径 | 类型 / 字符集 | 长度 / 范围 | 语义与权威对账 |
|---|---|---|---|
| `$.schema_version` | `string` (ASCII) | `24..64` | 固定常量 `"policy-definition-jcs-v1"`，精确等于 `policy_definition.schema_version` |
| `$.policy_domain_key` | `string` (UTF-8) | `1..128` 字符 | 精确等于 `policy_definition` / `policy_version` / `policy_guard` 对应列 |
| `$.policy_version` | `integer` | `1..9007199254740991` | 正安全整数，精确等于三表 `policy_version` 列 |
| `$.operations` | `array<object>` | `0..N`（总输入 `<= 8 MiB`） | 按 `capability` **UTF-8 无符号字节序严格升序**；禁止重复 `capability`；`[]` 合法（默认拒绝所有操作） |
| `$.operations[*].capability` | `string` (ASCII) | `1..128` 字符 | 必须精确命中当前构造期不可变白名单 Profile；非法项触发外层/Schema 拒绝返 `503` |
| `$.operations[*].role_mode` | `string` (ASCII) | `"ALLOW_SET"` \| `"UNRESTRICTED"` | 维度模式 |
| `$.operations[*].role_allow_set` | `array<string>` | 元素 `1..128` UTF-8 字符 | UTF-8 无符号字节序严格升序、无重复；`UNRESTRICTED` 时必为 `[]`；`ALLOW_SET` 时 `[]` 恒 `DENY` |
| `$.operations[*].department_mode` | `string` (ASCII) | `"ALLOW_SET"` \| `"UNRESTRICTED"` | 维度模式 |
| `$.operations[*].department_allow_set` | `array<string>` | 元素 `1..128` UTF-8 字符 | 同 `role_allow_set` |

### 2.2 Capability 白名单构造期隔离（禁止混用、禁止通配前缀）

- **`PRODUCTION_FROZEN_22`**（22 项）：`lab:document:read-content`（1 项）+ WP-03 §2.4 全部 21 个 API operation capability。**仅固化能力名称白名单，绝不代表批准任何正式角色映射**（`WP04-D01A`～`D08` 仍关闭）。
- **`A031_ISOLATED_FIXTURE_4`**（精确 4 项）：`fixture:op:read-body`、`fixture:op:read-content`、`fixture:op:read-metadata`、`fixture:op:restricted-action`。仅限隔离单测与 `oa_knowledge_lab_a031` 实库合成测试；严禁通配 `fixture:op:*`；严禁与生产 Profile 合并或运行时切换。
- **错误分类区分**：权威 `PolicyDefinition` 含不在激活白名单的 capability → **`503 DEPENDENCY_UNAVAILABLE`**（权威数据损坏）；权威 `PolicyDefinition` 合法但请求 capability 未配置或主体不匹配（且对象可见）→ **`403 ACCESS_DENIED`**。

---

## 3. 单文档 `ACL Snapshot` 正式补充契约（`acl-snapshot-jcs-v1`）

**权威 Schema 文件**：`experiments/evidence/p02a-a031-l035-contract-freeze/acl-snapshot-jcs-v1.schema.json`

### 3.1 14 个闭合根字段与双向对账（禁止额外字段、禁止缺失、禁止 `null`）

| 根字段（字典序） | 类型 / 长度 / 范围 | 必须 100% 精确对账的关系表列（任何漂移返 `503`） |
|---|---|---|
| `access_scope_id` | `string` (UTF-8, `1..128`) | `acl_version`, `access_scope`, `access_scope_binding`, `policy_binding` |
| `acl_version` | `integer` (`1..9007199254740991`) | `acl_version.acl_version` |
| `acl_version_id` | `string` (UTF-8, `1..128`) | `acl_version.acl_version_id`, `policy_binding.acl_version_id` |
| `body_visibility` | `"ALLOW"` \| `"DENY"` | `access_scope.body_visibility` |
| `department_allow_set` | `array<string(1..128)>`（UTF-8 升序无重复；`UNRESTRICTED` 时必为 `[]`） | 与 `access_scope_member(dimension='DEPARTMENT')` 完整集合双向全等 |
| `department_mode` | `"ALLOW_SET"` \| `"UNRESTRICTED"` | `access_scope.department_mode` |
| `logical_document_id` | `string` (UTF-8, `1..128`) | `logical_document`, `access_scope_binding`, `acl_version`, `policy_binding` |
| `metadata_visibility` | `"ALLOW"` \| `"DENY"` | `access_scope.metadata_visibility` |
| `policy_domain_key` | `string` (UTF-8, `1..128`) | `policy_guard`, `access_scope`, `access_scope_binding`, `acl_version`, `policy_binding` |
| `policy_hash` | `string` (`^[0-9a-f]{64}$`) | `acl_version`, `policy_binding`, `policy_guard` |
| `policy_version` | `integer` (`1..9007199254740991`) | `acl_version`, `policy_binding`, `access_scope`, `policy_guard` |
| `role_allow_set` | `array<string(1..128)>`（UTF-8 升序无重复；`UNRESTRICTED` 时必为 `[]`） | 与 `access_scope_member(dimension='ROLE')` 完整集合双向全等 |
| `role_mode` | `"ALLOW_SET"` \| `"UNRESTRICTED"` | `access_scope.role_mode` |
| `schema_version` | 固定常量 `"acl-snapshot-jcs-v1"` | 内部版本锚点（不修改 `DB-00` `acl_version` 物理列） |

### 3.2 不可变历史快照与当前有效授权边界

- `acl_version` 一经写入即**历史不可变**，严禁原地修改 `acl_snapshot_jcs_bytes` 或 `acl_hash`。
- 仅被当前唯一 `status='active'` 的 `policy_binding`（经 `fk_15_2` 锚定完整 7 元组）指向且匹配当前 `policy_guard(policy_domain_key, policy_version, policy_hash)` 的 `acl_version` 构成当前有效授权；不增加新的 ACL 权威来源；**绝不自动扩展为 Wiki 多来源权限交集 Schema**。

---

## 4. 独立审查附加条件落地细则（D-01～D-03）

### 4.1 严格首错顺序与外层权威验证分层（落实 D-01）

1. **内层 `StrictJsonPrevalidator` 严格继承 WP-05 §7.4（唯一上游依据）**：
   - 顺序固定为：**原始字节门禁（`MAX_BYTES` <= 8 MiB、`BOM`）→ 严格 UTF-8 解码（`UTF8_INVALID`）→ 从左至右流式词法与结构校验（同一 token 内先验词法与预算 `JSON_GRAMMAR`/`DEPTH_LIMIT`/`NUMBER_TOKEN_LIMIT`/`STRING_LIMIT`，再做 `UNPAIRED_SURROGATE`/`NONCHARACTER` 与 `DUPLICATE_KEY`）→ 固定 Schema 字段顺序语义校验（`SCHEMA_INVALID`/`INTEGER_NOT_EXACT`/`INTEGER_RANGE`/`BINARY64_OVERFLOW`/`NUMBER_PROFILE_RANGE`）→ 封装验证（`INPUT_SOURCE_MISMATCH`）→ RFC 8785 canonicalization**。
   - **严禁**将分步说明曲解为“先全局扫描 Unicode 再重新扫描重复键”或改变多错共存时的首错顺序；**严禁**未经批准扩张 WP-05 既有 16 项通用失败 Category 枚举。
2. **外层权威验证（`PolicyAclSnapshotDecoder` 专责，独立于 WP-05 16 项枚举）**：
   - **前置外层摘要门禁**：解析前计算 `ContentSha256.digest(rawBytes)`，必须精确等于 DB `policy_hash`（或 `acl_hash`），否则返外层错误 `POLICY_HASH_MISMATCH` / `ACL_HASH_MISMATCH` → `AUTHORITY_UNAVAILABLE` (`503`)；
   - **后置外层规范字节重比**：对通过 WP-05 预验证并输出的 `canonicalBytes`，强制校验 `Arrays.equals(rawBytes, canonicalBytes)`，不等则返外层错误 `NON_CANONICAL_JCS` → `AUTHORITY_UNAVAILABLE` (`503`)；
   - **后置外层关系身份对账**：核验 JSON 复合身份与关系表列、成员集合 100% 一致，否则返外层错误 `IDENTITY_MISMATCH` → `AUTHORITY_UNAVAILABLE` (`503`)。

### 4.2 精确整数词法四态区分（落实 D-02）

| 输入示例 | WP-05 严格预验证结果 | JCS 规范化输出 | 外层权威字节重比 (`rawBytes == canonicalBytes`) | 最终归类 |
|---|---|---|---|---|
| `1` | 通过（数学整数、安全范围内） | `1` | 通过 | **ACCEPT** |
| `1.0` | 通过（数学整数合法） | `1` | **拒绝**（`"1.0" != "1"`） | 外层 `NON_CANONICAL_JCS` → `503` |
| `1e0` | 通过（数学整数合法） | `1` | **拒绝**（`"1e0" != "1"`） | 外层 `NON_CANONICAL_JCS` → `503` |
| `1.5` | **拒绝** | 无输出 | 不进入 | WP-05 `INTEGER_NOT_EXACT` → `503` |

对应独立向量已固化于 `experiments/evidence/p02a-a031-l035-contract-freeze/a031-l035-golden-vectors.json`（`ACL-NEG-06`/`07`/`08` 及 `POL-NEG-09`/`10`，共 6 正 + 18 负 = 24 条；V1.1 原始 20 条候选原件完整保留未改）。

### 4.3 三语言正式验证门禁（落实 D-03）

- 当前 6 条正例的 SHA-256 摘要仅属 `Node.js v24.15.0` 研究参考算值（`RESEARCH_REFERENCE_ONLY`），**不是正式三语言验收通过**。
- Codex 实施 A-03.1 验收时，必须使用 L-033 批准的精确三语言环境独立运行全部 24 条向量并逐字节/逐哈希/逐失败层对账：
  - **Java 17**；
  - **Node.js `24.24.0`** + **npm `11.21.3`** + **`canonicalize@5.1.0`**；
  - **Python 3** + `cyberphone/json-canonicalization` 固定 commit **`32a48195b9b20fe67b1795e39e4509f14d860b45`**。

---

## 5. 单映射域阶段范围、错误分类与权威只读协议（落实 D-A031-03 / Phase F）

### 5.1 单映射域阶段范围与 7 类精确错误分类

`D-A031-03` 仅限定 A-03.1 当前实施支持**恰好 1 条有效 `principal_mapping_dependency`**，不修改物理多域表结构：

| 运行时场景 | 唯一预期 `Decision` | 冻结 HTTP / 错误码 |
|---|---|---|
| 恰好 1 条有效映射域且版本/哈希与 Guard/Domain 一致 | 进入正常求值 | `ALLOW` / `404` / `403` |
| 多映射域（`> 1` 条 `principal_mapping_dependency`，语义未批） | `AUTHORITY_UNAVAILABLE` | `503 DEPENDENCY_UNAVAILABLE` |
| 缺少必要权威依赖（0 条 `principal_mapping_dependency` 或 0 条 `active` binding 或缺 Guard） | `AUTHORITY_UNAVAILABLE` | `503 DEPENDENCY_UNAVAILABLE` |
| 权威数据损坏、版本/哈希漂移、JCS 非法、多条 `active` binding 冲突 | `AUTHORITY_UNAVAILABLE` | `503 DEPENDENCY_UNAVAILABLE` |
| **健康映射域内已认证启用主体缺少所需 `ROLE`/`DEPARTMENT` 成员映射** | **`NOT_VISIBLE`**（按 `P04-A16`） | **`404 NOT_FOUND_OR_NOT_VISIBLE`** |
| 主体缺失、未知或 `experiment_principal.enabled = 0` | `PRINCIPAL_REQUIRED` | `401 PRINCIPAL_REQUIRED` |
| `logical_document` 不存在，或主体不满足操作所需可见层 | `NOT_VISIBLE` | `404 NOT_FOUND_OR_NOT_VISIBLE` |

### 5.2 14 表权威只读闭包、读写一致锁序与 Current-Read 协议

- **8 张冻结 `LockPlan` 实体**（含 `POLICY_VERSION(60,30)`、`POLICY_DEFINITION(60,40)`、`PRINCIPAL_MAPPING_DEPENDENCY(90,50)` 必须使用 `LockPlan.Key.composite(...)` 4 字节大端无符号长度前缀编码）+ **6 张附属关系表**（零新增冻结 `LockPlan` rank）。
- **两阶段事务协议**：
  1. **阶段 0（独立探索事务）**：普通一致性读仅用于探索，结束后立即 `rollback()` 释放探索 Read View；
  2. **阶段 1（权威 Current-Read 事务）**：全量 14 表均使用 `SELECT ... FOR SHARE`（真正 current-read）；按 `LockPlan.ORDER` 对每个冻结实体层内多键在 Java 侧排序后**逐键主键等值加锁**（不以 SQL `ORDER BY` 证明物理锁序）；将 Layer 20 附属表（`principal_mapping_domain` → `experiment_principal` → `principal_membership`）紧随 `PRINCIPAL_MAPPING_GUARD(20,0)` 后、进入 `LOGICAL_DOCUMENT(30,0)` 前锁定；Layer 60 附属表紧随 `ACCESS_SCOPE_BINDING(60,10)` 后锁定；
  3. **闭包稳定性与重授权**：发现集合扩大/缩小或版本漂移立即整体 `rollback()` 并在 `MAX_ATTEMPTS = 3` 内重发现，严禁持后层锁补取前层锁；受限内容输出前须执行二次受保护重授权。
- **验证要求**：上述锁序与并发性质属于规格要求，**尚未通过真实 MySQL 并发实测**，须在 `oa_knowledge_lab_a031` 中通过 `performance_schema.data_locks` / `data_lock_waits` 与 8 组实库并发测试验证后方可宣称通过。
