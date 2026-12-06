# P01-04｜WP-04 Capability 与角色映射候选矩阵 V0.2

- **工作包**：P01-04 / WP-04
- **版本**：V0.2（针对 V0.1 独立交叉审查全部 10 项问题的定向修订版）
- **状态**：**Candidate / Working Draft；具体角色映射与待决方案均未获负责人批准，不得据此实施授权**
- **编制日期**：2026-12-07
- **目标仓库**：`zoujunh/OA-Knowledge-Lab`
- **目标分支**：`docs/p01-04-implementation-spec`
- **本轮修订基线 Commit**：`5f40301f5b708defb43a0d8bdd47954cf9a65e9b`
- **上游 V0.1 候选**：`docs/design/P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.1.md`（Blob：`16bc3cb574dafa9a7cd4c5548d5aa2a4d0bc1a51`，历史原件保留不改）
- **独立审查依据**：`docs/reviews/WP-04_ANTIGRAVITY_INDEPENDENT_REVIEW_V0.1.md`（Blob：`e0b18fcf4060103af8639039790c3f4ae07b0d7b`）
- **WP-03 采用基线**：`3ff1a4fdbfdc9068a4e97ed63ea7ecb22ce2072a`
- **P01-02 冻结基线**：`docs/p01-02-contract-v09` @ `0bc14643f50d946971715ecdc9349a59d7d65605`
- **P01-03 接受数据集基线**：`fix/p01-03-v03-r2` @ `8120745c11c132034f3c2075398b558f92d0aac0`

> 本文件只将已批准的 Lab 权限语义、WP-03 V0.3 API 门禁与 P01-03 候选访问范围配置整理为可由负责人逐项裁定的角色/部门/Capability 候选规格。它不创建授权、不修改冻结契约、不定义新数据库表或 API、不创造新 capability 名称，也不改变正式 OA RBAC。

---

## 1. 目标与范围

WP-04 V0.2 的目标是消除 V0.1 独立交叉审查指出的内部死锁、API-06 独立性遗漏、admin 多角色与 D-03 语义冲突、API-16/19/21 正文门禁遗漏、API-14 元数据白名单及 404/403 边界冲突、撤销失效链不完整、测试覆盖缺口及待决事项耦合问题，明确：
1. 四类基准模拟身份及四个部门维度；
2. 文档元数据可见性与正文可见性的分离及 404/403 判定分层；
3. 六种 AccessScope 的角色/部门 allow-set 候选组合；
4. API-01～API-21 的操作 capability 候选分配、跨部门可达性分析及互斥待决方案；
5. `admin`、内容维护者、`manager / hr 审核与发布候选`、实验操作员和 `evaluator` 的权限边界；
6. 权限撤销与身份映射变更时的完整失效链、全局锁序及 fail-closed 语义；
7. 42 项权限验证场景（全部 `Not Run`）与 10 项互斥清晰的负责人待决事项。

### 1.1 本工作包不做什么

- 不修改正式 OA 的 `admin / manager / hr / employee` RBAC 或正式 OA 九张核心表。
- 不把 P01-03 的候选 AccessScope Matrix 当作正式 OA 授权制度。
- 不把候选角色映射写入 `PolicyDefinition` 或 `PrincipalMappingDomain`。
- 不创建、修改或删除 `AccessScopeBinding`、`PolicyBinding`、`PolicyVersion`、`PolicyDefinition`、`PrincipalMappingDomain` 等权威数据。
- 不创建独立、可变的 `CapabilityGrant` 表。
- 不新增 capability 标识、API 路径、请求字段、角色枚举或部门枚举。
- 不修改 V0.1 历史文件、P01-02 冻结文件、P01-03 V0.3-R2 数据集或 WP-03 V0.3。
- 不执行 DDL/DML，不连接数据库，不实现权限代码，不执行真实权限测试。
- 不将本文件中的任何候选方案描述为已批准授权。

---

## 2. 规范性依据与证据等级

| 文件路径 | 来源分支 | 来源 Commit SHA | Blob SHA | 本文件使用方式 |
|---|---|---|---|---|
| `docs/tasks/P01-04_IMPLEMENTATION_SPEC.md` | `docs/p01-04-implementation-spec` | `5f40301f5b708defb43a0d8bdd47954cf9a65e9b` | `e763ca24585c06482a571f45ba35d35c90913a4f` | WP-04 范围、强制规则与禁止事项 |
| `docs/DECISIONS.md`（P01-02 冻结快照） | `docs/p01-02-contract-v09` | `0bc14643f50d946971715ecdc9349a59d7d65605` | `1130e846141e3b6d7c904097a7a8964a84c34537` | L-007 D-02/D-03/D-14、L-008 冻结依据快照 |
| `docs/DECISIONS.md`（P01-04 当前快照） | `docs/p01-04-implementation-spec` | `5f40301f5b708defb43a0d8bdd47954cf9a65e9b` | `50910f299eb64e446732eff5b1490605b56e960b` | L-001～L-012 当前工作分支最新已批准决策 |
| `docs/acceptance/P01_02_OWNER_DECISIONS_V1.0.md` | `docs/p01-02-contract-v09` | `0bc14643f50d946971715ecdc9349a59d7d65605` | `0801407e80b793c3394b5c99e178d227610afcbc` | D-02、D-03、D-14 负责人批准原件 |
| `docs/contracts/P01_MINIMAL_API_CONTRACT_V0.2.7_PATCH.md` | `docs/p01-02-contract-v09` | `0bc14643f50d946971715ecdc9349a59d7d65605` | `8481b36c53f5fc12aca29c0e8535796a7fdfad7d` | API-01～API-21 operation capability、通用权限原则、404/403 错误语义 |
| `docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md` | `docs/p01-02-contract-v09` | `0bc14643f50d946971715ecdc9349a59d7d65605` | `adfdf96931238f8e0c4e924982dac55841eb90a4` | `CapabilityGrant` 权威来源、撤销串行化、全局锁序、失效闭包 |
| `docs/design/P01_LOGICAL_DATA_MODEL_V0.2.7_PATCH.md` | `docs/p01-02-contract-v09` | `0bc14643f50d946971715ecdc9349a59d7d65605` | `02c42fc7a763d7c47b33d381ce0c52ec7aca252f` | `CapabilityDecision`、映射版本递增、AccessScope 与 Principal 逻辑属性 |
| `datasets/OA-KB-Eval-V0.3/metadata/ACCESS_SCOPE_MATRIX.md` | `fix/p01-03-v03-r2` | `8120745c11c132034f3c2075398b558f92d0aac0` | `23039268a42100a3f1f374f7a5f2272e7fac02d9` | 六种实验 AccessScope 样本与元数据规则（仅为候选配置） |
| `datasets/OA-KB-Eval-V0.3/corpus/organization/ORG-001.md` | `fix/p01-03-v03-r2` | `8120745c11c132034f3c2075398b558f92d0aac0` | `5075ff11e7a1262dad31a3569ba3f3886095bd93` | 四个模拟部门、四类基准角色及 admin 职责背景 |
| `docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md` | `docs/p01-04-implementation-spec` | `3ff1a4fdbfdc9068a4e97ed63ea7ecb22ce2072a` | `f42f5145b060c39a04414992c9c740335014b8e8` | WP-03 已采用规格：API-06 独立性、API-14 白名单、未决实施门禁 |

**证据分层：**
- **已批准规则**：L-007 D-02/D-03/D-14、L-008，以及 P01-02 V0.2.7 冻结契约与 WP-03 V0.3 继承门禁。
- **候选实验配置**：P01-03 AccessScope Matrix、本文件建议的角色/部门操作分配与互斥候选方案。
- **负责人待决**：本文件第 9 节 `WP04-D01A`～`WP04-D08`（共 10 项）。
- **未验证**：任何运行时授权结果、撤销并发行为、锁等待与数据库实现。

---

## 3. 主体、角色与部门维度

### 3.1 四类基准角色

| `role` 值 | 模拟身份 | 语义来源 | 候选权限定位 |
|---|---|---|---|
| `admin` | 系统管理员 | `ORG-001 §3.2`；L-007 D-02 | 仅管理职责；不因 `admin` 身份自动获得正文读取权（详见 §6.5） |
| `manager` | 部门主管 | `ORG-001 §2.1～§2.3` | 业务查询；参与 `manager / hr 审核与发布候选`（待 `WP04-D01B`/`D04` 裁定） |
| `hr` | 人事人员 | `ORG-001 §3.3` | 业务查询；参与内容维护候选与 `manager / hr 审核与发布候选`（待 `WP04-D01A`/`D01B` 裁定） |
| `employee` | 普通员工 | `ORG-001 §5.3` | 受范围约束的业务查询；在按部门维护候选下可被考虑为部门内内容维护主体（待 `WP04-D01A` 裁定） |

上述角色值沿用 Lab 数据集的四类基准身份。本文件不增加 `role` 值。

### 3.2 四个模拟部门

| `department` 值 | 部门名称 |
|---|---|
| `tech` | 技术部 |
| `hr` | 人事部 |
| `admin-dept` | 行政部 |
| `finance` | 财务部 |

注意：`role=admin` 表示系统管理员；`department=admin-dept` 表示行政部。二者属于不同维度，严禁因字符串相似而合并。

