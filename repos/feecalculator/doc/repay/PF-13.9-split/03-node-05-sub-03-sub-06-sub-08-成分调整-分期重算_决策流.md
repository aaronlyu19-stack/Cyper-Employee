# 成分调整-分期重算 决策流

- 类型: `SUB_FLOW`，执行模式: `ALL`
- 子流程节点数: 13

## 流程图

```mermaid
flowchart TD
    N0(["开始节点"])
    N1[/"空行动项"\]
    N2["分期重算-对资"]
    N3[["等额本息按日计息 决策流"]]
    N4["重算计划备份"]
    N5["分期重算-对客"]
    N6[["等额本息按日计息 决策流"]]
    N7["非回灌-计算保费"]
    N8["重算分期调整值计算"]
    N9["回灌-计算保费"]
    N10["回灌分期调整值计算"]
    N11[["成分调整-尾差处理(灵活还款) 决策流"]]
    N12["回灌计划备份"]
    N0 --> N1
    N1 -->|"INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARL..."| N2
    N1 -->|"INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARL..."| N11
    N2 --> N3
    N3 --> N4
    N4 --> N5
    N5 --> N6
    N6 -->|"INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARL..."| N7
    N6 -->|"INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARL..."| N9
    N7 --> N8
    N9 --> N10
    N11 --> N12
    N12 --> N5
```

## 分支条件汇总

| 源节点 | 目标节点 | 条件 |
|--------|----------|------|
| 空行动项 | 分期重算-对资 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].baseBankRepayPlans.Count() == 0` |
| 空行动项 | 成分调整-尾差处理(灵活还款) 决策流 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].baseBankRepayPlans.Count() > 0` |
| 等额本息按日计息 决策流 | 非回灌-计算保费 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].baseBankRepayPlans.Count() == 0` |
| 等额本息按日计息 决策流 | 回灌-计算保费 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].baseBankRepayPlans.Count() > 0` |

## 节点详情

### 开始节点

- 类型: `START`

### 空行动项

- 类型: `SCRIPT`，执行模式: `EXCLUSIVE`

_(无规则配置)_

### 分期重算-对资

- 类型: `RULE`，执行模式: `ALL`

**规则集: 成分调整-分期重算** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 初始化 | `无条件` | `INNER.LEND_TRIAL.TEMP.trialPlans.Clear();<br/>INNER.LEND_TRIAL.TEMP.recalcRepaymentDates.Clear();<br/>INNER.LEND_TRIAL.totalStage = 1;` |
| 获取还款日期 | `from plan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.couponRepayPlanListNew<br/>where ToInteger(plan.stageNo) >= INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].dueRepayStageNo` | `INNER.LEND_TRIAL.TEMP.recalcRepaymentDates.Append(plan.repaymentDate);` |
| 第一期还款 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].dueRepayStageNo == 1` | `INNER.LEND_TRIAL.TEMP.recalcRepaymentDates.Append(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].firstInterestDate);<br/>INNER.LEND_TRIAL.lendDate = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].firstInterestDate` |
| 非第一期还款 | `from plan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.couponRepayPlanListNew<br/>where ToInteger(plan.stageNo) == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].dueRepayStageNo - 1` | `INNER.LEND_TRIAL.TEMP.recalcRepaymentDates.Append(plan.repaymentDate);<br/>INNER.LEND_TRIAL.lendDate = plan.repaymentDate` |
| 获取还款总分期数 | `from plan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.couponRepayPlanListNew<br/>where ToInteger(plan.stageNo) > INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].dueRepayStageNo` | `INNER.LEND_TRIAL.totalStage += 1;` |
| 等额本息按日计息-入参组装 | `无条件` | `INNER.LEND_TRIAL.calcAnnualFeeRate = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.capitalIrr<br/>INNER.LEND_TRIAL.principal = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.leftTotPrincipal` |

### 等额本息按日计息 决策流

> 子决策流（包含 10 个节点），详见对应文档。

### 重算计划备份

- 类型: `RULE`，执行模式: `ALL`

**规则集: 重算计划备份** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 重算分期备份清空 | `无条件` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.freePayTrialPlans.Clear()` |
| 重算计划备份 | `from trialPlan in OUTPUT.LEND.trialPlans` | `//剩余未还金额<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.freePayTrialPlans.Append(freePayTrialPlans with {<br/>		principal = trialPlan.principal,<br/>		interest = trialPlan.interest,<br/>		stageNo = trialPlan.stageNo,<br/>		repaymentDate = trialPlan.repaymentDate<br/>	}<br/>)` |

