# -*- coding: utf-8 -*-
"""OA-KB-Eval V0.3-R2 语料质量检查脚本（仅使用 Python 标准库）.

用法（在 OA-KB-Eval-V0.3 目录下执行）：
    python scripts/validate_dataset.py [--output reports/validation-results.json] [--dump-regression-dir ../../experiments/evidence/p01-03-r2]

检查范围（合计 48 项）= V0.2 全部 33 项检查 + V0.3 新增 F01–F06 专项检查（10 项）
+ V0.3-R1/R2 独立审查强化检查（5 项）：
  formal-five-states-regression（D-009 五态精确解析与 30 项回归）、
  no-stale-normative-refs（现行制度/历史通知失效规范性引用检查）、
  stale-normative-refs-regression（失效引用 15 项负向回归）、
  historical-notice-temporal-boundary（NT-001/002/004/008 业务修正与时效边界）、
  doc-stats-sync（文档长度统计与配套文档同步校验）。
本脚本只能确定程序可检查的事实；语义审查见
reports/DATASET_VALIDATION_REPORT.md 的人工检查部分，脚本通过不等于
语义审查通过。
"""
import hashlib
import json
import re
import sys
from collections import Counter
from datetime import date
from pathlib import Path

BASE = Path(__file__).resolve().parent.parent
BASELINE_DATE = "2026-12-04"  # 语料基准日（现行有效版本判定日）
CHECKS = []


def check(cid, name, status, detail=""):
    CHECKS.append({"id": cid, "name": name, "status": status, "detail": detail})
    print(f"[{status.upper():4}] {cid} {name}" + (f" — {detail}" if detail else ""))


def load_jsonl(path):
    rows = []
    with open(path, encoding="utf-8") as f:
        for i, line in enumerate(f, 1):
            line = line.strip()
            if not line:
                continue
            try:
                rows.append(json.loads(line))
            except json.JSONDecodeError as e:
                check("jsonl-parse", f"JSONL 解析：{path.name} 第 {i} 行", "fail", str(e))
                raise SystemExit(1)
    return rows


def valid_date(s):
    if s is None:
        return True
    try:
        date.fromisoformat(s)
        return True
    except ValueError:
        return False


# ---- V0.2/V0.3 候选实验访问范围可读性判定（见 metadata/ACCESS_SCOPE_MATRIX.md） ----
# 边界说明：D-008 仅正式确认四类基准身份（admin/manager/hr/employee）；
# admin（系统管理员）在本数据集候选访问矩阵中不作为问答题的提问主体
# （参考实验性规则 AT-008 第 4.1 条「不直接查阅报表内容」、ORG-006 第 1.2 条
# 「仅用于系统维护」及历史版本 HR-001 第 4.3 条），此实验配置不构成已批准的
# 正式 OA RBAC 契约。角色与部门为“与”关系：部门范围须部门匹配，角色范围须角色匹配；
# “+”表示并集（任一即可）。
def can_read(role, dept, scope):
    if role == "admin":
        return False
    if scope == "all":
        return True
    if scope == "hr":
        return role == "hr"
    if scope in ("manager+hr", "hr+manager"):
        return role in ("manager", "hr")
    if scope == "tech":
        return dept == "技术部"
    if scope == "tech+admin-dept":
        return dept in ("技术部", "行政部")
    if scope == "admin-dept":
        return dept == "行政部"
    return False


# ---- R1-01：D-009 五态精确解析与负向回归测试（独立模块级函数） ----
EXPECTED_FIVE_STATES = [
    ("DRAFT", "草稿"),
    ("PENDING", "待审批"),
    ("APPROVED", "已批准"),
    ("REJECTED", "已驳回"),
    ("WITHDRAWN", "已撤回"),
]
EXPECTED_FIVE_STATE_MAP = dict(EXPECTED_FIVE_STATES)
EXPECTED_FIVE_CN_NAMES = {cn for _, cn in EXPECTED_FIVE_STATES}

_NON_STATE_PROSE_TOKENS = {
    "以下五种", "以下状态", "如下", "五种", "五态", "五种主状态", "五态管理",
    "主状态", "请假状态", "状态", "全部", "其余", "原制度", "本制度",
}
_TABLE_HEADER_TOKENS = {
    "状态", "状态名称", "中文名称", "英文代码", "说明", "含义", "备注", "编号", "项目",
}
_BULLET_LABEL_TOKENS = {"说明", "备注", "注意", "规则属性", "修订说明"}
_NON_STATE_LABEL_SUFFIX_PAT = re.compile(
    r"(?:操作|说明|规则|流程|节点|步骤|职责|权限|要求|原则|方式|方法|条件|时限|范围|对象|人员|"
    r"主管|经理|员工|管理员|申请人|审批人|部门|系统|记录|处理|管理|提示|注意|备注|事项|情形|"
    r"场景|示例|例外|口径|依据|标准|办法|制度|手册|指南)$"
)


def extract_lc001_section4(doc_text):
    m_sec = re.search(r"## 4\. 请假状态管理\s*(.+?)(?=\n## |\Z)", doc_text, flags=re.S)
    return m_sec.group(1) if m_sec else None


def _extract_cn_only_states_from_section4(sec_text):
    cn_only_states = []
    pair_pat = re.compile(r"\b([A-Z][A-Z0-9_]{1,})\s*[（(]([^）)\r\n]+)[）)]")
    def_head_pat = re.compile(
        r"^(?P<head>.*?(?:请假状态管理|五态管理|状态管理|主状态|请假状态|状态集合|状态清单|状态包括|状态包含|状态分为|状态为|"
        r"(?:新增|增设|增加|扩展|补充|定义|设立)(?:第[六七八九十\d]+[态种])?(?:主|请假|扩展|补充|额外)?状态|"
        r"(?:新增|增设|增加)第[六七八九十\d]+[态种]))"
        r"\s*(?:[:：]|(?:包括|包含|分为|为)\s*[:：]?)\s*(?P<body>.+)$"
    )
    def_head_multiline_pat = re.compile(
        r"^(?P<head>.*?(?:请假状态管理|五态管理|状态管理|主状态|请假状态|状态集合|状态清单|状态表|"
        r"(?:新增|增设|增加|扩展|补充|定义|设立)(?:第[六七八九十\d]+[态种])?(?:主|请假|扩展|补充|额外)?状态|"
        r"(?:新增|增设|增加)第[六七八九十\d]+[态种]))"
        r"\s*(?:如下|以下|包括|包含|分为)?\s*[:：]\s*$"
    )
    prohibit_head_pat = re.compile(r"(?:不|不得|禁止|严禁|未)(?:增设|增加|设立|新增|定义|包含|包括|采纳)")
    direct_decl_pat1 = re.compile(
        r"(?:新增|增设|增加|设立|扩展|补充)\s*[「“\"『]?([\u4e00-\u9fff]{2,8})[」”\"』]?\s*(?:为主状态|主状态|状态)"
    )
    direct_decl_pat2 = re.compile(
        r"(?:新增|增设|增加|设立|扩展|补充)\s*(?:主状态|请假状态|扩展状态|第六态|状态)\s*[「“\"『]([\u4e00-\u9fff]{2,8})[」”\"』]"
    )
    state_table_header_pat = re.compile(
        r"^(?:主状态|请假状态|状态名称|状态名|状态中文名|中文状态|状态|新增状态|扩展状态)$"
    )
    list_item_pat = re.compile(r"^\s*(?:[-*•+]|\d+[.)、]|[（(]\d+[）)])\s*(.+)$")
    table_sep_pat = re.compile(r"^\|[\s:\-|]+\|$")

    def _is_valid_cn_state_candidate(cand):
        return (
            re.fullmatch(r"[\u4e00-\u9fff]{2,8}", cand)
            and cand not in _NON_STATE_PROSE_TOKENS
            and cand not in _TABLE_HEADER_TOKENS
            and cand not in _BULLET_LABEL_TOKENS
            and not _NON_STATE_LABEL_SUFFIX_PAT.search(cand)
        )

    pending_state_def_block = False
    in_table = False
    in_state_table = False
    state_table_col = None

    for line_no, raw_line in enumerate(sec_text.splitlines(), 1):
        stripped = raw_line.strip()
        if not stripped:
            in_table = False
            in_state_table = False
            state_table_col = None
            continue
        cm = re.match(r"^(\d+\.\d+)\b", stripped)
        loc = f"{cm.group(1)}（§4 第 {line_no} 行）" if cm else f"§4 第 {line_no} 行"
        masked = pair_pat.sub("§PAIR§", stripped)
        seen_in_line = set()

        def _add_hit(name, excerpt):
            if name not in seen_in_line:
                seen_in_line.add(name)
                cn_only_states.append((loc, name, excerpt))

        # 1. Context-aware Markdown table parsing
        if stripped.startswith("|") and stripped.endswith("|"):
            cells = [c.strip() for c in masked.strip("|").split("|")]
            if not in_table:
                in_table = True
                in_state_table = False
                state_table_col = None
                for idx, cell in enumerate(cells):
                    if state_table_header_pat.match(cell):
                        in_state_table = True
                        state_table_col = idx
                        break
                continue
            if table_sep_pat.match(stripped):
                continue
            if in_state_table and state_table_col is not None and state_table_col < len(cells):
                cell = cells[state_table_col]
                if cell and "§PAIR§" not in cell:
                    cand = re.sub(r"[（(][^）)]*[）)]$", "", cell).strip("「」『』“”\"\"《》【】 ")
                    if cand.endswith("状态") and len(cand) > 2:
                        cand = cand[:-2]
                    if _is_valid_cn_state_candidate(cand):
                        _add_hit(cand, stripped)
            continue
        else:
            in_table = False
            in_state_table = False
            state_table_col = None

        # 2. If a new numbered clause or heading starts, reset previous multiline block before evaluating
        if cm or stripped.startswith("#"):
            pending_state_def_block = False

        # 3. Multiline state-definition header (e.g., "4.4 新增主状态：")
        m_multi = def_head_multiline_pat.match(masked)
        if m_multi:
            if not prohibit_head_pat.search(m_multi.group("head")):
                pending_state_def_block = True
            else:
                pending_state_def_block = False
            continue

        # 4. List item inside an active multiline state-definition block
        lm = list_item_pat.match(masked)
        if lm and pending_state_def_block:
            item_body = lm.group(1).strip()
            if "：" in item_body or ":" in item_body:
                item_body = re.split(r"[:：]", item_body, maxsplit=1)[0].strip()
            for raw_item in re.split(r"[、，,和与及/]", item_body):
                item = raw_item.strip()
                if not item or "§PAIR§" in item:
                    continue
                item = re.sub(r"[（(][^）)]*[）)]$", "", item).strip()
                item = item.strip("「」『』“”\"\"《》【】 ")
                if item.endswith("状态") and len(item) > 2:
                    item = item[:-2]
                if _is_valid_cn_state_candidate(item):
                    _add_hit(item, stripped)
            continue

        # Ordinary non-list/non-table line closes any pending multiline block
        if not lm:
            pending_state_def_block = False

        # 5. Inline single-line state-definition header or direct clause-level declaration
        for sub in re.split(r"[。；;]", masked):
            sub = sub.strip()
            if not sub:
                continue

            # C1: Definition head + separator + enumeration
            hm = def_head_pat.match(sub)
            if hm:
                head_txt = hm.group("head")
                body_txt = hm.group("body")
                if not prohibit_head_pat.search(head_txt):
                    for raw_item in re.split(r"[、，,和与及/]", body_txt):
                        item = raw_item.strip()
                        if not item or "§PAIR§" in item:
                            continue
                        item = re.sub(r"[（(][^）)]*[）)]$", "", item).strip()
                        item = item.strip("「」『』“”\"\"《》【】 ")
                        if item.endswith("状态") and len(item) > 2:
                            item = item[:-2]
                        if _is_valid_cn_state_candidate(item):
                            _add_hit(item, sub)
                    continue

            # C2: Direct clause-level declaration without colon
            for pat in (direct_decl_pat1, direct_decl_pat2):
                for dm in pat.finditer(sub):
                    prefix = sub[max(0, dm.start() - 6):dm.start()]
                    if re.search(r"(?:不|不得|禁止|严禁|未|任何)", prefix):
                        continue
                    cand = dm.group(1).strip()
                    if cand not in _NON_STATE_PROSE_TOKENS:
                        _add_hit(cand, sub)

    return cn_only_states


