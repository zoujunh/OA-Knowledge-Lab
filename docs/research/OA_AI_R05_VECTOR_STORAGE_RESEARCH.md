# AI-R05｜向量存储与 Java 技术栈兼容性专项研究 V1.0

日期：2026-12-04；职责：02；状态：公开资料研究及候选验证设计完成，未实施 PoC、未批准技术选型。

## 1. 依据与边界

复核 decisions.md（D-005、D-007、D-013、D-016）、project-status.md、R03/R04 原件。Java 17、Spring Boot 3.x（状态文件记载 3.2.5）、MyBatis-Plus、MySQL 8.0；本机历史实测 8.1.0；Windows 原生开发和答辩、Docker Compose 交付。未读取当前仓库 pom.xml 或核对当前 SHA。D-013 排除重型 RAG 向量数据库，正式修订前仍有效；新路线是候选。用户确认 R08 后隔离 MVP、P01-P04、R09 审批，PoC 按必要性另行授权。保护 Task 0，不改九张核心表口径，不在正式数据库执行 DDL/DML。

## 2. 方案比较与证据

|方案|主要能力|代价|建议|
|---|---|---|---|
|MySQL + Java 精确检索|BLOB 持久化，授权候选全量余弦 Top-K|读取、计算及内存随 N、D 增长|优先验证|
|MySQL + Lucene 9.x|嵌入式 BM25、中文分析器、可选 ANN|依赖和派生索引维护|BM25 对照候选；ANN 为备选|
|PostgreSQL + pgvector|精确查询、HNSW、IVFFlat|增加第二关系数据库|暂缓|
|MySQL + Qdrant|专用检索、payload 过滤、REST/Java|新增服务及同步|扩展备选|
|MySQL + Milvus|大规模向量索引|部分部署涉及 etcd、MinIO 等|暂缓|

普通 MySQL 8.0 不依赖新版 VECTOR/HeatWave 能力。Lucene 9.x Java 11+，10.x Java 21+；9.12.3 默认 KnnFloatVectorField API 限制 1024 维，适配 BGE-M3、Qwen3-Embedding-0.6B 完整维度，不能直接套用 1536/3072 维。版本、依赖冲突、许可证和漏洞尚未核验；不自动升级 JDK 或 Boot。MySQL ngram 全文搜索支持 CJK，但不能直接标作标准 BM25 实验。Lucene BM25 + 固定中文分析器是候选。仅核对公开文档和仓库说明，未构建依赖或审查固定 SHA 全仓源码。

## 3. 容量与最小设计

Float32 原始容量 N*D*4 字节；D=1024 时 1000/5000/10000/50000/100000 块分别约 3.91/19.53/39.06/195.31/390.63 MiB。不含元数据、对象、索引、模型及并发开销。精确全量计算 + 大小 K 的堆为 O(ND+N log K)；数学近邻正确不等于业务相关性正确。归一化后可用点积，拒绝零向量、NaN、Infinity、长度错误，固定同分次序。不同模型/版本/预处理的向量不可混用。建议 BLOB 固定 Float32 字节序、明确维度和编码版本、长度校验、内容哈希；JSON 作为调试备选。持久化概念：Raw、Wiki、Chunk、Embedding 及来源、授权、版本、状态、配置标识；不冻结表名、数量、DDL 或 API。MySQL 为权威状态；Lucene 为可重建派生索引。先按授权及有效版本查询候选，读取向量后计算；只取 Top-K 正文，生成前复核当前权限与来源版本。先不加缓存，性能不达标再考虑版本化内存快照；禁止每请求重复加载全库无权数据。Wiki 混合来源权限规则留 R06，默认保守拒绝，撤回/失效/权限变更不能继续暴露旧证据。更新过程中未准备好索引时宁可暂不可检索；不承诺分布式即时一致性。LLM 故障不影响主体 OA。

## 4. PoC（候选，待单独授权）

问题：在目标 Windows/JDK17/MySQL8 环境下，完整授权检索路径是否达到小型 OA 所需延迟、资源和正确性？优先复用 P02 原型成果，不建设额外完整项目。若 R08 前必须消除存储不确定性，则做独立单项 PoC；否则并入 MVP。只用合成向量和模拟授权标签，独立临时 schema/账号须单独明确 DDL 授权；不访问 oa_system，不安装未经批准软件，不提交/推送正式仓库。先纯 Java 验证算术，再加入 JDBC 读写路径；可选真实模型向量在 MVP 验证。