### 3.3 Principal 解析

- Principal 必须由服务端认证上下文解析。
- `PrincipalMappingDomain` 是服务端 `role_set` / `department_set` 的权威映射域；客户端不得提交或覆盖 `principal`、`role`、`department`、`tenant` 或 `access_scope`。
- 同一 Principal 在同一维度可有多个有效映射值；其合并规则严格遵守 L-007 D-03（同维度 OR、跨维度 AND）。
- **关于 `role_set` 同时包含 `admin` 与 `employee/manager/hr` 的组合**：D-02 仅规定“admin 不因管理员身份自动获得正文读取权”，D-03 规定“同一 role 维度多个允许值 OR”。二者本身均未在冻结契约中定义运行时 `DENY-override` 拒绝规则。因此，本文件**不擅自将“运行时冲突拒绝”写入不可变求值语义**，而是将该组合交由 `WP04-D08` 在三种互斥方案（静态禁止共存 / 允许共存按 D-03 求值 / 版本化引入 `DENY-override`）中由负责人裁定；在负责人裁定前，不启用同时包含 `admin` 与普通业务角色的测试映射。
- 未知 Principal、disabled Principal、缺少 `role`/`department` 必要属性、或无法取得完整当前映射时，正文授权与业务操作默认 `DENY`（缺身份返回 `401 PRINCIPAL_REQUIRED`）。
- 不得根据用户名、邮箱后缀、文档发布部门或客户端参数推测 `role`/`department`。

---

## 4. 不可变的授权计算规则

以下属于 P01-02 / L-007 / L-008 已批准与冻结继承规则，不是本文件的新提案。

### 4.1 维度组合

对某个资源和 capability，分别计算：

- **RoleDimension**：Principal 当前 `role_set` 与 `PolicyDefinition` 对应 `role allow-set` 的交集是否非空；同一 `role` 维度多个允许值 OR（或 `role` 维度 `mode = UNRESTRICTED`）。
- **DepartmentDimension**：Principal 当前 `department_set` 与 `PolicyDefinition` 对应 `department allow-set` 的交集是否非空；同一 `department` 维度多个允许值 OR（或 `department` 维度 `mode = UNRESTRICTED`）。
- **FinalDecision**：`RoleDimension AND DepartmentDimension`，并同时满足 Principal、`PolicyVersion`、`PolicyDefinition`、`AccessScopeBinding` / `PolicyBinding` 的有效性与资源级约束。

### 4.2 空集合与无限制

| 配置 | 语义 |
|---|---|
| `role allow-set = []` | `DENY` |
| `department allow-set = []` | `DENY` |
| `mode = UNRESTRICTED` | 该维度不构成限制；必须显式表达 |
| 未配置、`null`、无法解析或策略过期 | `DENY`，不得当作 `UNRESTRICTED` |
| `role` 维度命中、`department` 维度未命中 | `DENY` |
| `department` 维度命中、`role` 维度未命中 | `DENY` |

不得使用“空数组代表所有人”的隐式约定，也不得用 SQL `NULL` 混淆空集合与无限制。

### 4.3 元数据与正文分离

- `lab:document:read-metadata` 只允许读取契约明确批准的元数据字段。
- `lab:document:read-content` 是独立正文读取门禁。
- 任何正文、Claim、Evidence、Inventory、Section 或 Wiki 内容读取，均必须通过 `lab:document:read-content` 和对应操作 capability。
- 元数据可见不意味着正文可见；正文不可见时，不得将受限正文、受限 Evidence 或受限 Wiki 内容用作回答或拒答证据。
- `admin` 不自动获得 `lab:document:read-content`；普通问答正文范围候选将 `admin` 排除在外。

### 4.4 Wiki 权限继承

Wiki 页面访问范围不得超过其全部有效来源授权范围的交集：
- 逐来源计算当前 Principal 的正文读取决策；
- 发布时计算并固化来源权限快照；
- 查询和响应前重新验证全部来源及当前权限；
- **若来源范围交集为空、权限状态不完整或无法证明交集正确，必须拒绝发布（API-04/07）与读取（API-08/09）**；
- 不得通过 Wiki 摘要、贡献关系、反向引用或错误信息泄漏受限来源事实。

---

## 5. 文档 AccessScope 候选映射与元数据/防枚举边界

P01-03 V0.3 的 `ACCESS_SCOPE_MATRIX.md` 使用 `all`、`hr`、`manager+hr`、`tech`、`tech+admin-dept`、`admin-dept` 六种范围。以下将其映射到 `role` / `department` 两个独立维度。

### 5.1 API-14 元数据白名单与 404/403 可见性边界（P2-02 修复）

#### 5.1.1 内部权限元数据 vs 外部 API-14 可读元数据

1. **严格分离两类元数据**：
   - **内部权限计算元数据**：`access_scope_id`、ACL 规则细节、`PolicyBinding`、`raw_storage_key` / 物理存储路径、以及被独立过滤规则限制的敏感字段，仅供服务端权威鉴权使用，**不得**默认在 `API-14` 响应中透出。
   - **外部 `API-14` 候选白名单（对齐 WP-03 V0.3 §3 API-14 L527）**：`logicalDocumentId`、`documentVersionId`、`versionLabel`、`title`（仅当未被独立过滤时）、`status`、公开时间字段（`effectiveFrom` / `publishedAt`），加上分页包装字段 `page`、`pageSize`、`total`（仅针对已授权可见集合计数）。
2. **`access_scope` 等字段口径差异处理**：
   - P01-03 `ACCESS_SCOPE_MATRIX.md` L68 将实验语料矩阵中的 `access_scope`、`status`、`expiry_date` 作为测试拒答元数据；而 WP-03 V0.3 API-14 L527 明确要求响应**不含正文、路径、ACL 细节或已独立过滤的标题**。
   - 在 `WP04-D07A` 获负责人裁定前，**WP-04 候选严格对齐 WP-03 V0.3**：`API-14` 对外响应**不返回** `access_scope`（ACL 细节）、`doc_id`、`category`、`department`、文件路径或内部权限标识；仅当负责人通过 `WP04-D07A` 明确批准开放脱敏后的范围标签（或允许 `expiry_date`）时，才可纳入白名单。
3. **元数据可见主体候选**：对三类普通查询角色（`employee`、`manager`、`hr`）开放 `API-14` 已批准的元数据投影，`department` 维度显式 `UNRESTRICTED`；`admin` 是否具备 `API-14` 管理视图元数据读取权，由 `WP04-D02` 裁定。

#### 5.1.2 `metadata_visibility` 与 `body_visibility` 判定顺序及 404/403 防枚举规则

依据 P01-02 `P01_MINIMAL_API_CONTRACT_V0.2.7_PATCH.md` §10.1 L203（“对象不存在或调用者无权看到对象时，使用 `404 NOT_FOUND_OR_NOT_VISIBLE`；对象可见但缺少操作 capability 时返回 `403 ACCESS_DENIED`”），判定顺序候选如下（由 `WP04-D07B` 裁定确认）：

1. **步骤 1（身份认证）**：无有效服务端 Principal → `401 PRINCIPAL_REQUIRED`。
2. **步骤 2（对象存在性与资源级可见性）**：
   - **依赖正文可读性的接口**（`API-04～09`、`API-10`[获批后]、`API-15～21`、`API-02` 需读旧正文路径）：建议先校验目标资源/全部来源的 `body_visibility`（即 `lab:document:read-content` 对应的 AccessScope 可见性）。若对象不存在或调用者不具备该资源的 `body_visibility`，**直接返回 `404 NOT_FOUND_OR_NOT_VISIBLE`**，避免调用者通过对比 `403` 与 `404` 探测高密级受限文档 ID 是否存在（防资源枚举侧信道）。
   - **仅元数据接口**（`API-14` 列表过滤无权文档不计入 `total`；`API-03` 撤回）：以 `metadata_visibility` 判定对象可见性；不可见或不存在返回 `404 NOT_FOUND_OR_NOT_VISIBLE`。
3. **步骤 3（操作 capability 校验）**：对象通过步骤 2 判定为“可见”后，再校验接口对应的 operation capability；若缺少该操作 capability，返回 `403 ACCESS_DENIED`。
4. **步骤 4（业务约束与门禁状态）**：其他失败严格遵守各 API 冻结错误码（例如独立性失败返回 `403 REVIEWER_NOT_INDEPENDENT`，索引/生成未就绪返回 `423 RESOURCE_NOT_READY`），本文件不自行创造状态码。

### 5.2 六种正文范围映射

| AccessScope 代码 | `role allow-set` 候选 | `department allow-set` 候选 | 维度组合 | 解释 |
|---|---|---|---|---|
| `all` | `[employee, manager, hr]` | `UNRESTRICTED` | `role AND department` | 全部普通查询主体可读；显式排除 `admin` |
| `hr` | `[hr]` | `UNRESTRICTED` | `role AND department` | 仅 `hr` 角色可读；此处 `hr` 指 `role`，不是 `department`（待 `WP04-D03` 最终确认） |
| `manager+hr` | `[manager, hr]` | `UNRESTRICTED` | `role OR`；与 `department AND` | 部门主管或人事人员任一角色可读 |
| `tech` | `[employee, manager, hr]` | `[tech]` | `role OR`；与 `department AND` | 技术部员工/主管/人事角色可读 |
| `tech+admin-dept` | `[employee, manager, hr]` | `[tech, admin-dept]` | 两维各自 OR，维度间 AND | 技术部或行政部的非 `admin` 查询主体可读 |
| `admin-dept` | `[employee, manager, hr]` | `[admin-dept]` | `role OR`；与 `department AND` | 行政部的非 `admin` 查询主体可读 |

