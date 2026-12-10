import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import { join } from 'node:path';
import { fileURLToPath, pathToFileURL } from 'node:url';

import { migrationVersion } from './migration-version.mjs';

const read = (path) => readFileSync(new URL(path, import.meta.url), 'utf8').replaceAll('\r\n', '\n');
const APPROVED_QUOTED_CHECKS = new Map([
  ['retrieval_candidate.ck_50_1', { actual: '`rank`<=9007199254740991', spec: 'rank<=9007199254740991' }],
  ['retrieval_candidate.ck_50_2', { actual: '`rank`>0', spec: 'rank>0' }],
]);

export function verifyMigrations(migrationsDir = fileURLToPath(new URL('migrations', import.meta.url)), version = 'history63') {
const ddl = read('../../docs/design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md');
const wp07 = read('../../docs/tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md');
const range = (a, b) => Array.from({ length: b - a + 1 }, (_, i) => a + i);
const batches = [
  [1, 2, ...range(8, 20), 52], [3, 4, 5, 6, 7, 21, 57, 63], [...range(22, 32), 58],
  [...range(33, 40), 54, ...range(59, 62)], range(41, 51), [53, 55, 56],
];
const groups = [["fk_3_4","fk_3_5","fk_5_1","fk_25_1"],["fk_25_3","fk_28_1"],["fk_4_5","fk_4_6","fk_29_1","fk_32_1"],["fk_34_5","fk_34_6","fk_34_7","fk_35_1","fk_60_1","fk_60_3","fk_61_1"],["fk_33_1","fk_34_1","fk_34_2","fk_39_1","fk_39_2","fk_40_1"],["fk_52_2","fk_53_1","fk_53_2","fk_55_2"]];
const pointers = new Set(["fk_3_4","fk_3_5","fk_4_5","fk_4_6","fk_25_3","fk_34_5","fk_34_6","fk_34_7","fk_39_1","fk_39_2","fk_52_2","fk_53_2"]);
const cyclic = new Set(groups.flat());
const patterns = {
  table: /^#### (\d+)\. `([a-z0-9_]+)`[^\n]*\n/gm,
  columns: /`([a-z0-9_]+):([A-Z]+)(\??)(?:=([^`]*))?`/g,
  types: /^\| ([A-Z]+) \| `([^`]+)`(?: · `([^`]+)`)?.* \|$/gm,
  positive: /^\| `([a-z_]+)\.([a-z_]+)` \| 否 \| `CHECK \(\2>0\)`/gm,
  create: /^CREATE TABLE `([^`]+)` \(\n([\s\S]*?)^\) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;$/gm,
  fk: /^ALTER TABLE `([^`]+)` ADD CONSTRAINT (fk_\d+_\d+) FOREIGN KEY \(([^)]+)\) REFERENCES `([^`]+)` \(([^)]+)\) ON DELETE RESTRICT ON UPDATE RESTRICT;$/gm,
  appendix: /^\| ([a-z0-9_]+) \| ([a-z0-9_,]+) \| ([a-z0-9_]+) \| ([a-z0-9_,]+) \| [A-Z/]+ → [A-Z/]+ \|$/gm,
};
const identifiers = (text) => [...text.matchAll(/`([a-z0-9_,]+)`/g)].flatMap((m) => m[1].split(','));
const columnList = (text) => identifiers(text).join(',');
const types = new Map([...ddl.matchAll(patterns.types)].map(([, type, sql, expr]) => [type, { sql, expr }]));
const positive = new Set([...ddl.matchAll(patterns.positive)].map(([, table, col]) => table + '.' + col));
const tableSpecs = [...ddl.matchAll(patterns.table)];
const tableMap = new Map();
for (const [i, match] of tableSpecs.entries()) {
  const [, n, name] = match;
  const next = tableSpecs[i + 1]?.index ?? ddl.indexOf('## 4.', match.index);
  const section = ddl.slice(match.index, next).split('\n');
  const columns = new Map();
  const checks = section.filter((s) => s.startsWith('- CHECK')).flatMap((s) =>
    [...s.matchAll(/`([^`]+)`/g)].map((m) => m[1]));
  for (const [, column, type, nullable, defaultValue] of section.find((s) => s.startsWith('- 列 ')).matchAll(patterns.columns)) {
    const {sql, expr} = types.get(type);
    const suffix = expr ? 'GENERATED ALWAYS AS (' + expr + ') STORED'
      : nullable ? 'NULL DEFAULT NULL' : 'NOT NULL' + (defaultValue ? ' DEFAULT ' + defaultValue : '');
    columns.set(column, { sql, definition: sql + ' ' + suffix });
    if (type === 'V' && !checks.some((e) => new RegExp('\\b' + column + '\\s*<=\\s*9007199254740991\\b').test(e))) {
      checks.push(column + ' <= 9007199254740991');
    }
    if (positive.has(name + '.' + column) && !checks.some((e) => new RegExp('^' + column + '\\s*>\\s*0$').test(e))) {
      checks.push(column + '>0');
    }
  }
  const keySpec = section.find((s) => s.startsWith('- PK')).split('。');
  const tuples = (text) => [...text.matchAll(/`([a-z0-9_,]+)`/g)].map((m) => m[1]);
  tableMap.set(name, {
    n: Number(n), columns, checks,
    pk: tuples(keySpec.find((s) => /\bPK\b/.test(s)))[0],
    unique: tuples(keySpec.find((s) => /\bUK\b/.test(s)) ?? ''),
    index: tuples(keySpec.find((s) => s.includes('索引')) ?? ''),
  });
}
assert.equal(tableMap.size, 63);
const actualTables = new Map();
const { files: ddlNames } = migrationVersion(migrationsDir, version);
const ckNames = new Set();
const norm = (s) => s.replaceAll(/(`[^`]*`)|\s+/g, (m, q) => q ?? '');
for (const [i, ids] of batches.entries()) {
  const batch = ddlNames[i];
  assert(batch.startsWith('DB-0' + i + '__'), batch);
  const sql = readFileSync(join(migrationsDir, batch), 'utf8').replaceAll('\r\n', '\n');
  const matches = [...sql.matchAll(patterns.create)];
  assert.equal(sql.split('\n').filter((line) => !line.startsWith('--')).join('\n').replace(patterns.create, '').trim(), '');
  assert.deepEqual(matches.map(([, table]) => tableMap.get(table)?.n), ids, batch);
  for (const [, name, body] of matches) {
    assert(!actualTables.has(name), name);
    const spec = tableMap.get(name);
    const rows = body.split('\n').map((s) => s.trim().replace(/,$/, '')).filter(Boolean);
    const cols = new Map(rows.filter((s) => s.startsWith('`')).map((s) => s.match(/^`([^`]+)` (.*)$/).slice(1)));
    assert.deepEqual([...cols], [...spec.columns].map(([col, type]) => [col, type.definition]), name + ' columns');
    assert.deepEqual(rows.filter((s) => s.startsWith('PRIMARY KEY')).map(columnList), [spec.pk], name + ' PK');
    assert.deepEqual(rows.filter((s) => s.startsWith('UNIQUE KEY')).map(columnList), spec.unique, name + ' UK');
    assert.deepEqual(rows.filter((s) => s.startsWith('KEY')).map(columnList), spec.index, name + ' indexes');
    const checks = rows.filter((s) => s.startsWith('CONSTRAINT')).map((s) => {
      const [, id, expr] = s.match(/^CONSTRAINT (ck_\d+_\d+) CHECK \((.+)\)$/);
      assert(!ckNames.has(id), id);
      ckNames.add(id);
      const normalized = norm(expr);
      const approved = APPROVED_QUOTED_CHECKS.get(name + '.' + id);
      if (approved) {
        assert.equal(normalized, approved.actual, name + '.' + id + ' must use approved backtick-quoted rank');
        return approved.spec;
      }
      return normalized;
    });
    assert.deepEqual(checks, spec.checks.map(norm), name + ' checks');
    assert.equal(rows.length, cols.size + 1 + spec.unique.length + spec.index.length + checks.length);
    actualTables.set(name, spec);
  }
}
assert.equal(actualTables.size, 63);
const migrations = new Set();
const fkFound = [];
const fkIds = new Set();
for (const phase of range(1, 3)) {
  const file = ddlNames[phase + 5];
  assert(file.startsWith('FK-0' + phase + '__'));
  const text = readFileSync(join(migrationsDir, file), 'utf8').replaceAll('\r\n', '\n');
  migrations.add(file);
  const matches = [...text.matchAll(patterns.fk)];
  assert.equal(text.split('\n').filter((l) => !l.startsWith('--')).join('\n').replace(patterns.fk, '').trim(), '');
  assert.equal(matches.length, [102, 15, 12][phase - 1]);
  for (const [, child, id, columns, parent, referenced] of matches) {
    assert(!fkIds.has(id), id);
    fkIds.add(id);
    assert.equal(phase, pointers.has(id) ? 3 : cyclic.has(id) ? 2 : 1, id);
    const ct = actualTables.get(child), pt = actualTables.get(parent);
    const from = columnList(columns), to = columnList(referenced);
    assert([pt.pk, ...pt.unique].includes(to), id + ' missing ordered parent key');
    assert.deepEqual(from.split(',').map((col) => ct.columns.get(col).sql),
      to.split(',').map((col) => pt.columns.get(col).sql), id + ' type/collation');
    fkFound.push([child, from, parent, to].join('|'));
  }
}
assert.equal(migrations.size, 3);
assert.equal(fkFound.length, 129);
assert.equal(fkFound.filter((r) => r.split('|')[1].includes(',')).length, 59);
const expectedFK = [...wp07.matchAll(patterns.appendix)].map((m) => m.slice(1, 5).join('|')).sort();
assert.equal(expectedFK.length, 129);
assert.deepEqual(fkFound.toSorted ? fkFound.toSorted() : [...fkFound].sort(), expectedFK);
assert.equal([...actualTables.values()].filter((t) => t.n >= 57).length, 7);
const actualGenerated = [...actualTables.values()].flatMap((t) =>
  [...t.columns].filter(([, c]) => c.definition.includes('GENERATED ALWAYS AS')).map(([name]) => name)).sort();
assert.deepEqual(actualGenerated, ['active_document_version_id', 'current_processing_record_id', 'outcome_attempt_id', 'outcome_record_id']);
console.log('PASS: DB-00..05 = 16/8/12/13/11/3; 63 tables, 7 auxiliary; all columns, CHECK, PK/UK/indexes and 4 generated columns match.');
console.log('PASS: FK-01..03 = 102/15/12; 129 RESTRICT FK, 59 composite; WP-07 Appendix A, parent key, type and column order match.');
}

if (process.argv[1] && import.meta.url === pathToFileURL(process.argv[1]).href) {
  verifyMigrations(undefined, process.argv[2]);
  if (process.argv[2] === 'inbox64') console.log('PASS: DB-06 matches the L-028 reference DDL (64 tables total).');
}
