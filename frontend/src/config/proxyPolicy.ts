export const APPROVED_PROXY_TARGET = 'http://127.0.0.1:18080';

export const APPROVED_PROXY_GET_PATHS = new Set<string>([
  '/api/lab/v1/health',
  '/api/lab/v1/_diag/nonexistent',
]);

/**
 * Validates OA_LAB_API_PROXY_TARGET before Vite starts.
 * Throws immediately without echoing raw credentials, userinfo, queries, or secrets.
 */
export function resolveApprovedProxyTarget(rawTarget?: string): string {
  if (rawTarget === undefined || rawTarget === '') {
    return APPROVED_PROXY_TARGET;
  }

  let parsed: URL;
  try {
    parsed = new URL(rawTarget);
  } catch {
    throw new Error('Invalid OA_LAB_API_PROXY_TARGET: malformed URL (value redacted).');
  }

  const reasons: string[] = [];
  if (parsed.username !== '' || parsed.password !== '') {
    reasons.push('credentials_present');
  }
  if (parsed.protocol !== 'http:') {
    reasons.push(`protocol=${parsed.protocol}`);
  }
  if (parsed.hostname !== '127.0.0.1') {
    reasons.push(`host=${parsed.hostname}`);
  }
  if (parsed.port !== '18080') {
    reasons.push(`port=${parsed.port || '(default)'}`);
  }
  if (parsed.pathname !== '/') {
    reasons.push('non_root_path');
  }
  if (parsed.search !== '') {
    reasons.push('query_present');
  }
  if (parsed.hash !== '') {
    reasons.push('fragment_present');
  }
  if (reasons.length === 0 && rawTarget !== APPROVED_PROXY_TARGET) {
    reasons.push('non_canonical_format');
  }

  if (reasons.length > 0) {
    throw new Error(
      `Rejected unapproved OA_LAB_API_PROXY_TARGET (${reasons.join(', ')}). Only exact "${APPROVED_PROXY_TARGET}" is allowed.`
    );
  }

  return APPROVED_PROXY_TARGET;
}

/**
 * Verifies raw method and exact path before Vite proxies to the A-01 backend.
 * Rejects non-GET methods, unapproved paths, queries, fragments, traversal, backslashes, and percent-encoding.
 */
export function isApprovedProxyRequest(method?: string, rawUrl?: string): boolean {
  if (!method || method.toUpperCase() !== 'GET') {
    return false;
  }
  if (typeof rawUrl !== 'string' || rawUrl.length === 0) {
    return false;
  }
  if (/[\s\u0000-\u001f\u007f]/.test(rawUrl)) {
    return false;
  }
  if (rawUrl.includes('\\') || rawUrl.includes('?') || rawUrl.includes('#') || rawUrl.includes('..') || rawUrl.includes('%')) {
    return false;
  }
  return APPROVED_PROXY_GET_PATHS.has(rawUrl);
}
