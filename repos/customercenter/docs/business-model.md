# 业务模型

> **维度 2.4**：领域模型、状态机、领域不变量
>
> **本文档职责**：描述领域实体、实体间关系（不含字段）、状态机、业务流程、领域事件、领域不变量（与实体状态直接相关的约束）
>
> **不在本文档范围**：表字段详情和数据字典 → `data-relationships.md`；技术实现模式 → `technical-architecture.md`；系统级业务规则（金额上限、频次限制等） → `constraints.md`

---

## 核心领域模型

### 实体关系图

> 仅展示实体间关系，不含字段定义。完整表结构见 [数据关系](data-relationships.md)。

```mermaid
erDiagram
    CustomerMainInfo ||--o{ CustomerChannelInfo : "多渠道"
    CustomerMainInfo ||--o{ CustomerContactInfo : "多联系人"
    CustomerMainInfo ||--o{ CustomerMobileInfo : "多手机号"
    CustomerMainInfo ||--o{ CustomerAddressInfo : "多地址"
    CustomerMainInfo ||--o| CustomerWorkInfo : "工作信息"
    CustomerMainInfo ||--o| CustomerEducationInfo : "教育信息"
    CustomerMainInfo ||--o{ CustomerCompanyInfo : "名下公司"
    CustomerMainInfo ||--o{ CustomerHouseInfo : "名下房产"
    CustomerMainInfo ||--o| CustomerHousingFundInfo : "公积金"
    CustomerMainInfo ||--o{ CustomerVehicleInfo : "名下车辆"
    CustomerMainInfo ||--o| CustomerHash : "哈希反查"
    CustomerMainInfo ||--o{ CustomerChangeLog : "变更日志"
    CustomerMainInfo ||--o{ CustomerSupplementInfo : "补件信息"
    CustomerMainInfo ||--o{ CustomerAddressParseInfo : "地址解析"
    CustomerMainInfo ||--o{ CustomerSnapshot : "快照"
    CustomerMainInfo ||--o{ Card : "绑定银行卡"
    CustomerMainInfo ||--o{ CustomerContactCollection : "号码服务"
    Card ||--o{ CardChannel : "多渠道绑定"
    Card ||--o{ CardBindRelation : "资方绑定"
    Card ||--o{ CardBusiness : "业务类型"
    Card ||--o{ CardChangeLog : "操作记录"
    Card ||--o{ CardSignContractLog : "合同记录"
    Card ||--o| CardBackup : "注销备份"
    CardBin ||--o{ Card : "卡BIN识别"
```

---

## 核心实体

### 客户主信息（CustomerMainInfo）

**定义**：信贷客户主数据实体，记录客户的核心身份信息和状态。客户通过实名认证后从用户升级为客户。

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| uid | String | 用户唯一标识（业务主键） |
| customerNo | String | 客户编号 |
| name | String | 客户姓名 |
| certificateNo | String | 证件号码（加密存储） |
| certificateType | Integer | 证件类型（1-身份证、2-护照） |
| status | String | 客户状态（ACTIVE/CLOSED/BLOCKED） |

**领域不变量**：
- 同一证件号 + 证件类型只能创建一个客户
- 已注销（CLOSED）状态的客户不可执行业务操作
- 已冻结（BLOCKED）状态的客户不可执行写操作
- 客户创建必须经过两阶段流程（preCreate → create）

**生命周期**：
- 创建：用户进件时预创建（preCreate），授信通过后正式创建（create）
- 更新：申请/补件/贷中等场景触发信息更新
- 注销：客户主动销户或运营操作，需通过 8 系统并发校验

---

### 银行卡（Card）

**定义**：客户绑定的银行卡信息，包括卡号、开户行、卡类型等。一个客户可绑定多张银行卡。

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| uid | String | 关联客户 uid |
| cardNo | String | 银行卡号（加密存储） |
| cardType | String | 卡类型（CREDIT/DEBIT） |
| bankCode | String | 银行编码 |
| isDefault | Boolean | 是否默认卡 |

**领域不变量**：
- 同一 uid + cardNo 不可重复绑定（已存在则追加渠道）
- 每个 uid 在同一渠道下只能有一张默认卡
- 解绑卡后数据移至 card_backup 表，不物理删除
- 绑卡操作需获取分布式锁 `CARD_LOCK:{uid}{cardNo}`

---

### 联系人（CustomerContactInfo）

**定义**：客户的紧急/亲密联系人信息，按顺位（contactOrder）排序管理。

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| uid | String | 关联客户 uid |
| contactName | String | 联系人姓名 |
| contactMobile | String | 联系人手机号 |
| contactRelation | String | 关系（本人/父母/配偶/朋友等） |
| contactOrder | Integer | 顺位编号 |

**领域不变量**：
- 联系人按 contactOrder 管理优先级
- 同手机号不同顺位以新提交为准（顺位覆盖策略）
- 联系人变更后异步双写到号码服务表

---

### 号码服务（CustomerContactCollection）

**定义**：客户联系方式采集数据，存储在 ShardingSphere 分片表中，主要由贷后系统写入。

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| uid | String | 关联客户 uid（分片键） |
| phoneNo | String | 号码 |
| phoneType | String | 号码类型 |
| sourceScene | String | 来源场景 |

**领域不变量**：
- 按 uid 哈希分 16 张物理表
- 号码变更通过 MD5 对比检测，避免重复写入
- 查询受 `contact_permission` 权限控制

