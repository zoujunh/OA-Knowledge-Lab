# OA 毕业设计｜ChatGPT 账号迁移资料包（README）

- **整理日期**：2027-01-01（UTC+08:00）
- **整理负责人**：Antigravity Pro（资料整理与 GitHub 执行；仅负责整理与提交，不负责批准或合并）
- **目标仓库**：`https://github.com/zoujunh/OA-Knowledge-Lab`（公开仓库，经 `L-037 D-A04-04` 由负责人主动公开；**正式 OA 工程与数据库严格私有隔离**）
- **迁移分支**：`docs/oa-chatgpt-account-migration`（基线 `main` `6e50bbcc2002dd9b3abd046b39093d3cbe6af429`）
- **定位**：将旧 ChatGPT 账号中的 OA 毕业设计项目知识完整、准确、可追溯地迁移至新 ChatGPT Plus 账号。**本资料包不是重新规划或开发，而是严谨的事实整理与状态快照。**

> **重要隔离声明（请新账号首要牢记）**：
> 1. **正式 OA 毕业设计工程**（本地 `C:\Users\sakura\Desktop\自动化智能办公系统`，`main` HEAD `2dd207bd6763696b3a5d3e76314e2f8b1256f87d` + 未提交规格/文档）与 **OA Knowledge Lab 研究原型**（GitHub `zoujunh/OA-Knowledge-Lab`）是**两个严格分离的项目空间**。
> 2. **Wiki + RAG、64 张研究表、L 系列决策**仅属于 OA Knowledge Lab 研究原型，**不是正式 OA 已批准或已实现的功能**。正式 OA 当前仍遵守 `D-013`（轻量级 LLM Service + 单次结构化 Prompt Chaining）。
> 3. **PersonalMemo 个人备忘录小程序**属于无关课程设计，严禁混入 OA 进度或证据。

---

## 文件索引与推荐阅读顺序

| 序号 | 文件 | 用途 | 推荐阅读顺序 |
|---|---|---|---|
| 1 | `README.md` | 本文件：迁移包定位、边界、索引、基线与阅读顺序 | 第 1 步 |
| 2 | `08_OA_Migration_Master_Instructions.md` | 可直接粘贴给新 ChatGPT Plus 账号的完整接手指令与首轮核验模板 | 第 2 步（启动必读） |
| 3 | `01_OA_Project_Master_Context.md` | 项目背景、毕设目标、业务范围、三项目隔离与用户决策权 | 第 3 步 |
| 4 | `03_OA_Decisions_And_Architecture.md` | 正式 OA `D-002`～`D-018`、`C-002` 候选及架构/数据库；独立附 Lab `L-001`～`L-040` | 第 4 步 |
| 5 | `04_OA_Feature_Status.md` | 11 态严格分层的正式 OA 与 Lab 模块/里程碑真实状态矩阵 | 第 5 步 |
| 6 | `02_OA_Development_Timeline.md` | 双轨（正式 OA + OA Knowledge Lab）完整发展时间线与重要事件 | 第 6 步 |
| 7 | `05_OA_Technical_Details.md` | 前后端、数据库、认证权限、核心业务流程、测试与技术风险 | 第 7 步 |
| 8 | `06_OA_Open_Issues_And_Next_Steps.md` | 历史冲突、未决问题、待负责人裁定清单与推荐执行顺序 | 第 8 步 |
| 9 | `07_OA_ChatGPT_Collaboration_Rules.md` | AI 团队分工、聊天架构演进、授权边界、GitHub 与独立审查规范 | 第 9 步 |
| 10 | `Evidence/README.md` | GitHub commit/分支/PR 索引、本地证据索引与无法访问的缺失资料清单 | 第 10 步 |
| 11 | `MANIFEST.sha256` | 对上述 10 个 `.md` 文件计算的 SHA-256 校验清单（不含自身） | 完整性核验 |

---

## 核心基线速查

| 对象 | 仓库 / 路径 | 基线 / 最新核验 SHA | 状态 |
|---|---|---|---|
| 正式 OA 工程 | 本地 `自动化智能办公系统` | `2dd207bd6763696b3a5d3e76314e2f8b1256f87d`（另含未提交文档与 OpenSpec V9.2.1） | Task 0 已验收；Task 1 V9.2.1 规格阶段 PASS，未授权开发 |
| Lab 主分支 | `zoujunh/OA-Knowledge-Lab` `main` | `6e50bbcc2002dd9b3abd046b39093d3cbe6af429` | P00 归档基线（本迁移分支起点） |
| Lab M1 最终验收 | `docs/p02-l040-m1-final-acceptance` | `1bd1e3b4545a713a1095d4813e9e6e379a7d14be` | `M1 = OWNER ACCEPTED`；A-05.1/B-01 准备已授权，实施未授权 |
| Lab M1 联合证据 | `integration/p02a-m1-joint-regression` | `b2b51fca31285edd4c0f8df11f0340068a527c3f` | 实测源码 `73fd4de`；11/11 联合实库 PASS |
| Lab 04 学术交接 | `handover/04-wiki-rag-academic-20261221` | `33c5badd24b9a64872ef3e9d286dfe2f8a5007fc` | Wiki+RAG 学术交接说明 |
| Lab 04 开题 V1.2 QA | `qa/04-v1.2-round3-docx-verification` | `92c93514fee879007fbefcefbb30c00acf8baf00` | 第三轮 DOCX 实机交付证据核验报告 |
