import assert from 'node:assert/strict';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath, pathToFileURL } from 'node:url';

import { migrationVersion } from './migration-version.mjs';

const defaultMigrationsDir = fileURLToPath(new URL('migrations', import.meta.url));

function parseExpectedColumn(cName, def) {
  const isGen = /GENERATED ALWAYS AS \((.+)\) STORED$/.test(def);
  const genMatch = def.match(/GENERATED ALWAYS AS \((.+)\) STORED$/);
  const isNull = /\bNULL DEFAULT NULL\b/.test(def) || isGen ? 'YES' : 'NO';

  let colType;
  let charset = null;
  let collation = null;

  if (/^VARCHAR\((\d+)\)\s+CHARACTER SET ascii COLLATE ascii_bin/i.test(def)) {
    colType = `varchar(${RegExp.$1})`;
    charset = 'ascii';
    collation = 'ascii_bin';
  } else if (/^CHAR\((\d+)\)\s+CHARACTER SET ascii COLLATE ascii_bin/i.test(def)) {
    colType = `char(${RegExp.$1})`;
    charset = 'ascii';
    collation = 'ascii_bin';
  } else if (/^VARCHAR\((\d+)\)/i.test(def)) {
    colType = `varchar(${RegExp.$1})`;
    charset = 'utf8mb4';
    collation = 'utf8mb4_0900_bin';
  } else if (/^CHAR\((\d+)\)/i.test(def)) {
    colType = `char(${RegExp.$1})`;
    charset = 'utf8mb4';
    collation = 'utf8mb4_0900_bin';
  } else if (/^BIGINT UNSIGNED/i.test(def)) {
    colType = 'bigint unsigned';
  } else if (/^TINYINT UNSIGNED/i.test(def)) {
    colType = 'tinyint unsigned';
  } else if (/^DATETIME\(6\)/i.test(def)) {
    colType = 'datetime(6)';
  } else if (/^DATE\b/i.test(def)) {
    colType = 'date';
  } else if (/^DOUBLE\b/i.test(def)) {
    colType = 'double';
  } else if (/^MEDIUMBLOB\b/i.test(def)) {
    colType = 'mediumblob';
  } else if (/^LONGBLOB\b/i.test(def)) {
    colType = 'longblob';
  } else if (/^MEDIUMTEXT\b/i.test(def)) {
    colType = 'mediumtext';
    charset = 'utf8mb4';
    collation = 'utf8mb4_0900_bin';
  } else if (/^LONGTEXT\b/i.test(def)) {
    colType = 'longtext';
    charset = 'utf8mb4';
    collation = 'utf8mb4_0900_bin';
  } else if (/^JSON\b/i.test(def)) {
    colType = 'json';
  } else {
    throw new Error(`Unrecognized SQL column definition for ${cName}: ${def}`);
  }

  let defaultVal = null;
  if (!isGen && !/\bNULL DEFAULT NULL\b/.test(def)) {
    const mDef = def.match(/\bDEFAULT\s+(.+)$/i);
    if (mDef) {
      const raw = mDef[1].trim();
      defaultVal = raw.startsWith("'") && raw.endsWith("'") ? raw.slice(1, -1) : raw;
    }
  }

  return {
    cName,
    colType,
    isNull,
    defaultVal,
    charset,
    collation,
    isGen,
    genExpr: genMatch ? genMatch[1] : null,
  };
}

/**
 * Controlled SQL expression AST normalizer for MySQL 8.4 CHECK_CLAUSE and GENERATION_EXPRESSION.
 * Parses operators, literals, identifiers, IN lists, BETWEEN, CASE/WHEN, IS [NOT] NULL, and function calls
 * into a canonical parenthesized AST string so only redundant grouping parentheses and MySQL charset
 * introducers (_ascii/_utf8mb4) are normalized; all operators, literals, and backticked anomalies are preserved.
 */
