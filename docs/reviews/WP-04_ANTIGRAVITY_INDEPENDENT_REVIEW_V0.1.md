# P01-04｜WP-04 Capability 与角色映射候选矩阵 V0.1｜第二轮独立交叉审查报告

`[Antigravity/第二独立审查方] [P01-04 / WP-04] [a2ec90aa37ee4e3283a17714f24c81c67bfdaeec]`

- **审查身份**：OA Knowledge Lab 第二独立审查方（Antigravity）；仅执行文档、架构、权限语义与契约一致性审查，不参与编制，不代表最终验收，不启动开发。
- **审查日期**：2026-12-07
- **总体审查结论**：**FAIL**

---

## 1. 审查目标与固定 Commit

- **目标仓库**：`https://github.com/zoujunh/OA-Knowledge-Lab`（私有仓库）
- **目标分支**：`docs/p01-04-implementation-spec`
- **固定审查 Commit**：`a2ec90aa37ee4e3283a17714f24c81c67bfdaeec`
- **主要审查对象**：
  1. `docs/design/P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.1.md`（Blob SHA：`16bc3cb574dafa9a7cd4c5548d5aa2a4d0bc1a51`）
  2. `docs/reviews/WP-04_V0.1_CANDIDATE_DELIVERY_REPORT.md`（Blob SHA：`7cd5d7f8fceacaf25dc08378faf39e7f138b29c3`）
  3. `docs/PROJECT_STATUS.md`（Blob SHA：`bc8709d40a0cc174ab125c4b0a21d6929b701a14`）
- **基线核验**：本次审查前已通过 `git rev-parse` 核验目标分支远端与本地 Commit SHA 均为 `a2ec90aa37ee4e3283a17714f24c81c67bfdaeec`，全部主要审查文件与规范性依据文件 Blob SHA 100% 匹配，未采用其他版本替代。

---

## 2. 实际读取的文件及 Blob SHA

| 来源基线 | 文件路径 | 核验 Blob SHA | 用途与核验结果 |
|---|---|---|---|
| `docs/p01-04-implementation-spec` @ `a2ec90a` | `AGENTS.md` | `b84f9914ebf43cd52b3e622865a98f5a8885e985` | 强制接手顺序与禁止事项核验 |
| `docs/p01-04-implementation-spec` @ `a2ec90a` | `docs/AI_GITHUB_COLLABORATION_PROTOCOL.md` | `4eedd719d710203407fffb06094cf177bbef2c2d` | 协作协议 V1.0 核验 |
| `docs/p01-04-implementation-spec` @ `a2ec90a` | `docs/PROJECT_STATUS.md` | `bc8709d40a0cc174ab125c4b0a21d6929b701a14` | 核实 P01-04 进行中、WP-02 已验收、WP-03 V0.3 已采用、WP-04 V0.1 待独立审查与负责人裁定 |
| `docs/p01-04-implementation-spec` @ `a2ec90a` | `docs/DECISIONS.md` | `50910f299eb64e446732eff5b1490605b56e960b` | 核验 L-001～L-012 已批准决策与未授权边界 |
| `docs/p01-04-implementation-spec` @ `a2ec90a` | `docs/tasks/P01-04_IMPLEMENTATION_SPEC.md` | `e763ca24585c06482a571f45ba35d35c90913a4f` | 核验 WP-04 范围、强制规则与未决事项要求 |
| `docs/p01-04-implementation-spec` @ `a2ec90a` | `docs/design/P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.1.md` | `16bc3cb574dafa9a7cd4c5548d5aa2a4d0bc1a51` | 本次主要审查对象 |
| `docs/p01-04-implementation-spec` @ `a2ec90a` | `docs/reviews/WP-04_V0.1_CANDIDATE_DELIVERY_REPORT.md` | `7cd5d7f8fceacaf25dc08378faf39e7f138b29c3` | 本次主要审查对象 |
| `docs/p01-04-implementation-spec` @ `a2ec90a` | `docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md` | `f42f5145b060c39a04414992c9c740335014b8e8` | WP-03 已采用规格，核对 API-01～API-21 约束与未决项 |
| `docs/p01-02-contract-v09` @ `0bc1464` | `docs/contracts/P01_MINIMAL_API_CONTRACT_V0.2.7_PATCH.md` | `8481b36c53f5fc12aca29c0e8535796a7fdfad7d` | P01-02 冻结 API 契约（§1～§16） |
| `docs/p01-02-contract-v09` @ `0bc1464` | `docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md` | `adfdf96931238f8e0c4e924982dac55841eb90a4` | P01-02 冻结主技术契约（§1～§6.6） |
| `docs/p01-02-contract-v09` @ `0bc1464` | `docs/design/P01_LOGICAL_DATA_MODEL_V0.2.7_PATCH.md` | `02c42fc7a763d7c47b33d381ce0c52ec7aca252f` | P01-02 冻结逻辑数据模型（§1～§8） |
| `docs/p01-02-contract-v09` @ `0bc1464` | `docs/acceptance/P01_02_OWNER_DECISIONS_V1.0.md` | `0801407e80b793c3394b5c99e178d227610afcbc` | L-007 D-01～D-18 负责人批准原件 |
| `docs/p01-02-contract-v09` @ `0bc1464` | `docs/DECISIONS.md` | `1130e846141e3b6d7c904097a7a8964a84c34537` | 核验 WP-04 §2 表中引用的 `DECISIONS.md` Blob 来源 |
| `fix/p01-03-v03-r2` @ `8120745` | `datasets/OA-KB-Eval-V0.3/metadata/ACCESS_SCOPE_MATRIX.md` | `23039268a42100a3f1f374f7a5f2272e7fac02d9` | P01-03 已接受 AccessScope 矩阵 |
| `fix/p01-03-v03-r2` @ `8120745` | `datasets/OA-KB-Eval-V0.3/corpus/organization/ORG-001.md` | `5075ff11e7a1262dad31a3569ba3f3886095bd93` | P01-03 组织架构与部门职责基线 |
| `fix/p01-03-v03-r2` @ `8120745` | `datasets/OA-KB-Eval-V0.3/corpus/organization/ORG-006.md`（辅助核验） | 工作区同提交文件 | 核验 `admin` 账号管理职责描述 |
| `fix/p01-03-v03-r2` @ `8120745` | `datasets/OA-KB-Eval-V0.3/corpus/department/DEP-002.md`（辅助核验） | 工作区同提交文件 | 核验 `hr` 适用范围描述 |
| `fix/p01-03-v03-r2` @ `8120745` | `datasets/OA-KB-Eval-V0.3/corpus/attendance/AT-008.md`（辅助核验） | 工作区同提交文件 | 核验 `manager+hr` 与 `admin` 边界描述 |
| `fix/p01-03-v03-r2` @ `8120745` | `datasets/OA-KB-Eval-V0.3/corpus/hr/HR-008.md`（辅助核验） | 工作区同提交文件 | 核验 `manager+hr` 与 `admin` 边界描述 |

