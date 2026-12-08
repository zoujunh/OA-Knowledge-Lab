import assert from 'node:assert/strict';
import { createHash } from 'node:crypto';
import { readFileSync } from 'node:fs';

const MAX_SAFE = 9007199254740991n;
const limits = { bytes: 4096, depth: 32, number: 128, string: 1024 };
class Rejected extends Error {}
const reject = category => { throw new Rejected(category); };
class Numeric {
    constructor(text) { this.text = text; }
}

function checkedString(s) {
    if ([...s].length > limits.string) reject('STRING_LIMIT');
    for (const scalar of s) {
        const cp = scalar.codePointAt(0);
        if (cp >= 0xd800 && cp <= 0xdfff) reject('UNPAIRED_SURROGATE');
        if ((cp >= 0xfdd0 && cp <= 0xfdef) || (cp & 0xffff) >= 0xfffe) reject('NONCHARACTER');
    }
    return s;
}

function parse(bytes) {
    if (bytes.length > limits.bytes) reject('MAX_BYTES');
    if (bytes.subarray(0, 3).equals(Buffer.from('efbbbf', 'hex'))) reject('BOM');
    let text;
    try { text = new TextDecoder('utf-8', { fatal: true }).decode(bytes); }
    catch { reject('UTF8_INVALID'); }
    let pos = 0;
    const stringToken = /"(?:[^"\\\x00-\x1f]|\\(?:["\\/bfnrt]|u[0-9a-fA-F]{4}))*"/y;
    const numberToken = /-?(?:0|[1-9][0-9]*)(?:\.[0-9]+)?(?:[eE][+-]?[0-9]+)?/y;
    const whitespace = /[ \n\r\t]*/y;
    function token(pattern) {
        pattern.lastIndex = pos;
        const match = pattern.exec(text);
        if (!match) reject('JSON_GRAMMAR');
        pos = pattern.lastIndex;
        return match[0];
    }
    function spaces() { token(whitespace); }
    function take(c) {
        if (text[pos] !== c) return false;
        pos++;
        return true;
    }
    // Only the individual string token is given to JSON.parse. Object pairs and number lexemes stay intact.
    const readString = () => checkedString(JSON.parse(token(stringToken)));
    function value(depth) {
        spaces();
        const first = text[pos];
        if (first === '"') return readString();
        if (first === '{' || first === '[') {
            if (depth >= limits.depth) reject('DEPTH_LIMIT');
            const object = first === '{';
            const end = object ? '}' : ']';
            const output = object ? Object.create(null) : [];
            pos++;
            spaces();
            if (take(end)) return output;
            do {
                spaces();
                if (object) {
                    const key = readString();
                    if (Object.hasOwn(output, key)) reject('DUPLICATE_KEY');
                    spaces();
                    if (!take(':')) reject('JSON_GRAMMAR');
                    output[key] = value(depth + 1);
                } else {
                    output.push(value(depth + 1));
                }
                spaces();
                if (take(end)) return output;
            } while (take(','));
            reject('JSON_GRAMMAR');
        }
        for (const [literal, value] of [['null', null], ['true', true], ['false', false]]) {
            if (text.startsWith(literal, pos)) {
                pos += literal.length;
                return value;
            }
        }
        const lex = token(numberToken);
        if (lex.length > limits.number) reject('NUMBER_TOKEN_LIMIT');
        return new Numeric(lex);
    }
    const result = value(0);
    spaces();
    if (pos !== text.length) reject('JSON_GRAMMAR');
    return result;
}

function safeInteger(value, min) {
    if (!(value instanceof Numeric)) reject('SCHEMA_INVALID');
    const [whole, exponent = '0'] = value.text.split(/[eE]/);
    const coefficient = whole.replace(/[-.]/g, '');
    const integer = BigInt(coefficient);
    if (integer === 0n) {
        if (min > 0n) reject('INTEGER_RANGE');
        return;
    }
    const fraction = whole.includes('.') ? whole.length - whole.indexOf('.') - 1 : 0;
    const significant = coefficient.replace(/^0+|0+$/g, '');
    const trailing = coefficient.length - coefficient.replace(/0+$/g, '').length;
    const scale = BigInt(exponent) - BigInt(fraction) + BigInt(trailing);
    if (scale < 0n) reject('INTEGER_NOT_EXACT');
    if (BigInt(significant.length) + scale > 16n) reject('INTEGER_RANGE');
    const n = BigInt(significant) * 10n ** scale * (whole.startsWith('-') ? -1n : 1n);
    if (n < min || n > MAX_SAFE) reject('INTEGER_RANGE');
}

function check(value, schema) {
    if (Array.isArray(schema)) {
        if (!Array.isArray(value) || value.length < (schema[2] ?? 0)) reject('SCHEMA_INVALID');
        let previous;
        for (const member of value) {
            check(member, schema[0]);
            const key = schema[1].map(k => Buffer.from(member[k], 'utf8'));
            if (previous) {
                const delta = previous.map((x, i) => Buffer.compare(x, key[i])).find(x => x !== 0) ?? 0;
                if (delta >= 0) reject('SCHEMA_INVALID');
            }
            previous = key;
        }
    } else if (typeof schema === 'object') {
        if (value === null || typeof value !== 'object' || Array.isArray(value) || value instanceof Numeric
                || Object.keys(value).length !== Object.keys(schema).length) reject('SCHEMA_INVALID');
        for (const key of Object.keys(schema)) {
            if (!Object.hasOwn(value, key)) reject('SCHEMA_INVALID');
            check(value[key], schema[key]);
        }
    } else {
        if (schema.startsWith('?')) {
            if (value === null) return;
            schema = schema.slice(1);
        }
        if (schema === 'null' && value === null) return;
        if (schema === 'i' || schema === 'n') return safeInteger(value, schema === 'i' ? 1n : 0n);
        if (typeof value === 'string' && value.trim() &&
                (schema === 's' || (schema.startsWith('=') && value === schema.slice(1))
                || (schema === 'h' && /^[0-9a-f]{64}$/.test(value))
                || (schema === 't' && /^\d{4}-\d\d-\d\dT\d\d:\d\d:\d\d\.\d{6}Z$/.test(value)))) return;
        reject('SCHEMA_INVALID');
    }
}

function canonical(value) {
    if (value instanceof Numeric) {
        const double = Number(value.text);
        if (!Number.isFinite(double)) reject('BINARY64_OVERFLOW');
        return JSON.stringify(double);
    }
    if (value === null || typeof value !== 'object') return JSON.stringify(value);
    if (Array.isArray(value)) return '[' + value.map(canonical).join(',') + ']';
    return '{' + Object.keys(value).sort()
        .map(key => JSON.stringify(key) + ':' + canonical(value[key])).join(',') + '}';
}

const fixture = new URL('../resources/a04/jcs-golden-vectors.json', import.meta.url);
const { fixtureProfiles, vectors } = JSON.parse(readFileSync(fixture, 'utf8'));
const hashes = new Map();
const results = new Map();
const digest = bytes => createHash('sha256').update(bytes).digest('hex');
let positive = 0, negative = 0, links = 0;
for (const vector of vectors) {
    assert(!results.has(vector.id), vector.id);
    assert.match(vector.inputHex, /^(?:[0-9a-f]{2})+$/, vector.id);
    let output;
    try {
        const root = parse(Buffer.from(vector.inputHex, 'hex'));
        if (vector.profile === 'integer') check(root, { n: 'n' });
        else if (vector.profile !== 'generic') check(root, fixtureProfiles[vector.profile]);
        output = Buffer.from(canonical(root), 'utf8');
        assert(vector.accept, vector.id + ' accepted unexpectedly');
        assert.equal(output.toString('utf8'), vector.canonical, vector.id);
        assert.equal(output.toString('hex'), vector.canonicalHex, vector.id);
        assert.equal(digest(output), vector.sha256, vector.id);
        hashes.set(vector.id, digest(output));
        results.set(vector.id, root);
        console.log('PASS ' + vector.id + ' ACCEPT');
        positive++;
    } catch (error) {
        if (!(error instanceof Rejected)) throw error;
        assert(!vector.accept && output === undefined, vector.id);
        assert.equal(error.message, vector.reject, vector.id);
        results.set(vector.id, null);
        console.log('PASS ' + vector.id + ' REJECT ' + error.message);
        negative++;
    }
}
for (const vector of vectors) {
    for (const link of vector.links ?? []) {
        const value = link.path.reduce((current, part) => current[part], results.get(vector.id));
        assert.equal(value, hashes.get(link.vector), vector.id + ' dependency ' + link.vector);
        links++;
    }
    if (vector.accept && vector.profile === 'build-source-snapshot-jcs-v3') {
        for (const { snapshot_entry_hash, ...entry } of results.get(vector.id).sources) {
            assert.equal(digest(canonical(entry)), snapshot_entry_hash, vector.id);
        }
    }
}
console.log('Node ' + process.version + ': ' + positive + ' accept, ' + negative
    + ' reject with no output, ' + links + ' dependency links, 0 failed, 0 skipped.');
