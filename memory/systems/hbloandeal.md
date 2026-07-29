# hbloandeal - 还呗交易服务

## 基本信息

- **仓库地址：** `git@gitlab.caijj.net:huanbei-loan/hbloandeal.git`
- **所属组：** huanbei-loan（非 yanfayibu）
- **仓库路径：** `repos/hbloandeal/`
- **文件数：** 2465
- **最近更新：** 2026-06-10
- **最新提交：** `a0baf71 Merge branch 'bettercds_temp_hbloandeal@release@12130' into 'master'`

## 定位

还呗（huanbei）的 loan deal 交易服务，负责借贷/交易处理。与自研还款引擎（repayengine）是两套独立系统。

> 注意：不属于 `yanfayibu/server-trade` 组，来自 `huanbei-loan` 组。

---

## 一、模块总览

```
hbloandeal-base/     ← 主业务模块（Controller/Service/Aspect/Consumer/Job/BO/Config）
hbloandeal-card/     ← 银行卡子模块（绑卡/解绑/信用卡/借记卡）
hbloandeal-lend/     ← 借款业务流程（BizFlow/页面布局/组件）+ 新Controller/Consumer
hbloandeal-lend-v1/  ← 借款V1版本
hbloandeal-repay/    ← 还款业务独立模块（Controller/Service/Consumer/Job/Aspect/Config）★新增
hbloandeal-util/     ← 工具组件
hbloandeal-common/   ← 公共DTO（Req/Resp/Enum/Constant/VO/BO）
hbloandeal-domain/   ← 领域模型（实体+Mapper）
hbloandeal-feignclient/ ← Feign客户端
```

## 模块划分

| 模块 | 说明 |
|------|------|
| `hbloandeal-base` | 主业务模块（Controller/Service/Aspect/Consumer/Job/BO/Config） |
| `hbloandeal-card` | 银行卡子模块 |
| `hbloandeal-lend` | 借款业务流程 |
| `hbloandeal-lend-v1` | 借款V1版本 |
| `hbloandeal-repay` | 还款业务独立模块（★ 新增，release 12116） |
| `hbloandeal-util` | 工具组件 |
| `hbloandeal-common` | 公共DTO |
| `hbloandeal-domain` | 领域模型 |
| `hbloandeal-feignclient` | Feign客户端 |

---

## 二、入口层

### 2.1 Controller（hbloandeal-base）
| 文件 | 说明 |
|------|------|
| `controller/LendController` | 借款入口 |
| `controller/LendV2Controller` | 借款V2 |
| `controller/HbLoanDealController` | 交易处理 |
| `controller/SignPaymentController` | 签约支付 |
| `controller/VcodeController` | 验证码 |
| `controller/FaceIdentifyController` | 人脸识别 |
| `controller/MainPageController` | 首页 |
| `controller/MagicItemController` | Magic查询 |
| `controller/OpenApiController` | 开放API |
| `controller/HugeLoanController` | 大额借款 |
| `controller/LightGuideController` | 轻资引导 |
| `controller/SupplementLoanController` | 补充资料借款 |
| `controller/TransLogController` | 交易日志 |
| `controller/DataDumpController` | 数据导出 |
| `controller/CmsSupportController` | CMS支持 |
| `controller/ContactController` | 联系人 |
| `controller/EnjoyPayController` | 享花支付 |
| `controller/EnjoyPayAppController` | 享花APP |
| `controller/EnjoyPayOverPaymentController` | 享花超额支付 |
| `controller/LegacyApiController` | 旧版API |
| `controller/enjoypay/EnjoyPayBillController` | 享花账单 |
| `controller/enjoypay/EnjoyPayBillRepayController` | 享花账单还款 |
| `controller/TestController` | 测试（新增） |

### 2.2 Controller（hbloandeal-lend）— 新增条目
| 文件 | 说明 |
|------|------|
| `lend/controller/LendBizFlowController` | 借款流程 |
| `lend/controller/LendPlanController` | 借款方案 |
| `lend/controller/LendV4Controller` | 借款V4 |
| `lend/controller/H5LendController` | H5借款 |
| `lend/controller/HbQuickBindCardController` | 快捷绑卡 |
| `lend/controller/AgreementController` | 协议 |

