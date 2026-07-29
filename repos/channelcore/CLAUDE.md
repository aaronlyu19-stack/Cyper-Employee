# 渠道核心 / ChannelCore 知识库

> 本目录包含渠道核心（channelcore）的系统级知识文档

## 快速导航

- **功能文档索引**：`docs/README.md` - 功能列表、文档结构
- **系统概览**：`docs/overview.md` - 系统定位、核心能力
- **系统结构**：`docs/structure.md` - 模块划分、包结构
- **技术架构**：`docs/technical-architecture.md` - 分层设计
- **业务模型**：`docs/business-model.md` - 领域模型、状态机
- **数据关系**：`docs/data-relationships.md` - 表结构、数据字典

## 开发检查清单

> 新增功能或修改代码前，检查以下高频规则：

1. **渠道差异化隔离**：渠道特有逻辑必须在 channelcore-difference 对应子模块中实现，不得污染通用 Service/Components 层
2. **Delegator 模式**：所有外部系统调用必须通过 channelcore-integration 中的 Delegator 接口，不得在 Service 层直接调用 FeignClient
3. **BizFlow 编排**：核心业务流程（授信/借款/还款/绑卡）通过 BizFlow 编排，不在 Service 层硬编码流程逻辑
4. **分布式锁防并发**：授信申请、借款提交、还款提交、绑卡等写操作必须加分布式锁
5. **新旧架构分离**：新功能在 channelcore-service + channelcore-controller 开发；旧架构维护在 channelcore-web

## MCP 工具

实时数据请通过 MCP 工具查询：
- **数据库结构**：`mcp__sh_database_search__list_tables_struct`（schemaName: channelcore）
- **API 定义**：`mcp__sh_apicenter__get_api_list`（context: channelcore / xdchannelcore）
- **配置信息**：`mcp__sh_configservice__query_simbusiness_config`（context: channelcore / xdchannelcore）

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