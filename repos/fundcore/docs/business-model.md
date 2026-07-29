# fundcore 业务模型

## 核心领域模型

```mermaid
erDiagram
    StageOrder ||--o{ RepayPlan : "has"
    StageOrder ||--o{ StagePlan : "has"
    StageOrder ||--o{ TransLog : "has"
    StageOrder ||--o{ RepayDetailLog : "has"
    StageOrder ||--o{ ClearingLog : "generates"
    StageOrder ||--o| SettleCert : "applies-for"
    StageOrder ||--o{ CertIssueDetails : "has"
    StageOrder ||--o| PostLoanStatus : "tracks"
    StageOrder ||--o{ WorkOrderInfo : "creates"

    StageOrder {
        String stageOrderNo PK
        String loanReceiptNo
        String uid
        Integer amount
        String fund
        String hbStatus
        String fundStatus
        String planSyncStat
        String bizSerial
        String reconState
    }

    RepayPlan {
        Long id PK
        String stageOrderNo FK
        Integer stageNo
        Integer totalStage
        Date agreedRepayDate
        Date latestRepayDate
        Integer origDuePrincipal
        Integer origDueInterest
        String repayMode
    }

    TransLog {
        Long id PK
        String transSerial
        String bizSerial
        String stageOrderNo FK
        String transType
        String result
        Integer amount
    }
```

## 核心实体

### StageOrder（借款订单）

平台侧分期借款订单，一笔贷款对应一条 StageOrder，是资金核心的主业务实体。

| 字段 | 类型 | 业务含义 |
|------|------|---------|
| stageOrderNo | String | 订单号（唯一标识） |
| loanReceiptNo | String | 借据号（loancore 侧） |
| uid | String | 用户 UID |
| amount | Integer | 借款金额（分） |
| fund | String | 资方标识（对应动态数据源路由的 bank） |
| hbStatus | String | 平台侧状态 |
| fundStatus | String | 资方侧状态 |
| planSyncStat | String | 还款计划同步状态 |
| reconState | String | 对账状态 |
| assetId | String | 信托资产 ID |

### RepayPlan（还款计划）

每期还款计划，一条 StageOrder 对应 N 条 RepayPlan（N = 分期数）。

| 字段 | 类型 | 业务含义 |
|------|------|---------|
| stageNo | Integer | 期次 |
| totalStage | Integer | 总期数 |
| agreedRepayDate | Date | 约定还款日 |
| latestRepayDate | Date | 最晚还款日（含宽限期） |
| origDuePrincipal | Integer | 应还本金（分） |
| origDueInterest | Integer | 应还利息（分） |
| repayMode | String | 还款模式 |
| hbRepaidTime | Date | 平台侧还款时间 |
| fundRepaidTime | Date | 资方侧还款时间 |

### TransLog（交易日志）

记录所有资金交易请求及结果，用于幂等控制和对账。

| 字段 | 类型 | 业务含义 |
|------|------|---------|
| transSerial | String | 平台流水号 |
| bizSerial | String | 业务流水号（资方返回） |
| transType | String | 交易类型（TransType 枚举） |
| result | String | 交易结果（SUCCESS/FAIL/UNKNOWN） |
| amount | Integer | 交易金额（分） |

## 状态机

### 订单状态（OrderStatusExEnum）

```mermaid
stateDiagram-v2
    [*] --> CREATED : 放款申请创建
    CREATED --> LENDING : 放款成功（资方确认）
    CREATED --> FAILED : 放款失败
    CREATED --> UNKNOWN : 结果未知
    LENDING --> PAY_OFF : 全部还清
    LENDING --> FAILED_WITHDRAW : 提现失败
    UNKNOWN --> LENDING : 补单成功
    UNKNOWN --> FAILED : 确认失败
```

| 状态 | 含义 |
|------|------|
| CREATED | 已创建，放款申请待处理 |
| LENDING | 已放款，进入还款周期 |
| FAILED | 放款失败 |
| UNKNOWN | 交易结果未知（等待对账） |
| PAY_OFF | 结清 |
| FAILED_WITHDRAW | 提现失败 |

