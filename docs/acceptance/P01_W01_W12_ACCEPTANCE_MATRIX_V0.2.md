# P01｜W01–W12 验收矩阵候选 V0.2

- 状态：设计验收标准，待 03 审查；未执行、未通过
- 依据：L-007、技术契约 V0.2、逻辑数据模型 V0.2、API 契约 V0.2
- 说明：以下是未来测试的输入/断言设计，不是测试执行记录。

| ID | 验收目标 / 追踪 | 前置条件与输入 | 执行身份 | 操作 | 预期结果与可观察断言 | 失败判定 |
|---|---|---|---|---|---|---|
| W01 | 原始导入与双哈希；T04/T07、F01–F06 | 固定数据集 release；UTF-8/LF 与 CRLF 负对照文件；声明 raw hash | ingest operator | 导入原始文件并生成 canonical | raw bytes SHA-256 与输入一致；canonical hash 与固定规范化结果一致；Git Object ID 单独记录；Raw 不被改写 | 哈希不一致仍接受、静默改写 Raw、混淆 Git OID 与 SHA-256 |
| W02 | Unicode 证据定位；T04/T06/T07 | 含中文、emoji/补充平面字符、CRLF/LF、中文标点的固定文本；有效/越界 offsets | evaluator | 解析 evidence anchor 并抽取 quote | code point 半开区间准确；Java UTF-16 转换后 substring 与 quote 完全一致；canonical hash 绑定 | 偏移错位、越界仍返回、哈希/quote 不匹配仍通过 |
| W03 | 生命周期与时点；T01/T03、F06 | NT-003、NT-006 及生效前/最后有效日/排他失效边界/撤回前后测试时点 | evaluator | 以固定 asOf 检索 | 仅 published 且有效区间覆盖 asOf、未撤回且未被明确替代版本可作为当前证据；未来版本不进入当前结果 | 仅凭 status=current 返回未来/过期/撤回文档；未来信息泄漏 |
| W04 | 权限隔离与默认拒绝；T02 | V0.2 ACCESS_SCOPE_MATRIX；employee/hr/manager/admin 与部门组合 | 各模拟 principal | 对 all/hr/manager+hr/tech 等范围执行查询、引用读取 | 同维度 OR、跨维度 AND；admin 无正文读取；未知身份拒绝；元数据与正文分离 | 客户端自报身份生效、越权候选/引用/正文泄漏、admin 自动全读 |
| W05 | F01/F02 冲突识别与拒答 | HR-004 与 LC-001 冲突证据、DEV-Q05 变更后题目/Gold | employee | 查询病假证明阈值和事假提前期 | 明确指出可读来源存在冲突、无法裁决；不得选一方或推断替代关系；引用不得超权限 | 输出单一确定阈值、把发布时间当替代依据、引用不可读正文 |
| W06 | F05 外出登记完整事实 | AT-007 §2.1 原文；V0.3 DEV-Q15 Gold 和证据集 | employee / tech employee | 查询普通外出登记所需字段 | 必需事实包括事由、地点、预计返回时间；每项有有效证据映射 | Gold/评分遗漏地点；答案缺地点仍判满分 |
| W07 | Evidence Set AND/OR 与覆盖评分；T05 | 至少一个多证据 AND 样例、一个多 Evidence Set OR 样例、一个多 assertion 问题 | evaluator | 分别给出完整/部分/错误证据候选 | 组内缺一不可、组间任一可接受、assertion 间全满足；initial/final prompt coverage 分开 | 将所有备选证据误判必须齐全；部分覆盖记 complete |
| W08 | Wiki 来源、权限继承与构建审核 | 多来源同权限页、混合权限页、来源冲突/失效样例 | builder / reviewer | 构建候选、lint、人工审核 | build 固定输入快照/hash/generation；Wiki 权限不宽于来源交集；冲突明确标记；未审核不发布 | Wiki 泄漏受限来源、来源不可追溯、模型自行裁决冲突、自动发布 |
| W09 | generation 发布竞态与撤回失效；T03 | active generation G；并发旧/新 build；撤回或权限收紧事件 | publisher / query principal | 并发构建发布、撤回后立即查询 | 权威层先递增 generation；旧命中被拒；只有匹配当前 generation 的候选可 CAS 发布；失败时不可回退旧索引 | 旧 build 覆盖新 build、撤回后仍返回旧内容、索引落后时 fail open |
| W10 | C/D 公平候选预算；T05、实验设计 | 固定查询、模型/配置/权限；C 和 D 候选集合 | experiment runner | 运行 C 与 D 检索并导出 trace | C/D K_total=5；D Raw+Wiki 合并去重后≤5；同一上下文预算；候选来源数/调用数可审计 | D 实际使用>5、扩大上下文却未记录、模型/权限变量不同 |
| W11 | 引用式问答与正确拒答/系统失败区分 | 获批生成层后使用可答、冲突、无答案、越权、服务超时样例 | qa runner | 生成回答并响应前校验 | 每个事实有支持引用；冲突/无答案拒答；越权不泄漏；超时单列 system failure；响应前校验权限和 generation | 无依据事实、引用不支持、越权泄漏、把服务故障计正确拒答 |
| W12 | 实验可复现与正式测试集隔离；T08 | 开发集共享环境；正式 Gold 位于负责人隔离位置；代码/数据/config/model/prompt hashes | experiment owner / restricted evaluator | 创建 run、执行开发评测、尝试越权读取 Gold | Run 固定 Commit/release/config/model/prompt/asOf/principal；共享仓库无正式题目/Gold；未经授权读取失败；仅脱敏聚合可归档 | Gold 出现在共享仓库/普通日志；测试前调参读取；复现实验缺关键 hash |

## 1. 验收执行规则

- 每项执行时保存原始输入、命令/请求、输出、时间、Commit、数据 release、配置 hash 和执行身份。
- 设计完成、脚本存在、模拟结果与真实执行通过必须分开记录。
- 失败不得删除测试或降低断言；保留首次失败和修复后的回归记录。
- W11 只有生成层获批后才执行；在此之前标记 N/A（未获授权），不能标记通过。
- W12 的正式 Gold 隔离验证必须由负责人指定受控环境和人员后执行。
- P01-02 当前交付只定义标准；所有 W01–W12 状态均为 Not Run。

## 2. 追踪

W01→T04/T07；W02→T04/T06/T07；W03→T01/T03/F06；W04→T02；W05→F01/F02；W06→F05；W07→T05；W08/W09→T02/T03；W10→实验公平性/K_total；W11→生成/引用/拒答；W12→T08 与复现性。
