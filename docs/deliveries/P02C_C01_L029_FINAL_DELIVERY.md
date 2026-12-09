# P02c / C-01｜L-029 集中安全整改、工具链准入与最终交付报告

`[Antigravity Pro / C-01 前端工程与安全整改] [P02c / C-01] [基线 9bc2aa26330b5c71ed8158ce72b327a1196803eb]`

- **项目**：OA Knowledge Lab（`https://github.com/zoujunh/OA-Knowledge-Lab`）
- **任务编号**：P02c / C-01（依据 `AGENTS.md`、L-025、L-027、L-029 D01～D08、WP-03 V0.3、WP-04 V0.2-R1、WP-06 V0.4、WP-07 V0.3-R2）
- **实施分支**：`p02/c01-frontend-shell`（Draft PR #14）
- **管理起点 SHA**：`9bc2aa26330b5c71ed8158ce72b327a1196803eb`（L-029 归档）
- **交付状态**：**READY FOR FINAL INDEPENDENT REVIEW**（P02-D16 / WP06-D07 待独立复审与负责人正式确认，不合并 `main`，未修改 PR #13 / 后端源码 / 数据库）

---

## 1. G0-04 与保护边界核验

- **本地工作树**：独立隔离工作树 `<WORKTREE_ROOT>`，从 `220286e21e751f8a6ed09d2db78c69c76f41dff4` 正常 `--ff-only` 同步至 `9bc2aa26330b5c71ed8158ce72b327a1196803eb`，未使用 `reset --hard`、`clean -fd` 或 `force push`。
- **受保护远端基线**（执行前 `git ls-remote origin`）：
  - `refs/heads/main`: `6e50bbcc2002dd9b3abd046b39093d3cbe6af429`
  - `refs/heads/p02/a02-1-g0-06-authorized`: `bd6d1e5349d7a6d4084e4c2a31a61fc159ee3181`
  - `refs/heads/p02/a02-2-shared-transaction-runtime`: `f45f823e0629437c662faebc3db7eea1eaff33ae`
  - `refs/heads/p02/c01-frontend-shell`: `9bc2aa26330b5c71ed8158ce72b327a1196803eb`

---

## 2. L-029 D01～D08 执行追踪矩阵

| 决策项 | L-029 要求摘要 | 本轮实际执行与证据 | 状态 |
|---|---|---|---|
| **D01** | 保留 Node.js 24.15.0 / npm 11.12.1，补充发行身份与摘要核验 | 实测 `v24.15.0`（`win32 x64`）、`npm 11.12.1`；`node.exe` SHA-256 `3331E1FFE19874215472217C5E94F5A0C6D8E18C4AC7111D3937AA0AD5E9B4A5` 与 `nodejs.org/dist/v24.15.0/SHASUMS256.txt` 完全一致（2026-04-15 官方发布） | **PASS** |
| **D02** | Vue、Vite、Vitest、vue-tsc 及必要传递依赖最小兼容安全升级 | 升级至 `vue@3.5.47`、`vite@6.4.6`、`@vitejs/plugin-vue@5.2.4`、`vitest@4.1.12`、`vue-tsc@3.4.1`（保留 `vue-router@4.5.0`、`typescript@5.7.3`） | **PASS** |
| **D03** | 关闭适用 Critical/High，逐项记录剩余风险 | 升级后官方 `npm audit` 返回 **0 vulnerabilities**（Critical=0, High=0, Moderate=0, Low=0, Info=0） | **PASS** |
| **D04** | 允许官方源或镜像安装，官方源安全审计并归档原始 JSON | 归档 `pre-upgrade-npm-audit.json`（exit=1, 10 项）与 `post-upgrade-npm-audit.json`（exit=0, 0 项） | **PASS** |
| **D05** | 保留精确版本、`packageManager`、`engines`、`lockfile`、`npm ci --ignore-scripts` | `package.json` 全精确版本、`packageManager: "npm@11.12.1"`、`engines`、`npm ci --ignore-scripts` exit=0 | **PASS** |
| **D06** | 仅回环 `127.0.0.1:15173`、`strictPort`、固定 `127.0.0.1:18080`、不批准生产部署 | `vite.config.ts` 与 `proxyPolicy.ts` 强校验；`vite preview` 显式隔离 `/api/` 返回 `404 PREVIEW_PROXY_DISABLED` | **PASS** |
| **D07** | 修复完整超时、健康状态、代理入口、诊断语义、浏览器证据及脱敏 | 完成 C01-R02/R04/R05 全部代码整改与 38/38 Vitest + 真实浏览器联调 | **PASS** |
| **D08** | 最终精确版本与 P02-D16/WP06-D07 须经独立复审与负责人确认 | 形成第 5 节集中批准清单，未自行宣布关闭或开启后续业务模块 | **PENDING OWNER APPROVAL** |

