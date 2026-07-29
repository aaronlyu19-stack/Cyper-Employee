# 轻资产-借款提交 (BizFlow 完整流程)

> **核心范围:**
> - Controller: `LendController.confirmLend()`
> - Service: `LendApplyProxyCommitService`, `LendApplyCommitServiceImpl`
> - BizFlow Key: `PF-lendbizLendEngine_LendApply_LightAsset_Commit_migrate`
> - Version: 7
> - 业务类型: CASH（bizType，轻资产资产属性为 LIGHT_ASSET）
> - 产品代码: TT_CASH（轻资产标识，productCd 强制置 null）
> - 触发类型: SYSTEM_TRIGGER
> - 运行模式: STATEFUL (有状态)

---

## 1. 功能概述

轻资产借款提交是 LendEngine 核心业务流程之一，与重资产流程相比，轻资产流程具有以下**关键差异**：

1. **不支持优惠券**: couponId 必须为 null
2. **productCd 强制置 null**: `BizTypeToProductCdConverter` 对轻资产强制转换
3. **预借款决策**: 轻资产特有的 `preLightLoan` 分支，支持先授信再放款
4. **轻资产轮询机制**: 支持在放款失败后重新路由到其他银行并重试
5. **无协议创建流程**: 轻资产不走协议创建子流程
6. **无断直连模式**: 轻资产不需要断直连处理
7. **风控审核直连**: 轻资产直接在主流程中执行风控审核节点，不通过独立子流程

**核心职责:**
1. 接收用户借款确认请求
2. 构建 BizFlow 执行上下文
3. 触发完整的轻资产借款申请 BizFlow 流程
4. 处理风控审核回调、授信结果和资方放款结果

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
| lendCardId | String | 是 | 借款卡ID（轻资产必填） |
| productCd | String | 否 | 产品代码（轻资产强制置 null） |
| bizTypeTag | String | 否 | 业务类型标签 |
| couponId | String | 否 | 优惠券ID（轻资产必须为 null） |
| equityToken | String | 否 | 权益Token |
| equityProductCd | String | 否 | 权益产品代码 |

### 2.3 轻资产入口校验 (LendApplyEntranceLightAssetResolver)

| 校验项 | 规则 |
|--------|------|
| bank | 不允许为 null |
| assetId | 不允许为 null |
| lendCardId | 不允许为 null |
| couponId | 必须为 null（轻资产不支持优惠券） |

---

## 3. 核心流程图

### 3.1 ���流程

```mermaid
graph TD
    Start[「开始」系统触发] --> DataAssemble[参数装配]
    DataAssemble --> DataCheck[参数校验]
    DataCheck --> RebuildJudge{rebuildOrder?}
    RebuildJudge -->|true| RebuildPersist[重建订单持久化「轻资产」]
    RebuildJudge -->|false| RecordPersist[借款记录持久化]
    RebuildPersist --> RecordPersist
    RecordPersist --> PersistJudge{orderPersistenceSuccess?}
    PersistJudge -->|false| RecordFail[借款记录置失败]
    PersistJudge -->|成功| OrderPrev[创建订单前序处理]
    OrderPrev --> OrderProceed[创建订单后续处理]
    OrderProceed --> PreLightLoan{决策-预借款<br/>preLightLoan?}
    PreLightLoan -->|true| CreditAudit[子流程: 授信流程]
    PreLightLoan -->|false| ResourceTry[借款资源Try]
    CreditAudit --> CreditJudge{决策-授信成功<br/>amountLimitCheckSuccess?}
    CreditJudge -->|true| ResourceTry
    CreditJudge -->|false| RecordFail2[借款记录置失败]
    ResourceTry --> ResourceJudge{lendResourceLockSuccess?}
    ResourceJudge -->|true| EquityHold[借款权益hold]
    ResourceJudge -->|false| ResourceCancel[借款资源Cancel]
    EquityHold --> EquityAssemble[借款权益数据组装]
    EquityAssemble --> EquityCreate[借款权益创建]
    EquityCreate --> AuditSubmit[风控审核提交]
    AuditSubmit --> AuditResult[风控结果回调及查询]
    AuditResult --> AuditJudge{loanAuditSuccess?}
    AuditJudge -->|成功| LendProcess[子流程: 资方放款处理流程「轻资产」]
    AuditJudge -->|false| AuditFail[风控审核失败后置]
    LendProcess --> LendJudge{dockingLendProcessSuccess?}
    LendJudge -->|true| LendSuccessProceed[资方放款流程成功后处理]
    LendJudge -->|false| LendFailProceed[资方放款流程失败后处理]
    LendSuccessProceed --> ResourceConfirm[借款资源Confirm]
    ResourceConfirm --> SuccessComplete[借款申请流程成功完成]
    SuccessComplete --> End1[结束]

    AuditFail --> ResourceCancel
    LendFailProceed --> HoldDecision[借款hold帐决策]
    HoldDecision --> HoldWait[借款hold帐等待]
    HoldWait --> ResourceCancel

    ResourceCancel --> HoldEnabled{lendHoldEnabled?}
    HoldEnabled -->|true| RebuildFlow[子流程: 重建借款申请流程]
    HoldEnabled -->|false| DockingCall{资方放款<br/>dockingLendCallSuccess?}
    DockingCall -->|true| EquityCancel[借款权益取消]
    DockingCall -->|false| RecordFail3[借款记录置失败]
    EquityCancel --> RecordFail3
    RebuildFlow --> End2[结束]
    RecordFail --> End2
    RecordFail2 --> End2
    RecordFail3 --> End2
```

---

## 4. 代码调用链路

### 4.1 Controller 层

```
LendController.confirmLend()
    ↓
LendApplyProxyCommitService.buildLendApplyCommitInput()
    ↓  (轻资产: productCd 强制置 null, couponId 必须为 null)
LendApplyProxyCommitService.commit()
    ↓
LendApplyCommitServiceImpl.commit()
    ↓
LendApplyCommitServiceImpl.doCommit()
    ↓
LendApplyBizFlowRouteService.routeBizFlowType()
    ↓  (通过 FacadeFundConfigClient.userAccTypeCode 判断 AssetAttributeEnum.LIGNT_ASSET)
LendApplyCommitServiceImpl.doCommitLight()  // @FlowNode(nodeId = LENDENGINE_LIGHT_FUND)
    ↓
LendApplyCommitServiceImpl.runCommit()
    ↓
LendBizFlowClient.simpleRun(BizFlowKeyEnum.LEND_APPLY_LIGHT_ASSET_COMMIT, ...)
    ↓
BizFlow 流程引擎执行
```

