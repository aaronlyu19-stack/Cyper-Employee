# 核心业务逻辑文档

## 概述

本文档描述 LendEngine 借款引擎的核心业务逻辑,包括借款路由、借款试算、借款申请、放款等关键流程。

---

## 1. 完整借款流程

### 1.1 流程概览

```
用户发起借款
    ↓
获取用户借款数据 (user_lend_data)
    ↓
借款试算 (lend_scheme)
    ↓
选择分期计划 (stage_list)
    ↓
选择银行卡 (user_cards)
    ↓
提交借款申请 (lend_submit)
    ↓
借款确认 (lend_confirm)
    ↓
结果轮询 (lend_result)
    ↓
放款成功/失败
```

### 1.2 核心状态流转

**借款申请状态 (LendApplyStatus)**:
```
INIT (初始化)
    ↓
SUBMIT (已提交)
    ↓
AUDITING (审核中)
    ↓
AUDIT_PASS (审核通过) / AUDIT_REJECT (审核拒绝)
    ↓
LENDING (放款中)
    ↓
LENT (已放款) / LEND_FAIL (放款失败)
```

---

## 2. 借款路由逻辑

### 2.1 路由目的

为用户匹配最合适的资金方(资方),确保:
- 用户能成功借到款
- 资方风险可控
- 系统成本最优

### 2.2 路由分类

#### 2.2.1 重资产路由 (Heavy Route)

**入口**: `/lendV3/lendRoute`

**服务**: `LendRouteV3Service`

**路由流程**:

```
1. 准入过滤 (Admission Filter)
   - 检查用户资格
   - 检查业务类型支持
   - 检查金额和期数限制
   ↓
2. 客群策略匹配 (Customer Strategy)
   - 根据用户画像匹配客群
   - 获取客群对应的资方列表
   ↓
3. 资方准入 (Asset Admission)
   - 检查资方业务规则
   - 检查资方风控要求
   - 检查资方额度限制
   ↓
4. 头寸过滤 (Position Filter)
   - 检查资方实时可用额度
   - 过滤额度不足的资方
   ↓
5. 资方排序 (Asset Sorting)
   - 按照策略规则排序
   - 可能包含:
     * 成本排序
     * 通过率排序
     * 模型分排序
   ↓
6. 最终选择
   - 返回排序第一的资方
   - 如果失败,可触发二次路由
```

**关键逻辑**:

```java
// 1. 准入前置过滤
if (!beforeAdmissionFilter(request)) {
    throw new LendException(ErrorRspCode.BEFORE_ADMISSION_ERROR);
}

// 2. 获取客群策略
CustomerStrategy strategy = getCustomerStrategy(uid, bizType);
if (strategy == null || strategy.getFundList().isEmpty()) {
    throw new LendException(ErrorRspCode.CUSTOMER_STRATEGY_NOT_EXITS);
}

// 3. 资方准入过滤
List<AssetBank> admittedBanks = assetAdmission(strategy.getFundList(), request);
if (admittedBanks.isEmpty()) {
    throw new LendException(ErrorRspCode.ADMISSION_RESULT_EMPTY);
}

// 4. 头寸过滤
List<AssetBank> availableBanks = positionFilter(admittedBanks);
if (availableBanks.isEmpty()) {
    throw new LendException(ErrorRspCode.ASSET_FILTER_LIMIT_OUT);
}

// 5. 排序并选择
AssetBank selectedBank = sortAndSelect(availableBanks);
return selectedBank;
```

#### 2.2.2 轻资产路由 (Light Route)

**入口**: `/lendV3/lightLendRoute`

**服务**: `LightLendRouteService`

**与重资产路由的区别**:
- 资方类型不同(轻资产资金方)
- 风控逻辑更轻量
- 决策速度更快
- 额度管理方式不同

**路由流程**:
```
1. 基础资金池获取
   ↓
2. 准入策略过滤
   ↓
3. 排序策略执行
   ↓
4. 返回路由结果
```

**错误处理**:
- 基础资金池为空: `LIGHT_ROUTE_BASE_FUND_EMPTY`
- 准入结果为空: `LIGHT_ROUTE_AD_ADMISSION_RESULT_EMPTY`
- 排序结果为空: `LIGHT_ROUTE_SORT_ADMISSION_RESULT_EMPTY`

### 2.3 路由兜底策略

当主要路由失败时,系统会启用兜底策略:

1. **默认资方**: 配置的默认资方
2. **历史资方**: 用户历史成功借款的资方
3. **轮询资方**: 按照配置轮询其他资方

