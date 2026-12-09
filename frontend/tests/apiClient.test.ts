import { describe, expect, it, vi } from 'vitest';
import {
  LAB_DIAGNOSTIC_NOT_FOUND_PATH,
  LAB_HEALTH_PATH,
  LabApiClient,
  assertApprovedLabRequest,
  blockUnopenedFeature,
} from '../src/api/client';
import { useLabSession } from '../src/session/labSession';
import { LabApiError } from '../src/types/api';

function jsonResponse(status: number, body: unknown, headers: Record<string, string> = {}) {
  return new Response(JSON.stringify(body), {
    status,
    headers: { 'Content-Type': 'application/json', ...headers },
  });
}

describe('LabApiClient security gate & protocol', () => {
  it('ROUTE-01: allows approved GET /api/lab/v1/health', async () => {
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
    expect(fetchMock.mock.calls[0]?.[0]).toBe(LAB_HEALTH_PATH);
  });

  it('ROUTE-02 & ROUTE-08: rejects unapproved business GET paths with zero fetch', async () => {
    const fetchMock = vi.fn();
    const client = new LabApiClient(fetchMock);
    for (const badPath of [
      '/api/lab/v1/documents',
      '/api/lab/v1/wiki/pages',
      '/api/lab/v1/retrieval/query',
      '/api/lab/v1/runs',
      '/api/lab/v1/probe',
      '/api/v1/health',
    ]) {
      expect(() => assertApprovedLabRequest('GET', badPath)).toThrow(LabApiError);
      await expect(client.requestJson('GET', badPath)).rejects.toMatchObject({
        kind: 'unapproved_route',
        httpStatus: null,
        code: 'UNAPPROVED_API_ROUTE',
      });
    }
    expect(fetchMock).not.toHaveBeenCalled();
  });

  it('ROUTE-03 & ROUTE-08: rejects POST/PUT/DELETE even on health path with zero fetch', async () => {
    const fetchMock = vi.fn();
    const client = new LabApiClient(fetchMock);
    for (const method of ['POST', 'PUT', 'DELETE'] as const) {
      expect(() => assertApprovedLabRequest(method, LAB_HEALTH_PATH)).toThrow(LabApiError);
      await expect(client.requestJson(method, LAB_HEALTH_PATH, { test: 1 })).rejects.toMatchObject({
        kind: 'unapproved_route',
        httpStatus: null,
        code: 'UNAPPROVED_API_ROUTE',
      });
    }
    expect(fetchMock).not.toHaveBeenCalled();
  });

  it('ROUTE-04 & ROUTE-08: rejects raw/encoded/double-encoded path traversal with zero fetch', async () => {
    const fetchMock = vi.fn();
    const client = new LabApiClient(fetchMock);
    for (const badPath of [
      '/api/lab/v1/../secret',
      '/api/lab/v1/%2e%2e/secret',
      '/api/lab/v1/%252e%252e/secret',
      '/api/lab/v1/health%00',
    ]) {
      await expect(client.requestJson('GET', badPath)).rejects.toMatchObject({
        kind: 'unapproved_route',
        code: 'UNAPPROVED_API_ROUTE',
      });
    }
    expect(fetchMock).not.toHaveBeenCalled();
  });

  it('ROUTE-05 & ROUTE-08: rejects backslashes, control chars, and empty paths with zero fetch', async () => {
    const fetchMock = vi.fn();
    const client = new LabApiClient(fetchMock);
    for (const badPath of ['', '/api/lab/v1\\health', '\\api\\lab\\v1\\health', '/api/lab/v1/health\n', '/api/lab/v1/health ']) {
      await expect(client.requestJson('GET', badPath)).rejects.toMatchObject({
        kind: 'unapproved_route',
        code: 'UNAPPROVED_API_ROUTE',
      });
    }
    expect(fetchMock).not.toHaveBeenCalled();
  });

  it('ROUTE-06 & ROUTE-08: rejects external and protocol-relative URLs with zero fetch', async () => {
    const fetchMock = vi.fn();
    const client = new LabApiClient(fetchMock);
    for (const badUrl of [
      'http://127.0.0.1:11434/api/generate',
      'https://evil.example/api/lab/v1/health',
      '//127.0.0.1:18080/api/lab/v1/health',
    ]) {
      await expect(client.requestJson('GET', badUrl)).rejects.toMatchObject({
        kind: 'unapproved_route',
        code: 'UNAPPROVED_API_ROUTE',
      });
    }
    expect(fetchMock).not.toHaveBeenCalled();
  });

  it('ROUTE-07 & ROUTE-08: rejects unapproved query or fragment with zero fetch', async () => {
    const fetchMock = vi.fn();
    const client = new LabApiClient(fetchMock);
    for (const badPath of ['/api/lab/v1/health?debug=1', '/api/lab/v1/health#section', '/api/lab/v1/health?']) {
      await expect(client.requestJson('GET', badPath)).rejects.toMatchObject({
        kind: 'unapproved_route',
        code: 'UNAPPROVED_API_ROUTE',
      });
    }
    expect(fetchMock).not.toHaveBeenCalled();
  });

  it('RESPONSE-01: parses valid success response and checks traceId consistency', async () => {
    const fetchMock = vi.fn().mockResolvedValue(
      jsonResponse(
        200,
        { success: true, data: { status: 'UP', scope: 'bootstrap' }, traceId: 'trace-ok-1' },
        { 'X-Trace-Id': 'trace-ok-1' }
      )
    );
    const client = new LabApiClient(fetchMock);
    const res = await client.getHealth();
    expect(res).toEqual({
      data: { status: 'UP', scope: 'bootstrap' },
      traceId: 'trace-ok-1',
      headerTraceId: 'trace-ok-1',
    });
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
  ])('RESPONSE-02: maps valid server failure HTTP %i (%s) on diagnostic path', async (status, expectedCode) => {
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
    await expect(client.probeDiagnosticNotFound()).rejects.toMatchObject({
      kind: 'http_error',
      httpStatus: status,
      code: expectedCode,
      traceId: `trace-${status}`,
      headerTraceId: `trace-${status}`,
    });
    expect(fetchMock.mock.calls[0]?.[0]).toBe(LAB_DIAGNOSTIC_NOT_FOUND_PATH);
  });

  it('RESPONSE-03: rejects HTTP status / success boolean contradiction', async () => {
    const fetch200Fail = vi.fn().mockResolvedValue(
      jsonResponse(200, { success: false, error: { code: 'ERR', message: 'bad', details: {} }, traceId: 't-1' })
    );
    await expect(new LabApiClient(fetch200Fail).getHealth()).rejects.toMatchObject({
      kind: 'invalid_response',
      code: 'HTTP_SUCCESS_MISMATCH',
    });

    const fetch500Ok = vi.fn().mockResolvedValue(
      jsonResponse(500, { success: true, data: { status: 'UP', scope: 'bootstrap' }, traceId: 't-2' })
    );
    await expect(new LabApiClient(fetch500Ok).getHealth()).rejects.toMatchObject({
      kind: 'invalid_response',
      code: 'HTTP_SUCCESS_MISMATCH',
    });
  });

  it('RESPONSE-04: rejects invalid JSON response', async () => {
    const fetchMock = vi.fn().mockResolvedValue(new Response('not-json', { status: 200 }));
    await expect(new LabApiClient(fetchMock).getHealth()).rejects.toMatchObject({
      kind: 'invalid_response',
      code: 'INVALID_JSON',
    });
  });

  it('RESPONSE-05: rejects failure response with missing or malformed error fields', async () => {
    for (const badBody of [
      { success: false, traceId: 't-1' },
      { success: false, error: { code: '', message: 'x', details: {} }, traceId: 't-1' },
      { success: false, error: { code: 'E', message: 'x' }, traceId: 't-1' },
    ]) {
      const fetchMock = vi.fn().mockResolvedValue(jsonResponse(404, badBody));
      await expect(new LabApiClient(fetchMock).probeDiagnosticNotFound()).rejects.toMatchObject({
        kind: 'invalid_response',
        code: 'INVALID_ERROR_PAYLOAD',
      });
    }
  });

  it('RESPONSE-06: rejects response missing body traceId even if header X-Trace-Id exists', async () => {
    const fetchMock = vi.fn().mockResolvedValue(
      jsonResponse(200, { success: true, data: { status: 'UP', scope: 'bootstrap' } }, { 'X-Trace-Id': 'hdr-only' })
    );
    await expect(new LabApiClient(fetchMock).getHealth()).rejects.toMatchObject({
      kind: 'invalid_response',
      code: 'MISSING_TRACE_ID',
    });
  });

  it('RESPONSE-07: rejects body traceId and header X-Trace-Id mismatch', async () => {
    const fetchMock = vi.fn().mockResolvedValue(
      jsonResponse(
        200,
        { success: true, data: { status: 'UP', scope: 'bootstrap' }, traceId: 'body-id' },
        { 'X-Trace-Id': 'header-id' }
      )
    );
    await expect(new LabApiClient(fetchMock).getHealth()).rejects.toMatchObject({
      kind: 'invalid_response',
      code: 'TRACE_ID_MISMATCH',
      traceId: 'body-id',
      headerTraceId: 'header-id',
    });
  });

  it('RESPONSE-08: rejects invalid HealthData DTO values', async () => {
    for (const badHealth of [{ status: 'UNKNOWN', scope: 'bootstrap' }, { status: 'UP', scope: 'prod' }, {}]) {
      const fetchMock = vi.fn().mockResolvedValue(
        jsonResponse(200, { success: true, data: badHealth, traceId: 't-dto' })
      );
      await expect(new LabApiClient(fetchMock).getHealth()).rejects.toMatchObject({
        kind: 'invalid_response',
        code: 'INVALID_HEALTH_DTO',
      });
    }
  });

  it('NETWORK-01: maps unreachable backend to BACKEND_UNAVAILABLE with httpStatus=null', async () => {
    const fetchMock = vi.fn().mockRejectedValue(new TypeError('Failed to fetch'));
    await expect(new LabApiClient(fetchMock).getHealth()).rejects.toMatchObject({
      kind: 'network_unavailable',
      httpStatus: null,
      code: 'BACKEND_UNAVAILABLE',
      retryable: false,
    });
  });

  it('NETWORK-02: aborts slow request and maps to REQUEST_TIMEOUT', async () => {
    const fetchMock = vi.fn((_input: RequestInfo | URL, init?: RequestInit) => {
      return new Promise<Response>((_resolve, reject) => {
        init?.signal?.addEventListener('abort', () => {
          reject(new DOMException('The operation was aborted.', 'AbortError'));
        });
      });
    });
    const client = new LabApiClient(fetchMock as unknown as typeof fetch, { timeoutMs: 25 });
    await expect(client.getHealth()).rejects.toMatchObject({
      kind: 'timeout',
      httpStatus: null,
      code: 'REQUEST_TIMEOUT',
      retryable: false,
    });
  });

  it('SESSION-01: omits credentials, disables redirects, and keeps isolated unauthenticated session', async () => {
    const fetchMock = vi.fn().mockResolvedValue(
      jsonResponse(200, { success: true, data: { status: 'UP', scope: 'bootstrap' }, traceId: 't-sess' })
    );
    await new LabApiClient(fetchMock).getHealth();
    const init = fetchMock.mock.calls[0]?.[1] as RequestInit;
    expect(init.credentials).toBe('omit');
    expect(init.redirect).toBe('error');
    expect(init.cache).toBe('no-store');
    expect(init.headers).not.toHaveProperty('Authorization');
    expect(init.headers).not.toHaveProperty('Cookie');

    const { state } = useLabSession();
    expect(state.environment).toBe('OA_KNOWLEDGE_LAB_ISOLATED');
    expect(state.formalOaIsolated).toBe(true);
    expect(state.authStatus).toBe('UNAUTHENTICATED_SHELL_ONLY');
  });

  it('FEATURE-01: unopened feature guard produces zero network calls and preserves backend connected state on expected 404', () => {
    const { state, recordHealthSuccess, recordFailure, resetDiagnostics } = useLabSession();
    resetDiagnostics();
    recordHealthSuccess({ status: 'UP', scope: 'bootstrap' }, 't-h', 't-h');
    expect(state.backendState).toBe('connected');

    recordFailure({
      method: 'GET',
      path: LAB_DIAGNOSTIC_NOT_FOUND_PATH,
      httpStatus: 404,
      traceId: 't-404',
      headerTraceId: 't-404',
      code: 'NOT_FOUND_OR_NOT_VISIBLE',
      message: 'Resource not found',
      expectedDiagnostic: true,
    });
    expect(state.backendState).toBe('connected');

    const err = blockUnopenedFeature('Raw 文档', '/api/lab/v1/documents');
    expect(err.kind).toBe('unapproved_route');
    expect(err.code).toBe('FEATURE_NOT_OPENED');
    expect(err.traceId).toBeNull();
  });
});
