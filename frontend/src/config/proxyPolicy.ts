export const APPROVED_PROXY_TARGET = 'http://127.0.0.1:18080';

/**
 * Validates OA_LAB_API_PROXY_TARGET before Vite starts.
 * Throws immediately on any non-loopback, wrong-port, credential-bearing, or path/query/hash target.
 */
export function resolveApprovedProxyTarget(rawTarget?: string): string {
  if (rawTarget === undefined || rawTarget === '') {
    return APPROVED_PROXY_TARGET;
  }

  let parsed: URL;
  try {
    parsed = new URL(rawTarget);
  } catch {
    throw new Error(`Invalid OA_LAB_API_PROXY_TARGET: "${rawTarget}" is not a valid URL.`);
  }

  if (
    parsed.protocol !== 'http:' ||
    parsed.hostname !== '127.0.0.1' ||
    parsed.port !== '18080' ||
    parsed.pathname !== '/' ||
    parsed.username !== '' ||
    parsed.password !== '' ||
    parsed.search !== '' ||
    parsed.hash !== '' ||
    rawTarget !== APPROVED_PROXY_TARGET
  ) {
    throw new Error(
      `Rejected unapproved OA_LAB_API_PROXY_TARGET "${rawTarget}". Only exact "${APPROVED_PROXY_TARGET}" is allowed.`
    );
  }

  return APPROVED_PROXY_TARGET;
}
