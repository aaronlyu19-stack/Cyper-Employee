# repayfront（还款前置校验/提前结清审核） 知识库

> 用于 AI Agent 理解系统的知识文档。

## 功能文档索引

| 功能 | 逻辑文档 | 接口文档 | 入口方法 |
|------|---------|---------|---------|
| 订单制线上还款校验 | [还款校验.md](current/还款校验.md) | [还款校验接口.md](current/还款校验接口.md) | repayCheck |
| 订单制人工&线下还款提交校验 | [还款校验.md](current/还款校验.md) | [还款校验接口.md](current/还款校验接口.md) | repayCheckV2_0_0 |
| 账期制还款校验 | [还款校验.md](current/还款校验.md) | [还款校验接口.md](current/还款校验接口.md) | repayBillCheck |
| 还款结清展示检查 | [还款校验.md](current/还款校验.md) | [还款校验接口.md](current/还款校验接口.md) | settleShowCheck |
| 还款支付工具检查 | [还款校验.md](current/还款校验.md) | [还款校验接口.md](current/还款校验接口.md) | repayToolCheck |
| 还款工具检查V2 | [还款校验.md](current/还款校验.md) | [还款校验接口.md](current/还款校验接口.md) | repayToolCheckV2 |
| 还款置灰 | [还款置灰.md](current/还款置灰.md) | [还款置灰接口.md](current/还款置灰接口.md) | repayGray |
| 按模式还款置灰 | [还款置灰.md](current/还款置灰.md) | [还款置灰接口.md](current/还款置灰接口.md) | repayGrayModeCheck |
| 订单制还款规则配置 | [还款规则配置.md](current/还款规则配置.md) | [还款规则配置接口.md](current/还款规则配置接口.md) | repayRuleConfig |
| 账期制还款规则配置 | [还款规则配置.md](current/还款规则配置.md) | [还款规则配置接口.md](current/还款规则配置接口.md) | repayConfig |
| 提前结清还款审核预提交 | [提前结清审核.md](current/提前结清审核.md) | [提前结清审核接口.md](current/提前结清审核接口.md) | repayAuditPreSubmit |
| 提前结清还款审核提交 | [提前结清审核.md](current/提前结清审核.md) | [提前结清审核接口.md](current/提前结清审核接口.md) | repayAuditSubmit |
| 提前结清还款审核结果查询 | [提前结清审核.md](current/提前结清审核.md) | [提前结清审核接口.md](current/提前结清审核接口.md) | repayAuditResult |
| 提前结清审核白名单信息获取 | [提前结清审核.md](current/提前结清审核.md) | [提前结清审核接口.md](current/提前结清审核接口.md) | whiteListGet |
| 提前结清审核白名单信息变更 | [提前结清审核.md](current/提前结清审核.md) | [提前结清审核接口.md](current/提前结清审核接口.md) | whiteListUpdate |
| 提前结清规则管理 | [提前结清规则管理.md](current/提前结清规则管理.md) | [提前结清规则管理接口.md](current/提前结清规则管理接口.md) | 预审规则和审核策略管理 |
| BPM审批结果消费 | [BPM审批结果消费.md](current/BPM审批结果消费.md) | [BPM审批结果消费接口.md](current/BPM审批结果消费接口.md) | BPM审批结果MQ消费者 |

## 文档结构（8 维度）

> 每个文档有明确的职责边界，避免内容交叉重复。

| 文件 | 维度 | 优先级 | 必须 | 职责（写什么） | 不写什么 |
|------|------|--------|------|--------------|---------|
| `overview.md` | 2.1 系统概览 | P0 | 是 | 系统定位、职责边界、上游系统清单（名称/用途/调用方式）、数据规模快照 | 技术选型详情（→ technical-architecture）；接口清单（→ README 功能索引）；降级策略（→ constraints） |
| `structure.md` | 2.2 系统结构 | P0 | 是 | 模块目录、包层级、依赖关系 | 分层职责定义（→ technical-architecture）；架构模式（→ technical-architecture）；编码规范（→ coding-baseline） |
| `technical-architecture.md` | 2.3 技术架构 | P1 | 是 | 技术选型详情、分层架构（含各层职责定义）、架构模式（伪代码级说明）、数据访问策略 | 分库分表规则（→ constraints）；完整实现代码（→ reference-cases）；编码 Do/Don't（→ coding-baseline） |
| `business-model.md` | 2.4 业务模型 | P1 | 是 | 领域实体关系（不含字段）、状态机、业务流程、领域不变量（与实体状态直接相关的约束） | 表字段定义（→ data-relationships）；系统级业务规则（→ constraints） |
| `data-relationships.md` | 2.5 数据关系 | P1 | 是 | 表清单、完整 ER 图（含字段）、数据字典、分库分表策略、数据生命周期 | 领域关系图（→ business-model）；DDL 变更规则（→ constraints） |
| `constraints.md` | 2.6 约束 | P2 | 否 | 性能/容量约束、系统级业务规则、上游系统约束与降级策略、DDL 变更规则、合规要求、技术债 | 编码规范（→ coding-baseline）；表结构（→ data-relationships） |
| `coding-baseline.md` | 2.7 编码基线 | P2 | 否 | 命名规范、Do/Don't、扩展机制、测试策略 | 完整业务案例（→ reference-cases）；分层职责定义（→ technical-architecture） |
| `reference-cases.md` | 2.8 参考案例 | P2 | 否 | 完整业务场景的调用链示例（含可运行代码） | 规范级 Do/Don't（→ coding-baseline）；架构模式定义（→ technical-architecture） |

## 部门规范引用

> 系统文档遵循"只记录差异"原则——通用规则由部门规范定义，系统文档仅记录与标准的偏差。

- [编码规范](standards/coding.md) — 命名、异常、日志、Lombok、MapStruct
- [数据库规范](standards/database.md) — 表结构、索引、DDL 变更
- [API 规范](standards/api.md) — 接口设计、版本管理
- [标准工程结构](standards/project-structure.md) — 模块划分、包结构
- [反模式](standards/anti-patterns.md) — 常见陷阱与优化
- [系统集成模式](architecture/integration-patterns.md) — Feign / RabbitMQ / Kafka
- [环境配置](architecture/environments.md) — 环境清单、发布流程