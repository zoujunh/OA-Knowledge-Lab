[Codex Plus / Stage B 实施及开发方验证] [A-03.1 / L-035～L-038] [dbd08a2e2a527549253bc0b71ee7c5750c7f5cfa]

## 2026-12-12 复核入口

- G0-04 在独立 worktree codex/l033-pr15-delivery 执行，仓库 https://github.com/zoujunh/OA-Knowledge-Lab.git ，工作树初始干净。起点 d5e0494c0a7a370da290b3948dd4ffbda90f26f3 与目标分支、PR 15 一致。GitHub 查询为 open、draft、未合并。保护引用见 remote-pre-push.txt。
- L-035 dabf6ad632089ddd0a9d443e12ed8774bf3a595a，L-036 7bec88f75cd86e25f9655bf43108c0ea0bfae371，L-037 59f53b9ef746c2409fda7787f504ed4934676235，L-038 1a9df45d60b5c0a1fcab28863116df89344e439e 与 e62b5ef926b43f5a410b3ae83550ff09ad794b4e。后者 12 个管理文件逐 Blob 相同。冻结迁移、LockPlan、POM、Wrapper、契约与既有实验数据未改。
- 静态核验 node backend/db/verify-migrations.mjs，迁移物理文件哈希在 window1.log，Git Blob 在 migration-blobs.txt。window1.log 中的字典校验由 node backend/db/reconcile-physical-dictionary.mjs 读取 dictionary.json 生成 diff.json。
- 隔离工具在 experiments/a031。JDK 17 javac 编译 Window、Live、Suite 以及两份本轮读取源码，独立输出目录优先于 backend/target/classes，依赖 mysql-connector-j 26.10.0、HikariCP 5.0.1、slf4j-api 2.0.13。未打入应用。Window 的管理员输入仅经本机内存管道，子进程 Live 只获得受限测试连接参数。窗口已经关闭。初始化不可重放，已存在的 schema 或账号触发停止。脚本使用 work/runN 信号逐次启动，work/stop 结束。最终 run7=all。计时、SQL、主键、事务及等待边在 live7.log。合成数据及写方清理见 Suite.fixture、Suite.clean 及 Live.c1。
- 参考入口 scripts/l037-a031-reference.mjs、scripts/l037-a031-reference.py，Java 结果从 Maven 日志 L037_VECTOR 行抽取。每端 24 个唯一 ID，按 ID 对比完整 JSON 对象。scripts/l033-a04-acceptance.ps1 通过 backend/mvnw.cmd 离线 clean verify 并核验完整数值与 Profile。
- 证据文件统一 UTF-8、LF。用户名、主机名及用户目录以占位符替换。Maven 原始日志保留 INFO 空行尾随空格。class-check.txt 按 LIVE 与 Maven 顺序列出反汇编摘要。未提交证书库、凭据、二进制制品或机器绝对目录。
