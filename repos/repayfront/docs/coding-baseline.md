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
| `Predicate` | BizFlow 校验节点 | `CheckDownGradingPredicate`、`SingleEarlyPredicate` |
| `Delegator` | Feign SDK 薄封装（基础设施层） | `TradeOrderFeignDelegator`、`LoanFeignDelegator` |
| `Client` | 业务级外部调用封装（业务层） | `PaymentClient`、`LoanCoreClient` |
| `Process` | BPM 提交/结果处理流程 | `RepayAuditSubmitBpmSubmitProcess`、`RepayAuditSubmitBpmResultProcess` |
| `Helper` | 中间件代理辅助类 | `RepayAuditResultMsgHelper`、`BpmDisplayHelper` |
| `OptionStore` | 审核策略选项存储 | `BaseAuditPolicyOptionStore` 及 9 个子类 |
| `Gather` / `GatherImpl` | 配置收集器 | `IAccountingConfigGather`、`AccountingConfigGatherImpl` |

### 数据对象命名（系统特有）

| 前缀/后缀 | 用途 | 位置 |
|------|------|------|
| `T` 前缀 | MyBatis 实体类（PO） | `repayfront-util/mysql/domain/`，如 `TAuditRecord`、`TBizMap` |
| `Po` 后缀 | Repository 层数据对象 | `repayfront-util/repository/`，如 `BizMapPo`、`AuditPolicyPo` |
| `Req` 后缀 | 请求 DTO | `repayfront-common/req/` |
| `Resp` 后缀 | 响应 DTO | `repayfront-common/resp/` |
| `Vo` 后缀 | 值对象 | `repayfront-common/vo/` |
| `Config` 后缀 | 配置 DTO | `repayfront-util/configuration/dto/`，如 `BpmConfig`、`DarkPeriodConfig` |
| `Msg` 后缀 | MQ 消息 DTO | `repayfront-util/middleware/mq/`，如 `RepayAuditBpmResultMsg` |

### 方法命名（系统特有）

没有。方法命名遵循部门通用规范。

---

## 异常处理

> 通用异常规范见 [编码规范](standards/coding.md)。以下为本系统的异常体系实现。

### 异常体系

```
CjjServerException（系统内部错误）
├── 由 ErrorRspCode 枚举定义错误码和消息
└── 用于数据库操作失败、策略配置错误等

CjjClientException（客户端输入错误）
├── 由 RepayPropertyValidator.validateWarn() 降级抛出
└── 用于参数校验失败

RepayFrontBizException（业务异常）
└── 用于业务逻辑异常（如不支持的置灰检查模式）
```

### 错误码分段

| 段 | 范围 | 领域 |
|------|------|------|
| 请求校验 | 10000-10999 | 参数类型、时间范围等基础校验 |
| 数据库操作 | 20000-20099 | DML 操作失败、非法操作 |
| 策略管理 | 20100-20199 | 审核策略 CRUD 相关错误 |
| 审核流程 | 21000-21099 | 订单查找、审核记录相关错误 |
| 还款校验 | 22000-22099 | 订单匹配、工具检查相关错误 |

### 异常抛出规范（Do / Don't）

```java
// DO: 使用 ErrorRspCode 枚举抛异常
throw new CjjServerException(ErrorRspCode.REPAY_AUDIT_ORDER_NO_NOT_FOUND);

// DO: 使用 RepayPropertyValidator 做参数校验
RepayPropertyValidator.validate(request);

// DON'T: 直接用字符串构造异常
throw new RuntimeException("订单不存在");  // ❌
```

---

## 日志规范

> 通用日志规范见 [编码规范](standards/coding.md)。以下为本系统的日志约定。

```java
// DO: @Slf4j + 参数化占位符
@Slf4j
@Service
public class RepayAuditServiceImpl {
    log.info("还款审核提交，uid：{}，bizSerial：{}", uid, bizSerial);
    log.error("BPM 审批结果处理异常：", e);
}

// DON'T: 使用已废弃的自定义 Logger 包装
private static final Logger LOGGER = Logger.of(log);  // ❌ 已废弃
LOGGER.info(null, "Processing");  // ❌
```

---

## 事务控制

没有。代码中未发现显式的 `@Transactional` 注解使用模式。事务由 MyBatis 的 SqlSession 管理。

---

## 对象转换

> 通用 MapStruct 规范见 [编码规范](standards/coding.md)。以下为本系统的 Mapper 声明约定。

### 两种对象映射方式

| 方式 | 用途 | 位置 |
|------|------|------|
| **MapStruct** | 新代码推荐 | `repayfront-service/` 中的 `RepayRuleMapper` 等 |
| **ModelMapper** | 历史遗留 | `repayfront-util/` 中的部分代码，逐步迁移 |

```java
// DO: 新代码使用 MapStruct
@Mapper(componentModel = "spring")
public interface RepayRuleMapper {
    RepayRuleMapper INSTANCE = Mappers.getMapper(RepayRuleMapper.class);
}

// DON'T: 新代码使用 ModelMapper（历史遗留可保留）
modelMapper.map(source, Target.class);  // ❌ 新代码不要用
```

