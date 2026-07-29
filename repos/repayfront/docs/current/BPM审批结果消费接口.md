# BPM审批结果消费接口

## 1. AuditPolicyUpdateConsumer - 审核策略更新BPM审批结果消费

### 1.1 消费者基本信息
**Consumer类**: `cn.caijiajia.repayfront.consumer.AuditPolicyUpdateConsumer`
**监听Topic**: `repay_audit_bpm_result`
**Consumer Group**: `repay_audit_policy_update_group`
**消息体类型**: `cn.caijiajia.repayfront.middleware.mq.consumer.dto.RepayAuditBpmResultMsg`

**注解**
```java
@Component
public class AuditPolicyUpdateConsumer {

    private static final Logger LOGGER = Logger.of(log);

    @Autowired
    private IBpmResultService bpmResultService;

    @Payload(repayAuditBpmResultMsg.class)
    public void accepted(@Payload RepayAuditBpmResultMsg msg) {
        // 审批通过处理
    }

    @Payload(repayAuditBpmResultMsg.class)
    public void rejected(@Payload RepayAuditBpmResultMsg msg) {
        // 审批拒绝处理
    }

    @Payload(repayAuditBpmResultMsg.class)
    public void expired(@Payload RepayAuditBpmResultMsg msg) {
        // 审批过期处理
    }
}
```

**MQ监听配置**
- **Topic**: `repay_audit_bpm_result`
- **Consumer Group**: `repay_audit_policy_update_group`
- **序列化**: JSON
- **消费模式**: 骨干消费(Sping Cloud Stream)

### 1.2 消息体结构
**RepayAuditBpmResultMsg**
```java
@Data
public class RepayAuditBpmResultMsg {
    /**
     * 工单发起人的uid
     */
    private String startUid;

    /**
     * BPM 订单号
     */
    private String orderNo;

    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 审批人姓名
     */
    private String operator;

    /**
     * 发起人姓名
     */
    private String startName;

    /**
     * 当前工单状态
     */
    private String status;
}
```

**字段说明**

| 字段 | 类型 | 必填 | 说明 |
|-----|------|------|------|
| startUid | String | 是 | 工单发起人的uid |
| orderNo | String | 是 | BPM系统订单号 |
| bizSerial | String | 是 | 业务流水号(用于关联业务数据) |
| operator | String | 是 | 审批人姓名 |
| startName | String | 是 | 发起人姓名 |
| status | String | 是 | 当前工单状态 |

**状态值说明**

| 状态值 | 说明 |
|-------|------|
| STATUS_APPROVED | 审批通过 |
| STATUS_REJECTED | 审批拒绝 |
| STATUS_EXPIRED | 审批过期 |

### 1.3 消费方法详解
#### accepted - 审批通过处理
**方法签名**: `public void accepted(@Payload RepayAuditBpmResultMsg msg)`

**处理流程**:
1. 记录日志: `审批规则更新BPM工单审批结果消息:审批通过`
2. 构建输入DTO: 转换为 `BpmResultMsgInput`
   - 设置`bizSerial`、 `operator`、 `bpmAuditStatus(BpmStatus.STATUS_APPROVED)`
3. 调用服务: `bpmResultService.bpmAuditPolicyUpdateResult(input)`
4. 处理结果: 更新`audit_policy`表状态为`ONLINE`
5. 记录成功日志: `批量更新成功`

**关键代码**
```java
public void accepted(@Payload RepayAuditBpmResultMsg msg) {
    LOGGER.info(LogPayLoad.of("审批规则更新BPM工单审批结果消息:审批通过", msg));

    BpmResultMsgInput input = BpmResultMsgInput.builder()
        .bizSerial(msg.getBizSerial())
        .operator(msg.getOperator())
        .bpmAuditStatus(BpmStatus.STATUS_APPROVED)
        .build();

    bpmResultService.bpmAuditPolicyUpdateResult(input);
}
```
**注意事项**
- 消费成功后,审核策略状态变更为`ONLINE`
- 审批人为最终状态,不会被其他审批覆盖

---

#### rejected - 审批拒绝处理
**方法签名**: `public void rejected(@Payload RepayAuditBpmResultMsg msg)`

**处理流程**:
1. 记录日志: `审批规则更新BPM工单审批结果消息:审批拒绝`
2. 构建输入DTO: 转换为 `BpmResultMsgInput`
   - 设置`bizSerial`、 `operator`、 `bpmAuditStatus(BpmStatus.STATUS_REJECTED)`
3. 调用服务: `bpmResultService.bpmAuditPolicyUpdateResult(input)`
4. 处理结果: 记录拒绝原因
5. 记录成功日志: `批量更新成功`

