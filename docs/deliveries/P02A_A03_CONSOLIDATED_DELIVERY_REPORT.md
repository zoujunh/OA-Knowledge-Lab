# P02a / A-03｜集中开发与依赖闭环交付

[Codex Plus/后端开发与交付] [P02a / A-03 集中批次] [2483115dad6601e5011f3aa28a755b8bc6640a42]

**交付范围：A-04 离线候选源码，A-05.1 隔离双字节校验，以及四项前置未闭合任务的验收准备。** 本批次从 PR #8 的实时远端 HEAD `2483115dad6601e5011f3aa28a755b8bc6640a42` 创建，目标分支 `feat/p02a-a03-consolidated`。最终 Commit 由 Draft PR 和交付回读记录固定。未改动 PR #6/#7/#8、A-02 源码、迁移、POM、冻结规格或决策原件。 [PR #8 最新独立复审](https://github.com/zoujunh/OA-Knowledge-Lab/pull/8#issuecomment-7516485187)

## 五项交付状态

| 任务 | 当前交付 | 正式实施或启用门禁 |
| --- | --- | --- |
| A-03.1 | **验收准备完成**。定义权威只读链及 Principal/Capability、默认拒绝、跨域、admin、撤销后复查用例。 | A-02.1 真实连接身份、63 表/129 FK 与迁移验收尚欠。G0-06/G0-09 适用；未接角色映射或保护入口。 |
| A-04 | **离线候选源码与向量已交付**。严格 JSON 预验证、不可变绑定、JCS 候选序列化、SHA-256、JUnit 源码与独立正例 oracle。 | Java 编译/JUnit、完整 RFC/跨语言、正式冻结 Profile、WP-05 D-17、资源预算仍待批准和实证。真实持久化还需要 A-02.1/G0-06。 |
| A-05.1 | **隔离候选与接线准备**。实现 Root/DV/namespace/normalization 及 Raw/Canonical 独立摘要与字节快照校验。 | 等 A-02.1、A-03.1、A-04；未实现仓储、真实读权限或对象存储，未给 B-01 提供可验收的正式前置。A-05.2 未启动。 |
| B-01 | **仅规格与测试设计**。非空共享来源 fixture、两个域、三个主题、根与成员历史、差集、锁后复查和同步失效证据要求。 | 等 A-02.2、A-03.1、A-04、A-05.1 和 WP-07 §4.5 的单独 Lab/fixture 专项批准。未装载、未实现权威闭包。 |
| A-03.2 | **仅验收准备**。规划跨域 Guard、完整前后依赖、多主题 CAS、同步失效、无关主题不变、审计与 Outbox 原子。 | 等 A-02.2、A-03.1、B-01 第一层与 WP-04 具体批准。权限写入口保持关闭。 |

[依赖、fixture 和验收设计](../reviews/P02A_A03_DEPENDENCY_ACCEPTANCE_PREPARATION.md) · [本批未决事项](P02A_A03_OPEN_ISSUES.md)

## 源码与测试证据

- A-04 拷贝字节后再拒绝 BOM/坏 UTF-8。以项目已有 Jackson streaming API 保留数字词法，并逐对象验证解码后的属性名和 Unicode。Profile 校验绑定 ID、版本、配置摘要及私有解析树。精确整数检查以有限系数和净十进制指数处理，不扩张巨大指数；常规数值转有限 binary64。JCS 候选处理 UTF-16 键序、数组顺序、字符串转义和 binary64 近邻最短回转。未更换或新增依赖，未注册生产 Profile/Bean、POM 或控制器。 [预验证器](../../backend/src/main/java/com/oaknowledgelab/backend/content/StrictJsonPrevalidator.java) · [JCS 候选](../../backend/src/main/java/com/oaknowledgelab/backend/content/JcsCanonicalizer.java) · [SHA-256](../../backend/src/main/java/com/oaknowledgelab/backend/content/ContentSha256.java) · [RFC 8785](https://www.rfc-editor.org/rfc/rfc8785.html)
- A-05.1 候选仅校验调用方提供且已授权的内容快照、归属与两个摘要。Canonical 流严格验 UTF-8，Raw 保持原始字节。该部件没有存储或授权接线，不代替批准的 normalization、内容出处和实际两份存储引用。 [Raw 隔离候选](../../backend/src/main/java/com/oaknowledgelab/backend/content/RawContentIdentity.java)
- JUnit 源码覆盖 22 条向量、输入快照与 profile 绑定、隔离预算、双字节互换/损坏和跨 namespace/版本。另有规格级用例覆盖权限正反向、跨域、撤销、Manifest 双向依赖、多个主题、无关主题、CAS 与全回滚及适用 W/RACE。 [A-04 测试](../../backend/src/test/java/com/oaknowledgelab/backend/content/JcsContentIdentityTest.java) · [Raw 测试](../../backend/src/test/java/com/oaknowledgelab/backend/content/RawContentIdentityTest.java) · [向量](../../backend/src/test/resources/a04/jcs-golden-vectors.json)

| 检查 | 实际记录 |
| --- | --- |
| `node backend/src/test/a04/verify-golden-vectors.mjs` | Exit 0。22 条中 6 条正例的 canonical UTF-8 和 SHA-256 由 Node ECMAScript 独立复算；16 条负例仅对账输入与预期类别，未执行 Java 拒绝路径。 |
| PowerShell / .NET `UTF8.GetBytes`、`SHA256.HashData` | Exit 0。独立重算 6 条正例预期 UTF-8 与摘要，同 fixture 一致；没有以它验证数值序列化器。 |
| `git diff --check` 与冻结路径比对 | 已执行。POM、A-02 源码、九份 SQL、P01-02 及 WP-02～WP-09 无变更。 |
| Maven/Wrapper、Java 编译、JUnit、三语言全向量、真实 HTTP/MySQL/DDL/DML/并发/W/RACE | **Not Run**。没有工具链安装、依赖下载、模型调用、外部副作用或真实数据装载；G0-05/G0-06/G0-07/G0-08/G0-09 按原门禁。 |

[可重跑的正例 oracle](../../backend/src/test/a04/verify-golden-vectors.mjs)

## 下一阶段

先分开取得 A-02.1 真实迁移与连接身份验收、A-04 构建/向量与 D-17/预算批准、WP-04 相应角色与能力决定。之后接 A-03.1、A-05.1。B-01 还须等待 A-02.2，并在获批 fixture 上证明非空共享来源的权威事务闭包。A-03.2 最后依赖 B-01 组件验收和自身写入许可。PR #8 的 R1 微秒精度缺陷按本轮负责人意见接受风险；P1-02 接收端持久化去重及外发禁用仍单列阻塞。正式状态由 ChatGPT 独立复审及负责人验收决定。

[WP-07 顺序与门禁](../tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md) · [WP-05 严格校验、D-17 与三语言向量](../design/P01_MODEL_RUNTIME_JCS_SPEC_V0.2.md) · [WP-08 验收矩阵](../acceptance/P01_IMPLEMENTATION_TEST_MATRIX_V0.2.md)
