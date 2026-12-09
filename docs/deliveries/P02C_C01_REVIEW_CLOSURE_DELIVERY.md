# P02c / C-01｜前端工程与会话外壳独立审查整改及集中交付报告

`[Antigravity Pro / C-01 前端工程整改与交付] [P02c / C-01] [基于首轮提交 220286e21e751f8a6ed09d2db78c69c76f41dff4]`

- **项目**：OA Knowledge Lab（`https://github.com/zoujunh/OA-Knowledge-Lab`）
- **任务编号**：P02c / C-01（依据 `AGENTS.md`、`docs/DECISIONS.md` L-025/L-027/L-028、WP-03 V0.3、WP-04 V0.2-R1、WP-06 V0.4、WP-07 V0.3-R2、WP06-D07、P02-D16）
- **实施分支**：`p02/c01-frontend-shell`（Draft PR #14）
- **审查依据**：https://github.com/zoujunh/OA-Knowledge-Lab/pull/14#pullrequestreview-6266553723
- **状态**：READY FOR SECOND INDEPENDENT REVIEW（不合并 `main`，未修改 PR #13 / 后端生产源码，未开启 `C-02`/`C-03`/`C-04` 或 `API-10`）

---

## 1. C01-R01～C01-R06 整改追踪矩阵

| 整改项 | 审查问题摘要 | 整改措施与代码落点 | 验证状态 |
|---|---|---|---|
| **C01-R01** | 仅按 `/api/lab/v1/` 前缀校验，允许非 `GET` 及任意子路径，且 404 探测混用 `/api/lab/v1/documents` | `frontend/src/api/client.ts` 收紧为精确 **Method + Path 白名单**（仅 `GET /api/lab/v1/health` 与专用诊断路径 `GET /api/lab/v1/_diag/nonexistent`）；拒绝 `POST/PUT/DELETE`、原始/编码/双重编码路径穿越、`\`、绝对/协议相对 URL、query/fragment、控制字符，强制 `credentials: 'omit'`、`redirect: 'error'`、`cache: 'no-store'`；`WorkspaceOverviewView.vue` 改用 `probeDiagnosticNotFound()` | **PASS**（`ROUTE-01`～`08` 实测零 `fetch`） |
| **C01-R02** | `OA_LAB_API_PROXY_TARGET` 未严格校验，且缺少非法代理目标启动拒绝测试 | 新增 `frontend/src/config/proxyPolicy.ts` 并在 `frontend/vite.config.ts` 启动期强校验（仅允许未设置/空值或精确 `http://127.0.0.1:18080`，拒绝 `localhost`、非 `18080` 端口、外部/Ollama 地址、凭据、query/fragment/path）；新增 `proxy.on('error')` 将代理 `ECONNREFUSED` 映射为 `503 + X-Lab-Proxy-Error: BACKEND_UNAVAILABLE` | **PASS**（`PROXY-01`～`02` + `npx vite build` 实测 `exit=1` 拒绝启动） |
| **C01-R03** | 首轮版本未完成 P02-D16 精确版本裁定、镜像/安全审计与可重复构建闭环 | `frontend/package.json` 增加 `packageManager` 与 `engines` 精确锁；完成 Node/npm 可执行来源、Windows x64 身份、`package-lock.json`（137/137 integrity）核验、`npm ci --ignore-scripts` 复现、官方 `npm audit` 漏洞扫描与候选批准清单（见第 2、3 节） | **PENDING OWNER APPROVAL**（技术复现已验证，P02-D16 / WP06-D07 待负责人集中批准） |
| **C01-R04** | 成功/失败信封校验不严，失败回退默认错误码，未校验 body/header TraceId 一致性，无超时与断连区分，404 探测误标后端错误 | `client.ts` 严格校验 `HTTP/success` 一致性、`data`、`HealthData`（`status ∈ {UP, DOWN}`, `scope === 'bootstrap'`）、`body.traceId` 必选、body/header `TraceId` 一致、`error.code/message/details` 必选；有限超时 `AbortController(5000ms)`；区分 `BACKEND_UNAVAILABLE`（`httpStatus=null`）、`REQUEST_TIMEOUT`、`INVALID_JSON`、`INVALID_ENVELOPE`、`TRACE_ID_MISMATCH`；`labSession.ts` 对预期 404 保留 `connected` 状态，断连清除陈旧 `lastTraceId` | **PASS**（`RESPONSE-01`～`08`、`NETWORK-01`～`02`、`SESSION-01`、`FEATURE-01`） |
| **C01-R05** | 缺少细粒度安全门禁、协议冲突、超时、代理策略与零 `fetch` 回归测试 | `frontend/tests/apiClient.test.ts` 与 `frontend/tests/proxy.test.ts` 扩充至 **42 项 Vitest**，覆盖 `ROUTE-01`～`08`、`PROXY-01`～`02`、`RESPONSE-01`～`08`、`NETWORK-01`～`02`、`SESSION-01`、`FEATURE-01` | **PASS**（42/42） |
| **C01-R06** | 首轮报告称“已含 PR #12”不精确，且 `tsconfig.tsbuildinfo` 被 Git 跟踪 | 核实 PR #12 HEAD (`8e2b529`) 独有提交仅为文档/证据，核心 `backend/.../web/*.java` Blob 与 `bd6d1e5` 一致；修正首轮报告表述；`.gitignore` 新增 `*.tsbuildinfo` 并执行 `git rm --cached frontend/tsconfig.tsbuildinfo` | **PASS** |

