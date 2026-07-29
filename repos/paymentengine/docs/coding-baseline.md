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
| Controller | REST 接口入口 | BindCardController, PayController |
| ServiceImpl | 业务逻辑实现 | BindCardServiceImpl, PayServiceImpl |
| FeignDelegate / FeignDelegator | 外部 Feign 防腐层 | PaymentFeignDelegate, AccountBalanceFeignDelegator |
| Context | 业务流上下文 | BindCardApplyContext, NoCodeBindCardContext |
| Bo | 业务对象 | PayTradeBo, DepositTradeBo |
| ConfigFunctions | 配置工具函数 | PaymentEngineConfigFunctions |
| Job | 定时任务 | PayResultQueryJob, ContractResultQueryJob |

### 数据对象命名（系统特有）

| 前缀/后缀 | 用途 | 位置 |
|-----------|------|------|
| T前缀 | Repository DTO（MyBatis 映射） | paymentengine-repository |
| Bo 后缀 | 业务对象 | paymentengine-domain |
| Req/Resp 后缀 | 请求/响应 DTO | paymentengine-common |

---

## 异常处理

> 通用异常规范见 [编码规范](standards/coding.md)。以下为本系统的异常体系实现。

### 异常体系

本系统使用 `CjjServerException` 作为业务异常类，Controller 层统一捕获并通过 `RespUtil` 包装响应。

```java
// Controller 层异常处理模式
try {
    return RespUtil.success(service.method(req));
} catch (CjjServerException e) {
    return RespUtil.error(e.getMessage());
} catch (Exception e) {
    return RespUtil.error("系统异常");
}
```

### 错误码

使用 `ErrorRspCode` 枚举定义错误码，通过 `configFunctions.mappingResultDesc()` 对渠道错误信息做映射转换后对外展示。

---

## 日志规范

> 通用日志规范见 [编码规范](standards/coding.md)。

没有系统特有的日志约定。

---

## 事务控制

没有。未发现统一的事务控制模式，事务由业务流编排引擎（BizSystemTriggerService / BizFlowClient）管理。

---

## 对象转换

本系统使用 `ModelMapper` 进行对象转换（非 MapStruct），配置位于 `PaymentEngineModelMapperConfig`。

```java
// 使用 ModelMapper 转换
ModelMapper modelMapper; // 注入
TargetObj target = modelMapper.map(source, TargetObj.class);
```

部分场景使用 `ConvertUtils` 进行列表转换。

---

## 扩展机制

### 新增绑卡场景

1. 在 `BizFlowConstants` 中定义新的 flowCode/bizKey 常量
2. 创建对应的 Context 类（继承或新建）
3. 在 Service 中实现业务逻辑
4. 在 `configFunctions` 中添加灰度控制（如需要）
5. 在 Controller 中暴露接口

### 新增外部系统调用

1. 在 `paymentengine-client` 模块中创建 FeignDelegate/FeignDelegator 类
2. 封装调用逻辑，处理异常和重试
3. 在 Service 中注入使用

---

## 注解规范

### Spring 注解约定

- Controller：`@RestController`
- Service：`@Service`
- 依赖注入：`@Autowired` 字段注入
- `@PostMapping` 为主要 HTTP 方法
- Swagger 注解：`@ApiOperation`、`@ApiParam`

### Lombok 约定

- 普遍使用 `@Getter`、`@Setter`、`@ToString`
- DTO 类使用 `@Data`
- 日志使用 `@Slf4j`

---

## 常见问题

### 问题 1：新老流程不一致

**现象**：同一接口在新老流程中行为不同
**原因**：`checkNewBizFlowByUid()` 按 UID 灰度，部分用户走新流程，部分走老流程
**处理**：变更绑卡相关逻辑时，需同时验证新老两条流程路径

### 问题 2：渠道返回 ABORT

**现象**：绑卡确认后状态为 ABORT
**原因**：渠道返回需人工校验，hbCode 为特定值
**处理**：调用 `confirmNoCodeBindCard` 完成无码绑卡确认

---

## 测试策略

没有。未发现测试框架配置或测试代码。

---

## 代码风格

> 通用代码风格见 [编码规范](standards/coding.md)。以下为本系统的补充约定。

| 项 | 规范 |
|------|------|
| 配置方式 | @AppConf 动态配置 + XML（MQ） |
| 外部调用封装 | Delegate/Delegator 模式 |
| 业务流编排 | BizSystemTriggerService（新）/ BizFlowClient（老）双通道 |
| 对象转换 | ModelMapper（非 MapStruct） |

---

## 相关文档

- [系统结构](structure.md) - 包结构、分层设计
- [技术架构](technical-architecture.md) - 技术选型
- [参考案例](reference-cases.md) - 完整业务场景示例
