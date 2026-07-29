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
| **系统名称** | 支付引擎 / paymentengine |
| **负责团队** | 核心账务组 |
| **技术负责人** | 待补充 |
| **代码仓库** | [paymentengine](http://gitlab.caijj.net/yanfayibu/server-trade/paymentengine) |
| **部署环境** | 见 [环境配置](architecture/environments.md) |

---

## 系统定位

**一句话描述**：支付引擎是信贷业务的银行卡管理与支付交易中枢，整合了原 paymentcore、cardengine、paymentjob、paymgr 四个系统的能力，提供绑卡、解绑、支付、协议管理等全链路服务。

**核心职责**：
- 银行卡绑定/解绑全流程管理（标准绑卡、一键绑卡、静默绑卡、信用卡绑卡）
- 支付交易处理（积分支付、余额支付、商户支付等）
- 协议生成与管理（绑卡协议、实名协议）
- 银行卡数据查询（卡列表、默认卡、交易记录）
- 银行数据查询（支持银行列表、卡 BIN 查询）
- 溢缴款提现与交易记录管理
- 渠道结果查询

**不负责的范围**（边界）：
- 不负责代扣/代付指令下发（由 payment 系统处理）
- 不负责收银台页面展示（由 cashier 系统处理）
- 不负责还款业务编排（由 repayengine 系统处理）
- 不负责资方订单管理（由 fundcore 系统处理）

---

## 核心能力

> 对外提供的服务接口清单见 [功能文档索引](README.md)

### 依赖的上游系统

| 上游系统 | 用途 | 调用方式 |
|---------|------|---------|
| payment | 支付服务，代扣/代付/查询 | Feign |
| pointcore | 积分核心，积分支付/查询 | Feign |
| accountbalance | 账务系统，余额支付/查询 | Feign |
| accountsettlement | 结算系统，结算相关操作 | Feign |
| accounting | 记账系统，账务记录 | Feign |
| raisecredit | 提额系统，提额绑卡相关 | Feign |
| personas | 用户画像，获取用户信息 | Feign |
| cardengine | 卡引擎，卡信息管理 | Feign |
| customercenter | 客户中心，卡关系维护 | Feign |
| fundwall | 资金交易门面，资金方卡信息查询 | Feign |
| tradeorder | 交易订单，订单查询 | Feign |
| contract | 合同管理，协议生成 | Feign |
| bankgateway | 银行网关，渠道银行列表查询 | Feign |
| fundconfig | 资金配置，资金方签约渠道/扣款配置 | Feign |
| hbloandeal | 借款交易，支付通知消息 | RabbitMQ |
| fundcore | 资金核心，绑卡结果通知消息 | RabbitMQ |

> 上游系统的超时约束、降级策略见 [约束 - 上游系统约束](constraints.md#上游系统约束)

---

## 技术栈

> 详细技术选型、版本、选型理由见 [技术架构](technical-architecture.md)

**一句话概述**：Java / Spring Boot / MyBatis / MySQL / Redis / RabbitMQ

---

## 数据规模

| 指标 | 数值 |
|------|------|
| **card_trans（银行卡交易主表）** | ~2.48 亿行 |
| **verify_info（验证信息表）** | ~1.07 亿行 |
| **contract_trans（协议生成记录）** | ~6871 万行 |
| **card_feature（卡特征表）** | ~2735 万行 |
| **pay_trans_log（支付交易日志）** | ~8272 行 |
| **pay_trade（支付交易信息表）** | 0 行（新表/未启用） |

---

## 相关文档

- [系统结构](structure.md) - 模块划分、包结构
- [技术架构](technical-architecture.md) - 分层设计、技术选型详情
- [业务模型](business-model.md) - 领域模型、状态机
- [编码基线](coding-baseline.md) - 代码规范、测试策略
