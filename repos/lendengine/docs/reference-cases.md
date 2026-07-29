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

### 案例 1：借款试算（工厂 + 策略模式）

**场景**：用户选择借款金额和期数后，系统根据资产类型分发到不同的试算 Resolver，计算还款计划和费用明细。

> 详见 [current/借款试算.md](current/借款试算.md)

**调用链**：

```
LendController.lendScheme(LendSchemeReq)
  → LoanCoreTrialService.loanTrialV2()
    → TrialResolverFactory.getResolver(bizType)
      → HeavyTrialV2Resolver.trial()  [重资产]
        → SafetyRpc.fetchAnnualFeeRate()       // 获取费率
        → SafetyRpc.trialFeeCalculator()        // 调用算费系统
        → twentyFourTrialHand()                 // 24%利率合规处理
        → SafetyRpc.getCoupon()                 // 优惠券抵扣
      → LightTrialV2Resolver.trial()   [轻资产]
        → SafetyRpc.lightBankTrial()            // 调用资方试算
        → buildThreeSetTrialResp()              // 构建3套还款计划
```

**关键实现**：

```java
// Controller 层
@PostMapping("/lend/lend_scheme")
public BaseResp<LendSchemeResp> lendScheme(@RequestBody LendSchemeReq req) {
    return BaseResp.success(loanCoreTrialService.loanTrialV2(req));
}

// Service 层 - 工厂分发
public LendSchemeResp loanTrialV2(LendSchemeReq req) {
    // 根据 bizType 获取对应的 Resolver
    TrialResolver resolver = trialResolverFactory.getResolver(req.getBizType());
    return resolver.trial(req);
}

// 重资产试算 Resolver - 策略实现
@Component
public class HeavyTrialV2Resolver implements TrialResolver {
    public LendSchemeResp trial(LendSchemeReq req) {
        // 1. 获取费率（SafetyRpc 带降级）
        FeeRateResp feeRate = safetyRpc.fetchAnnualFeeRate(req);
        // 2. 调用算费系统
        TrialResp trialResp = safetyRpc.trialFeeCalculator(req, feeRate);
        // 3. 24%利率合规处理
        twentyFourTrialHand(trialResp, req);
        // 4. 优惠券抵扣试算
        CouponResp coupon = safetyRpc.getCoupon(req);
        // 5. 组装响应
        return buildResp(trialResp, coupon);
    }
}
```

**设计要点**：
- `TrialResolverFactory` 根据 bizType（CASH/API_LIGHT/TT_CASH）分发到不同 Resolver，新增资产类型只需新增 Resolver
- SafetyRpc 层内置降级兜底，外部服务不可用时返回兜底结果而非直接报错
- 重资产独有的 24% 利率合规处理和优惠券逻辑，轻资产不涉及
- 轻资产返回 3 套还款计划（normal/amc/equity），重资产返回 1 套 + 异步息差试算

---

### 案例 2：借款提交（BizFlow 流程编排 + 分布式锁）

**场景**：用户确认借款后，系统通过 BizFlow 流程引擎驱动完整的借款提交流程（校验→创建订单→风控审核→协议签署→资方放款）。

> 详见 [current/借款确认.md](current/借款确认.md)

**调用链**：

```
LendController.lendConfirm(LendConfirmReq)
  → LendApplyProxyCommitService.commit()         // 分布式锁幂等控制
    → LendApplyCommitServiceImpl.doCommitHeavy()  // 重资产
      → LendResolverFactory.getResolver(bizType)  // 提交校验
      → BizFlow 引擎启动                           // 27+ 节点编排
        → BfLendApplyCreateOrder                   // 创建订单
        → BfLendApplyAuditSubmit                   // 风控审核
        → ... (等待 MQ 回调)
        → BfLendApplyDockingLend                   // 资方放款
```

**关键实现**：

```java
// 代理层 - 分布式锁幂等控制
@Component
public class LendApplyProxyCommitService {
    public LendConfirmResp commit(LendConfirmReq req) {
        // Redis 分布式锁，key = bizSerial
        String lockKey = "lendApply:" + req.getBizSerial();
        return redisLock.tryLockAndExecute(lockKey, () -> {
            return commitService.doCommit(req);
        });
    }
}

// 提交实现 - BizFlow 流程启动
@Service
public class LendApplyCommitServiceImpl {
    public LendConfirmResp doCommitHeavy(LendConfirmReq req) {
        // 1. 提交校验（工厂模式分发）
        LendResolver resolver = lendResolverFactory.getResolver(req.getBizType());
        resolver.validate(req);
        
        // 2. 创建 TLendApply 记录
        TLendApply apply = buildLendApply(req);
        apply.setApplyStatus("init");
        lendApplyMapper.insert(apply);
        
        // 3. 启动 BizFlow 流程
        bizFlowService.start(
            "PF-lendbizLendEngine_LendApply_HeavyAsset_Commit_migrate",
            buildBizFlowInput(apply)
        );
        
        return buildResp(apply);
    }
}

// BizFlow 节点示例 - 创建订单
@Component
@FlowNode(name = "创建订单")
public class BfLendApplyCreateOrder {
    public void execute(BizFlowInput input, BizFlowOutput output) {
        // 调用 loan 系统创建订单
        CreateOrderResp resp = loanDelegator.createOrder(input.toCreateOrderReq());
        // 更新申请状态
        lendApplyService.updateApplyStatus(input.getBizSerial(), "confirmed");
        output.setOrderNo(resp.getOrderNo());
    }
}
```