**`docs/PROJECT_STATUS.md` 核验结果**：L54、L65、L76～77 准确记录了 `WP-02` 已验收（merge commit `ee70b57a8c3d192befe7676e2c0c728fa42ec506`）、`WP-03 V0.3` 已采用并结束（`3ff1a4fdbfdc9068a4e97ed63ea7ecb22ce2072a`）、`WP-04 V0.1` 处于“候选已交付，待独立审查与负责人裁定”状态，且未越权宣称任何测试已执行或 P02 已授权。

---

## 3. 总体审查结论

**总体结论：FAIL**

**主要依据**：
1. WP-04 V0.1 在核心基础语义上继承正确（四角色与四部门区分、同维 OR / 跨维 AND、空 allow-set=DENY、显式 UNRESTRICTED、`CapabilityGrant` 派生定位、21 个 operation capability 命名及 L-008 规则均未破坏冻结契约），且完整保持了 `Candidate / Not Run` 口径。
2. 但 V0.1 存在 **3 项阻止负责人批准的 P1 重大设计缺陷** 与 **5 项 P2 重要缺陷**：
   - **P1-01（内部死锁）**：§6.1 将唯一承担 API-02/04/05/18/20 的 `HR 内容维护候选` 限定为 `role=hr AND department=hr`，而这些 API 强制要求对目标/全来源具备 `lab:document:read-content`；按 §5.2，`tech`、`tech+admin-dept`、`admin-dept` 三类文档禁止 `department=hr` 读取正文，导致全系统没有任何角色能够对 `DEP-001`、`LC-002`、`AT-003`、`DEP-003` 及其关联 Wiki 执行构建、校验、Inventory 创建或 AmendmentScope 提交。
   - **P1-02（自审风险与约束遗漏）**：`HR 内容维护候选`（`hr/hr`）是 `审核/发布候选`（`[manager, hr]/UNRESTRICTED`）的真子集，同一 `hr/hr` 主体同时拥有 API-04 创建 Build 与 API-06 审核 Build 的 capability；而 §6.2、§6.4 与 §8 完全遗漏了 WP-03 V0.3 API-06 规定的 `reviewer != Build creator（无单人流程例外）` 约束。
   - **P1-03（admin 边界与 D-03 模型冲突）**：§3.3 L92 与 P04-A29 引入了冻结契约未定义的运行时 `admin + 普通角色` fail-closed 冲突规则，与 §4.1 D-03 纯 allow-set OR 语义存在模型冲突且未拆清实现路径；同时 §6.1 将 `admin` 排除出全部 21 个 API（含非正文管理类 API-01/API-03）超出了 D-02“不自动获得正文读取权”的原意，却未在 `WP04-D02` 完整提交负责人裁定。
3. 上述缺陷直接影响可执行性、职责分离安全边界与负责人决策清晰度，**不建议在 V0.1 基础上直接提交负责人审批**，应先修订为 V0.2 并经复审闭环。

---

## 4. P0～P3 问题清单

### 4.1 统计汇总

| 严重级别 | 数量 | 问题编号 |
|---|---:|---|
| P0（严重权限漏洞 / 明确违反冻结契约） | 0 | — |
| P1（重大设计缺陷，阻止负责人批准当前版本） | 3 | `P1-01`、`P1-02`、`P1-03` |
| P2（重要缺陷，需修订或明确负责人决策） | 5 | `P2-01`、`P2-02`、`P2-03`、`P2-04`、`P2-05` |
| P3（一般建议，不影响基本正确性） | 2 | `P3-01`、`P3-02` |
| **合计** | **10** | — |

### 4.2 问题详情

#### P1-01｜`HR 内容维护候选` 限定 `department=hr` 与部门隔离 AccessScope 存在内部死锁
- **问题编号**：`P1-01`
- **严重级别**：**P1**
- **被审查文件及精确行号**：`docs/design/P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.1.md` L159–161、L190、L200、L202–203、L216、L218、L323
- **对应规范文件、版本、SHA 和行号**：
  - `docs/contracts/P01_MINIMAL_API_CONTRACT_V0.2.7_PATCH.md`（Blob `8481b36c53f5fc12aca29c0e8535796a7fdfad7d`）§2.2 L40/L42、§10.2 L213/L215/L216/L229/L231
  - `docs/acceptance/P01_02_OWNER_DECISIONS_V1.0.md`（Blob `0801407e80b793c3394b5c99e178d227610afcbc`）D-03 L45–48
  - `datasets/OA-KB-Eval-V0.3/metadata/ACCESS_SCOPE_MATRIX.md`（Blob `23039268a42100a3f1f374f7a5f2272e7fac02d9`）L23、L45、L47、L50、L66
