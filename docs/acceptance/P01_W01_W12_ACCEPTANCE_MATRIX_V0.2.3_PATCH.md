# P01-02｜W01–W12 验收矩阵 V0.2.3 修订补丁

- 固定基线：864084296a6b790c28fdcdbe2835dc6c6e4104d6
- 状态：测试设计，未执行、未通过；与 V0.2、V0.2.1、V0.2.2 矩阵合并阅读。
- 所有用例必须保存首次失败；不得删除失败断言或以 sleep 推断并发顺序。

## W03｜asOf 多通道拒绝（P2-15）

固定普通 /search 请求，不提供任何时点参数时，服务端仅从 ExperimentConfigVersion 注入 experiment_as_of。以下输入逐项和组合提交均必须在检索前返回 400 CLIENT_AS_OF_NOT_ALLOWED：

- Body：asOf、as_of、as-of、asof、queryAsOf、query_as_of、query-as-of、experimentAsOf、experiment_as_of、experiment-as-of；覆盖大小写变化、嵌套字段、null、空字符串和重复 JSON key。
- Query：同一组别名；覆盖重复参数、大小写变化、URL 百分号编码后的等价键名及多个别名同时出现。
- Header：As-Of、X-As-Of、X-AsOf、X-Query-As-Of、X-Query-AsOf、X-Experiment-As-Of、X-Experiment-AsOf、X-Original-As-Of、X-Forwarded-As-Of；覆盖大小写变化、重复 Header、空值和代理合并的逗号值。
- 混合：Body + Query、Query + Header、Body + Header、三通道同时注入。
- API-17 只接受 approvedScenarioId；任一客户端时点输入仍返回 400。

断言：所有被拒绝请求均未执行检索、未创建成功 QueryRun、未覆盖服务端 as_of；普通日志不得记录受限 payload。

## W05｜partial_amends 链式 claim 语义（P2-17）

使用独立虚构测试夹具 V1→V2→V3：
- V1 claim C1 经 V1→V2 的有效 AmendmentScope 映射到 V2 claim C2；
- V2 claim C2 经 V2→V3 的有效 AmendmentScope 映射到 V3 claim C3；
- 固定时钟分别位于两次 effective_at 之前、之间和之后。

断言：
- 第一段生效前只允许 V1 claim；
- 第一段生效后、第二段生效前只允许 V2 claim；
- 第二段生效后只允许 V3 claim；
- 每段 scope manifest 完整、hash 一致且 EvidenceAnchor 精确支持 target claim；
- scope_complete 未验证时，未映射旧 claim 不得被默认为 unchanged；
- 环、非单调 effective_at、重叠竞争映射、缺失中间边、无证据映射、split/merge 或多对一未声明均 fail closed；
- 不得因后续映射缺失而使已被明确替代的旧 claim 复活。

## W08｜BuildSourceSnapshot 完整性（P2-16）

对同一固定 WikiBuild 建立以下变体：
1. 删除一条 required source 明细；
2. 插入重复 document_version_id；
3. 插入 manifest 之外的额外来源行；
4. 篡改一条 raw/canonical hash 或 normalization_version；
5. 篡改 relation_scope_refs 或 ACL/Policy hash；
6. 修改 WikiBuild aggregate hash，使其与明细不一致；
7. 把 required_for_build 改为 false；
8. 仅改变数据库自然返回顺序但保持内容集合不变；
9. 在测试夹具中篡改待校验的规范化 manifest 字节序列（字段值或字节内容）但不重算合法 hash；本用例不要求额外持久化 manifest blob。

断言：
- 1–7、9 均不得通过发布或 Wiki Evidence Detail；整个 build 派生内容 fail closed。
- 8 在服务端按规定排序后应得到同一 canonical manifest hash，不得因数据库自然顺序导致不稳定。底层明细行的自然读取顺序不构成篡改；服务端必须先按规范排序再序列化。
- API-07、API-09、API-10 使用同一完整快照门禁；不得只校验单条 evidence 来源。

## W09｜并发、撤回和多主题原子性（P2-13）

### 通用夹具与记录

