# feecalculator - 费用计算器（调账模块）

## 基本信息

- **仓库地址：** `git@gitlab.caijj.net:yanfayibu/server-trade/feecalculator.git`
- **工作区路径：** `repos/feecalculator/`
- **核心入口：** `POST /feecalculator/adjustOrder/v1`
- **FeignClient：** `AdjustOrderFeignClient.adjustOrderV1()`

## 定位

调账的"算盘"——纯内存计算引擎。给定总金额 + 订单分期结构 + 成分优先级，算出每个分期每个成分该调多少。**无 DB、无 MQ、无外部 RPC**，幂等纯函数。

## 架构

```
AdjustOrderCalculateController          ← HTTP 入口
    ↓
AdjustOrderV1Factory                   ← 工厂，按 DirectionEnum 路由
    ↓
AdjustOrderV1Service (abstract)         ← 模板方法基类
    ├── AdjustOrderDownV1Service        ← 调减策略
    └── AdjustOrderUpV1Service          ← 调增策略
```

## 核心类

| 文件 | 职责 |
|------|------|
| `AdjustOrderCalculateController.java` | HTTP 入口，校验 direction ≠ null |
| `AdjustOrderV1Factory.java` | 工厂，Spring 自动收集子类，按 DirectionEnum 索引 |
| `AdjustOrderV1Service.java` | 抽象基类，`adjust()` 定义完整模板流程 |
| `AdjustOrderDownV1Service.java` | 调减策略（金额来源=余额×百分比） |
| `AdjustOrderUpV1Service.java` | 调增策略（金额来源=累计调减额） |
| `AdjustOrderContext.java` | 上下文：amount / leftAmount / actualAmount |
| `PlanAdjustComponentOrderV1.java` | 成分优先级配置 DTO |

## 主流程（`adjust()`）

```
1. validateParam()           — DOWN: 每期必须有 planAdjustComponentV1s
                               UP: amount ≤ 累计已调减总额
2. new AdjustOrderContext()  — leftAmount = amount
3. sort(orders)              — 按最早还款日排序
4. getComponents()           — 成分优先级列表
5. sortPlanInfoList()        — 分期排序
6. for each order:
      if TRANSVERSE: adjustAndComponentsPriority()  — 分期优先
      else:          adjustAndPlanPriority()         — 成分优先(默认)
7. getSubComAdjustDetail()   — WARRANTY_FEE 子成分拆分
8. assert leftAmount == 0    — 钱必须分干净
```

## 两种策略对比

| 维度 | 调减 (DOWN) | 调增 (UP) |
|------|------------|----------|
| 金额来源 | 剩余未还 × 百分比 | 累计已调减额 |
| 订单排序 | 最早还款日升序 | 最晚还款日降序（反转） |
| 分期排序 | 第1期→末期 | 末期→第1期（反转） |
| 成分顺序 | LATE_FEE升序（先调滞纳金） | FEE降序（先恢复手续费） |
| 前置校验 | 每期有调整比例 | amount ≤ 累计调减总额 |

## 调减核心公式

```java
// computeAdjustAmt(leftAmt, percent, totalAdjustLeftAmt)
adj = ceil(leftAmt × percent / 100)    // 向上取整
adj = max(min(totalAdjustLeftAmt, adj), 0)  // 不超过剩余金额
```

## 两种维度

| 维度 | 外层循环 | 内层循环 | 语义 |
|------|---------|---------|------|
| LONGITUDINAL（纵向，默认） | 成分 | 分期 | 一个成分扫完所有分期 |
| TRANSVERSE（横向） | 分期 | 成分 | 一个分期扫完所有成分 |

调增的两种维度实现相同（都调同一个 `adjustPlan()`），差异仅在调减。

## 排序规则

- **订单排序**：`OrderInfoV1.compareTo()` — 按最早还款日升序，相同时按借款日升序
- **分期排序**：调减按期数升序，调增按期数降序
- **成分排序**：由配置 `feecalculator_adjust_component_order` 控制

## 成分优先级配置

配置键：`feecalculator_adjust_component_order`（`Configs.adjustComponentOrders`）

代码默认值（生产环境额外加了 AMC_FEE）：

