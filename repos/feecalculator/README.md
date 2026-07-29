# FeeCalculator - 费用计算器

## 项目简介

FeeCalculator 是一个基于 Spring Boot 的金融费用计算服务，提供借款试算、还款试算、订单调整计算等核心金融业务功能。该系统采用微服务架构，支持多种计算场景和业务流程。

## 核心功能

### 1. 借款试算（Loan Trial）
- **重资产借款试算**：支持传统借款模式的费用计算
- **轻资产借款试算**：支持轻资产模式的借款试算
- **额外费用试算**：计算借款过程中的额外费用

### 2. 还款试算（Repayment Trial）
- **标准还款试算**：计算正常还款场景下的费用明细
- **提前还款试算**：支持提前还款的费用计算
- **账单还款试算**：基于账单的还款试算
- **虚拟还款试算**：模拟还款场景的试算
- **银行入账试算**：银行侧入账的费用计算
- **退款试算**：退款场景的费用计算

### 3. 协商还款（Negotiate Repayment）
- 支持协商还款场景下的费用计算

### 4. 订单调整计算（Adjust Order）
- 订单金额调整后的费用重新计算

### 5. 退货试算（Return Goods Trial）
- 退货场景下的费用计算和调整

## 技术栈

- **开发语言**：Java 8
- **框架**：Spring Boot 2.x
- **微服务**：Spring Cloud（Feign、Discovery Client）
- **构建工具**：Maven
- **消息队列**：RabbitMQ、Kafka
- **缓存/分布式锁**：Redis
- **配置中心**：Spring Cloud Config
- **服务注册/发现**：服务发现客户端
- **链路追踪**：Zipkin
- **API 文档**：Swagger
- **分布式协调**：ZooKeeper
- **业务流框架**：BizFlow

## 项目结构

```
feecalculator-parent/
├── feecalculator/                    # 主应用模块
│   ├── src/main/java/
│   │   └── cn/caijiajia/feecalculator/
│   │       ├── Application.java      # Spring Boot 应用主入口
│   │       ├── controller/           # REST API 控制器
│   │       ├── configuration/        # 配置类
│   │       ├── monitor/              # 监控相关
│   │       └── job/                  # 定时任务
│   └── src/main/resources/           # 配置文件
├── feecalculator-service/            # 服务层模块
│   └── src/main/java/
│       └── cn/caijiajia/feecalculator/service/
│           ├── lendtrial/            # 放款试算服务
│           ├── repaytrial/           # 还款试算服务
│           ├── adjust/               # 调整计算服务
│           ├── interest/             # 利息计算服务
│           ├── configs/              # 配置服务
│           ├── v2/                   # V2 版本服务
│           └── v3/                   # V3 版本服务
├── feecalculator-domain/             # 领域模型模块
│   └── 业务对象（BO）定义
├── feecalculator-common/             # 公共模块
│   └── 常量、工具类、通用组件
├── feecalculator-client/             # 客户端模块
│   └── 对外提供的客户端接口
└── feecalculator-feignclient/        # Feign 客户端模块
    └── 远程服务调用接口

```

## 模块说明

| 模块 | 说明 |
|------|------|
| feecalculator | 主应用模块，包含 Spring Boot 启动类、REST API 控制器、配置类等 |
| feecalculator-service | 核心业务服务层，实现各类试算和计算逻辑 |
| feecalculator-domain | 领域模型层，定义业务对象（BO） |
| feecalculator-common | 公共模块，包含常量、工具类、通用组件 |
| feecalculator-client | 客户端模块，对外提供的客户端接口 |
| feecalculator-feignclient | Feign 客户端，封装远程服务调用 |

## 主要 API 接口

### 借款试算相关
- `POST /loanTrial` - 重资产借款试算
- `POST /lightAssetLoanTrial` - 轻资产借款试算
- `POST /loanExtraFeeTrial` - 借款额外费用试算

### 还款试算相关
- `POST /repaymentTrial` - 标准还款试算
- `POST /billRepaymentTrial` - 账单还款试算
- `POST /repaymentTrialVirtually` - 虚拟还款试算
- `POST /bankIncomeTrial` - 银行入账试算
- `POST /refundTrial` - 退款试算

### 其他接口
- `POST /adjustOrderCalculate` - 订单调整计算
- `POST /rtnGoodsTrial` - 退货试算
- `POST /negotiateRepayment` - 协商还款

## 快速开始

### 环境要求
- JDK 1.8+
- Maven 3.6+
- Redis（用于分布式锁和缓存）
- RabbitMQ（用于消息队列）
- ZooKeeper（用于分布式协调）

### 构建项目

```bash
# 编译整个项目
mvn clean install

# 跳过测试编译
mvn clean install -DskipTests
```

### 运行项目

```bash
# 进入主应用目录
cd feecalculator

# 运行应用（使用 local 配置）
mvn spring-boot:run -Dspring.profiles.active=local
```

### 访问应用

- 应用端口：`8080`
- 应用名称：`feecalculator`

## 配置说明

主要配置文件位于 `feecalculator/src/main/resources/` 目录：

- `application.properties` - 基础配置
- `application-local.properties` - 本地开发环境配置
- `applicationContext.xml` - Spring XML 配置

### 重要配置项

```properties
# 服务端口
server.port=8080

# 应用名称
spring.application.name=feecalculator

# 无状态执行关闭数据库操作
bizflow.db.support=false

# 分布式锁配置
redis.distributedlock.configByRedisplus=true

# 线程池配置
thread.pool.task.executor.corePoolSize=20
thread.pool.task.executor.maxPoolSize=200
thread.pool.task.executor.queueCapacity=1000
```

## 依赖服务

该服务依赖以下外部服务：

- **configservice** - 配置服务
- **fundcore** - 资金核心服务
- **loancore** - 贷款核心服务
- **sparklingadapter** - 适配器服务
- **campaignconf** - 活动配置服务
- **bizoperationconf** - 业务运营配置
- **accountingconfig-workshop** - 核算配置工作坊

## 版本演进

项目包含多个版本的服务实现：

- **V1**：最初版本的服务实现（位于 `service/` 根目录）
- **V2**：第二代服务实现（位于 `service/v2/`）
- **V3**：最新版本服务实现（位于 `service/v3/`），引入业务流框架

## 测试

```bash
# 运行所有测试
mvn test

# 运行特定模块的测试
cd feecalculator-service
mvn test
```

测试用例位于各模块的 `src/test` 目录下，包括：
- 单元测试
- 控制器测试
- 服务层测试
- 业务场景测试

## 代码质量

项目集成了 SonarQube 进行代码质量检查，配置的排除规则见 `pom.xml` 中的 `sonar.exclusions`。

## 最近更新

- **BS-6345**: 还款默认入账顺序改为配置
- **BS-6329**: 去除 JDK 升级相关逻辑

## 贡献者

- lujie - 项目创建者
- yinjiaqi - 核心开发者

## 许可证

内部项目 - 数禾科技

---

**注意**：本项目为内部金融系统，包含敏感业务逻辑，请勿外传。
