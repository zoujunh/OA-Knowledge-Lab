# P01-04 / WP-08｜V0.2 独立技术复审与正式验收支持报告

[ChatGPT（03）/独立技术审查] [P01-04 / WP-08] [审查对象 5b4b0ed85bd4161949536f1255ac0e55e407400d]

- **审查日期**：2026-12-07
- **审查对象矩阵**：`docs/acceptance/P01_IMPLEMENTATION_TEST_MATRIX_V0.2.md`
- **矩阵 Blob**：`9b32ef5c3ab412569bd2ff558aa3a74099b9f0fd`
- **结构校验脚本**：`scripts/validate_wp08_matrix.mjs`
- **脚本 Blob**：`86f680b8ac63a2442040e3f9e63b8d94e8dea2e8`
- **审查基线**：`docs/p01-04-implementation-spec` @ `5b4b0ed85bd4161949536f1255ac0e55e407400d`
- **冻结契约**：P01-02 V0.2.7 @ `0bc14643f50d946971715ecdc9349a59d7d65605`
- **结论**：**PASS WITH CONDITIONS — WP-08 V0.2 文档工作包可由负责人正式验收并关闭；真实运行测试及上游待决事项继续保持关闭/Not Run。**

## 1. 审查范围与独立性

本次由 ChatGPT（03）独立读取 GitHub 固定 SHA 的实际文件，审查 WP-08 V0.2 矩阵、RACE-11 修订、结构校验脚本、Codex 自检/交付报告及 P01-02 冻结语义。审查未把 Codex 自检数字直接视为独立验证结果。

本次仅执行文档和结构层核验；未连接 MySQL、未执行 DDL/DML、未运行 HTTP/并发/崩溃恢复、未安装或运行模型、未访问 Gold/Vault，未修改正式 OA。

## 2. 上轮问题闭环

| 上轮问题 | 本轮处理 | 复核结果 |
|---|---|---|
| BLOCKER：RACE-11 统一初始条件与 C 交错持锁条件冲突 | 将 RACE-11-A/B 与 RACE-11-C 定义为三组独立 fixture；A/B 明确旧业务事务已回滚并释放 Record 锁；C 明确旧业务事务仍执行并持有 Record 行锁。保留各交错步骤与冻结来源链接 | **PASS** |
| MAJOR：静态检查无脚本路径、SHA、命令和可复现入口 | 新增 `scripts/validate_wp08_matrix.mjs`，记录固定 Blob、Node 命令和结构断言；对 GitHub 读取的固定矩阵文本执行等价结构断言 | **PASS WITH SCOPE LIMIT** |
| MINOR：交付报告未包含自身 Blob/最终 SHA | 经复核《多 AI GitHub 协作协议》§7，明确要求报告本身的最终 commit SHA 由推送后的回执或 Issue 评论记录，避免自引用。此前将“报告内必须写自身 Blob”列为缺陷并不准确，本轮予以纠正；最终分支 SHA 由本次负责人验收记录及交付回执提供 | **CLOSED — NOT A DEFECT** |

## 3. RACE-11 专项复核

矩阵现明确：

- A/B 组：旧业务事务 A 已回滚、真实结束并释放 Record 行锁；恢复事务和失败控制事务竞争 Record→Attempt 锁。
- C 组：旧业务事务 A 仍在执行并持有 Record 行锁；恢复事务 R 必须在真实 Record 行锁上等待。
- C 组若 A 提交成功，R 恢复后观察 succeeded，不创建新 Attempt。
- C 组若 A 回滚，R 只能在锁释放后按 A/B 的资格、replay_safe、租约和预算规则接管。
- 三组 fixture 相互独立，不再共用相互矛盾的单一初始条件。

本次只修正 WP-08 执行规格的场景作用域，没有修改 P01-02 冻结文件、冻结 Blob、RACE 编号或业务语义。RACE-11 的真实 MySQL 锁等待仍为 **Not Run**。

## 4. 结构校验

**本地复现命令：**

```bash
node scripts/validate_wp08_matrix.mjs docs/acceptance/P01_IMPLEMENTATION_TEST_MATRIX_V0.2.md
```

脚本覆盖 Markdown fence 配对、W01–W12、API-01～API-21、QR-01～QR-11、RACE 主编号及 RACE-11 三组 fixture 的前置条件，并检查 W09-API16 与 RACE-15-D 存在。

本轮对 GitHub 固定矩阵文本执行了与脚本断言等价的内存结构核验，结果：

```text
WP-08 structural validation: PASS
Markdown fences: balanced (0 markers)
W cases: 12/12 identifiers present
API cases: 21/21 identifiers present
QueryRun cases: 11/11 identifiers present
RACE headings: 22/22 present
RACE-11: A/B and C independent initial states verified
W09-API16 and RACE-15-D: present
```

**证据边界：** 本次内存核验不是声称已在本机 Node.js CLI 执行上述命令。脚本已提交，负责人或后续执行者可在仓库工作树直接运行。脚本属于结构完整性检查，不替代语义审查、SQL/HTTP/并发运行测试。Codex 报告的 28 项锁序、129 条外键、258 个 ID 等统计仍标记为 Codex 自检声明；本次没有独立重跑其全部自定义检查。

## 5. 关键规格一致性结论

- RACE-02、RACE-04 的冻结步骤和断言仍在矩阵中；RACE-04 保持权威失效后索引写失败、主题 unavailable、API-08 423、禁止旧索引 fallback。
- RACE-03/06/07/10 家族及 RACE-11-A/B/C/D 的来源和状态分支保留。
- RACE-13-B 的真实 MySQL 根锁等待仍须真实 observer 取证；若先被前置 Guard/FK 阻塞，不得降级锁或绕过约束。
- QR-01～QR-11 与已验收 WP-07 V0.3-R2 §6.2.4 的分阶段 QueryRun 生命周期要求保持对应。
- RACE-15-D 仍是非阻断补充测试项，不因 WP-08 文档验收而自动执行。
- API-10、API-12、角色/Capability、Scope 历史引用投影、Release 生命周期、模型、性能阈值、Gold/Vault 授权等继续按上游门禁处理，不被本次验收默认为已批准。

## 6. 仍未执行的测试与风险

以下均为 **Not Run**，不得写成测试通过：

1. 真实 MySQL 8.4 连接、DDL、事务隔离、索引/外键锁与根锁交错。
2. 真实 HTTP、API 权限边界、并发 CAS、死锁、超时、未知提交。
3. QueryRun 崩溃恢复、跨进程重放、响应丢失及事务最终状态回读。
4. Java/Node/Python 生产适配器、JCS/Golden Vector 真实集成。
5. 模型推理、真实 Token 回执、性能、成本和 Windows/NTFS 封存故障注入。
6. Gold/Vault 隔离与授权验证。

WP-08 验收只关闭测试策略与验收矩阵的文档编制工作，不授权 P02 业务代码开发、数据库操作、软件安装、模型运行、外部/付费 API、Gold/Vault 访问、正式 OA 变更或合并 main。

## 7. 最终建议

**建议负责人验收 WP-08 V0.2 正式文档版本并关闭 WP-08。** 后续工作转入 WP-09 规格编制；WP-01 整体架构仍需纳入 P01-04 整体审查。P01-04 整体验收、P01-05 与 P02 均不因 WP-08 关闭而自动启动。

---

[ChatGPT（03）/独立技术审查] [P01-04 / WP-08] [审查对象 5b4b0ed85bd4161949536f1255ac0e55e407400d]
