# P01-02｜MVP 技术契约 V0.2.3 修订补丁

- 固定修订基线：864084296a6b790c28fdcdbe2835dc6c6e4104d6
- 适用前序：V0.2、V0.2.1、V0.2.2 候选补丁；本文件只覆盖明确列出的修订点，必须与前序版本合并阅读。
- 状态：**V0.2.3 候选修订，待第五轮 03 独立复审；未冻结、未实施。**
- 适用范围：独立 OA Knowledge Lab，不改变正式 OA。
- 本补丁不定义 SQL、物理表、数据库隔离级别或锁语句，不授权软件安装、模型运行、付费 API、数据库连接/DDL/DML、代码实现、P01-03、P01-04、P02 或正式 OA 变更。

## 1. 版本继承与问题范围

V0.2.3 继承负责人已批准的 L-007（D-01～D-18）及 L-008，不新增或改写负责人决策。V0.2.2 已对 P1-05、P1-06、P1-08 形成设计层基本闭环；本补丁不宣称这些问题已通过实现验证。

本轮候选修订覆盖：
- P1-09：来源—关系—主题映射的发现与权威锁定必须形成一致性边界；
- P2-10：补齐所有参与写入与集合发现的实体锁序；
- P2-12：为 QueryRun 增加受控、不可变的输入复现引用；
- P2-13：细化 RACE-01/03/05/07，并新增 RACE-08；
- P2-15：枚举 asOf 输入别名、Header 名称及代理转发处理；
- P2-16：定义 BuildSourceSnapshot 集合级规范化清单与哈希验证；
- P2-17：定义多次 partial_amends 的 claim 身份、链式映射和冲突失败规则。

## 2. P2-16｜BuildSourceSnapshot 集合级完整性

### 2.1 权威来源集合

每个 WikiBuild 必须引用一个不可变 BuildSourceSnapshot manifest。该 manifest 表示实际参与该 build 的**全部必需来源版本**，由服务端根据候选内容的依赖关系生成，不接受客户端裁剪、补写或替换来源集合。

- 一个 build 内每个 document_version_id 最多一条来源项；唯一性候选键为 build_id + document_version_id。
- manifest 中的每一项均为 required_for_build=true。可选检索候选不得混入 BuildSourceSnapshot；未参与最终构建的候选不属于来源清单。
- manifest 的来源项必须与权威 BuildSourceSnapshot 明细行一一对应；缺失、重复、额外、无法归属 build 或 required_for_build=false 的明细均视为不完整。
- 来源集合、关系 scope 引用和权限快照均由服务端权威数据推导；客户端提供的 sourceManifestHash 仅作为 If-Match 期望值，不具有决定来源范围的权限。

### 2.2 规范化与集合哈希

候选规范化算法标识为 build-source-snapshot-jcs-v1：

1. 使用固定 schema_version、build_id、topic_key 和 sources 数组构成 manifest 根对象。
2. 每条 source entry 包含 document_version_id、logical_document_id、raw_bytes_sha256、canonical_text_sha256、normalization_version、captured_source_epoch、access_scope_id、policy_version、policy_hash、acl_hash、published_at、effective_from、valid_until_exclusive、withdrawal_event_at 及 relation_scope_refs。
3. 所有时间值先转换为 UTC RFC 3339 规范形式；空值必须显式表示为 null，不允许同一字段在缺失与 null 之间含混切换。
4. sources 按 document_version_id 的 UTF-8 字节序升序排列；relation_scope_refs 按 relation_id、scope_id 的 UTF-8 字节序升序排列。重复键直接拒绝，不得依赖数据库自然返回顺序。
5. 根对象及所有成员采用 RFC 8785 JSON Canonicalization Scheme（JCS）生成唯一 UTF-8、无 BOM 字节序列；不对字符串进行隐式 trim、大小写折叠或 Unicode 归一化。
6. 每条 source entry 先对除 snapshot_entry_hash 外的固定字段按同一 JCS 规则规范化并计算 SHA-256，得到 snapshot_entry_hash；该值随后作为 entry 字段参与根 manifest。根对象除 schema_version、build_id、topic_key、sources 外，还必须包含按 logical_document_id 排序的 source_mapping_versions 与 source_mapping_hashes。
7. 对完整根 manifest 的规范化字节计算 SHA-256，得到 build_source_snapshot_hash。WikiBuild 必须保存相同 schema_version、source_mapping_versions、source_mapping_hashes 与 aggregate hash。

