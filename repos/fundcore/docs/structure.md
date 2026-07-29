# fundcore 系统结构

## 模块划分

```
fundcore-parent
├── fundcore-common        # 共享工具类和通用 BO
├── fundcore-rpc           # RPC/Feign 接口定义（存根，实现较少）
├── fundcore-mybatis       # 数据访问层（MyBatis Mapper + Domain + 多数据源路由）
└── fundcore               # 主应用模块（业务逻辑 + REST API + 定时任务）
```

### 模块职责

| 模块 | 职责 | 关键内容 |
|------|------|---------|
| fundcore-common | 跨模块共享 | 公共 BO、工具类、常量 |
| fundcore-rpc | RPC 接口定义 | Feign 接口存根（目前实现较少） |
| fundcore-mybatis | 数据访问 | Domain 实体（37+）、Mapper 接口、Mapper XML、多数据源路由策略（FundcoreRoutingPolicy）、ThreadLocal 数据源存储（DbKeyThreadlocalStore） |
| fundcore | 业务核心 | Controller（14 个）、Service（按业务域分目录）、Job（定时任务）、BO（60+ 子目录）、Config（配置类）、Aspect（AOP 切面）、Feign 客户端 |

### 模块依赖关系

```mermaid
graph LR
    fundcore --> fundcore-mybatis
    fundcore --> fundcore-common
    fundcore --> fundcore-rpc
    fundcore-mybatis --> fundcore-common
```

## 主模块包结构（fundcore）

包根路径：`cn.caijiajia.fundcore`

| 包路径 | 说明 |
|--------|------|
| `annotation/` | 自定义注解 |
| `aspect/flowtrace/` | 流量追踪 AOP 切面 |
| `aspect/retry/` | 重试 AOP 切面 |
| `bo/` | 业务对象（60+ 子目录，按业务域划分） |
| `config/` | 银行/业务配置类（BankInfoConfigs、ClearingConfigs、RepayConfigs 等） |
| `configuration/` | Spring Bean 配置（Configs.java 主配置 34KB、异步线程池等） |
| `controller/` | REST 控制器（14 个） |
| `domain/` | JPA 实体（由 fundcore-mybatis 提供） |
| `enums/` | 枚举类型 |
| `events/` | Spring 事件处理 |
| `feign/` | Feign 客户端接口 |
| `job/` | 定时任务（贷后处理、回购、文件分析等） |
| `mapper/` | MyBatis Mapper 接口（由 fundcore-mybatis 提供） |
| `multidb/` | 动态数据源路由（AOP 切面） |
| `proxy/` | 代理模式实现 |
| `repository/` | Repository 模式实现 |
| `service/` | 业务逻辑服务层（按业务域分子目录） |
| `support/` | 支撑类（工具、适配器） |
| `util/` | 工具类（Redisson、字符串处理等） |

## 控制器（Controller）

| 控制器 | 职责 |
|--------|------|
| BankAppController | 主业务接口（放款、还款、入账、凭证、文件、二清、调额等） |
| CertIssueController | 资方凭证处理 |
| DepositController | 存款操作 |
| FocusLoanAppController | 小贷提审流程 |
| OperationsController | 运营接口 |
| PendingOrderController | 卡单查询（还款卡单、放款卡单） |
| ReconController | 资金对账 |
| SetResultController | 卡单/订单置失败操作 |
| TrustPlanController | 信托计划管理 |
| UltraOrderAppController | 超级订单接口 |
| WorkOrderController | 工单管理 |
| FundGatewayCallback | 网关回调（`/fundGwCallback`） |
| FileGwCallback | 文件网关回调（`/fileGwCallback`） |
| BankDebugController / BankEventFixController | 调试 / 修复工具（非生产） |

## Service 层主要业务域

| 业务域 | 路径前缀 | 说明 |
|--------|---------|------|
| 放款 | `service/standard/lend` | 放款申请、放款前校验 |
| 还款 | `service/standard/repay` | 还款试算、还款提交 |
| 入账 | `service/standard/notify` | 入账通知处理 |
| 授信 | `service/standard/credit` | 授信查询、调额 |
| 电签 | `service/standard/esign` | 电子签名校验 |
| 文件 | `service/standard/file` | 文件处理 |
| 凭证 | `service/standcert` | 凭证申请、查询 |
| 还款（入账后） | `service/repay` | 还款后处理 |
| 修复 | `service/repair` | 数据修复 |
| 工单 | `service/workorder` | 工单管理 |

## 多租户 Maven Profile

| Profile | context.name | 对应资方场景 |
|---------|-------------|-------------|
| fundcorea～f | fundcorea～f | 6 个银行租户 |
| fumin | fumin | 富民银行 |
| yillion | yillion | 亿联银行 |
