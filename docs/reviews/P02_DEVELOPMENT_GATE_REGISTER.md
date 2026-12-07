# P02｜开发启动门禁与未决事项登记

- **依据**：WP-07 P02 实施任务分解 V0.3-R2，Blob `d54794c97ce5a046177bc6f4935b43ba41e987b1`
- **适用仓库**：OA Knowledge Lab 独立私有仓库
- **状态**：**P02 AUTHORIZED（2026-12-08，L-022）；A-00 已完成 GitHub 远端基线核验；A-01 及后续任务受专项门禁约束**
- **日期**：2026-12-08

> 本登记只汇总 WP-02～WP-09 原有门禁，不新建、不替换、不批准任何业务规则或技术方案。原工作包编号和权威登记仍有效。

## 1. P02-G0 总门禁

| 门禁 | 要求 | 当前状态 | 关闭条件 |
|---|---|---|---|
| G0-01 | WP-01～WP-09 规格齐备，P01-04 整体审查及负责人验收完成 | **CLOSED（L-021）** | 已完成：负责人于 2026-12-08 正式验收 WP-01 V0.2 与 P01-04 整体成果 |
| G0-02 | P01-05 整体审查完成并取得负责人决定 | **CLOSED（L-021）** | 已完成：负责人于 2026-12-08 正式接受 P01-05 PASS WITH CONDITIONS 结论 |
| G0-03 | 负责人另行明确批准 P02 业务代码开发范围、任务、责任成员 | **CLOSED（L-022）** | 已完成：批准 P02a/b/c 范围、WP-07 V0.3-R2 任务分解及 Codex/Antigravity/ChatGPT 责任分工 |
| G0-04 | 每次启动核对仓库、分支、HEAD、冻结 Blob、工作树和任务范围 | 每次启动执行 | 任务启动前完成核验并留证 |
| G0-05 | 软件/工具链安装、服务注册/启动、路径、端口、ACL、环境变量分别授权 | **NOT AUTHORIZED** | 对具体软件/服务/操作单独授权 |
| G0-06 | MySQL 8.4 Lab 实例、服务、schema、账号、迁移、DDL/DML 和备份分别授权 | **NOT AUTHORIZED** | 实例/身份/操作范围明确授权并通过防误连门禁 |
| G0-07 | 模型名称、精确版本/digest、下载、推理后端、资源预算分别批准 | **PENDING** | WP-05 选型与实际执行证据方案获批 |
| G0-08 | 外部 API 供应商、数据传输、费用上限、密钥与调用范围批准 | **NOT AUTHORIZED** | 供应商、字段、预算、凭据和调用范围逐项批准 |
| G0-09 | 影响启用路径的角色/capability 待决项已裁定，否则对应分支关闭 | **PENDING** | WP-04 相关 D 项获得具名、版本化裁定 |
| G0-10 | Release 生命周期、成员封存及历史 InputReference 规则可验证 | **PENDING** | D-RELEASE-01、O01/F-06 等相关契约门禁闭合 |
| G0-11 | API-10 生成层保持关闭，除非未来单独批准 | **CLOSED / DISABLED** | 仅可通过单独版本化方案与负责人授权改变 |
| G0-12 | Gold 独立隔离方案、访问责任和密钥管理获批；未批准不得接触 Gold | **PENDING / NO ACCESS** | P2-12-A～F、WP09-D01～D05 等取得明确裁定 |

G0-01～G0-03 已由 L-021/L-022 关闭。G0-04 必须在每个任务启动时重新执行；G0-05～G0-12 按具体任务适用，未获专项批准的操作和受影响业务路径继续关闭。

## 2. 跨工作包业务/技术待决事项

