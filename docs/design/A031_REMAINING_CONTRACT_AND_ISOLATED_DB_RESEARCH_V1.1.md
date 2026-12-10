# OA Knowledge Lab｜A-03.1 剩余契约与隔离实库准备专项研究报告（V1.1 定向修订版）

`[Antigravity Pro / 专项研究修订]` `[P02a / A-03.1 剩余契约与隔离实库准备 V1.1]` `[基于研究基线 PR #15 SHA 15b827d56a029fc00ef97e10d92f964b8d617662｜V1.0 原件 df891ca1dc34e2be54bea18ba876e71c4d95d977]`

> **性质与边界声明（强制）**
> 1. 本文件为 V1.0 原件（`docs/design/A031_REMAINING_CONTRACT_AND_ISOLATED_DB_RESEARCH.md`，SHA `df891ca1dc34e2be54bea18ba876e71c4d95d977`，原件保留不动）响应 ChatGPT（03）独立审查结论 `CONDITIONAL PASS — RESEARCH ONLY` 的 **V1.1 定向修订版**。
> 2. 本报告及配套研究证据文件均为**候选研究规格与授权草案（PENDING INDEPENDENT REVIEW & OWNER APPROVAL）**，**不是**已冻结契约，不构成任何数据库操作、DDL/DML、角色授权、生产实施或 PR 合并批准。
> 3. 本轮**零生产源码/测试源码修改、零数据库连接、零 DDL/DML、零账号/权限变更、零 Git 合并**；未修改任何冻结契约、历史迁移、正式 OA 或 Codex 正在推进的 A-04 数值与 JCS 核心整改。
> 4. 本机 `MySQL84Lab` 实时运行状态及瞬时 `SHOW GRANTS` 未现场连接探测，统一标为 `NOT VERIFIED (LIVE)`；无法核实项明确标注 `UNKNOWN` 或 `NOT VERIFIED`。
> 5. 修订完成并交付至 GitHub 后移交 **ChatGPT（03）** 开展最终独立审查，并供 **项目负责人** 对第八章清单集中裁定。

---

## 0. 正式基线与状态核验（本轮实时 `git ls-remote` 核对）

| 对象 | 固定 SHA / 位置 | 状态与保护边界 |
|---|---|---|
| V1.0 原始研究交付 | `df891ca1dc34e2be54bea18ba876e71c4d95d977`（分支 `research/p02a-a031-remaining-contract-db`） | 原件保留不动，本轮基于其增量追加 V1.1 |
| PR #15 研究对象 | `15b827d56a029fc00ef97e10d92f964b8d617662`（`origin/p02/a03-1-a04-foundations-20261210`） | 本轮实时核验未变；研究依据继续固定该 SHA |
| PR #13 已验收实现（A-02.2 / L-034） | `1c2c018ba608cf16b11b6a662be9957466648656`（`origin/p02/a02-2-shared-transaction-runtime`） | Draft/Open，未合并，保护不动 |
| PR #14 当前管理基线（C-01 / L-031） | 远端 head `c032405c2256405d02344f6eb6a9d56340816772`；L-031 固定验收 `b737186a156695448ea5a66372fcac67a62aea1d` | Draft/Open，未合并，保护不动 |
| `main` 基线 | `6e50bbcc2002dd9b3abd046b39093d3cbe6af429` | 保护不动 |
| P01-02 V0.2.7 冻结契约 | `0bc14643f50d946971715ecdc9349a59d7d65605` | 7 份冻结文件原件不可修改 |
| WP-02～WP-08 有效规格 | WP-02 V0.2 R1 (`bfa8df92...`)、WP-03 V0.3 (`f42f5145...`)、WP-04 V0.2-R1 (`bbafcf5e...`)、WP-05 V0.2 R3 (`73684ebb...`)、WP-06 V0.4 (`3a050117...`)、WP-07 V0.3-R2 (`d54794c9...`)、WP-08 V0.2 (`9b32ef5c...`) | 见 `docs/design/P01-04_EFFECTIVE_SPEC_BASELINE.md` |
| 正式决策与审查约束 | L-007、L-008、L-009、L-012～L-018、L-021、L-022、L-025～L-027、L-032、L-033 (D01～D06 + `A031-R01`～`R04` / `A04-R01`～`R03` / `INT-R01`)、L-034 | 见 `docs/DECISIONS.md`（于 `15b827d` 核验） |
| 配套研究证据目录 | `experiments/evidence/p02a-a031-remaining-contract-research-v1.1/` | 含两份候选 Schema JSON、20 条 Golden Vectors 及 `SHA256SUMS.txt` |

---

## 一、冻结约束与待决语义对账表

### 1.1 已冻结通用权限语义（不可变更）

| 维度 | 已冻结语义 | 正式依据 |
|---|---|---|
| 权威来源唯一性 | 无独立可变 `CapabilityGrant` 表；`CapabilityDecision` 为只读派生结果，唯一权威来源为 `AccessScopeBinding`/`PolicyBinding`、`PolicyVersion`/`PolicyDefinition`、`ExperimentPrincipal`/`PrincipalMappingDomain`/`PrincipalMembership` | P01-02 V0.2.7 `P01_LOGICAL_DATA_MODEL_V0.2.7_PATCH.md` L200、WP-03 §2.3(8)、WP-04 §7.1 |
| 维度组合求值 | 同维 OR、跨维 AND；`role_mode`/`department_mode IN ('ALLOW_SET','UNRESTRICTED')`；空 allow-set `[]` 为 `DENY`；未配置/`null`/过期/无法解析一律 `DENY` | L-007 D-03、WP-03 §2.3(9)、WP-04 §4.1–§4.2、`DB-00` `ck_8_1`/`ck_8_2` |
| 元数据与正文分离及双层门禁 | `metadata_visibility`/`body_visibility IN ('ALLOW','DENY')`；元数据可见不推导正文可见；`admin` 不自动获得 `lab:document:read-content`；涉及正文/Claim/Evidence/Inventory 的接口除操作 capability 外还须具备 `lab:document:read-content` | L-007 D-02、WP-03 §2.3(4)(5)(7) & §2.4、WP-04 §4.3 |
| 判定顺序与冻结错误码 | 1. 缺有效服务端 Principal → `401 PRINCIPAL_REQUIRED`<br>2. 对象不存在或在**该操作所需可见层**不可见 → `404 NOT_FOUND_OR_NOT_VISIBLE`<br>3. 对象可见但缺 `lab:document:read-content` 或缺具体 operation capability → `403 ACCESS_DENIED`（API-19 自审用 `403 REVIEWER_NOT_INDEPENDENT`）<br>4. 权威依赖不可用/损坏/不可验证 → `503 DEPENDENCY_UNAVAILABLE` | P01-02 V0.2.7 §10.1、WP-03 §2.3(6) & §2.7、WP-04 §5.1.2、`A031-R03` |
| 冻结 Capability 集合 | WP-03 §2.4 冻结 21 个 API operation capability **加上** WP-03 §2.3(7) 冻结的独立正文读取门禁 `lab:document:read-content`（**共 22 个固定标识符**；仅定义能力名，不授予任何角色） | P01-02 V0.2.7 §10.2、WP-03 §2.3(7) & §2.4 |
| 全局锁序与并发串行化 | 三元键 `(lock_layer_rank, entity_type_rank, stable_id_utf8_bytes)`（UTF-8 无符号字节序升序，复合键 4 字节大端无符号长度前缀）；权限读取共享保护、变更取排他保护；同事务 current-read；闭包变化回滚并有界重发现；输出受限内容前重授权 | P01-02 V0.2.7 §3、WP-03 §2.6 & §2.9、WP-04 §7.3、`LockPlan.java`、`A031-R02` |
| 客户端不可伪造 | Principal 仅由服务端认证上下文解析，客户端 Body/Header/Query 不可覆盖 `principal`/`role`/`department`/`tenant`/`access_scope` | WP-03 §2.3(1)(2)、WP-04 §3.3 |