---

## 2. 工具链与依赖安全核验报告（C01-R03）

### 2.1 运行时与构建工具链

| 组件 | 实测版本 / 身份 | 来源与校验说明 |
|---|---|---|
| Node.js | `v24.15.0`（`win32 x64`） | `C:\Program Files\nodejs\node.exe`（Windows x64 官方安装版，符合 WP-06 V0.4 §6 Node 24 基线） |
| npm | `11.12.1` | `C:\Program Files\nodejs\npm.ps1` |
| 项目级版本声明 | `packageManager: "npm@11.12.1"`, `engines: { node: "24.15.0", npm: "11.12.1" }` | 已写入 `frontend/package.json` |
| 核心框架与构建工具 | `vue@3.5.13`, `vue-router@4.5.0`, `typescript@5.7.3`, `vite@6.1.0`, `@vitejs/plugin-vue@5.2.1`, `vue-tsc@2.2.4`, `vitest@3.0.7` | 与首轮一致，未擅自做全量升级 |

### 2.2 依赖来源、锁文件与安全审计

- **Registry 与镜像来源**：当前 npm 配置 `registry = https://registry.npmmirror.com`（国内受限网络环境下用于稳定拉取公开 npm 包）。`package-lock.json` 为 `lockfileVersion: 3`，共 **137** 个条目，**137/137 全部包含 `integrity`（SHA-512）校验摘要**。
- **生命周期脚本与可重复安装**：`package-lock.json` 中仅 `node_modules/esbuild` 与 `node_modules/fsevents`（macOS 可选依赖）声明 `hasInstallScript`。本轮采用 **`npm ci --ignore-scripts`** 完成干净还原（在 `win32 x64` 下安装 88 个包，用时约 4s），避免安装期脚本执行风险。
- **安全审计（`npm audit`）**：
  - `registry.npmmirror.com` 对 `/-/npm/v1/security/audits/quick` 返回 `404 Not Found`（镜像未提供审计接口）。
  - 改用只读 `npm audit --registry=https://registry.npmjs.org --json`（仅发送 `package-lock.json` 中的公开包名与版本号，不发送任何凭据或业务数据），发现 **10 项公开安全通告**（`0 info, 0 low, 5 moderate, 3 high, 2 critical`）：
    - 生产/运行时：`vue`（`3.5.13`，公告范围 `3.2.13 - 3.5.41` high）、`@vue/server-renderer`（`<=3.5.41` high，未用于浏览器端 SSR）。
    - 仅开发/测试期构建链：`vite`（`6.1.0`，`<=6.4.3` high）、`esbuild`（`<=0.24.2` moderate）、`vitest`（`3.0.7`，`<=4.1.10` critical）、`tinypool`（`<=2.1.1` critical）、`@vitest/mocker`（`<=4.1.11` moderate）、`vue-tsc`（`2.2.4`，moderate）、`@vue/language-core`（moderate）、`minimatch`（moderate）。
  - **影响评估与残余风险**：当前 C-01 仅在受控本机 `127.0.0.1:15173` 运行且仅代理 `127.0.0.1:18080`，无外部公网暴露与 SSR 渲染；严格遵守“不得为追求最新版擅自全量升级”的约束，本轮保持 `package-lock.json` 锁定版本不变，并将最小升级候选提交负责人集中裁定。

