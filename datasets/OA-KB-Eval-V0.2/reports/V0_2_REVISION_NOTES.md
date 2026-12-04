# OA-KB-Eval V0.2 修订说明（V0_2_REVISION_NOTES）

修订方：MUSE-003（绘梨衣）
修订日期：2026-12-05
修订对象：OA-KB-Eval V0.1 → V0.2（复制后修订，V0.1 原件未动；V0.1 目录 55 个文件经 SHA-256 核对与修订前基线完全一致）
审查依据：ChatGPT 独立审查报告（审查对象：OA-KB-Eval V0.1，审查 SHA ad2581275fc2da9b33825238f3e53e52a803affc）
规模：40 份文档、20 道开发题、题型分布不变（事实直查 4、同义改写 4、数字边界 3、跨文档综合 4、无答案拒答 3、时效版本 2）
语料总字符：66,242 → 67,328（净增 1,086）
证据登记：31 条 → 42 条（新增 EV-032～EV-042）
验证脚本：23 项 → 33 项检查

## 1. P1 问题逐项回应表

| 问题 | 审查意见摘要 | 修订动作 | 改动文件 | 验证方式 |
|---|---|---|---|---|
| P1-01 | Q01/Q06/Q08/Q09/Q12 使用已替代 HR-001 或 AT-002 的证据 | 全部改用现行有效原文证据：Q01/Q09/Q12 的审批流改引 LC-001 §3.1/§3.2（新证据 EV-032/EV-033）；Q06 的“补签/补卡”同义改引 LC-003 新增 §2.4（新证据 EV-034，V0.2 语料修订补记，自 AT-002 第 2.2 条承继）；Q08 的“年休假即年假”改引 LC-001 §2.3→HR-003（新证据 EV-042）+ HR-003 分档表（EV-011）。替代语义明确为**完整替代**：LC-001 第 8.5 条、LC-003 第 7.5 条写明原版整体失效，现行内容以修订版正文为准，原版仅作历史版本查阅 | questions/dev.jsonl、gold/dev.jsonl、evidence/evidence_registry.jsonl、corpus/lifecycle/LC-001.md、corpus/lifecycle/LC-003.md、reports/BUSINESS_RULE_MAPPING.md、reports/DATASET_DESIGN.md | 验证脚本新增 `superseded-evidence` 检查：gold 不得引用失效/已替代证据（历史/撤回类例外须合规）；Q01/Q06/Q08/Q09/Q12 的 gold 全部为 current 角色证据。最终 33/33 通过 |
| P1-02 | Q15/Q20 principal 仅 employee，无法判定部门访问范围 | 20 道题全部补齐 `principal_role` / `principal_department` / `principal_note`：Q15/Q20/Q14 明确为 employee / 技术部 / 经批准的弹性岗位员工；Q04 明确为 hr / 人事部；Q17 注明演示账号 zhangsan 且判定与部门无关。ACCESS_SCOPE_MATRIX.md 新增“范围组合规则与身份读取权”：admin 无内容读取权（依据 AT-008 §4.1、HR-001 §4.3），不得作为提问主体；“+”为并集、角色与部门为“与”关系；撤回/替代不改变访问范围；元数据本身可读 | questions/dev.jsonl、metadata/ACCESS_SCOPE_MATRIX.md、reports/DATASET_DESIGN.md（§9） | 验证脚本新增 `principal-complete`（主体字段完整、admin 不得为提问主体）与 `gold-readable`（gold 证据须为提问主体可读，部门受限证据须指定部门）检查。最终 33/33 通过 |
| P1-03 | Q17 gold EV-028 来自普通员工无权读取的 DEP-002 | 授权判定证据与可检索文本证据分离：Q17 的 gold 由 EV-028（DEP-002 受限正文）改为 EV-038（ORG-002 制度清单第 4 项，全体员工可读；V0.2 语料修订补记）；EV-028 角色降级为 restricted，不得进入任何 gold。拒答依据只能用可读材料（ORG-002 + 访问范围矩阵），不得以受限文档正文作为拒答题的必需证据 | gold/dev.jsonl、evidence/evidence_registry.jsonl、corpus/organization/ORG-002.md、metadata/ACCESS_SCOPE_MATRIX.md、reports/DATASET_DESIGN.md（§9） | 验证脚本新增 `gold-readable` 检查：拒答题 gold 证据须为提问主体可读；`evidence-roles` 检查 restricted 角色不得进入 gold。最终 33/33 通过 |
| P1-04 | Q13/Q14/Q19/Q20 涉及历史时点、有效期和撤回；当前检索设计未冻结历史模式 | 全部 20 道题标注 `as_of` 与 `query_type`（current / historical-point / version-transition / refusal）：Q14 as_of 2026-07-15（历史时点）、Q19 as_of 2026-10-20（历史时点）、Q20 as_of 2026-11-30（版本变迁）、其余现行/拒答题 as_of 2026-12-04（基准日）。LC-001 第 8.6 条写入历史查询候选契约：历史查询能力尚未经 P01 冻结，仅为候选契约，不得擅自确定为正式 MVP 功能；是否纳入首轮由 P01 决定；撤回元数据与正文检索分离（撤回事实以撤回文件自身的撤回声明为准）。Q13 题干明示工作日假设（2026-09-08 星期二、09-09 星期三、09-10 星期四均为工作日，该时段无公司调休安排；经 `date` 核实） | questions/dev.jsonl、corpus/lifecycle/LC-001.md、reports/DATASET_DESIGN.md（§9） | 验证脚本新增 `asof-consistency` 检查（current/refusal 类 as_of 须为基准日，historical-point 类须早于基准日）与 `superseded-evidence` 检查（历史证据仅用于 historical-point 且 as_of 不晚于失效日；撤回记录仅用于 version-transition）。最终 33/33 通过 |
| P1-05 | Q18 缺冲突另一方事实片段；Q20 EV-024 缺具体时间；Q11 EV-015 单独替代不足支持第二档 | 全部 20 道题的 gold 新增 `assertion_evidence`：每条 required_facts 逐一标注支撑证据与 AND/OR 逻辑，每条 gold 证据至少被一项断言使用。具体补齐：Q18 新增 EV-037（LC-004 §2.2 转述的另一方“折算 1 小时”），required_facts 增至 4 条，各有充分证据；Q20 gold 新增 EV-021（AT-003 08:30–09:30），补足 EV-024 所缺的具体时间，required_facts 拆为 3 条；Q11 删除 `acceptable_alternative_evidence` 中的 EV-015（单条证据不足以支撑第二档断言），两档须分别以 EV-015、EV-016 为据 | gold/dev.jsonl、evidence/evidence_registry.jsonl（EV-037 新增） | 验证脚本新增 `assertion-evidence-map` 检查：每条必需断言须有证据组合标注；每条 gold 证据须被断言使用；替代证据不得取自多证据 AND 组合成员。最终 33/33 通过 |
| P1-06 | Q12/Q13/Q14/Q15 所谓跨文档题主要可由单文档回答 | 原规模内改题为真正必须结合多个授权有效文档的题，题型与题号不变：Q12 第二部分由“证明要求”（与审批流同在 LC-001）改为“工资计发”（HR-004，EV-040）；Q13 增加“规则依据一问”（AT-001，EV-041，D-010）；Q14 第二部分由“上下班时间不变”（与午休同在 NT-003）改为“核心在岗时间”（AT-003，EV-022）；Q15 增加“核心时间内外出处理”（AT-007，EV-039）。改题后四题 gold 证据分别来自 LC-001+HR-004、LC-003+AT-001、NT-003+AT-003、AT-003+AT-007；覆盖与题族重新统计（覆盖文档仍 16 份，AT-007/ORG-002 新进入，AT-002/DEP-002 退出；题族仍 19 个） | questions/dev.jsonl、gold/dev.jsonl、evidence/evidence_registry.jsonl（EV-039/EV-040/EV-041 新增）、reports/DEV_SET_COVERAGE.md、reports/DATASET_DESIGN.md（§4） | 验证脚本新增 `cross-doc-real` 检查：跨文档综合题 gold 证据须来自≥2 份授权有效文档。最终 33/33 通过 |

