import {
  LabApiError,
  type ApiFailure,
  type ApiSuccess,
  type HealthData,
  type MappedHttpStatusInfo,
} from '../types/api';

export const LAB_API_PREFIX = '/api/lab/v1/';
export const LAB_HEALTH_PATH = '/api/lab/v1/health';
export const LAB_DIAGNOSTIC_NOT_FOUND_PATH = '/api/lab/v1/_diag/nonexistent';
export const DEFAULT_REQUEST_TIMEOUT_MS = 5000;
export const MAX_RESPONSE_BYTES = 1024 * 1024;

export type ApprovedHttpMethod = 'GET';

const APPROVED_GET_PATHS = new Set<string>([
  LAB_HEALTH_PATH,
  LAB_DIAGNOSTIC_NOT_FOUND_PATH,
]);

// A-01 HealthController contract: only HTTP 200 with status=UP and scope=bootstrap is valid.
const ALLOWED_HEALTH_STATUSES = new Set<string>(['UP']);
const ALLOWED_HEALTH_SCOPES = new Set<string>(['bootstrap']);

const STATUS_MAP = new Map<number, MappedHttpStatusInfo>([
  [400, { status: 400, label: '请求参数无效', defaultCode: 'VALIDATION_ERROR', userMessage: '请求参数未通过服务端校验。', retryable: false }],
  [401, { status: 401, label: '未认证', defaultCode: 'UNAUTHORIZED', userMessage: '当前 Lab 会话尚未认证或凭据未配置。', retryable: false }],
  [403, { status: 403, label: '权限不足', defaultCode: 'FORBIDDEN', userMessage: '当前主体无权访问该 Lab 资源。', retryable: false }],
  [404, { status: 404, label: '资源不存在或未开放', defaultCode: 'NOT_FOUND_OR_NOT_VISIBLE', userMessage: '目标接口或资源不存在、尚未开放或当前不可见。', retryable: false }],
  [405, { status: 405, label: '方法不支持', defaultCode: 'METHOD_NOT_ALLOWED', userMessage: '该路由不支持当前 HTTP 请求方法。', retryable: false }],
  [406, { status: 406, label: '响应格式不可接受', defaultCode: 'NOT_ACCEPTABLE', userMessage: '服务端无法返回客户端要求的媒体类型。', retryable: false }],
  [409, { status: 409, label: '状态冲突', defaultCode: 'CONFLICT', userMessage: '请求与当前服务端状态或幂等约束冲突。', retryable: false }],
  [413, { status: 413, label: '请求体过大', defaultCode: 'PAYLOAD_TOO_LARGE', userMessage: '请求载荷超出服务端允许上限。', retryable: false }],
  [415, { status: 415, label: '媒体类型不支持', defaultCode: 'UNSUPPORTED_MEDIA_TYPE', userMessage: '请求 Content-Type 不被服务端支持。', retryable: false }],
  [500, { status: 500, label: '服务端内部错误', defaultCode: 'INTERNAL_ERROR', userMessage: 'Lab 服务端处理请求时发生内部错误。', retryable: false }],
  [503, { status: 503, label: '服务暂不可用', defaultCode: 'SERVICE_UNAVAILABLE', userMessage: 'Lab 后端或依赖门禁当前不可用。', retryable: false }],
]);

export function mapHttpStatus(status: number): MappedHttpStatusInfo {
  return (
    STATUS_MAP.get(status) ?? {
      status,
      label: `HTTP ${status}`,
      defaultCode: status >= 500 ? 'INTERNAL_ERROR' : 'REQUEST_FAILED',
      userMessage: `请求失败（HTTP ${status}）。`,
      retryable: false,
    }
  );
}

function unapprovedRouteError(message: string): LabApiError {
  return new LabApiError({
    kind: 'unapproved_route',
    httpStatus: null,
    code: 'UNAPPROVED_API_ROUTE',
    message,
    traceId: null,
    headerTraceId: null,
    retryable: false,
  });
}

