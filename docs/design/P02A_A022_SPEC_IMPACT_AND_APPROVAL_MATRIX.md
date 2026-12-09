# P02a / A-02.2｜正式规格影响分析与负责人集中批准清单

- **状态**：CANDIDATE FOR OWNER APPROVAL（不修改 P01-02 冻结原件与固定 Blob）

---

## 一、Task F：正式规格变更影响矩阵（WP-02～WP-09）

| 正式规格 | 是否受影响 | 需修订/版本化的具体内容 | 原件保留要求 |
|---|---|---|---|
| **WP-02**（V0.2 R1） | **是（增量版本化）** | 新增第 64 张技术辅助表 `transactional_inbox`（`DB-06__receiver_inbox.sql`），明确统计口径：**56 领域表 + 8 辅助表 = 64 表**，+4 显式键（173 -> 177），+4 CHECK（220 -> 224），0 新增 FK（维持 129） | 保留原 63 表与 `DB-00..05`/`FK-01..03` 原件及固定 Blob，不重写历史统计 |
| **WP-03**（V0.3） | **是（增量增补）** | 增补接收端 11 步事务/去重契约；裁定同键不同身份/载荷冲突回执：`OutboxDelivery.Acknowledgement` 是否新增 `CONFLICT`（对应 `DEAD_LETTER`）或以专用异常转入 `DEAD_LETTER` | 保留 API-01～21 既有契约，不擅自更改现有错误码 |
| **WP-04**（V0.2-R1） | **是（局部权限补充）** | 为运行接收角色（如 `oa_a022_runtime`）新增 `transactional_inbox` 的 `SELECT, INSERT` 权限（禁止 `UPDATE/DELETE/DDL`）；鉴证角色 `SELECT` | 不改变既有角色/capability 待决裁定范围 |
| **WP-05**（V0.2 R3） | **否** | `oa-outbox-event/v1` UTF-8 JSON 与 SHA-256 校验已复用既有实现，无需改动模型/JCS 规格 | 保持固定 Blob |
| **WP-06**（V0.4） | **是（校验器口径同步）** | 物理字典对账工具与备份/恢复清单同步支持 64 表基线（兼容历史 63 表基线校验） | 不降低 TLS `VERIFY_IDENTITY`、`FOREIGN_KEY_CHECKS=1` 或实例身份门禁 |
| **WP-07**（V0.3-R2） | **是（局部条目说明）** | 在 §5.3/§5.4 明确 A-02.2 退出包含 `transactional_inbox` 落地、DB 驻留接收闭环及跨资源效果继续关闭；明确 §4.5 合成夹具覆盖 `RACE-15-D` | 不改变 29 项任务依赖顺序 |
| **WP-08**（V0.2） | **是（测试矩阵增补）** | 将 P1-02 19 项接收端测试与 `RACE-15-D` 完整领域断言纳入 A-02.2 验收矩阵 | 保留 WP-08 冻结原矩阵 Blob |
| **WP-09**（V0.2） | **否** | 继续使用 `race15d-*` 隔离合成数据，不触及正式测试集或 Gold/Vault | 保持隔离边界不变 |

---

## 二、负责人集中批准清单（一次审批决策候选）

为避免零散反复询问，以下 12 项构成 **L-028 集中批准候选**：

| # | 决策项 | 推荐批准内容 |
|---|---|---|
| 1 | **推荐接收端方案** | 采纳 **方案 B（MySQL 同事务 `TransactionalInbox`）** 处理 DB 驻留异步效果；**方案 C（保持关闭）** 处理跨持久资源效果（Lucene/文件系统/外部 HTTP） |
| 2 | **实际接收效果范围** | 仅允许 `B-08` DB 派生状态更新（如 `search_index_generation`）及 A-02.2 合成控制面接收验证；严禁替代 `A-03.2`/`A-05.2`/`B-01`/`B-02`/`B-07` 同步权威失效 |
| 3 | **权威存储** | 与接收方业务效果同一物理 MySQL 实例及同一数据库 schema（`oa_knowledge_lab_a022` / 后续运行库） |
| 4 | **是否新增第 64 张表** | **批准新增 `transactional_inbox`**（`DB-06__receiver_inbox.sql`），作为独立增量迁移，不修改 `DB-00..05` 与 `FK-01..03` |
| 5 | **物理统计口径** | 明确声明 **56 领域表 + 8 辅助表 = 64 表**（保留 56+7=63 历史基线对照）；177 显式键、224 CHECK、129 FK、4 STORED 生成列 |
| 6 | **逻辑唯一键** | 正式批准 `UNIQUE KEY uk_1 (consumer_scope, event_key)` 为接收端幂等唯一作用域 |
| 7 | **事务原子边界** | 校验信封 -> 复算 hash -> 锁读/竞争收件键 -> 锁读权威代次 -> 执行 DB 效果 -> `INSERT transactional_inbox` -> 真实 `COMMIT` 后返回 `APPLIED`；跨资源文件系统写仍保持关闭 |
| 8 | **冲突与代次处置** | 同键不同 `immutableEventRef`/类型/聚合/代次/hash 禁止覆盖；批准 `OutboxDelivery.Acknowledgement` 新增 `CONFLICT`（转 `DEAD_LETTER`）；旧代次持久化 `disposition='stale'` 并返回 `STALE`；未来代次不落盘并返回 `RETRY` |
| 9 | **保留与权限策略** | `transactional_inbox` 对运行时仅授 `SELECT, INSERT`（无 `UPDATE/DELETE`）；保留期内禁止删除，后续归档另批 |
| 10 | **RACE-15-D 夹具路线** | 依据 WP-07 §4.5 在隔离 `oa_knowledge_lab_a022` 使用预置父行 + `LockPlan` 全锁序 + `publication_event` + `transactional_inbox` 完成闭环，不提前开放 `API-07` |
| 11 | **规格与脚本修订** | 批准按上表增量版本化修订 WP-02/03/04/06/07/08，并更新 `verify-migrations.mjs` 与 `reconcile-physical-dictionary.mjs` 支持 64 表 |
| 12 | **未决与持续关闭事项** | `B-08`/`B-09` 文件系统/`SEAL-FT` 未验证前保持关闭；正式写 API（`API-01..21`）在各自前置门禁与 A-02.2 最终验收通过前继续关闭 |
