# 202605 - 新增扣款金额类型 CUSTOMER_WARRENTY_LEFT 及三笔扣款模式

## 引言

### 基本信息

| 需求提交人 | 吕旭东 | 需求所属部门 | 信贷运营产品部 |
|-----------|--------|-------------|---------------|
| 期望上线时间 | 正常排期 | 说明 | 新增扣款金额类型 `CUSTOMER_WARRENTY_LEFT`，支持"资方 → 兜底方 → AMC"三笔扣款入账模式 |
| BR链接 | _待补充_ | | |
| REQ链接 | _待补充_ | | |

### 版本历史

> **注意**：PRD 正文中用<span style="color: rgb(0,128,0);">绿色字体</span>标识新增的内容，删除的内容用~~删除线~~标识，<span style="color: rgb(0,0,255);">蓝色字体</span>标识出修改的内容

| 版本 | 作者 | 日期 | 变更记录 |
|------|------|------|---------|
| v1.0 | 吕旭东 | 2026-05-07 | 新增 |

### 业务方一致性确认

| NO | 影响点 | 影响部门 | 对接人 | 确认时间 | 确认结果 | 备注 |
|----|--------|---------|--------|---------|---------|------|
| 1 | repayengine 新增枚举值 `CUSTOMER_WARRENTY_LEFT` | 还款 | _待确认_ | | | |
| 2 | 配置中心新增 `CUSTOMER_WARRENTY_LEFT` 对应的扣款金额类型配置 | 还款 | _待确认_ | | | |
| 3 | 决策引擎新增三笔扣款策略配置（资方 → 兜底方 → AMC） | 还款 / 策略 | _待确认_ | | | |

### 术语与缩写解释

| 术语 | 描述 |
|------|------|
| deductAmtType | 扣款单金额类型，决定拆分扣款单时每笔扣款单的金额计算方式 |
| CUSTOMER_WARRENTY_LEFT | 新增的扣款金额类型：对客应收中本金+利息+担保费的剩余金额 |
| 资方 | 资金提供方（银行/消费金融公司等），第一笔扣款由资方扣除其应收金额 |
| 兜底方 | 兜底扣款渠道方，第二笔扣款由兜底方扣除本金+利息+担保费的剩余金额 |
| AMC | 资产管理公司（Asset Management Company），第三笔扣款由 AMC 扣除对客总应收的剩余金额 |
| 三笔扣款模式 | 本次新增的扣款拆分模式：一笔还款拆为三笔扣款单，分别由资方、兜底方、AMC 执行 |
| EL 表达式 | Spring Expression Language，用于配置中心定义扣款金额的计算公式 |
| needFundTrial | 是否需要资方试算，true 时会在变量表中额外计算 FUND_TOTAL |

---

## 需求背景

### 业务背景

当前还款拆扣款单流程中，扣款金额类型（deductAmtType）已支持 8 种配置，覆盖了资方应收、对客应收、本金、利息、担保费等场景。但随着 AMC 业务模式的演进，需要引入**三笔扣款模式**：同一笔还款拆分为资方扣款、兜底方扣款、AMC 扣款三笔，分别对应不同的金额口径和渠道。

### 更核心的驱动因素

1. **AMC 业务需要独立的扣款拆分口径**：AMC 公司的扣款金额需要对客总应收的剩余部分（CUSTOMER_LEFT），而兜底方的扣款金额需要覆盖本金+利息+担保费的剩余部分（不在已有的 8 种类型中）。

2. **兜底方与 AMC 的金额口径差异**：兜底方扣款不包含保1（WARRANTY_FEE_IN）和提前结清手续费（EARLY_SETTLE_FEE），而 AMC 扣款需要对客总应收的完整剩余。两者口径不一致，因此需要新的金额类型来支撑兜底方扣款。

3. **三笔扣款需要严格顺序**：资方扣款 → 兜底方扣款 → AMC 扣款，后一笔依赖前一笔的已完成金额（PRE_DEDUCT_AMT），顺序不可颠倒。

## 业务价值

1. **支持 AMC 业务模式**：为 AMC 合作场景提供标准化的三笔扣款拆分能力
2. **金额口径精确**：兜底方和 AMC 分别使用不同口径的剩余金额计算，避免金额分配错误
3. **可扩展**：新增的 `CUSTOMER_WARRENTY_LEFT` 类型可复用于其他需要"本金+利息+担保费剩余"的场景