### 4.2 关键类路径

| 类型 | 路径 |
|------|------|
| Controller | `lendengine/.../controller/LendController.java` |
| 代理服务 | `lendengine/.../lendapply/LendApplyProxyCommitService.java` |
| 提交服务实现 | `lendengine/.../lendapply/service/LendApplyCommitServiceImpl.java` |
| 路由服务 | `lendengine/.../lendapply/bizflow/service/LendApplyBizFlowRouteService.java` |
| BizFlow选择器 | `lendengine/.../lendapply/bizflow/service/BfLendApplyFlowSelector.java` |
| 轻资产入口校验 | `lendengine/.../lendapply/bizflow/resolver/LendApplyEntranceLightAssetResolver.java` |
| 提交输入DTO | `lendengine/.../lendapply/bizflow/dto/input/LendApplyCommitInput.java` |
| 提交上下文 | `lendengine/.../lendapply/bizflow/dto/context/LendApplyCommitContext.java` |

---

## 5. BizFlow 主流程节点详细说明

### 5.1 触发节点

| 属性 | 值 |
|------|-----|
| nodeKey | `node_1694487654312_49832` |
| nodeName | 系统触发 |
| nodeType | TRIGGER_METHOD (SYSTEM_TRIGGER) |

### 5.2 核心 PROCESS 节点

| 序号 | nodeKey | nodeName | processName | 职责 |
|------|---------|----------|-------------|------|
| 1 | `nodeKey40902440` | 参数装配 | lendApplyDataAssemble | 组装借款申请所需的所有参数 |
| 2 | `nodeKey3671538` | 参数校验 | lendApplyDataCheck | 校验必填参数、业务规则 |
| 3 | `nodeKey450407` | 重建订单持久化「轻资产」 | lendApplyRebuildRecordPersistence | 重建借款申请记录的持久化 |
| 4 | `nodeKey61096893` | 借款记录持久化 | lendApplyRecordPersistence | 创建 LendApply 和 LendRecord 记录 |
| 5 | `nodeKey21896701` | 创建订单前序处理 | lendApplyStageOrderTryPrevious | 创建借款订单前的预处理 |
| 6 | `nodeKey3098112` | 创建订单后续处理 | lendApplyStageOrderTryProceed | 订单创建成功后的后续处理 |
| 7 | `nodeKey97676602` | 借款资源Try | lendApplyLendResourceTry | 尝试锁定用户额度资源（TCC-Try） |
| 8 | `db3239eb-...` | 借款权益hold | lendApplyLendEquityHold | 借款权益额度 hold |
| 9 | `aea743cc-...` | 借款权益数据组装 | lendApplyLendEquityAssemble | 借款权益数据组装 |
| 10 | `da4212f3-...` | 借款权益创建 | lendApplyLendEquityCreate | 借款权益创建 |
| 11 | `nodeKey47215137` | 风控审核提交 | lendApplyLendAuditSubmit | 提交风控审核请求 |
| 12 | `nodeKey12681172` | 风控结果回调及查询 | lendApplyLendAuditResult | 获取风控审核结果 |
| 13 | `nodeKey23654407` | 资方放款流程成功后处理 | lendApplyDockingLendProcessSuccessProceed | 资方放款成功后的处理 |
| 14 | `nodeKey90786496` | 借款资源Confirm | lendApplyLendResourceConfirm | 确认/冻结额度资源（TCC-Confirm） |
| 15 | `nodeKey39209897` | 借款申请流程成功完成 | lendApplySuccessComplete | 流程成功完成后的处理 |
| 16 | `945fa2d3-...` | 借款权益取消 | lendApplyLendEquityCancel | 取消借款权益 |
| 17 | `nodeKey9817475` | 借款记录置失败 | lendApplyRecordMakeFailure | 将借款记录状态置为失败 |
| 18 | `nodeKey95083691` | 借款资源Cancel | lendApplyLendResourceCancel | 释放已锁定的额度资源（TCC-Cancel） |
| 19 | `nodeKey8887620` | 风控审核失败后置 | lendApplyLendAuditFailedProceed | 风控审核失败后的处理 |
| 20 | `nodeKey78622327` | 资方放款流程失败后处理 | lendApplyDockingLendProcessFailedProceed | 资方放款失败后的处理 |
| 21 | `nodeKey88407401` | 借款hold帐决策 | lendApplyLendHoldDecision | 借款额度 hold 决策 |
| 22 | `nodeKey65862476` | 借款hold帐等待 | lendApplyLendHoldWaiting | 借款额度 hold 等待处理 |

### 5.3 LOGIC_JUDGE 条件判断节点

| 序号 | nodeKey | nodeName | 判断条件 | 分支说明 |
|------|---------|----------|----------|----------|
| 1 | `nodeKey26294117` | 节点4621330 | rebuildOrder == true | true→重建持久化; false→借款记录持久化 |
| 2 | `nodeKey20606522` | 节点5258368 | orderPersistenceSuccess == false | false→借款记录置失败; 默认→订单前序处理 |
| 3 | `nodeKey65175467` | 决策-预借款 | preLightLoan == true | true→授信流程; false→借款资源Try |
| 4 | `nodeKey66603246` | 决策-授信成功 | amountLimitCheckSuccess == true | true→借款资源Try; false→借款记录置失败 |
| 5 | `nodeKey20011536` | 节点9445133 | lendResourceLockSuccess == true | true→权益hold; false→资源Cancel |
| 6 | `nodeKey81647618` | 节点969808 | loanAuditSuccess == false | 默认→放款处理; false→审核失败后置 |
| 7 | `nodeKey79645177` | 节点8821790 | dockingLendProcessSuccess == true | true→成功后处理; 默认→失败后处理 |
| 8 | `nodeKey16764467` | 节点2237124 | lendHoldEnabled == true | true→重建借款申请; 默认→资方放款判断 |
| 9 | `1d987660-...` | 资方放款 | dockingLendCallSuccess == true | true→权益取消; 默认→借款记录置失败 |

