# OA 毕业设计｜迁移资料包第二轮独立审计

[Codex / 第二轮独立质量审计] [OA-CHATGPT-MIGRATION-R2] [c65919aa91edcaeed8b697ca64ab0e5943523eab]

**最终结论：PASS WITH CONDITIONS。** 7 项 P1 中 4 项通过，P1-01、P1-03、P1-07 仍需关闭条件。建议先补齐历史版本措辞和部门规则，取得负责人对公开历史的处置或保留决定，再将修订后的固定提交交给 ChatGPT 第三方独立审查。

## 1. 对象、范围与证据锚点

- 从公开 GitHub 仓库独立拉取 `docs/oa-chatgpt-account-migration`。核实远端分支头为 [本轮固定提交 c65919aa91edcaeed8b697ca64ab0e5943523eab](https://github.com/zoujunh/OA-Knowledge-Lab/commit/c65919aa91edcaeed8b697ca64ab0e5943523eab)，且直接父提交为 `2ff5965f89a2ea135b9c4793475707b0aae72525`。以下包内行号以本轮固定提交为准。
- 从 [首轮 Draft PR #16](https://github.com/zoujunh/OA-Knowledge-Lab/pull/16) 拉取 `refs/pull/16/head`，读取 [首轮报告](https://github.com/zoujunh/OA-Knowledge-Lab/blob/37c89f851fb778c40ddbce78e45070260e39b876/docs/handover/chatgpt-account-migration/09_Codex_Independent_Audit.md)。首轮报告提交是 `37c89f851fb778c40ddbce78e45070260e39b876`。
- 用户给出的正式 OA 对照 SHA 为 39 位。Git 将它唯一解析为 `2dd207bd6763696b3a5d3e76314e2f8b1256f87d`，与本地 HEAD 一致。固定提交实读 `frontend/package.json`、`frontend/package-lock.json`、`backend/pom.xml`、认证控制器、安全配置、JWT 过滤相关路径与测试、`frontend/src/stores/user.ts`、认证验收报告、任务书 DOCX 文本和 `database/schema_base.sql`。D-017/D-018、C-002、WL-011/012、V9.2.1 工件及前端退出修复通过本地工作树核验。该提交内的 `docs/decisions.md` 只有 D-002 至 D-015，证据归属以此区分。工作树决策文件 SHA-256 为 `052058140fb367aaf8cafea8223950f70eb3ea084947269ea5cfc529dacd7dc`。
- Lab 对照采用 `1bd1e3b4545a713a1095d4813e9e6e379a7d14be` 的决策和 M1/M2 归档、`b2b51fca31285edd4c0f8df11f0340068a527c3f` 的原始证据、`73fd4deb0796b93c13eb045ae336510db5d1287f` 的测试源码、`7bec88f75cd86e25f9655bf43108c0ea0bfae371` 的 L-036 原件，以及学术 QA `92c93514fee879007fbefcefbb30c00acf8baf00` 和独立复审 `1168bb1fa99c2a1301319b885da5afd52fc81f0a`。
- 执行 Git、文本、日志、摘要与匿名可访问性等只读验证。本轮的认证、OpenSpec、Maven、数据库、Word 结论取自代码、工件及历史证据，运行验证未重做。

## 2. P1-01 至 P1-07

| 首轮问题 | 本轮判定 | 包内位置、证据与关闭条件 |
|---|---|---|
| P1-01 技术版本 | **部分完成，历史前端精确版本未验证** | `05_OA_Technical_Details.md:5–36,46` 的 10 组前端依赖声明与解析值均匹配固定配置。Vue、TS、Vite、Element Plus 的范围依次是 `^3.4.21`、`^5.4.3`、`^5.2.8`、`^2.6.3`，解析值依次为 3.5.45、5.9.3、5.4.21、2.14.8。`pom.xml` 支持 Java 17、Boot 3.2.5、MyBatis-Plus 3.5.7、JJWT 0.12.5、Knife4j 4.4.0，Surefire 类路径支持 MyBatis 3.5.16、MyBatis-Spring 3.0.3、Spring 6.1.6、Security 6.2.4。历史环境记录支持 JDK 17.0.12、Maven 3.9.9、Node 24.15.0/npm 11.12.1。MySQL 8.0 目标、8.1.0 历史本机、8.0.46 隔离兼容及 Lab 8.4.13 资料分层准确，登录两列已补齐。剩余问题是第 9–18 行把历史运行包版本全写“同锁文件”。历史验收报告第 43、61 行给出运行工具和构建结果，未见已安装依赖清单、按该锁文件安装的证据或一次固定构建的版本记录。应改为“历史实际安装版本未验证”，或为这一列提供对应原始安装/构建证据。 |
| P1-02 Git 权限 | **通过** | `07_OA_ChatGPT_Collaboration_Rules.md:18–30` 与 `08_OA_Migration_Master_Instructions.md:44–47` 明列正式 OA 默认仅本地提交，push、创建 PR、合并、发布须负责人针对性授权。固定正式 OA `docs/decisions.md:9`、`AGENTS.md:180` 及工作区协作协议支持。Lab 按其协作协议 §5 走明确授权的任务分支，合并单独批准。两个项目的授权各自适用。 |
| P1-03 部门规则 | **部分完成** | `03_OA_Decisions_And_Architecture.md:27–44` 已补齐仅管理员写、HR 全公司基础信息、员工本人部门最小字段、只读并集、授权祖先、顶级可移动/禁删、温和停用、编码及引用阻断。正式 OA 工作树 `docs/decisions.md:24–25` 的 Q3.1/Q3.2 仍有实质遗漏：同级部门名称软删后可重用且生成新 ID、同父级名称忽略大小写并去除首尾空格、不同父级可同名、顶级共享命名空间、Java 与 MySQL 比较一致。包里只写编码复用及同级唯一。“主管本部门及下级”可追到 V9.2.1 草案 `spec.md:130–131,189–195`，D-017 相应段只明定 HR、员工和多角色，不宜把主管范围归为 D-017 授权原文。应补齐名称规则，标注主管范围为规格；另明确禁止用首个主管虚构部门负责人，以及历史公告用最后保存名称且无发布时快照。 |
| P1-04 Task 0 | **通过** | `05_OA_Technical_Details.md:45–53` 区分两列更新、有效 Token 退出 HTTP 200 和缺失或失效 Token 401。固定 `AuthController.java:64–65,120–123`、`SecurityConfig.java` 与 `LoginTest.java:202–215` 支持。缺失 Token 行为为静态安全链核验。固定版 store 的 finally 负责清理会话，WL-011 与工作树 store、布局、请求拦截代码补证历史 401、跳转和取消弹窗行为；报告将该修复绑定于 WL-011。 |
| P1-05 分层验收 | **通过** | `02_OA_Development_Timeline.md:31–32`、`04_OA_Feature_Status.md:31–34` 已分开 L-005 的 P00 负责人验收、L-009 的七份契约冻结、L-010 的数据集接受及残余风险、L-021 的整体规格与审查材料验收。对照 `1bd1e3b:docs/DECISIONS.md` 第 50、115、128、292 行起各条原文，L-021 保留 PASS WITH CONDITIONS、候选方案及运行 Not Run。 |
| P1-06 Lab M1 | **通过** | `04_OA_Feature_Status.md:35,39–41`、`05_OA_Technical_Details.md:74–92` 已记录两次失败和第三次 11/11，分开正式 OA HTTP、Lab 健康与错误路由、Wiki+RAG 端到端，并保留正式受限 HTTP、生产压测、主动 1213 死锁三项 NOT RUN，两项传递依赖许可证原文 NOT VERIFIED。实读 `b2b51fc` 的 `joint-1/2/3.log`、矩阵 `cases` 的 M1-01～11、Maven 203 项中 171 通过及 32 跳过、JCS 141/141 与 ACL 24/24 JSONL，以及清理日志。`73fd4de:LabRouteRegistrationTest.java` 断言仅健康与错误路由。L-040 §1、3、4 支持负责人验收、独立结论保留条件和四项边界；L-036 的 D-D17-02 逐名支持两项未核验。 |
| P1-07 隐私 | **当前快照清理通过，公开历史待负责人处置** | `01_OA_Project_Master_Context.md:8–11`、`README.md:10`、`Evidence/README.md:19,32` 移除了首轮识别的实名组合、个人绝对路径及私人目录名。旧提交仍是本轮提交直接父提交。禁用 Git 凭据助手后可读取公开分支；另匿名回读旧 `01` blob 得到 HTTP 200，字节与旧提交相同。旧 `README`、`Evidence/README` 中的隐私命中也在匿名可拉取的祖先历史内。请负责人明确是否保留该历史或另行处置。 |

Lab 证据入口：[L-005/009/010/021 决策](https://github.com/zoujunh/OA-Knowledge-Lab/blob/1bd1e3b4545a713a1095d4813e9e6e379a7d14be/docs/DECISIONS.md)、[L-040 验收](https://github.com/zoujunh/OA-Knowledge-Lab/blob/1bd1e3b4545a713a1095d4813e9e6e379a7d14be/docs/acceptance/P02_M1_L040_FINAL_OWNER_ACCEPTANCE.md)、[M1 原始日志](https://github.com/zoujunh/OA-Knowledge-Lab/tree/b2b51fca31285edd4c0f8df11f0340068a527c3f/experiments/evidence/p02-m1-r2)、[L-036 签收](https://github.com/zoujunh/OA-Knowledge-Lab/blob/7bec88f75cd86e25f9655bf43108c0ea0bfae371/docs/acceptance/P02A_A04_L036_OWNER_APPROVAL.md)。

## 3. 实际文件、Manifest 与隐私扫描

从固定提交逐项读取 `git show <SHA>:<path>` 输出的字节。文件总数 **11**，`MANIFEST.sha256` **10** 条，覆盖 10 份 Markdown。路径唯一且完整，无额外项、空文件或字节完全重复。下表为实际复算的**文件 SHA-256**。Git blob 对象 ID 用于定位 Git 对象，二者分别记录。

| 包内文件 | SHA-256 复算（全部匹配） |
|---|---|
| README.md | `61b0aeeeedbc6019dfe226000fcbfe99fa9398de7b2709f73a2c084513d22f2d` |
| 01_OA_Project_Master_Context.md | `c0e95fe6ff01611728de6084c128e326eafb96d4441343200fe58a0722081c98` |
| 02_OA_Development_Timeline.md | `3d5d153f99920e8ea59e9d1982ca89842c1f6017846204d34a69a51fb5c8bd6c` |
| 03_OA_Decisions_And_Architecture.md | `472bbaf8f4557c63158f02c4467db19fe6655e019e7215f5b17986e2607a879f` |
| 04_OA_Feature_Status.md | `a6adda5bbd90ed255bb09c28f6c7462ae56425975ef65553f58c2704102636db` |
| 05_OA_Technical_Details.md | `5512f4658c4ebd298f5ba89e1021c0203124187d860842cacfb8f2855d5522a2` |
| 06_OA_Open_Issues_And_Next_Steps.md | `b690cc915c1699b6fd669015d51b4995c794798a82e1372ee76fe97ebe7b7654` |
| 07_OA_ChatGPT_Collaboration_Rules.md | `6400a6a8f823f1a526f23d168e306774003cbbc60e7d3f068e47fbb2c22e2d49` |
| 08_OA_Migration_Master_Instructions.md | `362087248ed9da187ba44a46c9640d0bc6f0bd77075a8bc3813c994ed8a50577` |
| Evidence/README.md | `6dfe23e6ce34a3b2e5df25778b40e726d9f47e4df91ff4b0ad5f1d6cf3a81089` |

- 实际差异为 **10 项修改（9 份 Markdown + Manifest）、0 新增、0 删除**。未修改的 Markdown 为 `06_OA_Open_Issues_And_Next_Steps.md`。修改的九份 Markdown 正是上表去掉 `06` 后其余各行。Git commit message 未列路径或数量，独立修订回执未随任务提供，且 GitHub 源分支无 PR、该修订 commit 无可见回执评论，故回执的数字与清单是否自洽 **未验证**。可核验数量以 Git diff 为准。
- 当前 11 文件扫描未命中已知实名、个人绝对路径、旧私人目录名及本次检测覆盖的常见私钥、API/GitHub Token 或 Bearer 凭据格式。仓库 URL 中公共 GitHub 标识为定位用途，人工复核后归为公开标识。证据索引保留相对文件名，未发现其指向本机私人目录的绝对路径。本次检查覆盖迁移包快照及其首轮直接父提交，风险范围不推广到整个仓库历史或外部镜像。
- 首轮旧提交仍含三份文档中的实名或本地路径元数据，保留在公开祖先历史。报告仅列风险位置，旧值未复制。无 Git 历史写操作。

## 4. 额外一致性与新发现

| 编号 | 位置与实证 | 影响及建议 |
|---|---|---|
| R2-01 | `05:9–18` 历史安装版本“同锁文件”。见 P1-01。 | 本轮新引入的历史证据断言，应删除无依据等同或提交安装记录。 |
| R2-02 | `03:31,34–41` 仍缺 D-017 名称规则并将主管范围归给 D-017。见 P1-03。 | 补齐已确认规则与待终审规格的来源，防止越权解释和错误唯一性。 |
| R2-03 | `02:37` 和 `Evidence/README.md:11` 有 12 月 22 日 Word QA，仍未列 `1168bb1` 的 04 独立复审。 | 首轮 P2-01 仍在。QA 报告内容和证据链复审通过，封面日期、负责人逐页检查和最终验收仍待完成。见 [12-22 独立复审](https://github.com/zoujunh/OA-Knowledge-Lab/blob/1168bb1fa99c2a1301319b885da5afd52fc81f0a/docs/reviews/04_V1.2_ROUND3_QA_REPORT_REVIEW.md)。 |
| R2-04 | `06:10` 仍说 API-14 在元数据允许时“必须返回 200”。`1bd1e3b:docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md:517–527` 将 200 标为候选响应，仍有 capability、参数校验、过滤与授权终检。 | 应写为在接口授权和请求校验通过后，正文不可读可独立返回有权元数据。将“冻结 WP-03”改为已采用版本，保留待批准细节。 |
| R2-05 | `06:13,29–34` 与 `02:36`。WP-07 §8.1 的技术直接依赖为 A-05.1，准备稿 §4 另列管理放行。包称 8 份草案已完成且暂存。 | C-00.R 的技术依赖记录正确，实施仍待授权。草案实物、D-M2-01B 拟议隔离库和 6 账号原始依据未见，标为未验证。 |
| R2-06 | `02:34` 把 L-038/L-039 合并称为 A-03.1 正式验收，且整行标 12-10～11。`1bd1e3b:docs/DECISIONS.md:592–624` 两项均为 12-12，L-038 明示 PARTIAL 和运行未执行，L-039 才验收。 | 时间线旧句仍会把实施放行读成验收。拆开 L-037、L-038、L-039，按各自正式决定日期记录。 |
| R2-07 | `Evidence/README.md:19–30` 同段列固定 HEAD 与工作树文件，未逐个注明来源。 | 工作树 V9.2.1、D-017/D-018/C-002、WL-011 及退出修复不得归给固定 Git 对象。补标工作树状态与可复算摘要。 |

Task 1 在 `04:13`、`05:75` 保持 V9.2.1 strict 与 W92-01/W92-02 定向阶段一 PASS、0/18、代码开发未授权。独立复核定位到本地历史审查文件和任务清单，未复跑 strict。D-013 的正式轻量方案和 Lab Wiki+RAG 研究线在 `01:24–25,35`、`03:20,68–77`、`08:35–41` 分离。C-002 在 `03:51` 标候选，未见作为实际批准的 DDL 或开发授权。固定任务书 DOCX 文本证实 9 张核心业务与权限表，固定 SQL 静态核对 9 张基础表、0 物理外键；当前口径在 `03:58–61` 及 `06:12` 可区分，7～8 张指南建议不改变任务书目标。未发现这三处被混入 Lab 的 64 张研究表。

## 5. 待核实与第三方审查条件

- 历史前端实际安装的逐包精确版本、Antigravity 独立修订回执的原文和数量、正式 OA 工作树增量对应的原始批准聊天、M2 草案原件及 D-M2-01B 来源、学术 V1.2 最终负责人签收仍待核实。
- L-040 三项运行验证仍为 NOT RUN，L-036 两项许可证原文仍为 NOT VERIFIED。报告复核的是这些状态和测试记录的真实性。本轮未执行服务器、应用、数据库、构建、Word 验证或许可证合规评估。
- 交第三方前，建议整理方更正 P1-01 和 P1-03，负责人确认 P1-07 历史处置边界，整理方给出新的固定提交与清单。其余事项保留证据或待核实标签。本轮报告属于第二方交付，并维持第三方独立审查和负责人最终验收两个关口。
