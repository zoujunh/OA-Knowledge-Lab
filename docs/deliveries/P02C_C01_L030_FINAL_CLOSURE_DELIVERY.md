# P02c / C-01｜L-030 运行时安全调整与最终定向收口交付报告

`[Antigravity Pro / C-01 最终定向收口] [P02c / C-01] [基线 10104e0e64fdac5ece98be1286ed11601bf9179f]`

- **项目**：OA Knowledge Lab（`https://github.com/zoujunh/OA-Knowledge-Lab`）
- **任务编号**：P02c / C-01（依据 `AGENTS.md`、L-025、L-029、L-030 D01～D04、WP-03 V0.3、WP-04 V0.2-R1、WP-06 V0.4、WP-07 V0.3-R2）
- **实施分支**：`p02/c01-frontend-shell`（Draft PR #14）
- **续执行基线**：`10104e0e64fdac5ece98be1286ed11601bf9179f`
- **交付状态**：**READY FOR FINAL INDEPENDENT REVIEW**（P02-D16 / WP06-D07 及 C-01 待 ChatGPT 最终独立复审与负责人正式确认，不合并 `main`，未修改 PR #13 / 后端生产源码 / 数据库）

---

## 1. G0-04 与 L-030 D01～D04 执行追踪矩阵

- **工作树隔离与保护边界**：独立工作树 `<WORKTREE_ROOT>` 从 `7c9c3e64381438bfa20dd18d553063551938a610` 正常 `--ff-only` 同步至 `10104e0e64fdac5ece98be1286ed11601bf9179f`。受保护分支：`main` (`6e50bbcc2002dd9b3abd046b39093d3cbe6af429`)、`p02/a02-1-g0-06-authorized` (`bd6d1e5349d7a6d4084e4c2a31a61fc159ee3181`)、`p02/a02-2-shared-transaction-runtime` (`f45f823e0629437c662faebc3db7eea1eaff33ae`) 均未触及。

| 决策项 | L-030 要求 | 本轮实际执行与证据 | 状态 |
|---|---|---|---|
| **D01** | Node.js 24.24.0 LTS Windows x64 独立便携式环境，不替换全局 Node.js | 从 `nodejs.org/dist/v24.24.0/` 下载 `node-v24.24.0-win-x64.zip` 解压至 `<ISOLATED_NODE_24_24_0_ROOT>`；ZIP SHA-256 `97cde0e6f2bfc44422cdb37ea507ca06f257b8bd70852ee532d44684e46561fc`、`node.exe` SHA-256 `48d1892809ac34d21aed7b21b3fbf6d6a4273b34a6637215e02f2d8fcefcb38e` 与官方 `SHASUMS256.txt` 完全一致；全局 `C:\Program Files\nodejs` 与系统 PATH 未修改 | **PASS** |
| **D02** | npm 兼容与安全选择 | 独立便携运行时内置 `npm 11.21.3`（无直接高危 CVE，与 Node 24.24.0 完全兼容），已更新 `package.json` `packageManager: "npm@11.21.3"` 与 `engines: { "node": "24.24.0", "npm": "11.21.3" }` | **PASS** |
| **D03** | 定向收口 R01～R05，保留已有依赖组合 | 保留 `vue@3.5.47`、`vue-router@4.5.0`、`typescript@5.7.3`、`vite@6.4.6`、`@vitejs/plugin-vue@5.2.4`、`vitest@4.1.12`、`vue-tsc@3.4.1`，完成 R01～R05 全部整改 | **PASS** |
| **D04** | 使用最终精确版本一次完成干净安装、审计、构建、测试和浏览器回归 | 全部在独立 `Node.js v24.24.0` 下执行并通过（见第 4、5 节） | **PASS** |

---

## 2. Phase B｜最新官方安全公告适用性核验（C01-L029-R01 / R02）

1. **Node.js 24.15.0 → 24.24.0 LTS（2026-12-09 安全发行）**：
   - 修复 High 级 CVE：`CVE-2026-143941` (`http2` FileHandle UAF)、`CVE-2026-143942` (`tls` TLS 1.2 renegotiation)、`CVE-2026-143943` (`tls` IPv6 identity)、`CVE-2026-143948` (`crypto` untrusted PEM prompt)；以及 Medium/Low 12 项（含 `CVE-2026-144275` redact credentials in proxy URLs 等）。独立运行时 `v24.24.0` 已全部包含上述修复。
