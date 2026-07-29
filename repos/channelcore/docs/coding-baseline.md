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
| *Process | BizFlow 流程节点 | CreditApplyProcess、LendSubmitProcess |
| *Delegator | 外部系统调用封装 | LoanCoreDelegator、PersonasDelegator |
| *Mapper / *Mapping | MapStruct 对象转换 | CreditMapper、ExtendInfoReqMapping |
| *HttpExceptionHandlers | 渠道异常处理器 | SkzxHttpExceptionHandlers、FqlHttpExceptionHandlers |
| BusinessMainController | 渠道差异化 Controller | channelcore-difference 每个子模块的主 Controller |

### 数据对象命名（系统特有）

| 后缀 | 用途 | 位置 |
|------|------|------|
| PO | JPA 实体（channelcore-api） | channelcoreapi.repository.po |
| Entity | JPA 实体（channelcore-repository） | channelcore.repository.entity |
| Model | MyBatis 数据模型 | channelcore.dal.mybatis.model |

### 方法命名（系统特有）

| 前缀 | 用途 | 示例 |
|------|------|------|
| doProcessing | BizFlow 节点业务���辑 | ChannelCoreBizflowProcess 子类的抽象方法实现 |
| defaultResponseResult | BizFlow 节点默认错误返回 | 返回 ChannelBusinessErrorEnum |
| delegator | Integration 层外部调用封装 | BaseDelegator.delegator(req, feignCall) |

---

## 异常处理

> 通用异常规范见 [编码规范](standards/coding.md)。以下为本系统的异常体系实现。

### 异常体系

```
BizException               ← 业务异常
ServiceException            ← 服务层异常，携带 st 状态字段（T/S/F/U）
EncryptException            ← 加密异常
DecryptException            ← 解密异常
SignVerifyException          ← 签名验证异常
```

### ��误码分段

没有

### 异常抛出规范（Do / Don't）

```java
// DO: 使用 @HttpHandlerException 注解 + 渠道分组处理
@HttpHandlerException(group = "skzx")
public class SkzxHttpExceptionHandlers implements HttpExceptionHandler {
    // 渠道特有的异常转换逻辑
}

// DO: ServiceException 携带状态码
throw new ServiceException("error message", StatusEnum.F);

// DON'T: 在 BizFlow 节点中直接抛异常（应设置到 facts map）
// BizFlow 节点中的错误应写入 processContext.getFacts()
```

---

## 日志规范

> 通用日志规范见 [编码规范](standards/coding.md)。以下为本系统的日志约定。

```java
// DO: 新代码使用 @Slf4j
@Slf4j
@Component
public class CreditApplyProcess extends ChannelCoreBizflowProcess {
    log.info("授信申请处理，channel:{}, uid:{}", channel, uid);
    log.error("授信申请失败：", e);  // error 必须带异常对象
}

// 现状：旧代码存在 LoggerFactory.getLogger(getClass()) ���法
// 新代码统一使用 @Slf4j
```

---

## 事务控制

没有

---

## 对象转换

> 通用 MapStruct 规范见 [编码规范](standards/coding.md)。以下为本系统的 Mapper 声明约定。

```java
// DO: MapStruct 单例调用
CreditMapper.INSTANCE.convert(context);

// DON'T: BeanUtils 或手动 new + set
BeanUtils.copyProperties(context, targetObj);  // ❌
```

### Mapper 声明规范

```java
@Mapper(
    builder = @Builder(disableBuilder = true),
    config = AutoInheritConfiguration.class,    // AUTO_INHERIT_ALL_FROM_CONFIG
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface CreditMapper {
    CreditMapper INSTANCE = Mappers.getMapper(CreditMapper.class);
    // 转换方法定义
}
```

### 两层 Mapper

| 层 | 位置 | 说明 |
|------|------|------|
| 业务层 | channelcore-components/mapstruct/ | 请求/响应 ↔ BO 转换 |
| 渠道层 | channelcore-difference/{channel}/mapstruct/ | 渠道特有数据转换 |

---

## 扩展机制

### 新增 BizFlow 节点

**步骤 1**：实现 BizFlow 处理节点