def parse_lc001_defined_states(sec_text):
    cleaned = re.sub(r"\b(?:HR|AT|NT|ORG|DEP|LC|EV|DEV|FAM)-\d{3}\b", " ", sec_text)
    cleaned = re.sub(r"\bD-\d{3}\b", " ", cleaned)
    cleaned = re.sub(r"\bV\d+(?:\.\d+)?\b", " ", cleaned)

    parsed_pairs = []
    occupied_spans = []

    pair_pat = re.compile(r"\b([A-Z][A-Z0-9_]{1,})\s*[（(]([^）)\r\n]+)[）)]")
    for m in pair_pat.finditer(cleaned):
        parsed_pairs.append((m.group(1).strip(), m.group(2).strip()))
        occupied_spans.append(m.span())

    table_pat = re.compile(r"^\|\s*([A-Z][A-Z0-9_]{1,})\s*\|\s*([^\|\r\n]+?)\s*\|", flags=re.M)
    for m in table_pat.finditer(cleaned):
        if any(not (m.end() <= s or m.start() >= e) for s, e in occupied_spans):
            continue
        parsed_pairs.append((m.group(1).strip(), m.group(2).strip()))
        occupied_spans.append(m.span())

    chars = list(cleaned)
    for s, e in occupied_spans:
        for idx in range(s, e):
            chars[idx] = " "
    remainder = "".join(chars)
    bare_tokens = [
        tok for tok in re.findall(r"\b([A-Z][A-Z0-9_]{1,})\b", remainder)
        if tok != "OA"
    ]
    cn_only_states = _extract_cn_only_states_from_section4(sec_text)
    return parsed_pairs, bare_tokens, cn_only_states


def validate_lc001_five_states(doc_text):
    sec = extract_lc001_section4(doc_text)
    if sec is None:
        return ["LC-001 缺少「## 4. 请假状态管理」章节"]

    errs = []
    parsed_pairs, bare_tokens, cn_only_states = parse_lc001_defined_states(sec)
    if bare_tokens:
        errs.append(f"LC-001 §4 状态定义区域存在未配对/未授权英文状态词：{bare_tokens}")

    for loc, cn_name, excerpt in cn_only_states:
        if cn_name in EXPECTED_FIVE_CN_NAMES:
            errs.append(f"LC-001 §4 {loc} 存在缺少英文代码的独立中文状态定义：「{cn_name}」（原文：{excerpt[:40]}）")
        else:
            errs.append(f"LC-001 §4 {loc} 出现未授权中文独立状态定义（禁止新增第六态）：「{cn_name}」（原文：{excerpt[:40]}）")

    code_counts = Counter(code for code, _ in parsed_pairs)
    for code, cnt in code_counts.items():
        if cnt > 1:
            errs.append(f"LC-001 §4 重复定义状态：{code}（出现 {cnt} 次）")

    for code, cn in parsed_pairs:
        if code not in EXPECTED_FIVE_STATE_MAP:
            errs.append(f"LC-001 §4 出现未授权状态：{code}（{cn}）")
        elif cn != EXPECTED_FIVE_STATE_MAP[code]:
            errs.append(f"LC-001 §4 英文状态与中文名称不匹配：{code}（{cn}），应为 {code}（{EXPECTED_FIVE_STATE_MAP[code]}）")

    found_codes = set(code_counts.keys())
    for code, cn in EXPECTED_FIVE_STATES:
        if code not in found_codes:
            errs.append(f"LC-001 §4 缺少必需状态：{code}（{cn}）")

    total_defined = len(parsed_pairs) + len(cn_only_states)
    if total_defined != 5:
        errs.append(f"LC-001 §4 定义状态总数应为 5，实际为 {total_defined}（配对 {len(parsed_pairs)} + 独立中文 {len(cn_only_states)}）")
    if set(parsed_pairs) != set(EXPECTED_FIVE_STATES):
        errs.append("LC-001 §4 解析状态集合与预期五态集合不完全一致")
    if "不增设第六态" not in sec:
        errs.append("LC-001 §4 缺少「不增设第六态」约束")
    return errs


def run_five_states_regression_tests(lc001_doc):
    cases = [
        ("normal_five_states", lc001_doc, True),
        ("delete_DRAFT", lc001_doc.replace("DRAFT（草稿）、", ""), False),
        ("delete_PENDING", lc001_doc.replace("PENDING（待审批）、", ""), False),
        ("delete_APPROVED", lc001_doc.replace("APPROVED（已批准）、", ""), False),
        ("delete_REJECTED", lc001_doc.replace("REJECTED（已驳回）、", ""), False),
        ("delete_WITHDRAWN", lc001_doc.replace("、WITHDRAWN（已撤回）", ""), False),
        ("add_CANCELLED_keeping_five_and_prohibition",
         lc001_doc.replace("WITHDRAWN（已撤回）", "WITHDRAWN（已撤回）、CANCELLED（已取消）"), False),
        ("add_sixth_state_ARCHIVED_new_clause",
         lc001_doc.replace("4.3 本次修订未改变五态管理规则，与原 HR-001 一致。",
                           "4.3 本次修订未改变五态管理规则，与原 HR-001 一致。\n\n4.4 新增扩展状态：ARCHIVED（已归档）。"), False),
        ("add_bare_sixth_state_PAUSED",
         lc001_doc.replace("WITHDRAWN（已撤回）", "WITHDRAWN（已撤回）、PAUSED"), False),
        ("duplicate_DRAFT",
         lc001_doc.replace("WITHDRAWN（已撤回）", "WITHDRAWN（已撤回）、DRAFT（草稿）"), False),
        ("mismatch_REJECTED_cn",
         lc001_doc.replace("REJECTED（已驳回）", "REJECTED（已拒绝）"), False),
        ("mismatch_DRAFT_cn_swapped",
         lc001_doc.replace("DRAFT（草稿）", "DRAFT（待审批）"), False),
        ("non_interference_revision_note_outside_sec4",
         lc001_doc + "\n\n8.7 历史说明：外部讨论曾提及 CANCELLED（已取消）与 PAUSED（已暂停），本制度未采纳。", True),
        ("add_sixth_state_chinese_only",
         lc001_doc.replace("4.3 本次修订未改变五态管理规则，与原 HR-001 一致。",
                           "4.3 本次修订未改变五态管理规则，与原 HR-001 一致。\n\n4.4 新增主状态：已取消。"), False),
        ("add_sixth_state_chinese_inline_list",
         lc001_doc.replace("WITHDRAWN（已撤回）", "WITHDRAWN（已撤回）、已取消"), False),
        ("non_interference_ordinary_chinese_prose_in_sec4",
         lc001_doc.replace("4.3 本次修订未改变五态管理规则，与原 HR-001 一致。",
                           "4.3 本次修订未改变五态管理规则，与原 HR-001 一致。\n\n4.4 员工提交请假申请后应关注审批进度，如取消行程应在审批通过前及时撤回。"), True),
        ("non_interference_chinese_state_in_history_outside_sec4",
         lc001_doc + "\n\n8.8 历史说明：早期讨论曾提及新增主状态：已取消，最终未采纳。", True),
        ("add_sixth_state_chinese_multiline_list",
         lc001_doc.replace("4.3 本次修订未改变五态管理规则，与原 HR-001 一致。",
                           "4.3 本次修订未改变五态管理规则，与原 HR-001 一致。\n\n4.4 新增主状态：\n- 已取消"), False),
        ("add_sixth_state_chinese_multiline_indented_list",
         lc001_doc.replace("4.3 本次修订未改变五态管理规则，与原 HR-001 一致。",
                           "4.3 本次修订未改变五态管理规则，与原 HR-001 一致。\n\n4.4 新增主状态：\n  - 已取消"), False),
        ("add_sixth_state_chinese_multiline_multi_states",
         lc001_doc.replace("4.3 本次修订未改变五态管理规则，与原 HR-001 一致。",
                           "4.3 本次修订未改变五态管理规则，与原 HR-001 一致。\n\n4.4 新增主状态：\n- 已取消\n- 已暂停"), False),
        ("add_sixth_state_chinese_state_table",
         lc001_doc.replace("4.3 本次修订未改变五态管理规则，与原 HR-001 一致。",
                           "4.3 本次修订未改变五态管理规则，与原 HR-001 一致。\n\n4.4 状态表：\n| 主状态 | 说明 |\n|---|---|\n| 已取消 | 申请人主动取消 |"), False),
        ("non_interference_bullet_applicant_action",
         lc001_doc.replace("4.3 本次修订未改变五态管理规则，与原 HR-001 一致。",
                           "4.3 本次修订未改变五态管理规则，与原 HR-001 一致。\n\n- 申请人操作：审批通过前可以撤回申请。"), True),
        ("non_interference_table_process_node",
         lc001_doc.replace("4.3 本次修订未改变五态管理规则，与原 HR-001 一致。",
                           "4.3 本次修订未改变五态管理规则，与原 HR-001 一致。\n\n| 流程节点 | 说明 |\n|---|---|\n| 申请人操作 | 审批通过前可以撤回 |"), True),
        ("non_interference_bullet_status_note",
         lc001_doc.replace("4.3 本次修订未改变五态管理规则，与原 HR-001 一致。",
                           "4.3 本次修订未改变五态管理规则，与原 HR-001 一致。\n\n- 状态说明：申请处于待审批阶段。"), True),
        ("non_interference_business_list_and_table_with_five_states_note",
         lc001_doc.replace("4.3 本次修订未改变五态管理规则，与原 HR-001 一致。",
                           "4.3 本次修订未改变五态管理规则，与原 HR-001 一致。\n\n4.4 业务流转说明：\n- 申请人操作：提交前可保存草稿，审批前可撤回。\n- 主管操作：在 2 个工作日内完成审批。\n\n| 角色 | 职责 |\n|---|---|\n| 部门主管 | 审核请假申请 |"), True),
        ("add_sixth_state_chinese_status_mgmt_multiline",
         lc001_doc.replace("4.3 本次修订未改变五态管理规则，与原 HR-001 一致。",
                           "4.3 本次修订未改变五态管理规则，与原 HR-001 一致。\n\n4.4 状态管理：\n- 已取消"), False),
        ("add_sixth_state_chinese_with_description_in_list",
         lc001_doc.replace("4.3 本次修订未改变五态管理规则，与原 HR-001 一致。",
                           "4.3 本次修订未改变五态管理规则，与原 HR-001 一致。\n\n4.4 五态管理：\n- 已取消：申请人主动取消请假申请。"), False),
        ("non_interference_five_states_mgmt_applicant_action_list",
         lc001_doc.replace("4.3 本次修订未改变五态管理规则，与原 HR-001 一致。",
                           "4.3 本次修订未改变五态管理规则，与原 HR-001 一致。\n\n4.4 五态管理：\n- 申请人操作：审批通过前可以撤回申请。"), True),
        ("non_interference_five_states_mgmt_manager_action_list",
         lc001_doc.replace("4.3 本次修订未改变五态管理规则，与原 HR-001 一致。",
                           "4.3 本次修订未改变五态管理规则，与原 HR-001 一致。\n\n4.4 五态管理：\n- 主管操作：在 2 个工作日内完成审批。"), True),
        ("non_interference_five_states_mgmt_process_table",
         lc001_doc.replace("4.3 本次修订未改变五态管理规则，与原 HR-001 一致。",
                           "4.3 本次修订未改变五态管理规则，与原 HR-001 一致。\n\n4.4 五态管理：\n\n| 申请流程 | 说明 |\n|---|---|\n| 部门主管 | 审批请假申请 |"), True),
    ]
    results = []
    failures = []
    for name, mutated, expected_valid in cases:
        errs = validate_lc001_five_states(mutated)
        actual_valid = (len(errs) == 0)
        ok = (actual_valid == expected_valid)
        if ok and name == "add_sixth_state_chinese_multiline_multi_states":
            err_blob = "\n".join(errs)
            if "已取消" not in err_blob or "已暂停" not in err_blob:
                ok = False
        if ok and name in (
            "add_sixth_state_chinese_only",
            "add_sixth_state_chinese_inline_list",
            "add_sixth_state_chinese_multiline_list",
            "add_sixth_state_chinese_multiline_indented_list",
            "add_sixth_state_chinese_state_table",
            "add_sixth_state_chinese_status_mgmt_multiline",
            "add_sixth_state_chinese_with_description_in_list",
        ):
            if "已取消" not in "\n".join(errs):
                ok = False
        results.append({
            "case": name,
            "expected": "pass" if expected_valid else "fail",
            "actual": "pass" if actual_valid else "fail",
            "ok": ok,
            "errors": errs,
        })
        if not ok:
            failures.append(f"{name}: expected={'pass' if expected_valid else 'fail'}, actual={'pass' if actual_valid else 'fail'}")
    return results, failures