## 2. P2 问题逐项回应表

| 问题 | 审查意见摘要 | 修订动作 | 改动文件 | 验证方式 |
|---|---|---|---|---|
| P2-01 | LC-004 是已有冲突声明且第二来源未收入 | LC-004 新增第 1.3 条：明确为已知冲突声明（冲突由人事部在核查中确认并公告），不宣称由系统主动发现冲突；冲突另一方《技术部加班调休补充说明》未收入语料库，仅转述其相关条款；后续须以专项场景独立验证冲突发现与裁决流程。DEV-Q18 的 expected_behavior 与 scoring_notes 同步更新 | corpus/lifecycle/LC-004.md、questions/dev.jsonl、gold/dev.jsonl | 人工核对：LC-004 §1.3 原文；DEV-Q18 scoring_notes 含“宣称由系统主动发现冲突判错”。验证脚本 `references-exist` 通过（未引入不存在的文档编号引用） |
| P2-02 | REJECTED 中文译法、模拟制度措辞、条款内部引用抽查、Q13 调休假设 | （1）术语统一：选定“已驳回”（与 HR-001 一致）全数据集统一；AT-001 §4.2 的 REJECTED（已拒绝）改为 REJECTED（已驳回）；全库 grep 确认 0 处“已拒绝”。（2）模拟制度措辞：11 处“正式制度”全部改为“本公司制度”（NT-001/NT-002/NT-003/NT-004/NT-005/NT-009、ORG-002/ORG-003/ORG-004/ORG-005/ORG-006 的附则“规则属性”行；其中“未经公司正式制度确认”改为“未经本公司制度确认”），另将 ORG-004 的“公司正式规定”改为“本公司制度规定”；“正式 OA 规则”（D-008/D-009/D-010 的正确称谓）保留 71 处。（3）内部“第 X 条”引用由抽查升级为全量程序校验（见验证脚本第 33 项），V0.1 引用本身全部可解析，未发现引用错误；V0.2 新增条款的引用亦全部通过校验。（4）Q13 调休假设：题干明示工作日假设与无调休安排，scoring_notes 记录 3 个工作日规则在 AT-002 与 LC-003 中一致 | corpus/attendance/AT-001.md、corpus/notices/NT-001.md、NT-002.md、NT-003.md、NT-004.md、NT-005.md、NT-009.md、corpus/organization/ORG-002.md、ORG-003.md、ORG-004.md、ORG-005.md、ORG-006.md、questions/dev.jsonl、gold/dev.jsonl、reports/BUSINESS_RULE_MAPPING.md（§4） | 验证脚本新增 `rejected-gloss`（全库无“已拒绝”）与 `clause-refs-full`（内部条款引用全量校验）检查；人工 grep 核对“正式制度”0 处。最终 33/33 通过 |
| P2-03 | DEV_SET_COVERAGE 声称 31 条证据均被引用，实际 EV-031 不在 gold；覆盖表混用直接证据与间接关联 | 按实际 gold 重算覆盖并区分三类：直接引用 33 条（gold_evidence）、间接关联 0 条（仅 acceptable_alternative_evidence，V0.2 为空）、预留 9 条（EV-001、EV-002、EV-005、EV-006、EV-007、EV-020、EV-028、EV-029、EV-031，含 EV-031）。覆盖表写入机器可读的 `COVERAGE-CHECK` 标记行，验证脚本逐项核对；覆盖文档重新统计（16 份，AT-007/ORG-002 新进入，AT-002/DEP-002 退出）；预留文档仍 24 份，逐份记录预留主题 | reports/DEV_SET_COVERAGE.md、scripts/validate_dataset.py | 验证脚本新增 `coverage-consistency` 检查：标记行数字与预留集合须与按 gold 实际计算的结果一致，且 EV-031 须在预留集合内。最终 33/33 通过 |

