# OA Knowledge Lab｜项目状态总览

- **更新时间**：2026-12-12
- **所属仓库**：`https://github.com/zoujunh/OA-Knowledge-Lab`（公开；经 `L-037 D-A04-04` 由负责人主动公开以支持 Muse 实时读取，正式 OA 仍严格保密隔离）
- **当前阶段**：**M1（系统基础设施联合验收）已正式验收（L-040，`OWNER ACCEPTED`），`A-03.1` 为 `OWNER ACCEPTED`，P02 顶层已验收维持 `5/29`；已批准进入 `A-05.1` 与 `B-01` 准备阶段（`PREPARATION AUTHORIZED / IMPLEMENTATION NOT AUTHORIZED`），`A-03.2`/`A-05.2` 未授权，正式发布安全门禁保持 `CLOSED`。详见文末 L-040 最新状态区。**
- **协议状态**：《OA Knowledge Lab 多 AI GitHub 协作协议》V1.0 已由负责人于 `2026-12-05` 正式批准生效。
- **P01-04 任务分支**：`docs/p01-04-implementation-spec`（基于 main `6e50bbcc2002dd9b3abd046b39093d3cbe6af429` 创建）。
- **PR #2 集成记录**：已合入本任务分支，merge commit `ee70b57a8c3d192befe7676e2c0c728fa42ec506`；PR head `93c524f2cc63b30640b89fccd8af60a9abc0ac7a`。
- **PR #4 集成记录**：WP-05 V0.2 R3 已由负责人验收并合入本任务分支，merge commit `dc6627599af8ccc4ca981c78d2f384a1fe247400`；PR head `c590467f0f7d22d2a1bdb1d2d229b60c9954b0c9`；未合并 main。
- **授权依据**：决策 `L-011`；任务书 `docs/tasks/P01-04_IMPLEMENTATION_SPEC.md`。

## P00 阶段里程碑状态

| 任务编号 | 内容 | 当前状态 | 基线 / 备注 |
|---|---|---|---|
| `P00-01` | 协作协议 V1.0 审批 | 已批准 | 2026-12-05 负责人正式批准生效 |
| `P00-02` | 私有仓库初始化与独立核验 | 独立核验通过 | `main` 初始基线 `7586b37e62fb4ad47b396c1fcca775238c3aeadd` |
| `P00-03A` | ChatGPT 研究与审查归档 | 已完成 | 分支 `research/chatgpt-archive`（`ad2581275fc2da9b33825238f3e53e52a803affc`），10 份报告已合入 `main` |
| `P00-03B` | 绘梨衣研究与数据集交付 | 已完成 | 分支 `research/muse-delivery`（`4450e0a20361eda7aba14d7110e9a324ac91f240`），122 份文件已合入 `main` |
| `P00-04` | Codex 数据集协作验证 | 验证通过 | 分支 `verify/codex-dataset`（`71c800e1cc4c37fd21c024d23549731d0c80bb54`），15 份文件已合入 `main` |
| `P00-05` | 统一归档与阶段收尾 | 独立核验及负责人最终验收通过 | 固定验收基线 `6e50bbcc2002dd9b3abd046b39093d3cbe6af429`；147/147 来源文件 Blob 一致，三个来源提交均为祖先；见 `docs/acceptance/P00_FINAL_ACCEPTANCE.md` |

## 研究、数据集与后续阶段状态

| 编号 / 范围 | 当前状态 | 说明与边界 |
|---|---|---|
| `R01` | 独立研究报告原件暂未找到 | 不得重写冒充历史原件 |
| `R02–R07` | 已归档 | 7 份中的 6 份（`R02–R07`）原件已归档至 `docs/research/` |
| `R08`（`R08-01～05`） | `R08-01～04` 已批准研究范围；`R08-05` 研究优先 | `OA_AI_R08_MVP_ARCHITECTURE_PROPOSAL.md` 已归档；不构成正式技术选型或 `P02` 授权 |
| `R09` | 待推进 | 待 P02 原型实现、P03 实际实验与 P04 原型验收后形成研究结论 |
| `MUSE-001` / `MUSE-002` | 历史文本资料已归档 | 7 份文本文件已归档至 `docs/research/muse-001/`、`muse-002/`；3 个历史二进制文件未归档，不阻塞当前研究 |
| `OA-KB-Eval V0.1` | 历史交付原件保留 | `datasets/OA-KB-Eval-V0.1/`（55 份文本文件）保持原样，用于负对照 |
| `OA-KB-Eval V0.2` | **候选状态**（未冻结） | `datasets/OA-KB-Eval-V0.2/`（58 份文本文件）保持候选状态，历史缺陷移交 P01；不作为当前 P01-03 验收基线 |
| `OA-KB-Eval V0.3-R2` | **负责人验收通过并关闭（2026-12-06）** | 分支 `fix/p01-03-v03-r2`；负责人接受提交 `8120745c11c132034f3c2075398b558f92d0aac0`；两个边界问题保留为负责人接受的残余风险，未宣称已修复 |
| `P01`（开发准备） | 已获准进入开发准备；P01-01 与 P01-02 任务已准备 | **不代表**安装模型、操作数据库或正式开发已授权；待交接事项见 `docs/handover/P00_TO_P01_HANDOVER.md` |
| `P02`（业务开发） | **负责人已授权（2026-12-08，L-022）** | 范围限 OA Knowledge Lab；按 WP-07 V0.3-R2 执行 P02a/b/c；当前仅 A-00 获准立即启动；G0-05～G0-12 按任务专项适用 |
| 正式 OA 仓库与数据库 | 未触及 | 正式 OA 任务书、V2.0 基线及既有决策（含 `D-002`）保持不变 |

## 成员连接与权限核验状态

| 成员 | 角色 | GitHub 读写验证状态 | 备注 |
|---|---|---|---|
| Antigravity Pro | 仓库初始化与协调、前端、集成、交付管理 | **实际读取及文本写入能力已验证** | 已完成 `P00-02` 初始化与 `P00-05` 非破坏性统一归档 |
| ChatGPT（01/02/03/04） | 研究/规范/总控/独立审查 | **实际读取及文本写入能力已验证** | 已完成 `P00-02` 核验与 `P00-03A`（`research/chatgpt-archive`）提交；`P00-05` 最终独立核验通过 |
| Codex Plus | 后端/数据库设计/算法/自动化测试 | **实际读取及文本写入能力已验证** | 已完成 `P00-04`（`verify/codex-dataset`）数据集验证与证据提交 |
| 绘梨衣（Muse） | 独立研究/模拟语料/实验统计/辅助工具 | **实际读取及文本写入能力已验证** | 已完成 `P00-03B`（`research/muse-delivery`）文本与数据集交付；3 个历史二进制文件未推送 |

## P01 首批任务

