# L-032 最终退出矩阵

固定测试源码 `6930d379d4a20adfec53bab3099b0d131d602fa7`。执行结论 **READY FOR FINAL INDEPENDENT REVIEW**。

| 验收项 | 状态 | 实际执行证据 |
|---|---|---|
| L-032 D01～D05 和 L-028 适用断言 | PASS | V1.1、实库分层验收、权限及证据回读 |
| DB-06 / history63 / DICT64 | PASS | 迁移原件，双版本静态，主库和恢复库零差异 |
| P1-02 | PASS | 接收事务与派生效果原子提交，重投及保护边界 |
| INBOX-01 | PASS | 合法首次接收和实际效果 |
| INBOX-02 | PASS | 重投识别既有 receipt |
| INBOX-03 | PASS | 同键异内容持久冲突和死信 |
| INBOX-04 | PASS | 不可变身份冲突、错误 key/type/代次、错误已提交来源、真实跨主题发布拒绝 |
| INBOX-05 | PASS | 数据库 scope 唯一性隔离与非法输入拒绝，应用仅登记获批合成消费 |
| INBOX-06 | PASS | 真实不同事件键，两种已有终态在后续代次稳定 |
| INBOX-07 | PASS | 两真实首次竞争和真实 1213 后重新获取连接 |
| INBOX-08 | PASS | 实测持久 STALE |
| INBOX-09A | PASS | 真实原子发布/回滚和单调权威代次不变量 |
| INBOX-09B | PASS | 有真实 Outbox 的错误未来来源验证失败 |
| INBOX-09C | PASS | 受控 Domain 注入触发通用 RETRY，实库回滚 |
| INBOX-09D | PASS | 实际 backoff、后继 fence 与耗尽死信，回执为受控 RETRY |
| INBOX-10 | PASS | 效果写入后异常导致回滚 |
| INBOX-11 | PASS | Inbox INSERT 后异常导致回滚 |
| INBOX-12 | PASS | 实际回滚后重投 |
| INBOX-13 | PASS | 实际 COMMIT 后注入回执故障 |
| INBOX-14 | PASS | 同一 RACE 场景实际丢失回执及重投 |
| INBOX-15 | PASS | 恢复目标独立 JVM 识别原有收件 |
| INBOX-16 | PASS | 提交有/无终态及 abort 失败保护 |
| INBOX-17 | PASS | 实际权限及非法 scope/错误来源拒绝 |
| INBOX-18 | PASS | 未装配跨资源效果 |
| MySQL 1205 / 1213 / 目标与其他 1062 | PASS | 实际数据库异常及事务回滚，目标键为首次观察注入 |
| RACE-15-D 合成共享控制面 | PASS | 非空来源、真实锁等待图和完整连续交错，独立事务与最终回执 |
| 正式 B-07 贡献链 | NOT APPLICABLE | L-032 D01 保留为正式业务强制门禁 |
| 恢复 | PASS | 限定非空恢复点及两个终态的复验 |
| 最小权限及收口 | PASS | 实际 SHOW GRANTS、锁定及真实拒绝回执 |
| API Boundary | PASS | 实际注册路由和两种 JDBC 配置打包启动、临时应用退出 |
| 最新实库构建 | PASS | 174 通过，2 个历史目标专用方法跳过，0 失败及错误 |
| 最终独立审查 | NOT RUN | 交付后由 ChatGPT（03）执行 |
| 负责人验收 | PENDING OWNER ACCEPTANCE | 独立复审后由负责人裁定 |
