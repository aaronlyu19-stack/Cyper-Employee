# RepayTrialService.repaymentTrial 详细设计文档

## 1. 概述

### 1.1 方法定位

`repaymentTrial` 是费用计算器（feecalculator）中**还款试算**的核心接口，负责根据用户的还款请求计算每笔订单/分期的实际应还金额。该方法支持优惠券减免、提前结清减免、溢缴款抵扣等能力。

### 1.2 方法签名

```java
public RepaymentTrialResp repaymentTrial(RepaymentTrialReq repaySplitReq)
```

**所在类：** `cn.caijiajia.feecalculator.service.repaytrial.RepayTrialService`（第91行）

---

## 2. 入参设计

### 2.1 RepaymentTrialReq

| 字段             | 类型                    | 必填 | 说明                         |
|------------------|------------------------|------|------------------------------|
| repayTrialOrders | List\<RepayTrialOrder> | 是   | 还款订单列表（订单制还款使用）  |
| repayDate        | Date                   | 是   | 还款日期                      |
| coupon           | List\<DiscountCoupon>  | 否   | 优惠券信息列表                 |
| repayAmount      | Integer                | 是   | 本次还款金额（单位：分）        |
| overPayAmount    | Integer                | 否   | 溢缴款金额（单位：分）          |
| isBill           | Boolean                | 是   | 是否是账期制                   |

### 2.2 RepayTrialOrder（订单维度）

每个订单包含：
- `orderNo` — 订单号
- `repayStagePlans` — 待还分期计划列表（`List<RepayTrialPlan>`）
- `originalStagePlans` — 原始分期计划列表（`List<OrdersInfo.PlanInfo>`），用于提前结清计算
- `earlySettleFeeRule` — 提前结清手续费计算规则
- `earlySettleJudgeType` — 提前结清判断类型
- `totalStage` — 总期数
- `principal` — 总本金
- `firstInterestDate` — 首期计息日
- `annualFeeRate` — 年费率
- `bankEarlySettleInfo` — 银行提前结清信息
- `repayTrialConfigs` — 试算配置（冲账顺序、优惠券可减免成分等）

### 2.3 RepayTrialPlan（分期维度）

每个分期包含各成分金额：`leftPrincipal`、`leftFee`、`leftWarrantyFee`、`leftInterest`、`leftLateFee`、`leftEarlySettleFee`、`leftAmount`（剩余总金额）等。

---

## 3. 出参设计

### 3.1 RepaymentTrialResp

| 字段              | 类型                     | 说明                                          |
|-------------------|--------------------------|-----------------------------------------------|
| totalAmount       | Integer                  | 总应还金额（所有分期 leftAmount 之和，减免前）   |
| realTotalAmount   | Integer                  | 实际总应还金额（所有明细 realRepayAmount 之和）   |
| repayAmount       | Integer                  | 输入的期望还款金额                              |
| repaySplitDetails | List\<RepaySplitDetail>  | 还款拆分明细列表（无券+各券各一条）              |

### 3.2 RepaySplitDetail（拆分明细）

| 字段                 | 说明                                |
|----------------------|-------------------------------------|
| realRepayAmount      | 银行卡需支付金额                     |
| overRepayAmount      | 溢缴款使用金额                       |
| coupon               | 对应的优惠券（无券场景为null）         |
| couponDownAmount     | 优惠券减免总金额                     |
| repayTrialOrderResps | 订单维度试算结果列表                  |

### 3.3 RepayTrialOrderResp（订单维度响应）

包含：`totalAmount`、`repayAmount`、`repayPrincipal`、`repayFee`、`repayWarrantyFee`、`repayEarlySettleFee`、`isEarlySettle`、`couponReduceAmount`、`overRepayAmount`、`cardRepayAmount`、`earlySettleFeeRule`、`bankEarlySettleInfo` 等。

---

## 4. 核心处理流程（Mermaid）

### 4.1 主流程

```mermaid
flowchart TD
    START([repaymentTrial 入口]) --> A[构建 originalOrderMap<br/>订单号 → 订单对象]
    A --> B[遍历所有分期<br/>累加 totalAmount<br/>构建 planOriginLeftAmount]
    B --> C{coupon 是否为空?}

    C -- 为空 --> D1[getNoCouponRepayDetail<br/>无券试算]
    D1 --> E[repaySplitDetails 列表]

    C -- 非空 --> D2[getNoCouponRepayDetail<br/>无券基准结果]
    D2 --> D3[forEach 每张优惠券<br/>独立试算]
    D3 --> E

    E --> F[realTotalAmount =<br/>Σ details.realRepayAmount]
    F --> G[构建 RepaymentTrialResp]
    G --> END([返回])
```

