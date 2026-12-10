# P02a / A-02.2｜L-028 实施与阶段证据

[Codex Plus / 后端实施与验证] [P02a / A-02.2] [5af17327e948cdba716d46804184fb3c388b3304]

2026-12-10（Asia/Shanghai）。基线 `6a57441f42bce1d131dbce625f89b6ea16a88977`。**A-02.2 退出仍 BLOCKED。** 本提交可审查 DB-06、JDBC 接收端、发送回执、隔离库接收/发布交错及新增范围的恢复证据。完整 RACE-15-D 和剩余接收矩阵仍待验证。

## 规格、结构和权限

- [L-028 增量规格](../design/P02A_A022_L028_INBOX_SPEC_V1.0.md) 给出 D01～D12 与 D-R01～D-R08 追踪，叠加 WP-02/03/04/06/07/08。精确恢复顺序为九份历史迁移、再 DB-06。原 63 表迁移和冻结规格 Blob 可从 [清单](../../experiments/evidence/p02a-a022-l028-execution/FROZEN_AND_NEW_BLOBS.txt) 核对。弃用候选 DDL 的四条 CHECK 口径，扩展版为 64 表（56＋8）、617 列、177 显式键、85 自动支撑索引、229 CHECK、129 FK（59 复合）、4 STORED。
- 建立独立 `oa_knowledge_lab_a022_l028`，执行 10 份迁移、193 条实际 DDL。独立鉴证连接的 [字典](../../experiments/evidence/p02a-a022-l028-execution/PHYSICAL_DICTIONARY.json) 逐项对账零差异。选择新 schema 以保护既有非空 A-02.2 数据和原始证据。双版本静态检查以及真实字典变异检查通过。
- MySQL84Lab 连接使用既有 CA、TLS VERIFY_IDENTITY、逐物理连接身份和会话核验。Inbox 锁读使用 FOR SHARE，应用账号保留 Inbox SELECT/INSERT 和 Outbox SELECT。夹具账号与接收账号分开，阶段临时授权已撤回。真实负向 UPDATE、DELETE 均为 1142。恢复写入账号撤权并锁定，独立读账号用于字典和重投鉴证。MySQL81 仅做主机侧服务和监听对照。正式 OA、Gold/Vault 和历史 schema 处于本轮 DDL/DML 范围之外。

## 本轮实际验证

- 共享接收组件验证 Outbox 存储来源、原始字节 hash、稳定键和投影；持久收件与派生 DB 效果在同一事务。捕获 1205/1213 和 Inbox 目标 UK 1062 的代码路径有界重试，未知提交走新核验事务的权威 readback。数据库已实测首次接收、重复、陈旧代次、真实首次竞争、效果后异常回滚和重投、真实 commit 后回执代理异常、真实租约过期重投与陈旧 CONFLICT fence 拒绝、坏来源与活动索引保护。接收 scope 的越权物理输入、案例中的 PK 与 UK 1062 和字段/CHECK 变异有独立断言。发送 CONFLICT 与坏信封的不同终态另有发送端用例。
- 四物理连接合成发布子场景实测旧事务暂存发布、Audit、Outbox 后回滚；观察到恢复方带已识别会话 ID 的 Record 锁读；独立读回确认旧 ID 零残留且初始活动指针仍有效。恢复控制事务写唯一 abandoned Outcome 和新 Attempt，后继独立事务提交新的发布，迟到旧执行者拒绝，接收后新活动索引仍为 ready。本用例使用 PROCESSLIST SQL 观测，未导出完整 InnoDB 锁图。正式非空 Snapshot/Entry/Ref、适用 PrincipalMappingGuard、验证与审核事件闭包尚未装载；已生成 [实库 FK 边清单](../../experiments/l028/RACE15D_FK_CLOSURE.json)，该文件包含条件性父边。完整 RACE-15-D 保持 BLOCKED。
- 限定的非空备份恢复覆盖 12 个实有数据表，包含 12 条 Outbox、9 条 Inbox、24 条索引记录等。先持久化只读一致快照，再在 `oa_knowledge_lab_a022_l028_restore` 验证 193 条 DDL，并以 FK 启用、先空活动指针再补合规配对的顺序恢复。来源与恢复导出的字节摘要相同。恢复字典零差异，真实组件读回两个已存在终态并返回 DUPLICATE/STALE。恢复点产生于接收矩阵第二轮之后，覆盖当时的非空接收数据，随后阶段的 RACE 夹具晚于该恢复点。
- Maven 3.9.9 / JDK 17 离线 `clean verify` 发现 163 个 JUnit 方法，161 通过、0 failures、0 errors、2 skipped、退出码 0。跳过的是旧 A-02.2 目标专用测试，继续以历史证据引用。新目标实库 JUnit 为 17 个方法（字典 1、物理约束 2、接收/交错 12、恢复 2），每个方法可含多个独立断言。打包应用在环回实际启动，健康请求 200、写方法 405，进程已停止。Spring 实际注册枚举只发现 `/api/lab/v1/health` 和 `/error` 两个 MVC 路径。

## 未关闭的退出项

接收补测已实测合法事件遭遇持久同键异 hash 后进入 DEAD_LETTER、真实 1205 完整回滚与预算耗尽、真实收件 INSERT 后注入异常的整笔回滚，以及独立 JVM 从恢复库重识别持久终态。剩余专项包括独立的不可变引用/键用例、未来代次预算、接收端明确捕获 1213、应用级 1062 分流、未提交权威发布事件和未知提交无终态分支。正式 RACE-15-D 仍缺上述完整领域夹具、实际隐式锁闭包核对及同一交错内的回执丢失/重投全证据。目前两段实测覆盖发布回滚接管和真实租约重投，最终矩阵分别记录。负责人验收和 ChatGPT（03）最终独立审查待完整退出证据。

[退出矩阵](../../experiments/evidence/p02a-a022-l028-execution/GATE_MATRIX.md) · [证据摘要](../../experiments/evidence/p02a-a022-l028-execution/SHA256SUMS.txt)
