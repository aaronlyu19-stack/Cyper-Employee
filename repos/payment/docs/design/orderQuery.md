# 交易查询设计文档

## 1. 功能概述

交易查询是支付系统对外提供的核心查询能力，支持代收（USER_PAY）、代付（MERCH_PAY）等多种交易类型的结果查询。上游系统通过 Feign 接口或 HTTP API 查询交易结果、渠道信息、分账明细等。

### 1.1 查询能力矩阵

| 查询场景 | 入口 | 说明 |
|----------|------|------|
| 交易结果查询 | `/searchLogV2` | 主查询接口，支持代收/代付结果查询 |
| 交易详情查询 | `/getTransDetail` | 查询含渠道侧状态的交易详情 |
| 商户号查询 | `/merchId` | 根据 bizSerial 查询商户号 |
| 渠道查询 | `/getThirdPartyChannel` | 根据 transSerial 查询交易渠道 |
| 账户交易明细 | `/account/getTransInfoDetail` | 渠道侧账户交易明细（分页） |
| 账户余额查询 | `/account/getBalance` | 实时/历史余额查询 |
| 电子回单查询 | `/account/getElectronicBillInfo` | 电子回执单信息 |
| 管理后台查询 | `/paymentMgr/getTransLogList` | 交易日志列表（分页） |

## 2. 接口设计

### 2.1 交易结果查询（主接口）

**接口路径：** `POST /searchLogV2`
**入口：** `SyncLogController.java` → `SyncLogService.searchLogV2()`
**Feign 接口：** `PaymentFeignClient.searchLogV2()`

#### 请求参数（SearchLogForm）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| bizSerial | String | Y | 交易申请流水号（上游系统传入） |
| transType | TransType | Y | 交易类型：USER_PAY / MERCH_PAY |
| entityTypeEnum | EntityTypeEnum | N | 主体：SH（还呗）/ XD（小贷） |
| bizCode | String | N | 业务编码 |
| transSerial | String | N | 支付系统内部流水号 |
| uid | String | N | 用户 ID |
| forceQuery | boolean | N | 是否强制查询渠道方 |
| lifeToken | String | N | 动态视图埋点 token |

#### 响应参数（TransLogResp）

| 字段 | 类型 | 说明 |
|------|------|------|
| result | String | 交易结果：SUCCESS / FAILED / UNKNOWN |
| amount | Long | 交易金额（分） |
| merchId | String | 支付渠道商户号 |
| merchSerial | String | 支付渠道交易流水号 |
| thirdPartyChannel | String | 交易使用的支付渠道 |
| thirdPartySerial | String | 第三方支付流水号 |
| code | Integer | 渠道返回 code |
| message | String | 渠道返回描述 |
| hbCode | Integer | 还呗内部业务码 |
| transSerial | String | 支付系统内部流水号 |
| merchTransSerial | String | 外部交互流水号 |
| channels | List\<String\> | 本笔交易使用的渠道列表 |
| merchInfoResp | MerchInfoResp | 分账商户号明细 |
| bpmInfoResp | BpmInfoResp | 代付审批流信息 |
| appPayInfo | AppPayTransResp | APP 支付信息 |
| specialStatus | String | 特殊状态标识（如余额不足） |
| bizSerial | String | 上游交易流水号（回传） |
| name | String | 用户姓名 |
| cardNo | String | 银行卡号 |
| bankName | String | 银行名称 |
| extend | JSONObject | 扩展属性 |

### 2.2 交易详情查询

**接口路径：** `POST /getTransDetail`（已废弃，临时用于支付宝时效提升）
**入口：** `PaymentController.java`

#### 请求参数（TransDetailReq）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| bizSerial | String | Y | 业务流水号 |
| transType | TransType | Y | 交易类型 |

#### 响应参数（TransDetailResp）

| 字段 | 类型 | 说明 |
|------|------|------|
| transResult | String | Payment 系统交易状态 |
| code | String | 响应码 |
| message | String | 响应消息 |
| payChannelTransDetail.thirdPartyChannel | String | 支付渠道 |
| payChannelTransDetail.merchSerial | String | 渠道交易流水号 |
| payChannelTransDetail.payChannelTransResult | String | 渠道侧交易状态 |