### 2.4 二次路由

**触发条件**:
- 首次路由的资方审核拒绝
- 首次路由的资方额度不足
- 首次路由的资方系统异常

**限制**:
- 最多重路由次数: 配置决定(通常2-3次)
- 避免路由到已失败的资方

---

## 3. 借款撮合逻辑 (Match)

### 3.1 撮合目的

在用户借款前,预先匹配营销方案和可用资方,提供完整的借款方案。

### 3.2 撮合流程

**入口**: `/lendV3/lendMatchV2`

**服务**: `LendMatchV2Service`

**流程图**:

```
1. 参数校验
   - 校验uid, bizType, lendAmount
   ↓
2. 获取用户额度
   - 调用额度服务
   - 检查可用额度
   ↓
3. 客群营销方案匹配
   - 获取用户客群
   - 匹配营销活动
   - 获取优惠券信息
   ↓
4. 资方列表获取
   - 执行路由逻辑(简化版)
   - 获取候选资方列表
   ↓
5. 分期计划组装
   - 根据资方支持的分期
   - 组装分期计划列表
   ↓
6. 试算(可选)
   - 对每个分期进行试算
   - 返回详细的还款计划
   ↓
7. 返回撮合结果
   - 可用额度
   - 营销方案
   - 资方列表
   - 分期计划
   - 试算结果
```

**关键代码逻辑**:

```java
public LendMatchV2Output lendMatchV2(LendMatchV2Input input) {
    // 1. 参数校验
    validator.validate(input);

    // 2. 获取用户额度
    AvailableLimit limit = getAvailableLimit(input.getUid());
    if (limit.getAmount() < minLoanAmount) {
        throw new LendException(ErrorRspCode.USER_AMOUNT_UNDER_LIMIT);
    }

    // 3. 客群营销方案匹配
    CustomerStrategy strategy = matchCustomerStrategy(input);

    // 4. 资方列表获取(简化路由)
    List<AssetBank> assetBanks = getAvailableAssetBanks(input, strategy);
    if (assetBanks.isEmpty()) {
        throw new LendException(ErrorRspCode.NO_ADMISSION_BANK_EXITS);
    }

    // 5. 分期计划组装
    List<StagePlan> stagePlans = assembleStagePlans(assetBanks, input);

    // 6. 试算(如果需要)
    List<TrialResult> trialResults = trial(input, stagePlans);

    // 7. 组装返回结果
    return buildMatchResult(limit, strategy, assetBanks, stagePlans, trialResults);
}
```

### 3.3 撮合与路由的区别

| 特性 | 撮合 (Match) | 路由 (Route) |
|------|--------------|--------------|
| 调用时机 | 借款前查询 | 借款提交时 |
| 返回结果 | 多个方案 | 单个资方 |
| 业务目的 | 展示选择 | 确定资方 |
| 性能要求 | 较高 | 一般 |
| 准确性 | 参考性 | 决定性 |

---

## 4. 借款试算逻辑 (Trial)

### 4.1 试算目的

根据借款金额、分期期数、利率等参数,计算详细的还款计划,包括:
- 每期还款金额
- 每期本金
- 每期利息
- 每期手续费
- 总还款金额

### 4.2 试算类型

#### 4.2.1 基础试算

**入口**: `/lend/lend_scheme`

**服务**: `ITrialService`, `LoanCoreTrialService`

**流程**:

```
1. 参数校验
   - 借款金额
   - 分期期数
   - 业务类型
   ↓
2. 获取产品配置
   - 产品ID
   - 费率配置
   - 还款方式
   ↓
3. 组装试算请求
   - 转换为FeeCalculator格式
   ↓
4. 调用试算服务
   - 调用feecalculator服务
   - 计算分期计划
   ↓
5. 结果转换
   - 转换为内部格式
   - 补充业务信息
   ↓
6. 返回试算结果
```

**关键逻辑**:

```java
public LeLoanTrialResp trial(LeLoanTrialReq req) {
    // 1. 参数校验
    validator.validateTrialReq(req);

    // 2. 获取产品配置
    ProductSubCdInfo productInfo = productConfigService.getProductInfo(
        req.getAssetBank(), req.getAssetProductId()
    );

    // 3. 组装试算请求
    LoanTrialReq loanTrialReq = assembleLoanTrialReq(req, productInfo);

    // 4. 调用试算服务
    LoanTrialResp loanTrialResp = loanTrialFeignClient.trial(loanTrialReq);
    if (loanTrialResp == null || loanTrialResp.getStagePlanList().isEmpty()) {
        throw new LendException(ErrorRspCode.LOAN_TRIAL_EXCEPTION);
    }

    // 5. 结果转换
    LeLoanTrialResp result = convertTrialResp(loanTrialResp);

    // 6. 补充业务信息
    enrichTrialResp(result, req);

    return result;
}
```

