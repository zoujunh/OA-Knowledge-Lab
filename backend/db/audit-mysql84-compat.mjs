import assert from 'node:assert/strict';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

import { migrationVersion } from './migration-version.mjs';

const dir = fileURLToPath(new URL('migrations', import.meta.url));
const { files, keys, checks } = migrationVersion(dir, process.argv[2]);

// Auxiliary static scan only; NOT a full MySQL SQL parser.
// Reserved words source: MySQL 8.4 Reference Manual §11.3 & live MySQL 8.4.13 INFORMATION_SCHEMA.KEYWORDS (RESERVED=1, 262 words).
const RESERVED_WORDS_SOURCE = 'MySQL 8.4.13 INFORMATION_SCHEMA.KEYWORDS (RESERVED=1, 262 words; cross-checked against MySQL84Lab)';
const DISCLAIMER = 'Auxiliary static regex scan only; NOT a full MySQL SQL parser.';
const MYSQL84_RESERVED = new Set([
  'ACCESSIBLE','ADD','ALL','ALTER','ANALYZE','AND','AS','ASC','ASENSITIVE','BEFORE','BETWEEN','BIGINT','BINARY','BLOB','BOTH','BY','CALL','CASCADE','CASE','CHANGE','CHAR','CHARACTER','CHECK','COLLATE','COLUMN','CONDITION','CONSTRAINT','CONTINUE','CONVERT','CREATE','CROSS','CUBE','CUME_DIST','CURRENT_DATE','CURRENT_TIME','CURRENT_TIMESTAMP','CURRENT_USER','CURSOR','DATABASE','DATABASES','DAY_HOUR','DAY_MICROSECOND','DAY_MINUTE','DAY_SECOND','DEC','DECIMAL','DECLARE','DEFAULT','DELAYED','DELETE','DENSE_RANK','DESC','DESCRIBE','DETERMINISTIC','DISTINCT','DISTINCTROW','DIV','DOUBLE','DROP','DUAL','EACH','ELSE','ELSEIF','EMPTY','ENCLOSED','ESCAPED','EXCEPT','EXISTS','EXIT','EXPLAIN','FALSE','FETCH','FIRST_VALUE','FLOAT','FLOAT4','FLOAT8','FOR','FORCE','FOREIGN','FROM','FULLTEXT','FUNCTION','GENERATED','GET','GRANT','GROUP','GROUPING','GROUPS','HAVING','HIGH_PRIORITY','HOUR_MICROSECOND','HOUR_MINUTE','HOUR_SECOND','IF','IGNORE','IN','INDEX','INFILE','INNER','INOUT','INSENSITIVE','INSERT','INT','INT1','INT2','INT3','INT4','INT8','INTEGER','INTERSECT','INTERVAL','INTO','IO_AFTER_GTIDS','IO_BEFORE_GTIDS','IS','ITERATE','JOIN','JSON_TABLE','KEY','KEYS','KILL','LAG','LAST_VALUE','LATERAL','LEAD','LEADING','LEAVE','LEFT','LIKE','LIMIT','LINEAR','LINES','LOAD','LOCALTIME','LOCALTIMESTAMP','LOCK','LONG','LONGBLOB','LONGTEXT','LOOP','LOW_PRIORITY','MATCH','MAXVALUE','MEDIUMBLOB','MEDIUMINT','MEDIUMTEXT','MIDDLEINT','MINUTE_MICROSECOND','MINUTE_SECOND','MOD','MODIFIES','NATURAL','NOT','NO_WRITE_TO_BINLOG','NTH_VALUE','NTILE','NULL','NUMERIC','OF','ON','OPTIMIZE','OPTIMIZER_COSTS','OPTION','OPTIONALLY','OR','ORDER','OUT','OUTER','OUTFILE','OVER','PARTITION','PERCENT_RANK','PRECISION','PRIMARY','PROCEDURE','PURGE','QUALIFY','RANGE','RANK','READ','READS','READ_WRITE','REAL','RECURSIVE','REFERENCES','REGEXP','RELEASE','RENAME','REPEAT','REPLACE','REQUIRE','RESIGNAL','RESTRICT','RETURN','REVOKE','RIGHT','RLIKE','ROW','ROWS','ROW_NUMBER','SCHEMA','SCHEMAS','SECOND_MICROSECOND','SELECT','SENSITIVE','SEPARATOR','SET','SHOW','SIGNAL','SMALLINT','SPATIAL','SPECIFIC','SQL','SQLEXCEPTION','SQLSTATE','SQLWARNING','SQL_BIG_RESULT','SQL_CALC_FOUND_ROWS','SQL_SMALL_RESULT','SSL','STARTING','STORED','STRAIGHT_JOIN','SYSTEM','TABLE','TABLESAMPLE','TERMINATED','THEN','TINYBLOB','TINYINT','TINYTEXT','TO','TRAILING','TRIGGER','TRUE','UNDO','UNION','UNIQUE','UNLOCK','UNSIGNED','UPDATE','USAGE','USE','USING','UTC_DATE','UTC_TIME','UTC_TIMESTAMP','VALUES','VARBINARY','VARCHAR','VARCHARACTER','VARYING','VIRTUAL','WHEN','WHERE','WHILE','WINDOW','WITH','WRITE','XOR','YEAR_MONTH','ZEROFILL'
]);
const SQL_KEYWORDS = new Set(['AND','OR','NOT','IN','IS','NULL','CASE','WHEN','THEN','ELSE','END','TRUE','FALSE','BETWEEN','LIKE','REGEXP','RLIKE','DIV','MOD','XOR']);

