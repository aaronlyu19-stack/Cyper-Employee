#!/usr/bin/env python3
import re

path = '/digital-employee/openclaw/bot00178/workspace/docs/超24退费PRD.md'
with open(path, 'r') as f:
    content = f.read()

# =========== MODULE 1 edits ===========

# 1. 项③ — replace technical table with business description
old = """涉及以下四张表的状态为"已到账/成功"的记录：

| 来源 | 系统 | 表名 | 金额字段 | 状态字段 | 计入条件 |
|------|------|------|----------|----------|------|
| 提前结清返现 | repayengine | `refund_bill` | `refund_amount` | `refund_status` | = `REFUND_SUCCESS` |
| 优惠券返现 | repayengine | `rebate_bill` | `rebate_amount` | `rebate_status` | = 返现成功终态 |
| 补偿退款 | accountingoperation | `refund_payment` | `amount` | `status` | = `SUCCESS` 或 `PART_SUCCESS` |
| 超费率退款 | accountingoperation | `refund_over_irr_rate` | `actual_refund_amount` | `refund_status` | = `SUCCESS` |"""
new = """涉及以下退款来源的"已到账"状态记录：

| 来源 | 说明 | 计入条件 |
|------|------|------|
| 提前结清返现 | 客户提前结清时系统自动退还的超额息费 | 退款已到账 |
| 优惠券返现 | 放款时约定的优惠券返现金额 | 返现已到账 |
| 补偿退款（含超费率退款） | 客服通过 BPM 工单发起的补偿性退款 | 退款已到账 |

> "部分成功"视为已到账，按退款申请时的全量金额扣减，与现有业务逻辑保持一致。"""
content = content.replace(old, new)

# 2. 项④ — replace technical table with business description
old = """涉及以下四张表的状态为"非终态"的记录：

| 来源 | 系统 | 表名 | 金额字段 | 状态字段 | 在途状态枚举 |
|------|------|------|----------|----------|------|
| 提前结清返现 | repayengine | `refund_bill` | `refund_amount` | `refund_status` | `INIT` / `PRE_REFUND` / `REFUNDING` |
| 优惠券返现 | repayengine | `rebate_bill` | `rebate_amount` | `rebate_status` | `INIT` / `PRE_REBATE` / `REBATING` |
| 补偿退款 | accountingoperation | `refund_payment` | `amount` | `status` | `INIT` / `PROCESSING` |
| 超费率退款 | accountingoperation | `refund_over_irr_rate` | `should_refund_amount` | `refund_status` | = `SUBMITTED` |"""
new = """涉及以下退款来源的"非终态（处理中）"记录：

| 来源 | 说明 | 计入条件 |
|------|------|------|
| 提前结清返现 | 系统已发起但尚未打款或结果未知 | 初始 / 待退款 / 处理中 |
| 优惠券返现 | 返现流程进行中，结果未出 | 待返现 / 已锁定 / 处理中 |
| 补偿退款（含超费率退款） | BPM 审批通过后支付进行中 | 初始 / 处理中 / 已提交 |"""
content = content.replace(old, new)

# 3. 4.3 — remove state enumerations
old = """| 来源 | 状态 | 原因 |
|------|------|------|
| 提前结清返现 | `REFUND_FAILED` / `ABORTED` | 钱未到客户手中 |
| 补偿退款 | `FAILURE` / `INIT_ABORT` | 同上 |
| 超费率退款 | `FAILURE` | 同上 |"""
new = """| 来源 | 状态 | 原因 |
|------|------|------|
| 提前结清返现 | 退款失败 / 已废弃 | 钱未到客户手中 |
| 补偿退款（含超费率退款） | 退款失败 / 已作废 | 同上 |"""
content = content.replace(old, new)

