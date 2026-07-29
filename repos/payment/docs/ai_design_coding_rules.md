# AI 设计与编码规则手册

> 本文档为AI辅助设计和编码提供系统化的规则指引，确保产出符合团队标准和最佳实践。

---

## 一、设计阶段规则

### 1.1 设计原则

#### 1.1.1 按需设计原则
- **规则**: 按需设计，不要过度设计
- **说明**: 只设计当前需求必需的功能和架构，避免为未来可能的需求预留过多扩展
- **AI执行要点**:
  - 分析需求时，区分"必须实现"和"可能需要"
  - 对于"可能需要"的功能，仅预留接口扩展点，不实现具体逻辑
  - 避免引入工厂模式、策略模式等复杂设计模式，除非当前有明确的多实现需求

#### 1.1.2 参考知识库
- **规则**: 设计时必须参照知识库 `mcp sh_knowledge_base_hub`
- **说明**: 知识库包含组织沉淀的设计模式、最佳实践、技术方案
- **AI执行要点**:
  - 设计前先搜索知识库中的相关内容
  - 优先采用知识库中已验证的设计方案
  - 如有偏离，需在设计文档中说明原因

#### 1.1.3 参考规范文档
- **MySQL开发规范**: https://wiki.caijj.net/pages/viewpage.action?pageId=380053956
- **详细设计模板**: https://wiki.caijj.net/pages/viewpage.action?pageId=380049111
- **AI执行要点**: 数据库设计必须符合MySQL开发规范，详细设计文档必须遵循模板结构

### 1.2 概要设计产出物

#### 1.2.1 业务架构图
- **格式**: Mermaid architecture / Markdown
- **视觉规范**:
  - 当前系统核心功能: 背景色 `#EED8B8`
  - 外部依赖: 背景色 `#A6CCE9`
  - 字体颜色: 黑色
  - 不要体现基础设施（如数据库、缓存等）
- **存放位置**: `docs/outline/mermaid/`
- **AI执行要点**:
  ```mermaid
  graph TB
      A[核心功能]:::core
      B[外部系统]:::external
      classDef core fill:#EED8B8,stroke:#333,color:#000
      classDef external fill:#A6CCE9,stroke:#333,color:#000
  ```

#### 1.2.2 数据模型图
- **格式**: Mermaid erDiagram / Markdown
- **内容要求**:
  - 包含所有实体及其关系
  - 标注主键、外键、索引
  - 标注字段类型和约束
- **存放位置**: `docs/outline/mermaid/`
- **AI执行要点**:
  ```mermaid
  erDiagram
      TABLE1 ||--o{ TABLE2 : "关系说明"
      TABLE1 {
          bigint id PK "主键"
          varchar name "字段说明"
      }
  ```

#### 1.2.3 核心术语列表
- **格式**: Markdown表格
- **内容要求**:
  - 列出所有业务术语及其定义
  - 包含英文缩写和中文全称
  - 说明术语的业务含义和使用场景
- **存放位置**: `docs/outline/`
- **AI执行要点**:
  ```markdown
  | 术语 | 英文 | 说明 | 使用场景 |
  |------|------|------|----------|
  | 联行号 | CNAPS Code | 银行网点唯一标识 | 跨行转账 |
  ```

### 1.3 详细设计产出物

#### 1.3.1 功能时序图
- **格式**: Mermaid sequence / Markdown
- **内容要求**:
  - 包含核心的类（Controller、Service、Repository）
  - 包含数据表的读写操作
  - 包含外部接口调用
  - 标注关键参数和返回值
- **存放位置**: `docs/detail/{功能名}/mermaid/`
- **AI执行要点**:
  ```mermaid
  sequenceDiagram
      participant Controller
      participant Service
      participant Repository
      participant DB
      participant ExternalAPI

      Controller->>Service: 调用方法(参数)
      Service->>Repository: 查询数据
      Repository->>DB: SELECT
      DB-->>Repository: 返回结果
      Service->>ExternalAPI: 调用外部接口
      ExternalAPI-->>Service: 返回响应
      Service-->>Controller: 返回结果
  ```

#### 1.3.2 对外接口文档
- **格式**: Markdown（LLMs友好格式）
- **内容要求**:
  - 接口基本信息（路径、方法、描述）
  - 请求参数（名称、类型、必填、说明、默认值）
  - 响应参数（名称、类型、说明）
  - 响应示例（成功和失败）
  - 错误码说明
