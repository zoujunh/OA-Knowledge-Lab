import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router';
import WorkspaceOverviewView from '../views/WorkspaceOverviewView.vue';
import ModulePlaceholderView from '../views/ModulePlaceholderView.vue';
import DiagnosticsView from '../views/DiagnosticsView.vue';
import NotFoundView from '../views/NotFoundView.vue';

export const routes: RouteRecordRaw[] = [
  {
    path: '/',
    name: 'overview',
    component: WorkspaceOverviewView,
    meta: { title: '工作台概览' },
  },
  {
    path: '/raw',
    name: 'raw',
    component: ModulePlaceholderView,
    props: {
      moduleTitle: 'Raw 文档与生命周期管理',
      taskCode: 'C-02.R',
      prerequisites: ['A-02.2 共享事务控制面验收', 'A-05.2 Raw 写路径与同步失效', 'C-00.R 契约冻结'],
      plannedRoute: '/api/lab/v1/documents',
    },
    meta: { title: 'Raw 文档（未开放）' },
  },
  {
    path: '/wiki',
    name: 'wiki',
    component: ModulePlaceholderView,
    props: {
      moduleTitle: 'Wiki 构建与主题发布',
      taskCode: 'C-02.W',
      prerequisites: ['B-03 WikiBuild / Snapshot', 'B-07 发布与双指针切换', 'C-00.W 契约冻结'],
      plannedRoute: '/api/lab/v1/wiki/pages',
    },
    meta: { title: 'Wiki 知识库（未开放）' },
  },
  {
    path: '/retrieval',
    name: 'retrieval',
    component: ModulePlaceholderView,
    props: {
      moduleTitle: '受控检索与证据浏览',
      taskCode: 'C-03',
      prerequisites: ['A-10 检索编排与唯一 QueryRun', 'A-11.1 Raw 证据响应前复核', 'API-10 生成层保持关闭'],
      plannedRoute: '/api/lab/v1/retrieval/query',
    },
    meta: { title: '检索与证据（未开放）' },
  },
  {
    path: '/experiments',
    name: 'experiments',
    component: ModulePlaceholderView,
    props: {
      moduleTitle: '实验 Run 与评测隔离视图',
      taskCode: 'C-03 / A-12.5',
      prerequisites: ['A-12.4 API-11 Run 创建', 'A-12.5 API-13', 'WP-09 Gold 严格隔离不可见'],
      plannedRoute: '/api/lab/v1/runs',
    },
    meta: { title: '实验管理（未开放）' },
  },
  {
    path: '/diagnostics',
    name: 'diagnostics',
    component: DiagnosticsView,
    meta: { title: '诊断与 TraceId 观测' },
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'not-found',
    component: NotFoundView,
    meta: { title: '页面不存在' },
  },
];

export function createLabRouter() {
  return createRouter({
    history: createWebHistory(),
    routes,
  });
}