| 事项 | 来源登记 | 影响 | 未决期间的强制安全状态 |
|---|---|---|---|
| Release 装配、成员追加与封存 | WP-03 D-RELEASE-01；WP-02 对应物理门禁 | API-01/02/11、Run 引用 | 导入/新增成员及相关 Run 路径保持关闭；不得自行定义 open/sealed 状态 |
| Raw lifecycle 六态与 Manifest 四态投影 | WP-02 O01；WP-03 O01 | API-15/16、来源 Manifest、Wiki 发布 | 保留真实 approved/rejected；不压成 pending_review；冲突投影不写入 |
| Scope 历史 ReviewEvent 引用失效语义 | WP-02 F-06；WP-03 F-06 | API-19～21、Manifest 历史重建 | 不擅自 NULL 或保留 ID；不确定的序列化/失效分支 fail closed |
| TopicMapping 重绑/退休后重加 | WP-02 O09；WP-03 O09 | API-04/07、Snapshot | 只允许已授权且可证明的历史映射 |
| Wiki Review 与 Raw DocumentReview 兼容性 | WP-03 C-WIKI-REVIEW | API-05～07 | 有冻结语义分歧的发布分支关闭 |
| 多主题 generation CAS | WP-03 D-API03-01 | API-03、失效闭包 | 不以单个任意主题代替完整受影响集合 |
| API-04 历史 asOf/expectedGeneration/sourceVersionIds | WP-03 D-API04-01/02 | API-04 | 不接受客户端任意时点；候选请求字段语义未裁定前关闭相关路径 |
| QueryRun 唯一解析、executionRef 与跨进程幂等 | WP-03 C-QUERY-RUN；WP-07 §6 | API-08/12/17 | 零/多 Run 或 InputReference fail closed；API-12 不得创建 QueryRun |
| Capability 角色/部门方案 | WP-04 D01A/B、D02、D03、D04、D05、D07A/B、D08 | 全部受保护 API | 不发放未批准 Capability；admin 混合映射按 WP-04 fail closed |
| 模型与实际 Token 证明 | WP-05 O01～O12；L-014 残余风险 | Dense/Embedding/JCS | 证据不足标 not_reproducible；计数与 Token 序列摘要为 null；不冒充生产回执 |
| JCS 库、StrictJsonPrevalidator 与三语言集成 | WP-05 §7～§9 | Manifest、身份、Hash | 候选库未通过生产 Golden Vector 前不冻结、不启用要求确定性身份的写路径 |
| MySQL 8.4 环境 | WP-06 §8/§14/§15 | 所有持久化与事务测试 | 仅方案方向已批准；安装、服务、连接、建库、账号、DDL/DML 未授权 |
| 文件账本/封存/ACL/恢复 | WP-06 §11、SEAL-FT-01～12 | 运行证据、发布封存 | 未完成目标环境故障注入前不启用账本；ACL/备份/恢复不操作 |
| W/RACE 与权限真实测试 | WP-08 | 全部实现 | 测试设计不等于通过；按真实环境和授权逐项执行 |
| Gold/Vault、正式评分与裁决 | WP-09 P2-12-A～F、WP09-D01～05、CR-09-01～04 | 正式测试/评分/导出 | 不读取 Gold、不访问 Vault、不建评分 API/DDL、不进行正式评分或解盲 |

## 3. 开发任务可分性

- **可先进入详细授权评审的准备工作**：仅文档级任务拆分复核、依赖梳理、测试夹具设计和不触碰真实数据的代码实现方案讨论。
- **不能直接开始的任务**：任何写入数据库、迁移、环境安装、服务运行、模型推理、真实数据装载、正式题/Gold 访问、外部 API 请求、权限配置和业务代码开发。
- **Dense 分支**：只有模型身份、Tokenizer、实际输入/Token 证明、资源预算和对应模型方案获得适用批准后才可启用；BM25 分支不得因 Dense 未就绪而伪称 Dense 验收。
- **Wiki Publish 分支**：Release、Raw/Manifest 生命周期、Scope 历史引用、TopicMapping 与 ReviewEvent 门禁未闭合前不得启用。
- **正式评测分支**：P2-12/G0-12 未批准前完全关闭。

## 4. 未来 P02 启动核验清单