### 1.2 未冻结 / 待决语义（继续关闭，严禁擅自发明）

| 编号 | 未冻结事项 | 依据 | 未决前默认安全状态 |
|---|---|---|---|
| **U-01** | `PolicyDefinition` 闭合 JSON Schema 与 `policy_definition.schema_version` 常量 | `DB-00` L118–128 无 `schema_version` CHECK 常量 | `PENDING OWNER DECISION`（见第二章候选 `D-A031-01`） |
| **U-02** | 单文档 `ACL Snapshot` 闭合 JSON Schema | `DB-00` L76–94 无 `schema_version` 列 | `PENDING OWNER DECISION`（见第三章候选 `D-A031-02`） |
| **U-03** | `WP04-D01A`～`D08` 正式角色与 capability 映射 | L-013、WP-04 §9、L-033 D04–D05 | **全部关闭**；不授予任何正式角色，不引入 D08 方案 C 全局 `DENY-override` |
| **U-04** | 正式服务端认证机制（`serverPrincipalId` 生产来源） | L-033 D04 | **关闭**；仅受控内部调用方或隔离测试夹具提供 |
| **U-05** | 多映射域合并求值语义（`principal_mapping_dependency` 物理表允许多域） | `DB-00` L191–202 | A-03.1 仅支持单映射域阶段范围（见第五章 `D-A031-03`），多域保持 `503` fail-closed |
| **U-06** | Wiki 空交集专用 HTTP/业务码与 `final_access_scope_snapshot_jcs` 无损表达 | WP-04 §4.4、L-013 | `NEEDS_CONTRACT_CLARIFICATION`；绝不以单文档 ACL Schema 替代 |
| **U-07** | A-03.2 权威写路径、业务写 API、Release/InputReference、API-10、模型、Gold/Vault | WP-07 §8.1、L-033、L-034 | 全部保持关闭 |

---

## 二、Phase A｜PolicyDefinition 闭合 Schema 候选（`policy-definition-jcs-v1`）

> **状态：`CANDIDATE ONLY — PENDING INDEPENDENT REVIEW & OWNER APPROVAL`**
> **候选 Schema 附件**：`experiments/evidence/p02a-a031-remaining-contract-research-v1.1/policy-definition-jcs-v1.candidate.schema.json`

### 2.1 正文可见性、正文读取 Capability 与具体 Operation Capability 的三层独立关系

为严格落实 WP-03 §2.3(4)(6)(7)、§2.4 及 WP-04 §4.3、§5.1.2，请求评估必须明确区分以下三层**彼此独立、不可互推**的门禁：

| 门禁层 | 权威来源 | 含义 | 不通过时的冻结错误分类 |
|---|---|---|---|
| **Layer A｜资源可见层**（`metadata_visibility` / `body_visibility` + `AccessScope` allow-set） | `access_scope` + `access_scope_member` + `acl_version.acl_snapshot_jcs_bytes` | 该 Principal 对目标文档在当前操作所需可见层（元数据层或正文层）是否**可见** | **`404 NOT_FOUND_OR_NOT_VISIBLE`**（先于所有 capability 检查，防止枚举） |
| **Layer B｜正文读取门禁 Capability**（`lab:document:read-content`；隔离测试等价项 `fixture:op:read-content`） | `policy_definition.definition_jcs_bytes` 中对应的 `operations` 条目 | 该 Principal 在策略域下是否具备**读取正文的能力**（如 `admin` 默认不具备） | **`403 ACCESS_DENIED`**（仅当 `readsBody=true` 且 Layer A 正文层已可见时检查） |
| **Layer C｜具体 API Operation Capability**（21 个冻结操作名；隔离测试等价项 `fixture:op:read-metadata` / `read-body` / `restricted-action`） | `policy_definition.definition_jcs_bytes` 中对应的 `operations` 条目 | 该 Principal 在可见对象上是否具备执行该具体 API 操作的许可 | **`403 ACCESS_DENIED`**（仅当 Layer A 已通过后检查） |

> **关键判定顺序**：
> 1. 认证主体无效/禁用 → `401 PRINCIPAL_REQUIRED`；
> 2. 权威数据损坏/不完整/漂移 → `503 DEPENDENCY_UNAVAILABLE`；
> 3. **Layer A 可见性检查**：元数据操作检查 `metadata` 可见；正文操作（`readsBody=true`）**必须同时满足 `metadata` 可见且 `body` 可见**（或按操作所需可见层：`body` 不可见即不可见）→ 不通过一律返 **`404 NOT_FOUND_OR_NOT_VISIBLE`**；
> 4. **Layer B + Layer C Capability 检查**：若 `readsBody=true`，同时验证主体匹配正文读取门禁 capability（`lab:document:read-content` 或测试 Profile 等价项 `fixture:op:read-content`）**AND** 匹配请求的 `operation` capability → 任一缺失或不匹配返 **`403 ACCESS_DENIED`**；
> 5. 全部通过 → `ALLOW`。

### 2.2 Capability 精确白名单与 Profile 物理隔离（禁止通配前缀与混用）

| 白名单 Profile（构造期不可变枚举） | 精确允许的 Capability 集合 | 适用范围与隔离约束 |
|---|---|---|
| **`PRODUCTION_FROZEN_22`** | **22 个固定标识符**：<br>1. 独立正文读取门禁（1 个）：`lab:document:read-content`<br>2. WP-03 §2.4 冻结 API 操作 capability（21 个）：`lab:document:import`、`lab:document:version:create`、`document_withdrawer`、`lab:wiki:build`、`lab:wiki:validate`、`lab:wiki:review`、`lab:wiki:publish`、`lab:search:execute`、`lab:evidence:read`、`lab:qa:execute`、`lab:experiment:run:create`、`lab:experiment:query:record`、`lab:experiment:run:read`、`lab:document:read-metadata`、`document_reviewer`、`document_publisher`、`evaluator`、`lab:claim-inventory:create`、`lab:claim-inventory:attest`、`lab:amendment-scope:submit`、`lab:amendment-scope:review` | 未来生产装配唯一允许的 Profile；在 `WP04-D01A`～`D08` 未裁定前，生产业务路由与角色写入继续关闭 |
| **`A031_ISOLATED_FIXTURE_4`** | **精确 4 个合成测试标识符（严禁以 `fixture:op:*` 通配前缀放行）**：<br>1. `fixture:op:read-metadata`（元数据读操作）<br>2. `fixture:op:read-body`（正文读操作）<br>3. `fixture:op:read-content`（独立正文读取门禁 capability 等价项）<br>4. `fixture:op:restricted-action`（无权/受限操作负例） | 仅限 A-03.1 隔离单测与 `oa_knowledge_lab_a031` 实库合成测试装配；**严禁**与 `PRODUCTION_FROZEN_22` 合并、**严禁**在生产配置启用、**严禁**运行时动态切换 |

### 2.3 权威非法 Capability vs 合法请求缺授权的错误分类区分

