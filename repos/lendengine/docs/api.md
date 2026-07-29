# API 接口文档

## 概述

本文档描述 LendEngine 借款引擎的核心 REST API 接口。

## 核心借款流程接口

### 1. 获取用户借款数据

**接口路径**: `GET /lend/user_lend_data`

**功能说明**: 获取用户借款相关信息，包括额度、分期列表、默认分期、放款方及产品信息。

**请求参数**:
- `uid` (String, 必填): 用户ID
- `bizType` (String, 必填): 业务类型 (参考业务枚举文档)
- `lendSource` (String, 可选): 借款来源

**响应参数**: `LendGetUserLendDataResp`
- 用户可用额度
- 分期列表及默认分期
- 放款方及放款方产品信息

**业务日志**: `le_user_lend_data`

---

### 2. 借款试算/方案

**接口路径**: `GET /lend/lend_scheme`

**功能说明**: 计算借款期限、利率和分期计划，返回借款试算方案。

**请求参数**: `LendSchemeReq`
- `uid` (String, 必填): 用户ID
- `bizType` (String, 必填): 业务类型
- `lendAmount` (Integer, 必填): 借款金额
- `stage` (Integer, 可选): 分期期数
- `couponId` (String, 可选): 优惠券ID

**响应参数**: 借款试算详情
- 分期计划
- 利率信息
- 还款金额详情

**相关服务**: `ITrialService`, `LoanCoreTrialService`

---

### 3. 获取分期列表

**接口路径**: `GET /lend/stage_list`

**功能说明**: 获取可用的分期计划选项。

**请求参数**:
- `uid` (String, 必填): 用户ID
- `bizType` (String, 必填): 业务类型
- `lendAmount` (Integer, 必填): 借款金额

**响应参数**: 分期列表
- 各分期期数
- 对应的还款计划

**相关服务**: `IStageService`

---

### 4. 查询用户银行卡

**接口路径**: `GET /lend/user_cards`

**功能说明**: 获取用户的银行卡信息，用于放款。

**请求参数**:
- `uid` (String, 必填): 用户ID
- `bizType` (String, 可选): 业务类型

**响应参数**: `UserCardBo` 列表
- 银行卡ID
- 银行卡号
- 银行类型
- 绑定状态

---

### 5. 借款提交

**接口路径**: `POST /lend/lend_submit`

**功能说明**: 提交借款申请，创建借款订单记录。

**请求参数**: `LendSubmitReq`
- `uid` (String, 必填): 用户ID
- `bizType` (String, 必填): 业务类型
- `lendAmount` (Integer, 必填): 借款金额
- `stage` (Integer, 必填): 分期期数
- `lendCardId` (String, 必填): 借款卡ID
- `couponId` (String, 可选): 优惠券ID

**响应参数**: `LendSubmitResp`
- 订单号
- 提交状态
- 审核状态

**相关服务**: `LendApplyProxyCommitService`

**创建记录**: `LendApply` (借款申请记录,带状态跟踪)

**业务日志**: `le_lend_submit`

---

### 6. 借款确认

**接口路径**: `POST /lend/lend_confirm`

**功能说明**: 最终确认借款，触发 BizFlow 业务流程，创建订单。

**请求参数**: `LendConfirmReq`
- `uid` (String, 必填): 用户ID
- `orderNo` (String, 可选): 订单号
- `vcode` (String, 可选): 验证码

**响应参数**: `LendConfirmResp`
- `orderNo`: 订单号
- `assetBank`: 资方银行
- `assetProductId`: 资方产品ID
- `loanAuditStatus`: 审核状态 (PASS/REJECT/AUDIT)
- `lendResultType`: 借款结果类型
- `lendCardId`: 借款卡ID
- `refuseReason`: 拒绝原因

**业务流程**: 触发 BizFlow 流程，通过 loan 服务创建订单

---

### 7. 借款结果轮询

**接口路径**: `GET /lend/lend_result`

**功能说明**: 检查借款处理状态，获取最终审核结果。

**请求参数**:
- `uid` (String, 必填): 用户ID
- `orderNo` (String, 可选): 订单号
- `bizType` (String, 可选): 业务类型

**响应参数**: `LendResultResp`
- 订单状态
- 审核结果
- 放款状态
- 失败原因 (如有)

**业务日志**: `le_lend_result`

---

### 8. 批量借款结果查询

**接口路径**: `GET /lend/list/lend_result`

**功能说明**: 批量查询多个订单的借款结果。

**请求参数**:
- `uid` (String, 必填): 用户ID
- `orderNos` (List<String>, 必填): 订单号列表

**响应参数**: 订单结果列表

---

### 9. 借款结果查询 V2

**接口路径**: `GET /lend/v2/lend_result`

**功能说明**: V2 版本的借款结果查询接口，支持更多查询选项。

---

### 10. 申请借款 (旧版)

**接口路径**: `POST /lend/apply_lend`

**功能说明**: 旧版借款申请接口 (已逐步废弃)。

