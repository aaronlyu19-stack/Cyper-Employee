# 编码基线

> **维度 2.7**：命名规范、Do/Don't、扩展机制、测试策略
>
> **本文档职责**：描述"代码怎么写"——仅记录 loancore 特有的编码规范，通用规则引用部门规范
>
> **不在本文档范围**：完整业务案例 → `reference-cases.md`；分层职责定义 → `technical-architecture.md`

---

## 命名规范

> 通用命名规范（包名、类名、方法名、变量名、常量命名）见 [编码规范](standards/coding.md)。以下仅列出 loancore 特有的命名约定。

### 类命名

| 后缀 | 角色 | 示例 |
|------|------|------|
| `*Controller` | REST 入口 | `LoanController`, `RepayController` |
| `*Service` | 业务编排 | `LendService`, `RepayService` |
| `*Manager` | 领域状态与持久化编排 | `LoanManager`, `TermManager`, `LedgerManager` |
| `*Processor` | 责任链处理单元 | `LendIncomeProcessor`, `RepayApplyProcessor` |
| `*Job` | 定时任务 | `LoanRechargeJob`, `SyncLoanCodeJob` |
| `*Gateway` / `*GatewayProxy` | 外部系统适配器 | `ParameterGatewayProxy` |
| `*Aspect` | AOP 切面 | `DistributedLockAspect`, `ExceptionHandlerAspect` |

### 数据对象命名

| 后缀 | 用途 | 位置 |
|------|------|------|
| `*BO` | 内部业务对象（处理器链传递） | `loancore-component` |
| `*DO` | 数据对象（DAO 层出入） | `loancore-dal` |
| `*Entity` | JPA 实体 | `loancore-dal/standard/entity` |
| `*Po` | MyBatis PO | `loancore-dal/zhx/po` |
| `*Req` / `*Resp` | API 请求/响应 | `loancore-common` |
| `*DTO` | 跨模块/MQ 传输对象 | `loancore-common` |
| `*Context` | 处理器链可变上下文 | `loancore-component` |
| `IXxxDao` / `XxxDaoImpl` | DAO 接口/实现（`I` 前缀） | `loancore-dal` |

### 方法命名

| 前缀 | 用途 | 示例 |
|------|------|------|
| `find*` | 读操作 | `findLoan()`, `findLoanList()` |
| `save*` / `saveAll*` | 写操作 | `save()`, `saveAll()` |
| `convert*` | MapStruct 转换 | `convertLoan()`, `convertLendIncomeContext()` |
| `check*` | 校验辅助 | `checkArgument()`, `checkNotNull()` |
| `doProcess()` | 处理器核心逻辑（protected abstract） | 各 Processor 子类 |

### 变量命名

- camelCase，集合变量用复数：`termDOList`, `loanList`
- 参数与类型语义匹配：`req`, `loanBO`, `context`
- Boolean 用 `is` 前缀：`isContrast`

---

## 异常处理

> 通用异常处理规范见 [编码规范](standards/coding.md)。以下为 loancore 特有的异常体系。

### 统一异常体系

```
LoanBizException extends CjjException
├── errorCode (int)    ← ErrorResponseEnum 中定义
└── errorMsg (String)  ← 支持 %s 占位符
```

### ErrorResponseEnum 错误码分段

| 段 | 范围 | 领域 |
|------|------|------|
| 0 | 0 | SUCCESS |
| 系统/通用 | 100000-100xxx | 分布式锁超时、参数校验等 |
| 借款 | 200xxx | 放款相关 |
| 记账码 | 300xxx | 会计核算 |
| 账户 | 400xxx | 开户/账户管理 |
| 借据/订单 | 500xxx | 借据校验 |
| 还款 | 600xxx | 还款相关 |
| 日切 | 700xxx | 批量日切 |
| 打标 | 800xxx | 资产打标 |
| 文件入账 | 900xx | 文件处理 |

### 异常抛出规范

**禁止** 使用 `if/throw` 直接抛出，**必须** 使用 `ExceptionUtils` 工具方法：

```java
// 条件校验
ExceptionUtils.checkArgument(condition, ErrorResponseEnum.SOME_ERROR);
ExceptionUtils.checkNotNull(obj, ErrorResponseEnum.SOME_ERROR, "msg");
ExceptionUtils.checkNotEmpty(collection, ErrorResponseEnum.SOME_ERROR);

// 带占位符
ExceptionUtils.checkArgumentWithExtraMsg(condition, ErrorResponseEnum.LEND_LOAN_NULL, billNo);

// 直接失败
ExceptionUtils.fail(ErrorResponseEnum.SOME_ERROR);
ExceptionUtils.failWithExtraMsg(ErrorResponseEnum.SOME_ERROR, extraMsg);
```

---

## 日志规范

> 通用日志规范见 [编码规范](standards/coding.md)。以下为 loancore 特有的日志约定。

### 新代码（cn.caijiajia.loancore）

使用 Lombok `@Slf4j`，参数化占位符 `{}`：

