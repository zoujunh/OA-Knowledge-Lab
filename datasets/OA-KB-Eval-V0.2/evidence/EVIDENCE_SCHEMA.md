# 原文证据定位规范（EVIDENCE_SCHEMA）

适用范围：OA-KB-Eval V0.2 开发集金标准证据。本规范只建立语料级原文证据定位方式及开发集所需标注，不提前标注未来正式测试题的答案。

## 1. 定位原则

- 金标准证据**不得依赖未来分块算法产生的 Chunk ID**。
- 证据定位到**稳定的原文位置**：逻辑文档（doc_id）+ 文档版本（version_id）+ 章节（section_id）+ 段落编号（paragraph_ref）+ 稳定字符偏移（char_start / char_end）+ 原文引用（quote）。
- 字符偏移按 Python `len()` 计（以 Unicode 字符为单位），`text[char_start:char_end] == quote` 必须成立；`scripts/validate_dataset.py` 对每条证据做此校验。
- 原文引用必须是对应文档版本正文中的** exact 子串**，不得改写、缩写或拼接。

## 2. 证据记录字段

| 字段 | 含义 | 约束 |
|---|---|---|
| evidence_id | 证据唯一标识，形如 EV-001 | 全局唯一，按登记顺序编号 |
| doc_id | 逻辑文档标识 | 须在 manifest.jsonl 中存在 |
| version_id | 文档版本标识 | 须与 manifest 中该文档的版本一致 |
| section_id | 章节标题（文档中的 `## ` 标题原文；引用位于文档头部时取一级标题） | 须在对应文档中出现 |
| paragraph_ref | 段落编号，如“第 4.1 条”；表格证据注明“（表格）” | 与文档条款编号一致 |
| quote | 原文引用 | 必须是文档原文的 exact 子串 |
| char_start | 引用在文档全文中的起始字符偏移（含） | 与 quote 一致 |
| char_end | 引用在文档全文中的结束字符偏移（不含） | char_end - char_start == len(quote) |
| condition | 适用条件及例外情况 | 如生效时点、适用范围、实验虚构属性 |
| evidence_role | 证据角色（V0.2 新增） | 见第 6 节；须与 doc_status / access_scope 一致 |
| doc_status | 来源文档状态（V0.2 新增） | 须与 manifest 中该文档的 status 一致 |
| access_scope | 来源文档访问范围（V0.2 新增） | 须与 manifest 中该文档的 access_scope 一致 |

## 3. 多证据规则

- 一个事实具有多个等价来源时，支持多个可接受证据：gold 记录中的 `acceptable_alternative_evidence` 列出可接受的替代证据。V0.2 中该字段全部为空：单条证据不足以支撑多断言 AND 组合时，不得单列为替代（DEV-Q11 的 EV-015 即因此删除）。
- 一个事实需要多个片段共同支撑时，保留**完整的证据组合**：gold 记录中的 `gold_evidence` 列出全部必需证据，缺一不可（例如 DEV-Q12 需同时满足审批流与工资计发两条证据）。
- **断言—证据映射（V0.2 新增）**：gold 记录中的 `assertion_evidence` 为每条 `required_facts` 标注支撑它的证据组合，格式为 `{"assertion": "<断言原文>", "evidence": ["EV-xxx", ...], "logic": "AND" | "OR"}`。同一断言列出多条证据时，`logic` 为 `AND` 表示缺一不可（必需事实用 AND）、为 `OR` 表示任一等价来源即可（等价来源用 OR）。每条 gold 证据必须至少被一项断言使用；未被任何断言使用的 gold 证据视为标注错误，由验证脚本检查。
- 引用已失效版本（如 HR-001 原版、AT-002 原版）作为证据时，必须在 condition 中注明其适用时点，并在 scoring_notes 中说明不得用于现行有效版本的问题；V0.2 中此类证据角色为 `historical` 或 `withdrawal-record`，仅限特定查询类型使用（见第 6 节）。

## 4. 版本与时效

- 证据的 version_id 指向证据来源的文档版本；同一逻辑文档的新旧版本是不同的证据来源。
- LC-001（V2.0）与 HR-001（V1.0）、LC-003（V2.0）与 AT-002（V1.0）为替代关系；引用旧版证据回答现行问题判错，开发集 DEV-Q05、DEV-Q06、DEV-Q19 专门覆盖此场景。V0.2 明确替代语义为**完整替代**（LC-001 第 8.5 条、LC-003 第 7.5 条）。

## 5. 登记表

证据登记表见 `evidence_registry.jsonl`，共 42 条，覆盖开发集 20 道题所需的全部金标准证据（其中 33 条被 gold 直接引用，9 条为预留，见 DEV_SET_COVERAGE.md 第 4 节）。登记表由构建脚本按实际文件内容生成，字符偏移经程序计算，不得手工编造。

## 6. 证据角色（V0.2 新增）

| 角色 | 含义 | 可用于 gold 的条件 |
|---|---|---|
| current | 现行有效文档的现行证据 | 任意查询类型（须同时满足提问主体可读） |
| historical | 已失效版本的原文证据，仅作历史时点依据 | 仅 historical-point 类问题，且 as_of 不晚于来源文档失效日（如 EV-014 仅用于 DEV-Q19） |
| withdrawal-record | 撤回文件自身关于撤回事实的声明 | 仅 version-transition 类问题（问题本身即关于该撤回，如 EV-023、EV-024 用于 DEV-Q20） |
| conflict-notice | 未决冲突声明中的冲突状态表述 | 任意查询类型（来源文档 LC-004 本身为 current，如 EV-025、EV-026 用于 DEV-Q18） |
| reserved | 未被任何 gold 引用的证据，仅登记备查 | 不得进入任何 gold |
| restricted | 受限文档正文证据（如 DEP-002，hr 范围） | 不得进入任何 gold；拒答依据须改用可读材料（如 EV-038） |
