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


---

## 7. 第三轮整改记录（针对 ChatGPT 第二轮审查 `6236036314`｜P1-03 + P2-02）

`[Antigravity Pro/第三轮整改与交付整理] [P02a / A-02] [ff56f853d528532f6ef3a30ec02389b6fa530655]`

### 7.1 P1-03｜区分 `retryAllowed=false` 与 `RETRY_BUDGET_EXHAUSTED`

- **原问题**：`ControlPlane.recover()` 将 `!eligibleToRetry(row, policy)`（包含 `policy.retryAllowed()==false` 与 `row.count() >= policy.maximumAttempts()`）统一映射为 `RETRY_BUDGET_EXHAUSTED` 并置为 `TERMINAL_FAILURE`，导致策略禁止重试但预算仍有余量时审计原因失真。
- **修订前代码**（`ControlPlane.java`）：
  ```java
  if (!attempt.replaySafe() || !eligibleToRetry(row, policy)) {
      String code = !attempt.replaySafe() ? "RECOVERY_NOT_REPLAY_SAFE" : "RETRY_BUDGET_EXHAUSTED";
      finish(tx, row, attempt, outcome(prior, State.TERMINAL_FAILURE, code, audit, now), null);
      return reply(Result.TERMINAL, code);
  }
  ```
- **修订后代码**（`ControlPlane.java`）：
  ```java
  if (!attempt.replaySafe()) {
      finish(tx, row, attempt, outcome(prior, State.TERMINAL_FAILURE, "RECOVERY_NOT_REPLAY_SAFE", audit, now), null);
      return reply(Result.TERMINAL, "RECOVERY_NOT_REPLAY_SAFE");
  }
  if (row.count() >= policy.maximumAttempts()) {
      finish(tx, row, attempt, outcome(prior, State.TERMINAL_FAILURE, "RETRY_BUDGET_EXHAUSTED", audit, now), null);
      return reply(Result.TERMINAL, "RETRY_BUDGET_EXHAUSTED");
  }
  if (!policy.retryAllowed()) {
      return reply(Result.RETRY_BLOCKED, null);
  }
  ```
- **P1-03 状态转换测试矩阵（`ControlPlaneTest`，全部 PASS）**：
  1. `retryAllowed=false, replaySafe=true, maxAttempts=3`、租约未过期 → `Result.IN_PROGRESS`（1 Attempt、0 Outcome、`count=1`、业务写入 `0`）。
  2. `retryAllowed=false, replaySafe=true, maxAttempts=3`、租约过期但 `PriorTransaction.UNCONFIRMED` → `Result.IN_PROGRESS`（1 Attempt、0 Outcome、`count=1`、业务写入 `0`）。
  3. `retryAllowed=false, replaySafe=true, maxAttempts=3`、租约过期且 `PriorTransaction.ENDED_WITHOUT_COMMIT` → `Result.RETRY_BLOCKED`（`value=null`、`claim=null`、Record/Attempt 保持 `PROCESSING`、未调用 `next()`、未伪造 `RETRY_BUDGET_EXHAUSTED`、0 Outcome、`count=1`、业务写入 `0`）。
  4. `retryAllowed=false, replaySafe=true, maxAttempts=1`、预算已耗尽、租约过期且 `ENDED_WITHOUT_COMMIT` → `Result.TERMINAL`（`RETRY_BUDGET_EXHAUSTED`、1 Attempt、1 Outcome、`count=1`）。
  5. `retryAllowed=false, replaySafe=false, maxAttempts=3`、租约过期且 `ENDED_WITHOUT_COMMIT` → `Result.TERMINAL`（`RECOVERY_NOT_REPLAY_SAFE`、1 Attempt、1 Outcome、`count=1`）。
  6. `retryAllowed=true, replaySafe=true, maxAttempts=2`、租约过期且 `ENDED_WITHOUT_COMMIT` → `Result.EXECUTE`（旧 Attempt 置 `ABANDONED`，新 Attempt 置 `PROCESSING`，`attempts=2`、`count=2`、1 Outcome）。
- **待负责人裁定方案（同步登记于 [P02A_A022_OPEN_ISSUES.md](P02A_A022_OPEN_ISSUES.md)）**：
  - **方案 A（推荐）**：版本化更新 WP-03 §2.5，补充专用恢复终态码（如 `RECOVERY_RETRY_DISALLOWED`）。
  - **方案 B**：在审批策略时强制 `retryAllowed=false` 必须搭配 `maximumAttempts=1` 或 `replaySafe=false`。
  - **方案 C**：维持当前 `RETRY_BLOCKED` 安全阻塞，等待人工/运维介入。

