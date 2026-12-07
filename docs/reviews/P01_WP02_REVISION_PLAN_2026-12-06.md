# P01-04 WP-02 V0.1 独立审查后修订方案

[Codex/物理数据模型修订方案] [P01-WP02-REVISION-PLAN] [535d6d57d697995208fb17e6d97e54a4fb2e4ed5]

| 元数据 | 值 |
|---|---|
| Task ID | P01-WP02-REVISION-PLAN |
| Deliverable Type | REVISION_PLAN |
| Author | Codex |
| Status | REVISION_PLAN_READY_FOR_OWNER_REVIEW |
| Repository | zoujunh/OA-Knowledge-Lab |
| Base Branch | docs/p01-04-implementation-spec |
| Base Commit SHA | 535d6d57d697995208fb17e6d97e54a4fb2e4ed5 |
| Delivery Branch | codex/p01-wp02-revision-plan-20261206 |
| Delivery Commit SHA | 由本报告的 Draft PR 交接段及 PR head 记录 |
| Artifact Path | docs/reviews/P01_WP02_REVISION_PLAN_2026-12-06.md |
| Artifact Blob SHA | 由本报告的 Draft PR 交接段及该 Commit 的 Git 树记录 |
| Created Date | 2026-12-06 |
| Changed Files | 仅上述 Markdown |
| Owner Approval | PENDING |

交付 Commit 和 Blob 均在提交生成后回读核验。将它们写回同一文件会改变字节和对象身份，故采用协作协议 §7 的外置回执。方案可供审阅，进入实际修订须经负责人批准。文中 **A** 为冻结要求，**B** 为满足 A 的物理方案，**C** 为待批选择，**D** 为后续工作包细节。验收断言为设计，除明确标注的合成摘要外均未执行。

## 1. 基线核验及读取清单

HTTPS origin 为 https://github.com/zoujunh/OA-Knowledge-Lab.git。执行 git status、rev-parse、ls-remote 并按 Commit 读取文件。远端 WP-02 与冻结分支头较上一轮均未变化，原 WP-02 Blob 仍为 d6247a63129ea8b12777095720166abc55acd508。冻结头 0bc14643f50d946971715ecdc9349a59d7d65605，决议来源 decisions/p01-02-v027-freeze @ 4297aada3f71bff1e6a23fb2153bf2bee7b3c1dc。本机原工作区 fix/p01-03-v03-r2 @ 8120745c11c132034f3c2075398b558f92d0aac0，起始无已跟踪修改或暂存，有以下三个未跟踪文件，本轮留在原位：

- P01-03-final-cumulative.patch
- P01-03-final-fix2.patch
- docs/reviews/P01_WP02_PHYSICAL_DATA_MODEL_INDEPENDENT_REVIEW.md

原审查全文本机可读，未纳入本轮 Commit。下表的本地 Git Blob 是按原文件字节计算的身份，未归属于本地 HEAD 或 GitHub。ChatGPT 可直接用本方案列出的缺陷事实与固定源码行复核，无需负责人转发原报告。L-007、L-008、L-009、L-011 继续作为依据，R08 和 WP-01 提供设计与分期上下文。

下表 Commit 别名 WP = 535d6d57d697995208fb17e6d97e54a4fb2e4ed5，Frozen = 0bc14643f50d946971715ecdc9349a59d7d65605，Approval = 4297aada3f71bff1e6a23fb2153bf2bee7b3c1dc。

| 文件路径 | Commit | Blob SHA | 版本 / 冻结身份 |
|---|---|---|---|
| `AGENTS.md` | WP | `b84f9914ebf43cd52b3e622865a98f5a8885e985` | 固定快照 / 实施分支输入 |
| `docs/AI_GITHUB_COLLABORATION_PROTOCOL.md` | WP | `4eedd719d710203407fffb06094cf177bbef2c2d` | V1.0 / 实施分支输入 |
| `docs/PROJECT_STATUS.md` | WP | `37588e62e8461d1dd724e5b69e988a329c16fa68` | 固定快照 / 实施分支输入 |
| `docs/DECISIONS.md` | WP | `82905895a613ebc2fe4974e9a7fe0b2e720d23fd` | 固定快照 / 实施分支输入 |
| `docs/tasks/P01-04_IMPLEMENTATION_SPEC.md` | WP | `e763ca24585c06482a571f45ba35d35c90913a4f` | 固定快照 / 实施分支输入 |
| `docs/design/P01_MVP_MODULE_ARCHITECTURE_V0.1.md` | WP | `3a7c0ab30cb797656791f2ba89c340b1684fb934` | V0.1 / 实施分支输入 |
| `docs/design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.1.md` | WP | `d6247a63129ea8b12777095720166abc55acd508` | V0.1 / 实施分支输入 |
| `docs/research/OA_AI_R08_MVP_ARCHITECTURE_PROPOSAL.md` | WP | `cf2f23b1c29a47013349811af7bc9395530d122a` | 固定快照 / 实施分支输入 |
| `docs/acceptance/P01_02_V0.2.7_FREEZE_APPROVAL.md` | Approval | `13393b1aa8a866d28af812e8844d1ab8f9d3df72` | V0.2.7 / 批准记录 |
| `docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.7_PATCH.md` | Frozen | `827d135df004b832bd503916d75a86e6e86cb574` | V0.2.7 / 冻结或冻结累积依据 |
| `docs/design/P01_LOGICAL_DATA_MODEL_V0.2.md` | Frozen | `2d039b92a2d875eaaa4aa83b2fd550492884aee2` | V0.2 / 冻结或冻结累积依据 |
| `docs/design/P01_MVP_TECHNICAL_CONTRACT_CANDIDATE_V0.2.md` | Frozen | `aa6fb8c10eb32fa0bc4724f5b53297d478a51525` | V0.2 / 冻结或冻结累积依据 |
| `docs/contracts/P01_MINIMAL_API_CONTRACT_V0.2.md` | Frozen | `a81754e736d8831685ff8c78b962bc4e26ca8e3d` | V0.2 / 冻结或冻结累积依据 |
| `docs/design/P01_LOGICAL_DATA_MODEL_V0.2.1_PATCH.md` | Frozen | `c82ec60f30909ea9fa07eb31d0598621d413da23` | V0.2.1 / 冻结或冻结累积依据 |
| `docs/design/P01_MVP_TECHNICAL_CONTRACT_CANDIDATE_V0.2.1_PATCH.md` | Frozen | `bdea978b250341833f6f4595d887124a6a38cee9` | V0.2.1 / 冻结或冻结累积依据 |
| `docs/contracts/P01_MINIMAL_API_CONTRACT_V0.2.1_PATCH.md` | Frozen | `9241890ed6a69a0b798298c13feacd89de3b861a` | V0.2.1 / 冻结或冻结累积依据 |
| `docs/design/P01_LOGICAL_DATA_MODEL_V0.2.2_PATCH.md` | Frozen | `4f0b4093f085b9bae2fdd26990f75cb66174f4d7` | V0.2.2 / 冻结或冻结累积依据 |
| `docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.2_PATCH.md` | Frozen | `6316e9526ecba15df874f02daa7c156587b7cda7` | V0.2.2 / 冻结或冻结累积依据 |
| `docs/contracts/P01_MINIMAL_API_CONTRACT_V0.2.2_PATCH.md` | Frozen | `5a58b0e9d26d29e3526dbae7e7a7af134daf2b31` | V0.2.2 / 冻结或冻结累积依据 |
| `docs/design/P01_LOGICAL_DATA_MODEL_V0.2.3_PATCH.md` | Frozen | `55f29e0a0cc5bb45cd86bc89f1a36a199625a3e9` | V0.2.3 / 冻结或冻结累积依据 |
| `docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.3_PATCH.md` | Frozen | `0dd3db72d3dcc1d126ac2d3d1de6639bb1ab59c2` | V0.2.3 / 冻结或冻结累积依据 |
| `docs/contracts/P01_MINIMAL_API_CONTRACT_V0.2.3_PATCH.md` | Frozen | `acbe25df75c6c66a6315277cf33688a0171af903` | V0.2.3 / 冻结或冻结累积依据 |
| `docs/design/P01_LOGICAL_DATA_MODEL_V0.2.4_PATCH.md` | Frozen | `47d59387f15a82a3dc0ffc621cbcfa3dbba650b3` | V0.2.4 / 冻结或冻结累积依据 |
| `docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.4_PATCH.md` | Frozen | `68ebf49c6a4b9e5328282096d2f5eabd218bdc6d` | V0.2.4 / 冻结或冻结累积依据 |
| `docs/contracts/P01_MINIMAL_API_CONTRACT_V0.2.4_PATCH.md` | Frozen | `36081c501d6ac1bb6eac8b3e5fdccf063a992d39` | V0.2.4 / 冻结或冻结累积依据 |
| `docs/design/P01_LOGICAL_DATA_MODEL_V0.2.5_PATCH.md` | Frozen | `17051351222dd2cb765e97461839a8a84d206869` | V0.2.5 / 冻结或冻结累积依据 |
| `docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.5_PATCH.md` | Frozen | `ac23dbed1c9e80c32365980fbdd31e8c86d818f6` | V0.2.5 / 冻结或冻结累积依据 |
| `docs/contracts/P01_MINIMAL_API_CONTRACT_V0.2.5_PATCH.md` | Frozen | `09f4637aa37d90905d85400d42b4191025e4d5ae` | V0.2.5 / 冻结或冻结累积依据 |
| `docs/design/P01_LOGICAL_DATA_MODEL_V0.2.6_PATCH.md` | Frozen | `e2a3e831d3a515d9f2392776d8ad2120328df79b` | V0.2.6 / 冻结或冻结累积依据 |
| `docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.6_PATCH.md` | Frozen | `51d4ac3008333b93d5895200074301348e59dfc9` | V0.2.6 / 冻结或冻结累积依据 |
| `docs/contracts/P01_MINIMAL_API_CONTRACT_V0.2.6_PATCH.md` | Frozen | `bca69fb0ea00fa83d129c104277bd90e9a59e54b` | V0.2.6 / 冻结或冻结累积依据 |
| `docs/design/P01_LOGICAL_DATA_MODEL_V0.2.7_PATCH.md` | Frozen | `02c42fc7a763d7c47b33d381ce0c52ec7aca252f` | V0.2.7 / 冻结或冻结累积依据 |
| `docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md` | Frozen | `adfdf96931238f8e0c4e924982dac55841eb90a4` | V0.2.7 / 冻结或冻结累积依据 |
| `docs/contracts/P01_MINIMAL_API_CONTRACT_V0.2.7_PATCH.md` | Frozen | `8481b36c53f5fc12aca29c0e8535796a7fdfad7d` | V0.2.7 / 冻结或冻结累积依据 |
| `docs/reviews/P01_WP02_PHYSICAL_DATA_MODEL_INDEPENDENT_REVIEW.md` | 本地未跟踪 | `8259017d8750972933074a71ce8f871cacafc20e` | 上一轮独立审查；非冻结，SHA-256 0367b074700f35c51587d2999149b1e45e718417e7ecb913e7095d67decdaad8 |