### 交易类型（TransType）

| 类型 | 场景 |
|------|------|
| LEND | 放款 |
| DEDUCT | 代扣还款 |
| REPAY | 主动还款 |
| PART_REPAY | 部分还款 |
| REPAY_ALL | 全额还款 |
| INCOME | 入账（资方回调） |
| USER_PAY | 用户支付 |
| MERCHANT_PAY | 商户支付 |
| OFFLINE_REPAY | 线下还款 |
| REFUND | 退款 |
| REFUND_PART / REFUND_ALL | 部分/全额退款 |
| BATCH_DEDUCT | 资方批扣 |
| SYNC_REPAY | 同步还款 |
| BUY_BACK | 回购 |
| CREDIT_ADMISSION | 撞库（授信准入） |
| DEBT_REPAY | 代偿还款 |
| DERATE_REPAY | 减免后还款 |

## 业务流程

### 放款全流程

```mermaid
sequenceDiagram
    participant APP as 贷款 APP
    participant FC as fundcore
    participant FW as fundwall
    participant Bank as 资方

    APP->>FC: POST /lend（bank, stageOrderNo, uid...）
    FC->>FC: AOP 路由数据源（bank 字段）
    FC->>FC: 前置校验（协议签约、额度等）
    FC->>FW: 发起资金网关请求
    FW->>Bank: 调用资方放款接口
    Bank-->>FW: 放款结果（SUCCESS/FAIL）
    FW-->>FC: 网关回调（/fundGwCallback）
    FC->>FC: 更新 StageOrder 状态
    FC-->>APP: 返回放款结果
```

### 还款试算 + 提交流程

```mermaid
flowchart TD
    A[POST /repayTrial] --> B{benefit 分账?}
    B -->|是| C[benefit 分账逻辑]
    B -->|否| D{权益还款?}
    D -->|是| E[权益还款试算]
    D -->|否| F[repayTrialServiceFactory 路由]
    F --> G[资方特定试算实现]
    C & E & G --> H[返回分账明细]

    I[POST /repay] --> J[幂等校验 bizSerial]
    J --> K{已处理?}
    K -->|是| L[返回已有结果]
    K -->|否| M[分布式锁 stageOrderNo]
    M --> N[调用 payment-feignclient 发起支付]
    N --> O[记录 TransLog]
    O --> P[返回结果]
```

### 入账通知流程

```mermaid
flowchart TD
    A[POST /incomeNotify] --> B{type=REFUND?}
    B -->|是| C[退货流程]
    B -->|否| D[incomeNotifyServiceFactory 路由]
    D --> E[资方特定入账处理]
    E --> F[更新 RepayPlan 状态]
    F --> G[触发 BizFlow 异步后续流程]
```

## 业务规则

| 规则 | 说明 |
|------|------|
| bank 字段必填 | 所有接口请求 `bank` 字段必填，否则数据源路由失败 |
| 还款幂等 | 通过 `bizSerial` + 状态机防止重复还款处理 |
| 批量入账中断 | `/incomeNotifyList` 遇到单条异常立即中断，不保证部分成功 |
| 分布式锁还款 | 核心还款流程加分布式锁，防止并发重复处理 |
| 试算优先级 | commonRepayTrial：benefit 分账 → 权益还款 → 资方特定 |
| Job 参数格式 | 所有定时任务参数前缀 `bank,`（无其他参数时省略 `,`） |

## 领域事件

| 事件触发点 | MQ 配置 | 说明 |
|-----------|---------|------|
| 放款结果回调 | 各银行独立 MQ XML | 资方放款结果异步通知 |
| 入账结果通知 | `incomeNotify` 接口接收 | 资方还款入账回调 |
| 文件网关回调 | `fileGwCallback` 接口接收 | 文件处理结果通知 |
