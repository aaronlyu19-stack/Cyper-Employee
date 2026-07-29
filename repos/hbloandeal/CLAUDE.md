# CLAUDE.md

本文件为 Claude Code (claude.ai/code) 在此代码库中工作时提供指导。

## 项目概述

**hbloandeal**（还呗借还款系统）是一个基于 Maven 多模块的 Spring Boot 微服务项目，用于金融服务平台中的借款和还款业务。

- **开发语言：** Java 17
- **开发框架：** Spring Boot 2.x 配合 Spring Cloud (Nacos, Feign)
- **构建工具：** Maven
- **系统架构：** 多模块分层架构，采用基于组件的业务流框架

## 构建与运行命令

### 构建项目

```bash
# 构建整个项目（跳过测试以加快构建速度）
mvn clean install -DskipTests

# 构建并执行测试
mvn clean install

# 构建特定模块
cd hbloandeal-lend && mvn clean package

# 仅编译不打包
mvn clean compile
```

### 运行测试

```bash
# 运行所有测试
mvn clean test

# 运行特定模块的测试
cd hbloandeal-repay && mvn test

# 运行单个测试类
mvn test -Dtest=ClassName

# 运行单个测试方法
mvn test -Dtest=ClassName#methodName
```

### 运行应用程序

```bash
# 从主模块运行
cd hbloandeal && mvn spring-boot:run

# 使用特定配置文件运行（local/sit/prod）
mvn spring-boot:run -Dspring.profiles.active=local
```

### 常用 Maven 命令

```bash
# 查看依赖树（用于解决依赖冲突）
mvn dependency:tree

# 查看有效 POM
mvn help:effective-pom

# 清理构建产物
mvn clean
```

## 模块架构

### 模块层级与职责

**可执行服务：**
- `hbloandeal` - 主应用程序入口（`cn.caijiajia.hbloandeal.Application`）
  - 聚合所有业务模块用于部署

**核心业务模块：**
- `hbloandeal-lend` - 借款业务逻辑
  - 包含基于 BizFlow 组件的工作流
  - 核心服务：trylend（试算）、surelend（确认借款）、convenient（极速借款）、v4（第四版流程）
  - 参见 `hbloandeal-lend/src/main/java/cn/caijiajia/hbloandeal/lend/bizflow/readme.md` 了解 BizFlow 架构细节

- `hbloandeal-repay` - 还款业务逻辑
  - 核心服务：待还账单、还款详情、随心还集成、协商还款
  - 处理账单查询、还款确认、结清证明

- `hbloandeal-card` - 银行卡管理
  - 银行卡绑定、解绑和默认卡设置

- `hbloandeal-base` - 共享业务组件和服务
  - 包含多个版本的借款逻辑（lendv2、lendv3、lendv4）
  - 共享的 Controller、BizFlow 组件和遗留 loanproduct 领域
  - 大型模块，包含跨领域关注点

**支撑类库模块：**
- `hbloandeal-common` - 共享 DTO、请求/响应对象、常量
- `hbloandeal-domain` - MyBatis 数据访问层（实体和 Mapper）
- `hbloandeal-util` - 共享工具函数
- `hbloandeal-feignclient` - 外部服务集成的 Feign 客户端接口
- `hbloandeal-lend-v1` - 遗留借款模块（向后兼容）

### 核心业务流程

**借款流程：**
1. 贷前（preloan）→ 试算（trylend/trialscheme）→ 确认借款（surelend）→ 放款
2. 存在多个版本（V1-V4），代表渐进式改进
3. 使用基于组件的 BizFlow 框架实现模块化、可复用逻辑

**还款流程：**
1. 账单查询 → 还款试算 → 还款确认 → 支付处理
2. 支持正常还款、提前结清和协商还款

**银行卡管理流程：**
1. 银行卡绑定（借记卡/贷记卡）→ 设置默认卡 → 解绑银行卡
2. 与 cardengine 和支付网关集成

## 架构模式

### BizFlow 基于组件的架构

项目使用 **BizFlow** - 一个自定义的基于组件的业务流框架：