#### 4.2.2 额外费用试算

**服务**: `LoanCoreTrialService.extraFeeTrial()`

**用途**: 在基础试算基础上,增加额外费用的试算。

**逻辑**:

```java
public LeLoanTrialResp extraFeeTrial(LeLoanTrialResp origTrialResp,
                                      String uid,
                                      Integer cutPoint) {
    // 1. 参数校验
    if (origTrialResp == null) {
        throw new IllegalArgumentException("原始试算结果不能为空");
    }

    // 2. 计算额外费用
    // cutPoint: 额外费用计算的分界点
    // 小于cutPoint的部分按原费率
    // 大于cutPoint的部分按额外费率
    int principal = origTrialResp.getPrincipal();
    int extraPart = principal > cutPoint ? principal - cutPoint : 0;
    int extraFee = calculateExtraFee(extraPart, origTrialResp.getExtraFeeRate());

    // 3. 重新组装试算请求(含额外费用)
    LeLoanTrialReq newReq = buildTrialReqWithExtraFee(origTrialResp, extraFee);

    // 4. 调用试算服务
    LeLoanTrialResp newTrialResp = trial(newReq);

    // 5. 保持原有的还款日期等信息
    preserveOriginalInfo(newTrialResp, origTrialResp);

    return newTrialResp;
}
```

**使用场景**:
- 利率优惠活动(部分金额优惠)
- 阶梯式费率
- 特殊产品设计

### 4.3 试算结果

**返回数据结构**:

```json
{
  "principal": 10000,          // 借款本金
  "totalAmount": 11200,        // 总还款金额
  "stage": 12,                 // 分期期数
  "repaymentDate": "2024-12-01", // 首期还款日
  "stagePlanList": [           // 分期计划列表
    {
      "stageNo": 1,            // 期数
      "principal": 833,        // 本期本金
      "interest": 100,         // 本期利息
      "stageTotalAmount": 933, // 本期总金额
      "repaymentDate": "2024-12-01"
    },
    // ... 其他期数
  ],
  "feeRate": "0.06",           // 年化费率
  "repaymentType": "PLAN_REPAY" // 还款方式
}
```

---

## 5. 借款申请流程 (Apply)

### 5.1 申请提交 (lend_submit)

**入口**: `/lend/lend_submit`

**服务**: `LendApplyProxyCommitService`

**流程**:

```
1. 参数校验
   - 必填字段校验
   - 数据格式校验
   - 业务规则校验
   ↓
2. 用户状态检查
   - 检查用户是否被阻断
   - 检查是否有进行中的订单
   - 检查用户额度
   ↓
3. 路由资方(如果未指定)
   - 调用路由服务
   - 获取匹配的资方
   ↓
4. 创建借款申请记录 (LendApply)
   - 生成orderNo
   - 初始化状态为INIT
   - 保存到数据库
   ↓
5. 异步执行BizFlow
   - 提交到业务流程引擎
   - 后台执行审核流程
   ↓
6. 返回提交结果
   - orderNo
   - 提交状态
```

**关键代码**:

```java
public LendSubmitResp lendSubmit(LendSubmitReq req) {
    // 1. 参数校验
    validator.validateSubmitReq(req);

    // 2. 用户状态检查
    checkUserStatus(req.getUid());
    checkExistingOrders(req.getUid());
    checkAvailableLimit(req.getUid(), req.getLendAmount());

    // 3. 路由资方
    AssetBank assetBank;
    if (req.getAssetBank() == null) {
        assetBank = routeAssetBank(req);
    } else {
        assetBank = validateAssetBank(req.getAssetBank());
    }

    // 4. 创建借款申请记录
    LendApply lendApply = createLendApply(req, assetBank);
    lendApplyRepository.insert(lendApply);

    // 5. 异步执行BizFlow
    LendApplyCommitInput input = buildCommitInput(lendApply);
    lendApplyProxyCommitService.commitAsync(input);

    // 6. 返回结果
    return LendSubmitResp.builder()
        .orderNo(lendApply.getOrderNo())
        .status("SUBMIT")
        .build();
}
```

