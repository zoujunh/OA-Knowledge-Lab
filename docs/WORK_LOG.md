# OA Knowledge Lab 工作日志

## 2026-12-08｜P02a / A-02.1 执行前置

[Codex Plus/执行记录] [P02a / A-02.1] [fbbe2cd5219152fcdcc9b1eab618ce14899845bf]

- 回读 PR #7～#10、九份迁移和八份适用规格。核验 L-025 与 PR #10 原 Base。
- 执行 Windows、现有服务、端口和 SCM 只读盘点。CONNECT 成功，CREATE_SERVICE 返回 Win32 5。
- 核验现有 Maven 3.9.9 归档摘要，使用 JDK 17.0.12 离线构建两次，136 项通过，Boot JAR 摘要一致。
- 九份冻结 SQL 静态对账通过。实际安装、连库、DDL/DML、字典验收和备份恢复 Not Run。缺少受支持且有服务权限的目标环境及获批 JDBC/连接池接入。
- [执行交付](deliveries/P02A_A021_FINAL_DELIVERY.md) · [脱敏原始证据](../experiments/evidence/p02a-a021-preflight/READ_ONLY_PREFLIGHT.md)


## 2026-12-08｜P02a / A-02.1 续执行

[Codex Plus/执行记录] [P02a / A-02.1] [794155352f46c487a7a401e57792f37bd5d9f393]

- 取证 MySQL84Lab 已运行，SCM 服务、子进程和端口关联成立。复核通配、X 协议、防火墙有效策略、共用服务主体与权限拒绝，暂停实库操作。
- `d5b759c45565a2b5a5d1292feb7349b6bf6b53c1` 实施独立 JDBC 来源、物理连接核验及借出拒绝淘汰候选，离线 Maven verify 退出 0，141 项测试通过。
- SQL 连接 0，迁移 0/9。真实字典、约束拒绝、身份漂移和备份恢复 Not Run。[交付](deliveries/P02A_A021_FINAL_DELIVERY.md)

## 2026-12-09｜P02a / A-02.1 Windows 升级后专项复核

[Codex Plus/只读取证与离线验证] [P02a / A-02.1 ENV-01～15] [12f326a305f650dda86263ff175b6e9f3ff0bdeb]

- 核验 PR #10 固定输入与九份 SQL；仅在干净隔离工作树运行离线 clean verify，141 项通过。
- 本机当前仍为 Enterprise 21H2 22000.2176。两套 MySQL 均停止，Lab 配置、主体和防火墙未达到门禁，未进入实库流程。
- 输出 ENV-01～15 证据及原生/WSL/VM 路线比较；P1-02、D-17、相关 G0 和 API-10 保持现有状态。等待独立复审。[交付](deliveries/P02A_POST_OS_UPGRADE_ENVIRONMENT_REASSESSMENT.md)

## 2026-12-10｜P02a / A-02.1 L-026 集中整改与实库验收交付

[Antigravity Pro/临时接管执行] [P02a / A-02.1] [L-026]

- 接续 Phase A（`826ef3a1de591872732620ad5bc2eff41a35b016`），完成 R-05（反引号内部空白严格校验 + 12/12 正反向回归）与 R-06（未知列类型拒绝对 0 字节静默放行 + 实库 262 保留字 100% 对齐）。
- 完成一次性 UAC 提权暂存公共 CA/空恢复点及受控 `root` 安全输入窗口建库授权（采用 D3 备选方案 A：`oa_knowledge_lab_a021`、`oa_knowledge_lab_a021_restore`，完整保留 `oa_knowledge_lab` 58 表失败现场）。
- 完成 9/9 迁移（192/192 DDL，`FOREIGN_KEY_CHECKS=1`）、63/129/59/173/220/4 物理字典零差异对账（含 85 FK 自动支撑索引）、HikariCP 漂移淘汰、RANK 边界与物理约束/权限负向测试、`mysqldump` 备份及 `FOREIGN_KEY_CHECKS=1` 独立恢复对账、最终 `mvn clean verify`（141/141 PASS）及 `MySQL81` 保护核验。
- 等待 ChatGPT（03）独立审查及项目负责人最终验收，PR #10 保持 Draft。[最终集中交付报告](deliveries/P02A_A021_L026_FINAL_CONSOLIDATED_DELIVERY.md)

