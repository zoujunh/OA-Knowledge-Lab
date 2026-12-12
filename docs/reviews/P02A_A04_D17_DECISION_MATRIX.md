# P02a / A-04｜D-17 专项收口验收矩阵与集中裁定清单

`[Antigravity Pro / 专项研究与决策矩阵] [P02a / A-04 / D-17] [365bdd1af4e782b2f4a35db38426cda98d59a027]`

- **日期**：2026-12-10
- **研究基线 SHA**：`365bdd1af4e782b2f4a35db38426cda98d59a027`（复验源码 `a9f5d35400b58437cf750461536bbf744c4f456d`）
- **关联主报告**：`docs/design/P02A_A04_D17_CLOSURE_RESEARCH.md`
- **边界声明**：本矩阵仅记录研究退出状态与待裁定事项；**不关闭 D-17，不关闭 P02-D07，不登记 A-04 正式验收，不批准依赖升级。**

---

## 1. D-17 专项研究验收矩阵

| 编号 / 项目 | 研究退出要求 | 研究阶段状态 | 关键证据与剩余动作 |
|---|---|---|---|
| **D17-R01** | Maven Wrapper 与构建固定方案 | **PASS（研究方案完备）/ PENDING OWNER DECISION（实施或豁免）** | 确认当前无 Wrapper 且无正式豁免；提出 `only-script` Maven Wrapper 3.3.2（零 JAR、Maven 3.9.9 + SHA-256、兼容 `l033-a04-acceptance.ps1` 与 Enforcer）最小方案。见 `maven-wrapper-candidate-spec.json`。 |
| **D17-R02** | 4 项许可证完整证据或真实阻塞 | **PASS（2 项一级 JAR 证据 + 2 项二级上游证据，均未打包且未执行）** | 全部 4 项均仅属 `maven-site-plugin:3.12.1`（`mvn clean verify` 不执行、不进 JAR）：`commons-beanutils:1.7.0`（Apache-2.0）与 `oro:2.0.8`（Apache-1.1）已由本地 JAR 内嵌 LICENSE 实证；`plexus-i18n:1.0-beta-10`（Apache-2.0）与 `dom4j:1.1`（MetaStuff BSD-style）已登记上游证据与目标源码包本地 `NOT VERIFIED` 边界。见 `license-gap-4-artifacts.json`。 |
| **D17-R03** | 运行与构建公告完整适用性矩阵 | **PASS（86/86 运行 + 37/37 构建全覆盖）/ PENDING OWNER DECISION（风险接受）** | 运行侧 86 条去重公告：`54 NOT APPLICABLE`、`23 MITIGATED WITH CONDITIONS`、`2 REQUIRES REMEDIATION`（`CVE-2026-24880`、`CVE-2025-55754`）、`7 UNKNOWN`（Tomcat 2026 通用摘要）。构建/测试侧 37 项：`8 ACTIVE_BUILD_AND_REPACKAGE_PATH`、`13 ACTIVE_BUILD_PLUGIN_PATH`、`3 TEST_EXECUTION_PATH`、`13 PLUGIN_TREE_ONLY_UNUSED_IN_VERIFY`。见两份矩阵 JSON。 |
| **D17-R04** | Spring Boot 维护路线及影响对比 | **PASS（生命周期实查 + A/B/C 对比完成）/ PENDING OWNER DECISION** | 实查官方 OSS 周期：3.2（2024-12-31 EOL）、3.4（2025-12-31 EOL）、3.5（2026-06-30 EOL）、4.0（2026-12-31 EOL）、4.1（2027-07-31 活跃）。推荐 A-04/M1 采用方案 A（严格隔离回环 + 硬性发布阻断门禁），M2 上传/外部暴露/发布前另行授权升级至方案 C（4.1.x）或过渡方案 B。见 `spring-boot-lifecycle-and-roadmap.json`。 |
| **JCS 实现** | 内部实现调整最小技术记录 | **PASS（记录完备）/ PENDING OWNER DECISION（确认存档）** | 记录 `StrictJsonPrevalidator` 由 Jackson streaming 改为内部有界顺序 `Scanner` 以满足 WP-05 §7.4 严格首错顺序；16 类别、L-033 预算、零新增 JCS 第三方依赖及 161/141/41,058 证据不变；不改 WP-05 原件。见 `jcs-internal-implementation-note.json`。 |
| **既有基线** | 不破坏历史验收与受保护对象 | **PASS** | 零修改 `main`、PR #13/#14/#15、`research/p02a-a031-remaining-contract-db`（L-035 `dabf6ad`）、Codex 工作树、生产源码、`pom.xml`、冻结契约、迁移与数据库。 |
| **决策清单** | 最少必要集中审批 | **PASS（4 项最小裁定）** | 归纳为 `D-D17-01～D-D17-04`，严格区分实施/证据/风险接受/技术记录/发布门禁。 |
| **GitHub** | 完整固定 SHA 交付 | **待推送后核验（Step 7）** | 推送至 `research/p02a-a04-d17-closure` 并通过 `git ls-remote` 核验本地与远端 SHA 一致。 |