JCS 的实现库、精确版本和跨语言测试向量留待获授权的 P01-04 实施规格锁定；本轮只冻结候选序列化语义，不选择具体实现依赖。

### 2.3 完整性门禁

发布 API 与所有 Wiki 派生内容读取 API 均必须按以下顺序验证：

1. 读取 WikiBuild 声明的 manifest schema_version、build_source_snapshot_hash 和 build_id。
2. 按 build_id 读取全部 BuildSourceSnapshot 明细；验证唯一性、必需字段、required_for_build、关系 scope 引用完整性。
3. 将明细按 2.2 规范化，重新计算 aggregate hash。
4. 验证明细集合与规范化 manifest 的来源 ID 集合精确相等，且 hash 与 WikiBuild 保存值一致。
5. 逐来源重验 raw/canonical hash、normalization version、生命周期、完整替代/局部修订链、ACL/Policy hash 和当前 Principal 正文权限。
6. 只有所有检查均通过，才允许发布或返回该 WikiBuild 的派生内容。

任一来源缺失、重复、额外、哈希不符、scope 未解析、required source 被裁剪、策略快照不一致或权威状态不可用，整个 WikiBuild 派生内容 fail closed。不得只验证当前 evidence 对应的一行，也不得因 generation 未变化或索引尚未清理而跳过集合校验。

## 3. P1-09｜来源级串行化与完整 affected topic set

### 3.1 安全不变量

对来源撤回、来源生命周期变化、ACL/Policy 收紧及其他会使来源不再可用的权威变更：

- 所有当前 Active，以及状态为 building、validated、pending_review 或 ready 且尚未 stale/failed/rejected 的候选 Build 中依赖该来源的主题，必须进入同一 affected topic set。
- 失效事务不得遗漏并发新增的 WikiContribution、BuildSourceSnapshot、DocumentRelation、AmendmentScope 或 source-to-topic mapping。
- 所有受影响 TopicGeneration 必须同一权威事务全成全败；不得出现来源变更成功而任一受影响主题仍保持可服务的 Active 指针。
- 旧候选不得在失效事务之后重新发布；索引异步清理不能替代权威失效。

### 3.2 稳定来源级 guard

LogicalDocument 是跨版本稳定身份，作为来源关系写入的逻辑串行化根。候选规则如下：

- 任何会创建、修改或删除某 LogicalDocument 下 DocumentVersion、DocumentRelation、AccessScope/ACL、DocumentReview、AmendmentScope、WikiBuild 来源依赖、WikiContribution、BuildSourceSnapshot 或 source-to-topic mapping 的写事务，必须先取得该 LogicalDocument 的排他 guard。
- 一条 DocumentRelation 涉及 source 与 target 两个 LogicalDocument 时，必须同时取得两端 guard，并按 logical_document_id 稳定升序锁定。
- 一个 WikiBuild 涉及多个来源时，必须先收集其全部 logical_document_id，并按稳定升序取得全部 guard；不允许先锁某个 TopicGeneration 再补锁来源 guard。
- 创建新 DocumentVersion、添加新 topic contribution、创建 BuildSourceSnapshot 或修改关系映射，均必须遵循同一 guard 协议。不能只锁已存在的子映射行，因为不存在的子行无法提供插入互斥。
- 所有 guard 必须对应稳定存在的 LogicalDocument 权威记录；不存在、无法锁定或无法确认所属逻辑文档时拒绝该写事务。
- Principal/role/department 映射变更必须取得对应 PrincipalMappingGuard 排他保护；读取该映射的写事务取得共享保护。所有 PrincipalMappingGuard 与 PolicyGuard 按 guard_key 稳定排序后再取得 LogicalDocument guard。
- 若一个 AccessScope 被多个 LogicalDocument 共用，任何会改变该 scope 的写事务必须先取得 PolicyGuard 排他保护，并按稳定 ID 锁定全部受影响 LogicalDocument guard；无法完整枚举受影响根集合时拒绝变更。