**并发控制**:

```java
// 使用分布式锁防止重复提交
String lockKey = "lend_submit_" + uid;
boolean locked = redisLock.tryLock(lockKey, 10, TimeUnit.SECONDS);
if (!locked) {
    throw new LendException(ErrorRspCode.EXISTS_OTHER_PRECESSING_ORDER_ERROR);
}
try {
    // 执行提交逻辑
} finally {
    redisLock.unlock(lockKey);
}
```

### 5.2 借款确认 (lend_confirm)

**入口**: `/lend/lend_confirm`

**流程**:

```
1. 查询借款申请记录
   ↓
2. 校验订单状态
   - 必须是AUDITED或特定状态
   ↓
3. 验证码校验(如需要)
   - 校验动态验证码
   ↓
4. 触发BizFlow确认流程
   - 创建订单
   - 调用放款
   ↓
5. 返回确认结果
   - 订单号
   - 资方信息
   - 审核状态
```

**关键逻辑**:

```java
public LendConfirmResp lendConfirm(LendConfirmReq req) {
    // 1. 查询借款申请
    LendApply lendApply = findLendApply(req.getUid(), req.getOrderNo());
    if (lendApply == null) {
        throw new LendException(ErrorRspCode.LEND_APPLY_NOT_FOUND);
    }

    // 2. 校验订单状态
    if (!LendApplyStatus.isAudited(lendApply.getApplyStatus())) {
        throw new LendException(ErrorRspCode.LEND_STATUS_ERROR);
    }

    // 3. 验证码校验
    if (needVcodeVerify(lendApply)) {
        verifyVcode(req.getUid(), req.getVcode());
    }

    // 4. 触发确认流程
    LendResult lendResult = executeLendConfirm(lendApply);

    // 5. 返回结果
    return buildLendConfirmResp(lendResult);
}
```

### 5.3 结果轮询 (lend_result)

**入口**: `/lend/lend_result`

**用途**: 客户端轮询查询借款处理结果。

**流程**:

```
1. 查询借款申请记录
   ↓
2. 查询关联订单状态
   ↓
3. 组装返回结果
   - 订单状态
   - 审核结果
   - 放款状态
   - 失败原因
   ↓
4. 返回结果
```

**状态映射**:

| LendApply状态 | 返回状态 | 说明 |
|--------------|---------|------|
| INIT | PROCESSING | 初始化中 |
| SUBMIT | PROCESSING | 已提交 |
| AUDITING | AUDITING | 审核中 |
| AUDIT_PASS | AUDIT_PASS | 审核通过 |
| AUDIT_REJECT | AUDIT_REJECT | 审核拒绝 |
| LENDING | LENDING | 放款中 |
| LENT | SUCCESS | 放款成功 |
| LEND_FAIL | FAIL | 放款失败 |

---

## 6. BizFlow 业务流程引擎

### 6.1 BizFlow概述

BizFlow是借款申请的核心业务流程引擎,负责编排和执行复杂的业务流程。

**关键概念**:
- **Input**: 流程输入数据
- **Context**: 流程上下文,在各节点间传递
- **Process**: 流程处理器,执行具体业务逻辑
- **Output**: 流程输出结果

### 6.2 BizFlow执行流程

```
LendApplyCommitInput (输入)
    ↓
Initialize Context (初始化上下文)
    ↓
Process 1: 参数校验
    ↓
Process 2: 资方路由
    ↓
Process 3: 额度锁定
    ↓
Process 4: 授信审核
    ↓
Process 5: 订单创建
    ↓
Process 6: 风控审核
    ↓
Process 7: 放款处理
    ↓
Output (输出结果)
```

### 6.3 关键Process节点

#### 6.3.1 参数校验 Process

**职责**: 校验输入参数的完整性和合法性。

```java
public void process(LendApplyBo context) {
    // 校验必填字段
    validateRequiredFields(context);

    // 校验字段格式
    validateFieldFormat(context);

    // 校验业务规则
    validateBusinessRules(context);
}
```

#### 6.3.2 资方路由 Process

**职责**: 为借款申请匹配合适的资方。

```java
public void process(LendApplyBo context) {
    // 如果已指定资方,校验资方
    if (context.getAssetBank() != null) {
        validateAssetBank(context.getAssetBank());
    } else {
        // 路由资方
        AssetBank assetBank = routeAssetBank(context);
        context.setAssetBank(assetBank);
    }
}
```

#### 6.3.3 额度锁定 Process

