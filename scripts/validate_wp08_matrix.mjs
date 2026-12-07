#!/usr/bin/env node
'use strict';

// WP-08 V0.2 structural validator.
// Usage: node scripts/validate_wp08_matrix.mjs docs/acceptance/P01_IMPLEMENTATION_TEST_MATRIX_V0.2.md
const fs = require('node:fs');
const path = require('node:path');

const target = process.argv[2] || 'docs/acceptance/P01_IMPLEMENTATION_TEST_MATRIX_V0.2.md';
const source = fs.readFileSync(path.resolve(target), 'utf8');
const failures = [];
const requireText = (label, pattern) => {
  if (!pattern.test(source)) failures.push(label);
};

const fenceCount = (source.match(/^\s*```/gm) || []).length;
if (fenceCount % 2 !== 0) failures.push('unbalanced Markdown code fences');

const wIds = Array.from({ length: 12 }, (_, i) => `W${String(i + 1).padStart(2, '0')}`);
for (const id of wIds) requireText(id, new RegExp(id));
const apiIds = Array.from({ length: 21 }, (_, i) => `API-${String(i + 1).padStart(2, '0')}`);
for (const id of apiIds) requireText(id, new RegExp(id));
const qrIds = Array.from({ length: 11 }, (_, i) => `QR-${String(i + 1).padStart(2, '0')}`);
for (const id of qrIds) requireText(id, new RegExp(id));

const raceHeadings = [
  'RACE-01｜','RACE-02｜','RACE-03｜','RACE-04｜','RACE-05｜','RACE-06｜','RACE-07｜',
  'RACE-08｜','RACE-09｜','RACE-10｜','RACE-10C｜','RACE-10D｜','RACE-10D-B｜',
  'RACE-11｜','RACE-11-D｜','RACE-12｜','RACE-12B｜','RACE-13｜','RACE-14｜',
  'RACE-15｜','RACE-16｜','RACE-17｜'
];
for (const heading of raceHeadings) requireText(heading, new RegExp(heading.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')));
requireText('W09-API16', /W09-API16/);
requireText('RACE-15-D', /RACE-15-D/);

const start = source.indexOf('#### RACE-11｜');
const end = source.indexOf('#### RACE-11-D｜', start + 1);
if (start < 0 || end < 0) {
  failures.push('RACE-11 scenario block boundaries missing');
} else {
  const block = source.slice(start, end);
  for (const id of ['RACE-11-A｜','RACE-11-B｜','RACE-11-C｜']) {
    if (!block.includes(id)) failures.push(`missing ${id}`);
  }
  for (const phrase of [
    '三组相互独立的 fixture',
    'A/B 组',
    'C 组',
    '旧业务事务 A 仍在执行并持有 Record 行锁'
  ]) {
    if (!block.includes(phrase)) failures.push(`RACE-11 missing scenario guard: ${phrase}`);
  }
  if (!/A\/B 组[^\n]*已回滚并释放 Record 行锁/.test(block)) {
    failures.push('RACE-11 A/B initial state not explicit');
  }
  if (!/C 组[^\n]*业务事务仍在执行并持有 Record 行锁/.test(block)) {
    failures.push('RACE-11 C initial state not explicit');
  }
}

if (failures.length) {
  process.stderr.write(`WP-08 structural validation: FAIL\\n- ${failures.join('\\n- ')}\\n`);
  process.exitCode = 1;
} else {
  process.stdout.write([
    'WP-08 structural validation: PASS',
    `Markdown fences: balanced (${fenceCount} markers)`,
    `W cases: ${wIds.length}/${wIds.length} identifiers present`,
    `API cases: ${apiIds.length}/${apiIds.length} identifiers present`,
    `QueryRun cases: ${qrIds.length}/${qrIds.length} identifiers present`,
    `RACE headings: ${raceHeadings.length}/${raceHeadings.length} present`,
    'RACE-11: A/B and C independent initial states verified',
    'W09-API16 and RACE-15-D: present',
  ].join('\\n') + '\\n');
}
