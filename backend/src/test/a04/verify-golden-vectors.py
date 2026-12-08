"""Independent offline Python oracle for the shared synthetic WP-05 vectors."""
from dataclasses import dataclass
from hashlib import sha256
import json
import math
from pathlib import Path
import re
import sys


class Rejected(ValueError):
    pass


@dataclass(frozen=True)
class Number:
    text: str


def checked_string(text):
    if len(text) > 1024:
        raise Rejected("STRING_LIMIT")
    for code in map(ord, text):
        if 0xD800 <= code <= 0xDFFF:
            raise Rejected("UNPAIRED_SURROGATE")
        if 0xFDD0 <= code <= 0xFDEF or (code & 0xFFFF) >= 0xFFFE:
            raise Rejected("NONCHARACTER")
    return text


def object_pairs(pairs):
    result = {}
    for key, value in pairs:
        checked_string(key)
        if key in result:
            raise Rejected("DUPLICATE_KEY")
        result[key] = value
    return result


def number(text):
    if len(text) > 128:
        raise Rejected("NUMBER_TOKEN_LIMIT")
    return Number(text)


def invalid_constant(_):
    raise Rejected("JSON_GRAMMAR")


def check_tree(root, depth=0):
    if isinstance(root, (dict, list)):
        if depth >= 32:
            raise Rejected("DEPTH_LIMIT")
        iterable = root.values() if isinstance(root, dict) else root
        for value in iterable:
            check_tree(value, depth + 1)
    elif isinstance(root, str):
        checked_string(root)


def parse(data):
    if len(data) > 4096:
        raise Rejected("MAX_BYTES")
    if data.startswith(b"\xef\xbb\xbf"):
        raise Rejected("BOM")
    try:
        text = data.decode("utf-8", errors="strict")
    except UnicodeDecodeError:
        raise Rejected("UTF8_INVALID") from None
    try:
        root = json.loads(text, object_pairs_hook=object_pairs, parse_int=number,
                          parse_float=number, parse_constant=invalid_constant)
    except json.JSONDecodeError:
        raise Rejected("JSON_GRAMMAR") from None
    except RecursionError:
        raise Rejected("DEPTH_LIMIT") from None
    check_tree(root)
    return root


def safe_integer(value, minimum):
    if not isinstance(value, Number):
        raise Rejected("SCHEMA_INVALID")
    significant, _, exponent = value.text.lower().partition("e")
    integer, _, fraction = significant.lstrip("-").partition(".")
    coefficient = (integer + fraction).lstrip("0")
    if not coefficient:
        if minimum > 0:
            raise Rejected("INTEGER_RANGE")
        return
    trimmed = coefficient.rstrip("0")
    scale = int(exponent or "0") - len(fraction) + len(coefficient) - len(trimmed)
    if scale < 0:
        raise Rejected("INTEGER_NOT_EXACT")
    if len(trimmed) + scale > 16:
        raise Rejected("INTEGER_RANGE")
    signed = int(trimmed) * (10 ** scale) * (-1 if significant.startswith("-") else 1)
    if not minimum <= signed <= 9007199254740991:
        raise Rejected("INTEGER_RANGE")


def check(value, schema):
    if isinstance(schema, list):
        if not isinstance(value, list) or len(value) < (schema[2] if len(schema) > 2 else 0):
            raise Rejected("SCHEMA_INVALID")
        previous = None
        for child in value:
            check(child, schema[0])
            key = tuple(child[k].encode("utf-8") for k in schema[1])
            if previous is not None and key <= previous:
                raise Rejected("SCHEMA_INVALID")
            previous = key
    elif isinstance(schema, dict):
        if not isinstance(value, dict) or set(value) != set(schema):
            raise Rejected("SCHEMA_INVALID")
        for key, constraint in schema.items():
            check(value[key], constraint)
    else:
        if schema.startswith("?"):
            if value is None:
                return
            schema = schema[1:]
        if schema == "null" and value is None:
            return
        if schema in ("i", "n"):
            safe_integer(value, schema == "i")
            return
        if isinstance(value, str) and value.strip() and (
                schema == "s" or (schema.startswith("=") and value == schema[1:])
                or (schema == "h" and re.fullmatch("[0-9a-f]{64}", value))
                or (schema == "t" and re.fullmatch(
                    r"[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}\.[0-9]{6}Z", value))):
            return
        raise Rejected("SCHEMA_INVALID")


