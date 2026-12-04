# P01-01｜目标开发环境与资源只读核验

[ChatGPT/02] [P01-01] [6e50bbcc2002dd9b3abd046b39093d3cbe6af429]
状态：任务已准备，待负责人向 Antigravity 触发；不等于安装或开发授权。

## 目标、输入和分支
执行者 Antigravity Pro。仅针对 Windows 上独立 OA-Knowledge-Lab 工作区。先读 AGENTS、协作协议、PROJECT_STATUS、DECISIONS、P00_TO_P01_HANDOVER、R08；读取任务发布固定 SHA，以实际发布回执为准。最终归档 main 基线 6e50bbcc2002dd9b3abd046b39093d3cbe6af429。从任务发布固定提交创建 `verify/p01-env`；若已存在或基线异常，报告并停止相关写入。允许提交本任务报告及脱敏证据，其他路径不改。负责人发送任务触发词时明确授权该分支非破坏性提交及推送；不得合并 main。

## 核验范围（只读）
1. Windows 版本/架构、CPU 型号/物理核心/逻辑线程、RAM 总量及实际可用量、实验目录所在盘剩余空间、GPU 型号与可用显存（能读则记；区分独显与共享内存）。可用 Get-CimInstance、Get-Volume、Get-PSDrive、nvidia-smi（已安装才使用）。
2. 已安装 JDK（java/javac -version、JAVA_HOME 是否正确但脱敏路径）、Maven（mvn -version，不运行构建）、Node/npm、Python、Git、MySQL 客户端及服务版本（仅 mysql --version/服务状态，不连接数据库、不执行 SQL）、Ollama（ollama --version、已运行服务可用 ollama list 查看本地模型，不拉取模型）、Docker/WSL（只核验已安装版本，非前置）。
3. 端口占用只读核验（如 Get-NetTCPConnection），为 Lab 独立回环端口提出候选，不启动服务、不改防火墙、不动正式 OA。Lab 专用工作区、独立实验库/账号/配置均仅规划，不创建数据库或账号。
4. Ollama 已有模型名称、尺寸、可见量化/维度信息（可获取才记录），是否存在 BGE-M3、Qwen3-Embedding-0.6B、BGE-small-zh-v1.5 的可用实际模型；标签与真实模型版本不得混淆。LLM API 仅记录可用性待确认，不读取或打印密钥，不发任何模型请求，不消耗额度。不能凭安装状态宣布推理成功。
5. 候选依赖与兼容性：Java17/Boot3.x、Vue3/TS、MySQL 独立实验库、Lucene9.x、Ollama HTTP；对硬件、磁盘、内存估算提出可行性和轻量退路。估算与实测分开；未执行 Embedding、tokenizer 或负载测试必须明确。
6. 列出缺失软件/模型、预计占用、安装/下载/付费调用/DDL 等后续分别需要的授权；不代为安装。给出最小可行候选方案与阻塞，不要求全套 Docker/RAGFlow。

## 禁止事项
不安装软件、下载模型、修改系统设置、启动/停止服务、读取正式 OA 配置或源码、数据库连接/SQL/DDL/DML、访问真实企业数据、发起模型推理或付费请求、提交凭据或个人信息。不创建业务代码、不得操作正式 OA 仓库。只在 Lab 指定分支提交报告和证据。

## 交付和退出条件
- `docs/deliveries/P01_01_ENV_CHECK_DELIVERY.md`：表格列项目、命令、实际输出摘要、判定（已核验/缺失/未验证）、影响、后续建议。
- `experiments/evidence/p01-env/`：必要原始命令输出/退出码，脱敏用户名、设备唯一标识、地址及凭据；保留失败。没有执行的检查不填通过。
- 核对目标分支远端 SHA，回执仅给分支、完整 SHA、报告链接、关键阻塞。交付后停止，等待 ChatGPT 核验。不得自行启动安装或 P02。
