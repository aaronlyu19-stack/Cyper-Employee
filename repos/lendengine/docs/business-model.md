# 业务模型

> **维度 2.4**：领域模型、状态机、领域不变量
>
> **本文档职责**：描述领域实体、实体间关系（不含字段）、状态机、业务流程、领域事件、领域不变量（与实体状态直接相关的约束）
>
> **不在本文档范围**：表字段详情和数据字典 → `data-relationships.md`；技术实现模式 → `technical-architecture.md`；系统级业务规则（金额上限、频次限制等） → `constraints.md`

---

## 核心领域模型

### 实体关系图

> 仅展示实体间关系，不含字段定义。完整表结构见 [数据关系](data-relationships.md)。

```mermaid
erDiagram
    TLendApply ||--o{ TLendRecord : "一次申请对应多次放款记录"
    TLendApply ||--o{ TLendFlowLog : "记录流程日志"
    TLendApply ||--o{ TLendFailLog : "记录失败原因"
    TLendApply ||--|| TExtension : "大字段扩展(1:1)"
    TLendApply ||--o{ TLendEquity : "关联权益订单"
    TLendApply ||--o{ TBlockLend : "风险阻断记录"
    TLendRecord ||--|| TLendTrans : "关联借款交易"
    TLendRecord ||--o| TOrderPayoff : "轻资产结清记录"
    TLendApply ||--o{ TEvent : "异步事件"
    TLendApply ||--o| PendingLendRequest : "预借款流水"
    TLendApply ||--o{ ContractTrans : "合同签署记录"
```

---

## 核心实体

### TLendApply（借款申请）

**定义**：借款申请主表，记录用户从发起借款到最终放款/失败的全生命周期。每次借款提交创建一条记录，是系统最核心的实体。

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| lendApplyNo | String | 借款申请编号（唯一） |
| uid | String | 用户 ID |
| orderNo | String | 订单号（loan 系统创建） |
| bizSerial | String | 业务流水号（BizFlow 使用） |
| parentBizSerial | String | 父流水号（重路由时关联原申请） |
| bizType | String | 业务类型（CASH/API_LIGHT/TT_CASH 等） |
| applyStatus | String | 申请状态（见状态机） |
| lendAmount | Integer | 借款金额（分） |
| assetBank | String | 资方编码 |
| assetProductId | String | 资方产品 ID |
| stage | Byte | 借款期数 |
| feeRate | BigDecimal | 费率 |
| couponId | String | 优惠券 ID |
| holdTime | Date | hold 账到期时间 |
| cutLineMode | String | 断直连模式 |

**领域不变量**：
- 申请处于终态（lent/payoff/rejected/canceled/lendFailed）后不可再变更状态
- 同一用户同一时间只能有一笔处于中间状态的借款申请（通过分布式锁 + bizSerial 幂等控制）
- 重资产和轻资产走不同的 BizFlow 流程，由 bizType 决定

**生命周期**：
- 创建：用户确认借款时创建（`LendApplyCommitServiceImpl.doCommit()`）
- 更新：BizFlow 各节点推进状态（审核/签约/放款等）
- 终态：`lent`（放款成功）、`payoff`（结清）、`rejected`（审核拒绝）、`canceled`（已取消）、`lendFailed`（放款失败）

---

### TLendRecord（放款记录）

**定义**：记录每笔借款的放款执行情况。与 TLendApply 为多对一关系（重路由场景下同一申请可能产生多条放款记录）。

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| bizSerial | String | 业务流水号（关联 TLendApply） |
| uid | String | 用户 ID |
| orderNo | String | 订单号 |
| assetBank | String | 资方编码 |
| lendStatus | String | 放款状态（见状态机） |
| lendAmount | Integer | 放款金额（分） |
| lendSnapshot | String | 放款快照（JSON） |
| fundTag | String | 资金���签 |

**领域不变量**：
- lendStatus 处于终态（lent/lendFailed）后不可再变更
- 一条 TLendRecord 关联一条 TLendTrans 交易记录
- 资方重路由时会创建新的 TLendRecord，原记录标记为 lendFailed

---

### TLendTrans（借款交易）

