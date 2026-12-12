# P02a / L-036｜A-04 最终技术与构建供应链收口

[Codex Plus / Stage A 实施与开发方复验] [L-035 + L-036 / Checkpoint A] [5df9cc0cf77a98327d98d0c5590d7d1f27eddc24]

**A-04 L-036 FINAL CLOSURE: READY FOR INDEPENDENT ACCEPTANCE**

本次交付止于 Checkpoint A，交由 ChatGPT（03）独立复审。A-04 尚未正式验收，D-17 限定范围签收待裁定，P02-D07 保持 OPEN，A-03.1 Stage B 未启动。

## 固定基线与变更

| 对象 | 固定 SHA |
|---|---|
| PR #15 开工 HEAD | `365bdd1af4e782b2f4a35db38426cda98d59a027` |
| 上轮 A-04 复验源码 | `a9f5d35400b58437cf750461536bbf744c4f456d` |
| L-035 正式契约及授权 | `dabf6ad632089ddd0a9d443e12ed8774bf3a595a` |
| D-17 专项研究 | `9e45b919c2d4af8058164520edc32c6ab324895a` |
| L-036 正式批准及风险控制 | `7bec88f75cd86e25f9655bf43108c0ea0bfae371` |
| 本轮两个目录的实际测试源码 | `5df9cc0cf77a98327d98d0c5590d7d1f27eddc24` |

G0-04 核对私有仓库、隔离工作树、Draft PR #15、批准归档、冻结合同及 WP-02～WP-09 Blob。按固定来源逐字节引入 32 个正式归档与必要证据文件。构建改动为 `backend/mvnw`、`backend/mvnw.cmd` 与 `backend/.mvn/wrapper/maven-wrapper.properties`。后端 Java 源码、测试、依赖版本、原有验收脚本、历史向量和数据库迁移保持原样。 [G0-04 原始核验](../../experiments/evidence/p02a-a04-l036-execution/g0-04.txt)

## ENV-05 与 Wrapper 七项实测