# 4. Delete entire Section 5 "各字段落表来源汇总"
old = """

## 5. 各字段落表来源汇总

为便于开发对照，下表汇总了试算涉及的各数据项的来源表和字段：

| 数据项 | 来源系统 | 来源表 | 来源字段 |
|--------|----------|--------|----------|
| 订单本金 | loancore | `cls_loan` | `lend_amt` |
| 原始年化利率 | loancore | `cls_loan` | `annual_rate` |
| 结清状态 | loancore | `cls_loan` | `paid_out_type` |
| 每期还款计划 | loancore | `cls_term` | `schd_amt` / `repaid_amt` 等 |
| 每期罚息 | loancore | `cls_term` | `interest` / `late_fee` |
| 退费利率上限 | 资金配置中心 | — | `over24IrrRefundRateLimit`（默认为 0.24） |
| 提前结清返现-已到账 | repayengine | `refund_bill` | `refund_amount` WHERE `refund_status`=`REFUND_SUCCESS` |
| 提前结清返现-在途 | repayengine | `refund_bill` | `refund_amount` WHERE `refund_status` IN (`INIT`,`PRE_REFUND`,`REFUNDING`) |
| 提前结清返现-已失败 | repayengine | `refund_bill` | `refund_amount` WHERE `refund_status` IN (`REFUND_FAILED`,`ABORTED`) |
| 优惠券返现-已到账 | repayengine | `rebate_bill` | `rebate_amount` WHERE `rebate_status` = 返现成功终态 |
| 优惠券返现-在途 | repayengine | `rebate_bill` | `rebate_amount` WHERE `rebate_status` IN (`INIT`,`PRE_REBATE`,`REBATING`) |
| 优惠券返现-已废弃 | repayengine | `rebate_bill` | `rebate_amount` WHERE `rebate_status` = 废弃终态 |
| 补偿退款-已到账 | accountingoperation | `refund_payment` | `amount` WHERE `status` IN (`SUCCESS`,`PART_SUCCESS`) |
| 补偿退款-在途 | accountingoperation | `refund_payment` | `amount` WHERE `status` IN (`INIT`,`PROCESSING`) |
| 补偿退款-已失败 | accountingoperation | `refund_payment` | `amount` WHERE `status` IN (`FAILURE`,`INIT_ABORT`) |
| 超费率退款-已到账 | accountingoperation | `refund_over_irr_rate` | `actual_refund_amount` WHERE `refund_status` = `SUCCESS` |
| 超费率退款-在途 | accountingoperation | `refund_over_irr_rate` | `should_refund_amount` WHERE `refund_status` = `SUBMITTED` |
| 超费率退款-已失败 | accountingoperation | `refund_over_irr_rate` | `actual_refund_amount` WHERE `refund_status` = `FAILURE` |"""
new = """\n\n## 5. 退款历史数据来源

系统在试算时需从以下退款来源聚合该订单的历史退款记录：
- ① 提前结清返现：客户提前结清时系统自动触发的退款
- ② 优惠券返现：放款时约定的优惠券返现
- ③ 补偿退款：客服通过 BPM 工单发起的补偿性退款
- ④ 超费率退款：本需求新增的超利率退款类型

以上来源的历史记录分为三类展示：已到账（扣减）、处理中（扣减+提示）、已失败/废弃（不纳入）。"""
content = content.replace(old, new)

# 5. Section 6 计算示例 — remove table/field/enum names
old = """历史已退到账：                          -500 元
  · refund_bill     提前结清返现  300 元  REFUND_SUCCESS    2026-01-15
  · refund_payment  补偿退款      200 元  SUCCESS           2026-03-20

在途退款：                              -300 元
  · rebate_bill     优惠券返现    200 元  REBATING          2026-06-20
  · refund_payment  补偿退款      100 元  PROCESSING        2026-06-22
────────────────────────────────────────────
本次可退金额：                           460 元

⚠️ 该订单存在在途退款 300 元，建议等待清算完成后重新查询

历史已失败：
  · refund_bill  提前结清返现  200 元  REFUND_FAILED  2025-12-01（不计入）"""
new = """历史已退到账：                          -500 元
  · 提前结清返现     300 元  已到账  2026-01-15
  · 补偿退款         200 元  已到账  2026-03-20

在途退款：                              -300 元
  · 优惠券返现       200 元  处理中  2026-06-20
  · 补偿退款         100 元  处理中  2026-06-22
────────────────────────────────────────────
本次可退金额：                           460 元

⚠️ 该订单存在在途退款 300 元，建议等待清算完成后重新查询

历史已失败：
  · 提前结清返现     200 元  退款失败  2025-12-01（不计入）"""
content = content.replace(old, new)

# 6. Section 7 — remove "来源表" mentions 
old = "每笔展示：来源表、类型名称、金额、状态、到账时间"
new = "每笔展示：来源类型、金额、状态、到账时间"
content = content.replace(old, new)

old = "每笔展示：来源表、类型名称、金额、当前状态、发起时间"
new = "每笔展示：来源类型、金额、当前状态、发起时间"
content = content.replace(old, new)

old = "每笔展示：来源表、类型名称、金额、失败原因、发生时间"
new = "每笔展示：来源类型、金额、失败原因、发生时间"
content = content.replace(old, new)

