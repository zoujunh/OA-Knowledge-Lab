# P01-02｜W01–W12 验收矩阵 V0.2.4 修订补丁

- 修订基线：`c1da680df2dcc1ef4fd5b7aee6122b2744aefb9b`
- 状态：测试设计，**未执行、未通过**；与 V0.2、V0.2.1、V0.2.2、V0.2.3 矩阵合并阅读。
- 所有用例必须保存首次失败；禁止删除失败断言或以 `sleep` 推断事务顺序。

## W03｜asOf 多通道拒绝及 API-17 正常字段（P2-15）

1. 普通 API-08 `/search` 不提供客户端时点字段时，只能由 ExperimentConfigVersion 注入 `experiment_as_of`。
2. Body、Query、Header 的 asOf 别名、大小写变化、重复参数、null/空值、百分号编码等价键、代理合并值和跨通道组合注入，均须在检索前返回 400 `CLIENT_AS_OF_NOT_ALLOWED`。若 JSON 存在任意重复 object key（包括解码后相同的重复键），严格解析阶段优先返回 400 `VALIDATION_ERROR`；两类拒绝均不得进入检索。
3. API-17 正常请求必须同时包含 `approvedScenarioId` + `queryInputRefId`；前者是唯一时点控制字段，后者是唯一查询内容引用。
4. API-17 的 `queryInputRefId` 不得被误判为时点字段；不得接受原始 query 文本。
5. API-17 额外出现 Body asOf、Query asOf、Header asOf 或任意别名时返回 400；未知/撤销/无权 ApprovedScenario 返回统一拒绝。
6. 所有被拒绝请求均不得执行检索、创建成功 QueryRun 或覆盖服务端 as_of；普通日志不得记录受限 payload。

## W05｜partial_amends Claim Inventory 与完整范围证明（P2-17）

建立虚构且固定的 V1→V2 fixture：

- V1 ClaimInventory：C1、C2、C3，覆盖所有 SectionVersion；section_count、claim_count 与逐 section claim_count 均与实际数组一致。
- V2 ClaimInventory：C1'、C2'、C4；C1/C2 被修订，C3 在 V2 未重述但仍继续适用，C4 为新增 claim；同样校验 section_count、claim_count 与逐 section claim_count。
- 完整 AmendmentScope 应包含：C1→C1'（mapped）、C2→C2'（mapped）、C3（unchanged）、C4（added）。

断言：

1. source/target inventory 均绑定正确 DocumentVersion、canonical_text_sha256、normalization_version 和完整 SectionVersion 清单；两侧各有 result=complete 的独立 ClaimInventoryAttestation。
2. source inventory 中每个 claim 恰有一条 mapped/carried_forward/unchanged/removed 处置；target inventory 中每个 claim 恰有一条 mapped/carried_forward/added 处置。
3. 只提交 C1→C1' 而遗漏 C2/C3，尝试把 scope_complete 设为 true，必须被拒绝；scope_complete 不接受客户端直接写入。
4. inventory 的 section_count/claim_count、逐 section claim_count 与实际数组不相等，section_inventory 排序/唯一性错误，claim 区间越界或跨出所属 section，claim 文本 hash 与对应 canonical text 不符，重复 source/target claim、跨版本引用、hash 不符、section 遗漏均为 unresolved/rejected。
5. `carried_forward` 必须 source/target claim hash 相同；mapped/carried_forward 均严格一对一；split/merge、多对一、竞争映射 fail closed。
6. unchanged 必须有显式审核 disposition；不能以“无映射行”推断 unchanged。
7. ScopeReviewEvent 的 creator 固定为目标 DocumentVersion.creator_principal_id；reviewer 与 publisher 均须不同于该 creator，reviewer 可以等于 publisher，符合 L-008。ClaimInventoryAttestation 的 attestor 也须不同于对应 DocumentVersion creator。
8. ScopeReviewEvent 必须绑定 source/target inventory hash、两侧 ClaimInventoryAttestation ID 和 scope manifest hash；ScopeReviewEvent 不得进入 scope_manifest_hash，避免循环。
9. V1→V2→V3 连续链仍须覆盖 effective_at 前/中/后、环、重叠、缺失中间边、后续映射缺失不得复活旧 claim。

## W08｜BuildSourceSnapshot 完整性与跨语言规范化（P2-16）

对固定 WikiBuild 建立以下变体：