## 2026-12-10｜P02a / A-02.1 R-07～R-11 补强闭环

[Antigravity Pro/执行记录] [P02a / A-02.1] [L-026 R-07～R-11]

- 基于 `672627f4d5c49cc3a463c268816787d548ad0347` 完成 R-07（全物理属性逐项对账脚本与 17/17 变异测试）、R-08（`LabIdentityGuard` 统一连接门禁与 HikariCP 回归）、R-09（`EMPTY-SCHEMA BACKUP AND STRUCTURAL RESTORE` 边界确认与恢复护栏 5/5 测试）、R-10（全 63 表零残留与五角色 `SHOW GRANTS`）、R-11（脱敏占位符、Group A/B `SHA256SUMS.txt` 与 `MySQL81` 增强保护核验）。
- 提交 ChatGPT（03）最终独立复审及项目负责人最终验收；PR #10 保持 Draft，A-02.2 未启动。[R-07～R-11 补强交付报告](deliveries/P02A_A021_L026_R07_R11_REMEDIATION_DELIVERY.md)

## 2026-12-10｜P02a / A-02.1 R-08 与 R-10 最终定向整改

[Antigravity Pro/执行记录] [P02a / A-02.1] [L-026 R-08/R-10]

- 完成 `LabIdentityGuard` 精确会话契约与 fail-closed 负向验证（错误 schema、latin1 字符集、排序规则、SQL mode、FK checks 禁用及 HikariCP `+01:00` 漂移均直接拒绝），并补强 `reconcile-physical-dictionary.mjs` tokenizer 未知字符拒绝（18/18 PASS）。
- 完成 R-10 最小权限收口（`provisioner` 回收旧库、`app` 仅留 `oa_knowledge_lab_a021.*` DML、`migrator` 回收三库并 `ACCOUNT LOCK`），三库结构与全表零残留完整保持。
- 提交 ChatGPT（03）最终独立复审及项目负责人最终验收；PR #10 保持 Draft，A-02.2 未启动。[R-08/R-10 最终闭环报告](deliveries/P02A_A021_L026_R08_R10_FINAL_CLOSURE.md)

## 2026-12-10｜L-027 A-02.1 正式验收与 A-02.2 授权

[负责人决定 / ChatGPT 03 归档] [579b272dea6a3c40b688025c2495d5fe86b9234e]

- 负责人接受最终独立审查及 RR-01～05，A-02.1 限定范围正式验收；决策 L-027，归档提交 `ced3685a42711a5791e696f15cc107f4add34d07`。
- PR #10 保持 Draft/Open，不合并；A-02.1 临时接管结束，A-02.2 按 WP-07 §5.3、§5.4、§8.1 获准实施。尚未执行新任务，不宣称真实事务或接收端去重通过。
- 本轮仅更新管理文档，无源码或数据库操作。

## 2026-12-10｜A-02.2 首轮交付、专项复审与 L-028 批准

[负责人决定 / ChatGPT 02/03 归档]

- PR #13 实施 `3b3b794bbd9f1d398dff1f9d2efe9332422f486a`：真实JDBC及事务运行证据、143/143测试；P1-02和完整RACE-15-D仍BLOCKED，独立审查6266015205。
- Antigravity五份专项设计 `80106b3f778a7bf06558bd4314947dc7659b5860`，独立设计复审7560607394，20项新验收NOT RUN。
- 负责人批准L-028 D01～D12及D-R01～D-R08，决策提交 `9c63841150de34211a585faf93ac246b1043de24`；Codex主责增量规格、DB-06、Inbox及实库闭环。历史63表和A-02.1保护对象保持原样。本轮归档仅管理文档，无源码或数据库操作。