### 2.3 商户号查询

**接口路径：** `GET /merchId?bizSerial={bizSerial}`
**入口：** `SyncLogController.java` → `TransLogService.getMerchIdByBizSerial()`

### 2.4 渠道查询

**接口路径：** `GET /getThirdPartyChannel?transSerial={transSerial}`
**入口：** `PaymentController.java` → `PaymentService.getThirdPartyChannelByTransSerial()`

### 2.5 账户查询接口

**入口：** `AccountController.java`

| 接口 | 说明 | 请求 | 响应 |
|------|------|------|------|
| `POST /account/getTransInfoDetail` | 账户交易明细（分页） | GetAccountTransInfoDetailReq | CommonResp\<AccountTransInfoResp\> |
| `POST /account/getBalance` | 账户余额（实时+历史） | GetAccountBalanceReq | CommonResp\<AccountBalanceInfoResp\> |
| `POST /account/getElectronicBillInfo` | 电子回执单 | GetAccountElectronicBillInfoReq | CommonResp\<AccountElectronicBillInfoResp\> |
| `POST /account/getElectronicBillInnerPathInfo` | 回执单存储路径（结算） | GetAccountElectronicBillInnerPathInfoReq | CommonResp\<ElectronicBillInnerPathInfoResp\> |

### 2.6 Feign 接口汇总

**PaymentFeignClient** — 提供给上游系统的查询接口：

| 方法 | 说明 |
|------|------|
| `searchLogV2(SearchLogForm)` | 交易结果查询（推荐） |
| `getPaymentResult(bizSerial)` | 交易结果查询（旧版，已废弃） |
| `getMerchantIdByBizSerial(bizSerial)` | 查询商户号 |
| `getTransDetail(TransDetailReq)` | 交易详情（已废弃） |

## 3. 核心流程

### 3.1 searchLogV2 查询流程

```
调用方 ──▶ /searchLogV2 ──▶ SyncLogService.searchLogV2()
                                    │
                                    ▼
                        ┌──────────────���────────┐
                        │  1. 参数校验           │
                        │  bizSerial 不能为空     │
                        └───────────┬───────────┘
                                    │
                                    ▼
                        ┌───────────────────────┐
                        │  2. 路由数据源          │
                        │  SH → payment_trans    │
                        │  XD → payment_trans_xd │
                        └───────────┬───────────┘
                                    │
                                    ▼
                        ┌───────────────────────┐
                        │  3. 查询 payment_trans │
                        │  按 bizSerial+transType│
                        └───────────┬───────────┘
                                    │
                    ┌───────────────┴───────────────┐
                    ▼                               ▼
            ┌───────────────┐               ┌───────────────┐
            │  交易记录存在   │               │  交易不存在     │
            └───────┬───────┘               └───────┬───────┘
                    │                               │
                    ▼                               ▼
            ┌───────────────┐              ┌────────────────┐
            │ 4. 查 trans_log│              │ notFound 判断   │
            │ 获取渠道列表    │              │ 首次→UNKNOWN     │
            └───────┬───────┘              │ 超时→FAILED     │
                    │                      └────────────────┘
                    ▼
            ┌───────────────┐
            │ 5. 结果状态判断 │
            │ 终态→填充渠道信息│
            │ 非终态→UNKNOWN │
            └───────┬───────┘
                    │
                    ▼
            ┌───────────────┐
            │ 6. 补充信息    │
            │ - 分账商户信息  │
            │ - 银行卡信息   │
            │ - 审批流信息   │
            │ - APP支付信息  │
            │ - specialStatus│
            └───────┬───────┘
                    │
                    ▼
            ┌───────────────┐
            │ 7. 返回响应    │
            │ TransLogResp   │
            └───────────────┘
```

### 3.2 交易不存在的处理逻辑

当 `payment_trans` 表中无记录时，系统通过 `notFound()` 方法做容错处理：

