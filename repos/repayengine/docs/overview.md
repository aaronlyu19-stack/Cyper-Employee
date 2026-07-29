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
| **系统名称** | 还款引擎 / repayengine |
| **负责团队** | 核心账务组 |
| **技术负责人** | 待补充 |
| **代码仓库** | [repayengine](http://gitlab.caijj.net/yanfayibu/server-trade/repayengine) |
| **部署环境** | 见 [环境配置](architecture/environments.md) |

---

## 系统定位

**一句话描述**：还款引擎是信贷还款业务的核心编排与执行系统，负责接收还款请求、编排还款流程（试算→扣款→入账→清算通知）、管理还款单据生命周期。

**核心职责**：
- 还款试算：根据订单、分期计划计算各还款方式下的实际还款金额明细
- 还款申请处理：接收用户主动还款/系统批扣/线下还款请求，通过 BizFlow 编排执行还款全流程
- 扣款执行：支持多种支付工具（银行卡代扣、微信支付、支付宝、优惠券抵扣、溢缴款、资方线下等），调用支付系统完成扣款
- 入账处理：扣款成功后调用贷款核心（LoanCore）完成入账记录
- 还款结果通知：还款完成后通过 MQ 通知下游系统（自动扣款、贷款产品等）
- 事件异步处理：优惠券返现、提前结清退款等异步 Job 处理
- 数据归档与清理：历史还款数据归档至 HBase，定时清理过期数据

**不负责的范围**（边界）：
- 不负责还款计划/账单的生成和管理（由 LoanCore 负责）
- 不负责支付通道对接和扣款指令下发（由 PaymentEngine / Payment 负责）
- 不负责费用计算规则定义（由 FeeCalculator 负责）
- 不负责账务记账和余额维护（由 AccountBalance / AccountingOperation 负责）
- 不负责自动批扣调度策略（由 AutoDeduct 负责）

---

## 核心能力

> 对外提供的服务接口清单见 [功能文档索引](README.md)

### 依赖的上游系统

| 上游系统 | 用途 | 调用方式 |
|---------|------|---------|
| loancore（贷款核心） | 订单查询、账单查询、分期锁定/解锁、还款入账 | Feign |
| feecalculator（算费系统） | 还款试算（V2/V3）、入账试算、退款试算 | Feign |
| paymentengine / payment（支付系统） | 代扣执行、支付结果查询 | Feign |
| coupon / couponfront（优惠券） | 优惠券查询、核销、验证 | Feign |
| accountbalance（账务系统） | 溢缴款账户查询 | Feign |
| accountingoperation（账务管理） | 线下还款执行与查询 | Feign |
| riskaccountengine（管制码系统） | 风控账户查询 | Feign |
| assemblingengine（装配引擎） | 产品配置查询 | Feign |
| feeclearing（费用清算） | 清算通知 | Feign |
| accountsettlement（结算系统） | 入账结果推送结算 | Feign |
| customercenter（客户中心） | 客户信息查询 | Feign |
| fundcore（资金核心） | 资方还款回灌消息 | MQ（消费） |
| payment（支付服务） | 扣款结果回调 | MQ（消费） |

> 上游系统的超时约束、降级策略见 [约束 - 上游系统约束](constraints.md#上游系统约束)

---

## 技术栈

> 详细技术选型、版本、选型理由见 [技术架构](technical-architecture.md)

**一句话概述**：Java 8 / Spring Boot / MyBatis / MySQL（读写分离+多数据源） / Redis / RabbitMQ / HBase

---

## 数据规模

| 指标 | 数值 |
|------|------|
| **日均请求量** | 待补充 |
| **核心表数据量** | 待补充 |
| **存储容量** | 待补充 |
| **峰值 QPS** | 待补充 |

---

## 多服务部署

| 服务名 | 模块 | 职责 |
|--------|------|------|
| repayengine | repayengine（主模块） | 核心还款服务：还款申请、试算、扣款流程编排、MQ 消费（扣款结果/回灌消息）、定时任务（数据归档/清理/事件处理） |
| xdrepayengine | repayengineapi（API 模块） | 轻量 API 网关：对外提供 REST 接口、BizFlow 流程编排、扣款执行与结果查询、还款结果消息发送 |

---

## 相关文档

- [系统结构](structure.md) - 模块划分、包结构
- [技术架构](technical-architecture.md) - 分层设计、技术选型详情
- [业务模型](business-model.md) - 领域模型、状态机
- [编码基线](coding-baseline.md) - 代码规范、测试策略