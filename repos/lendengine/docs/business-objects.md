# 业务对象总结文档

## 概述

本文档总结 LendEngine 借款引擎的核心业务对象、数据模型和关键结构,帮助开发人员快速理解系统的业务实体。

---

## 1. 核心业务对象

### 1.1 借款申请对象 (LendApply)

**对应表**: `t_lend_apply`

**业务含义**: 用户发起的每一次借款申请记录。

**生命周期**:
```
创建(INIT) → 提交(SUBMIT) → 审核中(AUDITING)
    → 审核通过(AUDIT_PASS) / 审核拒绝(AUDIT_REJECT)
    → 放款中(LENDING) → 已放款(LENT) / 放款失败(LEND_FAIL)
```

**核心属性**:

| 属性 | 类型 | 说明 | 业务规则 |
|-----|------|------|---------|
| lendApplyNo | String | 申请编号 | 全局唯一,系统生成 |
| uid | String | 用户ID | 必填,关联用户 |
| orderNo | String | 核心订单号 | 审核通过后生成 |
| bizSerial | String | 业务序列号 | 全局唯一,业务流水号 |
| bizType | String | 业务类型 | CASH/BALANCE_TRANSFER等 |
| lendType | String | 借款类型 | 借款/预借款 |
| applyStatus | String | 申请状态 | 状态机驱动 |
| lendAmount | Integer | 借款金额 | 单位:分,最小值根据产品配置 |
| stage | Integer | 分期数 | 3/6/9/12/18/24期 |
| assetBank | String | 资方银行 | 路由确定 |
| assetProductId | String | 资方产品ID | 路由确定 |
| lendCardId | String | 借款卡ID | 用户选择 |
| repayCardId | String | 还款卡ID | 用户选择 |
| source | String | 申请来源 | APP/H5/小程序等 |
| couponId | String | 优惠券ID | 可选 |
| holdTime | DateTime | Hold时间 | 被暂停处理的时间点 |
| extNo | String | 扩展字段码 | 关联t_extension |

**关键业务方法**:
- `isAudited()`: 是否已审核
- `canConfirm()`: 是否可以确认
- `isSuccess()`: 是否放款成功
- `isFailed()`: 是否失败

---

### 1.2 放款记录对象 (LendRecord)

**对应表**: `t_lend_record`

**业务含义**: 实际发生的放款记录,一个申请可能对应多条放款记录(如分批放款)。

**核心属性**:

| 属性 | 类型 | 说明 | 业务规则 |
|-----|------|------|---------|
| bizSerial | String | 业务序列号 | 关联LendApply |
| uid | String | 用户ID | - |
| orderNo | String | 核心订单号 | - |
| assetBank | String | 资方银行 | - |
| assetProductId | String | 资方产品 | - |
| lendStatus | String | 放款状态 | PENDING/SUCCESS/FAIL |
| lendAmount | Integer | 放款金额 | 单位:分 |
| lendSnapshot | String | 放款快照 | JSON格式,记录放款时完整信息 |
| lendCardId | String | 借款卡ID | - |
| fundTag | String | 资金标签 | 资金来源标识 |

**快照内容** (lendSnapshot JSON):
```json
{
  "lendApply": {...},           // 申请信息快照
  "trialResult": {...},         // 试算结果快照
  "userInfo": {...},            // 用户信息快照
  "assetBankInfo": {...},       // 资方信息快照
  "timestamp": "2024-01-01T12:00:00"
}
```

---

### 1.3 借款交易对象 (LendTrans)

**对应表**: `t_lend_trans`

**业务含义**: 借款过程中产生的交易流水,包括放款、还款等操作。

**核心属性**:

| 属性 | 类型 | 说明 | 业务规则 |
|-----|------|------|---------|
| lendTransId | String | 交易ID | 全局唯一,对应loan系统trans_log_id |
| uid | String | 用户ID | - |
| orderNo | String | 订单号 | - |
| bizType | String | 业务类型 | - |
| cardBankName | String | 银行名称 | - |
| cardNo | String | 银行卡号 | 脱敏存储 |
| transTime | DateTime | 交易时间 | - |
| lendAmount | Integer | 交易金额 | 单位:分 |
| totalStage | Integer | 总期数 | - |
| transStatus | String | 交易状态 | INIT/PROCESSING/SUCCESS/FAIL |
| accountType | String | 账户类型 | BT/TT_CREDITED/TT_NO_CREDIT |

**扩展属性**: 通过 `t_lend_trans_extend` 表存储

---

### 1.4 大字段扩展对象 (Extension)

**对应表**: `t_extension`

**业务含义**: 存储业务对象的扩展字段,避免主表字段过多。

**核心属性**:

