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
| **系统名称** | 渠道核心 / channelcore |
| **负责团队** | 核心账务组 |
| **技术负责人** | 待补充 |
| **代码仓库** | `yanfaerbu/xianshanghuoke/channelcore` |
| **部署环境** | 见 [环境配置](architecture/environments.md) |

---

## 系统定位

**一句话描述**：渠道核心是 API/融担渠道接入平台的核心系统，负责对外提供标准化的渠道 API 接口，统一处理多渠道的授信、借款、还款、绑卡等全链路业务。

**核心职责**：
- 对外渠道 API 接入：为第三方渠道（如京东、滴滴、Vivo、分期乐等 16+ 渠道）提供统一的信贷业务 API
- 渠道差异化适配：通过 difference 模块实现各渠道的差异化请求/响应转换、加解密、签名验签
- 业务流程编排：通过 BizFlow 编排授信、借款、还款、绑卡等核心业务流程
- 数据转换与映射：处理渠道参数到内部系统参数的转换，包括加解密、字段映射、格式转换
- 渠道结果通知：将内部系统处理结果通过 MQ 或回调方式通知渠道方

**不负责的范围**（边界）：
- 不负责底层信贷业务逻辑（由 lendengine、repayengine、applycenter 等内部系统处理）
- 不负责资金方对接（由 fundcore 处理）
- 不负责支付通道对接（由 paymentengine 处理）
- 不负责风控决策（由风控系统处理）

---

## 核心能力

> 对外提供的服务接口清单见 [功能文档索引](README.md)

### 依赖的上游系统

| 上游系统 | 用途 | 调用方式 |
|---------|------|---------|
| applycenter | 授信申请提交 | Feign |
| lendengine | 借款提交、试算、结果查询 | Feign |
| repayengine | 还款试算、还款提交、结果查询 | Feign |
| repayfront | 还款前置校验（金融维度） | Feign |
| riskaccountengine | 额度查询、风控账户状态 | Feign |
| pricing | 定价信息查询 | Feign |
| paymentengine | 支付相关（银行卡列表等） | Feign |
| payment | 支付服务 | Feign |
| card / cardengine | 银行卡绑定、查询 | Feign |
| customercenter | 客户信息查询 | Feign |
| user | 用户信息查询 | Feign |
| userauth | 用户认证 | Feign |
| esign | 电子签章、合同管理 | Feign |
| contract | 合同模板、协议查询 | Feign |
| fundcore | 资金核心（结清证明申请） | Feign |
| fundconfig | 资金配置查询 | Feign |
| imagedata | 影像资料上传下载 | Feign |
| loancore | 贷款核心（订单查询） | Feign |
| tradeorder | 交易订单 | Feign |
| hbloandeal | 借款交易 | Feign |
| hbapplycollector | 进件采集 | Feign |
| creditcore | 资信数据推送 | Feign |
| deviceinfo | 设备信息 | Feign |
| vcode | 验证码服务 | Feign |
| standingbook | 台账系统 | Feign |
| accountentry | 会计系统 | Feign |
| coupon | 优惠券/权益 | Feign |
| vipship | 会员服务 | Feign |
| guaranteeriskbiz | 担保风控 | Feign |
| assemblingengine | 产品配置 | Feign |

> 上游系统的超时约束、降级策略见 [约束 - 上游系统约束](constraints.md#上游系统约束)

---

## 技术栈

> 详细技术选型、版本、选型理由见 [技术架构](technical-architecture.md)

**一句话概述**：Java / Spring Boot / MyBatis + JPA / MySQL / Redis / RabbitMQ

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
| channelcore | channelcore-web | 旧架构 API 服务（还贷渠道前置） |
| xdchannelcore | channelcore-controller | 小贷渠道 API 服务（授信、借款、还款、绑卡等） |
| channelcore-api | channelcore-api | 新架构 API 服务（网关入口，配置驱动的通用 API 接入） |
| zhxchannelcore | channelcore-api-controller | 中禾信渠道专用服务 |

---

## 相关文档

- [系统结构](structure.md) - 模块划分、包结构
- [技术架构](technical-architecture.md) - 分层设计、技术选型详情
- [业务模型](business-model.md) - 领域模型、状态机
- [编码基线](coding-baseline.md) - 代码规范、测试策略