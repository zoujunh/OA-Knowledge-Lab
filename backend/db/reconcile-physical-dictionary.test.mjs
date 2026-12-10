import assert from 'node:assert/strict';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { reconcilePhysicalDictionary } from './reconcile-physical-dictionary.mjs';

const repoRoot = path.resolve(fileURLToPath(new URL('../..', import.meta.url)));
const primaryPath = path.join(repoRoot, 'experiments', 'evidence', 'p02a-a021-l026-remediation', 'PHYSICAL_DICTIONARY.json');
const restorePath = path.join(repoRoot, 'experiments', 'evidence', 'p02a-a021-l026-remediation', 'PHYSICAL_DICTIONARY_RESTORE.json');

const primaryDict = JSON.parse(fs.readFileSync(primaryPath, 'utf8'));
const restoreDict = JSON.parse(fs.readFileSync(restorePath, 'utf8'));

function runMutated(mutator, expectedDiffSubstr, label) {
  const clone = structuredClone(primaryDict);
  const changed = mutator(clone);
  assert.equal(changed, true, `Mutation did not take effect for: ${label}`);
  const res = reconcilePhysicalDictionary(clone);
  assert(res.diffs.length > 0, `Expected non-empty diffs for: ${label}`);
  assert(
    res.diffs.some((d) => d.includes(expectedDiffSubstr)),
    `Expected diff containing "${expectedDiffSubstr}" for "${label}", got: ${JSON.stringify(res.diffs)}`
  );
  console.log(`PASS (rejected as expected): ${label}`);
}

// 1. Positive baselines
assert.equal(reconcilePhysicalDictionary(primaryDict).diffs.length, 0, 'Primary dictionary must have 0 diffs');
console.log('PASS: 1. Positive baseline (primary oa_knowledge_lab_a021)');
assert.equal(reconcilePhysicalDictionary(restoreDict).diffs.length, 0, 'Restore dictionary must have 0 diffs');
console.log('PASS: 2. Positive baseline (restore oa_knowledge_lab_a021_restore)');

// 2. Column type change
runMutated((d) => {
  const col = d.columns.find((c) => c.TABLE_NAME === 'retrieval_candidate' && c.COLUMN_NAME === 'rank');
  col.COLUMN_TYPE = 'int unsigned';
  return true;
}, 'COLUMN_TYPE mismatch retrieval_candidate.rank', '3. Negative: column type change');

// 3. NULL attribute change
runMutated((d) => {
  const col = d.columns.find((c) => c.TABLE_NAME === 'retrieval_candidate' && c.COLUMN_NAME === 'rank');
  col.IS_NULLABLE = 'YES';
  return true;
}, 'IS_NULLABLE mismatch retrieval_candidate.rank', '4. Negative: IS_NULLABLE change');

// 4. Default value change
runMutated((d) => {
  const col = d.columns.find((c) => c.TABLE_NAME === 'retrieval_candidate' && c.COLUMN_NAME === 'selected');
  col.COLUMN_DEFAULT = '1';
  return true;
}, 'COLUMN_DEFAULT mismatch retrieval_candidate.selected', '5. Negative: COLUMN_DEFAULT change');

// 5. Column charset change
runMutated((d) => {
  const col = d.columns.find((c) => c.TABLE_NAME === 'retrieval_candidate' && c.COLUMN_NAME === 'source_type');
  col.CHARACTER_SET_NAME = 'utf8mb4';
  return true;
}, 'CHARACTER_SET_NAME mismatch retrieval_candidate.source_type', '6. Negative: column charset change');

// 6. Collation change
runMutated((d) => {
  const col = d.columns.find((c) => c.TABLE_NAME === 'retrieval_candidate' && c.COLUMN_NAME === 'candidate_id');
  col.COLLATION_NAME = 'utf8mb4_0900_ai_ci';
  return true;
}, 'COLLATION_NAME mismatch retrieval_candidate.candidate_id', '7. Negative: column collation change');

