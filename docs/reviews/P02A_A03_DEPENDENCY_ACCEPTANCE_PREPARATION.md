# P02a / A-03 批次｜依赖、fixture 与验收准备

[Codex Plus/后端开发与验收准备] [P02a / A-03 集中批次] [2483115dad6601e5011f3aa28a755b8bc6640a42]

本文是离线准备件。下文用例全部为 Not Run。表名是冻结设计和实际迁移中的既有表。合成标识仅用于描述待获批夹具，不定义角色、权限值、Release 或生命周期的新规则。

## 1. 准入和恢复顺序

| 任务 | 固定前置与当前阻塞 | 下次取得证据后第一步 |
| --- | --- | --- |
| A-03.1 | A-02.1 尚欠连接身份、真实 63 表/129 FK、MySQL 字典与负责人验收。G0-06 关闭。WP-04 具体角色配置按 G0-09 待批。 | 在批准的独立 Lab 和测试身份上验证共享 Guard 下的权威读回，再接已获批的只读能力。 |
| A-04 | A-01 骨架已有，当前允许离线源码。G0-05 未授予本轮 Java 构建或测试执行。WP-05 D-17、资源预算、冻结对象 Profile 及三语言一致性待批或验证。 | 先确认实现与依赖/BOM/制品和 Profile，批准后执行 Java/Node/Python 独立向量。真实持久化另待 A-02.1 与 G0-06。 |
| A-05.1 | A-02.1、A-03.1、A-04 尚未全闭环。存储通道、Normalization Profile 和获批语料仍未接线。 | 取得同一权威事务下 Root/DV/权限视图，再用已核验对象存储键取字节、校验身份和双摘要。 |
| B-01 | 等 A-02.2、A-03.1、A-04、A-05.1；§4.5 未获单独 fixture 授权仅可编制规格。P1-02 与真实持久化证明未关闭。 | 负责人先批准 Lab 指纹、隔离 schema、最小身份、合成文件与 hash、装载/清理命令与 DML 范围。先闭合 FK/UK，最后运行非空组件验收。 |
| A-03.2 | 等 A-02.2、A-03.1、B-01 第一层及对应权限批准。 | 把已验 B-01 同步失效组件接入相应事务所有者，完成第二层跨入口验证后再走启用审核。 |