### 4.2 无优惠券试算流程（getNoCouponRepayDetail）

```mermaid
flowchart TD
    START([getNoCouponRepayDetail]) --> A["transformBo()<br/>请求对象 → 内部BO<br/>按还款日期+分期号排序"]
    A --> B["earlySettleTrialResult()<br/>❶ 提前结清减免计算"]
    B --> C["distribution()<br/>❷ 还款金额按冲账顺序<br/>分配到各分期各成分"]
    C --> D["buildRepaySplitDetail()<br/>构建 RepaySplitDetail"]
    D --> END([返回明细])

    style B fill:#f9d,stroke:#333
    style C fill:#bdf,stroke:#333
```

> **关键点：** 无券场景下，**先**提前结清减免 → **再**金额分配。

### 4.3 有优惠券试算流程

```mermaid
flowchart TD
    START([forEach coupon]) --> A["depthCopy(req)<br/>深拷贝请求对象<br/>避免多券间数据污染"]
    A --> B["transformBo()<br/>BO转换"]
    B --> C["distribution()<br/>❶ 还款金额分配"]
    C --> D["couponTrialResult()<br/>❷ 优惠券减免计算"]
    D --> E["reduceOriginalPlanAmount()<br/>❸ 券减免同步到原始分期"]
    E --> F["earlySettleTrialResult()<br/>❹ 提前结清减免"]
    F --> G["buildRepaySplitDetail()<br/>构建 RepaySplitDetail"]
    G --> END([���回明细])

    style C fill:#bdf,stroke:#333
    style D fill:#fda,stroke:#333
    style E fill:#fda,stroke:#333
    style F fill:#f9d,stroke:#333
```

> **关键点：** 有券场景下，**先**分配金额 → **再**券减免 → **最后**提前结清。与无券流程顺序不同。

### 4.4 有券 vs 无券执行顺序对比

```mermaid
flowchart LR
    subgraph 无券流程
        direction TB
        N1["transformBo"] --> N2["提前结清减免"]
        N2 --> N3["金额分配"]
        N3 --> N4["构建明细"]
    end

    subgraph 有券流程
        direction TB
        Y1["transformBo"] --> Y2["金额分配"]
        Y2 --> Y3["优惠券减免"]
        Y3 --> Y4["同步原始分期"]
        Y4 --> Y5["提前结清减免"]
        Y5 --> Y6["构建明细"]
    end
```

---

## 5. 子流程详细设计

### 5.1 BO转换（transformBo）

**目的：** 将请求���参 `List<RepayTrialOrder>` 转为内部业务对象 `List<RepayTrialOrderBo>`。

**处理逻辑：**
1. 将每个订单的每个分期计划拆为独立的 `RepayTrialOrderBo`（一期一个BO）
2. 为每个分期构建各成分的初始变动明细 `AdjustAmountInfoBo`
3. 按 **还款日期升序** + **分期号升序** 排列

**涉及成分：** PRINCIPAL、FEE、WARRANTY_FEE、INTEREST、LATE_FEE、EARLY_SETTLE_FEE、AMOUNT（跳过 MERCHANT_FEE）

### 5.2 还款金额分配（distribution）

**目的：** 将用户输入的 `repayAmount` 按冲账顺序分配到各分期的各成分。

**默认冲账顺序：**
```
本金(PRINCIPAL) → 手续费(FEE) → 提前结清手续费(EARLY_SETTLE_FEE)
→ 保费(WARRANTY_FEE) → 罚息(LATE_FEE) → 利息(INTEREST)
```

可通过 `RepayTrialConfigs.incomeOrder` 自定义顺序。

**分配算法：**

```mermaid
flowchart TD
    START([开始分配]) --> INIT["剩余待分配 = repayTotalAmount"]
    INIT --> LOOP1{"还有未处理的分期?"}
    LOOP1 -- 否 --> DONE([分配结束])
    LOOP1 -- 是 --> CALC["本期应还 = min(分期剩余金额, 剩余待分配)"]
    CALC --> LOOP2{"还有未处理的成分?<br/>按冲账顺序"}
    LOOP2 -- 否 --> SUB["剩余待分配 -= 本期应还"]
    LOOP2 -- 是 --> COMP["成分还款额 = min(成分剩余, 本期剩余)"]
    COMP --> LOOP2
    SUB --> CHECK{"剩余待分配 == 0?"}
    CHECK -- 是 --> DONE
    CHECK -- 否 --> LOOP1
```

### 5.3 优惠券计算（couponTrialResult）

支持两种优惠券类型：

