<script setup lang="ts">
import { computed } from 'vue';
import { RouterLink, RouterView } from 'vue-router';
import { useLabSession } from './session/labSession';

const { state } = useLabSession();

const backendBadgeClass = computed(() => {
  switch (state.backendState) {
    case 'connected':
      return 'ok';
    case 'unavailable':
    case 'error':
      return 'err';
    default:
      return 'warn';
  }
});

const backendLabel = computed(() => {
  switch (state.backendState) {
    case 'loading':
      return '后端检查中';
    case 'connected':
      return `后端在线 (${state.lastHealth?.scope ?? 'bootstrap'})`;
    case 'unavailable':
      return '后端不可用';
    case 'error':
      return `请求失败 (${state.lastErrorCode ?? 'ERROR'})`;
    default:
      return '尚未探测后端';
  }
});
</script>

<template>
  <div class="layout">
    <aside class="sidebar">
      <div class="brand">
        <div class="brand-title">OA Knowledge Lab</div>
        <div class="brand-sub">C-01 独立实验台外壳</div>
      </div>

      <nav class="nav-group" aria-label="主导航">
        <RouterLink class="nav-link" to="/">
          <span>工作台概览</span>
          <span class="nav-tag">已启用</span>
        </RouterLink>
        <RouterLink class="nav-link" to="/raw">
          <span>Raw 文档</span>
          <span class="nav-tag">未开放</span>
        </RouterLink>
        <RouterLink class="nav-link" to="/wiki">
          <span>Wiki 知识库</span>
          <span class="nav-tag">未开放</span>
        </RouterLink>
        <RouterLink class="nav-link" to="/retrieval">
          <span>检索与证据</span>
          <span class="nav-tag">未开放</span>
        </RouterLink>
        <RouterLink class="nav-link" to="/experiments">
          <span>实验管理</span>
          <span class="nav-tag">未开放</span>
        </RouterLink>
        <RouterLink class="nav-link" to="/diagnostics">
          <span>诊断与 TraceId</span>
          <span class="nav-tag">已启用</span>
        </RouterLink>
      </nav>
    </aside>

    <div class="main-col">
      <header class="topbar">
        <div class="badges">
          <span class="badge ok" data-testid="isolation-badge">独立 Lab 会话（与正式 OA 隔离）</span>
          <span class="badge warn">认证状态：未配置（外壳阶段）</span>
          <span class="badge" :class="backendBadgeClass" data-testid="backend-status-badge">{{ backendLabel }}</span>
        </div>
        <div class="mono" data-testid="topbar-trace-id">
          traceId: {{ state.lastTraceId ?? '—' }}
        </div>
      </header>

      <main class="content">
        <RouterView />
      </main>
    </div>
  </div>
</template>
