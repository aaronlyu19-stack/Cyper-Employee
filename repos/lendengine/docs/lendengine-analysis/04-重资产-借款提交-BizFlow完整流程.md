# 重资产-借款提交 (BizFlow 完整流程)

> **核心范围:**
> - Controller: `LendController.confirmLend()`
> - Service: `LendApplyProxyCommitService`, `LendApplyCommitServiceImpl`
> - BizFlow Key: `PF-lendbizLendEngine_LendApply_HeavyAsset_Commit_migrate`
> - 业务类型: CASH
> - 产品代码: CASH（重资产标识）

---

## 1. 功能概述

重资产借款提交是 LendEngine 核心业务流程中最复杂的环节，负责将用户的借款申请正式提交到BizFlow流程引擎执行。该流程涵盖参数装配、数据校验、借款记录持久化、风控审核、资方放款处理、协议创建等多个关键节点，支持同步和异步两种执行模式。

**核心职责:**
1. 接收用户借款确认请求
2. 构建BizFlow执行上下文
3. 触发完整的借款申请BizFlow流程
4. 处理风控审核回调和资方放款结果通知

---

## 2. 接口定义

### 2.1 请求路径

```
POST /lend/lend_confirm
```

### 2.2 请求参数 (LendConfirmReq)

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| bizType | String | 是 | 业务类型 (CASH) |
| bizSerial | String | 是 | 业务流水号 |
| uid | String | 是 | 用户ID |
| lendAmount | BigDecimal | 是 | 借款金额 |
| stage | Integer | 是 | 分期数 |
| lendCardId | String | 否 | 借款卡ID (白条不需要) |
| productCd | String | 否 | 产品代码 |
| bizTypeTag | String | 否 | 业务类型标签 |
| couponId | String | 否 | 优惠券ID |
| equityToken | String | 否 | 权益Token |
| equityProductCd | String | 否 | 权益产品代码 |

### 2.3 响应参数 (LendConfirmResp)

| 字段 | 类型 | 说明 |
|------|------|------|
| bizSerial | String | 业务流水号 |
| lendApplyId | Long | 借款申请ID |
| orderNo | String | 订单号 |
| lendAmount | BigDecimal | 借款金额 |
| stage | Integer | 分期数 |
| status | String | 状态 |

---

## 3. 核心流程图

```mermaid
graph TD
    Start[「开始」借款申请-主流程-重资产-借款提交] --> Node1[参数装配「重资产」]
    Node1 --> Node2[参数校验「重资产」]
    Node2 --> Rebuild{节点5791751<br/>rebuildOrder?}
    Rebuild -->|true| RebuildPersist[重建订单持久化「重资产」]
    Rebuild -->|false| RecordPersist[借款记录持久化]
    RebuildPersist --> RecordPersist
    RecordPersist --> RecordJudge{「判断」借款记录持久化}
    RecordJudge -->|成功| ResourceTry[借款资源Try]
    RecordJudge -->|失败| RecordFail[借款记录置失败] --> End1
    ResourceTry --> ResourceJudge{「判断」借款资源Try}
    ResourceJudge -->|成功| EquityHold[借款权益hold]
    ResourceJudge -->|失败| ResourceCancel[借款资源Cancel] --> OrderCancel[借款订单Cancel] --> End1
    EquityHold --> EquityAssemble[借款权益数据组装]
    EquityAssemble --> StageOrderTry[借款订单Try「重资产」]
    StageOrderTry --> OrderJudge{「判断」借款订单Try}
    OrderJudge -->|成功| OrderProceed[创建订单后续处理]
    OrderJudge -->|失败| OrderCancel
    OrderProceed --> CutLine[断直连模式获取]
    CutLine --> Agreement[协议创建流程]
    Agreement --> RiskAudit[风控审核]
    RiskAudit --> RiskJudge{「判断」风控结果}
    RiskJudge -->|成功| LendProcess[资方放款处理流程]
    RiskJudge -->|失败| AuditFail[风控审核失败后置] --> HeavyToLightCheck[重资产导轻资产-前置校验]
    LendProcess --> LendProcessJudge{「判断」资方放款处理流程}
    LendProcessJudge -->|成功| HoldDecision[借款hold帐决策]
    LendProcessJudge -->|失败| LendFail[资方放款流程失败后处理] --> OrderCancel
    HoldDecision --> HoldWait[借款hold帐等待]
    HoldWait --> HoldCheck{重资产订单重建判断}
    HoldCheck -->|lendHoldEnabled| RebuildFlow[重建借款申请流程]
    HoldCheck -->|heavyToLightCheckSuccess| HeavyToLight[重资产导轻资产-前置校验]
    HoldCheck -->|默认| RecordFail
    RebuildFlow --> End1
    HeavyToLight --> HeavyToLightJudge{重转轻新流程灰度}
    HeavyToLightJudge -->|h2lStrategy| NewHeavyToLight[重导轻新流程]
    HeavyToLightJudge -->|默认| LightFlow[导轻子流程]
    NewHeavyToLight --> ResourceConfirm[借款资源Confirm]
    LightFlow --> ResourceConfirm
    ResourceConfirm --> OrderConfirm[借款订单Confirm「通用」]
    OrderConfirm --> FocusConfirm[FocusLoanZhx-Confirm]
    FocusConfirm --> Notify[通知docking订单信息]
    Notify --> Success[借款申请流程成功完成]
    Success --> End2[结束]
    End1[结束]
```

