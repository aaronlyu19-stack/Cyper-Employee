# 代收（用户扣款）设计文档

## 1. 功能概述

代收（UserPay）是支付系统的核心功能，用于从用户银行卡中扣款。支持同步扣款、异步扣款、分账扣款等多种场景，集成了 20+ 支付渠道。

### 1.1 主要能力

| 能力 | 说明 |
|------|------|
| 同步代收 | 实时返回扣款结果（SUCCESS/FAILED/UNKNOWN） |
| 异步代收 | 提交后异步处理，通过查询或回调获取结果 |
| 分账代收 | 扣款成功后自动分账到多个商户账户 |
| 非足额代扣 | 支持设置最小扣款金额，扣部分款项 |
| 渠道路由 | 智能选择最优支付渠道，支持渠道降级 |

### 1.2 支持的支付渠道

| 渠道类型 | 渠道列表 |
|----------|----------|
| 协议支付 | 宝付、通联、连连、中金、度小满、京东、易宝、网银在线、信联、富友、苏宁 |
| 直连接口 | 银联、京东支付、富友支付、快钱、现在支付、百度支付 |
| SDK 支付 | 支付宝 SDK、微信 SDK |

## 2. 入口总览

代收功能有三类入口：**HTTP 接口**、**定时任务（Job）**、**消息**。

```
  ┌──────────────┐   ┌──────────────┐   ┌──────────────┐
  │  HTTP 接口    │   │  定时任务     │   │  消息         │
  │  (Controller) │   │  (Job)       │   │  (MQ Producer)│
  └──────┬───────┘   └──────┬───────┘   └──────┬───────┘
         │                  │                   │
         ▼                  ▼                   ▼
  ┌──────────────────────────────────────────────────────┐
  │            PaymentService / UserPayService            │
  └──────────────────────┬───────────────────────────────┘
                         │
         ┌───────────────┼───────────────┐
         ▼               ▼               ▼
  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐
  │ BizFlow引擎  │ │  PayGW网关   │ │  渠道回调    │
  │ (渠道轮询)   │ │  (渠道交互)  │ │  (异步通知)  │
  └─────────────┘ └─────────────┘ └─────────────┘
```

## 3. HTTP 接口入口

### 3.1 代收核心接口（PaymentController）

**类：** `payment/src/main/java/.../controller/PaymentController.java`

| 接口 | 方法 | 说明 |
|------|------|------|
| `POST /userPayV2` | `userPayV2()` | 同步代收（主接口），从用户银行卡扣款 |
| `POST /asyncUserPayV2` | `asyncUserPayV2()` | 异步代收，提交后由 Job 异步处理 |
| `POST /preUserPayNoEncryption` | `preUserPayNoEncryption()` | 预检查可扣款渠道 |
| `POST /getUserPayToolInfo` | `getUserPayToolInfo()` | 获取代收工具信息（可用渠道列表） |
| `POST /closeTrade` | `closeTrade()` | 关单，关闭处理中的交易 |
| `POST /refund` | `refund()` | 退款 |
| `GET /card/{cardNo}/contractNo` | `getContractNosByCardNo()` | 根据卡号查协议签约号列表 |

### 3.2 交易结果查询接口（SyncLogController）

**类：** `payment/src/main/java/.../controller/fetchresult/SyncLogController.java`

| 接口 | 方法 | 说明 |
|------|------|------|
| `POST /searchLogV2` | `searchLogV2()` | 交易结果查询（主查询接口） |

### 3.3 渠道回调接口（CallbackController）

**类：** `payment/src/main/java/.../controller/CallbackController.java`

| 接口 | 方法 | 说明 |
|------|------|------|
| `POST /nowPayCallBack` | `nowPayCallBack()` | 支付宝（NowPay）代收结果回调 |
| `POST /wxPayCallBack` | `wxPayCallBack()` | 微信支付代收结果回调 |

## 4. 对外 Feign 接口描述

**类：** `payment-feignclient/src/main/java/.../feignclient/PaymentFeignClient.java`
**服务名：** `PaymentServiceConstant.SERVICE_NAME`