---

## 3. P02-D16 与 WP06-D07 负责人集中批准清单（待裁定）

| 序号 | 裁定项 | 候选方案（当前实测基线） | 最小升级候选（若负责人要求清零 Audit） |
|---:|---|---|---|
| 1 | **Node / npm 精确版本** | `Node.js 24.15.0`（`win32 x64`） + `npm 11.12.1` | 保持当前 |
| 2 | **Vue / Vite 等核心依赖组合** | `vue@3.5.13`、`vue-router@4.5.0`、`typescript@5.7.3`、`vite@6.1.0`、`@vitejs/plugin-vue@5.2.1`、`vue-tsc@2.2.4`、`vitest@3.0.7` | 若须消除高危/严重公告，可授权单独评估升级至 `vue@>=3.5.42`、`vite@>=6.4.4`、`vitest@>=4.1.11`（需另行验证兼容） |
| 3 | **依赖下载来源** | `registry.npmmirror.com` 下载（配合 `package-lock.json` 137/137 SHA-512 `integrity`）+ `registry.npmjs.org` 只读审计 | 保持当前或改回官方源 |
| 4 | **项目级版本锁定方案** | `package.json` `packageManager` + `engines` + `package-lock.json`（v3）+ `npm ci --ignore-scripts` | 保持当前 |
| 5 | **开发服务器及代理边界** | Vite dev 绑定 `127.0.0.1:15173`（`strictPort: true`），仅代理 `/api/lab/v1` 至精确 `http://127.0.0.1:18080`（非法目标启动即失败） | 保持当前 |
| 6 | **构建与本机预览方案** | `vue-tsc -b && vite build` 生成 `dist/`；`vite preview` 仅作本机静态产物核验，不作为生产部署方案 | 保持当前 |
| 7 | **安全审计结果及残余风险** | 接受开发/测试链 10 项通告在受控回环隔离下的残余风险，并强制 `npm ci --ignore-scripts` | 若不接受，需在 P02-D16 批准上述最小安全补丁版本 |
| 8 | **P02-D16 & WP06-D07 关闭依据** | 本报告第 2 节实测数据、`FINAL_BUILD_AND_TEST.log` 与 `frontend/package-lock.json` | 经负责人签批后正式关闭 |

---

## 4. 最终构建、自动化测试与真实浏览器联调结果

### 4.1 构建与自动化回归（实测日志：`experiments/evidence/p02c-c01-r1-closure/FINAL_BUILD_AND_TEST.log`）

- **`npm ci --ignore-scripts`**：PASS（`added 88 packages`，退出码 `0`）
- **`npm run typecheck`（`vue-tsc -b --noEmit`）**：PASS（退出码 `0`）
- **`npm test`（`vitest run`）**：**3 个测试文件 / 42 项用例全部通过**（`Passed: 42, Failed: 0, Skipped: 0`，退出码 `0`）：
  - `tests/apiClient.test.ts`：**29 项**（`ROUTE-01`～`08`、`RESPONSE-01`～`08`、`NETWORK-01`～`02`、`SESSION-01`、`FEATURE-01`）
  - `tests/proxy.test.ts`：**12 项**（`PROXY-01`～`02`）
  - `tests/router.test.ts`：**1 项**
- **`npm run build`（`vue-tsc -b && vite build`）**：PASS（退出码 `0`，产物 `dist/index.html 0.43 kB`、`dist/assets/index-C930mgx6.css 3.36 kB`、`dist/assets/index-TLv2oFuu.js 100.72 kB`）
- **非法代理目标拒绝 CLI 实测**：设置 `OA_LAB_API_PROXY_TARGET=http://127.0.0.1:11434` 后执行 `npx vite build --mode development`，立即报错退出（`invalid_proxy_exit=1`），无静默回退。

