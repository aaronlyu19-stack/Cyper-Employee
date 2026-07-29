# 客户中心业务逻辑文档

## 概述

本文档详细描述了客户中心系统中客户创建、更新和注销的核心业务逻辑，重点说明各种业务场景下可能出现的失败情况及其处理机制。

## 1. 客户创建业务逻辑

### 1.1 业务流程概述

客户创建采用两阶段处理模式：

1. **预创建阶段** (`preCreate`)：进行业务校验和数据预处理
2. **正式创建阶段** (`create`)：执行实际的客户信息创建

### 1.2 预创建阶段 (preCreate)

#### 核心实现

-   **服务类**：`CustomerServiceImpl.preCreate()`
-   **校验类**：`CustomerVerify.customerPreCreateVerify()`

#### 业务流程

```
1. 数据预处理 (createReqPreProcess)
   ├── 日期格式转换
   └── 请求参数标准化

2. 业务校验 (customerPreCreateVerify)
   ├── 用户存在性校验
   ├── 应用场景校验
   └── 证件号码校验

3. 返回预创建结果
```

#### 预创建失败场景详解

##### 1.2.1 用户已存在校验失败

-   **校验项**：`UserExistVerifyItem`
-   **失败条件**：系统中已存在相同 UID 的客户记录
-   **错误码**：`USER_EXIST`
-   **业务影响**：阻止重复创建客户，保证数据唯一性

##### 1.2.2 应用场景校验失败

-   **校验项**：`ApplicationSceneVerifyItem`
-   **失败条件**：请求中的应用场景不在系统允许的范围内
-   **错误码**：`APPLICATION_SCENE_INVALID`
-   **业务影响**：确保客户创建来源的合法性

##### 1.2.3 证件号码校验失败

-   **校验项**：`CertificateNoExistVerifyItem`
-   **失败条件**：
    -   证件号码格式不正确
    -   证件号码已被其他客户使用
    -   证件类型与号码不匹配
-   **错误码**：`CERTIFICATE_NO_INVALID` / `CERTIFICATE_NO_EXIST`
-   **业务影响**：防止身份信息冲突，确保实名制要求

### 1.3 正式创建阶段 (create)

#### 核心实现

-   **服务类**：`CustomerServiceImpl.create()`
-   **校验类**：`CustomerVerify.customerCreateVerify()`

#### 业务流程

```
1. 创建校验 (customerCreateVerify)
   ├── 用户存在性校验
   ├── 应用场景校验
   └── 证件号码有效性校验

2. 客户主信息创建
   ├── 生成客户编号 (generateCustomerNo)
   ├── 创建客户主表记录 (createCustomerMainInfo)
   └── 设置客户状态和实名状态

3. 渠道信息处理 (createCustomerChannelInfo)

4. 联系信息处理 (createCustomerContactInfo)

5. 工作信息处理 (createCustomerWorkInfo)

6. 银行卡实名服务调用 (realName)
```

#### 失败场景详解

##### 1.3.1 客户编号生成失败

-   **服务类**：`CustomerNoService.generateCustomerNo()`
-   **失败条件**：
    -   客户号生成规则配置错误
    -   数据库序列异常
    -   并发冲突导致编号重复
-   **业务影响**：无法为客户分配唯一标识

##### 1.3.2 客户主信息创建失败

-   **服务类**：`CustomerMainServiceImpl.createCustomer()`
-   **失败条件**：
    -   数据库连接异常
    -   必填字段缺失或格式错误
    -   数据库约束冲突
-   **业务影响**：客户基础信息无法入库

##### 1.3.3 联系信息创建失败

-   **服务类**：`CustomerContactServiceImpl.createCustomerContactInfo()`
-   **校验类**：`CustomerContactVerify.customerMobileAddVerify()`
-   **失败条件**：
    -   手机号格式不正确
    -   客户状态为已注销
    -   联系地址信息不完整
-   **业务影响**：影响后续客户联系和服务

##### 1.3.4 银行卡实名校验失败

-   **失败条件**：
    -   银行卡号与身份信息不匹配
    -   银行卡状态异常（冻结、注销等）
    -   第三方实名服务不可用
-   **业务影响**：影响客户的金融服务使用

## 2. 客户更新业务逻辑

### 2.1 业务流程概述

客户更新支持两种主要场景：

