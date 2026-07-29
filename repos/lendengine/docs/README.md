# 借款引擎 / lendengine 知识库

> 用于 AI Agent 理解系统的知识文档。

## 功能文档索引

| 功能 | 逻辑文档 | 接口文档 | 说明 |
|------|---------|---------|------|
| 借款撮合 | [借款撮合](current/借款撮合.md) | [借款撮合接口](current/借款撮合接口.md) | POST /lendV3/lendMatchV2，根据用户画像匹配可借方案 |
| 借款路由 | [借款路由](current/借款路由.md) | [借款路由接口](current/借款路由接口.md) | GET /lendV3/lendRoute，重资产资方路由匹配 |
| 借款试算 | [借款试算](current/借款试算.md) | [借款试算接口](current/借款试算接口.md) | POST /lend/lend_scheme，费用试算和还款计划 |
| 借款安全策略 | [借款安全策略](current/借款安全策略.md) | [借款安全策略接口](current/借款安全策略接口.md) | 反欺诈策略检查 |
| 借款提交校验 | [借款提交校验](current/借款提交校验.md) | [借款提交校验接口](current/借款提交校验接口.md) | 提交前参数校验（金额/期数/卡信息） |
| 借款确认 | [借款确认](current/借款确认.md) | [借款确认接口](current/借款确认接口.md) | POST /lend/lend_confirm，BizFlow 流程驱动借款提交 |
| 权益通知 | [权益通知](current/权益通知.md) | [权益通知接口](current/权益通知接口.md) | MQ 消息触发，权益订单创建 |
| 借款申请结果查询 | [借款申请结果查询](current/借款申请结果查询.md) | [借款申请结果查询接口](current/借款申请结果查询接口.md) | 查询借款申请处理结果 |
| 借款可用优惠券列表 | [借款可用优惠券列表](current/借款可用优惠券列表.md) | [借款可用优惠券列表接口](current/借款可用优惠券列表接口.md) | 查询用户可用优惠券 |
| 借款营销优惠券总抵扣金额 | [借款营销优惠券总抵扣金额](current/借款营销优惠券总抵扣金额.md) | [借款营销优惠券总抵扣金额接口](current/借款营销优惠券总抵扣金额接口.md) | 计算优惠券抵扣总额 |
| 借款订单查询 | [借款订单查询](current/借款订单查询.md) | [借款订单查询接口](current/借款订单查询接口.md) | 8 个查询接口 + 1 个 Job |
| 借款辅助功能 | [借款辅助功能](current/借款辅助功能.md) | [借款辅助功能接口](current/借款辅助功能接口.md) | IP 代理、借款用途、小贷余额等 |
| 预借款 | [预借款](current/预借款.md) | [预借款接口](current/预借款接口.md) | 预借款申请和确认 |
| 借款结果集合查询 | [借款结果集合查询](current/借款结果集合查询.md) | [借款结果集合查询接口](current/借款结果集合查询接口.md) | 批量查询借款结果 |
| 借款失败原因查询 | [借款失败原因查询](current/借款失败原因查询.md) | [借款失败原因查询接口](current/借款失败原因查询接口.md) | 查询借款失败详细原因 |
| 获取用户卡信息 | [获取用户卡信息](current/获取用户卡信息.md) | [获取用户卡信息接口](current/获取用户卡信息接口.md) | 查询用户银行卡列表 |
| 借款管理 | [借款管理](current/借款管理.md) | [借款管理接口](current/借款管理接口.md) | 摩卡管理后台功能 |
| 公共组件 | [公共组件](current/公共组件.md) | [公共组件接口](current/公共组件接口.md) | Job 分发、BizFlow 修复 |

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

- [编码规范](../../standards/coding.md) — 命名、异常、日志、Lombok、MapStruct
- [数据库规范](../../standards/database.md) — 表结构、索引、DDL 变更
- [API 规范](../../standards/api.md) — 接口设计、版本管理
- [标准工程结构](../../standards/project-structure.md) — 模块划分、包结构
- [反模式](../../standards/anti-patterns.md) — 常见陷阱与优化
- [系统集成模式](../../architecture/integration-patterns.md) — Feign / RabbitMQ / Kafka
- [环境配置](../../architecture/environments.md) — 环境清单、发布流程
