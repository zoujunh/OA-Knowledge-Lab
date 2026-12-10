// Run with the approved Node runtime. Arguments identify the verified reference artifacts.
import { spawnSync } from 'node:child_process';
import { createHash } from 'node:crypto';
import { writeFileSync } from 'node:fs';
import { pathToFileURL } from 'node:url';

const [nodeModule, python, pythonSource, output] = process.argv.slice(2);
if (!output) {
  throw new Error('Expected canonicalize module, Python executable, Python reference src, and output TSV path');
}
if (process.versions.node !== '24.24.0') throw new Error('Use the L-031 Node.js 24.24.0 runtime');
const { default: canonicalize } = await import(pathToFileURL(nodeModule).href);
const mask = (1n << 64n) - 1n;
const view = new DataView(new ArrayBuffer(8));
const samples = new Set();

function add(finiteBits) {
  if (((finiteBits >> 52n) & 0x7ffn) !== 0x7ffn) samples.add(finiteBits);
}

function neighbors(bits) {
  for (const delta of [-1n, 0n, 1n]) {
    const sample = bits + delta;
    if (sample >= 0n && sample < (1n << 63n)) {
      add(sample);
      add(sample | (1n << 63n));
    }
  }
}

for (let exponent = 0n; exponent < 2047n; exponent++) neighbors(exponent << 52n);
for (let exponent = -323; exponent <= 308; exponent++) {
  view.setFloat64(0, Number(`1e${exponent}`));
  neighbors(view.getBigUint64(0));
}
let seed = 0x425e49d237d4ad31n;
for (let index = 0; index < 25_000; index++) {
  seed ^= (seed << 13n) & mask;
  seed ^= seed >> 7n;
  seed ^= (seed << 17n) & mask;
  add(seed);
}

const bits = Array.from(samples, sample => sample.toString(16).padStart(16, '0'));
if (bits.length !== 41_058 || new Set(bits).size !== 41_058) throw new Error('Pinned binary64 set drift');
const commands = [
  'import re, struct, sys',
  'sys.path.insert(0, sys.argv[1])',
  'from org.webpki.json.Canonicalize import canonicalize',
  'for line in sys.stdin:',
  '    raw = bytes.fromhex(line.strip())',
  '    print(canonicalize(struct.unpack(">d", raw)[0], utf8=False))',
];
const reference = spawnSync(python, ['-I', '-B', '-c', commands.join('\n'), pythonSource], {
  input: bits.join('\n') + '\n',
  encoding: 'utf8',
  maxBuffer: 8 * 1024 * 1024,
});
if (reference.error || reference.status !== 0) {
  throw new Error(reference.error?.message ?? reference.stderr);
}
const pythonRows = reference.stdout.trimEnd().split(/\r?\n/);
if (pythonRows.length !== bits.length) throw new Error('Python reference row count mismatch');
const results = bits.map((hex, index) => {
  view.setBigUint64(0, BigInt('0x' + hex));
  const value = view.getFloat64(0);
  const expected = JSON.stringify(value);
  const npmValue = canonicalize(value);
  const pyValue = pythonRows[index];
  if (expected !== npmValue || expected !== pyValue) {
    throw new Error(`bits=${hex} ECMAScript=${expected} canonicalize=${npmValue} Python=${pyValue}`);
  }
  return `${hex} ${expected}`;
});
const bytes = Buffer.from(results.join('\n') + '\n', 'ascii');
const digest = createHash('sha256').update(bytes).digest('hex');
if (digest !== '755e7a7ee3e921e5a31569d4d4836d45e57fa00a478a01d645f220bfbef4da41') {
  throw new Error('Pinned binary64 TSV SHA-256 mismatch: ' + digest);
}
writeFileSync(output, bytes, { flag: 'wx' });
console.log('Numeric references agreed for ' + bits.length + ' finite binary64 bit patterns, SHA-256 ' + digest);