---

## 4. 代码调用链路

### 4.1 Controller 层

```
LendController.confirmLend()
    ↓
LendApplyProxyCommitService.buildLendApplyCommitInput()
    ↓
LendApplyProxyCommitService.commit()
    ↓
LendApplyCommitServiceImpl.commit()
    ↓
LendApplyCommitServiceImpl.doCommit()
    ↓
LendApplyCommitServiceImpl.doCommitHeavy()  // 重资产走这里
    ↓
LendApplyCommitServiceImpl.runCommit()
    ↓
LendBizFlowClient.simpleRun()
    ↓
BizFlow 流程引擎执行
```

### 4.2 关键类路径

| 类型 | 路径 |
|------|------|
| Controller | `lendengine/src/main/java/cn/caijiajia/lendengine/controller/LendController.java` |
| 代理服务 | `lendengine/src/main/java/cn/caijiajia/lendengine/lendapply/LendApplyProxyCommitService.java` |
| 提交服务实现 | `lendengine/src/main/java/cn/caijiajia/lendengine/lendapply/service/LendApplyCommitServiceImpl.java` |
| 提交输入DTO | `lendengine/src/main/java/cn/caijiajia/lendengine/lendapply/bizflow/dto/input/LendApplyCommitInput.java` |
| 提交输出DTO | `lendengine/src/main/java/cn/caijiajia/lendengine/lendapply/bizflow/dto/output/LendApplyCommitOutput.java` |
| 提交上下文 | `lendengine/src/main/java/cn/caijiajia/lendengine/lendapply/bizflow/dto/context/LendApplyCommitContext.java` |
| BizFlow客户端 | `lendengine/src/main/java/cn/caijiajia/lendengine/lendapply/bizflow/service/bizflowclient/ILendBizFlowClient.java` |

---

## 5. BizFlow 流程节点详细说明

### 5.1 开始节点

| 属性 | 值 |
|------|-----|
| nodeKey | `node_1694486166345_713135` |
| nodeName | 「开始」借款申请-主流程-重资产-借款提交 |
| nodeType | SYSTEM_TRIGGER |
| nodeBizKey | SYSTEM_TRIGGER |

### 5.2 核心 PROCESS 节点

