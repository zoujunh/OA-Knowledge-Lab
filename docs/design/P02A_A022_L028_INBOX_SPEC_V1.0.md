# L-028 Transactional Inbox 增量规格 V1.0

适用于 P02a / A-02.2，叠加于固定基线 `6a57441f42bce1d131dbce625f89b6ea16a88977`。依据 L-028 D01–D12、D-R01–D-R08。下列条目补充六份工作包原件，适用范围限同资源数据库接收及合成验证。

## WP-02 物理模型

保留历史九份迁移及有效规格索引中的原件 Blob。DB-06 在 FK-03 完成并通过 63 表校验后独立执行一条 CREATE。扩展版为 56 领域表、8 辅助表、617 列、177 显式键、229 CHECK、129 FK（59 复合）、4 STORED 生成列，10 文件共 193 条 DDL。增量为 1 表、13 列、4 键、9 CHECK。

```sql
CREATE TABLE `transactional_inbox` (
  `inbox_entry_id` VARCHAR(128) NOT NULL,
  `consumer_scope` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `event_key` VARCHAR(128) NOT NULL,
  `event_type` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `aggregate_ref` VARCHAR(128) NOT NULL,
  `immutable_event_ref` VARCHAR(128) NOT NULL,
  `aggregate_generation` BIGINT UNSIGNED NULL DEFAULT NULL,
  `payload_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `envelope_schema` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `disposition` VARCHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `effect_ref` VARCHAR(128) NULL DEFAULT NULL,
  `received_at` DATETIME(6) NOT NULL,
  `completed_at` DATETIME(6) NOT NULL,
  PRIMARY KEY (`inbox_entry_id`),
  UNIQUE KEY uk_1 (`consumer_scope`, `event_key`),
  KEY ix_1 (`aggregate_ref`, `aggregate_generation`),
  KEY ix_2 (`completed_at`),
  CONSTRAINT ck_64_1 CHECK (aggregate_generation <= 9007199254740991),
  CONSTRAINT ck_64_2 CHECK (envelope_schema = 'oa-outbox-event/v1' AND CHAR_LENGTH(envelope_schema) = 18),
  CONSTRAINT ck_64_3 CHECK ((disposition = 'applied' AND CHAR_LENGTH(disposition) = 7 AND effect_ref IS NOT NULL AND CHAR_LENGTH(TRIM(effect_ref)) > 0) OR (disposition = 'stale' AND CHAR_LENGTH(disposition) = 5 AND effect_ref IS NULL)),
  CONSTRAINT ck_64_4 CHECK (consumer_scope IN ('a022.synthetic_receiver', 'b08.search_index_cleanup') AND CHAR_LENGTH(consumer_scope) = CHAR_LENGTH(TRIM(consumer_scope))),
  CONSTRAINT ck_64_5 CHECK (REGEXP_LIKE(payload_hash, '^[0-9a-f]{64}$', 'c')),
  CONSTRAINT ck_64_6 CHECK (CHAR_LENGTH(TRIM(event_key)) > 0 AND CHAR_LENGTH(event_key) = CHAR_LENGTH(TRIM(event_key))),
  CONSTRAINT ck_64_7 CHECK (REGEXP_LIKE(event_type, '^[!-~]([ -~]*[!-~])?$', 'c')),
  CONSTRAINT ck_64_8 CHECK (CHAR_LENGTH(TRIM(inbox_entry_id)) > 0 AND CHAR_LENGTH(TRIM(aggregate_ref)) > 0 AND CHAR_LENGTH(TRIM(immutable_event_ref)) > 0),
  CONSTRAINT ck_64_9 CHECK (completed_at >= received_at)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;