---

## 3. Phase A & B｜漏洞追踪与依赖安全升级矩阵

升级前基线 (`pre-upgrade-npm-audit.json`, exit=1) 共报告 10 项包级通告（5 moderate, 3 high, 2 critical）；升级后 (`post-upgrade-npm-audit.json`, exit=0) **全部清零（0 vulnerabilities）**：

| Package | 升级前版本 | 升级后版本 | 原通告编号 / 等级 | 原受影响区间 | 适用性与修复方案 | 升级后状态 |
|---|---|---|---|---|---|---|
| `vue` / `@vue/server-renderer` | `3.5.13` | `3.5.47` | `GHSA-g2v6-rqmx-r4w6` (**high**) | `<=3.5.41` | 虽未启用 SSR，仍升级至 `3.5.47` 彻底关闭高危 | **FIXED** |
| `vite` | `6.1.0` | `6.4.6` | `GHSA-p9ff-h696-f583`、`GHSA-587h-7wmj-h5pm` 等 (**high/moderate/low**) | `<=6.4.3` | 本地 dev server 受影响，升级至 6.x 安全补丁 `6.4.6` | **FIXED** |
| `esbuild`（传递） | `0.24.2` | 随 `vite@6.4.6` 升级 | `GHSA-67mh-4wv8-2f99` (**moderate**) | `<=0.24.2` | 本地 dev 构建链传递依赖，随 `vite@6.4.6` 关闭 | **FIXED** |
| `vitest` / `tinypool` | `3.0.7` | `4.1.12` | `GHSA-5xrq-8626-4rwp`、`GHSA-5gmw-xhrv-c9v3`、`GHSA-85c8-ppgw-ccpr` (**critical**) | `vitest <=4.1.10`, `tinypool <=2.1.1` | 选 `vitest@4.1.12`（兼容 `vite@^6.0.0`）同步消除 `3.2.7` 仍残留的 `@vitest/mocker` 中危 | **FIXED** |
| `@vitest/mocker`（传递） | `3.0.7` | 随 `vitest@4.1.12` 升级 | `GHSA-82fw-gwwq-j7x9`、`GHSA-qxg6-89mg-rqv8` (**moderate**) | `<4.1.12` | 测试运行期依赖，随 `vitest@4.1.12` 关闭 | **FIXED** |
| `vue-tsc` / `@vue/language-core` / `minimatch` | `2.2.4` | `3.4.1` | `GHSA-g3hv-75wg-m249`、`GHSA-c859-jr93-m5j4` (**moderate**) | `@vue/language-core <=3.0.1` | 类型检查工具链依赖，升级 `vue-tsc@3.4.1`（兼容 `typescript>=5.0.0`）关闭 | **FIXED** |

