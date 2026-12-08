# P02a / A-02.1｜迁移静态自检更新

[Codex Plus/迁移静态自检] [P02a / A-02.1] [2835a05019cb984deeb72b82adbac7d9fe3b1686]

## 已执行

`node backend/db/verify-migrations.mjs`，退出码 0。读取冻结 WP-02 V0.2 Blob `bfa8df926049c0146d8f0604d67476902b39224f`、WP-07 V0.3-R2 附录 A Blob `d54794c97ce5a046177bc6f4935b43ba41e987b1` 及实际九份 SQL。逐表比对列、类型、长度、NULL/默认、顺序、CHECK、PK、UK 和索引。129 条 FK 核对有序父 PK/UK、列类型/排序规则及 RESTRICT，59 条复合项与冻结元组一致。 [WP-02](../design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md) · [WP-07](../tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md)

| 顺序 | 批次 | 数量 | 检查依据 |
| --- | --- | ---: | --- |
| 1–6 | DB-00、DB-01、DB-02、DB-03、DB-04、DB-05 | 16 / 8 / 12 / 13 / 11 / 3 | 63 张合计，56 张领域表及 7 张辅助表，均已建键才进入 FK 阶段 |
| 7 | FK-01 | 102 | 非循环边 |
| 8 | FK-02 | 15 | 六组循环的基础边 |
| 9 | FK-03 | 12 | 最后安装可空指针及反向 Outcome 边 |

生成列包括 `active_document_version_id`（topic 内 active 版本唯一）、`current_processing_record_id`（每 Record 单一 processing Attempt）及 `outcome_record_id/outcome_attempt_id`（每 Attempt 单一 Outcome，以及实际三列 FK 目标）。所有表达式、STORED、相应 UK 及列序都已对账。循环实例见 FK-02 的 `fk_53_1`、`fk_55_2`，再到 FK-03 的 `fk_52_2`、`fk_53_2`。实际业务初始化仍须先写 Record、插入 Attempt、再设 current 指针。终态按 Audit Outcome → Attempt 反向引用更新。 [迁移文件和只读说明](../../backend/db/README.md)

## 可重复性与风险

- **P1，门禁**。脚本在相同版本的新空 schema 中提供确定的执行顺序；SQL 自身没有在已建对象上重复运行的幂等能力。MySQL DDL 可能隐式提交，半途失败不能假设整批回滚。复现条件为已成功执行部分 CREATE/ALTER 后从第一步重跑。现有说明要求隔离 schema、逐语句外部证据账本、核对实际字典以及获批恢复计划，不能自动盲重试。待负责人批准具体执行与恢复流程。
- **P2，运行验证缺口**。静态验证只检查规范与文本一致。生成列与 CHECK/FK 的真实 MySQL 8.4 接受性、16 KiB 页、索引实际字节边界、排序规则与 NULL/UK、SQL mode、初始化数据顺序和部分失败恢复需要在独立 Lab 观察字典及失败场景。尚无本轮运行证据。

## 交付状态

九份 SQL、冻结规格与统计口径未改动。本项无新增测试源码；B 项静态通过。C Maven 构建、D MySQL、DDL/DML 和并发 Not Run。G0-05、G0-06 尚未授权。固定审查基线见顶部，最终交付 Commit 见 [集中整改报告](P02A_CODEX_CONSOLIDATED_REMEDIATION_REPORT.md) 和 GitHub 交接回执。