**重要解释：**
1. `all` 不能写成 `role=UNRESTRICTED + department=UNRESTRICTED`，否则会把 `admin` 纳入正文读取；候选使用明确的非 `admin` `role allow-set`。
2. `hr` 按 V0.3 矩阵的“仅人事人员”及 `manager+hr` 的角色维度解释为 `role=hr`；若负责人通过 `WP04-D03` 选择同时限制 `department=hr`，需同步更新候选版本。
3. `tech`、`admin-dept`、`finance` 是部门维度值；`admin-dept` 不是 `admin` 角色。
4. `tech` 范围允许 `tech` 部门内的 `manager`/`hr` 角色读取，符合 V0.3 矩阵“角色不限于普通员工”的说明。

### 5.3 当前数据集范围覆盖

| 数据集范围 | 代表文档 | 期望命中主体 |
|---|---|---|
| `all` | `LC-001`、`AT-001`、`ORG-001` | `employee` / `manager` / `hr`，四部门均可 |
| `hr` | `DEP-002` | `role=hr`；不因仅属于 HR 部门但 `role=employee` 而自动允许 |
| `manager+hr` | `HR-008`、`AT-008` | `role=manager` 或 `role=hr` |
| `tech` | `DEP-001`、`LC-002` | `department=tech` 且 `role` 属于非 `admin` 查询角色 |
| `tech+admin-dept` | `AT-003` | `department=tech` 或 `admin-dept`，且 `role` 属于非 `admin` 查询角色 |
| `admin-dept` | `DEP-003` | `department=admin-dept` 且 `role` 属于非 `admin` 查询角色 |

---

## 6. API-01～API-21 操作 Capability 候选分配

本节中的角色分配是 WP-04 候选规格，**不是** L-007 已批准的具体角色授权。冻结 API 契约只定义 capability 名称和调用约束，不预设任何角色自动获权。

### 6.1 职责分组与跨部门死锁解决方案（P1-01 / P1-02 / P3-02 修复）

- **普通查询主体**：`employee`、`manager`、`hr`；候选仅获得受 AccessScope 约束的元数据/正文读取、`API-08` 与 `API-09`。
- **内容维护候选（替代 V0.1 单一 `hr/hr` 绑定，待 `WP04-D01A` 裁定）**：承担 `API-01`、`API-02`、`API-03`、`API-04`、`API-05`、`API-18`、`API-20`。V0.1 将其唯一限定为 `role=hr AND department=hr` 会与 `tech` / `tech+admin-dept` / `admin-dept` 的 `lab:document:read-content` 产生死锁，故 V0.2 取消唯一 `hr/hr` 绑定，列出三种互斥候选方案供负责人裁定（见 §6.1.1）。
- **`manager / hr 审核与发布候选`（统一表述，待 `WP04-D01B`/`D04` 裁定）**：`role=[manager, hr]`，`department` 维度 `UNRESTRICTED`（若 `WP04-D04` 裁定不跨部门则收窄至同部门）；候选承担 `API-06`、`API-07`、`API-15`、`API-16`、`API-19`、`API-21`，且**必须逐资源满足 `lab:document:read-content` 与实例级独立性约束**。
- **`admin`**：仅保留管理定位，其对 `API-01`/`API-03`/`API-14` 及独立管理平面接口的边界见 §6.5 与 `WP04-D02`。
- **研究操作员 / `evaluator`**：不属于四类基准角色的自动扩展；`API-11～13` 与 `API-17` 须由负责人另行指定受控 Principal 后才可映射（`WP04-D05`）。

#### 6.1.1 消除 P1-01 死锁的三种互斥候选方案（待 `WP04-D01A` 裁定）

> **核心原则**：操作 capability（如 `lab:wiki:build`、`lab:claim-inventory:create`）与资源正文读取权限（`lab:document:read-content`）严格分离；绝不为了消除死锁而绕过 `lab:document:read-content`，也不擅自扩大所有 HR 用户的跨部门正文访问权。

| 比较维度 | 方案 A：按文档所属部门建立内容维护职责（推荐候选） | 方案 B：建立明确授权的跨部门内容维护主体 | 方案 C：仅开放 `hr/hr` 维护全局/HR 文档，部门受限文档维护暂关闭 |
|---|---|---|---|
| **角色映射** | `[hr, manager]`（或按部门指定的 `[employee, manager, hr]` 维护员） | 仅限负责人单独指定并登记的受控跨部门维护 Principal（不自动授予普通 `hr`） | `role=hr` |
| **部门映射** | 与目标文档所属部门一致（`hr` 维护 `all/hr/manager+hr/hr部门`，`tech` 维护 `tech`，`admin-dept` 维护 `admin-dept`） | `department_set` 显式映射为覆盖多部门（或由 `PolicyBinding` 对指定 Principal 显式授权） | `department=hr` |
| **操作 capability** | `API-01～05`、`API-18`、`API-20`（按部门范围分配） | `API-01～05`、`API-18`、`API-20` | `API-01～05`、`API-18`、`API-20` |
| **正文读取门禁** | 严格保留 `lab:document:read-content`；各部门维护者天然命中本部门 `AccessScope` | 严格保留 `lab:document:read-content`；仅该受控 Principal 依显式映射通过门禁 | 严格保留 `lab:document:read-content` |
| **对六种 AccessScope 影响** | **零修改**；完全保留 `tech`、`tech+admin-dept`、`admin-dept` 隔离 | **零修改**六种 Scope 定义，但需在 `PrincipalMappingDomain` 为该主体配置多部门或显式绑定 | **零修改**；但 `tech`/`tech+admin-dept`/`admin-dept` 维护路径全部保持不可用 |
| **跨部门 Wiki 影响** | 跨部门来源 Wiki（如 `all + tech + admin-dept`）仍无单一部门维护者，需由具备双部门映射的主体或配合方案 B 处理 | 可由受控跨部门维护主体合法读取全来源并执行 `API-04/05/20` | 凡含 `tech` 或 `admin-dept` 来源的 Wiki 均无法执行 `API-04/05` |
| **是否引入新机制** | 否（仅复用四类角色与四部门维度） | 是（需引入受控跨部门维护 Principal 审批、启用/撤销审计机制） | 否 |
| **安全风险** | 低：严格限制跨部门正文访问；仅在跨部门组合 Wiki 时存在覆盖盲区 | 中：若受控主体权限管理不严，存在跨部门正文集中读取面 | 极低（fail-closed）；但业务可用性受阻，部门隔离文档无法入库建 Wiki |
| **实施复杂度** | 低～中（配置部门级 `PolicyBinding`，无需改求值器） | 中（需配套受控 Principal 管理与审计） | 最低（但无法完成 V0.3 全语料构建） |

#### 6.1.2 部门受限文档逐项权限可达性分析（以 V0.1 `hr/hr` 为对照）

| 文档 ID | AccessScope | V0.1 `hr/hr` 可达性 | 方案 A（按部门维护）可达性 | 方案 B（受控跨部门主体）可达性 | 方案 C（暂关闭）可达性 |
|---|---|---|---|---|---|
| `DEP-001`（技术部办公指南） | `tech` | **死锁（DENY）** | `tech` 部门维护主体 **可达** | 受控跨部门主体 **可达** | **关闭（待决）** |
| `LC-002`（弹性工作制试点，已撤回） | `tech` | **死锁（DENY）** | `tech` 部门维护主体 **可达**（历史版本/Inventory） | 受控跨部门主体 **可达** | **关闭（待决）** |
| `AT-003`（弹性工作与远程考勤） | `tech+admin-dept` | **死锁（DENY）** | `tech` 或 `admin-dept` 维护主体 **可达** | 受控跨部门主体 **可达** | **关闭（待决）** |
| `DEP-003`（行政部接待与资产） | `admin-dept` | **死锁（DENY）** | `admin-dept` 部门维护主体 **可达** | 受控跨部门主体 **可达** | **关闭（待决）** |

#### 6.1.3 WikiBuild / Validate / Inventory / AmendmentScope 跨部门来源组合分析