### 2.3 Controller（hbloandeal-repay）— 新增模块
| 文件 | 说明 |
|------|------|
| `repay/controller/RepaymentController` | 还款主入口 |
| `repay/controller/RepaymentRewriteController` | 还款重写 |
| `repay/controller/RepayPendingController` | 待还款 |
| `repay/controller/RepayDetailController` | 还款详情 |
| `repay/controller/RepaySupportController` | 还款支持 |
| `repay/controller/RepayReduceController` | 减免还款 |
| `repay/controller/RepayNegotiateController` | 协商还款 |
| `repay/controller/RepayLegacyController` | 旧版还款 |
| `repay/controller/LoandealRepayController` | 交易还款 |
| `repay/controller/H5RepayController` | H5还款 |
| `repay/controller/EnjoyPayRepayController` | 享花还款 |
| `repay/controller/LendEvidenceController` | 借款凭证 |
| `repay/controller/OfflineReserveController` | 线下预约 |
| `repay/controller/SettleCertificateController` | 结清证明 |
| `repay/controller/SettleCertV2Controller` | 结清证明V2 |
| `repay/controller/repaypage/CommonPageController` | 通用页面 |
| `repay/controller/repaypage/RepayPageController` | 还款页面 |
| `repay/controller/repaypage/EnjoyPayPageController` | 享花页面 |

### 2.4 Controller（hbloandeal-card）
| 文件 | 说明 |
|------|------|
| `card/controller/CardController` | 银行卡管理 |
| `card/controller/CardSupportController` | 银行卡支持 |
| `card/controller/CreditCardController` | 信用卡 |
| `card/controller/DebitCardController` | 借记卡 |
| `card/controller/H5DebitCardController` | H5借记卡 |

### 2.5 Consumer（消息消费）— hbloandeal-base
| 文件 | 说明 |
|------|------|
| `consumer/LendOrderConsumer` | 借款订单消费 |
| `consumer/LendResultMsgConsumer` | 借款结果消息 |
| `consumer/PreLoanProcessConsumer` | 贷前流程消费 |
| `consumer/TradeMsgConsumer` | 交易消息 |
| `consumer/TradeOrderConsumer` | 交易订单消费 |
| `consumer/SwitchRouteBankConsumer` | 切换路由银行 |
| `consumer/LoanSupplementConsumer` | 借款补充资料 |
| `consumer/DealUpdateLightBankCacheConsumer` | 更新轻资产银行缓存 |
| `consumer/AdjustAuditResultConsumer` | 审核结果调整 |
| `consumer/EnjoyPayOverPaymentResultConsumer` | 享花超额支付结果 |
| `consumer/EnjoyPayQrCodePwdConsumer` | 享花二维码密码 |
| `consumer/EnjoyPayQrCodeResultConsumer` | 享花二维码结果 |

### 2.6 Consumer（hbloandeal-lend）— 新增
| 文件 | 说明 |
|------|------|
| `lend/consumer/ContractReconResultConsumer` | 合同对账结果 |
| `lend/consumer/PreciseRecoveryConsumer` | 精准回收 |

### 2.7 Consumer（hbloandeal-repay）— 新增
| 文件 | 说明 |
|------|------|
| `repay/consumer/RepayEngineConsumer` | 还款引擎消息消费 |

### 2.8 Producer（消息生产）
| 文件 | 说明 |
|------|------|
| `producer/HbLoanDealProducer` | 交易生产 |
| `producer/HbLoanDealTrackingProducer` | 交易追踪 |
| `producer/CardProducer` | 银行卡消息 |
| `producer/PreLoanProducer` | 贷前消息 |
| `producer/RepaySmsProducer` | 还款短信 |
| `producer/VipProducer` | VIP消息 |
| `producer/InsureProducer` | 保险消息 |
| `producer/DataAnalysisProducer` | 数据分析 |
| `producer/LendPageProducer` | 借款页面 |
| `producer/LendStepMsgProducer` | 借款步骤消息 |
| `producer/KafkaLendCostProducer` | 借款耗时 |
| `producer/WithDrawPushMessageProducer` | 提现推送 |

