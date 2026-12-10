import assert from 'node:assert/strict';
import { readFileSync, readdirSync } from 'node:fs';
import { join } from 'node:path';

const inbox = 'DB-06__receiver_inbox.sql';
const versions = {
  history63: { tables: 63, keys: 173, checks: 220 },
  inbox64: { tables: 64, keys: 177, checks: 229 },
};

export function migrationVersion(dir, version = 'history63') {
  assert(Object.hasOwn(versions, version), 'Expected history63 or inbox64');
  const files = readdirSync(dir).filter((name) => name.endsWith('.sql') && name !== inbox).sort();
  assert.equal(files.length, 9, 'Expected nine historical migrations');
  if (version === 'inbox64') {
    const specification = readFileSync(new URL('../../docs/design/P02A_A022_L028_INBOX_SPEC_V1.0.md', import.meta.url), 'utf8');
    const approved = specification.replaceAll('\r\n', '\n').match(/```sql\n([\s\S]+?)\n```/)?.[1];
    assert(approved, 'Missing L-028 reference DDL');
    const actual = readFileSync(join(dir, inbox), 'utf8').replaceAll('\r\n', '\n').trimEnd();
    assert.equal(actual, approved, 'DB-06 differs from L-028 reference DDL');
    files.push(inbox);
  }
  return { ...versions[version], files };
}
