# 账务管理(服务端) / accountingoperation 知识库

> 本目录包含 accountingoperation 的系统级知识文档

## 快速导航

- **功能文档索引**：`docs/README.md` - 功能列表、文档结构
- **系统概览**：`docs/overview.md` - 系统定位、核心能力
- **系统结构**：`docs/structure.md` - 模块划分、包结构
- **技术架构**：`docs/technical-architecture.md` - 分层设计
- **业务模型**：`docs/business-model.md` - 领域模型、状态机
- **数据关系**：`docs/data-relationships.md` - 表结构、数据字典

## 开发检查清单

> 新增功能或修改代码前，检查以下高频规则：

1. **分布式锁必须在 finally 中释放**：使用 `distributedLock.lock()/unlock()` 时，`unlock()` 必须放在 `finally` 块中，避免锁泄漏
2. **多数据源 Mapper 包路径**：Mapper 接口必须在正确的包路径下——主库 `cn.caijiajia.accountingoperation.mapper`、bigprd `cn.caijiajia.accountingoperation.datamarket.marketmapper`、datahub `cn.caijiajia.accountingoperation.mapper.datahub`
3. **事务注解必须指定事务管理器**：`@Transactional(value = "transactionManager0")` 主库、`@Transactional(value = "transactionManager2")` datahub 库，不指定会导致事务不生效
4. **Feign 调用必须通过 rpc 模块封装**：所有外部调用通过 `accountingoperation-rpc` 模块的 Proxy/Delegator 类，禁止在 Service 中直接调用 FeignClient
5. **BizFlow 灰度路由检查**：新增流程节点前确认灰度配置 `GrayRoute.repayUseBizFlow()`，确保新旧流程可平滑切换

## MCP 工具

实时数据请通过 MCP 工具查询：
- **数据库结构**：`mcp__sh_database_search__list_tables_struct`（instanceName: accountingoperation 实例, schemaName: accountingoperation）
- **API 定义**：`mcp__sh_apicenter__get_api_list`（context: accountingoperation）
- **配置信息**：`mcp__sh_configservice__query_simbusiness_config`（context: accountingoperation）

## 维护规则

- 代码变更后同步更新相关文档
- 运行态数据不在文档中存储，通过 MCP 查询

## 部门规范引用

> 以下部门级规范适用于本系统，系统文档仅记录与标准的差异。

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