```

作用域只接受固定 ASCII 名称，PAD SPACE 通过独立长度约束拒绝尾空格，ascii_bin 区分大小写。event_key 以二进制 Unicode 排序规则存储，运行时要求由批准的 Admission 按完整不可变事件身份精确重算，禁止前后空白。event_type 同样拒绝边界空白。代次列允许存储 NULL 以表达无代次事件，本轮合成作用域要求显式非空代次，JSON 缺失成员属于坏信封。

## WP-03 接收事务和发送端回执

绑定消费作用域、允许类型、Admission、经核验的目标和领域操作。复用 OutboxEvent 校验信封投影和精确字节 SHA-256。重算稳定键后在已核验连接开始事务。按唯一键 FOR SHARE 做 current-read，始终由唯一索引裁决插入竞争。MySQL 8.4 的 FOR SHARE 仅需 SELECT 权限，满足只追加账本授权。随后按适用 Guard、TopicGeneration、SearchIndexGeneration 与事件闭包顺序核验权威来源并读取现行代次。接收事务不回取发送端 Record/Attempt 锁。

已持久收件先校验完整事件身份、版本和 hash；同键合法异内容返回 CONFLICT；匹配 applied 返回 DUPLICATE，匹配 stale 返回 STALE。未收件的旧代次追加 stale 行，未来代次回滚并返回 RETRY；当前代次在同一事务提交合规效果及 applied 行。CONFLICT 使用现行有效租约/fence CAS 转 DEAD_LETTER，原因固定为 INBOX_CONFLICT。非法信封走 PAYLOAD_INTEGRITY。

1205、1213 和仅发生在收件 INSERT 的目标 uk_1 1062 先整笔回滚，再按有限次数用新核验事务锁内读回。主键及其他约束失败直接报错。提交未知先结束或隔离旧会话，再用独立连接锁内读回；缺行时仍报告未知，避免盲目重放。接收端所有回执基于提交或已确认的权威读回。

## WP-04 技术角色

接收账号对 Inbox 仅 SELECT、INSERT。其他表按实际领域操作逐表授权。夹具装载、只读鉴证及临时锁诊断分离。仅注册合成作用域，不装配 B-08 生产接收器。不启用归档或自动清理。

## WP-06 版本、实库与恢复

静态扫描和字典分别显式支持 history63（既有入口默认）及 inbox64。保留冻结迁移、实例与会话门禁及真实完整对账。增量验证使用独立 Lab 目标，优先保存已有合成数据恢复点。扩展恢复验证应包含结构、Inbox 与同资源效果；空结构证据单独记录。

## WP-07 合成发布链

合成夹具先建立 unavailable 空双指针及完整 FK 父行，再原子绑定匹配 Build/IndexGeneration。旧业务事务写入发布、审计和 Outbox 后故障回滚。恢复控制事务只结束旧 Attempt、写唯一失败 Outcome 并创建后继。后继业务事务独立核验所有权、完整域锁和 Guard；发布并提交后再由接收方确认当前活动双指针与目标索引已失效。跨资源效果和权威写入口维持关闭。

## WP-08 验证追踪

| 授权 | 实施定位 | 验证入口 |
|---|---|---|
| D01–D03、D07；D-R01、02 | WP-03、JdbcTransactionalInbox | INBOX-01～16、锁超时/死锁/唯一键分类及权威来源负向 |
| D04–D06、D11；D-R06、08 | WP-02、WP-06、DB-06、双版本校验器 | 字典、约束变异、恢复及历史文件 Blob |
| D08；D-R07 | WP-03、OutboxDelivery | 合法持久冲突、坏信封、租约 fence、代次及预算 |
| D09、D12；D-R05 | WP-04、WP-07 | 权限收口、跨资源及写入口关闭 |
| D10；D-R03、04 | WP-07 | 四连接 RACE-15-D-FULL 与活动索引保护 |

本次规格决策选用 `FOR SHARE` 与 INSERT 唯一键仲裁。参考 [MySQL 8.4 Locking Reads](https://dev.mysql.com/doc/refman/8.4/en/innodb-locking-reads.html)。
