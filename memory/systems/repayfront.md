# repayfront - 还款前端（BFF层）

## 基本信息

- **仓库地址：** `git@gitlab.caijj.net:yanfayibu/server-trade/repayfront.git`
- **所属部门：** 研发一部（yanfayibu）
- **仓库路径：** `repos/repayfront/`
- **文件数：** ~350
- **最近更新：** 2026-04-24

## 定位

还款的BFF（Backend For Frontend）服务，用Java编写，负责还款页面的业务逻辑聚合、规则校验、灰度控制等。

> ⚠️ 这不是纯前端项目，而是Java编写的BFF服务。

---

## 一、模块总览

```
repayfront/            ← 主启动模块（Application + Controller + Consumer）
repayfront-service/    ← 核心业务服务（还款规则/校验/灰度/流程）
repayfront-audit/      ← 审核策略服务（还款审核/审核策略管理）
repayfront-common/     ← 公共组件（Req/Resp/Enum/Constant）
repayfront-feignclient/← Feign客户端接口
repayfront-util/       ← 工具类 + 中间件 + 配置 + 仓储
```

## 模块划分

| 模块 | 说明 |
|------|------|
| `repayfront` | 主启动模块 |
| `repayfront-service` | 核心业务服务 |
| `repayfront-audit` | 审核策略服务 |
| `repayfront-common` | 公共组件 |
| `repayfront-feignclient` | Feign客户端接口 |
| `repayfront-util` | 工具类+中间件 |

---

## 二、入口层

### 2.1 Controller
| 文件 | 说明 |
|------|------|
| `controller/RepayFrontController` | 还款前端入口 |
| `controller/RepayPolicyController` | 还款策略 |
| `controller/RepayAuditController` | 还款审核 |
| `controller/PreAuditPolicyController` | 预审核策略 |
| `controller/FeatureController` | 特征查询 |

### 2.2 Consumer（消息消费）
| 文件 | 说明 |
|------|------|
| `consumer/AuditPolicyUpdateConsumer` | 审核策略更新消费 |
| `consumer/RepayAuditSubmitConsumer` | 还款审核提交消费 |

---

## 三、核心业务层

### 3.1 还款服务（repayfront-service）
```
service/
├── IRepayOrderService              # 还款订单
├── IRepayRuleService               # 还款规则
├── IRepayToolService               # 还款工具
├── IRepayBizFlowService            # 还款业务流程
├── IClearRepayService              # 结清还款
├── impl/
│   ├── RepayOrderServiceImpl
│   ├── RepayRuleServiceImpl
│   ├── RepayToolServiceImpl
│   ├── MultiClearRepayService      # 多订单结清
│   ├── SingleClearRepayService     # 单订单结清
│   ├── graycheckmode/              # 灰度校验模式
│   ├── repayrulequery/             # 规则查询（在线重/轻资产、线下）
│   └── repayruleeval/              # 规则评估
```

### 3.2 还款校验（predicates）— ⚡ 核心
```
service/predicates/
├── check/                          # 基础校验（~8个）
├── clear/                          # 结清校验（~7个）
├── multi/                          # 多订单校验
├── single/                         # 单订单校验
├── status/                         # 状态校验（~15个）
├── RepayCheckValidate              # 还款校验
├── RepayConfigValidate             # 还款配置校验
├── RepayGrayValidate               # 还款灰度校验
├── OrderStatusValidate             # 订单状态校验
├── MultiRepayValidate              # 多订单还款校验
└── SingleRepayValidate             # 单订单还款校验
```

### 3.3 还款流程（process）
```
service/process/
├── ClearRepayCheckProcess          # 结清还款校验
├── MultiRepayCheckProcess          # 多订单还款校验
├── SingleRepayCheckProcess         # 单订单还款校验
├── OrderStatusCheckProcess         # 订单状态校验
├── RepayToolCheckP*Process         # 还款工具校验
├── RepayCheckStrategyP*Process     # 还款校验策略
├── RepayDarkCheckP*Process         # 还款暗期校验
└── SettleShowCheckP*Process        # 结清展示校验
```

### 3.4 审核策略（repayfront-audit）
```
audit/
├── service/
│   ├── IRepayAuditService          # 还款审核
│   ├── IPreAuditPolicyService      # 预审核策略
│   ├── IMgrAuditPolicyService      # 审核策略管理
│   ├── mgr/                        # 管理（builder/check/process）
│   ├── repay/                      # 还款审核
│   ├── policydefinition/           # 策略定义
│   └── middlewareproxy/            # 中间件代理（bizflow/bpm/repository/producer/tradelog）
├── dto/                            # 数据传输对象
├── constants/                      # 常量
└── util/                           # 工具类
```

---

## 四、领域模型层

### 4.1 BO
| 文件 | 说明 |
|------|------|
| `bo/RepayOrderBo` | 还款订单 |
| `bo/RepayRuleBo` | 还款规则 |
| `bo/RepayToolBo` | 还款工具 |
| `bo/RepayCheckStrategyRespBo` | 还款校验策略响应 |
| `bo/RepayLimitConf` | 还款限额配置 |
| `bo/StageOrderBo` / `StagePlanBo` | 期单/还款计划 |
| `bo/SettleShowContext` | 结清展示上下文 |
| `bo/DefaultDebitCardInfo` | 默认借记卡信息 |