1. **首次查询** → 记录 `trade_operate_log`，返回 `UNKNOWN`（交易可能还在路上）
2. **超时未到** → 仍在配置的容忍时间内，返回 `UNKNOWN`
3. **超时已到** → 超过 `notFoundTime` 分钟，返回 `FAILED`

### 3.3 specialStatus 特殊状态

交易失败时，系统根据渠道返回的 `message` 关键字判断特殊失败原因：

| 状态 | 说明 |
|------|------|
| `INSUFFICIENT_AMOUNT` | 余额不足 |

## 4. 查询维度

### 4.1 查询键说明

| 查询键 | 说明 | 典型使用场景 |
|--------|------|-------------|
| bizSerial | 业务流水号（上游系统生成） | 主查询键，所有查询入口 |
| transSerial / orderNo | 支付系统内部流水号 | 内部关联查询 |
| merchSerial | 商户流水号（发往渠道的流水号） | 对账、回调处理 |
| thirdPartySerial | 渠道方返回的流水号 | 渠道侧对账 |

### 4.2 组合查询

| 组合键 | 说明 |
|--------|------|
| bizSerial + transType | 按交易类型查询指定业务流水 |
| merchSerial + thirdPartyChannel + transType | 按商户流水+渠道+类型查询（回调场景） |
| bizSerial + realChannel + transType | 按业务流水+真实渠道+类型查询（V2查询） |
| uid + transType + thirdPartyChannel | 查询用户在指定渠道的交易列表 |

### 4.3 多主体数据路由

系统支持多主体数据隔离（SH 还呗 / XD 小贷），由 `MulEntityDataShardingTableService` 统一处理：

| 主体 | 交易表 | 日志表 | 分账表 |
|------|--------|--------|--------|
| SH（还呗） | payment_trans | trans_log | trans_share_log |
| XD（小贷） | payment_trans_xd | trans_log_xd | trans_share_log_xd |

路由逻辑：
- 请求中带 `entityTypeEnum = XD` → 查询 XD 表
- 其他情况 → 查询 SH 表
- 代付场景增加灰度开关控制 XD 表查询

## 5. 数据模型

### 5.1 交易主表（payment_trans / payment_trans_xd）

| 字段 | 类型 | 说明 |
|------|------|------|
| order_no | String | 主键（支付系统订单号） |
| biz_serial | String | 上游业务流水号 |
| trans_type | String | 交易类型（USER_PAY / MERCH_PAY） |
| uid | String | 用户 ID |
| name | String | 用户姓名 |
| card_no | String | 银行卡号 |
| amount | Long | 交易金额（分） |
| result | String | 交易结果（TransResultStatus） |
| biz_code | String | 业务编码 |
| third_party_channel | String | 支付渠道 |
| third_party_merch_serial | String | 商户流水号 |
| third_party_merch_id | String | 渠道商户号 |
| third_party_serial | String | 渠道流水号 |
| third_party_code | String | 渠道响应码 |
| third_party_message | String | 渠道响应消息 |
| hb_code | Integer | 还呗内部码 |
| entity_type | String | 主体类型 |
| extend | String(JSON) | 扩展参数 |
| created_at | Date | 创建时间 |
| updated_at | Date | 更新时间 |
| finish_at | Date | 交易完成时间 |

### 5.2 交易日志表（trans_log / trans_log_xd）

记录每次渠道交互明细，一笔 bizSerial 可能对应多条 trans_log（多渠道重试）。

| 字段 | 类型 | 说明 |
|------|------|------|
| trans_serial | String | 交易流水号（主键） |
| biz_serial | String | 业务流水号 |
| order_no | String | 关联 payment_trans 主键 |
| third_party_channel | String | 支付渠道 |
| real_channel | String | 真实渠道标识 |
| result | String | 交易结果 |
| merch_id | String | 商户号 |
| merch_serial | String | 商户流水号 |
| merch_date | Date | 交易日期 |
| third_party_serial | String | 渠道流水号 |
| bank_info | String(JSON) | 银行卡 BIN 信息 |
| extend | String(JSON) | 扩展参数 |
| created_at | Date | 创建时间 |
| finish_at | Date | 完成时间 |

### 5.3 扩展参数（Extend）