**关键代码**
```java
public void rejected(@Payload RepayAuditBpmResultMsg msg) {
    LOGGER.info(LogPayLoad.of("审批规则更新BPM工单审批结果消息:审批拒绝", msg));

    BpmResultMsgInput input = BpmResultMsgInput.builder()
        .bizSerial(msg.getBizSerial())
        .operator(msg.getOperator())
        .bpmAuditStatus(BpmStatus.STATUS_REJECTED)
        .build();

    bpmResultService.bpmAuditPolicyUpdateResult(input);
}
```
**注意事项**
- 审批拒绝后,策略保持原状态(不会上线)
- 需通知发起人重新修改策略

---

#### expired - 审批过期处理
**方法签名**: `public void expired(@Payload RepayAuditBpmResultMsg msg)`

**处理流程**:
1. 记录日志: `审批规则更新BPM工单审批结果消息:审批过期`
2. 构建输入DTO: 转换为 `BpmResultMsgInput`
   - 设置`bizSerial`、 `operator`、 `bpmAuditStatus(BpmStatus.STATUS_EXPIRED)`
3. 调用服务: `bpmResultService.bpmAuditPolicyUpdateResult(input)`
4. 处理结果: 记录过期原因
5. 记录成功日志: `批量更新成功`

**关键代码**
```java
public void expired(@Payload RepayAuditBpmResultMsg msg) {
    LOGGER.info(LogPayLoad.of("审批规则更新BPM工单审批结果消息:审批过期", msg));

    BpmResultMsgInput input = BpmResultMsgInput.builder()
        .bizSerial(msg.getBizSerial())
        .operator(msg.getOperator())
        .bpmAuditStatus(BpmStatus.STATUS_EXPIRED)
        .build();

    bpmResultService.bpmAuditPolicyUpdateResult(input);
}
```
**注意事项**
- 审批过期后,策略保持原状态(不会上线)
- 需通知发起人重新提交审批

---

## 2. RepayAuditSubmitConsumer - 提前结清申请BPM审批结果消费
### 2.1 消费者基本信息
**Consumer类**: `cn.caijiajia.repayfront.consumer.RepayAuditSubmitConsumer`
**监听Topic**: `repay_audit_bpm_result`
**Consumer Group**: `repay_audit_submit_group`
**消息体类型**: `cn.caijiajia.repayfront.middleware.mq.consumer.dto.RepayAuditBpmResultMsg`

