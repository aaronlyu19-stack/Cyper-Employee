# 联合贷款拆分UNPAID负数修复

> 适用范围：`CalculateSplitFunction.splitTermAmount()` 联合贷款期成分拆分

## 一、问题背景

联合贷款场景下，主订单金额需按比例拆分给多个子订单（兜底方/非兜底方）。非兜底方使用 `ratio * amount` + `HALF_UP` 舍入计算，兜底方通过轧差 `main - sum(nonLead)` 计算。

**核心BUG**: `HALF_UP` 舍入可能产生 ±1 的误差，导致子订单的 `UNPAID`（剩余未还）出现负数，触发 `LoanBizException: 拆分结果<0`。

## 二、公式与拆分顺序

### 2.1 公式定义

```
SCHD(应还) = ORIG(原始) - COUPON(优惠) - ADJUST(调整)
UNPAID(未还) = SCHD - PAID(已还) = ORIG - COUPON - ADJUST - PAID
```

### 2.2 成分分类

| 类型 | 成分 | 拆分方式 |
|------|------|---------|
| 源头成分 | ORIG, COUPON, ADJUST, PAID | 独立拆分（ratio或衍生路径） |
| 衍生成分 | SCHD, UNPAID | 由子订单源头成分公式计算 |
| 返现成分 | SCHD_REBATE, REBATE | 独立拆分 |

### 2.3 拆分顺序

```
ORIG → COUPON → ADJUST → PAID → [后处理修正] → SCHD → UNPAID → SCHD_REBATE → REBATE
```

## 三、问题复现

### 场景一：非兜底方UNPAID < 0（成分舍入上溢）

```
mainOrig=8143(不变), mainAdjust=0→8068, mainPaid=75(不变), mainUnpaid=0
ratio=0.7: subAdjust = round(8068 × 0.7) = round(5647.6) = 5648 (HALF_UP上溢!)
nonLeadUNPAID = 5700 - 0 - 5648 - 53 = -1 < 0 ❌
```

### 场景二：兜底方UNPAID < 0（成分舍入下溢）

```
mainOrig=10(不变), mainAdjust=0→9, mainPaid=1(不变), mainUnpaid=0
ratio=0.35: subAdjust = round(9 × 0.35) = round(3.15) = 3 (下溢)
nonLeadUNPAID = 4 - 0 - 3 - 0 = 1 > mainUnpaid(0)
leadUNPAID(轧差) = 0 - 1 = -1 < 0 ❌
```

## 四、方案对比

| 维度 | 旧方案（逐成分钳位） | 新方案（后处理修正） |
|------|----------------------|---------------------|
| 修正时机 | 每个成分拆分后立即钳位 | 所有源头成分拆分完毕后统一修正 |
| 多成分变更 | ❌ 钳位ADJUST时不知道PAID的值，产生错误分配 | ✅ 所有成分已确定，计算精确 |
| 信息完整性 | 不完整（依赖拆分顺序） | 完整（全局视角） |
| 代码位置 | `split()` 方法内部 | `splitTermAmount()` 方法，`split()` 外部 |

### 旧方案缺陷示例

ADJUST+PAID同时从0变更，钳位ADJUST时PAID尚未拆分（值为0），导致 `maxValue = subOrig - 0 - 0 = subOrig`，钳位形同虚设或产生错误分配。

## 五、新方案设计

### 5.1 核心思路

在所有源头成分拆分完毕后，对每个非兜底方计算 `tentativeUNPAID`：

- 若 `tentativeUNPAID ∈ [0, mainUNPAID]`：无需修正
- 若 `tentativeUNPAID < 0`：减少非兜底方的已变更成分，使 UNPAID 回到 0
- 若 `tentativeUNPAID > mainUNPAID`：增加非兜底方的已变更成分，使 UNPAID 降至 mainUNPAID
- 修正后重新轧差计算兜底方，保证 `sum(sub) == main`

### 5.2 修正优先级

```
PAID > ADJUST > COUPON
```

仅修正**已变更**的成分（`preVal != postVal`），确保"父成分未变更 → 子成分不变更"约束。

### 5.3 流程对比

```
【修改前 splitTermAmount】              【修改后 splitTermAmount】
ORIG  split (ratio + 轧差)             ORIG  split (ratio + 轧差)
COUPON split (ratio + 钳位 + 轧差)      COUPON split (ratio + 轧差)
ADJUST split (ratio + 钳位 + 轧差)      ADJUST split (ratio + 轧差)
PAID   split (ratio + 钳位 + 轧差)      PAID   split (ratio + 轧差)
                                        ──── fixNonLeadUnpaid() ────
SCHD   split (衍生)                     SCHD   split (衍生)
UNPAID split (衍生)                     UNPAID split (衍生)
```

### 5.4 `fixNonLeadUnpaid` 伪代码