### 7.2 P2-02｜28 项 Entity 物理主键形态映射与跨编码互斥约束

依据 WP-02（`DB-00～DB-05` 物理 DDL），28 个锁定实体中 **23 个为单列主键（仅允许 `Key.single`）**、**5 个为双列复合主键（仅允许 2 分段 `Key.composite`）**；同一 Entity 严格禁止混用 `single()` 与 `composite()`，从而在不改变冻结 `stable_id_utf8_bytes` 无符号字节排序契约的前提下彻底消除单/复合跨编码碰撞：

| Entity | Layer | Rank | 物理主键字段 | 主键字段数量 | 允许编码方式 |
|---|---:|---:|---|---:|---|
| `IDEMPOTENCY_RECORD` | 0 | 0 | `idempotency_record_id` | 1 | 仅 `Key.single` |
| `IDEMPOTENCY_ATTEMPT` | 5 | 0 | `attempt_id` | 1 | 仅 `Key.single` |
| `POLICY_GUARD` | 10 | 0 | `policy_domain_key` | 1 | 仅 `Key.single` |
| `PRINCIPAL_MAPPING_GUARD` | 20 | 0 | `principal_mapping_domain_key` | 1 | 仅 `Key.single` |
| `LOGICAL_DOCUMENT` | 30 | 0 | `logical_document_id` | 1 | 仅 `Key.single` |
| `DOCUMENT_VERSION` | 40 | 0 | `document_version_id` | 1 | 仅 `Key.single` |
| `DOCUMENT_RELATION` | 50 | 0 | `relation_id` | 1 | 仅 `Key.single` |
| `ACCESS_SCOPE_BINDING` | 60 | 10 | `binding_id` | 1 | 仅 `Key.single` |
| `ACL_VERSION` | 60 | 20 | `acl_version_id` | 1 | 仅 `Key.single` |
| `POLICY_VERSION` | 60 | 30 | `policy_domain_key, policy_version` | 2 | 仅 `Key.composite(2)` |
| `POLICY_DEFINITION` | 60 | 40 | `policy_domain_key, policy_version` | 2 | 仅 `Key.composite(2)` |
| `DOCUMENT_REVIEW` | 70 | 10 | `review_id` | 1 | 仅 `Key.single` |
| `CLAIM_INVENTORY` | 70 | 20 | `inventory_id` | 1 | 仅 `Key.single` |
| `CLAIM_INVENTORY_ATTESTATION` | 70 | 30 | `attestation_id` | 1 | 仅 `Key.single` |
| `AMENDMENT_SCOPE` | 70 | 40 | `scope_version_id` | 1 | 仅 `Key.single` |
| `SCOPE_REVIEW_EVENT` | 70 | 50 | `scope_review_event_id` | 1 | 仅 `Key.single` |
| `WIKI_BUILD` | 80 | 0 | `build_id` | 1 | 仅 `Key.single` |
| `TOPIC_MAPPING_MANIFEST` | 85 | 0 | `topic_key` | 1 | 仅 `Key.single` |
| `WIKI_CONTRIBUTION` | 90 | 10 | `contribution_id` | 1 | 仅 `Key.single` |
| `BUILD_SOURCE_SNAPSHOT` | 90 | 20 | `build_id` | 1 | 仅 `Key.single` |
| `BUILD_SOURCE_SNAPSHOT_ENTRY` | 90 | 30 | `build_id, mapping_id` | 2 | 仅 `Key.composite(2)` |
| `SOURCE_TOPIC_MAPPING` | 90 | 40 | `mapping_id` | 1 | 仅 `Key.single` |
| `PRINCIPAL_MAPPING_DEPENDENCY` | 90 | 50 | `principal_mapping_domain_key, logical_document_id` | 2 | 仅 `Key.composite(2)` |
| `BUILD_SOURCE_REF` | 90 | 60 | `build_id, mapping_id` | 2 | 仅 `Key.composite(2)` |
| `TOPIC_GENERATION` | 100 | 0 | `topic_key` | 1 | 仅 `Key.single` |
| `SEARCH_INDEX_GENERATION` | 110 | 0 | `index_generation_id` | 1 | 仅 `Key.single` |
| `PUBLICATION_EVENT` | 120 | 10 | `publication_event_id` | 1 | 仅 `Key.single` |
| `AUDIT_EVENT` | 120 | 20 | `event_id` | 1 | 仅 `Key.single` |

