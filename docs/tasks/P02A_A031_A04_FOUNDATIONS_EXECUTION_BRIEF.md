# P02a 下一阶段执行任务书｜A-04 → A-03.1 → 集成

- 日期：2026-12-10
- 仓库：`zoujunh/OA-Knowledge-Lab`
- 执行分支：`p02/a03-1-a04-foundations-20261210`
- 分支起始基线：`bd6d1e5349d7a6d4084e4c2a31a61fc159ee3181`（A-02.1 已验收基线）
- 上一阶段验收：A-02.2 固定 HEAD `1c2c018ba608cf16b11b6a662be9957466648656`，负责人已按 L-032 限定范围验收，正式验收记录 L-034；PR #13 保持 Draft/Open，未合并。
- 决策依据：持续有效的 L-025、L-032、L-033 D01～D06、L-034；任务顺序和 AND 依赖以 WP-07 V0.3-R2 §7.1、§8.1、§8.2 为准。
- 职责：Codex Plus 主责后端源码、数据库实现及自动化测试；ChatGPT（03）独立审查；负责人唯一最终决策与验收人。Antigravity Pro 可协调和整理文档，不得擅自接管后端文件。
- **实施顺序：A-04 核心 → A-03.1 只读基础 → 集成回归。** 可并行进行只读资料核对、测试设计和环境准备，但不得把 A-03.1 正式实现排在 A-04 核心之前，除非负责人另行批准。

## 1. A-04｜严格 JSON、JCS、Hash 与内容身份（优先）

### 1.1 已批准选型和约束（L-033）

- 首选并保留现有 `StrictJsonPrevalidator`、`JcsCanonicalizer`、`ContentSha256`；不新增生产 JCS 第三方依赖。
- P02-D07 **尚未关闭**。只有完整实现、全量向量与三语言验证、独立复审、负责人确认后才可关闭。
- Lab 实施与验收候选预算已批准：原始输入 **8 MiB**、容器深度 **64**、数字词法 **128 字节**、单字符串 **1,048,576 Unicode scalar**。必须做精确边界、超限及资源压力实测；不得改变冻结 Schema。
- 三语言独立参考：Java 17；Node.js 24.24.0 + `canonicalize@5.1.0`；Python 3 的 `cyberphone/json-canonicalization` 固定 commit `32a48195b9b20fe67b1795e39e4509f14d860b45`。不得省略 Python；不得以常驻 Python 服务或模型替代。
- Node/npm 精确环境继承已验收 C-01 / L-031：独立便携 Node.js 24.24.0 LTS Windows x64、npm 11.21.3；不得替换全局 Node。
- L-033 接受 A031-R01～R04、A04-R01～R03、INT-R01 共八项必要修订，须逐项映射到代码、测试与证据。

### 1.2 实施内容

1. 对入口原始字节做防御性快照；拒绝 UTF-8 BOM、非法 UTF-8、尾随垃圾及非完整 JSON。
2. 严格处理重复键（包括首值为 null、Unicode 转义等价键）、Unicode/unpaired surrogate、数字词法、非有限数、安全整数及冻结 Schema。
3. 先验证原始输入，再构造不可变/受控树；禁止让未验证的可变对象、getter、toJSON、Proxy 或外部对象进入 JCS。
4. 用 JDK `MessageDigest` / `HexFormat` 实现 SHA-256；严格区分 raw bytes hash、canonical UTF-8 hash、Manifest hash、vector bytes hash、Git Object ID。
5. 对冻结 `jcs-golden-vectors.json` 全部正例逐字节比对 canonical UTF-8 bytes / hex 与 SHA-256；全部负例验证拒绝类别及零持久化输出。
6. 完成 RFC 8785 Appendix B、五种冻结 Manifest Profile、ModelRuntimeIdentity v2、数值与 Unicode 边界。
7. 至少覆盖 `Double.MIN_VALUE`、`Double.MAX_VALUE`、`-0.0`、`1e+20/1e+21`、`10^-6/10^-7`、安全整数上限及相邻非安全整数等关键向量。
8. 三语言必须独立运行参考实现，不得共用待测 Java 预验证器；逐向量比较 canonical bytes、SHA-256 和拒绝分类。固定 Python commit 与 Node 包制品须核验来源、版本、摘要/完整性及运行环境。
9. 完成预算边界：8 MiB 正好通过、超 1 字节拒绝；64 层边界与 65 层拒绝；128 字节数字边界与 129 字节拒绝；字符串 scalar 预算边界与超限拒绝。记录峰值内存、耗时、并发/重复输入等压力结果。
10. 只有证据充分后才讨论 5 类冻结 Manifest Profile 与 ModelRuntimeIdentity v2 的生产装配；不得改变 P01-02 冻结 Schema、排序键、字段语义或 hash 依赖图。

### 1.3 A-04 禁止事项

- 不得新增生产 JCS 第三方依赖，除非另获负责人明确批准。
- 不得把 P02-D07 写成已关闭；不满足 RFC 向量或三语言字节级一致时必须停止。
- 不得使用 Python 常驻服务、模型、外部/付费 API。
- 不得用 Node/Python 结果替代 Java 实现，也不得只比较反序列化对象。
- 不得擅改冻结 Schema、Manifest、数组排序键、hash 依赖关系或历史 Golden Vector 原件。
- 不得把测试夹具结果冒充生产 Profile 已启用。

