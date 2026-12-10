# OA Knowledge Lab｜A-03.1 剩余契约与隔离实库准备专项研究报告

`[Antigravity Pro / 专项研究]` `[P02a / A-03.1 剩余契约与隔离实库准备]` `[审查与研究对象 PR #15 SHA 15b827d56a029fc00ef97e10d92f964b8d617662]`

> **性质与边界声明（强制）**
> 1. 本报告仅为**专项研究、技术设计候选与既有授权核对**，**不是**正式已批准契约，不构成对任何 Schema、角色权限、数据库操作或 PR 合并的批准。
> 2. 本轮**零生产代码修改、零数据库连接、零 DDL/DML、零账号/授权变更、零 Git 合并或分支写操作**；未修改任何冻结文件、历史迁移、正式 OA 或 Codex 正在实施的 A-04 数值与 JCS 核心代码。
> 3. 所有涉及本机 MySQL 实时瞬时状态的项均标明 `NOT VERIFIED (LIVE)`，仅引用仓库固定 SHA 归档证据；无法核实项明确标注 `UNKNOWN` 或 `NOT VERIFIED`。
> 4. 本报告移交 **ChatGPT（03）** 独立审查，并供 **项目负责人** 集中裁定；未经负责人明确批准，不得启动任何正式实施或数据库准备。

---

## 0. 接手核验与事实基线

| 核验项 | 核实结果 | 依据（固定 SHA / 文件路径） |
|---|---|---|
| 仓库 URL | `https://github.com/zoujunh/OA-Knowledge-Lab.git`（私有） | `git remote -v` |
| PR #15 固定交付 SHA | `15b827d56a029fc00ef97e10d92f964b8d617662`（远端 `origin/p02/a03-1-a04-foundations-20261210`） | `git show --stat 15b827d`；含源码提交 `abec454626b35140545222f0534991e6b9e88ddc` |
| PR #15 共同基线 | `bd6d1e5349d7a6d4084e4c2a31a61fc159ee3181`（A-02.1 已验收管理基线） | `docs/DECISIONS.md` L-034、`docs/deliveries/P02A_A04_A031_INTEGRATION_ACCEPTANCE.md` |
| PR #13（A-02.2，L-034 已验收） | `1c2c018ba608cf16b11b6a662be9957466648656`（`origin/p02/a02-2-shared-transaction-runtime`，Draft/Open，未合并） | `docs/DECISIONS.md` L-034、`docs/handover/CHATGPT_03_HANDOVER_2026-12-10_L034.md` |
| PR #14（C-01，L-031 已验收） | 验收基线 `b737186a156695448ea5a66372fcac67a62aea1d`；远端分支 head `c032405c2256405d02344f6eb6a9d56340816772`（Draft/Open，未合并） | `docs/handover/CHATGPT_03_HANDOVER_2026-12-10_L034.md` §2 |
| P01-02 V0.2.7 冻结契约 | `docs/p01-02-contract-v09` @ `0bc14643f50d946971715ecdc9349a59d7d65605` | `docs/DECISIONS.md` L-009、`docs/design/P01-04_EFFECTIVE_SPEC_BASELINE.md` |
| WP-02～WP-08 有效规格 | WP-02 V0.2 R1 (`bfa8df92...`)、WP-03 V0.3 (`f42f5145...`)、WP-04 V0.2-R1 (`bbafcf5e...`)、WP-05 V0.2 R3 (`73684ebb...`)、WP-06 V0.4 (`3a050117...`)、WP-07 V0.3-R2 (`d54794c9...`)、WP-08 V0.2 (`9b32ef5c...`) | `docs/design/P01-04_EFFECTIVE_SPEC_BASELINE.md` §2 |
| 关键决策依据 | L-007、L-008、L-009、L-012～L-018、L-021、L-022、L-025、L-026、L-027、L-032、L-033（D01～D06 + 8 项审查修订）、L-034 | `docs/DECISIONS.md`（于 `15b827d` 树中核验） |
| A-03.1 当前交付状态 | **BLOCKED**：已有只读 Guard 协调框架与错误码映射，但完整物理权威加载、Policy/ACL 正式解码及真实 MySQL 并发/权限验证均未完成 | `docs/deliveries/P02A_A031_FINAL_DELIVERY.md`、`docs/deliveries/P02A_A04_A031_INTEGRATION_ACCEPTANCE.md` |

---

## 一、冻结约束与待决语义对账表

严格区分**已冻结/已批准通用权限语义**（不可更改）与**未冻结/待决业务及序列化语义**（不得擅自发明或提前关闭）。

### 1.1 已冻结通用权限语义（不可变更）

| 维度 | 已冻结语义 | 权威依据 |
|---|---|---|
| 权威来源唯一性 | 不存在独立可变 `CapabilityGrant` 权威表；`CapabilityDecision` 是派生只读判定，唯一权威输入为 `AccessScopeBinding` / `PolicyBinding`、`PolicyVersion` / `PolicyDefinition`、`ExperimentPrincipal` / `PrincipalMappingDomain` / `PrincipalMembership` | P01-02 V0.2.7 `P01_LOGICAL_DATA_MODEL_V0.2.7_PATCH.md` L200、WP-03 §2.3(8)、WP-04 §7.1 |
| 维度组合求值 | 同一 `ROLE` 维度多值 **OR**；同一 `DEPARTMENT` 维度多值 **OR**；`ROLE` 与 `DEPARTMENT` 跨维度 **AND**；仅显式 `mode = UNRESTRICTED` 不限制该维度；空 allow-set `[]` 为 **DENY**；未配置/`null`/过期/无法解析一律 **DENY** | L-007 D-03、WP-03 §2.3(9)、WP-04 §4.1–§4.2、`DB-00` `ck_8_1`/`ck_8_2` |
| 元数据与正文分离 | `metadata_visibility` 与 `body_visibility` 独立枚举（`ALLOW`/`DENY`）；元数据可见不推导正文可见；`admin` 不因管理身份自动获得 `lab:document:read-content` | L-007 D-02、WP-03 §2.3(4)–(5)、WP-04 §4.3、`DB-00` `ck_8_3`/`ck_8_4` |
| 判定顺序与冻结错误码 | 1. 无有效服务端 Principal → `401 PRINCIPAL_REQUIRED`<br>2. 对象不存在或在**该操作所需可见层**不可见 → `404 NOT_FOUND_OR_NOT_VISIBLE`（防止通过 403 枚举隐匿对象）<br>3. 对象可见但缺 operation capability → `403 ACCESS_DENIED`（仅 API-19 自审用 `403 REVIEWER_NOT_INDEPENDENT`）<br>4. 权威存储/策略依赖不可用或闭包不可验证 → `503 DEPENDENCY_UNAVAILABLE` | P01-02 V0.2.7 §10.1、WP-03 §2.3(6) & §2.7、WP-04 §5.1.2、L-033 `A031-R03` |
| 客户端不可伪造 | Principal 仅由服务端认证上下文解析；客户端 Body / Header / Query 不得覆盖 `principal`、`role`、`department`、`tenant`、`access_scope` | WP-03 §2.3(1)–(2)、WP-04 §3.3 |
| 锁序与 Guard 串行化 | 全局三元键 `(lock_layer_rank, entity_type_rank, stable_id_utf8_bytes)`（UTF-8 无符号字节序升序，复合 ID 长度前缀）；读取权限取得 `PolicyGuard(10,0)` → `PrincipalMappingGuard(20,0)` 共享保护，变更取得排他保护；同事务 current-read；闭包扩大/缩小或版本漂移整体回滚并有界重发现 | P01-02 V0.2.7 §3 (`P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md` L235–243)、WP-03 §2.6、WP-04 §7.3、L-033 `A031-R02` |
| 响应/内容输出前重授权 | 初次鉴权与最终交付受限内容分离时，交付前必须在 Guard 共享保护下重新执行 current-read 复核；禁止复用旧快照或跨外部 IO 持库锁 | WP-03 §2.9、`AuthorizedRawReader.java`、L-033 `A031-R02` |
| Operation Capability 名称清单 | API-01～API-21 对应的 21 个 operation capability 标识与附加正文读取要求已冻结（仅定义操作名，**不授予任何角色**） | P01-02 V0.2.7 §10.2、WP-03 §2.4 |
| JCS 与字节身份规则 | RFC 8785 JCS（UTF-16 key 排序、ECMAScript 数字序列化、无 BOM UTF-8、无 NFC/NFD）；SHA-256 小写 64 位 hex；先严格预验证再规范化，拒绝重复键/未配对代理项/非字符/超安全整数 `2^53-1` | WP-05 §7.1–§7.4、L-033 D01–D03 |

### 1.2 未冻结 / 待决语义（必须保持关闭，严禁提前发明）

