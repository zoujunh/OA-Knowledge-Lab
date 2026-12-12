# L-033｜执行重试记录

[Codex / 开发方复验] [L-033 A-04] [a9f5d35400b58437cf750461536bbf744c4f456d]

- 验收脚本首次启动在工具版本检查的 PowerShell 换行处触发解析错误 `Missing closing ')' after expression in 'if' statement.`，该次未启动 Maven。修正条件换行后成功执行，最终执行记录见 Maven 日志。
- 打包产物首次探针误把 CPython HTTPConnection 直接作为 context manager，收到 `TypeError: 'http.client.HTTPConnection' object does not support the context manager protocol (missed __exit__ method)`，该次无 HTTP 测量结果。第二次探针改用 closing，测得 200/404。
- 第一轮打包溯源因 Boot 插件注入的 layertools 不在项目依赖树，收到 `KeyError: 'spring-boot-jarmode-layertools-3.2.5.jar'`。补录插件注入来源后重跑，32/32 匹配。
- 运行公告索引批量查询中有一条 TLS 握手超时，单独重新查询后得到该公告元数据。
- 普通开发模式的扫描器专项回归显式跳过外部固定语料；本轮最后正式入口完成全部 161 项，跳过为零。 [开发模式日志](development-scanner-test.log) · [最终日志](maven-clean-verify.log)
