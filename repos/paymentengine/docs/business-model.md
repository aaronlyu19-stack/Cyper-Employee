# 业务模型

> **维度 2.4**：领域模型、状态机、领域不变量
>
> **本文档职责**：描述领域实体、实体间关系（不含字段）、状态机、业务流程、领域事件、领域不变量（与实体状态直接相关的约束）
>
> **不在本文档范围**：表字段详情和数据字典 → `data-relationships.md`；技术实现模式 → `technical-architecture.md`；系统级业务规则 → `constraints.md`

---

## 核心领域模型

### 实体关系图

> 仅展示实体间关系，不含字段定义。完整表结构见 [数据关系](data-relationships.md)。

```mermaid
erDiagram
    CardTrans ||--o{ VerifyInfo : "触发验证"
    CardTrans ||--o{ ContractTrans : "触发协议生成"
    CardTrans ||--o{ CardFeature : "产生卡特征"
    PayTrade ||--o{ PayTransLog : "记录支付日志"
```

---

## 核心实体

### CardTrans（银行卡交易）

**定义**：银行卡绑定/解绑/默认卡设置等操作的交易记录，是系统最核心的实体。

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| bizSerial | String | 业务流水号（外部传入，幂等键） |
| transSerial | String | 交易流水号（内部生成） |
| uid | String | 用户标识 |
| transType | TransTypeEnum | 交易类型（BIND_CARD/UNBIND_CARD/DEFAULT_CARD/PARTNER_BIND_CARD） |
| transStatus | String | 交易状态 |
| transChannel | TransChannelEnum | 交易渠道（PAYMENT/VCODE/DOCKING） |
| sceneCode | SceneCodeEnum | 场景码 |
| cardId | String | 绑卡成功后的银行卡 ID |

**领域不变量**：
- bizSerial 全局唯一，同一 bizSerial 的请求必须返回相同结果（幂等）
- 已成功的交易不可再次确认
- ABORT 状态 + 特定 hbCode 才允许无码绑卡确认

**生命周期**：
- 创建：绑卡申请/解绑申请时创建
- 更新：绑卡确认/渠道回调时更新状态
- 终态：SUCCESS / FAILURE / ABORT

---

### VerifyInfo（验证信息）

**定义**：绑卡过程中的短信验证码等验证记录。

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| verifySerial | String | 验证流水号 |
| transSerial | String | 关联的交易流水号 |
| verifyType | String | 验证类型 |
| verifyStatus | VerifyStatusEnum | 验证状态 |
| verifyToken | String | 验证序列号（渠道返回） |

**领域不变量**：
- 验证信息与卡交易通过 transSerial 关联
- 每次绑卡申请可能产生新的验证信息

---

### ContractTrans（协议交易）

**定义**：绑卡协议/实名协议的生成记录。

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| transSerial | String | 业务流水号 |
| contractSerial | String | 协议流水号 |
| contractStatus | ContractStatusEnum | 协议状态 |
| blocked | Boolean | 是否阻塞流程 |

**领域不变量**：
- 协议生成可设为阻塞模式（blocked=true），此时主流程需等待协议生成完成
- 协议状态到达 SUCCESS 或 FAIL 后不再变更

---

### CardFeature（卡特征）

**定义**：银行卡维度的扩展属性，如默认卡标记、卡优先级等。

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| uid | String | 用户标识 |
| cardId | String | 银行卡 ID |
| featureKey | String | 特征键 |
| featureValue | String | 特征值 |
| featureLevel | Integer | 特征优先级 |

**领域不变量**：
- 同一 cardId + featureKey 组合唯一（UNIQUE KEY）
- featureLevel 用于卡排序，数值越大优先级越高

---

### PayTrade（支付交易）

**定义**：积分支付、余额支付等支付交易记录。

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| bizSerial | String | 业务流水号（外部传入） |
| payTradeNo | String | 提交编号（内部生成） |
| payBizType | String | 交易业务类型 |
| handleStatus | PayTradeHandleStatus | 处理状态 |
| amount | Integer | 交易金额（单位：分） |

**领域不变量**：
- bizSerial 和 payTradeNo 均全局唯一
- 金额单位为分

---

## 状态机

### CardTrans 交易状态流转

```mermaid
stateDiagram-v2
    [*] --> INIT: 创建交易记录
    INIT --> PROCESSING: 提交渠道
    PROCESSING --> SUCCESS: 渠道确认成功
    PROCESSING --> FAILURE: 渠道确认失败
    PROCESSING --> ABORT: 渠道返回中断
    ABORT --> SUCCESS: 无码绑卡确认成功
    ABORT --> FAILURE: 无码绑卡确认失败
    SUCCESS --> [*]
    FAILURE --> [*]
```