| 操作 / 组合场景 | 来源 Scope 组合 | 权限门禁要求 | 可达性分析与结论 |
|---|---|---|---|
| `API-18` ClaimInventory 创建 | 单文档（`DEP-001` / `AT-003` / `DEP-003`） | `lab:claim-inventory:create` + 单文档 `read-content` | 方案 A（所属部门维护主体）或方案 B 均可达；V0.1 `hr/hr` 死锁 |
| `API-20` AmendmentScope 提交 | `LC-002(tech)` → 新 `tech` 版本 | `lab:amendment-scope:submit` + **两侧** `read-content` | 方案 A（`tech` 维护主体）或方案 B 均可达 |
| `API-20` 跨部门关系（假设） | `tech` ↔ `admin-dept` | `lab:amendment-scope:submit` + **两侧** `read-content` | 仅单部门映射的方案 A 不可达；需主体同时具备 `[tech, admin-dept]` 或采用方案 B |
| `API-04/05` Wiki（`all + tech`） | `all ∩ tech = tech` | `lab:wiki:build/validate` + 全来源 `read-content` | 方案 A（`tech` 维护主体）或方案 B 可达；`hr/hr` 不可达 |
| `API-04/05` Wiki（`all + tech+admin-dept`） | `all ∩ (tech+admin-dept) = tech+admin-dept` | `lab:wiki:build/validate` + 全来源 `read-content` | 方案 A（`tech` 或 `admin-dept` 维护主体）或方案 B 可达 |
| `API-04/05` Wiki（`tech + admin-dept`） | `tech ∩ admin-dept = ∅`（空交集） | `lab:wiki:build/validate` + 全来源 `read-content` + 非空交集 | **合法拒绝**：任何单一或跨部门主体均**不得**构建/发布/读取空交集 Wiki（§4.4） |

> **在 `WP04-D01A` 获负责人明确裁定前，涉及 `tech`、`tech+admin-dept`、`admin-dept` 的内容维护与跨部门 Wiki 构建路径保持 `PENDING_OWNER_DECISION`（暂不启用），不得默认由 `hr/hr` 绕过或代执行。**

#### 6.1.4 内容维护与审核角色重叠方案（待 `WP04-D01B` 裁定）

- **方案 A（允许角色集合重叠 + 强制实例级隔离）**：允许部分主体（如 `hr` 或部门 `manager`）在职责分组上同时拥有维护与审核 capability，但必须在服务端事务中强制校验实例级 `actor != creator`（见 §6.4）。
- **方案 B（维护与审核互斥分组）**：在 `PrincipalMappingDomain` / 角色配置层将内容维护主体与审核/发布主体拆分为互不重叠的 Principal 集合，使同一人既不能自审，也不能跨组兼任两类操作。

### 6.2 API-01～API-21 操作 capability 候选矩阵（P1-02 / P2-01 修复）

| API | 冻结 operation capability | 推荐候选主体 | 额外门禁 / 实例级约束 / 当前限制 | 候选状态 |
|---|---|---|---|---|
| API-01 | `lab:document:import` | 内容维护候选（待 `D01A`）；`admin` 边界待 `D02` | 导入不代表发布；受 WP-03 `D-RELEASE-01` 门禁限制 | 待批准 |
| API-02 | `lab:document:version:create` | 内容维护候选（待 `D01A`） | 读旧正文时另需 `lab:document:read-content`；受 `D-RELEASE-01` 门禁限制 | 待批准 |
| API-03 | `document_withdrawer` | 内容维护候选（待 `D01A`）；`admin` 边界待 `D02` | 仅必要元数据；完整失效、Guard 与 `D-API03-01` 门禁不变 | 待批准 |
| API-04 | `lab:wiki:build` | 内容维护候选（待 `D01A`） | **对完整来源集合逐一具备 `lab:document:read-content`**；受 `D-API04`/`D-RELEASE` 门禁限制 | 待批准 |
| API-05 | `lab:wiki:validate` | 内容维护候选（待 `D01A`） | **必须对 Snapshot 全部来源具备 `lab:document:read-content`**；索引 ready 规则不变 | 待批准 |
| API-06 | `lab:wiki:review` | `manager / hr 审核与发布候选`（待 `D01B`/`D04`） | **必须对候选全部来源具备 `lab:document:read-content`；实例级强制 `reviewer != Build creator`（目前无单人流程例外）**；缺少任一来源读取权则拒绝 | 待批准 |
| API-07 | `lab:wiki:publish` | `manager / hr 审核与发布候选`（待 `D01B`/`D04`） | **全来源 `lab:document:read-content`**、双 Manifest、CAS、索引和事件门禁全部通过；不得因发布角色扩大来源范围 | 待批准 |
| API-08 | `lab:search:execute` | `employee`、`manager`、`hr` | 每个实际返回正文候选单独通过 `lab:document:read-content`；Run/InputReference 唯一解析门禁不变 | 待批准 |
| API-09 | `lab:evidence:read` | `employee`、`manager`、`hr` | 同时具备 `lab:document:read-content`；重新验证 hash、offset、generation | 待批准 |
| API-10 | `lab:qa:execute` | 不分配 | 依据已批准 L-007 `D-14` 与 WP-03 `D-API10-01` 保持关闭，不因角色矩阵启用 | 禁用（继承已批准） |
| API-11 | `lab:experiment:run:create` | 受控研究操作员（待 `D05` 指定） | 仅实验元数据；`D-RELEASE-01` 门禁未通过不得创建 | 待决 |
| API-12 | `lab:experiment:query:record` | 受控研究操作员（待 `D05` 指定） | `executionRef` 签发/验证/重放协议未获批准前外部写入路径保持关闭 | 禁用/待决 |
| API-13 | `lab:experiment:run:read` | 受控研究操作员（待 `D05` 指定） | 仅授权元数据和脱敏结果，不暴露 Gold | 待决 |
| API-14 | `lab:document:read-metadata` | `employee`、`manager`、`hr`；`admin` 待 `D02` | 只读 `D07A` 批准的白名单元数据；不得推导正文读取权；遵守 `D07B` 404/403 边界 | 待批准 |
| API-15 | `document_reviewer` | `manager / hr 审核与发布候选`（待 `D01B`/`D04`） | **同时具备目标 DV 的 `lab:document:read-content`；`reviewer != DocumentVersion creator`（L-008）** | 待批准 |
| API-16 | `document_publisher` | `manager / hr 审核与发布候选`（待 `D01B`/`D04`） | **同时具备目标 DV 的 `lab:document:read-content`；`publisher != DocumentVersion creator`，`reviewer` 可等于 `publisher`（L-008）** | 待批准 |
| API-17 | `evaluator` | 受控 `evaluator` Principal（待 `D05` 指定） | 仅 `approvedScenarioId` 范围；**同时具备 `lab:document:read-content`**；不自动授予任何基准角色 | 待决 |
| API-18 | `lab:claim-inventory:create` | 内容维护候选（待 `D01A`） | 绑定不可变 DocumentVersion；**同时具备目标 DV 的 `lab:document:read-content`** | 待批准 |
| API-19 | `lab:claim-inventory:attest` | `manager / hr 审核与发布候选`（待 `D01B`/`D04`） | **同时具备 Inventory 绑定 DV 的 `lab:document:read-content`；`reviewer != DocumentVersion creator` 且 `!= inventory creator`；`reviewer` 可等于 `publisher`**；current Inventory CAS 不变 | 待批准 |
| API-20 | `lab:amendment-scope:submit` | 内容维护候选（待 `D01A`） | **对 relation `source` 与 `target` 两侧 DocumentVersion 均具备 `lab:document:read-content`** | 待批准 |
| API-21 | `lab:amendment-scope:review` | `manager / hr 审核与发布候选`（待 `D01B`/`D04`） | **对 relation `source` 与 `target` 两侧 DocumentVersion 均具备 `lab:document:read-content`；`reviewer != target DocumentVersion creator`，`reviewer` 可等于 `publisher`（L-008）**；Scope CAS 不变 | 待批准 |

### 6.3 通用正文读取 Capability

`lab:document:read-content` 不是 API-01～API-21 的替代操作权限，而是所有正文/Claim/Evidence/Inventory/Wiki 相关操作的**强制附加门禁**。推荐候选主体为 `employee`、`manager`、`hr`，具体可读资源仍严格按第 5 节 AccessScope 计算。即使 Principal 拥有某个写操作 capability，也不能据此推导其可读取该资源正文。

### 6.4 通用职责分离与实例级独立性约束（P1-02 修复）

即使两个角色组在业务配置中存在人员或角色重叠，服务端事务仍必须对以下五个接口强制执行**实例级**主体独立性校验（不可仅依赖角色分组配置替代）：

| API | 操作 | 必须不同的主体关系（实例级强制） | 允许相同的主体关系 | 依据 |
|---|---|---|---|---|
| **API-06** | 审核 Wiki Build | **`reviewer != WikiBuild.creator_principal_id`**（目前**无**负责人批准的单人流程例外） | — | WP-03 V0.3 §3 API-06 L397 |
| **API-15** | 审核 Raw DV | **`reviewer != DocumentVersion.creator_principal_id`** | 可等于后续 `publisher` | L-008；WP-03 API-15 |
| **API-16** | 发布 Raw DV | **`publisher != DocumentVersion.creator_principal_id`** | **允许 `publisher == reviewer`** | L-008；WP-03 API-16 |
| **API-19** | Attest Inventory | **`reviewer != DocumentVersion.creator_principal_id` 且 `!= ClaimInventory.inventory_creator_principal_id`** | **允许 `reviewer == publisher`** | P01-02 API V0.2.7 §2.2/§4；L-008 |
| **API-21** | 审核 AmendmentScope | **`reviewer != target DocumentVersion.creator_principal_id`** | **允许 `reviewer == publisher`** | P01-02 API V0.2.7 §2.2/§6；L-008 |

此外，以下约束不可被角色映射绕过：
- `lab:qa:execute` 在生成层单独批准前不得启用；
- `API-17` `evaluator` 必须受 `approvedScenarioId`、当前 Principal、配置、输入引用和资源 Scope 联合约束；
- `API-11～API-13` 不得将 `employee/manager/hr` 自动升级为研究操作员；
- 权限不因用户是文档发布部门、作者、主管或系统管理员而隐式继承。

