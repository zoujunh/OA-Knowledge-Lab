# P02a / A-02.2｜实施、真实验收矩阵与并行主线建议

- **状态**：DESIGN & PLAN CANDIDATE（本轮所有待测项均标注 `NOT RUN`）

---

## 一、Task G：P1-02 与 RACE-15-D 完整真实验收矩阵

> **重要声明**：以下全部 20 项测试均为待实施验收用例，本轮**未连接数据库、未执行任何测试**，当前状态全部为 **`NOT RUN`**。

| 用例编号 | 测试场景 | 预期结果与核心断言 | 当前状态 |
|---|---|---|---|
| `INBOX-01` | 首次合法接收 | 信封、hash、代次校验通过；DB 效果与 `transactional_inbox(applied)` 同事务提交；返回 `APPLIED` | `NOT RUN` |
| `INBOX-02` | 同键同身份同 hash 重投 | 命中已提交行，零二次 DB 效果，返回 `DUPLICATE`（即使聚合代次已前进） | `NOT RUN` |
| `INBOX-03` | 同键不同 `payload_hash` | 拒绝覆盖与执行效果，返回 `CONFLICT`（发送端转 `DEAD_LETTER`） | `NOT RUN` |
| `INBOX-04` | 同键不同 `immutableEventRef` | 即使 `event_key` 与 `payload_hash` 看似相关，因 `immutableEventRef` 不同必须拒绝冲突 | `NOT RUN` |
| `INBOX-05` | 不同 `consumer_scope` 隔离 | 同一 `event_key` 在不同 `consumer_scope` 各自独立应用一次，互不阻塞 | `NOT RUN` |
| `INBOX-06` | 不同 `event_key` 独立 | 同作用域不同 `event_key` 各自独立提交，互不覆盖 | `NOT RUN` |
| `INBOX-07` | 并发重复接收 | 两独立物理连接同时投递同一 `(consumer_scope, event_key)`；`1062`/行锁仲裁后仅 1 次效果、另一方读回 `DUPLICATE` | `NOT RUN` |
| `INBOX-08` | 旧代次（`STALE`） | 锁内 `current-read` 判定 `generation < authoritative_generation`；零效果，落盘 `stale` 并返回 `STALE`；重放仍返回 `STALE` | `NOT RUN` |
| `INBOX-09` | 未批准未来代次 | `generation > authoritative_generation`；零效果、不写终态，返回 `RETRY` | `NOT RUN` |
| `INBOX-10` | 效果写入后异常 | DB 效果写入后在写 `transactional_inbox` 前抛异常 -> 整笔回滚，效果与收件均 0 残留 | `NOT RUN` |
| `INBOX-11` | 收件写入后异常 | 写 `transactional_inbox` 后、`commit()` 前抛异常 -> 整笔回滚，效果与收件均 0 残留 | `NOT RUN` |
| `INBOX-12` | 收件与效果共同回滚 | 独立读回连接确认两表均无部分提交；后续合法重投可重新完成 | `NOT RUN` |
| `INBOX-13` | 真实提交后回执丢失 | 注入 commit 后通信异常；独立读回确认 `APPLIED` 已落盘 | `NOT RUN` |
| `INBOX-14` | 发送端租约到期重投 | 发送端对 `INBOX-13` 场景重投；接收端返回 `DUPLICATE`，发送端推进至 `DELIVERED`，效果仍为 1 次 | `NOT RUN` |
| `INBOX-15` | 接收端独立 JVM 重启 | 进程退出后由独立 JVM B 读取持久 `transactional_inbox` 继续去重，不依赖内存状态 | `NOT RUN` |
| `INBOX-16` | 未知提交权威读回 | `TransactionOutcomeUnknown` 后以新 verified 连接按 `(consumer_scope, event_key)` + 完整身份读回终态 | `NOT RUN` |
| `INBOX-17` | 未获授权接收拒绝 | 非法/越权 `consumer_scope` 或 `oa_a022_observer` 写收件箱 -> 权限/校验拒绝（`errno=1142` 或安全异常） | `NOT RUN` |
| `INBOX-18` | 跨持久资源路径保持关闭 | 验证未具备原生幂等的外部/文件系统副作用入口继续保持关闭 | `NOT RUN` |
| `RACE-15-D-FULL` | 完整领域夹具与 `RACE-15-D` 全断言 | `Record->Attempt->PolicyGuard->TopicGeneration->SearchIndexGeneration->PublicationEvent->AuditEvent->Outbox` 锁序；`performance_schema.data_lock_waits` 真实锁等待；`T_old` 回滚零残留；`T_recovery` 接管唯一后继；迟到 `T_old` 拒绝；`Outbox -> TransactionalInbox` 首次 `APPLIED` + 重投 `DUPLICATE` | `NOT RUN` |
| `DICT-64` | 64 表物理字典与备份恢复 | `DB-06` 迁移后 64 表 / 177 显式键 / 224 CHECK / 129 FK 对账零差异，及 `FOREIGN_KEY_CHECKS=1` 备份恢复验证 | `NOT RUN` |

