# P01-04｜MVP 实施规格编制任务书

- 任务编号：`P01-04`
- 任务名称：MVP 实施规格编制
- 状态：**负责人已授权启动规格编制；尚未批准任何实际实施**
- 授权日期：2026-12-06
- 任务分支：`docs/p01-04-implementation-spec`
- 分支基线：`main` @ `6e50bbcc2002dd9b3abd046b39093d3cbe6af429`
- 适用仓库：`zoujunh/OA-Knowledge-Lab`（独立私有实验仓库）

## 1. 阶段授权与目标

负责人于 2026-12-06 明确决定：P01-03 V0.3-R2 阶段按负责人最终决定验收通过，并开启下一阶段。

P01-04 的唯一目标，是将已冻结的 P01-02 V0.2.7 技术契约、负责人已接受的 P01-03 数据集基线、P01-01 环境核验和 R08 候选架构研究，整理为**可供后续 P02 逐项授权实施的完整 MVP 实施规格**。

本任务是设计与规格工作，不是软件安装、模型部署、数据库操作或代码开发。P01-04 完成也不自动授权 P02。

## 2. 固定输入与事实基线

### 2.1 P01-02 冻结技术契约

- 冻结分支：`docs/p01-02-contract-v09`
- 固定 HEAD：`0bc14643f50d946971715ecdc9349a59d7d65605`
- 固定 Tree SHA：`1cac24a0decee97986831a91c2ec79590d1e8bc0`
- L-009 冻结批准记录：`decisions/p01-02-v027-freeze` @ `4297aada3f71bff1e6a23fb2153bf2bee7b3c1dc`

以下七份文件及其 Blob SHA 是冻结基线，**不得直接修改、覆盖或以其他分支版本替代**：

| 文件 | 固定 Blob SHA |
|---|---|
| `docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md` | `adfdf96931238f8e0c4e924982dac55841eb90a4` |
| `docs/design/P01_LOGICAL_DATA_MODEL_V0.2.7_PATCH.md` | `02c42fc7a763d7c47b33d381ce0c52ec7aca252f` |
| `docs/contracts/P01_MINIMAL_API_CONTRACT_V0.2.7_PATCH.md` | `8481b36c53f5fc12aca29c0e8535796a7fdfad7d` |
| `docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.7_PATCH.md` | `827d135df004b832bd503916d75a86e6e86cb574` |
| `docs/design/P01_DECISION_TRACEABILITY_V0.2.7_PATCH.md` | `932fce6933929e4eb726ccac0f27abb194b44b44` |
| `docs/reviews/P01_02_V0.2.7_REMEDIATION_BACKLOG.md` | `222f85249747259352f6483a714c9ff0a0964275` |
| `docs/deliveries/P01_02_V0.2.7_CANDIDATE_DELIVERY.md` | `a4821a1b607e1308be8a5ac3311e8f23d7f720d5` |

V0.2.7 是对 V0.2～V0.2.6 的累积修订补丁；未明确覆盖的既有条款继续有效。若 P01-04 发现冻结契约确需变更，必须单独提出版本化变更并等待负责人批准，不得在实施规格中静默改写。

### 2.2 P01-03 负责人验收输入

- 分支：`fix/p01-03-v03-r2`
- 负责人接受的最新提交：`8120745c11c132034f3c2075398b558f92d0aac0`
- 数据集目录：`datasets/OA-KB-Eval-V0.3/`
- 本次阶段验收以负责人在 2026-12-06 对话中的明确决定为准。

技术审查中仍记录的边界问题属于负责人接受的残余风险，不得伪称为代码已修复；不得因此擅自重开 P01-03。P01-04 可将该版本作为负责人接受的输入基线。此记录不代表该分支已合并至 `main` 或已创建正式 Release。

### 2.3 P01-01 环境核验

只读环境报告固定来源：`verify/p01-env` @ `49131a88e4494b1aa25cdf98d91163b1aa735a45`。

报告记录的环境快照（2026-12-05，属于当时实测，不保证当前仍相同）：

