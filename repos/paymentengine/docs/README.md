# 支付引擎 (paymentengine) 知识库

> 用于 AI Agent 理解系统的知识文档。

## 功能文档索引

| 功能 | 逻辑文档 | 接口文档 | 说明 |
|------|---------|---------|------|
| 查询储蓄卡默认卡列表 | [current/卡数据查询.md](current/卡数据查询.md) | [current/卡数据查询接口.md](current/卡数据查询接口.md) | |
| 银行卡绑定申请 | [current/绑卡.md](current/绑卡.md) | [current/绑卡接口.md](current/绑卡接口.md) | |
| 卡交易记录查询 | [current/卡数据查询.md](current/卡数据查询.md) | [current/卡数据查询接口.md](current/卡数据查询接口.md) | |
| 设置储蓄卡默认卡 | [current/绑卡.md](current/绑卡.md) | [current/绑卡接口.md](current/绑卡接口.md) | |
| 银行卡绑定确认 | [current/绑卡.md](current/绑卡.md) | [current/绑卡接口.md](current/绑卡接口.md) | |
| 支持的银行卡列表查询 | [current/银行数据查询.md](current/银行数据查询.md) | [current/银行数据查询接口.md](current/银行数据查询接口.md) | |
| 查询卡列表 | [current/卡数据查询.md](current/卡数据查询.md) | [current/卡数据查询接口.md](current/卡数据查询接口.md) | |
| 银行卡BIN查询 | [current/银行数据查询.md](current/银行数据查询.md) | [current/银行数据查询接口.md](current/银行数据查询接口.md) | |
| 一键绑卡查询支持的银行卡列表 | [current/一键绑卡.md](current/一键绑卡.md) | [current/一键绑卡接口.md](current/一键绑卡接口.md) | |
| 一键绑卡结果查询 | [current/一键绑卡.md](current/一键绑卡.md) | [current/一键绑卡接口.md](current/一键绑卡接口.md) | |
| 绑卡协议生成 | [current/协议管理.md](current/协议管理.md) | [current/协议管理接口.md](current/协议管理接口.md) | |
| 一键绑卡申请提交 | [current/一键绑卡.md](current/一键绑卡.md) | [current/一键绑卡接口.md](current/一键绑卡接口.md) | |
| 银行卡解绑申请 | [current/解绑卡.md](current/解绑卡.md) | [current/解绑卡接口.md](current/解绑卡接口.md) | |
| 协议生成 | [current/协议管理.md](current/协议管理.md) | [current/协议管理接口.md](current/协议管理接口.md) | |
| 银行卡校验绑定 | [current/绑卡.md](current/绑卡.md) | [current/绑卡接口.md](current/绑卡接口.md) | |
| 静默绑卡 | [current/绑卡.md](current/绑卡.md) | [current/绑卡接口.md](current/绑卡接口.md) | |
| 分页获取交易记录 | [current/溢缴款.md](current/溢缴款.md) | [current/溢缴款接口.md](current/溢缴款接口.md) | |
| 溢缴款提现结果查询 | [current/溢缴款.md](current/溢缴款.md) | [current/溢缴款接口.md](current/溢缴款接口.md) | |
| 溢缴款提现 | [current/溢缴款.md](current/溢缴款.md) | [current/溢缴款��口.md](current/溢缴款接口.md) | |
| 渠道结果查询 | [current/渠道结果查询.md](current/渠道结果查询.md) | [current/渠道结果查询接口.md](current/渠道结果查询接口.md) | @Deprecated |
| 信用卡无码绑卡 | [current/绑卡.md](current/绑卡.md) | [current/绑卡接口.md](current/绑卡接口.md) | |

## 文档结构（8 维度）

> 每个文档有明确的职责边界，避免内容交叉重复。

| 文件 | 维度 | 优先级 | 必须 | 职责（写什么） | 不写什么 |
|------|------|--------|------|--------------|---------|
| [overview.md](overview.md) | 2.1 系统概览 | P0 | 是 | 系统定位、职责边界、上游系统清单、数据规模快照 | 技术选型详情；接口清单；降级策略 |
| [structure.md](structure.md) | 2.2 系统结构 | P0 | 是 | 模块目录、包层级、依赖关系 | 分层职责定义；架构模式；编码规范 |
| [technical-architecture.md](technical-architecture.md) | 2.3 技术架构 | P1 | 是 | 技术选型详情、分层架构、架构模式、数据访问策略 | 分库分表规则；完整实现代码；编码 Do/Don't |
| [business-model.md](business-model.md) | 2.4 业务模型 | P1 | 是 | 领域实体关系、状态机、业务流程、领域不变量 | 表字段定义；系统级业务规则 |
| [data-relationships.md](data-relationships.md) | 2.5 数据关系 | P1 | 是 | 表清单、完整 ER 图、数据字典、数据生命周期 | 领域关系图；DDL 变更规则 |
| [constraints.md](constraints.md) | 2.6 约束 | P2 | 否 | 性能约束、业务规则、上游系统约束、变更约束 | 编码规范；表结构 |
| [coding-baseline.md](coding-baseline.md) | 2.7 编码基线 | P2 | 否 | 命名规范、Do/Don't、扩展机制、测试策略 | 完整业务案例；分层职责定义 |
| [reference-cases.md](reference-cases.md) | 2.8 参考案例 | P2 | 否 | 完整业务场景的调用链示例 | 规范级 Do/Don't；架构模式定义 |

## 部门规范引用

> 系统文档遵循"只记录差异"原则——通用规则由部门规范定义，系统文档仅记录与标准的偏差。

- [编码规范](standards/coding.md) — 命名、异常、日志、Lombok、MapStruct
- [数据库规范](standards/database.md) — 表结构、索引、DDL 变更
- [API 规范](standards/api.md) — 接口设计、版本管理
- [标准工程结构](standards/project-structure.md) — 模块划分、包结构
- [反模式](standards/anti-patterns.md) — 常见陷阱与优化
- [系统集成模式](architecture/integration-patterns.md) — Feign / RabbitMQ / Kafka
- [环境配置](architecture/environments.md) — 环境清单、发布流程