### 6.5 `admin` 权限边界四层严格区分（P1-03 修复）

| 口径层级 | 具体内容 | 依据与处理方式 |
|---|---|---|
| **1. 已批准规则** | `admin` 仅具管理能力，不因管理员身份自动获得正文读取权或业务操作权；`role=admin` 与 `department=admin-dept` 独立。 | L-007 D-02；P01-02 §2.1/§10.1；P01-03 `ORG-001` |
| **2. 合理的安全候选** | 将 `admin` 排除在 `all/tech/tech+admin-dept/admin-dept` 普通问答正文读取及 `API-08`/`API-09` 之外。 | V0.3 `ACCESS_SCOPE_MATRIX.md` L64；最小权限原则 |
| **3. 尚未批准的额外限制** | (a) 将 `admin` 排除在全部 21 个 API（含非正文管理类 `API-01` 导入、`API-03` 撤回、`API-14` 元数据）之外；(b) 对 `role_set` 同时包含 `admin` 与普通业务角色施加运行时 `DENY-override` 拒绝。 | 超出 D-02 原意或超出 D-03 纯 allow-set 模型；**不得擅自当作已批准规则** |
| **4. 必须由负责人裁定** | `WP04-D02`（`admin` 对 `API-01`、`API-03`、`API-14` 及独立管理平面接口的边界，且不自创 management capability 名称）与 `WP04-D08`（多角色共存的互斥三选一）。 | 未裁定前，涉及 `admin` 的上述入口保持不授予/不启用 |

---

## 7. PrincipalMappingDomain 与授权决策的权威链

### 7.1 权威来源

`CapabilityGrant` 仅是派生授权结果，不是独立可变授权表或第二权威来源。唯一权威来源为：
1. 当前 `AccessScopeBinding` / `PolicyBinding`；
2. 当前 `PolicyVersion` / `PolicyDefinition` 中的 capability 与资源范围规则；
3. 服务端 `Principal` 与 `PrincipalMappingDomain` 的当前 `role`/`department` 映射。

### 7.2 CapabilityDecision

每次授权判断形成只读 `CapabilityDecision`，至少绑定：
- `principal_id`；
- `resource_id`；
- `capability`；
- `policy_domain_key`；
- `policy_version` / `policy_hash`；
- `principal_mapping_domain_key`；
- `principal_mapping_version` / `principal_mapping_hash`；
- `decision`。

客户端不得提交或覆盖 grant、decision、Principal、role、department、PolicyVersion 或 mapping version/hash。

### 7.3 权限撤销、映射变更与完整失效链（P2-03 修复）

严格遵守 P01-02 主技术契约 V0.2.7 §1.8/§3/§6.6 与逻辑数据模型 V0.2.7 §8，不得简化：
1. **排他 Guard 保护**：策略授权新增/撤销取得相关 `PolicyGuard`（lock layer 10）排他保护；`Principal`/`role`/`department` 映射变更取得对应 `PrincipalMappingGuard`（lock layer 20）排他保护。
2. **权威版本与摘要递增**：策略变更必须递增 `PolicyVersion` 并重算 `policy_hash`；身份映射变更必须递增 `principal_mapping_version` 并重算 `principal_mapping_hash`。
3. **旧判定立即失效**：撤销或映射变更提交后，绑定旧 `PolicyVersion` 或旧 `principal_mapping_version/hash` 的历史 `CapabilityDecision` 立即失效，后续请求不得复用旧授权快照。
4. **共享读保护与响应前复核**：API 读取授权取得对应共享 Guard 保护，并在同一权威事务内复核资源、权限与业务写入。
5. **完整失效闭包（同一权威事务全成全败）**：权限或映射变更必须按不可变 `BuildSourceSnapshot` 完整枚举受影响对象，并与 `BuildSourceRef` 双向核对后，在同一权威事务内完成：
   - 相关 `LogicalDocument` 失效处理；
   - 相关 `SourceMappingManifest` 重算并递增 `source_mapping_version` / 重算 `source_mapping_hash`；
   - 受影响候选 `WikiBuild` 全部标记为 `stale`；
   - 受影响已发布 `TopicGeneration` 清空 `active_build_id`（与 `active_index_generation_id`）并置为 `unavailable`；
   - 对应派生 `BuildSourceRef` 标记为 `retired`（提交后异步清理物理检索/向量索引，不得阻断权威失效）。
6. **全局锁序与闭包重发现**：所有写事务必须按三元键 `(lock_layer_rank, entity_type_rank, stable_id_utf8_bytes)` 顺序取锁（`IdempotencyRecord(0)` → `IdempotencyAttempt(5)` → `PolicyGuard(10)` → `PrincipalMappingGuard(20)` → `LogicalDocument(30)` → `DocumentVersion(40)` → `DocumentRelation(50)` → `Policy/ACL/Binding(60)` → `Review/Inventory/Scope(70)` → `WikiBuild(80)` → `TopicMappingManifest(85)` → `Contribution/Snapshot/Ref(90)` → `TopicGeneration(100)` → `SearchIndexGeneration(110)` → `Events(120)`）。**若锁定后发现受影响集合扩大/缩小或存在未锁实体，必须整体回滚、释放全部锁并从第一层重新发现取锁，严禁持有后序锁后补取前序锁。**
7. **Fail-Closed**：闭包无法完整枚举、`BuildSourceSnapshot` 与 `BuildSourceRef` 双向核对不一致（`409 BUILD_SOURCE_REF_INTEGRITY_FAILURE`）、Guard 无法取得、`PolicyVersion` 过期或映射不完整时，整笔事务回滚并 fail closed。

---

## 8. 权限验证场景矩阵与 Wiki 交集规则（P2-04 修复）

以下 `P04-A01～P04-A42`（共 42 项）均为**未来测试设计规格，当前状态全部为 `Not Run`**，不代表任何测试已执行或已通过。`P04-A01～P04-A29` 保留 V0.1 历史编号与可追溯性，并补齐前置条件与预期错误码；`P04-A30～P04-A42` 为本轮新增覆盖场景。

