# 还款提交校验业务流程说明

## 一、概述

还款提交校验（repaychecksubmit）是还呗借还款系统中的核心业务流程之一，用于在用户提交还款前进行各项校验，确保还款操作的合法性和安全性。该流程基于 BizFlow 框架实现，通过组件化的方式完成多种校验和数据组装工作。

**BizFlow 流程标识**: `PF-lendbizhbloandeal-repay-repaychecksubmit_migrate` / `HBLOANDEAL_REPAY_REPAYCHECKSUBMIT`

## 二、业务流程架构

### 2.1 总体流程图

```
用户请求
   ↓
Controller 层（RepayPendingController.repayCheckSubmit）
   ↓
Service 层（MyPendingRepayService.handleRepayCheckSubmit）
   ↓
BizFlow 编排层（HbloandealRepayFlowService.runBizFlow）
   ↓
┌─────────────────────────────────────────┐
│  BizFlow 流程执行（按顺序）              │
├─────────────────────────────────────────┤
│  1. CommonGetUserInfoDataProcess        │  获取用户信息
│  2. CheckRepayDataProcess               │  数据组装与公共数据处理
│  3. CheckRepayProductRuleProcess        │  产品规则校验（AMC）
│  4. CheckRepayAuditProcess              │  还款结清审核
│  5. Component 组件处理                   │  组件化数据组装
│     - CheckRepayStageAmountComponent   │  分期金额组件
│     - CheckRepayCardComponent          │  银行卡组件
│     - CheckRepayAmountComponent        │  金额组件
│     - CheckRepayConfirmInfoComponent   │  确认信息组件
│     - CheckRepayThirdPayComponent      │  第三方支付组件
│     - CheckRepayOfflinePayComponent    │  线下还款组件
│  6. LayoutComponentProcess              │  布局组件处理
└─────────────────────────────────────────┘
   ↓
返回还款确认页数据（PendingRepayCheckSubmitResp）
```

### 2.2 核心入口

#### Controller 层
- **类**: `RepayPendingController`
- **方法**: `repayCheckSubmit(PendingRepayCheckSubmitReq)`
- **路径**: `/repay/pending/repayCheckSubmit`
- **位置**: `hbloandeal-repay/src/main/java/cn/caijiajia/hbloandeal/repay/controller/RepayPendingController.java:74`

#### Service 层
- **类**: `MyPendingRepayService`
- **方法**: `handleRepayCheckSubmit(PendingRepayCheckSubmitReq)`
- **位置**: `hbloandeal-repay/src/main/java/cn/caijiajia/hbloandeal/repay/service/pending/MyPendingRepayService.java:388`

## 三、分期制订单还款校验逻辑详解

### 3.1 核心校验服务

**类**: `PendingRepayStageCheckService`
**位置**: `hbloandeal-repay/src/main/java/cn/caijiajia/hbloandeal/repay/service/pending/module/check/PendingRepayStageCheckService.java`

### 3.2 主要校验方法

#### 3.2.1 checkSubmit() - 分期制还款主校验

**位置**: `PendingRepayStageCheckService.java:132`

**核心逻辑**:

1. **协商还款特殊处理**
   - 展期订单暂不支持打包还款
   - 不调用 `/repaySubmit/check` 接口

2. **灵活还款校验** (`freeRepayCheck`)
   - 检查灵活还款订单是否与其他订单混合还款
   - 灵活还款订单只能单独还款，不能打包
   - 根据还款日期给订单打标签（逾期/当日/未到期）

3. **分期计划数据组装**
   - 按订单分组，构建 `RepayOrderVo` 列表
   - 包含订单号、资方、资金包、分期计划详情等

4. **打包还款规则校验** (`checkRePackSubmit`)
   - 校验不同资方是否允许打包还款
   - 根据 `reTrialBankList` 白名单判断

5. **同程订单特殊校验** (`tongchengValid`)
   - 特定资方（同程）的订单不允许多笔打包还款

6. **调用 RepayFront 服务校验**
   ```
   repayFrontFeignClient.repayCheck(RepaymentCheckReq.builder()
       .uid(uid)
       .bizSerial(repayToken)
       .sceneCode(actionType)
       .repayOrderVoList(repayOrderVoList)
       .build());
   ```

7. **部分还款标识判断**
   - 根据 `checkResp.isShowAppPartRepayTag()` 判断是否展示部分还款标识
   - 设置 `repayOrderType` 为 `PART_REPAY_DATE_EXCEED`

