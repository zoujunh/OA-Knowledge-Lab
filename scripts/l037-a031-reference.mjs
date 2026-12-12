import { createHash } from 'node:crypto';
import { readFileSync } from 'node:fs';
import { pathToFileURL } from 'node:url';
import { NumberToken, Rejected, exactInteger, numbers, require, scan } from './l033-reference-json.mjs';

const [modulePath] = process.argv.slice(2);
if (process.versions.node !== '24.24.0') throw new Error('Use the pinned Node.js 24.24.0 runtime');
const { default: canonicalize } = await import(pathToFileURL(modulePath).href);
const evidence = new URL('../experiments/evidence/p02a-a031-l035-contract-freeze/', import.meta.url);
const load = name => JSON.parse(readFileSync(new URL(name, evidence)));
const vectors = load('a031-l035-golden-vectors.json');
const profiles = load('a031-l035-capability-whitelists.json').profiles;
const policySchema = 'policy-definition-jcs-v1';
const aclSchema = 'acl-snapshot-jcs-v1';
const digest = raw => createHash('sha256').update(raw).digest('hex');

function fields(row, keys) {
  require(row && Object.getPrototypeOf(row) === null
    && Object.keys(row).length === keys.length && keys.every(key => Object.hasOwn(row, key)));
}
function text(value) {
  require(typeof value === 'string' && [...value].length >= 1 && [...value].length <= 128);
}
function integer(value) {
  require(value instanceof NumberToken);
  exactInteger(value, 1);
}
function ordered(previous, item) {
  require(previous === undefined || Buffer.compare(Buffer.from(previous), Buffer.from(item)) < 0);
}
function dimension(row, name, setFirst) {
  const mode = row[name + '_mode'];
  const list = row[name + '_allow_set'];
  const checkMode = () => require(mode === 'ALLOW_SET' || mode === 'UNRESTRICTED');
  if (!setFirst) checkMode();
  require(Array.isArray(list));
  let previous;
  for (const entry of list) {
    text(entry);
    ordered(previous, entry);
    previous = entry;
  }
  if (setFirst) checkMode();
  require(mode !== 'UNRESTRICTED' || list.length === 0);
}
function policy(row, profile) {
  fields(row, ['schema_version', 'policy_domain_key', 'policy_version', 'operations']);
  require(row.schema_version === policySchema);
  text(row.policy_domain_key);
  integer(row.policy_version);
  require(Array.isArray(row.operations));
  const allowed = new Set(Object.values(profiles[profile]).filter(Array.isArray).flat());
  let previous;
  for (const operation of row.operations) {
    fields(operation, ['capability', 'role_mode', 'role_allow_set', 'department_mode', 'department_allow_set']);
    require(allowed.has(operation.capability));
    ordered(previous, operation.capability);
    dimension(operation, 'role', false);
    dimension(operation, 'department', false);
    previous = operation.capability;
  }
}
function acl(row) {
  fields(row, ['access_scope_id', 'acl_version', 'acl_version_id', 'body_visibility',
    'department_allow_set', 'department_mode', 'logical_document_id', 'metadata_visibility', 'policy_domain_key',
    'policy_hash', 'policy_version', 'role_allow_set', 'role_mode', 'schema_version']);
  text(row.access_scope_id);
  integer(row.acl_version);
  text(row.acl_version_id);
  require(['ALLOW', 'DENY'].includes(row.body_visibility));
  dimension(row, 'department', true);
  text(row.logical_document_id);
  require(['ALLOW', 'DENY'].includes(row.metadata_visibility));
  text(row.policy_domain_key);
  require(typeof row.policy_hash === 'string' && /^[0-9a-f]{64}$/.test(row.policy_hash));
  integer(row.policy_version);
  dimension(row, 'role', true);
  require(row.schema_version === aclSchema);
}

for (const vector of [...vectors.positive_vectors, ...vectors.negative_vectors]) {
  const raw = Buffer.from(vector.canonical_json ?? vector.raw_input_json);
  const hash = digest(raw);
  const record = { id: vector.vector_id };
  require(hash === (vector.expected_sha256 ?? vector.raw_input_sha256), 'FROZEN_DIGEST_MISMATCH');
  try {
    const tree = scan(raw);
    if (vector.schema_version === policySchema) policy(tree, vector.whitelist_profile);
    else acl(tree);
    const canonical = Buffer.from(canonicalize(numbers(tree)));
    require(canonical.equals(raw), 'NON_CANONICAL_JCS');
    record.sha256 = digest(canonical);
    record.canonicalHex = canonical.toString('hex');
  } catch (error) {
    if (!(error instanceof Rejected)) throw error;
    record.reject = error.message;
  }
  const expectedError = vector.wp05_prevalidator_category ?? vector.outer_authority_code;
  if (expectedError ? record.reject !== expectedError
    : record.sha256 !== vector.expected_sha256 || record.canonicalHex !== vector.canonical_utf8_hex) {
    process.exitCode = 1;
  }
  console.log(JSON.stringify(record));
}