export function assertApprovedLabRequest(method: string, path: string): void {
  const normalizedMethod = method.toUpperCase();
  if (normalizedMethod !== 'GET') {
    throw unapprovedRouteError(`拒绝未批准的 HTTP 方法：${method}（C-01 仅允许 GET）`);
  }

  if (typeof path !== 'string' || path.length === 0) {
    throw unapprovedRouteError('拒绝空请求路径。');
  }

  if (/[\s\u0000-\u001f\u007f]/.test(path)) {
    throw unapprovedRouteError(`拒绝包含空白或控制字符的路径：${path}`);
  }

  if (path.includes('\\')) {
    throw unapprovedRouteError(`拒绝包含反斜杠的路径：${path}`);
  }

  if (path.includes('://') || path.startsWith('//')) {
    throw unapprovedRouteError(`拒绝绝对或协议相对 URL：${path}`);
  }

  if (path.includes('?') || path.includes('#')) {
    throw unapprovedRouteError(`拒绝包含未批准 query 或 fragment 的路径：${path}`);
  }

  if (path.includes('..') || path.includes('%')) {
    throw unapprovedRouteError(`拒绝包含路径穿越或百分号编码的路径：${path}`);
  }

  let normalizedUrl: URL;
  try {
    normalizedUrl = new URL(path, 'http://127.0.0.1:15173');
  } catch {
    throw unapprovedRouteError(`拒绝无法解析的请求路径：${path}`);
  }

  if (
    normalizedUrl.origin !== 'http://127.0.0.1:15173' ||
    normalizedUrl.pathname !== path ||
    normalizedUrl.search !== '' ||
    normalizedUrl.hash !== ''
  ) {
    throw unapprovedRouteError(`拒绝规范化后目标发生变化的路径：${path}`);
  }

  if (!APPROVED_GET_PATHS.has(path)) {
    throw unapprovedRouteError(`拒绝未列入 C-01 白名单的接口：${normalizedMethod} ${path}`);
  }
}

export function blockUnopenedFeature(featureName: string, plannedRoute: string): LabApiError {
  return new LabApiError({
    kind: 'unapproved_route',
    httpStatus: null,
    code: 'FEATURE_NOT_OPENED',
    message: `功能 [${featureName}] 尚未开放（需等待 C-00 契约与后端门禁），已阻止向 ${plannedRoute} 发起请求。`,
    traceId: null,
    headerTraceId: null,
    retryable: false,
  });
}

function isObject(v: unknown): v is Record<string, unknown> {
  return typeof v === 'object' && v !== null && !Array.isArray(v);
}

function assertValidHealthData(data: unknown, httpStatus: number, traceId: string, headerTraceId: string | null): HealthData {
  if (
    !isObject(data) ||
    typeof data.status !== 'string' ||
    !ALLOWED_HEALTH_STATUSES.has(data.status) ||
    typeof data.scope !== 'string' ||
    !ALLOWED_HEALTH_SCOPES.has(data.scope)
  ) {
    throw new LabApiError({
      kind: 'invalid_response',
      httpStatus,
      code: 'INVALID_HEALTH_DTO',
      message: '服务端健康检查响应 DTO 不符合 A-01 契约。',
      traceId,
      headerTraceId,
      retryable: false,
    });
  }
  return { status: data.status, scope: data.scope };
}

export type FetchLike = typeof fetch;

export interface LabApiClientOptions {
  timeoutMs?: number;
}

export interface DiagnosticNotFoundResult {
  httpStatus: 404;
  code: 'NOT_FOUND_OR_NOT_VISIBLE';
  message: string;
  traceId: string;
  headerTraceId: string | null;
}

export class LabApiClient {
  private readonly fetchImpl: FetchLike;
  private readonly timeoutMs: number;

  constructor(fetchImpl: FetchLike = globalThis.fetch.bind(globalThis), options: LabApiClientOptions = {}) {
    this.fetchImpl = fetchImpl;
    this.timeoutMs = options.timeoutMs ?? DEFAULT_REQUEST_TIMEOUT_MS;
  }

