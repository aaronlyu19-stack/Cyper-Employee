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

### 案例 1：还款申请提交（BizFlow 流程编排）

**场景**：用户发起还款请求，系统通过 BizFlow 编排执行完整还款流程（校验 → 锁单 → 试算 → 拆单 → 扣款）

> 完整流程分析详见 [current/还款申请.md](current/还款申请.md)

**调用链**：

```
RepayApplyController.applySubmit(RepayApplySubmitReq)
  → RepayApplyBizFlowService.dealRepay(req)
    → preRepayApply()                    // 灰度路由决策
    → 根据还款类型选择 BizFlow 版本
    → BizSystemTriggerService.trigger()  // 触发 BizFlow 编排
      → P节点1: 准入校验
      → P节点2: 请求幂等
      → P节点3: 锁单
      → P节点4: 还款试算（调用 FeecalculatorClient）
      → P节点5: 拆还款单
      → P节点6: 保存还款单（repayment_bill）
      → P节点7: 拆扣款单（按 PayType 分发）
      → P节点8: 保存扣款单（deduct_bill）
      → P节点9: 启动异步扣款流程
    → postRepayApply()                   // 后置处理
    → 返回 RepayApplySubmitResp
```

**关键实现**：

```java
// Controller 层 - 参数校验
@PostMapping("/repay/apply_submit")
public RepayApplySubmitResp applySubmit(@RequestBody @Valid RepayApplySubmitReq req) {
    return repayApplyBizFlowService.dealRepay(req);
}

// Service 层 - 灰度路由 + BizFlow 触发
public RepayApplySubmitResp dealRepay(RepayApplySubmitReq req) {
    // 1. 灰度路由决策
    BizFlowVersion version = preRepayApply(req);
    // 2. 根据版本触发对应 BizFlow
    dealSystemPlanV2(version, req);
    // 3. 后置处理
    return postRepayApply(req);
}

// BizFlow 流程节点示例 - 准入校验
@Component("PE110001")
public class PE110001 implements ProcessNode {
    @Override
    public void execute(RepayApplyContext context) {
        // 参数校验、订单状态校验、分期状态校验
    }
}
```

**设计要点**：
- 通过灰度路由（`repayengine_gray_api_conf`）决定走哪个版本的 BizFlow，实现灰度发布
- BizFlow 编排将复杂业务拆解为独立 P-node，每个节点职责单一
- 节点命名规范：P + 6 位编码 + 版本后缀（如 PE110001、PH140030V1）
- 支持 5 种流程版本路由：还享花 Ve3.3.0、重资产 Vh3.1.0/Vh4.0.0、轻资产 Vl3.1.0、订单制 Vr3.0.0

---

### 案例 2：扣款执行（策略模式 + MQ 异步）

**场景**：扣款单创建后，按支付工具类型（PayType）分发到不同的 Performer 执行器执行扣款，扣款结果通过 MQ 异步回调

**调用链**：

```
BizFlow 异步节点启动
  → PayToolsHandler.dispatch(deductBill)     // 策略分发
    → 根据 payType 选择 Performer
      → PaymentRepayPerformerImpl.doDeduct()  // 银行卡代扣
      → WeChatRepayPerformerImpl.doDeduct()   // 微信支付
      → CouponRepayPerformerImpl.doDeduct()   // 优惠券抵扣
      → ...（共 10+ 种 Performer）
    → 调用支付系统（Feign / 内部逻辑）
    → 更新 deductBill 状态: INIT → DEDUCTING

MQ 消费扣款结果（异步）:
  QueueConsumer.receiveDeductResult(msg)
    → DeductCommonService.dealDeductResult(deductBillNo)
      → 更新 deductBill 状态: DEDUCTING → DEDUCT_SUCCESS/DEDUCT_FAILED
      → 触发入账流程（成功时）
      → 汇总还款申请结果
```

**关键实现**：

```java
// Performer 策略接口
public interface IRepayPerformer {
    void doDeduct(DeductBill deductBill);
}

// 银行卡代扣实现
@Component
public class PaymentRepayPerformerImpl implements IRepayPerformer {
    @Autowired
    private PaymentClient paymentClient;
    
    @Override
    public void doDeduct(DeductBill deductBill) {
        // 1. 构建代扣请求
        // 2. 调用支付系统 paymentClient.deduct()
        // 3. 更新扣款单状态为 DEDUCTING
    }
}

// MQ 消费者 - 扣款结果
@RabbitListener(queues = "${spring.application.name}.queue.deductResult")
public void receiveDeductResult(Message message) {
    DeductResultMsg msg = parse(message);
    deductCommonService.dealDeductResult(msg);
}

// 扣款结果处理
public void dealDeductResult(DeductResultMsg msg) {
    // 1. 更新扣款单金额和状态
    deductBillService.updateAmountAndStatusAndExtInfo(
        deductBillNo, realAmount, 
        success ? DeductStatus.DEDUCT_SUCCESS : DeductStatus.DEDUCT_FAILED, 
        extInfo);
    // 2. 扣款成功 → 触发入账
    // 3. 所有扣款单终态 → 汇总还款申请结果
}
```

