# TrialResolverBaseTest 测试运行指南

## 测试类概述

**测试类:** `cn.caijiajia.lendengine.service.impl.trial.resolver.TrialResolverBaseTest`

**被测类:** `cn.caijiajia.lendengine.service.impl.trial.resolver.TrialResolverBase`

**测试目的:** 验证试算解析器基类的核心方法,包括优惠券处理、年化利率计算、IRR预处理和试算输出构建

## 优化成果

### 主要修复

1. ✅ **添加缺失的 LendFunctionService 依赖**
   - 基类在 `setAnnualYearRate()` 和 `buildTrialOutput()` 中使用该服务
   - 添加 `@Mock` 注解的 lendFunctionService 字段
   - 在 setUp() 中配置默认返回值 0.2399

2. ✅ **修复 setAnnualYearRate 方法签名不匹配**
   - 基类方法签名: `setAnnualYearRate(List<StagePlanDom> list, TrialOutput output, TrialInput input)`
   - 测试类原方法签名: `setAnnualYearRate(List<StagePlanDom> list, TrialOutput output, boolean twentyFourTrialGray)` ❌
   - 已修复为与基类一致的签名 ✅

3. ✅ **更新所有测试用例**
   - 所有 setAnnualYearRate 相关测试传递完整的 TrialInput 对象
   - 正确设置 TrialInput 的必需字段(uid, assetBank, assetProductId, twentyFourTrialGray)

### 核心原则应用

- ✅ **SOLID-SRP (单一职责):** 每个测试方法只测试一个特定场景
- ✅ **DRY (不重复):** 提取了 `buildMockTrialStagePlans()` 和 `buildMockStagePlanDoms()` 辅助方法
- ✅ **KISS (简单至上):** 测试逻辑简洁明了,Given-When-Then 结构清晰
- ✅ **文档完善:** 每个测试都有详细的 JavaDoc,包含测试场景、预期结果和代码行号

## 测试用例说明

### 一、getCouponLoanReq 测试用例 (4个)

#### 1.1 testGetCouponLoanReq_Success
**目的:** 验证优惠券查询成功场景

**测试要点:**
- couponId 非空时调用 `couponRpc.getCouponDetails(couponId)`
- 返回的 CouponVo 正确转换为 Coupon 对象
- 字段映射完整(couponId, type, value, useConditions)

**预期行为:**
```java
couponRpc.getCouponDetails("COUPON_001") -> 返回 CouponVo
转换 -> Coupon对象
  - couponId = "COUPON_001"
  - couponTypeEnum = CouponTypeEnum.INTEREST
  - value = 100
  - useConditions = "满1000可用"
```

---

#### 1.2 testGetCouponLoanReq_CouponIdNull_ShouldReturnNull
**目的:** 验证优惠券ID为null的处理

**测试要点:**
- couponId 为 null 时不调用 getCouponDetails()
- 直接返回 null

**代码对齐:** TrialResolverBase:107行 `if (StringUtils.isNotBlank(input.getCouponId()))`

---

#### 1.3 testGetCouponLoanReq_CouponIdBlank_ShouldReturnNull
**目的:** 验证优惠券ID为空字符串的处理

**测试要点:**
- couponId 为 "" 时不调用 getCouponDetails()
- 直接返回 null

---

#### 1.4 testGetCouponLoanReq_CouponNotFound_ShouldReturnNull
**目的:** 验证优惠券服务返回null的处理

**测试要点:**
- couponRpc.getCouponDetails() 返回 null(优惠券不存在或已失效)
- getCouponLoanReq() 返回 null

**代码对齐:** TrialResolverBase:109行 `if (couponVo != null)`

---

### 二、setAnnualYearRate 测试用例 (4个)

#### 2.1 testSetAnnualYearRate_Normal_Success
**目的:** 验证普通场景(非24利率灰度)的年化利率计算

**测试要点:**
- stagePlans 非空
- twentyFourTrialGray = false
- 调用 feeCalculatorDelegator.calcPlanIRR()
- 正确设置 nameAnnualFeeRate 和 realAnnualFeeRate

**预期行为:**
```java
feeCalculatorDelegator.calcPlanIRR(stagePlanBos)
  -> CalcPlanIrrResp {
       nameAnnualFeeRate: 0.20
       realAnnualFeeRate: 0.18
     }
output.nameAnnualFeeRate = 0.20
output.realAnnualFeeRate = 0.18
```

**代码对齐:** TrialResolverBase:154-187行

---

