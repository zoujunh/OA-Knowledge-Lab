# P02 / M1 基础设施集成交付

[Codex Plus / M1 实施与验证] [P02 / M1] [2552974a123fdcd8661d198e2f2be5de27304271]

**M1 IMPLEMENTATION PARTIAL · JOINT LIVE DB VERIFICATION BLOCKED**

负责人已在本轮授权 V1.1 的 D-M1-01～D-M1-04。正式验收仍待独立复核及负责人决定。

| 核验 | 结果 |
|---|---|
| G0-04 | PASS。PR #13、PR #15、L-039 和 V1.1 的远端引用均匹配固定 SHA。 |
| Git 集成 | PASS。以 PR #13 为起点，依次合并 PR #15、L-039、V1.1。三份管理文档冲突已处理，L-001～L-039 共 39 条。L-039 的 6 个归档 Blob 与固定来源一致。 |
| 代码适配 | PARTIAL。增加 M1 测试范围适配器和显式实库入口。四个池分别服务于控制面、Inbox、权威读取和独立复核。修补历史脚本的 OriginEvidence 签名及指纹格式。 |
| Maven clean verify | PASS。202 项登记，执行 170 项通过，32 项旧库或专项入口按各自门禁跳过，零错误、零失败。测试代码 SHA 为 `262c561219678a6da53954a19f93871205aec6dd`。后续提交仅修订外部启动器，已单独编译。 |
| A-04 / Policy ACL | PASS。141 条 A-04、24 条 Policy/ACL 三语言一致。Java、Node、Python 对账 41,058 个固定有限 binary64 位型。 |
| MySQL84Lab 门禁、迁移与字典 | PASS。固定实例指纹、TLS、20 字段会话身份以及空目标和账号碰撞门禁通过。10 份迁移均执行，64 表、617 列、129 FK、229 CHECK，字典零差异。 |
| 联合实库程序 | FAIL（启动）。子 JVM 加载 JdbcTransactionalInbox.Domain 时发生 NoClassDefFoundError。Maven clean 与初版启动器共用 target，启动时应用类不可用。没有联合用例完成，运行计数 0。 |
| 修复验证 | PASS（静态与编译）。外部工具将应用、测试和窗口类复制或编译到独立目录，并在建库前验证生产类来源及联合入口。修订入口未启动新实库试验。 |
| 联合锁序、撤销、控制面、Outbox、Inbox | NOT RUN。首次子进程没有进入测试。完整应用效果链所需 fixture 权限另有缺口。 |
| 数据、账号收口 | PASS。原窗口 observer 逐表验证 64 表零行并对 7 个临时账号撤权、锁定，7 个临时账号登录均返回 3118。收口后的独立只读审计再次检查 64 表零行，7 个账号均锁定且只显示 USAGE。 |

## 联合测试剩余范围

1. 重新执行隔离后的联合入口，获取用例完成计数。首次试验已经结束，7 个账号处于锁定状态。V1.1 将实库变更限定在单次受控窗口，初建入口对既有目标拒绝接管。
2. 完成 A-02.2 锁超时、A-03.1 C2 撤销与 C3 物理锁序、跨模块真实锁图和等待边。当前联合入口已编写事务并行、两池会话状态、重复 stale 收件及物理约束用例，但这些用例没有实库结果。
3. 完整 L-028 接线需要落实真实发布夹具。当前授权逐表列表没有 `wiki_page` 或 `wiki_build` 写权。冻结 `fk_40_1` 要求 search_index_generation 的父 wiki_build，冻结 `fk_34_1` 要求其父 wiki_page。空库内该发布前置依赖无法通过现有写方授权生成。现有入口中的 PolicyGuard stale 收件只覆盖收件端持久去重的一部分。
4. PR #14 仍独立。A-03.2、A-05.1、正式发布和 M1 最终验收维持各自门禁。

## 证据

- [原始 Maven 日志](../../experiments/evidence/p02-m1-execution/maven-clean-verify.log)
- [A-04 对账](../../experiments/evidence/p02-m1-execution/three-language-results.jsonl) · [Policy/ACL 对账](../../experiments/evidence/p02-m1-execution/policy-acl-three-language.jsonl) · [数值比较](../../experiments/evidence/p02-m1-execution/numeric-run.log)
- [64 表物理字典](../../experiments/evidence/p02-m1-execution/dictionary.json) · [差异报告](../../experiments/evidence/p02-m1-execution/diff.json)
- [联合启动失败日志](../../experiments/evidence/p02-m1-execution/joint-startup-failure.log) · [收口后只读审计](../../experiments/evidence/p02-m1-execution/post-window-audit.log)
- [迁移 Blob](../../experiments/evidence/p02-m1-execution/migration-blobs.tsv) · [L-039 冻结 Blob](../../experiments/evidence/p02-m1-execution/l039-blobs.tsv) · [受保护引用](../../experiments/evidence/p02-m1-execution/protected-refs-before.tsv) · [证据摘要](../../experiments/evidence/p02-m1-execution/SHA256SUMS.txt)