8. **校验结果处理** (`handleCheckResult`)
   - 根据资方和错误码获取对应的错误提示
   - 支持多层级字典：默认字典 → 资方默认字典 → 资金包字典

#### 3.2.2 freeRepayCheck() - 灵活还款订单校验

**位置**: `PendingRepayStageCheckService.java:199`

**校验规则**:

1. **灵活还款订单互斥规则**
   - 多笔灵活还款订单不能同时还款（抛出异常 `FLEXIBLE_REPAY_WITH_OTHER_ORDER_ERROR_CODE`）
   - 灵活还款订单不能与其他类型订单打包还款

2. **订单类型标记**
   根据还款日期与当前日期的对比，给订单打上不同的标签：
   - `FREE_REPAY_DATE_EXCEED`: 逾期（还款日 < 当前日期）
   - `FREE_REPAY_DATE_TODAY`: 当日到期（还款日 = 当前日期）
   - `FREE_REPAY_DATE_AFTER_TODAY`: 未到期（还款日 > 当前日期）

3. **试算类型设置**
   - 逾期/当日到期: `TRIAL_SUB_TYPE_PLAN`（按分期试算）
   - 未到期: `TRIAL_SUB_TYPE_ORDER`（按订单试算）

#### 3.2.3 handleCheckResult() - 校验结果处理

**位置**: `PendingRepayStageCheckService.java:233`

**错误处理策略**:

1. **多层级字典匹配**
   ```
   错误描述获取优先级:
   资金包字典 > 资方默认字典 > 默认字典 > RepayFront 返回的错误描述
   ```

2. **字典结构**
   ```json
   {
     "default": {
       "default": "REPAY_DEFAULT_DICT_CODE"
     },
     "ASSET_BANK_CODE": {
       "default": "ASSET_BANK_DEFAULT_DICT",
       "ASSET_PRODUCT_ID": "ASSET_PRODUCT_DICT"
     }
   }
   ```

3. **特殊错误码处理**
   - `REPAY_CHECK_DUCK_PERIOD_ERROR_CODE`: 直接抛出异常
   - `REPAY_CHECK_ERROR_CODE`: 直接抛出异常
   - 其他错误码: 经过字典转换后抛出

#### 3.2.4 cardList() - 获取储蓄卡列表

**位置**: `PendingRepayStageCheckService.java:558`

**逻辑**:

1. **协商还款场景**
   - 根据协商计划的资方和资金包获取卡列表

2. **普通分期还款场景**
   - 按资金包分组获取卡列表

3. **卡源判断**
   - `cardListFromPaymentEngine()`: 判断是否从 PaymentEngine 获取
   - PaymentEngine: 调用 `cardDataFeignClient.getCardInfoList()`
   - CardEngine: 调用 `cardManagerService.getDebitCardList()`

4. **信用飞特殊处理**
   - 信用飞用户只取第一张卡

#### 3.2.5 thirdPayList() - 获取第三方支付方式

**位置**: `PendingRepayStageCheckService.java:453`

**支付方式获取**:

1. **调用 RepayFront 服务**
   ```
   repayFrontFeignClient.repayToolCheck(RepayToolCheckReq.builder()
       .uid(uid)
       .stageOrderInfoList(stageOrderInfoList)
       .bizSerial(repayToken)
       .build());
   ```

2. **支付宝特殊展示逻辑** (`handleAlipayDisplay`)

   **支付宝展示条件** (所有条件都满足才展示):
   - 支付宝开关打开 (`supportAlipay = true`)
   - 支付宝列表中未包含支付宝
   - 非轻资产
   - 还款渠道在支持列表中 (`supportChannel`)
   - APP 版本支持支付宝 (`supportAlipaySwitch = 1`)
   - 满足以下任一条件:
     * 金额超过限额 (`isOverLimit`)
     * 用户在支付宝客服白名单中
   - 资金包不在支付宝黑名单中 (`reAlipayBlackList`)

## 四、BizFlow Process 详解

### 4.1 CheckRepayDataProcess - 数据组装处理

**位置**: `hbloandeal-repay/src/main/java/cn/caijiajia/hbloandeal/repay/service/flow/process/check/CheckRepayDataProcess.java:66`

**核心功能**:

1. **获取用户基本信息**
   - 调用 `commonGetUserInfoDataProcess.fileUserInfo()`

