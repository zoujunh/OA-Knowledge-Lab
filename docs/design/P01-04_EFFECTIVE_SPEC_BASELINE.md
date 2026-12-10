# P01-04｜有效规格版本与证据基线索引

- **用途**：作为 Codex、Antigravity、ChatGPT 后续读取 P01-04 规格的统一入口。
- **审查分支基线**：`docs/p01-04-implementation-spec` @ `09ad6d1016ee9aeac2d1350d1d5f13e92c1d2c98`
- **本轮归档分支**：`docs/p01-05-overall-readiness-20261208`
- **日期**：2026-12-08
- **负责人最终验收**：L-021（P01-04/P01-05 正式通过）；P02 授权见 L-022

> 本索引区分“负责人接受的规格交付”与“规格内部仍未批准的候选技术/业务选项”。工作包验收不代表其中所有候选参数、角色、模型、DDL 或运行行为均已批准。文件头中的历史 Candidate 状态若与负责人决策记录冲突，以对应 L 编号的明确接受范围为准；不覆盖原文件。

## 1. 上游固定基线

| 基线 | 固定身份 | 保护规则 |
|---|---|---|
| P01-02 V0.2.7 Frozen Baseline | `docs/p01-02-contract-v09` @ `0bc14643f50d946971715ecdc9349a59d7d65605` | 七份冻结文件不修改；按 V0.2～V0.2.7 累积解释 |
| P01-03 V0.3-R2 | `fix/p01-03-v03-r2` @ `8120745c11c132034f3c2075398b558f92d0aac0` | 数据集、Manifest、Gold 与历史文件不修改；保留负责人接受的残余风险 |
| P01-04 文档基线 | `docs/p01-04-implementation-spec` @ `09ad6d1016ee9aeac2d1350d1d5f13e92c1d2c98` | 本索引记录的 Blob 是本轮核验时的原件身份 |

## 2. 九个工作包当前有效版本

| WP | 当前有效文件 | Blob SHA | 验收/采用依据 | 有效状态及限制 |
|---|---|---|---|---|
| WP-01 | [P01_MVP_MODULE_ARCHITECTURE_V0.2.md](P01_MVP_MODULE_ARCHITECTURE_V0.2.md) | `dd36bc0015d6469cc0a7834bfbc6d9caf1d9650b` | L-021；负责人于 2026-12-08 正式验收 P01-04/P01-05 整体交付 | V0.2 已作为 P02 实施架构输入接受；V0.1 原件保留；候选技术选型与 G0 专项门禁仍按各 WP 决策执行 |
| WP-02 | [P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md](P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md) | `bfa8df926049c0146d8f0604d67476902b39224f` | L-012 | 规格交付已接受；O01/O05/O07/F-06 等待决；DDL 未执行 |
| WP-03 | [P01_API_IMPLEMENTATION_MATRIX_V0.3.md](../contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md) | `f42f5145b060c39a04414992c9c740335014b8e8` | L-012（采用） | 实施矩阵已采用；D-RELEASE-01、O01/F-06/O09、C-WIKI-REVIEW、D-API03/04、C-QUERY-RUN 等路径按原规格关闭 |
| WP-04 | [P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.2-R1.md](P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.2-R1.md) | `bbafcf5e64c6c45d4ece727654c5b4642edc8db5` | L-013 | 候选矩阵交付已接受；实际角色/capability 授予仍待逐项裁定 |
| WP-05 | [P01_MODEL_RUNTIME_JCS_SPEC_V0.2.md](P01_MODEL_RUNTIME_JCS_SPEC_V0.2.md) | `73684ebb3f42ad41f61a7e831f8c85b3cbfedfaa` | L-014；来源 Commit `c590467f0f7d22d2a1bdb1d2d229b60c9954b0c9`；PR #4 merge commit `dc6627599af8ccc4ca981c78d2f384a1fe247400` | 规格交付已接受；生产模型/JCS 库/参数未全面批准；P1-02 后端 Token 证据边界为接受的残余风险 |
| WP-06 | [P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.4.md](P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.4.md) | `3a050117f79326ad4d261147c3bd8176ca152125` | L-016 | V0.4 规格已验收；MySQL 8.4 仅方案方向批准；ENV-01～22、SEAL-FT-01～12 Not Run |
| WP-07 | [P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md](../tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md) | `d54794c97ce5a046177bc6f4935b43ba41e987b1` | L-017；正式规格 Commit `8d87db002cb7675b9124fe8be5081984c984de9a` | 正式规格已验收；P02 未授权，G0 门禁继续有效 |
| WP-08 | [P01_IMPLEMENTATION_TEST_MATRIX_V0.2.md](../acceptance/P01_IMPLEMENTATION_TEST_MATRIX_V0.2.md) | `9b32ef5c3ab412569bd2ff558aa3a74099b9f0fd` | L-018 | 正式测试策略/矩阵已验收；真实测试均 Not Run |
| WP-09 | [P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.2.md](P01_EVALUATION_DATASET_GOLD_ISOLATION_SPEC_V0.2.md) | `339baedc6e41b15f5f88a7f90f295680cb3b5222` | L-019 | Gold 隔离规格已验收；P2-12/G0-12 与 CR-09-01～04 等仍 Pending；Gold/Vault 未访问 |

