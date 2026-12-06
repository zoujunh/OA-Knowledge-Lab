# P01-04｜WP-04 Capability 与角色映射候选矩阵 V0.1

- 工作包：P01-04 / WP-04
- 版本：V0.1
- 状态：**Candidate / Working Draft；具体角色映射未获负责人批准，不得据此实施授权**
- 编制日期：2026-12-07
- 目标仓库：zoujunh/OA-Knowledge-Lab
- 目标分支：docs/p01-04-implementation-spec
- 本工作包基线：WP-03 V0.3 @ 3ff1a4fdbfdc9068a4e97ed63ea7ecb22ce2072a
- P01-02 冻结基线：docs/p01-02-contract-v09 @ 0bc14643f50d946971715ecdc9349a59d7d65605
- P01-03 接受数据集基线：fix/p01-03-v03-r2 @ 8120745c11c132034f3c2075398b558f92d0aac0

> 本文件只将已批准的 Lab 权限语义与 P01-03 候选访问范围配置整理为角色/部门/Capability 候选矩阵。它不创建授权、不修改冻结契约、不定义新数据库表或 API，也不改变正式 OA RBAC。

---

## 1. 目标与范围

WP-04 的目标是为 OA Knowledge Lab 形成一份可供负责人审批的角色—部门—Capability 候选矩阵，明确：
1. 四类基准模拟身份及部门维度；
2. 文档元数据可见性与正文可见性的分离；
3. AccessScope 的角色/部门 allow-set 组合；
4. API-01～API-21 的操作 capability 候选责任分配；
5. admin、内容维护者、审核/发布者、实验操作员和 evaluator 的权限边界；
6. 撤销、身份映射变化和策略变化时的 fail-closed 语义；
7. 待负责人明确批准的角色映射和例外事项。

### 1.1 本工作包不做什么

- 不修改正式 OA 的 admin / manager / hr / employee RBAC。
- 不把 P01-03 的候选 AccessScope Matrix 当作正式 OA 授权制度。
- 不把候选角色映射写入 PolicyDefinition 或 PrincipalMappingDomain。
- 不创建、修改或删除 AccessScopeBinding、PolicyBinding、PolicyVersion、PolicyDefinition、PrincipalMappingDomain 等权威数据。
- 不创建独立、可变的 CapabilityGrant 表。
- 不新增 capability 标识、API 路径、请求字段、角色枚举或部门枚举。
- 不执行 DDL/DML，不连接数据库，不实现权限代码，不执行真实权限测试。
- 不将本文件中的候选分配描述为已批准授权。

---

## 2. 规范性依据与证据等级

| 来源 | 固定身份 | 本文件使用方式 |
|---|---|---|
| P01-04 任务书 | docs/tasks/P01-04_IMPLEMENTATION_SPEC.md，Blob e763ca24585c06482a571f45ba35d35c90913a4f | WP-04 范围、责任和禁止事项 |
| L-007 / D-02、D-03 | docs/DECISIONS.md，Blob 1130e846141e3b6d7c904097a7a8964a84c34537；P01_02_OWNER_DECISIONS_V1.0.md，Blob 0801407e80b793c3394b5c99e178d227610afcbc | admin 管理边界、角色/部门组合和默认拒绝 |
| L-008 | docs/DECISIONS.md，Blob 1130e846141e3b6d7c904097a7a8964a84c34537 | Raw DocumentVersion reviewer/publisher 职责分离 |
| P01-02 API 冻结补丁 | P01_MINIMAL_API_CONTRACT_V0.2.7_PATCH.md，Blob 8481b36c53f5fc12aca29c0e8535796a7fdfad7d | API-01～API-21 operation capability 与通用权限原则 |
| P01-02 技术契约补丁 | P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md，Blob adfdf96931238f8e0c4e924982dac55841eb90a4 | CapabilityGrant 权威来源、CapabilityDecision、撤销串行化 |
| P01-02 逻辑模型补丁 | P01_LOGICAL_DATA_MODEL_V0.2.7_PATCH.md，Blob 02c42fc7a763d7c47b33d381ce0c52ec7aca252f | AccessScope 与 Principal 逻辑属性 |
| P01-03 访问范围矩阵 | datasets/OA-KB-Eval-V0.3/metadata/ACCESS_SCOPE_MATRIX.md，Blob 23039268a42100a3f1f374f7a5f2272e7fac02d9 | 文档级实验访问范围样本；仅为候选配置 |
| P01-03 组织架构语料 | datasets/OA-KB-Eval-V0.3/corpus/organization/ORG-001.md，Blob 5075ff11e7a1262dad31a3569ba3f3886095bd93 | 四个模拟部门、角色含义与 admin 职责背景 |
| WP-03 已采用版本 | P01_API_IMPLEMENTATION_MATRIX_V0.3.md，Blob f42f5145b060c39a04414992c9c740335014b8e8 | API 实施路径和待决门禁，不重新定义 API |