# ---- R1-02：失效制度规范性引用检查与负向回归测试（独立模块级函数） ----
SUPERSEDED_CURRENT_CUTOFF = "2026-11-15"


def check_stale_normative_line(doc_id, line, is_historical_notice=False):
    if "HR-001" not in line and "AT-002" not in line:
        return []

    errs = []
    line_wo_switch_note = re.sub(r"[（(][^（）\n]*?(?:现行[^（）\n]*?(?:已切换为|切换为|以\s*LC-00[13]\s*为准))[^（）\n]*?[）)]", "", line)
    has_current_tense = bool(re.search(r"(?:当前|目前|现行|仍按|仍以|仍执行|仍适用|继续按|继续适用)", line_wo_switch_note))
    has_past_notice_scope = bool(is_historical_notice and re.search(
        r"(?:2026\s*年春节期间|2026\s*年春节假期|本通知发布上线时|2026\s*年\s*10\s*月征求意见期间|当时有效|当时适用)", line
    ))

    # Stage 1A: Direct normative directive governing HR-001 / AT-002
    direct_dir_pat = re.compile(
        r"(?:按|按照|依据|依照|参照|遵循|执行|详见|参见|见|以|适用)\s*"
        r"(?:现行|当前|目前|原版|历史版本)?\s*(?:的)?\s*"
        r"(?:《[^》]+》\s*[（(]?\s*)?(?:原\s*)?(?:HR-001|AT-002)"
    )
    for m in direct_dir_pat.finditer(line):
        prefix = line[max(0, m.start() - 6):m.start()]
        if any(neg in prefix for neg in ("不得", "不再", "停止", "禁止")):
            continue
        if has_past_notice_scope and not has_current_tense:
            continue
        errs.append(f"{doc_id}: 禁止的失效制度直接指令引用「{m.group(0)}」")

    # Stage 1B: Current-tense masking / active execution predicate on HR-001 / AT-002
    curr_mask_pat = re.compile(r"(?:当前|目前|现行)[^。；\n]{0,24}?(?:HR-001|AT-002)")
    for m in curr_mask_pat.finditer(line):
        seg = m.group(0)
        if re.search(r"LC-00[13].*(?:替代|取代)|(?:替代|取代).*(?:原\s*)?(?:HR-001|AT-002)", seg):
            continue
        if re.search(r"(?:切换为|已切换为|更新为|以\s*LC-00[13]\s*为准)", line) and re.search(r"(?:已失效|历史引用|不再有效|替代)", line):
            continue
        if re.search(r"(?:不得|禁止|停止)[^。；\n]{0,16}(?:HR-001|AT-002)", line):
            continue
        errs.append(f"{doc_id}: 现行时态与失效制度混用/掩盖「{seg}」")

    still_active_pat = re.compile(
        r"(?:仍按|仍以|仍执行|仍适用|继续按|继续适用|继续有效|仍有效|仍然有效)[^。；\n]{0,24}?(?:HR-001|AT-002)"
        r"|(?:HR-001|AT-002)(?:《[^》]+》)?[^。；\n]{0,24}?(?:仍有效|仍然有效|继续有效)"
    )
    for m in still_active_pat.finditer(line):
        seg = m.group(0)
        if "承继" in line and "继续有效" in line and "AT-002" in line:
            continue
        if is_historical_notice and "征求意见期间" in line and "LC-001" in line and "失效" in line:
            continue
        errs.append(f"{doc_id}: 将已失效制度表述为继续有效/仍按执行「{seg}」")

    exec_pred_pat = re.compile(
        r"(?:HR-001|AT-002)(?:《[^》]+》)?(?:\s*第\s*[0-9.]+\s*条)?"
        r"(?:[的]?(?:相关|有关)?(?:规定|审批流程|审批流|规则|条款|标准|要求|细则|办法))?\s*"
        r"(?:执行|办理|审批|申请|处理|统计|适用)"
    )
    for m in exec_pred_pat.finditer(line):
        ctx = line[max(0, m.start() - 12):m.start()]
        if any(neg in ctx for neg in ("不得", "不再", "停止", "禁止")):
            continue
        if has_past_notice_scope and not has_current_tense:
            continue
        errs.append(f"{doc_id}: 失效制度作为当前业务执行依据「{m.group(0)}」")

    if errs:
        return errs

    # Stage 2: Must match an explicit allowed historical / supersession / traceability pattern
    allowed_patterns = [
        r"(?:替代|取代)\s*(?:原\s*)?(?:HR-001|AT-002)",
        r"(?:HR-001|AT-002)(?:《[^》]+》)?\s*(?:的修订版|——本修订版替代的原制度|自同日起失效|同时失效|整体失效|已被\s*LC-00[13]\s*替代|已于[^。；]*失效|已失效)",
        r"原\s*(?:HR-001|AT-002)\s*(?:规定为|原规定|第\s*[0-9.]+\s*条)",
        r"(?:承继自|自)\s*(?:原\s*)?(?:HR-001|AT-002)\s*第\s*[0-9.]+\s*条",
        r"(?:本次修订未改变[^。；\n]*与\s*(?:原\s*)?(?:HR-001|AT-002)\s*一致|其余条款与\s*(?:原\s*)?(?:HR-001|AT-002)\s*一致)",
        r"(?:不得引用|不得据此将已失效的|历史引用|历史修订对象|拟修订)\s*(?:原\s*)?(?:HR-001|AT-002)",
    ]
    if is_historical_notice:
        allowed_patterns.extend([
            r"(?:当时有效|当时适用)的\s*(?:HR-001|AT-002)",
            r"对\s*(?:HR-001|AT-002)\s*的引用仅反映",
            r"已失效的\s*(?:HR-001|AT-002)",
            r"引用的历史(?:请假|补卡)?制度\s*(?:HR-001|AT-002)",
        ])

    if not any(re.search(p, line) for p in allowed_patterns):
        errs.append(f"{doc_id}: 未明确标注为历史追溯或替代关系的失效制度引用「{line.strip()[:60]}」")
    return errs


def validate_stale_normative_refs(manifest, texts):
    problems = []
    for m in manifest:
        did = m["doc_id"]
        if m["status"] != "current":
            continue
        is_hist_notice = (m.get("source_type") == "simulated-notice" and m.get("effective_date", "") < SUPERSEDED_CURRENT_CUTOFF)
        doc_text = texts[did]
        for ln_no, line in enumerate(doc_text.splitlines(), 1):
            for err in check_stale_normative_line(did, line, is_historical_notice=is_hist_notice):
                problems.append(f"{did}:{ln_no} {err}")

        for r in m.get("related_docs", []):
            if r in ("HR-001", "AT-002"):
                if not is_hist_notice:
                    if r not in m.get("supersedes", []):
                        problems.append(f"{did} manifest.related_docs 仍含未标记替代的失效引用 {r}")
                else:
                    if "时效与适用边界说明" not in doc_text or SUPERSEDED_CURRENT_CUTOFF not in doc_text:
                        problems.append(f"{did} 历史通知 manifest.related_docs 含 {r} 但正文缺少时效与适用边界说明或 {SUPERSEDED_CURRENT_CUTOFF} 切换边界")
    return problems


def run_stale_ref_regression_tests(manifest, texts):
    line_cases = [
        ("pass_historical_comparison", "LC-001", "2.1 事假：须提前 2 个工作日（原 HR-001 规定为至少提前 1 个工作日）。", False, True),
        ("pass_supersession_statement", "LC-003", "1.1 本修订版替代 AT-002，原 AT-002 自同日起失效。", False, True),
        ("pass_current_LC001_LC003", "AT-001", "当前请假按现行 LC-001 执行，补卡按现行 LC-003 执行。", False, True),
        ("pass_parenthetical_supersession", "AT-001", "7.1 员工可按现行 LC-003（替代原 AT-002）申请补卡。", False, True),
        ("pass_inheritance_clause", "LC-003", "2.4 术语说明（V0.2 语料修订补记，自 AT-002 第 2.2 条承继，继续有效）：两者同义。", False, True),
        ("fail_current_normative_HR001", "HR-002", "请假审批按 HR-001《请假管理制度》执行。", False, False),
        ("fail_current_normative_AT002", "AT-006", "忘打卡员工按 AT-002《补卡管理办法》办理补卡手续。", False, False),
        ("fail_mixed_history_tag_masking_HR001", "HR-004", "当前审批仍按 HR-001 执行（历史版本）。", False, False),
        ("fail_mixed_original_tag_masking_AT002", "AT-001", "现行补卡规则依据原版 AT-002 执行。", False, False),
        ("fail_mixed_revision_note_masking_HR001", "LC-001", "修订说明：请假流程目前仍按 HR-001 办理。", False, False),
        ("fail_unqualified_related_docs_line", "NT-006", "- 相关制度引用：AT-001《考勤管理制度》、HR-001《请假管理制度》。", False, False),
        ("pass_historical_notice_past_scoped", "NT-002", "1. 2026 年春节期间请假按当时适用的 HR-001《请假管理制度》执行（自 2026-11-15 起已被 LC-001 替代）。", True, True),
        ("fail_historical_notice_current_masking", "NT-002", "当前审批仍按 HR-001 执行（历史版本）。", True, False),
    ]
    results = []
    failures = []
    for name, did, line, is_hn, expected_pass in line_cases:
        errs = check_stale_normative_line(did, line, is_historical_notice=is_hn)
        actual_pass = (len(errs) == 0)
        ok = (actual_pass == expected_pass)
        results.append({
            "case": name,
            "expected": "pass" if expected_pass else "fail",
            "actual": "pass" if actual_pass else "fail",
            "ok": ok,
            "errors": errs,
        })
        if not ok:
            failures.append(f"{name}: expected={'pass' if expected_pass else 'fail'}, actual={'pass' if actual_pass else 'fail'}")

    # Manifest related_docs negative tests (mutated HR-004 and AT-006)
    for name, target_did, bad_ref in (
        ("fail_manifest_related_docs_HR001", "HR-004", "HR-001"),
        ("fail_manifest_related_docs_AT002", "AT-006", "AT-002"),
    ):
        mut_manifest = []
        for m in manifest:
            m_copy = dict(m)
            if m_copy["doc_id"] == target_did:
                m_copy["related_docs"] = list(m_copy.get("related_docs", [])) + [bad_ref]
            mut_manifest.append(m_copy)
        m_errs = [e for e in validate_stale_normative_refs(mut_manifest, texts) if target_did in e and "related_docs" in e]
        actual_pass = (len(m_errs) == 0)
        ok = (actual_pass is False)
        results.append({
            "case": name,
            "expected": "fail",
            "actual": "pass" if actual_pass else "fail",
            "ok": ok,
            "errors": m_errs,
        })
        if not ok:
            failures.append(f"{name}: expected=fail, actual={'pass' if actual_pass else 'fail'}")

    return results, failures


