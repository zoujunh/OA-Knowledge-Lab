# 11｜Antigravity 第三轮定向修订报告（R3）

- **执行方**：Antigravity Pro（文档修订与 GitHub 交付，不负责批准或合并）
- **依据审计报告**：Codex 第二轮独立审计报告 `10_Codex_R2_Independent_Audit.md`（Commit `adf54e8fee04e11eaa8c23928093822575c5ad92`，PR #17）
- **固定父提交 SHA**：`c65919aa91edcaeed8b697ca64ab0e5943523eab`（`docs/oa-chatgpt-account-migration`）
- **本轮交付分支**：`docs/oa-chatgpt-account-migration-r3`（新修订提交 SHA 见推送后交付回执与远端 HEAD，避免循环自引用哈希）
- **状态声明**：本轮仅完成第二轮审计指出的 `P1-01`、`P1-03`、`R2-03`、`R2-04`、`R2-06`、`R2-07` 定向文档修订，**不宣称第二轮审计已通过，亦不宣称迁移资料包已完成最终验收**。

---

## 1. 修改文件清单

| 文件路径（相对 `docs/handover/chatgpt-account-migration/`） | 变更类型 | 对应修订项 |
|---|---|---|
| `05_OA_Technical_Details.md` | 修改 | `P1-01` |
| `03_OA_Decisions_And_Architecture.md` | 修改 | `P1-03` |
| `02_OA_Development_Timeline.md` | 修改 | `R2-03`, `R2-06` |
| `06_OA_Open_Issues_And_Next_Steps.md` | 修改 | `R2-04` |
| `Evidence/README.md` | 修改 | `R2-03`, `R2-07` |
| `11_Antigravity_R3_Revision_Report.md` | 新增 | 本报告 |
| `MANIFEST.sha256` | 更新 | 全量 11 份 `.md` SHA-256 复算 |

---

## 2. `P1-01` 与 `P1-03` 修订前后差异

### 2.1 `P1-01`（`05_OA_Technical_Details.md` §1.1）
- **修订前**：10 项前端依赖的“历史运行环境”列均写作 `同锁文件`。
- **修订后**：全部更正为 `历史实际安装版本未验证；当前锁文件解析版本仅代表固定配置中的解析结果，不代表历史运行环境已经安装了这些精确版本`，并在表下明确：历史验收报告仅记载 `Node 24.15.0 / npm 11.12.1` 及构建通过，未见 `npm install`/`npm ci`/`npm ls` 逐包安装清单。

### 2.2 `P1-03`（`03_OA_Decisions_And_Architecture.md` §1.1.1）
- **修订前**：未列出 `D-017` Q3.1/Q3.2 部门名称归一化与同级唯一性细则；将“主管只读本部门及下级”归入 `D-017`；未显式写明禁止虚构部门负责人及历史公告使用最后保存名称。
- **修订后**：
  1. 严格区分 `D-017` 原文（仅 `ROLE_ADMIN` 写、多角色读并集、HR 全公司基本信息、员工本人部门最小字段、受限树禁暴露范围外祖先或 ID）与 **V9.2.1 规格来源（`spec.md:130–131,189–195`，待终审规格，非 `D-017` 原文）** 的主管本部门及下级只读范围；
  2. 补齐 `D-017` Q3.1/Q3.2：同父级名称忽略大小写、比较前去首尾空格、同父级唯一、不同父级可同名、顶级部门共享命名空间、Java 与 MySQL 比较一致、软删后可同级复用名称并生成全新自增 ID；
  3. 明确禁止通过首个 `ROLE_MANAGER` 主管账号推断或虚构部门负责人，明确历史公告使用部门最后保存名称且不保存发布时快照（`D-018`）。

---

## 3. `R2-03`、`R2-04`、`R2-06`、`R2-07` 修订情况与原始证据来源

| 编号 | 修订情况 | 原始证据来源 |
|---|---|---|
| **R2-03** | 在 `02_OA_Development_Timeline.md` 与 `Evidence/README.md` 补列 `2026-12-22` 学术独立复审（`1168bb1fa99c2a1301319b885da5afd52fc81f0a`），明确 QA 报告与证据链审查通过**不代表负责人最终验收通过**，封面日期核对（`2026年11月27日`）、负责人逐页目视检查与最终验收仍待完成 | `1168bb1fa99c2a1301319b885da5afd52fc81f0a:docs/reviews/04_V1.2_ROUND3_QA_REPORT_REVIEW.md` |
| **R2-04** | 在 `06_OA_Open_Issues_And_Next_Steps.md` 修正 `CF-04`，明确只有在接口授权、参数校验、过滤与访问控制检查通过后，才允许在正文不可读时独立返回有权元数据，不得将候选 `200` 描述为无条件保证；区分已采用版本、待批准细节与未完成验收 | `1bd1e3b4545a713a1095d4813e9e6e379a7d14be:docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md` (`f42f5145...`) |
| **R2-06** | 在 `02_OA_Development_Timeline.md` 拆分开 `L-037`（2026-12-11，`A-04` `OWNER ACCEPTED`）、`L-038`（2026-12-12，`A-03.1 = PARTIAL` 实施放行，`LIVE` 未执行）与 `L-039`（2026-12-12，`A-03.1 = OWNER ACCEPTED` 带残余条件） | `1bd1e3b4545a713a1095d4813e9e6e379a7d14be:docs/DECISIONS.md` |
| **R2-07** | 在 `Evidence/README.md` 严格拆分 **A. 固定 Git 提交证据（`2dd207bd`）**、**B. 正式 OA 本地工作树核验证据（逐项附 SHA-256，不冒充固定提交）**、**C. 待核实与受限历史资料** | 正式 OA `2dd207bd` + 本地只读工作树 SHA-256 实测 |

---

## 4. Manifest、隐私扫描与未解决事项

- **Manifest 规则**：`MANIFEST.sha256` 对除自身外的全部 11 份 `.md` 文件按 Git Blob 精确 LF 字节计算 SHA-256 并逐项验证一致。
- **隐私扫描**：对本分支当前快照全部文件扫描本机绝对路径、实名组合与常见凭据格式（命中数为 `0`）。
- **未解决事项（本轮按要求未擅自处理）**：
  1. `P1-07` 旧提交 `2ff5965f` 公开历史隐私处置（待项目负责人裁定）；
  2. 原始负责人批准聊天记录、历史前端逐包实际安装版本、M2 8 份草案实物与 `D-M2-01B` 独立出处、开题报告 V1.2 封面日期与负责人最终签收（均保持待核实）；
  3. Codex 第二轮审计保留的其他未验证事项与负责人决策项（见 `06_OA_Open_Issues_And_Next_Steps.md`）。

---

## 5. Draft PR 链接

- 本分支比较与 Draft PR 创建入口：`https://github.com/zoujunh/OA-Knowledge-Lab/compare/main...docs/oa-chatgpt-account-migration-r3?expand=1`（具体已建 PR URL 或浏览器登录门禁状态见本轮最终交付回执）。