**定义**：记录借款交易的执行状态，包含放款成功后的卡号、金额、分期等信息。

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| lendTransId | String | 交易 ID（唯一） |
| uid | String | 用户 ID |
| orderNo | String | 订单号 |
| transStatus | String | 交易状态（LEND_SUCCESS/LEND_UNKNOWN/LEND_FAILED） |
| lendAmount | Integer | 放款金额（分） |
| totalStage | Byte | 总期数 |

**领域不变量**：
- transStatus 为 LEND_SUCCESS 后不可变更
- 与 TLendRecord 一一对应

---

### TLendEquity（权益借款）

**定义**：记录权益类借款信息，当用户使用权益抵扣时创建。

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| uid | String | 用户 ID |
| bizSerial | String | 业务流水号 |
| equityProductCode | String | 权益产品编码 |
| orderNo | String | 订单号 |
| equityOrderNo | String | 权益订单号 |
| equityValue | Integer | 权益价值（分） |

**领域不变量**：
- 一笔借款申请对应最多一条权益记录
- 权益创建后不可修改

---

### TBlockLend（风险阻断）

**定义**：记录被风控阻断的借款资方信息，用于路由阶段的资方过滤。

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| orderNo | String | 订单号 |
| assetBank | String | 被阻断的资方编码 |
| blockStatus | String | 阻断状态 |
| blockHandleType | String | 阻断处理类型 |

**领域不变量**：
- 阻断记录创建后，该资方在当次路由中不再参与匹配
- 阻断有效期内��一资方不再重复路由

---

### TEvent（异步事件）

**定义**：系统内部异步事件表，用于驱动需要重试或延迟执行的操作。

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| eventNo | String | 事件编号 |
| eventType | String | 事件类型 |
| bizSerial | String | 关联业务流水号 |
| handled | String | 处理状态（INIT/RETRY/SUCCESS/FAILED/SUSPEND） |
| handledTimes | Integer | 已处理次数 |
| nextHandleTime | Date | 下次处理时间 |

**领域不变量**：
- 事件处于 SUCCESS/FAILED 终态后不再重试
- 重试次数受 handledTimes 上限控制

---

### PendingLendRequest（预借款流水）

**定义**：记录预借款请求的处理状态，用于轻资产预借款授信流程。

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| uid | String | 用户 ID |
| orderNo | String | 订单号 |
| status | String | 预借款状态 |
| requestData / responseData | String | 请求/响应快照 |

---

## 状态机

### TLendApply 状态流转

```mermaid
stateDiagram-v2
    [*] --> init: 借款提交创建
    init --> confirmed: 订单创建成功
    confirmed --> auditing: 提交风控审核
    confirmed --> crediting: 轻资产提交授信
    auditing --> audited: 审核通过
    auditing --> rejected: 审核拒绝
    crediting --> audited: 授信通过
    crediting --> rejected: 授信拒绝
    audited --> signing: 重资产协议签署
    audited --> lending: 直接进入放款
    signing --> lending: 签署完成
    lending --> lent: 放款成功
    lending --> lendFailed: 放款失败
    lending --> pushHold: 推单hold帐
    lending --> equityHold: 权益hold账
    lending --> lendHold: 借款hold帐
    pushHold --> lending: hold释放
    equityHold --> lending: hold释放
    lendHold --> lending: hold释放
    lent --> payoff: 轻资产结清
    init --> canceled: 用户取消
    confirmed --> canceled: 超时取消
    [*] --> lendFailed: 流程异常兜底
```

### TLendApply 状态定义

| 状态 | 值 | 说明 | 是否终态 |
|------|------|------|---------|
| 初始 | init | 借款申请创建 | 否 |
| 已确认 | confirmed | 订单创建成功 | 否 |
| 授信中 | crediting | 轻资产授信中 | 否 |
| 审核中 | auditing | 风控审核中 | 否 |
| 审核通过 | audited | 风控/授信通过 | 否 |
| 签约中 | signing | 重资产协议签署中 | 否 |
| 放款中 | lending | 资方放款处理中 | 否 |
| 推单hold帐 | pushHold | 推单等待处理 | 否 |
| 权益hold账 | equityHold | 权益确认等待 | 否 |
| 借款hold帐 | lendHold | 借款决策等待 | 否 |
| 审核拒绝 | rejected | 风控审核拒绝 | 是 |
| 已取消 | canceled | 用户/超时取消 | 是 |
| 已放款 | lent | 放款成功 | 是 |
| 放款失败 | lendFailed | 放款失败 | 是 |
| 结清 | payoff | 轻资产订单结清 | 是 |

