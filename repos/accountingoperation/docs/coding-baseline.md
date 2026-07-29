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
| BizFlowProcess | BizFlow 流程节点 | ManualDeductTrailFlowDecideProcess |
| Proxy | Feign 调用封装（rpc 模块） | LoanFeignClientProxy、PersonasFeignClientProxy |
| Delegator | Feign 调用委托（rpc 模块） | FlowplusFeignDelegator |
| Consumer | MQ 消费者 | ManualDeductionConsumer、ReductionSignResultConsumer |
| Producer | MQ 生产者 | AccountingOperationProducer |
| Bo | 业务对象 | ManualDeductContext、AccountAdjustBo |

### 数据对象命名（系统特有）

| 后缀 | 用途 | 位置 |
|------|------|------|
| 无后缀（Entity 名 = 类名） | 数据库实体 | domain/ |
| Bo | 业务对象（跨 Service 传输） | bo/ |
| Req / Resp | 请求/响应 DTO | accountingoperation-common 模块 |
| Vo | 视图对象 | accountingoperation-common 模块 |

### 方法命名（系统特有）

| 前缀 | 用途 | 示例 |
|------|------|------|
| trail / trial | 试算 | manualDeductTrail()、refundTrial() |
| submit | 提交操作 | submitDeduct()、submitRefund() |
| receive | MQ 消息接收 | receiveFlowplusMessage()、receiveManualDeductionMessage() |
| send | MQ 消息发送 | sendAdjustMsg()、sendChargeUpMsg() |
| start*WorkOrder | 发起 BPM 工单 | startRefundWorkOrder()、startChargeUpWorkOrder() |

---

## 异常处理

> 通用异常规范见 [编码规范](standards/coding.md)。以下为本系统的异常体系实现。

### 异常体系

```
DefinedException extends RuntimeException
├── httpStatus (int)     ← HTTP 状态码，默认 422
├── code (int)           ← 业务错误码
├── developerMessage (String)
└── errorLevel (String)  ← ErrorLevel 枚举
```

### 错误级别

| 级别 | 值 | 说明 |
|------|------|------|
| WEAK | -1 | 弱提示，不影响主流程 |
| NORMAL | 0 | 普通异常 |
| FATAL | 1 | 严重异常，需告警（默认） |

### 异常抛出规范（Do / Don't）

```java
// DO: 使用 DefinedException 抛出业务异常
throw new DefinedException(errorCode, "业务异常信息");
throw new DefinedException(errorCode, "业务异常信息", DefinedException.ErrorLevel.WEAK);

// DON'T: 直接抛出 RuntimeException
throw new RuntimeException("错误信息");  // ❌
```

---

## 日志规范

> 通用日志规范见 [编码规范](standards/coding.md)。以下为本系统的日志约定。

```java
// DO: @Slf4j + 参数化占位符
@Slf4j
@Service
public class XxxService {
    log.info("操作完成，uid：{}, orderNo: {}", uid, orderNo);
    log.error("业务异常，bizSerial: {}", bizSerial, e);  // error 必须带异常对象
    log.warn("BizFlow occur error by bizSerial {}", bizSerial, ex);
}

// DON'T: 字符串拼接
log.info("操作完成，uid：" + uid);  // ❌
```

---

## 事务控制

```java
// DO: 在 Service 层声明事务
@Service
public class XxxService {
    @Transactional(value = "transactionManager0", rollbackFor = Exception.class)
    public void businessMethod() { ... }
}

// 注意：多数据源时必须指定事务管理器
@Transactional(value = "transactionManager0")  // 主库
@Transactional(value = "transactionManager2")  // datahub 库
```

---

## 对象转换

> 本系统未使用 MapStruct，对象转换主要通过手动 set 或 BeanUtils。

```java
// 系统现有模式：手动构造 + set
ManualDeductContext context = new ManualDeductContext();
context.setUid(req.getUid());
context.setOrdersInfoList(ordersInfoList);

// 部分场景使用 JSON 序列化转换
JSON.parseObject(JSON.toJSONString(source), TargetClass.class);
```