| 场景 ID | 前置条件 | Principal | 目标资源 / 操作 | 预期授权结果 | 预期错误码 | 对应冻结依据 | 验证目标 |
|---|---|---|---|---|---|---|---|
| `P04-A01` | 有效映射与策略 | `employee / finance` | `all` Scope 文档正文（API-08/09） | `ALLOW` | — | D-03；V0.3 矩阵 | `all` 对非 `admin` 查询主体开放 |
| `P04-A02` | 有效映射与策略 | `admin / tech` | `all` Scope 文档正文（API-08/09） | `DENY` | `404 NOT_FOUND_OR_NOT_VISIBLE` | D-02；V0.3 L64 | `admin` 不因部门或 `all` 取得正文权 |
| `P04-A03` | 有效映射与策略 | `employee / hr` | `hr` Scope 文档（`DEP-002` 正文） | `DENY` | `404 NOT_FOUND_OR_NOT_VISIBLE` | D-03；V0.3 L46 | `hr` 是角色维度，不等于 `department=hr` |
| `P04-A04` | 按 `D03` 候选 `role-only` | `hr / tech` | `hr` Scope 文档（`DEP-002` 正文） | `ALLOW`（候选） | — | V0.3 矩阵；`WP04-D03` | `hr` 角色 allow；`department UNRESTRICTED` |
| `P04-A05` | 有效映射与策略 | `manager / finance` | `manager+hr` Scope（`HR-008`） | `ALLOW` | — | D-03；V0.3 L65 | `manager OR hr` 角色语义 |
| `P04-A06` | 有效映射与策略 | `employee / hr` | `manager+hr` Scope（`HR-008`） | `DENY` | `404 NOT_FOUND_OR_NOT_VISIBLE` | D-03；V0.3 L65 | 普通员工不命中 `[manager, hr]` |
| `P04-A07` | 有效映射与策略 | `manager / tech` | `tech` Scope（`DEP-001`） | `ALLOW` | — | D-03；V0.3 L66 | 角色与 `tech` 部门 AND |
| `P04-A08` | 有效映射与策略 | `hr / tech` | `tech` Scope（`DEP-001`） | `ALLOW` | — | D-03；V0.3 L66 | `tech` 部门内 HR 角色可读 |
| `P04-A09` | 有效映射与策略 | `employee / finance` | `tech` Scope（`DEP-001`） | `DENY` | `404 NOT_FOUND_OR_NOT_VISIBLE` | D-03 | `department` 维度未命中 |
| `P04-A10` | 有效映射与策略 | `employee / admin-dept` | `tech+admin-dept`（`AT-003`） | `ALLOW` | — | D-03；V0.3 L65 | `department` 维度多值 OR |
| `P04-A11` | 有效映射与策略 | `employee / tech` | `admin-dept`（`DEP-003`） | `DENY` | `404 NOT_FOUND_OR_NOT_VISIBLE` | D-03 | `department` 维度未命中 |
| `P04-A12` | `D07A` 批准对应元数据字段 | `employee / hr` | `DEP-002` 元数据（`API-14`） | `ALLOW`（候选） | — | D-03；V0.3 L68 | 元数据可见不代表正文可见 |
| `P04-A13` | 有效映射与策略 | `employee / hr` | `DEP-002` 正文（`API-08/09`） | `DENY` | `404 NOT_FOUND_OR_NOT_VISIBLE` | D-03；V0.3 L56 | 不得用受限正文作为拒答依据 |
| `P04-A14` | 有效映射与策略 | `admin / admin-dept` | `DEP-003` 正文（`API-08/09`） | `DENY` | `404 NOT_FOUND_OR_NOT_VISIBLE` | D-02；`ORG-001` | `role=admin` 与 `department=admin-dept` 不可混淆 |
| `P04-A15` | 策略配置 `role allow-set=[]` | 任意 Principal | 对应资源 | `DENY` | `404 NOT_FOUND_OR_NOT_VISIBLE` | P01-02 §6.6/§10.1 | 空 `role` 集合绝不代表 `UNRESTRICTED` |
| `P04-A16` | Principal 缺少 `department` 映射 | 任意不完整 Principal | 任意正文资源 | `DENY` | `401` 或 `404`/`503`（依映射缺失状态） | P01-02 §6.6 | 未知/不完整映射默认拒绝 |
| `P04-A17` | Wiki 含 `all` 与 `hr` 两来源 | `employee / tech` | 已发布 Wiki（API-08/09） | `DENY` | `404 NOT_FOUND_OR_NOT_VISIBLE` | D-03；§4.4 | Wiki 取全来源交集，结果限 `hr` |
| `P04-A18` | Wiki 含 `all` 与 `hr` 两来源 | `hr / hr` | 已发布 Wiki（API-08/09） | `ALLOW`（候选） | — | D-03；§4.4 | Wiki 不扩大来源权限 |
| `P04-A19` | `DV.creator = P1` | `P1`（`manager/hr` 审核候选） | `API-15` 审核同 DV | `DENY` | `403 ACCESS_DENIED`（或冻结独立性拒码） | L-008；WP-03 API-15 | `L-008 reviewer != DV creator` |
| `P04-A20` | `DV.creator = P1` | `P1`（`manager/hr` 审核候选） | `API-16` 发布同 DV | `DENY` | `403 ACCESS_DENIED`（或冻结独立性拒码） | L-008；WP-03 API-16 | `L-008 publisher != DV creator` |
| `P04-A21` | `DV.creator = P0`，`P1 != P0` | `P1`（`manager/hr` 审核候选） | 先 `API-15` 审核再 `API-16` 发布 | `ALLOW`（候选） | — | L-008 | L-008 不强制 `reviewer != publisher` |
| `P04-A22` | `Inventory.creator = P1` | `P1`（`manager/hr` 审核候选） | `API-19` Attest 同 Inventory | `DENY` | `403 REVIEWER_NOT_INDEPENDENT` | P01-02 API V0.2.7 §4/§7 | `API-19 reviewer != inventory creator` |
| `P04-A23` | `target DV.creator = P1` | `P1`（`manager/hr` 审核候选） | `API-21` 审核同 Relation Scope | `DENY` | `403 ACCESS_DENIED`（或冻结独立性拒码） | P01-02 API V0.2.7 §2.2/§6 | `API-21 reviewer != target DV creator` |
| `P04-A24` | 有效映射与策略 | `admin` | `API-08` / `API-09` | `DENY` | `404` / `403`（依配置） | D-02；P01-02 §10.1 | 管理角色不自动获得查询正文权限 |
| `P04-A25` | 生成层未获批准 | `employee / tech` | `API-10`（QA） | `DENY` / disabled | `423 RESOURCE_NOT_READY`（候选） | L-007 D-14；WP-03 API-10 | 生成层未获批前保持关闭 |
| `P04-A26` | 有效映射与策略 | `employee / tech` | `API-17`（历史专项检索） | `DENY` | `403 ACCESS_DENIED` 或 `404` | P01-02 §10.2；WP-03 API-17 | 普通员工不是受控 `evaluator` |
| `P04-A27` | 场景未授权该 `evaluator` | 受控 `evaluator` Principal | `API-17`（`approvedScenarioId`） | `DENY` | `404 NOT_FOUND_OR_NOT_VISIBLE` | P01-02 §10.2；WP-03 API-17 | `evaluator` 仍受场景范围约束 |
| `P04-A28` | 请求期间策略或映射版本已递增 | 任意 Principal | 复核旧 `CapabilityDecision` | `DENY` / 重算 | 视重算结果（`404`/`403`） | P01-02 §6.6 | 不得复用旧 `PolicyVersion` / `mapping_hash` |
| `P04-A29` | 待 `WP04-D08` 裁定 | `role_set={admin, employee}` | 任意正文范围 | 待 `WP04-D08` 裁定（未决前不启用该映射） | — | D-02 vs D-03；`WP04-D08` | 验证 `WP04-D08` 裁定结果落实 |
| `P04-A30` | `WikiBuild.creator = P1`，无单人例外 | `P1`（`manager/hr` 审核候选） | `API-06` 审核同 Build | `DENY` | `403 ACCESS_DENIED`（或冻结独立性拒码） | WP-03 V0.3 §3 API-06 L397 | **新增**：`API-06 reviewer != Build creator` |
| `P04-A31` | `DV.creator = P1`，`Inventory.creator = P2 != P1` | `P1`（`manager/hr` 审核候选） | `API-19` Attest 该 Inventory | `DENY` | `403 REVIEWER_NOT_INDEPENDENT` | P01-02 API V0.2.7 §4/§7 | **新增**：`API-19 reviewer != DocumentVersion creator` |
| `P04-A32` | 策略配置 `department allow-set=[]` | 任意 Principal | 对应资源 | `DENY` | `404 NOT_FOUND_OR_NOT_VISIBLE` | P01-02 §6.6/§10.1 | **新增**：空 `department` 集合绝不代表 `UNRESTRICTED` |
| `P04-A33` | 有效多角色映射 | `{employee, manager} / finance` | `manager+hr` Scope（`HR-008`） | `ALLOW` | — | L-007 D-03 | **新增**：非 `admin` 多角色同维度 OR 正向验证 |
| `P04-A34` | 有效多部门映射 | `employee / {tech, finance}` | `tech` Scope（`DEP-001`） | `ALLOW` | — | L-007 D-03 | **新增**：非 `admin` 多部门同维度 OR 正向验证 |
| `P04-A35` | Topic 含 `tech` 与 `admin-dept` 来源（交集为空） | 任意有构建 capability 主体 | `API-04` / `API-07` 构建或发布 | `DENY` | 拒绝发布（契约/门禁错误） | L-007 D-03；§4.4 | **新增**：空交集 Wiki 必须拒绝构建/发布 |
| `P04-A36` | 假设存在空交集状态或部分来源失权 | 任意非 `admin` Principal | `API-08` / `API-09` 读取该 Wiki | `DENY` | `404 NOT_FOUND_OR_NOT_VISIBLE` 或 `423` | L-007 D-03；§4.4 | **新增**：空交集 Wiki 必须拒绝读取 |
| `P04-A37` | Wiki 已发布后，撤销某来源文档的读取权限 | 原有权 Principal | `API-08` / `API-09` 查询该 Wiki | `DENY` | `423 RESOURCE_NOT_READY` 或 `404` | P01-02 §1.8/§6.6；D-11 | **新增**：来源权限撤销后已发布 Wiki 立即不可服务 |
| `P04-A38` | 认证上下文为 `employee / finance` | 客户端提交覆盖 `principal` 参数/Header | 任意 API | `DENY` / 拒绝覆盖 | `400 VALIDATION_ERROR` 或服务端忽略并按真实 Principal 鉴权 | P01-02 §10.1 L198 | **新增**：禁止客户端伪造 `principal` |
| `P04-A39` | 认证上下文为 `employee / finance` | 客户端提交 `role=hr` 参数/Header | `DEP-002`（`hr` Scope） | `DENY` | `400`/`404`（不按客户端 `role` 放行） | P01-02 §10.1 L198 | **新增**：禁止客户端伪造 `role` |
| `P04-A40` | 认证上下文为 `employee / finance` | 客户端提交 `department=tech` 参数/Header | `DEP-001`（`tech` Scope） | `DENY` | `400`/`404`（不按客户端 `department` 放行） | P01-02 §10.1 L198 | **新增**：禁止客户端伪造 `department` |
| `P04-A41` | 认证上下文为 `employee / finance` | 客户端提交 `access_scope=all` 参数/Header | `DEP-002`（`hr` Scope） | `DENY` | `400`/`404`（不按客户端 `access_scope` 放行） | P01-02 §10.1 L198 | **新增**：禁止客户端伪造 `access_scope` |
| `P04-A42` | 同一 `DEP-002` 对 `employee/finance` 元数据可见但正文不可见 | `employee / finance` | `API-09`（缺正文权）vs `API-18`（假设可见对象缺操作权） | `DENY` | 无正文权 `404 NOT_FOUND_OR_NOT_VISIBLE`；可见但缺操作权 `403 ACCESS_DENIED` | P01-02 §10.1 L203；`WP04-D07B` | **新增**：验证 404 vs 403 对象可见性分层防枚举 |

### 8.1 Wiki 交集规则示例