## 3. V0.1 → V0.2 差异清单

### 3.1 语料文档（corpus/，40 份中 22 份有改动，18 份未动）

| 文档 | 改动 | 字符变化 |
|---|---|---|
| AT-001 | §4.2 REJECTED（已拒绝）→（已驳回）；制度属性行“OA-KB-Eval V0.1”→“V0.2” | 0（等长替换） |
| AT-002～AT-008 | 制度属性行“OA-KB-Eval V0.1”→“V0.2”（7 份） | 0（等长替换） |
| NT-001、NT-002、NT-003、NT-004、NT-005、NT-009 | 附则“规则属性”行“正式制度”→“本公司制度”（6 份） | 各 -1 字符 |
| ORG-002 | 附则“正式制度”→“本公司制度”（2 处）；制度清单新增第 4 项（DEP-002 权限说明，V0.2 补记） | +87 字符 |
| ORG-003、ORG-005 | 附则“正式制度”→“本公司制度”（各 1 处） | 各 -1 字符 |
| ORG-004 | 附则“正式制度”→“本公司制度”（2 处）、“公司正式规定”→“本公司制度规定” | -1 字符 |
| ORG-006 | 附则“正式制度”→“本公司制度”（2 处） | -2 字符 |
| LC-001 | 附则新增第 8.5 条（完整替代语义）与第 8.6 条（历史查询候选契约） | +402 字符 |
| LC-003 | 新增第 2.4 条（补卡/补签同义，承继）、第 3.5 条（缺卡后 3 个工作日时限，承继）、第 3.6 条（重算，D-010，承继）、第 7.5 条（完整替代语义） | +497 字符 |
| LC-004 | 新增第 1.3 条（已知冲突声明） | +111 字符 |
| 其余 18 份 | 未改动 | 0 |

