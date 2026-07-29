# 通用编码规范

> 适用范围：所有模块（长亮层 + 业务层），覆盖 Lombok、MapStruct、日志、事务、空值处理等通用约定

## 1. Lombok 规范

### 1.1 POJO 类（BO / DO / Req / Resp / Context）

**标准注解组合：** `@Getter @Setter @ToString @Accessors(chain = true)`

```java
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class XxxBO {
    private String field1;
    private Integer field2;
}
```

**禁止使用 `@Data`。** 原因：
- `@Data` 隐式生成 `equals()` / `hashCode()`，对 JPA 实体和继承体系（如 `BaseDO`）会产生错误行为
- `@Data` 隐式生成 `@RequiredArgsConstructor`，可能与 MapStruct 冲突
- 项目已有 175+ 文件统一使用 `@Getter @Setter`，保持一致性

**禁止使用 `@Builder`。** 原因：
- `@Accessors(chain = true)` 已提供链式赋值能力，功能等价
- `@Builder` 与 MapStruct 的 `disableBuilder = true` 配置冲突

### 1.2 枚举类

**标准注解组合：** `@Getter @AllArgsConstructor`

```java
@Getter
@AllArgsConstructor
public enum LoanStatus {
    N(false, false),
    O(true, false),
    S(false, true);

    private final boolean isOverDue;
    private final boolean isEnd;
}
```

### 1.3 日志

**新代码统一使用 `@Slf4j`**，不再手写 `LoggerFactory.getLogger()`。

```java
// 正确
@Slf4j
@Component
public class XxxProcessor extends BaseXxxProcessor<XxxContext> {
    // 直接使用 log.info() / log.error()
}

// 禁止（仅存量代码保留）
private final Logger logger = LoggerFactory.getLogger(getClass());
```

### 1.4 构造器注解

- 需要无参 + 全参时：`@NoArgsConstructor @AllArgsConstructor`，常见于分页 Resp、Function BO
- 仅需无参时：`@NoArgsConstructor`
- 不要单独使用 `@RequiredArgsConstructor`（项目中无此惯例）

## 2. MapStruct 规范

### 2.1 接口定义与实例化

**统一使用 `INSTANCE` 静态常量模式**，不使用 Spring 注入。

```java
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface XxxMapper {

    XxxMapper INSTANCE = Mappers.getMapper(XxxMapper.class);

    // 转换方法...
}
```

**`@Mapper` 四个标准配置项必须完整声明：**

| 配置项 | 值 | 作用 |
|--------|-----|------|
| `builder` | `@Builder(disableBuilder = true)` | 禁用 Builder 检测，配合 `@Accessors(chain = true)` |
| `mappingInheritanceStrategy` | `AUTO_INHERIT_ALL_FROM_CONFIG` | 自动继承父接口映射配置 |
| `nullValuePropertyMappingStrategy` | `IGNORE` | null 值不覆盖目标字段 |
| `uses` | `DateMapper.class` | 共享 Date / LocalDate / LocalDateTime 转换 |

### 2.2 命名规则

| 所在模块 | 接口命名 | 用途 |
|----------|----------|------|
| `loancore-component/mapper/` | `{业务域}Mapper` | Req/Resp 与 BO 之间的转换 |
| `loancore-dal/dao/impl/zhx/convert/` | `{实体}Convert` | PO 与 DO 之间的转换 |
| `cls-base/facility/` | `{场景}Mapping` | 数据修复/归档映射 |

**转换方法命名：** `convert{目标类型}` 或 `copy`（同类型深拷贝）

```java
// Req → BO
LoanBO convertLendTrialContext(LendTrialReq req);

// PO → DO
LoanDO convertLoan(ClsLoanPo clsLoanPo);

// 同类型深拷贝
RepayBO copy(RepayBO repayBO);
```

### 2.3 常用映射模式

**字段重映射：**

```java
@Mappings({
    @Mapping(target = "exBizOrderId", source = "req.reqSerial"),
    @Mapping(target = "withdrawAmt", source = "req.loanPrincipal"),
})
LoanBO convertLendTrialContext(LendTrialReq req);
```

**就地更新（merge 模式）：** 使用 `@MappingTarget`，null 值不覆盖（由 `IGNORE` 策略保证）

```java
@Mappings({
    @Mapping(target = "id", ignore = true),
    @Mapping(target = "billNo", ignore = true),
})
void mergeLoanPO(ClsLoanPo source, @MappingTarget ClsLoanPo target);
```

