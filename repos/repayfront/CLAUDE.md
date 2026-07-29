# repayfront 知识库

> 本目录包含 repayfront（还款前置校验/提前结清审核）的系统级知识文档

## 快速导航

- **功能文档索引**：`docs/README.md` - 功能列表、文档结构
- **系统概览**：`docs/overview.md` - 系统定位、核心能力
- **系统结构**：`docs/structure.md` - 模块划分、包结构
- **技术架构**：`docs/technical-architecture.md` - 分层设计
- **业务模型**：`docs/business-model.md` - 领域模型、状态机
- **数据关系**：`docs/data-relationships.md` - 表结构、数据字典
- **约束**：`docs/constraints.md` - 技术约束、业务规则
- **编码基线**：`docs/coding-baseline.md` - 编码规范、扩展机制
- **参考案例**：`docs/reference-cases.md` - 典型实现案例

## 开发检查清单

> 新增功能或修改代码前，检查以下高频规则：

1. **审核终态不可回退**：ACCEPTED/REJECTED 为终态，状态更新前必须校验当前状态
2. **策略变更需 BPM 审批**：审核策略新增/修改/上下线/删除必须通过 BPM 流程
3. **白名单 status=NULL 兼容**：查询 biz_map 时 NULL 和 ACTIVE 均视为有效
4. **分布式锁粒度**：审核提交按 bizSerial 锁定，策略变更全局锁，白名单按 uid 锁定
5. **日志使用 @Slf4j**：禁止使用自定义 Logger 包装，新代码必须用 `log.info()` 而非 `LOGGER.info()`

## MCP 工具

实时数据请通过 MCP 工具查询：
- **数据库结构**：`mcp__sh_database_search__list_tables_struct`（instanceName: repayfront, schemaName: repayfront）
- **API 定义**：`mcp__sh_apicenter__get_api_list`（context: repayfront）
- **配置信息**：`mcp__sh_configservice__query_simbusiness_config`（context: repayfront）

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