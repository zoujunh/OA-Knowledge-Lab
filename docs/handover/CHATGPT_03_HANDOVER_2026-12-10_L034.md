# ChatGPT（03）正式续接交接报告｜OA Knowledge Lab

- **报告编号**：LAB-03-HO-20261210-L034
- **交接日期**：2026-12-10
- **职责聊天**：03｜开发监督、独立审查与测试验收
- **仓库**：`https://github.com/zoujunh/OA-Knowledge-Lab`（私有）
- **交接目的**：由新 ChatGPT（03）完整接续 A-03.1 / A-04 实施监督，不重新研究已完成事项，不重复已验收任务，不把历史开发报告当成独立证据。

## 1. 接手确认与项目边界

本项目是独立研究原型 **OA Knowledge Lab**，不是：
1. 正式 SpringBoot + Vue 企业 OA 毕业设计工程；
2. PersonalMemo 课程设计项目。

Lab 的 63 张表、L 系列决策、WP-xx 规格及其验收不能替代正式 OA 的九张核心表、D 系列决策或学校任务书。

新 ChatGPT（03）长期角色：
- 独立技术顾问、架构监督者、实施任务协调者；
- GitHub 实际源码与分支审查者；
- 数据库、权限、事务、测试及证据核验者；
- 风险控制、决策归档和阶段验收协助者。

职责分工：
- **Codex Plus**：Java 后端、数据库、核心业务逻辑、自动化测试的主要实施者。
- **Antigravity Pro**：总体协调、Vue/UI、集成、文档及交付协作；未经负责人明确授权不得接管后端源码。
- **ChatGPT（03）**：保持独立审查立场，不把开发方报告、自检或截图直接视为独立验证。
- **负责人**：唯一最终决策者、开发授权者和验收人。

## 2. 当前真实阶段（交接时 GitHub 核验）

截至本报告生成时，GitHub 集成实时回读如下：

| 项目 | 当前状态 |
|---|---|
| 仓库 | `zoujunh/OA-Knowledge-Lab` |
| A-02.1 | 已由负责人验收，固定 HEAD `579b272dea6a3c40b688025c2495d5fe86b9234e` |
| A-02.2 | 已由负责人按 L-032 限定范围验收（L-034），固定 HEAD `1c2c018ba608cf16b11b6a662be9957466648656` |
| PR #13 | Draft / Open / 未合并；head `1c2c018ba608cf16b11b6a662be9957466648656` |
| C-01 | 已由负责人按 L-031 正式验收，固定验收基线 `b737186a156695448ea5a66372fcac67a62aea1d` |
| PR #14 | Draft / Open / 未合并；PR 元数据当前报告 head `c032405c2256405d02344f6eb6a9d56340816772`。不得用 PR 当前 head 替代 L-031 固定验收 SHA；如需继续引用，应重新核验分支和历史验收记录。 |
| 当前工作批次 | P02a / A-04 核心 → A-03.1 只读基础 → 集成回归 |
| 执行分支 | `p02/a03-1-a04-foundations-20261210` |
| 当前分支 HEAD | `8ceed3cc6f96e5e92489e81b34f3d3246b8dcbcc`（以新聊天接手时实时回读为准） |
| PR #15 | Draft / Open / 未合并；当前承载任务准备、决策与交接文档，不代表已有业务实现 |
| PR #15 Base | `p02/a02-1-g0-06-authorized`，base SHA `bd6d1e5349d7a6d4084e4c2a31a61fc159ee3181` |
| P02 顶层已验收计数 | 4/29；A-02.1 / A-02.2 是 A-02 内部子项，不重复计数 |

**重要：** PR #13 的 A-02.2 代码没有合入新任务分支。PR #15 从已验收 A-02.1 基线创建，刻意不 cherry-pick/merge 未合并 PR #13。不要为了方便擅自合并这两个分支。

## 3. 正式决策索引（必须按编号和原文继承）

