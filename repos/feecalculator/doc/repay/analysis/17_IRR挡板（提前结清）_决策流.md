# IRR挡板（提前结清） 决策流

## 概述

- 配置大小: 82273 字符
- 子节点数: 44
- 规则集数: 25
- 规则数: 54
- 表达式数: 0
- 条件数: 73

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
| 8 | 等额本息入参初始化 | RULE |
| 9 | 借款分期计划计算-分期制本息计算 决策流 | SUB_FLOW |
| 10 | 开始节点 | START |
| 11 | 首期还款日计算 | RULE |
| 12 | 首期利息计算 | RULE |
| 13 | 等额本息 决策流 | SUB_FLOW |
| 14 | 开始节点 | START |
| 15 | 等额本息 | RULE |
| 16 | 参数初始化 | SCRIPT |
| 17 | 分期循环处理 | RULE |
| 18 | 等额本息计算并赋值-非最后一期 | RULE |
| 19 | 结果分期赋值 | RULE |
| 20 | 循环参数增加 | SCRIPT |
| 21 | 等额本息计算赋值-最后一期 | RULE |
| 22 | 循环初始化 | SCRIPT |
| 23 | 交易分期数据调整 | RULE |
| 24 | 单期账单 | RULE |
| 25 | 结果赋值 | RULE |
| 26 | 挡板分期计划备份 | RULE |
| 27 | 原始金额计算 | RULE |
| 28 | 调整金额计算 | RULE |
| 29 | 空行动项 | SCRIPT |
| 30 | 子成分计算逻辑 | RULE |
| 31 | 提前结清-调整值变动 决策流 | SUB_FLOW |
| 32 | 开始节点 | START |
| 33 | 成分变动 | RULE |
| 34 | 原始金额计算-还款免息逻辑 | RULE |
| 35 | 调整金额计算-首期免息 | RULE |
| 36 | 等额本息 决策流 | SUB_FLOW |
| 37 | 开始节点 | START |
| 38 | 等额本息 | RULE |
| 39 | 参数初始化 | SCRIPT |
| 40 | 分期循环处理 | RULE |
| 41 | 等额本息计算并赋值-非最后一期 | RULE |
| 42 | 结果分期赋值 | RULE |
| 43 | 循环参数增加 | SCRIPT |
| 44 | 等额本息计算赋值-最后一期 | RULE |

### 规则集

- 费率初始化
- 获取提前结清分期
- 计算使用天数
- 计算免息天数
- 资方试算初始化
- 等额本息入参初始化
- 首期还款日计算
- 首期利息计算
- 等额本息计算并赋值-非最后一期
- 结果分期赋值
- 等额本息赋值-最后一期
- 交易分期数据调整
- 单期账单
- 结果赋值
- 挡板分期计划备份
- 计算原始金额
- 调整金额计算
- 子保费计算逻辑
- 成分变动明细清空
- 成分变动
- 还款免息逻辑
- 调整金额计算-首期免息
- 等额本息计算并赋值-非最后一期
- 结果分期赋值
- 等额本息赋值-最后一期

### 规则明细

- 费率初始化
- 获取分期提前结清分期数
- 获取提前结清分期信息
- 首期计算
- 非首期计算
- 计息天数（以结息日计算）
- 校验
- 计算免息天数
- 资方试算提前结清标示初始化
- 资方试算初始化
- 等额本息入参初始化
- 等额本息入参初始化
- 当月账单日前（还款日为当月）
- 当月账单日后（还款日为下月）
- 还款日在出账日前(跨月，需再加一个月)
- 首期利息计算
- 等额本息计算-非最后一期
- 结果分期赋值
- true
- 交易分期数据调整（首期金额）
- 交易分期数据调整（还款日）
- 单期账单
- 结果赋值
- 挡板分期计划备份
- 原始已还息费-历史期
- 原始已还息费-当期及未来期
- 原始未还总息费
- 原始未还总息费1
- 原始未还总本金
- 挡板剩余未还总本金
- 挡板已还息费
- 提前结清首期应还金额初始化
- 提前结清首期应还金额
- 计算临时区域清空
- 调整金额计算入参
- 调整金额计算
- 调整金额赋值
- 剩余息费计算
- 提前结清总应收
- 提前结清手续费
- 子保费1金额计算
- 子保费1金额计算-兜底
- 子保费2金额计算-默认
- 子保费2金额计算-兜底
- 成分变动明细清空
- 首期成分变动
- 非首期成分变动
- 已还金额初始化
- 原始已还息费
- 挡板已还息费
- 调整金额计算-首期免息
- 等额本息计算-非最后一期
- 结果分期赋值
- true

### 流转条件

**条件 1:**
```
INPUT.REPAY.isBill

```

**条件 2:**
```
!INPUT.REPAY.isBill
```

**条件 3:**
```
INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayFreeIntInd != \"Y\" or
INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].retrieveAfterAdvSettle != \"N\"
```

**条件 4:**
```
INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].repayFreeIntInd == \"Y\" 
&& INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].retrieveAfterAdvSettle == \"N\"
```

**条件 5:**
```
INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].subComponentType.Contains(CONSTANTS.REPAY.componentType.WARRANTY_FEE)
```

**条件 6:**
```
INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].subComponentType.Count() == 0
```

**条件 7:**
```
INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo > 1
```

**条件 8:**
```
INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo == 1
```

**条件 9:**
```

```

**条件 10:**
```
true
```

**条件 11:**
```
from order in INPUT.REPAY.orderList
where order.orderNo == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].orderNo
```

**条件 12:**
```
from order in INPUT.REPAY.orderList
where order.orderNo == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].orderNo
from plan in order.originalStagePlanList
where ToInteger(plan.stageNo) == INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo-1
```

**条件 13:**
```
INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo == 1
```

**条件 14:**
```
INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].earlyStageNo > 1
```

**条件 15:**
```
INNER.REPAY_EARLYSETTLE.orderInfo[INNER.REPAY_EARLYSETTLE.orderNum].lastSettleDate.Year != 1
```

_(共 73 个条件, 仅显示前 15 个)_

