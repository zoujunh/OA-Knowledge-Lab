# P02a / L-033｜A-04 独立审查整改交付

[Codex / 实施与开发方复验] [L-033 A-04 R01–R05] [a9f5d35400b58437cf750461536bbf744c4f456d]

基线为 Draft PR #15 的 `15b827d56a029fc00ef97e10d92f964b8d617662`，前轮复验源码为 `abec454626b35140545222f0534991e6b9e88ddc`。本次是开发方整改与回归，待 ChatGPT（03）独立复审。A-04 仍未验收、P02-D07 保持 OPEN、D-17 待签收。A-03.1 继续 BLOCKED。

## 整改结果

| 项目 | 状态 | 证据与适用范围 |
|---|---|---|
| R01 正式 Profile | PASS（开发方已执行向量） | Java 走现有正式候选入口。Node 与 Python 各自解析及校验，以共享的冻结形状说明作为测试数据，分别执行关系检查及参考 JCS。53 条正式 Profile 样例覆盖六类对象的正例、闭合字段、类型、nullable、枚举、整数、排序、唯一性及字节内关系。新增非空 Claim、carried-forward Scope、Source 和 Build 四级摘要链与 Topic no-op。 |
| R02 首错 | PASS（已列矩阵） | 34 条 PVAL 子场景、10 条混合错误及 1 条合成数值域负例，覆盖 PVAL-01～17 和 16 个拒绝类别。每个拒绝行只记录向量 ID 与唯一类别。历史 41 条向量保持原 Blob，另有 2 条既有补充向量逐项对账。 |
| R03 数值及参考制品 | PASS | 正式入口要求 41,058 个唯一位型和原始 TSV SHA-256；任意缺失、替换、重复或缩水都会改变预先固定的摘要并拒绝。Java 逐条执行，Node 重新生成位型并与 npm 和固定 Python 参考逐条比较。 |
| R04 压力 | PASS（实测范围） | 保留精确预算和上界加一；新增 5 组并发 3 路压力。日志记录逐组输入和输出字节、耗时、采样堆使用、并发数、状态及输出摘要。 |
| R05 D-17 | PASS（制品、清单及已执行检查）；BLOCKED（最终签收） | 执行 Maven 依赖树及构建插件解析，打包 32 个运行及插件注入 JAR 均与 Maven Central 的字节 SHA-256 一致。86 个去重版本匹配公告有索引，按调用路径核对重点公告并保留残余风险。 |
| INT-R01 适用项 | PASS（当前分支回归）；NOT RUN（跨阶段） | 现有只读框架、测试及冻结迁移未改动。未合入 PR #13 业务实现，未执行正式 Policy/ACL 解码、数据库、角色权限或下游集成。 |

## 实现说明

- Java 的 Jackson 流式解析会在返回字段名之前预读值，无法稳定满足 WP-05 §7.4 对重复键、无效键和后续坏值的首错顺序。本次保留 `StrictJsonPrevalidator` 的公共产物及内容身份，用有界扫描按出现顺序构建封存树。保留严格 UTF-8、预算、原始数字词法和 Profile 精确整数语义。实际候选容器预算 64，扫描与渲染均受该边界约束；构建依赖及既有 Web Jackson 路径保持原状。请独立复审核对这一实现调整与 WP-05 候选技术说明的关系。
- Python 改用独立、顺序的容器扫描和 CPython 字符串解码。移除先扫全文件深度、object_pairs_hook 事后查重复和值后验遍历，避免把晚出现的失败提前。Node 明确逐 token 地完成文法及预算检查，再核验 Unicode 和键集合。原来长转义串的正则路径改为顺序断词。
- Java 序列化遍历受限深度的封存树，省去宽容器的额外常驻待处理队列。反复出现的复杂数字由每次渲染内至多 1,024 项的缓存复用格式化结果。原输出字节未变，固定数值与全部旧 JCS 正例均复跑。
- 历史 `MAN-SOURCE` 的合成形状与摘要通过，正式 v3 入口按预期拒绝。后者要求 validated partial_amends 有对应 scope 引用。保留历史原件和两次不同 Profile 的原始结果。

## 验证边界

Claim offset、条目计数、局部文档/范围关系、快照投影和根摘要都可在当前字节内复核。已构造的摘要链验证合成对象能互相引用各自规范字节摘要。下游仍需核验文档/证据锚点存在与版本、权限及当前映射、review event 和 attestation 的真实性，以及模型文件、模板、tokenizer、期望部署配置与实际加载内容。F32-01～19、Embedding、实际模型启用和真库均为 NOT RUN，本轮没有扩展 A-04 的范围。

## 交付入口

- 开发复验入口为 `scripts/l033-a04-acceptance.ps1`。它核验批准的 Node/npm/Python 可执行入口、包、参考源码与版本，生成有固定摘要的数值 TSV，再运行 Maven clean verify 并合并三端原始结果。普通开发构建明确跳过需外部固定语料或专门压力运行的用例。
- 固定复验源码全量 Maven **161 项通过、0 失败、0 错误、0 跳过**。Java、Node、Python 逐项相同 **141 条**，其中 53 条正式 Profile、45 条 PVAL／组合／合成域、43 条历史和既有补充；Node/Python 还执行了两条历史入口的 ModelRuntime 字节冒烟。 [完整矩阵](../../experiments/evidence/p02a-a04-a031-execution/a04-remediation/WP05_MATRIX.md) · [三端逐项结果](../../experiments/evidence/p02a-a04-a031-execution/a04-remediation/three-language-results.jsonl) · [Maven 日志](../../experiments/evidence/p02a-a04-a031-execution/a04-remediation/maven-clean-verify.log)
- 模型、真实业务数据、冻结 schema、历史证据、PR #13/#14 及 main 保持保护。静态和动态证据只对应 PR #15 当前分支。 [供应链评估](../../experiments/evidence/p02a-a04-a031-execution/a04-remediation/D17.md)
