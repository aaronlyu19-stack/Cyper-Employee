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
    manual_deduction_flow ||--o{ manual_deduct_data_record : "记录扣款明细"
    manual_deduct_batch ||--o{ manual_deduct_task : "包含任务"
    manual_deduct_task ||--o{ manual_deduct_task_request : "包含请求"
    
    refund ||--o{ refund_attachment : "包含附件"
    refund ||--o{ refund_voucher : "关联挂账凭证"
    refund ||--o{ refund_payment : "关联支付"
    refund ||--o{ refund_compensation_order : "锁定补偿订单"
    refund ||--o{ refund_compensation_order_log : "补偿日志"
    
    account_adjust_work_order ||--o{ account_adjust_trans_log : "包含交易日志"
    
    t_overflow_payment ||--o{ t_charge_up_trans_log : "挂账流水"
    t_overflow_payment ||--o{ t_charge_off_trans_log : "销账流水"
    t_charge_up_work_order ||--o{ t_charge_up_pending_log : "待处理记录"
    t_charge_up_info_update_work_order ||--o{ t_charge_up_info_update_pending : "修改待处理"
    
    offline_repay_reserve_process ||--|| offline_repay_reserve_info : "关联LoanCore预约"
    offline_repay_reserve_info ||--o{ offline_repay_reserve_detail : "包含分期明细"
    
    reconciliation ||--o{ online_banking_record : "关联网银流水"
    reconciliation ||--o{ reconciliation_variance_details : "差异明细"
    reconciliation ||--o{ reconciliation_operation_log : "操作日志"
```

---

## 核心实体

### 人工扣款流水（manual_deduction_flow）

**定义**：记录每次人工扣款操作的完整流水信息，包含扣款来源、金额、状态等。

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| uid | String | 用户标识 |
| deduct_tag | String | 扣款标签（O=OP端、A=Ares端） |
| status | String | 扣款状态 |
| repay_amount | Decimal | 还款金额 |
| biz_serial | String | 业务流水号 |

**领域不变量**：
- 扣款提交后不可重复提交（通过分布式锁控制）
- 每张卡最大扣款数量受 `cardMaxDeductNum` 配置限制
- 不支持的渠道（`unSupportChannel`）不允许扣款

**生命周期**：
- 创建：试算成功后生成流水
- 更新：收到 MQ 扣款结果后更新状态
- 终态：成功/失败

---

### 退款单（refund）

**定义**：记录退款申请的全生命周期，包含退款类型、金额、审批状态、支付状态。

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| refund_no | String | 退款单号 |
| refund_type | String | 退款类型（SINGLE/BATCH/COMPENSATION） |
| status | String | 退款状态 |
| refund_amount | Decimal | 退款金额 |
| uid | String | 用户标识 |

**领域不变量**：
- 溢缴款退款：退款金额 = 挂账溢缴款金额
- 补偿退款：需复核结果验证通过
- 退款审批通过后可选重校验（`reCheckCompensationRefund` 配置）
- 退款单号全局唯一

**生命周期**：
- 创建：运营提交退款申请
- 审批：发起 BPM 审批流程
- 支付：审批通过后发起支付
- 终态：FINISHED / REJECTED / EXPIRED

---

### 调账工单（account_adjust_work_order）

**定义**：记录运营发起的订单金额调账工单，含审批流程和调账明细。

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| work_order_no | String | 工单号 |
| uid | String | 用户标识 |
| status | String | 工单状态 |
| adjust_type | String | 调账类型 |

**领域不变量**：
- 调增总金额 ≤ 调减总金额
- 单笔调账金额 ≤ 剩余金额
- 横向调账需重新计算成分金额
- 同一工单号不可重复发起（分布式锁控制）

**生命周期**：
- 创建：运营上传 Excel / 手动填写
- 试算：调用 FeeCalculator 计算
- 审批：发起 BPM 流程
- 终态：SUCCESS / FAILED / REJECTED

---

### 溢缴款（t_overflow_payment）

**定义**：记录溢缴款的挂账/销账全生命周期，是挂销账管理的核心实体。

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| uid | String | 用户标识 |
| overflow_amount | Decimal | 溢缴款金额 |
| status | String | 状态 |
| control_type | String | 管控类型（SAGZ/SSGZ/YCGZ） |
| bank_serial_no | String | 银行流水号 |

**领域不变量**：
- 银行流水号不可重复
- 交易金额必须为正数
- 转账日期 ≤ 查询银行流水最大间隔（30天）
- 编辑状态锁定期间不允许其他人修改

**生命周期**：
- 创建：Excel 上传挂账登记
- 复核：比对复核通过
- 审批：BPM 审批通过写入
- 销账：匹配销账处理
- 管控：标记管控状态

---

### 线下还款预约（offline_repay_reserve_process）

**定义**：记录 AO 侧线下还款预约的流程信息，与 LoanCore 侧预约信息关联。

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| reserve_no | String | 预约编号 |
| uid | String | 用户标识 |
| status | String | 预约状态 |
| repay_amount | Decimal | 还款金额 |

**领域不变量**：
- 不支持提前结清订单的部分还款
- 订单数量 ≤ `submitOrderNumber`（默认30）
- 不允许订单制与账单制混合打包还款
- 逾期+非逾期不允许打包（`isPackageCheck` 开关）

**生命周期**：
- 创建：运营保存预约
- 更新：修改预约内容
- 提交：锁单并提交到 LoanCore
- 过期：超过 `expireMinutes` 自动过期

---

### 对账记录（reconciliation）

**定义**：记录挂销帐对账的执行过程和结果。

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| biz_date | Date | 业务日期 |
| recon_type | String | 对账类型（对公/对非公/销帐） |
| status | String | 对账状态 |
| total_count | Integer | 总笔数 |
| total_amount | Decimal | 总金额 |

**领域不变量**：
- 上传的 Excel 行数 ≤ 10000
- 流水号唯一性校验
- 转账日期必须等于对账记录业务日期
- 确认前不允许有失败记录

**生命周期**：
- 创建：定时任务自动生成（业务日期为前一天）
- 上传：运营上传网银流水
- 确认：校验通过后确认
- 执行：差异比对并同步
- 完成：对账结束

---

## 状态机

### 退款单状态流转

```mermaid
stateDiagram-v2
    [*] --> APPROVING: 提交退款申请
    APPROVING --> SUCCESS: BPM审批通过
    APPROVING --> REJECTED: BPM审批拒绝
    APPROVING --> EXPIRED: 超时未审批
    SUCCESS --> FINISHED: 支付成功
    SUCCESS --> FAIL: 支付失败
    FINISHED --> [*]
    REJECTED --> [*]
    EXPIRED --> [*]
    FAIL --> [*]
```

### 状态定义

| 状态 | 值 | 说明 | 是否终态 |
|------|------|------|---------|
| APPROVING | APPROVING | BPM 审批中 | 否 |
| SUCCESS | SUCCESS | 审批通过 | 否 |
| FAIL | FAIL | 支付失败 | 是 |
| FINISHED | FINISHED | 退款完成 | 是 |
| REJECTED | REJECTED | 审批拒绝 | 是 |
| EXPIRED | EXPIRED | 已过期 | 是 |

### 状态流转规则

**APPROVING → SUCCESS**：
- 前置条件：BPM 审批通过回调
- 触发事件：`receiveFlowplusMessage()` MQ 消费
- 后置操作：发起支付（`merchPayV2`）

**SUCCESS → FINISHED**：
- 前置条件：支付结果返回成功
- 触发事件：支付结果查询定时任务
- 后置操作：更新退款状态、通知挂账入账

---

### 调账工单状态流转

```mermaid
stateDiagram-v2
    [*] --> APPROVING: 发起调账工单
    APPROVING --> SUCCESS: BPM审批通过+执行成功
    APPROVING --> FAILED: BPM审批通过+执行失败
    APPROVING --> REJECTED: BPM审批拒绝
    SUCCESS --> [*]
    FAILED --> [*]
    REJECTED --> [*]
```

---

## 业务流程

### 人工扣款流程

> 详见 [current/人工扣款.md](current/人工扣款.md)

```mermaid
flowchart TD
    Start([开始]) --> QueryOrder[查询待扣款订单]
    QueryOrder --> Trial[试算]
    Trial --> GrayCheck{BizFlow灰度检查}
    GrayCheck -->|新流程| BizFlowTrial[BizFlow试算流程]
    GrayCheck -->|老流程| LegacyTrial[传统试算逻辑]
    BizFlowTrial --> DecideProcess{路由决策}
    DecideProcess -->|美团| P001[美团扣款流程]
    DecideProcess -->|OP端| P002[OP端扣款流程]
    DecideProcess -->|Ares端| P003[Ares端扣款流程]
    LegacyTrial --> Submit[提交扣款]
    P001 --> Submit
    P002 --> Submit
    P003 --> Submit
    Submit --> WaitResult[等待MQ扣款结果]
    WaitResult --> UpdateStatus[更新扣款状态]
    UpdateStatus --> End([结束])
```

### 退款流程

> 详见 [current/退款.md](current/退款.md)

```mermaid
flowchart TD
    Start([开始]) --> Validate[参数校验]
    Validate --> GenNo[生成退款单号]
    GenNo --> SaveTx[事务保存退款单]
    SaveTx --> StartBPM[发起BPM审批]
    StartBPM --> WaitApprove{BPM审批结果}
    WaitApprove -->|通过| ReCheck{是否重校验}
    WaitApprove -->|拒绝| Rejected[标记拒绝]
    ReCheck -->|是| Revalidate[重新校验金额]
    ReCheck -->|否| Pay[发起支付]
    Revalidate --> Pay
    Pay --> WaitPay{支付结果}
    WaitPay -->|成功| Finished[标记完成]
    WaitPay -->|失败| Failed[标记失败]
    Finished --> End([结束])
    Rejected --> End
    Failed --> End
```

### 挂账登记流程

> 详见 [current/挂销账.md](current/挂销账.md)

```mermaid
flowchart TD
    Start([开始]) --> Upload[Excel上传]
    Upload --> AutoFill{是否自动填充}
    AutoFill -->|是| FillData[查询银行/客户信息填充]
    AutoFill -->|否| ManualInput[手动录入]
    FillData --> Save[保存临时数据]
    ManualInput --> Save
    Save --> Review[复核比对]
    Review --> CheckDiff{差异是否为0}
    CheckDiff -->|是| StartBPM[发起BPM审批]
    CheckDiff -->|否| FixDiff[修正差异]
    FixDiff --> Review
    StartBPM --> WaitApprove{审批结果}
    WaitApprove -->|通过| WriteOverflow[写入溢缴款表]
    WaitApprove -->|拒绝| Rejected[标记拒绝]
    WriteOverflow --> End([结束])
    Rejected --> End
```

### 线下还款预约流程

> 详见 [current/预约线下还款.md](current/预约线下还款.md)

```mermaid
flowchart TD
    Start([开始]) --> QueryOrder[查询订单/分期]
    QueryOrder --> Trial[试算]
    Trial --> CheckSkip{跳单校验}
    CheckSkip -->|通过| CheckFront{repayfront校验}
    CheckSkip -->|不通过| Reject[拒绝]
    CheckFront -->|通过| SaveReserve[保存预约到LoanCore]
    CheckFront -->|不通过| Reject
    SaveReserve --> Lock[锁单]
    Lock --> Submit[提交还款]
    Submit --> End([结束])
    Reject --> End
```

---

## 领域事件

| 事件 | 触发时机 | 携带数据 | 订阅方 |
|------|---------|---------|--------|
| 人工扣款结果 | 扣款完成（成功/失败） | ManualDeductionResultMsg | 短信通知系统 |
| 调账完成 | 调账执行完毕 | AccountingAdjustMsg | loancore |
| 退款支付 | 退款支付完成 | sendRepayEmail / 挂账入账通知 | 邮件系统 / standingbook |
| 挂账批量通知 | 批量挂账完成 | BatchChargeUpMsg | 下游系统 |
| 订单解除归档 | 退款/补偿退款场景 | OrderUnarchiveMsg | loancore |
| BPM审批结果 | Flowplus 回调 | WorkOrderMessage | 本系统各审批处理器 |

---

## 相关文档

- [系统概览](overview.md) - 核心能力、业务范围
- [技术架构](technical-architecture.md) - 事件驱动架构
- [数据关系](data-relationships.md) - 完整表结构、字段定义、数据字典