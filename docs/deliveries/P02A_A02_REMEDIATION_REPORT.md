# P02a / A-02｜独立审查问题整改报告

`[Antigravity Pro/代行整改与交付整理] [P02a / A-02] [2c8e03f5e2a8915acef6bb3c9c1acb19f91ed3ec]`

- **日期**：2026-12-08
- **仓库**：`https://github.com/zoujunh/OA-Knowledge-Lab.git`
- **独立审查分支**：`review/p02a-a02-independent-review`
- **目标 Draft PR**：`#6`（`P02a A-02 Independent Review Package`，目标分支 `p02/implementation-20261208`）
- **原审查基线 Commit**：`2c8e03f5e2a8915acef6bb3c9c1acb19f91ed3ec`（ChatGPT Review `6235842780`：`REVISE REQUIRED`）
- **数据库安全边界**：`G0-06 = NOT AUTHORIZED`（零 MySQL 安装/启停/连接，零 DDL/DML，零真实并发测试）

---

## 1. 整改背景与原审查意见

ChatGPT 对 Draft PR `#6`（`2c8e03f5e2a8915acef6bb3c9c1acb19f91ed3ec`）出具 `REVISE REQUIRED` 意见，要求处理三项问题：
1. **P1-01（代码缺陷）**：`ControlPlane.recover()` 遗漏 `policy.retryAllowed()` 检查，可能导致禁止重试的操作在租约过期、旧事务结束且预算未满时错误创建新 `Attempt`。
2. **P1-02（未决事项/安全边界）**：`OutboxDelivery.AtomicReceiver` 仅定义接口，测试使用内存 `HashSet` 模拟去重，接收端持久化去重尚未交付，须保持显式待决且外部副作用关闭。
3. **P2-01（编码完善）**：`LockPlan.Key` 仅注释要求长度前缀编码，缺少统一可执行复合键编码实现及测试向量。

---

## 2. 整改内容与验证详情

### 2.1 P1-01｜修复 `ControlPlane.recover()` 遗漏 `retryAllowed` 检查

- **修改文件**：`backend/src/main/java/com/oaknowledgelab/backend/persistence/ControlPlane.java`
- **修复前逻辑**：
  ```java
  if (!attempt.replaySafe() || row.count() >= policy.maximumAttempts()) {
  ```
- **修复后逻辑**：
  ```java
  if (!attempt.replaySafe() || !eligibleToRetry(row, policy)) {
  ```
  复用 `eligibleToRetry(row, policy)`（即 `policy.retryAllowed() && row.count() < policy.maximumAttempts()`）。保留原有 Record → Attempt 锁序、租约到期检查、`PriorTransaction.ENDED_WITHOUT_COMMIT` 证明、冻结 Record 四态 / Attempt 五态及既有终态码（`RECOVERY_NOT_REPLAY_SAFE` / `RETRY_BUDGET_EXHAUSTED`），未新增任何未批准状态或错误码。
- **新增回归测试**（`backend/src/test/java/com/oaknowledgelab/backend/persistence/ControlPlaneTest.java`）：
  1. `recoverRespectsRetryAllowedFalseAcrossLeaseAndPriorTransactionStates`：
     - `retryAllowed=false` 且租约未到期 → `Result.IN_PROGRESS`，不创建新 Attempt，无新 Outcome，业务写入为 `0`。
     - `retryAllowed=false`、租约到期但 `PriorTransaction.UNCONFIRMED` → `Result.IN_PROGRESS`，不创建新 Attempt，无新 Outcome，业务写入为 `0`。
     - `retryAllowed=false`、租约到期且 `PriorTransaction.ENDED_WITHOUT_COMMIT` → `Result.TERMINAL`（`RETRY_BUDGET_EXHAUSTED`），旧 Attempt 与 Record 转为 `TERMINAL_FAILURE`，`attempts.size()==1`、`record.count()==1`、`outcomes.size()==1`、`businessEffects==0`（确认未调用 `next()`）。
  2. `recoverSucceedsWhenRetryAllowedTrueAndConditionsMet`：
     - `retryAllowed=true`、`replaySafe=true`、`maxAttempts=2`、租约到期且 `ENDED_WITHOUT_COMMIT` → 正常返回 `Result.EXECUTE`，旧 Attempt 置 `ABANDONED`，创建新 `PROCESSING` Attempt（`attempts.size()==2`、`record.count()==2`）。

### 2.2 P1-02｜接收端持久化去重维持待决与副作用关闭

- **修改文件**：
  - `docs/deliveries/P02A_A022_OPEN_ISSUES.md`：新增 `P1-02 接收端持久化去重未交付说明`，明确 `AtomicReceiver` 仅定义接口，`HashSet` 仅为单元测试替身，**不代表**真实持久化去重；不新增表、不改变 63 张表口径；维持**未完成 / 待负责人决策**，外部副作用保持**关闭**。
  - `backend/src/test/java/com/oaknowledgelab/backend/persistence/OutboxDeliveryTest.java`：补充注释标明 `receiverKeys` 仅用于验证发送端重投与 `event_key` 复用。
- **保留约束**：`event_key`、`payload_hash`、投递租约与 `lease_fence` 设计保持不变。

### 2.3 P2-01｜补充复合锁键无歧义 UTF-8 长度前缀编码