### 5.4 FLOW 子流程节点

| 序号 | nodeKey | nodeName | 子流程Key | 版本 |
|------|---------|----------|-----------|------|
| 1 | `nodeKey28789605` | 授信流程 | PF-subflowLendEngine_LendApply_Credit_Audit_migrate | v2 |
| 2 | `nodeKey13348236` | 资方放款处理流程「轻资产」 | PF-subflowLendEngine_LendApply_LightAsset_LendProcess_migrate | v3 |
| 3 | `nodeKey5398308` | 重建借款申请流程 | PF-subflowLendEngine_LendApply_LightAsset_RebuildLendApply_migrate | v1 |

### 5.5 END 结束节点

| nodeKey | nodeName | 说明 |
|---------|----------|------|
| `nodeKey35235420` | 结束 | 流程正常完成结束 |
| `nodeKey35308169` | 结束 | 流程异常/中断结束 |

---

## 6. 子流程详细说明

### 6.1 授信流程 (Credit_Audit)

> **BizFlow Key:** `PF-subflowLendEngine_LendApply_Credit_Audit_migrate`
> **Version:** 2
> **触发类型:** INPROCESS_TRIGGER
> **运行模式:** STATEFUL

#### 流程图

```mermaid
graph TD
    Start[开始] --> CreditSubmit[授信提交]
    CreditSubmit --> CreditResult[授信结果获取]
    CreditResult --> LightGray{轻轮询灰度<br/>lightReRouteGray?}
    LightGray -->|false| CreditJudge1{授信结果<br/>preLightCreditAuditResult?}
    LightGray -->|true| CreditJudge2{授信结果<br/>preLightCreditAuditResult?}
    CreditJudge1 -->|true| LimitCheck[额度获取校验]
    CreditJudge1 -->|false| End1[结束]
    CreditJudge2 -->|true| LimitCheck
    CreditJudge2 -->|false| PollingFlow[子流程: 轻资产轮询子流程]
    PollingFlow --> PollingDeal[授信结果处理]
    PollingDeal --> End1
    LimitCheck --> End1
```

#### 节点说明

| 序号 | nodeKey | nodeName | processName/类型 | 职责 |
|------|---------|----------|-----------------|------|
| 1 | `nodeKey45700308` | 授信提交 | lendApplyCreditAuditSubmit | 提交授信审核请求（场景: LOAN_LIGHT_PRELOAN） |
| 2 | `nodeKey55320647` | 授信结果获取 | lendApplyCreditAuditResult | 获取授信审核结果 |
| 3 | `node_1719488962961_290667` | 轻轮询灰度 | LOGIC_JUDGE: lightReRouteGray == true | 判断是否开启轻资产轮询灰度 |
| 4 | `nodeKey16396135` | 授信结果 | LOGIC_JUDGE: preLightCreditAuditResult == true | 授信结果判断（非轮询路径） |
| 5 | `node_1719489980895_29861` | 授信结果 | LOGIC_JUDGE: preLightCreditAuditResult == true | 授信结果判断（轮询路径） |
| 6 | `nodeKey79264623` | 额度获取校验 | lendApplyLimitDataAssembleAndCheck | 授信通过后的额度数据组装和校验 |
| 7 | `node_1719490079143_687056` | 轻资轮询子流程 | FLOW: PF-subflow-2024-06-271719489078679 | 轻资产轮询子流程 |
| 8 | `node_1719490112397_404131` | 授信结果处理 | lendApplyCreditAuditResultPollingDeal | 轮询后的授信结果处理 |

#### 上下文变量

| 变量名 | 类型 | 说明 |
|--------|------|------|
| lightReRouteGray | Boolean | 是否开启轻资产轮询灰度 |
| preLightCreditAuditResult | Boolean | 预借款授信结果 |

---

### 6.2 放款处理流程V2 (LendProcess)

> **BizFlow Key:** `PF-subflowLendEngine_LendApply_LightAsset_LendProcess_migrate`
> **Version:** 3
> **触发类型:** INPROCESS_TRIGGER
> **运行模式:** STATEFUL

#### 流程图

```mermaid
graph TD
    Start[开始] --> DecisionFlow[子流程: 决策-执行放款「轻资产」]
    DecisionFlow --> DecisionJudge{decisionDoLend?}
    DecisionJudge -->|true| DockingFlow[子流程: 资方执行放款流程]
    DecisionJudge -->|false| DecisionFail[决策放款失败处理]
    DecisionFail --> LightGray1{轻轮询灰度<br/>lightReRouteGray?}
    LightGray1 -->|true| ResourceCancel[借款资源cancel]
    LightGray1 -->|false| End1[结束]
    ResourceCancel --> PollingFlow[子流程: 轻资产轮询子流程]
    PollingFlow --> PollingJudge{轮询结果<br/>lightPollingResult?}
    PollingJudge -->|true| ResourceTry[借款资源try]
    PollingJudge -->|false| End1
    ResourceTry --> LockJudge{锁额结果<br/>lendResourceLockSuccess?}
    LockJudge -->|true| SwitchRecord[切换lendRecord]
    LockJudge -->|false| ResourceCancel
    SwitchRecord --> DockingFlow
    DockingFlow --> LightGray2{轻轮询灰度(放款后)<br/>lightReRouteGray?}
    LightGray2 -->|false| End1
    LightGray2 -->|true| DockingResult{资方放款结果<br/>dockingLendProcessSuccess?}
    DockingResult -->|true| End1
    DockingResult -->|false| ResourceCancel
```

#### 节点说明