**证据分层：**
- 已批准规则：L-007 D-02/D-03、L-008，以及 P01-02 V0.2.7 冻结契约。
- 候选实验配置：P01-03 AccessScope Matrix、本文建议的角色操作分配。
- 负责人待决：本文第 9 节事项。
- 未验证：任何运行时授权结果、撤销并发行为和数据库实现。

---

## 3. 主体、角色与部门维度

### 3.1 四类基准角色

| role 值 | 模拟身份 | 语义来源 | 候选权限定位 |
|---|---|---|---|
| admin | 系统管理员 | ORG-001 §3.2；L-007 D-02 | 仅管理职责；不因 admin 身份自动获得正文读取权 |
| manager | 部门主管 | ORG-001 §2.1～§2.3 | 业务查询；候选审核/发布职责 |
| hr | 人事人员 | ORG-001 §3.3 | 业务查询；候选内容维护职责 |
| employee | 普通员工 | ORG-001 §5.3 | 受范围约束的业务查询 |

上述角色值沿用 Lab 数据集的四类基准身份。本文不增加 role 值。

### 3.2 四个模拟部门

| department 值 | 部门名称 |
|---|---|
| tech | 技术部 |
| hr | 人事部 |
| admin-dept | 行政部 |
| finance | 财务部 |

注意：role=admin 表示系统管理员；department=admin-dept 表示行政部。二者不是同一维度，不得因字符串相似而合并。

### 3.3 Principal 解析

- Principal 必须从服务端认证上下文解析。
- PrincipalMappingDomain 是服务端 role_set / department_set 的权威映射域；客户端不得提交或覆盖 principal、role、department、tenant 或 access_scope。
- 同一 Principal 在同一维度可有多个有效映射值；其合并规则严格遵循 D-03。
- 但 role_set 同时包含 admin 与 employee/manager/hr 时，D-02 的 admin 管理边界与 D-03 的 role OR 语义存在未决交叉；WP04-D08 获批前，候选按映射冲突 fail closed，不得用普通角色值绕过 admin 边界。
- 未知 Principal、disabled Principal、缺少 role/department 必要属性、映射冲突或无法取得完整当前映射时，正文授权默认 DENY。
- 不根据用户名、邮箱后缀、文档发布部门或客户端参数推测 role/department。

---

## 4. 不可变的授权计算规则

以下属于已批准/冻结继承规则，不是本文件的新提案。

### 4.1 维度组合

对某个资源和 capability，分别计算：

- RoleDimension：Principal 当前 role_set 与 PolicyDefinition 对应 role allow-set 的交集是否非空；同一 role 维度多个允许值 OR。
- DepartmentDimension：Principal 当前 department_set 与 PolicyDefinition 对应 department allow-set 的交集是否非空；同一 department 维度多个允许值 OR。
- FinalDecision：RoleDimension AND DepartmentDimension，并同时满足 Principal、PolicyVersion、PolicyDefinition、AccessScopeBinding / PolicyBinding 的有效性和资源级约束。

### 4.2 空集合与无限制

| 配置 | 语义 |
|---|---|
| role allow-set = [] | DENY |
| department allow-set = [] | DENY |
| mode = UNRESTRICTED | 该维度不构成限制；必须显式表达 |
| 未配置、null、无法解析或策略过期 | DENY，不得当作 UNRESTRICTED |
| role 维度命中、department 维度未命中 | DENY |
| department 维度命中、role 维度未命中 | DENY |

不得使用“空数组代表所有人”的隐式约定，也不得用 SQL NULL 混淆空集合与无限制。