**用户态映射**：用户侧（APP）看到的"放款中"实际映射到内部多个中间状态：`{confirmed, auditing, audited, crediting, lending, pushHold, equityHold}`（由 `LendApplyStatusUtils.lendingIncludeApplyStatus()` 定义）。

### TLendRecord 状态流转

```mermaid
stateDiagram-v2
    [*] --> init: 创建放款记录
    init --> dockingAuditing: 提交资方审核
    dockingAuditing --> dockingAudited: 资方审核通过
    dockingAuditing --> dockingRejected: 资方审核拒绝
    dockingAudited --> lending: 进入放款
    lending --> lent: 放款成功
    lending --> lendFailed: 放款失败
    dockingRejected --> [*]: 重路由创建新记录
```

### TLendRecord 状态定义

| 状态 | 值 | 说明 | 是否终态 |
|------|------|------|---------|
| 初始化 | init | 放款记录创建 | 否 |
| 资方审核中 | dockingAuditing | 提交资方审核 | 否 |
| 资方审核通过 | dockingAudited | 资方审核通过 | 否 |
| 资方审核拒绝 | dockingRejected | 资方审核拒绝 | 是 |
| 放款中 | lending | 资方执行放款 | 否 |
| 已放款 | lent | 放款成功 | 是 |
| 放款失败 | lendFailed | 放款失败 | 是 |

### TLendTrans 状态定义

| 状态 | 值 | 说明 | 是否终态 |
|------|------|------|---------|
| 借款处理中 | LEND_UNKNOWN | 交易处理中 | 否 |
| 借款成功 | LEND_SUCCESS | 放款到账 | 是 |
| 借款失败 | LEND_FAILED | 交易失败 | 是 |

### 状态流转规则

**init → confirmed**：
- 前置条件：用户提交借款确认
- 触发事件：`LendApplyCommitServiceImpl.doCommit()` → 调用 loan 系统创建订单成功
- 后置操作：创建 TLendRecord、写入 TLendFlowLog

**auditing → audited / rejected**：
- 前置条件：applyStatus 为 auditing
- 触发事件：RabbitMQ `loanAuditResult` 消息回调
- 后置操作：审核通过继续 BizFlow 流程；审核拒绝更新终态、发送失败通知

**lending → lent**：
- 前置条件：资方返回放款成功
- 触发事件：RabbitMQ `dockingLendResult` 消息回调
- 后置操作：更新 TLendApply/TLendRecord/TLendTrans 状态，创建 TLendEquity（如有权益）

**lending → lendFailed**：
- 前置条件：资方返回放款失败 或 轮询超时
- 触发事件：`dockingLendResult` 回调 / `LendOrderCancelJob` 超时
- 后置操作：检查是否可重路由（重资产），可则创建新 TLendRecord 进入下一资方；否则终态失败

---

## 业务流程

### 核心借款流程（端到端）

```mermaid
flowchart TD
    Start([用户发起借款]) --> Match[撮合<br/>LendMatchV2Service]
    Match --> AssetType{资产类型?}

    AssetType -->|重资产| HRoute[重资产路由<br/>LendRouteV3Service]
    AssetType -->|轻资产| LRoute[轻资产路由<br/>LightLendRouteService<br/>撮合中同步完成]

    HRoute --> HTrial[重资产试算<br/>HeavyTrialV2Resolver]
    LRoute --> LTrial[轻资产试算<br/>LightTrialV2Resolver]

    HTrial --> UserConfirm[用户确认借款]
    LTrial --> UserConfirm

    UserConfirm --> HeavyOrLight{资产类型?}

    HeavyOrLight -->|重资产| HCommit[重资产提交<br/>BizFlow 27+ 节点]
    HeavyOrLight -->|轻资产| LCommit[轻资产提交<br/>BizFlow 24 节点]

    HCommit --> HAudit[风控审核]
    HAudit -->|通过| HSign[协议签署]
    HAudit -->|拒绝| Rejected([审核拒绝])
    HSign --> HLend[资方放款]
    HLend -->|成功| Success([放款成功])
    HLend -->|失败| ReRoute{可重路由?}
    ReRoute -->|是| HRoute
    ReRoute -->|否| Failed([放款失败])

    LCommit --> LCredit[授信审核]
    LCredit -->|通过| LLend[资方放款]
    LCredit -->|拒绝| Rejected
    LLend -->|成功| Success
    LLend -->|失败| Failed
```

