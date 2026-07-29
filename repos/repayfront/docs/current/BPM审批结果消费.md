# BPM审批结果消费


## 功能说明

BPM审批结果消费功能用于处理来自BPM系统的审批结果回调。当用户提交提前结清审核或审核策略变更时,如果需要人工审批,会提交到BPM系统。审批完成后,BPM系统通过MQ回调通知repayfront系统,repayfront通过消费者处理审批结果并更新业务数据。

目前支持两种BPM审批结果:
1. **审核策略更新审批**: 处理审核策略变更的审批结果
2. **提前结清申请审批**: 处理用户提前结清申请的审批结果

## 消费者列表

| 消费者名称 | Topic | Consumer Group | 说明 |
|-----------|-------|----------------|------|
| AuditPolicyUpdateConsumer | repay_audit_bpm_result | repay_audit_policy_update_group | 消费审核策略更新BPM审批结果 |
| RepayAuditSubmitConsumer | repay_audit_bpm_result | repay_audit_submit_group | 消费提前结清申请BPM审批结果 |

## 消息体结构

### MQ消息 (RepayAuditBpmResultMsg)

**消息类**: `cn.caijiajia.repayfront.middleware.mq.consumer.dto.RepayAuditBpmResultMsg`

| 字段 | 类型 | 必填 | 说明 |
|-----|------|------|------|
| startUid | String | 是 | 工单发起人的uid |
| orderNo | String | 是 | BPM订单号 |
| bizSerial | String | 是 | 业务流水号 |
| operator | String | 是 | 审批人姓名 |
| startName | String | 是 | 发起人姓名 |
| status | String | 是 | 当前工单状态 |

**状态枚举 (BpmStatus)**

| 状态值 | 说明 |
|-------|------|
| STATUS_APPROVED | 审批通过 |
| STATUS_REJECTED | 审批拒绝 |
| STATUS_EXPIRED | 审批过期 |

## 核心流程

### 1. 审核策略更新审批结果消费流程

```mermaid
flowchart TD
    Start[接收MQ消息] --> ValidateMsg{消息校验}
    ValidateMsg -->|校验失败| LogError[记录错误日志]
    ValidateMsg -->|校验成功| ConvertInput[转换为BpmResultMsgInput]

    ConvertInput --> BuildInput[构建BpmResultMsgInput]
    BuildInput --> CallService[调用IBpmResultService]

    CallService --> CheckStatus{检查审批状态}
    CheckStatus -->|STATUS_APPROVED| ApprovedFlow[审批通过流程]
    CheckStatus -->|STATUS_REJECTED| RejectedFlow[审批拒绝流程]
    CheckStatus -->|STATUS_EXPIRED| ExpiredFlow[审批过期流程]

    ApprovedFlow --> UpdatePolicyApproved[更新策略状态为ONLINE]
    RejectedFlow --> UpdatePolicyRejected[记录拒绝原因]
    ExpiredFlow --> UpdatePolicyExpired[记录过期状态]

    UpdatePolicyApproved --> LogSuccess[记录成功日志]
    UpdatePolicyRejected --> LogSuccess
    UpdatePolicyExpired --> LogSuccess

    LogError --> End[结束]
    LogSuccess --> End

    subgraph Service层处理
    CallService
    CheckStatus
    ApprovedFlow
    RejectedFlow
    ExpiredFlow
    UpdatePolicyApproved
    UpdatePolicyRejected
    UpdatePolicyExpired
    end
```

### 2. 提前结清申请审批结果消费流程

```mermaid
flowchart TD
    Start[接收MQ消息] --> ValidateMsg{消息校验}
    ValidateMsg -->|校验失败| LogError[记录错误日志]
    ValidateMsg -->|校验成功| ConvertInput[转换为BpmResultMsgInput]

    ConvertInput --> BuildInput[构建BpmResultMsgInput]
    BuildInput --> CallService[调用IBpmResultService]

    CallService --> CheckStatus{检查审批状态}
    CheckStatus -->|STATUS_APPROVED| ApprovedFlow[审批通过流程]
    CheckStatus -->|STATUS_REJECTED| RejectedFlow[审批拒绝流程]
    CheckStatus -->|STATUS_EXPIRED| ExpiredFlow[审批过期流程]

    ApprovedFlow --> UpdateAuditRecordApproved[更新audit_record状态为ACCEPTED]
    RejectedFlow --> UpdateAuditRecordRejected[更新audit_record状态为REJECTED]
    ExpiredFlow --> UpdateAuditRecordExpired[更新audit_record状态为EXPIRED]

    UpdateAuditRecordApproved --> NotifyUser1[通知用户审批通过]
    UpdateAuditRecordRejected --> NotifyUser2[通知用户审批拒绝]
    UpdateAuditRecordExpired --> NotifyUser3[通知用户审批过期]

    NotifyUser1 --> LogSuccess[记录成功日志]
    NotifyUser2 --> LogSuccess
    NotifyUser3 --> LogSuccess

    LogError --> End[结束]
    LogSuccess --> End

    subgraph Service层处理
    CallService
    CheckStatus
    ApprovedFlow
    RejectedFlow
    ExpiredFlow
    UpdateAuditRecordApproved
    UpdateAuditRecordRejected
    UpdateAuditRecordExpired
    end
```