- Windows 11 Enterprise 10.0.22000；AMD Ryzen 7 6800H；RAM 15.25 GiB，当时可用 3.08 GiB。
- NVIDIA RTX 3060 Laptop GPU，6 GiB 显存，当时可用 5274 MiB。
- JDK 17.0.12 已安装；`JAVA_HOME` 指向不存在的 `D:\\CPU-Z\\`。
- Maven 全局命令缺失；Node 24.15.0 / npm 11.12.1 已安装。
- Python 3.14.3 已安装；`pip` 命令未识别，需评估 `python -m pip` / venv。
- MySQL 8.1.0 服务运行中，但 P01-01 未连接数据库。
- Ollama 未安装；本地 Embedding 模型缺失；LLM API 连通性、配额和费用未验证。
- Docker 缺失，R08 候选路线不以 Docker/RAGFlow 为阻塞条件。
- 端口候选 `127.0.0.1:18080`、`127.0.0.1:15173`、`127.0.0.1:11434` 当时空闲；仅为历史规划值，实际实施前必须重新只读核验。

### 2.4 R08 候选研究

参考：`docs/research/OA_AI_R08_MVP_ARCHITECTURE_PROPOSAL.md`，其性质为候选研究方案，不是最终技术选型批准。

候选方向包括 Java 17 / Spring Boot 3.x、MySQL 独立实验库、Lucene BM25、exact cosine、Ollama HTTP + BGE-M3 dense，以及 Qwen3-Embedding-0.6B、BGE-small-zh-v1.5 或经批准外部 API 作为候选替代。不得把候选方案直接写成已批准选型。

## 3. P01-04 工作范围

### WP-01｜总体模块与实施边界

形成模块分解、组件职责、依赖关系、核心数据流、构建/发布/查询/失效流程和模块间边界。至少覆盖：

- Raw 文档导入、版本与元数据；
- 分块、Embedding 与向量持久化；
- BM25 与向量检索、证据定位及引用；
- Wiki 主题映射、构建、贡献关系、审核、发布、重建和失效；
- Capability 授权、身份映射、权限撤销与审计；
- 实验运行、配置、原始输出、评分与导出。

保持 R08 轻量 MVP 边界：不引入 GraphRAG、Redis、MQ、微服务、pgvector、Milvus、训练微调或多 Agent；不以完整 RAG 平台部署作为前置条件。

### WP-02｜逻辑模型到物理数据模型 / DDL 规格

依据冻结逻辑模型提出 Lab 独立数据库的物理表、字段、类型、主外键、唯一约束、索引、JSON/BLOB 使用、版本指针、审计和事务边界；逐项映射至冻结逻辑实体。

必须明确：
- SourceMappingManifest v3 的八个权威输入数组；
- TopicMappingManifest v1 与 SourceTopicMapping 的独立权威性；
- BuildSourceSnapshot 不可变完整枚举、BuildSourceRef 派生索引及双向完整性校验；
- Inventory / Attestation、AmendmentScope / ReviewEvent、Record / Attempt 的版本与状态约束；
- 全局锁序、CAS、事务原子性、outbox 与 fail-closed 行为。

不得擅自把 Lab 逻辑实体映射成正式 OA 九张核心表；不得连接或操作正式 OA 数据库。DDL 仅形成设计稿/候选 SQL，不执行。

### WP-03｜API-01～API-21 实施规格

在冻结的唯一根路径 `/api/lab/v1` 下，将 API 契约拆成可实施的接口矩阵，逐项说明：

- HTTP 方法、路径、用途、调用主体；
- 请求/响应字段、必填/可选、格式与校验；
- 幂等键、CAS 字段、版本/快照前置条件；
- capability、metadata/body 权限边界；
- 事务边界、锁顺序、业务副作用；
- 成功码、错误码、重试语义和审计事件；
- 对应 W/RACE 测试编号。

不得新增与冻结契约冲突的 alias、路径或隐式兼容行为。

### WP-04｜Capability 与角色映射候选

根据 L-007 D-02/D-03、L-008 及冻结 API capability matrix，形成角色—部门—capability 候选矩阵。严格遵守：

