# A-02.1｜25H2 升级后开发工具链回归

| 工具 | 状态 | 实测 |
| --- | --- | --- |
| JDK 17 | PASS（版本命令） | java 和 javac 均退出 0，Oracle 17.0.12 x64。 |
| 默认 JAVA_HOME / Maven 入口 | FAIL | JAVA_HOME 已配置但 bin/javac.exe 不存在；PATH 无 mvn.cmd。绝对路径 Maven launcher 在继承当前环境时以 1 退出并报告 JAVA_HOME 不正确。 |
| 独立 Maven 3.9.9 | PASS（版本命令） | 已有 launcher 在独立子进程绑定有效 JDK 17 目录后，--version 退出 0，返回 Apache Maven 3.9.9（8e8579a9e76f7d015ee5ec7bfcdc97d260186937）和 Java 17.0.12。父进程配置仍无效，没有修改用户或系统环境变量、下载或构建。 |
| Git | PASS | git --version 退出 0，2.51.0.windows.1。两套项目 Git 状态可读，远端和本地对账。 |
| Node.js / npm | PASS（版本命令） | node --version 退出 0，v24.15.0；通过现有 npm CLI 文件执行版本命令退出 0，11.12.1。未执行 npm 安装或构建。 |
| IDEA | PASS（安装登记）；NOT RUN（运行） | IntelliJ IDEA 2025.2.2（252.26199.169）和 Community 2022.1.4（221.6008.13）可见。GUI、项目绑定 JDK 与 Maven 未运行。 |
| WSL / 虚拟化 | PASS（登记）；UNKNOWN（运行） | wsl.exe 可定位、安装登记 3.0.5.0；注册 1 个 WSL 2、存储目录可见。HypervisorPresent=True，固件虚拟化=True，SLAT 字段 False。VMware 17.0.0、VirtualBox 5.2.44 有安装登记。未启动 WSL 或虚机，不能由单一 SLAT 字段判断其运行兼容性。 |
| MySQL 8.1 | PASS（安装、进程、端口）；NOT RUN（连接） | mysql.exe 8.1.0.0、MySQL Server 8.1 登记 8.1.0。实际主机侧状态见双实例报告。 |
| GPU | PASS（枚举）；NOT RUN（负载） | AMD Radeon / 31.0.12024.2005，RTX 3060 Laptop / 32.0.15.9597，均报告签名。未运行 GPU 或模型负载。 |
| 编译和应用回归 | NOT RUN | 未运行 Maven build/test、后端服务、前端 build、数据库客户端会话或来宾。九份迁移仅运行 Node 静态校验。 |

[脱敏证据](../../experiments/evidence/p02a-a021-g004-post-25h2/01_POST_UPGRADE_READBACK.md) · [MySQL 双实例报告](P02A_A021_MYSQL_DUAL_INSTANCE_POST_25H2.md)
