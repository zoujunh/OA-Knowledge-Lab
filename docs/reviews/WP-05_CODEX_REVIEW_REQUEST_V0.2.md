# Codex 独立审查任务｜WP-05 V0.2 Revision Patch

- **审查角色：** Codex Plus（独立技术审查，不承担本轮修订）
- **审查对象 Commit：** `de39971bb0a5b4d1374b6c145c5b9458fbccb7a8`
- **审查文件：** `docs/reviews/WP-05_V0.2_REVISION_PATCH.md`
- **原始规格：** `docs/design/P01_MODEL_RUNTIME_JCS_SPEC_V0.1.md`
- **第一轮审查：** `docs/reviews/WP-05_CHATGPT_INDEPENDENT_REVIEW_V0.1.md`
- **冻结契约：** `docs/p01-02-contract-v09` @ `0bc14643f50d946971715ecdc9349a59d7d65605`
- **工作分支：** `docs/wp05-v02-revision`
- **审查性质：** 只读规格复核；不得修改被审查文件。

## 任务目标

独立判断 V0.2 Revision Patch 是否真实、完整、准确地关闭第一轮审查的 P1-01、P1-02、P1-03，并补齐 P2-01、P2-02、P2-03、P3-01。不要因修订文件写了“已补”就视为问题关闭；必须对照冻结技术契约、逻辑模型、物理 DDL、API 矩阵和原始审查证据逐条核对。

## 必须读取的输入

1. `docs/reviews/WP-05_V0.2_REVISION_PATCH.md`
2. `docs/design/P01_MODEL_RUNTIME_JCS_SPEC_V0.1.md`
3. `docs/reviews/WP-05_CHATGPT_INDEPENDENT_REVIEW_V0.1.md`
4. `docs/design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md`
5. 冻结分支 `docs/p01-02-contract-v09` 的七份冻结文件；以 P01-04 任务书列出的固定 Blob SHA 为准。
6. `docs/tasks/P01-04_IMPLEMENTATION_SPEC.md`、`docs/DECISIONS.md`、WP-03 API 矩阵及相关 R03/R05/R07/R08 研究资料。

## 审查重点

### A. P1-01 ModelRuntimeIdentity
- Profile 字段是否完整且类型明确？
- artifact_digest、weights_digest、ModelArtifact.digest 是否区分清楚？
- null、空字符串、缺失字段是否唯一且一致？
- 身份前像文件是否可持久化、可寻址、可验证？是否存在数据库字段缺失导致的追溯断点？
- provider/model_name/tokenizer 等字段映射是否与 DDL 的类型和长度兼容？
- 是否存在自引用、循环依赖或身份摘要不确定？

### B. P1-02 Tokenizer / token_count
- ChunkRecord.token_count 的唯一含义是否与物理 DDL 及 chunker_version 语义一致？
- special token 是否明确？
- 模型专属 token_count 是否覆盖最终真实模型输入？
- ExperimentRun sidecar 是否能以 run_id、chunk_id、model_ref/digest、tokenizer identity 完整追溯？
- DDL 没有 artifact_ref 时，证据包路径/清单是否仍有可审计的定位机制？
- 是否应把存储路径、备份/保留作为 WP-06 前置门槛？

### C. P1-03 Float32 算法
- BigDecimal 到 binary32 的转换语义是否精确？
- binary64 累加顺序、Math.sqrt、除法舍入、负零规范化和 LE 编码是否无歧义？
- 后端预归一化时是否会产生跨实现不一致？
- 独立复算 F32-01～03 的 bytes 与 SHA-256；特别检查十进制输入解析是否存在 double-rounding。
- 如果发现错误，给出最小算法修订和重新计算的向量证据，不要猜测。

### D. P2-01 JCS StrictJsonPrevalidator
- 是否覆盖 Strict UTF-8、严格 JSON grammar、递归重复键、null-first、escaped duplicate、Surrogate、I-JSON、safe integer、Schema、数组排序？
- 校验与 canonicalization 是否针对同一原始输入？
- Jackson duplicate detection 是否需要指定版本/配置，是否存在二次解析/AST 转换风险？

### E. P2-02 三语言必测
- Java/Node/Python 实现来源和候选版本是否可核实？
- 三种语言是否真正比较 canonical UTF-8 bytes、SHA-256、Accept/Reject？
- Python 参考实现是否存在先 parse 丢失 duplicate key 的风险？
- 候选版本是否被错误描述为依赖冻结？

### F. P2-03 模型部署门禁
- Qwen 精确 Tag、BGE-M3 Tag 是否足以避免 latest 漂移？
- 完整 artifact digest 是否明确要求授权部署后取得？
- BGE-small 未确认后端是否仍被正确标记为候选？
- 是否错误地把模型卡/Tag 页面信息描述成项目实测？

### G. P3-01 依赖维护风险
- Java JCS 上游提交时间、Maven 版本和许可证风险是否表述有证据？
- Node/Python 实现是否只作为交叉对照，未误写为生产依赖？
- D-17 的依赖锁定关口是否保留？

## 输出要求

请在本分支新增独立审查报告：

`docs/reviews/WP-05_CODEX_INDEPENDENT_REVIEW_V0.2.md`

报告至少包含：
- 被审查文件、完整 Commit SHA、分支和审查日期；
- 总结结论：PASS / PASS WITH CONDITIONS / REVISE REQUIRED；
- P1/P2/P3 问题清单，逐项标注 CLOSED / PARTIALLY CLOSED / OPEN；
- 每项证据的路径、章节/行号、证据等级；
- F32-01～03 独立复算结果；
- 必须修复项和最小修复建议；
- 未执行的验证与残余风险；
- 明确声明没有执行模型推理、数据库操作、真实测试或代码开发。

## 严格边界

- 只读审查修订补丁及其依据；允许在本分支新增审查报告。
- 不得修改 V0.2 Revision Patch 或 V0.1 原件。
- 不得修改 P01-02 七份冻结文件、P01-03 数据集/Gold/Manifest、WP-02 DDL、WP-03 API、正式 OA 工程或数据库。
- 不得下载模型、安装 Ollama、发起外部/付费 API。
- 不得执行数据库连接、DDL/DML、P02 代码开发或真实测试。
- 不得合并 main、强推、删除分支或重写历史。
- 不得把静态规格审查写成运行测试通过。

完成后将审查报告提交并推送到本分支，回报完整 Commit SHA。负责人最终验收仍为 Pending。