上游系统通过该 Feign Client 调用代收相关能力，底层映射到第 3 节中的 HTTP 接口：

### 4.1 代收操作类

| 方法 | 接口 | 请求 | 响应 | 说明 |
|------|------|------|------|------|
| `userPayV2()` | `POST /userPayV2` | UserPayFormReq | UserPayResultResp | 同步代收（推荐） |
| `asyncUserPayV2()` | `POST /asyncUserPayV2` | UserPayFormReq | UserPayResultResp | 异步代收 |
| `closeTrade()` | `POST /closeTrade` | CloseTradeRequest | CloseTradeResponse | 关单 |
| `refund()` | `POST /refund` | RefundReq | MerchPayResultResp | 退款 |

### 4.2 代收查询类

| 方法 | 接口 | 请求 | 响应 | 说明 |
|------|------|------|------|------|
| `searchLogV2()` | `POST /searchLogV2` | SearchLogForm | TransLogResp | 交易结果查询（主接口��� |
| `getUserPayToolInfo()` | `POST /getUserPayToolInfo` | GetUserPayToolInfoReq | GetUserPayToolInfoResp | 获取可用渠道列表 |
| `preUserPayNoEncryption()` | `POST /preUserPayNoEncryption` | UserPayReq | Map | 预检查可扣渠道 |
| `getContractNosByCardNo()` | `GET /card/{cardNo}/contractNo` | cardNo | List\<PaymentContractNoResp\> | 查协议签约号 |
| `queryChannelSerialNo()` | `GET /queryChannelSerialNo` | channel, bizType | String | 获取渠道流水号 |

## 5. 定时任务入口（Job）

### 5.1 代收核心 Job

| Job 名 | 类 | 说明 |
|--------|------|------|
| `userPayHandleSharingJob` | `UserPayHandleSharingJob` | **代收补偿执行**：捞取 result=CREATE 状态的 payment_trans 记录，重新组装上下文并执行代收任务。支持分片，默认捞取创建 3~24 小时内的记录 |
| `sharingAsyncRepayJob` | `SharingAsyncRepayJob` | **异步还款处理**：捞取 async=ASYNC + result=INIT 状态的交易，通过线程池执行 `channelService.userPayByBizFlow()` 触发 BizFlow 代收流程 |
| `syncPaymentTransResultJob` | `SyncPaymentTransResultJob` | **交易结果同步**：主动向渠道方查询 USER_PAY/CREDIT_REPAY/MERCH_PAY 类型的未终态交易结果并更新 |

### 5.2 SDK/APP 支付结果同步 Job

| Job 名 | 类 | 说明 |
|--------|------|------|
| `userPaySDKSyncResultJob` | `UserPaySDKSyncResultJob` | 同步 SDK 支付（微信/支付宝 SDK）的代收结果，处理 `USER_PAY_SDK_RESULT` 事件 |
| `aliPayAppSyncResultJob` | `AliPayAppSyncResultJob` | 同步支付宝 App 支付的代收结果，处理 `ALIPAY_APP_SYNC_RESULT` 事件 |

### 5.3 签约相关 Job

| Job 名 | 类 | 说明 |
|--------|------|------|
| `signContractSyncResultJob` | `SignContractSyncResultJob` | 同步协议签约结果，处理 `SIGN_CONTRACT_SYNC_RESULT` 事件 |

### 5.4 代收收款账户 Job

| Job 名 | 类 | 说明 |
|--------|------|------|
| `userPayCollectionAccountWithdrawJob` | `UserPayCollectionAccountWithdrawJob` | 代收收款账户 D-1 提现，支持苏商清分（SMBPAYCL）渠道 |

## 6. 消息入口

### 6.1 代收结果消息

**类：** `payment-service/src/main/java/.../producer/PaymentProducer.java`

| Exchange | 消息体 | 说明 |
|----------|--------|------|
| `payment.exchange.userPayResult` | `UserPayResultMsg` | 代收结果消息，代收终态后发送，上游系统（资金等）消费 |
| `payment.exchange.appPayCallBack` | - | App 支付回调消息 |