```
fixNonLeadUnpaid(splitData):
    mainUnpaid = mainORIG - mainCOUPON - mainADJUST - mainPAID
    fixableTypes = [PAID, ADJUST, COUPON]  // 优先级排序

    for each nonLeadSub:
        tentativeUnpaid = subORIG - subCOUPON - subADJUST - subPAID

        if tentativeUnpaid ∈ [0, mainUnpaid]:
            continue  // 无需修正

        if tentativeUnpaid < 0:
            deficit = -tentativeUnpaid
            for type in fixableTypes:
                if main[type]未变更: skip
                reduce = min(deficit, sub[type].postVal)  // ADJUST可为负,特殊处理
                sub[type].postVal -= reduce
                deficit -= reduce

        if tentativeUnpaid > mainUnpaid:
            surplus = tentativeUnpaid - mainUnpaid
            for type in fixableTypes:
                if main[type]未变更: skip
                increase = min(surplus, main[type].postVal - sub[type].postVal)
                sub[type].postVal += increase
                surplus -= increase

        // 重新轧差兜底方
        for type in fixableTypes:
            if main[type]未变更: skip
            lead[type].postVal = main[type].postVal - sum(nonLead[type].postVal)
```

## 六、修改范围

### 6.1 文件变更

**`CalculateSplitFunction.java`**

| 变更类型 | 内容 |
|---------|------|
| 删除 | `clampForNonNegativeUnpaid()` 方法 |
| 删除 | `calcMainUnpaid()` 方法 |
| 删除 | `split()` 中对 clamp 的调用（第108-109行） |
| 新增 | `fixNonLeadUnpaid()` 后处理方法 |
| 修改 | `splitTermAmount()` 在源头拆分与衍生拆分之间插入 `fixNonLeadUnpaid()` 调用 |

### 6.2 不变更的文件

- 所有 `IAmountSplit` 实现类（`OrigAmountSplitImpl` 等）
- `SplitData`、`SplitSubData`、`AmountBO` 等数据结构
- `splitLoanAmount()`（借据拆分不涉及UNPAID公式）

## 七、约束保证

| 约束 | 保证机制 |
|------|---------|
| sum(子成分) == 主成分 | 兜底方轧差计算 `lead = main - sum(nonLead)` |
| 子成分 >= 0（ADJUST除外） | `fixNonLeadUnpaid` 确保 nonLeadUNPAID ∈ [0, mainUNPAID]；`checkNonNegative` 兜底校验 |
| 父成分未变更 → 子成分不变 | `split()` 中 `preVal == postVal` 走 `noAmountChange`；`fixNonLeadUnpaid` 仅修正已变更成分 |
| SCHD = ORIG - COUPON - ADJUST | `SchdtAmountSplitImpl` 衍生计算，源头成分修正后公式自然成立 |
| UNPAID = SCHD - PAID | `UnPaidAmountSplitImpl` 衍生计算，源头成分修正后公式自然成立 |

## 八、单测覆盖

| 测试场景 | 说明 |
|---------|------|
| `testSplitTermAmount_Normal` | 常规拆分，无舍入问题 |
| `testSplitTermAmount_NoChange` | 全部不变，保持历史值 |
| `testSplitTermAmount_NonLeadUnpaidNegative_AdjustRoundUp` | **原始BUG**，ADJUST上溢，修正-1 |
| `testSplitTermAmount_NonLeadUnpaidNegative_CouponRoundUp` | COUPON上溢，修正-1 |
| `testSplitTermAmount_LeadUnpaidNegative_AdjustRoundDown` | ADJUST下溢→兜底方UNPAID<0，修正+1 |
| `testSplitTermAmount_NonLeadUnpaidNegative_TwoComponentsRoundUp` | COUPON+ADJUST同时上溢，按优先级修ADJUST |
| `testSplitTermAmount_MultiChange_AdjustAndPaid_Settlement` | ADJUST+PAID同时变更，PAID走衍生路径 |
| `testSplitTermAmount_MultiChange_AdjustAndPaid_NonSettlement` | 都走ratio路径 |
| `testSplitTermAmount_RepaySettlement` | 还款结清 |
| `testSplitTermAmount_PartialRepay` | 部分还款 |
| `testSplitTermAmount_AdjustCanBeNegative` | 负数ADJUST不被拦截 |
| `testSplitTermAmount_ExactBoundary_NoFix` | 刚好边界，不触发修正 |
| `testSplitTermAmount_SumInvariant_*` | 全成分sum恒等式校验 |
| `testSplitTermAmount_ZeroAmounts` / `SmallAmount` | 边界金额 |

所有测试均通过 `assertAllInvariants` 验证5个核心约束。

## 九、修正效果示例

### 场景一修正（ADJUST上溢）

```
修正前: subAdjust=5648, nonLeadUNPAID=-1
修正后: subAdjust=5647(-1), leadAdjust=2421(+1), nonLeadUNPAID=0 ✅
```

### 场景二修正（ADJUST下溢）

```
修正前: subAdjust=3, nonLeadUNPAID=1 > mainUnpaid(0)
修正后: subAdjust=4(+1), leadAdjust=5(-1), nonLeadUNPAID=0 ✅
```
