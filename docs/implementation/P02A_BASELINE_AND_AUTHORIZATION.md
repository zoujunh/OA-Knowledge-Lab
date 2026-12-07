# P02a｜A-00 实施启动与基线核验记录

- **任务编号**：P02a / A-00
- **状态**：基线核验完成（GitHub 远端可见范围）；本地工作区状态未核验
- **日期**：2026-12-08
- **仓库**：`zoujunh/OA-Knowledge-Lab`（独立私有实验仓库）
- **实施分支**：`p02/implementation-20261208`
- **创建来源**：已验收 P01-05 HEAD `8d77cd8e2f33a4604ac450dfb8e43a205357f219`
- **核验后提交**：本记录提交回执确定；见 GitHub 分支最新 HEAD
- **授权依据**：`docs/DECISIONS.md` L-021、L-022
- **WP-07 任务依据**：`docs/tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md` Blob `d54794c97ce5a046177bc6f4935b43ba41e987b1`

## 1. 目标与范围

执行 P02a/A-00 只读启动核验：确认独立仓库、实施分支、P01-02 冻结契约、P01-03 接受基线、WP-01～WP-09 有效规格及专项门禁状态。该任务不编写业务代码，不连接数据库，不安装或启动软件/服务，不下载/运行模型，不访问 Gold/Vault。

## 2. GitHub 远端基线

| 项目 | 核验结果 |
|---|---|
| 仓库 | `zoujunh/OA-Knowledge-Lab` |
| P02 分支 | `p02/implementation-20261208` |
| 分支创建基线 | `8d77cd8e2f33a4604ac450dfb8e43a205357f219`（P01-05 最终复核 HEAD） |
| 分支创建后状态 | 已记录 L-021/L-022、项目状态及 P02 门禁更新；随后更新有效规格索引并创建本 A-00 记录 |
| P01-05 PR #5 | Open / Draft / 未合并；目标为 `docs/p01-04-implementation-spec` |
| main | 本任务未修改、未合并 |

## 3. 冻结/接受基线身份核验

### 3.1 P01-02 V0.2.7 冻结契约

核验分支：`docs/p01-02-contract-v09`。按 P01-04 任务书登记的七份冻结文件逐一回读 GitHub Blob SHA：

| 文件 | 期望 Blob SHA | 实际 Blob SHA | 结果 |
|---|---|---|---|
| `docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md` | `adfdf96931238f8e0c4e924982dac55841eb90a4` | `adfdf96931238f8e0c4e924982dac55841eb90a4` | MATCH |
| `docs/design/P01_LOGICAL_DATA_MODEL_V0.2.7_PATCH.md` | `02c42fc7a763d7c47b33d381ce0c52ec7aca252f` | `02c42fc7a763d7c47b33d381ce0c52ec7aca252f` | MATCH |
| `docs/contracts/P01_MINIMAL_API_CONTRACT_V0.2.7_PATCH.md` | `8481b36c53f5fc12aca29c0e8535796a7fdfad7d` | `8481b36c53f5fc12aca29c0e8535796a7fdfad7d` | MATCH |
| `docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.7_PATCH.md` | `827d135df004b832bd503916d75a86e6e86cb574` | `827d135df004b832bd503916d75a86e6e86cb574` | MATCH |
| `docs/design/P01_DECISION_TRACEABILITY_V0.2.7_PATCH.md` | `932fce6933929e4eb726ccac0f27abb194b44b44` | `932fce6933929e4eb726ccac0f27abb194b44b44` | MATCH |
| `docs/reviews/P01_02_V0.2.7_REMEDIATION_BACKLOG.md` | `222f85249747259352f6483a714c9ff0a0964275` | `222f85249747259352f6483a714c9ff0a0964275` | MATCH |
| `docs/deliveries/P01_02_V0.2.7_CANDIDATE_DELIVERY.md` | `a4821a1b607e1308be8a5ac3311e8f23d7f720d5` | `a4821a1b607e1308be8a5ac3311e8f23d7f720d5` | MATCH |

**结果：7/7 Blob 身份一致。** 本任务未修改七份冻结文件。

### 3.2 P01-03 V0.3-R2 接受基线

- 接受 Commit：`8120745c11c132034f3c2075398b558f92d0aac0`。
- GitHub Commit API 可回读该 SHA，提交身份与负责人接受记录一致。
- 本任务未修改 `datasets/`、Manifest、Gold 或 P01-03 历史文件。
- 本次仅核验已登记接受 Commit 的存在性；未读取 Gold、未访问 Vault，也未对数据集内容做重新验收。

