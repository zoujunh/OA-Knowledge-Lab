# 03｜OA 正式决策、技术架构、数据库与 API 契约

## 一、正式 OA 决策清单（唯一权威源：`docs/decisions.md`）

### 1.1 已确认正式决策（必须严格遵守）

| 编号 | 核心内容 | 效力与约束 | 日期 |
|---|---|---|---|
| `D-002` | Agent 可创建本地 Git 提交，**不得自行推送或合并** | 正式有效 | 2026-10-26 |
| `D-003` | 主要开发环境为 Windows 原生 | 正式有效 | 2026-10-26 |
| `D-004` | 前端技术栈：Vue 3 + TypeScript + Vite + Element Plus + Pinia + Axios | 正式有效 | 2026-11-07 |
| `D-005` | 后端技术栈：Java 17 + Spring Boot 3.x + MyBatis-Plus + MySQL 8.0 | 正式有效 | 2026-11-07 |
| `D-006` | 开发工具：IDEA 2025.2.2；目录：`backend/`, `frontend/`, `database/` | 正式有效 | 2026-11-07 |
| `D-007` | 双轨部署：Windows 原生开发/答辩，交付与论文准备 Docker Compose | 正式有效 | 2026-11-07 |
| `D-008` | Spring Security + JWT，标准 RBAC，4 类演示账号（`admin`/`manager`/`hr`/`zhangsan`） | 正式有效 | 2026-11-07 |
| **`D-009`** | **请假审批核心规则**：假别（事假/病假/年假/居家办公）；`≤3` 天主管终审，`>3` 天追加人事复核；主状态严格五态 **`DRAFT / PENDING / APPROVED / REJECTED / WITHDRAWN`**；驳回直接终结须新建 | **强制保护，严禁增加第六主状态** | 2026-11-07 |
| `D-010` | 考勤规则：工作日 09:00 上班 / 17:30 下班，自动判定迟到/早退/缺勤；补卡通过后重算 | 正式有效 | 2026-11-07 |
| `D-011` | 三步走战略：基础阶段 → 自动化阶段 → AI 功能阶段 | 正式有效 | 2026-11-07 |
| `D-012` | 三大业务支柱：流程审批、办公协同、系统管理 + 上盖轻量大模型智能服务层 | 正式有效 | 2026-11-08 |
| `D-013` | AI 功能边界：公文摘要/行动项 + 请假事由润色；**轻量 LLM Service + 单次结构化 Prompt Chaining**；**正式 OA 坚决剔除重型 RAG 向量库与自主审批 Agent** | 正式有效（变更须负责人单独裁定） | 2026-11-08 |
| `D-014` | 禁用“阿里巴巴 Java 开发手册”等大厂术语；补全可行性与需求分析；交付清单移除部署操作手册 | 正式有效 | 2026-11-08 |
| `D-015` | 任务书参考文献替换升级为正式中英文期刊论文 | 正式有效 | 2026-11-09 |
| **`D-016`** | **OA 整体设计基线 V2.0 正式批准**：作为后续需求规格化、OpenSpec 与模块设计基线；文中标记为待批准/建议/待规格化/未验证的项目**不自动转正** | 正式有效，不等于开发授权 | 2026-11-26 |
| **`D-017`** | **Task 1 部门管理 17 项业务选择**（含 `dept_code` 增量迁移、不建 `leader_user_id`、HR/员工只读范围、多角色读并集写独立、同名归一化、多顶级部门与禁删、已发布定向公告阻断删除、温和停用、10 级深度、6 接口） | 仅适用于 `department-management` 业务规则，**非开发授权** | 2026-11-27 |
| **`D-018`** | **Task 1 部门管理补充 8 条原子规则**（手填编码 `^[A-Za-z0-9_-]{2,32}$` 大写且不可改、逻辑删后可复用新 ID、未删人岗含停用阻断删除、拒绝陈旧表单、树筛选保留祖先、历史公告展最后保存名、超深仅允严格向浅修复） | 仅适用于 `department-management` 业务规则，**非开发授权** | 2026-11-27 |

### 1.2 候选方案（严禁视为已批准）

| 编号 | 候选项 | 状态 | 边界 |
|---|---|---|---|
| `C-000` | 单 Agent 全程 / 多 Agent 按任务轮换协作模式 | **候选** | 按具体任务选择 |
| **`C-002`** | Task 1 部门写并发协调架构（方案 A：`sys_dept_write_guard` 极简辅助表 + `JdbcTransactionManager` 禁 `NESTED` + 首选 **A1** / 兜底 **A3**） | **候选，未正式批准** | **不代表已批准 DDL、数据库权限、迁移或 Task 1 开发** |

---

## 二、正式 OA 架构、数据库与 API 契约

- **架构形态**：前后端分离模块化单体，后端严格遵循 `Controller → Service → Mapper → Entity / DTO / VO`；严禁未经批准引入微服务、Redis、MQ、Flowable/Activiti 或独立 Python 微服务。
- **九张现存物理基础表（`database/schema_base.sql`）**：
  1. `sys_dept`  2. `sys_position`  3. `sys_user`  4. `sys_role`  5. `sys_user_role`
  6. `oa_notice`  7. `oa_notice_read`  8. `oa_attendance_record`  9. `oa_attendance_patch`
  - **关键口径**：V2.0 记载当前 9 表无物理外键；任务书要求的“9 张核心业务与权限表”不等于最终物理表总数（技术辅助表如候选 `sys_dept_write_guard` 须单独分类说明，不得混计）。
- **API 契约基线**：
  - 统一响应体 `Result<T>`（`code`, `message`, `data`）。
  - Task 0 已实现：`POST /api/auth/login`、`GET /api/auth/me`、`POST /api/auth/logout`、`GET /api/health`。
  - Task 1 规划 6 接口（未开发）：`GET /api/system/dept/tree`、`GET /api/system/dept/{id}`、`POST /api/system/dept`、`PUT /api/system/dept/{id}`、`PUT /api/system/dept/{id}/status`、`DELETE /api/system/dept/{id}`（暂缓 `/options`）。

---

## 三、OA Knowledge Lab 决策与架构（独立研究空间，仅作参考隔离）

- **决策系列**：`L-001`～`L-040`（独立记录于 `OA-Knowledge-Lab` 的 `docs/DECISIONS.md`，与正式 OA `D-` 系列完全独立）。
  - `L-001`～`L-004`：P00 协作协议与统一归档。
  - `L-025`～`L-032`：P02 实施边界、`A-02.1`（MySQL 8.4 连接与迁移）、`A-02.2`（共享事务与 Inbox）、`C-01`（Vue 前端壳）。
  - `L-033`～`L-039`：`A-04`（JCS/SHA-256 与 `L-036` Spring Boot `3.2.5` 发布安全门禁 `CLOSED`）、`A-03.1`（三层权限门禁与 `L-038 Option C` 双池 Guard）。
  - `L-040`（`1bd1e3b`）：**M1 系统基础设施联合验收通过**，授权 `A-05.1`/`B-01` 进入准备阶段（`IMPLEMENTATION NOT AUTHORIZED`）。
- **研究表结构**：`DB-00`～`DB-06` + `FK-01`～`FK-03` 共 **64 张研究表**（56 领域表 + 8 辅助表），仅限隔离研究库 `MySQL84Lab`（8.4.13，端口 3307）。
- **研究边界**：Wiki + RAG、64 表模型及 `API-01`～`API-21` **严禁**混写为正式 OA 功能。