- **位置：** `hbloandeal-lend/src/main/java/cn/caijiajia/hbloandeal/lend/bizflow/`
- **模式：** 结合轻资产和重资产组件，配合流程编排
- **结构：**
  - `preloan.trylend.component/` - 试算组件
  - `preloan.scheme.component/` - 方案计算组件
  - `preloan.sure.component/` - 确认组件
  - `preloan.trylend.process/` - 试算流程编排
  - `preloan.scheme.process/` - 方案流程编排
  - `preloan.base.component/` - 基础/共享组件

**BizFlow 核心包：**
- `convenient` - 极速借款
- `step` - 四步借款流程
- `layout` - 组件布局和基础工具
- `preloan` - 贷前重构流程
  - `preloan.trylend` - 第一步（借款试算）
  - `preloan.scheme` - 计算/方案
  - `preloan.submit` - 提交
  - `preloan.sure` - 确认（含主流程、异步放款、结果页）

### 其他模式

- **分层架构：** Controller → Service → Domain/Mapper
- **策略模式：** 跨版本的多种借款/还款策略
- **模板方法：** 带扩展点的基础服务（如 `H5LendBaseService`）
- **备忘录模式：** `service/memoization/` 中的缓存层

## 技术栈

### 核心技术
- **Spring Boot 2.x** - 应用框架
- **Spring Cloud** - 微服务基础设施（Nacos 服务发现、Feign REST 客户端、Ribbon 负载均衡）
- **MyBatis** - ORM，双数据源（hbloandeal + loanproduct）
- **Redis** - 缓存和分布式锁
- **RabbitMQ** - 消息队列
- **Kafka** - 事件流
- **Aviator 4.1.2** - 表达式引擎

### 关键外部服务集成（Feign 客户端）

**金融引擎：**
- lendengine、repayengine、paymentengine - 核心金融操作
- cardengine、debitaccount - 账户管理

**风控与合规：**
- riskbizcore、realrisk - 风控系统
- auditcore - 审计服务

**业务服务：**
- couponfront、vipship - 营销/VIP 功能
- tradeorder、applycenter - 订单/申请处理
- contract、esign - 合同和电子签名服务

**支持服务：**
- customercenter、userauth - 用户管理
- messagecenter - 消息通知
- 以及 20 多个其他微服务

## 数据库配置

- **主数据源：** hbloandeal 数据库
- **辅数据源：** loanproduct 数据库（遗留）
- **凭证管理：** Vault 集成
- **Mapper 位置：** `hbloandeal-domain/src/main/java/cn/caijiajia/hbloandeal/mapper/`
- **SQL 文件：** `hbloandeal-domain/src/main/resources/mybatis/mapper/`

## 代码导航提示

### 查找特定代码

**API 端点：**
```bash
# Controller 在各模块的 controller 包中
hbloandeal-lend/src/main/java/cn/caijiajia/hbloandeal/lend/controller/
hbloandeal-repay/src/main/java/cn/caijiajia/hbloandeal/repay/controller/
hbloandeal-base/src/main/java/cn/caijiajia/hbloandeal/controller/
```

**业务逻辑：**
```bash
# 各模块的 Service 层
hbloandeal-lend/src/main/java/cn/caijiajia/hbloandeal/lend/service/
hbloandeal-repay/src/main/java/cn/caijiajia/hbloandeal/repay/service/
hbloandeal-base/src/main/java/cn/caijiajia/hbloandeal/service/
```

**数据模型：**
```bash
# Domain 实体和 Mapper
hbloandeal-domain/src/main/java/cn/caijiajia/hbloandeal/domain/
hbloandeal-domain/src/main/java/cn/caijiajia/hbloandeal/mapper/
```

**DTO 和通用对象：**
```bash
# 请求/响应对象和常量
hbloandeal-common/src/main/java/cn/caijiajia/hbloandeal/common/
# 同时检查各模块中的 **/bo/** 包
```

**配置文件：**
```bash
# 主配置
hbloandeal-base/src/main/resources/application.properties
hbloandeal-base/src/main/resources/application-local.properties
# 各模块可能有自己的配置文件
```

### 理解业务流程