| 任务 | 成员 | 状态 |
|---|---|---|
| [P01-01](https://github.com/zoujunh/OA-Knowledge-Lab/blob/49131a88e4494b1aa25cdf98d91163b1aa735a45/docs/tasks/P01-01_ENV_CHECK.md) | Antigravity | 任务已准备，负责人触发后执行只读环境核验 |
| [P01-02](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/tasks/P01-02_MVP_CONTRACT.md) | ChatGPT（技术契约审查与监督） | V0.2.7 已由负责人批准冻结；固定 HEAD `0bc14643f50d946971715ecdc9349a59d7d65605`；W/RACE 测试未执行 |
| P01-03 | Muse、Codex、ChatGPT | **V0.3-R2 已由负责人验收通过并关闭（2026-12-06）**；接受提交 `8120745c11c132034f3c2075398b558f92d0aac0` |
| P01-04 | ChatGPT、Codex、Antigravity、负责人 | **已批准启动 WP-01～WP-09 规格编制；WP-02 V0.2 R1 已验收；WP-03 V0.3 已采用；WP-04 V0.2-R1 已验收并关闭；WP-05 V0.2 R3 已由负责人验收并关闭；WP-06 V0.1 已审查并要求修订，V0.4 已由负责人正式验收并关闭（2026-12-07）；按负责人决定不再要求 Codex 对 V0.4 追加复核**；WP-01 待 P01-04 整体审查；WP-07 V0.3-R2 已由负责人于 2026-12-07 正式验收并关闭，V0.3/V0.3-R1 历史原件及审查报告保留；WP-08 V0.2 已由 ChatGPT（03）独立复审（PASS WITH CONDITIONS）并经负责人于 2026-12-07 正式验收关闭；WP-09 V0.2 已由 ChatGPT（03）独立复审（PASS WITH CONDITIONS）并经负责人于 2026-12-07 正式验收关闭；P2-12/G0-12 仍 PENDING；具体角色/权限候选仍待逐项裁定；分支 `docs/p01-04-implementation-spec`；不授权 P02 |
| P01-05 | ChatGPT（总控/独立审查）、Codex、Antigravity、负责人 | **PASS WITH CONDITIONS；负责人于 2026-12-08 正式验收，见 L-021** |


## P01 阶段状态

| 任务 | 状态 | 备注 |
|---|---|---|
| P01-01 环境只读核验 | 负责人验收通过（2026-12-05） | Antigravity 报告与四份原始证据已独立审查；不代表模型推理、数据库连接或构建已验证 |
| P01-02 MVP 技术契约 | **V0.2.7 已由负责人批准冻结（2026-12-06）** | 固定 HEAD `0bc14643f50d946971715ecdc9349a59d7d65605`；第九轮 03 审查 B｜PASS WITH CONDITIONS；W01–W12、RACE-01～17 未执行；RACE-15-D 为非阻断待补充测试项。冻结决议见 `docs/acceptance/P01_02_V0.2.7_FREEZE_APPROVAL.md` |
| P01-03 V0.3-R2 数据集修订 | **负责人验收通过并关闭（2026-12-06）** | 接受分支 `fix/p01-03-v03-r2` @ `8120745c11c132034f3c2075398b558f92d0aac0`；两个边界问题作为负责人接受的残余风险保留，不视为已修复 |
| P01-04 实施规格 | **规格编制进行中；WP-02 已验收；WP-03 V0.3 已采用；WP-04 V0.2-R1 已验收并关闭；WP-05 V0.2 R3 已验收并关闭；WP-06 V0.4 已由负责人正式验收并关闭；WP-07 V0.3-R2 已由负责人正式验收并关闭（2026-12-07）；WP-08 V0.2 已正式验收关闭（2026-12-07）；WP-09 V0.2 已正式验收关闭（2026-12-07；ChatGPT 独立复审 PASS WITH CONDITIONS）** | WP-05 规格文件 `docs/design/P01_MODEL_RUNTIME_JCS_SPEC_V0.2.md`；P1-02 后端实际 Token 输入证据边界作为负责人接受的残余风险保留；Java/Node/Python 生产适配器、真实 JCS/StrictJsonPrevalidator 集成、模型推理、数据库及性能测试均 Not Run；不授权模型安装/下载/运行、外部/付费 API、数据库操作或代码开发；分支 `docs/p01-04-implementation-spec` |
| P01-05 整体审查与开发审批 | **文档审查完成；PASS WITH CONDITIONS，待负责人验收** | 整体审查、有效规格索引、开发门禁登记和交付报告已形成；P01-04 整体验收及 P02 授权仍未完成 |

P01-01 原始交付：`verify/p01-env` @ `49131a88e4494b1aa25cdf98d91163b1aa735a45`。P01-02 V0.2.7 技术契约已冻结；W01–W12、RACE-01～RACE-17 尚未执行，RACE-15-D 为非阻断补充项。P01-03 V0.3-R2 已由负责人验收通过。P01-04 仅授权规格编制；模型安装、付费调用、DDL/DML、代码开发、P02、正式 OA 变更均未授权。

## P01-04 工作包进度

| 工作包 | 内容 | 当前状态 | 交付物 |
|---|---|---|---|
| WP-01 | 总体模块与实施边界 | **V0.2 P01-05 定向一致性修订候选已提交，V0.1 原件保留；待负责人验收** | [V0.2 架构候选](design/P01_MVP_MODULE_ARCHITECTURE_V0.2.md)；[V0.1 历史原件](design/P01_MVP_MODULE_ARCHITECTURE_V0.1.md) |
| WP-02 | 物理数据模型与 DDL 规格 | **V0.2 R1 已由负责人验收通过，并经 PR #2 合入 P01-04 分支** | [P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md](design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md)；merge commit `ee70b57a8c3d192befe7676e2c0c728fa42ec506` |
| WP-03 | API-01～API-21 实施矩阵 | **V0.3 已由负责人确认采用并结束（2026-12-07）** | [P01_API_IMPLEMENTATION_MATRIX_V0.3.md](contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md)；固定采用 Commit `3ff1a4fdbfdc9068a4e97ed63ea7ecb22ce2072a` |
| WP-04 | Capability 与角色映射候选 | **V0.2-R1 候选规格已通过 ChatGPT 第二轮独立复审（PASS WITH CONDITIONS），负责人验收通过并关闭（2026-12-07）** | [V0.2-R1 候选规格](design/P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.2-R1.md)、[定向修订报告](reviews/WP-04_V0.2-R1_REVISION_DELIVERY_REPORT.md)、[ChatGPT 第二轮独立复审](reviews/WP-04_CHATGPT_INDEPENDENT_REVIEW_V0.2-R1.md)；接受候选规格提交 `2331db428feeeac110e561bad0d5edc97f7deec8`；具体角色/权限方案仍待逐项裁定，62 项测试均 Not Run |
| WP-05 | 模型、Embedding 与 JCS 运行规格 | **V0.2 R3 已由负责人验收通过并关闭（2026-12-07）** | [P01_MODEL_RUNTIME_JCS_SPEC_V0.2.md](design/P01_MODEL_RUNTIME_JCS_SPEC_V0.2.md)；Blob `73684ebb3f42ad41f61a7e831f8c85b3cbfedfaa`；来源 Commit `c590467f0f7d22d2a1bdb1d2d229b60c9954b0c9`；PR #4 merge commit `dc6627599af8ccc4ca981c78d2f384a1fe247400`；P1-02 实际后端 Token 证据边界为负责人接受的残余风险；生产适配器及真实集成/模型/数据库/性能测试均 Not Run |
| WP-06 | Windows 环境准备与安装运行手册（仅规格） | **V0.4 已由负责人正式验收并关闭（2026-12-07）；负责人决定不再要求 Codex 追加复核** | [V0.4 正式规格](design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.4.md)；[V0.4 修订说明](reviews/WP-06_V0.4_REVISION_REPORT.md)；[ChatGPT 修订后复核](reviews/WP-06_CHATGPT_POST_REVISION_REVIEW_V0.4.md)；见 DECISIONS.md L-016。账本双对象提交、hash chain、WRITE_FROZEN 句柄门禁及 SEAL-FT-01～12 均为规格，未执行；MySQL 8.4 LTS 仅获方案方向批准，未授权真实环境操作 |
| WP-07 | P02 实施任务分解与顺序 | **V0.3-R2 正式版本已由负责人验收通过并关闭（2026-12-07）；P02 仍未授权** | [V0.3-R2 正式规格](tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md)；Commit `8d87db002cb7675b9124fe8be5081984c984de9a`；Blob `d54794c97ce5a046177bc6f4935b43ba41e987b1`；[修订说明](reviews/WP-07_V0.3-R2_REVISION_REPORT.md)；[ChatGPT 修订后规格一致性核验](reviews/WP-07_CHATGPT_POST_REVISION_REVIEW_V0.3-R2.md)；验收记录见 `DECISIONS.md` L-017；V0.3-R1 与更早版本均保留历史 |
| WP-08 | W/RACE 测试策略与验收矩阵 | **V0.2 已由负责人正式验收并关闭（2026-12-07）；ChatGPT（03）独立复审 PASS WITH CONDITIONS** | [V0.2 正式矩阵](acceptance/P01_IMPLEMENTATION_TEST_MATRIX_V0.2.md)（Blob `9b32ef5c3ab412569bd2ff558aa3a74099b9f0fd`）；[独立复审](reviews/WP-08_CHATGPT_INDEPENDENT_REVIEW_V0.2.md)；[交付报告](deliveries/WP-08_V0.2_DELIVERY.md)；[结构校验脚本](../scripts/validate_wp08_matrix.mjs)；负责人验收记录见 `docs/DECISIONS.md` L-018。真实 MySQL、HTTP、权限、并发、崩溃恢复、模型、性能与封存均 Not Run；P02 未授权 |
| WP-09 | 开发集、正式测试集及 Gold 隔离方案 | **V0.2 已由负责人正式验收并关闭（2026-12-07；ChatGPT 独立复审 PASS WITH CONDITIONS）** | [V0.2 隔离规格](design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.2.md) · [未决决策](reviews/WP-09_OPEN_DECISIONS_AND_RISKS_V0.2.md) · [交付报告](deliveries/WP-09_V0.2_DELIVERY.md) · [V0.1 原件](design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.1.md)。P2-12/G0-12 PENDING；正式 Gold 未访问，验收用例均 Not Run |

## P01-04 当前授权与禁止事项

- 已授权：WP-01～WP-09 规格编制；文档、候选设计、任务分解、测试计划与独立审查；仅在 `docs/p01-04-implementation-spec` 分支提交。
- 未授权：P02 业务代码开发、软件安装、系统环境变量修改、模型下载/运行、数据库连接/DDL/DML、外部/付费 API 请求、修改正式 OA 工程或数据库、修改 P01-02 冻结文件、修改 P01-03 V0.3/Gold/Manifest、合并 `main`。
- WP-04 V0.2-R1 验收仅代表候选规格文档工作包交付被接受；D01A、D01B、D02、D03、D04、D05、D07A、D07B、D08 的具体候选方案仍待负责人逐项裁定，不得据此发放 capability。
- WP-04 的 P04-A01～P04-A62 均为测试规格，状态全部 Not Run；本次验收不代表数据库、HTTP、并发或真实权限测试通过。
- WP-05 V0.2 R3 已由负责人接受为正式规格工作包交付；其中模型/JCS 运行配置仍按规格中明确的候选、待决与批准边界管理，不因文档验收而自动批准所有模型或运行参数。
- WP-05 验收不授权安装/下载/运行模型、调用 Ollama、外部/付费 API、数据库连接/DDL/DML、P02 代码开发或真实测试。P1-02 后端实际 Token 输入证据边界已由负责人作为残余风险接受；生产适配器、真实回执和集成测试仍 Not Run。
- WP-05 正式规格文件：`docs/design/P01_MODEL_RUNTIME_JCS_SPEC_V0.2.md`；Blob `73684ebb3f42ad41f61a7e831f8c85b3cbfedfaa`；负责人验收记录见 `docs/DECISIONS.md` L-014。
- 负责人验收记录见 `docs/DECISIONS.md` L-013；独立复审报告见 `docs/reviews/WP-04_CHATGPT_INDEPENDENT_REVIEW_V0.2-R1.md`。
- 当前已进入 P01-05 整体审查与开发审批准备阶段；P01-04/P01-05 整体成果仍须负责人正式验收。WP-01 V0.2 仍为候选修订，第二轮独立复核完成前不标记为验收通过；P02 仍须单独取得 G0-03 明确授权。


### WP-09 验收记录

- **负责人验收状态**：正式接受 WP-09 V0.2 文档交付并关闭本工作包（2026-12-07）。
- **独立复审结论**：ChatGPT 独立技术复审 **PASS WITH CONDITIONS**；审查对象为分支 `docs/p01-04-implementation-spec` @ `1ed2f82cadaeb1c8c727586c9658b81a499a4165`。
- **接受对象**：`docs/design/P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.2.md`，Blob `339baedc6e41b15f5f88a7f90f295680cb3b5222`；配套交付、修订追踪、未决登记及自检文件均以该提交为固定验收基线。
- **验收边界**：仅接受规格文档交付；WP09-01～16 组件级与隔离端到端测试仍 Not Run；未读取真实 Gold/正式锁定题，未探测真实 Vault。
- **继续保持待决**：P2-12/G0-12、P2-12-A～F、WP09-S01～S05、WP09-D01～D05、CR-09-01～04 均不因本次验收而批准或解除。
- **明确边界**：不授权 P02、正式评测、Gold/Vault 访问、数据库/DDL/DML、模型安装或运行、外部/付费 API、正式数据传输、代码开发或合并 `main`。P01-04 整体验收及 P01-05 仍按原关口执行。


## P01-05 整体审查与开发审批准备（2026-12-08）

- **审查基线**：`docs/p01-04-implementation-spec` @ 09ad6d1016ee9aeac2d1350d1d5f13e92c1d2c98`。
- **P01-02 冻结基线**：`docs/p01-02-contract-v09` @ 0bc14643f50d946971715ecdc9349a59d7d65605`，本轮未修改。
- **P01-03 接受基线**：`fix/p01-03-v03-r2` @ 8120745c11c132034f3c2075398b558f92d0aac0`，本轮未修改。
- **WP-01**：新增 V0.2 定向一致性修订候选，修正 API-12/QueryRun 责任表述、正式 Gold 评分隔离边界和过时工作包风险清单；V0.1 原件保留。
- **WP-02～WP-09**：按当前有效规格与 L-012～L-019 负责人记录建立版本索引；历史文件头部的 Candidate/Not Approved 等陈旧状态不覆盖负责人验收记录，具体技术选项仍按原规格待决。
- **整体审查结论**：PASS WITH CONDITIONS。规格层可以作为 P02 详细授权评审的输入，但不代表 P02 已获授权或任何运行测试通过。
- **未关闭门禁**：P02-G0-01～03、G0-05～10、G0-12 按 WP-07 适用规则继续执行；尤其 Release 生命周期、Raw/Manifest 生命周期投影、Scope 历史审核引用、Capability 具体映射、模型/Token 实证、MySQL/封存运行验证、Gold/Vault 方案均未自动批准。
- **Not Run**：真实数据库/DDL/DML、HTTP、W/RACE 并发、Java/Node/Python 生产集成、模型推理、真实 Token 回执、ACL/NTFS 封存、Gold/Vault 隔离、性能和正式评测。
- **P02**：未授权。不得依据本轮报告启动开发、安装、数据库或模型操作。
- **交付文件**：`docs/reviews/P01-05_OVERALL_READINESS_REVIEW.md`、`docs/design/P01-04_EFFECTIVE_SPEC_BASELINE.md`、`docs/reviews/P02_DEVELOPMENT_GATE_REGISTER.md`、`docs/deliveries/P01-05_FINAL_DELIVERY.md`。


## P01-05 第一轮验收整改（2026-12-08）

- **整改对象**：PR #5 第一轮验收意见 R1～R3。
- **R1 已修复**：WP-01 V0.2 文件首行标题统一为 V0.2；V0.1 历史原件未修改。
- **R2 已修复**：WP-01 §11 风险表统一为四列表头，所有数据行均按四列组织。
- **R3 已修复**：本文件当前阶段摘要和 P01-04/P01-05 阶段说明已更新，删除“P01-04 完成后再进入 P01-05”的过时流程描述；未将 P01-04 标记为已验收。
- **保护边界**：仅更新文档；未修改 P01-02 冻结契约、P01-03 数据集/Gold/Manifest、WP-02～WP-09 已验收规格原件、正式 OA 工程或数据库。
- **状态**：修复已提交；第二轮 GitHub 回读及静态结构复核通过（R1～R3 关闭）；仍等待负责人最终验收。P02 仍 NOT AUTHORIZED。


## P01-04 / P01-05 负责人最终验收（2026-12-08）

- **负责人决定**：正式通过 P01-04 整体规格及 P01-05 整体审查与开发审批准备交付；记录见 `docs/DECISIONS.md` L-021。
- **验收基线**：P01-05 分支 `docs/p01-05-overall-readiness-20261208` @ `8d77cd8e2f33a4604ac450dfb8e43a205357f219`；WP-01 V0.2 Blob `dd36bc0015d6469cc0a7834bfbc6d9caf1d9650b`；R1～R3 第二轮回读复核全部关闭。
- **审查条件**：P01-05 独立审查结论仍为 PASS WITH CONDITIONS；所有待决事项、Not Run 测试及残余风险继续保留，不因负责人验收而自动消失。

## P02 负责人授权（2026-12-08）

- **授权决定**：负责人明确授权 P02 MVP 原型实施，记录见 `docs/DECISIONS.md` L-022。
- **适用仓库**：仅 `zoujunh/OA-Knowledge-Lab` 独立私有实验仓库；正式 OA 工程、正式 OA 数据库和九张核心表不在授权范围。
- **授权范围**：WP-07 V0.3-R2 定义的 P02a Raw/Retrieval、P02b Wiki 生命周期/权限、P02c 最小 UI/集成。
- **责任分工**：Codex Plus 主责后端/数据库实现与自动化测试；Antigravity Pro 主责 Vue/UI/集成与交付协调；ChatGPT 负责架构监督、独立审查、测试证据核验和风险控制；负责人最终决策与验收。
- **首个获准任务**：仅 P02a/A-00 基线核验可立即启动；本状态文件当前分支为 `p02/implementation-20261208`，创建基线 `8d77cd8e2f33a4604ac450dfb8e43a205357f219`。
- **专项门禁**：G0-05～G0-12 继续按任务适用。未单独批准前，不得安装/启动软件或服务、修改环境变量/ACL/端口、连接/创建/迁移数据库、执行 DDL/DML、下载/运行模型、调用外部/付费 API、访问 Gold/Vault、启用 API-10 或开放受未决规则阻断的权限/Release 写路径。
- **Git 保护**：PR #5 保持 Draft/Open；未合并 P01-04 分支或 main。不得 force push、删除分支或重写历史。


### P02a / A-00 基线核验状态（2026-12-08）

- **任务状态**：GitHub 远端基线核验完成；记录见 `docs/implementation/P02A_BASELINE_AND_AUTHORIZATION.md`。
- **核验结果**：P01-02 冻结文件 Blob 7/7 MATCH；WP-02～WP-09 有效规格 Blob 8/8 MATCH；WP-01 V0.2 Blob 与第二轮复核一致；P01-03 接受 Commit 可回读。
- **实施分支**：`p02/implementation-20261208`。
- **下一任务**：A-01 后端工程骨架与可重复构建，尚未启动。需重新核验本地/目标环境并按 G0-05 取得精确工具链、安装/运行、路径/端口/服务操作授权。
- **限制**：本次没有访问用户本地工作区；没有进行构建、数据库、模型、HTTP 或运行测试。G0-06～G0-12 专项门禁继续有效。


### P02a / A-01 启动状态（2026-12-08）

- **授权**：L-023，负责人已批准 A-01 后端工程骨架任务。
- **当前允许**：源码与配置模板编制、分支提交、只读 Windows/JDK/Maven/Git 环境盘点。
- **当前禁止**：Maven Wrapper 首次下载、依赖下载、Maven 构建/插件执行、Spring Boot 服务启动、JDK/IDEA/Maven 安装或升级、环境变量/端口/ACL/服务变更、数据库操作。
- **执行成员**：Codex Plus 主责实现；ChatGPT 独立审查；负责人最终验收。
- **实施分支**：`p02/implementation-20261208`。
- **当前进度**：等待负责人提供脱敏只读环境盘点结果；源码实施须先核对本地工作区基线与 WP-07 A-01 文件范围。



### P02a / A-01/A-02 集中整改与独立复审状态（2026-12-08）

- **负责人授权**：集中整改方案已由负责人通过本对话明确授权，决策记录见 `docs/DECISIONS.md` L-024。该授权允许在独立整改分支实施源码、测试和文档补强；不取消 G0-05/G0-06 专项门禁。
- **PR #7（Codex 集中整改）**：Draft/Open；head `fix/p02a-consolidated-r02-r04` @ `5c8caa41ece5a2f9486222825d5d866a5387cf39`；尚未合并。
- **PR #8（ChatGPT 独立复审补强）**：Draft/Open；源代码最后一笔补强提交 `e0b76d44f51f5109fbee25e33db82093dcf822fd`；当前状态文档同步提交 `d962cbfe1a478d4e5f8ac711e0a931211c1deecc`；base 为 PR #7 head 分支，保留 PR #7 原始分支和提交历史。
- **本轮补强**：
  1. JDBC commit 成功后 Connection.close 失败使用 `TransactionCommittedCloseFailure`（committed=true），rollback 后 close 异常保留为 suppressed。
  2. replaySafe=true 且 retryAllowed=false 时，Policy 强制 maximumAttempts=1。
  3. 表 56 既有 `payload_bytes` 列采用 UTF-8 JSON 编码的 `oa-outbox-event/v1` envelope 持久化 immutableEventRef，并严格校验重复字段、尾随数据及与结构化列投影的一致性。
  4. HTTP 405/406/413/415 保留原始状态，使用传输层错误码；WP-03 冻结原件未修改。
- **当前实现状态**：源码和测试文件已修改并提交；测试源码已增加/调整，包括 Outbox 原始字节摘要篡改拒绝与 JDBC 二进制参数绑定。最新源代码/测试补强提交：`3da79652d88d23cc497a296d40efc90c9e7fe501`。Maven/JUnit、Spring Boot、CI、真实 HTTP 容器链路均未执行，不能标记为已构建或已测试。
- **仍未关闭的阻塞**：
  - P1-02 接收端持久化去重仍无安全既有落点或真实接收端实现；所有外部副作用保持关闭。
  - A-02.1 的 63 表/129 FK 仍只有静态证据；真实 MySQL 建表、约束字典核对、连接身份和恢复未执行。
  - A-02.2 的真实事务、锁竞争、死锁、未知提交和跨进程恢复仍 Not Run。
  - G0-05 环境/构建操作、G0-06 MySQL 连接/迁移/DDL/DML/备份仍按 WP-07 专项授权执行；本轮未操作本机环境或任何数据库。
- **阶段判定**：P02a/A-02 当前为 `STATIC IMPLEMENTATION + SOURCE REVIEW SUPPLEMENTED / RUNTIME VALIDATION PENDING`。不得标记为最终验收通过；A-03 不启动，直到依赖任务与适用专项门禁完成并由负责人验收。



### P02a / A-02 ChatGPT 独立复审 R2（2026-12-08）

- 本轮源码/测试补强基线：PR #7 HEAD `5c8caa41ece5a2f9486222825d5d866a5387cf39`；独立分支 `fix/p02a-chatgpt-review-r1`。
- 最新独立复审报告：`docs/reviews/P02A_CHATGPT_INDEPENDENT_REVIEW_R2.md`。
- 本轮补强：确认表 56 `payload_bytes` 为 MEDIUMBLOB；Outbox envelope 按原始字节 setBytes/getBytes 存储和 SHA-256 校验；严格 UTF-8、重复 JSON key、尾随 token、canonical Base64、MEDIUMBLOB 与物理 VARCHAR/ASCII 边界校验；Lease/Policy 参数、严格 UTF-8、时间溢出以及 JDBC Outbox claim/finish 参数边界校验。
- JDBC 业务连接改为受限代理，阻止业务仓储 commit/rollback/close/abort、会话 set* 与 unwrap；Statement/ResultSet accessor 不再泄露物理连接。新增对应测试源码。
- 恢复证据读取改为先释放 Record 锁事务，再通过独立 `VerifiedConnections` 执行 Record→Attempt `SELECT FOR UPDATE` 权威读回，第二段控制事务重新锁定并核验 current_attempt 所有权；`recordFailure` 证据读取同样移至控制事务外。已增加 JDBC 读回和证据锁边界测试源码。
- 最新本轮代码/测试提交：`448c4abb55f2c86d57429d46b7b32e9ac19e7516`；审查报告最新提交：`406c6e9a175673ea43461642d37351dbcf079c7b`。
- **验证状态**：未执行 Maven/JUnit、Spring Boot、MySQL、DDL/DML、真实并发/恢复；当前无关联 Actions run 或 combined status。不得把新增测试源码写成测试通过。
- **未关闭阻塞**：P1-02 接收端持久化去重无安全既有存储位置/真实接收端；权威读回 JDBC 适配器已实现，但 `VerifiedConnections` 尚无经 WP-06 证明的实际物理连接提供者，真实身份/重连/双连接测试仍未执行；G0-05/G0-06 仍按专项门禁执行。外部副作用保持关闭。
- 阶段判定：`SOURCE REMEDIATION ADVANCED / NOT BUILD-VERIFIED / NOT RUNTIME-VERIFIED / NOT ACCEPTED`。PR #7/#8 不合并，A-03 不启动。

### P02a / A-02 Codex 最终源码整改（2026-12-08）

- PR #8 接手基线 `e4db99763a0db571f03fbbcded9abaf39948fd4b`，本轮固定源码/测试提交 `18d5bc500fa1b448874c50157939d80749b87034`；原 PR #7 及其分支保留。详情见 [最终整改交付](deliveries/P02A_A02_CODEX_FINAL_REMEDIATION_REPORT.md)。
- A-02.1 九份迁移静态对账通过，63 表（含 7 辅助）、129 FK（59 复合）；真实 DDL、字典和部分迁移恢复均 Not Run。
- A-02.2 补强 UTF-8 事件身份/摘要、坏记录死信、租约精度、JDBC 回调隔离、每条连接指纹校验和 Record/Attempt 恢复复核；未接线物理连接，P1-02 和真实事务验收仍阻塞。
- Maven、JUnit、真实 MySQL、并发、RACE-15-D 和外部副作用均 Not Run。G0-05/G0-06 保持关闭。等待 ChatGPT 独立复审及负责人验收。A-03.1、A-03.2 均未启动。

### P02a / A-03 集中批次（2026-12-08）

- **范围与基线**：负责人授权集中排期 A-03.1、A-04、A-05.1、B-01、A-03.2。起点为 PR #8 `2483115dad6601e5011f3aa28a755b8bc6640a42`，各前置与专项门禁按 WP-07 原顺序保留。
- **A-04** 离线候选源码、JUnit 源码及 22 条字节向量已提交供复审。Node 正例复算和 .NET 摘要核对已执行；Java 构建/测试、完整三语言与生产持久化均待批准或验证。
- **A-05.1** 仅离线双字节身份校验候选；**A-03.1、B-01、A-03.2** 仅交付资料和验收准备，尚未达到正式实施条件。非空 fixture 未装载，受保护入口保持关闭。
- **风险与门禁**：负责人接受 PR #8 R1 微秒精度风险，本批未改 A-02。真实迁移、P1-02 接收端持久化、权限映射与运行门禁维持原状态，外部副作用关闭。等待 ChatGPT 独立复审及负责人决定。
- [集中交付与证据](deliveries/P02A_A03_CONSOLIDATED_DELIVERY_REPORT.md) · [未决事项](deliveries/P02A_A03_OPEN_ISSUES.md)

### P02a / PR #9 联合整改（2026-12-08）

- 基线 `083a64543b16fdabc6b6fbe1243a82b0561e75a3`；A-04 和 readiness 源码固定提交 `a09b3e2cdbeb657ea4c3775b484056903818eb65`、`1231dba28d84709d2cd2754839109e7cdf97caa5`，最终交接以 Draft PR HEAD 为准。
- 已离线编译并实际运行 101 项 JUnit，三语言 41 条向量与依赖链核对通过，九份迁移仍为静态通过。完整 Maven、真实 MySQL、非空 fixture、并发和运行验收均未执行。
- A-03.1/A-05.1 是隔离的读端口，B-01/A-03.2 是纯闭包/CAS 检查。真实迁移、P1-02、D-17、权限配置和同步事务门禁保持待决。等待独立复审及负责人验收。 [联合交付](deliveries/P02A_JOINT_REMEDIATION_REPORT.md)


## P02a / A-02.1 启动记录（2026-12-08）

- **负责人授权**：L-025；负责人明确授权 P02 全阶段及适用 G0-05/G0-06 操作，不再对既定任务步骤重复请求批准。
- **执行分支**：p02/a02-1-g0-06-authorized，从 PR #9 固定 HEAD f67d55b514c4cd4ed607c84f4fbad5368e737b44 创建；PR #9 原分支、提交和残余风险保持不变。
- **当前任务**：A-02.1《MySQL 8.4 Lab 真实迁移与物理模型验收准备及执行》；任务书见 docs/tasks/P02A_A021_MYSQL84_LAB_EXECUTION.md。
- **范围**：仅新建独立 MySQL 8.4 Lab 和 OA Knowledge Lab 数据；保护既有 MySQL81、正式 OA 工程/数据库、九张正式 OA 核心表及 Gold/Vault。
- **执行状态**：授权与任务书已记录；本次 GitHub 操作未连接用户本机、未安装服务、未连接数据库、未执行 DDL/DML。环境盘点、实例部署、迁移与真实字典验收仍待 Codex/本机执行并提供原始证据。
- **门禁解释**：L-025 不改变 WP-07 未决业务规则；G0-09/G0-10/G0-12 受阻路径、外部副作用及 API-10 继续 fail-closed。A-02.1 真实验收通过前不得启动依赖它的 A-02.2。


- **A-02.1 执行前独立静态预检**：ChatGPT 对九份迁移 SQL 完成有限文本核验：63 CREATE TABLE/63 InnoDB 声明、129 FK（59 复合）、FK 名称唯一、全部 RESTRICT、无 DROP/TRUNCATE、无关闭 FK 检查语句。详见 docs/reviews/P02A_A021_CHATGPT_PREEXECUTION_REVIEW.md。此结果不代表完整 WP-02 逐列复审或真实 MySQL 通过。

### P02a / A-02.1 执行预检与构建（2026-12-08）

- **当前状态**：L-025 有效。PR #10 Draft，接手基线 `fbbe2cd5219152fcdcc9b1eab618ce14899845bf`。G0-04、环境只读盘点、136 项 Maven 测试及静态 DDL 对账已完成。
- **真实部署阻塞**：Windows 11 Enterprise 21H2 已结束更新；当前 SCM CREATE_SERVICE 返回 Win32 5。A-01 制品未包含 MySQL 驱动或连接池，且实际连接身份接线未落实。
- **实际运行**：数据库连接、安装、服务创建、账号、九份迁移、真实结构/拒绝测试和恢复全部 Not Run。MySQL81、正式 OA 与 Gold/Vault 保持隔离，A-02.1 未验收，A-02.2 未启动。
- [A-02.1 执行交付与原始证据](deliveries/P02A_A021_FINAL_DELIVERY.md)


### P02a / A-02.1 续执行（2026-12-08）

- L-025 有效。PR #10 接手 HEAD 为 `794155352f46c487a7a401e57792f37bd5d9f393`。负责人已安装并启动 MySQL84Lab，服务注册阻塞解除。
- 新 Lab Classic/X 仍通配，防火墙配置文件停用，新旧服务共用 NetworkService，专用主体、目录 ACL 和独立 UUID 尚未核验。当前会话写配置被拒绝。真实数据库连接、迁移、字典对账、约束拒绝、真实漂移、备份恢复均为 Not Run。
- JDBC 候选离线 Maven 测试 141 项通过。厂商驱动和池版本待正式选型，尚未接入应用。A-02.1 未具备独立验收条件，A-02.2 未启动。[最新交付](deliveries/P02A_A021_FINAL_DELIVERY.md)

### P02a / A-02.1 Windows 升级后专项复核（2026-12-09）

- 实际运行版本仍为 Windows 11 Enterprise 21H2 22000.2176，已超支持期；功能版本切换未证实。MySQL81 与 MySQL84Lab 均停止。未操作旧实例。
- Lab 主机门禁继续阻断。Lab 配置未限制回环或禁用 X，防火墙配置文件停用，服务主体仍共用，SID 类型均 NONE，独立 UUID 与 ACL 不齐。
- 离线 clean verify 退出 0，141/141。真实 MySQL 连接、迁移、约束/事务和备份恢复均 Not Run。A-02.1 未恢复实库实施，A-02.2 未启动，L-025 保持适用。
- 原生隔离 Lab 是满足门禁后的优先候选。精确 Connector/J/Hikari 选型待确认。等 GitHub 独立复审与负责人决定。[专项报告](deliveries/P02A_POST_OS_UPGRADE_ENVIRONMENT_REASSESSMENT.md) · [门禁矩阵](reviews/P02A_POST_OS_UPGRADE_GATE_MATRIX.md)

### P02a / A-02.1 L-026 集中修订、隔离恢复与实库验收交付（2026-12-10，Antigravity Pro 临时接管）

- **授权与范围**：依据 L-025、L-026（D1～D4）及 Phase A 审查意见（R-05、R-06），在 Codex Plus 额度耗尽后由 Antigravity Pro 接续完成全部剩余实施与实库验证。
- **静态补强（R-05 / R-06）**：`verify-migrations.mjs` 保留反引号内部空白并完成 12/12 正反向回归；`audit-mysql84-compat.mjs` 消除未知列类型静默 0 字节放行缺陷并与实库 `MySQL 8.4.13` `INFORMATION_SCHEMA.KEYWORDS`（262 保留字）100% 对齐。
- **权限解阻与隔离恢复**：通过一次性 UAC 提权暂存 `ca-cert.pem`（`B519B8D4...`）与空恢复点（`07DF34AB...`），未复制私钥、未放宽源 ACL；因原空恢复点硬编码 `oa_knowledge_lab` 且 58 表失败现场须保留，按 D3 备选方案 A 经受控 `root` 安全窗口新建隔离 schema `oa_knowledge_lab_a021` 与独立恢复目标 `oa_knowledge_lab_a021_restore` 并最小权限授权。
- **实库迁移与验收证据**：9/9 迁移（192/192 DDL，`FOREIGN_KEY_CHECKS=1`）全部执行通过；`oa_knowledge_lab_a021` 物理字典逐项对账 `63` 表 / `604` 列 / `173` 显式键 / `85` FK 自动支撑索引 / `129` FK（`59` 复合） / `220` CHECK / `4` STORED 生成列零差异；RANK 上下边界及 PK/UK/FK/复合FK/RESTRICT/生成列/NO PAD 约束拒绝与 `app`/`observer` 权限负向测试全部通过；HikariCP 5.0.1 漂移淘汰测试通过；`mysqldump` 迁移后备份（`8F1B05CE...`）并在 `FOREIGN_KEY_CHECKS=1` 下分阶段恢复至 `oa_knowledge_lab_a021_restore` 且对账零差异；最终 `mvn clean verify` `141/141` 通过；`oa_knowledge_lab`（58 表）与 `MySQL81`（PID 9112）保持受保护未变更。
- **待决状态**：**待 ChatGPT（03）独立审查及项目负责人最终验收**；PR #10 保持 Draft，A-02.2 尚未启动。[最终集中交付报告](deliveries/P02A_A021_L026_FINAL_CONSOLIDATED_DELIVERY.md) · [SHA256SUMS](../experiments/evidence/p02a-a021-l026-execution/SHA256SUMS.txt)

### P02a / A-02.1 R-07～R-11 最终独立复审补强闭环（2026-12-10）

- **补强范围**：依据 ChatGPT（03）审查意见 `pullrequestreview-6264861041`（`PASS WITH CONDITIONS`），完成 R-07（`backend/db/reconcile-physical-dictionary.mjs` 全物理属性逐项对账 + 17/17 变异测试）、R-08（统一 `LabIdentityGuard` fail-closed 逐物理连接核验与 HikariCP 回归）、R-09（`EMPTY-SCHEMA BACKUP AND STRUCTURAL RESTORE` 明确边界 + `L026PhaseHRestoreHardened` 5/5 安全护栏测试）、R-10（主目标与恢复目标全部 63 表 `COUNT(*)=0` 零残留 + 五角色 `SHOW GRANTS`）、R-11（脱敏占位符、Group A/B 分组 `SHA256SUMS.txt`、`MySQL81` 配置/datadir 摘要保护性核验）。
- **待决状态**：**待 ChatGPT（03）最终独立复审及项目负责人最终验收**；PR #10 保持 Draft，A-02.2 未启动。[R-07～R-11 补强交付报告](deliveries/P02A_A021_L026_R07_R11_REMEDIATION_DELIVERY.md) · [Group A/B SHA256SUMS](../experiments/evidence/p02a-a021-l026-remediation/SHA256SUMS.txt)

### P02a / A-02.1 R-08 与 R-10 最终定向整改闭环（2026-12-10）

- **R-08 统一门禁**：`LabIdentityGuard` 建立精确 `SessionContract`（时区 `+00:00`、字符集 `utf8mb4`、排序规则 `utf8mb4_0900_ai_ci`、完整 `sql_mode`、`REPEATABLE-READ`、`FOREIGN_KEY_CHECKS=1`、`DATABASE()`），全部通过后才输出 `PASS`；已建立连接上的错误 schema、字符集、排序规则、SQL mode、FK checks 与 HikariCP `+01:00` 漂移均由 Guard 自身拒绝；`reconcile-physical-dictionary.mjs` tokenizer 拒绝未知字符（18/18 PASS）。
- **R-10 最小权限收口**：已回收 `provisioner` 对 `oa_knowledge_lab.*` 权限，回收 `app` 对 `oa_knowledge_lab.*` 与 `oa_knowledge_lab_a021_restore.*` 权限（仅留 `oa_knowledge_lab_a021.*` DML），回收 `migrator` 全部三库权限并 `ACCOUNT LOCK`（登录拒绝 `3118`），保留 `observer` 三库只读 `SELECT` 及三库结构/零残留完好。
- **待决状态**：**待 ChatGPT（03）最终独立复审及项目负责人最终验收**；PR #10 保持 Draft，A-02.2 未启动。[R-08/R-10 最终闭环报告](deliveries/P02A_A021_L026_R08_R10_FINAL_CLOSURE.md)


### 2026-12-10｜L-027 负责人验收及 A-02.2 启动

- A-02.1 正式验收通过（限定范围及残余风险），固定实施 SHA `579b272dea6a3c40b688025c2495d5fe86b9234e`；独立复审 [6265190873](https://github.com/zoujunh/OA-Knowledge-Lab/pull/10#pullrequestreview-6265190873)。
- L-027 决策归档 `ced3685a42711a5791e696f15cc107f4add34d07`；RR-01～05 按决策保留。PR #10 Draft/Open，不合并；Antigravity 临时接管结束。
- A-02.2 按 WP-07 §5.3/5.4/8.1 获准推进，Codex 主责；真实事务、并发、死锁、未知提交、跨进程恢复、RACE-15-D、接收端持久化去重仍待实施或验证。首个权威写入口及外部副作用继续关闭；未决门禁不因验收而解除。新任务须独立后继分支及独立测试目标，保护 A-02.1 三个 schema。


### 2026-12-10｜A-02.2 第一轮实库交付与 L-028 正式批准

- PR #13 原实施固定 SHA `3b3b794bbd9f1d398dff1f9d2efe9332422f486a`：独立63表、192 DDL、143/143 JUnit、真实 JDBC/锁等待1205/死锁1213/回滚/提交后代理异常/独立JVM恢复已有证据；P1-02与完整RACE-15-D仍BLOCKED。独立审查 [6266015205](https://github.com/zoujunh/OA-Knowledge-Lab/pull/13#pullrequestreview-6266015205)。
- 专项研究固定SHA `80106b3f778a7bf06558bd4314947dc7659b5860`，五份候选设计，20项新测试NOT RUN；独立审查 [7560607394](https://github.com/zoujunh/OA-Knowledge-Lab/pull/13#issuecomment-7560607394)。
- L-028 决策提交 `9c63841150de34211a585faf93ac246b1043de24`：负责人正式批准D01～D12与D-R01～D-R08，新增DB-06及第64张技术辅助表，版本化规格、真实接收端原子去重、完整合成领域夹具。历史63表验收保持不变。Codex集中实施；尚未执行新DDL、接收端测试或最终验收。
- A-03.1、A-04、C-01按各自正式依赖及门禁可并行；实际完成状态待各自交付核验。外部副作用、未批准权威写API继续关闭，PR #13 Draft/Open，不合并。

### L-028 执行增量（2026-12-10）

P02a / A-02.2 保持 **BLOCKED**。独立扩展库和恢复库的 64 表字典零差异，真实 Inbox 接收、发布交错子场景和非空恢复已取得本轮证据。完整 RACE-15-D 领域闭包与剩余接收矩阵待补；无负责人验收记录。见 [L-028 交付](deliveries/P02A_A022_L028_INBOX_AND_RACE15D_FINAL_DELIVERY.md)。


### 2026-12-10｜C-01 第二轮独立复审与 L-029 正式批准

- PR #14 固定实施 SHA `d32e602c073993da092a6f86b0a5ea83f2661407`；第二轮实际源码及构建日志已核验，42/42 Vitest、typecheck/build exit=0，R01/R06 PASS，R02/R04/R05 部分关闭，R03 BLOCKED。[独立复审](https://github.com/zoujunh/OA-Knowledge-Lab/pull/14#pullrequestreview-6267082201)。
- 负责人正式批准 L-029 D01～D08，Antigravity 集中进行最小兼容安全升级、工具链身份/依赖核验、剩余实现整改和真实回归。适用 Critical/High 必须关闭；其他残余风险不自动接受。P02-D16/WP06-D07 与最终精确版本仍待独立复审及负责人确认。C-01 尚未验收；不开放后续业务。
- 跨分支管理同步：本分支仅引入 PR #13 固定快照 `f45f823e0629437c662faebc3db7eea1eaff33ae` 的既有管理记录（L-028、状态及日志），不合并其代码、不改变其远端分支；其中新交付及161通过/2跳过为后端开发记录，尚未由本轮独立审查，A-02.2 仍 BLOCKED。
- P02 顶层正式关闭仍为 A-00/A-01 两项，2/29；A-02.1 已验收为 A-02 子项，不增加任务总数。PR #13/#14 各自 Draft/Open。


### 2026-12-10｜L-029 最终交付复审与 L-030 正式批准

- PR #14 固定 `7c9c3e64381438bfa20dd18d553063551938a610`，新增2提交/25文件；实际 npm audit JSON 10→0，38/38 Vitest、typecheck/build 日志通过，主要请求白名单、代理、超时、健康/诊断整改取得证据。独立复审 [6268989034](https://github.com/zoujunh/OA-Knowledge-Lab/pull/14#pullrequestreview-6268989034)：2项P1（运行时及公告适用性）、3项P2（字节限制/异步、代理、证据）待收口，整体 BLOCKED。
- 负责人批准 L-030 D01～D04：Node 24.24.0 LTS Windows x64 替代候选，独立便携式环境，不替换全局；npm 优先11.12.1，必要最小兼容安全调整；定向整改、最终全量回归。P02-D16/WP06-D07/最终版本/C-01 尚待独立复审及负责人验收。
- PR #13 固定 `f45f823e0629437c662faebc3db7eea1eaff33ae`，阶段独立复审 [6268810481](https://github.com/zoujunh/OA-Knowledge-Lab/pull/13#pullrequestreview-6268810481)：64表增量、161通过/2跳过及部分真实接收证据认可，完整RACE-15-D、同步权威失效语义及剩余矩阵待闭环，A-02.2 仍 BLOCKED。此处仅更新跨线状态，不修改其分支或代码。
- P02 顶层正式关闭仍为2/29（A-00/A-01），PR #13/#14 各自 Draft/Open，不合并，不提前开放后续功能。


### L-028 续执行（2026-12-10）

P02a / A-02.2 保持 **BLOCKED**。真实连贯发布子场景已获取非空来源、InnoDB 阻塞、分阶段恢复和重投证据。完整 Release 贡献链和可达的未来权威事件契约仍待裁定。MySQL84Lab 当前停止，最新新增实库方法待启动后复验。见 [续执行交付](deliveries/P02A_A022_L028_FINAL_CLOSURE_DELIVERY.md)。


### 2026-12-10｜L-031 C-01 正式验收及下一阶段依赖核对

- 负责人批准 L-031 D01～D05，固定实施 `b737186a156695448ea5a66372fcac67a62aea1d`，独立复审 [6275272305](https://github.com/zoujunh/OA-Knowledge-Lab/pull/14#pullrequestreview-6275272305)，C-01 正式验收；Node24.24.0/npm11.21.3及L030精确依赖冻结，P02-D16/WP06-D07限定本机关闭，C01-RR01～04保留。41/41测试及构建为开发执行证据，独立远端审查不冒充独立实机。
- P02a 2/14、P02b 0/10、P02c 1/5，总计3/29=10.3%。A-02.1子项已验收，不重复计数。
- PR #13 最新实际HEAD `56b96f8a30047e673ac88cdf757e5a2090597067`；同步上方开发记录，未独立验收该新提交。退出矩阵仍BLOCKED（Release完整贡献链、INBOX09未来权威事件可达性、最新实库复验；报告称MySQL84Lab停止）。不得把166通过/2跳过历史实库或144通过/27跳过离线结果当作最新全量实库通过。
- WP-07 §8.1：A-03.1依赖已验收A-02.1，A-04静态依赖A-01、真实持久化依赖A-02.1，二者可按L-025及专项门禁准备/实施获准分项；P02-D01/D11未批角色及P02-D07 JCS选型/D18外部存储等仍关闭相应路径。C-00.R等待A-05.1；C-00.W等待B-07/A-11.2；C-02.R/W还需各自C-00与C-01；C-03等待A-10/A-11.1/A-12.5；C-04等待对应前端集成前置。Antigravity可做只读研究/规格准备，不改变Codex后端主责，不直接启动未满足前置的UI实现；不新增授权。
- PR #14保持Draft/Open，main与PR #13不改；跨分支同步仅管理记录，不合并代码。


### 2026-12-10｜L-028 续执行独立复审与 L-032 正式批准

- PR #13 固定实施 `56b96f8a30047e673ac88cdf757e5a2090597067`，[独立复审6275439452](https://github.com/zoujunh/OA-Knowledge-Lab/pull/13#pullrequestreview-6275439452)：认可同步stale/合成orphan分离、非空来源子场景与真实Record UK锁等待、分段恢复/同场景重投、真实1213及1062分流、未知提交有无终态（受控注入）；完整退出仍BLOCKED。历史实库ce28df8 166通过2跳过，最新离线144通过27跳过，三新增实库方法未执行。未独立本机复跑或重算全部摘要。
- 负责人批准L-032 D01～D05：分层验收、INBOX09A～D证据、恢复既有Lab服务、版本化规格及最终复验；不提前开放Release/B07/B08或权威写。MySQL84Lab最后报告Stopped，服务实际恢复与最新实库仍待执行。
- 管理同步：PR #14 固定 `c032405c2256405d02344f6eb6a9d56340816772` 的L029～L031决策与前端状态/日志保留；未合并代码或修改PR14。C01正式验收，P02-D16/WP06-D07限定本机关闭，RR01～04保留。P02顶层3/29（10.3%），A02仍未验收。Antigravity只读A03.1/A04准备不改变Codex后端主责。

### L-032 实库执行（2026-12-10）

P02a / A-02.2 为 **READY FOR FINAL INDEPENDENT REVIEW**。三个新增实库方法、适用合成 RACE-15-D、INBOX-09A～09D 与权限收口完成。最新实库构建 174 通过、2 历史目标跳过。正式 B-07 门禁按原约定保留。见 [L-032 最终实库交付](deliveries/P02A_A022_L032_FINAL_ACCEPTANCE_DELIVERY.md)。

## 最新阶段状态｜2026-12-10（L-034）

- **A-02.2**：负责人已按 L-032 限定范围正式验收；固定实施 HEAD `1c2c018ba608cf16b11b6a662be9957466648656`；ChatGPT（03）独立复审 PASS WITH CONDITIONS（Review #6276123833）；负责人验收 GitHub 记录 #7579838865。PR #13 仍 Draft/Open，不合并。
- **P02 顶层计数**：4/29。A-02.1 与 A-02.2 是 A-02 内部子项，不重复计入顶层任务。
- **当前执行阶段**：P02a 下一批 A-03.1 + A-04 的依赖满足分项，分支 `p02/a03-1-a04-foundations-20261210`，基线 `bd6d1e5349d7a6d4084e4c2a31a61fc159ee3181`（A-02.1 已验收基线）。
- **A-03.1 范围**：只读 Principal/Guard/Capability 基础；不写入角色映射、CapabilityGrant、PolicyBinding/PolicyDefinition/PrincipalMappingDomain 权威数据，不开放业务写入口。
- **A-04 范围**：严格 JSON 输入校验、原始字节身份、SHA-256 与 JCS 候选验证。JCS 库/版本、预算和生产集成仍须按 WP-05 候选门禁核验，不能自行冻结；持久化分项依赖 A-02.1。
- **后继门禁**：A-03.2 依赖 A-02.2、A-03.1、B-01；A-05.1 依赖 A-02.1、A-03.1、A-04；B-01 依赖 A-02.2、A-03.1、A-04、A-05.1。未满足前不得跳级。
- **仍关闭**：Policy/ACL/PrincipalMapping 权威写、未批准角色/capability、Release/InputReference、正式 B-07/B-08、API-10、外部副作用、Gold/Vault。PR #13 和 PR #14 均不合并；正式 OA 与 MySQL81 未触及。

---

## 最新阶段状态｜2026-12-11（L-037；面向负责人与 Muse 同步口径）

- **P02 顶层已验收进度**：**`5/29`**（单一正式统计口径）
  - 已验收顶层任务（5 项）：`A-00`（实施启动与基线核验）、`A-01`（后端工程骨架与可重复构建）、`A-02`（数据库物理模型与共享事务控制面；含子项 `A-02.1`/`A-02.2`，不重复计入）、**`A-04`（内容完整性与标准化校验，L-037 正式验收）**、`C-01`（前端最小外壳）。
- **核心模块当前状态**：
  - **`A-04`（内容完整性与标准化校验）**：**已正式验收**（源码 `5df9cc0cf77a98327d98d0c5590d7d1f27eddc24` / 证据 `6e73df8d9c30cf2ccd79ecac2c2a9cfe138cb5ae`）；`ENV-05`（Windows）PASS（Unix 保留 `NOT RUN`）；`D-17` 限定 Lab 阶段正式签收；`P02-D07` 本阶段关闭。
  - **`A-03.1`（用户身份与权限读取）**：**已授权待实施（尚未验收）**；L-037 正式归档通过 ChatGPT（03）独立核验后，由 Codex 按 `L-035`、`L-036`、`L-037` 与 V2.0 任务书启动 Stage B（含 `MySQL84Lab` 唯一隔离库 `oa_knowledge_lab_a031` 真实权限与并发测试）。
  - **`A-03.2`（权限权威写路径）**：尚未实施。
  - **`M1`（系统基础设施联合验收，2026-12-11 历史快照）**：当时等待 `A-03.1` 实施验收与集成授权；**现已由 `L-040` 更新为 `OWNER ACCEPTED`**。
- **当前阻塞与保留门禁**：
  - **`G01`（PR #15 引用滞后）**：保持 OPEN（`refs/heads/p02/a03-1-a04-foundations-20261210 = 6e73df8` vs `refs/pull/15/head = 365bdd1`）；依据 `D-A04-03` 不阻塞 A-03.1，M1 实际合并前须非破坏性解决。
  - **`G02`（仓库公开状态）**：未授权公开异常已撤销（`D-A04-04` 确认负责人主动公开供 Muse 读取）；继续执行凭据/敏感信息/脱敏/禁止正式 OA 数据保护。
  - **正式发布安全门禁**：**继续关闭**（保留 Spring Boot `3.2.5` 隔离开发限制、2 项 `REQUIRES REMEDIATION`、7 项 `UNKNOWN`、2 项许可证 `NOT VERIFIED` 及未来独立安全升级义务，不提前冻结具体升级版本）。
- **下一步与负责人待办**：
  - **下一步**：ChatGPT（03）独立核验本轮 `L-037` 正式归档 → 确认 Codex Stage B 启动门禁 → Codex 执行 `A-03.1` Stage B。
  - **负责人待办**：当前无需重复批准 `L-035`、`L-036`、`L-037` 已授权事项；待 `A-03.1` 完成独立复审后再行验收及审批 M1 集成。

### L-037｜A-03.1 用户身份与权限读取实施进展

- **A-03.1 PARTIAL / 14 表实际读取 BLOCKED**。固定实测源码 `c7d29803e4f6f5775cb80d1242992519a936b821`。Policy/ACL 与 F-01 离线验证通过。已分离探索事务，验证 13 字段 Receipt 及 ACL 漂移后重授权失败。冻结物理锁序与新闭包发现需要裁定，实库 LIVE 系列未执行。
- 当前分支 167 项 Maven 测试、141 项 A-04 三语言、24 项 Policy/ACL 三语言、41,058 位型对账通过。P02 顶层已验收维持 5/29。A-03.1 尚未正式验收，M1 未启动。 [阶段交付](deliveries/P02A_A031_L035_L036_FINAL_DELIVERY.md)

### 2026-12-12｜L-038 正式批准归档（A-03.1 锁序冲突裁定与 C1～C3 实施门禁）

- **负责人决定**：原文回复 `“批准，进入下一阶段”`，正式批准 `1a9df45d60b5c0a1fcab28863116df89344e439e` 中的 `D-L038-01～D-L038-05` 及 ChatGPT（03）强制实施条件 `C1～C3`。
- **G01 状态**：已恢复一致（`refs/heads/p02/a03-1-a04-foundations-20261210` == `refs/pull/15/head` == `d5e0494c0a7a370da290b3948dd4ffbda90f26f3`），不再阻塞 A-03.1；M1 合并前仍须复查。
- **当前状态不变量**：**A-03.1 仍为 `PARTIAL`**（待本归档通过 ChatGPT 03 独立核验后由 Codex 续行 Stage B 实施与实库验证）；**全部 `LIVE-01～08`、`LIVE-09A～09K`、`LIVE-10A～10H` 均 `NOT RUN`**；**P02 顶层正式验收维持 `5/29`**；M1 尚未验收且未授权合并；L-036 正式发布安全门禁继续关闭；A-03.2 及正式权限写路径未获授权；数据库权限严格限定 L-035 `oa_knowledge_lab_a031`。
- **正式归档文件**：[L-038 批准记录](acceptance/P02A_A031_L038_OWNER_APPROVAL.md) · [Stage B 续行任务书](tasks/P02A_A031_L038_STAGE_B_RESUME.md) · [实施门禁矩阵](reviews/P02A_A031_L038_IMPLEMENTATION_GATES.md)。

## 2026-12-12｜A-03.1 L-038 Stage B 开发方复验

[Codex Plus / Stage B 实施及开发方验证] [A-03.1 / L-035～L-038] [dbd08a2e2a527549253bc0b71ee7c5750c7f5cfa]

负责人已确认 L-038 归档独立核验通过。14 表读取、双池、输出重授权及 LIVE-01～08、09A～09K、10A～10H 已实测。第 4 次探针错误保留，最终第 7 次通过。63 表清空，三个临时账号撤权锁定。当前分支 Maven 167 项通过，三端 24 + 141 项及数值 41,058 项对账一致。[统一交付](deliveries/P02A_A031_L035_L036_FINAL_DELIVERY.md)等待 ChatGPT（03）独立复核及负责人验收。A-03.1 未登记验收，P02 保持 5/29，正式发布、M1 合并和后继开发未放行。

---

## 最新阶段状态｜2026-12-12（L-039；面向负责人与 Muse 同步口径）

- **P02 顶层已验收进度**：维持 **`5/29`**（`A-00`、`A-01`、`A-02`、`A-04`、`C-01`；`A-03.1` 验收不使 `A-03` 顶层自动完成）
- **核心模块当前状态**：
  - **`A-03.1`（用户身份与权限读取）**：**`OWNER ACCEPTED`（L-039）**（实测源码 `dbd08a2` / 最终证据 `f1b6813`；在 `L-035～L-038` 限定范围内通过，保留 1213 死锁 `NOT RUN`、正式 HTTP 未接线、M1 未联合回归等残余条件）。
  - **`A-03.2`（权限权威写路径）**：**`NOT AUTHORIZED`**（`A-03` 顶层任务仍为 `INCOMPLETE`）。
  - **`M1`（系统基础设施联合验收，L-039 历史快照）**：当时为 `NOT ACCEPTED`（前置核查与候选方案阶段）；**现已由 `L-040` 更新为 `OWNER ACCEPTED`**。
  - **正式发布安全门禁（L-036）**：**`CLOSED`**（禁止正式业务入口、非回环暴露与对外发布；禁止复用已锁定临时 DB 账号）。
- **正式交付物**：[L-039 正式验收归档](acceptance/P02A_A031_L039_FINAL_OWNER_ACCEPTANCE.md) · [M1 前置核查](reviews/P02_M1_INTEGRATION_READINESS_REVIEW.md) · [M1 候选执行方案](tasks/P02_M1_INTEGRATION_EXECUTION_PROPOSAL.md) · [SHA256SUMS](../experiments/evidence/p02a-a031-l039-m1-readiness/SHA256SUMS.txt)。

## 2026-12-12｜M1 V1.1 实施

[Codex Plus / M1 实施与验证] [P02 / M1] [2552974a123fdcd8661d198e2f2be5de27304271]

负责人已授权 D-M1-01～D-M1-04。独立分支已集成 PR #13、PR #15、L-039 和 V1.1。10 份迁移和 64 表字典对账通过。联合实库子进程加载失败，已完成数据清零和 7 个账号撤权锁定，启动器已隔离 Maven 构建目录。M1 当前为 PARTIAL / BLOCKED，正式验收待定。[交付及原始记录](deliveries/P02_M1_INTEGRATION_EXECUTION.md)

## 2026-12-12｜M1 第二次受控实库窗口

[Codex Plus / M1 联合实施及开发方复验] [P02 / M1] [73fd4deb0796b93c13eb045ae336510db5d1287f]

M1 既有空库复用，11 项联合实库通过，64 表零行、六个新账号撤权锁定，独立复查前后字典一致及 13 个账号锁定。当前为 READY FOR FINAL INDEPENDENT REVIEW，待 ChatGPT（03）与负责人复核。Maven 171 项通过、32 项跳过，A-04 141 项、Policy/ACL 24 项、数值 41,058 项对账通过。[验收包](deliveries/P02_M1_R2_JOINT_ACCEPTANCE.md)

---

## 最新阶段状态｜2026-12-12（L-040；面向负责人与 Muse 同步口径）

- **P02 顶层已验收进度**：维持 **`5/29`**（`A-00`、`A-01`、`A-02`、`A-04`、`C-01`；**M1 为阶段里程碑，不重复增加顶层任务计数**）
- **核心模块当前状态**：
  - **`M1`（系统基础设施联合验收）**：**`OWNER ACCEPTED`（L-040）**（实测源码 `73fd4de` / 最终证据 `b2b51fc`；联合实库 `11/11`、Maven `171` 通过/`32` 跳过、`28/28` 证据 SHA-256 核验、64 表清空、13 个临时账号锁定；保留正式 HTTP 未接线、生产压测与主动诱发 1213 死锁 `NOT RUN`）。
  - **`A-03.1`（用户身份与权限读取）**：**`OWNER ACCEPTED`（L-039）**。
  - **`A-05.1`（Raw 根与只读校验）**：**`PREPARATION AUTHORIZED / IMPLEMENTATION NOT AUTHORIZED`**（依据 WP-07 §4.3/§8，须先于 `B-01` 交付只读 Raw 对象）。
  - **`B-01`（Source/Topic Mapping 投影）**：**`PREPARATION AUTHORIZED / IMPLEMENTATION NOT AUTHORIZED`**（仅限只读算法与合成 fixture 研究，真实非空实库 DML 须后续单独取得数据库授权；`O09` 默认关闭）。
  - **`A-03.2` / `A-05.2`**：**`NOT AUTHORIZED`**（`A-03` 与 `A-05` 顶层任务仍未完成）。
  - **PR #13 / #14 / #15 与 `main`**：保持不修改、不合并。
  - **正式发布安全门禁（L-036）**：**`CLOSED`**。
- **正式交付物**：[L-040 M1 最终验收归档](acceptance/P02_M1_L040_FINAL_OWNER_ACCEPTANCE.md) · [M2（A-05.1/B-01）准备方案](design/P02_M2_A051_B01_READINESS_PREPARATION.md) · [SHA256SUMS](../experiments/evidence/p02-l040-m1-acceptance-m2-prep/SHA256SUMS.txt)。
