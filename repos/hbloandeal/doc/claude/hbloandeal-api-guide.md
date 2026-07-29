# hbloandeal 业务接口指南

> 本文档梳理 hbloandeal（还呗借还款系统）的核心业务接口，供 AI 辅助业务分析使用。
> 更新日期：2026-03-16

---

## 目录

- [一、借款模块](#一借款模块)
  - [1.1 标准四步借款流程（重资产/轻资产通用）](#11-标准四步借款流程重资产轻资产通用)
  - [1.2 重资产 vs 轻资产的区别](#12-重资产-vs-轻资产的区别)
  - [1.3 ~~预借款流程（PreLoan）~~ 【业务已停】](#13-预借款流程preloan业务已停)
  - [1.4 ~~H5 借款流程~~ 【业务已停】](#14-h5-借款流程业务已停)
  - [1.5 借款 V4](#15-借款-v4)
  - [1.6 借款其他接口](#16-借款其他接口)
- [二、极速借款（Convenient）](#二极速借款convenient)
- [三、还款模块](#三还款模块)
  - [3.1 还款主页面（当前标准）](#31-还款主页面当前标准)
  - [3.2 还款操作流程（核心）](#32-还款操作流程核心)
  - [3.3 还款详情与记录](#33-还款详情与记录)
  - [3.4 协商还款](#34-协商还款)
  - [3.5 减免还款](#35-减免还款)
  - [3.6 结清证明](#36-结清证明)
  - [3.7 还款辅助接口](#37-还款辅助接口)
  - [3.8 H5 还款接口](#38-h5-还款接口)
  - [3.9 遗留还款接口（Deprecated）](#39-遗留还款接口deprecated)
- [四、银行卡模块](#四银行卡模块)
- [五、首页与通用模块](#��首页与通用模块)
- [附录：BizFlow 架构说明](#附录bizflow-架构说明)

---

## 一、借款模块

### 1.1 标准四步借款流程（重资产/轻资产通用）

**Controller:** `LendBizFlowController` (`/lend/v2`)
**编排器:** `LendBizFlowProcess` → `LendRunBizFlowManage` → BizFlow 引擎

标准借款采用 **四步流程**，重资产和轻资产在同一套接口下通过 BizFlow 的 facts 条件分支实现差异化处理。

| 步骤 | 接口 | 方法 | 说明 |
|------|------|------|------|
| 第一步：借款准入 | `POST /lend/v2/tryLend` | `lendBizFlowProcess.tryLend()` | 检查用户借款资格，确定路由到重资产/轻资产，返回可用资金方信息 |
| 第二步：借款试算 | `POST /lend/v2/trialScheme` | `lendBizFlowProcess.trialScheme()` | 计算利率、分期方案、金额范围。此步骤内部根据账户类型分流到重/轻资产不同的 Process 链 |
| 第三步：借款提交 | `POST /lend/v2/preLend` | `lendBizFlowProcess.preLend()` | 提交借款申请，进入预借款状态 |
| 安全验证 | `POST /lend/v2/securityLend` | `lendBizFlowProcess.securityLend()` | 反欺诈校验（人脸识别、设备指纹等） |
| 第四步：借款确认 | `POST /lend/v2/sureLend` | `lendBizFlowProcess.sureLend()` | 最终确认放款 |

**补充接口：**

| 接口 | 方法 | 说明 |
|------|------|------|
| `POST /lend/v2/sureEquity` | `sureEquityManage.sureEquity()` | 权益确认（会员权益购买确认） |
| ~~`POST /lend/v2/confirmLend`~~ | ~~`sureLendManage.confirmLend()`~~ | ~~旧版借款确认~~ **Deprecated** |
| `POST /lend/v2/vip/trialScheme` | `vipLendManage.vipTrialScheme()` | 会员借款试算（VIP 专属费率） |
| `POST /lend/v2/pbcAgreement` | `faceIdentifyService.asyncBuildAgreement()` | 异步获取协议信息（征信协议等） |
| `POST /lend/v2/getStaticAgreementList` | `agreementAppendService.getStaticAgreementList()` | 获取静态协议列表 |
| `GET /lend/v2/equity/buy/page` | `sureEquityManage.equityBuyPage()` | 权益购买召回页 |
| `POST /lend/v2/lendOrder` | `lendOrderService.lendOrderQuery()` | 借款订单查询 |
| `POST /lend/v2/continueLend` | `continueLendManage.continueLend()` | 连续借款（上一笔完成后快速发起下一笔） |
| `POST /lend/v2/countdown/trial` | `countdownTrialLendService.countdownTrial()` | 倒计时提示是否弹窗借款 |

---

### 1.2 重资产 vs 轻资产的区别

> 重资产和轻资产共用同一套 API 接口，差异仅在服务端内部流程中体现。

| 维度 | 重资产（Heavy Asset） | 轻资产（Light Asset） |
|------|----------------------|---------------------|
| **风险承担** | 平台自身承担资产风险 | 外部资金方承担风险 |
| **分支机制** | `AccountType.ACCOUNT_TYPE_HEAVY` / facts: `isHeavy=true` | `AccountType.ACCOUNT_TYPE_LIGHT` / facts: `isHeavy=false` |
| **路由处理** | 试算时主动调用 `lendRouteManage.dealRoute()` | 复用第一步缓存的路由结果 |
| **试算流程** | `P3BaseRpcPrepareProcess` → 路由 + 决策 + 优惠券 + 分期调整 | `P3LightBaseRpcPrepareProcess` → 缓存路由 + 轻资产数据初始化 |
| **优惠券** | 并行获取 + 应用（可配置） | 通过 `LightLendSchemeCouponMarketProcess` 处理 |
| **错误处理** | 标准异常传播 | 专用 `LightTrialErrorProcess`，支持 4 种恢复策略：TOAST_ONLY / SHOW_LAST_TRIAL / JUMP_NEXT_FUND / ERROR_DIALOG |
| **转换** | 可中途转为轻资产（`heavyToLight` fact） | 不可逆 |
| **Layout 组件** | ~30 个组件（`layout/component/`） | ~12 个组件（`layout/component/light/`） |
| **灰度控制** | 默认开启 | 需要 `lendV3Gray=1` 且 `lightLendGray=1` |

**关键代码路径：**
- 分支判断（标准流程）: `lend/bizflow/layout/process/P1AccountTypeProcess.java`
- 重资产试算: `lend/bizflow/layout/process/P3BaseRpcPrepareProcess.java`
- 轻资产试算: `lend/bizflow/layout/process/P3LightBaseRpcPrepareProcess.java`
- 轻资产错误处理: `lend/bizflow/layout/process/LightTrialErrorProcess.java`

---

### 1.3 ~~预借款流程（PreLoan）~~ 【业务已停】

> **注意：该业务已停止运营，以下内容仅作历史参考。**

**Controller:** `LendPlanController` (`/pre/lend`)
**编排器:** `LendPlanBizFlowManage` → `AbstractPreLoanProcessBizFlowService`

预借款是最新的模块化借款架构，将借款流程拆分为更细粒度的 Process + Component 组合。

| 接口 | 方法 | 说明 |
|------|------|------|
| ~~`POST /pre/lend/try`~~ | `lendPlanStepManage.preTryLend()` | 预借款第一步：准入 |
| ~~`POST /pre/lend/scheme`~~ | `lendPlanStepManage.preScheme()` | 预借款第二步：试算 |
| ~~`POST /pre/lend/submit`~~ | `lendPlanStepManage.preSubmit()` | 预借款第三步：提交 |
| ~~`POST /pre/lend/sure`~~ | `lendPlanStepManage.preSure()` | 预借款第四步：确认 |
| ~~`GET /pre/lend/raise/limit`~~ | `prelendNormalService.raiseLimitList()` | 预借款洞察 - 提额（补件）列表 |

---

### 1.4 ~~H5 借款流程~~ 【业务已停】

> **注意：该业务已停止运营，以下内容仅作历史参考。**

**Controller:** `H5LendController` (`/h5/lend`)

面向 H5 页面的借款接口，四步流程，通过 `H5LendBaseService` 统一入口。

| 接口 | 方法 | 说明 |
|------|------|------|
| ~~`POST /h5/lend/tryLend`~~ | `h5LendBaseService.h5TryLend()` | H5 借款准入 |
| ~~`POST /h5/lend/lendTrial`~~ | `h5LendBaseService.h5LendTrial()` | H5 借款试算 |
| ~~`POST /h5/lend/preLend`~~ | `h5LendBaseService.h5PreLend()` | H5 借款预提交 |
| ~~`POST /h5/lend/sureLend`~~ | `h5LendBaseService.h5SureLend()` | H5 借款确认提交 |
| ~~`POST /h5/lend/securityLend`~~ | `h5LendBaseService.lendSafeCheck()` | H5 安全校验 |
| ~~`POST /h5/lend/vCode/send`~~ | `h5LendBaseService.lendSendVCode()` | H5 动码发送 |
| ~~`POST /h5/lend/vCode/verify`~~ | `h5LendBaseService.lendVerifyVCode()` | H5 动码校验 |

---

### 1.5 借款 V4

**Controller:** `LendV4Controller` (`/lend/v4`)

| 接口 | 方法 | 说明 |
|------|------|------|
| `POST /lend/v4/t0` | `lendT0ProcessService.lendT0Process()` | ~~借款前置 T0 步~~ **已迁移到客户端处理** |
| `POST /lend/v4/trialScheme/earlySettleRule` | `earlySettleRuleService.earlySettleRule()` | 试算提前结清规则 |

---

### 1.6 借款其他接口

**AgreementController** (`/agreement`)：

| 接口 | 方法 | 说明 |
|------|------|------|
| `GET /agreement/query/emailAddress` | `faceIdentifyService.queryAgreementEmailAddress()` | 获取默认邮箱（协议自动对账） |
| `POST /agreement/submit/sendEmail` | `faceIdentifyService.sendAgreementEmail()` | 发送协议邮件 |

**HbQuickBindCardController** (`/quick/bind`)：

| 接口 | 方法 | 说明 |
|------|------|------|
| `GET /quick/bind/support/bank/list` | `quickBindCardService.querySupportBankList()` | 一键绑卡 - 支持的银行卡列表 |
| `POST /quick/bind/apply/bind/card` | `hbQuickBindCardService.applyBindCard()` | 一键绑卡 - 申请绑卡 |
| `GET /quick/bind/user/info/init` | `hbQuickBindCardService.queryUserInfo()` | 添加银行卡页面信息初始化 |
| `POST /quick/bind/process/page/result/notify` | `hbQuickBindCardService.processResultNotify()` | 绑卡回调通知 |

**LightGuideController** (`/light`)：

| 接口 | 方法 | 说明 |
|------|------|------|
| `POST /light/loanRiskResult` | `lightAssetGuideService.getLoanRiskResultsResp()` | 获取风控审核引导结果页 |
| `POST /light/guideLightAsset` | `lightAssetGuideService.getLightAssetGuideResp()` | H5 轻资产引流页 |

---

## 二、极速借款（Convenient）

**Controller:** `LendBizFlowController` (`/lend/v2`)
**入口:** `ConvenientLendManage` → 版本路由（V1/V2/V3）

极速借款是一步式借款体验，将标准四步流程合并为一次调用，内部自动完成试算 + 方案选择。

| 接口 | 方法 | 说明 |
|------|------|------|
| `POST /lend/v2/convenient` | `convenientLendManage.convenientLend()` | 快捷借款 - 获取试算后结果 |

### 极速借款内部流程

**版本路由：** V3 → `ConvenientV3Manage.convenientV3Start()` | V2 → BizFlow 校验后回退 V1 | V1 → 原始逻辑

**V1 执行链：** `check()` → `dealTryLend()` → `checkTryLendResp()` → `dealLendScheme()`

**重资产/轻资产分支判断：**
- 入口 Process: `H010DecisionProcess`
- 判断逻辑: `cacheService.isLightAssetBankLend(loanLifeToken)`
- 轻资产额外条件: `lendV3Gray=1` 且 `lightLendGray=1`
- 分支 fact: `heavyLightProcess = "heavy"/"light"`

**重资产 Process 链（~18 步）：**
```
H010DecisionProcess → H020NeedLendSchemeRouteProcess → H030CacheRouteResultProcess
→ H040RouteInfoProcess → H050CouponInfoListProcess → ... → H940TransferDataProcess
```

**轻资产 Process 链（~6 步）：**
```
L010LightParamProcess → L090BankStageWashAgainProcess → L100LightLendSchemeCouponMarketProcess
→ L110LightTrialRaiseOrRateProcess → L120RepayPlanLightInfoProcess → L920LightSignRateInfoProcess
```

**关键代码路径：**
- 分支判断: `lend/bizflow/convenient/mian/process/impl/heavy/H010DecisionProcess.java`
- 重资产链: `lend/bizflow/convenient/mian/process/impl/heavy/`
- 轻资产链: `lend/bizflow/convenient/mian/process/impl/light/`

---

## 三、还款模块

### 3.1 还款主页面（当前标准）

**Controller:** `RepayPageController` (`/repay/pending`)

> 这是当前还款页面的标准接口，V3 版本。

| 接口 | 方法 | 说明 |
|------|------|------|
| `GET /repay/pending/v3/my` | `repayPageV3RouterService.getMyPagePendingRepayV3()` | **我的待还页面**（V3 当前标准入口） |
| `GET /repay/pending/total` | `repayPageV3RouterService.getTotalBill()` | 全部账单 |
| `GET /repay/pending/month` | `repayPageV3RouterService.getMonthBill()` | 月账单 |

---

### 3.2 还款操作流程（核心）

**Controller:** `RepayPendingController` (`/repay/pending`)

这是还款操作的核心接口，承载还款校验、还款提交等流程。

| 接口 | 方法 | 说明 |
|------|------|------|
| ~~`GET /repay/pending/v2/my`~~ | ~~`myPendingPageService.getMyPendingPageV2Resp()`~~ | ~~我的待还页面（V2）~~ **已废弃，请使用 V3** |
| `GET /repay/pending/url` | `myPendingPageService.getPendingUrl()` | 获取待还页面链接 |
| `POST /repay/pending/repayCheckSubmit` | `myPendingRepayService.repayCheckSubmit()` | **还款校验**（待还页面） |
| `POST /repay/pending/fastRepayCheck` | `myPendingRepayService.fastRepayCheckSubmit()` | **极速还款 - 还款确认页校验** |
| `POST /repay/pending/retrial` | `myPendingRepayService.pendingRepayTrial()` | 输入金额后试算还款结果 |
| `POST /repay/pending/repaySubmit` | `myPendingRepayService.repaySubmit()` | **还款提交**（核心） |
| `GET /repay/pending/repayCheckUrl` | `myPendingRepayService.getRepayCheckUrl()` | 还款提交跳转链接 |
| `GET /repay/pending/repayResult/{repayLogId}` | `myPendingRepayService.queryRepayResult()` | 还款结果查询 |
| `GET /repay/pending/repayApplyStatus` | `myPendingRepayService.queryRepayResultRepayApplyResult()` | 查询还款申请状态 |
| `GET /repay/pending/repayConfirm/query/{repayToken}` | `myPendingRepayService.repayConfirmQuery()` | 还款确认页缓存查询 |
| `POST /repay/pending/payNotify` | `myPendingRepayService.sendPayNotifyMessage()` | 支付宝/微信还款取消关单通知 |
| `POST /repay/pending/signNotify` | `myPendingRepayService.sendSignNotifyMessage()` | 签约回调埋点 |
| `GET /repay/pending/{repayType}/repayStatus` | `myPendingRepayService.repayThirdPayStatus()` | 第三方支付返回后查询支付状态 |
| `POST /repay/pending/repayPostVcodeVerify` | `myPendingRepayService.repayPostVcodeVerify()` | 动码后置验码 |
| `POST /repay/pending/repayCancel` | `myPendingRepayService.repayCancel()` | 支付关单 |

---

### 3.3 还款详情与记录

**Controller:** `RepayDetailController` (`/repay/detail`) + `RepayPageController`

**V1 详情接口：**

| 接口 | 方法 | 说明 |
|------|------|------|
| `GET /repay/detail/url` | `supportService.getRepayDetailUrl()` | 还款详情 URL |
| `GET /repay/detail/lend` | `detailService.lendDetailList()` | 借款记录列表 |
| `GET /repay/detail/repay` | `detailService.repayDetailList()` | 还款记录列表 |
| `GET /repay/detail/trade` | `detailService.tradeDetailList()` | 消费记录列表 |
| `GET /repay/detail/repay/{repayApplyId}` | `detailService.repayDetailById()` | 还款详情（按申请 ID） |
| `GET /repay/detail/repay/order/{orderNo}` | `repayDetailService.lendDetailByOrderNo()` | 借还详情（按订单号） |
| `POST /repay/detail/repay/rule` | `repayDetailService.buildRepayRule()` | 还款规则说明 |

**V2 版记录接口（当前标准）** (`RepayPageController`)：

| 接口 | 方法 | 说明 |
|------|------|------|
| `GET /repay/detail/lend/v2` | `repayPageV3RouterService.getLendDetailsInfoList()` | 借款记录（V2） |
| `GET /repay/detail/repay/v2` | `repayPageV3RouterService.getRepayLogListList()` | 还款记录（V2） |
| `GET /repay/order/detail/{orderNo}/v2` | `repayPageV3RouterService.getLendLendDetailsV2()` | 借款详情（V2） |
| `GET /lend/detail/repayLog` | `repayPageV3RouterService.getLendDetailsPageRepayLog()` | 借款详情页 - 还款记录（分页） |
| `GET /lend/order/detail/{orderNo}` | `repayPageV3RouterService.getLendOrderDetails()` | 借款订单明细 |
| `GET /repay/detail/{repayApplyId}/v2` | `repayPageV3RouterService.getRepayDetailsV2()` | 还款明细（V2） |

---

### 3.4 协商还款

**Controller:** `RepayNegotiateController` (`/repay/negotiate`)

协商还款（展期）允许逾期用户与平台协商制定新的还款计划。

| 接口 | 方法 | 说明 |
|------|------|------|
| `GET /repay/negotiate/info` | `negotiateService.getNegotiateInfo()` | 获取展期信息 |
| `POST /repay/negotiate/signContract` | `negotiateService.signContract()` | 签署协商还款协议 |
| `GET /repay/negotiate/getContractInfo` | `negotiateService.getContractInfo()` | 获取协商还款协议列表 |
| `POST /repay/negotiate/getContractContent` | `negotiateService.getContractContent()` | 获取协商还款协议内容 |
| `GET /repay/negotiate/plan` | `negotiateService.getNegotiateRepayPlan()` | 获取展期还款计划 |

---

### 3.5 减免还款

**Controller:** `RepayReduceController` (`/repay/reduction`)

| 接口 | 方法 | 说明 |
|------|------|------|
| `GET /repay/reduction/info` | `reduceService.getReductionInfo()` | 获取减免信息 |
| `POST /repay/reduction/contract/info` | `reduceService.getContractContent()` | 获取减免协议内容 |
| `POST /repay/reduction/noteContractLog` | `reduceService.noteContractLog()` | 记录签署减免协议数据 |

---

### 3.6 结清证明

**Controller:** `SettleCertificateController` (`/repay`) + `SettleCertV2Controller` (`/settle`)

| 接口 | 方法 | 说明 |
|------|------|------|
| `GET /repay/settleCertificate/query` | `settleCertificateService.settleCertificateQuery()` | 结清证明查询（V1） |
| `POST /repay/settleCertificate` | `settleCertificateService.settleCertificate()` | 申请结清证明（V1） |
| `GET /settle/cert/page/query` | `settleCertService.settleCertPageQuery()` | 结清证明页信息查询（V2） |
| `GET /settle/cert/orders` | `settleCertService.settleOrdersQuery()` | 可开具结清证明的订单列表（V2） |
| `POST /settle/cert/issue/submit` | `settleCertService.certIssueSubmit()` | 结清证明开具提交（V2） |
| `GET /settle/cert/issue/log` | `settleCertService.certIssueLog()` | 结清证明开具记录（V2） |

---

### 3.7 还款辅助接口

**RepaymentController** (`/repay`)：

| 接口 | 方法 | 说明 |
|------|------|------|
| `POST /repay/repayTrial` | `billRepayTrialService.repayTrial()` | 还款优惠信息试算 |
| `GET /repay/repayment/WeChatPayResult/{bizSerial}` | `weChatRepayService.queryWeChatPayResult()` | 微信还款结果查询 |

**RepaySupportController** (`/repay/support`)：

| 接口 | 方法 | 说明 |
|------|------|------|
| `GET /repay/support/storage` | `supportService.getParams()` | 获取缓存参数 |
| `POST /repay/support/storage` | `supportService.saveParams()` | 保存缓存参数 |
| `GET /repay/support/signParams` | `supportService.signParams()` | 获取签约参数 |
| `GET /repay/support/cms/pendingRepayInfo` | `cmsService.getPendingRepayInfo()` | 获取近期待还信息（CMS 展示） |
| `GET /repay/support/check` | `supportService.getRepayCheck()` | 还款校验跳转链接 |

**CommonPageController**：

| 接口 | 方法 | 说明 |
|------|------|------|
| `GET /used/coupon/info` | `commonPageService.getUsedCouponInfo()` | 查询已使用优惠券列表 |
| `POST /repay/order/overdue/info` | `commonPageService.getOverDueOrderMergeRepayInfo()` | 获取逾期待还订单详情 |
| `POST /repay/setting/log` | `commonPageService.repayRemindSettingLog()` | 还款提醒设置记录 |
| `GET /repay/setting/info` | `commonPageService.querySettingEvent()` | 还款提醒设置信息查询 |

**LendEvidenceController**：

| 接口 | 方法 | 说明 |
|------|------|------|
| `GET /lend/evidence/entrance/{orderNo}` | `repayDetailService.lendEvidenceEntrance()` | 借款凭证入口判断 |
| `POST /lend/evidence/upload` | `repayDetailService.uploadLendEvidence()` | 借款凭证上传 |
| `POST /lend/evidence/confirm` | `repayDetailService.lendEvidenceConfirm()` | 借款凭证上传确认 |

**OfflineReserveController** (`/repay/support`)：

| 接口 | 方法 | 说明 |
|------|------|------|
| `POST /repay/support/offline/reserve` | `offlineService.saveOfflineReserve()` | 保存线下还款预约信息 |
| `GET /repay/support/offline/reserve/description` | `offlineService.getReserveDescription()` | 获取线下还款说明 |

---

### 3.8 H5 还款接口

**Controller:** `H5RepayController` (`/repay/pending`)

| 接口 | 方法 | 说明 |
|------|------|------|
| `POST /repay/pending/h5/repaySubmit` | `h5MyPendingPageService.h5RepaySubmit()` | H5 还款提交 |
| `GET /repay/pending/h5/lend` | `h5DetailService.lendDetailList()` | H5 借款记录 |
| `GET /repay/pending/h5/repay` | `h5DetailService.repayDetailList()` | H5 还款记录 |
| `GET /repay/pending/h5/repay/{repayApplyId}` | `h5DetailService.repayDetailById()` | H5 还款详情 |
| `GET /repay/pending/h5/repay/order/{orderNo}` | `h5DetailService.h5LendDetailByOrderNo()` | H5 借还详情 |
| `GET /repay/pending/h5/repay/plan/{orderNo}` | `h5DetailService.repayPlan()` | H5 还款计划 |

---

### 3.9 遗留还款接口（Deprecated）

以下接口已废弃，仅为向后兼容保留：

**RepaymentController** (`/repay`)：`GET /repay/pendingRepayment`、`POST /repay/confirm`、`POST /repay/getPayParam`、`POST /repay/check`、`POST /repay/packCheck` 等

**LoandealRepayController** (`/repay`)：`GET /repay/myPendingRepay`、`GET /repay/repayDetail/{orderNo}`、`POST /repay/checkRepay`、`POST /repay/submitRepay`

**RepaymentRewriteController** (`/rewrite/repay`)：旧版网关改写层，包含 8 个接口

**RepayLegacyController** (`/legacy/api`)：`GET /legacy/api/transLog`、`GET /legacy/api/refundDetail`

---

## 四、银行卡模块

### 储蓄卡管理

**DebitCardController** (`/card/debit`)：

| 接口 | 说明 |
|------|------|
| `GET /card/debit/support/bindInfo` | 绑定储蓄卡页信息 |
| `GET /card/debit/support/bank` | 支持银行列表 |
| `GET /card/debit/support/solution` | 绑卡问题解决方案 |
| `POST /card/debit/bindvcode` | 储蓄卡绑定获取动码 |
| `POST /card/debit/vcode/verify` | 储蓄卡绑卡验证 |
| `GET /card/debit/result/query` | 异步绑卡结果查询 |
| `GET /card/debit/h5/light/gray` | 轻资产 H5 储蓄卡灰度查询 |

**H5DebitCardController** (`/card/debit`)：

| 接口 | 说明 |
|------|------|
| `GET /card/debit/h5/support/bindInfo` | H5 绑定储蓄卡页信息 |

### 信用卡管理

**CreditCardController** (`/card/credit`)：

| 接口 | 说明 |
|------|------|
| `GET /card/credit/support/bindInfo` | 绑定信用卡页信息 |
| `POST /card/credit/bind` | 信用卡绑卡提交 |

### 通用卡管理

**CardController** (`/card`) — 21 个接口：

| 接口 | 说明 |
|------|------|
| `GET /card/debitCardList` | 储蓄卡列表 |
| `POST /card/sendVcode` | 动码发送（V1） |
| `POST /card/v2/sendVcode` | 动码发送（V2） |
| `POST /card/verifyVcode` | 验证动码 |
| ~~`POST /card/debitCardBind`~~ | ~~储蓄卡绑卡~~ **Deprecated** |
| `POST /card/creditCardBind` | 信用卡绑卡 |
| `GET /card/userCardList` | 用户卡列表 |
| `GET /card/details/{cardId}` | 卡详情 |
| `GET /card/h5/userCardList` | H5 用户卡列表 |
| `GET /card/getUserCardList` | 用户卡列表（内部调用） |
| `POST /card/unbind` | 卡解绑 |
| `POST /card/setDefaultCard` | 设置默认卡 |
| `POST /card/setCardInfo` | 设置卡信息 |
| `GET /card/getSupportDebitCardBank` | 支持的借记卡银行 |
| `POST /card/vcode/send` | 协议支付动码发送 |
| `POST /card/vcode/verify` | 协议支付动码验证 |
| `POST /card/resign/location/info` | 重新签约居住地信息 |
| `GET /card/outside/bindPage` | 第三方绑卡页跳转 |
| `GET /card/default/page` | 默认还款卡设置页 |
| `POST /card/default/set` | 设置默认还款卡 |
| `POST /card/popupBox/forbidden` | 弹窗禁用设置 |

**CardSupportController** (`/card`)：

| 接口 | 说明 |
|------|------|
| `GET /card/{cardNo}/bankInfo` | 根据卡号获取银行信息 |
| `GET /card/support/grayUrl` | 卡流程灰度接口 |
| `POST /card/getMobileInfoByCardId` | 获取手机号信息 |

---

## 五、首页与通用模块

**MainPageController**（根路径）：

| 接口 | 说明 |
|------|------|
| `GET /mainPageInfo` | H5 首页主要信息 |
| `GET /getMainPageChannelInfo` | H5 首页渠道信息 |
| `GET /appMainPage` | APP 首页主要信息 |
| `GET /getHugeLoanUrl` | 大额贷跳转链接 |

**SupplementLoanController** (`/supplement`)：

| 接口 | 说明 |
|------|------|
| `POST /supplement/saveCompleteInfo` | 保存补件完成信息 |

---

## 附录：BizFlow 架构说明

### 执行模型

```
Controller → xxxManage/Process → LendRunBizFlowManage.runBizFlow()
  → LendProcessContext 封装 → PlanBizSystemTriggerService.dealSystemPlanV2()
    → 通过 bizKey 解析流程定义 → 编排 Process 节点链
      → 每个 Process: dealProcess(ProcessContext) → ProcessResult
```

### 条件分支（Facts 机制）

BizFlow 通过 `context.getFacts()` 的 key-value 实现运行时分支：

| Fact Key | 值 | 含义 |
|----------|-----|------|
| `isHeavy` | `true/false` | 控制重/轻资产路径（layout/step 流程） |
| `heavyLightProcess` | `"heavy"/"light"` | 控制重/轻资产路径（convenient 流程） |
| `heavyToLight` | `true` | 触发重转轻中途切换 |
| `lightTrialErrorFlag` | `true` | 路由到轻资产试算错误处理 |

### 三套借款流程系统

| 系统 | 路径 | 说明 |
|------|------|------|
| **标准四步流程** | `bizflow/step/` + `bizflow/layout/` | 主流借款流程，重/轻资产通用 |
| **极速借款** | `bizflow/convenient/` | 一步式快捷借款，合并试算+方案 |
| ~~**预借款**~~ | `bizflow/preloan/` | ~~最新架构，最细粒度的 Process+Component 组合~~ **业务已停** |

### 关键文件索引

| 用途 | 路径 |
|------|------|
| BizFlow 说明文档 | `hbloandeal-lend/src/main/java/.../lend/bizflow/readme.md` |
| 标准流程编排器 | `lend/bizflow/step/LendBizFlowProcess.java` |
| BizFlow 运行器 | `lend/bizflow/LendRunBizFlowManage.java` |
| 极速借款入口 | `lend/service/convenient/ConvenientLendManage.java` |
| 重/轻分支（layout） | `lend/bizflow/layout/process/P1AccountTypeProcess.java` |
| 重/轻分支（convenient） | `lend/bizflow/convenient/mian/process/impl/heavy/H010DecisionProcess.java` |
| 重资产试算 | `lend/bizflow/layout/process/P3BaseRpcPrepareProcess.java` |
| 轻资产试算 | `lend/bizflow/layout/process/P3LightBaseRpcPrepareProcess.java` |
| 轻资产错误处理 | `lend/bizflow/layout/process/LightTrialErrorProcess.java` |
