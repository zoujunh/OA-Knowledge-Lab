# P02a｜A-03.1 / A-04 负责人集中批准清单与未决事项矩阵

`[Antigravity Pro / A-03.1 & A-04 批准矩阵] [研究分支 research/p02a-a031-a04-implementation-preparation] [基于 c032405c2256405d02344f6eb6a9d56340816772]`

- **目的**：将 A-03.1 与 A-04 启动真实后端实施前真正需要负责人拍板的决策集中呈现，避免反复零散询问；本清单本身不构成授权。

---

## 1. 负责人集中批准清单（待裁定）

| 序号 | 决策编号 | 裁定事项 | 推荐候选方案 | 备选方案 | 影响范围 |
|---:|---|---|---|---|---|
| 1 | **P02-D07** | A-04 JCS（RFC 8785）Java 生产实现选型 | **保留并转正仓库自研 `StrictJsonPrevalidator` + `JcsCanonicalizer` + `ContentSha256`**（JDK 17 + 既有 `jackson-core`，零新增外部依赖） | 引入 `com.apicatalog:titanium-jcs:3.0.0`（Apache-2.0，仍需前置 `StrictJsonPrevalidator`）；不推荐 `erdtman 1.1` | `A-04` 生产适配器、5 类 Manifest 与 `ModelRuntimeIdentity` 哈希 |
| 2 | **WP05-BUDGET** | `StrictJsonPrevalidator` 生产输入预算 | **批准 WP-05 §7.4 候选预算**：输入 `8 MiB`、深度 `64`、数字词法 `128` 字节、单字符串 `1,048,576` 标量 | 按实际数据集调整后另批 | `A-04` 生产装配、`A-05.1`、`B-01` |
| 3 | **A04-XVAL** | 跨语言对照工具（仅测试/验证期） | **Node.js `24.24.0`（已按 L-031 验收）+ `canonicalize@5.1.0`** 与 **Python 3 `cyberphone/json-canonicalization`**（固定 commit `32a48195b9b20fe67b1795e39e4509f14d860b45`） | 仅保留 Java + Node.js 双语言实测对照（若测试环境暂不引入 Python 包） | `A-04` 跨语言字节级对账验收 |
| 4 | **A031-SCOPE** | A-03.1 实施范围界定 | **仅授权 Codex 实施只读加载器、Hash/JCS 解码核验与 `ReadAuthorization` 评估器**，使用隔离只读测试夹具验证，不启用正式业务角色映射 | 暂缓 A-03.1 直至 `WP04-D01A`～`D08` 全部裁定 | `A-03.1` 启动与组件验收 |

---

## 2. 仍需负责人后续裁定（不阻塞 A-03.1 只读基础，但阻塞 A-03.2 / 业务写 API）

以下事项源自 WP-04 V0.2-R1 与 WP-07，**严禁 Codex 在 A-03.1 中擅自假设或硬编码**：

1. **`WP04-D01A`**：`tech` / `tech+admin-dept` / `admin-dept` 内容维护与跨部门 Wiki 构建死锁解决方案（在裁定前保持 `PENDING_OWNER_DECISION`）。
2. **`WP04-D01B` / `D03` / `D04`**：`manager` / `hr` 审核发布候选的部门边界（是否允许跨部门审核发布，以及 `hr` 仅指角色还是同时限部门）。
3. **`WP04-D02`**：`admin` 对 `API-01`、`API-03`、`API-14` 管理视图元数据读取与管理边界。
4. **`WP04-D05`**：`evaluator` / 研究操作员对 `API-11`～`13`、`API-17` 的受控 Principal 映射。
5. **`WP04-D07A` / `D07B`**：`API-14` 元数据投影扩展字段及后续策略裁定。
6. **`WP04-D08`**：同一主体同时具备 `admin` 与 `employee`/`manager`/`hr` 时的互斥或并存规则。
7. **正式 Lab 认证机制**：`serverPrincipalId` 的正式服务端认证来源（在批准前仅允许受控服务端测试夹具注入）。

---

## 3. 建议 Codex 下一阶段实施边界（待上述第 1 节获批后启动）

- **分支策略**：基于已验收基线（或经负责人指定的合规基线）新建独立 `A-03.1` / `A-04` 实施分支，**严禁修改 `PR #13`（`56b96f8a30047e673ac88cdf757e5a2090597067`）、`PR #14`（`b737186a156695448ea5a66372fcac67a62aea1d`）或 `main`**。
- **交付要求**：
  - `A-04`：完整 `mvn clean verify`、`41+` 项 Golden Vector 与数值极值单测、跨语言字节级对账原始日志；
  - `A-03.1`：12 张物理表只读 `JdbcReadOnlyAuthorityRepository`、`PolicyAclSnapshotDecoder`、MySQL84Lab 只读账号实库正负集成测试、`0` 业务写权限证明。
