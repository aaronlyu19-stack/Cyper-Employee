# 参考案例

> **维度 2.8**：典型业务场景的完整实现示例
>
> **本文档职责**：展示完整的业务场景实现（从 Controller 到 DAO 的完整调用链），帮助 AI 理解"一个功能是怎么串起来的"
>
> **不在本文档范围**：编码规范（Do/Don't） → `coding-baseline.md`；扩展机制 → `coding-baseline.md`

---

## 典型实现案例

### 案例 1：人工扣款（BizFlow 流程编排）

> 详见 [current/人工扣款.md](current/人工扣款.md)、[current/人工扣款接口.md](current/人工扣款接口.md)

**场景**：运营人员发起人工扣款，系统通过 BizFlow 编排试算和提交流程。

**调用链**：

```
ManualDeductController.manualDeductTrail(TrailReq)
  → ManualDeductService.manualDeductTrail()
    → GrayRoute.repayUseBizFlow()          // 灰度判断：走新/旧流程
    → BizFlowExeService.runBizFlow()       // 新流程：BizFlow 编排
      → ManualDeductTrailFlowDecideProcess  // 路由节点：美团/OP/Ares
      → ManualDeductTrailFlowProcess        // 试算节点
    → legacyTrialMethod()                  // 旧流程：直接调用
```

**关键实现**：

```java
// Controller 层 — 接口入口
@RestController
public class ManualDeductController {
    @PostMapping("/manualDeduct/trail")
    public Result<TrailResp> manualDeductTrail(@RequestBody TrailReq req) {
        return Result.success(manualDeductService.manualDeductTrail(req));
    }
}

// Service 层 — 灰度路由 + 流程调度
@Slf4j
@Service
public class ManualDeductService {
    public TrailResp manualDeductTrail(TrailReq req) {
        // 灰度判断
        boolean useBizFlow = GrayRoute.repayUseBizFlow(configs, uid, repayWay, repayType, orderInfos);
        if (useBizFlow) {
            // BizFlow 新流程
            ManualDeductContext context = buildContext(req);
            bizFlowExeService.runBizFlow("MANUAL_DEDUCT_TRAIL_FLOW", bizSerial, context, facts);
            return buildResp(context);
        } else {
            // 旧流程
            return legacyTrail(req);
        }
    }
}

// BizFlow 节点 — 路由决策
@Service("manualDeductTrailFlowDecideProcess")
public class ManualDeductTrailFlowDecideProcess extends AbstractManualDeductBizFlowService<ManualDeductContext> {
    @Override
    public ProcessResult process(ProcessContext<ManualDeductContext> ctx, ManualDeductContext context) {
        if (isMeiTuan(context)) {
            return createSuccessProcessFlag(ctx, "PROCESSID", "P001");  // 美团流程
        }
        if (DeductTagEnum.O.name().equals(context.getTrailReq().getDeductTag())) {
            return createSuccessProcessFlag(ctx, "PROCESSID", "P002");  // OP 端流程
        }
        if (DeductTagEnum.A.name().equals(context.getTrailReq().getDeductTag())) {
            return createSuccessProcessFlag(ctx, "PROCESSID", "P003");  // Ares 端流程
        }
        return createErrorProcessResult("未知流程节点");
    }
}
```

**设计要点**：
- 灰度路由实现新旧流程平滑切换，通过 `@AppConf` 动态控制
- BizFlow 流程节点通过 `createSuccessProcessFlag` 返回路由标识，实现条件分支
- 异常处理在基类 `AbstractManualDeductBizFlowService` 中统一捕获

---

### 案例 2：退款审批（BPM 集成 + MQ 回调）

> 详见 [current/退款.md](current/退款.md)、[current/退款接口.md](current/退款接口.md)

**场景**：运营提交退款申请，通过 BPM 审批后发起支付。

**调用链**：

```
RefundController.submitRefund(RefundReq)
  → RefundService.submitRefund()
    → 参数校验 + 生成退款单号
    → @Transactional 事务保存退款单
    → FlowplusFeignDelegator.startRefundWorkOrder()   // 发起 BPM

// BPM 审批完成后 MQ 回调
AccountingoperationConsumer.receiveFlowplusMessage(msg)
  → RefundService.handleBpmCallback()
    → PaymentFeignClient.merchPayV2()                  // 发起支付
```

**关键实现**：