// 7. CHECK operator change
runMutated((d) => {
  const ck = d.checks.find((c) => c.TABLE_NAME === 'retrieval_candidate' && c.CONSTRAINT_NAME === 'ck_50_2');
  ck.CHECK_CLAUSE = '(`rank` >= 0)';
  return true;
}, 'CHECK_CLAUSE mismatch on retrieval_candidate.ck_50_2', '8. Negative: CHECK operator change');

// 8. CHECK boundary value change
runMutated((d) => {
  const ck = d.checks.find((c) => c.TABLE_NAME === 'retrieval_candidate' && c.CONSTRAINT_NAME === 'ck_50_1');
  ck.CHECK_CLAUSE = '(`rank` <= 9007199254740990)';
  return true;
}, 'CHECK_CLAUSE mismatch on retrieval_candidate.ck_50_1', '9. Negative: CHECK boundary value change');

// 9. CHECK ENFORCED change
runMutated((d) => {
  const ck = d.checks.find((c) => c.TABLE_NAME === 'retrieval_candidate' && c.CONSTRAINT_NAME === 'ck_50_1');
  ck.ENFORCED = 'NO';
  return true;
}, 'Unenforced CHECK: retrieval_candidate.ck_50_1', '10. Negative: CHECK ENFORCED=NO');

// 10. Generated expression change
runMutated((d) => {
  const col = d.columns.find((c) => c.TABLE_NAME === 'audit_event' && c.COLUMN_NAME === 'outcome_record_id');
  col.GENERATION_EXPRESSION = "(case when (`event_kind` = _ascii'other') then `idempotency_record_id` else NULL end)";
  return true;
}, 'GENERATION_EXPRESSION mismatch audit_event.outcome_record_id', '11. Negative: generated expression change');

// 11. Index column order change
runMutated((d) => {
  const idxRows = d.indexes.filter((i) => i.TABLE_NAME === 'retrieval_candidate' && i.INDEX_NAME === 'uk_1');
  idxRows.sort((a, b) => Number(a.SEQ_IN_INDEX) - Number(b.SEQ_IN_INDEX));
  const tmp = idxRows[0].COLUMN_NAME;
  idxRows[0].COLUMN_NAME = idxRows[1].COLUMN_NAME;
  idxRows[1].COLUMN_NAME = tmp;
  return true;
}, 'Index columns mismatch on retrieval_candidate.uk_1', '12. Negative: index column order change');

// 12. Index prefix (SUB_PART) change
runMutated((d) => {
  const idx = d.indexes.find((i) => i.TABLE_NAME === 'retrieval_candidate' && i.INDEX_NAME === 'ix_1');
  idx.SUB_PART = '16';
  return true;
}, 'Unexpected SUB_PART on explicit index retrieval_candidate.ix_1', '13. Negative: index SUB_PART prefix change');

// 13. FK referenced schema change
runMutated((d) => {
  const fk = d.foreignKeys.find((f) => f.TABLE_NAME === 'retrieval_candidate' && f.CONSTRAINT_NAME === 'fk_50_1');
  fk.REFERENCED_TABLE_SCHEMA = 'oa_knowledge_lab';
  return true;
}, 'FK referencedTableSchema mismatch on retrieval_candidate.fk_50_1', '14. Negative: FK referenced schema change');

// 14. FK parent key uniqueness change
runMutated((d) => {
  const pk = d.indexes.find((i) => i.TABLE_NAME === 'query_run' && i.INDEX_NAME === 'PRIMARY');
  pk.NON_UNIQUE = '1';
  return true;
}, 'FK parent key invalid/non-unique on retrieval_candidate.fk_50_1', '15. Negative: FK parent key non-unique');

// 15. Missing physical object (drop 1 CHECK)
runMutated((d) => {
  const idx = d.checks.findIndex((c) => c.TABLE_NAME === 'retrieval_candidate' && c.CONSTRAINT_NAME === 'ck_50_4');
  d.checks.splice(idx, 1);
  return idx >= 0;
}, 'Missing CHECK: retrieval_candidate.ck_50_4', '16. Negative: missing CHECK object');