| 属性 | 类型 | 说明 | 业务规则 |
|-----|------|------|---------|
| extNo | String | 扩展编码 | 全局唯一 |
| content | String | 扩展内容 | JSON格式 |
| riskTeFlag | String | 风控实时交易码 | 虚拟列 |
| applyPrincipal | Long | 使用券前金额 | 虚拟列 |

**常见扩展字段**:
```json
{
  "teFlag": "TE001",              // 风控实时交易码
  "applyPrincipal": 1000000,      // 使用券前申请金额(分)
  "originalFeeRate": "0.12",      // 原始费率
  "discountInfo": {...},          // 优惠信息
  "routeInfo": {...},             // 路由信息
  "riskInfo": {...},              // 风控信息
  "customFields": {...}           // 自定义字段
}
```
---

### 1.6 阻断借款对象 (BlockLend)

**对应表**: `t_block_lend`

**业务含义**: 因异常情况被阻断的借款申请,需要人工介入处理。

**核心属性**:

| 属性 | 类型 | 说明 | 业务规则 |
|-----|------|------|---------|
| orderNo | String | 订单号 | - |
| assetBank | String | 资方银行 | - |
| assetBankBizSerial | String | 资方业务凭证号 | 唯一标识 |
| blockStatus | String | 阻塞状态 | PENDING/PROCESSING/RESOLVED |
| blockDesc | String | 阻塞说明 | 阻塞原因描述 |
| blockHandleType | String | 处理方式 | MANUAL/AUTO/IGNORE |
| handleMsg | String | 处理说明 | 处理结果说明 |
| lendSource | String | 借款来源 | - |

**常见阻断场景**:
- 资方系统异常
- 订单状态不一致
- 支付通道异常
- 用户信息异常
- 风控拦截

---

## 2. 业务对象模型 (BO)

### 2.1 试算结果对象 (TrialResult)

**位置**: `lendengine-common/src/main/java/cn/caijiajia/lendengine/common/bo/`

**业务含义**: 借款试算的结果,包含分期计划和费用详情。

**核心属性**:

| 属性 | 类型 | 说明 |
|-----|------|------|
| principal | Integer | 借款本金(分) |
| totalAmount | Integer | 总还款金额(分) |
| stage | Integer | 分期期数 |
| repaymentDate | Date | 首期还款日 |
| stagePlanList | List<StagePlan> | 分期计划列表 |
| feeRate | String | 年化费率 |
| repaymentType | String | 还款方式 |
| customerIrr | String | 客户IRR |

**分期计划对象** (StagePlan):
```java
{
  "stageNo": 1,                   // 期数
  "principal": 83333,             // 本期本金(分)
  "interest": 10000,              // 本期利息(分)
  "fee": 5000,                    // 本期手续费(分)
  "stageTotalAmount": 98333,      // 本期应还总额(分)
  "repaymentDate": "2024-02-01",  // 本期还款日
  "remainPrincipal": 916667       // 剩余本金(分)
}
```

---

### 2.2 路由结果对象 (RouteResult)

**业务含义**: 借款路由的结果,包含匹配的资方信息。

**核心属性**:

| 属性 | 类型 | 说明 |
|-----|------|------|
| assetBank | String | 资方银行编码 |
| assetProductId | String | 资方产品ID |
| routeStrategy | String | 路由策略 |
| matchScore | Integer | 匹配分数 |
| routeReason | String | 路由原因 |

---

### 2.3 用户额度对象 (UserLimit)

**业务含义**: 用户的授信额度信息。

**核心属性**:

| 属性 | 类型 | 说明 |
|-----|------|------|
| uid | String | 用户ID |
| totalLimit | Integer | 总授信额度(分) |
| availableLimit | Integer | 可用额度(分) |
| frozenLimit | Integer | 冻结额度(分) |
| usedLimit | Integer | 已用额度(分) |

**额度计算**:
```
可用额度 = 总授信额度 - 冻结额度 - 已用额度
```

---

### 2.4 优惠券对象 (Coupon)

**业务含义**: 用户可使用的优惠券信息。

**核心属性**:

| 属性 | 类型 | 说明 |
|-----|------|------|
| couponId | String | 优惠券ID |
| couponType | String | 优惠券类型 |
| couponName | String | 优惠券名称 |
| discountAmount | Integer | 优惠金额(分) |
| discountRate | String | 优惠比例 |
| minAmount | Integer | 最小使用金额 |
| maxAmount | Integer | 最大使用金额 |
| supportedStages | List<Integer> | 支持的分期 |
| expireTime | DateTime | 过期时间 |
| status | String | 状态 |

---

### 2.5 银行卡对象 (UserCard)

**业务含义**: 用户绑定的银行卡信息。

**核心属性**:

