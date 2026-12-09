# P02c / C-01｜Vue 前端工程与会话外壳交付报告

- **项目**：OA Knowledge Lab（`https://github.com/zoujunh/OA-Knowledge-Lab`）
- **任务与阶段**：P02c / C-01（依据 L-025、L-027、WP-07 V0.3-R2 §7.3 & §8.1、WP-06 V0.4 §6 & §12）
- **基线来源**：`bd6d1e5349d7a6d4084e4c2a31a61fc159ee3181`（继承 A-01 核心后端 Web/Bootstrap 源码；注：PR #12 最终 HEAD `8e2b529f1bc4c8ef022fef86dc336dcddbf53c1e` 的独有提交仅为文档与证据归档，并非本分支直接祖先，详见 [P02C_C01_REVIEW_CLOSURE_DELIVERY.md](P02C_C01_REVIEW_CLOSURE_DELIVERY.md)）
- **实施分支**：`p02/c01-frontend-shell`
- **执行方**：Antigravity Pro
- **独立审查**：待 ChatGPT（03）独立审查
- **状态**：READY FOR INDEPENDENT REVIEW（不合并 `main`，未开启任何 `C-02`/`C-03`/`C-04` 或未授权写 API）

---

## 一、工具链与依赖锁定核验

| 组件 | 锁定版本 / 配置 | 说明 |
|---|---|---|
| Node.js | `v24.15.0` | 符合 WP-06 V0.4 §6 Node 24 基线 |
| npm | `11.12.1` | 已生成并提交 `frontend/package-lock.json` |
| `vue` / `vue-router` | `3.5.13` / `4.5.0` | 精确版本锁定 |
| `typescript` / `vue-tsc` | `5.7.3` / `2.2.4` | 严格模式 `strict: true` |
| `vite` / `@vitejs/plugin-vue` | `6.1.0` / `5.2.1` | 绑定 `127.0.0.1:15173`，`strictPort: true`，仅代理 `/api/lab/v1` |
| `vitest` | `3.0.7` | 前端单元测试运行器 |

---

## 二、C-01 实施范围与安全边界

1. **工程与外壳**：
   - `frontend/src/App.vue` + `src/styles.css`：企业知识管理简洁布局，顶部持久展示“独立 Lab 会话（与正式 OA 隔离）”、“认证状态：未配置（外壳阶段）”、实时后端状态徽标与 `traceId`。
   - `frontend/src/router/index.ts`：定义 `/`（工作台概览）、`/raw`（`C-02.R` 未开放）、`/wiki`（`C-02.W` 未开放）、`/retrieval`（`C-03` 未开放、`API-10` 关闭）、`/experiments`（`C-03` 未开放、Gold 不可见）、`/diagnostics`（请求诊断与 `traceId` 观测）与 404 回退。
2. **统一 API Client 与会话隔离**（`src/api/client.ts`、`src/session/labSession.ts`、`src/types/api.ts`）：
   - 仅允许 `/api/lab/v1/` 前缀路径，客户端拒绝旧 `/api/v1/*`、跨主机 URL、路径穿越及浏览器直连 Ollama。
   - 严格解析 A-01 `ApiResponse.Success<T>` / `ApiResponse.Failure`，完整保留服务端响应体 `traceId` 与响应头 `X-Trace-Id`。
   - 映射 `400/401/403/404/405/406/409/413/415/500/503` 及网络不可达（`BACKEND_UNAVAILABLE`）。
   - 未开放功能通过 `blockUnopenedFeature` 在客户端直接拦截（`FEATURE_NOT_OPENED`），不发起网络请求。

---

## 三、自动化与真实浏览器联调证据

1. **TypeScript 与生产构建**（`BUILD_AND_TEST.log`）：
   - `npm run typecheck`（`vue-tsc -b --noEmit`）：PASS（退出码 `0`）。
   - `npm test`（`vitest run`）：**17/17 PASS**（`apiClient.test.ts` 16 项 + `router.test.ts` 1 项，包含全部 HTTP 状态映射、网络不可用、非法信封、非 Lab 路径拦截与未开放功能拦截）。
   - `npm run build`（`vite build`）：PASS（生成 `dist/index.html`、`assets/*.css`、`assets/*.js`）。
2. **真实 A-01 后端 + 真实浏览器联调**：
   - 启动受控 A-01 后端（`127.0.0.1:18080`，`isolated-lab`）与 Vite 开发服务器（`127.0.0.1:15173`，`strictPort: true`）。
   - 真实浏览器访问 `http://127.0.0.1:15173/`：
     - `/` 自动调用真实 `GET /api/lab/v1/health` -> `200 OK`，展示 `UP`、`scope=bootstrap`、服务端 `traceId: 70b2ff1e-8744-42fb-bdb0-ef52ff06fc60`。
     - 触发 `404` 探测（`GET /api/lab/v1/documents`）-> 真实后端返回 `404 NOT_FOUND_OR_NOT_VISIBLE` 与 `traceId: 8459e3f5-55aa-48fe-afad-9b7d08cdc8c9`。
     - 访问 `/raw` 展示 `未开放（C-02.R）` 并验证客户端拦截（`FEATURE_NOT_OPENED`，未发网络请求）。
     - 访问 `/diagnostics` 完整展示上述 3 条诊断记录（截图见 `experiments/evidence/p02c-c01-frontend-shell/browser_diagnostics.png`），浏览器控制台零未捕获错误。
   - 联调结束后已停止两个临时本地服务进程。

---

## 四、C-01 验收矩阵

| 验收项 | 类型 | 状态 | 证据 |
|---|---|---|---|
| 依赖锁文件 | 静态 | **PASS** | `frontend/package-lock.json` |
| TypeScript 类型检查 | 静态 | **PASS** | `BUILD_AND_TEST.log` |
| Vite 生产构建 | 构建 | **PASS** | `BUILD_AND_TEST.log` |
| API Client 与状态映射测试 | Vitest Mock | **PASS**（16/16） | `frontend/tests/apiClient.test.ts` |
| 路由表测试 | Vitest | **PASS**（1/1） | `frontend/tests/router.test.ts` |
| A-01 健康接口与 404 真实联调 | 真实浏览器 + 真实后端 | **PASS** | `browser_diagnostics.png` |
| 未开放功能防误发请求 | 真实浏览器 | **PASS** | `browser_diagnostics.png` |
| 正式 OA 会话隔离 & 无虚假登录 | 源码/UI | **PASS** | `src/session/labSession.ts` |
| `C-02` / `C-03` / `C-04` 业务功能 | 未授权范围 | **NOT OPENED** | 导航标记“未开放”，等待 C-00 与后端门禁 |

---

## 五、已知风险与未开放清单

- **未开放功能**：Raw 文档（`C-02.R`）、Wiki 知识库（`C-02.W`）、检索与证据（`C-03`）、实验管理（`C-03`）、`API-10` 生成层与正式认证（待 WP-04 角色/capability 裁定）。
- **待审查**：提交 ChatGPT（03）独立审查（提供远端分支 `p02/c01-frontend-shell` 与完整 Commit SHA；本机无 `gh` CLI，不手动创建 PR）。