| 编号 / 项 | 未冻结内容 | 当前物理/契约缺口依据 | 未决前默认安全状态 |
|---|---|---|---|
| **U-01｜`PolicyDefinition` JSON Schema** | `policy_definition.schema_version` 常量与 `definition_jcs_bytes` 闭合 JSON 结构 | `DB-00__stable_roots.sql` L118–128 无 `schema_version` CHECK 常量；WP-02 §7.2 仅冻结 5 类 Manifest，未冻结 `PolicyDefinition` | **未冻结**；生产 Policy 装配保持关闭（见本报告第二章候选） |
| **U-02｜`ACL Snapshot` JSON Schema** | `acl_version.acl_snapshot_jcs_bytes` 闭合 JSON 结构及内部版本号 | `DB-00__stable_roots.sql` L76–94 无 `schema_version` 列；P01-02/WP-02 未定义其闭合字段集 | **未冻结**；生产 ACL 解码保持关闭（见本报告第二章候选） |
| **U-03｜`WP04-D01A`～`D08`** | 正式角色（`admin`/`manager`/`hr`/`employee`/`evaluator`）与 21 个 API capability 的具体授予关系、部门边界、API-14 白名单扩展、`admin` 与业务角色共存规则 | `docs/DECISIONS.md` L-013、WP-04 §9（L477–593）、L-033 D04–D05 | **全部 PENDING**；不授予任何正式角色，不引入 D08 方案 C 全局 `DENY-override` |
| **U-04｜正式服务端认证机制** | 生产 HTTP 请求中 `serverPrincipalId` 的正式认证与会话解析实现 | `docs/design/P02A_A031_A04_APPROVAL_MATRIX.md` §2(7)、L-033 D04 | **未批准**；仅允许受控内部调用方或隔离测试夹具传入可信 `Principal` |
| **U-05｜单文档多映射域依赖语义** | `principal_mapping_dependency` PK 为 `(principal_mapping_domain_key, logical_document_id)`，物理上允许 1 篇文档关联 0、1 或 N 个映射域；`logical_document` 本身无 `principal_mapping_domain_key` 外键列 | `DB-00__stable_roots.sql` L14–30 & L191–202；`ReadAuthorization.Snapshot` 当前仅支持单一 `mappingGuard` / `domainMembership` | **待契约明确**；A-03.1 候选默认要求单文档恰有 1 个有效映射域依赖（0 个或 >1 个时 fail-closed 返 `503`，除非负责人批准多域求值规则） |
| **U-06｜Wiki 空交集码与无损快照** | API-04/API-07 全来源授权交集为空或映射闭包不完整时的专用 HTTP/业务码；`final_access_scope_snapshot_jcs` 无损表达 | WP-04 §4.4（L154–157）、L-013 保留条件 2–3 | `NEEDS_CONTRACT_CLARIFICATION`；相关路径保持关闭 |
| **U-07｜A-03.2 权威写路径与业务入口** | Policy/ACL/PrincipalMapping 写入及同事务失效、API-01～API-21 受阻业务入口 | WP-07 §8.1、L-033 D04、L-034 | 保持关闭，不提前实施 |

---

## 二、PolicyDefinition 与 ACL Snapshot 闭合 JSON Schema 候选

> **状态：`CANDIDATE ONLY`（供 ChatGPT 03 独立审查及负责人冻结裁定；不改变既有 `DB-00__stable_roots.sql` 物理表结构，零新增 DDL）。**

### 2.1 共同底层序列化、校验与拒绝规则（继承 WP-05 §7.4 & L-033）

对 `policy_definition.definition_jcs_bytes` 与 `acl_version.acl_snapshot_jcs_bytes` 均强制执行以下六步**不可跳过**流水线：

1. **原始字节预算与独占快照**：从 JDBC `ResultSet.getBytes(...)` 立即取得独立 `byte[]` 副本；拒绝 `null`、空字节数组、超 8 MiB（L-033 D02 候选预算）或 UTF-8 BOM (`EF BB BF`)。
2. **先算原始字节 SHA-256（防未验先解）**：在解析 JSON 之前计算 `ContentSha256.digest(rawBytes)`（小写 64 位 hex），必须与表列 `policy_hash`（或 `acl_hash`）精确匹配；不匹配立即拒绝，返回 `AUTHORITY_UNAVAILABLE` (`503 DEPENDENCY_UNAVAILABLE`)。
3. **严格预验证（复用 A-04 `StrictJsonPrevalidator`）**：严格 UTF-8、单根 JSON 对象、拒绝注释/尾逗号/前导零、深度 ≤ 64、数字词法 ≤ 128 ASCII 字节、单字符串 ≤ 1,048,576 Unicode scalar、拒绝未配对代理项与非字符、拒绝任何层级的重复键（含 Unicode 转义等价与首值为 `null`）。
4. **白名单 Profile 闭合校验**：仅接受显式白名单 `schema_version`；**禁止额外字段、禁止缺失必填字段、禁止非预期 `null`、禁止类型隐式转换**；整数字段按十进制原始词法严格校验为 `1..9007199254740991`（正安全整数）。
5. **JCS 规范字节逐字节重比（`A031-R04` 强制要求）**：对通过校验的不可变树执行 RFC 8785 JCS 规范化输出 `canonicalBytes`，**强制校验 `Arrays.equals(rawBytes, canonicalBytes)`**。若库内持久化字节不是严格规范的 JCS（例如含多余空白、键未按 UTF-16 排序、非规范转义），即便语义等价也立即 fail-closed 拒绝（防止字节级指纹与语义脱节）。
6. **完整复合身份与关系表交叉对账**：JSON 内部携带的每一个身份、版本、哈希和规则字段必须与当前事务内 `FOR SHARE` 读出的权威关系表列 **100% 精确相等**；任一字段不符即返回 `AUTHORITY_UNAVAILABLE` (`503`)。

---

### 2.2 候选 A：`PolicyDefinition` 闭合 Schema（`policy-definition-jcs-v1`）

**物理承载**：`policy_definition` 表（`DB-00` L118–128），列 `policy_domain_key`、`policy_version`、`schema_version`、`definition_jcs_bytes`、`policy_hash`。

**设计原则**：
- 职责边界：`PolicyDefinition` 仅表达该 `policy_domain_key` 在该 `policy_version` 下的 **Operation Capability 规则集**；资源级 `access_scope` / `access_scope_member` 由 `access_scope` 关系表与 `acl_version.acl_snapshot_jcs_bytes` 承载，不在 `PolicyDefinition` 中双写副本，避免跨文档变更引发策略哈希级联震荡与双真源分裂。
- 数组化结构：采用确定性排序数组 `operations`（对齐五类冻结 Manifest 风格），使排序键、唯一性与 `StrictJsonPrevalidator` 校验规则高度统一。

#### 闭合字段定义表

| 路径 | 类型 | 必填 / 可空 | 约束、排序与权威对账规则 |
|---|---|---|---|
| `$.schema_version` | `string` (ASCII) | 必填 / 不可 `null` | 固定常量 `"policy-definition-jcs-v1"`；必须精确等于 `policy_definition.schema_version` |
| `$.policy_domain_key` | `string` (UTF-8, 1..128 字符) | 必填 / 不可 `null` | 必须精确等于 `policy_definition.policy_domain_key`、`policy_version.policy_domain_key`、`policy_guard.policy_domain_key` |
| `$.policy_version` | `integer` | 必填 / 不可 `null` | 正安全整数 `1..9007199254740991`；必须精确等于 `policy_definition.policy_version`、`policy_version.policy_version`、`policy_guard.policy_version` |
| `$.operations` | `array<object>` | 必填 / 不可 `null` | 按 `capability` **UTF-8 无符号字节序严格升序**；禁止重复 `capability`；允许空数组 `[]`（表示本策略域默认拒绝所有操作） |
| `$.operations[*].capability` | `string` (ASCII, 1..128) | 必填 / 不可 `null` | 生产模式仅白名单允许 WP-03 §2.4 的 21 个冻结 capability（`lab:document:import` 等）；A-03.1 隔离合成测试模式仅允许显式测试白名单前缀（如 `fixture:op:*`），严禁将测试白名单混入生产配置；未知或未批准 capability 一律拒绝 |
| `$.operations[*].role_mode` | `string` (ASCII) | 必填 / 不可 `null` | 严格枚举 `"ALLOW_SET"` 或 `"UNRESTRICTED"` |
| `$.operations[*].role_allow_set` | `array<string>` | 必填 / 不可 `null` | 成员为非空 UTF-8 字符串（1..128 字符），按 **UTF-8 无符号字节序严格升序、无重复**；当 `role_mode == "UNRESTRICTED"` 时**必须为 `[]`**（非空即拒绝，防止语义冲突）；当 `role_mode == "ALLOW_SET"` 时允许 `[]`（语义为恒 `DENY`） |
| `$.operations[*].department_mode` | `string` (ASCII) | 必填 / 不可 `null` | 严格枚举 `"ALLOW_SET"` 或 `"UNRESTRICTED"` |
| `$.operations[*].department_allow_set` | `array<string>` | 必填 / 不可 `null` | 同 `role_allow_set`：UTF-8 无符号字节序严格升序、无重复；`department_mode == "UNRESTRICTED"` 时必须为 `[]`；`ALLOW_SET` 时允许 `[]`（恒 `DENY`） |

