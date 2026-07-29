# 编码基线

> **维度 2.7**：代码规范、命名约定、扩展机制、最佳实践、测试策略
>
> **本文档职责**：定义本系统的编码规范和 Do/Don't 规则，让 AI 生成的代码与现有代码风格一致
>
> **不在本文档范围**：完整业务场景示例 → `reference-cases.md`；技术选型和架构 → `technical-architecture.md`

---

## 命名规范

> 通用命名规范见 [编码规范](standards/coding.md)。以下仅列出本系统特有的命名约定。

### 类命名（系统特有）

| 后缀 | 角色 | 示例 |
|------|------|------|
| `BizFlowP{编号}Service` | BizFlow Pipeline 节点实现 | `RepayTrialBizFlowP10001Service` |
| `BizFlowPS{编号}Service` | BizFlow Sparkling 相关节点 | `RepayTrialBizFlowPS100031Service` |
| `Process` | 借款试算 Pipeline 节点 | `P110001ConfigsBuildProcess`、`P130001CalcPlansProcess` |

### 数据对象命名（系统特有）

| 后缀 | 用途 | 位置 |
|------|------|------|
| `Bo` | 试算业务对象 | feecalculator-domain |
| `Req` / `Resp` | 请求/响应 DTO | feecalculator-client |
| `Context` | BizFlow 流程上下文 | feecalculator-service |

### 方法命名（系统特有）

没有

---

## 异常处理

> 通用异常规范见 [编码规范](standards/coding.md)。以下为本系统的异常体系实现。

### 异常体系

```
CjjClientException
└── 直接使用字符串消息构造
```

### 错误码分段

没有

> 本系统不使用错误码分段，直接使用 `CjjClientException` + 字符串描述。

### 异常抛出规范（Do / Don't）

没有

> 本系统无统一的异常工具方法，直接 `throw new CjjClientException("消息")`。

---

## 日志规范

> 通用日志规范见 [编码规范](standards/coding.md)。以下为本系统的日志约定。

没有

> 本系统使用标准 `@Slf4j` 日志，配合 `LogMonitorUtils` 做利率差异等监控日志。无特殊差异。

---

## 事务控制

没有

> 本系统为纯计算服务，无 `@Transactional`，无事务需求。

---

## 对象转换

> 通用 MapStruct 规范见 [编码规范](standards/coding.md)。以下为本系统的 Mapper 声明约定。

没有

> 本系统未使用 MapStruct，对象转换通过手动 set 或 Builder 方式。

---

## 扩展机制

### 新增 BizFlow Pipeline 节点

**步骤 1**：在 `service/v3/repaytrial/bizflow/` 或对应包下创建 Service 类

```java
@Service
public class RepayTrialBizFlowP{编号}Service {
    public void execute(OrderRepayBizFlowContext context) {
        // 业务逻辑
    }
}
```

**步骤 2**：在 BizFlow 管理后台注册节点，配置 processName 与代码中的编号对应

**步骤 3**：将节点加入流程编排的 Pipeline 中（管理后台操作）

### 新增数据表（双 ORM 模式）

没有

> 本系统无数据库，不涉及新增数据表。

---

## 注解规范

### 自定义注解

没有

### Spring 注解约定

- Controller：`@RestController`
- 依赖注入使用 `@Autowired` 字段注入
- 配置项使用 `@AppConf` 注解注入远程配置

### Lombok 约定

> 通用 Lombok 规范见 [编码规范](standards/coding.md)。以下为本系统的 Lombok 约定。

没有

> 无特殊差异，使用标准 `@Data`、`@Builder`、`@Slf4j` 等。

### JPA 实体约定

没有

---

## 常见问题

### 问题 1：灰度配置导致新旧路径不一致

**现象**：灰度切换后试算结果不同
**原因**：V3/V4 或 Code/Sparkling 路径计算逻辑有差异
**处理**：确认灰度配置当前值，检查对应路径的计算逻辑

### 问题 2：@AppConf 配置缺失

**现象**：运行时 NullPointerException
**原因**：新增配置项未在 confplus 平台创建
**处理**：先在 confplus 平台创建配置项，再部署代码

---

## 测试策略

### 框架

- JUnit + Spring Boot Test

### 测试模式

1. **启动类排除**：测试 Application 同样排除 DataSourceAutoConfiguration
2. **ActiveProfiles**：使用 `local` profile

---

## 代码风格

> 通用代码风格见 [编码规范](standards/coding.md)。以下为本系统的补充约定。

没有

---

## 相关文档

- [系统结构](structure.md) - 包结构、分层设计
- [技术架构](technical-architecture.md) - 技术选型
- [参考案例](reference-cases.md) - 完整业务场景示例