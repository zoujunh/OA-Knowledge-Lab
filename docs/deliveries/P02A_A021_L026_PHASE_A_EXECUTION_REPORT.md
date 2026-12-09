# P02a / A-02.1｜L-026 Phase A 修订、静态回归与实库阻断汇报

`[Antigravity Pro / L-026 集中续执行] [P02a / A-02.1] [4e44d9e77a5d0c3de67e8960a1cf46480ccd6dbf]`

- **执行时间**：`2026-12-10 00:15–00:19 +08:00`
- **执行分支**：`p02/a02-1-g0-06-authorized`（基于 `4e44d9e77a5d0c3de67e8960a1cf46480ccd6dbf`，PR #10 保持 Draft）
- **当前状态**：**Phase A（D1/D2 修订、正反向回归、全量静态扫描、Maven `clean verify`）与 Phase B/J 宿主只读核验已完成；Phase C～H（真实 MySQL84Lab 连接、恢复与字典验收）因非提权会话受 Windows ACL 阻断而暂停（`BLOCKED`）**。

---

## 1. Phase A 完成项（D1 / D2）

### 1.1 A-01 最小 SQL 修订（`DB-04__retrieval_and_run.sql` L195–196）
- **旧 Git Blob**：`9bb05956ba45b913d63cc04844d241dd42cabf27`
- **旧 SHA-256**：`C740011140A1F447E513C73567FD5BFA6AFDC934606F2E44C5924999023621C5`
- **新 Git Blob**：`16fb93b5e3fee2cc74cc53dcfd4b4d7b0f523d31`
- **新 SHA-256**：`C7C36331DFBCCBF7B9CD3638D52A37A98ED4EC05656A28AF6985A7CEF0BF73C0`
- **精确差异**：仅将 `retrieval_candidate` 的 `ck_50_1` 与 `ck_50_2` 中的 `rank` 改为 `` `rank` ``；其余 8 份 SQL 文件 SHA-256 100% 保持不变。

### 1.2 A-02 / A-03 静态校验联动与正反向回归（`verify-migrations.mjs` & `verify-migrations.test.mjs`）
- **更新 `backend/db/verify-migrations.mjs`**（新 Blob `52c86f97dceba45c60cd6c6c69d29f0b59bce86f`、SHA-256 `A613A1CAEB7F96C278374A737812A28097641764B64444859C0816E0037101D6`）：仅对 `retrieval_candidate.ck_50_1` 与 `retrieval_candidate.ck_50_2` 执行受控精确匹配，强制要求实际 SQL 包含反引号 `` `rank` ``（原始未引用 `rank` 直接拒绝）。
- **执行结果**：
  - `node backend/db/verify-migrations.mjs` -> 退出码 `0`（`63` 表、`7` 辅助表、`129` `RESTRICT` FK、`59` 复合 FK、`4` 生成列全部通过）。
  - `node backend/db/verify-migrations.test.mjs` -> 退出码 `0`，**10/10 正反向回归全部通过**（含正确反引号通过、恢复未引用拒绝、改列名/运算符/边界值/删约束/加约束/改约束名/改他表均拒绝、其余 8 份 SQL SHA-256 不变）。

### 1.3 A-04 全量静态兼容性扫描（`backend/db/audit-mysql84-compat.mjs`）
- `node backend/db/audit-mysql84-compat.mjs` -> 退出码 `0`：`220` CHECK、`4` 生成列、`173` 显式键（最大 `2184` bytes < `3072` bytes）、`129` FK、`0` 未引用 MySQL 8.4 保留字。

### 1.4 后端 Maven 构建回归
- `mvn clean verify`（JDK `17.0.12` + Maven `3.9.9`）-> **`BUILD SUCCESS`**，**`Tests run: 141, Failures: 0, Errors: 0, Skipped: 0`**（退出码 `0`），日志归档于 `experiments/evidence/p02a-a021-l026-phase-a/MAVEN_CLEAN_VERIFY.log`。

---

## 2. Phase B / J 宿主与保护核验（只读）

- `MySQL84Lab`：`Running`（`Manual`），仅监听 `127.0.0.1:3307`（`PID=29348`），`33061` 无监听。
- `MySQL81`：`Running`（`Automatic`），监听 `[::]:3306`、`[::]:33060`（`PID=9112`），未连接、未修改。
- Public 防火墙：`Enabled=True`、`DefaultInboundAction=Block`、`DefaultOutboundAction=Allow`。
- 原 `oa_knowledge_lab` 58 表失败现场：未触及、未修改、未删除。

---

## 3. Phase C～H 真实执行阻断说明（`BLOCKED`）

- **阻断原因**：当前智能体运行在非提权用户会话（`IsAdmin=False`），对以下两个受 Windows ACL 保护的必需制品均返回 **`Access is denied`**（`UnauthorizedAccessException`）：
  1. `C:\ProgramData\MySQL\MySQL Server 8.4\lab-tls\ca-cert.pem`（TLS `VERIFY_IDENTITY` 必需 CA 证书）；
  2. `C:\ProgramData\MySQL\MySQL Server 8.4\lab-backup\A021-empty-schema.sql`（方案 C 迁移前空恢复点）。
- **边界遵守**：严格遵守规范，**未绕过 Windows ACL、未禁用 TLS 证书校验（`VERIFY_IDENTITY`）、未在无 CA 校验下连接 MySQL84Lab**；因此 Phase C～H（恢复点核验、9 份真实迁移、63/129/59/173/4/220 物理字典对账、约束/权限负向测试、迁移后备份与独立恢复）均处于 **`NOT RUN / BLOCKED BY WINDOWS ACL`**，不得宣称 A-02.1 实库验收通过。
