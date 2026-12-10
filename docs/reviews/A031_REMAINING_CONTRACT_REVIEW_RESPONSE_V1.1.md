# P02a / A-03.1｜剩余契约专项研究独立审查整改响应（V1.1）

`[Antigravity Pro / 独立审查整改响应]` `[P02a / A-03.1 剩余契约专项研究 V1.1]` `[原研究 SHA df891ca1dc34e2be54bea18ba876e71c4d95d977｜PR #15 基线 15b827d56a029fc00ef97e10d92f964b8d617662]`

- **响应对象**：ChatGPT（03）对 V1.0 研究交付（`df891ca1dc34e2be54bea18ba876e71c4d95d977`）作出的阶段性独立审查结论 `CONDITIONAL PASS — RESEARCH ONLY` 及 Phase A～Phase G 全部定向修订要求。
- **修订后主报告**：`docs/design/A031_REMAINING_CONTRACT_AND_ISOLATED_DB_RESEARCH_V1.1.md`（V1.0 原件 `docs/design/A031_REMAINING_CONTRACT_AND_ISOLATED_DB_RESEARCH.md` 完整保留不动）。
- **配套候选研究证据**：`experiments/evidence/p02a-a031-remaining-contract-research-v1.1/`（含两份闭合候选 Schema、20 条正负 Golden Vectors 及 `SHA256SUMS.txt`）。
- **范围边界声明**：本轮仅完成研究规格与授权清单文档修订，**零生产代码/测试源码修改、零数据库连接、零 DDL/DML、零账号/权限操作、零 PR 合并**；所有候选方案均标记为 `PENDING INDEPENDENT REVIEW & OWNER APPROVAL`。

---

## 一、逐项整改对账表（Phase A～Phase G）

