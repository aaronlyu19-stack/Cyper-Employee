# 支付引擎 (paymentengine) 知识库

> 本目录包含支付引擎的系统级知识文档

## 快速导航

- **功能文档索引**：`docs/README.md` - 功能列表、文档结构
- **系统概览**：`docs/overview.md` - 系统定位、核心能力
- **系统结构**：`docs/structure.md` - 模块划分、包结构
- **技术架构**：`docs/technical-architecture.md` - 分层设计
- **业务模型**：`docs/business-model.md` - 领域模型、状态机
- **数据关系**：`docs/data-relationships.md` - 表结构、数据字典

## 开发检查清单

> 新增功能或修改代码前，检查以下高频规则：

1. **新老流程双通道**：绑卡相关变更需同时验证新流程（BizSystemTriggerService）和老流程（BizFlowClient）两条路径，通过 `configFunctions.checkNewBizFlowByUid()` 按 UID 灰度切换
2. **bizSerial 幂等**：所有交易入口必须通过 bizSerial 做幂等校验，重复请求返回已有结果
3. **外部调用封装**：调用外部系统必须通过 `paymentengine-client` 模块的 Delegate/Delegator 类，不直接在 Service 中使用外部 FeignClient
4. **大表 DDL 谨慎**：card_trans（2.48 亿行）、verify_info（1.07 亿行）的 DDL 变更需评估锁表影响

## MCP 工具

实时数据请通过 MCP 工具查询：
- **数据库结构**：`mcp__sh_database_search__list_tables_struct`（instanceName: dspaymentcore, schemaName: paymentengine）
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
