# P01-02｜决策追踪矩阵 V0.2.3 修订补丁

- 固定基线：864084296a6b790c28fdcdbe2835dc6c6e4104d6
- 仅更新追踪映射，不新增或改写 L-007 D-01～D-18、L-008。
- 状态：候选设计追踪；未实施、未冻结。

| 项目 | 主契约 | 逻辑模型 | API | 验收 |
|---|---|---|---|---|
| D-01/D-03 | 继承 V0.2 §6、§10 | ApprovedScenario/QueryRun | API-08/17 | W03/W12 |
| D-08/D-11 | §3、§5 | LogicalDocument guard、SourceTopicMapping、TopicGeneration | API-03/04/07/16 | W09 RACE-01/03/05/07/08 |
| D-09 | 继承 V0.2/V0.2.1 | EvidenceAnchor normalization version | API-09 | W01/W02 |
| D-16 | 本轮完整契约补丁 | 新增逻辑属性与实体 | API-03/04/07/08/09/10/12/16/17 | W03/W05/W08/W09/W12 |
| P1-05 | V0.2.2 §2；V0.2.3 §2 | BuildSourceSnapshot aggregate manifest | API-07/09/10 | W08/W09 RACE-06 |
| P1-06 | V0.2.2 §1/§3 | TopicGeneration/SearchIndexGeneration/PublicationEvent | API-07/16 | W09 RACE-01/02/04/07、W10 |
| P1-08 | V0.2.2 §4；V0.2.3 §4 | AmendmentScope claim chain | API-07/09/10 | W05/W08/W09 |
| P1-09 | §3 | LogicalDocument.source_mapping_version/hash、SourceTopicMapping | API-03/04/07/16 | W09 RACE-08 |
| P2-10 | §3.7、API §1 | PolicyGuard、PrincipalMappingGuard、LogicalDocument guard、完整实体关系 | 全部写 API | W09 RACE-01/03/07/08 |
| P2-11 | 继承 V0.2.2 §3 | WikiBuild immutable snapshot、TopicGeneration active pointer | API-07 | W09 RACE-02/04 |
| P2-12 | §5 | QueryInputReference、QueryRun replayability | API-08/12/13/17 | W12 |
| P2-13 | §7 | IdempotencyRecord 状态与审计 | API-03/07/16 | W09 RACE-01/03/05/07/08 |
| P2-14 | 继承 L-008、V0.2.2 §6 | creator/reviewer/publisher | API-15/16 | W08 |
| P2-15 | §6 | ExperimentConfigVersion.as_of | API-08/17 | W03 |
| P2-16 | §2 | BuildSourceSnapshot manifest/hash | API-07/09/10 | W08 |
| P2-17 | §4 | DocumentRelation/AmendmentScope chain | API-07/09/10 | W05 |
| P1-01 | 不变更 | 不变更 | 不变更 | W05 留 P01-03 |

说明：
- P1-05/P1-06/P1-08 的设计层基本关闭结论继承第四轮审查；仍须实施与测试验证。
- P1-09 与 P2-10/P2-13 仅表示 V0.2.3 提出候选修订，是否关闭由 03 第五轮固定 Commit 复审决定。
- W01–W12、RACE-01～08 均未执行。