| 阶段 | 审查要点 | V1.1 整改落实内容 | 落实位置 | 当前状态 |
|---|---|---|---|---|
| **Phase A** | 1. 独立明确 `lab:document:read-content`（WP-03 §2.3(7)），不得把 21 个 API operation capability 等同于完整白名单；<br>2. 明确正文可见性、正文读取 capability 与具体 operation capability 的三层独立关系；<br>3. 合成测试 capability 使用精确白名单，不得用 `fixture:op:*` 前缀放行；<br>4. 区分权威非法 capability（`503`）与合法请求缺授权（`403`）；<br>5. 固定字段长度/类型/首错顺序与测试/生产 Profile 隔离；<br>6. 提供规范 JCS 正负例与实算 SHA-256。 | 1. 明确生产白名单 `PRODUCTION_FROZEN_22` = 21 个 API operation capability + 1 个 `lab:document:read-content`（共 22 项）；<br>2. 建立 Layer A（资源可见层 → 404）/ Layer B（正文读取门禁 capability → 403）/ Layer C（具体 API operation capability → 403）三层独立矩阵；<br>3. 隔离测试白名单 `A031_ISOLATED_FIXTURE_4` 改为精确 4 项闭合枚举（`read-metadata`、`read-body`、`read-content`、`restricted-action`），构造期与生产 Profile 物理隔离；<br>4. 明确权威 Policy 含非法 capability 返 `503`，合法请求缺操作授权返 `403`；<br>5. 固定 10 步首错流水线并归档独立 JSON Schema 与 3 正 8 负实算 Golden Vectors。 | V1.1 第二章、§3.3；`policy-definition-jcs-v1.candidate.schema.json`；`a031-policy-acl-golden-vectors.json` | `PASS (RESEARCH CANDIDATE)` / `PENDING OWNER DECISION` |
| **Phase B** | 保留 14 个根字段，补足全部字符串/数组成员精确长度与字符约束、复合身份、关系表交叉对账、`UNRESTRICTED` 与空 `ALLOW_SET`、历史不可变 ACL 与当前有效授权的区别、首错顺序与正负 Golden Vectors；严禁重写历史 ACL 或扩展为 Wiki 全来源交集。 | 1. 逐字段对齐 `DB-00` 补全 `1..128` 字符、`1..9007199254740991`、`^[0-9a-f]{64}$`、UTF-8 字节序升序与不可空约束；<br>2. 单独成节阐明历史 `acl_version` 永不原地改写，仅唯一 `active` `policy_binding` 且匹配当前 `policy_guard` 的 `acl_version` 生效；<br>3. 归档独立 JSON Schema 与 3 正 6 负实算 Golden Vectors（`ACL-POS-01` 真实锚定 `POL-POS-01` 的 SHA-256）；<br>4. 明确仅限单文档，不扩展 Wiki `final_access_scope_snapshot_jcs`。 | V1.1 第三章；`acl-snapshot-jcs-v1.candidate.schema.json`；`a031-policy-acl-golden-vectors.json` | `PASS (RESEARCH CANDIDATE)` / `PENDING OWNER DECISION` |
| **Phase C** | 1. 区分冻结 `LockPlan` 实体与附属关系表；<br>2. 不得将逻辑 Guard 层等同于物理记录锁顺序；<br>3. 分析第 60 层后读第 20 层附属表的锁序反转风险并给出读写一致的物理锁序；<br>4. 复合实体使用长度前缀稳定键；<br>5. 不得仅以 SQL `ORDER BY` 证明锁序；<br>6. 说明范围扫描、空集合、幻读、绑定新增及闭包扩大/缩小保护与实库验证设计；<br>7. 不擅自新增冻结锁层。 | 1. 明确划分 8 张冻结 `LockPlan` 实体（含 3 张 2 元复合键实体）与 6 张附属关系表，**零新增锁层**；<br>2. 剖析 `experiment_principal` 跨域共享导致的 `Layer 60 <-> Layer 20` 反转隐患，将 Layer 20 附属表前移至紧随 `PRINCIPAL_MAPPING_GUARD(20,0)` 之后、进入 `LOGICAL_DOCUMENT(30,0)` 之前，实现读方 `FOR SHARE` 与写方 `FOR UPDATE` 物理锁序 100% 一致；<br>3. 明确普通一致性读仅用于阶段 0 独立探索（后即 `rollback()`），阶段 1 Locking Read (`FOR SHARE`) 为真正 current-read；<br>4. 强制 Java 按 `LockPlan.ORDER` 排序后逐键主键等值加锁，不依赖 SQL `ORDER BY`；<br>5. 明确 Next-Key/Gap Lock + 根 Guard 串行化 + 闭包变化整体回滚重试，并新增 `A031-LIVE-07`/`08` 实库验证设计。 | V1.1 第四章、§7.2(5) | `PASS (RESEARCH CANDIDATE)` / `NOT VERIFIED (LIVE MYSQL)` |
| **Phase D** | 重新定位 `D-A031-03` 为 A-03.1 阶段有限支持范围（不永久收窄物理多域模型）；细分 7 类场景并严格对齐 `P04-A16`，禁止把所有缺失映射统一归为 `503`。 | 1. 明确 `D-A031-03` 仅为阶段范围，物理表保持多域结构不变；<br>2. 逐项定义 7 类场景：单域正常、多域未批 (`503`)、缺权威依赖 (`503`)、权威损坏/漂移 (`503`)、**健康映射域内已认证主体缺少所需成员映射按 `P04-A16` 返 `404 NOT_FOUND_OR_NOT_VISIBLE`**、主体缺失/禁用 (`401`)、资源不存在/不可见 (`404`)。 | V1.1 第五章 | `PASS (RESEARCH CANDIDATE)` / `PENDING OWNER DECISION` |
| **Phase E** | 1. 将 F-01 定性为已确认的冻结契约实施缺陷（非可选业务设计），明确正文不可见返 `404`、双缺失不可见优先及测试补齐；<br>2. F-02 标为待验证 RR 风险，不描述为已发生越权；<br>3. F-03～F-06 列出缺口/依据/退出条件；<br>4. `CapabilityDecisionReceipt` 完整绑定 WP-04 §7.2 全部冻结字段。 | 1. 将 F-01 明确标为 `MANDATORY FIX`（非可选业务设计），明确 `readsBody` 不可见优先返 `404`、修正 `ReadinessTest` L36 & L68 并补齐 `P04-A13`/`A42`/`A43` 及双缺失回归；<br>2. 将 F-02 准确界定为“待物理适配器验证的 RR 风险”；<br>3. 逐项补齐 F-03～F-06 依据与退出条件，并补全 `CapabilityDecisionReceipt` 全部 9+3 冻结绑定字段（含 `principalId`/`resourceId`/`capability`/`decision` 等）。 | V1.1 第六章、§9.2 | `PASS (TRACKED)` / `BLOCKED (AWAITING IMPLEMENTATION)` |
| **Phase F** | 明确实际执行主体、新建隔离库涉及 DDL 须单批、仅跑 9 份冻结迁移、5 个账号逐表逐操作精确权限、TLS/会话门禁、清理与锁定，以及**不未经授权主动查询受保护历史 schema** 的安全负例验证方案。 | 1. 明确由受控一次性委派窗口（`installation-delegate`）执行建库/建号/授撤权/锁定；<br>2. 明确 `CREATE DATABASE oa_knowledge_lab_a031` 与 9 份冻结迁移涉及 DDL 须负责人单批；<br>3. 给出 5 个账号精确权限矩阵（`oa_a031_readonly` 逐表列出 14 表 `SELECT`；`oa_a031_fixture_writer` 区分 8 张可变表与 3 张不可变快照表，物理禁止不可变表 `UPDATE`）；<br>4. 删除一切主动探测历史 schema 的负例，改为 `SHOW GRANTS` + 新隔离库内第 15 张未授权表及写/DDL `errno=1142` 负例；<br>5. 明确标示本机实时状态为 `NOT VERIFIED (LIVE)`。 | V1.1 第七章 | `PASS (PROPOSAL READY)` / `NOT VERIFIED (LIVE)` / `PENDING OWNER DECISION` |
| **Phase G** | 明确 PR #15 模块级审查与 M1 整体退出分离、先授权再集成、按届时最终验收 SHA 合并、以正式决策原文解冲突，且**不以零文件冲突或方法签名兼容代替实际运行测试**。 | 逐条落实模块级验收与 M1 退出分离、独立授权门禁、届时最终验收 SHA 合并规则及 4 项强制真实联合回归退出证据（完整 Maven、63/64 表双口径、A-02.2 + A-03.1 联合实库回归、路由边界）。 | V1.1 第八章 | `PASS (PROPOSAL READY)` / `PENDING OWNER DECISION` |

---

## 二、仍未解决的阻塞与下一步移交

1. **当前阻塞项（非本轮研究能自行解除）**：
   - 负责人尚未对 `D-A031-01`、`D-A031-02`、`D-A031-03`、`D-A031-05`、`D-A031-06` 作出正式批准（及确认 `D-A031-04` / F-01 必改缺陷整改）；
   - Codex 正在另行推进的 A-04 数值与 JCS 核心整改尚未最终闭环验收；
   - `oa_knowledge_lab_a031` 实库建库、9 份冻结迁移、5 账号授权与 8 组实库并发/权限测试均为 `NOT RUN`；
   - 20 条候选 Golden Vectors 的 Java 17 / Python 3 独立三语言复核均为 `NOT RUN`。
2. **移交状态**：`A-03.1 RESEARCH V1.1: READY FOR FINAL INDEPENDENT REVIEW` —— 移交 **ChatGPT（03）** 开展最终独立审查；未经独立审查通过与负责人明确批准，不执行任何数据库操作或生产代码实施。