- **情形 1｜权威 `PolicyDefinition` 中包含不在当前激活白名单内的 capability**（例如在 `A031_ISOLATED_FIXTURE_4` 中出现 `fixture:op:unlisted` 或混入 `lab:document:read-content`；或在 `PRODUCTION_FROZEN_22` 中出现未知字符串）：属于**权威策略数据损坏/非法定义** → 解码阶段直接 fail-closed 拒绝，返回 **`AUTHORITY_UNAVAILABLE` (`503 DEPENDENCY_UNAVAILABLE`)**，绝不跳过非法条目继续求值。
- **情形 2｜权威 `PolicyDefinition` 完全合法，但请求的 `capability` 未配置在 `operations` 中（或主体不匹配其规则）**：在目标对象可见前提下，属于**合法请求缺少操作授权** → 返回 **`DENIED` (`403 ACCESS_DENIED`)**。

### 2.4 闭合字段定义、长度约束与确定性首错校验顺序

保留 §2.2 方案 A 的闭合 `operations` 数组设计（禁止额外字段、禁止缺失、禁止 `null`）：

| 路径 | 类型 / 字符集 | 长度 / 范围 | 排序、唯一性与对账规则 |
|---|---|---|---|
| `$.schema_version` | `string` (ASCII) | `24..64` | 固定常量 `"policy-definition-jcs-v1"`；必须精确等于 `policy_definition.schema_version` |
| `$.policy_domain_key` | `string` (UTF-8) | `1..128` 字符 | 精确等于 `policy_definition` / `policy_version` / `policy_guard` 对应列 |
| `$.policy_version` | `integer` | `1..9007199254740991` | 十进制精确正安全整数；精确等于三表 `policy_version` 列 |
| `$.operations` | `array<object>` | `0..N`（受 8 MiB 总预算约束） | 按 `capability` **UTF-8 无符号字节序严格升序**；禁止重复 `capability`；`[]` 合法（默认拒绝所有操作） |
| `$.operations[*].capability` | `string` (ASCII) | `1..128` 字符 | 必须精确命中当前不可变白名单 Profile |
| `$.operations[*].role_mode` | `string` (ASCII) | 枚举 | 严格为 `"ALLOW_SET"` 或 `"UNRESTRICTED"` |
| `$.operations[*].role_allow_set` | `array<string>` | 元素 `1..128` UTF-8 字符 | UTF-8 无符号字节序严格升序、无重复；`role_mode=="UNRESTRICTED"` 时必须为 `[]`；`ALLOW_SET` 时允许 `[]`（恒 `DENY`） |
| `$.operations[*].department_mode` | `string` (ASCII) | 枚举 | 严格为 `"ALLOW_SET"` 或 `"UNRESTRICTED"` |
| `$.operations[*].department_allow_set` | `array<string>` | 元素 `1..128` UTF-8 字符 | 同 `role_allow_set` |

**确定性首错校验顺序（对齐 WP-05 §7.4，单输入隔离首个失败，零持久化输出）**：
1. 原始字节非空且 `<= 8,388,608` bytes（`MAX_BYTES`）→ 2. 拒绝 UTF-8 BOM（`BOM`）→ 3. 原始字节 SHA-256 精确匹配 `policy_definition.policy_hash`（`POLICY_HASH_MISMATCH` → `503`）→ 4. 严格 UTF-8 解码（`UTF8_INVALID`）→ 5. RFC 8259 文法与预算（`JSON_GRAMMAR` / `DEPTH_LIMIT` [<=64] / `NUMBER_TOKEN_LIMIT` [<=128 ASCII B] / `STRING_LIMIT` [<=1,048,576 scalar]）→ 6. 标量检查（`UNPAIRED_SURROGATE` / `NONCHARACTER`）→ 7. 递归重复键（`DUPLICATE_KEY`）→ 8. 闭合 Schema 字段序检查（按根键字典序 `operations` → `policy_domain_key` → `policy_version` → `schema_version`；对象内按字段字典序；先类型再整数精确性 `INTEGER_NOT_EXACT` 与范围 `INTEGER_RANGE`，再枚举/白名单/长度/排序/唯一/`UNRESTRICTED` 空集 `SCHEMA_INVALID`）→ 9. RFC 8785 JCS 重序列化逐字节全等 `Arrays.equals(rawBytes, canonicalBytes)`（`NON_CANONICAL_JCS` → `503`）→ 10. 完整复合身份与关系表对账（`IDENTITY_MISMATCH` → `503`）。

---

## 三、Phase B｜单文档 ACL Snapshot 闭合 Schema 候选（`acl-snapshot-jcs-v1`）

> **状态：`CANDIDATE ONLY — PENDING INDEPENDENT REVIEW & OWNER APPROVAL`**
> **候选 Schema 附件**：`experiments/evidence/p02a-a031-remaining-contract-research-v1.1/acl-snapshot-jcs-v1.candidate.schema.json`
> **明确范围限制**：仅适用于单文档 `acl_version.acl_snapshot_jcs_bytes`；**严禁**自动扩展或冒充为 Wiki 多来源 `final_access_scope_snapshot_jcs`（继续保持 `NEEDS_CONTRACT_CLARIFICATION`）。

### 3.1 14 个闭合根字段、物理长度约束与交叉对账

| 字段（按根键校验字典序） | 类型 / 字符集 | 长度 / 范围 | 不可空 | 关系表交叉对账锚点（100% 精确相等，否则 `503`） |
|---|---|---|---|---|
| `access_scope_id` | `string` (UTF-8) | `1..128` 字符 | 必填非 `null` | `acl_version` / `access_scope` / `access_scope_binding` / `policy_binding` |
| `acl_version` | `integer` | `1..9007199254740991` | 必填非 `null` | `acl_version.acl_version` |
| `acl_version_id` | `string` (UTF-8) | `1..128` 字符 | 必填非 `null` | `acl_version.acl_version_id` / `policy_binding.acl_version_id` |
| `body_visibility` | `string` (ASCII) | `"ALLOW"` \| `"DENY"` | 必填非 `null` | `access_scope.body_visibility` |
| `department_allow_set` | `array<string>` | 元素 `1..128` UTF-8 字符 | 必填非 `null` | UTF-8 无符号字节序升序无重复；`UNRESTRICTED` 时必为 `[]`；与 `access_scope_member(dimension='DEPARTMENT')` 集合全等 |
| `department_mode` | `string` (ASCII) | `"ALLOW_SET"` \| `"UNRESTRICTED"` | 必填非 `null` | `access_scope.department_mode` |
| `logical_document_id` | `string` (UTF-8) | `1..128` 字符 | 必填非 `null` | `logical_document` / `access_scope_binding` / `acl_version` / `policy_binding` |
| `metadata_visibility` | `string` (ASCII) | `"ALLOW"` \| `"DENY"` | 必填非 `null` | `access_scope.metadata_visibility` |
| `policy_domain_key` | `string` (UTF-8) | `1..128` 字符 | 必填非 `null` | `policy_guard` / `access_scope` / `access_scope_binding` / `acl_version` / `policy_binding` |
| `policy_hash` | `string` (ASCII) | 固定 64 位 `^[0-9a-f]{64}$` | 必填非 `null` | `acl_version.policy_hash` / `policy_binding.policy_hash` / `policy_guard.policy_hash` |
| `policy_version` | `integer` | `1..9007199254740991` | 必填非 `null` | `acl_version.policy_version` / `policy_binding.policy_version` / `access_scope.policy_version` / `policy_guard.policy_version` |
| `role_allow_set` | `array<string>` | 元素 `1..128` UTF-8 字符 | 必填非 `null` | UTF-8 无符号字节序升序无重复；`UNRESTRICTED` 时必为 `[]`；与 `access_scope_member(dimension='ROLE')` 集合全等 |
| `role_mode` | `string` (ASCII) | `"ALLOW_SET"` \| `"UNRESTRICTED"` | 必填非 `null` | `access_scope.role_mode` |
| `schema_version` | `string` (ASCII) | `19..64` | 必填非 `null` | 固定常量 `"acl-snapshot-jcs-v1"` |

