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
| Repository | 数据访问封装层（封装 Mapper） | `CustomerMainRepo`、`CardRepository` |
| Mapper | MyBatis 接口（主库） | `CustomerMainInfoMapper`、`CardMapper` |
| SlaveMapper | MyBatis 接口（从库） | `CustomerMainInfoSlaveMapper` |
| SlaveRepository | 从库数据访问封装 | `CustomerMainSlaveRepository` |
| Producer | MQ 消息生产者 | `CustomerProducer`、`CardProducer` |
| Consumer | MQ 消息消费者 | `CardConsumer` |
| PO | 持久化对象 | `CustomerMainInfoPO`、`CardPO` |
| BO | 业务对象（Service 内部） | `CustomerInfoBo`、`CardChangeBo` |
| VerifyItem | 校验项 | `CustomerStatusVerifyItem` |

### 数据对象命名（系统特有）

| 后缀 | 用途 | 位置 |
|------|------|------|
| PO | 持久化对象（对应数据库表） | `{module}/po/` |
| BO | 业务对象（Service 层内部传递） | `{module}/bo/` |
| Req | 请求 DTO（继承 `AbstractBaseReq`） | `customercenter-common/req/` |
| Resp | 响应 DTO | `customercenter-common/resp/` |
| VO | 值对象（视图层） | `customercenter-common/vo/` |
| Msg | MQ 消息体 | `customercenter-common/msg/` |

### 方法命名（系统特有）

| 前缀 | 用途 | 示例 |
|------|------|------|
| preCreate | 预创建（第一阶段） | `CustomerController.preCreate()` |
| create | 正式创建（第二阶段） | `CustomerController.create()` |
| dealPutCard | 绑卡处理 | `CardController.dealPutCard()` |
| executeWithLockAndRecordLog | 带锁+快照执行 | `CustomerSnapshotService.executeWithLockAndRecordLog()` |
| check/verify | 校验类方法 | `checkCloseCustomer()`、`CustomerVerify` |

---

## 异常处理

> 通用异常规范见 [编码规范](standards/coding.md)。以下为本系统的异常体系实现。

### 异常体系

```
BusinessException
├── errorCode    ← CodeEnum 中定义
└── errorMessage ← 错误信息
```

### 异常抛出规范（Do / Don't）

```java
// DO: 使用 ResponseUtil 返回错误
return ResponseUtil.fail(CodeEnum.ERROR_CODE);

// DO: 抛出业务异常时带上下文
throw new BusinessException(CodeEnum.CUSTOMER_NOT_FOUND, "uid=" + uid);

// DON'T: 返回 null 或空对象表示失败
return null;  // ❌
```

---

## 日志规范

> 通用日志规范见 [编码规范](standards/coding.md)。以下为本系统的日志约定。

```java
// DO: @Slf4j + 参数化占位符
@Slf4j
@Service
public class CustomerServiceImpl {
    log.info("客户创建完成, uid={}, customerNo={}", uid, customerNo);
    log.error("客户创建失败, uid={}", uid, e);  // error 必须带异常对象
}

// DON'T: 字符串拼接
log.info("客户创建完成, uid=" + uid);  // ❌

// DON'T: 输出敏感信息
log.info("证件号={}", certificateNo);  // ❌ 敏感信息禁止明文输出
```

---

## 事务控制

```java
// DO: Service 层声明事务，通过 Repository 操作数据
@Service
public class CustomerServiceImpl {
    @Transactional(rollbackFor = Exception.class)
    public void updateCustomerInfo(...) {
        customerMainRepo.update(po);
    }
}

// DON'T: 在 Controller 层声明事务
@RestController
public class CustomerController {
    @Transactional  // ❌
    public Response<?> create(...) { ... }
}

// DON'T: Service 层直接使用 Mapper
@Service
public class CustomerServiceImpl {
    @Autowired
    private CustomerMainInfoMapper mapper;  // ❌ 必须通过 Repository
}
```

**多数据源事务注意**：
- 主库事务：`transactionManager0`（primary）
- 分片库事务：`shardingTransaction-shardingDataSource1`
- 从库：已禁用事务（`transaction.enable=false`）
- 跨库操作无法保证事务一致性，需通过 MQ 保证最终一致性

---

## 对象转换

> 通用 MapStruct 规范见 [编码规范](standards/coding.md)。以下为本系统的转换约定。

```java
// DO: 使用 MapStruct 进行对象转换
XxxPO po = XxxConverter.INSTANCE.convert(req);

// DO: 使用 ResponseUtil 进行响应转换
return ResponseUtil.success(entity, TargetDto.class);  // ModelMapper 自动转换
return ResponseUtil.success(entityList, TargetDto.class);  // 列表转换

// DON'T: 手动 new + set
XxxPO po = new XxxPO();
po.setUid(req.getUid());  // ❌ 字段多时容易遗漏
po.setName(req.getName());
```

---

## 扩展机制

### 新增地址解析策略

