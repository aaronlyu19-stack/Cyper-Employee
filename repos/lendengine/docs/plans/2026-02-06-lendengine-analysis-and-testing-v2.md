# LendEngine 核心功能梳理与测试计划 (v2)

> **For Claude:** 本计划支持分批次执行。可以直接跳转到任意批次执行。每个批次独立,互不依赖。

**目标:** 系统化梳理 LendEngine 的四大核心功能(撮合、路由、试算、提交),输出流程文档并编写完整单测覆盖。

**架构方法:**
- 分两轮执行:第一轮重资产业务,第二轮轻资产业务
- 第一轮4个批次,第二轮3个批次(轻资产撮合和路由合并)
- 每个批次包含3个阶段(梳理→测试→迭代)
- 对于涉及 BizFlow 的功能,通过 MCP(sh_biz_plan) 获取真实节点信息
- 在单个测试类中串联测试所有核心节点
- **每个批次完成后,必须将测试类信息补充到对应的流程文档中**(包含测试场景覆盖表、Mock 要点、运行命令和测试结果)

**技术栈:**
- Spring Boot, MyBatis, BizFlow 流程引擎
- 测试: JUnit 5, Mockito, H2 Database
- 文档: Markdown, Mermaid 流程图

---

## 📋 进度跟踪

### 第一轮: 重资产业务

| 批次 | 功能 | 文档 | 测试 | 状态 | 完成日期 |
|------|------|------|------|------|---------|
| 1 | 借款撮合 | ✅ | ✅ | ✅ 已完成 | 2026-02-26 |
| 2 | 借款路由 | ✅ | ✅ | ✅ 已完成 | 2026-02-26 |
| 3 | 借款试算 | ✅ | ✅ | ✅ 已完成 | 2026-02-26 |
| 4 | 借款提交 | ✅ | ✅ | ✅ 已完成 | 2026-03-06 |

### 第二轮: 轻资产业务

| 批次 | 功能 | 文档 | 测试 | 状态 | 完成日期 |
|------|------|------|------|------|---------|
| 5 | 借款撮合和路由 | ✅ | ✅ | ✅ 已完成 | 2026-03-09 |
| 6 | 借款试算 | ✅ | ✅ | ✅ 已完成 | 2026-03-09 |
| 7 | 借款提交 | ⬜ | ⬜ | 未开始 | - |

**状态图例:** ⬜ 未开始 | 🟡 进行中 | ✅ 已完成 | ❌ 有问题

---

## 🎯 批次执行索引

**如何使用本计划:**
1. 选择要执行的批次(批次1-7任意选择)
2. 复制对应批次的"执行指令"给 Claude
3. Claude 会按照三个阶段依次执行
4. 完成后更新上方进度表

