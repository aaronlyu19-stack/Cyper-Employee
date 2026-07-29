# 业务枚举文档

## 概述

本文档记录 LendEngine 借款引擎所有的业务枚举类型及其说明。

---

## 1. 业务类型枚举 (BizTypeCode)

**位置**: `cn.caijiajia.lendengine.constant.BizTypeCode`

**说明**: 定义系统支持的所有借款业务类型。

### 枚举值

| 枚举值 | 中文名称 | 说明 |
|-------|---------|------|
| BALANCE_TRANSFER | 余额代偿 | 余额代偿业务 |
| CASH | 现金贷 | 现金贷业务 |
| JXD | 急现 | 急现业务 |
| JXD_API | 急现API | 急现API业务 |
| LARGE_LOAN | 大额贷 | 大额贷业务 |
| HUGE_LOAN | 大额贷 | 大额贷业务(同LARGE_LOAN) |
| TRIAL_FUND | 体验金 | 体验金业务 |
| ENJOY_PAY | 还享花 | 还享花业务 (已废弃@Deprecated) |
| FLASH_PAY | 闪付 | 闪付业务 |
| FLASH_PAY_EMPLOYEE | 员工贷 | 员工贷业务 |
| ECOM_PAY | 电商支付 | 电商支付业务 |
| HUGE_LOAN_OFFLINE | 线下大额贷 | 线下大额贷业务 |
| BUSINESS_LOAN | 小微业主贷 | 小微业主贷业务 |
| CREDIT_TRANSACTION | 白条 | 白条业务 |
| HB_IMPREST | 备用金 | 备用金业务 |
| API_ASSET | API重资产 | API重资产业务 |
| API_LIGHT | API轻资产 | API轻资产业务 |

### 常用判断方法

```java
// 静态方法判断
boolean isCash = BizTypeCode.isCash("CASH");
boolean isCash2 = BizTypeCode.isCash(BizTypeCode.CASH);

// 实例方法判断
BizTypeCode bizType = BizTypeCode.CASH;
boolean result = bizType.isCash();
```

### 提供的判断方法

- `isBalanceTransfer()`: 是否为余额代偿
- `isCash()`: 是否为现金贷
- `isLargeLoan()`: 是否为大额贷
- `isHugeLoan()`: 是否为大额贷
- `isJxd()`: 是否为急现
- `isJxdApi()`: 是否为急现API
- `isEnjoyPay()`: 是否为还享花
- `isEcomPay()`: 是否为电商支付
- `isFLASH_PAY()`: 是否为闪付
- `isFLASH_PAY_EMPLOYEE()`: 是否为员工贷
- `isHugeLoanOffLine()`: 是否为线下大额贷
- `isBusinessLoan()`: 是否为小微业主贷
- `isApiAsset()`: 是否为API重资产
- `isCreditTranaction()`: 是否为白条
- `isHBIMPREST()`: 是否为备用金
- `isApiLight()`: 是否为API轻资产
- `isTrialFund()`: 是否为体验金

---

## 2. 借款来源枚举 (LendSourceCode)

**位置**: `cn.caijiajia.lendengine.common.constant.LendSourceCode`

**说明**: 定义借款的来源渠道。**注意**: 该枚举已标记为 `@Deprecated`。

### 枚举值分类

#### 2.1 自有渠道

| 枚举值 | 中文名称 | 说明 |
|-------|---------|------|
| H5 | h5 | H5页面 |
| APP | app | APP应用 |
| HB | 还呗 | 还呗渠道 |
| HB_CASH | 还享借 | 还享借渠道 |
| HB_PAY | 还享花 | 还享花渠道 |
| HB_DS | 直销渠道 | 直销渠道 |
| HB_FZZX | 分众专享 | 分众专享 |
| HB_ZHXLOAN | 禾享贷 | 禾享贷 |
| HNB | 还呗 | 还呗 |
| WEAPP | 微信小程序 | 微信小程序 |
| WEAPP_ZHXLOAN | 禾享贷 | 禾享贷小程序 |
| WEAPP_CASH | 还享借 | 还享借小程序 |
| ALIPAY_H5 | H5全流程-支付宝 | 支付宝H5 |
| BAIDUMINI | 百度小程序 | 百度小程序 |
| DOUYINMINI | 抖音小程序 | 抖音小程序 |

#### 2.2 外部渠道

