# P02 / M1 基础设施联合验收正式归档记录（L-040）

[Antigravity Pro / M1 最终验收归档与 M2 准备] [P02 / M1 / L-040 → M2] [基线 b2b51fca31285edd4c0f8df11f0340068a527c3f]

- **仓库**：`https://github.com/zoujunh/OA-Knowledge-Lab`（依据 `L-037 D-A04-04` 由项目负责人主动公开；正式 OA 仓库与数据库严格保持私有隔离）
- **正式决策编号**：`L-040`（已核验 `b2b51fc:docs/DECISIONS.md` 最新为 `L-039`，`L-040` 无编号冲突，不覆盖 `L-039`）
- **批准日期**：2026-12-12
- **归档分支与起点**：`docs/p02-l040-m1-final-acceptance`（基于 `b2b51fca31285edd4c0f8df11f0340068a527c3f` 创建，仅归档管理文件、M2 准备报告与结构化证据，零修改生产源码、测试源码、冻结 DDL/迁移、`LockPlan` 或其他分支）

---

## 1. 负责人正式决定原文与授权边界

- **项目负责人批准原文（2026-12-12）**：
  > 正式验收 M1 通过，接受独立审查列明的保留事项。批准完成验收归档，并进入下一阶段准备。

- **决定范围与边界（严格区分负责人原文与范围说明）**：
  - `M1`（系统基础设施联合验收）正式更新为 **`OWNER ACCEPTED`**。
  - 批准完成 `L-040` 正式验收归档，并批准开展下一阶段 **`A-05.1` 与 `B-01` 准备**（`PREPARATION AUTHORIZED / IMPLEMENTATION NOT AUTHORIZED`）。
  - **本次不自动授权 `A-05.1`、`B-01` 或其他任何模块的编码实施**；`A-03.2`、`A-05.2` 继续为 `NOT AUTHORIZED`；PR #13/#14/#15 与 `main` 不修改、不合并；`L-036` 正式发布安全门禁继续保持 `CLOSED`。

---

## 2. 固定验收基线

| 对象 | 固定完整 SHA | 说明 |
|---|---|---|
| M1 最终测试源码 | `73fd4deb0796b93c13eb045ae336510db5d1287f` | 联合测试探针修正为受限 `prepareStatement` 后全通过提交 |
| M1 最终证据提交 | `b2b51fca31285edd4c0f8df11f0340068a527c3f` | `integration/p02a-m1-joint-regression` 当前 HEAD |
| 窗口起点基线 | `1f50d752cb5db56443d52c1011aef2b474718ab3` | 负责人批准的 M1 第二次受控实库窗口起点 |
| 既有正式归档来源 | `L-035` (`dabf6ad`), `L-036` (`7bec88f`), `L-037` (`59f53b9`), `L-038` (`e62b5ef`), `L-039` (`4e35e58`) | 完整保留于集成历史与决策链中 |

---

## 3. ChatGPT（03）独立审查结论与已核验事实

