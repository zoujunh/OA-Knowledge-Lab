# P01-02｜最小 API 契约 V0.2.4 修订补丁

- 修订基线：`c1da680df2dcc1ef4fd5b7aee6122b2744aefb9b`
- 状态：候选 API 契约，未实现；与 V0.2、V0.2.1、V0.2.2、V0.2.3 补丁合并阅读。
- 适用：OA Knowledge Lab 独立实验系统。

## 1. 所有写 API 的共同前置条件（P1-09/P2-10）

### 1.1 幂等 reservation

1. 所有写 API 必须提供 `Idempotency-Key`。
2. 服务端先通过独立短控制事务创建/取得 IdempotencyRecord reservation；该事务不取得业务 Guard。
3. 业务事务开始后，第一项加锁操作必须是锁定 IdempotencyRecord 并校验 `request_hash`、`attempt_id`、状态；此前不得锁定 PolicyGuard、PrincipalMappingGuard 或任何业务实体。
4. 业务事务成功时，在同一事务内将已持有锁的 IdempotencyRecord 更新为 `succeeded` 并保存 result_ref。
5. 业务事务回滚后，独立短控制事务才可更新 `retryable_failure` / `terminal_failure` 并写失败 AuditEvent；若 403/409 等终态拒绝在业务事务内正常结束且无部分副作用，可在同一事务内提交 `terminal_failure` 与失败 AuditEvent。
6. 每个已领取并完成的写 attempt 恰有一条 AuditEvent；已完成请求的幂等重放不重复写事件；PublicationEvent 仅成功发布产生。
7. 同 key + 不同 request hash：409 `IDEMPOTENCY_CONFLICT`；同 key + 同 hash 且其他 attempt 正在执行：409 `IDEMPOTENCY_IN_PROGRESS`；已 succeeded 返回原结果；retryable_failure 只允许有界领取新 attempt。租约恢复由 P01-04 定值。

### 1.2 Guard 与业务行锁顺序

在幂等记录锁之后，所有写 API 统一按以下顺序：

1. PolicyGuard / PrincipalMappingGuard，按 `(guard_type_rank, guard_key)`；PolicyGuard rank=10、PrincipalMappingGuard rank=20。
2. LogicalDocument 根 guard，按 `logical_document_id`。
3. DocumentVersion。
4. DocumentRelation。
5. AccessScope / ACL / Policy 版本行。
6. DocumentReview / ClaimInventory / AmendmentScope。
7. WikiBuild。
8. WikiContribution / BuildSourceSnapshot / SourceTopicMapping。
9. TopicGeneration，按 `topic_key`。
10. SearchIndexGeneration。
11. PublicationEvent / AuditEvent（事务末尾追加）。

允许跳过不涉及的层级；禁止后补低序锁。多个策略域和多个 LogicalDocument 必须先完成集合发现，再按稳定全序取得锁。闭包扩展时整体回滚并从第一层重新开始。

### 1.3 AccessScope 关联写保护（P1-09）

以下路径必须先取得对应 PolicyGuard **共享保护**，再取得 LogicalDocument guard：API-01 导入并绑定 AccessScope、API-02 新版本绑定/变更、任何 ACL/AccessScope 关联新增/删除/变更、WikiContribution/BuildSourceSnapshot/SourceTopicMapping 的权限范围关联写入。

修改 AccessScope 策略定义本身必须取得对应 PolicyGuard **排他保护**；在保护下重新枚举该策略域所有 AccessScopeBinding 与 LogicalDocument，按稳定顺序锁定全部受影响根并失效完整主题集合。

不存在只取得 LogicalDocument guard 而不取得 PolicyGuard 的关联写路径。所有关联写入和策略更新都必须在同一权威事务递增相应 `source_mapping_version`。

任何写事务若读取 Principal/role/department 映射来计算权限快照或 affected topic set，必须取得对应 PrincipalMappingGuard 共享保护；修改身份映射本身必须取得排他保护，并在保护下重新枚举受影响 LogicalDocument、按稳定顺序锁定并失效完整主题集合。`principal_mapping_version/hash` 必须进入 SourceMappingManifest；相关映射变化必须在同一权威事务递增全部受影响 LogicalDocument 的 `source_mapping_version`、重算 `source_mapping_hash` 并失效受影响主题。

## 2. API-03｜撤回 Raw Document Version（P1-09/P2-13）

- 撤回事务按 §1 取得 PolicyGuard / LogicalDocument guards，锁后 current-read 重新计算完整关系闭包和 affected topic set。
- 重新验证 `source_mapping_version/hash`，再按 topic_key 锁定全部 TopicGeneration。
- 撤回状态、来源映射版本、全部受影响主题 source_epoch/publication_generation、active 指针清空、unavailable 状态和成功 AuditEvent 必须同一权威事务全成全败。
- 成功：HTTP 200 `WITHDRAWAL_COMMITTED`；失败：权威事务未提交不得产生成功 AuditEvent/PublicationEvent。
- 事务成功后 IdempotencyRecord=`succeeded`；事务失败回滚后由独立短控制事务写 `retryable_failure` 或 `terminal_failure`。
- 同 key 成功重试返回原结果，不重复写撤回事件；同 key 不同 hash 返回 409。