| 枚举值 | 中文名称 | 说明 |
|-------|---------|------|
| CALLBOX | 外呼 | 外呼渠道 |
| LANSHAN | 蓝山 | 蓝山渠道 |
| STAGESTORE | 商城分期 | 商城分期 |
| ZAIMI_STORE | 在米商城 | 在米商城 |

#### 2.3 API渠道

| 枚举值 | 中文名称 | 说明 |
|-------|---------|------|
| API_BAIDU | 百度渠道 | 百度API渠道 |
| API_RONG360 | 融360渠道 | 融360API渠道 |
| API_FANLI | 返利渠道 | 返利API渠道 |
| API_WACAI | 挖财渠道 | 挖财API渠道 |
| API_JIXIAN | 极限渠道 | 极限API渠道 |
| API_U51 | U51渠道 | U51API渠道 |
| API_ZHAOLIAN | 招联渠道 | 招联API渠道 |
| API_TONGCHENG | 同程 | 同程API |
| API_JIANBING | 51公积金 | 51公积金API |
| API_SINA | 新浪 | 新浪API |
| API_TOUTIAO | 头条 | 头条API |
| API_BEE | 蜜小蜂 | 蜜小蜂API |
| API_QIHU360 | 奇虎360 | 奇虎360API |
| API_ZHONGXIN | 中信信期贷 | 中信信期贷API |
| API_KY | 快鱼分期 | 快鱼分期API |
| API_HELLO | 哈啰（API） | 哈啰API |
| API_PPD | 拍拍贷（API） | 拍拍贷API |
| API_TCJR | 甜橙借钱（API） | 甜橙借钱API |
| API_VIVO | VIVO（API） | VIVOAPI |
| API_BRYC | 百融（API） | 百融API |
| API_WYD | 联通（API） | 联通API |
| API_DDJR | 滴滴（API） | 滴滴API |
| API_ELMAPI | 饿了么（API） | 饿了么API |
| API_ZAXD | 众安（API） | 众安API |
| API_JDJQ | 京东（API） | 京东API |
| API_TCKJ | 58同城（API） | 58同城API |
| API_TCFQ | 甜橙橙分期（API） | 甜橙橙分期API |
| API_SKZX | 360借条（API） | 360借条API |
| API_AQY | 爱奇艺（API） | 爱奇艺API |
| API_FQL | 分期乐（API） | 分期乐API |
| API_YQG | 洋钱罐（API） | 洋钱罐API |
| API_XYKD | 小赢（API） | 小赢API |
| API_DXM | 度小满（API） | 度小满API |
| API_NWD | 你我贷（API） | 你我贷API |
| API_YXH | 宜享花（API） | 宜享花API |
| API_KSQB | 快手36（API） | 快手36API |
| API_MSXJ | 马消（API） | 马消API |
| API_HTJR | OPPO（API） | OPPOAPI |
| API_RD_VIVO | VIVO（融担） | VIVO融担API |
| API_KSJQ | 快手24（API） | 快手24API |
| API_JXH | 戒享花（API） | 戒享花API |
| API_LXJ | 乐享借（API） | 乐享借API |
| API_SMY | 省呗（API） | 省呗API |
| API_HYJQ | 花鸭借钱（API） | 花鸭借钱API |
| API_TRIP | 携程金融（API） | 携程金融API |
| API_XYKJ | 信也科技（API） | 信也科技API |
| API_GMJR | 国美金融（API） | 国美金融API |
| API_ZYQ | 哈啰联营（API） | 哈啰联营API |

---

## 3. 账户类型枚举 (LendAccountTypeEnum)

**位置**: `cn.caijiajia.lendengine.common.constant.LendAccountTypeEnum`

**说明**: 定义借款账户类型。

### 枚举值

| 枚举值 | 中文名称 | 说明 |
|-------|---------|------|
| BT | BT | BT账户类型 |
| TT_CREDITED | TT已授信 | TT已授信账户类型 |
| TT_NO_CREDIT | TT未授信 | TT未授信账户类型 |

### 判断方法

```java
// 静态判断
boolean isBt = LendAccountTypeEnum.isBt("BT");
boolean isTtCredited = LendAccountTypeEnum.isTtCredited(accountType);

// 实例判断
LendAccountTypeEnum type = LendAccountTypeEnum.BT;
boolean result = type.isBt();
```

---

## 4. 还款方式枚举 (RepaymentEnum)

**位置**: `cn.caijiajia.lendengine.common.constant.RepaymentEnum`

**说明**: 定义借款的还款方式。