2. **还款支付策略处理**

   **开关控制**: `repayStrategyDisplaySwitch`

   **策略获取** (`getRepayToolStrategy`):
   - 获取卡列表可用卡数量
   - 调用 `repayFrontFeignClient.repayToolCheckV2()` 获取支付策略
   - 支持的支付方式:
     * `ALIPAY_SDK`: 支付宝
     * `DEBIT_CARD`: 储蓄卡
     * `AO_OFFLINE_PAY`: 线下还款
     * `WECHAT_PAY`: 微信支付
     * `OVER_PAY`: 溢缴款

   **线下还款判断** (`offlileRepay`):
   - 开关控制 (`reverseRepaySwitch`)
   - 还享花 by 订单提前结清不支持
   - 轻资产不支持
   - 客服渠道进入直接支持
   - 金额超过限额（5万）且在 310 资金包中支持
   - APP 端大于 5 万拦截（可配置）

3. **提前结清策略处理** (`buildRepayFrontEarlySettleResult`)

   **还款优化 6.0 功能**:
   - 计算整笔订单优惠金额（已还+待还）
   - 优惠金额包括:
     * `schdTotRebateGuarFeeAmt`: 担保费应返现金额
     * `schdTotRebateInterestAmt`: 手续费应返现金额
     * `schdTotRebatePrinAmt`: 本金应返现金额
     * `couponFeeDownAmount`: 优惠券优惠金额
     * `couponWarrantyFeeDownAmount`: 优惠券担保金额
   - 调用 `repayFrontFeignClient.settleShowCheck()` 获取提前结清弹窗策略

4. **构建通用返回数据** (`buildCommonDataResp`)
   - `repayToken`: 还款令牌
   - `behaviorId`: 行为ID
   - `repayOrderType`: 还款订单类型
   - `repayToolStyle`: 支付样式（推荐折叠/其他折叠）
   - `repayTool`: 支付工具顺序列表

5. **支付协议检查** (`needSign`)
   - 调用 `contractFeignClient.getSceneTemplateSignMapping()` 检查是否需要签约新协议
   - 返回未签约的协议版本

### 4.2 CheckRepayProductRuleProcess - 产品规则校验

**位置**: `hbloandeal-repay/src/main/java/cn/caijiajia/hbloandeal/repay/service/flow/process/check/CheckRepayProductRuleProcess.java:24`

**核心功能**:

1. **AMC 还款校验**
   - 检查是否有 AMC（资产管理公司）分期计划
   - 调用 `amcRepayService.buildAmcPopupFromPlans()` 构建 AMC 弹窗信息
   - 如果存在 AMC 弹窗，设置 `FINISH = true` 并返回弹窗信息

### 4.3 CheckRepayAuditProcess - 还款结清审核

**位置**: `hbloandeal-repay/src/main/java/cn/caijiajia/hbloandeal/repay/service/flow/process/check/CheckRepayAuditProcess.java:28`

**核心功能**:

1. **不需要审核的场景**
   - 还享花 by 订单结清
   - 协商还款订单
   - 灵活还款订单

2. **还款结清审核** (`pendingRepayAudit`)
   - 调用 `pendingClearAuditService.pendingRepayAudit()`
   - 如果需要人工审核，返回弹窗信息
   - 设置 `FINISH = true` 并返回 `earlySettle = true`

## 五、Component 组件详解

### 5.1 CheckRepayStageAmountComponent - 分期金额组件

**位置**: `hbloandeal-repay/src/main/java/cn/caijiajia/hbloandeal/repay/service/flow/component/CheckRepayStageAmountComponent.java:46`

**核心功能**:

1. **随借随还费用明细**
   - 产品类型为 `ANY_REPAY` 时组装费用明细
   - 调用 `pendingRepayStageCheckService.getRepayAmountComponent()`

2. **提前结清提示**

   **轻资产提前结清**:
   - 实际还款金额 ≠ 总还款金额时展示提示
   - 提示信息来自配置 `earlySettleV2TipConfig.LIGHT`

   **重资产���前结清**:
   - 总还款金额 > 实际还款金额时展示提示
   - 提示信息来自配置 `earlySettleV2TipConfig.HEAVY_ACTUAL`

3. **AMC 分账金额计算** (`buildAmcSplitAmount`)
   - 根据 AMC 配置的费项列表计算 AMC 金额
   - 费项包括: 本金、手续费、担保费、利息、提前结清费、AMC费
   - 计算正常还款金额 = 实际还款金额 - AMC 金额