### 2.9 Producer（hbloandeal-lend）— 新增
| 文件 | 说明 |
|------|------|
| `lend/producer/AgreementSendEmailProducer` | 协议邮件 |

### 2.10 Job（定时任务）
| 文件 | 说明 |
|------|------|
| `job/CheckAuditResultJob` | 审核结果检查 |
| `job/CleanLendConfirmRecordJob` | 清理借款确认记录 |
| `job/DeleteCacheOrderJob` | 删除缓存订单 |
| `job/LendTransLogRebuildByOrderNoJob` | 按订单号重建交易流水 |
| `job/LendTransLogStatusUpdateJob` | 交易流水状态更新 |
| `job/PipelineJob` | 流水线任务 |
| `job/RedisClearJob` | Redis清理 |
| `job/RepaymentSuccessRateJob` | 还款成功率 |
| `job/SettleCertIssueDealJob` | 结清证明开具 |
| `job/WeChatRefundJob` | 微信退款 |
| `job/WeChatRepayLogFixJob` | 微信还款日志修复 |

### 2.11 Job（hbloandeal-repay）— 新增
| 文件 | 说明 |
|------|------|
| `repay/job/DeleteOvertimeLendEvidenceJob` | 清理超时借款凭证 |
| `repay/job/UploadLendEvidenceRetryJob` | 借款凭证上传重试 |

---

## 三、核心业务层

### 3.1 借款流程（lend/bizflow）— ⚡ 最核心
```
lend/bizflow/
├── LendRunBizFlowManage               # 借款流程运行管理
├── convenient/                        # 便捷借款
│   ├── check/                         # 校验流程
│   └── mian/                          # 试算方案流程
│       ├── LendSchemeBizFlowService
│       └── process/impl/
│           ├── common/    → C060-C910 通用组件处理
│           ├── heavy/     → H010-H940 重资产处理
│           └── light/     → L010-L920 轻资产处理
├── layout/                            # 页面布局组件
│   ├── base/                          # 基础组件
│   ├── component/                     # 重资产组件（~20个）
│   ├── component/light/               # 轻资产组件（~13个）
│   ├── process/                       # 处理流程
│   └── resultpage/                    # 结果页
├── preloan/                           # 贷前流程
│   ├── LendPlanBizFlowManage          # 借款方案管理
│   ├── scheme/                        # 方案组件
│   ├── submit/                        # 提交流程
│   └── sure/                          # 确认流程
└── layout/resultpage/                 # 结果页
```

