# 原文证据定位规范（EVIDENCE_SCHEMA）

适用范围：OA-KB-Eval V0.1 开发集金标准证据。本规范只建立语料级原文证据定位方式及开发集所需标注，不提前标注未来正式测试题的答案。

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

## 3. 多证据规则

- 一个事实具有多个等价来源时，支持多个可接受证据：gold 记录中的 `acceptable_alternative_evidence` 列出可接受的替代证据。
- 一个事实需要多个片段共同支撑时，保留**完整的证据组合**：gold 记录中的 `gold_evidence` 列出全部必需证据，缺一不可（例如 DEV-Q12 需同时满足审批流与证明要求两条证据）。
- 引用已失效版本（如 HR-001 原版、AT-002 原版）作为证据时，必须在 condition 中注明其适用时点，并在 scoring_notes 中说明不得用于现行有效版本的问题。

## 4. 版本与时效

- 证据的 version_id 指向证据来源的文档版本；同一逻辑文档的新旧版本是不同的证据来源。
- LC-001（V2.0）与 HR-001（V1.0）、LC-003（V2.0）与 AT-002（V1.0）为替代关系；引用旧版证据回答现行问题判错，开发集 DEV-Q05、DEV-Q06、DEV-Q19 专门覆盖此场景。

## 5. 登记表

证据登记表见 `evidence_registry.jsonl`，共 31 条，覆盖开发集 20 道题所需的全部金标准证据。登记表由构建脚本按实际文件内容生成，字符偏移经程序计算，不得手工编造。
