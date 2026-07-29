# LoanCoreTrialService 测试套件

## 概述

本测试套件为 `LoanCoreTrialService` 类提供全面的单元测试覆盖，确保借款试算和额外费用试算功能的正确性和稳定性。

## 测试文件结构

```
lendengine/src/test/java/cn/caijiajia/lendengine/service/loantrial/
├── LoanCoreTrialServiceTest.java      # 主测试类
├── TrialRespAssert.java                # 断言工具类
└── README.md                           # 本文件
```

---

## 测试类说明

### 1. LoanCoreTrialServiceTest

**职责**：`LoanCoreTrialService` 的完整单元测试套件

**测试覆盖范围**：

#### 1.1 trial() 方法测试

| 测试方法 | 测试场景 | 覆盖的业务逻辑 |
|---------|---------|---------------|
| `testTrial_StandardScenario_Success` | 标准借款试算 | 基本试算流程、参数校验、产品配置获取 |
| `testTrial_DcpAccountType_AssemblesAccountConfig` | DCP账户类型试算 | 账单日查询、账户配置组装 |
| `testTrial_FeignClientFails_ThrowsException` | FeignClient调用失败 | 异常处理、错误传播 |
| `testTrial_CompleteValidation_UsingAssertUtils` | 完整验证（使用断言工具） | 数据完整性、一致性验证 |

**核心验证点**：
- 参数校验器调用
- 产品配置信息正确获取
- DCP账户特殊处理（账单日、放款日）
- FeignClient正确调用
- 响应数据转换正确性

#### 1.2 extraFeeTrial() 方法测试

| 测试方法 | 测试场景 | 业务含义 |
|---------|---------|---------|
| `testExtraFeeTrial_StandardScenario_Success` | 标准额外费用试算 | 基于切点的分段计费逻辑 |
| `testExtraFeeTrial_CutPointEqualsZero_AllAmountChargedWithExtraFee` | 切点为0 | 全部金额按额外费率计费 |
| `testExtraFeeTrial_CutPointEqualsPrincipal_NoExtraFee` | 切点等于借款金额 | 无额外费用场景 |
| `testExtraFeeTrial_PreservesRepaymentDate` | 还款日期保持 | 验证基础信息不变 |
| `testExtraFeeTrial_FeignClientFails_ThrowsException` | 外部服务失败 | 异常处理 |
| `testExtraFeeTrial_LargeStages_PerformanceTest` | 36期性能测试 | 性能基准验证 |
| `testExtraFeeTrial_VerifiesTotalAmountConsistency` | 费用一致性验证 | 费用汇总正确性 |
| `testExtraFeeTrial_CompleteValidation_UsingAssertUtils` | 完整验证（使用断言工具） | 综合数据验证 |
| `testExtraFeeTrial_StageAmountSum_MatchesTotalAmount` | 各期金额求和验证 | 金额计算一致性 |

**核心验证点**：
- 切点参数正确传递
- 原始试算结果正确转换
- 额外费用计算正确性
- 分期计划重构逻辑
- 还款日期等基础信息保持不变
- 费用汇总与分期明细一致性

---

### 2. TrialRespAssert（断言工具类）

**设计原则**：遵循 DRY（Don't Repeat Yourself）原则，提供可复用的断言方法。

**可用断言方法**：

| 方法名 | 用途 | 使用场景 |
|-------|------|---------|
| `assertTrialRespValid(resp, expectedStages)` | 验证试算响应基本有效性 | 所有测试用例 |
| `assertStageNoSequential(plans)` | 验证期数连续性 | 分期计划验证 |
| `assertTotalAmountConsistency(resp)` | 验证总金额一致性 | 金额计算验证 |
| `assertStageTotalAmountSum(resp)` | 验证各期总金额之和 | 汇总金额验证 |
| `assertPrincipalSum(resp)` | 验证各期本金之和 | 本金分配验证 |
| `assertRepaymentDateIncreasing(plans)` | 验证还款日期递增 | 日期逻辑验证 |
| `assertExtraFeeTrialUpdate(original, result)` | 验证额外费用试算更新 | extraFeeTrial测试 |
| `assertAmountsNonNegative(plans)` | 验证金额非负 | 数据合法性验证 |
| `assertCompleteTrialResp(resp, expectedStages)` | 完整验证（综合） | 完整性测试 |