## 2. A-03.1｜Principal / Guard / Capability / Policy-ACL 只读基础（A-04 核心后）

### 2.1 允许实施

- 按 P01-02 冻结契约、WP-02 物理模型、WP-03 API 矩阵、WP-04 候选规格，实现通用 Principal、Guard、Capability、Policy/ACL 的只读加载与评估。
- 实现 `JdbcReadOnlyAuthorityRepository`、`PolicyAclSnapshotDecoder` 及 WP-03 HTTP 状态映射桥接；复用已验收连接身份/会话门禁。
- 按严格顺序加载所需的 Principal、Membership、PrincipalMapping Guard/Domain/Dependency、Policy Guard/Version/Definition、AccessScope/Member/Binding、ACL Version、Policy Binding 等既有表。
- 对 Guard/快照先核验 SHA-256，再使用严格 JSON/JCS 解码；缺失、身份错配、版本/hash 不一致、权限不足或数据不完整均 fail-closed。
- 在隔离 Lab schema、合成 fixture、最小 SELECT 权限账号下做真实只读验证；每条物理连接都核验 UUID、TLS、Schema、SQL mode、会话属性及实际权限。
- 只读授权结果需保持 `ALLOW`、`PRINCIPAL_REQUIRED`、`NOT_VISIBLE`、`DENIED`、`AUTHORITY_UNAVAILABLE` 等既有语义，不自行发明新的业务权限语义。

### 2.2 禁止实施

- 不得实施 A-03.2 的 Policy/ACL/PrincipalMapping 权威写路径。
- 不得创建、修改或删除 `AccessScopeBinding`、`PolicyBinding`、`PolicyVersion`、`PolicyDefinition`、`PrincipalMappingDomain` 等权威数据。
- 不得创建独立 CapabilityGrant 表，不得新增 capability 标识/API/字段/角色/部门枚举。
- 不得把 WP-04 候选角色映射当成已批准方案；WP-04 D01A～D08 未决项保持不授予。
- 不得开放 API-01～API-21 中受门禁阻断的业务写入口。
- 不得新增 DDL。若既有冻结表无法满足只读加载且必须改变 schema，停止并提交负责人决策。

## 3. 集成与验收

A-04 核心完成后，再集中推进 A-03.1；随后执行集成回归，确认 JCS/Hash 结果能安全支撑只读 Guard/Policy/ACL 解码，且不会改变冻结 API/Schema。

必须分别报告：
- A-04：IMPLEMENTED / BUILT / TESTED / INDEPENDENTLY_REVIEWED / OWNER_ACCEPTED。
- A-03.1：IMPLEMENTED / BUILT / TESTED / INDEPENDENTLY_REVIEWED / OWNER_ACCEPTED。
- 集成：接口兼容、只读事务、权限负向、身份漂移、并发读与 fail-closed 结果。

测试设计不等于测试执行；开发方测试不等于 ChatGPT 独立核验；独立复审不等于负责人验收。

## 4. 基线与安全边界

1. 每次开工重新执行 G0-04：核验仓库、分支、HEAD、工作树、冻结 Blob、WP-02～WP-09 版本和本批文件范围。
2. 本分支必须保持从 A-02.1 已验收基线 `bd6d1e5349d7a6d4084e4c2a31a61fc159ee3181` 创建；不得把 PR #13 未合并代码 cherry-pick/merge 进来。A-02.2 验收记录可引用，但不能把 PR #13 代码隐式引入。
3. 保护 A-02.1 三个 schema、MySQL81、正式 OA 工程/数据库、P01-02 冻结文件、P01-03 数据集、Gold/Vault、main、PR #13/#14。
4. 不得 force push、重写历史、删除分支、擅自合并 PR；不得 reset/clean 覆盖用户本地工作。
5. 不得泄露凭据，不得关闭 FK checks，不得扩大权限，不得访问未授权数据。
6. A-04 持久化只允许在既有获准 Lab schema/权限范围内；若需要新增 DDL、Schema 变更、权限扩张或接触正式 OA/MySQL81，立即停止对应路径并请求负责人单独批准。
7. Release、InputReference、正式 B-07/B-08、API-10、外部副作用、Gold/Vault、正式角色映射及权威写路径继续关闭。

## 5. 交付物

分别交付 A-04、A-03.1 和集成报告，至少包含：

1. 目标、范围、冻结输入、决策与依赖核验。
2. 实际修改文件、关键代码路径和代码审查自检。
3. 数据库连接/DDL/DML 清单；未执行必须明确记 0 / NOT RUN。
4. 单测、集成、真实 MySQL 测试的命令、原始日志、环境身份、通过/失败/跳过数量。
5. Golden Vector 全量对账、Java/Node/Python 精确版本、Python 固定 commit、制品摘要与逐向量结果。
6. 预算边界与资源压力证据。
7. A-03.1 最小 SELECT 权限、逐物理连接身份、Guard/Policy/ACL 只读与拒绝路径证据。
8. 未决事项：WP-04 角色映射、P02-D07 关闭条件、生产 Profile 启用门禁、其他依赖。
9. Git 分支、commit SHA、PR、工作树状态、证据 SHA-256 清单及安全停止点。
10. 风险、未完成事项和下一步建议。

**完成本任务书不代表自动合并 PR #15，也不代表下游 A-03.2、A-05.1、B-01 或正式 B-07/B-08 已开放。**
