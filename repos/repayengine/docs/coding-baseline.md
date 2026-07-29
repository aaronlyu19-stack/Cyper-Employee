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
| Performer | 扣款执行器（策略模式） | PaymentRepayPerformerImpl、WeChatRepayPerformerImpl |
| Client | 外部系统 Feign 封装 | LoanCoreClient、PaymentClient、FeecalculatorClient |
| BizFlow | BizFlow 流程定义 | heavyAssetV4RepayApplyBizFlow |
| P + 6位编码 | BizFlow 流程节点 Bean | P000000、P010002S3、PH040001 |
| Tool | 工具/转换类 | RepayTrialV3Tool |
| Handler | 事件处理器 | RebateHandleJob、RefundHandleJob |

### 数据对象命名（系统特有）

| 前缀/后缀 | 用途 | 位置 |
|-----------|------|------|
| T + 实体名 | MyBatis DTO（数据库映射对象） | repayengine-repository/dto/ |
| Context | 业务上下文对象 | repayengine-domain/context/ |
| Bill | 单据领域对象 | repayengine-domain/bill/ |
| IPayTool | 支付工具接口及实现 | repayengine-domain/bo/paytool/ |

### 方法命名（系统特有）

| 前缀 | 用途 | 示例 |
|------|------|------|
| deal | 处理核心业务逻辑 | dealRepay、dealDeductResult |
| pre | 前置处理/校验 | preRepayApply、preCheck |
| post | 后置处理 | postRepayApply |
| refresh | 补充/刷新数据 | refreshRepayDetail、refreshStageOrderInfo |
| convert2 | 对象转换 | convert2RepayTrialReqV3 |
| check | 校验 | checkRebateEventRule、checkCondition |

---

## 异常处理

> 通用异常规范见 [编码规范](standards/coding.md)。以下为本系统的异常体系实现。

### 异常体系

```
RepayException / BusinessException
├── errorCode (int)    ← ErrorCode 中定义
└── errorMsg (String)  ← 具体错误描述
```

### 错误码分段

| 段 | 范围 | 领域 |
|------|------|------|
| 还款申请 | 5010-5019 | 订单/分期状态校验、还款金额校验 |
| 扣款处理 | 5020-5029 | 扣款单状态、支付工具校验 |

### 关键错误码

| 错误码 | 说明 |
|--------|------|
| 5011 | 暂不支持多笔订单还款 |
| 5012 | 订单状态有误（分期计划在还款中） |
| 5014 | 还款请求金额检查未通过 |
| 5021 | 扣款单状态有误 |

---

## 日志规范

> 通用日志规范见 [编码规范](standards/coding.md)。以下为本系统的日志约定。

```java
// DO: @Slf4j + 参数化占位符
@Slf4j
public class RepayApplyBizFlowService {
    log.info("还款申请处理，repayApplyNo：{}, uid：{}", repayApplyNo, uid);
    log.error("扣款失败，deductBillNo：{}", deductBillNo, e);
}

// DON'T: 字符串拼接
log.info("还款申请处理，repayApplyNo：" + repayApplyNo);  // ❌
```

---

## 事务控制

```java
// 本系统通过多数据源隔离事务，从库（databases[3]）显式禁用事务
// caijiajia.db.databases[3].transaction.enable=false

// DO: 在 Service 核心方法上声明事务
@Transactional(rollbackFor = Exception.class)
public void submitRepayApply(...) { ... }

// DON'T: 在只读查询方法上声明写事务
@Transactional  // ❌ 查询方法不需要写事务
public RepayApply queryRepayApply(...) { ... }
```

---

## 对象转换

> 通用 MapStruct 规范见 [编码规范](standards/coding.md)。以下为本系统的对象转换约定。

**MapStruct**（新代码推荐）：
```java
// DO: MapStruct 编译期生成
@Mapper
public interface RepayApplyConverter {
    RepayApplyConverter INSTANCE = Mappers.getMapper(RepayApplyConverter.class);
    TRepayApply toDTO(RepayApplyContext context);
}
```

