# repayengine - 还款引擎后端

## 基本信息

- **仓库地址：** `git@gitlab.caijj.net:yanfayibu/server-trade/repayengine.git`
- **所属部门：** 研发一部（yanfayibu）
- **仓库路径：** `repos/repayengine/`
- **文件数：** 1603
- **最近更新：** 2026-05-12

## 定位

还款核心计算与处理引擎，负责还款计划、还款计算、还款尝试、扣款逻辑等。

---

## 一、模块总览

```
repayengine/           ← 主启动模块（Application + Controller + MQ消费）
repayengineapi/         ← 对外API模块（Controller层）
repayengineapi-service/ ← API业务逻辑（Service + BizFlow + BO）
repayengineapi-repository/ ← API数据访问
repayengine-service/    ← 核心业务服务（还款/代扣/试算/清分/事件）
repayengine-domain/     ← 领域模型（账单/业务对象/上下文）
repayengine-repository/ ← 数据访问层（Mapper + DTO，主从分离）
repayengine-client/     ← 客户端SDK（Feign客户端 + Delegator + Wrapper）
repayengine-feignclient/← Feign客户端接口
repayengine-common/     ← 公共组件（枚举/常量/Req/Resp/Msg）
repayengine-rpc/        ← RPC接口
repayengine-util/       ← 工具类
```

## 模块划分

| 模块 | 说明 |
|------|------|
| `repayengine` | 主启动模块 |
| `repayengine-client` | 客户端SDK（BankConfigs、CouponTypeConfigs等） |
| `repayengine-common` | 公共组件 |
| `repayengine-domain` | 领域模型 |
| `repayengine-service` | 业务服务层 |
| `repayengine-repository` | 数据访问层 |
| `repayengineapi` | API定义 |
| `repayengineapi-service` | API服务 |
| `repayengineapi-repository` | API数据访问 |
| `repayengine-feignclient` | Feign远程调用 |
| `repayengine-rpc` | RPC接口 |
| `repayengine-util` | 工具类 |

---

## 二、入口层（HTTP + MQ + RPC）

### 2.1 Controller（repayengine 主模块）
| 文件 | 说明 |
|------|------|
| `controller/RepayApplyController` | 还款申请入口 |
| `controller/RepayTrialController` | 还款试算入口 |
| `controller/LightAssetSyncRepayController` | 轻资产同步还款 |
| `controller/SoldRepayApplyController` | 已出账还款申请 |
| `controller/DataManageController` | 数据管理 |
| `controller/RefundController` | 通用退款接口（批量/单笔退款） |

### 2.2 Controller（repayengineapi 模块）
| 文件 | 说明 |
|------|------|
| `controller/RepayApplyApiController` | 还款申请API |
| `controller/RepayTrialApiController` | 还款试算API |
| `controller/RepayManageApiController` | 还款管理API |
| `controller/CardInfoApiController` | 银行卡信息API |

### 2.3 MQ 消费
| 文件 | 说明 |
|------|------|
| `configuration/ConsumerDeductResultMqConfig` | 代扣结果MQ配置 |
| `configuration/ConsumerRechargeMqConfig` | 充值MQ配置 |
| `consumer/QueueConsumer` | 队列消费者 |

### 2.4 RPC
| 文件 | 说明 |
|------|------|
| `rpc/RepayRpc` | 还款RPC |
| `rpc/RepayTrialRpc` | 试算RPC |
| `rpc/RepayManageRpc` | 还款管理RPC |

---

## 三、核心业务层（repayengine-service）

### 3.1 还款申请（repayapply）
```
service/repayapply/
├── IRepayApplyService          # 接口
├── RepayApply                  # 还款申请实体
├── RepayApplyPayItem           # 支付项
└── RepayApplyStagePlanItem     # 期数计划项
```

### 3.2 还款流程（repay/process）— ⚡ 核心
```
service/repay/process/
├── IBizFlowService                          # 流程接口
├── impl/AbstractRepayBizFlowServiceImpl     # 抽象基类
├── impl/RepayApplyBizFlowP*ServiceImpl      # 标准资产流程（~80+个）
├── heavyasset/RepayApplyBizFlowPH*Impl      # 重资产流程（~80+个）
├── dcp/RepayApplyBizFlowD*Impl              # DCP流程（~40+个）
└── heavyasset/RepayApplyBizFlowP*ServiceImpl # 重资产P流程
```

