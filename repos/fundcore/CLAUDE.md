# fundcore 知识库

> 本目录包含 fundcore（资金核心）的系统级知识文档，并补充本仓库的常用构建、运行和开发约束。

## 快速导航

- **功能文档索引**：`docs/README.md` - 功能列表、文档结构
- **系统概览**：`docs/overview.md` - 系统定位、核心能力
- **系统结构**：`docs/structure.md` - 模块划分、包结构
- **技术架构**：`docs/technical-architecture.md` - 分层设计、动态数据源路由
- **业务模型**：`docs/business-model.md` - 领域模型、状态机
- **数据关系**：`docs/data-relationships.md` - 表结构、数据字典

## 项目概述

fundcore 是多租户资金核心系统，基于 Spring Boot 和 Maven 多模块构建，支持多银行、多资金方业务处理。核心能力包括动态数据源路由、资方差异化扩展、还款/放款/对账/协议等资金业务流程，以及定时任务和异步消息处理。

## 模块结构

项目包含 4 个主要模块：

1. `fundcore-common`：共享工具类和通用业务对象
2. `fundcore-rpc`：RPC/Feign 客户端接口定义
3. `fundcore-mybatis`：MyBatis 映射器和动态数据源路由逻辑
4. `fundcore`：主应用模块，包含业务逻辑、REST API 和定时任务

## 构建和运行

```bash
# 在项目根目录执行
mvn clean install

# 构建特定租户配置
mvn clean install -Pfundcorea

# 运行主模块
cd fundcore
mvn spring-boot:run

# 使用本地 profile
mvn spring-boot:run -Dspring-boot.run.profiles=local

# 运行测试
mvn test
mvn test -pl fundcore
mvn test -Dtest=YourTestClass
```

可用租户 profile：`fundcorea`、`fundcoreb`、`fundcorec`、`fundcored`、`fundcoree`、`fundcoref`、`fumin`、`yillion`。

## 开发检查清单

新增功能或修改代码前，检查以下高频规则：

1. **bank 字段必填**：所有 Controller 接口请求参数必须包含 `bank` 字段，缺失会导致动态数据源路由失败或路由到错误资方
2. **Job 参数前缀 `bank,`**：定时任务参数格式必须以 `bank,` 开头，`JobAspect` 依赖此格式路由数据源
3. **禁止主流程 if-else 资方判断**：资方差异化逻辑优先通过 Factory 路由模式或 `@SupportBank` 扩展实现
4. **金额单位为分**：数据库金额字段存储单位通常为分，禁止用 `double`/`float` 存储金额
5. **新增资方需同步多 schema**：DDL 和数据源配置需覆盖对应租户 schema，不可只改主 schema

## 核心架构特性

### 动态数据源路由

关键实现：

- `fundcore-mybatis/src/main/java/cn/caijiajia/fundcore/multidb/route/FundcoreRoutingPolicy.java`
- `fundcore-mybatis/src/main/java/cn/caijiajia/fundcore/multidb/threadlocal/DbKeyThreadlocalStore.java`

常见路由入口：

- `FundCoreControllerAspect.java`：Controller 请求路由
- `JobAspect.java`：定时任务路由
- `OperationsControllerAspect.java`：运维接口路由
- `SetResultControllerAspect.java`：结果设置接口路由

**资方与数据库映射：** 查询资方对应的数据库实例和库名时，**优先从 [wiki 资方数据库映射表](https://wiki.caijj.net/pages/viewpage.action?pageId=135563157) 获取**（wiki 包含资金编码、数据库实例、数据库名、资金属性、合作状态等完整元数据，且由运维团队维护，信息更全面）。本地 `application.properties` 作为备选参考。

> 使用 `dsfundwall` / `capitalaccount` 数据库的资方共享同一个数据库实例和库名，通过 `bank` 字段做租户隔离。`capitalaccount_lgt` 同理，为轻资产（LGT）平台的共享库。

### 2. 应用入口

主类：`fundcore/src/main/java/cn/caijiajia/fundcore/Application.java`

关键特性：

- `@SpringBootApplication(exclude = {RabbitAutoConfiguration.class})`
- `@EnableDiscoveryClient`
- `@EnableAsync`
- `@ComponentScan({"cn.caijiajia","cn.sunline"})`
- `@ImportResource` 导入 XML 配置

## MCP 工具

实时数据请通过 MCP 工具查询：

- **数据库结构**：`mcp__sh_database_search__list_tables_struct`（实例 `dsbank`，schema `fundcore`）
- **API 定义**：`mcp__sh_api__list_by_page`
- **配置信息**：`mcp__sh_configservice__query_simbusiness_config`（context: `fundcore`，env: `prod`）

## 维护规则

- 代码变更后同步更新相关文档
- 运行态数据不在文档中存储，通过 MCP 查询
- 新增功能文档通过 `/doc-create` Skill 生成到 `docs/current/`

## 部门规范引用

| 规范 | 路径 | 用途 |
|------|------|------|
| 编码规范 | `standards/coding.md` | 命名、异常、日志、Lombok、MapStruct |
| 数据库规范 | `standards/database.md` | 表结构、索引、DDL 变更 |
| API 规范 | `standards/api.md` | 接口设计、版本管理 |
| 标准工程结构 | `standards/project-structure.md` | 模块划分、包结构 |
| 反模式 | `standards/anti-patterns.md` | 常见陷阱与优化 |
| 系统集成模式 | `architecture/integration-patterns.md` | Feign / RabbitMQ / Kafka 标准实现 |
| 环境配置 | `architecture/environments.md` | 环境清单、发布流程 |
| 服务依赖关系 | `architecture/dependencies.md` | 系统间调用关系 |