## 范围

1. repayengine — 新增 `CUSTOMER_WARRENTY_LEFT` 枚举值（`DeductBillAmtTypeEnum`）
2. 配置中心 — 新增 `repayengine_deduct_amt_type_conf` 中 `CUSTOMER_WARRENTY_LEFT` 的配置项
3. 决策引擎 — 新增三笔扣款策略配置
4. 测试环境 — 完成三笔扣款模式全链路验证（算费 + 还款入账）

---

## 需求概述

### 核心原则

**新增 `CUSTOMER_WARRENTY_LEFT` 扣款金额类型**，计算公式为：

```
CUSTOMER_WARRENTY_LEFT = 本金 + 利息 + 担保费 - 前序已拆分金额
```

即 EL 表达式：`#PRINCIPAL_TOTAL + #FEE_TOTAL + #WARRANTY_FEE - #PRE_DEDUCT_AMT`

该类型**不需要资方试算**（`needFundTrial = false`），因为变量 `PRINCIPAL_TOTAL`、`FEE_TOTAL`、`WARRANTY_FEE`、`PRE_DEDUCT_AMT` 均在现有流程中已计算。

### 产品流程（三笔扣款模式）

```mermaid
flowchart TD
    A[还款申请提交] --> B[还款试算]
    B --> C[策略引擎输出三笔扣款策略]
    C --> D[按 deductSeqNo 排序]

    D --> E[Seq0: 资方扣 FUND_TOTAL]
    E --> F{资方扣款成功?}
    F -->|成功| G[PRE_DEDUCT_AMT = 资方金额]
    F -->|失败| F1[终止或兜底处理]

    G --> H[Seq1: 兜底方扣 CUSTOMER_WARRENTY_LEFT]
    H --> I{兜底方扣款成功?}
    I -->|成功| J[PRE_DEDUCT_AMT = 资方 + 兜底方金额]
    I -->|失败| I1[终止或兜底处理]

    J --> K[Seq2: AMC 扣 CUSTOMER_LEFT]
    K --> L{AMC 扣款成功?}
    L -->|成功| M[全部扣款完成]
    L -->|失败| L1[终止或兜底处理]

    M --> N[按 deductSeqNo 顺序入账]
    N --> O[还款完成]
```

### 三笔扣款金额逻辑推导

假设一笔还款：对客总应收 = 10000 分，其中本金 6000、利息 2000、担保费 1500、保1 500。

| 轮次 | 类型 | 计算过程 | 金额 | PRE_DEDUCT_AMT |
|------|------|---------|------|:---:|
| Seq0 | `FUND_TOTAL` | 资方应收（需试算） | 8000 | — |
| Seq1 | `CUSTOMER_WARRENTY_LEFT` | 6000 + 2000 + 1500 - 8000 | **1500** | 8000 |
| Seq2 | `CUSTOMER_LEFT` | 10000 - 9500 | **500** | 9500 |

三笔合计 = 8000 + 1500 + 500 = 10000 = 对客总应收，金额闭合。

### 与已有类型的关系

| 类型 | 基数范围 | 典型用途 |
|------|---------|---------|
| `CUSTOMER_TOTAL` | 对客总应收（全部成分） | 单笔扣款 / 兜底 |
| `CUSTOMER_24_TOTAL` | 本金 + 利息 + 保1 | 24 期产品对客应收 |
| `CUSTOMER_LEFT` | 对客总应收 - 已拆分 | 尾笔兜底 |
| `CUSTOMER_24_LEFT` | (本金 + 利息 + 保1) - 已拆分 | 24 期产品尾笔 |
| **`CUSTOMER_WARRENTY_LEFT`** | **(本金 + 利息 + 担保费) - 已拆分** | **兜底方中间笔** |

---

## 功能一 repayengine 新增枚举值 CUSTOMER_WARRENTY_LEFT

### 用户故事

作为还款系统，需要在扣款拆分流程中支持新的金额类型 `CUSTOMER_WARRENTY_LEFT`，用于计算兜底方扣款金额 = 本金 + 利息 + 担保费 - 已拆分金额。