两个脚本逐字节取自 Apache Maven Wrapper Distribution 3.3.2 的 `only-script` ZIP，许可证为 Apache-2.0。POSIX 文件签入模式为 `100755`，零 Wrapper JAR。Maven 官方 3.9.9 ZIP 的 SHA-256 与 L-036 一致，SHA-512 与 Central 官方 sidecar 和 A-01 记录一致。 [Wrapper 与发行包摘要](../../experiments/evidence/p02a-a04-l036-execution/official-distributions.txt) · [Apache Maven Wrapper 文档](https://maven.apache.org/tools/mavenwrapper.html)

| 强制项 | 实际结果 |
|---|---|
| 1 正确摘要 | 独立冷缓存从固化的官方 HTTPS 地址下载并执行 SHA-256 校验，退出码 0。 |
| 2 错误摘要 | 工作副本的 SHA-256 首个十六进制位从 4 改为 5。第二个冷缓存从同一官方 HTTPS 地址下载后发出摘要错误，退出码 1，未安装或执行 Maven。 |
| 3 Maven 精确版本 | Windows Wrapper 常规 `-v` 实际为 Apache Maven 3.9.9。 |
| 4 Java 与 Enforcer | 实际为 Oracle JDK 17.0.12。构建日志的 `RequireJavaVersion` 与 `RequireMavenVersion` 均通过。 |
| 5 Windows 实际执行 | Windows 11 AMD64 直接执行 `backend/mvnw.cmd`。已验证的独立缓存随后执行 `-o -v` 和正式 `-o -B` 构建。 |
| 6 A-04 正式入口兼容 | 向原验收脚本的 `-Maven` 参数传入各自的 `backend/mvnw.cmd`，两次均通过。 |
| 7 双目录制品 | 两个新目录各自解包同一固定 Git 源码归档，构建前没有 `target`，两种 JAR 各自在两个目录逐字节相同。 |
| POSIX 启动 | 上游字节与 Git 模式已核对。Unix 实际运行 NOT RUN。 |

冷缓存分别使用独立的进程级 `MAVEN_USER_HOME`。离线回归复用已核验的发行包缓存和既有 Maven 依赖缓存，两个目录独立编译和打包。 [冷缓存正例](../../experiments/evidence/p02a-a04-l036-execution/env05-positive.log) · [冷缓存负例](../../experiments/evidence/p02a-a04-l036-execution/env05-negative.log) · [热缓存离线](../../experiments/evidence/p02a-a04-l036-execution/env05-offline-version.log)

## A-04 与双目录复现

| 验证 | 清洁目录 A | 清洁目录 B |
|---|---:|---:|
| Maven `clean verify` | 161 通过，0 失败，0 错误，0 跳过 | 161 通过，0 失败，0 错误，0 跳过 |
| 三语言逐项一致 | 141 | 141 |
| Java 实际比较有限 binary64 位型 | 41,058 | 41,058 |
| 压力测试 | 5 组，各并发 3 路 | 5 组，各并发 3 路 |

原历史 41 条 Golden Vector、16 种拒绝类别、PVAL-01～17、四项精确输入预算和膨胀输出全部复跑。三语言逐项结果与上轮 JSON 记录一致，两个本轮结果文件逐字节相同。固定数值 TSV SHA-256 为 `755e7a7ee3e921e5a31569d4d4836d45e57fa00a478a01d645f220bfbef4da41`。 [目录 A Maven](../../experiments/evidence/p02a-a04-l036-execution/clean-a/maven-clean-verify.log) · [目录 B Maven](../../experiments/evidence/p02a-a04-l036-execution/clean-b/maven-clean-verify.log) · [三语言逐项记录](../../experiments/evidence/p02a-a04-l036-execution/clean-a/three-language-results.jsonl) · [固定 TSV 原件](../../experiments/evidence/p02a-a04-a031-execution/binary64-reference.tsv.gz)

| 制品 | 两个目录共同的 SHA-256 | 字节对账 |
|---|---|---|
| `lab-backend-0.1.0.jar` | `ff9164a8c1a4a1bbbe102314688570d376611164d503c17a1cf86e82d2469311` | 完全一致，亦与原 A-04 验收候选制品一致 |
| `lab-backend-0.1.0.jar.original` | `14445383df99b79a6d111cbcd2fc88fb60ad00d5c343f30af8bf22e01b6af176` | 完全一致 |

两个目录均记录 616 个源文件与固定 Git 归档逐字节一致。 [源归档核验](../../experiments/evidence/p02a-a04-l036-execution/repro-source.txt) · [两个目录分列制品摘要](../../experiments/evidence/p02a-a04-l036-execution/repro-artifacts.json)

## D-17 执行边界与剩余风险

- 离线重解析项目依赖及构建插件，332 条依赖或插件记录与上轮一致。刷新实际打包制品 CycloneDX SBOM，32 个内嵌 JAR 的 SHA-256 均与 Maven Central 对照一致。 [依赖差异](../../experiments/evidence/p02a-a04-l036-execution/d17-dependency-comparison.json) · [SBOM](../../experiments/evidence/p02a-a04-l036-execution/backend-packaged-sbom.cdx.json) · [内嵌制品来源](../../experiments/evidence/p02a-a04-l036-execution/runtime-jar-provenance.json)
- 四项许可证差异仍均为未执行 Maven Site 的独有依赖，未进入项目依赖树或打包。重核 `commons-beanutils:1.7.0`、`oro:2.0.8` 原始 JAR 和内嵌许可成员的 SHA-256；`plexus-i18n:1.0-beta-10` 与 `dom4j:1.1` 的目标版本原始许可文本维持 **NOT VERIFIED**。 [许可证复核](../../experiments/evidence/p02a-a04-l036-execution/d17-license-recheck.json)
- OSV 重查的版本匹配与上轮集合一致，保留 86 条运行公告，以及 223 个构建、测试及打包查询中 37 个命中坐标、61 条去重公告。Tomcat 的 2 项 **REQUIRES REMEDIATION** 和 7 项 **UNKNOWN** 继续 OPEN。Spring Boot 3.2.5 继续仅限 L-036 批准的隔离开发。正式业务入口、非回环运行或发布仍须独立授权、安全升级及验收。 [OSV 差异](../../experiments/evidence/p02a-a04-l036-execution/d17-osv-comparison.json) · [风险控制基线](../reviews/P02A_A04_L036_RISK_CONTROL_BASELINE.md)
- 实际打包冒烟只监听 `127.0.0.1:57843`，健康路径 200，封闭文档路径及错误健康路径均为 404，测试进程已关闭。冒烟关闭 multipart、静态资源映射和 HTTP/2，使用直接回环，无正式数据、转发或数据库连接。 [监听及进程关闭记录](../../experiments/evidence/p02a-a04-l036-execution/smoke-result.txt)

证据归档已去除本机用户路径并保留执行顺序、实际结果及重试记录。证据提交与已测源码之间仅新增报告和证据。Stage B 数据库连接、DDL/DML、A-03.1 实施及 M1 合并均保持未执行。 [证据 SHA256SUMS](../../experiments/evidence/p02a-a04-l036-execution/SHA256SUMS.txt) · [重试记录](../../experiments/evidence/p02a-a04-l036-execution/RETRY_RECORD.md)
