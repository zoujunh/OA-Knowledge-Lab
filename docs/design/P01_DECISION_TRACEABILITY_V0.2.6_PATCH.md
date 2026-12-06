# P01-02｜决策追踪矩阵 V0.2.6 修订补丁

- 修订基线：P01-02 V0.2.5 Candidate，固定 HEAD：3dc4037cf495dbc4b2158f8dcfeb621d0a8b8e40。
- 状态：候选追踪补丁；不新增或改写负责人批准的 L-007 D-01～D-18、L-008。
- 适用范围：OA Knowledge Lab 独立实验系统。

| 第七轮问题 | 主技术契约 V0.2.6 | 逻辑模型 V0.2.6 | API 契约 V0.2.6 | 验收 V0.2.6 |
|---|---|---|---|---|
| R07-P1-01 BuildSourceSnapshot 自失效 | §1 来源输入/Build 生命周期/发布输出分离 | §1 SourceMappingManifest v3、BuildSourceRef | §1 根路径之外继承 API-04/API-07 门禁；SOURCE_SNAPSHOT_STALE | W08-A/B、RACE-12 |
| R07-P2-01 entity_type_rank 不唯一 | §3 每层唯一 rank 表 | §3 实体类型 rank | 继承统一三元锁序 | W09-LOCK-ORDER |
| R07-P2-02 terminal_failure 重试歧义 | §2.1～§2.3 Attempt 状态机与恢复资格 | §2 Attempt/Record 一致性 | §7 幂等规则继承并受主契约约束 | W09 RACE-11-D |
| R07-P2-03 Attestation 有效性选择 | §4.1 current pointer 与 pin 规则 | §4 attestation_version/current_attestation_id | §4 API-19、§5 API-20 | W05-API19/20 |
| R07-P2-04 Scope 多版本/CAS/竞争审核 | §4.2～§4.3 Scope 版本与审核终态 | §5 current_scope_version/current_scope_version_id | §5 API-20、§6 API-21 | W05-API20/21 |
| R07-P2-05 API-18～21 权限矩阵 | §4 生命周期原则 | 继承实体权限边界 | §2 capability 矩阵与默认拒绝 | W05-AUTH |
| R07-P2-06 API 根路径冲突 | §5 阶段边界 | 不涉及 | §1 唯一 /api/lab/v1 | W05 路径负向断言 |
| R07-P2-07 RACE 边界不足 | §1.7、§2、§3 | §1～§5 | §4～§7 | W08-B、W09-LOCK-ORDER、RACE-10D-B、RACE-11-D、RACE-12 |

## 追踪与优先级说明

1. R07-P1-01 通过把 SourceMappingManifest 限定为来源输入投影，并将 Build 生命周期和 Wiki 发布输出移出其 hash，消除“构建状态推进改变自身输入 hash”的循环。
2. R07-P2-01 为同一锁层内每种实体类型分配独立 rank；不再让 PolicyVersion/PolicyDefinition 或 BuildSourceSnapshot/Entry 共用 rank。
3. R07-P2-02 明确 terminal_failure 不可自动重试；retryable_failure 与 abandoned 的新 Attempt 资格必须受操作重试策略、事务原子性和预算共同约束。
4. R07-P2-03 通过 ClaimInventory.current_attestation_id 与 attestation_version CAS，禁止服务端隐式选择多个 Attestation 中的某一个。
5. R07-P2-04 通过 DocumentRelation 当前 Scope 版本指针和 API-20/API-21 CAS，确保只有当前 Scope 版本可审核，且每个版本只有一个终态 ReviewEvent。
6. R07-P2-05 使用服务端 capability 权限矩阵；admin 管理角色不自动拥有正文读取权。
7. R07-P2-06 统一沿用原始 V0.2 API 契约中的 /api/lab/v1，避免与正式 OA API 命名空间混淆。
8. R07-P2-07 新增 Build 发布/来源变更竞态与双向迁移、终态重试负向测试。

## 决策保护

- L-007 D-01～D-18、L-008 及负责人审批原件不变。
- 正式 OA D-009、D-016、D-017、D-018、V2.0、任务书和九张核心表不变。
- 本补丁不将任何候选技术约束标记为负责人已批准。
- W01–W12、RACE-01～12 均 Not Run；追踪完成不等于测试通过。


## R07-P1-01 追加追踪：第二类输入 TopicMappingManifest

source_topic_mappings 从 SourceMappingManifest v3 移至 TopicMappingManifest v1，不能视为删除或发布输出。BuildSourceSnapshot v3 同时捕获两类输入：
- SourceMappingManifest v3：八类来源输入的 source_mapping_version/hash；
- TopicMappingManifest v1：当前 topic 的 topic_mapping_version/hash。

API-04 创建快照不改变两类输入 hash；API-07 必须同时校验两类 hash 和 TopicGeneration CAS；API-07 发布输出不回写两类 hash。验收对应 W08-C、RACE-12B。