1. **个人信息更新** (`updateInfo`)：更新基本信息、学历、收入等
2. **证件信息更新** (`updateCustomerCertificate`)：更新身份证件相关信息

### 2.2 个人信息更新 (updateInfo)

#### 核心实现

-   **服务类**：`CustomerServiceImpl.updateInfo()`
-   **校验类**：`CustomerVerify.customerUpdateVerify()`

#### 业务流程

```
1. 数据预处理
2. 更新校验 (customerUpdateVerify)
3. 客户主信息更新 (updateCustomer)
4. 渠道信息更新
5. 哈希值更新
6. 地址信息处理
```

#### 个人信息更新失败场景详解

##### 2.2.1 客户状态校验失败

-   **校验项**：客户状态检查
-   **失败条件**：客户状态为 `CLOSED`（已注销）
-   **错误码**：`CUSTOMER_STATUS_CLOSE_ERROR`
-   **业务影响**：已注销客户无法进行信息更新

##### 2.2.2 UID 一致性校验失败

-   **校验项**：UID 匹配检查
-   **失败条件**：请求中的 UID 与数据库记录不一致
-   **错误码**：`UID_INCONSISTENT`
-   **业务影响**：防止跨客户的数据篡改

##### 2.2.3 收入限制校验失败

-   **校验项**：收入范围检查
-   **失败条件**：收入金额超出系统设定的合理范围
-   **错误码**：`INCOME_LIMIT_EXCEEDED`
-   **业务影响**：确保收入信息的合理性

### 2.3 证件信息更新 (updateCustomerCertificate)

#### 核心实现

-   **服务类**：`CustomerServiceImpl.updateCustomerCertificate()`
-   **校验类**：`CustomerVerify.customerCertificateUpdateVerify()`

#### 业务流程

```
1. 数据预处理 (certificateUpdateReqPreProcess)
2. 证件更新校验 (customerCertificateUpdateVerify)
3. 客户主表更新
4. 渠道信息更新
5. 哈希值更新
6. 地址信息保存
```

#### 证件更新失败场景详解

##### 2.3.1 证件号码不可变校验失败

-   **校验项**：证件号码一致性检查
-   **失败条件**：尝试修改不允许变更的证件号码
-   **错误码**：`CERTIFICATE_NO_UNCHANGEABLE`
-   **业务影响**：保护客户身份信息的稳定性

##### 2.3.2 UID 校验失败

-   **校验项**：UID 有效性检查
-   **失败条件**：UID 格式不正确或不存在
-   **错误码**：`UID_INVALID`
-   **业务影响**：确保更新操作的目标客户正确

## 3. 客户注销业务逻辑

### 3.1 业务流程概述

客户注销采用多系统并发校验机制，确保客户在各个业务系统中都满足注销条件后才能执行注销操作。

### 3.2 注销校验体系

#### 核心实现

-   **服务类**：`CustomerCloseService`
-   **校验接口**：`CloseCheckServiceInterface`

#### 校验系统列表

```
1. 账务校验 (LoanCheckService)
2. 运营工单校验 (AOTaskCheckService)
3. 轻资产校验 (LightLoanCheckService)
4. 闪付退款校验 (FlashPayRefundCheckService)
5. 未入账订单校验 (UnrecordedLendCheckService)
6. 超额支付校验 (OverPayCheckService)
7. VIP权益校验 (VipBenefitCheckService)
8. 审核状态校验 (AuditStatusCheckService)
```

### 3.3 并发校验机制

#### 业务流程

```
1. 灰度开关检查
2. 并发执行各系统校验
3. 校验结果汇总
4. 强校验失败检查
5. 执行注销操作或返回失败信息
```

### 3.4 客户注销-各系统校验场景

#### 3.4.1 账务校验失败 (LoanCheckService)

##### 数禾主体校验

-   **校验服务**：`UserCancellationCheckClient.loanSummaryForCancellation()`
-   **失败条件**：
    -   存在未结清的贷款订单
    -   有待返现金额未处理
    -   账务状态异常
-   **业务影响**：确保客户无未完成的金融业务

##### 小贷/中禾信主体校验

-   **校验服务**：`LoanClient.loanSummaryForCancellation()`
-   **失败条件**：
    -   存在活跃贷款订单 (`ActiveLoanDetail`)
    -   有未完成的退款订单 (`RebateOrder`)
    -   未结清金额大于 0
