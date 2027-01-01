# Evidence｜迁移资料包证据索引与缺失资料清单

## 一、GitHub 证据索引（`https://github.com/zoujunh/OA-Knowledge-Lab`）

| 类别 | 分支 / 引用 / PR | 核验 Commit SHA | 用途与说明 |
|---|---|---|---|
| 默认主分支 | `main` | `6e50bbcc2002dd9b3abd046b39093d3cbe6af429` | P00 最终归档；本迁移分支创建起点 |
| M1 最终验收归档 | `docs/p02-l040-m1-final-acceptance` | `1bd1e3b4545a713a1095d4813e9e6e379a7d14be` | `L-040`、`PROJECT_STATUS.md`、`DECISIONS.md`、M2 准备边界 |
| M1 联合测试证据 | `integration/p02a-m1-joint-regression` | `b2b51fca31285edd4c0f8df11f0340068a527c3f` | `experiments/evidence/p02-m1-r2/`（实测源码 `73fd4de`） |
| 04 学术交接 | `handover/04-wiki-rag-academic-20261221` | `33c5badd24b9a64872ef3e9d286dfe2f8a5007fc` | `docs/handover/04_WIKI_RAG_ACADEMIC_HANDOVER.md`（明确 Wiki 未实现） |
| 04 开题 V1.2 QA | `qa/04-v1.2-round3-docx-verification` | `92c93514fee879007fbefcefbb30c00acf8baf00` | `docs/reviews/04_V1.2_ROUND3_WORD_VERIFICATION.md` |
| 历史未合并 PR | PR #13 (`1c2c018b`) / PR #14 (`c032405c`) / PR #15 (`f1b68137`) | 见左 | A-02.2、C-01、A-03.1 独立审查分支（保持 Draft/Open） |
| 迁移前交接历史 | `docs/handover/CHATGPT_03_HANDOVER_2026-12-10_L034.md` | `1bd1e3b` 内归档 | `L-034` 时期 03 交接历史 |

---

## 二、本地已实际读取的核心资料证据

### 2.1 正式 OA 本地工程（`C:\Users\sakura\Desktop\自动化智能办公系统`，只读核验）
- 分支 / HEAD：`main` @ `2dd207bd6763696b3a5d3e76314e2f8b1256f87d`（无远端 `remote` 配置；工作树含未提交文档与 OpenSpec V9.2.1）
- 已读取文件：
  - `AGENTS.md`
  - `docs/decisions.md`（`D-002`～`D-018` 与候选 `C-000`/`C-002`）
  - `docs/project-status.md`
  - `docs/vibe-coding-protocol.md`
  - `docs/WORK_LOG.md`（`WL-001`～`WL-034` 标题与章节结构）
  - `docs/handover/AUTH_BASELINE_ACCEPTANCE_REPORT.md`
  - `docs/handover/04_V1.2_ROUND3_HANDOVER.md`
  - `docs/research/整体研究/CODEX_DEPARTMENT_MANAGEMENT_REVIEW_V9.2.1.md`
  - `openspec/changes/department-management/tasks.md`（抽样核验前 40 行及尾部工作流）

### 2.2 历史 ChatGPT 项目记忆文件（`C:\Users\sakura\Desktop\GPT项目重要记忆文件\OA办公系统\`，只读核验）
- `OA_CHAT_MIGRATION_BASELINE.md`
- `CHAT_HANDOVER_PROTOCOL (1).md`
- `历史聊天索引/CHAT_INDEX.md`
- `交接文件/OA_DESIGN_AND_REQUIREMENTS_HANDOVER.md`
- `交接文件/OA_TECHNICAL_REVIEW_HANDOVER.md`
- `交接文件/OA_ACADEMIC_MATERIALS_HANDOVER.md`

---

## 三、无法访问或未逐字读取的缺失资料清单（诚实登记）

以下资料本轮未能直接读取原始全文，新账号如需针对具体条目作审查结论，请要求用户单独提供：

1. **旧 ChatGPT 账号原始全量聊天导出**：无法访问平台侧全部历史对话轮次，仅通过 `CHAT_INDEX.md` 与交接文档恢复可验证摘要。
2. **正式 OA 远端 GitHub 仓库**：本地 `自动化智能办公系统` 未配置 Git `remote`，未验证是否存在私有远端仓库。
3. **学校正式毕业论文 Word 排版模板、中期检查通知及答辩评分细则**：未在本地可访问交接源中找到原件。
4. **`GRADUATION_TASK_BOOK.docx` 与两份 `OpenSpec 最终负责人审批说明书.docx` 二进制全文**：本轮通过已有交接文档摘录核对，未重新解包提取 DOCX 全部表格。
5. **正式 OA `backend/src`、`frontend/src` 与 `database/schema_base.sql` 逐行源码**：本轮仅核验目录文件计数与报告摘要，未做新一轮源码级独立审查。
6. **Lab `M2` 工作树外暂存的 `A-05.1` 规格草案 8 份文件**：位于本地会话 Artifact 目录，尚未提交至 GitHub（需另获归档授权）。
