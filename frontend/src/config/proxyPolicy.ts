export const APPROVED_PROXY_TARGET = 'http://127.0.0.1:18080';

export const APPROVED_PROXY_GET_PATHS = new Set<string>([
  '/api/lab/v1/health',
  '/api/lab/v1/_diag/nonexistent',
]);

export type ProxyRejectionCode =
  | 'INVALID_PROXY_URL'
  | 'CREDENTIALS_PRESENT'
  | 'UNAPPROVED_PROTOCOL'
  | 'UNAPPROVED_HOST'
  | 'UNAPPROVED_PORT'
  | 'UNAPPROVED_PATH'
  | 'QUERY_PRESENT'
  | 'FRAGMENT_PRESENT'
  | 'NON_CANONICAL_TARGET';

/**
 * Validates OA_LAB_API_PROXY_TARGET before Vite starts.
 * Throws fixed reason codes only; never echoes raw input or user-input-derived values.
 */
export function resolveApprovedProxyTarget(rawTarget?: string): string {
  if (rawTarget === undefined || rawTarget === '') {
    return APPROVED_PROXY_TARGET;
  }

  let parsed: URL;
  try {
    parsed = new URL(rawTarget);
  } catch {
    throw new Error('Rejected OA_LAB_API_PROXY_TARGET: INVALID_PROXY_URL.');
  }

  const reasons: ProxyRejectionCode[] = [];
  if (parsed.username !== '' || parsed.password !== '') {
    reasons.push('CREDENTIALS_PRESENT');
  }
  if (parsed.protocol !== 'http:') {
    reasons.push('UNAPPROVED_PROTOCOL');
  }
  if (parsed.hostname !== '127.0.0.1') {
    reasons.push('UNAPPROVED_HOST');
  }
  if (parsed.port !== '18080') {
    reasons.push('UNAPPROVED_PORT');
  }
  if (parsed.pathname !== '/') {
    reasons.push('UNAPPROVED_PATH');
  }
  if (parsed.search !== '') {
    reasons.push('QUERY_PRESENT');
  }
  if (parsed.hash !== '') {
    reasons.push('FRAGMENT_PRESENT');
  }
  if (reasons.length === 0 && rawTarget !== APPROVED_PROXY_TARGET) {
    reasons.push('NON_CANONICAL_TARGET');
  }

  if (reasons.length > 0) {
    throw new Error(
      `Rejected unapproved OA_LAB_API_PROXY_TARGET (${reasons.join(', ')}). Only exact approved loopback target is allowed.`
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
