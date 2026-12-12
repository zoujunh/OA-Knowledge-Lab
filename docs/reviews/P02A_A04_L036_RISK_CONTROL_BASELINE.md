# P02a / L-036｜A-04 供应链风险控制基线、独立复核记录与归档验收矩阵

`[Antigravity Pro / 风险控制基线与归档核验] [P02a / A-04 / L-036] [9e45b919c2d4af8058164520edc32c6ab324895a]`

- **日期**：2026-12-10
- **关联批准记录**：`docs/acceptance/P02A_A04_L036_OWNER_APPROVAL.md`
- **关联研究原件（完整保留不覆盖）**：`docs/design/P02A_A04_D17_CLOSURE_RESEARCH.md`、`docs/reviews/P02A_A04_D17_DECISION_MATRIX.md`（基线 `9e45b919c2d4af8058164520edc32c6ab324895a`）

---

## 1. Phase B｜`D-D17-02` 许可证阶段性接受边界

以下四项全部限定于当前**未执行、未打包**的 `maven-site-plugin:3.12.1` 传递依赖范围；**不得表述为完整许可证合规认证**：

| 精确坐标 | 归档许可信息 | 证据等级 | 当前核验边界 |
|---|---|---|---|
| `commons-beanutils:commons-beanutils:1.7.0` | `Apache-2.0` | 开发方报告 JAR 内嵌许可证据（`META-INF/LICENSE.txt`、`NOTICE.txt`） | 仅限未执行、未打包 Maven Site 传递依赖 |
| `oro:oro:2.0.8` | `Apache-1.1` | 开发方报告 JAR 内嵌许可证据（`META-INF/LICENSE`） | 仅限未执行、未打包 Maven Site 传递依赖 |
| `org.codehaus.plexus:plexus-i18n:1.0-beta-10` | `Apache-2.0` | 二级研究证据 | **目标版本原始许可证文本继续标记 `NOT VERIFIED`** |
| `dom4j:dom4j:1.1` | `MetaStuff BSD-style` | 二级研究证据 | **目标版本原始许可证文本继续标记 `NOT VERIFIED`** |

> **重核门禁**：未来如启用 Maven Site、分发相关制品或改变任何上述坐标的依赖执行范围，必须先重新核验完整目标版本许可证文本。

---

## 2. Phase C｜`D-D17-03` 隔离开发风险控制边界

### 2.1 正式批准范围（仅限）

1. 受控离线 Java 测试（`-o -B`）。
2. 三语言参考对账（Java 17 / Node `24.24.0` + `canonicalize@5.1.0` / Python `3.14.3` @ `32a48195`）。
3. A-03.1 隔离 JDBC 测试（限 L-035 批准的 `oa_knowledge_lab_a031`）。
4. 合成匿名数据测试。
5. 必要且受控的单机回环（`127.0.0.1`）冒烟。

### 2.2 严格禁止事项（继续关闭）

- 正式业务入口；
- 非回环监听；
- LAN、反向代理、隧道或端口转发暴露；
- 正式多用户使用；
- Multipart 文件上传；
- 静态资源业务服务；
- 未批准多态 JSON 反序列化；
- 正式 OA 使用；
- 对外发布。

### 2.3 明确保持 OPEN 的 2 项待整改与 7 项未知运行公告

以下分类源于原研究风险矩阵（`9e45b919`），**本轮批准不关闭其中任何一项**，且不得将其扩大解释为全部公告均已独立证明可达：

- **2 项 `REQUIRES REMEDIATION`（不关闭）**：
  1. `CVE-2026-24880`（`GHSA-563x-q5rq-57qp`，Tomcat 10.1.20 HTTP 请求/响应走私）
  2. `CVE-2025-55754`（`GHSA-vfww-5hm6-hx2j`，Tomcat 10.1.20 Windows 控制台 ANSI 转义注入）
- **7 项 `UNKNOWN`（不关闭）**：
  1. `CVE-2026-24734`
  2. `CVE-2026-25854`
  3. `CVE-2026-34487`
  4. `CVE-2026-55276`
  5. `CVE-2026-55956`
  6. `CVE-2026-55957`
  7. `CVE-2026-65182`