### 3. 消息消费异常处理流程

```mermaid
flowchart TD
    Start[消费消息] --> TryProcess[尝试处理]
    TryProcess --> CheckException{是否异常}

    CheckException -->|CjjClientException| HandleCjjException[处理业务异常]
    CheckException -->|Exception| HandleGeneralException[处理通用异常]
    CheckException -->|无异常| Success[处理成功]

    HandleCjjException --> LogCjjError[记录业务错误日志]
    LogCjjError --> ThrowCjjException[抛出CjjClientException]

    HandleGeneralException --> LogGeneralError[记录通用错误日志]
    LogGeneralError --> ThrowGeneralException[抛出Exception]

    ThrowCjjException --> MQRetry[MQ重试机制]
    ThrowGeneralException --> MQRetry

    Success --> AckMessage[ACK消息确认]

    MQRetry --> CheckRetryCount{重试次数<阈值?}
    CheckRetryCount -->|是| Retry[重新消费]
    CheckRetryCount -->|否| DeadLetterQueue[进入死信队列]

    Retry --> TryProcess
    DeadLetterQueue --> AlertOperation[告警通知运维人员]
    AckMessage --> End[结束]
    AlertOperation --> End
```

## 关键业务逻辑

### 1. 审核策略更新审批结果处理

**消费者**: `AuditPolicyUpdateConsumer`
**Topic**: `repay_audit_bpm_result`
**Consumer Group**: `repay_audit_policy_update_group`

**处理逻辑**:
1. 接收BPM审批结果消息
2. 校验消息完整性(`bizSerial`, `operator`, `status`必填)
3. 构建`BpmResultMsgInput`对象
4. 调用`IBpmResultService.bpmAuditPolicyUpdateResult(input)`
5. 根据审批状态更新策略:
   - **STATUS_APPROVED**: 更新`audit_policy`表状态为`ONLINE`
   - **STATUS_REJECTED**: 记录拒绝原因,状态保持`OFFLINE`
   - **STATUS_EXPIRED**: 记录过期状态,状态保持`OFFLINE`

**数据库更新**:
- 表: `audit_policy`
- 更新字段: `status`, `updated_by`, `updated_at`
- 条件: `policy_code`关联到`bizSerial`

**幂等性保证**:
- 使用`bizSerial`作为幂等键
- 重复消息不会重复处理
- 状态已更新的记录会被忽略

### 2. 提前结清申请审批结果处理

**消费者**: `RepayAuditSubmitConsumer`
**Topic**: `repay_audit_bpm_result`
**Consumer Group**: `repay_audit_submit_group`

**处理逻辑**:
1. 接收BPM审批结果消息
2. 校验消息完整性(`bizSerial`, `operator`, `status`必填)
3. 构建`BpmResultMsgInput`对象
4. 调用`IBpmResultService.bpmAuditPolicyUpdateResult(input)` (注:方法名可能需要确认,实际应该调用提前结清审批结果处理方法)
5. 根据审批状态更新审核记录:
   - **STATUS_APPROVED**:
     - 更新`audit_record`表状态为`ACCEPTED`
     - 记录审批人(`operator`)
     - 记录审批时间
   - **STATUS_REJECTED**:
     - 更新`audit_record`表状态为`REJECTED`
     - 记录拒绝原因
   - **STATUS_EXPIRED**:
     - 更新`audit_record`表状态为`EXPIRED`
     - 记录过期原因

**数据库更新**:
- 表: `audit_record`
- 更新字段: `audit_status`, `audit_result`, `audit_submit_time`
- 条件: `audit_submit_no`关联到`bizSerial`