- 同 role 维度 OR；同 department 维度 OR；role 与 department 维度 AND；
- metadata_visibility 与 body_visibility 分离；
- 空 allow set 为 DENY；默认拒绝；
- admin 管理角色不自动获得正文读取权；
- CapabilityGrant 是派生判定结果，不是独立授权表；
- PolicyVersion / PolicyDefinition、AccessScopeBinding / PolicyBinding、PrincipalMappingDomain 是权威输入；
- reviewer != creator、publisher != creator；reviewer 可等于 publisher。

所有具体角色映射均标记为候选，必须提交负责人批准后才能实施；不得自行授予权限。

### WP-05｜模型、Embedding 与 JCS 运行规格

对候选模型/运行路线进行可复核比较，至少覆盖 BGE-M3、Qwen3-Embedding-0.6B、BGE-small-zh-v1.5，以及经负责人批准后可考虑的外部 API。

规格必须明确待批准项：
- 模型仓库/精确版本、模型文件 digest；
- tokenizer 版本与行为；
- 向量维度、dtype、归一化；
- 输入长度、截断策略与超长输入错误行为；
- embedding 请求/响应契约、批量、超时、重试和失败语义；
- 模型替换后重建索引的规则；
- 预算、延迟、资源和许可核验。

JCS 方面提出规范化实现库/版本候选、跨语言一致性方案、Golden Vector 清单及 SHA-256 验证流程。具体库、版本和模型路线均不得未经负责人批准冻结。

### WP-06｜环境准备与安装运行手册（仅规格）

形成 Windows 环境修复、依赖准备、端口规划、独立配置、资源限制和安装顺序的可执行手册。应覆盖 JAVA_HOME、Maven Wrapper/安装取舍、Node 24 兼容性、Python venv/pip、MySQL 独立库与受限账号、Ollama/模型或外部 API 方案。

P01-04 只写手册和授权清单，不实际修改环境变量、不安装软件、不下载模型、不连接数据库、不创建数据库或账号、不发起 API 请求。

### WP-07｜实现任务分解与顺序

将后续 P02 候选工作拆分为依赖明确的任务包（可参考 R08 的 P02a 后端 Raw/Retrieval、P02b Wiki 生命周期/权限、P02c 最小 UI 与集成），明确每个任务的输入、输出、前置条件、文件范围、责任成员、阻塞项、测试与退出条件。

任务分解不等于 P02 授权，不得启动代码开发。

### WP-08｜测试策略与验收矩阵

将冻结的 W01–W12、RACE-01～RACE-17 映射到模块、API、数据实体和实施任务；另行记录非阻断补充项 RACE-15-D，不修改七份冻结 Blob。

测试计划应覆盖：
- 单元、集成、API/HTTP、权限正反向测试；
- JCS Golden Vector 与跨语言字节一致性；
- MySQL 真实事务、锁等待、死锁、回滚、故障注入和并发屏障；
- Snapshot/Ref 双向完整性、CAS、Attempt 恢复；
- 模型维度、tokenizer、归一化、超长输入与重建索引；
- 引用证据、无答案/拒答、权限过滤、失效传播、提示注入；
- 性能、Token/费用、构建/更新/审核成本。

未执行的测试必须标记 Not Run，不得将测试设计写成测试通过。

### WP-09｜评测集与 Gold 隔离方案

以负责人接受的 V0.3 数据集作为当前开发集输入，明确开发集、正式测试集和 Gold 的用途隔离。R08 研究方案提出 40 份文档、20 道开发题、60 道锁定测试题及 A/B/C/D 共 240 份正式回答的候选规模；这些规模及执行安排仍须按既有批准状态管理。

正式测试集 Gold 不得进入共享仓库、Wiki 编译或调参上下文。P2-12 外部存储/访问责任、受限评测人员和密钥管理尚需负责人决策；P01-04 只能给出方案及风险比较，不能宣称隔离已实现。

## 4. 必须单独登记的未决事项

至少建立决策登记表，区分“已批准 / 冻结继承 / 候选 / 待负责人决定 / 未授权”：

