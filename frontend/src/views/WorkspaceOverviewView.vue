<script setup lang="ts">
import { onMounted, onUnmounted, ref } from 'vue';
import { LAB_DIAGNOSTIC_NOT_FOUND_PATH, labApiClient } from '../api/client';
import { useLabSession } from '../session/labSession';
import { LabApiError } from '../types/api';

const {
  state,
  beginHealthProbe,
  beginDiagnosticProbe,
  invalidatePendingProbes,
  recordHealthSuccess,
  recordDiagnosticExpected404,
  recordFailure,
} = useLabSession();
const probeInFlight = ref(false);
const lastDiagProbeResult = ref<{ code: string; httpStatus: number | null; traceId: string | null; message: string; ok: boolean } | null>(null);

async function probeHealth() {
  probeInFlight.value = true;
  const seq = beginHealthProbe();
  try {
    const res = await labApiClient.getHealth();
    recordHealthSuccess(res.data, res.traceId, res.headerTraceId, seq);
  } catch (err) {
    if (err instanceof LabApiError) {
      recordFailure({
        method: 'GET',
        path: '/api/lab/v1/health',
        httpStatus: err.httpStatus,
        traceId: err.traceId,
        headerTraceId: err.headerTraceId,
        code: err.code,
        message: err.message,
        unavailable: err.kind === 'network_unavailable' || err.kind === 'timeout',
        seq,
      });
    }
  } finally {
    probeInFlight.value = false;
  }
}

async function probeDiagnostic404() {
  probeInFlight.value = true;
  const diagSeq = beginDiagnosticProbe();
  try {
    const res = await labApiClient.probeDiagnosticNotFound();
    lastDiagProbeResult.value = {
      code: res.code,
      httpStatus: res.httpStatus,
      traceId: res.traceId,
      message: res.message,
      ok: true,
    };
    recordDiagnosticExpected404({
      path: LAB_DIAGNOSTIC_NOT_FOUND_PATH,
      traceId: res.traceId,
      headerTraceId: res.headerTraceId,
      message: res.message,
      seq: diagSeq,
    });
  } catch (err) {
    if (err instanceof LabApiError) {
      lastDiagProbeResult.value = {
        code: err.code,
        httpStatus: err.httpStatus,
        traceId: err.traceId,
        message: err.message,
        ok: false,
      };
      recordFailure({
        method: 'GET',
        path: LAB_DIAGNOSTIC_NOT_FOUND_PATH,
        httpStatus: err.httpStatus,
        traceId: err.traceId,
        headerTraceId: err.headerTraceId,
        code: err.code,
        message: err.message,
        unavailable: err.kind === 'network_unavailable' || err.kind === 'timeout',
        isDiagnostic: true,
        seq: diagSeq,
      });
    }
  } finally {
    probeInFlight.value = false;
  }
}

onMounted(() => {
  void probeHealth();
});

onUnmounted(() => {
  invalidatePendingProbes();
});
</script>

<template>
  <div class="alert info">
    当前处于 <strong>OA Knowledge Lab 独立前端外壳（C-01）</strong>。仅连接已验收的 A-01 受控接口（<code>/api/lab/v1/health</code>）；
    正式业务写入、Raw/Wiki/检索/实验功能及 API-10 均保持关闭，与正式 OA 系统完全隔离。
  </div>

  <div class="grid-2">
    <section class="card">
      <h2>独立 Lab 会话上下文</h2>
      <div class="kv">
        <div class="kv-label">运行环境</div>
        <div class="mono">{{ state.environment }}</div>
        <div class="kv-label">正式 OA 隔离</div>
        <div>已隔离（formalOaIsolated = {{ state.formalOaIsolated }}）</div>
        <div class="kv-label">授权 API 前缀</div>
        <div class="mono">{{ state.apiBasePrefix }}</div>
        <div class="kv-label">会话认证状态</div>
        <div>{{ state.authStatus }}（未虚构登录/JWT/角色）</div>
      </div>
    </section>

    <section class="card">
      <h2>A-01 后端健康与联调状态</h2>
      <div v-if="state.backendState === 'loading'" class="alert info">正在探测 <code>GET /api/lab/v1/health</code> ...</div>
      <div v-else-if="state.backendState === 'connected' && state.lastHealth" class="kv">
        <div class="kv-label">健康状态</div>
        <div data-testid="health-status">{{ state.lastHealth.status }}</div>
        <div class="kv-label">作用域</div>
        <div class="mono" data-testid="health-scope">{{ state.lastHealth.scope }}</div>
        <div class="kv-label">健康探测 TraceId</div>
        <div class="mono" data-testid="overview-trace-id">{{ state.lastHealthTraceId }}</div>
        <div class="kv-label">诊断探测 TraceId</div>
        <div class="mono" data-testid="overview-diag-trace-id">{{ state.lastDiagnosticTraceId ?? '—' }}</div>
      </div>
      <div v-else-if="state.backendState === 'unavailable'" class="alert err" data-testid="backend-unavailable-alert">
        <strong>后端不可用（{{ state.lastErrorCode }}）</strong>：{{ state.lastErrorMessage }}
      </div>
      <div v-else-if="state.backendState === 'error'" class="alert err" data-testid="backend-error-alert">
        <strong>请求失败（{{ state.lastErrorCode }}）</strong>：{{ state.lastErrorMessage }}
        <div class="mono" v-if="state.lastTraceId">traceId: {{ state.lastTraceId }}</div>
      </div>
      <div v-else class="alert warn">尚未执行后端探测。</div>

      <div class="btn-row">
        <button class="btn primary" type="button" :disabled="probeInFlight" @click="probeHealth" data-testid="btn-probe-health">
          探测 /api/lab/v1/health
        </button>
        <button class="btn" type="button" :disabled="probeInFlight" @click="probeDiagnostic404" data-testid="btn-probe-404">
          验证诊断路径 404 响应
        </button>
      </div>
      <div v-if="lastDiagProbeResult" :class="['alert', lastDiagProbeResult.ok ? 'info' : 'err']" style="margin-top: 12px" data-testid="diag-404-result">
        <strong>诊断探测完成（HTTP {{ lastDiagProbeResult.httpStatus ?? '—' }} · {{ lastDiagProbeResult.code }}）</strong>：
        {{ lastDiagProbeResult.message }}
        <span class="mono" v-if="lastDiagProbeResult.traceId">（traceId: {{ lastDiagProbeResult.traceId }}）</span>
      </div>
    </section>
  </div>
</template>
