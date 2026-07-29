# 渠道核心 / ChannelCore 知识库

> 用于 AI Agent 理解系统的知识文档。

## 功能文档索引

| 功能 | 逻辑文档 | 接口文档 | 说明 |
|------|---------|---------|------|
| 检查是否需要绑卡 | [绑卡.md](current/绑卡.md) | [绑卡接口.md](current/绑卡接口.md) | 检查并自动发起绑卡 |
| 支持的银行卡列表查询 | [绑卡.md](current/绑卡.md) | [绑卡接口.md](current/绑卡接口.md) | 查询支持的银行列表 |
| 绑卡申请 | [绑卡.md](current/绑卡.md) | [绑卡接口.md](current/绑卡接口.md) | 发起绑卡申请 |
| 绑卡确认接口 | [绑卡.md](current/绑卡.md) | [绑卡接口.md](current/绑卡接口.md) | 确认绑卡(验码) |
| 查询绑定的银行卡列表 | [绑卡.md](current/绑卡.md) | [绑卡接口.md](current/绑卡接口.md) | 查询已绑定的卡 |
| 渠道设置默认卡接口 | [绑卡.md](current/绑卡.md) | [绑卡接口.md](current/绑卡接口.md) | 设置默认还款卡 |
| 同步渠道方已绑卡协议号 | [绑卡.md](current/绑卡.md) | [绑卡接口.md](current/绑卡接口.md) | 同步已绑卡协议号 |
| 解绑卡逻辑 | [绑卡.md](current/绑卡.md) | [绑卡接口.md](current/绑卡接口.md) | 解绑银行卡 |
| 还款计划查询 | [还款.md](current/还款.md) | [还款接口.md](current/还款接口.md) | 查询用户还款计划和分期详情 |
| 还款试算 | [还款.md](current/还款.md) | [还款接口.md](current/还款接口.md) | 计算还款金额 |
| 还款提交 | [还款.md](current/还款.md) | [还款接口.md](current/还款接口.md) | 提交还款申请 |
| 还款结果查询 | [还款.md](current/还款.md) | [还款接口.md](current/还款接口.md) | 查询还款结果 |
| 多期订单还款提交 | [还款.md](current/还款.md) | [还款接口.md](current/还款接口.md) | 多订单合并还款 |
| 准入撞库 | [撞库.md](current/撞库.md) | [撞库接口.md](current/撞库接口.md) | 渠道准入撞库判断 |
| 协议列表查询 | [协议.md](current/协议.md) | [协议接口.md](current/协议接口.md) | 查询指定场景的协议列表 |
| 获取协议页面地址 | [协议.md](current/协议.md) | [协议接口.md](current/协议接口.md) | 获取协议页面URL |
| 结清证明申请 | [结清证明.md](current/结清证明.md) | [结清证明接口.md](current/结清证明接口.md) | 发起结清证明申请 |
| 结清证明查询 | [结清证明.md](current/结清证明.md) | [结清证明接口.md](current/结清证明接口.md) | 查询结清证明状态 |
| 借款前置校验 | [借款.md](current/借款.md) | [借款接口.md](current/借款接口.md) | 校验用户是否满足借款条件 |
| 借款试算 | [借款.md](current/借款.md) | [借款接口.md](current/借款接口.md) | 计算借款费率和还款计划 |
| 借款提交 | [借款.md](current/借款.md) | [借款接口.md](current/借款接口.md) | 提交借款申请 |
| 借款结果查询 | [借款.md](current/借款.md) | [借款接口.md](current/借款接口.md) | 查询借款处理结果 |
| 授信申请 | [授信.md](current/授信.md) | [授信接口.md](current/授信接口.md) | 提交授信申请 |
| 授信结果查询 | [授信.md](current/授信.md) | [授信接口.md](current/授信接口.md) | 查询授信申请结果 |
| 授信额度查询 | [授信.md](current/授信.md) | [授信接口.md](current/授信接口.md) | 查询授信额度信息 |

## 文档结构（8 维度）

> 每个文档有明确的职责边界，避免内容交叉重复。

| 文件 | 维度 | 优先级 | 必须 | 职责（写什么） | 不写什么 |
|------|------|--------|------|--------------|---------|
| `overview.md` | 2.1 系统概览 | P0 | 是 | 系统定位、职责边界、上游系统清单（名称/用途/调用方式）、数据规模快照 | 技术选型详情（→ technical-architecture）；接口清单（→ README 功能索引）；降级策略（→ constraints） |
| `structure.md` | 2.2 系统结构 | P0 | 是 | 模块目录、包层级、依赖关系 | 分层职责定义（→ technical-architecture）；架构模式（→ technical-architecture）；编码规范（→ coding-baseline） |
| `technical-architecture.md` | 2.3 技术架构 | P1 | 是 | 技术选型详情、分层架构（含各层职责定义）、架构模式（伪代码级说明）、数据访问策略 | 分库分表规则（→ constraints）；完整实现代码（→ reference-cases）；编码 Do/Don't（→ coding-baseline） |
| `business-model.md` | 2.4 业务模型 | P1 | 是 | 领域实体关系（不含字段）、状态机、业务流程、领域不变量（与实体状态直接相关的约束） | 表字段定义（→ data-relationships）；系统级业务规则（→ constraints） |
| `data-relationships.md` | 2.5 数据关系 | P1 | 是 | 表清单、完整 ER 图（含字段）、数据字典、分库分表策略、数据生命周期 | 领域关系图（→ business-model）；DDL 变更规则（�� constraints） |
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