- **独立技术审查结论**：`PASS WITH RESIDUAL CONDITIONS`（基于固定 GitHub 源码 `73fd4de` 与证据包 `b2b51fc` 的独立审查；不冒充 ChatGPT 在 Windows/MySQL 本机重跑）。
- **核心核验与实测记录**：
  1. **联合实库测试 `11/11` PASS**：`M1-01～M1-11` 在 `experiments/evidence/p02-m1-r2/joint-3.log` 与 `acceptance-matrix.json` 全部通过（覆盖双池验证与漂移驱逐、14 表读持锁期间 A-02.2 并发提交与 Outbox 写入、原子回滚、`transactional_inbox` 9 条 CHECK 3819 与 `PRIMARY`/`uk_1` 1062 区分、发布夹具 `applied`/`DUPLICATE`/`STALE`/故障重试、14 PK 物理锁图与 Guard 等待边、C2 提前/锁后撤销线性化）。
  2. **Maven Wrapper 离线 `clean verify`**：发现 `203` 项，实际通过 **`171` 项**、跳过 **`32` 项**（旧库或专项环境门禁跳过），`0` 失败、`0` 错误（`maven-clean-verify.log`）。
  3. **三语言与数值对账**：A-04 `141/141`、Policy/ACL `24/24`、有限 binary64 `41,058` 位型全部一致通过。
  4. **证据摘要独立核验**：`experiments/evidence/p02-m1-r2/SHA256SUMS.txt` **28/28 份证据文件** SHA-256 摘要核验一致。
  5. **64 表清空与 13 账号锁定**：唯一目标库 `oa_knowledge_lab_m1`（`MySQL84Lab` 8.4.13，`127.0.0.1:3307`）事后逐表核验 **64 表全部为 0 行**，前后物理字典 **0 差异**（64 表、617 列、129 FK、229 CHECK）；**13 个账号全部锁定**（原 7 个 `oa_m1_*` + 本轮 6 个 `oa_m1r2_*`，仅剩 `USAGE` 且登录验证返回 `3118`）。
  6. **三次试跑历史完整保留**：
     - 第 1 次（`642dd3ac5e77ab8f597dbf9b962fc7d4a4b2cf48`，`joint-1.log`）：`FAIL` — staging 缺少 OutboxEvent 所需 Jackson 2.15.4。
     - 第 2 次（`8446c1c84fe97c2aa504c99b32824789efacb946`，`joint-2.log`）：`FAIL` — 测试探针误用受限业务连接禁止的 `createStatement`。
     - 第 3 次（`73fd4deb0796b93c13eb045ae336510db5d1287f`，`joint-3.log`）：`PASS` — 改用受限 `prepareStatement` 后全通过。

---

## 4. 必须保留的残余事项与约束

1. **正式 HTTP 受限内容输出未接线 / 未执行**（`NOT RUN`）。
2. **生产环境吞吐与负载压力测试未执行**（`NOT RUN`）。
3. **主动诱发 MySQL `1213` 死锁未执行**（`NOT RUN`）。
4. **`L-036` 正式发布安全门禁继续保持 `CLOSED`**（保留 Spring Boot `3.2.5` 隔离开发限制、2 项 `REQUIRES REMEDIATION`、7 项 `UNKNOWN` 公告与 2 项许可证原文 `NOT VERIFIED`）。
5. **严禁复用已锁定的 13 个 M1 账号及 `L-035` 已锁定账号**；`PR #13/#14/#15` 与 `main` 保持不修改、不合并。

---

## 5. 正式状态约束汇总（L-040 不变量）

| 项目 | 正式状态 | 说明 |
|---|---|---|
| **M1（系统基础设施联合验收）** | **`OWNER ACCEPTED`** | 依据 `L-040` 正式验收通过 |
| **A-03.1（用户身份与权限读取）** | **`OWNER ACCEPTED`** | 保持 `L-039` 验收状态 |
| **P02 顶层正式验收计数** | **`5/29`** | `A-00`、`A-01`、`A-02`、`A-04`、`C-01`（M1 为里程碑，不重复计入） |
| **A-05.1（Raw 根与只读校验）** | **`PREPARATION AUTHORIZED / IMPLEMENTATION NOT AUTHORIZED`** | 批准开展准备，未授权编码实施 |
| **B-01（Source/Topic Mapping 投影）** | **`PREPARATION AUTHORIZED / IMPLEMENTATION NOT AUTHORIZED`** | 批准开展准备，须晚于 `A-05.1` 交付 |
| **A-03.2 / A-05.2** | **`NOT AUTHORIZED`** | 仍未授权启动 |
| **PR #13 / #14 / #15 / `main`** | **不修改、不合并** | 保持受保护状态 |
| **正式发布安全门禁（L-036）** | **`CLOSED`** | 禁止正式业务入口与对外发布 |
