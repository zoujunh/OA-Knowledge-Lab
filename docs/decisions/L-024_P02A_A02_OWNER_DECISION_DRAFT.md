# L-024（草案）｜P02a / A-02 共享事务控制面与未决参数方向性决策草案

`[Antigravity Pro/主协调者] [P02a / A-02 / L-024 草案] [f733f0a0a55242b01971e616522d62f97170a5dc]`

> **状态：`DRAFT / PENDING OWNER APPROVAL`（草案｜待负责人最终批准）**  
> 本文件仅用于整理负责人方向性意见与技术影响核验，**不构成** `L-024` 正式生效批准，**不构成**代码修改授权、规格修订批准、PR `#6` 合并授权或 `G0-06` 数据库操作授权。

---

## 1. 决策背景与核对基线

- **仓库**：`https://github.com/zoujunh/OA-Knowledge-Lab.git`（独立私有实验仓库）
- **当前工作分支**：`review/p02a-a02-independent-review` @ `f733f0a0a55242b01971e616522d62f97170a5dc`
- **P02 实施基线分支**：`p02/implementation-20261208`（远端 `origin` 为 `847472c68d13cc7cbfbaa83faa04ed7a42de7ec6`）
- **核心依据与 Blob SHA**：
  - `docs/DECISIONS.md`：Blob `9250521c7c153144b05221b8e3ed62986d6d89d5`
  - `docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md`（WP-03 V0.3）：Blob `f42f5145b060c39a04414992c9c740335014b8e8`
  - `docs/design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md`（WP-02 V0.2）：Blob `bfa8df926049c0146d8f0604d67476902b39224f`
  - `docs/tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md`（WP-07 V0.3-R2）：Blob `d54794c97ce5a046177bc6f4935b43ba41e987b1`
  - `P01-02` 冻结技术契约：Commit `0bc14643f50d946971715ecdc9349a59d7d65605`
  - `docs/deliveries/P02A_A022_OPEN_ISSUES.md`：Blob `a35021621242e96abc82ba34c337b83bc2ceb2ca`
  - `docs/deliveries/P02A_A02_REMEDIATION_REPORT.md`：Blob `6c56d50b708900c9d03187d5a037fdf3367d1e21`
  - `docs/deliveries/P02A_A02_PROGRESS_AND_HANDOVER.md`：Blob `7226078f0564b34b98f19e786cc44e9cfecf589b`
  - A-02.2 源码基线：`ControlPlane.java`（`f9b9e095dde9ec567a87ce4583980e3af6011eb7`）、`JdbcControlStore.java`（`4fc940e3c2a1e04fe8bf211b132b27c67890d580`）、`LockPlan.java`（`9e46b54f3d4d2d6a7fd01be09b9129a469063581`）、`OutboxDelivery.java`（`318abda31efde64841c5e8f007f149229f70e600`）、`OutboxEvent.java`（`9250b9ee60099570eeccf09d2548ede26a9d2e9c`）

---

## 2. 负责人八项集中方向性意见汇总

| 事项 | 负责人选择 | 方向性含义（不含具体参数自动批准） |
|---|---|---|
| **P1-03** | **A** | 拟采用专用恢复终态码 `RECOVERY_RETRY_DISALLOWED` 区分策略禁止重试与预算耗尽 |
| **P1-02** | **A** | 要求接收端持久化去重必须与业务效果同事务原子提交；目前存在前置缺口 |
| **R1** | **A** | 拟编制版本化 `request_hash` 摘要编码规范与 Golden Vectors |
| **R2** | **A** | 拟制定独立 HTTP `Idempotency-Key` 格式校验规范，与 DB `VARCHAR(191)` 解耦 |
| **R3** | **A** | 业务操作恢复策略与 Outbox 投递策略须显式注入，具体数值仍待逐项批准 |
| **R4** | **A** | `TransactionOutcomeUnknown` 后必须通过独立权威读回确认终态，严禁直接视作回滚 |
| **R5** | **A** | 拟制定 `event_key` 编码版本、事件白名单、Payload 规范化与接收端原子去重契约 |
| **验收门禁** | **A** | 严格按“离线规格修订 → 实现与单测 → ChatGPT 审查 → 负责人审查 → 申请 G0-06 → MySQL 实测 → 最终验收”七步推进 |

- **补充意见**：无。

---

