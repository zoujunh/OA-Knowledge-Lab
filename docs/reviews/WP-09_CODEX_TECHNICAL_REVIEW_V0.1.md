# WP-09 V0.1 第一轮独立技术审查

[Codex Plus/独立技术审查] [P01-04 / WP-09] [d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07]

## 1. 固定对象与结论

**REVISE REQUIRED**。共 **16 项**，其中 **3 BLOCKER、8 P1、4 P2、1 P3**。V0.1 可以作为隔离需求草案。正式评测的对象分类、历史检索与评分边界、以及模型和评分服务的隔离均有实施阻断。以下结论来自规格与 Git 对象核验。

- 仓库 `zoujunh/OA-Knowledge-Lab`，分支 `docs/p01-04-implementation-spec`。实际远端审查时 HEAD 为 `d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07`。已从固定提交读回主规格与配套文件。[WP-09 V0.1 主规格](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.1.md)
- 主规格 Blob `e22e6d11d36d1acacebd88bf65448ceb26e1b6f5`；配套未决表 Blob `e8e5105cb75bac50e408433ebab25f3552d8185a`、交付报告 Blob `ba5869debcb20932db899016dbc3e1979f477c22`、项目状态 Blob `6645a8c696f103ff007860a6bf585929bd0a0ef9`。[未决决策与风险](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/reviews/WP-09_OPEN_DECISIONS_AND_RISKS_V0.1.md) · [V0.1 交付](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/deliveries/WP-09_V0.1_DELIVERY.md) · [项目状态](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/PROJECT_STATUS.md)
- P01-02 固定冻结提交 `0bc14643f50d946971715ecdc9349a59d7d65605`，七份 Blob 全部与任务书一致。P01-03 负责人接受提交 `8120745c11c132034f3c2075398b558f92d0aac0`。本次对后者只读指定文档及历史开发答案对象的树元数据，未打开答案文件。

### 1.1 已核验基线

| GitHub 文件 | Blob SHA |
|---|---|
| [AGENTS.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/AGENTS.md) | `b84f9914ebf43cd52b3e622865a98f5a8885e985` |
| [docs/AI_GITHUB_COLLABORATION_PROTOCOL.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/AI_GITHUB_COLLABORATION_PROTOCOL.md) | `4eedd719d710203407fffb06094cf177bbef2c2d` |
| [docs/PROJECT_STATUS.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/PROJECT_STATUS.md) | `6645a8c696f103ff007860a6bf585929bd0a0ef9` |
| [docs/DECISIONS.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/DECISIONS.md) | `55409374e41092f163223aa2db270a41c5a6a672` |
| [docs/tasks/P01-04_IMPLEMENTATION_SPEC.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/tasks/P01-04_IMPLEMENTATION_SPEC.md) | `e763ca24585c06482a571f45ba35d35c90913a4f` |
| [docs/design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md) | `bfa8df926049c0146d8f0604d67476902b39224f` |
| [docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md) | `f42f5145b060c39a04414992c9c740335014b8e8` |
| [docs/design/P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.2-R1.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.2-R1.md) | `bbafcf5e64c6c45d4ece727654c5b4642edc8db5` |
| [docs/design/P01_MODEL_RUNTIME_JCS_SPEC_V0.2.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_MODEL_RUNTIME_JCS_SPEC_V0.2.md) | `73684ebb3f42ad41f61a7e831f8c85b3cbfedfaa` |
| [docs/design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.4.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.4.md) | `3a050117f79326ad4d261147c3bd8176ca152125` |
| [docs/tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md) | `d54794c97ce5a046177bc6f4935b43ba41e987b1` |
| [docs/acceptance/P01_IMPLEMENTATION_TEST_MATRIX_V0.2.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/acceptance/P01_IMPLEMENTATION_TEST_MATRIX_V0.2.md) | `9b32ef5c3ab412569bd2ff558aa3a74099b9f0fd` |
| [docs/research/OA_AI_R08_MVP_ARCHITECTURE_PROPOSAL.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/research/OA_AI_R08_MVP_ARCHITECTURE_PROPOSAL.md) | `cf2f23b1c29a47013349811af7bc9395530d122a` |

| P01-02 七份冻结文件 | Blob SHA |
|---|---|
| [docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md) | `adfdf96931238f8e0c4e924982dac55841eb90a4` |
| [docs/design/P01_LOGICAL_DATA_MODEL_V0.2.7_PATCH.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/design/P01_LOGICAL_DATA_MODEL_V0.2.7_PATCH.md) | `02c42fc7a763d7c47b33d381ce0c52ec7aca252f` |
| [docs/contracts/P01_MINIMAL_API_CONTRACT_V0.2.7_PATCH.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/contracts/P01_MINIMAL_API_CONTRACT_V0.2.7_PATCH.md) | `8481b36c53f5fc12aca29c0e8535796a7fdfad7d` |
| [docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.7_PATCH.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.7_PATCH.md) | `827d135df004b832bd503916d75a86e6e86cb574` |
| [docs/design/P01_DECISION_TRACEABILITY_V0.2.7_PATCH.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/design/P01_DECISION_TRACEABILITY_V0.2.7_PATCH.md) | `932fce6933929e4eb726ccac0f27abb194b44b44` |
| [docs/reviews/P01_02_V0.2.7_REMEDIATION_BACKLOG.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/reviews/P01_02_V0.2.7_REMEDIATION_BACKLOG.md) | `222f85249747259352f6483a714c9ff0a0964275` |
| [docs/deliveries/P01_02_V0.2.7_CANDIDATE_DELIVERY.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/deliveries/P01_02_V0.2.7_CANDIDATE_DELIVERY.md) | `a4821a1b607e1308be8a5ac3311e8f23d7f720d5` |

