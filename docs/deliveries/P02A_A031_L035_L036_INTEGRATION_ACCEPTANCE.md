# A-03.1 当前实施分支回归与制品核验

[Codex Plus / Stage B 实施及开发方验证] [A-03.1 / L-035～L-038] [dbd08a2e2a527549253bc0b71ee7c5750c7f5cfa]

## 2026-12-12 L-038 续行结果

**当前 PR #15 分支回归 PASS。M1 BLOCKED。** 未引入 PR #13 新实现。L-037 的 A-04 验收及 L-036 限定风险控制保持有效。

- Wrapper Maven 3.9.9、JDK 17、离线 clean verify，167 项，失败、错误、跳过均为 0。[原始日志](../../experiments/evidence/p02a-a031-l035-l036-execution/l038/maven-clean-verify.log)。LIVE 独立执行，不计入 167。两套编译的 16 个读取类经 javap -p -c -s，3399 行摘要[一致](../../experiments/evidence/p02a-a031-l035-l036-execution/l038/class-check.txt)。
- [Policy/ACL](../../experiments/evidence/p02a-a031-l035-l036-execution/l038/a031-three-language-results.jsonl)按唯一 ID 集合及完整结果对账 24 条。[A-04](../../experiments/evidence/p02a-a031-l035-l036-execution/l038/three-language-results.jsonl)三端 141 条。Node/Python 参考阶段 143 条与三端口径分列。[数值](../../experiments/evidence/p02a-a031-l035-l036-execution/l038/numeric-run.log)及 Java 日志均为 41,058 个有限位型。[参考身份](../../experiments/evidence/p02a-a031-l035-l036-execution/l038/reference-identity.txt)。
- D-17 对照 c7d29803 的已测产物。[可执行 JAR](../../experiments/evidence/p02a-a031-l035-l036-execution/l038/delta.jar.json) 的 32 个内嵌库字节未变，[原始 JAR](../../experiments/evidence/p02a-a031-l035-l036-execution/l038/delta.jar.original.json)与可执行 JAR 各仅 16 个 readiness 类新增或变化。未改构建入口及依赖，未启用 Site、正式发布或外部访问，沿用 L-036 许可证与发布限制。ENV-05 正负试验沿用已验收 Stage A，本轮未重复执行。
- 首次未激活 lab 的[启动被拒](../../experiments/evidence/p02a-a031-l035-l036-execution/l038/no-profile.log)。显式 lab + isolated-lab 后[回环冒烟](../../experiments/evidence/p02a-a031-l035-l036-execution/l038/smoke-result.txt)为 200、404、404，进程已关闭。正式 HTTP 输出、认证、真实内容存储、A-03.2、模型及后继业务均 NOT RUN。
- [推送前保护引用](../../experiments/evidence/p02a-a031-l035-l036-execution/l038/remote-pre-push.txt)。权限写方必须遵循批准屏障。受控调用方仍负责提供可信主体、能力及内容摘要。未压测服务器连接上限，未验证真实 1213、生产级吞吐或跨部署写方。

## 早期交付原始记录（以下为 L-038 放行前的状态）

[Codex Plus / Stage B 实施及开发方验证] [L-035 / L-036 / L-037] [c7d29803e4f6f5775cb80d1242992519a936b821]

**PASS（已执行的离线回归与回环冒烟）**。本次基线为现有实施分支，PR #13 的最新 A-02.2 完整实现未合入，M1 联合回归 **NOT RUN**。

- 已验收 Windows Wrapper 执行原 A-04 正式入口，Maven `clean verify` 通过 167 项，失败、错误和跳过均为 0。 [原始 Maven 日志](../../experiments/evidence/p02a-a031-l035-l036-execution/maven-clean-verify.log)
- Java、Node、Python 对账 A-04 141 项正式 Profile 与首错矩阵。固定数值 TSV 包含 41,058 个有限 binary64 位型，SHA-256 为 `755e7a7ee3e921e5a31569d4d4836d45e57fa00a478a01d645f220bfbef4da41`。 [A-04 三语言原始记录](../../experiments/evidence/p02a-a031-l035-l036-execution/three-language-results.jsonl) · [数值运行日志](../../experiments/evidence/p02a-a031-l035-l036-execution/numeric-run.log)
- L-035 24 项冻结向量全部一致，其中 6 个正例比对规范 UTF-8 字节与 SHA-256，18 个负例比对 WP-05 拒绝类别或外层拒绝层。Java 另核对生产 22 项白名单、Profile 混入、组合首错、权威摘要优先级、ACL 复合身份及集合漂移。真实关系检查尚未执行。 [A-03.1 三语言逐条记录](../../experiments/evidence/p02a-a031-l035-l036-execution/a031-three-language-results.jsonl) · [参考工具摘要](../../experiments/evidence/p02a-a031-l035-l036-execution/reference-identity.txt)
- 实际 JAR 对比 Stage A 已验收制品，32 个内嵌依赖成员的字节摘要一致，POM 与 Wrapper 保持原归档内容。打包变化来自本轮源码及构建元数据。限定 Lab 风险控制继续生效，2 项待整改、7 项适用性未知、2 项目标版本许可原文未核。 [制品成员与摘要差异](../../experiments/evidence/p02a-a031-l035-l036-execution/d17-artifact-delta.json)
- 打包应用实测仅监听 `127.0.0.1:51578`。健康探针 200，文档路由和错误健康路径均为 404。该运行关闭了 multipart、静态资源映射、HTTP/2 和转发，结束后已停止测试进程。 [回环运行记录](../../experiments/evidence/p02a-a031-l035-l036-execution/smoke-result.txt)
