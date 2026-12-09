# WP-R5-02｜Enterprise 25H2 渠道与许可证核验

| 项目 | 状态与依据 |
| --- | --- |
| 当前系统 | **已验证** EditionID 与 CompositionEditionID 均为 Enterprise，非 LTSC、21H2，22000.2176，x64，安装语言 0804（zh-CN）。 |
| 当前激活 | **已验证** Windows Enterprise LicenseStatus=1，VOLUME_KMSCLIENT。历史 R4 记录 Volume:GVLK。此结果证明当前激活机制和状态，组织许可权属、资格和维护窗口中的可用激活路径仍需组织管理员证明。 |
| 组织加入 | **已验证** 当前采样 AzureAdJoined=No、EnterpriseJoined=No、DomainJoined=No，当前用户 WorkplaceJoined=Yes。用户注册与设备加入不同，未核验 MDM、订阅和具体组织资格。 |
| R4 更新提供 | **历史已验证** 默认服务为 Windows Update，末次缓存和在线查询均无可安装项。R5 只读确认功能更新仍暂停，未重扫。历史 25H2 修订、amd64 证据与旧 Setup 的 Professional 字段并存，当前没有核验为 Enterprise zh-CN 的实际目标。 |
| 官方来源 | **文档已验证** Microsoft 公布通过 Windows Update 客户端策略、WSUS/Configuration Manager 和 Microsoft 365 管理中心交付 25H2。是否适用于本设备，需组织确认实际提供和目标。 |
| 目标介质 | **未验证** C/D 根、桌面、下载、现有 Setup Sources 五处浅查未看到 ISO/WIM/ESD/SWM。范围有限，未查组织或外置源、未启动或挂载介质。 |
| 版本路径 | **文档已验证** 通用渠道支持跨版本直接升至受支持的通用版本；源 21H2 已停止支持，微软要求联系组织客户代表。21H2 需要完整功能升级，KB5054156 独立启用包仅适用于符合前置条件的 24H2。 |
| x64 / zh-CN / Enterprise | **源已验证、目标未验证**。要求实际提供为 Enterprise 通用渠道、25H2/26200 系列、x64、zh-CN。介质核验需区分镜像索引与文件名。 |
| 保留应用 | **未验证**。以后若选媒体，须从现有 Windows 会话进入获批就地 Setup，核对源系统默认 UI 语言与介质一致，并在最终确认页面实际看到“保留个人文件和应用”被选中。若仅保留文件、Edition 不同或存在兼容性阻拦，停止。若选受管推送，由组织验证同等迁移行为和部署配置，再批准执行。 |

## 渠道选择

1. 若组织确认设备有有效权利，优先验证现有 Windows Update 或组织受管提供的确切版本。恢复更新可能推进现有任务；R5 保持暂停，不重新查询、不恢复。必须区分“公开可获取”与“设备已获准提供”。
2. 若现有渠道不能确认目标，使用有权组织的 Microsoft 365 管理中心批量许可下载，或由组织管理员通过 WSUS/Configuration Manager 提供匹配的完整功能升级。记录内部批准、介质官方来源及提供方可获得的校验信息，并在获准后核验镜像索引、Edition、语言、架构和版本。安装助手或面向消费者的通用下载不能据名称证明指定企业版本、渠道或许可权利。
3. 由组织确认原机和目标拥有适用许可、维护时可用的合法激活机制，以及若采用 KMS 所需的组织网络联通性。订阅激活如被提出，应单独核对基础 Pro 许可、受支持系统、Entra 或混合加入及许可分配。订阅激活也不负责升系统版本。未查询密钥、KMS 地址或用户账户。

本机 GE25H2 标记 Green、无可见 GatedBlockId，仅是静态读回。维护窗口仍需检查适用已知问题与实际 Setup/受管渠道的兼容性结论。手工介质不能用来绕过实际阻拦。本轮没有确认正式升级资格或目标激活。

[Microsoft 企业渠道](https://learn.microsoft.com/en-us/windows/whats-new/whats-new-windows-11-version-25h2) · [批量许可下载](https://learn.microsoft.com/en-us/microsoft-365/commerce/licenses/download-vl-products) · [Windows 升级路径](https://learn.microsoft.com/en-us/windows/deployment/upgrade/windows-upgrade-paths) · [KB5054156](https://support.microsoft.com/en-us/servicing/os/windows/docs/2025/02/kb5054156-feature-update-to-windows-11-version-25h2-by-using-an-enablement-package) · [批量激活](https://learn.microsoft.com/en-us/windows/deployment/volume-activation/activate-windows-clients-vamt) · [订阅激活](https://learn.microsoft.com/en-us/windows/deployment/windows-subscription-activation) · [Setup 语言规则](https://learn.microsoft.com/en-us/windows-hardware/manufacture/desktop/windows-setup-command-line-options) · [Safeguard Holds](https://learn.microsoft.com/en-us/windows/deployment/update/safeguard-holds)
