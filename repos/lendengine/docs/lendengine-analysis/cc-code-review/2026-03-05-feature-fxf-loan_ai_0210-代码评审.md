# feature/fxf/loan_ai_0210 分支代码评审报告

- **评审日期**：2026-03-05
- **评审人**：Claude Code
- **分支**：feature/fxf/loan_ai_0210
- **关联需求**：TRFR-3508（极速借款券后利率获取失败修复；白名单用户不HOLD单）、REQ-30652（重资产借款分析文档及单测）

---

## 一、变更概览

| 类别 | 数量 |
|------|------|
| 修改的源代码文件 | 8 个 |
| 新增的测试文件 | 8 个 |
| 新增的文档文件 | ~12 个 |
| 代码变更行数 | +9267 / -15 |

### 提交记录

| 提交 | 说明 |
|------|------|
| 384ccd7d2 | feat(TRFR-3508): 极速借款券后利率获取失败修复；白名单用户不hold单 |
| effb93fa9 | feat(REQ-30652): claude code分析重资产借款提交文档及单测 |
| a3d97dfcc | feat(REQ-30652): claude code分析重资产借款试算文档及单测 |
| d4656f61d | feat(REQ-30652): claude code分析重资产借款路由文档；对话日志 |
| 43fa82657 | feat(REQ-30652): claude code分析重资产借款撮合文档；对话日志 |

---

## 二、源代码变更评审

### [严重] 问题 1：`LendRouteV3Utils.java` 存在 NPE 风险

**文件**：`lendengine/src/main/java/cn/caijiajia/lendengine/service/lend/v3/bizflow/util/LendRouteV3Utils.java` 第 107 行

**变更代码**：
```java
// 上游传参券后利率
bo.setAnnualFeeRate(new BigDecimal(req.getActualAnnualFeeRate()));
```

**问题描述**：

`req.getActualAnnualFeeRate()` 返回类型是 `String`，且在 `LendRouteV3Req` 中没有 `@NotNull` 约束。当该字段为 `null` 时，`new BigDecimal(null)` 会抛出 `NumberFormatException`。

**影响范围**：
- `P6LendRouteProcess.buildLendV3Param()` — 预借款流程未设置该字段，调用 `transReqToBo()` 时会触发异常
- `LendMatchV2Builder.buildLendRouteV3Req()` — 异步路由流程未设置该字段，同样会触发异常

**建议修复**：
```java
if (StringUtils.isNotBlank(req.getActualAnnualFeeRate())) {
    bo.setAnnualFeeRate(new BigDecimal(req.getActualAnnualFeeRate()));
}
```

---

### [中等] 问题 2：`BizDecisionCommonLendRoutePerformer.java` 条件放宽需确认意图

**文件**：`lendengine/src/main/java/cn/caijiajia/lendengine/lendapply/service/route/decision/BizDecisionCommonLendRoutePerformer.java` 第 38 行

**修改前**：
```java
if (lendRouteV3Bo.getAnnualFeeRate() != null && lendRouteV3Bo.getLendRouteWay() == LendRouteWayEnum.POLL) {
```

**修改后**：
```java
if (lendRouteV3Bo.getAnnualFeeRate() != null) {
```

**问题描述**：

去掉了 `LendRouteWayEnum.POLL` 限制，意味着所有路由方式（OUT_AD、OUT_ST、OUT_PL、LIGHT_ASSET 等）都可以设置 `actualAnnualFeeRate`。

分析发现：
- `LendRouteV3Bo.annualFeeRate` 字段注释仍为 `"轮询-真实年化利率"`，与新行为语义不一致
- 下游 `BizDecisionBankRouteInputActualAnnualFeeRateResolver` 对 `OUT_AD` 方式做了特殊处理（直接返回 null），不会导致错误，但存在"设了又被忽略"的冗余

**建议**：
1. 确认非 POLL 路由方式传入利率是否为预期设计
2. 更新 `LendRouteV3Bo.annualFeeRate` 字段注释，反映新的用途

---

### [合格] 白名单 HOLD 逻辑（`LendHoldServiceImpl.java`）— 整体合理

**文件**：`lendengine/src/main/java/cn/caijiajia/lendengine/service/impl/lend/LendHoldServiceImpl.java` 第 493-498 行

