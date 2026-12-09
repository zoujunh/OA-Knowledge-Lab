# P02c / C-01锝淟-029 闆嗕腑瀹夊叏鏁存敼銆佸伐鍏烽摼鍑嗗叆涓庢渶缁堜氦浠樻姤鍛?
`[Antigravity Pro / C-01 鍓嶇宸ョ▼涓庡畨鍏ㄦ暣鏀筣 [P02c / C-01] [鍩虹嚎 9bc2aa26330b5c71ed8158ce72b327a1196803eb]`

- **椤圭洰**锛歄A Knowledge Lab锛坄https://github.com/zoujunh/OA-Knowledge-Lab`锛?- **浠诲姟缂栧彿**锛歅02c / C-01锛堜緷鎹?`AGENTS.md`銆丩-025銆丩-027銆丩-029 D01锝濪08銆乄P-03 V0.3銆乄P-04 V0.2-R1銆乄P-06 V0.4銆乄P-07 V0.3-R2锛?- **瀹炴柦鍒嗘敮**锛歚p02/c01-frontend-shell`锛圖raft PR #14锛?- **绠＄悊璧风偣 SHA**锛歚9bc2aa26330b5c71ed8158ce72b327a1196803eb`锛圠-029 褰掓。锛?- **浜や粯鐘舵€?*锛?*READY FOR FINAL INDEPENDENT REVIEW**锛圥02-D16 / WP06-D07 寰呯嫭绔嬪瀹′笌璐熻矗浜烘寮忕‘璁わ紝涓嶅悎骞?`main`锛屾湭淇敼 PR #13 / 鍚庣婧愮爜 / 鏁版嵁搴擄級

---

