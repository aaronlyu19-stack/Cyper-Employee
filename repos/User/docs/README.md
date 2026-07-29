# 用户服务（User）知识库

> 本文档为用户服务（User）的知识库索引，包含系统文档和功能文档两部分。

---

## 功能文档索引

> 功能文档由 `/doc-create` Skill 生成，记录各功能/接口的详细流程、参数、返回值。

| 功能名称 | 逻辑文档 | 接口文档 | 说明 |
|---------|---------|---------|------|
| 获取推荐位开关的值 | [推荐位开关](current/推荐位开关.md) | [推荐位开关接口](current/推荐位开关接口.md) | |
| 打开推荐位开关 | [推荐位开关](current/推荐位开关.md) | [推荐位开关接口](current/推荐位开关接口.md) | |
| 用户信息查询 | [用户信息查询](current/用户信息查询.md) | [用户信息查询接口](current/用户信息查询接口.md) | |
| unionId查询用户信息 | [微信登录](current/微信登录.md) | [微信登录接口](current/微信登录接口.md) | |
| unionId查询绑定信息 | [微信登录](current/微信登录.md) | [微信登录接口](current/微信登录接口.md) | |
| 通过uid查询微信绑定列表 | [微信登录](current/微信登录.md) | [微信登录接口](current/微信登录接口.md) | |
| 微信注册 | [微信登录](current/微信登录.md) | [微信登录接口](current/微信登录接口.md) | |
| 微信登陆解除绑定接口 | [微信登录](current/微信登录.md) | [微信登录接口](current/微信登录接口.md) | |

---

## 文档结构（8 维度）

| 维度 | 文档 | 状态 | 说明 |
|------|------|------|------|
| 2.1 系统概览 | [overview.md](overview.md) | 已生成 | 系统定位、核心能力、技术栈、数据规模 |
| 2.2 系统结构 | [structure.md](structure.md) | 已生成 | 模块划分、包结构、依赖关系 |
| 2.3 技术架构 | [technical-architecture.md](technical-architecture.md) | 已生成 | 分层设计、技术选型、双写迁移架构 |
| 2.4 业务模型 | [business-model.md](business-model.md) | 已生成 | 领域模型、状态机、业务流程 |
| 2.5 数据关系 | [data-relationships.md](data-relationships.md) | 已生成 | 表结构、数据字典、表关系图 |
| 2.6 约束 | [constraints.md](constraints.md) | 已生成 | 技术约束、业务约束、变更约束 |
| 2.7 编码基线 | [coding-baseline.md](coding-baseline.md) | 已生成 | DAO 代理、双写工具、渠道隔离规范 |
| 2.8 参考案例 | [reference-cases.md](reference-cases.md) | 已生成 | 双写迁移、多数据源路由、手机号清洗 |

---

## 快速导航

### 了解系统

- **系统是什么？** → [overview.md](overview.md)
- **代码在哪？** → [structure.md](structure.md)
- **怎么设计的？** → [technical-architecture.md](technical-architecture.md)

### 开发指南

- **业务怎么流转？** → [business-model.md](business-model.md)
- **数据怎么存储？** → [data-relationships.md](data-relationships.md)
- **有什么约束？** → [constraints.md](constraints.md)
- **怎么写代码？** → [coding-baseline.md](coding-baseline.md)
- **怎么参考实现？** → [reference-cases.md](reference-cases.md)

### 功能开发

- **开发新功能** → 使用 `/doc-create` Skill 生成功能文档
- **查看接口流程** → 见上方功能文档索引

---

## 知识库维护

- **生成系统文档**：使用 `/doc-system` Skill
- **生成功能文档**：使用 `/doc-create` Skill
- **更新已有文档**：使用 `/doc-system --force` 强制重新生成