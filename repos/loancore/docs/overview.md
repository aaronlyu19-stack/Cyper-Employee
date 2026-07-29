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
| **系统名称** | 贷款核心 / loancore |
| **系统全称** | CLS - Consuming Loan System - 消费金融核心系统 |
| **所属域** | 账务中心 |
| **负责团队** | 核心账务组 |
| **技术负责人** | 待补充 |
| **代码仓库** | http://gitlab.caijj.net/yanfayibu/server-trade/loancore |
| **部署环境** | 见 [环境配置](architecture/environments.md) |

---

## 系统定位

**一句话描述**：消费金融核心记账系统，负责借据全生命周期管理、期供计算、支付订单、日切对账等核心账务处理。

**核心职责**：
- 借据（Loan）创建、状态流转、结清管理
- 期供（Term）生成、还款计划管理、逾期计算
- 支付订单（Order）创建与状态跟踪
- 日切批量处理（Daily Cutting）
- 协商还款、退款、退汇等特殊业务处理
- 信贷账户（Account）开户与管理
- 资产打标、五级分类

**不负责的范围**（边界）：
- 不负责借款申请流程（由 lendengine 负责）
- 不负责还款调度与扣款（由 repayengine 负责）
- 不负责算费逻辑（由 feecalculator 负责）
- 不负责额度管理（由 riskaccountengine 负责）
- 不负责结算与清分（由 accountsettlement 负责）

---

## 核心能力

### 对外提供的服务

> 完整接口清单见 [功能文档索引](README.md)

| 能力 | 入口接口 | 调用方 | 说明 |
|------|---------|--------|------|
| 借款提交（开户放款） | `SetupWithdrawContoller.tfdSetupWithdraw` | lendengine | 借款流程的核心记账入口 |
| 借款入账（放款回调） | `PpsyncContoller.tfbPPSyn` | lendengine / fundcore | 放款支付结果回调 |
| 还款锁单 | `TfmRepayPlansContoller.repayApply` | repayengine | 冻结还款期供 |
| 还款入账 | `RepayController.repayIncome` | repayengine | 还款核心记账 |
| 还款解锁 | `TfmCancleRepayPlansContoller.TfcRepay` | repayengine | 取消还款冻结 |
| 借据查询 | `TnqBillController.tnqBill` | 多系统 | 查询借据账单信息 |
| 交易查询 | `OrderContoller.tnqOrder` | 多系统 | 查询支付订单 |
| 退款记账 | `RefundContoller.TfcRepay` | repayengine | 退款入账处理 |
| 信贷账户开户 | `AccountController.openAccount` (loancoreapi) | lendengine | 新架构开户接口 |
| 借款入账（新） | `LendController.lendIncome` (loancoreapi) | lendengine | 新架构借款入账 |
| 还款入账（新） | `RepayController.repayIncome` (loancoreapi) | repayengine | 新架构还款入账 |

### 依赖的上游系统

| 上游系统 | 用途 | 调用方式 |
|---------|------|---------|
| lendengine（借款引擎） | 发起借款请求 | Feign |
| repayengine（还款引擎） | 发起还款请求 | Feign |

> 上游系统的超时约束、降级策略见 [约束 - 外部依赖约束](constraints.md#外部依赖约束)

---

## 技术栈

> 详细技术选型、版本、选型理由见 [技术架构](technical-architecture.md)

**一句话概述**：Java 8 / Spring Boot (kite-parent) / JPA + MyBatis 双模式 / MySQL (ShardingSphere 分库) / Spring Batch 批量

| 类别 | 技术选型 | 说明 |
|------|---------|------|
| **语言** | Java 8 | |
| **框架** | Spring Boot（基于 kite-parent 1.0.0.RELEASE） | 公司内部脚手架 |
| **ORM** | JPA + MyBatis 双模式 | JPA 用于 DDD 模型，MyBatis 用于复杂查询 |
| **数据库** | MySQL | 主库 loancore，分库 zhxloancore_0~3、loancorexd0~1 |
| **消息队列** | 无直接 MQ 监听 | 通过 BPM 回调处理审批流 |
| **批量处理** | Spring Batch | 日切、对账等批量任务 |
| **对象映射** | MapStruct 1.3.1.Final | DTO/Entity 转换 |
| **服务调用** | Feign | 内部服务间调用 |
| **工具库** | Lombok 1.16.22, Apache Commons 4.4 | |

---

## 数据规模

| 指标 | 数值 |
|------|------|
| **借据总量（cls_loan）** | ~1523 万 |
| **期供总量（cls_term）** | ~1.48 亿 |
| **支付订单（cls_order）** | ~1.60 亿 |
| **借据事件（cls_loan_event）** | ~3.57 亿 |
| **账户总量（account）** | ~1501 万 |
| **借据登记（cls_loan_reg）** | ~7289 万 |
| **分期日志（cls_term_log）** | ~5570 万 |
| **台账序列（cls_ledger_seq）** | ~9699 万 |

---

## 多服务部署

loancore 仓库包含多个可独立部署的服务：

| 服务名 | 模块 | 职责 |
|--------|------|------|
| **loancore** | `loancore/` | 旧核心服务，O 系统接口 |
| **xdloancore** | `loancoreapi/` | 新核心服务，标准化接口 |
| **loancoreopr** | `loancoreopr/` | 运营管理服务（账单日变更、五级分类、参数审批） |
| **loancorejob** | `loancorejob/` | 批量任务调度服务 |

---

## 相关文档

- [系统结构](structure.md) - 模块划分、包结构
- [技术架构](technical-architecture.md) - 分层设计、技术选型
- [业务模型](business-model.md) - 领域模型、状态机
- [数据关系](data-relationships.md) - 表结构、数据字典
