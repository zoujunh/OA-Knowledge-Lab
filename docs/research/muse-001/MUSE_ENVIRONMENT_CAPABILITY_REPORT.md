# MUSE 环境能力核验报告

**核验对象**：绘梨衣（Meta Muse，模型 Muse Spark 1.3）的持久化 Linux 工作环境
**核验时间**：2026-12-04 22:17 CST
**核验方式**：只读、非破坏性命令行核验。未安装任何新依赖，未拉取模型，未部署 RAGFlow，未修改任何 OA 仓库或数据库。
**核验命令示例**：`uname -a`、`cat /etc/os-release`、`nproc`、`free -h`、`df -h`、`java -version`、`mvn -version`、`python3 --version`、`node --version`、`docker --version`、`curl -I https://huggingface.co`、临时本地 HTTP 服务测试（`python3 -m http.server 18080`，测试后立即停止并删除临时文件）。

> 阅读说明：本报告只写实测结果。凡未实测的，写“未验证”，不写“通过”。

## 1. 操作系统与 CPU

| 项目 | 实测结果 |
|---|---|
| 操作系统 | Ubuntu 24.04.5 LTS（Noble Numbat），内核 Linux 7.0.0-44-generic |
| CPU 架构 | x86_64 |
| CPU 型号 | AMD EPYC 9D25 126-Core Processor（宿主机型号；本环境可见 4 核） |
| 可见 CPU 核心数 | 4（`nproc` = 4，`/proc/cpuinfo` 4 个 processor） |
| 负载（核验时） | load average 1.08 / 0.63 / 0.32，运行 5 分钟 |

## 2. 内存与磁盘

| 项目 | 实测结果 |
|---|---|
| 总内存 | 7.7 GiB |
| 已用 / 空闲（核验时） | 已用 6.2 GiB，空闲 138 MiB，可用 1.5 GiB，buff/cache 1.7 GiB |
| Swap | 1.0 GiB（已用 115 MiB） |
| 家目录磁盘 | 150 GB 总容量，已用 722 MB，可用 149 GB（1%） |
| `/tmp` | tmpfs 512 MB |
| 工作区总大小 | `~/workspace` 约 431 MB |

**判断**：磁盘充足；内存偏紧。核验时可用内存仅 1.5 GiB，大型 Java 服务 + 向量库 + 模型同机运行会有压力，需实测而非假设。

## 3. 语言与工具链

| 项目 | 实测结果 |
|---|---|
| Python | 3.12.3（系统自带），pip 24.0 |
| Node.js | v24.22.1，npm 10.9.4 |
| Java | **未安装**（`java: command not found`，`/usr/lib/jvm` 不存在） |
| Maven | **未安装**（`mvn: command not found`） |
| Docker | **未安装**（`docker: command not found`） |
| Docker Compose | **未安装**（随 Docker 一同缺失） |
| git / curl / wget | 均可用 |
| systemd | systemd 255（存在，但本环境为受管运行时，服务持久化能力未验证） |

## 4. 持久化 HTTP 服务

- 实测：在 `127.0.0.1:18080` 用 Python 内置 HTTP 服务临时监听，`curl` 返回 **200**，测试后立即停止，无残留进程与文件。
- 结论：**可以运行本地 HTTP 服务**（Python / Node 均可）。
- 未验证：对外端口暴露、域名 / 反向代理、服务在虚拟机重启或替换后是否自动恢复。**不得假设服务能长期在线**，需另行验证。

## 5. 网络访问与模型下载

- `curl -I https://huggingface.co`：200（经代理建立连接）
- `curl -I https://pypi.org`：200
- 结论：**可以访问外网**（经代理），可以下载 PyPI 包与 Hugging Face 资源。
- 未验证：大模型文件实际下载速度、断点续传、代理对大文件的限制、Hugging Face 模型仓库的逐个可达性。本轮未下载任何模型。

## 6. 文件持久化与资源限制

- 家目录 `~`（含 `~/workspace`）在虚拟机重启与替换后持久保存；`/tmp` 为临时空间，不保证持久。
- 已知限制：本环境为受管运行时，虚拟机可能被替换，自定义常驻进程依赖自身的启动配置；定时任务由平台调度，不依赖常驻进程。
- 未验证：CPU / 内存配额上限、长时间高负载下的限流行为。

## 7. RAGFlow 运行条件评估

| RAGFlow 需求 | 本环境现状 | 结论 |
|---|---|---|
| Docker + Docker Compose | 均未安装 | **不满足** |
| Java / Maven（OA 后端） | 均未安装 | OA 开发需先安装工具链 |
| 内存 | 总 7.7 GiB，核验时可用仅 1.5 GiB | 偏紧，RAGFlow 官方建议配置高于此 |
| 磁盘 | 可用 149 GB | 满足 |
| CPU | 4 核 | 仅够轻量验证，不宜重负载 |
| 网络 | 可达 Hugging Face / PyPI | 满足下载条件 |

**总体判断：当前环境不具备直接运行 RAGFlow 的基本条件。** 原因是 Docker 缺失（最关键）与内存偏紧。不是“装一下 Docker 就行”——安装 Docker 需要权限与配置变更，且内存仍需实测；本轮按任务要求未做任何安装。

可行的轻量替代方向（待验证，仅作判断，不作承诺）：
- 不用 RAGFlow，改用 Python 轻量检索（SQLite + 本地小 Embedding 模型或 API Embedding），在现有 Python 3.12 + Node 环境下可直接验证；
- 或在有 Docker 的机器上跑 RAGFlow，本环境只做文档准备与实验设计。

## 8. 待验证事项清单

1. Java / Maven 安装方式与权限（本环境能否安装 JDK 17）。
2. Docker 安装权限与守护进程能否启动。
3. 内存占用实测：Spring Boot + 向量检索同机运行时的峰值内存。
4. 服务在虚拟机重启 / 替换后的恢复方式。
5. 大模型文件下载速度与稳定性。
6. 对外服务的可达性（是否只能本地访问）。

---
*本报告所有数值均为 2026-12-04 22:17 CST 一次核验的快照，环境资源占用会随时间变化。*