  async getHealth(): Promise<{ data: HealthData; traceId: string; headerTraceId: string | null }> {
    const res = await this.requestJson<unknown>('GET', LAB_HEALTH_PATH);
    if (res.httpStatus !== 200) {
      throw new LabApiError({
        kind: 'invalid_response',
        httpStatus: res.httpStatus,
        code: 'HTTP_SUCCESS_MISMATCH',
        message: `健康检查接口预期 HTTP 200，实际返回 HTTP ${res.httpStatus}。`,
        traceId: res.traceId,
        headerTraceId: res.headerTraceId,
        retryable: false,
      });
    }
    const health = assertValidHealthData(res.data, res.httpStatus, res.traceId, res.headerTraceId);
    return { data: health, traceId: res.traceId, headerTraceId: res.headerTraceId };
  }

  async probeDiagnosticNotFound(): Promise<DiagnosticNotFoundResult> {
    try {
      const ok = await this.requestJson<unknown>('GET', LAB_DIAGNOSTIC_NOT_FOUND_PATH);
      throw new LabApiError({
        kind: 'invalid_response',
        httpStatus: ok.httpStatus,
        code: 'UNEXPECTED_DIAGNOSTIC_SUCCESS',
        message: '诊断探测路径预期返回 404，但服务端返回了成功响应。',
        traceId: ok.traceId,
        headerTraceId: ok.headerTraceId,
        retryable: false,
      });
    } catch (err) {
      if (
        err instanceof LabApiError &&
        err.kind === 'http_error' &&
        err.httpStatus === 404 &&
        err.code === 'NOT_FOUND_OR_NOT_VISIBLE' &&
        err.traceId !== null
      ) {
        return {
          httpStatus: 404,
          code: 'NOT_FOUND_OR_NOT_VISIBLE',
          message: err.message,
          traceId: err.traceId,
          headerTraceId: err.headerTraceId,
        };
      }
      throw err;
    }
  }

