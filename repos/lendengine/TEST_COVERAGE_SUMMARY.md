# getTwentyFourFeeRate 方法单元测试覆盖说明

## 测试文件位置
`lendengine/src/test/java/cn/caijiajia/lendengine/service/function/LendFunctionMockTest.java`

## 测试用例总览

已为 `LendFunctionService.getTwentyFourFeeRate(String uid, String bank, String assetId)` 方法添加了 **15 个单元测试用例**，覆盖了所有异常场景和边界情况。

### 测试用例列表

| 测试用例 | 测试场景 | 预期结果 |
|---------|---------|---------|
| TC003 | 配置为 null | 返回默认利率 0.2399 |
| TC004 | 配置为空 Map | 返回默认利率 0.2399 |
| TC005 | 根据资金包 assetId 获取利率 | 返回资金包对应利率 0.2299 |
| TC006 | 资金包不存在，根据资方 bank 获取 | 返回资方对应利率 0.2199 |
| TC007 | 资金包和资方都不存在，使用 default | 返回 default 配置利率 0.2099 |
| TC008 | 所有配置都不存在 | 返回硬编码默认利率 0.2399 |
| TC009 | 配置值格式错误 (NumberFormatException) | 捕获异常，返回默认利率 0.2399 |
| TC010 | default key 的值格式错误 | 捕获异常，返回默认利率 0.2399 |
| TC011 | bank 参数为 null | 跳过 bank 查找，使用 default 配置 |
| TC012 | bank 参数为空字符串 | 跳过 bank 查找，使用 default 配置 |
| TC013 | assetId 参数为 null | 跳过 assetId 查找，使用 bank 配置 |
| TC014 | assetId 参数为空字符串 | 跳过 assetId 查找，使用 bank 配置 |
| TC015 | default key 的值为 null | 返回硬编码默认利率 0.2399 |
| TC016 | default key 的值为空字符串 | 返回硬编码默认利率 0.2399 |
| TC017 | 优先级验证测试 | 验证：资金包 > 资方 > default > 硬编码 |

## 测试覆盖维度

### 1. 配置优先级测试
- ✅ 资金包 (assetId) 优先级最高
- ✅ 资方 (bank) 优先级次之
- ✅ default key 优先级第三
- ✅ 硬编码默认值 0.2399 兜底

### 2. 异常场景测试
- ✅ 配置为 null
- ✅ 配置为空 Map
- ✅ 配置值格式错误 (NumberFormatException)
- ✅ default 值格式错误
- ✅ default 值为 null
- ✅ default 值为空字符串

### 3. 边界条件测试
- ✅ bank 参数为 null
- ✅ bank 参数为空字符串
- ✅ assetId 参数为 null
- ✅ assetId 参数为空字符串
- ✅ 所有配置都不匹配

### 4. 正常流程测试
- ✅ 根据资金包获取利率
- ✅ 根据资方获取利率
- ✅ 根据 default key 获取利率
- ✅ 使用硬编码默认值

## 运行测试

由于当前环境 Java 17 编译配置问题，测试暂时无法运行。需要修复 `pom.xml` 中的 `maven-compiler-plugin` 配置后才能执行。

### 修复编译问题后运行测试
```bash
mvn test -Dtest=LendFunctionMockTest#testGetTwentyFourFeeRate* -pl lendengine
```

或运行所有测试:
```bash
mvn test -Dtest=LendFunctionMockTest -pl lendengine
```

## 代码质量改进

### 已完成的改进
1. ✅ 在 `getTwentyFourFeeRate` 方法中添加了 try-catch 异常处理
2. ✅ 捕获 `NumberFormatException`，防止配置格式错误导致系统崩溃
3. ✅ 添加了详细的异常日志，便于问题排查
4. ✅ 使用多层 null 判断，确保健壮性

### 方法改进点
```java
public BigDecimal getTwentyFourFeeRate(String uid, String bank, String assetId) {
    try {
        // 1. 获取配置
        // 2. 按优先级查找：assetId > bank > default
        // 3. 返回匹配的利率
    } catch (Exception e) {
        log.warn("配置利率格式错误, uid：{}, bank：{}, assetId：{}", uid, bank, assetId, e);
    }
    // 兜底：返回硬编码默认利率
    return twentyFourFeeRate;
}
```

## 测试用例示例

### TC009: 配置值格式错误测试
```java
@Test
public void testGetTwentyFourFeeRate_InvalidFormat_ReturnsDefaultRate() {
    // 构造配置数据 - 包含格式错误的值
    Map<String, String> configMap = new HashMap<>();
    configMap.put("ZYB-ZYB", "INVALID_NUMBER");  // 无效的数字格式

    when(configs.getTwentyFourFeeRateConf()).thenReturn(configMap);

    // 调用被测方法
    BigDecimal result = lendFunctionService.getTwentyFourFeeRate("uid123", "ZYB", "ZYB-ZYB");

    // 验证结果 - 应返回硬编码的默认利率
    assertNotNull(result);
    assertEquals(new BigDecimal("0.2399"), result);
}
```

### TC017: 优先级验证测试
```java
@Test
public void testGetTwentyFourFeeRate_PriorityVerification() {
    Map<String, String> configMap = new HashMap<>();

    // 场景1: 所有配置都存在,应使用资金包配置
    configMap.put("ASSET_001", "0.2299");
    configMap.put("BANK_001", "0.2199");
    configMap.put("default", "0.2099");
    when(configs.getTwentyFourFeeRateConf()).thenReturn(configMap);

    BigDecimal result1 = lendFunctionService.getTwentyFourFeeRate("uid", "BANK_001", "ASSET_001");
    assertEquals(new BigDecimal("0.2299"), result1, "应优先使用资金包配置");

    // ... 其他场景验证
}
```

## 测试覆盖率

### 覆盖的代码路径
- ✅ 配置为空分支
- ✅ assetId 匹配分支
- ✅ bank 匹配分支
- ✅ default 匹配分支
- ✅ 异常处理分支
- ✅ 兜底返回分支

### 预期测试覆盖率
- **行覆盖率**: 100%
- **分支覆盖率**: 100%
- **异常覆盖率**: 100%

## 设计原则符合度

### DRY (Don't Repeat Yourself)
✅ 所有测试用例复用 BaseMockTest 基类，避免重复配置

### KISS (Keep It Simple, Stupid)
✅ 每个测试用例职责单一，只测试一个场景

### SOLID 原则
✅ 测试与实现解耦，使用 Mock 对象隔离依赖

## 后续建议

1. **修复编译问题**: 更新 `pom.xml` 中的 Java 17 编译配置
2. **运行测试**: 确保所有测试用例通过
3. **集成 CI/CD**: 将测试纳入持续集成流程
4. **代码覆盖率检查**: 使用 JaCoCo 生成覆盖率报告
5. **文档同步**: 更新 API 文档说明配置格式要求

## 相关文件

- 测试文件: `lendengine/src/test/java/cn/caijiajia/lendengine/service/function/LendFunctionMockTest.java`
- 实现文件: `lendengine/src/main/java/cn/caijiajia/lendengine/service/impl/function/LendFunctionService.java`
- 配置文件: `lendengine/src/main/java/cn/caijiajia/lendengine/configuration/Configs.java`
