import assert from 'node:assert/strict';
import { readFileSync, writeFileSync } from 'node:fs';

const [reference, java, output] = process.argv.slice(2);
const records = readFileSync(reference, 'utf8').trimEnd().split('\n').map(line => JSON.parse(line));
const byId = new Map(records.map(row => [row.id, row]));
assert.equal(byId.size, records.length);
const rows = JSON.parse(readFileSync(java, 'utf8'));
const comparison = rows.map(actual => {
  const row = byId.get(actual.id);
  assert.ok(row?.matches, actual.id);
  byId.delete(actual.id);
  return { ...row, java: actual, matches: JSON.stringify(row.node) === JSON.stringify(actual) };
});
// Historical and reference-only smoke vectors are retained alongside this matrix.
assert.ok([...byId.keys()].every(id => !/^(?:FORMAL|PVAL|MIX|PROFILE)-/.test(id)));
writeFileSync(output, comparison.map(row => JSON.stringify(row)).join('\n') + '\n', { flag: 'wx' });
const failed = comparison.filter(row => !row.matches);
assert.equal(failed.length, 0, JSON.stringify(failed));
console.log('Java, Node and Python agreed on ' + comparison.length + ' formal Profile and first-error cases');
