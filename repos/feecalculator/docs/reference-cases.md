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

### 案例 1：BizFlow 流程编排（还款试算）

**场景**：订单制还款试算，通过 BizFlow 流程引擎编排 8 个节点，支持 V3/V4 灰度、Sparkling 决策引擎集成。

**调用链**：

```
RepaymentTrialController.repayTrial(RepaymentTrialReqV3)
  → RepayTrialV3Service.repayTrial()
    → RepayTrialBizFlowService.orderRepayTrial()
      → BizflowGrayService.runBizflowV15()
        → PlanBizSystemTriggerService.dealSystemPlanV2(bizKey)
          → P10001 → P10002 → PS100031 → PS100032(NEWRULES) → PS100033 → P10004 → P10005 → P10006
```

**设计要点**：
- Controller 层通过 `extraInfo.GRAY_FLAG` 判断走 V3 还是 V4 流程
- 每个 Pipeline 节点是独立的 Spring Bean，通过 processName 映射
- NEWRULES 节点调用 Sparkling 决策引擎，Sparkling 通过 JSON-RPC 回调 feecalculator
- 节点间通过 `OrderRepayBizFlowContext` 共享上下文数据

> 详见 [current/还款.md](current/还款.md)

---

### 案例 2：工厂 + 策略模式（调账试算）

**场景**：调账试算根据调账方向（调增/调减）选择不同策略，按费用成分优先级分配金额。

**调用链**：

```
AdjustOrderCalculateController.adjustOrderV1(AdjustOrderV1Req)
  → AdjustOrderV1Factory.getAdjustOrderService(direction)
    → AdjustOrderDownV1Service.adjustOrder()  // 或 AdjustOrderUpV1Service
      → validateParam() → 排序订单 → 获取成分优先级 → adjustPlan() 分配金额
```

**设计要点**：
- 工厂模式根据 `direction`（UP/DOWN）选择策略实现
- 调减和调增的排序方向相反（调减升序先调早期，调增降序先恢复晚期）
- 成分优先级由 `feecalculator_adjust_component_order` 配置驱动，可动态调整
- 支持横向（TRANSVERSE）和纵向（LONGITUDINAL）两种调账维度
- 纯内存计算，无外部调用

> 详见 [current/调账.md](current/调账.md)

---

### 案例 3：灰度路由（借款试算）

**场景**：借款试算支持 Code/Sparkling 双路灰度，通过 6 种灰度模式控制计算路径。

**调用链**：

```
LoanTrialController.getLoanTrial(LoanTrialReq)
  → LoanTrialService.getLoanTrial()
    → 读取灰度配置 feecalculator_lend_bizflow_config
      → SINGLE_CODE / SINGLE_SPARKLING / DOUBLE / SINGLE_GRAY / DOUBLE_GRAY / DEMOTION_CODE
        → BizFlow Pipeline（Node1: 配置构建 → Node2: 计算还款计划）
```

**设计要点**：
- 灰度配置支持按 bank（资方）和 uid（用户）维度匹配
- DOUBLE 模式下 Code 主路 + 异步 Sparkling 对比，用于验证 Sparkling 准确性
- DEMOTION_CODE 模式下不支持返现优惠券，遇到返现券直接抛异常
- 灰度配置存储在 confplus 配置中心，可实时切换无需发版

> 详见 [current/借款.md](current/借款.md)

---

### 案例 4：账单还款优惠券循环试算

**场景**：账单制还款试算需要对每个优惠券分别执行完整试算流程，通过 BizFlow 循环节点实现。

**调用链**：

```
RepaymentTrialController.billRepayTrial(BillRepaymentTrialReqV3)
  → RepayTrialBizFlowService.billRepayTrial()
    → BizFlow Pipeline:
      P20001(参数校验) → P20002(查询账单) → P20003(循环节点)
        → [循环] PS200041 → PS200042(NEWRULES) → PS200043 → P20005 → P20006 → P200061
        → P20003(检查是否还有未试算优惠券)
      → P20007(聚合所有优惠券结果)
```

**设计要点**：
- P20003 作为循环节点，每次迭代深拷贝 BO 并设置当前优惠券
- 循环通过 fact 变量 `haveNotTrialCoupon` 控制是否继续
- 最终 P20007 聚合所有优惠券维度的试算结果，构建 `BillRepaymentTrialResp`

> 详见 [current/账单还款.md](current/账单还款.md)

---

## 相关文档

- [编码基线](coding-baseline.md) - 代码规范、Do/Don't 对照、扩展机制
- [技术架构](technical-architecture.md) - 架构模式
- [业务模型](business-model.md) - 业务流程