```java
// Service 层 — 退款提交（事务 + BPM）
@Service
public class RefundService {
    @Transactional(value = "transactionManager0", rollbackFor = Exception.class)
    public RefundResp submitRefund(RefundReq req) {
        // 1. 参数校验
        validateRefundReq(req);
        // 2. 生成退款单号
        String refundNo = generateRefundNo();
        // 3. 保存退款单
        Refund refund = buildRefund(req, refundNo);
        refundMapper.insert(refund);
        // 4. 保存附件
        saveAttachments(refundNo, req.getAttachments());
        // 5. 发起 BPM 审批
        flowplusFeignDelegator.startRefundWorkOrder(refundNo, ...);
        return new RefundResp(refundNo);
    }
}

// Consumer — BPM 回调统一入口
@Component
public class AccountingoperationConsumer {
    public void receiveFlowplusMessage(WorkOrderMessage msg) {
        String processKey = msg.getProcessKey();
        switch (resolveType(processKey)) {
            case REFUND:
                refundService.handleBpmCallback(msg);
                break;
            case ACCOUNT_ADJUST:
                accountAdjustService.handleBpmCallback(msg);
                break;
            case CHARGE_UP:
                chargeUpService.handleBpmCallback(msg);
                break;
            // ... 更多审批类型
        }
    }
}
```

**设计要点**：
- 退款提交和 BPM 发起在同一事务中，保证数据一致性
- BPM 回调通过 MQ 消费者统一接收，根据 processKey 路由到不同业务处理
- 支付执行在 BPM 审批通过后异步发起，支付结果通过定时任务查询

---

### 案例 3：工单调账（分布式锁 + Excel 上传）

> 详见 [current/工单调账.md](current/工单调账.md)、[current/工单调账接口.md](current/工单调账接口.md)

**场景**：运营上传 Excel 发起调账，通过分布式锁防重复提交，BPM 审批后执行调账。

**调用链**：

```
AccountAdjustController.submitWorkOrder(WorkOrderReq)
  → AccountAdjustService.submitWorkOrder()
    → distributedLock.lock(LOCK_PRE + workOrderNo)     // 分布式锁
    → 保存工单 + 交易日志
    → FlowplusRpcService.startAdjustWorkOrder()         // BPM 审批
    → distributedLock.unlock(LOCK_PRE + workOrderNo)
```

**关键实现**：

```java
// Service 层 — 分布式锁保护工单提交
@Service
public class AccountAdjustService {
    @Autowired
    private DistributedLock distributedLock;
    
    public WorkOrderResp submitWorkOrder(WorkOrderReq req) {
        String lockKey = Constants.ACCOUNT_ADJUST_LOCK_PRE + req.getWorkOrderNo();
        try {
            distributedLock.lock(lockKey);
            
            // 1. 校验工单不重复
            checkWorkOrderNotExist(req.getWorkOrderNo());
            // 2. 保存工单记录
            AccountAdjustWorkOrder workOrder = buildWorkOrder(req);
            accountAdjustWorkOrderMapper.insert(workOrder);
            // 3. 保存交易日志（多条）
            List<AccountAdjustTransLog> transLogs = buildTransLogs(req);
            transLogs.forEach(accountAdjustTransLogMapper::insert);
            // 4. 发起 BPM 审批
            flowplusRpcService.startAdjustWorkOrder(workOrder);
            
            return new WorkOrderResp(workOrder.getWorkOrderNo());
        } finally {
            distributedLock.unlock(lockKey);
        }
    }
}
```

**设计要点**：
- 分布式锁以工单号为粒度，防止同一工单重复提交
- 必须在 finally 中释放锁，避免锁泄漏
- 调账金额校验规则：调增总金额 ≤ 调减总金额

---

### 案例 4：挂账登记（Excel 上传 + 复核 + BPM）

> 详见 [current/挂销账.md](current/挂销账.md)、[current/挂销账接口.md](current/挂销账接口.md)

**场景**：运营上传 Excel 进行挂账登记，经过复核比对后发起 BPM 审批，审批通过写入溢缴款表。

**调用链**：

```
ChargeUpController.uploadChargeUp(MultipartFile)
  → ChargeUpService.uploadAndSave()
    → ExcelParser.parse()                               // Excel 解析
    → 逐行校验（银行流水号/金额/日期）
    → chargeUpPendingLogMapper.batchInsert()            // 批量保存临时数据

ChargeUpController.confirmAndStartBpm()
  → ChargeUpService.confirmAndStartBpm()
    → 复核比对（差异计数 = 0）
    → FlowplusRpcService.startChargeUpWorkOrder()       // BPM

// BPM 通过后回调
  → ChargeUpService.handleBpmApproved()
    → overFlowPaymentMapper.batchInsert()               // 写入溢缴款表
```

**设计要点**：
- 两阶段提交：先保存临时数据（t_charge_up_pending_log），复核通过后再写入正式表（over_flow_payment）
- 复核比对确保上传数据与系统数据一致，差异为 0 才允许发起审批
- 编辑状态锁定防止并发修改（通过数据库状态字段控制）

---

## 相关文档

- [编码基线](coding-baseline.md) - 代码规范、Do/Don't 对照、扩展机制
- [技术架构](technical-architecture.md) - 架构模式
- [业务模型](business-model.md) - 状态机、业务流程