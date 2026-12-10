# L-028 续执行退出矩阵

| 项目 | 状态 | 验证范围或缺口 |
|---|---|---|
| L-028 / D-R01～08 | BLOCKED | 本续执行报告逐项对账，完整领域与未来事件裁定尚缺 |
| DB-06 / history63 / DICT-64 | PASS | 冻结原件以及历史主库和恢复库证据，本轮静态重算与真实字典计数 |
| P1-02 / INBOX-01～04 / 07～08 / 10～18 | PASS | 实际原子效果、合法冲突、身份与来源拒绝、真实并发及重投。独立 JVM 和既持久结果恢复点范围见报告 |
| INBOX-05 | PASS | 同键在两个批准数据库作用域物理隔离。唯一获准的合成执行路由受固定 scope 约束 |
| INBOX-06 及代次推进持久终态 | NOT RUN | 最新用例编译，MySQL84Lab 停止后未执行 |
| INBOX-09 | BLOCKED | 已提交的 PublicationEvent 无法合法先于同主题权威代次。待可达性或权威来源契约裁定 |
| 1205 / 1213 | PASS | 真 MySQL errno、有限新事务重试与整笔回滚 |
| UK1062 / Other1062 | PASS | 真 SQL 错误经过接收应用分流。目标 UK 的首次观察为空由代理注入，PK 不重试 |
| 未提交来源 / Unknown Commit | PASS | 旧发布与 Outbox 实际未提交且不可见。提交前后代理故障的有/无收件结果均有实测 |
| 非 replay-safe / 一次预算 / 迟到所有者 | PASS | 实际终态、唯一 Outcome 和 Attempt，回执 stale fence CAS 拒绝 |
| 领域闭包 / InnoDB 锁 | BLOCKED | 非空子场景显式及对应 InnoDB 锁已取证。正式贡献链受 Release 门禁阻断 |
| RACE-15-D-FULL | BLOCKED | 真实连续子场景包括回执丢失重投。完整正式领域条件尚未全部满足 |
| 活动索引及接收效果 | PASS | 发布先提交失效，接收仅派生效果。保护活动索引实测。最新新增反例未实测 |
| Recovery | PASS | 历史 12 表非空限定恢复，复验收件行为。新增发布夹具没有覆盖 |
| Permission | PASS | 最后一轮成功连接后已收回临时授权。之后连接失败发生于权限会话创建前 |
| API Boundary / Packaged App | PASS | MVC 实际注册以及 JDBC 关闭的打包环回，多种写方法返回 405 |
| Build 最新全量实库 | BLOCKED | 实库 166 通过、2 旧库跳过。最新离线 144 通过、27 跳过 |
| Independent Review / Owner Acceptance | NOT RUN | 本提交保留为阶段结果，未申请最终验收 |
| A-02.2 退出 | BLOCKED | 受上述正式约束及实库可用性限制 |

## 接收用例逐项

| 用例 | 状态 | 说明 |
|---|---|---|
| INBOX-01 | PASS | 同事务真实接收与孤儿标记 |
| INBOX-02 | PASS | 相同收件的真实重投 |
| INBOX-03 | PASS | 合法事件与同键既持久不同 hash/引用，发送转死信 |
| INBOX-04 | BLOCKED | 错误 stable key/type/null generation、错误 Outbox ID 已覆盖。其余完整权威身份负例待最新实库 |
| INBOX-05 | PASS | 作用域大小写/尾空格拒绝和物理隔离。B-08 生产执行继续关闭 |
| INBOX-06 | NOT RUN | 最新不同 key 用例编译，Lab 未运行 |
| INBOX-07 | PASS | 两真实物理连接竞争与真实 1213 后新连接重试 |
| INBOX-08 | PASS | 持久 STALE |
| INBOX-09 | BLOCKED | 正式已提交来源在当前原子关系下无法超前 |
| INBOX-10 | PASS | 效果写入后故障导致整笔回滚 |
| INBOX-11 | PASS | 收件 INSERT 后故障导致整笔回滚 |
| INBOX-12 | PASS | 回滚后真实重投 |
| INBOX-13 | PASS | 真实 COMMIT 后注入回执故障 |
| INBOX-14 | PASS | 同一发布交错中的真实租约过期、回执丢失和重投 |
| INBOX-15 | PASS | 独立 JVM 识别限定恢复点上的两种终态 |
| INBOX-16 | PASS | 使用新物理连接确认有终态或无终态 |
| INBOX-17 | PASS | 未授权效果、Inbox UPDATE/DELETE 与不适用 scope 拒绝 |
| INBOX-18 | PASS | 实际 MVC 路由及无跨资源装配 |