- **实际问题**：WP-04 §6.1 L190 与 §6.2 将 `API-02`（需读旧正文时）、`API-04`、`API-05`、`API-18`、`API-20` 的操作 capability **唯一**分配给 `HR 内容维护候选`（`role=hr AND department=hr`）。同时，上述接口依据冻结契约 §10.2 强制要求调用者对目标 DocumentVersion 或完整来源集合具备 `lab:document:read-content`。但按 §5.2 L159–161 映射，`tech`（`DEP-001`、`LC-002`）、`tech+admin-dept`（`AT-003`）、`admin-dept`（`DEP-003`）的 `department allow-set` 分别为 `[tech]`、`[tech, admin-dept]`、`[admin-dept]`，均不包含 `hr`。因此 `role=hr AND department=hr` 对这三类文档的 `lab:document:read-content` 恒为 DENY，而 `tech`/`admin-dept` 部门的员工又没有任何维护操作 capability。
- **可能造成的业务或安全影响**：一旦按此候选矩阵实施，V0.3 语料中的 `DEP-001`、`LC-002`、`AT-003`、`DEP-003` 以及任何引用这些文档的 Wiki 主题都将成为“全系统无人可建 Build、无人可校验、无人可创建 ClaimInventory、无人可提交 AmendmentScope”的死锁资源；若开发方被迫在实现期临时放宽限制，将破坏最小权限或部门隔离基线。`WP04-D01` 未向负责人披露此死锁。
- **修复建议**：显式揭示该死锁并在 §6.1/§6.2/§9 中给出可解耦的候选方案交负责人裁定（例如：方案 A——内容维护职责按“所属部门内容维护者”分担或增设跨部门受控维护授权；方案 B——`HR 内容维护候选` 仅限定 `role=hr` 且对维护操作是否跨部门单独裁定，同时保留资源级正文权限门禁）。
- **是否需要负责人决策**：**是**

#### P1-02｜API-06 WikiBuild 审核遗漏 `reviewer != Build creator` 独立性约束，叠加角色分组重叠导致自审风险
- **问题编号**：`P1-02`
- **严重级别**：**P1**
- **被审查文件及精确行号**：`docs/design/P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.1.md` L190–191、L204、L231–233、L295–299
- **对应规范文件、版本、SHA 和行号**：
  - `docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md`（Blob `f42f5145b060c39a04414992c9c740335014b8e8`）§3 API-06 L397（`reviewer 与 Build creator 不同，冻结保留单人流程例外须负责人另行批准，目前无此例外`）
- **实际问题**：§6.1 L190 将 `HR 内容维护候选` 设为 `role=hr AND department=hr`（拥有 API-04 `lab:wiki:build`），L191 将 `审核/发布候选` 设为 `role=[manager, hr] AND department=UNRESTRICTED`（拥有 API-06 `lab:wiki:review`）。`HR 内容维护候选` 是 `审核/发布候选` 的真子集，意味着同一 `hr/hr` Principal 同时拥有构建与审核 WikiBuild 的 capability。然而，§6.2 L204（API-06 行）仅写了来源正文读取要求，§6.4 L231–232 仅强调了 API-15/16/19/21 的独立性，§8 也没有 API-06 自审用例，完全遗漏了 API-06 的 `reviewer != Build creator` 约束及“单人流程例外需另行批准”的门禁。
- **可能造成的业务或安全影响**：若按 WP-04 V0.1 实施，`hr/hr` 主体可能对同一自己创建的 WikiBuild 执行自建自审，突破 WP-03 V0.3 明确继承的冻结分离要求。
- **修复建议**：在 §6.2 L204 与 §6.4 补齐 `API-06: reviewer != Build creator（无单人流程例外）`，在 §8 增补 API-06 自审拒绝场景，并在 §9 `WP04-D01` 中显式说明 `hr/hr` 在维护组与审核组重叠的原因及“仅靠实例级 `actor != creator` 隔离，还是拆出独立审核角色”的选项。
- **是否需要负责人决策**：**是**

#### P1-03｜`admin` 多角色 fail-closed 规则与 D-03 纯 allow-set OR 语义存在模型冲突，且全排除 21 个 API 超出 D-02 原意却未完整交由负责人裁定
- **问题编号**：`P1-03`
- **严重级别**：**P1**
- **被审查文件及精确行号**：`docs/design/P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.1.md` L92、L106–108、L192、L305、L324、L330
- **对应规范文件、版本、SHA 和行号**：
  - `docs/acceptance/P01_02_OWNER_DECISIONS_V1.0.md`（Blob `0801407e80b793c3394b5c99e178d227610afcbc`）D-02 L38、D-03 L45–48
  - `docs/contracts/P01_MINIMAL_API_CONTRACT_V0.2.7_PATCH.md`（Blob `8481b36c53f5fc12aca29c0e8535796a7fdfad7d`）§2.1 L30、§10.1 L200–201、§10.2 L212/L214
  - `datasets/OA-KB-Eval-V0.3/metadata/ACCESS_SCOPE_MATRIX.md`（Blob `23039268a42100a3f1f374f7a5f2272e7fac02d9`）L64
  - `datasets/OA-KB-Eval-V0.3/corpus/organization/ORG-001.md`（Blob `5075ff11e7a1262dad31a3569ba3f3886095bd93`）§3.2 L65
- **实际问题**：
  1. §4.1 L106–108 严格继承 D-03，规定“同一 role 维度多个允许值 OR”。如果 `Principal.role_set = {admin, employee}`，按纯 allow-set 模型（如 `all` 对应 `[employee, manager, hr]`），交集 `{employee}` 非空应允许；而 §3.3 L92 与 P04-A29 L305 提出“按映射冲突 fail closed”。WP-04 未说明这是对 `PrincipalMappingDomain` 写入的静态不变量（禁止同时映射 `admin` 与业务角色），还是冻结契约未定义的运行时 `DENY-override` 规则；`WP04-D08` 也未给出可供负责人抉择的清晰互斥方案。
  2. D-02 的已批准原意是“admin 仅具管理能力，不因管理员身份自动获得正文读取权”，V0.3 矩阵 L64 也仅将 `admin` 排除在问答题提问主体之外。WP-04 §6.1 L192 将 `admin` 排除在全部 21 个 API（包括不需要正文读取权的 `API-01` 导入与 `API-03` 仅需元数据的撤回）之外，属于合理的保守安全候选，而非 D-02 已批准规则；但 `WP04-D02`（L324）仅询问 `API-14` 元数据白名单，未将 `admin` 对 `API-01`/`API-03` 及系统管理平面接口的边界一并交由负责人裁定。