#### 候选规范 JSON 示例（隔离合成夹具，非正式角色）

```json
{"operations":[{"capability":"fixture:op:read-body","department_allow_set":["dept-fixture-a"],"department_mode":"ALLOW_SET","role_allow_set":["role-fixture-reader"],"role_mode":"ALLOW_SET"}],"policy_domain_key":"policy-fixture-1","policy_version":1,"schema_version":"policy-definition-jcs-v1"}
```

*(注：对象键按 RFC 8785 UTF-16 code unit 序排列；`policy_hash` 不内嵌在 `definition_jcs_bytes` 内部，避免自引用循环，由 `SHA-256(definition_jcs_bytes)` 外部锚定于 `policy_definition.policy_hash` / `policy_version.policy_hash` / `policy_guard.policy_hash`。)*

#### 备选方案对照（供审查权衡）
- **方案 A（推荐）**：`operations` 为按 `capability` 排序的闭合数组（如上），与五类冻结 Manifest 风格一致，拒绝重复排序键路径清晰。
- **方案 B（备选）**：`operations` 为以 `capability` 为 key 的 JSON 对象（利用 JCS 原生 key 排序与 `StrictJsonPrevalidator` 重复键检测）。缺点是 JSON 对象动态键在白名单静态 Schema 校验中不如固定字段数组严格直观。

---

### 2.3 候选 B：`ACL Snapshot` 闭合 Schema（`acl-snapshot-jcs-v1`）

**物理承载**：`acl_version` 表（`DB-00` L76–94），列 `acl_version_id`、`logical_document_id`、`access_scope_id`、`policy_domain_key`、`acl_version`、`acl_hash`、`acl_snapshot_jcs_bytes`、`policy_version`、`policy_hash`、`created_at`。

**设计原则**：
- 因为 `acl_version` 物理表没有独立的 `schema_version` 列（零 DDL 约束下不可加列），因此在 `acl_snapshot_jcs_bytes` 根对象内部强制携带 `schema_version: "acl-snapshot-jcs-v1"`。
- 完整固化 `acl_version.uk_2` 复合身份（不含 `acl_hash` 自身，避免自哈希循环）以及 `access_scope` + `access_scope_member` 的不可变规则投影，使 A-03.1 只读加载能够完成**“关系表 ↔ JCS 字节快照”双向零差异校验**。

#### 闭合字段定义表

| 路径 | 类型 | 必填 / 可空 | 约束、排序与权威对账规则 |
|---|---|---|---|
| `$.schema_version` | `string` (ASCII) | 必填 / 不可 `null` | 固定常量 `"acl-snapshot-jcs-v1"` |
| `$.acl_version_id` | `string` (UTF-8, 1..128) | 必填 / 不可 `null` | 必须精确等于 `acl_version.acl_version_id` 与 `policy_binding.acl_version_id` |
| `$.logical_document_id` | `string` (UTF-8, 1..128) | 必填 / 不可 `null` | 必须精确等于 `logical_document.logical_document_id`、`access_scope_binding.logical_document_id`、`acl_version.logical_document_id`、`policy_binding.logical_document_id` |
| `$.access_scope_id` | `string` (UTF-8, 1..128) | 必填 / 不可 `null` | 必须精确等于 `access_scope.access_scope_id`、`access_scope_binding.access_scope_id`、`acl_version.access_scope_id`、`policy_binding.access_scope_id` |
| `$.policy_domain_key` | `string` (UTF-8, 1..128) | 必填 / 不可 `null` | 必须精确等于 `policy_guard`、`access_scope`、`access_scope_binding`、`acl_version`、`policy_binding` 五表对应列 |
| `$.acl_version` | `integer` | 必填 / 不可 `null` | 正安全整数 `1..9007199254740991`；必须精确等于 `acl_version.acl_version` |
| `$.policy_version` | `integer` | 必填 / 不可 `null` | 正安全整数 `1..9007199254740991`；必须精确等于 `acl_version.policy_version`、`policy_binding.policy_version`、`access_scope.policy_version`、`policy_guard.policy_version` |
| `$.policy_hash` | `string` (ASCII, 64 hex) | 必填 / 不可 `null` | 小写 64 位 hex；必须精确等于 `acl_version.policy_hash`、`policy_binding.policy_hash`、`policy_guard.policy_hash` |
| `$.metadata_visibility` | `string` (ASCII) | 必填 / 不可 `null` | 枚举 `"ALLOW"` 或 `"DENY"`；必须精确等于 `access_scope.metadata_visibility` |
| `$.body_visibility` | `string` (ASCII) | 必填 / 不可 `null` | 枚举 `"ALLOW"` 或 `"DENY"`；必须精确等于 `access_scope.body_visibility` |
| `$.role_mode` | `string` (ASCII) | 必填 / 不可 `null` | 枚举 `"ALLOW_SET"` 或 `"UNRESTRICTED"`；必须精确等于 `access_scope.role_mode` |
| `$.role_allow_set` | `array<string>` | 必填 / 不可 `null` | UTF-8 无符号字节序严格升序、无重复；`role_mode == "UNRESTRICTED"` 时必须为 `[]`；必须与 `access_scope_member(dimension='ROLE')` 精确集合相等 |
| `$.department_mode` | `string` (ASCII) | 必填 / 不可 `null` | 枚举 `"ALLOW_SET"` 或 `"UNRESTRICTED"`；必须精确等于 `access_scope.department_mode` |
| `$.department_allow_set` | `array<string>` | 必填 / 不可 `null` | UTF-8 无符号字节序严格升序、无重复；`department_mode == "UNRESTRICTED"` 时必须为 `[]`；必须与 `access_scope_member(dimension='DEPARTMENT')` 精确集合相等 |

> **关键对账不变量**：
> - `access_scope.policy_version` 与 `policy_guard.policy_version`：当策略域升级到新版本 `policy_version` 时，若文档的 `policy_binding` / `acl_version` / `access_scope` 仍指向旧 `policy_version` 或旧 `policy_hash`，**必须直接 fail-closed 拒绝（`503 DEPENDENCY_UNAVAILABLE`）**，绝不把旧策略版本下的 ACL 当作有效授权！
> - `access_scope` 的 `role_mode = 'UNRESTRICTED'` 若同时在 `access_scope_member` 中残留 `dimension='ROLE'` 的行，必须拒绝（防止表数据与快照语义矛盾）。
> - 本候选针对单文档 `acl_version`；**不触及** WP-04 待澄清的 Wiki 多来源 `final_access_scope_snapshot_jcs`（继续保持 `NEEDS_CONTRACT_CLARIFICATION`）。

### 2.4 拒绝规则汇总（Fail-Closed 分类矩阵）

| 故障/篡改情形 | 判定结果 | WP-03 HTTP / 错误码 | 零副作用要求 |
|---|---|---|---|
| 服务端 `Principal` 为空、未知或 `experiment_principal.enabled != 1` | `PRINCIPAL_REQUIRED` | `401 PRINCIPAL_REQUIRED` | 不加载资源、不泄露文档存在性 |
| `logical_document` 不存在（且所有前置校验合法） | `NOT_VISIBLE` | `404 NOT_FOUND_OR_NOT_VISIBLE` | 不泄露原因差异 |
| `metadata_visibility='DENY'` 或主体不匹配 `metadata` 规则 | `NOT_VISIBLE` | `404 NOT_FOUND_OR_NOT_VISIBLE` | 不可进入 operation 判定 |
| `readsBody=true` 且（`body_visibility='DENY'` 或主体不匹配 `body` 规则） | **`NOT_VISIBLE`**（见第四章源码纠偏） | **`404 NOT_FOUND_OR_NOT_VISIBLE`** | 严禁返回 403 暴露正文存在边界 |
| 目标在所需可见层可见，但 `operation` 未在 `PolicyDefinition.operations` 中定义、或主体不匹配其规则、或为未批准 capability | `DENIED` | `403 ACCESS_DENIED` | 不泄露策略规则细节 |
| `definition_jcs_bytes`/`acl_snapshot_jcs_bytes` 的 SHA-256 不匹配、非规范 JCS、重复键/非法 JSON/未知 `schema_version`、额外字段、数组未排序或重复成员、关系表与 JSON 漂移、Guard 与 Domain/Version/Definition/Dependency/Binding 版本或哈希不匹配、存在 0 条或多条 `active` `policy_binding`/`access_scope_binding`、跨域错绑、`principal_mapping_dependency` 缺失或冲突、锁重试超限、数据库连接/身份核验失败 | `AUTHORITY_UNAVAILABLE` | `503 DEPENDENCY_UNAVAILABLE` | 立即回滚只读事务，禁止降级放行 |

