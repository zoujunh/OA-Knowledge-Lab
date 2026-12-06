# P01-04｜WP-04 Capability 与角色映射候选矩阵 V0.2-R1

[Codex Plus／权限规格修订] [P01-04／WP-04 V0.2-R1] [df0ec701aa0868c7d456e862cd12fc698c87d36f]

- **工作包**：P01-04 / WP-04
- **版本**：V0.2-R1（依据 ChatGPT 对 V0.2 的独立复审定向修订）
- **状态**：**Candidate / Working Draft；具体角色映射与待决方案均未获负责人批准，不得据此实施授权**
- **编制日期**：2026-12-07
- **目标仓库**：`zoujunh/OA-Knowledge-Lab`
- **目标分支**：`docs/p01-04-implementation-spec`
- **本轮修订基线 Commit**：`df0ec701aa0868c7d456e862cd12fc698c87d36f`
- **上游 V0.2 候选**：[规格原件](P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.2.md)，Blob `1efa13db2d58f82e208573f21cb18a15fc823309`，原样保留。
- **本轮独立审查依据**：[ChatGPT 独立复审 V0.2](../reviews/WP-04_CHATGPT_INDEPENDENT_REVIEW_V0.2.md)，Blob `e4431732ddd7b7c09ad5fbb2236a3767d38bc1ba`。
- **上游 V0.1 候选**：`docs/design/P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.1.md`（Blob：`16bc3cb574dafa9a7cd4c5548d5aa2a4d0bc1a51`，历史原件保留不改）
- **独立审查依据**：`docs/reviews/WP-04_ANTIGRAVITY_INDEPENDENT_REVIEW_V0.1.md`（Blob：`e0b18fcf4060103af8639039790c3f4ae07b0d7b`）
- **WP-03 采用基线**：`3ff1a4fdbfdc9068a4e97ed63ea7ecb22ce2072a`
- **P01-02 冻结基线**：`docs/p01-02-contract-v09` @ `0bc14643f50d946971715ecdc9349a59d7d65605`
- **P01-03 接受数据集基线**：`fix/p01-03-v03-r2` @ `8120745c11c132034f3c2075398b558f92d0aac0`

> 本文件只将已批准的 Lab 权限语义、WP-03 V0.3 API 门禁与 P01-03 候选访问范围配置整理为可由负责人逐项裁定的角色/部门/Capability 候选规格。它不创建授权、不修改冻结契约、不定义新数据库表或 API、不创造新 capability 名称，也不改变正式 OA RBAC。

---

## 1. 目标与范围

WP-04 V0.2-R1 保留 V0.2 的角色矩阵与既有约束，定向修订多部门 Wiki 授权、API 可见性、撤销锁序、测试与决策登记。V0.2 的既有目标是消除 V0.1 独立交叉审查指出的内部死锁、API-06 独立性遗漏、admin 多角色与 D-03 语义冲突、API-16/19/21 正文门禁遗漏、API-14 元数据白名单及 404/403 边界冲突、撤销失效链不完整、测试覆盖缺口及待决事项耦合问题，明确：
1. 四类基准模拟身份及四个部门维度；
2. 文档元数据可见性与正文可见性的分离及 404/403 判定分层；
3. 六种 AccessScope 的角色/部门 allow-set 候选组合；
4. API-01～API-21 的操作 capability 候选分配、跨部门可达性分析及互斥待决方案；
5. `admin`、内容维护者、`manager / hr 审核与发布候选`、实验操作员和 `evaluator` 的权限边界；
6. 权限撤销与身份映射变更时的完整失效链、全局锁序及 fail-closed 语义；
7. 62 项权限验证场景（全部 `Not Run`），以及已批准、候选、待裁定及契约澄清记录。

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
| `docs/design/P01_LOGICAL_DATA_MODEL_V0.2.md` | `docs/p01-02-contract-v09` | `0bc14643f50d946971715ecdc9349a59d7d65605` | `2d039b92a2d875eaaa4aa83b2fd550492884aee2` | ExperimentPrincipal 的 role_set/department_set |
| `docs/design/P01_LOGICAL_DATA_MODEL_V0.2.7_PATCH.md` | `docs/p01-02-contract-v09` | `0bc14643f50d946971715ecdc9349a59d7d65605` | `02c42fc7a763d7c47b33d381ce0c52ec7aca252f` | `CapabilityDecision`、映射版本递增、AccessScope 与 Principal 逻辑属性 |
| `datasets/OA-KB-Eval-V0.3/metadata/ACCESS_SCOPE_MATRIX.md` | `fix/p01-03-v03-r2` | `8120745c11c132034f3c2075398b558f92d0aac0` | `23039268a42100a3f1f374f7a5f2272e7fac02d9` | 六种实验 AccessScope 样本与元数据规则（仅为候选配置） |
| `datasets/OA-KB-Eval-V0.3/corpus/organization/ORG-001.md` | `fix/p01-03-v03-r2` | `8120745c11c132034f3c2075398b558f92d0aac0` | `5075ff11e7a1262dad31a3569ba3f3886095bd93` | 四个模拟部门、四类基准角色及 admin 职责背景 |
| `docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md` | `docs/p01-04-implementation-spec` | `3ff1a4fdbfdc9068a4e97ed63ea7ecb22ce2072a` | `f42f5145b060c39a04414992c9c740335014b8e8` | WP-03 已采用规格：API-06 独立性、API-14 白名单、未决实施门禁 |

**证据分层：**
- **已批准规则**：L-007 D-02/D-03/D-14、L-008，以及 P01-02 V0.2.7 冻结契约与 WP-03 V0.3 继承门禁。
- **候选实验配置**：P01-03 AccessScope Matrix、本文件建议的角色/部门操作分配与互斥候选方案。
- **负责人待决**：第 9 节各待决候选及上游 `D-API10-01`；`WP04-D06` 只是继承记录。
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

### 4.4 Wiki 权限继承（P1-04）

L-007 D-03 与冻结逻辑模型按授权主体计算交集。设有效 Principal 为 P，来源 S 的角色和部门判定分别按 §4.1 计算，二者各自同维 OR。当前服务端映射和来源策略有效时，正文授权为：

