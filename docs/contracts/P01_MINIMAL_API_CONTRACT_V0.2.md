# P01｜最小 API 契约候选 V0.2

- 状态：候选接口设计，待 03 独立审查；未实现
- 适用：OA Knowledge Lab 独立实验系统
- API 前缀候选：`/api/lab/v1`
- 原则：服务端身份、权威元数据、默认拒绝、幂等写操作、审计可追溯。

## 1. 通用约定

### 1.1 身份与权限

Principal 由服务端受控实验身份解析；请求体不得接受可覆盖的 role、department 或 access_scope。所有正文访问均执行权限过滤；admin 管理权限不自动包含正文读取权。未知身份返回拒绝，不允许匿名默认身份。

### 1.2 统一响应候选

成功：
```json
{
  "success": true,
  "data": {},
  "traceId": "opaque-id"
}
```

失败：
```json
{
  "success": false,
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Request cannot be processed",
    "details": {}
  },
  "traceId": "opaque-id"
}
```

错误信息不得泄露受限正文、受限文档标题以外的敏感元数据、Gold 或内部凭据。

### 1.3 通用错误码

| HTTP | code | 语义 |
|---|---|---|
| 400 | VALIDATION_ERROR | 参数/结构/格式无效 |
| 401 | PRINCIPAL_REQUIRED | 无有效实验身份 |
| 403 | ACCESS_DENIED | 已识别身份但无权执行 |
| 404 | NOT_FOUND_OR_NOT_VISIBLE | 不存在或不可见；避免枚举泄漏 |
| 409 | VERSION_CONFLICT | 版本、generation 或状态冲突 |
| 409 | IDEMPOTENCY_CONFLICT | 同幂等键对应不同请求体 |
| 422 | EVIDENCE_INVALID | 哈希、偏移、摘录或证据结构不一致 |
| 423 | RESOURCE_NOT_READY | 主题/索引不可服务或处于失效窗口 |
| 429 | RATE_LIMITED | 请求频率超限 |
| 502 | MODEL_PROVIDER_ERROR | 已启用模型服务失败 |
| 503 | DEPENDENCY_UNAVAILABLE | MySQL/索引/必要依赖不可用 |
| 500 | INTERNAL_ERROR | 未分类服务错误 |

权限拒绝与“没有答案”必须区分；系统故障不能计为正确拒答。

### 1.4 幂等、并发与审计

所有创建/变更请求要求 `Idempotency-Key`。服务端保存 request hash；同 key 同 payload 返回原结果，同 key 不同 payload 返回 409。更新/撤回/发布要求 `If-Match` 或 expectedVersion/generation；不匹配返回 409。每个写操作生成 traceId、actor、target、前后 hash、时间、结果和失败原因审计事件。

分页、排序、过滤参数须有上限；不得将客户端排序/过滤作为权限依据。

## 2. API 清单

| ID | Method | Path | 用途 |
|---|---|---|---|
| API-01 | POST | `/documents/import` | 导入 Raw 文档版本 |
| API-02 | POST | `/documents/{logicalDocumentId}/versions` | 创建新版本 |
| API-03 | POST | `/documents/{documentVersionId}/withdraw` | 撤回版本 |
| API-04 | POST | `/wiki/builds` | 创建候选 Wiki 构建 |
| API-05 | POST | `/wiki/builds/{buildId}/validate` | 校验候选构建 |
| API-06 | POST | `/wiki/builds/{buildId}/review` | 人工审核 |
| API-07 | POST | `/wiki/builds/{buildId}/publish` | 原子发布 generation |
| API-08 | POST | `/search` | 检索 Raw/Wiki 候选 |
| API-09 | GET | `/evidence/{evidenceId}` | 读取证据详情 |
| API-10 | POST | `/qa` | 受证据约束的问答（生成层获批后） |
| API-11 | POST | `/experiments/runs` | 创建实验运行 |
| API-12 | POST | `/experiments/runs/{runId}/queries` | 记录单题运行 |
| API-13 | GET | `/experiments/runs/{runId}` | 查询实验记录 |
| API-14 | GET | `/documents` | 分页列出调用者可见的元数据 |

## 3. 请求与响应契约

### API-01 导入文档

请求：`POST /documents/import`
```json
{
  "datasetReleaseId": "release-id",
  "sourceFileName": "HR-004.md",
  "rawBytesBase64": "…",
  "declaredRawSha256": "hex",
  "logicalDocumentId": "optional-existing-id",
  "versionLabel": "V1.0",
  "metadata": {
    "publishedAt": "2026-01-01T00:00:00Z",
    "effectiveFrom": "2026-01-02T00:00:00Z",
    "validUntilExclusive": null,
    "accessScopeId": "scope-id"
  }
}
```
服务端重新计算 raw hash；不匹配拒绝。不得接受客户端提交的 canonical text 作为可信内容；由固定版本规范化器生成 canonical text/hash。响应返回 documentVersionId、raw hash、canonical hash、normalizationVersion 和状态。导入本身不自动发布或进入检索。

### API-02 创建新版本

