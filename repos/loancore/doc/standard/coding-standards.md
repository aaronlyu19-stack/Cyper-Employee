# 业务层编码规范

> 适用范围：loancore-component、loancoreapi、loancore-dal 等业务模块（cn.caijiajia 包）

## 1. 包结构

```
cn.caijiajia.loancore.controller        # Controller 层（loancoreapi 模块）
cn.caijiajia.loancore.component.service  # Service 层（loancore-component）
cn.caijiajia.loancore.component.processor # Processor 链（loancore-component）
cn.caijiajia.loancore.component.manager  # Manager 层（loancore-component）
cn.caijiajia.loancore.component.bo       # 业务对象 BO（loancore-component）
cn.caijiajia.loancore.component.mapper   # 对象转换 Mapper（loancore-component）
cn.caijiajia.loancore.common.req         # 请求 DTO（loancore-common）
cn.caijiajia.loancore.common.resp        # 响应 DTO（loancore-common）
cn.caijiajia.loancore.common.type        # 枚举/常量（loancore-common）
cn.caijiajia.loancore.dal.dao            # DAO 层（loancore-dal）
cn.caijiajia.loancore.repository         # Repository 代理层（loancore-component）
```

## 2. Controller 层规范

**所在模块：** `loancoreapi/src/main/java/cn/caijiajia/loancore/controller/`

**核心模式：** Controller 负责参数校验和请求转换，业务逻辑委托给 Service 层。

**命名规则：**
- 类名：`{业务域}Controller`，如 `LendController`、`RepayController`、`AccountController`
- 方法名：`{动作}{子场景}`，如 `lendTrial()`、`repayApply()`、`repayIncome()`
- URL 路径：RESTful 风格 `/{业务域}/{动作}`，如 `/lend/trial`、`/repay/income`

**代码模板：**

```java
/**
 * <pre>
 * 业务描述
 * </pre>
 *
 * @author xxx
 * @date yyyy/MM/dd
 */
@Api(value = "业务域")
@RestController
public class XxxController {

    @Autowired
    private XxxService xxxService;

    /**
     * 接口描述
     *
     * @param req req
     * @return XxxResp
     */
    @ApiOperation(value = "接口描述")
    @PostMapping(value = "/xxx/action", produces = "application/json;charset=UTF-8")
    public XxxResp action(@Valid @RequestBody XxxReq req) {
        return xxxService.action(req);
    }
}
```

**关键约束：**
- 使用 `@Valid` 做参数校验（与长亮层不同）
- Controller 可包含轻量前置校验逻辑（如 `LendController.lendIncome()` 中的产品特殊校验）
- 复杂请求需通过 Mapper 转换为 BO 后传入 Service（如 `RepayMapper.INSTANCE.convertRepay(req)`）
- Javadoc 使用 `<pre>` 标签包裹类描述，标注 `@author` 和 `@date`

## 3. Service 层规范

**所在模块：** `loancore-component/src/main/java/cn/caijiajia/loancore/component/service/`

**核心模式：** Service 负责构建 Context、选择 ProcessorType、调用 ProcessorChain 执行。

**命名规则：**
- 类名：`{业务域}Service`，如 `LendService`、`RepayService`、`AccountService`
- 注解：`@Component`（非 `@Service`）

**代码模板：**

```java
@Component
public class XxxService {

    @Autowired
    private ProcessorChain processorChain;

    @DistLock(lockKeyPreFix = "loancore:xxx:", lockKey = "#req.uid")
    public XxxResp action(XxxReq req) {
        // 1. 请求转换为 BO
        final LoanBO loanBO = XxxMapper.INSTANCE.convertContext(req);
        // 2. 构建上下文
        XxxContext context = new XxxContext();
        context.setLoan(loanBO);
        // 3. 执行 Processor 链
        processorChain.doProcess(context, XxxProcessorType.getProcessorList());
        return context.getResult();
    }
}
```