# 7. Section 7 区块一 — remove table/field references
old = """| 字段 | 来源 |
|------|------|
| 订单号 | 入参 |
| 订单本金 | cls_loan.lend_amt |
| 原始年化利率 | cls_loan.annual_rate |
| 结清状态 | 已结清 / 未结清 |"""
new = """| 字段 | 说明 |
|------|------|
| 订单号 | 入参 |
| 订单本金 | — |
| 原始年化利率 | 如 35.99% |
| 结清状态 | 已结清 / 未结清 |"""
content = content.replace(old, new)

# 8. Step 2.4 — remove code reference
old = """##### 步骤 2.4：对比代码参考

上述逻辑与 feecalculator 中现有挡板退款试算（`RefundTrialService`）的 `getMaxFeeAmount()` 方法完全一致。超费率退费与提前结清挡板退费的唯一区别在于传入的退费利率上限参数不同（24% vs 当前生产的 36%），计算引擎本身无需改造。

##### 步骤 2.5："""
new = """##### 步骤 2.4："""
content = content.replace(old, new)

# =========== MODULE 2 edits ===========

# 9. Section 2 — remove technical references
old = "- 后端复用现有 COMPENSATION_REFUND 链路（BPM 审批 → 支付 → 结果同步 → loancore 记账）"
new = "- 审核通过后复用现有补偿退款的审批及支付流程"
content = content.replace(old, new)

# 10. Section 5.1 — remove enum value column
old = """| 新增选项 | 值 | 说明 |
|----------|------|------|
| 超费率退款 | `REFUND_OVER_IRR_RATE` | 针对利率超过退费利率上限的订单发起补偿退款 |"""
new = """| 新增选项 | 说明 |
|----------|------|
| 超费率退款 | 针对利率超过退费利率上限的订单发起补偿退款 |"""
content = content.replace(old, new)

# 11. Section 5.3 — remove table/field references from column descriptions
old = """| 超费率退款已退金额 | 该订单历史超费率退款已成功到账的合计（`refund_over_irr_rate` 表 `refund_status=SUCCESS` 的 `actual_refund_amount` 之和） |"""
new = """| 超费率退款已退金额 | 该订单历史超费率退款已成功到账的合计 |"""
content = content.replace(old, new)