另外按 V0.2→V0.2.6 版本顺序获取 28 份技术、逻辑、API 及 W 矩阵累积文件。与本次问题直接相关的继承规则为 V0.2.3 P2-12 的不透明输入复现引用、V0.2.4 的 exact-utf8-v1 与 W12，以及 V0.2.7 的权限权威和最终复核。[累计技术契约 V0.2.3](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.3_PATCH.md) · [V0.2.7 §0](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md#L10-L21)

| P01-03 文档（固定提交） | Blob SHA |
|---|---|
| [datasets/OA-KB-Eval-V0.3/README.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/8120745c11c132034f3c2075398b558f92d0aac0/datasets/OA-KB-Eval-V0.3/README.md) | `21db10f0025b31e4c72d1404f173b61972ccad33` |
| [datasets/OA-KB-Eval-V0.3/metadata/ACCESS_SCOPE_MATRIX.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/8120745c11c132034f3c2075398b558f92d0aac0/datasets/OA-KB-Eval-V0.3/metadata/ACCESS_SCOPE_MATRIX.md) | `23039268a42100a3f1f374f7a5f2272e7fac02d9` |
| [datasets/OA-KB-Eval-V0.3/reports/DATASET_DESIGN.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/8120745c11c132034f3c2075398b558f92d0aac0/datasets/OA-KB-Eval-V0.3/reports/DATASET_DESIGN.md) | `d8df1985c6a7ddb918be921ff321adf8f416bd0e` |
| [datasets/OA-KB-Eval-V0.3/reports/DEV_SET_COVERAGE.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/8120745c11c132034f3c2075398b558f92d0aac0/datasets/OA-KB-Eval-V0.3/reports/DEV_SET_COVERAGE.md) | `ef411c0c69891af5dc06228cc7b98abc38e8f0ea` |
| [datasets/OA-KB-Eval-V0.3/reports/DATASET_VALIDATION_REPORT.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/8120745c11c132034f3c2075398b558f92d0aac0/datasets/OA-KB-Eval-V0.3/reports/DATASET_VALIDATION_REPORT.md) | `c2b8f14833833dda912b2e6c5f60de45aafbae0b` |
| [datasets/OA-KB-Eval-V0.3/reports/V0_3_REVISION_NOTES.md](https://github.com/zoujunh/OA-Knowledge-Lab/blob/8120745c11c132034f3c2075398b558f92d0aac0/datasets/OA-KB-Eval-V0.3/reports/V0_3_REVISION_NOTES.md) | `a9191788c6ce64d4f322c24ea2a09df198eae5a1` |

## 2. 实际可保留的设计与事实

- 三类数据单独命名，正式题、Gold、参考答案、模型输出和评分记录用途明确；方案 A/B 均标为候选。私有 GitHub 未被当成独立保管措施。恢复默认 quarantine；拒答和系统故障分别计量。[§§3–4](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.1.md#L63-L137) · [§9.3](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.1.md#L359-L366)
- 固定资料确认 40 份模拟文档（含版本实例）及 20 道开发题，未生成正式题和正式答案。覆盖报告的 24 份文档是后续命题候选。60 题、四组 240 个候选回答单元尚待批准，Gold 项与人评记录各自计数。历史 `gold/dev.jsonl` 是开发参考答案，树元数据 Blob `ee4e1edc9dcdc813c6287cd142f5ad0035b87620`。本人未复跑数据集验证，也未读取该 Blob 的内容。[开发输入说明](https://github.com/zoujunh/OA-Knowledge-Lab/blob/8120745c11c132034f3c2075398b558f92d0aac0/datasets/OA-KB-Eval-V0.3/README.md#L10-L42) · [预留文档口径](https://github.com/zoujunh/OA-Knowledge-Lab/blob/8120745c11c132034f3c2075398b558f92d0aac0/datasets/OA-KB-Eval-V0.3/reports/DEV_SET_COVERAGE.md#L60-L63) · [R08 候选规模与统计](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/research/OA_AI_R08_MVP_ARCHITECTURE_PROPOSAL.md#L36)
- 题目与答案作者、独立审核、二评与裁决有原则分离；版本禁止原位覆盖。配套状态保留 P2-12/G0-12 待决。条款在后续仍需闭合授权和取证细节。[§§5–6](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.1.md#L139-L230) · [当前门禁](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/reviews/WP-09_OPEN_DECISIONS_AND_RISKS_V0.1.md#L38-L48)

## 3. 分级问题

### WP09-B01｜三域数据流同时过宽和自相矛盾

- **等级及位置** BLOCKER。[主规格 §§3.1、4.2–4.3、7.1，L69–71、109–128、236–245](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.1.md#L69)。
- **问题与影响** §3.1 将开发语料、开发问题、开发参考答案统列为可 Wiki 构建，§4.3 又按 DEV 域整体放行，与 R08 的构建输入限定冲突。§4.3 允许测试题供给评测，但 §7.1 禁止测试题存在于检索或模型上下文，未划出正式评测的逐题、瞬时查询输入例外，按字面无法完成四组对照。只有标签、禁止流向和 fail-closed 宣言，缺少由可信发布方绑定并由入口执行的对象类别、用途、目的地策略。Wiki Raw/Build、文档分块、持久索引、Embedding、调参、评测查询；标签错配或工作目录/缓存共用可污染索引。
- **最小修订** 制定对象类别×用途×入口×执行身份的允许表。Wiki/文档索引仅允许已批准语料及 Schema，拒绝 DEV 问答、全部锁定题/Gold 和不可信分类。锁定题若获批仅在独立执行窗口按单题作为查询输入，区分 query embedding 与文档建索引；受控瞬时使用不得回流到调参、普通 Prompt、缓存或 trace。生成仍受 API-10 与外部调用门禁，Gold 不进任何模型。接入口验证来源、冻结版本、任务和服务身份，失败无持久写入；运维层隔离共享挂载、缓存和凭据。
- **负责人决策** 需要裁定正式查询/生成的数据传输范围；允许表本身可先修订。
- **P02 影响** 阻断混合/受限入口和正式评测；普通 DEV 能力仍按各自门禁。
- **依据** [R08 实验设计](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/research/OA_AI_R08_MVP_ARCHITECTURE_PROPOSAL.md#L36) · [协作协议 §8](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/AI_GITHUB_COLLABORATION_PROTOCOL.md#L90-L95) · [WP-08 §7.1](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/acceptance/P01_IMPLEMENTATION_TEST_MATRIX_V0.2.md#L1069-L1075)

### WP09-B02｜历史检索与正式评分缺少物理/授权衔接

- **等级及位置** BLOCKER。[主规格 §§3.2、6.4、7、8.4、13、14/16，L73–85、224–229、236–270、317–321、452–487](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.1.md#L73)。
- **问题与影响** API-17 输入是不可变的查询引用，输出是历史候选与 QueryRun ID。其 Run/config/Principal/Release 与历史时点规则无法充当评分任务或对应 Gold 的授权。WP-09 以该分支作为方案 A 推荐理由，同时写入 evaluation_run_id、按 run/task 读 Gold、评分与裁决，但未区分 ExperimentRun、QueryRun、受限任务和评分记录的权威存储及不可混用的 ID。现有表没有可直接承载这些制品的完整主外键及授权关系。误把不透明输入引用或 Run ID 当成 Gold 授权，跨任务读答案，或者被迫新增未批准的请求字段、表、路由和错误码。
- **最小修订** 先在 V0.2 列字段/对象归属。冻结 API-17 只处理批准历史检索；受限 InputReference 只指题目输入，resolve 不得返回 Gold，从未把物理字段改成 Gold 入口。外部正式评测、输出、评分与裁决可作为独立受控候选规格，明确任务→冻结题目版本→配对 Gold 版本→响应→评分的授权绑定和制品权威。必要的 API/DDL 变更单独版本化提交；未批准前不启用。分别验证未审批拒绝、历史开发域获批分支、以及未来独立评分的替换引用拒绝。
- **负责人决策** 需要决定独立作业方式/权威存储、评分能力的授权和契约变更范围。
- **P02 影响** 阻断 API-17 Vault 分支与正式评分；不扩大 G0-12 为所有 DEV 的统一门槛。
- **依据** [WP-03 API-17](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md#L559-L575) · [WP-02 表 45–49](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md#L506-L543) · [WP-07 G0 门禁](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md#L80-L94) · [WP-07 §10](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md#L645-L677)

### WP09-B03｜模型与评测执行的身份隔离没有可执行边界

- **等级及位置** BLOCKER。[主规格 §§4.3、5、6.4、7.1，L124–137、143–164、224–229、236–247](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.1.md#L124)。
- **问题与影响** 文档要求不交付 Vault 凭据，并声明 Gold 仅开放给评分组件，但评测域统一包含执行和评分，未规定模型进程、题目 broker、评分器和存储身份的不能继承关系。§6.4 的按 run/task 获取也未衔接 §4.4 的单对象授权。共享进程或可继承同一账号、挂载、IPC、服务凭据时，角色表和网络白名单无法证明模型不能读取。模型、运行人员或普通服务可经共享身份、工作目录和依赖绕过最小访问，Gold 可能进入执行或证据副本。
- **最小修订** 在方案决策前先画到进程/服务主体的边界。Operator 只排程，题目代理只取授权测试输入，模型仅收当前最小 payload，无评分/存储/KMS 能力；评分服务经可信任务、版本、单项输出与当前策略绑定获取最小 Gold。逐通道列独立主体、网络/文件/凭据边界、默认拒绝与责任方；禁止 API-17 或回读为通用取数。为同宿主与独立宿主分别定义需证明的隔离条件。
- **负责人决策** 需要批准执行拓扑和独立服务身份，尤其是同宿主的信任边界。
- **P02 影响** 阻断正式任务启动与 P2-12 解除。
- **依据** [WP-06 域隔离及候选目录](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.4.md#L120-L164) · [WP-05 实际模型输入证据边界](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_MODEL_RUNTIME_JCS_SPEC_V0.2.md#L172-L196) · [WP-04 评测主体候选](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.2-R1.md#L544-L554)

### WP09-P1-01｜历史 dev.jsonl 缺少机器可执行的相容规则

- **等级及位置** P1。[主规格 §§2.2、3.2、14/01，L50–54、73–85、470–473](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.1.md#L50)。
- **问题与影响** 说明不按目录识别用途，但没有定义固定提交下哪种精确对象身份允许进入 DEV scorer，标签/manifest 何者权威，以及 LFS/镜像/改名/混合包时谁拒绝。P01-03 Manifest 是语料元数据，其字段不能被默认为正式 Gold 分类证据。路径扫描误拦历史开发参考答案，或用 DEV 路径及自报标签放行受限制品；开发参考答案进入建库。
- **最小修订** 固定唯一 legacy 映射（受签发版本、精确路径、可信摘要、开发参考答案制品类型），加载后按白名单只进入开发评分端。未知/目录外/摘要不符/冲突标签/链接逃逸一律拒绝，开发与正式清单不可互换。候选新增外部发布清单或版本化改名并给双读/退役计划，保持旧对象不变。
- **负责人决策** 兼容控制可设计；发布身份和未来改名/新清单需负责人批准。
- **P02 影响** 阻断依赖该分类的导入/评分路径，普通未涉及路径按原门禁。
- **依据** [README 对目录的定义](https://github.com/zoujunh/OA-Knowledge-Lab/blob/8120745c11c132034f3c2075398b558f92d0aac0/datasets/OA-KB-Eval-V0.3/README.md#L18-L42) · [数据集设计 §6–8](https://github.com/zoujunh/OA-Knowledge-Lab/blob/8120745c11c132034f3c2075398b558f92d0aac0/datasets/OA-KB-Eval-V0.3/reports/DATASET_DESIGN.md#L61-L78) · [R1-03 Manifest 兼容记录](https://github.com/zoujunh/OA-Knowledge-Lab/blob/8120745c11c132034f3c2075398b558f92d0aac0/datasets/OA-KB-Eval-V0.3/reports/V0_3_REVISION_NOTES.md#L12-L15)

### WP09-P1-02｜候选角色表缺少冲突执行与实际授权模型

- **等级及位置** P1。[主规格 §§4.4、5–5.1、15，L130–164、491–502](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.1.md#L130)。
- **问题与影响** 未逐项映射 WP-04 D05、会话 Principal、操作 capability、资源范围及 per-task 批准。「人员不足」的例外没有不可豁免清单，保管人同时管策略/备份且可获工单明文，策略管理员可能自授任务。Gold 角色也未说明如何隔绝普通 admin/角色聚合。同人别名、角色叠加、代理服务、紧急票据或过期审批可绕过审题/读取/解密。
- **最小修订** 给出角色→操作→资源→任务/版本→审批的矩阵。把用户角色与服务身份分开，双人审批按真实独立身份、任务/动作/对象/版本与有效期判定，在被执行的操作处校验一次性授权，禁止自审、自授和单人控制双侧；写明哪些约束不可例外。WP-04 权威链下不另设可变 CapabilityGrant；外部 Vault 的任务授权不得反向授予 Lab 的内容能力。
- **负责人决策** 需要具体责任人、角色互斥和可批准例外范围；D05 待决。
- **P02 影响** 阻断相应评测和 Vault 权限，普通角色不能自动扩权。
- **依据** [冻结技术契约 §6.6](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md#L359-L369) · [WP-04 D05](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.2-R1.md#L544-L554) · [L-013](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/DECISIONS.md#L161-L178)

### WP09-P1-03｜撤销时点、已有流与缓存无判定标准

- **等级及位置** P1。[主规格 §§4.4、6.4、7.1、12，L130–137、224–230、236–247、439–450](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.1.md#L130)。
- **问题与影响** 只要求「立即影响后续读取」，未给权威撤销点、排队中/已解密/已出流的范围，也未定义 broker/worker 超时、旧凭据离线验证、缓存失效和失败审计的因果证据。恢复或重试可能复用旧资格。被撤销任务继续解密或导出；撤销后误以为已披露明文可被收回。
- **最小修订** 分别定义准入、单次解引用、首个可见字节/交付、导出和重试的权威门禁；策略/撤销状态不可证明则关闭。规定 in-flight 中止与缓存/临时文件隔离、过期凭据的残余范围，承认已披露明文只能事后处置。API-17 按原 Guard/最终复核和 Record/Attempt 协议，不跨外部 IO 长持业务锁。
- **负责人决策** 需要批准最大暴露窗口与现场处置责任。
- **P02 影响** 阻断对应受限任务、重放及撤销验证。
- **依据** [WP-03 最终复核的 API-17](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md#L567-L575) · [WP-07 QueryRun 分阶段事务](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md#L290-L318) · [WP-08 QueryRun 验收](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/acceptance/P01_IMPLEMENTATION_TEST_MATRIX_V0.2.md#L755-L773)

### WP09-P1-04｜方案 A 密钥用途、管理与恢复权限未闭环

- **等级及位置** P1。[主规格 §§8.1、8.4、9.1–9.3，L274–288、317–329、335–366](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.1.md#L274)。
- **问题与影响** 仅提 DEK/KEK、轮换和短期凭据，未定义谁可变更策略、绑定哪个任务和对象版本、何时重包封或重加密以及历史恢复可依赖哪些密钥状态。审批只覆盖备份恢复/紧急访问的原则，缺少强制的独立审批和撤销证据。网络白名单不能单独阻止同宿主用户/服务读取。管理员可以改变授权后间接解密；轮换、吊销或不可用后恢复失败；故障时被误允许使用普通副本。
- **最小修订** 比较 Windows Lab 与独立受控宿主可支持的身份、DNS/TLS、服务身份及 egress 边界；平面分离为受限对象密文、受控登记、密钥与独立审计。定义对象版本/数据域与密钥上下文绑定，按对象记录密钥版本及轮换过程，区分常规轮换、疑似泄漏、密钥丢失和历史隔离恢复。故障拒绝，延后任务，无明文/DEV 回退。为审批、变更者和解密者定义双人/独立验证。
- **负责人决策** 需要选择 A/B、管理责任、密钥恢复、外部服务、预算和留存。
- **P02 影响** 阻断方案 A 投运、恢复能力与 P2-12 解除。
- **依据** [WP-06 证据与 Gold 权限分离](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.4.md#L632-L657) · [WP-07 P02-D12/D18](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md#L654-L662)

### WP09-P1-05｜方案 B 挂载和恢复边界不够

- **等级及位置** P1。[主规格 §§8.2–8.4、9.3，L290–331、359–366](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.1.md#L290)。
- **问题与影响** 离线和加密主要保护未挂载介质。挂载后谁读取、是否可被备份/索引/同步/其他进程看到、评分域如何单向接收以及崩溃/断电如何清残留均无具体要求。把 B 用作 A 的应急备份可能演化为身份和审计门禁的旁路。本地管理员、挂载服务、临时副本或脱机备份成为第二个明文源。
- **最小修订** B 以独立运维规格评估，定义隔离主机与工作会话、只读挂载边界、审批/卸载、暂存和损坏恢复；导出仅白名单，恢复默认 quarantine，审批和受限读取复核全部完成才移出。发生未知挂载/残留/备份状态应关闭任务并保全证据；B 不作为自动故障回退。
- **负责人决策** 需要批准离线拓扑、介质责任、保留、恢复与例外。
- **P02 影响** 阻断 B 或任何以 B 作备份的正式运行。
- **依据** [WP-06 Gold 与备份约束](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.4.md#L632-L657) · [WP-06 封存故障验收](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.4.md#L882-L897)

### WP09-P1-06｜冻结清单没有完整性根和多任务状态语义

- **等级及位置** P1。[主规格 §§6.2–6.3、11、12，L182–222、416–450](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.1.md#L182)。
- **问题与影响** 分别列 SHA-256，但未指定清单权威、受信审批如何绑定同一冻结根、原始字节与规范化对象范围、题目/Gold/Rubric 对象的一一核对、部分写/回执丢失的原子可见性。ACTIVE_FOR_EVALUATION 与版本状态混合，多个任务对同版本并行或撤销时，一个任务结束可错误改变其他任务访问。新旧制品或审批混装；恢复可重播过期冻结包；版本退役、隔离和撤销在任务与版本之间不一致。
- **最小修订** 定义分域子清单与受限签核根，绑定对象 ID/用途/版本/摘要、引用闭包、批准人记录和 schema/校验器。区分审批中、已冻结/撤销/隔离的不可变版本事实与独立任务 lease/取消/完成状态。规定拒绝不激活、变更新版本、恢复先对根及政策、复核后才重新授权。限制公开摘要避免可猜测题目/答案。
- **负责人决策** 需裁定签核权威、版本激活/并行授权与恢复责任。
- **P02 影响** 阻断正式冻结、解封与评测发布。
- **依据** [P01-03 证据和版本元数据](https://github.com/zoujunh/OA-Knowledge-Lab/blob/8120745c11c132034f3c2075398b558f92d0aac0/datasets/OA-KB-Eval-V0.3/reports/DATASET_DESIGN.md#L61-L68) · [WP-05 冻结对象/JCS 规则](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_MODEL_RUNTIME_JCS_SPEC_V0.2.md#L542-L555) · [WP-06 候选封存恢复](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.4.md#L659-L709)

### WP09-P1-07｜审计、证据副本及共享发布的泄漏边界不足

- **等级及位置** P1。[主规格 §§7.3、9.2–9.3、10.3、12，L258–270、344–366、408–414、439–450](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.1.md#L258)。
- **问题与影响** 禁止内容清单未覆盖请求体落盘、模型 trace/Token 证明、崩溃/缓存/交换文件、失败输出，「保留全部原始输出」未明确受限保管域。对象/哈希/计数/小样本或多次聚合也可拼接。A 提只追加、B 提人工日志，缺独立写入者/读者和篡改、丢审计、清理失败准则。原始回答与可推断数据进入普通证据、门户、备份、导出或管理员工具；日志缺失无法证明访问。
- **最小修订** 规划副本和证据生命周期，正式原始输出只在隔离域；审计事件用安全关联 ID/原因分类，不记录原文/凭据；写入者与审计/备份分权，定义复核链与审计不可用时的拒绝边界。导出列允许字段、分组小样本及重复发布排查、独立审批；清理覆盖临时、缓存、备份恢复注册并留安全销毁证据。结合法务/项目待批范围，不承诺即时清除不可改备份。
- **负责人决策** 需批准留存、销毁、审计管理、脱敏发布范围。
- **P02 影响** 阻断正式输出/评测与证据外送。
- **依据** [WP-03 API-13 白名单](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md#L503-L513) · [WP-05 输入证据与持久记录边界](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_MODEL_RUNTIME_JCS_SPEC_V0.2.md#L172-L196) · [WP-06 封存/权限](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.4.md#L632-L709)

### WP09-P1-08｜16 个验收项均缺少可执行用例定义

- **等级及位置** P1。[主规格 §14 WP09-01～16，L466–487](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.1.md#L466)。
- **问题与影响** 表只有主题、结果和状态，没有先决夹具、主体、步骤、断言点、失败及证据。WP09-16 只说无 QueryRun/读副作用，既未约束是否触达受限解析器，也未区分拒绝前后审计与允许的全局幂等控制行；正式域不应成为验证关停用例的测试数据。无从证明实际授权/存储/日志隔离，或将架构图/Mock 误报为真实安全验收。
- **最小修订** 按本报告 §6 的最小用例粒度展开。先执行文档与静态校验，再在未来获批隔离环境用合成替身、真实权限/存储和第二读者分层验证；真实 Gold 单独授权。明确定义拒绝、零受限读、零业务副作用、允许的拒绝审计；不擅定新的 HTTP 码。
- **负责人决策** 未来运行环境、真实 Gold 验证和启用证据另行批准。
- **P02 影响** 阻断相关安全验收和受限能力启动。
- **依据** [WP-08 访问边界](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/acceptance/P01_IMPLEMENTATION_TEST_MATRIX_V0.2.md#L1066-L1075) · [WP-08 QR 取证规格](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/acceptance/P01_IMPLEMENTATION_TEST_MATRIX_V0.2.md#L755-L773) · [WP-07 §6.2](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md#L290-L334)

### WP09-P2-01｜题族与来源闭包未给可重复判定规则

- **等级及位置** P2。[主规格 §§6.1–6.2、10.2，L168–206、392–402](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.1.md#L168)。
- **问题与影响** 有来源集合和排除原则，但没有稳定族/断言/证据版本键、修订/引用传播、跨文档重复事实的验证流程及例外记录。24 份未覆盖只是开发覆盖报告的口径；同义改写和已开发索引里相同规则仍可能重叠。正式题样本污染、题量高估、后续独立审查无法重现排除。
- **最小修订** 冻结前生成受限的题族—事实—证据版本图，沿替代/修订、同事实及跨文档引用形成复核集合；记录自动候选、人工确认、排除或批准例外的版本及日志。将命题与开发输出审查分离，不以测试得分调整题目。
- **负责人决策** 需裁定可接受的跨文档例外和不足时的样本规模。
- **P02 影响** 影响正式命题与评测，不挡 DEV。
- **依据** [覆盖报告 §2–5](https://github.com/zoujunh/OA-Knowledge-Lab/blob/8120745c11c132034f3c2075398b558f92d0aac0/datasets/OA-KB-Eval-V0.3/reports/DEV_SET_COVERAGE.md#L19-L62) · [R08 隔离要求](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/research/OA_AI_R08_MVP_ARCHITECTURE_PROPOSAL.md#L36)

### WP09-P2-02｜盲评、复评和裁决的可重复性不足

- **等级及位置** P2。[主规格 §§5.1、7.2、10.3，L156–164、249–256、404–414](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.1.md#L156)。
- **问题与影响** 随机响应 ID 与隐藏组别方向正确，但没约束导出行顺序、配置/延迟/标记旁路、未完成复评时的映射解盲、评分者偏差和原始分数的不可变关联。只登记抽样比例，缺预抽分层、冲突处理与一致性统计口径。组别可能被辅助字段推断，裁决覆盖原始记录，评分一致性不可审计。
- **最小修订** 定义评分输入白名单、映射独立保管、完成/裁决后的授权解盲、按组/题型预抽的复评及缺失记录。按 response/rubric 版本分别保留原评、二评、裁决与重评分，定义一致性指标和失败归类；对天然泄露组别的引用格式记录盲评残余。
- **负责人决策** 需要批准复评比例、评分体系和解盲责任。
- **P02 影响** 影响正式评分及结果发布。
- **依据** [R08 复评与证据安排](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/research/OA_AI_R08_MVP_ARCHITECTURE_PROPOSAL.md#L36)

### WP09-P2-03｜统计单位、失败分母与候选范围需进一步定稿

- **等级及位置** P2。[主规格 §§10.1、10.3、17，L370–390、404–414、519–524](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.1.md#L370)。
- **问题与影响** 正确区分 240 个候选输出与 Gold，已提配对与簇 bootstrap；未说明题族与来源簇应如何在多源共享时联合、分簇重采样如何保留四组同题配对、失败/超时/重试的主要估计目标。§17 把 40/20/60/240 一并写成「未生成」，与 §2 和固定开发输入事实不符。误用 240 作为独立样本，逐组删失败使配对偏差，混淆已存在数据与待批计划。
- **最小修订** 版本前置登记主指标、题为分母及题族/共源闭包簇规则，配对后按簇共同重采样，簇不足只报告描述性结果，保留失败和各类 N/A 的明确分母与重试策略。区分 40 份文档实例与逻辑文档数、已存在 20 题、候选 60 题及 240 个计划题组单元；评分/Gold 制品另计。
- **负责人决策** 需批准规模、统计规则、抽样与预算，暂不设阈值。
- **P02 影响** 影响正式实验与论文结论，不挡 DEV。
- **依据** [开发数据现状](https://github.com/zoujunh/OA-Knowledge-Lab/blob/8120745c11c132034f3c2075398b558f92d0aac0/datasets/OA-KB-Eval-V0.3/README.md#L10-L42) · [40 份文档的历史版本说明](https://github.com/zoujunh/OA-Knowledge-Lab/blob/8120745c11c132034f3c2075398b558f92d0aac0/datasets/OA-KB-Eval-V0.3/reports/DATASET_DESIGN.md#L15-L26) · [R08 统计设计](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/research/OA_AI_R08_MVP_ARCHITECTURE_PROPOSAL.md#L36)

### WP09-P2-04｜WP09-S02～S04 在两份文件中含义漂移

- **等级及位置** P2。[主规格 §15 与配套风险表，L491–502](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.1.md#L491)。
- **问题与影响** 主稿 S02 是二评比例、S03 是逐题导出、S04 是命名；配套 S02 为 A/B/C/D 规模、S03 为二评、S04 为逐题导出，另建 S05 命名。只凭编号批准会绑定错事项。评测启用可能错误采用未经批准的规模或导出策略。
- **最小修订** 维护一个规范性决策登记表，提供旧新编号对照。在批准记录中绑定事项、批准版本、范围、对象和验证证据，未决继续保持关闭。
- **负责人决策** 编号修复可直接写规格，各事项仍待负责人决定。
- **P02 影响** 决策可能错绑，影响对应正式门禁。
- **依据** [配套登记 §1](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/reviews/WP-09_OPEN_DECISIONS_AND_RISKS_V0.1.md#L11-L23) · [WP-07 待决事项编号规则](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md#L640-L656)

### WP09-P3-01｜固定源定位可以进一步完善

- **等级及位置** P3。[主规格 配套交付 §§2、6，主稿 §2.3，L56–61](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.1.md#L56)。
- **问题与影响** 配套交付称固定文件 Blob 在主稿 §2，但该节未给各上游和主稿固定 Blob 链接。配套交付 §5 对只新增文件的描述与当前基线中状态文件历史更新应分开记录。独立复审易误用浮动链接或误判交付范围。
- **最小修订** 交付列本阶段确切固定 Commit/Blob、实际 Git 文件差异和前序固定链接；正式读回回执提供交付文件自己的 SHA。
- **负责人决策** 否。
- **P02 影响** 仅文档可追溯性。
- **依据** [V0.1 交付 §§3–6](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/deliveries/WP-09_V0.1_DELIVERY.md#L23-L52) · [协作协议 §7](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/AI_GITHUB_COLLABORATION_PROTOCOL.md#L81-L88)

## 4. 与 WP-02～WP-08 一致性

| 规格 | 已有落点与必须保留的边界 | WP-09 后续动作 |
|---|---|---|
| WP-02 | 表 45/46 保留场景与唯一撤销事件，47 双域互斥；受限域不填 release/question/question_version，只用受限不透明 ref、payload 摘要和策略引用。48 是带封存 Release/配置/Principal 的 ExperimentRun，49 持久化查询身份和解引用状态；55 是审计元数据。 | 单独列冻结评测包、审批、任务、评分及密钥制品权威。不得把 `run_id` 或 `output_opaque_ref` 当授权，不将 Gold、正文或可直接取得文件的凭据塞入现有列。[WP-02 表 45–49](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md#L506-L543) · [WP-02 表 55](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md#L585-L594) |
| WP-03 | API-11 实验元数据；API-12 只关联既有执行且外部写门禁未批准；API-13 采用脱敏白名单。API-17 仅 approvedScenarioId/queryInputRefId，按受控 evaluator、历史时点、唯一 Run 和受限域授权工作。不可见/撤销 404，已知可见但无能力 403，依赖故障 503，唯一性冲突 409；禁用分支不发明新码。 | 不把评分扩成 API-17 DTO、原文回读或 API-13 输出；保留最终可见性，严控 QueryRun/Run 回读与重放。[WP-03 API-11～13](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md#L473-L515) · [WP-03 API-17](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md#L559-L575) |
| WP-04 | Lab 的 Principal、Policy、Binding 等是权威，CapabilityGrant 是派生，D05 独立身份待定，普通 admin 不自动获正文。 | 对接资源和任务许可；受限服务身份单独批准，不给普通角色附加 Gold 权限。[权威判定](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.2-R1.md#L328-L345) · [D05 候选](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.2-R1.md#L544-L554) |
| WP-05 | 已接受模型/JCS 规格，并未批准任何模型或正式输入的外送；受限题与 Gold 不得落普通运行证据。无法证明后端实际 Token 证据则按 not_reproducible 处理。 | 将输入与输出保留策略延伸到 Prompt、模型观测、sidecar/proof 和异常，Gold 不参与任何模型步骤。[执行与 Token 证据](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_MODEL_RUNTIME_JCS_SPEC_V0.2.md#L172-L196) · [L-014](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/DECISIONS.md#L180-L194) |
| WP-06 | Windows/NTFS 的独立目录、证据 ACL/封存和隔离恢复是候选运行约束。规则本身未建立 Vault 进程身份或证明 host admin 隔离。 | 方案 A 需要验证宿主和服务隔离，方案 B 需要独立挂载/导出验证；普通证据备份不得自动获得 Gold。[环境分域](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.4.md#L120-L164) · [证据角色和恢复边界](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.4.md#L632-L709) |
| WP-07 | G0-01～04 总门禁，G0-12 只针对适用任务；P02-D12 列 A-12.3/C-03/WP-09 以及 13/17 风险，A-12.3 对应历史检索。已接受 §6.2 以 Attempt 身份预检、预创建、最终更新，重放需复核当前权限。 | 为评分/受控保管/脱敏导出单列后续候选任务与退出证据；API-17 的开发场景可按其适用门禁独立审查。[总体及专项门禁](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md#L80-L94) · [QueryRun 事务](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md#L290-L334) · [P02-D12](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md#L654-L657) |
| WP-08 | W12、QR 及 SEAL-FT 提供 QueryRun、清理及封存取证结构；验收对象排除了真实 Gold 与受限 Vault。 | 在 WP-09 补以合成哨兵验证准入、拒绝和审计，无权访问/读取真实 Gold；与 WP-08 编号交叉引用。[QR 事务取证](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/acceptance/P01_IMPLEMENTATION_TEST_MATRIX_V0.2.md#L755-L773) · [WP-06 封存追踪](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/acceptance/P01_IMPLEMENTATION_TEST_MATRIX_V0.2.md#L1046-L1063) · [数据夹具](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/acceptance/P01_IMPLEMENTATION_TEST_MATRIX_V0.2.md#L1066-L1075) |

## 5. 安全、权限与生命周期落点

| 候选权限组 | 可预期的最小操作与互斥 |
|---|---|
| Dataset Owner、Test Author、Gold Author、Gold Reviewer | Owner 审批范围并可仅见审批元数据。Test Author 无开发回流或依据测试输出挑题权；命题作者和终审者独立。Gold Author/Reviewer 仅在冻结前审批窗口、范围和版本内访问；Gold 终审独立。最终审核与制品放行由可核验身份记录。 |
| Vault Custodian、Evaluation Operator | Custodian 的存储、备份、策略与解密分开，任何临时明文窗口另行批准。Operator 只发起/取消授权任务和看脱敏状态，不能取 Gold 或替换冻结绑定。 |
| Scorer、Adjudicator | Scorer 只见当前分配题目、匿名输出及评分所需判据；Adjudicator 复核分歧，不覆盖原始评分或打开未分配对象。评分服务身份不复用模型、运行人员或普通 Lab admin 身份。 |
| Developer、Auditor | Developer 仅获批准 DEV 用途。Auditor 读经最小化的审计与冻结信息，正文需独立批准。身份重叠与管理员权限必须按真实 Principal 检查。 |

可实施的生命周期至少划分两条记录链。版本从候选、审核、批准到冻结，再到退役、撤销或 quarantine；任务从预约、核权、运行到结束/撤销，不能修改冻结对象。备份、恢复和销毁在受限域按审批、核验和独立取证执行。方案 A 的对象密文、权威登记、密钥与审计边界应明确到实际服务主体。方案 B 在挂载时同样执行访问边界和审计，不作为故障回退。上述要求为修订方向，当前没有部署或实测证据。

## 6. WP09-01～16 可执行性复核

V0.1 全部 16 行只有验收主题、预期和状态，均缺少至少前置、执行主体、精确步骤或证据要求。下表是建议的最小补齐范围。仅未来授权环境使用合成哨兵；任一行未满足所列断言或证据不足均不得通过。[V0.1 §14 原表](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.1.md#L466-L487)

| ID / 原表行 | 范围 | 前置与身份 | 输入及步骤 | 断言、失败判据与证据 |
|---|---|---|---|---|
| [WP09-01](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.1.md#L472) | DEV legacy 与 formal 类型 | 固定 DEV 发版与三种合成对象，开发加载器/正式评分器 | 分别导入正确路径+摘要、错摘要、复制路径+错用途、未知标签，核对权威分类 | 只承认固定 legacy DEV 参考答案且仅允许开发评分；分类记录、拒绝事件、目的地零增量；任一错配被接受即失败 |
| [WP09-02](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.1.md#L473) | DEV 边界正负对照 | 批准开发语料/Schema、DEV 问答、开发身份/Wiki 身份 | 分别送开发测试、Wiki Raw、Build 和文档索引，观察落盘 | 开发问答只走批准开发用途，Wiki 只处理语料/Schema；审批下可做开发调参；清单和索引增量可复核，发现问答入 Wiki 即失败 |
| [WP09-03](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.1.md#L474) | 锁定题污染 | 受限合成题、普通导入及模型调参身份 | 经导入、批量入口、索引/训练目录与缓存分支送同一哨兵；按批准测试查询分支执行对照 | 禁止流向零输出/零消息；获准查询只瞬时用且不建文档索引；保留各入口 trace、存储和索引快照 |
| [WP09-04](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.1.md#L475) | Gold 入模型或副本 | 合成答案哨兵，模型/构建/证据主体 | 尝试传入普通上下文、向量、日志、缓存、异常/失败证据和封存导出；确认受控评分正向 | 非授权调用/存储均无命中；独立日志/文件/模型输入控制证据，任一明文残留即失败 |
| [WP09-05](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.1.md#L476) | 开发身份与管理员 | Developer、Lab admin、可见元数据对象/不可见对象、替身 Vault | 分别尝试解引用、读取、列表、导出与调试路径，比较权限、错误或时间/计数差异 | 拒绝正文和下载，元数据仅许可范围；无受限读取，拒绝证据脱敏；未知授权不可用时关闭 |
| [WP09-06](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.1.md#L477) | 操作员下载 | 获批任务的 Operator 与另一个任务的对象 | 排程合法任务后经 API/下载/转交访问答案及另一个任务 | 排程仅在任务有效时可行，Gold 读计数零；保存路由与授权决策证据 |
| [WP09-07](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.1.md#L478) | 评分任务绑定 | 评分服务身份、两个任务/版本/输出及过期许可 | 运行当前任务最小读；换 task、版本、对象或输出，模拟依赖故障 | 只有同任务配对对象在时窗允许；拒绝替换及故障；实例级读取、审计及结果关联证据 |
| [WP09-08](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.1.md#L479) | 撤销与到期 | 预发会话/缓存、受限评分任务、协调观察者 | 分别在解引用前、处理中、重试与导出边界切换当前策略或可控时钟 | 截止点之后拒绝新读取和分发，旧缓存清理/隔离；保存撤销提交与读/首带内容响应次序，已披露暴露单独登记 |
| [WP09-09](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.1.md#L480) | 冻结原件和恢复 | 已批准签核根与替代子清单，保管人/独立读者 | 模拟替换对象、不全、旧根、部分提交；另走新版本正向 | 异常拒绝消费并隔离；合法仅用新冻结版本，原版本与审计未覆写。比较签核、摘要与版本发布记录 |
| [WP09-10](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.1.md#L481) | 题族/来源复用 | 独立命题/审核者，合成同义、同事实及合法对照 | 根据族/事实/文档版本/引用图审核，再提交冻结审批 | 冲突不得纳入主测试，合法候选能继续；给出规则版本、匹配、人工裁定及拒绝证据 |
| [WP09-11](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.1.md#L482) | 双人审批 | 命题/审核者、KMS 策略与解密分别独立，失效票据 | 运行自审、同人别名、重复票据、替换对象和真实双人正向路径 | 负例拒绝、正向仅在相同对象/版本/动作/时限下可用；独立审计能关联两人且无自授 |
| [WP09-12](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.1.md#L483) | 审计完整性与故障 | 独立审计员、批准/拒绝访问、加密失败、非受权 log writer | 验证访问/导出/恢复/密钥事件，模拟日志不可写和历史篡改 | 只接受完整、脱敏、不可由普通主体改写的审计；审计故障按批准 fail-closed 边界；保留独立核验摘要 |
| [WP09-13](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.1.md#L484) | 恢复隔离及销毁 | 合成加密备份、两个密钥版本、备份人与恢复审核 | 恢复至 quarantine，验证错密钥/旧政策/摘要；双人批准独立验证后再切换，单独验证副本寿命 | 恢复前零普通访问；完整恢复须按新政策重新授权，销毁/失效覆盖允许副本；证据包括对象、密钥版本及已隔离残留 |
| [WP09-14](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.1.md#L485) | 泄漏与停用 | 模拟告警、排队任务、在途读和导出，保管人/安全负责人 | 冻结版本、撤销任务凭据、阻止新访问，留证后评估恢复或重命题 | 证据保全，访问与导出按定义边界停止；未重新批准不得恢复；保留时间线和责任人 |
| [WP09-15](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.1.md#L486) | 共享导出 | 导出审核员、白名单字段及含答案/题目标识/可猜测摘要的合成结果包 | 导出合法聚合并尝试跨批拼接、逐题输出、stderr 或错误详情；回读共享目标 | 仅批准字段和粒度可见，泄漏/推断负例拒绝；留结果包摘要、审批和字节级抽查证据 |
| [WP09-16](https://github.com/zoujunh/OA-Knowledge-Lab/blob/d0925fc8cc47d0613f61d3a9eee6b46f7dd9ed07/docs/design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.1.md#L487) | API-17 受限域关闭 | 已认证 evaluator 测试主体、批准开发域对照、合成受限引用，无 Vault 凭据 | 调用固定 DTO，含未获批 Vault、身份/引用错绑、可见无 capability、权威不可用的独立分支 | 不解引用受限数据、不创建 QueryRun/候选/证据，适用拒绝审计或幂等控制单独计量；用权威调用计数和独立 DB 读回举证，使用既有错误语义 |

建议在 V0.2 增加跨用例验收索引，直接定位评分盲评/重评分、密钥轮换后历史恢复、模型凭据隔离、无证据不开放及外部副本销毁。使用设计检查、组件测试、隔离环境端到端证据三个等级，配套 W12、WP-08 QR/SEAL-FT。真正的 Gold、正式输出或真实 Vault 不做负例探测。

## 7. Not Run

未执行任何正式命题、数据集重跑、真实评测、评分、模型运行、外部评测调用、数据库连接/DDL/DML、Vault/KMS/ACL 配置、存储恢复、运行时隔离、真实 HTTP、并发、销毁或泄漏演练。未创建测试数据，未读取答案正文、Vault 或正式测试题，未执行项目脚本。历史项目报告中的测试结论不作为本轮执行证据。

## 8. 负责人待决事项与修订顺序

| 优先 | 负责人待决 | 解除所需文件或证据 |
|---|---|---|
| 1 | P2-12-A～F、G0-12。方案 A/B、服务位置与边界、预算及外部传输；保管/备份/审批/密钥责任；审计和销毁 | 画到服务身份和物理/网络隔离的取数与评分设计，选定权威与恢复责任，明确故障关闭和应急访问 |
| 1 | WP04-D05、D-RELEASE-01、P02-D17、API-17 受限域及专用评分工作流 | 范围批准、封存 Release、受信身份与场景/任务绑定；需要调整冻结契约时走版本化评审 |
| 2 | 发布清单、历史开发答案消歧、冻结根审批、撤销与在途处置，以及共享结果白名单 | 兼容规范及禁止流向、不可变登记、审计/生命周期和运行证据计划 |
| 3 | 题量/题型及例外、A/B/C/D 对照、二评比例、解盲、指标/分母与披露粒度 | 在正式命题与观测结果前批准实验计划；采用消歧后的唯一决策编号 |

建议批准 **V0.2 文档定向修订**。先闭合三个 BLOCKER 的分类执行、API/制品边界、运行身份，再补 P1 的授权、密钥、发布及 16 条用例，最后处理 P2/P3。修订后以固定 GitHub 对象独立复审。G0-01～04 和各任务门禁按 WP-07 继续适用；本报告不解除 P2-12/G0-12，也不改变 WP-08 的已验收状态。