### 功能描述

| | 功能点 | 描述 | 边界条件/非常规操作 |
|--|--------|------|-------------------|
| 1 | 新增枚举值 | 在 `DeductBillAmtTypeEnum` 中新增 `CUSTOMER_WARRENTY_LEFT("对客担保费剩余应收")` | 枚举顺序放在 `WARRANTY_FEE_IN` 之后、`EARLY_SETTLE_FEE` 之前 |
| 2 | 无需改动流程代码 | 该类型的 EL 表达式中的变量（`PRINCIPAL_TOTAL`、`FEE_TOTAL`、`WARRANTY_FEE`、`PRE_DEDUCT_AMT`）已在现有流程中全部计算，无需修改 BizFlow 实现类 | 现有流程代码在 `deductAmtMapByType` 中已包含所有依赖变量 |
| 3 | 无需资方试算 | `needFundTrial = false`，不会触发额外的 FUND_TOTAL 计算调用 | |

### 代码变更清单

| 文件 | 变更类型 | 说明 |
|------|---------|------|
| `DeductBillAmtTypeEnum.java` | 新增枚举值 | 新增 `CUSTOMER_WARRENTY_LEFT("对客担保费剩余应收")` |

**路径**：`repayengine-common/src/main/java/cn/caijiajia/repayengine/common/enums/DeductBillAmtTypeEnum.java`

**变更内容**：

```java
CUSTOMER_TOTAL("对客总应收金额"),
FUND_TOTAL("资方应收金额"),
PRINCIPAL_TOTAL("总本金"),
FEE_TOTAL("总利息"),
WARRANTY_FEE("担保费"),
WARRANTY_FEE_IN("保1"),
CUSTOMER_WARRENTY_LEFT("对客担保费剩余应收"),  // ← 新增
EARLY_SETTLE_FEE("提前结清手续费"),
PRE_DEDUCT_AMT("前序扣款单总金额");
```

### 依赖变量确认

| 变量 | 现有流程是否已计算 | 来源 |
|------|:---:|------|
| `PRINCIPAL_TOTAL` | ✅ | 试算结果中 `ComponentsEnum.PRINCIPAL` 求和 |
| `FEE_TOTAL` | ✅ | 试算结果中 `ComponentsEnum.FEE` 求和 |
| `WARRANTY_FEE` | ✅ | 试算结果中 `ComponentsEnum.WARRANTY_FEE` 求和 |
| `PRE_DEDUCT_AMT` | ✅ | 每轮循环动态更新，累加已完成扣款单金额 |

> ✅ **无需修改 BizFlow 代码**。现有 PH160030V1ServiceImpl、PE160030ServiceImpl 等流程中 `deductAmtMapByType` 已包含全部 4 个依赖变量。

---

## 功能二 配置中心新增 CUSTOMER_WARRENTY_LEFT 配置

### 用户故事

作为还款系统，需要在配置中心的 `repayengine_deduct_amt_type_conf` 中新增 `CUSTOMER_WARRENTY_LEFT` 的 EL 表达式配置，使策略引擎输出的该类型能正确计算金额。

### 功能描述

| | 功能点 | 描述 | 边界条件/非常规操作 |
|--|--------|------|-------------------|
| 1 | 新增配置项 | 在 `repayengine_deduct_amt_type_conf` 配置中新增 key=`CUSTOMER_WARRENTY_LEFT`，value 包含 expressionString 和 needFundTrial | 配置格式需与已有 8 个类型一致 |

### 配置内容

**配置名**：`repayengine_deduct_amt_type_conf`

**新增项**：

```json
{
  "CUSTOMER_WARRENTY_LEFT": {
    "expressionString": "#PRINCIPAL_TOTAL + #FEE_TOTAL + #WARRANTY_FEE - #PRE_DEDUCT_AMT",
    "needFundTrial": false
  }
}
```

**配置说明**：

| 字段 | 值 | 说明 |
|------|-----|------|
| `expressionString` | `#PRINCIPAL_TOTAL + #FEE_TOTAL + #WARRANTY_FEE - #PRE_DEDUCT_AMT` | EL 表达式，引用 `deductAmtMapByType` 中的变量 |
| `needFundTrial` | `false` | 无需资方试算，变量均在本地流程中已计算 |

