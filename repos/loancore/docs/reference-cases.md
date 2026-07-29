# 参考案例

> **维度 2.8**：完整业务场景的调用链示例（含可运行代码）
>
> **本文档职责**：提供 loancore 典型业务场景的完整调用链和代码示例
>
> **不在本文档范围**：规范级 Do/Don't → `coding-baseline.md`；架构模式定义 → `technical-architecture.md`

---

## 典型实现案例

### 案例 1：放款入账（Processor 链模式）

**场景**：lendengine 调用 loancoreapi 发起放款入账

**调用链**：

```
LendController.lendIncome(LendIncomeReq)
  → LendService.lendIncome()
    → LendIncomeProcessor.process(LendIncomeContext)
      → doProcess(): 创建借据、生成期供、创建订单
```

**关键实现**：

```java
// Controller 层 - 统一 charset 声明
@PostMapping(value = "/lend/income", produces = "application/json;charset=UTF-8")
@ApiOperation(value = "放款入账")
public BaseResp<LendIncomeResp> lendIncome(@RequestBody @Valid LendIncomeReq req) {
    return BaseResp.success(lendService.lendIncome(req));
}

// Service 层 - MapStruct 转换 + 处理器调用
public LendIncomeResp lendIncome(LendIncomeReq req) {
    LendIncomeContext context = LendMapper.INSTANCE.convertLendIncomeContext(req);
    lendIncomeProcessor.process(context);
    return LendMapper.INSTANCE.convertLendIncomeResp(context);
}

// Processor 层 - 事务在此声明
@Override
@Transactional(rollbackFor = Exception.class)
protected void doProcess(LendIncomeContext context) {
    LoanDO loanDO = LendMapper.INSTANCE.convertLoan(context);
    loanManager.save(loanDO);
    termManager.saveAll(context.getTermDOList());
    orderManager.save(context.getOrderDO());
}
```

**关键点**：
- Controller 只做参数校验（`@Valid`）和转发
- MapStruct 负责 Req → Context → Resp 转换
- `@Transactional` 仅在 Processor 层声明
- Manager 负责持久化编排

---

### 案例 2：分布式锁 + 异常守卫

**场景**：还款锁单，防止同一借据并发还款

**实现**：

```java
@DistLock(lockKeyPreFix = "REPAY_APPLY_", lockKey = "#req.billNo")
@ExceptionHandler(errorResponse = ErrorResponseEnum.REPAY_APPLY_ERROR)
public RepayApplyResp repayApply(RepayApplyReq req) {
    // 1. 校验借据状态
    LoanDO loan = loanManager.findLoan(req.getBillNo());
    ExceptionUtils.checkNotNull(loan, ErrorResponseEnum.LOAN_NOT_FOUND, req.getBillNo());
    ExceptionUtils.checkArgument(
        loan.getLoanStatus().canRepayStatus(),
        ErrorResponseEnum.LOAN_STATUS_NOT_ALLOW_REPAY
    );
    
    // 2. 执行还款锁单
    repayApplyProcessor.process(context);
    return result;
}
```

**关键点**：
- `@DistLock` 通过 SpEL 表达式动态生成锁 key
- `@ExceptionHandler` 捕获 `LoanBizException` 并重映射错误码
- `ExceptionUtils.checkXxx()` 统一校验，禁止 `if/throw`

---

### 案例 3：JPA + MyBatis 双模式数据访问

**场景**：同一张表通过 JPA 和 MyBatis 分别访问

**DAO 接口**（统一抽象）：

```java
public interface ILoanDao {
    LoanDO findById(Long id);
    LoanDO findByBillNo(String billNo);
    void save(LoanDO loanDO);
    List<LoanDO> findByUid(String uid);
}
```

**JPA 实现**（DDD 模型 CRUD）：

```java
// Entity
@Entity
@Table(name = "cls_loan")
@DynamicInsert @DynamicUpdate
public class ClsLoanEntity extends BaseEntity { ... }

// Repository
public interface LoanRepository extends BaseRepository<ClsLoanEntity, Long> {
    @Query("SELECT l FROM ClsLoanEntity l WHERE l.billNo = :billNo")
    ClsLoanEntity findByBillNo(@Param("billNo") String billNo);
}

// DaoImpl - 使用 DAL 层 Mapper 转换
@Component
public class LoanDaoImpl implements ILoanDao {
    @Autowired
    private LoanRepository loanRepository;
    
    @Override
    public LoanDO findByBillNo(String billNo) {
        ClsLoanEntity entity = loanRepository.findByBillNo(billNo);
        return LoanMapper.INSTANCE.convertToDO(entity);
    }
}
```

