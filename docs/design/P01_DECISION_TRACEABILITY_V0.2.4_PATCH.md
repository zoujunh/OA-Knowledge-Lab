# P01-02｜决策追踪矩阵 V0.2.4 修订补丁

- 修订基线：`c1da680df2dcc1ef4fd5b7aee6122b2744aefb9b`
- 状态：候选追踪补丁；仅更新映射，不新增或改写负责人批准的 L-007 D-01～D-18、L-008。
- 与 V0.2、V0.2.2、V0.2.3 追踪文件合并阅读。

| 项目 | 主契约 | 逻辑模型 | API | 验收 |
|---|---|---|---|---|
| D-01/D-03 | 继承 V0.2 §6、V0.2.3 §6 | ApprovedScenario / QueryRun | API-08/API-17 | W03/W12 |
| D-02/D-03 | V0.2 §5、V0.2.4 §1 | AccessScope / ExperimentPrincipal / PolicyGuard | 全部正文访问 API | W09 RACE-03/RACE-09 |
| D-08/D-11 | V0.2 §6、V0.2.3 §3、V0.2.4 §1/§3 | LogicalDocument / SourceTopicMapping / TopicGeneration | API-03/04/07/16 | W09 RACE-01/03/04/07/08/09 |
| D-09 | 继承 V0.2/V0.2.1；V0.2.3 hash 语义 | EvidenceAnchor normalization version | API-09/API-10 | W01/W02/W08 |
| D-15 | V0.2.4 §4；Gold/受限输入隔离边界 | QueryInputReference / QueryRun | API-12/API-13 | W12 |
| D-16 | V0.2.4 全部候选补丁 | 本轮新增/明确逻辑实体 | API-03/04/07/08/09/10/12/13/16/17 | W03/W05/W08/W09/W12 |
| P1-05 | V0.2.3 §2、V0.2.4 §3 | BuildSourceSnapshot / Entry | API-07/09/10 | W08 |
| P1-06 | 继承 V0.2.2 §3 | TopicGeneration / SearchIndexGeneration / PublicationEvent | API-07/API-16 | W09 RACE-01/02/04/07、W10 |
| P1-08 | V0.2.3 §4、V0.2.4 §6 | ClaimInventory / ClaimInventoryAttestation / AmendmentScope / ScopeReviewEvent | API-07/09/10 | W05/W08/W09 |
| P1-09 | V0.2.4 §1/§3 | PolicyGuard / PrincipalMappingGuard / AccessScopeBinding / LogicalDocument.source_mapping_version/hash | API-01/02/03/04/07/16 及全部关联写路径 | W09 RACE-08/RACE-09/RACE-10 |
| P2-09 | V0.2.4 §8 | TopicGeneration.topic_key | API-16 | W09-API16、RACE-01/07/08/09/10 |
| P2-10 | V0.2.4 §2 | IdempotencyRecord / PolicyGuard / PrincipalMappingGuard | 全部写 API | W09 RACE-01/02/03/04/07/08/09/10 |
| P2-11 | 继承 V0.2.2/V0.2.3 | WikiBuild immutable snapshot | API-07 | W08/W09 RACE-02/04 |
| P2-12 | V0.2.4 §4 | QueryInputReference / QueryRun | API-12/API-13/API-17 | W03/W12 |
| P2-13 | V0.2.4 §7 | IdempotencyRecord 状态与事件 | API-03/04/07/16 | W09 RACE-01/02/03/04/07/08/09/10（RACE-05 为查询审计线性化专项） |
| P2-14 | 继承 L-008、V0.2.2 §6 | creator/reviewer/publisher | API-15/API-16 | W05/W08 |
| P2-15 | V0.2.4 §5 | ExperimentConfigVersion.as_of | API-08/API-17 | W03 |
| P2-16 | V0.2.4 §3 | BuildSourceSnapshot manifest/hash | API-07/09/10 | W08 |
| P2-17 | V0.2.4 §6 | ClaimInventory / ClaimInventoryAttestation / AmendmentScope / ScopeReviewEvent | API-07/09/10 | W05/W08/W09 |
| P1-01 | 不变更；留 P01-03 | 不变更 | 不变更 | W05 留 P01-03 |

## 追踪说明

1. D-15 正式测试集/Gold 隔离不仅由“不写入仓库”表达，还必须追踪到 QueryInputReference 的外部 opaque reference、API-12/API-13 的授权边界及 W12 的输入复现与访问断言。
2. P1-09 需同时追踪来源 LogicalDocument guard 与共享 AccessScope/PolicyGuard；RACE-08 验证来源映射与撤回，RACE-09 验证权限关联与策略定义变更。
3. P2-10 需覆盖业务事务开始时先锁 IdempotencyRecord、后锁所有 Guard；成功更新复用已持有锁，回滚后独立控制事务更新失败状态。
4. P2-16 追踪 SourceMappingManifest → source_mapping_hash → BuildSourceSnapshot aggregate hash 的单向依赖，并由 W08 Golden Vector 验证。
5. P2-17 追踪两侧 ClaimInventory 完整性、逐 claim disposition 和 reviewer attestation；scope hash 不得单独被当作语义完整性证明。
6. W01–W12、RACE-01～10 均未执行；本矩阵只表示候选设计追踪。
