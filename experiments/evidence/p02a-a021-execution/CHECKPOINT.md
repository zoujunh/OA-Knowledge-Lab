# A-02.1 集中整改｜重启前检查点

[Codex Plus/执行与取证] [P02a / A-02.1] [a242c6bb6dce7ba293b725cac575a69061d9b68c]

此文件是本机重启前的恢复检查点。PR #10 执行基线和远端执行分支均为 a242c6bb6dce7ba293b725cac575a69061d9b68c，PR #9 固定 HEAD f67d55b514c4cd4ed607c84f4fbad5368e737b44，PR #12 HEAD 8e2b529f1bc4c8ef022fef86dc336dcddbf53c1e。独立工作树基线干净。桌面检出的修改和未跟踪文件未操作。读取了 GitHub 执行评论 7554812930 与独立复审 6262418128。

## 已执行

- 2026-12-09 22:53，宿主 Enterprise 25H2 10.0.26200.9457，最后启动 22:05:42.500。CBS RebootPending=True，Windows Update 的 RebootRequired=False，PendingFileRenameOperations 有 16 个非空字符串项（不是 16 次操作）。当前令牌未提升。需要由负责人确认工作已保存，MySQL81 已到空闲/维护窗口且既有备份和数据保护安排就绪，然后执行一次正常重启。不得手工清理挂起标志。
- 22:55 MySQL81 正在运行，Automatic、PID 5468，子 PID 7096 监听 3306/33060。已保全注册二进制、配置、配置内 datadir 字段 SHA-256 和 PID 关系，供重启后对照。仅宿主侧取证，数据库健康未验证。
- MySQL84Lab Manual/Stopped，仍与 MySQL81 共用 NetworkService，两者 SID 类型 NONE。ActiveStore 三配置文件均关闭。待管理员检查隔离、更改范围及 MySQL81 影响后才能推进。
- 工具链实构建使用现有 IDEA 2025.2.2 随附 Apache Maven 3.9.9（8e8579a9…），在启动子进程内显式绑定 Oracle JDK 17.0.12；该子进程的 java、javac 和 Maven 版本一致。mvn -o -B -ntp -Dstyle.color=never -f backend/pom.xml clean verify 退出 0，141 项通过，失败/错误/跳过均为 0。未下载依赖或改全局环境。Maven launcher SHA-256 C3E9E607A37CE2E42F2B3B96C154F5F11C0E9CAF59BDEEE236527DF3110AF1FD。IDEA 项目 SDK、Importer、Runner 未核验。Node v24.15.0、npm 11.12.1，执行基线没有前端 lockfile 或 Maven Wrapper，前端构建 NOT RUN。
- 九份 SQL Blob 与 GitHub 固定树一致，重新计算 SHA-256。node backend/db/verify-migrations.mjs 退出 0，63 表、129 FK、59 复合 FK 和父键顺序静态核对通过。
- WP-06 V0.4 的历史文档页首 DRAFT / NOT APPROVED 与正式决策 L-016 不同。L-016 明确于 2026-12-07 验收当前同一个 Blob 3a050117f79326ad4d261147c3bd8176ca152125（修订提交 97602b96e89e3ddad517e9a96b65f5c9866951d3）。固定文档保持原件，以决策解释其执行效力。L-025 及任务书继续约束实际操作。

## 恢复顺序与停止点

1. 重启由负责人执行。再次检查启动时间、版本、CBS/WU/待重命名和设备状态，确认更新终态，验证 MySQL81 的注册、配置、datadir 摘要及进程监听。若仍挂起或异常则停止 Lab 变更。需要实际 Bluetooth PAN/MediaTek 连接回归的设备或交互由负责人配合。
2. 等宿主放行后，在同一个管理员窗口核对 Lab 精确服务、目录及数据保护，留存原始 SDDL 和有效防火墙策略，落实专用运行主体、ACL、回环/X、影响评估和取证。当前会话非管理员，未触碰 SCM 配置及 Windows 防火墙。未经证明可保护 MySQL81 访问时不得改变全局策略。
3. Lab 精确补丁、独立 datadir UUID、初始化页大小、TLS、账号、驱动与池精确选型仍须核准并验证。全部门禁过线后才按 A-02.1 执行，真实连接、迁移、字典、约束和隔离恢复均 NOT RUN。A-02.1 尚未完成。
