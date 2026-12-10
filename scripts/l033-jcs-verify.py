"""Independent Python pre-validation and JCS reference driver for the L-033 fixtures."""

import hashlib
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


def object_pairs(members):
    result = {}
    for key, value in members:
        key = text(key)
        if key in result:
            raise Rejected("DUPLICATE_KEY")
        result[key] = value
    return result


def walk(value):
    if isinstance(value, str):
        text(value)
    elif isinstance(value, list):
        for child in value:
            walk(child)
    elif isinstance(value, dict):
        for child in value.values():
            walk(child)


def depth_check(source):
    depth = 0
    for match in re.finditer(r'"(?:[^"\\]|\\.)*"|[][{}]', source, re.DOTALL):
        token = match.group()
        if token in ("[", "{"):
            depth += 1
            if depth > MAX_DEPTH:
                raise Rejected("DEPTH_LIMIT")
        elif token in ("]", "}"):
            depth -= 1


def prevalidate(raw):
    if len(raw) > MAX_BYTES:
        raise Rejected("MAX_BYTES")
    if raw.startswith(b"\xef\xbb\xbf"):
        raise Rejected("BOM")
    try:
        source = raw.decode("utf-8", errors="strict")
    except UnicodeDecodeError as error:
        raise Rejected("UTF8_INVALID") from error
    depth_check(source)
    try:
        value = json.loads(source, object_pairs_hook=object_pairs, parse_int=Number, parse_float=Number,
                           parse_constant=lambda _: reject("JSON_GRAMMAR"))
    except json.JSONDecodeError as error:
        raise Rejected("JSON_GRAMMAR") from error
    walk(value)
    return value


def reject(category):
    raise Rejected(category)


def require(condition):
    if not condition:
        reject("SCHEMA_INVALID")


def fixture_shape(value, schema):
    if isinstance(schema, dict):
        require(isinstance(value, dict) and value.keys() == schema.keys())
        for key, spec in schema.items():
            fixture_shape(value[key], spec)
    elif isinstance(schema, list):
        require(isinstance(value, list) and len(value) >= (schema[2] if len(schema) > 2 else 0))
        last = None
        for item in value:
            fixture_shape(item, schema[0])
            key = tuple(item[field].encode("utf-8") for field in schema[1])
            require(last is None or last < key)
            last = key
    elif schema.startswith("?") and value is None:
        return
    elif schema.startswith("?"):
        fixture_shape(value, schema[1:])
    elif schema == "null":
        require(value is None)
    elif schema in ("i", "n"):
        require(isinstance(value, Number))
        value.integer(int(schema == "i"))
    else:
        require(isinstance(value, str) and bool(value.strip()))
        require(schema == "s" or schema == "=" + value
                or schema == "h" and re.fullmatch(r"[a-f0-9]{64}", value)
                or schema == "t" and re.fullmatch(r"\d{4}-\d\d-\d\dT\d\d:\d\d:\d\d\.\d{6}Z", value))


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


def main():
    sys.path.insert(0, sys.argv[1])
    from org.webpki.json.Canonicalize import canonicalize

    request = json.loads(sys.stdin.buffer.read().decode("utf-8", errors="strict"))
    results = []
    for vector in request["vectors"]:
        result = {"id": vector["id"]}
        try:
            raw = bytes.fromhex(vector["inputHex"])
            tree = prevalidate(raw)
            profile = vector["profile"]
            if profile == "integer":
                fixture_shape(tree, {"n": "n"})
            elif profile in request["fixtureProfiles"]:
                fixture_shape(tree, request["fixtureProfiles"][profile])
            encoded = canonicalize(numbers(tree))
            result.update(inputSha256=hashlib.sha256(raw).hexdigest(), canonicalHex=encoded.hex(),
                          sha256=hashlib.sha256(encoded).hexdigest())
        except Rejected as error:
            result["reject"] = str(error)
        results.append(result)
    print(json.dumps(results, separators=(",", ":")))


if __name__ == "__main__":
    main()