矩阵：N=1000/5000/10000，50000 为压力上探；D=1024，K=5；权限可见比例 100%/10%；并发 1/5；固定种子、固定查询集合。每组预热至少 30 次，测量至少 100 次，重复 3 轮，冷启动单列。记录 CPU/RAM/JDK/数据库/连接池/堆上限、数据量、配置、commit、原始 CSV、P50/P95、错误率、峰值堆及进程内存、读库与计算分段耗时。纯随机向量只证明性能与排序，不能证明中文检索效果。对照独立 double 精度全排序，容许数值误差（候选 1e-6）并规定同分 ID 顺序；边界近似同分单独记录。验证 BLOB 往返、重启恢复、空集合、K>N、错误维度/NaN/零向量、版本混用、权限/撤回/更新、错误处理。端到端计时包括数据库读取、过滤、反序列化、排序及结果查询；不含 Embedding/LLM 并单列其耗时。

暂定工程目标（非正式 SLA）：10k 总块、1024 维、5 并发下预热 P95 <=500ms（含数据库与 Java，不含模型）；额外 Java 峰值堆预算 <=256 MiB（须根据用户机器及 JVM 实际调整）；正确性、授权、失效和持久化用例全部通过，零越权；记录实际结果，不用目标代替实测。50k 不作为首版必须通过项。若目标规模未确定或硬件未知，不作最终 PASS。先检查查询/批量读取与重复解码，测量后才考虑内存快照；再不达标则验证 Lucene ANN，若必要才评估 Qdrant。任何 ANN 必须与 exact Top-K 比较 ANN recall，并保持授权候选一致。若简单方案通过且满足真实知识规模，停止扩大存储选型研究。

## 5. MVP 与实验衔接

R06 决定 Wiki 页面生命周期、原文引用和权限边界；R07 统一 BM25、Raw Dense、Raw+Wiki Dense 与纯 LLM 对照，固定语料、生成模型、上下文预算、权限和模型版本；检索质量和存储性能分开。BM25 与向量索引使用同一有效授权语料；派生索引故障时拒绝使用陈旧证据。R08 决定原型最小范围及是否前置 PoC；P01 单独审批，P02 开发，P03 实验与独立审查，P04 用户验收，R09 最终技术审批。不能用合成向量性能声称 Wiki 提升检索准确性；不能用原型结果代替正式集成/回归验收。

## 6. 官方资料索引

- MySQL BLOB: https://dev.mysql.com/doc/refman/8.0/en/blob.html
- MySQL 存储: https://dev.mysql.com/doc/refman/8.0/en/storage-requirements.html
- MySQL ngram: https://dev.mysql.com/doc/refman/8.0/en/fulltext-search-ngram.html
- HeatWave 向量函数: https://dev.mysql.com/doc/heatwave/en/mys-hw-vector-functions.html
- Lucene 9 系统要求: https://lucene.apache.org/core/9_12_0/SYSTEM_REQUIREMENTS.html
- Lucene 10 系统要求: https://lucene.apache.org/core/10_0_0/SYSTEM_REQUIREMENTS.html
- Lucene 向量字段: https://lucene.apache.org/core/9_12_3/core/org/apache/lucene/document/KnnFloatVectorField.html
- Lucene 向量查询: https://lucene.apache.org/core/9_12_2/core/org/apache/lucene/search/KnnFloatVectorQuery.html
- BM25: https://lucene.apache.org/core/9_12_3/core/org/apache/lucene/search/similarities/BM25Similarity.html
- 中文分析器: https://lucene.apache.org/core/9_12_3/analysis/smartcn/org/apache/lucene/analysis/cn/smart/SmartChineseAnalyzer.html
- pgvector: https://github.com/pgvector/pgvector
- Qdrant: https://github.com/qdrant/qdrant ; https://github.com/qdrant/java-client ; https://qdrant.tech/documentation/manage-data/payload/
- Milvus: https://milvus.io/docs/install_standalone-docker-compose.md

## 7. 结论及交接

主候选 MySQL + Java 精确检索；Lucene 9.x BM25 为实验候选，ANN 与 Qdrant 按需升级。未执行 PoC/MVP/构建/数据库操作，未获本机硬件、当前 pom 或真实向量规模，所有阈值是作者提出的待批准目标。无正式 Git 修改、无决策变更。新增本 Markdown 报告供 01 归档；下一步 R06（LLM Wiki 是主研究对象，未被替换）。建议把 PoC 优先合并到 MVP，只有存储选型阻塞后续研究才另行提出前置授权。
