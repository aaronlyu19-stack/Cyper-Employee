# 编码基线

> **维度 2.7**：代码规范、命名约定、扩展机制、最佳实践、测试策略
>
> **本文档职责**：定义本系统的编码规范和 Do/Don't 规则，让 AI 生成的代码与现有代码风格一致
>
> **不在本文档范围**：完整业务场景示例 → `reference-cases.md`；技术选型和架构 → `technical-architecture.md`

---

## 命���规范

> 通用命名规范见 [编码规范](../../standards/coding.md)。以下仅列出本系统特有的命名约定。

### 类命名（系统特有）

| 后缀 | 角色 | 示例 |
|------|------|------|
| `*Resolver` | 试算/提交解析器（策略模式） | `HeavyTrialV2Resolver`, `CashLendResolver` |
| `*Delegator` | 外部服务调用委托（lendengine-client） | `LoanDelegator`, `CouponDelegator` |
| `*SafetyRpc` | 安全 RPC 封装（含降级兜底） | `TrialSafetyRpc`, `RouteSafetyRpc` |
| `Bf*Module` | BizFlow 流程节点实现 | `BfLendApplyCreateOrder`, `BfLendApplyAuditSubmit` |
| `*V2Service` / `*V3Service` / `*V4Service` | 带版本号的服务类 | `LendMatchV2Service`, `LendRouteV3Service` |
| `*Job` | 定时任务 | `LendOrderCancelJob`, `LendBankTcCacheSaveJob` |
| `*Producer` | 消息生产者 | `LendengineProducer`, `KafkaLendCostProducer` |
| `*Consumer` | 消息消费者 | `LendengineConsumer` |

### 数据对象命名（系统特有）

| 后缀 | 用途 | 位置 |
|------|------|------|
| `T*` 前缀 | MyBatis 数据库实体 | `domain/` 包 |
| `*BO` | 业务对象 | `lendengine-common` 模块 `bo/` |
| `*Req` / `*Resp` | Feign 接口请求/响应 | `lendengine-common` 模块 `req/` `resp/` |
| `*Form` | Controller 表单对象 | `form/` 包 |
| `*Input` / `*Output` | BizFlow 流程节点输入/输出 | `lendapply/bizflow/dto/` |

### 方法命名（系统特有）

| 前缀 | 用途 | 示例 |
|------|------|------|
| `doCommit*` | 借款提交入口 | `doCommitHeavy()`, `doCommitLight()` |
| `lightProcess*` | 轻资产处理 | `lightProcessV2()` |
| `dealSystemPlan*` | 经营计划处理 | `dealSystemPlanV2()` |
| `isSwitchOn` | 灰度开关判断 | `LEGraySwitchUtil.isSwitchOn()` |

---

## 异常处理

> 通用异常规范见 [编码规范](../../standards/coding.md)。以下为本系统的异常体系实现。

### 异常体系

本系统未定义统一的异常基类，各模块使用不同的异常处理方式：
- BizFlow 流程节点：通过 BizFlow 框架的异常处理机制，流程异常时标记 `lendFailed`
- SafetyRpc 层：内置降级兜底，捕获外部调用异常返回兜底结果
- Controller 层：全局异常处理器统一包装响应

### 错误码分段

没有。本系统未采用统一错误码分段体系。

### 异常抛出规范（Do / Don't）

```java
// DO: SafetyRpc 层捕获异常并降级
public <T> T safeCall(Supplier<T> supplier, T defaultValue) {
    try {
        return supplier.get();
    } catch (Exception e) {
        log.error("RPC调用失败，降级处理", e);
        return defaultValue;
    }
}

// DON'T: 在 Service 层吞掉异常不处理
try {
    delegator.call();
} catch (Exception e) {
    // 不做任何处理 ❌
}
```

---

## 日志规范

> 通用日志规范见 [编码规范](../../standards/coding.md)。以下为本系统的日志约定。

```java
// DO: 使用 LogMonitorUtil + trade-logmonitor 记录交易日志
LogMonitorUtil.logMonitor(bizSerial, "lendApplyCommit", "借款提交成功");

// DO: @FlowNode 注解自动记录流程节点
@FlowNode(name = "创建订单")
public void createOrder(BizFlowInput input) { ... }

// DO: Kafka 异步采集费用日志
kafkaLendCostProducer.send(costLog);

// DON'T: 日志中输出敏感信息
log.info("用户身份证: {}", idCard);  // ❌
```

---

## 事务控制

```java
// DO: 仅 Database 0（主库）支持事务，事务声明在 Service 层
@Transactional(rollbackFor = Exception.class)
public void commitLendApply(...) {
    // 主库操作
}

// DON'T: 在从库/TiDB/hbloandeal 操作上声明事务
@Transactional  // ❌ Database 1/3/4 不支持事务
public void queryFromSlave(...) { ... }

// DON'T: 在 Delegator 层声明事务
@Transactional  // ❌ 外部 RPC 调用不应在事务内
public void callExternalService(...) { ... }
```

---

## 对象转换

