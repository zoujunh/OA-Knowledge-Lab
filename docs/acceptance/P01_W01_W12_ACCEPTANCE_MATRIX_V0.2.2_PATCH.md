# P01-02｜W01–W12 验收矩阵 V0.2.2 修订补丁
- 状态：测试设计，未执行；与 V0.2/V0.2.1 合并阅读。

## W08｜审核/发布职责
creator=C、reviewer=R、publisher=P：C=R 或 C=P 返回 403；C!=R 且 C!=P 允许；R=P 按负责人批准方案 A 允许。审核 hash 与发布版本 hash 不一致 409。审核/发布均留审计，不记录正文/Gold。

## W09｜RACE-01～07 可重复协议
通用夹具：每个用例独立 topic/database fixture；初始 TopicGeneration 为 source_epoch=7、publication_generation=12、active_build=OLD、active_index=IDX12；候选 A/B 捕获 E=7、expected generation=12、expected active=OLD，target=13。事务屏障必须由测试协调器显式释放，不使用 sleep 推断顺序。每次记录请求 principal、request/idempotency key、traceId、提交顺序、HTTP、权威行快照、索引状态、AuditEvent/PublicationEvent。

- RACE-01 撤回先提交。Barrier：`B1_AFTER_BUILD_SNAPSHOT`、`B2_BEFORE_BUILD_CAS`。T1 创建候选并停在 B2；T2 调 API-03 撤回来源并提交 source_epoch=8、availability=unavailable、active pointers=NULL；释放 T1。断言 API-07=409、active 仍 NULL、候选 stale、没有成功 PublicationEvent、撤回 AuditEvent 存在。
- RACE-02 同代次双构建。Barrier：`A_READY`、`B_READY`、`A_AFTER_CAS`、`B_BEFORE_CAS`。A/B 均 ready 且 target=13；A 先 CAS 提交 generation=13/active=A/index=IDX-A；B 后 CAS=409，IDX-B=stale；恰有一条成功 PublicationEvent，IDX-A 可服务、IDX-B 不可服务。
- RACE-03 ACL 收紧。Barrier：`BUILD_CAPTURED_ACL_H1`、`ACL_COMMIT_H2`、`BUILD_RESUME`。候选捕获 H1 后暂停；T2 更新 ACL 为 H2、source_epoch=8、主题 unavailable 并提交；恢复构建。API-07=409；旧 Build 不激活；失权 Principal 调 API-08 与 API-09 均为 404 NOT_FOUND_OR_NOT_VISIBLE；不得在错误详情暴露来源。
- RACE-04 索引写失败。先提交来源变更导致主题 unavailable、active pointers=NULL；在 index writer 的 `AFTER_FIRST_SEGMENT_WRITE` 注入确定性失败。断言 API-08=423 RESOURCE_NOT_READY、active index 仍 NULL、旧 IDX12 不得 fallback、候选状态 failed、失败 AuditEvent 存在；权威事务不被派生索引写入失败反向伪装成成功发布。
- RACE-05 查询期间撤回。Barrier：`QUERY_AFTER_INITIAL_AUTHZ`、`QUERY_BEFORE_FINAL_REVALIDATION`。查询初检通过后暂停；T2 撤回并提交；恢复查询。若尚未越过响应线性化点，API-08/10 不得返回正文或 evidence，QueryRun.final_revalidation_result=failed；按统一不可见策略 404，依赖不可用则 503。已越过线性化点的在途响应只记录竞态结果，不声称能撤回已发送字节。
- RACE-06 自然到期。固定测试时钟，不更新 DB generation；推进到 valid_until_exclusive。分别调用 API-08、API-09、API-10；其中 WikiBuild 有 Source-A（仍有效）和 Source-B（刚到期），直接请求 Source-A 对应的 Wiki evidenceId 也必须失败。断言整页、Evidence Detail、最终引用均不可服务，generation 可保持不变；Raw Source-A 自身证据仍按其独立来源规则判断。
- RACE-07 多主题原子性。服务端推导 T1/T2/T3；Barrier：`LOCK_T1`、`LOCK_T2`、`INJECT_FAILURE_BEFORE_T3_UPDATE`。事务更新 T1/T2 后在 T3 前注入失败并回滚。断言 T1/T2/T3 的 epoch/generation/active pointers 全部恢复原值、没有部分 PublicationEvent、操作可用同幂等键安全重试；成功路径则三个主题全部更新。并发反向请求必须遵循同一全局锁序，不产生部分提交。

## W10｜代次
候选 expected=N/target=N+1；ready 不可查询；CAS 成功后 active generation 与 index target 一致；CAS 失败候选 stale。双构建测试必须证明仅一个 active 指针和一条成功 PublicationEvent。

## W12｜审计与历史场景
QueryRun 可重建 query_mode/as_of_source、ExperimentConfigVersion、principal mapping、source_epoch/publication_generation/active_build 快照及最终复核结果；只存 query hash 和必要元数据。历史专项必须引用有效 ApprovedScenarioVersion；admin 不自动是 evaluator。

## 执行状态
W01–W12、RACE-01～07 全部 Not Run；本补丁未执行程序、API、数据库、并发或性能测试。
