# ENV-15 新旧对账

| 项 | 12 月 8 日 | 12 月 9 日 |
| --- | --- | --- |
| Windows | Enterprise 21H2 22000 | 21H2 22000.2176，功能升级未证实 |
| MySQL81 | Running/Automatic，3306/33060 通配 | Stopped/Automatic，无监听 |
| MySQL84Lab | Running/Manual，3307/33061 通配 | Stopped/Manual，无监听，配置与二进制摘要相同 |
| 防火墙和主体 | 全 profile 关闭，NetworkService 共用 | 同上，另证实两服务 SID NONE、共享主体有 Lab 配置权限 |
| UUID | 拒绝读取 | 同上 |
| Maven | 141 项通过 | clean verify 141 项通过 |
| Git | PR #10 Draft 12f326a | 接手一致，隔离树完整 |