## 1. G0-04 涓庝繚鎶よ竟鐣屾牳楠?
- **鏈湴宸ヤ綔鏍?*锛氱嫭绔嬮殧绂诲伐浣滄爲 `<WORKTREE_ROOT>`锛屼粠 `220286e21e751f8a6ed09d2db78c69c76f41dff4` 姝ｅ父 `--ff-only` 鍚屾鑷?`9bc2aa26330b5c71ed8158ce72b327a1196803eb`锛屾湭浣跨敤 `reset --hard`銆乣clean -fd` 鎴?`force push`銆?- **鍙椾繚鎶よ繙绔熀绾?*锛堟墽琛屽墠 `git ls-remote origin`锛夛細
  - `refs/heads/main`: `6e50bbcc2002dd9b3abd046b39093d3cbe6af429`
  - `refs/heads/p02/a02-1-g0-06-authorized`: `bd6d1e5349d7a6d4084e4c2a31a61fc159ee3181`
  - `refs/heads/p02/a02-2-shared-transaction-runtime`: `f45f823e0629437c662faebc3db7eea1eaff33ae`
  - `refs/heads/p02/c01-frontend-shell`: `9bc2aa26330b5c71ed8158ce72b327a1196803eb`

---

## 2. L-029 D01锝濪08 鎵ц杩借釜鐭╅樀

| 鍐崇瓥椤?| L-029 瑕佹眰鎽樿 | 鏈疆瀹為檯鎵ц涓庤瘉鎹?| 鐘舵€?|
|---|---|---|---|
| **D01** | 淇濈暀 Node.js 24.15.0 / npm 11.12.1锛岃ˉ鍏呭彂琛岃韩浠戒笌鎽樿鏍搁獙 | 瀹炴祴 `v24.15.0`锛坄win32 x64`锛夈€乣npm 11.12.1`锛沗node.exe` SHA-256 `3331E1FFE19874215472217C5E94F5A0C6D8E18C4AC7111D3937AA0AD5E9B4A5` 涓?`nodejs.org/dist/v24.15.0/SHASUMS256.txt` 瀹屽叏涓€鑷达紙2026-04-15 瀹樻柟鍙戝竷锛?| **PASS** |
| **D02** | Vue銆乂ite銆乂itest銆乿ue-tsc 鍙婂繀瑕佷紶閫掍緷璧栨渶灏忓吋瀹瑰畨鍏ㄥ崌绾?| 鍗囩骇鑷?`vue@3.5.47`銆乣vite@6.4.6`銆乣@vitejs/plugin-vue@5.2.4`銆乣vitest@4.1.12`銆乣vue-tsc@3.4.1`锛堜繚鐣?`vue-router@4.5.0`銆乣typescript@5.7.3`锛?| **PASS** |
| **D03** | 鍏抽棴閫傜敤 Critical/High锛岄€愰」璁板綍鍓╀綑椋庨櫓 | 鍗囩骇鍚庡畼鏂?`npm audit` 杩斿洖 **0 vulnerabilities**锛圕ritical=0, High=0, Moderate=0, Low=0, Info=0锛?| **PASS** |
| **D04** | 鍏佽瀹樻柟婧愭垨闀滃儚瀹夎锛屽畼鏂规簮瀹夊叏瀹¤骞跺綊妗ｅ師濮?JSON | 褰掓。 `pre-upgrade-npm-audit.json`锛坋xit=1, 10 椤癸級涓?`post-upgrade-npm-audit.json`锛坋xit=0, 0 椤癸級 | **PASS** |
| **D05** | 淇濈暀绮剧‘鐗堟湰銆乣packageManager`銆乣engines`銆乣lockfile`銆乣npm ci --ignore-scripts` | `package.json` 鍏ㄧ簿纭増鏈€乣packageManager: "npm@11.12.1"`銆乣engines`銆乣npm ci --ignore-scripts` exit=0 | **PASS** |
| **D06** | 浠呭洖鐜?`127.0.0.1:15173`銆乣strictPort`銆佸浐瀹?`127.0.0.1:18080`銆佷笉鎵瑰噯鐢熶骇閮ㄧ讲 | `vite.config.ts` 涓?`proxyPolicy.ts` 寮烘牎楠岋紱`vite preview` 鏄惧紡闅旂 `/api/` 杩斿洖 `404 PREVIEW_PROXY_DISABLED` | **PASS** |
| **D07** | 淇瀹屾暣瓒呮椂銆佸仴搴风姸鎬併€佷唬鐞嗗叆鍙ｃ€佽瘖鏂涔夈€佹祻瑙堝櫒璇佹嵁鍙婅劚鏁?| 瀹屾垚 C01-R02/R04/R05 鍏ㄩ儴浠ｇ爜鏁存敼涓?38/38 Vitest + 鐪熷疄娴忚鍣ㄨ仈璋?| **PASS** |
| **D08** | 鏈€缁堢簿纭増鏈笌 P02-D16/WP06-D07 椤荤粡鐙珛澶嶅涓庤礋璐ｄ汉纭 | 褰㈡垚绗?5 鑺傞泦涓壒鍑嗘竻鍗曪紝鏈嚜琛屽甯冨叧闂垨寮€鍚悗缁笟鍔℃ā鍧?| **PENDING OWNER APPROVAL** |

---

## 3. Phase A & B锝滄紡娲炶拷韪笌渚濊禆瀹夊叏鍗囩骇鐭╅樀

鍗囩骇鍓嶅熀绾?(`pre-upgrade-npm-audit.json`, exit=1) 鍏辨姤鍛?10 椤瑰寘绾ч€氬憡锛? moderate, 3 high, 2 critical锛夛紱鍗囩骇鍚?(`post-upgrade-npm-audit.json`, exit=0) **鍏ㄩ儴娓呴浂锛? vulnerabilities锛?*锛?
| Package | 鍗囩骇鍓嶇増鏈?| 鍗囩骇鍚庣増鏈?| 鍘熼€氬憡缂栧彿 / 绛夌骇 | 鍘熷彈褰卞搷鍖洪棿 | 閫傜敤鎬т笌淇鏂规 | 鍗囩骇鍚庣姸鎬?|
|---|---|---|---|---|---|---|
| `vue` / `@vue/server-renderer` | `3.5.13` | `3.5.47` | `GHSA-g2v6-rqmx-r4w6` (**high**) | `<=3.5.41` | 铏芥湭鍚敤 SSR锛屼粛鍗囩骇鑷?`3.5.47` 褰诲簳鍏抽棴楂樺嵄 | **FIXED** |
| `vite` | `6.1.0` | `6.4.6` | `GHSA-p9ff-h696-f583`銆乣GHSA-587h-7wmj-h5pm` 绛?(**high/moderate/low**) | `<=6.4.3` | 鏈湴 dev server 鍙楀奖鍝嶏紝鍗囩骇鑷?6.x 瀹夊叏琛ヤ竵 `6.4.6` | **FIXED** |
| `esbuild`锛堜紶閫掞級 | `0.24.2` | 闅?`vite@6.4.6` 鍗囩骇 | `GHSA-67mh-4wv8-2f99` (**moderate**) | `<=0.24.2` | 鏈湴 dev 鏋勫缓閾句紶閫掍緷璧栵紝闅?`vite@6.4.6` 鍏抽棴 | **FIXED** |
| `vitest` / `tinypool` | `3.0.7` | `4.1.12` | `GHSA-5xrq-8626-4rwp`銆乣GHSA-5gmw-xhrv-c9v3`銆乣GHSA-85c8-ppgw-ccpr` (**critical**) | `vitest <=4.1.10`, `tinypool <=2.1.1` | 閫?`vitest@4.1.12`锛堝吋瀹?`vite@^6.0.0`锛夊悓姝ユ秷闄?`3.2.7` 浠嶆畫鐣欑殑 `@vitest/mocker` 涓嵄 | **FIXED** |
| `@vitest/mocker`锛堜紶閫掞級 | `3.0.7` | 闅?`vitest@4.1.12` 鍗囩骇 | `GHSA-82fw-gwwq-j7x9`銆乣GHSA-qxg6-89mg-rqv8` (**moderate**) | `<4.1.12` | 娴嬭瘯杩愯鏈熶緷璧栵紝闅?`vitest@4.1.12` 鍏抽棴 | **FIXED** |
| `vue-tsc` / `@vue/language-core` / `minimatch` | `2.2.4` | `3.4.1` | `GHSA-g3hv-75wg-m249`銆乣GHSA-c859-jr93-m5j4` (**moderate**) | `@vue/language-core <=3.0.1` | 绫诲瀷妫€鏌ュ伐鍏烽摼渚濊禆锛屽崌绾?`vue-tsc@3.4.1`锛堝吋瀹?`typescript>=5.0.0`锛夊叧闂?| **FIXED** |

