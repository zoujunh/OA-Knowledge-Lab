# A-02.1｜G0-04 升级后门禁矩阵

**本轮执行范围：只读环境复核。进入 A-02.1 实库步骤的整体状态为 BLOCKED。**

| 项 | 状态 | 放行判断 |
| --- | --- | --- |
| 仓库、任务、工作树、HEAD | PASS | 现有执行分支、PR #10 HEAD 和授权目标一致；旧交付是祖先。独立工作树起始干净，正式 OA 和 Lab 桌面树只读盘点。 |
| 冻结输入及 Git 历史 | PASS | P01-02 七件、WP-02、WP-06、WP-07 的本地和 GitHub Blob 一致；PR #9 是入场基线祖先。PR #9、#12 与 main 必须在交付后重新回读。 |
| 静态 SQL 清单 | PASS | 九份迁移 Git Blob 保持一致，Node 校验退出 0；63 表、129 FK、59 复合 FK 是静态结果。 |
| 当前 OS 与升级成功 | PASS | Enterprise 25H2 26200.9457，System Event 19 和 WUA ResultCode=2 可互证。 |
| WU / CBS 重启稳定态 | BLOCKED | CBS RebootPending 两次为 True；待负责人另行安排，复检更新状态和设备。 |
| 设备与驱动 | UNKNOWN | PAN、MediaTek 枚举通过；AMDRyzenMaster Degraded，功能测试未执行。 |
| 工具链默认配置 | FAIL | JAVA_HOME 无效且 Maven 不在 PATH；独立子进程的 Maven 3.9.9 + JDK 17 版本检查通过。 |
| MySQL81 主机侧存活 | PASS | SCM 父进程与监听子 PID 核对，服务正常运行。连接和数据健康 NOT RUN。 |
| Lab 主体、ACL 与网络隔离 | FAIL | 共用 NetworkService，SID 类型 NONE；配置文件由共享主体 FullControl；无已证实的上游回环/禁 X；ActiveStore 防火墙三配置文件停用。 |
| Lab datadir、UUID 与页大小 | BLOCKED | 目录元数据可见；DACL/auto.cnf 拒绝访问，page size 未显式配置且缺初始化/会话证据。 |
| G0-06 连接、迁移和恢复 | NOT RUN | 本轮无 SQL/DDL/DML、无连接、无库账号操作、无备份恢复。 |
| 依赖任务 | BLOCKED | A-02.1 未最终验收，A-02.2 与 A-03 本轮均未启动。 |

[环境复核](../deliveries/P02A_A021_WINDOWS25H2_POST_UPGRADE_G004.md) · [MySQL 核验](../deliveries/P02A_A021_MYSQL_DUAL_INSTANCE_POST_25H2.md) · [工具链回归](../deliveries/P02A_A021_TOOLCHAIN_POST_25H2.md)