**注解**
```java
@Component
public class RepayAuditSubmitConsumer {

    private static final Logger LOGGER = Logger.of(log);

    @Autowired
    private IBpmResultService bpmResultService;

    @Autowired
    private RepayPropertyValidator validator;

    @Payload(repayAuditBpmResultMsg.class)
    public void accepted(@Payload RepayAuditBpmResultMsg msg) {
        // 审批通过处理
    }

    @Payload(repayAuditBpmResultMsg.class)
    public void rejected(@Payload RepayAuditBpmResultMsg msg) {
        // 审批拒绝处理
    }

    @Payload(repayAuditBpmResultMsg.class)
    public void expired(@Payload RepayAuditBpmResultMsg msg) {
        // 审批过期处理
    }
}
```
**MQ监听配置**
- **Topic**: `repay_audit_bpm_result`
- **Consumer Group**: `repay_audit_submit_group`
- **序列化**: JSON
- **消费模式**: `骨干消费(Sping Cloud Stream)

### 2.2 消息体结构
**RepayAuditBpmResultMsg**
```java
@Data
public class RepayAuditBpmResultMsg {
    private String startUid;     // 工单发起人的uid
    private String orderNo;      // BPM 订单号
    private String bizSerial;   // 业务流水号
    private String operator;    // 审批人姓名
    private String startName;    // 发起人姓名
    private String status;       // 当前工单状态
}
```
**字段说明**

| 字段 | 类型 | 必填 | 说明 |
|-----|------|------|------|
| startUid | String | 是 | 工单发起人的uid |
| orderNo | String | 是 | BPM系统订单号 |
| bizSerial | String | 是 | 业务流水号(用于关联业务数据) |
| operator | String | 是 | 审批人姓名 |
| startName | String | 是 | 发起人姓名 |
| status | String | 是 | 当前工单状态 |

**状态值说明**

| 状态值 | 说明 |
|-------|------|
| STATUS_APPROVED | 审批通过 |
| STATUS_REJECTED | 审批拒绝 |
| STATUS_EXPIRED | 审批过期 |

### 2.3 消费方法详解
#### accepted - 审批通过处理
**方法签名**: `public void accepted(@Payload RepayAuditBpmResultMsg msg)`

**处理流程**:
1. 记录日志: `提前结清申请BPM工单审批结果消息:审批通过`
2. 校验消息: 使用`RepayPropertyValidator.validate(input)`
3. 构建输入DTO: 转换为 `BpmResultMsgInput`
   - 设置`bizSerial`、 `operator`、 `bpmAuditStatus(BpmStatus.STATUS_APPROVED)`
4. 调用服务: `bpmResultService.bpmAuditPolicyUpdateResult(input)`
5. 处理结果:
   - 查询`audit_record`记录
   - 更新`audit_status`为`ACCEPTED`
   - 更新`audit_result`为审批通过详情
   - 更新`audit_submit_time`为当前时间
6. 通知用户: 发送审批通过通知
7. 记录成功日志: `消费成功`

**关键代码**
```java
public void accepted(@Payload RepayAuditBpmResultMsg msg) {
    LOGGER.info(LogPayLoad.of("提前结清申请BPM工单审批结果消息:审批通过", msg));

    BpmResultMsgInput input = BpmResultMsgInput.builder()
        .bizSerial(msg.getBizSerial())
        .operator(msg.getOperator())
        .bpmAuditStatus(BpmStatus.STATUS_APPROVED)
        .build();

    validator.validate(input);

    BpmResultMsgOutput output = bpmResultService.bpmAuditPolicyUpdateResult(input);

    if (output.getStatus() != TradeStatus.SUCCESS) {
        LOGGER.error(null, LogPayLoad.of("消息消费失败,请排查", output));
        return;
    }

    // 更新审核记录
    // ... 通知用户 ...
}
```
**注意事项**
- 宣批通过后,用户可以进行提前结清操作
- 需通知用户审批结果
- 讶录审批人和审批时间

---

#### rejected - 审批拒绝处理
**方法签名**: `public void rejected(@Payload RepayAuditBpmResultMsg msg)`

**处理流程**:
1. 记录日志: `提前结清申请BPM工单审批结果消息:审批拒绝`
2. 校验消息: 使用`RepayPropertyValidator.validate(input)`
3. 构建输入DTO: 转换为 `BpmResultMsgInput`
   - 设置`bizSerial`、 `operator`、 `bpmAuditStatus(BpmStatus.STATUS_REJECTED)`
4. 调用服务: `bpmResultService.bpmAuditPolicyUpdateResult(input)`
5. 处理结果
   - 查询`audit_record`记录
   - 更新`audit_status`为`REJECTED`
   - 更新`audit_result`为拒绝原因
   - 更新`audit_submit_time`为当前时间
6. 通知用户: 发送审批拒绝通知
7. 记录成功日志: `消费成功`

**关键代码**
```java
public void rejected(@Payload RepayAuditBpmResultMsg msg) {
    LOGGER.info(LogPayLoad.of("提前结清申请BPM工单审批结果消息:审批拒绝", msg));

    SpmResultMsgInput input = BpmResultMsgInput.builder()
        .bizSerial(msg.getBizSerial())
        .operator(msg.getOperator())
        .bpmAuditStatus(BpmStatus.STATUS_REJECTED)
        .build();

    validator.validate(input);

    BpmResultMsgOutput output = bpmResultService.bpmAuditPolicyUpdateResult(input);

    if (output.getStatus() != TradeStatus.SUCCESS) {
        LOGGER.error(null, LogPayLoad.of("消息消费失败,请排查", output));
        return;
    }

    // 更新审核记录
    // ... 通知用户 ...
}
```
**注意事项**
- 宋批拒绝后,用户可以重新提交申请
- 需通知用户审批结果和拒绝原因
- 记录审批人和审批时间

---

#### expired - 审批过期处理
**方法签名**: `public void expired(@Payload RepayAuditBpmResultMsg msg)`

**处理流程**:
1. 记录日志: `提前结清申请BPM工单审批结果消息:审批过期`
2. 校验消息: 使用`RepayPropertyValidator.validate(input)`
3. 构建输入DTO: 转换为 `BpmResultMsgInput`
   - 设置`bizSerial`、 `operator`、 `bpmAuditStatus(BpmStatus.STATUS_EXPIRED)`
4. 调用服务: `bpmResultService.bpmAuditPolicyUpdateResult(input)`
5. 处理结果
   - 查询`audit_record`记录
   - 更新`audit_status`为`EXPIRED`
   - 记录过期原因
   - 更新`audit_submit_time`为当前时间
6. 通知用户: 发送审批过期通知
7. 记录成功日志: `消费成功`

**关键代码**
```java
public void expired(@Payload RepayAuditBpmResultMsg msg) {
    LOGGER.info(LogPayLoad.of("提前结清申请BPM工单审批结果消息:审批过期", msg));

    BpmResultMsgInput input = BpmResultMsgInput.builder()
        .bizSerial(msg.getBizSerial())
        .operator(msg.getOperator())
        .bpmAuditStatus(BpmStatus.STATUS_EXPIRED)
        .build();

    validator.validate(input);

    BpmResultMsgOutput output = bpmResultService.bpmAuditPolicyUpdateResult(input);

    if (output.getStatus() != TradeStatus.SUCCESS) {
        LOGGER.error(null, LogPayLoad.of("消息消费失败,请排查", output));
        return;
    }

    // 更新审核记录
    // ... 通知用户 ...
}
```
**注意事项**
- 审批过期后,用户可以重新提交申请
- 需通知用户审批过期
- 记录过期原因

---

## 3. Service 层处理逻辑
### 3.1 IBpmResultService 接口
**接口类**: `cn.caijiajia.repayfront.audit.service.IBpmResultService`

**方法列表**
```java
public interface IBpmResultService {
    /**
     * 审核策略更新BPM审批结果处理
     *
     * @param input BPM审批结果输入
     * @return 处理结果
     */
    BpmResultMsgOutput bpmAuditPolicyUpdateResult(BpmResultMsgInput input);
}
```

### 3.2 BpmResultMsgInput - 服务层输入DTO
**DTO类**: `cn.caijiajia.repayfront.audit.dto.bpm.input.BpmResultMsgInput`

| 字段 | 类型 | 必填 | 说明 |
|-----|------|------|------|
| bizSerial | String | 是 | 业务流水号 |
| operator | String | 是 | 审批人 |
| bpmAuditStatus | BpmStatus | 是 | BPM审批状态 |

### 3.3 BpmResultMsgOutput - 服务层输出DTO
**DTO类**: `cn.caijiajia.repayfront.audit.dto.bpm.output.BpmResultMsgOutput`

| 字段 | 类型 | 说明 |
|-----|------|------|
| status | String | 处理状态(SUCCESS/FAILED) |
| message | String | 处理消息 |

---

## 4. 数据库更新
### 4.1 审核策略更新 (audit_policy)
**更新字段**:
- `status`: 更新为 `ONLINE` (审批通过) 或保持原状态 (审批拒绝/过期)
- `updated_by`: 更新为审批人
- `updated_at`: 更新为审批时间

**SQL示例**
```sql
UPDATE audit_policy
SET status = 'ONLINE',
    updated_by = #{operator},
    updated_at = NOW()