### 4.3 元数据与正文分离

- lab:document:read-metadata 只允许读取契约明确列出的元数据字段。
- lab:document:read-content 是独立正文读取门禁。
- 任何正文、Claim、Evidence、Inventory、Section 或 Wiki 内容读取，均必须通过正文读取门禁和对应操作 capability。
- 元数据可见不意味着正文可见；正文不可见时，不得将受限正文、受限 Evidence 或受限 Wiki 内容用作回答或拒答证据。
- admin 不自动获得 lab:document:read-content；本文候选配置将 admin 排除在普通问答正文主体之外。

### 4.4 Wiki 权限继承

Wiki 页面访问范围不得超过其全部有效来源授权范围的交集：
- 逐来源计算当前 Principal 的正文读取决策；
- 发布时计算并固化来源权限快照；
- 查询和响应前重新验证全部来源及当前权限；
- 若来源范围交集为空、权限状态不完整或无法证明交集正确，拒绝发布/读取；
- 不得通过 Wiki 摘要、贡献关系、反向引用或错误信息泄漏受限来源事实。

---

## 5. 文档 AccessScope 候选映射

P01-03 V0.3 的 AccessScope Matrix 使用 all、hr、manager+hr、tech、tech+admin-dept、admin-dept 六种范围。以下将其映射到 role / department 两个独立维度。

### 5.1 统一的 metadata 候选

候选：对三类普通查询角色（employee、manager、hr）开放矩阵所列元数据；department 维度显式 UNRESTRICTED。admin 的管理界面元数据权限不由本矩阵授予，须另行裁定。

P01-03 矩阵明确将 access_scope、status、expiry_date 作为可读元数据；doc_id、title、category、department 等字段虽存在于 Manifest，但是否进入 API-14 对外白名单仍须逐字段核准。不得包含 canonical_text、quote_text、正文片段、Gold、受限 Evidence 或可推断的敏感内容。

### 5.2 六种正文范围映射

| AccessScope 代码 | role allow-set 候选 | department allow-set 候选 | 维度组合 | 解释 |
|---|---|---|---|---|
| all | [employee, manager, hr] | UNRESTRICTED | role AND department | 全部普通查询主体可读；明确排除 admin |
| hr | [hr] | UNRESTRICTED | role AND department | 仅 hr 角色可读；此处 hr 指 role，不是 department |
| manager+hr | [manager, hr] | UNRESTRICTED | role OR；与 department AND | 部门主管或人事人员任一角色可读 |
| tech | [employee, manager, hr] | [tech] | role OR；与 department AND | 技术部员工/主管/人事角色可读 |
| tech+admin-dept | [employee, manager, hr] | [tech, admin-dept] | 两维各自 OR，维度间 AND | 技术部或行政部的非 admin 查询主体可读 |
| admin-dept | [employee, manager, hr] | [admin-dept] | role OR；与 department AND | 行政部的非 admin 查询主体可读 |

**重要解释：**
1. all 不能写成 role=UNRESTRICTED + department=UNRESTRICTED，否则可能把 admin 纳入正文读取；候选使用明确的非 admin role allow-set。
2. hr 按 V0.3 矩阵的“仅人事人员”及 manager+hr 的角色维度解释为 role=hr；不擅自把它改成 department=hr。
3. tech、admin-dept、finance 是部门维度值；admin-dept 不是 admin 角色。
4. tech 范围允许 tech 部门内的 manager/hr 角色读取，符合 V0.3 矩阵“角色不限于普通员工”的说明。
5. 以上映射是对候选实验数据范围的结构化表达；若负责人希望 hr 同时强制 department=hr，须单独裁定，不能在实现时自行改变。

### 5.3 当前数据集范围覆盖

| 数据集范围 | 代表文档 | 期望命中主体 |
|---|---|---|
| all | LC-001、AT-001、ORG-001 | employee / manager / hr，四部门均可 |
| hr | DEP-002 | role=hr；不因仅属于 HR 部门但 role=employee 而自动允许 |
| manager+hr | HR-008、AT-008 | role=manager 或 role=hr |
| tech | DEP-001、LC-002 | department=tech 且 role 属于非 admin 查询角色 |
| tech+admin-dept | AT-003 | department=tech 或 admin-dept，且 role 属于非 admin 查询角色 |
| admin-dept | DEP-003 | department=admin-dept 且 role 属于非 admin 查询角色 |