### 3.3 映射版本与 current-read

LogicalDocument 增加单调递增的 source_mapping_version。以下任一权威关系发生新增、删除、变更或可用性变化时，必须在同一事务递增相关 LogicalDocument 的 source_mapping_version：

- DocumentVersion 与 DocumentRelation；
- AccessScope、ACL 或来源级 Policy 关联；
- DocumentReview 与 AmendmentScope；
- WikiContribution、BuildSourceSnapshot；
- source-to-topic mapping；
- 来源撤回、失效或其他改变其可作为 build 输入资格的权威状态。

取得全部 guard 后，服务端必须使用能够读取最新已提交权威值的 current/locking read 重新读取关系、权限和映射集合。不得复用取得 guard 前建立的旧一致性快照来计算最终 affected topic set。

服务端对每个相关 LogicalDocument 记录 source_mapping_version，并计算该来源映射集合的确定性 hash。候选算法标识为 source-mapping-manifest-jcs-v1：使用 RFC 8785 JCS、UTF-8 无 BOM；manifest 固定包含 logical_document_id、source_mapping_version、相关 DocumentRelation、scope_manifest_hash、DocumentReview hash、AmendmentScope、WikiContribution、BuildSourceSnapshot 依赖、SourceTopicMapping 及关联 AccessScope/Policy 版本与 hash。各集合按稳定 ID/复合键排序，重复键拒绝，空值显式为 null；对规范化 manifest 字节计算 SHA-256。集合必须覆盖 Active 与仍可能发布的候选 Build 依赖，排除 failed/rejected/stale 等不可发布候选。P01-04 锁定 JCS 实现库和跨语言测试向量，但不得改变上述字段范围和排序语义。

### 3.4 affected topic set 发现与锁定协议

1. **仅作初步发现**：可先进行非权威读取，估算可能涉及的 DocumentVersion 和 LogicalDocument 集合；该结果不能直接用于失效。
2. **确定根集合**：根据初步发现取得全部候选 LogicalDocument guard，按稳定 ID 升序锁定。
3. **重新计算闭包**：在 guard 保护下使用 current/locking read 重新计算来源关系闭包、ACL/Policy 影响范围、Active/可发布 Build 依赖和完整 affected topic set。
4. **闭包扩展处理**：若重新计算发现尚未持锁的 LogicalDocument，必须回滚当前事务，扩大根集合后从第 2 步重新开始；禁止在已持有较大 ID guard 后临时补锁较小 ID guard。
5. **版本/哈希复核**：记录每个 LogicalDocument 的 source_mapping_version 与 mapping hash；在更新 TopicGeneration 前及提交前复核仍一致。任何变化均回滚并按幂等规则有界重试，超限返回 409。
6. **锁定主题**：将完整 affected topic keys 去重并按 topic_key 字典序升序锁定全部 TopicGeneration；新主题若尚无权威行，必须在同一 guard 保护下按确定性规则创建或使操作失败，不得静默跳过。
7. **原子失效**：在同一权威事务中应用来源/ACL/Policy 变更，对每个 affected topic 递增 source_epoch 与 publication_generation、清空 active_build_id/active_index_generation_id、置 availability_state=unavailable，并写入不可变审计/失效事件。
8. **最终复核与提交**：再次验证 source_mapping_version/hash、affected topic set 和 TopicGeneration 更新集合完全一致；全部成功才提交。任何缺项、超时、死锁、哈希不符或权威依赖不可用均整体回滚。

### 3.5 并发发布必须使用相同屏障

任何会使来源进入新主题、创建 WikiContribution、BuildSourceSnapshot 或 source-to-topic mapping 的 Build 创建/发布路径，必须先取得相同的 LogicalDocument guard，再写入关系集合并递增 source_mapping_version。

