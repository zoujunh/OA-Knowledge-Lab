<script setup lang="ts">
import { ref, watch } from 'vue';
import { blockUnopenedFeature } from '../api/client';
import { useLabSession } from '../session/labSession';

const props = defineProps<{
  moduleTitle: string;
  taskCode: string;
  prerequisites: string[];
  plannedRoute: string;
}>();

const { recordFailure } = useLabSession();
const blockedMessage = ref<string | null>(null);

watch(
  () => props.plannedRoute,
  () => {
    blockedMessage.value = null;
  }
);

function testGuard() {
  const err = blockUnopenedFeature(props.moduleTitle, props.plannedRoute);
  blockedMessage.value = err.message;
  recordFailure({
    method: 'GUARDED',
    path: props.plannedRoute,
    httpStatus: null,
    traceId: null,
    headerTraceId: null,
    code: err.code,
    message: err.message,
    blocked: true,
  });
}
</script>

<template>
  <section class="card">
    <h2>{{ moduleTitle }} <span class="badge warn">未开放（{{ taskCode }}）</span></h2>
    <div class="alert warn">
      该功能模块尚未获得 C-00 契约冻结与后端门禁验收，当前仅保留导航外壳占位，<strong>不会发起任何未授权业务请求</strong>，亦不展示虚假业务数据。
    </div>

    <div class="kv" style="margin-top: 14px">
      <div class="kv-label">规划任务</div>
      <div class="mono">{{ taskCode }}</div>
      <div class="kv-label">受控规划路径</div>
      <div class="mono">{{ plannedRoute }}（当前禁止调用）</div>
      <div class="kv-label">前置依赖</div>
      <div>
        <ul style="margin: 0; padding-left: 18px">
          <li v-for="item in prerequisites" :key="item">{{ item }}</li>
        </ul>
      </div>
    </div>

    <div class="btn-row">
      <button class="btn" type="button" @click="testGuard" data-testid="btn-test-unopened-guard">
        验证未开放拦截（不发网络请求）
      </button>
    </div>

    <div v-if="blockedMessage" class="alert err" style="margin-top: 12px" data-testid="unopened-guard-alert">
      {{ blockedMessage }}
    </div>
  </section>
</template>
