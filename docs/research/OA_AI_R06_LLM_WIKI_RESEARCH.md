# AI-R06｜LLM Wiki 与企业知识库设计专项研究 V1.0

日期：2026-12-04。性质：候选技术研究，未冻结、未授权开发。前置 R01–R05；后续 R07、R08、P01–P04、R09。

## 1. 目标与边界
保留 OA 主体、Task 0 与 Java 17 / Spring Boot / MySQL 基线。研究 LLM Wiki 持续知识组织与向量检索结合，不把 Markdown 文件转换或单次摘要称为 Wiki。D-013 当前仅批准摘要、事由润色及轻量 LLM；新增知识库需正式修订，D-016 仍有效。本轮无 Git 写操作、DDL/DML、开发或实验执行。

## 2. 原始设计证据
Karpathy, LLM Wiki, 2026-04-04, https://gist.github.com/karpathy/442a6bf555914893e9891c11519de94f 。已阅读原始说明。Raw 保留事实来源，Wiki 为持续综合的关联知识，Schema 为维护规范；Ingest/Query/Lint 为基本操作。目录、日志、向量索引均可按需实现；原始构想不强制 embedding，也不是同行评审论文。OA 候选扩展是向量检索、原文版本校验、访问控制、人工发布确认，不应归为原作者的强制规范。

## 3. RAGFlow 固定发布标签源码抽查
仓库 https://github.com/infiniflow/ragflow ，ref v1.0.0，递归目录树 SHA db1cd5929a7885a3074547791f5ecc4d2f891739（不是 commit SHA），目录树未截断。以下文件通过 GitHub 读取，除 YAML 短文件外主要为前 145 行，非全仓审计。

| 路径（相对于仓库） | blob SHA | 可确认机制 |
|---|---|---|
| internal/ingestion/knowledge_compile/templates/wiki/general.yaml | 68a3df4adea9a2439b7edf47c9d593261c722691 | 页面正文结构、标题、wikilinks、See also；不证明自动维护反向链接 |
| internal/ingestion/knowledge_compile/wiki_contribution.go | 2f29a53e491515b74208a7333d88521679ff29a2 | 文档贡献页面的 key/slug/type/signature，按 tenant/dataset/document 保存与读取 |
| internal/ingestion/component/knowledge_compiler/wiki/wiki_incremental_state.go | 79ddc55dd168d1b9a24f551ed0dc628cf430d95d | 受影响术语、页面签名变化与移除页面判断 |
| internal/ingestion/knowledge_compile/wiki_dirty.go | b186e4d6f3915f059a3d88c1b072a2864f2e4080 | 持久化 dirty 任务、revision、合并受影响 chunk、20 秒防抖、事务锁 |
| internal/agent/tool/wiki_query.go | 7828250cb073bc762651bc935e2a4b5558cda33c | 检查 canvas 绑定 dataset 权限、查询 Wiki，空结果/部分错误返回空供上层回退；不证明端到端权限无漏洞 |
| test/integration/wiki/test_wiki_incremental.py | c8165b4a16855e5fef60e28ebb823e3ae01e22e1 | 增量构建和删除测试脚本意图、环境前提及部分 API 调用；未执行 |

源码链接前缀：https://github.com/infiniflow/ragflow/blob/v1.0.0/ 。官方变更记录 https://ragflow.io/changelog 。部分文档页面直接访问失败，搜索摘要仅作辅助，不冒充全文核验。RAGFlow 论文预印本 https://arxiv.org/abs/2610.41172 （2026-10-30），仅核对摘要，未核验同行评审状态。知识编译不保证准确率提升。

## 4. 延续 R02 研究
RAGFlow：贡献关系、增量、知识编译；FastGPT：https://github.com/labring/FastGPT 检索测试与评测交互；MaxKB：https://github.com/1Panel-dev/MaxKB/blob/v2/README_CN.md 企业知识管理、集成；QMD：https://github.com/tobi/qmd Markdown 检索；LangChain4j：https://github.com/langchain4j/langchain4j Java 组件；Lucene：https://lucene.apache.org/ BM25。后五者主要沿用此前公开资料研究，本轮未重新进行源码级核验。完整平台集成仍为候选，不强制部署全部平台。许可证和实际 API 能力在采用前检查。

## 5. 最小知识架构
Raw：模拟企业制度、公告、办公指南，原始版本不可由 LLM 改写；业务个人数据不纳入。Wiki：固定主题集合，LLM 跨来源综合主题页、关联链接与证据引用。Schema：固定版本的维护规则、JSON 输出契约、生成限制和检查规则，不等于数据库 schema。逻辑 Markdown 可由 MySQL 持久化，导出文件非必须。索引和日志可由数据库记录实现。

