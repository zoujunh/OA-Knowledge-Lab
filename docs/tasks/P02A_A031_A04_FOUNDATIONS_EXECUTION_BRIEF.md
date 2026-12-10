# P02a 下一阶段执行任务书｜A-03.1 + A-04（分项）

- 日期：2026-12-10
- 仓库：`zoujunh/OA-Knowledge-Lab`
- 执行分支：`p02/a03-1-a04-foundations-20261210`
- 分支基线：`bd6d1e5349d7a6d4084e4c2a31a61fc159ee3181`（A-02.1 已验收基线）
- 上一阶段验收：A-02.2 固定 HEAD `1c2c018ba608cf16b11b6a662be9957466648656`，L-034 OWNER_ACCEPTED；PR #13 保持 Draft/Open，未合并。
- 授权依据：持续有效的 L-025、L-033 D01～D06；任务顺序与 AND 依赖以 WP-07 V0.3-R2 §7.1、§8.1、§8.2 为准。
- 责任：Codex Plus 唯一负责后端源码/数据库实现/自动化测试；ChatGPT（03）独立审查；负责人最终验收。

## 1. 本批目标

并行推进 A-03.1 与 A-04 中已满足依赖、且不触及未决决策的分项。必须分开报告两个任务的实现、构建、测试、数据库和验收状态。

## 2. A-03.1｜Principal / Guard / Capability 只读基础

允许：
- 按 P01-02 冻结契约、WP-02 物理模型、WP-03 API 矩阵和 WP-04 候选规格，实现只读基础模型/读取端口/Guard 检查。
- 在隔离 Lab 和受控合成 fixture 上验证读取、身份绑定、Guard 读取及拒绝路径。
- 补充单元/集成测试，验证缺失、版本/hash 不匹配、身份不一致时 fail-closed。

禁止：
- 不得实施 A-03.2 的 Policy/ACL/PrincipalMapping 权威写路径。
- 不得创建、修改或删除 AccessScopeBinding、PolicyBinding、PolicyVersion、PolicyDefinition、PrincipalMappingDomain 等权威数据。
- 不得创建独立 CapabilityGrant 表，不得新增 capability 标识/API/字段/角色或部门枚举。
- 不得把 WP-04 候选角色映射当作负责人已批准的授权方案；未裁定角色/capability 保持不授予。
- 不得开放 API-01～API-21 中受门禁阻断的业务写入口。

## 3. A-04｜JCS / Hash / 内容身份

允许：
- 实现严格原始字节快照、BOM 拒绝、严格 UTF-8、RFC 8259 完整输入检查、重复键/Unicode/数字词法/安全整数/Schema 预验证的分层组件。
- 使用 JDK `MessageDigest` / `HexFormat` 实现 SHA-256 字节摘要，严格区分原始文件字节 hash、规范化文本 hash、Manifest hash、vector bytes hash 和 Git Object ID。
- 按冻结 P01-02 Schema 实现字段校验与数组排序准备；不得改变 Schema、数组键或 hash 依赖图。
- 对 JCS 实现进行候选库上游源码、许可证、维护状态、Maven 依赖树、构建插件、制品来源/完整性和 Golden Vector 全量验证；可提交候选对比和批准建议。

条件与禁止：
- WP-05 V0.2 R3 虽已作为规格交付验收，但其 JCS 库、依赖版本和预算并未获得最终技术选型批准。
- 不得将历史候选 `io.github.erdtman:java-json-canonicalization:1.1` 直接视为已批准；其已记录的重复键 null 漏判和 Double 数值路径必须由严格前置校验完全隔离，并重新核验发行制品与固定源码对应。
- 在具体 JCS 库/版本获批前，不得将候选适配器标记为生产冻结实现，不得把候选输出用于正式持久化 Manifest hash 或业务权威身份。
- 8 MiB 输入、64 深度、128 字节数字 token、1,048,576 字符串标量等 WP-05 候选预算均为 Pending；不得未经批准变成正式运行限制。
- A-04 持久化部分以 A-02.1 为依赖（已满足），但只允许在已验收 Lab schema 与权限边界内按既有 L-025/L-032 授权执行；任何新增 DDL、Schema 变更或权限扩张必须停止并单独裁定。
- 不得下载/运行模型，不得调用外部/付费 API。

## 4. 强制基线与保护

- 每次开工重新执行 G0-04：仓库、分支、HEAD、工作树、冻结 Blob、WP-02～WP-09 版本和本批文件范围核对。
- 本分支必须保持从 A-02.1 基线创建；不得把 PR #13 未合并代码 cherry-pick/merge 进来。A-02.2 的验收记录可引用，但代码依赖仍按 WP-07 明确 AND 关系处理。
- 保护 A-02.1 三个 schema、MySQL81、正式 OA 工程/数据库、P01-02 冻结文件、P01-03 数据集、Gold/Vault、main、PR #13/#14。
- 不得 force push、重写历史、删除分支、擅自合并 PR。
- 不得将设计完成写成实现，不得将测试源码写成测试通过，不得将开发者报告写成独立验收。

## 5. 交付要求

分别提供 A-03.1 与 A-04：
1. 目标/范围/冻结输入和依赖核验；
2. 实际修改文件与关键代码路径；
3. 数据库操作清单（如无连接/DDL/DML，明确写 0）；
4. 单元/集成/真实 MySQL 测试执行记录、命令、原始日志、通过/失败/跳过数量；
5. 角色/capability、JCS 依赖/预算等未决项清单；
6. Git 分支、提交 SHA、PR、工作树与回滚/停止点；
7. 已知风险、未完成项和下一步建议。

交付状态必须区分 IMPLEMENTED / BUILT / TESTED / INDEPENDENTLY_REVIEWED / OWNER_ACCEPTED。