### 3.2 借款服务（service/）
```
service/
├── lend/                              # 借款服务
│   ├── TryLendService                 # 试借款
│   ├── ConfirmLendService             # 确认借款
│   ├── LendInfoService                # 借款信息
│   ├── limit/                         # 额度计算
│   ├── trialscheme/                   # 试算方案
│   │   ├── CouponService              # 优惠券
│   │   ├── RepaymentService           # 还款
│   │   └── UserCardService            # 用户银行卡
│   ├── H5LendApplyService             # H5借款申请
│   └── CleanDataService               # 数据清理
├── lendv2/                            # 借款V2
│   ├── confirmlend/                   # 确认借款V2
│   ├── prelend/                       # 贷前
│   ├── trialscheme/                   # 试算方案
│   └── trylend/                       # 试借
├── lendv3/                            # 借款V3
│   ├── heavy/                         # 重资产
│   ├── light/                         # 轻资产
│   ├── confirmLend/                   # 确认借款
│   ├── coupon/                        # 优惠券市场
│   ├── exit/                          # 退出拦截
│   ├── prelend/                       # 贷前
│   ├── trialScheme/                   # 试算方案
│   └── tryLend/                       # 试借
├── lendv4/                            # 借款V4
│   ├── preLend/                       # 贷前
│   ├── sureLend/                      # 确认借款
│   ├── tryLend/                       # 试借
│   ├── trialScheme/                   # 试算方案
│   ├── riskBlock/                     # 风控拦截
│   └── supplement/                    # 补充资料
├── lendv5/                            # 借款V5
├── repay/                             # 还款服务
│   ├── CommonRepayService             # 通用还款
│   ├── PendingRepayService            # 待还款
│   ├── PendingRepayV2Service          # 待还款V2
│   ├── RepayAnyService                # 任意还款
│   ├── WeChatRepayService             # 微信还款
│   ├── builder/                       # 待还款构建器
│   └── ...
├── card/                              # 银行卡服务
│   ├── CardService                    # 银行卡
│   ├── bind/                          # 绑卡流程
│   ├── unbind/                        # 解绑卡
│   └── signcard/                      # 签约卡
├── enjoypay/                          # 享花支付
│   ├── EnjoyPayHomePageService        # 首页
│   ├── EnjoyPayQrCodeService          # 二维码
│   ├── bill/                          # 账单
│   └── ...
├── mainpage/                          # 首页服务
│   ├── MainPageInfoService            # 首页信息
│   └── ...
├── raisecredit/                       # 提额服务
├── pipeline/                          # 流水线服务
├── equity/                            # 权益服务
├── magicquery/                        # Magic查询
├── openapi/                           # 开放API
├── preloan/                           # 贷前
├── resignentry/                       # 重新签约入口
├── thirdpay/                          # 第三方支付
├── translog/                          # 交易日志
└── memoization/                       # 缓存服务
```

### 3.2.1 还款服务（hbloandeal-repay/service/）— 新增模块
```
repay/service/
├── common/                            # 通用还款/AMC还款
│   ├── AmcRepayService                # AMC还款
│   ├── RepayCommonService             # 通用还款
│   ├── ThirdPayRepayCommonService     # 三方支付还款
│   ├── CommonPageService              # 通用页面
│   └── PostpositionAssetService       # 后置资产
├── detail/                            # 还款详情
│   ├── DetailService                  # 详情
│   ├── H5DetailService                # H5详情
│   ├── RepayDetailService             # 还款详情
│   └── LightBankAmountDetailService   # 轻资产银行金额详情
├── enjoypay/                          # 享花还款
│   └── EnjoypayRepayService           # 享花还款
├── flow/                              # 还款流程引擎（核心）
│   ├── HbloandealRepayFlowService     # 流程主服务
│   ├── component/                     # 流程组件（11个Check）
│   ├── process/check/                 # 校验流程
│   ├── process/common/                # 通用流程
│   ├── process/layout/                # 布局流程
│   ├── process/submit/                # 提交流程
│   └── support/                       # 支持
├── legacy/                            # 旧版交易日志
│   └── LegacyTransLogService
├── monitor/                           # 监控
│   ├── RepayMonitorService
│   ├── RepayLogMonitorService
│   ├── RepayListDetailMonitorService
│   └── RepayCheckAndSubmitMonitorService
├── negotiate/                         # 协商/减免
│   ├── NegotiateService               # 协商服务
│   └── ReduceService                  # 减免服务
└── pending/                           # 待还款（最核心）
    ├── MyPendingRepayService           # 待还款主服务
    ├── MyPendingPageService            # 待还款页面
    ├── PendingDataService              # 待还款数据
    ├── PendingDataPreparationService   # 数据准备
    ├── PendingUtilService              # 工具
    ├── SoldOrderRepayService           # 已售订单还款
    ├── module/check/                   # 校验
    ├── module/submit/                  # 提交
    ├── module/trial/                   # 试算
    └── page/                           # 页面区域
```

### 3.3 Aspect（切面）
```
aspect/
├── AopSliceAspect           # AOP切片
├── BizAopSliceAspect        # 业务AOP切片
├── BuryingPointAspect       # 埋点
├── CostTimeAopSliceAspect   # 耗时监控
├── InitBaseParamsAspect     # 初始化基础参数
├── PreLoanSliceAspect       # 贷前切片
├── VerifySessionAspect      # Session验证
├── VerifyTokenAspect        # Token验证
├── UserBehaviorAspect       # 用户行为
└── handler/repay/sensor/    # 还款传感器
```

