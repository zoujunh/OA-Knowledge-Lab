<script setup lang="ts">
import { RouterLink } from 'vue-router';
</script>

<template>
  <section class="card">
    <h2>页面不存在（404）</h2>
    <div class="alert warn">当前前端路由未匹配任何已注册的 Lab 外壳页面。</div>
    <div class="btn-row">
      <RouterLink class="btn primary" to="/">返回工作台概览</RouterLink>
    </div>
  </section>
</template>