2. **Vite 专项核验**：
   - `GHSA-p4f5-76q4-ffq7`（`CVE-2026-140097`，Critical，`__vite-browser-external` RCE）：6.x 受影响区间为 `4.0.0 ~ 6.4.5`，**已在 `vite@6.4.6` 修复**。当前候选为 `6.4.6`，**NOT AFFECTED / FIXED**。
   - `GHSA-qppr-rxr4-jjq2`（`CVE-2026-140098`，Medium，`?worker` `server.fs.allow` 绕过）：官方公告 `range: = 8.4.0-beta.1`（Beta 专用），**`vite@6.4.6` 不受影响**。
3. **官方 `npm audit --registry=https://registry.npmjs.org --json`**：
   - `final-npm-audit.json` 退出码 `0`，**`0 vulnerabilities`**（Critical=0, High=0, Moderate=0, Low=0, Info=0）。
   - `package-lock.json` 为 `lockfileVersion: 3`，全量包带 `integrity`（SHA-512）校验。

---

## 3. C01-L029-R03～R05 定向整改与取证细节

1. **R03 真实流式字节上限与异步时序（`client.ts`、`labSession.ts`、`WorkspaceOverviewView.vue`）**：
   - `readBoundedUtf8Body()` 先校验 `Content-Length`（辅助提前取消），随后通过 `response.body.getReader()` + `TextDecoder('utf-8')` 按实际 `Uint8Array.byteLength` 累计，超过 `1024 * 1024` 字节立即调用 `reader.cancel('MAX_RESPONSE_BYTES_EXCEEDED')` 并释放锁与定时器，抛出 `PAYLOAD_TOO_LARGE`。新增 `L030-BODY-01`～`08` 覆盖精确 1 MiB 边界、多字节 UTF-8、分块流式超限取消与资源释放。
   - `labSession.ts` 新增 `diagProbeSeq`、`healthEpoch`、`activeDiagEpoch` 与 `invalidatePendingProbes()`（`onUnmounted` 调用），防止跨页面导航或旧诊断/健康请求迟到响应覆盖新健康状态（`L030-D02` 验证通过）。
   - 按 A-01 契约核验 `body.traceId` 必选、`X-Trace-Id` 与 `body.traceId` 一致、本地阻断不伪造服务端 `traceId`。
2. **R04 代理固定原因码、Preview 隔离与零转发证明（`proxyPolicy.ts`、`vite.config.ts`）**：
   - `resolveApprovedProxyTarget()` 仅输出固定枚举原因码（`INVALID_PROXY_URL`、`CREDENTIALS_PRESENT`、`UNAPPROVED_PROTOCOL`、`UNAPPROVED_HOST`、`UNAPPROVED_PORT`、`UNAPPROVED_PATH`、`QUERY_PRESENT`、`FRAGMENT_PRESENT`、`NON_CANONICAL_TARGET`），不回显任何用户输入派生文本；CLI 非法目标测试退出码 `1`。
   - `vite.config.ts` 显式配置 `preview.proxy: {}` 并保留 `configurePreviewServer` `/api/` 拦截中间件（`404 PREVIEW_PROXY_DISABLED`）。
   - **实际零转发实测**（`zero-forwarding-proof.json`）：在 `127.0.0.1:18080` 启动回环接收计数服务，通过运行于 `Node.js v24.24.0` 的 `127.0.0.1:15173` 发送 `GET /api/lab/v1/documents`、`POST /api/lab/v1/health`、`GET /api/lab/v1/%2e%2e/health`、`GET /api/lab/v1/health?debug=1`、`GET /api/other/health` 均返回 `403 UNAPPROVED_PROXY_REQUEST`；`vite preview` 请求 `/api/lab/v1/health` 返回 `404 NO_BACKEND_PROXY`；`18080` 实测仅收到控制组 1 条 `GET /api/lab/v1/health`，其余 **0 转发**。