- **存放位置**: `docs/detail/{功能名}/`
- **AI执行要点**: 参考详细设计模板中的接口文档格式

#### 1.3.3 数据库表设计
- **产出物**:
  1. SQL DDL语句
  2. 字段说明表格
- **内容要求**:
  - 表名、字段名使用下划线命名
  - 必须包含主键、索引设计
  - 必须包含created_at、updated_at字段（DATETIME类型）
    - created_at: 默认值 CURRENT_TIMESTAMP
    - updated_at: 默认值 CURRENT_TIMESTAMP，自动更新 ON UPDATE CURRENT_TIMESTAMP
  - 逻辑删除使用is_deleted字段（TINYINT，0-正常/1-已删除）
  - 字段必须有COMMENT注释
- **存放位置**: `docs/detail/{功能名}/`
- **AI执行要点**: 严格遵循MySQL开发规范

### 1.4 文档存放规范

```
docs/
├── outline/                    # 概要设计
│   ├── business_architecture.md
│   ├── data_model.md
│   ├── terminology.md
│   └── mermaid/               # 概要设计图
│       ├── architecture.mmd
│       └── er_diagram.mmd
└── detail/                    # 详细设计
    └── {功能名}/
        ├── {功能名}_detail_design.md
        └── mermaid/           # 详细设计图
            ├── sync_flow.mmd
            └── query_flow.mmd
```

---

## 二、编码阶段规则

### 2.1 技术选型规范

#### 2.1.1 日志框架
- **规则**: 日志直接使用 `Slf4j`
- **AI执行要点**:
  ```java
  import lombok.extern.slf4j.Slf4j;

  @Slf4j
  public class XxxService {
      public void method() {
          log.info("日志信息");
          log.error("错误信息", exception);
      }
  }
  ```

#### 2.1.2 对象转换
- **规则**: 对象转换使用 `MapStruct`
- **禁止**: 使用 `BeanUtils.copyProperties()`
- **AI执行要点**:
  ```java
  @Mapper(componentModel = "spring")
  public interface XxxConverter {
      XxxConverter INSTANCE = Mappers.getMapper(XxxConverter.class);

      XxxVO toVO(XxxPO po);
      List<XxxVO> toVOList(List<XxxPO> poList);
  }
  ```

#### 2.1.3 单元测试
- **规则**: 单元测试使用 `JUnit4`
- **AI执行要点**:
  ```java
  import org.junit.Test;
  import org.junit.runner.RunWith;
  import org.mockito.InjectMocks;
  import org.mockito.Mock;
  import org.mockito.junit.MockitoJUnitRunner;

  @RunWith(MockitoJUnitRunner.class)
  public class XxxServiceTest {
      @Mock
      private XxxRepository xxxRepository;

      @InjectMocks
      private XxxService xxxService;

      @Test
      public void testMethod() {
          // 测试逻辑
      }
  }
  ```

### 2.2 代码规范

#### 2.2.1 Lombok使用规范
- **规则**: 使用 `@Getter` 和 `@Setter`，不要使用 `@Data`
- **原因**: `@Data` 包含 `@ToString`、`@EqualsAndHashCode` 等，可能导致循环引用问题
- **AI执行要点**:
  ```java
  @Getter
  @Setter
  public class XxxBO {
      private Long id;
      private String name;
  }
  ```

#### 2.2.2 常量定义规范
- **规则**: 不要定义常量，尽量定义枚举
- **原因**: 枚举提供类型安全和更好的语义
- **AI执行要点**:
  ```java
  // 错误示例
  public static final String STATUS_ACTIVE = "A";
  public static final String STATUS_INACTIVE = "I";

  // 正确示例
  public enum StatusEnum {
      ACTIVE("A", "正常"),
      INACTIVE("I", "失效");

      private final String code;
      private final String desc;

      // 构造函数和getter
  }
  ```

#### 2.2.3 接口参数校验
- **规则**: 接口参数必须增加 `@Valid` 和 `@RequestBody`
- **AI执行要点**:
  ```java
  @PostMapping("/api/xxx")
  public Result<XxxVO> create(@Valid @RequestBody XxxRequest request) {
      // 业务逻辑
  }
  ```

#### 2.2.4 异常处理规范
- **规则**: 接口不要有 `try-catch`，系统框架有全局异常处理
- **例外**: Repository层和外部调用可以捕获特定异常
- **AI执行要点**:
  ```java
  // Controller和Service层 - 不要try-catch
  public Result<XxxVO> method() {
      // 直接抛出异常，由全局异常处理器处理
      if (condition) {
          throw new BusinessException("错误信息");
      }
      return Result.success(data);
  }
  ```