## 2. 缺陷重新核验与修订追踪矩阵

W、T、L、A0 等简写分别指 WP-02、主技术契约、逻辑模型、API 契约（API 版本以下以“API”标注）。版本及文件均可由 §1 定位。状态为问题核验口径，各项尚待实施；本轮不关闭缺陷。

| 缺陷与重新核验 | 固定位置及实际差异 | 修订方案、物理/应用责任与验收 | 依赖 |
|---|---|---|---|
| P0-01 · CONFIRMED | W §5.2 L387 缺编制者，L733 已有 SQL 列；T V0.2.5 L218–226、L V0.2.5 L76–89、API V0.2.7 L47–60 与 L266–278 固定 v2 | A/B §4.1 精确投影，拒绝伪造编制者，改变编制者即改变 hash。API-19 双身份独立，两个自审负例均拒绝且无新审核。 | WP-02，WP-05 验证 |
| P1-01 · NEEDS_OWNER_DECISION | W L949–968；API V0.2.1 L19–39 六态工作流与 T V0.2.4 L129–148 四态投影冲突，T V0.2.7 L36–52 继承 | A/C §3 比较扩枚举与明确四态投影；SQL 暂保留 VARCHAR(32)。六态逐条生成或依法拒绝，冻结前演练旧快照重放。 | 负责人、WP-03 |
| P1-02 · CONFIRMED | W L169–175、L394–411；T V0.2.7 L299–304、L344–357 | A/B/C §4.2 双投影状态和历史复合回查，撤回当前引用仍保留历史 hash。负测只改任一投影或晚到审核均失败。历史 review ID 单列待裁定。 | WP-02、负责人 |
| P1-03 · CONFIRMED | W L196–213、L826–887 固定 entry 写“至少”，父键和 Ref 复制值可错绑；T V0.2.7 L62–79、L146–173 | A/B §4.3 用 Root/Entry 枚举并双向核对 Ref、映射和历史输入。缺一、额外、跨 topic 与改 version 均 fail closed。 | WP-02/08 |
| P1-04 · CONFIRMED | W L479–490 仅原则；L V0.2.7 L130–173、API V0.2.2 L4–5 | B §5.1 补完整有序 UK、复合 FK、NULL/0、行序与迁移。五类跨属主及正确 ID 错版本均被拒。 | WP-02；部署 WP-06 |
| P1-05 · CONFIRMED | W L250–256、L649–721；L V0.2 L43–65、API V0.2 L86–109、V0.2.1 L19–45 | A/B 加 Release 成员表、namespace UK、状态 revision、同版本审核指针及 Raw 发布/撤回事件；有效关系需证据与时间，锁内防环和冲突。两 Release 重用同 DV 时保留各自归属；同微秒审核按序号对齐。 | WP-02/03 |
| P1-06 · CONFIRMED | W L262–274、L619；L V0.2.4 L7–41、V0.2.5 L7–26、T V0.2.7 L359–369 | A/B §5.3 权威 join + 正反集合 + 同域复合键。并发撤销先提交后旧 cache 返回不得含正文；双域迁移漏一域则整体失败。 | WP-02/04/08 |
| P1-07 · CONFIRMED | W L424–438、L617、L795–824；API V0.2 L134–144、V0.2.2 L4–11 | A/B §5.4 保留校验、审核和候选产物身份，E/N/B、双指针与发布事件同事务。错误 index/build 或用 Raw anchor 冒充派生引用拒绝。 | WP-02/03/08 |
| P1-08 · CONFIRMED | W L521、L621、L903–938；T V0.2.5 L59–96、V0.2.7 L185–216 | A/B §6 明确终态写入、唯一 processing/outcome、业务事务与 Outbox；模拟提交前回滚无事件、投递后崩溃按稳定键不重复。 | WP-02/03/08 |
| P1-09 · CONFIRMED | W L314–318；L V0.2.4 L111–133、API V0.2.4 L62–99 | A/B/D §5.5 保全复现字段、域互斥及撤销门禁；已撤销场景或错误载荷 hash 不运行。功能分期待负责人批准；隔离由 WP-09。 | WP-02/03/09 |
| P1-10 · CONFIRMED | W L560–637 与 T V0.2.7 L231–260 排名一致，W 缺锁后执行细节；API V0.2.7 L236–248 | A/B §6 枚举、预锁、current-read、CAS 和回滚重试。闭包增加/减少、外键取锁及 NULL active 指针竞态须测试。 | WP-02/06/08 |
| P1-11 · CONFIRMED | W L374–383、L628–632 未明确最新候选必要条件；API V0.2.7 L266–278 | A/B §6 用 I1/I2/I3、双 CAS、最新约束和跨文档事务；I2 即使两个 expected 匹配也不能晋升。 | WP-02/08 |
| P2-01 · CONFIRMED | W L762–816 采用通用 topic varchar；T V0.2.4 L387–395 规定 ASCII/64 | A/B §5.2 统一类型、collation 和无损输入。65 字符、大写、连续连字符、Unicode 均拒，长度边界由 API 与 JDBC 一起测。 | WP-03/06 |
| P2-02 · CONFIRMED | W L74–87 原则有，示例范围与语法检查不齐；T V0.2.4 L202–216 | A/B §5.2 哈希、精度、整数逐列校验。测 M/M+1、uppercase SHA、7 位微秒、同瞬时不同 offset。 | WP-05/06 |
| P2-03 · CONFIRMED | W L284–291、L462–472；T V0.2.4 L303–377 | B 以 scope_version + 非空侧 claim tuple 条件唯一，行 CHECK 验成组 NULL，应用验计数、偏移、同版本 anchor 与无环。重复覆盖/错版/截断均拒。 | WP-02/08 |
| P2-04 · CONFIRMED | W L771–793 仅 active UK；L V0.2.7 L47–60 | A/B/C §4.3 保留历史 mapping 元组、单调 CAS 和不可回收 ID。移除后旧 Snapshot 字节不变，重绑按负责人裁定。 | 负责人、WP-02 |
| P2-05 · CONFIRMED | W L217–223、L329–330；T V0.2 L154–184 | B 先准备、校验且持久化不可变双对象，DB 同事务切引用，缺对象拒绝，孤儿按引用校验后回收。Outbox/日志字段白名单。注入写稳和 DB 回滚故障。 | WP-06/09 介质 |
| P2-06 · PARTIALLY_CONFIRMED | W L303–320 digest 口径未定，UK 风险取决于是否仅权重摘要；单 Index 指针与多 index_type 未解释；L V0.2 L32–39、L V0.2.2 L4–8 | B/C 模型身份包含 tokenizer/前缀/运行语义，明确索引整包或单索引。Raw/Wiki 互斥，记录排序原值和复现参数。用同权重不同配置及少一索引成员负测。 | WP-03/05/07 |
| P2-07 · CONFIRMED | W L302–312、L328–330、L541–552；L V0.2.2 L10–12 | B 审计明确 target_type/id，贡献通过同版本 Anchor 推导或显式校验 section。保留一套 embedding 唯一键，反序只按查询需要先审执行计划。 | WP-02/07 |
| P3-01 · CONFIRMED | W L238、L340 排版和小节编号 | B 修反引号与 §5 编号，校验跳转及跨引用。 | WP-02 |