---

## 三、完整权威只读加载闭包与事务内 Current-Read 设计

对照 `backend/db/migrations/DB-00__stable_roots.sql` 与 `FK-01__acyclic.sql`，完整文档级只读加载闭包涵盖 **1 张适用父根（`logical_document`）+ 13 张权限表 = 14 张物理表**（回应 `A031-R01`）。

### 3.1 14 张物理表闭包、外键锚点与锁层映射

| 顺序 | 物理表 | `LockPlan` 锁层 `(layer, rank)` | 核心 PK / UK 与 FK 权威锚点（`DB-00` / `FK-01`） | 事务内读模式与校验要点 |
|---:|---|---|---|---|
| 1 | `policy_guard` | `(10, 0)` | PK(`policy_domain_key`)；`fk_12_1` → `policy_definition(domain, ver, hash)` | `FOR SHARE`（按 `policy_domain_key` UTF-8 无符号字节序）；锚定当前 `(policy_version, policy_hash)` |
| 2 | `principal_mapping_guard` | `(20, 0)` | PK(`principal_mapping_domain_key`)；`fk_16_1` → `principal_mapping_domain(domain)` | `FOR SHARE`（按 `principal_mapping_domain_key` UTF-8 无符号字节序）；锚定当前 `(mapping_version, mapping_hash)` |
| 3 | `logical_document`（适用父根） | `(30, 0)` | PK(`logical_document_id`)；`ck_2_1`: `guard_identity = logical_document_id` | `FOR SHARE`；核验文档存在性及 `guard_identity == logical_document_id` |
| 4 | `access_scope_binding` | `(60, 10)` | PK(`binding_id`)；UK1(`binding_id, doc, domain, scope`)；`fk_10_1`→doc、`fk_10_2`→scope | `FOR SHARE`（`WHERE logical_document_id = ? AND status = 'active'`）；核验恰有 1 条 active 绑定，且与 `policy_binding` 一致 |
| 5 | `acl_version` | `(60, 20)` | PK(`acl_version_id`)；UK2(`acl_id, doc, domain, scope, pol_ver, pol_hash, acl_hash`)；`fk_11_1/2/3` | `FOR SHARE`（按 `acl_version_id`）；读取 `acl_snapshot_jcs_bytes` 并校验 SHA-256、JCS、复合身份 |
| 6 | `policy_version` | `(60, 30)` | PK(`policy_domain_key, policy_version`)；UK1(`domain, ver, hash`)；`fk_13_1`→principal | `FOR SHARE`；核验 `(policy_domain_key, policy_version, policy_hash)` 与 `policy_guard` 一致 |
| 7 | `policy_definition` | `(60, 40)` | PK(`policy_domain_key, policy_version`)；UK1(`domain, ver, hash`)；`fk_14_1`→policy_version | `FOR SHARE`；读取 `schema_version`、`definition_jcs_bytes`，校验 SHA-256、JCS 与复合身份 |
| 8 | `policy_binding` | 附属 `(60, 10)` 保护 | PK(`binding_id`)；`fk_15_1`→`access_scope_binding`、`fk_15_2`→`acl_version` | `FOR SHARE`（`WHERE logical_document_id = ? AND status = 'active'`）；核验恰有 1 条 active 绑定，且 `access_binding_id`、`acl_version_id`、`policy_domain_key`、`access_scope_id`、`policy_version`、`policy_hash`、`acl_hash` 全链匹配 |
| 9 | `access_scope` | 附属 `(60, 10)` 保护 | PK(`access_scope_id`)；UK1(`policy_domain_key, access_scope_id`)；`fk_8_1`→`policy_version` | `FOR SHARE`；核验 `policy_domain_key`、`policy_version`、`role_mode`、`department_mode`、`metadata_visibility`、`body_visibility` 与 ACL 快照全等 |
| 10 | `access_scope_member` | 附属 `(60, 10)` 保护 | PK(`access_scope_id, dimension, member_key`)；`fk_9_1`→`access_scope` | `FOR SHARE`；读取 `ROLE`/`DEPARTMENT` 成员集合，与 ACL 快照精确集合对账 |
| 11 | `principal_mapping_domain` | 附属 `(20, 0)` 保护 | PK(`principal_mapping_domain_key`)；UK1(`domain, ver, hash`) | `FOR SHARE`；核验 `(mapping_version, mapping_hash)` 与 `principal_mapping_guard` 精确相等 |
| 12 | `experiment_principal` | 附属 `(20, 0)` 保护 | PK(`principal_id`)；UK1(`principal_key`)；`ck_18_1`: `enabled IN (0,1)` | `FOR SHARE`；核验主体存在且 `enabled = 1` |
| 13 | `principal_membership` | 附属 `(20, 0)` 保护 | PK(`principal_id, domain_key, dimension, member_key`)；`fk_19_1/2` | `FOR SHARE`（`WHERE principal_id = ? AND domain_key = ?`）；加载主体在该映射域下的 `ROLE` 与 `DEPARTMENT` 集合 |
| 14 | `principal_mapping_dependency` | `(90, 50)` | PK(`principal_mapping_domain_key, logical_document_id`)；`fk_20_1/2` | `FOR SHARE`（`WHERE logical_document_id = ?`）；核验完整映射域集合未漂移，且每条 `(mapping_version, mapping_hash)` 与 `principal_mapping_guard`/`principal_mapping_domain` 精确相等 |

### 3.2 消除 InnoDB `REPEATABLE READ` 快照污染的两阶段只读事务协议

> **核心风险**：MySQL 8.4 默认且本 Lab 会话契约强制为 `REPEATABLE-READ`。如果**在同一个事务内**先执行普通 `SELECT` 做 discovery，InnoDB 会在首条普通 `SELECT` 时创建 Read View；即使随后执行 `SELECT ... FOR SHARE` 等待并发撤销事务提交，后续若有任何普通 `SELECT` 仍会读取旧 Read View！

**推荐两阶段严格 current-read 协议（在 `MAX_ATTEMPTS = 3` 有界循环内执行）**：

1. **阶段 0：独立无锁探索（Tentative Discovery）**
   - 在已通过 `LabVerifiedConnections.open()` 核验的只读连接上开启短探索事务（`setReadOnly(true); setAutoCommit(false)`），读取：
     - `experiment_principal(principal_id)`（若不存在或 `enabled = 0`，直接 `rollback()` 返 `PRINCIPAL_REQUIRED`）；
     - `logical_document(logical_document_id)`（若不存在，直接 `rollback()` 返 `NOT_VISIBLE`）；
     - `policy_binding(logical_document_id, status='active')` 与 `access_scope_binding(logical_document_id, status='active')` 的 `policy_domain_key` 集合；
     - `principal_mapping_dependency(logical_document_id)` 的 `principal_mapping_domain_key` 集合；
     - 对应 `policy_guard` 与 `principal_mapping_guard` 的计划 `(version, hash)`。
   - **立即执行 `connection.rollback()` 结束探索事务**，彻底丢弃探索阶段产生的 InnoDB Read View！
   - 若发现 0 条或多条 active binding、或 0 条映射依赖（或 >1 条，按 U-05 严格门禁），在锁定前即可记录候选异常，但仍建议进入阶段 1 的 `FOR SHARE` 确认（防止恰好落入写事务中间窗口——在严格事务下不会看到未提交态，但二次锁定确认更稳健）。

2. **阶段 1：严格全序共享锁与全量 `FOR SHARE` Current-Read**
   - 在同一条已核验连接（已 `rollback()` 清空 Read View）或新开已核验只读连接上开始权威读事务（`setReadOnly(true); setAutoCommit(false)`）。
   - **铁律**：本事务内**所有 14 张表的 `SELECT` 一律附带 `FOR SHARE`**（在 MySQL 8.4 中 `SELECT ... FOR SHARE` 属于 Locking Read / Current Read，只需 `SELECT` 权限，绕过 MVCC 旧 Read View，始终读取最新已提交版本并与排他写锁 `FOR UPDATE` 严格串行化）。
   - 严格按 `LockPlan` 顺序取锁并读取：
     1. `policy_guard`（按 `policy_domain_key` UTF-8 无符号字节序升序 `FOR SHARE`）
     2. `principal_mapping_guard`（按 `principal_mapping_domain_key` UTF-8 无符号字节序升序 `FOR SHARE`）
     3. `logical_document`（`FOR SHARE`；再次确认存在性及 `guard_identity = logical_document_id`）
     4. `access_scope_binding`（`WHERE logical_document_id = ? AND status = 'active' ORDER BY binding_id FOR SHARE`）与 `policy_binding`（`WHERE logical_document_id = ? AND status = 'active' ORDER BY binding_id FOR SHARE`）
     5. `acl_version` → `policy_version` → `policy_definition` → `access_scope` → `access_scope_member`（全部 `FOR SHARE`）
     6. `principal_mapping_domain` → `experiment_principal` → `principal_membership`（全部 `FOR SHARE`）
     7. `principal_mapping_dependency`（`WHERE logical_document_id = ? ORDER BY principal_mapping_domain_key FOR SHARE`）