语料总字符：66,242 → 67,328（净增 1,086）。未新增第 41 份文档；未编造新制度；新增段落均为与现行规则一致的承继原文或语义说明，并以“V0.2 语料修订补记”标明。

### 3.2 问题与答案（questions/dev.jsonl、gold/dev.jsonl）

- 全部 20 道题新增字段：`principal_role`、`principal_department`、`principal_note`、`as_of`、`query_type`。
- 改题 4 道：DEV-Q12（第二部分改为工资计发）、DEV-Q13（增加规则依据一问并明示工作日假设）、DEV-Q14（第二部分改为核心在岗时间，as_of 2026-07-15）、DEV-Q15（增加核心时间内外出处理，主体明确为技术部弹性岗位员工）。
- 答案改动：DEV-Q01/Q09 gold 改引 EV-032/EV-033；DEV-Q06 gold 改引 EV-034+EV-008；DEV-Q08 gold 改引 EV-042+EV-011；DEV-Q12 gold 改为 EV-033+EV-040；DEV-Q13 gold 改为 EV-035+EV-036+EV-041；DEV-Q14 gold 改为 EV-019+EV-022；DEV-Q15 gold 改为 EV-021+EV-022+EV-039；DEV-Q17 gold 改为 EV-038；DEV-Q18 gold 增至 4 条并增 1 条必需断言；DEV-Q20 gold 增加 EV-021 并拆为 3 条必需断言；DEV-Q11 删除可接受替代证据 EV-015；DEV-Q16 引用版本改为 V0.2。
- 全部 20 道题的 gold 新增 `assertion_evidence`（断言—证据映射，AND/OR）。

### 3.3 证据登记表（evidence/evidence_registry.jsonl，31 条 → 42 条）

- 新增：EV-032（LC-001 §3.1）、EV-033（LC-001 §3.2）、EV-034（LC-003 §2.4）、EV-035（LC-003 §3.5）、EV-036（LC-003 §3.6）、EV-037（LC-004 §2.2）、EV-038（ORG-002 制度清单第 4 项）、EV-039（AT-007 §2.1）、EV-040（HR-004 §2.3）、EV-041（AT-001 §3.6）、EV-042（LC-001 §2.3）。
- 角色标注：current 28 条、historical 1 条（EV-014）、withdrawal-record 2 条（EV-023、EV-024）、conflict-notice 2 条（EV-025、EV-026）、reserved 8 条（EV-001、EV-002、EV-005、EV-006、EV-007、EV-020、EV-029、EV-031）、restricted 1 条（EV-028）。预留集合共 9 条：EV-001、EV-002、EV-005、EV-006、EV-007、EV-020、EV-028、EV-029、EV-031（预留 = reserved 8 条 + restricted 1 条）。
- 全部 42 条证据的字符偏移由程序按实际文件重算（22 份改动文档涉及的证据偏移均已更新）。

