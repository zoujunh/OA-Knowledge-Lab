# P02a / A-02.2｜未决参数与接收端决策

[Codex Plus/后端实施] [P02a / A-02] [847472c68d13cc7cbfbaa83faa04ed7a42de7ec6]

实施分支 `p02/implementation-20261208`，起始本地和远端 HEAD `847472c68d13cc7cbfbaa83faa04ed7a42de7ec6`。 [WP-07](https://github.com/zoujunh/OA-Knowledge-Lab/blob/847472c68d13cc7cbfbaa83faa04ed7a42de7ec6/docs/tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md) Blob `d54794c97ce5a046177bc6f4935b43ba41e987b1` · [WP-02](https://github.com/zoujunh/OA-Knowledge-Lab/blob/847472c68d13cc7cbfbaa83faa04ed7a42de7ec6/docs/design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md) Blob `bfa8df926049c0146d8f0604d67476902b39224f` · [WP-03](https://github.com/zoujunh/OA-Knowledge-Lab/blob/847472c68d13cc7cbfbaa83faa04ed7a42de7ec6/docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md) Blob `f42f5145b060c39a04414992c9c740335014b8e8` · [P01-02 V0.2.7](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md) 冻结 Commit `0bc14643f50d946971715ecdc9349a59d7d65605`。

| 待决项 | 已有约束 | 候选及影响 | 当前状态 |
|---|---|---|---|
| 请求摘要、编码与规范化 | 服务端覆盖操作、路径、业务字段及期望值；WP-02 CHAR(64)；与 exact-utf8-v1 query_hash 分开 | 负责人批准版本化编码、适用载荷与向量，沿 WP-03 做严格 DTO 前解析；新旧版本关联和兼容策略需先设计 | 仅接受已审批上游提供的摘要；生成及入口阻塞 |
| Idempotency-Key 格式及长短 | 已冻结 Header、作用域查重及物理列 VARCHAR(191) | 审批允许字符、长度单位、透明解析及边界，避免出现别名或 silent trim | 不把物理长度当接口格式；由获批入口核验，未启用 |
| 租约、尝试、退避和时钟 | 首次 Attempt 计数 +1，后来每次合法领取 +1，回放 +0；重试预算及操作策略必须核验 | 注入审批后的策略、时钟与按操作参数；退避和死锁重发现按对应策略 | 无缺省策略；租约时长、总上限、退避和具体探针待批准 |
| 失败、未知提交与 Outcome 码 | 迟到 no-op，成功重放需当前可见性，失败控制仅在旧事务有确证后；弃置只允许存在后继 | 指定哪些操作可重放及审批拒绝/终止/弃置分类，明确传入可信旧事务证明的路径 | 确认未知状态保持不接管；没有在线接线，未指定额外 API 对外码 |
| event_key 构造、事件白名单和接收端去重 | 表 56 event_key UK、payload hash、租约/fence；同 key 重投须由接收端抵消重复效果 | 类型与稳定业务身份绑定、可版本化编码；接收端使用其受权存储的唯一键与单事务效果，或支持核验相同键和摘要的原生幂等接口 | 未决。无新增持久去重表或默认接收端；真实副作用禁用 |

所有候选先经负责人决定再进入接线和真实验收。测试夹具中的计时、码值、事件编码和去重集合仅供单元测试。

## P1-02 接收端持久化去重未交付说明（2026-12-08）

- **现状**：`OutboxDelivery.AtomicReceiver` 当前仅定义接口契约；`OutboxDeliveryTest` 中的 `HashSet` 仅为内存测试替身，用于验证发送端至少一次重投与 `event_key` 复用，**不代表**真实接收端已实现“业务效果与稳定 `event_key` 在同一持久化事务内原子提交”。
- **约束**：不得擅自新增数据库表、不得改变 WP-02 63 张表统计口径，也不得假定某种接收端存储方案已获批。
- **状态**：接收端持久化去重维持**未完成 / 待负责人决策**；在获批并完成真实持久化去重验证之前，所有缺乏接收端幂等保障的外部副作用保持**关闭**。
