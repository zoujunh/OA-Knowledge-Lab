# WP-07 V0.3-R1｜Codex 自检

[Codex Plus / QueryRun 定向修订] [P01-04 / WP-07] [aa3167bd21e78e0ab7e8bbf39dac1d22437eb0d5]

起始分支 `docs/p01-04-implementation-spec`。从 GitHub 核对 V0.3 Blob `3f46b60a5f29a6b4caea51d7528f67c9a8b459c2`；WP-03 V0.3 Blob `f42f5145b060c39a04414992c9c740335014b8e8`；WP-02 V0.2 R1 Blob `bfa8df926049c0146d8f0604d67476902b39224f`；P01-02 V0.2.7 冻结技术补丁 Blob `adfdf96931238f8e0c4e924982dac55841eb90a4`。

| 检查 | 静态结果 | 依据 |
|---|---|---|
| API-08/17 标准幂等 | 通过 | WP-03 §2.5 L139–150 与候选 §6.2、§9：原 Header、作用域 UK、request_hash、同键异摘要/处理中/成功/失败分支。 |
| 预约与锁序 | 通过 | WP-03 §2.6 L152–200 与候选 §6.2.1：Record→Attempt→Guard，旧归属拒写，候选/模型 IO 不跨权威锁。 |
| 原子结果与结果指针 | 通过 | WP-02 表 49–53/55 与候选 §6.2.1–2：QueryRun 主键、候选与证据 FK、当前 Attempt/Outcome 复合约束，成功原子绑定不可变 result_ref；该引用由应用验证，无新增 FK。 |
| 跨进程及故障 | 通过 | 候选 §6.2.2–3：响应丢失读取成功指针，提交未知先取锁并读当前状态，恢复资格含租约、旧权威事务和预算；无安全证明直接终态。 |
| API-12 | 通过 | 候选 §6.3、§9：自身幂等作用域、executionRef 未批准即关闭、只处理既有合法记录。 |
| 差异与保护 | 通过 | 静态比较 §6.1、§6.4–6.5、依赖图/里程碑、附录矩阵原样；21 个 API 门禁仍齐，修订限 QueryRun 相关内容及版本/追踪。暂存只新增三份文档，V0.3 原件和冻结路径保持原样。 |

**Not Run**：数据库连接、DDL/DML、并发预约、死锁、进程崩溃、提交结果未知及丢响应恢复的真实测试、HTTP/构建、模型操作、评测及环境测试。以上静态结果等待 ChatGPT 最终独立复审，P02 未启动。

[V0.3-R1 候选](../tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R1.md) · [修订说明](WP-07_V0.3-R1_REVISION_REPORT.md)
