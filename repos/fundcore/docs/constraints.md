# fundcore 约束

## 技术约束

### 必填字段约束

| 场景 | 约束 | 原因 |
|------|------|------|
| 所有 Controller 接口 | `bank` 字段必填 | AOP 切面按 `bank` 路由动态数据源，缺失则路由失败 |
| 所有 Job 参数 | 参数格式前缀 `bank,`（无其他参数时省略 `,`） | JobAspect 按前缀提取 bank 路由数据源 |
| 还款接口 | `bizSerial` 用于幂等 | 防止重复还款 |

### 数据源限制

- 系统支持 87+ 个并发数据源，每次请求通过 ThreadLocal 隔离数据源上下文
- 跨数据源（跨资方）操作**不支持分布式事务**，需业务层保证数据一致性
- 数据源路由键（bank）在请求生命周期内不能更改

### 批量处理约束

- `/incomeNotifyList` 遇到单条异常立即中断，**不保证部分成功**（前置校验失败或处理异常均中断）
- 空列表直接返回 SUCCESS，不执行任何处理

### 并发控制

- 核心还款流程通过分布式锁（Redisson）串行化，锁粒度为订单号（`stageOrderNo`）
- 锁超时时间由业务逻辑决定，锁失败时返回失败，不做等待重试

## 业务约束

### 还款试算优先级（commonRepayTrial）

```
benefit 分账（大地等特殊资方）
  ↓ 不满足
权益还款
  ↓ 不满足
repayTrialServiceFactory 路由到资方特定实现
```

### 放款前置校验

放款（`/lend`）需通过以下校验才能发起支付：
- 协议签约状态验证（contract-feignclient）
- 资方额度/配置验证（fundconfig-feignclient）
- 用户状态验证

### 对账状态

- `trans_log.recon_state`、`stage_order.recon_state`、`repay_plan.recon_state` 用于日终对账
- 对账差异记录到 `reconciliation_dif_log`，需人工或自动补单处理

### 债转约束

- `debt_transfer_label` 字段取值：NONE / TRANSFER_PRE / TRANSFER_OUT / TRANSFER_OUT_PAID / TRANSFER_IN / TRANSFER_IN_PAID
- 债转状态影响还款计划的分账处理逻辑

## 合规约束

### 敏感数据处理

- 证件号（`certificateNo`）、银行卡号（`cardNo`）在 `trans_log` 中明文存储，**不得通过日志打印**
- 用户姓名（`name`）同样存在 trans_log，日志输出需脱敏
- flowtrace-starter 提供请求链路追踪，追踪日志需遵守脱敏规则

### 幂等要求

- 放款/还款接口必须通过 `bizSerial` 保证幂等，相同 `bizSerial` 的请求必须返回相同结果
- `trans_log` 以 `trans_serial` 为主键，支持幂等查询

## 依赖约束

### 外部服务 SLA

| 依赖服务 | 超时要求 | 降级策略 |
|---------|---------|---------|
| payment-feignclient | 需在 Feign 配置中设置 | 返回 UNKNOWN，等待异步对账 |
| contract-feignclient | 标准 Feign 超时 | 放款失败，返回错误 |
| fundgw-feign | 异步回调模式 | 超时后等待网关回调 |
| esign-feignclient | 标准 Feign 超时 | 签名验证失败则拒绝放款 |

### 内部服务依赖

- fundcore 被 loancore、APP 端调用，需保持接口向后兼容
- fundwall 作为资金交易入口层，fundcore 通过 fundwall 转发到资方

## 变更约束

### 接口变更

- Controller 新增参数必须设置默认值或标记为可选，保持向后兼容
- `bank` 字段变更（如新增资方）需同步更新：动态数据源配置、Factory 路由注册

### 数据库变更

- 新增表需同步在所有租户 schema（87+）执行 DDL
- 禁止在 `trans_log`、`stage_order` 等核心表上做影响索引的大表变更（需评审）
- 表字段使用分（整数）而非元（小数）存储金额，避免浮点精度问题

### 新增资方

新增一家资方需完成以下变更：
1. `application.properties` 增加 datasource 配置
2. 创建对应 schema 并初始化表结构
3. 注册 Factory 路由实现（RepayTrialServiceFactory、IncomeNotifyServiceFactory 等）
4. 如有独立 MQ：新增对应 MQ XML 配置
5. Maven Profile 中添加租户（如需独立部署）