| 序号 | nodeKey | nodeName | processName/类型 | 职责 |
|------|---------|----------|-----------------|------|
| 1 | `nodeKey98619981` | 决策流程-执行放款「轻资产」 | FLOW: Decision_DoLend | 决策是否执行放款 |
| 2 | `nodeKey12043756` | 决策判断 | LOGIC_JUDGE: decisionDoLend | 决策结果判断 |
| 3 | `nodeKey37185431` | 决策放款失败处理 | lendApplyDecisionDoLendFailed | 决策放款失败的处理 |
| 4 | `node_1719490762190_907115` | 轻轮询灰度 | LOGIC_JUDGE: lightReRouteGray | 判断是否走轮询 |
| 5 | `node_1719490833961_337229` | 借款资源cancel | lendApplyLendResourceCancel | 释放已锁定的额度资源 |
| 6 | `node_1719490902088_337088` | 轻资产轮询子流程 | FLOW: 轮询子流程 | 重新路由选银行 |
| 7 | `node_1719491027382_57729` | 轮询结果 | LOGIC_JUDGE: lightPollingResult | 轮询结果判断 |
| 8 | `node_1719491071766_195669` | 借款资源try | lendApplyLendResourceTry | 重新尝试锁定额度 |
| 9 | `node_1719491115632_654322` | 锁额结果 | LOGIC_JUDGE: lendResourceLockSuccess | 锁额结果判断 |
| 10 | `node_1719491162307_649719` | 切换lendRecord | lendApplySwitchLendRecord | 切换到新的借款记录 |
| 11 | `nodeKey472182` | 资方执行放款流程 | FLOW: dockingLendProcess | 执行资方放款 |
| 12 | `node_1719491253799_701730` | 轻轮询灰度(放款后) | LOGIC_JUDGE: lightReRouteGray | 放款后轮询灰度判断 |
| 13 | `node_1719491309899_967178` | 资方放款结果 | LOGIC_JUDGE: dockingLendProcessSuccess | 放款结果判断 |

#### 上下文变量

| 变量名 | 类型 | 说明 |
|--------|------|------|
| decisionDoLend | Boolean | 决策是否执行放款 |
| lightReRouteGray | Boolean | 轻资产轮询灰度开关 |
| lightPollingResult | Boolean | 轮询结果 |
| lendResourceLockSuccess | Boolean | 借款资源锁定是否成功 |
| dockingLendProcessSuccess | Boolean | 资方放款是否成功 |

---

### 6.3 决策-执行放款 (Decision_DoLend)

> **BizFlow Key:** `PF-subflowLendEngine_LendApply_LightAsset_Decision_DoLend_migrate`
> **Version:** 3
> **触发类型:** INPROCESS_TRIGGER

#### 流程图

```mermaid
graph LR
    Start[开始] --> Previous[决策-放款执行-准备「轻资产」]
    Previous --> Rules[决策-放款执行-决策<br/>券后利率校验流程]
    Rules --> Proceed[决策-放款执行-结果处理「轻资产」]
    Proceed --> End1[结束]
```

#### 节点说明

| 序号 | nodeKey | nodeName | processName/类型 | 职责 |
|------|---------|----------|-----------------|------|
| 1 | `nodeKey25763188` | 决策-放款执行-准备「轻资产」 | lendApplyDecisionDoLendPreviousLight | 准备决策所需的数据和条件 |
| 2 | `nodeKey38595829` | 决策-放款执行-决策「轻资产」 | NEWRULES: 券后利率校验流程 (PF-20210722154017329 v3.0) | 决策引擎进行券后利率校验 |
| 3 | `nodeKey76564390` | 决策-放款执行-结果处理「轻资产」 | lendApplyDecisionDoLendProceedLight | 处理决策结果 |

---

### 6.4 资方放款处理流程 (dockingLendProcess)

> **BizFlow Key:** `PF-subflowLendEngine_LendApply_LightAsset_dockingLendProcess_migrate`
> **Version:** 11
> **触发类型:** INPROCESS_TRIGGER
> **整体重试:** retryCount: 5, retryInterval: 60s, endStatus: ERROR

#### 流程图

```mermaid
graph TD
    Start[开始] --> IpRoute[放款前IP代理路由]
    IpRoute --> PushHold[放款前hold]
    PushHold --> HoldRelease[放款前hold释放]
    HoldRelease --> DoLendLimit[放款处理前限流]
    DoLendLimit --> HoldFailJudge{hold账是否置失败<br/>holdDoFailPolling?}
    HoldFailJudge -->|true| VarBuild[变量整理:<br/>holdDoFailPolling=false]
    HoldFailJudge -->|false| SubmitCredit[放款增信]
    VarBuild --> End3[结束]
    SubmitCredit --> DoLendSubmit[执行放款]
    DoLendSubmit --> DoLendResult[放款结果回调及查询]
    DoLendResult --> ResultJudge{dockingLendProcessSuccess?}
    ResultJudge -->|true| End1[结束]
    ResultJudge -->|false| FailBlock[放款失败异常拦截]
    FailBlock --> End2[结束]
```

#### 节点说明

| 序号 | nodeKey | nodeName | processName/类型 | 职责 |
|------|---------|----------|-----------------|------|
| 1 | `node_1711613312369_567540` | 放款前IP代理路由 | lendApplyDoLendPreviousIpProxyRoute | IP代理路由处理 |
| 2 | `ce4848fb-...` | 放款前hold | lendApplyPushHold | 放款前额度hold |
| 3 | `273e3b0c-...` | 放款前hold释放 | lendApplyPushHoldRelease | 放款前hold释放 |
| 4 | `nodeKey58152168` | 放款处理前限流 | lendApplyDoLendLimit | 放款处理前的限流控制 |
| 5 | `node_1725968776672_602763` | hold账是否置失败 | LOGIC_JUDGE: holdDoFailPolling == true | 判断hold账是否已置失败 |
| 6 | `c9449479-...` | hold账置失败后轮询结果置为false | VARIABLE_BUILD: holdDoFailPolling=false | 变量整理 |
| 7 | `3d8abed6-...` | 放款增信 | lendApplyDoLendSubmitCredit | 放款增信处理 |
| 8 | `nodeKey32864092` | 执行放款 | lendApplyDoLendSubmit | 调用资方放款接口 |
| 9 | `nodeKey63972713` | 放款结果回调及查询 | lendApplyDoLendResult | 获取放款结果 |
| 10 | `nodeKey4910095` | 节点3003930 | LOGIC_JUDGE: dockingLendProcessSuccess == true | 放款结果判断 |
| 11 | `nodeKey55415108` | 放款失败异常拦截 | lendApplyDoLendFailedExceptionBlock | 放款失败时的异常拦截处理 |

