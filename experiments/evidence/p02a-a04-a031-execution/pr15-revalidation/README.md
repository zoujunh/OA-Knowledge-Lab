# L-033｜PR #15 GitHub 收口复验

[Codex / 整理与开发方复验] [L-033] [abec454626b35140545222f0534991e6b9e88ddc]

## G0-04 与交付差异

- 仓库为 `zoujunh/OA-Knowledge-Lab`，使用原隔离执行 worktree，整理前工作树干净。本地实施提交 `50bd2756e6844df99c3e9d32cbb9f69707e548cb` 的父提交和与远端的共同祖先均为 `ffad9529c95fc9eb2ae5afc6dceb828eff12d506`。原提交由本地分支 `codex/l033-original-50bd2756` 保留。
- PR #15 整理前远端 HEAD `0db037050b0622ffd51f7e412f68f54b449913ba` 的直接父提交为 `8ceed3cc6f96e5e92489e81b34f3d3246b8dcbcc`，间隔差异仅为 194 行的 `docs/handover/CHATGPT_03_HANDOVER_2026-12-10_L034.md`。从共同祖先起另有四个管理文件的 L-033/L-034 与任务书修订。
- 在远端 HEAD 的分离工作树中 cherry-pick 原提交，得到源码验证提交 `abec454626b35140545222f0534991e6b9e88ddc`。34 个交付路径中，33 个 Blob 与原提交完全相同，唯一共同路径 `docs/WORK_LOG.md` 保留远端修订和本地交付追加。交接文档、正式决策、项目状态、任务书保留远端 Blob，WP-02～WP-09 与有效规格索引一致。迁移、冻结契约、数据集及既有验收文件零差异。本轮无数据库连接或变更。 [冻结 Blob 核验](frozen-wp-blobs.txt)

## 整理后复验

使用 Java 17.0.12、Maven 3.9.9、Node 24.24.0、canonicalize 5.1.0、CPython 3.14.3 及固定 Python 参考提交 `32a48195b9b20fe67b1795e39e4509f14d860b45`。按顺序运行：

```powershell
& $node scripts/l033-compare-jcs-numbers.mjs $canonicalizeEntry $python $pythonSource $numericTsv
& $node scripts/l033-jcs-verify.mjs $canonicalizeEntry $python $pythonSource $fixtureJsonl
& $maven -o -f backend/pom.xml -B '-DargLine=-Xmx512m' "-Dl033.numericVectors=$numericTsv" clean verify
```

- Maven **159 通过、0 失败、0 错误、0 跳过**，含 Java 样例及参考数值逐项对比。完整日志脱敏本机工作路径并统一行尾。 [Maven 原始执行日志](maven-clean-verify.log)
- Node 和 Python 复跑参考脚本，**45 条样例与 41,058 个有限 binary64 位型**的输出摘要均与前轮一致。数值 TSV SHA-256 为 `755e7a7ee3e921e5a31569d4d4836d45e57fa00a478a01d645f220bfbef4da41`，逐样例 JSONL SHA-256 为 `75ee0d3008d7f4ecf76d326d874c0acf1850f19f14d66ed5d0d8acf48a180254`。 [数值执行日志](node-python-numeric-run.log) · [逐样例对账](node-python-fixtures.jsonl) · [同摘要数值 TSV](../binary64-reference.tsv.gz)
- 补归档前轮仍可恢复的失败原始输出。它们分别对应压力夹具转义问题、历史 SourceMapping 向量与正式 Profile 的差异，以及 Node 参考扫描器修复前的对账差异。 [专项构建失败](historical-targeted-build-failure.log) · [全量构建失败](historical-full-build-failure.log) · [早期参考差异](historical-reference-mismatches.jsonl) · [证据摘要](SHA256SUMS.txt)

A-04、A-03.1 仍待独立审查和正式验收。A-04 的完整三端 Profile 与首错对账、D-17 签收及 P02-D07 裁定仍待完成。A-03.1 的完整加载、正式 Policy/ACL 解码、隔离实库竞争与权限验收仍待完成。 [联合交付](../../../../docs/deliveries/P02A_A04_A031_INTEGRATION_ACCEPTANCE.md)