4. **还款明细模块** (`buildRepayAmtDetails`)
   - 仅重资产展示还款明细
   - 包含本金、利息、罚息、滞纳金、担保费等明细

5. **部分还款最大金额缓存**
   - 缓存部分还款的最大金额到 Redis（1小时）

### 5.2 CheckRepayCardComponent - 银行卡组件

**核心功能**:
- 获取用户绑定的储蓄卡列表
- 构建银行卡限额信息
- 处理默认卡选择逻辑

### 5.3 CheckRepayConfirmInfoComponent - 确认信息组件

**核心功能**:
- 构建还款确认页的提示信息
- 处理优惠券挽留弹窗
- 构建确认按钮文案

### 5.4 CheckRepayThirdPayComponent - 第三方支付组件

**核心功能**:
- 获取支持的第三方支付方式
- 处理支付宝、微信支付的展示逻辑
- 构建支付方式列表

### 5.5 CheckRepayOfflinePayComponent - 线下还款组件

**核心功能**:
- 判断是否支持线下还款
- 构建线下还款预约信息
- 处理线下还款限制逻辑

## 六、关键数据结构

### 6.1 请求参数 (PendingRepayCheckSubmitReq)

```json
{
  "uid": "用户ID",
  "repayToken": "还款令牌",
  "repaymentList": [
    {
      "orderNo": "订单号",
      "planNo": "分期计划号",
      "stageNo": "期数"
    }
  ],
  "billCycleList": ["账单周期列表"],
  "repaymentType": "还款类型（SEVEN_DAY/ALL）",
  "productType": "产品类型（STAGE/ENJOY_PAY）",
  "repayAmount": "还款金额（部分还款时传入）",
  "manualAmountFlag": "是否手动输入金额",
  "displayReserve": "是否展示线下还款",
  "repayEntrance": "还款入口",
  "supportPayTypeList": ["支持的支付方式列表"]
}
```

### 6.2 返回数据 (PendingRepayCheckSubmitResp)

```json
{
  "repayAmount": "还款金额",
  "actualRepayAmount": "实际还款金额",
  "minRepayAmount": "最小还款金额",
  "maxRepayAmount": "最大还款金额",
  "rebateAmount": "返现金额",
  "earlySettle": "是否提前结清",
  "earlySettleFee": "提前结清费用",
  "showEarlySettleFee": "是否展示提前结清费用",
  "productType": "产品类型",
  "repayToken": "还款令牌",
  "cards": [
    {
      "cardId": "银行卡ID",
      "bankName": "银行名称",
      "shortCardNo": "卡号后四位",
      "isDefault": "是否默认卡",
      "available": "是否可用",
      "cardType": "卡类型"
    }
  ],
  "thirdPayList": [
    {
      "repayWay": "支付方式（ALIPAY/WECHAT）",
      "repayWayType": "支付方式类型",
      "repayWayTitle": "支付方式标题",
      "repayWayDesc": "支付方式描述"
    }
  ],
  "repayTool": [
    {
      "type": "支付工具类型",
      "order": "排序",
      "fold": "是否折叠",
      "groupFlag": "分组标识",
      "defaultChosen": "是否默认选中",
      "repayTypeContractInfo": {
        "contractDesc": "协议描述",
        "contractUrl": "协议链接",
        "contractSceneCode": "协议场景码",
        "contractSubSceneCode": "协议子场景码"
      }
    }
  ],
  "repayToolStyle": {
    "recommendSetFold": "推荐组是否折叠",
    "otherSetFold": "其他组是否折叠"
  },
  "repayAmountComponent": {
    "amount": "总费用",
    "amountCaption": "总费用标题",
    "items": [
      {
        "name": "费用项名称",
        "value": "费用项金额"
      }
    ]
  },
  "earlySettleTip": {
    "tipMarkDown": "提示文案",
    "backgroundColor": "背景色",
    "trackName": "埋点名称"
  },
  "reverseRepay": {
    "title": "线下还款标题",
    "desc": "线下还款描述",
    "buttonText": "按钮文案"
  },
  "showDialog": "是否展示弹窗",
  "popInfo": {
    "title": "弹窗标题",
    "content": "弹窗内容",
    "buttons": ["按钮列表"]
  },
  "amcPopupInfo": {
    "title": "AMC弹窗标题",
    "content": "AMC弹窗内容"
  },
  "amcPayAmount": "AMC支付金额",
  "normalRepayAmount": "正常还款金额",
  "amcPayDesc": "AMC支付描述",
  "repayAmtDetails": {
    "title": "还款明细标题",
    "items": [
      {
        "name": "明细项名称",
        "value": "明细项金额"
      }
    ]
  }
}
```

