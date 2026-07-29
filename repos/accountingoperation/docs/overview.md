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
| **系统名称** | 账务管理(服务端) / accountingoperation |
| **负责团队** | 核心账务组 |
| **技术负责人** | 王涛涛 |
| **代码仓库** | http://gitlab.caijj.net/yanfayibu/server-loancore/accountingoperation |
| **部署环境** | 见 [环境配置](architecture/environments.md) |

---

## 系统定位

**一句话描述**：accountingoperation 是运营端账务操作的核心服务，提供人工扣款、线下还款预约、工单调账、挂销账管理、退款处理、对账等账务运营能力。

**核心职责**：
- 人工扣款：运营/贷后人员发起的手动扣款（OP端、Ares端、还享花、批量扣款）
- 线下还款预约：线下还款的预约、试算、锁单和提交
- 工单调账：运营发起的订单金额调账，含 BPM 审批流程
- 挂销账管理：溢缴款挂账/销账的全生命周期管理，含 Excel 上传、复核、BPM 审批
- 退款处理：挂账退款、补偿退款的全流程（BPM 审批 → 支付 → 状态追踪）
- 挂销帐对账：对公/对非公/销帐类型的银企对账
- 订单查询：运营端/贷后端订单分期信息查询

**不负责的范围**（边界）：
- 不负责自动还款扣款（由 repayengine / autodeduct 处理）
- 不负责支付通道对接（由 paymentengine / payment 处理）
- 不负责费用计算（由 feecalculator 处理）
- 不负责账户余额管理（由 accountbalance 处理）

---

## 核心能力

> 对外提供的服务接口清单见 [功能文档索引](README.md)

### 依赖的上游系统

| 上游系统 | 用途 | 调用方式 |
|---------|------|---------|
| loancore | 借据查询、还款锁单、预约保存 | Feign |
| feecalculator | 还款试算、调账试算 | Feign |
| customercenter (personas) | 客户信息查询（姓名、手机号） | Feign |
| paymentengine | 支付执行（退款支付 merchPayV2）、银行卡查询 | Feign |
| repayengine | 还款申请提交 | Feign |
| repayfront | 还款前置校验 | Feign |
| innersso | 操作人信息、部门查询 | Feign |
| flowplus (BPM) | BPM 审批流程发起与回调 | Feign + MQ |
| tnq (TNQ) | 订单/分期/账单查询（新查询中台） | Feign |
| blockcode | 管控状态查询 | Feign |

> 上游系统的超时约束、降级策略见 [约束 - 上游系统约束](constraints.md#上游系统约束)

---

## 技术栈

> 详细技术选型、版本、选型理由见 [技术架构](technical-architecture.md)

**一句话概述**：Java 8 / Spring Boot / MyBatis / MySQL（3 数据源） / Redis（分布式锁） / RabbitMQ / BizFlow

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

没有。系统为单服务部署。

---

## 相关文档

- [系统结构](structure.md) - 模块划分、包结构
- [技术架构](technical-architecture.md) - 分层设计、技术选型详情
- [业务模型](business-model.md) - 领域模型、状态机
- [编码基线](coding-baseline.md) - 代码规范、测试策略