# APP支付

## 功能说明

APP支付功能主要用于处理移动应用端的支付签约和代扣相关操作，包括获取APP支付参数（绑卡参数）和查询用户签约信息等功能。该功能主要服务于用户在APP端完成银行卡绑定、签约授权等业务场景。

主要包含两类接口：
1. **获取APP支付参数 (getAppSignParams)**：获取绑卡申请的交易参数，包括签约地址、请求参数等
2. **查询用户签约信息 (querySignContractInfo)**：查询用户在指定银行卡下的渠道签约记录

## 包含接口

### 1. 获取APP支付参数 (getAppSignParams)

#### 入口接口
- URL: `POST /card/bind/getAppSignParams`
- Controller: ValidationController.getAppSignParams
- 关键代码位置: `/Users/gengzhuozhuo/Documents/workspace/work/AI/dept-yibu/coding_repos/payment/payment/src/main/java/cn/caijiajia/payment/controller/biz/ValidationController.java:261-264`

#### 请求参数

| 字段名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| bindType | SignCardTypeEnum | 是 | 绑卡类型，如DEBIT_ONE_CLICK(借记卡一键绑卡) |
| payChannel | PayChannelEnum | 是 | 支付渠道，如BAIDUFULLCARDPAY |
| bizSerial | String | 是 | 业务流水号 |
| uid | String | 是 | 用户UID |
| userName | String | 是 | 用户真实姓名 |
| certificateType | CertificateType | 是 | 证件类型，如ID_CARD |
| certificateNo | String | 是 | 身份证号 |
| bankMobile | String | 否 | 银行预留手机号 |
| bankCode | String | 是 | 发卡行code，如4002 |
| cardType | CardTypeEnum | 是 | 卡类型：CREDIT(信用卡)、DEBIT(借记卡) |
| pageUrl | String | 是 | 前台返回地址 |
| reqExtInfo | Map<String, Object> | 否 | 扩展域 |

#### 返回值

**BindCardParamsResp**

| 字段名 | 类型 | 说明 |
|-------|------|------|
| hbCode | Integer | 标准code，如106030001表示成功 |
| message | String | 提示信息 |
| merchSerial | String | 和渠道方的交易流水号 |
| submitStatus | String | 提交状态：SUCCESS/FAIL |
| bankUrl | String | 签约渠道申请地址 |
| bankParams | String | 一键绑卡申请地址参数 |
| resExtInfo | Map<String, Object> | 响应扩展域 |

#### 业务流程

```mermaid
flowchart TD
    Start[接收请求] --> Validate[参数校验]
    Validate --> CheckSupport{检查绑卡类型和支付渠道是否支持}
    CheckSupport -->|不支持| Error[返回错误]
    CheckSupport -->|支持| BuildInput[构建BindCardParamsInputBo]
    BuildInput --> FactoryGet[工厂模式获取对应绑卡服务]
    FactoryGet --> GetParams[调用getAppSignParams获取参数]
    GetParams --> DictMap[通过字典映射hbCode]
    DictMap --> SaveDB[保存申请结果到DB]
    SaveDB --> BuildResp[构建响应结果]
    BuildResp --> Return[返回结果]
```

#### 核心业务逻辑

1. **参数校验**：校验绑卡类型(bindType)和支付渠道(payChannel)是否被支持
2. **工厂模式获取服务**：通过BindCardServiceFactory获取对应绑卡类型的服务实现
3. **获取绑卡参数**：调用具体绑卡服务的getAppSignParams方法获取渠道方的签约参数
4. **字典映射**：根据绑卡类型和支付渠道，通过字典服务映射hbCode
5. **数据持久化**：将申请结果保存到payment_trans表
6. **结果包装**：将bo转换为响应对象返回

#### 关键校验规则

1. bindType不能为空，且必须是支持的绑卡类型
2. payChannel不能为空，且必须是支持的支付渠道
3. bizSerial、uid、userName、certificateNo、bankCode、cardType、pageUrl均为必填项

---

### 2. 查询用户签约信息 (querySignContractInfo)

#### 入口接口
- URL: `POST /querySignContractInfo`
- Controller: ValidationController.querySignContractInfo
- 关键代码位置: `/Users/gengzhuozhuo/Documents/workspace/work/AI/dept-yibu/coding_repos/payment/payment/src/main/java/cn/caijiajia/payment/controller/biz/ValidationController.java:177-207`

#### 请求参数