## 七、外部服务依赖

### 7.1 RepayFront 服务

- **repayCheck**: 还款校验接口
- **repayToolCheck**: 支付工具校验接口
- **repayToolCheckV2**: 支付工具校验接口 V2
- **settleShowCheck**: 提前结清弹窗策略接口

### 7.2 CardEngine / PaymentEngine 服务

- **getCardInfoList**: 获取银行卡列表
- **getDebitCardList**: 获取储蓄卡列表

### 7.3 TradeOrder 服务

- **queryStagePlan**: 查询分期计划

### 7.4 Contract 服务

- **getSceneTemplateSignMapping**: 获取协议签约映射

## 八、配置说明

### 8.1 核心配置项

#### FlowRepayConfig
```yaml
hbloandeal_repay_flow_config:
  check: "hbloandeal-repay-repaychecksubmit"
  submit: "hbloandeal-repay-repaysubmit"

hbloandeal_repay_flow_move_config:
  check: "HBLOANDEAL_REPAY_REPAYCHECKSUBMIT"
  submit: "HBLOANDEAL_REPAY_REPAYSUBMIT"
```

#### OfflineServiceConfig
```yaml
# 线下还款配置
reverseRepaySwitch: 1  # 线下还款开关
offLineReverseConfig:
  supportEnjoyPay: false  # 是否支持还享花
  limitAmount: 50000  # 限额（单位：分）
  appAccept: false  # APP端是否接受
```

#### RepaySubmitConfig
```yaml
# 打包还款白名单
reTrialBankList: ["BANK_A", "BANK_B"]

# 支付��黑名单
reAlipayBlackList: ["ASSET_ID_1", "ASSET_ID_2"]
```

#### SwitchConfig
```yaml
# 还款策略展示开关
repayStrategyDisplaySwitch: true

# 部分还款开关
hbloandealPartRepaySwitch: 1

# 还款工具卡数量开关
repayToolCardNumSwitch: true
```

## 九、异常处理

### 9.1 常见错误码

| 错误码 | 描述 | 处理方式 |
|-------|------|---------|
| `FLEXIBLE_REPAY_WITH_OTHER_ORDER_ERROR_CODE` | 灵活还款订单与其他订单混合还款 | 直接抛出异常，提示用户灵活还款订单只能单独还款 |
| `REPAY_BY_ORDER_CHECK_ERROR_CODE` | 同程订单不允许打包还款 | 直接抛出异常，提示用户按订单还款 |
| `REPAY_BY_ORDER_PACK_CHECK_ERROR_CODE` | 打包还款规则校验失败 | 直接抛出异常，提示用户不能混合资方还款 |
| `REPAY_CHECK_ERROR_CODE` | 还款校验通用错误 | 直接抛出异常，使用字典转换后的错误描述 |
| `REPAY_CHECK_DUCK_PERIOD_ERROR_CODE` | 逾期检查错误 | 直接抛出异常 |

### 9.2 错误字典优先级

```
资金包字典 > 资方默认字典 > 默认字典 > RepayFront 返回的错误描述
```

## 十、性能优化点

### 10.1 缓存策略

1. **还款试算结果缓存**
   - Key: `repayToken`
   - Value: 还款计划列表
   - 过期时间: 1小时

2. **部分还款最大金额缓存**
   - Key: `{uid}:REPAY_MAX_REPAY_AMOUNT:{repayToken}`
   - Value: 最大还款金额
   - 过期时间: 1小时

3. **极速还款校验信息缓存**
   - Key: `{uid}:REPAY_FAST_CHECK_INFO`
   - Value: 还款校验请求参数
   - 过期时间: 配置决定

### 10.2 并行调用

1. **获取卡列表与支付策略并行**
   - 在 `CheckRepayDataProcess` 中，获取卡列表可用卡数量后，直接传入支付策略接口
   - 避免串行等待

2. **组件处理并行**
   - BizFlow 框架支持组件并行处理
   - 多个不相关的组件可以并行执行

## 十一、扩展性设计

### 11.1 组件化架构