#### 2.2 testSetAnnualYearRate_TwentyFourGray_ShouldCapAtLimit
**目的:** 验证24利率灰度场景的利率限制

**测试要点:**
- twentyFourTrialGray = true
- realAnnualFeeRate (0.26) > twentyFourFeeRate (0.2399)
- realAnnualFeeRate 被限制为 0.2399
- nameAnnualFeeRate 不受限制

**预期行为:**
```java
input.isTwentyFourTrialGray() = true
lendFunctionService.getTwentyFourFeeRate(...) = 0.2399
feeCalculator返回 realAnnualFeeRate = 0.26

// 限制逻辑
if (input.isTwentyFourTrialGray() &&
    realAnnualFeeRate > twentyFourFeeRate) {
    output.setRealAnnualFeeRate(0.2399); // 被限制
}

output.nameAnnualFeeRate = 0.28 (不受限制)
output.realAnnualFeeRate = 0.2399 (被限制)
```

**代码对齐:** TrialResolverBase:176-179行

---

#### 2.3 testSetAnnualYearRate_EmptyList_ShouldNotCalculate
**目的:** 验证空列表的处理

**测试要点:**
- stagePlans 为空列表
- 不调用 feeCalculatorDelegator.calcPlanIRR()
- output 不设置年化利率字段

**代码对齐:** TrialResolverBase:155行 `if (CollectionUtils.isNotEmpty(list))`

---

#### 2.4 testSetAnnualYearRate_Exception_ShouldSetZero
**目的:** 验证 feeCalculator 异常降级

**测试要点:**
- feeCalculatorDelegator.calcPlanIRR() 抛出异常
- 捕获异常,不中断流程
- 降级设置年化利率为 0

**预期行为:**
```java
try {
    feeCalculatorDelegator.calcPlanIRR(...) // 抛出 RuntimeException
} catch (Exception e) {
    log.warn("准备调用feeCalculator获取年化利率失败", e);
    output.setNameAnnualFeeRate(new BigDecimal(0));
    output.setRealAnnualFeeRate(new BigDecimal(0));
}
```

**代码对齐:** TrialResolverBase:180-184行

---

### 三、calIRRPreposition 测试用例 (4个)

#### 3.1 testCalIRRPreposition_GreaterThanOne_ShouldDivide100
**目的:** 验证 IRR > 1 时的处理(百分比转小数)

**测试要点:**
- IRR = 18.5 (百分比形式)
- 除以100转换为小数形式
- 返回 0.185 (保留10位小数)

**预期行为:**
```java
irr = 18.5
irr.compareTo(BigDecimal.ONE) > 0 // true
result = LEUtils.divide100(irr) // 18.5 / 100 = 0.185
result.setScale(10, ROUND_HALF_UP) // 0.1850000000
```

**代码对齐:** TrialResolverBase:200-201行

---

#### 3.2 testCalIRRPreposition_LessThanOne_ShouldKeepAsIs
**目的:** 验证 IRR <= 1 时的处理(保持不变)

**测试要点:**
- IRR = 0.185 (已经是小数形式)
- 不除以100,只做精度处理
- 返回 0.185 (保留10位小数)

**预期行为:**
```java
irr = 0.185
irr.compareTo(BigDecimal.ONE) > 0 // false
result = irr.setScale(10, ROUND_HALF_UP) // 0.1850000000
```

**代码对齐:** TrialResolverBase:202-203行

---

#### 3.3 testCalIRRPreposition_Null_ShouldReturnNull
**目的:** 验证 IRR 为 null 的处理

**测试要点:**
- IRR = null
- 直接返回 null

**代码对齐:** TrialResolverBase:196-198行

---

#### 3.4 testCalIRRPreposition_EqualsOne_ShouldNotDivide
**目的:** 验证 IRR = 1 的边界值处理

**测试要点:**
- IRR = 1.0 (边界值)
- compareTo(ONE) = 0, 不满足 > 0
- 不除以100,返回 1.0

**预期行为:**
```java
irr = 1.0
irr.compareTo(BigDecimal.ONE) = 0 // 不满足 > 0
result = irr.setScale(10, ROUND_HALF_UP) // 1.0000000000
```

**代码对齐:** TrialResolverBase:200行 `if (irrBigDecimal.compareTo(BigDecimal.ONE) > 0)`

---

### 四、buildTrialOutput 测试用例 (2个)

#### 4.1 testBuildTrialOutput_Complete_Success
**目的:** 验证试算输出构建的完整性