### 2.3 分层架构规范

#### 2.3.1 Controller层
- **职责**: 参数校验、调用Service、返回结果
- **规范**:
  - 使用 `@RestController` 或 `@Controller`
  - 使用 `@Valid` 校验参数
  - 不包含业务逻辑
  - 不直接调用Repository

#### 2.3.2 Service层
- **职责**: 业务逻辑处理、事务控制
- **规范**:
  - 使用 `@Service` 注解
  - 事务注解必须指定事务管理器: `@Transactional(transactionManager = PaymentConstants.TRANSACTION_MANAGER_PAYMENT)`
  - 可以调用多个Repository
  - 可以调用外部接口

#### 2.3.3 Repository层
- **职责**: 数据访问
- **规范**:
  - **不用单独增加包**（直接放在对应模块下）
  - PO对象参照 `TransLogXdPo`
  - Mapper接口参照 `TransLogMapper`
  - 使用MyBatis注解或XML配置

### 2.4 模块化规范

#### 2.4.1 对外接口定义
- **规则**: 对外提供的对象定义参照 `UserPayFormReq`，保存在 `common` 模块
- **要求**:
  - 增加注解验证（`@NotNull`、`@NotBlank` 等）
  - 需要定义FeignClient，参照 `PaymentFeignClient`
- **AI执行要点**:
  ```java
  // common模块 - 请求对象
  @Getter
  @Setter
  public class XxxRequest {
      @NotNull(message = "ID不能为空")
      private Long id;

      @NotBlank(message = "名称不能为空")
      private String name;
  }

  // feignclient模块 - Feign接口
  @FeignClient(name = "payment-service")
  public interface XxxFeignClient {
      @PostMapping("/api/xxx")
      Result<XxxVO> create(@Valid @RequestBody XxxRequest request);
  }
  ```

### 2.5 特殊场景规范

#### 2.5.1 Job开发规范
- **告警**: Job失败自身可以告警
- **业务告警**: 业务代码增加告警使用 `MetricsLogger.logJson`
- **AI执行要点**:
  ```java
  @Slf4j
  @Service
  @JobInfo(jobName = "xxxJob")
  public class XxxJob extends JobExecutor {
      @Override
      public JobResult execute(String externalData) {
          try {
              // 业务逻辑

              // 业务告警
              MetricsLogger.logJson("job_xxx_metric",
                  ImmutableMap.of("count", count, "status", "success"));

              return new JobResult(JobCodeMessages.SUCCESS_CODE, "成功");
          } catch (Exception e) {
              log.error("Job执行失败", e);
              // Job框架会自动告警
              return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE,
                  "失败: " + e.getMessage());
          }
      }
  }
  ```

#### 2.5.2 外部接口调用规范
- **规则**: 调用外部支付接口参照 `payGatewayAdaptor.sendMsg`，走网关
- **AI执行要点**:
  ```java
  @Autowired
  private PayGatewayAdaptor payGatewayAdaptor;

  public XxxResponse callExternalApi(XxxRequest request) {
      String requestJson = JSON.toJSONString(request);

      XxxResponse response = payGatewayAdaptor.sendMsg(
          channelCode,              // 渠道代码
          BizTypeEnumV2.XXX,       // 业务类型枚举
          requestJson,              // 请求JSON
          XxxResponse.class         // 响应类型
      );

      return response;
  }
  ```

---

## 三、质量保障规则

### 3.1 单元测试规范

#### 3.1.1 测试覆盖率要求
- **核心Service层**: 测试覆盖率 ≥ 80%
- **Repository层**: 关键查询方法需要测试
- **Controller层**: 可选（有集成测试即可）

#### 3.1.2 测试用例设计
- **正常场景**: 测试正常业务流程
- **异常场景**: 测试参数校验、业务异常
- **边界场景**: 测试空值、边界值

#### 3.1.3 Mock使用规范
- **Mock外部依赖**: Repository、外部接口
- **不Mock被测对象**: Service本身不Mock
- **AI执行要点**:
  ```java
  @Test
  public void testSaveData_success() {
      // Given
      XxxPO po = new XxxPO();
      when(xxxRepository.insert(any())).thenReturn(1);

      // When
      int result = xxxService.saveData(po);

      // Then
      assertEquals(1, result);
      verify(xxxRepository, times(1)).insert(any());
  }
  ```

