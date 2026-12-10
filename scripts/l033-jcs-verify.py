"""Independent Python pre-validation and JCS reference driver for the L-033 fixtures."""

import hashlib
from collections import Counter
from datetime import date
import json
import re
import sys

MAX_BYTES = 8388608
MAX_DEPTH = 64
MAX_TOKEN = 128
MAX_STRING = 1048576
MAX_SAFE = 9007199254740991


class Rejected(ValueError):
    pass


class Number:
    def __init__(self, token):
        if len(token) > MAX_TOKEN:
            raise Rejected("NUMBER_TOKEN_LIMIT")
        self.token = token

    def integer(self, minimum):
        from decimal import Decimal

        # The lexical bound limits the coefficient; Decimal comparisons need no zero expansion.
        sign, coefficient, exponent = re.fullmatch(r"(-?)(\d+(?:\.\d+)?)(?:[eE]([+-]?\d+))?", self.token).groups()
        digits = coefficient.replace(".", "").lstrip("0")
        if not digits:
            if minimum > 0:
                raise Rejected("INTEGER_RANGE")
            return
        fraction = len(coefficient.partition(".")[2])
        scale = int(exponent or "0") - fraction
        trailing = len(digits) - len(digits.rstrip("0"))
        if scale + trailing < 0:
            raise Rejected("INTEGER_NOT_EXACT")
        if len(digits) + scale > 16 or not minimum <= Decimal(sign + coefficient + "e" + str(scale + fraction)) <= MAX_SAFE:
            raise Rejected("INTEGER_RANGE")


def text(value):
    if len(value) > MAX_STRING:
        raise Rejected("STRING_LIMIT")
    for character in value:
        scalar = ord(character)
        if 0xD800 <= scalar <= 0xDFFF:
            raise Rejected("UNPAIRED_SURROGATE")
        if 0xFDD0 <= scalar <= 0xFDEF or scalar & 0xFFFF >= 0xFFFE:
            raise Rejected("NONCHARACTER")
    return value


def scan_document(source):
    whitespace = re.compile(r"[ \r\n\t]*")
    numeric = re.compile(r"-?(?:0|[1-9][0-9]*)(?:\.[0-9]+)?(?:[eE][+-]?[0-9]+)?")
    literals = {"true": True, "false": False, "null": None}

    def string(index):
        try:
            decoded, end = json.decoder.scanstring(source, index + 1, True)
        except (json.JSONDecodeError, ValueError) as error:
            raise Rejected("JSON_GRAMMAR") from error
        return text(decoded), end

    def read(index, depth):
        index = whitespace.match(source, index).end()
        ch = source[index:index + 1]
        if ch == '"':
            return string(index)
        if ch in ("{", "["):
            if depth >= MAX_DEPTH:
                reject("DEPTH_LIMIT")
            is_object = ch == "{"
            closing = "}" if is_object else "]"
            output = {} if is_object else []
            index = whitespace.match(source, index + 1).end()
            if source[index:index + 1] == closing:
                return output, index + 1
            while True:
                if is_object:
                    if source[index:index + 1] != '"':
                        reject("JSON_GRAMMAR")
                    key, index = string(index)
                    if key in output:
                        reject("DUPLICATE_KEY")
                    index = whitespace.match(source, index).end()
                    if source[index:index + 1] != ":":
                        reject("JSON_GRAMMAR")
                    output[key], index = read(index + 1, depth + 1)
                else:
                    member, index = read(index, depth + 1)
                    output.append(member)
                index = whitespace.match(source, index).end()
                marker = source[index:index + 1]
                if marker == closing:
                    return output, index + 1
                if marker != ",":
                    reject("JSON_GRAMMAR")
                index = whitespace.match(source, index + 1).end()
        for literal, value in literals.items():
            if source.startswith(literal, index):
                return value, index + len(literal)
        found = numeric.match(source, index)
        if found is None or source[found.end():found.end()+1] in tuple("0123456789.eE"):
            reject("JSON_GRAMMAR")
        return Number(found.group()), found.end()

    value, end = read(0, 0)
    if whitespace.match(source, end).end() != len(source):
        reject("JSON_GRAMMAR")
    return value


def prevalidate(raw):
    raw = bytes(raw)
    if len(raw) > MAX_BYTES:
        raise Rejected("MAX_BYTES")
    if raw.startswith(b"\xef\xbb\xbf"):
        raise Rejected("BOM")
    try:
        source = raw.decode("utf-8", errors="strict")
    except UnicodeDecodeError as error:
        raise Rejected("UTF8_INVALID") from error
    return scan_document(source)