| 字段名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| uid | String | 是 | 用户UID |
| cardNo | String | 是 | 银行卡号（推荐使用cardId） |
| cardId | String | 否 | 银行卡ID（querySignContractInfo接口推荐使用） |

#### 返回值

**ChannelContractInfoResp**

| 字段名 | 类型 | 说明 |
|-------|------|------|
| uid | String | 用户UID |
| contractInfoList | List<ContractInfo> | 签约信息列表 |

**ContractInfo 结构：**

| 字段名 | 类型 | 说明 |
|-------|------|------|
| cardNo | String | 银行卡号 |
| thirdPartyChannel | String | 支付渠道编码 |
| thirdPartyContractChannel | String | 签约渠道编码（映射后的渠道） |
| signAt | Date | 签约时间（对应payment表update_at） |
| contractNo | String | 协议号 |

#### 业务流程

```mermaid
flowchart TD
    Start[接收请求] --> Validate[参数校验: uid和cardNo必填]
    Validate --> BuildInput[构建QuerySignContractInfoInput]
    BuildInput --> QueryService[调用signContractService.list查询]
    QueryService --> CheckEmpty{结果是否为空}
    CheckEmpty -->|是| ReturnEmpty[返回空对象]
    CheckEmpty -->|否| MapChannel[映射签约渠道]
    MapChannel --> BuildResp[构建ChannelContractInfoResp]
    BuildResp --> Return[返回结果]
```

#### 核心业务逻辑

1. **参数校验**：校验uid和cardNo不能为空
2. **构建查询条件**：使用QuerySignContractInfoInput.builder构建查询条件，只查询SUCCESS状态的签约记录
3. **查询签约记录**：调用ISignContractService.list方法查询用户的签约记录
4. **渠道映射**：通过mapContractChannel方法将ThirdPartyChannel映射为PayChannelEnum
5. **结果封装**：将查询结果转换为ChannelContractInfoResp.ContractInfo列表

#### 关键校验规则

1. uid不能为空
2. cardNo不能为空（querySignContractInfo接口推荐使用cardId）
3. 只返回签约状态为SUCCESS的记录

---

### 3. 查询渠道签约状态 (queryChannelContractStatus)

#### 入口接口
- URL: `POST /queryChannelContractStatus`
- Controller: ValidationController.queryChannelContractStatus
- 关键代码位置: `/Users/gengzhuozhuo/Documents/workspace/work/AI/dept-yibu/coding_repos/payment/payment/src/main/java/cn/caijiajia/payment/controller/biz/ValidationController.java:224-228`
- **注意**：此接口只返回和hb的签约状态

#### 请求参数

| 字段名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| uid | String | 是 | 用户UID |
| cardNo | String | 是 | 银行卡号 |
| cardId | String | 否 | 银行卡ID |

#### 返回值

**QueryChannelContractStatusResp**

| 字段名 | 类型 | 说明 |
|-------|------|------|
| channelSignContractStatusList | List<ChannelSignContractStatus> | 渠道签约状态列表 |

**ChannelSignContractStatus 结构：**

| 字段名 | 类型 | 说明 |
|-------|------|------|
| channel | String | 渠道code |
| status | boolean | 验证状态：true-已签约，false-未签约 |

#### 业务流程

```mermaid
flowchart TD
    Start[接收请求] --> SetUid[设置uid到ThreadLocal]
    SetUid --> ServiceCall[调用ValidationService.queryChannelContractStatus]
    ServiceCall --> QuerySign[查询签约成功记录]
    QuerySign --> CardBin[查询卡bin信息]
    CardBin --> Router[渠道路由选择签约渠道]
    Router --> BuildStatus[构建渠道签约状态列表]
    BuildStatus --> Return[返回结果]
```

#### 核心业务逻辑

1. **设置上下文**：将uid设置到ParameterThreadLocal
2. **查询签约记录**：根据开关判断是否从sign_contract表或payment_trans表查询签约成功记录
3. **获取卡信息**：调用bankInfoService.getCardInfo获取卡bin信息
4. **渠道路由**：调用channelService.chooseContractValidationChannel选择合适的签约渠道
5. **状态判断**：遍历路由出的渠道，判断是否已签约成功
6. **重新签约判断**：如果协议需要重新签约(needReSignFlag为true)，则状态设为未签约

---

## 数据模型

### 涉及的数据库表

| 表名 | 说明 |
|------|------|
| payment_trans | 支付交易主表，存储签约、支付等交易记录 |
| sign_contract | 签约记录表（灰度开关开启时使用） |