---

## 扩展机制

### 新增 BizFlow Predicate 校验节点

> 当需要在还款校验/置灰流程中新增校验点时：

**步骤 1**：实现 Predicate 类

```java
@Slf4j
@Component
public class CheckNewFeaturePredicate implements Predicate<RepayBizFlowContext> {
    @Override
    public boolean test(RepayBizFlowContext context) {
        // 校验逻辑，返回 true 表示通过
    }
}
```

**步骤 2**：在 BizFlow 中注册节点

通过 `repayfront_bizflow_bizKey_conf` 配置项将新 Predicate 注册到对应的校验流程中。

**步骤 3**：校验节点放置到正确的包

| 场景 | 包路径 |
|------|--------|
| 通用校验 | `service/predicates/check/` |
| 状态校验 | `service/predicates/status/` |
| 单笔还款 | `service/predicates/single/` |
| 多笔还款 | `service/predicates/multi/` |
| 结清还款 | `service/predicates/clear/` |

### 新增数据表

> 新增表时必须同步创建以下文件：

| 步骤 | 文件 | 位置 |
|------|------|------|
| 1 | DDL 脚本 | `sql/` 目录 |
| 2 | MyBatis Generator 配置 | `repayfront-util/mybatisGenerator/generatorConfig.xml` 添加 `<table>` |
| 3 | 运行生成器 | `./generator.sh` 生成 `T{TableName}` 实体和 Mapper |
| 4 | Repository 接口 | `repayfront-util/repository/{domain}/I{Domain}Repository.java` |
| 5 | Repository 实现 | `repayfront-util/repository/{domain}/impl/{Domain}RepositoryImpl.java` |
| 6 | DAO 类 | `repayfront-util/repository/{domain}/service/{Domain}Dao.java` |

### 新增外部系统调用

| 步骤 | 说明 | 位置 |
|------|------|------|
| 1 | 引入 Feign SDK 依赖 | `repayfront-util/pom.xml` 或 `repayfront-service/pom.xml` |
| 2 | 创建 Delegator（薄封装） | `repayfront-util/client/delegate/` |
| 3 | 创建 ServiceClient（业务封装） | `repayfront-service/client/` |

---

## 注解规范

### Spring 注解约定

- Controller：`@RestController`
- Service：`@Service`
- Repository：`@Component`（Repository 实现类）
- 依赖注入：`@Autowired` 字段注入
- 配置：`@AppConf` + `@ConfElement`（动态配置）、`@Value`（静态配置）

### Lombok 约定

> 通用 Lombok 规范见 [编码规范](standards/coding.md)。以下为本系统的 Lombok 约定。

```java
// DO: 枚举类使用 @Getter + @AllArgsConstructor
@Getter
@AllArgsConstructor
public enum PreAuditPolicyStatus {
    ONLINE("ONLINE", "上线"),
    OFFLINE("OFFLINE", "下线");
    private final String code;
    private final String description;
}

// DON'T: 枚举类使用 @Data
@Data  // ❌ 枚举不应使用 @Data
public enum PreAuditPolicyStatus { ... }
```

---

## 常见问题

### 问题 1：分布式锁场景

**场景**：还款审核提交、策略变更、白名单更新
**实现**：通过 `IPaymentDistributedLock` + `DistributedLockKeyCode` 枚举
**注意**：策略变更使用全局锁（lockValue="none"），审核提交使用 bizSerial 粒度锁

### 问题 2：乐观锁冲突

**现象**：数据库 DML 无影响行（ErrorRspCode 20000/20106）
**原因**：audit_policy / biz_map 的 edition 字段并发更新冲突
**处理**：重新获取最新数据后重试操作

### 问题 3：BizMap status 兼容性

**现象**：历史数据 status=NULL
**处理**：查询时需考虑 NULL 和 ACTIVE 两种情况，均视为有效白名单

---

## 测试策略

### 框架

- JUnit 4 + Mockito + PowerMock

### 测试模式

- **基类**：`BaseMockTest`（位于 `repayfront-service/src/test/java/`）
- **Mock 注入**：使用 `@Mock` + `@InjectMocks`
- **静态方法 Mock**：使用 PowerMock 的 `@RunWith(PowerMockRunner.class)` + `@PrepareForTest`
- **数据库测试**：使用内嵌 H2 数据库 + `schema.sql`（位于 `repayfront-service/src/test/resources/`）

---

## 代码风格

> 通用代码风格见 [编码规范](standards/coding.md)。以下为本系统的补充约定。

| 项 | 规范 |
|------|------|
| 缩进 | 4 空格 |
| 大括号 | 同行 |
| 注释语言 | 中文 |
| 日志注解 | `@Slf4j`（禁止自定义 Logger 包装） |
| 接口-实现命名 | 接口 `I{Name}`，实现 `{Name}Impl` |
| 数据库实体前缀 | `T`（如 `TAuditRecord`） |

---

## 相关文档

- [系统结构](structure.md) - 包结构、分层设计
- [技术架构](technical-architecture.md) - 技术选型
- [参考案例](reference-cases.md) - 完整业务场景示例