Ingest：人工导入授权资料→解析→结构分块→识别受影响主题→从该主题全部有效同权限原文重新综合候选页→检查来源、结构、权限→人工审核→原子发布页面版本与可检索索引。LLM 调用不占长事务；候选生成基于来源版本快照，发布前重新检查，来源变更则拒绝旧结果。失败不影响 OA 主体。

更新：维护文档版本到页面版本的多对多贡献关系，变更/撤回立即使受影响页不可检索；重建整个主题页而非段落差量。无有效来源时归档页面。相同内容/版本/权限及配置可去重；失败保留日志并允许人工重试。先单实例串行处理，不复制 RAGFlow 分布式调度机制。

## 6. 安全和权威性
原文有效性由业务元数据及授权人决定，不由 LLM 推断；明确替代关系和生效日期，冲突未解决则列明冲突或拒答。Wiki 不修改 OA 业务规则。MVP 可采用全员/部门两类模拟权限，按相同访问范围分别构建页面，避免将混合权限原文提交给无权限上下文；若需混合页面，访问者须有全部贡献来源的读取权限（交集），禁止权限并集。检索前过滤有效版本和权限，生成前及响应前重新校验，来源变化丢弃结果；引用和链接打开同样校验。撤回对未来检索生效，不能收回此前已获知信息或已外发数据。日志不存敏感正文、密钥；仅模拟资料使用云模型。源文件为不可信数据，不能执行其中指令，LLM 不具备业务写权限。生成式模型输出结构校验不等于事实正确，需人工审核。

## 7. Query 与 Lint
Query：权限确定→Wiki 语义检索→根据引用获取有效原文→必要时补充 Raw 检索→去重并控制 token 预算→LLM 生成带原文引用回答→校验引用和权限→返回或拒答。Wiki 不可用则 Raw-only 回退，明确提示；实验记录回退，不悄悄混组。MVP 不做自动将对话写回 Wiki。比较 Raw-only 与 Wiki-assisted，控制模型、检索配置、总上下文预算、语料和问题。不同知识单元的评估统一映射到原文证据位置。
Lint：确定性检查失效来源、缺引用、权限不一致、断链和旧版本；LLM 可选辅助发现潜在语义矛盾，人工确认。先手动巡检，不做复杂定时任务。页面链接使用稳定 ID，展示标题可变化。

## 8. 概念模型（非 DDL）
RawDocument/RawVersion，WikiPage/WikiVersion，SourceReference（原文版本+证据位置），WikiLink，ChunkEmbedding，BuildRecord。可合并物理表，具体数量留 R08，不能改变九张核心表统计口径。记录 model/config/schema 版本、内容哈希、来源和权限快照、人工审核记录。状态名称和 API 未冻结。

## 9. MVP 验证清单与退出条件
必测：两个来源合成主题页；新增关联原文后重建受影响主题；无关主题不变；修订撤回后旧知识不进入 prompt；构建失败与重试；并发来源变化导致过期候选被拒；跨部门检索和直接引用无泄露；原文证据能打开；冲突/无答案拒答；注入文本不改变指令或业务；固定配置复跑实验并导出。
安全、版本、引用、更新和失败回退必须通过才可建议进入正式方案；问答收益按 R07 预先登记指标评估，不以必须胜过 RAG 为前提。记录构建时间、LLM 调用量、人工审核成本、查询耗时和质量。若 Wiki 不能提供足够价值或成本过高，简化固定主题、缩小范围或采用 Raw RAG；改变重点路线需负责人确认。
成熟平台参考验证为新增未批准建议：优先 RAGFlow，先查硬件、许可证、API 与 Wiki 功能，再决定是否部署；如资源不足可仅源码参考，不阻塞自主 MVP。无需开发两套完整系统。原型独立于 OA 仓库和数据库，使用模拟资料，部署、开发和 DDL 分别按授权执行。

## 10. 状态及交接
R06 资料研究、固定标签局部源码抽查、候选设计完成。未部署、未调用模型、未执行测试、未核验实际 OA 仓库与模型环境、未完整读取 RAGFlow 模块或许可证全文。候选设计与简化边界均为建议。下一步 R07：数据集、对照/消融、公平预算、开发/测试集隔离、人工标注与复现标准；R08 收敛候选技术及 MVP 验收；P01 单独申请开发批准。建议 01 记录研究路线，04 保存论文原始资料及实验计划，03 在 P03 独立核验。
