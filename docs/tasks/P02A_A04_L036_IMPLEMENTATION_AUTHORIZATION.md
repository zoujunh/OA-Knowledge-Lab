# P02a / L-036｜Codex Maven Wrapper 正式实施与复验授权任务书

`[Antigravity Pro / 正式授权任务书] [P02a / A-04 / L-036 D-D17-01] [9e45b919c2d4af8058164520edc32c6ab324895a]`

- **正式授权依据**：`docs/DECISIONS.md` → `L-036`（`D-D17-01～D-D17-04`）及持续有效的 `L-033`、`L-035`
- **实施责任方**：Codex Plus
- **独立审查方**：ChatGPT（03）
- **最终验收方**：项目负责人
- **本文件性质**：为 Codex 提供可直接执行的 `D-D17-01` Maven Wrapper 实施与复验规格边界；**本归档提交本身未执行任何源码、构建脚本或环境改动**。

---

## 1. 获准实施范围（`D-D17-01`）

在 PR #15 后端实施分支（`p02/a03-1-a04-foundations-20261210`）内，按以下精确上限实施 Maven Wrapper：

- **Wrapper 版本与模式**：`org.apache.maven.plugins:maven-wrapper-plugin:3.3.2`，**`only-script`** 模式。
- **零新增 Wrapper JAR**：禁止向仓库提交 `maven-wrapper.jar` 或任何二进制 Wrapper 制品。
- **Maven 分发版本**：`3.9.9`（与既有 `maven-enforcer-plugin:3.4.1` `[3.9.9]` 及 A-01 已验收版本严格一致）。
- **固定 HTTPS 来源与双重摘要核验**：
  - `distributionUrl=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.9/apache-maven-3.9.9-bin.zip`
  - 实施前须在受控环境中实际复核所下载官方 `apache-maven-3.9.9-bin.zip` 的 **SHA-256**（候选参考 `4ec3f26fb1a692473aea0235c300bd20f0f9fe741947c82c1234cefd76ac3a3c`）与历史 A-01 官方 **SHA-512**（`8beac8d11ef208f1e2a8df0682b9448a9a363d2ad13ca74af43705549e72e74c9378823bf689287801cbbfc2f6ea9596201d19ccacfdfb682ee8a2ff4c4418ba`）完全一致，并写入 `distributionSha256Sum`。
- **预计新增文件（仅限 3 份纯文本文件）**：
  1. `backend/mvnw`
  2. `backend/mvnw.cmd`
  3. `backend/.mvn/wrapper/maven-wrapper.properties`
- **环境隔离约束**：不修改系统或用户全局环境变量（保留进程作用域 `$env:JAVA_HOME`），不替换全局 Maven，不修改 `backend/pom.xml` 生产依赖版本。

---

## 2. 强制验收要求（全部 7 项必须留存原始证据）

1. **正确摘要通过**：使用真实 `distributionSha256Sum` 在受控缓存下成功执行 Wrapper 校验与启动。
2. **错误摘要拒绝（独立冷缓存）**：篡改 1 位 `distributionSha256Sum`，并在**全新独立冷缓存目录**（如独立 `MAVEN_USER_HOME`）下执行 `mvnw.cmd`，证明不会因命中旧缓存而绕过校验，且返回非零退出码并拒绝解压/执行。
3. **实际 Wrapper Maven 版本**：记录 `backend\mvnw.cmd -v` 实际输出，确认精确为 `Apache Maven 3.9.9`。
4. **Java 17 与 Enforcer 校验**：确认实际运行 JDK 17.0.12 且 `maven-enforcer-plugin:3.4.1`（`[17,18)` 与 `[3.9.9]`）通过。
5. **Windows 实际执行**：在目标 Windows 主机直接实测 `backend\mvnw.cmd`（非仅模拟或仅检查文本）。
6. **正式 A-04 验收入口兼容**：使用 `scripts/l033-a04-acceptance.ps1`（传入 `backend\mvnw.cmd`）复验兼容，不破坏既有 161 项 JUnit、141 项三语言对账及 41,058 项数值回归。
7. **两个独立清洁目录构建制品对账**：在两个独立清洁目录通过 Wrapper 执行构建，核验两次产出的 `lab-backend-0.1.0.jar` 与 `lab-backend-0.1.0.jar.original` 的 SHA-256 100% 一致，且与既有依赖/SBOM 口径一致。

---

## 3. 明确禁止与边界

- **不重复 JCS 核心开发**（`D-D17-04` 已确认有界顺序 `Scanner` 调整）。
- **不升级任何生产或插件依赖**（`D-D17-03` 明确不批准当前阶段依赖升级）。
- **不修改冻结契约、历史迁移、WP-05 原件或正式 OA / MySQL81**。
- **不得提前宣称 Wrapper 已实施、`ENV-05` 已通过、D-17 已关闭、`P02-D07` 已关闭或 A-04 已正式验收**。
- 已批准的 **`L-035`**（A-03.1 剩余契约冻结与 `oa_knowledge_lab_a031` 隔离实库专项授权，固定归档 `dabf6ad632089ddd0a9d443e12ed8774bf3a595a`）继续有效，由 Codex 按各自任务边界有序实施，无需重复审批。
