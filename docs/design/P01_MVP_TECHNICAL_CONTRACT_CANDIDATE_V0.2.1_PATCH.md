# P01-02｜MVP 技术契约候选 V0.2.1 修订补丁

- 状态：候选修订，待 03 独立复审；未冻结、未实施
- 基线：V0.2 固定 Commit `2af8c33e2d9710cdbe46c169b85977e806099922`
- 适用：独立 OA Knowledge Lab
- 本文件是 V0.2 主契约的规范性补丁。与 V0.2 原文冲突时，以本补丁对应条款为准；未涉及部分继续沿用 V0.2。它不修改正式 OA、L-007 或数据集。

## 1. P1-02｜Raw Document Version 审核与发布闭环

Raw 导入与进入可检索发布域必须分离。首版状态机为：`draft → pending_review → approved → published`；审核拒绝进入 `rejected`。`rejected` 版本不可直接发布；修正内容必须创建新的不可变 DocumentVersion 并重新提交审核。`published → withdrawn` 不可逆。自然到期仍由时间派生，不新增 `expired` 状态。

- API-01/API-02 导入成功只创建 `pending_review` 版本，不自动进入检索域。
- 审核由 `document_reviewer` 权限执行；审核人不得是该版本创建者。审核事件必须记录 actor、decision、comment、reviewed_version_id、reviewed_content_hash、reviewed_at、trace_id。
- 发布由 `document_publisher` 权限执行。发布必须引用当前版本最新且通过的审核事件，并提交 `expectedVersion`/`If-Match` 与 `Idempotency-Key`。
- `published_at` 仅由服务端在首次成功发布的权威事务中生成，表示实际发布时刻。客户端不得提交或覆盖。
- 发布事务须原子校验版本状态、审核事件、内容哈希、有效时点和权限策略；更新发布状态，并对所有受影响主题执行权威失效代次更新。任一步骤失败整体回滚。
- 发布成功后，派生索引异步重建；完成前受影响主题不可服务，返回 `RESOURCE_NOT_READY`，不得继续提供与新来源状态冲突的旧 Wiki。
- 相同幂等键与相同请求体返回原结果；相同幂等键与不同请求体返回 409。状态或 expectedVersion 不匹配返回 409。

## 2. P1-03｜主实验 asOf 服务端门禁

普通 `/search` 不接受客户端控制的 `asOf`。首轮主实验时点由服务端受控配置提供，字段名为 `experiment_as_of`。客户端省略 `asOf` 是标准请求；若请求体、query 或 header 中出现客户端指定的 `asOf`，必须拒绝并返回 400 `CLIENT_AS_OF_NOT_ALLOWED`，不得静默覆盖或采用该值。

历史时点仅允许受控 evaluator 身份通过独立内部入口执行，例如 `POST /internal/evaluations/historical-search`。该身份必须由服务端配置映射，不能由客户端 role/header/body 自报；admin 管理权限不自动包含 evaluator 权限。专项入口只接受服务端批准的时点白名单/范围，不接受任意未来时点。

每个 QueryRun 记录 `query_mode`、`as_of`、`as_of_source`、实验配置版本、Principal 映射版本。普通员工/HR/主管/admin 修改日期必须被拒绝；只有 evaluator 可执行获批历史专项。该规则只作用于 Lab 模拟实验，不改变正式 OA RBAC。

## 3. P1-04｜撤回事件时间由服务端生成

API-03 请求体不得包含 `withdrawnAt`、`withdrawalEventAt` 或可覆盖事件时间的字段。服务端在权威撤回事务中生成不可变 `withdrawal_event_at`（UTC Instant，使用数据库事务时间或同一权威时钟来源），并将首版 `withdrawal_effective_at` 设为同一事务生效时点。首版不支持客户端回填过去或预约未来撤回；如未来确有业务需求，必须另行定义权限、审批与历史语义。

撤回请求仅接受 `reasonCode`、可选说明、`expectedVersion`/`expectedGeneration` 和幂等键。撤回权限由 `document_withdrawer` 控制。撤回事务须先更新权威文档状态，再在同一事务内递增全部受影响主题的 source epoch/publication generation 并清空 active build/index 指针；事务提交后新请求不得读取旧正文或旧 Wiki。索引物理清理可异步进行。

审计事件记录真实服务端事件时间、actor、目标版本、前后状态/哈希、原因、受影响主题及结果。客户端传入额外 withdrawnAt 类字段时返回 400，不得忽略后继续执行。

## 4. P1-05｜自然到期时重新校验 Wiki 来源

自然到期不会必然产生数据库写事件，因此 generation 未变化不能证明 Wiki 仍有效。首版每次 Wiki 检索命中后，必须按本次服务端受控 `as_of` 对该 WikiBuild 的全部来源版本重新校验：published 状态、published_at、effective_from、valid_until_exclusive、withdrawal_event_at、完整替代关系及当前 Principal 正文权限；并验证引用哈希和证据坐标。

首版采用保守的整页门禁：只要某 WikiBuild 任一必需来源在当前时点未生效、已过期、已撤回、被明确完整替代或对当前 Principal 不可读，整页不可服务。若来源依赖清单或 claim 映射不完整/不可验证，整页 fail closed。不得在未证明剩余 claim 完整性的情况下只删除部分来源后继续返回 Markdown。

