# WP-04 V0.2｜ChatGPT 独立复审报告

- **工作包**：P01-04 / WP-04 Capability 与角色映射
- **复审结论**：**FAIL｜暂不建议负责人审批**
- **复审对象 Commit**：`e90307d886d24739d43b40130d5521bd070afe2d`
- **复审对象分支**：`docs/p01-04-implementation-spec`
- **候选规格 Blob**：`1efa13db2d58f82e208573f21cb18a15fc823309`
- **修订报告 Blob**：`6f779f317920228c8117874fab8c9ab0b5b8da84`
- **复审日期**：2026-12-07
- **复审方式**：直接读取 GitHub 固定版本；对照 P01-02 冻结契约、P01-03 V0.3-R2、WP-03 V0.3 和 V0.2 全文；未执行数据库、DDL/DML 或运行时测试。

## 1. 总体结论

V0.2 已实质解决 V0.1 的多项问题，不能视为无效返工：

- P1-01：提出部门内维护、受控跨部门维护、保守关闭三种候选，取消唯一 `hr/hr` 维护绑定。
- P1-02：API-06 已明确继承 `reviewer != Build creator`，且无单人流程例外。
- P1-03：移除未批准的运行时 DENY-override，明确 admin 边界及互斥候选方案。
- P2-01：API-16/19/21 已补齐正文读取门禁，API-21 覆盖关系两侧版本。
- P3-01/P3-02：来源快照标注和 manager/hr 角色表述已修正。

但本轮独立复审发现一项新的核心语义冲突，以及 P2-02～P2-05 的若干剩余问题。修订报告所称“10 项全部解决”尚不能作为独立验收结论。

**当前建议：不批准 WP-04 V0.2；仅要求局部定向修订，不推翻 V0.2 已完成内容。**

## 2. GitHub 固定版本核验

- 目标分支当前 HEAD 与复审 Commit `e90307d886d24739d43b40130d5521bd070afe2d` 完全一致。
- 相对复审基线 `5f40301f5b708defb43a0d8bdd47954cf9a65e9b`：ahead 1、behind 0。
- 本次交付提交只涉及：
  1. `docs/design/P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.2.md`（新增）
  2. `docs/reviews/WP-04_V0.2_REVISION_DELIVERY_REPORT.md`（新增）
  3. `docs/PROJECT_STATUS.md`（状态更新）
- 三个文件的 Blob SHA 与 Antigravity 交付信息一致。
- 未发现本次提交修改 V0.1 历史文件、P01-02 冻结文件、P01-03 数据集或 WP-03 V0.3。

## 3. 阻断问题

### P1-04｜多部门 Principal 语义与“tech ∩ admin-dept 必为空”发生内部矛盾

**涉及位置：**
- V0.2 §3.3：Principal 同一维度允许多个有效映射值。
- V0.2 §4.4、§6.1.3、§8.1：将 `tech ∩ admin-dept` 一概定义为空，并要求任何单一或跨部门主体都不得构建、发布或读取。
- V0.2 P04-A34：明确将 `employee / {tech, finance}` 多部门 Principal 作为有效映射并预期 ALLOW。
- V0.2 P04-A35/P04-A36：将包含 tech 与 admin-dept 来源的 Wiki 一概判定为 DENY。

**冻结依据：**
- P01-02 原始逻辑模型 `docs/design/P01_LOGICAL_DATA_MODEL_V0.2.md`（Blob `2d039b92a2d875eaaa4aa83b2fd550492884aee2`）定义 `ExperimentPrincipal.role_set` 与 `department_set`。
- L-007 D-03（`P01_02_OWNER_DECISIONS_V1.0.md` Blob `0801407e80b793c3394b5c99e178d227610afcbc`）规定同维 allow values OR、角色与部门维度 AND，并要求 Wiki 权限不超过全部来源权限交集。
- P01-03 V0.3-R2 `ACCESS_SCOPE_MATRIX.md`（Blob `23039268a42100a3f1f374f7a5f2272e7fac02d9`）定义 `tech+admin-dept` 为技术部或行政部员工任一部门可读。

**问题：**

若 Principal 的 `department_set={tech,admin-dept}`，且其 role 命中来源角色 allow-set，则该 Principal 可以分别通过 tech 来源和 admin-dept 来源的权限检查。因此，按“可访问 Principal 集合”计算，两份来源权限的交集并不必然为空。

V0.2 一方面承认多部门 Principal 并设计 A34 正向测试，另一方面又将两个部门标签的 allow-set 直接相交并断言所有跨部门 Principal 均不得访问，二者不能同时成立。

**整改要求：**