1. **从 Controller 开始** - 查找 API 端点并理解接口契约
2. **跟踪 Service 调用** - 追溯业务逻辑实现
3. **检查 BizFlow 组件** - 查阅 `hbloandeal-lend/src/main/java/cn/caijiajia/hbloandeal/lend/bizflow/readme.md`
4. **审查 Domain 实体** - 理解数据结构
5. **检查 Feign 客户端** - 识别外部服务依赖

## 开发指南

### 模块依赖关系

- 核心模块（lend、repay、card）依赖支撑模块（common、domain、util、base）
- 主模块 `hbloandeal` 依赖所有核心业务模块
- 修改共享模块（common、domain、util）后务必重新构建整个项目

### 代码组织

- **Controllers：** REST API 端点，带 Swagger 注解
- **Services：** 业务逻辑和编排
- **BizFlow Components：** 可复用的业务流单元
- **Domain/Mapper：** 数据库实体和 MyBatis Mapper
- **BO (Business Objects)：** 内部业务数据传输对象
- **Feign Clients：** 外部服务接口

### 使用 BizFlow

修改借款流程时：
1. 确定相关的 BizFlow 包（convenient、preloan、step、layout）
2. 检查 component 和 process 子目录
3. Component 是可复用单元；Process 编排 Component
4. 参考 `bizflow/readme.md` 了解组件层级

### 测试方法

- 单元测试应放在 `src/test/java` 中的源代码旁边
- 使用 PowerMock 和 Mockito 进行 Mock（已配置）
- 在模块目录中使用 `mvn test` 测试单个模块
- 集成测试可能需要数据库和 Redis 连接

## 常见问题

### 依赖冲突

- 本项目有许多传递依赖
- 使用 `mvn dependency:tree` 诊断冲突
- 检查父 pom.xml 中的 `<exclusions>` 了解有意的排除项

### 多数据源

- 项目使用两个数据源：hbloandeal 和 loanproduct
- MyBatis Mapper 已相应配置
- 注意你的 Mapper 使用的是哪个数据源

### 版本共存

- 存在多个版本的借款逻辑（v1、v2、v3、v4）
- 遗留代码在 hbloandeal-lend-v1 和 hbloandeal-base/service/loanproduct 中
- 除非需要保持向后兼容，否则优先使用最新版本

### 单测规范

**所有单元测试必须：**
1. 继承 `BaseMockTest` 类（位于 `src/test/java/base/BaseMockTest.java`）
2. 使用 Mockito 工具进行 mock
3. Mock 数据放在 `resources/mockData` 目录下作为 JSON 文件
4. 单测要覆盖类的所有函数，不要有遗漏，包括异常情况
5. 使用提供的工具方法：
  - `toObject(String path, Class<T> valueType)` - 将 JSON 文件转换为对象
  - `toList(String path, Class<T> valueType)` - 将 JSON 文件转换为列表
  - `toMap(String path, TypeReference<T> tTypeReference)` - 将 JSON 文件转换为 Map


**禁止：** 在测试类中定义魔法 mock 数据，必须使用 JSON 文件统一管理。

### 编码规范

1. **单元测试强制要求：** 所有新逻辑的实现或老逻辑的变更，必须生成相关的单元测试。
2. **需求分析路径：** 处理业务需求时，先分析需求所属业务模块，再到 `doc/claude/hbloandeal-api-guide.md` 中查找对应接口。
3. **代码阅读路径：** 找到对应接口后，先到 `doc/claude/` 目录下查找相关领域的接口说明或流程文档，再去读代码。如果相关说明缺失，则直接根据接口读代码。读完代码后，按领域补充流程图/时序图/必要的文字说明到对应目录下（目录不存在则新建）。
4. **doc/claude/ 目录规范：** 按业务领域组织，顶层分为：
   - `lend/` — 借款（公共流程如试算放在此目录根下）
     - `heavy/` — 重资产借款（含重资产专属的组件时序等）
     - `light/` — 轻资产借款（含轻资产专属的组件时序等）
     - `convenient/` — 极速借款
   - `repay/` — 还款
   - `card/` — 绑卡
   - `other/` — 其他

### 业务时序规范
- 相关的时序图统一放在 doc文件夹下面
- claude生成的md,流程图放在doc文件夹下面的claude文件夹中
