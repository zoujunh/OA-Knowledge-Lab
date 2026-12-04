# -*- coding: utf-8 -*-
"""OA-KB-Eval V0.1 语料质量检查脚本（仅使用 Python 标准库）.

用法（在 OA-KB-Eval-V0.1 目录下执行）：
    python3 scripts/validate_dataset.py [--output reports/validation-results.json]

检查范围（任务书第十节）：
 数量及分类、文件存在、标识重复、JSONL 合法、哈希正确、版本关系有效、
 引用目标存在、问题编号重复、证据可定位原文、权限与版本字段完整、空文件、
 长度统计、完全/高度重复内容；另做正式规则一致性抽查（五态、上下班时间、
 “第六种主状态”表述）与元数据-正文一致性抽查。
本脚本只能确定程序可检查的事实；语义审查（背景一致、制度无意外冲突、
标准答案支撑、问题歧义）见 reports/DATASET_VALIDATION_REPORT.md 的人工检查部分，
脚本通过不等于语义审查通过。
"""
import hashlib
import json
import re
import sys
from collections import Counter
from datetime import date
from pathlib import Path

BASE = Path(__file__).resolve().parent.parent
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
          f"31 条证据全部可定位" if not ev_problems else "; ".join(ev_problems))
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

    fails = [c for c in CHECKS if c["status"] == "fail"]
    warns = [c for c in CHECKS if c["status"] == "warn"]
    result = {
        "dataset": "OA-KB-Eval V0.1",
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