  async requestJson<T>(
    method: 'GET' | 'POST' | 'PUT' | 'DELETE',
    path: string,
    body?: unknown
  ): Promise<{ httpStatus: number; data: T; traceId: string; headerTraceId: string | null }> {
    assertApprovedLabRequest(method, path);

    const controller = new AbortController();
    const timer = setTimeout(() => controller.abort(), this.timeoutMs);

    try {
      let response: Response;
      try {
        response = await this.fetchImpl(path, {
          method,
          credentials: 'omit',
          redirect: 'error',
          cache: 'no-store',
          signal: controller.signal,
          headers: {
            Accept: 'application/json',
            ...(body !== undefined ? { 'Content-Type': 'application/json' } : {}),
          },
          ...(body !== undefined ? { body: JSON.stringify(body) } : {}),
        });
      } catch (networkErr) {
        const isTimeout =
          controller.signal.aborted ||
          (networkErr instanceof Error && networkErr.name === 'AbortError');
        if (isTimeout) {
          throw new LabApiError({
            kind: 'timeout',
            httpStatus: null,
            code: 'REQUEST_TIMEOUT',
            message: `请求 Lab 后端超时（>${this.timeoutMs}ms）。`,
            details: { timeoutMs: this.timeoutMs },
            traceId: null,
            headerTraceId: null,
            retryable: false,
          });
        }
        throw new LabApiError({
          kind: 'network_unavailable',
          httpStatus: null,
          code: 'BACKEND_UNAVAILABLE',
          message: '无法连接独立 Lab 后端服务，请确认受控后端进程已启动。',
          details: { reason: networkErr instanceof Error ? networkErr.message : 'network error' },
          traceId: null,
          headerTraceId: null,
          retryable: false,
        });
      }

      const rawHeaderTrace = response.headers.get('X-Trace-Id');
      const headerTraceId = rawHeaderTrace && rawHeaderTrace.trim().length > 0 ? rawHeaderTrace.trim() : null;

      if (response.headers.get('X-Lab-Proxy-Error') === 'BACKEND_UNAVAILABLE') {
        throw new LabApiError({
          kind: 'network_unavailable',
          httpStatus: null,
          code: 'BACKEND_UNAVAILABLE',
          message: '无法连接独立 Lab 后端服务，请确认受控后端进程已启动。',
          details: { proxyStatus: response.status },
          traceId: null,
          headerTraceId: null,
          retryable: false,
        });
      }

      const rawBodyText = await readBoundedUtf8Body(
        response,
        MAX_RESPONSE_BYTES,
        controller,
        this.timeoutMs,
        headerTraceId
      );

      let parsed: unknown;
      try {
        parsed = JSON.parse(rawBodyText);
      } catch {
        throw new LabApiError({
          kind: 'invalid_response',
          httpStatus: response.status,
          code: 'INVALID_JSON',
          message: `服务端响应不是合法 JSON（HTTP ${response.status}）。`,
          traceId: headerTraceId,
          headerTraceId,
          retryable: false,
        });
      }

      if (!isObject(parsed) || typeof parsed.success !== 'boolean') {
        throw new LabApiError({
          kind: 'invalid_response',
          httpStatus: response.status,
          code: 'INVALID_ENVELOPE',
          message: '服务端响应不符合统一 ApiResponse 信封格式。',
          traceId: headerTraceId,
          headerTraceId,
          retryable: false,
        });
      }

      const bodyTraceId = typeof parsed.traceId === 'string' && parsed.traceId.trim().length > 0 ? parsed.traceId.trim() : null;
      if (!bodyTraceId) {
        throw new LabApiError({
          kind: 'invalid_response',
          httpStatus: response.status,
          code: 'MISSING_TRACE_ID',
          message: '服务端响应缺少必需的 traceId 字段。',
          traceId: null,
          headerTraceId,
          retryable: false,
        });
      }

      if (headerTraceId !== null && headerTraceId !== bodyTraceId) {
        throw new LabApiError({
          kind: 'invalid_response',
          httpStatus: response.status,
          code: 'TRACE_ID_MISMATCH',
          message: `响应体 traceId (${bodyTraceId}) 与响应头 X-Trace-Id (${headerTraceId}) 不一致。`,
          traceId: bodyTraceId,
          headerTraceId,
          retryable: false,
        });
      }

      if (response.ok && parsed.success === true) {
        if (!('data' in parsed) || parsed.data === undefined) {
          throw new LabApiError({
            kind: 'invalid_response',
            httpStatus: response.status,
            code: 'MISSING_DATA',
            message: '服务端成功响应缺少必需的 data 字段。',
            traceId: bodyTraceId,
            headerTraceId,
            retryable: false,
          });
        }
        const ok = parsed as unknown as ApiSuccess<T>;
        return { httpStatus: response.status, data: ok.data, traceId: bodyTraceId, headerTraceId };
      }

      if ((response.ok && parsed.success === false) || (!response.ok && parsed.success === true)) {
        throw new LabApiError({
          kind: 'invalid_response',
          httpStatus: response.status,
          code: 'HTTP_SUCCESS_MISMATCH',
          message: `HTTP 状态 (${response.status}) 与响应体 success=${parsed.success} 矛盾。`,
          traceId: bodyTraceId,
          headerTraceId,
          retryable: false,
        });
      }

      const fail = parsed as Partial<ApiFailure>;
      if (
        !isObject(fail.error) ||
        typeof fail.error.code !== 'string' ||
        fail.error.code.trim().length === 0 ||
        typeof fail.error.message !== 'string' ||
        fail.error.message.trim().length === 0 ||
        !isObject(fail.error.details)
      ) {
        throw new LabApiError({
          kind: 'invalid_response',
          httpStatus: response.status,
          code: 'INVALID_ERROR_PAYLOAD',
          message: '服务端失败响应缺少有效的 error.code、error.message 或 error.details。',
          traceId: bodyTraceId,
          headerTraceId,
          retryable: false,
        });
      }

      throw new LabApiError({
        kind: 'http_error',
        httpStatus: response.status,
        code: fail.error.code,
        message: fail.error.message,
        details: fail.error.details,
        traceId: bodyTraceId,
        headerTraceId,
        retryable: false,
      });
    } finally {
      clearTimeout(timer);
    }
  }
}