1. 角色到 capability 的具体映射；
2. JCS 实现库、版本及 Golden Vector；
3. Embedding 模型、精确版本、digest、推理后端与费用预算；
4. P2-12 正式测试集 Gold 的外部存储、访问责任、评测人员及密钥管理；
5. 物理 DDL、独立实验库名称/账号和迁移方案；
6. JAVA_HOME 修复、Maven、Ollama/模型安装、外部 API 付费调用等具体操作授权；
7. RACE-15-D 补充测试规格。

任何候选均不得自动转为已批准决定。若实施规格必须改变 V0.2.7 冻结契约，先提出版本化变更，不得直接覆盖。

## 5. 交付物

至少交付：

1. `docs/design/P01_MVP_IMPLEMENTATION_SPEC_V0.1.md`：主实施规格；
2. `docs/design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.1.md`：物理模型与 DDL 候选规格；
3. `docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.1.md`：API-01～API-21 实施矩阵；
4. `docs/design/P01_MODEL_RUNTIME_JCS_SPEC_V0.1.md`：模型、运行时与 JCS 方案比较；
5. `docs/acceptance/P01_IMPLEMENTATION_TEST_MATRIX_V0.1.md`：W/RACE、RACE-15-D 与新增测试映射；
6. `docs/tasks/P02_IMPLEMENTATION_BREAKDOWN_DRAFT.md`：后续实施任务草案（明确未授权）；
7. `docs/reviews/P01_04_OPEN_DECISIONS_AND_RISKS.md`：未决决策与风险；
8. `docs/deliveries/P01_04_IMPLEMENTATION_SPEC_DELIVERY.md`：交付报告。

上述文件均为 P01-04 候选交付，待独立审查与负责人批准后方可冻结。

## 6. 责任分工

- ChatGPT（02/架构与规格）：牵头规格结构、契约追踪、技术方案和决策选项整理。
- Codex Plus：只读审查物理模型、事务/锁序、API 实施可行性与测试设计；本阶段不写业务代码。
- Antigravity Pro：整理文档、环境证据与 GitHub 交付；本阶段不执行安装或系统修改。
- ChatGPT（03/独立审查）：审查实际规格与冻结契约一致性、风险及可实施性。
- 负责人：唯一最终决策与验收人；审批所有候选选型、权限映射、DDL/安装/预算事项及后续 P02 授权。

## 7. 严格禁止事项

本任务明确禁止：

- 修改 P01-02 七份冻结文件及其 Blob；
- 修改或重写正式 OA 工程、正式 OA 数据库、九张核心表、正式任务书或既有决策；
- 修改 P01-03 V0.3 数据集、Gold、Manifest 或历史版本；
- 修改系统环境变量、安装软件、下载/运行模型；
- 连接任何数据库，创建库/账号，执行 DDL/DML；
- 发起模型推理、外部 API 请求或付费调用；
- 编写/提交 P02 业务代码或执行真实测试；
- 合并 `main`、force push、删除分支、重写历史。

正常提交和推送仅限本任务分支；不得合并 main。遇到分支冲突或基线不一致时停止并报告。

## 8. 验收与退出条件

P01-04 完成需同时满足：

1. 每项实施规格均可追溯到冻结 V0.2.7 条款、P01-03 接受的数据集基线或明确标注的 R08 候选研究。
2. 模块、数据模型、API、权限、模型/JCS、环境、实施顺序、测试和验收标准之间无未解释冲突。
3. 所有未决事项均标记状态、影响、候选方案、负责人决策点；没有把候选写成批准。
4. RACE-15-D 已形成独立补充测试规格，但未修改冻结验收矩阵。
5. 正式测试集 Gold 隔离方案明确标注 P2-12 未决状态。
6. 没有执行安装、模型下载/运行、数据库连接/DDL/DML、代码开发或正式 OA 修改。
7. 完成 ChatGPT 独立规格审查并提交问题闭环。
8. 负责人明确批准 P01-04 交付。

P01-04 验收后进入 P01-05 整体审查；P02 仍须负责人另行明确批准，不能由本任务书、测试计划或 GitHub 提交自动触发。