- **跨主版本说明**：`vitest` 从 `3.0.7` 升至 `4.1.12`、`vue-tsc` 从 `2.2.4` 升至 `3.4.1`。原因：`vitest@3.2.7` 仍保留 `@vitest/mocker <4.1.12` 中危公告，`vue-tsc@3.0.11` 仍保留 `minimatch` 中危公告；`vitest@4.1.12` 官方 `peerDependencies` 声明兼容 `vite: "^6.0.0 || ^7.0.0 || ^8.0.0"`，`vue-tsc@3.4.1` 声明兼容 `typescript: ">=5.0.0"`，全部现有测试与构建无破坏性调整通过。

---

## 4. Phase C～E｜代码安全与语义整改摘要

1. **C01-R02 代理入口与凭据脱敏（`proxyPolicy.ts`、`vite.config.ts`）**：
   - 新增 `isApprovedProxyRequest(method, url)`，Vite `configureServer` 中间件与 `server.proxy.bypass` 双重拦截：仅放行精确 `GET /api/lab/v1/health` 与 `GET /api/lab/v1/_diag/nonexistent`，其余 `/api/*` 路径、非 `GET` 方法、query/fragment/遍历/编码变体直接返回 `403 UNAPPROVED_PROXY_REQUEST`，不转发后端。
   - `resolveApprovedProxyTarget` 错误信息彻底脱敏，不回显原始 URL 中的用户名、密码、query 或畸形字符串（实测 `L029-PROXY-05`）。
   - `configurePreviewServer` 显式阻断 `/api/*`，返回 `404 PREVIEW_PROXY_DISABLED`（实测 `X-Lab-Preview-Isolation: NO_BACKEND_PROXY`）。
2. **C01-R04 完整请求超时（`client.ts`）**：
   - 将 `clearTimeout(timer)` 移至外层 `try ... finally`，确保 `AbortController` 超时覆盖 `fetch()` 请求头等待 **以及** `await response.text()` 响应体完整读取，并设置 `MAX_RESPONSE_BYTES = 1024 * 1024`。
   - 响应体读取期间触发 `AbortError` 或 `controller.signal.aborted` 时准确映射为 `REQUEST_TIMEOUT`（不再误报为 `INVALID_JSON`），测试 `L029-TIMEOUT-01`～`04` 全通过。
3. **Phase E 健康契约、TraceId 隔离与诊断 404（`client.ts`、`labSession.ts`、`WorkspaceOverviewView.vue`）**：
   - `ALLOWED_HEALTH_STATUSES` 收紧为仅 `Set(['UP'])`（拒绝 `DOWN`），且 `getHealth()` 要求 `httpStatus === 200`。
   - `labSession.ts` 拆分 `lastHealthTraceId` 与 `lastDiagnosticTraceId`，并引入单调 `healthProbeSeq` 防止过期异步探测覆盖新状态；健康失败清除陈旧 `lastHealth` 与 `lastHealthTraceId`；预期诊断 404 严格核验 `HTTP 404 + NOT_FOUND_OR_NOT_VISIBLE + 合法失败信封 + 非空 traceId`。

---

## 5. Phase J｜P02-D16 & WP06-D07 最终候选批准清单（PENDING OWNER APPROVAL）