### 状态定义

| 状态 | 说明 | 是否终态 |
|------|------|---------|
| INIT | 初始状态，交易刚创建 | 否 |
| PROCESSING | 处理中，已提交渠道等待结果 | 否 |
| SUCCESS | 成功 | 是 |
| FAILURE | 失败 | 是 |
| ABORT | 中断，渠道返回需人工确认（如无码绑卡） | 否 |

### ContractTrans 协议状态流转

```mermaid
stateDiagram-v2
    [*] --> INIT: 创建协议记录
    INIT --> PRE_REAL_NAME: 需要实名
    INIT --> PROCESSING: 直接生成
    PRE_REAL_NAME --> REAL_NAME_FAIL: 实名失败
    PRE_REAL_NAME --> PROCESSING: 实名通过
    PROCESSING --> SUCCESS: 协议生成成功
    PROCESSING --> FAIL: 协议生成失败
    SUCCESS --> [*]
    FAIL --> [*]
    REAL_NAME_FAIL --> [*]
```

### PayTrade 支付状态流转

```mermaid
stateDiagram-v2
    [*] --> INIT: 创建支付交易
    INIT --> PROCESSING: 提交支付
    INIT --> INIT_ABORT: 作废
    PROCESSING --> SUCCESS: 支付成功
    PROCESSING --> PART_SUCCESS: 部分成功
    PROCESSING --> FAILURE: 支付失败
    SUCCESS --> [*]
    FAILURE --> [*]
    PART_SUCCESS --> [*]
    INIT_ABORT --> [*]
```

---

## 业务流程

### 绑卡流程（核心流程）

> 详见 [current/绑卡.md](current/绑卡.md)

```mermaid
flowchart TD
    Start([调用方发起]) --> Route{绑卡方式}
    Route -->|标准绑卡| Try[tryBindCard<br/>绑卡申请]
    Route -->|一键绑卡| OneApply[submitApply<br/>一键绑卡申请]
    Route -->|静默绑卡| NoCode[noCodeBindCard<br/>静默绑卡]
    
    Try --> FlowCheck1{新老流程判断}
    FlowCheck1 -->|新| BizTrigger1[BizSystemTriggerService]
    FlowCheck1 -->|老| BizFlow1[BizFlowClient]
    BizTrigger1 --> WaitSMS([等待验证码])
    BizFlow1 --> WaitSMS
    
    WaitSMS --> Confirm[confirmBindCard<br/>绑卡确认]
    Confirm --> FlowCheck2{新老流程判断}
    FlowCheck2 -->|新| BizTrigger2[BizSystemTriggerService]
    FlowCheck2 -->|老| BizFlow2[BizFlowClient]
    BizTrigger2 --> Result{结果}
    BizFlow2 --> Result
    
    Result -->|成功| Success[返回 cardId]
    Result -->|ABORT| NoCodeConfirm[confirmNoCodeBindCard<br/>无码确认]
    
    OneApply --> OneFlow[业务流编排]
    OneFlow --> OneResult[queryResult<br/>结果查询]
    
    NoCode --> NoCodeFlow[BizSystemTriggerService]
    NoCodeFlow --> NoCodeSuccess[返回 cardId]
    NoCodeConfirm --> NoCodeSuccess
```

### 解绑卡流程

> 详见 [current/解绑卡.md](current/解绑卡.md)

### 溢缴款提现流程

> 详见 [current/溢缴款.md](current/溢缴款.md)

---

## 领域事件

| 事件 | 触发时机 | 携带数据 | 订阅方 |
|------|---------|---------|--------|
| 支付通知 | hbloandeal 发送支付结果 | 支付结果消息 | PaymentEngineConsumer.receivePayNotify |
| 绑卡结果通知 | fundcore 发送绑卡变更 | ValidationLogDto | PaymentEngineConsumer.receiveBindCardResult |
| 卡 BIN 查询结果 | 卡 BIN 查询完成 | 查询结果 | paymentengine.exchange.cardbin.result 广播 |
| 默认卡设置结果 | 默认卡设置完成 | 设置结果 | paymentengine.exchange.bind.defaultCard 广播 |

---

## 相关文档

- [系统概览](overview.md) - 核心能力、业务范围
- [技术架构](technical-architecture.md) - 事件驱动架构
- [数据关系](data-relationships.md) - 完整表结构、字段定义、数据字典