每个用例使用独立 fixture。初始 TopicGeneration：source_epoch=7、publication_generation=12、active_build=OLD、active_index=IDX12；候选 A/B 捕获 E=7、N=12、B=OLD，target=13。每次记录：
- 请求 principal、request/idempotency key、traceId；
- LogicalDocument guard 获取顺序、PolicyGuard 版本；
- source_mapping_version/hash（锁前初步值、锁后 current-read 值、提交前复核值）；
- DocumentRelation、AmendmentScope、WikiContribution、BuildSourceSnapshot、SourceTopicMapping 快照；
- TopicGeneration 前后值、索引状态、HTTP 结果；
- AuditEvent、PublicationEvent、QueryRun 和 IdempotencyRecord 最终状态；
- 每个 barrier 的到达与释放顺序。

所有 barrier 由测试协调器显式释放；禁止 sleep。

### RACE-01｜撤回先提交、旧 Build 后发布

Given：来源 S 属于 T1，T1 初始 E=7/N=12/OLD/IDX12；Build A 已捕获 E/N/B 并停在 B2_BEFORE_BUILD_CAS。

When：T2 调 API-03 撤回 S，取得来源 guard，锁定完整映射和 T1，提交撤回。

Then：
- API-03 成功为 HTTP 200 WITHDRAWAL_COMMITTED；
- T1 source_epoch=8、publication_generation=13、active_build/index=NULL、availability=unavailable；
- S 的撤回时间由服务端生成，source_mapping_version 递增；
- 恢复 A 后 API-07=409，候选 A=stale，不产生成功 PublicationEvent；
- 对已撤回 Raw 内容 API-09=404；对仍有权但主题不可服务的普通检索 API-08=423；
- 存在唯一成功撤回 AuditEvent；不存在部分主题更新。

失败分支：在 T2 提交前注入权威事务失败，API-03=503；S 仍未撤回，T1 所有权威字段保持原值，无成功撤回事件；同 key + 同 hash 的有界重试必须重新读取当前映射，不能重放旧集合。

### RACE-02｜同代次双 Build

沿用 V0.2.2 RACE-02。A/B 同时捕获 E=7/N=12/OLD、target=13；A 先 CAS 成功，B 后 CAS=409。恰有一个 Active 指针和一条成功 PublicationEvent；B 索引 stale 且不可查询。

### RACE-03｜ACL 收紧与主体差异

Given：Build A 捕获 ACL H1；Principal P1 当前有权，P2 将因 ACL H2 失权；主题初始可服务。

When：T2 在相同 PolicyGuard/LogicalDocument guard 协议下提交 ACL H2 并失效所有受影响主题；恢复 A。

Then：
- API-07=409，旧候选不激活；
- P2 对 Raw/Wiki 正文 API-08/API-09 均为 404 NOT_FOUND_OR_NOT_VISIBLE，不泄露隐藏来源；
- 仍有权的 P1 在主题 unavailable/rebuilding 期间 API-08=423 RESOURCE_NOT_READY；
- 对旧失效 Wiki evidence 的 API-09=404；
- ACL、source_mapping_version、TopicGeneration 和 AuditEvent 一致。

### RACE-04｜索引写失败

沿用 V0.2.2 RACE-04：权威失效先提交，索引写入注入失败；主题保持 unavailable、active index=NULL，API-08=423，旧 IDX12 不得 fallback，候选 failed 且失败 AuditEvent 存在。

### RACE-05｜查询最终复核与响应线性化点

定义响应授权线性化点为：服务端完成最后一次权威 current-read，并在同一复核边界内确认来源有效、当前 Principal 有权、TopicGeneration 与候选一致之后，允许提交响应的时刻。

场景 A：查询初检通过后停在 QUERY_BEFORE_FINAL_REVALIDATION；撤回事务先提交；恢复查询。Then：最终复核失败，API-08/API-10 不返回正文或 evidence，QueryRun.final_revalidation_result=failed；不可见返回 404，权威依赖不可用返回 503。

场景 B：查询先完成最终复核并越过线性化点，随后撤回事务提交。Then：该在途响应按最终复核时点记录为已授权，不声称能撤回已经提交/发送的字节；审计记录两事务先后顺序。后续新请求必须观察撤回后的权威状态。