```java
@Slf4j
@Component
public class LedgerManager {
    public void save() {
        log.info("逾期结转数据保存完成");
        log.info("出账处理完成，出账分期数：{}", count);
        log.error("业务异常：", e);
    }
}
```

### 旧代码（cn.sunline）

显式声明 Logger：

```java
private final Logger logger = LoggerFactory.getLogger(getClass());
```

**规范**：info 日志使用 `{}` 参数化，禁止字符串拼接；error 日志必须携带异常对象。

---

## 事务控制

- `@Transactional(rollbackFor = Exception.class)` 仅在 **Processor.doProcess()** 级别声明
- Service 和 Manager 层**不声明事务**
- 乐观锁通过 JPA `@Version`（`jpaVersion` 字段）实现，冲突时抛 `OptimisticLockException`

---

## MapStruct 用法

> 通用 MapStruct 规范见 [编码规范](standards/coding.md)。以下为 loancore 特有的 MapStruct 约定。

### 标准 Mapper 声明

```java
@Mapper(
    builder = @Builder(disableBuilder = true),
    mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
    uses = DateMapper.class
)
public interface LendMapper {
    LendMapper INSTANCE = Mappers.getMapper(LendMapper.class);
    // ...
}
```

### 使用方式

- 通过 `INSTANCE` 静态单例调用：`LendMapper.INSTANCE.convertXxx()`
- `@Named("convertXxx")` 用于自定义转换方法
- `@MappingTarget` 用于原地更新
- `expression = "java(...)"` 用于计算值

### 两层 Mapper

| 层 | 位置 | 转换方向 |
|------|------|---------|
| 业务层 | `loancore-component/mapper/` | Req/Resp ↔ BO |
| DAL 层 | `loancore-dal/dao/mapper/` | DO ↔ Entity |

---

## 注解规范

### 自定义注解

| 注解 | 用途 |
|------|------|
| `@DistLock(lockKeyPreFix, lockKey, waitTime, leaseTime)` | 分布式 Redis 锁，lockKey 支持 SpEL |
| `@ExceptionHandler(errorResponse)` | 方法级异常捕获重映射 |

### Spring 注解约定

- Controller：`@RestController`，路径标注在方法上（`@PostMapping` / `@GetMapping`）
- `@PostMapping` 固定携带 `produces = "application/json;charset=UTF-8"`
- Bean 注册优先使用 `@Component`（非 `@Service`）
- 依赖注入使用 `@Autowired` 字段注入
- Swagger：类级 `@Api(value = "...")` + 方法级 `@ApiOperation(value = "...")`

### Lombok 约定

> 通用 Lombok 规范见 [编码规范](standards/coding.md)。以下为 loancore 特有约定。

- 数据类：`@Getter + @Setter + @ToString`（不用 `@Data`）
- DO 类追加 `@Accessors(chain = true)` 支持链式设置
- 日志：`@Slf4j`
- 枚举：`@AllArgsConstructor + @Getter`

### JPA 实体约定

- 继承 `BaseEntity`（`@MappedSuperclass`）
- 标注 `@DynamicInsert`, `@DynamicUpdate`
- 生命周期回调：`@PrePersist`, `@PreUpdate`
- 乐观锁：`@Version` 标注 `jpaVersion` 字段

---

## 测试策略

### 框架

- JUnit 4 + Spring Boot Test + Mockito
- `@RunWith(SpringRunner.class)` + `@SpringBootTest`

### 组织结构

```
loancoreapi-test/src/test/java/cn/caijiajia/
├── xd/    # 消贷场景测试
│   ├── XdBaseTest.java        # 抽象基类
│   ├── XdLendIncomeTest.java
│   └── RepayApplyServiceTest.java
└── zhx/   # 租户X场景测试
    ├── ZhxRechargeBaseTest.java
    └── LendIncomeTest.java
```

### 测试模式

1. **抽象基类**：`XdBaseTest` 声明 `@SpringBootTest` + `@ActiveProfiles("local")`
2. **Mock 注入**：子类实现 `protected abstract void mock()` 设置 Mockito 桩
3. **测试数据**：JSON fixture 文件 + `DataFileUtil.readFile("repayapply/case1/loan.json", LoanDO.class)`
4. **数据清理**：`XdDaoTestExtService.clearLoanData()` + `initLoan()`
5. **用例命名**：`case1`, `case2`... 数字编号

---

## 代码风格

> 通用代码风格见 [编码规范](standards/coding.md)。以下为 loancore 特有约定。

| 项 | 规范 |
|------|------|
| 缩进 | 4 空格 |
| 大括号 | 同行 |
| 注释语言 | 中文（业务逻辑说明） |
| Javadoc 格式 | `<pre>描述</pre>` + `@author` + `@date` |
| 魔法数字 | 禁止，使用 `Constants.*` 或 `ErrorResponseEnum.*` |
| import | 允许同包通配符（`import cn.caijiajia.loancore.common.type.*`） |
| 代码检查工具 | 无（依赖 Code Review） |

---

## 相关文档

- [系统结构](structure.md) - 包结构、分层设计
- [技术架构](technical-architecture.md) - 技术选型
- [参考案例](reference-cases.md) - 代码示例