## 3. API-04 / API-07 / API-16｜来源—主题依赖写入

API-04 创建候选、API-07 发布、API-16 Raw 发布，以及任何会新增/删除/改变 WikiContribution、BuildSourceSnapshot、SourceTopicMapping 或 AccessScopeBinding 的路径，都必须遵循主契约 §1 的相同 PolicyGuard/LogicalDocument guard 规则。

API-07 发布前必须在 guards 保护下重新读取完整依赖集合，验证 source_mapping_version/hash 与完整 BuildSourceSnapshot；全部通过后才可在同一权威事务执行 generation CAS、active 指针更新及 PublicationEvent。

## 4. API-12｜QueryInputReference（P2-12）

用于可复现实验的 QueryRun 必须引用 `queryInputRefId`。服务端解引用不可变开发集版本或受限外部 opaque reference，得到 JSON 解码后的实际 query 字符串，按 `exact-utf8-v1` 计算 SHA-256。

- `QueryInputReference.payload_sha256` 与 `QueryRun.query_hash` 必须对同一 query 字符串 UTF-8 bytes 计算并完全相等。
- 不对 query 字符串 trim、改大小写、合并空白或 Unicode normalization。
- 该 hash 不覆盖 HTTP JSON 请求体或其他请求字段。
- 无不可变引用的临时输入可记录为 `not_replayable`，不得纳入精确复现统计。
- 受限输入不能解引用或 hash 不匹配时，记录 unavailable/integrity failure，不得伪称重放成功。
- API-13 只返回输入引用元数据与授权状态，不向无权身份暴露 query payload 或 Gold。

## 5. API-16｜expectedSourceEpochs（P2-09）

请求体必须包含 `expectedSourceEpochs` JSON object；该字段不得省略。

- 服务端 affected topic set 非空：map 键集合必须与服务端推导集合完全相等，缺项、多项、未知 topic、不属于非负安全整数范围（0 至 2^53-1）、epoch 不匹配均返回 409 `EXPECTED_SOURCE_EPOCHS_MISMATCH`。
- 服务端 affected topic set 为空：且仅此时允许显式 `{}`；不更新 TopicGeneration，但来源状态、source_mapping_version、审计和幂等仍须原子提交。
- 服务端集合非空而客户端提交空 map，或服务端集合为空而客户端提交非空 map，均返回 409。
- `topic_key` 仅允许 `^[a-z][a-z0-9]*(?:-[a-z0-9]+)*$`，长度 1–64 ASCII bytes；大写、下划线、空白、非 ASCII 或其他非规范形式返回 400 `VALIDATION_ERROR`，不做隐式 lower-case/Unicode 归一化。
- 严格 JSON parser 拒绝重复 object key，包括 JSON escape 解码后相同的键；不得 first/last-value-wins。
- affected topic set 永远由服务端推导，客户端不得决定或裁剪。

## 6. API-17｜历史时点专项（P2-15）

请求业务字段固定为：

```json
{
  "approvedScenarioId": "approved-scenario-version-ref",
  "queryInputRefId": "immutable-query-input-ref"
}
```

- `approvedScenarioId` 是唯一时点控制字段；服务端读取有效 ApprovedScenarioVersion 的 `as_of`。
- `queryInputRefId` 是唯一查询内容引用；API-17 不接受原始 query 文本。
- 不接受 Body/Query/Header 的任何 asOf/date 别名、空值或代理合并值；识别到时点注入字段时返回 400 `CLIENT_AS_OF_NOT_ALLOWED`。若请求 JSON 本身含任意重复 object key（包括解码后相同的重复键），严格解析阶段优先返回 400 `VALIDATION_ERROR`；该请求同样不得进入检索。
- 场景不存在、撤销、权限失效或配置不可用时 fail closed。
- W03 中“API-17 只接受 approvedScenarioId”统一修订为“API-17 只允许 approvedScenarioId 控制时点；查询内容通过 queryInputRefId 引用”。

## 7. 新增/补充错误语义

| HTTP | code | 语义 |
|---|---|---|
| 400 | `VALIDATION_ERROR` | topic_key 非规范、重复 JSON object key 或请求结构无效 |
| 400 | `CLIENT_AS_OF_NOT_ALLOWED` | 普通/历史查询发现客户端注入时点字段（JSON 结构校验通过后） |
| 409 | `IDEMPOTENCY_CONFLICT` | 同幂等键不同 request hash |
| 409 | `IDEMPOTENCY_IN_PROGRESS` | 同幂等键由其他 attempt 持有且仍 processing |
| 409 | `EXPECTED_SOURCE_EPOCHS_MISMATCH` | expectedSourceEpochs 与服务端完整集合不一致 |
| 409 | `VERSION_CONFLICT` | 策略版本、来源映射、generation 或候选状态冲突 |
| 503 | `DEPENDENCY_UNAVAILABLE` | MySQL/权威策略或必要依赖不可用 |

## 8. 边界

- 受限外部存储的具体位置、供应商、访问 evaluator、保管责任人、密钥管理与审计责任仍待负责人指定。
- 本补丁不定义 SQL、DDL、物理表、隔离级别、锁语句、重试次数或租约时长。
- API 契约仍为候选，未实现、未运行验证。
