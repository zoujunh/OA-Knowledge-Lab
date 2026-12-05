# P01｜负责人决策追踪矩阵 V0.2

- 状态：候选追踪表，待 03 独立审查
- 批准依据：L-007（D-01～D-18）
- 目的：将负责人决策映射到技术契约、逻辑模型/API 和 W01–W12 验收项。
- 本文件不产生新决策，不改变 L-007。

| 负责人决策 | 已批准要求摘要 | 主契约章节 | 数据模型 | API | 验收 | 状态 |
|---|---|---|---|---|---|---|
| D-01 | 仅 current 题进入主问答；historical-point/version-transition（DEV-Q14/Q19/Q20）转内部专项 | §6 | DocumentVersion、DatasetRelease、QueryRun | API-08/11/12 | W03/W12 | 已落实候选 |
| D-02 | Lab admin 仅管理，不自动读正文 | §5 | ExperimentPrincipal、AccessScope | 全部正文 API | W04 | 已落实候选 |
| D-03 | 同维度 OR；角色与部门 AND；服务端 principal；默认拒绝 | §5 | ExperimentPrincipal、AccessScope | API-08/09/10/14 | W04 | 已落实候选 |
| D-04 | HR-004/LC-001 冲突保留并正确拒答 | §6.4/6.5、§15 | DocumentRelation、EvidenceAnchor | API-08/09/10 | W05 | 已落实候选 |
| D-05 | DEV-Q15 必须补外出地点 | §6.5 | EvidenceAnchor、DatasetRelease | API-11/12 | W06 | 需 P01-03 修订 |
| D-06 | NT-003/NT-006 时效边界明确，manifest/正文/Gold 一致 | §6 | DocumentVersion | API-01/02/08 | W03 | 需 P01-03 修订 |
| D-07 | 严格保护正式 OA D-009 五态与审批边界 | §6.5 | DocumentVersion（语料事实） | 不修改正式 OA API | W03/W05（语义检查） | 保护性约束 |
| D-08 | 到期派生，不增加 expired 持久化状态 | §6 | DocumentVersion | API-08/09 | W03 | 已落实候选 |
| D-09 | Raw/Canonical 双保存、双 SHA；Git OID 分开；code point 坐标 | §7 | DocumentVersion、SectionVersion、EvidenceAnchor | API-01/02/09 | W01/W02 | 已落实候选 |
| D-10 | Evidence Set 组内 AND、组间 OR、断言间 AND | §8 | EvidenceAnchor；Gold 逻辑为数据集对象 | API-08/12 | W07 | 已落实候选 |
| D-11 | MySQL 权威元数据 + generation 门禁；fail closed；无缓存 | §9/15 | TopicGeneration、WikiBuild、SearchIndexGeneration | API-03/04/05/07/08/09 | W08/W09 | 已落实候选 |
| D-12 | C/D 总 K=5、相同模型/权限/预算等控制变量 | §10 | ExperimentRun、RetrievalCandidate | API-08/11/12 | W10 | 已落实候选 |
| D-13 | Qwen3-Embedding-0.6B 优先可行性候选，非最终选型；安装需另批 | §4/§11 | ModelArtifact、EmbeddingRecord | API-08/11 | W10/W12 | 候选选择待实测 |
| D-14 | 先检索实验；生成/付费 API 另行审批 | §13 | ModelArtifact、ExperimentRun | API-10 | W11 | 未获生成执行授权 |
| D-15 | 正式测试集与 Gold 独立隔离，不进共享仓库 | §1.1/§14 | ExperimentRun（不存 Gold） | API-11/12/13 | W12 | 保管位置待负责人指定 |
| D-16 | 补齐逻辑模型、API、W01–W12、失败/并发/幂等/审计 | 全文及配套文件 | 全部实体 | API-01～14 | W01～W12 | 文档已形成候选 |
| D-17 | Maven Wrapper/依赖精确版本/SBOM/可复现构建 | §4/§17 | ModelArtifact、ExperimentRun 记录环境 | 不适用 | W12（构建证据扩展） | 精确版本待核验 |
| D-18 | RAGFlow/Qdrant/ANN/缓存/复杂 Agent 等暂缓 | §1.2/§4 | 不引入相应实体 | 不定义相关 API | 不纳入首轮 W01–W12 | 已落实候选 |

## 1. F 项数据缺陷追踪

| 缺陷 | 已批准处理 | 契约/模型映射 | 验收 | 当前状态 |
|---|---|---|---|---|
| F01 | 保留病假规则冲突，不推断替代 | §6.4/6.5；DocumentRelation | W05 | 契约原则已落实；语料待 V0.3 |
| F02 | 保留事假提前期冲突，不推断替代 | §6.4/6.5；DocumentRelation | W05 | 契约原则已落实；语料待 V0.3 |
| F03 | 遵守 D-009：≤3 天主管终审，>3 天主管初审+HR 复核；五态 | §6.5 | W03/W05 | 保护约束已落实；Gold/语料待复核 |
| F04 | 跨文档题需真实多来源必需事实，不得单文档可完整回答 | §8/§14 | W07 | 待 P01-03 语料题集修订 |
| F05 | DEV-Q15 加地点事实和证据 | §6.5 | W06 | 契约要求已落实；V0.3 待修订 |
| F06 | 明确失效/生效边界与时点 | §6.3/6.5 | W03 | 契约要求已落实；V0.3 待修订 |

## 2. 未关闭项与阶段边界

1. V0.2 数据集仍为 Candidate；F01–F06 的实际数据修订由后续获授权的 P01-03 执行。
2. Qwen 模型、Embedding 参数、Lucene/Analyzer 精确版本及 Maven/前端依赖版本均未通过实测。
3. 正式测试集/Gold 保管位置与角色尚待负责人指定；正式题目不进入共享仓库。
4. 生成模型/API 未获批准，W11 暂不执行。
5. MySQL 物理 Schema、DDL、事务和锁策略留给 P01-04 规格；当前没有数据库操作授权。
6. P02 仍未授权；正式 OA 工程与数据库不在本 Lab 工作范围。

**追踪状态不能替代审查或验收。V0.2 仍为候选文件，待 03 独立审查及负责人后续批准。**