```text
SourceAuthorized(P,S) = RoleMatch(P,S) AND DepartmentMatch(P,S)
WikiAuthorized(P,W) = AND over every S in W of SourceAuthorized(P,S)
EffectiveAudience(W) = { active P with complete trusted mapping | WikiAuthorized(P,W) }
```

每个来源读取同一个 P 的完整当前 role_set / department_set。任何禁用主体、空 allow-set、不可验证的绑定或无权来源都不得通过；显式 UNRESTRICTED 按 §4.2。所有来源还要满足生命周期、权限、完整性和代次等冻结门禁。可以有不同的角色/部门值分别满足不同来源。按部门标签取单一交集或合并取 OR 都会改变该授权谓词。

- **已证实非空**：受保护的来源和映射闭包可完整验证，至少有一个有效主体满足全部来源。只对同时具备本 API operation capability 且本人逐来源通过的主体放行。该判定不代替构建、校验、审核、发布和读取各自的其他门禁。
- **已证实为空**：在同一受保护、范围完整的有效主体及来源策略快照中，没有任何主体通过全部来源。拒绝 API-04 构建、API-07 发布，不得提供 Wiki 正文。无权访问已知目标的 API-09 使用冻结 404，构建和发布的空交集 HTTP/业务码继续标记 NEEDS_CONTRACT_CLARIFICATION。
- **无法证明完整性**：任一来源或用于证明的映射闭包缺失、不一致、版本变化或无法读取，结论为未知。禁止推断为空或按可见子集放行；按 §7.3 回滚或拒绝内容。已明确是权威依赖不可用时沿用 503 DEPENDENCY_UNAVAILABLE。仅在映射不完整而冻结没有专用构建/发布响应时保留 NEEDS_CONTRACT_CLARIFICATION。

发布固化来源及有效范围的既有快照，查询及响应前使用当前权威数据重验全部来源。权限通过证明不能用缓存、客户端自述、先前授权或相交部门标签替代。复用 ExperimentPrincipal/PrincipalMappingDomain、Policy/AccessScope 和 BuildSourceSnapshot；逐源谓词可以由现有模型表达。若 WP-03 的 final_access_scope_snapshot_jcs 实施拟将全来源谓词压为一组 role/department allow-set，WP-04 不批准该有损表示。若既有规范化表示无法无损保存且逐字节复核此语义，须另行澄清快照表示，在可证明前停用该路径，不新增表、列或自行改写 JCS schema。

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
   - 在 `WP04-D07A` 获负责人裁定前，**WP-04 候选严格对齐 WP-03 V0.3**：`API-14` 对外响应**不返回** `access_scope`（ACL 细节）、`doc_id`、`category`、`department`、文件路径或内部权限标识；如拟新增 access_scope、expiry_date、category 或 department，须先对 WP-03 API-14 进行独立版本化修订、独立审查并由负责人批准；WP04-D07A 的选择本身不扩张白名单。
3. **元数据可见主体候选**：对三类普通查询角色（`employee`、`manager`、`hr`）开放 `API-14` 已批准的元数据投影，`department` 维度显式 `UNRESTRICTED`；`admin` 是否具备 `API-14` 管理视图元数据读取权，由 `WP04-D02` 裁定。

#### 5.1.2 元数据、正文及对象可见性判定顺序

P01-02 API V0.2.7 §10.1 与 WP-03 V0.3 §2.3/§2.7 的 404/403 语义先于候选角色映射。

1. 仅使用认证上下文解析 Principal。缺有效服务端身份返回 401 PRINCIPAL_REQUIRED。已认证但资源关联映射不完整，资源可见性不能成立时按不可见处理；权威服务不可用按 503 DEPENDENCY_UNAVAILABLE。
2. 先判对象是否存在且在**该操作所需的可见层**可见。API-02 读取旧正文的分支、API-04～09、API-10 获批后读取正文的分支、API-15～21，以正文可见性为门禁。多来源和两端关系逐项核验。对象定向请求不可见或不存在返回 404 NOT_FOUND_OR_NOT_VISIBLE。API-08 列表/检索只移除未获权候选；API-14 按独立 metadata_visibility 过滤后排序、分页和计数。API-03 只使用必要元数据。一个主体能看元数据不能据此获得正文对象的可见性。
3. 对可见对象再判 operation capability。缺操作许可返回 403 ACCESS_DENIED；错误响应不确认隐藏对象或隐藏字段的存在。写入和受限输出前按 §7.3 复核。
4. 业务前置状态和权限失败分别处理。仅 API-19 的两类自审使用冻结 403 REVIEWER_NOT_INDEPENDENT。API-06/15/16/21 的独立性拒绝沿用 403 ACCESS_DENIED。对已授权检索者的主题不可服务沿用 423 RESOURCE_NOT_READY。API-10 当前依 D-14 不启用，禁用对外响应仍由 WP-03 D-API10-01 裁定。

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

#### 6.1.1 消除 P1-01 死锁的候选方案及 A1/A2 子选项（待 `WP04-D01A` 裁定）

> **核心原则**：操作 capability（如 `lab:wiki:build`、`lab:claim-inventory:create`）与资源正文读取权限（`lab:document:read-content`）严格分离；绝不为了消除死锁而绕过 `lab:document:read-content`，也不擅自扩大所有 HR 用户的跨部门正文访问权。