此运行时检查不替代 generation/CAS；它专门覆盖时间自然流逝和请求身份变化。即使 generation 未变、Lucene 文件未清理，过期来源也不得继续支持 Wiki 回答。响应前仍须进行权限与代次最终复核。

## 5. P1-06｜Source Epoch、Publication Generation 与双条件 CAS

必须区分：
- `source_epoch`：主题输入状态版本。来源版本发布/更新/撤回、ACL 或权限策略变化时递增；
- `publication_generation`：主题发布/失效代次。新 build 成功激活或权威失效时递增。

TopicGeneration 权威记录至少含：`topic_key`、`source_epoch`、`publication_generation`、`active_build_id`（可空）、`active_index_generation_id`（可空）、`availability_state`、`updated_at`。

WikiBuild 不可变快照至少含：`captured_source_epoch`、`expected_active_build_id`、`candidate_build_id`、source manifest hash、permission policy hash、逐来源 ACL hash、topic/schema/prompt/model version、as_of、output hash、validation/review status。

发布 CAS 在单个 MySQL 权威事务中锁定 TopicGeneration，并同时验证：
1. 当前 source_epoch 等于 captured_source_epoch；
2. 当前 active_build_id 等于 expected_active_build_id；
3. 候选 build 已 validated 且 approved；
4. 当前来源版本/哈希/有效性/权限快照与候选完全一致；
5. 索引写入已完成且候选索引状态 ready。

全部满足才允许 publication_generation 原子递增、active_build_id 指向 candidate build、active_index_generation_id 更新、availability_state 置为 available。任何条件不满足返回 409 `VERSION_CONFLICT` 或 423 `RESOURCE_NOT_READY`，不得覆盖当前 active 指针。两个 build 即使来自同一 source_epoch，也因第一个发布后 active_build_id 改变，使第二个 CAS 失败。

撤回、来源版本变化或权限收紧时，在一个权威事务内更新来源/ACL，按 topic_key 稳定排序锁定所有受影响主题，递增各主题 source_epoch 与 publication_generation，清空 active_build_id/active_index_generation_id 并置为 unavailable。多主题更新必须全部提交或全部回滚；禁止逐主题异步失效。派生索引清理/重建可异步执行，但不决定权威失效是否生效。

查询开始时读取 epoch/generation/build 指针；候选携带三者；证据装配前及响应提交前重新读取并比较。任何不一致、权威存储不可用或权限不确定均 fail closed，不回退旧 build/index。响应前最终复核定义为响应授权线性化点：在最终复核完成后才提交响应；若撤回事务先提交，则最终复核必须失败。已在最终复核后开始发送的在途字节无法撤回，应在审计中记录该边界，不宣称可以中止已发送内容。

## 6. P1-07｜WikiBuild 不可变权限快照

每个 WikiBuild 必须保存：`permission_policy_version`、全局 policy hash、每个来源版本的 ACL/policy hash、最终 Wiki access scope 及交集计算结果、快照生成时间和 Principal 规则版本。快照不可变并绑定 source manifest hash。

发布前重新计算当前策略与来源 ACL；任一版本或 hash 不匹配，候选 build 失效并返回 409，必须重新构建。旧 build 的历史权限依据只能从该 build 的不可变快照审计，不得读取当前可变 AccessScope 来冒充构建时权限。

已发布 Wiki 每次访问仍需同时满足构建快照与当前权限：当前权限收紧时，立即拒绝失权主体，即使 build 快照仍记录其过去曾有权。快照用于证明“当时为什么允许构建”，不是授予永久访问权。

## 7. P2-07｜W09 竞态验收子用例（设计，未执行）

W09 必须拆分并记录以下场景：
- RACE-01 构建期间来源撤回：撤回事务提交后旧 build 发布 CAS 失败；新查询不可读取旧内容。
- RACE-02 同 source_epoch 双 build：A/B 同时构建，A 先成功发布，B 因 active_build_id 不匹配返回 409。
- RACE-03 构建期间权限收紧：ACL/policy 变化使 source_epoch 增长；旧权限快照 build 发布失败；失权 principal 不能读取已发布 Wiki。
- RACE-04 DB 权威事务成功但索引写入失败：active 指针保持 unavailable；返回 423；不回退旧索引。
- RACE-05 查询进行中撤回：最终响应复核若观察到撤回提交后的 epoch/generation，拒绝响应；记录最终复核时间与在途响应边界。
- RACE-06 自然到期无数据库事件：generation 保持不变，来源有效期已过；Wiki runtime validity check 仍拒绝整页。
- RACE-07 一个来源影响多个主题：撤回/权限收紧在同一事务更新全部主题；任一更新失败则全事务回滚，不得出现部分主题仍可服务。

每个子用例必须记录事务交错顺序、source_epoch、publication_generation、active_build_id、HTTP 结果、审计事件和索引状态。以上均为测试设计，不是已执行结果。

## 8. 范围与状态

本补丁处理 P1-02～P1-07，并补充 P2-07 的 W09 竞态设计。P1-01 DEV-Q05 数据/Gold 修改仍属于 P01-03，未在此修改。P2-01/P2-02 Canonicalization 细节、P2-03 side-channel 测试、P2-04 完整角色矩阵、P2-05 候选融合 tie-break 和 P2-06 其余关系映射，留待 P01-04 规格定稿前处理。

本文件是候选设计修订，不等于 03 复审通过、负责人批准冻结、V0.3 数据集修订、P01-04 实施授权或 P02 开发授权。