`payment_trans.extend` 为 JSON 格式，包含以下常用字段：

| 键 | 说明 |
|----|------|
| transChannelApplyTime | 渠道申请时间 |
| transChannelFinalTime | 渠道完成时间 |
| creditCardNo / creditCardName | 信用卡信息 |
| debitCardNo / debitCardName | 借记卡信息 |
| subject | SDK 支付订单标题 |
| appId | 微信 appId |
| requestChannel | 交易来源 |
| loanLifeToken | 借款生命周期 token |
| reconDiffRepairFlag | 对账差异修复标记 |
| extendJson | 自定义扩展 JSON |

## 6. 架构分层

```
┌─────────────────────────────────────────────────────────────────┐
│                    Controller 层                                │
│  SyncLogController     PaymentController     AccountController  │
│  PaymentMgrController                                          ���
├─────────────────────────────────────────────────────────────────┤
│                    Feign Client 层                              │
│  PaymentFeignClient    AccountFeignClient                      │
│  PaymentMgrFeignClient                                         │
├─────────────────────────────────────────────────────────────────┤
│                    Service 层                                   │
│  SyncLogService          PaymentTransService                   │
│  AbstractUserPayService  MerchPayServiceImpl                   │
│  AccountDataService      SyncPaymentTransResultService         │
├─────────────────────────────────────────────────────────────────┤
│                    数据路由层                                    │
│            MulEntityDataShardingTableService                    │
│            (SH/XD 表路由)                                       │
├─────────────────────────────────────────────────────────────────┤
│                    Repository 层                                │
│  IPaymentTransRepository    TransLogMapper                     │
│  ITransShareLogService      BpmRepository                      │
├─────────────────────────────────────────────────────────────────┤
│                    数据库层                                      │
│  payment_trans / payment_trans_xd                               │
│  trans_log / trans_log_xd                                       │
│  trans_share_log / trans_share_log_xd                           │
│  trade_operate_log                                              │
└─────────────────────────────────────────────────────────────────┘
```

## 7. 关键业务规则

### 7.1 状态归一化

查询返回时，系统将内部中间状态统一归为三种对外状态：

| 内部状态 | 对外返回 |
|----------|----------|
| SUCCESS | SUCCESS |
| FAILED | FAILED |
| UNKNOWN / INIT / CREATE / PREPARE / PREPARE_MERGE | UNKNOWN |

```java
if (!PayUtils.isFinalStatus(TransResultStatus.valueOf(dbPaymentTrans.getResult()))) {
    transLogResp.setResult(TransResultStatus.UNKNOWN.name());
} else {
    transLogResp.setResult(dbPaymentTrans.getResult());
}
```

### 7.2 终态信息填充

只有当交易为终态（SUCCESS/FAILED）时，才填充以下信息：
- 渠道申请时间 / 完成时间
- 银行名称
- 分账商户号明细
- 扩展属性

### 7.3 外部交互流水号映射

`merchTransSerial` 字段根据渠道不同，映射不同的流水号：

| 渠道类型 | 映射字段 |
|----------|----------|
| transSerial 类渠道 | payment_trans.orderNo |
| bizSerial 类渠道 | payment_trans.bizSerial |
| 默认 | payment_trans.thirdPartyMerchSerial |

### 7.4 代付审批流信息

代付类交易（MERCH_PAY）查询时，额外返回审批流信息（BpmInfoResp），可通过开关 `MERCH_PAY_NO_RETURN_BPM_INFO` 按 bizCode 关闭。

### 7.5 失败原因特殊标识

失败交易会根据渠道 message 中的关键字进行特殊标识：
- 包含"余额不足"相关关键字 → `specialStatus = INSUFFICIENT_AMOUNT`
- 关键字列表通过 `SearchLogReturnMsgKeyword` 配置

## 8. 相关文档

- [代收](userPay.md) - 代收交易详细设计（含代收结果查询 resultQuery）
- [代付](merchPay.md) - 代付交易详细设计（含代付结果查询）
- [对账处理](reconciliation.md) - 交易对账及差异处理
- [账户管理](accountManage.md) - 账户余额与交易明细查询
