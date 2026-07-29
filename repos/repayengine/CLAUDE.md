# 还款引擎（repayengine）知识库

> 本目录包含还款引擎的系统级知识文档

## 快速导航

- **功能文档索引**：`docs/README.md` - 功能列表、文档结构
- **系统概览**：`docs/overview.md` - 系统定位、核心能力
- **系统结构**：`docs/structure.md` - 模块划分、包结构
- **技术架构**：`docs/technical-architecture.md` - 分层设计
- **业务模型**：`docs/business-model.md` - 领域模型、状态机
- **数据关系**：`docs/data-relationships.md` - 表结构、数据字典

## 开发检查清单

> 新增功能或修改代码前，检查以下高频规则：

1. **Mapper 包路径**：新增 Mapper 时严格按 4 级分离放置（mapper=主库读写、slaveMapper=从库只读、master.mapper=Job 主库、slaver.mapper=Job 从库），放错包会导致读写路由错误
2. **BizFlow 节点注册**：新增 P-node 必须在 `RepayBizFlowProcessNodeBeanFactory` 中注册，否则节点不会被执行
3. **金额单位**：所有金额字段使用分（Integer/Long），不使用元（BigDecimal）
4. **乐观锁字段**：旧实体使用 `edtion`（拼写错误），新实体使用 `edition`，不要混淆

## MCP 工具

实时数据请通过 MCP 工具查询：
- **数据库结构**：`mcp__sh_database_search__list_tables_struct`
- **API 定义**：`mcp__sh_api__list_by_page`
- **配置信息**：`mcp__sh_configservice__query_simbusiness_config`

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