| 优先级 | 成分 | 调减含义 | 调增含义 |
|--------|------|---------|---------|
| 1 | LATE_FEE | 最先调减 | 最后调增 |
| 2 | INTEREST | ↑ | ↓ |
| 3 | EARLY_SETTLE_FEE | ↑ | ↓ |
| 4 | AMC_FEE（生产配置） | ↑ | ↓ |
| 5 | WARRANTY_FEE | ↑ | ↓ |
| 6 | FEE | 最后调减 | 最先调增 |

## WARRANTY_FEE 子成分拆分逻辑

```
DOWN: 先扣 WARRANTY_FEE_OUT → 再扣 WARRANTY_FEE_IN
UP:   先恢复 WARRANTY_FEE_IN → 再恢复 WARRANTY_FEE_OUT

adjustOutAmount = min(warrantyFee调减额, 剩余切点外保费)
adjustInAmount  = warrantyFee调减额 - adjustOutAmount
```

## 多订单拆分机制

**核心：所有订单共享一个 `AdjustOrderContext`（一个 `leftAmount`）。**

```java
AdjustOrderContext context = new AdjustOrderContext(req.getAmount()); // 只创建一次

for (OrderInfoV1 order : orders) {  // 按还款日升序
    adjustAndPlanPriority(context, planInfoV1s, components);
    // 订单1 消费 leftAmount → leftAmount 减少
    // 订单2 消费剩余 → 继续减少
    // 直到 leftAmount == 0
}
```

原则：先到先得，`leftAmount == 0` 后所有后续订单分配 0。

## 异常

| 异常 | 触发 |
|------|------|
| "调整类型不能为null" | direction 为空 |
| "分期成分调整比例不能为空" | DOWN 时某期缺 planAdjustComponentV1s |
| "调整金额不能大于已调减总金额" | UP 超限 |
| "计划调整金额不正确" | 循环结束 leftAmount ≠ 0 |

---

# 提前结清算费模块

## 架构

```
RepayTrialService                  ← 还款试算主流程中调用
    ↓
EarlySettleCalculatorMethodFactory ← 工厂，按 EarlySettleFeeRuleEnum 路由
    ↓
EarlySettleCalculatorMethod (interface)
    ├── EarlySettleFeeByDayImpl    ← 按日计息
    ├── EarlySettleByFullImpl      ← 全收（不减免）
    ├── EarlySettleByHighestIrr    ← IRR 挡板
    └── EarlySettleByAprImpl       ← APR 挡板
```

## 六种策略枚举

```java
EARLY_SETTLE_BY_DAY          // 按日计息
EARLY_SETTLE_BY_HIGHEST_IRR  // 按IRR挡板（36%）
EARLY_SETTLE_BY_FULL         // 全收（不减）
EARLY_SETTLE_BY_APR          // 按APR挡板
EARLY_SETTLE_BY_TAC          // 按策略（配置驱动）
EARLY_SETTLE_BY_FREE_PAY     // 灵活还款按定价计息
```

Factory 注册四种实现，TAC 和 FREE_PAY 走额外处理。

## 判断是否提前结清 (`isEarlySettle`)

五个条件全部满足：
1. 还款日 < 最后一期还款日
2. 还款分期包含最后一期
3. 待还分期无已计算的提前结清手续费
4. 还款分期都不逾期
5. 原始未结清分期数 == 还款分期数（全部一次还清）

## 四种策略详解

### 按日计息 (EarlySettleFeeByDayImpl)

剩余本金 × 日利率 × 占用天数，后续期数息费全免。

```
占用天数:
  首期: (还款日 - 起息日) + 1
  非首期: 还款日 - 上一期还款日

剩余本金: startStage 及之后所有分期本金之和

对客息费 = 剩余本金 × 定价年化 × usedDays / 365
资方利息 = 剩余本金 × 资金成本年化 × usedDays / 365

利息 = min(资方利息, 当期剩余利息)
保费 = min(当期剩余保费, 对客息费 - 资方利息)
```

### 全收 (EarlySettleByFullImpl)

不减免，仅处理资方收取逻辑（distributeBankFee）。

### IRR 挡板 (EarlySettleByHighestIrr)

以 highestIrr（默认36%）重算等额本息计划，超出部分减免：

```
standardAmount = 开始期数前息费 + 剩余本金 × highestIrr × 占用天数/365
originalAmount = 开始期数前息费 + 剩余本金 × 定价利率 × 占用天数/365
needRepayMount = min(standardAmount - originalAmount + 按日计息息费, 订单剩余息费)
```

