# 提前结清（还款试算） 决策流

- 类型: `SUB_FLOW`，执行模式: `ALL`
- 子流程节点数: 10

## 流程图

```mermaid
flowchart TD
    N0(["开始节点"])
    N1{"提前结清状态初始化"}
    N2[/"end"\]
    N3[["成分调整-新优惠券 决策流"]]
    N4{"提前结清参数初始化"}
    N5[["IRR挡板（提前结清） 决策流"]]
    N6[["IRR按日计息（提前结清） 决策流"]]
    N7[["全收（提前结清） 决策流"]]
    N8[["客户定价挡板（提前结清） 决策流"]]
    N9[["APR（提前结清） 决策流"]]
    N0 --> N1
    N1 -->|"!INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EAR..."| N2
    N1 -->|"INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARL..."| N3
    N3 --> N4
    N4 -->|"INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARL..."| N5
    N4 -->|"INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARL..."| N6
    N4 -->|"INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARL..."| N7
    N4 -->|"INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARL..."| N8
    N4 -->|"INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARL..."| N9
    N5 --> N2
    N6 --> N2
    N7 --> N2
    N8 --> N2
    N9 --> N2
```

## 分支条件汇总

| 源节点 | 目标节点 | 条件 |
|--------|----------|------|
| 提前结清状态初始化 | end | `!INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].isEarlySettle` |
| 提前结清状态初始化 | 成分调整-新优惠券 决策流 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].isEarlySettle` |
| 提前结清参数初始化 | IRR挡板（提前结清） 决策流 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].settleType ==  CONSTANTS.REPAY.earlySettleFeeRule.EARLY_SETTLE_BY_HIGHEST_IRR` |
| 提前结清参数初始化 | IRR按日计息（提前结清） 决策流 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].settleType ==  CONSTANTS.REPAY.earlySettleFeeRule.EARLY_SETTLE_BY_DAY` |
| 提前结清参数初始化 | 全收（提前结清） 决策流 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].settleType ==  CONSTANTS.REPAY.earlySettleFeeRule.EARLY_SETTLE_BY_FULL` |
| 提前结清参数初始化 | 客户定价挡板（提前结清） 决策流 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].settleType ==  CONSTANTS.REPAY.earlySettleFeeRule.EARLY_SETTLE_BY_TAC` |
| 提前结清参数初始化 | APR（提前结清） 决策流 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].settleType ==  CONSTANTS.REPAY.earlySettleFeeRule.EARLY_SETTLE_BY_APR` |

## 节点详情

### 开始节点

- 类型: `START`

### 提前结清状态初始化

- 类型: `RULE`，执行模式: `EXCLUSIVE`

