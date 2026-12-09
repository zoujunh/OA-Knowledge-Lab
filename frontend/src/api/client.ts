import {
  LabApiError,
  type ApiFailure,
  type ApiSuccess,
  type HealthData,
  type MappedHttpStatusInfo,
} from '../types/api';

export const LAB_API_PREFIX = '/api/lab/v1/';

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
  [500, { status: 500, label: '服务端内部错误', defaultCode: 'INTERNAL_ERROR', userMessage: 'Lab 服务端处理请求时发生内部错误。', retryable: true }],
  [503, { status: 503, label: '服务暂不可用', defaultCode: 'SERVICE_UNAVAILABLE', userMessage: 'Lab 后端或依赖门禁当前不可用。', retryable: true }],
]);

export function mapHttpStatus(status: number): MappedHttpStatusInfo {
  return (
    STATUS_MAP.get(status) ?? {
      status,
      label: `HTTP ${status}`,
      defaultCode: status >= 500 ? 'INTERNAL_ERROR' : 'REQUEST_FAILED',
      userMessage: `请求失败（HTTP ${status}）。`,
      retryable: status >= 500,
    }
  );
}

export function assertApprovedLabPath(path: string): void {
  if (!path.startsWith(LAB_API_PREFIX) || path.includes('://') || path.includes('..')) {
    throw new LabApiError({
      kind: 'unapproved_route',
      httpStatus: null,
      code: 'UNAPPROVED_API_ROUTE',
      message: `拒绝非 Lab 授权路径：${path}（仅允许 ${LAB_API_PREFIX}*）`,
      retryable: false,
    });
  }
}

export function blockUnopenedFeature(featureName: string, plannedRoute: string): LabApiError {
  return new LabApiError({
    kind: 'unapproved_route',
    httpStatus: null,
    code: 'FEATURE_NOT_OPENED',
    message: `功能 [${featureName}] 尚未开放（需等待 C-00 契约与后端门禁），已阻止向 ${plannedRoute} 发起请求。`,
    retryable: false,
  });
}

function isObject(v: unknown): v is Record<string, unknown> {
  return typeof v === 'object' && v !== null && !Array.isArray(v);
}

export type FetchLike = typeof fetch;

export class LabApiClient {
  private readonly fetchImpl: FetchLike;

  constructor(fetchImpl: FetchLike = globalThis.fetch.bind(globalThis)) {
    this.fetchImpl = fetchImpl;
  }

  async getHealth(): Promise<{ data: HealthData; traceId: string; headerTraceId: string | null }> {
    return this.requestJson<HealthData>('GET', '/api/lab/v1/health');
  }

  async requestJson<T>(
    method: 'GET' | 'POST' | 'PUT' | 'DELETE',
    path: string,
    body?: unknown
  ): Promise<{ data: T; traceId: string; headerTraceId: string | null }> {
    assertApprovedLabPath(path);

    let response: Response;
    try {
      response = await this.fetchImpl(path, {
        method,
        headers: {
          Accept: 'application/json',
          ...(body !== undefined ? { 'Content-Type': 'application/json' } : {}),
        },
        ...(body !== undefined ? { body: JSON.stringify(body) } : {}),
      });
    } catch (networkErr) {
      throw new LabApiError({
        kind: 'network_unavailable',
        httpStatus: 503,
        code: 'BACKEND_UNAVAILABLE',
        message: '无法连接独立 Lab 后端服务，请确认受控后端进程已启动。',
        details: { reason: networkErr instanceof Error ? networkErr.message : 'network error' },
        retryable: true,
      });
    }

    const headerTraceId = response.headers.get('X-Trace-Id');
    let parsed: unknown;
    try {
      parsed = await response.json();
    } catch {
      const mapped = mapHttpStatus(response.status);
      throw new LabApiError({
        kind: response.status >= 500 ? 'network_unavailable' : 'invalid_response',
        httpStatus: response.status,
        code: mapped.defaultCode,
        message: `${mapped.userMessage}（响应体非合法 JSON）`,
        traceId: headerTraceId,
        headerTraceId,
        retryable: mapped.retryable,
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

    const bodyTraceId = typeof parsed.traceId === 'string' && parsed.traceId.length > 0 ? parsed.traceId : headerTraceId;

    if (response.ok && parsed.success === true && 'data' in parsed) {
      const ok = parsed as unknown as ApiSuccess<T>;
      if (!bodyTraceId) {
        throw new LabApiError({
          kind: 'invalid_response',
          httpStatus: response.status,
          code: 'MISSING_TRACE_ID',
          message: '服务端成功响应缺少 traceId。',
          headerTraceId,
          retryable: false,
        });
      }
      return { data: ok.data, traceId: bodyTraceId, headerTraceId };
    }

    const mapped = mapHttpStatus(response.status);
    const fail = parsed as Partial<ApiFailure>;
    const errObj: Record<string, unknown> = isObject(fail.error) ? fail.error : {};
    const code = typeof errObj.code === 'string' && errObj.code.length > 0 ? errObj.code : mapped.defaultCode;
    const message =
      typeof errObj.message === 'string' && errObj.message.length > 0 ? errObj.message : mapped.userMessage;
    const details = isObject(errObj.details) ? errObj.details : {};

    throw new LabApiError({
      kind: 'http_error',
      httpStatus: response.status,
      code,
      message,
      details,
      traceId: bodyTraceId,
      headerTraceId,
      retryable: mapped.retryable,
    });
  }
}

export const labApiClient = new LabApiClient();
