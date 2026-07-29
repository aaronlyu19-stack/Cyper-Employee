# paymentengine - 支付引擎

## 基本信息

- **仓库地址：** `git@gitlab.caijj.net:yanfayibu/server-trade/paymentengine.git`
- **所属部门：** 研发一部（yanfayibu）
- **仓库路径：** `repos/paymentengine/`
- **文件数：** 526
- **最近更新：** 2026-04-24

## 定位

支付域核心服务，负责支付路由、通道管理、代扣代付、支付状态机、对账差异等。
是四个产品域之一（还款、客账、支付、客户中心）的支付中枢。

---

## 一、模块总览

```
paymentengine/            ← 主启动模块（Application + Controller + MQ消费 + Job）
paymentengine-service/    ← 核心业务服务（支付/绑卡/解绑/签约/存款）
paymentengine-domain/     ← 领域模型（BO/上下文/流程节点）
paymentengine-repository/ ← 数据访问层（Mapper + DTO + Manager）
paymentengine-client/     ← 客户端SDK（Feign客户端 + Wrapper）
paymentengine-feignclient/← Feign客户端接口
paymentengine-common/     ← 公共组件（枚举/常量/Req/Resp/配置）
paymentengine-util/       ← 工具类
```

## 模块划分

| 模块 | 说明 |
|------|------|
| `paymentengine` | 主启动模块 |
| `paymentengine-client` | 客户端SDK |
| `paymentengine-common` | 公共组件 |
| `paymentengine-domain` | 领域模型 |
| `paymentengine-service` | 业务服务层 |
| `paymentengine-repository` | 数据访问层 |
| `paymentengine-feignclient` | Feign远程调用 |
| `paymentengine-util` | 工具类 |

---

## 二、入口层（HTTP + MQ + Job）

### 2.1 Controller
| 文件 | 说明 |
|------|------|
| `controller/PayController` | 支付入口 |
| `controller/PaymentCoreController` | 支付核心 |
| `controller/BindCardController` | 绑卡 |
| `controller/BindCreditCardController` | 信用卡绑卡 |
| `controller/UnBindCardController` | 解绑卡 |
| `controller/OneClickBindCardController` | 一键绑卡 |
| `controller/SignContractController` | 签约 |
| `controller/ContractController` | 合同 |
| `controller/DepositController` | 存款/充值 |
| `controller/CardBinController` | 卡BIN查询 |
| `controller/CardManageController` | 卡管理 |
| `controller/CardDataController` | 卡数据 |
| `controller/BanlanceController` | 余额 |
| `controller/BankDataController` | 银行数据 |
| `controller/ChannelResultController` | 渠道结果 |

### 2.2 MQ 消费
| 文件 | 说明 |
|------|------|
| `consumer/PaymentEngineConsumer` | 支付引擎消费者 |

### 2.3 定时任务
| 文件 | 说明 |
|------|------|
| `job/CorporatePayBatchFetchDataJob` | 对公支付批量数据拉取 |

---

## 三、核心业务层（paymentengine-service）

### 3.1 支付（pay）
```
service/pay/
├── IPayService                    # 支付接口
├── IPayResolver                   # 支付解析器接口
├── impl/
│   ├── PayServiceImpl             # 支付实现
│   ├── PaymentCoreService         # 支付核心
│   ├── PayTransLogService         # 支付流水日志
│   └── TransService               # 交易服务
└── impl/PayTradeProxy             # 支付交易代理
```

### 3.2 支付解析器（resolver）— ⚡ 支付通道
```
service/resolver/
├── AliPayResolver                 # 支付宝支付
├── AliRefundResolver              # 支付宝退款
├── WechatPayResolver              # 微信支付
├── WechatRefundResolver           # 微信退款
├── BalancePayResolver             # 余额支付
├── BalanceWithdrawResolver        # 余额提现
├── CorporatePayResolver           # 对公支付
├── MerchPayResolver               # 商户支付
├── PointPayResolver               # 积分支付
├── UserPayResolver                # 用户支付
├── TradeDepositResolver           # 交易充值
├── SettlementCollectDepositResolver   # 结算归集充值
├── SettlementSubmitDepositResolver    # 结算提交充值
└── PayTradeProxy                  # 支付交易代理
```