## 7. 核心 Service 接口

**接口：** `IUserPayService.java`
**实现：** `AbstractUserPayService.java` → `UserPayServiceImpl.java`

| 方法 | 说明 |
|------|------|
| `apply(UserPaySubmitBo)` | 代收申请（主入口） |
| `applyChannel(UserPayChannelSubmitBo)` | 单渠道代收执行 |
| `preApply(PreUserPayBo)` | 代收预提交 |
| `resultQuery(UserPayQueryBo)` | 结果查询（旧版） |
| `resultQueryV2(UserPayQueryBo)` | 结果查询（新版） |
| `resultQueryCurrentChannel(UserPayQueryBo)` | 从渠道方查询交易结果 |
| `resultCallBack(UserPayCallBackRequest)` | 异步回调处理 |
| `closeTrade(TransLogInfo)` | 关单处理 |
| `ledgerAccount(LedgerAccountInput)` | 同步分账 |
| `ledgerAccountAsync(LedgerAccountInput)` | 异步分账申请 |
| `ledgerAccountResultQuery(...)` | 分账结果查询 |
| `getUserPayToolInfo(...)` | 获取代收工具信息 |

## 8. BizFlow 代收流程

### 8.1 主流程

**流程 Key:** `Payment_UserPay_V1.0.0`

| 节点编号 | Bean Name | 类型 | 说明 |
|----------|-----------|------|------|
| 100100 | `userpay100100` | 参数检查 | 入参校验 |
| 100101 | `userpay100101` | 参数检查 | 补充校验 |
| 400101 | `userpay400101` | 内部处理 | 渠道刷新、幂等校验、维护渠道列表 |
| 400112 | `userpay400112` | 内部处理 | 渠道筛选规则（bizCode/限额/分账） |
| 300100 | `userpay300100` | 三方交互 | 代收申请（调支付渠道） |
| 300101 | `userpay300101` | 三方交互 | 代收结果查询 |
| 300102 | `userpay300102` | 三方交互 | Sparking 策略执行 |
| 400102 | `userpay400102` | 内部处理 | 渠道执行结果处理 |
| 400103 | `userpay400103` | 内部处理 | 交易结果处理 |
| 510100 | `userpay510100` | 异步子流程 | 代收成功后分账子流程 |

### 8.2 分账子流程

**流程 Key:** `Payment_UserPay_Ledger_Account_V1.0.0`

### 8.3 渠道路由流程

**流程 Key:** `PF-tradebiz-userpay-channelrouter-v100`

| 节点 | Bean Name | 说明 |
|------|-----------|------|
| 400101 | `userpayChannelRouter400101` | 参数填充 |
| 400102 | `userpayChannelRouter400102` | 策略入参构建 |
| 400103 | `userpayChannelRouter400103` | 策略出参解析 |
| 400104 | `userpayChannelRouter400104` | 构建流程出参 |

## 9. 数据模型

### 9.1 请求对象（UserPayFormReq）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| uid | String | Y | 用户 ID |
| amount | Integer | Y | 扣款金额（分） |
| bizCode | String | Y | 业务编码 |
| bizSerial | String | Y | 业务流水号（幂等键） |
| name | String | Y | 用户姓名 |
| cardNo | String | N | 银行卡号 |
| cardType | CardTypeEnum | N | 卡类型 |
| certificateNo | String | N | 证件号 |
| certificateType | CertificateType | N | 证件类型（默认身份证） |
| minDeductAmount | Long | N | 非足额代扣最小金额 |
| mulShareInfos | List\<MulShareInfo\> | N | 多方分账信息 |
| designatedChannelEnum | ThirdPartyChannel | N | 指定渠道 |
| entityTypeEnum | EntityTypeEnum | N | 主体（SH/XD） |
| repayScene | String | N | 还款场景（主动/人工/批扣） |
| extend | JSONObject | N | 扩展参数 |

### 9.2 响应对象（UserPayResultResp）

