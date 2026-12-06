# P01-02｜决策追踪矩阵 V0.2.7 修订补丁

- 修订基线：P01-02 V0.2.6 Candidate，固定 HEAD：f4dac0fcc468bba421950aad1dec035dadaf7af0。
- 分支：docs/p01-02-contract-v09。
- 状态：V0.2.7 候选追踪补丁；待第九轮 03 独立复审；未冻结、未实施。
- 不新增或改写负责人批准的 L-007 D-01～D-18、L-008。

## 一、第八轮问题追踪

| 第八轮问题 | 主技术契约 V0.2.7 | 逻辑模型 V0.2.7 | API 契约 V0.2.7 | 验收矩阵 V0.2.7 |
|---|---|---|---|---|
| R08-P1-01 逻辑模型错误定义 SourceTopicMapping 为 API-07 发布输出 | §1.4 明确 SourceTopicMapping 是 TopicMappingManifest 输入 | §1.3 删除冲突定义，明确 SourceTopicMapping 不是发布输出 | §9、§11、§14 明确 API-07 不创建映射成员 | W08-D、W08-B |
| R08-P2-01 API-04/TopicMapping 并发与空映射 | §1.6、§1.8、§1.10、§6.1 | §3 增加 TopicMappingManifest layer 85 锁 | §11 完整成员元组 current-read、映射更新锁闭包扩大整体回滚、空集合拒绝 | W09-LOCK-ORDER-V027、RACE-13-A～D |
| R08-P2-02 mapping/Snapshot/Ref 身份关联 | §1.3、§1.10 | §1.2、§1.3、§7 固定 mapping_id/version 一一对应 | §11、§12、§14 固定 source_entry_key=mapping_id | W08-D、RACE-14 |
| R08-P2-03 Attempt 恢复终态歧义 | §2.2、§2.3、§6.3 | §2 固定 Record/Attempt 合法终态组合 | 继承主契约恢复规则，写 API 受同一状态机约束 | RACE-15 |
| R08-P2-04 DocumentVersion 当前 Inventory 选择 | §4.1.1、§6.4 | §4 增加 inventory_sequence/current_inventory 指针 | §12、§13 增加 API-18/19 双 CAS 与 current 选择 | W05-CURRENT-INVENTORY、RACE-16 |
| R08-P2-05 relations/amendment_scope_refs 双投影同步 | §4.2、§4.3、§6.5 | §5.1 定义双投影等值和事务原子性 | §14 覆盖 API-20/API-21 状态同步 | W05-SCOPE-PROJECTION、RACE-17 |
| R08-P2-06 CapabilityGrant 权威来源和撤销 | §6.6 定义权威来源、Guard 与撤销 | §8 定义 CapabilityDecision 派生模型 | §10、§15 完整 API-01～21 权限登记及撤销事务 | W05-AUTH-API01-21 |
| R08-P2-07 API-04/恢复资格并发测试缺口 | §6.1～§6.5 | §1～§8 | §11～§15 | RACE-13～RACE-17 |

## 二、既有设计与批准决策保护

- L-007 D-01～D-18、L-008 及负责人审批原件不变。
- 特别是 L-007 D-03 的同维度 OR、角色与部门 AND、元数据/正文分离、默认拒绝，已在 capability 判定中明确引用。
- L-008 reviewer != creator、publisher != creator、reviewer 可等于 publisher 原义不变。
- 正式 OA D-009 五态、3 天阈值、D-016 V2.0、D-017、D-018、任务书及九张核心表不变。
- 本补丁不将任何 Lab 候选技术约束标记为负责人已批准。

## 三、测试与验收状态

- W01–W12、RACE-01～RACE-17 均为测试设计；Not Run。
- 本补丁没有执行真实数据库锁等待、事务回滚、API 权限、JCS Golden Vector 或性能测试。
- 第九轮应对 V0.2.7 固定 HEAD 执行只读独立复审。
- 只有负责人可决定是否冻结 P01-02；03 的 A/B 结论不自动等于负责人冻结批准。
