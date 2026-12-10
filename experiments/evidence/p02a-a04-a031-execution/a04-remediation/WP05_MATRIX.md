# WP-05｜L-033 A-04 复验矩阵

[Codex / 开发方复验] [L-033 A-04] [a9f5d35400b58437cf750461536bbf744c4f456d]

PASS 表示本表所列自动化场景实际通过。三端逐项报告给出正例原始 UTF-8 摘要、规范字节 hex 和内容 SHA-256，以及负例唯一类别。拒绝行没有内容字节或内容摘要。 [逐项记录](three-language-results.jsonl)

| WP-05 §8.2 | 证据定位 | 状态 |
|---|---|---|
| JCS-RFC-01～04 | JCS-OBJ、JCS-ESC、JCS-UTF16、JCS-BINARY64、RFC8785-B-* 和 PVAL-14 / 17，覆盖对象、字符串键和数值；Appendix B 有限组及非有限拒绝，另执行固定数值差分 | PASS |
| JCS-P01-01 | FORMAL-L033-MAN-SOURCE、FORMAL-CHAIN-SOURCE、FORMAL-source-*；八数组、冻结 nullable 键、生命周期、命中合法 scope 的引用 | PASS |
| JCS-P01-02 | FORMAL-MAN-TOPIC、FORMAL-TOPIC-NOOP、FORMAL-topic-*；UTF-8 排序、重复映射键和重复版本拒绝、无语义变化维持摘要 | PASS |
| JCS-P01-03 | FORMAL-L033-MAN-BUILD、FORMAL-CHAIN-BUILD、FORMAL-build-*；双输入、关联项集合、投影摘要、撤回时间和 topic 错绑拒绝 | PASS |
| JCS-P01-04 | FORMAL-MAN-INV-A/B、FORMAL-CHAIN-INV-A/B、FORMAL-inventory-*；空与非空 claims、计数、安全整数、offset 范围 | PASS |
| JCS-P01-05 | FORMAL-MAN-SCOPE、FORMAL-CHAIN-SCOPE、FORMAL-scope-*；清单引用、摘要与外部 review event 解耦、carried-forward 的等摘要及证据锚点形状 | PASS |
| JCS-P01-06 | FORMAL-CHAIN-*；Inventory → Scope → SourceMapping → Build，另验 Build 条目剔除自身摘要后的规范投影 | PASS（合成字节） |
| JCS-NEG-01～06 | PVAL-01～17、历史 MAN-*、FORMAL-* 负例和 MIX-*；覆盖重复、UTF-8、Unicode、数值、闭合 schema、排序与重复成员、大写/短长/非 hex 摘要 | PASS |
| ModelRuntimeIdentity v2 | FORMAL-WP05-MODEL-A/B 和 FORMAL-model-*；冻结的两个根摘要、none/l2 形状、身份长度与投影限制 | PASS（字节） |
| 历史 V0.2.4 / R3 | 固定仓库历史 41 条 Golden Vector 与既有 2 条补充正例；MAN-SOURCE 历史 PASS、FORMAL-MAN-SOURCE 按预期 SCHEMA_INVALID | PASS（各自 Profile） |

| WP-05 §8.3 | 实际子场景 | 状态 |
|---|---|---|
| PVAL-01～03 | 嵌套、转义等价、首个值 null 的重复键 | PASS |
| PVAL-04～06 | FDD0 转义及直接编码、FFFF 属性名、补充平面 noncharacter；非法 UTF-8；高位值及低位键孤立 surrogate | PASS |
| PVAL-07～10 | 2^53 拒绝、精确非整数、前导零、数值错误类型及多余字段 | PASS |
| PVAL-11～13 | t 显式 null、t 缺失、n null；修改源缓冲及替换字节/配置；BOM | PASS |
| PVAL-14～17 | 溢出、负下溢零和 0.1；四项预算超限另加长 Unicode 键；安全上界和指数整数；转义和直接编码同一 emoji | PASS |
| 混合失败与样例 Profile | 字节/解码、首字段与坏值、Unicode 与后续深度、坏词法与后续预算、重复键与 binary64、schema 与 binary64。合成非零数值域触发 NUMBER_PROFILE_RANGE | PASS（10 组混合用例，合成域另测） |
| F32-01～19 与 NEGCTRL | WP-05 §5.2 向量存储与模型输入，超出本轮 A-04 内容身份范围 | NOT RUN |
| 模型制品及全部外部权威关系 | 制品、本机模型、真实 review 及证明、Policy/ACL、真实读取闭包与数据库授权 | NOT RUN；依赖路径仍 BLOCKED |

## 压力与并发

固定复验 JVM 为 Java 17.0.12，`-Xms128m -Xmx512m`，每组 3 个工作线程同屏障起跑，比较每个结果的字节数和 SHA-256。在独立线程用 `MemoryMXBean.getHeapMemoryUsage().getUsed()` 约每 1 ms 采样，记录区间最大样本。峰值是采样到的 JVM 已用堆下界，包含同一 JVM 先前和并发工作，不能据此估计进程 RSS 或部署上限。上界加一类别见 PVAL-15；Java 精确边界另有单测。 [压力原始输出](pressure.txt)

| 输入 | 入站 bytes | 规范 bytes | 耗时 ms | 采样堆峰值 bytes | 状态 |
|---|---:|---:|---:|---:|---|
| 高密度单数字数组 | 8,388,608 | 8,388,607 | 542 | 346,056,320 | PASS |
| 350,000 键宽对象 | 3,738,891 | 3,738,891 | 573 | 335,612,432 | PASS |
| 200,000 次复杂次正规数字 | 4,800,003 | 1,400,003 | 599 | 277,156,800 | PASS |
| 1,048,576 标量键 | 1,048,582 | 1,048,582 | 19 | 237,061,408 | PASS |
| 指数规范化输出膨胀 | 2,500,003 | 11,000,003 | 160 | 413,615,168 | PASS |

## 数值制品

固定种子 `0x425e49d237d4ad31`。扫描有限指数层边界的相邻位型、十进制指数转换点的相邻位型及 25,000 次固定种子 xorshift 取样，滤除 NaN/Infinity 并保序去重。独立参考生成 41,058 条，Java 校验 TSV 后逐条执行同样数量。新生成 TSV 与已有归档解压后的 SHA-256 同为 `755e7a7ee3e921e5a31569d4d4836d45e57fa00a478a01d645f220bfbef4da41`。 [固定 TSV](../binary64-reference.tsv.gz) · [本轮生成记录](numeric-run.log) · [Java 执行记录](maven-clean-verify.log) · [参考身份](reference-identity.txt)
