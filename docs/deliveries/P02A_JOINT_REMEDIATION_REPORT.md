# P02a 联合整改｜PR #9 独立验收准备报告

[Codex Plus/后端整改与验证] [P02a Joint / PR #9] [083a64543b16fdabc6b6fbe1243a82b0561e75a3]

## 基线、目标与依赖

PR #9 远端接手基线 `083a64543b16fdabc6b6fbe1243a82b0561e75a3`，Base `2483115dad6601e5011f3aa28a755b8bc6640a42`。工作树接手时无未提交改动。GitHub discussion 与正式 review 列表均无 PR #9 独立审查记录，因此本轮以任务书列出的缺口为整改输入，未将任务书当成平台审批。目标是完成可离线实现和验证的部分，为需要授权的运行验收提供证据入口。保留历史交付和 PR #9 Draft。

逻辑提交为 `a09b3e2cdbeb657ea4c3775b484056903818eb65`（A-04 来源绑定和向量）及 `1231dba28d84709d2cd2754839109e7cdf97caa5`（权限读取、Raw、闭包候选与离线 runner）。最终证据和报告提交以 [PR #9](https://github.com/zoujunh/OA-Knowledge-Lab/pull/9) 的交接 SHA 为准，避免报告自引用。A-01 与迁移的旧测试结果保留为历史，最新状态使用本轮原始记录。 [WP-02](../design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md) · [WP-03](../contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md) · [WP-04](../design/P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.2-R1.md) · [WP-05](../design/P01_MODEL_RUNTIME_JCS_SPEC_V0.2.md) · [WP-06](../design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.4.md) · [WP-07](../tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md) · [WP-08](../acceptance/P01_IMPLEMENTATION_TEST_MATRIX_V0.2.md)

```mermaid
flowchart LR
    A01["A-01 骨架"] --> DB["A-02.1 迁移"]
    A01 --> JCS["A-04 字节与 JCS"]
    DB --> CP["A-02.2 共享控制面"]
    DB --> AUTH["A-03.1 只读权限"]
    DB --> RAW["A-05.1 Raw"]
    AUTH --> RAW
    JCS --> RAW
    CP --> B["B-01 权威闭包"]
    AUTH --> B
    JCS --> B
    RAW --> B
    CP --> WRITE["A-03.2 权限写"]
    AUTH --> WRITE
    B --> WRITE
```

节点的入边按 WP-07 §8.1 均是 AND。A-04 的持久化另等 A-02.1，其离线编译和测试可单独推进。B-01 第一层的非空 fixture 另需 §4.5 专项授权。A-03.2 还需对应的 WP-04 配置和写入授权。

## 已实现、已运行与未完成

| 范围 | 审查发现与实际更改 | 当前可验证结果 | 剩余阻塞 |
| --- | --- | --- | --- |
| A-02.1 | 九份 SQL 闭包原已实现；本轮对账 56 领域 + 7 辅助、129 FK（59 复合）、父键、四个生成列及约束顺序。现有 `LabVerifiedConnections` 源码逐条连接核验指纹和来源，无实际物理来源接线。 | 两组静态断言通过；连接身份仅替身回归。 | G0-06、真实实例/连接/迁移验收、字典及失败恢复。 |
| A-02.2 | 审核 Record→Attempt→Guard、事务 Outcome/Outbox、恢复权威读回和库锁全序的现成路径；保留历史实现。两种独立持久化职责仍分离，表 56 的 event_key UK 和 hash 是发送端。 | 离线回归涵盖 ControlPlane、JdbcControlStore、LockPlan、OutboxDelivery、LabVerifiedConnections 既有测试。 | 真实事务、双连接、死锁、未知提交、RACE-15-D、P1-02 接收端过程中不曾有安全既有落点。保持外发关闭。 |
| A-04 | 既有严格 UTF-8/文法/标量、重复键、词法数值和 JCS 主路径保留。补齐 profile 身份漂移或空验证封装的 INPUT_SOURCE_MISMATCH，追加 Appendix B、五类冻结 Manifest 形状、HASH/字段/排序负例和摘要依赖链。Node 从只测正例升级为独立词法对象解析；Python 实现独立对象 pair hooks 和序列化。 | Java、Node、Python 同一 41 条向量全部通过；16 正例逐例核对 UTF-8/HEX/SHA-256，25 负例核对分类与无输出，另核 8 条依赖链接及 Build entry 摘要。JUnit 额外预算、快照、拒绝等覆盖独立执行。 | fixture Profile 仅覆盖合成结构，未安装生产 Profile。D-17、输入预算、完整领域字段和真实资源验证待批准。 |
| A-03.1 | 新增 `ReadAuthorization`。校验可信主体、资源、Policy/Mapping Guard 与版本 hash、主体绑定的同域 membership；能力从已提供权威规则派生。metadata、operation 与正文判断分立。 | 离线正/反、禁用、同名跨域和错主体替身通过。没有预授角色或接 HTTP。 | A-02.1、G0-06、WP-04/G0-09、共享 Guard 的真实读取和活跃 ACL/Binding 的同事务证明。 |
| A-05.1 | `RawContentIdentity` 原有独立双摘要与防御复制保留，新增 `AuthorizedRawReader` 的未接线端口。先验证授权、Root/DV/namespace/stable key/normalization/摘要形状，分别按受权 opaque locator 读 Raw 与 Canonical，验证双摘要和 UTF-8，交付前重读权限和引用。 | 验证无权时零字节读取、双存储选择及复用缓冲防护、撤销和换绑后拒绝。 | 可信 Authority、持共享 Guard 的最终响应边界、对象存储、获准 normalization 与真实字节出处未接线；依赖 A-02.1/A-03.1/A-04。 |
| B-01 | 新增 `DependencyRevalidation` 纯校验：以 Snapshot 为权威，Entry/Ref 按稳定元组做双向全集核验，合并旧新成员，发现同主题但依赖元组变化时拒绝。保留非空 fixture 规格。 | 离线共享来源两主题、无关第三主题排除、缺失/重复/额外/错绑拒绝。 | 无真实权威查询或写入，无法证明枚举穷尽、父 FK/Scope、双指针、Availability 和 Audit/Outbox 同一事务。B-08 不承担同步失效。 |
| A-03.2 | 预备完整闭包和全量预期代次 CAS 复核，任何 topic 缺失或不一致都在写前终止。 | 替身测试覆盖单主题 CAS 失配、闭包/同主题成员变化、无部分接受。 | 权限撤销、跨域锁和整笔回滚还须 A-02.2、A-03.1、B-01、权限配置和真实事务；写 API 关闭。 |

[非空共享来源和锁顺序设计](../reviews/P02A_A03_DEPENDENCY_ACCEPTANCE_PREPARATION.md) · [本轮统一矩阵、命令、时间、逐例和原始输出](../../experiments/evidence/p02a-joint/OFFLINE_REGRESSION.md) · [未决清单](P02A_A03_OPEN_ISSUES.md)

## A-02.1 真实迁移准备

1. G0-06 明确批准实际 MySQL 8.4 Lab 实例身份、受控指纹、运行及迁移账号、目标 schema、连接窗口、允许语句和清理范围。依据 WP-06 §8.4 每条物理连接独立核对 UUID、版本、端口、目录、schema、用户、origin、时区/SQL mode/隔离级别与编码；重连重新验证；失败关闭连接。
2. 初次迁移前留存获准目标为空、旧实例和正式 OA 隔离、迁移文件摘要和顺序、当前会话及隔离／权限证据。依次 DB-00～05 后 FK-01～03。只有父 PK/UK 全部建立再挂 FK，按非循环、基础循环至最后可空指针顺序。约束始终开启。
3. 每条 DDL 记录固定文件、语句定位、执行结果和对象。结束通过独立鉴证会话核对 63 表、129 FK、字段与索引列序、生成列/CHECK、确切父 UK、RESTRICT、存储页/行格式及排序规则。失败停止写入，记录已建对象与字典。DDL 隐式提交意味着不可承诺批次回滚或盲目重跑。根据获批快照和账本对账后另选隔离新 schema 或批准的续跑/清理流程。
4. A-02.2 运行验证取两物理连接与独立观察者/读回者。用 barrier 构造锁等待/失败和回滚，观察旧事务真正释放 Record，再按 Record→Attempt 重验。RACE-11/15/15-D 取证须有相应业务、成功审计和 Outbox 同事务或零残留；发送 Lease 之外另核验证接收端事务。不以 sleep、替身或结构对账代替。

## D-17 依赖与制品核验

- WP-05 固定的第三方候选为 `io.github.erdtman:java-json-canonicalization:1.1`。固定上游 POM 及许可证公开为 Apache-2.0。POM 直接依赖只有 JUnit 4.12 test scope，当前所见没有声明运行直依赖，不能代替有效依赖树。公开发布页列 1.1，发布记录及插件年龄需要维护承诺。固定 POM 可见 source 2.2.1、javadoc 2.9.1、nexus-staging 1.6.7、GPG 1.6，Java 8 编译目标。本轮未执行这些插件。 [固定上游 POM](https://raw.githubusercontent.com/erdtman/java-json-canonicalization/535ab0075405f6aafb96a4197f943838130666d3/pom.xml) · [许可证](https://raw.githubusercontent.com/erdtman/java-json-canonicalization/535ab0075405f6aafb96a4197f943838130666d3/LICENSE) · [Maven Central](https://central.sonatype.com/artifact/io.github.erdtman/java-json-canonicalization)
- WP-05 已记录候选解析器的 null 重复键和提前 Double 转化风险。当前主机现有缓存没有该候选发行 JAR，未获取依赖。源码到官方发布二进制的摘要、签名、有效依赖树、复现构建和 SBOM 仍缺，D-17 不通过。后续需以批准制品核验 SHA-256/签名，记录构建入口、传递依赖、维护渠道、漏洞状态和许可证/SBOM 责任。 [WP-05 §7.4.1](../design/P01_MODEL_RUNTIME_JCS_SPEC_V0.2.md)
- 替代提案为当前项目内置的离线实现，沿用已有 Jackson 流式解析和 JDK，无新增 POM 依赖。独立审查应重点复核数字序列化、生产 Profile、恶意输入预算和依赖树；待负责人批准，当前没有生产接线。 [RFC 8785](https://www.rfc-editor.org/rfc/rfc8785.html)

## 验证状态与风险

| 状态 | 判定 |
| --- | --- |
| Implemented | A-04 离线源码已实现；A-03.1、A-05.1、B-01/A-03.2 仅列明上述隔离能力。真实 DB 权威链、权限写和事务闭包未实现。 |
| Built | 已用现成 Java 17 直接编译 content/readiness/persistence 到临时目录。完整 Maven、应用打包和运行未执行。 |
| Tested | 101 项 JUnit、Node 41、Python 41 和两组迁移静态断言真实通过。替身不等同真实 MySQL。 |
| Independently Reviewed | 待 ChatGPT 对固定提交复审。 |
| Owner Accepted | 待负责人正式验收。 |

**风险分级。** 未在本轮执行范围发现新 P0/P1。已有 P1-02、真实实例/迁移和真实权威写闭包仍是启用阻塞。新记录的 P2 验证缺口是三语言共同向量覆盖的是单一失败和给定形状，尚未证明复合错误的优先级、数字宇宙的全覆盖及生产级预算。续测不改变冻结公开错误码。R1 微秒精度维持负责人接受的残余风险，未改 A-02。O01/F-06/O09 若需改变冻结语义仍应由负责人做版本化决策。当前无需修改既有规格即可继续离线复审。

下一步先做独立复审，再按 G0-05 取得正式构建/打包范围，按 G0-06 完成 A-02.1 并具备真实事务条件，完成 D-17/适用 G0-09；再顺序接入 A-03.1、A-05.1、B-01 的非空 fixture 和 A-03.2。Gold/Vault、外发与正式 OA 继续隔离。Draft 已具备源码复审条件，验收尚不成立。

## 修改范围

- A-04 内容源码 `StrictJsonPrevalidator.java`、`JcsCanonicalizer.java`。
- Readiness `ReadAuthorization.java`、`AuthorizedRawReader.java`、`DependencyRevalidation.java`。
- 测试 `JcsContentIdentityTest.java`、`ReadinessTest.java`、`jcs-golden-vectors.json`、`run-java-offline.ps1`、`verify-golden-vectors.mjs`、`verify-golden-vectors.py`。
- 正式交付 `P02A_JOINT_REMEDIATION_REPORT.md`、`P02A_A03_OPEN_ISSUES.md`、`PROJECT_STATUS.md` 和原始证据 `OFFLINE_REGRESSION.md`。基线没有 `docs/WORK_LOG.md`。