**后续处理**:
- 审批通过: 通知用户可以进行还款操作
- 审批拒绝: 通知用户拒绝原因
- 审批过期: 通知用户重新提交申请

**幂等性保证**:
- 使用`bizSerial`作为幂等键
- 检查当前状态,避免重复更新
- 已完成审批的记录不会被覆盖

### 3. 消息消费幂等性

**幂等键**: `bizSerial` (业务流水号)

**实现机制**:
1. 查询业务记录当前状态
2. 如果状态已经是终态(APPROVED/REJECTED/EXPIRED),跳过处理
3. 如果状态为中间态(AUDITING),执行状态更新
4. 使用数据库乐观锁或分布式锁保证并发安全

**状态机**:
```
AUDITING (审核中)
  ├── STATUS_APPROVED → ACCEPTED (审核通过)
  ├── STATUS_REJECTED → REJECTED (审核拒绝)
  └── STATUS_EXPIRED → EXPIRED (审核过期)
```

### 4. 异常处理与重试机制

**业务异常 (CjjClientException)**:
- 消息格式错误
- 必填字段缺失
- 业务校验失败
- 处理: 记录错误日志,抛出异常,触发MQ重试

**系统异常 (Exception)**:
- 数据库连接失败
- 网络超时
- 服务不可用
- 处理: 记录错误日志,抛出异常,触发MQ重试

**MQ重试策略**:
- 重试次数: 3次
- 重试间隔: 递增(1s, 3s, 5s)
- 超过重试次数: 进入死信队列

**死信队列处理**:
- Topic: `repay_audit_bpm_result_dlq`
- 告警通知: 发送邮件/短信给运维人员
- 人工介入: 查看原始消息,手动处理

### 5. 日志与监控

**日志记录**:
- 消息接收日志: 记录`bizSerial`, `operator`, `status`
- 处理成功日志: 记录更新结果
- 处理失败日志: 记录异常堆栈

**监控指标**:
- 消息消费成功率
- 消息消费耗时
- 重试次数统计
- 死信队列消息数量

**告警规则**:
- 消费失败率 > 5%: 告警
- 死信队列消息 > 10条: 告警
- 消费耗时 > 5秒: 告警

## 配置开关与生产配置

| 配置键 | 配置名称 | 生产值 | 说明 |
|-------|---------|-------|------|
| **repayfront_bizflow_bizKey_conf** | BizFlow流程key配置 | `{"audit_policy_update":"PF-tradebizrepayfront_audit_policy_update_migrate"}` | 审核策略变更流程Key |
| **repayfront_audit_policy_update_flow_conf** | 审核策略变更迁移新流程开关 | `true` | 迁移到新版本BizFlow |

**注意事项**:
- BPM回调接口地址需要在BPM系统配置
- 消费者Group Name必须唯一,避免重复消费
- 生产环境的MQ集群地址需要正确配置

## 外部依赖列表

### MQ消息队列
- **RocketMQ/Kafka**: BPM审批结果消息队列
  - Topic: `repay_audit_bpm_result`
  - 消费者Group: `repay_audit_policy_update_group`, `repay_audit_submit_group`

### BPM系统
- **审批流程**: 提前结清审核、审核策略变更
- **回调通知**: 通过MQ异步通知审批结果

### 数据库服务
- **audit_policy**: 审核策略表
- **audit_record**: 审核记录表
- **biz_map**: 业务映射表(存储主策略)

## 数据模型

### 涉及的数据库表

| 表名 | 实体类 | 说明 | 主要字段 |
|------|--------|------|---------|
| **audit_policy** | `TAuditPolicy` | 审核策略表 | `id`, `policy_code`, `policy_name`, `status`, `updated_by`, `updated_at` |
| **audit_record** | `TAuditRecord` | 审核记录表 | `id`, `audit_submit_no`, `audit_status`, `audit_result`, `audit_submit_time` |
| **biz_map** | `TBizMap` | 业务映射表(主策略) | `id`, `key`, `value`, `status`, `updated_at` |

**字段说明**:
- **audit_policy**:
  - `status`: 策略状态(ONLINE-上线, OFFLINE-下线)
  - `updated_by`: 更新人(审批人)
  - 索引: `idx_policy_code` (policy_code)

