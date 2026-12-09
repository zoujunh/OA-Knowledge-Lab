import { describe, expect, it, vi } from 'vitest';
import {
  LabApiClient,
  assertApprovedLabPath,
  blockUnopenedFeature,
  mapHttpStatus,
} from '../src/api/client';
import { LabApiError } from '../src/types/api';

function jsonResponse(status: number, body: unknown, headers: Record<string, string> = {}) {
  return new Response(JSON.stringify(body), {
    status,
    headers: { 'Content-Type': 'application/json', ...headers },
  });
}

describe('LabApiClient', () => {
  it('parses A-01 health success response and preserves body & header traceId', async () => {
    const fetchMock = vi.fn().mockResolvedValue(
      jsonResponse(
        200,
        { success: true, data: { status: 'UP', scope: 'bootstrap' }, traceId: 'srv-trace-001' },
        { 'X-Trace-Id': 'srv-trace-001' }
      )
    );
    const client = new LabApiClient(fetchMock);
    const res = await client.getHealth();
    expect(res.data).toEqual({ status: 'UP', scope: 'bootstrap' });
    expect(res.traceId).toBe('srv-trace-001');
    expect(res.headerTraceId).toBe('srv-trace-001');
    expect(fetchMock).toHaveBeenCalledTimes(1);
  });

  it.each([
    [400, 'VALIDATION_ERROR'],
    [401, 'UNAUTHORIZED'],
    [403, 'FORBIDDEN'],
    [404, 'NOT_FOUND_OR_NOT_VISIBLE'],
    [405, 'METHOD_NOT_ALLOWED'],
    [406, 'NOT_ACCEPTABLE'],
    [409, 'CONFLICT'],
    [413, 'PAYLOAD_TOO_LARGE'],
    [415, 'UNSUPPORTED_MEDIA_TYPE'],
    [500, 'INTERNAL_ERROR'],
    [503, 'SERVICE_UNAVAILABLE'],
  ])('maps HTTP %i to %s and preserves traceId', async (status, expectedCode) => {
    const fetchMock = vi.fn().mockResolvedValue(
      jsonResponse(
        status,
        {
          success: false,
          error: { code: expectedCode, message: `msg-${status}`, details: {} },
          traceId: `trace-${status}`,
        },
        { 'X-Trace-Id': `trace-${status}` }
      )
    );
    const client = new LabApiClient(fetchMock);
    await expect(client.requestJson('GET', '/api/lab/v1/probe')).rejects.toMatchObject({
      kind: 'http_error',
      httpStatus: status,
      code: expectedCode,
      traceId: `trace-${status}`,
      headerTraceId: `trace-${status}`,
    });
    expect(mapHttpStatus(status).defaultCode).toBe(expectedCode);
  });

  it('maps network error to BACKEND_UNAVAILABLE', async () => {
    const fetchMock = vi.fn().mockRejectedValue(new TypeError('Failed to fetch'));
    const client = new LabApiClient(fetchMock);
    await expect(client.getHealth()).rejects.toMatchObject({
      kind: 'network_unavailable',
      httpStatus: 503,
      code: 'BACKEND_UNAVAILABLE',
      retryable: true,
    });
  });

  it('rejects non-Lab or external URLs without calling fetch', async () => {
    const fetchMock = vi.fn();
    const client = new LabApiClient(fetchMock);
    for (const badPath of ['/api/v1/health', 'http://127.0.0.1:11434/api/generate', '/api/lab/v1/../secret']) {
      expect(() => assertApprovedLabPath(badPath)).toThrow(LabApiError);
      await expect(client.requestJson('GET', badPath)).rejects.toMatchObject({
        kind: 'unapproved_route',
        code: 'UNAPPROVED_API_ROUTE',
      });
    }
    expect(fetchMock).not.toHaveBeenCalled();
  });

  it('rejects invalid JSON or envelope missing traceId', async () => {
    const fetchMock = vi.fn().mockResolvedValue(
      jsonResponse(200, { success: true, data: { status: 'UP' } })
    );
    const client = new LabApiClient(fetchMock);
    await expect(client.getHealth()).rejects.toMatchObject({
      kind: 'invalid_response',
      code: 'MISSING_TRACE_ID',
    });
  });

  it('creates FEATURE_NOT_OPENED guard error without network call', () => {
    const err = blockUnopenedFeature('Raw 文档', '/api/lab/v1/documents');
    expect(err.kind).toBe('unapproved_route');
    expect(err.code).toBe('FEATURE_NOT_OPENED');
  });
});