---

## 6. API-01～API-21 操作 Capability 候选分配

本节中的角色分配是 WP-04 推荐候选，不是 L-007 已批准的具体角色授权。冻结 API 契约只定义 capability 名称和调用约束，不预设角色获得权限。

### 6.1 推荐的最小职责分组

- **普通查询主体**：employee、manager、hr；候选只获得范围受限的元数据/正文读取、Search 和 Evidence Detail。
- **HR 内容维护候选**：role=hr AND department=hr；候选承担 Raw 内容录入/版本维护、Wiki Build/Validate、ClaimInventory 创建和 AmendmentScope 提交。
- **审核/发布候选**：role=[manager, hr]，department 维度 UNRESTRICTED；候选承担 Wiki 审核/发布、Raw 审核/发布、Inventory Attestation 和 AmendmentScope Review，但必须逐资源满足正文读取与 reviewer 独立性约束。
- **admin**：只保留管理职责，不分配 API-01～API-21 的正文读取或业务操作 capability。管理平面 capability 不在冻结 API-01～API-21 矩阵中，本文件不创造名称。
- **研究操作员 / evaluator**：不属于四类基准角色的自动扩展；实验 Run 管理和历史专项评测需负责人明确指定受控 Principal 后才可映射。

### 6.2 API 操作 capability 候选矩阵

| API | 冻结 operation capability | 推荐候选主体 | 额外门禁 / 当前限制 | 候选状态 |
|---|---|---|---|---|
| API-01 | lab:document:import | HR 内容维护候选 | 导入不代表发布；Release member 追加仍受 WP-03 D-RELEASE-01 门禁 | 待批准 |
| API-02 | lab:document:version:create | HR 内容维护候选 | 读取旧正文时另需 lab:document:read-content；Release member 追加受 D-RELEASE-01 门禁 | 待批准 |
| API-03 | document_withdrawer | HR 内容维护候选 | 仅必要元数据；完整失效与 Guard 规则不变 | 待批准 |
| API-04 | lab:wiki:build | HR 内容维护候选 | 对完整来源集合逐一具备 lab:document:read-content；D-API04 与 D-RELEASE 门禁仍有效 | 待批准 |
| API-05 | lab:wiki:validate | HR 内容维护候选 | 必须对 Snapshot 全部来源具备 lab:document:read-content；索引 ready 规则不变 | 待批准 |
| API-06 | lab:wiki:review | manager 或 hr 审核候选 | 对候选全部来源具备正文读取权；缺少任一来源读取权则拒绝，不得裁剪来源集合 | 待批准 |
| API-07 | lab:wiki:publish | manager 或 hr 发布候选 | 全来源正文权限、双 Manifest、CAS、索引和事件门禁全部通过；不得因发布角色扩大来源范围 | 待批准 |
| API-08 | lab:search:execute | employee、manager、hr | 每个实际返回正文候选均单独通过 lab:document:read-content；Run/InputReference 唯一解析门禁不变 | 待批准 |
| API-09 | lab:evidence:read | employee、manager、hr | 同时具备 lab:document:read-content；重新验证 hash、offset、generation | 待批准 |
| API-10 | lab:qa:execute | 不分配 | 生成层尚未获批准；保持关闭，不因角色矩阵而启用 | 禁用 |
| API-11 | lab:experiment:run:create | 受控研究操作员（待指定） | 仅实验元数据；Release 封存状态与 D-RELEASE-01 门禁未通过不得创建 | 待决 |
| API-12 | lab:experiment:query:record | 受控研究操作员（待指定） | executionRef 签发/验证/重放协议未获批准，外部写入路径保持关闭 | 禁用/待决 |
| API-13 | lab:experiment:run:read | 受控研究操作员（待指定） | 仅授权元数据和脱敏结果，不暴露 Gold | 待决 |
| API-14 | lab:document:read-metadata | employee、manager、hr | 只读白名单元数据；不得推导正文读取权；admin 管理元数据权限另行裁定 | 待批准 |
| API-15 | document_reviewer | manager 或 hr 审核候选 | reviewer != DocumentVersion creator；同时具备正文读取权；L-008 | 待批准 |
| API-16 | document_publisher | manager 或 hr 发布候选 | publisher != DocumentVersion creator；reviewer 可以等于 publisher；L-008 | 待批准 |
| API-17 | evaluator | 受控 evaluator Principal（待指定） | 仅 approvedScenarioId 范围；同时具备正文读取权；不自动授予任何基准角色 | 待决 |
| API-18 | lab:claim-inventory:create | HR 内容维护候选 | 绑定不可变 DocumentVersion；同时具备正文读取权 | 待批准 |
| API-19 | lab:claim-inventory:attest | manager 或 hr 审核候选 | reviewer != DocumentVersion creator 且 != inventory creator；current Inventory CAS 不变 | 待批准 |
| API-20 | lab:amendment-scope:submit | HR 内容维护候选 | 对 relation source/target 两侧版本均具备正文读取权 | 待批准 |
| API-21 | lab:amendment-scope:review | manager 或 hr 审核候选 | reviewer != target DocumentVersion creator；reviewer 可等于 publisher；Scope CAS 不变 | 待批准 |