---

### 11. 获取借款失败原因

**接口路径**: `POST /lend/lend_fails_reasons`

**功能说明**: 获取借款失败的详细原因列表。

**请求参数**: `LendFailsReasonsReq`
- `uid` (String, 必填): 用户ID

**响应参数**: 失败原因列表

---

## 丘比特路由接口 (LendV3Controller)

### 1. 借款方案获取 V2

**接口路径**: `POST /lendV3/lendMatchV2`

**功能说明**: 获取借款方案，包括资方匹配和营销方案。

**请求参数**: `LendMatchV2Req`
- `uid` (String, 必填): 用户ID
- `bizType` (String, 必填): 业务类型
- `lendAmount` (Integer, 必填): 借款金额
- `stage` (Integer, 可选): 分期期数

**响应参数**: `LendMatchV2Resp`
- 匹配的资方列表
- 营销方案
- 可用额度
- 分期计划

**相关服务**: `LendMatchV2Service`

**业务日志**: `le_facade_lend_match`

**流程追踪**: `lendengine_lendMatch_start`

---

### 2. 借款路由 (重资产)

**接口路径**: `GET /lendV3/lendRoute`

**功能说明**: 丘比特借款路由，为用户匹配合适的资方。

**请求参数**: `LendRouteV3Req`
- `uid` (String, 必填): 用户ID
- `bizType` (String, 必填): 业务类型
- `lendAmount` (Integer, 必填): 借款金额
- `stage` (Integer, 必填): 分期期数

**响应参数**: `LendRouteV3Resp`
- 路由到的资方信息
- 资方产品ID

**相关服务**: `LendRouteV3Service`

**业务日志**: `le_heavy_lend_route`

**流程节点**: `LENDENGINE_TRIAL_SCHEME_HEAVY_ROUTE_STRATEGY`

---

### 3. 借款路由 (轻资产)

**接口路径**: `POST /lendV3/lightLendRoute`

**功能说明**: 轻资产借款路由。

**请求参数**: `LightLendRouteReq`

**响应参数**: `LendRouteV3Resp`

**相关服务**: `LightLendRouteService`

**业务日志**: `le_light_lend_route`

---

### 4. 网络代理路由

**接口路径**: `POST /lendV3/networkProxyRoute`

**功能说明**: 网络代理路由，获取代理编码。

**请求参数**: `NetworkProxyRouteReq`

**响应参数**: `NetworkProxyRouteResp`

**相关服务**: `NetworkProxyService`

**业务日志**: `le_network_proxy_route`

---

### 5. 预借款相关接口

#### 5.1 检查预借款订单

**接口路径**: `GET /lendV3/hasPreLoan/{uid}`

**功能说明**: 检查用户是否存在预借款订单。

**路径参数**:
- `uid` (String, 必填): 用户ID

**响应**: Boolean (true/false)

---

#### 5.2 执行预借款

**接口路径**: `POST /lendV3/execution/preLoan`

**功能说明**: 执行预借款业务流程。

**请求参数**: `PreLendExecutionReq`

---

#### 5.3 预借款数据清理

**接口路径**: `DELETE /lendV3/preLoan/{uid}`

**功能说明**: 清理用户的预借款数据。

**路径参数**:
- `uid` (String, 必填): 用户ID

**响应**: String (清理结果)

---

#### 5.4 检查进行中的预借款订单

**接口路径**: `GET /lendV3/hasPreLoanRecordsInProcess/{uid}`

**功能说明**: 检查用户是否有进行中的预借款订单。

**路径参数**:
- `uid` (String, 必填): 用户ID

**响应**: Boolean (true/false)

---

## 优惠券接口 (CouponController)

### 1. 获取优惠券列表

**接口路径**: `GET /coupon/coupon_list`

**功能说明**: 获取用户可用的优惠券列表。

**请求参数**:
- `uid` (String, 必填): 用户ID
- `bizType` (String, 可选): 业务类型
- `lendAmount` (Integer, 可选): 借款金额
- `stage` (Integer, 可选): 分期期数

**响应参数**: 优惠券列表

---

### 2. 获取可用优惠券

**接口路径**: `POST /coupon/available`

**功能说明**: 获取在特定借款场景下可用的优惠券。

---

### 3. 营销优惠券

**接口路径**: `POST /coupon/lend/market/coupon`

**功能说明**: 获取借款营销优惠券。

---

## 功能接口 (FunctionController)

### 1. 额度相关

#### 1.1 额度明细

**接口路径**: `GET /function/limit_detail`

**功能说明**: 获取用户额度明细。

---

#### 1.2 实际账户

**接口路径**: `GET /function/actual_account`

**功能说明**: 获取用户实际账户信息。

---

#### 1.3 可用额度

**接口路径**: `GET /function/availableLimit`

**功能说明**: 获取用户可用额度。

---

### 2. 产品配置

#### 2.1 获取产品ID

**接口路径**: `GET /function/productId`

**功能说明**: 根据条件获取产品ID。