#### 上下文变量

| 变量名 | 类型 | 说明 |
|--------|------|------|
| uid | String | 用户ID |
| holdDoFailPolling | Boolean | hold账置失败后轮询结果 |
| dockingLendProcessSuccess | Boolean | 资方放款是否成功 |

---

### 6.5 轻资产轮询子流程

> **BizFlow Key:** `PF-subflow-2024-06-271719489078679`
> **Version:** 3
> **触发类型:** INPROCESS_TRIGGER
> **整体重试:** retryCount: 5, retryInterval: 60s, endStatus: ERROR

#### 流程图

```mermaid
graph TD
    Start[开始] --> SelectBank[轻资产交易路由策略-轮询]
    SelectBank --> RouteJudge{路由结果<br/>reselectLightBankSuccess?}
    RouteJudge -->|true| CreditSubmit[风控授信提交]
    RouteJudge -->|false| End1[结束]
    CreditSubmit --> CreditResult[风控授信结果获取]
    CreditResult --> CreditJudge{授信结果<br/>preLightCreditAuditResult?}
    CreditJudge -->|true| AmountCheck[额度校验]
    CreditJudge -->|false| SelectBank
    AmountCheck --> AmountJudge{额度校验结果<br/>heavyToLightCheckSuccess?}
    AmountJudge -->|true| RateCheck[利率校验]
    AmountJudge -->|false| SelectBank
    RateCheck --> RateJudge{利率校验结果<br/>heavyToLightRateCheckSuccess?}
    RateJudge -->|true| StageCheck[分期校验]
    RateJudge -->|false| SelectBank
    StageCheck --> StageJudge{分期校验结果<br/>heavyToLightStageCheckSuccess?}
    StageJudge -->|true| End1
    StageJudge -->|false| SelectBank
```

#### 节点说明

| 序号 | nodeKey | nodeName | processName/类型 | 职责 |
|------|---------|----------|-----------------|------|
| 1 | `node_...670531` | 轻资产交易路由策略-轮询 | lendApplySelectBankLightAsset | 重新选择银行路由 |
| 2 | `node_...210364` | 路由结果 | LOGIC_JUDGE: reselectLightBankSuccess | 路由���否成功 |
| 3 | `node_...230788` | 风控授信提交 | lendApplyCreditAuditCommonSubmit | 通用授信提交 |
| 4 | `node_...627549` | 风控授信结果获取 | lendApplyCreditAuditResult | 获取授信结果 |
| 5 | `node_...137708` | 授信结果 | LOGIC_JUDGE: preLightCreditAuditResult | 授信结果判断 |
| 6 | `node_...362767` | 额度校验 | lendApplyHeavyToLightAfterCheck | 额度校验 |
| 7 | `node_...8173` | 额度��验结果 | LOGIC_JUDGE: heavyToLightCheckSuccess | 额度校验结果 |
| 8 | `node_...743675` | 利率校验 | lendApplyHeavyToLightAfterRateCheck | 利率校验 |
| 9 | `node_...41094` | 利率校验结果 | LOGIC_JUDGE: heavyToLightRateCheckSuccess | 利率校验结果 |
| 10 | `node_...474049` | 分期校验 | lendApplyHeavyToLightAfterStageCheck | 分期校验 |
| 11 | `node_...86853` | 分期校验结果 | LOGIC_JUDGE: heavyToLightStageCheckSuccess | 分期校验结果 |

**关键机制:** 轮询流程中任何一步校验失败，都会重新回到"轻资产交易路由策略-轮询"节点，重新选择银行进行尝试，直到所有校验通过或路由失败。

#### 上下文变量

| 变量名 | 类型 | 说明 |
|--------|------|------|
| uid | String | 用户ID |
| reselectLightBankSuccess | Boolean | 重新选择银行是否成功 |
| preLightCreditAuditResult | Boolean | 授信结果 |
| heavyToLightCheckSuccess | Boolean | 额度校验结果 |
| heavyToLightRateCheckSuccess | Boolean | 利率校验结果 |
| heavyToLightStageCheckSuccess | Boolean | 分期校验结果 |

---

### 6.6 重建借款申请流程 (RebuildLendApply)

> **BizFlow Key:** `PF-subflowLendEngine_LendApply_LightAsset_RebuildLendApply_migrate`
> **Version:** 1
> **触发类型:** INPROCESS_TRIGGER

#### 流程图

```mermaid
graph LR
    Start[开始] --> Previous[重建借款申请前置-轻]
    Previous --> Process[重建借款申请执行]
    Process --> Judge{rebuildOrderPersistenceSuccess?}
    Judge -->|true| End1[结束]
    Judge -->|false| RecordFail[借款记录置失败]
    RecordFail --> End1
```

#### 节点说明

| 序号 | nodeKey | nodeName | processName | 职责 |
|------|---------|----------|-------------|------|
| 1 | `nodeKey41261123` | 重建借款申请前置(轻) | lendApplyRebuildApplyLightPrevious | 轻资产重建借款的前置处理 |
| 2 | `nodeKey85221576` | 重建借款申请执行 | lendApplyRebuildApplyV2Process | 执行重建借款申请 |
| 3 | `nodeKey633612` | 判断 | LOGIC_JUDGE: rebuildOrderPersistenceSuccess == true | 判断重建是否成功 |
| 4 | `nodeKey55125880` | 借款记录���失败 | lendApplyRecordMakeFailure | 重建失败时置失败 |

---

## 7. 风控审核说明

轻资产流程中的风控审核**直接在主流程中执行**，不通过独立子流程：

| 节点 | processName | 说明 |
|------|-------------|------|
| 风控审核提交 | lendApplyLendAuditSubmit | 提交风控审核请求 |
| 风控结果回调及查询 | lendApplyLendAuditResult | 获取风控审核结果 |

> **与重资产的区别:** 重资产通过独立的风控审核子流程（`PF-subflow-2024-01-161705371812981`）处理，支持断直连模式和超时重试。轻资产直接在主流程中串联两个风控节点。
>
> 重资产风控审核子流程详细说明参见: [04-1-风控审核子流程.md](./04-1-风控审核子流程.md)

---

