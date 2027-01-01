# 05｜OA 技术细节、核心流程、测试与技术风险

## 一、正式 OA 技术栈与版本基线（严格区分声明 / 解析 / 历史环境）

### 1.1 前端依赖与运行环境（锚点：`2dd207b`）

| 依赖 / 环境项 | `package.json` 声明范围（`2dd207b`） | `package-lock.json` 实际解析版本（`2dd207b`） | 历史运行环境（`AUTH_BASELINE_ACCEPTANCE_REPORT.md`，2026-11-21/22） |
|---|---|---|---|
| `vue` | `^3.4.21` | `3.5.45` | 历史实际安装版本未验证；当前锁文件解析版本仅代表固定配置中的解析结果，不代表历史运行环境已经安装了这些精确版本 |
| `typescript` | `^5.4.3` | `5.9.3` | 历史实际安装版本未验证；当前锁文件解析版本仅代表固定配置中的解析结果，不代表历史运行环境已经安装了这些精确版本 |
| `vite` | `^5.2.8` | `5.4.21` | 历史实际安装版本未验证；当前锁文件解析版本仅代表固定配置中的解析结果，不代表历史运行环境已经安装了这些精确版本 |
| `element-plus` | `^2.6.3` | `2.14.8` | 历史实际安装版本未验证；当前锁文件解析版本仅代表固定配置中的解析结果，不代表历史运行环境已经安装了这些精确版本 |
| `pinia` | `^2.1.7` | `2.3.1` | 历史实际安装版本未验证；当前锁文件解析版本仅代表固定配置中的解析结果，不代表历史运行环境已经安装了这些精确版本 |
| `axios` | `^1.6.8` | `1.21.0` | 历史实际安装版本未验证；当前锁文件解析版本仅代表固定配置中的解析结果，不代表历史运行环境已经安装了这些精确版本 |
| `vue-router` | `^4.3.0` | `4.6.4` | 历史实际安装版本未验证；当前锁文件解析版本仅代表固定配置中的解析结果，不代表历史运行环境已经安装了这些精确版本 |
| `@vitejs/plugin-vue` | `^5.0.4` | `5.2.4` | 历史实际安装版本未验证；当前锁文件解析版本仅代表固定配置中的解析结果，不代表历史运行环境已经安装了这些精确版本 |
| `vue-tsc` | `^2.0.7` | `2.2.12` | 历史实际安装版本未验证；当前锁文件解析版本仅代表固定配置中的解析结果，不代表历史运行环境已经安装了这些精确版本 |
| `@element-plus/icons-vue` | `^2.3.1` | `2.3.2` | 历史实际安装版本未验证；当前锁文件解析版本仅代表固定配置中的解析结果，不代表历史运行环境已经安装了这些精确版本 |
| Node.js / npm | 未在 `engines` 锁定 | 不适用 | `Node 24.15.0` / `npm 11.12.1` |

> **说明**：不得将早期规划文档中的历史目标版本号（如 TS `5.2.2`、Vite `5.2.0`、Element Plus `2.7.0`）写成当前锁文件精确版本。历史验收报告仅记载 `Node 24.15.0 / npm 11.12.1` 及构建通过，未见 `npm install`/`npm ci`/`npm ls` 逐包安装清单，故上表历史实际安装版本保持未验证。

### 1.2 后端依赖与构建环境（锚点：`2dd207b:backend/pom.xml`）

- **直接依赖（`pom.xml` 显式声明）**：Java `17`、Spring Boot parent `3.2.5`、`mybatis-plus-spring-boot3-starter` `3.5.7`、`jjwt-api/impl/jackson` `0.12.5`、`knife4j-openapi3-jakarta-spring-boot-starter` `4.4.0`、`mysql-connector-j`（由 Boot BOM 管理版本）、`spring-boot-starter-web/security/validation/test`、`lombok`。
- **传递依赖（历史 Surefire XML 类路径实核，非 `pom.xml` 直接声明）**：MyBatis `3.5.16`、MyBatis-Spring `3.0.3`、Spring Framework `6.1.6`、Spring Security `6.2.4`。
- **历史构建环境**：`Oracle JDK 17.0.12`、IntelliJ IDEA `2025.2.2` 内置 `Maven 3.9.9`（2026-11-21/22，`AUTH_BASELINE_ACCEPTANCE_REPORT.md`）。

