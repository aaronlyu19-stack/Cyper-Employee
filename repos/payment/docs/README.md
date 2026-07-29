# 支付平台（payment）知识库

> 用于 AI Agent 理解系统的知识文档。

## 功能文档索引

| 功能名称 | 逻辑文档 | 接口文档 | 说明 |
|---------|---------|---------|------|
| 代付申请-推荐使用 | [current/代付.md](current/代付.md) | [current/代付接口.md](current/代付接口.md) | |
| 代付申请-待下线 | [current/代付.md](current/代付.md) | [current/代付接口.md](current/代付接口.md) | |
| 可用支付渠道 | [current/代扣.md](current/代扣.md) | [current/代扣接口.md](current/代扣接口.md) | |
| 用户支付-待下线 | [current/代扣.md](current/代扣.md) | [current/代扣接口.md](current/代扣接口.md) | |
| 用户支付-待下线 | [current/代扣.md](current/代扣.md) | [current/代扣接口.md](current/代扣接口.md) | |
| 获取代收工具信息 | [current/代扣.md](current/代扣.md) | [current/代扣接口.md](current/代扣接口.md) | |
| 用户支付-推荐使用 | [current/代扣.md](current/代扣.md) | [current/代扣接口.md](current/代扣接口.md) | |
| 交易结果查询-待下线 | [current/交易结果查询.md](current/交易结果查询.md) | [current/交易结果查询接口.md](current/交易结果查询接口.md) | |
| 交易结果查询-推荐使用 | [current/交易结果查询.md](current/交易结果查询.md) | [current/交易结果查询接口.md](current/交易结果查询接口.md) | |
| 查询用户签约记录 | [current/签约管理.md](current/签约管理.md) | [current/签约管理接口.md](current/签约管理接口.md) | |
| 查询协议签约信息 | [current/签约管理.md](current/签约管理.md) | [current/签约管理接口.md](current/签约管理接口.md) | |
| 绑卡-预绑卡 | [current/签约管理.md](current/签约管理.md) | [current/签约管理接口.md](current/签约管理接口.md) | |
| 查询银行卡已签约渠道 | [current/签约管理.md](current/签约管理.md) | [current/签约管理接口.md](current/签约管理接口.md) | |
| 绑卡-确认绑卡 | [current/签约管理.md](current/签约管理.md) | [current/签约管理接口.md](current/签约管理接口.md) | |
| 查询绑卡支持的银行列表 | [current/签约管理.md](current/签约管理.md) | [current/签约管理接口.md](current/签约管理接口.md) | |
| APP协议签约 | [current/签约管理.md](current/签约管理.md) | [current/签约管理接口.md](current/签约管理接口.md) | |
| 验卡 | [current/签约管理.md](current/签约管理.md) | [current/签约管理接口.md](current/签约管理接口.md) | |
| 批量保存资方共享协议签约记录 | [current/签约管理.md](current/签约管理.md) | [current/签约管理接口.md](current/签约管理接口.md) | |
| 商户号配置列表查询 | [current/商户号配置.md](current/商户号配置.md) | [current/商户号配置接口.md](current/商户号配置接口.md) | |
| 获取商户号配置详情 | [current/商户号配置.md](current/商户号配置.md) | [current/商户号配置接口.md](current/商户号配置接口.md) | |
| 代扣原路退款-推荐使用 | [current/退款.md](current/退款.md) | [current/退款接口.md](current/退款接口.md) | |
| APP支付退款-待下线 | [current/退款.md](current/退款.md) | [current/退款接口.md](current/退款接口.md) | |
| 账户交易明细查询 | [current/账户管理.md](current/账户管理.md) | [current/账户管理接口.md](current/账户管理接口.md) | |
| 账户余额明细查询 | [current/账户管理.md](current/账户管理.md) | [current/账户管理接口.md](current/账户管理接口.md) | |
| 查询招行相关银行帐户交易信息 | [current/账户管理.md](current/账户管理.md) | [current/账户管理接口.md](current/账户管理接口.md) | |
| 查询账户余额 | [current/账户管理.md](current/账户管理.md) | [current/账户管理接口.md](current/账户管理接口.md) | |
| 查询账户交易明细 | [current/账户管理.md](current/账户管理.md) | [current/账户管理接口.md](current/账户管理接口.md) | |
| 管理页查询初始化信息 | [current/账户管理.md](current/账户管理.md) | [current/账户管理接口.md](current/账户管理接口.md) | |
| 查询账户交易列表 | [current/账户管理.md](current/账户管理.md) | [current/账户管理接口.md](current/账户管理接口.md) | |
| 查询支付策略配置详情 | [current/支付策略配置.md](current/支付策略配置.md) | [current/支付策略配置接口.md](current/支付策略配置接口.md) | |
| 获取APP支付参数 | [current/APP支付.md](current/APP支付.md) | [current/APP支付接口.md](current/APP支付接口.md) | |
| 关闭代扣交易 | [current/APP支付.md](current/APP支付.md) | [current/APP支付接口.md](current/APP支付接口.md) | |

## 文档结构（8 维度）

> 每个文档有明确的职责边界，避免内容交叉重复。

| 文件 | 维度 | 优先级 | 状态 | 职责（写什么） |
|------|------|--------|------|--------------|
| `overview.md` | 2.1 系统概览 | P0 | 已生成 | 系统定位、职责边界、上游系统清单、数据规模快照 |
| `structure.md` | 2.2 系统结构 | P0 | 已生成 | 模块目录、包层级、依赖关系 |
| `technical-architecture.md` | 2.3 技术架构 | P1 | 已生成 | 技术选型详情、分层架构、架构模式、数据访问策略 |
| `business-model.md` | 2.4 业务模型 | P1 | 已生成 | 领域实体关系、状态机、业务流程、领域事件 |
| `data-relationships.md` | 2.5 数据关系 | P1 | 已生成 | 表清单、完整 ER 图、数据字典、分库分表策略 |
| `constraints.md` | 2.6 约束 | P2 | 已生成 | 性能/容量约束、业务规则、合规要求、依赖约束 |
| `coding-baseline.md` | 2.7 编码基线 | P2 | 已生成 | 命名规范、Do/Don't、扩展机制 |
| `reference-cases.md` | 2.8 参考案例 | P2 | 已生成 | 完整业务场景的调用链示例 |

## 部门规范引用

> 系统文档遵循"只记录差异"原则——通用规则由部门规范定义，系统文档仅记录与标准的偏差。

- [编码规范](standards/coding.md) — 命名、异常、日志、Lombok、MapStruct
- [数据库规范](standards/database.md) — 表结构、索引、DDL 变更
- [API 规范](standards/api.md) — 接口设计、版本管理
- [标准工程结构](standards/project-structure.md) — 模块划分、包结构
- [反模式](standards/anti-patterns.md) — 常见陷阱与优化
- [系统集成模式](architecture/integration-patterns.md) — Feign / RabbitMQ / Kafka
- [环境配置](architecture/environments.md) — 环境清单、发布流程