### 3.3 WP-01～WP-09 规格 Blob

WP-02～WP-09 八份有效规格均从 `docs/p01-04-implementation-spec` 回读并与有效规格索引登记 SHA 比对，结果 **8/8 MATCH**。WP-01 V0.2 从本 P02 分支回读，Blob 为 `dd36bc0015d6469cc0a7834bfbc6d9caf1d9650b`，与 P01-05 第二轮复核结果一致。有效索引已更新为该实际 Blob，并将 L-021 负责人验收状态纳入索引。

WP-07 唯一任务分解依据为 V0.3-R2，Blob `d54794c97ce5a046177bc6f4935b43ba41e987b1`；旧 V0.1 草案不作为实施任务权威来源。

## 4. 授权与专项门禁状态

| 门禁 | 当前状态 | A-00 处理 |
|---|---|---|
| G0-01 P01-04 验收 | CLOSED（L-021） | 记录 |
| G0-02 P01-05 决定 | CLOSED（L-021） | 记录 |
| G0-03 P02 范围/成员授权 | CLOSED（L-022） | 记录 |
| G0-04 Git 基线 | 本次远端核验完成；后续任务仍须重核 | 记录本分支与 SHA |
| G0-05 环境/软件/服务 | NOT AUTHORIZED | 不安装、不启动、不改配置 |
| G0-06 数据库/迁移/DDL/DML | NOT AUTHORIZED | 不连接、不建库、不创建账号、不执行 SQL |
| G0-07 模型/推理 | PENDING | 不下载、不运行 |
| G0-08 外部 API/费用 | NOT AUTHORIZED | 不发起外部/付费请求 |
| G0-09 角色/capability | PENDING | 未批准映射对应路径保持关闭 |
| G0-10 Release/InputReference | PENDING | 受影响导入/Run 路径保持关闭 |
| G0-11 API-10 生成层 | CLOSED / DISABLED | 保持关闭 |
| G0-12 Gold/Vault | PENDING / NO ACCESS | 不读取、不访问、不评分、不解盲 |

## 5. 本任务实际执行

1. 在负责人授权后创建 `p02/implementation-20261208`，基于 P01-05 最终复核 HEAD `8d77cd8e2f33a4604ac450dfb8e43a205357f219`。
2. 远端回读 P01-02 七份冻结文件，Blob 身份 7/7 一致。
3. 回读并比对 WP-02～WP-09 八份有效规格，Blob 身份 8/8 一致。
4. 核对 WP-01 V0.2 实际 Blob 与第二轮独立复核结果一致。
5. 核对 P01-03 接受 Commit `8120745c11c132034f3c2075398b558f92d0aac0` 可由 GitHub 回读。
6. 更新有效规格索引，记录 WP-01 V0.2 的最新 Blob 与 L-021 验收状态。
7. 形成 P02 授权、专项门禁和首任务记录。

## 6. 未核验范围与限制

- **本地工作区**：本次没有连接或读取用户本机文件系统、IDEA 工作区或本地 Git 工作树；因此本地未提交改动、未跟踪文件、凭据和环境状态均未核验。
- **运行环境**：未核验 Windows 当前版本、JDK/Maven/Node/Python、端口、服务、MySQL 进程、Ollama 或磁盘路径的当前状态。
- **运行证据**：未执行构建、启动、HTTP、SQL、事务/并发、模型、Token、ACL/封存、W/RACE 或性能测试。
- **数据保护**：未访问 Gold/Vault；未读取或修改正式 OA 数据。

因此，本记录的“基线核验完成”仅表示 GitHub 远端文件与已登记 SHA 的静态身份核验，不代表本地工作区、环境或系统运行状态已通过。

## 7. 交付与下一步

- A-00：**GitHub 远端基线核验完成**。
- 下一候选任务：A-01《后端工程骨架与可重复构建》。
- A-01 启动前必须重新执行 G0-04，并取得 G0-05 所需的精确工具链/安装/路径/端口/服务操作授权；如仅使用已存在工具，也须核验其版本与可用性并确认操作边界。
- A-02 数据库任务必须另行取得 G0-06 授权；模型、外部 API、Gold/Vault、受未决角色或 Release 规则影响的功能路径继续关闭。
- 不得以 P02 总体授权替代任何专项操作授权。

**停止条件：** A-00 完成后停止，不自动启动 A-01 或其他 P02 任务。