- **璺ㄤ富鐗堟湰璇存槑**锛歚vitest` 浠?`3.0.7` 鍗囪嚦 `4.1.12`銆乣vue-tsc` 浠?`2.2.4` 鍗囪嚦 `3.4.1`銆傚師鍥狅細`vitest@3.2.7` 浠嶄繚鐣?`@vitest/mocker <4.1.12` 涓嵄鍏憡锛宍vue-tsc@3.0.11` 浠嶄繚鐣?`minimatch` 涓嵄鍏憡锛沗vitest@4.1.12` 瀹樻柟 `peerDependencies` 澹版槑鍏煎 `vite: "^6.0.0 || ^7.0.0 || ^8.0.0"`锛宍vue-tsc@3.4.1` 澹版槑鍏煎 `typescript: ">=5.0.0"`锛屽叏閮ㄧ幇鏈夋祴璇曚笌鏋勫缓鏃犵牬鍧忔€ц皟鏁撮€氳繃銆?
---

## 4. Phase C锝濫锝滀唬鐮佸畨鍏ㄤ笌璇箟鏁存敼鎽樿

1. **C01-R02 浠ｇ悊鍏ュ彛涓庡嚟鎹劚鏁忥紙`proxyPolicy.ts`銆乣vite.config.ts`锛?*锛?   - 鏂板 `isApprovedProxyRequest(method, url)`锛孷ite `configureServer` 涓棿浠朵笌 `server.proxy.bypass` 鍙岄噸鎷︽埅锛氫粎鏀捐绮剧‘ `GET /api/lab/v1/health` 涓?`GET /api/lab/v1/_diag/nonexistent`锛屽叾浣?`/api/*` 璺緞銆侀潪 `GET` 鏂规硶銆乹uery/fragment/閬嶅巻/缂栫爜鍙樹綋鐩存帴杩斿洖 `403 UNAPPROVED_PROXY_REQUEST`锛屼笉杞彂鍚庣銆?   - `resolveApprovedProxyTarget` 閿欒淇℃伅褰诲簳鑴辨晱锛屼笉鍥炴樉鍘熷 URL 涓殑鐢ㄦ埛鍚嶃€佸瘑鐮併€乹uery 鎴栫暩褰㈠瓧绗︿覆锛堝疄娴?`L029-PROXY-05`锛夈€?   - `configurePreviewServer` 鏄惧紡闃绘柇 `/api/*`锛岃繑鍥?`404 PREVIEW_PROXY_DISABLED`锛堝疄娴?`X-Lab-Preview-Isolation: NO_BACKEND_PROXY`锛夈€?2. **C01-R04 瀹屾暣璇锋眰瓒呮椂锛坄client.ts`锛?*锛?   - 灏?`clearTimeout(timer)` 绉昏嚦澶栧眰 `try ... finally`锛岀‘淇?`AbortController` 瓒呮椂瑕嗙洊 `fetch()` 璇锋眰澶寸瓑寰?**浠ュ強** `await response.text()` 鍝嶅簲浣撳畬鏁磋鍙栵紝骞惰缃?`MAX_RESPONSE_BYTES = 1024 * 1024`銆?   - 鍝嶅簲浣撹鍙栨湡闂磋Е鍙?`AbortError` 鎴?`controller.signal.aborted` 鏃跺噯纭槧灏勪负 `REQUEST_TIMEOUT`锛堜笉鍐嶈鎶ヤ负 `INVALID_JSON`锛夛紝娴嬭瘯 `L029-TIMEOUT-01`锝瀈04` 鍏ㄩ€氳繃銆?3. **Phase E 鍋ュ悍濂戠害銆乀raceId 闅旂涓庤瘖鏂?404锛坄client.ts`銆乣labSession.ts`銆乣WorkspaceOverviewView.vue`锛?*锛?   - `ALLOWED_HEALTH_STATUSES` 鏀剁揣涓轰粎 `Set(['UP'])`锛堟嫆缁?`DOWN`锛夛紝涓?`getHealth()` 瑕佹眰 `httpStatus === 200`銆?   - `labSession.ts` 鎷嗗垎 `lastHealthTraceId` 涓?`lastDiagnosticTraceId`锛屽苟寮曞叆鍗曡皟 `healthProbeSeq` 闃叉杩囨湡寮傛鎺㈡祴瑕嗙洊鏂扮姸鎬侊紱鍋ュ悍澶辫触娓呴櫎闄堟棫 `lastHealth` 涓?`lastHealthTraceId`锛涢鏈熻瘖鏂?404 涓ユ牸鏍搁獙 `HTTP 404 + NOT_FOUND_OR_NOT_VISIBLE + 鍚堟硶澶辫触淇″皝 + 闈炵┖ traceId`銆?
---

## 5. Phase J锝淧02-D16 & WP06-D07 鏈€缁堝€欓€夋壒鍑嗘竻鍗曪紙PENDING OWNER APPROVAL锛?
| 瑁佸畾椤圭洰 | 鏈€缁堟彁浜ゅ唴瀹?|
|---|---|
| **Node.js** | `v24.15.0`锛坄win32 x64`锛宍node.exe` SHA-256 `3331E1FFE19874215472217C5E94F5A0C6D8E18C4AC7111D3937AA0AD5E9B4A5`锛屼笌瀹樻柟 `SHASUMS256.txt` 涓€鑷达級 |
| **npm** | `11.12.1` |
| **Vue / Vue Router** | `vue@3.5.47`銆乣vue-router@4.5.0` |
| **TypeScript / vue-tsc** | `typescript@5.7.3`銆乣vue-tsc@3.4.1` |
| **Vite / Plugin / Vitest** | `vite@6.4.6`銆乣@vitejs/plugin-vue@5.2.4`銆乣vitest@4.1.12` |
| **Registry** | 鎷夊彇婧?`https://registry.npmmirror.com`锛堝叏閲?`integrity` SHA-512 鏍￠獙锛? 瀹夊叏瀹¤婧?`https://registry.npmjs.org` |
| **Lockfile** | `frontend/package-lock.json`锛坴3锛孲HA-256 `341E7674ACC42C1231712AD2B97353157E2530444801D966CBC2B5F9CCC66E88`锛?|
| **Installation** | `npm ci --ignore-scripts`锛坋xit=0锛?|
| **Security** | 鍗囩骇鍓?10 椤癸紙2 critical, 3 high, 5 moderate锛?> 鍗囩骇鍚?**0 vulnerabilities**锛坋xit=0锛?|
| **Local Runtime & Preview** | 浠?`127.0.0.1:15173`锛坄strictPort: true`锛変唬鐞嗙簿纭袱鏉?GET 鑷?`http://127.0.0.1:18080`锛沗vite preview` 浠呬綔鏈満闈欐€佷骇鐗╂牳楠屼笖绂佺敤 `/api/` 浠ｇ悊 |
| **Residual Risks** | 浠呴檺鍙楁帶鏈満寮€鍙?娴嬭瘯澶栧３锛屾湭鎵瑰噯鐢熶骇閮ㄧ讲锛涘悓姝?`JSON.parse` 鏃犳硶寮哄埗涓柇瓒呭ぇ鍗曞抚 CPU 瑙ｆ瀽锛堝凡鐢?1 MiB 涓婇檺缂撹В锛夛紱`C-02/C-03/C-04` 涓?`API-10` 淇濇寔鍏抽棴 |
| **Final Build** | `npm ci --ignore-scripts` (0) / `typecheck` (0) / `vitest` (38/38 PASS) / `build` (0) |

