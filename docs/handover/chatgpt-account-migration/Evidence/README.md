# Evidence｜迁移资料包证据索引与缺失资料清单

## 一、GitHub 证据索引（`https://github.com/zoujunh/OA-Knowledge-Lab`）

| 类别 | 分支 / 引用 / PR | 核验 Commit SHA | 用途与说明 |
|---|---|---|---|
| 默认主分支 | `main` | `6e50bbcc2002dd9b3abd046b39093d3cbe6af429` | P00 最终归档；本迁移分支创建起点 |
| M1 最终验收归档 | `docs/p02-l040-m1-final-acceptance` | `1bd1e3b4545a713a1095d4813e9e6e379a7d14be` | `L-040`、`PROJECT_STATUS.md`、`DECISIONS.md`、M2 准备边界 |
| M1 联合测试证据 | `integration/p02a-m1-joint-regression` | `b2b51fca31285edd4c0f8df11f0340068a527c3f` | `experiments/evidence/p02-m1-r2/`（实测源码 `73fd4de`） |
| 04 学术交接 | `handover/04-wiki-rag-academic-20261221` | `33c5badd24b9a64872ef3e9d286dfe2f8a5007fc` | `docs/handover/04_WIKI_RAG_ACADEMIC_HANDOVER.md`（明确 Wiki 未实现） |
| 04 开题 V1.2 QA | `qa/04-v1.2-round3-docx-verification` | `92c93514fee879007fbefcefbb30c00acf8baf00` | `docs/reviews/04_V1.2_ROUND3_WORD_VERIFICATION.md` |
| 04 学术独立复审 | `review/04-v1.2-round3-qa-review` | `1168bb1fa99c2a1301319b885da5afd52fc81f0a` | `docs/reviews/04_V1.2_ROUND3_QA_REPORT_REVIEW.md`（2026-12-22；终验待完成） |
| 历史未合并 PR | PR #13 (`1c2c018b`) / PR #14 (`c032405c`) / PR #15 (`f1b68137`) | 见左 | A-02.2、C-01、A-03.1 独立审查分支（保持 Draft/Open） |
| 迁移前交接历史 | `docs/handover/CHATGPT_03_HANDOVER_2026-12-10_L034.md` | `1bd1e3b` 内归档 | `L-034` 时期 03 交接历史 |

---

## 二、本地已实际读取的核心资料证据

### 2.1 A. 正式 OA 固定 Git 提交证据（`main` @ `2dd207bd6763696b3a5d3e76314e2f8b1256f87d`）
- `AGENTS.md`
- `docs/decisions.md`（**仅含 `D-002`～`D-015`**；不含 `D-016`～`D-018` 或 `C-002`）
- `docs/handover/AUTH_BASELINE_ACCEPTANCE_REPORT.md`
- `backend/pom.xml`、`frontend/package.json`、`frontend/package-lock.json`、`database/schema_base.sql`
- `docs/official/GRADUATION_TASK_BOOK.docx`（通过既有交接摘录核对，未逐表解包全部二进制字段）

### 2.2 B. 正式 OA 本地工作树核验证据（未提交工作树，**严禁冒充固定 Git 提交内容**）
以下增量均来自正式 OA 本地未提交工作树（2027-01-01 只读核验 SHA-256）：
- `D-016` / `D-017` / `D-018` / `C-002`：`docs/decisions.md`（工作树 SHA-256：`052058140fb367aaf8cafea8223950f70eb3ea084947269ea5cfc529dacd7dc`）
- `V9.2.1` 任务清单：`openspec/changes/department-management/tasks.md`（工作树 SHA-256：`03c31315c430c18e48058d07f179ba04641d711c1ccabd821bf4f1696e3e6702`）
- `V9.2.1` 复核报告：`docs/research/整体研究/CODEX_DEPARTMENT_MANAGEMENT_REVIEW_V9.2.1.md`（工作树 SHA-256：`c4a05af2a6cddb61d6387fb43c4e8e0c8336da9e5ca5a1d97c5ba86af7b7f8ed`）
- 项目状态：`docs/project-status.md`（工作树 SHA-256：`4cddb58a8a4a1c5fae5cfa98993ce7ce1fe6988cd34e33cc5d7f882730fffb48`）
- `WL-011` 与工作日志：`docs/WORK_LOG.md`（工作树 SHA-256：`318eb61b5ad5f6930bd676ad30771848408258c87ebb278593b5fdc2df2d7cad`）
- 前端退出修复：`frontend/src/stores/user.ts`（`5bc98295bf3759e87df7320f5049ab14fd13623310144d526aca7dc896d2881d`）、`frontend/src/views/layout/index.vue`（`36df85971ead2eaa20b14dfe06a2e447f20c2972e466deca3b7c97ef860dee0e`）

### 2.3 C. 待核实与受限历史资料
- **缺乏可复算提交或原始批准记录（待核实）**：原始负责人批准聊天记录、历史前端实际安装逐包版本、Lab M2 8 份草案实物与 `D-M2-01B` 独立出处、开题报告 V1.2 负责人最终签收。
- **历史 ChatGPT 项目记忆交接资料（项目负责人本地受限资料，只读核验）**：`OA_CHAT_MIGRATION_BASELINE.md`、`CHAT_HANDOVER_PROTOCOL (1).md`、`CHAT_INDEX.md`、`OA_DESIGN_AND_REQUIREMENTS_HANDOVER.md`、`OA_TECHNICAL_REVIEW_HANDOVER.md`、`OA_ACADEMIC_MATERIALS_HANDOVER.md`。

---

## 三、无法访问或未逐字读取的缺失资料清单（诚实登记）

以下资料本轮未能直接读取原始全文，新账号如需针对具体条目作审查结论，请要求用户单独提供：

1. **旧 ChatGPT 账号原始全量聊天导出**：无法访问平台侧全部历史对话轮次，仅通过 `CHAT_INDEX.md` 与交接文档恢复可验证摘要。
2. **正式 OA 远端 GitHub 仓库**：正式 OA 本地私有隔离仓库未配置 Git `remote`，未验证是否存在私有远端仓库。
3. **学校正式毕业论文 Word 排版模板、中期检查通知及答辩评分细则**：未在本地可访问交接源中找到原件。
4. **`GRADUATION_TASK_BOOK.docx` 与两份 `OpenSpec 最终负责人审批说明书.docx` 二进制全文**：本轮通过已有交接文档摘录核对，未重新解包提取 DOCX 全部表格。
5. **正式 OA `backend/src`、`frontend/src` 与 `database/schema_base.sql` 逐行源码**：本轮仅核验目录文件计数与报告摘要，未做新一轮源码级独立审查。
6. **Lab `M2` 工作树外暂存的 `A-05.1` 规格草案 8 份文件**：位于本地会话 Artifact 目录，尚未提交至 GitHub（需另获归档授权）。
