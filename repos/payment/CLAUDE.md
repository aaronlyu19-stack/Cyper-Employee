# 支付平台（payment）知识库

> 本目录包含支付平台的系统级知识文档

## 快速导航

- **功能文档索引**：`docs/README.md` - 功能列表、文档结构
- **系统概览**：`docs/overview.md` - 系统定位、核心能力
- **系统结构**：`docs/structure.md` - 模块划分、包结构
- **技术架构**：`docs/technical-architecture.md` - 分层设计
- **业务模型**：`docs/business-model.md` - 领域模型、状态机
- **数据关系**：`docs/data-relationships.md` - 表结构、数据字典

## 开发检查清单

> 新增功能或修改代码前，检查以下高频规则：

1. **金额单位为分**：所有金额字段使用 bigint/int 存储，单位为分，避免浮点精度问题
2. **多主体分片表同步**：修改 payment_trans/trans_log/trans_share_log 时需同步修改 _xd 分片表
3. **渠道适配隔离**：新增渠道在 `payment-service/paychannel/{渠道名}/` 下独立实现，使用 `@SupportChannelService` 注解标记
4. **BPM 并发控制**：涉及商户号配置变更时，检查 `bpm_trans` 表中是否有未完成的审批流程
5. **异常使用 PayExceptionUtils**：不要直接 new 异常，使用 `PayExceptionUtils.newServerException()` 工具方法

## MCP 工具

实时数据请通过 MCP 工具查询：
- **数据库结构**：`mcp__sh_database_search__list_tables_struct`（instanceName: `dspayment`, schemaName: `payment`）
- **配置信息**：`mcp__sh_configservice__query_simbusiness_config`（context: `payment`）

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