**使用示例**：

```java
// 单一断言
assertTrialRespValid(result, 12);

// 组合断言
assertStageNoSequential(result.getTrialStagePlanForTrialRespList());
assertAmountsNonNegative(result.getTrialStagePlanForTrialRespList());

// 综合断言（一次调用完成多项验证）
assertCompleteTrialResp(result, 12);
```

---

## 测试数据构建器（TestDataBuilder）

### 设计模式

采用 **Builder 模式**，提供统一的测试数据创建方法，避免重复代码。

### 可用方法

| 方法名 | 返回类型 | 用途 |
|-------|---------|------|
| `buildStandardLeLoanTrialReq()` | `LeLoanTrialReq` | 构建标准借款试算请求 |
| `buildDcpLeLoanTrialReq()` | `LeLoanTrialReq` | 构建DCP账户类型请求 |
| `buildProductSubCdInfo()` | `ProductSubCdInfo` | 构建产品配置信息 |
| `buildTnqBillDayResp()` | `TNQBillDayRespFeign` | 构建账单日信息 |
| `buildLoanTrialResp(int stages)` | `LoanTrialResp` | 构建算费系统响应 |
| `buildLeLoanTrialResp(int stages, int principal)` | `LeLoanTrialResp` | 构建内部试算响应 |
| `buildLoanExtraFeeTrialResp(int stages)` | `LoanExtraFeeTrialResp` | 构建额外费用试算响应 |
| `convertToTrialStagePlan(source)` | `TrialStagePlan` | 转换分期计划对象 |

### 使用示例

```java
// 创建测试数据
TestDataBuilder dataBuilder = new TestDataBuilder();
LeLoanTrialReq request = dataBuilder.buildStandardLeLoanTrialReq();
LeLoanTrialResp response = dataBuilder.buildLeLoanTrialResp(12, 12000);
```

---

## 运行测试

### 前置条件

- Java 17+
- Maven 3.6+

### 运行命令

```bash
# 运行整个测试类
mvn test -Dtest=LoanCoreTrialServiceTest

# 运行单个测试方法
mvn test -Dtest=LoanCoreTrialServiceTest#testTrial_StandardScenario_Success

# 运行所有loantrial包下的测试
mvn test -Dtest=cn.caijiajia.lendengine.service.loantrial.*Test

# 生成测试覆盖率报告（需要JaCoCo插件）
mvn clean test jacoco:report
```

### IDE中运行

**IntelliJ IDEA**：
1. 打开 `LoanCoreTrialServiceTest.java`
2. 点击类名或方法名左侧的绿色三角图标
3. 选择 "Run 'LoanCoreTrialServiceTest'" 或 "Debug..."

**Eclipse**：
1. 右键点击测试类
2. 选择 "Run As" → "JUnit Test"

---

## 测试覆盖率目标

| 维度 | 目标覆盖率 | 当前状态 |
|-----|-----------|---------|
| **行覆盖率** | ≥ 85% | 待验证 |
| **分支覆盖率** | ≥ 80% | 待验证 |
| **方法覆盖率** | 100% | 待验证 |
| **异常路径覆盖** | 100% | 待验证 |

### 覆盖的核心场景

✅ **已覆盖**：
- 标准借款试算流程
- DCP账户特殊处理
- 额外费用试算（多种切点场景）
- FeignClient异常处理
- 数据一致性验证
- 性能基准测试

⚠️ **待补充**（可选）：
- 参数校验失败场景（validator抛出异常）
- 产品配置获取失败场景
- 账单日查询失败场景
- 并发场景测试

---

## Mock 策略

### 核心依赖Mock

```java
@Mock
private LoanTrialFeignClient loanTrialFeignClient;      // 外部算费服务
@Mock
private LendBizCacheProxyService lendBizCacheProxyService;  // 业务缓存代理
@Mock
private LendPropertyValidator validator;                 // 参数校验器
@Mock
private FeeCalculatorTrailService feeCalculatorTrailService; // 费用计算服务
@Mock
private ModelMapper modelMapper;                         // 对象映射器
```

### Mock配置原则