- **修改文件**：`backend/src/main/java/com/oaknowledgelab/backend/persistence/LockPlan.java`
- **编码实现**：新增 `LockPlan.Key.composite(Entity entity, String... parts)`（并与 `single` 共用 `encodeUtf8` 严格校验合法 UTF-8 编码）：
  - 对每个分段先计算精确 UTF-8 字节长度（非 UTF-16 `String.length()`），写入 4 字节大端无符号长度前缀，再追加 UTF-8 字节；
  - 拒绝 `null` 或空 `parts` 列表，拒绝 `null` 分段；
  - 完整保留 `LockPlan.ORDER`（`layer → entity_type_rank → Arrays.compareUnsigned(UTF-8)`）与 28 项冻结排名。
- **新增测试**（`backend/src/test/java/com/oaknowledgelab/backend/persistence/LockPlanTest.java` → `compositeKeysUseUnambiguousUtf8LengthPrefixesAndAreDeterministic`）：
  - 覆盖 7 类要求场景：直接拼接相同输入（`("ab","c")` vs `("a","bc")`）、空字符串分段、含分隔符分段（`":"`/`"/"`）、中文及多字节 UTF-8（`"文档"`/`"一"`/`"é"`/`"😀"`）、不同长度前缀字节序、确定性及重复键拒绝、与冻结 `(layer, rank, stable ID)` 规则联合排序。

---

## 3. 本轮修改与新增文件清单

- `backend/src/main/java/com/oaknowledgelab/backend/persistence/ControlPlane.java`
- `backend/src/main/java/com/oaknowledgelab/backend/persistence/LockPlan.java`
- `backend/src/test/java/com/oaknowledgelab/backend/persistence/ControlPlaneTest.java`
- `backend/src/test/java/com/oaknowledgelab/backend/persistence/LockPlanTest.java`
- `backend/src/test/java/com/oaknowledgelab/backend/persistence/OutboxDeliveryTest.java`
- `docs/deliveries/P02A_A022_OPEN_ISSUES.md`
- `docs/deliveries/P02A_A02_REMEDIATION_REPORT.md`（本文件）
- `experiments/evidence/p02a-a02-static/`（刷新构建/测试日志、6 份 Surefire XML 及 `SHA256_MANIFEST.md`）

---

## 4. 实际执行命令与测试证据

| 检查命令 | 退出码 | 实测结果 | 证据文件 |
|---|---:|---|---|
| `git diff -- backend/db/` | `0` | 空输出（迁移 SQL 零修改） | — |
| `node backend/db/verify-migrations.mjs` | `0` | `63` 表 / `7` 辅助表 / `129` FK / `59` 复合 FK 全匹配 | [verify_migrations.log](../../experiments/evidence/p02a-a02-static/verify_migrations.log) |
| `mvn -o --batch-mode --no-transfer-progress -f backend/pom.xml clean verify` | `0` | `BUILD SUCCESS`，**42/42 PASS**（0 失败 / 0 错误 / 0 跳过） | [mvn_clean_verify_sanitized.log](../../experiments/evidence/p02a-a02-static/mvn_clean_verify_sanitized.log) |
| `git diff --check` & 敏感信息扫描 | `0` | 无空白错误，无本机路径/用户名/凭据泄露 | — |

**Surefire 明细（42 次执行，全部 PASS）**：
- `LabConfigurationGuardTest`：13
- `ControlPlaneTest`：10（原 8 + 新增 2）
- `JdbcControlStoreTest`：3
- `LockPlanTest`：4（原 3 + 新增 1）
- `OutboxDeliveryTest`：2
- `LabWebTest`：10

完整 SHA-256 校验清单见 [SHA256_MANIFEST.md](../../experiments/evidence/p02a-a02-static/SHA256_MANIFEST.md)。

---

## 5. 状态严格区分与未执行事项

| 状态分类 | 对应事项 |
|---|---|
| **已实现** | `P1-01`（`ControlPlane.recover()`）、`P2-01`（`LockPlan.Key.composite()`）、`P1-02` 书面边界与测试注释澄清 |
| **已编译** | `backend/pom.xml` 离线全量编译通过（JDK `17.0.12` + Maven `3.9.9`） |
| **已测试（Mock/离线）** | `42/42` 单元测试通过；`verify-migrations.mjs` 静态校验通过 |
| **已独立核验** | **Pending**（等待 ChatGPT 对本轮整改重新独立源码审查） |
| **待负责人决策** | `P1-02` 接收端持久化去重方案及 `P02A_A022_OPEN_ISSUES.md` 5 项运行参数 |
| **未授权** | `G0-06`（MySQL 8.4 Lab 实例、Schema、账号、DDL/DML、迁移、备份）仍为 `NOT AUTHORIZED`；PR `#6` 合并未授权 |
| **未执行（`Not Run`）** | 真实 MySQL 建表/字典/FK 验证、四类物理连接身份核验、真实锁竞争/死锁/回滚、跨进程恢复、`RACE-15-D`、真实接收端持久化去重 |

---

## 6. 风险与下一步建议

- **当前风险**：`G0-06` 未授权期间，A-02 无法获得真实 MySQL 字典与并发/恢复运行证据；接收端去重方案未裁定前，外部副作用必须继续保持关闭。
- **下一步**：提交并推送本轮整改至 `review/p02a-a02-independent-review`，更新 Draft PR `#6` 描述，正式交由 ChatGPT（03）重新独立审查；不合并 PR、不启动 `A-03`、不执行任何数据库操作。
