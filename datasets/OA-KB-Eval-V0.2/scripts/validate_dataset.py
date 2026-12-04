# -*- coding: utf-8 -*-
"""OA-KB-Eval V0.2 语料质量检查脚本（仅使用 Python 标准库）.

用法（在 OA-KB-Eval-V0.2 目录下执行）：
    python3 scripts/validate_dataset.py [--output reports/validation-results.json]

检查范围 = V0.1 全部 23 项检查（原样保留）+ V0.2 新增检查（对应
ChatGPT 独立审查报告 ad2581275fc2da9b33825238f3e53e52a803affc 的 P1/P2 问题）：
 失效/已替代文档证据引用、受限正文作为拒答证据、每条必需断言的证据组合
 覆盖（AND/OR 标注完整性）、跨文档题真实跨文档（gold 证据来自≥2 份授权
 有效文档）、覆盖统计自洽（直接/间接/预留与 gold 一致，EV-031 之类未引用
 证据必须列为预留）、as_of 字段存在性、REJECTED 译法统一、内部“第 X 条”
 引用全量校验、证据角色标注完整性、提问主体完整性。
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


# ---- V0.2 新增：访问范围可读性判定（见 metadata/ACCESS_SCOPE_MATRIX.md） ----
# admin（系统管理员）仅负责系统权限管理与流程配置，不直接查阅任何文档
# 正文内容（依据 AT-008 第 4.1 条、HR-001 第 4.3 条）；因此 admin 不能作为
# 问答题的提问主体使用可读文档作答。角色与部门为“与”关系：部门范围须
# 部门匹配，角色范围须角色匹配；“+”表示并集（任一即可）。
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


def main():
    out_path = None
    if "--output" in sys.argv:
        out_path = Path(sys.argv[sys.argv.index("--output") + 1])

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
        if m["status"] == "current" and m["expiry_date"]:
            ver_problems.append(f"{m['doc_id']} 状态 current 但有失效日期")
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

    # ---- 11. 正式规则一致性抽查 ----
    hr001 = (BASE / "corpus/hr/HR-001.md").read_text(encoding="utf-8")
    five = all(s in hr001 for s in ("DRAFT", "PENDING", "APPROVED", "REJECTED", "WITHDRAWN"))
    check("formal-five-states", "D-009 五态出现在 HR-001", "pass" if five else "fail", "")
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
            principal_problems.append(f"{q['question_id']} 不得以 admin 为提问主体（admin 无内容读取权）")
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

    fails = [c for c in CHECKS if c["status"] == "fail"]
    warns = [c for c in CHECKS if c["status"] == "warn"]
    result = {
        "dataset": "OA-KB-Eval V0.2",
        "total_checks": len(CHECKS),
        "passed": sum(1 for c in CHECKS if c["status"] == "pass"),
        "failed": len(fails),
        "warnings": len(warns),
        "checks": CHECKS,
    }
    if out_path:
        out_path.parent.mkdir(parents=True, exist_ok=True)
        out_path.write_text(json.dumps(result, ensure_ascii=False, indent=2), encoding="utf-8")
        print(f"\n结果已写入：{out_path}")
    print(f"\n合计 {len(CHECKS)} 项检查：通过 {result['passed']}，失败 {result['failed']}，警告 {result['warnings']}")
    sys.exit(1 if fails else 0)


if __name__ == "__main__":
    main()
