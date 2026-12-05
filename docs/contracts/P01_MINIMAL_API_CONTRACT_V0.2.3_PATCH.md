# P01-02｜最小 API 契约 V0.2.3 修订补丁

- 固定基线：864084296a6b790c28fdcdbe2835dc6c6e4104d6
- 状态：候选 API 契约，未实现；与 V0.2、V0.2.1、V0.2.2 补丁合并阅读。
- 适用：OA Knowledge Lab 独立实验系统。

## 1. 全部写 API 的共同事务前置条件（P1-09/P2-10）

凡会改变来源、权限、版本关系、Wiki 依赖或主题映射的写 API，必须遵守以下顺序：

1. 校验身份、权限、请求格式与 Idempotency-Key。
2. 在独立短控制事务中创建/取得 IdempotencyRecord processing reservation；同 key 不同 request hash 返回 409。
3. 按 guard_key 稳定顺序取得相关 PolicyGuard 与 PrincipalMappingGuard 保护；仅读取映射的写事务取得共享保护，变更相应策略/映射的事务取得排他保护。
4. 收集所有涉及的 LogicalDocument，按 logical_document_id 稳定升序取得排他 guard。
5. 在 guard 保护下使用 current/locking read 重新读取 DocumentVersion、DocumentRelation、ACL/Policy、DocumentReview、AmendmentScope、WikiBuild、WikiContribution、BuildSourceSnapshot 和 SourceTopicMapping。
6. 计算来源关系闭包与完整 affected topic set；若闭包扩展到未锁定 LogicalDocument，整体回滚并扩大集合后重试。
7. 记录并复核 source_mapping_version/hash；随后按 topic_key 字典序锁定全部 TopicGeneration。
8. 最后处理 SearchIndexGeneration、PublicationEvent 和 AuditEvent。
9. 所有来源变更、主题失效、成功 PublicationEvent/AuditEvent 及 IdempotencyRecord succeeded 结果引用必须在同一业务事务全成全败；业务事务回滚后由独立短控制事务更新 retryable_failure/terminal_failure。

不得在持有 TopicGeneration 后再补锁 LogicalDocument；不得将锁前的 affected topic set 当作权威集合。具体 SQL/隔离级别由 P01-04 设计。

## 2. API-03｜撤回 Raw Document Version（P1-09/P2-13）

成功响应候选：HTTP 200，返回 withdrawal_event_at、withdrawal_effective_at、受影响 topic keys、source_mapping_version/hash 和 traceId。撤回时间由服务端在事务内生成；客户端不得提交或覆盖撤回时间。

执行步骤：
- 取得来源级 guard，current-read 重新计算完整关系闭包和 affected topic set；
- 校验完整 mapping version/hash；
- 按 topic_key 排序锁定全部 TopicGeneration；
- 在同一权威事务中写入撤回状态、递增相关 source_mapping_version、对全部 affected topics 递增 source_epoch 与 publication_generation、清空 active build/index 指针、置 unavailable，并写撤回 AuditEvent；
- 全部提交后才返回 200。

失败语义：
- 版本/映射/generation 期望值不匹配或候选集合扩展后超过重试上限：409 VERSION_CONFLICT；
- 权威依赖不可用：503 DEPENDENCY_UNAVAILABLE；
- 多主题任一更新失败：整体回滚，不得返回成功撤回；
- 未提交的撤回不得产生成功 AuditEvent/PublicationEvent；
- 同 key + 同 hash 的成功重试返回原 200 结果；同 key + 不同 hash 返回 409 IDEMPOTENCY_CONFLICT。

## 3. API-04/API-07｜Build 创建与 Wiki Build 发布（P1-09/P2-10/P2-16）

API-04 创建候选时，服务端必须对全部来源取得 LogicalDocument guard，在同一保护下生成完整 BuildSourceSnapshot 和 source-to-topic 依赖；任何来源映射写入递增 source_mapping_version。候选只记录 immutable snapshot，不成为 Active。

API-07 发布前必须重新取得同一组来源 guard，并验证：
- 来源未撤回且当前有效；
- 当前 source_mapping_version/hash 与候选捕获值一致；
- affected topic set 完整，全部 TopicGeneration 按序锁定；
- captured source_epoch、expected publication_generation=N、expected active_build_id 与当前权威值一致；
- candidate index 为 ready，目标为 N+1，build/index/hash 绑定一致；
- DocumentReview 最新批准事件与 build hash 一致；
- BuildSourceSnapshot 完整性、aggregate hash、逐来源生命周期和 ACL/Policy 全部通过；
- AmendmentScope 链完整且无冲突。

所有校验通过后，才在同一权威事务中更新 publication_generation=N+1、active_build/index 指针、availability_state=available，并写 PublicationEvent。CAS 冲突返回 409；索引未 ready 或主题 unavailable 返回 423；任一来源/映射/快照校验失败不得发布，候选标记 stale 或 rejected。不得回退旧索引。