### 3.4 元数据与报告

- metadata/manifest.jsonl：22 份改动文档的 SHA-256 已重算；其余字段不变。
- metadata/DOCUMENT_INDEX.md：版本改为 V0.2，总字符改为 67,328；状态说明新增完整替代语义与 NT-003 自动失效说明。
- metadata/ACCESS_SCOPE_MATRIX.md：版本改为 V0.2；新增范围组合规则与身份读取权（admin 无内容读取权等）；权限测试要点更新（DEV-Q17 拒答依据、DEV-Q14/Q15/Q20 主体说明）。
- evidence/EVIDENCE_SCHEMA.md：新增 evidence_role / doc_status / access_scope 字段、断言—证据映射规则、证据角色表（第 6 节）；登记表条数改为 42 条。
- reports/DATASET_DESIGN.md：版本改为 V0.2；更新跨文档示例、同义来源、证据条数、防泄漏说明；新增第 9 节（时点、历史查询与权限）。
- reports/BUSINESS_RULE_MAPPING.md：D-009/D-010 现行出处改为 LC-001/LC-003 原文；第 4 节更新“正式制度”措辞已统一的说明。
- reports/DEV_SET_COVERAGE.md：按实际 gold 重算（直接 33 / 间接 0 / 预留 9，含 COVERAGE-CHECK 标记行）；覆盖文档更新（AT-007/ORG-002 进入，AT-002/DEP-002 退出）；预留文档仍 24 份。
- reports/DATASET_VALIDATION_REPORT.md：改为 V0.2 版，三次运行如实记录（25/33、32/33、33/33）。
- reports/MUSE_003_DELIVERY_REPORT.md：更新为 V0.2 版。
- README.md：版本改为 V0.2，更新状态、证据条数、验证项数与目录结构。
- scripts/validate_dataset.py：23 项 → 33 项检查（新增 10 项）。

## 4. 验证结果

- 第一次运行（新脚本对未修订内容）：33 项中通过 25 项、失败 8 项（principal-complete、evidence-roles、superseded-evidence、gold-readable、assertion-evidence-map、cross-doc-real、coverage-consistency、rejected-gloss），原始结果见 `reports/validation-run1-first.json`。
- 第二次运行（修订完成、覆盖表更新前）：通过 32 项、失败 1 项（coverage-consistency）。
- 第三次运行（最终）：**33 项全部通过，失败 0，警告 0**，原始结果见 `reports/validation-results.json`。
- 另用最终版脚本对一份未修订的 V0.1 原始副本重跑，得到与第一次运行完全相同的 25 通过 / 8 失败，确认首次运行记录与最终版脚本一致。
- V0.1 原件未改动：V0.1 目录 55 个文件经 SHA-256 核对，与修订前基线完全一致。

## 5. 剩余已知问题（未关闭，需负责人 / P01 确认）

1. NT-003 自动失效的状态建模：正文载明“自 2026 年 8 月 31 日起自动失效”，清单 status 保持 current；是否引入 expired 状态由后续 P01 决定。
2. HR-004 第 2.1 条的陈旧交叉引用：称审批流“与 HR-001 一致”，HR-001 已整体失效；内容本身与 LC-001 一致，但引用对象陈旧。V0.2 未改动（修订最小化；该句不进入任何 gold）。
3. LC-004 转述的《技术部加班调休补充说明》原文未收入语料库；后续须以专项场景独立验证冲突发现与裁决流程。
4. DEV-Q13 的工作日假设已在题干中明示，正式命题时仍应复核。
5. 未运行任何 Embedding 模型比较或检索实验；历史查询是否纳入首轮实验由 P01 决定。