**白名单映射：** 使用 `@BeanMapping(ignoreByDefault = true)`，仅映射显式声明的字段

```java
@BeanMapping(ignoreByDefault = true)
@Mappings({
    @Mapping(target = "trial", constant = "Y"),
    @Mapping(target = "repaySerialNo", source = "repaySerialNo"),
})
RepayBO convertRepay(RepayTrialReq req);
```

**自定义类型转换：** 使用 `@Named` + `qualifiedByName`

```java
@Named("convertIndicator")
default Indicator convertIndicator(String indicator) {
    return Indicator.valueFrom(indicator);
}

@Mapping(target = "jointLoan", source = "req.withdraw.jointLoan",
         qualifiedByName = "convertIndicator")
LoanBO convertContext(LendIncomeReq req);
```

## 3. 事务规范

### 3.1 @Transactional 必须声明 rollbackFor

```java
// 正确
@Transactional(rollbackFor = Exception.class)
public void saveLoan(LoanSaveDTO loanSaveDTO) { ... }

// 禁止 — 裸 @Transactional 仅回滚 unchecked 异常，checked 异常会静默提交
@Transactional
public void saveLoan(LoanSaveDTO loanSaveDTO) { ... }
```

### 3.2 事务使用位置

| 层级 | 是否使用 | 说明 |
|------|----------|------|
| Repository 代理层 | 是 | 数据持久化入口，如 `LoanRepositoryProxy` |
| Processor 层 | 视情况 | 涉及多表写入的 Processor 需要加事务 |
| Service 层 | 否 | Service 只做编排，不直接操作数据 |
| Controller 层 | 否 | 禁止在 Controller 加事务 |

## 4. 空值处理规范

### 4.1 条件性操作 — Optional

对可能为 null 的对象做条件性操作时，使用 `Optional.ofNullable()`：

```java
// 正确 — 条件性保存
Optional.ofNullable(loanSaveDTO.getOrder())
    .ifPresent(order -> daoFactory.getDao(IOrderDao.class).save(order));

// 正确 — 安全转换
Optional.ofNullable(date).map(DateUtil::toLocalDate).orElse(null);
```

### 4.2 业务校验 — ExceptionUtils（业务层）

业务层参数校验统一使用 `ExceptionUtils`，不要手写 `if + throw`：

```java
// 正确
ExceptionUtils.checkArgumentWithExtraMsg(loan != null,
    ErrorResponseEnum.LEND_LOAN_NULL, loanSaveDTO.getExBizOrderId());

ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(termList),
    ErrorResponseEnum.LEND_TERM_NULL, "补充描述");

// 禁止
if (loan == null) {
    throw new IllegalArgumentException("loan is null");
}
```

### 4.3 安全默认值 — ObjectUtils

数值类字段取值时使用 `ObjectUtils.defaultIfNull()` 防止 NPE：

```java
// 正确
return ObjectUtils.defaultIfNull(value, BigDecimal.ZERO);
result += ObjectUtils.defaultIfNull(value, 0);

// 禁止 — 直接拆箱可能 NPE
result += value;
```

### 4.4 集合判空 — Apache Commons

```java
// 集合判空
if (CollectionUtils.isEmpty(list)) { ... }
if (CollectionUtils.isNotEmpty(list)) { ... }

// Map 判空
if (MapUtils.isEmpty(map)) { ... }

// 字符串判空
if (StringUtils.isBlank(str)) { ... }
if (StringUtils.isNotBlank(str)) { ... }
```

## 5. 快速参考

| 场景 | 正确做法 | 禁止做法 |
|------|----------|----------|
| POJO 注解 | `@Getter @Setter @ToString @Accessors(chain=true)` | `@Data`、`@Builder` |
| 枚举注解 | `@Getter @AllArgsConstructor` | `@Data` |
| 日志 | `@Slf4j` | `LoggerFactory.getLogger()` |
| MapStruct 实例化 | `INSTANCE = Mappers.getMapper()` | `@Autowired` 注入 |
| MapStruct null 策略 | `NullValuePropertyMappingStrategy.IGNORE` | 默认策略（会覆盖） |
| 事务 | `@Transactional(rollbackFor = Exception.class)` | 裸 `@Transactional` |
| 业务校验 | `ExceptionUtils.checkArgument()` | `if + throw new` |
| 数值默认值 | `ObjectUtils.defaultIfNull(val, 0)` | 直接拆箱 |
| 集合判空 | `CollectionUtils.isEmpty()` | `list == null \|\| list.size() == 0` |
