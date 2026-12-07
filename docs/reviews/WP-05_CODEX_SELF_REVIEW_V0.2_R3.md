# WP-05 V0.2 R3｜Codex 修订自检

[Codex Plus / 规格修订执行与自检] [P01-04 / WP-05] [第二轮对象 de39971bb0a5b4d1374b6c145c5b9458fbccb7a8]

## 固定对象与本轮提交

| 项目 | Git 对象或状态 |
|---|---|
| 仓库 / PR | zoujunh/OA-Knowledge-Lab / PR #4 |
| 工作分支和起始 HEAD | `docs/wp05-v02-revision` / `c52a18b16cad678c07f3c85c2e3b8ddee4997e6c` |
| 固定第二轮修订对象 | `de39971bb0a5b4d1374b6c145c5b9458fbccb7a8` |
| 第二轮 Codex 报告 Commit | `c52a18b16cad678c07f3c85c2e3b8ddee4997e6c` |
| 本轮规格、修订记录、离线证据 Commit | `2348d21ad613508b24a076f59879900cdd32cb95` |
| PR 起始状态 | Open / Draft，base 为 `docs/p01-04-implementation-spec`，读取了两条补充证据 |

本自检在另一个后续提交加入，使此处记录的 R3 内容有可直接校验的 Commit。最终分支 HEAD、远端回读结果和 PR 状态由 GitHub 交接回执固定。

## 四项问题

| 问题 | 规格闭环 | 验证证据与未验证条件 |
|---|---|---|
| P1-01 / WP05-R3-01 | §6.1–6.2 的 v2 Profile 显式区分后端预归一化与 Lab 归一化，包含字段类型、映射、各自算法、摘要、制品校验和旧身份规则 | 静态核对原 DDL 列与 digest UK，合成双例按 ASCII JCS 子集重算出不同 digest。后端有效行为与真实产物门禁 Not Run |
| P1-02 / WP05-R3-02 | §3.1、§3.4 的独立计数口径、模板和包装、实际文本摘要、最终 Token 序列摘要、重复执行 ID、证据包封存及失效规则完整 | 静态校验 4 条合成记录及 4 份 proof 摘要，核对每条物理引用。运行器的逐输入可信证据、证据存储/灾难恢复 Not Run |
| P1-03 / WP05-R3-03 | §5.2、§8.3 明确三语言直接舍入和统一错误分类，强制验收包括临界向量和隔离的二次舍入负控制 | 离线重放 20 个验收项，原 3 条未变化，两条临界路径与 R2 记录一致。三语言适配器 Not Run |
| P2-01 / WP05-R3-04 | §7.4、§8.3 固定严格 UTF-8、BOM、解码后 Unicode/重复键、精确整数、候选配额和不可变 ValidatedJson | 静态核对三个运行路径与 17 组验收规格；离线演示精确非整数被宿主 binary64 舍入为整数。前置校验器负例执行 Not Run |

文档以 V0.1 为底稿并逐节整合 V0.2 补丁和本轮四项修订。章节替换、继承、Tag 门禁与依赖待办见 [R3 修订记录](WP-05_V0.2_REVISION_R3_CHANGELOG.md)。本轮不变更表、列、索引、冻结 Manifest、API 或权限。应用层启用要求复用现有 model_ref/digest、EmbeddingRecord、run_id、query_run_id、query_input_ref_id、chunk_id 与 config_version_id。

## 冻结与保留核验

P01-02 远端分支 `docs/p01-02-contract-v09` 对应固定 Commit `0bc14643f50d946971715ecdc9349a59d7d65605`。从固定树逐项核验七份 Blob 均符合预期，审查分支变更列表无这些路径。

| 固定文件 | Blob SHA |
|---|---|
| `docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.7_PATCH.md` | `827d135df004b832bd503916d75a86e6e86cb574` |
| `docs/contracts/P01_MINIMAL_API_CONTRACT_V0.2.7_PATCH.md` | `8481b36c53f5fc12aca29c0e8535796a7fdfad7d` |
| `docs/deliveries/P01_02_V0.2.7_CANDIDATE_DELIVERY.md` | `a4821a1b607e1308be8a5ac3311e8f23d7f720d5` |
| `docs/design/P01_DECISION_TRACEABILITY_V0.2.7_PATCH.md` | `932fce6933929e4eb726ccac0f27abb194b44b44` |
| `docs/design/P01_LOGICAL_DATA_MODEL_V0.2.7_PATCH.md` | `02c42fc7a763d7c47b33d381ce0c52ec7aca252f` |
| `docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md` | `adfdf96931238f8e0c4e924982dac55841eb90a4` |
| `docs/reviews/P01_02_V0.2.7_REMEDIATION_BACKLOG.md` | `222f85249747259352f6483a714c9ff0a0964275` |