1. 明确 Wiki 交集是对“有效 Principal 授权谓词/主体集合”求交，而不是简单对部门 allow-set 字符串数组求交。
2. 对每个来源分别按当前 Principal 的完整 role_set/department_set 计算权限；只有不存在任何满足全部来源约束的有效 Principal 时，才判定有效交集为空。
3. 新增正向测试：一个合法多部门 Principal 同时满足 tech 与 admin-dept 来源时，可按两侧权限共同读取；新增单部门 Principal 的拒绝测试。
4. 若项目实际意图是禁止任何 Principal 同时属于多个部门，则必须将其作为独立候选不变量提交负责人批准，并同步移除/重写 A34；不得一边允许多部门映射，一边把所有跨部门交集静态判空。

该问题影响 Wiki 权限交集的核心语义，未解决前不能验收。

## 4. P2 剩余问题

### P2-02｜API-14 决策与 404/403 规则仍有覆盖不一致

1. V0.2 §5.1.2 将 API-02（读取旧正文路径）和 API-10（获批后）纳入 body_visibility 前置检查；但 WP04-D07B 方案 A 的接口范围 `API-04～09、API-15～21` 漏掉 API-02/API-10，决策影响范围也漏掉这两个接口。必须统一。
2. WP04-D07A 方案 B 允许 API-14 增加脱敏 `access_scope`、`expiry_date`、`category`、`department`。这些字段超出已采用 WP-03 V0.3 API-14 白名单。若负责人选择方案 B，必须明确先完成 WP-03 的版本化契约修订及批准，不能仅凭 WP-04 决策直接扩展 API 响应。
3. 方案 A 应继续作为当前默认候选；不得在本轮直接修改 WP-03 V0.3。

### P2-03｜撤销失效链基本补齐，但全局锁序摘要不够精确

V0.2 §7.3 已补入 mapping version/hash 递增、旧 CapabilityDecision 失效、WikiBuild stale、active_build_id 清空、BuildSourceRef 退休及闭包变化整体回滚，方向正确。