---

## 扩展机制

### 新增 BizFlow 流程节点

**步骤 1**：在 BizFlowNodeEnum 中新增枚举值

**步骤 2**：实现流程节点类

```java
@Service("newProcessNodeName")
@Slf4j
public class NewProcessNode extends AbstractManualDeductBizFlowService<ManualDeductContext> {
    @Override
    public ProcessResult process(ProcessContext<ManualDeductContext> processContext, 
                                  ManualDeductContext context) {
        // 业务逻辑
        return createSuccessProcessResult(processContext);
    }
    
    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.newProcessNodeName;
    }
}
```

**步骤 3**：在 BizFlow XML 配置中注册节点和路由

### 新增 MQ 消费者

**步骤 1**：在 applicationContext.xml 中配置 Queue 和 Binding

**步骤 2**：在 Consumer 类中新增接收方法

**步骤 3**：在 Configs.java 中添加开关配置（如需灰度控制）

### 新增 Feign 调用

**步骤 1**：在 accountingoperation-rpc 模块中新增 Proxy/Delegate 类

**步骤 2**：在 Service 中注入并调用

---

## 注解规范

### 自定义注解

| 注解 | 用途 |
|------|------|
| `@AppConf` + `@ConfElement` | 动态配置（100+ 配置项） |
| `DistributedLock` (Bean) | 分布式锁（非注解，通过 Bean 方法调用） |

### Spring 注解约定

- Controller：`@RestController`
- Service：`@Service`
- BizFlow 节点：`@Service("beanName")`，beanName 用于 BizFlow 路由
- 依赖注入：`@Autowired` 字段注入
- 配置引用：`@Resource(name = "beanName")` 指定 Bean 名称

### Lombok 约定

```java
// 系统现有模式：@Data 用于 BO/Domain 类
@Data
public class ManualDeductContext { ... }

@Data
public class Refund { ... }

// @Slf4j 用于所有需要日志的类
@Slf4j
@Service
public class XxxService { ... }
```

---

## 常见问题

### 问题 1：分布式锁使用

**场景**：工单/扣款防重复提交
**实现**：
```java
try {
    distributedLock.lock(Constants.LOCK_PREFIX + bizKey);
    // 业务逻辑
} finally {
    distributedLock.unlock(Constants.LOCK_PREFIX + bizKey);
}
```
**注意**：必须在 finally 中释放锁

### 问题 2：多数据源 Mapper 包路径

**规则**：Mapper 接口必须在正确的包路径下，否则无法绑定到对应数据源
- 主库：`cn.caijiajia.accountingoperation.mapper`
- bigprd：`cn.caijiajia.accountingoperation.datamarket.marketmapper`
- datahub：`cn.caijiajia.accountingoperation.mapper.datahub`

### 问题 3：BizFlow 灰度路由

**场景**：新旧流程切换
**处理**：通过 `GrayRoute.repayUseBizFlow()` 判断，配置项 `grayRouteUseBizFlow` 控制灰度规则

---

## 测试策略

### 框架

没有。系统当前无单元测试框架配置。

---

## 代码风格

> 通用代码风格见 [编码规范](standards/coding.md)。以下为本系统的补充约定。

| 项 | 规范 |
|------|------|
| 缩进 | 4 空格 |
| 大括号 | 同行 |
| 注释语言 | 中文 |
| Service 按业务域分包 | accountadjust/、chargeup/、deduction/、offline/、reconciliation/ 等 |
| 外部调用集中 rpc 模块 | 所有 Feign 调用通过 Proxy/Delegate 封装 |
| BizFlow 与 Service 分离 | 流程编排在 bizflow/ 包，单步逻辑在 service/ 包 |

---

## 相关文档

- [系统结构](structure.md) - 包结构、分层设计
- [技术架构](technical-architecture.md) - 技术选型
- [参考案例](reference-cases.md) - 完整业务场景示例