**设计要点**：
- 策略模式按 PayType 分发，新增支付工具只需实现 IRepayPerformer + 注册到 PayToolsHandler
- 扣款结果通过 MQ 异步回调（`payment.exchange.userPayResult`），解耦扣款发起和结果处理
- 扣款单经历两阶段终态：扣款阶段（DEDUCT_SUCCESS/DEDUCT_FAILED）→ 入账阶段（RECORD_SUCCESS/RECORD_FAILED）

---

### 案例 3：事件异步处理（事件表 + 定时 Job）

**场景**：还款成功后，优惠返现和结清退款通过事件表 + 定时 Job 异步处理，支持重试和幂等

> 完整事件处理分析详见 [current/事件处理.md](current/事件处理.md)

**调用链**：

```
还款成功后置处理
  → 写入 t_event 表（event_type=repayengine.repayRebate, handle_status=INIT）

Schedulerplus 定时触发:
  RebateHandleJob.execute()
    → 查询 t_event（handle_status IN [INIT, RETRY]）
    → 逐条处理：
      → checkRebateEventRule()         // 校验返现规则
        → 查询分期计划是否已还清
        → 校验返现金额是否匹配
        → 不合规 → 标记 rebateBill 为 ABORTED
      → execRebateService()            // 执行返现
        → 更新 rebateBill: INIT → PRE_REBATE
        → 调用打款接口
        → 更新 rebateBill: PRE_REBATE → REBATING
      → 查询返现结果
        → 成功 → REBATE_SUCCESS + 通知贷中
        → 失败 → REBATE_FAILED
      → 更新 t_event: handle_status → SUCCESS/FAILED
```

**关键实现**：

```java
// Job 执行入口
@Component
public class RebateHandleJob implements JobExecutor {
    @Override
    public void execute(JobContext context) {
        // 1. 查询待处理事件
        List<Event> events = eventService.queryEvents(
            EventType.EVENTTYPE_REPAY_REBATE, 
            Arrays.asList("INIT", "RETRY"), 
            100);  // 每批 100 条
        // 2. 逐条处理
        for (Event event : events) {
            handleRebateEvent(event);
        }
    }
}

// 事件状态流转
// t_event: INIT → SUCCESS/FAILED/RETRY
// rebate_bill: INIT → PRE_REBATE → REBATING → REBATE_SUCCESS/REBATE_FAILED/ABORTED
```

**设计要点**：
- 事件表（t_event）+ 定时 Job 模式实现异步可靠处理，事件不会丢失
- 支持 RETRY 状态用于失败重试（RebateHandleJob maxFailureTimes=1，RefundHandleJob maxFailureTimes=5）
- RefundHandleJob 有额外的时间窗口控制（10:00-16:00）和小时配额限制（Redis 计数器 `repayengine:refund:{hour}`）
- 黑白名单机制（`repayengine_black_white_roster`）可临时拦截或放行特定退款

---

### 案例 4：数据归档与回溯查询（HBase 冷热分离）

**场景**：历史还款数据归档到 HBase，查询接口在 MySQL 查不到时自动回溯 HBase

**调用链**：

```
归档流程:
  RepayDataArchJob.execute()
    → 查询 repay_arch_user 获取待归档用户
    → 从 Job 从库查询用户的还款数据（slaver.mapper）
    → 写入 HBase（RepayArchInfo / DeductArchInfo）
    → 记录归档进度到 Redis（支持断点续传）

  RepaySelectForDeleteJob.execute()
    → 确认 HBase 归档成功
    → 从 MySQL 删除已归档数据（master.mapper）

查询回溯:
  queryRepayApply(uid, params)
    → 先查 MySQL（主库或从库，由 queryFromSlaveSwitch 控制）
    → MySQL 无结果 → 检查 HBase 开关 + 灰度 UID
    → 条件满足 → HBaseService.queryRepayApply() 回溯查询
```

**设计要点**：
- 归档 Job 使用独立的 Job 从库（databases[1]），避免影响主业务
- 删除 Job 使用独立的 Job 主库（databases[2]），与归档分离
- 查询回溯对调用方透明，自动 fallback 到 HBase
- 通过 `repayengine_hbase_query_config` 配置灰度控制 HBase 查询范围

---

## 相关文档

- [编码基线](coding-baseline.md) - 代码规范、Do/Don't 对照、扩展机制
- [技术架构](technical-architecture.md) - 架构模式
- [业务模型](business-model.md) - 状态机、业务流程