**设计要点**：
- 分布式锁以 bizSerial 为维度，防止同一笔借款重复提交
- BizFlow 流程引擎编排 27+ 个节点，支持流程暂停/恢复、异步回调
- 风控审核和资方放款通过 RabbitMQ 消息回调驱动流程恢复（`loanAuditResult`、`dockingLendResult`）
- 重资产和轻资产使用不同的 BizFlow Key，流程节点差异化

---

### 案例 3：Delegator + SafetyRpc 外部服务调用模式

**场景**：系统调用 17+ 个外部微服务时，统一通过 Delegator → SafetyRpc 两层封装，实现调用隔离、异常处理和降级兜底。

**调用链**：

```
Service 层
  → SafetyRpc.safeMethod()           // 安全封装层（降级兜底）
    → Delegator.method()              // 委托层（异常包装）
      → FeignClient.remoteMethod()    // Feign 远程调用
```

**关键实现**：

```java
// SafetyRpc 层 - 降级兜底
@Component
public class TrialSafetyRpc {
    @Autowired
    private FeeCalculatorDelegator feeCalculatorDelegator;
    
    public TrialResp trialFeeCalculator(TrialReq req) {
        try {
            return feeCalculatorDelegator.trial(req);
        } catch (Exception e) {
            log.error("算费系统调用失败, bizSerial={}", req.getBizSerial(), e);
            // 降级：使用 FeeCalculatorTrialResolver 兜底
            return feeCalculatorTrialResolver.fallbackTrial(req);
        }
    }
}

// Delegator 层 - 调用委托（lendengine-client 模块）
@Component
public class FeeCalculatorDelegator {
    @Autowired
    private FeeCalculatorFeignClient feignClient;
    
    public TrialResp trial(TrialReq req) {
        BaseResp<TrialResp> resp = feignClient.trial(req);
        if (!resp.isSuccess()) {
            throw new RuntimeException("算费失败: " + resp.getMsg());
        }
        return resp.getData();
    }
}
```

**设计要点**：
- Delegator 在独立模块 `lendengine-client`，主应用不直接持有外部 FeignClient
- SafetyRpc 内置降级逻辑，外部服务不可用时不影响主流程（如试算降级到 FeeCalculatorTrialResolver）
- 便于 Mock 测试：测试时只需 Mock Delegator 层

---

### 案例 4：MQ 消息驱动的异步回调处理

**场景**：BizFlow 流程中的风控审核和资方放款为异步操作，通过 RabbitMQ 消息回调驱动流程恢复。

> 详见 [current/借款确认.md](current/借款确认.md)

**调用链**：

```
外部系统 → RabbitMQ 队列
  → LendengineConsumer.handleAuditResult()    // 消费者
    → LendApplyService.processAuditResult()   // 业务处理
      → BizFlowService.resume(bizSerial)      // 恢复 BizFlow 流程
```

**关键实现**：

```java
// 消费者 - XML 配置绑定（非注解方式）
// applicationContext.xml 中绑定 loanAuditResult 队列
public class LendengineConsumer {
    
    // 风控审核结果回调
    public void handleAuditResult(String message) {
        AuditResultMsg msg = JSON.parseObject(message, AuditResultMsg.class);
        log.info("收到审核结果, bizSerial={}, result={}", 
                 msg.getBizSerial(), msg.getResult());
        
        // 更新申请状态
        if ("PASS".equals(msg.getResult())) {
            lendApplyService.updateApplyStatus(msg.getBizSerial(), "audited");
        } else {
            lendApplyService.updateApplyStatus(msg.getBizSerial(), "rejected");
        }
        
        // 恢复 BizFlow 流程继续执行
        bizFlowService.resume(msg.getBizSerial(), msg);
    }
}
```

**特征**：
- RabbitMQ 15 个队列通过 XML 配置绑定（`applicationContext.xml`），非注解方式
- 消息回调驱动 BizFlow 流程从暂停状态恢复
- 审核/放款/签约三类回调走相同模式：解析消息 → 更新状态 → 恢复流程
- 超时机制：`bizFlowDelayPull` 队列处理延迟拉取，防止消息丢失导致流程卡住

---

## 相关文档

- [编码基线](coding-baseline.md) - 代码规范、Do/Don't 对照、扩展机制
- [技术架构](technical-architecture.md) - 架构模式
- [业务模型](business-model.md) - 状态机、业务流程
