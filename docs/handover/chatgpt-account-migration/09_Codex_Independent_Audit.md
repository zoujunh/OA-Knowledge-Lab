# OA 毕业设计｜ChatGPT 账号迁移资料包独立审计

[Codex / 第二方独立质量审计] [OA-CHATGPT-MIGRATION] [2ff5965f89a2ea135b9c4793475707b0aae72525]

**结论：PASS WITH CONDITIONS。** 修复下列 P1、复算迁移清单并给出新的固定提交后，可进入 ChatGPT 第三方独立审查。P0 0 项、P1 7 项、P2 6 项、P3 2 项。这个结论属于迁移资料质量审计。

## 1. 审计对象与证据范围

- OA Knowledge Lab 源分支为 `docs/oa-chatgpt-account-migration`，审计对象为 [固定提交](https://github.com/zoujunh/OA-Knowledge-Lab/commit/2ff5965f89a2ea135b9c4793475707b0aae72525)。独立从 GitHub 拉取，核实直接父提交为 `6e50bbcc2002dd9b3abd046b39093d3cbe6af429`，diff 只有迁移目录的 11 个新增文件。GitHub PR 查询确认源分支没有 PR。历史 [#13](https://github.com/zoujunh/OA-Knowledge-Lab/pull/13)、[#14](https://github.com/zoujunh/OA-Knowledge-Lab/pull/14)、[#15](https://github.com/zoujunh/OA-Knowledge-Lab/pull/15) 当前均为 Draft/Open。
- 正式 OA 以本地 `2dd207bd6763696b3a5d3e76314e2f8b1256f87d` 实际跟踪内容为源码锚点。D-016～D-018、C-002、V9.2.1 及 WL-011 以后多项证据来自本地工作树，以下明确注明。正式 OA 本地未配置远端。外部证据只用于核对包内主张，各自保留其独立版本。
- Lab 当前公开状态由 GitHub API 与 L-037 D-A04-04 双重支持。当前公开范围适用于 Lab，历史“私有”措辞来自早期协作文本。本报告只写验证结论及证据定位。未执行数据库、Maven、Word 或应用运行，未改原始项目、迁移文件及决策。

## 2. 实际文件与完整性

固定 Git blob 的原始字节用于 SHA-256 复算。目录无空文件、无完全相同的文件、无多余文件。README 第 20–30 行列出的 11 个路径均存在，顺序差异见 P3-01。清单 10 项全部匹配，路径无重复或缺漏，清单自身按设计未收录。

| 实际检查路径（相对迁移目录） | 内容核阅 | SHA-256 |
|---|---|---|
| README.md | 索引、基线、公开与隔离 | 匹配 |
| 01_OA_Project_Master_Context.md | 任务书、权限、业务范围 | 匹配 |
| 02_OA_Development_Timeline.md | 正式 OA、Lab、学术时间线 | 匹配 |
| 03_OA_Decisions_And_Architecture.md | 逐项决策、数据库、接口 | 匹配 |
| 04_OA_Feature_Status.md | 模块、验收、待定状态 | 匹配 |
| 05_OA_Technical_Details.md | 版本、认证、测试、风险 | 匹配 |
| 06_OA_Open_Issues_And_Next_Steps.md | CF-01～07、专项授权 | 匹配 |
| 07_OA_ChatGPT_Collaboration_Rules.md | 协作、权限分类及流程 | 匹配 |
| 08_OA_Migration_Master_Instructions.md | 新账号可执行指令及检查门禁 | 匹配 |
| Evidence/README.md | 路径、固定证据及缺失项 | 匹配 |
| MANIFEST.sha256 | 10 项格式、覆盖及摘要重算 | 校验入口 |

按私钥、常见 Token、Bearer 和凭据赋值特征扫描全部 11 文件，命中 0。人工阅读发现公开包有实名、个人目录与私人资料目录定位，见 P1-07。没有审查 Git 历史中其他路径的秘密。

## 3. 正式任务书与决策

从 `2dd207b:docs/official/GRADUATION_TASK_BOOK.docx` 直接读取 DOCX 内的 `word/document.xml`（包括表格文本，Git Blob `c8eebf9f570693bbf16279cd09e31d6e2cd189a0`）。2026-11-09、三大业务支柱加 LLM 服务、九张满足第三范式的核心业务与权限表、RESTful/Knife4j、审批退回及分支要求均可追溯。任务书将长假二级审批概括为分管领导或人事，D-009 将正式项目规则细化为人事。退回动作的五态映射待规格化。学校侧审批流水及盖章未独立核实。任务书中的六阶段安排和图表数量可从原件回读。

| 决策 | 对照结果 |
|---|---|
| D-002 | 正式 OA 可本地提交，远程 push、创建 PR、合并、发布需针对性明确授权。Lab 按其任务授权适用 Lab 协议 §5。接手指令须补全，见 P1-02。 |
| D-003 | Windows 原生开发吻合。 |
| D-004 | Vue 3、TypeScript、Vite、Element Plus、Pinia、Axios 技术选型吻合。精确版本见 P1-01。 |
| D-005 | Java 17、Spring Boot 3.x、MyBatis-Plus、MySQL 8.0 目标吻合。 |
| D-006 | IDEA 2025.2.2 与三个目录吻合。 |
| D-007 | 原生开发/答辩及 Docker Compose 交付方向吻合。D-014 移除部署操作手册与该方向可并存。 |
| D-008 | Spring Security、JWT、RBAC、四类账号吻合。当前认证底座和后续 RBAC 管理分期合理。 |
| D-009 | 四假别、3 天阈值、人事复核、DRAFT/PENDING/APPROVED/REJECTED/WITHDRAWN 与驳回终结重建吻合。 |
| D-010 | 09:00/17:30、异常判定、补卡审批后重算吻合。 |
| D-011 | 三步走吻合，基础阶段文档归档规则遗漏，见 P2-05。 |
| D-012 | 三大支柱加大模型智能服务层吻合。 |
| D-013 | 两项轻量辅助功能、单次结构化注入、重型 RAG 与自主审批 Agent 禁限吻合。Lab 和论文候选保持隔离。 |
| D-014 | 编码术语、可行性分析、删除部署操作手册的方向吻合，任务书补齐了分层要求。 |
| D-015 | 将任务书 [7]～[10] 更换为四项英文期刊的决定被概括得过宽，见 P2-05。 |
| D-016 | V2.0 作为规格和模块设计基线，候选及未验证项保留原状态，开发须另批。与工作树决策一致。 |
| D-017 | 17 项业务选择和规格授权边界吻合。权限、温和停用和增量迁移条件摘要需补齐，见 P1-03。 |
| D-018 | 六项选择对应八条规则，摘要省去授权范围内祖先及部分约束，见 P1-03。 |
| C-002 | 方案 A 为负责人已选的规格方向，A1 首选、A3 备选，权限、实际 DDL 和开发待批，见 P2-05。 |

D-002～D-015 来源为 `2dd207b:docs/decisions.md`。D-016～D-018 及 C-002 来源为正式 OA 同路径工作树（SHA-256 `052058140fb367aaf8cafea8223950f70eb3ea084947269ea5cfc529dacd7dc`）。原始聊天决定未取得，工作树增量需保持此证据标签。

## 4. 实现、测试与历史状态

| 主张 | 独立核验结果 |
|---|---|
| 正式 OA Task 0 | 四个认证/健康接口可在固定源码 Controller 和 `/api` 上下文配置定位。登录更新 `last_login_time` 和 `update_time`，当前退出端只返回成功，客户端清理会话。工作树 `docs/WORK_LOG.md` WL-011 第 783–803 行分别记录 Codex 自动化和负责人 Chrome 四类账号、健康、注销和导航实机验收。认可为 2026-11-22 历史验收记录，负责人原始对话未取得。 |
| Task 0 17/17 | 本地 Surefire `com.office.LoginTest.txt` 16 项，`com.office.OaApplicationTests.txt` 1 项，合计 17 通过、0 失败/错误/跳过。固定提交中的 `AUTH_BASELINE_ACCEPTANCE_REPORT.md` 第 43、98 行把 JDK 17.0.12、Maven 3.9.9、MySQL 8.1.0 绑定到历史运行；WL-012 是 8.0.46 隔离兼容补测，浏览器完整联调未覆盖。当前环境运行待核实。 |
| Task 1 | I/O 限于读取和结构校验。在正式 OA 工作树实际运行 OpenSpec 2.1.1 `openspec validate department-management --strict` 成功。规格标题计 9 组 Requirement、204 条 Scenario，`tasks.md` 18 项均未勾选（文件 SHA-256 `03c31315c430c18e48058d07f179ba04641d711c1ccabd821bf4f1696e3e6702`）。本地 `docs/research/整体研究/CODEX_DEPARTMENT_MANAGEMENT_REVIEW_V9.2.1.md` 第 12–14、69 行给 W92-01、W92-02 和阶段一 PASS。Java 编译、容器、ArchUnit、MySQL 并发及写入验收仍待执行，未找到开发授权。状态文件滞后与复核范围见 P2-03。 |
| 其他正式 OA 模块 | 固定源码无部门、岗位、公告、请假、考勤、AI 的业务 Controller。现有九表与 Task 0 账号底座可追溯到 `database/schema_base.sql`，静态检查出现 9 个 CREATE TABLE 和 0 个 FOREIGN KEY，且未见候选守卫表。任务书九张核心表是建设要求，当前 DDL 的九张基础表是历史实现。 |
| 正式 OA 精确版本 | `backend/pom.xml` 固定 Java 17、Boot 3.2.5、MyBatis-Plus 3.5.7、JJWT 0.12.5。本地 Surefire XML 类路径含 MyBatis 3.5.16、MyBatis-Spring 3.0.3、Spring Framework 6.1.6。前端声明和锁文件不同，偏差见 P1-01。 |
| Lab M1 | [L-040 归档 §1–5](https://github.com/zoujunh/OA-Knowledge-Lab/blob/1bd1e3b4545a713a1095d4813e9e6e379a7d14be/docs/acceptance/P02_M1_L040_FINAL_OWNER_ACCEPTANCE.md) 有负责人原文，确认 OWNER ACCEPTED。独立技术审查为 PASS WITH RESIDUAL CONDITIONS。P02 顶层 5/29（A-00、A-01、A-02、A-04、C-01），M1、A-03.1 不重复计入。 |
| Lab M1 测试 | [原始证据目录](https://github.com/zoujunh/OA-Knowledge-Lab/tree/b2b51fca31285edd4c0f8df11f0340068a527c3f/experiments/evidence/p02-m1-r2)，测试源码 `73fd4deb0796b93c13eb045ae336510db5d1287f`。核对 `joint-3.log` 与矩阵 11 个 PASS，Maven 日志 203 记录、32 跳过、0 失败/错误，故 171 通过。逐行复对三语言 JSONL，JCS 141/141、ACL 24/24；数值日志 41,058 个有限 binary64 位型。复算证据清单 28/28；回读清理日志/矩阵确认 64 表零行、13 账号锁定、登录 3118 的历史记录。 |
| Lab M2 | 读取 [L-040 准备方案](https://github.com/zoujunh/OA-Knowledge-Lab/blob/1bd1e3b4545a713a1095d4813e9e6e379a7d14be/docs/design/P02_M2_A051_B01_READINESS_PREPARATION.md)。A-05.1、B-01 准备已授权，实施和数据库专项未授权。已见送审草案索引，8 份草案实物及 D-M2-01B 独立出处待核实。 |
| 学术 V1.2 | [第三轮 Word QA](https://github.com/zoujunh/OA-Knowledge-Lab/blob/92c93514fee879007fbefcefbb30c00acf8baf00/docs/reviews/04_V1.2_ROUND3_WORD_VERIFICATION.md) 记载 Word/PDF 各 12 页。[04 对 QA 的独立复审](https://github.com/zoujunh/OA-Knowledge-Lab/blob/1168bb1fa99c2a1301319b885da5afd52fc81f0a/docs/reviews/04_V1.2_ROUND3_QA_REPORT_REVIEW.md) 确认报告与证据链。负责人封面日期确认、目视通读、最终批准和学校审核仍待核实。 |
| 2026-12-22～2027-01-01 | 对公开远端所有分支头核对提交日期，并追查两条 04 分支的记录。范围内确认 12-22 的 QA、04 独立复审以及 01-01 的迁移提交。未取得旧聊天、未公开工作和本地资料的完整日期清单。 |

## 5. 缺陷及建议

下表路径相对迁移包目录，证据路径独立标出。每条指出应修改的位置，原包交由整理方修订。

| 编号 | 包中文件及位置、当前表述 | 核验依据与影响 | 建议 |
|---|---|---|---|
| P1-01 | `05_OA_Technical_Details.md:5–10` 把 Vue 3.4.21、TS 5.2.2、Vite 5.2.0、Element Plus 2.7.0 列为锁定基线。 | 正式 OA `2dd207b:frontend/package.json` 声明依次为 ^3.4.21、^5.4.3、^5.2.8、^2.6.3。同期 `frontend/package-lock.json` 实际解析 3.5.45、5.9.3、5.4.21、2.14.8。接手方可能用旧值改依赖。 | 用声明范围、固定提交解析值、历史实测环境三列。MyBatis/Spring 的传递依赖加 Surefire 证据，Maven/JDK 精确补丁、8.1.0 和 8.0.46 加历史时间和范围。 |
| P1-02 | `08_OA_Migration_Master_Instructions.md:35–49` 只有决策编号和合并门禁。`07_OA_ChatGPT_Collaboration_Rules.md:17–23` 给出一套通用 Draft PR 规则。 | 正式 OA `AGENTS.md:180`、`docs/vibe-coding-protocol.md:80` 与 D-002 限制正式 OA push、远程 PR、合并、发布。Lab 协议 §5 允许明确授权的任务分支推送和交付，也允许纯研究按固定 SHA 交付。新账号可能照通用规则推正式 OA 或误禁 Lab。 | 在粘贴指令和协作入口各加一条明确适用范围。正式 OA 默认仅本地提交。Lab 按任务授权建分支、推送和交付，合并另批。 |
| P1-03 | `03_OA_Decisions_And_Architecture.md:24–25` 概括“HR/员工只读”“写独立”“树筛选保留祖先”。 | 正式 OA `docs/decisions.md` 工作树 D-017/D-018 明定仅 ROLE_ADMIN 写、HR 全公司基础字段、员工仅本人部门最小字段、范围外祖先和 ID 禁露。另含禁止重建库、顶级可移动、温和停用校验。有权祖先的限定遗漏可能造成多角色越权或错误删改。 | 补齐权限矩阵、授权祖先、停用与增量迁移的非显然边界。其余规则链接到正式原文。 |
| P1-04 | `05_OA_Technical_Details.md:19–23` 将认证写保护概括为只更新最后登录时间，退出列 HTTP 200。 | `2dd207b:backend/src/main/java/com/office/system/controller/AuthController.java` 登录同时写 `update_time`，Token 保护入口可被安全链拒绝。WL-011 还记录失效 Token 的前端处理。将单列作为写白名单或把 200 当无条件结果会破坏回归。 | 把两列与既有写调用一并列为回归条件，注明有效请求的注销成功及失效 Token 的认证表现和前端清理。 |
| P1-05 | `04_OA_Feature_Status.md:31–32` 将 `6e50bbc` 直接视为 P00 最终验收凭证，称 WP-01～WP-09 “冻结”。`02_OA_Development_Timeline.md:31` 仅写 L-001～L-004。 | L-005 记录 P00 最终批准及接纳基线。L-009 冻结 P01-02 七份契约，L-010 接受评估集，L-021 接受整体规格与审查且明确保留候选、Not Run 和残余风险。冻结标签扩大决策效力。 | 为 P00 增加 L-005。分开写冻结契约、已接受数据集、已验收规格和具体待决方案。 |
| P1-06 | `04_OA_Feature_Status.md:33–37` 与 `05_OA_Technical_Details.md:47,55` 只呈现 M1 通过数字和 L-036，且将 Wiki+RAG 与 HTTP 放在同一个“未实现 / 未授权 (NOT RUN)”单元。 | L-040 §3–4 有两次失败后第三次实库成功，独立结论带残余条件，并列出正式 HTTP、生产压测和主动 1213 死锁未执行。Lab 已有有限诊断/健康能力。省略验证面会把基础设施验收外推到业务或发布。 | 一行写首次两次失利、第三次 11/11，另列三项 Not Run 与两项许可证原文待核验。分开写正式受限 HTTP、Lab 基础探针和 Wiki+RAG 端到端业务。 |
| P1-07 | `01_OA_Project_Master_Context.md:8–11`、`README.md:10`、`Evidence/README.md:19,32` 在公开包提供人员身份组合、用户本机绝对路径和私人资料目录名。 | GitHub 仓库为 Public，L-037 保留敏感信息保护，`07_OA_ChatGPT_Collaboration_Rules.md:23` 也限制个人隐私公开。凭据扫描通过仍无法证明这些文字获得公开授权。 | 负责人确认公开范围。公开稿使用角色与仓库相对定位，私有路径、实名组合放到受限交接；既有公开历史由负责人决定如何处置。 |
| P2-01 | `02_OA_Development_Timeline.md:37`、`04_OA_Feature_Status.md:21`、`Evidence/README.md:11` 列 Word QA，省略 QA 报告独立复审。 | `1168bb1:docs/reviews/04_V1.2_ROUND3_QA_REPORT_REVIEW.md` 明确目标 `92c9351`，并给封面日期和负责人逐页面审两项。 | 单列 12-22 复审、未运行范围和两项负责人动作，将封面变更绑定新摘要与分页验证。 |
| P2-02 | `Evidence/README.md:19–30,42–51` 统一给正式 OA HEAD 和“已读取”，未逐项标明有些只在工作树。 | `git show 2dd207b:docs/decisions.md` 无 D-016～D-018/C-002，已通过本地工作树补证。WL-011、V9.2.1 复核及审批文件也需各自注明版本。无法独立证明整理者每项读取行为。 | 证据索引标注 Git blob、工作树 SHA-256、历史记录和待核实来源，正式任务书可用固定 Git 文件指针并注明实际读到的范围。 |
| P2-03 | `02_OA_Development_Timeline.md:16–21` 将 WL-011 与 `2dd207b` 同列，`06_OA_Open_Issues_And_Next_Steps.md:8` 称复核“同仓库”且“状态文件未同步”。 | `git show -s 2dd207b` 的提交主题为追加 WL-010，WL-011 和定向复核来自本地工作树。Codex 结论仅 W92 两项与阶段一，当前正式 OA 状态文件仍待最终审查。 | 拆分 Git 提交与工作树里程碑，并给实际复核报告的路径及摘要。标清后续 GPT 终审、负责人批准和代码实测仍分别待完成。 |
| P2-04 | `02_OA_Development_Timeline.md:36` 把 M2 草案完成写为确定事实，`06_OA_Open_Issues_And_Next_Steps.md:10,13,31,34` 写绝对 200、D-M2-01B、C-00.R。 | L-040 准备方案 §3 正文 404 表述过宽。WP-03 API-14 要独立授权并对可见结果过滤，仍有 capability、请求验证和授权终检。WP-07 §8.1 的 C-00.R 直接依赖 A-05.1，准备稿 §4 另设较晚的管理放行，不能据此增设技术依赖。八份草案与 01B 的独立原件未取得。 | 将 API-14 写成通过入口授权及校验后，可返回有权元数据，即使正文不可读。分别列技术依赖、管理放行、未交付草案待核实。 |
| P2-05 | `03_OA_Decisions_And_Architecture.md:18,22,32` 省略 D-011 目录，将 D-015 泛称中英文文献，C-002 未讲清负责人已选过方案 A 的规格方向。 | 正式 OA `docs/decisions.md` 对应三条给出 `基础阶段/`、[7]～[10] 四项正式英文期刊、已选方案 A 的背景和 A1 有效权限条件、A3 切换条件。 | 补具体事实；保留 C-002 的待批准、授权和实测边界。 |
| P2-06 | `06_OA_Open_Issues_And_Next_Steps.md:7,12` 一并称历史冲突“已核实”，将文献储备口径写成已裁定。 | 正式指南 §1.2、§12/14、§15 和任务书可验证 22–25 / 10–15 篇、7–8 / 9 张的差异。WL-003 明示为团队储备目标，终稿数量待老师/负责人确定。原始负责人聊天待核实。 | 将确认的文档差异和最终数量待决分开，保留课程任务书九核心表目标以及现状九基础表的不同语义。 |
| P3-01 | `README.md:20–30` 与 `08_OA_Migration_Master_Instructions.md:21–33` 的顺序不一，README 的 11 路径只是行内代码，接手章节重复多个常量。 | 路径均存在，先读指令还是先读上下文有两个入口。变更摘要或证据 URL 时需要多处同步。 | README 做唯一可点击入口，固定编号，08 引用 README 和证据索引，保留必读决策。 |
| P3-02 | `04_OA_Feature_Status.md:1–20`、`07_OA_ChatGPT_Collaboration_Rules.md:29–45`、`08_OA_Migration_Master_Instructions.md:33,43–51` 要求宽表、分级与全面回读。 | 11 个检查维度有意义，但大量“是/否/不适用”，证据 A/B 分类还将同一决策放两类。要求跨聊天反复实时验证冻结历史会增加工作量而不提高其证据强度。 | 采用一列当前阶段、一列批准状态、一列已执行验证/缺口，以及固定证据链接。首次接手校验一次，后续按变更与任务风险增量复核。 |

## 6. 协作与防御性工程简化

- **必须保留。** 双项目隔离、负责人最终决策、明示开发与数据库授权、最小权限、受保护字段投影、事务一致性、输入校验、历史留存、正式 OA Git 限制、敏感数据及测试集隔离。Task 0 登录、停用与退出回归应覆盖实际变更面。
- **有实际依据。** C-002 对并发删除/引用、陈旧表单、唯一写入口和未知提交禁盲目重试的设计对应数据完整性风险。WP-03 对 API-14 的独立授权和先筛选后分页有权限泄露依据。保留必要控制，待专项批准和阶段二运行证据验证具体设计。
- **可以简化。** `07` 的“所有变更用 Draft PR”可按项目协议和具体风险选交付方式。稳定基线用已核验 SHA 和证据持久链接，只有切换分支、依赖、授权、数据模式或验收声明才重核。已清楚授权任务范围内的普通实现可持续推进，扩权和有副作用的操作继续独立批准。
- **缺少收益或需先验证。** `05:23` 的“后续任何开发必须完整回归”按影响面落地，跨认证/权限/事务边界、集成发布跑全套，纯文档无需。V9.2.1 `tasks.md:21,45` 的多层启动校验、ArchUnit 与运行校验可先做一张“失败模式—拦截层—验收证据”映射。仅当证据显示两个检查拦截同一路径且无独立失效价值时合并。best-effort 审计的持久化取舍由负责人决定，保持事务审计准确性。

## 7. 修订后的复核条件与负责人事项

1. 整理方处理全部 P1，在新提交上重建清单。第三方仍应核对原始证据、修订 diff 与摘要，并把 P2 缺失证据标为待核实。
2. 负责人确认公开留存范围、Task 1 A–H 和数据库专项授权、Lab M2 实施与数据库范围、开题报告封面日期与最终验收。正式 OA 远端、原始聊天、学校模板与通知，以及自 12-22 起未公开工作，现有证据不足以结案。
3. 本报告通过独立审计分支交付。审计 PR 以迁移分支为 base，仅审计报告进入 diff，源提交继续保留原有清单。
