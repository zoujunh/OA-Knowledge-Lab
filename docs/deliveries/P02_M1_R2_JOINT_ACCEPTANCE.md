# P02 / M1 第二次受控实库窗口验收包

[Codex Plus / M1 联合实施及开发方复验] [P02 / M1] [73fd4deb0796b93c13eb045ae336510db5d1287f]

**M1 JOINT LIVE DB VERIFICATION — READY FOR FINAL INDEPENDENT REVIEW**

2026-12-12 单次受控实库窗口。负责人批准的起点为 `1f50d752cb5db56443d52c1011aef2b474718ab3`。最终通过的源码为 `73fd4deb0796b93c13eb045ae336510db5d1287f`。用于归档的后续提交只含报告及证据。现将验收包交 ChatGPT（03）独立复核，负责人最终验收待定。

## 联合实库结果

最终子进程退出码为零，完成记录出现一次，11 项全部执行。原始输出含 CHECK 与重复键返回的 MySQL errno、C2 时间节点、C3 的逐表轨迹和等待边。[最终联合实库日志](../../experiments/evidence/p02-m1-r2/joint-3.log) · [逐例矩阵](../../experiments/evidence/p02-m1-r2/acceptance-matrix.json)

| 用例 | 实际结果 |
|---|---|
| M1-01 | PASS。两个读取池分别验证事务模式、隔离级别、权限拒绝及归还状态，控制面时区漂移导致驱逐 |
| M1-02 | PASS。14 表权威读持锁期间完成 A-02.2 提交、业务更新和 Outbox 写入。回放、租约代际和 fence 核对通过 |
| M1-03 | PASS。重复 Outbox 主键返回 1062，业务更新、Outbox 和审计一并回滚，预留仍为 IN_PROGRESS |
| M1-04 | PASS。9 条真实 CHECK 负例均返回 3819 |
| M1-05 | PASS。PRIMARY 和 uk_1 均返回 1062 且可区分，回滚后核验零行 |
| M1-06 | PASS。完整发布夹具 applied 后旧索引为 orphan、新索引为 ready，独立连接重复投递返回 DUPLICATE |
| M1-07 | PASS。历史发布为 STALE，旧、新索引状态保持，重复 STALE 的回执一致 |
| M1-08 | PASS。实际索引写入后注入错误，效果和回执回滚，重试应用成功 |
| M1-09 | PASS。实际物理锁图逐步核对 14 个预期主键。映射 Guard 上观察到写等待，释放后无记录锁 |
| M1-10 | PASS。提前撤销作为实际提交进入新权威判断，返回 NOT_VISIBLE，合成输出 0 字节 |
| M1-11 | PASS。回滚释放后、比较及返回前撤销，已线性化的 ALLOW 输出 1 个合成字节，下一次权威读拒绝 |

## 数据库身份、最小权限与收口

唯一目标为 MySQL84Lab 8.4.13，`127.0.0.1:3307 / oa_knowledge_lab_m1`。校验固定 CA、TLS VERIFY_IDENTITY、UUID、规范化 datadir、20 个连接字段。既有库在创建账号前核验了 64 表空库和字典，6 个新账号的命名空间无碰撞，原 7 个账号锁定且只剩 USAGE。冻结的 10 份迁移保持原样，沿用已建结构。新账号为 `oa_m1r2_*`，授予批准的逐表权限，包括写方 Wiki 两表和接收方两项 SELECT 补充。[窗口及权限原始日志](../../experiments/evidence/p02-m1-r2/window.log)

复用了同一受控窗口内的六个账号。每一次失败或成功运行结束后都按 FK 顺序清理并复核空库，才继续或关闭窗口。六个新账号结束时均撤权、ACCOUNT LOCK，使用各自临时凭据登录返回 3118。另启动新的审计 JVM 和管理员连接，逐表核验 64 张表均为零，原 7 个和新 6 个账号均锁定且只有 USAGE。前后字典完全一致，64 张表、617 列、129 FK、229 CHECK，差异为零。[窗口启动字典](../../experiments/evidence/p02-m1-r2/dictionary.json) · [事后字典](../../experiments/evidence/p02-m1-r2/post-dictionary.json) · [事后审计日志](../../experiments/evidence/p02-m1-r2/post-window-audit.log)

## 失败记录与回归

- 首次试跑缺少 Outbox 使用的 Jackson，修复 staging 后预检初始化 OutboxEvent。Jackson 2.15.4 与 Maven 构建核实一致。[首次日志](../../experiments/evidence/p02-m1-r2/joint-1.log) · [修复提交](https://github.com/zoujunh/OA-Knowledge-Lab/commit/8446c1c84fe97c2aa504c99b32824789efacb946)
- 第二次试跑的测试探针误用了受限业务 JDBC 连接禁止的 createStatement。改用该连接提供的 prepareStatement，并用另一份独立 staging 再次执行。第三次通过。[第二次日志](../../experiments/evidence/p02-m1-r2/joint-2.log)
- Maven Wrapper 离线 clean verify 通过，203 项登记，实际通过 171 项，32 项旧库或专项测试按原门禁跳过，零失败、零错误。联合实库 11 项由独立入口执行。[Maven 日志](../../experiments/evidence/p02-m1-r2/maven-clean-verify.log)
- A-04 141 项、Policy/ACL 24 项三语言一致。Java、Node 和 Python 对账 41,058 个有限 binary64 位型。[A-04](../../experiments/evidence/p02-m1-r2/three-language-results.jsonl) · [Policy/ACL](../../experiments/evidence/p02-m1-r2/policy-acl-three-language.jsonl) · [数值](../../experiments/evidence/p02-m1-r2/numeric-run.log)

## 保护及残余边界

生产源码、POM、冻结迁移和 LockPlan 无差异。受保护分支及 PR 引用按启动前后一致性校验。C2 界定了受控合成输出的授权线性化边界，正式 HTTP、吞吐压力与主动诱发数据库死锁不在本次矩阵。正式发布安全门禁和后继任务授权沿用既有决策。

[源代码范围](../../experiments/evidence/p02-m1-r2/tested-source-paths.tsv) · [冻结迁移 Blob](../../experiments/evidence/p02-m1-r2/frozen-migration-blobs.tsv) · [远端保护引用](../../experiments/evidence/p02-m1-r2/protected-refs-before.tsv) · [证据 SHA-256](../../experiments/evidence/p02-m1-r2/SHA256SUMS.txt)