### 1.3 数据库版本与历史测试环境证据来源

| 环境类型 | 实际版本 | 端口 / 库名 | 历史证据来源与范围限制 |
|---|---|---|---|
| **正式 OA 目标版本** | MySQL `8.0` | 目标规范 | 正式毕业设计任务书 / `D-005` |
| **正式 OA 本机开发实测** | MySQL `8.1.0` | `3306` / `oa_system` | `AUTH_BASELINE_ACCEPTANCE_REPORT.md`（2026-11-21/22 Task 0 回归与探针） |
| **正式 OA 隔离兼容补测** | MySQL `8.0.46` | 隔离临时库 | `WL-012`（2026-11-22/23，**未覆盖完整浏览器联调**） |
| **Lab 研究库隔离实测** | `MySQL84Lab` `8.4.13` | `3307` / `oa_knowledge_lab_m1` | `L-040`（2026-12-12，M1 联合回归，事后 64 表清空） |

- **本地工程规模**：正式 OA `backend/src` 共 21 个文件、`frontend/src` 共 11 个文件、`database/` 含 `schema_base.sql` (16.8 KB) 与 `init_data.sql` (5.4 KB)。

---

## 二、认证与权限（Task 0 已验收回归保护基线）

- **4 类演示账号**：`admin` (`ROLE_ADMIN`)、`manager` (`ROLE_MANAGER`)、`hr` (`ROLE_HR`)、`zhangsan` (`ROLE_EMPLOYEE`)。
- **关键行为与后续回归检查条件**（不得改变已验收基线）：
  - `POST /api/auth/login`：空凭据 HTTP 400；错误密码/停用/逻辑删除 HTTP 200 + 业务码 400；成功签发 JWT 并**同时更新 `sys_user.last_login_time` 与 `sys_user.update_time`**（两列及既有登录写通道均为 Task 0 必须保护的回归条件）。
  - `GET /api/auth/me`：Bearer 验签后实时查库恢复账号/角色并校验账号 ID，停用/删除或失效 Token 统一 HTTP 401。
  - `POST /api/auth/logout`（**非无条件 HTTP 200**）：
    1. **有效令牌请求**：返回 HTTP 200，由客户端清理本地登录状态（尚未增加服务端 JWT 黑名单/吊销机制）。
    2. **失效/缺失令牌请求**：受保护接口被 Spring Security 安全链拦截，返回 HTTP 401 / 业务码 401。
    3. **前端会话清理行为（`WL-011`）**：`userStore.logout` 识别 401 拒绝后正常清理本地会话并跳转 `/login`，取消退出弹窗不抛未捕获 Axios Promise 异常。
  - `GET /api/health`：HTTP 200 / `UP`。
- **回归执行原则**：跨认证、权限、事务边界或集成发布变更必须执行 Task 0 上述回归；纯文档修改无需重跑应用测试。

---

## 三、核心业务流程与设计要点

1. **请假自动化审批（`D-009`）**：
   - 假别：事假 / 病假 / 年假 / 居家办公；条件路由：`≤3` 天主管终审，`>3` 天主管初审后追加人事复核。
   - 严格五态：`DRAFT`、`PENDING`、`APPROVED`、`REJECTED`、`WITHDRAWN`（**驳回直接终结，须新建申请；不得新增第六主状态**）。
2. **Task 1 部门管理 V9.2.1 架构设计（规格阶段 PASS，未开发）**：
   - `C-002`（候选）：引入极简双列技术辅助表 `sys_dept_write_guard`（`id=1`, `guard_key='dept_tree_write'`），首选权限方案 **A1**（表级 `SELECT, UPDATE`，零触发器/零外键），备选 **A3**（受限 `DEFINER` 存储过程）。
   - `W92-01`：在 `MybatisPlusConfig` 显式装配唯一 `@Bean SqlSessionFactory`（基于 `SimpleOnlyMybatisConfiguration`），确保 `ConfigurationCustomizer` / `SqlSessionFactoryBeanCustomizer` 单次有序执行。
   - `W92-02`：严格只允许 `ExecutorType.SIMPLE`，拆出路径 A/B/C 共 6 个 `BATCH`/`REUSE` 独立拒绝用例。
   - 部署期采用 MySQL 命名锁 `oa_system:dept_migration` 互斥保护 CP-1～CP-4 增量迁移。