**流程编号规律**：`P{产品线}{场景}{版本}`
- `P01xxx` - 正常还款
- `P02xxx` - 提前还款
- `P03xxx` - 逾期还款
- `P04xxx` - 部分还款
- `P06xxx` - 批量还款
- `P07xxx` - 渠道代扣
- `P08xxx` - 退款
- `PHxxx` - 重资产
- `PExxx` - 外部产品
- `PLxxx` - 轻资产
- `PRxxx` - 特殊流程
- `PCxxx` - 组合流程
- `Dxxx` - DCP产品

### 3.3 还款试算（repaytrial）
```
service/repaytrial/
├── IRepayTrialService
├── IRepayCommonTrialService
├── IAdjustTrialService              # 提前还款试算
├── IRepayTrialV3Service
├── impl/RepayCommonTrialServiceImpl
├── impl/AdjustTrialServiceImpl
├── repository/                      # 试算账单存储
└── service/RepayFeeCalculatorTrialService  # 费用计算器试算
```

### 3.4 还款试算格式化（repay/repaytrialformer）
```
service/repay/repaytrialformer/
├── RepayTrialFormer                 # 试算格式化接口
├── RepayTrialTool / V2Tool / V3Tool # 试算工具
├── impl/RepayTrialTemplate          # 标准模板
├── impl/RepayTrialForGrayTemplate   # 灰度模板
├── impl/FeecalculatorRepayTrialTemplate    # 费用计算器
├── impl/BgRepayTrialForHeavyAssetTemplate  # 重资产
├── impl/BgRepayTrialForLightAssetTemplate  # 轻资产
└── impl/DadiAssetRepayTrialTemplate        # 大地资产
```

### 3.5 代扣（deduct）
```
service/deduct/
├── DeductService
├── impl/DeductServiceImpl
├── dto/DeductBillDefinition         # 代扣账单定义
├── dto/DeductBillMetaInfo           # 元信息
├── util/DeductBillBuilder           # 构建器
├── util/DeductBillSplitter          # 拆分器
├── util/DeductBillDeductibleSelector # 可扣选择器
└── util/DeductBillUtils
```

### 3.6 还款执行（performer）
```
service/performer/
├── IRepayPerformer                  # 执行器接口
├── impl/
│   ├── PaymentRepayPerformerImpl    # 支付通道还款
│   ├── BankGateWayRepayPerformerImpl # 银行网关
│   ├── CouponRepayPerformerImpl     # 优惠券
│   ├── WeChatRepayPerformerImpl     # 微信
│   ├── ThirdPayRepayPerformerImpl   # 第三方支付
│   ├── OverPayRepayPerformerImpl    # 超额还款
│   ├── AoOfflinePayRepayPerformerImpl # AO线下
│   ├── FundOfflinePayRepayPerformer # 资金方线下
│   ├── FocusLoanCoreRepayPerformerImpl # Focus贷款核心
│   └── ZhongYuanRepayPerformer      # 中原银行
└── util/
    ├── BankGatewayPerformerFunctions
    └── PaymentPerformerUtils
```

### 3.7 还款工具（repay/repaytool）
```
service/impl/repay/repaytool/bo/
├── PayToolBase          # 基础
├── WeChatPay            # 微信支付
├── AoOfflinPay          # AO线下
├── CreditCardPay        # 信用卡
├── OverPay              # 超额
└── TouTiaoPay           # 头条支付
```

### 3.8 入账（income）
```
service/income/
├── IIncomeService
├── LoanIncomeV2Service
├── impl/IncomeServiceImpl
├── impl/LoanIncomeV2ServiceImpl
├── repository/          # 入账账单存储
└── util/                # 入账工具
```

### 3.9 清分（clearing）
```
service/clearing/
├── IClearingService
├── impl/ClearingServiceImpl
├── repository/          # 清分账单
├── strategy/            # 清分策略
│   └── impl/AmcClearingTrialStrategy  # AMC清分
└── util/
```

### 3.10 返利（rebate）& 退款（refund）
```
service/rebate/  → IRebateService + impl/RebateServiceImpl
service/refund/  → RefundService + impl/RefundServiceImpl
```