- **可能造成的业务或安全影响**：若将未经批准的运行时 DENY-override 混入实现，会破坏 D-03 与 P01-02 §6.6 授权求值器的一致性；若不澄清 `admin` 与 `API-01`/`API-03` 的边界，可能导致后续系统初始化导入或管理员维护撤回无合法入口。
- **修复建议**：明确区分“已批准规则（D-02 不自动授正文读）”、“安全候选（暂不分配 21 API）”与“未批准限制”；将 `WP04-D08` 重写为互斥三选一（A：禁止在 `PrincipalMappingDomain` 中同时映射 `admin` 与业务角色；B：允许共存且严格按 D-03 由非 admin 角色生效；C：通过版本化规则引入显式 `DENY-override`）；将 `WP04-D02` 扩展为覆盖 `API-01`、`API-03`、`API-14` 与独立管理平面接口。
- **是否需要负责人决策**：**是**

#### P2-01｜§6.2 能力矩阵表中 API-16、API-19、API-21 遗漏显式 `lab:document:read-content` 门禁
- **问题编号**：`P2-01`
- **严重级别**：**P2**
- **被审查文件及精确行号**：`docs/design/P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.1.md` L214、L217、L219
- **对应规范文件、版本、SHA 和行号**：
  - `docs/contracts/P01_MINIMAL_API_CONTRACT_V0.2.7_PATCH.md`（Blob `8481b36c53f5fc12aca29c0e8535796a7fdfad7d`）§2.2 L41/L43、§10.2 L227/L230/L232
  - `docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md`（Blob `f42f5145b060c39a04414992c9c740335014b8e8`）§2.4 L132/L135/L137
- **实际问题**：§6.2 矩阵中 `API-15`（L213）、`API-18`（L216）、`API-20`（L218）均在“额外门禁 / 当前限制”列明确标注了“同时具备正文读取权”，但同表 `API-16`（L214）、`API-19`（L217）、`API-21`（L219）遗漏了 `lab:document:read-content`；且 `API-21` 另遗漏了“对关系 source/target 两侧版本均具备正文读取权”的范围约束。
- **可能造成的业务或安全影响**：实施方若直接按 §6.2 表格配置接口守卫，可能遗漏 `API-16/19/21` 的强制正文读取门禁或漏检 relation source 侧权限。
- **修复建议**：在 §6.2 表中为 `API-16`、`API-19`、`API-21` 补齐 `lab:document:read-content`，并在 `API-21` 注明覆盖 relation source/target 两侧版本。
- **是否需要负责人决策**：**否**（冻结契约已明确规定）

#### P2-02｜API-14 元数据字段白名单与 WP-03 V0.3 存在口径冲突，且未界定 404/403 对象可见性判定基准
- **问题编号**：`P2-02`
- **严重级别**：**P2**
- **被审查文件及精确行号**：`docs/design/P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.1.md` L148–150、L212、L329
- **对应规范文件、版本、SHA 和行号**：
  - `docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md`（Blob `f42f5145b060c39a04414992c9c740335014b8e8`）§3 API-14 L525–527
  - `docs/contracts/P01_MINIMAL_API_CONTRACT_V0.2.7_PATCH.md`（Blob `8481b36c53f5fc12aca29c0e8535796a7fdfad7d`）§10.1 L203
  - `datasets/OA-KB-Eval-V0.3/metadata/ACCESS_SCOPE_MATRIX.md`（Blob `23039268a42100a3f1f374f7a5f2272e7fac02d9`）L68
- **实际问题**：
  1. WP-04 §5.1 L150 将 P01-03 矩阵的 `access_scope` 描述为“明确作为可读元数据”，并把 `doc_id、title、category、department` 列为待核准；但已采用的 WP-03 V0.3 API-14 L527 明确写明响应“不含正文、路径、**ACL 细节**或已独立过滤的标题”，并给出了 `logicalDocumentId、documentVersionId、versionLabel、标题、状态、公开时间字段` 候选集合。WP-04 未对齐或显式标注这一跨工作包口径差异。
  2. WP-04 §5.1 L148 将所有非 admin 角色的 `metadata_visibility` 设为全局开放，但未说明对于“仅元数据可见但正文不可见且无操作权”的对象，其他 API 应依据 `body_visibility` 返回 `404 NOT_FOUND_OR_NOT_VISIBLE` 还是依据 `metadata_visibility` 返回 `403 ACCESS_DENIED`（存在资源枚举侧信道风险）。
- **可能造成的业务或安全影响**：导致 `API-14` 实现时字段白名单矛盾，且 `404/403` 防资源枚举边界在实施期出现二义性。
- **修复建议**：在 §5.1 与 `WP04-D07` 中显式对照 WP-03 API-14 与 P01-03 矩阵在 `access_scope`（ACL 细节）上的差异，并明确 `metadata_visibility` 与 `404/403` 防枚举判定规则。
- **是否需要负责人决策**：**是**（纳入 `WP04-D07`）

#### P2-03｜§7.3 权限撤销与映射变更机制遗漏 `principal_mapping_version/hash` 递增及候选 `WikiBuild` stale / `active_build_id` 清空
- **问题编号**：`P2-03`
- **严重级别**：**P2**
- **被审查文件及精确行号**：`docs/design/P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.1.md` L262–267
- **对应规范文件、版本、SHA 和行号**：
  - `docs/design/P01_LOGICAL_DATA_MODEL_V0.2.7_PATCH.md`（Blob `02c42fc7a763d7c47b33d381ce0c52ec7aca252f`）§8 L206
  - `docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md`（Blob `adfdf96931238f8e0c4e924982dac55841eb90a4`）§1.8 L126–133、§6.6 L367
- **实际问题**：§7.3 L263 只写了“取得对应 `PrincipalMappingGuard` 排他保护”，遗漏了逻辑数据模型 V0.2.7 §8 L206 要求的 `mapping version/hash 递增`；同时 L266 仅列出使 `LogicalDocument、SourceMappingManifest 和 TopicGeneration` 失效，遗漏了主技术契约 V0.2.7 §1.8 要求的“将受影响候选 `WikiBuild` 标记 `stale`、清空已发布 `active_build_id`、退休派生 `BuildSourceRef` 并遵守全局锁序（layer 10→20→30→…）”。
- **可能造成的业务或安全影响**：若开发方仅按 §7.3 实现映射变更与撤销，可能漏掉映射版本推进（导致旧 `CapabilityDecision` 无法被识别失效）或漏掉候选 `WikiBuild` stale 化。
- **修复建议**：在 §7.3 中补齐 `principal_mapping_version/hash` 递增、候选 `WikiBuild` stale、`active_build_id` 清空及引用全局锁序。
- **是否需要负责人决策**：**否**（冻结契约已明确规定）