### 3.3 绑卡（card）
```
service/card/
├── IBindCardService               # 绑卡
├── IBindCreditCardService         # 信用卡绑卡
├── IBindCardBizFlowService        # 绑卡流程
├── ICardDataService               # 卡数据
├── ICardFeatureService            # 卡特征
├── ICardInfoService               # 卡信息
├── ICardManageService             # 卡管理
├── ICardTransService              # 卡交易
├── IChannelResultService          # 渠道结果
├── IDefaultCardService            # 默认卡
├── ICommonChannelBindCardService  # 通用渠道绑卡
├── IOneClickBindCardService       # 一键绑卡
├── IPersonasInfoService           # 用户画像信息
├── IUnBindCardService             # 解绑卡
├── IVerifyInfoService             # 验证信息
├── unbind/UnBindCardService       # 解绑卡服务
└── impl/
    ├── BindCardServiceImpl
    ├── BindCreditCardServiceImpl
    ├── BindCardBizFlowServiceImpl
    ├── CardDataServiceImpl
    ├── CardFeatureServiceImpl
    ├── CardInfoServerImpl
    ├── CardManageServiceImpl
    ├── CardTransServiceImpl
    ├── ChannelResultServiceImpl
    ├── CommonChannelBindCardServiceImpl
    ├── DefaultCardServiceImpl
    ├── OneClickBindCardServiceImpl
    ├── PersonasInfoServiceImpl
    ├── UnBindCardServiceImpl
    └── VerifyInfoServiceImpl
```

### 3.4 业务流程（process）— ⚡ 核心
```
service/process/
├── IBizFlowService                # 流程接口
├── impl/AbstractBizFlowServiceImpl # 抽象基类
├── impl/card/                     # 绑卡流程
│   ├── CommonBindCardP*Impl       # 通用绑卡（~25+个）
│   ├── OneClickBindCardP*Impl     # 一键绑卡（~10+个）
│   ├── NoCodeBindCardP*Impl       # 免密绑卡（~5个）
│   ├── BindDefaultCardP*Impl      # 默认卡（~7个）
│   ├── RefreshSignCardP*Impl      # 刷新签约卡（~4个）
│   ├── BizFlowCommonP000000/999999 # 通用流程
│   └── CommonBindCardStrategyP*   # 绑卡策略
└── impl/unbind/                   # 解绑卡流程
    └── UnBindCardP*Impl           # （~10个）
```

**流程编号规律**：
- `P1xxxx` - 通用绑卡
- `P2xxxx` - 通用绑卡变体
- `P3xxxx` - 默认卡设置
- `P5xxxx` - 免密绑卡
- `P6xxxx` - 解绑卡
- `P7xxxx` - 刷新签约卡
- `P0xxxx` - 一键绑卡
- `P9xxxx` - 策略

### 3.5 支付执行器（performer）
```
service/performer/
├── IBindCardPerformer             # 绑卡执行器
├── IOnceBindCardPerformer         # 一键绑卡执行器
└── impl/
    ├── DockingBindCardPerformerImpl     # 对接绑卡
    ├── PaymentBindCardPerformerImpl     # 支付绑卡
    └── PaymentOnceBindCardPerformerImpl # 支付一键绑卡
```

### 3.6 签约（sign & contract）
```
service/sign/
├── ISignContractService
└── impl/SignContractServiceImpl

service/contract/
├── IContractService
├── IContractTransService
├── impl/ContractServiceImpl
└── impl/ContractTransServiceImpl
```

### 3.7 存款/充值（deposit）
```
service/deposit/
├── IDepositService
├── IDepositResolver               # 充值解析器
├── impl/DepositServiceImpl
└── impl/DepositTradeProxy
```

### 3.8 余额（banlance）
```
service/banlance/
├── IBanlanceService
└── impl/BanlanceServiceImpl
```

### 3.9 卡BIN（cardbin）
```
service/cardbin/
├── ICardBinService
└── impl/CardBinServiceImpl
```

### 3.10 银行服务（bank）
```
service/bank/
├── IBankService
└── impl/BankServiceImpl
```

### 3.11 事件处理
```
service/event/impl/
├── CompensateHandler              # 补偿处理
├── QueryHandler                   # 查询处理
└── DepositQueryHandler            # 充值查询处理
```

### 3.12 定时任务
```
service/job/
├── PayResultQueryJob              # 支付结果查询
├── ContractResultQueryJob         # 签约结果查询
└── ReSetCardFeatureUidJob         # 重置卡特征UID
```

