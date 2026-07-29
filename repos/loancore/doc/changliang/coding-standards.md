# 长亮框架层编码规范

> 适用范围：cls-base、cls-param、cls-own 模块，事务码前缀 TFD/TFC/TFB/TFM/TNM/TNQ/TNP 等业务模块（cn.sunline 包）

## 1. 包结构

```
cn.sunline                          # Controller 层（loancore 模块）
cn.sunline.cls.base.service         # 基础 Filter 实现（cls-base）
cn.sunline.cls.own.service          # 定制 Filter 实现（cls-own）
cn.sunline.cls.base.service.api     # Req/Resp 协议定义
cn.sunline.cls.base.facility        # 基础设施（config/context/query）
cn.sunline.cls.infrastructure       # 领域模型（shared/model）
```

## 2. Controller 层规范

**所在模块：** `loancore/src/main/java/cn/sunline/`

**核心模式：** Controller 不包含业务逻辑，仅做请求转发，通过 `ControllerHandler` 统一路由到 RPC Filter 链。

**命名规则：**
- 类名：以事务码或业务动作命名，如 `WithdrawContoller`、`RepayController`、`AccountController`
- 常量：`private final static String` 定义 serviceId，值为事务码名（如 `"tfdWithdraw"`、`"tfcRepay"`）
- 方法名：与 serviceId 一致（如 `tfdWithdraw()`、`tfdSetupWithdraw()`）

**代码模板：**

```java
@Api(value = "业务描述")
@RestController
public class XxxController {

    private final static String SERVICE_ID = "tfdXxx";

    @Autowired
    private ControllerHandler controllerHandler;

    @ApiOperation(value = "接口描述")
    @PostMapping(value = "/tfdXxx", produces = "application/json;charset=UTF-8")
    public TFDXxxResp tfdXxx(@RequestBody TFDXxxReq req) {
        return controllerHandler.handler(SERVICE_ID, req, TFDXxxResp.class);
    }
}
```

**关键约束：**
- Controller 方法体内**禁止**写业务逻辑，只调用 `controllerHandler.handler()`
- 不使用 `@Valid` 校验（参数校验在 Filter 链的 Check 阶段完成）
- URL 路径直接使用事务码名（如 `/tfdWithdraw`），不做 RESTful 风格拆分
- 继承 `ControllerHandler` 的变体（如 `AccountingController extends ControllerHandler`）可直接调用 `super.handler()`

## 3. ControllerHandler 路由机制

**文件：** `loancore/src/main/java/cn/sunline/ControllerHandler.java`

**职责：** 统一接收 Controller 请求，通过 `RPCHandler` 路由到对应的 Filter 链执行。

**异常转换规则：**
- `ProcessException` 错误码为 `E_001` 或 `E_010` → `CjjClientException(400)`（客户端错误）
- 其他 `ProcessException` → `CjjServerException(500)`（服务端错误）
- 未知 `Exception` → `CjjServerException(500, "处理异常")`

## 4. Filter 链规范

**核心基类：** `AbstractProcessFilter<ClsTxnContext<Req, Resp>>`

**Filter 命名规则：** `{事务码}{职责}Filter`，职责后缀含义：
- `LoadCheckFilter` — 参数加载与校验
- `IdeFilter` — 幂等校验
- `ProFilter` / `ProcBizFilter` — 核心业务处理
- `ProcPayFilter` — 支付处理
- `CheckFilter` — 前置校验

**目录结构：** 按事务码分包

```
cls-base/cls-base-service/src/main/java/cn/sunline/cls/base/service/
└── tfd/withdraw/
    ├── TFDWithdrawLoadCheckFilter.java
    ├── TFDWithdrawProcBizFilter.java
    └── TFDWithdrawProcPayFilter.java
```

**Filter 代码模板：**

```java
public class TFDXxxCheckFilter extends AbstractProcessFilter<ClsTxnContext<TFDXxxReq, TFDXxxResp>> {

    @Autowired
    private XxxService xxxService;

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    public ExecuteStatus process(ClsTxnContext<TFDXxxReq, TFDXxxResp> context) {
        TFDXxxReq req = context.getReqInfo();
        LoanInfo info = context.getLoanInfo();

        // 业务逻辑...

        return ExecuteStatus.CONTINUE;  // 继续执行下一个 Filter
        // 或 ExecuteStatus.STOP;       // 终止 Filter 链
    }
}
```

**关键约束：**
- Filter 不加 `@Component` 注解（由框架 XML 配置装配）
- 通过 `context.getReqInfo()` 获取请求，`context.getLoanInfo()` 获取贷款上下文
- 返回 `ExecuteStatus.CONTINUE` 继续链路，`ExecuteStatus.STOP` 终止链路
- 校验失败使用 `RespCode.E_xxx.exception("message")` 抛出，不使用 throw new

## 5. 异常处理规范

- Filter 内校验失败：`RespCode.E_001.exception("参数错误描述")`
- 业务拒绝（如锁定码拒绝）：`RespCode.E_010.exception("拒绝原因")`
- 系统异常：`RespCode.E_999.exception("异常描述")`
- 非终止性校验失败：通过 `WithdrawRespCode.WDCS_xxx.putResp(context.getRespInfo(), msg)` 写入响应后 `return ExecuteStatus.STOP`

## 6. Req/Resp 协议规范

**命名规则：** `{事务码}Req` / `{事务码}Resp`
- 示例：`TFDWithdrawReq`、`TFDWithdrawResp`、`RepayIncomeV2Req`

**所在包：** `cn.sunline.cls.base.service.api.{事务码前缀小写}.proto`
- 示例：`cn.sunline.cls.base.service.api.tfd.proto.TFDWithdrawReq`

**V2 版本：** 新版本协议在包路径中加 `v2` 子包
- 示例：`cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2.RepayIncomeV2Req`

## 7. 与标准层的边界

| 关注点 | 长亮层 | 标准层 |
|--------|--------|--------|
| 入口 | `ControllerHandler` → RPC Filter 链 | Controller → Service → ProcessorChain |
| 业务逻辑载体 | `AbstractProcessFilter` | `BaseLendProcessor` 等 Processor |
| 上下文传递 | `ClsTxnContext<Req, Resp>` + `LoanInfo` | 自定义 Context（如 `LendIncomeContext`） |
| 异常抛出 | `RespCode.E_xxx.exception()` | `ExceptionUtils.newArgumentException()` |
| 参数校验 | Filter 内手动校验 | `@Valid` + Controller 层校验 |
| 组件注册 | XML 配置（无 `@Component`） | `@Component` 注解 |
