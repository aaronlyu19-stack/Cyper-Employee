# fundcore 参考案例

## 案例一：放款核心流程（多资方动态路由 + 网关回调）

详见 [current/放款核心流程.md](current/放款核心流程.md)

### 关键点

放款流程是本系统最完整体现"多资方动态路由"架构的案例：

**1. 请求路由**

```java
// FundCoreControllerAspect 自动处理（无需业务代码介入）
@Around("execution(* cn.caijiajia.fundcore.controller.BankAppController.*(..))")
public Object route(ProceedingJoinPoint pjp) {
    String bank = extractBank(pjp.getArgs());
    DbKeyThreadlocalStore.set(bank);  // 设置当前线程数据源
    return pjp.proceed();
}
```

**2. 前置校验链**

放款接口在调用资方之前需通过多个 Feign 服务完成校验（协议签约 → 额度验证 → 用户状态），任何校验失败立即返回错误。

**3. 异步回调模式**

放款结果通过 `FundGatewayCallback.receive()` 接收，而非同步返回。业务查询放款结果需调用 `queryTradeStatus` 接口。

---

## 案例二：还款入账流程（Factory 路由 + 幂等控制）

详见 [current/还款入账流程.md](current/还款入账流程.md)

### 关键点

**1. Factory 路由模式**

入账通知处理展示了标准的 Factory 路由实现：

```java
// 根据 bank 字段路由到不同的 IncomeNotifyService 实现
incomeNotifyServiceFactory.getService(request.getBank())
    .notify(request);
```

不同资方可以有完全独立的入账处理逻辑，默认实现兜底处理标准场景。

**2. 批量中断策略**

`/incomeNotifyList` 前置校验失败或单条处理异常时立即中断，**不保证部分成功**：

```java
// 前置校验失败即返回 FAIL
if (!preCheckIncomeNotifyService.preCheck(list)) {
    return IncomeNotifyResp.fail("前置校验失败");
}
// 逐条处理，任意异常中断
for (IncomeNotify notify : list) {
    try {
        processOne(notify);
    } catch (Exception e) {
        throw e;  // 中断处理
    }
}
```

**3. REFUND 类型分流**

入账类型为 `REFUND` 时走退货流程，区别于普通入账：

```java
if ("REFUND".equals(notify.getType())) {
    refundService.process(notify);
} else {
    standardIncomeProcess(notify);
}
```

---

## 案例三：还款试算（多级降级策略）

详见 [current/还款入账流程.md](current/还款入账流程.md) 和 [current/还款.md](current/还款.md)

### 关键点

`commonRepayTrial` 展示了本系统特有的**多级降级路由**模式：

```
1. benefit 分账（大地等特殊资方）
     ↓ 条件不满足时降级
2. 权益还款
     ↓ 条件不满足时降级
3. repayTrialServiceFactory 资方特定实现
```

这种模式避免了在主流程中堆叠 if-else，每一级降级条件由对应策略类内部判断，主流程保持简洁。

---

## 案例四：凭证流程（外部文件系统 + 状态追踪）

详见 [current/凭证流程.md](current/凭证流程.md)

### 关键点

凭证流程体现了本系统与外部文件系统（filegw）集成的标准模式：

1. 申请资方凭证 → 记录申请状态到 `cert_data_info`
2. 资方异步生成文件 → 通过 `receiveFileMoveNotify` 回调通知
3. 系统拉取文件 → 通过 `pullCertFile` 按日期批量拉取
4. 文件存储 → 通过 filegw-feignclient 上传到文件网关

**状态追踪**：每个凭证申请有独立的状态机，支持查询接口实时查看处理进度。

---

## 常见错误

| 错误 | 原因 | 正确做法 |
|------|------|---------|
| `NullPointerException` 在数据源路由时 | 未传 `bank` 字段 | 确保所有 Controller 接口请求中包含 `bank` 字段 |
| 重复入账 | 未做幂等校验 | 通过 `bizSerial` + trans_log 记录做幂等检查 |
| 跨租户数据串库 | ThreadLocal 未清理 | AOP 切面会在请求结束后清理，不要在异步线程中直接复用 ThreadLocal |
| Job 参数解析失败 | 格式错误（未加 `bank,` 前缀） | Job 参数必须以 `bank,` 开头 |