### 3.11 事件处理（event）
```
service/impl/event/
├── EventServiceImpl
├── handler/
│   ├── RepayResultMsgHandler      # 还款结果消息
│   ├── DeductResultNoticeHandler  # 代扣结果通知
│   ├── IncomeNotifyHandler        # 入账通知
│   ├── RepayRebateHandler         # 返利处理
│   ├── RepayRefundHandler         # 退款处理
│   └── PushIncomeResultToAsHandler
└── compensate/                    # 补偿处理
    └── handler/StageOrderUnlockCompensateHandler
```

### 3.12 定时任务（job）
```
service/job/
├── RebateHandleJob          # 返利处理
├── RefundHandleJob          # 退款处理
├── EventHandleJob*          # 事件处理
├── RepayDataArchJob         # 数据归档
├── RepayDataCopyJob         # 数据复制
├── RepayDataUpdateJob       # 数据更新
├── RepayExceptionDataFixJob # 异常数据修复
└── RepayArchDataDeleteJob   # 归档数据删除
```

### 3.13 灰度路由（grayroute）
```
service/route/grayroute/
├── GrayRoute
├── GrayRouteServiceImpl
└── GrayRepayBizFlowRouteService
```

### 3.14 决策路由（decisionroute）
```
service/route/decisionroute/
├── DecisionRouteFactCreator
└── repaychannel/
    ├── LocalRepayChannelRoute
    ├── RepayChannelStrategyRespParser
    └── DeductChannelStrategyRespParser
```

### 3.15 资产业务方（assetbank）
```
service/assetbank/
├── FundInComeNotifyService           # 资金方入账通知
├── BankGateWayIncomeNotifyService    # 银行网关入账通知
└── focusloancore/FocusLoanCoreIncomeNotifyService
```

### 3.16 轻资产同步（repay/lightasset）
```
service/repay/lightasset/
├── LightAssetSyncRepayService
└── impl/LightAssetSyncRepayServiceImpl
```

### 3.17 已出账还款（soldrepay）
```
service/soldrepay/
├── ISoldRepayApplyService
├── impl/SoldRepayApplyServiceImpl
├── mapper/SoldRepayRecordMapper
└── process/impl/SoldRepayBizFlowPS*Impl
```

### 3.18 调整服务（adjustment）
```
service/adjustment/
├── AdjustmentHanderTemplate
├── HeavyAssetAdjustmentService
├── NHeavyAssetAdjustmentService
└── impl/
    ├── NormalAdjustmentTemplate
    ├── H5AdjustmentTemplate
    └── HugeLoanAdjustmentTemplate
```

### 3.19 通用服务（common）
```
service/common/
├── DecisionRouteService        # 决策路由（多个实现）
├── DecisionTypeService         # 决策类型
├── EarlySettleFeeRuleService   # 提前结清费率规则
├── FundFeeLimitService         # 资金费用限额
├── ReturnProcessService        # 退款流程
└── impl/
    ├── MvelDecisionRouteService    # MVEL规则引擎
    ├── ComparedDecisionRouteService
    ├── DefaultDecisionRouteService
    ├── UserPayDecisionRouteService
    └── RandomDecisionRouteService
```

### 3.20 数据管理 & 日历
```
service/datamanage/IDataManageService
service/calendar/ICalendarService
```

---

## 四、领域模型层（repayengine-domain）

### 4.1 账单模型（bill）
```
domain/bill/
├── deduct/DeductBill              # 代扣账单
├── repayment/                     # 还款账单
│   ├── RepaymentBill
│   ├── RepaymentIncomeBill
│   ├── RepaymentPayItem
│   └── RepaymentStagePlanItem
├── rebate/RebateBill              # 返利账单
├── refund/RefundBill              # 退款账单
└── trial/RepayTrialResult         # 试算结果
```

### 4.2 支付工具（paytool）
```
domain/bo/paytool/
├── IPayTool                       # 接口
└── impl/
    ├── AliPayAPITool / AliPaySDKTool
    ├── WeChatPayTool
    ├── DebitCardPayTool
    ├── CouponPayTool
    ├── DeductPayTool
    ├── OverPayTool
    ├── ZhongYuanPayTool
    ├── OuterPayTool
    ├── FundOfflinePayTool
    ├── AoOfflinePayTool
    └── BGWOfflinePayTool
```

