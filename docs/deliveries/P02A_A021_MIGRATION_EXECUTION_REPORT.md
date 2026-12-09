# P02a / A-02.1｜迁移盘点与执行状态

[Codex Plus/迁移预检] [P02a / A-02.1] [fbbe2cd5219152fcdcc9b1eab618ce14899845bf]

**真实 SQL 执行 0 条。** `node backend/db/verify-migrations.mjs` 退出 0，以下是静态文本对账。SHA-256 为本次 Windows 工作树文件字节，Git Blob SHA 采用 Git 规范对象。远端 Blob 均与 [ChatGPT 预检](../reviews/P02A_A021_CHATGPT_PREEXECUTION_REVIEW.md) 一致。

| 顺序 | 文件 | Git Blob SHA | 工作树 SHA-256 | 预期语句 | 真执行 |
| ---: | --- | --- | --- | ---: | --- |
| 1 | `DB-00__stable_roots.sql` | `2723be757e5eb29f95c920978c110de7f5cb1945` | `54974c2291f7c245b87950567d4b7ab2b2f356890231b400e27f9f6c6b0363c2` | 16 | Not Run |
| 2 | `DB-01__raw_document.sql` | `68dd9e93d74420685603accf8ad8a7a118809ab7` | `1ce6d7e902a7420eaad1a5d4a2d0d475963aa21942295d336e5e794665942ec0` | 8 | Not Run |
| 3 | `DB-02__mapping_and_scope.sql` | `3ebdc63cf061cef5c566c8343ee879c163a049ed` | `b1e5a6f4aab729227f148af04e8dcf4bd46e365b585e9d322c504d20d729c49e` | 12 | Not Run |
| 4 | `DB-03__wiki.sql` | `2b8cdc0b45efd0692d0a7b2667838157a6f34e1f` | `fd4b3279b264bf955a9014b4f14070245e11ba4c18d56f38d85feb9b76b66b14` | 13 | Not Run |
| 5 | `DB-04__retrieval_and_run.sql` | `9bb05956ba45b913d63cc04844d241dd42cabf27` | `c740011140a1f447e513c73567fd5bfa6afdc934606f2e44c5924999023621c5` | 11 | Not Run |
| 6 | `DB-05__outcome_and_outbox.sql` | `1e5d87c13288d95f926d11aa6fc903f853ec7e1a` | `1f4065b012aa7211ef79a04cf3eabad50e7e83f7d7ce1088b0ee0c9dfc55a161` | 3 | Not Run |
| 7 | `FK-01__acyclic.sql` | `312d13bb455dbc3b1f4640896ea30f0815671013` | `512cef42e03554c3a48dc229b48e82bb95197b97c4bc2580c4b73c96e145b04b` | 102 | Not Run |
| 8 | `FK-02__cycle_base.sql` | `db7d0a2530debc3b6cc913bfa3ff83d91489b49e` | `a27d0d430c05d8d1eea61a8f9bd47ed7e9b5c9a2b7f1e2e8aea7d521a732ecbc` | 15 | Not Run |
| 9 | `FK-03__cycle_pointers.sql` | `4ea90c88dbbfc2d0c3b2ffe4093c1da42ff830f9` | `8058c0867f1c7eaf34d781eb47acb47d6d32acaf582fca454fdbc1843c2e9834` | 12 | Not Run |

核对结果为 DB-00～05 的 16/8/12/13/11/3 表，合计 63（56 + 7），173 个显式 PK/UK/普通键、4 个生成列。FK-01～03 为 102/15/12，129 RESTRICT、59 复合，与 WP-07 附录 A 的双向列序、父键和类型一致。MySQL 自动补建的支持索引属于未来字典对账，不能混同显式 173 条。真实 MySQL 中尚无实例指纹、schema、执行命令、退出码、字典、物理对象或失败现场可记。

[原始静态输出](../../experiments/evidence/p02a-a021-preflight/READ_ONLY_PREFLIGHT.md) · [WP-02](../design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md)


## 续执行结果（2026-12-08）

负责人已成功启动 MySQL84Lab。接口仍为通配地址，Windows 防火墙有效配置文件均停用，服务主体共用，Lab UUID 未能从独立来源读取，当前会话无权落实 Lab 配置变更。因此在主机门禁处停止。详见[主机与网络核验](P02A_A021_MYSQL84_HOST_IDENTITY_AND_NETWORK.md)。

| 步骤 | 执行数与结果 |
| --- | --- |
| WP-06 §8.4 引导、SQL 指纹、Lab schema 和账号 | 0，Not Run |
| DB-00～DB-05、FK-01～FK-03 | 0/9，Not Run |
| 结构字典对账，预期 63 表、173 显式键、129 FK、59 复合 FK | 无真实观测，Not Run |
| 生成列、CHECK、InnoDB/DYNAMIC、字符集、排序规则、唯一性和外键列顺序 | Not Run |
| 数据库约束拒绝、真实身份漂移与隔离区备份恢复 | Not Run |

没有 SQL 命令或 SQL 退出码可记录。迁移文件未调整。继续执行时须先完成主机验收、连接身份登记和实验授权身份接线，再运行原九份 SQL 并采集逐文件退出码及真实数据字典。