1. 删除一条 required source 明细；
2. 插入重复 document_version_id；
3. 插入 manifest 之外的额外来源行；
4. 篡改 raw/canonical hash 或 normalization_version；
5. 篡改 relation_scope_refs 或 ACL/Policy hash；
6. 修改 aggregate hash；
7. 把 required_for_build 改为 false；
8. 仅改变数据库自然返回顺序；
9. 篡改规范化 manifest 字节但不重算合法 hash；
10. 修改 source_mapping_hash 或 principal_mapping_snapshots；
11. 在 SourceMappingManifest 中注入 build_source_snapshot_hash 或 snapshot_entry_hash，造成反向依赖；
12. 缺少字段、额外字段、null 与缺失混用、重复 JSON key；
13. 相同时间的不同 offset/精度表示；
14. 不同语言实现对同一 Golden Vector 计算 hash。

断言：

- 1–7、9–13 均不得通过发布或 Wiki Evidence Detail；整个 build 派生内容 fail closed。
- 8 排序后必须得到相同 canonical manifest/hash。
- 10 修改 mapping hash 必须导致 BuildSourceSnapshot aggregate hash 校验失败。
- 11 必须在 schema validation 阶段拒绝，任何 hash 依赖不得成环。
- 12 缺失/额外/重复字段拒绝；nullable 字段必须显式 null。
- 13 `2026-12-05T20:00:00+08:00`、`2026-12-05T12:00:00Z`、`2026-12-05T12:00:00.000Z` 统一为 `2026-12-05T12:00:00.000000Z`；超过六位小数、无时区、leap second 拒绝。
- 14 必须得到主技术契约 §3.5 的 schema-complete 固定 SHA-256：`1a653a102819b99bbe5dc39b2c90d53eea4ff0a4ce50673770de735981944426`。
- API-07、API-09、API-10 使用同一完整快照门禁；不得只校验单条 evidence 来源。

## W09｜并发、撤回、幂等和 AccessScope 原子性（P2-10/P2-13/P1-09）

### 通用夹具与记录

- 每个用例使用独立 fixture、固定测试时钟和确定性事务屏障。
- 默认 TopicGeneration：source_epoch=7、publication_generation=12、active_build=OLD、active_index=IDX12；候选 A/B 捕获 E=7、N=12、B=OLD，target=13。
- 每次记录 principal、request/idempotency key、attempt_id、traceId、Guard 类型/模式/排序、锁前初步集合、锁后 current-read 集合、source_mapping_version/hash、TopicGeneration 前后值、HTTP、AuditEvent、PublicationEvent、IdempotencyRecord 状态及 barrier 到达/释放顺序。
- `*_GUARD_WAITING` 事件只能在数据库/Guard observer 确认事务确实进入锁等待后触发；不得仅在“准备发送请求”时触发。等待状态使用明确 observer/event 与测试协调器确认；禁止 sleep。

### RACE-01｜撤回先提交、旧 Build 后发布

Barriers：`BUILD_AFTER_SNAPSHOT`、`BUILD_BEFORE_CAS`、`WITHDRAW_GUARD_ACQUIRED`、`BUILD_LOGICAL_GUARD_WAITING`、`WITHDRAW_COMMITTED`。

- Build A 捕获 E/N/B 后暂停。
- T2 API-03 撤回来源，完整失效并提交。
- A 恢复后 API-07=409，候选 stale，不产生成功 PublicationEvent。
- API-03 成功为 200 `WITHDRAWAL_COMMITTED`；source_epoch=8、publication_generation=13、active pointers=NULL、availability=unavailable。
- 成功撤回 AuditEvent 恰一条；API-07 stale 候选拒绝 AuditEvent 恰一条；本交错 AuditEvent 总增量=2，PublicationEvent 增量=0；撤回 IdempotencyRecord=`succeeded`，API-07 IdempotencyRecord=`terminal_failure`。
- 撤回事务失败分支：API-03=503；来源及 TopicGeneration 全部保持原值；无成功撤回 AuditEvent/PublicationEvent；回滚后控制事务写一条失败 AuditEvent，并将 IdempotencyRecord=`retryable_failure` 或 `terminal_failure`。
- 同 key + 同 hash 重试不得重复产生成功撤回事件；重试须重新读取权威状态。

### RACE-02｜同代次双 Build

Barriers：`A_READY`、`B_READY`、`A_AFTER_CAS`、`B_BEFORE_CAS`。