**职责**: 锁定用户额度,防止超额借款。

```java
public void process(LendApplyBo context) {
    // 调用额度服务锁定额度
    LimitLockResult result = limitService.lockLimit(
        context.getUid(),
        context.getLendAmount(),
        context.getOrderNo()
    );

    if (!result.isSuccess()) {
        throw new LendException(ErrorRspCode.EXCEED_LIMIT);
    }

    // 记录锁定信息到context
    context.setLimitLocked(true);
    context.setLimitLockId(result.getLockId());
}
```

#### 6.3.4 授信审核 Process

**职责**: 对用户进行授信审核。

```java
public void process(LendApplyBo context) {
    // 调用decisionflow决策引擎
    CreditAuditRequest request = buildCreditAuditRequest(context);
    CreditAuditResult result = decisionFlowClient.creditAudit(request);

    if (result.getResult() == CreditAuditResultEnum.REJECT) {
        // 审核拒绝,流程终止
        context.setCreditAuditResult(result);
        throw new BusinessException(ErrorRspCode.AUDIT_CANT_LEND);
    }

    // 审核通过,记录结果
    context.setCreditAuditResult(result);
}
```

#### 6.3.5 订单创建 Process

**职责**: 调用loan服务创建订单。

```java
public void process(LendApplyBo context) {
    // 组装创建订单请求
    CreateOrderRequest request = buildCreateOrderRequest(context);

    // 调用loan服务
    CreateOrderResponse response = loanDelegator.createOrder(request);

    if (!response.isSuccess()) {
        throw new LendException(ErrorRspCode.STAGE_ORDER_TRY_ERROR);
    }

    // 记录订单号
    context.setLoanOrderNo(response.getOrderNo());
}
```

#### 6.3.6 风控审核 Process

**职责**: 对订单进行风控审核。

```java
public void process(LendApplyBo context) {
    // 调用realrisk风控服务
    RiskAuditRequest request = buildRiskAuditRequest(context);
    RiskAuditResult result = realRiskClient.audit(request);

    // 异步处理,不阻塞流程
    // 结果通过MQ回调更新
    context.setRiskAuditSubmitted(true);
}
```

#### 6.3.7 放款处理 Process

**职责**: 触发放款流程。

```java
public void process(LendApplyBo context) {
    // 调用loan服务放款
    LendRequest request = buildLendRequest(context);
    LendResult result = loanDelegator.lend(request);

    // 更新借款申请状态
    updateLendApplyStatus(context, LendApplyStatus.LENDING);

    // 记录放款结果
    context.setLendResult(result);
}
```

### 6.4 BizFlow异常处理

**回滚机制**:

```java
try {
    // 执行各个Process
    for (Process process : processes) {
        process.process(context);
    }
} catch (Exception e) {
    // 执行回滚
    rollback(context);
    throw e;
}
```

**回滚操作**:
1. 释放锁定的额度
2. 取消创建的订单
3. 记录失败日志
4. 更新申请状态为失败

---

## 7. 放款逻辑

### 7.1 放款流程

```
订单审核通过
    ↓
准备放款参数
    ↓
调用资方放款接口
    ↓
等待放款结果
    ↓
结果回调处理
    ↓
更新订单状态
    ↓
通知用户
```

### 7.2 放款方式

#### 7.2.1 同步放款

**流程**: 调用资方接口后同步返回结果。

```java
public LendResult syncLend(LendRequest request) {
    // 调用资方接口
    AssetLendResponse response = assetBankClient.lend(request);

    // 处理结果
    if (response.isSuccess()) {
        return LendResult.success(response);
    } else {
        return LendResult.fail(response.getFailReason());
    }
}
```

#### 7.2.2 异步放款

**流程**: 调用资方接口后,通过回调接收结果。

```java
public LendResult asyncLend(LendRequest request) {
    // 调用资方接口
    assetBankClient.lendAsync(request);

    // 返回处理中状态
    return LendResult.processing();
}

// 回调处理
public void handleLendCallback(LendCallbackRequest callback) {
    // 更新订单状态
    updateOrderStatus(callback.getOrderNo(), callback.getStatus());

    // 发送通知
    sendNotification(callback);
}
```

### 7.3 放款失败处理

**失败原因分类**:
1. **用户原因**: 银行卡状态异常、用户信息有误
2. **资方原因**: 资方系统异常、资方额度不足
3. **系统原因**: 系统异常、网络超时

