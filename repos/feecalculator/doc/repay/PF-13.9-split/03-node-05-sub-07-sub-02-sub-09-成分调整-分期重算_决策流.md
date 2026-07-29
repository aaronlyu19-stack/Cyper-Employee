# 成分调整-分期重算 决策流

- 类型: `SUB_FLOW`，执行模式: `ALL`
- 子流程节点数: 4

## 流程图

```mermaid
flowchart TD
    N0(["开始节点"])
    N1["成分调整-分期重算"]
    N2[["等额本息按日计息 决策流"]]
    N3["重算分期调整值计算"]
    N0 --> N1
    N1 --> N2
    N2 --> N3
```

## 节点详情

### 开始节点

- 类型: `START`

### 成分调整-分期重算

- 类型: `RULE`，执行模式: `ALL`

**规则集: 成分调整-分期重算** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 初始化 | `无条件` | `INNER.LEND_TRIAL.TEMP.trialPlans.Clear();<br/>INNER.LEND_TRIAL.TEMP.recalcRepaymentDates.Clear();<br/>INNER.LEND_TRIAL.totalStage = 0;` |
| 获取还款日期 | `from plan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.couponRepayPlanListNew<br/>where ToInteger(plan.stageNo) >= INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].dueRepayStageNo` | `INNER.LEND_TRIAL.TEMP.recalcRepaymentDates.Append(plan.repaymentDate);` |
| 获取还款总分期数 | `from plan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.couponRepayPlanListNew<br/>where ToInteger(plan.stageNo) > INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].dueRepayStageNo` | `INNER.LEND_TRIAL.totalStage += 1;` |
| 等额本息按日计息-入参组装 | `无条件` | `INNER.LEND_TRIAL.lendDate = INPUT.REPAY.repayDate<br/>INNER.LEND_TRIAL.calcAnnualFeeRate = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.capitalIrr<br/>INNER.LEND_TRIAL.principal = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.leftTotPrincipal` |

### 等额本息按日计息 决策流

> 子决策流（包含 10 个节点），详见对应文档。

### 重算分期调整值计算

- 类型: `RULE`，执行模式: `ALL`

**规则集: 重算分期备份** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 重算分期备份清空 | `无条件` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.freePayTrialPlans.Clear()` |
| 重算分期备份 | `from trialPlan in OUTPUT.LEND.trialPlans` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.freePayTrialPlans.Append(freePayTrialPlans with {<br/>		principal = trialPlan.principal,<br/>		interest = trialPlan.interest,<br/>		warrantyFee = trialPlan.warrantyFee,<br/>		stageNo = trialPlan.stageNo,<br/>		repaymentDate = trialPlan.repaymentDate<br/>	}<br/>)` |

**规则集: 重算分期调整值计算** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 重算分期调整值计算 | `无条件` | `from trialPlan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.freePayTrialPlans<br/>from plan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.freePayPlansList<br/>where ToInteger(trialPlan.stageNo) == ToInteger(plan.stageNo) - ToInteger(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].dueRepayStageNo)<br/>update plan.freePaycomponentMap = freePaycomponentMap with {<br/>	PRINCIPAL = PRINCIPAL with {<br/>		origAmount = plan.freePaycomponentMap.PRINCIPAL.origAmount,<br/>        coupAmount = 0,<br/>        adjustCoupAmount = 0,<br/>        adjustAmount = plan.freePaycomponentMap.PRINCIPAL.origAmount - trialPlan.principal,<br/>        repayAmount = 0<br/>    },<br/>	FEE = FEE with {<br/>		origAmount = plan.freePaycomponentMap.FEE.origAmount,<br/>        coupAmount = plan.freePaycomponentMap.FEE.coupAmount,<br/>        adjustCoupAmount = plan.freePaycomponentMap.FEE.adjustCoupAmount,<br/>        adjustAmount = plan.freePaycomponentMap.FEE.origAmount - trialPlan.interest,<br/>        repayAmount = 0<br/>    },<br/>    WARRANTY_FEE = WARRANTY_FEE with {<br/>		origAmount = plan.freePaycomponentMap.WARRANTY_FEE.origAmount,<br/>        coupAmount = plan.freePaycomponentMap.WARRANTY_FEE.coupAmount,<br/>        adjustCoupAmount = plan.freePaycomponentMap.WARRANTY_FEE.adjustCoupAmount,<br/>        adjustAmount = plan.freePaycomponentMap.WARRANTY_FEE.origAmount - trialPlan.warrantyFee,<br/>        repayAmount = 0<br/>    },<br/>    EARLY_SETTLE_FEE = EARLY_SETTLE_FEE with {<br/>		origAmount = plan.freePaycomponentMap.EARLY_SETTLE_FEE.origAmount,<br/>        coupAmount = 0,<br/>        adjustCoupAmount = 0,<br/>        adjustAmount = 0,<br/>        repayAmount = 0<br/>    },<br/>    INTEREST = INTEREST with {<br/>		origAmount = plan.freePaycomponentMap.INTEREST.origAmount,<br/>        coupAmount = 0,<br/>        adjustCoupAmount = 0,<br/>        adjustAmount = 0,<br/>        repayAmount = 0<br/>    },<br/>    LATE_FEE = LATE_FEE with {<br/>		origAmount = plan.freePaycomponentMap.LATE_FEE.origAmount,<br/>        coupAmount = 0,<br/>        adjustCoupAmount = 0,<br/>        adjustAmount = 0,<br/>        repayAmount = 0<br/>    },<br/>    MERCHANT_FEE = MERCHANT_FEE with {<br/>		origAmount = plan.freePaycomponentMap.MERCHANT_FEE.origAmount,<br/>        coupAmount = 0,<br/>        adjustCoupAmount = 0,<br/>        adjustAmount = 0,<br/>        repayAmount = 0<br/>    },<br/>    COMPOUND_INTEREST = COMPOUND_INTEREST with {<br/>		origAmount = plan.freePaycomponentMap.COMPOUND_INTEREST.origAmount,<br/>        coupAmount = 0,<br/>        adjustCoupAmount = 0,<br/>        adjustAmount = 0,<br/>        repayAmount = 0<br/>    }<br/>}` |