> 本系统使用 ModelMapper（非 MapStruct）进行 DTO 转换。

```java
// DO: 使用 ModelMapper 转换
modelMapper.map(source, TargetClass.class);

// DON'T: 手动逐字段 set
target.setField1(source.getField1());  // ❌ 字段多时容易遗漏
target.setField2(source.getField2());
```

---

## 扩展机制

### 新增试算 Resolver

**步骤 1**：在 `TrialResolverFactory` 中注册新的资产类型分发

**步骤 2**：实现 Resolver 类，继承或实现试算接口

```java
@Component
public class NewTrialResolver {
    public LendTrialResp trial(TrialRequest request) {
        // 试算逻辑
    }
}
```

**步骤 3**：在 Factory 中添加分发条件

### 新增 BizFlow 流程节点

**步骤 1**：在 `lendapply/bizflow/process/commit/` 下创建新的 Module 类

```java
@Component
public class BfNewStepModule {
    public void execute(BizFlowInput input, BizFlowOutput output) {
        // 节点逻辑
    }
}
```

**步骤 2**：在经营计划平台配置新节点到对应的 BizFlow 流程中

**步骤 3**：定义 Input/Output DTO（如需要）在 `lendapply/bizflow/dto/`

### 新增 Delegator（外部服务调用）

| 步骤 | 文件 | 位置 |
|------|------|------|
| 1 | 引入外部 FeignClient 依赖 | `lendengine-client/pom.xml` |
| 2 | 创建 Delegator 类 | `lendengine-client/.../delegator/` |
| 3 | 如需降级，创建 SafetyRpc 封装 | `lendengine/.../safetyrpc/` |

---

## 注解规范

### 自定义注解

| 注解 | 用途 |
|------|------|
| `@FlowNode` | 标记 BizFlow 流程节点，自动记录流程追踪日志 |
| `@AppConf` | 配置中心动态配置注入（confplus-starter） |

### Spring 注解约定

- Controller：`@RestController`，路径标注在类和方法上
- Service：`@Service`，按业务领域划分包
- 定时任务：通过 schedulerplus-starter 注册（非 `@Scheduled`）
- 依赖注入：`@Autowired` 字段注入（项目既有模式）

### 灰度开关约定

```java
// DO: 使用 LEGraySwitchUtil + LEFunSwitchCode 判断灰度
if (LEGraySwitchUtil.isSwitchOn(
        LEFunSwitchCode.SOME_SWITCH,
        uid,
        configs.getFunGraySwitchNew())) {
    // 灰度逻辑
}

// DON'T: 硬编码灰度判断
if (uid.startsWith("abc")) {  // ❌
    // 灰度逻辑
}
```

---

## 常见问题

### 问题 1：分布式锁超时

**现象**：借款提交重复请求
**原因**：并发提交同一 bizSerial
**处理**：通过 Redis 分布式锁（redisplus）+ bizSerial 维度幂等控制

### 问题 2：乐观锁冲突

**现象**：`version_number` 不匹配导致更新失败
**原因**：BizFlow 多个节点并发更新同一 TLendApply
**处理**：检查 BizFlow 流程编排是否有并发节点，确保状态更新串行化

### 问题 3：多数据源混淆

**现象**：查询结果不一致（主从延迟）或写入失败（从库/TiDB 不支持写）
**处理**：明确使用的 Mapper 包对应的数据源：`mapper/` = 主库读写，`mapper/`(通过 Database1) = 从库只读，`ldmapper/` = hbloandeal，`tidbmapper/` = TiDB

---

## 测试策略

### 框架

- JUnit 4/5 + Mockito

### 测试模式

1. **Builder 模式测试数据**：使用 `TestDataBuilder` 构建测试数据
2. **自定义断言**：使用 `TrialRespAssert` 等自定义断言工具
3. **Mockito Mock**：使用 `@Mock` + `@InjectMocks` 模拟依赖
4. **命名规范**：`test[MethodName]_[Scenario]_[ExpectedResult]`

```java
// 示例
@Test
public void testTrial_StandardScenario_Success() {
    // Given
    TrialRequest request = TestDataBuilder.buildTrialRequest();
    when(safetyRpc.fetchFeeRate(...)).thenReturn(feeRateResp);
    
    // When
    LendTrialResp resp = trialService.trial(request);
    
    // Then
    TrialRespAssert.assertSuccess(resp);
}
```

---

## 代码风格

> 通用代码风格见 [编码规范](../../standards/coding.md)。以下为本系统的补充约定。

| 项 | 规范 |
|------|------|
| 缩进 | 4 空格 |
| 大括号 | 同行 |
| 注释语言 | 中文 |
| 对象转换 | ModelMapper（非 MapStruct） |
| 版本共存 | v3/v4 版本服务类并存，新功能基于最新版本开发 |
| SonarQube | 排除 RPC、utils、生成代码等包 |

---

## 相关文档

- [系统结构](structure.md) - 包结构、分层设计
- [技术架构](technical-architecture.md) - 技术选型
- [参考案例](reference-cases.md) - 完整业务场景示例