- 发布先取得 guard 并提交：撤回随后取得 guard，重新读取映射，必须发现新增主题并一并失效。
- 撤回先取得 guard 并提交：并发发布等待；恢复后必须发现来源已撤回或 source_mapping_version 已变化，候选发布返回 409 并置 stale，不得激活。
- 不允许只在 API-03 撤回路径实现 guard；API-04 构建候选、API-07 Wiki 发布、API-16 Raw 发布及所有关系/权限变更路径必须共同遵守。
- 任何写路径不能证明遵守相同 guard 与版本协议时，不得写入可被发布或查询使用的映射。

### 3.6 事务失败、重试与幂等

- 多主题失效、来源状态变更、generation 更新和成功 PublicationEvent/AuditEvent 必须同一权威事务全成全败。
- IdempotencyRecord 采用两段式状态管理：先在短控制事务中创建/取得 processing reservation；业务事务成功时，在同一业务事务内将记录置为 succeeded 并保存结果引用；业务事务回滚后，在独立短控制事务中将 processing 更新为 retryable_failure 或 terminal_failure。不得把失败记录与已回滚的业务事务放在同一个已回滚事务中。
- 事务回滚后不得留下成功的来源撤回状态、部分 TopicGeneration 更新或成功 PublicationEvent。
- IdempotencyRecord 同 key + 同 request hash 的已成功请求返回原成功结果；同 key + 不同 request hash 返回 409。
- 对可重试的死锁/锁超时，记录 retryable_failure 与 attempt count；同 key + 同 hash 仅允许有界重新执行，且每次必须重新读取权威状态、重新发现完整集合。不得直接重放旧 affected topic set。遗留 processing 状态的租约/恢复策略留待 P01-04 明确。
- 业务冲突、来源已撤回、mapping version 不匹配或 CAS 已变化返回 409；权威依赖不可用返回 503；权限不可见统一按 404 策略处理。
- 具体隔离级别、SQL 锁语句、超时与重试数值由 P01-04 另行设计和审查，不在本候选补丁中定值。

### 3.7 P2-10｜全局实体锁序

所有涉及上述权威数据的写事务必须遵循同一全序；允许跳过不涉及的层级，但禁止持有后序锁后再申请前序锁：

1. IdempotencyRecord（principal + operation + key 稳定排序；先取得 processing reservation）。
2. PolicyGuard / PrincipalMappingGuard（guard key 稳定排序；读取策略的写事务取得共享保护，修改策略取得排他保护）。
3. LogicalDocument 根 guard（logical_document_id 稳定升序；所有来源关系/主题映射变更均取排他保护）。
4. DocumentVersion（document_version_id 稳定升序）。
5. DocumentRelation（relation_id 稳定升序）。
6. AccessScope / ACL / Policy 版本行（稳定 ID 升序）。
7. DocumentReview / AmendmentScope（稳定 ID 升序）。
8. WikiBuild（build_id 稳定升序）。
9. WikiContribution / BuildSourceSnapshot / SourceTopicMapping（按实体类型，再按稳定 ID 或复合键排序）。
10. TopicGeneration（topic_key 字典序升序）。
11. SearchIndexGeneration（index_generation_id 稳定升序）。
12. PublicationEvent / AuditEvent（仅追加，事务末尾写入）。

涉及多个 LogicalDocument、DocumentVersion、Relation 或 TopicGeneration 时必须先完成集合发现，再按对应层级稳定排序。闭包扩展时整体回滚并从最前层重新取得扩展后的锁集合。任何代码路径不得先锁 TopicGeneration 再补锁来源根 guard。PolicyGuard 的具体共享/排他实现、数据库隔离级别和 SQL 锁语句留待 P01-04，但逻辑顺序不得改变。

## 4. P2-17｜partial_amends 的 claim 身份与链式传播

### 4.1 Claim 身份