---

## 二、Task H：可并行任务与主线效率分析（依据 WP-07 §8.1）

| 并行候选 | WP-07 §8.1 正式依赖 | 依赖当前状态 | 已有源码与测试基础 | 是否可立即并行 | 可独立推进范围与严格关闭边界 |
|---|---|---|---|---|---|
| **`A-03.1`**（Principal/Guard/Capability 只读基础） | 仅依赖 **`A-02.1`** | **已满足**（`L-027` 已正式验收 A-02.1） | `ReadinessTest`、`AuthorizedRawReader`、`ReadAuthorization` 已有只读基础 | **是（可立即并行）** | 可独立实施并验收只读 Principal/Policy/ACL/Guard 加载与 Capability 计算；**严格保持只读，不开启 `A-03.2` 写路径** |
| **`A-04`**（JCS / SHA-256 / StrictJsonPrevalidator） | 仅依赖 **`A-01`**（真实持久化需 `A-02.1`） | **已满足**（PR #12 已验收 A-01，`L-027` 已验收 A-02.1） | `JcsCanonicalizer`、`ContentSha256`、`StrictJsonPrevalidator`、`JcsContentIdentityTest`（44 项）已存在 | **是（可立即并行）** | 可独立补齐字节级 Golden Vector 对账与静态组件验收；**不直接接入未授权业务写路径** |
| **`C-01`**（Vue/TS/Vite 工程与会话外壳） | 仅依赖 **`A-01`** + 批准工具链 | **已满足**（PR #12 已验收 A-01） | 尚无前端工程目录；可基于 `LabWebConfiguration` / `ApiResponse` / `traceId` 契约搭建 | **是（可立即并行）** | 可独立搭建 Vue 3 + TS + Vite 工程外壳、路由、错误映射与 `traceId` 展示；**具体业务 API 对接等待各自 `C-00` 契约与后端写入口验收** |

---

## 三、待负责人批准后的推荐实施顺序

1. **负责人签署 `L-028`**（批准第 64 张辅助表 `transactional_inbox`、`CONFLICT` 回执枚举、`RACE-15-D` 合成夹具路线及增量规格修订）。
2. **Codex Plus 实施**：
   - 新增 `DB-06__receiver_inbox.sql` 并更新 `verify-migrations.mjs` / `reconcile-physical-dictionary.mjs`（64 表口径）。
   - 在 `OutboxDelivery` 增加 `CONFLICT` 处置，实现 `JdbcTransactionalInbox`（11 步同事务接收契约）。
   - 在 `A022MysqlRuntimeTest` 补齐 `INBOX-01..18` 与 `RACE-15-D-FULL` 真实 MySQL 测试（含 `performance_schema.data_lock_waits` 取证）。
3. **并行推进**：Antigravity Pro 推进 `C-01` 前端外壳，Codex Plus 可并行收尾 `A-03.1` 与 `A-04` 只读/静态验收。
4. **独立复审与验收**：ChatGPT 独立复审 PR #13，通过后由负责人正式验收 A-02.2，解锁 `B-01`、`A-03.2` 等后续写路径。
