# 系统概览

> **维度 2.1**：系统基本信息、职责边界、核心能力
>
> **本文档职责**：回答"系统是什么、做什么、边界在哪"，提供数据规模快照
>
> **不在本文档范围**：技术选型详情 → `technical-architecture.md`；模块/包结构 → `structure.md`

---

## 基本信息

| 项目 | 内容 |
|------|------|
| **系统名称** | 借款引擎 / lendengine |
| **负责团队** | 信贷交易组 |
| **技术负责人** | 见 GitLab 仓库 Owner |
| **代码仓库** | `yanfayibu/server-trade/lendengine` |
| **部署环境** | 见 [环境配置](architecture/environments.md) |

---

## 系统定位

**一句话描述**：借款引擎是信贷交易的核心系统，负责端到端借款业务主流程的编排和执行，包括借款撮合、资方路由、费用试算、借款提交（含风控审核和资方放款）。

**核心职责**：
- 借款撮合：根据用户画像和额度匹配可借方案，返回可借额度范围和还款方式
- 借款路由：通过 BizFlow 流程引擎编排资方匹配，含头寸过滤、客群策略、准入过滤、模型排序等
- 借款试算：调用算费系统计算还款计划，处理 24% 利率合规、权益息差试算等
- 借款提交与放款：通过 BizFlow 驱动订单创建、风控审核、协议签署、资方放款全流程
- 优惠券管理：可用优惠券查询、使用条件校验、抵扣金额试算
- 借款订单查询：提供统一的订单状态查询、放款记录查询等能力

**不负责的范围**（边界）：
- 不负责授信审批决策（由风控策略系统 realrisk 负责）
- 不负责支付代扣执行（由支付引擎 paymentengine 负责）
- 不负责还款业务流程（由还款引擎 repayengine 负责）
- 不负责账务记账（由贷款核心 loancore 负责）
- 不负责资方技术对接（由资金核心 fundcore / bankgateway 负责）

---

## 核心能力

> 对外提供的服务接口清单见 [功能文档索引](README.md)

### 依赖的上游系统

| 上游系统 | 用途 | 调用方式 |
|---------|------|---------|
| loan（贷款服务） | 订单创建、额度查询、产品信息 | Feign |
| feecalculator（算费系统） | 费用计算、还款计划试算 | Feign |
| fundconfig（资金配置） | 资方规则、头寸配置、对客利率 | Feign |
| realrisk（风控系统） | 风险评估、风险阻断 | Feign |
| riskbizcore（风控业务核心） | 反欺诈策略检查 | Feign |
| decisionflow（决策引擎） | 准入策略、网络代理决策 | Feign |
| card（银行卡服务） | 银行卡列表、默认还款卡 | Feign |
| coupon（优惠券系统） | 可用优惠券查询、优惠券详情 | Feign |
| contract / esign（合同/电签） | 合同创建、协议签署 | Feign |
| user（用户服务） | 用户信息查询 | Feign |
| riskaccountengine（额度管理） | 授信额度查询、额度扣减 | Feign |
| pricing（定价系统） | 风险定价、利率查询 | Feign |
| bankgateway（资方网关） | 轻资产授信、预借款、放款状态查询 | Feign |
| assemblingengine（装配引擎） | 产品配置、子产品查询 | Feign |
| campaignloan（营销借贷） | 客群营销策略 | Feign |
| paymentcore（支付核心） | 小贷余额查询 | Feign |
| vipship（会员服务） | 会员权益查询 | Feign |

> 上游系统的超时约束、降级策略见 [约束 - 上游系统约束](constraints.md#依赖约束)

---

## 技术栈

> 详细技术选型、版本、选型理由见 [技术架构](technical-architecture.md)

**一句话概述**：Java / Spring Boot / MyBatis / MySQL + TiDB / Redis / RabbitMQ + Kafka

---

## 数据规模

| 指标 | 数值 |
|------|------|
| **核心表 t_lend_apply** | ~1.5 亿行 |
| **核心表 t_lend_record** | ~1 亿行 |
| **核心表 t_extension** | ~1.6 亿行 |
| **核心表 t_lend_trans** | ~5100 万行 |
| **核心表 t_lend_fail_log** | ~4700 万行 |
| **核心表 contract_trans** | ~4700 万行 |
| **数据库总表数** | 35 张 |

---

## 多服务部署

本仓库包含一个主服务 `lendengine`，以及以下已废弃正在下线的模块：

| 服务名 | 模块 | 职责 | 状态 |
|--------|------|------|------|
| lendengine | lendengine | 借款引擎主服务 | 在线 |
| lendfacade | lendfacade | 门面层（历史遗留） | 废弃下线中 |
| lendfront | lendengine-lendfront | 借款前置（历史遗留） | 废弃下线中 |

---

## 相关文档

- [系统结构](structure.md) - 模块划分、包结构
- [技术架构](technical-architecture.md) - 分层设计、技术选型详情
- [业务模型](business-model.md) - 领域模型、状态机
- [编码基线](coding-baseline.md) - 代码规范、测试策略