### 3.4 Delegator（外部服务调用）— 37个
| 文件 | 说明 |
|------|------|
| `delegator/RepayengineFeignClient` | 还款引擎 |
| `delegator/RepayFrontFeignClient` | 还款前端 |
| `delegator/PaymentFeignClient` | 支付服务 |
| `delegator/BankGatewayFeignClient` | 银行网关 |
| `delegator/CardEngineFeignClient` | 卡引擎 |
| `delegator/CardFeignClient` | 银行卡 |
| `delegator/CardDelegator` | 银行卡代理 |
| `delegator/CouponFeignClient` | 优惠券 |
| `delegator/CreditCoreDelegator` | 额度核心 |
| `delegator/CreditDataFeignClient` | 额度数据 |
| `delegator/DebitAccountDelegator` | 借记账户代理 |
| `delegator/DebitAccountFeignClient` | 借记账户 |
| `delegator/DecisionflowFeignClient` | 决策流 |
| `delegator/EfuelFeignClient` | Efuel |
| `delegator/FeatureHubApiFeignDelegator` | FeatureHub |
| `delegator/HbAccountBalanceFeignClient` | 还呗账户余额 |
| `delegator/HbapplycollectFeignClient` | 申请归集 |
| `delegator/InsureFeignClient` | 保险 |
| `delegator/LendEngineFeignClient` | 借款引擎 |
| `delegator/LoanDelegator` | 贷款 |
| `delegator/ProductBaseFeignClient` | 产品基础 |
| `delegator/RaisecreditFeignClient` | 提额 |
| `delegator/RealriskFeignClient` | 实时风控 |
| `delegator/RepayAuditFeignClient` | 还款审核 |
| `delegator/RiskaccountengineFeignClient` | 风控账户引擎 |
| `delegator/RiskBizCoreFeignClient` | 风控核心 |
| `delegator/SecurityserviceFeignClient` | 安全服务 |
| `delegator/StagestoreFeignClient` | 期数存储 |
| `delegator/TradeOrderDelegator` | 交易订单代理 |
| `delegator/TradeOrderFeignClient` | 交易订单 |
| `delegator/UserApplyInfoDelegator` | 用户申请信息代理 |
| `delegator/UserDelegator` | 用户 |
| `delegator/VcodeFeignClient` | 验证码 |
| `delegator/VipshipFeignClient` | VIP会员 |
| `delegator/AdvertiseViewFeignClient` | 广告视图 |
| `delegator/ApplyCenterFeignClient` | 申请中心 |
| `delegator/ClientFaceFeignClient` | 人脸识别 |

---

## 四、领域模型层

### 4.1 核心实体（hbloandeal-base/domain — 25个）
| 实体 | 说明 |
|------|------|
| `PendingLendRequest` | 待借款请求 |
| `PendingLendRequestExtend` | 待借款请求扩展 |
| `LendTransLog` | 借款交易流水 |
| `LendConfirmRecord` | 借款确认记录 |
| `LendEvidenceUploadRecord` | 借款凭证上传记录 |
| `LendIpProxy` | 借款IP代理 |
| `LendOperationRecord` | 借款操作记录 |
| `LendRepaySettingLog` | 借款还款设置日志 |
| `LendSubmitPlan` | 借款提交方案 |
| `RepayLog` / `RepayLogHis` | 还款日志/历史 |
| `ResignLog` | 重新签约日志 |
| `SettleCertInfo` | 结清证明信息 |
| `SettleCertIssueLog` | 结清证明开具日志 |
| `QrcodePayTransLog` | 二维码支付流水 |
| `QrcodePwdDisplayLog` | 二维码密码展示日志 |
| `OverpaymentTransLog` | 超额支付流水 |
| `NegotiateRepayApplyRecord` | 协商还款申请记录 |
| `PopupBoxForbiddenLog` | 弹窗禁用日志 |
| `SupplementLoanLog` | 补充资料借款日志 |
| `UserLocationInfo` | 用户位置信息 |
| `CreditPipelineProcess` | 额度流水线流程 |
| `CreditPipelineTask` | 额度流水线任务 |

