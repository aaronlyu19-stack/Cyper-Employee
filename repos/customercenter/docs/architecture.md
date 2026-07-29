# 客户中心系统架构设计

## 系统架构概览

客户中心系统采用微服务架构设计，基于 Spring Boot 和 Spring Cloud 构建，提供客户信息管理和银行卡管理的核心服务。

### 整体架构图

```
┌─────────────────────────────────────────────────────────────┐
│                    客户中心系统架构                            │
├─────────────────────────────────────────────────────────────┤
│  API Gateway / Load Balancer                                │
├─────────────────────────────────────────────────────────────┤
│                   应用层 (Application Layer)                 │
│  ┌─────────────────┐  ┌─────────────────┐                   │
│  │  Customer API   │  │  Operation API  │                   │
│  │   Controller    │  │   Controller    │                   │
│  └─────────────────┘  └─────────────────┘                   │
├─────────────────────────────────────────────────────────────┤
│                   业务层 (Business Layer)                    │
│  ┌─────────────────┐  ┌─────────────────┐                   │
│  │  Customer       │  │  Card           │                   │
│  │  Service        │  │  Service        │                   │
│  └─────────────────┘  └─────────────────┘                   │
├─────────────────────────────────────────────────────────────┤
│                   数据访问层 (Data Access Layer)              │
│  ┌─────────────────┐  ┌─────────────────┐                   │
│  │  Customer       │  │  Card           │                   │
│  │  Repository     │  │  Repository     │                   │
│  └─────────────────┘  └─────────────────┘                   │
├─────────────────────────────────────────────────────────────┤
│                   数据层 (Data Layer)                        │
│  ┌─────────────────────────────────────────────────────────┐│
│  │                MySQL Database                           ││
│  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐      ││
│  │  │ Customer    │  │    Card     │  │   Other     │      ││
│  │  │   Tables    │  │   Tables    │  │   Tables    │      ││
│  │  └─────────────┘  └─────────────┘  └─────────────┘      ││
│  └─────────────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────────────┘
```

## 模块架构设计

### 1. 分层架构

#### 表现层 (Presentation Layer)

-   **Controller**: 处理 HTTP 请求，参数验证，响应格式化
-   **DTO**: 数据传输对象，用于 API 接口数据交换
-   **VO**: 视图对象，用于前端展示

#### 业务层 (Business Layer)

-   **Service**: 业务逻辑处理，事务管理
-   **BO**: 业务对象，封装业务逻辑
-   **EventBuilder**: 事件构建器，用于业务事件发布

#### 数据访问层 (Data Access Layer)

-   **Repository**: 数据访问接口
-   **Mapper**: MyBatis 映射器
-   **PO**: 持久化对象，对应数据库表结构

### 2. 模块依赖关系

```
customercenter-bootstrap
    ├── customercenter (核心业务)
    │   ├── customercenter-common
    │   └── customercenter-base
    └── customercenter-operation (运营管理)
        ├── customercenter-common
        └── customercenter-feignclient
```

## 数据模型设计

### 1. 客户信息数据模型

#### 核心实体关系图

```
┌─────────────────────┐
│  customer_main_info │ (客户主信息)
│  ├── id (PK)        │
│  ├── uid            │
│  ├── customer_no    │
│  ├── name           │
│  ├── certificate_no │
│  └── ...            │
└─────────────────────┘
           │
           │ 1:N
           ▼
┌─────────────────────┐
│customer_channel_info│ (渠道信息)
│  ├── id (PK)        │
│  ├── uid (FK)       │
│  ├── customer_no    │
│  ├── channel        │
│  └── ...            │
└─────────────────────┘

┌─────────────────────┐
│customer_contact_info│ (联系人信息)
│  ├── id (PK)        │
│  ├── uid (FK)       │
│  ├── customer_no    │
│  └── ...            │
└─────────────────────┘

┌─────────────────────┐
│ customer_work_info  │ (工作信息)
│  ├── id (PK)        │
│  ├── uid (FK)       │
│  ├── customer_no    │
│  └── ...            │
└─────────────────────┘
```

#### 数据表设计原则

1. **表分离设计**: 按业务领域将客户信息分离到不同表中
2. **统一主键**: 使用 uid 作为业务主键关联各表
3. **审计字段**: 所有表包含 created_at、updated_at 时间戳
4. **索引优化**: 在查询频繁的字段上建立索引
5. **软删除**: 支持逻辑删除，保留历史数据

### 2. 银行卡数据模型

```
┌─────────────────────┐
│       card          │ (银行卡主表)
│  ├── id (PK)        │
│  ├── uid (FK)       │
│  ├── card_no        │
│  ├── card_type      │
│  └── ...            │
└─────────────────────┘
           │
           │ N:1
           ▼
┌─────────────────────┐
│     card_bin        │ (卡BIN信息)
│  ├── id (PK)        │
│  ├── card_bin       │
│  ├── bank_name      │
│  └── ...            │
└─────────────────────┘

┌─────────────────────┐
│   card_backup       │ (卡备份表)
│  ├── id (PK)        │
│  ├── uid (FK)       │
│  ├── card_no        │
│  └── ...            │
└─────────────────────┘
```

## 业务流程设计

### 1. 客户创建流程

