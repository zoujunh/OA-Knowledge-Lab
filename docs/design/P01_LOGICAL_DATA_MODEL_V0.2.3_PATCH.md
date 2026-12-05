# P01-02｜逻辑数据模型 V0.2.3 修订补丁

- 固定基线：864084296a6b790c28fdcdbe2835dc6c6e4104d6
- 状态：候选逻辑模型；与 V0.2、V0.2.1、V0.2.2 补丁合并阅读；非 DDL、未实施。
- 适用：独立 OA Knowledge Lab，不映射正式 OA 九张核心表。

## 1. LogicalDocument 来源级 guard 与映射版本（P1-09/P2-10）

LogicalDocument 是跨版本稳定身份，增加以下逻辑属性：

| 属性 | 语义 |
|---|---|
| source_mapping_version | 单调递增的来源关系/主题映射版本 |
| source_mapping_hash | 当前来源关系与主题映射集合的确定性摘要（source-mapping-manifest-jcs-v1） |
| guard_identity | 对应稳定 LogicalDocument 权威记录的逻辑锁标识 |

所有会改变来源版本、DocumentRelation、ACL/Policy 关联、DocumentReview、AmendmentScope、WikiContribution、BuildSourceSnapshot 或 source-to-topic mapping 的写事务，必须先取得相关 LogicalDocument guard。涉及多个逻辑文档时按 logical_document_id 稳定升序锁定。子映射行不存在时仍由稳定根记录提供插入互斥。

source_mapping_version 在相关映射或来源可用性发生变化的同一权威事务内递增。source_mapping_hash 对该 LogicalDocument 关联的有效关系、修订 scope、来源贡献、BuildSourceSnapshot 依赖和 topic mapping 按契约规定的确定性算法计算。该版本与 hash 用于集合发现后的复核，不代替来源/权限逐项校验。

## 2. PolicyGuard / SourceTopicMapping（P1-09/P2-10）

新增以下逻辑实体，不预设物理表：

| 实体 | 主键建议 | 关键属性 | 职责 |
|---|---|---|---|
| PolicyGuard | policy_domain_key | policy_version、policy_hash、updated_at | 为权限策略变更提供稳定串行化边界；读取策略的写事务取得共享保护，策略变更取得排他保护 |
| PrincipalMappingGuard | principal_mapping_domain_key | mapping_version、mapping_hash、updated_at | 为 Principal/role/department 映射变更提供稳定串行化边界；读取映射的写事务取得共享保护，映射变更取得排他保护 |
| SourceTopicMapping | mapping_id | logical_document_id、document_version_id、topic_key、mapping_version、mapping_hash、status | 显式表达来源版本与主题的权威映射；任何新增/删除/变更必须取得来源 LogicalDocument guard |

一个 Lab 权限域可对应稳定 PolicyGuard；Principal 身份映射域对应稳定 PrincipalMappingGuard。多个 guard 必须按 guard_key 稳定排序。具体锁模式与物理实现留待 P01-04。

## 3. DocumentRelation 与 AmendmentScope（P2-17）

DocumentRelation 增加：
- scope_complete：是否由有权审核人确认本次 partial_amends 的受影响 claim 范围完整；
- scope_manifest_hash：本关系下 AmendmentScope 集合的规范化 hash；
- scope_validation_status：validated / unresolved / rejected；
- scope_reviewed_by、scope_reviewed_at：服务端审核身份与时间。

AmendmentScope 的完整 claim 引用为：
- source_document_version_id + source_section_version_id + source_claim_key；
- target_document_version_id + target_section_version_id + target_claim_key；
- effective_at、evidence_anchor_id、scope_hash、validation_status。

claim_key 仅在精确 DocumentVersion 内唯一，不具有跨版本自动同一性。跨版本关系只由显式 AmendmentScope 建立。V0.2.3 MVP 仅接受一对一映射；split/merge 或一对多/多对一标记 unresolved 并 fail closed。

未列入某一 partial_amends scope 的旧 claim 只有在 relation.scope_complete=true、scope_manifest_hash 与实际 scope 行集合一致且关系已验证时，才可解释为“本次未修订”。不完整 scope 不得把缺少映射当作未修改。

## 4. BuildSourceSnapshot 集合完整性（P2-16）