---

#### 2.2 获取产品组ID

**接口路径**: `GET /function/groupId`

**功能说明**: 获取产品组ID。

---

### 3. 银行相关

#### 3.1 银行列表

**接口路径**: `GET /function/banks`

**功能说明**: 获取支持的银行列表。

---

#### 3.2 银行映射

**接口路径**: `GET /function/banks_mapping`

**功能说明**: 获取银行代码映射关系。

---

### 4. 订单相关

#### 4.1 生成订单号

**接口路径**: `GET /function/generateOrderNo/{payBusinessType}`

**功能说明**: 生成订单号。

**路径参数**:
- `payBusinessType` (String, 必填): 支付业务类型

---

#### 4.2 生成客户订单号

**接口路径**: `GET /function/generateCusOrderNo/{uid}`

**功能说明**: 为用户生成客户订单号。

---

#### 4.3 对接结果查询

**接口路径**: `GET /function/dockingResult/{orderNo}`

**功能说明**: 查询订单对接结果。

---

### 5. 其他功能

#### 5.1 检查开户

**接口路径**: `POST /function/check_open_account`

**功能说明**: 检查用户是否已开户。

---

#### 5.2 人脸识别检测

**接口路径**: `POST /function/needFaceDetect`

**功能说明**: 检查是否需要人脸识别。

---

#### 5.3 借款用途

**接口路径**: `GET /function/getLendPurpose/{assetBank}`

**功能说明**: 获取指定资方的借款用途列表。

---

#### 5.4 借款来源枚举

**接口路径**: `GET /function/enum/lendSourceCode`

**功能说明**: 获取借款来源代码枚举。

---

#### 5.5 IP代理编码

**接口路径**: `GET /function/ip/proxy/code`

**功能说明**: 获取IP代理编码。

---

## 订单视图接口 (LendOrderViewController)

### 1. 轻资产订单查询

**接口路径**: `POST /orderview/lightAssetOrders/query`

**功能说明**: 查询轻资产订单列表。

---

### 2. 重建订单查询

**接口路径**: `GET /orderview/rebuildOrder/query`

**功能说明**: 查询重建订单信息。

---

### 3. 订单信息查询

**接口路径**: `POST /orderview/orderInfo/query`

**功能说明**: 查询订单详细信息。

---

### 4. 权益订单查询

**接口路径**: `POST /orderview/equityOrder/query`

**功能说明**: 查询权益订单。

---

### 5. 借款记录查询

**接口路径**: `POST /orderview/lendRecord/query`

**功能说明**: 查询借款记录。

---

### 6. 借款权益列表

**接口路径**: `POST /orderview/lend_equities`

**功能说明**: 查询借款权益列表。

---

### 7. 关闭检查

**接口路径**: `GET /orderview/close/check`

**功能说明**: 检查订单是否可关闭。

---

## 管理接口 (LendMgrController)

### 1. 轮询订单列表

**接口路径**: `POST /mgr/pollOrderList`

**功能说明**: 获取轮询订单列表。

---

### 2. 存量订单列表

**接口路径**: `POST /mgr/stockOrderList`

**功能说明**: 获取存量订单列表。

---

### 3. 存量订单明细

**接口路径**: `POST /mgr/stockOrderDetail`

**功能说明**: 获取存量订单详细信息。

---

## 阻断借款接口 (BlockLendController)

### 1. 阻断订单列表

**接口路径**: `GET /lend/block/order_list`

**功能说明**: 获取被阻断的借款订单列表。

---

### 2. 处理阻断订单

**接口路径**: `POST /lend/block/handle`

**功能说明**: 处理被阻断的借款订单。

---

### 3. 借款来源列表

**接口路径**: `GET /lend/block/lendsource_list`

**功能说明**: 获取借款来源列表。

---

## 路由接口 (RouterController)

### 1. OSS日志分页查询

**接口路径**: `GET /router/getOssLogPageInfo`

**功能说明**: 分页查询OSS日志信息。

---

### 2. OSS日志详情

**接口路径**: `GET /router/getOssLogDetail/{fileKey}`

**功能说明**: 获取OSS日志详细信息。

**路径参数**:
- `fileKey` (String, 必填): 文件键

---

## 通用说明

### 请求头
所有接口可能需要以下请求头:
- `Content-Type`: application/json
- `Authorization`: 根据具体认证方式设置

### 响应格式
所有接口返回统一的响应格式:
```json
{
  "code": 0,
  "msg": "success",
  "data": {...}
}
```

### 错误处理
- 错误码参考: [错误码文档](errcode.md)
- 业务异常会返回特定的错误码和错误信息

### 日志追踪
- 大部分接口都有 `@LogAopSlice` 注解,用于日志记录和监控
- 关键接口有流程追踪 `@FlowNode` 注解

### 性能监控
- 部分接口有 `@CostTimeAopSlice` 注解,用于性能耗时监控
- 关键接口有步骤屏障追踪 `trackStepBarrier = true`
