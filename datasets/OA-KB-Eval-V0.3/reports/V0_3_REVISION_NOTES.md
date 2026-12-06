# OA-KB-Eval V0.3 修订说明（F01–F06）

- **日期**：`2026-12-06`
- **修订执行**：Antigravity Pro（P01-03）
- **输入基线**：`datasets/OA-KB-Eval-V0.2`（Tree SHA `a5de7a592c124254983eea10c10e7ad4b675fe33`，原件未修改）
- **版本语义区分**：`V0.2` 为历史输入版本（原件保留于 `datasets/OA-KB-Eval-V0.2/`）；`V0.3` 为 P01-03 首次候选版本（`cef593f279999eb26e0c6026f1d74d097fea5839`）；`V0.3-R1` 为响应第一轮审查的候选修订版（`3ab305e11b3bb762c2e9601d4227143f16dea878`）；**`V0.3-R2` 为当前最终候选版本（Final Candidate），等待 ChatGPT 最终独立复审及负责人验收**。

## V0.3-R2 最终审查整改记录（2026-12-06，R1-01～R1-09）

| 整改项 | 原问题 | V0.3-R2 整改内容 |
|---|---|---|
| **R1-01** | `check_lc001_five_states` 仅检查关键词是否存在，无法阻止新增第六态（如 `CANCELLED`） | 拆分为独立模块级函数 `extract_lc001_section4` / `parse_lc001_defined_states` / `validate_lc001_five_states` / `run_five_states_regression_tests`，精确解析 `LC-001 §4` 状态集合与译名配对并校验数量=5、无未授权/重复/裸英文态；负向回归增至 13 项（含 `CANCELLED`、`ARCHIVED`、裸 `PAUSED`、删除五态、重复、译名不匹配、§8 非误报） |
| **R1-02** | `no-stale-normative-refs` 存在历史标记掩盖漏洞，且整份豁免历史通知 | 重写为两阶段规则 `check_stale_normative_line` + `validate_stale_normative_refs`，移除对 `NT-001/002/004/008` 的整文件豁免；任何当前时态/直接指令/掩盖性历史标记均强制失败，并新增 15 项负向回归自测 `stale-normative-refs-regression`（含 `manifest.related_docs` 测试） |
| **R1-03** | `NT-001/002/004/008` 保留旧制度引用但未明确时间适用边界 | 保留 `status=current` 与 `expiry_date=null`（不编造日期、不改 Manifest 16 字段契约），在四份通知正文与附则补充「时效与适用边界说明」，明确历史适用时点及 `2026-11-15` 起切换至 `LC-001` |
| **R1-04** | `DATASET_VALIDATION_REPORT.md §3` 长度统计与实际语料不一致 | 从实际 40 份语料按 Python `len()` 全面重算（总字符 69,517、最短 `NT-009` 640、最长 `AT-003` 4,050、分布 6/11/18/5），同步至验证报告、设计说明与索引，并新增 `doc-stats-sync` 校验 |
| **R1-05** | `DATASET_VALIDATION_REPORT.md §7.2` 仍保留已解决的 `HR-004 §2.1` 缺陷描述 | 清除出当前缺陷列表，移入「7.2 已解决的历史缺陷归档（V0.3 已解决）」，同步清理 `asof-consistency` 历史空通过记录并补充 Manifest 时效边界 |
| **R1-06** | `DATASET_DESIGN.md` 存在 V0.2 残留（42 条证据、`HR-001`/`AT-002`、admin 全局无权表述） | 同步为 43 条证据、`LC-001 + HR-002`、`LC-003 + AT-001`、`LC-001 §4` 五态依据；明确区分 `D-008` 四类基准身份、语料具体实验性条款与数据集候选访问矩阵配置三层边界 |
| **R1-07** | `DEV_SET_COVERAGE.md` 仍将 `HR-001` 列为 D-009 五态依据 | 统一为 `LC-001 §4`（现行唯一规范依据），标明 `HR-001 §5.1–5.3` 为历史版本，并清理错别字与历史表述 |
| **R1-08** | `NT-001` 加班审批错误引用 `HR-001《请假管理制度》` | 核实 `AT-004`（2026-05-01 生效）覆盖节假日加班申请与审批而 `HR-001` 不涉及加班；将 `NT-001` 正文与 `manifest.jsonl` `related_docs` 修正为 `AT-004`，并新增 `historical-notice-temporal-boundary` 检查 |
| **R1-09** | 脚本与配套文档存在过时检查数、过时 R1 终版表述与版本残留 | 全面清理 `validate_dataset.py`、`README.md`、`DATASET_VALIDATION_REPORT.md`、`DATASET_DESIGN.md`、`DOCUMENT_INDEX.md`、`V0_3_REVISION_NOTES.md` 及 `gold/dev.jsonl` (`DEV-Q16`) |

## V0.3-R1 独立审查整改记录（2026-12-06，历史轮次）