### 4.2 产品实体（loanproduct + hbloandeal-domain）
| 实体 | 说明 |
|------|------|
| `PreLoanInfo` | 贷前信息 |
| `TransLog` | 交易流水 |
| `TransLogExtend` | 交易流水扩展 |
| `ThirdRepayLog` | 第三方还款日志 |

---

## 五、数据访问层

### 5.1 Mapper
```
hbloandeal-base/mapper/          → 25+ 核心Mapper（见上实体对应）
hbloandeal-domain/mapper/        → 12个领域模型Mapper
hbloandeal-base/loanproduct/mapper/ → 4个产品Mapper (含CreditPipelineTaskMapper, TransLogMapper等)
```

---

## 六、Feign 客户端

| 文件 | 说明 |
|------|------|
| `feignclient/LoanDealFeignClient` | 交易服务 |
| `feignclient/CMSSupportFeignClient` | CMS支持 |
| `feignclient/TransLogFeignClient` | 交易日志 |

---

## 七、公共组件（hbloandeal-common）

### 7.1 枚举（80+个）
```
common/enums/
├── LendTypeEnum              # 借款类型
├── UserStatusEnum            # 用户状态
├── RepayMethodEnum           # 还款方式
├── TransStatusEnum           # 交易状态
├── BankCardType              # 银行卡类型
├── CouponTypeEnum            # 优惠券类型
├── DeductChannelEnum         # 代扣渠道
├── DeductType                # 代扣类型
├── AuditStatusEnum           # 审核状态
├── StageOrderStatus          # 期单状态
├── StagePlanStatus           # 还款计划状态
├── TrialTypeEnums            # 试算类型
├── PreAuditStatusEnum        # 预审核状态
├── RepayAuditStatusEnum      # 还款审核状态
└── ... 80+ 枚举
```

### 7.2 常量
```
common/constants/ / common/constant/
├── HbloandealConstants       # 还呗交易常量
├── CommonConstants           # 通用常量
├── RepaymentConstant         # 还款常量
├── BankConstants             # 银行常量
├── SupplementLoanConstants   # 补充借款常量
├── MsgTopic                  # 消息主题
└── ...
```

### 7.3 请求/响应
```
common/req/     → 验证码/还款校验/默认卡设置/结清证明/补充资料等
common/resp/    → 首页/借款结果/还款结果/试算结果/签约结果等
lend/req/       → 借款相关请求（确认/试算/试借/人脸识别等）
lend/resp/      → 借款相关响应
lend/v2/        → V2版本DTO
lend/v3/        → V3版本DTO
lend/v4/        → V4版本DTO
repay/req/      → 还款请求
repay/resp/     → 还款响应
enjoypay/       → 享花支付相关
```

### 7.4 消息体
```
common/msg/
├── RepayResultMsg              # 还款结果
├── LendExceptionMsg            # 借款异常
├── InsureLendMsg               # 保险借款
├── CalcuAnnualRateFailMsg      # 年化利率计算失败
└── ...
```

### 7.5 配置（~100+个配置BO）
```
bo/configs/
├── PreLoanConfig / LightPreLoanConfig / HeavyPreLoanConfig
├── ConfirmLendConf
├── LendV2PageBo / LendV5GrayConfig
├── BankSignPageConfig
├── H5LendPageConfig
├── DebitCardListConfig
├── UserCardListConfig
├── SignErrorPromptConfig
├── RepayResultConfig
├── WeChatPayDarkPeriodConfig
├── MultiAgreementConfig
├── OrderGrayConf
├── FeeRateData / MoreThanRateConfig
├── UnionLoanBo / PostpositionAssetBo
├── VcodeConfig
├── EarlySettleTipBo
├── HomeInfoConf
├── LendAndRepayDetailConfig
├── LendMaintainenceConfig
├── RepayPaySubmitBo
├── ZabRepayLimitConf
├── HugeLoanUrlConfig
└── ... 100+ 配置
```

---

## 八、配置文件

