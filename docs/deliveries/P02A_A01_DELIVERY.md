# P02a / A-01｜独立 Lab 后端骨架交付

[Codex Plus/Java 后端实施] [P02a / A-01] [ccd6a0f691c2475e48ca69c1f35314b99704f7b4]

- 日期：2026-12-08
- 仓库与交付分支：`zoujunh/OA-Knowledge-Lab`，`p02/implementation-20261208`。
- 工作基线：`ccd6a0f691c2475e48ca69c1f35314b99704f7b4`。本地实施分支与 GitHub 初始 HEAD 一致。
- 状态：源码、配置模板、测试源码和静态检查完成。构建、测试、启动及运行验证 Not Run。等待 ChatGPT 独立审查和负责人决定下一次专项授权。

## 固定规范与授权

- [L-023](https://github.com/zoujunh/OA-Knowledge-Lab/blob/ccd6a0f691c2475e48ca69c1f35314b99704f7b4/docs/DECISIONS.md#L333-L344)，Blob `9250521c7c153144b05221b8e3ed62986d6d89d5`，批准源码、模板和只读盘点，G0-05 的下载、执行和环境修改另行批准。
- [A-00](https://github.com/zoujunh/OA-Knowledge-Lab/blob/ccd6a0f691c2475e48ca69c1f35314b99704f7b4/docs/implementation/P02A_BASELINE_AND_AUTHORIZATION.md) 与 [WP-07 A-01](https://github.com/zoujunh/OA-Knowledge-Lab/blob/ccd6a0f691c2475e48ca69c1f35314b99704f7b4/docs/tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md#L350-L359)，WP-07 Blob `d54794c97ce5a046177bc6f4935b43ba41e987b1`。[A-01 文件边界原始条目](https://github.com/zoujunh/OA-Knowledge-Lab/blob/ccd6a0f691c2475e48ca69c1f35314b99704f7b4/docs/tasks/P02_IMPLEMENTATION_BREAKDOWN_DRAFT.md#L135-L143)
- [P01-02 冻结基线](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md) Commit `0bc14643f50d946971715ecdc9349a59d7d65605`，Java 17 / Spring Boot 3.2.5 采用累积有效的 [V0.2 技术基线](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/design/P01_MVP_TECHNICAL_CONTRACT_CANDIDATE_V0.2.md#L73-L83)。[WP-03 路径/响应外形](https://github.com/zoujunh/OA-Knowledge-Lab/blob/ccd6a0f691c2475e48ca69c1f35314b99704f7b4/docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md#L69-L97)、[通用错误](https://github.com/zoujunh/OA-Knowledge-Lab/blob/ccd6a0f691c2475e48ca69c1f35314b99704f7b4/docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md#L202-L241)，Blob `f42f5145b060c39a04414992c9c740335014b8e8`。
- [WP-06 工具链](https://github.com/zoujunh/OA-Knowledge-Lab/blob/ccd6a0f691c2475e48ca69c1f35314b99704f7b4/docs/design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.4.md#L217-L259)、[探针分层](https://github.com/zoujunh/OA-Knowledge-Lab/blob/ccd6a0f691c2475e48ca69c1f35314b99704f7b4/docs/design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.4.md#L612-L624)。

## 核心设计

- `backend/` 下 Java 17 Maven 工程采用 Spring Boot 3.2.5 父 POM。Maven 3.9.9 是 POM 中的候选精确构建工具，配合 Java release、UTF-8、归档时间、父 POM 的管理版本及 Enforcer 约束，可在日后固定工具链实测。基线没有 Wrapper；没有生成或引入 Wrapper，也没有下载分发文件。工具链的发行版/补丁、分发 SHA-256、依赖解析与两次构建 SHA-256 尚未验证。
- `LabConfigurationGuard` 通过 SpringApplication 初始化器在 Web 容器创建前检查显式且唯一的 lab profile、Lab 标识、IPv4 回环、根路径和显式端口。默认模板不包含生产 profile、数据库地址、账号、密钥或本机路径；18080 只在测试夹具和文档中作为候选。标准 Spring 数据源配置在可枚举属性源中被拒绝。POM 不引入 JDBC、MyBatis、数据库驱动或模型客户端，`DataSourceAutoConfiguration` 被排除。
- `GET /api/lab/v1/health` 是 A-01 的探针，响应只表示 bootstrap 健康；未声称数据库、模型或业务就绪。响应 DTO 按冻结成功/失败形状分开，traceId 由服务端生成；响应头、响应体和请求日志上下文共用同一个 ID，ERROR 分派沿用。错误消息由服务端固定映射，未匹配路由不重定向，业务接口均未装配。
- Servlet 应用错误映射 400/404/500，协议类请求不合规转 400。Tomcat 分派前拒绝、独立配置实际加载、响应头和 JSON 的真实效果仍需另批实测。当前 trace 传播限同步 REQUEST/ERROR；业务认证、异步传播和业务错误属于后续任务。

## 实际文件

| 文件 | 用途 |
|---|---|
| `backend/pom.xml` | 构建及版本管理 |
| `backend/.gitignore` | 工程约定或验证说明 |
| `backend/.gitattributes` | 工程约定或验证说明 |
| `backend/src/main/java/com/oaknowledgelab/backend/LabApplication.java` | Java 骨架源码 |
| `backend/src/main/java/com/oaknowledgelab/backend/config/LabConfigurationGuard.java` | Java 骨架源码 |
| `backend/src/main/java/com/oaknowledgelab/backend/web/ApiResponse.java` | Java 骨架源码 |
| `backend/src/main/java/com/oaknowledgelab/backend/web/TraceIdFilter.java` | Java 骨架源码 |
| `backend/src/main/java/com/oaknowledgelab/backend/web/LabWebConfiguration.java` | Java 骨架源码 |
| `backend/src/main/java/com/oaknowledgelab/backend/web/HealthController.java` | Java 骨架源码 |
| `backend/src/main/java/com/oaknowledgelab/backend/web/LabErrorController.java` | Java 骨架源码 |
| `backend/src/main/resources/application.properties` | 隔离配置或启动校验注册 |
| `backend/src/main/resources/application-lab.properties` | 隔离配置或启动校验注册 |
| `backend/src/main/resources/META-INF/spring.factories` | 隔离配置或启动校验注册 |
| `backend/src/test/java/com/oaknowledgelab/backend/config/LabConfigurationGuardTest.java` | 测试源码，Not Run |
| `backend/src/test/java/com/oaknowledgelab/backend/web/LabWebTest.java` | 测试源码，Not Run |
| `backend/README.md` | 工程约定或验证说明 |
| `docs/deliveries/P02A_A01_DELIVERY.md` | 本交付报告 |

## 执行证据

| 检查 | 实际结果 |
|---|---|
| `git rev-parse HEAD`、`git ls-remote --exit-code origin`、`git status --short --branch` | 固定 baseline 匹配。主工作区的三个历史未跟踪文件没有进入独立工作树、暂存或提交；以 SHA-256 记录并交付前后复核 |
| Windows/JDK/Maven 只读盘点 | Windows 11 Enterprise，Build 22000；PATH 上的 Java/Javac 均为 17.0.12；`JAVA_HOME` 未指向有效目录；未找到全局 Maven 命令，基线未跟踪 Wrapper。未记录本机绝对路径 |
| PowerShell XML 解析 | POM 可解析，Boot 3.2.5、Java release 17、两项直接依赖符合设计。未解析 Maven 实际依赖树 |
| JavaScript 静态结构与契约对账 | 9 个 Java 文件的 package、文件名与分隔符结构通过；确认 1 条探针和 1 条容器错误分派映射、两种响应形状、三种冻结错误码和初始化器注册；10 个测试方法定义，未执行 |
| PowerShell 配置及敏感模式检查 | 16 个后端文件，凭据、JDBC URL 和宿主绝对路径规则零命中；模板及响应错误信息人工对照静态通过 |
| Git 交付检查 | 提交前执行 `git diff --cached --check` 与限定路径审阅，最终 diff、Commit SHA 和远端核验由 GitHub 回执提供 |

## Not Run 与后续门禁

Maven Wrapper、依赖下载、插件/构建、JUnit/MockMvc、Spring Boot/Tomcat、真实 HTTP、端口绑定、数据库、DDL/DML、模型、外部 API、Gold/Vault、环境改动均未执行。没有改动 P01-02/P01-03、WP-02～WP-09、正式决策或正式 OA 工程。独立审查通过后，负责人可按 G0-05 决定是否批准工具链校验、构建和单独启动验证。A-02 待其自身门禁，当前未启动。
