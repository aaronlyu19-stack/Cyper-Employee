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

### 案例 1：授信申请（BizFlow 编排 + 分布式锁）

**场景**：渠道方提交授信申请，系统通过 BizFlow 编排完成准入检查、影像处理、提交到申请中心

详见 [current/授信.md](current/授信.md)

**调用链**：

```
ChannelApiTemplateService.process(jsonStr, CreditApplyApiHandlerImpl.class)
  → CreditApplyApiHandlerImpl.handle(CreditApplyReq)
    → 获取分布式锁: CREDIT_APPLY_LOCK_KEY:{channel}:{applySerial}
    → 幂等检查: checkCreditApplyIdempotent
    → bizFlowService.runBizFlowV5(bizFlowKey, context)
      → BizFlow 节点编排:
        → checkCreditApplyData（数据校验）
        → applyAccess（准入/撞库检查）
        → processImages（影像处理：下载/OCR/实名）
        → submitToApplyCenter（提交到申请中心）
    → 映射为 CreditApplyResp 返回
```

**设计要点**：
- 分布式锁防并发：`CREDIT_APPLY_LOCK_KEY:{channel}:{applySerial}`
- 幂等检查：已有申请记录直接返回已有结果，不重复提交
- BizFlow 编排：授信流程通过 `bizFlowService.runBizFlowV5()` 串行执行各节点
- 异步回调：担保风控审核（GUARANTEE_RISK_AUDIT）场景下，审批中状态异步执行 `callBackBizFlowV2()`
- 每个 BizFlow 节点继承 `ChannelCoreBizflowProcess`，错误写入 `processContext.getFacts()`

---

### 案例 2：借款提交（前置校验 + 试算 + BizFlow 编排）

**场景**：渠道方提交借款申请，系统完成前置校验、试算路由资方、通过 BizFlow 提交借款

详见 [current/借款.md](current/借款.md)

**调用链**：

```
ChannelApiTemplateService.process(jsonStr, LendSubmitApiHandlerImpl.class)
  → LendSubmitApiHandlerImpl.handle(LendSubmitReq)
    → 获取分布式锁: LEND_SUBMIT_LOCK_KEY:{channel}:{lendSerial}
    → 幂等检查: checkLendSubmitIdempotent
    → bizFlowService.runBizFlowV5(bizFlowKey, context)
      → BizFlow 节点编排:
        → lendTrialProcess（借款试算：路由资方 + 费率计算）
        → lendCheckProcess（前置校验：额度/金额/期数/在途订单）
        → bindCardProcess（绑卡处理：可能暂停等待验证码）
        → lendApplyProcess（借款申请：提交到 LendEngine）
        → lendSaveProcess（保存借款记录）
    → 映射为 LendSubmitResp 返回
```

**设计要点**：
- BizFlow 暂停/恢复机制：绑卡节点可能暂停等待验证码，用户提交验证码后通过 `callBackBizFlowV2()` 恢复流程
- 试算路由：LendEngine 试算返回资方路由结果（bank、assetId），后续节点使用路由结果
- 金额校验链：配置 minLoanAmount ~ maxLoanAmount → 风控可用额度 → 支持期数交集
- 综合利率合规：综合费率超过 23.99% 阻断借款（xdchannelcore_external_comprehensive_rate_limit 配置）

---

### 案例 3：还款提交（多来源 + 状态机）

**场景**：还款请求来自多个来源（渠道主动还款、自动扣款、委外、运营），通过 BizFlow 编排完成还款

详见 [current/还款.md](current/还款.md)

**调用链**：

```
ChannelApiTemplateService.process(jsonStr, RepaySubmitApiHandlerImpl.class)
  → RepaySubmitApiHandlerImpl.handle(RepaySubmitReq)
    → 获取分布式锁: repay_submit:{channel}:{loanId}
    → 幂等检查: by repaySerial
    → bizFlowService.runBizFlowV5(bizFlowKey, context)
      → BizFlow 节点编排:
        → repayTrialProcess（还款试算：金额计算）
        → repayCheckProcess（还款校验：订单状态 LENDING）
        → bindCardProcess（绑卡处理）
        → repayApplyProcess（提交到 RepayEngine）
    → 映射为 RepaySubmitResp 返回

异步结果回调:
RepayResultConsumer.onMessage(message)
  → 更新 repay_record 状态
  → 通知渠道方还款结果
```

**设计要点**：
- 多还款来源：repay_way 区分 MANUAL_REPAY（主动还款）、AUTO_DEDUCT（自动扣款）、MANUAL_DEDUCT（委外扣款）、AO_OFFLINE（运营线下）
- 还款状态机：INIT → PROCESSING → SUCCESS/FAILED/PART_SUCCESS/SUBMIT_FAILED
- 异步结果通知：RepayResultConsumer 消费 MQ 消息更新还款状态并通知渠道方
- 锁粒度：以 channel + loanId 维度加锁，同一笔借款的并发还款互斥

---

### 案例 4：渠道差异化接入（策略模式）

**场景**：不同渠道的请求/响应格式、加解密方式、签名方式不同，通过 channelcore-difference 模块实现差异化

**调用链**：

```
渠道请求 (加密报文)
  → SecurityService.decrypt(channel, encryptedData)
    → EncryptDecryptService (按渠道配置选择加解密算法)
  → BusinessMainController.method(ChannelRequest)
    → 渠道特有 Service（请求参数转换）
      → 通用 Service（核心业务逻辑）
    → 渠道特有 Service（响应参数转换）
  → SecurityService.encrypt(channel, responseData)
渠道响应 (加密报文)
```

**设计要点**：
- 策略模式：每个渠道在 channelcore-difference 下有独立子模块，包含独立的 Controller 和 Service
- 配置驱动加解密：`encrypt_decrypt_config` 表按渠道配置加解密算法（RSA+AES、MD5+AES）和签名方式（RSA、MD5）
- 参数映射：`params_map_config` 表配置渠道字段到内部字段的映射规则
- 异常处理隔离：每个渠道差异化模块通过 `@HttpHandlerException(group="channel")` 实现独立的异常转换
- 统一出口：所有渠道最终调用同一套通用 Service 层，差异化仅在适配层

---

## 相关文档

- [编码基线](coding-baseline.md) - 代码规范、Do/Don't 对照、扩展机制
- [技术架构](technical-architecture.md) - 架构模式
- [业务模型](business-model.md) - 状态机、业务流程