[WP-07 §4.5、§5.4、§8.1](../tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md) · [PR #8 最新独立复审](https://github.com/zoujunh/OA-Knowledge-Lab/pull/8#issuecomment-7516485187)

## 2. A-03.1 只读权威链与用例

服务端认证上下文解析 Principal，拒绝请求 Header、Body 或 URL 直接注入主体、角色、部门或权限域。在当前读中取得共享 PolicyGuard 再 PrincipalMappingGuard，按稳定域键和 WP-03 全序。校验 `experiment_principal.enabled`、`principal_membership` 域/维度、Guard 与当前 `principal_mapping_domain` version/hash 完全一致。按活跃 `access_scope_binding` 与 `policy_binding` 查询唯一成对关系，核对根、有效作用域、ACLVersion、PolicyVersion/Definition 和 JCS hash。零条、重复、错域或版本/hash 不一致均拒绝，应用层不能以 DV.access_scope_id 或缓存补授。索引/检索前的暂定授权在受保护响应前，按 §2.9 重新在共享 Guard 下 current-read。CapabilityDecision 保留主体、资源、操作、Policy 域/版本/hash 与 Mapping 域/版本/hash，先判断可见性，再分别评估正文读取及操作 capability。角色内部 OR、部门内部 OR、两维 AND，只有明确的 UNRESTRICTED 才可省略相应谓词。

| 准备用例 | 给定条件与断言 | 追踪 |
| --- | --- | --- |
| RO-01 有效身份 | 用负责人批准的合成角色/策略绑定和启用主体；限定域获准元数据与单一操作，正文缺许可必须拒绝。分别切换独立正文授权及操作授权，验证不可相互替代。 | W04、TR-A-03.1 |
| RO-02 无效或伪造主体 | 未认证、未知或禁用的服务端主体；尝试伪造 Header/Body 身份。拒绝且零副作用。按 WP-03 在实际边界区分无有效 Principal、不可见、可见但无 capability、权威依赖不可用，不泄漏对象存在或 ACL。 | W04、WP-04 §8 |
| RO-03 跨域和 admin | D-A、D-B 有相同合成角色键但不同域。D-A 身份不得因同名访问 D-B 受限正文；admin 管理标识不推出正文或未签发操作许可；空匹配拒绝。 | W04、WP04-D01A/B、D02、D08 |
| RO-04 锁后撤销与依赖故障 | 初筛后变更 Guard version/hash 或禁用 Principal，权威响应前复核失败，旧对象或结果不返回。依赖不可用和不一致时不使用过期缓存。 | W04、RACE-09/10 |

[WP-02 表 8～20、§4.1](../design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md) · [WP-03 §§2.3、2.6–2.9](../contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md) · [WP-04 §§7–9](../design/P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.2-R1.md)

## 3. A-05.1 Raw 只读接线验收

按 `logical_document` PK 和 `(namespace,stable_doc_key)` UK 对账根及 guard identity。按 `document_version` PK 与复合 `(logical_document_id,document_version_id)` 读版本，校验归属、选定的 normalization version、元数据来源和双存储键。只有权威权限满足时才可向上层交付已验证的 Raw 和 Canonical，元数据输出不返内部存储键或受限内容。不得从 URL、自传路径、Git OID 或一个内容摘要猜测另一条字节流。实际接线必须验证不可变对象与登记摘要相符、两种输入独立、严格 UTF-8 Canonical、调用前后权限时效与引用一致。内容漂移、缺件、错根/错版本、错哈希、错 normalization version 一律拒绝。A-05.2 写入、Release 成员或发布状态均不纳入本准备。用例映射 W01/W03/W04、TR-A-05.1。

## 4. B-01 非空组件 fixture 规格

### 装载清单

使用新空隔离 schema，先验证九份迁移、FK/UK/CHECK 与独立实例/账号，FK 始终启用。由获批的一次性测试装载器按依赖图建根，再通过 B-01 共用校验和事务路径构造两个 Manifest。内存对象只能用于离线 byte/unit 测试，不作为这组验收证据。不得执行真实发布或构造虚假的可服务状态。

| 顺序 | 合成锚点 | 已有物理形状和断言 |
| --- | --- | --- |
| 1 | 权限域 D-A、D-B，主体 P-A、P-B | 映射域及 Guard、Principal、各域 membership；权限版本/定义、PolicyGuard 和批准的合成作用域/ACL。域内指针 version/hash 等值；ACL/Binding 的文档依赖在根就绪后装配。 |
| 2 | DOC-SHARED / DV-S1、DV-S2，DOC-OTHER / DV-O1 | 先写稳获准的 Raw/Canonical 双字节，记录全部绝对内容 SHA-256 和 normalization 版本，再装配 LogicalDocument、DV、适用 Section 与权威绑定/依赖行。用例无已批准 Release 时不伪造带强制 Release FK 的证据。 |
| 3 | TOP-A、TOP-B、TOP-C | TOP-A → DV-S1 和 TOP-B → DV-S1 使用不同 mapping_id。TOP-C 只映射 DV-O1。目标主题均以合法空根与 unavailable 双空指针开始，再经组件构造成员和不可变版本历史。 |
| 4 | 旧快照、闭包和代次证据 | 从两类根核对历史与 current；有明确批准且合法的 Build 形状才装配 Snapshot/Entry/Ref 或旧发布指针，复用全部现有 FK，不经 B-07。若不具备，停用对应“旧已服务 Build”正例并将其列为阻塞。 |

Source v3 根按 WP-05 §7.2 具备 schema、LogicalDocument ID、版本和恰好八数组 `document_versions`、`relations`、`access_scope_bindings`、`document_reviews`、`claim_inventory_attestations`、`amendment_scope_refs`、`policy_bindings`、`principal_mapping_snapshots`。仅在上游字段可构造时装配，空数组显式存在。Topic v1 根含 schema、topic_key、版本、`source_topic_mappings`，按无符号 UTF-8 mapping_id 排序，根和成员历史独立保存，键不重新编号。冻结 Profile 所要求的 JCS bytes/hash 对账后才可推进版本，重复键、错绑、漏项与多项都拒绝。

### 事务与可观察证据

| 准备用例 | 明确预期和取证 |
| --- | --- |
| B01-01 共享来源真实变化 | DV-S1 的获准权威输入确实变化，正反关联枚举均得到受影响 `{TOP-A, TOP-B}`。DOC-SHARED 的 Source root version 恰加一次并记录历史；若 Topic 规范成员数组未变，Topic root version/hash 保持。对 TOP-A/B 按适用路径同步处理 E/N、Availability、过时候选与双指针；TOP-C 的所有根、代次、指针及状态逐项等值。 |
| B01-02 实际映射改变与 no-op | 对批准的首次成员装配，成员与不可变历史定位需同 topic/doc/DV，Topic 根规范数组实际变化才推进。重放无变化的相同投影不二次进位。DV-S1→DV-S2 的重绑或退休后再加仅在 O09 裁定后作为正例，当前应拒绝并验证零写。 |
| B01-03 正反差集 | 分别制造缺失、多余、重复、错绑或旧版本的映射、依赖或 Ref。若物理约束已阻止构造则保留拒绝证据，禁止关闭 FK。组件必须从权威根重枚举，核对正反集合与元组，拒绝且验证没有新历史、代次变动或部分指针更新。 |
| B01-04 锁后变化 | 用两条批准的物理连接和独立 observer 编排 T1 暂定发现、T2 提交新旧依赖，T1 获锁后 current-read 发现集合扩大/缩小或映射版本变更。T1 整笔回滚，释放全部锁，从首层重新发现，禁止后补较低层锁。留存真实等待、事务 ID、锁集合与已提交差异。 |
| B01-05 CAS 与回滚 | 对 TOP-A/B 只让第二个主题的期望代次或任一受保护引用不匹配，核对第一个主题也无变更。对事件入队/历史插入注入失败，同事务新根、成员、索引指针、成功 Audit 和 Outbox 均无残留。失败控制结果按 A-02.2 独立失败事务记录，不冒充成功事件。 |

发现集合后遵循 Record→Attempt→PolicyGuard→PrincipalMappingGuard→LogicalDocument/版本及相关实体→WikiBuild→TopicMappingManifest→90 层→TopicGeneration→SearchIndexGeneration→事件的冻结细顺序，隐含 FK 父行先纳入闭包。候选 Build 与有效发布指针分别处理。指针、Availability 与代次发生适用改变时在同一事务内完成，异步 B-08 只处理提交后的派生工作。最终由独立读回会话复核源和主题当前/历史根、版本/hash、差集、代次/指针和无关主题，归档批准清单、原始字节哈希、命令、会话证据及清理记录。验收关联 W08/W09、RACE-08/09/12/12B/13/14，以及适用 RACE-16/17。

## 5. A-03.2 写入和撤销验收准备

在 A-02.2、A-03.1、B-01 均满足后，由相应事务所有者用 A-02.2 预约对应 Record/Attempt，保护 PolicyGuard→PrincipalMappingGuard 的旧域与新域并按各层稳定键排序。新建不可变 Policy/ACL 版本，对照当前 binding、映射和权威版本，按正反域/文档/主题闭包执行重枚举和多主题 CAS。到期或撤销必须阻止旧 Wiki/旧索引继续服务。读取、发布和提交流程复核代次和全部来源。

最小测试按单域 ACL 撤销、跨域迁移、同步双主题失效与无关主题不变、CAS 单点失败全回滚、交错发布/撤销、同键回放无重复成功 Audit/Outbox 分组。保留 Record/Attempt/Guard 锁序、旧/新集合、回滚证据及独立数据库读回。按 WP-08 W04、RACE-03/05/09/10/10C/10D/10D-B 取证，不能用 sleep 或 Mock 替代。权限写入、旧新域数据、Manifest history、代次/双指针、成功审计和 Outbox 在同一权威事务提交。外部副作用仍受 P1-02 阻塞，G0-09 未批准的映射与对应入口关闭。

[WP-08 用例与追踪](../acceptance/P01_IMPLEMENTATION_TEST_MATRIX_V0.2.md) · [WP-06 环境与专项授权](../design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.4.md)
