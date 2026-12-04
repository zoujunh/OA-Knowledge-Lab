# P00-04｜Codex 数据集验证报告

[Codex/数据集与 Java 读取契约验证] [P00-04] [4450e0a20361eda7aba14d7110e9a324ac91f240]

2026-12-05 · OA Knowledge Lab 私有仓库 · `verify/codex-dataset`

**验证结论**：从 Git 原始字节提取的 V0.2 通过全部 33 项绘梨衣检查与 9 项独立结构检查。V0.1 的 55 个归档文本保持不变。现行条款冲突、跨文档题必要性和时效边界仍有未关项，建议继续作为候选语料，等待独立审查和负责人裁定。

## 输入、分支与原件保护

| 核对项 | 实际值 |
|---|---|
| 初始化交付完成时的远端 `main` 基线及本分支父提交 | `7586b37e62fb4ad47b396c1fcca775238c3aeadd` |
| 初始化基础文件首次提交 | `22a84f04ab21c4928bbe49208b7e2d29a6737cec` |
| R04–R08 与 MUSE-003 独立审查固定提交 | `ad2581275fc2da9b33825238f3e53e52a803affc` |
| 数据集修订提交 | `ec48220fbda09f7ca57de9451184ee38ccb458ac` |
| 实际获取的最终固定提交与核验时的 `research/muse-delivery` 远端头 | `4450e0a20361eda7aba14d7110e9a324ac91f240` |
| V0.2 目录树 | 两个固定提交的目录树均为 `a5de7a592c124254983eea10c10e7ad4b675fe33`，58 个普通文件的路径和 Git 对象一致 |
| V0.1 原件 | 首次归档 `60f9f97297fe54b6967f7043530e93bff057c5dd`、V0.2 修订提交及最终提交的 V0.1 目录树均为 `66794338f9ae9018b411af7af603c858916ac1e7`，55 个普通文件的路径和 Git 对象一致 |

