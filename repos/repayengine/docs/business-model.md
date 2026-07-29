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
    RepayApply ||--o{ RepaymentBill : "包含"
    RepayApply ||--o{ RepayApplyPayItem : "支付项"
    RepayApply ||--o{ RepayApplyStagePlanItem : "分期项"
    RepayApply ||--o| RepayTrialBill : "试算记录"
    RepaymentBill ||--o{ DeductBill : "拆分扣款"
    RepaymentBill ||--o{ RepaymentIncomeBill : "入账记录"
    RepaymentBill ||--o{ RebateBill : "优惠返现"
    RepaymentBill ||--o{ RefundBill : "结清退款"
    RepaymentBill ||--o{ ClearingBill : "清算记录"
    DeductBill ||--o| RepaymentIncomeBill : "关联入账"
```

---

## 核心实体

### RepayApply（还款申请）

**定义**：还款业务的聚合根，记录一次还款请求的完整生命周期，关联所有还款单据

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| repayApplyNo | String | 还款申请号（业务唯一标识） |
| uid | String | 用户 ID |
| bizSerial | String | 业务流水号（幂等键） |
| repayType | String | 还款类型（BY_STAGE_PLAN 分期制 / BY_AMOUNT 账期制） |
| repayStatus | String | 还款状态（RepayStatus 枚举） |
| repayWay | String | 还款方式（AUTO_DEDUCT / MANUAL_REPAY / MANUAL_DEDUCT / AO_OFFLINE） |
| repayAmount | Integer | 应还款金额（分） |
| repaySuccessAmount | Integer | 还款成功金额（分） |
| repayFailureAmount | Integer | 还款失败金额（分） |
| repayLockSerial | String | 还款锁定流水号 |
| edtion | Integer | 乐观锁版本号 |

**领域不变量**（与实体状态直接相关的约束）：
- 同一 bizSerial 不可重复提交还款申请（幂等控制）
- 分期制与账期制不允许混合还款
- 灵活还款仅支持单笔订单

> 系统级业务规则（金额上限、频次限制、合规要求等）见 [约束](constraints.md#业务规则)

**生命周期**：
- 创建：用户发起还款请求（Controller / MQ Consumer / RPC）
- 更新：BizFlow 流程编排推进各阶段（试算 → 拆单 → 扣款 → 入账）
- 终态：所有扣款单处理完成后，汇总为 SUCCESS / PART_SUCCESS / FAILURE

---

### DeductBill（扣款单）

**定义**：还款单拆分出的扣款执行单元，按支付工具维度拆分，记录单次扣款的状态和金额

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| deductBillNo | String | 扣款单号（唯一标识） |
| repayApplyNo | String | 还款申请号（外键） |
| repaymentBillNo | String | 还款单号（外键） |
| deductBillType | String | 扣款单类型 |
| payType | String | 支付工具类型（PayType 枚举，19 种） |
| payChannel | String | 支付渠道 |
| deductAmount | Integer | 应扣款金额（分） |
| realDeductAmount | Integer | 实际扣款金额（分） |
| deductStatus | String | 扣款状态（DeductStatus 枚举） |
| deductSeqNo | Integer | 扣款序列号（多扣款单按序执行） |
| edtion | Integer | 乐观锁版本号 |

**领域不变量**：
- 扣款单状态流转必须按 INIT → PRE_DEDUCT → DEDUCTING → 终态 顺序推进
- 扣款完成后才可触发入账，入账完成后才可标记为 RECORD_SUCCESS / RECORD_FAILED

**生命周期**：
- 创建：BizFlow 拆扣款单节点根据支付工具和还款模式策略拆分
- 更新：Performer 执行扣款 → 接收扣款结果（MQ / 查询）→ 触发入账
- 终态：DEDUCT_FAILED / RECORD_SUCCESS / RECORD_FAILED / ABORTED

---

### RepaymentBill（还款单）

**定义**：按还款维度组织的还款执行单元，一个还款申请可拆分为多个还款单

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| repaymentBillNo | String | 还款单号（唯一标识） |
| repayApplyNo | String | 还款申请号（外键） |
| repaymentBillType | String | 还款单类型 |
| repayAmount | Integer | 还款金额（分） |
| leftDeductAmount | Integer | 剩余可扣款金额（分） |
| repayStatus | String | 还款状态（RepayStatus 枚举） |
| repayBySeq | Boolean | 是否按序列还款 |
| edtion | Integer | 乐观锁版本号 |

**领域不变量**：
- 还款单状态由其下属所有扣款单状态汇总决定
- leftDeductAmount 随扣款进度递减，不可为负

**生命周期**：
- 创建：BizFlow 拆还款单节点
- 更新：扣款单状态变化时同步更新
- 终态：SUCCESS / PART_SUCCESS / FAILURE

---

### RepaymentIncomeBill（入账单）

**定义**：扣款成功后调用贷款核心（LoanCore）进行入账的记录

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| incomeBillNo | String | 入账单号 |
| repayApplyNo | String | 还款申请号（外键） |
| repaymentBillNo | String | 还款单号（外键） |
| incomeType | String | 入账类型（IncomeBillTypeEnum） |
| incomeStatus | String | 入账状态（IncomeBillStatusEnum 枚举） |
| synchStatus | String | 同步状态 |
| incomeSeqNo | Integer | 入账序列号 |

**领域不变量**：
- 入账单仅在扣款单状态为 DEDUCT_SUCCESS 时创建
- 入账结果影响扣款单的最终状态（RECORD_SUCCESS / RECORD_FAILED）

**生命周期**：
- 创建：扣款成功后触发入账流程
- 更新：调用 LoanCore 入账接口后更新结果
- 终态：INCOME_SUCCESS / INCOME_FAILED / ABORTED

---

### RebateBill（优惠返现单）

**定义**：还款成功后的优惠券返现记录，由异步事件 Job 处理

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| rebateBillNo | String | 返现单号（唯一标识） |
| repayApplyNo | String | 还款申请号（外键） |
| repaymentBillNo | String | 还款单号（外键） |
| rebateType | String | 返现类型（RebateType） |
| rebateAmount | Integer | 返现金额（分） |
| rebateStatus | String | 返现状态（RebateStatus 枚举） |
| rebateSwitch | String | 返现开关 |
| edtion | Integer | 乐观锁版本号 |

**领域不变量**：
- 返现前提：关联的分期计划已还清（pay_off）
- 返现金额必须与分期可返现金额一致

**生命周期**：
- 创建：还款成功且使用优惠券时，写入 repay_event 事件表
- 更新：RebateHandleJob 异步处理，调用打款接口
- 终态：REBATE_SUCCESS / REBATE_FAILED / ABORTED

---

### RefundBill（退款单）

**定义**：提前结清后的多还金额退款记录，由异步事件 Job 处理

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| refundBillNo | String | 退款单号（唯一标识） |
| repayApplyNo | String | 还款申请号（外键） |
| repayentBillNo | String | 还款单号（外键） |
| refundType | String | 退款类型（RefundType） |
| refundAmount | Integer | 退款金额（分） |
| refundStatus | String | 退款状态（RefundStatus 枚举） |
| refundSwitch | String | 退款开关 |
| edtion | Integer | 乐观锁版本号 |

**领域不变量**：
- 退款前提：还款状态为 SUCCESS 或 PART_SUCCESS，且订单已结清（PAY_OFF）
- 退款金额不可超过本金 + 利息之和
- 订单结清后至少经过 1 天才可退款

**生命周期**：
- 创建：提前结清成功后，写入 repay_event 事件表
- 更新：RefundHandleJob 异步处理，受时间窗口和小时配额控制
- 终态：REFUND_SUCCESS / REFUND_FAILED / ABORTED

---

### RepayTrialBill（试算单）

**定义**：还款试算的请求与结果快照，记录试算过程的完整信息

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| repayTrialBillNo | String | 试算单号（唯一标识） |
| repayApplyNo | String | 还款申请号（外键） |
| repayWay | String | 还款方式 |
| repayCategory | String | 还款分类 |
| earlySettle | String | 是否提前清偿（Y/N） |
| trialResultAmount | Long | 试算结果金额 |
| trialRequest | String | 试算请求（JSON） |
| trialResultComponent | String | 试算结果组件（JSON） |

**领域不变量**：
- 试算单与还款申请关联，记录还款时的金额计算依据

**生命周期**：
- 创建：BizFlow 还款试算节点执行时创建
- 终态：创建后不再更新（快照性质）

---

### ClearingBill（清算单）

**定义**：还款成功后与资方的资金清算记录

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| clearingBillNo | String | 清算单号（唯一标识） |
| repayApplyNo | String | 还款申请号（外键） |
| repaymentBillNo | String | 还款单号（外键） |
| clearingSystem | String | 清算系统（KUAIYU / CAIJIAJIA 等） |
| totalAmount | Long | 清算总金额 |
| splitProfitsType | String | 分账利润类型 |
| splitBizType | String | 分账业务类型 |

**领域不变量**：
- 清算单在入账成功后创建

**生命周期**：
- 创建：入账成功后触发清算通知
- 终态：通知完成

---

## 状态机

### RepayApply 状态流转

```mermaid
stateDiagram-v2
    [*] --> INIT: 还款申请创建
    INIT --> PRE_LOCK: 分期锁定成功
    INIT --> INIT_ABORT: 提交失败/校验不通过
    PRE_LOCK --> PROCESSING: 扣款开始
    PROCESSING --> SUCCESS: 全部扣款成功并入账
    PROCESSING --> PART_SUCCESS: 部分扣款成功
    PROCESSING --> FAILURE: 全部扣款失败
    INIT_ABORT --> [*]
    SUCCESS --> [*]
    PART_SUCCESS --> [*]
    FAILURE --> [*]
```

### 状态定义

| 状态 | 值 | 说明 | 是否终态 |
|------|------|------|---------|
| INIT | INIT | 还款处理中 | 否 |
| INIT_ABORT | INIT_ABORT | 还款提交失败 | 是 |
| PRE_LOCK | PRE_LOCK | 还款待扣款 | 否 |
| PROCESSING | PROCESSING | 还款扣款中 | 否 |
| SUCCESS | SUCCESS | 还款成功 | 是 |
| PART_SUCCESS | PART_SUCCESS | 部分还款成功 | 是 |
| FAILURE | FAILURE | 还款失败 | 是 |

### 状态流转规则

**INIT → PRE_LOCK**：
- 前置条件：参数校验通过、幂等检查通过、分期锁定成功
- 触发事件：BizFlow 锁单节点执行成功
- 后置操作：创建还款单、扣款单

**INIT → INIT_ABORT**：
- 前置条件：参数校验失败、订单状态异常、锁定失败
- 触发事件：BizFlow 流程节点异常
- 后置操作：释放已锁定资源

**PROCESSING → SUCCESS / PART_SUCCESS / FAILURE**：
- 前置条件：所有扣款单到达终态
- 触发事件：扣款结果汇总
- 后置操作：发送还款结果 MQ 消息、触发返现/退款事件

---

### DeductBill 状态流转

```mermaid
stateDiagram-v2
    [*] --> INIT: 扣款单创建
    INIT --> PRE_DEDUCT: 进入扣款队列
    PRE_DEDUCT --> DEDUCTING: 调用支付系统
    DEDUCTING --> DEDUCT_SUCCESS: 支付成功
    DEDUCTING --> DEDUCT_FAILED: 支付失败
    DEDUCT_SUCCESS --> RECORD_SUCCESS: 入账成功
    DEDUCT_SUCCESS --> RECORD_FAILED: 入账失败
    INIT --> ABORTED: 作废
    PRE_DEDUCT --> ABORTED: 作废
    DEDUCT_FAILED --> [*]
    RECORD_SUCCESS --> [*]
    RECORD_FAILED --> [*]
    ABORTED --> [*]
```

### 状态定义

| 状态 | 值 | 说明 | 是否终态 |
|------|------|------|---------|
| INIT | INIT | 已创建 | 否 |
| PRE_DEDUCT | PRE_DEDUCT | 待扣款 | 否 |
| DEDUCTING | DEDUCTING | 扣款中 | 否 |
| DEDUCT_SUCCESS | DEDUCT_SUCCESS | 扣款成功 | 否（需继续入账） |
| DEDUCT_FAILED | DEDUCT_FAILED | 扣款失败 | 是 |
| RECORD_SUCCESS | RECORD_SUCCESS | 入账成功 | 是 |
| RECORD_FAILED | RECORD_FAILED | 入账失败 | 是 |
| ABORTED | ABORTED | 已作废 | 是 |

### 状态流转规则

**INIT → PRE_DEDUCT → DEDUCTING**：
- 触发事件：Performer 执行器根据 PayType 分发扣款
- 后置操作：调用支付系统（Payment / 微信 / 支付宝等）

**DEDUCTING → DEDUCT_SUCCESS / DEDUCT_FAILED**：
- 触发事件：MQ 消费扣款结果（`payment.exchange.userPayResult`）或主动查询
- 后置操作：成功则触发入账流程，失败则汇总还款结果

**DEDUCT_SUCCESS → RECORD_SUCCESS / RECORD_FAILED**：
- 触发事件：调用 LoanCore 入账接口返回结果
- 后置操作：入账成功后触发清算通知

---

### IncomeBill 状态流转

```mermaid
stateDiagram-v2
    [*] --> INIT: 入账单创建
    INIT --> INCOMING: 调用入账接口
    INCOMING --> INCOME_SUCCESS: 入账成功
    INCOMING --> INCOME_FAILED: 入账失败
    INIT --> ABORTED: 作废
    INCOME_SUCCESS --> [*]
    INCOME_FAILED --> [*]
    ABORTED --> [*]
```

### 状态定义

| 状态 | 值 | 说明 | 是否终态 |
|------|------|------|---------|
| INIT | INIT | 待入账 | 否 |
| INCOMING | INCOMING | 入账中，待查询结果 | 否 |
| INCOME_SUCCESS | INCOME_SUCCESS | 入账成功 | 是 |
| INCOME_FAILED | INCOME_FAILED | 入账失败 | 是 |
| ABORTED | ABORTED | 已作废 | 是 |

---

### RebateBill 状态流转

```mermaid
stateDiagram-v2
    [*] --> INIT: 创建返现单
    INIT --> PRE_REBATE: 锁定成功
    INIT --> ABORTED: 校验失败
    PRE_REBATE --> REBATING: 调用打款接口
    REBATING --> REBATE_SUCCESS: 查询成功
    REBATING --> REBATE_FAILED: 查询失败
    REBATE_SUCCESS --> [*]
    REBATE_FAILED --> [*]
    ABORTED --> [*]
```

### 状态定义

| 状态 | 值 | 说明 | 是否终态 |
|------|------|------|---------|
| INIT | INIT | 优惠返现待返现 | 否 |
| PRE_REBATE | PRE_REBATE | 优惠返现锁定 | 否 |
| REBATING | REBATING | 优惠返现处理中 | 否 |
| REBATE_SUCCESS | REBATE_SUCCESS | 优惠返现成功 | 是 |
| REBATE_FAILED | REBATE_FAILED | 优惠返现失败 | 是 |
| ABORTED | ABORTED | 优惠返现废弃 | 是 |

> 详细返现处理流程见 [current/事件处理.md](current/事件处理.md)

---

### RefundBill 状态流转

```mermaid
stateDiagram-v2
    [*] --> INIT: 创建退款单
    INIT --> PRE_REFUND: 锁定成功
    INIT --> ABORTED: 校验失败
    PRE_REFUND --> REFUNDING: 调用退款接口
    REFUNDING --> REFUND_SUCCESS: 查询成功
    REFUNDING --> REFUND_FAILED: 查询失败
    REFUND_SUCCESS --> [*]
    REFUND_FAILED --> [*]
    ABORTED --> [*]
```

### 状态定义

| 状态 | 值 | 说明 | 是否终态 |
|------|------|------|---------|
| INIT | INIT | 初始 | 否 |
| PRE_REFUND | PRE_REFUND | 待退款 | 否 |
| REFUNDING | REFUNDING | 退款处理中 | 否 |
| REFUND_SUCCESS | REFUND_SUCCESS | 退款成功 | 是 |
| REFUND_FAILED | REFUND_FAILED | 退款失败 | 是 |
| ABORTED | ABORTED | 废弃 | 是 |

> 详细退款处理流程见 [current/事件处理.md](current/事件处理.md)

---

## 业务流程

### 还款申请主流程

> 完整流程详见 [current/还款申请.md](current/还款申请.md)

```mermaid
flowchart TD
    A[POST /repay/apply_submit] --> B["参数校验 @Valid"]
    B --> C[流程埋点 dealRepay]
    C --> D[灰度路由 preRepayApply]
    D --> E{还款类型判断}

    E -->|按金额还款 或 分期为空| F["还享花流程 Ve3.3.0"]
    E -->|分期制| G{查询订单信息}

    G -->|小贷+担保订单| H{灵活还款?}
    H -->|是| I["订单制流程 Vr3.0.0"]
    H -->|否| J["重资产流程 Vh3.1.0"]

    G -->|非小贷+担保| K{灵活还款?}
    K -->|是| L["重资产流程 Vh4.0.0 + FREE_REPAY"]
    K -->|否| M["重资产流程 Vh4.0.0"]

    G -->|轻资产| N["轻资产流程 Vl3.1.0"]

    F --> O[BizFlow 流程编排执行]
    I --> O
    J --> O
    L --> O
    M --> O
    N --> O

    O --> P[postRepayApply 后置处理]
    P --> Q[返回 RepayApplySubmitResp]
```

### BizFlow 编排核心阶段

```mermaid
flowchart LR
    A[准入校验] --> B[请求幂等]
    B --> C[锁单]
    C --> D[还款试算]
    D --> E[拆还款单]
    E --> F[保存还款单]
    F --> G[拆扣款单]
    G --> H[保存扣款单]
    H --> I[启动异步扣款]
    I --> J[返回受理结果]
```

### 还款试算流程

> 完整流程详见 [current/还款试算.md](current/还款试算.md)

**V3 试算**（账期制/重资产分期制）：调用 `feecalculatorClient.repayTrial4StageV3` 或 `repayTrial4BillV3`

**V2 试算**（轻资产分期制）：通过 BizFlow 编排 P01001 → P01002 → P01003 → P01004/P010041 → P01005

### 事件异步处理流程

> 完整流程详见 [current/事件处理.md](current/事件处理.md)

**处理模式**：事件写入 `repay_event` 表 → 定时 Job 扫描 → 执行处理 → 更新事件状态

**RebateHandleJob**（优惠返现）：扫描 INIT/RETRY 事件 → 校验返现规则（分期已还清 + 金额匹配）→ 锁定 → 调用打款 → 查询结果 → 通知贷中

**RefundHandleJob**（结清退款）：扫描 INIT/FAILED/RETRY 事件 → 黑白名单检查 → 还款/订单状态校验 → 时间窗口 + 小时配额检查 → 锁定 → 调用退款 → 查询结果

---

## 领域事件

| 事件 | 触发时机 | 携带数据 | 订阅方 |
|------|---------|---------|--------|
| repayengine.repayRebate | 还款成功且使用优惠券 | rebateBillNo、repayApplyNo、payNo | RebateHandleJob（内部异步） |
| repayengine.repayRefund | 提前结清成功且有多还金额 | refundBillNo、repayApplyNo | RefundHandleJob（内部异步） |
| repayengine.notice.deductResult | 扣款结果通知 | deductBillNo、deductStatus | 内部事件处理 |
| repayengine.notice.incomeNotify | 入账结果通知 | incomeBillNo、incomeStatus | 内部事件处理 |
| repayengine.notice.incomeResultToAs | 入账结果推送结算 | incomeBillNo、repayApplyNo | AccountSettlement（结算系统） |
| repayengine.common.compensate | 公共异步补偿 | 补偿类型、业务单号 | 内部补偿处理 |
| repayengine.msg.repayResult | 还款结果消息（MQ 发送） | repayApplyNo、repayStatus、金额明细 | loanproduct / cnloan / autodeduct |
| repayengine.exchange.refundResult | 结清返现结果消息（MQ 发送） | refundBillNo、refundStatus | 下游系统 |

---

## 相关文档

- [系统概览](overview.md) - 核心能力、业务范围
- [技术架构](technical-architecture.md) - 事件驱动架构
- [数据关系](data-relationships.md) - 完整表结构、字段定义、数据字典