| 裁定项目 | 最终提交内容 |
|---|---|
| **Node.js** | `v24.15.0`（`win32 x64`，`node.exe` SHA-256 `3331E1FFE19874215472217C5E94F5A0C6D8E18C4AC7111D3937AA0AD5E9B4A5`，与官方 `SHASUMS256.txt` 一致） |
| **npm** | `11.12.1` |
| **Vue / Vue Router** | `vue@3.5.47`、`vue-router@4.5.0` |
| **TypeScript / vue-tsc** | `typescript@5.7.3`、`vue-tsc@3.4.1` |
| **Vite / Plugin / Vitest** | `vite@6.4.6`、`@vitejs/plugin-vue@5.2.4`、`vitest@4.1.12` |
| **Registry** | 拉取源 `https://registry.npmmirror.com`（全量 `integrity` SHA-512 校验）+ 安全审计源 `https://registry.npmjs.org` |
| **Lockfile** | `frontend/package-lock.json`（v3，SHA-256 `341E7674ACC42C1231712AD2B97353157E2530444801D966CBC2B5F9CCC66E88`） |
| **Installation** | `npm ci --ignore-scripts`（exit=0） |
| **Security** | 升级前 10 项（2 critical, 3 high, 5 moderate）-> 升级后 **0 vulnerabilities**（exit=0） |
| **Local Runtime & Preview** | 仅 `127.0.0.1:15173`（`strictPort: true`）代理精确两条 GET 至 `http://127.0.0.1:18080`；`vite preview` 仅作本机静态产物核验且禁用 `/api/` 代理 |
| **Residual Risks** | 仅限受控本机开发/测试外壳，未批准生产部署；同步 `JSON.parse` 无法强制中断超大单帧 CPU 解析（已由 1 MiB 上限缓解）；`C-02/C-03/C-04` 与 `API-10` 保持关闭 |
| **Final Build** | `npm ci --ignore-scripts` (0) / `typecheck` (0) / `vitest` (38/38 PASS) / `build` (0) |

---

## 6. Phase K｜最终独立验收矩阵

| 门禁 | 状态 | 实际证据 |
|---|---|---|
| `G0-04` | **PASS** | 隔离工作树 `--ff-only` 至 `9bc2aa26330b5c71ed8158ce72b327a1196803eb`，受保护分支零修改 |
| `G0-05` | **PASS** | 符合 L-025 / L-029 D01～D08 运行边界 |
| `C01-R01` | **PASS** | `client.ts` Method+Path 白名单无回归（`ROUTE-01`～`08`） |
| `C01-R02` | **PASS** | `proxyPolicy.ts` + `vite.config.ts` + `live-proxy-allowlist-evidence.json` + CLI 拒绝 `exit=1` |
| `C01-R03` | **PASS** | 精确版本候选、`post-upgrade-npm-audit.json` 0 漏洞、`node.exe` 官方摘要一致 |
| `C01-R04` | **PASS** | 完整请求体超时、`L029-TIMEOUT-01`～`04`、`L029-HEALTH-01`～`03`、`L029-DIAG-01`～`03` |
| `C01-R05` | **PASS** | 38/38 Vitest + 真实浏览器/A-01 联调完整网络/Console/截图证据 |
| `C01-R06` | **PASS** | 保留历史证据与分支，新增脱敏证据目录 |
| `SECURITY-01` / `02` / `03` | **PASS** | Critical=0, High=0, Moderate=0, Low=0 |
| `REPRO-01` / `02` | **PASS** | `npm ci --ignore-scripts` exit=0，lockfile 与 `package.json` 一致 |
| `BUILD-01` / `02` / `TEST-01` | **PASS** | `typecheck` (0)、`vite build` (0)、`vitest run` (3 files, 38 passed, 0 failed, 0 skipped) |
| `E2E-01`～`06` | **PASS** | 真实 200 `UP`/`bootstrap`、404 `NOT_FOUND_OR_NOT_VISIBLE`、4 模块零请求、503 断连及 200 恢复、SPA 刷新、0 Console/Page 错误 |
| `EVIDENCE-01` / `02` | **PASS** | 原始日志、审计 JSON、网络 JSON、3 张截图及脱敏与 SHA-256 清单（见第 7 节） |
| `P02-D16` / `WP06-D07` | **PENDING OWNER APPROVAL** | 待独立复审与负责人签批 |
| `C-01 ACCEPTANCE` | **PENDING OWNER APPROVAL** | 待 ChatGPT 最终独立复审与负责人正式验收 |

---

## 7. SHA-256 证据清单

