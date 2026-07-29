# 系统结构

> **维度 2.2**：模块划分、包结构、代码组织
>
> **本文档职责**：描述"代码在哪"——模块目录、包层级、依赖关系
>
> **不在本文档范围**：架构模式和调用链 → `technical-architecture.md`；编码规范 → `coding-baseline.md`

---

## 模块划分

### 整体架构

```
payment
├── payment                # 主 Web 应用模块（SpringBoot 入口）
├── payment-mgr            # 管理后台 API
├── payment-service        # 业务服务实现
├── payment-client         # 外部系统调用封装（Feign/Retrofit）
├── payment-repository     # 数据访问层（MyBatis）
├── payment-domain         # 领域模型/实体
├── payment-feignclient    # 对外 Feign 接口定义（供其他系统调用）
├── payment-common         # 公共组件（BO、配置、常量）
├── payment-innercommon    # 内部公共模块
└── payment-util           # 工具类
```

### 模块职责

| 模块 | 职责 | 依赖关系 |
|------|------|---------|
| payment | SpringBoot 主应用，Controller 层，Job 定时任务，MQ Consumer | → payment-service, payment-client, payment-repository, payment-common |
| payment-mgr | 管理后台独立应用（账户管理、交易查询） | → payment-repository, payment-common |
| payment-service | 核心业务逻辑：代扣、代付、签约、退款、渠道路由 | → payment-client, payment-repository, payment-domain, payment-common |
| payment-client | 外部系统调用封装：支付网关、卡服务、决策流、OSS | → payment-common |
| payment-repository | 数据访问层，MyBatis Mapper + DTO | → payment-domain |
| payment-domain | 领域模型，实体定义 | 无 |
| payment-feignclient | 对外 Feign 接口（PaymentFeignClient 等），供上游系统调用 | → payment-common |
| payment-common | 公共 BO、配置类（PaymentConfigs）、常量、枚举 | 无 |
| payment-innercommon | 内部公共模块 | → payment-common |
| payment-util | 工具类 | 无 |

---

## 包结构

### 标准分层

> 部门标准模块划分和包结构见 [标准工程结构](standards/project-structure.md)。以下仅列出本系统与标准的**差异**。

| 差异点 | 标准 | 本系统 | 原因 |
|--------|------|--------|------|
| 数据访问层命名 | dal | payment-repository | 历史遗留，系统较早期建设 |
| 外部调用封装 | infrastructure | payment-client | 统一封装 Feign/Retrofit 外部调用 |
| Controller 子包 | 无 | biz/fetchresult/mgr/obsolete | 按业务域和生命周期分包（obsolete 为待下线接口） |
| 渠道实现 | 无 | service/paychannel/{渠道名}/ | 每个三方支付渠道独立子包 |

### 主模块包结构（payment）

```
cn.caijiajia.payment
├── annotaion/              # 自定义注解
├── bo/                     # 业务对象
├── client/                 # 内部客户端调用
├── consumer/               # MQ 消费者
├── controller/
│   ├── biz/                # 业务接口（绑卡、APP支付、信用卡还款）
│   ├── fetchresult/        # 结果抓取接口
│   ├── mgr/                # 管理接口（商户号、支付策略、业务码配置）
│   └── obsolete/           # 待下线接口
├── form/                   # 请求表单/DTO
├── global/                 # 全局组件（拦截器、异常处理）
├── job/                    # 定时任务
├── service/
│   ├── account/            # 账户服务
│   ├── common/             # 通用服务（决策流、事件、通知、MQ Producer）
│   ├── manage/             # 管理服务（支付配置）
│   ├── merchpay/           # 商户支付（代付）
│   ├── refund/             # 退款服务
│   ├── synctransresult/    # 交易结果同步
│   ├── userpay/            # 用户支付（代扣）
│   └── repository/         # Repository 实现
├── util/                   # 工具类
└── vo/                     # 视图对象
```

### 服务层包结构（payment-service）

```
cn.caijiajia.payment.service
├── account/                # 账户管理服务
├── common/
│   ├── bizflow/            # 决策流调用
│   ├── event/              # 事件处理
│   ├── notify/             # 通知服务
│   └── producer/           # MQ 消息生产
├── manage/
│   └── payconfig/          # 支付配置管理
├── merchpay/
│   ├── impl/               # 代付实现
│   └── process/            # 代付流程
├── refund/
│   └── impl/               # 退款实现
├── signcontract/           # 签约服务
├── userpay/
│   ├── impl/               # 代扣实现
│   └── process/            # 代扣流程
├── paychannel/
│   ├── yqb/                # 壹钱包渠道
│   ├── yee/                # 易宝渠道
│   └── ...                 # 其他渠道
├── validation/             # 验证服务
└── withdraw/               # 提现服务
```

