# A-02.1｜25H2 升级后脱敏原始证据

采样 2026-12-09 22:30–22:34，北京时间。以下保留命令、原始输出字段和值；用户目录、配置路径、账户细节和可识别信息不提交。普通令牌，Admin=False；权限拒绝均保持原状。各结果状态以门禁矩阵为准。

## Windows

- [PASS] Win32_OperatingSystem、CurrentVersion、NLS、SYSTEM/Setup：Enterprise/Enterprise, 25H2, 26200.9457, X64, 0804, LastBoot=22:05:42.500, Setup/Phase/OOBE=0。取样无 SetupHost/SetupPrep/SetupPlatform/WindowsUpdateBox。
- [PASS] WUA QueryHistory：2026-12-09T14:09:25（UTC），ResultCode=2，Operation=1，HRESULT=00000000，Revision=1；System Event 19 Windows 11, version 25H2，22:09:30.807。
- [BLOCKED] WUA IsBusy=False、RebootRequired=False，WU RebootRequired 键不存在；CBS RebootPending=True（22:30:53 及 22:33:28），PendingFileRenameOperations 非空 15 项。PausedFeatureStatus=1，PauseEnd=2027-01-13T14:29:53Z。
- [UNKNOWN] 默认 SetupDiag XML、Results 注册表键、Windows.old 对应 XML 未找到。现有 Windows Panther setupact.log 末写 22:29:32.2719165；读取正文返回 GetContentReaderUnauthorizedAccessError；旧 Rollback 指定路径未找到。未执行工具。
- [UNKNOWN] 启动后的第一轮 System=314，Setup=222，Kernel-PnP/Configuration=220，DeviceSetupManager/Admin=103，WindowsUpdateClient/Operational=19。定向 System 筛选未观察到 WHEA、BugCheck 或 Critical Kernel-Power。Kernel-PnP 442（22:05:57.135）和 411（22:28:15.992）均未匹配 PAN/MediaTek 标识，未归因。
- [PASS/UNKNOWN] Get-PnpDevice PresentOnly：254，非 OK 1（AMDRyzenMaster Device / System / Degraded / CM_PROB_NONE）。PAN 精确匹配 R3 实例，OK、0、bthpan.inf、10.0.26100.8972；MediaTek OK、0、oem13.inf、1.3.17.169。GPU 两条已签名驱动；C 132.1 GiB 空闲、D 304.6 GiB，两卷 Healthy/OK。未做设备负载。

## MySQL 与隔离

- [PASS] Win32_Service：MySQL81 Running, Auto, PID=5468, Exit=0；MySQL84Lab Stopped, Manual, PID=0, Exit=1077。mysqld.exe 配置制品文件版本 8.1.0.0 / 8.4.13.1。Win32_Process：5468 mysqld.exe 创建 22:05:56.964，7096 mysqld.exe 父 PID=5468，创建 22:05:57.275。命令行不可见。
- [FAIL] SCM：两服务均 NetworkService，sc.exe qsidtype 均成功、SID type NONE。可解析服务 SID 的 SHA-256，MySQL81 629654d1c30fbdb3fad04de26c44c7f59c2a667379eaa2fe7c658f56aa4719fe，MySQL84Lab 2343b1dcd21b14512d138418fce341c2516dba89f84dcb8b3f8214713df3757b。哈希标识服务 SID，非运行令牌成员证明。
- [FAIL] Get-NetTCPConnection / netstat -ano -p TCP / TCPv6：0.0.0.0:3306、0.0.0.0:33060、[::]:3306、[::]:33060，全部 PID 7096。3307/33061/13306 无监听。Get-NetFirewallProfile -PolicyStore ActiveStore：Domain/Private/Public Enabled=0，DefaultInboundAction=4（原始枚举值）；Get-NetConnectionProfile 只观察到 Public。
- [BLOCKED] 仅配置白名单：两服务均显式 defaults-file，无 include 或所查命令行覆盖；exe、config、datadir 路径词法不等。Lab classic port=3307，mysqlx_port=33061，bind_address/mysqlx_bind_address/mysqlx/skip_mysqlx/innodb_page_size 无显式项；tmpdir 未显式。log_error 原值相同且 Lab 为相对路径，落点未核验。
- [FAIL/BLOCKED] Get-Acl Lab config：继承规则 4，NetworkService/System/Administrators Allow FullControl，Users Allow ReadAndExecute。程序目录 5 条继承规则，NetworkService/Users/AuthenticatedUsers ReadAndExecute，SYSTEM/Administrators FullControl。Lab datadir 根存在、当前节点 Reparse=False，Get-Acl 拒绝访问；auto.cnf Get-Item UnauthorizedAccessException，UUID 未取得。未读取 db 文件或进行任何 SQL。

## 工具链和 Git

