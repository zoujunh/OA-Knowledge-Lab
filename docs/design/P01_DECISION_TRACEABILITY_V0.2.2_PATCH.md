# P01-02｜决策追踪矩阵 V0.2.2 补丁
仅更新映射，不新增或改写 L-007 的 D-01～D-18。

| 项目 | 主契约 | 模型 | API | 验收 |
|---|---|---|---|---|
| D-01/D-03 | §2、§6 | ApprovedScenario/QueryRun | API-08/17 | W03/W12 |
| D-08/D-11 | §2–4 | TopicGeneration/BuildSourceSnapshot/AmendmentScope | API-07/08/09/10/16 | W08/W09/W10 |
| D-09 | 继承 V0.2/V0.2.1 | EvidenceAnchor normalization version | API-09 | W01/W02 |
| D-16 | 本轮补丁 | 新增逻辑实体 | API-07/09/10/15/16/17 | W08/W09/W10/W12 |
| P1-05 | §2 | BuildSourceSnapshot | API-09/10 | W09 RACE-03/05/06 |
| P1-06 | §3 | TopicGeneration/SearchIndexGeneration/PublicationEvent | API-07/16 | W09 RACE-01/02/04/07、W10 |
| P1-08 | §4 | AmendmentScope/WikiContribution | API-08/09/10 | W05/W09 |
| P2-09 | §5 | IdempotencyRecord | API-16 | W08/W09 |
| P2-10 | §5 | 全局锁序 | 写 API | W09 |
| P2-11 | §3 | WikiBuild immutable snapshot | API-07 | W09 |
| P2-12/16 | §5 | QueryRun/ApprovedScenario/ExperimentConfigVersion | API-08/17/11–13 | W12 |
| P2-13 | §5 | 测试屏障/审计断言 | API-03/07/09/16 | W09 |
| P2-14 | §6 | creator/reviewer/publisher | API-15/16 | W08 |
| P2-15 | §6 | ExperimentConfigVersion.as_of | API-08/17 | W03 |
| P1-01 | 不变更 | 不变更 | 不变更 | W05 留 P01-03 |

W01–W12/RACE-01～07 均未执行；此表仅为设计追踪。