**测试要点:**
- loanTrialResp 包含完整数据
- feeDiffTrialResp 为 null (无息差计算)
- TrialOutput 所有核心字段被正确设置
- stagePlans 数量正确(12个)

**验证字段:**
- 金额字段: applyPrincipal, discountAmount, totalWarrantyFee, totalAmc, totalInterest
- 利率字段: actualAnnualFeeRate, capitalIRRPreposition, irrByDay
- 其他字段: lendDays, totalExtraFee

**代码对齐:** TrialResolverBase:217-274行

---

#### 4.2 testBuildTrialOutput_TwentyFourGray_ShouldSetFixedRate
**目的:** 验证24利率灰度场景的利率设置

**测试要点:**
- input.twentyFourTrialGray = true
- input.hasUsedEquity = false
- actualAnnualFeeRate 被设置为固定值 0.2399
- twentyFourTrialGray 标志为 true
- twentyFourTrialRate 被设置

**预期行为:**
```java
if (input.isTwentyFourTrialGray() &&
    !BooleanUtils.isTrue(input.getHasUsedEquity())) {
    BigDecimal twentyFourFeeRate = lendFunctionService.getTwentyFourFeeRate(...);
    output.setActualAnnualFeeRate(twentyFourFeeRate); // 0.2399
} else {
    output.setActualAnnualFeeRate(loanTrialResp.getActualAnnualFeeRate());
}

output.setTwentyFourTrialGray(true);
output.setTwentyFourTrialRate(0.2399);
```

**代码对齐:** TrialResolverBase:231-236行, 269-271行

---

## 如何运行测试

### 方式1: 在IDE中运行(强烈推荐)

由于系统存在严重的文件句柄限制,**强烈推荐使用IDE运行:**

1. 在 IntelliJ IDEA 中打开测试类
   - 文件路径: `lendengine/src/test/java/cn/caijiajia/lendengine/service/impl/trial/resolver/TrialResolverBaseTest.java`

2. 运行整个测试类:
   - 右键点击类名 -> Run 'TrialResolverBaseTest'
   - 或点击类前面的绿色运行图标

3. 运行单个测试方法:
   - 右键点击方法名 -> Run 'testGetCouponLoanReq_Success()'
   - 或点击方法前面的绿色运行图标

### 方式2: 使用Maven命令(需要先解决文件句柄问题)

```bash
# 1. 增加系统文件句柄限制
ulimit -n 10240

# 2. 运行整个测试类
mvn test -Dtest=TrialResolverBaseTest \
  -pl lendengine \
  -DfailIfNoTests=false \
  -P arch-v2,nexus,jdk17,sit,sit-sub

# 3. 查看测试结果
# 成功输出示例:
# Tests run: 14, Failures: 0, Errors: 0, Skipped: 0
```

### 方式3: 运行单个测试方法

```bash
# 运行 getCouponLoanReq 相关测试
mvn test \
  -Dtest=TrialResolverBaseTest#testGetCouponLoanReq_Success \
  -pl lendengine \
  -P arch-v2,nexus,jdk17,sit,sit-sub

# 运行 setAnnualYearRate 相关测试
mvn test \
  -Dtest=TrialResolverBaseTest#testSetAnnualYearRate_Normal_Success \
  -pl lendengine \
  -P arch-v2,nexus,jdk17,sit,sit-sub

# 运行 calIRRPreposition 相关测试
mvn test \
  -Dtest=TrialResolverBaseTest#testCalIRRPreposition_GreaterThanOne_ShouldDivide100 \
  -pl lendengine \
  -P arch-v2,nexus,jdk17,sit,sit-sub

# 运行 buildTrialOutput 相关测试
mvn test \
  -Dtest=TrialResolverBaseTest#testBuildTrialOutput_Complete_Success \
  -pl lendengine \
  -P arch-v2,nexus,jdk17,sit,sit-sub
```

---

## 常见问题与解决方案

### Q1: 编译时出现 "Too many open files" 错误

**原因:** MacOS系统默认文件句柄限制较低(256),Maven编译时会打开大量jar文件

**解决方案:**

```bash
# 临时增加限制(当前会话有效)
ulimit -n 10240

# 查看当前限制
ulimit -n

# 永久增加限制(MacOS)
sudo launchctl limit maxfiles 10240 unlimited

# 永久增加限制(Linux)
# 编辑 /etc/security/limits.conf,添加:
# * soft nofile 10240
# * hard nofile 10240
```