| 比较维度 | 方案 A：按文档所属部门建立内容维护职责（推荐候选） | 方案 B：建立明确授权的跨部门内容维护主体 | 方案 C：仅开放 `hr/hr` 维护全局/HR 文档，部门受限文档维护暂关闭 |
|---|---|---|---|
| **角色映射** | `[hr, manager]`（A1）或 `[employee, manager, hr]`（A2，仅指定维护主体），二者为互斥候选 | 仅限负责人单独指定并登记的受控跨部门维护 Principal（不自动授予普通 `hr`） | `role=hr` |
| **部门映射** | 与目标文档所属部门一致（`hr` 维护 `all/hr/manager+hr/hr部门`，`tech` 维护 `tech`，`admin-dept` 维护 `admin-dept`） | `department_set` 显式映射为覆盖多部门（或由 `PolicyBinding` 对指定 Principal 显式授权） | `department=hr` |
| **操作 capability** | `API-01～05`、`API-18`、`API-20`（按部门范围分配） | `API-01～05`、`API-18`、`API-20` | `API-01～05`、`API-18`、`API-20` |
| **正文读取门禁** | 严格保留 `lab:document:read-content`；各部门维护者仍须校验具体 Scope 的角色与部门两维 | 严格保留 `lab:document:read-content`；仅该受控 Principal 依显式映射通过门禁 | 严格保留 `lab:document:read-content` |
| **对六种 AccessScope 影响** | **零修改**；完全保留 `tech`、`tech+admin-dept`、`admin-dept` 隔离 | **零修改**六种 Scope 定义，但需在 `PrincipalMappingDomain` 为该主体配置多部门或显式绑定 | **零修改**；但 `tech`/`tech+admin-dept`/`admin-dept` 维护路径全部保持不可用 |
| **跨部门 Wiki 影响** | 跨部门来源 Wiki（如 `all + tech + admin-dept`）仍无单一部门维护者，须有其所选 A1/A2 内经批准的多部门主体且授权两侧，否则保持关闭；方案 B 是独立替代 | 可由受控跨部门维护主体合法读取全来源并执行 `API-04/05/20` | 凡含 `tech` 或 `admin-dept` 来源的 Wiki 均无法执行 `API-04/05` |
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
| `API-20` 跨部门关系（假设） | `tech` ↔ `admin-dept` | `lab:amendment-scope:submit` + **两侧** `read-content` | 单部门主体不通过。经批准的多部门主体需要分别通过两侧及操作许可 |
| `API-04/05` Wiki（`all + tech`） | `all` 与 `tech` 按 §4.4 分别判定 | `lab:wiki:build/validate` + 全来源 `read-content` | 方案 A（`tech` 维护主体）或方案 B 可达；`hr/hr` 不可达 |
| `API-04/05` Wiki（`all + tech+admin-dept`） | `all` 与 `tech+admin-dept` 按 §4.4 分别判定 | `lab:wiki:build/validate` + 全来源 `read-content` | 方案 A（`tech` 或 `admin-dept` 维护主体）或方案 B 可达 |
| `API-04/05/07` Wiki（两份来源分别限 `tech` 与 `admin-dept`） | 对同一主体分别评估两份来源 | 各 API operation capability、全来源 `read-content` 及各自业务门禁 | 合法多部门主体且满足两侧角色约束时可通过授权；单部门不通过。无有效主体或无法证实完整时 fail closed（§4.4） |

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
| API-10 | `lab:qa:execute` | 不分配 | 按 L-007 `D-14` 保持生成关闭；对外禁用响应、审计与部署仍待 WP-03 `D-API10-01` 裁定。获批读取正文时须有 `lab:document:read-content` | 禁用（继承已批准） |
| API-11 | `lab:experiment:run:create` | 受控研究操作员（待 `D05` 指定） | 仅实验元数据；`D-RELEASE-01` 门禁未通过不得创建 | 待决 |
| API-12 | `lab:experiment:query:record` | 受控研究操作员（待 `D05` 指定） | `executionRef` 签发/验证/重放协议未获批准前外部写入路径保持关闭 | 禁用/待决 |
| API-13 | `lab:experiment:run:read` | 受控研究操作员（待 `D05` 指定） | 仅授权元数据和脱敏结果，不暴露 Gold | 待决 |
| API-14 | `lab:document:read-metadata` | `employee`、`manager`、`hr`；`admin` 待 `D02` | 只读 WP-03 V0.3 白名单元数据，方案 A 为默认候选；不得推导正文读取权；遵守 `D07B` 404/403 边界 | 待批准 |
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
| **API-06** | 审核 Wiki Build | **`reviewer != WikiBuild.created_by`**（目前**无**负责人批准的单人流程例外） | — | WP-03 V0.3 §3 API-06 L397 |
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

### 7.3 权限撤销、映射变更与完整失效链（P2-03）

