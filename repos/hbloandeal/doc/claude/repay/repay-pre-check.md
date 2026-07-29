# 分期还款提交前置校验接口（repayPreCheck）

## 一、概述

`repayPreCheck` 是一个**轻量级前置校验接口**，供 H5/APP 在用户进入分期还款提交流程前调用，提前判断本次还款组合是否满足校验规则（灵活还款互斥、打包还款白名单、同程订单限制、RepayFront 校验等）。

与完整的 [`/repayCheckSubmit`](../repay_check_submit_flow.md) 相比：

| 维度 | `/repayCheckSubmit` | `/repayPreCheck`（本接口） |
|------|--------------------|--------------------------|
| 目的 | 校验 + 组装还款确认页全量数据 | 仅做还款校验 |
| 实现 | 走完整 BizFlow 编排（多 Process + Component） | 直接复用 `PendingRepayStageCheckService#checkSubmit` |
| 返回 | `PendingRepayCheckSubmitResp`（确认页数据） | `PendingRepayPreCheckResp`（仅 `pass`） |
| 适用维度 | 分期制 / 账单制 | 仅分期制做校验，账单制直接放行 |

> **设计取舍（KISS/YAGNI）**：前置校验只需要"能不能提交"的结论，不需要确认页数据组装，因此直接复用既有 `checkSubmit`，不引入新的 BizFlow 流程。

## 二、接口定义

- **Controller**：`RepayPendingController#repayPreCheck`
  - 路径：`POST /repay/pending/repayPreCheck`
  - 位置：`hbloandeal-repay/src/main/java/cn/caijiajia/hbloandeal/repay/controller/RepayPendingController.java`
- **入参**：`PendingRepayCheckSubmitReq`（与 `/repayCheckSubmit` **完全一致**，复用同一请求体）
- **出参**：`PendingRepayPreCheckResp`
  - 位置：`hbloandeal-common/src/main/java/cn/caijiajia/hbloandeal/repay/resp/PendingRepayPreCheckResp.java`

```json
// 返回体
{
  "pass": true   // 是否校验通过
}
```

> 校验**不通过**时不会返回 `pass=false`，而是由 `checkSubmit` 抛出 `CjjClientException`，经统一异常通道向前端返回错误码与提示（与 `/repayCheckSubmit` 一致）。返回体存在 `pass` 字段是为兼容 iOS（不接受 `void` 返回）。

## 三、Service 逻辑

**类**：`MyPendingRepayService#preRepayCheck`
**位置**：`hbloandeal-repay/src/main/java/cn/caijiajia/hbloandeal/repay/service/pending/MyPendingRepayService.java`

处理步骤：

1. **生成 repayToken**（`ensureRepayToken`）——若入参未传，生成 UUID，作为 RepayFront 校验的业务流水号 `bizSerial`。
2. **构建待还业务对象**——调用 `pendingRepayPrepareService.buildPendingRepayCheckBo(...)`（与 `pendingRepayTrial` 同一构建约定）。
3. **仅分期制做校验**——判断 `pendingRepayCheckBo.getRepayDimension()`：
   - `REPAY_STAGE`（分期制）：设置 `repayToken`、`isNegotiate`（存在 `negotiatePlanQueryResp` 即为展期/协商还款），调用 `pendingRepayStageCheckService.checkSubmit(bo, ACTION_TYPE_CHECK)`。
   - 其他维度（`REPAY_BILL` 账单制）：无需前置校验，直接放行。
4. **返回结果**——校验未抛异常即返回 `PendingRepayPreCheckResp(pass=true)`。

> 复用的 `checkSubmit` 内部校验逻辑详见 [还款提交校验业务流程说明 · 第三章](../repay_check_submit_flow.md#三分期制订单还款校验逻辑详解)。

## 四、时序图

```mermaid
sequenceDiagram
    actor 前端 as H5/APP
    participant Controller as RepayPendingController
    participant Service as MyPendingRepayService
    participant Prepare as PendingRepayPrepareService
    participant StageCheck as PendingRepayStageCheckService
    participant RepayFront as RepayFrontFeignClient

    前端->>Controller: POST /repay/pending/repayPreCheck
    activate Controller
    Controller->>Service: preRepayCheck(req)
    activate Service
    Service->>Service: ensureRepayToken() 生成/复用 repayToken
    Service->>Prepare: buildPendingRepayCheckBo(...)
    Prepare-->>Service: PendingRepayCheckBo

    alt 分期制 REPAY_STAGE
        Service->>Service: 设置 repayToken / isNegotiate
        Service->>StageCheck: checkSubmit(bo, ACTION_TYPE_CHECK)
        activate StageCheck
        StageCheck->>StageCheck: freeRepayCheck / 打包校验 / 同程校验
        StageCheck->>RepayFront: repayCheck()
        RepayFront-->>StageCheck: 校验结果
        alt 校验失败
            StageCheck-->>Service: 抛出 CjjClientException
            Service-->>前端: 统一异常通道返回错误码
        end
        StageCheck-->>Service: 校验通过
        deactivate StageCheck
    else 账单制 REPAY_BILL
        Service->>Service: 直接放行
    end

    Service-->>Controller: PendingRepayPreCheckResp(pass=true)
    deactivate Service
    Controller-->>前端: { "pass": true }
    deactivate Controller
```

## 五、单元测试

**类**：`MyPendingRepayServiceTest`
**位置**：`hbloandeal-repay/src/test/java/cn/caijiajia/hbloandeal/repay/service/pending/MyPendingRepayServiceTest.java`

覆盖场景：

| 用例 | 场景 | 断言 |
|------|------|------|
| `preRepayCheck_stage_shouldCallPreCheckSubmit` | 分期制 | 生成 repayToken、`isNegotiate=false`、调用 `checkSubmit`、`pass=true` |
| `preRepayCheck_stage_shouldReuseRepayToken` | 分期制且入参已带 token | 复用传入 token、`pass=true` |
| `preRepayCheck_bill_shouldSkip` | 账单制 | **不**调用 `checkSubmit`、`pass=true` |

---

**相关 JIRA**：REQ-34783
**关联文档**：[还款提交校验业务流程说明](../repay_check_submit_flow.md)