#### P2-04｜§8 29 个测试场景存在多项关键覆盖缺口，且 §8.1 空交集表述弱于冻结规则
- **问题编号**：`P2-04`
- **严重级别**：**P2**
- **被审查文件及精确行号**：`docs/design/P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.1.md` L275–315
- **对应规范文件、版本、SHA 和行号**：
  - `docs/contracts/P01_MINIMAL_API_CONTRACT_V0.2.7_PATCH.md`（Blob `8481b36c53f5fc12aca29c0e8535796a7fdfad7d`）§2.2 L41、§10.1 L198/L200/L201/L203
  - `docs/acceptance/P01_02_OWNER_DECISIONS_V1.0.md`（Blob `0801407e80b793c3394b5c99e178d227610afcbc`）D-03 L45–50
  - `docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md`（Blob `f42f5145b060c39a04414992c9c740335014b8e8`）§3 API-06 L397
- **实际问题**：
  1. 29 个场景（`P04-A01～A29`）存在以下关键缺口：(a) 缺少 `API-06` `reviewer == Build creator` 拒绝；(b) `P04-A22` 仅测 `API-19 reviewer == inventory creator`，缺少 `reviewer == DocumentVersion creator` 拒绝；(c) `P04-A15` 仅测 `role allow-set = []`，缺少 `department allow-set = []`；(d) 缺少非 `admin` 多角色（如 `{employee, manager}`）或多部门（如 `{tech, finance}`）同维度 OR 正向验证；(e) 缺少 `tech ∩ admin-dept = ∅` 空交集 Wiki 的发布/读取拒绝用例；(f) 缺少来源权限撤销后已发布 Wiki 立即不可服务的用例；(g) 缺少客户端 Header/Body 注入伪造 `principal/role/department/access_scope` 被拒绝的用例；(h) 多数 `DENY` 用例未区分预期 HTTP 状态码（`404 NOT_FOUND_OR_NOT_VISIBLE` vs `403 ACCESS_DENIED` vs `423 RESOURCE_NOT_READY`）。
  2. §8.1 L312 表述为“不能发布一个可被任意用户访问的 Wiki”，弱于 §4.4 L137 及冻结规则的“空交集必须拒绝发布与读取”。
- **可能造成的业务或安全影响**：测试矩阵无法完整覆盖冻结安全不变量，且 L312 易被误解为“仅禁止公开，允许空交集发布后由所有人拒答”。
- **修复建议**：补齐上述 7 类测试场景并标注预期错误码；将 §8.1 L312 修正为“交集为空集时，必须拒绝发布（API-04/07）与读取”。
- **是否需要负责人决策**：**否**

#### P2-05｜§9 八项负责人待决事项（`WP04-D01～D08`）存在漏项、耦合及决策选项不清晰
- **问题编号**：`P2-05`
- **严重级别**：**P2**
- **被审查文件及精确行号**：`docs/design/P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.1.md` L321–330
- **对应规范文件、版本、SHA 和行号**：
  - `docs/tasks/P01-04_IMPLEMENTATION_SPEC.md`（Blob `e763ca24585c06482a571f45ba35d35c90913a4f`）§4 L179–189、§8 L235
  - `docs/acceptance/P01_02_OWNER_DECISIONS_V1.0.md`（Blob `0801407e80b793c3394b5c99e178d227610afcbc`）D-14 L157
- **实际问题**：
  1. 漏列了因 `P1-01` 产生的“跨部门文档内容维护与 Wiki 构建主体归属”决策、因 `P1-03` 产生的“`admin` 对 API-01/API-03 非正文管理接口边界”决策，以及因 `P2-02` 产生的“`404/403` 对象可见性分层”决策。
  2. `WP04-D01` 将“内容维护”与“审核发布”两个独立问题捆绑，且标题只写 `manager 审核` 遗漏 `hr`，又与 `WP04-D04`（`manager/hr` 是否跨部门）存在交叉耦合。
  3. `WP04-D06` 未关联已批准的 L-007 `D-14` 及 WP-03 `D-API10-01`，易让负责人误以为是否启用生成层是 WP-04 新议题。
  4. `WP04-D08` 只写了“在明确决策前 fail closed”，没有给出供负责人直接选择的互斥方案（如静态禁止共存 vs D-03 生效 vs DENY-override）。
- **可能造成的业务或安全影响**：负责人审阅时无法直接逐项拍板，容易产生局部批准后仍自相矛盾的决策组合。
- **修复建议**：拆分并补齐 §9 决策登记表，为每项明确写出互斥选项（A/B/C）、前置依赖（如 `D-14`）及联动影响。
- **是否需要负责人决策**：**是**（修订后提交负责人逐项裁定）

#### P3-01｜§2 引用 `docs/DECISIONS.md` 的 Blob SHA 未注明所属分支/Commit
- **问题编号**：`P3-01`
- **严重级别**：**P3**
- **被审查文件及精确行号**：`docs/design/P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.1.md` L46–47
- **对应规范文件、版本、SHA 和行号**：
  - `docs/DECISIONS.md`（`docs/p01-02-contract-v09` @ `0bc1464`，Blob `1130e846141e3b6d7c904097a7a8964a84c34537`；`docs/p01-04-implementation-spec` @ `a2ec90a`，Blob `50910f299eb64e446732eff5b1490605b56e960b`）
- **实际问题**：§2 表中引用 `docs/DECISIONS.md` 的 Blob 为 `1130e846141e3b6d7c904097a7a8964a84c34537`（属于 P01-02 冻结分支快照），未注明该 Blob 来自 `docs/p01-02-contract-v09`，与当前工作分支的 `docs/DECISIONS.md`（Blob `50910f29...`）不同。
- **可能造成的业务或安全影响**：核对人员在当前分支直接校对 Blob SHA 时可能产生误判（实质内容中 L-007、L-008 一致）。
- **修复建议**：补充标注来源分支 `docs/p01-02-contract-v09` 或同步标注当前分支 Blob SHA。
- **是否需要负责人决策**：**否**

