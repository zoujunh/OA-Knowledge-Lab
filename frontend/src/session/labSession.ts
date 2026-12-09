import { reactive, readonly } from 'vue';
import type { HealthData } from '../types/api';

export type BackendConnectionState = 'idle' | 'loading' | 'connected' | 'unavailable' | 'error';

export interface DiagnosticEntry {
  id: number;
  timestamp: string;
  method: string;
  path: string;
  httpStatus: number | null;
  traceId: string | null;
  headerTraceId: string | null;
  code: string;
  message: string;
  outcome: 'ok' | 'blocked' | 'error';
}

interface LabSessionState {
  environment: 'OA_KNOWLEDGE_LAB_ISOLATED';
  formalOaIsolated: true;
  apiBasePrefix: '/api/lab/v1';
  authStatus: 'UNAUTHENTICATED_SHELL_ONLY';
  backendState: BackendConnectionState;
  lastHealth: HealthData | null;
  lastTraceId: string | null;
  lastErrorCode: string | null;
  lastErrorMessage: string | null;
  diagnostics: DiagnosticEntry[];
}

let nextDiagnosticId = 1;

const state = reactive<LabSessionState>({
  environment: 'OA_KNOWLEDGE_LAB_ISOLATED',
  formalOaIsolated: true,
  apiBasePrefix: '/api/lab/v1',
  authStatus: 'UNAUTHENTICATED_SHELL_ONLY',
  backendState: 'idle',
  lastHealth: null,
  lastTraceId: null,
  lastErrorCode: null,
  lastErrorMessage: null,
  diagnostics: [],
});

export function useLabSession() {
  function setLoading() {
    state.backendState = 'loading';
    state.lastErrorCode = null;
    state.lastErrorMessage = null;
  }

  function recordHealthSuccess(health: HealthData, traceId: string, headerTraceId: string | null) {
    state.backendState = 'connected';
    state.lastHealth = health;
    state.lastTraceId = traceId;
    state.lastErrorCode = null;
    state.lastErrorMessage = null;
    pushDiagnostic({
      method: 'GET',
      path: '/api/lab/v1/health',
      httpStatus: 200,
      traceId,
      headerTraceId,
      code: 'OK',
      message: `status=${health.status}, scope=${health.scope}`,
      outcome: 'ok',
    });
  }

  function recordFailure(params: {
    method: string;
    path: string;
    httpStatus: number | null;
    traceId: string | null;
    headerTraceId: string | null;
    code: string;
    message: string;
    unavailable?: boolean;
    blocked?: boolean;
    expectedDiagnostic?: boolean;
  }) {
    if (params.unavailable) {
      state.backendState = 'unavailable';
    } else if (!params.blocked && !params.expectedDiagnostic) {
      state.backendState = 'error';
    }
    if (params.traceId) {
      state.lastTraceId = params.traceId;
    } else if (!params.expectedDiagnostic && !params.blocked) {
      state.lastTraceId = null;
    }
    if (!params.expectedDiagnostic) {
      state.lastErrorCode = params.code;
      state.lastErrorMessage = params.message;
    }
    pushDiagnostic({
      method: params.method,
      path: params.path,
      httpStatus: params.httpStatus,
      traceId: params.traceId,
      headerTraceId: params.headerTraceId,
      code: params.code,
      message: params.message,
      outcome: params.blocked ? 'blocked' : 'error',
    });
  }

  function pushDiagnostic(entry: Omit<DiagnosticEntry, 'id' | 'timestamp'>) {
    state.diagnostics.unshift({
      id: nextDiagnosticId++,
      timestamp: new Date().toISOString(),
      ...entry,
    });
    if (state.diagnostics.length > 20) {
      state.diagnostics.length = 20;
    }
  }

  function resetDiagnostics() {
    state.diagnostics.splice(0, state.diagnostics.length);
  }

  return {
    state: readonly(state),
    setLoading,
    recordHealthSuccess,
    recordFailure,
    resetDiagnostics,
  };
}