- **P2-02 测试结果（`LockPlanTest` 5/5 PASS）**：
  - 全 28 个 Entity 跨编码互斥检查：23 个单列 Entity 拒绝 `composite()`、5 个复合 Entity 拒绝 `single()` 及错误分段数（1/3）；
  - 即使单列 Entity 传入含 `\u0000\u0000\u0000\u0001a` 的字符串，同一 Entity 上 `composite()` 已被硬性禁止；
  - 保持 28 项 `(layer, rank)` 排名、无符号 UTF-8 字节序、复合键分段顺序与确定性编码。

### 7.3 第三轮验证结果（离线构建与静态核验）

- `node backend/db/verify-migrations.mjs`：退出码 `0`（`63/7/129/59`）。
- `mvn -o --batch-mode --no-transfer-progress -f backend/pom.xml clean verify`：退出码 `0`、`BUILD SUCCESS`，**45/45 PASS**（`LabConfigurationGuardTest` 13、`ControlPlaneTest` 12、`JdbcControlStoreTest` 3、`LockPlanTest` 5、`OutboxDeliveryTest` 2、`LabWebTest` 10；0 失败 / 0 错误 / 0 跳过）。
- 真实 MySQL、`G0-06` 相关操作及 `RACE-15-D` 仍为 **`Not Run`**（`G0-06 = NOT AUTHORIZED`）。

`READY FOR THIRD-ROUND CHATGPT INDEPENDENT REVIEW`

---

## 8. 第三轮补充整改记录（`LockPlan.Key` 构造器封闭与严格 UTF-8 校验）

`[Antigravity Pro/第三轮补充整改与交付整理] [P02a / A-02] [ccebea091e6b55f6f480026e3e5dec1030fcf4e8]`

- **原审查问题**：`LockPlan.Key` 原为 `public record Key(Entity entity, byte[] canonicalStableId)`，其公共规范构造器允许外部直接传入任意字节数组绕过 `Entity.keyArity` 与严格 UTF-8 校验。
- **整改方案（方案二 + 纵深防御）**：
  - 将 `LockPlan.Key` 改为 `public static final class Key`，并**封闭为 `private Key(Entity, byte[])` 构造器**（`getConstructors().length == 0`），强制外部只能通过 `Key.single(...)` 或 `Key.composite(...)` 工厂方法创建。
  - 在 `private` 构造器内部同时执行纵深校验：单列实体严格校验合法 UTF-8（`CodingErrorAction.REPORT`）；复合实体严格按 4 字节大端无符号长度前缀逐段解析并校验恰好等于 `entity.keyArity()` 段且每段均为合法 UTF-8。
  - 完整保留 `entity()`、`canonicalStableId()`（防御性拷贝）、基于值相等的 `equals`/`hashCode`（`Arrays.equals`/`Arrays.hashCode`）与 `toString()`，不改变 28 项 `Entity` 的 `(layer, rank)`、冻结无符号 UTF-8 字节排序及 4 字节大端长度前缀编码。
- **新增测试（`LockPlanTest.keyCannotBypassFactoriesAndRejectsInvalidUtf8AndWrongArity`）**：
  - 验证不存在公共构造器（`getConstructors().length == 0`）；
  - 验证 `single(POLICY_VERSION, ...)` 与 `composite(LOGICAL_DOCUMENT, ...)` 直接拒绝；
  - 验证孤立代理项 `"\uD800"` 在 `single`/`composite` 中均被拒绝；
  - 验证反射调用 `private` 构造器传入非法 UTF-8 字节（`0xFF`）及向复合实体传入单段原始字节均抛出 `IllegalArgumentException`；
  - 验证 `equals`/`hashCode`/`toString` 语义保持正确。
- **最新构建与测试结果**：
  - `node backend/db/verify-migrations.mjs`：退出码 `0`（`63/7/129/59`；`git diff -- backend/db/` 为空）。
  - `mvn -o --batch-mode --no-transfer-progress -f backend/pom.xml clean verify`：退出码 `0`、`BUILD SUCCESS`，**46/46 PASS**（`LabConfigurationGuardTest` 13、`ControlPlaneTest` 12、`JdbcControlStoreTest` 3、`LockPlanTest` **6**、`OutboxDeliveryTest` 2、`LabWebTest` 10；0 失败 / 0 错误 / 0 跳过）。
  - 真实 MySQL、`G0-06` 相关操作及 `RACE-15-D` 仍为 **`Not Run`**（`G0-06 = NOT AUTHORIZED`）。

`READY FOR FOURTH-ROUND CHATGPT INDEPENDENT REVIEW`