- `b0767ec851992038648b480f07954cec72f1756e09eb904fe125c76d2910cb27` `frontend/package.json`
- `341e7674acc42c1231712ad2b97353157e2530444801d966cbc2b5f9ccc66e88` `frontend/package-lock.json`
- `131ae6fb9c9a649534c40a24da3d0ddaed151365e57aef2b9a3530a7caa012ae` `frontend/vite.config.ts`
- `8f627cfda92d4f332725e93991fea3740b5dc77cfdee9f8d5733e4d273b1611d` `frontend/src/config/proxyPolicy.ts`
- `57dcd39ea021ee559811835fbd1d5f51c281726a77ab5981ebb0602261729b99` `frontend/src/api/client.ts`
- `c143fca9a97157f126f78429fcc1ca96f0603b0304cc4b705f37c1cc1f28d620` `frontend/src/session/labSession.ts`
- `f74c9a3dcec10bfdfc7074dff847682e9569feade7c8097b9f08a1b3f46b0bb4` `frontend/src/views/WorkspaceOverviewView.vue`
- `d959a8d82c722517ad3568382fafd19e2f624162cc15341c3fba5d431d1056f9` `frontend/tests/proxy.test.ts`
- `a76fd37e8cd7a591494ad0d6ee726230c0c7041069157767b7e7380267831ed9` `frontend/tests/apiClient.test.ts`
- `7cdcaaa100e28f6483ed429a0867f124b199d4c92ea9845e945ff43f6eb5f75d` `experiments/evidence/p02c-c01-l029-final/pre-upgrade-package.json`
- `5215f8c406cb452c44c417982dd75e4db6f2396b8164d05a9aad4b2fc0ddbae0` `experiments/evidence/p02c-c01-l029-final/pre-upgrade-package-lock.json`
- `a91a1e2208c2ff36d5cf4b7d189975f0aa58074146564a71f5ea02a7b84ae4af` `experiments/evidence/p02c-c01-l029-final/pre-upgrade-npm-audit.json`
- `b0767ec851992038648b480f07954cec72f1756e09eb904fe125c76d2910cb27` `experiments/evidence/p02c-c01-l029-final/post-upgrade-package.json`
- `341e7674acc42c1231712ad2b97353157e2530444801d966cbc2b5f9ccc66e88` `experiments/evidence/p02c-c01-l029-final/post-upgrade-package-lock.json`
- `f278ea0de863427ca4575eccb4e2e2dfe461a058887543c8090ff2e21213971d` `experiments/evidence/p02c-c01-l029-final/post-upgrade-npm-audit.json`
- `ac1f3e788e1358427452acb1572cef789933ede4b2543f721e7ecf7330b96886` `experiments/evidence/p02c-c01-l029-final/FINAL_BUILD_AND_TEST.log`
- `ca80470f6bb717ec44a0889e15b119241d54c65500899ea7ed2c4ab4cfe54569` `experiments/evidence/p02c-c01-l029-final/preview-isolation-check.txt`
- `3a080bd2e94a6fcae27f9b3ff2919e3513809a069ac586cda6f0c1e92d946a85` `experiments/evidence/p02c-c01-l029-final/live-proxy-allowlist-evidence.json`
- `7cce740298c311b0b7e3cf2826dd964f5030c05025d5f65c74efde444bfa12eb` `experiments/evidence/p02c-c01-l029-final/browser-network-and-console-evidence.json`
- `c4f11d6110565cf99051aca399e0dc3f24156ca2eb3e94b2e165d4ce20011a8a` `experiments/evidence/p02c-c01-l029-final/browser_healthy_and_navigation.png`
- `a29a7c6b6c5f9b9a25aded4dbdcfd9f193af7d7ccb06a99d3e8edaf9a3fd5d35` `experiments/evidence/p02c-c01-l029-final/browser_backend_unavailable.png`
- `463b883800c31ace35bd08f9e11361b18e0ba347270ffb1640b2a2debe6b2f4a` `experiments/evidence/p02c-c01-l029-final/browser_recovery_diagnostics.png`
- 脱敏依赖树 `experiments/evidence/p02c-c01-l029-final/post-upgrade-dependency-tree.json` 与 `SHA256SUMS.txt` 见同目录归档。