let checkCount = 0, genCount = 0, keyCount = 0, pkCount = 0, ukCount = 0, ixCount = 0, fkCount = 0;
let maxIndexBytes = 0, maxIndexInfo = '';
const unquotedReservedInExpr = [];
const colTypes = new Map();

function colByteLen(def, context) {
  let m;
  if ((m = def.match(/VARCHAR\((\d+)\)\s+CHARACTER SET ascii/i))) return Number(m[1]);
  if ((m = def.match(/CHAR\((\d+)\)\s+CHARACTER SET ascii/i))) return Number(m[1]);
  if ((m = def.match(/VARCHAR\((\d+)\)/i))) return Number(m[1]) * 4;
  if ((m = def.match(/CHAR\((\d+)\)/i))) return Number(m[1]) * 4;
  if (/BIGINT/i.test(def)) return 8;
  if (/TINYINT/i.test(def)) return 1;
  if (/DATETIME\(6\)/i.test(def)) return 8;
  if (/\bDATE\b/i.test(def)) return 3;
  if (/DOUBLE/i.test(def)) return 8;
  if (/(LONGTEXT|MEDIUMTEXT|TEXT|LONGBLOB|MEDIUMBLOB|BLOB|JSON)\b/i.test(def)) return null;
  throw new Error(`Unrecognized column type for byte-length calculation at ${context}: ${def}`);
}

for (const f of files) {
  const lines = fs.readFileSync(path.join(dir, f), 'utf8').split(/\r?\n/);
  let curTable = null;
  for (let i = 0; i < lines.length; i++) {
    const line = lines[i];
    const mTable = line.match(/^CREATE TABLE `([^`]+)`/);
    if (mTable) { curTable = mTable[1]; continue; }
    const mCol = line.match(/^\s+`([^`]+)`\s+(.*)$/);
    if (mCol && curTable) {
      colTypes.set(curTable + '.' + mCol[1], { def: mCol[2], bytes: colByteLen(mCol[2], `${f}:${i + 1} ${curTable}.${mCol[1]}`) });
      const mGen = mCol[2].match(/GENERATED ALWAYS AS \((.+)\) (STORED|VIRTUAL)/);
      if (mGen) {
        genCount++;
        const expr = mGen[1].replace(/'[^']*'/g, '').replace(/`[^`]+`/g, '');
        for (const tok of expr.matchAll(/\b([A-Za-z_][A-Za-z0-9_]*)\b/g)) {
          if (!/^\d+$/.test(tok[1]) && MYSQL84_RESERVED.has(tok[1].toUpperCase()) && !SQL_KEYWORDS.has(tok[1].toUpperCase())) {
            unquotedReservedInExpr.push({ file: f, line: i + 1, table: curTable, kind: 'GENERATED', token: tok[1] });
          }
        }
      }
      continue;
    }
    const mCk = line.match(/^\s+CONSTRAINT\s+([^\s]+)\s+CHECK\s+\((.+)\)\s*,?\s*$/);
    if (mCk && curTable) {
      checkCount++;
      const expr = mCk[2].replace(/'[^']*'/g, '').replace(/`[^`]+`/g, '');
      for (const tok of expr.matchAll(/\b([A-Za-z_][A-Za-z0-9_]*)\b/g)) {
        if (!/^\d+$/.test(tok[1]) && MYSQL84_RESERVED.has(tok[1].toUpperCase()) && !SQL_KEYWORDS.has(tok[1].toUpperCase())) {
          unquotedReservedInExpr.push({ file: f, line: i + 1, table: curTable, kind: 'CHECK', token: tok[1] });
        }
      }
      continue;
    }
    const mKey = line.match(/^\s+(PRIMARY KEY|UNIQUE KEY|KEY)\s+(?:([^\s(]+)\s+)?\(([^)]+)\)/);
    if (mKey && curTable) {
      keyCount++;
      if (mKey[1] === 'PRIMARY KEY') pkCount++;
      else if (mKey[1] === 'UNIQUE KEY') ukCount++;
      else ixCount++;
      const cols = [...mKey[3].matchAll(/`([^`]+)`/g)].map(m => m[1]);
      assert(cols.length > 0, `Unable to parse index columns at ${f}:${i + 1} ${curTable}: ${line}`);
      const totalBytes = cols.reduce((acc, c) => {
        const info = colTypes.get(curTable + '.' + c);
        assert(info && Number.isInteger(info.bytes) && info.bytes > 0, `Unknown or unindexable column byte length for ${curTable}.${c} at ${f}:${i + 1}`);
        return acc + info.bytes;
      }, 0);
      if (totalBytes > maxIndexBytes) {
        maxIndexBytes = totalBytes;
        maxIndexInfo = `${f}:${i + 1} ${curTable} (${cols.join(',')}) = ${totalBytes} bytes`;
      }
      continue;
    }
    if (/^ALTER TABLE .* ADD CONSTRAINT/.test(line)) fkCount++;
  }
}

assert.equal(checkCount, checks, 'CHECK count');
assert.equal(genCount, 4, 'Expected 4 generated columns');
assert.equal(keyCount, keys, 'Explicit key count');
assert.equal(fkCount, 129, 'Expected 129 foreign keys');
assert.equal(unquotedReservedInExpr.length, 0, 'Unquoted reserved words found in expressions');
assert(maxIndexBytes > 0 && maxIndexBytes <= 3072, `Max index bytes ${maxIndexBytes} out of bounds (1..3072)`);

console.log(JSON.stringify({
  disclaimer: DISCLAIMER,
  reservedWordsSource: RESERVED_WORDS_SOURCE,
  checkCount, genCount, keyCount, pkCount, ukCount, ixCount, fkCount,
  maxIndexBytes, maxIndexInfo, unquotedReservedInExpr
}, null, 2));