## 3. 负责人待决策

### O01 业务状态与 Manifest 投影

API-15 写 approved/rejected，API-16 只消费 approved。T V0.2.4 的 projection 仅 draft/pending_review/published/withdrawn，V0.2.7 保留。现稿的 VARCHAR(32) 只解决存储。下列方案均涉及冻结解释或修订，未经批准只允许保留业务列与待定投影，不产出含歧义状态的可发布来源 hash。

| C 候选 | 业务、数据模型与 API | Manifest、历史与正式文件 |
|---|---|---|
| A 扩展投影枚举 | 业务/审核/发布语义及外部 API 状态维持六态。直接投影同名状态，避免反查 review 才能解释状态。 | 推荐版本化新 schema 明示六态。增加适用 schema 兼容读取，旧 v3 bytes/hash 保留，现行迁移产生新版本并原子失效依赖。需新增 T/L 枚举与迁移补丁、API 宣告版本及错误兼容、验收向量/决策；冻结原件不编辑。 |
| B 四态可见性投影 | 业务状态六态保留，建议 approved/rejected 均投影为 pending_review，review 决策/终态由 document_reviews 保留。pending_review 在投影专指“已进入审核流程、尚未发布”，业务实体仍区分允许发布与禁止发布。 | 继续使用四个字面值，须批准明确映射、同事务审核事件策略及算法版本识别。旧快照只按其生成规则验证，已落历史不得重写。新增 T/L 投影语义补丁、API 字段区分和验收矩阵。依赖外部消费者不把投影当审核事实。 |

推荐 A。状态身份本身影响审核、发布与重放，显式区分比隐式折叠更容易交叉验证。代价是新 schema、多版本读取与迁移验证。若负责人优先维持旧消费者，则 B 必须先证明投影消费者只用可见性，并独立取 review 事件。

### 其他待批 C 项

- 最后 Scope 已失效时 amendment_scope_refs.scope_review_event_id 输出 null，还是保留最近历史 ID。建议当前投影显式 null，历史事件用不可变 scope_version_id 可重查。两候选均保持最近 hash、unresolved、拒绝旧审核。需与 T V0.2.7 §6.5 / API §14 同步澄清。
- 同 mapping_id 的重绑与删除后重新加入。建议 ID 锚定绑定身份，改绑定时退休旧 ID 并分配新 ID，身份未变的成员版本更新按 CAS。有需求要求原 ID 跨绑定保留时，需负责人批准历史版本身份和同 ID 语义。
- Wiki 索引是否以一个 bundle 对应唯一 active pointer，历史专项是否首批启用，以及首批未启用的能力边界。推荐先按 WP-07 给门禁表，索引 bundle 候选须经 WP-05/08 论证。
- 实际角色映射、内容介质、驱动/部署、向量参数、Outbox 外部服务幂等能力、评测 Vault 均由指定工作包提交审批，当前不作选择。

## 4. 字节、投影和不可变身份实施方案

### 4.1 ClaimInventory v2 精确根

| A 固定字段 | B 数据来源和物理落位 |
|---|---|
| schema_version | API-18 只接受 claim-inventory-jcs-v2，服务器以该常量输出，claim_inventory.schema_version 非空 |
| inventory_id | 服务端分配，claim_inventory PK |
| inventory_version | DV.inventory_sequence CAS 后分配，claim_inventory.inventory_version 正安全整数 |
| document_version_id | 路径经锁内读取 DV，claim_inventory.document_version_id FK |
| inventory_creator_principal_id | 服务端认证 Principal，claim_inventory 同名非空 FK，拒绝客户端覆盖 |
| canonical_text_sha256 | 锁内以 DV.canonical_text_sha256 校验并固化 |
| normalization_version | 锁内以 DV.normalization_version 校验并固化 |
| section_inventory | 锁内核对 API-18 清单和完整 SectionVersion 集合，持久化 claim_inventory_section，字段 section_version_id、canonical_text_sha256、start_cp、end_cp、claim_count |
| claims | 验证 API-18 claim 从属及 EvidenceAnchor 后写 claim_inventory_claim，字段 section_version_id、claim_key、start_cp、end_cp、claim_text_sha256、evidence_anchor_id |
| section_count | 由 section_inventory 长度计算，claim_inventory.section_count |
| claim_count | 由 claims 长度计算，claim_inventory.claim_count |

以下规范化规则共同适用：对象属性按 RFC 8785 UTF-16 排序；章按 section_version_id、claim 按 (section_version_id,claim_key) 无符号 UTF-8 排序；无 claim 章节留行，空数组为 []；拒绝重复及多余/缺字段；明确可空字段才输出 null，当前 v2 根及两类固定成员不接受任意 null。偏移为半开 Unicode code point，核对章区间、同版 canonical hash/normalization 和原文 quote bytes。根摘要排除 hash、created_at、Attestation 和当前头，保存无 BOM 的精确 UTF-8 BLOB。待修版按 T V0.2.5 §4.1 覆盖 T V0.2.4 §6.1 的旧根。

合成向量使用 canonical 正文 abc，单章 sec-1，零 claim。以下已按所示紧凑 ASCII 规范字节在本地用 .NET SHA-256 复算，无换行，替换编制者后仅变该字段。该证据限摘要复算，完整 RFC 8785 实现、跨语言和真实 API 待验。

```json
{"canonical_text_sha256":"ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad","claim_count":0,"claims":[],"document_version_id":"dv-1","inventory_creator_principal_id":"p-a","inventory_id":"inv-1","inventory_version":1,"normalization_version":"canonical-text-v1","schema_version":"claim-inventory-jcs-v2","section_count":1,"section_inventory":[{"canonical_text_sha256":"ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad","claim_count":0,"end_cp":3,"section_version_id":"sec-1","start_cp":0}]}
```

- p-a SHA-256: `39cf877e57dc6f137afc6b13f5a146b65be152ea307f23e01cdec2aee0e13302`
- p-b SHA-256: `7f7225eb1a778c1d856b71d40b295f522bdc213911a3cd278a289899dc6296d1`
- 负断言：增加 created_at、删除编制者、v1 schema、章节漏项、UTF-16 偏移代替 code point 或客户端发送编制者均失败。API-19 用 Principal 与 DV 创建者及 Inventory 编制者分别比较，两次均不等方可成功。非创建者兼任发布者按 L-008 判定，历史审核事件保持原字节。

### 4.2 Scope 双投影

N 为已分配最新序号，H 为该版本摘要，E 为该版本唯一终态事件。当前指针归零仅发生于首次；后续失效清 ID 并保留序号，借 relation_id + N 回查不可变根。

| 动作 | current_scope_version | current_scope_version_id | scope_manifest_hash | validation_status | scope_review_event_id | relations | amendment_scope_refs |
|---|---|---|---|---|---|---|---|
| 首次无 Scope | 0 | NULL | NULL | unresolved | NULL | null hash，unresolved | 此 relation 无成员 |
| API-20 创建 | N=N旧+1 | 新 Scope | H新 | unresolved | NULL | H新，unresolved | 新两侧 inventory hash/attestation，H新，unresolved，review ID 显式 null |
| API-21 批准 | N | S | H | validated | E批准 | H，validated | 同 hash/状态，指向 E批准 |
| API-21 驳回 | N | S | H | rejected | E拒绝 | H，rejected | 同 hash/状态，指向 E拒绝 |
| Inventory 替换或已批准的失效触发 | N 保留 | NULL | H最近 | unresolved | 当前审核指针 NULL | H最近，unresolved | 成员保留原 inventory refs 与 H最近，unresolved；review ID 见 §3 |
| 失效后 API-20 再建 | N+1 | S新 | H新 | unresolved | NULL | H新，unresolved | 替换成员，旧 Scope 与 ReviewEvent 所有字节保留 |

