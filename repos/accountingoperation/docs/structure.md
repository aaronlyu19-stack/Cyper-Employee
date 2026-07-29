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
accountingoperation
├── accountingoperation/           # 主服务（Controller + Service + 定时任务）
├── accountingoperation-rpc/       # RPC/HTTP 客户端（外部系统调用封装）
├── accountingoperation-common/    # 公共 DTO（请求/响应/VO）
└── accountingoperation-feignclient/ # Feign 接口定义（供下游调用）
```

### 模块职责

| 模块 | 职责 | 依赖关系 |
|------|------|---------|
| accountingoperation | 主服务：Controller、Service、BizFlow、Job、Consumer、Mapper、Domain | 依赖 accountingoperation-rpc、accountingoperation-common |
| accountingoperation-rpc | 外部系统调用封装：Feign Delegate、HTTP Client Proxy | 依赖 accountingoperation-common、外部 Feign SDK |
| accountingoperation-common | 共享 DTO：请求/响应对象、VO、常量枚举 | 无内部依赖 |
| accountingoperation-feignclient | 对外 Feign 接口定义，供其他系统调用本服务 | 依赖 accountingoperation-common |

---

## 包结构

### 标准分层

> 部门标准模块划分和包结构见 [标准工程结构](standards/project-structure.md)。以下仅列出本系统与标准的**差异**。

| 差异点 | 标准 | 本系统 | 原因 |
|--------|------|--------|------|
| 三数据源 | 单数据源 | primary + bigprd + datahub | primary（读写主库）、bigprd（大数据只读）、datahub（数据仓库） |
| BizFlow 流程 | 无 | bizflow/ 包含 90+ 流程类 | 人工扣款等复杂流程使用 BizFlow 编排 |
| 定时任务数量 | 少量 | job/ 包含 76 个 Job 类 | ABS 报送、预约过期、还款冲正等大量定时任务 |

### 分层职责

> 各层的职责定义与禁止事项见 [技术架构 - 分层架构](technical-architecture.md#1-分层架构)

---

## 核心模块说明

### accountingoperation（主服务）

**职责**：核心业务逻辑，包含所有 Controller、Service、BizFlow 流程、定时任务、MQ 消费者。

**关键包**：
- `controller/` — 31 个 REST Controller
- `service/` — 152 个 Service，按业务域分包（accountadjust/、chargeup/、deduction/、offline/、reconciliation/、recreateorder/、refund/、repayreversal/ 等）
- `bizflow/` — 90 个 BizFlow 流程类（人工扣款试算/提交、调账等）
- `job/` — 76 个定时任务（ABS、预约过期、还款冲正等）
- `consumer/` — 8 个 MQ 消费者
- `producer/` — 1 个 MQ 生产者（AccountingOperationProducer）
- `mapper/` — 86 个 MyBatis Mapper（跨 3 个数据源）
- `domain/` — 100+ 实体类
- `bo/` — 222 个业务对象
- `constant/` — 83 个枚举/常量
- `repository/` — 19 个 Repository/DAO

**对外接口**：
- REST API（31 个 Controller）
- MQ 消费者（8 个 Consumer）

---

### accountingoperation-rpc（RPC 客户端）

**职责**：封装所有外部系统调用，提供统一的 Proxy/Delegate 接口。

**关键类**：
- `LoanFeignClientProxy` — loancore 调用封装
- `TnqBillClientProxy` / `TnqBillClientV2` — TNQ 查询中台封装
- `PersonasFeignClientProxy` — 客户中心调用封装
- `PaymentFeignClient` — 支付引擎调用封装
- `FlowplusRpcService` / `FlowplusFeignDelegator` — BPM 流程调用封装
- `CardCommonService` / `CardProxy` — 银行卡服务调用封装
- `OfflineReserveRepayClientProxy` — 预约还款 loancore 封装
- `RepayTrialFeignClientV2` / `V3` — 还款试算封装

---

### accountingoperation-common（公共 DTO）

**职责**：定义请求/响应/VO 对象，供主服务和 Feign 客户端模块共用。

**关键包**：
- `req/` — 请求 DTO
- `resp/` — 响应 DTO
- `vo/` — 值对象
- `constant/` — 公共枚举

---

### accountingoperation-feignclient（对外 Feign）

**职责**：定义本系统对外暴露的 Feign 接口，供其他系统依赖调用。

**关键接口**：
- `AccountAdjustFeignClient` — 调账相关接口
- `OfflineRepayReserveAresFeignClient` — Ares 端预约还款接口
- `ManualDeductFeignClient` — 人工扣款接口
- `RefundFeignClient` — 退款接口
- `RecreateOrderFeignClient` — 重建订单接口

---

## 依赖关系图

```mermaid
graph TB
    subgraph accountingoperation主服务
        Controller[controller/]
        Service[service/]
        BizFlow[bizflow/]
        Job[job/]
        Consumer[consumer/]
        Mapper[mapper/]
        Repository[repository/]
    end
    
    subgraph accountingoperation-rpc
        Proxy[FeignClientProxy]
        Delegate[FeignDelegator]
    end
    
    subgraph accountingoperation-common
        DTO[req/resp/vo]
        Constant[constant/enum]
    end
    
    subgraph accountingoperation-feignclient
        FeignAPI[对外Feign接口]
    end
    
    Controller --> Service
    Service --> BizFlow
    Service --> Repository
    Service --> Proxy
    BizFlow --> Service
    Job --> Service
    Consumer --> Service
    Repository --> Mapper
    Proxy --> Delegate
    
    Controller --> DTO
    Service --> DTO
    FeignAPI --> DTO
    Proxy --> Constant
```

---

## 代码组织原则

> 通用编码原则见 [编码规范](standards/coding.md)。以下仅列出本系统特有的组织规则。

- **按业务域分包**：service/ 下按业务域建子包（accountadjust/、chargeup/、deduction/ 等），而非按技术层
- **BizFlow 与 Service 分离**：复杂流程通过 bizflow/ 编排，Service 负责单步业务逻辑
- **外部调用集中到 rpc 模块**：所有外部 Feign 调用通过 accountingoperation-rpc 模块的 Proxy/Delegate 类封装

---

## 相关文档

- [系统概览](overview.md) - 系统定位、核心能力
- [技术架构](technical-architecture.md) - 分层设计、技术选型
- [编码基线](coding-baseline.md) - 命名规范、代码风格