标准计划通过 `EqualPrincipalAndFeeService.getLendTrialList()` 生成。

### APR 挡板 (EarlySettleByAprImpl)

按 `本金 × 月费率 × 已过期数` 封顶：

```
月费率 = highestIrr / 12
挡板金额 = 本金 × 月费率 × earlySettleStage
needRepayAmount = max(挡板金额 - 已到期息费, 资方利息)
```

保证不低于资方资金成本。

## 金额分配

### distributeFee(earlySettleFee, amount)

1. 提前结清手续费记在第一个待还分期上
2. 利息+保费从各分期按剩余金额比例扣减（先利息、再保费）

### distributeFeeNotReduce(earlySettleFee, fee)

对客不减免：利息调减的同时等额调增保费（内部转移），对客展示总金额不变。

## 提前结清手续费的"三层取小"逻辑

提前结清手续费不是直接算出来的，而是经过三层取小后的**残差**：

```
提前结清手续费 = 应收总额 - 利息 - 保费
                   ↑        ↑      ↑
                取小①    取小②   取小③
```

### 取小①：应收总额 ≤ 订单剩余息费

```java
// 三种策略的应收总额都有上限
needRepayMount = min(公式计算值, 订单剩余息费总额)
```

不能收超过未还的钱。

### 取小②：利息 ≤ 当期剩余利息

```java
// 三种策略统一模式
int fee = Math.min(feeByDay, currentPlan.getLeftFee());
//                 ↑            ↑
//           资金成本应付利息    该期还剩多少利息
```

最多只收当期剩余的利息，哪怕按公式算出来更多。

### 取小③：保费 ≤ min(当期剩余保费, 应收总额-利息)

```java
int warrantyFee = Math.min(
    currentPlan.getLeftWarrantyFee(),  // 该期还剩多少保费
    needRepayAmount - fee               // 应收扣掉利息后还剩多少
);
```

保费不能超当期剩余，也不能超应收总额减去利息后的余额。

### 残差得出早结手续费

```java
int earlySettleFee = needRepayMount - fee - warrantyFee;
```

三层取小后剩下的，自动成为提前结清手续费。如果应收刚好被利息+保费消化完，早结手续费就是 0。

### 硬保护：防止重复收取

```java
if (currentPlan.getLeftPrepaymentFee() > 0) {
    earlySettleFee = 0;  // 原始分期已有提前结清手续费，不再额外收
}
```

### 实例（IRR挡板）

```
当期剩余利息=5000，当期剩余保费=3000，订单剩余息费=80000
feeByDay=4000，amountByDay=7000
standardAmount - originalAmount + amountByDay = 60000

① needRepayMount = min(60000, 80000) = 60000
② fee  = min(4000, 5000) = 4000
③ warrantyFee = min(3000, 7000-4000) = 3000
④ earlySettleFee = 60000 - 4000 - 3000 = 53000 → 530元
```

若当期剩余利息只有 500（但 feeByDay 要 4000）：

```
② fee  = min(4000, 500) = 500          ← 被当期余额砍掉 3500
③ warrantyFee = min(3000, 7000-4000) = 3000
④ earlySettleFee = 60000 - 500 - 3000 = 56500  ← 利息砍掉的自动转为早结手续费
```

**总结：利息被当期余额限制砍掉的金额，自动"转移"成了提前结清手续费。**

## 在试算流程中的位置

```
RepayTrialService:
  transformBo()         → 数据转 BO
  distribution()        → 金额分配到分期（本金优先）
  couponTrialResult()   → 优惠券
  earlySettleTrialResult()  ← ★ 提前结清（此时金额已分配完毕）
    ├─ isEarlySettle()         判断
    ├─ getCalculatorMethod()   选策略
    ├─ earlySettleCalculator() 计算减免
    └─ 判断还款金额是否够：
          PRINCIPAL_AND_FEE: repayAmount >= 剩余本金+利息
          ALL:              repayAmount >= 全部剩余
  buildRepaySplitDetail() → 最终响应
```

## 配置

`SettleConfigs` 类控制结清行为：
- `settlementCalculationMethod` — 结清计算方式
- `costBaffleType` / `costBaffleRate` — 费用挡板类型和费率
- `earlySettleJudgeType` — 提前结清判断规则（PRINCIPAL_AND_FEE / ALL）
- `incomeOrder` — 冲账顺序
- `allowCouponComponents` — 允许用券的成分
