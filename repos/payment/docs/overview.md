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
| **系统名称** | 支付平台 / payment |
| **负责团队** | 核心账务组 |
| **技术负责人** | 见 architecture/systems.md |
| **代码仓库** | `http://gitlab.caijj.net/yanfayibu/server-loancore/payment` |
| **部署环境** | 见 [环境配置](architecture/environments.md) |

---

## 系统定位

**一句话描述**：支付平台负责支付订单管理、代扣/代付指令下发、支付通道配置、回调处理，调用三方支付/银行渠道完成扣款和放款操作。

**核心职责**：
- 用户支付（代扣）：协议签约、发起扣款、支付结果回调处理
- 商户支付（代付）：向用户银行卡打款（放款/返现等场景）
- 签约管理：银行卡绑卡、协议签约、签约记录管理
- 交易查询：支付交易结果查询、对账
- 退款处理：代扣原路退款、APP 支付退款
- 账户管理：渠道账户余额查询、交易明细查询
- 通道配置：支付渠道路由策略、商户号配置管理
- APP 支付：微信/支付宝等 SDK 支付参数获取

**不负责的范围**（边界）：
- 不负责还款计划编排和还款调度（由 repayengine 还款引擎负责）
- 不负责借款流程编排（由 loancore 负责）
- 不负责风控决策（仅接入蚁盾决策流做渠道路由）
- 不负责收银台页面渲染（由 cashier 收银台系统负责）

---

## 核心能力

> 对外提供的服务接口清单见 [功能文档索引](README.md)

### 依赖的上游系统

| 上游系统 | 用途 | 调用方式 |
|---------|------|---------|
| 支付网关 (PayGatewayAdaptor) | 渠道报文发送，调用银行/三方支付接口 | Feign |
| 账户管理网关 (IAccountManagePayGwClient) | 渠道账户余额/交易查询 | Feign |
| 卡服务 (CardDelegator) | 查询银行卡信息 | Feign |
| 决策流 (BizFlow/DecisionService) | 支付渠道路由决策、蚁盾决策流 | Feign |
| 文件网关 (filegw) | 文件上传下载 | Feign |
| 告警服务 (AlertFeignClient) | 异常告警通知 | Feign |
| 三方支付渠道 | 通联、银联、京东、富友、连连、易宝等 | Retrofit/HTTP |

> 上游系统的超时约束、降级策略见 [约束 - 上游系统约束](constraints.md#上游系统约束)

---

## 技术栈

> 详细技术选型、版本、选型理由见 [技术架构](technical-architecture.md)

**一句话概述**：Java 17 / Spring Boot 2.0.6 / MyBatis Dynamic SQL / MySQL / Redis / RabbitMQ / Retrofit2

---

## 数据规模

| 指标 | 数值 |
|------|------|
| **核心表数据量（payment_trans）** | 3.75 亿行 |
| **签约信息（payment_contract_info）** | 1.71 亿行 |
| **交易流水（trans_log）** | 1.51 亿行 |
| **验卡记录（validation_log）** | 9000 万行 |
| **数据库表数量** | 55 张 |

---

## 多服务部署

| 服务名 | 模块 | 职责 |
|--------|------|------|
| payment | payment (主模块) | 支付核心服务：代扣、代付、签约、退款、回调 |
| payment-mgr | payment-mgr | 管理后台 API：账户管理、交易查询 |

---

## 相关文档

- [系统结构](structure.md) - 模块划分、包结构
- [技术架构](technical-architecture.md) - 分层设计、技术选型详情
- [业务模型](business-model.md) - 领域模型、状态机
- [编码基线](coding-baseline.md) - 代码规范、测试策略