### 3.2 历史不可变 ACL 与当前有效授权的严格区分

- **历史不可变性**：`acl_version` 一旦写入，`acl_snapshot_jcs_bytes`、`acl_hash` 及所有复合身份列均**不可变**；任何策略升级或权限撤销**绝不原地重写历史 `acl_version` 字节或历史摘要**，而是追加新的 `acl_version` 并切换 `policy_binding` 的 `status`（旧置 `removed`，新置 `active`）。
- **当前有效授权判定**：仅被当前 `status = 'active'` 的 `policy_binding` 指向、且其 `(policy_domain_key, policy_version, policy_hash)` 与当前 `policy_guard` 一致的唯一 `acl_version` 可用于当前授权求值；历史 `removed` 绑定或指向旧 `policy_version`/`policy_hash` 的 `acl_version` 均不可放行（后者触发 `503 DEPENDENCY_UNAVAILABLE`）。
- **首错校验顺序**：沿用 §2.4 同一 10 步流水线（第 3 步核对 `acl_version.acl_hash`，第 8 步按上表 14 个根字段字典序依次校验）。

### 3.3 候选 Golden Vectors 与实算预期摘要（6 正 + 14 负）

完整规范 JSON、UTF-8 hex、负例输入与唯一预期首错已归档至 `experiments/evidence/p02a-a031-remaining-contract-research-v1.1/a031-policy-acl-golden-vectors.json`（正例由本地 `Node.js v24.15.0` RFC 8785 序列化与 `crypto` SHA-256 实算，独立 Java/Python 三语言复核待实施阶段执行）：

| Vector ID | Profile | 字节数 | 实算预期 SHA-256（小写 64 hex） | 验证目标 |
|---|---|---:|---|---|
| `POL-POS-01` | `policy-definition-jcs-v1` | 644 | `c60b9316e159c43de71545abad9e3d5a74e10c98f53fcbfa5653ba9a1df626d7` | 含 `read-body`/`read-content`/`read-metadata` 完整合成策略 |
| `POL-POS-02` | `policy-definition-jcs-v1` | 123 | `a9d99d23a1df98d3622f02a90aac39226823ce87fde8a8889af34944789f92cd` | 合法空 `operations: []`（全拒绝） |
| `POL-POS-03` | `policy-definition-jcs-v1` | 270 | `f877d71896241b8f3c7a361f4e8dd5685d98010df6d00ae10cfc248f4dc27ac3` | `ALLOW_SET` + 空 `role_allow_set: []`（恒 `DENY`） |
| `ACL-POS-01` | `acl-snapshot-jcs-v1` | 501 | `5c6f917b95246a66fce275eda5b498dcd4417e919374deda51278e51c677ee8c` | 锚定 `POL-POS-01` 双维度 `ALLOW_SET` + 双 `ALLOW` |
| `ACL-POS-02` | `acl-snapshot-jcs-v1` | 515 | `b7a48e273a97a57d60ed2bd54af2e925bdb90bb3ea87ad4a52a17c2a2484e9ad` | `metadata=ALLOW`、`body=DENY`（支撑 F-01 / P04-A13 404 用例） |
| `ACL-POS-03` | `acl-snapshot-jcs-v1` | 479 | `b1f35240ab8acc875bea01638d10210ad81cba535bd2e269db83cbc5f0e2c4ab` | 锚定 `POL-POS-03` 空 `role_allow_set: []` |

14 条负例（`POL-NEG-01`～`08`、`ACL-NEG-01`～`06`）分别覆盖：转义等价重复键（`DUPLICATE_KEY`）、含 `fixture:op:` 前缀但不在精确 4 项白名单内的非法 capability（`SCHEMA_INVALID`）、在测试 Profile 混入生产 capability（`SCHEMA_INVALID`）、`UNRESTRICTED` 配非空 allow-set（`SCHEMA_INVALID`）、数组未按 UTF-8 升序（`SCHEMA_INVALID`）、额外字段（`SCHEMA_INVALID`）、超安全整数 `2^53`（`INTEGER_RANGE`）、非精确整数 `1.5`（`INTEGER_NOT_EXACT`）、大写 `policy_hash`（`SCHEMA_INVALID`）、重复成员（`SCHEMA_INVALID`）、非可空字段传 `null`（`SCHEMA_INVALID`）以及含空白或键未排序的非规范 JCS 字节（`NON_CANONICAL_JCS`）。

---

## 四、Phase C｜权威锁序、InnoDB 物理锁顺序与 Current-Read 协议修订

### 4.1 区分冻结 `LockPlan` 实体（8 张）与附属关系表（6 张）

本闭包共 14 张物理表，**不新增任何新的正式 `LockPlan` 层或 `entity_type_rank`**，严格区分：
- **冻结 `LockPlan` 实体（8 张）**：
  - 单键实体（UTF-8 无符号字节序）：`POLICY_GUARD(10,0)`、`PRINCIPAL_MAPPING_GUARD(20,0)`、`LOGICAL_DOCUMENT(30,0)`、`ACCESS_SCOPE_BINDING(60,10)`、`ACL_VERSION(60,20)`；
  - **2 元复合键实体（必须使用 `LockPlan.Key.composite(...)` 4 字节大端无符号长度前缀编码排序）**：
    - `POLICY_VERSION(60,30)`：`composite(POLICY_VERSION, policy_domain_key, Long.toString(policy_version))`
    - `POLICY_DEFINITION(60,40)`：`composite(POLICY_DEFINITION, policy_domain_key, Long.toString(policy_version))`
    - `PRINCIPAL_MAPPING_DEPENDENCY(90,50)`：`composite(PRINCIPAL_MAPPING_DEPENDENCY, principal_mapping_domain_key, logical_document_id)`
- **附属关系表（6 张，由所属 Guard / 父实体保护，非独立顶层 `LockPlan` 实体）**：
  - 归属 Layer 20 域保护：`principal_mapping_domain`、`experiment_principal`、`principal_membership`
  - 归属 Layer 60 域保护：`policy_binding`、`access_scope`、`access_scope_member`

### 4.2 锁序反转风险剖析（回应审查意见 C-3）

V1.0 §3.2 将归属 Layer 20 的附属表（`principal_mapping_domain`、`experiment_principal`、`principal_membership`）安排在 Layer 60（`acl_version`/`policy_definition`）之后读取。**经审查复核，该安排存在跨实体物理锁序反转隐患**：
- `experiment_principal`（PK `principal_id`）是跨映射域共享的全局主体行；写方按冻结锁序在取得 `PRINCIPAL_MAPPING_GUARD(20,0)` 排他锁后即操作 `principal_mapping_domain`/`experiment_principal`/`principal_membership`，随后才进入 `LOGICAL_DOCUMENT(30,0)` 与 Layer 60/90。
- 若读方在第 60 层之后才对 `experiment_principal` 加 `FOR SHARE`，当另一并发写事务涉及不同域但共享同一 `principal_id` 并触及 Layer 60 时，就会在 `Layer 60 <-> experiment_principal` 间出现物理锁顺序反转风险。
- **V1.1 修订结论**：将逻辑保护层与物理加锁顺序严格对齐——**所有 Layer 20 附属表紧随 `PRINCIPAL_MAPPING_GUARD(20,0)` 之后、在进入 `LOGICAL_DOCUMENT(30,0)` 之前获取 `FOR SHARE`**；所有 Layer 60 附属表紧随 `ACCESS_SCOPE_BINDING(60,10)` 之后、在进入 Layer 90 之前获取 `FOR SHARE`。由此实现**读方（`FOR SHARE`）与撤销写方（`FOR UPDATE`）物理记录锁取得顺序 100% 一致**，且无需修改冻结 `LockPlan`。