function canonicalizeExpr(expr) {
  let s = String(expr).replaceAll("\\'", "'");
  const tokens = [];
  const re = /\s+|('(?:[^'\\]|\\.)*')|(`[^`]*`)|(<>|<=|>=|!=|[()=,<>+\-*\/])|([A-Za-z_][A-Za-z0-9_]*)|([0-9]+)/g;
  let lastIndex = 0;
  for (const m of s.matchAll(re)) {
    if (m.index !== lastIndex) {
      throw new Error(`Unexpected character(s) in SQL expression at pos ${lastIndex}: ${s.slice(lastIndex, m.index)}`);
    }
    lastIndex = m.index + m[0].length;
    if (m[0].trim() === '') continue;
    if (m[1]) {
      // Strip preceding MySQL charset introducer (_ascii / _utf8mb4) if immediately before string literal
      if (tokens.length > 0 && /^_(ascii|utf8mb4)$/i.test(tokens[tokens.length - 1].v) && tokens[tokens.length - 1].t === 'id') {
        tokens.pop();
      }
      tokens.push({ t: 'str', v: m[1] });
    } else if (m[2]) {
      const inner = m[2].slice(1, -1);
      tokens.push({ t: 'id', v: /^[a-z0-9_]+$/i.test(inner) ? inner : m[2] });
    } else if (m[3]) {
      tokens.push({ t: 'op', v: m[3] });
    } else if (m[4]) {
      const upper = m[4].toUpperCase();
      if (['AND','OR','NOT','IN','IS','NULL','BETWEEN','CASE','WHEN','THEN','ELSE','END'].includes(upper)) {
        tokens.push({ t: 'kw', v: upper });
      } else {
        tokens.push({ t: 'id', v: m[4].toLowerCase() });
      }
    } else if (m[5]) {
      tokens.push({ t: 'num', v: m[5] });
    }
  }
  if (lastIndex !== s.length) {
    throw new Error(`Unexpected trailing character(s) in SQL expression at pos ${lastIndex}: ${s.slice(lastIndex)}`);
  }

  let pos = 0;
  const peek = () => tokens[pos];
  const eat = (t, v) => {
    const cur = tokens[pos];
    if (cur && cur.t === t && (v === undefined || cur.v === v)) { pos++; return cur; }
    return null;
  };
  const parseOr = () => {
    let left = parseAnd();
    while (eat('kw', 'OR')) left = `(${left} OR ${parseAnd()})`;
    return left;
  };
  const parseAnd = () => {
    let left = parseNot();
    while (eat('kw', 'AND')) left = `(${left} AND ${parseNot()})`;
    return left;
  };
  const parseNot = () => eat('kw', 'NOT') ? `(NOT ${parseNot()})` : parseCmp();
  const parseCmp = () => {
    let left = parseAdd();
    while (true) {
      if (eat('kw', 'IS')) {
        const neg = eat('kw', 'NOT') ? ' NOT' : '';
        eat('kw', 'NULL');
        left = `(${left} IS${neg} NULL)`;
      } else if (peek()?.t === 'kw' && peek().v === 'NOT' && tokens[pos + 1]?.t === 'kw' && tokens[pos + 1]?.v === 'IN') {
        pos += 2;
        eat('op', '(');
        const items = [];
        do { items.push(parseOr()); } while (eat('op', ','));
        eat('op', ')');
        left = `(${left} NOT IN (${items.join(',')}))`;
      } else if (eat('kw', 'IN')) {
        eat('op', '(');
        const items = [];
        do { items.push(parseOr()); } while (eat('op', ','));
        eat('op', ')');
        left = `(${left} IN (${items.join(',')}))`;
      } else if (eat('kw', 'BETWEEN')) {
        const lo = parseAdd();
        eat('kw', 'AND');
        const hi = parseAdd();
        left = `(${left} BETWEEN ${lo} AND ${hi})`;
      } else if (peek()?.t === 'op' && ['=','<>','!=','<','<=','>','>='].includes(peek().v)) {
        const op = tokens[pos++].v;
        left = `(${left} ${op} ${parseAdd()})`;
      } else {
        break;
      }
    }
    return left;
  };
  const parseAdd = () => {
    let left = parsePrimary();
    while (peek()?.t === 'op' && ['+','-'].includes(peek().v)) {
      const op = tokens[pos++].v;
      left = `(${left} ${op} ${parsePrimary()})`;
    }
    return left;
  };
  const parsePrimary = () => {
    if (eat('op', '(')) {
      const inner = parseOr();
      eat('op', ')');
      return inner;
    }
    if (eat('kw', 'CASE')) {
      const branches = [];
      while (eat('kw', 'WHEN')) {
        const cond = parseOr();
        eat('kw', 'THEN');
        branches.push(`WHEN ${cond} THEN ${parseOr()}`);
      }
      const els = eat('kw', 'ELSE') ? ` ELSE ${parseOr()}` : '';
      eat('kw', 'END');
      return `(CASE ${branches.join(' ')}${els} END)`;
    }
    const cur = tokens[pos++];
    if (!cur) return '';
    if (cur.t === 'id' && eat('op', '(')) {
      const args = [];
      if (!eat('op', ')')) {
        do { args.push(parseOr()); } while (eat('op', ','));
        eat('op', ')');
      }
      return `${cur.v}(${args.join(',')})`;
    }
    return cur.v;
  };
  const ast = parseOr();
  assert.equal(pos, tokens.length, `Unconsumed tokens in expression: ${expr}`);
  return ast;
}