- A/B 均捕获 E=7/N=12/OLD，target=13。
- A 先 CAS 成功；B 后 CAS=409。
- 恰有一个 Active 指针、一条成功 PublicationEvent；B 索引 stale 且不可查询。
- A 成功发布 AuditEvent 一条，B CAS 冲突 AuditEvent 一条；AuditEvent 总增量=2。两个 IdempotencyRecord 分别为 succeeded 与 terminal_failure；不得出现双成功或结果与 active 指针不一致。

### RACE-03｜ACL 收紧与主体差异

Barriers：`BUILD_CAPTURED_ACL_H1`、`ACL_POLICY_GUARD_ACQUIRED`、`ACL_COMMIT_H2`、`BUILD_RESUME`。

- 候选捕获 ACL H1 后暂停；T2 取得 PolicyGuard 排他保护并更新 H2，完整失效受影响主题。
- 恢复候选后 API-07=409，候选 stale。
- 失权 P2 对 Raw/Wiki 正文 API-08/API-09 均为 404 `NOT_FOUND_OR_NOT_VISIBLE`；仍有权 P1 在主题 unavailable 时 API-08=423 `RESOURCE_NOT_READY`。
- ACL 更新成功 AuditEvent 一条、API-07 版本冲突失败 AuditEvent 一条；AuditEvent 总增量=2，PublicationEvent 增量=0。ACL 更新 IdempotencyRecord=succeeded；API-07 IdempotencyRecord=terminal_failure。ACL、source_mapping_version/hash、TopicGeneration 一致；权限变更事务失败时全部回滚。

### RACE-04｜索引写失败

Barriers：`AUTHORITATIVE_INVALIDATION_COMMITTED`、`INDEX_AFTER_FIRST_SEGMENT_WRITE`、`INDEX_FAILURE_INJECTED`。

- 权威失效先提交，索引写入在确定性位置失败。
- 主题保持 unavailable、active_index=NULL；API-08=423；旧 IDX12 不得 fallback。
- 候选 failed，失败 AuditEvent 存在；不得将派生索引写入失败伪装为权威发布成功。

### RACE-05｜查询最终复核与响应线性化点

Barriers：`QUERY_AFTER_INITIAL_AUTHZ`、`QUERY_BEFORE_FINAL_REVALIDATION`、`QUERY_FINAL_AUTHZ_COMMITTED`。

- 场景 A：查询初检通过后暂停；撤回先提交；恢复查询。最终复核失败，API-08/API-10 不返回正文/evidence；QueryRun.final_revalidation_result=failed；不可见 404，权威依赖不可用 503。
- 场景 B：查询完成最后一次权威 current-read 并越过响应授权线性化点后，撤回提交。已提交/发送的字节不声称可撤回；审计记录顺序，后续新请求必须观察撤回后状态。
- QueryRun 必须记录 final_revalidation_at、generation、source_mapping_hash 和结果；不得使用缓存旧 epoch/ACL/mapping hash。

### RACE-06｜自然到期

Barriers：固定测试时钟 `BEFORE_VALID_UNTIL_EXCLUSIVE`、`AT_VALID_UNTIL_EXCLUSIVE`。

- 不更新 DB generation，推进固定时钟至 valid_until_exclusive。
- Wiki 整页、Evidence Detail、最终引用均因完整来源门禁拒绝；Raw Source-A 依自身有效性独立判断。
- 不得因索引未清理或 generation 未变而继续返回到期来源。

### RACE-07｜已知多主题集合全成全败与幂等失败状态

Barriers：`LOCK_T1`、`LOCK_T2`、`INJECT_FAILURE_BEFORE_T3_UPDATE`、`BUSINESS_TX_ROLLED_BACK`、`IDEMPOTENCY_FAILURE_COMMITTED`。

- 服务端推导 T1/T2/T3；更新 T1/T2 后在 T3 前注入失败。
- 来源状态、source_mapping_version/hash、T1/T2/T3 epoch/generation/active pointers 全部回滚；无成功 PublicationEvent/AuditEvent。
- 业务事务回滚后，独立短控制事务将 IdempotencyRecord 更新为 retryable_failure 或 terminal_failure，并写一条失败 AuditEvent；不得为 succeeded。
- 可重试失败只允许同 key + 同 hash 有界重试；重试必须重新发现并校验完整集合。
- 成功路径三个主题全更新，事件覆盖完整集合，不允许部分提交。

### RACE-08｜来源映射新增与撤回竞态（P1-09）

初始：来源 S 属于 LogicalDocument L，S 已被 T1 Active Build 使用；T2 尚无 S 的有效来源依赖；T1/T2 均有独立 Active 指针。R=API-03 撤回；P=API-04 新增 T2 候选依赖，随后可由 API-07 发布。