**ModelMapper**（旧代码遗留）：
```java
// 旧代码使用 ModelMapper（运行时反射），新代码应使用 MapStruct
// repayengine-util 模块中的 ModelMapper 配置
```

---

## 扩展机制

### 新增 Performer（支付工具执行器）

**步骤 1**：在 PayType 枚举中新增支付工具类型

```java
public enum PayType {
    EXISTING_PAY,
    NEW_PAY,      // ← 新增
    ;
}
```

**步骤 2**：实现 IPayTool 接口

```java
// 在 repayengine-domain/bo/paytool/ 下新增
public class NewPayTool implements IPayTool {
    // 封装支付工具特性
}
```

**步骤 3**：实现 Performer

```java
@Component
public class NewPayRepayPerformerImpl implements IRepayPerformer {
    // 实现扣款执行逻辑
}
```

**步骤 4**：在 PayToolsHandler 中注册分发（关键！遗漏则新 Performer 不会被调用）

### 新增 BizFlow 流程节点

**步骤 1**：实现流程节点 Bean

```java
@Component("P新编码")
public class P新编码 implements ProcessNode {
    // 实现节点逻辑
}
```

**步骤 2**：在 RepayBizFlowProcessNodeBeanFactory 中注册节点 Bean

**步骤 3**：在 BizFlow 流程配置中编排节点执行顺序

### 新增数据表

| 步骤 | 文件 | 位置 |
|------|------|------|
| 1 | DTO 对象（T 前缀） | `repayengine-repository/dto/` |
| 2 | MyBatis Mapper XML | `repayengine-repository/resources/mapper/` |
| 3 | Mapper Java 接口 | `repayengine-repository/mapper/` |
| 4 | 从库 Mapper（如需） | `repayengine-repository/slaveMapper/` 或 `slaver/mapper/` |
| 5 | Repository 封装（可选） | `repayengine-repository/repository/` |

---

## 注解规范

### Spring 注解约定

- Controller：`@RestController`
- Service：`@Service`
- 依赖注入：`@Autowired` 字段注入（系统现有风格）
- BizFlow 节点：`@Component("P节点编码")`

### Lombok 约定

> 通用 Lombok 规范见 [编码规范](standards/coding.md)。以下为本系统的 Lombok 约定。

```java
// DO: DTO 使用 @Data
@Data
public class TRepayApply {
    private Long id;
    private String repayApplyNo;
    // ...
}

// DO: 领域对象使用 @Getter @Setter
@Getter
@Setter
public class DeductBill {
    // ...
}
```

---

## 常见问题

### 问题 1：乐观锁字段不一致

**现象**：部分实体使用 `edtion`（拼写错误），部分使用 `edition`
**原因**：历史遗留拼写错误
**处理**：新代码使用 `edition`，旧代码保持 `edtion` 不改动（避免引入数据库 DDL 变更）

### 问题 2：Mapper 路由错误

**现象**：查询走了主库、或写操作走了从库
**原因**：Mapper 接口放错了包路径
**处理**：严格按照 4 级 Mapper 包路径放置（mapper=主库读写、slaveMapper=从库只读、master.mapper=Job 主库、slaver.mapper=Job 从库）

### 问题 3：BizFlow 节点未注册

**现象**：新增的流程节点不被执行
**原因**：未在 RepayBizFlowProcessNodeBeanFactory 注册
**处理**：确保节点 Bean 名称符合命名规范，并在工厂类中注册

---

## 测试策略

没有。系统当前无单元测试覆盖。

---

## 代码风格

> 通用代码风格见 [编码规范](standards/coding.md)。以下为本系统的补充约定。

| 项 | 规范 |
|------|------|
| 金额单位 | 分（Integer/Long），不使用 BigDecimal 元 |
| 乐观锁 | 实体字段 edtion/edition + 数据库 WHERE 条件 |
| 配置管理 | @AppConf 注解注入，支持动态更新 |
| Bean 映射 | 新代码用 MapStruct，旧代码 ModelMapper 不改动 |

---

## 相关文档

- [系统结构](structure.md) - 包结构、分层设计
- [技术架构](technical-architecture.md) - 技术选型
- [参考案例](reference-cases.md) - 完整业务场景示例