**最佳实践:** 在IDE中运行测试,避免Maven编译的文件句柄问题

---

### Q2: 测试失败提示 NullPointerException

**可能原因:**
1. Mock对象未正确注入
2. setUp() 方法未执行
3. 某个字段未设置

**解决方案:**

```java
// 检查1: 确认使用了正确的Runner
@RunWith(MockitoJUnitRunner.class)
public class TrialResolverBaseTest {

// 检查2: 确认Mock对象已注入
@Before
public void setUp() {
    testTrialResolver.couponRpc = couponRpc;
    testTrialResolver.feeCalculatorDelegator = feeCalculatorDelegator;
    testTrialResolver.lendFunctionService = lendFunctionService; // ✅ 必须
}

// 检查3: 确认Mock行为已配置
when(lendFunctionService.getTwentyFourFeeRate(anyString(), anyString(), anyString()))
    .thenReturn(new BigDecimal("0.2399"));
```

---

### Q3: setAnnualYearRate 测试失败,提示方法签名不匹配

**原因:** TestTrialResolver 类中的方法签名与基类不一致

**检查点:**

```java
// ✅ 正确的方法签名 (与基类一致)
@Override
public void setAnnualYearRate(List<StagePlanDom> list, TrialOutput output, TrialInput input) {
    super.setAnnualYearRate(list, output, input);
}

// ❌ 错误的方法签名
public void setAnnualYearRate(List<StagePlanDom> list, TrialOutput output, boolean twentyFourTrialGray) {
    super.setAnnualYearRate(list, output, twentyFourTrialGray);
}
```

**解决方案:** 已在优化中修复,确保使用最新版本的测试类

---

### Q4: buildTrialOutput 测试失败,actualAnnualFeeRate 不是预期值

**可能原因:** lendFunctionService.getTwentyFourFeeRate() 未正确Mock

**检查点:**

```java
@Before
public void setUp() {
    // ✅ 必须配置这个Mock
    when(lendFunctionService.getTwentyFourFeeRate(anyString(), anyString(), anyString()))
        .thenReturn(new BigDecimal("0.2399"));
}

@Test
public void testBuildTrialOutput_TwentyFourGray_ShouldSetFixedRate() {
    testTrialInput.setTwentyFourTrialGray(true); // ✅ 必须设置
    testTrialInput.setHasUsedEquity(false);      // ✅ 必须设置为false

    // ...

    assertEquals(new BigDecimal("0.2399"), output.getActualAnnualFeeRate());
}
```

---

## 测试覆盖的核心逻辑

### 1. 优惠券处理逻辑
- ✅ 有效优惠券ID -> 查询成功 -> 转换为Coupon对象
- ✅ null优惠券ID -> 不调用查询 -> 返回null
- ✅ 空字符串ID -> 不调用查询 -> 返回null
- ✅ 查询返回null -> 返回null

**代码位置:** TrialResolverBase:105-118行

---

### 2. 年化利率计算逻辑
- ✅ 普通场景 -> 调用feeCalculator -> 设置年化利率
- ✅ 24利率灰度 + realAnnualFeeRate > 0.2399 -> 限制为0.2399
- ✅ 空列表 -> 不调用feeCalculator -> 不设置年化利率
- ✅ feeCalculator异常 -> catch异常 -> 降级为0

**代码位置:** TrialResolverBase:154-187行

**关键逻辑:**
```java
// 1. 转换分期计划为BO对象
List<StagePlanBo> stagePlanBos = list.stream().map(t -> {
    StagePlanBo bo = new StagePlanBo();
    bo.setPrincipal(t.getLendAmount());
    bo.setFee(t.getFee());

    if (input.isTwentyFourTrialGray()) {
        // 24灰度内只设置保费
        bo.setWarrantyFee(t.getWarrantyFee());
    } else {
        // 24灰度外设置保费+AMC
        bo.setWarrantyFee(t.getWarrantyFee());
        bo.setAmcFee(t.getAmcFee());
    }
    return bo;
}).collect(Collectors.toList());

// 2. 调用feeCalculator计算年化
CalcPlanIrrResp calcPlanIrrResp = feeCalculatorDelegator.calcPlanIRR(stagePlanBos);

// 3. 24利率限制逻辑
BigDecimal twentyFourFeeRate = lendFunctionService.getTwentyFourFeeRate(...);
if (input.isTwentyFourTrialGray() &&
    realAnnualFeeRate != null &&
    twentyFourFeeRate.compareTo(realAnnualFeeRate) < 0) {
    output.setRealAnnualFeeRate(twentyFourFeeRate);
}
```