### 4.3 读写一致的完整物理锁序与两阶段 Current-Read 协议

**重要原理澄清**：
- **普通一致性读（非锁定 `SELECT`）仅用于阶段 0 独立探索事务**；探索结束必须立即 `connection.rollback()` 释放探索 Read View，绝不把探索读数当权威读数。
- **阶段 1 权威读事务内**：即使在 `REPEATABLE-READ` 隔离级别下，MySQL InnoDB 的 **Locking Read（`SELECT ... FOR SHARE`）始终是真正的 Current Read**，不会使用此前旧 Read View；但为彻底杜绝任何单条 SQL 退化为普通快照读，阶段 1 事务内**所有 14 张表的 `SELECT` 均强制使用 `FOR SHARE`**。
- **不得仅以 SQL `ORDER BY` 证明物理锁顺序**：MySQL 优化器对 `IN (...) ORDER BY ... FOR SHARE` 可能采用不同索引路径或 filesort（先加锁后排序），不能保证物理锁顺序。**强制规则**：每个 `LockPlan` 层若有多键，必须在 Java 侧先按 `LockPlan.ORDER`（单键 UTF-8 字节序 / 复合键长度前缀字节序）排序，再**逐键按精确主键等值查询（`WHERE pk = ? FOR SHARE`）依次加锁**。

**读写一致物理执行顺序（读方 `FOR SHARE` / 写方 `FOR UPDATE`）**：

| 物理阶段 | 目标表 | 访问路径与物理锁类型 | 校验与保护作用 |
|---:|---|---|---|
| 1 | `policy_guard` (`10,0`) | Java 按 `LockPlan.ORDER` 逐键 PK 等值 `FOR SHARE`（`S,REC_NOT_GAP`） | 根级策略串行化屏障，阻塞/等待并发 Policy 撤销 |
| 2 | `principal_mapping_guard` (`20,0`) | Java 按 `LockPlan.ORDER` 逐键 PK 等值 `FOR SHARE`（`S,REC_NOT_GAP`） | 根级映射串行化屏障，阻塞/等待并发 Mapping 撤销 |
| 3 | Layer 20 附属表：`principal_mapping_domain` → `experiment_principal` → `principal_membership` | 前两表逐键 PK `FOR SHARE`（`S,REC_NOT_GAP`）；`principal_membership` 按 `(principal_id, domain_key)` 范围 `FOR SHARE`（Next-Key / Gap Lock） | 与写方 Layer 20 顺序完全对齐，消除 `Layer 60 <-> experiment_principal` 反转；校验 `enabled=1` 及域版本哈希 |
| 4 | `logical_document` (`30,0`) | PK 等值 `FOR SHARE`（`S,REC_NOT_GAP`） | 锚定文档根存在性及 `guard_identity = logical_document_id` |
| 5 | Layer 60：`access_scope_binding` (`60,10`) → `policy_binding` → `access_scope` → `access_scope_member` → `acl_version` (`60,20`) → `policy_version` (`60,30`) → `policy_definition` (`60,40`) | `access_scope_binding` 与 `policy_binding` 按 `(logical_document_id, status='active')` 索引范围 `FOR SHARE`（Next-Key / Gap Lock 防并发幻影 active 绑定）；其余单行/成员按 PK 或 `access_scope_id` 范围 `FOR SHARE`；`policy_version`/`policy_definition` 按复合键顺序 PK `FOR SHARE` | 核验唯一 `active` 绑定、复合 FK 链、JCS 字节与关系表零差异 |
| 6 | `principal_mapping_dependency` (`90,50`) | 按 `ix_1(logical_document_id, principal_mapping_domain_key)` 范围 `FOR SHARE`（Next-Key / Gap Lock） | 核验文档完整映射域依赖集合未扩大/缩小，且 `(mapping_version, mapping_hash)` 与 Layer 20 一致 |

### 4.4 索引范围扫描、空集合、幻读与闭包变化的双层保护机制

1. **防幻读与防空集合漏锁**：对 `access_scope_binding(logical_document_id, status='active')`、`policy_binding(logical_document_id, status='active')`、`principal_mapping_dependency(logical_document_id)` 与 `principal_membership(principal_id, domain_key)` 的 `FOR SHARE` 范围扫描，在 InnoDB `REPEATABLE-READ` 下对扫描记录与间隙（含空集合对应间隙）施加 **Next-Key Lock / Gap Lock**，防止并发事务在同一范围内插入新的幻影行。
2. **根 Guard 串行化为主防线**：绝不单靠 Gap Lock；任何新增/变更绑定或依赖的合法写事务均须先持 `POLICY_GUARD(10,0)` / `PRINCIPAL_MAPPING_GUARD(20,0)` / `LOGICAL_DOCUMENT(30,0)` 排他锁，与读方在步骤 1、2、4 串行化。
3. **闭包扩大/缩小处理**：步骤 1～6 完成后，将 current-read 得到的完整 Guard 集合、Binding 集合、`principal_mapping_dependency` 集合及 `(version, hash)` 与阶段 0 探索计划逐项比对。**任何扩大、缩小、版本漂移或出现未锁定域，立即 `rollback()` 释放全部锁，在 `MAX_ATTEMPTS = 3` 内从阶段 0 重新探索**；严禁持后序锁补取前序锁；超限返回 `503 DEPENDENCY_UNAVAILABLE`。

---

## 五、Phase D｜单映射域阶段范围与错误分类精确矩阵

> **重要定位修订（回应审查意见 D）**：`D-A031-03` 仅为 **A-03.1 阶段有限支持范围（Phase-Limited Scope）**，**不修改** `principal_mapping_dependency` 的物理多域表结构，也**不**将逻辑模型永久收窄为单域模型。未来若需支持单文档多映射域，可按版本化契约平滑扩展。

| 序号 | 运行时场景 | 权威状态是否健康 | 唯一预期 `Decision` | 冻结 WP-03 HTTP / 错误码 | 正式依据 |
|---:|---|---|---|---|---|
| 1 | `principal_mapping_dependency` **恰好 1 条**有效记录且版本/哈希与 Guard/Domain 一致 | 健康 | 继续进入可见性与 capability 求值 | 视求值结果（`ALLOW` / `404` / `403`） | A-03.1 阶段支持范围 |
| 2 | `principal_mapping_dependency` **多于 1 条**（多映射域语义尚未批准） | 多域未启用 | `AUTHORITY_UNAVAILABLE` | `503 DEPENDENCY_UNAVAILABLE` | 阶段范围 fail-closed，不擅自做并集/交集 |
| 3 | 文档存在，但**缺少必要权威依赖**（`0` 条 `principal_mapping_dependency`、或 `0` 条 `active` `policy_binding`/`access_scope_binding`、或 Guard 行缺失） | 权威闭包不完整 | `AUTHORITY_UNAVAILABLE` | `503 DEPENDENCY_UNAVAILABLE` | WP-03 §2.3(3)、WP-04 §4.4 |
| 4 | **权威数据损坏或版本漂移**（Guard/Domain/Version/Definition/Dependency/Binding 版本或哈希不匹配、JCS 篡改或非规范、关系表与 JSON 漂移、多条 `active` binding 冲突、策略含非法 capability） | 权威不可信 | `AUTHORITY_UNAVAILABLE` | `503 DEPENDENCY_UNAVAILABLE` | `A031-R04`、WP-03 §2.7 |
| 5 | **已认证且启用的主体，在健康映射域中缺少所需 `ROLE` 或 `DEPARTMENT` 成员映射**（`principal_membership` 返回空集或仅缺一维，而 `ALLOW_SET` 要求匹配） | **权威服务健康** | **`NOT_VISIBLE`**（若目标需要该维度可见） | **`404 NOT_FOUND_OR_NOT_VISIBLE`** | **WP-04 `P04-A16`（L417）& §5.1.2（L181）**：严禁归类为 `503`！ |
| 6 | 主体缺失、未知或 `experiment_principal.enabled = 0` | 健康 | `PRINCIPAL_REQUIRED` | `401 PRINCIPAL_REQUIRED` | WP-03 §2.7、WP-04 §3.3 |
| 7 | `logical_document` 不存在，或主体不满足操作所需可见层（`metadata` 或 `body`） | 健康 | `NOT_VISIBLE` | `404 NOT_FOUND_OR_NOT_VISIBLE` | WP-03 §2.3(6)、WP-04 §5.1.2 |

