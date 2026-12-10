// Reference-only validator over the unchanged historical fixture profiles.
import { createHash } from 'node:crypto';
import { readFileSync, writeFileSync } from 'node:fs';
import { spawnSync } from 'node:child_process';
import { fileURLToPath, pathToFileURL } from 'node:url';
import { verifyRelationships } from './l033-formal-profiles.mjs';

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
  raw = Buffer.from(raw);
  require(!raw.subarray(0, 3).equals(Buffer.from('efbbbf', 'hex')), 'BOM');
  let source;
  try {
    source = new TextDecoder('utf-8', { fatal: true }).decode(raw);
  } catch {
    throw new Rejected('UTF8_INVALID');
  }
  const tokenizer = /-?(?:0|[1-9][0-9]*)(?:\.[0-9]+)?(?:[eE][+-]?[0-9]+)?|true|false|null|[{}\[\]:,]/y;
  const space = /[ \t\n\r]*/y;
  const escape = /["\\/bfnrt]|u[0-9a-fA-F]{4}/y;
  let position = 0;
  function take() {
    space.lastIndex = position;
    space.exec(source);
    position = space.lastIndex;
    if (source[position] === '"') {
      const start = position++;
      while (position < source.length) {
        const character = source[position++];
        if (character === '"') return source.slice(start, position);
        require(character.charCodeAt(0) >= 32, 'JSON_GRAMMAR');
        if (character === '\\') {
          escape.lastIndex = position;
          require(escape.exec(source), 'JSON_GRAMMAR');
          position = escape.lastIndex;
        }
      }
      throw new Rejected('JSON_GRAMMAR');
    }
    tokenizer.lastIndex = position;
    const token = tokenizer.exec(source);
    require(token, 'JSON_GRAMMAR');
    position = tokenizer.lastIndex;
    if (/^-?[0-9]/.test(token[0])) {
      require(!/[0-9.eE]/.test(source.charAt(position)), 'JSON_GRAMMAR');
    }
    return token[0];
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
          require(!Object.hasOwn(result, key), 'DUPLICATE_KEY');
          require(take() === ':', 'JSON_GRAMMAR');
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

function fixtureShape(value, schema, formal = false) {
  if (Array.isArray(schema)) {
    require(Array.isArray(value) && value.length >= (schema[2] ?? 0));
    let previous;
    for (const item of value) {
      fixtureShape(item, schema[0], formal);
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
    for (const key of keys) fixtureShape(value[key], schema[key], formal);
  } else if (schema.startsWith('?')) {
    if (value !== null) fixtureShape(value, schema.slice(1), formal);
  } else if (schema === 'null') {
    require(value === null);
  } else if (schema === 'i' || schema === 'n') {
    require(value instanceof NumberToken);
    exactInteger(value, schema === 'i' ? 1 : 0);
  } else if (schema === 'precision') {
    fixtureShape(value, { input: 's', accumulation: 's', output: 's' }, formal);
  } else {
    require(typeof value === 'string');
    if (schema === 'string') return;
    require((formal ? value : value.trim()).length > 0);
    if (schema === 't') {
      const timestamp = /^([0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2})\.[0-9]{6}Z$/.exec(value);
      require(timestamp && (!formal || new Date(timestamp[1] + 'Z').toJSON()?.slice(0, 19) === timestamp[1]));
      return;
    }
    require(schema === 's' || schema === '=' + value || schema === 'h' && /^[a-f0-9]{64}$/.test(value)
      || schema === 'limited191' && [...value].length <= 191
      || schema === 'ascii64' && /^[\x00-\x7f]{1,64}$/.test(value)
      || schema.startsWith('enum:') && schema.slice(5).split(' ').includes(value));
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

const [nodeModule, python, pythonSource, output, formalOutput] = process.argv.slice(2);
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
const digest = bytes => createHash('sha256').update(bytes).digest('hex');
if (formalOutput) {
  const formalProfiles = JSON.parse(readFileSync(new URL('l033-formal-profile-shapes.json', import.meta.url), 'utf8'));
  fixture.formalProfiles = formalProfiles;
  const modelProfile = 'model-runtime-identity-jcs-v2';
  const formal = fixture.vectors.filter(v => v.accept && (formalProfiles[v.profile] || v.id.startsWith('WP05-MODEL')))
    .map(v => ({ ...v, id: 'FORMAL-' + v.id, profile: v.id.startsWith('WP05-MODEL') ? modelProfile : v.profile, formal: true }));
  const historicalSource = formal.find(v => v.id === 'FORMAL-MAN-SOURCE');
  delete historicalSource.canonicalHex;
  delete historicalSource.canonical;
  delete historicalSource.sha256;
  historicalSource.reject = 'SCHEMA_INVALID';
  const sample = id => formal.find(v => v.id === 'FORMAL-' + id);
  const sampleBody = id => JSON.parse(Buffer.from(sample(id).inputHex, 'hex'));
  function linked(id, body) {
    const bytes = Buffer.from(canonicalize(body));
    const sha256 = digest(bytes);
    formal.push({ id: 'FORMAL-' + id, profile: body.schema_version, formal: true,
      input: JSON.stringify(body), canonicalHex: bytes.toString('hex'), sha256 });
    return sha256;
  }
  const invA = sampleBody('MAN-INV-A');
  const invB = sampleBody('MAN-INV-B');
  for (const inventory of [invA, invB]) {
    const section = inventory.section_inventory[0];
    inventory.claim_count = section.claim_count = 1;
    inventory.claims.push({ section_version_id: section.section_version_id, claim_key: 'claim-1',
      start_cp: section.start_cp, end_cp: section.end_cp, claim_text_sha256: section.canonical_text_sha256,
      evidence_anchor_id: 'evidence-' + inventory.document_version_id });
  }
  const scope = sampleBody('MAN-SCOPE');
  scope.source_claim_inventory_hash = linked('CHAIN-INV-A', invA);
  scope.target_claim_inventory_hash = linked('CHAIN-INV-B', invB);
  scope.source_claim_count = scope.target_claim_count = 1;
  const entry = { scope_entry_id: 'entry-1', relation_id: scope.relation_id, disposition: 'carried_forward',
    evidence_anchor_refs: [{ evidence_id: 'ev-1' }], reason_code: 'fixture', validation_status: 'validated' };
  for (const [side, inventory] of [['source', invA], ['target', invB]]) {
    entry[side + '_document_version_id'] = inventory.document_version_id;
    for (const key of ['section_version_id', 'claim_key', 'claim_text_sha256']) {
      entry[side + '_' + key] = inventory.claims[0][key];
    }
  }
  scope.entries.push(entry);
  const source = sampleBody('L033-MAN-SOURCE');
  const scopeDigest = linked('CHAIN-SCOPE', scope);
  source.relations[0].scope_manifest_hash = scopeDigest;
  Object.assign(source.amendment_scope_refs[0], { scope_manifest_hash: scopeDigest,
    source_claim_inventory_hash: scope.source_claim_inventory_hash, target_claim_inventory_hash: scope.target_claim_inventory_hash });
  source.claim_inventory_attestations[0].inventory_manifest_hash = scope.source_claim_inventory_hash;
  const build = sampleBody('L033-MAN-BUILD');
  build.source_mapping_snapshots[0].source_mapping_hash = linked('CHAIN-SOURCE', source);
  const capture = build.sources[0];
  capture.relation_scope_refs.push({ relation_id: scope.relation_id, scope_manifest_hash: scopeDigest });
  const { snapshot_entry_hash, ...projection } = capture;
  capture.snapshot_entry_hash = digest(Buffer.from(canonicalize(projection)));
  linked('CHAIN-BUILD', build);
  // A transport-only property order/whitespace change retains the topic digest.
  const topic = sampleBody('MAN-TOPIC');
  const topicBytes = Buffer.from(canonicalize(topic));
  formal.push({ id: 'FORMAL-TOPIC-NOOP', profile: topic.schema_version, formal: true,
    input: JSON.stringify(Object.fromEntries(Object.entries(topic).reverse()), null, 2),
    canonicalHex: topicBytes.toString('hex'), sha256: sample('MAN-TOPIC').sha256 });
  const mutations = [];
  function negative(base, description, change, reject = 'SCHEMA_INVALID') {
    const vector = sample(base);
    const obj = vector.inputHex ? sampleBody(base) : JSON.parse(vector.input);
    change(obj);
    mutations.push({ id: 'FORMAL-' + description, profile: vector.profile, formal: true, reject,
      input: JSON.stringify(obj) });
  }
  const representatives = ['MAN-INV-A', 'MAN-SCOPE', 'L033-MAN-SOURCE', 'MAN-TOPIC', 'L033-MAN-BUILD', 'WP05-MODEL-A'];
  for (const base of representatives) {
    negative(base, base + '-extra', obj => { obj.untrusted_extra = true; });
    negative(base, base + '-missing', obj => { delete obj.schema_version; });
  }
  negative('MAN-INV-A', 'inventory-count', obj => { obj.claim_count++; });
  negative('MAN-INV-A', 'inventory-offset', obj => { obj.section_inventory[0].start_cp = obj.section_inventory[0].end_cp + 1; });
  negative('MAN-INV-A', 'inventory-version-range', obj => { obj.inventory_version = 0; }, 'INTEGER_RANGE');
  negative('MAN-SCOPE', 'scope-count', obj => { obj.source_claim_count++; });
  negative('MAN-SCOPE', 'scope-hash', obj => { obj.target_claim_inventory_hash = null; });
  negative('CHAIN-SCOPE', 'scope-carried-hash-mismatch', obj => { obj.entries[0].target_claim_text_sha256 = '0'.repeat(64); });
  negative('CHAIN-SCOPE', 'scope-missing-anchor', obj => { obj.entries[0].evidence_anchor_refs.splice(0); });
  negative('CHAIN-INV-A', 'inventory-outside-section', obj => { obj.claims[0].end_cp++; });
  negative('L033-MAN-SOURCE', 'source-lifecycle-enum', obj => { obj.document_versions[0].lifecycle_state = 'invented'; });
  negative('L033-MAN-SOURCE', 'source-scope-mismatch', obj => { obj.amendment_scope_refs[0].scope_manifest_hash = '0'.repeat(64); });
  negative('L033-MAN-SOURCE', 'source-calendar', obj => { obj.document_versions[0].published_at = '2026-02-30T00:00:00.000000Z'; });
  negative('MAN-TOPIC', 'topic-duplicate-version', obj => {
    obj.source_topic_mappings[1].document_version_id = obj.source_topic_mappings[0].document_version_id;
  });
  negative('MAN-TOPIC', 'topic-sort', obj => { obj.source_topic_mappings.reverse(); });
  negative('MAN-TOPIC', 'topic-duplicate-key', obj => {
    obj.source_topic_mappings[1].mapping_id = obj.source_topic_mappings[0].mapping_id;
  });
  negative('L033-MAN-BUILD', 'build-entry-hash', obj => { obj.sources[0].snapshot_entry_hash = '0'.repeat(64); });
  negative('L033-MAN-BUILD', 'build-topic-mismatch', obj => { obj.topic_mapping_snapshot.topic_key += '-other'; });
  negative('L033-MAN-BUILD', 'build-missing-source', obj => { obj.source_mapping_snapshots.splice(0); });
  negative('L033-MAN-BUILD', 'build-withdrawn', obj => { obj.sources[0].withdrawal_event_at = obj.sources[0].published_at; });
  negative('WP05-MODEL-A', 'model-none-payload', obj => { obj.backend_normalization.algorithm = 'unexpected'; });
  negative('WP05-MODEL-A', 'model-name-delimiter', obj => { obj.model_revision += '@invalid'; });
  negative('WP05-MODEL-A', 'model-dimension-fraction', obj => { obj.dimension = 1.25; }, 'INTEGER_NOT_EXACT');
  negative('WP05-MODEL-B', 'model-l2-precision-missing', obj => { delete obj.backend_normalization.precision.output; });
  negative('WP05-MODEL-A', 'model-uppercase-digest', obj => { obj.artifact_digest = obj.artifact_digest.toUpperCase(); });
  negative('WP05-MODEL-A', 'model-short-digest', obj => { obj.artifact_digest = obj.artifact_digest.slice(1); });
  negative('WP05-MODEL-A', 'model-nonhex-digest', obj => { obj.artifact_digest = 'z' + obj.artifact_digest.slice(1); });
  writeFileSync(formalOutput, JSON.stringify([...formal, ...mutations]) + '\n', { flag: 'wx' });
  fixture.vectors.push(...JSON.parse(readFileSync(new URL('l033-pval-vectors.json', resource), 'utf8')), ...formal, ...mutations);
}
const run = spawnSync(python, ['-I', '-B', fileURLToPath(new URL('l033-jcs-verify.py', import.meta.url)), pythonSource], {
  input: JSON.stringify(fixture), encoding: 'utf8', maxBuffer: 8 * 1024 * 1024,
});
if (run.error || run.status !== 0) throw new Error(run.error?.message ?? run.stderr);
const pythonResults = JSON.parse(run.stdout);
const reports = fixture.vectors.map((vector, index) => {
  const node = { id: vector.id };
  try {
    const raw = vector.fill
      ? Buffer.from(vector.fill.before + vector.fill.unit.repeat(vector.fill.count) + vector.fill.after)
      : vector.inputHex ? Buffer.from(vector.inputHex, 'hex') : Buffer.from(vector.input);
    const inputSha256 = digest(raw);
    const tree = scan(raw);
    const schema = vector.formal ? fixture.formalProfiles[vector.profile]
      : vector.profile === 'integer' ? { n: 'n' } : fixture.fixtureProfiles[vector.profile];
    if (schema) fixtureShape(tree, schema, vector.formal);
    if (vector.profile === 'pval-t') {
      require(tree && typeof tree === 'object' && !Array.isArray(tree) && Object.keys(tree).length === 1
        && Object.hasOwn(tree, 't') && !(tree.t instanceof NumberToken)
        && (tree.t === null || typeof tree.t === 'string' || typeof tree.t === 'object'));
    }
    const checked = numbers(tree);
    if (vector.profile === 'nonzero') require(checked !== 0, 'NUMBER_PROFILE_RANGE');
    if (vector.formal) verifyRelationships(vector.profile, checked, canonicalize, require);
    if (vector.action === 'mutate') raw[raw.length - 2] = 50;
    if (vector.action === 'override-bytes') require(inputSha256 === digest(Buffer.from('{"n":2}')), 'INPUT_SOURCE_MISMATCH');
    if (vector.action === 'override-profile') require(vector.profile === 'generic', 'INPUT_SOURCE_MISMATCH');
    const bytes = Buffer.from(canonicalize(checked));
    Object.assign(node, { inputSha256, canonicalHex: bytes.toString('hex'), sha256: digest(bytes) });
  } catch (error) {
    if (!(error instanceof Rejected)) throw error;
    node.reject = error.message;
  }
  const pythonResult = pythonResults[index];
  const expectedHex = vector.canonicalHex ?? (vector.canonical === undefined ? undefined : Buffer.from(vector.canonical).toString('hex'));
  const matches = JSON.stringify(node) === JSON.stringify(pythonResult)
    && (vector.reject
      ? node.reject === vector.reject
      : Boolean(node.sha256) && (!vector.sha256 || node.sha256 === vector.sha256) && (!expectedHex || node.canonicalHex === expectedHex));
  return { id: vector.id, expected: vector.reject ?? vector.sha256 ?? vector.canonical, node, python: pythonResult, matches };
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