async function readBoundedUtf8Body(
  response: Response,
  maxBytes: number,
  controller: AbortController,
  timeoutMs: number,
  headerTraceId: string | null
): Promise<string> {
  const rawContentLength = response.headers.get('Content-Length');
  if (rawContentLength !== null && /^\d+$/.test(rawContentLength.trim())) {
    const declaredBytes = Number(rawContentLength.trim());
    if (declaredBytes > maxBytes) {
      await response.body?.cancel('MAX_RESPONSE_BYTES_EXCEEDED').catch(() => undefined);
      throw new LabApiError({
        kind: 'invalid_response',
        httpStatus: response.status,
        code: 'PAYLOAD_TOO_LARGE',
        message: `服务端声明响应体大小 (${declaredBytes} bytes) 超过允许上限 (${maxBytes} bytes)。`,
        traceId: headerTraceId,
        headerTraceId,
        retryable: false,
      });
    }
  }

  if (!response.body) {
    if (controller.signal.aborted) {
      throw new LabApiError({
        kind: 'timeout',
        httpStatus: null,
        code: 'REQUEST_TIMEOUT',
        message: `读取 Lab 后端响应体超时（>${timeoutMs}ms）。`,
        details: { timeoutMs, stage: 'body' },
        traceId: headerTraceId,
        headerTraceId,
        retryable: false,
      });
    }
    return '';
  }

  const reader = response.body.getReader();
  const decoder = new TextDecoder('utf-8', { fatal: false });
  let totalBytes = 0;
  let decoded = '';

  try {
    while (true) {
      const { done, value } = await reader.read();
      if (done) {
        break;
      }
      if (value) {
        totalBytes += value.byteLength;
        if (totalBytes > maxBytes) {
          await reader.cancel('MAX_RESPONSE_BYTES_EXCEEDED').catch(() => undefined);
          throw new LabApiError({
            kind: 'invalid_response',
            httpStatus: response.status,
            code: 'PAYLOAD_TOO_LARGE',
            message: `服务端响应体超过允许上限（${maxBytes} bytes）。`,
            details: { maxBytes, readBytes: totalBytes },
            traceId: headerTraceId,
            headerTraceId,
            retryable: false,
          });
        }
        decoded += decoder.decode(value, { stream: true });
      }
    }
  } catch (bodyErr) {
    if (bodyErr instanceof LabApiError) {
      throw bodyErr;
    }
    const isTimeout =
      controller.signal.aborted ||
      (bodyErr instanceof Error && bodyErr.name === 'AbortError');
    if (isTimeout) {
      throw new LabApiError({
        kind: 'timeout',
        httpStatus: null,
        code: 'REQUEST_TIMEOUT',
        message: `读取 Lab 后端响应体超时（>${timeoutMs}ms）。`,
        details: { timeoutMs, stage: 'body' },
        traceId: headerTraceId,
        headerTraceId,
        retryable: false,
      });
    }
    throw new LabApiError({
      kind: 'network_unavailable',
      httpStatus: null,
      code: 'BACKEND_UNAVAILABLE',
      message: '读取 Lab 后端响应体时连接中断。',
      details: { reason: bodyErr instanceof Error ? bodyErr.message : 'body read error' },
      traceId: headerTraceId,
      headerTraceId,
      retryable: false,
    });
  } finally {
    try {
      reader.releaseLock();
    } catch {
      // Ignore if lock was already released by cancel/close
    }
  }

  if (controller.signal.aborted) {
    throw new LabApiError({
      kind: 'timeout',
      httpStatus: null,
      code: 'REQUEST_TIMEOUT',
      message: `读取 Lab 后端响应体超时（>${timeoutMs}ms）。`,
      details: { timeoutMs, stage: 'body' },
      traceId: headerTraceId,
      headerTraceId,
      retryable: false,
    });
  }

  decoded += decoder.decode();
  return decoded;
}

export const labApiClient = new LabApiClient();
