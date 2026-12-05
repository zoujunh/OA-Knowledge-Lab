# P01-02｜MVP 技术契约 V0.2.2 修订补丁
- 基线文件树：`65e3356c0d120b43a556b84772b35c9ee80520b2`
- 状态：候选；待 03 第四轮独立复审；未冻结、未实施。与 V0.2/V0.2.1 合并阅读。
- 仅适用于独立 OA Knowledge Lab，不构成正式 OA 工程变更。

## 1. 代次术语
`source_epoch` 是来源/ACL/策略输入快照版本；`publication_generation` 是主题权威发布代次。`expected_publication_generation=N` 在构建开始时捕获；`target_publication_generation=N+1` 是候选索引目标值，不代表已发布。active_build/index 指针仅由 TopicGeneration 权威记录。

## 2. P1-05｜Wiki 派生证据完整依赖门禁
任何返回 Wiki 派生内容的 API（整页、Evidence Detail、QA 引用）必须解析不可变 build_id 并读取完整 BuildSourceSnapshot，不得只校验当前 evidence 对应的单一来源。对快照中全部 required sources 逐一重验：版本存在、raw/canonical hash 与 normalization version、published/effective/valid_until/withdrawal 时间、完整替代关系、claim-level partial amendment、当前 Principal 正文权限、policy/ACL hash 与 build 快照一致性。
任一必需来源失效、失权、缺失、映射不完整或权威状态不可用，整个 WikiBuild 的派生内容 fail closed。API-09 的路径为 evidence_id→build_id→完整来源快照；API-10 最终引用复核执行同一门禁。Raw evidence 仅校验自身来源。generation 未变化或索引未清理均不得跳过门禁。不可见统一 404 NOT_FOUND_OR_NOT_VISIBLE；权威依赖不可用 503；不得泄漏隐藏来源。

## 3. P1-06｜候选索引代次与 CAS 闭环
构建开始时为每个 topic 原子捕获 E=source_epoch、N=publication_generation、B=active_build_id（NULL 也须精确比较）。候选索引目标固定为 N+1，唯一绑定 topic/build/E/N/N+1/index_content_hash。索引状态 building/ready/stale/failed；ready 只代表候选写入校验完成，绝不可查询。
发布事务必须比较当前 E/N/B 与捕获值，并验证 build 审核、完整来源快照、ACL/policy hash、claim map 和候选索引 ready/目标代次。全部受影响 topic 通过后，在同一权威事务中将 publication_generation 设为 N+1、切换 active_build_id/active_index_generation_id、availability_state=available 并写不可变 PublicationEvent。提交前候选不可见；事务失败整体回滚。
同代次 A/B 均捕获 N、B、E 且目标为 N+1：A 先成功后，B 因当前代次/active_build_id 不匹配返回 409，B 索引标 stale，不可查询。CAS 失败不允许回退旧索引。来源/ACL/策略变化的权威失效事务必须同时递增 source_epoch 与 publication_generation，清空受影响 active 指针并置 unavailable，再重建。候选构建在失效事务提交后捕获新的 E/N，目标为 N+1。自然到期可不改变 generation，但运行时完整来源门禁仍必执行。多主题操作全成全败。

## 4. P1-08｜partial_amends 到 claim/section
关系方向固定：source=被修订旧版本，target=修订新版本。partial_amends 必须包含 effective_at、旧版受影响 section/claim、新版对应 section/claim 及支持关系的 EvidenceAnchor。WikiContribution 必须绑定 claim_key、来源版本、来源 section、evidence anchor 和 relation scope。
只使 effective_at 后被明确覆盖的旧 claim 失效；旧版其他未修订条款继续有效（前提是来源自身有效且权限允许）。新 claim 必须由新版本证据支持，不得仅凭关系自动生成。范围重叠、无法判定或缺少 scope/evidence/effective_at 时，相关 claim/topic fail closed。不得把局部修订解释为整份替代或推断制度优先级。

## 5. P2-10｜全局锁序（逻辑约束）
所有写事务统一锁序：IdempotencyRecord→DocumentVersion/DocumentRelation（稳定 ID 排序）→AccessScope/ACL/Policy（稳定 ID 排序）→TopicGeneration（topic_key 字典序）→SearchIndexGeneration/PublicationEvent（稳定 ID 排序）。服务端先推导完整 affected topic set，再按序一次性锁定。死锁/锁超时整体回滚；仅可同幂等键、同 request hash、重新读取权威状态后有界重试。CAS 已变化返回 409，不盲目重放。SQL、隔离级别、具体重试次数留待 P01-04，不在本轮定值。

## 6. P2-14｜负责人批准方案 A
负责人本轮明确批准：creator、reviewer/publisher 必须分离；同一非 creator Principal 可兼任 reviewer 与 publisher。即 reviewer!=creator 且 publisher!=creator，不要求 reviewer!=publisher。API-15/16、权限矩阵和 W08 按此表达。仅适用于 Lab。

## 7. 边界
P1-01 DEV-Q05/Gold 冲突留给 P01-03，本轮不读取或修改数据集。P01-02 仍为候选；不授权 P01-04 实施、安装、模型下载/运行、数据库连接/DDL/DML、代码、P02 或正式 OA 修改。W01–W12/RACE-01～07 均未执行。