---

## 六、Phase E｜F-01～F-06 源码缺陷与物理适配器整改追踪

核验基线：`15b827d56a029fc00ef97e10d92f964b8d617662`（本轮 Antigravity **不修改**任何 Java 生产源码或测试源码，由 Codex 在获批后实施）。

| 编号 | 性质定性 | 源码位置（`15b827d`） | 正式依据 | 必须完成的整改内容与退出条件 |
|---|---|---|---|---|
| **F-01** | **已确认的冻结契约实施缺陷（MANDATORY FIX，非可选设计）** | `ReadAuthorization.java` L86–91；`ReadinessTest.java` L36 & L68 | WP-04 §5.1.2、D07B、P04-A13、P04-A42、WP-03 §2.3(6) | 1. 修正 `ReadAuthorization.evaluate`：`readsBody=true` 时，先检查正文可见性（`snapshot.body() != null && snapshot.body().matches(membership)`），不通过返 **`Decision.NOT_VISIBLE` (`404`)**；<br>2. 仅在所需可见层成立后，再检查正文读取门禁 capability 与具体 operation capability，缺失返 **`Decision.DENIED` (`403`)**；<br>3. 同时缺少正文可见性与 operation 时，**不可见优先返 `404`**；<br>4. 修正 `ReadinessTest.java` L36 & L68 错误断言，补齐 `P04-A13`、`P04-A42`、`P04-A43` 及双缺失回归用例。 |
| **F-02** | **待物理适配器验证的 InnoDB RR 风险**（未构成已发生真实数据库越权） | `JdbcReadOnlyAuthority.java` L86–95 | WP-03 §2.6、`A031-R02` | 拆分为独立探索事务（探索后 `rollback()` 清 Read View）+ 权威全量 `FOR SHARE` 事务；通过真实 MySQL 撤销竞争测试 `A031-LIVE-02A/02B` 证实零陈旧读。 |
| **F-03** | 实施缺口（缺失/禁用/不存在误归类 503） | `JdbcReadOnlyAuthority.java` L90–91, L96 | WP-03 §2.7、WP-04 §5.1.2 & `P04-A16` | 探索与当前读返回结构化结果，精确区分 `401`（主体无效/禁用）、`404`（文档不存在或主体缺成员不可见）与 `503`（权威闭包破损/依赖故障）。 |
| **F-04** | 实施缺口（仅锁 2 表，无物理实现与解码器） | `JdbcReadOnlyAuthority.java` L20–27, L64–69 | `A031-R01`、`A031-R04`、DB-00、FK-01 | 实施 `JdbcAuthorityRows`（按第四章 14 表读写一致物理锁序）与 `PolicyAclSnapshotDecoder`（接入 A-04 `ContentSha256`/`StrictJsonPrevalidator`/`JcsCanonicalizer`），通过全部 20 条 Golden Vectors 与实库测试。 |
| **F-05** | 实施缺口（缺冻结 `CapabilityDecision` 完整审计投影） | `ReadAuthorization.java` L54–60；`JdbcReadOnlyAuthority.java` L81 | **WP-04 §7.2（L339–350）** | 不可变 `CapabilityDecisionReceipt` 必须完整绑定冻结要求的全部字段：`principalId`、`resourceId`、`capability`、`policyDomainKey`、`policyVersion`、`policyHash`、`principalMappingDomainKey`、`principalMappingVersion`、`principalMappingHash`、`decision`（另附 `aclVersionId`、`aclHash`、`readsBody`），**不得只记录版本而遗漏主体、资源及具体操作**。 |
| **F-06** | 实施缺口（缺内容输出前两阶段重授权入口） | `JdbcReadOnlyAuthority.java` L18；`AuthorizedRawReader.java` L41–49 | WP-03 §2.9、WP-04 `P04-A28`/`A37`、`A031-R02` | 暴露受控 `evaluateWithReceipt(...)` 与 `revalidateBeforeOutput(Principal, document, capability, readsBody, previousReceipt)`，并通过实库测试 `A031-LIVE-05` 证实外部 IO 窗口期间并发撤销必被拦截、零旧正文输出。 |

---

## 七、Phase F｜既有数据库核对与精确新增授权候选（可直接审批）

> **核验边界**：本轮**未连接数据库**，既有 6 个历史 schema 与账号盘点均基于 A-02.1 (`579b272` `P02A_A021_L026_R08_R10_FINAL_CLOSURE.md`) 与 A-02.2 (`1c2c018` `PERMISSIONS.log` / `HOST_STATE.json`) 固定归档证据；本机实时运行态与当前 `SHOW GRANTS` 标为 **`NOT VERIFIED (LIVE)`**，**不将历史归档证据冒充为实时数据库核验结果**。

### 7.1 既有环境核对结论（无可用预建隔离库与分离账号）

- **目标 Lab 实例（归档指纹）**：`MySQL84Lab`（`NT SERVICE\MySQL84Lab`，MySQL `8.4.13`，`127.0.0.1:3307`，CA SHA-256 `b519b8d48f291ef335e7ef770a6b0d80c73a91bb26d46c81f037de72c2552e31`，TLS `VERIFY_IDENTITY`）。
- **绝对受保护隔离对象**：`MySQL81`（`::3306`/`::33060`）、正式 OA、以及既有 6 个历史 Lab schema（`oa_knowledge_lab` [58 表]、`oa_knowledge_lab_a021` [63 表]、`oa_knowledge_lab_a021_restore` [63 表]、`oa_knowledge_lab_a022` [63 表]、`oa_knowledge_lab_a022_l028` [64 表]、`oa_knowledge_lab_a022_l028_restore` [64 表]）。
- **结论**：既有账号均绑定上述历史受保护库或已 `ACCOUNT LOCK`，**不存在**专用于 A-03.1 的预建隔离 schema 或 14 表最小 `SELECT` / 受控 fixture 写入角色。

### 7.2 需负责人单独批准的精确数据库操作与账号授权清单

> **特别提示**：新建隔离库 `oa_knowledge_lab_a031` 及在其内执行 9 份冻结迁移**实际涉及 DDL**，必须取得负责人单独明确批准；**仅允许执行既有 9 份冻结迁移（`DB-00`～`DB-05` + `FK-01`～`FK-03`，192 条 DDL，63 表 / 129 FK），严禁新增或修改任何迁移脚本**。

