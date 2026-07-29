# 参考案例

> **维度 2.8**：典型业务场景的完整实现示例
>
> **本文档职责**：展示完整的业务场景实现（从 Controller 到数据访问的完整调用链），帮助 AI 理解"一个功能是怎么串起来的"
>
> **不在本文档范围**：编码规范（Do/Don't） → `coding-baseline.md`；扩展机制 → `coding-baseline.md`

---

## 典型实现案例

### 案例 1：标准绑卡流程（核心写操作）

**场景**：用户发起银行卡绑定，经过申请→验证码→确认三步完成绑卡。

> 详见 [current/绑卡.md](current/绑卡.md)

**调用链**：

```
BindCardController.tryBindCard(TryBindCardReq)
  → BindCardServiceImpl.tryBindCard()
    → 幂等校验（bizSerial 查重）
    → 构建 BindCardApplyContext
    → configFunctions.checkNewBizFlowByUid()
      → [新流程] BizSystemTriggerService.dealSystemPlanV2(bizKey=TRY_BIND_FLOW)
      → [老流程] BizFlowClient.runBizFlow(COMMON_BIND_CARD_APPLY_FLOW)
    → 返回 TryBindCardResp（含 transSerial、verifySerial）

BindCardController.confirmBindCard(ConfirmBindCardReq)
  → BindCardServiceImpl.confirmBindCard()
    → 交易状态校验（防重复确认）
    → 构建 BindCardConfirmContext
    → configFunctions.checkNewBizFlowByUid()
      → [新流程] BizSystemTriggerService.dealSystemPlanV2(bizKey=CONFIRM_BIND_FLOW)
      → [老流程] BizFlowClient.runBizFlow(COMMON_BIND_CARD_HANDLE_FLOW)
    → 返回 ConfirmBindCardResp（含 cardId）
```

**设计要点**：
- 两步操作模式：申请（获取验证码）→ 确认（提交验证码），通过 transSerial 关联
- 幂等保证：bizSerial 唯一约束 + 代码层重复检查
- 新老流程灰度：通过 `checkNewBizFlowByUid(uid)` 按用户维度切换
- Context 模式：每个流程步骤使用独立 Context 对象承载数据

---

### 案例 2：静默绑卡（无用户交互场景）

**场景**：系统侧发起静默绑卡，不需要用户输入验证码，可同时同步协议信息。

> 详见 [current/绑卡.md](current/绑卡.md)

**调用链**：

```
BindCardController.noCodeBindCard(NoCodeBindCardReq)
  → BindCardServiceImpl.noCodeBindCard()
    → 构建 NoCodeBindCardContext（含 contractInfoList）
    → BizSystemTriggerService.dealSystemPlanV2(PAYMENTENGINE_NO_CODE_BIND_CARD_FLOW)
    → 返回 ConfirmNoCodeBindCardResp（含 cardId）
```

**设计要点**：
- 仅走新流程，不经过新老流程灰度判断
- 支持批量协议信息同步（contractInfoList）
- 可选四要素校验（needCheckFourElement）

---

### 案例 3：卡数据查询（多数据源策略）

**场景**：查询用户卡列表，需要从多个数据源合并数据。

> 详见 [current/卡数据查询.md](current/卡数据查询.md)

**调用链**：

```
CardDataController.getCardInfoList(CardInfoListReq)
  → CardDataServiceImpl.getCardInfoList()
    → 灰度判断数据来源
      → 实时查询资金方卡信息（FundWall Feign）
      → 查询客户中心卡信息（CustomerCenter Feign）
      → 查询本地卡特征数据（CardFeature 表）
    → 合并排序（支持状态 > 银行默认 > 平台默认 > 创建时间）
    → 返回 List<CardInfoResp>
```

**设计要点**：
- 多数据源策略：通过灰度配置控制从哪些数据源获取卡信息
- 排序规则：支持状态 > 银行默认卡 > 平台默认卡 > 创建时间
- 预绑定卡支持：卡列表可包含尚未完成绑定的预绑定卡信息

---

### 案例 4：MQ 消费者（事件驱动场景）

**场景**：接收外部系统的支付通知和绑卡结果消息。

**调用链**：

```
PaymentEngineConsumer.receivePayNotify(message)
  → 解析消息
  → 判断取消状态
    → [取消] payServiceImpl.closeTradeNotify()
  
PaymentEngineConsumer.receiveBindCardResult(message)
  → 解析 ValidationLogDto
  → bindCardBizFlowService.receiveBindCardResult()
```

**设计要点**：
- MQ 配置通过 XML（applicationContext.xml），不使用 @RabbitListener 注解
- 消费并发控制：pay.notify 并发=3/prefetch=1，bindCardResult 并发=3/prefetch=5
- 消息来源：hbloandeal（支付通知）、fundcore（绑卡结果）

---

## 相关文档

- [编码基线](coding-baseline.md) - 代码规范、Do/Don't 对照、扩展机制
- [技术架构](technical-architecture.md) - 架构模式
- [业务模型](business-model.md) - 状态机、业务流程