| 文件 | 说明 |
|------|------|
| `configuration/Configs` | 通用配置 |
| `configuration/RepayConfigs` | 还款配置 |
| `configuration/LendSchemeConfigs` | 借款方案配置 |
| `configuration/TrialConfig` | 试算配置 |
| `configuration/StageConfig` | 期数配置 |
| `configuration/SwitchConfig` | 开关配置 |
| `configuration/TemplateConfig` | 模板配置 |
| `configuration/SettleCertificateConfig` | 结清证明配置 |

---

## 九、外部依赖关系图

```
hbloandeal
├── → repayengine        (RepayengineFeignClient)
├── → repayfront         (RepayFrontFeignClient)
├── → paymentengine      (PaymentFeignClient)
├── → bankgateway        (BankGatewayFeignClient)
├── → cardengine         (CardEngineFeignClient)
├── → coupon             (CouponFeignClient)
├── → loancore           (LoanDelegator, LendEngineFeignClient)
├── → creditcore         (CreditCoreDelegator)
├── → risk               (RiskBizCore, Riskaccountengine, Realrisk)
├── → security           (Securityservice)
├── → account            (HbAccountBalance, DebitAccount)
├── → vcode              (验证码)
├── → vip                (VIP会员)
├── → tradeorder         (交易订单)
├── → decisionflow       (决策流)
├── → efuel              (Efuel)
├── → raisecredit        (提额)
├── → insure             (保险)
├── → applycenter        (申请中心)
├── → featurehub         (FeatureHub)
└── → user               (用户)
```

---

## 十、快速定位索引

| 要找什么 | 去哪里 |
|---------|-------|
| 借款入口 | `hbloandeal-base/controller/LendController` |
| 借款V2 | `hbloandeal-base/controller/LendV2Controller` |
| 借款流程 | `hbloandeal-lend/bizflow/` |
| 借款V3逻辑 | `hbloandeal-base/service/lendv3/` |
| 借款V4逻辑 | `hbloandeal-base/service/lendv4/` |
| 试借款 | `hbloandeal-base/service/lend/TryLendService` |
| 确认借款 | `hbloandeal-base/service/lend/ConfirmLendService` |
| 还款入口 | `hbloandeal-repay/controller/RepaymentController`（新） / `hbloandeal-base/service/repay/` |
| 待还款 | `hbloandeal-repay/service/pending/MyPendingRepayService`（新） / `hbloandeal-base/service/repay/PendingRepayService` |
| 还款详情 | `hbloandeal-repay/service/detail/` |
| 还款流程引擎 | `hbloandeal-repay/service/flow/HbloandealRepayFlowService` |
| 协商/减免 | `hbloandeal-repay/service/negotiate/` |
| 享花还款 | `hbloandeal-repay/service/enjoypay/EnjoypayRepayService` |
| 还款支持 | `hbloandeal-repay/controller/RepaySupportController` |
| 结清证明 | `hbloandeal-repay/controller/SettleCertificateController` |
| 借款凭证 | `hbloandeal-repay/controller/LendEvidenceController` |
| 还款监控 | `hbloandeal-repay/service/monitor/` |
| 银行卡管理 | `hbloandeal-base/service/card/` |
| 享花支付 | `hbloandeal-base/service/enjoypay/` |
| 首页 | `hbloandeal-base/service/mainpage/` |
| 提额 | `hbloandeal-base/service/raisecredit/` |
| 优惠券 | `hbloandeal-base/service/lend/trialscheme/CouponService` |
| 风控拦截 | `hbloandeal-base/service/lendv3/heavy/` |
| 补充资料 | `hbloandeal-base/service/lendv4/supplement/` |
| 验证码 | `hbloandeal-base/controller/VcodeController` |
| 消息消费 | `hbloandeal-base/consumer/` |
| 定时任务 | `hbloandeal-base/job/` |
| 外部调用 | `hbloandeal-base/delegator/` |
| 数据库表 | `hbloandeal-base/domain/` + `hbloandeal-domain/` |
| 配置项 | `hbloandeal-base/bo/configs/` |
| 枚举定义 | `hbloandeal-common/common/enums/` |