1. **实际执行主体（受控管理委派）**：沿用 A-02.1 / A-02.2 已验收模式，由负责人在一次性本地交互安全窗口（`installation-delegate`，凭据仅内存传递、不落盘、不入 Git/日志）执行 `CREATE DATABASE`、`CREATE USER`、`GRANT`、`REVOKE`、`ACCOUNT LOCK`；执行前逐连接核验 `MySQL84Lab` 完整指纹与 TLS `VERIFY_IDENTITY`。
2. **连接与会话强制门禁（全部 5 个账号）**：全部限定 `@'127.0.0.1'`、`REQUIRE SSL`；应用/测试通过 `LabVerifiedConnections` 逐物理连接核验 `server_uuid`、TLS `VERIFY_IDENTITY`、`version`、`port=3307`、`datadir`、`innodb_page_size=16384`、`DATABASE()='oa_knowledge_lab_a031'`、`CURRENT_USER()`、`sql_mode`（6 项精确相等）、`time_zone='+00:00'`、`utf8mb4`、`utf8mb4_0900_ai_ci`、`REPEATABLE-READ`、`FOREIGN_KEY_CHECKS=1`。
3. **5 个分离账号精确权限矩阵**：

| 账号（`@'127.0.0.1' REQUIRE SSL`） | 精确权限范围 | 生命周期与撤权锁定要求 |
|---|---|---|
| **`oa_a031_migrator`** | 仅在一次性建表窗口内：`GRANT CREATE, ALTER, INDEX, REFERENCES, SELECT ON oa_knowledge_lab_a031.*`（零 `DROP`/`SUPER`/`GRANT OPTION`） | 执行 9 份冻结迁移 + `reconcile-physical-dictionary.mjs` 63 表/129 FK 零差异对账后，**立即 `REVOKE ALL` + `ACCOUNT LOCK`**（验证登录报 `errno=3118`） |
| **`oa_a031_readonly`**（A-03.1 被测运行账号） | **逐表精确 `SELECT`（共 14 张表，零 `.*` 通配、零写权限、零 DDL、零 `LOCK TABLES`）**：<br>`logical_document`, `experiment_principal`, `principal_membership`, `principal_mapping_guard`, `principal_mapping_domain`, `principal_mapping_dependency`, `policy_guard`, `policy_version`, `policy_definition`, `access_scope`, `access_scope_member`, `access_scope_binding`, `acl_version`, `policy_binding` | 仅保留该 14 表只读 `SELECT` 作为 A-03.1 验收与后续只读回归运行账号 |
| **`oa_a031_fixture_writer`**（受控合成夹具装载/撤销/清理） | **逐表逐操作最小 DML（仅测试窗口内）**：<br>- **8 张可变表**授予 `SELECT, INSERT, UPDATE, DELETE`（用于装载、撤销竞争与清理）：`logical_document`, `experiment_principal`, `policy_guard`, `principal_mapping_guard`, `principal_mapping_domain`, `principal_mapping_dependency`, `access_scope_binding`, `policy_binding`；<br>- **3 张成员/范围表**授予 `SELECT, INSERT, DELETE`（不授 `UPDATE`，成员增删体现集合变更）：`principal_membership`, `access_scope`, `access_scope_member`；<br>- **3 张不可变历史快照表**仅授予 `SELECT, INSERT, DELETE`（**物理禁止 `UPDATE`**，仅追加新版本及测试后清理）：`policy_version`, `policy_definition`, `acl_version`。 | 实库测试执行完毕并完成合成数据清理（63 表 `COUNT(*)=0`）后，**立即 `REVOKE ALL` + `ACCOUNT LOCK`** |
| **`oa_a031_observer`**（常态只读鉴证） | `GRANT SELECT ON oa_knowledge_lab_a031.*` | 仅单库只读 `SELECT`，用于测试后 63 表零残留与字典复核 |
| **`oa_a031_diagnostic`**（临时锁图取证） | 仅在并发锁图测试窗口内：`GRANT SELECT ON performance_schema.data_locks`, `GRANT SELECT ON performance_schema.data_lock_waits` | 并发锁图取证结束后，**立即 `REVOKE ALL` + `ACCOUNT LOCK`** |

4. **权限边界负例安全验证原则（回应审查意见 F-10/11）**：
   - **严禁未经授权主动查询任何受保护历史 schema**（如 `oa_knowledge_lab_a021` / `oa_knowledge_lab_a022_l028`）来构造负例；
   - 权限边界由两类零越界证据共同证明：(a) 实库测试前后真实 `SHOW GRANTS` 与 `mysql.user.account_locked` 清单；(b) 在新隔离库 `oa_knowledge_lab_a031` 内部用 `oa_a031_readonly` 尝试 `SELECT` 第 15 张未授权表（如 `oa_knowledge_lab_a031.audit_event`）及尝试对 14 表执行 `INSERT`/`UPDATE`/`DELETE`/`CREATE TABLE`，均实证返回 MySQL `errno=1142`。
5. **实库并发与权限测试矩阵（8 组实库用例）**：
   - `A031-LIVE-01`（共享 Guard 锁与 `data_locks` 顺序取证）、`A031-LIVE-02A/02B/02C`（Policy 撤销竞争 + Mapping 撤销竞争 + 撤销回滚负对照，含 `data_lock_waits` 真实等待取证）、`A031-LIVE-03A/03B`（闭包变化回滚重发现与超限 503）、`A031-LIVE-04A`～`04I`（篡改/非规范 JCS/表与 JSON 漂移/多 active binding/缺失依赖/多映射域/主体缺成员返 404 [`P04-A16`]/`readsBody` 正文不可见返 404 [`F-01`]/禁用主体返 401）、`A031-LIVE-05`（内容输出前两阶段重授权）、`A031-LIVE-06A/06B`（14 表最小权限负例 `errno=1142` 与 `LabVerifiedConnections` 身份漂移拒绝）、`A031-LIVE-07`（并发新增 `active` binding 幻读保护与闭包扩大重试）、`A031-LIVE-08`（跨映射域共享 `experiment_principal` 并发撤销零死锁验证）。

---

## 八、Phase G｜M1 非破坏性联合集成方案修订

沿用独立后继集成分支 **`integration/p02a-m1-joint-regression`**（本轮**不创建分支、不执行合并**），补充以下强制验收边界：
1. **模块级审查与 M1 整体退出严格分离**：PR #15 的模块级验收（A-04 核心整改 + A-03.1 只读基础实库验收）与 M1 整体退出验收（A-01 + A-02.1 + A-02.2 + A-03.1 + A-04 联合闭环）分别独立审查、分别由负责人验收。
2. **先授权再集成，按届时最终验收 SHA 合并**：实际创建集成分支前必须取得负责人明确集成授权，并以届时 PR #13 与 PR #15 各自最终获验收的固定 SHA 为合并对象；继续保护 `main`、PR #13、PR #14、PR #15 原分支及历史 SHA，禁止 `rebase`/`squash`/`force push`。
3. **无损保留双线历史与管理文档权威合并**：以 `git merge --no-ff` 保留全部双线提交和原始证据；合并 `docs/DECISIONS.md`、`docs/PROJECT_STATUS.md`、`docs/WORK_LOG.md` 尾部追加冲突时严格以负责人正式决策原文为准，零改动生产源码逻辑。
4. **绝不以“文件零冲突”或“Java 方法签名兼容”替代实际运行测试**：M1 联合回归退出必须实际执行并归档：(a) 联合分支完整 `mvn clean verify`（覆盖 A-01～A-04 全部单测）；(b) 63/64 表双口径迁移静态与字典脚本回归；(c) A-02.2 真实运行时回归与 A-03.1 隔离实库并发/权限联合回归（验证 `JdbcReadOnlyAuthority` 与 PR #13 升级版 `LabVerifiedConnections` 真实协同）；(d) 打包应用路由边界核验（仅暴露 `health`/`error`）。

