# P01｜W01–W12 验收矩阵候选 V0.2.1 修订补丁

- 基线：V0.2 `2af8c33e2d9710cdbe46c169b85977e806099922`
- 状态：测试设计修订，未执行、未通过
- 与 V0.2 W01–W12 合并阅读；冲突处以本补丁为准。

## W03｜增加 asOf 门禁与自然到期断言

- 普通 employee/hr/manager/admin 调用 `/search`，请求体/query/header 任意位置提交历史或未来 asOf：预期 400 `CLIENT_AS_OF_NOT_ALLOWED`。
- 普通请求不提交 asOf：服务端注入固定 experiment_as_of，QueryRun 记录来源为 server_experiment_config。
- 仅 evaluator 使用 approvedScenarioId 进入历史专项；客户端不能直接指定日期。
- NT-003 到期前后执行检索：即使 generation 未变化、索引未清理，过期 Raw 和依赖该来源的 Wiki 均不得返回。

## W08｜增加 Raw Version 审核/发布断言与权限快照

- 导入版本后状态 pending_review，普通检索不可见。
- 非 reviewer 审核返回 403；创建者自审被拒绝。
- reviewer approve 后状态 approved；reviewed hash 与版本哈希绑定。
- rejected 版本不可发布；内容修正需新建版本。
- 非 publisher 发布返回 403；无最新匹配审核事件发布返回 409。
- 发布成功由服务端生成 published_at，并在同一权威事务使受影响主题失效。
- 构建记录 permission policy version/hash、逐来源 ACL hash 和最终范围；构建期间 ACL 改变则旧 build 发布失败。

## W09｜竞态验收拆分（RACE-01～RACE-07）

| 子用例 | 并发/事务交错 | 预期权威状态 | 预期外部行为 |
|---|---|---|---|
| RACE-01 撤回中构建 | Build 捕获 epoch E；撤回事务先提交 E+1；Build 随后 CAS | active build 清空，publication generation 增长 | Build 发布 409；新查询不得返回旧 Raw/Wiki |
| RACE-02 同代次双构建 | A/B 同时捕获 E 和同一 expected active ID；A 先发布 | active_build_id=A；publication generation 仅成功递增一次 | B 因 active ID 不匹配 409 |
| RACE-03 权限收紧 | Build 捕获旧 ACL hash；ACL 变更事务先提交 | source_epoch 增长，active build/index 失效 | 旧 Build 发布失败；失权主体不可访问已发布旧 Wiki |
| RACE-04 索引写入失败 | 权威失效已提交，派生索引构建失败 | availability_state=unavailable，active index 为空 | 423 RESOURCE_NOT_READY；禁止 fallback 旧索引 |
| RACE-05 查询期间撤回 | Query 初检通过；撤回事务提交；响应前最终复核 | 权威 epoch/generation 已更新 | 最终复核失败则拒绝响应；记录最终复核时间。若响应已开始发送，明确记为在途请求边界 |
| RACE-06 自然到期 | 无数据库事件、epoch/generation 不变；valid_until_exclusive 已到 | 权威 generation 可保持不变 | Wiki runtime validity check 拒绝整页；不得因 generation 未变而返回 |
| RACE-07 多主题撤回 | 同一来源贡献多个 topic；事务更新 topic rows | 全部 topic 原子失效或全部回滚 | 不允许部分主题仍可服务；索引清理异步 |

每个子用例必须保留事务步骤/时间线、输入与执行身份、source_epoch、publication_generation、active_build_id、索引状态、HTTP 结果、traceId、AuditEvent 和首次失败/回归证据。

## W12｜身份与历史专项审计

增加断言：普通 admin 不因管理身份获得 evaluator；历史专项入口只允许服务端配置映射的 evaluator；共享仓库与普通应用日志不得出现正式题目/Gold。

## 执行状态

以上全部为设计断言。W01–W12 仍为 Not Run；本补丁没有运行代码、API、数据库、并发或性能测试。