### 配置生效后完整列表

| key | expressionString | needFundTrial |
|-----|------------------|:---:|
| `CUSTOMER_TOTAL` | `#CUSTOMER_TOTAL` | ❌ |
| `CUSTOMER_LEFT` | `#CUSTOMER_TOTAL - #PRE_DEDUCT_AMT` | ❌ |
| `CUSTOMER_24_TOTAL` | `#PRINCIPAL_TOTAL + #FEE_TOTAL + #WARRANTY_FEE_IN` | ❌ |
| `CUSTOMER_24_LEFT` | `#PRINCIPAL_TOTAL + #FEE_TOTAL + #WARRANTY_FEE_IN - #PRE_DEDUCT_AMT` | ❌ |
| **`CUSTOMER_WARRENTY_LEFT`** | **`#PRINCIPAL_TOTAL + #FEE_TOTAL + #WARRANTY_FEE - #PRE_DEDUCT_AMT`** | ❌ |
| `FUND_TOTAL` | `#FUND_TOTAL` | ✅ |
| `FUND_TOTAL_AND_EARLY_SETTLE_FEE` | `#FUND_TOTAL + #EARLY_SETTLE_FEE` | ✅ |
| `FUND_DUE_PLUS_WARRANTY_FEE_EARLY_SETTLE_FEE` | `#PRINCIPAL_TOTAL + #FEE_TOTAL + #WARRANTY_FEE + #EARLY_SETTLE_FEE` | ❌ |
| `FUND_DUE_PLUS_TOTAL_WARRANTY_FEE` | `#PRINCIPAL_TOTAL + #FEE_TOTAL + #WARRANTY_FEE` | ❌ |

---

## 功能三 决策引擎新增三笔扣款策略配置

### 用户故事

作为策略配置人员，需要在决策引擎（蚁盾）中新增三笔扣款模式的策略输出，按序输出：资方扣 `FUND_TOTAL` → 兜底方扣 `CUSTOMER_WARRENTY_LEFT` → AMC 扣 `CUSTOMER_LEFT`。

### 功能描述

| | 功能点 | 描述 | 边界条件/非常规操作 |
|--|--------|------|-------------------|
| 1 | 策略配置 | 在决策引擎中配置新的扣款渠道策略，输出 3 条 DeductStrategyOutputBo | 策略需指定适用的产品/资产/场景 |
| 2 | 扣款顺序 | Seq0 = 资方渠道 + `FUND_TOTAL`；Seq1 = 兜底方渠道 + `CUSTOMER_WARRENTY_LEFT`；Seq2 = AMC 渠道 + `CUSTOMER_LEFT` | 顺序不可颠倒 |
| 3 | 渠道指定 | 每笔扣款需指定对应的 `deductChannel`（资方渠道 / 兜底方渠道 / AMC 渠道） | 渠道信息需在策略中配置 |

### 策略输出规范

```json
[
  {
    "deductSeqNo": 0,
    "deductAmtType": "FUND_TOTAL",
    "deductChannel": "<资方扣款渠道>",
    "canSplit": false,
    "needFundCheckDeduct": true
  },
  {
    "deductSeqNo": 1,
    "deductAmtType": "CUSTOMER_WARRENTY_LEFT",
    "deductChannel": "<兜底方扣款渠道>",
    "canSplit": false
  },
  {
    "deductSeqNo": 2,
    "deductAmtType": "CUSTOMER_LEFT",
    "deductChannel": "<AMC扣款渠道>",
    "canSplit": false
  }
]
```

### 代码侧处理流程

repayengine 代码侧**无需任何改动**。现有流程已完全支持此模式：

1. `deductChannelStrategyBoList.sort(Comparator.comparingInt(DeductStrategyOutputBo::getDeductSeqNo))` — 按序处理
2. 循环中逐笔计算：
   - Seq0：`FUND_TOTAL` → `needFundTrial=true` → 触发 `calFundTotalAmt()` 计算资方应收
   - Seq1：`CUSTOMER_WARRENTY_LEFT` → `#PRINCIPAL_TOTAL + #FEE_TOTAL + #WARRANTY_FEE - #PRE_DEDUCT_AMT`
   - Seq2：`CUSTOMER_LEFT` → `#CUSTOMER_TOTAL - #PRE_DEDUCT_AMT`
