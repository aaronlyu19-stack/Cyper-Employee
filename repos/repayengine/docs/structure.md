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
repayengine-parent
├── repayengine/              # 主服务启动模块（Controller + MQ Consumer + 配置）
├── repayengineapi/           # API 网关启动模块（对外 REST 接口）
├── repayengine-service/      # 核心业务逻辑层
├── repayengineapi-service/   # API 网关业务逻辑层
├── repayengine-repository/   # 数据访问层（MyBatis Mapper + Repository）
├── repayengineapi-repository/ # API 网关数据访问层
├── repayengine-domain/       # 领域模型（Bill、Context、PayTool）
├── repayengine-common/       # 公共模块（枚举、请求/响应、常量）
├── repayengine-client/       # 外部系统 Feign 客户端封装
├── repayengine-feignclient/  # 对外暴露的 Feign 接口定义
├── repayengine-rpc/          # RPC 服务层
└── repayengine-util/         # 工具类
```

### 模块职责

| 模块 | 职责 | 依赖关系 |
|------|------|---------|
| repayengine | 主服务入口：Controller、MQ Consumer、MQ Config、Spring Boot 启动 | repayengine-service |
| repayengineapi | API 网关入口：对外 REST Controller、Spring Boot 启动 | repayengineapi-service |
| repayengine-service | 核心业务逻辑：还款申请、试算、扣款、入账、事件处理、Job | repayengine-repository, repayengine-domain, repayengine-client, repayengine-common |
| repayengineapi-service | API 网关业务逻辑：BizFlow 编排、扣款执行、消息发送 | repayengineapi-repository, repayengine-common, repayengine-client |
| repayengine-repository | 数据访问层：MyBatis Mapper（Master/Slave/Slaver）、Repository 接口 | repayengine-domain |
| repayengineapi-repository | API 网关数据访问层 | 无 |
| repayengine-domain | 领域模型：Bill（DeductBill、RepaymentBill 等）、Context、PayTool | 无 |
| repayengine-common | 公共定义：枚举、请求/响应 DTO、错误码、配置常量 | 无 |
| repayengine-client | 外部 Feign 客户端封装：LoanCoreClient、PaymentClient 等 20+ 客户端 | repayengine-common |
| repayengine-feignclient | 对外暴露的 Feign 接口：RepayApplyApiFeignClient、RepayManageApiFeignClient 等 | repayengine-common |
| repayengine-rpc | RPC 服务：RepayRpc、RepayTrialRpc、RepayManageRpc | repayengine-service |
| repayengine-util | 工具类：加密工具（CryptoUtils）、ModelMapper 配置 | 无 |

---

## 包结构

### 标准分层

> 部门标准模块划分和包结构见 [标准工程结构](standards/project-structure.md)。以下仅列出本系统与标准的**差异**。

| 差异点 | 标准 | 本系统 | 原因 |
|--------|------|--------|------|
| 双应用架构 | 单一 Spring Boot 应用 | repayengine + repayengineapi 两个独立启动应用 | 核心服务与 API 网关职责分离，独立部署 |
| Service 包按业务域组织 | service/{业务}/ | service 下有 39+ 子包（repay、deduct、income、trial、refund 等） | 还款业务复杂，按业务域细分 |
| Repository 多套 Mapper | 单一 mapper 包 | mapper、slaveMapper、slaver.mapper、master.mapper 四套 | 读写分离 + Job 专用从库 |
| BizFlow 流程节点 | 无标准 | service/impl/ 下的 BizFlow P-node 实现（100+ 节点） | 使用 BizFlow 引擎编排业务流程 |

### 分层职责

> 各层的职责定义与禁止事项见 [技术架构 - 分层架构](technical-architecture.md#1-分层架构)

---

## 核心模块说明

### repayengine（主服务入口）

**职责**：Spring Boot 启动入口，REST Controller，MQ Consumer，MQ 配置

**关键类**：
- `Application` - Spring Boot 启动类
- `RepayApplyController` - 还款申请相关接口
- `RepayTrialController` - 还款试算接口
- `SoldRepayApplyController` - 售后还款接口
- `LightAssetSyncRepayController` - 轻资产同步还款接口
- `QueueConsumer` - MQ 消费者（扣款结果、资方回灌）

**对外接口**：
- `/repay/apply_submit` - 还款申请提交
- `/repay/apply_result` - 还款申请结果查询
- `/repay_trial/v2.0.0` - 还款试算

---

### repayengine-service（核心业务逻辑）

**职责**：还款业务全流程逻辑，包含 39+ 子包

**关键子包**：
- `repay/` - 还款核心服务（BizFlow 编排、试算模板、流程节点）
- `impl/repay/` - 还款申请提交核心实现
- `deduct/` - 扣款服务（扣款单拆分、扣款执行）
- `income/` - 入账服务
- `performer/` - 扣款执行器（按支付工具分：银行卡、微信、支付宝、优惠券等 14 种）
- `soldrepay/` - 售后还款业务
- `repaytrial/` - 还款试算服务
- `refund/` - 退款服务
- `rebate/` - 返现服务
- `clearing/` - 清算服务
- `job/` - 定时任务（数据归档、清理、事件处理）
- `configuration/` - 配置管理（@AppConf 配置 BO）
- `factory/` - BizFlow 流程节点工厂（RepayBizFlowProcessNodeBeanFactory，注册 100+ 节点 Bean）
- `route/` - 路由服务（灰度路由、决策路由）
- `event/` - 事件处理
- `hbase/` - HBase 数据归档

---

### repayengine-domain（领域模型）

**职责**：领域对象定义，不含业务逻辑

**关键类**：
- `bill/deduct/DeductBill` - 扣款单领域对象
- `bill/repayment/RepaymentBill` - 还款单领域对象
- `bill/repayment/RepaymentIncomeBill` - 入账单领域对象
- `bill/rebate/RebateBill` - 返现单领域对象
- `bill/refund/RefundBill` - 退款单领域对象
- `bill/trial/RepayTrialResult` - 试算结果
- `context/RepayApplyContext` - 还款申请上下文
- `context/RepayTrialContext` - 试算上下文
- `bo/paytool/IPayTool` - 支付工具接口及 13 种实现（DebitCardPayTool、WeChatPayTool 等）
- `bizflow/ProcessNode` - BizFlow 流程节点定义

---

### repayengine-client（外部系统客户端）

**职责**：封装所有外部系统 Feign 调用，提供统一的客户端接口

**关键类**：
- `LoanCoreClient` - 贷款核心客户端（订单/账单查询、分期锁定、入账）
- `PaymentClient` - 支付客户端（代扣、结果查询）
- `FeecalculatorClient` - 算费客户端（V1/V2/V3 试算）
- `CouponClient` / `CouponfrontClient` - 优惠券客户端
- `AccountingOperationClient` - 线下还款客户端
- `AccountClient` - 账户客户端（溢缴款）
- `FocusLoanCoreClient` - 备用贷款核心客户端
- `BankGateWayClient` - 银行网关客户端

---

## 依赖关系图

```mermaid
graph TB
    subgraph 入口层
        RE[repayengine<br/>主服务]
        API[repayengineapi<br/>API网关]
    end
    
    subgraph 业务层
        RS[repayengine-service<br/>核心业务逻辑]
        AS[repayengineapi-service<br/>API业务逻辑]
    end
    
    subgraph 基础层
        RR[repayengine-repository<br/>数据访问]
        AR[repayengineapi-repository<br/>API数据访问]
        RD[repayengine-domain<br/>领域模型]
        RC[repayengine-common<br/>公共模块]
        CL[repayengine-client<br/>外部客户端]
        RU[repayengine-util<br/>工具类]
    end
    
    subgraph 对外暴露
        FC[repayengine-feignclient<br/>Feign接口定义]
        RPC[repayengine-rpc<br/>RPC服务]
    end
    
    RE --> RS
    API --> AS
    RS --> RR
    RS --> RD
    RS --> CL
    RS --> RC
    AS --> AR
    AS --> RC
    AS --> CL
    RR --> RD
    CL --> RC
    FC --> RC
    RPC --> RS
```

---

## 代码组织原则

> 通用编码原则见 [编码规范](standards/coding.md)。以下仅列出本系统特有的组织规则。

- **双应用分离**：repayengine 负责内部业务处理和 MQ 消费，repayengineapi 负责对外 API 和扣款执行，两者共享 common/domain/client 模块
- **BizFlow 节点命名**：流程节点按 `P + 6位编码 + 可选版本后缀` 命名（如 P000000、P010002S3），通过 RepayBizFlowProcessNodeBeanFactory 统一注册为 Spring Bean
- **Mapper 四级分离**：mapper（主库读写）、slaveMapper（从库只读）、slaver.mapper（Job 从库）、master.mapper（Job 主库），按数据源路由
- **Performer 策略模式**：每种支付工具对应一个 Performer 实现（如 PaymentRepayPerformerImpl、WeChatRepayPerformerImpl），通过 PayToolsHandler 策略分发

---

## 相关文档

- [系统概览](overview.md) - 系统定位、核心能力
- [技术架构](technical-architecture.md) - 分层设计、技术选型
- [编码基线](coding-baseline.md) - 命名规范、代码风格