#### P3-02｜原交付报告与主文档 §9 在 `hr` 审核角色表述上存在轻微不一致
- **问题编号**：`P3-02`
- **严重级别**：**P3**
- **被审查文件及精确行号**：`docs/reviews/WP-04_V0.1_CANDIDATE_DELIVERY_REPORT.md` L48、L51
- **对应规范文件、版本、SHA 和行号**：
  - `docs/design/P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.1.md` L191、L323、L326
- **实际问题**：交付报告 L48 写“HR 内容维护 / manager 审核职责分组”，L51 写“manager 操作 capability 是否跨部门”，均省略了主文档 §6.1/§6.2/§9 中同样包含的 `hr` 角色。
- **可能造成的业务或安全影响**：轻微文字歧义，易让审阅人忽略 `hr` 也在审核/发布候选范围内。
- **修复建议**：修订时统一表述为 `manager / hr 审核与发布候选`。
- **是否需要负责人决策**：**否**

---

## 5. 六种 AccessScope 逐项审查结果

对照 `datasets/OA-KB-Eval-V0.3/metadata/ACCESS_SCOPE_MATRIX.md`（Blob `23039268...`）L7、L56–68 及 `ORG-001.md`（Blob `5075ff11...`）：

| AccessScope | WP-04 §5.2 候选表达 | 审查核对结论 | 依据与风险说明 |
|---|---|---|---|
| `all` | `role=[employee, manager, hr]`, `dept=UNRESTRICTED` | **基本合理（属候选表达）** | 显式排除 `admin` 符合 V0.3 L64 实验配置“将 admin 排除在问答题提问主体之外”，且避免写成 `role=UNRESTRICTED` 导致 `admin` 混入；但需注意此表达将 `admin` 排除写死在 `all` 规则中，且多角色 `{admin, employee}` 冲突需由 `WP04-D08` 裁定。 |
| `hr` | `role=[hr]`, `dept=UNRESTRICTED` | **有依据，但属候选待裁定** | V0.3 L7 定义“仅人事人员”，L46 `DEP-002` 定义“仅人事人员（普通员工与部门主管无权查阅全部内容）”，`DEP-002.md` L7/L9 一致。解释为 `role=hr` 与 `manager+hr` 的角色维度保持一致；但是否同时要求 `department=hr`，原始资料未作排他性证明，已正确列入 `WP04-D03` 待负责人裁定。 |
| `manager+hr` | `role=[manager, hr]`, `dept=UNRESTRICTED` | **忠实于基线** | V0.3 L7/L65 明确定义 `+` 为并集，`AT-008.md` L9/L52–53、`HR-008.md` L9/L12 均指“部门主管与人事人员”。同维度 OR 表达准确。注：V0.3 中同时出现 `hr+manager` 别名（`AT-008` 行 L28），语义等价。 |
| `tech` | `role=[employee, manager, hr]`, `dept=[tech]` | **忠实于基线** | V0.3 L66 明确举例如“范围为 `tech`，须同时满足部门为技术部（角色不限于普通员工，技术部的主管/人事人员同样可读）”。WP-04 未错误排除 `tech` 部门内的 `manager` 和 `hr`，也排除了 `admin`。 |
| `tech+admin-dept` | `role=[employee, manager, hr]`, `dept=[tech, admin-dept]` | **忠实于基线** | V0.3 L65 明确定义 `tech+admin-dept` 为“技术部或行政部员工任一部门即可”，按 L66 部门维与角色维独立 AND 原则，允许两部门内的非 `admin` 角色（`employee/manager/hr`）符合矩阵逻辑。 |
| `admin-dept` | `role=[employee, manager, hr]`, `dept=[admin-dept]` | **正确区分** | 正确识别 `admin-dept`（行政部，`DEP-003`）为部门维度，未与系统角色 `role=admin` 混淆。 |

**元数据可见规则核查**：V0.3 L68 将矩阵及 `manifest.jsonl` 的 `access_scope` / `status` / `expiry_date` 列为全部提问主体可读元数据（可用于拒答说明）。WP-04 §5.1 与 WP-03 API-14 在 `access_scope` 是否对外输出上存在口径冲突（见 **P2-02**），且 `doc_id/title/category/department` 等字段必须待 `WP04-D07` 核准，不得直接视为已批准。

---

## 6. API-01～API-21 完整性核对结果

逐项对照冻结契约 `P01_MINIMAL_API_CONTRACT_V0.2.7_PATCH.md`（Blob `8481b36c...`）§10.2 及 `P01_API_IMPLEMENTATION_MATRIX_V0.3.md`（Blob `f42f5145...`）§2.4/§3：

- **21 个 operation capability 名称一致性**：**21/21 完全一致**，无拼写错误、无遗漏、无重复、无私自新增 capability 标识。
- **逐项核对结果**：

