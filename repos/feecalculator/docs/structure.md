# 系统结构

> **维度 2.2**：模块划分、包结构、代码组织
>
> **本文档职责**：描述"代码在哪"——模块目录、包层级、依赖关系
>
> **不在本文档范围**：架构模式和调用链 → `technical-architecture.md`；编码规范 → `coding-baseline.md`

---

## 模块划分

### 整体架构

```
feecalculator
├── feecalculator          # Boot 启动模块（Controller、配置类、启动入口）
├── feecalculator-service  # 业务逻辑层（Service、BizFlow Pipeline 节点）
├── feecalculator-domain   # 领域模型层（BO、枚举、常量）
├── feecalculator-common   # 公共工具（工具类、通用配置）
├── feecalculator-client   # 对外客户端（请求/响应 DTO）
└── feecalculator-feignclient  # FeignClient 接口定义（供下游系统引用）
```

### 模块职责

| 模块 | 职责 | 依赖关系 |
|------|------|---------|
| feecalculator | 启动入口、Controller、JSON-RPC 服务、配置类、定时任务 | feecalculator-service, feecalculator-common |
| feecalculator-service | 核心业务逻辑：试算服务、BizFlow Pipeline 节点实现、配置服务 | feecalculator-domain, feecalculator-common |
| feecalculator-domain | 领域对象（BO）、枚举定义、常量 | 无 |
| feecalculator-common | 公共工具类、通用配置、外部 FeignClient 引用 | feecalculator-client |
| feecalculator-client | 对外接口的请求/响应 DTO 定义 | 无 |
| feecalculator-feignclient | 对外 FeignClient 接口定义，供下游系统依赖调用 | feecalculator-client |

---

## 包结构

### 标准分层

> 部门标准模块划分和包结构见 [标准工程结构](standards/project-structure.md)。以下仅列出本系统与标准的**差异**。

| 差异点 | 标准 | 本系统 | 原因 |
|--------|------|--------|------|
| 无 DAO 层 | 有 dal/dao 包 | 无 | 纯计算服务，不持有数据库 |
| 无 Entity 层 | 有 entity 包 | 无 | 无数据库，无 ORM 实体 |
| Service 多版本并存 | 单一 service 包 | service/v2、service/v3、service/v4 | 历史版本演进，v2→v3→v4 |
| JSON-RPC 入口 | 仅 REST Controller | controller/jsonrpc | Sparkling 决策引擎通过 JSON-RPC 回调 |

### 分层职责

> 各层的职责定义与禁止事项见 [技术架构 - 分层架构](technical-architecture.md#1-分层架构)

---

## 核心模块说明

### feecalculator（Boot 启动模块）

**职责**：应用启动、HTTP 接口暴露、JSON-RPC 服务、配置装配

**关键类**：
- `Application` - Spring Boot 启动入口（排除 DataSourceAutoConfiguration、RabbitAutoConfiguration）
- `LoanTrialController` - 借款试算接口（/loanTrial、/lightLoanTrial）
- `RepaymentTrialController` - 还款试算接口（/repaymentTrial/v3、/repaymentTrial/bill/v3、/refundTrial/v2、/repaymentTrial/virtually/v3）
- `AdjustOrderCalculateController` - 调账试算接口（/adjustOrder/v1）
- `LendTrialController` - 借款试算旧版 + IRR 计算（/calc/plan/irr）

**对外接口**：
- `SparklingRpc` / `SparklingRpcImpl` - Sparkling 决策引擎 JSON-RPC 回调接口

---

### feecalculator-service（业务逻辑层）

**职责**：核心试算逻辑、BizFlow Pipeline 节点实现、外部配置服务封装

**关键类**：
- `service/v3/repaytrial/bizflow/` - 还款试算 BizFlow Pipeline 节点（P10001~P10006、PS100031~PS100033、P20001~P20007）
- `service/lendtrial/` - 借款试算逻辑（Code/Sparkling 双路）
- `service/adjust/order/` - 调账试算工厂 + 策略模式
- `service/configs/` - 外部配置服务封装（FundConfigsService、ProductConfigService、FundWorkShopService）
- `service/interest/` - 利息计算
- `service/repaytrial/` - 还款试算核心逻辑

---

### feecalculator-feignclient（对外 FeignClient）

**职责**：供下游系统引用的 FeignClient 接口

**对外接口**：
- `LoanTrialFeignClient` - 借款试算
- `RepayTrialFeignClientV3` - 还款/账单还款/退款/虚拟还款试算
- `AdjustOrderFeignClient` - 调账试算
- `LendingTrialFeignClient` - IRR 计算

---

## 依赖关系图

```mermaid
graph TB
    feecalculator[feecalculator<br/>Boot 启动模块]
    service[feecalculator-service<br/>业务逻辑层]
    domain[feecalculator-domain<br/>领域模型层]
    common[feecalculator-common<br/>公共工具]
    client[feecalculator-client<br/>请求/响应 DTO]
    feignclient[feecalculator-feignclient<br/>对外 FeignClient]

    feecalculator --> service
    feecalculator --> common
    service --> domain
    service --> common
    common --> client
    feignclient --> client
```

---

## 代码组织原则

> 通用编码原则见 [编码规范](standards/coding.md)。以下仅列出本系统特有的组织规则。

- BizFlow Pipeline 节点命名按 P + 编号（如 P10001、P20003），与 BizFlow 管理后台节点配置一一对应
- 多版本 Service 并存（v2/v3/v4），新功能优先在 v3/v4 下开发
- 外部系统配置查询统一封装在 `service/configs/` 包下

---

## 相关文档

- [系统概览](overview.md) - 系统定位、核心能力
- [技术架构](technical-architecture.md) - 分层设计、技术选型
- [编码基线](coding-baseline.md) - 命名规范、代码风格