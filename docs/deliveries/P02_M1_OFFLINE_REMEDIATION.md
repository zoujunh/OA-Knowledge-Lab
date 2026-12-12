# M1 离线整改与第二次实库窗口方案

[Codex Plus / M1 离线整改] [P02 / M1] [独立审查基线 0c8859e4495b3051c98c4065c56459d45693af02]

本轮范围为同一 M1 集成分支的测试源码、staging、夹具与权限方案。联合实库状态保持 **BLOCKED / NOT RUN**，等待负责人批准第二次窗口。

## 联合实库覆盖矩阵

| 用例 | 已实现断言 | 实库状态 |
|---|---|---|
| M1-01 | 四个池分离。控制面、接收端及权威读的越权拒绝，时区漂移驱逐，权威 READ WRITE / REPEATABLE READ、主键共享锁、复核只读快照与归还状态复位 | NOT RUN |
| M1-02 | 在 14 表读仍持共享锁时执行真实控制面 reserve、业务行更新、Outbox 写、回放。核对租约代际、过期 fence 拒绝与当前回执。读写使用不同文档，关联同一主体 | NOT RUN |
| M1-03 | 两次写入同一 Outbox 主键触发 1062，核对前一笔 Outbox 插入、业务更新与 audit 都回滚，预留仍可观察 | NOT RUN |
| M1-04～05 | L-028 冻结 CHECK 负例、PRIMARY 与 uk_1 冲突分类、物理事务回滚 | NOT RUN |
| M1-06～08 | 使用原 L-028 发布夹具与权威处理器，实际两代发布；applied 清理旧索引且当前索引保持 ready；独立连接读取并验证去重；历史发布 stale；故障写后回滚与再次投递 | NOT RUN |
| M1-09 | L-038 C3，逐次检查 14 表 PK 锁、实际 PK 数据与 S,REC_NOT_GAP；同一事务及线程；共享读持锁时观察写方等待 mapping Guard；回滚后无记录锁 | NOT RUN |
| M1-10～11 | L-038 C2，早撤销使输出为零字节；晚撤销在 t_rb 和 t_cmp 之间提交，保留该次已线性化的单一合成字节，随后重读拒绝；记录 receipt、t_ret 和 t_out | NOT RUN |

子进程仅在全部断言返回后写一个完成记录。父进程要求退出码为零且完成记录恰好一次。冻结迁移、生产源码、LockPlan、POM 保持原 Blob。C3 覆盖上表的正向顺序和实际等待，原 L-038 全量锁负例仍以对应历史证据为准。

## 发布夹具与清理

连接通过 M1 专用提供器传入原 L-028 测试夹具，旧库测试保留原连接入口。夹具写方先建合成 Principal、Policy Version/Definition/Guard、Mapping Domain/Guard、Scope，再建 Topic、Page、两代 Build 和 Index，最后发布两代 Publication Event 及相应 Outbox。约束包含 fk_33_1、fk_34_1～3、fk_40_1、fk_39_1～2 和 fk_54_1～3。可空 Model、可选 Review/Validation 和 Candidate Index 指针保持 NULL。

启动前通过 observer 确认 64 表全空。整个窗口仅承载本轮合成数据。收口先退出联合子进程，在事务内将 Topic 的 active Build/Index 成对设 NULL 并将 availability_state 设为 unavailable，满足 ck_39_2/3。Build 的 candidate Index 主键及 hash 成对清空，解除 fk_34_7。控制面同步解除 record 和 attempt 的出入指针，并在同一 UPDATE 恢复对应 CHECK 必需列。删除顺序以冻结 FK 为准。

1. Inbox、Outbox、Publication Event。
2. Index、Build、Page、Topic。
3. Audit、Attempt、Record。
4. Policy Binding、ACL、Access Binding、Scope Member、Scope、Policy Guard、Definition、Version、Membership、Mapping Dependency、Mapping Guard、Domain、Principal、Document。