### 3.13 公共
```
service/common/
├── ICommonService
├── impl/ICommonServiceImpl
└── PCFunctions                    # PC函数
```

---

## 四、领域模型层（paymentengine-domain）

### 4.1 支付
```
domain/bo/pay/
├── PayInput / PayParams           # 支付入参
├── PayResultBo / PayResultInput   # 支付结果
├── PayTradeBo / PayTradeOutput    # 支付交易
├── PayTransLogPo                  # 支付流水
├── TryPayBo                       # 试支付
├── TryBalanceResult               # 试余额结果
├── ConfirmAndCancelPayBo          # 确认并取消支付
├── CorporatePayResultBo           # 对公支付结果
├── CloseTradeRequstBo             # 关单请求
├── WeChatTransResult              # 微信交易结果
├── AppPayParams                   # APP支付参数
└── BalanceWithdrawPayInfo         # 余额提现信息
```

### 4.2 绑卡
```
domain/bo/card/
├── BindCardApplyBo                # 绑卡申请
├── BindCardConfirmBo              # 绑卡确认
├── BindCardResult                 # 绑卡结果
├── BindDefaultCardBo              # 默认卡
├── CardFeature                    # 卡特征
├── CardTrans / CardTransExtInfo   # 卡交易
├── OneClickBindCardApplyBo        # 一键绑卡申请
├── TryBindCardParams              # 试绑卡
├── UnBindCardBo                   # 解绑卡
├── UnSettleOrderBo                # 未结算订单
└── VerifyInfo / VerifyExtInfo     # 验证信息
```

### 4.3 合同
```
domain/bo/contract/
├── CardContractBo
├── ContractExtInfo
└── ContractTrans
```

### 4.4 存款
```
domain/bo/deposit/
├── DepositTradeBo
├── DepositPayRespBo
├── DepositProcessRespBo
├── DepositQueryPayRespBo
├── DepositExtFieldBo
└── CorporateBatchDataBo
```

### 4.5 上下文（context）
```
domain/context/
├── Context                        # 基础上下文
├── BindCardApplyContext           # 绑卡申请
├── BindCardConfirmContext         # 绑卡确认
├── BindDefaultCardContext         # 默认卡
├── NoCodeBindCardContext          # 免密绑卡
├── OneClickBindCardContext        # 一键绑卡
├── UnBindCardContext              # 解绑卡
└── RefreshSignCardContext         # 刷新签约卡
```

---

## 五、数据访问层（paymentengine-repository）

### 5.1 核心表
| 表 | Mapper | DTO |
|----|--------|-----|
| `TPayTrade` | TPayTradeMapper | TPayTrade |
| `TCardTrans` | TCardTransMapper | TCardTrans |
| `TCardFeature` | TCardFeatureMapper | TCardFeature |
| `TContractTrans` | TContractTransMapper | TContractTrans |
| `TVerifyInfo` | TVerifyInfoMapper | TVerifyInfo |
| `TCorporateDepositApply` | TCorporateDepositApplyMapper | TCorporateDepositApply |
| `PayTransLog` | PayTransLogMapper | PayTransLog |

### 5.2 Manager层（业务封装）
```
repository/manager/
├── IPayTradeRepository
├── IDepositTradeRepository
└── impl/
    ├── PayTradeRepositoryImpl
    └── DepositTradeRepositoryImpl
```

---

## 六、Feign 客户端

### 6.1 paymentengine-client（下游调用）
| Feign Client | 说明 |
|-------------|------|
| `feign/impl/PaymentClient` | 支付服务 |
| `feign/impl/BankGateWayFeignClient` | 银行网关 |
| `feign/impl/CardClient` | 卡服务 |
| `feign/impl/CardEngineClient` | 卡引擎 |
| `feign/impl/CustomerCenterFeignClient` | 客户中心 |
| `feign/impl/FundWallClient` | 资金墙 |
| `feign/impl/PersonasClient` | 用户画像 |
| `feign/impl/PaymentValidationClient` | 支付校验 |
| `feign/impl/ContractSignFeignClient` | 合同签约 |
| `feign/impl/TradeOrderFeignClient` | 交易订单 |
| `feign/impl/RaiseCreditFeignClient` | 提额 |
| `feign/AccountBalanceFeignDelegator` | 账户余额 |
| `feign/AccountingFeignDelegator` | 账务 |
| `feign/AccountSettlementFeignDelegate` | 账务结算 |
| `feign/PointCoreFeignDelegate` | 积分核心 |