- claim_key 在一个确定的 DocumentVersion 内唯一；完整身份为 document_version_id + section_version_id + claim_key。
- 不同 DocumentVersion 中即使 claim_key 字符串相同，也不得自动视为同一事实或同一 claim。
- 跨版本身份只允许由已验证的 DocumentRelation + AmendmentScope 显式映射建立；禁止通过文本相似、标题相同、位置相同或 key 字符串相同推断。
- 每条 AmendmentScope 必须指向精确的 source DocumentVersion/SectionVersion/claim_key 和 target DocumentVersion/SectionVersion/claim_key，并绑定 effective_at、evidence_anchor_id、scope_hash 与 validation_status。

### 4.2 单次 partial_amends 的完整范围

- DocumentRelation 仍采用 source=旧版本、target=新版本的方向。
- relation 必须保存 scope_complete、scope_manifest_hash、scope_validation_status；只有经审核的完整 scope manifest 才能声明未列出的旧 claim 未被本次局部修订影响。
- AmendmentScope manifest 必须覆盖所有被本次修订影响的 source claim，并明确一对一 target claim 映射；manifest hash 必须与实际 scope 行集合一致。候选规范化算法为 amendment-scope-manifest-jcs-v1：以 relation_id 为根，按 source_document_version_id、source_section_version_id、source_claim_key、target_document_version_id、target_section_version_id、target_claim_key、effective_at、evidence_anchor_id 的固定字段序列化，按 source claim 复合键排序，使用 RFC 8785 JCS + UTF-8 无 BOM 生成字节并计算 SHA-256；scope_complete 只能在该 hash 与完整 scope 行集合一致且审核事件绑定该 hash 后成立。
- 只有 scope_complete=true、manifest hash 一致、所有映射均有有效 EvidenceAnchor 且不存在冲突时，未列入该 relation scope 的旧 claim 才可按“本次未修订”继续有效。
- scope 缺失、未完成、哈希不符或不能证明覆盖完整时，不得把“没有映射记录”解释为“未修改”；相关 claim/topic fail closed。
- V0.2.3 MVP 暂不自动处理 claim split、merge 或一对多/多对一映射；出现此类情况标记 unresolved 并 fail closed，须另行批准扩展契约。

### 4.3 多次修订链

对同一 LogicalDocument 的连续修订，必须形成显式、无环的 source→target 关系链，例如 V1→V2→V3。每一段 partial_amends 都独立验证 scope_complete、scope_manifest_hash、EvidenceAnchor 和生效时间。

- 链中每条边的 effective_at 必须明确；同一 claim lineage 的后续边 effective_at 必须严格晚于前一边，不允许通过提交顺序推断先后。
- 对查询时点 as_of，按 effective_at 选择当时有效的 claim 版本：尚未到下一条映射生效时间时保留上一有效 claim；映射生效后由明确 target claim 接续。
- 只有完整、连续、无环且每段均有证据的链才能继续传播。
- 任一中间关系缺失、source/target 版本不匹配、链出现环、同一 source claim 出现重叠或多条竞争映射、同一 target claim 存在未声明合并、effective_at 非单调或 scope hash 不一致时，相关 claim lineage fail closed。
- 不得因 V2→V3 映射缺失而回退、复活已被 V1→V2 明确修订的 V1 claim；不得采用最后写入者胜出。
- 不受某条 partial_amends 影响的旧 claim，只有在该关系 scope manifest 已被验证为完整时才可继续有效，并仍须通过原来源生命周期与权限门禁。

## 5. P2-12｜QueryRun 受控输入复现

QueryRun 不得仅依赖 query_hash 声称可以复现原始查询。每条用于可复现实验的 QueryRun 必须引用不可变 QueryInputReference：

- 开发集输入：引用明确的 dataset_release_id + question_id + question_version_id。
- 受限题目输入：仅保存负责人指定的外部受控存储 opaque reference、payload hash 和访问策略引用；不把题目、Gold 或包含题目/答案的原始输出复制到共享仓库、普通应用日志或 QueryRun 元数据。
- 临时/非注册输入若没有可验证的不可变输入引用，必须标记 replayability=not_replayable，不得纳入声称可精确复现的主实验统计。