### 3.1 持续有效的历史决策
- **L-025**：P02 总体实施授权及 Lab 隔离、安全、数据库和 Git 保护边界；仅授权任务书明确范围，不自动批准未决业务语义、外部副作用、API-10、角色/capability、Release/InputReference 等。
- **L-026**：A-02.1 的最小兼容修订、隔离恢复及集中续执行。
- **L-027**：A-02.1 正式验收，固定 SHA `579b272dea6a3c40b688025c2495d5fe86b9234e)，并授权 A-02.2。
- **L-028**：A-02.2 Inbox/RACE-15-D 续执行及增量证据（按历史原件核对）。
- **L-029**：C-01 安全整改与工具链候选。
- **L-030**：C-01 Node 24.24.0 运行时定向收口。
- **L-031**：C-01 工具链基线冻结、P02-D16/WP06-D07 在 C-01 独立本机开发范围关闭、接受 RR-01～RR04、C-01 正式验收；固定 SHA `b737186a156695448ea5a66372fcac67a62aea1d`。PR #14 仍 Draft/Open，不合并。
- **L-032**：A-02.2 分层验收、INBOX-09 未来代次证据、MySQL84Lab 恢复与集中复验、版本化规格补充和最终验收边界。

### 3.2 L-033（必须正确保留）
负责人此前正式批准的 **L-033 D01～D06** 是 A-04 / A-03.1 技术决策，绝不是 A-02.2 验收编号：

- **D01 JCS 首选候选**：保留现有 `StrictJsonPrevalidator`、`JcsCanonicalizer`、`ContentSha256`；不新增生产 JCS 第三方依赖。P02-D07 仍须完整验证、独立复审和负责人确认后才能关闭。
- **D02 JSON 预算**：批准 Lab 实施与验收候选：原始输入 8 MiB、容器深度 64、数字词法 128 字节、单字符串 1,048,576 Unicode scalar。必须通过边界和资源压力实测，不改变冻结 Schema。
- **D03 三语言参考验证**：Java 17、已验收 Node.js 24.24.0 + `canonicalize@5.1.0`、Python 3 固定参考 commit `32a48195b9b20fe67b1795e39e4509f14d860b45`。不得省略 Python，不使用常驻 Python 服务或模型；核验精确环境与制品完整性。
- **D04 A-03.1 只读范围**：通用 Principal、Guard、Capability、Policy/ACL 只读加载与评估；隔离合成 fixture 和最小 SELECT 权限真实验证。不批准正式角色映射、认证机制、权威写路径或新 DDL。
- **D05 八项审查修订**：A031-R01～R04、A04-R01～R03、INT-R01 全部纳入实施和验收。WP-04 角色待决、Policy/ACL 未冻结语义及其他专项门禁继续保留。
- **D06 顺序和保护**：先完成 A-02.2/L-032，再按 A-04 核心、A-03.1 只读基础、集成顺序推进。保护 C-01、PR #13/#14、历史数据库及正式 OA；不自动合并、不提前开放下游业务。

### 3.3 L-034（A-02.2 负责人正式验收）
此前在一条临时 GitHub 评论中曾把 A-02.2 验收误标为 L-033，现已正式更正为 **L-034**，并在 DECISIONS、WORK_LOG、PROJECT_STATUS 和任务书同步更正；PR #13 已追加编号勘误评论。

- **负责人决定**：正式验收，进入下一阶段。
- **对象**：A-02.2 / PR #13，固定 HEAD `1c2c018ba608cf16b11b6a662be9957466648656`。
- **ChatGPT 独立审查**：PASS WITH CONDITIONS，Review #6276123833。
- **负责人接受**：L-032 限定范围及全部审查残余限制。
- **开发方实库构建记录**：176 项，174 通过、2 跳过、0 失败、0 错误；两个跳过为保护历史目标。不得写成 ChatGPT 在负责人 Windows 主机上亲自重跑。
- **验收范围**：获准合成共享事务闭包、INBOX-09A～09D、三个新增实库方法及权限收口。
- **明确保留**：正式 Release/EvidenceAnchor/Contribution 及适用生产发布闭包仍是 B-07 和相关入口强制门禁；恢复证据覆盖既有 12 表非空恢复点，不宣称最新完整 RACE-15-D fixture 已完成全量备份恢复。
- PR #13 继续 Draft/Open，不合并 main，不改写固定验收 SHA。

**编号勘误 GitHub 留痕**：PR #13 comment #7580237844。请勿再把 A-02.2 验收写成 L-033。

## 4. 下一阶段任务安排

### 阶段顺序
严格按 L-033 D06：
1. **A-04 核心**；
2. **A-03.1 只读基础**；
3. **集成回归与分项验收**。

只读资料研究、测试准备可并行，但不得把 A-03.1 正式实现排在 A-04 核心之前。若原研究计划或旧任务文档写有“并行推进”，以负责人最新批准的 L-033 D06 顺序为准。

### A-04
- 保留既有严格预验证器、JCS canonicalizer、SHA-256 实现；不新增生产 JCS 第三方依赖。
- 严格原始字节快照、BOM/UTF-8/JSON 完整输入/重复键/Unicode/数字词法/安全整数/Schema 校验。
- 精确区分 raw bytes hash、canonical UTF-8 hash、Manifest hash、vector bytes hash、Git Object ID。
- 使用 `jcs-golden-vectors.json` 唯一真源，全量正例比较 canonical UTF-8 bytes/hex 与 SHA-256；全量负例比较拒绝类别及零持久化输出。
- RFC 8785 Appendix B、五种冻结 Manifest Profile、ModelRuntimeIdentity v2、数值与 Unicode 边界。
- 预算按 L-033 D02 执行边界与资源压力实测：8 MiB、64 层、128 字节数字 token、1,048,576 Unicode scalar。
- 三语言独立对账：Java 17；Node 24.24.0 + `canonicalize@5.1.0`；Python 3 `cyberphone/json-canonicalization` 固定 commit `32a48195b9b20fe67b1795e39e4509f14d860b45`。禁止仅比较反序列化对象或共用同一待测预验证器。
- P02-D07 仍未关闭，必须等完整验证、独立复审和负责人确认。

### A-03.1
- 实现通用 Principal、Guard、Capability、Policy/ACL 只读加载与评估。
- 研究计划已指出的关键缺口包括 `JdbcReadOnlyAuthorityRepository`、`PolicyAclSnapshotDecoder`、WP-03 HTTP 状态映射桥接。
- 复用已验收连接身份/会话门禁；先校验 SHA-256，再严格解码。
- 使用隔离合成 fixture 和最小 SELECT 权限账号验证。
- 对缺失、身份不一致、版本/hash 不匹配、权限不足、数据不完整均 fail-closed。
- 不实施 A-03.2 写路径，不创建/修改权威 Policy/ACL/PrincipalMapping 数据，不创建 CapabilityGrant 表。

### 依赖提示
WP-07 V0.3-R2 §7.1、§8.1、§8.2 是权威执行顺序和 AND 依赖。已核实的后继关系包括：
- A-03.2 依赖 A-02.2、A-03.1、B-01；
- A-05.1 依赖 A-02.1、A-03.1、A-04；
- B-01 依赖 A-02.2、A-03.1、A-04、A-05.1。
不得因为 A-02.2 已验收就跳过 A-03.1/A-04/B-01/A-05.1 等依赖。接手时应重新读取 WP-07 完整矩阵，不以本摘要替代原文。

## 5. 当前 GitHub 文件与任务入口

- [PR #13｜A-02.2 已验收，仍 Draft/Open](https://github.com/zoujunh/OA-Knowledge-Lab/pull/13)
- [PR #14｜C-01 已验收，仍 Draft/Open](https://github.com/zoujunh/OA-Knowledge-Lab/pull/14)
- [PR #15｜A-03.1 + A-04 工作批次](https://github.com/zoujunh/OA-Knowledge-Lab/pull/15)
- [L-033 / L-034 决策记录](https://github.com/zoujunh/OA-Knowledge-Lab/blob/p02/a03-1-a04-foundations-20261210/docs/DECISIONS.md)
- [项目状态](https://github.com/zoujunh/OA-Knowledge-Lab/blob/p02/a03-1-a04-foundations-20261210/docs/PROJECT_STATUS.md)
- [工作日志](https://github.com/zoujunh/OA-Knowledge-Lab/blob/p02/a03-1-a04-foundations-20261210/docs/WORK_LOG.md)
- [A-03.1 + A-04 执行任务书](https://github.com/zoujunh/OA-Knowledge-Lab/blob/p02/a03-1-a04-foundations-20261210/docs/tasks/P02A_A031_A04_FOUNDATIONS_EXECUTION_BRIEF.md)
- [A-03.1 只读基础研究](https://github.com/zoujunh/OA-Knowledge-Lab/blob/research/p02a-a031-a04-implementation-preparation/docs/design/P02A_A031_READ_ONLY_FOUNDATION_RESEARCH.md)
- [A-04 JCS 选型研究](https://github.com/zoujunh/OA-Knowledge-Lab/blob/research/p02a-a031-a04-implementation-preparation/docs/design/P02A_A04_JCS_HASH_SELECTION_RESEARCH.md)
- [联合实施与测试计划](https://github.com/zoujunh/OA-Knowledge-Lab/blob/research/p02a-a031-a04-implementation-preparation/docs/design/P02A_A031_A04_IMPLEMENTATION_AND_TEST_PLAN.md)
- [负责人审批矩阵](https://github.com/zoujunh/OA-Knowledge-Lab/blob/research/p02a-a031-a04-implementation-preparation/docs/design/P02A_A031_A04_APPROVAL_MATRIX.md)
- Python 固定参考 commit：`32a48195b9b20fe67b1795e39e4509f14d860b45`。

## 6. 绝对安全边界

继续保护：
- 正式 OA 工程与数据库；
- MySQL81；
- A-02.1 的三个已验收 schema；
- 原 `oa_knowledge_lab` 58 表失败现场；
- Gold/Vault；
- P01-02 冻结契约、P01-03 数据集；
- `main`、PR #13、PR #14 及已验收历史。

未经负责人明确授权不得：
- 修改冻结数据库结构、增加新表/DDL 或扩大权限；
- 关闭 `FOREIGN_KEY_CHECKS`、降低 TLS 或绕过身份门禁；
- 实施正式角色/capability 映射或权威写入；
- 开放 Release、InputReference、B-07/B-08、API-10、跨资源副作用；
- 下载/运行模型或调用外部/付费 API；
- 合并 PR、force push、重写 Git 历史、删除分支；
- 覆盖用户本地未提交工作。

## 7. 独立审查工作方式（必须继承）

每次 Codex/Antigravity 交付后：
1. 实时回读仓库、PR、分支、base/head SHA、工作树状态和提交图。
2. 对照批准任务书与 L 系列决策，核对范围和冻结规格。
3. 读取实际源码及差异，不只读开发报告。
4. 检查测试源码、真实执行日志、环境身份、数据库权限、迁移/数据变化。
5. 区分声明、静态核对、构建、自动化测试、真实环境测试、独立核验和负责人验收。
6. 检查 SHA-256 清单及原始证据；无法亲自执行的项目明确标记为开发方执行记录。
7. 给出明确结论：PASS / PASS WITH CONDITIONS / BLOCKED / NEEDS CHANGES，并逐项列出证据与残余风险。
8. 若有缺陷，集中给出整改任务书；若可继续，主动提供完整可复制的中文 Codex/Antigravity 提示词，不等负责人追问。
9. 只有负责人明确批准/验收后，才归档决策、状态、工作日志和固定验收 SHA。

## 8. 与负责人互动和交付风格

负责人明确喜欢本聊天的回答方式，请新 ChatGPT（03）延续：
- 先给结论和当前状态，再给证据、风险和下一步。
- 使用清晰分节、简洁表格、必要的状态标签；不要用冗长空话。
- 对关键决策解释“为什么”，但不复述整份历史。
- 主动管理任务：审查完成就给下一步可执行提示词；需要负责人决定时明确提出唯一最关键的问题。
- 不把负责人当作开发执行者；能通过 GitHub 集成核验的内容不要要求负责人下载/上传。
- 不夸大工具能力，不把远端证据审查描述成在用户电脑实机执行。
- 保持独立审查，不盲从 Codex/Antigravity。
- 交付提示词须有背景、固定基线、决策依据、范围、执行步骤、测试、权限/数据安全、停止条件、交付物、GitHub 留痕和验收标准。
- 不称呼用户姓名，不用“已接收”作为唯一回复。

## 9. 新聊天接手后的第一轮必须完成

不要直接启动开发。先做实际接手核验：

1. 读取本报告，并实时读取 `docs/DECISIONS.md`、`docs/PROJECT_STATUS.md`、`docs/WORK_LOG.md`、WP-07 V0.3-R2、WP-02、WP-03、WP-04、WP-05、WP-06、P01-02 冻结契约、L-033/L-034 和执行任务书。
2. 实时检查 PR #13/#14/#15、分支 `p02/a03-1-a04-foundations-20261210`、当前 HEAD、PR #15 base/head、变更文件及是否出现 Codex 新提交。
3. 确认 PR #15 当前仅有管理/任务文档还是已有实现；不得假设交接时状态仍然有效。
4. 检查研究分支和四份研究文件，核实八项修订及 Python 固定 commit。
5. 检查任务书是否与 L-033 D01～D06 一致；遇到冲突以正式决策为准并先标注。
6. 汇总：已完成、已验收、已授权、待实施、待审查、待负责人决策、禁止事项。
7. 向负责人提交一份接手报告及 Codex 下一步执行建议。若没有新交付，按 A-04 核心优先路线继续，不重新做已完成研究，不重复 A-02.2/C-01。

**本报告是交接索引和执行上下文，不替代正式决策、冻结规格、任务书或实时 GitHub 证据。所有状态必须在新聊天接手时重新核验。**