| API | 冻结 capability | 名称核对 | 候选主体 | 额外门禁 / 独立性 / 禁用状态核对 |
|---|---|---|---|---|
| API-01 | `lab:document:import` | 一致 | HR 内容维护候选 | 保留 `D-RELEASE-01` 门禁；但将 `admin` 排除在外需纳入 `WP04-D02`（P1-03）。 |
| API-02 | `lab:document:version:create` | 一致 | HR 内容维护候选 | 保留读旧正文需 `read-content` 与 `D-RELEASE-01`；存在 `department=hr` 跨部门死锁（P1-01）。 |
| API-03 | `document_withdrawer` | 一致 | HR 内容维护候选 | 保留仅必要元数据；将 `admin` 排除在外需纳入 `WP04-D02`（P1-03）。 |
| API-04 | `lab:wiki:build` | 一致 | HR 内容维护候选 | 保留全来源 `read-content` 与 `D-API04/D-RELEASE`；存在跨部门来源死锁（P1-01）。 |
| API-05 | `lab:wiki:validate` | 一致 | HR 内容维护候选 | 保留全来源 `read-content`；存在跨部门来源死锁（P1-01）。 |
| API-06 | `lab:wiki:review` | 一致 | manager 或 hr 审核候选 | 保留全来源 `read-content`；**缺陷：遗漏 `reviewer != Build creator` 约束（P1-02）**。 |
| API-07 | `lab:wiki:publish` | 一致 | manager 或 hr 发布候选 | 保留全来源 `read-content`、双 Manifest、CAS；但跨部门主体问题关联 P1-01/WP04-D04。 |
| API-08 | `lab:search:execute` | 一致 | employee、manager、hr | 保留逐候选 `read-content` 与 Run/InputReference 唯一解析门禁。 |
| API-09 | `lab:evidence:read` | 一致 | employee、manager、hr | 保留 `read-content` 与 hash/offset/generation 重验。 |
| API-10 | `lab:qa:execute` | 一致 | 不分配（禁用） | 正确保持生成层未获批前关闭，不因角色矩阵启用。 |
| API-11 | `lab:experiment:run:create` | 一致 | 受控研究操作员（待指定） | 正确保留仅元数据与 `D-RELEASE-01` 门禁，标记待决。 |
| API-12 | `lab:experiment:query:record` | 一致 | 受控研究操作员（待指定） | 正确保留 `executionRef` 未批准前外部写入关闭。 |
| API-13 | `lab:experiment:run:read` | 一致 | 受控研究操作员（待指定） | 正确保留脱敏与不暴露 Gold 限制。 |
| API-14 | `lab:document:read-metadata` | 一致 | employee、manager、hr | 正确声明不推导正文读取权；存在白名单与 WP-03 口径冲突（P2-02）。 |
| API-15 | `document_reviewer` | 一致 | manager 或 hr 审核候选 | 正确保留 `L-008 reviewer != creator` 与 `read-content`。 |
| API-16 | `document_publisher` | 一致 | manager 或 hr 发布候选 | 保留 `L-008 publisher != creator`；**缺陷：§6.2 表遗漏显式 `read-content`（P2-01）**。 |
| API-17 | `evaluator` | 一致 | 受控 evaluator Principal（待指定） | 正确限制为受控 evaluator、`approvedScenarioId` 范围与 `read-content`。 |
| API-18 | `lab:claim-inventory:create` | 一致 | HR 内容维护候选 | 保留不可变 DV 与 `read-content`；存在跨部门死锁（P1-01）。 |
| API-19 | `lab:claim-inventory:attest` | 一致 | manager 或 hr 审核候选 | 保留 `reviewer != DV creator 且 != inventory creator`；**缺陷：§6.2 表遗漏显式 `read-content`（P2-01）**。 |
| API-20 | `lab:amendment-scope:submit` | 一致 | HR 内容维护候选 | 保留 relation source/target 两侧 `read-content`；存在跨部门死锁（P1-01）。 |
| API-21 | `lab:amendment-scope:review` | 一致 | manager 或 hr 审核候选 | 保留 `reviewer != target DV creator`；**缺陷：§6.2 表遗漏 `read-content` 及“关系两侧版本”范围（P2-01）**。 |

---

## 7. `admin` 权限边界专项审查

按要求严格区分四类口径：
1. **已批准规则（L-007 D-02、P01-02 §2.1/§10.1）**：`admin` 仅具管理能力，不因管理员身份自动获得正文读取权或业务操作权；`role=admin` 与 `department=admin-dept` 必须严格分离（WP-04 §3.2 正确落实）。
2. **合理的安全候选（WP-04 提出）**：将 `admin` 排除在 `all/tech/tech+admin-dept/admin-dept` 的普通问答正文读取及 `API-08/09` 之外，符合 V0.3 矩阵 L64 与安全最小权限原则。
3. **尚未批准的额外限制（WP-04 存在越界/模糊之处，见 P1-03）**：
   - 将 `admin` 排除在全部 21 个 API 之外（含不需要正文读取权的 `API-01` 导入、`API-03` 撤回），超出了 D-02 原意，属于尚未批准的候选限制；
   - §3.3 L92 与 P04-A29 对 `role_set` 同时包含 `admin` 与 `employee/manager/hr` 施加“运行时 fail-closed 映射冲突拒绝”，属于冻结契约（D-03 同维 OR）未定义的额外规则。
4. **必须由负责人裁定的问题**：
   - `WP04-D08`：明确选择禁止 `PrincipalMappingDomain` 共存、按 D-03 非 admin 角色生效，还是版本化引入 DENY-override；
   - `WP04-D02`：明确 `admin` 对 `API-01`、`API-03`、`API-14` 及独立管理平面接口的权限边界（管理元数据与正文读取必须继续分离）。

---

## 8. HR / manager 职责映射审查

1. **未经批准的业务职责假设**：`ORG-001.md`（§2.3、§3.3）与 `DEP-002.md`（§3）仅规定了模拟企业中的考勤统计、请假审批（≤3 天主管终审、>3 天主管初审+人事复核）与档案保管职责，**没有任何原始依据**表明 `hr/hr` 应当承担知识库 `API-01～05/18/20` 全部内容录入与 Wiki 构建，也无证据表明 `manager/hr` 应跨部门审核全部文档。WP-04 §10.1 虽承认缺少授权原件，但仍将该分组作为唯一候选，需充分揭示风险。
2. **内部死锁与过度限制（P1-01）**：将内容维护限定为 `role=hr AND department=hr` 直接导致 `tech`、`tech+admin-dept`、`admin-dept` 三类文档及其关联 Wiki 无法被构建、校验或修订，属于不可接受的过度限制。
3. **职责分离漏洞（P1-02）**：`hr/hr` 同时落入内容维护与审核发布两类分组，导致 `API-06` 在缺少 `reviewer != Build creator` 约束时存在自建自审风险；即使补齐实例级 `actor != creator`，仍需由负责人确认是否允许 `hr/hr` 同时具备构建与审核能力。
4. **跨部门越权风险**：`审核/发布候选` 设定 `department=UNRESTRICTED`，虽然受限于资源级 `lab:document:read-content`（因此不会越权读取 `tech` 或 `admin-dept` 文档），但对 `hr` Scope（`DEP-002`）和 `manager+hr` Scope（`HR-008`、`AT-008`）具备跨部门审核/发布能力；该项跨部门授权必须由负责人通过 `WP04-D04` 明确批准。

---

## 9. Wiki 权限交集审查