---

## 状态机

### 客户状态流转

```mermaid
stateDiagram-v2
    [*] --> ACTIVE: 预创建/创建（preCreate + create）
    ACTIVE --> BLOCKED: 运营冻结
    BLOCKED --> ACTIVE: 运营解冻
    ACTIVE --> CLOSED: 注销（通过多系统校验）
    BLOCKED --> CLOSED: 注销（通过多系统校验）
    CLOSED --> [*]: 终态
```

### 状态定义

| 状态 | 值 | 说明 | 是否终态 |
|------|------|------|---------|
| ACTIVE | ACTIVE | 激活状态，可执行所有业务操作 | 否 |
| BLOCKED | BLOCKED | 冻结状态，禁止写操作 | 否 |
| CLOSED | CLOSED | 已注销，所有绑卡信息清除 | 是 |

### 状态流转规则

**ACTIVE → CLOSED**：
- 前置条件：8 个外部系统并发校验全部通过（无未结清贷款、无未退款、无活跃会员等）
- 触发事件：`CustomerOperationController.closeCustomer`
- 后置操作：删除银行卡数据、更新客户状态、发送注销 MQ 通知

---

## 业务流程

### 客户创建流程（两阶段）

> 详见 [current/客户信息管理.md](current/客户信息管理.md)

```mermaid
flowchart TD
    Start([进件申请]) --> PreCreate[preCreate 预创建]
    PreCreate --> CheckExist{证件号是否已存在?}
    CheckExist -->|是| ReturnExist[返回已有客户信息]
    CheckExist -->|否| SavePre[保存预创建客户<br/>生成 customerNo]
    SavePre --> Create[create 正式创建]
    Create --> Lock[获取分布式锁<br/>uid锁 + 证件号锁]
    Lock --> RealName[实名认证绑定]
    RealName --> FillInfo[填充信息<br/>LBS/渠道/联系人等]
    FillInfo --> SaveHash[保存哈希信息]
    SaveHash --> SendMQ[发送 MQ 事件<br/>CREATE]
    SendMQ --> End([创建完成])
```

### 客户注销流程

> 详见 [current/客户注销管理.md](current/客户注销管理.md)

```mermaid
flowchart TD
    Start([注销请求]) --> Check[checkCloseCustomer 校验]
    Check --> Parallel{CompletableFuture<br/>并发校验}
    Parallel --> C1[贷款检查]
    Parallel --> C2[运营工单检查]
    Parallel --> C3[轻资产检查]
    Parallel --> C4[退款检查]
    Parallel --> C5[未入账借款检查]
    Parallel --> C6[溢缴款检查]
    Parallel --> C7[会员权益检查]
    Parallel --> C8[风险审核检查]
    C1 & C2 & C3 & C4 & C5 & C6 & C7 & C8 --> Merge{全部通过?}
    Merge -->|否| Reject[返回不可注销原因]
    Merge -->|是| Close[closeCustomer 执行注销]
    Close --> DeleteCard[删除银行卡]
    Close --> UpdateStatus[更新状态为 CLOSED]
    Close --> NotifyMQ[发送注销 MQ]
    DeleteCard & UpdateStatus & NotifyMQ --> End([注销完成])
```

### 绑卡流程

> 详见 [current/绑定新卡.md](current/绑定新卡.md)

```mermaid
flowchart TD
    Start([绑卡请求]) --> Validate[参数校验]
    Validate --> Lock[获取分布式锁<br/>CARD_LOCK:uid+cardNo]
    Lock --> CheckBin[CardBin 识别]
    CheckBin --> CheckExist{卡号是否已存在?}
    CheckExist -->|是| AddChannel[追加绑定渠道<br/>更新卡信息]
    CheckExist -->|否| InsertCard[新增卡记录<br/>保存联系人号码]
    AddChannel --> SendMQ[发送绑卡 MQ]
    InsertCard --> SendMQ
    SendMQ --> End([绑卡完成])
```

---

## 领域事件

| 事件 | Exchange | 触发时机 | 事件类型 |
|------|----------|---------|---------|
| 客户创建 | `customer.exchange.userInfoUpdate` | preCreate/create 完成后 | CREATE |
| 重申进件 | `customer.exchange.userInfoUpdate` | 重新申请时 | REAPPLY |
| 实名认证 | `customer.exchange.userInfoUpdate` | 实名绑定完成后 | REALNAME |
| 信息变更 | `customer.exchange.userInfoUpdate` | updateCommonInfo 后 | CHANGE_INFO |
| 证件更新 | `customer.exchange.userInfoUpdate` | updateCertificate 后 | CHANGE_CERTIFICATE |
| 联系人变更 | `customer.exchange.contactCollection` | 联系人新增/更新后 | SAVE/DELETE |
| 卡渠道变更 | `customer.exchange.cardAddBindChannel` | 绑卡/解绑渠道后 | - |
| 绑卡消息 | `customer.exchange.bindAndPreBindCard` | 新卡绑定后 | - |
| 卡事件 | `customer.exchange.cardEvent` | 卡状态变更后 | - |
| 注销通知 | `xdcustomer.exchange.closeAction` | 客户注销后 | - |

---

## 相关文档

- [系统概览](overview.md) - 核心能力、业务范围
- [技术架构](technical-architecture.md) - 事件驱动架构
- [数据关系](data-relationships.md) - 完整表结构、字段定义、数据字典