- 每个 Component 独立处理特定业务逻辑
- 新增校验逻辑只需添加新的 Component
- 支持灵活的组件编排

### 11.2 策略模式

- 支付工具策略（RepayToolStrategy）
- 线下还款策略（OfflineRepayStrategy）
- 提前结清策略（EarlySettleStrategy）

### 11.3 配置驱动

- 大部分业务规则通过配置控制
- 支持动态调整业务流程
- 降低代码修改频率

## 十二、时序图

### 12.1 主流程时序图

```mermaid
sequenceDiagram
    actor 用户
    participant Controller as RepayPendingController
    participant Service as MyPendingRepayService
    participant FlowService as HbloandealRepayFlowService
    participant DataProcess as CheckRepayDataProcess
    participant ProductProcess as CheckRepayProductRuleProcess
    participant AuditProcess as CheckRepayAuditProcess
    participant StageCheck as PendingRepayStageCheckService
    participant RepayFront as RepayFrontFeignClient

    用户->>Controller: POST /repayCheckSubmit
    activate Controller
    Controller->>Service: handleRepayCheckSubmit()
    activate Service
    Service->>FlowService: runBizFlow()
    activate FlowService

    FlowService->>DataProcess: doProcess()
    activate DataProcess
    DataProcess->>DataProcess: 获取用户信息
    DataProcess->>DataProcess: 判断还款支付策略
    DataProcess->>RepayFront: repayToolCheckV2()
    RepayFront-->>DataProcess: 支付策略结果
    DataProcess->>DataProcess: 构建通用数据
    DataProcess-->>FlowService: 返回处理结果
    deactivate DataProcess

    FlowService->>ProductProcess: doProcess()
    activate ProductProcess
    ProductProcess->>ProductProcess: AMC还款校验
    ProductProcess-->>FlowService: 返回处理结果
    deactivate ProductProcess

    FlowService->>AuditProcess: doProcess()
    activate AuditProcess
    AuditProcess->>StageCheck: pendingRepayAudit()
    activate StageCheck
    StageCheck-->>AuditProcess: 审核结果
    deactivate StageCheck
    AuditProcess-->>FlowService: 返回处理结果
    deactivate AuditProcess

    FlowService->>StageCheck: checkSubmit()
    activate StageCheck
    StageCheck->>StageCheck: freeRepayCheck()
    StageCheck->>StageCheck: checkRePackSubmit()
    StageCheck->>RepayFront: repayCheck()
    RepayFront-->>StageCheck: 校验结果
    StageCheck->>StageCheck: handleCheckResult()
    StageCheck-->>FlowService: 返回校验结果
    deactivate StageCheck

    FlowService->>FlowService: 组件处理（Component）
    FlowService-->>Service: 返回BizflowResp
    deactivate FlowService
    Service-->>Controller: 返回PendingRepayCheckSubmitResp
    deactivate Service
    Controller-->>用户: 返回还款确认页数据
    deactivate Controller
```

### 12.2 分期制订单校验时序图

```mermaid
sequenceDiagram
    participant StageCheck as PendingRepayStageCheckService
    participant RepayFront as RepayFrontFeignClient
    participant Dict as 字典服务

    activate StageCheck
    Note over StageCheck: checkSubmit()

    StageCheck->>StageCheck: 协商还款判断
    Note right of StageCheck: 展期订单直接返回

    StageCheck->>StageCheck: freeRepayCheck()
    Note right of StageCheck: 检查灵活还款规则:<br/>- 不能多笔灵活还款<br/>- 不能与其他订单混合<br/>- 根据日期打标签

    StageCheck->>StageCheck: 组装RepayOrderVo
    Note right of StageCheck: 按订单分组:<br/>- 订单号<br/>- 资方<br/>- 资金包<br/>- 分期计划列表

    StageCheck->>StageCheck: checkRePackSubmit()
    Note right of StageCheck: 打包还款白名单校验

    StageCheck->>StageCheck: tongchengValid()
    Note right of StageCheck: 同程订单打包校验

    StageCheck->>RepayFront: repayCheck()
    activate RepayFront
    RepayFront-->>StageCheck: RepaymentCheckResp
    deactivate RepayFront

    StageCheck->>StageCheck: 判断部分还款标识

    StageCheck->>StageCheck: handleCheckResult()

    StageCheck->>Dict: getDefaultDictMsg()
    activate Dict
    Dict-->>StageCheck: 默认错误描述
    deactivate Dict

    StageCheck->>Dict: getAssetBankDictMsg()
    activate Dict
    Dict-->>StageCheck: 资方错误描述
    deactivate Dict

    StageCheck->>Dict: getAssetIdDictMsg()
    activate Dict
    Dict-->>StageCheck: 资金包错误描述
    deactivate Dict

    alt 校验失败
        StageCheck->>StageCheck: 抛出异常
        Note right of StageCheck: 优先级:<br/>资金包字典 ><br/>资方字典 ><br/>默认字典 ><br/>原始描述
    end

    StageCheck-->>StageCheck: 返回校验结果
    deactivate StageCheck
```