### 4.3 上下文（context）
```
domain/context/
├── RepayContext
├── RepayApplyContext
├── RepayTrialContext
├── RepayTrialV3Context
├── SoldRepayFlowContext
└── SplitDeductBillContext
```

### 4.4 业务对象（bo）
```
domain/bo/
├── repay/RepayApplyBo, RepayTrialBo, RepayTrialBoV3
├── bill/                          # 账单BO
│   ├── BaseDeductBill
│   ├── BaseIncomeBill
│   ├── BaseRepaymentBill
│   ├── ByAmountRepaymentBill
│   └── ByStagePlanRepaymentBill
├── strategy/                      # 策略
│   ├── RepayStrategyInputPlanBo
│   ├── RepayStrategyOutputBo
│   └── DeductStrategyOutputBo
├── wrapper/                       # 外部服务包装
│   ├── AccountWrapper
│   ├── CouponWrapper
│   ├── ProductConfigWrapper
│   └── StageOrderWrapper
└── adjustment/HeavyAssetAdjustmentBo
```

---

## 五、数据访问层（repayengine-repository）

### 5.1 核心表
| 表 | Mapper | DTO |
|----|--------|-----|
| `TRepayApply` | TRepayApplyMapper | TRepayApply |
| `TDeductBill` | TDeductBillMapper | TDeductBill |
| `TRepaymentBill` | TRepaymentBillMapper | TRepaymentBill |
| `TIncomeBill` | TIncomeBillMapper | TIncomeBill |
| `TRepaymentIncomeBill` | TRepaymentIncomeBillMapper | TRepaymentIncomeBill |
| `TRebateBill` | TRebateBillMapper | TRebateBill |
| `TRefundBill` | TRefundBillMapper | TRefundBill |
| `TClearingBill` | TClearingBillMapper | TClearingBill |
| `TRepayTrialBill` | TRepayTrialBillMapper | TRepayTrialBill |
| `TEvent` | TEventMapper | TEvent |
| `TSoldRepayApply` | TSoldRepayApplyMapper | TSoldRepayApply |

### 5.2 主从分离
```
repository/
├── mapper/          # 标准Mapper（写）
├── master/          # 主库（写）
│   ├── mapper/T*MasterMapper
│   └── dto/T*Master
├── slaveMapper/     # 从库（读）
│   ├── T*SlaveMapper
└── slaver/          # 从库DTO
    ├── dto/T*Slaver
```

---

## 六、Feign 客户端（repayengine-client）

### 6.1 下游服务调用
| Feign Client | 说明 |
|-------------|------|
| `PaymentClient` | 支付服务 |
| `PaymentCoreClient` | 支付核心 |
| `LoanCoreClient` | 贷款核心 |
| `LoanClient` | 贷款服务 |
| `AccountClient` | 账户服务 |
| `AccountingOperationClient` | 账务操作 |
| `AccountSettlementClient` | 账务结算 |
| `CardClient` | 银行卡 |
| `BankGateWayClient` | 银行网关 |
| `CouponClient` / `CouponClientV2` | 优惠券 |
| `CouponfrontClient` | 优惠券前端 |
| `FeecalculatorClient` | 费用计算器 |
| `FeeClearingClient` | 费用清分 |
| `FocusLoanCoreClient` | Focus贷款核心 |
| `FundWallClient` | 资金墙 |
| `PersonasClient` | 用户画像 |
| `RiskAccountEngineClient` | 风控账户 |
| `StandingBookClient` | 台账 |
| `AssemblingEngineClient` | 组装引擎 |

### 6.2 Delegator（委托器）
| 文件 | 说明 |
|------|------|
| `delegator/PaymentDelegator` | 支付委托 |
| `delegator/ConfPlusDelegator` | 配置中心委托 |

### 6.3 Wrapper（包装器）
| 文件 | 说明 |
|------|------|
| `wrapper/AmcCompanyWrapper` | AMC公司 |
| `wrapper/OrderAdjustWrapper` | 订单调整 |
| `wrapper/PaymenTransResultWrapper` | 支付交易结果 |
| `wrapper/WechatRefundWrapper` | 微信退款 |
| `wrapper/TransDetailWrapper` | 交易明细 |
| `wrapper/TouTiaoApiWrapper` | 头条API |