但其锁序只写了 `Policy/ACL/Binding(60)`、`Review/Inventory/Scope(70)`、`Contribution/Snapshot/Ref(90)`、`Events(120)` 等分组，没有保留冻结技术契约中的完整 `entity_type_rank` 顺序；layer 90 也未逐项列明 `SourceTopicMapping`、`PrincipalMappingDependency)，layer 120 未区分 `PublicationEvent` 与 `AuditEvent`。

冻结依据：`P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md` Blob `adfdf96931238f8e0c4e924982dac55841eb90a4` §3 的完整三元锁序表。

**整改要求：** V0.2 §7.3 应明确引用冻结 §3 的完整锁序表并声明逐项继承，或完整列出全部 `(lock_layer_rank, entity_type_rank, entity_type)`，不得用分组简称替代实现级顺序。

### P2-04｜42 项测试仍有不确定预期及一项逻辑不可能的 403 测试

**P04-A42 存在直接矛盾：**

其前置条件明确为 `employee/finance` 对 DEP-002 元数据可见、正文不可见；但又用同一 Principal 调用 API-18，试图同时验证“可见但缺操作 capability → 403”。

冻结 API-18 要求同时具备目标 DocumentVersion 的 `lab:document:read-content`。在该前置条件下，正文不可见应先按资源可见性返回 404，不可能用同一个测试条件验证 403。

应拆成两个独立用例：

- 404 用例：Principal 缺少目标 DV 正文读取权，调用 API-09 或 API-18，预期 `404 NOT_FOUND_OR_NOT_VISIBLE`。
- 403 用例：Principal 已具备目标 DV 正文读取权，但未获 API-18 operation capability，调用 API-18，预期 `403 ACCESS_DENIED`。

另外，以下场景仍有多个互斥预期，不能算作精确测试断言：

- A16：`401` 或 `404/503`；
- A19/A20/A23/A30：`403 ACCESS_DENIED` 或“冻结独立性拒码”；
- A24：`404/403`；
- A26：`403/404`；
- A35：只写“契约/门禁错误”，没有确定 HTTP 状态及错误码；
- A36/A37：`404` 或 `423`；
- A38～A41：`400`、忽略客户端值或 `404` 之间未按请求渠道拆分。

**整改要求：**

1. 每个测试用例只保留一个确定的前置条件和预期结果。
2. 将认证缺失、映射不完整、权威依赖不可用分别拆分，不混用 401/404/503。
3. API-06/15/16/21 的独立性拒绝使用冻结契约已有的通用错误语义；API-19 使用明确规定的 `403 REVIEWER_NOT_INDEPENDENT`。不得虚构未冻结的专用错误码。
4. 对空交集拒绝若冻结 API 尚无专用错误码，应明确记录“错误码尚未定义，需版本化契约澄清”，不得用“契约/门禁错误”冒充精确断言。
5. 来源撤销后 Wiki 的 404/423 应分别按“对象对该 Principal 不可见”与“TopicGeneration unavailable”建立独立测试。
6. 客户端伪造身份字段按 Header、Body、URL/Query 分别验证；断言服务端只使用认证上下文，不接受客户端覆盖。若采用忽略策略，不能把正常业务结果一概写成 DENY。

42 项均为 Not Run 的状态标注正确，本项问题是测试规格本身尚不够精确。

### P2-05｜负责人决策表仍有重复决策及选项未完全定型

1. **WP04-D06 不应作为新的负责人待决事项。**
   - L-007 D-14 已批准先完成检索层实验、预算/隐私/数据传输边界批准前不调用付费生成 API。
   - WP-03 V0.3 中 `D-API10-01` 实际状态是 `NEEDS_OWNER_DECISION`，其 423/RESOURCE_NOT_READY 响应、身份审计和部署策略仍属候选。
   - 因此应将“生成能力继续关闭”写为继承 L-007 D-14 的既定状态；将“API-10 对外禁用响应及审计细节”标记为继承 WP-03 的待决事项，不得把 `D-API10-01` 描述成已批准，也不应在 WP-04 重新要求负责人批准一次 D-14。
2. **WP04-D01A 方案 A 内部仍有角色映射二义性**：角色表写 `[hr, manager]`“或”`[employee, manager, hr]`，但 D01A 并未把该差异拆成明确子选项。负责人选择方案 A 后，仍无法确定 employee 是否获得内容维护 capability。应拆分子选项或给出唯一明确候选。
3. **WP04-D07A 方案 B** 必须增加“WP-03 V0.3 API-14 需另行版本化修订并获批”的前置条件。
4. 决策表中的依赖关系应保留。例如 D01B 依赖 D01A；不得宣称所有事项完全无耦合。

## 5. 原始 10 项问题关闭状态

| 原审查问题 | 独立复核结果 |
|---|---|
| P1-01 内容维护死锁 | 基本解决：已给出候选方案；D01A 方案 A 的角色集合仍需明确 |
| P1-02 API-06 自审 | 已解决：强制 reviewer != Build creator，无单人例外 |
| P1-03 admin 与 D-03 冲突 | 已解决：不再将运行时 DENY-override 当作既定规则，提交互斥候选 |
| P2-01 API-16/19/21 read-content | 已解决 |
| P2-02 API-14 白名单及 404/403 | 部分解决：主白名单已对齐，决策范围与版本化前置条件仍需修订 |
| P2-03 撤销失效链 | 部分解决：失效内容基本补齐，锁序表述需精确化 |
| P2-04 测试覆盖 | 部分解决：数量及场景覆盖增加，但 A42 不成立且多项预期不唯一 |
| P2-05 负责人决策 | 部分解决：拆分已完成，但 D06 与已批准/待决事项边界仍不准确，D01A 仍有子选项歧义 |
| P3-01 来源分支/Commit/Blob | 已解决 |
| P3-02 manager/hr 表述 | 已解决 |

## 6. 本轮复审边界

- 已核对 GitHub 固定版本及候选规格全文。
- 已核对 P01-02 D-02/D-03/D-14、L-008、逻辑数据模型中的 ExperimentPrincipal role_set/department_set。
- 已核对 P01-03 V0.3-R2 AccessScope Matrix。
- 已核对 WP-03 V0.3 API-06、API-14、API-18、API-19、API-21 及 D-API10-01 状态。
- 已核对 21 个 API capability 行、42 个测试场景编号、10 个负责人决策编号。
- 未执行任何数据库、DDL/DML、HTTP、并发或真实权限测试；42 项仍为 Not Run。

## 7. 最终意见与下一步

**WP-04 V0.2：FAIL，暂不提交负责人最终审批。**

建议仅进行一次小范围 V0.2-R1 定向修订：

1. 解决 P1-04：多部门 Principal 与 Wiki 来源交集的语义冲突。
2. 修复 P2-02：D07B API 覆盖范围及 D07A 版本化前置条件。
3. 修复 P2-03：完整继承冻结三元锁序。
4. 修复 P2-04：拆分 A42，统一测试的唯一预期状态码。
5. 修复 P2-05：D06 状态归位，明确 D01A 角色集合，补充 D07A-B 的 WP-03 修订前置条件。

不修改 P01-02 冻结文件、P01-03 数据集、WP-03 V0.3、V0.1 历史文件或其他已验收工作包。

本报告不授权 WP-05、WP-06 或 P02。完成定向修订并通过第二轮独立复审后，再交负责人逐项裁定。

**最终状态：**
- `WP04_V0.2_INDEPENDENT_REVIEW: FAIL`
- `STATUS: WAITING_FOR_TARGETED_REVISION`
- `OWNER_ACCEPTANCE: NOT_GRANTED`
- `P02_AUTHORIZATION: NOT_GRANTED`