**交错 A：撤回先获得 LogicalDocument guard**

Barriers：`R_LOGICAL_GUARD_ACQUIRED`、`P_BEFORE_LOGICAL_GUARD_ACQUIRE`、`P_LOGICAL_GUARD_WAITING`、`R_BEFORE_COMMIT`、`R_COMMITTED`、`P_AFTER_GUARD_REACQUIRE`。

1. R 获得 L 的排他 guard，锁后 current-read 发现 T1。
2. P 尝试 API-04 新增 T2 来源依赖；observer 必须确认 P 已进入 L guard 锁等待。
3. R 撤回 S、递增 mapping version、失效 T1 并提交。
4. P 恢复后重新读取来源状态，API-04=409；不得写入可发布 T2 依赖。
5. R 的 API-03=200；成功撤回 AuditEvent 恰一条；P 的 API-04 拒绝 AuditEvent 恰一条；该交错 AuditEvent 总增量=2、PublicationEvent 增量=0；撤回 IdempotencyRecord=succeeded；P 的 IdempotencyRecord=terminal_failure。
6. 同 key 重试不得重复写成功撤回事件。

**交错 B：API-07 发布先获得 LogicalDocument guard**

API-04 候选创建与 API-07 发布是两个独立写请求、两个独立业务事务，各自具有 IdempotencyRecord 与 AuditEvent；不得把两个 API 合并成一个事务或跨请求持有数据库锁。

Barriers：`P_API04_CANDIDATE_COMMITTED`、`P_API07_LOGICAL_GUARD_ACQUIRED`、`R_BEFORE_LOGICAL_GUARD_ACQUIRE`、`R_LOGICAL_GUARD_WAITING`、`P_API07_BEFORE_COMMIT`、`P_API07_PUBLISHED`、`R_AFTER_GUARD_REACQUIRE`、`R_BEFORE_TOPIC_UPDATES`。

1. P 先通过 API-04 创建 T2 候选依赖并提交：写入 WikiContribution、BuildSourceSnapshot、SourceTopicMapping，L.source_mapping_version 从 v 递增到 v+1 并重算 source_mapping_hash；API-04 IdempotencyRecord=succeeded，产生一条候选创建 AuditEvent，不产生 PublicationEvent。
2. P 随后发起独立 API-07；取得 IdempotencyRecord、PolicyGuard 和 L 的 LogicalDocument guard，锁后 current-read 验证完整候选快照；在 `P_API07_BEFORE_COMMIT` 暂停并继续持有本次 API-07 事务锁。
3. R 发起 API-03；observer 确认 R 已在同一 L guard 上真实等待。
4. P 的 API-07=200 并提交 T2 发布；若该发布使 WikiContribution/SourceTopicMapping 状态由 candidate 转为 active，L.source_mapping_version 必须再递增到 v+2 并重算 source_mapping_hash；API-07 IdempotencyRecord=succeeded，新增一条 PublicationEvent 和一条发布 AuditEvent。
5. R 恢复后 current-read 必须发现 T1+T2；同一事务失效两个 TopicGeneration 并撤回 S。
6. R 的 API-03=200，IdempotencyRecord=succeeded；撤回在同一权威事务中使 L.source_mapping_version 再递增到 v+3、重算 source_mapping_hash，并新增一条撤回 AuditEvent；最终 T1/T2 均 unavailable、active pointers=NULL，任何 Active Build 均不得继续引用已撤回 S。
7. 本交错总计：API-04、API-07、API-03 三个写 attempt 均 succeeded；AuditEvent 恰三条（候选创建、发布、撤回各一条）；PublicationEvent 恰一条（仅 API-07 发布）。

**多主题失败分支：** 在 R 已锁定 T1/T2、更新 T1 后、更新 T2 前注入权威事务失败。API-03=503；来源撤回状态、mapping version/hash、T1/T2 generation/active pointers 全部回滚；无成功撤回 AuditEvent/PublicationEvent；独立短控制事务提交 IdempotencyRecord 失败状态和恰一条失败 AuditEvent。重试必须重新发现 T1+T2，不能复用旧集合。

### RACE-09｜共享 AccessScope 关联与策略变更竞态（P1-09）

初始：AccessScope-A 属于 policy domain PD-A，已绑定 L1/T1；L2/T2 未绑定。策略版本=1。R=修改 AccessScope-A 策略定义（PolicyGuard 排他）；P=新增 L2 与 AccessScope-A 的关联（PolicyGuard 共享）。

