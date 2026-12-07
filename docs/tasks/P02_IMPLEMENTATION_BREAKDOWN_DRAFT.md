# P01-04｜WP-07 P02 实施任务分解与依赖顺序草案 V0.1

- **阶段**：P01-04｜MVP 实施规格编制
- **工作包**：WP-07｜实现任务分解与顺序
- **版本状态**：Candidate / Working Draft；待 Codex 技术可行性审查、P01-04 整体审查及负责人验收
- **编制日期**：2026-12-07
- **适用仓库**：\`zoujunh/OA-Knowledge-Lab\`（独立私有实验仓库）
- **任务分支**：\`docs/p01-04-implementation-spec\`
- **授权依据**：L-011
- **P01-02 冻结基线**：\`docs/p01-02-contract-v09\` @ \`0bc14643f50d946971715ecdc9349a59d7d65605\`
- **P01-03 接受基线**：\`fix/p01-03-v03-r2\` @ \`8120745c11c132034f3c2075398b558f92d0aac0\`
- **WP-02～WP-06 输入**：以当前任务分支中已接受版本为准，详见 §2
- **重要声明**：本文件只拆分未来 P02 候选任务，不构成 P02 开发授权、环境操作授权、数据库/DDL 授权、模型下载/推理授权或付费 API 授权。

> 本文将 P01-02 冻结契约、P01-03 接受的数据集基线、WP-01～WP-06 已形成的规格转化为有序实施任务。任何候选技术、角色权限、环境配置或参数均不得因出现在任务分解中而自动成为已批准决定。

---

## 1. 目标、范围与规则

### 1.1 目标

把未来 P02 候选实施拆分为可独立审查、可控制依赖、可验证退出的任务包，明确：

1. 每个任务的目标、输入、输出、前置条件和依赖；
2. 建议责任成员、建议文件范围和 GitHub 协作方式；
3. 必须覆盖的测试类别及其与 WP-08 的追踪关系；
4. 哪些事项被冻结契约或已接受规格约束；
5. 哪些事项仍待负责人决策，未决前必须关闭相关执行路径；
6. 每个阶段的停止条件、失败处理和进入下一批次的门槛。

### 1.2 规划边界

- 规划对象是 OA Knowledge Lab 独立实验原型，不是正式 OA 系统。
- 不改变正式 OA Task 0、九张核心表、认证/RBAC、正式业务决策或数据库。
- 不把 P02 规划、任务拆分、Codex 审查或 GitHub 文档提交解释为 P02 开发授权。
- 首轮按小规模开发集验证路线；R08 的 3–5 份文档为可行性起点，不等于正式实验规模。
- 先完成可复现的 API/CLI 纵向切片，再决定最小 UI；不得先建设复杂 UI 或完整平台。
- 任何模型生成、外部服务、费用、Gold 访问或真实环境操作均须经过对应单独批准。
- 所有测试在实际执行前均为 Planned / Not Run；不得将测试计划写成通过。

### 1.3 任务状态术语

| 状态 | 含义 |
|---|---|
| PLANNED | 仅列入候选计划，未获具体执行授权 |
| BLOCKED_BY_DECISION | 存在负责人待决事项，相关路径必须关闭 |
| READY_AFTER_GATE | 规格和前置决策满足后，仍须获得对应执行授权 |
| IN_PROGRESS | 负责人已授权且实际开始执行 |
| IMPLEMENTED | 实际源码中存在对应实现 |
| BUILT | 有真实构建证据 |
| TESTED | 有真实测试执行记录 |
| INDEPENDENTLY_REVIEWED | 独立审查方已核验实际源码/运行证据 |
| OWNER_ACCEPTED | 负责人明确验收 |

这些状态不可互相替代。本文件编制时所有 P02 任务均为 PLANNED 或 BLOCKED_BY_DECISION。

---

## 2. 规范性输入与追踪基线

| 输入 | 当前接受/冻结对象 | 本文件用途 |
|---|---|---|
| P01-02 技术契约 | V0.2.7 冻结 HEAD \`0bc14643f50d946971715ecdc9349a59d7d65605\` | 权威数据、生命周期、API、权限、锁序、幂等、CAS、失效与安全不变量 |
| P01-03 开发集 | V0.3-R2 Commit \`8120745c11c132034f3c2075398b558f92d0aac0\` | 当前开发集输入基线；不包含 Gold 使用授权 |
| WP-01 总体架构 | \`docs/design/P01_MVP_MODULE_ARCHITECTURE_V0.1.md\` | 12 个模块、数据流、权威/派生边界和模块依赖；当前仍待 P01-04 整体审查 |
| WP-02 物理模型 | \`docs/design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md\` | 候选表、字段、FK、事务、锁序、DDL 依赖；不得执行 DDL |
| WP-03 API 矩阵 | \`docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md\` | API-01～API-21 请求、持久化、错误、锁序与测试追踪 |
| WP-04 权限矩阵 | \`docs/design/P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.2-R1.md\` | Capability 计算不变量与待决角色映射；不得擅自启用候选授权 |
| WP-05 模型/JCS | \`docs/design/P01_MODEL_RUNTIME_JCS_SPEC_V0.2.md\` | 模型身份、token 证据、向量/JCS、Golden Vector 和运行门禁 |
| WP-06 环境手册 | \`docs/design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.4.md\` | Windows、MySQL 8.4 独立实例、Ollama、证据封存、启动顺序与环境授权门禁 |
| R08 研究方案 | \`docs/research/OA_AI_R08_MVP_ARCHITECTURE_PROPOSAL.md\` | P02a/b/c 候选分批方向；仅研究建议，不覆盖冻结规格 |

### 2.1 版本优先级

1. P01-02 V0.2.7 冻结契约优先；未被 V0.2.7 覆盖的累积旧条款继续有效。
2. P01-03 V0.3-R2 是当前开发集基线；不得改动 Gold/Manifest 或擅自扩展数据集。
3. WP-02～WP-06 是 P01-04 已形成并由负责人接受的工作包输入；仍须遵守各自明确保留的待决事项和 Not Run 边界。
4. WP-01 是工作初稿，待 P01-04 整体一致性审查；如与更高优先级冻结契约冲突，以冻结契约为准并登记冲突。
5. R08 只提供候选实施分批与研究方向，不能覆盖上述冻结/接受输入。
6. 发现文件版本、Blob、术语或约束冲突时停止相关任务，记录冲突对象，不自行选择或静默修订。

---

## 3. P02 启动总门禁（P02-G0）

任何一项 P02 实际开发任务开始前，必须同时满足以下条件。任务分解本身不满足任何一项。

| 门禁 | 要求 | 当前状态 |
|---|---|---|
| G0-01 P01-04 完成 | WP-01～WP-09 规格齐备，整体交叉审查完成，负责人验收 | BLOCKED |
| G0-02 P01-05 | 按项目阶段流程完成整体审查及负责人决策 | NOT STARTED |
| G0-03 P02 明确授权 | 负责人单独明确批准 P02 业务代码开发范围、责任成员和起始任务 | NOT AUTHORIZED |
| G0-04 Git 基线 | 核对目标仓库、分支、HEAD、工作树、冻结文件 Blob 与任务范围 | NOT RUN |
| G0-05 环境授权 | 逐项批准所需软件安装、服务注册/启动、路径、端口、ACL、环境变量与回滚方案 | NOT AUTHORIZED |
| G0-06 数据库授权 | 逐项批准 MySQL 8.4 Lab 实例安装/启动、实例身份、数据库/账号创建、DDL、迁移和备份方案 | NOT AUTHORIZED |
| G0-07 模型授权 | 逐项批准模型名称/精确版本/digest、下载、推理后端、资源预算和本机运行 | NOT AUTHORIZED |
| G0-08 外部 API/费用 | 明确供应商、数据传输范围、费用上限、密钥管理及调用授权；未批准则禁用 | NOT AUTHORIZED |
| G0-09 权限决策 | WP-04 中实际影响启用路径的角色/capability 待决项已裁定，或相关路径保持关闭 | PENDING |
| G0-10 数据/Release 决策 | WP-03 的 D-RELEASE-01 等阻断项已裁定，开发集 Release 身份和封存规则可验证 | PENDING |
| G0-11 生成能力 | API-10 生成层仍关闭，除非另有明确批准 | CLOSED |
| G0-12 Gold 隔离 | 正式测试集 Gold 不进入共享仓库、开发 Wiki、提示词、日志或调参上下文；P2-12 未决时不接触 Gold | PENDING |

**通过规则：** G0-01～G0-04 为 P02 总体进入门槛；G0-05～G0-12 按具体任务逐项适用。即使 P02 总体获准，也不代表所有安装、DDL、模型、付费调用和 Gold 访问自动获准。任何一个任务的专属门禁未通过，该任务保持 BLOCKED_BY_DECISION，不得以“先实现后补审批”绕过。

---

## 4. 总体实施分批

| 批次 | 目标 | 主要范围 | 退出条件 |
|---|---|---|---|
| P02a｜Raw 与 Retrieval 后端纵向切片 | 建立可重复导入、检索和证据验证的最小后端能力 | 工程骨架、权威持久化、Principal/Capability 基础、Raw 生命周期、分块、Embedding、BM25/Dense、证据与实验记录 | 构建/重启可复现；允许的 Raw 输入可重复导入；检索结果可定位到原文；权限/失效门禁有效；W/RACE 适用测试有真实证据 |
| P02b｜Wiki 生命周期与权限闭环 | 建立双输入快照、候选 Build、验证、人工审核、发布、失效与重建闭环 | Topic/Source Mapping、Snapshot/Entry/Ref、API-04～07、Claim/Scope 依赖、Generation/Index、贡献追踪 | 两来源构建和证据追溯可验证；快照双向完整；审核/发布职责分离；失效立即关闭旧内容；并发/CAS/崩溃恢复通过 |
| P02c｜最小 UI 与集成 | 在稳定 API 上提供必要的操作和查看界面 | Vue 最小壳、Raw 管理、Wiki 浏览、检索/证据展示、实验记录/导出入口 | 前后端契约一致；UI 不绕过服务端权限；核心路径可操作；不引入未批准生成或 Gold 功能 |
| P03｜真实实验与独立测试 | 在开发集冻结及测试集隔离条件下执行实验 | WP-08 测试执行、受控实验运行、盲评、性能/成本/安全证据 | 运行证据完整、失败可解释、Gold 隔离有效、独立审查通过 |
| P04｜原型验收 | 根据真实证据决定 Wiki 方案价值 | 结果分析、成本/收益、风险、保留/简化/放弃建议 | 负责人验收原型并决定后续方向；R09 汇总结论 |

P02a、P02b、P02c 是候选批次，不要求机械地完全串行。只有接口/数据依赖明确且不同团队不争用同一文件或环境时，才可并行；并行必须由任务负责人批准并保持单一集成责任人。

---

## 5. P02a｜Raw 与 Retrieval 后端任务

### A-00｜实施启动与基线核验

- **目标**：确认 P02-G0 及本批次专属门禁满足。
- **输入**：P01-04 最终接受基线、GitHub 任务分支、WP-06 环境手册、负责人授权记录。
- **输出**：实施启动记录、基线 SHA/Blob 清单、授权清单、回滚与停止条件。
- **建议责任**：ChatGPT 负责规格核对；Codex 核验后端/数据库技术输入；Antigravity 协调记录；负责人批准。
- **依赖**：P02-G0 全部适用门禁。
- **建议文件范围**：仅新增 \`docs/implementation/P02A_BASELINE_AND_AUTHORIZATION.md\` 或等效实施记录；不得改冻结规格。
- **验证/退出**：每项门禁有批准证据或明确 BLOCKED；冻结 Blob 核对无差异；不满足即停止，不创建项目代码。
- **状态**：PLANNED / BLOCKED。

### A-01｜后端工程骨架与可重复构建

- **目标**：建立独立 Lab Java 后端工程及最小启动/健康探针。
- **输入**：WP-01 模块边界、WP-03 API 全局约定、WP-06 Java/Maven/端口方案。
- **输出**：最小 Spring Boot 工程、配置分层、统一响应/错误外形、健康探针、构建说明。
- **建议责任**：Codex 主责；ChatGPT 审查依赖与架构边界；Antigravity 协调文档。
- **依赖**：A-00；Java/Spring Boot 精确版本及安装/运行授权；不得复用正式 OA 配置。
- **候选文件范围**：\`backend/pom.xml\`、\`backend/src/main/java/**/LabApplication.java\`、配置模板、健康探针、构建脚本及测试；实际包名待代码仓库基线确认。
- **验证**：干净构建、启动/停止/重启、健康探针、缺失配置失败关闭、无正式 OA 数据源/密钥引用。
- **退出**：可在获批 Lab 环境重复构建与启动；无环境授权则只保留任务，不执行。
- **状态**：PLANNED / BLOCKED。

### A-02｜MySQL Lab 迁移与权威持久化底座

- **目标**：在独立 MySQL 8.4 Lab 实例中实现 WP-02 已接受物理模型的迁移和数据库访问。
- **输入**：WP-02 V0.2、WP-06 V0.4、冻结锁序、事务和连接身份规则。
- **输出**：版本化迁移脚本、受限 Lab 数据库主体、连接身份探针、事务/锁/回滚验证报告。
- **建议责任**：Codex 主责数据库与迁移；ChatGPT 独立审查 DDL/FK/事务；Antigravity 维护交付记录；负责人批准所有环境和数据库操作。
- **依赖**：A-00、A-01；G0-06 单独明确授权。MySQL 8.4 仅为方案方向已接受，不等于已授权安装、服务操作、建库、账号或 DDL。
- **候选文件范围**：\`backend/src/main/resources/db/migration/**\`、数据库访问层、迁移配置、测试容器/测试配置（是否采用须另审）；不得连接正式 OA。
- **验证**：完整空库迁移、外键/唯一键/CHECK、事务全成全败、CAS、锁序、死锁/回滚/恢复、连接池重连身份；所有真实数据库测试须记录实例身份与证据。
- **退出**：WP-02 约束逐项落实且实际数据库验证通过；任一 FK/锁序/事务不符则停止迁移。
- **状态**：PLANNED / BLOCKED_BY_DECISION。

### A-03｜Principal 解析、Capability 与策略保护基础

- **目标**：按冻结契约实现服务端 Principal、权限输入读取、CapabilityDecision、Guard 与最终授权复核。
- **输入**：P01-02 权限契约、WP-03 §2、WP-04 V0.2-R1、WP-02 权限相关表。
- **输出**：服务端 Principal 解析、策略/映射读取、拒绝默认、metadata/body 分离、PolicyGuard/PrincipalMappingGuard 保护、审计。
- **建议责任**：Codex 后端实现；ChatGPT 审查授权谓词；负责人裁定 WP-04 待决矩阵。
- **依赖**：A-02；G0-09。角色候选未批准时不得硬编码为正式权限；仅允许在单独批准的模拟身份测试夹具中运行。
- **候选文件范围**：\`backend/src/main/java/**/security/**\`、\`authorization/**\`、相关 mapper/service/test。
- **验证**：默认拒绝、role OR / department OR / role 与 department AND、空 allow set DENY、metadata/body 分离、admin 不自动获得正文权限、撤销并发与响应前复核、Guard 锁序。
- **退出**：每条启用路径具有明确批准的 capability 映射和正反向测试；否则保持受影响 API 关闭。
- **状态**：PLANNED / BLOCKED_BY_DECISION。

### A-04｜JCS、Hash、内容对象与证据身份底层

- **目标**：实现 WP-05 规定的严格 JSON 预校验、JCS/SHA-256 和内容/证据身份封装。
- **输入**：WP-02 JCS/Manifest/Snapshot 存储约定、WP-05 V0.2 R3、冻结 Golden Vector。
- **输出**：StrictJsonPrevalidator、JCS 适配层、Hash 服务、内容对象摘要校验、跨语言向量测试夹具。
- **建议责任**：Codex 实现 Java 适配器；ChatGPT 审查字节级语义；Antigravity 维护向量材料。
- **依赖**：A-01；涉及数据库持久化时依赖 A-02；JCS 库及精确版本须先通过 WP-05 决策门禁。
- **候选文件范围**：\`backend/src/main/java/**/canonicalization/**\`、\`hashing/**\`、\`storage/**\`、\`backend/src/test/**/golden/**\`。
- **验证**：WP-05 全部 Golden Vector、重复 JSON key/Unicode/精确数值边界、负零、舍入临界、字节序、SHA-256；Java 与 Node/Python 交叉比对。离线向量核对不替代生产适配器集成测试。
- **退出**：逐项向量一致且错误输入 fail closed；否则所有依赖 JCS 身份的写路径关闭。
- **状态**：PLANNED / BLOCKED_BY_DECISION。

### A-05｜Raw 文档存储与生命周期最小闭环

- **目标**：实现允许启用的 Raw 文档导入、版本、关系、审核、发布、撤回和元数据读取路径。
- **输入**：WP-02 Raw 表结构、WP-03 API-01/02/03/14/15/16、WP-04 capability 候选、P01-03 开发集。
- **输出**：Raw 文档领域服务、内容存储接口、版本不可变性、审核/发布事件、来源映射投影与失效事件。
- **建议责任**：Codex 主责；ChatGPT 审查生命周期与失效事务；负责人裁定 Release 生命周期和角色映射。
- **依赖**：A-02、A-03、A-04；D-RELEASE-01 必须先解决。API-01/02 成功路径在 Release 可追加/封存规则未批准前保持关闭；不得发明未入 Release 的成功替代流程。
- **候选文件范围**：\`backend/src/main/java/**/document/**\`、\`review/**\`、\`release/**\`、内容存储适配器、迁移/mapper/test。
- **验证**：原始字节与 Canonical hash、不可变版本、关系方向/无环、reviewer != creator、publisher != creator、撤回立即失效、Release 成员不可变、事务回滚。
- **退出**：所有启用 API 具备完整审计、CAS、权限和失效闭包；Release 未决路径不得启用。
- **状态**：PLANNED / BLOCKED_BY_DECISION。

### A-06｜Chunk 规范化与分块管线

- **目标**：将获准的 Raw/Canonical 文本按固定版本规则转换为可定位 Chunk。
- **输入**：WP-02 Chunk/Section/Evidence 表、WP-05 tokenizer/长度/截断规则、A-05 内容版本。
- **输出**：确定性分块器、Chunk 元数据、原文章节/偏移映射、分块版本与摘要。
- **建议责任**：Codex 实现；ChatGPT 审查可复现性与证据定位。
- **依赖**：A-04、A-05；模型 tokenizer/分块参数需有明确批准值。R08 的 384 tokens/0 overlap 仅是候选起点，不自动冻结。
- **候选文件范围**：\`backend/src/main/java/**/chunking/**\`、\`backend/src/test/**/chunking/**\`。
- **验证**：重复执行输出稳定、无静默截断、超长输入拒绝/分段策略符合批准规则、offset 与原文可往返验证、章节边界和 Unicode 测试。
- **退出**：Chunk 能稳定追溯到 DocumentVersion、SectionVersion 和原文坐标；否则禁止进入 Embedding。
- **状态**：PLANNED / BLOCKED_BY_DECISION。

### A-07｜Embedding 模型运行时适配

- **目标**：建立受控模型客户端，验证输入、实际执行身份、Token 证据、向量输出和失败语义。
- **输入**：WP-05 模型候选与运行身份、WP-06 Ollama/本机资源门禁、A-06 Chunk。
- **输出**：模型适配接口、运行身份记录、受控请求/响应、Token/执行证据、模型错误分类。
- **建议责任**：Codex 实现 Java 客户端与测试；ChatGPT 审查运行身份和证据链；负责人批准模型和运行环境。
- **依赖**：A-06；G0-07；安装/下载/推理必须另行授权。外部 API 另受 G0-08 限制。
- **候选文件范围**：\`backend/src/main/java/**/embedding/**\`、模型客户端、配置模板和 mock 测试；不得提交密钥或真实受限输入。
- **验证**：模型 digest/Tokenizer/前缀/Pooling/维度/dtype/归一化匹配；超长输入拒绝；运行身份绑定实际输入；证据不足时继承 WP-05 的 not_reproducible 及 null 字段规则，并阻止要求可复现的持久化/索引启用。
- **退出**：模型身份和向量语义可复核，错误/超时不产生伪成功；否则 Dense 路径保持关闭。
- **状态**：PLANNED / BLOCKED_BY_DECISION。

### A-08｜Embedding 持久化与精确 Dense 检索

- **目标**：持久化获准的 Float32 向量并实现首轮 exact cosine/dense 检索。
- **输入**：WP-02 向量表、WP-05 向量表示/归一化规则、A-06/A-07。
- **输出**：向量读写、模型空间隔离、精确相似度计算、可重建索引元数据。
- **建议责任**：Codex 主责；ChatGPT 审查数值与数据一致性。
- **依赖**：A-02、A-07；模型维度/dtype/归一化必须已批准。
- **候选文件范围**：\`backend/src/main/java/**/vector/**\`、\`retrieval/dense/**\`、对应 mapper/test。
- **验证**：WP-05 Golden Vector、零范数/NaN/Inf/维度不符拒绝、字节长度与 hash、模型空间隔离、重建一致性、排序稳定性。
- **退出**：同一输入和模型身份得到可复核向量与排序；容量/性能超目标时只提交测量与候选优化，不擅自引入 ANN/新基础设施。
- **状态**：PLANNED / BLOCKED_BY_DECISION。

### A-09｜BM25 索引与关键词检索

- **目标**：建立 Raw 文档 BM25 派生索引及可重建流程。
- **输入**：WP-01 M12、WP-05/环境兼容性门禁、A-05/A-06。
- **输出**：Lucene BM25 索引适配器、Analyzer/索引版本、增量更新与重建接口。
- **建议责任**：Codex 实现；ChatGPT 审查索引权威边界。
- **依赖**：A-05、A-06；Lucene 精确版本、JDK 兼容性和许可证须核验。
- **候选文件范围**：\`backend/src/main/java/**/retrieval/bm25/**\`、索引任务与测试。
- **验证**：索引可完全重建、内容更新/撤回后旧索引不泄露、权限/生命周期先于结果交付、索引不可用时按契约失败关闭。
- **退出**：索引只作派生数据，MySQL 权威状态始终裁决结果；无权限或失效内容不得返回。
- **状态**：PLANNED / BLOCKED。

### A-10｜统一 Retrieval Orchestrator 与候选集约束

- **目标**：实现 API-08 的受控 Raw BM25/Dense 检索编排。
- **输入**：WP-03 API-08、WP-04 capability 规则、A-03、A-08、A-09。
- **输出**：统一候选集、实验组路由、Top-K/预算限制、服务端时点与身份校验、QueryRun 绑定。
- **建议责任**：Codex 实现；ChatGPT 审查冻结 API 输入和权限门禁。
- **依赖**：A-03、A-08、A-09、A-12 的受控 Run/Input 解析能力；D-RELEASE-01 和相关时点配置决策。
- **候选文件范围**：\`backend/src/main/java/**/retrieval/**\`、\`experiment/**\`、API controller/service/test。
- **验证**：A/B/C/D 仅按批准配置执行；C/D 共用总候选额度；客户端 asOf/Principal/Generation 注入拒绝；查询前和响应前权限/来源/代次复核；失败不伪装成正确拒答。
- **退出**：检索候选、来源版本、generation 和实验配置均可追溯；所有不确定性 fail closed。
- **状态**：PLANNED / BLOCKED。

### A-11｜Evidence Builder 与 API-09 证据详情

- **目标**：把候选检索结果转换为可核验原文证据，并实现受控证据详情读取。
- **输入**：WP-03 API-09、WP-02 EvidenceAnchor/Use、A-05/A-10。
- **输出**：证据坐标校验、原文引用、hash 校验、EvidenceUse、响应前最终复核。
- **建议责任**：Codex 实现；ChatGPT 独立审查引用支持与权限边界。
- **依赖**：A-03、A-04、A-05、A-10。
- **候选文件范围**：\`backend/src/main/java/**/evidence/**\`、\`api/evidence/**\`、测试。
- **验证**：版本/hash/章节/offset/quote 可复核；无权证据 404/403 按冻结语义处理；失效、撤回或权限变化不得返回正文；不得信任模型生成引用。
- **退出**：每条输出证据可追溯到不可变原文版本和坐标；失败不返回不完整或越权正文。
- **状态**：PLANNED。

### A-12｜ExperimentRun、QueryRun 与可复现运行记录

- **目标**：记录实验配置、唯一 Run/InputReference、查询运行、候选、证据和结果。
- **输入**：WP-02 实验表、WP-03 API-11/12/13、WP-05 ModelArtifact 证据、WP-09 Gold 隔离边界。
- **输出**：受控实验运行记录、不可变 QueryRun、证据/候选关联、脱敏读取和导出元数据。
- **建议责任**：Codex 实现；ChatGPT 审查可复现性和敏感数据边界。
- **依赖**：A-02～A-04；API-08 依赖本任务的唯一 Run/Input 解析；WP-09 的开发集/Gold 边界。
- **候选文件范围**：\`backend/src/main/java/**/experiment/**\`、运行记录/导出服务及测试。
- **验证**：Run 与 InputReference 唯一绑定；拒绝跨 Release/域猜测输入；模型 Token 证据不足按 WP-05 规则处理；Gold 不进入日志、共享仓库或普通导出。
- **退出**：原始运行配置、代码 SHA、数据哈希、模型身份、实际输入/证据和失败均可追溯。
- **状态**：PLANNED / BLOCKED。

### A-13｜API-10 生成层启用门禁（默认不实施）

- **目标**：明确生成层关闭状态，避免 QA API 被误实现为默认模型调用。
- **输入**：WP-03 API-10、WP-04 D06、WP-05 模型/Token 证据、WP-06 数据传输/费用边界。
- **输出**：禁用行为与接口测试；如未来启用，另行提交 provider、模型、数据传输、预算和安全方案。
- **建议责任**：Codex 仅实现契约要求的关闭/拒绝行为；ChatGPT 审查；负责人单独批准未来启用。
- **依赖**：当前生成未获批准。
- **候选文件范围**：API-10 对应 controller/service/test；不得加入真实 provider 调用。
- **验证**：无外部/本机模型生成请求、无生成运行记录、拒绝行为符合 WP-03；日志不泄露输入正文或密钥。
- **退出**：生成能力保持关闭且可验证；启用必须另有负责人批准。
- **状态**：BLOCKED_BY_DECISION。

---

## 6. P02b｜Wiki 生命周期、权限与失效任务

### B-00｜P02a 输出与 Wiki 入口前置核验

- **目标**：确认 Raw、权限、JCS、Experiment/Run、索引与证据底座达到 Wiki 开发前置条件。
- **输入**：P02a 各任务交付、构建/测试证据、WP-02～WP-05。
- **输出**：P02b 入口核验清单、未解决缺陷、接口/表结构冻结点。
- **建议责任**：ChatGPT 组织架构核对；Codex 提供实现证据；Antigravity 整理交付；负责人决定是否继续。
- **依赖**：A-00～A-12 适用子集完成并通过独立审查。
- **验证**：Raw 来源身份、权限、快照依赖、幂等/锁序、索引和证据路径可运行；未达标不进入 Wiki 写路径。
- **状态**：PLANNED。

### B-01｜SourceMappingManifest 与 TopicMappingManifest 权威投影

- **目标**：实现来源输入投影和主题成员映射的独立权威管理。
- **输入**：冻结 Manifest 规则、WP-02 SourceTopicMapping/映射表、WP-03 API-04/07/15/16/18～21。
- **输出**：确定性 Manifest 生成、版本/hash、完整受影响主题闭包和 CAS 更新。
- **建议责任**：Codex 实现；ChatGPT 审查规范化、锁序和失效闭包。
- **依赖**：A-02～A-05；Release/Claim/Scope/权限阻断事项已裁定。
- **候选文件范围**：\`backend/src/main/java/**/mapping/**\`、manifest、transaction、mapper/test。
- **验证**：SourceMappingManifest 固定八数组；TopicMapping 独立权威；版本/hash 与冻结 JCS 一致；完整受影响主题集合无遗漏；无关主题不变。
- **退出**：所有权威输入变化和完整失效闭包同事务提交；派生索引可异步但不可继续服务旧代次。
- **状态**：PLANNED / BLOCKED。

### B-02｜ClaimInventory、Attestation、AmendmentScope 与 ScopeReview

- **目标**：实现 API-18～API-21 的不可变 Claim/Scope 版本与审核历史。
- **输入**：WP-02 Claim/Scope 表、WP-03 API-18～21、WP-01 M05、冻结生命周期规则。
- **输出**：Inventory CAS、Attestation、Scope 双投影、ReviewEvent、相关 Topic 失效。
- **建议责任**：Codex 实现；ChatGPT 审查历史引用和生命周期冲突。
- **依赖**：A-02～A-05、B-01；WP-02/WP-03 对 O01、Scope 历史引用等待决项必须按批准结果处理。
- **候选文件范围**：\`backend/src/main/java/**/claim/**\`、\`scope/**\`、\`review/**\`、mapper/test。
- **验证**：双 CAS、不可变历史、唯一终态审核、当前投影一致、旧 Inventory/Scope 失效传播；未决语义不得擅自选值。
- **退出**：历史事实与当前指针清晰分离；任何无法裁定的投影/引用语义使相关写路径保持关闭。
- **状态**：PLANNED / BLOCKED。

### B-03｜TopicMapping 与 Build 创建（API-04）

- **目标**：按冻结锁序捕获完整来源集合及双 Manifest，原子创建 Build、Snapshot、Entry、Ref。
- **输入**：WP-02 Snapshot/Entry/Ref 模型、WP-03 API-04、B-01/B-02。
- **输出**：候选 WikiBuild、不可变 Snapshot 根与规范化 Entry、派生 Ref。
- **建议责任**：Codex 实现；ChatGPT 审查锁序、事务和双向完整性。
- **依赖**：A-02～A-05、A-11、B-01/B-02。
- **候选文件范围**：\`backend/src/main/java/**/wiki/build/**\`、snapshot/manifest mapper/test。
- **验证**：空主题不建 Build；完整来源集合锁后 current-read 复核；根 JCS bytes/hash 权威；Entry 是规范化物化；Ref 是派生索引；缺失/重复/额外/错绑 fail closed；创建全成全败。
- **退出**：API-04 创建的三层对象可双向验证且同事务提交；不得只验证 Ref 或 Entry 单边。
- **状态**：PLANNED。

### B-04｜Wiki Build 内容准备与候选索引代次

- **目标**：在权威 Build 快照之外准备候选 Wiki 内容和 SearchIndexGeneration。
- **输入**：B-03 Snapshot、A-06～A-09、WP-05 模型身份、WP-02 IndexGeneration。
- **输出**：候选 artifact、output hash、候选索引代次及可重建状态。
- **建议责任**：Codex 实现；ChatGPT 审查不可变输入和派生索引边界。
- **依赖**：B-03；模型/索引参数获批；生成内容如需 LLM 则必须另行批准，否则只允许已批准的非生成式构建路径。
- **候选文件范围**：\`backend/src/main/java/**/wiki/compiler/**\`、\`indexing/**\`、artifact 存储适配器。
- **验证**：产物绑定 Snapshot root/hash、schema/prompt/model 身份；候选索引可重建；索引 ready 前不可通过 API-05；失败不创建 Contribution、不改变 active pointer。
- **退出**：候选产物与索引完整绑定、可校验；不能通过模型生成门禁时保持禁用。
- **状态**：PLANNED / BLOCKED。

### B-05｜API-05 Validate 与不可变 ValidationEvent

- **目标**：对候选 Build 执行来源、产物、权限、索引和代次校验并持久化不可变事件。
- **输入**：WP-02 ValidationEvent FK、WP-03 API-05、B-03/B-04。
- **输出**：ValidationEvent、result/hash、当前校验事件指针。
- **建议责任**：Codex 实现；ChatGPT 审查事件主键、FK、唯一性与重校验规则。
- **依赖**：B-03/B-04。
- **候选文件范围**：\`backend/src/main/java/**/wiki/validation/**\`、event mapper/service/test。
- **验证**：Build/output/Snapshot 复合绑定；重复请求幂等；新校验不可覆盖旧事件；重校验按契约清理当前审核头但保留历史；失败事务无半成品。
- **退出**：事件 FK 指向真实 Build 与 Snapshot 身份，所有一致性检查可复现。
- **状态**：PLANNED。

### B-06｜API-06 Review 与职责分离

- **目标**：实现候选 Build 审核，审核结论绑定唯一有效 ValidationEvent。
- **输入**：WP-02 ReviewEvent、WP-03 API-06、WP-04 已批准角色映射、B-05。
- **输出**：不可变 ReviewEvent、审核人/结论/时间、当前审核指针。
- **建议责任**：Codex 实现；ChatGPT 审查；负责人批准具体审核角色。
- **依赖**：B-05；角色 capability 待决项已批准。
- **候选文件范围**：\`backend/src/main/java/**/wiki/review/**\`、event mapper/service/test。
- **验证**：reviewer != creator；审核唯一终态；只能审核当前有效校验事件；重复审核/竞争返回契约错误；审核历史不可变。
- **退出**：ReviewEvent 可追溯到实际 ValidationEvent，且不能由客户端伪造 reviewer/time/hash。
- **状态**：PLANNED / BLOCKED。

### B-07｜API-07 发布、PublicationEvent 与 Generation CAS

- **目标**：原子发布经过验证和批准的候选 Build。
- **输入**：WP-02 Contribution/Generation/PublicationEvent、WP-03 API-07、B-03～B-06。
- **输出**：WikiContribution、TopicGeneration active 指针、publication_generation、PublicationEvent。
- **建议责任**：Codex 实现；ChatGPT 独立审查事务/锁序/CAS；负责人验收。
- **依赖**：B-03～B-06；所有来源/权限/审核/索引/Generation 门禁均通过。
- **候选文件范围**：\`backend/src/main/java/**/wiki/publication/**\`、事务/mapper/test。
- **验证**：完整锁序；E/N/B CAS；API-04/05 返回值 If-Match；双 Manifest 与 Snapshot 根重验；唯一事件与 Outcome；并发发布仅一个胜出；任何失败不创建 Contribution、不推进 active pointer。
- **退出**：权威发布事务全成全败，旧/过期候选拒绝，不能回退旧索引。
- **状态**：PLANNED。

### B-08｜来源/权限/Scope 变化的完整失效传播

- **目标**：对 Raw 发布/撤回、TopicMapping、ACL/Policy、PrincipalMapping、Claim/Scope 变化执行完整受影响主题失效。
- **输入**：WP-02 事务闭包、WP-03 API-03/15/16/19～21、WP-04 失效规则、WP-01 数据流。
- **输出**：同事务更新 Source/Topic Manifest、Epoch/Generation/Availability、双指针失效；异步派生索引清理任务。
- **建议责任**：Codex 实现；ChatGPT 审查闭包枚举和并发；负责人批准未决语义。
- **依赖**：A-03～A-05、B-01/B-02/B-07。
- **候选文件范围**：\`backend/src/main/java/**/invalidation/**\`、mapping/guard/event、测试。
- **验证**：关联主题全部失效、无关主题不变；权限撤销即时生效；索引未清理前也不得返回旧数据；失败事务全回滚；异步清理可重试但不能推迟权威失效。
- **退出**：完整闭包可审计、可重放且无遗漏；任何不完整依赖图 fail closed。
- **状态**：PLANNED。

### B-09｜Rebuild、IndexGeneration 与故障恢复

- **目标**：实现失效后重建、候选索引切换、失败重试和崩溃恢复。
- **输入**：WP-02 SearchIndexGeneration/TopicGeneration、WP-06 封存与恢复规格、WP-08 故障注入矩阵。
- **输出**：可重建任务、索引代次状态、恢复日志和一致性巡检。
- **建议责任**：Codex 实现；ChatGPT 审查状态机与恢复；负责人批准文件账本/备份等实现选项。
- **依赖**：B-04、B-07、B-08；WP-06 目标环境故障注入门禁。文件账本协议未通过前不得作为已验证持久化机制。
- **候选文件范围**：\`backend/src/main/java/**/indexing/**\`、\`recovery/**\`、巡检脚本/测试。
- **验证**：中断恢复、孤儿产物、账本失配、重复重放、索引代次错绑、旧候选拒绝、不可用状态不回退。
- **退出**：恢复后权威状态与派生索引可核对；不能证明一致性则保持主题 unavailable。
- **状态**：PLANNED / BLOCKED。

---

## 7. P02c｜最小 UI 与前后端集成任务

### C-00｜API 与 UI 范围冻结

- **目标**：在 API 实现稳定后确认最小 UI 页面与权限投影。
- **输入**：WP-03 API 矩阵、WP-04 最终批准权限、P02a/P02b 实际 API 状态。
- **输出**：页面清单、路由/组件范围、字段白名单、交互状态、错误呈现规则。
- **建议责任**：Antigravity 主责；Codex 核对 API DTO；ChatGPT 审查契约和安全边界。
- **依赖**：P02a 核心 API 已稳定；对应 capability 已批准。
- **候选页面**：Raw 资料管理、Wiki 主题/版本浏览、检索与证据展示、实验运行与结果查看。页面数量以最小可验证闭环为准。
- **退出**：UI 不依赖未冻结 DTO，不暴露内部 Guard/存储键/受限字段；API-10 默认关闭。
- **状态**：PLANNED。

### C-01｜Vue 工程与受控会话外壳

- **目标**：创建最小 Vue 3 / TypeScript / Vite 页面壳及 API client。
- **输入**：WP-06 Node/Vite 版本门禁、WP-03 统一响应、批准的实验身份方案。
- **输出**：路由、API client、统一错误/traceId 展示、基础布局。
- **建议责任**：Antigravity 主责；ChatGPT 审查；Codex 提供 API 契约。
- **依赖**：C-00、Node 安装/运行授权；不得复用正式 OA 登录或密钥。
- **候选文件范围**：\`frontend/**\`。
- **验证**：构建、刷新路由、API 错误处理、未授权字段不渲染、无客户端自定义 Principal/role。
- **状态**：PLANNED / BLOCKED。

### C-02｜Raw 与 Wiki 浏览/管理界面

- **目标**：提供获批 API 支持的 Raw 版本、审核状态、Wiki Build/Contribution 浏览。
- **输入**：P02a Raw API、P02b Wiki API、字段白名单和 capability。
- **输出**：最小列表/详情/状态视图和受控操作入口。
- **建议责任**：Antigravity 主责；Codex 保证 API 契约；ChatGPT 审查权限展示。
- **依赖**：C-01、相关 API 稳定且经独立审查。
- **验证**：无权资源不泄露；前端隐藏按钮不替代服务端授权；审核/发布按钮仅对有权身份展示，后端仍二次校验。
- **状态**：PLANNED。

### C-03｜检索、证据与实验结果界面

- **目标**：展示检索结果、证据来源、实验运行和脱敏导出。
- **输入**：API-08/09/11/12/13、WP-09 数据边界。
- **输出**：检索表单、证据引用视图、实验结果和导出入口。
- **建议责任**：Antigravity 主责；Codex API；ChatGPT 审查证据和数据泄露。
- **依赖**：A-10～A-12、C-01；Gold 不得显示或可下载。
- **验证**：证据版本/章节定位清晰；拒绝/失败不伪装无答案；日志与导出脱敏；Gold 与正式测试题不可见。
- **状态**：PLANNED。

### C-04｜前后端集成与回归

- **目标**：对最小 UI 路径执行真实 API 联调和跨层回归。
- **输入**：P02a/P02b 已审查 API、UI、WP-08 测试矩阵。
- **输出**：联调记录、缺陷清单、修复与回归证据。
- **建议责任**：Antigravity 集成主责；Codex 修复后端问题；ChatGPT 独立审查。
- **依赖**：C-01～C-03、环境/数据库授权、WP-08 对应测试已获执行授权。
- **验证**：端到端角色边界、错误码、幂等、CAS、证据引用、失效后 UI 不展示旧内容。
- **状态**：PLANNED。

---

## 8. 跨批次依赖与建议执行顺序

### 8.1 依赖图

\`\`\`mermaid
flowchart TD
  G0["P02-G0：P01-04 / P01-05 / P02 与专项授权"] --> A01["A-01 工程骨架"]
  A01 --> A02["A-02 MySQL 迁移与持久化"]
  A01 --> A04["A-04 JCS / Hash"]
  A02 --> A03["A-03 Principal / Capability"]
  A02 --> A05["A-05 Raw 生命周期"]
  A03 --> A05
  A04 --> A05
  A05 --> A06["A-06 Chunking"]
  A06 --> A07["A-07 Embedding Runtime"]
  A07 --> A08["A-08 Dense"]
  A06 --> A09["A-09 BM25"]
  A03 --> A12["A-12 Experiment / QueryRun"]
  A05 --> A12
  A08 --> A10["A-10 Retrieval Orchestrator"]
  A09 --> A10
  A12 --> A10
  A10 --> A11["A-11 Evidence"]
  A05 --> B01["B-01 Manifest / Topic Mapping"]
  B01 --> B02["B-02 Claim / Scope"]
  B02 --> B03["B-03 Build + Snapshot"]
  A11 --> B03
  B03 --> B04["B-04 Wiki artifact / index"]
  B04 --> B05["B-05 Validate"]
  B05 --> B06["B-06 Review"]
  B06 --> B07["B-07 Publish"]
  B07 --> B08["B-08 Invalidation"]
  B08 --> B09["B-09 Rebuild / Recovery"]
  A10 --> C00["C-00 UI Contract"]
  B07 --> C00
  C00 --> C01["C-01 UI Shell"]
  C01 --> C02["C-02 Raw / Wiki UI"]
  C01 --> C03["C-03 Retrieval / Experiment UI"]
  C02 --> C04["C-04 Integration"]
  C03 --> C04
\`\`\`

该图表达逻辑依赖，不代表每个任务必须独占串行执行。A-08 与 A-09 在共同输入稳定后可并行；C-02/C-03 可在 API 分别稳定后并行。B-07 发布依赖完整 B-03～B-06 与全部权威门禁，不允许跳步。

### 8.2 建议里程碑

| 里程碑 | 完成条件 | 之后允许考虑 |
|---|---|---|
| M0｜P02 准入 | P02-G0 与任务专项授权通过 | A-01 |
| M1｜持久化与安全底座 | A-01～A-04 达到各自退出条件 | A-05 |
| M2｜Raw 纵向切片 | A-05/A-06/A-09/A-11 的适用路径通过测试 | A-07/A-08/A-10 |
| M3｜Raw Retrieval 可复现 | A-07/A-08/A-10/A-12 适用路径通过测试 | B-01～B-04 |
| M4｜Wiki 候选可验证 | B-01～B-05 完成并通过测试 | B-06 |
| M5｜Wiki 审核发布闭环 | B-06/B-07/B-08 完成并通过测试 | B-09、P02c |
| M6｜最小 UI 集成 | C-01～C-04 完成并通过测试 | P03（另行授权） |

### 8.3 可并行任务

仅在文件范围、数据库迁移、环境和 API 契约不冲突时允许并行：

- A-04 JCS/Hash 与 A-02 数据访问接口设计可分离准备，但真实集成必须按依赖顺序。
- A-08 Dense 与 A-09 BM25 可在 Chunk/身份契约稳定后并行。
- WP-08 测试用例细化可与 P02 规划并行，但测试执行仍需授权。
- C-02 与 C-03 可在 API 契约稳定后并行。
- 不允许 Codex 与 Antigravity 同时修改同一接口 DTO、迁移脚本或共享配置而没有单一负责人。

---

## 9. 文件范围与 GitHub 协作建议

### 9.1 未来代码范围（仅候选）

| 区域 | 主要责任 | 说明 |
|---|---|---|
| \`backend/**\` | Codex | Java API、领域服务、事务、数据库、模型客户端、测试 |
| \`frontend/**\` | Antigravity | Vue 页面、组件、路由、API client、UI 联调 |
| \`datasets/**\` | 按负责人批准的数据任务 | 当前 V0.3-R2 基线只读；不得写入 Gold/Manifest |
| \`docs/implementation/**\` | ChatGPT 规格牵头、全员协作 | 实施计划、接口冻结点、实施决策 |
| \`docs/reviews/**\` | 独立审查方 | Codex 自检与 ChatGPT 独立审查分开记录 |
| \`docs/deliveries/**\` | 实际交付责任人 | 只记录可核验的文件、Commit、测试证据和状态 |

上述路径是候选边界，不代表当前仓库已存在对应目录，也不授权创建 P02 代码。

### 9.2 分支与提交建议

- P02 获准后再创建实施分支；分支名由实际授权任务决定，不在本阶段创建。
- 每个可独立审查任务使用小范围提交，提交说明包含任务 ID。
- 后端与前端通过冻结 DTO/契约协作；变更 API 契约须先走版本化规格审查，不得只改一端。
- 所有成员直接在 GitHub 对应任务分支通过 Commit/PR 交付和交流；重要讨论沉淀为 Issue/PR 评论或 Markdown 决策记录。
- 不 force push、不删除历史、不直接合并 main；是否合并 P01-04 分支或建立 P02 集成分支，待 P02 授权时确定。
- Codex 在 P01-04 阶段只做技术可行性/规格审查，不写业务代码；本文件不改变该分工。

---

## 10. 任务—API—数据—测试追踪矩阵

| 任务 | 主要 API | 主要逻辑/物理域 | WP-08/W/RACE 追踪方向 |
|---|---|---|---|
| A-02 | 全部写 API 的持久化底座 | 56 表候选目录、FK、唯一键、事务、锁序 | DDL、FK、事务回滚、锁等待/死锁、CAS、连接身份 |
| A-03 | API-01～21 授权路径 | Principal、Policy/ACL、Guard、CapabilityDecision | 默认拒绝、越权、撤销竞态、metadata/body、reviewer/publisher 分离 |
| A-04 | Manifest/Snapshot/证据相关 API | JCS、Hash、内容身份 | Golden Vector、跨语言字节、严格 JSON、Hash 错误 |
| A-05 | API-01/02/03/14/15/16、18～21 输入侧 | Raw、DocumentVersion、Review、Release、Relation | 可重复导入、版本不可变、审核/发布、撤回、失效闭包 |
| A-06 | API-01/02/04/08/09/18～21 的内容路径 | Section/Chunk/EvidenceAnchor | 分块稳定、坐标往返、截断/超长、原文定位 |
| A-07/A-08 | API-01/02/04/08/10（API-10 仍关闭） | ModelArtifact、Embedding、Vector | 模型身份、token 证据、维度/归一化、异常向量、重建 |
| A-09 | API-08、Wiki 索引侧 | Lucene/SearchIndexGeneration | 索引重建、更新/撤回、权限过滤、失效门禁 |
| A-10 | API-08/17 | Retrieval、TopicGeneration、QueryRun | A/B/C/D 配置、Top-K、asOf 拒绝、响应前复核、失败分类 |
| A-11 | API-09/10 | EvidenceAnchor/Use、Snapshot | quote/offset/hash、Wiki 来源闭包、越权与撤回后拒绝 |
| A-12 | API-11/12/13/17 | ExperimentRun、QueryRun、InputReference | 唯一 Run/Input、幂等、可复现记录、Gold 隔离 |
| B-01/B-02 | API-03/04/07/15/16/18～21 | Manifest、TopicMapping、Claim/Scope | 完整映射、CAS、双投影、历史引用、全主题失效 |
| B-03 | API-04 | WikiBuild、Snapshot/Entry/Ref | 双向完整性、锁序、快照根/hash、错绑 fail closed |
| B-04/B-05 | API-05 | Artifact、ValidationEvent、IndexGeneration | 输出身份、事件 FK、重校验、索引 ready 门禁 |
| B-06 | API-06 | ReviewEvent | 当前验证事件绑定、唯一审核终态、reviewer != creator |
| B-07 | API-07 | Contribution、TopicGeneration、PublicationEvent | CAS、并发发布、全成全败、过期候选拒绝 |
| B-08/B-09 | API-03/07/15/16/19～21 | 失效闭包、索引代次、恢复状态 | 关联/无关主题、权限撤销、崩溃恢复、旧代次拒绝 |
| C-01～04 | 对应 API-01～14、18～21 的已启用子集 | Vue 页面/API client | E2E、错误处理、权限显示、证据展示、脱敏导出 |

具体 W/RACE 编号及断言以 WP-08 为唯一测试矩阵来源；本表只建立追踪方向，不替代 WP-08，也不宣称任何测试已执行。

---

## 11. 跨工作包未决事项与阻断登记

| 编号 | 事项 | 当前状态/来源 | 对任务影响 | 解除条件 |
|---|---|---|---|---|
| P02-D01 | WP-04 角色/capability 候选矩阵 D01A/B、D02～D05、D07A/B、D08 | 待负责人逐项裁定 | A-03、A-05、B-06/07、C-02 等写/审/发路径 | 负责人明确决策并更新正式记录 |
| P02-D02 | D-RELEASE-01：Release 可追加状态、封存时点与成员不可变规则 | WP-03 明确阻断 API-01/02 | A-05 导入/新版本路径、A-10 Run/Input 绑定 | 负责人批准 Release 生命周期语义并完成契约追踪 |
| P02-D03 | API-04/API-07 的 generation / expectedGeneration 语义待裁定项 | WP-03 §5 | B-03/B-07 | 负责人批准兼容解释或版本化契约变更 |
| P02-D04 | API-07 的 Raw DocumentReview 与 Build hash 比较跨版本冲突 | WP-03 §3 API-07/§5 | B-07 发布路径 | 规格冲突闭环并获批准 |
| P02-D05 | WP-04 API-04/API-07 全来源授权主体为空/闭包不完整的错误语义 | WP-04 保留风险 | A-03、B-03/B-07 | 明确拒绝语义；未明确前零副作用 |
| P02-D06 | WP-05 ModelArtifact/真实 Token 执行证据 | 负责人接受规格但保留真实运行风险 | A-07/A-08/A-10 | 获批环境中真实后端证据验证；不足按 not_reproducible 关闭持久化/索引 |
| P02-D07 | JCS 实现库/精确版本与生产适配器跨语言验证 | WP-05 待决 | A-04、B-01/B-03 | 负责人批准实现选择并通过 Golden Vector |
| P02-D08 | Embedding 模型、精确版本/digest、运行后端、资源/费用 | WP-05 候选，不是最终选型 | A-07/A-08/B-04 | 负责人逐项批准；模型下载/推理另行授权 |
| P02-D09 | MySQL 8.4 实例精确补丁、路径、服务名、端口、主体、ACL | WP-06 仅方案方向接受 | A-02 | 环境只读核验、实例配置方案及执行授权 |
| P02-D10 | WP-06 文件账本封存协议与实际故障注入 | SEAL-FT-01～12 Not Run | A-12 证据封存、B-09 恢复 | 目标环境故障注入通过；否则禁用文件账本并另提事务账本 |
| P02-D11 | WP-04 admin/角色重叠、审核与发布职责具体映射 | 待负责人决策 | A-03、B-06/B-07 | 决策记录批准；不得自行赋权 |
| P02-D12 | P2-12 Gold 外部存储、访问责任、评测人员、密钥管理 | 待负责人决定，WP-09 处理 | A-12/C-03/P03 | 负责人批准隔离方案；未批准不接触 Gold |
| P02-D13 | API-10 生成层 provider、数据传输、费用和启用 | 当前关闭 | A-13 与任何生成调用 | 独立方案、风险/预算审查和负责人明确批准 |
| P02-D14 | 正式 OA 与 Lab 的隔离边界 | 冻结不变量 | 全任务 | 任何跨边界需求均需另行立项/批准；默认禁止 |
| P02-D15 | Lucene 精确版本、Analyzer 与许可证 | WP-01/WP-05 候选 | A-09 | 兼容性/许可证核验及负责人接受 |
| P02-D16 | Vue/Node 精确版本与前端部署方式 | WP-06 候选 | C-01～04 | 版本核验与安装/运行授权 |
| P02-D17 | D-RELEASE 与历史 QueryInputReference 唯一绑定策略 | WP-03 API-08 受其约束 | A-10/A-12 | Release 与 InputReference 规则闭环 |
| P02-D18 | 文件存储路径、备份、恢复与密钥托管 | WP-06 §11/17 待决 | A-04/A-05/A-12/B-04/B-09 | 负责人批准存储/备份/密钥方案及操作权限 |

未决事项不因任务分解而获得默认值。每个任务应在实施前重新检查其阻断项是否已由正式决策解除。

---

## 12. 缺陷、变更与停止规则

1. **冻结契约冲突**：停止相关实现，提交差异说明和版本化变更建议；未经批准不得修改 P01-02 冻结文件。
2. **WP-02 DDL 与实际 MySQL 不兼容**：不得直接在数据库上临时修表；先形成 DDL 变更方案、影响分析和负责人批准。
3. **API/DTO 不一致**：停止前后端集成；先更新 WP-03 规格并完成审查，不允许前端/后端各自猜测兼容字段。
4. **权限或失效闭包不完整**：默认拒绝、相关 API 保持关闭，不允许降级为仅前端过滤。
5. **模型身份/Token 证据不足**：按 WP-05 的 not_reproducible 规则；不得把本地 tokenizer 推导冒充后端实际执行证据。
6. **快照、Manifest、Entry、Ref 或事件 FK 不一致**：事务失败并 fail closed；不得自动重算或修补权威根来掩盖不一致。
7. **索引或 Wiki 候选过期**：不回退旧 generation，不返回旧内容；等待受控重建。
8. **环境/数据库/费用超出授权**：立即停止，不以“测试需要”为由扩大权限。
9. **正式 OA 数据或 Gold 被误触及**：停止相关任务，保全审计信息并报告负责人；不得自行清理痕迹。
10. **任务范围变化**：先更新任务分解和追踪矩阵，经负责人批准后再执行。

---

## 13. 各批次验收与交付证据

每个 P02 任务至少提交：

- 任务 ID、目标、输入基线和授权引用；
- 实际修改文件清单与 Git diff；
- 实际代码 Commit/Blob SHA；
- 构建命令、完整退出码和日志摘要；
- 测试编号、命令、环境、执行时间、通过/失败/跳过；
- 数据库迁移版本、目标实例身份（如适用）、迁移/回滚证据；
- 失败、重试、并发、权限和安全边界证据；
- 已知缺陷、未解决问题与风险；
- 与 WP-02～WP-08 的追踪关系；
- 当前状态：Implemented / Built / Tested / Independently Reviewed / Owner Accepted 必须分别填写。

开发者自检报告不能代替 ChatGPT 独立审查；ChatGPT 审查不能代替负责人最终验收。

---

## 14. 当前状态与 WP-07 退出条件

### 14.1 本文件当前状态

| 项目 | 状态 |
|---|---|
| P02a/b/c 候选分批 | 已形成草案 |
| 任务粒度与依赖关系 | 已形成草案 |
| 输入/输出/责任/文件范围 | 已形成草案 |
| API 与 WP-08 追踪方向 | 已建立，待 WP-08 细化 |
| 负责人待决事项 | 已登记 18 项 |
| P02 实际代码 | Not Started / Not Authorized |
| 软件安装/数据库操作/模型运行 | Not Run / Not Authorized |
| 测试执行 | Not Run |
| P02 总体授权 | 未取得 |

### 14.2 WP-07 文档工作包退出条件

- [x] 以 L-011 为授权依据，明确本文件只做任务分解。
- [x] 对照 WP-01～WP-06 已接受规格和冻结输入。
- [x] 给出 P02a/P02b/P02c 的候选分批及退出条件。
- [x] 每个候选任务包含目标、输入、输出、依赖、责任、文件范围和验证方向。
- [x] 标记 Release、角色映射、模型、JCS、环境、Gold 和 API-10 等阻断事项。
- [x] 明确 P02-G0 与任务专项授权门禁。
- [x] 明确 Codex/Antigravity/ChatGPT/负责人分工。
- [x] 明确未授权操作和停止规则。
- [ ] Codex 技术可行性审查。
- [ ] ChatGPT 独立规格复核。
- [ ] 负责人最终验收 WP-07。

### 14.3 结论

WP-07 V0.1 仅作为 P02 候选实施任务分解草案。它不批准任何 P02 任务启动，不批准安装软件、修改环境、创建数据库/账号、执行 DDL/DML、下载/运行模型、调用外部/付费 API、访问 Gold 或修改正式 OA。待 Codex 技术审查、独立规格复核和负责人验收后，方可关闭 WP-07 文档工作包；P02 仍须负责人另行明确授权。

---

## 15. 依据与参考

1. \`docs/DECISIONS.md\`：L-009、L-011 及 WP-02～WP-06 接受决策。
2. \`docs/tasks/P01-04_IMPLEMENTATION_SPEC.md\`：WP-07 任务要求、交付物与 P01-04 退出条件。
3. \`docs/design/P01_MVP_MODULE_ARCHITECTURE_V0.1.md\`：模块职责、数据流与 P02 分批候选。
4. \`docs/design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md\`：物理表、事务、锁序、CAS、Snapshot/Ref 与 DDL 候选。
5. \`docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md\`：API-01～API-21 实施矩阵、禁用门禁、错误语义和测试追踪。
6. \`docs/design/P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.2-R1.md\`：Capability 规则与负责人待决项。
7. \`docs/design/P01_MODEL_RUNTIME_JCS_SPEC_V0.2.md\`：模型身份、Token 证据、向量/JCS 与 Golden Vector。
8. \`docs/design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.4.md\`：Windows/MySQL/Ollama/封存/恢复及环境授权门禁。
9. \`docs/research/OA_AI_R08_MVP_ARCHITECTURE_PROPOSAL.md\`：候选技术路线与 MVP 范围；仅研究依据。
