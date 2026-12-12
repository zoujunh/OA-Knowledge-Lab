# P02a / L-033｜联合开发交付与验收状态

[Codex / 实施与自测] [L-033 / A-04 与 A-03.1] [起始 HEAD ffad9529c95fc9eb2ae5afc6dceb828eff12d506]

| 分项 | 当前状态 | 证据 |
|---|---|---|
| A-04 | 候选已实现，完整验收待复审 | 五类 Manifest、ModelRuntimeIdentity v2、四项预算、三语言参考样例、41,058 个有限数值位型。全面三端 Profile 与首错对账、D-17 签收及 P02-D07 裁定待完成。 [A-04 开发交付](P02A_A04_FINAL_DELIVERY.md) |
| A-03.1 | BLOCKED | 只读 Guard 协调与错误映射已有组件证据。完整物理加载、正式 Policy/ACL 解码、实库竞争及权限验证待完成。 [A-03.1 开发交付](P02A_A031_FINAL_DELIVERY.md) |

## G0-04 与基线

- 采用负责人指定后端分支 p02/a03-1-a04-foundations-20261210，其远端起始 HEAD 为 ffad9529c95fc9eb2ae5afc6dceb828eff12d506，继承 A-02.1 管理基线 bd6d1e5349d7a6d4084e4c2a31a61fc159ee3181。Maven 回归覆盖该分支后端。A-02.2 的 PR #13 代码不在该分支祖先中。 [负责人最终验收](https://github.com/zoujunh/OA-Knowledge-Lab/pull/13#issuecomment-7579838865) · [独立复审](https://github.com/zoujunh/OA-Knowledge-Lab/pull/13#pullrequestreview-6276123833).
- 从固定提交 6e14198f1cbb4349c9f53462969678f0daf1780a 引入四份技术研究、一份独立研究审查及 D01～D06 技术批准原文。执行状态采用负责人随后发布的正式启动记录。 [批准归档](../design/P02A_L033_TECHNICAL_APPROVAL.md) · [独立研究审查](../reviews/P02A_A031_A04_INDEPENDENT_RESEARCH_REVIEW.md).
- WP-02～WP-09 原件 Blob 与有效规格索引一致。五个 Manifest 使用冻结契约快照 0bc14643f50d946971715ecdc9349a59d7d65605 的累积补丁条款。 [有效规格索引](../design/P01-04_EFFECTIVE_SPEC_BASELINE.md).
- 核验的远端状态为 main 6e50bbcc2002dd9b3abd046b39093d3cbe6af429、PR #13 1c2c018ba608cf16b11b6a662be9957466648656、PR #14 c032405c2256405d02344f6eb6a9d56340816772。本轮使用隔离 worktree，桌面审查工作区未被编辑。

## 本轮全量回归范围

Maven clean verify 执行 159 项，全部通过。静态迁移脚本核对 63 张表、7 张辅助表、129 个 RESTRICT FK（59 个复合 FK），两个 Node 字典与迁移脚本测试套件通过。现有健康检查及封闭业务路由的 MockMvc 回归通过。真实数据库集成、锁等待及最终权限快照保持 NOT RUN。 [原始日志与制品清单](../../experiments/evidence/p02a-a04-a031-execution/).

P02-D07、正式 Policy/ACL 语义、正式角色与认证、A-03.2、受限内容 API、Release、InputReference、API-10、正式写路径、模型和外部存储均沿用既有门禁。本交付等待独立审查与负责人裁定。