### 3.2 代码审查要点

#### 3.2.1 设计审查
- [ ] 是否符合按需设计原则
- [ ] 是否参考了知识库和规范文档
- [ ] 数据库设计是否符合MySQL规范
- [ ] 接口设计是否完整清晰

#### 3.2.2 代码审查
- [ ] 是否遵循分层架构规范
- [ ] 是否使用了正确的技术选型
- [ ] 是否有充分的单元测试
- [ ] 是否有适当的日志和告警

---

## 四、AI执行检查清单

### 4.1 设计阶段检查清单

**概要设计**:
- [ ] 已生成业务架构图（Mermaid格式，颜色符合规范）
- [ ] 已生成数据模型图（Mermaid erDiagram格式）
- [ ] 已生成核心术语列表（Markdown表格）
- [ ] 文档已存放在 `docs/outline/` 目录

**详细设计**:
- [ ] 已生成功能时序图（包含类、表、外部接口）
- [ ] 已生成对外接口文档（包含请求/响应/错误码）
- [ ] 已生成数据库DDL和字段说明
- [ ] 文档已存放在 `docs/detail/{功能名}/` 目录

**设计质量**:
- [ ] 已参考知识库 `mcp sh_knowledge_base_hub`
- [ ] 数据库设计符合MySQL开发规范
- [ ] 遵循按需设计原则，无过度设计

### 4.2 编码阶段检查清单

**技术选型**:
- [ ] 日志使用Slf4j（`@Slf4j`注解）
- [ ] 对象转换使用MapStruct
- [ ] 单元测试使用JUnit4

**代码规范**:
- [ ] Lombok使用`@Getter/@Setter`，不使用`@Data`
- [ ] 使用枚举代替常量
- [ ] 接口参数有`@Valid @RequestBody`
- [ ] 接口层无try-catch（依赖全局异常处理）

**分层架构**:
- [ ] Controller只做参数校验和调用Service
- [ ] Service包含业务逻辑，事务注解指定事务管理器
- [ ] Repository不单独建包，PO和Mapper参照示例

**模块化**:
- [ ] 对外接口定义在common模块，有注解验证
- [ ] 已定义FeignClient接口

**特殊场景**:
- [ ] Job使用MetricsLogger记录业务指标
- [ ] 外部接口调用使用payGatewayAdaptor.sendMsg

### 4.3 质量保障检查清单

**单元测试**:
- [ ] 核心Service层测试覆盖率 ≥ 80%
- [ ] 测试用例覆盖正常、异常、边界场景
- [ ] 正确使用Mock，不Mock被测对象

**文档完整性**:
- [ ] 设计文档完整（概要+详细）
- [ ] 接口文档清晰（参数+响应+错误码）
- [ ] 数据库文档完整（DDL+字段说明）

---

## 五、常见问题与最佳实践

### 5.1 设计阶段常见问题

**Q1: 什么情况下需要使用工厂模式或策略模式？**
- A: 只有当前已有2个以上实现时才使用，否则直接实现即可，预留扩展接口

**Q2: 数据库表是否需要预留扩展字段？**
- A: 不需要。按需设计，需要时再加字段（通过ALTER TABLE）

**Q3: 是否需要设计缓存方案？**
- A: 只有明确的性能需求时才设计缓存，否则先实现基本功能

### 5.2 编码阶段常见问题

**Q1: 什么时候可以使用try-catch？**
- A: Repository层捕获数据库异常、外部接口调用捕获网络异常，其他层不使用

**Q2: 事务注解为什么要指定事务管理器？**
- A: 系统可能有多个数据源，必须明确指定事务管理器避免混乱

**Q3: 为什么不使用@Data注解？**
- A: @Data包含@ToString和@EqualsAndHashCode，在关联对象时可能导致循环引用和性能问题

### 5.3 最佳实践总结

1. **设计先行**: 先完成详细设计并Review，再开始编码
2. **测试驱动**: 先写测试用例，再写实现代码
3. **小步迭代**: 每完成一个功能点就提交，不要积累大量代码
4. **及时沟通**: 遇到设计或技术问题及时与团队沟通
5. **文档同步**: 代码变更后及时更新设计文档

---

**文档版本**: v1.0
**最后更新**: 2026-02-03
**维护团队**: Payment Team
**适用范围**: AI辅助设计与编码