---

## 2. 最少必要负责人集中裁定清单（`D-D17-01～D-D17-04`）

| 裁定编号 | 类别 | 事项 | 推荐决定 | 备选 / 约束 |
|---|---|---|---|---|
| **`D-D17-01`** | 已有/最小授权内直接整改 | **Maven Wrapper 收口** | 授权 Codex 在 PR #15 上签入 `backend/mvnw`、`backend/mvnw.cmd`、`backend/.mvn/wrapper/maven-wrapper.properties`（Wrapper 3.3.2 `only-script`、零 JAR、Maven 3.9.9 + 实测核验 SHA-256），补齐 WP-06 `ENV-05` 正负校验日志。 | 备选：负责人正式登记 Lab 阶段书面例外（暂用 SHA-512 校验的独立 Maven 3.9.9 + Enforcer `[3.9.9]`），直至 M1/发布前补齐。 |
| **`D-D17-02`** | 纯证据补齐 | **4 项许可证缺口关闭** | 接受 Phase C 核验结论：`commons-beanutils:1.7.0`（Apache-2.0）与 `oro:2.0.8`（Apache-1.1）已有 JAR 内嵌 LICENSE 实证；`plexus-i18n:1.0-beta-10`（Apache-2.0）与 `dom4j:1.1`（MetaStuff BSD-style）均属 `maven-site-plugin:3.12.1` 独有未执行、未打包依赖，无再分发义务。 | 若对 `plexus-i18n`/`dom4j` 要求进一步源码包实证，可单独授权离线校验上游源码归档，不阻断运行制品合规性。 |
| **`D-D17-03`** | 正式风险接受 + 后续发布门禁 | **Spring Boot 3.2.5 EOL 与 86/37 公告处置** | 批准**方案 A**：在单机回环 `127.0.0.1` 隔离 Lab 开发阶段正式接受 `3.2.5` 残余风险（含 Tomcat `CVE-2026-24880`、`CVE-2025-55754` 及 7 条 `UNKNOWN`），附加硬门禁：**禁止**非回环暴露、**禁止**在 3.2.5 上启用文档上传 multipart API/静态资源/多态 JSON、**禁止**用于正式 OA 或对外发布；在 M2 上传 API 或发布前须另行授权执行**方案 C（Boot 4.1.x）**或过渡**方案 B**。 | 不得未经独立授权擅自升级依赖或破坏已验收 A-02.2。 |
| **`D-D17-04`** | 技术记录确认 | **JCS 内部扫描器技术附注** | 确认 `StrictJsonPrevalidator` 内部由 Jackson streaming 调整为有界顺序扫描器符合 WP-05 §7.4 规范语义与 L-033 D01/D02，作为技术记录归档，不修改 WP-05 V0.2 冻结原件。 | 无须修改已通过阶段技术复审的 JCS 核心代码。 |

---

## 3. D-17 与 P02-D07 最终签收退出条件

1. ChatGPT（03）完成对本轮研究报告、决策矩阵及全部 8 份结构化证据 JSON 的独立审查并给出通过意见。
2. 项目负责人对 `D-D17-01～D-D17-04` 作出正式书面裁定并归档至 `docs/DECISIONS.md`。
3. 若 `D-D17-01` 采用推荐的 Wrapper 签入方案，Codex 在 PR #15 完成 3 份纯文本 Wrapper 文件签入及 `ENV-05` 正负实测证据归档，并经 ChatGPT（03）复核。
4. 结合 R01～R04 已通过阶段复审的结论，由项目负责人正式签署 **D-17 关闭**、**P02-D07 关闭** 与 **A-04 正式验收**（本轮研究不提前关闭上述任何一项）。