3. **阶段 2：锁后闭包一致性复核（防补锁、防漂移）**
   - 检查锁后 current-read 得到的：
     - `policy_guard` 域集合与 `(policy_version, policy_hash)` 是否与阶段 0 完全一致；
     - `principal_mapping_guard` 域集合与 `(mapping_version, mapping_hash)` 是否与阶段 0 完全一致；
     - `active` `policy_binding` / `access_scope_binding` 集合、`principal_mapping_dependency` 域集合是否与阶段 0 完全一致。
   - **若发生任何扩大、缩小、版本/哈希变更或出现未锁定的域**：立即 `connection.rollback()` 释放全部共享锁，进入下一次 `attempt` 重新探索；严禁在持锁后补锁新 Guard！若连续 `MAX_ATTEMPTS`（3 次）仍不稳定，fail-closed 返回 `AUTHORITY_UNAVAILABLE` (`503`)。

4. **阶段 3：内存解码、交叉对账、求值与释放锁**
   - 在事务结束（`rollback()`）前或读取全部不可变字节副本后执行 SHA-256 核验、严格 JCS 解码与关系表交叉对账，构造不可变 `ReadAuthorization.Snapshot` 与审计凭证 `CapabilityDecisionReceipt`，执行 `ReadAuthorization.evaluate(...)`，并在 `finally` 块始终 `connection.rollback()`（永不 `commit()`）。

---

## 四、`JdbcReadOnlyAuthority` 与 `ReadAuthorization` 实际源码核验及未来物理适配器范围

核验对象：PR #15 固定提交 `15b827d56a029fc00ef97e10d92f964b8d617662` 中的：
- `backend/src/main/java/com/oaknowledgelab/backend/readiness/ReadAuthorization.java`（102 行）
- `backend/src/main/java/com/oaknowledgelab/backend/readiness/JdbcReadOnlyAuthority.java`（139 行）
- `backend/src/main/java/com/oaknowledgelab/backend/readiness/AuthorizedRawReader.java`（83 行）
- `backend/src/test/java/com/oaknowledgelab/backend/readiness/{ReadinessTest.java,JdbcReadOnlyAuthorityTest.java}`

### 4.1 源码核验发现（含 1 项重要语义偏差）

| 编号 | 位置（固定 SHA `15b827d`） | 实际源码现状 | 对照冻结契约的缺口 / 偏差 |
|---|---|---|---|
| **F-01（重要语义偏差）** | `ReadAuthorization.java` L86–91；`ReadinessTest.java` L36 & L68 | 先查 `metadata`（不匹配返 `NOT_VISIBLE`），随后将 `operation` 校验与 `request.readsBody() && (snapshot.body() == null \|\| !snapshot.body().matches(membership))` 合并在同一个 `if` 中统一返回 **`Decision.DENIED` (403)** | **违背 WP-04 §5.1.2（L182–183）、WP-04 D07B、P04-A13/A42 与 WP-03 §2.3(6)**：当操作要求正文可见（`readsBody=true`）且主体仅元数据可见、正文不可见时，对象在该操作所需可见层不可见，必须**先于 operation capability 判定并返回 `Decision.NOT_VISIBLE` (`404 NOT_FOUND_OR_NOT_VISIBLE`)**，绝不能返 `403` 暴露对象存在与正文边界！ |
| **F-02（RR Read View 风险）** | `JdbcReadOnlyAuthority.java` L86–95 | 在同一个未提交事务（`setAutoCommit(false)`）中先调用 `authority.discover(connection, ...)`，再调用 `acquire(connection, ...)`，再调用 `authority.current(connection, ...)` | 若未来物理适配器在 `discover()` 中使用普通 `SELECT`，InnoDB 会建立旧 Read View；必须要求探索阶段独立结束事务（`rollback()`），且 `current()` 全部 SQL 均使用 `FOR SHARE` current-read |
| **F-03（缺失/禁用/不存在误归类 503）** | `JdbcReadOnlyAuthority.java` L90–91 & L96 | `planned == null` 或 `current.snapshot() == null` 一律直接返回 `Decision.AUTHORITY_UNAVAILABLE` (`503`) | 无法区分：`experiment_principal` 不存在/禁用（应返 `401 PRINCIPAL_REQUIRED`）、`logical_document` 不存在（应返 `404 NOT_VISIBLE`）与权威闭包破损/冲突（应返 `503`） |
| **F-04（仅锁 2 表，无物理实现）** | `JdbcReadOnlyAuthority.java` L20–27 & L64–69 | `acquire()` 仅对 `policy_guard` 与 `principal_mapping_guard` 执行 `FOR SHARE`；`AuthorityRows` 仅有 `JdbcReadOnlyAuthorityTest` 中的 Mockito mock，尚无真实物理 JDBC 实现类 | 缺少完整 14 表物理加载适配器、缺少 `PolicyAclSnapshotDecoder`、缺少 `acl_version` 与 `access_scope`/`access_scope_member` 交叉对账 |
| **F-05（单映射域硬编码 & 缺审计投影）** | `JdbcReadOnlyAuthority.java` L97–101；`ReadAuthorization.java` L54–60 | `Snapshot` 仅接收单一 `policyGuard` / `mappingGuard` / `domainMembership`；`evaluate()` 仅返回枚举 `Decision`，未返回 WP-04 §7.2 要求的只读 `CapabilityDecision` 绑定投影 | 需补充 `AuthorizationOutcome(Decision, CapabilityDecisionReceipt)`（包含 `policyDomainKey`/`policyVersion`/`policyHash`/`mappingDomainKey`/`mappingVersion`/`mappingHash`/`aclVersionId`/`aclHash`）供审计与响应前复核比对 |
| **F-06（缺少输出前两阶段重授权接口）** | `JdbcReadOnlyAuthority.java` L18 & `AuthorizedRawReader.java` L41–49 | `JdbcReadOnlyAuthority` 为 package-private，未暴露面向 `AuthorizedRawReader` 或下游读路径的受控二段复核入口 | 未来物理适配器需提供 `evaluateWithReceipt(...)` 及输出前重验 `revalidateBeforeOutput(Principal, document, capability, body, previousReceipt)`（确认最新 `Decision == ALLOW` 且权威版本锚点未撤销/失效） |

### 4.2 未来物理适配器所需实现范围（仅规划，待负责人批准后由 Codex 实施）

保持在 `com.oaknowledgelab.backend.readiness` 包内，不修改 `web/*` 与 PR #13 `persistence/*`：
1. **修正 `ReadAuthorization.evaluate`**（关闭 F-01）：当 `request.readsBody()` 为 `true` 时，在 `operation` 检查之前先验证 `snapshot.body() != null && snapshot.body().matches(membership)`，不通过返回 `Decision.NOT_VISIBLE` (`404`)；同步更新 `ReadinessTest` 断言。
2. **新增 `PolicyAclSnapshotDecoder`**：接入 A-04 `ContentSha256`、`StrictJsonPrevalidator`、`JcsCanonicalizer`，严格实现本报告第二章批准后的 `PolicyDefinition` 与 `ACL Snapshot` 白名单解码、原始字节 SHA-256 核验及重新规范化字节全等检查。
3. **新增 `JdbcAuthorityRows`（实现 `JdbcReadOnlyAuthority.AuthorityRows`）**：严格按本报告第三章 14 表清单与 `LockPlan` 锁序执行两阶段探索 + 全量 `FOR SHARE` current-read，区分 `401` / `404` / `503`，执行关系表与 JSON 快照双向对账，输出不可变 `Snapshot` 与 `CapabilityDecisionReceipt`。
4. **增强 `JdbcReadOnlyAuthority` 协调层**：
   - 将探索阶段与锁定 current-read 阶段拆分为独立事务边界（探索后显式 `rollback()` 释放 Read View）；
   - 支持捕获并返回结构化 `DiscoveryResult`（`PLANNED` / `PRINCIPAL_REQUIRED` / `NOT_VISIBLE` / `UNAVAILABLE`）；
   - 暴露 `revalidateBeforeOutput(...)` 衔接内容输出前重授权测试（如 `AuthorizedRawReader`）。

---

## 五、实库并发与权限测试方案（真实 MySQL 8.4 Lab）