**payment_trans 主要字段：**

| 字段名 | 类型 | 说明 |
|-------|------|------|
| order_no | VARCHAR | 交易订单号 |
| uid | VARCHAR | 用户ID |
| card_no | VARCHAR | 银行卡号 |
| card_type | VARCHAR | 卡类型：CREDIT/DEBIT |
| third_party_channel | VARCHAR | 第三方支付渠道 |
| third_party_merch_id | VARCHAR | 商户号 |
| result | VARCHAR | 交易结果：SUCCESS/FAILED/UNKNOWN/INIT |
| trans_type | VARCHAR | 交易类型：SIGN_CONTRACT/VALIDATION_CARD等 |
| extend | JSON | 扩展字段，包含签约信息、协议号等 |
| created_at | TIMESTAMP | 创建时间 |
| updated_at | TIMESTAMP | 更新时间 |

**sign_contract 主要字段：**

| 字段名 | 类型 | 说明 |
|-------|------|------|
| uid | VARCHAR | 用户ID |
| card_no | VARCHAR | 银行卡号 |
| contract_no | VARCHAR | 协议号 |
| third_party_channel | VARCHAR | 第三方支付渠道 |
| status | VARCHAR | 签约状态：SUCCESS/FAILED |
| need_re_sign_flag | BOOLEAN | 是否需要重新签约 |
| created_at | TIMESTAMP | 创建时间 |
| updated_at | TIMESTAMP | 更新时间 |

---

## 外部依赖

### RPC 调用

| 依赖服务 | 调用方式 | 用途 |
|----------|----------|------|
| BindCardServiceFactory | 本地工厂 | 获取对应绑卡类型的服务实现 |
| ISignContractService | 本地Service | 查询用户签约记录 |
| IDictService | 本地Service | 字典服务，用于hbCode映射 |
| IPaymentTransService | 本地Service | 支付交易服务，用于数据持久化 |
| ChannelService | 本地Service | 渠道服务，处理渠道路由和验证 |
| BankInfoService | 本地Service | 银行卡信息查询服务 |

### 主要 Service 依赖

| Service | 用途 |
|---------|------|
| BindCardFacadeService | 绑卡门面服务，统一处理绑卡相关业务 |
| ValidationService | 验卡服务，处理验卡和签约状态查询 |
| SignContractService | 签约服务，处理签约记录的查询和保存 |
| ChannelService | 渠道服务，处理渠道路由和验证 |

### 配置依赖

| 配置项 | 说明 |
|--------|------|
| SIGN_CONTRACT_SEARCH_SUCCESS_SIGN_CONTRACT_GRAY_UID | 灰度开关：控制是否从sign_contract表查询签约记录 |

---

## 配置开关与生产分支

### MAP 类型配置（灰度开关）

| 配置键 | 子项 | 字段 | 生产当前值 | 影响逻辑 |
|--------|------|------|-----------|---------|
| SIGN_CONTRACT_SEARCH_SUCCESS_SIGN_CONTRACT_GRAY_UID | - | graySwitch | 需人工确认 | 控制是否从sign_contract表查询签约记录 |

> 生产值查询时间: 2026-04-01，来源: 需人工确认生产配置值

---

## 注意事项

1. **getAppSignParams接口**：
   - 该接口用于获取APP端绑卡所需的参数，包括签约URL和请求参数
   - 支持多种绑卡类型（一键绑卡、短信验证码绑卡等）
   - 申请结果会保存到payment_trans表，状态为UNKNOWN表示等待用户完成签约

2. **querySignContractInfo接口**：
   - 该接口只返回SUCCESS状态的签约记录
   - 推荐使用cardId作为查询条件，cardId比cardNo更安全
   - 返回的渠道信息会经过映射转换，展示给用户的是映射后的签约渠道

3. **queryChannelContractStatus接口**：
   - 该接口只返回和hb的签约状态
   - 使用灰度开关控制查询数据源：sign_contract表或payment_trans表
   - 如果协议需要重新签约(needReSignFlag为true)，则返回未签约状态

4. **渠道映射**：
   - 通过mapContractChannel方法将ThirdPartyChannel映射为PayChannelEnum
   - 使用PaymentPayConfigFunctions.parseChannelForUserPayWithDefault进行转换
   - 如果映射失败，返回null

5. **数据安全**：
   - 协议号(contractNo)是敏感信息，需要妥善保存
   - 银行卡号在日志中应脱敏处理
