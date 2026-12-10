// Reference-only validator over the unchanged historical fixture profiles.
import { createHash } from 'node:crypto';
import { readFileSync, writeFileSync } from 'node:fs';
import { spawnSync } from 'node:child_process';
import { fileURLToPath, pathToFileURL } from 'node:url';

class Rejected extends Error {}
class NumberToken {
  constructor(lexical) { this.lexical = lexical; }
}

function require(condition, category = 'SCHEMA_INVALID') {
  if (!condition) throw new Rejected(category);
}

function checkText(value) {
  let count = 0;
  for (const _ of value) count++;
  require(count <= 1_048_576, 'STRING_LIMIT');
  for (const character of value) {
    const scalar = character.codePointAt(0);
    require(scalar < 0xd800 || scalar > 0xdfff, 'UNPAIRED_SURROGATE');
    require((scalar < 0xfdd0 || scalar > 0xfdef) && (scalar & 0xffff) < 0xfffe, 'NONCHARACTER');
  }
  return value;
}

function scan(raw) {
  require(raw.length <= 8_388_608, 'MAX_BYTES');
  require(!raw.subarray(0, 3).equals(Buffer.from('efbbbf', 'hex')), 'BOM');
  let source;
  try {
    source = new TextDecoder('utf-8', { fatal: true }).decode(raw);
  } catch {
    throw new Rejected('UTF8_INVALID');
  }
  const tokenizer = /[ \t\n\r]*("(?:[^"\\\u0000-\u001f]|\\(?:["\\/bfnrt]|u[0-9a-fA-F]{4}))*"|-?(?:0|[1-9][0-9]*)(?:\.[0-9]+)?(?:[eE][+-]?[0-9]+)?|true|false|null|[{}\[\]:,])/y;
  let position = 0;
  function take() {
    tokenizer.lastIndex = position;
    const token = tokenizer.exec(source);
    require(token, 'JSON_GRAMMAR');
    position = tokenizer.lastIndex;
    return token[1];
  }
  function parse(token, depth) {
    if (token === '{' || token === '[') {
      require(depth < 64, 'DEPTH_LIMIT');
      const array = token === '[';
      const result = array ? [] : Object.create(null);
      const end = array ? ']' : '}';
      token = take();
      if (token === end) return Object.freeze(result);
      for (;;) {
        if (array) {
          result.push(parse(token, depth + 1));
        } else {
          require(token.startsWith('"'), 'JSON_GRAMMAR');
          const key = checkText(JSON.parse(token));
          require(take() === ':', 'JSON_GRAMMAR');
          require(!Object.hasOwn(result, key), 'DUPLICATE_KEY');
          result[key] = parse(take(), depth + 1);
        }
        token = take();
        if (token === end) return Object.freeze(result);
        require(token === ',', 'JSON_GRAMMAR');
        token = take();
      }
    }
    if (token === 'true') return true;
    if (token === 'false') return false;
    if (token === 'null') return null;
    if (token.startsWith('"')) return checkText(JSON.parse(token));
    require(/^-?[0-9]/.test(token), 'JSON_GRAMMAR');
    require(token.length <= 128, 'NUMBER_TOKEN_LIMIT');
    return Object.freeze(new NumberToken(token));
  }
  const tree = parse(take(), 0);
  require(/^[ \t\n\r]*$/.test(source.slice(position)), 'JSON_GRAMMAR');
  return tree;
}

function exactInteger(value, minimum) {
  const [, sign, whole, fraction = '', exponent = '0'] =
    /^(-?)([0-9]+)(?:\.([0-9]+))?(?:[eE]([+-]?[0-9]+))?$/.exec(value.lexical);
  const coefficient = (whole + fraction).replace(/^0+/, '');
  if (!coefficient) {
    require(minimum === 0, 'INTEGER_RANGE');
    return;
  }
  const significant = coefficient.replace(/0+$/, '');
  const scale = BigInt(exponent) - BigInt(fraction.length) + BigInt(coefficient.length - significant.length);
  require(scale >= 0n, 'INTEGER_NOT_EXACT');
  require(BigInt(significant.length) + scale <= 16n, 'INTEGER_RANGE');
  const exact = BigInt(sign + significant + '0'.repeat(Number(scale)));
  require(exact >= BigInt(minimum) && exact <= 9_007_199_254_740_991n, 'INTEGER_RANGE');
}

function fixtureShape(value, schema) {
  if (Array.isArray(schema)) {
    require(Array.isArray(value) && value.length >= (schema[2] ?? 0));
    let previous;
    for (const item of value) {
      fixtureShape(item, schema[0]);
      const order = schema[1].map(key => Buffer.from(item[key]));
      if (previous) {
        let relation = 0;
        for (let i = 0; i < order.length && relation === 0; i++) relation = previous[i].compare(order[i]);
        require(relation < 0);
      }
      previous = order;
    }
  } else if (typeof schema === 'object') {
    const keys = Object.keys(schema);
    require(value !== null && typeof value === 'object' && !Array.isArray(value)
      && Object.keys(value).length === keys.length && keys.every(key => Object.hasOwn(value, key)));
    for (const key of keys) fixtureShape(value[key], schema[key]);
  } else if (schema.startsWith('?')) {
    if (value !== null) fixtureShape(value, schema.slice(1));
  } else if (schema === 'null') {
    require(value === null);
  } else if (schema === 'i' || schema === 'n') {
    require(value instanceof NumberToken);
    exactInteger(value, schema === 'i' ? 1 : 0);
  } else {
    require(typeof value === 'string' && value.trim().length > 0);
    require(schema === 's' || schema === '=' + value || schema === 'h' && /^[a-f0-9]{64}$/.test(value)
      || schema === 't' && /^[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}\.[0-9]{6}Z$/.test(value));
  }
}

function numbers(tree) {
  if (tree instanceof NumberToken) {
    const value = Number(tree.lexical);
    require(Number.isFinite(value), 'BINARY64_OVERFLOW');
    return value;
  }
  if (Array.isArray(tree)) return Object.freeze(tree.map(numbers));
  if (tree && typeof tree === 'object') {
    const result = Object.create(null);
    for (const [key, value] of Object.entries(tree)) result[key] = numbers(value);
    return Object.freeze(result);
  }
  return tree;
}

const [nodeModule, python, pythonSource, output] = process.argv.slice(2);
if (!output) throw new Error('Expected canonicalize module, Python executable, Python src, and report path');
if (process.versions.node !== '24.24.0') throw new Error('Use the L-031 Node.js 24.24.0 runtime');
const { default: canonicalize } = await import(pathToFileURL(nodeModule).href);
const resource = new URL('../backend/src/test/resources/a04/', import.meta.url);
const fixture = JSON.parse(readFileSync(new URL('jcs-golden-vectors.json', resource), 'utf8'));
fixture.vectors.push(...JSON.parse(readFileSync(new URL('l033-manifest-vectors.json', resource), 'utf8')));
const modelA = readFileSync(new URL('model-runtime-a.json', resource));
const modelB = JSON.parse(modelA);
modelB.backend_normalization = JSON.parse(readFileSync(new URL('model-runtime-b-normalization.json', resource)));
fixture.vectors.push(
  { id: 'WP05-MODEL-A', profile: 'reference-bytes', inputHex: modelA.toString('hex'), accept: true,
    sha256: 'ffb18d606933681af310087514b30161f569084de2236cbe909876a801132cba' },
  { id: 'WP05-MODEL-B', profile: 'reference-bytes', inputHex: Buffer.from(JSON.stringify(modelB)).toString('hex'), accept: true,
    sha256: 'ed68c3e6014c5654bd5cf21f180b12884affdf4fae7903acb575a3d3d1e12109' },
);
const run = spawnSync(python, ['-I', '-B', fileURLToPath(new URL('l033-jcs-verify.py', import.meta.url)), pythonSource], {
  input: JSON.stringify(fixture), encoding: 'utf8', maxBuffer: 8 * 1024 * 1024,
});
if (run.error || run.status !== 0) throw new Error(run.error?.message ?? run.stderr);
const pythonResults = JSON.parse(run.stdout);
const digest = bytes => createHash('sha256').update(bytes).digest('hex');
const reports = fixture.vectors.map((vector, index) => {
  const node = { id: vector.id };
  try {
    const raw = Buffer.from(vector.inputHex, 'hex');
    const tree = scan(raw);
    const schema = vector.profile === 'integer' ? { n: 'n' } : fixture.fixtureProfiles[vector.profile];
    if (schema) fixtureShape(tree, schema);
    const bytes = Buffer.from(canonicalize(numbers(tree)));
    Object.assign(node, { inputSha256: digest(raw), canonicalHex: bytes.toString('hex'), sha256: digest(bytes) });
  } catch (error) {
    if (!(error instanceof Rejected)) throw error;
    node.reject = error.message;
  }
  const pythonResult = pythonResults[index];
  const matches = JSON.stringify(node) === JSON.stringify(pythonResult)
    && (vector.accept
      ? node.sha256 === vector.sha256 && (!vector.canonicalHex || node.canonicalHex === vector.canonicalHex)
      : node.reject === vector.reject);
  return { id: vector.id, expected: vector.accept ? vector.sha256 : vector.reject, node, python: pythonResult, matches };
});
writeFileSync(output, reports.map(report => JSON.stringify(report)).join('\n') + '\n', { flag: 'wx' });
const discrepancies = reports.filter(report => !report.matches);
if (discrepancies.length) {
  for (const report of discrepancies) console.error(
    report.id, report.expected, report.node.reject ?? report.node.sha256, report.python.reject ?? report.python.sha256,
  );
  process.exitCode = 1;
} else {
  console.log('Node and Python agreed with the expected outcomes for ' + reports.length + ' fixtures');
}
