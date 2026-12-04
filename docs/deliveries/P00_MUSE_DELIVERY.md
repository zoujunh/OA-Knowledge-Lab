# P00-03B｜绘梨衣 GitHub 交付报告

- [绘梨衣/Muse] [P00-03B] [审查对象：OA-KB-Eval V0.1，基线 7586b37e62fb4ad47b396c1fcca775238c3aeadd；审查报告 ad2581275fc2da9b33825238f3e53e52a803affc]
- 执行成员：绘梨衣（Muse）
- 仓库：https://github.com/zoujunh/OA-Knowledge-Lab（独立私有实验仓库，非正式 OA 工程）
- 任务分支：research/muse-delivery（从基线 7586b37e62fb4ad47b396c1fcca775238c3aeadd 建，main 未动、未合并）
- 输入基线 SHA：7586b37e62fb4ad47b396c1fcca775238c3aeadd（已核验 main 头部一致）
- 强制读取：AGENTS.md、docs/AI_GITHUB_COLLABORATION_PROTOCOL.md、docs/PROJECT_STATUS.md、docs/DECISIONS.md（均于基线版本读取）；ChatGPT 独立审查 docs/reviews/MUSE_003_INDEPENDENT_REVIEW.md（research/chatgpt-archive，ad2581275fc2da9b33825238f3e53e52a803affc）；R07 交叉审查 docs/reviews/MUSE_002_R07_CROSS_REVIEW.md；R08 总体架构 docs/research/OA_AI_R08_MVP_ARCHITECTURE_PROPOSAL.md（同上审查分支）。
- 授权范围：P00-03B 指定任务分支创建、非破坏性提交、推送及远端核验；不合并 main、不做正式业务开发、数据库操作、大型模型安装、不改正式 OA 基线。

## 提交记录（远端已核验）

| 提交 | 内容 |
|---|---|
| e126ab5d2df3dbd2fe9e39dbccfe2d673ea596eb | 历史资料归档：MUSE-001、MUSE-002 文本原件 |
| 60f9f97297fe54b6967f7043530e93bff057c5dd | MUSE-003 V0.1 原件（解压后实际文件，55 个文本文件） |
| ec48220fbda09f7ca57de9451184ee38ccb458ac | MUSE-003 V0.2 修订版（58 个文本文件） |
| （本报告提交 SHA 见最终回执） | 两份交付报告（docs/deliveries/P00_MUSE_DELIVERY.md、MUSE_003_V0.2_DELIVERY.md） |

## 历史资料归档清单

- docs/research/muse-001/MUSE_ENVIRONMENT_CAPABILITY_REPORT.md、MUSE_INITIAL_DELIVERY_REPORT.md（原件，未改写）
- docs/research/muse-002/MUSE_EVALUATION_METRICS_REFERENCE.md、MUSE_EXPERIMENT_DESIGN_RECOMMENDATIONS.md、MUSE_RAG_EVALUATION_RESEARCH.md（原件，未改写）
- 各目录 README.md 为本次归档新增的来源说明，非原件。
- 可共享性检查：grep 检查五份 Markdown，无凭据、Token、密钥、个人画像、私人 Wiki 或真实个人身份信息；"token" 出现均为技术术语。

## 未能推送的二进制文件（诚实记录）

以下原件因 Muse GitHub 通道仅支持 UTF-8 文本快照而未能推送，绝不声称已推送：

| 文件 | 大小 | 原因 |
|---|---|---|
| docs/research/muse-001/llm-wiki-original-files.zip | 22,382 字节 | push-files 校验拒收非 UTF-8 内容；create_or_update_file 只接受文本内容（服务端再 base64 编码），无法保真传输二进制 |
| docs/research/muse-001/oa-llm-wiki-plan.docx | 433,743 字节，MD5 b0b4ce3db3cbaf5c6d8feb267acea811 | 同上；push-files 实际报错：`snapshot file docs/research/muse-001/oa-llm-wiki-plan.docx is not UTF-8: invalid utf-8 sequence of 1 bytes from index 10`，整批快照被拒、无文件写入，随后去掉二进制重推成功 |
| datasets/OA-KB-Eval-V0.1.zip（OA-KB-Eval-V0.1.zip，127,808 字节） | 127,808 字节 | 同上；V0.1 解压后的 55 个实际文件已全部推送，ZIP 本身未推送 |

上述文件仍在本地工作区（muse-team-delivery-001/、muse-team-delivery-003/），可由负责人另行中转；LLM Wiki 原始文件内容已在 zip 内，zip 未进仓库不影响文本归档的阅读。

## V0.2 修订版

- 路径：datasets/OA-KB-Eval-V0.2/（58 个文本文件：40 份文档、20 道开发题、42 条证据、33 项检查的验证脚本）
- 提交 SHA：ec48220fbda09f7ca57de9451184ee38ccb458ac（远端 list_commits 核验，V0_2_REVISION_NOTES.md 回读确认）
- 逐项回应见 MUSE_003_V0.2_DELIVERY.md；V0.1 原件未动（本地 diff 核对，55 个文件与推送前基线一致）。

## V0.1 原件

- 路径：datasets/OA-KB-Eval-V0.1/（55 个文本文件：40 份语料、元数据、证据、问题、gold、脚本、报告）
- 提交 SHA：60f9f97297fe54b6967f7043530e93bff057c5dd（远端 list_commits 核验，manifest.jsonl 与 LC-004.md 回读确认）
- 原件未修改；V0.2 修订在 datasets/OA-KB-Eval-V0.2/ 中进行（见 MUSE_003_V0.2_DELIVERY.md）。

## 未解决问题与等待审查状态

- 二进制原件（见上表）未能经 GitHub 通道推送，需负责人决定是否另行中转。
- V0.2 待 ChatGPT 按固定 SHA 复审；本数据集为候选版本，未经独立审查及负责人批准，不得作为 MVP 实验输入。
- 历史查询（as_of）能力尚未经 P01 冻结，V0.2 中仅为候选契约标注（见 V0.2 交付报告）。
