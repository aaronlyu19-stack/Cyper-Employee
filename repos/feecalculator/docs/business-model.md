# 业务模型

> **维度 2.4**：领域模型、状态机、领域不变量
>
> **本文档职责**：描述领域实体、实体间关系（不含字段）、状态机、业务流程、领域事件、领域不变量（与实体状态直接相关的约束）
>
> **不在本文档范围**：表字段详情和数据字典 → `data-relationships.md`；技术实现模式 → `technical-architecture.md`；系统级业务规则（金额上限、频次限制等） → `constraints.md`

---

## 核心领域模型

### 实体关系图

没有

> feecalculator 是纯计算服务，不持有领域实体的生命周期，不拥有数据库。所有数据来自入参或 Feign 调用上游系统。

---

## 核心实体

没有

---

## 状态机

没有

---

## 业务流程

### 借款试算流程

```mermaid
flowchart TD
    A[入口: loanTrial / lightLoanTrial] --> B{重资产 or 轻资产?}
    B -->|重资产 /loanTrial| C{灰度配置<br/>feecalculator_lend_bizflow_config}
    C -->|SINGLE_CODE| D[Code 路径: BizFlow Pipeline]
    C -->|SINGLE_SPARKLING| E[Sparkling 路径: BizFlow Pipeline]
    C -->|DOUBLE| F[Code 主路 + 异步 Sparkling 对比]
    D --> G[Node1: 配置构建 → Node2: 计算还款计划]
    E --> G
    F --> G
    G --> H[结果校验 + 构建响应]

    B -->|轻资产 /lightLoanTrial| I[BizFlow Pipeline]
    I --> J[Node1: 调用 bankgateway 资方试算]
    J --> K[Node2: 降息计算]
    K --> L[Node3: 响应构建]
```

### 还款试算流程

```mermaid
flowchart TD
    A[入口: /repaymentTrial/v3] --> B{GRAY_FLAG == V4_FLOW?}
    B -->|V4| C[V4 流程编排]
    B -->|V3| D[V3 流程编排]

    D --> E[P10001: 参数转换]
    E --> F[P10002: 查询订单数据]
    F --> G[PS100031~PS100033: Sparkling 计算]
    G --> H[P10004: 试算数据组装]
    H --> I[P10005: 构造试算响应]
    I --> J[P10006: 退款金额计算]
```

### 账单还款试算流程

```mermaid
flowchart TD
    A[入口: /repaymentTrial/bill/v3] --> B{GRAY_FLAG == V4_FLOW?}
    B -->|V4| C[V4 流程编排]
    B -->|V3| D[V3 流程编排]

    D --> E[P20001: 参数校验]
    E --> F[P20002: 查询账单数据]
    F --> G[P20003: 循环节点 - 遍历优惠券]
    G --> H{还有未试算优惠券?}
    H -->|是| I[Sparkling 计算 → 金额分配 → 构造响应 → 退款计算]
    I --> G
    H -->|否| J[P20007: 聚合所有优惠券结果]
```

### 退款试算流程

```mermaid
flowchart TD
    A[入口: /refundTrial/v2] --> B[查询借据信息]
    B --> C[构建退款配置]
    C --> D{计算模式?}
    D -->|IRR| E[IRR 模式: 等本等费 + 按日资金占用]
    D -->|APR| F[APR 模式: 年化利率按月计算]
    E --> G{refundFlag?}
    F --> G
    G -->|true| H[计算退款金额]
    G -->|false| I[退款金额 = 0]
    H --> J{退款金额 < 最低阈值?}
    J -->|是| I
    J -->|否| K[返回退款结果]
```

### 调账试算流程

```mermaid
flowchart TD
    A[入口: /adjustOrder/v1] --> B{direction 调账方向}
    B -->|DOWN 调减| C[按还款日期升序排序]
    B -->|UP 调增| D[按还款日期降序排序]
    C --> E[按配置的成分优先级分配金额]
    D --> E
    E --> F{adjustDimension?}
    F -->|TRANSVERSE 横向| G[成分优先: 对每个分期遍历所有成分]
    F -->|LONGITUDINAL 纵向| H[分期优先: 对每个成分遍历所有分期]
    G --> I[返回分配结果]
    H --> I
```

---

## 领域事件

没有

---

## 相关文档

- [系统概览](overview.md) - 核心能力、业务范围
- [技术架构](technical-architecture.md) - 流程编排架构
- [数据关系](data-relationships.md) - 本系统无数据库