### 枚举值

| 枚举值 | 中文名称 | 说明 |
|-------|---------|------|
| ANY_REPAY | 随借随还 | 随时借款随时还款 |
| PLAN_REPAY | 分期还款 | 按照分期计划还款 |
| FREE_REPAY | 灵活还款 | 灵活的还款方式 |

### 判断方法

```java
// 判断是否为随借随还
boolean isAnyRepay = RepaymentEnum.isRepayAny("ANY_REPAY");

// 判断是否为分期还款
boolean isPlanRepay = RepaymentEnum.isRepayByStagePlan("PLAN_REPAY");

// 判断是否为灵活还款
boolean isFreeRepay = RepaymentEnum.isFreeRepay("FREE_REPAY");
```

---

## 5. 资产类型枚举 (AssetTypeEnum)

**位置**: `cn.caijiajia.lendengine.common.constant.AssetTypeEnum`

**说明**: 定义资产类型。

### 枚举值

| 枚举值 | 说明 |
|-------|------|
| HEAVY | 重资产 |
| LIGHT | 轻资产 |

---

## 6. 借款路由方式枚举

### 6.1 重资产路由方式 (LendRouteWayEnum)

**位置**: `cn.caijiajia.lendengine.common.constant.LendRouteWayEnum`

**说明**: 定义重资产借款的路由方式。

### 6.2 轻资产路由方式 (LightLendRouteWayEnum)

**位置**: `cn.caijiajia.lendengine.common.constant.LightLendRouteWayEnum`

**说明**: 定义轻资产借款的路由方式。

---

## 7. 借款Hold类型枚举 (LendHoldTypeEnum)

**位置**:
- `cn.caijiajia.lendengine.common.constant.LendHoldTypeEnum`
- `cn.caijiajia.lendengine.constant.LendHoldTypeEnum`

**说明**: 定义借款Hold(暂缓/保留)的类型。

---

## 8. 优惠券相关枚举

### 8.1 优惠券使用限制枚举 (CouponUseLimitEnum)

**位置**: `cn.caijiajia.lendengine.common.constant.CouponUseLimitEnum`

**说明**: 定义优惠券的使用限制条件。

### 8.2 优惠券过滤检查提示枚举 (CouponFilterCheckTipsEnum)

**位置**: `cn.caijiajia.lendengine.common.constant.CouponFilterCheckTipsEnum`

**说明**: 定义优惠券过滤时的检查提示信息。

### 8.3 优惠券使用业务类型枚举 (UseCouponBusinessTypeEnum)

**位置**: `cn.caijiajia.lendengine.common.constant.UseCouponBusinessTypeEnum`

**说明**: 定义可以使用优惠券的业务类型。

---

## 9. 银行相关枚举

### 9.1 银行状态枚举 (BankStatusEnum)

**位置**: `cn.caijiajia.lendengine.common.constant.BankStatusEnum`

**说明**: 定义银行的状态。

### 9.2 银行支持代码 (BankSupportCode)

**位置**: `cn.caijiajia.lendengine.common.constant.BankSupportCode`

**说明**: 定义支持的银行代码。

---

## 10. 业务流程枚举

### 10.1 业务流程节点枚举 (BizFlowNodeEnum)

**位置**: `cn.caijiajia.lendengine.common.constant.BizFlowNodeEnum`

**说明**: 定义业务流程中的节点类型。

### 10.2 监控步骤枚举 (MonitorStepEnum)

**位置**: `cn.caijiajia.lendengine.constant.MonitorStepEnum`

**说明**: 定义监控的步骤节点。

### 10.3 借款步骤枚举 (LendStepEnum)

**位置**: `cn.caijiajia.lendengine.constant.LendStepEnum`

**说明**: 定义借款流程的步骤。

---

## 11. 其他业务枚举

### 11.1 序列号类型枚举 (SequenceTypeEnum)

**位置**: `cn.caijiajia.lendengine.common.constant.SequenceTypeEnum`

**说明**: 定义序列号的类型。

### 11.2 事件处理方式枚举 (EventDealWayEnum)

**位置**: `cn.caijiajia.lendengine.common.constant.EventDealWayEnum`

**说明**: 定义事件的处理方式。

### 11.3 借款金额单位枚举 (LendAmountUnitEnum)

**位置**: `cn.caijiajia.lendengine.common.constant.LendAmountUnitEnum`

**说明**: 定义借款金额的单位。

### 11.4 钉钉通知项枚举 (DingNoticeItemEnum)

