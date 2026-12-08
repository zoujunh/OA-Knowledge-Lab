import assert from 'node:assert/strict';
import { createHash } from 'node:crypto';
import { readFileSync } from 'node:fs';

// A positive-vector oracle only. JSON.parse is deliberately not used for WP-05 negative tests.
function canonical(value) {
    if (value === null || typeof value !== 'object') return JSON.stringify(value);
    if (Array.isArray(value)) return '[' + value.map(canonical).join(',') + ']';
    return '{' + Object.keys(value).sort()
        .map(key => JSON.stringify(key) + ':' + canonical(value[key])).join(',') + '}';
}

const fixture = new URL('../resources/a04/jcs-golden-vectors.json', import.meta.url);
const { vectors } = JSON.parse(readFileSync(fixture, 'utf8'));
const ids = new Set();
let positive = 0;
for (const vector of vectors) {
    assert(!ids.has(vector.id), vector.id);
    ids.add(vector.id);
    assert.match(vector.inputHex, /^(?:[0-9a-f]{2})+$/, vector.id);
    if (!vector.accept) {
        assert(vector.reject && !vector.sha256 && !vector.canonicalHex, vector.id);
        continue;
    }

    const input = new TextDecoder('utf-8', { fatal: true }).decode(Buffer.from(vector.inputHex, 'hex'));
    const output = canonical(JSON.parse(input));
    assert.equal(output, vector.canonical, vector.id);
    const bytes = Buffer.from(output, 'utf8');
    assert.equal(bytes.toString('hex'), vector.canonicalHex, vector.id);
    assert.equal(createHash('sha256').update(bytes).digest('hex'), vector.sha256, vector.id);
    positive++;
}
assert(positive > 0 && positive < vectors.length);
console.log(`PASS: ${vectors.length} vectors; ${positive} positive expected bytes/SHA-256 reproduced; ${vectors.length - positive} negative outcomes registered only.`);