# 12. Rewrite entire Section 6 "后端流程" — remove all technical implementation
old_section_6_start = """

## 6. 后端流程

### 6.1 退款类型新增

在退款一级原因枚举中新增：

| 枚举值 | 名称 | 归属组 |
|--------|------|--------|
| `REFUND_OVER_IRR_RATE` | 超费率退款 | `COMPENSATION_TYPES`（补偿退款组） |

### 6.2 实时查询接口（选择类型或修改订单号时调用）

```
POST /refund/over-irr-rate/query

Request: { "orderNos": ["ORD001", "ORD002", "ORD003"] }

Response: 每订单返回：
  - orderNo / principal / 退费上限
  - 超费率退款可退（= 退费上限）
  - 超费率退款已退（= SUM(actual_refund_amount) FROM refund_over_irr_rate WHERE order_no=? AND refund_status='SUCCESS'）
```

### 6.3 提交时实时计算

提交时在同一个事务内完成计算并落表。

#### 计算步骤

```
① 查询所有订单号的 UID，校验是否属于同一 UID

② 对每笔订单，调用 feecalculator 挡板试算（fundFeeRateLimit = 可配置退费利率上限）
   得到挡板试算可退金额

③ 对每笔订单，聚合四表的在途退款：
   refund_bill + rebate_bill + refund_payment + refund_over_irr_rate(SUBMITTED)
   任一有在途则拒绝提交

④ 每笔订单退费上限 = 挡板试算结果 - 四表已退到账合计
   已退到账四表：refund_bill(REFUND_SUCCESS) + rebate_bill(成功) + refund_payment(SUCCESS/PART_SUCCESS) + refund_over_irr_rate(SUCCESS)
   若退费上限 ≤ 0，该订单不可退款，从列表中排除并提示

⑤ 客服填写的退款总额 ≤ 退费上限合计

⑥ 按比例 + 轧差分配：
   前 N-1 笔 = floor(退款总额 × 该单上限 ÷ 上限合计)
   第 N 笔 = 退款总额 - Σ前N-1笔
```

#### 事务内落表

```
事务边界内：
  → 写入 refund 主表（1 条，refund_type = COMPENSATION_REFUND）
  → 写入 refund_payment 表（N 条，每订单 1 条）
  → INSERT refund_over_irr_rate 表（N 条）
  → 发起 BPM 审批工作流
```

### 6.4 新增校验项

| 校验项 | 数据来源 | 说明 |
|--------|----------|------|
| 所有订单同一 UID | 提交时查询 | 不一致即拒绝 |
| 退款总额 ≤ 退费上限合计 | 提交时实时计算 | 超限即拒绝 |
| 不存在在途退款 | 四表聚合查询 | 有在途则拒绝并提示订单号 |
| 订单已结清 | `cls_loan.paid_out_type` | 未结清拒绝并提示订单号 |

### 6.5 核心数据表：REFUND_OVER_IRR_RATE

#### 表结构

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | bigint | 主键 |
| `refund_no` | varchar | 退款工单号，关联 refund 主表 |
| `refund_payment_no` | varchar | 退款支付单号，关联 refund_payment 表 |
| `order_no` | varchar | 订单号 |
| `uid` | varchar | 客户 UID |
| `principal` | int | 订单本金（分） |
| `original_irr` | decimal | 原始年化利率（如 0.3599） |
| `rate_limit` | decimal | 提交时生效的退费利率上限（如 0.24） |
| `had_repay_fee` | int | 已收息费总额（分） |
| `max_fee_by_limit` | int | 按退费利率上限最多应收息费（分） |
| `overdue_penalty` | int | 逾期罚息（分） |
| `refunded_at_submit` | int | 提交时四表已退到账合计（分） |
| `refund_limit` | int | 【退款上限】= had_repay_fee - max_fee_by_limit - overdue_penalty - refunded_at_submit（试算退费上限，提交时快照） |
| `should_refund_amount` | int | 【应退】分配给该订单的退款金额（分）= 总额按比例拆分（含轧差）后的金额 |
| `actual_refund_amount` | int | 【已退】实际成功的退款金额（分），由 RefundResultSyncJob 支付结果回写 |
| `refunded_details` | text | 提交时已退到账明细快照（JSON） |
| `in_flight_details` | text | 提交时在途退款明细快照（JSON，提交时必为0） |
| `abandoned_details` | text | 提交时历史废弃明细快照（JSON） |
| `refund_status` | varchar | SUBMITTED → SUCCESS / FAILURE |
| `submitted_at` | datetime | 退款提交时间 |
| `refund_result_at` | datetime | 退款到账/失败时间 |
| `created_at` | datetime | 创建时间 |
| `updated_at` | datetime | 更新时间 |

#### 三字段区别

| 字段 | 含义 | 谁写 | 写入时机 |
|------|------|------|:---:|
| `refund_limit` | 试算退费上限（提交时快照） | 后端计算 | 提交时 INSERT |
| `should_refund_amount` | 本次工单分配给该订单的退款金额 | 后端计算 | 提交时 INSERT |
| `actual_refund_amount` | 支付成功后的实际已退金额 | RefundResultSyncJob | 结果同步时 UPDATE |

#### 写入

```
提交时 INSERT：
  refund_limit          = 试算退费上限
  should_refund_amount  = 总额按比例拆分(含轧差)后的该订单金额
  actual_refund_amount  = NULL
  refund_status         = 'SUBMITTED'

结果同步时 UPDATE：
  actual_refund_amount  = refund_payment.amount（支付成功的金额）
  refund_status         = 'SUCCESS' / 'FAILURE'
  refund_result_at      = 支付完成时间
```

### 6.6 退款到账后数据落表（复用现有）

| 表 | 字段 | 写入内容 |
|------|------|------|
| `cls_loan` | `totCompensateRefund` | 累加本次退款金额 |
| `cls_loan` | `totRefundAmt` | 累加本次退款金额 |
| `cls_loan_log` | `refundType` | `REFUNDED_COMPENSATE` |"""