- [x] 负责人正式验收 P01-04 整体规格及 WP-01 V0.2（L-021）
- [x] 负责人正式裁定 P01-05 整体审查结论（L-021）
- [x] 负责人签发 P02-G0-03，明确 P02a/b/c 范围、WP-07 V0.3-R2 任务分解与责任成员（L-022）
- [ ] 按具体首批任务确认 G0-05～G0-12 适用项
- [ ] 固定仓库、分支、HEAD、冻结 Blob 和工作区状态
- [ ] 逐项列明允许的读写文件、禁止文件和数据类别
- [ ] 为每项数据库/环境/模型/外部 API 操作取得独立授权
- [ ] 形成可执行测试证据计划，所有未执行项保留 Not Run

**当前总状态：P02 AUTHORIZED（L-022）；P02a/A-00 的 GitHub 远端基线核验已完成。A-01 已获 L-023 授权启动源码/模板编制与只读环境盘点；Maven 下载/构建/插件执行、服务启动及安装/环境变更仍需 G0-05 专项授权。G0-05～G0-12 按任务专项适用，未满足者继续 BLOCKED_BY_DECISION。**


## 5. 负责人授权更新（2026-12-08）

- **P01-04/P01-05**：负责人正式验收通过，见 `docs/DECISIONS.md` L-021；PASS WITH CONDITIONS 的保留风险与 Not Run 状态继续有效。
- **P02-G0-03**：已关闭，见 `docs/DECISIONS.md` L-022。P02a/b/c 总体实施范围与成员责任已明确。
- **当前首任务**：P02a/A-00《实施启动与基线核验》获准立即执行；其余任务按 WP-07 V0.3-R2 依赖和 G0-05～G0-12 专项门禁逐项进入。
- **当前分支**：`p02/implementation-20261208`，从已验收 P01-05 HEAD `8d77cd8e2f33a4604ac450dfb8e43a205357f219` 创建。
- **明确未授权**：环境/软件安装与服务操作、MySQL 实例/连接/建库/账号/DDL/DML、模型下载/推理、外部/付费 API、Gold/Vault 访问、API-10 生成能力、未决角色权限及 Release 写路径。正式 OA 工程与数据库完全不在范围内。


## 6. A-00 基线核验完成记录（2026-12-08）

- **记录文件**：`docs/implementation/P02A_BASELINE_AND_AUTHORIZATION.md`。
- **实施分支**：`p02/implementation-20261208`。
- **P01-02 冻结文件**：7/7 Blob SHA 与冻结登记一致。
- **WP-02～WP-09**：8/8 有效规格 Blob SHA 与索引一致。
- **WP-01**：V0.2 Blob 与 P01-05 第二轮复核一致；有效规格索引已更新。
- **P01-03**：负责人接受 Commit `8120745c11c132034f3c2075398b558f92d0aac0` 可由 GitHub 回读。
- **限制**：未核验用户本地工作树/环境；未执行构建、运行、数据库、模型、外部 API、Gold/Vault 或真实测试。
- **状态**：A-00 的 GitHub 远端身份核验完成；本地工作区与运行环境仍未核验。A-01 未启动。


## 7. A-01 专项授权记录（2026-12-08）

- **授权依据**：L-023；任务：P02a/A-01《后端工程骨架与可重复构建》。
- **允许**：在 P02 分支编制 Spring Boot 工程骨架、Lab 配置隔离模板、统一响应、健康探针及 Maven 可重复构建配置；只读核验本机环境；提交源码和交付文档。
- **Codex Plus**：唯一后端源码/构建配置实施者。
- **ChatGPT**：独立审查固定 SHA、配置边界和契约一致性。
- **明确未授权**：Maven Wrapper 下载、依赖下载、构建/插件执行、Spring Boot 启动；软件安装/升级；PATH/JAVA_HOME、服务、端口、ACL、注册表或驱动变更；数据库操作、模型、外部 API、Gold/Vault。
- **启动前置**：先核验本地 Git 工作区、Windows/JDK/Git/Maven Wrapper 状态。构建及运行另行取得负责人明确授权。