// 16. Extra unexpected physical object (add unexpected index)
runMutated((d) => {
  d.indexes.push({
    TABLE_NAME: 'retrieval_candidate',
    INDEX_NAME: 'ix_unexpected',
    NON_UNIQUE: '1',
    SEQ_IN_INDEX: '1',
    COLUMN_NAME: 'score',
    SUB_PART: null,
    INDEX_TYPE: 'BTREE',
  });
  return true;
}, 'Unexpected non-FK index: retrieval_candidate.ix_unexpected', '17. Negative: unexpected extra index');

// 17. Unknown character in SQL expression must throw instead of silently skipping
{
  const clone = structuredClone(primaryDict);
  const ck = clone.checks.find((c) => c.TABLE_NAME === 'retrieval_candidate' && c.CONSTRAINT_NAME === 'ck_50_1');
  ck.CHECK_CLAUSE = '(`rank` <= 9007199254740991 @)';
  assert.throws(
    () => reconcilePhysicalDictionary(clone),
    /Unexpected character\(s\) in SQL expression/,
    'Tokenizer must reject unknown characters'
  );
  console.log('PASS (rejected as expected): 18. Negative: unknown character in CHECK_CLAUSE throws');
}

const extendedPath = process.argv[2];
if (extendedPath) {
  const extended = JSON.parse(fs.readFileSync(extendedPath, 'utf8'));
  const reconcile = (dict) => reconcilePhysicalDictionary(dict, undefined, 'inbox64');
  assert.deepEqual(reconcile(extended).diffs, []);
  const inbox = (row) => row.TABLE_NAME === 'transactional_inbox';
  const changes = [
    ['missing Inbox', d => d.tables = d.tables.filter(row => !inbox(row)), 'Missing table: transactional_inbox'],
    ['extra table', d => d.tables.push({...d.tables.find(inbox), TABLE_NAME: 'unexpected_table'}), 'Unexpected table:'],
    ['scope collation', d => d.columns.find(c => inbox(c) && c.COLUMN_NAME === 'consumer_scope').COLLATION_NAME = 'ascii_general_ci',
      'COLLATION_NAME mismatch transactional_inbox.consumer_scope'],
    ['unique key order', d => d.indexes.filter(i => inbox(i) && i.INDEX_NAME === 'uk_1')
      .forEach(i => i.COLUMN_NAME = i.COLUMN_NAME === 'consumer_scope' ? 'event_key' : 'consumer_scope'),
      'Index columns mismatch on transactional_inbox.uk_1'],
    ['missing CHECK', d => d.checks = d.checks.filter(c => c.CONSTRAINT_NAME !== 'ck_64_9'),
      'Missing CHECK: transactional_inbox.ck_64_9'],
    ['generation boundary', d => d.checks.find(c => c.CONSTRAINT_NAME === 'ck_64_1').CHECK_CLAUSE = 'aggregate_generation <= 123',
      'CHECK_CLAUSE mismatch on transactional_inbox.ck_64_1'],
    ['disposition', d => d.checks.find(c => c.CONSTRAINT_NAME === 'ck_64_3').CHECK_CLAUSE = "disposition='applied'",
      'CHECK_CLAUSE mismatch on transactional_inbox.ck_64_3'],
    ['extra index', d => d.indexes.push({...d.indexes.find(inbox), INDEX_NAME:'unexpected_index'}),
      'Unexpected non-FK index: transactional_inbox.unexpected_index'],
  ];
  for (const [label, change, expected] of changes) {
    const mutated = structuredClone(extended);
    change(mutated);
    const { diffs } = reconcile(mutated);
    assert(diffs.some((diff) => diff.includes(expected)), label + ': ' + diffs.join(', '));
    console.log('PASS (rejected as expected): inbox64 ' + label);
  }
  assert(reconcilePhysicalDictionary(extended).diffs.some(x => x.includes('Unexpected table: transactional_inbox')));
  assert(reconcile(primaryDict).diffs.some(x => x.includes('Missing table: transactional_inbox')));
  console.log('PASS: history63 and inbox64 reject each other’s physical dictionaries');
}