- `all ∩ hr = hr`；
- `all ∩ tech = tech`；
- `manager+hr ∩ tech = role [manager, hr] AND department [tech]`；
- `tech ∩ admin-dept = 空集`：**交集为空集时，必须拒绝发布（API-04/07）与读取（API-08/09）**，不得以任何降级或公开方式提供服务；
- 任一来源 Scope 无法解析或权限状态不完整时，整个 Wiki 资源拒绝服务（fail closed）。

交集运算只用于表达候选范围；具体 Manifest 序列化和 hash 仍遵循冻结契约，不在本文件另造算法。

---

## 9. 负责人待决事项登记表（P2-05 重构）

在以下 10 项决策获负责人明确书面批准前：不创建任何授权配置、不写入 `PolicyDefinition`/`PolicyBinding`、不发放 `CapabilityGrant`、不启用受限路径，也不改变 P01-02 / P01-03 / WP-03 基线。

### WP04-D01A｜内容维护主体与跨部门文档可达性（解决 P1-01）

- **问题描述**：V0.1 将 `API-01～05/18/20` 唯一绑定 `hr/hr` 会与 `tech`、`tech+admin-dept`、`admin-dept` 正文读取门禁形成死锁。需确定内容维护职责的候选映射方式。
- **候选方案**：
  - **方案 A**：按文档所属部门建立内容维护职责（各部门内维护者维护本部门 Scope 文档）；
  - **方案 B**：建立负责人单独指定的受控跨部门内容维护主体；
  - **方案 C**：暂仅开放 `hr/hr` 维护 `all`/`hr`/`manager+hr`，部门受限文档维护路径保持关闭。
- **各方案影响**：方案 A 无需新机制且严格隔离部门正文，但跨部门来源 Wiki 需双部门映射或配合方案 B；方案 B 可贯通全语料与跨部门 Wiki，但增大受控主体的跨部门正文读取面；方案 C 最保守但会导致 `DEP-001`、`LC-002`、`AT-003`、`DEP-003` 无法构建。
- **推荐方案及理由（候选）**：推荐 **方案 A**（对跨部门组合 Wiki 辅以受控双部门映射），兼顾部门隔离与最小权限，不新增额外业务身份。
- **前置依赖**：P01-02 `lab:document:read-content` 冻结门禁；P01-03 六种 AccessScope 矩阵。
- **影响的 API、AccessScope 和角色**：`API-01～05`、`API-18`、`API-20`；`tech`、`tech+admin-dept`、`admin-dept`；`hr` / `manager` / `employee`。
- **未决前默认安全状态**：涉及 `tech`、`tech+admin-dept`、`admin-dept` 的内容维护与 Wiki 构建路径保持 **暂不启用（DENY）**。

### WP04-D01B｜内容维护与审核角色重叠及 API-06 独立性（解决 P1-02）

- **问题描述**：`hr/hr` 若同时落在维护组与审核组，则拥有 `API-04` 与 `API-06` 两项 capability。需确认如何落实维护与审核分离。
- **候选方案**：
  - **方案 A**：允许同一角色组拥有两类 capability，但在所有审核/发布 API（`API-06/15/16/19/21`）严格执行实例级 `actor != creator`（无单人流程例外）；
  - **方案 B**：将内容维护主体与审核/发布主体拆分为互不重叠的 `Principal` 映射组。
- **各方案影响**：方案 A 人员配置灵活但依赖实例级事务校验（已由冻结契约强制）；方案 B 职责分离更彻底但要求至少两套独立非重合人员账号。
- **推荐方案及理由（候选）**：推荐 **方案 A**（因冻结契约与 WP-03 V0.3 已强制要求 `API-06/15/16/19/21` 实例级 `actor != creator` 且无单人例外）。
- **前置依赖**：L-008；WP-03 V0.3 `API-06` 独立性条款；`WP04-D01A`。
- **影响的 API、AccessScope 和角色**：`API-04～07`、`API-15～16`、`API-18～21`；`hr`、`manager`。
- **未决前默认安全状态**：默认不授予任何角色维护或审核 capability；任何实现均不得省略 `API-06 reviewer != Build creator`。

### WP04-D02｜`admin` 对非正文管理类 API 与管理平面的权限边界（解决 P1-03）

- **问题描述**：D-02 仅规定 `admin` 不因管理员身份自动获得正文读取权，但未裁定 `admin` 是否可执行非正文管理类操作（`API-01` 导入、`API-03` 撤回、`API-14` 管理元数据）或仅限独立管理平面接口。
- **候选方案**：
  - **方案 A**：将 `admin` 排除在全部 `API-01～API-21` 之外，管理能力仅由未来独立管理平面接口承载（不自创 capability 名称）；
  - **方案 B**：允许 `admin` 仅执行不读取正文的 `API-01`、`API-03` 及 `API-14` 脱敏管理元数据（仍禁止 `lab:document:read-content` 与正文接口）；
  - **方案 C**：仅开放 `admin` 读取 `API-14` 管理元数据，禁止 `API-01`、`API-03` 及所有业务写接口。
- **各方案影响**：方案 A 隔离最彻底，但需后续另行设计管理导入/撤回入口；方案 B 允许管理员履行系统初始化导入与安全撤回，但扩大 `API-01/03` 暴露面；方案 C 折中。
- **推荐方案及理由（候选）**：推荐 **方案 A** 作为保守安全基线（直至独立管理接口设计完成）。
- **前置依赖**：L-007 D-02；WP-03 V0.3 `D-RELEASE-01`。
- **影响的 API、AccessScope 和角色**：`API-01`、`API-03`、`API-14` 及全部正文接口；`admin`。
- **未决前默认安全状态**：`admin` 不授予 `lab:document:read-content` 及 `API-01～API-21` 任何操作 capability（默认 `DENY`）。

### WP04-D03｜`hr` AccessScope 语义（`role-only` vs `role+department`）

- **问题描述**：V0.3 矩阵中 `hr` Scope（`DEP-002`）说明为“仅人事人员”，需确认是否额外限定 `department=hr`。
- **候选方案**：
  - **方案 A**：`role=[hr]`、`department=UNRESTRICTED`（与 `manager+hr` 的角色维度解释一致）；
  - **方案 B**：`role=[hr]` 且 `department=[hr]`（双重限制）。
- **各方案影响**：方案 A 允许调任或挂靠其他部门的 `hr` 角色读取 `DEP-002`；方案 B 更严格，排除非 `hr` 部门的 `hr` 角色。
- **推荐方案及理由（候选）**：推荐 **方案 A**（与 V0.3 `ACCESS_SCOPE_MATRIX.md` 的 `manager+hr` 角色维语义保持一致）。
- **前置依赖**：P01-03 `ACCESS_SCOPE_MATRIX.md`；L-007 D-03。
- **影响的 API、AccessScope 和角色**：`hr` Scope（`DEP-002`）；`API-04～09`、`API-15～21`；`hr`。
- **未决前默认安全状态**：未批准前保持候选标记，不写入 `PolicyDefinition`。

### WP04-D04｜`manager / hr 审核与发布候选` 是否允许跨部门及多来源 Wiki 处理

- **问题描述**：V0.1 建议 `manager / hr 审核与发布候选` 使用 `department=UNRESTRICTED`，需裁定其审核/发布能力是否可跨部门。
- **候选方案**：
  - **方案 A**：`role=[manager, hr]`、`department=UNRESTRICTED`，受资源级 `lab:document:read-content` 约束（因此对 `tech`/`admin-dept` 文档仍无法越权读取）；
  - **方案 B**：审核/发布严格限制在本部门内（`department` 必须命中来源所属部门），且跨部门多来源 Wiki 仅允许具备交集/双部门映射的审核人操作。
- **各方案影响**：方案 A 对 `all`/`hr`/`manager+hr` 类文档可跨部门审核；方案 B 防止部门主管跨部门审核通用文档，但对跨部门来源 Wiki 要求更高映射条件。
- **推荐方案及理由（候选）**：推荐 **方案 A**（因资源级 `lab:document:read-content` 已能阻止跨部门读取 `tech`/`admin-dept` 受限文档）。
- **前置依赖**：L-008；`WP04-D01B`。
- **影响的 API、AccessScope 和角色**：`API-06`、`API-07`、`API-15`、`API-16`、`API-19`、`API-21`；全部 Scope；`manager`、`hr`。
- **未决前默认安全状态**：不向任何角色授予审核/发布 capability。

### WP04-D05｜受控研究操作员与 `evaluator` 身份定义

- **问题描述**：`API-11～13` 与 `API-17` 不属于四类普通业务角色，需确定其 Principal 来源、启用/撤销责任与场景绑定机制。
- **候选方案**：
  - **方案 A**：作为独立受控实验 Principal 在 `PrincipalMappingDomain` 中单独注册并受 `approvedScenarioId`/Run 边界约束；
  - **方案 B**：在 `WP-09` 正式隔离方案批准前，彻底关闭 `API-11～13` 与 `API-17` 映射。
- **各方案影响**：方案 A 支持后续检索层实验（`API-08/11～13`）；方案 B 延后全部实验记录接口。
- **推荐方案及理由（候选）**：推荐 **方案 A**（将 `API-11～13` 与 `API-17` 隔离在独立受控 Principal 域内，不与普通 `employee/manager/hr` 混同）。
- **前置依赖**：WP-03 `D-RELEASE-01`、`C-QUERY-RUN`；WP-09 隔离方案。
- **影响的 API、AccessScope 和角色**：`API-11～13`、`API-17`；受控研究操作员、`evaluator`。
- **未决前默认安全状态**：保持 `PENDING_OWNER_DECISION`，不自动授予任何基准角色。

