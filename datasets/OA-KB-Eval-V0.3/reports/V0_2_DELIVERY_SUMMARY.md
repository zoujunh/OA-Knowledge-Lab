# OA-KB-Eval V0.2 交付说明（V0_2_DELIVERY_SUMMARY）

任务编号：MUSE-003（V0.2 修订）
修订方：MUSE-003（绘梨衣）
交付日期：2026-12-05
审查依据：ChatGPT 独立审查报告（审查对象：OA-KB-Eval V0.1，审查 SHA ad2581275fc2da9b33825238f3e53e52a803affc）

## 交付内容

- 数据集目录：`~/workspace/goals/oa-proposal-defense/files/muse-team-delivery-003/OA-KB-Eval-V0.2/`
- 结构与 V0.1 一致（corpus / metadata / evidence / questions / gold / scripts / reports），40 份文档、20 道开发题、题型分布不变。
- V0.1 原件目录未改动（55 个文件经 SHA-256 核对与修订前基线完全一致）。
- 未推送 GitHub（推送由负责人负责）；未生成正式测试集；未编译 Wiki。

## P1/P2 是否全部回应

全部回应。P1-01～P1-06、P2-01～P2-03 共 9 项均有修订动作、改动文件与验证方式，逐项回应表见 `reports/V0_2_REVISION_NOTES.md` 第 1–2 节。

## 验证命令与结果

在 OA-KB-Eval-V0.2 目录下执行：

```bash
python3 scripts/validate_dataset.py --output reports/validation-results.json
```

验证脚本由 V0.1 的 23 项增至 33 项（新增 10 项审查对应检查），实际运行三次：

| 运行 | 结果 | 说明 |
|---|---|---|
| 第一次（新脚本对未修订内容） | 通过 25 / 失败 8 / 警告 0 | 原始结果见 `reports/validation-run1-first.json`；失败项为 principal-complete、evidence-roles、superseded-evidence、gold-readable、assertion-evidence-map、cross-doc-real、coverage-consistency、rejected-gloss |
| 第二次（修订完成、覆盖表更新前） | 通过 32 / 失败 1 / 警告 0 | 仅 coverage-consistency 失败（覆盖表标记未更新） |
| 第三次（最终） | **通过 33 / 失败 0 / 警告 0** | 原始结果见 `reports/validation-results.json` |

另用最终版脚本对一份未修订的 V0.1 原始副本重跑，得到与第一次运行完全相同的 25 通过 / 8 失败，确认首次运行记录与最终版脚本一致。

## 主要改动摘要

- 语料：22 份文档有改动（REJECTED 译法统一为“已驳回”；11 处“正式制度”→“本公司制度”；LC-001/LC-003/LC-004/ORG-002 补记承继原文与语义说明）；总字符 66,242 → 67,328。
- 开发集：20 道题全部补齐提问主体/as_of/查询类型；DEV-Q12～Q15 改题为真正跨文档题；DEV-Q17 的 gold 改用可读证据；DEV-Q11 删除单条替代证据；DEV-Q18/Q20 补齐缺失证据。
- 证据：31 条 → 42 条（新增 EV-032～EV-042），全部字符偏移由程序重算；直接引用 33 条、间接 0 条、预留 9 条。
- 覆盖：覆盖文档仍 16 份（AT-007/ORG-002 进入，AT-002/DEP-002 退出）；预留文档仍 24 份。

## 已知剩余问题

1. NT-003 自动失效的状态建模（是否引入 expired 状态由 P01 决定）。
2. HR-004 第 2.1 条的陈旧交叉引用（“与 HR-001 一致”，未改动，不进入任何 gold）。
3. LC-004 转述的《技术部加班调休补充说明》原文未收入语料库；后续须以专项场景独立验证。
4. DEV-Q13 的工作日假设已在题干中明示，正式命题时仍应复核。
5. 历史查询是否纳入首轮实验由 P01 决定；未运行 Embedding/检索实验。
6. 本数据集仍为候选版本，须负责人批准后方可作为 MVP 实验输入。