所有以下测试均须在独立隔离的 MySQL 8.4 Lab schema（见第六章 `oa_knowledge_lab_a031`）上以真实双连接/多连接执行，**禁止用 Mockito 替代实库并发与权限验证**。每条测试连接必须经 `LabVerifiedConnections` 逐物理连接核验 `server_uuid`、TLS `VERIFY_IDENTITY`、`version`、`port`、`datadir`、`innodb_page_size`、`DATABASE()`、`CURRENT_USER()`、`sql_mode`、`time_zone=+00:00`、`REPEATABLE-READ`、`FOREIGN_KEY_CHECKS=1`。

| 测试组 | 用例 ID（建议） | 覆盖场景与实库操作步骤 | 关键实库断言与证据要求 | 对齐依据 |
|---|---|---|---|---|
| **1. 真实共享 Guard 锁与锁序** | `A031-LIVE-01` | 事务 T1（`oa_a031_readonly`）执行 `JdbcReadOnlyAuthority` 并在 `current()` 阶段挂起（测试屏障）；诊断连接（`oa_a031_diagnostic`）查询 `performance_schema.data_locks` | 实证 `policy_guard` 与 `principal_mapping_guard` 均持有 `LOCK_TYPE='RECORD'`、`LOCK_MODE='S,REC_NOT_GAP'`、`LOCK_STATUS='GRANTED'`；同时日志证实 SQL 执行顺序严格为 `POLICY_GUARD` → `PRINCIPAL_MAPPING_GUARD` → `LOGICAL_DOCUMENT` → ... | `A031-R02`、WP-03 §2.6、WP-08 §4.1 |
| **2. 撤销竞争（Policy 撤销 & Mapping 撤销）** | `A031-LIVE-02A`（Policy 撤销）<br>`A031-LIVE-02B`（Mapping 撤销） | 1. 线程 W（`oa_a031_fixture_writer`）开启写事务，按锁序 `FOR UPDATE` 锁定 `policy_guard`（或 `principal_mapping_guard`），推进版本/哈希并撤销主体权限（或移除成员/更新 ACL 为 DENY），**暂不提交**。<br>2. 线程 R（`oa_a031_readonly`）发起只读评估，在 `FOR SHARE` 处进入真实 InnoDB 锁等待。<br>3. 诊断连接查询 `performance_schema.data_lock_waits` 取证“R 真实等待 W”。<br>4. 屏障释放，W `COMMIT`；R 解除阻塞，检测到版本/闭包变化，回滚并重发现，基于新权威状态返回 `NOT_VISIBLE` (`404`) 或 `DENIED` (`403`)。 | 1. 实证存在真实锁等待记录（非轮询假等待）；<br>2. 撤销提交后 R 绝不返回撤销前 `ALLOW`；<br>3. 另设负对照 `A031-LIVE-02C`：W 在步骤 4 `ROLLBACK`，R 解除阻塞后正常返回 `ALLOW`（对齐 `P04-A61` 零部分失效）。 | WP-04 `P04-A50` / `P04-A61`、`A031-R02` |
| **3. 闭包变化与有界重试** | `A031-LIVE-03A`（重发现成功）<br>`A031-LIVE-03B`（重试超限） | 在 R 完成阶段 0 探索后、进入阶段 1 取锁前，线程 W 提交 `active` `policy_binding` 切换（指向新 `access_scope_id` 或新 `policy_domain_key`）或修改 `principal_mapping_dependency` 集合；验证 R 检测到闭包变化后 `rollback()` 并从头重发现成功；连续注入 3 次变动验证超 `MAX_ATTEMPTS` 后返回 `503 DEPENDENCY_UNAVAILABLE`。 | 实证日志中出现完整 `rollback` → 重新发现 → 按新全序取锁；无持锁补锁行为；超限 fail-closed 返 `503`。 | WP-03 §2.6、`A031-R02` |
| **4. 跨域拒绝与完整复合身份/解码负例** | `A031-LIVE-04A`～`04H` | 在隔离 fixture 中逐项注入：<br>- `04A`：`definition_jcs_bytes` 篡改 1 字节（与 `policy_hash` 不符）；<br>- `04B`：`acl_snapshot_jcs_bytes` 为等价但非规范 JCS（含空格或未排序键），即使 `acl_hash` 同步更新为该非规范字节哈希也必须拒绝；<br>- `04C`：`access_scope_member` 与 `acl_snapshot_jcs_bytes.role_allow_set` 不一致；<br>- `04D`：同一文档存在 2 条 `status='active'` 的 `policy_binding` 或 `access_scope_binding`；<br>- `04E`：`principal_mapping_dependency` 缺失或 `mapping_version`/`mapping_hash` 落后于 `principal_mapping_guard`；<br>- `04F`：`metadata_visibility='ALLOW'` + `body_visibility='DENY'`，`readsBody=true` 必须返 **`404 NOT_FOUND_OR_NOT_VISIBLE`**（非 403！）；<br>- `04G`：空 `role_allow_set=[]`（`ALLOW_SET` 模式）返 `404`/`403`；未知/未批 capability 返 `403 ACCESS_DENIED`；<br>- `04H`：`experiment_principal.enabled=0` 返 `401 PRINCIPAL_REQUIRED`。 | 每项严格断言唯一预期 `Decision` 与 WP-03 `(status, code)`；零错误放行；`503` 异常不泄露任何内部字节或规则细节。 | `A031-R03`、`A031-R04`、WP-04 §4.2 & §5.1.2 |
| **5. 内容输出前重授权** | `A031-LIVE-05` | 接入 `AuthorizedRawReader`（或两阶段读协调器）：<br>1. 第 1 次受保护读经 `JdbcReadOnlyAuthority` 返回 `ALLOW` 及版本锚点；<br>2. 模拟读取外部 Raw/Canonical 字节流期间，线程 W 在 MySQL 提交主体权限撤销或 `access_scope_binding` 切换；<br>3. 响应输出前执行第 2 次受保护重授权 `revalidateBeforeOutput(...)`。 | 第 2 次重授权必须失败并丢弃已读取的字节缓冲，向上返回 `404 NOT_FOUND_OR_NOT_VISIBLE`（或拒绝异常），零受限正文输出。 | WP-03 §2.9、WP-04 `P04-A28` / `P04-A37`、`A031-R02` |
| **6. 最小权限与身份漂移负向测试** | `A031-LIVE-06A`（最小权限）<br>`A031-LIVE-06B`（身份漂移） | 1. 使用 `oa_a031_readonly` 执行 14 张表 `SELECT ... FOR SHARE` 全部通过；尝试 `INSERT`/`UPDATE`/`DELETE`/`CREATE TABLE` 均报 MySQL `errno=1142`；尝试 `SELECT` 任意非 14 表（如 `audit_event`）或历史 schema（`oa_knowledge_lab_a021`、`oa_knowledge_lab_a022_l028`）均报 `errno=1142`。<br>2. 在 `LabVerifiedConnections` 注入错误 schema、`time_zone=+01:00`、`sql_mode=''`、`FOREIGN_KEY_CHECKS=0`，断言连接被门禁拦截，直接返回 `503`，`AuthorityRows` 零调用。 | 保留完整原始日志、测试前后 `SHOW GRANTS`、`mysql.user.account_locked` 及 `errno=1142` 证据。 | WP-06 §8.4 & §8.6、L-033 D04 & `A031-R02` |

---

## 六、既有数据库环境与授权核对报告

> **核对边界**：本轮**未连接数据库**。以下盘点全部基于仓库固定 SHA 归档证据（A-02.1 `579b272` `docs/deliveries/P02A_A021_L026_R08_R10_FINAL_CLOSURE.md`、A-02.2 `1c2c018` `experiments/evidence/p02a-a022-l032-final-closure/PERMISSIONS.log` & `HOST_STATE.json`、`docs/DECISIONS.md` L-026/L-027/L-032/L-033/L-034）。本机瞬时运行态与当前实时 `SHOW GRANTS` 标为 `NOT VERIFIED (LIVE)`。

### 6.1 既有实例与 6 个历史 Schema 盘点（全部受保护，不可复用于 A-03.1 写入/竞争）

- **目标 Lab 实例（归档证据）**：Windows 服务 `MySQL84Lab`（运行身份 `NT SERVICE\MySQL84Lab`），MySQL `8.4.13`，回环监听 `127.0.0.1:3307`，固定 CA 证书 SHA-256 `b519b8d48f291ef335e7ef770a6b0d80c73a91bb26d46c81f037de72c2552e31`，TLS `VERIFY_IDENTITY`。
- **受保护隔离实例**：`MySQL81`（监听 `::3306`/`::33060`，`NT AUTHORITY\NetworkService`）及正式 OA 数据库——**严禁任何连接或触及**。

