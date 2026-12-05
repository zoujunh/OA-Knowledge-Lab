# OA Knowledge Lab

独立私有实验仓库 `OA-Knowledge-Lab`，用于 **OA Knowledge Lab** 的 AI 专项研究、原型验证、模拟语料、实验证据与多 AI 协作交付。研究编号实际从 `R02` 开始，已归档 `R02–R08`，后续研究包含 `R09`；另覆盖 `MUSE` 系列任务与 `P00–P04`。

## 项目范围与边界

- **独立实验边界**：本仓库仅用于 Knowledge Lab 专项研究与独立 MVP 验证，完全独立于正式 OA 仓库与正式 OA 数据库。
- **阶段推进规则**：P00 最终归档核验完成后进入 `P01` 开发准备阶段；`P02` 应在 `P01` 开发准备、技术契约及任务规格完成并经负责人批准后启动。
- **正式 OA 约束不变**：正式 OA 任务书、V2.0 基线、既有决策及 `D-002` 的正式 OA 推送限制继续有效，不因本仓库建立而改变。
- **当前授权限制**：P00-05 统一归档已完成，ChatGPT 最终独立审查已提交至 `review/p00-final-handover`；P00 整体验收仍待负责人最终确认。**未授权**安装模型、操作数据库、P02 业务开发或修改正式 OA 工程。

## 当前阶段

- **当前阶段**：`P00-05` 统一归档与 ChatGPT 最终独立审查均已完成；审查报告位于 `review/p00-final-handover`，`P00` 整体验收尚待负责人最终确认
- **后续方向**：`P01` 已获准在 `P00` 最终归档核验完成后进入开发准备阶段
- **仓库地址**：`https://github.com/zoujunh/OA-Knowledge-Lab`（私有仓库，默认分支 `main`）

## 核心入口

1. **成员强制接手规则**：[AGENTS.md](AGENTS.md)
2. **多 AI GitHub 协作协议 V1.0（原件）**：[docs/AI_GITHUB_COLLABORATION_PROTOCOL.md](docs/AI_GITHUB_COLLABORATION_PROTOCOL.md)
3. **项目当前状态**：[docs/PROJECT_STATUS.md](docs/PROJECT_STATUS.md)
4. **已批准决策记录**：[docs/DECISIONS.md](docs/DECISIONS.md)
5. **P00 至 P01 交接清单**：[docs/handover/P00_TO_P01_HANDOVER.md](docs/handover/P00_TO_P01_HANDOVER.md)
6. **P00 最终统一归档交付报告**：[docs/deliveries/P00_FINAL_INTEGRATION_DELIVERY.md](docs/deliveries/P00_FINAL_INTEGRATION_DELIVERY.md)
7. **P00 仓库初始化交付报告**：[docs/deliveries/P00_REPOSITORY_INIT_DELIVERY.md](docs/deliveries/P00_REPOSITORY_INIT_DELIVERY.md)
8. **P00 最终独立审查与资料更正报告**：[docs/reviews/P00_FINAL_INDEPENDENT_REVIEW.md](docs/reviews/P00_FINAL_INDEPENDENT_REVIEW.md)

## 已归档核心资产概览

- **研究报告（`docs/research/`）**：`R02–R08` 共 7 份研究报告；负责人已确认研究从 `R02` 开始，不存在 `R01` 任务或报告，不能将其列为缺失资料。历史文件中的 `R01` 引用见最终独立审查报告的更正说明。
- **独立审查与交叉审查（`docs/reviews/`）**：`MUSE-001` 独立审查、`MUSE-002 / R07` 交叉审查、`MUSE-003` 独立审查、`P00` 最终独立审查
- **数据集（`datasets/`）**：`OA-KB-Eval-V0.1`（55 份文本文件，历史基线/负对照）与 `OA-KB-Eval-V0.2`（58 份文本文件，**候选状态**，待 P01 契约后修订 V0.3）
- **验证证据（`experiments/evidence/p00-codex/`）**：Codex 数据集复跑与结构/Java 探针验证证据（14 份文件）
- **历史二进制资料**：负责人已补交三份 MUSE 历史二进制原件并完成完整性核验；它们尚未归档到 GitHub。私人 Wiki 与个人资料不纳入共享仓库。