A 只接受当前非空 Scope 指针申请审核，晚到拒绝。B 当前状态和历史清单分列，历史审核经 scope_version_id 唯一读取，不以时间戳择取。Scope JCS v2 根含 schema_version、relation_id、两侧 inventory ID/hash、两侧 attestation ID、两侧 claim_count、entries；entry 固定使用 T V0.2.4 §6.2 列表。entries 以 scope_entry_id，evidence_anchor_refs 以 evidence_id 排序。mapped/carried_forward 两侧均非空，后者 hash 相等；unchanged/removed 仅 source，added 仅 target。不适用侧固定字段全部显式 null。每侧 Claim 恰好一次且证据属相同版本。Scope hash 排除事件及自身，后者只记录审核证据。W05-SCOPE-PROJECTION 与 RACE-16/17 应覆盖以上各行、跨两个来源及任何一侧写失败。

### 4.3 双输入与 SourceMapping

A SourceMappingManifest v3 根只有 schema_version、logical_document_id、source_mapping_version 和八数组。固定字段见 W §3.2.1 与 T V0.2.4 §3.2，累积覆盖见 T V0.2.7 §1.2/§6.5。采用共同的 UTF-8 排序键、显式 null、空数组 [] 并拒绝额外字段。每次规范数组实际变化，相关来源恰增一次并同事务保存不可变 bytes/hash。

| 投影数组 | 主键排序与权威来源 |
|---|---|
| document_versions | document_version_id，DV 归属/生命周期/时点/双内容 hash，O01 决策后映射 |
| relations | relation_id，关系端点、类型、effective_at、当前状态和最近 Scope hash |
| access_scope_bindings | binding_id，作用域、策略域、绑定版本及状态 |
| document_reviews | review_id，文档版本、审核内容 hash、决定、Principal、UTC 时间 |
| claim_inventory_attestations | attestation_id，只读 DV 当前 Inventory 所指 complete 当前审核事件，候选历史排除 |
| amendment_scope_refs | relation_id，依 §4.2，首次缺成员与存在成员且值为 null 区分 |
| policy_bindings | binding_id，域版本、ACL/policy hash、状态，由 §5.3 验证 |
| principal_mapping_snapshots | principal_mapping_domain_key，权威正反依赖和版本/hash |

BuildSourceRef、WikiContribution、SourceTopicMapping、工作流与 Build snapshot hash 排除。TopicMappingManifest v1 根固定 schema_version、topic_key、topic_mapping_version、source_topic_mappings；成员固定 mapping_id、logical_document_id、document_version_id、mapping_version，按 mapping_id 排序。member_state、时间等物理列排除。端点不能错绑，active 同 topic/doc_version 唯一，历史保留。空根允许，API-04 空源拒绝。

BuildSourceSnapshot v3 根精确六字段：

- schema_version=build-source-snapshot-jcs-v3、build_id、topic_key。
- topic_mapping_snapshot = topic_key、topic_mapping_version、topic_mapping_hash。
- source_mapping_snapshots = logical_document_id、source_mapping_version、source_mapping_hash 的数组，按 doc ID 去重排序。
- sources 为非空数组，按 document_version_id 排序且唯一。固定 19 字段为 source_entry_key、mapping_id、mapping_version、document_version_id、logical_document_id、raw_bytes_sha256、canonical_text_sha256、normalization_version、captured_source_epoch、access_scope_id、policy_version、policy_hash、acl_hash、published_at、effective_from、valid_until_exclusive、withdrawal_event_at、relation_scope_refs、snapshot_entry_hash。

source_entry_key 等于 mapping_id；relation_scope_refs 为 (relation_id,scope_manifest_hash) 且 relation_id 唯一、空数组显式 []，仅收完整已验证关系。published_at/effective_from 非空，截止允许 null，withdrawal_event_at 固定 null。先对每项排除自身 entry hash 计算，再对含全部 entry hash 的精确根计算 SHA-256，根 hash 不在根。时间为 UTC 六位微秒。B MySQL 使用 (build_id,topic_key) 对应 WikiBuild、(topic_key,topic_mapping_version,topic_mapping_hash) 对应历史 Topic 根和 (logical_document_id,source_mapping_version,source_mapping_hash) 对应历史 Source 根。后者若只存在 BLOB 中，由服务端锁内批量核对；若要 DB FK，可用不可变子表。历史键设计须先做索引预算。

B Mapping 可由不可变历史 tuple (topic_key,mapping_id,mapping_version,logical_document_id,document_version_id) 保留，若五列索引超限以 (mapping_id,mapping_version) 定位不可变 tuple，应用锁内比对其余列。Entry PK(build_id,mapping_id)，UK(build_id,document_version_id)，FK 到同 root 历史 mapping；Ref FK(build_id,mapping_id)→Entry，复制版本/文档/主题可择用完整复合父键或同事务校验。Root 按 (topic_key,build_id)，Entry 按 (logical_document_id,build_id) 枚举，随后以两向差集与完整元组核对 Ref 和捕获的映射。仅核摘要或 Ref 不足。失效枚举应覆盖所有可能服务或发布的 Build；终态删除/退休 Ref 的口径若需改冻结含义须裁定。Snapshot 一经提交禁止重写，也不引用未来会在原行更新的 mapping_version。

## 5. 物理字段、DDL 与接口映射

### 5.1 即时外键和建表顺序（B）

下列每个父元组建立同序显式完整 UK（已为 PK 时复用），子元组建立同序索引及 RESTRICT FK，ID 的类型与排序规则一致。SQL CHECK 只管单行形状，业务完成态/归属规则由对应事务复核。映射不得引用可变化的“当前版本”行作为历史键。

| 指针子元组 | 唯一父元组 | NULL/初值与独立业务门禁 |
|---|---|---|
| DV(document_version_id,current_inventory_id,current_inventory_version) | Inventory(document_version_id,inventory_id,inventory_version) | NULL 当且仅当 version=0。非空版本 ≤ inventory_sequence；完整 Attestation 与选举约束由 API-19 |
| Inventory(inventory_id,current_attestation_id,attestation_version) | Attestation(inventory_id,attestation_id,attestation_version) | NULL 当且仅当 version=0；父 Inventory ID/version/hash 复核，历史事件不改 |
| Relation(relation_id,current_scope_version_id,current_scope_version) | Scope(relation_id,scope_version_id,scope_version) | 初始 NULL/0；失效后允许 NULL/正数；非空必须正数，最近历史另用 (relation_id,scope_version) 定位 |
| TopicGeneration(active_build_id,topic_key) | WikiBuild(build_id,topic_key) | active 指针组均 NULL 或均非 NULL，available 要求双非空 |
| TopicGeneration(active_index_generation_id,topic_key,active_build_id,source_epoch,publication_generation) | SearchIndexGeneration(index_generation_id,topic_key,build_id,source_epoch,target_publication_generation) | 非空状态由同组 CHECK 保证其余关联字段非空。ready、候选摘要和 E/N/B 在唯一键锁下复核；终态退回不复活旧 ID |
| Record(idempotency_record_id,current_attempt_id) | Attempt(idempotency_record_id,attempt_id) | 初始化事务内短暂 NULL；提交时控制层必须持非空 current 且状态相符 |

建表先建身份/guard/release/文档根、Topic 根及 Record。后建 DV、Relation、Scope/Policy 的无循环基础表、审核、Inventory/Attestation、Mapping 与历史快照、WikiBuild、Index、Entry/Ref、Attempt/Audit 等，循环指针先作为列。具体地 DV 先于 Inventory，Inventory 先于 Attestation，Relation 先于 Scope，TopicGeneration 先于 Build/Index，Record 先于 Attempt。按上表逐条执行未来的 ALTER 计划：先加父完整 UK 与子同序索引；扫描历史重复、NULL 形状和 orphan 全部为零；在隔离迁移窗口逐条加命名即时 FK 并回查目录，对现有数据校验保持启用；再验证拒绝用例、最后启用写流量。关系外键两侧不随意加“同逻辑文档”约束，允许冻结关系明确支持的跨文档端点。创建实例顺序为父空指针→子→带条件更新父。Index 先绑定 Build，发布事务才从 NULL/旧配对判定并切到新配对。规划 FK 检查父锁、避免审核事件插入后补取低序锁。无真实 ALTER/迁移已运行。

### 5.2 字段配置与读取口径（A/B/D）

