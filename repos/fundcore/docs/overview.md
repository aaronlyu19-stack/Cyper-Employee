# fundcore 系统概览

## 基本信息

| 字段 | 内容 |
|------|------|
| 系统名称 | fundcore（资金核心） |
| 所属团队 | 信贷交易组 |
| 代码仓库 | http://gitlab.caijj.net/yanfayibu/server-docking/fundcore |
| 关联系统 | fundwall（资金交易门面）、fundconfig（资金配置） |

## 系统定位

fundcore 是信贷业务的**资金核心处理中枢**，负责连接信贷业务系统（loancore、APP）与各金融机构（资方），处理以下资金业务的全生命周期：

- 贷款发放（放款核心流程）
- 还款处理（还款试算、还款提交、还款入账）
- 凭证管理（结清证明申请与查询）
- 文件处理（文件转移、资方文件对账）
- 二清结算（Sparkling 还款计划同步）
- 授信调额（调价接口）
- 工单管理（运营工单）

系统以**多租户 + 多资方**架构为核心，通过动态数据源路由（bank 字段驱动），同一套代码支持 87+ 家资方的差异化业务逻辑。

## 核心能力

### 对外提供（Controller 层）

| 能力模块 | 主要接口 | 说明 |
|---------|---------|------|
| 放款核心 | BankAppController.lend() | 放款申请、交易状态查询 |
| 还款处理 | BankAppController.repay/repayTrial/preRepay | 单笔/预还款试算及提交 |
| 还款入账 | BankAppController.incomeNotify/incomeNotifyList | 接收资方入账回调通知 |
| 凭证流程 | CertIssueController、BankAppController | 结清证明申请、资方凭证获取 |
| 文件处理 | BankAppController.fileOperateSummary | 文件操作汇总 |
| 二清流程 | BankAppController.syncSparklingRepayPlan | 同步 Sparkling 还款计划 |
| 调额调价 | BankAppController.adjustCreditLimit | 信用额度调整 |
| 客户信息 | BankAppController.receiveCustomerInfoChange | 接收客户信息变更 |
| 资金运营 | PendingOrderController、SetResultController | 卡单查询、置失败操作 |
| 信托计划 | TrustPlanController | 信托资产查询 |
| 小贷提审 | FocusLoanAppController.submitCredit | 小贷授信提交 |
| 文件网关 | FileGwCallback.process | 文件网关回调 |

### 依赖的上游系统（Feign 调用）

| 系统 | FeignClient | 用途 |
|------|-------------|------|
| 支付服务 | payment-feignclient | 发起支付/代扣指令 |
| 合同服务 | contract-feignclient | 协议签约查询 |
| 电子签名 | esign-feignclient | 电子签名校验 |
| 贷款核心 | loancore-feignclient | 查询贷款信息 |
| 贷款服务 | loan-feignclient | 贷款订单联动 |
| 资金门面 | fundwall-feignclient | 资金交易入口 |
| 资金配置 | fundconfig-feignclient | 获取资方配置 |
| 银行卡 | card-feignclient | 银行卡信息查询 |
| 文件网关 | filegw-feignclient | 文件上传/下载 |
| 资金网关 | fundgw-feign | 资金网关回调 |
| 客户中心 | customercenter-feignclient | 客户信息查询 |

## 技术栈

| 层次 | 技术 |
|------|------|
| 框架 | Spring Boot（内部 springboot-parent 管理版本） |
| ORM | MyBatis（Generator 自动生成 Mapper + XML） |
| 数据库 | MySQL（87+ 多租户数据库，动态路由） |
| 缓存 | Redis（redis-starter） |
| 分布式锁 | distributed-lock-redis-starter（Redisson） |
| 消息队列 | RabbitMQ（手动配置，多银行 MQ 隔离） |
| 服务发现 | Eureka / Consul（@EnableDiscoveryClient） |
| 流程编排 | bizflow-client / bizflow-client-stateless |
| 决策引擎 | hengine-sdk |
| 流量追踪 | flowtrace-starter |
| 异步框架 | Spring @EnableAsync + ThreadPoolTaskExecutor |
| 构建工具 | Maven（多模块 + 多租户 Profile） |
| 编译版本 | Java 1.8 语法（Build 插件目标 Java 17） |
| 测试框架 | Spock 2.3 (Groovy 3.0) + Mockito 3.12.4 |