3. 每轮循环结束后更新 `PRE_DEDUCT_AMT = 已生成扣款单金额累加`
4. 金额为 0 的扣款单自动过滤

---

## 测试验证要求

### 验证目标

在测试环境完成三笔扣款模式的端到端验证，确认算费及还款入账正常。

### 验证用例

| 用例编号 | 场景 | 前置条件 | 验证点 | 预期结果 |
|---------|------|---------|--------|---------|
| TC-01 | 正常三笔扣款 | 还款金额足以覆盖三笔（资方应收 > 0，兜底 > 0，AMC > 0） | 扣款单列表 | 生成 3 笔扣款单，金额均 > 0，总和 = 对客总应收 |
| TC-02 | 兜底方金额为 0 | 本金+利息+担保费 已全部被资方扣完 | Seq1 扣款单 | Seq1 金额 = 0，被过滤，实际只生成 2 笔扣款单 |
| TC-03 | AMC 金额为 0 | 资方+兜底方已覆盖全部对客应收 | Seq2 扣款单 | Seq2 金额 = 0，被过滤，实际只生成 2 笔扣款单 |
| TC-04 | 金额闭合校验 | 三笔扣款单金额累加 | 总额比较 | 三笔金额之和 = `CUSTOMER_TOTAL` |
| TC-05 | 入账顺序 | 三笔扣款均成功后调用入账 | 入账单的 `deductSeqNo` | 按 Seq0 → Seq1 → Seq2 依次入账 |
| TC-06 | 部分扣款失败 | Seq0 成功，Seq1 失败 | Seq1 状态 + 还款单状态 | Seq1 为 DEDUCT_FAILED，Seq2 不执行，还款单为 PART_SUCCESS |
| TC-07 | 资方试算 | Seq0 的 needFundTrial = true | FUND_TOTAL 计算 | 正确调用 feecalculator 获取资方应收，金额与预期一致 |
| TC-08 | 只有三笔模式触发 | 非 AMC 场景的普通还款 | 扣款单列表 | 不受影响，按原有策略拆单 |

### 验证环境

| 项目 | 说明 |
|------|------|
| 环境 | SIT / PRE |
| repayengine | 部署包含新枚举值及配置的版本 |
| 配置中心 | `repayengine_deduct_amt_type_conf` 已新增 `CUSTOMER_WARRENTY_LEFT` |
| 决策引擎 | 已配置三笔扣款策略 |
| feecalculator | 已有版本（无需变更） |

---

## 接口变更汇总

| 系统 | 接口 | 类型 | 说明 |
|------|------|------|------|
| repayengine | 无新接口 | 枚举新增 | `DeductBillAmtTypeEnum` 新增 `CUSTOMER_WARRENTY_LEFT` |
| 配置中心 | `repayengine_deduct_amt_type_conf` | 配置新增 | 新增 key=`CUSTOMER_WARRENTY_LEFT` |
| 决策引擎 | 扣款渠道策略 | 配置新增 | 新增三笔扣款策略（资方→兜底方→AMC） |
| feecalculator | 无变更 | — | 无需变更 |
| loanCore | 无变更 | — | 无需变更（入账逻辑不感知新类型） |

---

## 资损风险评估

| 风险点 | 影响 | 控制措施 |
|--------|------|---------|
| `CUSTOMER_WARRENTY_LEFT` 公式计算错误 | 兜底方多扣或少扣 | 表达式在测试环境充分验证（TC-01~04），配置中心灰度发布 |
| 三笔金额累加超过对客总应收 | 用户被多扣款 | 代码层 `checkDeductBillAmount` 校验（已有），金额不闭合抛异常 |
| 三笔金额累加低于对客总应收 | 部分金额未扣 | 同上，金额不闭合抛异常 |
| 扣款顺序错误 | 金额计算依赖的前序金额不对 | 策略输出按 `deductSeqNo` 排序（代码层已有），不可颠倒配置 |
| 配置未在对应环境生效 | 新类型不识别 | 先配置测试环境，验证通过后再同步生产；配置中心有版本控制 |