### 4.2 数据库实体（repayfront-util/mysql）
| 表 | Mapper | 说明 |
|----|--------|------|
| `TAuditPolicy` | TAuditPolicyMapper | 审核策略 |
| `TAuditRecord` | TAuditRecordMapper | 审核记录 |
| `TBizMap` | TBizMapMapper | 业务映射 |
| `TBizMapChangeLog` | TBizMapChangeLogMapper | 业务映射变更日志 |
| `TPreAuditPolicy` | TPreAuditPolicyMapper | 预审核策略 |
| `TPreAuditRecord` | TPreAuditRecordMapper | 预审核记录 |

---

## 五、中间件层（repayfront-util）

### 5.1 中间件
```
middleware/
├── bizflow/                        # 业务流程
├── bpm/                            # BPM审批
├── distributedlock/                # 分布式锁
├── mq/                             # 消息队列
├── sequence/                       # 序列号
├── magic/                          # Magic查询
└── tradelog/                       # 交易日志
```

### 5.2 Feign 客户端
| 文件 | 说明 |
|------|------|
| `client/AccountBalanceClient` | 账户余额 |
| `client/CouponClient` | 优惠券 |
| `client/LoanClient` | 贷款 |
| `client/LoanCoreClient` | 贷款核心 |
| `client/PaymentClient` | 支付 |
| `client/FundWallQueryClient` | 资金墙 |
| `client/ChannelCoreConfigClient` | 渠道核心配置 |
| `client/RiskAccountEngineClient` | 风控账户引擎 |
| `client/FeatureHubClient` | FeatureHub |
| `client/delegate/CardEngineFeignDelegator` | 卡引擎 |
| `client/delegate/TradeOrderFeignDelegator` | 交易订单 |

### 5.3 Feign 接口（repayfront-feignclient）
| 文件 | 说明 |
|------|------|
| `RepayFrontFeignClient` | 还款前端 |
| `RepayAuditFeignClient` | 还款审核 |
| `PreAuditPolicyFeignClient` | 预审核策略 |
| `FeatureFeignClient` | 特征查询 |

---

## 六、仓储层（repayfront-util/repository）

```
repository/
├── auditpolicy/                    # 审核策略仓储
├── auditrecord/                    # 审核记录仓储
└── bizmap/                         # 业务映射仓储
```

---

## 七、公共组件

### 7.1 常量
```
common/constant/
├── BizFlowBizKeyConstant    # 业务流程Key
├── StagePlanStatusEnum      # 还款计划状态
├── SmartCommonSwitch        # 智能通用开关
└── SmartFunSwitchCode       # 智能功能开关码
```

### 7.2 枚举
```
common/enums/
├── EarlySettlePageType      # 提前结清页面类型
└── RepayGrayCheckMode       # 还款灰度校验模式
```

### 7.3 配置（repayfront-util/configuration）
| 文件 | 说明 |
|------|------|
| `Configs` | 通用配置 |
| `dto/DarkPeriodConfig` | 暗期配置 |
| `dto/GrayCheckModeConfig` | 灰度校验模式配置 |
| `dto/RepayRuleSwitchGrayConfig` | 还款规则切换灰度配置 |
| `dto/BpmConfig` | BPM配置 |

---

## 八、外部依赖关系图

```
repayfront
├── → repayengine        (通过RepayFrontFeignClient调用)
├── → paymentengine      (PaymentClient)
├── → loancore           (LoanClient, LoanCoreClient)
├── → fundwall           (FundWallQueryClient)
├── → coupon             (CouponClient)
├── → account            (AccountBalanceClient)
├── → cardengine         (CardEngineFeignDelegator)
├── → tradeorder         (TradeOrderFeignDelegator)
├── → risk               (RiskAccountEngineClient)
├── → channelcore        (ChannelCoreConfigClient)
├── → featurehub         (FeatureHubClient)
└── → loan-safety        (LoanSafetyRpc)
```

---

## 九、快速定位索引

| 要找什么 | 去哪里 |
|---------|-------|
| 还款入口 | `repayfront/controller/RepayFrontController` |
| 还款订单 | `repayfront-service/service/impl/RepayOrderServiceImpl` |
| 还款规则 | `repayfront-service/service/impl/RepayRuleServiceImpl` |
| 还款工具 | `repayfront-service/service/impl/RepayToolServiceImpl` |
| 还款校验 | `repayfront-service/service/predicates/` |
| 还款流程 | `repayfront-service/service/process/` |
| 审核策略 | `repayfront-audit/service/` |
| 灰度校验 | `repayfront-service/service/impl/graycheckmode/` |
| 数据库表 | `repayfront-util/mysql/` |
| 仓储 | `repayfront-util/repository/` |
| 中间件 | `repayfront-util/middleware/` |
| 外部调用 | `repayfront-service/client/` + `repayfront-util/client/` |