**MyBatis 实现**（复杂查询）：

```java
// Mapper
@Mapper
public interface ZHXLoanMapper extends BaseMapper<LoanPo> {
    List<LoanPo> selectByCondition(@Param("query") LoanQuery query);
}
```

**关键点**：
- DAO 接口隔离上层对 ORM 实现的感知
- JPA 用于标准 CRUD，MyBatis 用于复杂条件查询
- DO ↔ Entity 转换由 DAL 层 MapStruct Mapper 完成

---

### 案例 4：旧架构 DDD 调用路径

**场景**：旧 loancore 服务的 ControllerHandler 分发模式

**调用链**：

```
SetupWithdrawContoller.tfdSetupWithdraw(String jsonStr)
  → ControllerHandler.handle(jsonStr, xxx.class)
    → Facility 层（应用服务）
      → Definition 层接口
        → Infrastructure 层 JPA 实现
```

**特征**：
- Controller 在 `cn.sunline` 根包下平铺，无 `controller` 子包
- 方法名使用三字母前缀：`tfd`（借方交易）、`tfc`（贷方交易）、`tnq`（查询）
- 入参为 JSON 字符串，由 ControllerHandler 统一反序列化
- 旧代码 Logger 显式声明 `LoggerFactory.getLogger(getClass())`

---

## 最佳实践

### 1. 异常处理 —— ExceptionUtils 守卫模式

```java
// 推荐：统一使用 ExceptionUtils
ExceptionUtils.checkArgument(loan != null, ErrorResponseEnum.LOAN_NOT_FOUND);
ExceptionUtils.checkArgument(loan.canRepay(), ErrorResponseEnum.LOAN_STATUS_INVALID);

// 禁止：直接 if/throw
if (loan == null) {
    throw new LoanBizException(ErrorResponseEnum.LOAN_NOT_FOUND);  // ❌
}
```

### 2. 数据对象转换 —— MapStruct 单例

```java
// 推荐：通过 INSTANCE 调用
LoanDO loanDO = LendMapper.INSTANCE.convertLoan(context);

// 禁止：手动 new 或 BeanUtils.copyProperties
LoanDO loanDO = new LoanDO();
BeanUtils.copyProperties(context, loanDO);  // ❌
```

### 3. 事务边界 —— Processor 层声明

```java
// 推荐：Processor.doProcess() 标注事务
@Override
@Transactional(rollbackFor = Exception.class)
protected void doProcess(Context context) { ... }

// 禁止：Service 或 Manager 层标注事务
@Service
public class LendService {
    @Transactional  // ❌ 不在此层声明
    public void lendIncome() { ... }
}
```

### 4. Lombok 数据类 —— 显式注解组合

```java
// 推荐：显式 @Getter + @Setter + @ToString
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LoanDO { ... }

// 不推荐：@Data（隐含 equals/hashCode 可能导致问题）
@Data  // ❌
public class LoanDO { ... }
```

---

## 常见问题

### 问题 1：分布式锁超时

**现象**：`DISTRIBUTED_LOCK_TIMEOUT`（错误码 100007）

**原因**：组件层 `@DistLock` 等待时间 15s，DDD 层仅 3s。高并发下容易超时。

**处理**：
- 确认锁粒度是否合理（避免锁整个用户，应锁到借据级别）
- 检查持有锁的操作是否耗时过长

### 问题 2：JPA 乐观锁冲突

**现象**：`OptimisticLockException` / `StaleObjectStateException`

**原因**：并发更新同一实体，`jpa_version` 不匹配

**处理**：
- 检查是否有并发的还款/日切操作在修改同一借据
- 业务上通过 `@DistLock` 前置防护

### 问题 3：旧新架构 Controller 冲突

**现象**：相同路径在旧 loancore 和新 loancoreapi 中都有定义

**处理**：
- 旧接口路径使用三字母前缀（`/tfd*`, `/tfc*`）
- 新接口使用 RESTful 风格（`/lend/income`, `/repay/income`）
- 部署在不同服务（loancore vs xdloancore），通过服务名区分

---

## 相关文档

- [编码基线](coding-baseline.md) - 代码规范
- [技术架构](technical-architecture.md) - 架构模式
- [业务模型](business-model.md) - 状态机、业务流程