## 3. 拟批准的决策内容（草案）

### 3.1 P1-03｜恢复禁止重试的终态（`RECOVERY_RETRY_DISALLOWED`）

- 拟批准在 WP-03 后续版本化修订中新增专用恢复终态码 `RECOVERY_RETRY_DISALLOWED`：
  - 当 `recover()` 满足 `attempt.replaySafe()==true`、`row.count() < policy.maximumAttempts()`、`policy.retryAllowed()==false`、租约已过期且 `PriorTransaction.ENDED_WITHOUT_COMMIT` 时，可将旧 `Attempt` 与 `Record` 置为 `terminal_failure` 并写入 `outcome_code='RECOVERY_RETRY_DISALLOWED'`。
- **不变边界**：
  - `IdempotencyRecord` 四态（`processing/succeeded/retryable_failure/terminal_failure`）与 `IdempotencyAttempt` 五态（含 `abandoned`）保持冻结，**不得新增主状态**。
  - `attempt.replaySafe()==false` 继续使用 `RECOVERY_NOT_REPLAY_SAFE`；真正达到 `row.count() >= policy.maximumAttempts()` 继续使用 `RETRY_BUDGET_EXHAUSTED`。
  - Outcome 与 `AuditEvent`（`event_kind='attempt_outcome'`）及 Attempt/Record 终态更新必须在同一恢复短事务内原子提交。
  - 需同步核对是否影响 WP-03 §2.7 通用错误映射，并补充对应单元测试向量（含 `reserve()` 重放终态验证）。

### 3.2 P1-02｜接收端持久化去重

- 接收端持久化去重必须归属于实际承载对应业务副作用的持久化事务存储，确保 **稳定 `event_key` 唯一约束 + `immutable event identity` + `payload_hash` 校验 + 业务效果** 在同一持久化事务内原子提交。
- 必须强制检查：
  - 同 `event_key` 且 `immutable event identity` 与 `payload_hash` 一致 → 返回 `DUPLICATE`（不重复产生业务效果）；
  - 同 `event_key` 但 `payload_hash` 或不可变身份冲突 → 拒绝（不得静默覆盖或应用）；
  - `generation` 过期 → 返回 `STALE` 并拒绝应用旧代次副作用；
  - 发送端至少一次重投及未知提交恢复时，由接收端原子去重保证最终效果幂等。
- **前置缺口声明**：经核查当前源码，`OutboxDelivery.AtomicReceiver` 仅定义接口，`OutboxDeliveryTest` 仅使用内存 `HashSet` 测试替身，**当前仓库中不存在任何满足上述条件的真实持久化接收端实现**。本项列为明确前置缺口，**不得假定已实现**，**不得擅自新增数据库表或修改 WP-02 63 张表统计口径**；在获批方案并完成真实持久化验证前，所有缺乏接收端幂等保障的外部副作用保持关闭。

### 3.3 R1｜`request_hash` 版本化编码规范

- 拟编制独立、版本化的 `request_hash` 摘要编码规范，明确覆盖：`operation`、目标路径参数、业务请求字段/字节、前置期望值（如 `expected_*_version`）、字段规范化规则、UTF-8 编码、确定性序列化、SHA-256（小写 64 位十六进制，对齐 `CHAR(64)`）及独立 Golden Vectors。
- 严格区分 `request_hash` 与 `exact-utf8-v1 query_hash`（不共用字段、不共用规范化规则）。
- **不得擅自认定 JCS 已经获批用于所有请求摘要**；具体序列化方案须在规范草案中明确提交批准。

### 3.4 R2｜`Idempotency-Key` 格式校验

- 拟制定独立的 HTTP `Idempotency-Key` 入口校验规范，明确：允许字符集、最小与最大长度（及长度计算单位：字符/码点/UTF-8 字节）、是否禁止空白字符、大小写敏感策略、Unicode 处理策略（如拒绝非 ASCII 或拒绝未规范化序列）、禁止静默 `trim`（不得产生别名）以及超限/非法格式统一返回 `400 VALIDATION_ERROR`。
- 保留 WP-02 表 52 唯一作用域 `(principal_id, operation, idempotency_key)`；明确数据库列宽 `VARCHAR(191)` 不得直接等同于 HTTP 接口格式规范。

### 3.5 R3｜运行策略显式注入