```mermaid
flowchart TD
    START([couponTrialResult]) --> CHECK{"coupon == null<br/>or leftValue == 0?"}
    CHECK -- 是 --> RET0([返回 0])
    CHECK -- 否 --> TYPE{"couponTypeEnum?"}

    TYPE -- "REPAY_INTEREST<br/>利息直减券" --> DIRECT["couponValue = leftValue 面值"]
    TYPE -- "REPAY_INTEREST_DISCOUNT<br/>利息折扣券" --> DISC["couponValue = value 折扣率<br/>couponLeftValue = leftValue 最大额度"]

    DIRECT --> LOOP1["遍历每个订单的每个分期"]
    LOOP1 --> COMP1["遍历可减免成分<br/>默认: WARRANTY_FEE, FEE"]
    COMP1 --> CALC1["减免额 = min 券剩余<br/>成分剩余, 本次成分还款额"]
    CALC1 --> UPD1["更新 leftAmount repayAmount<br/>leftFee/leftWarrantyFee<br/>记录 AdjustAmountInfoBo"]
    UPD1 --> RET1([返回券使用总金额])

    DISC --> LOOP2["遍历��个订单的每个分期"]
    LOOP2 --> COMP2["遍历可减免成分"]
    COMP2 --> CALC2["折扣减免 = 成分金额 x<br/>1 - 折扣率/100 四舍五入<br/>实际减免 = min 折扣减免, 券剩余额度"]
    CALC2 --> UPD2["更新 leftAmount repayAmount<br/>leftFee/leftWarrantyFee<br/>记录 AdjustAmountInfoBo"]
    UPD2 --> RET2([返回券使用总金额])
```

#### 5.3.1 利息直减券（REPAY_INTEREST）
- 按优惠券面值（`leftValue`）直接减免
- 遍历每个分期，依次从手续费/保费中抵扣
- 抵扣金额 = min(优惠券剩余值, 成分剩余值, 本次该成分还款额)

#### 5.3.2 利息折扣券（REPAY_INTEREST_DISCOUNT）
- 折扣率存储于 `value` 字段（如 70 表示 7折）
- 折扣减免 = 成分金额 × (1 - 折扣率/100)，四舍五入
- 实际减免 = min(折扣减免, 优惠券剩余可用额度 `leftValue`)

**可减免成分（默认）：** WARRANTY_FEE、FEE
可通过 `RepayTrialConfigs.allowCouponComponents` 自定义。

**副作用：** 减免后同步更新分期的 `leftAmount`��`repayAmount`、`leftFee`/`leftWarrantyFee`，并记录 `AdjustAmountInfoBo`。

### 5.4 原始分期金额同步（reduceOriginalPlanAmount）

**目的：** 优惠券减免金额需要同步减少原始分期金额（`originalStagePlans`），以便后续提前结清计算使用正确的基数。

**逻辑：**
- 仅处理有 `originalStagePlans` 的订单（已切到提前结清逻辑的还享花订单）
- 根据各成分的 `repayCouponDownValue`，减少原始分期对应成分的 `leftFee` / `leftWarrantyFee`

### 5.5 提前结清调整（earlySettleTrialResult）

位于 `EarlySettleCalculatorMethodFactory`。

```mermaid
flowchart TD
    START([earlySettleTrialResult]) --> BILL{"isBill 账期制?"}
    BILL -- 是 --> CHK_ENJOY["检查所有订单是否有 originalStagePlans"]
    CHK_ENJOY -- 无 --> SKIP([跳过, 直接返回])
    CHK_ENJOY -- 有 --> SORT_DATE["按还款日期+订单号排序"]
    BILL -- 否 --> SORT_DATE

    SORT_DATE --> INIT["初始化所有订单 isEarlySettle=false<br/>深拷贝订单列表做聚合"]
    INIT --> LOOP{"遍历每个订单"}
    LOOP -- 无更多订单 --> MERGE["将提前结清结果合并回原列表<br/>提前结清订单排在前面"]
    MERGE --> END([返回])

    LOOP -- 下一个订单 --> IS_ES{"isEarlySettle 判断"}

    IS_ES -- 不满足条件 --> LOOP

    IS_ES -- 满足条件 --> PARAM_CHK["参数校验<br/>totalStage/principal/<br/>originalStagePlans/<br/>earlySettleFeeRule/<br/>firstInterestDate/annualFeeRate"]
    PARAM_CHK --> FACTORY{"earlySettleFeeRule?"}

    FACTORY -- BY_DAY --> F1[EarlySettleFeeByDayImpl]
    FACTORY -- BY_HIGHEST_IRR --> F2[EarlySettleByHighestIrr]
    FACTORY -- BY_FULL --> F3[EarlySettleByFullImpl]
    FACTORY -- BY_APR --> F4[EarlySettleByAprImpl]

    F1 --> CALC_FEE["earlySettleCalculator<br/>计算提前结清手续费"]
    F2 --> CALC_FEE
    F3 --> CALC_FEE
    F4 --> CALC_FEE

    CALC_FEE --> AMT_CHK{"判断类型"}
    AMT_CHK -- "ALL: repayAmount >= 全部剩余" --> SETTLE["标记 isEarlySettle=true<br/>repayAmount -= 该订单应还"]
    AMT_CHK -- "PRINCIPAL_AND_FEE:<br/>repayAmount >= 本金+手续费" --> SETTLE
    AMT_CHK -- 不满足 --> LOOP

    SETTLE --> LOOP
```