P01-03 V0.3-R2 远端独立分支 `fix/p01-03-v03-r2` 固定于 `8120745c11c132034f3c2075398b558f92d0aac0`，`datasets/OA-KB-Eval-V0.3` 树为 `aeeaef26fe9e37084223f955206aae87a6850b4c`，该树包括 Gold 和 Manifest。WP-05 分支本轮对整个 datasets 路径零变更，V0.3-R2 沿用其独立基线。

| PR 保留对象 | 起始与 R3 同一 Blob |
|---|---|
| WP-02 DDL `docs/design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md` | `bfa8df926049c0146d8f0604d67476902b39224f` |
| WP-03 API-01～API-21 `docs/contracts/P01_API_IMPLEMENTATION_MATRIX_V0.3.md` | `f42f5145b060c39a04414992c9c740335014b8e8` |
| WP-04 权限矩阵 `docs/design/P01_CAPABILITY_ROLE_MAPPING_CANDIDATE_V0.2-R1.md` | `bbafcf5e64c6c45d4ece727654c5b4642edc8db5` |
| WP-05 V0.1 `docs/design/P01_MODEL_RUNTIME_JCS_SPEC_V0.1.md` | `60dc3ece67372972c1ba15f59eb981350c67924f` |
| 第二轮修订补丁 `docs/reviews/WP-05_V0.2_REVISION_PATCH.md` | `b18a37aefebb7726f03ae1215a50f0eba7d90f50` |
| 第二轮审查报告 `docs/reviews/WP-05_CODEX_INDEPENDENT_REVIEW_V0.2.md` | `391194a58a002b0c1edadc0c145e80f3cd881ad8` |

## 执行证据

| 类型 | 实际命令或方法 | 结果 |
|---|---|---|
| Git 静态核对 | `git fetch`、`git ls-remote --refs origin`、`git rev-parse <ref>:<path>`、`git diff --name-only <原 HEAD> HEAD -- <受保护路径>` | 起始工作分支 SHA 相同，冻结 7/7、数据集树、6 个 WP/历史 Blob 符合预期，受保护路径零变更 |
| Markdown 与结构静态核对 | `git diff --cached --check`、`git diff --cached --name-status`、Python 标准库读取文档 | 退出码 0。前三件交付物为新增；无格式检出，5 个 JSON 代码块、4 条 JSONL、2 个身份及 4 个 proof 摘要一致 |
| 独立离线算术 | PowerShell 将 [复算程序](WP-05_V0.2_GOLDEN_VECTOR_R3.md) 通过 stdin 送入 `python -`，重读报告时再次同方式执行并逐字比对 | 退出码 0。20 条验收项（10 条输出含隔离控制、10 条预期拒绝含 2 条长度拒绝），另验证 2 项接受的长度探针和精确整数负例。与历史对照 5 组 bytes/hash 一致 |

## Not Run 和残余风险

- Java、Node.js、Python 生产适配器，17 组 PVAL 的真实拒绝路径、TOCTOU，RFC 8785 Appendix B 与五类冻结 JCS 对象、完整 ModelRuntimeIdentity 集成、依赖制品和 SBOM 验证均为 Not Run。运行器 sqrt 及语言库在临界值上的差异仍须用强制矩阵落实。
- 真实模型 Tag/Digest、Tokenizer、预归一化、输入包装与受信 Token 回执、Ollama HTTP、检索、延迟/资源实测及依赖安装均为 Not Run。若后端无法证明实际 Token 序列或有效归一化，应保持相关可复现路径停用。
- 数据库、DDL/DML、业务/P02 和持久层测试均为 Not Run。WP-06 的受控证据根、ACL、访问事件、备份和保留政策及 JSON/向量限额仍须按授权确认。v1 已启用与否也需核实，发现历史身份时只能按候选迁移规则另建 v2。
- 全部模型、依赖、预算和部署决定仍按 D-13、D-14、D-17 等待负责人批准。

## 自检结论

四项问题满足提交第三轮独立审查的规格修订条件。请以最终分支 HEAD 和固定 R3 内容复审。本自检属于 Codex 规格交付，ChatGPT 第三轮独立审查和负责人最终验收仍待完成。
