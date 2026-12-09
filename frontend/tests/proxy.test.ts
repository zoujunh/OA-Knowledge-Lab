import { describe, expect, it } from 'vitest';
import { APPROVED_PROXY_TARGET, resolveApprovedProxyTarget } from '../src/config/proxyPolicy';

describe('Vite proxy target policy', () => {
  it('PROXY-01: allows unset, empty, or exact approved loopback target', () => {
    expect(resolveApprovedProxyTarget(undefined)).toBe(APPROVED_PROXY_TARGET);
    expect(resolveApprovedProxyTarget('')).toBe(APPROVED_PROXY_TARGET);
    expect(resolveApprovedProxyTarget('http://127.0.0.1:18080')).toBe(APPROVED_PROXY_TARGET);
  });

  it.each([
    'http://localhost:18080',
    'http://127.0.0.1:18081',
    'http://0.0.0.0:18080',
    'http://127.0.0.1:11434',
    'https://127.0.0.1:18080',
    'http://user:pass@127.0.0.1:18080',
    'http://127.0.0.1:18080/api',
    'http://127.0.0.1:18080?x=1',
    'http://127.0.0.1:18080#frag',
    'http://127.0.0.1:18080/',
    'not-a-url',
  ])('PROXY-02: rejects unapproved proxy target %s at startup', (badTarget) => {
    expect(() => resolveApprovedProxyTarget(badTarget)).toThrow();
  });
});