```java
@Slf4j
@Component
public class NewStepProcess extends ChannelCoreBizflowProcess {
    
    @Override
    protected boolean doProcessing() {
        // 从 BizContext / facts map 获取数据
        // 执行业务逻辑
        // 结果写回 facts map
        return true; // true=通过，false=失败
    }
    
    @Override
    public ChannelBusinessErrorEnum defaultResponseResult() {
        return ChannelBusinessErrorEnum.SOME_ERROR;
    }
}
```

**步骤 2**：在 channel_biz_flow_key_mapping 配置中注册节点到对应的流程 Key

### 新增渠道接入

**步骤 1**：在 channelcore-difference 下创建子模块 `channelcore-{channel}`

**步骤 2**：实现标准结构

```
channelcore-{channel}/
└── src/main/java/.../difference/{channel}/
    ├── controller/
    │   ├── BusinessMainController.java    # 渠道 Controller
    │   └── TestController.java            # 测试入口
    ├── service/                           # 渠道特有 Service
    ├── mapstruct/                         # 渠道数据转换
    └── exception/                         # 渠道异常处理
```

**步骤 3**：配置渠道加解密（encrypt_decrypt_config 表）、参数映射（params_map_config 表）、接口配置（interface_config 表）

### 新增 Integration Delegator

```java
@Slf4j
@Component
public class NewSystemDelegator extends BaseDelegator {
    
    @Autowired
    private NewSystemFeignClient feignClient;
    
    public Response callMethod(Request req) {
        // BaseDelegator.delegator() 提供三级异常捕获
        // CjjException > HttpClientException > Exception
        return delegator(req, r -> feignClient.method(r));
    }
}
```

---

## 注解规范

### 自定义注解

| 注解 | 用途 |
|------|------|
| `@HttpHandlerException(group="...")` | 渠道分组异常处理，每个渠道差异化模块有独立的 group |

### Spring 注解约定

- Controller：`@RestController`，路径标注在方法上
- `@PostMapping` 携带 `produces = "application/json;charset=UTF-8"`
- Bean 注册优先使用 `@Component`
- 依赖注入使用 `@Autowired` 字段注入

### Lombok 约定

> 通用 Lombok 规范见 [编码规范](standards/coding.md)。

### JPA 实体约定

没有

---

## ���见问题

### 问题 1：新旧架构混淆

**现象**：代码放错模块、调用了错误的架构层
**处理**：
- 新架构：channelcore-api（网关入口，Handler）+ channelcore-api-controller（中禾信渠道）+ channelcore-service + channelcore-repository（JPA Entity）
- 旧架构：channelcore-web（还贷渠道前置）+ channelcore-dal（MyBatis Model）
- 新功能在新架构中开发，旧渠道维护在旧架构

### 问题 2：BizFlow 节点错误处理

**现象**：BizFlow 流程节点异常未正确传播
**处理**：错误信息应写入 `processContext.getFacts()` 的 `errorCode`/`errorMsg`，不要直接抛异常。`ChannelCoreBizflowProcess.doProcess()` 方法为 final，内部已有异常捕获逻辑。

### 问题 3：渠道差异化代码污染通用逻辑

**现象**：渠道特有逻辑写入 channelcore-service 或 channelcore-components
**处理**：渠道差异化逻辑必须在 channelcore-difference 对应子模块中实现，通用逻辑才放在 service/components 层

---

## 测试策略

### 框架

- JUnit 5 + Mockito

### 测试模式

1. **三层基类**：`BaseTest`（JSON fixture 加载）→ `BaseUnitTest`（MockitoExtension）→ `BaseIntegrationTest`（SpringBootTest + ActiveProfiles("local")）
2. **测试数据**：使用 classpath 下的 JSON 文件作为 fixture，通过 FastJSON `parseObject`/`parseArray` 加载
3. **每个渠道差异化模块**：包含独立的 TestController 用于手动测试入口

---

## 代码风格

> 通用代码风格见 [编码规范](standards/coding.md)。以下为本系统的补充约定。

| 项 | 规范 |
|------|------|
| 注释语言 | 中文 |
| 对象转换 | MapStruct（禁用 BeanUtils） |
| 外部调用 | 必须通过 Delegator 封装 |
| 流程编排 | 核心流程通过 BizFlow，不在 Service 层硬编码 |

---

## 相关文档

- [系统结构](structure.md) - 包结构、分层设计
- [技术架构](technical-architecture.md) - 技术选型
- [参考案例](reference-cases.md) - 完整业务场景示例