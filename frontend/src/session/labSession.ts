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
  lastHealthTraceId: string | null;
  lastDiagnosticTraceId: string | null;
  lastTraceId: string | null;
  lastErrorCode: string | null;
  lastErrorMessage: string | null;
  diagnostics: DiagnosticEntry[];
}

let nextDiagnosticId = 1;
let healthProbeSeq = 0;
let diagProbeSeq = 0;
let healthEpoch = 0;
let activeDiagEpoch = 0;

const state = reactive<LabSessionState>({
  environment: 'OA_KNOWLEDGE_LAB_ISOLATED',
  formalOaIsolated: true,
  apiBasePrefix: '/api/lab/v1',
  authStatus: 'UNAUTHENTICATED_SHELL_ONLY',
  backendState: 'idle',
  lastHealth: null,
  lastHealthTraceId: null,
  lastDiagnosticTraceId: null,
  lastTraceId: null,
  lastErrorCode: null,
  lastErrorMessage: null,
  diagnostics: [],
});

export function useLabSession() {
  function beginHealthProbe(): number {
    healthProbeSeq += 1;
    state.backendState = 'loading';
    state.lastErrorCode = null;
    state.lastErrorMessage = null;
    return healthProbeSeq;
  }

  function beginDiagnosticProbe(): number {
    diagProbeSeq += 1;
    activeDiagEpoch = healthEpoch;
    return diagProbeSeq;
  }

  function invalidatePendingProbes(): void {
    healthProbeSeq += 1;
    diagProbeSeq += 1;
  }

  function setLoading() {
    beginHealthProbe();
  }

  function recordHealthSuccess(health: HealthData, traceId: string, headerTraceId: string | null, seq?: number) {
    if (seq !== undefined && seq !== healthProbeSeq) {
      return;
    }
    healthEpoch += 1;
    state.backendState = 'connected';
    state.lastHealth = health;
    state.lastHealthTraceId = traceId;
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

  function recordDiagnosticExpected404(params: {
    path: string;
    traceId: string;
    headerTraceId: string | null;
    message: string;
    seq?: number;
  }) {
    if (params.seq !== undefined && params.seq !== diagProbeSeq) {
      return;
    }
    state.lastDiagnosticTraceId = params.traceId;
    state.lastTraceId = params.traceId;
    pushDiagnostic({
      method: 'GET',
      path: params.path,
      httpStatus: 404,
      traceId: params.traceId,
      headerTraceId: params.headerTraceId,
      code: 'NOT_FOUND_OR_NOT_VISIBLE',
      message: params.message,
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
    isDiagnostic?: boolean;
    seq?: number;
  }) {
    if (params.isDiagnostic) {
      if (params.seq !== undefined && (params.seq !== diagProbeSeq || activeDiagEpoch !== healthEpoch)) {
        return;
      }
    } else if (!params.expectedDiagnostic && !params.blocked) {
      if (params.seq !== undefined && params.seq !== healthProbeSeq) {
        return;
      }
    }

    if (params.expectedDiagnostic && params.traceId) {
      recordDiagnosticExpected404({
        path: params.path,
        traceId: params.traceId,
        headerTraceId: params.headerTraceId,
        message: params.message,
        seq: params.seq,
      });
      return;
    }

    if (params.unavailable) {
      state.backendState = 'unavailable';
      state.lastHealth = null;
      state.lastHealthTraceId = null;
    } else if (!params.blocked && !params.isDiagnostic) {
      state.backendState = 'error';
      state.lastHealth = null;
      state.lastHealthTraceId = null;
    }

    if (!params.blocked) {
      state.lastTraceId = params.traceId ?? null;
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
    beginHealthProbe,
    beginDiagnosticProbe,
    invalidatePendingProbes,
    setLoading,
    recordHealthSuccess,
    recordDiagnosticExpected404,
    recordFailure,
    resetDiagnostics,
  };
}