WHERE policy_code = #{policyCode};
```

### 4.2 审核记录更新 (audit_record)
**更新字段**:
- `audit_status`: 更新为 `ACCEPTED`/`REJECTED`/`EXPIRED`
- `audit_result`: 记录审批结果详情
- `audit_submit_time`: 更新为审批时间
- `updated_at`: 更新为当前时间

**SQL示例**
```sql
UPDATE audit_record
SET audit_status = 'ACCEPTED',
    audit_result = #{审批详情},
    audit_submit_time = NOW(),
    updated_at = NOW()
WHERE audit_submit_no = #{bizSerial}
```
---

## 5. 异常处理
### 5.1 消息校验异常
**异常类型**: `CjjClientException`
**处理方式**: 记录错误日志,抛出异常,触发MQ重试

**常见错误**:
- 必填字段缺失
- 字段格式错误
- 状态值无效

### 5.2 业务处理异常
**异常类型**: `Exception`
**处理方式**: 记录错误日志,抛出异常,触发MQ重试

**常见错误**:
- 数据库连接失败
- 记录不存在
- 状态流转错误

### 5.3 MQ重试策略
**重试次数**: 3次
**重试间隔**: 递增(1s, 3s, 5s)
**死信队列**: 超过重试次数后进入死信队列

**死信队列处理**:
- 人工介入处理
- 发送告警通知
- 记录详细日志

---

## 6. 配置说明
### 6.1 MQ配置
**Topic**: `repay_audit_bpm_result`
**Consumer Group配置**:
- `repay_audit_policy_update_group`: 审核策略更新消费组
- `repay_audit_submit_group`: 提前结清申请消费组

**并发配置**:
- 最小消费者实例数: 1
- 最大消费者实例数: 3
- 消费超时时间: 30000ms (30秒)

### 6.2 BizFlow配置
**流程Key**: `audit_policy_update`
**配置项**: `repayfront_bizflow_bizKey_conf`

**调用示例**
```java
@Autowired
private RepayBizFlowHelper repayBizFlowHelper;

public void submitBpmFlow(String bizSerial, String operator, String uid) {
    Map<String, Object> params = new HashMap<>();
    params.put("bizSerial", bizSerial);
    params.put("operator", operator);
    params.put("uid", uid);

    repayBizFlowHelper.start("audit_policy_update", params);
}
```
**注意事项**:
- BizFlow流程需提前配置
- 流程Key与配置项中的key对应
- 测试环境和生产环境的BizFlow流程Key不同