| 序号 | 既有 Schema | 表数 | 归属阶段与历史用途 | 当前保护边界与为何不可用于 A-03.1 |
|---:|---|---:|---|---|
| 1 | `oa_knowledge_lab` | 58 | A-02.1 首次迁移失败现场 | L-026/L-027/L-034 强制永久保留现场，严禁修改 |
| 2 | `oa_knowledge_lab_a021` | 63 | A-02.1 验收主目标（0 行零残留） | L-027/L-034 强制保护 A-02.1 三库验收现场，不可写入 A-03.1 fixture |
| 3 | `oa_knowledge_lab_a021_restore` | 63 | A-02.1 空结构恢复目标（0 行零残留） | 同上，强制保护 |
| 4 | `oa_knowledge_lab_a022` | 63 | A-02.2 早期运行时目标 | PR #13 历史验收现场；其账号 `oa_a022_runtime` 仅有 6 表权限（不含 13 张权限表） |
| 5 | `oa_knowledge_lab_a022_l028` | 64 | A-02.2 / L-032 验收主目标（含 `DB-06`） | L-034 已验收目标，内含 L-028/L-032 实测数据，不可被 A-03.1 混写污染 |
| 6 | `oa_knowledge_lab_a022_l028_restore` | 64 | A-02.2 / L-032 恢复目标 | L-034 已验收恢复目标，强制保护 |

### 6.2 既有账号权限状态盘点（据 A-02.1 R-10 & A-02.2 L-032 归档日志）

| 账号（`@'127.0.0.1'`） | 归属 | 归档最终权限与锁定状态 | 能否用于 A-03.1？ |
|---|---|---|---|
| `oa_a021_bootstrap` | A-02.1 | `GRANT USAGE ON *.*` | 不能（无任何表权限） |
| `oa_a021_provisioner` | A-02.1 | 仅全局 `CREATE USER ON *.*`（`oa_knowledge_lab.*` 已回收） | 不能（仅限受控建账号引导，不用于运行） |
| `oa_a021_migrator` | A-02.1 | 已撤权并 `ACCOUNT LOCK`（登录报 `errno=3118`） | 不能（已锁定） |
| `oa_a021_app` | A-02.1 | 仅 `oa_knowledge_lab_a021.*` DML（`SELECT,INSERT,UPDATE,DELETE`） | **不能**（权限过大非 SELECT-only，且指向受保护 A-02.1 主库） |
| `oa_a021_observer` | A-02.1 | 仅 A-02.1 三库只读 `SELECT` | 不能（仅覆盖受保护的 A-02.1 空库） |
| `oa_a022_runtime` | A-02.2 | 仅 `oa_knowledge_lab_a022` 的 6 张表（`audit_event`, `experiment_principal`, `idempotency_attempt`, `idempotency_record`, `logical_document`, `transactional_outbox`） | 不能（缺 12 张权限表且非 SELECT-only） |
| `oa_l028_fixture` / `oa_l028_diagnostic` / `oa_l028_restore_writer` | A-02.2 | 已撤权并 `account_locked=Y` | 不能（已锁定） |
| `oa_l028_receiver` | A-02.2 | 仅 `oa_knowledge_lab_a022_l028` 的 `transactional_inbox` / `transactional_outbox` | 不能 |
| `oa_l028_observer` / `oa_l028_restore_reader` | A-02.2 | 仅对应 A-02.2 库只读 `SELECT` | 不能（指向受保护 A-02.2 库，且无 A-03.1 独立 fixture 写入授权） |

### 6.3 既有授权核对结论

> **结论：既有授权不足。**
> 截至 PR #15 (`15b827d56a029fc00ef97e10d92f964b8d617662`)，在 `MySQL84Lab` 上**不存在**已获准专用于 A-03.1 实库验证的预建隔离 schema，也**不存在**面向 A-03.1 14 张权限闭包表的逐表 `SELECT`-only 运行账号、独立观察账号及受控合成 fixture 装载/撤销写入角色。Codex 在 `docs/deliveries/P02A_A031_FINAL_DELIVERY.md` 中将实库部分标为 `BLOCKED` 的判断**与仓库实证完全一致**。

### 6.4 最小新增授权候选（供负责人批准）

| 授权要素 | 最小候选规格 | 安全与隔离约束 |
|---|---|---|
| **目标实例** | 既有独立 `MySQL84Lab`（`127.0.0.1:3307`，MySQL `8.4.13`，`NT SERVICE\MySQL84Lab`，TLS `VERIFY_IDENTITY`） | 严禁连接或触及 `MySQL81`、正式 OA 及既有 6 个历史 schema |
| **新建隔离 Schema** | `oa_knowledge_lab_a031`（字符集 `utf8mb4`，排序规则 `utf8mb4_0900_bin` 或遵循冻结迁移表级定义） | 仅执行 A-02.1 已验收的 9 份冻结迁移（`DB-00`～`DB-05` + `FK-01`～`FK-03`，63 表 / 129 FK），**零新增 DDL**，执行 `reconcile-physical-dictionary.mjs` 零差异核验 |
| **一次性迁移账号** | `oa_a031_migrator`@`127.0.0.1`（`REQUIRE SSL`） | 仅在一次性建表窗口内授予 `oa_knowledge_lab_a031.*` 必需 DDL + `SELECT`；建表与字典对账完成后立即 `REVOKE ALL` + `ACCOUNT LOCK` |
| **被测只读运行账号** | `oa_a031_readonly`@`127.0.0.1`（`REQUIRE SSL`） | **严格逐表最小权限**：仅授予 `oa_knowledge_lab_a031` 内 **14 张闭包表**（`logical_document` + 13 张权限表）的 `SELECT`（MySQL 8.4 执行 `SELECT ... FOR SHARE` 仅需 `SELECT` 权限，不授 `LOCK TABLES`、不授 `.*` 通配、不授任何写/DDL 权限） |
| **受控合成夹具写入/撤销账号** | `oa_a031_fixture_writer`@`127.0.0.1`（`REQUIRE SSL`） | 仅在实库测试窗口内授予 `oa_knowledge_lab_a031` 内上述 14 张表的 `SELECT, INSERT, UPDATE, DELETE`（用于装载合成 fixture、并发排他撤销竞争与清理）；测试结束后立即 `REVOKE ALL` + `ACCOUNT LOCK` |
| **只读观察与临时锁观测账号** | 1. `oa_a031_observer`@`127.0.0.1`（`REQUIRE SSL`）：仅 `oa_knowledge_lab_a031.*` 只读 `SELECT`（用于零残留与结构核验）<br>2. `oa_a031_diagnostic`@`127.0.0.1`（`REQUIRE SSL`）：仅在并发锁图取证窗口内临时授予 `performance_schema.data_locks` 与 `performance_schema.data_lock_waits` 只读 `SELECT`；测试窗口结束后立即 `REVOKE ALL` + `ACCOUNT LOCK` | 沿用 L-032 已验收的“常态观察与临时锁诊断分离、用后即撤权锁定”最小权限范式 |
| **测试数据范围** | 100% 合成匿名 fixture（如 `principal-fixture-*`、`policy-fixture-*`、`mapping-fixture-*`、`doc-fixture-*`、`fixture:op:*`） | 严禁写入 WP-04 未裁定的正式业务角色/正式 API capability；严禁接触真实企业数据或 Gold |
| **清理与权限收回** | 测试结束后清理全部合成行并校验 63 表 `COUNT(*)=0`（零业务残留）；回收 `oa_a031_migrator`、`oa_a031_fixture_writer`、`oa_a031_diagnostic` 全部权限并 `ACCOUNT LOCK`；仅保留 `oa_a031_readonly`（14 表 `SELECT`）与 `oa_a031_observer`（单库 `SELECT`） | 运行前后分别采集并归档脱敏 `SHOW GRANTS`、`mysql.user.account_locked`、63 表行数统计及既有 6 个历史 schema 未变更摘要，生成 `SHA256SUMS.txt` |

---

## 七、PR #13 与 PR #15 后续 M1 联合回归的非破坏性集成策略（仅方案，不执行合并）

### 7.1 实测 Git 分支拓扑与冲突面分析

基于 `git diff --name-status` 对共同祖先 `bd6d1e5349d7a6d4084e4c2a31a61fc159ee3181` 分别比对 PR #13 (`1c2c018`) 与 PR #15 (`15b827d`)：