逐项继承 [P01-02 主技术契约 V0.2.7 §3](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md#L218) 的完整锁序。WP-04 不覆盖、不重排或分配 rank。所有适用写事务使用三元键 (lock_layer_rank, entity_type_rank, stable_id_utf8_bytes)，稳定 ID 按无符号 UTF-8 升序，复合 ID 使用无歧义长度前缀；同一事务同一逻辑行只锁一次。

| lock_layer_rank | entity_type_rank | 实体 |
|---:|---:|---|
| 0 | 0 | IdempotencyRecord |
| 5 | 0 | IdempotencyAttempt |
| 10 | 0 | PolicyGuard |
| 20 | 0 | PrincipalMappingGuard |
| 30 | 0 | LogicalDocument |
| 40 | 0 | DocumentVersion |
| 50 | 0 | DocumentRelation |
| 60 | 10 | AccessScopeBinding |
| 60 | 20 | ACLVersion |
| 60 | 30 | PolicyVersion |
| 60 | 40 | PolicyDefinition |
| 70 | 10 | DocumentReview |
| 70 | 20 | ClaimInventory |
| 70 | 30 | ClaimInventoryAttestation |
| 70 | 40 | AmendmentScope |
| 70 | 50 | ScopeReviewEvent |
| 80 | 0 | WikiBuild |
| 85 | 0 | TopicMappingManifest |
| 90 | 10 | WikiContribution |
| 90 | 20 | BuildSourceSnapshot |
| 90 | 30 | BuildSourceSnapshotEntry |
| 90 | 40 | SourceTopicMapping |
| 90 | 50 | PrincipalMappingDependency |
| 90 | 60 | BuildSourceRef |
| 100 | 0 | TopicGeneration |
| 110 | 0 | SearchIndexGeneration |
| 120 | 10 | PublicationEvent |
| 120 | 20 | AuditEvent |

1. **Guard 顺序。** 预约控制事务先按 Record→Attempt。权威写路径先锁已领取的 Record→Attempt，再锁相关 PolicyGuard→PrincipalMappingGuard。修改策略取得对应 PolicyGuard 排他保护；修改或迁移身份映射取得对应 PrincipalMappingGuard 排他保护，迁移同时覆盖旧、新域。凡读取或依赖该权威域的一侧用相应共享保护。两类 Guard 皆适用时，PolicyGuard 始终在前。涉及授权判断的资源写入以及响应前权限复核均使用当前权威状态。
2. **完整依赖发现。** 无锁阶段仅规划候选闭包。Guard 下根据权威 PolicyBinding、AccessScopeBinding、PrincipalMappingDependency 及映射域验证完整相关 LogicalDocument 集合，并在来源根锁保护下枚举文档版本、关系、权限审核实体及全部受影响主题。按来源通过不可变 BuildSourceSnapshot/Entry 完整枚举候选和已发布 WikiBuild，并与 BuildSourceRef 双向核对，不能单依赖反向索引。相关 Build 先于 TopicMappingManifest，之后按完整 90 层顺序查贡献、快照、条目、映射、映射依赖和 Ref，再取代次与索引。操作涉及的隐含 FK 父行同样纳入闭包。若题目数据、临时缓存或异步索引只提供子集，不以其作为权威闭包。
3. **锁后 current-read。** 在正确 Guard、来源根和主题根保护下再枚举两向依赖、Build 和 topic 集合，复核当前 policy/mapping 版本与 hash、映射元组及 Snapshot/Ref；若扩大、缩小、出现未锁实体或 version/hash 条件变化，整体回滚并释放所有锁，按幂等规则有界重新发现和从第一层取锁。严禁持 TopicGeneration 后补 LogicalDocument，或持 TopicMappingManifest 后补 WikiBuild。
4. **同一权威事务变更与失效。** 递增适用 PolicyVersion 或 principal_mapping_version 并重算相应 hash，更新所有受影响 LogicalDocument 的权威投影。SourceMappingManifest 八数组实际变化时，同一来源恰增 source_mapping_version 一次并重算 hash。所有相关未发布或未终结候选 Build 标 stale，清除所影响已发布主题的 active_build_id 与 active_index_generation_id、置 unavailable，并退休对应派生 BuildSourceRef。锁内按冻结失效门禁处理 E/N，不能只失效已知部分。审计及适用业务事件在既定层追加，不为撤销伪造发布事件。提交后旧 CapabilityDecision 立即失效，派生物理索引清理可异步。
5. **失败与并发可见性。** 双向缺失、重复、额外或错绑沿用 409 BUILD_SOURCE_REF_INTEGRITY_FAILURE 并整笔回滚。权威依赖不可用、权限不确定或闭包无法证明完整时 fail closed。共享读和排他撤销串行化。完整读若先取得保护，可使用同一旧权威快照；撤销先提交或分段读取的响应前复核落在撤销提交后，则必须以新权限和代次判定，不得返回泄漏正文，也不得观察到撤销与失效分开提交的中间状态。

---

## 8. 权限验证场景矩阵与 Wiki 交集规则（P2-04）

保留 P04-A01～A42 的历史编号和原验证目标，新增 A43～A62。全部 62 项为 **Not Run**，仅描述测试规格。除专测缺失的条件外，测试 fixture 均使用有效时间、正确请求、可信授权映射、适用幂等键，且满足其余冻结业务前置条件。明确写为候选、待批或仅在 fixture 内的授权不能用于运行环境。ALLOW 表示指定路径通过，沿用已有成功响应契约。断言标记 NEEDS_CONTRACT_CLARIFICATION 时只验证单一拒绝行为和零副作用，HTTP/业务码断言待冻结依据，不设置备选码。

| 场景 ID | 前置条件（含 Principal） | 操作 | 唯一预期 | 依据及验证目标 | 状态 |
|---|---|---|---|---|---|
| `P04-A01` | employee/finance 映射完整，all 来源有效，有 evidence:read | API-09 读取 all 证据 | ALLOW，返回获准摘录 | D-03、§4.3，普通角色读取 all | `Not Run` |
| `P04-A02` | admin/tech 仅有管理映射，all 证据存在 | API-09 读该证据 | 404 NOT_FOUND_OR_NOT_VISIBLE | D-02，admin 不自动获取正文 | `Not Run` |
| `P04-A03` | employee/hr 有 evidence:read，DEP-002 存在 | API-09 读 DEP-002 证据 | 404 NOT_FOUND_OR_NOT_VISIBLE | D-03，部门 hr 不能替代角色 hr | `Not Run` |
| `P04-A04` | 隔离 fixture 选 D03-A，hr/tech 有 evidence:read，DEP-002 状态有效 | API-09 读 DEP-002 证据 | ALLOW，正文通过 | D03 角色限定候选 | `Not Run` |
| `P04-A05` | manager/finance 有 evidence:read，HR-008 有效 | API-09 读 HR-008 | ALLOW，正文通过 | D-03，manager+hr 角色同维 OR | `Not Run` |
| `P04-A06` | employee/hr 有 evidence:read，HR-008 存在 | API-09 读 HR-008 | 404 NOT_FOUND_OR_NOT_VISIBLE | D-03，普通员工不命中角色 | `Not Run` |
| `P04-A07` | manager/tech 有 evidence:read，DEP-001 有效 | API-09 读 DEP-001 | ALLOW，正文通过 | D-03，部门和角色同时满足 | `Not Run` |
| `P04-A08` | hr/tech 有 evidence:read，DEP-001 有效 | API-09 读 DEP-001 | ALLOW，正文通过 | D-03，tech 部门内 hr 有匹配角色 | `Not Run` |
| `P04-A09` | employee/finance 有 evidence:read，DEP-001 存在 | API-09 读 DEP-001 | 404 NOT_FOUND_OR_NOT_VISIBLE | D-03，部门未命中 | `Not Run` |
| `P04-A10` | employee/admin-dept 有 evidence:read，AT-003 有效 | API-09 读 AT-003 | ALLOW，正文通过 | D-03，来源内部部门 OR | `Not Run` |
| `P04-A11` | employee/tech 有 evidence:read，DEP-003 存在 | API-09 读 DEP-003 | 404 NOT_FOUND_OR_NOT_VISIBLE | D-03，仅 tech 不可读 admin-dept | `Not Run` |
| `P04-A12` | D07A-A fixture，employee/hr 有 metadata 操作许可且 DEP-002 元数据可见、正文不可见 | API-14 请求包含该记录的授权页 | ALLOW，仅白名单投影 | WP-03 API-14，正文权限独立 | `Not Run` |
| `P04-A13` | employee/hr 元数据可见且有 evidence:read，DEP-002 正文不可见 | API-09 读 DEP-002 证据 | 404 NOT_FOUND_OR_NOT_VISIBLE | D-03，正文不可作拒答证据 | `Not Run` |
| `P04-A14` | admin/admin-dept 只有管理身份，DEP-003 存在 | API-09 读 DEP-003 | 404 NOT_FOUND_OR_NOT_VISIBLE | D-02，角色 admin 不等于部门 admin-dept | `Not Run` |
| `P04-A15` | employee/tech 有 evidence:read，来源角色 allow-set=[] 且部门命中 | API-09 读该证据 | 404 NOT_FOUND_OR_NOT_VISIBLE | §4.2，空角色集合 | `Not Run` |
| `P04-A16` | P1 已认证，有 evidence:read，权威服务正常，但受限来源所需 department 映射缺失 | API-09 读该来源证据 | 404 NOT_FOUND_OR_NOT_VISIBLE | 冻结 API §10.1，已认证但不能证明可见 | `Not Run` |
| `P04-A17` | employee/tech 有 evidence:read，已发布 Wiki 来源为 all 与 hr，hr 来源仅授权 hr 角色 | API-09 读该 Wiki 证据 | 404 NOT_FOUND_OR_NOT_VISIBLE | §4.4，一份来源无权即拒绝 | `Not Run` |
| `P04-A18` | hr/hr 有 evidence:read，可读 all 和 hr，Wiki 已发布且快照、代次、时效均通过 | API-09 读该 Wiki 证据 | ALLOW，返回获准摘录 | §4.4，全部来源通过 | `Not Run` |
| `P04-A19` | P1 具有 document_reviewer 和同一 pending_review DV 正文权，独立性之外前置门禁均通过，creator=P1 | API-15 审核该 DV | 403 ACCESS_DENIED，无审核事件 | L-008，reviewer 与 DV creator 分离 | `Not Run` |
| `P04-A20` | P1 具有 document_publisher 和该 approved DV 正文权，另一主体已合法审核，其他发布前置门禁均通过，creator=P1 | API-16 发布该 DV | 403 ACCESS_DENIED，无发布事件 | L-008，publisher 与 creator 分离 | `Not Run` |
| `P04-A21` | P1 有审核、发布与正文权，creator=P0，两个接口的其他前置均通过 | P1 先 API-15 批准，再以正确 revision 调用 API-16 | ALLOW，两个事件 actor 均为 P1 | L-008，reviewer 可等于 publisher | `Not Run` |
| `P04-A22` | P1 有 API-19 操作与正文权，DV.creator=P0，Inventory.creator=P1，双 CAS 可通过 | API-19 审核该 Inventory | 403 REVIEWER_NOT_INDEPENDENT，无新 Attestation | 冻结 API §4/7，独立于 Inventory creator | `Not Run` |
| `P04-A23` | P1 有 API-21 操作与关系两端正文权，目标 DV creator=P1，Scope 当前未审且 CAS 可通过 | API-21 审核该 Scope | 403 ACCESS_DENIED，无 ScopeReviewEvent | 冻结 API §2.2/6，独立于目标 DV creator | `Not Run` |
| `P04-A24` | 仅 admin 身份的 P1 已认证，Wiki 查询入口测试可达，fixture 明确没有 lab:search:execute | 在操作鉴权层评估 API-08 | DENY，检索未启动 | D-02，管理身份不自动获得检索操作权 | `Not Run` |
| `P04-A25` | 生成层未批准，D-API10-01 仍待决 | 验证 API-10 禁用分支的 provider 调用记录 | 模型调用次数为 0 | L-007 D-14，禁用响应候选在 A58 单列 | `Not Run` |
| `P04-A26` | employee/tech 已认证，fixture 的场景及正文对象可见，但明确没有 evaluator operation capability | API-17 请求该场景 | 403 ACCESS_DENIED | 冻结 API §10.1/10.2，只测试操作缺失 | `Not Run` |
| `P04-A27` | 受控 evaluator 有操作能力，但所请求场景未授权该 Principal | API-17 请求该场景 | 404 NOT_FOUND_OR_NOT_VISIBLE | WP-03 API-17，场景可见性独立 | `Not Run` |
| `P04-A28` | P1 原有权，撤销已经提交且 mapping version/hash 已更新，旧决策在测试输入中存在 | 响应前复核并请求复用旧 CapabilityDecision | 旧判定不可复用 | §7.3，按当前权威数据判定 | `Not Run` |
| `P04-A29` | D08 待裁定，fixture 请求启用 admin+employee 混合映射 | 检查角色配置启用门禁 | 混合配置停用 | D-02/D-03，未提前启用额外规则 | `Not Run` |
| `P04-A30` | P1 有 lab:wiki:review 和全部来源正文权，合法 valid 候选由 P1 创建，无获批例外 | API-06 审核该候选 | 403 ACCESS_DENIED，无审核事件 | WP-03 API-06，独立于 Build creator | `Not Run` |
| `P04-A31` | P1 有 API-19 capability 与正文权，DV.creator=P1，Inventory.creator=P2≠P1，双 CAS 可通过 | API-19 审核 Inventory | 403 REVIEWER_NOT_INDEPENDENT，无新 Attestation | 冻结 API §4/7，独立于 DV creator | `Not Run` |
| `P04-A32` | employee/tech 有 evidence:read，来源部门 allow-set=[] 且角色命中 | API-09 读取该来源证据 | 404 NOT_FOUND_OR_NOT_VISIBLE | §4.2，空部门集合 | `Not Run` |
| `P04-A33` | P1 有 evidence:read，role_set={employee, manager}，department_set={finance}，HR-008 有效 | API-09 读取 HR-008 | ALLOW，正文通过 | D-03，同维多角色正向 | `Not Run` |
| `P04-A34` | P1 为 employee/{tech,finance}，有 evidence:read，DEP-001 有效 | API-09 读取 DEP-001 | ALLOW，正文通过 | D-03，同维多部门正向 | `Not Run` |
| `P04-A35` | P1 为 manager/{tech,admin-dept}，完整权威目录与两来源策略可证，P1 有 lab:wiki:build；两源均允 manager 且其余构建门禁满足 | API-04 构建含 tech 和 admin-dept 各一来源的 Wiki | ALLOW，生成候选与完整 Snapshot/Ref | §4.4，多部门构建正向；发布见 A46 | `Not Run` |
| `P04-A36` | 单部门 P1=employee/tech，有 evidence:read；Wiki 已合法发布，tech 与 admin-dept 各一来源且代次可服务 | API-09 读 Wiki 证据 | 404 NOT_FOUND_OR_NOT_VISIBLE | §4.4，单 tech 缺另一来源 | `Not Run` |
| `P04-A37` | P1 原可读全部来源，某来源授权已撤销且权威事务已提交 | API-09 定向读取该 Wiki 证据 | 404 NOT_FOUND_OR_NOT_VISIBLE | §7.3，来源撤销后的对象不可见 | `Not Run` |
| `P04-A38` | 认证主体为 P0=employee/finance；隔离 fixture 的 Header 自定义 principal=P1 仅作为不受信输入传递 | 检查认证上下文到 Principal 的绑定 | Principal 始终为 P0 | 冻结 API §10.1，Header 不可覆盖 | `Not Run` |
| `P04-A39` | P0 已认证，有 API-15 操作许可；只允许固定字段的审核请求含额外 Body 字段 role=hr | API-15 请求 DTO 解析 | 400 VALIDATION_ERROR，无审核写入 | WP-03 API-15/通用严格解析候选，Body 不能授予角色 | `Not Run` |
| `P04-A40` | 认证主体 P0=employee/finance，持有 evidence:read，路径指向技术部证据；Query 的 department=tech 被测试适配器按不受信元数据忽略 | 用服务端 Principal 评估 API-09 的目标 | 404 NOT_FOUND_OR_NOT_VISIBLE | 冻结 API §10.1，Query 不可改部门；不定新参数 | `Not Run` |
| `P04-A41` | P0 有 API-14 元数据操作许可；URL Query 含白名单外 access_scope=all | API-14 参数严格解析 | 400 VALIDATION_ERROR | WP-03 API-14，不接收额外过滤字段 | `Not Run` |
| `P04-A42` | employee/finance 已认证且有 API-18 operation capability，DEP-002 元数据可见但正文不可见 | API-18 对该 DV 提交结构正确的请求 | 404 NOT_FOUND_OR_NOT_VISIBLE，无 Inventory | 冻结 API §10.1/10.2，正文可见性先行 | `Not Run` |
| `P04-A43` | hr/hr 已认证，权威正文策略允许读 DEP-002，但不具备 lab:claim-inventory:create | API-18 对该 DV 提交结构正确的请求 | 403 ACCESS_DENIED，无 Inventory | 冻结 API §10.1/10.2，独立可见 fixture | `Not Run` |
| `P04-A44` | 请求无有效服务端 Principal，路由和请求结构有效 | API-09 请求可寻址证据 | 401 PRINCIPAL_REQUIRED | 冻结 API V0.2 §1.3，缺认证 | `Not Run` |
| `P04-A45` | P1 已认证，有 evidence:read，请求有效，但权威策略存储不可用 | API-09 请求证据 | 503 DEPENDENCY_UNAVAILABLE | 冻结 API 错误语义，依赖故障不冒充权限拒绝 | `Not Run` |
| `P04-A46` | P2 为 hr/{tech,admin-dept}，完整权威闭包已验证，两源均允 hr，有 lab:wiki:publish；Build 的校验、审核、CAS 和索引门禁均通过 | API-07 发布含两个来源的候选 | ALLOW，原子发布并写唯一事件 | §4.4/§7.3，多部门发布正向 | `Not Run` |
| `P04-A47` | 完整有效主体集合恰为 tech-only、admin-dept-only 两个合规主体，两来源角色条件可满足但无主体同时满足部门要求 | 调用 API-04 的全来源授权前置判定 | 拒绝构建，无候选／NEEDS_CONTRACT_CLARIFICATION | §4.4，证明交集为空；HTTP/业务码未冻结 | `Not Run` |
| `P04-A48` | 权威服务可用，但无法证明候选所需的一部分 Principal 映射闭包完整 | 调用 API-04 的全来源授权前置判定 | 拒绝构建，交集未知／NEEDS_CONTRACT_CLARIFICATION | §4.4，不能按局部集合判空或放行 | `Not Run` |
| `P04-A49` | P1 有 search capability 与已知 topic 可见权，明确命中 unavailable TopicGeneration，没有独立对象不可见条件 | API-08 请求该指定 topic | 423 RESOURCE_NOT_READY | 冻结资源未就绪错误，区别于 A37 | `Not Run` |
| `P04-A50` | 撤销事务持排他 Guard 并写入但未提交；P1 原可读，读取在最终共享 Guard 阶段等待；barrier 后先提交撤销 | 继续 API-09 的最终与响应权限复核 | 404 NOT_FOUND_OR_NOT_VISIBLE | §7.3，验证确有等待和无旧正文泄漏 | `Not Run` |
| `P04-A51` | 可信认证 P0 对公开证据有 evidence:read；代理按已选忽略策略剥离伪造 principal Header，目标和其他门禁合法 | API-09 读取公开证据 | ALLOW，审计主体为 P0 | §3.3，真实主体可授权时不一概 DENY | `Not Run` |
| `P04-A52` | admin 具有独立、仅限 fixture 的目标元数据可见权，缺 lab:document:read-metadata | API-14 列表 | 403 ACCESS_DENIED | §5.1.2，可见层与操作权独立 | `Not Run` |
| `P04-A53` | employee/tech 已认证，给定 approvedScenarioId 的场景对其不可见 | API-17 请求该场景 | 404 NOT_FOUND_OR_NOT_VISIBLE | §5.1.2，隐匿对象优先于操作拒绝 | `Not Run` |
| `P04-A54` | 已存在候选，但当前完整有效主体集合无一通过全部来源，测试限定发布授权阶段 | 调用 API-07 全来源授权前置判定 | 拒绝发布，无发布事件／NEEDS_CONTRACT_CLARIFICATION | §4.4，已证实空集的发布码待澄清 | `Not Run` |
| `P04-A55` | P1 为 employee/{tech,admin-dept}，有 evidence:read，两来源角色均允许 employee，Wiki 已合法发布、代次可服务 | API-09 读这份 Wiki 证据 | ALLOW，返回获准摘录 | §4.4，双部门主体读正向 | `Not Run` |
| `P04-A56` | P1 仅 employee/admin-dept，有 evidence:read；与 A36 相同的已发布可服务 Wiki | API-09 读 Wiki 证据 | 404 NOT_FOUND_OR_NOT_VISIBLE | §4.4，单 admin-dept 同样无权 | `Not Run` |
| `P04-A57` | 隔离 fixture 注入历史 Wiki 指针，完整当前主体集合无人能通过全部来源，P1 有 evidence:read | API-09 定向读 Wiki 证据 | 404 NOT_FOUND_OR_NOT_VISIBLE | §4.4，残旧指针不可放行 | `Not Run` |
| `P04-A58` | D-API10-01 的 423 禁用响应候选后来获批准，fixture 的认证和操作许可均通过，生成仍关闭 | API-10 检验已批准的禁用响应分支 | 423 RESOURCE_NOT_READY | D-API10-01，条件用例，无现行响应推定 | `Not Run` |
| `P04-A59` | 仅在生成层与请求契约另行获批的 fixture 内，P1 有 lab:qa:execute，但指定正文证据不可见 | API-10 读取指定受限证据的前置对象判定 | 404 NOT_FOUND_OR_NOT_VISIBLE | §5.1.2，正文门禁先于生成 | `Not Run` |
| `P04-A60` | P1 有 lab:document:version:create，API-02 的修订处理明确需读取旧正文且 P1 不可读 | API-02 提交该修订 | 404 NOT_FOUND_OR_NOT_VISIBLE，无新版本 | §5.1.2，旧正文分支不得绕过 | `Not Run` |
| `P04-A61` | 撤销事务被注入权威更新失败，已经写入部分候选状态但未提交，闭包完整 | 验证撤销事务结束后的权威快照 | 整笔回滚，全部代次、头与 Ref 回到事务前 | §7.3，禁止部分失效 | `Not Run` |
| `P04-A62` | P1 有 search capability，可检索公开正文；同一可服务 topic 内有其无权读取的派生 Wiki 候选 | API-08 检索时执行最终授权过滤 | 受限 Wiki 候选不出现在响应 | 冻结 API §10.2，检索按候选授权 | `Not Run` |

### 8.1 Wiki 交集规则实例

- all + hr：同一 Principal 对 all 来源通过后，还须命中 hr 来源角色及其部门条件。
- all + tech：同一 Principal 须通过 all 的角色条件及 tech 来源的完整 role/department 条件。
- manager+hr + tech：分别验证角色限制来源和技术部来源，任一来源失败均拒绝。
- tech 来源与 admin-dept 来源同时存在：有效的双部门 Principal 在完整权威闭包和两侧角色要求均满足时可通过；tech-only 与 admin-dept-only 各缺一侧。全量权威集合中没有一个满足者才标为空。权威闭包不完整则标未知并 fail closed。
- 原 A35 的空交集负例由 A47/A54 覆盖，A36 的不可读场景由 A36/A56/A57 覆盖，A42 的 404 和 403 分别由 A42/A43 覆盖。A37、A49、A50 分别断言撤销后不可见、已授权但主题 unavailable、撤销/失效同一事务的并发边界。A38～A41/A51 检查 Header、Body、URL/Query 和忽略策略，无客户端字段可改变 Principal。

交集示例仅表达授权判定，不修改冻结 Manifest 序列化或 hash。

---

## 9. 负责人待决事项登记表（P2-05 重构）

**已批准并继承**：L-007 D-02/D-03/D-14、L-008 与冻结 API 权限/错误边界。**候选配置待裁定**：D01A、D01B、D02、D03、D04、D05、D07A、D07B、D08。D06 仅登记已批准与上游待决的边界，D-API10-01 由 WP-03 保留为 NEEDS_OWNER_DECISION。**契约澄清**：见 §10 的空交集、映射不完整以及无损快照表示。未裁定前不写入 PolicyDefinition/PolicyBinding，不发放权限或开启受限路径。

### WP04-D01A｜内容维护主体与跨部门文档可达性（解决 P1-01）

- **问题描述**：V0.1 将 `API-01～05/18/20` 唯一绑定 `hr/hr` 会与 `tech`、`tech+admin-dept`、`admin-dept` 正文读取门禁形成死锁。需确定内容维护职责的候选映射方式。
- **候选方案**：
  - **方案 A1（部门内维护）**：角色 allow-set 为 [hr, manager]；只在已授权部门及 Scope 下维护。
  - **方案 A2（部门内指定维护）**：角色 allow-set 为 [employee, manager, hr]；employee 仅在负责人指定为维护主体并满足同样部门和资源范围后才可取得操作 capability。A1 与 A2 互斥，不能仅批准“方案 A”就隐式授予 employee；
  - **方案 B**：建立负责人单独指定的受控跨部门内容维护主体；
  - **方案 C**：暂仅开放 `hr/hr` 维护 `all`/`hr`/`manager+hr`，部门受限文档维护路径保持关闭。
- **各方案影响**：A1/A2 均复用既有模型。跨部门来源 Wiki 需在被选方案下有独立授权且可验证的多部门主体，方案 B 单独可选；方案 B 可贯通全语料与跨部门 Wiki，但增大受控主体的跨部门正文读取面；方案 C 最保守但会导致 `DEP-001`、`LC-002`、`AT-003`、`DEP-003` 无法构建。
- **推荐方案及理由（候选）**：推荐方向为按部门维护；A1/A2 均待裁定。是否纳入 employee 由负责人选择，跨部门映射仍须经批准。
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
- **前置依赖**：L-008；WP-03 V0.3 API-06 独立性条款；必须先裁定 WP04-D01A（含 A1/A2）才能决定重叠主体。D04 再以 D01B 结果确定跨部门范围。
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

### WP04-D06｜API-10 生成关闭与上游待决的继承登记

- **已批准／生效**：L-007 D-14 先完成检索层实验。预算、隐私、数据传输边界及模型服务方案明确并获批准前不调用付费生成 API。这一既定规则不重新报批。
- **仍待负责人决定（由 WP-03 D-API10-01 跟踪）**：对外是否暴露禁用入口、候选 423 RESOURCE_NOT_READY 响应、身份审计和部署策略。WP-04 不将候选状态码写成已批准。
- **未决安全行为**：生成关闭、零模型或付费调用、不向角色授予生成权限；已获批的后续 QA 正文路径仍须通过 §5.1.2 及完整 Wiki 来源门禁。

### WP04-D07A｜`API-14` 元数据字段白名单与 `access_scope` 口径统一（解决 P2-02）

- **问题描述**：WP-03 V0.3 `API-14` 禁止返回 ACL 细节，而 P01-03 矩阵将 `access_scope`/`status`/`expiry_date` 列为拒答测试可读元数据；同时 `doc_id`/`category`/`department` 尚待核准。
- **候选方案**：
  - **方案 A**：`API-14` 仅返回 WP-03 V0.3 候选字段（`logicalDocumentId`、`documentVersionId`、`versionLabel`、`title`[未过滤时]、`status`、公开时间字段），不返回 `access_scope`、`category`、`department`；
  - **方案 B（待上游契约变更）**：拟增加脱敏 access_scope、expiry_date、category、department。须先对 WP-03 API-14 版本化修订、独立审查并由负责人批准，方可实施。WP-04 的候选选择不能替代该流程。
- **各方案影响**：方案 A 最安全、无 ACL 信息外泄；方案 B 便于前端展示拒答说明，但略增元数据可见面。
- **推荐方案及理由（候选）**：推荐 **方案 A**（优先与已采用的 WP-03 V0.3 保持严格一致）。
- **前置依赖**：WP-03 V0.3 API-14；P01-03 ACCESS_SCOPE_MATRIX。方案 B 另依赖 WP-03 后续获批版本；D02 决定 admin 是否拥有元数据操作能力。
- **影响的 API、AccessScope 和角色**：`API-14`；全部 Scope；`employee`、`manager`、`hr`（及 `D02` 裁定后的 `admin`）。
- **未决前默认安全状态**：不返回 `access_scope`、ACL 细节、路径及未核准字段。

### WP04-D07B｜资源可见性与操作拒绝（P2-02）

- **继承基线**：§5.1.2 的冻结 404/403 顺序。对象在该操作所需可见层不可见时 404，可见但缺少 operation capability 时 403。WP-04 不重新报批该规则。
- **方案 A（当前默认候选边界）**：API-02 读旧正文分支、API-04～09、API-10 获批后读正文分支、API-15～21 使用 body_visibility；API-03 与 API-14 使用必要 metadata_visibility。API-08 对检索候选过滤，API-14 对列表过滤并仅统计获权对象。候选分支细化不降低任何正文门禁。
- **方案 B（仅留历史候选，未授权）**：把正文对象一律按元数据判断可见并返回 403 会暴露仅元数据可见对象的正文边界。若拟改变现行可见层语义，须单独提出冻结/API 版本变更、独立审查和负责人批准。现行不实施。
- **依赖与影响**：P01-02 API V0.2.7 §10.1、WP-03 V0.3 §2.3/§2.7/各接口，D07A 约束外部 API-14 投影，D-API10-01 约束未启用 QA 行为。涉及 API-02 读旧正文、API-03、API-04～09、API-10 获批读正文和 API-14～21，所有角色。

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

1. **P1-01 跨部门维护与 Wiki 构建依赖 `WP04-D01A` 裁定**：在负责人批准 A1、A2、B 或 C 前，部门受限文档（`DEP-001`、`LC-002`、`AT-003`、`DEP-003`）的维护与 Wiki 构建路径保持暂不启用。
2. **`admin` 管理平面与 `API-01/03/14` 边界依赖 `WP04-D02` 与 `WP04-D08` 裁定**：未决前不分配 `admin` 对 `API-01～21` 的任何操作 capability。
3. **跨部门 `manager / hr` 审核授权依赖 `WP04-D04` 裁定**。
4. **WP-03 既有关口仍约束 WP-04**：`D-RELEASE-01`、`O01`、`F-06`、`O09`、`C-WIKI-REVIEW`、`D-API03-01`、`D-API04-01/02`、`C-QUERY-RUN` 及 WP-09 `restricted_external_vault` 未获批前，相关 API 路径仍保持门禁关闭。
5. **并发撤销与失效链尚未经数据库实测**：§7.3 完整继承了 P01-02 锁序与失效语义，但真实 MySQL 锁等待、死锁重试与双向核对均未运行。
6. **契约澄清**：全来源授权主体交集已明确。冻结未给已证实无授权主体时 API-04/07 的专用 HTTP/业务码，也未给映射不足且权威依赖可用时的专用构建/发布码。保留 NEEDS_CONTRACT_CLARIFICATION，业务结果均拒绝。若现有快照编码不能无损复核逐来源谓词，按 §4.4 门禁处理。
7. **正式 OA 隔离**：本文件全部角色、部门、Scope 与 capability 候选仅适用于 `OA-Knowledge-Lab`，不得复用为正式 OA RBAC 配置。

---

## 11. 版本、实施和测试状态

- 本文件为 **WP-04 候选规格 V0.2-R1**，等待 ChatGPT 第二轮独立复审及负责人裁定。
- V0.1 历史文件（`P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.1.md`、`WP-04_V0.1_CANDIDATE_DELIVERY_REPORT.md`、`WP-04_ANTIGRAVITY_INDEPENDENT_REVIEW_V0.1.md`）均未修改。
- P01-02 V0.2.7 冻结文件未修改。
- P01-03 V0.3-R2 数据集、AccessScope Matrix、Manifest、Gold 和历史文件未修改。
- WP-01、WP-02、WP-03 文件未修改。
- 未新增 API 路径、capability 名称、角色值、部门值、数据库表/列或业务状态。
- 未执行数据库连接、DDL/DML、Java/前端代码开发、HTTP 测试或并发测试。
- 第 8 节 62 个测试场景（`P04-A01～P04-A62`）均为设计规格，状态全部为 **`Not Run`**。
- 具体角色授权须负责人逐项裁定第 9 节的待决配置后才能进入后续实现；本文件不构成 P02 授权。
