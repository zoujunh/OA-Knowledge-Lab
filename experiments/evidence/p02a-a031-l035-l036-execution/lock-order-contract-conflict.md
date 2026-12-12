# A-03.1 冻结锁序与闭包差异核验

[Codex Plus / 实施与静态核验] [L-037 Stage B] [c7d29803e4f6f5775cb80d1242992519a936b821]

判定 **BLOCKED**。以下为冻结表结构和事务要求的对账。真实 MySQL 锁图、事务轨迹和性能数据均为 **NOT RUN**。

- L-035 补充契约 §5.2 要求阶段 1 权威数据使用 `FOR SHARE`，冻结实体按 `LockPlan.ORDER` 对预规划完整主键逐键取锁。V2.0 §21 禁止先让范围锁定读获取计划外记录的锁，再以事后回滚证明锁序。
- 冻结 `DB-00__stable_roots.sql` 中 `access_scope_binding` 与 `policy_binding` 的主键均为 `binding_id`，按 `(logical_document_id,status)` 查询 active 集合走非唯一索引。两个表没有将该 active 谓词变成主键等值读的唯一约束。 `principal_mapping_dependency` 的主键是 `(principal_mapping_domain_key,logical_document_id)`。单文档的依赖全集走反向非唯一索引 `ix_1(logical_document_id,principal_mapping_domain_key)`。
- 反例时序。阶段 0 得到文档 D 的既有映射域 M1 和绑定 B1 后回滚。合成写事务在读方获取共享锁前可先获得所需排他 Guard 与文档锁，插入对 D 的另一条依赖 M2，或插入新的绑定 B2，再提交。外键继续合法，冻结结构允许这些记录与既有记录并存。既有 M1/B1 的主键和现有 Guard 修订值可维持原值。阶段 1 对原计划主键逐键执行当前读，能读取 M1/B1 的最新内容，但无法据此判定 M2/B2 是否存在。
- 在阶段 1 对同一谓词实施范围 `SELECT ... FOR SHARE`，InnoDB 可先持有新行及范围相关的锁，Java 得到结果后再判断计划漂移无法撤销已经发生的加锁顺序。 `ORDER BY` 也无法证明下推访问和取锁顺序。 [MySQL 8.4 锁定读与索引范围锁](https://dev.mysql.com/doc/refman/8.4/en/innodb-locks-set.html)
- Guard 和文档锁可阻挡随后遵循协议的写入。要发现取锁前已经提交的集合变化，仍须读取集合或依赖冻结的完整集合变更标识。当前协议没有规定一个覆盖所有相关集合且每次写入必变更的标识。

待裁定的最小候选是明确允许在共享 Guard 和文档串行化屏障建立后，使用独立的新鲜非锁定事务，仅复核完整集合的主键。若集合变化，丢弃该次权威读取并重试，已有权威行仍按原冻结顺序逐键 `FOR SHARE`。裁定时还需明确写侧必须取得的排他屏障、空集合及跨域行为，再以 LIVE-01/03/07/08 证明。此候选未实现，没有改动迁移、隔离级别、LockPlan 或授予额外权限。