| 属性 | 类型 | 说明 |
|-----|------|------|
| cardId | String | 卡ID |
| uid | String | 用户ID |
| cardNo | String | 卡号(脱敏) |
| bankCode | String | 银行编码 |
| bankName | String | 银行名称 |
| cardType | String | 卡类型(借记卡/贷记卡) |
| bindStatus | String | 绑定状态 |

---

## 3. 请求响应对象 (DTO)

### 3.1 请求对象基类 (BaseReq)

**位置**: `lendengine-common/src/main/java/cn/caijiajia/lendengine/common/req/`

**通用字段**:

| 属性 | 类型 | 说明 |
|-----|------|------|
| uid | String | 用户ID |
| source | String | 请求来源 |
| channel | String | 渠道 |
| requestId | String | 请求ID(幂等) |

### 3.2 响应对象基类 (BaseResp)

**位置**: `lendengine-common/src/main/java/cn/caijiajia/lendengine/common/resp/`

**通用字段**:

| 属性 | 类型 | 说明 |
|-----|------|------|
| code | Integer | 响应码 |
| msg | String | 响应消息 |
| success | Boolean | 是否成功 |

### 3.3 主要请求对象

#### 3.3.1 借款提交请求 (LendSubmitReq)

```java
{
  "uid": "USER123",
  "bizType": "CASH",
  "lendAmount": 100000,           // 1000元
  "stage": 12,
  "lendCardId": "CARD001",
  "repayCardId": "CARD001",
  "couponId": "COUPON001",
  "lendPurpose": "消费",
  "source": "APP"
}
```

#### 3.3.2 借款试算请求 (LendSchemeReq)

```java
{
  "uid": "USER123",
  "bizType": "CASH",
  "lendAmount": 100000,
  "stage": 12,
  "assetBank": "BANK_A",
  "assetProductId": "PRODUCT_001",
  "couponId": "COUPON001"
}
```

#### 3.3.3 路由请求 (LendRouteReq)

```java
{
  "uid": "USER123",
  "bizType": "CASH",
  "lendAmount": 100000,
  "stage": 12,
  "source": "APP"
}
```

---

## 4. 领域对象 (Domain)

### 4.1 领域对象位置

**位置**: `lendengine/src/main/java/cn/caijiajia/lendengine/domain/`

**说明**: 与数据库表一一对应的实体对象,通过MyBatis映射。

### 4.2 对象关系映射

```
Domain Object (领域对象)
    ↕ (MyBatis Mapper)
Database Table (数据库表)
    ↕ (Repository封装)
Business Object (业务对象)
```

### 4.3 常用领域对象

- `LendApply`: t_lend_apply
- `LendRecord`: t_lend_record
- `LendTrans`: t_lend_trans
- `Extension`: t_extension
- `BlockLend`: t_block_lend

---

## 5. 业务常量和枚举

### 5.1 业务类型 (BizTypeCode)

