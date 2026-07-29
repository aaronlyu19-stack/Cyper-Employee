# loancore 知识库

> 贷款核心（CLS - Consuming Loan System）— 消费金融核心记账系统

## 快速导航

- **功能文档索引**：`docs/README.md` - 功能列表、文档结构
- **系统概览**：`docs/overview.md` - 系统定位、核心能力
- **系统结构**：`docs/structure.md` - 模块划分、包结构
- **技术架构**：`docs/technical-architecture.md` - 分层设计、架构模式
- **业务模型**：`docs/business-model.md` - 领域模型、状态机
- **数据关系**：`docs/data-relationships.md` - 表结构、数据字典
- **约束**：`docs/constraints.md` - 技术/业务约束、技术债
- **编码基线**：`docs/coding-baseline.md` - 命名规范、异常处理
- **参考案例**：`docs/reference-cases.md` - 典型实现模式

## 开发检查清单

> 新增功能或修改代码前，检查以下高频规则：

1. **事务层级**：`@Transactional` 仅声明在 Processor.doProcess()，禁止在 Service/Manager 层声明
2. **数据访问同步**：新增/修改表必须同时更新 JPA Entity + MyBatis PO，保持双模式一致
3. **异常抛出**：使用 ExceptionUtils 抛异常，禁止裸 `if/throw`
4. **扩展注册**：新增 Processor 必须在 ProcessorConfiguration 中注册，否则不会被调用
5. **对象转换**：使用 MapStruct INSTANCE，禁止 `BeanUtils.copyProperties`

## MCP 工具

实时数据请通过 MCP 工具查询：

- **数据库结构**：`mcp__sh_database_search__list_tables_struct`（实例：dsloankernel，库：loancore）
- **数据查询**：`mcp__sh_database_search__exec_query`（实例：dsloankernel，库：loancore）
- **API 定义**：`mcp__sh_api__list_by_page`（应用名：loancore / xdloancore / loancoreopr）
- **配置信息**：`mcp__sh_configservice__query_simbusiness_config`

## 维护规则

- 代码变更后同步更新相关文档
- 运行态数据不在文档中存储，通过 MCP 查询
- 功能文档通过 `doc-create` skill 生成，放在 `docs/current/` 目录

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
