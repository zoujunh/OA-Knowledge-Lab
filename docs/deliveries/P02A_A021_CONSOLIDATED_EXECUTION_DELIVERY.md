# P02a / A-02.1｜集中执行交付与实库阻断

[Codex Plus/执行与证据交付] [P02a / A-02.1] [a242c6bb6dce7ba293b725cac575a69061d9b68c]

结论为 **BLOCKED，未申请 A-02.1 验收**。2026-12-09（北京时间），在已验证的本机 MySQL84Lab 上按固定顺序执行。DB-00 至 DB-03 成功（49 条 DDL），DB-04 前 9 条成功，第 10 条收到 MySQL errno 1064、SQLSTATE 42000。立即停止，DB-04 第 11 条、DB-05、FK-01 至 FK-03 未执行。独立鉴证连接确认 58 张表、0 条外键、0 条复合外键、157 个实际索引键、1 个 STORED 生成列与 200 个 CHECK。固定文件未修改。

[逐语句实库执行日志](../../experiments/evidence/p02a-a021-execution/REAL_MIGRATION_EXECUTION.log) · [独立实库字典](../../experiments/evidence/p02a-a021-execution/PARTIAL_DICTIONARY.tsv) · [SHA-256 清单](../../experiments/evidence/p02a-a021-execution/SHA256SUMS.txt)

## 冻结 DDL 阻断

失败位置为 DB-04 第 10 条、retrieval_candidate，定义始于 183 行。195–196 行的两个 CHECK 在表达式中使用未引用的 rank。独立鉴证连接的 INFORMATION_SCHEMA.KEYWORDS 返回 RANK / RESERVED=1，与 MySQL 8.4 手册一致。列定义和唯一键已引用标识符。建议评审最小修订为仅引用两个 CHECK 中的 rank 标识符，保留列名、表达式含义、约束名及统计口径。当前未修改或重试冻结 SQL。待定向修订获批后，从隔离恢复点或经批准且逐对象核对的恢复路径继续，禁止对 58 个已落盘对象盲目重跑。[冻结 DB-04](../../backend/db/migrations/DB-04__retrieval_and_run.sql#L195) · [MySQL 8.4 保留字](https://dev.mysql.com/doc/refman/8.4/en/keywords.html)

## 批次结果

| 文件范围 | 状态 | 实际结果 |
| --- | --- | --- |
| DB-00、DB-01、DB-02、DB-03 | PASS | 16、8、12、13 条完成；各文件 SHA 与固定清单一致。 |
| DB-04 | FAIL | 9 条完成，第 10 条 1064 后退出。这一批不计成功。 |
| DB-05、FK-01、FK-02、FK-03 | NOT RUN | 保留原顺序，未运行任何后续语句。 |

实际尝试 59 条 DDL，其中 58 条完成，最后一条失败。全程连接外键检查为 1，已通过每批前核验。DDL 存在隐式提交，58 个已落盘对象原样保留。空 schema 的迁移前恢复点保存在受控 Lab 备份目录，摘要 07df34ab57a82399aee12f1dd90637d56052f2fa8066e6736df3f7a8fc54de7f。该证据是空结构恢复点，迁移后备份和独立目标恢复均未执行。

## 门禁与退出条件

| 项目 | 状态 | 依据和限制 |
| --- | --- | --- |
| 宿主与 L-016 | PASS | Enterprise 25H2 26200.9457，WU/CBS 待重启清除；按负责人限定接受单一已签名 Gaming Services 挂起项。WP-06 V0.4 为 L-016 正式接受的同一 Blob。 |
| A-01 依赖与技术选择 | PASS | [A-01 负责人验收](https://github.com/zoujunh/OA-Knowledge-Lab/pull/12#issuecomment-7551477608)；负责人在执行聊天中明确选择 8.4.13.1 安装包、独立虚拟账号、3307、禁用 X、专属 schema、环回 TLS、分权账号及 Connector/J 26.10.0 + HikariCP 5.0.1。L-025 为执行授权，确定的候选由负责人另行批准。 |
| 服务、数据目录和网络 | PASS | 独立服务 SID 与实际运行令牌、180 个数据目录对象 DACL、仅 127.0.0.1:3307、有证书的 TLS、X 无监听；Public 有效，已保全原防火墙回滚点。没有对另一物理设备做入站探测。 |
| MySQL81 保护性回归 | PASS | PID 7652、子 PID 9112、3306 和 33060，注册二进制/配置/datadir 摘要一致。确认用户所述现有服务仅本机依赖，Public 入站 Block 出站 Allow，规则数仍 1425，本机开发端口正向探测保留。未连接 MySQL81。 |
| 安装管理委派及独立引导 | PASS | 首次尝试在本地 CA 摘要校验处无连接停止（硬编码摘要缺三位）。第二次 TLS 连接后在版本检查处无写入停止。独立核对签名二进制的文件版本 8.4.13.1 与自身报告的服务器版本 8.4.13 后，第三次通过同一会话核验并创建独立引导和授权者；管理连接随即关闭。 |
| 账号边界 | BLOCKED | 独立引导、授权者、迁移、应用、只读鉴证账号实际创建。引导/鉴证访问 mysql.user 被 1142 拒绝；鉴证角色写入被 1142 拒绝。迁移器 DDL 正向通过。应用账号真实连接及漂移测试已执行，应用 DDL 拒绝项位于停止点之后未运行。 |
| Connector/J、HikariCP | PASS | Connector/J 真实 TLS 和同会话身份核验；HikariCP 实库实验借出会话 15，故意改时区后再次借出，实验检查器拒绝并淘汰，无业务 SQL。替换会话 16 重新核验 TLS、身份和 UTC。此为独立运行程序，应用启动路径仍未接线。 |
| 实库迁移 | FAIL | 4/9 文件完成，DB-04 部分执行后 1064。 |
| 完整数据字典 | FAIL | 目标 63/129/59/173/4，实测 58/0/0/157/1。对已建表的引擎、行格式和排序规则机器输出见 TSV。WP-02 全量对账不完整。 |
| 真实结构约束拒绝 | NOT RUN | 未执行全套 FK/复合 FK/UK/CHECK/生成列验证。只读账号的拒绝不代替结构约束测试。 |
| 备份及隔离恢复 | NOT RUN | 仅有迁移前空 schema 恢复点，未做迁移后备份和独立目标恢复。 |
| 后端构建 | PASS | JDBC 依赖变更后 clean verify 退出 0，141 通过、0 失败/错误/跳过，JAR 含 Connector/J 26.10.0 与 HikariCP 5.0.1，无 protobuf/X 依赖。后续实库操作使用单独运行程序，未再改生产代码。 |

## 交接与范围

在 Lab 停止后续写入，保持服务仅回环可用及失败现场。未访问正式 OA、Gold/Vault 或 MySQL81 数据。冻结规格、契约与 SQL 留在原 Blob。交由 ChatGPT（03）集中复核已完成证据和冻结 DDL 阻断。只有负责人批准版本化修订及恢复路径后，才继续后续批次。A-02.2 未启动。