---

## 四、自动化测试、实测基线与三层验证面区分

| 归属 | 测试范围与历史试跑记录 | 执行环境 | 实际结果 | 证据状态 |
|---|---|---|---|---|
| 正式 OA Task 0 | `LoginTest` (16 项) + `OaApplicationTests` (1 项) | Windows 11, JDK 17.0.12, Maven 3.9.9, MySQL 8.1.0 | **17/17 PASS**（0 失败/0 错误/0 跳过）；负责人 Chrome 实机验收通过 | 历史已验收证据 (`WL-011`) |
| 正式 OA Task 1 | V9.2.1 OpenSpec 阶段一校验 | OpenSpec CLI `2.1.1` | `strict` 通过（9 组 Requirement / 204 条 Scenario）；**阶段二编译/MySQL/并发未运行** | 规格 PASS，非代码测试 |
| Lab M1 (`L-040`) | 联合实库 `M1-01～M1-11`（**第 1 次 `642dd3a` 失败：缺 Jackson；第 2 次 `8446c1c` 失败：探针误用 `createStatement`；第 3 次 `73fd4de` 通过**）+ Maven 离线 `clean verify` | `MySQL84Lab 8.4.13` (`127.0.0.1:3307`) | 第 3 次 **`11/11`** 实库 PASS；Maven **171** 通过 / **32** 跳过；JCS `141/141`；ACL `24/24`；41,058 binary64 位型 PASS；64 表清空、13 账号锁定 (`3118`) | 独立审查 `PASS WITH RESIDUAL CONDITIONS`；负责人 `OWNER ACCEPTED` (`L-040`) |

### 三层接口与业务验证面严格区分（禁止外推）

1. **正式 OA 受限 HTTP**：仅 Task 0 认证/健康探针已验收；业务 CRUD 受限 HTTP 尚未实现。
2. **Lab 基础诊断与健康探针**：仅注册 `/api/lab/v1/health` 与 `/error`；**正式业务受限 HTTP 输出测试尚未执行（`NOT RUN`）**。
3. **Wiki + RAG 端到端业务能力**：尚未实现、未授权（`NOT RUN`）；M1 基础设施验收绝不等同于 Wiki+RAG 业务能力验收。

---

## 五、关键技术风险与 M1 残余条件

1. **Lab M1 残余未执行/未核验项（`L-040` §4）**：
   - 正式受限 HTTP 测试：**`NOT RUN`**。
   - 生产环境吞吐与负载压力测试：**`NOT RUN`**。
   - 主动诱发 MySQL `1213` 死锁测试：**`NOT RUN`**。
   - 两项未执行/未打包传递依赖许可证原文（`plexus-i18n:1.0-beta-10`、`dom4j:1.1`）：**`NOT VERIFIED`**（`L-036 D-D17-02` 阶段性接受记录）。
2. **Lab `L-036` 安全升级门禁**：Spring Boot `3.2.5` 保留 2 项待整改与 7 项未知安全公告，**正式业务入口、非回环暴露及发布前必须完成独立安全升级与验收**（`CLOSED`）。
3. **正式 OA Task 1 `C-002` 与审计风险**：`sys_dept_write_guard` 仍为候选未批；best-effort 结构化占位日志在进程崩溃时存在丢失窗口，需负责人确认是否足以满足任务书“全局操作日志审计”。
4. **正式 OA 九张核心表口径**：现存 9 表无物理外键；后续建表后，论文需清晰区分“核心业务与权限表”与“技术辅助表”。
5. **Lab `O01` / `O09` 契约待决**：`O01`、`O09` 继续 fail-closed 关闭。