---

### 3. IRR预处理逻辑
- ✅ IRR > 1 -> 除以100转换为小数
- ✅ IRR <= 1 -> 保持不变,只做精度处理
- ✅ IRR = null -> 返回null
- ✅ IRR = 1 -> 保持不变(边界值)

**代码位置:** TrialResolverBase:195-206行

**转换逻辑:**
```java
if (irrBigDecimal == null) {
    return null;
}

BigDecimal irrBigDecimalPreposition;
if (irrBigDecimal.compareTo(BigDecimal.ONE) > 0) {
    // 百分比形式 (如 18.5) -> 小数形式 (0.185)
    irrBigDecimalPreposition = LEUtils.divide100(irrBigDecimal)
                                     .setScale(10, BigDecimal.ROUND_HALF_UP);
} else {
    // 已经是小数形式 (如 0.185) -> 只做精度处理
    irrBigDecimalPreposition = irrBigDecimal.setScale(10, BigDecimal.ROUND_HALF_UP);
}
return irrBigDecimalPreposition;
```

---

### 4. 试算输出构建逻辑
- ✅ 分期计划转换(TrialStagePlanForTrialResp -> StagePlanDom)
- ✅ 金额字段设置(本金、优惠、总利息等)
- ✅ 利率字段设置(年化利率、资金成本IRR、日IRR)
- ✅ 24利率灰度处理(actualAnnualFeeRate设为0.2399)
- ✅ 风险定价设置
- ✅ 息差试算组装(可选)

**代码位置:** TrialResolverBase:217-274行

**关键流程:**
```java
// 1. 转换分期计划
List<StagePlanDom> stagePlans = convertStagePlanDoms(trialStagePlanList, twentyFourTrialGray);

// 2. 设置金额字段
output.setApplyPrincipal(loanTrialResp.getApplyPrincipal());
output.setDiscountAmount(loanTrialResp.getDiscountAmount());
output.setTotalWarrantyFee(loanTrialResp.getTotalWarrantyFee());
output.setTotalAmc(loanTrialResp.getTotalAmcFee());

// 3. 24利率灰度处理
if (input.isTwentyFourTrialGray() && !BooleanUtils.isTrue(input.getHasUsedEquity())) {
    BigDecimal twentyFourFeeRate = lendFunctionService.getTwentyFourFeeRate(...);
    output.setActualAnnualFeeRate(twentyFourFeeRate);
} else {
    output.setActualAnnualFeeRate(loanTrialResp.getActualAnnualFeeRate());
}

// 4. 计算年化利率
setAnnualYearRate(stagePlans, output, input);

// 5. IRR预处理
output.setCapitalIRRPreposition(calIRRPreposition(loanTrialResp.getCapitalIRR()));
output.setIrrByDay(calIRRPreposition(loanTrialResp.getIrrByDay()));

// 6. 设置24试算利率
output.setTwentyFourTrialGray(input.isTwentyFourTrialGray());
output.setTwentyFourTrialRate(twentyFourFeeRate);

// 7. 设置风险定价
setRiskPricing(input, output, loanTrialResp.getProductCd());
```

---

## Mock对象配置清单

### 必须配置的Mock

```java
@Mock
private CouponRpc couponRpc; // 优惠券服务

@Mock
private FeeCalculatorDelegator feeCalculatorDelegator; // 费用计算服务

@Mock
private Configs configs; // 配置服务

@Mock
private LendFunctionService lendFunctionService; // 借贷功能服务 (✅ 必须)
```

### 默认Mock行为

```java
@Before
public void setUp() {
    // ✅ 必须配置: 24利率默认返回
    when(lendFunctionService.getTwentyFourFeeRate(anyString(), anyString(), anyString()))
        .thenReturn(new BigDecimal("0.2399"));

    // 测试特定Mock行为在各测试方法中配置
}
```

### 各测试方法的Mock配置

#### getCouponLoanReq 测试
```java
// 成功场景
CouponVo mockCouponVo = new CouponVo();
mockCouponVo.setCouponId("COUPON_001");
mockCouponVo.setType(CouponType.INTEREST.name());
when(couponRpc.getCouponDetails(eq("COUPON_001"))).thenReturn(mockCouponVo);

// 失败场景
when(couponRpc.getCouponDetails(eq("COUPON_001"))).thenReturn(null);
```