## 2026-12-10｜L-028 实施与阶段证据

[Codex Plus / 后端实施与验证] [P02a / A-02.2] [e34d95be773ed15fe95f29b01c39c684babce906]

独立 schema 执行 193 条 DDL，扩展物理字典零差异。实际 Inbox 事务、提交回执代理故障、发送租约重投、四连接发布交错子场景和限定非空恢复已取证。clean verify 157 通过、2 跳过。完整 RACE-15-D、剩余接收矩阵及负责人验收仍未完成。

### L-028 接收补测

[Codex Plus / 后端实施与验证] [P02a / A-02.2] [5af17327e948cdba716d46804184fb3c388b3304]

真实 CONFLICT、收件后回滚、接收 1205 重试耗尽、独立 JVM 恢复读回通过。最终 clean verify 为 161 通过、2 跳过。完整退出状态保持 BLOCKED。


## 2026-12-10｜C-01 第二轮独立复审与 L-029 批准

[负责人决定 / ChatGPT 03 归档] [P02c / C-01] [d32e602c073993da092a6f86b0a5ea83f2661407]

- 固定 PR #14 第二轮交付，18文件增量，无后端/DDL修改；已核验实际 client/proxy/session/test 源码及42项Vitest、构建日志。R01/R06通过；R02/R04/R05部分关闭、R03阻塞。[复审6267082201](https://github.com/zoujunh/OA-Knowledge-Lab/pull/14#pullrequestreview-6267082201)。
- 负责人正式批准 L-029 D01～D08，授权 Antigravity 最小兼容安全升级、完整超时及健康/代理/诊断修复、真实回归与证据补强。最终版本及P02-D16/WP06-D07待独立复审和负责人确认。
- 从 PR #13 固定 `f45f823e0629437c662faebc3db7eea1eaff33ae` 同步既有管理文档，保留 L-028 和后端开发记录；不合并代码，不写 PR #13，不把开发记录视为独立验证。仅更新三个管理文件，无源码、数据库或本机环境操作。


## 2026-12-10｜L-029 最终交付复审与 L-030 批准

[负责人决定 / ChatGPT 03 归档] [P02c / C-01] [7c9c3e64381438bfa20dd18d553063551938a610]

- 回读 PR #14 最终源码、lockfile、前后审计JSON、38项测试与构建日志、代理/浏览器摘要；主要整改认可，运行时安全、最新公告适用性、真实字节限制、异步状态、代理及证据仍待收口。[复审6268989034](https://github.com/zoujunh/OA-Knowledge-Lab/pull/14#pullrequestreview-6268989034)；未独立本机复跑或重算全部24项摘要。
- 负责人正式批准 L-030 D01～D04，允许独立 Node 24.24.0 Windows x64 替代候选及必要最小npm安全兼容调整，定向收口及最终回归；不替换全局、不扩大功能。最终精确版本、P02-D16/WP06-D07/C-01 待确认。
- A-02.2 PR #13 固定 f45f823e 阶段复审6268810481，仍BLOCKED；后端继续L-028。此次仅更新三个管理文件，无生产源码、数据库、环境操作或其他分支修改。

- 完成 P02c / C-01（L-030 D01～D04）最终定向收口：在独立便携式 `Node.js v24.24.0`（`npm 11.21.3`）下完成官方 ZIP/exe SHA-256 核验、Vite `GHSA-p4f5-76q4-ffq7` / `GHSA-qppr-rxr4-jjq2` 公告核验、流式 1 MiB 真实字节上限与跨导航异步时序整改、代理固定原因码与实际零转发证明、L-029 报告 UTF-8 恢复、`41/41` Vitest / `typecheck` / `vite build` / `npm audit`（0 漏洞）及真实 A-01 JAR（`579b272`, `WEB_DIFF=0`）浏览器联调，交付 `docs/deliveries/P02C_C01_L030_FINAL_CLOSURE_DELIVERY.md` 与 `experiments/evidence/p02c-c01-l030-final-closure/`，状态 `READY FOR FINAL INDEPENDENT REVIEW`（未合并 `main`，未修改 PR #13 或后端/数据库）。


