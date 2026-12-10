"""Independent Python checks for the frozen L-035 PolicyDefinition and ACL vectors."""

import hashlib
import importlib
import json
from pathlib import Path
import re
import sys

scanner = importlib.import_module("l033-jcs-verify")
POLICY = "policy-definition-jcs-v1"
ACL = "acl-snapshot-jcs-v1"
EVIDENCE = Path(__file__).resolve().parent.parent / "experiments/evidence/p02a-a031-l035-contract-freeze"


def load(name):
    return json.loads((EVIDENCE / name).read_text(encoding="utf-8"))


def require(test, error="SCHEMA_INVALID"):
    if not test:
        raise scanner.Rejected(error)


def text(value):
    require(isinstance(value, str) and 1 <= len(value) <= 128)


def version(value):
    require(isinstance(value, scanner.Number))
    value.integer(1)


def members(row, prefix, list_first):
    mode = row[prefix + "_mode"]
    values = row[prefix + "_allow_set"]
    if not list_first:
        require(mode in ("ALLOW_SET", "UNRESTRICTED"))
    require(isinstance(values, list))
    previous = b""
    for value in values:
        text(value)
        current = value.encode()
        require(previous < current)
        previous = current
    if list_first:
        require(mode in ("ALLOW_SET", "UNRESTRICTED"))
    require(mode != "UNRESTRICTED" or not values)


def policy(row, allowed):
    require(isinstance(row, dict) and set(row) == {"schema_version", "policy_domain_key", "policy_version", "operations"})
    require(row["schema_version"] == POLICY)
    text(row["policy_domain_key"])
    version(row["policy_version"])
    require(isinstance(row["operations"], list))
    previous = b""
    for item in row["operations"]:
        require(isinstance(item, dict) and set(item) == {
            "capability", "role_mode", "role_allow_set", "department_mode", "department_allow_set"
        })
        capability = item["capability"]
        require(isinstance(capability, str) and capability in allowed)
        current = capability.encode()
        require(previous < current)
        members(item, "role", False)
        members(item, "department", False)
        previous = current


def acl(row):
    require(isinstance(row, dict) and set(row) == {
        "access_scope_id", "acl_version", "acl_version_id", "body_visibility", "department_allow_set",
        "department_mode", "logical_document_id", "metadata_visibility", "policy_domain_key", "policy_hash",
        "policy_version", "role_allow_set", "role_mode", "schema_version"
    })
    text(row["access_scope_id"])
    version(row["acl_version"])
    text(row["acl_version_id"])
    require(row["body_visibility"] in ("ALLOW", "DENY"))
    members(row, "department", True)
    text(row["logical_document_id"])
    require(row["metadata_visibility"] in ("ALLOW", "DENY"))
    text(row["policy_domain_key"])
    require(isinstance(row["policy_hash"], str) and re.fullmatch(r"[0-9a-f]{64}", row["policy_hash"]))
    version(row["policy_version"])
    members(row, "role", True)
    require(row["schema_version"] == ACL)


def main():
    sys.path.insert(0, sys.argv[1])
    from org.webpki.json.Canonicalize import canonicalize

    vectors = load("a031-l035-golden-vectors.json")
    profiles = load("a031-l035-capability-whitelists.json")["profiles"]
    mismatch = False
    for vector in vectors["positive_vectors"] + vectors["negative_vectors"]:
        record = {"id": vector["vector_id"]}
        raw = (vector.get("canonical_json") or vector["raw_input_json"]).encode()
        digest = hashlib.sha256(raw).hexdigest()
        require(digest == (vector.get("expected_sha256") or vector["raw_input_sha256"]), "FROZEN_DIGEST_MISMATCH")
        try:
            tree = scanner.prevalidate(raw)
            if vector["schema_version"] == POLICY:
                allowed = {item for value in profiles[vector["whitelist_profile"]].values()
                           if isinstance(value, list) for item in value}
                policy(tree, allowed)
            else:
                acl(tree)
            encoded = canonicalize(scanner.numbers(tree))
            require(encoded == raw, "NON_CANONICAL_JCS")
            record.update(sha256=hashlib.sha256(encoded).hexdigest(), canonicalHex=encoded.hex())
        except scanner.Rejected as error:
            record["reject"] = str(error)
        failure = vector.get("wp05_prevalidator_category") or vector.get("outer_authority_code")
        if failure:
            mismatch |= record.get("reject") != failure
        else:
            mismatch |= (record.get("sha256") != vector["expected_sha256"]
                         or record.get("canonicalHex") != vector["canonical_utf8_hex"])
        print(json.dumps(record, separators=(",", ":")))
    return int(mismatch)


if __name__ == "__main__":
    sys.exit(main())
