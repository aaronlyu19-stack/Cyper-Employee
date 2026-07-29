# 还款前置 (repayfront) - 系统概览

## 基本信息

| 属性 | 值 |
|------|------|
| 系统名称 | 还款前置 (repayfront) |
| 所属团队 | 核心账务组 |
| 技术负责人 | 待补充 |
| 代码仓库 | [yanfayibu/server-trade/repayfront](http://gitlab.caijj.net/yanfayibu/server-trade/repayfront) |
| 主要语言 | Java 17 |
| 部署方式 | K8s |

## 系统定位

还款前置是还款业务流程的网关层系统，负责还款前的校验、规则配置、提前结清审核以及还款按钮置灰控制，是用户发起还款到还款引擎(repayengine)执行之间的前置校验与审核编排系统。

## 核心能力

| 能力 | 说明 | 对外接口 |
|------|------|---------|
| 还款校验 | 订单制/账期制还款前置校验，包含降级检查、可用性检查、分期方案校验、资金方校验等 | REST (Feign) |
| 还款置灰 | 控制客户端还款按钮的可用/禁用状态，防止重复操作 | REST (Feign) |
| 还款规则配置 | 按产品/渠道提供还款规则（提前还款、部分还款、暗期等），供前端展示 | REST (Feign) |
| 提前结清审核 | 提前结清的预审/正式审核流程，支持白名单自动通过和BPM人工审核 | REST (Feign) + MQ |
| 提前结清规则管理 | 预审规则和审核策略的后台管理，支持固定规则和可配置规则 | REST (Feign) |
| BPM审批结果消费 | 消费BPM审批系统的审批结果，更新审核记录并通知下游 | MQ |

## 技术栈

| 类别 | 技术 | 版本 |
|------|------|------|
| 框架 | Spring Boot (caijiajia springboot-parent) | 1.0.0.RELEASE |
| ORM | MyBatis + MyBatis Dynamic SQL | 1.1.4 |
| 数据库 | MySQL | - |
| 缓存 | Redis | - |
| 消息队列 | RabbitMQ (内部封装) | - |
| 分布式锁 | Redis (redisplus) | - |
| 对象映射 | ModelMapper + MapStruct | 2.3.6 / 1.5.3.Final |
| 流程编排 | BizFlow (PlanBizSystemTriggerService) | 内部组件 |
| API 文档 | Swagger (springfox) | 2.9.2 |
| 工具库 | Guava / Commons Lang3 / Commons Collections4 | 28.2-jre / 3.9 / 4.4 |

## 系统交互

### 上游依赖（本系统调用）

| 系统 | 调用方式 | 用途 |
|------|---------|------|
| loancore（贷款核心） | Feign | 查询订单详情、分期方案、还款计划 |
| tradeorder（交易订单） | Feign | 查询交易订单状态、分期信息 |
| cardengine（银行卡引擎） | Feign | 查询用户银行卡、默认扣款卡 |
| paymentengine（支付引擎） | Feign | 查询可用支付工具、银行限额 |
| channelcore（渠道核心） | Feign | 查询渠道配置、渠道还款规则 |
| accountbalance（账务余额） | Feign | 查询账户余额 |
| fundwall（资金交易门面） | Feign | 查询资金配置、虚拟账户信息 |
| riskaccountengine（管制码） | Feign | 查询高风险管控状态、逾期状态 |
| coupon（优惠券） | Feign | 查询优惠券信息 |
| assemblingengine（装配引擎） | Feign | 查询产品还款配置 |
| accountingconfig（账务配置） | Feign | 查询还款控制规则、暗期规则 |
| FeatureHub（特征平台） | Feign | 查询用户/订单特征数据（审核规则） |
| OA Plus (BPM) | Feign | 提交BPM审批、查询审批状态 |
| Magic 平台 | Feign | 查询客群下拉选项 |

### 下游消费方（调用本系统）

| 系统 | 调用方式 | 用途 |
|------|---------|------|
| 收银台 (cashier) | Feign | 还款前校验、置灰检查、规则配置查询 |
| 还款引擎 (repayengine) | Feign | 提前结清审核结果查询 |
| 运营后台 | Feign | 审核规则管理、白名单管理 |

## 数据规模

| 指标 | 值 | 说明 |
|------|------|------|
| 核心表数据量 | 待补充 | audit_record, pre_audit_record |
| 日均请求量 | 待补充 | |
| 日均消息量 | 待补充 | BPM审批结果消息 |