---

## 6. Phase K锝滄渶缁堢嫭绔嬮獙鏀剁煩闃?
| 闂ㄧ | 鐘舵€?| 瀹為檯璇佹嵁 |
|---|---|---|
| `G0-04` | **PASS** | 闅旂宸ヤ綔鏍?`--ff-only` 鑷?`9bc2aa26330b5c71ed8158ce72b327a1196803eb`锛屽彈淇濇姢鍒嗘敮闆朵慨鏀?|
| `G0-05` | **PASS** | 绗﹀悎 L-025 / L-029 D01锝濪08 杩愯杈圭晫 |
| `C01-R01` | **PASS** | `client.ts` Method+Path 鐧藉悕鍗曟棤鍥炲綊锛坄ROUTE-01`锝瀈08`锛?|
| `C01-R02` | **PASS** | `proxyPolicy.ts` + `vite.config.ts` + `live-proxy-allowlist-evidence.json` + CLI 鎷掔粷 `exit=1` |
| `C01-R03` | **PASS** | 绮剧‘鐗堟湰鍊欓€夈€乣post-upgrade-npm-audit.json` 0 婕忔礊銆乣node.exe` 瀹樻柟鎽樿涓€鑷?|
| `C01-R04` | **PASS** | 瀹屾暣璇锋眰浣撹秴鏃躲€乣L029-TIMEOUT-01`锝瀈04`銆乣L029-HEALTH-01`锝瀈03`銆乣L029-DIAG-01`锝瀈03` |
| `C01-R05` | **PASS** | 38/38 Vitest + 鐪熷疄娴忚鍣?A-01 鑱旇皟瀹屾暣缃戠粶/Console/鎴浘璇佹嵁 |
| `C01-R06` | **PASS** | 淇濈暀鍘嗗彶璇佹嵁涓庡垎鏀紝鏂板鑴辨晱璇佹嵁鐩綍 |
| `SECURITY-01` / `02` / `03` | **PASS** | Critical=0, High=0, Moderate=0, Low=0 |
| `REPRO-01` / `02` | **PASS** | `npm ci --ignore-scripts` exit=0锛宭ockfile 涓?`package.json` 涓€鑷?|
| `BUILD-01` / `02` / `TEST-01` | **PASS** | `typecheck` (0)銆乣vite build` (0)銆乣vitest run` (3 files, 38 passed, 0 failed, 0 skipped) |
| `E2E-01`锝瀈06` | **PASS** | 鐪熷疄 200 `UP`/`bootstrap`銆?04 `NOT_FOUND_OR_NOT_VISIBLE`銆? 妯″潡闆惰姹傘€?03 鏂繛鍙?200 鎭㈠銆丼PA 鍒锋柊銆? Console/Page 閿欒 |
| `EVIDENCE-01` / `02` | **PASS** | 鍘熷鏃ュ織銆佸璁?JSON銆佺綉缁?JSON銆? 寮犳埅鍥惧強鑴辨晱涓?SHA-256 娓呭崟锛堣绗?7 鑺傦級 |
| `P02-D16` / `WP06-D07` | **PENDING OWNER APPROVAL** | 寰呯嫭绔嬪瀹′笌璐熻矗浜虹鎵?|
| `C-01 ACCEPTANCE` | **PENDING OWNER APPROVAL** | 寰?ChatGPT 鏈€缁堢嫭绔嬪瀹′笌璐熻矗浜烘寮忛獙鏀?|

---

## 7. SHA-256 璇佹嵁娓呭崟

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
- `7d12288c58f94ae41b0e6e07fe3e4eb7993c0d474258d2d136941a584fff80e4` `experiments/evidence/p02c-c01-l029-final/FINAL_BUILD_AND_TEST.log`
- `ca80470f6bb717ec44a0889e15b119241d54c65500899ea7ed2c4ab4cfe54569` `experiments/evidence/p02c-c01-l029-final/preview-isolation-check.txt`
- `3a080bd2e94a6fcae27f9b3ff2919e3513809a069ac586cda6f0c1e92d946a85` `experiments/evidence/p02c-c01-l029-final/live-proxy-allowlist-evidence.json`
- `7cce740298c311b0b7e3cf2826dd964f5030c05025d5f65c74efde444bfa12eb` `experiments/evidence/p02c-c01-l029-final/browser-network-and-console-evidence.json`
- `c4f11d6110565cf99051aca399e0dc3f24156ca2eb3e94b2e165d4ce20011a8a` `experiments/evidence/p02c-c01-l029-final/browser_healthy_and_navigation.png`
- `a29a7c6b6c5f9b9a25aded4dbdcfd9f193af7d7ccb06a99d3e8edaf9a3fd5d35` `experiments/evidence/p02c-c01-l029-final/browser_backend_unavailable.png`
- `463b883800c31ace35bd08f9e11361b18e0ba347270ffb1640b2a2debe6b2f4a` `experiments/evidence/p02c-c01-l029-final/browser_recovery_diagnostics.png`
- 鑴辨晱渚濊禆鏍?`experiments/evidence/p02c-c01-l029-final/post-upgrade-dependency-tree.json` 涓?`SHA256SUMS.txt` 瑙佸悓鐩綍褰掓。銆?