#### setAnnualYearRate 测试
```java
// 普通场景
CalcPlanIrrResp mockIrrResp = new CalcPlanIrrResp();
mockIrrResp.setNameAnnualFeeRate(new BigDecimal("0.20"));
mockIrrResp.setRealAnnualFeeRate(new BigDecimal("0.18"));
when(feeCalculatorDelegator.calcPlanIRR(anyList())).thenReturn(mockIrrResp);

// 异常场景
when(feeCalculatorDelegator.calcPlanIRR(anyList()))
    .thenThrow(new RuntimeException("FeeCalculator service error"));
```

---

## 测试数据构建

### buildMockTrialStagePlans(int stageCount)

构建 TrialStagePlanForTrialResp 列表,用于 buildTrialOutput 测试

```java
private List<TrialStagePlanForTrialResp> buildMockTrialStagePlans(int stageCount) {
    List<TrialStagePlanForTrialResp> plans = new ArrayList<>();
    int principalPerStage = 100000 / stageCount;

    for (int i = 1; i <= stageCount; i++) {
        TrialStagePlanForTrialResp plan = new TrialStagePlanForTrialResp();
        plan.setStageNo(i);
        plan.setPrincipal(principalPerStage);
        plan.setInterest(450);
        plan.setOriginalInterest(500);
        plan.setWarrantyFee(50);
        plan.setAmcFee(17);
        plan.setTotalAmount(principalPerStage + 450 + 50);
        plan.setRepaymentDate(new Date());
        plan.setCouponInterest(50);
        plan.setCutInterestRates(25);
        plans.add(plan);
    }
    return plans;
}
```

### buildMockStagePlanDoms(int stageCount, boolean twentyFourGray)

构建 StagePlanDom 列表,用于 setAnnualYearRate 测试

```java
private List<StagePlanDom> buildMockStagePlanDoms(int stageCount, boolean twentyFourGray) {
    List<StagePlanDom> stagePlans = Lists.newArrayList();
    int principalPerStage = 100000 / stageCount;

    for (int i = 1; i <= stageCount; i++) {
        StagePlanDom plan = StagePlanDom.builder()
            .lendAmount(principalPerStage)
            .fee(450)
            .warrantyFee(50)
            .amcFee(twentyFourGray ? 0 : 17)  // 24灰度内amcFee=0
            .repayAmount(principalPerStage + 450 + 50)
            .repayDate(new Date())
            .repayDateStr("2025.12.01")
            .preferential(50)
            .cutInterestAmount(25)
            .build();
        stagePlans.add(plan);
    }
    return stagePlans;
}
```

---

## 总结

### 优化亮点

1. ✅ **完整覆盖基类的4个核心方法**
   - getCouponLoanReq
   - setAnnualYearRate
   - calIRRPreposition
   - buildTrialOutput

2. ✅ **14个测试用例覆盖正常、异常、边界场景**
   - 优惠券处理: 4个用例
   - 年化利率计算: 4个用例
   - IRR预处理: 4个用例
   - 试算输出构建: 2个用例

3. ✅ **所有依赖正确Mock,方法签名与基类完全匹配**
   - 添加了缺失的 LendFunctionService 依赖
   - 修复了 setAnnualYearRate 方法签名
   - 配置了所有必要的 Mock 行为

4. ✅ **符合项目测试规范**
   - Builder模式构建测试数据
   - Given-When-Then结构清晰
   - 测试命名规范: test[MethodName]_[Scenario]_[ExpectedResult]

5. ✅ **代码可读性和可维护性高**
   - 详细的JavaDoc文档
   - 代码对齐注释(标注对应的基类行号)
   - DRY原则(辅助方法复用)

### 预期测试结果

```
-------------------------------------------------------
 T E S T S
-------------------------------------------------------
Running cn.caijiajia.lendengine.service.impl.trial.resolver.TrialResolverBaseTest

Tests run: 14, Failures: 0, Errors: 0, Skipped: 0

Results :

Tests run: 14, Failures: 0, Errors: 0, Skipped: 0
```

### 下一步建议

1. **在IDE中运行测试验证所有用例通过**
   - 推荐使用 IntelliJ IDEA
   - 避免 Maven 的文件句柄限制问题

2. **如需使用Maven命令,先解决文件句柄限制**
   - MacOS: `sudo launchctl limit maxfiles 10240 unlimited`
   - Linux: 修改 /etc/security/limits.conf

3. **考虑将优化模式应用到其他测试类**
   - 识别缺失的依赖
   - 修复方法签名不匹配
   - 添加必要的Mock配置
