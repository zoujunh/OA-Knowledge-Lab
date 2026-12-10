# A-03.1 / A-04 联合研究独立审查（2026-12-10）

- 审查人：ChatGPT（03）；研究固定 SHA：d9d884806982911d9e7a94b0c17d9d08690aac4b；基线 c032405c2256405d02344f6eb6a9d56340816772。
- 结论：CONDITIONAL PASS（仅研究）；四份设计文档、245新增行、无源码/DDL变化。实际回读 JcsCanonicalizer、StrictJsonPrevalidator、ReadAuthorization、AuthorizedRawReader、DB-00、JcsContentIdentityTest、41条向量（16正/25负、5 fixture profiles）、WP03 V0.3、WP04 V0.2-R1、WP05 V0.2、WP07 V0.3-R2 相关条款。未执行 Maven、三语言、MySQL；未完整核验参考制品/许可证/安全公告。不得据此关闭 P02-D07 或验收任务。
- A031-R01 P2：报告12表实际列13张（acl_version、policy_binding分别计），logical_document等适用父根按完整读取闭包核验；不得以固定数量代替完整性。
- A031-R02 P1：PolicyGuard→PrincipalMappingGuard，按冻结层次/稳定键取共享锁，同事务current-read，锁后复核完整绑定/域/版本/hash/集合，有界重新发现；普通RR快照不替代权威读。真实并发撤销、读等待、无陈旧放行；受限输出前重授权边界。只读账号SELECT，夹具写与撤销仅另行受控合成fixture角色，实际权限及收回验证。
- A031-R03 P1：401 PRINCIPAL_REQUIRED、403 ACCESS_DENIED、404 NOT_FOUND_OR_NOT_VISIBLE、503 DEPENDENCY_UNAVAILABLE；不创建新HTTP路由。
- A031-R04 P1：Policy/ACL真实字节hash、白名单schema/profile、JCS规范字节重比、完整复合身份、显式metadata/body DENY、空ALLOW_SET、未知/未批capability、跨域/冲突/缺失拒绝。未冻结JSON结构或映射语义不得发明；不引入D08未批全局DENY-override。
- A04-R01 P1：自研为首选候选非正式准入；现有41条历史回归，完整RFC8785 Appendix B、WP05 §8.1/8.2/8.3适用矩阵、五类正式Manifest及ModelRuntimeIdentity v2两例、固定种子binary64差分；保留预期独立来源，差异不得改预期掩盖。
- A04-R02 P1：Java17、Node24.24.0/canonicalize@5.1.0、Python参考cyberphone/json-canonicalization/python3固定32a48195b9b20fe67b1795e39e4509f14d860b45；核验精确解释器、制品摘要/许可证/安全、独立预验证及同字节/hash/唯一拒绝类别；三语言不可降级，测试工具独立于生产依赖。
- A04-R03 P2：WP05候选8MiB/64/128ASCII字节/1048576 Unicode scalar（含键）；边界、资源/并发、输出膨胀、零失败可持久化输出。16项Category而非17，按正式顺序逐项覆盖；NUMBER_PROFILE_RANGE等语义须实装。白名单不可变正式profile而非fixture schema/generic fallback；D-17依赖树、SBOM、精确版本、制品完整性及安全适用性。
- INT-R01 P1：保留WP07正式AND依赖，工程安排先完成A022/L032，再A04核心→A031只读→严格解码集成/实库；独立合规后端基线，不合并前端分支、不引未验收A022为稳定基线、不重复实现JSON。WP04待决角色/正式认证/未冻结PolicyACL语义、P02-D18等继续关闭。A03.1子项不计完整A03。研究阶段通过不代表实施、测试、独立验收或负责人验收。