---

## 九、独立审查修订矩阵与最终负责人集中批准清单

### 9.1 独立审查修订矩阵（对应任务书第 12 节）

| 修订项 | 退出条件 | 本轮研究状态 | 说明 |
|---|---|---|---|
| **PolicyDefinition** | 完整 22 项冻结 capability（含 `lab:document:read-content`）+ 精确 4 项测试白名单 + 闭合 Schema + 首错顺序 | `PASS (RESEARCH CANDIDATE)` / `PENDING OWNER DECISION` | 候选规格完备，未冻结生产 |
| **ACL Snapshot** | 14 字段物理长度/字符约束、复合身份、关系表交叉对账、历史不可变与当前有效区分 | `PASS (RESEARCH CANDIDATE)` / `PENDING OWNER DECISION` | 仅限单文档，不扩展 Wiki 多来源 |
| **Golden Vector** | 6 正 + 14 负独立预期字节、实算 SHA-256 与唯一首错拒绝类别 | `PASS (NODE.JS COMPUTED)` / `NOT VERIFIED (JAVA/PYTHON)` | 独立三语言实测待实现阶段完成 |
| **LockPlan** | 8 冻结实体 vs 6 附属表区分、消除 Layer 60↔20 反转、长度前缀复合键、逐键主键加锁与幻读保护 | `PASS (RESEARCH CANDIDATE)` / `NOT VERIFIED (LIVE MYSQL)` | 实库锁图与并发测试待批准后执行 |
| **Mapping** | 明确单映射域为 A-03.1 阶段范围、7 类场景与 `P04-A16` (404 vs 503) 精确区分 | `PASS (RESEARCH CANDIDATE)` / `PENDING OWNER DECISION` | 不永久收窄物理多域模型 |
| **F-01～F-06** | F-01 确认缺陷追踪 + F-02 RR 风险定性 + F-03～F-06 缺口与完整 `CapabilityDecisionReceipt` | `PASS (TRACKED)` / `BLOCKED (AWAITING IMPLEMENTATION)` | 本轮未修改源码，移交 Codex 整改 |
| **DB Authorization** | 执行主体、DDL 审批、5 账号逐表逐操作精确权限、零越界负例与撤权锁定 | `PASS (PROPOSAL READY)` / `NOT VERIFIED (LIVE)` / `PENDING OWNER DECISION` | 零数据库连接，待负责人逐项批准 |
| **M1** | 模块级与 M1 退出分离、独立分支、双线无损与真实联合回归退出凭据 | `PASS (PROPOSAL READY)` / `PENDING OWNER DECISION` | 尚未创建分支或执行合并 |

### 9.2 最终负责人集中批准清单（`D-A031-01`～`D-A031-05`；原 F-01 已转为强制缺陷整改）

> **说明**：原 V1.0 的 `D-A031-04`（F-01 403/404 顺序纠偏）经 ChatGPT（03）核验确认为**冻结契约实施缺陷（必改项）**，不再作为可选业务设计报批，直接纳入 A-03.1 整改清单；为保持编号连续可追踪，下表保留原始编号并标注 `F-01` 为强制整改确认项。

| 决策编号 | 裁定事项 | 推荐批准方案 | 备选方案 | 未批准前默认安全状态 |
|---|---|---|---|---|
| **`D-A031-01`** | `PolicyDefinition` 闭合 Schema 候选（`policy-definition-jcs-v1`） | 批准第二章方案与 `policy-definition-jcs-v1.candidate.schema.json`：含 `lab:document:read-content` 共 22 项生产白名单与精确 4 项隔离测试白名单物理隔离、闭合 `operations` 数组、先 SHA-256 再严格预验证与 JCS 逐字节重比 | 暂缓冻结，等待更多评审 | Policy 解码继续 `BLOCKED` |
| **`D-A031-02`** | 单文档 `ACL Snapshot` 闭合 Schema 候选（`acl-snapshot-jcs-v1`） | 批准第三章方案与 `acl-snapshot-jcs-v1.candidate.schema.json`：14 闭合字段、完整复合身份、与关系表 100% 交叉对账、严格区分历史不可变 ACL 与当前有效授权；不扩展至 Wiki 多来源 | 暂缓冻结 | ACL 解码继续 `BLOCKED` |
| **`D-A031-03`** | A-03.1 阶段单映射域有限支持范围 | 批准第五章阶段范围：A-03.1 阶段仅支持恰好 1 个有效映射域（多域返 `503`、缺权威依赖返 `503`、健康域内主体缺成员映射按 `P04-A16` 返 `404`），不改变物理多域表结构 | 先冻结多域合并语义再实施 A-03.1 | 保持 `BLOCKED` |
| **`D-A031-04`（缺陷确认）** | F-01 冻结契约缺陷强制整改（`ReadAuthorization` 403/404 顺序） | **确认纳入 A-03.1 必改缺陷清单**（非可选业务设计）：`readsBody=true` 且正文不可见优先返 `404`，补齐 `P04-A13`/`A42`/`A43` 回归 | 无合法备选（维持现状违背冻结契约） | 阻断 A-03.1 验收 |
| **`D-A031-05`** | `oa_knowledge_lab_a031` 隔离库 DDL 与 5 账号最小授权 | 批准第七章精确清单：由受控一次性委派窗口在 `MySQL84Lab` 执行 `CREATE DATABASE oa_knowledge_lab_a031`、仅跑 9 份冻结迁移（零新 DDL）、创建 5 个分离账号（`oa_a031_migrator`、`oa_a031_readonly` [仅 14 表 `SELECT`]、`oa_a031_fixture_writer` [精确分表 DML，不可变表禁 `UPDATE`]、`oa_a031_observer`、`oa_a031_diagnostic`）、100% 合成数据及测试后清理与撤权锁定 | 暂不批准新库与账号 | 零数据库连接，实库验证保持 `BLOCKED` |
| **`D-A031-06`** | M1 联合回归非破坏性集成方向 | 批准第八章方向（待 PR #15 A-04 与 A-03.1 均验收后再另行触发执行）：新建 `integration/p02a-m1-joint-regression` 无损合并并完成真实联合回归，保护 `main` 及 PR #13/#14/#15 | 暂不预批，待 PR #15 全验收后再议 | 不创建分支、不执行合并 |

---

## 十、残余风险与未决事项

1. **`NOT VERIFIED (LIVE)`**：本机 `MySQL84Lab` 实时运行状态、当前 `SHOW GRANTS` 及真实 InnoDB 锁图均未现场执行，待 `D-A031-05` 批准后由 Codex 在实库验证中取证。
2. **`NOT VERIFIED (JAVA/PYTHON)`**：`a031-policy-acl-golden-vectors.json` 当前由 `Node.js v24.15.0` 计算，Java 17 与 Python 3 独立三语言字节级复核须在 A-03.1 实施阶段补齐。
3. **`UNKNOWN`**：Codex 并行推进中的 A-04 数值与 JCS 核心整改未推送本地变更。
4. **继续关闭的未决项**：`WP04-D01A`～`D08`、正式服务端认证、A-03.2 权威写路径、Wiki 多来源空交集专用码与 `final_access_scope_snapshot_jcs`、Release/InputReference、API-10、模型与 Gold/Vault。