#### 5.5.1 提前结清判断条件（isEarlySettle）

```mermaid
flowchart TD
    A{"还款日期 < 最后一期还款日?"} -- 否 --> NO([非提前结清])
    A -- 是 --> B{"还款分期包含最后一期?"}
    B -- 否 --> NO
    B -- 是 --> C{"待还分期无已有的<br/>提前结清手续费?"}
    C -- 否 --> NO
    C -- 是 --> D{"还款分期均未逾期?"}
    D -- 否 --> NO
    D -- 是 --> E{"还款分期 = 所有未结清分期?"}
    E -- 否 --> NO
    E -- 是 --> YES([是提前结清])
```

#### 5.5.2 结清金额判断类型（EarlySettleJudgeTypeEnum）

| 类型              | 判断条件                                   |
|-------------------|--------------------------------------------|
| ALL（默认）       | repayAmount >= 减免后全部分期剩余金额之和    |
| PRINCIPAL_AND_FEE | repayAmount >= 本金 + 手续费之和            |

当订单包含 `bankEarlySettleInfo` 时，自动使用 `PRINCIPAL_AND_FEE`。

#### 5.5.3 提前结清手续费计算策略

采用**工厂模式** (`EarlySettleCalculatorMethodFactory`)：

| 策略枚举                       | 实现类                      | 说明             |
|-------------------------------|-----------------------------|------------------|
| EARLY_SETTLE_BY_DAY           | EarlySettleFeeByDayImpl     | 按天计算费用      |
| EARLY_SETTLE_BY_HIGHEST_IRR   | EarlySettleByHighestIrr     | 按最高IRR计算     |
| EARLY_SETTLE_BY_FULL          | EarlySettleByFullImpl       | 全额收取          |
| EARLY_SETTLE_BY_APR           | EarlySettleByAprImpl        | 按APR计算         |

#### 5.5.4 提前结清后的排序

提前结清的订单排在前面（`isEarlySettle=true` 排序值为0），非提前结清的排在后面。

### 5.6 构建还款拆分明细（buildRepaySplitDetail）

```mermaid
flowchart TD
    START([buildRepaySplitDetail]) --> A["按订单号聚合<br/>将拆散的分期BO<br/>重新按订单号 groupBy"]
    A --> B["遍历每个订单"]
    B --> C["构建 RepayTrialOrderResp<br/>汇总: totalAmount, repayAmount<br/>repayPrincipal, repayFee<br/>repayWarrantyFee, repayEarlySettleFee<br/>couponReduceAmount"]
    C --> D["遍历每个分期<br/>计算 reduceAmount 和<br/>couponReduceAmount<br/>来自 AdjustAmountInfoBo"]
    D --> E["设置 earlySettleFeeRule<br/>bankEarlySettleInfo<br/>isEarlySettle"]
    E --> F["distributionOverPayAmount<br/>溢缴款分配"]
    F --> G["遍历每个订单:<br/>overRepayAmount = min 订单应还, 剩余溢缴<br/>cardRepayAmount = 订单应还 - overRepayAmount"]
    G --> H["计算最终金额:<br/>realRepayTotalAmount = sum 订单应还<br/>overRepayAmount = min real总额, 溢缴款<br/>cardRepayAmount = real总额 - overRepayAmount"]
    H --> END([返回 RepaySplitDetail])
```

1. **按订单号聚合：** 将拆散的分期BO重新按订单号聚合
2. **构建订单级响应：** 汇总各分期的本金、手续费、保费、提前结清手续费、减免金额等
3. **溢缴款分配（distributionOverPayAmount）：**
   - 按订单顺序依次用溢缴款抵扣
   - 每个订单：`overRepayAmount = min(订单应还, 剩余溢缴款)`
   - `cardRepayAmount = 订单应还 - overRepayAmount`