异常时先尝试结束子进程，再走事务清理，observer 检查 64 张表均为零。即使清理失败，也逐一尝试撤权与锁定新建账号，保留最初错误、清理错误及逐账号收口失败。任何残留均判 FAIL，并锁定后续执行。

## 待批的逐表权限增量

基于 M1 原 7 个角色。以下是实现上实际需要的最小增量，表均限定到负责人批准的唯一 M1 目标，账号限定 loopback 与 REQUIRE SSL。

| 角色 | 新增表 | 最小权限 | 对应用途 |
|---|---|---|---|
| fixture_writer | wiki_page | INSERT、DELETE | 合成 Page 装载及 FK 顺序清理 |
| fixture_writer | wiki_build | SELECT、INSERT、UPDATE、DELETE | 合成 Build 两代发布，从 ready 变 active、旧代变 stale，以及清理 |
| receiver | wiki_build | SELECT | 主键 FOR SHARE 核对活跃 Build 的 epoch、policy、mapping 和状态 |
| receiver | principal_mapping_guard | SELECT | 主键 FOR SHARE 核对当前映射版本与摘要 |

topic_generation、search_index_generation、publication_event 和其他父链均沿用原批准矩阵。observer、诊断、A-02.2 runtime、A-03.1 readonly 权限无新增。执行前后逐账号核对 SHOW GRANTS 并记录 3118。第二窗口的权限审查应同时核对 receiver 在目标 Connector/J/MySQL 上的 FOR SHARE 行为。

## 碰撞处置与第二窗口

建议走**既有 M1 空库继续使用、全新短期账号**。该库已迁移，先由新窗口委派复核固定 TLS、20 字段身份、64 表字典和 64 表零行，再确认旧 7 账号仍锁定且只有 USAGE。建议第二窗口采用同角色的新名称，例如统一前缀 oa_m1r2_，复用库时只建六个运行角色，省去 migrator。新名称及字典复核流程仍需负责人批准并接入运行配置。旧账号保留锁定，既有迁移不重跑。

若现有库身份、结构或零行核验不符，则停止复用。备选方案是由负责人指定一个新的 M1 专用 schema 和新账号，并重新批准一轮 10 份冻结迁移。旧库和历史 Lab 原样封存。新目标的名字、身份和碰撞门禁都需固定到对应的启动配置。仓库中的初建模式保留零碰撞要求，所以会拒绝直接用当前参数接管已存在的库。批准之前，本轮入口只用于 `--preflight`。

## 离线运行

Maven 构建后，`experiments/m1/stage-live.ps1` 将类目录与 7 个依赖 JAR 拷贝到 `backend/target` 之外，写出逐文件 SHA-256 清单。预检子 JVM 严格核验完整类路径、每个文件摘要及关键类链接，对非零退出、缺少完成记录和重复记录均拒绝。路径或摘要漂移在读凭据之前终止。确证清理后的实库执行仍以负责人批准的下一次窗口为准。


## 本轮离线验证结果

- Maven Wrapper 离线 clean verify 通过。203 项登记，169 项实际通过，34 项依各自门禁跳过，零失败、零错误。新增夹具测试校验 Policy/ACL 规范字节、摘要、关联身份及正文和元数据能力。
- staged JVM 先启动，再由真实 Maven clean 移除 backend/target，同一 JVM 继续完成 classpath 完整性和类链接预检。临时移走 JdbcTransactionalInbox.Domain 类文件后，预检以退出码 1 拒绝。文件复位后再次通过。
- 10 份冻结迁移的 inbox64 静态校验通过。清理顺序对账 35 条夹具表间 FK，五条反向关系由提前清空指针解除。这个静态核验及启动演练未执行 DDL、DML 或授权变更。
- 最终联合实库用例完成数为 0。M1 的独立审查状态仍为 PARTIAL PASS / JOINT LIVE DB BLOCKED。