QueryInputReference 记录 input_domain、不可变输入标识、payload_sha256、query_canonicalization_version、created_at 和访问策略引用。QueryRun 同时记录 query_input_ref_id、query_hash、query_canonicalization_version、resolved_payload_sha256、replayability 与 dereference_result。

query_hash 使用 exact-utf8-v1：对 JSON 解码后实际 query 字符串的 UTF-8 字节直接计算 SHA-256；不进行 trim、大小写折叠、空白合并或 Unicode 归一化。复现时重新解析受控输入，按相同版本算法计算 hash；不匹配即拒绝重放并记录完整性失败。

外部受限存储的具体位置、供应商、访问人员和密钥管理方式尚未获负责人指定；本补丁只定义引用契约，不选择或创建存储位置。受限引用不可访问时标记不可复现，不得复制题目/Gold 到共享仓库作为替代。

## 6. P2-15｜asOf 客户端输入拒绝清单

普通 POST /search 不允许客户端指定查询时点。以下字段/参数/header 只要出现，即使值为空、null、重复或与服务端值相同，也必须在检索前返回 400 CLIENT_AS_OF_NOT_ALLOWED。

### 6.1 JSON Body 字段名（递归、大小写不敏感）

asOf、as_of、as-of、asof、queryAsOf、query_as_of、query-as-of、experimentAsOf、experiment_as_of、experiment-as-of。

检查 JSON 对象的全部嵌套层级；只检查键名，不扫描普通文本值。JSON 重复键必须由严格解析器拒绝；不得采用 last-value-wins 后继续请求。

### 6.2 Query 参数名（大小写不敏感）

asOf、as_of、as-of、asof、queryAsOf、query_as_of、query-as-of、experimentAsOf、experiment_as_of、experiment-as-of。

重复参数、多个别名同时出现、空值和百分号编码后等价的键名均拒绝；不得只读取第一个或最后一个参数。

### 6.3 HTTP Header 名称（大小写不敏感）

As-Of、X-As-Of、X-AsOf、X-Query-As-Of、X-Query-AsOf、X-Experiment-As-Of、X-Experiment-AsOf、X-Original-As-Of、X-Forwarded-As-Of。

只要 Header 存在即拒绝，不解析其值；重复 Header、代理合并后的逗号值、空值也拒绝。网关/反向代理不得丢弃客户端注入痕迹；若必须规范化 Header，必须在可信边界保留等价拒绝标记。客户端不能设置内部可信 as_of 上下文。

### 6.4 服务端时点来源

普通 /search 只从不可变 ExperimentConfigVersion 注入 experiment_as_of。API-17 历史专项只接受 approvedScenarioId，由服务端读取已批准 ApprovedScenarioVersion 的 as_of；不接受任何客户端日期字段或上述 Header。缺少可信配置、配置被撤销或权威依赖不可用时 fail closed。

## 7. P2-13｜RACE 测试契约细化

RACE-01/03/05/07 的精确屏障、HTTP 结果、最终权威状态、审计和幂等断言见 W09 修订。所有测试必须使用独立 fixture、确定性 barrier 和固定测试时钟；禁止 sleep 推断事务顺序。

所有 RACE 结果均为未来验收标准，不代表已执行。W01–W12、RACE-01～08 当前仍为 Not Run。

## 8. 未变更约束与阶段边界

- L-007 D-01～D-18、L-008 保持原义；L-008 仅适用于 OA Knowledge Lab。
- 正式 OA D-009 请假审批五态与不超过 3 天/超过 3 天阈值保持不变；不修改正式 OA RBAC、任务书、V2.0 基线或正式数据库。
- P1-01 DEV-Q05/Gold 冲突仍留 P01-03，本轮不读取或修改数据集、Gold、Manifest。
- 不定义物理表数量、SQL 类型、DDL、数据库隔离级别或实际锁语句。
- 本补丁不构成技术契约冻结、P01-03/P01-04/P02 授权或任何实现/运行证据。