# 05｜OA 技术细节、核心流程、测试与技术风险

## 一、正式 OA 技术栈与工程结构

| 层级 | 正式锁定目标 / 基线版本 | 备注 |
|---|---|---|
| **后端语言与框架** | Java 17 LTS、Spring Boot `3.2.5`、MyBatis-Plus `3.5.7`、MyBatis `3.5.16`、MyBatis-Spring `3.0.3`、Spring Framework `6.1.6` | 模块化单体，Maven 3.9.9（IDEA 2025.2.2 内置） |
| **安全与认证** | Spring Security 6、JJWT `0.12.5`、BCrypt、JWT 无状态认证 | 密钥外置环境变量/忽略配置；启动强校验长度 |
| **前端技术栈** | Vue `3.4.21`、TypeScript `5.2.2`、Vite `5.2.0`、Element Plus `2.7.0`、Pinia、Axios | 历史 `PROJECT_OVERVIEW` 与锁文件存在小版本差异，以实际 `package.json` 为准 |
| **数据库** | 目标 **MySQL 8.0**（隔离兼容补测 `8.0.46`）；本机开发实测 `8.1.0`（端口 3306，`oa_system`） | Lab 研究库独立使用 `MySQL84Lab 8.4.13`（端口 3307） |
| **工程规模（本地）** | `backend/src` 共 21 个文件，`frontend/src` 共 11 个文件，`database/` 含 `schema_base.sql` (16.8 KB) 与 `init_data.sql` (5.4 KB) | 禁止提交真实密码、JWT 密钥或 API Key |

---

## 二、认证与权限（Task 0 已验收保护基线）

- **4 类演示账号**：`admin` (`ROLE_ADMIN`)、`manager` (`ROLE_MANAGER`)、`hr` (`ROLE_HR`)、`zhangsan` (`ROLE_EMPLOYEE`)。
- **关键行为**：
  - `POST /api/auth/login`：空凭据 HTTP 400；错误密码/停用/逻辑删除 HTTP 200 + 业务码 400；成功签发 JWT 并更新 `last_login_time`。
  - `GET /api/auth/me`：Bearer 验签后实时查库恢复账号/角色并校验账号 ID，停用/删除或失效 Token 统一 HTTP 401。
  - `POST /api/auth/logout`：HTTP 200，前端清理会话（尚未增加服务端 JWT 黑名单/吊销机制）。
  - `GET /api/health`：HTTP 200 / `UP`。
- **必须保护**：Task 1 及后续任何开发必须完整回归 Task 0 上述行为，严禁为写入守卫破坏登录更新 `last_login_time` 的最小通道。

---

## 三、核心业务流程与设计要点

1. **请假自动化审批（`D-009`）**：
   - 假别：事假 / 病假 / 年假 / 居家办公。
   - 条件路由：`≤3` 天主管终审；`>3` 天主管初审后追加人事复核。
   - 严格五态：`DRAFT`、`PENDING`、`APPROVED`、`REJECTED`、`WITHDRAWN`（**驳回直接终结，须新建申请；不得新增第六主状态**）。
2. **Task 1 部门管理 V9.2.1 架构设计（规格阶段 PASS，未开发）**：
   - `C-002`（候选）：引入极简双列技术辅助表 `sys_dept_write_guard`（`id=1`, `guard_key='dept_tree_write'`），首选权限方案 **A1**（表级 `SELECT, UPDATE`，零触发器/零外键），备选 **A3**（受限 `DEFINER` 存储过程）。
   - `W92-01`：在 `MybatisPlusConfig` 显式装配唯一 `@Bean SqlSessionFactory`（基于 `SimpleOnlyMybatisConfiguration`），令默认 `@ConditionalOnMissingBean` 工厂退让，确保 `ConfigurationCustomizer` / `SqlSessionFactoryBeanCustomizer` 单次有序执行。
   - `W92-02`：严格只允许 `ExecutorType.SIMPLE`，拆出路径 A/B/C 共 6 个 `BATCH`/`REUSE` 独立拒绝用例。
   - 部署期采用 MySQL 命名锁 `oa_system:dept_migration` 互斥保护 CP-1～CP-4 增量迁移。

---

## 四、自动化测试与实测基线汇总

| 归属 | 测试范围 | 执行环境 | 实际结果 | 证据状态 |
|---|---|---|---|---|
| 正式 OA Task 0 | `LoginTest` (16 项) + `OaApplicationTests` (1 项) | Windows 11, JDK 17.0.12, Maven 3.9.9, MySQL 8.1.0 | **17/17 PASS**（0 失败/0 错误/0 跳过）；负责人 Chrome 实机验收通过 | 历史已验收证据 (`WL-011`) |
| 正式 OA Task 1 | V9.2.1 OpenSpec 阶段一校验 | OpenSpec CLI `2.1.1` | `strict` 通过（9 组 Requirement / 204 条 Scenario）；**阶段二编译/MySQL/并发未运行** | 规格 PASS，非代码测试 |
| Lab M1 (`L-040`) | 联合实库 `M1-01～M1-11` + Maven 离线 `clean verify` | `MySQL84Lab 8.4.13` (`127.0.0.1:3307`) | **11/11** 实库 PASS；Maven **171** 通过 / **32** 跳过；JCS `141/141`；ACL `24/24` | `OWNER ACCEPTED` (`73fd4de`/`b2b51fc`) |

---

## 五、关键技术风险

1. **正式 OA Task 1 `C-002` 与审计风险**：`sys_dept_write_guard` 仍为候选未批；best-effort 结构化占位日志在进程崩溃时存在丢失窗口，需负责人确认是否足以满足任务书“全局操作日志审计”。
2. **正式 OA 九张核心表口径**：现存 9 表无物理外键；请假/权限/审计等后续建表后，论文需清晰区分“核心业务与权限表”与“技术辅助表”。
3. **Lab `L-036` 安全升级门禁**：Spring Boot `3.2.5` 保留 2 项待整改与 7 项未知安全公告，**正式业务入口、非回环暴露及发布前必须完成独立安全升级与验收**（`CLOSED`）。
4. **Lab `O01` / `O09` 契约待决**：`O01`（`document_version.lifecycle_status` 与 `source-mapping-manifest-jcs-v3` 枚举差集）、`O09`（`SourceTopicMapping` 重绑/退休重加）继续 fail-closed 关闭。