### 分期重算-对客

- 类型: `RULE`，执行模式: `ALL`

**规则集: 分期重算-对客** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 分期重算-对资 | `无条件` | `INNER.LEND_TRIAL.TEMP.trialPlans.Clear();<br/>INNER.LEND_TRIAL.TEMP.recalcRepaymentDates.Clear();<br/>INNER.LEND_TRIAL.totalStage = 1;` |
| 获取还款日期 | `from plan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.couponRepayPlanListNew<br/>where ToInteger(plan.stageNo) >= INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].dueRepayStageNo` | `INNER.LEND_TRIAL.TEMP.recalcRepaymentDates.Append(plan.repaymentDate);` |
| 第一期还款 | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].dueRepayStageNo == 1` | `INNER.LEND_TRIAL.TEMP.recalcRepaymentDates.Append(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].firstInterestDate);<br/>INNER.LEND_TRIAL.lendDate = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].firstInterestDate` |
| 非第一期还款 | `from plan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.couponRepayPlanListNew<br/>where ToInteger(plan.stageNo) == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].dueRepayStageNo - 1` | `INNER.LEND_TRIAL.TEMP.recalcRepaymentDates.Append(plan.repaymentDate);<br/>INNER.LEND_TRIAL.lendDate = plan.repaymentDate` |
| 获取还款总分期数 | `from plan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.couponRepayPlanListNew<br/>where ToInteger(plan.stageNo) > INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].dueRepayStageNo` | `INNER.LEND_TRIAL.totalStage += 1;` |
| 等额本息按日计息-入参组装 | `无条件` | `INNER.LEND_TRIAL.calcAnnualFeeRate = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.annualFeeRate<br/>INNER.LEND_TRIAL.principal = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.leftTotPrincipal` |

### 等额本息按日计息 决策流

> 子决策流（包含 10 个节点），详见对应文档。

### 非回灌-计算保费

- 类型: `RULE`，执行模式: `ALL`

**规则集: 重算结果处理-非回灌** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 重算结果处理-非回灌 | `无条件` | `from trialPlan in OUTPUT.LEND.trialPlans<br/>from freePlan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.freePayTrialPlans<br/>where trialPlan.stageNo == freePlan.stageNo<br/>update {<br/>		//剩余保费计算<br/>		freePlan.warrantyFee = trialPlan.interest + trialPlan.principal - freePlan.interest - freePlan.principal<br/>}` |

### 重算分期调整值计算

- 类型: `RULE`，执行模式: `ALL`

**规则集: 重算分期调整值计算** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 重算分期调整值计算-当前分期 | `无条件` | `from plan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.freePayPlansList<br/>where ToInteger(plan.stageNo) == ToInteger(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].dueRepayStageNo)<br/>from trialPlan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.freePayTrialPlans<br/>where ToInteger(trialPlan.stageNo) == ToInteger(plan.stageNo) - ToInteger(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].dueRepayStageNo) + 1<br/>//优惠冲销金额处理<br/>from coupPlan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.couponRepayPlanListNew<br/>where ToInteger(coupPlan.stageNo) == ToInteger(plan.stageNo)<br/>update plan.freePaycomponentMap = freePaycomponentMap with {<br/>	//本息保adjustAmount = 客账原始应还 - （剩余原始应还 + 当期应收 + 历史已还） <br/>	PRINCIPAL = PRINCIPAL with {<br/>		origAmount = plan.freePaycomponentMap.PRINCIPAL.origAmount,<br/>        coupAmount = 0,<br/>        adjustAmount = plan.freePaycomponentMap.PRINCIPAL.origAmount - trialPlan.principal -<br/>		INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.receivePrincipal -<br/>		INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curPaidPrincipal,<br/>        repayAmount = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.receivePrincipal<br/>    },<br/>	FEE = FEE with {<br/>		origAmount = plan.freePaycomponentMap.FEE.origAmount - INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.receiveFee,<br/>        coupAmount = coupPlan.couponFee,<br/>		adjustCoupAmount = coupPlan.couponAmountInfoNewBo.FEE.repayCouponDownValue,<br/>        adjustAmount = plan.freePaycomponentMap.FEE.origAmount - trialPlan.interest - <br/>		INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.receiveFee - <br/>		INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curPaidFee,<br/>        repayAmount = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.receiveFee<br/>    },<br/>    WARRANTY_FEE = WARRANTY_FEE with {<br/>		origAmount = plan.freePaycomponentMap.WARRANTY_FEE.origAmount,<br/>        coupAmount = coupPlan.couponGuarFee,<br/>		adjustCoupAmount = coupPlan.couponAmountInfoNewBo.WARRANTY_FEE.repayCouponDownValue,<br/>        adjustAmount = plan.freePaycomponentMap.WARRANTY_FEE.origAmount - trialPlan.warrantyFee - <br/>		INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.receiveWarranty -<br/>		INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curPaidWarranty,<br/>        repayAmount = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.receiveWarranty<br/>    },<br/>    EARLY_SETTLE_FEE = EARLY_SETTLE_FEE with {<br/>		origAmount = plan.freePaycomponentMap.EARLY_SETTLE_FEE.origAmount,<br/>        coupAmount = 0,<br/>        adjustAmount = 0,<br/>        repayAmount = 0<br/>    },<br/>    INTEREST = INTEREST with {<br/>		origAmount = plan.freePaycomponentMap.INTEREST.origAmount,<br/>        coupAmount = 0,<br/>        adjustAmount = 0,<br/>        repayAmount = 0<br/>    },<br/>    LATE_FEE = LATE_FEE with {<br/>		origAmount = plan.freePaycomponentMap.LATE_FEE.origAmount,<br/>        coupAmount = 0,<br/>        adjustAmount = 0,<br/>        repayAmount = 0<br/>    },<br/>    MERCHANT_FEE = MERCHANT_FEE with {<br/>		origAmount = plan.freePaycomponentMap.MERCHANT_FEE.origAmount,<br/>        coupAmount = 0,<br/>        adjustAmount = 0,<br/>        repayAmount = 0<br/>    },<br/>    COMPOUND_INTEREST = COMPOUND_INTEREST with {<br/>		origAmount = plan.freePaycomponentMap.COMPOUND_INTEREST.origAmount,<br/>        coupAmount = 0,<br/>        adjustAmount = 0,<br/>        repayAmount = 0<br/>    }<br/>}` |
| 重算分期调整值计算-未来分期 | `无条件` | `from plan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.freePayPlansList<br/>from trialPlan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.freePayTrialPlans<br/>where ToInteger(trialPlan.stageNo) == ToInteger(plan.stageNo) - ToInteger(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].dueRepayStageNo) + 1<br/>and ToInteger(trialPlan.stageNo) > 1<br/>//优惠冲销金额处理<br/>from coupPlan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.couponRepayPlanListNew<br/>where ToInteger(coupPlan.stageNo) == ToInteger(plan.stageNo)<br/>update plan.freePaycomponentMap = freePaycomponentMap with {<br/>	PRINCIPAL = PRINCIPAL with {<br/>		origAmount = plan.freePaycomponentMap.PRINCIPAL.origAmount,<br/>        coupAmount = 0,<br/>        adjustAmount = plan.freePaycomponentMap.PRINCIPAL.origAmount - trialPlan.principal,<br/>        repayAmount = 0<br/>    },<br/>	FEE = FEE with {<br/>		origAmount = plan.freePaycomponentMap.FEE.origAmount,<br/>        coupAmount = coupPlan.couponFee,<br/>		adjustCoupAmount = coupPlan.couponAmountInfoNewBo.FEE.repayCouponDownValue,<br/>        adjustAmount = plan.freePaycomponentMap.FEE.origAmount - trialPlan.interest,<br/>        repayAmount = 0<br/>    },<br/>    WARRANTY_FEE = WARRANTY_FEE with {<br/>		origAmount = plan.freePaycomponentMap.WARRANTY_FEE.origAmount,<br/>        coupAmount = coupPlan.couponGuarFee,<br/>		adjustCoupAmount = coupPlan.couponAmountInfoNewBo.WARRANTY_FEE.repayCouponDownValue,<br/>        adjustAmount = plan.freePaycomponentMap.WARRANTY_FEE.origAmount - trialPlan.warrantyFee,<br/>        repayAmount = 0<br/>    },<br/>    EARLY_SETTLE_FEE = EARLY_SETTLE_FEE with {<br/>		origAmount = plan.freePaycomponentMap.EARLY_SETTLE_FEE.origAmount,<br/>        coupAmount = 0,<br/>        adjustAmount = 0,<br/>        repayAmount = 0<br/>    },<br/>    INTEREST = INTEREST with {<br/>		origAmount = plan.freePaycomponentMap.INTEREST.origAmount,<br/>        coupAmount = 0,<br/>        adjustAmount = 0,<br/>        repayAmount = 0<br/>    },<br/>    LATE_FEE = LATE_FEE with {<br/>		origAmount = plan.freePaycomponentMap.LATE_FEE.origAmount,<br/>        coupAmount = 0,<br/>        adjustAmount = 0,<br/>        repayAmount = 0<br/>    },<br/>    MERCHANT_FEE = MERCHANT_FEE with {<br/>		origAmount = plan.freePaycomponentMap.MERCHANT_FEE.origAmount,<br/>        coupAmount = 0,<br/>        adjustAmount = 0,<br/>        repayAmount = 0<br/>    },<br/>    COMPOUND_INTEREST = COMPOUND_INTEREST with {<br/>		origAmount = plan.freePaycomponentMap.COMPOUND_INTEREST.origAmount,<br/>        coupAmount = 0,<br/>        adjustAmount = 0,<br/>        repayAmount = 0<br/>    }<br/>}` |

### 回灌-计算保费

- 类型: `RULE`，执行模式: `ALL`

**规则集: 回灌-计算保费** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 回灌-计算保费-当期 | `无条件` | `from trialPlan in OUTPUT.LEND.trialPlans<br/>where ToInteger(trialPlan.stageNo) == 1<br/>from freePlan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.freePayTrialPlans<br/>where trialPlan.stageNo == freePlan.stageNo - ToInteger(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].dueRepayStageNo) + 1<br/>update {<br/>		//剩余保费计算<br/>		freePlan.warrantyFee = trialPlan.interest + trialPlan.principal - freePlan.interest - freePlan.principal +<br/>		INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.receivePrincipal +<br/>		INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.receiveFee +<br/>		INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curPaidPrincipal +<br/>		INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curPaidFee<br/>}` |
| 回灌-计算保费-未来期 | `无条件` | `from trialPlan in OUTPUT.LEND.trialPlans<br/>where ToInteger(trialPlan.stageNo) > 1<br/>from freePlan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.freePayTrialPlans<br/>where trialPlan.stageNo == freePlan.stageNo - ToInteger(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].dueRepayStageNo) + 1<br/>update {<br/>		freePlan.warrantyFee = trialPlan.interest + trialPlan.principal - freePlan.interest - freePlan.principal<br/>}` |
| 回灌-计算保费-未来期(担保费负值特殊处理) | `无条件` | `from freePlan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.freePayTrialPlans<br/>where freePlan.warrantyFee < 0<br/>update {<br/>		freePlan.warrantyFee = 0<br/>}` |

### 回灌分期调整值计算

- 类型: `RULE`，执行模式: `ALL`

**规则集: 回灌分期调整值计算** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 回灌分期调整值计算-当前分期 | `无条件` | `from plan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.freePayPlansList<br/>where ToInteger(plan.stageNo) == ToInteger(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].dueRepayStageNo)<br/>from trialPlan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.freePayTrialPlans<br/>where ToInteger(trialPlan.stageNo) == ToInteger(plan.stageNo)<br/>//优惠冲销金额处理<br/>from coupPlan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.couponRepayPlanListNew<br/>where ToInteger(coupPlan.stageNo) == ToInteger(plan.stageNo)<br/>update plan.freePaycomponentMap = freePaycomponentMap with {<br/>	//本息adjustAmount = 客账原始应还 - 资方原始应还<br/>	//担保费adjustAmount = 客账原始应还 - （剩余原始应还 + 当期应收 + 历史已还） <br/>	PRINCIPAL = PRINCIPAL with {<br/>		origAmount = plan.freePaycomponentMap.PRINCIPAL.origAmount,<br/>        coupAmount = 0,<br/>        adjustAmount = plan.freePaycomponentMap.PRINCIPAL.origAmount - trialPlan.principal,<br/>        repayAmount = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.receivePrincipal<br/>    },<br/>	FEE = FEE with {<br/>		origAmount = plan.freePaycomponentMap.FEE.origAmount,<br/>        coupAmount = coupPlan.couponFee,<br/>		adjustCoupAmount = coupPlan.couponAmountInfoNewBo.FEE.repayCouponDownValue,<br/>        adjustAmount = plan.freePaycomponentMap.FEE.origAmount - trialPlan.interest,<br/>        repayAmount = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.receiveFee<br/>    },<br/>    WARRANTY_FEE = WARRANTY_FEE with {<br/>		origAmount = plan.freePaycomponentMap.WARRANTY_FEE.origAmount,<br/>        coupAmount = coupPlan.couponGuarFee,<br/>		adjustCoupAmount = coupPlan.couponAmountInfoNewBo.WARRANTY_FEE.repayCouponDownValue,<br/>		adjustAmount = plan.freePaycomponentMap.WARRANTY_FEE.origAmount - trialPlan.warrantyFee - <br/>		INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.receiveWarranty -<br/>		INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.curPaidWarranty,<br/>        repayAmount = INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.receiveWarranty<br/>    },<br/>    EARLY_SETTLE_FEE = EARLY_SETTLE_FEE with {<br/>		origAmount = plan.freePaycomponentMap.EARLY_SETTLE_FEE.origAmount,<br/>        coupAmount = 0,<br/>        adjustAmount = 0,<br/>        repayAmount = 0<br/>    },<br/>    INTEREST = INTEREST with {<br/>		origAmount = plan.freePaycomponentMap.INTEREST.origAmount,<br/>        coupAmount = 0,<br/>        adjustAmount = 0,<br/>        repayAmount = 0<br/>    },<br/>    LATE_FEE = LATE_FEE with {<br/>		origAmount = plan.freePaycomponentMap.LATE_FEE.origAmount,<br/>        coupAmount = 0,<br/>        adjustAmount = 0,<br/>        repayAmount = 0<br/>    },<br/>    MERCHANT_FEE = MERCHANT_FEE with {<br/>		origAmount = plan.freePaycomponentMap.MERCHANT_FEE.origAmount,<br/>        coupAmount = 0,<br/>        adjustAmount = 0,<br/>        repayAmount = 0<br/>    },<br/>    COMPOUND_INTEREST = COMPOUND_INTEREST with {<br/>		origAmount = plan.freePaycomponentMap.COMPOUND_INTEREST.origAmount,<br/>        coupAmount = 0,<br/>        adjustAmount = 0,<br/>        repayAmount = 0<br/>    }<br/>}` |
| 回灌分期调整值计算-未来分期 | `无条件` | `from plan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.freePayPlansList<br/>from trialPlan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.freePayTrialPlans<br/>where ToInteger(trialPlan.stageNo) == ToInteger(plan.stageNo)<br/>and ToInteger(trialPlan.stageNo) > ToInteger(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].dueRepayStageNo)<br/>//优惠冲销金额处理<br/>from coupPlan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.couponRepayPlanListNew<br/>where ToInteger(coupPlan.stageNo) == ToInteger(plan.stageNo)<br/>update plan.freePaycomponentMap = freePaycomponentMap with {<br/>	PRINCIPAL = PRINCIPAL with {<br/>		origAmount = plan.freePaycomponentMap.PRINCIPAL.origAmount,<br/>        coupAmount = 0,<br/>        adjustAmount = plan.freePaycomponentMap.PRINCIPAL.origAmount - trialPlan.principal,<br/>        repayAmount = 0<br/>    },<br/>	FEE = FEE with {<br/>		origAmount = plan.freePaycomponentMap.FEE.origAmount,<br/>        coupAmount = coupPlan.couponFee,<br/>		adjustCoupAmount = coupPlan.couponAmountInfoNewBo.FEE.repayCouponDownValue,<br/>        adjustAmount = plan.freePaycomponentMap.FEE.origAmount - trialPlan.interest,<br/>        repayAmount = 0<br/>    },<br/>    WARRANTY_FEE = WARRANTY_FEE with {<br/>		origAmount = plan.freePaycomponentMap.WARRANTY_FEE.origAmount,<br/>        coupAmount = coupPlan.couponGuarFee,<br/>		adjustCoupAmount = coupPlan.couponAmountInfoNewBo.WARRANTY_FEE.repayCouponDownValue,<br/>        adjustAmount = plan.freePaycomponentMap.WARRANTY_FEE.origAmount - trialPlan.warrantyFee,<br/>        repayAmount = 0<br/>    },<br/>    EARLY_SETTLE_FEE = EARLY_SETTLE_FEE with {<br/>		origAmount = plan.freePaycomponentMap.EARLY_SETTLE_FEE.origAmount,<br/>        coupAmount = 0,<br/>        adjustAmount = 0,<br/>        repayAmount = 0<br/>    },<br/>    INTEREST = INTEREST with {<br/>		origAmount = plan.freePaycomponentMap.INTEREST.origAmount,<br/>        coupAmount = 0,<br/>        adjustAmount = 0,<br/>        repayAmount = 0<br/>    },<br/>    LATE_FEE = LATE_FEE with {<br/>		origAmount = plan.freePaycomponentMap.LATE_FEE.origAmount,<br/>        coupAmount = 0,<br/>        adjustAmount = 0,<br/>        repayAmount = 0<br/>    },<br/>    MERCHANT_FEE = MERCHANT_FEE with {<br/>		origAmount = plan.freePaycomponentMap.MERCHANT_FEE.origAmount,<br/>        coupAmount = 0,<br/>        adjustAmount = 0,<br/>        repayAmount = 0<br/>    },<br/>    COMPOUND_INTEREST = COMPOUND_INTEREST with {<br/>		origAmount = plan.freePaycomponentMap.COMPOUND_INTEREST.origAmount,<br/>        coupAmount = 0,<br/>        adjustAmount = 0,<br/>        repayAmount = 0<br/>    }<br/>}` |

### 成分调整-尾差处理(灵活还款) 决策流

> 子决策流（包含 2 个节点），详见对应文档。

### 回灌计划备份

- 类型: `RULE`，执行模式: `ALL`

**规则集: 回灌计划备份** (mode=ALL)

| 规则 | 条件 | 动作 |
|------|------|------|
| 回灌计划备份 | `无条件` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.freePayTrialPlans.Clear()` |
| 回灌计划备份1 | `from bankPlan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].baseBankRepayPlans` | `//amount为原始应还金额<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.freePayTrialPlans.Append(freePayTrialPlans with {<br/>		principal = bankPlan.componentAmountMap.PRINCIPAL.amount,<br/>		interest = bankPlan.componentAmountMap.FEE.amount,<br/>		stageNo = bankPlan.stageNo<br/>	}<br/>)` |
| 本息应收计算-已资方为准 | `from bankPlan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].baseBankRepayPlans<br/>where ToInteger(bankPlan.stageNo) == ToInteger(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].dueRepayStageNo)` | `INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.receivePrincipal = bankPlan.componentAmountMap.PRINCIPAL.repayAmount<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.receiveFee = bankPlan.componentAmountMap.FEE.repayAmount<br/>//保费兜底逻辑<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.receiveWarranty = <br/>Min(INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.schdReceiveTotAmt, INNER.REPAY_EARLYSETTLE.repayAmount) -<br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.receivePrincipal - <br/>INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.receiveFee` |