### 分层职责

> 各层的职责定义与禁止事项见 [技术架构 - 分层架构](technical-architecture.md#1-分层架构)

---

## 核心模块说明

### payment（主应用）

**职责**：SpringBoot 应用入口，提供所有对外 REST API，包含定时任务和 MQ 消费者。

**关键类**：
- `PaymentController` - 支付核心接口（代扣、代付、退款）
- `AccountController` - 账户管理接口
- `CallbackController` - 支付回调处理
- `ValidationController` - 绑卡/验卡接口
- `ThirdAppPayController` - APP 支付（微信/支付宝）
- `MerchantConfigController` - 商户号配置管理
- `SyncLogController` - 交易日志同步
- `CbsController` - CBS 银行服务接口

**对外接口**：
- `PaymentFeignClient` - 支付核心 Feign 接口
- `ValidationFeignClient` - 绑卡验卡 Feign 接口
- `ThirdAppPayFeignClient` - APP 支付 Feign 接口

---

### payment-service（业务服务）

**职责**：核心业务逻辑实现，包含各支付渠道的适配和支付流程编排。

**关键类**：
- `userpay/` - 用户支付（代扣）流程处理器
- `merchpay/` - 商户支付（代付）流程处理器
- `signcontract/` - 签约服务
- `refund/` - 退款服务
- `paychannel/` - 各三方支付渠道适配实现

---

### payment-client（外部调用）

**职责**：封装所有外部系统调用（Feign、Retrofit）。

**关键类**：
- `feign/paygw/` - 支付网关调用
- `feign/dataphin/` - DataPhin 数据服务
- `feign/filegw/` - 文件网关
- `feign/oss/` - 对象存储
- `feign/personas/` - 用户画像

---

### payment-repository（数据访问）

**职责**：MyBatis 数据访问层，DTO 定义。

**关键类**：
- `dto/PaymentTransXdPo` - 订单表 PO（小贷分片）
- `dto/TransLogXdPo` - 交易流水 PO
- `dto/TransShareLogXdPo` - 分账日志 PO
- `dto/PaymentContractInfo` - 签约信息 PO
- `dto/CbsCnapsInfo` - CBS 联行号信息

---

## 依赖关系图

```mermaid
graph TB
    subgraph 应用层
        payment[payment 主应用]
        payment-mgr[payment-mgr 管理后台]
    end
    
    subgraph 业务层
        payment-service[payment-service 业务服务]
    end
    
    subgraph 基础设施层
        payment-client[payment-client 外部调用]
        payment-repository[payment-repository 数据访问]
    end
    
    subgraph 公共层
        payment-domain[payment-domain 领域模型]
        payment-common[payment-common 公共组件]
        payment-innercommon[payment-innercommon 内部公共]
        payment-util[payment-util 工具类]
    end
    
    subgraph 接口层
        payment-feignclient[payment-feignclient 对外接口]
    end
    
    payment --> payment-service
    payment --> payment-client
    payment --> payment-repository
    payment-mgr --> payment-repository
    payment-service --> payment-client
    payment-service --> payment-repository
    payment-service --> payment-domain
    payment-repository --> payment-domain
    payment-client --> payment-common
    payment-service --> payment-common
    payment --> payment-common
    payment-feignclient --> payment-common
```

---

## 代码组织原则

> 通用编码原则见 [编码规范](standards/coding.md)。以下仅列出本系统特有的组织规则。

- **渠道隔离**：每个三方支付渠道在 `payment-service/paychannel/` 下有独立子包，渠道间逻辑互不影响
- **待下线标识**：`controller/obsolete/` 包下的接口为待下线接口，新业务不应调用
- **多主体分片**：通过 `merchPayMulEntityDataShardingTableService` 支持小贷/还呗等多主体数据路由

---

## 相关文档

- [系统概览](overview.md) - 系统定位、核心能力
- [技术架构](technical-architecture.md) - 分层设计、技术选型
- [编码基线](coding-baseline.md) - 命名规范、代码风格