断言：最终复核不得使用缓存的旧 epoch、旧 ACL 或旧 mapping hash；QueryRun 记录 final_revalidation_at、generation、source mapping hash 与结果。

### RACE-06｜自然到期

沿用 V0.2.2 RACE-06：固定测试时钟到 valid_until_exclusive；即使 DB generation 不变、索引未清理，Wiki 整页/Evidence Detail/最终引用仍因完整来源门禁拒绝；Raw Source-A 依其自身有效性独立判断。

### RACE-07｜已知多主题集合的全成全败

Given：权威发现 T1/T2/T3，所有来源 guard 已锁定，mapping version/hash 已固定。

When：屏障在更新 T1、T2 后、更新 T3 前注入失败。

Then：来源状态、source_mapping_version、T1/T2/T3 epoch/generation/active pointers 全部回滚；无成功 PublicationEvent/AuditEvent；业务事务回滚后 IdempotencyRecord 经独立短控制事务置为 retryable_failure 或 terminal_failure，不得为 succeeded。可重试失败只允许同 key + 同 hash 有界重试，重试必须重新发现和校验完整集合。

成功路径：三个主题全部更新，事件记录覆盖完整集合，不允许部分提交。

### RACE-08｜撤回与并发新增主题映射（P1-09）

初始状态：来源 S 属于 LogicalDocument L，S 已被 T1 的 Active Build 使用；T2 尚未成为 S 的有效主题依赖。并发发布 P 计划将 S 加入 T2。

交错 A——撤回先取得 guard：
1. R 执行初步发现后暂停；
2. R 取得 L 的排他 guard，并 current-read 重新计算完整映射；
3. P 尝试取得同一 L guard，必须等待；
4. R 失效 T1、撤回 S、递增 source_mapping_version 并提交；
5. P 恢复，重新读取 S 状态及 mapping version；
6. P 必须因来源已撤回/版本变化返回 409，候选 stale，不得新增可发布 T2 依赖。

交错 B——发布先取得 guard：
1. P 取得 L guard，写入 T2 的 WikiContribution、BuildSourceSnapshot、SourceTopicMapping，递增 source_mapping_version，并在合法 CAS 下提交 T2 发布；
2. R 等待 P 释放 guard；
3. R 取得 L guard，current-read 必须看到 T1+T2 的完整依赖集合；
4. R 锁定 T1、T2 TopicGeneration 并在同一事务失效二者，撤回 S 后提交。

最终断言：
- 不存在撤回成功但任一 Active TopicGeneration 仍指向包含已撤回 S 的 Build；
- 交错 A 中 P 被阻止或回滚；交错 B 中 R 必须发现并失效 T1+T2；
- source_mapping_version 单调递增，锁前初步集合不能替代锁后集合；
- mapping hash、BuildSourceSnapshot、WikiContribution、TopicGeneration、PublicationEvent、AuditEvent 和 IdempotencyRecord 相互一致；
- 所有受影响主题全成全败；无遗漏主题、无旧候选复活、无部分事件。

## W10｜代次与 CAS

沿用 V0.2.2 W10：candidate expected=N/target=N+1；ready 不可查询；CAS 成功后 active generation 与 index target 一致；CAS 失败候选 stale；同代次并发仅一个发布成功。

## W12｜QueryRun 可复现性与隔离

- 开发集 QueryRun 通过 dataset_release_id + question_id + question_version_id 还原精确输入版本。
- 受限 QueryRun 仅保存 opaque external reference 和 payload hash；授权 evaluator 可在受控环境解引用，普通开发身份不能读取。
- 重放前重新计算 exact-utf8-v1 hash；不一致拒绝重放。
- 无不可变输入引用的记录必须标记 not_replayable，不纳入精确复现实验统计。
- 共享仓库、普通应用日志和 QueryRun 元数据不得出现正式题目、Gold 或包含其内容的原始输出。

## 执行状态

本补丁只增加测试设计和断言。W01–W12、RACE-01～08 均 **Not Run**；没有执行程序、API、数据库、并发、权限或性能测试。