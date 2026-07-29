# 算费系统（feecalculator）知识库

> 本目录包含算费系统的系统级知识文档

## 快速导航

- **功能文档索引**：`docs/README.md` - 功能列表、文档结构
- **系统概览**：`docs/overview.md` - 系统定位、核心能力
- **系统结构**：`docs/structure.md` - 模块划分、包结构
- **技术架构**：`docs/technical-architecture.md` - 分层设计、BizFlow + Sparkling
- **业务模型**：`docs/business-model.md` - 业务流程（无领域实体/状态机）
- **数据关系**：`docs/data-relationships.md` - 没有（无数据库）
- **约束**：`docs/constraints.md` - 技术/业务约束
- **编码基线**：`docs/coding-baseline.md` - 本系统编码模式
- **参考案例**：`docs/reference-cases.md` - 典型实现案例

## 开发检查清单

> 新增功能或修改代码前，检查以下高频规则：

1. **无数据库**：系统不拥有数据库，禁止引入 DataSource 或 ORM 依赖
2. **Java 版本**：boot 模块是 Java 17，其余模块是 Java 8，注意目标模块限制
3. **灰度配置**：还款/借款试算有多版本灰度（V3/V4、Code/Sparkling），修改前确认影响的版本分支
4. **BizFlow 同步**：修改 Pipeline 节点后需在 BizFlow 管理后台同步配置
5. **配置项依赖**：新增 @AppConf 配置项需先在 confplus 平台创建

## MCP 工具

实时数据请通过 MCP 工具查询：
- **API 定义**：`mcp__sh_api__list_by_page`
- **配置信息**：`mcp__sh_configservice__query_simbusiness_config`（context: `feecalculator`）
- **BizFlow 流程**：`mcp__sh_biz_plan__plan_base_query`

> 本系统无数据库，不需要使用 `mcp__sh_database_search`

## 维护规则

- 代码变更后同步更新相关文档
- 运行态数据不在文档中存储，通过 MCP 查询
- 功能级文档（`docs/current/`）由 `doc-create` Skill 生成和维护

## 部门规范引用

> 以下部门级规范适用于本系统，系统文档仅记录与标准的差异。

| 规范 | 路径 | 用途 |
|------|------|------|
| 编码规范 | `standards/coding.md` | 命名、异常、日志、Lombok、MapStruct |
| API 规范 | `standards/api.md` | 接口设计、版本管理 |
| 标准工程结构 | `standards/project-structure.md` | 模块划分、包结构 |
| 反模式 | `standards/anti-patterns.md` | 常见陷阱与优化 |
| 系统集成模式 | `architecture/integration-patterns.md` | Feign / RabbitMQ / Kafka 标准实现 |
| 环境配置 | `architecture/environments.md` | 环境清单、发布流程 |
| 服务依赖关系 | `architecture/dependencies.md` | 系统间调用关系 |