| 字段 | 类型 | 说明 |
|------|------|------|
| transResultStatus | String | 交易结果：SUCCESS/FAILED/UNKNOWN |
| amount | Integer | 交易金额 |
| code | Integer | 渠道返回码 |
| message | String | 渠道返回消息 |
| hbCode | Integer | 还呗内部码 |
| transSerial | String | 交易流水号 |
| merchSerial | String | 商户流水号 |
| thirdPartySerial | String | 渠道流水号 |
| merchId | String | 商户号 |
| channels | List\<String\> | 使用的渠道列表 |
| merchInfoResp | MerchInfoResp | 分账商户信息 |

### 9.3 查询请求（SearchLogForm）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| bizSerial | String | Y | 交易申请流水号 |
| transType | TransType | Y | 交易类型：USER_PAY |
| entityTypeEnum | EntityTypeEnum | N | 主体：SH / XD |
| uid | String | N | 用户 ID |
| forceQuery | boolean | N | 强制查询渠道 |

### 9.4 查询响应（TransLogResp）

| 字段 | 类型 | 说明 |
|------|------|------|
| result | String | 交易结果：SUCCESS/FAILED/UNKNOWN |
| amount | Long | 金额（分） |
| merchId | String | 渠道商户号 |
| merchSerial | String | 渠道交易流水号 |
| thirdPartyChannel | String | 支付渠道 |
| hbCode | Integer | 还呗内部码 |
| channels | List\<String\> | 渠道列表 |
| merchInfoResp | MerchInfoResp | 分账商户明细 |
| specialStatus | String | 特殊状态（如 INSUFFICIENT_AMOUNT） |

### 9.5 交易状态流转

```
同步代收：
  (无记录) → CREATE → PREPARE → UNKNOWN → SUCCESS / FAILED

异步代收：
  (无记录) → INIT → UNKNOWN → SUCCESS / FAILED

对外只暴露三种状态：SUCCESS / FAILED / UNKNOWN
```

## 10. 数据库表

### 10.1 payment_trans（交易主表）

| 字段 | 说明 |
|------|------|
| order_no | 主键（支付系统订单号） |
| biz_serial | 业务流水号 |
| trans_type | 交易类型（USER_PAY） |
| uid | 用户 ID |
| amount | 金额 |
| result | 交易结果 |
| async | 同步/异步标识 |
| third_party_channel | 支付渠道 |
| entity_type | 主体类型 |

### 10.2 trans_log（交易日志表）

一笔 bizSerial 可对应多条 trans_log（多渠道重试）。

| 字段 | 说明 |
|------|------|
| trans_serial | 交易流水号（主键） |
| biz_serial | 业务流水号 |
| real_channel | 真实渠道 |
| third_party_channel | 支付渠道 |
| result | 交易结果 |
| merch_serial | 商户流水号 |

### 10.3 trans_share_log（分账日志表）

| 字段 | 说明 |
|------|------|
| trans_serial | 主交易流水号 |
| share_member_id | 分账商户号 |
| share_amount | 分账金额 |
| share_status | 分账状态 |

## 11. 关键业务规则

### 11.1 幂等控制

- 幂等键：`entityTypeEnum + bizSerial`
- 重复请求直接返回已存在的交易结果

### 11.2 分账规则

- 分账总金额 ≤ 扣款总金额
- 非足额代扣和分账不能同时存在
- 分账商户数量和类型需与 bizCode 配置一致

### 11.3 异步模式触发

```java
// minDeductAmount 不为空时走异步
private boolean handOverAsyncUserPay(UserPayForm form) {
    return form.getMinDeductAmount() != null;
}
```

### 11.4 回调处理

1. 只处理 UNKNOWN 状态的回调
2. 终态交易不处理重复回调
3. 单边账：还呗失败但渠道成功时，触发差异修复
4. SDK 类支付发送代收结果消息

## 12. 相关文档

- [协议签约](signContract.md) - 代收前需完成协议签约
- [交易查询](orderQuery.md) - 交易结果查询详细设计
- [回调通知](callback.md) - 异步结果通知机制
- [支付渠道集成](payChannel.md) - 渠道路由与对接
