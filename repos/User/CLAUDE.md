# 用户服务（User）知识库

> 本目录包含用户服务（User）的系统级知识文档

---

## 快速导航

- **功能文档索引**：[docs/README.md](docs/README.md) - 功能列表、文档结构
- **系统概览**：[docs/overview.md](docs/overview.md) - 系统定位、核心能力
- **系统结构**：[docs/structure.md](docs/structure.md) - 模块划分、包结构
- **技术架构**：[docs/technical-architecture.md](docs/technical-architecture.md) - 分层设计、双写迁移
- **业务模型**：[docs/business-model.md](docs/business-model.md) - 领域模型、状态机
- **数据关系**：[docs/data-relationships.md](docs/data-relationships.md) - 表结构、数据字典

---

## 开发检查清单

> 新增功能或修改代码前，检查以下高频规则（本系统最容易踩坑的规则）：

1. **数据源路由**：查询/操作用户数据前，必须调用 `DataSourceUtil.setDataSourceByUserId(uid)` 设置数据源，否则使用默认数据源 huanbei
2. **手机号清洗**：查询用户信息返回前，必须调用 `MobileUtil.mobileRemoveSuffix(mobile)` 清洗历史手机号后缀
3. **DAO 代理约束**：user / user_registry 表不能直接读写 Mapper，必须通过代理层（UserDaoMobileProxy、UserRegistryDaoWithStatusConvert）
4. **渠道隔离**：zhx / xd / channeluser 子包独立维护，尽可能保证渠道代码与其他代码隔离
5. **历史状态兼容**：user / user_register 表中状态空字符串为正常状态（历史数据），新数据使用 NORMAL 状态

---

## MCP 工具

实时数据请通过 MCP 工具查询：

- **数据库结构**：`mcp__sh_database_search__list_tables_struct`（数据库：users、users_lanshan）
- **API 定义**：`mcp__sh_clientsuite__query_component_basic_list`
- **配置信息**：`mcp__sh_configservice__query_simbusiness_config`（应用名：user）

---

## 维护规则

- 代码变更后同步更新相关文档
- 运行态数据不在文档中存储，通过 MCP 查询
- 双写开关变更需先空跑对比，确认结果一致后再切换

---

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