请求包含新版本原文、版本标签、元数据、`supersedesVersionId`（可选）、修订关系证据。新版本不可覆盖旧版本。完整替代关系须显式且可验证；局部修订不得自动替代整份文档。幂等键防止重复导入。

### API-03 撤回版本

请求：`POST /documents/{id}/withdraw`
```json
{"withdrawnAt":"2026-12-01T00:00:00Z","reasonCode":"SOURCE_WITHDRAWAL","expectedGeneration":12}
```
服务端先在权威元数据中记录撤回并递增受影响 topic generation，使旧索引即时不可服务；异步清理不是撤回成功的前置条件。若权威事务失败则不声称撤回成功。撤回事件不可直接删除或将旧版本复活。

### API-04 创建 Wiki Build

请求：`POST /wiki/builds`
```json
{
  "topicKey": "leave-policy",
  "asOf": "2026-12-04T00:00:00+08:00",
  "expectedGeneration": 12,
  "sourceVersionIds": ["version-a", "version-b"],
  "schemaVersion": "wiki-schema-v1",
  "promptVersion": "candidate-prompt-v1"
}
```
服务端重新解析权限/时效并计算实际来源快照；客户端来源列表仅作期望输入，不能绕过授权。返回 buildId、snapshot hash、generation、状态。无获批生成模型时此 API 只能执行非生成式构建准备/校验，不得调用外部模型。

### API-05 Validate Build

验证来源仍存在且有效、hash/offset、引用完整性、权限继承、冲突标记、Schema、generation 均符合契约。返回结构化 issues；存在 P0/P1、来源冲突未标记或权限超范围时不得通过。

### API-06 Review Build

仅受控 reviewer 可批准/拒绝。记录 reviewer、decision、comment、build hash、时间。审核人不得审核自己生成的候选，除非负责人另行批准单人流程并记录例外。

### API-07 Publish Build

要求状态 validated + approved，且 build generation、来源快照、权限范围与当前权威状态完全一致。使用原子 compare-and-set 更新 active generation。竞争失败返回 409，不得强制覆盖或回退旧 generation。

### API-08 Search

请求：
```json
{
  "query": "请假证明要求",
  "experimentGroup": "C",
  "asOf": "2026-12-04T00:00:00+08:00",
  "topK": 5,
  "topicKeys": ["leave-policy"]
}
```
服务端校验 group 与配置；首轮 C/D 总候选上限固定为 5，客户端不得请求更大 K。先按 Principal、时点、撤回/替代、generation 过滤，再执行检索。响应候选包含 sourceType、versionRef、rank、score、evidenceRef、generation；不可返回无权正文。D 的 Raw/Wiki 候选合并去重后总量不超过 5，并记录各源候选数和检索调用数。

### API-09 Evidence Detail

重新执行 Principal、有效时点、generation、canonical hash 和 offset 校验。响应只返回调用者可读的精确摘录、来源标识、章节和定位信息。无法验证时返回 404/422，不泄漏正文。

### API-10 QA

首轮检索层实验不启用此 API 的生成执行。生成层获批后，服务端仅把已复核证据发送给固定模型；保存 prompt hash、模型快照、最终 context 证据清单和引用复核结果。响应前再次校验权限与 generation。模型不得执行审批、发布、业务写入或文档内指令。

### API-11 创建实验运行

固定 dataset release、code commit、config hash、experiment group、model artifact、prompt version、principal mapping version、asOf。正式测试集/Gold 不可通过该 API 导入共享环境。

### API-12 记录单题运行

记录 question ID（仅开发集或受控匿名 ID）、query hash、检索候选、证据覆盖、输出/拒答类别、延迟、失败码和 token/cost（若适用）。日志不得写入受限正文或正式 Gold。

### API-13 查询实验运行

仅返回授权范围内的实验元数据和脱敏结果；正式测试题、Gold、含题答案原始输出不得暴露给开发角色。

### API-14 文档元数据列表

仅列出调用者允许查看的元数据；正文、受限标题和敏感字段按独立 metadata policy 过滤。分页上限在实施规格中固定。

## 4. 事务与失败规则

- MySQL 权威写入失败时不更新索引并返回失败。
- 先提交权威失效/generation，再异步清理派生索引。
- 发布采用 expected generation CAS；并发冲突返回 409。
- 构建重试使用相同幂等键；输入快照变化则必须新 build。
- 权限不确定、generation 不匹配、索引落后或证据哈希不匹配均 fail closed。
- 禁止 fallback 到已失效 Wiki/索引；可返回明确 RESOURCE_NOT_READY。
- 系统超时、模型故障和空知识拒答分别记录。
- 审计日志不记录密码、token、API key、受限正文或 Gold。

## 5. 认证方式与未决项

本 Lab 使用独立实验身份映射，不复用正式 OA JWT、账号或安全配置。具体本地身份引导、会话和最小管理认证方式在实施规格中设计并审查。

以下仍待 P01-04 明确：精确 SQL 事务边界、数据库锁策略、分页上限、速率限制、上传体积上限、文件解析器白名单、病毒/恶意文件策略、具体 HTTP 响应状态细节、模型超时与重试预算。所有写操作均须有审计和幂等约束。

本文件只定义候选接口，不代表接口已实现或可调用。