**新增代码**：
```java
// 白名单用户不HOLD单
if (input != null && isWhiteListUser(input.getUid())) {
    LELog.info(log, () -> LogPayLoad.of("白名单用户不HOLD单", lendRecordDataBo.getAssetId(), "uid:" + input.getUid()));
    return Pair.of(LendHoldResult.continueLend, null);
}
```

**评审结果**：

| 检查项 | 结论 |
|--------|------|
| 检查位置是否合理 | 合理。先判断基础条件（allOrderHold/isDarkPeriod/assetBankHoldFlag），不需要HOLD时直接跳过，需要HOLD时才查白名单，避免不必要的远程调用 |
| 防御性编程 | `input != null` 兼容旧的单参数重载调用 |
| 异常兜底 | `isWhiteListUser` 内部有空值检查和 try-catch，异常时返回 false（保守策略，不会误放款） |
| 调用方同步 | `BfLendApplyPushHoldModule` 和 `BfLendApplyPushHoldReleaseModule` 均已修改为双参数调用 |

**小建议**：旧的 `pushHoldV2(LendApplyBo)` 单参数重载建议标注 `@Deprecated` 以引导调用方迁移。

---

### [中等] 问题 3：`HeavyTrialV2Resolver.java` 方法可见性变更不推荐

**文件**：`lendengine/src/main/java/cn/caijiajia/lendengine/service/impl/trial/resolver/HeavyTrialV2Resolver.java` 第 128、216 行

**变更内容**：
```java
- private LeLoanTrialResp twentyFourTrialHand(...)
+ public LeLoanTrialResp twentyFourTrialHand(...)

- private LeLoanTrialResp handleExtraFeeTrial(...)
+ public LeLoanTrialResp handleExtraFeeTrial(...)
```

**问题描述**：

- 这两个方法是内部实现细节，仅在 `HeavyTrialV2Resolver` 类内部调用
- 改为 `public` 纯粹是为了测试代码可以直接调用，而测试中已有 `ReflectionTestUtils.invokeMethod()` 反射方式
- **违反了项目规范：「当编写单元测试时不允许修改源代码」**

**建议**：恢复为 `private`，测试中继续使用反射调用

---

## 三、测试代码评审

新增 8 个测试文件，覆盖重资产借款的审核、对接、流程、路由、撮合、试算等核心场景，总计约 4,800 行测试代码。

| 测试文件 | 覆盖场景 |
|----------|----------|
| BfLendApplyHeavyAssetAuditTest | 重资产审核流程 |
| BfLendApplyHeavyAssetDockingLendTest | 重资产对接放款 |
| BfLendApplyHeavyAssetLendProcessTest | 重资产放款流程 |
| LendRouteV3ServiceTestV3 | V3路由服务 |
| FullProcessBizFlowNodesTest | BizFlow全流程节点 |
| FundInsAssemblyV3ServiceTest | 资方保险组装 |
| LendMatchV2ServiceTestV3 | V2撮合服务 |
| HeavyTrialV2ResolverTestV2 | 重资产试算V2 |

测试结构规范，使用 Builder 模式和 Mockito，命名符合 `test[MethodName]_[Scenario]_[ExpectedResult]` 规范。

---

## 四、文档变更

新增重资产借款分析文档（`docs/lendengine-analysis/`），包括撮合、路由、试算、提交的完整流程分析，属于知识沉淀，无代码风险。

---

## 五、评审结论

| 优先级 | 问题 | 文件 | 建议 |
|--------|------|------|------|
| **严重 - 必须修复** | `new BigDecimal(null)` NPE 风险 | `LendRouteV3Utils.java:107` | 添加 null 检查 |
| **中等 - 建议修复** | `private -> public` 违反"测试不改源码"原则 | `HeavyTrialV2Resolver.java` | 恢复 `private` |
| **中等 - 建议确认** | 去掉 POLL 条件限制的意图 | `BizDecisionCommonLendRoutePerformer.java` | 确认非 POLL 场景需求 |
| **低 - 建议优化** | 旧 `pushHoldV2` 单参数重载标注 `@Deprecated` | `ILendHoldService.java` | 引导迁移 |

**最关键的是 `LendRouteV3Utils.java` 的 NPE 问题，这是一个线上事故级别的缺陷，必须在合并前修复。**