| 区域 | PR #13 (`1c2c018`，A-02.2) | PR #15 (`15b827d`，A-04 + A-03.1) | 冲突与兼容性实测结论 |
|---|---|---|---|
| `backend/src/.../persistence/` | 修改 `JdbcControlStore`、`LabMysqlSource`、`LabPooledConnections`、`LabVerifiedConnections`、`OutboxDelivery`；新增 `A022JdbcConfiguration`、`JdbcTransactionalInbox` 及实库测试 | **未修改** | **零文件冲突**；已逐行核对 `LabVerifiedConnections.java` diff：`open()` 签名 100% 兼容，PR #15 的 `JdbcReadOnlyAuthority` 调用零破坏；`LockPlan.java` 未被 PR #13 改动 |
| `backend/src/.../content/` & `readiness/` | **未修改** | 修改 `JcsCanonicalizer`、`StrictJsonPrevalidator`、`ReadAuthorization`；新增 `ManifestIdentity`、`ModelRuntimeIdentity`、`JdbcReadOnlyAuthority` 及单测 | **零文件冲突** |
| `backend/db/` | 新增 `DB-06__receiver_inbox.sql`、`migration-version.mjs`；升级校验脚本支持 `history63` 与 `dict64` 双口径 | **未修改**（继承 A-02.1 的 63 表校验） | **零文件冲突**；联合回归自动继承 PR #13 双口径校验，且 63 表历史迁移保持原样 |
| `docs/DECISIONS.md`、`docs/PROJECT_STATUS.md`、`docs/WORK_LOG.md` | 追加 L-028、L-032 实施与验收记录 | 追加 L-033、L-034 决策与 A-03.1/A-04 交付记录 | **唯一文本冲突点**（三份管理文档的尾部追加冲突，无业务语义冲突） |
| PR #14（C-01 前端） | 不在后端分支中 | 不在后端分支中 | 继续保持独立，不混入 M1 后端联合回归 |

### 7.2 推荐非破坏性集成方案（方案 A：独立 M1 联合集成分支）

**前置触发条件**：
1. PR #15 中 Codex 的 **A-04 数值与 JCS 核心整改** 完成并经独立复审与负责人验收；
2. 本报告涉及的 **A-03.1 剩余契约候选与隔离实库授权** 获负责人批准，Codex 在 PR #15（或独立后继分支）完成 A-03.1 完整物理加载器、解码器、F-01 纠偏及 `oa_knowledge_lab_a031` 实库验证，并经 ChatGPT（03）独立复审与负责人验收。

**非破坏性集成步骤（仅在负责人另行授权 M1 集成时执行）**：
1. **绝对保护历史 PR 与基线**：保持 `main`、PR #13（`1c2c018`）、PR #14（`b737186`）、PR #15 最终验收 SHA **全部原样不动**，严禁 `rebase`、`squash`、`force push`、删分支或提前合并 `main`。
2. **创建独立 M1 集成分支**：从 PR #13 最终验收 SHA `1c2c018ba608cf16b11b6a662be9957466648656` 创建 `integration/p02a-m1-joint-regression`。
3. **无损三方合并**：以 `git merge --no-ff <PR15_ACCEPTED_SHA>` 合入 PR #15 最终验收提交，完整保留双线祖先历史与所有原始证据文件。
4. **仅解三份管理文档冲突**：按真实决策编号时序（L-027 → L-028 → L-032 → L-033 → L-034 → 新批准编号）合并 `docs/DECISIONS.md`、`docs/PROJECT_STATUS.md`、`docs/WORK_LOG.md`，**零修改生产源码逻辑**。
5. **M1 全量联合回归验证**：
   - 运行完整 `mvn clean verify`（覆盖 A-01 + A-02.1 + A-02.2 + A-03.1 + A-04 全部单测，同时核验 `JdbcReadOnlyAuthority` 与 PR #13 升级后的 `LabVerifiedConnections` 真实协同）；
   - 运行双口径迁移静态回归（63 表 + 64 表）；
   - 核验打包后 MVC 路由仍仅暴露 `health`/`error`（所有业务写入口继续关闭）；
   - 形成独立 M1 退出凭据与 Draft PR，经 ChatGPT（03）独立复审和负责人验收后，作为 WP-07 §8.1 下游 **A-05.1** 与 **B-01** 的唯一共同起点。

---

## 八、负责人集中批准清单（供一次性裁定）

> 本清单仅列出**当前真正阻断 A-03.1 解除 BLOCKED 与进入 M1 联合回归的最小决策项**。所有 WP-04 待决角色映射（`WP04-D01A`～`D08`）、正式认证机制、A-03.2 写路径、Release/InputReference、API-10、模型与 Gold/Vault **均不在本次申请批准范围内，继续保持关闭**。

| 序号 | 候选决策项 | 推荐批准方案 | 备选方案 | 不批准时的默认安全状态 |
|---:|---|---|---|---|
| **D-A031-01** | `PolicyDefinition` 闭合 JSON Schema 候选（`policy-definition-jcs-v1`） | 批准本报告 §2.2 方案 A（按 `capability` UTF-8 字节序排序的闭合 `operations` 数组，严格校验原始字节 SHA-256 + JCS 重比对 + 复合身份；隔离测试期仅限合成白名单 `fixture:op:*`） | 方案 B：以 `capability` 为 key 的闭合 JSON 对象；或暂缓冻结 | 生产与实库 Policy 解码继续保持 `BLOCKED` / 关闭 |
| **D-A031-02** | `ACL Snapshot` 闭合 JSON Schema 候选（`acl-snapshot-jcs-v1`） | 批准本报告 §2.3 闭合字段集（内置 `schema_version`，固化 `acl_version.uk_2` 身份与 `access_scope`/`access_scope_member` 规则投影，强制关系表 ↔ JSON 100% 交叉对账） | 暂缓冻结，等待更多业务字段评审 | 生产与实库 ACL 解码继续保持 `BLOCKED` / 关闭 |
| **D-A031-03** | 单文档 `principal_mapping_dependency` 映射域基数规则 | 批准 A-03.1 阶段默认严格单域门禁：单篇文档恰须有 **1** 条 `principal_mapping_dependency`（0 条或 >1 条均 fail-closed 返 `503 DEPENDENCY_UNAVAILABLE`），直至未来多域合并规则另行版本化批准 | 暂不限定，要求先设计多域合并语义后再解阻 A-03.1 | 遇到 0 或 >1 条映射域依赖一律 fail-closed 返 `503` |
| **D-A031-04** | `ReadAuthorization.java` 403/404 顺序纠偏（F-01） | 批准在 A-03.1 后续整改中修正 `ReadAuthorization.evaluate`：`readsBody=true` 且正文不可见时，先于 operation 判定返回 `Decision.NOT_VISIBLE` (`404 NOT_FOUND_OR_NOT_VISIBLE`)，严格对齐 WP-04 §5.1.2 / D07B | 维持现状（**不推荐**：与 WP-04 冻结防枚举规则直接冲突） | 标记为阻断级语义偏差，无法通过 A-03.1 独立验收 |
| **D-A031-05** | 隔离实库 Schema 与最小新增账号授权（`oa_knowledge_lab_a031`） | 批准本报告 §6.4 最小新增授权：在既有 `MySQL84Lab` (`127.0.0.1:3307`) 新建隔离库 `oa_knowledge_lab_a031`（仅跑 9 份冻结迁移，零新 DDL），设立 `oa_a031_migrator`（用后撤权锁定）、`oa_a031_readonly`（仅 14 张闭包表 `SELECT`）、`oa_a031_fixture_writer`（测试期 14 表 DML，用后撤权锁定）、`oa_a031_observer`（单库 `SELECT`）及 `oa_a031_diagnostic`（临时 `data_locks`/`data_lock_waits` `SELECT`，用后撤权锁定），严格 100% 合成数据并执行后零残留核验 | 暂不批准新库与账号，A-03.1 实库验证继续挂起 | 零数据库连接、零 DDL/DML，A-03.1 保持 `BLOCKED` |
| **D-A031-06** | M1 联合回归非破坏性集成策略 | 批准本报告 §7.2 方案 A 作为后续 M1 联合回归方向（待 PR #15 A-04 与 A-03.1 均验收后再执行，新建独立 `integration/p02a-m1-joint-regression` 分支，保留 PR #13/#14/#15 与 `main` 不动） | 暂不规划，待 PR #15 全部验收后再议 | 当前不执行任何合并或集成操作 |

---

## 九、未核实项与移交说明

1. **标记 `NOT VERIFIED (LIVE)`**：本机 `MySQL84Lab` 此刻实时运行进程、监听端口、当前瞬时 `SHOW GRANTS` 及磁盘空闲空间（本轮严格遵守禁止连接数据库与只读研究边界，仅核验了 PR #13 `1c2c018` 与 A-02.1 `579b272` 的固定归档证据）。
2. **标记 `UNKNOWN`**：Codex 当前在另行推进中的 A-04 数值与 JCS 核心整改的未推送本地改动（本轮未触及，也不重复其研究）。
3. **下一步移交**：请 **ChatGPT（03）** 对本报告进行独立技术审查（重点复核第二章闭合 Schema 候选、第三章 14 表 `FOR SHARE` 协议、第四章 F-01 403/404 源码偏差以及第六章最小新增授权边界），并在审查通过后提请 **项目负责人** 对第八章 `D-A031-01`～`D-A031-06` 集中裁定。