def reject(category):
    raise Rejected(category)


def require(condition):
    if not condition:
        reject("SCHEMA_INVALID")


def fixture_shape(value, schema, formal=False):
    if isinstance(schema, dict):
        require(isinstance(value, dict) and value.keys() == schema.keys())
        for key, spec in schema.items():
            fixture_shape(value[key], spec, formal)
    elif isinstance(schema, list):
        require(isinstance(value, list) and len(value) >= (schema[2] if len(schema) > 2 else 0))
        last = None
        for item in value:
            fixture_shape(item, schema[0], formal)
            key = tuple(item[field].encode("utf-8") for field in schema[1])
            require(last is None or last < key)
            last = key
    elif schema.startswith("?") and value is None:
        return
    elif schema.startswith("?"):
        fixture_shape(value, schema[1:], formal)
    elif schema == "null":
        require(value is None)
    elif schema in ("i", "n"):
        require(isinstance(value, Number))
        value.integer(int(schema == "i"))
    elif schema == "precision":
        fixture_shape(value, {"input": "s", "accumulation": "s", "output": "s"}, formal)
    else:
        require(isinstance(value, str))
        if schema == "string":
            return
        require(bool(value if formal else value.strip()))
        if schema == "t":
            require(re.fullmatch(r"[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}\.[0-9]{6}Z", value))
            if formal:
                try:
                    year, month, day = map(int, value[:10].split("-"))
                    date(year or 400, month, day)  # ISO year zero is a proleptic leap year.
                    require(int(value[11:13]) < 24 and int(value[14:16]) < 60 and int(value[17:19]) < 60)
                except ValueError as error:
                    raise Rejected("SCHEMA_INVALID") from error
            return
        require(schema == "s" or schema == "=" + value
                or schema == "h" and re.fullmatch(r"[a-f0-9]{64}", value)
                or schema == "limited191" and len(value) <= 191
                or schema == "ascii64" and len(value) <= 64 and value.isascii()
                or schema.startswith("enum:") and value in schema[5:].split())


def numbers(value):
    if isinstance(value, Number):
        import math

        number = float(value.token)
        if not math.isfinite(number):
            reject("BINARY64_OVERFLOW")
        return number
    if isinstance(value, dict):
        return {key: numbers(child) for key, child in value.items()}
    if isinstance(value, list):
        return [numbers(child) for child in value]
    return value