## 2026-12-10｜A-02.2 L-028 续执行

[Codex Plus / 后端实施与验证] [P02a / A-02.2] [ce28df8f6d603a3eaad653bc053060326544b0eb]

新增非空来源快照、真实 InnoDB 交错和同场景重投证据。完成接收 1213、实际目标/非目标 1062、提交未知无终态和真实权限收口。实库构建 166 通过、2 跳过。服务停止后离线构建 144 通过、27 跳过。完整领域验收继续 BLOCKED。


## 2026-12-10｜L-031 C-01 正式验收

[负责人决定 / ChatGPT 03 归档] [P02c / C-01] [b737186a156695448ea5a66372fcac67a62aea1d]

- 负责人批准D01～D05，接受独立复审6275272305及C01-RR01～04，正式验收C-01；冻结L030精确工具链，限定本机关闭P02-D16/WP06-D07。P02顶层3/29。PR14 Draft/Open，不合并。
- 读取WP07 §7/8.1/10及L025：A03.1/A04前置已满足，按专项门禁推进获准分项；C00.R仍待A05.1，其他UI前置未满足。未新增任务授权或改变职责。
- 同步PR13固定56b96f8a30047e673ac88cdf757e5a2090597067最新开发记录，仍BLOCKED，未独立复审新交付；仅管理归档，无源码、数据库或环境操作。


## 2026-12-10｜L-028 续执行独立复审与 L-032 批准

[负责人决定 / ChatGPT 03 归档] [P02a / A-02.2] [56b96f8a30047e673ac88cdf757e5a2090597067]

- 独立复审6275439452：实际源码、真实锁及异常日志、实库/离线日志、权限/宿主与正式规格重点核验；PARTIAL PASS / BLOCKED。分层验收及未来事件可达性待裁定的两个契约问题由L032明确，仍须实际验证，不能直接转PASS。
- 负责人正式批准L032 D01～D05；Codex继续原PR13，版本化补充、既有Lab服务恢复、三新增实库用例、完整回归和最终权限收口；不新增DDL、不提前启用正式业务。
- 同步PR14固定c032405c2256405d02344f6eb6a9d56340816772的L029～L031管理记录，保留PR13既有L028开发记录。仅三个管理文件变更，无源码、数据库或本机环境操作。P02顶层3/29；C01正式验收、A022仍BLOCKED。

## 2026-12-10｜A-02.2 L-032 实库收口

[Codex Plus / 后端实施与验证] [P02a / A-02.2] [6930d379d4a20adfec53bab3099b0d131d602fa7]

MySQL84Lab 恢复后核验连接身份及权限。三个待执行方法、L-032 合成 RACE-15-D 与 INBOX-09A～09D 通过。最新实库构建 174 通过、2 个历史目标测试跳过。临时权限实际收回，执行状态进入最终独立复审。


## 2026-12-10｜L-033 联合研究复审及候选实施批准

[负责人决定 / ChatGPT 03 归档] [A-04 / A-03.1] [d9d884806982911d9e7a94b0c17d9d08690aac4b]

- 回读四研究文档、核心源码/DDL/向量及冻结条款；CONDITIONAL PASS，仅研究，八项约束记录于 docs/reviews/P02A_A031_A04_INDEPENDENT_RESEARCH_REVIEW.md；未运行Maven、三语言或实库。
- 负责人正式批准L033 D01～D06；先完成A022/L032，再独立后端分支A04核心、A031只读及集成；无新DDL或未批准业务授权。P02-D07待最终验证及确认。
- 同步PR13固定1c2c018ba608cf16b11b6a662be9957466648656管理记录（开发报告174通过/2跳过，待独立复审），完整保留L031与L032。研究分支归档，未修改实施分支。P02顶层3/29。