def main():
    out_path = None
    if "--output" in sys.argv:
        out_path = Path(sys.argv[sys.argv.index("--output") + 1])
    dump_reg_dir = None
    if "--dump-regression-dir" in sys.argv:
        dump_reg_dir = Path(sys.argv[sys.argv.index("--dump-regression-dir") + 1])

    manifest = load_jsonl(BASE / "metadata/manifest.jsonl")
    registry = load_jsonl(BASE / "evidence/evidence_registry.jsonl")
    questions = load_jsonl(BASE / "questions/dev.jsonl")
    gold = load_jsonl(BASE / "gold/dev.jsonl")

    # ---- 1. 文档数量及分类 ----
    expected = {"人事与请假制度": 8, "考勤及补卡制度": 8, "企业通知公告": 10,
                "组织与办公指南": 6, "部门内部资料": 4, "修订、撤回及冲突版本": 4}
    counts = Counter(m["category"] for m in manifest)
    ok = dict(counts) == expected and len(manifest) == 40
    check("count-category", "文档数量及分类（40 份：8/8/10/6/4/4）",
          "pass" if ok else "fail", f"实际：{dict(counts)}，合计 {len(manifest)}")

    # ---- 2. 文件存在与空文件 ----
    missing, empty = [], []
    for m in manifest:
        p = BASE / m["file_path"]
        if not p.exists():
            missing.append(m["file_path"])
        elif p.stat().st_size == 0:
            empty.append(m["file_path"])
    check("files-exist", "文件存在", "pass" if not missing else "fail",
          "全部存在" if not missing else f"缺失：{missing}")
    check("files-empty", "空文件检查", "pass" if not empty else "fail",
          "无空文件" if not empty else f"空文件：{empty}")

    # ---- 3. 标识重复 ----
    doc_ids = [m["doc_id"] for m in manifest]
    dup_doc = [d for d, c in Counter(doc_ids).items() if c > 1]
    ver_keys = [(m["doc_id"], m["version_id"]) for m in manifest]
    dup_ver = [k for k, c in Counter(ver_keys).items() if c > 1]
    check("dup-doc-id", "doc_id 重复检查", "pass" if not dup_doc else "fail", f"重复：{dup_doc}" if dup_doc else "无重复")
    check("dup-version", "doc_id+version_id 重复检查", "pass" if not dup_ver else "fail", f"重复：{dup_ver}" if dup_ver else "无重复")

    # ---- 4. 哈希正确 ----
    bad_hash = []
    for m in manifest:
        p = BASE / m["file_path"]
        if p.exists() and hashlib.sha256(p.read_bytes()).hexdigest() != m["sha256"]:
            bad_hash.append(m["doc_id"])
    check("sha256", "SHA-256 哈希校验", "pass" if not bad_hash else "fail",
          "40 份全部一致" if not bad_hash else f"不一致：{bad_hash}")

    # ---- 5. 版本关系有效 ----
    by_id = {m["doc_id"]: m for m in manifest}
    ver_problems = []
    for m in manifest:
        for old in m["supersedes"]:
            if old not in by_id:
                ver_problems.append(f"{m['doc_id']} supersedes 不存在的 {old}")
            elif by_id[old]["status"] != "superseded":
                ver_problems.append(f"{old} 被 {m['doc_id']} 替代但状态不是 superseded（{by_id[old]['status']}）")
            elif not by_id[old]["expiry_date"]:
                ver_problems.append(f"{old} 已被替代但无失效日期")
        if m["status"] == "superseded" and not m["expiry_date"]:
            ver_problems.append(f"{m['doc_id']} 状态 superseded 但无失效日期")
        if m["status"] == "withdrawn" and not m["expiry_date"]:
            ver_problems.append(f"{m['doc_id']} 状态 withdrawn 但无失效日期")
        if m["expiry_date"] and m["expiry_date"] < m["effective_date"]:
            ver_problems.append(f"{m['doc_id']} 失效日期早于生效日期")
    check("version-relations", "文档版本关系有效性", "pass" if not ver_problems else "fail",
          "替代链一致：HR-001→LC-001、AT-002→LC-003；LC-002 已撤回" if not ver_problems else "; ".join(ver_problems))

    # ---- 6. 引用目标存在（manifest related_docs + 正文中的文档编号引用）----
    ref_problems = []
    for m in manifest:
        for r in m["related_docs"]:
            if r not in by_id:
                ref_problems.append(f"{m['doc_id']} related_docs 引用不存在的 {r}")
    id_pat = re.compile(r"\b(?:HR|AT|NT|ORG|DEP|LC)-\d{3}\b")
    for m in manifest:
        text = (BASE / m["file_path"]).read_text(encoding="utf-8")
        for ref in sorted(set(id_pat.findall(text))):
            if ref not in by_id:
                ref_problems.append(f"{m['doc_id']} 正文引用不存在的 {ref}")
    check("references-exist", "文档引用目标存在", "pass" if not ref_problems else "fail",
          "manifest 引用与正文引用目标均存在" if not ref_problems else "; ".join(ref_problems))

    # ---- 7. 权限与版本字段完整 ----
    allowed_status = {"current", "superseded", "withdrawn"}
    allowed_scope = {"all", "hr", "manager+hr", "hr+manager", "tech", "tech+admin-dept", "admin-dept"}
    field_problems = []
    for m in manifest:
        for f in ("doc_id", "version_id", "title", "category", "department", "publish_date",
                  "effective_date", "status", "access_scope", "source_type", "rule_basis", "file_path", "sha256"):
            if m.get(f) in (None, "", []):
                field_problems.append(f"{m['doc_id']} 缺少字段 {f}")
        if m["status"] not in allowed_status:
            field_problems.append(f"{m['doc_id']} 状态值非法：{m['status']}")
        if m["access_scope"] not in allowed_scope:
            field_problems.append(f"{m['doc_id']} 访问范围值非法：{m['access_scope']}")
        for f in ("publish_date", "effective_date", "expiry_date"):
            if not valid_date(m.get(f)):
                field_problems.append(f"{m['doc_id']} 日期格式非法：{f}={m.get(f)}")
        if m["effective_date"] < m["publish_date"]:
            field_problems.append(f"{m['doc_id']} 生效日期早于发布日期")
    check("fields-complete", "权限与版本字段完整、日期合法",
          "pass" if not field_problems else "fail",
          "40 份字段完整，日期均为 YYYY-MM-DD 且生效日不早于发布日" if not field_problems else "; ".join(field_problems))

    # ---- 8. 元数据与正文一致（标题/部门/日期） ----
    meta_problems = []
    for m in manifest:
        text = (BASE / m["file_path"]).read_text(encoding="utf-8")
        title = re.search(r"^# (.+)$", text, flags=re.M)
        if not title or title.group(1).strip() != m["title"]:
            meta_problems.append(f"{m['doc_id']} 标题不一致")
        for label, key in (("发布部门", "department"), ("发布日期", "publish_date"), ("生效日期", "effective_date")):
            i = text.find(label)
            frag = text[i + len(label):i + 60] if i >= 0 else ""
            val = re.search(r"([\u4e00-\u9fa5]{2,4}部|\d{4}-\d{2}-\d{2})", frag)
            if not val or val.group(1) != str(m[key]):
                meta_problems.append(f"{m['doc_id']} {label}不一致：正文={val.group(1) if val else None}，清单={m[key]}")
    check("meta-vs-text", "元数据与文档正文一致",
          "pass" if not meta_problems else "fail",
          "标题/发布部门/发布日期/生效日期 40 份全部一致" if not meta_problems else "; ".join(meta_problems))

    # ---- 9. 开发集问题编号与 gold 对应 ----
    qids = [q["question_id"] for q in questions]
    dup_q = [d for d, c in Counter(qids).items() if c > 1]
    gids = [g["question_id"] for g in gold]
    check("dup-question-id", "开发集问题编号重复", "pass" if not dup_q else "fail",
          "20 道编号无重复" if not dup_q else f"重复：{dup_q}")
    check("gold-coverage", "gold 与 questions 一一对应",
          "pass" if sorted(qids) == sorted(gids) and len(questions) == 20 else "fail",
          f"questions={len(questions)}，gold={len(gold)}")
    type_counts = Counter(q["question_type"] for q in questions)
    expected_types = {"事实直查": 4, "同义改写": 4, "数字与条件边界": 3, "跨文档综合": 4, "无答案拒答": 3, "时效与版本识别": 2}
    check("question-types", "开发集题型分布（4/4/3/4/3/2）",
          "pass" if dict(type_counts) == expected_types else "fail",
          f"实际：{dict(type_counts)}")
    ans_counts = Counter(q["answerable"] for q in questions)
    check("answerable-count", "可回答/拒答题数", "pass" if ans_counts.get(False, 0) == 3 else "fail",
          f"可回答 {ans_counts.get(True, 0)} 道，拒答 {ans_counts.get(False, 0)} 道")

    # ---- 10. 证据可定位原文 ----
    ev_ids = {e["evidence_id"] for e in registry}
    ev_by_id = {e["evidence_id"]: e for e in registry}
    ev_problems, gold_ev_problems = [], []
    for e in registry:
        m = by_id.get(e["doc_id"])
        if not m:
            ev_problems.append(f"{e['evidence_id']} doc_id 不存在：{e['doc_id']}")
            continue
        if e["version_id"] != m["version_id"]:
            ev_problems.append(f"{e['evidence_id']} version_id 与清单不一致")
        text = (BASE / m["file_path"]).read_text(encoding="utf-8")
        if text[e["char_start"]:e["char_end"]] != e["quote"]:
            ev_problems.append(f"{e['evidence_id']} 字符偏移处原文与 quote 不一致")
        if e["quote"] not in text:
            ev_problems.append(f"{e['evidence_id']} quote 在文档中找不到")
        if e["section_id"] not in text:
            ev_problems.append(f"{e['evidence_id']} section_id 在文档中找不到")
    for g in gold:
        for ev in g["gold_evidence"] + g["acceptable_alternative_evidence"]:
            if ev not in ev_ids:
                gold_ev_problems.append(f"{g['question_id']} 引用不存在的证据 {ev}")
        if g["question_id"] in {q["question_id"] for q in questions if not q["answerable"]}:
            pass
    check("evidence-locatable", "标准证据可定位至原文（引用+字符偏移）",
          "pass" if not ev_problems else "fail",
          f"{len(registry)} 条证据全部可定位" if not ev_problems else "; ".join(ev_problems))
    check("gold-evidence-exists", "gold 引用的证据均存在于证据登记表",
          "pass" if not gold_ev_problems else "fail",
          "全部存在" if not gold_ev_problems else "; ".join(gold_ev_problems))
    # 无答案题必须有拒答依据（reference_answer 非空且说明原因）
    noans = [q for q in questions if not q["answerable"]]
    gold_by_id = {g["question_id"]: g for g in gold}
    noans_problems = [q["question_id"] for q in noans
                      if not gold_by_id[q["question_id"]]["reference_answer"].strip()]
    check("noanswer-basis", "无答案题具有拒答依据",
          "pass" if not noans_problems else "fail",
          "3 道无答案题均有明确拒答原因" if not noans_problems else f"缺失：{noans_problems}")

    # ---- 11. 正式规则一致性抽查（R1-01：以现行 LC-001 §4 为唯一现行规范依据） ----
    lc001_doc = (BASE / "corpus/lifecycle/LC-001.md").read_text(encoding="utf-8")
    five_errs = validate_lc001_five_states(lc001_doc)
    check("formal-five-states", "D-009 五态与禁增第六态精确出现在现行 LC-001 §4",
          "pass" if not five_errs else "fail",
          "LC-001 §4 解析状态集合精确等于 DRAFT/PENDING/APPROVED/REJECTED/WITHDRAWN 且含不增设第六态" if not five_errs else "; ".join(five_errs))

    five_reg_results, five_reg_failures = run_five_states_regression_tests(lc001_doc)
    check("formal-five-states-regression", "R1-01/P1-01 五态验证器负向回归自测（30 项用例含跨行中文第六态/防误报/删除/重复/译名不匹配）",
          "pass" if not five_reg_failures else "fail",
          f"{len(five_reg_results)}/{len(five_reg_results)} 用例全部符合预期" if not five_reg_failures else "; ".join(five_reg_failures))
    at001 = (BASE / "corpus/attendance/AT-001.md").read_text(encoding="utf-8")
    check("formal-work-hours", "D-010 上下班时间 09:00/17:30 出现在 AT-001",
          "pass" if "09:00 上班" in at001 and "17:30 下班" in at001 else "fail", "")
    sixth_hits = []
    for m in manifest:
        text = (BASE / m["file_path"]).read_text(encoding="utf-8")
        for i, line in enumerate(text.splitlines(), 1):
            if "第六种" in line or "第六态" in line:
                if not any(w in line for w in ("不得", "不设", "不增设", "不得增加")):
                    sixth_hits.append(f"{m['doc_id']}:{i}:{line.strip()[:60]}")
    check("formal-no-sixth-state", "无第六种主状态表述（命中行均含否定词）",
          "pass" if not sixth_hits else "warn",
          "全部命中行均为“不得增加/不设第六种主状态”的否定表述" if not sixth_hits else "; ".join(sixth_hits))

    # ---- 12. 长度统计 ----
    lens = {}
    for m in manifest:
        lens[m["doc_id"]] = len((BASE / m["file_path"]).read_text(encoding="utf-8"))
    buckets = {"<800": 0, "800-1500": 0, "1500-2500": 0, ">2500": 0}
    for n in lens.values():
        buckets["<800" if n < 800 else "800-1500" if n <= 1500 else "1500-2500" if n <= 2500 else ">2500"] += 1
    check("length-stats", "文档长度统计",
          "pass", f"总字符 {sum(lens.values())}；最短 {min(lens.values())}（{min(lens, key=lens.get)}），最长 {max(lens.values())}（{max(lens, key=lens.get)}）；分布 {buckets}")

    # ---- 13. 完全/高度重复内容 ----
    def shingles(t, k=8):
        norm = re.sub(r"\s+", "", t)
        return {norm[i:i + k] for i in range(max(0, len(norm) - k + 1))}
    texts = {m["doc_id"]: (BASE / m["file_path"]).read_text(encoding="utf-8") for m in manifest}
    exact = []
    seen = {}
    for d, t in texts.items():
        h = hashlib.sha256(re.sub(r"\s+", "", t).encode("utf-8")).hexdigest()
        if h in seen:
            exact.append(f"{seen[h]} 与 {d}")
        seen[h] = d
    check("dup-exact", "完全重复内容", "pass" if not exact else "fail",
          "无完全重复文档" if not exact else "; ".join(exact))
    sh = {d: shingles(t) for d, t in texts.items()}
    high_sim = []
    ids = sorted(sh)
    for i in range(len(ids)):
        for j in range(i + 1, len(ids)):
            a, b = sh[ids[i]], sh[ids[j]]
            jacc = len(a & b) / len(a | b) if a | b else 0
            if jacc >= 0.5:
                high_sim.append(f"{ids[i]}-{ids[j]}:{jacc:.2f}")
    check("dup-near", "高度重复内容（8 字 shingle Jaccard ≥ 0.5）",
          "pass" if not high_sim else "warn",
          "无高度重复文档对" if not high_sim else "; ".join(high_sim))

    # ================= V0.2 新增检查 =================
    q_by_id = {q["question_id"]: q for q in questions}

    # ---- 14. 提问主体完整性（P1-02） ----
    principal_problems = []
    for q in questions:
        for f in ("principal_role", "as_of", "query_type"):
            if q.get(f) in (None, ""):
                principal_problems.append(f"{q['question_id']} 缺少字段 {f}")
        if q.get("principal_role") not in ("employee", "manager", "hr", "admin"):
            principal_problems.append(f"{q['question_id']} principal_role 非法：{q.get('principal_role')}")
        if q.get("principal_role") == "admin":
            principal_problems.append(f"{q['question_id']} 不得以 admin 为提问主体（候选实验访问矩阵约定 admin 不参与内容问答）")
        if q.get("query_type") not in ("current", "historical-point", "version-transition", "refusal"):
            principal_problems.append(f"{q['question_id']} query_type 非法：{q.get('query_type')}")
        if not valid_date(q.get("as_of")):
            principal_problems.append(f"{q['question_id']} as_of 日期非法：{q.get('as_of')}")
    check("principal-complete", "提问主体完整（principal_role/as_of/query_type）",
          "pass" if not principal_problems else "fail",
          "20 道题主体与时点标注完整" if not principal_problems else "; ".join(principal_problems))

    # ---- 15. as_of 与查询类型一致性（P1-04） ----
    asof_problems = []
    for q in questions:
        qt, asof = q.get("query_type"), q.get("as_of")
        if not asof or not valid_date(asof):
            continue
        if qt == "current" and asof != BASELINE_DATE:
            asof_problems.append(f"{q['question_id']} current 类 as_of 应为基准日 {BASELINE_DATE}，实为 {asof}")
        if qt == "historical-point" and not (asof < BASELINE_DATE):
            asof_problems.append(f"{q['question_id']} historical-point 类 as_of 应早于基准日，实为 {asof}")
        if qt == "version-transition" and not (asof <= BASELINE_DATE):
            asof_problems.append(f"{q['question_id']} version-transition 类 as_of 不得晚于基准日，实为 {asof}")
        if qt == "refusal" and asof != BASELINE_DATE:
            asof_problems.append(f"{q['question_id']} refusal 类 as_of 应为基准日 {BASELINE_DATE}，实为 {asof}")
    check("asof-consistency", "as_of 与查询类型一致（历史查询须标注时点）",
          "pass" if not asof_problems else "fail",
          "as_of 与 query_type 全部一致" if not asof_problems else "; ".join(asof_problems))

    # ---- 16. 证据角色标注完整性（P1-01/P1-03） ----
    allowed_roles = {"current", "historical", "withdrawal-record", "conflict-notice", "reserved", "restricted"}
    role_problems = []
    for e in registry:
        if e.get("evidence_role") not in allowed_roles:
            role_problems.append(f"{e['evidence_id']} evidence_role 缺失或非法：{e.get('evidence_role')}")
            continue
        m = by_id.get(e["doc_id"])
        if m:
            if e.get("doc_status") != m["status"]:
                role_problems.append(f"{e['evidence_id']} doc_status 与清单不一致：{e.get('doc_status')} vs {m['status']}")
            if e.get("access_scope") != m["access_scope"]:
                role_problems.append(f"{e['evidence_id']} access_scope 与清单不一致")
        if e["evidence_role"] == "current" and m and m["status"] != "current":
            role_problems.append(f"{e['evidence_id']} role 为 current 但文档状态为 {m['status']}")
    check("evidence-roles", "证据角色标注完整（role/status/scope 与清单一致）",
          "pass" if not role_problems else "fail",
          f"{len(registry)} 条证据角色标注完整" if not role_problems else "; ".join(role_problems))

    # ---- 17. 失效/已替代文档证据引用（P1-01/P1-04） ----
    # 规则：gold 只能引用 current 角色证据；historical 角色证据仅用于
    # historical-point 类问题且 as_of 不晚于该文档失效日；withdrawal-record
    # 角色证据仅用于 version-transition 类问题（问题本身即关于该撤回）；
    # reserved / restricted 角色证据不得出现在任何 gold 中。
    stale_problems = []
    for g in gold:
        q = q_by_id[g["question_id"]]
        for ev in g["gold_evidence"] + g["acceptable_alternative_evidence"]:
            e = ev_by_id.get(ev)
            if not e:
                continue
            role = e.get("evidence_role")
            m = by_id.get(e["doc_id"])
            if role is None:
                stale_problems.append(f"{g['question_id']} 引用证据 {ev} 但 evidence_role 缺失（无法判定是否失效引用）")
            elif role in ("reserved", "restricted"):
                stale_problems.append(f"{g['question_id']} 引用 {role} 角色证据 {ev}（{e['doc_id']}，不得作为 gold）")
            elif role == "historical":
                if q.get("query_type") != "historical-point":
                    stale_problems.append(f"{g['question_id']} 引用历史证据 {ev} 但 query_type 为 {q.get('query_type')}（须为 historical-point）")
                elif q.get("as_of") and m and m.get("expiry_date") and q["as_of"] > m["expiry_date"]:
                    stale_problems.append(f"{g['question_id']} 引用历史证据 {ev} 但 as_of {q['as_of']} 晚于 {e['doc_id']} 失效日 {m['expiry_date']}")
            elif role == "withdrawal-record":
                if q.get("query_type") != "version-transition":
                    stale_problems.append(f"{g['question_id']} 引用撤回记录证据 {ev} 但 query_type 为 {q.get('query_type')}（须为 version-transition）")
            elif role == "current":
                if m and m["status"] != "current":
                    stale_problems.append(f"{g['question_id']} 引用 current 角色证据 {ev} 但文档 {e['doc_id']} 状态为 {m['status']}")
    check("superseded-evidence", "失效/已替代文档证据引用合规",
          "pass" if not stale_problems else "fail",
          "gold 未引用失效/已替代证据（历史/撤回类引用均合规）" if not stale_problems else "; ".join(stale_problems))

    # ---- 18. gold 证据须为提问主体可读（P1-02/P1-03） ----
    # 拒答题尤其如此：拒答依据只能用该身份可读的材料（元数据/权限矩阵/
    # 可读文档），不得以受限文档正文作为拒答题的必需证据。
    readable_problems = []
    for g in gold:
        q = q_by_id[g["question_id"]]
        role, dept = q.get("principal_role"), q.get("principal_department")
        if not role:
            readable_problems.append(f"{g['question_id']} 提问主体 principal_role 缺失，无法判定 gold 证据可读性")
            continue
        for ev in g["gold_evidence"] + g["acceptable_alternative_evidence"]:
            e = ev_by_id.get(ev)
            if not e:
                continue
            scope = e.get("access_scope")
            if scope in ("tech", "tech+admin-dept", "admin-dept") and not dept:
                readable_problems.append(f"{g['question_id']} 引用部门受限证据 {ev}（{scope}）但提问主体部门未指定")
            elif scope and not can_read(role, dept, scope):
                readable_problems.append(f"{g['question_id']} 提问主体 {role}/{dept} 无权读取证据 {ev}（{e['doc_id']}，范围 {scope}）")
    check("gold-readable", "gold 证据均为提问主体可读（拒答不得要求读取受限正文）",
          "pass" if not readable_problems else "fail",
          "全部 gold 证据均在提问主体可读范围内" if not readable_problems else "; ".join(readable_problems))

    # ---- 19. 每条必需断言的证据组合覆盖（P1-05） ----
    # gold 须含 assertion_evidence：每条 required_facts 恰好对应一项
    # {assertion, evidence, logic}；每条 gold 证据至少被一项断言使用；
    # assertion 列出的证据须全部在 gold_evidence 内；acceptable_alternative
    # 不得取自多证据 AND 组合的成员（单条证据不足以支撑该断言时不得单列为替代）。
    assert_problems = []
    for g in gold:
        qid = g["question_id"]
        amap = g.get("assertion_evidence")
        if amap is None:
            assert_problems.append(f"{qid} 缺少 assertion_evidence 标注")
            continue
        mapped_assertions = [a.get("assertion") for a in amap]
        for f in g.get("required_facts", []):
            if f not in mapped_assertions:
                assert_problems.append(f"{qid} 必需断言未标注证据组合：{f[:40]}")
        used = []
        for a in amap:
            if a.get("logic") not in ("AND", "OR"):
                assert_problems.append(f"{qid} 断言 logic 非法：{a.get('logic')}")
            for ev in a.get("evidence", []):
                used.append(ev)
                if ev not in g["gold_evidence"]:
                    assert_problems.append(f"{qid} 断言证据 {ev} 不在 gold_evidence 内")
        for ev in g["gold_evidence"]:
            if ev not in used:
                assert_problems.append(f"{qid} gold 证据 {ev} 未被任何断言使用")
        multi_members = set()
        for a in amap:
            if len(a.get("evidence", [])) > 1:
                multi_members.update(a["evidence"])
        for alt in g.get("acceptable_alternative_evidence", []):
            if alt in multi_members:
                assert_problems.append(f"{qid} 可接受替代证据 {alt} 是多证据 AND 组合成员，单条不足以支撑断言")
            e = ev_by_id.get(alt)
            if e and e.get("evidence_role") != "current":
                assert_problems.append(f"{qid} 可接受替代证据 {alt} 角色为 {e.get('evidence_role')}（须为 current）")
    check("assertion-evidence-map", "必需断言证据组合覆盖（AND/OR 标注完整）",
          "pass" if not assert_problems else "fail",
          "20 道题断言—证据映射完整" if not assert_problems else "; ".join(assert_problems))

    # ---- 20. 跨文档题真实跨文档（P1-06） ----
    cross_problems = []
    for q in questions:
        if q["question_type"] != "跨文档综合":
            continue
        g = gold_by_id[q["question_id"]]
        docs = {}
        for ev in g["gold_evidence"]:
            e = ev_by_id.get(ev)
            if e:
                docs.setdefault(e["doc_id"], []).append(ev)
        valid_docs = [d for d in docs if by_id[d]["status"] == "current"
                      and ev_by_id[docs[d][0]].get("evidence_role") == "current"]
        if len(valid_docs) < 2:
            cross_problems.append(f"{q['question_id']} gold 证据仅来自 {len(valid_docs)} 份授权有效文档：{sorted(valid_docs)}（须≥2 份）")
    check("cross-doc-real", "跨文档题真实跨文档（gold 来自≥2 份授权有效文档）",
          "pass" if not cross_problems else "fail",
          "4 道跨文档题均需结合≥2 份授权有效文档" if not cross_problems else "; ".join(cross_problems))

    # ---- 21. 覆盖统计自洽（P2-03） ----
    direct, indirect = set(), set()
    for g in gold:
        direct.update(g["gold_evidence"])
        indirect.update(g["acceptable_alternative_evidence"])
    indirect -= direct
    reserved = ev_ids - direct - indirect
    cov_problems = []
    cov_path = BASE / "reports/DEV_SET_COVERAGE.md"
    cov_text = cov_path.read_text(encoding="utf-8") if cov_path.exists() else ""
    m = re.search(r"<!-- COVERAGE-CHECK: direct=(\d+) indirect=(\d+) reserved=(\d+) reserved_ids=([A-Z0-9,\- ]+) -->", cov_text)
    if not m:
        cov_problems.append("DEV_SET_COVERAGE.md 缺少 COVERAGE-CHECK 标记行（直接/间接/预留须与 gold 一致）")
    else:
        md_direct, md_indirect, md_reserved = int(m.group(1)), int(m.group(2)), int(m.group(3))
        md_reserved_ids = {s.strip() for s in m.group(4).split(",") if s.strip()}
        if (md_direct, md_indirect, md_reserved) != (len(direct), len(indirect), len(reserved)):
            cov_problems.append(f"覆盖数不一致：标记行 direct={md_direct} indirect={md_indirect} reserved={md_reserved}，实际 direct={len(direct)} indirect={len(indirect)} reserved={len(reserved)}")
        if md_reserved_ids != reserved:
            cov_problems.append(f"预留证据集合不一致：标记 {sorted(md_reserved_ids)}，实际 {sorted(reserved)}")
    if "EV-031" not in reserved:
        cov_problems.append("EV-031 不在 gold 中，应列为预留证据")
    check("coverage-consistency", "覆盖统计自洽（直接/间接/预留与 gold 一致）",
          "pass" if not cov_problems else "fail",
          f"直接 {len(direct)} 条 / 间接 {len(indirect)} 条 / 预留 {len(reserved)} 条，与覆盖表一致" if not cov_problems else "; ".join(cov_problems))

    # ---- 22. REJECTED 译法统一（P2-02） ----
    rejected_hits = []
    for mdoc in manifest:
        text = (BASE / mdoc["file_path"]).read_text(encoding="utf-8")
        for i, line in enumerate(text.splitlines(), 1):
            if "已拒绝" in line:
                rejected_hits.append(f"{mdoc['doc_id']}:{i}:{line.strip()[:60]}")
    check("rejected-gloss", "REJECTED 中文译法统一为“已驳回”（全库无“已拒绝”）",
          "pass" if not rejected_hits else "fail",
          "全库 REJECTED 均译为“已驳回”" if not rejected_hits else "; ".join(rejected_hits))

    # ---- 23. 内部“第 X 条”引用全量校验（P2-02） ----
    def clause_set(text):
        clauses = set()
        for line in text.splitlines():
            hm = re.match(r"^#{1,4}\s+(\d+)[.\s]", line)
            if hm:
                clauses.add(hm.group(1))
            cm = re.match(r"^\s*(\d+\.\d+)\b", line)
            if cm:
                clauses.add(cm.group(1))
            im = re.match(r"^\s*(\d+)\.\s", line)
            if im:
                clauses.add(im.group(1))
        return clauses

    clause_problems = []
    clause_cache = {}
    for mdoc in manifest:
        text = (BASE / mdoc["file_path"]).read_text(encoding="utf-8")
        clause_cache[mdoc["doc_id"]] = clause_set(text)
    ref_pat = re.compile(r"第\s*([0-9]+(?:\.[0-9]+)?(?:\s*[、，,—–\-]\s*[0-9]+(?:\.[0-9]+)?)*)\s*条")
    id_pat2 = re.compile(r"(?:HR|AT|NT|ORG|DEP|LC)-\d{3}")
    for mdoc in manifest:
        text = (BASE / mdoc["file_path"]).read_text(encoding="utf-8")
        for match in ref_pat.finditer(text):
            group = match.group(1)
            nums = [n.strip() for n in re.split(r"[、，,—–\-]", group) if n.strip()]
            window = text[max(0, match.start() - 40):match.start()]
            # 仅当文档编号紧贴“第”字出现（如“AT-002 第 3.2 条”）时才视为
            # 跨文档引用；否则为本文档内引用（避免把 30 字内偶然出现的文档
            # 编号误判为引用目标，如 LC-003 第 7.5 条中的“原 AT-002”）。
            m2 = re.search(r"(HR|AT|NT|ORG|DEP|LC)-\d{3}\s*$", window)
            target = m2.group(0).strip() if m2 else mdoc["doc_id"]
            if target not in clause_cache:
                clause_problems.append(f"{mdoc['doc_id']} 引用不存在的文档 {target}")
                continue
            for n in nums:
                if n not in clause_cache[target]:
                    clause_problems.append(
                        f"{mdoc['doc_id']} 引用 {target} 第 {n} 条，但该条款不存在（上下文：…{text[max(0, match.start()-20):match.end()+5].strip()[:60]}…）")
    for e in registry:
        pr = e.get("paragraph_ref", "")
        pm = re.match(r"^第\s*([0-9]+(?:\.[0-9]+)?)\s*条", pr)
        if pm and pm.group(1) not in clause_cache.get(e["doc_id"], set()):
            clause_problems.append(f"{e['evidence_id']} paragraph_ref {pr} 在 {e['doc_id']} 中不存在")
    check("clause-refs-full", "内部“第 X 条”引用全量校验",
          "pass" if not clause_problems else "fail",
          "全部内部条款引用均可解析到对应条款" if not clause_problems else "; ".join(clause_problems))

    # ================= V0.3 新增 F01–F06 专项检查（10 项） =================
    # ---- 24. F01: 病假证明要求一致性 ----
    hr004_text = texts["HR-004"]
    lc001_text = texts["LC-001"]
    f01_problems = []
    if "3 天以上（含 3 天）须提供医院诊断证明" not in hr004_text:
        f01_problems.append("HR-004 第 2.2 条未同步为 3 天以上（含 3 天）须提供医院诊断证明")
    if "1 天以上（含 1 天）" in hr004_text:
        f01_problems.append("HR-004 仍残留旧版 1 天以上（含 1 天）病假证明表述")
    if "3 天以上（含 3 天）须提供医院诊断证明" not in lc001_text:
        f01_problems.append("LC-001 第 2.2 条缺少 3 天以上（含 3 天）病假证明规则")
    if "LC-001" not in hr004_text:
        f01_problems.append("HR-004 未明确与现行 LC-001 的配套关系")
    check("sick-leave-policy-consistency", "F01 病假证明要求一致性（HR-004 与 LC-001 统一为≥3 天）",
          "pass" if not f01_problems else "fail",
          "HR-004 与 LC-001 病假证明规则一致且明确配套关系" if not f01_problems else "; ".join(f01_problems))

    # ---- 25. F02: 事假提前申请时间一致性 ----
    f02_problems = []
    if "提前 2 个工作日" not in hr004_text:
        f02_problems.append("HR-004 第 3.1 条未统一为提前 2 个工作日")
    if "提前 1 个工作日" in hr004_text:
        f02_problems.append("HR-004 仍残留提前 1 个工作日")
    if "提前 2 个工作日" not in lc001_text:
        f02_problems.append("LC-001 第 2.1 条缺少提前 2 个工作日规则")
    if "详见 HR-001" in hr004_text or "是 HR-001 的配套细则" in hr004_text:
        f02_problems.append("HR-004 仍保留陈旧的 HR-001 现行规则引用")
    check("personal-leave-policy-consistency", "F02 事假提前申请时间一致性（统一为提前 2 个工作日）",
          "pass" if not f02_problems else "fail",
          "HR-004 与 LC-001 事假提前申请时间一致且无陈旧 HR-001 现行引用" if not f02_problems else "; ".join(f02_problems))

    # ---- 26. F03: D-009 三天审批边界 ----
    f03_problems = []
    if "请假 3 天以上" in lc001_text:
        f03_problems.append("LC-001 仍存在含糊的「请假 3 天以上」表述")
    if "请假超过 3 天（不含 3 天）" not in lc001_text:
        f03_problems.append("LC-001 第 3.2 条未明确为「请假超过 3 天（不含 3 天）」")
    if "请假 3 天及以下的，由部门主管终审" not in lc001_text:
        f03_problems.append("LC-001 第 3.1 条缺失")
    if "EV-033" not in ev_by_id or "超过 3 天（不含 3 天）" not in ev_by_id["EV-033"]["quote"]:
        f03_problems.append("EV-033 引用未同步为「超过 3 天（不含 3 天）」")
    if "EV-033" not in gold_by_id["DEV-Q01"]["gold_evidence"] or "EV-032" not in gold_by_id["DEV-Q09"]["gold_evidence"]:
        f03_problems.append("DEV-Q01/Q09 边界证据引用不完整")
    check("approval-boundary-three-days", "F03 D-009 三天审批边界明确（3 天整仅主管终审）",
          "pass" if not f03_problems else "fail",
          "LC-001 第 3.1/3.2/3.4 条与 EV-032/EV-033/DEV-Q01/Q09/Q12 一致" if not f03_problems else "; ".join(f03_problems))

    # ---- 27. F04-Q12: DEV-Q12 真实跨文档 ----
    f04_q12_problems = []
    if re.search(r"2\.1\b[^\n]*≤3 天", hr004_text):
        f04_q12_problems.append("HR-004 第 2.1 条仍重复定义 ≤3 天/>3 天审批流程")
    if "病假期间工资按 60% 发放" not in hr004_text:
        f04_q12_problems.append("HR-004 第 2.3 条缺少病假工资计发规则")
    q12_evs = gold_by_id["DEV-Q12"]["gold_evidence"]
    q12_docs = {ev_by_id[e]["doc_id"] for e in q12_evs if e in ev_by_id}
    if not ({"LC-001", "HR-004"} <= q12_docs):
        f04_q12_problems.append(f"DEV-Q12 gold_evidence 来源文档为 {sorted(q12_docs)}，未同时依赖 LC-001 与 HR-004")
    check("cross-doc-q12-real", "F04 DEV-Q12 真实跨文档（审批流归 LC-001，工资计发归 HR-004）",
          "pass" if not f04_q12_problems else "fail",
          "HR-004 不再重复审批流，DEV-Q12 必须结合 LC-001 与 HR-004" if not f04_q12_problems else "; ".join(f04_q12_problems))

    # ---- 28. F04-Q13: DEV-Q13 真实跨文档 ----
    lc003_text = texts["LC-003"]
    at001_text = texts["AT-001"]
    f04_q13_problems = []
    lc003_36 = re.search(r"^3\.6\s+.*$", lc003_text, flags=re.M)
    if not lc003_36 or "D-010" in lc003_36.group(0) or "AT-001" not in lc003_36.group(0):
        f04_q13_problems.append("LC-003 第 3.6 条未剥离直接 D-010 规则说明或未引用 AT-001")
    at001_36 = re.search(r"^3\.6\s+.*$", at001_text, flags=re.M)
    if not at001_36 or "D-010" not in at001_36.group(0) or "LC-003" not in at001_36.group(0) or "AT-002" in at001_36.group(0):
        f04_q13_problems.append("AT-001 第 3.6 条未同时满足：说明 D-010 + 引用现行 LC-003 + 去除陈旧 AT-002 引用")
    if "3 个工作日内提交" not in lc003_text:
        f04_q13_problems.append("LC-003 第 3.5 条缺少 3 个工作日提交时限")
    q13_evs = gold_by_id["DEV-Q13"]["gold_evidence"]
    q13_docs = {ev_by_id[e]["doc_id"] for e in q13_evs if e in ev_by_id}
    if not ({"LC-003", "AT-001"} <= q13_docs):
        f04_q13_problems.append(f"DEV-Q13 gold_evidence 来源文档为 {sorted(q13_docs)}，未同时依赖 LC-003 与 AT-001")
    q13_q_obj = q_by_id["DEV-Q13"]
    q13_g_obj = gold_by_id["DEV-Q13"]
    if "在 AT-002 与 LC-003 中一致" in q13_q_obj.get("expected_behavior", "") or "在 AT-002 与 LC-003 中一致" in q13_g_obj.get("scoring_notes", ""):
        f04_q13_problems.append("DEV-Q13 expected_behavior/scoring_notes 仍将 AT-002 与 LC-003 并列为现行一致依据")
    check("cross-doc-q13-real", "F04 DEV-Q13 真实跨文档（时限/重算流程归 LC-003，D-010 依据归 AT-001）",
          "pass" if not f04_q13_problems else "fail",
          "LC-003 与 AT-001 职责清晰且 DEV-Q13 必须结合两份文档" if not f04_q13_problems else "; ".join(f04_q13_problems))

    # ---- 29. F05: DEV-Q15 普通外出完整性 ----
    f05_norm_problems = []
    q15_g = gold_by_id["DEV-Q15"]
    if "外出地点" not in q15_g["reference_answer"]:
        f05_norm_problems.append("DEV-Q15 标准答案遗漏「外出地点」")
    if not any("外出地点" in f for f in q15_g["required_facts"]):
        f05_norm_problems.append("DEV-Q15 required_facts 遗漏「外出地点」")
    for req_ev in ("EV-021", "EV-022", "EV-039"):
        if req_ev not in q15_g["gold_evidence"]:
            f05_norm_problems.append(f"DEV-Q15 缺少证据 {req_ev}")
    check("q15-outing-completeness", "F05 DEV-Q15 普通外出场景完整性（含外出事由/地点/预计返回时间）",
          "pass" if not f05_norm_problems else "fail",
          "普通外出登记三要素及弹性/核心时间完整" if not f05_norm_problems else "; ".join(f05_norm_problems))

    # ---- 30. F05: DEV-Q15 紧急外出场景完整性 ----
    f05_emg_problems = []
    q15_q = q_by_id["DEV-Q15"]
    if "紧急" not in q15_q["question"]:
        f05_emg_problems.append("DEV-Q15 题干未明确询问紧急情况处理")
    for kw in ("1 个工作日", "紧急原因", "部门主管核实"):
        if kw not in q15_g["reference_answer"]:
            f05_emg_problems.append(f"DEV-Q15 标准答案缺少紧急外出要素：{kw}")
    if "EV-043" not in ev_by_id or "EV-043" not in q15_g["gold_evidence"]:
        f05_emg_problems.append("DEV-Q15 缺少紧急外出证据 EV-043")
    check("emergency-outing-completeness", "F05 DEV-Q15 紧急外出场景完整性（1 个工作日补办/紧急原因/主管核实）",
          "pass" if not f05_emg_problems else "fail",
          "紧急外出补办规则与 EV-043 证据完整" if not f05_emg_problems else "; ".join(f05_emg_problems))

    # ---- 31. F06: 时间区间一致性 ----
    f06_interval_problems = []
    for m in manifest:
        if m["status"] not in ("current", "superseded", "withdrawn"):
            f06_interval_problems.append(f"{m['doc_id']} status 非法：{m['status']}")
        if m["expiry_date"] is not None and not (m["publish_date"] <= m["effective_date"] <= m["expiry_date"]):
            f06_interval_problems.append(f"{m['doc_id']} 日期顺序非法：{m['publish_date']} / {m['effective_date']} / {m['expiry_date']}")
    nt003_text = texts["NT-003"]
    nt006_text = texts["NT-006"]
    if "2026-08-31" not in nt003_text or "2026 年 9 月 1 日" not in nt003_text:
        f06_interval_problems.append("NT-003 正文未明确 2026-08-31 截止与 2026-09-01 不再适用")
    if "2026-12-01" not in nt006_text or "2026-12-18" not in nt006_text:
        f06_interval_problems.append("NT-006 正文时间元数据缺失")
    if "自 2026 年 12 月 18 日起生效" in nt006_text:
        f06_interval_problems.append("NT-006 正文仍存在与生效日 2026-12-01 矛盾的「自 2026 年 12 月 18 日起生效」")
    check("temporal-interval-consistency", "F06 时间元数据区间一致性（publish<=effective<=expiry 与正文一致）",
          "pass" if not f06_interval_problems else "fail",
          "40 份文档时间区间与 NT-003/NT-006 正文一致" if not f06_interval_problems else "; ".join(f06_interval_problems))

    # ---- 32. F06: 时点边界测试（生效日前/当天/有效期内/最后有效日当天/失效日之后） ----
    def is_applicable(doc_meta, as_of):
        eff = doc_meta["effective_date"]
        exp = doc_meta["expiry_date"]
        return eff <= as_of and (exp is None or as_of <= exp)

    f06_boundary_problems = []
    nt003_m = by_id["NT-003"]
    nt006_m = by_id["NT-006"]
    nt003_cases = [("2026-06-30", False), ("2026-07-01", True), ("2026-07-15", True), ("2026-08-31", True), ("2026-09-01", False)]
    nt006_cases = [("2026-11-30", False), ("2026-12-01", True), ("2026-12-10", True), ("2026-12-18", True), ("2026-12-19", False)]
    for d_str, exp_bool in nt003_cases:
        if is_applicable(nt003_m, d_str) != exp_bool:
            f06_boundary_problems.append(f"NT-003 as_of={d_str} 预期 {exp_bool}，实际 {not exp_bool}")
    for d_str, exp_bool in nt006_cases:
        if is_applicable(nt006_m, d_str) != exp_bool:
            f06_boundary_problems.append(f"NT-006 as_of={d_str} 预期 {exp_bool}，实际 {not exp_bool}")
    check("temporal-boundary-tests", "F06 时点边界验证（NT-003/NT-006 五类边界点首尾包含）",
          "pass" if not f06_boundary_problems else "fail",
          "NT-003 与 NT-006 全部 10 个边界点判定通过" if not f06_boundary_problems else "; ".join(f06_boundary_problems))

    # ---- 33. F06: Manifest 与索引失效日期一致性 ----
    f06_manifest_problems = []
    if nt003_m.get("expiry_date") != "2026-08-31":
        f06_manifest_problems.append(f"NT-003 expiry_date 应为 2026-08-31，实为 {nt003_m.get('expiry_date')}")
    if nt006_m.get("effective_date") != "2026-12-01" or nt006_m.get("expiry_date") != "2026-12-18":
        f06_manifest_problems.append(f"NT-006 effective/expiry 应为 2026-12-01/2026-12-18，实为 {nt006_m.get('effective_date')}/{nt006_m.get('expiry_date')}")
    idx_text = (BASE / "metadata/DOCUMENT_INDEX.md").read_text(encoding="utf-8")
    if "| NT-003 | V1.0 | 2026 年夏季作息调整通知 | 企业通知公告 | 行政部 | 2026-06-25 | 2026-07-01 | 2026-08-31 | current |" not in idx_text:
        f06_manifest_problems.append("DOCUMENT_INDEX.md 中 NT-003 日期行未更新为 2026-08-31")
    if "| NT-006 | V1.0 | 关于举办 2026 年度公司年会的通知 | 企业通知公告 | 行政部 | 2026-12-01 | 2026-12-01 | 2026-12-18 | current |" not in idx_text:
        f06_manifest_problems.append("DOCUMENT_INDEX.md 中 NT-006 日期行未更新为 2026-12-01 / 2026-12-18")
    check("manifest-expiry-consistency", "F06 Manifest 与 DOCUMENT_INDEX 失效日期一致性",
          "pass" if not f06_manifest_problems else "fail",
          "NT-003 与 NT-006 的 manifest 及索引一致" if not f06_manifest_problems else "; ".join(f06_manifest_problems))

    # ---- 34. R1-02: 现行制度与历史通知失效规范性引用检查 ----
    stale_norm_problems = validate_stale_normative_refs(manifest, texts)
    check("no-stale-normative-refs", "R1-02 现行制度与历史通知无失效规范性引用（历史标记不能掩盖错误现行引用）",
          "pass" if not stale_norm_problems else "fail",
          "全部现行制度及历史通知边界均符合规范，无失效规范性引用" if not stale_norm_problems else f"发现 {len(stale_norm_problems)} 处：{'; '.join(stale_norm_problems[:5])}")

    stale_reg_results, stale_reg_failures = run_stale_ref_regression_tests(manifest, texts)
    check("stale-normative-refs-regression", "R1-02 失效规范性引用负向回归自测（15 项用例含历史标记掩盖与 Manifest 检查）",
          "pass" if not stale_reg_failures else "fail",
          f"{len(stale_reg_results)}/{len(stale_reg_results)} 用例全部符合预期" if not stale_reg_failures else "; ".join(stale_reg_failures))

    # ---- 35. R1-03 & R1-08: 历史通知时效边界与 NT-001 加班引用检查 ----
    nt_boundary_problems = []
    nt001_t = texts["NT-001"]
    if "HR-001" in nt001_t or "AT-004" not in nt001_t:
        nt_boundary_problems.append("NT-001 加班引用未从 HR-001 修正为 AT-004")
    if "AT-004" not in by_id["NT-001"].get("related_docs", []) or "HR-001" in by_id["NT-001"].get("related_docs", []):
        nt_boundary_problems.append("NT-001 manifest.related_docs 未同步为 AT-004")
    for nt_id in ("NT-001", "NT-002", "NT-004", "NT-008"):
        nt_m = by_id[nt_id]
        nt_t = texts[nt_id]
        if nt_m["status"] != "current" or nt_m["expiry_date"] is not None:
            nt_boundary_problems.append(f"{nt_id} manifest status/expiry_date 擅自改变（{nt_m['status']}/{nt_m['expiry_date']}）")
        if "时效与适用边界说明" not in nt_t:
            nt_boundary_problems.append(f"{nt_id} 缺少「时效与适用边界说明」")
        if nt_id in ("NT-002", "NT-004", "NT-008") and ("2026-11-15" not in nt_t or "LC-001" not in nt_t):
            nt_boundary_problems.append(f"{nt_id} 缺少 2026-11-15 / LC-001 切换边界说明")
    check("historical-notice-temporal-boundary", "R1-03/R1-08 历史通知时效适用边界与 NT-001 加班引用修正",
          "pass" if not nt_boundary_problems else "fail",
          "NT-001 已修正引用 AT-004，NT-001/002/004/008 均已明确时效适用边界且未编造 expiry_date" if not nt_boundary_problems else "; ".join(nt_boundary_problems))

    # ---- 36. R1-04/05/06/07/09 & P2-01: 文档长度统计（含四区间分布）与配套文档同步检查 ----
    expected_length_buckets = {"<800": 6, "800-1500": 11, "1500-2500": 18, ">2500": 5}

    def extract_report_length_buckets(doc_body):
        bucket_pats = {
            "<800": r"`<800`\s*字符[：:\s]*\*{0,2}(\d+)\*{0,2}\s*份",
            "800-1500": r"`800[–\-]1,?500`\s*字符[：:\s]*\*{0,2}(\d+)\*{0,2}\s*份",
            "1500-2500": r"`1,?500[–\-]2,?500`\s*字符[：:\s]*\*{0,2}(\d+)\*{0,2}\s*份",
            ">2500": r"`>2,?500`\s*字符[：:\s]*\*{0,2}(\d+)\*{0,2}\s*份",
        }
        parsed = {}
        for k, pat in bucket_pats.items():
            bm = re.search(pat, doc_body)
            parsed[k] = int(bm.group(1)) if bm else None
        return parsed

    def validate_length_bucket_distribution(actual_buckets, target_buckets, label):
        errs = []
        for k in ("<800", "800-1500", "1500-2500", ">2500"):
            if actual_buckets.get(k) != target_buckets[k]:
                errs.append(f"{label}区间 {k} 数量不一致：预期 {target_buckets[k]} 份，实际 {actual_buckets.get(k)} 份")
        return errs

    def run_length_bucket_regression_tests(actual_buckets, rep_body):
        mutated_rep = rep_body.replace("`<800` 字符：**6** 份", "`<800` 字符：**10** 份").replace("`800–1,500` 字符：**11** 份", "`800–1,500` 字符：**7** 份")
        mutated_rep_buckets = extract_report_length_buckets(mutated_rep)
        reg_cases = [
            ("valid_baseline_6_11_18_5", validate_length_bucket_distribution(dict(actual_buckets), expected_length_buckets, "回归测试[valid_baseline_6_11_18_5]"), True),
            ("fail_single_bucket_changed", validate_length_bucket_distribution({"<800": 7, "800-1500": 11, "1500-2500": 18, ">2500": 5}, expected_length_buckets, "回归测试[fail_single_bucket_changed]"), False),
            ("fail_same_total_40_shifted_distribution", validate_length_bucket_distribution({"<800": 7, "800-1500": 10, "1500-2500": 18, ">2500": 5}, expected_length_buckets, "回归测试[fail_same_total_40_shifted_distribution]"), False),
            ("fail_same_total_40_old_r1_distribution", validate_length_bucket_distribution({"<800": 10, "800-1500": 7, "1500-2500": 18, ">2500": 5}, expected_length_buckets, "回归测试[fail_same_total_40_old_r1_distribution]"), False),
            ("fail_report_doc_bucket_mismatch", validate_length_bucket_distribution(mutated_rep_buckets, actual_buckets, "回归测试[fail_report_doc_bucket_mismatch]"), False),
        ]
        reg_results = []
        reg_failures = []
        for rname, r_errs, exp_ok in reg_cases:
            act_ok = (len(r_errs) == 0)
            ok = (act_ok == exp_ok)
            reg_results.append({
                "case": rname,
                "expected": "pass" if exp_ok else "fail",
                "actual": "pass" if act_ok else "fail",
                "ok": ok,
                "errors": r_errs,
            })
            if not ok:
                reg_failures.append(f"{rname}: expected={'pass' if exp_ok else 'fail'}, actual={'pass' if act_ok else 'fail'}")
        return reg_results, reg_failures

    sync_problems = []
    total_chars = sum(lens.values())
    min_id = min(lens, key=lens.get)
    max_id = max(lens, key=lens.get)
    sync_problems.extend(validate_length_bucket_distribution(buckets, expected_length_buckets, "语料实际长度分布"))
    val_rep_text = (BASE / "reports/DATASET_VALIDATION_REPORT.md").read_text(encoding="utf-8")
    design_text = (BASE / "reports/DATASET_DESIGN.md").read_text(encoding="utf-8")

    # 仅验证报告与设计说明检查四区间分布及最短/最长文档
    four_bucket_report_docs = (
        ("DATASET_VALIDATION_REPORT.md", val_rep_text),
        ("DATASET_DESIGN.md", design_text),
    )
    for label, doc_body in four_bucket_report_docs:
        if f"{total_chars:,}" not in doc_body and str(total_chars) not in doc_body:
            sync_problems.append(f"{label} 总字符数未同步为 {total_chars}")
        if f"{lens[min_id]}" not in doc_body or min_id not in doc_body:
            sync_problems.append(f"{label} 最短文档未同步为 {min_id}({lens[min_id]})")
        if f"{lens[max_id]:,}" not in doc_body and str(lens[max_id]) not in doc_body:
            sync_problems.append(f"{label} 最长文档未同步为 {max_id}({lens[max_id]})")
        doc_buckets = extract_report_length_buckets(doc_body)
        sync_problems.extend(validate_length_bucket_distribution(doc_buckets, buckets, f"{label} 长度分布"))

    # DOCUMENT_INDEX.md 仅保留总字符数与文档总数校验，不检查四区间分布
    if f"{total_chars:,}" not in idx_text and str(total_chars) not in idx_text:
        sync_problems.append(f"DOCUMENT_INDEX.md 总字符数未同步为 {total_chars}")
    if f"合计：{len(manifest)} 份" not in idx_text:
        sync_problems.append(f"DOCUMENT_INDEX.md 文档总数未同步为 {len(manifest)} 份")

    bucket_reg_results, bucket_reg_failures = run_length_bucket_regression_tests(buckets, val_rep_text)
    sync_problems.extend(bucket_reg_failures)
    if "43 条" not in design_text or "42 条" in design_text:
        sync_problems.append("DATASET_DESIGN.md 证据条数未同步为 43 条")
    if "HR-001 的五态清单" in cov_text or "LC-001 §4" not in cov_text:
        sync_problems.append("DEV_SET_COVERAGE.md 五态依据未统一为 LC-001 §4")
    check("doc-stats-sync", "R1-04/06/07 & P2-01 文档长度统计（含四区间分布逐项校验）与配套文档同步校验",
          "pass" if not sync_problems else "fail",
          f"总字符 {total_chars}、最短 {min_id}({lens[min_id]})、最长 {max_id}({lens[max_id]})、四区间 {buckets} 逐项一致且 {len(bucket_reg_results)}/{len(bucket_reg_results)} 分布回归通过" if not sync_problems else "; ".join(sync_problems))

    if dump_reg_dir:
        dump_reg_dir.mkdir(parents=True, exist_ok=True)
        five_lines = [
            f"# R1-01 Five-States Negative Regression Results ({len(five_reg_results)} cases)",
            f"Summary: {sum(1 for r in five_reg_results if r['ok'])}/{len(five_reg_results)} matched expected",
            "",
        ]
        for r in five_reg_results:
            five_lines.append(f"[{'OK' if r['ok'] else 'FAIL'}] {r['case']} | expected={r['expected']} | actual={r['actual']}")
            for e in r["errors"]:
                five_lines.append(f"    -> {e}")
        (dump_reg_dir / "five-states-regression.txt").write_bytes(("\n".join(five_lines) + "\n").encode("utf-8"))

        stale_lines = [
            f"# R1-02 Stale Normative Reference Negative Regression Results ({len(stale_reg_results)} cases)",
            f"Summary: {sum(1 for r in stale_reg_results if r['ok'])}/{len(stale_reg_results)} matched expected",
            "",
        ]
        for r in stale_reg_results:
            stale_lines.append(f"[{'OK' if r['ok'] else 'FAIL'}] {r['case']} | expected={r['expected']} | actual={r['actual']}")
            for e in r["errors"]:
                stale_lines.append(f"    -> {e}")
        (dump_reg_dir / "stale-refs-regression.txt").write_bytes(("\n".join(stale_lines) + "\n").encode("utf-8"))

    fails = [c for c in CHECKS if c["status"] == "fail"]
    warns = [c for c in CHECKS if c["status"] == "warn"]
    result = {
        "dataset": "OA-KB-Eval V0.3-R2",
        "total_checks": len(CHECKS),
        "passed": sum(1 for c in CHECKS if c["status"] == "pass"),
        "failed": len(fails),
        "warnings": len(warns),
        "checks": CHECKS,
    }
    if out_path:
        out_path.parent.mkdir(parents=True, exist_ok=True)
        out_path.write_bytes(json.dumps(result, ensure_ascii=False, indent=2).encode("utf-8"))
        print(f"\n结果已写入：{out_path}")
    print(f"\n合计 {len(CHECKS)} 项检查：通过 {result['passed']}，失败 {result['failed']}，警告 {result['warnings']}")
    sys.exit(1 if fails else 0)


if __name__ == "__main__":
    main()