---

## 3. Phase D｜ChatGPT（03）独立研究复核覆盖记录

ChatGPT（03）已对 `9e45b919c2d4af8058164520edc32c6ab324895a` 实际核验：
- 86 个运行公告 ID 全部与原始 `runtime-advisory-index.json` 一致，**无缺失、无多余、无重复**；
- 运行分类精确分布：`54 NOT APPLICABLE`、`23 MITIGATED WITH CONDITIONS`、`2 REQUIRES REMEDIATION`、`7 UNKNOWN`；
- 原始构建侧查询 223 项、命中 37 个坐标、去重 61 条构建侧公告；全部 37 个坐标均存在于研究矩阵。

> **严格边界声明**：以上属于**结构化证据覆盖核验**，**不是**全部安全公告可达性的独立证明。保留研究原件与原始风险状态，绝不篡改原始矩阵以满足验收。

---

## 4. Phase E｜未来安全升级强制门禁（不预冻结目标版本）

正式业务入口、非回环暴露或对外发布前，**必须完成独立授权的安全升级及验收**。

- **本轮不批准实际依赖升级**，且**不提前指定 Spring Boot `4.1.x` 或任何其他版本为最终冻结目标**。
- 届时必须逐项核验：官方仍支持的版本线、届时最新安全公告、Java 17、MyBatis-Plus、MySQL 驱动、Spring Framework / Jackson / Tomcat / 日志依赖、已验收模块兼容性、完整构建与实库回归、以及全新 SBOM / 依赖树 / 制品身份。

---

## 5. Phase F｜`D-D17-04` JCS 内部实现技术记录

正式确认 `StrictJsonPrevalidator` 内部由 Jackson streaming 调整为有界顺序 `Scanner`，保持 L-033 已批准核心组件、16 类拒绝、4 项候选预算、WP-05 §7.4 首错顺序、生产第三方 JCS 零新增依赖及原有冻结 Schema；不修改 WP-05 冻结原件，不重复 JCS 核心开发。

---

## 6. L-036 归档验收自检矩阵

| 核验项 | 状态 | 依据 |
|---|---|---|
| 四项负责人批准原文完整归档 | **PASS** | `docs/acceptance/P02A_A04_L036_OWNER_APPROVAL.md` §1 |
| L-035 历史决策保护且无冲突引入 | **PASS** | 按固定 SHA `dabf6ad` 精确引入 L-035 原文并注明来源，L-035 独立研究分支零修改 |
| L-036 编号无冲突 | **PASS** | 既有最大编号为 `L-035`，无任何分支存在 `L-036` |
| Wrapper 尚未实施状态明确 | **PASS** | 明确标注 `NOT RUN / 尚未实施`，不提前宣称 `ENV-05` 通过 |
| 许可证未核验记录完整保留 | **PASS** | `plexus-i18n:1.0-beta-10` 与 `dom4j:1.1` 原文继续标记 `NOT VERIFIED` |
| 2 项待整改及 7 项未知风险不关闭 | **PASS** | 逐项具名列出 9 项 CVE 并明确保持 OPEN |
| 隔离开发边界与禁止清单明确 | **PASS** | §2.1 / §2.2 逐条列出 |
| 未来升级门禁确立且不预定版本 | **PASS** | §4 明确不提前指定 Boot 4.1.x 或任何版本 |
| A-04 与 A-03.1 状态分离 | **PASS** | `L-035` 持续有效但实施未执行；A-04 待 Wrapper 实施后验收 |
| `P02-D07` 不提前关闭、计数不变 | **PASS** | `P02-D07` 仍 OPEN；P02 顶层已验收维持 `4/29` |
| D-17 研究原件与冻结原件零覆盖 | **PASS** | 仅新增 L-036 归档文件与追加管理记录 |
| GitHub 固定 SHA 交付 | **待推送后核验** | 推送 `research/p02a-a04-d17-closure` 并 `git ls-remote` 对账 |