## 8. LendApplyCommitContext 数据流转

### 8.1 核心数据结构

```java
LendApplyCommitContext
├── LendApplyCommitInput input          // 输入参数
├── LendApplyBo lendApplyBo            // 借款申请业务对象
├── BlockSceneOutput blockSceneOutput  // 阻断场景输出
└── Map<String, Object> facts          // BizFlow上下文数据（通过FlowTransfer传递）
```

### 8.2 Context 关键字段（BizFlow Facts）

| 变量名 | 类型 | 说明 | 来源/设置节点 |
|--------|------|------|--------------|
| rebuildOrder | Boolean | 是否重建订单 | 参数装配 |
| orderPersistenceSuccess | Boolean | 借款记录持久化是否成功 | 借款记录持久化 |
| preLightLoan | Boolean | 是否走预借款流程 | 创建订单后续处理 |
| amountLimitCheckSuccess | Boolean | 授信额度校验是否成功 | 授信流程 |
| lendResourceLockSuccess | Boolean | 借款资源锁定是否成功 | 借款资源Try |
| loanAuditSuccess | Boolean | 风控审核是否成功 | 风控结果回调 |
| dockingLendProcessSuccess | Boolean | 资方放款处理是否成功 | 放款处理流程 |
| dockingLendCallSuccess | Boolean | 资方放款调用是否成功 | 放款处理流程 |
| lendHoldEnabled | Boolean | 是否启用借款hold | 放款失败后处理 |
| lightReRouteGray | Boolean | 轻资产轮询灰度开关 | 配置中心 |
| lightPollingResult | Boolean | 轻资产轮询结果 | 轮询子流程 |
| holdDoFailPolling | Boolean | hold账置失败后轮询结果 | 资方放款处理 |

---

## 9. 与重资产流程的对比

| 特性 | 重资产 | 轻资产 |
|------|--------|--------|
| BizFlow Key | `..._HeavyAsset_Commit_migrate` (v14) | `..._LightAsset_Commit_migrate` (v7) |
| 产品代码 | CASH | TT_CASH (productCd 强制 null) |
| 优惠券 | 支持 | 不支持 (couponId 必须 null) |
| 参数装配 | lendApplyDataAssembleHeavyAsset | lendApplyDataAssemble |
| 参数校验 | lendApplyDataCheckHeavyAsset | lendApplyDataCheck |
| 协议创建 | 有协议创建子流程 | **无** |
| 断直连模式 | 有 (lendApplyCutLineMode) | **无** |
| 预借款决策 | **无** | 有 (preLightLoan) |
| 授信流程 | **无** | 有 (Credit_Audit 子流程) |
| 风控审核 | 独立子流程 (含超时重试) | 主流程直连 (无超时重试循环) |
| 轮询机制 | **无** | 有 (轻资产轮询子流程) |
| 重转轻 | 有 (heavyToLight) | **无** |
| 订单Try | lendApplyStageOrderTryHeavyAsset | lendApplyStageOrderTryPrevious + Proceed |
| 订单Confirm | lendApplyStageOrderConfirmDefault | **无** (通过 ResourceConfirm 完成) |
| 借款权益 | 有 (hold/assemble/create/cancel) | 有 (相同) |
| 资方放款处理 | HeavyAsset_LendProcess | LightAsset_LendProcess (含轮询重试) |

---

## 10. 异常场景和补偿机制

### 10.1 异常场景

1. **参数校验失败**: 抛出参数异常，中断流程（endStatus: IGNORE）
2. **借款记录持久化失败**: orderPersistenceSuccess=false → 借款记录置失败
3. **授信失败**: amountLimitCheckSuccess=false → 借款记录置失败
4. **借款资源锁定失败**: lendResourceLockSuccess=false → 借款资源Cancel
5. **风控审核失败**: loanAuditSuccess=false → 风控审核失败后置 → 借款资源Cancel
6. **资方放款失败**: dockingLendProcessSuccess=false → 放款失败后处理 → hold决策
7. **轮询路由失败**: reselectLightBankSuccess=false → 流程结束
8. **hold账置失败**: holdDoFailPolling=true → 变量重置后结束

### 10.2 TCC 补偿机制

| 阶段 | 操作 | processName |
|------|------|-------------|
| Try | 锁定额度资源 | lendApplyLendResourceTry |
| Confirm | 确认冻结资源 | lendApplyLendResourceConfirm |
| Cancel | 释放已锁定资源 | lendApplyLendResourceCancel |

### 10.3 重试策略

| 节点/流程 | 重试次数 | 重试间隔 | 失败状态 |
|----------|---------|---------|---------|
| 参数装配/校验 | 1 | 60s | IGNORE |
| 大部分 PROCESS 节点 | 1 | 60s | PAUSED |
| 整体主流程 | 1 | 60s | PAUSED |
| 资方放款处理子流程 | 5 | 60s | ERROR |
| 轻资产轮询子流程 | 5 | 60s | ERROR |

---

## 11. 外部依赖服务

| 服务 | 说明 | 调用方式 | 涉及节点 |
|------|------|----------|----------|
| loan | 订单创建、查询 | Feign | 创建订单前序/后续处理 |
| card | 银行卡管理 | Feign | 参数装配 |
| realrisk | 风险评估 | Feign | 风控审核提交/结果、授信提交/结果 |
| decisionflow | 决策引擎 | Feign | 决策-执行放款 |
| feecalculator | 费用计算 | Feign | 试算相关 |
| fundconfig | 资金配置 | Feign | 路由、银行选择 |
| paymentcore | 支付处理 | Feign | 资方放款 |
| user | 用户信息 | Feign | 参数装配 |

---

## 12. 数据库表操作

| 表名 | 操作 | 说明 |
|------|------|------|
| t_lend_apply | INSERT/UPDATE | 借款申请记录 |
| t_lend_record | INSERT/UPDATE | 借款记录 |
| t_lend_equity | INSERT/UPDATE | 借款权益记录 |
| t_lend_flow_log | INSERT | 流程日志 |
| t_lend_fail_log | INSERT | 失败日志 |
| t_event | INSERT | 事件追踪 |

---

## 13. 测试要点提示

### 13.1 单元测试重点