| 序号 | nodeKey | nodeName | processName | 职责 |
|------|---------|----------|-------------|------|
| 1 | nodeKey66054141 | 参数装配「重资产」 | lendApplyDataAssembleHeavyAsset | 组装借款申请所需的所有参数，包括用户信息、产品信息、额度信息等 |
| 2 | nodeKey27404647 | 参数校验「重资产」 | lendApplyDataCheckHeavyAsset | 校验必填参数、业务规则、额度有效性等 |
| 3 | nodeKey52484959 | 借款记录持久化 | lendApplyRecordPersistence | 创建 LendApply 和 LendRecord 记录，持久化到数据库 |
| 4 | nodeKey38921707 | 借款记录置失败 | lendApplyRecordMakeFailure | 当流程异常时，将借款记录状态置为失败 |
| 5 | nodeKey94252118 | 借款资源Try | lendApplyLendResourceTry | 尝试锁定用户额度资源 |
| 6 | nodeKey99328755 | 借款订单Cancel | lendApplyStageOrderCancel | 取消/回滚已创建的借款订单 |
| 7 | nodeKey58209951 | 借款资源Cancel | lendApplyLendResourceCancel | 释放已锁定的额度资源 |
| 8 | nodeKey29499928 | 创建订单前序处理 | lendApplyStageOrderTryPrevious | 创建借款订单前的预处理工作 |
| 9 | nodeKey94325049 | 借款订单Try「重资产」 | lendApplyStageOrderTryHeavyAsset | 尝试创建分期借款订单 |
| 10 | nodeKey19674586 | 创建订单后续处理 | lendApplyStageOrderTryProceed | 订单创建成功后的后续处理 |
| 11 | nodeKey84702782 | 断直连模式获取 | lendApplyCutLineMode | 获取当前是否为断直连模式 |
| 12 | nodeKey8293276 | 协议创建流程 | (子流程) | 调用协议创建子流程 |
| 13 | nodeKey4530407 | 借款申请流程成功完成 | lendApplySuccessComplete | 流程成功完成后的处理 |
| 14 | nodeKey47102682 | 借款资源Confirm | lendApplyLendResourceConfirm | 确认/冻结额度资源 |
| 15 | nodeKey75372107 | 借款订单Confirm「通用」 | lendApplyStageOrderConfirmDefault | 确认分期借款订单 |
| 16 | nodeKey37757124 | FocusLoanZhx-Confirm | lendApplyFocusLoanZhxConfirm | 特定资方的确认处理 |
| 17 | nodeKey89497278 | 通知docking订单信息 | lendApplyNotifyDockingOrderInfo | 通知资方订单信息 |
| 18 | nodeKey61046808 | 风控审核失败后置 | lendApplyLendAuditFailedProceed | 风控审核失败后的处理逻辑 |
| 19 | nodeKey64362686 | 资方放款流程成功后处理 | lendApplyDockingLendProcessSuccessProceed | 资方放款成功后的处理 |
| 20 | nodeKey56018933 | 资方放款流程失败后处理 | lendApplyDockingLendProcessFailedProceed | 资方放款失败后的处理 |
| 21 | nodeKey68639634 | 借款hold帐等待 | lendApplyLendHoldWaiting | 借款额度hold等待处理 |
| 22 | nodeKey24175268 | 借款hold帐决策 | lendApplyLendHoldDecision | 借款额度hold决策 |
| 23 | nodeKey34797562 | 重资产导轻资产-前置校验 | lendApplyHeavyToLightPreviousCheck | 重资产转轻资产的前置校验 |
| 24 | nodeKey83255575 | 重建订单持久化「重资产」 | lendApplyRebuildRecordPersistence | 重建借款申请记录的持久化 |

### 5.3 LOGIC_JUDGE 条件判断节点

| 序号 | nodeKey | nodeName | 判断条件 |
|------|---------|----------|----------|
| 1 | nodeKey80075730 | 「判断」借款记录持久化 | orderPersistenceSuccess == true |
| 2 | nodeKey77954729 | 「判断」借款订单Try | stageOrderLockSuccess == true |
| 3 | nodeKey96230034 | 「判断」借款资源Try | lendResourceLockSuccess == true |
| 4 | nodeKey90005701 | 「判断」风控结果回调及查询 | loanAuditSuccess == true |
| 5 | nodeKey79662845 | 「判断」资方放款处理流程 | dockingLendProcessSuccess == true |
| 6 | nodeKey86281187 | 节点5791751 | rebuildOrder == true |
| 7 | nodeKey65449568 | 重资产订单重建判断 | lendHoldEnabled / heavyToLightCheckSuccess |
| 8 | node_1717408202446_129744 | 重转轻新流程灰度 | h2lStrategy == true |

### 5.4 FLOW 子流程节点

| 序号 | nodeKey | nodeName | 子流程Key |
|------|---------|----------|-----------|
| 1 | nodeKey78970090 | 资方放款处理流程 | PF-subflowLendEngine_LendApply_HeavyAsset_LendProcess_migrate |
| 2 | nodeKey10999754 | 重建借款申请流程 | PF-subflow20211209101129_migrate |
| 3 | nodeKey36189105 | 导轻子流程 | PF-subflowLendEngine_LendApply_HeavyAsset_HeavyToLight_migrate |
| 4 | node_1705975119657_727766 | 风控审核 | PF-subflow-2024-01-161705371812981 |
| 5 | node_1717408259364_373693 | 重导轻新流程 | PF-subflow-2024-06-031717401399942 |