**快速跳转:**
- [批次1: 重资产-借款撮合](#批次1-重资���-借款撮合)
- [批次2: 重资产-借款路由](#批次2-重资产-借款路由)
- [批次3: 重资产-借款试算](#批次3-重资产-借款试算)
- [批次4: 重资产-借款提交](#批次4-重资产-借款提交)
- [批次5: 轻资产-借款撮合和路由](#批次5-轻资产-借款撮合和路由)
- [批次6: 轻资产-借款试算](#批次6-轻资产-借款试算)
- [批次7: 轻资产-借款提交](#批次7-轻资产-借款提交)

---

# 第一轮: 重资产业务

---

## 批次1: 重资产-借款���合

**核心范围:**
- Controller: `LendV3Controller.lendMatchV2()`
- Service: `LendMatchV2Service`
- 业务类型: CASH
- 产品代码: CASH（重资产标识）

### 执行指令

```
执行批次1: 重资产-借款撮合

请按照以下三个阶段执行:

【阶段1: 梳理流程文档】

生成文档: docs/lendengine-analysis/01-重资产-借款撮合.md

文档必须包含:
1. 功能概述 (100字以内)
2. 接口定义
   - 请求路径和方法
   - 请求参数 (DTO类名和关键字段)
   - 响应参数 (DTO类名和关键字段)
3. 核心流程图 (使用mermaid的graph TD语法)
4. 代码调用链路
   - Controller → Service → Repository 完整路径
   - 关键方法调用顺序
5. 关键业务逻辑说明
   - 额度匹配逻辑
   - 分期方案筛选逻辑
   - 业务规则判断
6. 外部依赖服务 (通过Feign调用的服务)
7. 数据库表操作 (表名、操作类型)
8. 异常场景处理
9. 配置开关影响 (如funGraySwitchNew中的相关开关)
10. 测试要点提示

要求:
- 遵循CLAUDE.md中的注释规范
- 流程图使用mermaid语法,标注关键判断节点
- 代码路径使用绝对路径
- 标注业务类型的差异点

完成后告诉我文档路径,然后等待我确认后进入阶段2。

---

【阶段2: 编写单元测试】

(在阶段1完成并确认后执行)

创建测试类:
- 类名: LendMatchV2ServiceTest（如果该测试类已存在，则命名为 LendMatchV2ServiceTestV2）
- 路径: lendengine/src/test/java/cn/caijiajia/lendengine/service/lend/v4/service/LendMatchV2ServiceTest.java

测试覆盖场景:
1. testLendMatchV2_NormalScenario_Success
   - 用户有额度且匹配成功
   - 验证返回的额度和分期方案正确

2. testLendMatchV2_InsufficientQuota_ReturnEmpty
   - 用户额度不足
   - 验证返回空方案列表

3. testLendMatchV2_NoAvailableStages_ReturnEmpty
   - 无可用分期方案
   - 验证返回空方案列表

4. testLendMatchV2_ExternalServiceFailure_ThrowException
   - 外部服务调用失败
   - 验证异常处理和降级逻辑

测试规范:
- 使用 TestDataBuilder 模式构建测试数据
- 使用 Mockito 模拟外部依赖 (Feign客户端、Mapper等)
- 测试方法命名: test[MethodName]_[Scenario]_[ExpectedResult]
- 添加清晰注释说明测试意图
- 断言覆盖关键业务数据
- 禁止修改源代码 (LendMatchV2Service)

完成后告���我测试类路径,然后等待我确认后进入阶段3。

---

【阶段3: 执行测试并迭代优化】

(在阶段2完成并确认后执行)

步骤:
1. 运行测试
   命令: mvn test -Dtest=LendMatchV2ServiceTest -P arch-v2,nexus,jdk17,sit,sit-sub

2. 分析测试结果
   - 如果全部通过: 总结测试覆盖情况,标记批次1完成
   - 如果有失败: 分析失败原因

3. 修复问题
   - 测试代码问题: 直接修复测试代码
   - 理解偏差问题: 更新阶段1的文档,然后修复测试

4. 重复执行直到所有测试通过

5. 提交代码
   git add docs/lendengine-analysis/01-重资产-借款撮合.md
   git add lendengine/src/test/java/.../LendMatchV2ServiceTest.java
   git commit -m "docs(lendengine): 完成批次1-重资产借款撮合梳理和测试"

完成后输出:
- 测试执行结果摘要
- 文档是否有更新
- 下一步建议 (继续批次2 或 解决遗留问题)
```

---

## 批次2: 重资产-借款路由

**核心范围:**
- Controller: `LendV3Controller.lendRoute()`
- Service: `LendRouteV3Service`
- BizFlow Key: `PF-lendbiz20201104101455_migrate`
- 业务类型: CASH
- 产品代码: CASH（重资产标识）

### 执行指令

```
执行批次2: 重资产-借款路由

请按照以下三个阶段执行:

【阶段1: 梳理流程文档】

生成文档: docs/lendengine-analysis/02-重资产-借款路由.md

**第一步: 通过 MCP 获取 BizFlow 节点信息**

使用以下 MCP 工具获取 BizFlow 流程的真实节点信息:
1. 调用 mcp__sh_biz_plan__plan_detail_query_by_bizkey
   - bizKey: PF-lendbiz20201104101455_migrate
   - version: 2 (最新版本)
2. 从返回的 flowVersionContext.nodes 中提取所有节点信息
3. 记录节点的执行顺序(通过 edgeLinks 确定)

**第二步: 编写文档**

文档必须包含:
1. 功能概述
2. 接口定义
3. 核心流程图 (基于真实 BizFlow 节点)
4. 代码调用链路
5. BizFlow流程节点详细说明:

   根据MCP返回的节点信息,按执行顺序梳理:
   - 每个节点的 nodeName、nodeKey、nodeBizKey
   - 节点类型 (PROCESS、FLOW、LOGIC_JUDGE等)
   - 节点职责说明
   - 输入输出 (从Context读写的数据)
   - 关键业务逻辑
   - 外部服务调用
   - 异常处理

6. 路由决策的关键逻辑
7. 关键配置项 (资方配置、路由策略)
8. 外部依赖服务
9. 数据库表操作
10. 异常场景处理
11. 测试要点提示

要求:
- BizFlow流程图必须基于MCP返回的真实节点
- 标注节点间的数据传递
- 说明路由决策的关键因素

完成后等待确认进入阶段2。

---

【阶段2: 编写单元测试】

创建两个测试类:

**测试类1: LendRouteV3ServiceTest**（如果该测试类已存在，则命名为 LendRouteV3ServiceTestV2）
- 路径: lendengine/src/test/java/cn/caijiajia/lendengine/service/lend/v3/LendRouteV3ServiceTest.java

测试场景:
1. testLendRoute_NormalScenario_Success
   - 成功路由到资方
   - 验证返回的资方信息正确

2. testLendRoute_MultipleCapitals_PriorityCorrect
   - 多个可用资方时的优先级验证
   - 验证路由策略正确应用

3. testLendRoute_StrategySwitch_DifferentResult
   - 不同策略配置的路由结果差异
   - 验证策略开关生效

4. testLendRoute_NoAvailableCapital_ReturnEmpty
   - 无可用资方
   - 验证降级处理

**测试类2: LendRouteV3BizFlowTest** (核心)（如果该测试类已存在，则命名为 LendRouteV3BizFlowTestV2）
- 路径: lendengine/src/test/java/cn/caijiajia/lendengine/service/lend/v3/LendRouteV3BizFlowTest.java

测试场景:
1. testBizFlow_CompleteFlow_Success
   **在一个测试方法中串联测试BizFlow的所有节点**

   根据MCP返回的节点信息,按顺序调用并验证:
   - 每个PROCESS节点执行
   - 每个LOGIC_JUDGE节点的条件判断
   - 每个FLOW子流程调用
   - Context在各节点间的数据传递

2. testBizFlow_NodeFailure_Stopped
   - 模拟某个节点失败
   - 验证后续节点不执行
   - 验证异常传播和Context状态

3. testBizFlow_ContextDataFlow_Correct
   - 验证Context在各节点间的数据传递
   - 验证关键业务数据的完整性

测试规范:
- 模拟BizFlow引擎,手动串联调用各节点
- 使用真实的Context对象
- Mock所有外部依赖
- 每个节点后验证Context状态
- 禁止修改源代码

完成后等��确认进入阶段3。

---

【阶段3: 执行测试并迭代优化】

步骤:
1. 运行测试
   mvn test -Dtest=LendRouteV3ServiceTest,LendRouteV3BizFlowTest -P arch-v2,nexus,jdk17,sit,sit-sub

2. 分析结果并修复问题
3. 更新文档(如需要)
4. 重复直到所有测试通过

5. 提交代码
   git add docs/lendengine-analysis/02-重资产-借款路由.md
   git add lendengine/src/test/java/.../LendRouteV3*.java
   git commit -m "docs(lendengine): 完成批次2-重资产借款路由梳理和测试"

完成后输出结果摘要。
```

---

## 批次3: 重资产-借款试算

**核心范围:**
- Controller: `LendController.trailLendScheme()`
- Service: `LoanCoreTrialService`, `ITrialService`
- 业务类型: CASH
- 产品代码: CASH（重资产标识）

### 执行指令

```
执行批次3: 重资产-借款试算

请按照以下三个阶段执行:

【阶段1: 梳理流程文档】

生成文档: docs/lendengine-analysis/03-重资产-借款试算.md

文档必须包含:
1. 功能概述
2. 接口定义
3. 核心流程图
4. 代码调用链路
5. 试算逻辑说明
   - 利率计算方法
   - 分期金额计算公式
   - 费用计算规则 (本金、利息、服务费等)
   - 还款计划生成逻辑
6. 费率配置来源 (配置中心、数据库等)
7. 不同产品类型的试算差异
8. 外部依赖服务 (如 feecalculator)
9. 优惠券影响 (如有)
10. 数据库表操作
11. 异常场景处理
12. 测试要点提示

重点关注:
- 试算公式的准确性
- 不同产品的费率差异
- 边界条件处理

完成后等待确认进入阶段2。

---

【阶段2: 编写单元测试】

创建测试类: LoanCoreTrialServiceTest（如果该测试类已存在，则命名为 LoanCoreTrialServiceTestV2）
- 路径: lendengine/src/test/java/cn/caijiajia/lendengine/service/trial/LoanCoreTrialServiceTest.java

测试场景:
1. testTrial_StandardScenario_Success
   - 标准借款金额和分期数
   - 验证各期还款金额、总利息计算正确
   - 验证还款计划完整性

2. testTrial_MinMaxAmount_CorrectCalculation
   - 最小金额 + 最短分期
   - 最大金额 + 最长分期
   - 验证边界值计算正确

3. testTrial_DifferentProducts_DifferentRates
   - CASH 产品费率验证
   - 验证不同配置下的费率差异

4. testTrial_WithCoupon_DiscountApplied
   - 使用优惠券
   - 验证优惠金额正确扣减
   - 验证费用明细包含优惠信息

5. testTrial_InvalidParams_ThrowException
   - 金额超限
   - 分期数无效
   - 验证参数校验和异常处理

6. testTrial_ExternalServiceFailure_Fallback
   - feecalculator 服务失败
   - 验证降级或重试逻辑

验证要点:
- 各期还款金额计算精度 (保留2位小数)
- 总利息 = 各期利息之和
- 还款计划日期正确 (按月递增)
- 费用明细完整 (本金、利息、服务费等)

测试规范:
- 使用 TestDataBuilder 构建测试数据
- 使用自定义断言 (参考 TrialRespAssert)
- Mock 费用计算服务
- 禁止修改源代码

完成后等待确认进入阶段3。

---

【阶段3: 执行测试并迭代优化】

步骤:
1. 运行测试
   mvn test -Dtest=LoanCoreTrialServiceTest -P arch-v2,nexus,jdk17,sit,sit-sub

2. 特别关注:
   - 金额计算精度问题
   - 费率配置是否正确加载
   - 边界值测试是否通过

3. 分析结果并修复问题
4. 更新文档(如需要)
5. 重复直到所有测试通过

6. 提交代码
   git add docs/lendengine-analysis/03-重资产-借款试算.md
   git add lendengine/src/test/java/.../LoanCoreTrialServiceTest.java
   git commit -m "docs(lendengine): 完成批次3-重资产借款试算梳理和测试"

完成后输出结果摘要。
```

---

## 批次4: 重资产-借款提交

**核心范围:**
- Controller: `LendController.confirmLend()` (submit接口仅校验,不落库,可忽略)
- Service: `LendApplyProxyCommitService`, `LendApplyCommitServiceImpl`
- BizFlow Key: `PF-lendbizLendEngine_LendApply_HeavyAsset_Commit_migrate`
- 业务类型: CASH
- 产品代码: CASH（重资产标识）

### 执行指令

```
执行批次4: 重资产-借款提交 (含BizFlow完整流程)

这是第一轮最复杂的批次,请仔细执行。

【阶段1: 梳理流程文档】

生成文档: docs/lendengine-analysis/04-重资产-借款提交-BizFlow完整流程.md

**第一步: 通过 MCP 获取 BizFlow 节点信息**

使用以下 MCP 工具:
1. 调用 mcp__sh_biz_plan__plan_detail_query_by_bizkey
   - bizKey: PF-lendbizLendEngine_LendApply_HeavyAsset_Commit_migrate
   - version: 14 (最新版本)
2. 从返回的 flowVersionContext.nodes 中提取所有节点
3. 从 flowVersionContext.edgeLinks 中提取节点执行顺序

**第二步: 编写文档**

文档必须包含:
1. 功能概述
2. 接口定义 (只关注 confirmLend,submit 接口仅做前置校验)
3. 完整流程图 (从Controller到BizFlow所有节点)
4. BizFlow流程详细说明:

   **基于MCP返回的真实节点,按执行顺序梳理每个节点:**

   对于每个节点,必须说明:
   - 节点名称 (nodeName)
   - 节点类型 (nodeType: PROCESS/FLOW/LOGIC_JUDGE/END等)
   - 节点KEY (nodeKey)
   - 业务KEY (nodeBizKey)
   - processName (如果是PROCESS类型)
   - 职责和作用
   - 输入参数 (从Context读取的数据)
   - 输出结果 (写入Context的数据)
   - 关键业务逻辑
   - 外部服务调用
   - 异常处理
   - 与下游节点的数据传递

5. LendApplyCommitContext 数据流转图
6. LendApply 状态机流转
7. 关键外部服务说明 (loan、paymentcore、realrisk等)
8. 数据库事务边界
9. 异步消息发送 (MQ/Kafka)
10. 异常场景和补偿机制
11. 测试要点提示

重点关注:
- BizFlow节点的完整执行顺序
- 节点失败后的回滚和补偿
- Context在各节点间的完整数据传递链路
- 关键状态的流转时机

完成后等待确认进入阶段2。

---

【阶段2: 编写单元测试】

创建两个测试类:

**测试类1: LendApplyCommitServiceTest**（如果该测试类已存在，则命名为 LendApplyCommitServiceTestV2）
- 路径: lendengine/src/test/java/cn/caijiajia/lendengine/lendapply/service/LendApplyCommitServiceTest.java

测试场景:
1. testCommit_ValidInput_EnterBizFlow
   - 正常提交进入BizFlow
   - 验证LendApply记录创建

2. testCommit_InvalidParams_ThrowException
   - 参数校验失败
   - 验证异常信息

3. testCommit_UserStatusInvalid_Rejected
   - 用户状态异常
   - 验证拒绝逻辑

**测试类2: HeavyAssetCommitBizFlowIntegrationTest** (核心重点)（如果该测试类已存在，则命名为 HeavyAssetCommitBizFlowIntegrationTestV2）
- 路径: lendengine/src/test/java/cn/caijiajia/lendengine/lendapply/bizflow/HeavyAssetCommitBizFlowIntegrationTest.java

**这是最重要的测试类,必须基于MCP返回的真实节点,在一个测试方法中串联测试所有关键节点**

测试场景:

1. **testHeavyAssetCommit_CompleteFlow_Success** (最重要)

   完整的节点串联测试:

   ```java
   @Test
   public void testHeavyAssetCommit_CompleteFlow_Success() {
       // === 准备测试数据 ===
       LendApplyCommitInput input = TestDataBuilder.buildHeavyAssetInput();
       LendApplyCommitContext context = new LendApplyCommitContext();

       // === 基于MCP返回的节点顺序,依次执行并验证 ===

       // 根据阶段1梳理的节点列表,按顺序调用每个节点
       // 每个节点后验证Context状态变化
       // 验证关键业务数据的正确性

       // === 最终验证 ===
       LendApplyCommitOutput output = context.getOutput();
       assertThat(output)
           .isNotNull()
           .hasLendApplyId()
           .hasOrderId()
           .hasStatus(LendApplyStatusEnum.SUCCESS);
   }
   ```

2. **testHeavyAssetCommit_AuditFailed_Stopped**
   - 审核失败场景
   - 验证后续节点不执行
   - 验证状态回滚

3. **testHeavyAssetCommit_LendFailed_Compensation**
   - 放款失败场景
   - 验证补偿逻辑

4. **testHeavyAssetCommit_ContextDataFlow_Integrity**
   - Context数据完整性验证

5. **testHeavyAssetCommit_ExternalServiceFailure_Handling**
   - 外部服务异常处理

Mock策略:
- 所有外部Feign客户端: 完全Mock
- 所有Mapper: 使用H2或Mock
- MQ消息发送: Mock验证
- Redis操作: Mock或嵌入式Redis

测试规范:
- 使用真实的Context对象
- 使用真实的BizFlow模块实例
- 按照MCP返回的顺序调用节点
- 每个节点后验证Context状态
- 禁止修改源代码

完成后等待确认进入阶段3。

---

【阶段3: 执行测试并迭代优化】

步骤:
1. 运行测试
   mvn test -Dtest=LendApplyCommitServiceTest,HeavyAssetCommitBizFlowIntegrationTest -P arch-v2,nexus,jdk17,sit,sit-sub

2. 特别关注:
   - BizFlow节点调用顺序
   - Context数据传递完整性
   - Mock配置合理性

3. 分析失败原因并修复
4. 更新文档(如需要)
5. 重复直到所有测试通过

6. 提交代码
   git add docs/lendengine-analysis/04-重资产-借款提交-BizFlow完整流程.md
   git add lendengine/src/test/java/.../LendApplyCommitServiceTest.java
   git add lendengine/src/test/java/.../HeavyAssetCommitBizFlowIntegrationTest.java
   git commit -m "docs(lendengine): 完成批次4-重资产借款提交梳理和测试

- 梳理完整BizFlow流程(基于MCP真实节点)
- 实现BizFlow串联集成测试
- 覆盖正常流程、审核失败、放款���败等场景"

完成后输出:
- 测试执行结果摘要
- BizFlow节点覆盖情况
- 第一轮(重资产)完成总结
```

---

# 第二轮: 轻资产业务

---

## 批次5: 轻资产-借款撮合和路由

**核心范围:**
- 说明: 轻资产的撮合和路由共用同一个接口,合并为一个批次
- Controller: `LendV3Controller.lendMatchV2()` (业务类型为 API_LIGHT)
- Service: `LendMatchV2Service`
- BizFlow Key: `PF-lendbiz20220927110454_migrate`
- 业务类型: API_LIGHT
- 产品代码: TT_CASH（轻资产标识）

**注意:** `LendV3Controller.lightLendRoute()` 已废弃,不再使用

### 执行指令

```
执行批次5: 轻资产-借款撮合和路由

轻资产的撮合和路由使用同一个接口,本批次同时梳理两个功能。

请按照以下三个阶段执行:

【阶段1: 梳理流程文档】

生成文档: docs/lendengine-analysis/05-轻资产-借款撮合和路由.md

**第一步: 通过 MCP 获取 BizFlow 节点信息**

使用 MCP 工具获取轻资产路由的 BizFlow 流程:
1. 调用 mcp__sh_biz_plan__plan_detail_query_by_bizkey
   - bizKey: PF-lendbiz20220927110454_migrate
   - version: 11 (最新版本)
2. 提取所有节点信息和执行顺序

**第二步: 编写文档**

文档必须包含:
1. 功能概述 (说明撮合和路由合并在一个接口)
2. 接口定义
   - 请求路径: `/lendV3/lendMatchV2` (POST)
   - 业务类型参数: API_LIGHT
3. 撮合功能流程
   - 额度匹配逻辑
   - 资方筛选
4. 路由功能流程 (基于MCP返回的BizFlow节点)
   - 按执行顺序梳理所有节点
   - 每个节点的职责、输入输出
5. 与重资产的差异对比
6. 核心流程图 (包含BizFlow节点)
7. 代码调用链路
8. 外部依赖服务
9. 数据库表操作
10. 异常场景处理
11. 配置开关影响
12. 测试要点提示

重点关注:
- 撮合和路由功能如何在一个接口中协同
- 轻资产与重资产的核心差异
- BizFlow流程的特殊节点

完成后等待确认进入阶段2。

---

【阶段2: 编写单元测试】

创建两个测试类:

**测试类1: LendMatchV2ServiceLightAssetTest**（如果该测试类已存在，则命名为 LendMatchV2ServiceLightAssetTestV2）
- 路径: lendengine/src/test/java/cn/caijiajia/lendengine/service/lend/v4/service/LendMatchV2ServiceLightAssetTest.java

测试场景:
1. testLightAsset_MatchAndRoute_Success
   - 轻资产撮合和路由成功
   - 验证返回的额度和资方信息

2. testLightAsset_NoAvailableFund_ReturnEmpty
   - 无可用资方
   - 验证返回空结果

3. testLightAsset_CompareWithHeavyAsset_DifferentResult
   - 对比重资产和轻资产的差异
   - 验证轻资产特有逻辑

**测试类2: LightAssetRouteBizFlowTest** (核心)（如果该测试类已存在，则命名为 LightAssetRouteBizFlowTestV2）
- 路径: lendengine/src/test/java/cn/caijiajia/lendengine/service/lend/light/LightAssetRouteBizFlowTest.java

测试场景:
1. testBizFlow_CompleteFlow_Success
   **基于MCP返回的节点,串联测试所有节点**
   - 按顺序执行每个节点
   - 验证Context数据传递
   - 验证路由结果正确

2. testBizFlow_NodeFailure_Stopped
   - 节点失败处理

3. testBizFlow_ContextDataFlow_Correct
   - Context数据完整性

测试规范:
- 基于MCP返回的真实节点编写测试
- 使用真实Context对象
- Mock外部依赖
- 每个节点后验证状态
- 禁止修改源代码

完成后等待确认进入阶段3。

---

【阶段3: 执行测试并迭代优化】

步骤:
1. 运行测试
   mvn test -Dtest=LendMatchV2ServiceLightAssetTest,LightAssetRouteBizFlowTest -P arch-v2,nexus,jdk17,sit,sit-sub

2. 分析结果并修复问题
3. 更新文档(如需要)
4. 重复直到所有测试通过

5. 提交代码
   git add docs/lendengine-analysis/05-轻资产-借款撮合和路由.md
   git add lendengine/src/test/java/.../LendMatchV2ServiceLightAssetTest.java
   git add lendengine/src/test/java/.../LightAssetRouteBizFlowTest.java
   git commit -m "docs(lendengine): 完成批次5-轻资产借款撮合和路由梳理和测试"

完成后输出结果摘要。
```

---

## 批次6: 轻资产-借款试算

**核心范围:**
- Controller: `LendController.trailLendScheme()` (业务类型为 API_LIGHT)
- Service: `LoanCoreTrialService`, `ITrialService`
- 业务类型: API_LIGHT
- 产品代码: TT_CASH（轻资产标识）

### 执行指令

```
执行批次6: 轻资产-借款试算

请按照批次3的执行模式,但针对轻资产业务。

【关键差异点】
- API_LIGHT 的费率可能��同
- 试算逻辑的轻资产特殊处理
- 对比重资产的费率和计算差异

【阶段1: 梳理流程文档】
生成文档: docs/lendengine-analysis/06-轻资产-借款试算.md

重点说明:
- 轻资产费率配置
- 与重资产试算的差异
- 轻资产特有的费用项(如有)

【阶段2: 编写单元测试】
创建测试类: LoanCoreTrialServiceLightAssetTest（如果该测试类已存在，则命名为 LoanCoreTrialServiceLightAssetTestV2）

测试场景包含:
- 轻资产费率验证
- 与重资产对比测试(可选)

【阶段3: 执行测试并迭代优化】
运行测试: mvn test -Dtest=LoanCoreTrialServiceLightAssetTest -P arch-v2,nexus,jdk17,sit,sit-sub

提交: git commit -m "docs(lendengine): 完成批次6-轻资产借款试算梳理和测试"
```

---

## 批次7: 轻资产-借款提交

**核心范围:**
- Controller: `LendController.confirmLend()` (业务类型为 API_LIGHT)
- Service: `LendApplyProxyCommitService`, `LendApplyCommitServiceImpl`
- BizFlow Key: `PF-lendbizLendEngine_LendApply_LightAsset_Commit_migrate`
- 业务类型: API_LIGHT
- 产品代码: TT_CASH（轻资产标识）

### 执行指令

```
执行批次7: 轻资产-借款提交 (含BizFlow完整流程)

这是第二轮最复杂的批次,也是整个计划的最后一个批次。

请按照批次4的执行模式,但针对轻资产业务。

【关键差异点】
- BizFlow流程: LEND_APPLY_LIGHT_ASSET_COMMIT
- 轻资产特有的BizFlow节点
- 可能简化或跳过某些重资产节点

【阶段1: 梳理流程文档】
生成文档: docs/lendengine-analysis/07-轻资产-借款提交-BizFlow完整流程.md

**第一步: 通过 MCP 获取 BizFlow 节点**
1. 调用 mcp__sh_biz_plan__plan_detail_query_by_bizkey
   - bizKey: PF-lendbizLendEngine_LendApply_LightAsset_Commit_migrate
   - version: 7 (最新版本)
2. 提取所有节点信息

**第二步: 编写文档**
必须包含:
- 基于MCP返回的所有节点信息
- 与 HEAVY_ASSET 流程的差异对比
- 轻资产特有节点的详细说明
- 简化或跳过的重资产节点说明

【阶段2: 编写单元测试】
创建测试类:
- LendApplyCommitServiceLightAssetTest（如果该测试类已存在，则命名为 LendApplyCommitServiceLightAssetTestV2）
- LightAssetCommitBizFlowIntegrationTest (核心串联测试)（如果该测试类已存在，则命名为 LightAssetCommitBizFlowIntegrationTestV2）

必须:
- 基于MCP返回的节点编写测试
- 在一个测试方法中串联所有节点
- 验证轻资产特有节点逻辑
- 对比重资产流程差异

【阶段3: 执行测试并迭代优化】
运行测试: mvn test -Dtest=LendApplyCommitServiceLightAssetTest,LightAssetCommitBizFlowIntegrationTest -P arch-v2,nexus,jdk17,sit,sit-sub

提交: git commit -m "docs(lendengine): 完成批次7-轻资产借款提交梳理和测试

- 梳理完整轻资产BizFlow流程(基于MCP)
- 实现轻资产BizFlow串联集成测试
- 完成整个LendEngine核心功能梳理计划"

完成后输出:
- 测试执行结果摘要
- 轻资产BizFlow节点覆盖情况
- 轻重资产差异总结
- **整个计划完成总结** (7个批次完成情况)
```

---

## 📊 问题记录表

在执行过程中遇到的问题记录在此:

| 批次 | 问题类型 | 问题描述 | 解决方案 | 状态 | 记录时间 |
|------|---------|---------|---------|------|---------|
| - | - | - | - | - | - |

**问题类型:** 流程理解、测试编写、Mock配置、编译错误、测试失败、其他

---

## 🎓 经验总结

### BizFlow测试最佳实践

(在执行过程中总结)

1. MCP获取节点信息的技巧
2. Mock策略
3. Context数据验证
4. 节点依赖处理
5. 异常场景覆盖

### 测试数据构建模式

(在执行过程中总结)

### 常见问题及解决方案

(在执行过程中总结)

---

## 📝 使用说明

### 如何开始执行

1. 选择要执行的批次 (批次1-7)
2. 复制该批次的"执行指令"部分
3. 粘贴给Claude并说:"请开始执行"
4. Claude会按三个阶段依次执行
5. 每个阶段完成后,Claude会等待你的确认才进入下一阶段
6. 完成后更新上方的进度跟踪表

### 如何中断和恢复

- **中断**: 在任何阶段结束后都可以中断,记录当前进度
- **恢复**: 告诉Claude:"继续执行批次X的阶段Y",Claude会从该阶段开始

### 如何优化计划

- 如果发现执行指令有问题,直接修改本文档
- 如果需要调整测试覆盖范围,修改对应批次的"测试场景"部分
- 如果需要调整文档要求,修改"文档必须包含"部分

### 批次依赖关系

- 批次1-4之间: 无强依赖,可以跳跃执行
- 批次5-7之间: 无强依赖,可以跳跃执行
- 第一轮和第二轮: 无强依赖,可以先执行第二轮

建议顺序执行,因为:
- 后面的批次可以参考前面的文档结构
- 后面的测试可以复用前面的TestDataBuilder
- 流程理解是递进的

---

## ✅ 验收标准

### 每个批次完成的标准

1. **文档验收:**
   - 流程图清晰完整(基于MCP真实节点)
   - 代码路径准确
   - 业务逻辑说明充分
   - 测试要点明确
   - **包含单元测试��节**(测试场景覆盖表、Mock 要点、运行命令、测试结果)

2. **测试验收:**
   - 所有测试通过
   - 覆盖率达到预期
   - Mock配置合理
   - 断言充分

3. **代码验收:**
   - 代码提交到git
   - commit message规范
   - 无编译警告

### 整体计划完成标准

1. 7个批次全部完成
2. 所有文档已生成并review
3. 所有测试已通过
4. 进度跟踪表全部标记为✅
5. 经验总结章节完整

---

## 🔗 相关文档

- [CLAUDE.md](../CLAUDE.md) - 项目级别配置
- [项目概览](../README.md) - 项目整体说明

---

## 📌 关键变更说明 (v2)

**相比 v1 的主要变更:**

1. **批次数量调整**: 从8个批次减少到7个批次
   - 合并了轻资产的撮合和路由(批次5)
   - 原因: lightLendRoute 接口已废弃,两个功能共用 lendMatchV2 接口

2. **BizFlow节点获取方式**:
   - 所有涉及BizFlow的批次,都通过 MCP(sh_biz_plan) 获取真实节点信息
   - 提供了具体的 bizKey 和 version
   - 文档和测试必须基于MCP返回的真实节点

3. **借款提交流程简化**:
   - 只关注 confirmLend 接口
   - submit 接口说明为"仅校验,不落库,可忽略"

4. **文档结构优化**:
   - 每个批次明确列出 BizFlow Key
   - 增加了"通过MCP获取节点"的步骤
   - 强调基于真实节点编写文档和测试

5. **测试类命名规范**(v2.1更新):
   - 如果需要创建的测试类已经存在，新测试类名称后缀增加V2
   - 避免覆盖已有测试类

6. **废弃业务类型移除**(v2.1更新):
   - 从所有批次中移除 API_ASSET、FLASH_PAY 业务类型
   - 重资产仅保留 CASH，轻资产仅保留 API_LIGHT

7. **试算入口修正**(v2.1更新):
   - 试算的正确入口方法为 `LendController.trailLendScheme()`
   - 修正了之前错误的 `trialScheme()` 方法名

8. **产品代码标识**(v2.1更新):
   - 重资产产品代码: CASH
   - 轻资产产品代码: TT_CASH
   - 在测试和文档中明确区分轻重资产类型

---

**计划版本:** v2.1
**创建时间:** 2026-02-06
**最后更新:** 2026-02-06
**维护人:** Claude + User