1. **参数装配和校验**: 轻资产特有的参数校验（couponId=null, lendCardId 必填）
2. **预借款决策分支**: preLightLoan=true/false 两条路径
3. **授信流程**: 授信成功/失败、轮询灰度开关
4. **风控审核**: 直连风控审核的成功/失败
5. **资方放款处理**: 决策放款、轮询重试机制
6. **轻资产轮询**: 路由选银行→授信→额度/利率/分期校验的完整链路
7. **TCC 补偿**: Try/Confirm/Cancel 的各种场景
8. **权益处理**: hold/assemble/create/cancel 的各种场景
9. **hold帐机制**: lendHoldEnabled 决策和等待
10. **重建借款**: rebuildOrder 流程

### 13.2 Mock 要点

1. 所有 Feign 客户端需要 Mock
2. Mapper 层使用 H2 数据库或 Mock
3. Redis 操作使用嵌入式 Redis 或 Mock
4. MQ 消息发送 Mock 验证
5. 灰度开关（lightReRouteGray 等）Mock 配置

### 13.3 运行命令

```bash
# 运行轻资产借款提交测试
mvn test -Dtest=LightAssetCommitBizFlowTest -P arch-v2,nexus,jdk17,sit,sit-sub

# 运行所有相关测试
mvn test -Dtest=LightAssetCommitBizFlowTest,LendApplyCommitServiceTest -P arch-v2,nexus,jdk17,sit,sit-sub
```

---

## 14. 子流程层级关系总览

```
主流程: 轻资产借款提交 (v7)
├── 子流程: 授信流程 (v2)
│   └── 嵌套子流程: 轻资产轮询子流程 (v3)
├── 子流程: 资方放款处理流程V2 (v3)
│   ├── 嵌套子流程: 决策-执行放款「轻资产」(v3)
│   │   └── NEWRULES: 券后利率校验流程
│   ├── 嵌套子流程: 资方放款处理流程 (v11)
│   │   └── VARIABLE_BUILD: hold账变量整理
│   └── 嵌套子流程: 轻资产轮���子流程 (v3) [复用]
└── 子流程: 重建借款申请流程 (v1)
```

**总计:** 主流程 1 个 + 子流程 3 个 + 嵌套子流程 3 个（轮询子流程被复用2次） = **6 个独立 BizFlow 定义**

---

## 15. processName → Java 实现类映射表

> **枚举定义文件**: `lendengine/src/main/java/cn/caijiajia/lendengine/lendapply/bizflow/constants/BizFlowDeclarationEnum.java`
> **基础路径**: `lendengine/src/main/java/cn/caijiajia/lendengine/lendapply/bizflow/process/`

### 15.1 主流程节点映射

| # | processName | Java 实现类 | 子包路径 | 轻资产特有 |
|---|---|---|---|---|
| 1 | `lendApplyDataAssemble` | `BfLendApplyDataAssembleDefaultModule` | `commit/dataassemble/` | 是（重资产用 `*HeavyAssetModule`） |
| 2 | `lendApplyDataCheck` | `BfLendApplyDataCheckDefaultModule` | `commit/datacheck/` | 是（重资产用 `*HeavyAssetModule`） |
| 3 | `lendApplyRebuildRecordPersistence` | `BfLendApplyRebuildRecordPersistenceModule` | `commit/` | 共用 |
| 4 | `lendApplyRecordPersistence` | `BfLendApplyRecordPersistenceModule` | `commit/` | 共用 |
| 5 | `lendApplyStageOrderTryPrevious` | `BfLendApplyStageOrderTryPreviousModule` | `commit/` | 共用 |
| 6 | `lendApplyStageOrderTryProceed` | `BfLendApplyStageOrderTryProceedModule` | `commit/` | 共用 |
| 7 | `lendApplyLendResourceTry` | `BfLendApplyLendResourceTryModule` | `commit/` | 共用 |
| 8 | `lendApplyLendEquityHold` | `BfLendApplyLendEquityHoldModule` | `commit/equity/` | 共用 |
| 9 | `lendApplyLendEquityAssemble` | `BfLendApplyLendEquityAssembleModule` | `commit/equity/` | 共用 |
| 10 | `lendApplyLendEquityCreate` | `BfLendApplyLendEquityCreateModule` | `commit/equity/` | 共用 |
| 11 | `lendApplyLendAuditSubmit` | `BfLendApplyLendAuditSubmitModule` | `commit/lendaudit/` | 共用 |
| 12 | `lendApplyLendAuditResult` | `BfLendApplyLendAuditResultModule` | `commit/lendaudit/` | 共用 |
| 13 | `lendApplyDockingLendProcessSuccessProceed` | `BfLendApplyDockingLendProcessSuccessProceedModule` | `resume/` | 共用（空实现） |
| 14 | `lendApplyLendResourceConfirm` | `BfLendApplyLendResourceConfirmModule` | `resume/` | 共用 |
| 15 | `lendApplySuccessComplete` | `BfLendApplySuccessCompleteModule` | `resume/` | 共用 |
| 16 | `lendApplyLendEquityCancel` | `BfLendApplyLendEquityCancelModule` | `commit/equity/` | 共用 |
| 17 | `lendApplyRecordMakeFailure` | `BfLendApplyRecordMakeFailureModule` | `terminate/` | 共用 |
| 18 | `lendApplyLendResourceCancel` | `BfLendApplyLendResourceCancelModule` | `terminate/` | 共用 |
| 19 | `lendApplyLendAuditFailedProceed` | `BfLendApplyLendAuditFailedProceedModule` | `terminate/` | 共用（空实现） |
| 20 | `lendApplyDockingLendProcessFailedProceed` | `BfLendApplyDockingLendProcessFailedProceedModule` | `terminate/` | 共用（空实现） |
| 21 | `lendApplyLendHoldDecision` | `BfLendApplyLendHoldDecisionModule` | `resume/lendhold/` | 共用 |
| 22 | `lendApplyLendHoldWaiting` | `BfLendApplyLendHoldWaitingModule` | `resume/lendhold/` | 共用 |

### 15.2 授信流程节点映射（轻资产特有）