### 6.3 通用正文读取 Capability

lab:document:read-content 不是 API-01～API-21 的替代操作权限，而是正文相关操作的额外门禁。推荐候选主体为 employee、manager、hr，具体可读资源仍按第 5 节 AccessScope 计算。即使 Principal 拥有某个写操作 capability，也不能据此推导其可读取该资源正文。

### 6.4 不得由角色映射绕过的约束

- admin 不因拥有管理职责而自动获得正文读取或业务写 capability。
- lab:qa:execute 在生成层单独批准前不得启用。
- API-17 evaluator 不能只凭角色名称访问所有历史数据，必须受 approvedScenarioId、当前 Principal、配置、输入引用和资源 Scope 联合约束。
- API-11～API-13 不能把 employee/manager/hr 的普通业务身份自动升级为研究操作员。
- API-15/16 严格执行 L-008：reviewer != creator、publisher != creator；reviewer 可等于 publisher。
- API-19、API-21 继续执行各自冻结的 reviewer 独立性和 CAS 约束。
- 权限不因用户是文档发布部门、作者、主管或系统管理员而隐式继承。

---

## 7. PrincipalMappingDomain 与授权决策的权威链

### 7.1 权威来源

CapabilityGrant 仅是派生授权结果，不是独立可变授权表。唯一权威来源为：
1. 当前 AccessScopeBinding / PolicyBinding；
2. 当前 PolicyVersion / PolicyDefinition 中的 capability 与资源范围规则；
3. 服务端 Principal 与 PrincipalMappingDomain 的当前 role/department 映射。

### 7.2 CapabilityDecision

每次授权判断形成只读 CapabilityDecision，至少绑定：
- principal_id；
- resource_id；
- capability；
- policy_domain_key；
- policy_version / policy_hash；
- principal_mapping_domain_key；
- principal_mapping_version / principal_mapping_hash；
- decision。

客户端不得提交或覆盖 grant、decision、Principal、role、department、PolicyVersion 或 mapping version/hash。

### 7.3 撤销与更新串行化

- 策略授权新增/撤销：取得相关 PolicyGuard 排他保护并递增 PolicyVersion。
- Principal/role/department 映射变更：取得对应 PrincipalMappingGuard 排他保护。
- 读取授权的请求：取得对应共享保护，并在同一权威事务内复核资源、权限和业务写入。
- 撤销与正在执行的请求由 Guard 串行化；撤销先提交后，后续请求不得使用旧授权快照。
- 授权变更影响的 LogicalDocument、SourceMappingManifest 和 TopicGeneration 必须按冻结契约完整失效。
- 闭包无法完整枚举、Guard 无法取得、PolicyVersion 过期或映射不完整时，fail closed。

---

## 8. 最小权限判定示例与验收场景

以下是未来测试规格，不代表测试已执行。