---

## 七、公共组件（repayengine-common）

### 7.1 枚举（enums）
```
common/enums/
├── DeductStatus        # 代扣状态
├── DeductProcessEnum   # 代扣流程
├── DeductBillType      # 代扣账单类型
├── RepayStatus         # 还款状态
├── RepayType           # 还款类型
├── RepayWay            # 还款方式
├── RepayCategory       # 还款类别
├── PayChannel          # 支付渠道
├── PayType             # 支付类型
├── RepaymentBillType   # 还款账单类型
├── IncomeBillTypeEnum  # 入账账单类型
├── IncomeBillStatusEnum # 入账状态
├── RefundStatus        # 退款状态
├── RefundType          # 退款类型
├── ErrorCode           # 错误码
├── SplitBizType        # 拆分业务类型
└── SplitProfitsType    # 拆分利润类型
```

### 7.2 常量（constant）
```
common/constant/
├── BizFlowConstants    # 业务流程常量
├── BizTypeTag          # 业务类型标签
├── EventCode           # 事件码
├── MessageTopic        # 消息主题
├── RedisConstant       # Redis常量
├── CommonConst         # 通用常量
├── FunSwitchCode       # 功能开关
└── SmartCommonSwitch   # 智能开关
```

### 7.3 请求/响应
```
common/req/     → 还款请求（RepayReq, RepayApplyReq, RepayTrialReq等）
common/resp/    → 还款响应（RepayResult, RepayTrialResp等）
common/api/req/ → API请求
common/api/resp/→ API响应
```

### 7.4 消息体（msg）
```
common/msg/
├── DeductResultMsg         # 代扣结果消息
├── PaymentDeductResultMsg  # 支付代扣结果
├── RefundResultMsg         # 退款结果
├── RepayApplyResultMsg     # 还款申请结果
├── RepayApplySplitMsg      # 还款拆分消息
└── MonitorMsg              # 监控消息
```

---

## 八、配置文件

| 文件 | 说明 |
|------|------|
| `dev/Dockerfile` | 开发环境Docker |
| `prod/Dockerfile` | 生产环境Docker |
| `sit/` | SIT环境配置 |
| `pom.xml` | Maven父POM |

## 仓库文档

- `docs/business-model.md` - 业务模型
- `docs/overview.md` - 概览
- `docs/technical-architecture.md` - 技术架构
- `docs/data-relationships.md` - 数据关系
- `docs/current/还款计划查询` - 还款计划查询
- `docs/current/还款尝试` - 还款尝试
- `docs/current/还款计算` - 还款计算
- `docs/current/延迟接口文档` - 延迟接口

---

## 九、外部依赖关系图

```
repayengine
├── → paymentengine      (PaymentClient, PaymentCoreClient)
├── → customercenter     (PersonasClient)
├── → loancore           (LoanCoreClient, LoanClient)
├── → feecalculator      (FeecalculatorClient)
├── → bankgateway        (BankGateWayClient)
├── → coupon             (CouponClient)
├── → account            (AccountClient, AccountingOperationClient)
├── → card               (CardClient)
├── → fundwall           (FundWallClient)
├── → risk               (RiskAccountEngineClient)
└── → standingbook       (StandingBookClient)
```

---

## 十、快速定位索引

| 要找什么 | 去哪里 |
|---------|-------|
| 还款申请入口 | `repayengine/controller/RepayApplyController` |
| 还款试算入口 | `repayengine/controller/RepayTrialController` |
| 业务流程实现 | `repayengine-service/service/repay/process/impl/` |
| 代扣逻辑 | `repayengine-service/service/deduct/` |
| 支付执行器 | `repayengine-service/service/performer/impl/` |
| 试算模板 | `repayengine-service/service/repay/repaytrialformer/impl/` |
| Feign调用 | `repayengine-client/src/.../feign/` |
| 数据库表 | `repayengine-repository/repository/mapper/` |
| 枚举定义 | `repayengine-common/common/enums/` |
| 定时任务 | `repayengine-service/service/job/` |
| 事件处理 | `repayengine-service/service/impl/event/` |
| 灰度路由 | `repayengine-service/service/route/grayroute/` |