| # | processName | Java 实现类 | 子包路径 |
|---|---|---|---|
| 1 | `lendApplyCreditAuditSubmit` | `BfLendApplyPreLightCreditAuditSubmitModule` | `commit/creditaudit/` |
| 2 | `lendApplyCreditAuditResult` | `BfLendApplyPreLightCreditAuditResultModule` | `commit/creditaudit/` |
| 3 | `lendApplyLimitDataAssembleAndCheck` | `BfLendApplyLimitDataAssembleAndCheckModule` | `commit/creditaudit/` |
| 4 | `lendApplyCreditAuditResultPollingDeal` | `LendApplyCreditAuditResultPollingDeal` | `commit/creditaudit/` |

### 15.3 决策-执行放款节点映射（轻资产特有）

| # | processName | Java 实现类 | 子包路径 |
|---|---|---|---|
| 1 | `lendApplyDecisionDoLendPreviousLight` | `BfLendApplyDecisionDoLendPreviousLightModule` | `resume/decision/dolendlight/` |
| 2 | `lendApplyDecisionDoLendProceedLight` | `BfLendApplyDecisionDoLendProceedLightModule` | `resume/decision/dolendlight/` |
| 3 | `lendApplyDecisionDoLendFailed` | `BfLendApplyDecisionDoLendFailedModule` | `resume/decision/dolend/` |

### 15.4 放款处理流程节点映射

| # | processName | Java 实现类 | 子包路径 |
|---|---|---|---|
| 1 | `lendApplyDoLendPreviousIpProxyRoute` | `BfLendApplyDoLendPreviousIpProxyRouteModule` | `resume/dolend/` |
| 2 | `lendApplyPushHold` | `BfLendApplyPushHoldModule` | `resume/dolend/` |
| 3 | `lendApplyPushHoldRelease` | `BfLendApplyPushHoldReleaseModule` | `resume/dolend/` |
| 4 | `lendApplyDoLendLimit` | `BfLendApplyDoLendLimitModule` | `resume/dolend/` |
| 5 | `lendApplyDoLendSubmitCredit` | `BfLendApplyDoLendSubmitCreditModule` | `resume/dolend/` |
| 6 | `lendApplyDoLendSubmit` | `BfLendApplyBaseDoLendSubmitModule` | `resume/dolend/base/` |
| 7 | `lendApplyDoLendResult` | `BfLendApplyBaseDoLendResultModule` | `resume/dolend/base/` |
| 8 | `lendApplyDoLendFailedExceptionBlock` | `BfLendApplyDoLendFailedExceptionBlockModule` | `resume/dolend/` |

### 15.5 轮询子流程节点映射

| # | processName | Java 实现类 | 子包路径 |
|---|---|---|---|
| 1 | `lendApplySelectBankLightAsset` | `BfLendApplySelectBankLightAssetProcess` | `resume/decision/dolendlight/` |
| 2 | `lendApplyCreditAuditCommonSubmit` | `BfLendApplyLightCreditAuditSubmitModule` | `commit/creditaudit/` |
| 3 | `lendApplyHeavyToLightAfterCheck` | `BfLendApplyHeavyToLightAfterCheckModule` | `resume/diversion/` |
| 4 | `lendApplyHeavyToLightAfterRateCheck` | `BfLendApplyHeavyToLightAfterRateCheckModule` | `resume/diversion/` |
| 5 | `lendApplyHeavyToLightAfterStageCheck` | `BfLendApplyHeavyToLightAfterStageCheckModule` | `resume/diversion/` |

### 15.6 重建借款申请节点映射

| # | processName | Java 实现类 | 子包路径 |
|---|---|---|---|
| 1 | `lendApplyRebuildApplyLightPrevious` | `BfLendApplyRebuildApplyPreviousLightModule` | `resume/lendhold/` |
| 2 | `lendApplyRebuildApplyV2Process` | `BfLendApplyRebuildApplyProcessV2Module` | `resume/lendhold/` |
| 3 | `lendApplySwitchLendRecord` | `BfLendApplySwitchLendRecordModule` | `commit/routebank/` |

### 15.7 轻资产与重资产的关键实现差异

| 环节 | 轻资产实现 | 重资产实现 | 主要差异 |
|------|-----------|-----------|---------|
| **参数装配** | `BfLendApplyDataAssembleDefaultModule` | `BfLendApplyDataAssembleHeavyAssetModule` | 轻资产预借款跳过额度装配；调用 `assembleAvailableLimitLightAsset()` |
| **参数校验** | `BfLendApplyDataCheckDefaultModule` | `BfLendApplyDataCheckHeavyAssetModule` | 轻资产无 `lendAmountByProductDefender`、无 `repayAnyDefender`；有 `processingStageOrderDefender` |
| **决策准备** | `BfLendApplyDecisionDoLendPreviousLightModule` | `BfLendApplyDecisionDoLendPreviousModule` | 轻资产多了 `ACTUAL_ANNUAL_FEE_RATE` 和 `ORDER_NO` 决策输入项 |
| **决策结果** | `BfLendApplyDecisionDoLendProceedLightModule` | `BfLendApplyDecisionDoLendProceedModule` | 轻资产仅处理 `DOCKING_DO_LEND` 输出；决策结果为 null 时默认返回 true |
| **重建前置** | `BfLendApplyRebuildApplyPreviousLightModule` | `BfLendApplyRebuildApplyPreviousModule` | 轻资产版本更简洁，不需要重新路由资方 |

---

## 16. 版本信息

| 项目 | 值 |
|------|-----|
| 主流程 BizFlow Key | PF-lendbizLendEngine_LendApply_LightAsset_Commit_migrate |
| 主流程 Version | 7 |
| 授信子流程 Version | 2 |
| 放款处理子流程 Version | 3 |
| 决策-执行放款子流程 Version | 3 |
| 资方放款处理子流程 Version | 11 |
| 轻资产轮询子流程 Version | 3 |
| 重建借款子流程 Version | 1 |
| 业务类型 | CASH（资产属性: LIGHT_ASSET） |
| 产品代码 | TT_CASH |
| 平台代码 | lendbiz |
| 业务场景 | BIZ_SCENE_TECH_JYQZ |

---

*文档生成时间: 2026-03-09*
*基于 MCP 获取的真实 BizFlow 节点信息生成*