| 编号 | Principal 候选 | 资源范围 | 期望结果 | 验证重点 |
|---|---|---|---|---|
| P04-A01 | employee / finance | all | ALLOW | all 对非 admin 查询主体开放 |
| P04-A02 | admin / tech | all | DENY body | admin 不因部门或 all 范围取得正文权 |
| P04-A03 | employee / hr | hr | DENY body | hr 是角色维度，不等于 department=hr |
| P04-A04 | hr / tech | hr | ALLOW（按当前候选） | hr 角色 allow；department UNRESTRICTED |
| P04-A05 | manager / finance | manager+hr | ALLOW | manager OR hr 角色语义 |
| P04-A06 | employee / hr | manager+hr | DENY | 普通员工不命中角色集合 |
| P04-A07 | manager / tech | tech | ALLOW | 角色与 tech 部门 AND |
| P04-A08 | hr / tech | tech | ALLOW | tech 部门内 HR 角色可读 |
| P04-A09 | employee / finance | tech | DENY | department 维度未命中 |
| P04-A10 | employee / admin-dept | tech+admin-dept | ALLOW | 部门维度多值 OR |
| P04-A11 | employee / tech | admin-dept | DENY | 部门维度未命中 |
| P04-A12 | employee / hr | DEP-002 metadata | ALLOW candidate | 元数据可见不代表正文可见 |
| P04-A13 | employee / hr | DEP-002 body | DENY | 不得用受限正文作为拒答依据 |
| P04-A14 | admin / admin-dept | DEP-003 body | DENY | role=admin 与 department=admin-dept 不可混淆 |
| P04-A15 | 任意 Principal | role allow-set=[] | DENY | 空集合绝不代表 unrestricted |
| P04-A16 | 任意 Principal | 缺少 department 映射 | DENY | 未知/不完整映射默认拒绝 |
| P04-A17 | employee / tech | Wiki(all + hr sources) | DENY | Wiki 权限取所有来源交集，结果限 hr |
| P04-A18 | hr / hr | Wiki(all + hr sources) | ALLOW candidate | Wiki 不扩大来源权限 |
| P04-A19 | hr 内容维护候选 | API-15，creator=同一 Principal | DENY | L-008 reviewer != creator |
| P04-A20 | manager/hr 审核候选 | API-16，creator=同一 Principal | DENY | L-008 publisher != creator |
| P04-A21 | manager/hr 审核候选 | API-15 reviewer 与 API-16 publisher 为同一非 creator Principal | ALLOW candidate | L-008 不强制 reviewer != publisher |
| P04-A22 | manager/hr 审核候选 | API-19，inventory creator=同一 Principal | DENY | API-19 reviewer 独立性 |
| P04-A23 | manager/hr 审核候选 | API-21，target DV creator=同一 Principal | DENY | API-21 reviewer 独立性 |
| P04-A24 | admin | API-08 / API-09 | DENY | 管理角色不自动获得查询正文权限 |
| P04-A25 | employee / tech | API-10 | DENY / disabled | 生成层未获批准 |
| P04-A26 | employee / tech | API-17 | DENY | 普通员工不是 evaluator |
| P04-A27 | evaluator Principal | API-17，scenario 不允许该 Principal | DENY | evaluator 仍受场景范围约束 |
| P04-A28 | 任意 Principal | PolicyVersion 或 mapping hash 已变化 | DENY / 重算 | 不得复用旧 CapabilityDecision |
| P04-A29 | role_set 同时包含 admin 与 employee/manager/hr | 任意正文范围 | DENY（临时 fail-closed，待裁定） | D-02 admin 管理边界与 D-03 多 role OR 的交叉语义未明确 |

### 8.1 Wiki 交集规则示例

- all ∩ hr = hr；
- all ∩ tech = tech；
- manager+hr ∩ tech = role [manager, hr] AND department [tech]；
- tech ∩ admin-dept = 空集，不能发布一个可被任意用户访问的 Wiki；
- 任一来源 Scope 无法解析时，整个 Wiki 资源拒绝服务。

交集运算只用于表达候选范围；具体 Manifest 序列化和 hash 仍遵循冻结契约，不在本文件另造算法。

---

## 9. 待负责人裁定事项