### 5.5 特殊 PROCESS 节点

| nodeKey | nodeName | processName | 说明 |
|---------|----------|-------------|------|
| 3f33726a-3656-430c-ad63-40af49db89fc | 借款权益hold | lendApplyLendEquityHold | 借款权益额度hold |
| 28f4c150-7fdf-4b3d-b229-c244a4c6fa85 | 借款权益数据组装 | lendApplyLendEquityAssemble | 借款权益数据组装 |
| b61f00f8-51d2-48d4-91e3-25c93edfa447 | 借款权益创建 | lendApplyLendEquityCreate | 借款权益创建 |

### 5.6 END 结束节点

| nodeKey | nodeName | 说明 |
|---------|----------|------|
| nodeKey97524252 | 结束 | 流程异常/中断结束 |
| nodeKey10452805 | 结束 | 流程正常完成结束 |

---

## 6. LendApplyCommitContext 数据流转

### 6.1 核心数据结构

```java
LendApplyCommitContext
├── LendApplyCommitInput input          // 输入参数
├── LendApplyBo lendApplyBo            // 借款申请业务对象
├── BlockSceneOutput blockSceneOutput  // 阻断场景输出
└── Map<String, Object> facts          // BizFlow上下文数据
```

### 6.2 Context 关键字段

| 字段 | 说明 | 来源节点 |
|------|------|----------|
| orderPersistenceSuccess | 借款记录持久化是否成功 | nodeKey80075730 |
| stageOrderLockSuccess | 借款订单锁定是否成功 | nodeKey77954729 |
| lendResourceLockSuccess | 借款资源锁定是否成功 | nodeKey96230034 |
| loanAuditSuccess | 风控审核是否成功 | nodeKey90005701 |
| dockingLendProcessSuccess | 资方放款处理是否成功 | nodeKey79662845 |
| rebuildOrder | 是否重建订单 | nodeKey86281187 |
| lendHoldEnabled | 是否启用借款hold | nodeKey65449568 |
| heavyToLightCheckSuccess | 重资产转轻资产是否成功 | nodeKey65449568 |
| h2lStrategy | 重转轻新流程策略 | node_1717408202446_129744 |

---

## 7. LendApply 状态机流转

```
INIT(初始化)
    ↓
PENDING_AUDIT(待风控审核)
    ↓ (风控审核通过)
PENDING_LOAN(待放款)
    ↓ (资方放款成功)
LOAN_SUCCESS(放款成功)
    ↓
REPAYING(还款中)
    ↓
REPAID(已还清)

或:

PENDING_AUDIT(待风控审核)
    ↓ (风控审核失败)
AUDIT_FAILED(审核失败)
    ↓

PENDING_LOAN(待放款)
    ↓ (资方放款失败)
LOAN_FAILED(放款失败)
    ↓
```

---

## 8. 外部依赖服务

| 服务 | 说明 | 调用方式 |
|------|------|----------|
| loan | 订单创建、查询 | Feign |
| card | 银行卡管理 | Feign |
| paymentcore | 支付处理 | Feign |
| realrisk | 风险评估 | Feign |
| decisionflow | 决策引擎 | Feign |
| feecalculator | 费用计算 | Feign |
| coupon | 优惠券 | Feign |
| contract/esign | 合同签署 | Feign |
| fundconfig | 资金配置 | Feign |

---

## 9. 数据库表操作

| 表名 | 操作 | 说明 |
|------|------|------|
| t_lend_apply | INSERT/UPDATE | 借款申请记录 |
| t_lend_record | INSERT/UPDATE | 借款记录 |
| t_order_payoff | INSERT | 分期还款计划 |
| t_event | INSERT | 事件追踪 |

---

## 10. 异常场景和补偿机制

### 10.1 异常场景