3. **R05 报告 UTF-8 恢复、历史截图说明与 A-01 JAR 身份**：
   - **UTF-8 恢复**：原 `7c9c3e6` 写入 `P02C_C01_L029_FINAL_DELIVERY.md` 时受 Windows PowerShell 5.1 默认 ANSI 读取影响产生乱码；本轮从完整 UTF-8 原件 `541700efbcb833ebf997c522dbd75e0142442b3a` 恢复并仅做精确日志 SHA-256 替换，已验证中文完整可读。
   - **历史截图复用核查（F-02）**：L-029 提交的 `browser_backend_unavailable.png` 实为该轮浏览器实测重新抓取，之所以与第二轮 `d32e602` Git Blob (`7dc8aa6b904e6c8e9b386afedbe66c613f060b7e`, SHA-256 `a29a7c6b...`) 一致，是因为无 `traceId` 的静态 `BACKEND_UNAVAILABLE` 页面在同视口下渲染结果逐字节确定性一致；本轮重新实测抓取的 `browser_backend_unavailable_l030.png` 亦为同摘要，而含动态 `traceId` 的 `browser_healthy_home_l030.png`（`0ec7f716...`）为全新独立字节流。
   - **A-01 JAR 身份（F-04）**：使用 `p02a-a021-g004` 工作树中 `lab-backend-0.1.0.jar`（源码固定 HEAD `579b272dea6a3c40b688025c2495d5fe86b9234e`，SHA-256 `90083b7400d6f55d56eb9ff99279a944bbb6b833fe6a5a893256c67c3befe7f7`），`git diff bd6d1e5..579b272 -- backend/src/main/java/com/oaknowledgelab/backend/{web,config}` 为 **0 行差异**；启动参数 `SPRING_PROFILES_ACTIVE=lab OA_LAB_RUNTIME_IDENTITY=isolated-lab --server.address=127.0.0.1 --server.port=18080`，未连接任何数据库。

---

## 4. Phase G｜最终干净安装、构建与真实浏览器回归（Node.js v24.24.0）

- **干净安装与构建**（`FINAL_BUILD_AND_TEST.log`，均在 `<ISOLATED_NODE_24_24_0_ROOT>\node.exe` 执行）：
  - `npm ci --ignore-scripts`：退出码 `0`（`added 78 packages`）
  - `npm run typecheck`（`vue-tsc -b --noEmit`）：退出码 `0`
  - `npm test`（`vitest v4.1.12`）：**3 个测试文件 / 41 项用例全通过**（`Passed: 41, Failed: 0, Skipped: 0`，`proxy.test.ts` 15 项、`apiClient.test.ts` 25 项、`router.test.ts` 1 项）
  - `npm run build`：退出码 `0`（`dist/index.html` 429 B、`dist/assets/index-C930mgx6.css` 3359 B、`dist/assets/index-DFsvWBO3.js` 113970 B）
  - `npm audit --registry=https://registry.npmjs.org --json`：退出码 `0`（`0 vulnerabilities`）
- **真实浏览器回归**（`browser-network-and-console-evidence.json`）：
  - 正常首页 `200 OK`（`UP` / `bootstrap`，`traceId: 5a9e0fb8-19d9-40ea-90fc-64c6e144f31b`）-> 专用 404 探测 `404 NOT_FOUND_OR_NOT_VISIBLE`（`traceId: 85b8d4a5-c2f6-4ea3-8014-1b9e55b07147`，健康 `traceId` 未被覆盖）-> `/raw`、`/wiki`、`/retrieval`、`/experiments` 及 `/raw` 拦截按钮 `FEATURE_NOT_OPENED`（0 网络请求）-> `/diagnostics` 刷新 `200 OK` -> `/unknown-route-test` 404 页 -> 停后端 `503 BACKEND_UNAVAILABLE`（无陈旧 `UP`）-> 重启后端恢复 `200 OK`（`traceId: 579764ef-b3e8-465e-ad96-fa1029b28fc0`，注：原标签页 `agent-tab-1` 在恢复阶段发生 AUIT webview 超时卡死，已在同会话新标签页 `agent-tab-4` 完成 `200 OK` 恢复与 `/diagnostics` 表格验证）。
  - 全程 `0` Console/Page Error；全部临时进程停止后 `18080=0`、`15173=0`。

---

## 5. 最终精确工具链候选与退出矩阵（P02-D16 / WP06-D07 待批准）