def numeric(value):
    double = float(value.text)
    if not math.isfinite(double):
        raise Rejected("BINARY64_OVERFLOW")
    if double == 0:
        return "0"
    sign = "-" if double < 0 else ""
    significand, _, exponent = repr(abs(double)).partition("e")
    whole, _, fraction = significand.partition(".")
    digits = whole + fraction
    leading_zeros = len(digits) - len(digits.lstrip("0"))
    position = len(whole) + int(exponent or "0") - leading_zeros
    digits = digits[leading_zeros:].rstrip("0")
    if 0 < position <= 21:
        if len(digits) <= position:
            return sign + digits + "0" * (position - len(digits))
        return sign + digits[:position] + "." + digits[position:]
    if -5 <= position <= 0:
        return sign + "0." + "0" * -position + digits
    tail = "." + digits[1:] if len(digits) > 1 else ""
    return f"{sign}{digits[0]}{tail}e{position - 1:+d}"


def canonical(value):
    if isinstance(value, Number):
        return numeric(value)
    if isinstance(value, list):
        return "[" + ",".join(map(canonical, value)) + "]"
    if isinstance(value, dict):
        keys = sorted(value, key=lambda key: key.encode("utf-16-be"))
        return "{" + ",".join(canonical(key) + ":" + canonical(value[key]) for key in keys) + "}"
    return json.dumps(value, ensure_ascii=False, separators=(",", ":"))


def run():
    path = Path(__file__).resolve().parent / "../resources/a04/jcs-golden-vectors.json"
    fixture = json.loads(path.read_text(encoding="utf-8"))
    values, hashes = {}, {}
    positive = negative = links = 0
    for vector in fixture["vectors"]:
        name, profile = vector["id"], vector["profile"]
        assert name not in values, name
        output = None
        try:
            root = parse(bytes.fromhex(vector["inputHex"]))
            if profile == "integer":
                check(root, {"n": "n"})
            elif profile != "generic":
                check(root, fixture["fixtureProfiles"][profile])
            output = canonical(root).encode("utf-8")
            assert vector["accept"], name
            assert output.decode("utf-8") == vector["canonical"], name
            assert output.hex() == vector["canonicalHex"], name
            digest = sha256(output).hexdigest()
            assert digest == vector["sha256"], name
            values[name], hashes[name] = root, digest
            print(f"PASS {name} ACCEPT")
            positive += 1
        except Rejected as failure:
            assert not vector["accept"] and output is None, name
            assert str(failure) == vector["reject"], (name, str(failure), vector["reject"])
            values[name] = None
            print(f"PASS {name} REJECT {failure}")
            negative += 1
    for vector in fixture["vectors"]:
        for link in vector.get("links", []):
            value = values[vector["id"]]
            for part in link["path"]:
                value = value[part]
            assert value == hashes[link["vector"]], vector["id"]
            links += 1
        if vector["accept"] and vector["profile"] == "build-source-snapshot-jcs-v3":
            for item in values[vector["id"]]["sources"]:
                entry = dict(item)
                expected = entry.pop("snapshot_entry_hash")
                assert sha256(canonical(entry).encode("utf-8")).hexdigest() == expected
    print(f"Python {sys.version.split()[0]}: {positive} accept, {negative} reject with no output, "
          f"{links} dependency links, 0 failed, 0 skipped.")


if __name__ == "__main__":
    run()
