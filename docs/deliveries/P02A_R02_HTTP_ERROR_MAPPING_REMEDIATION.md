# P02a / A-01｜R-02 HTTP 错误映射整改

[Codex Plus/整改执行] [P02a / R-02] [2835a05019cb984deeb72b82adbac7d9fe3b1686]

## 问题和差异

`LabErrorController.classify` 过去同时用 `VALIDATION_ERROR` 表示 400、405、406、413、415。WP-03 V0.3 §2.7 将其限定为 400。移除后四条显式映射；统一响应 envelope、服务端 traceId、固定安全消息与空 details 继续由现有实现提供。仅信任 Servlet ERROR dispatch 的整数状态。直接请求 `/error` 继续返回 404。 [冻结 API §2.2、§2.7](../contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md)

| 输入 | 现有整改后的 HTTP / code | 契约依据或待决 |
| --- | --- | --- |
| ERROR 400 | 400 / VALIDATION_ERROR | 保留参数及请求结构错误；时点注入等专用语义须在对应 API 校验点识别 |
| ERROR 404 或直接请求 /error | 404 / NOT_FOUND_OR_NOT_VISIBLE | 保留缺省不可见语义 |
| ERROR 405 | 500 / INTERNAL_ERROR | 复用既有未分类兜底；405 的正式 envelope 与 Allow 语义待决 |
| ERROR 406 | 500 / INTERNAL_ERROR | 同上；最终协商媒体类型待决 |
| ERROR 413 | 500 / INTERNAL_ERROR | 同上；容器或代理层是否直接返回 413 待决 |
| ERROR 415 | 500 / INTERNAL_ERROR | 同上；媒体类型或编码提示待决 |
| ERROR 500 | 500 / INTERNAL_ERROR | 未分类服务错误 |
| 仅有 ERROR 401、403、409、422、423、429、502、503 | 500 / INTERNAL_ERROR | 保持原通用 fallback；状态本身不足以建立认证、授权、领域或权威依赖事实；各 API 的专用映射仍依 §2.7 |
| 其他状态、缺失或属性类型错误 | 500 / INTERNAL_ERROR | 既有 fallback；无原始状态、异常或容器消息透出 |

405/406/413/415 共用 500 仅是当前 A-01 错误控制器兜底。其客户端语义会从 4xx 变为 500，可能影响重试和监控。正式候选是经版本化批准后保留这些传输状态并定义对应 envelope 与标准头，或由获准的传输层边界返回原始状态并明确统一 envelope 的适用范围。负责人须决定该边界与客户端重试策略。此交付没有把任何候选写为正式错误码。代理或容器在触达 Spring 之前拒绝的请求需要单独验证。

## 文件与证据

- `backend/src/main/java/com/oaknowledgelab/backend/web/LabErrorController.java`，收敛状态分支。
- `backend/src/test/java/com/oaknowledgelab/backend/web/LabWebTest.java`，覆盖上述状态、未知状态和错误类型的属性，继续验证响应结构、请求隔离与脱敏。MockMvc 使用构造的 ERROR dispatch，真实容器链路需要另测。
- A 测试源码已编写。B 静态差异及空白检查通过。C Maven 构建和自动化测试 Not Run。D MySQL Not Run。G0-05 与 G0-06 均未授权。
- 本项修订 Commit 与最终交付参见 [集中整改报告](P02A_CODEX_CONSOLIDATED_REMEDIATION_REPORT.md)。本报告的固定审查基线见顶部。

## ChatGPT 独立整改 R1（2026-12-08）

负责人已授权保留原始传输状态。`LabErrorController` 现对 Servlet ERROR dispatch 的 405、406、413、415 保留原 HTTP 状态，并分别返回 `METHOD_NOT_ALLOWED`、`NOT_ACCEPTABLE`、`PAYLOAD_TOO_LARGE`、`UNSUPPORTED_MEDIA_TYPE`。这些是传输层错误码，不替代 WP-03 §2.7 的业务错误映射，也不将 405/406/413/415 错误归类为 400 `VALIDATION_ERROR`。统一 JSON envelope、固定安全消息和服务端 traceId 保持。

新增映射由本轮负责人对集中整改的授权批准，作为实现补充；未修改冻结的 WP-03 原件。MockMvc 测试已更新为断言原始状态与传输码。真实 Servlet 容器/代理行为及 `Allow` 等传输头仍需在获准环境中验证；当前 Maven/JUnit 未运行。