BuildSourceSnapshot 增加：
- manifest_schema_version；
- source_entry_key；
- required_for_build；
- relation_scope_refs；
- snapshot_entry_hash（该来源项规范化 hash）。

WikiBuild 增加或明确：
- build_source_snapshot_schema_version；
- build_source_snapshot_hash；
- source_mapping_versions（构建输入来源对应的 LogicalDocument 版本集合）；
- source_mapping_hashes（与来源集合对应的确定性映射 hash）。

逻辑约束：
1. 每个 build 的 BuildSourceSnapshot 明细对 document_version_id 唯一。
2. 所有进入 BuildSourceSnapshot 的行均为 required_for_build=true；未进入最终构建的候选来源不得作为非必需行混入。
3. manifest 的 source IDs 与明细行 IDs 精确相等；重复、缺失、额外或引用不存在均不通过。
4. 明细行必须绑定 raw/canonical hash、normalization version、来源有效性快照、AccessScope、Policy/ACL hash 和完整 relation_scope_refs。
5. WikiBuild aggregate hash 必须等于规范化完整 manifest 的 SHA-256；不得只校验单行 snapshot_entry_hash。
6. API-07 发布与 API-09/10 读取必须重算 aggregate hash 并逐来源复核；任何不一致 fail closed。

## 5. QueryInputReference / QueryRun（P2-12）

新增 QueryInputReference 逻辑实体：

| 属性 | 语义 |
|---|---|
| query_input_ref_id | 不可变输入引用 ID |
| input_domain | shared_development_dataset / restricted_external_vault |
| dataset_release_id | 开发集引用；受限外部输入为空 |
| question_id / question_version_id | 开发集题目及不可变版本引用 |
| external_opaque_ref | 受限外部存储的 opaque reference，不包含题目正文；不得是可直接访问的 bearer URL/token |
| payload_sha256 | 原始 query payload 的 SHA-256 |
| query_canonicalization_version | 输入哈希算法版本，首版 exact-utf8-v1 |
| access_policy_ref | 读取该输入所需的授权策略引用 |
| created_at | 服务端创建时间 |

QueryRun 增加：
- query_input_ref_id；
- query_canonicalization_version；
- resolved_payload_sha256；
- replayability：replayable / restricted / not_replayable / unavailable；
- dereference_result 与 dereferenced_at。

QueryRun 仍不得保存正式 Gold、受限题目正文或包含其内容的普通日志。受限存储的具体位置与责任人未获批准，不在本轮选择。

## 6. IdempotencyRecord 状态补充（P2-10/P2-13）

IdempotencyRecord 增加逻辑状态：
- processing；
- succeeded；
- retryable_failure；
- terminal_failure。

同 key 不同 request hash 返回 409。processing reservation 先由独立短控制事务持久化；业务事务成功时在同一业务事务内写入 succeeded 和不可变结果引用；业务事务回滚后由独立短控制事务写入 retryable_failure/terminal_failure。不得在已回滚的业务事务中声称已持久化失败状态。processing 状态异常遗留时的租约/恢复策略留待 P01-04。可重试事务回滚后不得标记 succeeded；同 key + 同 hash 只有在 retryable_failure 且未超过实施规格限定的尝试次数时，才可重新读取权威状态并重新执行。成功提交后重复请求返回原结果。

## 7. 关系、唯一性和完整性约束补充

- 每个 LogicalDocument guard 对应稳定权威根；不能仅锁定可能不存在的子映射行。
- 所有来源到主题关系写入必须增加 source_mapping_version；跨 LogicalDocument 关系必须同时更新两端版本。
- 任何候选 Build 的来源快照写入与发布均需遵守来源 guard 协议。
- source_mapping_hash 与 BuildSourceSnapshot aggregate hash 是不同摘要：前者描述来源—关系—主题映射集合，后者描述特定 build 的必需来源快照；不得混用。
- AmendmentScope 链必须无环，source/target 版本与 LogicalDocument 一致，effective_at 沿同一 claim lineage 严格递增。
- 同一 source claim 的竞争映射、scope 重叠、缺失中间边、无证据映射、非一对一 split/merge 均 unresolved 并 fail closed。
- 以上均为逻辑实体与约束，不定义物理表数量、列类型、外键、DDL、索引或迁移。