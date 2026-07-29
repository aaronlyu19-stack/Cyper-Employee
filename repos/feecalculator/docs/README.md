# 算费系统（feecalculator）知识库

> 用于 AI Agent 理解系统的知识文档。

## 功能文档索引

| 功能名称 | 逻辑文档 | 接口文档 | 说明 |
|---------|---------|---------|------|
| 调账试算 | current/调账.md | current/调账接口.md | AdjustOrderCalculateController.adjustOrderV1(..) |
| IRR计算 | current/工具.md | current/工具接口.md | LendTrialController.calcPlanIRR(..) |
| 还款模拟试算 | current/工具.md | current/工具接口.md | RepaymentTrialController.virtuallyRepayTrial(..) |
| 还款试算 | current/还款.md | current/还款接口.md | RepaymentTrialController.repayTrial(..) |
| 账单还款试算 | current/账单还款.md | current/账单还款接口.md | RepaymentTrialController.billRepayTrial(..) |
| 退款试算 | current/退款试算.md | current/退款试算接口.md | RepaymentTrialController.refundTrial(..) |
| 借款试算 | current/借款.md | current/借款接口.md | LoanTrialController.getLoanTrial(..) |
| 轻资产借款试算 | current/借款.md | current/借款接口.md | LoanTrialController.lightLoanTrial(..) |
| 借款试算老 | current/借款.md | current/借款接口.md | LendTrialController.getLendTrial(..) |

## 文档结构（8 维度）

> 每个文档有明确的职责边界，避免内容交叉重复。

| 文件 | 维度 | 优先级 | 状态 | 职责（写什么） | 不写什么 |
|------|------|--------|------|--------------|---------|
| `overview.md` | 2.1 系统概览 | P0 | 已生成 | 系统定位、职责边界、上游系统清单、技术栈 | 技术选型详情（→ technical-architecture） |
| `structure.md` | 2.2 系统结构 | P0 | 已生成 | 模块划分、包结构、依赖关系 | 分层职责定义（→ technical-architecture） |
| `technical-architecture.md` | 2.3 技术架构 | P1 | 已生成 | 分层架构、技术选型、架构模式（BizFlow + Sparkling） | 编码 Do/Don't（→ coding-baseline） |
| `business-model.md` | 2.4 业务模型 | P1 | 已生成 | 业务流程（试算类型）；核心实体/状态机/领域事件：没有 | 表字段定义（无数据库） |
| `data-relationships.md` | 2.5 数据关系 | P1 | 已生成 | 没有（本系统无数据库） | - |
| `constraints.md` | 2.6 约束 | P2 | 已生成 | 技术约束、业务约束（利率上限、调账规则）、依赖约束 | 编码规范（→ coding-baseline） |
| `coding-baseline.md` | 2.7 编码基线 | P2 | 已生成 | 与部门标准差异、Pipeline 节点命名、扩展机制 | 完整业务案例（→ reference-cases） |
| `reference-cases.md` | 2.8 参考案例 | P2 | 已生成 | BizFlow 编排、工厂策略、灰度路由、循环试算案例 | 规范级 Do/Don't（→ coding-baseline） |

## 部门规范引用

> 系统文档遵循"只记录差异"原则——通用规则由部门规范定义，系统文档仅记录与标准的偏差。

- [编码规范](standards/coding.md) — 命名、异常、日志、Lombok、MapStruct
- [数据库规范](standards/database.md) — 本系统不适用（无数据库）
- [API 规范](standards/api.md) — 接口设计、版本管理
- [标准工程结构](standards/project-structure.md) — 模块划分、包结构
- [反模式](standards/anti-patterns.md) — 常见陷阱与优化
- [系统集成模式](architecture/integration-patterns.md) — Feign / RabbitMQ / Kafka
- [环境配置](architecture/environments.md) — 环境清单、发布流程