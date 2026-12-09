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

  it('L029-DIAG-01 & L029-DIAG-02 & RESPONSE-02: resolves only 404 NOT_FOUND_OR_NOT_VISIBLE on diagnostic path and rejects other statuses/codes', async () => {
    const ok404Fetch = vi.fn().mockResolvedValue(
      jsonResponse(
        404,
        {
          success: false,
          error: { code: 'NOT_FOUND_OR_NOT_VISIBLE', message: 'Resource not found', details: {} },
          traceId: 'trace-404-ok',
        },
        { 'X-Trace-Id': 'trace-404-ok' }
      )
    );
    const diagRes = await new LabApiClient(ok404Fetch).probeDiagnosticNotFound();
    expect(diagRes).toEqual({
      httpStatus: 404,
      code: 'NOT_FOUND_OR_NOT_VISIBLE',
      message: 'Resource not found',
      traceId: 'trace-404-ok',
      headerTraceId: 'trace-404-ok',
    });
    expect(ok404Fetch.mock.calls[0]?.[0]).toBe(LAB_DIAGNOSTIC_NOT_FOUND_PATH);

    // L029-DIAG-02: 404 with wrong error code must NOT be treated as expected diagnostic completion
    const bad404CodeFetch = vi.fn().mockResolvedValue(
      jsonResponse(
        404,
        {
          success: false,
          error: { code: 'INTERNAL_ERROR', message: 'wrong code', details: {} },
          traceId: 'trace-404-wrong',
        },
        { 'X-Trace-Id': 'trace-404-wrong' }
      )
    );
    await expect(new LabApiClient(bad404CodeFetch).probeDiagnosticNotFound()).rejects.toMatchObject({
      kind: 'http_error',
      httpStatus: 404,
      code: 'INTERNAL_ERROR',
    });

    // L029-DIAG-03: unexpected 200 success on diagnostic path
    const unexpected200Fetch = vi.fn().mockResolvedValue(
      jsonResponse(200, { success: true, data: { ok: true }, traceId: 'trace-200-diag' }, { 'X-Trace-Id': 'trace-200-diag' })
    );
    await expect(new LabApiClient(unexpected200Fetch).probeDiagnosticNotFound()).rejects.toMatchObject({
      kind: 'invalid_response',
      httpStatus: 200,
      code: 'UNEXPECTED_DIAGNOSTIC_SUCCESS',
    });

    for (const [status, expectedCode] of [
      [400, 'VALIDATION_ERROR'],
      [401, 'UNAUTHORIZED'],
      [403, 'FORBIDDEN'],
      [405, 'METHOD_NOT_ALLOWED'],
      [406, 'NOT_ACCEPTABLE'],
      [409, 'CONFLICT'],
      [413, 'PAYLOAD_TOO_LARGE'],
      [415, 'UNSUPPORTED_MEDIA_TYPE'],
      [500, 'INTERNAL_ERROR'],
      [503, 'SERVICE_UNAVAILABLE'],
    ] as const) {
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
      await expect(client.requestJson('GET', LAB_DIAGNOSTIC_NOT_FOUND_PATH)).rejects.toMatchObject({
        kind: 'http_error',
        httpStatus: status,
        code: expectedCode,
        traceId: `trace-${status}`,
        headerTraceId: `trace-${status}`,
      });
    }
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

  it('L029-HEALTH-02 & RESPONSE-08: rejects invalid HealthData DTO values including DOWN', async () => {
    for (const badHealth of [
      { status: 'DOWN', scope: 'bootstrap' },
      { status: 'UNKNOWN', scope: 'bootstrap' },
      { status: 'UP', scope: 'prod' },
      {},
    ]) {
      const fetchMock = vi.fn().mockResolvedValue(
        jsonResponse(200, { success: true, data: badHealth, traceId: 't-dto' })
      );
      await expect(new LabApiClient(fetchMock).getHealth()).rejects.toMatchObject({
        kind: 'invalid_response',
        code: 'INVALID_HEALTH_DTO',
      });
    }
  });

  it('L029-HEALTH-03: rejects non-200 success envelope on health endpoint', async () => {
    const fetchMock = vi.fn().mockResolvedValue(
      jsonResponse(201, { success: true, data: { status: 'UP', scope: 'bootstrap' }, traceId: 't-201' })
    );
    await expect(new LabApiClient(fetchMock).getHealth()).rejects.toMatchObject({
      kind: 'invalid_response',
      httpStatus: 201,
      code: 'HTTP_SUCCESS_MISMATCH',
    });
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

  it('L029-TIMEOUT-01 (NETWORK-02): aborts slow headers and maps to REQUEST_TIMEOUT', async () => {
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

  it('L029-TIMEOUT-02 & L029-TIMEOUT-03: aborts slow streaming body read after headers arrive and maps AbortError to REQUEST_TIMEOUT (not INVALID_JSON)', async () => {
    const fetchMock = vi.fn((_input: RequestInfo | URL, init?: RequestInit) => {
      const stream = new ReadableStream({
        start(controller) {
          init?.signal?.addEventListener('abort', () => {
            controller.error(new DOMException('Body read aborted', 'AbortError'));
          });
        },
      });
      return Promise.resolve(
        new Response(stream, {
          status: 200,
          headers: { 'Content-Type': 'application/json', 'X-Trace-Id': 'hdr-slow-body' },
        })
      );
    });
    const client = new LabApiClient(fetchMock as unknown as typeof fetch, { timeoutMs: 30 });
    await expect(client.getHealth()).rejects.toMatchObject({
      kind: 'timeout',
      httpStatus: null,
      code: 'REQUEST_TIMEOUT',
      traceId: 'hdr-slow-body',
      retryable: false,
    });
  });

  it('L029-TIMEOUT-04: clears timeout timer upon normal completion', async () => {
    const clearSpy = vi.spyOn(globalThis, 'clearTimeout');
    const fetchMock = vi.fn().mockResolvedValue(
      jsonResponse(200, { success: true, data: { status: 'UP', scope: 'bootstrap' }, traceId: 't-timer' }, { 'X-Trace-Id': 't-timer' })
    );
    const res = await new LabApiClient(fetchMock, { timeoutMs: 5000 }).getHealth();
    expect(res.traceId).toBe('t-timer');
    expect(clearSpy).toHaveBeenCalled();
    clearSpy.mockRestore();
  });

  it('L029-SESSION-01 (SESSION-01): omits credentials, disables redirects, and keeps isolated unauthenticated session', async () => {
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

  it('L030-BODY-01 & L030-BODY-02 & L030-BODY-04: accepts small response, exact 1 MiB UTF-8 boundary, and multi-byte UTF-8', async () => {
    const prefix = '{"success":true,"data":{"status":"UP","scope":"bootstrap"},"traceId":"';
    const suffix = '"}';
    const encoder = new TextEncoder();
    // Exact 1 MiB = 1048576 UTF-8 bytes
    const exactTraceLen = 1024 * 1024 - encoder.encode(prefix).byteLength - encoder.encode(suffix).byteLength;
    const exactJson = prefix + 'a'.repeat(exactTraceLen) + suffix;
    expect(encoder.encode(exactJson).byteLength).toBe(1024 * 1024);

    const exactFetch = vi.fn().mockResolvedValue(
      new Response(exactJson, { status: 200, headers: { 'Content-Type': 'application/json' } })
    );
    const exactRes = await new LabApiClient(exactFetch).getHealth();
    expect(exactRes.data).toEqual({ status: 'UP', scope: 'bootstrap' });
    expect(exactRes.traceId.length).toBe(exactTraceLen);

    // Multi-byte UTF-8 where string.length < 1 MiB but UTF-8 byteLength > 1 MiB (each '中' is 3 UTF-8 bytes, 1 UTF-16 code unit)
    const multiByteTrace = '中'.repeat(350000); // 350,000 chars < 1,048,576, but 1,050,000 bytes > 1 MiB!
    const multiBytePayload = new TextEncoder().encode(prefix + multiByteTrace + suffix);
    expect(multiBytePayload.byteLength).toBeGreaterThan(1024 * 1024);
    const mbFetch = vi.fn().mockResolvedValue(
      new Response(multiBytePayload, { status: 200, headers: { 'Content-Type': 'application/json' } })
    );
    await expect(new LabApiClient(mbFetch).getHealth()).rejects.toMatchObject({
      kind: 'invalid_response',
      httpStatus: 200,
      code: 'PAYLOAD_TOO_LARGE',
    });
  });

  it('L030-BODY-03 & L030-BODY-05 & L030-BODY-06 & L030-BODY-08: cancels stream mid-read when multi-chunk UTF-8 bytes exceed 1 MiB and releases reader/timer', async () => {
    let cancelCalled = false;
    let pulledChunks = 0;
    const clearSpy = vi.spyOn(globalThis, 'clearTimeout');
    const stream = new ReadableStream<Uint8Array>({
      pull(controller) {
        pulledChunks += 1;
        controller.enqueue(new Uint8Array(512 * 1024).fill(97)); // 512 KiB per chunk; 3rd chunk hits 1.5 MiB > 1 MiB
      },
      cancel() {
        cancelCalled = true;
      },
    });
    const fetchMock = vi.fn().mockResolvedValue(
      new Response(stream, { status: 200, headers: { 'Content-Type': 'application/json', 'X-Trace-Id': 't-big' } })
    );
    await expect(new LabApiClient(fetchMock).getHealth()).rejects.toMatchObject({
      kind: 'invalid_response',
      httpStatus: 200,
      code: 'PAYLOAD_TOO_LARGE',
      traceId: 't-big',
    });
    expect(cancelCalled).toBe(true);
    expect(pulledChunks).toBeLessThanOrEqual(4);
    expect(clearSpy).toHaveBeenCalled();
    clearSpy.mockRestore();
  });

  it('L030-D02: stale health/diagnostic probes and unmounted view results never overwrite newer health state', () => {
    const {
      state,
      beginHealthProbe,
      beginDiagnosticProbe,
      invalidatePendingProbes,
      recordHealthSuccess,
      recordFailure,
      resetDiagnostics,
    } = useLabSession();
    resetDiagnostics();

    const oldHealthSeq = beginHealthProbe();
    const newHealthSeq = beginHealthProbe();
    recordHealthSuccess({ status: 'UP', scope: 'bootstrap' }, 't-new-up', 't-new-up', newHealthSeq);
    expect(state.backendState).toBe('connected');
    expect(state.lastHealthTraceId).toBe('t-new-up');

    // Old health failure must not overwrite new health success
    recordFailure({
      method: 'GET',
      path: LAB_HEALTH_PATH,
      httpStatus: null,
      traceId: null,
      headerTraceId: null,
      code: 'BACKEND_UNAVAILABLE',
      message: 'stale fail',
      unavailable: true,
      seq: oldHealthSeq,
    });
    expect(state.backendState).toBe('connected');
    expect(state.lastHealthTraceId).toBe('t-new-up');

    // Start diagnostic probe, then navigate away & return with a fresh health success -> old diagnostic failure must not overwrite
    const staleDiagSeq = beginDiagnosticProbe();
    const freshHealthSeq = beginHealthProbe();
    recordHealthSuccess({ status: 'UP', scope: 'bootstrap' }, 't-fresh-up', 't-fresh-up', freshHealthSeq);

    recordFailure({
      method: 'GET',
      path: LAB_DIAGNOSTIC_NOT_FOUND_PATH,
      httpStatus: null,
      traceId: null,
      headerTraceId: null,
      code: 'REQUEST_TIMEOUT',
      message: 'late diag timeout',
      unavailable: true,
      isDiagnostic: true,
      seq: staleDiagSeq,
    });
    expect(state.backendState).toBe('connected');
    expect(state.lastHealthTraceId).toBe('t-fresh-up');

    // Unmount invalidates pending probes
    const preUnmountSeq = beginHealthProbe();
    invalidatePendingProbes();
    recordHealthSuccess({ status: 'UP', scope: 'bootstrap' }, 't-ghost', 't-ghost', preUnmountSeq);
    expect(state.lastHealthTraceId).toBe('t-fresh-up');
  });

  it('L029-TRACE-03 & L029-SESSION-02 & L029-SESSION-03 & FEATURE-01: keeps health and diagnostic traceIds separate, clears stale UP on failure, and blocks unopened features', () => {
    const { state, recordHealthSuccess, recordFailure, resetDiagnostics } = useLabSession();
    resetDiagnostics();
    recordHealthSuccess({ status: 'UP', scope: 'bootstrap' }, 't-health-1', 't-health-1');
    expect(state.backendState).toBe('connected');
    expect(state.lastHealthTraceId).toBe('t-health-1');

    recordFailure({
      method: 'GET',
      path: LAB_DIAGNOSTIC_NOT_FOUND_PATH,
      httpStatus: 404,
      traceId: 't-diag-404',
      headerTraceId: 't-diag-404',
      code: 'NOT_FOUND_OR_NOT_VISIBLE',
      message: 'Resource not found',
      expectedDiagnostic: true,
    });
    expect(state.backendState).toBe('connected');
    expect(state.lastHealthTraceId).toBe('t-health-1');
    expect(state.lastDiagnosticTraceId).toBe('t-diag-404');

    // L029-SESSION-03: disconnect clears stale UP & lastHealthTraceId
    recordFailure({
      method: 'GET',
      path: LAB_HEALTH_PATH,
      httpStatus: null,
      traceId: null,
      headerTraceId: null,
      code: 'BACKEND_UNAVAILABLE',
      message: 'down',
      unavailable: true,
    });
    expect(state.backendState).toBe('unavailable');
    expect(state.lastHealth).toBeNull();
    expect(state.lastHealthTraceId).toBeNull();

    const err = blockUnopenedFeature('Raw 文档', '/api/lab/v1/documents');
    expect(err.kind).toBe('unapproved_route');
    expect(err.code).toBe('FEATURE_NOT_OPENED');
    expect(err.traceId).toBeNull();
  });
});
