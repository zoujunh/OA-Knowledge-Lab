# OA-KB-Eval V0.3｜中文企业 OA 智能知识问答模拟语料与开发集

**数据集名称：** OA-KB-Eval V0.3（候选实验数据集）
**模拟企业：** 云帆科技有限公司（虚构的中小型企业）
**数据集状态：** 候选版本（`V0.3-R2 Final Candidate`），已完成 P01-03 F01–F06 修订、R1（P1-01～P2-02）与 R2 最终审查整改（R1-01～R1-09），并通过 **48 项**自动化检查；**当前等待 ChatGPT 最终独立复审及负责人验收**，尚未冻结或批准进入 P01-04。
**编制 / 修订：** MUSE-003（历史输入版本 V0.1/V0.2）；Antigravity Pro（V0.3 / V0.3-R1 / 当前最终候选版本 V0.3-R2）
**编制日期：** 2026-12-04（V0.1 历史版本）；2026-12-05（V0.2 历史输入版本）；2026-12-06（V0.3 / V0.3-R1 / V0.3-R2 最终候选版本）
**语料基准日（现行有效版本判定日）：** 2026-12-04

## 重要声明

- 本数据集全部内容均为**模拟数据**：企业名称、人员、制度、通知、数字均为虚构，不对应任何真实企业或真实个人信息，不得描述为真实企业数据。
- 本数据集**不是正式 OA 系统需求**，不修改正式项目需求、决策文件、数据库设计与源代码。
- 其中依据正式 OA 规则（D-008、D-009、D-010）的条款已在各文档附则与 `reports/BUSINESS_RULE_MAPPING.md` 中逐条注明；其余未标注正式规则来源的数值与细则均为**实验虚构规则**，不得写成已批准的正式 OA 规则。
- 本版本只包含 **20 道开发集候选问题**，**未生成正式测试集**（未生成正式 60 道测试题及标准答案）。正式测试集须在语料审查通过后，由独立命题与审核流程完成并冻结。
- 开发集问题与标准答案与原始语料分开保存；问答数据集不得摄入个人 Wiki 或未来 OA Wiki 知识编译输入。

## 目录结构

```text
OA-KB-Eval-V0.3/
├── README.md                          本文件（当前最终候选版本 V0.3-R2）
├── corpus/                            原始模拟企业文档（40 份，只存放原始文档）
│   ├── hr/            人事与请假制度 8 份
│   ├── attendance/    考勤及补卡制度 8 份
│   ├── notices/       企业通知公告 10 份
│   ├── organization/  组织与办公指南 6 份
│   ├── department/    部门内部资料 4 份
│   └── lifecycle/     修订、撤回及冲突版本 4 份
├── metadata/
│   ├── manifest.jsonl                 文档元数据清单（40 行，含 SHA-256）
│   ├── DOCUMENT_INDEX.md              人工可读文档索引
│   └── ACCESS_SCOPE_MATRIX.md         访问范围矩阵（候选实验配置）
├── evidence/
│   ├── EVIDENCE_SCHEMA.md             原文证据定位规范
│   └── evidence_registry.jsonl        证据登记表（43 条，含稳定字符偏移与角色标注）
├── questions/
│   └── dev.jsonl                      开发集问题（20 道，不含答案）
├── gold/
│   └── dev.jsonl                      开发集标准答案（20 道，与问题分开保存）
├── scripts/
│   └── validate_dataset.py            语料质量检查脚本（仅 Python 标准库）
└── reports/
    ├── DATASET_DESIGN.md              数据集设计说明
    ├── BUSINESS_RULE_MAPPING.md       正式业务规则映射
    ├── DEV_SET_COVERAGE.md            开发集覆盖与预留隔离记录
    ├── DATASET_VALIDATION_REPORT.md   质量检查报告
    ├── validation-results.json        自动化检查原始结果（V0.3-R2 最终通过版：48 passed, 0 failed, 0 warnings）
    ├── validation-run1-first.json     V0.3 首次运行原始结果（43 项检查：33 passed, 10 failed, 0 warnings）
    ├── validation-r1-first.json       V0.3-R1 整改前运行原始结果（45 项检查：43 passed, 2 failed, 0 warnings）
    ├── V0_3_REVISION_NOTES.md         V0.3、V0.3-R1 与 V0.3-R2 修订说明（F01–F06 及两轮审查整改记录）
    ├── V0_2_REVISION_NOTES.md         历史来源：V0.2 修订说明
    ├── V0_2_DELIVERY_SUMMARY.md       历史来源：V0.2 交付说明
    └── MUSE_003_DELIVERY_REPORT.md    历史来源：MUSE-003 交付报告（V0.2 版）
```

## 快速使用

```bash
# 质量检查（在 OA-KB-Eval-V0.3 目录下执行）
python scripts/validate_dataset.py --output reports/validation-results.json --dump-regression-dir ../../experiments/evidence/p01-03-r2
```

## 模拟企业背景

云帆科技有限公司，虚构的中小型企业，下设技术部、人事部、行政部、财务部四个部门；基准身份为系统管理员（admin）、部门主管（manager）、人事人员（hr）、普通员工（employee）四类，项目历史演示账号为 zhangsan（普通员工）。

## 版本与权限场景速览

- 修订替代：LC-001 替代 HR-001（2026-11-15 生效）；LC-003 替代 AT-002（2026-11-15 生效）。V0.2 明确替代语义为**完整替代**：原版整体失效，现行有效内容以修订版正文为准。
- 已撤回：LC-002《弹性工作制试点方案》已于 2026-10-15 撤回失效。
- 未决冲突：LC-004 声明休息日加班调休折算存在冲突，人事部尚未裁决，暂无法判定优先级；冲突解决前相关问题应回答「暂无法确定」。LC-004 为人事部公告的已知冲突声明，不宣称由系统主动发现冲突。
- 权限隔离：DEP-002 仅限人事人员查阅；HR-008、AT-008 限部门主管与人事人员；AT-003 限技术部与行政部。本数据集候选访问矩阵约定 `admin` 不作为问答题提问主体（实验配置，不改变正式 OA 的 `D-008` RBAC 契约）。
- 时点标注：每道开发题均有 as_of 与查询类型（现行 / 历史时点 / 版本变迁 / 拒答）；历史查询为候选契约，尚未经 P01 冻结。

## 已知限制

见 `reports/V0_3_REVISION_NOTES.md` 与 `reports/DATASET_VALIDATION_REPORT.md`。本数据集 V0.3 首次运行为 43 项（33 passed, 10 failed）、V0.3-R1 整改前为 45 项（43 passed, 2 failed）、V0.3-R2 整改前为 48 项（45 passed, 3 failed），V0.3-R2 最终运行为 **48 passed, 0 failed, 0 warnings**；自动化检查通过不等于独立验收通过，仍需 ChatGPT 最终独立复审与负责人验收。