- [PASS/FAIL] java -version / javac -version 17.0.12 exit 0；当前 JAVA_HOME 不包含 bin/javac.exe。mvn.cmd 不在 PATH。独立入口用原环境运行 --version exit 1；仅子进程提供 JDK 17 目录，--version exit 0，Apache Maven 3.9.9 / Java 17.0.12。父环境读回仍无效，系统环境未修改。
- [PASS] Git 2.51.0.windows.1 exit 0；Node v24.15.0 exit 0；npm CLI 11.12.1 exit 0。IDEA 252.26199.169 和 221.6008.13 注册可见。WSL 3.0.5.0、1 个 WSL 2、存储可见。HypervisorPresent=True、VirtualizationFirmwareEnabled=True、SLAT=False（原始字段）。VMware 17.0.0、VirtualBox 5.2.44。界面/来宾与编译均 NOT RUN。
- [PASS] 桌面工作区 git --no-optional-locks status 均退出 0：OA HEAD 2dd207bd6763696b3a5d3e76314e2f8b1256f87d，暂存 0、未暂存 15、未跟踪 76；Lab HEAD 5a5d2afc17ff8bf429638cbe10e4d995b8bf9bd7，暂存 0、未暂存 1、未跟踪 12。文件内容未读取。
- [PASS] 任务 HEAD / PR #10 入场 b14e5ec74eb76d28916f28196a012dd9e0afd01b，旧 61698917415d1269eec51ab3bc8c80adc003d515 是祖先，变更仅上轮报告证据。PR #9 f67d55b514c4cd4ed607c84f4fbad5368e737b44、#12 8e2b529f1bc4c8ef022fef86dc336dcddbf53c1e、main 6e50bbcc2002dd9b3abd046b39093d3cbe6af429。PR #9 祖先检查退出 0。保护范围 diff 退出 0。
- [PASS] node backend/db/verify-migrations.mjs 退出 0：DB-00..05 = 16/8/12/13/11/3，63 表（7 auxiliary），生成列 4。FK-01..03 = 102/15/12，129 RESTRICT FK（59 复合）。九文件 Blob 对照前轮清单一致。工作目录文件 SHA-256 见下表，Git Blob 作为提交内容身份。

| 迁移文件 | 工作树 SHA-256 |
| --- | --- |
| DB-00__stable_roots.sql | 54974c2291f7c245b87950567d4b7ab2b2f356890231b400e27f9f6c6b0363c2 |
| DB-01__raw_document.sql | 1ce6d7e902a7420eaad1a5d4a2d0d475963aa21942295d336e5e794665942ec0 |
| DB-02__mapping_and_scope.sql | b1e5a6f4aab729227f148af04e8dcf4bd46e365b585e9d322c504d20d729c49e |
| DB-03__wiki.sql | fd4b3279b264bf955a9014b4f14070245e11ba4c18d56f38d85feb9b76b66b14 |
| DB-04__retrieval_and_run.sql | c740011140a1f447e513c73567fd5bfa6afdc934606f2e44c5924999023621c5 |
| DB-05__outcome_and_outbox.sql | 1f4065b012aa7211ef79a04cf3eabad50e7e83f7d7ce1088b0ee0c9dfc55a161 |
| FK-01__acyclic.sql | 512cef42e03554c3a48dc229b48e82bb95197b97c4bc2580c4b73c96e145b04b |
| FK-02__cycle_base.sql | a27d0d430c05d8d1eea61a8f9bd47ed7e9b5c9a2b7f1e2e8aea7d521a732ecbc |
| FK-03__cycle_pointers.sql | 8058c0867f1c7eaf34d781eb47acb47d6d32acaf582fca454fdbc1843c2e9834 |

GitHub 固定 ref 回读七份冻结文档和三份工作包，与本地 git ls-tree 一致。P01-02 固定 ref 0bc14643f50d946971715ecdc9349a59d7d65605，其余工作包位于入场 HEAD。

| 规范性输入 | Blob SHA |
| --- | --- |
| docs/design/P01_MVP_TECHNICAL_CONTRACT_V0.2.7_PATCH.md | adfdf96931238f8e0c4e924982dac55841eb90a4 |
| docs/design/P01_LOGICAL_DATA_MODEL_V0.2.7_PATCH.md | 02c42fc7a763d7c47b33d381ce0c52ec7aca252f |
| docs/contracts/P01_MINIMAL_API_CONTRACT_V0.2.7_PATCH.md | 8481b36c53f5fc12aca29c0e8535796a7fdfad7d |
| docs/acceptance/P01_W01_W12_ACCEPTANCE_MATRIX_V0.2.7_PATCH.md | 827d135df004b832bd503916d75a86e6e86cb574 |
| docs/design/P01_DECISION_TRACEABILITY_V0.2.7_PATCH.md | 932fce6933929e4eb726ccac0f27abb194b44b44 |
| docs/reviews/P01_02_V0.2.7_REMEDIATION_BACKLOG.md | 222f85249747259352f6483a714c9ff0a0964275 |
| docs/deliveries/P01_02_V0.2.7_CANDIDATE_DELIVERY.md | a4821a1b607e1308be8a5ac3311e8f23d7f720d5 |
| docs/design/P01_PHYSICAL_DATA_MODEL_DDL_SPEC_V0.2.md | bfa8df926049c0146d8f0604d67476902b39224f |
| docs/design/P01_WINDOWS_ENVIRONMENT_PREPARATION_RUNBOOK_V0.4.md | 3a050117f79326ad4d261147c3bd8176ca152125 |
| docs/tasks/P02_IMPLEMENTATION_BREAKDOWN_V0.3-R2.md | d54794c97ce5a046177bc6f4935b43ba41e987b1 |

[前轮输入与九份 Git Blob](../p02a-a021-g004/02_GITHUB_BASELINE.md) · [本轮准入矩阵](../../../docs/reviews/P02A_A021_G004_POST_25H2_GATE_MATRIX.md)
