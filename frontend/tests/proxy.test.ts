import { describe, expect, it } from 'vitest';
import {
  APPROVED_PROXY_TARGET,
  isApprovedProxyRequest,
  resolveApprovedProxyTarget,
} from '../src/config/proxyPolicy';

describe('Vite proxy target & route isolation policy', () => {
  it('L029-PROXY-01 (PROXY-01): allows unset, empty, or exact approved loopback target', () => {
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
  ])('L029-PROXY-02 (PROXY-02): rejects unapproved proxy target %s at startup', (badTarget) => {
    expect(() => resolveApprovedProxyTarget(badTarget)).toThrow();
  });

  it('L029-PROXY-05 & L030-E02: error messages use fixed reason codes and never echo credentials or user-input-derived values', () => {
    const secretTarget = 'https://admin:SuperSecretPass123!@secret-host.invalid:11434/bad?token=abc#frag';
    let caught = '';
    try {
      resolveApprovedProxyTarget(secretTarget);
    } catch (err) {
      caught = err instanceof Error ? err.message : String(err);
    }
    expect(caught).toContain('CREDENTIALS_PRESENT');
    expect(caught).toContain('UNAPPROVED_PROTOCOL');
    expect(caught).toContain('UNAPPROVED_HOST');
    expect(caught).toContain('UNAPPROVED_PORT');
    expect(caught).toContain('UNAPPROVED_PATH');
    expect(caught).toContain('QUERY_PRESENT');
    expect(caught).toContain('FRAGMENT_PRESENT');
    expect(caught).not.toContain('SuperSecretPass123!');
    expect(caught).not.toContain('admin');
    expect(caught).not.toContain('secret-host.invalid');
    expect(caught).not.toContain('11434');
    expect(caught).not.toContain('https:');
    expect(caught).not.toContain('token=abc');

    let malformed = '';
    try {
      resolveApprovedProxyTarget('://secret-token-xyz');
    } catch (err) {
      malformed = err instanceof Error ? err.message : String(err);
    }
    expect(malformed).toContain('INVALID_PROXY_URL');
    expect(malformed).not.toContain('secret-token-xyz');
  });

  it('L029-PROXY-03: allows only exact GET health and diagnostic 404 proxy paths', () => {
    expect(isApprovedProxyRequest('GET', '/api/lab/v1/health')).toBe(true);
    expect(isApprovedProxyRequest('get', '/api/lab/v1/_diag/nonexistent')).toBe(true);

    for (const badPath of [
      '/api/lab/v1',
      '/api/lab/v1/',
      '/api/lab/v1/documents',
      '/api/lab/v1/health?debug=1',
      '/api/lab/v1/health#frag',
      '/api/lab/v1/../health',
      '/api/lab/v1/%2e%2e/health',
      '/api/lab/v1\\health',
      '/api/lab/v1/health ',
      '',
    ]) {
      expect(isApprovedProxyRequest('GET', badPath)).toBe(false);
    }
  });

  it('L029-PROXY-04: rejects non-GET proxy methods even on approved paths', () => {
    for (const method of ['POST', 'PUT', 'PATCH', 'DELETE', 'HEAD', 'OPTIONS']) {
      expect(isApprovedProxyRequest(method, '/api/lab/v1/health')).toBe(false);
      expect(isApprovedProxyRequest(method, '/api/lab/v1/_diag/nonexistent')).toBe(false);
    }
  });
});
