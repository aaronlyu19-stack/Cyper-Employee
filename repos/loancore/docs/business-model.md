# 业务模型

> **维度 2.4**：领域实体关系、状态机、业务流程、领域不变量
>
> **本文档职责**：描述"业务怎么运行的"——领域实体关系（不含字段）、状态机、业务流程、与实体状态直接相关的约束
>
> **不在本文档范围**：表字段定义 → `data-relationships.md`；系统级业务规则 → `constraints.md`

---

## 核心领域模型

### 实体关系图

```mermaid
erDiagram
    account ||--o{ cls_loan : "包含"
    cls_loan ||--o{ cls_term : "包含"
    cls_loan ||--o{ cls_order : "关联"
    cls_loan ||--o{ cls_loan_log : "记录"
    cls_loan ||--|| cls_loan_reg : "登记"
    cls_loan ||--|| cls_loan_ext : "扩展"
    cls_loan ||--|| cls_loan_def : "定义"
    cls_loan ||--o{ cls_loan_tag : "打标"
    cls_loan ||--o{ cls_sub_loan : "拆分"
    cls_term ||--o{ cls_term_log : "记录"
    cls_term ||--|| cls_term_ext : "扩展"
    cls_term ||--o{ cls_term_tag : "打标"
    cls_sub_loan ||--o{ cls_sub_term : "包含"

    account {
        bigint id PK
        string uid
        string status
    }
    cls_loan {
        bigint id PK
        string uid
        string loanStatus
        int termNo
        decimal amount
        decimal rate
    }
    cls_term {
        bigint id PK
        bigint loanId FK
        int termNo
        string termStatus
        date pmtDueDate
        decimal amount
    }
    cls_order {
        bigint id PK
        bigint loanId FK
        string orderStatus
        decimal amount
    }
    cls_loan_reg {
        bigint id PK
        bigint loanId FK
        string regStatus
    }
    cls_sub_loan {
        bigint id PK
        bigint loanId FK
        string subLoanStatus
    }
```

---

## 核心实体

### 信贷账户（account）

**定义**：客户在 loancore 中的信贷账户，一个客户一个账户

**账户状态（AccountStatus）**：

| 状态 | 值 | 说明 |
|------|------|------|
| 正常 | N | 可正常使用 |
| 冻结 | F | 冻结中 |
| 失效 | I | 已失效 |
| 注销 | C | 已注销 |

---

### 借据（cls_loan）

**定义**：一笔贷款的核心记录，承载借款全生命周期

**生命周期**：
- 创建：借款提交（SetupWithdraw / LendIncome）
- 更新：还款入账（RepayIncome）、日切（DailyCutting）、退款（Refund）
- 结清：所有期供还清 → 状态变为 S

---

### 期供（cls_term）

**定义**：借据的每期还款计划，一笔借据有 N 期期供

---

### 支付订单（cls_order）

**定义**：放款/还款的支付流水记录

**订单状态（OrderStatus）**：

| 状态 | 值 | 说明 | 终态 |
|------|------|------|------|
| 支付中 | J | 处理中 | 否 |
| 已支付 | S | 支付成功 | 是 |
| 支付失败 | F | 支付失败 | 是 |

---

## 状态机

### 借据状态流转（LoanStatus）

```mermaid
stateDiagram-v2
    [*] --> N: 放款成功
    N --> O: 逾期（日切触发）
    N --> S: 正常结清
    N --> R: 撤单退汇
    N --> I: 补息退汇
    O --> N: 逾期还清（回归正常）
    O --> S: 逾期后结清
    O --> W: 核销
    O --> E: 资金出让
    O --> A: 退货结清
    S --> [*]
    R --> [*]
    I --> [*]
    W --> [*]
    E --> [*]
    A --> [*]
```

**状态定义**：

| 状态 | 值 | 说明 | 是否逾期 | 是否终态 |
|------|------|------|---------|---------|
| 正常 | N | 放款后正常状态 | 否 | 否 |
| 已逾期 | O | 超过还款日未还 | 是 | 否 |
| 已核销 | W | 坏账核销 | 是 | 否 |
| 已结清 | S | 所有期供结清 | 否 | 是 |
| 撤单退汇 | R | 放款撤销 | 否 | 是 |
| 补息退汇 | I | 补息后退汇 | 否 | 是 |
| 资金已出让 | E | 资金转让 | 是 | 是 |
| 退货结清 | A | 退货处理 | 是 | 是 |

### 期供状态流转（TermStatus）

