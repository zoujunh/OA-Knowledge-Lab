# P01｜最小 API 契约候选 V0.2.1 修订补丁

- 基线：V0.2 `2af8c33e2d9710cdbe46c169b85977e806099922`
- 状态：候选 API 修订，待 03 复审；未实现
- 与 V0.2 API 合并阅读；冲突处以本补丁为准。

## 1. API 清单增补

| ID | Method | Path | 用途 |
|---|---|---|---|
| API-15 | POST | `/documents/{documentVersionId}/review` | 审核 Raw Document Version |
| API-16 | POST | `/documents/{documentVersionId}/publish` | 发布已审核通过的 Raw Document Version |
| API-17 | POST | `/internal/evaluations/historical-search` | 受限 evaluator 历史时点专项检索 |

## 2. API-01/API-02 状态语义

API-01 导入与 API-02 创建新版本成功后，状态均为 `pending_review`，只写入权威 Raw/Canonical 与元数据，不进入检索可见域。客户端不得提交 `published_at`、`withdrawal_event_at` 或 `withdrawal_effective_at`。`published_at` 由 API-16 成功事务生成。

## 3. API-15 审核 Raw Version

请求：`POST /documents/{documentVersionId}/review`

请求体仅允许：`decision`（approved/rejected）、`comment`、`expectedVersion`。服务端从 Principal 获取 reviewer 身份。必须具备 `document_reviewer` 权限，且 reviewer 不得为版本创建者。审核事件绑定当前 document version、raw/canonical hashes、normalization version 和审核时间。

- 仅 `pending_review` 可审核；其他状态返回 409。
- `approved` 产生不可变 DocumentReview 事件并将版本置为 `approved`。
- `rejected` 产生不可变拒绝事件并将版本置为 `rejected`；不得原地改内容或直接再次发布。修订必须创建新 DocumentVersion。
- 审核期间版本哈希或 expectedVersion 不匹配返回 409。
- 相同幂等键/请求体返回原审核结果；不同请求体返回 409。

## 4. API-16 发布 Raw Version

请求：`POST /documents/{documentVersionId}/publish`

请求体仅允许：`expectedVersion`、`expectedSourceEpochs`（服务端/客户端用于乐观并发的期望值）、可选 `publicationNote`。不得接受 published_at 或客户端权限快照。

仅具备 `document_publisher` 权限的 Principal 可执行。服务端必须验证：版本状态 approved；最新审核事件 decision=approved 且 hash 与当前版本一致；版本满足当前时点和权限规则；发布者不是该版本创建者（首版职责分离）；幂等键唯一有效。

发布在单个权威事务中生成 published_at、切换版本状态并更新所有受影响主题 source_epoch/publication_generation、清空受影响主题 active build/index 指针。多主题更新必须同事务全部成功；失败整体回滚。成功后返回发布事件、published_at、受影响 topic keys 及 unavailable/rebuilding 状态。索引重建完成前相关主题检索返回 423 `RESOURCE_NOT_READY`。

## 5. API-03 撤回版本修订

请求体允许：`reasonCode`、可选说明、`expectedVersion`、`expectedGeneration`。明确禁止 `withdrawnAt`、`withdrawalEventAt`、`withdrawalEffectiveAt`。服务端在撤回事务内生成 `withdrawal_event_at`；首版 `withdrawal_effective_at` 等于该时点。额外传入上述字段返回 400 `VALIDATION_ERROR`，不得忽略。

仅 `document_withdrawer` 可撤回。撤回事务与受影响主题 epoch/generation 失效更新必须同事务完成；多主题全部成功或全部回滚。提交成功后新请求不得读取撤回正文或旧 Wiki；派生索引清理异步进行。

## 6. API-07 Wiki Build 发布 CAS 修订

API-07 发布请求必须携带候选 build 的 `capturedSourceEpoch` 和 `expectedActiveBuildId`。服务端在同一事务中比较当前 source_epoch、active_build_id、候选审核状态、source manifest hash、权限策略 hash、逐来源 ACL hashes 和 index readiness。任何不匹配返回 409 或 423，不能覆盖 active 指针。

发布成功才递增 publication_generation 并更新 active_build_id/index 指针。并发候选基于同一 epoch 时，第一个发布后 active_build_id 变化，后续候选 CAS 失败。

## 7. API-08 主实验检索修订

普通 `POST /search` 请求体不得包含 `asOf`。若包含，返回 400 `CLIENT_AS_OF_NOT_ALLOWED`。服务端从固定实验配置注入 experiment_as_of，并记录 `query_mode=current_main`、`as_of_source=server_experiment_config`。

## 8. API-17 历史时点专项检索

仅服务端映射为 `evaluator` 的受控身份可调用。请求仅允许 `query`、`topicKeys`、`approvedScenarioId`；不允许任意 asOf。服务端根据 approvedScenarioId 查找已批准专项时点并记录 `query_mode=historical_special`、`as_of_source=server_evaluator_config`。无权限返回 403；未知/未批准场景返回 404 或 403，不泄露配置。

## 9. Wiki 运行时有效性门禁

API-08 返回 Wiki 候选前，必须对 WikiBuild 的全部来源版本按服务端 as_of 重新检查生命周期、有效区间、撤回、完整替代关系和当前 Principal 权限。首版任一必需来源失效则整页不返回；来源快照/claim 依赖不完整则 fail closed。该门禁即使在 generation 未变化、索引尚未清理时仍必须执行。

## 10. QueryRun 审计字段

每次检索必须保存 `query_mode`、`as_of`、`as_of_source`、experiment config version、principal mapping version、source_epoch、publication_generation、active_build_id snapshot 和最终复核结果。不得记录受限正文或正式 Gold。

本补丁不授权实现、安装、模型运行、数据库连接或 DDL/DML。
