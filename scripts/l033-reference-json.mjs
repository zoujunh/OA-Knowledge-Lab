export class Rejected extends Error {}

export class NumberToken {
  constructor(lexical) { this.lexical = lexical; }
}

export function require(condition, category = 'SCHEMA_INVALID') {
  if (!condition) throw new Rejected(category);
}

export function checkText(value) {
  let count = 0;
  for (const _ of value) count++;
  require(count <= 1_048_576, 'STRING_LIMIT');
  for (const character of value) {
    const scalar = character.codePointAt(0);
    require(scalar < 0xd800 || scalar > 0xdfff, 'UNPAIRED_SURROGATE');
    require((scalar < 0xfdd0 || scalar > 0xfdef) && (scalar & 0xffff) < 0xfffe, 'NONCHARACTER');
  }
  return value;
}

export function scan(raw) {
  require(raw.length <= 8_388_608, 'MAX_BYTES');
  raw = Buffer.from(raw);
  require(!raw.subarray(0, 3).equals(Buffer.from('efbbbf', 'hex')), 'BOM');
  let source;
  try {
    source = new TextDecoder('utf-8', { fatal: true }).decode(raw);
  } catch {
    throw new Rejected('UTF8_INVALID');
  }
  const tokenizer = /-?(?:0|[1-9][0-9]*)(?:\.[0-9]+)?(?:[eE][+-]?[0-9]+)?|true|false|null|[{}\[\]:,]/y;
  const space = /[ \t\n\r]*/y;
  const escape = /["\\/bfnrt]|u[0-9a-fA-F]{4}/y;
  let position = 0;
  function take() {
    space.lastIndex = position;
    space.exec(source);
    position = space.lastIndex;
    if (source[position] === '"') {
      const start = position++;
      while (position < source.length) {
        const character = source[position++];
        if (character === '"') return source.slice(start, position);
        require(character.charCodeAt(0) >= 32, 'JSON_GRAMMAR');
        if (character === '\\') {
          escape.lastIndex = position;
          require(escape.exec(source), 'JSON_GRAMMAR');
          position = escape.lastIndex;
        }
      }
      throw new Rejected('JSON_GRAMMAR');
    }
    tokenizer.lastIndex = position;
    const token = tokenizer.exec(source);
    require(token, 'JSON_GRAMMAR');
    position = tokenizer.lastIndex;
    if (/^-?[0-9]/.test(token[0])) {
      require(!/[0-9.eE]/.test(source.charAt(position)), 'JSON_GRAMMAR');
    }
    return token[0];
  }
  function parse(token, depth) {
    if (token === '{' || token === '[') {
      require(depth < 64, 'DEPTH_LIMIT');
      const array = token === '[';
      const result = array ? [] : Object.create(null);
      const end = array ? ']' : '}';
      token = take();
      if (token === end) return Object.freeze(result);
      for (;;) {
        if (array) {
          result.push(parse(token, depth + 1));
        } else {
          require(token.startsWith('"'), 'JSON_GRAMMAR');
          const key = checkText(JSON.parse(token));
          require(!Object.hasOwn(result, key), 'DUPLICATE_KEY');
          require(take() === ':', 'JSON_GRAMMAR');
          result[key] = parse(take(), depth + 1);
        }
        token = take();
        if (token === end) return Object.freeze(result);
        require(token === ',', 'JSON_GRAMMAR');
        token = take();
      }
    }
    if (token === 'true') return true;
    if (token === 'false') return false;
    if (token === 'null') return null;
    if (token.startsWith('"')) return checkText(JSON.parse(token));
    require(/^-?[0-9]/.test(token), 'JSON_GRAMMAR');
    require(token.length <= 128, 'NUMBER_TOKEN_LIMIT');
    return Object.freeze(new NumberToken(token));
  }
  const tree = parse(take(), 0);
  require(/^[ \t\n\r]*$/.test(source.slice(position)), 'JSON_GRAMMAR');
  return tree;
}

export function exactInteger(value, minimum) {
  const [, sign, whole, fraction = '', exponent = '0'] =
    /^(-?)([0-9]+)(?:\.([0-9]+))?(?:[eE]([+-]?[0-9]+))?$/.exec(value.lexical);
  const coefficient = (whole + fraction).replace(/^0+/, '');
  if (!coefficient) {
    require(minimum === 0, 'INTEGER_RANGE');
    return;
  }
  const significant = coefficient.replace(/0+$/, '');
  const scale = BigInt(exponent) - BigInt(fraction.length) + BigInt(coefficient.length - significant.length);
  require(scale >= 0n, 'INTEGER_NOT_EXACT');
  require(BigInt(significant.length) + scale <= 16n, 'INTEGER_RANGE');
  const exact = BigInt(sign + significant + '0'.repeat(Number(scale)));
  require(exact >= BigInt(minimum) && exact <= 9_007_199_254_740_991n, 'INTEGER_RANGE');
}

export function numbers(tree) {
  if (tree instanceof NumberToken) {
    const value = Number(tree.lexical);
    require(Number.isFinite(value), 'BINARY64_OVERFLOW');
    return value;
  }
  if (Array.isArray(tree)) return Object.freeze(tree.map(numbers));
  if (tree && typeof tree === 'object') {
    const result = Object.create(null);
    for (const [key, value] of Object.entries(tree)) result[key] = numbers(value);
    return Object.freeze(result);
  }
  return tree;
}
