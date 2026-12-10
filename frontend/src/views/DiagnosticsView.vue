<script setup lang="ts">
import { useLabSession } from '../session/labSession';

const { state, resetDiagnostics } = useLabSession();
</script>

<template>
  <section class="card">
    <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px">
      <h2 style="margin: 0">请求诊断与 TraceId 观测</h2>
      <button class="btn" type="button" @click="resetDiagnostics" :disabled="state.diagnostics.length === 0">
        清空记录
      </button>
    </div>

    <div v-if="state.diagnostics.length === 0" class="alert info" data-testid="diagnostics-empty">
      当前暂无请求诊断记录（空态）。可在“工作台概览”触发健康探测或错误映射验证。
    </div>

    <table v-else class="table" data-testid="diagnostics-table">
      <thead>
        <tr>
          <th>时间</th>
          <th>方法 / 路径</th>
          <th>HTTP</th>
          <th>错误码 / 结果</th>
          <th>Body TraceId</th>
          <th>Header X-Trace-Id</th>
          <th>说明</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="item in state.diagnostics" :key="item.id">
          <td class="mono">{{ item.timestamp }}</td>
          <td class="mono">{{ item.method }} {{ item.path }}</td>
          <td>{{ item.httpStatus ?? '—' }}</td>
          <td class="mono">{{ item.code }}</td>
          <td class="mono">{{ item.traceId ?? '—' }}</td>
          <td class="mono">{{ item.headerTraceId ?? '—' }}</td>
          <td>{{ item.message }}</td>
        </tr>
      </tbody>
    </table>
  </section>
</template>