**位置**: `cn.caijiajia.lendengine.common.constant.DingNoticeItemEnum`

**说明**: 定义钉钉通知的项目类型。

### 11.5 特征Hub标签枚举 (FeatureHubLabelEnum)

**位置**: `cn.caijiajia.lendengine.common.constant.FeatureHubLabelEnum`

**说明**: 定义特征Hub的标签类型。

### 11.6 特征Hub ID类型枚举 (FeatureHubIdTypeEnum)

**位置**: `cn.caijiajia.lendengine.common.constant.FeatureHubIdTypeEnum`

**说明**: 定义特征Hub的ID类型。

### 11.7 资金借款模式枚举 (FundLendModeEnum)

**位置**: `cn.caijiajia.lendengine.common.constant.FundLendModeEnum`

**说明**: 定义资金的借款模式。

### 11.8 借款阻断供应商枚举 (LendBlockSupplierEnum)

**位置**: `cn.caijiajia.lendengine.common.constant.LendBlockSupplierEnum`

**说明**: 定义借款阻断的供应商类型。

### 11.9 订单Hold类型枚举 (OrderHoldTypeEnum)

**位置**: `cn.caijiajia.lendengine.common.constant.OrderHoldTypeEnum`

**说明**: 定义订单Hold的类型。

### 11.10 还款渠道枚举 (RepayChannelEnum)

**位置**: `cn.caijiajia.lendengine.constant.RepayChannelEnum`

**说明**: 定义还款的渠道。

### 11.11 借款审核枚举 (LoanAuditEnum)

**位置**: `cn.caijiajia.lendengine.constant.LoanAuditEnum`

**说明**: 定义借款审核的状态。

### 11.12 产品合同场景枚举 (ProductContractSceneEnum)

**位置**: `cn.caijiajia.lendengine.constant.ProductContractSceneEnum`

**说明**: 定义产品合同的场景类型。

### 11.13 授信审核结果枚举 (CreditAuditResultEnum)

**位置**: `cn.caijiajia.lendengine.lendapply.bizflow.process.commit.creditaudit.constant.CreditAuditResultEnum`

**说明**: 定义授信审核的结果。

### 11.14 借款扩展字段枚举 (LendExtFieldEnum)

**位置**: `cn.caijiajia.lendengine.constant.LendExtFieldEnum`

**说明**: 定义借款的扩展字段类型。

### 11.15 修复类型枚举 (RepairTypeEnum)

**位置**: `cn.caijiajia.lendengine.constant.RepairTypeEnum`

**说明**: 定义数据修复的类型。

### 11.16 轻资产路由过滤原因枚举 (LightRouteFilterReasonEnum)

**位置**: `cn.caijiajia.lendengine.constant.LightRouteFilterReasonEnum`

**说明**: 定义轻资产路由过滤的原因。

### 11.17 轻资产资金路由步骤枚举 (LightFundRouteStepEnum)

**位置**: `cn.caijiajia.lendengine.constant.LightFundRouteStepEnum`

**说明**: 定义轻资产资金路由的步骤。

---

## 使用说明

### 1. 获取枚举值

```java
// 通过name获取
BizTypeCode bizType = BizTypeCode.valueOf("CASH");

// 通过自定义方法获取(部分枚举提供)
LendSourceCode source = LendSourceCode.forName("H5");
```

### 2. 获取枚举描述

```java
BizTypeCode bizType = BizTypeCode.CASH;
String caption = bizType.getCaption(); // "现金贷"
```

### 3. 枚举判断

大部分枚举都提供了静态和实例判断方法:

```java
// 静态方法
if (BizTypeCode.isCash("CASH")) {
    // 是现金贷
}

// 实例方法
BizTypeCode bizType = BizTypeCode.CASH;
if (bizType.isCash()) {
    // 是现金贷
}
```

### 4. 注意事项

1. **废弃枚举**: 部分枚举类标记了 `@Deprecated`,使用时需注意
2. **空值检查**: 使用 `valueOf()` 时需要处理可能的异常
3. **大小写敏感**: 枚举值是大小写敏感的
4. **向后兼容**: 修改枚举值时需要考虑向后兼容性

---

## 扩展枚举

如需添加新的枚举值,请遵循以下规范:

1. 在对应的枚举类中添加新值
2. 更新 `caption` 描述
3. 如需要,添加对应的判断方法
4. 更新本文档
5. 通知相关团队成员