**关键约束：**
- 使用 `@DistLock` 分布式锁防并发，lockKey 取业务唯一标识（uid/reqSerial）
- Service 内不写具体业务逻辑，只做：请求转换 → 构建上下文 → 调用 Processor 链
- 联合贷（jointLoan）场景需判断走不同的 ProcessorType 和 Context

## 4. Processor 链规范

**所在模块：** `loancore-component/src/main/java/cn/caijiajia/loancore/component/processor/`

**核心基类：** `BaseLendProcessor<T extends Context>`（各业务域有对应基类）

**命名规则：**
- Processor 类名：`{业务域}{职责}Processor`，如 `LendTrialRespProcessor`、`LendIncomeLoanCodeProcessor`
- ProcessorType 枚举：`{业务域}{场景}ProcessorType`，如 `LendIncomeProcessorType`、`LendTrialProcessorType`
- Context 类名：`{业务域}{场景}Context`，如 `LendIncomeContext`、`LendTrialContext`

**目录结构：** 按业务域分包

```
loancore-component/src/main/java/cn/caijiajia/loancore/component/processor/
└── lend/
    ├── BaseLendProcessor.java
    ├── LendTrialRespProcessor.java
    ├── LendIncomeLoanCodeProcessor.java
    └── context/
        ├── LendIncomeContext.java
        └── LendTrialContext.java
```

**Processor 代码模板：**

```java
@Component
public class XxxActionProcessor extends BaseXxxProcessor<XxxContext> {

    @Autowired
    private XxxManager xxxManager;

    @Override
    protected ExecuteStatus doProcess(XxxContext context) {
        final LoanBO loanBO = context.getLoan();
        // 业务逻辑...
        return ExecuteStatus.CONTINUE;  // 继续
        // 或 ExecuteStatus.STOP;       // 终止（通常用于最后一个 Resp 组装 Processor）
    }
}
```

**关键约束：**
- Processor 使用 `@Component` 注解注册（与长亮层 Filter 不同）
- 继承业务域基类（如 `BaseLendProcessor`），重写 `doProcess()` 方法
- 通过 Context 传递数据，不使用方法参数传递
- 最后一个 Processor 负责组装 Resp 并 `context.setResult()`，返回 `ExecuteStatus.STOP`
- ProcessorType 枚举定义 Processor 执行顺序

## 5. 异常处理规范

- 参数校验失败：`ExceptionUtils.newArgumentException("错误描述")`
- 带错误码校验：`ExceptionUtils.checkArgumentWithExtraMsg(condition, ErrorResponseEnum.XXX)`
- 条件断言：`ExceptionUtils.checkArgument(condition, ErrorResponseEnum.XXX, "补充描述")`
- 响应包装：`BaseResp.newSuccessResp(new XxxResp())`

## 6. Req/Resp DTO 规范

**命名规则：**
- 请求：`{业务域}{场景}Req`，如 `LendIncomeReq`、`RepayTrialReq`、`AccountOpenReq`
- 响应：`{业务域}{场景}Resp`，如 `LendIncomeResp`、`RepayTrialResp`、`AccountOpenResp`

**所在包：**
- 请求：`cn.caijiajia.loancore.common.req`
- 响应：`cn.caijiajia.loancore.common.resp`

## 7. 对象转换规范

**工具：** MapStruct（`XxxMapper.INSTANCE.convertXxx()`）

**命名规则：**
- Mapper 接口：`{业务域}Mapper`，如 `LendMapper`、`RepayMapper`
- 转换方法：`convert{目标类型}`，如 `convertLendTrialContext()`、`convertRepay()`

**使用位置：**
- Controller 层：Req → BO（如 `RepayMapper.INSTANCE.convertRepay(req)`）
- Service 层：Req → BO（如 `LendMapper.INSTANCE.convertLendIncomeContext(req)`）
- Processor 层内部不做 Req/BO 转换，直接操作 Context 中的 BO