**步骤 1**：实现 `ICustomerAddressParseType` 接口

```java
@Component
public class NewAddressParser extends AbstractCustomerAddressParser {
    @Override
    public Integer getParseType() {
        return NEW_PARSE_TYPE_CODE;  // 新增解析类型码
    }
    
    @Override
    protected CustomerAddressParsePO doParse(String uid, String value) {
        // 解析逻辑
    }
}
```

### 新增客户属性存取策略

**步骤 1**：在 `PropertyEnum` 中新增枚举值

```java
public enum PropertyEnum {
    EXISTING_PROPERTY,
    NEW_PROPERTY,  // ← 新增
    ;
}
```

**步骤 2**：实现 `ICustomerPropertyInfoService` 接口

```java
@Service
public class NewPropertyInfoServiceImpl implements ICustomerPropertyInfoService {
    @Override
    public PropertyEnum getPropertyType() {
        return PropertyEnum.NEW_PROPERTY;
    }
    // ...
}
```

### 新增注销校验器

实现 `CheckService` 接口，新增校验器会自动被 `CompletableFuture` 并发调用。

```java
@Service
public class NewCheckServiceImpl implements CheckService {
    @Override
    public CheckResult check(String uid) {
        // 校验逻辑
    }
}
```

### 新增数据表

> 新增表时必须同步创建以下文件：

| 步骤 | 文件 | 位置 |
|------|------|------|
| 1 | PO 类 | `{module}/po/` |
| 2 | Mapper 接口 | `{module}/mapper/` |
| 3 | Mapper XML | `resources/mapper/` |
| 4 | Repository 类 | `{module}/repository/` |

**如需从库查询**，额外创建：

| 步骤 | 文件 | 位置 |
|------|------|------|
| 5 | SlaveMapper | `{module}/slavemapper/` |
| 6 | SlaveRepository | `{module}/slaverepository/` |

---

## 注解规范

### 自定义注解

| 注解 | 用途 |
|------|------|
| `@AppConf` | 配置中心动态配置注入 |
| `@ApiMonitor` | 接口监控 |

### Spring 注解约定

- Controller：`@RestController`
- 请求 DTO 继承 `AbstractBaseReq`
- 依赖注入使用 `@Autowired` 字段注入（项目现有风格）
- 配置类使用 `@Configuration`

---

## 常见问题

### 问题 1：分布式锁冲突

**现象**：`LockUtil.createCustomerLock` 获取锁失败
**原因**：并发操作同一 uid 的客户数据
**处理**：确认锁粒度（uid 级），检查持有锁操作耗时，避免长事务

### 问题 2：分片表查询未命中

**现象**：号码服务查询返回空或报错
**原因**：查询条件未包含分片键 uid，导致全分片扫描或路由错误
**处理**：确保所有 `customer_contact_collection` 查询都带 uid 条件

### 问题 3：Service 直接调用 Mapper

**现象**：代码审查发现 Service 层直接注入 Mapper
**处理**：重构为通过 Repository 调用，Repository 封装 Mapper 提供语义化数据访问

---

## 测试策略

### 框架

- Mockito 4.3.0 + JUnit

### 测试模式

1. **抽象基类**：所有测试继承 `BaseMockTest`
2. **Mock 注入**：使用 Mockito 进行 mock
3. **测试数据**：JSON 文件统一管理，放在 `resources/mockData/` 目录
4. **工具方法**：
   - `toObject(path, Class<T>)` — JSON 转对象
   - `toList(path, Class<T>)` — JSON 转列表
   - `toMap(path, TypeReference<T>)` — JSON 转 Map

### 测试规范

```java
// DO: 继承 BaseMockTest，使用 JSON 文件
public class CustomerServiceTest extends BaseMockTest {
    @Test
    public void testCreate() {
        CustomerMainInfoPO po = toObject("mockData/customer/mainInfo.json", CustomerMainInfoPO.class);
        // ...
        assertNotNull(result);  // 必须有断言
    }
}

// DON'T: 测试类中定义魔法 mock 数据
CustomerMainInfoPO po = new CustomerMainInfoPO();
po.setUid("test-uid");  // ❌ 禁止硬编码 mock 数据
```

---

## 代码风格

> 通用代码风格见 [编码规范](standards/coding.md)。以下为本系统的补充约定。

| 项 | 规范 |
|------|------|
| 缩进 | 4 空格 |
| 大括号 | 同行 |
| 注释语言 | 中文 |
| 编码 | UTF-8 |
| 每行字符 | 不超过 120 |
| 返回值封装 | 统一使用 `ResponseUtil.success/fail` |
| 请求 DTO | 继承 `AbstractBaseReq` |
| 数据访问 | Service → Repository → Mapper（禁止跳层） |

---

## 相关文档

- [系统结构](structure.md) - 包结构、分层设计
- [技术架构](technical-architecture.md) - 技术选型
- [参考案例](reference-cases.md) - 完整业务场景示例