---

## 上线计划

| 阶段 | 时间 | 说明 |
|------|------|------|
| 需求评审 | _待排期_ | 产品 + 还款 + 策略 |
| 技术方案评审 | _待排期_ | 确认枚举变更、配置变更、策略配置 |
| 开发 | _待排期_ | repayengine 枚举新增 + 配置中心配置 + 策略配置 |
| 联调 | _待排期_ | repayengine + 决策引擎 + 配置中心 |
| 测试 | _待排期_ | 功能测试 + 三笔扣款全链路 + 资损用例 |
| 上线 | _待排期_ | 先发配置，后发代码，灰度验证 |

---

## 附录

### A. 已有 deductAmtType 枚举值

源码路径：`repayengine-common/src/main/java/cn/caijiajia/repayengine/common/enums/DeductBillAmtTypeEnum.java`

```java
public enum DeductBillAmtTypeEnum {
    CUSTOMER_TOTAL("对客总应收金额"),
    FUND_TOTAL("资方应收金额"),
    PRINCIPAL_TOTAL("总本金"),
    FEE_TOTAL("总利息"),
    WARRANTY_FEE("担保费"),
    WARRANTY_FEE_IN("保1"),
    EARLY_SETTLE_FEE("提前结清手续费"),
    PRE_DEDUCT_AMT("前序扣款单总金额");
}
```

### B. EL 表达式变量表

以下变量在拆扣款单流程中可用，供 EL 表达式引用：

| 变量 | 含义 | 计算来源 |
|------|------|---------|
| `CUSTOMER_TOTAL` | 对客总应收 | `repaymentBill.getRepayAmount()` |
| `PRINCIPAL_TOTAL` | 总本金 | 试算结果 `PRINCIPAL` 成分求和 |
| `FEE_TOTAL` | 总利息 | 试算结果 `FEE` 成分求和 |
| `WARRANTY_FEE` | 担保费 | 试算结果 `WARRANTY_FEE` 成分求和 |
| `WARRANTY_FEE_IN` | 保1 | 试算结果 `WARRANTY_FEE_IN` 子成分求和 |
| `EARLY_SETTLE_FEE` | 提前结清手续费 | 试算结果 `EARLY_SETTLE_FEE` 成分求和 |
| `FUND_TOTAL` | 资方应收 | `needFundTrial=true` 时触发 feecalculator 计算 |
| `PRE_DEDUCT_AMT` | 前序已拆分累计 | 每轮循环动态累加已生成扣款单金额 |

### C. 关键代码参考

**拆扣款单主循环**（PH160030V1ServiceImpl.dealProcess）：

```java
// 按 deductSeqNo 排序
deductChannelStrategyBoList.sort(Comparator.comparingInt(DeductStrategyOutputBo::getDeductSeqNo));

for (DeductStrategyOutputBo deductStrategyOutputBo : deductChannelStrategyBoList) {
    // 已指定金额（如线下还款），直接使用
    if (deductStrategyOutputBo.getDeductAmount() != null && deductStrategyOutputBo.getDeductAmount() > 0) {
        deductBillList.add(...);
        continue;
    }
    // 更新前序累计
    deductAmtMapByType.put(PRE_DEDUCT_AMT, deductBillList.stream().mapToInt(DeductBill::getDeductAmount).sum());

    // 是否需要资方试算
    DeductAmtTypeConfigVo vo = deductAmtTypeConfigMap.get(deductStrategyOutputBo.getDeductAmtType());
    if (BooleanUtils.isTrue(vo.getNeedFundTrial())) {
        Integer fundTotal = calFundTotalAmt(repaymentBill, principalTotal, feeTotal);
        deductAmtMapByType.put(FUND_TOTAL, fundTotal);
    }

    // EL 表达式求值
    Integer amt = calDeductBillAmt(deductAmtMapByType, vo.getExpressionString());
    deductStrategyOutputBo.setDeductAmount(amt);
    deductBillList.add(...);
}
// 过滤金额为 0 的扣款单
deductBillList = deductBillList.stream().filter(bill -> bill.getDeductAmount() > 0).collect(Collectors.toList());
// 金额闭合校验
checkDeductBillAmount(repaymentBill, deductBillList);
```