## 十三、关键代码位置索引

| 功能模块 | 类/方法 | 文件路径 | 行号 |
|---------|--------|---------|------|
| Controller 入口 | RepayPendingController.repayCheckSubmit() | hbloandeal-repay/src/main/java/cn/caijiajia/hbloandeal/repay/controller/RepayPendingController.java | 74 |
| Service 主流程 | MyPendingRepayService.handleRepayCheckSubmit() | hbloandeal-repay/src/main/java/cn/caijiajia/hbloandeal/repay/service/pending/MyPendingRepayService.java | 388 |
| 数据组装 Process | CheckRepayDataProcess.doProcess() | hbloandeal-repay/src/main/java/cn/caijiajia/hbloandeal/repay/service/flow/process/check/CheckRepayDataProcess.java | 122 |
| 产品规则校验 Process | CheckRepayProductRuleProcess.doProcess() | hbloandeal-repay/src/main/java/cn/caijiajia/hbloandeal/repay/service/flow/process/check/CheckRepayProductRuleProcess.java | 30 |
| 还款审核 Process | CheckRepayAuditProcess.doProcess() | hbloandeal-repay/src/main/java/cn/caijiajia/hbloandeal/repay/service/flow/process/check/CheckRepayAuditProcess.java | 34 |
| 分期制主校验 | PendingRepayStageCheckService.checkSubmit() | hbloandeal-repay/src/main/java/cn/caijiajia/hbloandeal/repay/service/pending/module/check/PendingRepayStageCheckService.java | 132 |
| 灵活还款校验 | PendingRepayStageCheckService.freeRepayCheck() | hbloandeal-repay/src/main/java/cn/caijiajia/hbloandeal/repay/service/pending/module/check/PendingRepayStageCheckService.java | 199 |
| 校验结果处理 | PendingRepayStageCheckService.handleCheckResult() | hbloandeal-repay/src/main/java/cn/caijiajia/hbloandeal/repay/service/pending/module/check/PendingRepayStageCheckService.java | 233 |
| 分期金额组件 | CheckRepayStageAmountComponent.handleData() | hbloandeal-repay/src/main/java/cn/caijiajia/hbloandeal/repay/service/flow/component/CheckRepayStageAmountComponent.java | 83 |

## 十四、总结

还款提交��验流程是一个复杂的业务流程，涉及多个维度的校验和数据组装：

### 14.1 核心特点

1. **基于 BizFlow 框架**: 采用组件化、流程化的设计，易于扩展和维护
2. **多层校验机制**: 包括产品规则、还款审核、分期制校验等多个层次
3. **灵活的配置驱动**: 大部分业务规则通过配置控制，降低代码修改频率
4. **完善的异常处理**: 支持多层级字典匹配，提供友好的错误提示
5. **性能优化**: 采用缓存、并行调用等策略提升性能

### 14.2 关键业务逻辑

1. **分期制订单校验**: 支持灵活还款、打包还款、部分还款等多种场景
2. **支付工具策略**: 根据用户、订单、金额等维度动态决定支付方式
3. **线下还款判断**: 根据金额、资方、渠道等条件判断是否支持线下还款
4. **提前结清处理**: 区分轻资产和重资产，提供不同的提前结清策略
5. **AMC 分账处理**: 支持 AMC 资产的分账还款

### 14.3 扩展建议

1. **新增支付方式**: 在 RepayToolStrategy 中添加新的支付方式枚举和处理逻辑
2. **新增校验规则**: 创建新的 Component 并在流程配置中注册
3. **新增资方规则**: 在配置中添加资方特定的字典和规则
4. **性能优化**: 考虑更多的并行处理和缓存策略

---

**文档版本**: v1.0
**生成日期**: 2026-02-27
**维护人**: Claude Code
**相关 JIRA**: REQ-34274