### 4.2 真实 A-01 后端 + 真实浏览器联调（12/12 项全通过）

启动受控 A-01 后端（`127.0.0.1:18080`，`SPRING_PROFILES_ACTIVE=lab`，`OA_LAB_RUNTIME_IDENTITY=isolated-lab`）与 Vite 开发服务器（`127.0.0.1:15173`，`strictPort: true`）：

1. **首页加载与健康接口**：`GET http://127.0.0.1:15173/api/lab/v1/health` 返回 `HTTP 200 OK`，`data = { status: "UP", scope: "bootstrap" }`，响应体 `traceId` 与响应头 `X-Trace-Id` 完全一致（例如 `538e75b8-6bc4-45fc-857a-019a3cdfaf8f`、`cf2ee0ad-043f-4620-b57e-46cb2be76819`），界面正确显示 `UP`、`bootstrap` 与 `后端在线 (bootstrap)`（见 `browser_healthy_home.png`）。
2. **专用诊断 404 探测**：点击「验证诊断路径 404 响应」触发 `GET /api/lab/v1/_diag/nonexistent` -> 真实后端返回 `HTTP 404`、`NOT_FOUND_OR_NOT_VISIBLE` 与真实服务端 `traceId`（`2d3991d9-3bad-4b9a-bfea-ffa342f5d92a` / `b14e1589-66a8-4069-848d-de82ba66196b`），顶部后端连接徽标保持 `后端在线 (bootstrap)`。
3. **未开放模块零请求**：访问 `/raw`、`/wiki`、`/retrieval`、`/experiments` 均显示“未开放”占位；在 `/raw` 点击拦截验证产生 `FEATURE_NOT_OPENED` 本地记录（无伪造 `traceId`），网络抓包确认零业务请求，切至 `/wiki` 后提示自动重置。
4. **SPA 路由刷新与未知路由**：`/diagnostics` 刷新返回 `200` 并正常渲染；`/unknown-route-test` 正确命中 404 回退页。
5. **后端停止与恢复**：停止 `18080` 后端后刷新首页，Vite 代理返回 `503 + X-Lab-Proxy-Error: BACKEND_UNAVAILABLE`，页面正确显示 `后端不可用（BACKEND_UNAVAILABLE）` 且无陈旧 `traceId`（见 `browser_backend_unavailable.png`）；重启 `18080` 后端后点击健康探测，立即恢复 `200 UP`（`traceId: 81707ab8-653c-4ca4-816c-c0678215d0e1`，见 `browser_recovery_diagnostics.png`）。
6. **隔离与控制台**：全部请求均在 `127.0.0.1:15173`，零未捕获 Console/Page 错误，未访问正式 OA、Ollama（`11434`）或外部服务。联调结束后已停止全部临时进程，`18080` 与 `15173` 端口监听数均为 `0`。

---

## 5. Git 基线核验与最终验收矩阵（C01-R06）

- **PR #12 与当前分支关系**：`git merge-base --is-ancestor 8e2b529f1bc4c8ef022fef86dc336dcddbf53c1e HEAD` 返回 `False`。`8e2b529` 相对于当前基线仅多出 1 笔文档与证据归档提交（`docs(p02a-a01): complete round-2 build, Tomcat HTTP regression, and SHA-256 evidence closure`），核心 `backend/src/main/java/com/oaknowledgelab/backend/web/*.java` 源码 Blob 完全一致；未盲目合并 PR #12，亦未修改 PR #13。

