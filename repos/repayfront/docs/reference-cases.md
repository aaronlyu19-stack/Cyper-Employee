# 参考案例

> **维度 2.8**：典型业务场景的完整实现示例
>
> **本文档职责**：展示完整的业务场景实现（从 Controller 到 DAO 的完整调用链），帮助 AI 理解"一个功能是怎么串起来的"
>
> **不在本文档范围**：编码规范（Do/Don't） → `coding-baseline.md`；扩展机制 → `coding-baseline.md`

---

## 典型实现案例

> 每个案例应展示完整业务场景的调用链，包含关键代码片段和设计要点。
> 规范级别的 Do/Don't 对照不放在这里，请参考 [编码基线](coding-baseline.md)。

### 案例 1：提前结清预审流程（核心写操作 + 灰度控制）

**场景**：用户发起提前结清，系统进行预审判定（自动通过 / 需人工审核），记录预审结果。

**调用链**：

```
RepayAuditController.repayAuditPreSubmit(RepayAuditPreSubmitReq)
  → RepayAuditServiceImpl.repayAuditPreSubmit(uid, bizSerial, repayFlowId, list)
    → [灰度判断] → repayAuditPreSubmit_V2() 或 原逻辑
      → RepayAuditSubmitService.batchPreSubmitStatusByPreSubmit(uid, list, config)
        → 白名单检查 → IBizMapRepository.selectOneByKeyAndValue()
        → 订单类型检查
        → 审核记录检查 → IAuditRecordRepository
        → 自定义特征规则检查
      → savePreAuditRecord() → TPreAuditRecordMapper.insert()
```

**关键实现**：

```java
// Controller 层 - 参数校验 + 流程追踪 + DTO 转换
@PostMapping("/preSubmit")
public RepayAuditPreSubmitResp repayAuditPreSubmit(@RequestBody @Valid RepayAuditPreSubmitReq req) {
    // 流程视图埋点
    repayFrontFlowTraceProxy.earlyAudit(FlowTraceBo.builder()
        .uid(req.getUid()).repayLifeToken(req.getBizSerial()).build());

    // DTO 转换（ModelMapper）
    List<RepayAuditElementInfo> list = req.getRepayElementPreSubmitReqList().stream()
        .map(item -> modelMapper.map(item, RepayAuditElementInfo.class))
        .collect(Collectors.toList());

    // 调用 Service
    List<RepayElementPreSubmitOutput> outputList = repayAuditService.repayAuditPreSubmit(
        req.getUid(), req.getBizSerial(), req.getRepayFlowID(), list);

    // 响应转换
    RepayAuditPreSubmitResp resp = new RepayAuditPreSubmitResp();
    resp.setRepayElementPreSubmitRespList(outputList.stream()
        .map(item -> modelMapper.map(item, RepayAuditPreSubmitResp.RepayElementPreSubmitResp.class))
        .collect(Collectors.toList()));
    return resp;
}

// Service 层 - 灰度控制 + 批量预审
@Override
public List<RepayElementPreSubmitOutput> repayAuditPreSubmit(String uid, String bizSerial,
        String repayFlowId, List<RepayAuditElementInfo> list) {
    // 灰度判断
    PreAuditPolicyGrayConfig grayConfig = configs.getPreAuditPolicyGrayConfig();
    if (grayConfig != null && grayConfig.isEnabled() && isInGrayGroup(uid, grayConfig)) {
        return repayAuditPreSubmit_V2(uid, bizSerial, repayFlowId, list);
    }
    // 原逻辑（逐条预审）
    CommonRepayAuditConfig config = buildCommonRepayAuditConfig(uid);
    return list.stream()
        .map(info -> RepayElementPreSubmitOutput.builder()
            .repayCategory(info.getRepayCategory())
            .repayElementNo(info.getRepayElementNo())
            .status(repayAuditSubmitService.preSubmitStatusByPreSubmit(uid, info, config))
            .build())
        .collect(Collectors.toList());
}
```

**设计要点**：
- **灰度控制**：通过 `@AppConf` 配置 `PreAuditPolicyGrayConfig`，支持按 UID 前缀灰度放量
- **批量优化**：V2 版本使用 `batchPreSubmitStatusByPreSubmit` 一次性判定多条记录，减少重复查询
- **预审记录落库**：V2 版本将预审结果写入 `pre_audit_record` 表，便于后续审计追踪
- **流程追踪**：Controller 层通过 `RepayFrontFlowTraceProxy` 埋点，支持全链路追踪

---

### 案例 2：白名单更新（分布式锁 + 状态管理）

**场景**：运营人员新增或失效用户白名单，系统需保证并发安全和变更审计。

**调用链**：

```
RepayAuditController.whiteListUpdate(RepayAuditWhiteListUpdateReq)
  → RepayAuditServiceImpl.whiteListUpdate(uid, contained, operator, whiteType)
    → IPaymentDistributedLock.lock(WHITE_LIST_UPDATE, uid, lambda)
      → whiteListUpdateInternal(uid, contained, operator, bizMapCode)
        → contained=true: handleAddWhiteList()
          → IBizMapRepository.selectAllByKeyAndValue() → insertOne() / updateStatusToActive()
        → contained=false: handleExpireWhiteList()
          → IBizMapRepository.updateStatusToExpired()
      → saveChangeLog() → TBizMapChangeLogMapper.insert()
```

**关键实现**：