最终提交直接继承 V0.2 修订提交，只新增两份交付报告。对照逐文件原始字节及 SHA-256 见 [Git 对象核验](../../experiments/evidence/p00-codex/git-blob-integrity.json)。V0.1 原始 ZIP 未随 GitHub 交付，本次保护结论限于首次归档的 55 个解压文本，ZIP 本体与首版解压过程留待有原件时核对。初始化快照仍把 MUSE-003 标为“等待交付”，本次依负责人恢复任务的授权，以远端固定提交确认交付前置条件。 [绘梨衣交付报告](https://github.com/zoujunh/OA-Knowledge-Lab/blob/4450e0a20361eda7aba14d7110e9a324ac91f240/docs/deliveries/MUSE_003_V0.2_DELIVERY.md) · [V0.1 归档范围](https://github.com/zoujunh/OA-Knowledge-Lab/blob/4450e0a20361eda7aba14d7110e9a324ac91f240/docs/deliveries/P00_MUSE_DELIVERY.md)

## 隔离执行与自动化结果

执行前通读 V0.2 的 `scripts/validate_dataset.py`。导入项全部来自 Python 标准库，脚本读取固定的四份 JSONL、清单指定的语料及覆盖表，用正则、哈希和集合运算检查数据，仅向显式 `--output` 路径创建父目录并写入 JSON，同时打印标准输出。源码中无外部网络调用、子进程启动、凭据读取或删除操作。执行前确认两个目录的 Git 对象均为普通文件，清单中的相对路径全部解析到临时副本的 `corpus/` 下。执行使用 Windows 上已安装的 Python 3.14.3，在无仓库元数据的系统临时目录运行，子进程环境只保留 Windows 运行所需变量并将临时路径指向隔离目录。逐文件执行前后快照一致，输出保存在独立证据目录。

首次以 `git archive --format=zip` 获取数据时，当前 Windows Git 设置 `core.autocrlf=true`，两版合计 113 个导出文件与原始 Git 对象的差异均为 LF 转 CRLF。首次脚本运行因此多报一个 `sha256` 失败。随后用 `git ls-tree -rz` 枚举文件，以 `git cat-file blob <对象 ID>` 直接读取并核对对象，将原始字节写入新的临时目录复跑。未改动上游脚本、数据、Git 配置或验证断言。

| 执行 | 命令与工作目录 | 退出码 | 通过 / 失败 / 警告 / 跳过 |
|---|---|---:|---:|
| Windows ZIP 导出，首次 V0.2 | 在 `datasets/OA-KB-Eval-V0.2` 运行 `python -I -X utf8 -B scripts/validate_dataset.py --output ../../evidence/muse-v02-results.json` | 1 | 32 / 1 / 0 / 0 |
| Windows ZIP 导出，首次 V0.1 对照 | 在 `datasets/v01-control` 运行同一 V0.2 脚本，输出 `../../evidence/muse-v01-control-results.json` | 1 | 24 / 9 / 0 / 0 |
| Git 原始字节，V0.2 | 与首次 V0.2 命令相同，输入改为原始字节提取目录 | 0 | **33 / 0 / 0 / 0** |
| Git 原始字节，V0.1 对照 | 与首次 V0.1 对照命令相同，在另一个 V0.1 临时副本使用 V0.2 脚本 | 1 | **25 / 8 / 0 / 0** |
| Codex 独立 Python 检查 | 在原始字节提取目录运行 `py -3 -I -X utf8 -B checks.py` | 0 | 9 / 0 / 0 / 0 |
| JDK 17 本地读取探针 | 在原始字节提取目录运行 `java DatasetReadProbe.java datasets/OA-KB-Eval-V0.2 java-evidence-input.tsv` | 0 | 4/4 文件行数、42/42 原文片段、1/1 补充平面码点样例符合预期 |

- V0.2 复跑的 JSON 与提交中的 `reports/validation-results.json` 在统一 CRLF 与 LF 后逐字节一致。33 项的逐项名称、状态、详情与原始标准输出均保存。 [复跑摘要](../../experiments/evidence/p00-codex/exact-blob/muse-run-summary.json) · [V0.2 JSON](../../experiments/evidence/p00-codex/exact-blob/muse-v02-results.json) · [V0.2 原始输出](../../experiments/evidence/p00-codex/exact-blob/muse-v02-stdout.txt)
- V0.1 负对照复现 8 个预期失败，依次为 `principal-complete`、`evidence-roles`、`superseded-evidence`、`gold-readable`、`assertion-evidence-map`、`cross-doc-real`、`coverage-consistency`、`rejected-gloss`。结果 JSON 与绘梨衣首轮记录在统一 CRLF 与 LF 后逐字节一致。 [负对照 JSON](../../experiments/evidence/p00-codex/exact-blob/muse-v01-control-results.json) · [负对照原始输出](../../experiments/evidence/p00-codex/exact-blob/muse-v01-control-stdout.txt) · [Windows 首次执行证据](../../experiments/evidence/p00-codex/windows-archive)
- 独立程序用 UTF-8 严格解码四个 JSONL，拒绝 BOM、空行、重复键和非 JSON 常量。核对到 40 份语料，每类 8/8/10/6/4/4，共 67,328 字符，清单与语料路径一一对应，40/40 原始文件 SHA-256 一致。42 个证据 ID 唯一，42 条偏移完全落在登记章节内并精确匹配原文，文档版本号、权限与状态均能回连清单。20 道题与 20 条开发 gold 一一对应，题型 4/4/3/4/3/2。36 条题目到证据的引用均符合候选权限矩阵。42 条必需断言的映射与断言集合逐条一致，33 个证据被引用，9 个未引用。 [独立检查原始结果](../../experiments/evidence/p00-codex/exact-blob/independent-checks.json)
- 正式测试集污染检查覆盖固定提交内 V0.1、V0.2 的 Git 文件清单，V0.2 只有 `questions/dev.jsonl`、`gold/dev.jsonl`，语料与问答文件分目录存放，问题记录无标准答案字段。固定目录内未发现正式测试题或测试 gold。仓库之外的保管访问记录、历史 Wiki 输入及调参记录未获提供，本次无法验证。正式测试集隔离机制仍待负责人指定。

## P1 修订静态复核与语义判断

| 项目 | 实际证据及判断 |
|---|---|
| P1-01 现行版本 | Q01/Q06/Q08/Q09/Q12 的 gold 已从失效的 HR-001、AT-002 移开。LC-001 §8.5 与 LC-003 §7.5 声明完整替代，旧版最后有效日为 11 月 14 日，新版于 11 月 15 日生效。**冻结前处理**：清单仍标 HR-004 为 `current`，其 §2.2 要求病假 1 天起提交证明，与 LC-001 §2.2 的 3 天起直接冲突，足以使 Q05 出现另一条现行依据。HR-004 §3.1 的事假提前 1 个工作日与 LC-001 §2.1 的 2 个工作日也冲突。完整替代关系仅指向 HR-001，依靠版本边无法排除这些条款。Q09 另有 3 天边界措辞歧义。LC-001 §3.1 为“3 天及以下”，§3.2 为“3 天以上”，建议后者明确为“超过 3 天”，与 D-009 的候选语料映射一致。 |
| P1-02 主体与访问范围 | 20 题均有角色、部门、说明三个键，部门和说明各有 16 个显式 `null`。Q14/Q15/Q20 设为技术部普通员工并说明岗位已获批准，Q04 设为人事角色和人事部。40 个范围与矩阵一致，36 条 gold 引用可读。`admin` 的正文读取规则限于本实验候选配置，角色与部门不得由客户端输入直接决定。脚本的主体完整性检查未要求所有题提供非空部门，只在引用部门受限内容时检查。 |
| P1-03 拒答证据 | Q17 只引用全员可读的 ORG-002 制度清单第 4 项（EV-038），其内容支持权限拒绝。旧 EV-028（DEP-002）已标记为 `restricted`，没有进入任一 gold。题库未包含实际检索接口权限或泄露测试的运行结果。 |
| P1-04 时效与撤回 | 20 题均有合法 `as_of` 和 `query_type`。Q13 明示按现行制度回看 9 月事件及工作日假设。Q14 以 7 月 15 日作历史点，当天处于 NT-003 的夏季午休区间，技术部 LC-002 试点也于当天生效。语料未结构化声明试点与原制度的覆盖范围，不能由 §2.1 的弹性到岗变更直接推出核心在岗时段发生改变。Q19 的历史结论有当时有效的 EV-014 支持，另引的 EV-030 在 10 月 20 日尚未发布或生效，语义是后见的版本切换说明，字段仍为 `current`。Q20 的 EV-023/024 支撑撤回和恢复事实，EV-021 支撑恢复后的到岗时间。前两条在已撤回正文中登记为 `withdrawal-record`，仅按撤回记录使用的约定尚缺实际检索验证。 |
| P1-05 断言与证据 | Q11 的 10% 与 20% 档位分别绑定 EV-015、EV-016，原来的单条替代已删除。Q18 补入 EV-037，支持对冲突公告转述的另一方条款进行描述。第二来源原件仍缺，题目可测试已知冲突拒答，主动发现和独立核实冲突均待验证。Q20 补入 EV-021，具体到岗时间有原文支持。42 个映射均为单证据 `AND`，跨断言组合在本数据中有样本，单断言多证据 `AND`、等价 `OR` 和候选替代评分暂无样本。 |
| P1-06 跨文档必要性 | 自动化确认 Q12–Q15 各标注两份可读文件。**冻结前处理**：Q12 的 HR-004 §2.1 和 §2.3 一份即给出 5 天病假的审批及工资。Q13 的 LC-003 §3.5 和 §3.6 一份即给出时限、处理及 D-010 依据。Q14 的午休时段和核心在岗来自 NT-003 与 AT-003，仍需确认试点优先级。Q15 的弹性时间与登记细节需结合 AT-003 与 AT-007，当前 gold 漏了 AT-007 §2.1 明列的外出地点，且 AT-003 §3.2 对核心时间内外出限定为“确需”。应确认评分必需事实及普通、紧急场景的题意边界。 |

### 时效与检查覆盖的待决点

- NT-003 的清单标为 `current` 且 `expiry_date` 为空，正文同时写“8 月 31 日起自动失效”及“至 8 月 31 日止”，直接影响到期日当天的结果。NT-006 同样标为 `current`，生效日为 12 月 18 日，晚于 12 月 4 日基准日。导入和检索须明确 `status`、生效区间、到期日是否包含以及撤回事件日期的独立含义。
- `asof-consistency` 只检查日期相对基准日，`superseded-evidence` 对历史证据检查失效上界，尚未覆盖生效下界、撤回事件先于查询时点及被标作 `current` 的将来文件。明确 Q19 的适用证据与后见说明是否都进入评分，再为 Q20 决定撤回记录的访问及索引入口。 [时间区间对照](../../experiments/evidence/p00-codex/exact-blob/independent-checks.json)
- `assertion-evidence-map` 检查断言文本出现及引用归属，未检查断言恰好出现一次、每组非空，也未验证陈述由原文推出。独立程序补查前两项，人工抽核 P1 涉及的关键条款。`cross-doc-real` 检查标注来源数量，Q12/Q13 说明它无法证明答案必须跨文档。
- 早期规则存在性检查仍读取 HR-001 的五态和 AT-001 的标准上下班时间。当前五态可在 LC-001 §4.1 读到，AT-001 §2.1 仍载明 D-010 标准工时，补卡重算见 LC-003 §3.6。保留对现行来源与适用条件的独立核对，可避免旧文本或单条重述被误当成规则已统一。AT-001 §3.6 等处仍指向失效的 AT-002，本次仅验证这些引用目标存在。

## Java 读取契约

- **可直接读入候选数据**。四个 JSONL 为无 BOM 的 UTF-8，每行一个对象。JDK 17 读取探针核对行数，以独立解析后临时生成的登记记录为输入，按 Unicode 码点偏移与 Java `offsetByCodePoints` 定位，42 条原文全部匹配。Java `String` 的普通下标是 UTF-16 代码单元，补充平面样例验证了转换做法。对原始文件字节计算 SHA-256，证据切片使用保留 LF 的全文，导入时避免将按行读入后重拼得到的字符串当原文。Java 探针验证了文本读取及定位，JSON 结构由独立 Python 解析检查覆盖。 [Java 执行结果](../../experiments/evidence/p00-codex/exact-blob/java-read-probe.txt)
- **标识适用于固定快照内关联**。文档 ID、文档及版本组合、题目 ID 和证据 ID 均能确定关联。V0.1 到 V0.2 保留 40 个文档 ID，22 份文档更新了 SHA-256 且版本号均未变。4 道题换了题干但沿用 ID，3 个证据沿用 ID 并更改偏移。跨发布版缓存和评分须附带数据集快照标识，证据定位须连到内容摘要。当前替代边使用不同 `doc_id`，后续如需按逻辑文档聚合多版本，须先确定标识与替代边口径，当前重复 `doc_id` 的校验规则也需一起审查。 [ID 及字段差异](../../experiments/evidence/p00-codex/exact-blob/revision-id-comparison.json)
- **有待澄清的输入规则**。旧 `principal` 与 `principal_role` 在本版值一致，导入方应定义冲突处理及可空部门的含义。`manager+hr` 与 `hr+manager` 是同一并集，授权比较需归一化。`query_type` 同时表达时间模式与拒答行为，拒答原因和版本说明主要依赖文本。页上展示标题可变，当前 `section_id` 实际为标题，若将来用作跨版本键需要另行约定。`gold_evidence` 全集描述与按断言的 `OR` 语义需要明确优先级，防止评分错误要求全部等价证据。以上均为读取和评测契约的待决事项。

## 范围与未执行事项

本分支只增加本报告及 `experiments/evidence/p00-codex/` 下的脱敏原始结果。分支写入路径未包含数据集、上游脚本或正式 OA 工程。未运行实际 Java 业务导入、RBAC 接口、检索、Embedding、Wiki 编译或调参、数据库、正式测试题评测及完整的人工语义盲审。数据集冻结建议待 P1 未关项处理后，交由 ChatGPT 独立审查及负责人确认。