| 验收领域 | 状态 | 必需证据 |
|---|---|---|
| Git 基线与代码继承 | **PASS** | `bd6d1e5` / `8e2b529` 祖先与 Blob 核验 |
| 工具链版本与准入候选 | **BLOCKED (待 P02-D16 裁定)** | 本报告第 2、3 节 |
| 依赖复现与锁文件 | **PASS** | `package-lock.json` + `npm ci --ignore-scripts` |
| 依赖安全审计 | **PASS (带残余风险登记)** | `npm audit --registry=https://registry.npmjs.org`（10 项通告已分析并登记） |
| Vue 工程与生产构建 | **PASS** | `FINAL_BUILD_AND_TEST.log`（`vue-tsc` & `vite build` 退出码 `0`） |
| API Client 安全门禁 | **PASS** | `client.ts` Method+Path 白名单 + `ROUTE-01`～`08` |
| 网络隔离与代理拒绝 | **PASS** | `proxyPolicy.ts` + `PROXY-01`～`02` + `vite build` 非法目标退出码 `1` |
| 统一响应与 TraceId 校验 | **PASS** | `RESPONSE-01`～`08` + 真实浏览器 `200`/`404` 实测 |
| 会话隔离与未开放模块 | **PASS** | `SESSION-01`、`FEATURE-01`、4 个模块零业务请求 |
| 后端断连、超时及恢复 | **PASS** | `NETWORK-01`～`02` + 真实启停截图与诊断记录 |
| 真实浏览器与 Console | **PASS** | 3 张截图 + 0 未捕获 Console/Page 异常 |

---

## 6. 交付文件 SHA-256 清单

- `b2cc597502c7e0a2e88b490f25e6d75539c1930f7182b6e60439c709476a4550` `.gitignore`
- `7cdcaaa100e28f6483ed429a0867f124b199d4c92ea9845e945ff43f6eb5f75d` `frontend/package.json`
- `7c26f610ba0b525a95ed421129ee42e89ac35e5235104d91f467bc7ad8fc9b098` `frontend/package-lock.json`
- `cc77b3e3dd9a3b1a32239988532471befa37e126e6121c2bf425155b2218ac45` `frontend/vite.config.ts`
- `d8fe2ef258af11ccbf07b8db85671c4aad98d85efdf57bacfb848657b0569e4a` `frontend/src/config/proxyPolicy.ts`
- `b93930a8c99bd27550e576bbee81b8938aac40e16df3e7903187cb2e8f80169f` `frontend/src/types/api.ts`
- `2c34db93d89607e1ecad54abbfb7d0966fd9648528d997ea64ba1ee3e3f81466` `frontend/src/api/client.ts`
- `b9b73362005f936f3b0f4399124eaabed1434024e3ac2c65855ebeea0680b1a3` `frontend/src/session/labSession.ts`
- `9fe9a3efe1aa86472632abb879d9d442c38bf6118216cc4bb3b8087cffd27c0f` `frontend/src/views/WorkspaceOverviewView.vue`
- `5f16fa2deb4c60b79d9e1cfbee02eef27d62fb9687c511718bd4cbc04ca16669` `frontend/src/views/ModulePlaceholderView.vue`
- `1ee4d7c82be876aeca26ef087d572620a6519faf8c32434991bb6a2b7ab2db73` `frontend/tests/apiClient.test.ts`
- `ed7f41a028ffbf74a2f9ed9520ed563af496d1a52dd434457d81987b6c5cca21` `frontend/tests/proxy.test.ts`
- `4b28a2c8d569c403596fea26cd946caf1d5c93a492e15a9f56ba9f2a4ea9326a` `frontend/tests/router.test.ts`
- `617ed8b8cdf16b05a22b21ef0f3c79e66873c80487a75c9ed0413adfadac1fe1` `docs/deliveries/P02C_C01_FRONTEND_SHELL_DELIVERY.md`
- `38753c1f1d6532c727f6c3a4216573815e397e9719222f0d3456da76b7b27141` `experiments/evidence/p02c-c01-r1-closure/FINAL_BUILD_AND_TEST.log`
- `563b6dedfe0fc0f8fec906943f43ba863b89eecc10f4409b6c373c084f5a3ae6` `experiments/evidence/p02c-c01-r1-closure/browser_healthy_home.png`
- `a29a7c6b6c5f9b9a25aded4dbdcfd9f193af7d7ccb06a99d3e8edaf9a3fd5d35` `experiments/evidence/p02c-c01-r1-closure/browser_backend_unavailable.png`
- `eacc6dcf6ab78421fc66642aba31ee9d0184e3f2a31d3d9d32397e1b4697f204` `experiments/evidence/p02c-c01-r1-closure/browser_recovery_diagnostics.png`