1. **精确Mock**：使用 `eq()`, `any()` 等精确匹配参数
2. **行为验证**：使用 `verify()` 验证交互次数和参数
3. **异常模拟**：使用 `thenThrow()` 模拟异常场景
4. **复杂返回**：使用 `thenAnswer()` 自定义返回逻辑

---

## 常见问题（FAQ）

### Q1: 测试失败提示 "无效的目标发行版: 17"

**原因**：系统Java版本低于项目要求的Java 17。

**解决方案**：
```bash
# 方案1：安装Java 17并设置JAVA_HOME
export JAVA_HOME=/path/to/java17
export PATH=$JAVA_HOME/bin:$PATH

# 方案2：使用Maven Toolchains指定Java版本
# 配置 ~/.m2/toolchains.xml
```

### Q2: ModelMapper行为不一致

**原因**：ModelMapper依赖反射，可能需要配置映射规则。

**解决方案**：
```java
when(modelMapper.map(any(SourceClass.class), eq(TargetClass.class)))
    .thenAnswer(invocation -> {
        SourceClass source = invocation.getArgument(0);
        // 手动映射逻辑
        return manuallyConvert(source);
    });
```

### Q3: 断言工具类方法找不到

**原因**：未导入静态方法。

**解决方案**：
```java
import static cn.caijiajia.lendengine.service.loantrial.TrialRespAssert.*;
```

---

## 代码质量规范

### 测试方法命名规范

采用 **Given-When-Then** 结构：

```
test[MethodName]_[Scenario]_[ExpectedResult]
```

**示例**：
- `testTrial_StandardScenario_Success`
- `testExtraFeeTrial_CutPointEqualsZero_AllAmountChargedWithExtraFee`
- `testTrial_FeignClientFails_ThrowsException`

### 注释规范

```java
@Test
public void testExtraFeeTrial_StandardScenario_Success() {
    // Given: 标准额外费用试算场景（准备阶段）
    LeLoanTrialResp origTrialResp = dataBuilder.buildLeLoanTrialResp(12, 12000);

    // When: 调用额外费用试算（执行阶段）
    LeLoanTrialResp result = loanCoreTrialService.extraFeeTrial(origTrialResp, uid, cutPoint);

    // Then: 验证结果（断言阶段）
    assertThat(result).isNotNull();
}
```

---

## 扩展指南

### 添加新测试场景

1. **识别业务场景**：明确要测试的业务逻辑
2. **创建测试数据**：使用 `TestDataBuilder` 或扩展新方法
3. **配置Mock行为**：为依赖服务配置返回值或异常
4. **执行测试**：调用被测方法
5. **断言验证**：使用 `TrialRespAssert` 或自定义断言

### 添加新断言方法（TrialRespAssert）

```java
/**
 * 验证优惠券折扣计算正确性
 */
public static void assertCouponDiscountCorrect(LeLoanTrialResp resp, Coupon coupon) {
    assertThat(resp).isNotNull();
    // 自定义断言逻辑
    int expectedDiscount = calculateExpectedDiscount(resp, coupon);
    assertThat(resp.getDiscountAmount()).isEqualTo(expectedDiscount);
}
```

---

## 贡献指南

### 提交测试代码前检查清单

- [ ] 所有测试方法都有清晰的命名和注释
- [ ] Mock配置完整，无遗漏依赖
- [ ] 断言充分，覆盖核心逻辑
- [ ] 测试数据使用 `TestDataBuilder` 构建（避免硬编码）
- [ ] 使用断言工具类（遵循DRY原则）
- [ ] 运行测试全部通过
- [ ] 无System.out.println等调试代码

---

## 维护历史

| 日期 | 版本 | 修改内容 | 作者 |
|-----|------|---------|------|
| 2025-10-23 | v1.0 | 初始版本，实现完整测试套件 | Claude Code |

---

## 参考资料

- [Mockito官方文档](https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html)
- [AssertJ断言库](https://assertj.github.io/doc/)
- [JUnit 4文档](https://junit.org/junit4/)
- [CLAUDE.md - 项目架构说明](../../../../../../CLAUDE.md)

---

## 联系方式

如有问题或建议，请联系：
- 创建Issue: [GitHub Issues](https://github.com/your-org/lendengine/issues)
- 邮件: dev-team@example.com
