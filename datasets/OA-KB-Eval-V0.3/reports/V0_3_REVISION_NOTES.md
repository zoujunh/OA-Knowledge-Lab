# OA-KB-Eval V0.3 修订说明（F01–F06）

- **日期**：`2026-12-06`
- **修订执行**：Antigravity Pro（P01-03）
- **输入基线**：`datasets/OA-KB-Eval-V0.2`（Tree SHA `a5de7a592c124254983eea10c10e7ad4b675fe33`，原件未修改）
- **状态**：**候选版本（Candidate）**，待 ChatGPT 独立审查与负责人验收

## F01–F06 逐项修订说明

| 缺陷 | 原问题 | V0.3 修订内容 | 涉及文件 |
|---|---|---|---|
| **F01** | `HR-004 §2.2`（1 天以上）与 `LC-001 §2.2`（3 天以上）病假证明要求冲突 | 以 `LC-001` 为统一依据，将 `HR-004 §2.2` 同步为「病假 3 天以上（含 3 天）须提供医院诊断证明」，明确 `HR-004` 与现行 `LC-001` 配套关系，重算 `manifest.jsonl` SHA-256 | `HR-004.md`, `LC-001.md`, `manifest.jsonl` |
| **F02** | `HR-004 §3.1`（提前 1 天）与 `LC-001 §2.1`（提前 2 天）事假提前申请时间冲突，且 `HR-004` 保留陈旧 `HR-001` 现行引用 | 统一为「提前 2 个工作日」，更新 `HR-004 §1.1/§2.4/§3.1/§6/附则` 引用现行 `LC-001` | `HR-004.md`, `manifest.jsonl` |
| **F03** | `LC-001 §3.2`「请假 3 天以上」措辞歧义，易误把 3 天整划入人事复核 | 将 `LC-001 §3.2` 明确为「请假超过 3 天（不含 3 天）的，由部门主管初审、人事部复核」，同步 `§3.4`、`EV-033` 与 `DEV-Q01` | `LC-001.md`, `evidence_registry.jsonl`, `gold/dev.jsonl` |
| **F04** | `DEV-Q12`（`HR-004 §2.1` 重复审批流）与 `DEV-Q13`（`LC-003 §3.6` 与 `AT-001 §3.6` 均含 D-010）存在单文档可答风险 | `HR-004 §2.1` 剥离重复审批流并指向 `LC-001`，保留 `§2.3` 工资计发；`LC-003 §3.6` 仅写重算流程并引用 `AT-001`，`AT-001 §3.6` 保留 `D-010` 正式依据并将 `AT-002` 更新为现行 `LC-003`；同步 `EV-036`、`EV-041` 与 `DEV-Q13` | `HR-004.md`, `LC-003.md`, `AT-001.md`, `evidence_registry.jsonl`, `gold/dev.jsonl` |
| **F05** | `DEV-Q15` 遗漏外出地点且未区分普通外出与紧急外出 | 修订 `DEV-Q15` 题干与 `gold/dev.jsonl` 覆盖普通外出（事由/地点/预计返回时间）与紧急外出（1 个工作日内补办、说明紧急原因、部门主管核实），新增 `EV-043`（`AT-007 §5.1`） | `questions/dev.jsonl`, `gold/dev.jsonl`, `evidence_registry.jsonl`, `DEV_SET_COVERAGE.md` |
| **F06** | `NT-003`、`NT-006` 时效元数据与有效区间定义不充分 | `NT-003` `expiry_date` 设为 `2026-08-31`（9 月 1 日起不再适用）；`NT-006` `effective_date` 设为发布日 `2026-12-01`、`expiry_date` 设为 `2026-12-18`（含）；统一 `publish_date`/`effective_date`/`expiry_date` 闭区间 `effective_date ≤ as_of ≤ expiry_date`，保留 `status` 三态枚举并更新脚本边界验证 | `NT-003.md`, `NT-006.md`, `manifest.jsonl`, `DOCUMENT_INDEX.md`, `validate_dataset.py` |
