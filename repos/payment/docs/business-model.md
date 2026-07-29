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
    PaymentTrans ||--o{ TransLog : "包含交易流水"
    PaymentTrans ||--o{ TransShareLog : "包含分账信息"
    PaymentTrans ||--|| PaymentContractInfo : "关联签约信息"
    SignContractNoLog ||--|| PaymentContractInfo : "协议签约记录"
    SignLog ||--|| PaymentContractInfo : "非协议签约记录"
    ValidationLog ||--|| PaymentContractInfo : "验卡关联签约"
    MerchantId ||--|| PayChannel : "商户号关联渠道"
    BpmTrans ||--|| MerchantId : "审批关联商户号"
    AccountTransInfo ||--|| Account : "交易明细属于账户"
    AccountBalanceSnapshot ||--|| Account : "余额快照属于账户"
    ReconciliationLog ||--|| TransLog : "对账关联流水"
```

---

## 核心实体

### 支付交易单（PaymentTrans）

**定义**：支付系统核心实体，代表一笔支付交易（代扣/代付/退款），承载完整的支付生命周期。

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| orderNo | String | 支付订单号 |
| bizSerial | String | 业务流水号（上游传入） |
| uid | Long | 用户 ID |
| cardNo | String | 银行卡号 |
| amount | BigDecimal | 交易金额（单位：分） |
| result | String | 交易结果 |
| transType | String | 交易类型（代扣/代付/退款） |
| thirdPartyChannel | String | 三方支付渠道 |
| thirdPartyMerchId | String | 三方商户号 |

**领域不变量**：
- 交易金额必须大于 0
- 已成功的交易不可重复扣款
- 退款金额不能超过原交易金额
- 原交易必须成功才能发起退款

---

### 交易流水（TransLog）

**定义**：记录每次支付渠道调用的详细流水，一笔 PaymentTrans 可能因渠道切换产生多条 TransLog。

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| orderNo | String | 关联支付订单号 |
| code | String | 渠道返回业务码 |
| hbCode | String | 还呗内部码（如 106030001 = 成功） |
| thirdPartyCode | String | 渠道方返回码 |
| transResultStatus | String | 交易结果：SUCCESS/FAILED/UNKNOWN |

**领域不变量**：
- transResultStatus 为终态后不可变更
- 同一笔订单的流水按时间顺序记录

---

### 签约信息（PaymentContractInfo）

**定义**：记录用户与支付渠道的签约关系（协议支付签约），是代扣的前置条件。

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| uid | Long | 用户 ID |
| cardNo | String | 银行卡号 |
| contractNo | String | 签约协议号 |
| channel | String | 签约渠道 |

**领域不变量**：
- 同一用户 + 同一卡号 + 同一渠道最多一条有效签约
- 手机号变更后需重新签约（受 `SIGN_CONTRTACT_REPEAT_CHANGE_MOBILE` 配置控制）

---

### 商户号配置（MerchantId）

**定义**：支付渠道的商户号配置，包含商户密钥、证书等敏感信息。

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| merchantId | String | 商户号 |
| payChannel | String | 支付渠道 |
| merchantSubject | String | 商户主体 |
| merchantConfig | String | 商户配置（加密存储） |
| enabled | Boolean | 是否启用 |
| edition | Integer | 版本号 |

**领域不变量**：
- 商户配置变更需走 BPM 审批流程（受 `paymentSwitchConfig.getBpmSwitch()` 控制）
- 同一商户号不允许并发存在多个未完成的 BPM 流程

---

## 状态机

### 交易结果状态流转

```mermaid
stateDiagram-v2
    [*] --> INIT: 创建交易
    INIT --> PROCESSING: 发起支付
    PROCESSING --> SUCCESS: 支付成功
    PROCESSING --> FAILED: 支付失败
    PROCESSING --> UNKNOWN: 状态未知
    UNKNOWN --> SUCCESS: 查询确认成功
    UNKNOWN --> FAILED: 查询确认失败
    SUCCESS --> [*]
    FAILED --> [*]
```

### 状态定义

| 状态 | 值 | 说明 | 是否终态 |
|------|------|------|---------|
| INIT | INIT | 交易初始化 | 否 |
| PROCESSING | PROCESSING | 处理中 | 否 |
| SUCCESS | SUCCESS | 交易成功 | 是 |
| FAILED | FAILED | 交易失败 | 是 |
| UNKNOWN | UNKNOWN | 状态未知（需查询确认） | 否 |

### 状态流转规则

**PROCESSING → SUCCESS**：
- 前置条件：渠道返回成功响应
- 触发事件：支付回调 / 主动查询
- 后置操作：更新交易结果、发送成功通知

**PROCESSING → UNKNOWN**：
- 前置条件：渠道超时或返回不确定结果
- 触发事件：渠道调用超时
- 后置操作：创建异步查询任务，定时轮询确认

---

## 业务流程

### 用户支付（代扣）流程

> 详见 [current/代扣.md](current/代扣.md)

```mermaid
flowchart TD
    Start([用户发起支付]) --> Validate[参数校验]
    Validate --> CheckSign{检查签约状态}
    CheckSign -->|已签约| RouteChannel[决策流路由选择渠道]
    CheckSign -->|未签约| SignFirst[提示先签约]
    RouteChannel --> CreateOrder[创建支付订单]
    CreateOrder --> CallChannel[调用支付渠道]
    CallChannel --> CheckResult{渠道响应}
    CheckResult -->|成功| Success[交易成功]
    CheckResult -->|失败| TryNext{渠道轮询?}
    CheckResult -->|未知| AsyncQuery[异步查询]
    TryNext -->|有下一渠道| RouteChannel
    TryNext -->|无可用渠道| Fail[交易失败]
    AsyncQuery --> FinalResult{查询结果}
    FinalResult -->|成功| Success
    FinalResult -->|失败| Fail
```

### 商户支付（代付）流程

> 详见 [current/代付.md](current/代付.md)

```mermaid
flowchart TD
    Start([发起代付]) --> Validate[参数校验]
    Validate --> CheckBPM{BPM审批开关?}
    CheckBPM -->|开启| BPMFlow[提交BPM审批]
    CheckBPM -->|关闭| DirectPay[直接代付]
    BPMFlow --> Approved{审批结果}
    Approved -->|通过| DirectPay
    Approved -->|拒绝| Reject[代付拒绝]
    DirectPay --> CallChannel[调用支付渠道]
    CallChannel --> Result[返回代付结果]
```

### 签约（绑卡）流程

> 详见 [current/签约管理.md](current/签约管理.md)

```mermaid
flowchart TD
    Start([发起绑卡]) --> PreBind[预绑卡 - 发送短信验证码]
    PreBind --> UserConfirm[用户输入验证码]
    UserConfirm --> ConfirmBind[确认绑卡]
    ConfirmBind --> SaveContract[保存签约记录]
    SaveContract --> Done([绑卡完成])
```

### 退款流程

> 详见 [current/退款.md](current/退款.md)

```mermaid
flowchart TD
    Start([发起退款]) --> Validate[参数校验]
    Validate --> CheckOrig{原交易状态?}
    CheckOrig -->|成功| CheckAmt{退款金额校验}
    CheckOrig -->|非成功| Reject[拒绝退款]
    CheckAmt -->|合法| CallRefund[调用渠道退款]
    CheckAmt -->|超额| Reject
    CallRefund --> Result[返回退款结果]
```

---

## 领域事件

| 事件 | 触发时机 | 携带数据 | 订阅方 |
|------|---------|---------|--------|
| 支付成功通知 | 交易状态变为 SUCCESS | orderNo, amount, channel | 上游业务系统（通过回调） |
| 支付失败通知 | 交易状态变为 FAILED | orderNo, errorCode, errorMsg | 上游业务系统（通过回调） |
| 代付完成通知 | 代付交易完成 | orderNo, amount, result | 上游业务系统（通过回调） |
| 退款完成通知 | 退款交易完成 | orderNo, refundAmount, result | 上游业务系统（通过回调） |

---

## 配置驱动的业务分支

> 以下业务分支由 `@AppConf` 动态配置控制，详细配置值见各功能文档。

| 配置项 | 影响的业务流程 | 说明 |
|--------|-------------|------|
| paymentSwitchConfig.getBpmSwitch() | 代付/商户号变更 | 控制是否走 BPM 审批 |
| channelRouterConfig.contractSign | 代扣渠道路由 | 决策流兜底渠道配置 |
| channelPollingConfig.contractSign | 代扣渠道轮询 | 最大重试次数、不支持重试的错误码 |
| SIGN_CONTRACT_SEARCH_SUCCESS_SIGN_CONTRACT_GRAY_UID | 签约查询 | 灰度控制是否从 sign_contract 表查询 |
| SIGN_CONTRTACT_REPEAT_CHANGE_MOBILE | 签约管理 | 手机号变更后是否允许重签约 |

---

## 相关文档

- [系统概览](overview.md) - 核心能力、业务范围
- [技术架构](technical-architecture.md) - 事件驱动架构
- [数据关系](data-relationships.md) - 完整表结构、字段定义、数据字典