- **audit_record**:
  - `audit_status`: 审核状态(AUDITING-审核中, ACCEPTED-审核通过, REJECTED-审核拒绝, EXPIRED-审核过期)
  - `audit_result`: 审核结果详情(JSON格式)
  - `audit_submit_time`: 审批时间
  - 索引: `idx_audit_submit_no` (audit_submit_no)

- **biz_map**:
  - `key`: 业务键(AUDIT_POLICY_MAIN)
  - `status`: 状态(ACTIVE-激活, EXPIRED-过期)
  - 索引: `idx_key` (key)

## 关键代码位置

### Consumer 层
- **AuditPolicyUpdateConsumer**: `/repayfront/src/main/java/cn/caijiajia/repayfront/consumer/AuditPolicyUpdateConsumer.java`
  - 消费审核策略更新审批结果
  - 调用`IBpmResultService.bpmAuditPolicyUpdateResult()`

- **RepayAuditSubmitConsumer**: `/repayfront/src/main/java/cn/caijiajia/repayfront/consumer/RepayAuditSubmitConsumer.java`
  - 消费提前结清申请审批结果
  - 调用`IBpmResultService`相关方法

### Service 层
- **IBpmResultService**: `/repayfront-audit/src/main/java/cn/caijiajia/repayfront/audit/service/IBpmResultService.java`
- **BpmResultServiceImpl**: `/repayfront-audit/src/main/java/cn/caijiajia/repayfront/audit/service/impl/BpmResultServiceImpl.java` (推测)
  - 处理BPM审批结果
  - 更新业务数据状态
  - 幂等性检查

### DTO 层
- **RepayAuditBpmResultMsg**: `/repayfront-util/src/main/java/cn/caijiajia/repayfront/middleware/mq/consumer/dto/RepayAuditBpmResultMsg.java`
  - MQ消息体
- **BpmResultMsgInput**: `/repayfront-audit/src/main/java/cn/caijiajia/repayfront/audit/dto/bpm/input/BpmResultMsgInput.java`
  - 服务层输入DTO
- **BpmResultMsgOutput**: `/repayfront-audit/src/main/java/cn/caijiajia/repayfront/audit/dto/bpm/output/BpmResultMsgOutput.java`
  - 服务层输出DTO

### Repository 层
- **AuditPolicyRepositoryProxy**: `/repayfront-audit/src/main/java/cn/caijiajia/repayfront/audit/service/middlewareproxy/repository/AuditPolicyRepositoryProxy.java`
  - 审核策略数据访问
- **AuditRecordRepositoryProxy**: `/repayfront-audit/src/main/java/cn/caijiajia/repayfront/audit/service/middlewareproxy/repository/AuditRecordRepositoryProxy.java`
  - 审核记录数据访问

### Domain 层
- **TAuditPolicy**: `/repayfront-util/src/main/java/cn/caijiajia/repayfront/mysql/domain/TAuditPolicy.java`
- **TAuditRecord**: `/repayfront-util/src/main/java/cn/caijiajia/repayfront/mysql/domain/TAuditRecord.java`

### Mapper 层
- **TAuditPolicyMapper**: `/repayfront-util/src/main/java/cn/caijiajia/repayfront/mysql/mapper/TAuditPolicyMapper.java`
- **TAuditRecordMapper**: `/repayfront-util/src/main/java/cn/caijiajia/repayfront/mysql/mapper/TAuditRecordMapper.java`

## 业务流程总结

### 1. 消息消费整体流程
1. BPM系统完成审批,发送MQ消息到`repay_audit_bpm_result` Topic
2. 消费者接收消息并校验
3. 转换为内部DTO
4. 调用Service层处理业务逻辑
5. 更新数据库状态
6. ACK消息确认

### 2. 审核策略更新审批流程
1. 用户提交策略变更(可能触发BPM审批)
2. BPM审批完成,发送审批结果
3. 消费者接收并更新`audit_policy`表状态
4. 记录审批人和审批时间

### 3. 提前结清申请审批流程
1. 用户提交提前结清申请(触发BPM审批)
2. BPM审批完成,发送审批结果
3. 消费者接收并更新`audit_record`表状态
4. 通知用户审批结果

### 4. 异常处理机制
- 消息校验失败: 记录日志,抛出异常,触发重试
- 业务处理失败: 记录日志,抛出异常,触发重试
- 重试超限: 进入死信队列,人工介入

### 5. 监控与告警
- 消费成功率监控
- 消费耗时监控
- 死信队列监控
- 异常告警通知