**失败处理策略**:
1. 记录失败日志
2. 释放锁定额度
3. 通知用户失败原因
4. 如果是系统原因,触发重试
5. 如果是资方原因,可能触发二次路由

---

## 8. 优惠券逻辑

### 8.1 优惠券类型

- **减免券**: 减免部分费用
- **折扣券**: 费用打折
- **免息券**: 免除部分利息
- **满减券**: 满足条件后减免

### 8.2 优惠券使用流程

```
1. 查询可用优惠券
   ↓
2. 用户选择优惠券
   ↓
3. 试算(含优惠券)
   ↓
4. 提交借款申请(带优惠券)
   ↓
5. 锁定优惠券
   ↓
6. 放款成功后核销优惠券
```

### 8.3 优惠券校验

**校验规则**:
- 优惠券状态为可用
- 优惠券未过期
- 满足使用条件(金额、期数、业务类型)
- 优惠券未被使用

```java
public boolean validateCoupon(Coupon coupon, LendRequest request) {
    // 状态校验
    if (coupon.getStatus() != CouponStatus.AVAILABLE) {
        return false;
    }

    // 过期校验
    if (coupon.getExpireTime().before(new Date())) {
        return false;
    }

    // 金额校验
    if (request.getLendAmount() < coupon.getMinAmount() ||
        request.getLendAmount() > coupon.getMaxAmount()) {
        return false;
    }

    // 期数校验
    if (!coupon.getSupportedStages().contains(request.getStage())) {
        return false;
    }

    return true;
}
```

---

## 9. 额度管理逻辑

### 9.1 额度类型

- **授信额度**: 用户经过授信审核后获得的总额度
- **可用额度**: 当前可以借款的额度
- **冻结额度**: 已锁定但未放款的额度
- **在途额度**: 已借款但未还款的额度

**关系**:
```
可用额度 = 授信额度 - 冻结额度 - 在途额度
```

### 9.2 额度锁定

**目的**: 防止用户超额借款。

**流程**:
```
1. 检查可用额度
   ↓
2. 锁定额度(冻结)
   ↓
3. 借款成功,转为在途额度
   或
   借款失败,释放冻结额度
```

**实现**:
```java
public LimitLockResult lockLimit(String uid, int amount, String orderNo) {
    // 获取用户额度账户
    LimitAccount account = getLimitAccount(uid);

    // 检查可用额度
    if (account.getAvailableLimit() < amount) {
        return LimitLockResult.fail("额度不足");
    }

    // 使用分布式锁
    String lockKey = "limit_lock_" + uid;
    redisLock.lock(lockKey);
    try {
        // 更新额度
        account.setFrozenLimit(account.getFrozenLimit() + amount);
        account.setAvailableLimit(account.getAvailableLimit() - amount);

        // 保存
        limitAccountRepository.update(account);

        // 记录锁定记录
        saveLimitLockRecord(uid, amount, orderNo);

        return LimitLockResult.success();
    } finally {
        redisLock.unlock(lockKey);
    }
}
```

---

## 10. 监控与告警逻辑

### 10.1 关键监控指标

**业务指标**:
- 借款申请量
- 借款成功率
- 路由成功率
- 各资方放款成功率
- 平均放款时长

**系统指标**:
- 接口响应时间
- 接口错误率
- 数据库慢查询
- 消息队列积压

### 10.2 告警规则

**阈值告警**:
- 接口响应时间 > 3秒
- 错误率 > 5%
- 放款成功率 < 80%

**异常告警**:
- 关键接口连续失败
- 数据库连接异常
- 消息队列消费异常

---

## 11. 业务规则总结

### 11.1 借款限制规则

1. **单笔限额**: 根据业务类型和用户等级
2. **最小借款额**: 通常500-1000元
3. **分期限制**: 支持的分期期数(3/6/9/12/18/24期)
4. **频率限制**: 24小时内最多申请次数

### 11.2 风控规则

1. **黑名单拦截**: 命中黑名单直接拒绝
2. **综合评分**: 评分低于阈值拒绝
3. **多头借贷**: 同时在多个平台借款
4. **欺诈检测**: 设备指纹、行为分析

### 11.3 业务优先级

1. **用户体验** > 业务规则
2. **风险控制** > 放款速度
3. **资方成本** > 系统成本
4. **长期收益** > 短期收益

---

## 12. 扩展阅读

- [API接口文档](api.md)
- [架构设计文档](architecture.md)
- [错误码文档](errcode.md)
- [业务枚举文档](business-enums.md)
