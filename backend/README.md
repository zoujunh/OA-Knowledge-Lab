# OA Knowledge Lab 后端｜P02a / A-01

独立 Spring Boot 工程，使用 Java 17、Spring Boot 3.2.5 和 Maven。业务能力及自动连接外部依赖均未接入。POM 固定父版本和归档时间，使用父 POM 的依赖/插件锁定，并要求 Java 17 与候选 Maven 3.9.9。Maven 精确版本、发行来源、JDK 发行版/补丁和可复现性均待负责人批准及实测。基线未包含 Wrapper。按 WP-06 §5.2 保留其生成和引入为单独工具链事项，后续如获批再核对 Wrapper 版本、HTTPS 来源和分发 SHA-256。

## 配置与探针

- 基础配置与 `application-lab.properties` 随应用维护。启动前通过全局初始化器验证显式且唯一的 `lab` profile、Lab 标识、IPv4 回环、明确端口和 API 根路径。配置错误时在 Web 容器创建前拒绝，错误仅含配置键或固定原因。
- 预期供获批进程提供 `SPRING_PROFILES_ACTIVE=lab`、`OA_LAB_RUNTIME_IDENTITY=isolated-lab`、`OA_LAB_HTTP_PORT=<approved-port>`。WP-06 的 18080 仍是候选，配置没有隐式端口回退。Lab 标识是配置确认项，身份认证不在 A-01。
- 本工程没有数据源模板、驱动、ORM、初始化脚本或模型客户端。初始化器拒绝它能枚举的标准 Spring 数据源配置项，包括环境变量形式；自动数据源配置已排除。未来 A-02 需按自己的授权设置隔离实例与连接身份。启动前检查进程继承的配置源，不复用正式 OA 的配置文件、启动命令或环境。
- `GET /api/lab/v1/health` 是本轮唯一应用探针，返回 `success=true`、`data.status=UP`、`data.scope=bootstrap` 和 `traceId`。它只表达本次请求已到达已通过本地配置门禁的应用，依赖/功能就绪仍由 WP-06 各层独立核验。
- 应用分配请求级 traceId，响应头 `X-Trace-Id` 与 JSON 使用同一值，错误分派沿用；请求方提供的同名头不被采用。线程日志上下文在结束时恢复。应用层错误响应只包含固定安全消息和空 details。旧根无路由或重定向；`/error` 是 Servlet 错误分派端点，直接访问返回 404。
- 基础 HTTP 请求校验失败在应用错误边界映射到 400 / VALIDATION_ERROR；资源缺失为 404 / NOT_FOUND_OR_NOT_VISIBLE；未分类为 500 / INTERNAL_ERROR。真正的 Tomcat 入站拒绝可能发生在应用分派以前，须在获批运行阶段验证覆盖。业务错误、认证与审计以后续授权任务为准。

## 构建及验证说明

仅在负责人单独批准工具链、依赖和插件下载、构建及执行测试后，从 Lab 仓库根目录使用已核验的 Maven：

```text
mvn --batch-mode --no-transfer-progress -f backend/pom.xml clean verify
```

确认 Maven 与 POM 版本约束一致并登记分发及校验值，明确 JDK、依赖缓存及仓库策略，记录 effective POM/依赖树、命令、退出码和 Surefire 报告。可复现性用相同批准工具链在独立清洁目录重复打包并比较 JAR SHA-256。装载、启动、HTTP、停止/重启和故障配置验证均须获得相应专项授权。

`LabConfigurationGuardTest` 用内存环境覆盖配置正负例。 `LabWebTest` 用 MockMvc 和 Servlet 模拟对象检验响应外形、健康探针、错误分派、非可信 traceId、上下文恢复与旧路径拒绝。它们无需网络、数据库或外部服务；MockMvc 的分派结果不能替代真实容器验证。A-01 中测试源码、构建及运行验证均为 Not Run。

## Windows 项目级离线构建

在 Lab 仓库根目录传入已核验的 JDK 与 Maven 安装目录。脚本显式校验 Java/javac 17、Maven 3.9.9 及 Maven 实际选用的 JDK。只验证入口时加 -CheckOnly。脚本运行期间临时设置 JAVA_HOME，并在结束后恢复调用者环境。

~~~powershell
.\backend\build-local.ps1 -JdkHome '<JDK 17 目录>' -MavenHome '<Maven 3.9.9 目录>'
~~~