### 6.2 paymentengine-feignclient（对外暴露）
| Feign Client | 说明 |
|-------------|------|
| `PayFeignClient` | 支付 |
| `BindCardFeignClient` | 绑卡 |
| `BindCreditCardFeignClient` | 信用卡绑卡 |
| `UnBindCardFeignClient` | 解绑卡 |
| `OneClickBindCardFeignClient` | 一键绑卡 |
| `CardBinFeignClient` | 卡BIN |
| `CardDataFeignClient` | 卡数据 |
| `CardManageFeignClient` | 卡管理 |
| `ContractFeignClient` | 合同 |
| `SignContractFeignClient` | 签约合同 |
| `DepositTradeFeignClient` | 存款交易 |
| `BanlanceFeignClient` | 余额 |
| `BankDataFeignClient` | 银行数据 |
| `ChannelResultFeignClient` | 渠道结果 |

---

## 七、公共组件（paymentengine-common）

### 7.1 枚举
```
common/enums/
├── PayResultEnum / PayResultCode  # 支付结果
├── PayTypeEnum                    # 支付类型
├── TransStatus / TransResultStatus # 交易状态
├── TransTypeEnum                  # 交易类型
├── TransChannelEnum               # 交易渠道
├── TransTagEnum                   # 交易标签
├── PayTradeHandleStatus           # 支付处理状态
├── BankTypeEnum                   # 银行类型
├── ChannelBindCardResult          # 渠道绑卡结果
├── ContractStatusEnum             # 合同状态
├── DepositHandleStatusEnum        # 充值处理状态
├── DepositProcessCodeEnum         # 充值流程码
├── DepositTypeEnum                # 充值类型
├── VerifyStatusEnum / VerifyTypeEnum # 验证状态/类型
├── RealNameStatusEnum             # 实名状态
├── ThirdPartyEnum                 # 第三方
├── ErrorRspCode                   # 错误码
├── HBCode / HBCodeType            # 还呗代码
├── PCProductCode                  # PC产品码
└── PayBizTypeCode                 # 支付业务码
```

### 7.2 配置
```
common/configuration/
├── AssetBankConfig                # 资产业务配置
├── DepositAccountInfoConfig       # 充值账户信息
├── FundConfigCenter               # 资金配置中心
├── PaymentengineConfigs           # 支付引擎配置
├── PaymentEngineWrapperConfig     # 包装器配置
└── entity/HBCodeConfig            # 还呗代码配置
```

### 7.3 消息体
```
common/msg/
├── BindCardResultMsg              # 绑卡结果
└── BindDefaultCardMsg             # 默认卡
```

---

## 八、外部依赖关系图

```
paymentengine
├── → repayengine          (PaymentClient, PaymentValidationClient)
├── → customercenter       (CustomerCenterFeignClient, PersonasClient)
├── → bankgateway          (BankGateWayFeignClient)
├── → fundwall             (FundWallClient)
├── → account              (AccountBalance, Accounting, AccountSettlement)
├── → cardengine           (CardEngineClient)
├── → contractsign         (ContractSignFeignClient)
├── → tradeorder           (TradeOrderFeignClient)
├── → raisecredit          (RaiseCreditFeignClient)
├── → pointcore            (PointCoreFeignDelegate)
├── → ali/wechat           (支付通道)
└── → balance              (余额服务)
```

---

## 九、快速定位索引

| 要找什么 | 去哪里 |
|---------|-------|
| 支付入口 | `paymentengine/controller/PayController` |
| 支付核心 | `paymentengine-service/service/pay/impl/PaymentCoreService` |
| 支付通道 | `paymentengine-service/service/resolver/` |
| 绑卡入口 | `paymentengine/controller/BindCardController` |
| 绑卡流程 | `paymentengine-service/service/process/impl/card/` |
| 解绑卡流程 | `paymentengine-service/service/process/impl/unbind/` |
| 一键绑卡 | `paymentengine/controller/OneClickBindCardController` |
| 签约 | `paymentengine/controller/SignContractController` |
| 充值 | `paymentengine/controller/DepositController` |
| 数据库表 | `paymentengine-repository/repository/master/` |
| 枚举定义 | `paymentengine-common/common/enums/` |
