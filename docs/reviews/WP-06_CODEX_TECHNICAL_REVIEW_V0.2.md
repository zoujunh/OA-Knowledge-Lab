# WP-06 V0.2｜Codex 第二轮独立技术审查

[Codex Plus / Windows 环境与运行基础设施独立审查] [P01-04 / WP-06] [f5107f996a1a8fae959a911a206e89e922b32fa5]

**REVISE REQUIRED**。11 项中 5 项在规格层关闭，6 项仍有修订，其中命令授权措辞并入安装顺序问题。其中 4 项为 P1：MySQL 启动与身份门禁、Token 证据降级、封存完整性和安装启动顺序。实际部署与测试均未执行。

## 固定对象和治理依据

- 从 GitHub 重新读取[手册](https://github.com/zoujunh/OA-Knowledge-Lab/blob/f5107f996a1a8fae959a911a206e89e922b32fa5/docs/design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.2.md)，来源 Commit `f5107f996a1a8fae959a911a206e89e922b32fa5`，Blob `0eb454c7c5e17cc22bb6e9589b99e2f7661d89ec`。实际分支起始 HEAD 为 `6d633c97a475307891f09c2ea098a08dac906eb6`；相对来源提交只新增 L-015 决策与状态更新，手册 Blob 相同。[当前决策](https://github.com/zoujunh/OA-Knowledge-Lab/blob/6d633c97a475307891f09c2ea098a08dac906eb6/docs/DECISIONS.md) · [当前状态](https://github.com/zoujunh/OA-Knowledge-Lab/blob/6d633c97a475307891f09c2ea098a08dac906eb6/docs/PROJECT_STATUS.md)
- 回读[第一轮报告](https://github.com/zoujunh/OA-Knowledge-Lab/blob/f455daf7e91554a931e16ab40282a4ac0bf124e3/docs/reviews/WP-06_CODEX_TECHNICAL_REVIEW_V0.1.md)，Blob `aee13a5e24e4ea906727d6d0e5996557c133a577`。按仓库接手顺序读取 AGENTS、协作协议、项目状态与决策，并核对[任务书](https://github.com/zoujunh/OA-Knowledge-Lab/blob/f5107f996a1a8fae959a911a206e89e922b32fa5/docs/tasks/P01-04_IMPLEMENTATION_SPEC.md)与[P01-01 历史交付和四份原始记录](https://github.com/zoujunh/OA-Knowledge-Lab/blob/49131a88e4494b1aa25cdf98d91163b1aa735a45/docs/deliveries/P01_01_ENV_CHECK_DELIVERY.md#L89-L94)。
- L-009 冻结 P01-02，L-011 仅授权编制规格，L-012 接受 WP-02 R1 文档，L-014 接受 WP-05 R3 及 Token 证据残余风险，L-015 批准 V0.2 编制、新建 8.4 独立 Lab 实例方向和保留原 8.1.0。V0.2 §1.1、§8.1、§17 正确区分方向与最终参数；MySQL84Lab 和 13306 仍为候选。权限映射仍依 WP-04，不由服务账号或本轮审查新增 capability。

## 第一轮 11 项关闭矩阵

| 原问题 | V0.2 修订位置 | 实际依据与剩余缺陷 | 状态与修订要求 |
|---|---|---|---|
| P1 WP06-F04-01 实例防误连 | §8.2–8.6 [L373–492](https://github.com/zoujunh/OA-Knowledge-Lab/blob/f5107f996a1a8fae959a911a206e89e922b32fa5/docs/design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.2.md#L373-L492) | 独立服务、配置、data/log/tmp、回环 13306、X 默认禁用，禁止 3306/旧服务回退；探针具有 UUID、版本、端口、datadir、schema、账号和会话配置检查。首次要求已存在目标 schema/探针账号，但两者创建又受身份门禁。独立探针通过也无法证明迁移器及应用连接池实际使用同一目标和预期账号。 | 未关闭。按 R2-01 补引导与使用连接门禁。 |
| P1 WP06-F04-02 完整 DDL/事务/并发 | §8.5、§15 [L435–483](https://github.com/zoujunh/OA-Knowledge-Lab/blob/f5107f996a1a8fae959a911a206e89e922b32fa5/docs/design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.2.md#L435-L483) | 区分目录展开、真实 DDL、事务及 W/RACE，要求父 UK、即时 FK、CHECK、生成列、16 KiB/DYNAMIC、SQL mode、时区/隔离和列级排序，未把静态结果写成运行通过。 | 规格关闭；实际测试 Not Run。 |
| P1 WP06-F05-01 Windows/Ollama 部署前置 | §4、§9.1–2 [L498–518](https://github.com/zoujunh/OA-Knowledge-Lab/blob/f5107f996a1a8fae959a911a206e89e922b32fa5/docs/design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.2.md#L498-L518) | 明确 Build 22000、停止服务周期及未确认 Enterprise 支持时停止；要求安装器来源、签名/SHA、空间、驱动、版本更新策略，并禁止外网、局域网及浏览器直连。实际安装验收仍需确认安装器后台启动的授权与网络配置。 | 规格关闭；安装执行顺序见 R2-04。 |
| P1 WP06-F05-02 模型身份及实际 Token | §9.3–5 [L520–563](https://github.com/zoujunh/OA-Knowledge-Lab/blob/f5107f996a1a8fae959a911a206e89e922b32fa5/docs/design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.2.md#L520-L563) | Tag 与 digest 分离，列出 Tokenizer、pooling、维度、两层归一化和 truncate=false，也拒绝用本地推导冒充真实 Token。§9.4(4) 与 §16(5) 只写评测/verified 结果，未落实 WP-05 对可复现持久化和索引启用的拒绝及两个 null 字段的要求。 | 未关闭，见 R2-02。 |
| P1 WP06-F06-01 封存与防篡改 | §11 [L653–716](https://github.com/zoujunh/OA-Knowledge-Lab/blob/f5107f996a1a8fae959a911a206e89e922b32fa5/docs/design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.2.md#L653-L716) | 已设 staging/sealed/ledger、DACL/SACL、Gold 分权、同切点备份及新根恢复；未定义在原子发布前停止运行主体写入，也未定义目录发布与独立账本登记间的崩溃中间态。 | 未关闭，见 R2-03。 |
| P1 WP06-F07-01 安装与启动 | §10、§14、§16 [L793–809](https://github.com/zoujunh/OA-Knowledge-Lab/blob/f5107f996a1a8fae959a911a206e89e922b32fa5/docs/design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.2.md#L793-L809) | 已有候选端口、IPv4/IPv6 核验、UNKNOWN、strictPort、分层探针和按 PID/服务关停。§14 仍把 MySQL 启动列在探针及 DDL 之后，并把 Ollama 启动列在 pull 之后；证据树准备晚于可能生成执行证据的阶段。 | 未关闭，见 R2-04。 |
| P2 WP06-F01-01 JDK/IDEA/Wrapper | §5 [L214–269](https://github.com/zoujunh/OA-Knowledge-Lab/blob/f5107f996a1a8fae959a911a206e89e922b32fa5/docs/design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.2.md#L214-L269) | 对齐 Java 17、Boot 3.2.5 候选及 SDK/importer/runner/toolchains；区分 Maven distribution、Wrapper 模式和 JAR 校验。 | 规格关闭；实际版本和构建待验。 |
| P2 WP06-F02-01 Node/npm 复现 | §6 [L273–319](https://github.com/zoujunh/OA-Knowledge-Lab/blob/f5107f996a1a8fae959a911a206e89e922b32fa5/docs/design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.2.md#L273-L319) | 锁精确版本、lockfile、安装选项和生命周期脚本，检查 Windows x64 预编译制品并单独批准原生工具。 | 规格关闭；构建 Not Run。 |
| P2 WP06-F03-01 Python/venv 安全 | §7 [L329–361](https://github.com/zoujunh/OA-Knowledge-Lab/blob/f5107f996a1a8fae959a911a206e89e922b32fa5/docs/design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.2.md#L329-L361) | 已先枚举再用已安装绝对路径，pip 修复限定 venv。L356–358 仍以裸尖括号占位符作 PowerShell 命令；不能按示例解析，含空格路径的可执行文件也须用调用运算符。 | 规格安全策略已修，示例需修，见 R2-05。 |
| P2 WP06-F06-02 路径/凭据脱敏 | §12 [L722–741](https://github.com/zoujunh/OA-Knowledge-Lab/blob/f5107f996a1a8fae959a911a206e89e922b32fa5/docs/design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.2.md#L722-L741) | 禁止报告明文路径、连接串和密钥，覆盖 staged、日志、参数、历史及泄漏后的轮换。 | 规格关闭。 |
| P2 WP06-F08-01 副作用分级 | §13 [L745–785](https://github.com/zoujunh/OA-Knowledge-Lab/blob/f5107f996a1a8fae959a911a206e89e922b32fa5/docs/design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.2.md#L745-L785) | SELECT 属连接、模型推理与服务访问分开，Wrapper/npm/pip 单独标识。L760 “最高副作用等级”可误读为覆盖其他授权，尤其 R7 把查询和下载合并，安装器自动启动也同时要求 R3/R4。 | 归类大体关闭；授权措辞需随 R2-04 明确，随该阻断复审。 |

## 新发现与最小继续修订

1. **R2-01｜P1｜数据库引导与连接身份。** §8.4 L416–433、§8.6 L487–492。将初次实例身份与常态 schema 会话拆开。启动后先检查 Windows 服务与明确的配置、数据目录、监听，使用隔离授权的一次性引导身份，在尚无 schema 时核对实例指纹；登记 UUID 的依据应来自已确认的 Lab 实例，禁止首次任意连接自登记。核对通过后才经独立授权创建 schema 和账号。常态验证迁移器、应用连接池各自实际建立的连接，检查目标、schema、有效账号和会话状态，覆盖重新连接，且在任何自动初始化/迁移/业务 SQL 前完成。用探针身份证明实例后仍须验证实际使用连接。[MySQL 多实例](https://dev.mysql.com/doc/refman/8.4/en/multiple-windows-servers.html)
2. **R2-02｜P1｜Token 降级未继承完整拒绝语义。** §9.3–4 L527–551 与 §16 L861–862。明确不可证实请求的 `model_input_token_count` 与 `token_sequence_sha256` 均为 null，排除精确统计和要求可复现的持久化与索引启用。允许受控保存失败摘要。通过 WP-05 完整 Profile 验证后端归一化的 mode、算法、精度和实现版本，并拒绝声明与实际不匹配或行为不可验证；本地 tokenizer 推导继续只作预估。L537 的“实际请求输入”只作受控核验，正常运行证据保存摘要，不保存正文、Gold 或原始 Token IDs。[WP-05 §3.4、§6.1](https://github.com/zoujunh/OA-Knowledge-Lab/blob/f5107f996a1a8fae959a911a206e89e922b32fa5/docs/design/P01_MODEL_RUNTIME_JCS_SPEC_V0.2.md#L171-L201)
3. **R2-03｜P1｜封存校验窗口与提交状态。** §11.2–5 L668–708。运行主体在 staging 有写权，验证与改名之间可发生写入；同卷移动也不能假定继承目标 ACL。封存主体应在私有暂存区获取独占快照或移交写权后验证，限制已有写句柄和重解析点，核验实际 sealed 对象与有效 ACL。定义发布后、账本追加前以及崩溃恢复的状态：仅当已提交 ledger 记录与 sealed 包双向匹配时对读者可见，孤儿包/账本项一律隔离，以不可覆盖的 seal ID 幂等恢复。跨卷先复制到目标卷私有暂存再验证与发布。管理员和备份特权残余威胁按现有 §11.4 保留。[Microsoft 文件移动/复制权限](https://learn.microsoft.com/en-us/troubleshoot/windows-client/windows-security/permissions-on-copying-moving-files)
4. **R2-04｜P1｜将 §10 与 §14 合成单一依赖序。** L594–625、L745–785、L793–809。MySQL 顺序为初始化及服务注册 → 启动及主机核验 → 引导身份 → 授权建库/账号 → 常态身份 → DDL → 事务/并发。Ollama 安装器可能自动启动，须在安装前批准并核验受控回环/禁云方案，安装后验证监听和版本，再批准 pull 与独立推理；明确版本/模型清单 HTTP 探针不启动服务且不推理。先就绪证据 ACL/封存和账本，再产生模型运行证据；若 DDL 提前跑，先准备其独立证据域。命令同时触发多项授权时须全部满足，区分 HTTP 探针、下载、推理，不用“最高等级”替代其他授权。前端 strictPort、后端代理保持 `/api/lab/v1`，故障时只关停核验过的本次 Lab 进程。[Ollama Windows](https://docs.ollama.com/windows) · [Vite 端口](https://vite.dev/config/server-options.html#server-strictport)
5. **R2-05｜P2｜Windows 命令定性。** §7.2–3。将占位符改为引用已确认的路径变量，示例形式如行内 `& $VerifiedPythonExe -m venv $ApprovedVenvPath`。只使用确认安装的解释器绝对路径启动，枚举 `py -0p` 与实际启动分开。用运行前绝对路径校验避免 app execution alias 或安装管理器隐式选择。[Python Windows](https://docs.python.org/3.14/using/windows.html)

## 基线一致性与实际可行性

- P01-02 V0.2.7 技术补丁 `adfdf96931238f8e0c4e924982dac55841eb90a4`；WP-02 `bfa8df926049c0146d8f0604d67476902b39224f`、WP-03 `f42f5145b060c39a04414992c9c740335014b8e8`、WP-04 `bbafcf5e64c6c45d4ece727654c5b4642edc8db5`、WP-05 `73684ebb3f42ad41f61a7e831f8c85b3cbfedfaa` 本轮均从 GitHub 重新取得。第一轮 129 FK、63 候选项、28 锁序和 2184 字节的静态结论只沿用于同一个 WP-02 对象；本轮核对 V0.2 的实际验收范围。16 KiB/DYNAMIC 下 2184 < 3072，仍须以批准的精确 MySQL 8.4 及驱动，对实际实例和会话收集列级 collation、SQL mode、时区/隔离、DDL、负例和跨连接 W/RACE。MySQL81 保留，任何连接当前均 Not Run。[冻结技术契约](https://github.com/zoujunh/OA-Knowledge-Lab/blob/0bc14643f50d946971715ecdc9349a59d7d65605/docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md) · [WP-02](https://github.com/zoujunh/OA-Knowledge-Lab/blob/f5107f996a1a8fae959a911a206e89e922b32fa5/docs/design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md) · [InnoDB limits](https://dev.mysql.com/doc/refman/8.4/en/innodb-limits.html)
- 历史 P01-01 显示 Windows 11 Enterprise Build 22000、RTX 3060 Laptop 6 GiB、驱动 595.97、可用 RAM 3.08 GiB。21H2 Enterprise 生命周期已结束；§4.1 的 STOP 充分，不以历史驱动推断当前可装。官文 Windows 551.61、安装器至少 4 GB（模型另计）是版本核查的起点，仍需确认目标版本支持当前 edition、驱动及资源峰值。应用应限制回环且不让浏览器直连；本机其他主体能访问无认证端口的风险须在实际部署审批中确认。[Windows 生命周期](https://learn.microsoft.com/en-us/lifecycle/products/windows-11-enterprise-and-education) · [Ollama Windows](https://docs.ollama.com/windows) · [本机 API 认证](https://docs.ollama.com/api/authentication)

## 命令块逐条复核

| 位置 | 命令及实际副作用 |
|---|---|
| §4.2 L185–190 | Get-ComputerInfo、两条 Get-CimInstance、Get-Volume、Get-Command 为本机查询；nvidia-smi 执行已核验的驱动工具查询，不启动模型。 |
| §5.1 L227–231 | 两条 where.exe、java/javac -version、Test-Path 为读取或版本查询；先验证可执行来源、JAVA_HOME 非空及实际根目录，输出脱敏。 |
| §5.2 L248–250 | Get-Command mvn、Test-Path、Get-Content 只读；没有调用 Wrapper。正文中的 Wrapper 执行可能下载发行包/依赖并写缓存。 |
| §6.3 L311–316 | 两条 where.exe、node/npm --version、两条 npm config get 为解析/版本/配置查询，脱敏路径。正文 npm ci 会重建 node_modules、下载且运行生命周期脚本；npm run build 会执行项目脚本并写文件，网络副作用依脚本。 |
| §7.2 L336–338 | py -0p 枚举、Get-Command、where.exe 查询；实际解释器启动必须按 §7.2 先核验其存在与自动安装策略。 |
| §7.3 L356–358 | venv 创建目录且通常离线初始化 pip；后两条为核验后版本查询。ensurepip 修改目标 venv；pip install 写入并可能联网；激活只改会话。 |
| §10.2 L586–589 | ports 赋值只改会话；查询/过滤/投影监听元数据，不连接端口。查询失败按 UNKNOWN 处理。 |
| §10.5、§13 正文 | MySQL SELECT 探针仍为连接。初始化、注册、启停、DDL/DML 各需对应授权。Ollama 本机版本/列表 HTTP 是服务访问；pull 会下载；embed 会加载并推理。云及付费 API 单独授权。§10.6 的 taskkill 示例仅作禁止性引用，执行会终止进程。 |

## Not Run、待决和停止

ENV-01～22 均 Not Run。未运行手册命令、真实构建、服务或 ACL 配置、数据库连接/DDL/DML、模型下载与推理、备份恢复或任何环境测试。实际工作仅为 GitHub 文本/对象核验、官方资料核查和规格交叉审查。

负责人仍须决定具体 Windows/运行器支持组合、安装包及补丁、服务实例/账号/目录/端口、模型和运行预算、证据与 Gold 的托管及备份保留、受特权篡改威胁时的独立账本方案。下一轮修订应优先关闭 R2-01～04 并修正命令示例。结论 **REVISE REQUIRED**；等待 ChatGPT 独立复审及负责人决定。