**交错 A：策略变更先获得排他保护**

Barriers：`R_POLICY_GUARD_EXCLUSIVE_ACQUIRED`、`P_BEFORE_POLICY_GUARD_SHARED_ACQUIRE`、`P_POLICY_GUARD_WAITING`、`R_POLICY_COMMITTED`、`P_AFTER_POLICY_GUARD_REACQUIRE`。

1. R 取得 PD-A PolicyGuard 排他保护；锁后枚举关联集合，只包含 L1。
2. P 尝试新增 L2 绑定；observer 确认 P 已在同一 PolicyGuard 上等待共享保护。
3. R 将 policy version 1→2；L1.source_mapping_version 必须单调递增且 source_mapping_hash 按新 policy version 重算；T1 失效与策略变更同一权威事务提交。
4. P 恢复后必须 current-read 新 policy version/hash 并重新授权；本 fixture 的新策略明确禁止 L2 绑定，因此返回 403 ACCESS_DENIED，不写 L2 绑定；P IdempotencyRecord=terminal_failure，并记录一条失败 AuditEvent。
5. R IdempotencyRecord=succeeded；策略变更成功 AuditEvent 恰一条；P 失败 AuditEvent 恰一条；无 PublicationEvent；T2 不得因未提交绑定产生变化。

**交错 B：关联新增先获得共享保护**

Barriers：`P_POLICY_GUARD_SHARED_ACQUIRED`、`R_BEFORE_POLICY_GUARD_EXCLUSIVE_ACQUIRE`、`R_POLICY_GUARD_WAITING`、`P_BINDING_COMMITTED`、`R_AFTER_POLICY_GUARD_REACQUIRE`、`R_BEFORE_TOPIC_UPDATES`。

1. P 取得 PD-A PolicyGuard 共享保护与 L2 guard，新增绑定并递增 L2.source_mapping_version、重算 L2.source_mapping_hash；同事务使 T2 unavailable，提交。
2. R 尝试取得 PD-A 排他保护；observer 确认 R 已进入等待。
3. P 成功提交，P IdempotencyRecord=succeeded，新增绑定 AuditEvent 恰一条。
4. R 恢复后在排他保护下重新枚举，必须发现 L1+L2；锁定两端 LogicalDocument 与 T1/T2，更新策略，并分别递增 L1/L2.source_mapping_version、重算两者 source_mapping_hash；同事务失效 T1/T2。
5. R IdempotencyRecord=succeeded，策略更新 AuditEvent 恰一条；无 PublicationEvent；最终 T1/T2 均 unavailable，policy version=2。
6. 不允许出现策略已收紧但 T2 仍保留旧权限、或关联已新增但 source_mapping_version 未递增的状态。

### W09-API16｜expectedSourceEpochs 边界（P2-09）

使用两个独立 fixture：A 的服务端 affected topic set 为空；B 的服务端 affected topic set 为 `{leave-policy}`。

- A 请求显式 `expectedSourceEpochs: {}`：允许提交，不更新 TopicGeneration；来源状态、source_mapping_version、AuditEvent 与 IdempotencyRecord 仍按事务规则提交。
- A 请求省略 `expectedSourceEpochs`：400 VALIDATION_ERROR。
- A 请求提供任意非空 map：409 EXPECTED_SOURCE_EPOCHS_MISMATCH。
- B 请求显式空 map：409 EXPECTED_SOURCE_EPOCHS_MISMATCH。
- B 请求键集合精确且 epoch 为非负安全整数且匹配：允许继续；缺项、多项、未知 topic、负数、浮点数、字符串或超过 2^53-1 的值均拒绝；集合/epoch 不匹配返回 409。
- `leave-policy` 合法；`Leave-policy`、`leave_policy`、`leave policy`、`-leave-policy`、`leave-policy-`、`leave--policy`、非 ASCII topic key 均 400 VALIDATION_ERROR；不得自动 lower-case 或 Unicode normalization。
- JSON 中重复 `topic key`、重复 `expectedSourceEpochs` 字段、以及 JSON escape 解码后相同的重复键均 400；不得 first/last-value-wins。
- 所有校验必须在任何业务副作用和 TopicGeneration 更新前完成；客户端不得提供或覆盖服务端 affected topic set。

### RACE-10｜PrincipalMappingGuard 与权限快照竞态（P2-10）

初始：PrincipalMappingDomain PMD-1，mapping_version=4；L1/T1 与 L2/T2 均依赖该映射域。U=身份映射变更（排他保护）；W=依赖该映射域计算权限快照的写事务（共享保护）。