1. **核心规则继承（§4.4）**：正确继承了 L-007 D-03 与 P01-02 规则——Wiki 访问范围不得超过全部有效来源授权范围的交集、逐来源判定、发布时固化权限快照、查询前重验全部来源与当前权限、空交集或状态不完整拒绝发布/读取、不得通过摘要/贡献/引用/错误信息泄漏受限事实。
2. **§8.1 交集示例核验**：
   - `all ∩ hr = hr`：正确；
   - `all ∩ tech = tech`：正确；
   - `manager+hr ∩ tech = role [manager, hr] AND department [tech]`：正确；
   - `tech ∩ admin-dept = 空集`：数学交集正确，但后半句“不能发布一个可被任意用户访问的 Wiki”表述过弱，未明确写出“**必须拒绝发布与读取**”（见 **P2-04**）；
   - “任一来源 Scope 无法解析时，整个 Wiki 资源拒绝服务”：正确，符合 fail-closed 要求。

---

## 10. 29 个测试场景的覆盖情况

- **执行状态核验**：WP-04 §11 L361 与交付报告 §5 L66 均明确声明 **29 个场景（`P04-A01～P04-A29`）仅为未来测试设计，状态全部为 `Not Run`**，未将 `Not Run` 误写为 `Passed`。
- **与正文一致性核验**：
  - `P04-A04`（`hr / tech` 对 `hr` Scope 为 `ALLOW`）、`P04-A29`（`admin + 普通角色` 为 `DENY`）均标注了“按当前候选 / 临时 fail-closed，待裁定”，未冒充已批准；
  - `P04-A12/A13`（`DEP-002` 元数据可见 vs 正文拒绝）、`P04-A19～A23`（L-008/API-19/API-21 独立性）与正文一致。
- **覆盖缺口（见 P2-04）**：缺少 `API-06 reviewer == Build creator`、`API-19 reviewer == DocumentVersion creator`、`department allow-set = []`、非 `admin` 多角色/多部门 OR 正向验证、空交集 Wiki 拒绝发布/读取、撤销后 Wiki 失效、客户端伪造上下文拒绝，以及 `404/403/423` 精确状态码预期。

---

## 11. 八项负责人决策的审查意见

| 编号 | 审查结论 | 具体意见 |
|---|---|---|
| `WP04-D01` | **需拆分修订** | 将维护与审核捆绑，且漏掉 `hr` 审核角色、未揭示 `hr/hr` 死锁（P1-01）及与审核组的子集重叠（P1-02），建议拆分为“内容维护角色/部门归属”与“审核发布角色独立性”两项并提供互斥选项。 |
| `WP04-D02` | **需扩展范围** | 仅询问 `admin` 对 `API-14` 元数据的访问，遗漏了 `admin` 是否可调用非正文管理类接口（`API-01`、`API-03`）及独立管理平面边界（P1-03）。 |
| `WP04-D03` | **清晰合理** | `hr` Scope 采用 `role=hr, dept=UNRESTRICTED` 还是 `role=hr AND dept=hr`，选项明确，无已批准事项伪列为待决的问题。 |
| `WP04-D04` | **需消除耦合** | 建议补充明确 `manager/hr` 审核发布是否允许跨部门，以及若不允许跨部门时对跨部门 Wiki（由多部门来源组成）如何处理。 |
| `WP04-D05` | **清晰合理** | 明确不将研究操作员和 `evaluator` 混入四类基准角色，待负责人指定受控 Principal 与审计规则，符合任务书要求。 |
| `WP04-D06` | **需补充前置依据** | 应显式引用已批准的 L-007 `D-14`（先检索后生成）与 WP-03 `D-API10-01`，说明当前状态为“继承保持关闭”，避免误解为 WP-04 新待决项。 |
| `WP04-D07` | **需对齐 WP-03** | 须显式消解 `access_scope`（ACL 细节）在 P01-03 矩阵与 WP-03 `API-14` 之间的白名单冲突，并纳入 `404/403` 防枚举判定基准（P2-02）。 |
| `WP04-D08` | **需补齐互斥选项** | 必须给出清晰的 3 个互斥方案（禁止映射共存 / 按 D-03 生效 / 引入版本化 DENY-override），否则负责人无法直接裁定（P1-03）。 |

---

## 12. 是否建议修订 V0.1

**是，强烈建议修订为 V0.2。**
应重点解决 `P1-01`（消除 `hr/hr` 与部门隔离文档之间的维护/Build 死锁）、`P1-02`（补齐 API-06 `reviewer != Build creator` 与自审风险处理）、`P1-03`（厘清 `admin` 多角色规则与全排除 21 API 的决策边界），并同步修复 `P2-01～P2-05` 缺陷。

---

## 13. 是否建议提交负责人审批

**否。**
当前 V0.1 存在 3 项 P1 重大设计缺陷，且 §9 的待决事项存在漏项与耦合，若直接提交负责人审批，即便负责人批准 `WP04-D01～D08`，系统仍会在 `DEP-001`、`LC-002`、`AT-003`、`DEP-003` 上发生构建死锁并在 `API-06` 上存在自审漏洞。建议先由编制方完成 V0.2 定向修订并经独立复审闭环后，再提交负责人裁定。

---

## 14. 尚未验证的内容与剩余风险

1. **未执行任何代码构建、数据库与运行验证**：`PolicyGuard` / `PrincipalMappingGuard` 串行化、`CapabilityDecision` 绑定、撤销失效闭包的真实 MySQL 事务并发行为均未验证。
2. **29 个权限场景全部为 `Not Run`**：`P04-A01～A29` 仅为静态设计，未执行单元测试、集成测试或 HTTP 接口测试。
3. **WP-05～WP-09 尚未编制**：JCS 规范化实现库、`evaluator` 场景隔离与 `restricted_external_vault`（WP-09）尚未落位，可能对 `API-11～13` 与 `API-17` 的权限边界提出进一步约束。
4. **D-RELEASE-01 等 WP-03 待决项尚未获负责人裁定**：`API-01`、`API-02`、`API-03`、`API-04`、`API-10`、`API-12` 的部分路径在 WP-03 仍处于门禁关闭状态，WP-04 无法单独解锁这些接口。
