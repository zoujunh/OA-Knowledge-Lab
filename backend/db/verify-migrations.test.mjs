import assert from 'node:assert/strict';
import { cpSync, mkdtempSync, readFileSync, rmSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { fileURLToPath } from 'node:url';
import { verifyMigrations } from './verify-migrations.mjs';

const officialDir = fileURLToPath(new URL('migrations', import.meta.url));
const EIGHT_OTHERS_SHA256 = {
  'DB-00__stable_roots.sql': '54974C2291F7C245B87950567D4B7AB2B2F356890231B400E27F9F6C6B0363C2',
  'DB-01__raw_document.sql': '1CE6D7E902A7420EAAD1A5D4A2D0D475963AA21942295D336E5E794665942EC0',
  'DB-02__mapping_and_scope.sql': 'B1E5A6F4AAB729227F148AF04E8DCF4BD46E365B585E9D322C504D20D729C49E',
  'DB-03__wiki.sql': 'FD4B3279B264BF955A9014B4F14070245E11BA4C18D56F38D85FEB9B76B66B14',
  'DB-05__outcome_and_outbox.sql': '1F4065B012AA7211EF79A04CF3EABAD50E7E83F7D7CE1088B0EE0C9DFC55A161',
  'FK-01__acyclic.sql': '512CEF42E03554C3A48DC229B48E82BB95197B97C4BC2580C4B73C96E145B04B',
  'FK-02__cycle_base.sql': 'A27D0D430C05D8D1EEA61A8F9BD47ED7E9B5C9A2B7F1E2E8AEA7D521A732ECBC',
  'FK-03__cycle_pointers.sql': '8058C0867F1C7EAF34D781EB47ACB47D6D32ACAF582FCA454FDBC1843C2E9834',
};

function withTempMigrations(mutator, version = 'history63') {
  const dir = mkdtempSync(join(tmpdir(), 'oa-verify-mig-'));
  try {
    cpSync(officialDir, dir, { recursive: true });
    if (mutator) mutator(dir);
    verifyMigrations(dir, version);
  } finally {
    rmSync(dir, { recursive: true, force: true });
  }
}

function editDb04(dir, fn) {
  const p = join(dir, 'DB-04__retrieval_and_run.sql');
  const prev = readFileSync(p, 'utf8').replaceAll('\r\n', '\n');
  const next = fn(prev);
  assert.notEqual(next, prev, 'Test mutation did not modify DB-04 SQL');
  writeFileSync(p, next, 'utf8');
}

const cases = [
  ['1. Positive: approved backtick-quoted rank passes', () => verifyMigrations(officialDir), true, null],
  ['2. Negative: unquoted rank is rejected', () => withTempMigrations(d => editDb04(d, s => s.replace('CHECK (`rank` <= 9007199254740991)', 'CHECK (rank <= 9007199254740991)'))), false, /must use approved backtick-quoted rank/],
  ['3. Negative: leading space inside backticks is rejected', () => withTempMigrations(d => editDb04(d, s => s.replace('CHECK (`rank` <= 9007199254740991)', 'CHECK (` rank` <= 9007199254740991)'))), false, /must use approved backtick-quoted rank/],
  ['4. Negative: trailing space inside backticks is rejected', () => withTempMigrations(d => editDb04(d, s => s.replace('CHECK (`rank`>0)', 'CHECK (`rank `>0)'))), false, /must use approved backtick-quoted rank/],
  ['5. Negative: internal space inside backticks is rejected', () => withTempMigrations(d => editDb04(d, s => s.replace('CHECK (`rank`>0)', 'CHECK (`r ank`>0)'))), false, /must use approved backtick-quoted rank/],
  ['6. Negative: changing rank to another column fails', () => withTempMigrations(d => editDb04(d, s => s.replace('CHECK (`rank` <= 9007199254740991)', 'CHECK (`generation` <= 9007199254740991)'))), false, /must use approved backtick-quoted rank/],
  ['7. Negative: changing comparison operator fails', () => withTempMigrations(d => editDb04(d, s => s.replace('CHECK (`rank`>0)', 'CHECK (`rank`>=0)'))), false, /must use approved backtick-quoted rank/],
  ['8. Negative: changing max boundary value fails', () => withTempMigrations(d => editDb04(d, s => s.replace('CHECK (`rank` <= 9007199254740991)', 'CHECK (`rank` <= 9007199254740990)'))), false, /must use approved backtick-quoted rank/],
  ['9. Negative: deleting ck_50_2 fails', () => withTempMigrations(d => editDb04(d, s => s.replace('  CONSTRAINT ck_50_2 CHECK (`rank`>0),\n', ''))), false, /retrieval_candidate checks/],
  ['10. Negative: adding unapproved CHECK fails', () => withTempMigrations(d => editDb04(d, s => s.replace('  CONSTRAINT ck_50_4 CHECK (selected IN (0,1))', '  CONSTRAINT ck_50_4 CHECK (selected IN (0,1)),\n  CONSTRAINT ck_50_5 CHECK (`rank`<100)'))), false, /retrieval_candidate checks/],
  ['11. Negative: renaming constraint fails', () => withTempMigrations(d => editDb04(d, s => s.replace('CONSTRAINT ck_50_1', 'CONSTRAINT ck_50_99'))), false, /must use approved backtick-quoted rank|retrieval_candidate checks/],
  ['12. Negative: modifying another table CHECK fails', () => withTempMigrations(d => editDb04(d, s => s.replace('CONSTRAINT ck_49_9 CHECK (principal_mapping_version>0)', 'CONSTRAINT ck_49_9 CHECK (`principal_mapping_version`>0)'))), false, /query_run checks/],
];

for (const [label, fn, expectPass, errPattern] of cases) {
  if (expectPass) {
    fn();
    console.log('PASS:', label);
  } else {
    assert.throws(fn, errPattern, label + ' should fail with expected error');
    console.log('PASS (rejected as expected):', label);
  }
}

const { createHash } = await import('node:crypto');
for (const [name, expectedHash] of Object.entries(EIGHT_OTHERS_SHA256)) {
  const actual = createHash('sha256').update(readFileSync(join(officialDir, name))).digest('hex').toUpperCase();
  assert.equal(actual, expectedHash, name + ' SHA-256 must remain unchanged');
}
console.log('PASS: 10. All other 8 SQL files SHA-256 unchanged.');

const inboxFile = 'DB-06__receiver_inbox.sql';
verifyMigrations(officialDir, 'inbox64');
assert.throws(() => withTempMigrations(dir => rmSync(join(dir, inboxFile)), 'inbox64'), /ENOENT/);
assert.throws(() => withTempMigrations(dir => {
  const path = join(dir, inboxFile);
  const contents = readFileSync(path, 'utf8');
  writeFileSync(path, contents.replace('9007199254740991', '9007199254740990'));
}, 'inbox64'), /differs from L-028/);
assert.throws(() => withTempMigrations(dir => writeFileSync(join(dir, 'DB-07__unknown.sql'), '')), /nine historical/);
console.log('PASS: DB-06 present only in inbox64 and mutations/missing files/unknown SQL are rejected');