new_section_6 = """

## 6. 后端处理逻辑

### 6.1 退款类型

在补偿退款一级原因中新增"超费率退款"选项，归属于补偿退款分组，复用现有补偿退款的审批及支付全流程。

### 6.2 退费上限实时查询

当客服选择"超费率退款"类型或订单号列表发生变更时，系统需实时查询并返回每笔订单的：
- 退费上限：按退费利率上限（后台可配）挡板试算的结果
- 超费率退款可退金额：同退费上限
- 超费率退款已退金额：该订单历史上已成功退过的超费率退款合计

### 6.3 退款提交

客服提交时，系统在同一个业务流程内完成以下操作：

**计算与校验**：
1. 校验所有订单是否属于同一个客户，不一致则拒绝
2. 重新执行挡板试算及历史退款聚合，确认退费上限无误
3. 检查每笔订单是否存在处理中的退款，有则拒绝并提示
4. 检查每笔订单是否已结清，未结清则拒绝
5. 确认客服填写的退款总额不超过退费上限合计
6. 按各订单退费上限占比自动分配，最后一笔轧差补齐尾差

**记录落表**：
- 创建一条退款工单（含 BPM 审批信息）
- 创建对应的退款支付记录（每订单一条）
- 写入超费率退款专属记录，包含：退款上限（提交时快照）、本次分配的退款金额、提交时的历史退款明细快照
- 发起 BPM 审批

### 6.4 退款到账后

退款到账后，除更新现有退款记录外，需同步更新超费率退款专属记录中的实际到账金额。

退款金额按现有补偿退款逻辑记录到订单账务数据中。

### 6.5 超费率退款专属记录所需内容

- 退款工单号、退款支付单号、订单号、客户标识
- 订单本金、原始年化利率、本次生效的退费利率上限
- 计算公式中各分项的快照：已收息费、挡板最多应收、逾期罚息、提交时已退到账合计
- 退款上限（提交时试算快照）
- 应退金额（本次分配到的退款金额）
- 实际已退金额（退款到账后回写）
- 退款状态：已提交 → 已到账 / 已失败
- 提交时的历史退款明细（已到账/处理中/已废弃三类明细的快照）"""
content = content.replace(old_section_6_start, new_section_6)

# 13. Section 7 — remove technical references
old = "- 模块一：独立的计算查询工具，不落表。计算历史已退时需纳入 `refund_over_irr_rate` 中 `refund_status=SUCCESS` 的记录\n- 模块二：在补偿退款页面操作，提交时自行实时计算并落表"
new = "- 模块一：独立的计算查询工具，不落表\n- 模块二：在补偿退款页面操作，提交时实时计算并记录"
content = content.replace(old, new)

# 14. Section 9 — remove field references
old = """超费率退款提交后，`refund_over_irr_rate.refund_status = SUBMITTED`：

- 若该订单再次被模块一试算，该笔 `should_refund_amount` 以"在途退款"计入并扣减可退金额
- 若该订单再次被提交退款（任意来源），四表聚合查询在途状态，有则拦截"""
new = """超费率退款提交后，该订单处于"处理中"状态：

- 若该订单再次被模块一试算，该笔退款以"在途退款"计入并扣减可退金额
- 若该订单再次被提交退款（任意来源），需检查是否存在处理中的退款，有则拦截"""
content = content.replace(old, new)

# 15. Section 10 — remove technical references
old = """| 支付失败 | `refund_payment.status = FAILURE`，同步更新 `refund_over_irr_rate.refund_status = FAILURE`，BPM 工单标记失败 |
| 支付部分成功 | `PART_SUCCESS` 按全量入账（与现有行为一致），`actual_refund_amount` = 全量，差额不自动补退 |"""
new = """| 支付失败 | 退款记录标记失败，BPM 工单标记失败，需人工跟进 |
| 支付部分成功 | 按申请全量入账（与现有行为一致），差额不自动补退 |"""
content = content.replace(old, new)

# 16. Also clean up the flow diagram's text — remove specific table/enum names, but keep the diagram shape
old = """│  │ refund +      │     │ 同一流程      │     │ 同一路由      │            │
│  │ refund_payment│     │              │     │              │            │
│  │ + 新表 ★      │     │              │     │              │            │"""
new = """│  │ 退款工单 +    │     │ 同一流程      │     │ 同一路由      │            │
│  │ 退款支付单    │     │              │     │              │            │
│  │ + 新记录 ★    │     │              │     │              │            │"""
content = content.replace(old, new)

old = """│    2. 退款一级原因新增 REFUND_OVER_IRR_RATE"""
new = """│    2. 退款一级原因新增"超费率退款"选项"""
content = content.replace(old, new)

old = """│    6. 新表 REFUND_OVER_IRR_RATE，退款上限/应退/已退 三字段分离"""
new = """│    6. 新增超费率退款专属记录，退款上限/应退/已退 三字段分离"""
content = content.replace(old, new)

old = "## 5. 退款历史数据来源\n\n系统在试算时需从以下退款来源聚合该订单的历史退款记录："
new = """## 5. 退款历史数据来源

系统在试算时需从以下退款来源聚合该订单的历史退款记录："""
content = content.replace(old, new)

with open(path, 'w') as f:
    f.write(content)

print('OK, cleaned. New length:', len(content))