所有 §5.6 表继承以下模板，逐表差异优先。PK 和 mandatory FK 均 NN，无隐含默认。SID=VARCHAR(128) utf8mb4_0900_bin，非空、逐字校验，API 超长拒绝；topic_key=VARCHAR(64) ASCII 二进制，严格小写单连字符格式；operation 用 ASCII 精确枚举，idempotency_key VARCHAR(191) 二进制并由 API 显式限长；复合 FK 两端一致。状态 VARCHAR(32) NN、域有穷可加 CHECK；O01 暂不用缩窄枚举。HASH=CHAR(64) ascii_bin NN，精确小写 hex 验证；Git OID 单列 VARCHAR(64) ASCII nullable，按算法配置验证。VC 文本/定位值按语义分别使用短名称 128/191、标题和 opaque 定位 512，待 API 对照验证边界。UTC=DATETIME(6) NN，事件由同一权威时钟，JDBC 显式 UTC+微秒，未发生事件列显式 nullable，拒绝无时区、超六位输入及闰秒；DATE 保持日历日期。VER=BIGINT UNSIGNED，JCS 值 0…9007199254740991，版本通常 1 起，明确的空指针计数初始 0；计数/偏移非负，区间满足 start<end。布尔 TINYINT CHECK 0/1，逻辑必须显式写入，默认仅允许正文拒绝/底层空状态等已列情况。JCS bytes MEDIUMBLOB NN，依规范重算 SHA；普通 JSON 仅非哈希配置或辅助读取，禁作字节权威。大内容独立引用，限长/备份由 WP-05/06 量化。向量 BLOB 逐格式校验位宽、维度、数值、字节长和 digest。MySQL 8.0.17+ 仅候选能力前提，注意 8 KiB page 下 1536 字节不容 1788 字节复合键，实际配置及参数在 WP-06 验证。CHECK 需显式含 NULL 语义，FK/UK 不替代事务。 [MySQL FK](https://dev.mysql.com/doc/refman/8.0/en/create-table-foreign-keys.html) · [InnoDB 键长](https://dev.mysql.com/doc/refman/8.0/en/innodb-limits.html)

### 5.3 Raw 和权限权威链（A/B）

Release 写不可变 release_version_member(release_id,document_version_id) FK/PK，允许同一不可变 DV 被多个快照引用，按 doc 命名空间与 stable_doc_key 唯一。DV 内容、normalization、原始及规范化双摘要仅新版本写；生命周期 revision 单调，API-03/15/16 expectedVersion 比对 revision，成功恰一行。DocumentReview 以 review_seq 和 (DV,review_id) 确定选中事件，校验双 hash 和 normalization。Raw 发布/撤回各保留不可变事件与同版 hash，审核与发布均须不同于 creator，同一非 creator 可任两者。DocumentRelation 对 supersedes/amends 强制有效时点与证据、端点/anchor/原文归属，禁止自环；事务锁闭包后重验全相关图，禁止环和竞争，不推断替代。

当前授权只有一条 join：服务端启用 Principal/域映射 → 活动 AccessScopeBinding 与相配 PolicyBinding → 同域 Scope、ACLVersion、PolicyVersion/Definition 以及各 Guard 的当前 version/hash，读取 binding 与 policy 的同域唯一有效身份并验证 ACL hash。DV.access_scope_id 若保留只作经核验的绑定引用或历史快照，不能单列授予权限。Policy/Principal 域从稳定根开始 S/X 保护。角色允许项内部 OR、部门内部 OR，两维 AND，空集合 DENY，显式 UNRESTRICTED 才不限制。metadata/body 分开，admin 无自动正文权。membership/域/Principal enabled 的变化同事务提升 mapping，正向依赖与域反向枚举校验完全相等，跨域锁旧与新。策略撤销同事务更新 ACL/策略绑定、相关 SourceManifest 与全部 TopicGeneration。角色具体名单留 WP-04。

### 5.4 Wiki 产物、审核、索引证据（A/B）

候选 artifact_ref/output_hash、双 Snapshot 与候选索引必须固定。API-05 校验的 identity、verdict、version/hash、UTC 保存不可变事件，API-06 审核绑定同一候选 hash、独立 reviewer、decision/time、同 Build。可用带约束的专门事件表或定型审计子类型，不用自由 comment 当权威。发布验证候选验证、审核、双输入和 index ready 后同时 CAS E/N/B，设 active_build/index、availability、N+1 和 PublicationEvent。选择整套索引时用索引代次根及派生类型成员的模型候选，遗漏任一必需成员拒绝激活。Raw Evidence 可单源；Wiki 派生引用 ID 解出 build_id+generation+contribution+anchor，FK 或同事务验证全部同属；查询在响应前逐源重验权限、到期、撤回与 hash。

### 5.5 QueryRun 与历史专项（A/B/D）

query_input_reference 定义 shared_development_dataset 要求 release/question/question_version 非空且 external_opaque_ref=NULL；restricted_external_vault 反向互斥，必须有 policy ref，禁止 bearer URL/token。QueryRun 保存 query_input_ref_id、query_canonicalization_version、resolved_payload_sha256、query_hash、replayability、dereference_result/dereferenced_at，解析成功则三个摘要（payload、resolved、query）相等。按 JSON 解码后的 query 字符串 UTF-8 计算 exact-utf8-v1，不用 HTTP 请求外壳。ApprovedScenarioVersion 按 scenario/version 留不可变受控 as_of/config/允许 evaluator，唯一 ApprovedScenarioRevocationEvent 在同一事务保护下判是否有效。API-17 仅受控 evaluator 和该场景/输入，延期仅关闭 API-17/受限输入能力，Raw 开发集 QueryRun 仍完整。WP-09 决定 Vault，普通日志/Outbox/存档禁止受限输入正文、Gold 及凭据。

### 5.6 56 张表逐项修订矩阵（B，标有候选延期为 C/D）

沿用原编号和领域实体。表内列出的键、列、版本和写入者与 §5.2 默认规则合用。API 栏为 API 编号。追加的技术表/事件均为候选，需在 WP-02 新版本交完整 FK 和索引字典。

| # / 物理表 | 处理 | 字段、键、索引、关联与写责任 | API | 冻结依赖 |
|---|---|---|---|---|---|
| 1 `dataset_release` | 补 | release_id PK，release_name UK，source_commit OID、manifest_hash HASH、created_at UTC；独立 release_version_member 双 FK；不可变导入快照 | 01,11 | L0 §3 |
| 2 `logical_document` | 改 | logical_document_id PK，namespace+stable_doc_key UK，guard_identity 同根，source_mapping_version VER/hash，与快照原子推进 | 01–04,07,15–21 | T7 §1 |
| 3 `document_version` | 改 | DV PK、doc/version_label UK、(doc,DV) UK，FK doc/creator；revision VER、时间列 nullable、双 hash/storage key，复合 current Inventory 和 Review 指针 | 01–03,14–16,18–20 | A1 §§2–5 |
| 4 `document_relation` | 改 | relation_id PK，两端 DV FK、证据按端点验证；类型/时间 CHECK；两端反查索引与 Scope head 三元组；防环 | 02,03,20,21 | T4 §6,T7 §6.5 |
| 5 `document_review` | 改 | review_id PK、(DV,review_seq) UK；reviewer FK、hash/decision/time/trace，服务端追加不可变，DV 当前审核指针 | 15,16 | A1 §§3–4 |
| 6 `section_version` | 改 | section_version_id PK，(DV,logical_section_id) UK，(DV,section_version_id) UK，章序索引；规范 hash/坐标、不可变 | 01,02,09,18 | L0 §7,T4 §6.1 |
| 7 `evidence_anchor` | 改 | evidence_id PK，复合 DV/section FK、release membership 验证；quote bytes/hash/normalization，坐标索引与正文能力 | 09,10,18–21 | T4 §6 |
| 8 `access_scope` | 改 | scope PK、domain FK/UK，ROLE/DEPARTMENT mode 和 metadata/body 可见性拆分，明确 DENY 默认 | 01,02,08,14 | T7 §6.6 |
| 9 `access_scope_member` | 留 | scope/dimension/member 复合 PK、ROLE/DEPARTMENT CHECK，索引反查，父 PolicyGuard 内写 | 08,14 | T7 §6.6 |
| 10 `access_scope_binding` | 改 | binding PK、同域复合 scope/LogicalDocument 归属，binding_version VER、status；(domain,doc) 索引和 current 唯一 | 01,02,08 | L4 §1 |
| 11 `acl_version` | 改 | ACL PK、(doc,acl_version) UK，binding/域/策略版本完整键，snapshot bytes 与 acl_hash 不可变 | 01,02,04,08 | T7 §6.6 |
| 12 `policy_guard` | 留 | domain PK 根、当前 version/hash、updated_at；同域当前定义复核及 S/X | 01–21 | T7 §3/6.6 |
| 13 `policy_version` | 留 | 域/版本 PK、hash/created_by/time，不可变，父 Guard 锁关联；同定义一一 | 01–21 | T7 §3/6.6 |
| 14 `policy_definition` | 留 | 域/版本 PK 与 PolicyVersion FK，schema、定义 bytes/hash，来源一致性检验 | 01–21 | T7 §3/6.6 |
| 15 `policy_binding` | 改 | binding PK，同 scope/domain/doc 配对，ACL/PolicyVersion 复合 FK，活动状态唯一及反查 | 01–21 | T7 §6.6 |
| 16 `principal_mapping_guard` | 留 | 域 PK 稳定 Guard，映射 VER/hash，更新时间，跨域按全序 | 01–21 | T7 §6.6 |
| 17 `principal_mapping_domain` | 留 | 域 PK，当前 mapping version/hash 同 Guard 维护；合并仅经等价证明后再评估 | 01–21 | L5 §1,T7 §6.6 |
| 18 `experiment_principal` | 改 | principal_id PK、principal_key UK、enabled 布尔默认拒绝、时间；认证只读服务端，禁绕域锁更新 | 01–21 | A7 §10 |
| 19 `principal_membership` | 改 | principal/domain/dimension/member PK，FK principal/domain，域成员索引用于撤销查询 | 01–21 | A7 §15 |
| 20 `principal_mapping_dependency` | 改 | domain/doc PK与 doc/domain 反查，版本/hash，正反全集同事务 | 01–21 | L5 §1 |
| 21 `source_mapping_manifest_snapshot` | 留 | doc/version PK，schema、bytes/hash/time；不可变快照，active 根比对 | 01–04,07,15–21 | T7 §1 |
| 22 `topic_mapping_manifest` | 改 | topic PK，mapping VER/hash，初始空 JCS 根与版本绑定，layer 85 | 04,07 | T7 §6.1 |
| 23 `source_topic_mapping` | 改 | mapping_id PK，doc/version 复合 FK，active 生成列 UK，历史成员版本、topic 反查 | 04,07 | L7 §7 |
| 24 `topic_mapping_manifest_snapshot` | 留 | topic/version PK 与 hash 完整父键、bytes，topic FK，不可变 | 04,07 | T7 §1.10 |
| 25 `claim_inventory` | 改 | Inventory PK 与 DV/version UK，JCS v2 编制者与计数，Attestation pointer 与不可变主体区分 | 18,19 | T5 §4.1 |
| 26 `claim_inventory_section` | 改 | inventory/section PK，DV/Section 复合归属，计数/偏移/摘要与全章节核对 | 18 | T4 §6.1 |
| 27 `claim_inventory_claim` | 改 | inventory/section/claim PK，FK inventory section 与 anchor，偏移/摘要验证，不可变 | 18,20 | T4 §6 |
| 28 `claim_inventory_attestation` | 改 | attestation_id PK、inventory/version/attestation 元组，creator 独立性、结果与时间，不可变 | 19,20 | A7 §13 |
| 29 `amendment_scope` | 改 | scope_version_id PK，relation/version UK，两侧 Inventory/Attestation 完整身份与 hash，状态由独立事件投影 | 20,21 | T7 §§4,6.5 |
| 30 `amendment_scope_entry` | 改 | entry_id PK，scope/version FK，两侧 claim 元组各唯一及成组 NULL，disposition/check、hash | 20,21 | T4 §6.2 |
| 31 `amendment_scope_evidence_ref` | 留 | entry/evidence PK 双 FK，重复拒绝，证据范围同侧检查，规范排序 | 20,21 | T4 §6.3 |
| 32 `scope_review_event` | 改 | review_event PK，scope_version_id UK，同 Relation/Scope FK，actor/时间/hashes/ids，不可变 | 21 | A7 §§6,14 |
| 33 `wiki_page` | 改 | page PK、topic UK，与 Build 同 topic；scope 显示快照不独立授权 | 04,06,08 | T7 §1.4 |
| 34 `wiki_build` | 改 | build_id PK、build/topic UK；校验/审核事件 FK、候选 hash、E/N/B 与 index 绑定，内容不可变 | 04–07 | A2 §API-07,T7 §1.4 |
| 35 `build_source_snapshot` | 改 | build_id PK、同 topic 完整 FK，topic/version/hash 历史绑定，topic/build 索引、根 bytes，历史只读 | 04,07 | T7 §1.10 |
| 36 `build_source_snapshot_entry` | 改 | build/mapping PK、build/document_version UK，历史成员 FK 与复制值校验，doc/build 反查；19 字段 | 04,07 | T7 §1.10 |
| 37 `build_source_ref` | 改 | build/mapping PK 同 Entry FK，复制元组和索引双向核验，仅派生 | 04,07 | L7 §7 |
| 38 `wiki_contribution` | 改 | contribution PK，build/section/evidence 同版归属、发布 generation 与不可变发布输出绑定 | 07,09,10 | T2 §4,T7 §1.4 |
| 39 `topic_generation` | 改 | topic PK，E/N VER、双 active 指针、availability、时间与失效原因；§5.1 | 03,07,08,16,19–21 | A2 §API-07 |
| 40 `search_index_generation` | 改 | index PK、topic/build/N/index_type UK，候选 N+1 和 ready/hash、复合 active 父键，产物引用 | 04,07,08 | T2 §3 |
| 41 `chunk_record` | 改 | chunk PK，Raw/Wiki owner 外键互斥，section/偏移/内容 hash、token_count、chunker，来源查索引 | 08,12 | L0 §§2–4 |
| 42 `model_artifact` | 改 | model_ref PK，完整运行 digest 与参数身份，单权重摘要不足，tokenizer/pooling/prefix | 08,11 | L0 §4 |
| 43 `embedding_record` | 改 | embedding PK、(model_ref,chunk_id) UK 及双 FK，格式/维度/归一化/bytes/hash；反序索引按查询决定 | 08 | L0 §4 |
| 44 `experiment_config_version` | 留 | config_version PK 与 key/version UK，固定 as_of/Top-K/hash/bytes，不可变 | 08,11,12 | L2 §4 |
| 45 `approved_scenario` | 延期候选 | scenario_version PK+scenario/version UK，批准状态/time/evaluator/config FK 与 as_of，Vault 启用前完整 | 17 | A4 §6 |
| 46 `approved_scenario_revocation_event` | 延期候选 | 撤销事件 PK、scenario_version UK FK、actor/time/reason，锁下查 revoke 事实 | 17 | L2 §4 |
| 47 `query_input_reference` | 改 | ref PK，双域互斥、release/question/version 或 opaque ref，exact-utf8-v1、payload hash 与 policy | 12,17 | L4 §6 |
| 48 `experiment_run` | 改 | run PK，release/config/model/principal FK，commit/prompt hash、映射版本、开始结束、状态 | 11,13 | A0 §§11–13 |
| 49 `query_run` | 改 | query PK，run/input/scenario/config FK，解引用全字段、hash、最终重验、latency，run/time 索引 | 08,10,12,13,17 | L4 §6 |
| 50 `retrieval_candidate` | 留 | candidate PK、query/rank UK，chunk FK，score 及最终序/代次，应用同分 tie-break | 08,12 | L0 §4 |
| 51 `evidence_use` | 留 | use PK，query/evidence FK 与普通索引；多次使用允许，区分派生引用和最终校验 | 09,10,12 | L0 §2,T2 §2 |
| 52 `idempotency_record` | 改 | Record PK、scope UK、current Attempt 复合 FK，request_hash、租约、状态/结果/计数，§6 fence | 全部写 | T7 §2 |
| 53 `idempotency_attempt` | 改 | Attempt PK、record/attempt UK，唯一 processing 生成列、outcome 父键，终态字段约束 | 全部写 | T7 §2 |
| 54 `publication_event` | 改 | event PK、topic/generation UK，build/index FK，旧/新 E/N、actor/time/hash，发布后不可变 | 07 | T7 §1.6 |
| 55 `audit_event` | 改 | audit PK，actor/target/time 索引；事件种类与 outcome 条件唯一，同 Attempt 归属，白名单 | 全部写 | T7 §2 |
| 56 `transactional_outbox` | 改 | Outbox PK、event_key UK，delivery 状态/lease/fence/next_attempt，payload/hash 使用定型白名单 | 有外发的写 | T7 §2.2 |

### 5.7 14 条候选 DDL 与字段目录同步（B）

以下为编辑规格时的逐条差异清单，引用 §5.6 行号。最终目录是唯一列规格，包括复合键、必填与默认，DDL 示例须逐列核对。本轮交付方案，未产生正式 DDL。

| 表 / W 起始行 | 候选列与约束更新 |
|---|---|
| logical_document / 649 | §5.6 #2 补 namespace 与组合 UK，初始化 source_mapping_version 正数且对应空/初始 JCS。 |
| document_version / 663 | #3 增 revision、当前 review 复合字段和 creator FK、Release 成员引用路径、lifecycle 时间组合及现有 inventory CHECK；字节定位不可变。 |
| document_relation / 697 | #4 补关系有条件时间/证据与 scope 当前/历史复合键，scope 计数安全上界，禁自指。 |
| claim_inventory / 723 | #25 增 schema，绑定 creator 与 v2 hash，计数/版本 CHECK 完整，供当前指针的父键含 DV/ID/version。 |
| claim_inventory_attestation / 744 | #28 复合 inventory/version/hash 关联，显式独立 reviewer 外键，新增指针所需同父/同版本 UK。 |
| topic_mapping_manifest / 762 | #22 topic 固定 ASCII，版本/历史关系及 genesis hash；无随意默认 hash。 |
| source_topic_mapping / 771 | #23 保留生成列 CASE 及 active UK，支持 NULL 历史行，doc/version 复合 FK，增加不可变历史版本路径。 |
| wiki_build / 795 | #34 补 page/topic 绑定、审核/校验引用、内容不可变列和候选 index identity；检查隐含父锁。 |
| build_source_snapshot / 826 | #35 同 topic Build 复合 FK、历史 Topic 版本/hash、topic 反查，明确 source 快照从 BLOB 或不可变子表取。 |
| build_source_snapshot_entry / 842 | #36 历史 mapping/FK，doc 归属、19 字段投影、有效时点/整数约束，topic 索引在 Root，doc 索引在 Entry。 |
| build_source_ref / 871 | #37 FK 直接指 Entry，保持原复制列但校验等值，目录与反向索引一致。 |
| topic_generation / 889 | #39 E/N/指针空值与 availability CHECK，补 Build/Index 复合 FK 与失效不变量。 |
| idempotency_record / 903 | #52 确立 scope UK、current FK、租约/结果形状、事务内空初值与 CAS。 |
| idempotency_attempt / 923 | #53 补唯一 processing 生成列和复合 outcome；终态非空，历史不可改。 |

### 5.8 API 物理落位

| API | 物理落位与约束 |
|---|---|
| API-01 | Release member、DV、Section、原始及规范化 hash，pending_review，幂等审计 |
| API-02 | 同 doc 创建新 DV、版本标签、关系证据与受影响闭包 |
| API-03 | revision、服务器双撤回时点、SourceManifest、Topic E/N 双指针清空 |
| API-04 | 双输入 Snapshot/Entry/Ref，同事务并拒绝空集合 |
| API-05 | Build 校验事件，固定候选/快照 hash，完整来源验证 |
| API-06 | Build 审核事件，同候选内容和审核身份 |
| API-07 | TopicGeneration CAS、index ready、WikiContribution 和 PublicationEvent |
| API-08 | Candidate、固定配置、受控 as_of、鉴权及代次，C/D 合并上限 5 |
| API-09 | Raw Anchor 或带 Build/generation 的派生引用，全来源复核 |
| API-10 | QueryRun/EvidenceUse，额外生成审批后才开放，仍需最终校验 |
| API-11 | Run 绑定 Release/config/model/principal/版本与代码 |
| API-12 | QueryRun 绑定不可变 InputReference、解析 Hash 及 Candidate |
| API-13 | 只读取获准的 Run/QueryRun 脱敏元数据 |
| API-14 | 独立 metadata 权限下的文档投影 |
| API-15 | revision、DocumentReview、当前审核身份、actor 独立 |
| API-16 | approved + exact review hash + 非 creator + 全部 expectedSourceEpochs |
| API-17 | 场景/撤销/evaluator 与受限输入 guard，暂不提前启用 |
| API-18 | DV 序号 CAS、v2 inventory 和章/claim 子表 |
| API-19 | 双 CAS、最新候选、current 与失效 Scope 投影 |
| API-20 | 当前两侧 Inventory/Attestation、Scope CAS、不可变版本 |
| API-21 | Scope 当前版本/唯一终态审核、两投影及失效提交 |

## 6. 事务与并发修订方案

A 保留 T V0.2.7 §3 的 28 个排名，逐项检查同一 (layer,entity_rank,无符号 UTF-8 stable ID) 与复合键长度前缀。统一 B 协议：无锁发现只做暂定闭包和 versions；依排名规划 Record→Attempt→Policy/PrincipalGuard(S 读取/X 更新)→全部 LogicalDocument、DV/Relation 及政策审核依赖→Build(80)→TopicMapping(85)→Snapshot/Entry/Mapping/Dependency/Ref(90)→Generation(100)→Index(110)→事件(120)。表中列的是各用例在这条全序上需要取的闭包，省略无关实体，事件、附属表与 Outbox 以父行保护或仅末端追加，不给它们新增冻结 rank。

用已规划的主键/唯一键点锁取得 S/X，显式 current-read 重查全部版本/hash 和正反集合。拟读新成员或更早父行时回滚重开完整事务，不后补低序锁。索引范围只在已持稳定根保护且索引方向明确时用于枚举；把对子表 INSERT 的隐含 FK 父锁、唯一冲突和间隙取锁纳入计划，避免隐式反向锁。缺失根先采用获批稳定键初始化路径。CAS 必须 null-safe 比较当前 ID，按唯一键、expected version/hash 与状态比较，成功状态变更恰一行；幂等无变化由已有成功结果处理。MySQL deadlock/lock timeout 都对整事务明确回滚，再以同 key/hash 有界重发现；业务冲突按冻结错误退出。未经权威校验的缓存读仅可提示锁集合或检索候选。

| 写路径 | 闭包与同事务写入 | 条件冲突及测试断言 |
|---|---|---|
| API-01/02 Raw | Release/namespace 稳定根、Principal/Policy Guard、doc/DV、新版本、涉及关系/证据、旧/新 ACL 和所有来源依赖 Build/topic。双字节先写稳后切元数据，保存章、候选状态、Release 成员、必要来源投影与幂等审计。 | 不得绕过审核；hash 不符或存储不可读全回滚，未持锁新依赖触发重发现。 |
| API-15/16 审核和发布 | 受保护 DV、审核事件/指针、关联来源和受影响关系/Build/topic/index。锁下读角色与内容、revision；API-16 同事务发布时间、状态、完整 epoch map、失效及发布审计。 | 相同时间不按随机顺序选 review，错误 hash 或 creator 拒绝，漏 topic 无发布。 |
| API-03 Raw 撤回 | DV、来源关系、双输入快照枚举的所有关联 Build/topic/index；同事务写服务器事件、来源 hash、E/N 与双指针/availability。 | 撤回先提交则旧候选 stale；发布先提交则撤回仍发现新关联候选并失效，晚清索引无正文。 |
| Policy/Principal 撤销 | 域稳定 Guard X、旧/新域、active binding/ACL/version 或 membership/dependency 的完整正反关系、全部受影响 doc/build/topic。 | 映射迁移漏一个旧域或策略变更后查询沿旧 cache 均拒；新请求锁下读取当前。 |
| TopicMapping 更新 | 旧新映射涉及 doc/Guard/DV，权威 Snapshot 完整 Build 集（80），再锁 85/90 与代次。写成员历史、topic 版本/hash 和完整失效。 | API-04 先建 B2 导致闭包扩大则整事务重开，禁 layer 85 后补 layer 80。 |
| API-04 Snapshot | 完整映射元组的 Guard/doc/DV/关系/审核、相关 Build 方可锁 Topic 根；随后写快照/Entry/Ref，必要时读取 Generation，按根后 current-read 比对。 | 仅 mapping_version 变化也重开；空源 409，无 Build/事件；错绑或 Ref 差集不提交。 |
| API-07 Wiki 发布 | 两输入/全部来源、候选 Build/审核/快照/贡献、Topic 根和候选索引，权威锁下复验 E/N/B、N+1、ready/hash。发布原子切换双指针和可用状态以及 PublicationEvent。 | 任一输入 stale、权限定案变化、旧 E/N/B 或索引未 ready 均无发布。 |
| API-18 Inventory | Guard/doc/DV、完整 Section/Anchor 与新 Inventory。expected_inventory_sequence CAS，新版本组和 v2 bytes/hash 同事务。 | CAS 错误无新行，不推进 current 或源版本。 |
| API-19 Attestation | Guard、两侧 doc/DV、全部相关 Relation 先于 Inventory/Attestation/Scope，后接失效 Build/topic/index。 | 双 CAS 和最新门禁见下表；无效 Scope 两侧同事务，fail closed。 |
| API-20 Scope | 源/目标 Guard+doc+DV、Relation、两侧 current Inventory/Attestation、Scope 及所有依赖 topic/build。锁下 expected scope 序号和 claim 完整性。 | 新版本及双 unresolved 投影同事务，失效前不允许公开；失败两端无变化。 |
| API-21 Scope 审核 | 与 API-20 相同共同父闭包，加当前 Scope 与终态事件唯一键。 | current ID+expected 序号+未审核，晚来 stale/已审，禁止覆盖历史。 |
| 幂等恢复 | 短预约/失败/恢复均 Record→Attempt，业务从相同锁开头核对 ownership。 | 验 RACE-15 和 15-D，旧事务真实回滚并释放 Record 后方可判断恢复。 |
| Outbox 读取与投递 | 业务中只追加并提交；独立投递短事务按 event_key 或 ready 索引领取 lease/fence，释放后调用接收端；后置状态条件更新。 | crash after send 重投由接收端 event_key 去重，旧代次任务应用前验权威；无幂等接收能力的副作用保持禁用。 |

API-19 乱序验收 I1/I2/I3：

| 当前与输入 | 必须结果 |
|---|---|
| current=I1，sequence=3，I2 complete，两个 expected 正确 | INVENTORY_VERSION_STALE，零新 Attestation |
| current=I1，I2 incomplete/rejected，expected 均正确 | 仅该候选 Attestation 头递增，current I1 与来源 hash 不变 |
| current=I1，I3 complete，expected current 错 | CURRENT_INVENTORY_VERSION_CONFLICT，无事件 |
| current=I1，I3 complete，expected attestation 错 | ATTESTATION_VERSION_CONFLICT，无事件 |
| current=I1，I3 complete，均正确且 actor 独立 | 晋升 I3，I1 相关所有当前 Scope（含跨 doc）失效，双方 Manifest/Generation 原子提交 |
| current=I3，对 I3 再审核或 I2 晚到 | CURRENT_INVENTORY_IMMUTABLE 或契约对应的 stale/current conflict，无替代事件 |
| I3 晋升时注入任一投影写错误 | 两边、所有代次和指针保持原事务前版本 |

Record 四态 processing/succeeded/retryable_failure/terminal_failure，Attempt 五态在此基础外另有 abandoned。MySQL 以 CASE 生成列将每条 processing 映射其 record_id，其他映射 NULL 后加 UNIQUE。处理时必须有唯一 current processing。终态 Attempt 有 finished_at 与 outcome_audit_event_id，通过同 Record/Attempt/Audit 的复合键与 kind 校验保证属于自己；给 Audit 用 CASE 条件唯一键，并以同事务终态非空和匹配行验“恰一”。成功同业务提交 Record/Attempt、审计、必要发布与 Outbox；失败先回滚，再独立条件写失败与审计。same key/different hash 409；相同成功请求回放原结果，terminal 不自动重试。租约到期只有获得旧 Record 等旧事务真结束才处理。replay_safe/预算允许时一事务 A1 abandoned + outcome + A2 processing + 指针/计数，否则 A1 与 Record terminal_failure 且指针仍是 A1；迟到失败标记必须 no-op。崩溃重投只确认消息被至少投递，稳定 event_key 和接收方效果去重才保证无重复效果。

## 7. 开放问题、修改范围与分期

| 开放问题 | 核验状态 / 方案 / 验收与依赖 |
|---|---|
| WP02-O01 | NEEDS_OWNER_DECISION。§3 两方案，六业务态、两过渡状态审批、历史重放；审批前投影待定。 |
| WP02-O02 | CONFIRMED。当前权威链与域一致性由 WP-02，WP-04 角色映射。用跨域、历史 ACL、空集合、管理员和正反漏边负测。 |
| WP02-O03 | CONFIRMED。§5.3 写稳再引用、备份一致与孤儿回收；WP-06 选介质；故障测试保持原版本。 |
| WP02-O04 | CONFIRMED。§5.1/5.2 先约束 FK/CHECK/键长和 current-read；WP-06 核实际版本/驱动/事务级别。 |
| WP02-O05 | DEFERRED_WITH_APPROVAL。保留字段和重建约束，WP-05 评估维数、格式、归一化；审批后按矩阵验证。 |
| WP02-O06 | CONFIRMED。先闭合 §6 状态、唯一审计和恢复，WP-03/08 给租约、预算、退避和锁超时数值。 |
| WP02-O07 | DEFERRED_WITH_APPROVAL。保留 56 个职责，WP-07 定批次。Guard/Domain 候选合并需证明稳定 ID、版本历史、唯一、反查、时序、审计、JCS 和跨表完整性等价。 |
| WP02-O08 | CONFIRMED。§5.1 给五指针完整 FK/UK、即时 ALTER 顺序、正反测试与锁影响。真实迁移另授权。 |
| WP02-O09 | NEEDS_OWNER_DECISION。§3/4.3 先保护历史元组再裁定重绑和再加入策略；历史 build 可按原 hash 重放。 |
| WP02-O10 | CONFIRMED。§5.2 先约束 BLOB 输入、完整性和访问，WP-05/06 定容量/备份；验证恢复后 DB/外部对象 hash 一致。 |

建议 P02a 先建 Raw 发布/审核/权限和证据、独立库中的检索与实验记录、必要源 Manifest、幂等/审计、已使用的 Outbox。P02b 在 Wiki 能力开启前完成 TopicMapping、双输入 Snapshot/Ref、候选产物、完整发布/失效及派生索引。任何启用 partial_amends 的批次必须带 Inventory→Scope 和拒绝 unresolved 门禁，不能用延后建表放行。历史专项/API-17、受限评测、生成及额外模型按独立批准启用。无领域实体删除。

将来仅在新授权下新增候选 docs/design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md，并在该稿同步字段表与示例；保留 V0.1、原审查、冻结输入树及现有 OpenSpec、决策、数据集和正式 OA 不变。若采用 C，新增独立版本化澄清/决策记录（文件名由负责人确认）及获批的 T/L/API/验收补丁，保留旧 Blob 和旧 JCS。WP-03～09 在自己工作包形成产物。此次没有实际编辑这些路径。

## 8. 第二阶段执行计划

| 阶段 | 进入条件 | 退出条件 |
|---|---|---|
| 1 负责人裁定 | Draft PR 与独立复审可读取 | O01、历史 Scope 审核 ID、O09 与启用范围有可追溯决定，另授权实际修订 |
| 2 冻结接口增补（需要时） | 决策确认影响 T/L/API | 新补丁和 schema/迁移、旧历史回读有批准，旧 Blob 保留 |
| 3 WP-02 文档修订 | 1 与必要的 2 完成 | 新 V0.2 将 20 项缺陷、10 个开放问题逐项映射；C/D 仍带批准标记 |
| 4 字段与 DDL 同步 | 物理约束列单明确 | 56 行字段字典与 14 示例逐列核对，外键目标/索引和批次顺序均可追溯 |
| 5 Golden Vector 与合成验证 | 字节 schema 和字段绑定确定 | 预期字节/hash、负例、RACE 断言已登记；是否获运行授权分别记录 |
| 6 交叉引用及 Markdown 核验 | 文件内容稳定 | 冻结 SHA、路径、章节、表格和范围完整性通过静态核对 |
| 7 独立复审 | 修订候选 Commit/Blob 已核验 | ChatGPT 以独立报告给出通过、遗留、待批事项和建议，负责人验收 |

## 9. ChatGPT 独立复审验收断言

1. 从 Draft PR 验证 head/base SHA 和唯一新增文件，交付 Blob 与 GitHub 读取的完整字节一致。复核 §1 所列 WP-02、冻结补丁与审批，确认候选与批准分离。
2. P0-01 的 v2 固定根恰 11 项，保留编制者和章/Claim 断言，实际复算两个向量，服务端身份覆盖和两种自审均拒绝。
3. 逐一验证八数组、双输入根、19 来源字段与词法顺序、显式 null/[]、来源实际变动恰推进一次。修改任何派生 Ref 或 Build 工作流不改变输入 Manifest。
4. 对五个当前指针各造错父、错版本和半空，DDL 约束或事务显式检测；保留合法 Scope NULL/正计数失效。跨文档两侧回滚时，不留部分失效。
5. API-01～21 均有物理落点，审核与发布符合 L-008，权限使用服务端当前权威、旧新域 Guard 和完整反查。拒绝未允许的 body、Gold 或 bearer URL。
6. 复查 56 张表和 14 条示例字段、索引、类型与空值一一可定位，键预算和 MySQL 版本说明保留候选。对同微秒审核、I1/I2/I3、Snapshot 错绑、两个 processing、终态无审计均有负断言。
7. 用 WP-08 定序屏障核对 RACE-13～17、RACE-15-D 及本方案表列竞态。事务失败零业务/发布/Outbox，索引晚清仍拒旧正文，重放无重复外部效果。实际运行需授权并留原始结果。
8. 明确 O01/O09 和 Scope 当前 JCS 尚待决定。P02a/P02b 门禁、WP-03～09 责任和未来文件粒度均有退出条件。阶段任务只有负责人另行批准后才开始。
