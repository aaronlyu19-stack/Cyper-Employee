# APR（提前结清） 决策流

## 概述

- 配置大小: 49547 字符
- 子节点数: 11
- 规则集数: 9
- 规则数: 26
- 表达式数: 0
- 条件数: 26

## 处理流程

### 节点列表

| 序号 | 节点名称 | 节点类型 |
|------|---------|----------|
| 1 | 开始节点 | START |
| 2 | 公共参数（提前结清） 决策流 | SUB_FLOW |
| 3 | 开始节点 | START |
| 4 | 基础参数 | RULE |
| 5 | 计算使用天数 | RULE |
| 6 | 计算免息天数 | RULE |
| 7 | 资方试算初始化 | RULE |
| 8 | 计算调整值 | RULE |
| 9 | 提前结清-调整值变动 决策流 | SUB_FLOW |
| 10 | 开始节点 | START |
| 11 | 成分变动 | RULE |

### 规则集

- 费率初始化
- 获取提前结清分期
- 计算使用天数
- 计算免息天数
- 资方试算初始化
- 原始金额计算
- 调整金额计算
- 成分变动明细清空
- 成分变动

### 规则明细

- 费率初始化
- 获取分期提前结清分期数
- 获取提前结清分期信息
- 首期计算
- 非首期计算
- 计算免息天数
- 资方试算提前结清标示初始化
- 资方试算初始化
- 月利率计算
- apr挡板应收金额
- 原始已到期息费
- 原始未还总息费
- 原始未还总息费1
- 原始剩余未还总本金
- 提前结清首期应还金额初始化
- 提前结清首期应还金额
- 计算临时区域清空
- 调整金额计算入参
- 调整金额计算
- 调整金额赋值
- 提前结清总应收
- 提前结清手续费
- 提前结清手续费1
- 成分变动明细清空
- 首期成分变动
- 非首期成分变动

### 流转条件

**条件 1:**
```
true
```

**条件 2:**
```
from order in INPUT.REPAY.orderList
where order.orderNo == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].orderNo
```

**条件 3:**
```
from order in INPUT.REPAY.orderList
where order.orderNo == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].orderNo
from plan in order.originalStagePlanList
where ToInteger(plan.stageNo) == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo-1
```

**条件 4:**
```
INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo == 1
```

**条件 5:**
```
INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo > 1
```

**条件 6:**
```
INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayTrialOrderConfigs.amountItemChangeBo.val > 0
and INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayTrialOrderConfigs.amountItemChangeBo.componentsEnumList.Count() > 0
and INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo == 1
```

**条件 7:**
```
true
```

**条件 8:**
```
INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayTrialOrderConfigs.bankEarlySettleInfo.bankEarlySettle
```

**条件 9:**
```
true
```

**条件 10:**
```
true
```

**条件 11:**
```
from order in INPUT.REPAY.orderList
where order.orderNo == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].orderNo
from plan in order.originalStagePlanList
where ToInteger(plan.stageNo) >= INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo
and ToInteger(plan.stageNo) < INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayEarlyStageNo
let postFee = plan.adjustAmountInfoBo.FEE.postValue
let postW = plan.adjustAmountInfoBo.WARRANTY_FEE.postValue  
let postSum = ToInteger(postFee) + ToInteger(postW)
```

**条件 12:**
```
from order in INPUT.REPAY.orderList
where order.orderNo == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].orderNo
from plan in order.originalStagePlanList
where ToInteger(plan.stageNo) < INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo
let unPaidFee = plan.adjustAmountInfoBo.FEE.postLeftValue
let unPaidW = plan.adjustAmountInfoBo.WARRANTY_FEE.postLeftValue
let leftSum = ToInteger(unPaidFee) + ToInteger(unPaidW)
```

**条件 13:**
```
//还款分期第一期提前结清单独统计剩余未还息费--可能因为优惠券优惠了还款第一期
from plan in INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].baseRepayPlanList
where ToInteger(plan.stageNo) >= INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayEarlyStageNo
let unPaidFee = plan.baseAdjustAmountInfoBo.FEE.postLeftValue
let unPaidW = plan.baseAdjustAmountInfoBo.WARRANTY_FEE.postLeftValue
let leftSum = ToInteger(unPaidFee) + ToInteger(unPaidW)
```

**条件 14:**
```
from order in INPUT.REPAY.orderList
where order.orderNo == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].orderNo
from plan in order.originalStagePlanList
where ToInteger(plan.stageNo) >= INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo
let leftPrin = plan.adjustAmountInfoBo.PRINCIPAL.postValue
```

**条件 15:**
```
true
```

_(共 26 个条件, 仅显示前 15 个)_