| 编号 | 决策事项 | 本文推荐候选 | 影响 | 状态 |
|---|---|---|---|---|
| WP04-D01 | 是否批准 HR 内容维护 / manager 审核的操作职责分组 | 建议采用第 6.2 的最小职责分离矩阵；审核/发布候选按 manager 或 hr 且必须通过资源级正文读取门禁 | API-01～07、15～16、18～21 的角色映射 | NEEDS_OWNER_DECISION |
| WP04-D02 | admin 是否可读取 API-14 的安全元数据白名单 | 普通问答范围排除 admin；管理界面元数据读取另行决定 | API-14、管理平面 | NEEDS_OWNER_DECISION |
| WP04-D03 | hr AccessScope 是否仅按 role=hr 判断 | 当前候选采用 role=hr、department UNRESTRICTED | DEP-002 等 HR-only 文档 | NEEDS_OWNER_DECISION |
| WP04-D04 | manager/hr 审核操作 capability 是否跨部门适用 | 当前候选 role=[manager, hr]、department UNRESTRICTED | 审核/发布与审批职责 | NEEDS_OWNER_DECISION |
| WP04-D05 | 研究操作员和 evaluator 的身份定义 | 不加入四类基准角色；通过受控 Principal 单独指定 | API-11～13、API-17 | NEEDS_OWNER_DECISION |
| WP04-D06 | API-10 QA 生成能力是否继续关闭 | 继续关闭，等待生成层单独批准 | API-10 | CARRY_FORWARD / NEEDS_OWNER_DECISION |
| WP04-D07 | metadata 字段白名单 | 只允许非正文安全元数据；逐字段核对 API-14 | API-14、拒答与资源枚举风险 | NEEDS_OWNER_DECISION |
| WP04-D08 | 同一 Principal 同时映射 admin 与普通查询角色时的正文权限 | 在明确决策前将该组合视为映射冲突并 fail closed；不得让 OR 语义无意绕过 D-02 | PrincipalMappingDomain、AccessScope 判定 | NEEDS_OWNER_DECISION |

负责人批准前：
- 不创建任何授权配置；
- 不将本候选矩阵写入 PolicyDefinition / PolicyBinding；
- 不为任何 Principal 发放 CapabilityGrant；
- 不启用 API-10、API-12 或 API-17 的受限路径；
- 不改变 P01-02 / P01-03 冻结或接受基线。

---

## 10. 风险与未解决问题

1. **候选职责缺少业务授权原件。** P01-03 访问范围矩阵能证明文档范围测试意图，但不能单独证明 HR/manager 应取得哪些写操作 capability。因此第 6 节只作为推荐候选，必须由负责人审批。
2. **admin 管理元数据边界未完全定义。** D-02 明确 admin 不自动获得正文读取；API-14 的管理视图字段仍待批准，不能从“管理能力”推导全部元数据权限。
3. **hr role 与 hr department 的同名歧义。** 当前解释来自 AccessScope Matrix 对 manager+hr 的角色维度说明；若负责人选择同时限制 HR 部门，需更新候选版本。
4. **manager 跨部门授权尚未确认。** 当前按 role=manager 且 department UNRESTRICTED 提出，不能自动应用到正式 OA 或真实业务。
5. **特殊实验身份缺少映射决策。** 研究操作员和 evaluator 不属于四类普通身份，必须定义 Principal 来源、启用/撤销责任、场景范围和审计要求。
6. **权限撤销的实现证据尚不存在。** 本文件只映射冻结 Guard/Version 语义，不代表已实现或通过并发验证。
7. **正式 OA 隔离。** 本文件全部角色、部门、scope 与 capability 候选只属于 OA Knowledge Lab；不得复用为正式 OA RBAC 配置。

---

## 11. 版本、实施和测试状态

- 本文件为 WP-04 候选规格 V0.1。
- P01-02 V0.2.7 冻结文件未修改。
- P01-03 V0.3 数据集、AccessScope Matrix、Manifest、Gold 和历史文件未修改。
- WP-01、WP-02、WP-03 文件未修改。
- 未新增 API 路径、capability 名称、角色值、部门值、数据库表/列或业务状态。
- 未执行数据库连接、DDL/DML、Java/前端代码开发、HTTP 测试或并发测试。
- 第 8 节 29 个场景仅为验收设计，状态均为 Not Run。
- 具体角色授权须负责人批准后才能进入后续实现；本文件不构成 P02 授权。

**WP-04 当前结论：** 已形成基于 L-007 D-02/D-03、L-008、P01-02 V0.2.7 和 P01-03 V0.3 的角色/部门/Capability 候选矩阵，等待负责人审查和决策。