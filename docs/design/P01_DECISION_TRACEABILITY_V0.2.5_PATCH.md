# P01-02｜决策追踪矩阵 V0.2.5 修订补丁

- 修订基线：V0.2.4 Candidate，固定父提交 84adc7f313de3799844decdc5ed060df309b0a8b。
- 状态：候选追踪补丁；不新增或改写负责人批准的 L-007 D-01～D-18、L-008。
- 与 V0.2～V0.2.4 追踪文件累积阅读。

| 项目 | 主契约 V0.2.5 | 逻辑模型 V0.2.5 | API V0.2.5 | 验收 V0.2.5 |
|---|---|---|---|---|
| P1-09 / R06-P1-01 | §1 PrincipalMappingDependency 全生命周期保护 | §1 权威反向关系与快照一致性 | §2 所有依赖写路径共享保护 | W09 RACE-10A/B/C/D |
| P2-10 / R06-P2-01 | §2 Attempt 生命周期、租约接管、唯一审计 | §2 IdempotencyAttempt | §1 幂等事务语义 | W09 RACE-01/07/11 |
| P2-10 / R06-P2-02 | §2.5 三元锁排序键和固定 entity_type_rank | §2 Attempt 锁层 | 继承统一锁序 | W09 RACE-11 及全局锁序死锁负向场景 |
| P2-16 / R06-P2-03 | §3 Manifest 字段变更映射表 | §3 版本/hash 投影规则 | API-19/20/21 版本更新 | W08 全数组字段/成员变更 |
| P2-17 / R06-P2-04 | §4 生命周期约束 | §4 inventory creator 与审计身份 | API-18～API-21 | W05-API18～21 |
| P2-13 / R06-P2-05 | §5 测试范围 | §1 依赖关系实体 | API-18～21 的独立事务/审计 | W09 RACE-10C/D/11 |
| P2-09 | 继承 V0.2.4 §8 | 继承 V0.2.4 | 继承 API-16 | W09-API16 |
| P2-12 | 继承 V0.2.4 §4 | 继承 QueryInputReference | 继承 API-12/API-13 | W12 |
| P2-15 | 继承 V0.2.4 §5 | 继承 as_of | 继承 API-17 | W03 |
| P1-05/P1-06/P1-08 | 继承既有关闭设计 | 继承既有实体 | 继承 API-07/09/10 | W08/W09 回归 |

## 追踪说明

1. R06-P1-01 的修订不仅覆盖 PrincipalMappingGuard 的读取/修改，还覆盖依赖注册、注销和跨域迁移；权威反向关系、LogicalDocument 快照与版本/hash 同事务维护。
2. R06-P2-01 通过 IdempotencyAttempt 保存每次执行尝试的独立终态；失败控制事务与租约接管事务按 Record→Attempt 串行化，并使用每 attempt 唯一 outcome AuditEvent。
3. R06-P2-02 统一使用 (lock_layer_rank, entity_type_rank, stable_id_utf8_bytes)，不同实体类型不再仅按裸 ID 排序。
4. R06-P2-03 将 SourceMappingManifest 每个数组的权威变更、版本递增和 Guard 要求建立字段级对应；W08 对每类数组进行独立断言。
5. R06-P2-04 由 API-18～API-21 补齐 Inventory、Attestation、AmendmentScope、ScopeReviewEvent 的最小生命周期。
6. W01–W12、RACE-01～11 仍是候选验收设计，全部 Not Run；本追踪矩阵不代表实现或测试通过。
7. L-007 D-01～D-18、L-008 与正式 OA 约束均不因本补丁改变。