**规则集: 提前结清状态初始化** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 提前结清状态初始化 | `无条件` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlySettleType = <br/>CONSTANTS.REPAY.earlySettleType.NOT_EARLY_SETTLE` |
| 处理的分期号 | `无条件` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].dueRepayStageNo =<br/>from plan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].baseRepayPlanList<br/>where plan.repaymentDate >= INPUT.REPAY.repayDate<br/>compute Min(ToInteger(plan.stageNo))` |
| 请求提前结清类型变更 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayTrialOrderConfigs.bankEarlySettleInfo.bankEarlySettle<br/>and INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlySettleJudgeType != CONSTANTS.REPAY.earlySettleJudgeType.PRINCIPAL_AND_FEE_AND_WARRANTY_IN_SETTLE` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlySettleJudgeType = CONSTANTS.REPAY.earlySettleJudgeType.PRINCIPAL_AND_FEE` |
| 变动明细清空 | `无条件` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.adjustRepayPlanList.Clear()` |
| 变动明细预处理 | `from plan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].baseRepayPlanList` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.adjustRepayPlanList.Append(adjustRepayPlanList with {<br/>    orderNo = plan.orderNo,<br/>    stageNo = plan.stageNo,<br/>    stmtNo = plan.stmtNo,<br/>    stagePlanNo = plan.stagePlanNo,<br/>    repaymentDate = plan.repaymentDate,<br/>    adjustAdjustAmountInfoBo = adjustAdjustAmountInfoBo with {<br/>        FEE = FEE with {<br/>            preValue = plan.baseAdjustAmountInfoBo.FEE.preValue,<br/>            postValue = plan.baseAdjustAmountInfoBo.FEE.postValue,<br/>            changeValue = plan.baseAdjustAmountInfoBo.FEE.changeValue,<br/>            preLeftValue = plan.baseAdjustAmountInfoBo.FEE.preLeftValue,<br/>            postLeftValue = plan.baseAdjustAmountInfoBo.FEE.postLeftValue,<br/>            changeLeftValue = plan.baseAdjustAmountInfoBo.FEE.changeLeftValue,<br/>            repayCouponDownValue = plan.baseAdjustAmountInfoBo.FEE.repayCouponDownValue,<br/>            repayCouponReverseValue = plan.baseAdjustAmountInfoBo.FEE.repayCouponReverseValue,<br/>            preRebateValue = plan.baseAdjustAmountInfoBo.FEE.preRebateValue,<br/>            postRebateValue = plan.baseAdjustAmountInfoBo.FEE.postRebateValue,<br/>            changeRebateValue = plan.baseAdjustAmountInfoBo.FEE.changeRebateValue,<br/>            reduceValue = plan.baseAdjustAmountInfoBo.FEE.reduceValue,<br/>            repayValue = plan.baseAdjustAmountInfoBo.FEE.repayValue     <br/>        },<br/>        WARRANTY_FEE = WARRANTY_FEE with {<br/>            preValue = plan.baseAdjustAmountInfoBo.WARRANTY_FEE.preValue,<br/>            postValue = plan.baseAdjustAmountInfoBo.WARRANTY_FEE.postValue,<br/>            changeValue = plan.baseAdjustAmountInfoBo.WARRANTY_FEE.changeValue,<br/>            preLeftValue = plan.baseAdjustAmountInfoBo.WARRANTY_FEE.preLeftValue,<br/>            postLeftValue = plan.baseAdjustAmountInfoBo.WARRANTY_FEE.postLeftValue,<br/>            changeLeftValue = plan.baseAdjustAmountInfoBo.WARRANTY_FEE.changeLeftValue,<br/>            repayCouponDownValue = plan.baseAdjustAmountInfoBo.WARRANTY_FEE.repayCouponDownValue,<br/>            repayCouponReverseValue = plan.baseAdjustAmountInfoBo.WARRANTY_FEE.repayCouponReverseValue,<br/>            preRebateValue = plan.baseAdjustAmountInfoBo.WARRANTY_FEE.preRebateValue,<br/>            postRebateValue = plan.baseAdjustAmountInfoBo.WARRANTY_FEE.postRebateValue,<br/>            changeRebateValue = plan.baseAdjustAmountInfoBo.WARRANTY_FEE.changeRebateValue,<br/>            reduceValue = plan.baseAdjustAmountInfoBo.WARRANTY_FEE.reduceValue,<br/>            repayValue = plan.baseAdjustAmountInfoBo.WARRANTY_FEE.repayValue     <br/>        },<br/>        EARLY_SETTLE_FEE = EARLY_SETTLE_FEE with {<br/>            preValue = plan.baseAdjustAmountInfoBo.EARLY_SETTLE_FEE.preValue,<br/>            postValue = plan.baseAdjustAmountInfoBo.EARLY_SETTLE_FEE.postValue,<br/>            changeValue = plan.baseAdjustAmountInfoBo.EARLY_SETTLE_FEE.changeValue,<br/>            preLeftValue = plan.baseAdjustAmountInfoBo.EARLY_SETTLE_FEE.preLeftValue,<br/>            postLeftValue = plan.baseAdjustAmountInfoBo.EARLY_SETTLE_FEE.postLeftValue,<br/>            changeLeftValue = plan.baseAdjustAmountInfoBo.EARLY_SETTLE_FEE.changeLeftValue,<br/>            repayCouponDownValue = plan.baseAdjustAmountInfoBo.EARLY_SETTLE_FEE.repayCouponDownValue,<br/>            repayCouponReverseValue = plan.baseAdjustAmountInfoBo.EARLY_SETTLE_FEE.repayCouponReverseValue,<br/>            preRebateValue = plan.baseAdjustAmountInfoBo.EARLY_SETTLE_FEE.preRebateValue,<br/>            postRebateValue = plan.baseAdjustAmountInfoBo.EARLY_SETTLE_FEE.postRebateValue,<br/>            changeRebateValue = plan.baseAdjustAmountInfoBo.EARLY_SETTLE_FEE.changeRebateValue,<br/>            reduceValue = plan.baseAdjustAmountInfoBo.EARLY_SETTLE_FEE.reduceValue,<br/>            repayValue = plan.baseAdjustAmountInfoBo.EARLY_SETTLE_FEE.repayValue        <br/>        },<br/>        PRINCIPAL = PRINCIPAL with {<br/>            preValue = plan.baseAdjustAmountInfoBo.PRINCIPAL.preValue,<br/>            postValue = plan.baseAdjustAmountInfoBo.PRINCIPAL.postValue,<br/>            changeValue = plan.baseAdjustAmountInfoBo.PRINCIPAL.changeValue,<br/>            preLeftValue = plan.baseAdjustAmountInfoBo.PRINCIPAL.preLeftValue,<br/>            postLeftValue = plan.baseAdjustAmountInfoBo.PRINCIPAL.postLeftValue,<br/>            changeLeftValue = plan.baseAdjustAmountInfoBo.PRINCIPAL.changeLeftValue,<br/>            repayCouponDownValue = plan.baseAdjustAmountInfoBo.PRINCIPAL.repayCouponDownValue,<br/>            repayCouponReverseValue = plan.baseAdjustAmountInfoBo.PRINCIPAL.repayCouponReverseValue,<br/>            preRebateValue = plan.baseAdjustAmountInfoBo.PRINCIPAL.preRebateValue,<br/>            postRebateValue = plan.baseAdjustAmountInfoBo.PRINCIPAL.postRebateValue,<br/>            changeRebateValue = plan.baseAdjustAmountInfoBo.PRINCIPAL.changeRebateValue,<br/>            reduceValue = plan.baseAdjustAmountInfoBo.PRINCIPAL.reduceValue,<br/>            repayValue = plan.baseAdjustAmountInfoBo.PRINCIPAL.repayValue<br/>        },<br/>        INTEREST = INTEREST with {<br/>            preValue = plan.baseAdjustAmountInfoBo.INTEREST.preValue,<br/>            postValue = plan.baseAdjustAmountInfoBo.INTEREST.postValue,<br/>            changeValue = plan.baseAdjustAmountInfoBo.INTEREST.changeValue,<br/>            preLeftValue = plan.baseAdjustAmountInfoBo.INTEREST.preLeftValue,<br/>            postLeftValue = plan.baseAdjustAmountInfoBo.INTEREST.postLeftValue,<br/>            changeLeftValue = plan.baseAdjustAmountInfoBo.INTEREST.changeLeftValue,<br/>            repayCouponDownValue = plan.baseAdjustAmountInfoBo.INTEREST.repayCouponDownValue,<br/>            repayCouponReverseValue = plan.baseAdjustAmountInfoBo.INTEREST.repayCouponReverseValue,<br/>            preRebateValue = plan.baseAdjustAmountInfoBo.INTEREST.preRebateValue,<br/>            postRebateValue = plan.baseAdjustAmountInfoBo.INTEREST.postRebateValue,<br/>            changeRebateValue = plan.baseAdjustAmountInfoBo.INTEREST.changeRebateValue,<br/>            reduceValue = plan.baseAdjustAmountInfoBo.INTEREST.reduceValue,<br/>            repayValue = plan.baseAdjustAmountInfoBo.INTEREST.repayValue<br/>        },<br/>        LATE_FEE = LATE_FEE with {<br/>            preValue = plan.baseAdjustAmountInfoBo.LATE_FEE.preValue,<br/>            postValue = plan.baseAdjustAmountInfoBo.LATE_FEE.postValue,<br/>            changeValue = plan.baseAdjustAmountInfoBo.LATE_FEE.changeValue,<br/>            preLeftValue = plan.baseAdjustAmountInfoBo.LATE_FEE.preLeftValue,<br/>            postLeftValue = plan.baseAdjustAmountInfoBo.LATE_FEE.postLeftValue,<br/>            changeLeftValue = plan.baseAdjustAmountInfoBo.LATE_FEE.changeLeftValue,<br/>            repayCouponDownValue = plan.baseAdjustAmountInfoBo.LATE_FEE.repayCouponDownValue,<br/>            repayCouponReverseValue = plan.baseAdjustAmountInfoBo.LATE_FEE.repayCouponReverseValue,<br/>            preRebateValue = plan.baseAdjustAmountInfoBo.LATE_FEE.preRebateValue,<br/>            postRebateValue = plan.baseAdjustAmountInfoBo.LATE_FEE.postRebateValue,<br/>            changeRebateValue = plan.baseAdjustAmountInfoBo.LATE_FEE.changeRebateValue,<br/>            reduceValue = plan.baseAdjustAmountInfoBo.LATE_FEE.reduceValue,<br/>            repayValue = plan.baseAdjustAmountInfoBo.LATE_FEE.repayValue<br/>        },<br/>        MERCHANT_FEE = MERCHANT_FEE with {<br/>            preValue = plan.baseAdjustAmountInfoBo.MERCHANT_FEE.preValue,<br/>            postValue = plan.baseAdjustAmountInfoBo.MERCHANT_FEE.postValue,<br/>            changeValue = plan.baseAdjustAmountInfoBo.MERCHANT_FEE.changeValue,<br/>            preLeftValue = plan.baseAdjustAmountInfoBo.MERCHANT_FEE.preLeftValue,<br/>            postLeftValue = plan.baseAdjustAmountInfoBo.MERCHANT_FEE.postLeftValue,<br/>            changeLeftValue = plan.baseAdjustAmountInfoBo.MERCHANT_FEE.changeLeftValue,<br/>            repayCouponDownValue = plan.baseAdjustAmountInfoBo.MERCHANT_FEE.repayCouponDownValue,<br/>            repayCouponReverseValue = plan.baseAdjustAmountInfoBo.MERCHANT_FEE.repayCouponReverseValue,<br/>            preRebateValue = plan.baseAdjustAmountInfoBo.MERCHANT_FEE.preRebateValue,<br/>            postRebateValue = plan.baseAdjustAmountInfoBo.MERCHANT_FEE.postRebateValue,<br/>            changeRebateValue = plan.baseAdjustAmountInfoBo.MERCHANT_FEE.changeRebateValue,<br/>            reduceValue = plan.baseAdjustAmountInfoBo.MERCHANT_FEE.reduceValue,<br/>            repayValue = plan.baseAdjustAmountInfoBo.MERCHANT_FEE.repayValue<br/>        },<br/>        AMOUNT = AMOUNT with {<br/>            preValue = plan.baseAdjustAmountInfoBo.AMOUNT.preValue,<br/>            postValue = plan.baseAdjustAmountInfoBo.AMOUNT.postValue,<br/>            changeValue = plan.baseAdjustAmountInfoBo.AMOUNT.changeValue,<br/>            preLeftValue = plan.baseAdjustAmountInfoBo.AMOUNT.preLeftValue,<br/>            postLeftValue = plan.baseAdjustAmountInfoBo.AMOUNT.postLeftValue,<br/>            changeLeftValue = plan.baseAdjustAmountInfoBo.AMOUNT.changeLeftValue,<br/>            repayCouponDownValue = plan.baseAdjustAmountInfoBo.AMOUNT.repayCouponDownValue,<br/>            repayCouponReverseValue = plan.baseAdjustAmountInfoBo.AMOUNT.repayCouponReverseValue,<br/>            preRebateValue = plan.baseAdjustAmountInfoBo.AMOUNT.preRebateValue,<br/>            postRebateValue = plan.baseAdjustAmountInfoBo.AMOUNT.postRebateValue,<br/>            changeRebateValue = plan.baseAdjustAmountInfoBo.AMOUNT.changeRebateValue,<br/>            reduceValue = plan.baseAdjustAmountInfoBo.AMOUNT.reduceValue,<br/>            repayValue = plan.baseAdjustAmountInfoBo.AMOUNT.repayValue<br/>        },<br/>        COMPOUND_INTEREST = COMPOUND_INTEREST with {<br/>            preValue = plan.baseAdjustAmountInfoBo.COMPOUND_INTEREST.preValue,<br/>            postValue = plan.baseAdjustAmountInfoBo.COMPOUND_INTEREST.postValue,<br/>            changeValue = plan.baseAdjustAmountInfoBo.COMPOUND_INTEREST.changeValue,<br/>            preLeftValue = plan.baseAdjustAmountInfoBo.COMPOUND_INTEREST.preLeftValue,<br/>            postLeftValue = plan.baseAdjustAmountInfoBo.COMPOUND_INTEREST.postLeftValue,<br/>            changeLeftValue = plan.baseAdjustAmountInfoBo.COMPOUND_INTEREST.changeLeftValue,<br/>            repayCouponDownValue = plan.baseAdjustAmountInfoBo.COMPOUND_INTEREST.repayCouponDownValue,<br/>            repayCouponReverseValue = plan.baseAdjustAmountInfoBo.COMPOUND_INTEREST.repayCouponReverseValue,<br/>            preRebateValue = plan.baseAdjustAmountInfoBo.COMPOUND_INTEREST.preRebateValue,<br/>            postRebateValue = plan.baseAdjustAmountInfoBo.COMPOUND_INTEREST.postRebateValue,<br/>            changeRebateValue = plan.baseAdjustAmountInfoBo.COMPOUND_INTEREST.changeRebateValue,<br/>            reduceValue = plan.baseAdjustAmountInfoBo.COMPOUND_INTEREST.reduceValue,<br/>            repayValue = plan.baseAdjustAmountInfoBo.COMPOUND_INTEREST.repayValue<br/>        }<br/>	}<br/>})` |

### end

- 类型: `SCRIPT`，执行模式: `ALL`

_(无规则配置)_

### 成分调整-新优惠券 决策流

> 子决策流（包含 5 个节点），详见对应文档。

### 提前结清参数初始化

- 类型: `RULE`，执行模式: `EXCLUSIVE`

**规则集: 初始化** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 数据初始化 | `无条件` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].needRepayAmount = 0<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].needRepayPrincipalAndFee = 0<br/>` |

**规则集: 还款免息标识初始化** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 还款免息标识初始化 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayFreeIntInd == ""` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayFreeIntInd = "N"` |
| 还款免息标识初始化1 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].retrieveAfterAdvSettle == ""` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].retrieveAfterAdvSettle = "Y"` |

### IRR挡板（提前结清） 决策流

> 子决策流（包含 13 个节点），详见对应文档。

### IRR按日计息（提前结清） 决策流

> 子决策流（包含 8 个节点），详见对应文档。

### 全收（提前结清） 决策流

> 子决策流（包含 3 个节点），详见对应文档。

### 客户定价挡板（提前结清） 决策流

> 子决策流（包含 8 个节点），详见对应文档。

### APR（提前结清） 决策流

> 子决策流（包含 4 个节点），详见对应文档。
