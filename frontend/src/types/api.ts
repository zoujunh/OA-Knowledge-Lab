export interface ApiSuccess<T> {
  success: true;
  data: T;
  traceId: string;
}

export interface ApiErrorBody {
  code: string;
  message: string;
  details: Record<string, unknown>;
}

export interface ApiFailure {
  success: false;
  error: ApiErrorBody;
  traceId: string;
}

export type ApiResponse<T> = ApiSuccess<T> | ApiFailure;

export interface HealthData {
  status: string;
  scope: string;
}

export type LabErrorKind =
  | 'http_error'
  | 'network_unavailable'
  | 'timeout'
  | 'invalid_response'
  | 'unapproved_route';

export interface MappedHttpStatusInfo {
  status: number;
  label: string;
  defaultCode: string;
  userMessage: string;
  retryable: boolean;
}

export class LabApiError extends Error {
  readonly kind: LabErrorKind;
  readonly httpStatus: number | null;
  readonly code: string;
  readonly details: Record<string, unknown>;
  readonly traceId: string | null;
  readonly headerTraceId: string | null;
  readonly retryable: boolean;

  constructor(params: {
    kind: LabErrorKind;
    httpStatus: number | null;
    code: string;
    message: string;
    details?: Record<string, unknown>;
    traceId?: string | null;
    headerTraceId?: string | null;
    retryable?: boolean;
  }) {
    super(params.message);
    this.name = 'LabApiError';
    this.kind = params.kind;
    this.httpStatus = params.httpStatus;
    this.code = params.code;
    this.details = params.details ?? {};
    this.traceId = params.traceId ?? null;
    this.headerTraceId = params.headerTraceId ?? null;
    this.retryable = params.retryable ?? false;
  }
}