## 4. API-16｜Raw Version 发布与 expectedSourceEpochs（P1-09/P2-10）

API-16 保持 V0.2.1 的 POST /documents/{documentVersionId}/publish 语义。请求可携带 expectedVersion、完整 expectedSourceEpochs If-Match map 和可选 publicationNote；不得接受客户端 published_at、ACL 快照或自定义 affected topic set。

服务端取得来源级 guard 后推导完整 affected topics，客户端 map 的键集合必须与服务端最终集合完全相等；缺项、多项、未知 topic、非整数或 epoch 不匹配均返回 409 EXPECTED_SOURCE_EPOCHS_MISMATCH。映射集合发现与锁定遵循主契约 §3，不允许先读集合后只锁旧集合。

发布成功才由服务端生成 published_at，并在同一权威事务更新来源版本状态、source_mapping_version 和全部 affected TopicGeneration；任何主题更新失败整体回滚。BuildSourceSnapshot 与 WikiContribution 的创建/更新必须使用同一来源 guard。

## 5. API-08｜普通检索 asOf 输入拒绝（P2-15）

普通 POST /search 不接受客户端 asOf。请求进入检索前必须检查主契约 §6 列出的 JSON Body 字段、Query 参数和 Header 名称；任何一个出现（含空值、null、重复、别名组合或代理合并值）均返回 HTTP 400 CLIENT_AS_OF_NOT_ALLOWED。

Body 重复 JSON key 使用严格解析拒绝；Query 重复参数不得采用 first/last value；Header 名称大小写不敏感，Header 存在即拒绝。网关/代理必须保留拒绝标记，不得将客户端时点静默丢弃后转发。服务端只从 ExperimentConfigVersion 注入 experiment_as_of。

## 6. API-09/API-10｜Wiki Evidence 与最终引用完整快照门禁（P2-16/P2-17）

Raw evidence 仍按自身来源规则校验。Wiki evidence 的每次详情读取和最终引用必须：
1. evidence_id 反查 build_id；
2. 读取 WikiBuild 的完整 BuildSourceSnapshot；
3. 验证 manifest schema_version、完整来源 ID 集合和 aggregate hash；
4. 逐来源校验 raw/canonical hash、normalization version、生命周期、ACL/Policy、完整替代和 partial_amends 链；
5. 验证当前 Principal 权限与 TopicGeneration 代次；
6. 任一 required source 缺失、重复、额外、hash 不符、scope unresolved 或权限不可判定，整个 build 派生 evidence 返回 404 NOT_FOUND_OR_NOT_VISIBLE；权威依赖不可用返回 503。

不得只验证当前 evidence 对应来源，不得只验证 snapshot 中仍可读取的行，也不得因 generation 未变跳过完整快照校验。

## 7. API-12/API-13｜QueryRun 输入引用与复现（P2-12）

API-12 对可复现实验的 QueryRun 必须接收或引用 queryInputRefId。服务端解析不可变 QueryInputReference，验证 payload_sha256 与 exact-utf8-v1 query_hash 一致，再记录 query_input_ref_id、query_canonicalization_version、resolved_payload_sha256 和 replayability。

- 开发集只引用既有 dataset_release_id + question_id + question_version_id，不复制题目正文。
- 受限题目只允许 opaque external reference；不得将正式题目、Gold 或原始题目文本写入共享仓库或普通日志。
- 无受控引用的临时输入可记录为 not_replayable，但不得纳入可精确复现实验统计。
- API-13 返回输入引用元数据和授权状态，不向无权身份暴露题目 payload 或 Gold。
- 受限引用不可访问或 hash 不匹配时记录 unavailable/integrity failure，不得伪造重放成功。

受限外部存储位置与访问人选由负责人另行指定；本补丁不建立存储或授权访问。

## 8. API-17｜历史时点专项

API-17 只接受 approvedScenarioId 与查询内容引用；不接受客户端 asOf 字段、Query 参数或 Header。服务端从有效 ApprovedScenarioVersion 注入 as_of；场景撤销、权限失效或配置不可用时拒绝请求。

## 9. 错误语义补充

| HTTP | code | 使用条件 |
|---|---|---|
| 200 | WITHDRAWAL_COMMITTED | API-03 撤回事务完整提交 |
| 400 | CLIENT_AS_OF_NOT_ALLOWED | 普通检索发现任一禁用时点输入 |
| 404 | NOT_FOUND_OR_NOT_VISIBLE | 来源或 Wiki 派生内容对当前主体不可见/不可用 |
| 409 | VERSION_CONFLICT / EXPECTED_SOURCE_EPOCHS_MISMATCH / IDEMPOTENCY_CONFLICT | 版本、映射、代次、完整 If-Match 或幂等请求冲突 |
| 423 | RESOURCE_NOT_READY | 主题 unavailable/rebuilding 或候选索引未 ready |
| 503 | DEPENDENCY_UNAVAILABLE | MySQL/权威状态/必要策略服务不可用 |

上述为候选接口语义，尚未实现或运行验证。