详见: [业务枚举文档](business-enums.md#1-业务类型枚举-biztypecode)

**主要类型**:
- `CASH`: 现金贷
- `BALANCE_TRANSFER`: 余额代偿
- `LARGE_LOAN`: 大额贷
- `FLASH_PAY`: 闪付
- `BUSINESS_LOAN`: 小微业主贷
- `HB_IMPREST`: 备用金
- `API_ASSET`: API重资产
- `API_LIGHT`: API轻资产

### 5.2 申请状态 (LendApplyStatus)

```java
public enum LendApplyStatus {
    INIT,           // 初始化
    SUBMIT,         // 已提交
    AUDITING,       // 审核中
    AUDIT_PASS,     // 审核通过
    AUDIT_REJECT,   // 审核拒绝
    LENDING,        // 放款中
    LENT,           // 已放款
    LEND_FAIL       // 放款失败
}
```

### 5.3 还款方式 (RepaymentEnum)

- `ANY_REPAY`: 随借随还
- `PLAN_REPAY`: 分期还款
- `FREE_REPAY`: 灵活还款

### 5.4 资产类型 (AssetTypeEnum)

- `HEAVY`: 重资产
- `LIGHT`: 轻资产

---

## 6. 对象转换规范

### 6.1 转换层次

```
Controller (接收请求)
    ↓ (DTO → BO)
Service (业务处理)
    ↓ (BO → Domain)
Repository (数据访问)
    ↓ (Domain ↔ Table)
Database (数据存储)
```

### 6.2 转换工具

**ModelMapper**: 用于对象之间的属性映射

```java
// DTO → BO
LendApplyBo bo = modelMapper.map(req, LendApplyBo.class);

// BO → Domain
LendApply domain = modelMapper.map(bo, LendApply.class);

// Domain → BO
LendApplyBo bo = modelMapper.map(domain, LendApplyBo.class);
```

### 6.3 手动转换

对于复杂转换,使用Builder模式:

```java
public LendApplyBo convert(LendSubmitReq req) {
    return LendApplyBo.builder()
        .uid(req.getUid())
        .bizType(req.getBizType())
        .lendAmount(req.getLendAmount())
        .stage(req.getStage())
        .source(req.getSource())
        .applyTime(new Date())
        .applyStatus(LendApplyStatus.INIT.name())
        .build();
}
```

---

## 7. 对象生命周期

### 7.1 借款申请对象生命周期

```
1. 创建阶段
   - Controller接收请求 (DTO)
   - 转换为业务对象 (BO)
   - 初始化状态为 INIT

2. 路由阶段
   - 路由服务匹配资方
   - 更新 assetBank 和 assetProductId

3. 审核阶段
   - 状态变更为 AUDITING
   - 调用审核服务
   - 状态变更为 AUDIT_PASS 或 AUDIT_REJECT

4. 放款阶段
   - 状态变更为 LENDING
   - 调用放款服务
   - 状态变更为 LENT 或 LEND_FAIL

5. 持久化阶段
   - BO 转换为 Domain
   - 通过 Repository 保存到数据库
```

### 7.2 事件对象生命周期

```
1. 创建事件
   - 设置 eventType 和 eventData
   - 设置 nextHandleTime
   - 状态为 NO (未处理)

2. 等待处理
   - 定时任务扫描 nextHandleTime
   - 到期事件进入处理队列

3. 处理中
   - 状态变更为 PROCESSING
   - 执行事件处理逻辑
   - handledTimes + 1

4. 处理结果
   成功: handled = YES, finishTime = now
   失败: 重新设置 nextHandleTime (延迟重试)

5. 归档
   - 完成的事件迁移到 t_event_his
   - 从 t_event 删除
```

---

## 8. 数据校验

### 8.1 参数校验

使用 JSR-303 / Hibernate Validator:

```java
public class LendSubmitReq {
    @NotBlank(message = "用户ID不能为空")
    private String uid;

    @NotBlank(message = "业务类型不能为空")
    private String bizType;

    @Min(value = 50000, message = "借款金额不能小于500元")
    @Max(value = 10000000, message = "借款金额不能超过100000元")
    private Integer lendAmount;

    @NotNull(message = "分期数不能为空")
    private Integer stage;
}
```

### 8.2 业务校验

在Service层进行业务规则校验:

```java
public void validateLendApply(LendApplyBo bo) {
    // 检查用户状态
    if (userService.isBlocked(bo.getUid())) {
        throw new BizException("用户已被拉黑");
    }

    // 检查额度
    if (!limitService.hasEnoughLimit(bo.getUid(), bo.getLendAmount())) {
        throw new BizException("用户额度不足");
    }

    // 检查产品配置
    if (!productService.supports(bo.getBizType(), bo.getStage())) {
        throw new BizException("不支持的分期数");
    }
}
```

---

## 9. 最佳实践

### 9.1 对象创建

**使用Builder模式**:

```java
LendApplyBo lendApply = LendApplyBo.builder()
    .uid(uid)
    .bizType(bizType)
    .lendAmount(lendAmount)
    .stage(stage)
    .applyTime(new Date())
    .applyStatus(LendApplyStatus.INIT.name())
    .versionNumber(1)
    .build();
```

### 9.2 对象更新

**使用乐观锁**:

```java
public void updateApplyStatus(String lendApplyNo, String newStatus) {
    LendApply lendApply = lendApplyMapper.selectByApplyNo(lendApplyNo);

    lendApply.setApplyStatus(newStatus);
    lendApply.setUpdatedAt(new Date());

    int rows = lendApplyMapper.updateWithVersion(lendApply);
    if (rows == 0) {
        throw new ConcurrentModificationException("订单已被其他操作修改");
    }
}
```

### 9.3 扩展字段使用

**JSON序列化/反序列化**:

```java
// 创建扩展字段
Map<String, Object> extData = new HashMap<>();
extData.put("teFlag", "TE001");
extData.put("applyPrincipal", 1000000);
extData.put("routeInfo", routeResult);

String extNo = generateExtNo();
Extension extension = new Extension();
extension.setExtNo(extNo);
extension.setContent(JSON.toJSONString(extData));
extensionMapper.insert(extension);

// 读取扩展字段
Extension extension = extensionMapper.selectByExtNo(extNo);
Map<String, Object> extData = JSON.parseObject(
    extension.getContent(),
    new TypeReference<Map<String, Object>>(){}
);
String teFlag = (String) extData.get("teFlag");
```

---

## 10. 扩展阅读

- [数据库表结构文档](database-schema.md) - 详细的表结构定义
- [业务逻辑文档](business-logic.md) - 业务对象如何在业务流程中使用
- [业务枚举文档](business-enums.md) - 完整的枚举值定义
- [API接口文档](api.md) - 请求响应对象的接口定义
- [架构设计文档](architecture.md) - 对象在系统架构中的位置
