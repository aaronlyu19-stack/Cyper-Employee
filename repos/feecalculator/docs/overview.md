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
| **系统名称** | 算费系统 / feecalculator |
| **负责团队** | 核心账务组 |
| **技术负责人** | 待补充 |
| **代码仓库** | [feecalculator](http://gitlab.caijj.net/yanfayibu/server-loancore/feecalculator) |
| **部署环境** | 见 [环境配置](architecture/environments.md) |

---

## 系统定位

**一句话描述**：纯计算服务，为信贷业务提供借款试算、还款试算、退款试算、调账试算等费用计算能力。

**核心职责**：
- 借款试算：根据用户定价和产品配置计算还款计划（本金、利息、担保费、AMC 费、优惠券抵扣）
- 还款试算：计算订单制/账单制还款的应还明细（本金、利息、罚息、各类费用）
- 退款试算：计算提前结清场景的应退金额
- 调账试算：按策略模式将调账金额分配到各分期的各费用成分
- 工具计算：IRR 计算、虚拟还款模拟

**不负责的范围**（边界）：
- 不持有数据库，不存储任何业务数据
- 不执行实际的还款/扣款操作（由 repayengine 负责）
- 不管理订单生命周期（由 loancore 负责）

---

## 核心能力

> 对外提供的服务接口清单见 [功能文档索引](README.md)

### 依赖的上游系统

| 上游系统 | 用途 | 调用方式 |
|---------|------|---------|
| loancore (TNQ) | 查询订单/分期计划数据 | Feign |
| bankgateway | 资方还款计划试算、轻资产借款试算 | Feign |
| fundconfig | 资金配置（LendRule、AccountingProcess） | Feign |
| fundworkshop | 资金车间配置（AMC、支付模型、担保费切点） | Feign |
| productconfig | 产品配置（ProductGroup、Product、ProductSub） | 内部服务 |
| assemblyengine | AccountingProcess 配置 | Feign |
| fundcore | 资方试算（提前结清/回灌计划） | Feign |
| Sparkling | 决策引擎计算（通过 BizFlow NEWRULES 节点） | JSON-RPC 回调 |
| FeatureHub | 离线标签查询（DS 用户判断） | Feign |
| confplus | 远程动态配置（@AppConf） | 配置中心 |

> 上游系统的超时约束、降级策略见 [约束 - 上游系统约束](constraints.md#上游系统约束)

---

## 技术栈

> 详细技术选型、版本、选型理由见 [技术架构](technical-architecture.md)

**一句话概述**：Java（boot 模块 Java 17，其余 Java 8） / Spring Boot / BizFlow 流程引擎 / Sparkling 决策引擎 / 无数据库 / 无 MQ

---

## 数据规模

| 指标 | 数值 |
|------|------|
| **日均请求量** | 待补充 |
| **核心表数据量** | 无数据库 |
| **存储容量** | 无数据库 |
| **峰值 QPS** | 待补充 |

---

## 多服务部署

没有

---

## 相关文档

- [系统结构](structure.md) - 模块划分、包结构
- [技术架构](technical-architecture.md) - 分层设计、技术选型详情
- [业务模型](business-model.md) - 试算类型、流程编排
- [编码基线](coding-baseline.md) - 代码规范、测试策略