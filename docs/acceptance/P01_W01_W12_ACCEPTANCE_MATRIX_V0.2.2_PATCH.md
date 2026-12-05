# P01-02｜W01–W12 验收矩阵 V0.2.2 修订补丁
- 状态：测试设计，未执行；与 V0.2/V0.2.1 合并阅读。

## W08｜审核/发布职责
creator=C、reviewer=R、publisher=P：C=R 或 C=P 返回 403；C!=R 且 C!=P 允许；R=P 按负责人批准方案 A 允许。审核 hash 与发布版本 hash 不一致 409。审核/发布均留审计，不记录正文/Gold。

## W09｜RACE-01～07 可重复协议
通用初始值：Topic T source_epoch=7、publication_generation=12、active_build=OLD、active_index=IDX12；候选 A/B 捕获 E=7/N=12/active=OLD，target=13。每个用例使用独立事务与命名 barrier，记录输入、事务顺序、HTTP、TopicGeneration 行值、索引状态、traceId、AuditEvent/PublicationEvent 和首次失败/回归。
- RACE-01 撤回先提交：暂停 A 发布；B 撤回提交 E=8、主题 unavailable、active 指针清空；释放 A。断言 A=409、无 active publication、旧索引不可服务。
- RACE-02 双构建：A/B 均 ready target=13；A CAS 成功设 generation=13/active=A；B 返回 409、索引 stale；仅一条成功 PublicationEvent。
- RACE-03 ACL 收紧：A 捕获 ACL H1；暂停发布，ACL 变 H2/E=8、主题 unavailable；A 返回 409；失权主体对旧 Wiki API-08/09 均不可见。
- RACE-04 索引写失败：权威失效已提交，注入 index writer failure；active index 为空、查询 423、无旧索引 fallback、失败审计存在。
- RACE-05 查询期间撤回：查询初检通过后停在 response-final-check barrier；撤回事务提交；释放查询。断言不返回正文/evidence，QueryRun final_revalidation=failed；已越过响应线性化点的字节不声称可撤回。
- RACE-06 自然到期：不改 DB generation，推进测试时钟至 valid_until_exclusive；API-08/09/10 均执行完整来源门禁；其他来源仍有效也不能绕过整页门禁。
- RACE-07 多主题原子性：来源影响 T1/T2/T3；在 T2 更新注入事务失败；断言三主题全回滚，或全部成功，不得部分失效；验证统一锁序和审计。
W09 每项均需断言 barrier、事务提交顺序、HTTP、权威行值、索引状态、审计事件。仍 Not Run。

## W10｜代次
候选 expected=N/target=N+1；ready 不可查询；CAS 成功后 active generation 与 index target 一致；CAS 失败候选 stale。

## W12｜审计与历史场景
QueryRun 可重建 query_mode/as_of_source、ExperimentConfigVersion、principal mapping、source_epoch/publication_generation/active_build 快照及最终复核结果；只存 query hash 和必要元数据。历史专项必须引用有效 ApprovedScenarioVersion；admin 不自动是 evaluator。

## 执行状态
W01–W12、RACE-01～07 全部 Not Run；本补丁无程序、API、数据库、并发或性能执行证据。