```mermaid
stateDiagram-v2
    [*] --> U: 创建期供
    U --> X: 提前还款（未到期还清）
    U --> O: 逾期（超过 pmtDueDate）
    U --> S: 到期正常还清
    U --> R: 退汇
    O --> S: 逾期后还清
    O --> A: 退货结清
    X --> [*]
    S --> [*]
    R --> [*]
    A --> [*]
```

**状态定义**：

| 状态 | 值 | 说明 | 是否逾期 | 是否出账 | 是否终态 |
|------|------|------|---------|---------|---------|
| 未到期 | U | 还未到还款日 | 否 | 否 | 否 |
| 未到期还款 | X | 提前还清 | 否 | 是 | 否 |
| 已逾期 | O | 超过还款日未还 | 是 | 是 | 否 |
| 已还款 | S | 正常结清 | 否 | 是 | 是 |
| 已退汇 | R | 退汇处理 | 否 | 是 | 是 |
| 退货结清 | A | 退货处理 | 否 | 是 | 是 |

### 借据登记状态（LoanRegStatus）

| 状态 | 值 | 说明 |
|------|------|------|
| 执行中 | P | 正在处理 |
| 已完成 | S | 处理成功 |
| 失败待重提 | F | 处理失败 |

---

## 核心业务流程

### 借款入账流程

```mermaid
flowchart TD
    Start([lendengine 发起借款]) --> Setup[SetupWithdraw<br/>开户放款设置]
    Setup --> CreateLoan[创建借据 cls_loan]
    CreateLoan --> CreateTerms[生成还款计划 cls_term]
    CreateTerms --> CreateOrder[创建支付订单 cls_order]
    CreateOrder --> WaitPay[等待支付回调]
    WaitPay --> PPSyn[PpsyncContoller<br/>放款支付回调]
    PPSyn --> UpdateStatus{支付结果}
    UpdateStatus -->|成功| LoanN[借据状态 → N 正常]
    UpdateStatus -->|失败| LoanFail[订单状态 → F 失败]
    LoanN --> End([完成])
    LoanFail --> End
```

### 还款入账流程

```mermaid
flowchart TD
    Start([repayengine 发起还款]) --> Lock[TfmRepayPlans<br/>还款锁单]
    Lock --> CalcFee[计算应还金额]
    CalcFee --> Income[RepayController<br/>还款入账]
    Income --> UpdateTerm[更新期供状态]
    UpdateTerm --> CheckAll{所有期供结清?}
    CheckAll -->|是| LoanS[借据状态 → S 结清]
    CheckAll -->|否| KeepN[借据保持当前状态]
    LoanS --> End([完成])
    KeepN --> End
```

### 日切流程

```mermaid
flowchart TD
    Start([定时触发]) --> DailyCut[DailyCuttingJob]
    DailyCut --> CheckTerms[检查所有未结清期供]
    CheckTerms --> OverdueCheck{pmtDueDate < 当前日期?}
    OverdueCheck -->|是| MarkOverdue[期供状态 → O 逾期]
    OverdueCheck -->|否| Skip[跳过]
    MarkOverdue --> UpdateLoan[借据状态 → O 逾期]
    UpdateLoan --> CalcDays[计算逾期天数]
    CalcDays --> End([完成])
    Skip --> End
```

---

## 领域不变量

| 不变量 | 描述 | 强制位置 |
|--------|------|---------|
| **可还款状态** | 仅 N（正常）、O（逾期）、T（终止）可发起还款 | `LoanStatus.canRepayStatus()` |
| **终态写保护** | `isEnd = true` 的借据禁止任何写操作 | `TagManager`, `LoanManager`, `RepayManager`, `StmtManager` |
| **归档写保护** | 已归档期供禁止写操作 | `ClsTermArchContext` |
| **并发变更互斥** | 存在未完成 LoanReg 时拒绝新变更 | `LoanManager.checkJourneyLoanReg(billNo)` |
| **日切排除范围** | 日切不处理 `bank = 'FOCUS_LOAN'` 的借据 | `CutDayPrepareDataProvider` |

---

## 领域事件

| 事件/消息 | 触发时机 | 说明 |
|---------|---------|------|
| cls_loan_event | 借据状态变更 | 记录在 cls_loan_event 表（3.57 亿条） |
| cls_loan_log | 借据操作日志 | 每次借据变更记录日志 |
| cls_term_log | 期供操作日志 | 每次期供变更记录日志 |
| cls_message_rec | 消息记录 | 内部消息通知记录 |

---

## 相关文档

- [系统概览](overview.md) - 核心能力、业务范围
- [技术架构](technical-architecture.md) - 事件驱动架构
- [数据关系](data-relationships.md) - 数据库表结构
