# 编码基线

> **维度 2.7**：代码规范、命名约定、扩展机制、最佳实践、测试策略
>
> **本文档职责**：定义本系统的编码规范和 Do/Don't 规则，让 AI 生成的代码与现有代码风格一致
>
> **不在本文档范围**：完整业务场景示例 → `reference-cases.md`；技术选型和架构 → `technical-architecture.md`

---

## 命名规范

> 通用命名规范见 [编码规范](standards/coding.md)。以下仅列出本系统特有的命名约定。

### 类命名（系统特有）

| 后缀 | 角色 | 示例 |
|------|------|------|
| Delegator | 渠道适配器 | YeeDelegator, YqbDelegator |
| Functions | 渠道功能集合 | YqbFunctions |
| Converter | 对象转换器 | UserPayToolInfoConverter |
| Mapping | MapStruct 映射接口 | AccountMapping |

### 数据对象命名（系统特有）

| 后缀 | 用途 | 位置 |
|------|------|------|
| Form / FormReq | 请求参数 | payment/form/ |
| Vo / Resp | 响应对象 | payment/vo/ |
| Do | 领域对象 | payment-service/ |
| Po | MyBatis 持久化对象 | payment-repository/dto/ |

### 方法命名（系统特有）

| 前缀 | 用途 | 示例 |
|------|------|------|
| async | 异步操作 | asyncUserPayV2 |
| pre | 预操作（如预绑卡） | preUserPayEvent, preValidationCardV2 |
| merch | 商户支付相关 | merchPayV2 |

---

## 异常处理

> 通用异常规范见 [编码规范](standards/coding.md)。以下为本系统的异常体系实现。

### 异常体系

```
CjjClientException (公司二方库)  ← 客户端异常（参数校验失败等）
CjjServerException (公司二方库)  ← 服务端异常（业务逻辑错误等）
```

### 错误码定义

错误码在 `ErrorResponseConstants.java` 中以常量类方式定义，另有 `ErrorRspCodeEnum` 枚举。

### 异常抛出规范（Do / Don't）

```java
// DO: 使用 PayExceptionUtils 工具类
PayExceptionUtils.newServerException(ErrorRspCodeEnum.ACCOUNT_NOT_EXIST_ERROR);
PayExceptionUtils.newServerExceptionWihtMsg(ErrorRspCodeEnum.ACCOUNT_OPEN_BPM_ERROR, "具体信息");
PayExceptionUtils.newClientExceptionWithDevMsg(errorRspCode, msg);

// DON'T: 直接 new 异常
throw new CjjServerException(8301, "message");  // ❌
```

### 全局异常处理

`ControllerExceptionHandler`（`@ControllerAdvice`）统一拦截 Controller 层异常，mgr 模块独立处理。

---

## 日志规范

> 通用日志规范见 [编码规范](standards/coding.md)。以下为本系统的日志约定。

```java
// DO: @Slf4j + PayLog 包装器
@Slf4j
@RestController
public class PaymentController {
    private static final PayLog PAY_LOG = PayLog.of(log);
    
    // 使用 PayLog 记录业务日志
    PAY_LOG.info(LogPayLoad.of("/userPay", form), form.getUid());
}

// DO: 使用 @LogAopSlice 监控注解
@LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
public BaseResp<UserPayResp> userPay(...) { ... }

// DON'T: 使用 LoggerFactory 手动创建
private static final Logger logger = LoggerFactory.getLogger(Xxx.class);  // ❌
```

---

## 事务控制

```java
// DO: 在 Service 实现层方法上声明，显式指定 rollbackFor 和 transactionManager
@Transactional(rollbackFor = RuntimeException.class, 
               transactionManager = PaymentConstants.TRANSACTION_MANAGER_PAYMENT)
@Override
public void preUserPayEvent(EntityTypeEnum entityTypeEnum, PaymentTransInfo info) { ... }

// DON'T: 在 Controller 层声明事务
@RestController
public class PaymentController {
    @Transactional  // ❌ 事务应在 Service 层
    public void method() { ... }
}

// DON'T: 省略 transactionManager（多数据源系统）
@Transactional(rollbackFor = RuntimeException.class)  // ❌ 需指定 transactionManager
```

---

## 对象转换

本系统混合使用两种转换方式：

```java
// DO: 简单属性���贝使用 BeanUtils
BeanUtils.copyProperties(userPayFormReq, userPayForm);

// DO: 复杂映射使用 MapStruct
AccountMapping.INSTANCE.convertQueryAccountListResp(accountPage);

// DO: 特殊逻辑使用自定义 Converter
UserPayToolInfoConverter.convert(source, target);
```

### MapStruct 声明规范

```java
@Mapper(componentModel = "default")
public interface AccountMapping {
    AccountMapping INSTANCE = Mappers.getMapper(AccountMapping.class);
    // 映射方法...
}
```

---

## 扩展机制

### 新增支付渠道

新增三方支付渠道时，需在 `payment-service/paychannel/` 下创建独立子包：

| 步骤 | 文件 | 说明 |
|------|------|------|
| 1 | `{渠道名}/` 子包 | 渠道独立包 |
| 2 | `{渠道名}Delegator` | 渠道适配器，实现统一接口 |
| 3 | `{渠道名}Functions` | 渠道功能集合 |
| 4 | `@SupportChannelService` 注解标记 | 声明支持的渠道类型 |

```java
@Component
@SupportChannelService(ThirdPartyChannel.YEE)
public class YeeDelegator implements ChannelDelegator {
    // 实现渠道调用逻辑
}
```

### HTTP 日志采样

```java
// 控制 HTTP 日志采样率
@HttpLogControlConfig(sampleRate = 1)  // 1 = 100% 采样
```

---

## 注解规范

### 自定义注解

| 注解 | 用途 |
|------|------|
| `@SupportChannelService` | 标记支持的支付渠道（ThirdPartyChannel 枚举） |
| `@PaymentProcess` | 业务流程处理标记（配合 BizFlow 使用） |
| `@LogAopSlice` | 日志监控切片 |
| `@HttpLogControlConfig` | HTTP 日志采样控制 |

### Lombok 约定

```java
// DO: DTO/BO/PO 使用 @Data + @Builder
@Data
@Builder
public class AccountDo {
    private Long uid;
    private String accountNo;
    // ...
}

// DO: Controller/Service 使用 @Slf4j
@Slf4j
@Service
public class AccountService { ... }
```

---

## 代码风格

> 通用代码风格见 [编码规范](standards/coding.md)。以下为本系统的补充约定。

| 项 | 规范 |
|------|------|
| 缩进 | 4 空格 |
| 注释语言 | 中文 |
| Controller produces | `produces = "application/json;charset=UTF-8"` |
| 依赖注入 | `@Autowired` 字段注入 |

---

## 相关文档

- [系统结构](structure.md) - 包结构、分层设计
- [技术架构](technical-architecture.md) - 技术选型
- [参考案例](reference-cases.md) - 完整业务场景示例