4. **最终金额计算：**
   - `realRepayTotalAmount` = 所有订单 repayAmount 之和
   - `overRepayAmount` = min(realRepayTotalAmount, 总溢缴款)
   - `cardRepayAmount`（银行卡需付） = realRepayTotalAmount - overRepayAmount

---

## 6. 关键数据模型

### 6.1 AdjustAmountInfoBo（成分变动明细）

记录每个成分在试算过程中的金额变化：

| 字段               | 说明                      |
|--------------------|---------------------------|
| preValue           | 调整前应还金额             |
| postValue          | 调整后应还金额             |
| changeValue        | 应还变动值 (post - pre)    |
| preLeftValue       | 调整前剩余金额             |
| postLeftValue      | 调整后剩余金额             |
| changeLeftValue    | 剩余变动值                 |
| repayCouponDownValue | 优惠券减免金额            |
| reduceValue        | 提前结清减免金额           |
| repayValue         | 实际还款金额               |

### 6.2 ComponentsEnum（成分枚举）

| 枚举值           | 说明           |
|------------------|----------------|
| PRINCIPAL        | 本金           |
| FEE              | 手续费         |
| WARRANTY_FEE     | 保费           |
| INTEREST         | 利息           |
| LATE_FEE         | 罚息           |
| EARLY_SETTLE_FEE | 提前结清手续费  |
| AMOUNT           | 总金额         |
| MERCHANT_FEE     | 商户费（不参与试算） |

---

## 7. 类依赖关系

```mermaid
classDiagram
    class RepayTrialService {
        +repaymentTrial(RepaymentTrialReq) RepaymentTrialResp
        +repayTrial(RepayTrialReq) RepayTrialResp
        +incomeTrial(IncomeTrialReq) IncomeTrialResp
        -getNoCouponRepayDetail()
        -distribution()
        +couponTrialResult()$
        +reduceOriginalPlanAmount()$
        -buildRepaySplitDetail()
        -distributionOverPayAmount()
        +transformBo()$
    }

    class EarlySettleCalculatorMethodFactory {
        +earlySettleTrialResult()
        +getEarlySettleCalculatorMethod()
        +isEarlySettle()$
    }

    class EarlySettleCalculatorMethod {
        <<interface>>
        +earlySettleCalculator()
    }

    class EarlySettleFeeByDayImpl {
        +earlySettleCalculator()
    }
    class EarlySettleByHighestIrr {
        +earlySettleCalculator()
    }
    class EarlySettleByFullImpl {
        +earlySettleCalculator()
    }
    class EarlySettleByAprImpl {
        +earlySettleCalculator()
    }

    class RepayTrialMethodFactory
    class IncomeTrialMethodFactory
    class OrderInfoService
    class DeductService
    class LogMonitorService
    class Configs

    RepayTrialService --> EarlySettleCalculatorMethodFactory : 提前结清计算
    RepayTrialService --> RepayTrialMethodFactory : 试算方式路由
    RepayTrialService --> IncomeTrialMethodFactory : 入账试算
    RepayTrialService --> OrderInfoService : 订单信息
    RepayTrialService --> DeductService : 扣款构造
    RepayTrialService --> LogMonitorService : 日志监控
    RepayTrialService --> Configs : 全局配置

    EarlySettleCalculatorMethodFactory --> EarlySettleCalculatorMethod : 工厂创建
    EarlySettleCalculatorMethod <|.. EarlySettleFeeByDayImpl
    EarlySettleCalculatorMethod <|.. EarlySettleByHighestIrr
    EarlySettleCalculatorMethod <|.. EarlySettleByFullImpl
    EarlySettleCalculatorMethod <|.. EarlySettleByAprImpl
```

---

## 8. 设计要点与注意事项

1. **金额单位：** 所有金额均为**分**（Integer 类型），避免浮点精度问题。
2. **深拷贝隔离：** 多张优惠券场景下对请求对象 `depthCopy`，确保各券计算互不干扰。
3. **有券/无券执行顺序差异：**
   - 无券：提前结清 → 金额分配
   - 有券：金额分配 → 券减免 → 同步原始金额 → 提前结清
4. **策略模式：** 提前结清手续费计算采用工厂+策略模式，便于扩展新的计算规则。
5. **可配置性：** 冲账顺序和优惠券可减免成分均可通过 `RepayTrialConfigs` 配置。
6. **潜在问题：** `reduceOriginalPlanAmount` 方法中 `case WARRANTY_FEE`（第184行）缺少 `break` 语句，会穿透到 `default`。当前不影响逻辑，但属于编码风险点。