## 3. 正式决策索引

| 决策 | 内容 | 适用解释 |
|---|---|---|
| L-009 | P01-02 V0.2.7 冻结 | 冻结契约最高优先级，不得由 WP-01～09 静默修改 |
| L-010 | P01-03 V0.3-R2 接受 | 数据集基线与已披露残余风险保持不变 |
| L-011 | 授权 WP-01～09 规格编制 | 仅规格，不自动授权实施 |
| L-012 | WP-02 接受、WP-03 采用 | 物理/API 规格工作包范围内有效 |
| L-013 | WP-04 候选规格接受 | 不等于实际 Capability 授予 |
| L-014 | WP-05 V0.2 R3 接受 | 生产 Token 证据残余风险按记录保留 |
| L-015/L-016 | WP-06 修订方向与 V0.4 验收 | 不等于安装/服务/DB/ACL 操作授权 |
| L-017 | WP-07 V0.3-R2 验收 | 不等于 P02 开发授权 |
| L-018 | WP-08 V0.2 验收 | 测试设计验收，不等于测试执行通过 |
| L-019 | WP-09 V0.2 验收 | 不等于 Gold/Vault 访问或正式评测授权 |
| L-020 | P01-05 整体审查与归档工作授权 | 仅本轮文档审查/修订/归档，不批准 P02 |

## 4. 状态术语

- **Owner Accepted – Specification**：负责人接受该工作包文档交付；不代表其中所有候选参数、角色、模型、DDL 或运行路径获批。
- **Adopted**：负责人确认采用某实施矩阵作为工作输入；仍须遵守矩阵中待决门禁。
- **Candidate**：候选设计，不得当作冻结契约。
- **Pending Owner Decision**：必须由负责人明确裁定，不得自动延期或默认为批准。
- **Not Run**：没有执行证据，不得表述为通过。
- **Not Authorized**：未获授权，禁止执行。

## 5. 不可被索引覆盖的原始事实

1. P01-02 七份冻结文件的固定身份仍以冻结分支 HEAD 为准。
2. P01-03 V0.3-R2 的 Manifest、Gold、开发集与残余风险均保持原样。
3. WP-02～WP-09 的已验收原件不因本索引创建而改变 Blob。
4. WP-01 V0.1 仍作为历史原件；V0.2 已由负责人按 L-021 正式验收，作为 P02 实施架构输入；该接受不等于 WP-02～WP-09 中所有候选技术、权限、环境或运行路径自动获批。
5. 本索引不批准任何数据库、模型、服务、外部 API、正式评分、Gold/Vault 或 P02 业务开发操作。
[L-028 A-02.2 增量规格 V1.0](P02A_A022_L028_INBOX_SPEC_V1.0.md) 补充 WP-02/03/04/06/07/08，适用范围限独立 Lab。
