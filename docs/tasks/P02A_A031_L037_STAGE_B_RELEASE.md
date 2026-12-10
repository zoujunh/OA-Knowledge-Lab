# P02a / A-03.1｜L-037 Stage B 正式实施放行任务书

`[Antigravity Pro / Stage B 放行归档] [P02a / A-03.1 / L-037 D-A04-05] [6e73df8d9c30cf2ccd79ecac2c2a9cfe138cb5ae]`

- **正式放行依据**：`docs/DECISIONS.md` → `L-037`（`D-A04-05`、`D-A04-03`），以及持续有效的 `L-035`（`dabf6ad632089ddd0a9d443e12ed8774bf3a595a`）与 `L-036`（`7bec88f75cd86e25f9655bf43108c0ea0bfae371`）
- **实施责任方**：Codex Plus
- **独立审查方**：ChatGPT（03）
- **最终验收方**：项目负责人
- **启动前置门禁**：本轮 `L-037` 正式归档通过 ChatGPT（03）独立核验并确认启动门禁后，Codex 即按原 V2.0 集中实施任务书启动 Stage B，无需负责人重复审批 `L-035`、`L-036`、`L-037` 已明确授权的事项。

---

## 1. Stage B 正式实施范围

1. **F-01～F-06 整改与回归**：修复 `ReadAuthorization` 正文不可见返回 404（F-01）及既有错误测试断言，补齐 `P04-A13`/`P04-A42` 等回归，落实 F-02～F-06 全部退出条件。
2. **PolicyDefinition 与 ACL Snapshot 正式解码**：严格实现 L-035 冻结补充契约 `policy-definition-jcs-v1`（22 正式 / 4 隔离测试能力名构造期隔离）与 `acl-snapshot-jcs-v1`（14 闭合字段、完整复合身份、不可变历史快照、双向 `AccessScopeMember` 集合对账），落实 `D-01～D-04`。
3. **正式 24 条三语言向量及补充测试**：在 L-033 批准环境（Java 17、Node `24.24.0` / npm `11.21.3` / `canonicalize@5.1.0`、Python 3 @ `32a48195b9b20fe67b1795e39e4509f14d860b45`）执行全部 24 条向量及 `1` / `1.0` / `1e0` / `1.5` 精确整数词法核验。
4. **14 表真实权威读取闭包与并发控制**：实现独立探索事务 + 真正 current-read 权威事务、Guard 串行化、按 `LockPlan.ORDER` 与复合键长度前缀编码逐键加锁、闭包变化整体回滚与有界重发现、`CapabilityDecisionReceipt` 完整绑定与输出前重授权。
5. **隔离数据库与真实权限/并发测试（`LIVE-01～LIVE-08`）**：
   - **唯一允许目标**：`MySQL84Lab`（`127.0.0.1:3307`）新建隔离库 `oa_knowledge_lab_a031`（执行既有 9 份冻结迁移，63 表 / 129 FK，零新增或修改迁移脚本）；
   - **五账号精确上限**：严格遵守 L-035 授权上限（`oa_a031_migrator`、`oa_a031_readonly`、`oa_a031_fixture_writer`、`oa_a031_observer`、`oa_a031_diagnostic`）；
   - 完成并发撤销、闭包变化、权限拒绝与物理锁序真实 MySQL 验证；
   - 执行 100% 合成数据清理、权限撤回（`REVOKE`）与账号锁定（`ACCOUNT LOCK`），保护 `MySQL81`、正式 OA 及既有 6 个历史 Lab schema。
6. **全量回归与 GitHub 证据交付**：依据 `D-A04-03` 临时交付例外，以真实远端实施分支（`p02/a03-1-a04-foundations-20261210`）、固定源码 SHA、固定证据 SHA 交付审查。

---

## 2. 严格禁止事项

- **不扩大数据库、账号、DDL、DML 或环境权限**（不触及 `MySQL81`、正式 OA 或历史 6 个 Lab schema）。
- **不授权 M1 合并**（不合并 PR #13/#14/#15，不创建集成分支）。
- **不关闭 L-036 正式发布安全门禁**（继续在 Spring Boot 3.2.5 受控隔离 Lab 范围内测试，不升级生产依赖）。
- **禁止破坏性 Git 修复**（不 force push、不改写历史、不关闭重开 PR 或新建替代 PR）。
- **不提前批准** WP-04 未决正式角色映射、正式认证、A-03.2、Release/InputReference、API-10、模型或 Gold/Vault。
- **本归档任务本身未执行任何 Stage B 实施或数据库操作**；A-03.1 当前状态为**已授权待启动 / 尚未实施 / 尚未验收**。