1. **参数校验失败**: 抛出参数异常，中断流程
2. **额度不足**: 返回空方案或提示额度不足
3. **借款记录持久化失败**: 调用 nodeKey38921707 置失败状态
4. **订单创建失败**: 调用 nodeKey99328755 取消订单
5. **风控审核失败**: 调用 nodeKey61046808 处理失败后置
6. **资方放款失败**: 调用 nodeKey56018933 处理失败后置
7. **断直连模式异常**: 根据配置决定是否重试

### 10.2 补偿机制

- **幂等锁**: 使用 `BizFlowConcurrencyIdempotentLock` 保证幂等性
- **缓存清理**: 每次执行前清理 `LendBizCache`
- **状态回滚**: 各节点异常时自动触发补偿节点
- **重试策略**: 节点配置 `runExceptionStrategy` 支持重试

---

## 11. 配置开关影响

| 开关 | 配置Key | 影响 |
|------|---------|------|
| 重资产转轻资产 | heavyToLightCheckSuccess | 决定是否走重转轻流程 |
| 借款Hold | lendHoldEnabled | 决定是否启用借款额度Hold |
| 重建订单 | rebuildOrder | 决定是否重建订单 |
| 重转轻新流程 | h2lStrategy | 决定走新流程还是旧流程 |

---

## 12. 测试要点提示

### 12.1 单元测试重点

1. **参数装配和校验**: 测试各种参数组合的校验逻辑
2. **状态流转**: 测试各节点成功/失败的状态变化
3. **异常处理**: 测试各节点异常时的补偿机制
4. **断直连模式**: 测试断直连和非断直连模式的差异
5. **重资产转轻资产**: 测试重转轻的各种场景

### 12.2 Mock 要点

1. 所有 Feign 客户端需要 Mock
2. Mapper 层使用 H2 数据库或 Mock
3. Redis 操作使用嵌入式 Redis 或 Mock
4. MQ 消息发送 Mock 验证

### 12.3 运行命令

```bash
# 运行提交服务测试
mvn test -Dtest=LendApplyCommitServiceTest -P arch-v2,nexus,jdk17,sit,sit-sub

# 运行BizFlow集成测试
mvn test -Dtest=HeavyAssetCommitBizFlowIntegrationTest -P arch-v2,nexus,jdk17,sit,sit-sub

# 运行所有相关测试
mvn test -Dtest=LendApplyCommitServiceTest,HeavyAssetCommitBizFlowIntegrationTest -P arch-v2,nexus,jdk17,sit,sit-sub
```

---

## 13. 测试类信息

### 13.1 测试类路径

| 测试类 | 路径 |
|--------|------|
| LendApplyCommitServiceTest | `lendengine/src/test/java/cn/caijiajia/lendengine/lendapply/service/LendApplyCommitServiceTest.java` |
| HeavyAssetCommitBizFlowIntegrationTest | `lendengine/src/test/java/cn/caijiajia/lendengine/lendapply/bizflow/HeavyAssetCommitBizFlowIntegrationTest.java` |

### 13.2 测试场景覆盖表

| 测试场景 | 测试类 | 状态 |
|----------|--------|------|
| 正常提交进入BizFlow | LendApplyCommitServiceTest | ⬜ |
| 参数校验失败 | LendApplyCommitServiceTest | ⬜ |
| 用户状态异常被拒绝 | LendApplyCommitServiceTest | ⬜ |
| 完整BizFlow流程串联 | HeavyAssetCommitBizFlowIntegrationTest | ⬜ |
| 审核失败停止 | HeavyAssetCommitBizFlowIntegrationTest | ⬜ |
| 放款失败补偿 | HeavyAssetCommitBizFlowIntegrationTest | ⬜ |
| Context数据完整性 | HeavyAssetCommitBizFlowIntegrationTest | ⬜ |
| 外部服务异常处理 | HeavyAssetCommitBizFlowIntegrationTest | ⬜ |

---

## 14. 版本信息

| 项目 | 值 |
|------|-----|
| BizFlow Key | PF-lendbizLendEngine_LendApply_HeavyAsset_Commit_migrate |
| BizFlow Version | 14 |
| 业务类型 | CASH |
| 产品代码 | CASH |
| 触发类型 | SYSTEM_TRIGGER |
| 运行模式 | STATEFUL (有状态) |

---

*文档生成时间: 2026-03-02*
*基于 MCP 获取的真实 BizFlow 节点信息生成*
