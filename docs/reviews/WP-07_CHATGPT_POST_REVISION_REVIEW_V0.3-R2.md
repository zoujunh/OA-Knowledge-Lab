# WP-07 V0.3-R2｜ChatGPT 修订后规格一致性核验

[ChatGPT / 修订者同主体静态核验] [P01-04 / WP-07] [V0.3-R2]

- **被核验对象**：`docs/tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md`
- **正式规格 Commit**：`8d87db002cb7675b9124fe8be5081984c984de9a`
- **正式规格 Blob**：`d54794c97ce5a046177bc6f4935b43ba41e987b1`
- **修订基线**：V0.3-R1，Commit `02294ee5a4a2ef5f08aff68c9ae01919a2aeff4b`
- **核验输入**：
  - WP-03 V0.3：`docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md`，Blob `f42f5145b060c39a04414992c9c740335014b8e8`
  - WP-02 V0.2 R1：`docs/design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md`，Blob `bfa8df926049c0146d8f0604d67476902b39224f`
  - P01-02 V0.2.7 冻结契约：Commit `0bc14643f50d946971715ecdc9349a59d7d65605`
  - P01-04 任务书：`docs/tasks/P01-04_IMPLEMENTATION_SPEC.md`
- **核验性质**：静态跨文件一致性核验。修订和核验由同一 ChatGPT 主体完成，不冒充第三方独立审查。

## 1. 结论

<badge>PASS — Static Consistency</badge>

V0.3-R2 已解决 V0.3-R1 中“检索前写入 QueryRun”与“最终事务首次 INSERT QueryRun”的冲突。修订后的生命周期符合 WP-03 §3.1：预检成功后、检索开始前创建并提交 QueryRun，最终事务更新同一行。

本结论只覆盖本报告列出的静态规格关系，不代表代码、数据库、并发、HTTP、构建或运行测试通过。

## 2. 逐项核验

| 核验项 | 依据 | 结果 |
|---|---|---|
| QueryRun 创建时点 | WP-03 §3.1 要求检索前分配并写入 QueryRun | PASS：V0.3-R2 在预检通过后、检索/索引/模型 IO 前独立事务插入 |
| 最终写入行为 | WP-03 §3.1 要求候选、耗时、最终复核更新/关联同一 QueryRun | PASS：最终事务仅更新预创建行，不首次 INSERT |
| 请求幂等 | WP-03 §2.5 | PASS：仍按 Principal/Operation/Idempotency-Key 预约 Record→Attempt，request_hash 不与 query_hash 混用 |
| Attempt 与 QueryRun 关联 | WP-02 表 49、52、53 | PASS（应用层约束）：query_run_id=attempt_id，不增加字段、表或 FK；Attempt PK 唯一保证每个执行身份唯一 |
| API-08 | WP-03 API-08、§3.1 | PASS：唯一 Run/InputReference 及权限预检通过后创建；零/多匹配不写 QueryRun；空候选仍完成 QueryRun |
| API-17 | WP-03 API-17、§3.1 | PASS：Scenario/撤销/evaluator/Run/InputReference/权限预检通过后创建；客户端时点注入规则不变 |
| API-12 | WP-03 API-12 | PASS：只关联已有 QueryRun；executionRef 未批准前外部写仍关闭 |
| API-10 | WP-03 API-10 | PASS：仍禁用，不创建生成 QueryRun |
| 失败处理 | WP-02 表 49/52/53/55、WP-03 §2.5 | PASS：预检前失败不造 QueryRun；已创建后失败与 Attempt/Record 失败终态及唯一 Outcome 同一控制事务完成 |
| Retryable failure | WP-03 §2.5 与 P01-02 §2 | PASS：后续新 Attempt 使用新 QueryRun ID；旧失败 QueryRun 保留 |
| 崩溃恢复 | WP-03 §2.5、WP-02 表 49/52/53 | PASS：锁住 Record→Attempt 后按 query_run_id=attempt_id 定位未完成行；不安全/预算耗尽终态失败 |
| 最终成功提交未知 | WP-02 表 49/52/53/55 | PASS：QueryRun.completed_at、Attempt.succeeded、Record.succeeded/result_ref 同一事务，恢复检查完整终态 |
| 物理模型变更 | WP-02 §3、表 49/52/53/55 | PASS：没有新增列、表、FK、UK 或 DDL 要求 |
| 对外 API 变更 | WP-03 API-08/API-12/API-17 | PASS：无新增路径、请求字段或客户端执行 ID |

## 3. 核心不变量

1. API-08/API-17 的每个执行 Attempt 至多有一条 QueryRun，且 `query_run_id=attempt_id)。
2. QueryRun 只在 Run/InputReference/权限等前置校验通过后创建，且必须在检索前提交。
3. QueryRun 创建事务与最终结果事务分离；检索 IO 不持有业务数据库锁。
4. 最终成功事务只更新已存在 QueryRun，并与 Candidate、EvidenceUse、唯一 Outcome、Attempt 成功终态和 Record.result_ref 原子提交。
5. 已创建 QueryRun 后的失败/abandoned 记录与相应 Attempt/Record 终态在同一控制事务提交；completed QueryRun 不可改写。
6. retryable_failure 的后继 Attempt 使用新的 QueryRun；不同幂等键即使 query_hash 相同也不合并。
7. Record.result_ref 只在 succeeded 状态写入，并精确指向成功 Attempt 对应的 QueryRun。
8. API-12 不因自己的幂等 Attempt 而创建或替换 QueryRun。

## 4. 保留事项与风险

- QueryRun 不属于 WP-03 §2.6 已列出的独立全局锁层；V0.3-R2 明确由 Record→Attempt 锁保护 QueryRun 创建/更新，且不得先锁 QueryRun。实现必须证明无反向锁顺序。

- `query_run_id=attempt_id` 是应用层稳定身份映射；WP-02 没有跨表 FK。实现时必须对父身份、operation、Attempt 所属 Record 和 QueryRun 进行完整一致性校验；不一致 fail closed。
- QueryRun 的 completed_at IS NULL 是执行未终结形状；当前 Attempt 的 processing 状态是其权威归属。API-13 若展示未完成行，只能按现有白名单安全投影，不能自行新增对外状态。
- 具体租约、预算、退避、request_hash 编码仍按 WP-03 §5 待批准参数，不在本次修订中固定数值。
- API-12 executionRef、D-RELEASE-01、O01、F-06、O09、C-WIKI-REVIEW、API-10 等原有待决门禁保持不变。

## 5. 尚未执行的验证

以下全部保持 Not Run：
- 数据库连接、DDL/DML、FK/UK/CHECK 实际验证；
- QueryRun 预创建事务、最终事务和失败控制事务；
- 并发预约、相同/不同 Idempotency-Key 交错；
- QueryRun 预创建提交未知、最终提交未知、进程崩溃、丢响应和租约恢复；
- HTTP/API-08/API-12/API-17/API-13；
- 构建、模型、Gold、性能及 SEAL-FT。

需要在后续获得相应授权后由实际实现和测试证据验证。不得把本静态 PASS 描述为系统测试通过。

## 6. 负责人验收

负责人于 2026-12-07 明确要求 ChatGPT 修复最后一项问题，并将修订版作为正式版本提交 GitHub。本次记录该明确决定；正式验收范围仅为 WP-07 V0.3-R2 文档，不扩大 P01-04 整体验收范围，不启动 P01-05，不授权 P02 或任何环境/数据库/模型操作。