-   **业务影响**：防止带债注销，保护资金安全

#### 3.4.2 轻资产校验失败 (LightLoanCheckService)

-   **校验服务**：`FundWallFeignClient.checkLightAssetUserCanDeregister()`
-   **失败条件**：
    -   存在在贷订单
    -   有在途件未处理完成
    -   轻资产业务状态异常
-   **业务影响**：确保轻资产业务完整性

#### 3.4.3 运营工单校验失败 (AOTaskCheckService)

-   **校验服务**：`WorkOrderManageFeignClient`
-   **失败条件**：
    -   存在未终态的运营工单
    -   有待处理的客服工单
    -   投诉处理未完成
-   **业务影响**：确保客户服务问题得到妥善处理

#### 3.4.4 审核状态校验失败 (AuditStatusCheckService)

-   **校验服务**：`RiskbizcoreFeignClient`
-   **失败条件**：
    -   存在进行中的风险审核流程
    -   审核状态为待处理
    -   风控决策未完成
-   **业务影响**：确保风险控制流程完整

#### 3.4.5 闪付退款校验失败 (FlashPayRefundCheckService)

-   **失败条件**：
    -   存在待处理的闪付退款
    -   退款流程未完成
    -   退款金额未到账
-   **业务影响**：保护客户资金权益

#### 3.4.6 未入账订单校验失败 (UnrecordedLendCheckService)

-   **校验服务**：`LendViewFeignClient`
-   **失败条件**：
    -   存在未终态的未入账订单
    -   放款流程未完成
    -   账务处理异常
-   **业务影响**：确保账务数据完整性

#### 3.4.7 超额支付校验失败 (OverPayCheckService)

-   **失败条件**：
    -   存在超额支付金额
    -   超付资金未处理
    -   退款流程未启动
-   **业务影响**：保护客户资金安全

#### 3.4.8 VIP 权益校验失败 (VipBenefitCheckService)

-   **失败条件**：
    -   存在未使用的 VIP 权益
    -   会员服务未到期
    -   权益退款未处理
-   **业务影响**：保护客户会员权益

### 3.5 注销执行阶段

#### 核心实现

-   **服务类**：`CustomerCloseService.closeCustomerAction()`
-   **事务管理**：确保客户和银行卡同时注销

#### 业务流程

```
1. 客户状态更新为 CLOSED
2. 银行卡状态同步更新
3. 发送注销消息通知
4. 记录操作日志
```

#### 其他失败场景

-   **数据库事务失败**：客户或银行卡状态更新异常
-   **消息发送失败**：注销通知无法发送到下游系统
-   **并发冲突**：多个注销请求同时执行

## 4. 通用失败处理机制

### 4.1 异常处理策略

-   **业务异常**：返回具体错误码和错误信息
-   **系统异常**：记录详细日志，返回通用错误信息
-   **并发异常**：重试机制或返回冲突提示

### 4.2 日志记录规范

-   **操作日志**：记录关键业务操作的执行情况
-   **错误日志**：详细记录异常信息和上下文
-   **审计日志**：记录敏感操作的完整轨迹

### 4.3 监控告警

-   **业务指标监控**：成功率、失败率、响应时间
-   **异常告警**：关键业务异常实时告警
-   **容量监控**：系统负载和性能指标

## 5. 最佳实践建议

### 5.1 开发建议

1. **校验前置**：在业务操作前进行充分的数据校验
2. **事务管理**：确保数据一致性，合理使用数据库事务
3. **异常处理**：提供清晰的错误信息，便于问题定位
4. **日志记录**：记录关键操作和异常情况

### 5.2 运维建议

1. **监控完善**：建立完整的业务监控体系
2. **告警及时**：关键异常及时告警通知
3. **容量规划**：根据业务增长合理规划系统容量
4. **故障恢复**：建立快速故障恢复机制

### 5.3 测试建议

1. **单元测试**：覆盖各种业务场景和异常情况
2. **集成测试**：验证系统间的协作正确性
3. **压力测试**：验证系统在高负载下的稳定性
4. **故障演练**：定期进行故障场景演练

---

## 文档版本信息

-   文档版本：1.0.0
-   最后更新：2025 年 10 月
-   负责人：吕旭东、林选伟
