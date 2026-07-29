# IRR按日计息（提前结清） 决策流

## 概述

- 配置大小: 55257 字符
- 子节点数: 15
- 规则集数: 11
- 规则数: 23
- 表达式数: 0
- 条件数: 30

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
| 8 | 调整金额计算 | RULE |
| 9 | 空行动项 | SCRIPT |
| 10 | 提前结清-调整值变动 决策流 | SUB_FLOW |
| 11 | 开始节点 | START |
| 12 | 成分变动 | RULE |
| 13 | 子成分计算逻辑 | RULE |
| 14 | 原始金额计算-还款免息逻辑(空决策) | SCRIPT |
| 15 | 调整金额计算-首期免息 | RULE |

### 规则集

- 费率初始化
- 获取提前结清分期
- 计算使用天数
- 计算免息天数
- 资方试算初始化
- 计算原始金额
- 调整金额计算
- 成分变动明细清空
- 成分变动
- 子保费金额计算
- 调整金额计算-首期免息

### 规则明细

- 费率初始化
- 获取分期提前结清分期数
- 获取提前结清分期信息
- 首期计算
- 非首期计算
- 计息天数（以结息日期重算）
- 校验
- 计算免息天数
- 资方试算提前结清标示初始化
- 资方试算初始化
- 原始未还总本金
- 提前结清首期应还金额初始化
- 提前结清首期应还金额
- 计算临时区域清空
- 调整金额计算入参
- 调整金额计算
- 调整金额赋值
- 结息后剩余息费计算
- 成分变动明细清空
- 首期成分变动
- 非首期成分变动
- 子保费金额计算
- 调整金额计算-首期免息

### 流转条件

**条件 1:**
```
INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayFreeIntInd != \"Y\" or
INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].retrieveAfterAdvSettle != \"N\"
```

**条件 2:**
```
INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayFreeIntInd == \"Y\" 
&& INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].retrieveAfterAdvSettle == \"N\"
```

**条件 3:**
```
INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].subComponentType.Count() == 0
```

**条件 4:**
```
INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].subComponentType.Contains(CONSTANTS.REPAY.componentType.WARRANTY_FEE)
```

**条件 5:**
```
INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo == 1
```

**条件 6:**
```
INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo > 1
```

**条件 7:**
```

```

**条件 8:**
```
true
```

**条件 9:**
```
from order in INPUT.REPAY.orderList
where order.orderNo == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].orderNo
```

**条件 10:**
```
from order in INPUT.REPAY.orderList
where order.orderNo == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].orderNo
from plan in order.originalStagePlanList
where ToInteger(plan.stageNo) == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo-1
```

**条件 11:**
```
INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo == 1
```

**条件 12:**
```
INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo > 1
```

**条件 13:**
```
INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].lastSettleDate.Year != 1
```

**条件 14:**
```
INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].lastSettleDate.Year != 1 
and
INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.useDay != INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].processInfo.realUseDay
```

**条件 15:**
```
INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayTrialOrderConfigs.amountItemChangeBo.val > 0
and INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayTrialOrderConfigs.amountItemChangeBo.componentsEnumList.Count() > 0
and INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo == 1
```

_(共 30 个条件, 仅显示前 15 个)_