| 整改项 | 原问题 | 整改内容 |
|---|---|---|
| **P1-01** | `validate_dataset.py` 仍从已失效的 `HR-001` 检查 D-009 五态 | 改为检查现行 `LC-001 §4` 全部五态（`DRAFT`/`PENDING`/`APPROVED`/`REJECTED`/`WITHDRAWN`）及「不增设第六态」约束，并新增 6 项负向回归自测 `formal-five-states-regression` |
| **P1-02** | 18 份现行有效制度仍将 `HR-001`/`AT-002` 作为规范性依据 | 保留历史/替代说明原样；将 18 份现行文档及 `manifest.jsonl` `related_docs` 的现行规范性引用统一切换至 `LC-001`/`LC-003`（其中 `LC-001 §5.2`、`§6.1` 显式承继并写明原规则内容）；新增 `no-stale-normative-refs` 检查 |
| **P1-03** | `DEV-Q13` 仍把 `AT-002` 与 `LC-003` 并列为现行一致依据 | 改为「现行依据为 LC-003 第 3.5 条；该规则承继自原 AT-002，历史版本仅用于版本追溯」，同步增强 `cross-doc-q13-real` 检查 |
| **P2-01 / P2-02** | `README.md` 与配套文档存在 V0.2 路径/数字残留 | 修复 `README.md` 目录树、命令及 Run 1 数字，统一区分 V0.2 历史输入、V0.3 与 V0.3-R1 当前候选版本 |

### 全库 `HR-001` / `AT-002` 引用核查分类（26 份命中文件）

- **历史引用（允许保留，8 份）**：`HR-001`（自身已替代）、`AT-002`（自身已替代）、`LC-003`（替代声明与承继追溯）、`HR-004`（替代追溯）、`NT-001`、`NT-002`、`NT-004`、`NT-008`（均为 2026-11-15 替代生效前的历史通知）。
- **现行规范性引用（已全部修复，18 份）**：`LC-001`、`AT-001`、`AT-003`、`AT-005`、`AT-006`、`AT-007`、`AT-008`、`DEP-002`、`HR-002`、`HR-003`、`HR-005`、`HR-006`、`HR-007`、`HR-008`、`ORG-001`、`ORG-002`、`ORG-006`、`NT-006`（附则）。
- **无法确定**：`0` 份。

## F01–F06 逐项修订说明

| 缺陷 | 原问题 | V0.3 修订内容 | 涉及文件 |
|---|---|---|---|
| **F01** | `HR-004 §2.2`（1 天以上）与 `LC-001 §2.2`（3 天以上）病假证明要求冲突 | 以 `LC-001` 为统一依据，将 `HR-004 §2.2` 同步为「病假 3 天以上（含 3 天）须提供医院诊断证明」，明确 `HR-004` 与现行 `LC-001` 配套关系，重算 `manifest.jsonl` SHA-256 | `HR-004.md`, `LC-001.md`, `manifest.jsonl` |
| **F02** | `HR-004 §3.1`（提前 1 天）与 `LC-001 §2.1`（提前 2 天）事假提前申请时间冲突，且 `HR-004` 保留陈旧 `HR-001` 现行引用 | 统一为「提前 2 个工作日」，更新 `HR-004 §1.1/§2.4/§3.1/§6/附则` 引用现行 `LC-001` | `HR-004.md`, `manifest.jsonl` |
| **F03** | `LC-001 §3.2`「请假 3 天以上」措辞歧义，易误把 3 天整划入人事复核 | 将 `LC-001 §3.2` 明确为「请假超过 3 天（不含 3 天）的，由部门主管初审、人事部复核」，同步 `§3.4`、`EV-033` 与 `DEV-Q01` | `LC-001.md`, `evidence_registry.jsonl`, `gold/dev.jsonl` |
| **F04** | `DEV-Q12`（`HR-004 §2.1` 重复审批流）与 `DEV-Q13`（`LC-003 §3.6` 与 `AT-001 §3.6` 均含 D-010）存在单文档可答风险 | `HR-004 §2.1` 剥离重复审批流并指向 `LC-001`，保留 `§2.3` 工资计发；`LC-003 §3.6` 仅写重算流程并引用 `AT-001`，`AT-001 §3.6` 保留 `D-010` 正式依据并将 `AT-002` 更新为现行 `LC-003`；同步 `EV-036`、`EV-041` 与 `DEV-Q13` | `HR-004.md`, `LC-003.md`, `AT-001.md`, `evidence_registry.jsonl`, `gold/dev.jsonl` |
| **F05** | `DEV-Q15` 遗漏外出地点且未区分普通外出与紧急外出 | 修订 `DEV-Q15` 题干与 `gold/dev.jsonl` 覆盖普通外出（事由/地点/预计返回时间）与紧急外出（1 个工作日内补办、说明紧急原因、部门主管核实），新增 `EV-043`（`AT-007 §5.1`） | `questions/dev.jsonl`, `gold/dev.jsonl`, `evidence_registry.jsonl`, `DEV_SET_COVERAGE.md` |
| **F06** | `NT-003`、`NT-006` 时效元数据与有效区间定义不充分 | `NT-003` `expiry_date` 设为 `2026-08-31`（9 月 1 日起不再适用）；`NT-006` `effective_date` 设为发布日 `2026-12-01`、`expiry_date` 设为 `2026-12-18`（含）；统一 `publish_date`/`effective_date`/`expiry_date` 闭区间 `effective_date ≤ as_of ≤ expiry_date`，保留 `status` 三态枚举并更新脚本边界验证 | `NT-003.md`, `NT-006.md`, `manifest.jsonl`, `DOCUMENT_INDEX.md`, `validate_dataset.py` |
