# A-03.1 当前实施分支回归与制品核验

[Codex Plus / Stage B 实施及开发方验证] [L-035 / L-036 / L-037] [c7d29803e4f6f5775cb80d1242992519a936b821]

**PASS（已执行的离线回归与回环冒烟）**。本次基线为现有实施分支，PR #13 的最新 A-02.2 完整实现未合入，M1 联合回归 **NOT RUN**。

- 已验收 Windows Wrapper 执行原 A-04 正式入口，Maven `clean verify` 通过 167 项，失败、错误和跳过均为 0。 [原始 Maven 日志](../../experiments/evidence/p02a-a031-l035-l036-execution/maven-clean-verify.log)
- Java、Node、Python 对账 A-04 141 项正式 Profile 与首错矩阵。固定数值 TSV 包含 41,058 个有限 binary64 位型，SHA-256 为 `755e7a7ee3e921e5a31569d4d4836d45e57fa00a478a01d645f220bfbef4da41`。 [A-04 三语言原始记录](../../experiments/evidence/p02a-a031-l035-l036-execution/three-language-results.jsonl) · [数值运行日志](../../experiments/evidence/p02a-a031-l035-l036-execution/numeric-run.log)
- L-035 24 项冻结向量全部一致，其中 6 个正例比对规范 UTF-8 字节与 SHA-256，18 个负例比对 WP-05 拒绝类别或外层拒绝层。Java 另核对生产 22 项白名单、Profile 混入、组合首错、权威摘要优先级、ACL 复合身份及集合漂移。真实关系检查尚未执行。 [A-03.1 三语言逐条记录](../../experiments/evidence/p02a-a031-l035-l036-execution/a031-three-language-results.jsonl) · [参考工具摘要](../../experiments/evidence/p02a-a031-l035-l036-execution/reference-identity.txt)
- 实际 JAR 对比 Stage A 已验收制品，32 个内嵌依赖成员的字节摘要一致，POM 与 Wrapper 保持原归档内容。打包变化来自本轮源码及构建元数据。限定 Lab 风险控制继续生效，2 项待整改、7 项适用性未知、2 项目标版本许可原文未核。 [制品成员与摘要差异](../../experiments/evidence/p02a-a031-l035-l036-execution/d17-artifact-delta.json)
- 打包应用实测仅监听 `127.0.0.1:51578`。健康探针 200，文档路由和错误健康路径均为 404。该运行关闭了 multipart、静态资源映射、HTTP/2 和转发，结束后已停止测试进程。 [回环运行记录](../../experiments/evidence/p02a-a031-l035-l036-execution/smoke-result.txt)