| 裁定项 / 门禁 | 最终状态 / 值 |
|---|---|
| **Node.js** | `v24.24.0`（`win32 x64`，ZIP SHA-256 `97cde0e6...`、`node.exe` SHA-256 `48d18928...`） |
| **npm** | `11.21.3`（内置于 Node 24.24.0 便携版） |
| **直接依赖精确版本** | `vue@3.5.47`、`vue-router@4.5.0`、`typescript@5.7.3`、`vite@6.4.6`、`@vitejs/plugin-vue@5.2.4`、`vitest@4.1.12`、`vue-tsc@3.4.1` |
| **Lockfile SHA-256** | `f805a50a70b1a40d79294f401921a8402c4ad0d0770cd5ecfe918a6160d020e1` |
| `L-030 D01～D04` / `C01-L029-R01～R05` / `L-029 R01～R06` | **PASS** |
| `SECURITY` / `REPRO` / `TEST` / `BUILD` / `E2E` / `EVIDENCE` | **PASS** |
| `P02-D16` / `WP06-D07` / `C-01` | **PENDING OWNER APPROVAL**（待独立复审与负责人最终签批） |

---

## 6. SHA-256 证据清单

- `a2c5c94fd95460bfeda59f7ef5a83340e7c4f600b45f3d6197273d9c6a7380be` `frontend/package.json`
- `f805a50a70b1a40d79294f401921a8402c4ad0d0770cd5ecfe918a6160d020e1` `frontend/package-lock.json`
- `110edbc34574b5db3e74ea0ecaf05fb19e3f714f07a38d9a5774a84565c02d51` `frontend/vite.config.ts`
- `681c44d7406cafa08ee5d25cfefb59950362f578a32ecfa0c59c94ae77896e15` `frontend/src/config/proxyPolicy.ts`
- `6bccb27e5282e4dd9135656583c04b624633e0d7dc945cc7543d0a03e088d569` `frontend/src/api/client.ts`
- `d14104085aca640c4f8d76677ad7efd5dc0ecf4732a206ca56dbf82b918ba5ea` `frontend/src/session/labSession.ts`
- `9bba119461250a41a2430dee18253e59c98c4522d0702ac7085d036dc31a4d26` `frontend/src/views/WorkspaceOverviewView.vue`
- `5af0b116603b697d3aaa88d4cffa8658897b59abe6d7b4f789c412fc8eb5dd47` `frontend/tests/proxy.test.ts`
- `633023c4dcdc31067dcb3cb9df81623844be0b7f7c1db03482b05f227a5beddf` `frontend/tests/apiClient.test.ts`
- `b0621b46cdb94e834cf43f8e644b9cc620e7e906b339466343686657fa2ef1cf` `docs/deliveries/P02C_C01_L029_FINAL_DELIVERY.md`
- `a2c5c94fd95460bfeda59f7ef5a83340e7c4f600b45f3d6197273d9c6a7380be` `experiments/evidence/p02c-c01-l030-final-closure/final-package.json`
- `f805a50a70b1a40d79294f401921a8402c4ad0d0770cd5ecfe918a6160d020e1` `experiments/evidence/p02c-c01-l030-final-closure/final-package-lock.json`
- `7fba6114ba188510e56ca29268e7e99b8e2bed19a944b91f9ab8d1b764ba6d8a` `experiments/evidence/p02c-c01-l030-final-closure/final-npm-audit.json`
- `e292e4898fb8785898fc2105573ba53aa23d442a74b75100585aa1cd9cf64c92` `experiments/evidence/p02c-c01-l030-final-closure/final-dependency-tree.json`
- `956c2023673829b3da433658f8fdaaedf8bbde0c70d1f5348fa0f1be1a3d9ebd` `experiments/evidence/p02c-c01-l030-final-closure/FINAL_BUILD_AND_TEST.log`
- `02ed97278e04538fbc5c6c660c9be7a1d89cfc55af48437cba4063cb7c3f4e7f` `experiments/evidence/p02c-c01-l030-final-closure/zero-forwarding-proof.json`
- `c5f373aca28d115f95be16190adbdba860947bf4b161dcb858ec4a34d3d498ad` `experiments/evidence/p02c-c01-l030-final-closure/browser-network-and-console-evidence.json`
- `0ec7f7166f4a577e960f5dd256e0195bc0e16ddd8435a3bd5a7cfb22c95965a1` `experiments/evidence/p02c-c01-l030-final-closure/browser_healthy_home_l030.png`
- `a29a7c6b6c5f9b9a25aded4dbdcfd9f193af7d7ccb06a99d3e8edaf9a3fd5d35` `experiments/evidence/p02c-c01-l030-final-closure/browser_backend_unavailable_l030.png`
- 完整清单见 `experiments/evidence/p02c-c01-l030-final-closure/SHA256SUMS.txt`。
