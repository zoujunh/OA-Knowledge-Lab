# P01-02｜最小 API 契约 V0.2.2 修订补丁
- 基线：`65e3356c0d120b43a556b84772b35c9ee80520b2`；候选接口，未实现。

## API-07｜Wiki Build 发布
请求期望值包含 capturedSourceEpoch、expectedPublicationGeneration=N、expectedActiveBuildId（NULL须显式）、candidateBuildId、candidateIndexGenerationId、sourceManifestHash、permissionPolicyHash、Idempotency-Key。服务端推导完整 affected topics。候选索引须 ready 且绑定 E/N/N+1/build/hash。发布事务比较当前 E/N/active build，校验审核、完整来源快照、ACL/policy、claim map 和索引状态；全部成功后原子设置 publication_generation=N+1、active_build/index 指针、availability=available 并写 PublicationEvent。冲突 409；候选未 ready/索引不匹配 423；失败整体回滚。

## API-09｜Evidence Detail
Raw evidence 只校验自身来源。Wiki evidence 必须 evidence→build_id→完整 BuildSourceSnapshot，逐来源重验生命周期、权限、完整替代和 AmendmentScope；不得仅检查当前 evidence 的单一来源。任一必需来源失效/失权/缺失/hash不符/scope unresolved，整个 build 的派生 evidence 均返回 404 NOT_FOUND_OR_NOT_VISIBLE；权威存储不可用 503。

## API-10｜最终引用
每条 Wiki 派生引用执行 API-09 同样的 build 全来源门禁与 claim-level 修订判断，不得仅校验单个 EvidenceAnchor。生成层仍未获批，首轮不执行 API-10 生成流程。

## API-15/16｜职责与创建者身份
按负责人批准方案 A：reviewer!=creator、publisher!=creator；reviewer 可等于 publisher。creator 必须由服务端导入审计事件/DocumentVersion.created_by 唯一权威关联，不接受客户端 actor。审核绑定版本 hash，发布引用最新有效 approved review。

## API-16｜expectedSourceEpochs（P2-09）
affected topic set 由服务端根据 DocumentRelation、WikiContribution、BuildSourceSnapshot 和权威 topic mapping 推导。客户端只能提供完整 If-Match map，例如 `{"topic-a":7,"topic-b":3}`。键集合必须与服务端推导集合完全相等；缺项、多项、未知 topic、非整数或 epoch 不匹配均 409 EXPECTED_SOURCE_EPOCHS_MISMATCH。客户端不得决定失效范围；同一权威事务中对每个受影响主题递增 source_epoch 与 publication_generation、清空 active build/index 指针并置 unavailable；多主题更新同事务全成全败。后续 Build 在失效提交后捕获新的 E/N，target=N+1。

## API-08｜asOf 多通道（P2-15）
普通 /search 禁止客户端指定 asOf。Body 字段（含大小写/别名）、query 参数（含重复项）或任何约定 asOf header（大小写不敏感）出现即 400 CLIENT_AS_OF_NOT_ALLOWED，不得静默忽略。服务端只从不可变 ExperimentConfigVersion 注入 as_of。API-17 只接受 approvedScenarioId，由服务端解析时点。

## 全局锁序（P2-10）
写事务固定顺序：IdempotencyRecord→DocumentVersion/DocumentRelation（稳定 ID）→AccessScope/ACL/Policy（稳定 ID）→TopicGeneration（topic_key）→SearchIndexGeneration/PublicationEvent（稳定 ID）。先推导完整 affected topics。死锁/锁超时整体回滚；仅同幂等键、同 request hash、重新读取权威状态后有界重试。CAS 变化返回 409。
