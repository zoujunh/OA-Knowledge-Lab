# P01｜逻辑数据模型候选 V0.2.1 修订补丁

- 基线：V0.2 `2af8c33e2d9710cdbe46c169b85977e806099922`
- 状态：候选修订，待 03 复审；非 DDL、未实施
- 本补丁与 V0.2 逻辑模型合并阅读；冲突处以本补丁为准。

## 1. DocumentVersion 增补

DocumentVersion 保持不可变版本内容。生命周期字段语义调整为：
- `lifecycle_status`：`draft`、`pending_review`、`approved`、`rejected`、`published`、`withdrawn`；
- `published_at`：首次成功发布的服务端 UTC 时间，仅在发布事务写入；
- `withdrawal_event_at`：服务端撤回事务生成的不可变 UTC 时间；客户端不可写；
- `withdrawal_effective_at`：首版等于 `withdrawal_event_at`，不支持回填或预约撤回；
- 原 `withdrawn_at` 作为旧字段的兼容语义不再作为客户端输入或独立权威时间。

## 2. 新增 DocumentReview（不可变审核事件）

| 属性 | 语义 |
|---|---|
| review_id | 审核事件唯一 ID |
| document_version_id | 被审核的不可变版本 |
| decision | approved / rejected |
| reviewer_principal_id | 服务端 Principal |
| reviewed_content_hash | 审核时绑定的 canonical/raw 内容哈希组合 |
| comment | 审核说明，禁止写入受限正文副本 |
| reviewed_at | 服务端 UTC 时间 |
| trace_id | 操作追踪标识 |

一个 DocumentVersion 可有多个审核事件；发布只接受该版本当前最新且 decision=approved、hash 与版本当前哈希一致的审核事件。拒绝后不可直接发布；内容修订须创建新版本。

## 3. TopicGeneration 替换字段

TopicGeneration 不再只用 `active_generation/pending_generation` 表达全部并发语义。至少包括：

| 属性 | 语义 |
|---|---|
| topic_key | 主题唯一键 |
| source_epoch | 来源/权限输入状态版本，单调递增 |
| publication_generation | 发布/失效代次，单调递增 |
| active_build_id | 当前有效 build 指针，可空 |
| active_index_generation_id | 当前有效索引指针，可空 |
| availability_state | available / unavailable / rebuilding |
| updated_at | 服务端 UTC 时间 |

`source_epoch` 与 `publication_generation` 不可互相替代。来源/ACL/策略变化递增 source_epoch；权威失效或新 build 激活递增 publication_generation。

## 4. WikiBuild 增补不可变快照

WikiBuild 至少增加：
- `captured_source_epoch`；
- `expected_active_build_id`；
- `candidate_build_id`（可与 build_id 同值，但需明确）；
- `source_manifest_hash`；
- `permission_policy_version`；
- `permission_policy_hash`；
- `source_acl_snapshot_hashes`（逐来源 ACL hash 的确定性集合）；
- `final_access_scope_snapshot`；
- `principal_mapping_version`；
- `active_index_generation_id`（发布后关联，不允许构建中覆盖旧指针）。

构建快照不可变。发布前重新校验当前来源、策略与 ACL；不一致即拒绝发布。访问时同时检查构建时权限快照和当前权限。

## 5. SearchIndexGeneration 补充

增加 `source_epoch`、`publication_generation`、`build_id`、`index_content_hash` 和 `status`。索引只有在其 build、epoch、publication generation 与 TopicGeneration 当前权威指针一致时可被查询使用。索引状态不能覆盖权威有效期或权限校验。

## 6. 逻辑关系与约束补充

- DocumentVersion 1:N DocumentReview。
- TopicGeneration 1:N WikiBuild（以 topic_key 关联）；每个 TopicGeneration 当前最多一个 active_build_id。
- WikiBuild 1:N source snapshot entry（可由 BuildSourceSnapshot 逻辑实体表达），记录每个 document_version_id、raw/canonical hash、ACL hash 与有效性快照。
- 多主题失效必须在同一权威事务内更新全部受影响 TopicGeneration；任一失败则整体回滚。
- 同代次 build 发布 CAS 同时比较 captured_source_epoch 和 expected_active_build_id；后者变化即使 epoch 相同也必须使迟到候选失败。
- 不允许把自然到期误认为 source_epoch 自动变化；Wiki 查询时必须重新校验来源有效期。
- EvidenceAnchor 既有 normalization_version 约束继续有效；P2-02 的字段落位在 P01-04 完整模型定稿时明确。

本补丁仅是逻辑模型修订，不定义物理表、字段 SQL 类型、DDL、锁语句或数据库迁移。