- 严格拆分 **业务操作恢复策略**（`ControlPlane.Policy`：`retryAllowed`、`maximumAttempts`、`lease`、`replaySafe`）与 **Outbox 投递策略**（`OutboxDelivery.Policy`：`lease`、`backoff`、`maximumAttempts`），并要求统一显式注入 `Clock` 与已批准配置源。
- 策略构造函数继续强制参数合法性边界（正 `lease`、非负 `backoff`、`1 <= maximumAttempts <= 9_007_199_254_740_991`）。
- **具体数值均未批准**：各业务接口的 `retryAllowed`、`maximumAttempts`、`lease`、`backoff` 及重放策略具体数值必须单独逐项列表审批，不得凭经验填写默认生产值。

### 3.6 R4｜未知提交恢复协议

- 当 `JdbcControlStore.inTransaction()` 在 `commit()` 或 `rollback()` 抛出异常时抛出 `TransactionOutcomeUnknown`：
  - **严禁将 `COMMIT` 异常直接视作事务已回滚**；
  - 恢复路径必须使用新的已核验物理连接（确认重连可靠性与实例身份）执行独立权威读回（`lockRecord` + `lockAttempt`），核对 `Record` 与 `Attempt` 状态一致性；
  - 若读回为 `SUCCEEDED` / `TERMINAL_FAILURE` → 在当前可见性复核后按已提交终态回放；
  - 若读回仍为 `PROCESSING` 且确认旧事务已真实结束（`PriorTransaction.ENDED_WITHOUT_COMMIT`）且租约过期 → 方可进入恢复条件判断；
  - 若无法确认旧事务已结束或连接读回仍不确定 → 必须保持 fail-closed（返回 `IN_PROGRESS` 或拒绝接管），禁止并发新建 `Attempt`。

### 3.7 R5｜`event_key` 与事件白名单

- 拟制定版本化 Outbox 事件规范，明确：获批事件类型白名单、稳定业务身份字段（`type`、`aggregateRef`、`generation`、`immutableEventRef`）、`generation` 单调/过期语义、`event_key` 编码版本、Payload 规范化与 `payload_hash`（SHA-256）、接收端原子去重、重复事件（`DUPLICATE`）与冲突事件（同 key 异 hash/身份）的拒绝处理。
- 经核查当前源码，`OutboxEvent.Admission` 仅为接口定义，**仓库中不存在任何生产事件白名单或具体 `Admission` 编码实现**，不得将接口存在描述为功能已完成。

### 3.8 验收门禁七步顺序

1. 离线规格修订（形成 WP-03 版本化修订草案及 R1/R2/R3/R5 规范草案）；
2. 后端实现与自动化测试（在获批后实施）；
3. ChatGPT 独立技术审查；
4. 负责人审查阶段交付；
5. 单独申请 `G0-06`（MySQL 8.4 Lab 实例、Schema、账号、迁移、DDL/DML 专项授权）；
6. 获批后执行真实 MySQL 8.4 迁移、字典、并发锁与 `RACE-15-D` 验证；
7. 负责人最终验收 A-02。

> 在完成第 6 步真实 MySQL 验证前，不得将离线测试等同于真实数据库验收。

---

## 4. 适用范围、依赖、安全边界与未决事项

- **适用范围**：仅限独立实验仓库 `zoujunh/OA-Knowledge-Lab` 的 P02a / A-02 共享事务控制面及后续接线准备；不触及正式 OA 仓库与数据库。
- **依赖关系**：P1-03 依赖 WP-03 版本化修订与 `ControlPlane` 接线；P1-02 与 R5 依赖接收端持久化存储归属裁定（不新增表）；R1/R2/R3 依赖各自独立规范与数值审批后方可接入业务 API。
- **安全边界**：`G0-06 = NOT AUTHORIZED` 继续有效；P01-02 冻结文件与 WP-02～WP-09 已验收原件不得修改；业务写入口继续保持关闭。
- **仍未决具体参数**：见 [L-024_OWNER_APPROVAL_CHECKLIST.md](L-024_OWNER_APPROVAL_CHECKLIST.md)。

---

## 5. 最终批准栏（当前未签署）

- **当前状态**：`DRAFT / PENDING OWNER APPROVAL`
- **负责人最终裁定**：`[ 待负责人明确批准 ]`
- **批准范围与附加条件**：`[ 待填写 ]`
- **签署日期**：`[ 待填写 ]`