```java
// Service 层 - 分布式锁保护
@Override
public void whiteListUpdate(String uid, boolean contained, String operator, String whiteType) {
    String finalOperator = StringUtils.isNotBlank(operator) ? operator : "SYSTEM";
    BizMapCode bizMapCode = BizMapCode.UID_WHITE_LIST;
    if (StringUtils.isNotBlank(whiteType)) {
        bizMapCode = BizMapCode.valueOf(whiteType);
    }

    final BizMapCode finalBizMapCode = bizMapCode;
    // 分布式锁：按 uid 粒度锁定，防止同一用户并发修改
    distributedLock.lock(DistributedLockKeyCode.WHITE_LIST_UPDATE, uid, () -> {
        whiteListUpdateInternal(uid, contained, finalOperator, finalBizMapCode);
        return null;
    });
}

// 内部实现 - 状态管理
private void handleAddWhiteList(String uid, String operator, BizMapCode bizMapCode) {
    List<BizMapPo> allRecords = bizMapRepository.selectAllByKeyAndValue(bizMapCode, uid);
    if (CollectionUtils.isEmpty(allRecords)) {
        // 不存在记录，新增 ACTIVE 白名单
        bizMapRepository.insertOne(BizMapPo.builder()
            .keyCode(bizMapCode).value(uid)
            .status(BizMapStatus.ACTIVE).updatedBy(operator).build());
        saveChangeLog(bizMapCode, uid, BizMapChangeType.ADD, operator);
        return;
    }
    BizMapPo firstRecord = allRecords.get(0);
    if (BizMapStatus.ACTIVE.equals(firstRecord.getStatus()) || firstRecord.getStatus() == null) {
        return; // 已是 ACTIVE（含 NULL 兼容），无需操作
    }
    if (BizMapStatus.EXPIRED.equals(firstRecord.getStatus())) {
        bizMapRepository.updateStatusToActive(bizMapCode, uid, operator); // EXPIRED → ACTIVE
        saveChangeLog(bizMapCode, uid, BizMapChangeType.ADD, operator);
    }
}
```

**设计要点**：
- **分布式锁粒度**：按 uid 锁定，不同用户互不阻塞
- **状态兼容**：历史数据 status=NULL 视为 ACTIVE（向下兼容）
- **幂等设计**：已是 ACTIVE 状态时直接返回，不做重复操作
- **审计日志**：每次变更写入 `biz_map_change_log`，记录变更类型和操作人

---

### 案例 3：BPM 审批结果消费（MQ 消费 + 幂等控制）

**场景**：BPM 审批完成后，通过 MQ 消息通知 repayfront 更新审核记录状态（通过/拒绝/过期）。

**调用链**：

```
RepayAuditSubmitConsumer.accepted/rejected/expired(@Payload msg)
  → resultUpdate(BpmResultMsgInput)
    → RepayPropertyValidator.validate(input)
    → BpmResultServiceImpl.bpmRepayAuditSubmitResult(input)
      → RepayAuditSubmitIdempotentService.execute(bizSerial, lambda)
        → IPaymentDistributedLock.lock(REPAY_AUDIT_SUBMIT, bizSerial, lambda)
          → RepayAuditSubmitBpmResultProcess.process()
            → IAuditRecordRepository.updateAuditStatus()
            → RepayAuditResultMsgHelper.send()  [MQ 通知下游]
            → RepayAuditMonitorMsgHelper.send() [监控消息]
```

**关键实现**：

```java
// Consumer 层 - 按审批结果分发
@Slf4j
@Component
public class RepayAuditSubmitConsumer {
    public void accepted(@Payload RepayAuditBpmResultMsg msg) {
        resultUpdate(BpmResultMsgInput.builder()
            .bizSerial(msg.getBizSerial())
            .operator(msg.getOperator())
            .bpmAuditStatus(BpmStatus.STATUS_APPROVED)
            .build());
    }

    public void rejected(@Payload RepayAuditBpmResultMsg msg) {
        resultUpdate(BpmResultMsgInput.builder()
            .bizSerial(msg.getBizSerial())
            .operator(msg.getOperator())
            .bpmAuditStatus(BpmStatus.STATUS_REJECTED)
            .build());
    }

    private void resultUpdate(BpmResultMsgInput input) {
        try {
            validator.validate(input); // JSR-303 校验
            BpmResultMsgOutput output = bpmResultService.bpmRepayAuditSubmitResult(input);
            if (output.getStatus() != TradeStatus.SUCCESS) {
                log.error("消息消费失败，请排查: {}", output);
            }
        } catch (CjjClientException e) {
            log.warn("消息消费异常: {}", input, e);
            throw e; // 抛出异常触发 MQ 重试
        } catch (Exception e) {
            log.error("消息消费异常: {}", input, e);
            throw e;
        }
    }
}
```

**设计要点**：
- **消息分发**：同一 Topic 的 BPM 审批结果按结果类型分发到不同方法（accepted/rejected/expired）
- **幂等控制**：`RepayAuditSubmitIdempotentService` 内部使用分布式锁（按 bizSerial 粒度），防止消息重复消费
- **异常重试**：Consumer 中抛出异常触发 MQ 框架的自动重试机制（3 次重试 + 死信队列）
- **后置通知**：状态更新后通过 MQ 发送审核结果消息和监控消息给下游系统
- **两个 ConsumerGroup**：还款审核和策略变更使用不同的 ConsumerGroup 监听同一 BPM Topic

---

## 相关文档

- [编码基线](coding-baseline.md) - 代码规范、Do/Don't 对照、扩展机制
- [技术架构](technical-architecture.md) - 架构模式
- [业务模型](business-model.md) - 状态机、业务流程