def verify_relationships(profile, tree, canonicalize):
    if profile == "claim-inventory-jcs-v2":
        sections = {row["section_version_id"]: row for row in tree["section_inventory"]}
        claims = tree["claims"]
        counts = Counter(row["section_version_id"] for row in claims)
        require(len(sections) == tree["section_count"] and len(claims) == tree["claim_count"])
        for name, section in sections.items():
            require(section["start_cp"] <= section["end_cp"] and counts[name] == section["claim_count"])
        for row in claims:
            section = sections.get(row["section_version_id"])
            require(section and section["start_cp"] <= row["start_cp"] < row["end_cp"] <= section["end_cp"])
    elif profile == "amendment-scope-manifest-jcs-v2":
        refs = {"source": set(), "target": set()}
        for row in tree["entries"]:
            disposition = row["disposition"]
            require(row["relation_id"] == tree["relation_id"])
            for side, applies in (("source", disposition != "added"),
                                  ("target", disposition in {"added", "mapped", "carried_forward"})):
                keys = tuple(row[f"{side}_{k}"] for k in ("document_version_id", "section_version_id", "claim_key"))
                presence = keys + (row[f"{side}_claim_text_sha256"],)
                if applies:
                    require(None not in presence and keys not in refs[side])
                    refs[side].add(keys)
                    if side == "target":
                        require(row["evidence_anchor_refs"])
                else:
                    require(all(value is None for value in presence))
            if disposition == "carried_forward":
                require(row["source_claim_text_sha256"] == row["target_claim_text_sha256"])
        require(all(len(found) == tree[f"{side}_claim_count"] for side, found in refs.items()))
    elif profile == "source-mapping-manifest-jcs-v3":
        for collection in ("document_versions", "access_scope_bindings", "policy_bindings"):
            require(all(row["logical_document_id"] == tree["logical_document_id"] for row in tree[collection]))
        relations = {}
        for row in tree["relations"]:
            require(row["relation_type"] == "related" or row["effective_at"] is not None)
            if row["relation_type"] == "partial_amends" and row["validation_status"] == "validated":
                require(row["scope_manifest_hash"] is not None)
                relations[row["relation_id"]] = row["scope_manifest_hash"]
        references = {}
        for row in tree["amendment_scope_refs"]:
            if row["scope_validation_status"] == "validated":
                require(None not in row.values())
                references[row["relation_id"]] = row["scope_manifest_hash"]
        require(relations == references)
    elif profile == "topic-mapping-manifest-jcs-v1":
        rows = tree["source_topic_mappings"]
        require(len({row["document_version_id"] for row in rows}) == len(rows))
    elif profile == "build-source-snapshot-jcs-v3":
        require(tree["topic_key"] == tree["topic_mapping_snapshot"]["topic_key"])
        rows = tree["sources"]
        require(rows and {row["logical_document_id"] for row in rows} ==
                {row["logical_document_id"] for row in tree["source_mapping_snapshots"]})
        require(len({row["mapping_id"] for row in rows}) == len(rows))
        for row in rows:
            require(row["mapping_id"] == row["source_entry_key"])
            projection = {key: value for key, value in row.items() if key != "snapshot_entry_hash"}
            require(hashlib.sha256(canonicalize(projection)).hexdigest() == row["snapshot_entry_hash"])
    elif profile == "model-runtime-identity-jcs-v2":
        repository, revision = tree["model_repository"], tree["model_revision"]
        require("@" not in repository and "@" not in revision and len(repository) + len(revision) < 191)
        backend = tree["backend_normalization"]
        if backend["mode"] == "none":
            require(all(value is None for key, value in backend.items() if key != "mode"))
        else:
            require(all(backend[key] for key in ("algorithm", "implementation", "implementation_version")))
            precision = backend["precision"]
            require(isinstance(precision, dict) and set(precision) == {"input", "accumulation", "output"}
                    and all(isinstance(value, str) and value for value in precision.values()))
    else:
        raise RuntimeError("Unknown formal profile " + profile)


def main():
    sys.path.insert(0, sys.argv[1])
    from org.webpki.json.Canonicalize import canonicalize

    request = json.loads(sys.stdin.buffer.read().decode("utf-8", errors="strict"))
    results = []
    for vector in request["vectors"]:
        result = {"id": vector["id"]}
        try:
            if "fill" in vector:
                fill = vector["fill"]
                raw = (fill["before"] + fill["unit"] * fill["count"] + fill["after"]).encode()
            else:
                raw = bytes.fromhex(vector["inputHex"]) if "inputHex" in vector else vector["input"].encode()
            original = bytearray(raw) if vector.get("action") == "mutate" else raw
            tree = prevalidate(original)
            profile = vector["profile"]
            if vector.get("formal"):
                fixture_shape(tree, request["formalProfiles"][profile], formal=True)
            elif profile == "integer":
                fixture_shape(tree, {"n": "n"})
            elif profile == "pval-t":
                require(isinstance(tree, dict) and list(tree) == ["t"]
                        and (tree["t"] is None or isinstance(tree["t"], (str, list, dict))))
            elif profile in request["fixtureProfiles"]:
                fixture_shape(tree, request["fixtureProfiles"][profile])
            checked = numbers(tree)
            if profile == "nonzero" and checked == 0:
                reject("NUMBER_PROFILE_RANGE")
            if vector.get("formal"):
                verify_relationships(profile, checked, canonicalize)
            if vector.get("action") == "mutate":
                original[-2] = ord("2")
            if vector.get("action") == "override-bytes" and hashlib.sha256(raw).digest() != hashlib.sha256(b'{"n":2}').digest():
                reject("INPUT_SOURCE_MISMATCH")
            if vector.get("action") == "override-profile" and profile != "generic":
                reject("INPUT_SOURCE_MISMATCH")
            encoded = canonicalize(checked)
            result.update(inputSha256=hashlib.sha256(raw).hexdigest(), canonicalHex=encoded.hex(),
                          sha256=hashlib.sha256(encoded).hexdigest())
        except Rejected as error:
            result["reject"] = str(error)
        results.append(result)
    print(json.dumps(results, separators=(",", ":")))


if __name__ == "__main__":
    main()