### WP04-D06｜`API-10` QA 生成能力状态确认（继承已批准决策）

- **问题描述**：确认 `API-10`（`lab:qa:execute`）在角色矩阵中的处理状态（本项非 WP-04 新提案，系继承 L-007 `D-14` 与 WP-03 `D-API10-01`）。
- **候选方案**：
  - **方案 A（继承已批准状态）**：继续保持关闭，不分配给任何角色，直至生成层、模型、预算与数据传输边界另行获批；
  - **方案 B**：另行发起生成层专项审批（超出 WP-04 范围）。
- **各方案影响**：方案 A 严格遵守先检索后生成原则，零外部付费/模型泄露风险；方案 B 需先完成检索基线验证。
- **推荐方案及理由（候选）**：推荐 **方案 A**（严格继承已批准的 L-007 `D-14` 与 WP-03 `D-API10-01`）。
- **前置依赖**：L-007 `D-14`；WP-03 `D-API10-01`。
- **影响的 API、AccessScope 和角色**：`API-10`；全部角色。
- **未决前默认安全状态**：**已禁用（`423 RESOURCE_NOT_READY` 候选响应，零模型调用）**。

### WP04-D07A｜`API-14` 元数据字段白名单与 `access_scope` 口径统一（解决 P2-02）

- **问题描述**：WP-03 V0.3 `API-14` 禁止返回 ACL 细节，而 P01-03 矩阵将 `access_scope`/`status`/`expiry_date` 列为拒答测试可读元数据；同时 `doc_id`/`category`/`department` 尚待核准。
- **候选方案**：
  - **方案 A**：`API-14` 仅返回 WP-03 V0.3 候选字段（`logicalDocumentId`、`documentVersionId`、`versionLabel`、`title`[未过滤时]、`status`、公开时间字段），不返回 `access_scope`、`category`、`department`；
  - **方案 B**：在方案 A 基础上增加脱敏后的 `access_scope`（仅范围代码如 `hr`/`tech`，不含绑定细节）及 `expiry_date`/`category`/`department`。
- **各方案影响**：方案 A 最安全、无 ACL 信息外泄；方案 B 便于前端展示拒答说明，但略增元数据可见面。
- **推荐方案及理由（候选）**：推荐 **方案 A**（优先与已采用的 WP-03 V0.3 保持严格一致）。
- **前置依赖**：WP-03 V0.3 `API-14`；P01-03 `ACCESS_SCOPE_MATRIX.md` L68。
- **影响的 API、AccessScope 和角色**：`API-14`；全部 Scope；`employee`、`manager`、`hr`（及 `D02` 裁定后的 `admin`）。
- **未决前默认安全状态**：不返回 `access_scope`、ACL 细节、路径及未核准字段。

### WP04-D07B｜`metadata_visibility` 与 `body_visibility` 的 404/403 防枚举分层（解决 P2-02）

- **问题描述**：当对象仅元数据可见、但正文不可见且调用者缺少操作 capability 时，需明确接口应返回 `404` 还是 `403`。
- **候选方案**：
  - **方案 A**：所有正文读与依赖正文的写接口（`API-04～09`、`API-15～21`）均以 `body_visibility` 作为对象可见性前置门禁，不具备正文读取权即返回 `404 NOT_FOUND_OR_NOT_VISIBLE`；仅元数据操作（`API-03`、`API-14`）以 `metadata_visibility` 判定；
  - **方案 B**：统一以 `metadata_visibility` 判定对象存在性，有元数据权但缺正文权或操作权一律返回 `403 ACCESS_DENIED`。
- **各方案影响**：方案 A 彻底防止通过 `403` 探测受限文档 ID 是否存在；方案 B 可能暴露高密级文档 ID 的存在性（资源枚举风险）。
- **推荐方案及理由（候选）**：推荐 **方案 A**（符合 P01-02 §10.1 防资源枚举原则）。
- **前置依赖**：P01-02 `P01_MINIMAL_API_CONTRACT_V0.2.7_PATCH.md` §10.1 L203。
- **影响的 API、AccessScope 和角色**：`API-03～09`、`API-14～21`；全部角色。
- **未决前默认安全状态**：对无正文读取权的受限文档返回 `404 NOT_FOUND_OR_NOT_VISIBLE`。

### WP04-D08｜同一 Principal 同时映射 `admin` 与普通业务角色的规则（解决 P1-03）

- **问题描述**：当 `PrincipalMappingDomain` 中某 Principal 同时出现 `admin` 与 `employee/manager/hr` 时，D-02 边界与 D-03 同维 OR 语义存在交叉。
- **候选方案（互斥三选一）**：
  - **方案 A（静态禁止共存）**：在 `PrincipalMappingDomain` 写入/变更阶段作为映射不变量禁止 `admin` 与 `employee/manager/hr` 同时映射到同一 Principal；任何包含混合角色的写入请求直接拒绝并保持旧映射或 fail closed，历史存量冲突数据在清理前拒绝授权。
  - **方案 B（允许共存，严格遵守 D-03）**：允许在同一 Principal 共存，授权求值严格执行 D-03 同维 OR、跨维 AND；`admin` 自身不在正文 `allow-set` 中，因此仅其持有的合法普通角色（如 `employee`）按对应 Scope 生效，不引入额外拒绝规则。
  - **方案 C（版本化 `DENY-override`）**：在授权求值器中引入显式拒绝优先级（只要含 `admin` 即覆盖其他角色拒绝正文）。**注意：本方案构成对已冻结 D-03 纯 allow-set 模型的契约变更，必须另行提出 P01-02 版本化变更并获批，不得在 WP-04/P02 中直接实施。**
- **各方案影响**：方案 A 在源头杜绝角色混用且不改变 D-03 求值器；方案 B 完全兼容 D-03 且支持兼职场景，但需接受管理员账号可凭另一业务角色读文；方案 C 需修改冻结契约。
- **推荐方案及理由（候选）**：推荐 **方案 A**（静态禁止 `admin` 与业务角色混用，既守住 `ORG-001 §3.2`“admin 仅用于系统维护，不得用于日常业务操作”，又无需修改 D-03 冻结求值语义）。
- **前置依赖**：L-007 D-02/D-03；`ORG-001 §3.2`。
- **影响的 API、AccessScope 和角色**：`PrincipalMappingDomain`、全部 `AccessScope`、`API-01～21`；`admin` 与普通业务角色。
- **未决前默认安全状态**：在负责人裁定前，**不启用**同时包含 `admin` 与普通业务角色的映射配置（fail closed）。

---

## 10. 风险与未解决问题

1. **P1-01 跨部门维护与 Wiki 构建依赖 `WP04-D01A` 裁定**：在负责人批准方案 A/B/C 前，部门受限文档（`DEP-001`、`LC-002`、`AT-003`、`DEP-003`）的维护与 Wiki 构建路径保持暂不启用。
2. **`admin` 管理平面与 `API-01/03/14` 边界依赖 `WP04-D02` 与 `WP04-D08` 裁定**：未决前不分配 `admin` 对 `API-01～21` 的任何操作 capability。
3. **跨部门 `manager / hr` 审核授权依赖 `WP04-D04` 裁定**。
4. **WP-03 既有关口仍约束 WP-04**：`D-RELEASE-01`、`O01`、`F-06`、`O09`、`C-WIKI-REVIEW`、`D-API03-01`、`D-API04-01/02`、`C-QUERY-RUN` 及 WP-09 `restricted_external_vault` 未获批前，相关 API 路径仍保持门禁关闭。
5. **并发撤销与失效链尚未经数据库实测**：§7.3 完整继承了 P01-02 锁序与失效语义，但真实 MySQL 锁等待、死锁重试与双向核对均未运行。
6. **正式 OA 隔离**：本文件全部角色、部门、Scope 与 capability 候选仅适用于 `OA-Knowledge-Lab`，不得复用为正式 OA RBAC 配置。

---

## 11. 版本、实施和测试状态

- 本文件为 **WP-04 候选规格 V0.2**。
- V0.1 历史文件（`P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.1.md`、`WP-04_V0.1_CANDIDATE_DELIVERY_REPORT.md`、`WP-04_ANTIGRAVITY_INDEPENDENT_REVIEW_V0.1.md`）均未修改。
- P01-02 V0.2.7 冻结文件未修改。
- P01-03 V0.3-R2 数据集、AccessScope Matrix、Manifest、Gold 和历史文件未修改。
- WP-01、WP-02、WP-03 文件未修改。
- 未新增 API 路径、capability 名称、角色值、部门值、数据库表/列或业务状态。
- 未执行数据库连接、DDL/DML、Java/前端代码开发、HTTP 测试或并发测试。
- 第 8 节 42 个测试场景（`P04-A01～P04-A42`）均为设计规格，状态全部为 **`Not Run`**。
- 具体角色授权须负责人逐项裁定第 9 节 `WP04-D01A`～`WP04-D08` 后才能进入后续实现；本文件不构成 P02 授权。
