# Windows 25H2 R5｜升级准入与数据保护准备

[Codex Plus/只读盘点] [Windows 25H2 R5] [4c1af8f5b54b9019b58e96b1b0b15e9b118827ac]

**升级与全新安装均为 BLOCKED。目前建议保留现有系统，优先准备一次受控就地升级。** 2026-12-09，北京时间。PR #10 保持 Draft。本轮完成准入准备报告，等待 ChatGPT 独立复审和负责人决策。

## 负责人决策摘要

| 问题 | R5 结论 |
| --- | --- |
| 现有系统值得保留吗 | 值得作为迁移起点保留：正式 OA 与 Lab 都有本地变更；两个 MySQL 实例有独立服务和配置；WSL 2 存储、虚拟化软件和工具链均有本地状态。21H2 已停止支持，应尽快补齐升级前置。 |
| 能否合法升到 Enterprise 25H2 | 技术上存在官方完整功能升级路径。设备当前为已激活的 Enterprise KMS 客户端，组织许可范围、设备资格、目标包及后续激活条件未核验。 |
| 必须保护什么 | C/D 个人与开发资料、两套 OA 完整工作树及仅本地的 Git 对象、MySQL81/MySQL84Lab 各自配置和一致性数据、WSL 与虚机/模拟器、必要工具环境、启动恢复材料。 |
| 哪些数据已证实可恢复 | 无。已确认的本机原件、可读取的目录和 Git 历史不能证明独立备份存在、可读回或已恢复。 |
| 再次失败时怎样恢复 | 若自动回滚成功，保全新日志并核对版本、工作区和两套服务。无法启动时用已演练的恢复介质与独立系统/数据备份恢复。成功升级后发现阻断问题时，可在功能仍可用的窗口评估系统“返回”，并另核对应用和新增数据。 |
| 全新安装的成本 | 除相同备份和许可成本外，还需重建驱动、运行时、两库、WSL/来宾、开发配置和应用验证。现有系统不可通过 Setup “返回”恢复，依赖独立镜像或可恢复的原系统盘。 |
| 现在是否具备条件 | 否。备份、关键读回、数据库恢复、许可、目标和回滚未通过。PAN 当前状态已确认，同一设备问题码 0；未来一次受控升级前的准确状态仍须按授权校验。 |

## 交付入口

| 工作包 | 文件 |
| --- | --- |
| WP-R5-01 | [数据保护与恢复准备矩阵](WINDOWS_25H2_R5_DATA_PROTECTION_MATRIX.md) |
| WP-R5-02 | [Enterprise 渠道和许可核验](WINDOWS_25H2_R5_ENTERPRISE_CHANNEL.md) |
| WP-R5-03 | [就地升级与全新安装比较](WINDOWS_25H2_R5_UPGRADE_VS_CLEAN_INSTALL.md) |
| WP-R5-04 | [最终准入门禁矩阵](WINDOWS_25H2_R5_ADMISSION_GATES.md) |
| 取证 | [脱敏原始证据索引及命令结果](../../experiments/evidence/windows-25h2-admission-r5/00_REDACTED_EVIDENCE_INDEX.md) |

## 承接与范围

首次失败仍以 R2 证据为准：0xC1900101-0x40021、SECOND_BOOT / SYSPREP_RESPECIALIZE，最强线索是 Microsoft Bluetooth PAN DeviceInstallHang。R3 验证了 PAN 停用、普通重启后保留及恢复。R4 补充区分了首次失败、17:26 下载取消、18:47 常规重启期间部署取消。R5 未重查下载 ETL 或发起 Windows Update 搜索。 [R2 报告](WINDOWS_25H2_UPGRADE_FAILURE_DIAGNOSIS_R2.md) · [R3 报告](WINDOWS_25H2_REMEDIATION_R3.md) · [R4 补充独立复审](https://github.com/zoujunh/OA-Knowledge-Lab/pull/10#pullrequestreview-6259208910)

普通会话下完成只读查询。涉及提权的 WinRE 有效配置、BitLocker 实际保护和恢复材料、系统备份目录权限及还原演练均停在当前权限边界。未备份、未恢复、未读取密钥、未访问数据库、未启动 Setup、未修改系统或工作区。Windows 和 WP-06 门禁仍未通过，**A-02.1 保持 BLOCKED**。 [Microsoft Enterprise 生命周期](https://learn.microsoft.com/en-us/lifecycle/products/windows-11-enterprise-and-education)