**交错 A：身份映射变更先获得排他保护**

Barriers：`U_PRINCIPAL_GUARD_EXCLUSIVE_ACQUIRED`、`W_BEFORE_PRINCIPAL_GUARD_SHARED_ACQUIRE`、`W_PRINCIPAL_GUARD_WAITING`、`U_MAPPING_COMMITTED`、`W_AFTER_PRINCIPAL_GUARD_REACQUIRE`。

1. U 取得 PMD-1 PrincipalMappingGuard 排他保护，锁后枚举全部依赖 LogicalDocument，更新 mapping_version=5；L1/L2.source_mapping_version 均递增、source_mapping_hash 均按新映射重算，并使全部受影响主题失效。
2. W 尝试共享保护；observer 确认 W 已进入等待。
3. U 提交后 W 恢复，必须 current-read mapping_version/hash=5 并重新授权；本 fixture 中新映射不再授予 W 所需角色，故返回 403 ACCESS_DENIED，不得使用旧 version=4 快照写入候选或发布。U 必须对 L1/L2 的 source_mapping_version/hash 更新及全部关联主题失效同事务提交。
4. U IdempotencyRecord=succeeded；W IdempotencyRecord=terminal_failure；U 成功 AuditEvent 一条，W 失败 AuditEvent 一条；无 PublicationEvent。

**交错 B：权限快照写事务先获得共享保护**

Barriers：`W_PRINCIPAL_GUARD_SHARED_ACQUIRED`、`U_BEFORE_PRINCIPAL_GUARD_EXCLUSIVE_ACQUIRE`、`U_PRINCIPAL_GUARD_WAITING`、`W_SNAPSHOT_COMMITTED`、`U_AFTER_PRINCIPAL_GUARD_REACQUIRE`。

1. W 取得 PMD-1 共享保护，基于 mapping_version=4 完成受控候选快照写入并提交；记录所用 mapping version/hash。
2. U 尝试排他保护；observer 确认 U 已进入等待。
3. W 提交后 U 恢复，必须通过 PrincipalMappingDomain 的权威反向依赖关系枚举完整 L1+L2 集合，递增两者 source_mapping_version、重算 source_mapping_hash 并失效全部关联主题；若反向集合与两份 LogicalDocument 的 principal_mapping_snapshots 不一致，必须 fail closed。
4. 后续若 W 尝试 API-07 发布该候选，必须返回 409、候选 stale、IdempotencyRecord=terminal_failure 并产生一条失败 AuditEvent；不得产生 PublicationEvent。W 的候选创建、U 的映射变更、W 的发布拒绝三个写 attempt 各有且仅有一条 AuditEvent；最终不允许任何主题继续使用过期 mapping_version=4 的权限快照。

### W09 通用完成条件

- 所有交错必须由显式 barrier 与锁等待 observer 控制；禁止 sleep。
- 所有成功事件数量、失败事件数量、IdempotencyRecord 终态和 TopicGeneration 最终状态必须逐项断言。
- 所有失败分支必须证明权威状态全回滚；重试必须重新发现完整集合。
- RACE-01～10 均为未来验收标准，当前 Not Run。

## W10｜代次与 CAS

继承 V0.2.2/V0.2.3：candidate expected=N/target=N+1；ready 不可查询；CAS 成功后 active generation 与 index target 一致；CAS 失败候选 stale；同代次并发仅一个 active 指针与一条成功 PublicationEvent。

## W12｜QueryRun 可复现性、Gold 隔离与审计

- 开发集 QueryRun 通过 dataset_release_id + question_id + question_version_id 还原精确输入版本。
- `payload_sha256` 与 `query_hash` 均为 JSON 解码后的 query 字符串 UTF-8 bytes SHA-256，必须相等；HTTP 请求体 hash 不得混用。
- 受限 QueryRun 仅保存 opaque external reference、payload hash 和访问策略引用；授权 evaluator 才能在负责人指定的受控环境解引用。
- 普通开发身份不得读取受限题目；正式题目、Gold 和包含题目/答案的原始输出不得进入共享仓库、普通应用日志或 QueryRun 元数据。
- 无不可变输入引用必须标记 not_replayable，不纳入精确复现统计。
- D-15 Gold 隔离要求同时追踪到 QueryInputReference、API-12/API-13 和 W12。

## 执行状态

W01–W12、RACE-01～10 均 **Not Run**。本补丁只增加测试设计和断言；没有执行程序、API、数据库、并发、权限、索引或性能测试。
