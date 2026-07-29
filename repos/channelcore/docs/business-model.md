# 业务模型

> **维度 2.4**：领域模型、状态机、领域不变量
>
> **本文档职责**：描述领域实体、实体间关系（不含字段）、状态机、业务流程、领域事件、领域不变量
>
> **不在本文档范围**：表字段详情和数据字典 → `data-relationships.md`；技术实现模式 → `technical-architecture.md`；系统级业务规则 → `constraints.md`

---

## 核心领域模型

### 实体关系图

> 仅展示实体间关系，不含字段定义。完整表结构见 [数据关系](data-relationships.md)。

```mermaid
erDiagram
    UserMapping ||--o{ CreditApplyRecord : "申请授信"
    UserMapping ||--o{ LendRecord : "发起借款"
    UserMapping ||--o{ RepayRecord : "发起还款"
    UserMapping ||--o{ BindCardRecord : "绑定银行卡"
    UserMapping ||--o{ AccessRecord : "准入检查"
    LendRecord ||--o{ RepayRecord : "关联还款"
    LendRecord ||--o{ SettleCertRecord : "申请结清证明"
    CreditApplyRecord ||--o{ LendRecord : "授信后借款"
    CreditApplyRecord ||--o{ IDCardOcrRecord : "OCR 识别"
    LendRecord ||--|| LendTrialRecord : "借款试算"
    RepayRecord ||--|| RepayTrialRecord : "还款试算"
```

---

## 核心实体

### UserMapping（用户映射）

**定义**：渠道用户与内部用户的映射关系，是所有渠道业务的基础

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| channel | String | 渠道标识 |
| cuid | String | 渠道用户 ID |
| uid | String | 内部用户 ID |
| idNoMd5 | String | 身份证 MD5 |
| mobileMd5 | String | 手机号 MD5 |

**领域不变量**：
- 同一渠道下 cuid 与 uid 的映射关系唯一
- 用户标识优先级：cuid > channelCreditSerial > channelLendSerial

---

### CreditApplyRecord（授信申请记录）

**定义**：记录渠道用户的授信申请及审批结果

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| channel | String | 渠道标识 |
| requestSerial | String | 渠道申请流水号 |
| uid | String | 内部用户 ID |
| creditStatus | String | 授信状态 |
| lawId | String | 关联法律主体 |

**领域不变量**：
- 已通过授信（ACCEPTED + ACTIVE）的用户不可重复申请
- 拒绝后存在冷却期（nextApplyTimeAfterReject 配置）
- 创建：渠道提交授信申请
- 更新：风控审批结果回调
- 终态：ACCEPTED（通过）/ DENIED（拒绝）

---

### LendRecord（借款记录）

**定义**：记录渠道用户的借款申请及放款结果

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| channel | String | 渠道标识 |
| lendSerial | String | 渠道借款流水号 |
| loanId | String | 内部借款 ID |
| uid | String | 内部用户 ID |
| orderNo | String | 订单号 |
| status | String | 借款状态 |

**领域不变量**：
- 用户无进行中借款时才可发起新借款
- 借款金额必须在配置的 minLoanAmount ~ maxLoanAmount 范围内
- 借款期数必须在 supportStageList 与风控支持期数的交集内
- 创建：借款提交成功
- 更新：放款结果回调
- 终态：SUCCESS（放款成功）/ FAIL（放款失败）

---

### RepayRecord（还款记录）

**定义**：记录渠道用户的还款申请及扣款结果

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| channel | String | 渠道标识 |
| repaySerial | String | 渠道还款流水号 |
| lendId | String | 关联借款 ID |
| status | String | 还款状态 |

**领域不变量**：
- 关联的借款订单必须处于 LENDING 状态
- 同一笔借款的还款需幂等（by repaySerial）
- 创建：还款提交
- 更新：扣款结果回调
- 终态：SUCCESS / FAILED / PART_SUCCESS

---

### BindCardRecord（绑卡记录）

**定义**：记录渠道用户的银行卡绑定操作

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| channel | String | 渠道标识 |
| channelBindCardSerial | String | 渠道绑卡流水号 |
| status | String | 绑卡状态 |

**领域不变量**：
- 绑卡流水号幂等
- 绑卡需经历申请 → 验证码确认两阶段
- 创建：绑卡申请
- 更新：绑卡确认（验证码）
- 终态：S（成功）/ F（失败）

---

### AccessRecord（准入记录）

**定义**：记录渠道用户的准入撞库检查结果

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| channel | String | 渠道标识 |
| channelAccessSerial | String | 渠道准入流水号 |
| idNoMd5 | String | 身份证 MD5 |
| mobileMd5 | String | 手机号 MD5 |

**领域不变量**：
- 准入流水号幂等
- 三选一查询条件：idNoMd5 OR mobileMd5 OR nameIdNoMd5

---

### SettleCertRecord（结清证明记录）

**定义**：记录渠道用户的结清证明申请

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| channel | String | 渠道标识 |
| requestSerial | String | 申请流水号 |
| loanId | String | 关联借款 ID |
| status | String | 证明状态 |

**领域不变量**：
- 关联的借款订单必须已结清（PAY_OFF）
- 资金方不在不支持结清证明列表中
- 创建：结清证明申请
- 终态：ISSUED（已出具）/ ISSUING（出具中）

---

## 状态机

### 授信申请状态流转