```
开始 → 参数验证 → 预创建检查 → 创建主信息 → 创建渠道信息 → 创建扩展信息 → 发布事件 → 结束
  │        │           │           │           │           │           │
  ▼        ▼           ▼           ▼           ▼           ▼           ▼
验证失败  数据校验     重复检查    主表插入    渠道表插入   其他表插入   事件通知
  │        │           │           │           │           │           │
  └────────┴───────────┴───────────┴───────────┴───────────┴───────────┘
                                异常回滚
```

#### 核心服务协作

```java
CustomerServiceImpl
    ├── preCreate() - 预创建验证
    │   ├── CustomerDataCheckPreProcess - 数据验证
    │   └── 重复性检查
    ├── create() - 客户创建
    │   ├── ICustomerMainService.createCustomer() - 主信息
    │   ├── ICustomerChannelService.create() - 渠道信息
    │   ├── ICustomerContactService.create() - 联系人信息
    │   ├── ICustomerWorkService.create() - 工作信息
    │   └── CustomerEventBuilder.build() - 事件构建
    └── 事务管理
```

### 2. 银行卡管理流程

```
卡片操作 → 卡BIN识别 → 客户验证 → 卡片处理 → 更新状态 → 返回结果
   │          │          │          │          │          │
   ▼          ▼          ▼          ▼          ▼          ▼
 新增/更新   BIN查询    客户校验   插入/更新   状态维护   响应数据
```

#### 卡片服务架构

```java
CardService
    ├── dealPutCard() - 卡片处理入口
    │   ├── updateCard() - 更新已有卡片
    │   └── insertCard() - 新增卡片
    ├── buildCard() - 构建卡片对象
    ├── handleCardInfoUpdate() - 卡片信息更新
    └── fillRelationByAsset() - 关联信息填充
```

## 技术架构设计

### 1. 框架选型

#### 核心框架

-   **Spring Boot 2.x**: 微服务基础框架
-   **Spring Cloud**: 微服务治理
-   **MyBatis**: 数据持久化框架
-   **Maven**: 项目构建管理

#### 工具库选型

-   **MapStruct**: 对象映射，编译时生成，性能优异
-   **Guava**: Google 核心库，提供集合、缓存等工具
-   **Hutool**: 国产工具库，简化开发
-   **Commons Lang3**: Apache 通用工具库

### 2. 设计模式应用

#### Repository 模式

```java
// 数据访问层抽象
public interface CustomerMainRepo {
    CustomerMainInfo getByUid(String uid);
    void insert(CustomerMainInfo info);
    void update(CustomerMainInfo info);
}
```

#### Builder 模式

```java
// 事件构建器
public class CustomerEventBuilder {
    public static CustomerEvent build(CustomerInfo info) {
        return CustomerEvent.builder()
            .uid(info.getUid())
            .eventType("CUSTOMER_CREATED")
            .build();
    }
}
```

#### Template Method 模式

```java
// 客户信息基类
public abstract class CustomerInfoBaseBo {
    protected abstract void validate();
    protected abstract void process();

    public final void execute() {
        validate();
        process();
    }
}
```

### 3. 异常处理设计

#### 统一异常处理

```java
@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(BusinessException e) {
        return ResponseEntity.badRequest()
            .body(ErrorResponse.of(e.getCode(), e.getMessage()));
    }
}
```

#### 异常分类

-   **BusinessException**: 业务异常
-   **ValidationException**: 参数验证异常
-   **SystemException**: 系统异常
-   **DataException**: 数据异常

## 性能优化设计

### 1. 数据库优化

#### 索引策略

```sql
-- 客户主信息表索引
CREATE INDEX idx_customer_no ON customer_main_info(customer_no);
CREATE INDEX idx_certificate_no ON customer_main_info(certificate_no);
CREATE INDEX idx_uid ON customer_main_info(uid);

-- 银行卡表索引
CREATE INDEX idx_card_no ON card(card_no);
CREATE INDEX idx_uid_card ON card(uid);
```

#### 分页查询

```java
// 使用PageHelper进行分页
PageHelper.startPage(pageNum, pageSize);
List<CustomerInfo> customers = customerRepo.selectByCondition(condition);
PageInfo<CustomerInfo> pageInfo = new PageInfo<>(customers);
```

### 2. 缓存策略

#### 本地缓存

-   使用 Guava Cache 缓存热点数据
-   卡 BIN 信息缓存
-   枚举配置缓存

#### 分布式缓存

-   Redis 缓存用户会话
-   客户基本信息缓存
-   接口响应缓存

### 3. 异步处理

#### 事件驱动

```java
@EventListener
@Async
public void handleCustomerCreatedEvent(CustomerCreatedEvent event) {
    // 异步处理客户创建后续操作
    notificationService.sendWelcomeMessage(event.getUid());
    statisticsService.updateCustomerCount();
}
```

## 安全设计

### 1. 数据安全

-   敏感信息加密存储
-   数据脱敏处理
-   访问权限控制

### 2. 接口安全

-   参数验证
-   防重放攻击
-   限流控制

### 3. 审计日志

-   操作日志记录
-   数据变更追踪
-   异常监控告警

## 扩展性设计

### 1. 模块化设计

-   按业务领域划分模块
-   接口与实现分离
-   依赖注入管理

### 2. 配置化设计

-   业务规则配置化
-   参数外部化配置
-   多环境配置支持

### 3. 插件化架构

-   SPI 机制支持
-   业务扩展点设计
-   第三方服务集成

---

## 文档版本信息

-   文档版本：1.0.0
-   最后更新：2025 年 10 月
-   负责人：吕旭东、林选伟