export function reconcilePhysicalDictionary(dict, migrationsDir = defaultMigrationsDir, version = 'history63') {
  const { files, tables, checks } = migrationVersion(migrationsDir, version);

  const expectedTables = new Map();
  const expectedExplicitKeys = new Map();
  const expectedFks = new Map();
  const expectedChecks = new Map();
  let expectedGenCount = 0;

  for (const f of files) {
    const sql = fs.readFileSync(path.join(migrationsDir, f), 'utf8').replaceAll('\r\n', '\n');
    for (const m of sql.matchAll(/^CREATE TABLE `([^`]+)` \(\n([\s\S]*?)^\) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;$/gm)) {
      const [, tName, body] = m;
      const cols = [];
      const rows = body.split('\n').map((s) => s.trim().replace(/,$/, '')).filter(Boolean);
      for (const r of rows) {
        if (r.startsWith('`')) {
          const [, cName, def] = r.match(/^`([^`]+)` (.*)$/);
          const parsed = parseExpectedColumn(cName, def);
          if (parsed.isGen) expectedGenCount++;
          cols.push(parsed);
        } else if (r.startsWith('PRIMARY KEY')) {
          const c = [...r.matchAll(/`([^`]+)`/g)].map((x) => x[1]);
          expectedExplicitKeys.set(`${tName}.PRIMARY`, { table: tName, name: 'PRIMARY', nonUnique: '0', cols: c });
        } else if (r.startsWith('UNIQUE KEY')) {
          const [, kName, kCols] = r.match(/^UNIQUE KEY ([^\s(]+) \(([^)]+)\)$/);
          const c = [...kCols.matchAll(/`([^`]+)`/g)].map((x) => x[1]);
          expectedExplicitKeys.set(`${tName}.${kName}`, { table: tName, name: kName, nonUnique: '0', cols: c });
        } else if (r.startsWith('KEY')) {
          const [, kName, kCols] = r.match(/^KEY ([^\s(]+) \(([^)]+)\)$/);
          const c = [...kCols.matchAll(/`([^`]+)`/g)].map((x) => x[1]);
          expectedExplicitKeys.set(`${tName}.${kName}`, { table: tName, name: kName, nonUnique: '1', cols: c });
        } else if (r.startsWith('CONSTRAINT')) {
          const [, ckName, expr] = r.match(/^CONSTRAINT (ck_\d+_\d+) CHECK \((.+)\)$/);
          expectedChecks.set(`${tName}.${ckName}`, expr);
        }
      }
      expectedTables.set(tName, cols);
    }
    for (const m of sql.matchAll(/^ALTER TABLE `([^`]+)` ADD CONSTRAINT (fk_\d+_\d+) FOREIGN KEY \(([^)]+)\) REFERENCES `([^`]+)` \(([^)]+)\) ON DELETE RESTRICT ON UPDATE RESTRICT;$/gm)) {
      const [, tName, fkName, cCols, refTable, rCols] = m;
      expectedFks.set(`${tName}.${fkName}`, {
        table: tName,
        name: fkName,
        childCols: [...cCols.matchAll(/`([^`]+)`/g)].map((x) => x[1]),
        refTable,
        refCols: [...rCols.matchAll(/`([^`]+)`/g)].map((x) => x[1]),
      });
    }
  }

  const diffs = [];

  // 1. WP-02 physical parameters
  assert(Array.isArray(dict.fingerprint) && dict.fingerprint.length === 1, 'Missing fingerprint');
  const fp = dict.fingerprint[0];
  const targetSchema = fp.db;
  if (!targetSchema) diffs.push('Missing DATABASE() in fingerprint');
  if (Number(fp.innodb_page_size) !== 16384) diffs.push(`innodb_page_size mismatch: ${fp.innodb_page_size}`);
  if (fp.transaction_isolation !== 'REPEATABLE-READ') diffs.push(`transaction_isolation mismatch: ${fp.transaction_isolation}`);
  if (fp.fk_global !== '1' || fp.fk_session !== '1') diffs.push(`FOREIGN_KEY_CHECKS not 1: global=${fp.fk_global} session=${fp.fk_session}`);
  for (const reqMode of ['ONLY_FULL_GROUP_BY', 'STRICT_TRANS_TABLES', 'NO_ZERO_IN_DATE', 'NO_ZERO_DATE', 'ERROR_FOR_DIVISION_BY_ZERO']) {
    if (!String(fp.sql_mode || '').split(',').includes(reqMode)) diffs.push(`Missing SQL mode: ${reqMode}`);
  }
  if (Number(fp.max_allowed_packet) < 67108864) diffs.push(`max_allowed_packet < 64MiB: ${fp.max_allowed_packet}`);
  if (!fp.time_zone) diffs.push('Missing time_zone in fingerprint');
  if (fp.charset_server !== 'utf8mb4') diffs.push(`charset_server mismatch: ${fp.charset_server}`);
  if (fp.charset_connection !== 'utf8mb4') diffs.push(`charset_connection mismatch: ${fp.charset_connection}`);
  if (!fp.collation_server || !fp.collation_connection) diffs.push('Missing server/connection collation in fingerprint');

  // 2. 63 tables
  if (dict.tables.length !== tables) diffs.push(`Table count mismatch: ${dict.tables.length} != ${tables}`);
  for (const t of dict.tables) {
    if (!expectedTables.has(t.TABLE_NAME)) diffs.push(`Unexpected table: ${t.TABLE_NAME}`);
    if (t.ENGINE !== 'InnoDB') diffs.push(`Non-InnoDB table: ${t.TABLE_NAME} (${t.ENGINE})`);
    if (t.ROW_FORMAT !== 'Dynamic') diffs.push(`Non-Dynamic row format: ${t.TABLE_NAME} (${t.ROW_FORMAT})`);
    if (t.TABLE_COLLATION !== 'utf8mb4_0900_bin') diffs.push(`Wrong table collation: ${t.TABLE_NAME} (${t.TABLE_COLLATION})`);
  }
  const actualTableSet = new Set(dict.tables.map((t) => t.TABLE_NAME));
  for (const expT of expectedTables.keys()) {
    if (!actualTableSet.has(expT)) diffs.push(`Missing table: ${expT}`);
  }

  // 3. 604 columns: name, ordinal, COLUMN_TYPE, IS_NULLABLE, COLUMN_DEFAULT, charset, collation, STORED generated
  const actualColsByTable = new Map();
  let actualGenCount = 0;
  for (const c of dict.columns) {
    if (!actualColsByTable.has(c.TABLE_NAME)) actualColsByTable.set(c.TABLE_NAME, []);
    actualColsByTable.get(c.TABLE_NAME).push(c);
    if (String(c.EXTRA).includes('STORED GENERATED')) actualGenCount++;
  }
  if (actualGenCount !== expectedGenCount) diffs.push(`STORED generated column count mismatch: ${actualGenCount} != ${expectedGenCount}`);

  for (const [tName, expCols] of expectedTables) {
    const actCols = actualColsByTable.get(tName) ?? [];
    if (actCols.length !== expCols.length) {
      diffs.push(`Column count mismatch on ${tName}: actual=${actCols.length} expected=${expCols.length}`);
      continue;
    }
    for (let i = 0; i < expCols.length; i++) {
      const e = expCols[i], a = actCols[i];
      if (Number(a.ORDINAL_POSITION) !== i + 1) diffs.push(`Ordinal mismatch ${tName}.${e.cName}: ${a.ORDINAL_POSITION} != ${i + 1}`);
      if (a.COLUMN_NAME !== e.cName) diffs.push(`Column name mismatch ${tName}[${i}]: ${a.COLUMN_NAME} != ${e.cName}`);
      if (a.COLUMN_TYPE !== e.colType) diffs.push(`COLUMN_TYPE mismatch ${tName}.${e.cName}: ${a.COLUMN_TYPE} != ${e.colType}`);
      if (a.IS_NULLABLE !== e.isNull) diffs.push(`IS_NULLABLE mismatch ${tName}.${e.cName}: ${a.IS_NULLABLE} != ${e.isNull}`);
      const actDef = a.COLUMN_DEFAULT ?? null;
      if (actDef !== e.defaultVal) diffs.push(`COLUMN_DEFAULT mismatch ${tName}.${e.cName}: ${actDef} != ${e.defaultVal}`);
      if ((a.CHARACTER_SET_NAME ?? null) !== e.charset) diffs.push(`CHARACTER_SET_NAME mismatch ${tName}.${e.cName}: ${a.CHARACTER_SET_NAME} != ${e.charset}`);
      if ((a.COLLATION_NAME ?? null) !== e.collation) diffs.push(`COLLATION_NAME mismatch ${tName}.${e.cName}: ${a.COLLATION_NAME} != ${e.collation}`);
      if (e.isGen) {
        if (!String(a.EXTRA).includes('STORED GENERATED')) diffs.push(`Missing STORED GENERATED on ${tName}.${e.cName}`);
        if (canonicalizeExpr(a.GENERATION_EXPRESSION) !== canonicalizeExpr(e.genExpr)) {
          diffs.push(`GENERATION_EXPRESSION mismatch ${tName}.${e.cName}: ${a.GENERATION_EXPRESSION} != ${e.genExpr}`);
        }
      } else if (String(a.EXTRA).includes('GENERATED')) {
        diffs.push(`Unexpected GENERATED column ${tName}.${e.cName}`);
      }
    }
  }

  // 4. 173 explicit keys + 85 auto FK supporting indexes
  const actualIndexesGrouped = new Map();
  for (const idx of dict.indexes) {
    const key = `${idx.TABLE_NAME}.${idx.INDEX_NAME}`;
    if (!actualIndexesGrouped.has(key)) {
      actualIndexesGrouped.set(key, { table: idx.TABLE_NAME, name: idx.INDEX_NAME, nonUnique: idx.NON_UNIQUE, cols: [], subParts: [], indexTypes: new Set() });
    }
    const g = actualIndexesGrouped.get(key);
    g.cols.push(idx.COLUMN_NAME);
    g.subParts.push(idx.SUB_PART ?? null);
    g.indexTypes.add(idx.INDEX_TYPE);
  }

  for (const [k, expIdx] of expectedExplicitKeys) {
    const actIdx = actualIndexesGrouped.get(k);
    if (!actIdx) {
      diffs.push(`Missing explicit index: ${k}`);
      continue;
    }
    if (actIdx.nonUnique !== expIdx.nonUnique) diffs.push(`Index uniqueness mismatch on ${k}: ${actIdx.nonUnique} != ${expIdx.nonUnique}`);
    if (actIdx.cols.join(',') !== expIdx.cols.join(',')) diffs.push(`Index columns mismatch on ${k}: ${actIdx.cols.join(',')} != ${expIdx.cols.join(',')}`);
    if (actIdx.subParts.some((sp) => sp !== null)) diffs.push(`Unexpected SUB_PART on explicit index ${k}: ${actIdx.subParts.join(',')}`);
    if (actIdx.indexTypes.size !== 1 || !actIdx.indexTypes.has('BTREE')) diffs.push(`Unexpected INDEX_TYPE on ${k}: ${[...actIdx.indexTypes].join(',')}`);
  }

  const autoFkSupportIndexes = [];
  for (const [k, actIdx] of actualIndexesGrouped) {
    if (!expectedExplicitKeys.has(k)) {
      const expFk = expectedFks.get(k);
      if (expFk) {
        if (actIdx.cols.join(',') !== expFk.childCols.join(',')) {
          diffs.push(`Auto FK support index column order mismatch on ${k}: ${actIdx.cols.join(',')} != ${expFk.childCols.join(',')}`);
        }
        if (actIdx.subParts.some((sp) => sp !== null)) diffs.push(`Unexpected SUB_PART on auto FK index ${k}`);
        if (actIdx.indexTypes.size !== 1 || !actIdx.indexTypes.has('BTREE')) diffs.push(`Unexpected INDEX_TYPE on auto FK index ${k}`);
        autoFkSupportIndexes.push({ key: k, cols: actIdx.cols });
      } else {
        diffs.push(`Unexpected non-FK index: ${k}`);
      }
    }
  }

  // 5. 129 FKs (59 composite) + real parent PK/UK uniqueness
  const actualFksGrouped = new Map();
  for (const fk of dict.foreignKeys) {
    const key = `${fk.TABLE_NAME}.${fk.CONSTRAINT_NAME}`;
    if (!actualFksGrouped.has(key)) {
      actualFksGrouped.set(key, {
        table: fk.TABLE_NAME,
        name: fk.CONSTRAINT_NAME,
        constraintSchema: fk.CONSTRAINT_SCHEMA,
        refSchema: fk.REFERENCED_TABLE_SCHEMA,
        refTable: fk.REFERENCED_TABLE_NAME,
        childCols: [],
        refCols: [],
        updateRule: fk.UPDATE_RULE,
        deleteRule: fk.DELETE_RULE,
        uniqueSchema: fk.UNIQUE_CONSTRAINT_SCHEMA,
        uniqueConstraintName: fk.UNIQUE_CONSTRAINT_NAME,
      });
    }
    const g = actualFksGrouped.get(key);
    g.childCols.push(fk.COLUMN_NAME);
    g.refCols.push(fk.REFERENCED_COLUMN_NAME);
  }

  if (actualFksGrouped.size !== 129) diffs.push(`FK count mismatch: ${actualFksGrouped.size} != 129`);
  let compositeFkCount = 0;
  for (const [k, expFk] of expectedFks) {
    const actFk = actualFksGrouped.get(k);
    if (!actFk) {
      diffs.push(`Missing FK: ${k}`);
      continue;
    }
    if (expFk.childCols.length > 1) compositeFkCount++;
    if (actFk.constraintSchema !== targetSchema) diffs.push(`FK constraintSchema mismatch on ${k}: ${actFk.constraintSchema}`);
    if (actFk.refSchema !== targetSchema) diffs.push(`FK referencedTableSchema mismatch on ${k}: ${actFk.refSchema}`);
    if (actFk.uniqueSchema !== targetSchema) diffs.push(`FK uniqueConstraintSchema mismatch on ${k}: ${actFk.uniqueSchema}`);
    if (actFk.refTable !== expFk.refTable) diffs.push(`FK refTable mismatch on ${k}: ${actFk.refTable} != ${expFk.refTable}`);
    if (actFk.childCols.join(',') !== expFk.childCols.join(',')) diffs.push(`FK childCols mismatch on ${k}`);
    if (actFk.refCols.join(',') !== expFk.refCols.join(',')) diffs.push(`FK refCols mismatch on ${k}`);
    if (actFk.updateRule !== 'RESTRICT' || actFk.deleteRule !== 'RESTRICT') diffs.push(`FK rule not RESTRICT on ${k}`);

    // Verify parent key actually resolves to a real unique index (NON_UNIQUE === '0') with exact ordered columns
    const parentKey = actualIndexesGrouped.get(`${actFk.refTable}.${actFk.uniqueConstraintName}`);
    if (!parentKey || parentKey.nonUnique !== '0' || parentKey.cols.join(',') !== actFk.refCols.join(',')) {
      diffs.push(`FK parent key invalid/non-unique on ${k}: ${actFk.refTable}.${actFk.uniqueConstraintName}`);
    }
  }
  for (const k of actualFksGrouped.keys()) {
    if (!expectedFks.has(k)) diffs.push(`Unexpected FK: ${k}`);
  }
  if (compositeFkCount !== 59) diffs.push(`Composite FK count mismatch: ${compositeFkCount} != 59`);

  // 6. 220 CHECKs + expressions + ENFORCED='YES'
  if (dict.checks.length !== checks) diffs.push(`CHECK count mismatch: ${dict.checks.length} != ${checks}`);
  const actualCheckKeys = new Set();
  for (const ck of dict.checks) {
    const k = `${ck.TABLE_NAME}.${ck.CONSTRAINT_NAME}`;
    actualCheckKeys.add(k);
    const expExpr = expectedChecks.get(k);
    if (!expExpr) {
      diffs.push(`Unexpected CHECK: ${k}`);
      continue;
    }
    if (ck.ENFORCED !== 'YES') diffs.push(`Unenforced CHECK: ${k}`);
    if (canonicalizeExpr(ck.CHECK_CLAUSE) !== canonicalizeExpr(expExpr)) {
      diffs.push(`CHECK_CLAUSE mismatch on ${k}: ${ck.CHECK_CLAUSE} != ${expExpr}`);
    }
  }
  for (const k of expectedChecks.keys()) {
    if (!actualCheckKeys.has(k)) diffs.push(`Missing CHECK: ${k}`);
  }

  return {
    schema: targetSchema,
    mysqlVersion: fp.version,
    innodbPageSize: Number(fp.innodb_page_size),
    sqlMode: fp.sql_mode,
    tableCount: dict.tables.length,
    columnCount: dict.columns.length,
    explicitKeyCount: expectedExplicitKeys.size,
    autoFkSupportIndexCount: autoFkSupportIndexes.length,
    totalPhysicalIndexes: actualIndexesGrouped.size,
    fkCount: actualFksGrouped.size,
    compositeFkCount,
    checkCount: dict.checks.length,
    storedGeneratedCount: actualGenCount,
    diffs,
  };
}

if (process.argv[1] && import.meta.url === pathToFileURL(path.resolve(process.argv[1])).href) {
  const args = process.argv.slice(2);
  const version = args[0]?.startsWith('--') ? args.shift().slice(2) : 'history63';
  const [dictPath, outPath] = args;
  assert(dictPath, 'Usage: node reconcile-physical-dictionary.mjs [--history63|--inbox64] <PHYSICAL_DICTIONARY.json> [OUT.json]');
  const dict = JSON.parse(fs.readFileSync(dictPath, 'utf8'));
  const result = reconcilePhysicalDictionary(dict, undefined, version);
  if (outPath) fs.writeFileSync(outPath, JSON.stringify(result, null, 2), 'utf8');
  console.log(JSON.stringify(result, null, 2));
  assert.equal(result.diffs.length, 0, `Dictionary reconciliation failed with ${result.diffs.length} diff(s)`);
}