### 重资产提交流程（BizFlow 编排）

> 详见 [current/借款确认.md](current/借款确认.md)

BizFlow Key: `PF-lendbizLendEngine_LendApply_HeavyAsset_Commit_migrate` (v14)，包含 27+ 个流程节点。

核心节点顺序：
1. 提交校验（金额/期数/卡信息校验）
2. 资方路由参数准备
3. 订单创建（调用 loan 系统）
4. 安全策略检查（反欺诈）
5. 风控审核提交（子流程）→ 等待审核结果回调
6. 协议创建与签署
7. 资方放款执行（子流程）→ 等待放款结果回调
8. 放款结果处理（成功/失败/重路由）

### 轻资产提交流程（BizFlow 编排）

BizFlow Key: `PF-lendbizLendEngine_LendApply_LightAsset_Commit_migrate` (v7)，包含 24 个流程节点。

与重资产的关键差异：
- 无协议签署节点
- 授信审核替代风控审核
- 不支持优惠券
- 独立的轮询子流程（`PF-subflow-2024-06-271719489078679` v3）

### 撮合流程

> 详见 [current/借款撮合.md](current/借款撮合.md)

```mermaid
flowchart TD
    Start([撮合请求]) --> PlanV2[经营计划获取<br/>dealSystemPlanV2]
    PlanV2 --> AmountLimit[额度范围计算<br/>matchLendPlanAmountLimit]
    AmountLimit --> RiskBlock[风险阻断检查<br/>RiskBizBlockV4Service]
    RiskBlock -->|阻断| Blocked([返回阻断结果])
    RiskBlock -->|通过| Heavy{重资产?}
    Heavy -->|是| HeavyResult([返回重资产撮合结果])
    Heavy -->|否| LightRoute[轻资产路由<br/>lightProcessV2]
    LightRoute --> LightResult([返回轻资产撮合+路由结果])
```

### 路由流程（重资产）

> 详见 [current/借款路由.md](current/借款路由.md)

核心过滤链：头寸过滤 → 客群策略 → 准入过滤 → 模型排序 → 资方选择。通过 BizFlow 编排 19 个节点（`PF-lendbiz20201104101455_migrate` v2）。

---

## 领域事件

| 事件 | 触发时机 | 携带数据 | 订阅方 |
|------|---------|---------|--------|
| loanAuditResult | 风控审核完成回调 | uid, bizSerial, 审核结果 | LendengineConsumer → BizFlow 流程恢复 |
| dockingLendResult | 资方放款结果回调 | uid, bizSerial, 放款结果 | LendengineConsumer → BizFlow 流程恢复 |
| contractSignResult | 合同签署结果回调 | uid, bizSerial, 签署结果 | LendengineConsumer → BizFlow 流程恢复 |
| equityOrderCreate | 权益订单创建 | uid, bizSerial, 权益信息 | LendengineConsumer → 创建 TLendEquity |
| bizFlowDelayPull | BizFlow 延迟拉取 | bizSerial, 流程信息 | LendengineConsumer → 流程恢复 |
| equityNotify | 权益通知结果 | bizSerial, 通知状态 | LendengineConsumer → 更新权益状态 |
| lendCostLog (Kafka) | 借款提交/试算完成 | 费用明细 JSON | 费用日志采集系统 |
| trackingEvent (Kafka) | 关键业务节点 | 埋点数据 | 数据分析平台 |

---

## 相关文档

- [系统概览](overview.md) - 核心能力、业务范围
- [技术架构](technical-architecture.md) - 事件驱动架构
- [数据关系](data-relationships.md) - 完整表结构、字段定义、数据字典