```mermaid
stateDiagram-v2
    [*] --> INIT: 提交申请
    INIT --> PROCESSING: 提交到申请中心
    PROCESSING --> ACCEPTED: 审批通过
    PROCESSING --> DENIED: 审批拒绝
    ACCEPTED --> [*]
    DENIED --> [*]
```

### 状态定义

| 状态 | 值 | 说明 | 是否终态 |
|------|------|------|---------|
| INIT | INIT | 初始化 | 否 |
| PROCESSING | PROCESSING | 审批中 | 否 |
| ACCEPTED | ACCEPTED | 审批通过 | 是 |
| DENIED | DENIED | 审批拒绝 | 是 |

### 借款状态流转

```mermaid
stateDiagram-v2
    [*] --> P: 借款提交
    P --> S: 放款成功
    P --> F: 放款失败
    S --> [*]
    F --> [*]
```

| 状态 | 值 | 说明 | 是否终态 |
|------|------|------|---------|
| 处理中 | P | 借款处理中 | 否 |
| 成功 | S | 放款成功 | 是 |
| 失败 | F | 放款失败 | 是 |

### 还款状态流转

```mermaid
stateDiagram-v2
    [*] --> INIT: 还款提交
    INIT --> PROCESSING: 扣款发起
    INIT --> SUBMIT_FAILED: 提交失败
    PROCESSING --> SUCCESS: 扣款成功
    PROCESSING --> FAILED: 扣款失败
    PROCESSING --> PART_SUCCESS: 部分成功
    SUCCESS --> [*]
    FAILED --> [*]
    PART_SUCCESS --> [*]
    SUBMIT_FAILED --> [*]
```

| 状态 | 值 | 说明 | 是否终态 |
|------|------|------|---------|
| 初始化 | INIT | 初始状态 | 否 |
| 提交失败 | SUBMIT_FAILED | 提交扣款失败 | 是 |
| 处理中 | PROCESSING | 扣款处理中 | 否 |
| 成功 | SUCCESS | 扣款成功 | 是 |
| 失败 | FAILED | 扣款失败 | 是 |
| 部分成功 | PART_SUCCESS | 部分扣款成功 | 是 |

### 绑卡状态流转

```mermaid
stateDiagram-v2
    [*] --> P: 绑卡申请
    P --> S: 验证码确认成功
    P --> F: 绑卡失败
    S --> [*]
    F --> [*]
```

| 状态 | 值 | 说明 | 是否终态 |
|------|------|------|---------|
| 处理中 | P | 绑卡处理中（等待验证码） | 否 |
| 成功 | S | 绑卡成功 | 是 |
| 失败 | F | 绑卡失败 | 是 |

### 风控账户状态

| 状态 | 值 | 说明 |
|------|------|------|
| 正常 | ACTIVE | 账户正常 |
| 逾期 | OVERDUE | 存在逾期 |
| 冻结 | FROZEN | 账户被冻结 |
| 关闭 | CLOSED | 账户已关闭 |

---

## 业务流程

### 授信申请流程

详见 [current/授信.md](current/授信.md)

核心步骤：数据校验 → 准入检查（冷却期/重复申请/黑名单） → 影像处理（下载/OCR/实名认证） → 提交到申请中心 → 异步等待结果

### 借款提交流程

详见 [current/借款.md](current/借款.md)

核心步骤：前置校验（用户状态/额度/金额/期数） → 试算（路由资金方/费率计算） → BizFlow 编排（试算 → 校验 → 绑卡 → 申请 → 保存）

### 还款提交流程

详见 [current/还款.md](current/还款.md)

核心步骤：订单查询 → 试算（金额计算） → BizFlow 编排（试算 → 校验 → 绑卡 → 提交）

### 绑卡流程

详见 [current/绑卡.md](current/绑卡.md)

核心步骤：场景检测（BIND_CARD/LEND/REPAY） → 绑卡申请 → 验证码暂停 → 验证码确认 → 绑卡完成

### 准入撞库流程

详见 [current/撞库.md](current/撞库.md)

核心步骤：接收查询条件（idNoMd5/mobileMd5/nameIdNoMd5） → BizFlow 准入规则校验 → 返回结果

---

## 领域事件

| 事件 | 触发时机 | 携带数据 | 订阅方 |
|------|---------|---------|--------|
| 授信结果 | 风控审批完成 | 授信状态、额度信息 | CreditResultConsumer → 通知渠道方 |
| 借款结果 | 放款完成/失败 | 借款状态、放款信息 | LendResultConsumer → 通知渠道方 |
| 还款结果 | 扣款完成/失败 | 还款状态、扣款金额 | RepayResultConsumer → 通知渠道方 |
| 额度变更 | 风控调整额度 | 新额度信息 | RiskAccountCreditLimitChangeConsumer → 同步渠道 |
| 管制码变更 | 风控调整管制码 | 管制码信息 | RiskAccountBlockCodeChangeConsumer → 同步渠道 |
| 账户过期 | 风控账户过期 | 账户状态 | RiskAccountExpireConsumer → 同步渠道 |
| 用户销户 | 用户主动销户 | 用户信息 | UserClosedConsumer → 同步渠道 |
| 担保审批 | 担保风控完成 | 审批结果 | GuaranteeRiskAuditConsumer → 同步渠道 |

---

## 相关文档

- [系统概览](overview.md) - 核心能力、业务范围
- [技术架构](technical-architecture.md) - 事件驱动架构
- [数据关系](data-relationships.md) - 完整表结构、字段定义、数据字典