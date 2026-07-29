# Switch Starter

基于 Spring Boot 的动态特性开关（Feature Toggle）管理框架，支持通过配置中心实时切换功能分支，无需重启应用。

## 简介

Switch Starter 是一个轻量级的功能开关组件库，允许开发者在运行时动态控制代码分支的执行。通过注解驱动的方式，可以方便地实现灰度发布、A/B测试、功能降级等场景。

### 核心特性

- **动态开关管理**: 支持从配置中心实时获取开关值，无需重启应用即可切换功能
- **注解驱动**: 提供 `@Switch`、`@SwitchValue`、`@EnableSwitch` 等注解，简化开发
- **规则引擎**: 支持基于条件规则的分支选择
- **降级策略**: 内置默认值和降级机制，保证系统稳定性
- **性能监控**: 集成指标采集，记录开关执行时间和失败次数
- **数据校验**: 自动校验开关值的数据类型和参数合法性
- **缓存支持**: 内置开关配置缓存，提升性能
- **REST接口**: 提供查询接口，方便运维监控

## 技术栈

- Java 8+
- Spring Boot
- Spring Framework (IoC、AOP)
- Spring CGLIB (动态代理)
- Maven

## 快速开始

### 1. 添加依赖

在项目的 `pom.xml` 中添加依赖：

```xml
<dependency>
    <groupId>cn.caijiajia</groupId>
    <artifactId>switch-starter</artifactId>
    <version>${project.service.release.version}</version>
</dependency>
```

### 2. 启用开关功能

在 Spring Boot 应用的配置类上添加 `@EnableSwitch` 注解：

```java
@SpringBootApplication
@EnableSwitch(basePackages = {"cn.caijiajia"})
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
```

### 3. 定义开关接口

创建带有 `@Switch` 注解的接口：

```java
@Switch
public interface PaymentSwitch {

    @SwitchValue(value = "alipay", isDefault = true)
    String pay(Order order);

    @SwitchValue("wechat")
    String pay(Order order);
}
```

### 4. 配置开关值

在配置中心配置开关值，系统会根据配置动态选择对应的实现分支。

## 使用场景

### 灰度发布
逐步向用户开放新功能，降低发布风险：
```java
@Switch
public interface NewFeatureSwitch {
    @SwitchValue(value = "v2", rule = "user.id % 100 < 10")
    Result processV2(Request req);

    @SwitchValue(value = "v1", isDefault = true)
    Result processV1(Request req);
}
```

### A/B 测试
对比不同实现方案的效果：
```java
@Switch
public interface RecommendSwitch {
    @SwitchValue("algorithm_a")
    List<Product> recommendA(User user);

    @SwitchValue("algorithm_b")
    List<Product> recommendB(User user);
}
```

### 功能降级
在系统压力大时关闭非核心功能：
```java
@Switch
public interface OrderSwitch {
    @SwitchValue(value = "full", isDefault = true)
    Order createOrder(OrderRequest req);

    @SwitchValue("degraded")
    Order createOrderSimple(OrderRequest req);
}
```

### 多租户配置
不同租户使用不同的业务逻辑：
```java
@Switch
public interface TenantSwitch {
    @SwitchValue(value = "tenant_a")
    void processA(Data data);

    @SwitchValue(value = "tenant_b")
    void processB(Data data);
}
```

## 核心注解

### @EnableSwitch
启用开关扫描功能，指定要扫描的包路径。

**参数**:
- `basePackages`: 要扫描的包路径数组

**示例**:
```java
@EnableSwitch(basePackages = {"cn.caijiajia.service", "cn.caijiajia.controller"})
```

### @Switch
标记一个接口为开关接口，系统会为其创建动态代理。

**示例**:
```java
@Switch
public interface MySwitch {
    // 开关方法定义
}
```

### @SwitchValue
标记开关的具体分支实现。

**参数**:
- `value`: 分支名称，对应配置中心的开关值
- `isDefault`: 是否为默认分支（默认为 false）
- `rule`: 条件规则表达式（可选）

**示例**:
```java
@SwitchValue(value = "newImpl", isDefault = false)
String process(String input);
```

### @SwitchConf
标记开关配置类。

### @SwitchElement
标记开关配置类中的配置字段。

## 工作原理

1. **注解扫描**: `@EnableSwitch` 触发 `SwitchRegistrar`，扫描带有 `@Switch` 注解的接口
2. **动态代理**: 为每个开关接口创建 `SwitchFactoryBean`，使用 CGLIB 生成动态代理对象
3. **分支选择**: `SwitchInvocationHandler` 根据配置中心的开关值和规则引擎选择对应的 `@SwitchValue` 实现
4. **配置同步**: `SwitchRepository` 从配置中心轮询获取最新的开关配置
5. **性能监控**: `SwitchMetrics` 记录开关执行时间、失败次数等指标

## REST API

项目提供了 REST 接口用于查询开关状态：

### 获取所有开关配置
```
GET /switch/data/cache
```

### 获取指定开关配置
```
GET /switch/data/cache/{config}
```

### 测试获取开关值
```
GET /switch/data/cache/{config}/test
```

## 项目结构

```
switch-starter/
├── src/main/java/cn/caijiajia/switchs/starter/
│   ├── annotation/           # 注解定义
│   ├── core/                 # 核心实现（注册器、代理、上下文）
│   ├── service/              # 业务服务
│   ├── entity/               # 实体类
│   ├── aspect/               # AOP切面
│   ├── controller/           # REST接口
│   ├── processor/            # Bean后处理器
│   ├── metrics/              # 监控指标
│   ├── exception/            # 异常定义
│   ├── global/               # 全局配置和缓存
│   └── util/                 # 工具类
└── src/main/resources/
    └── META-INF/
        └── spring.factories  # Spring Boot自动配置
```

## 依赖组件

- `cn.caijiajia:framework-starter` - 内部框架基础组件
- `cn.caijiajia:config-starter-core` - 配置中心核心组件
- `cn.caijiajia:metrics-starter` - 指标监控组件

## 常见问题

### Q: 开关配置修改后多久生效？
A: 开关配置通过 `SwitchRepository` 定期从配置中心拉取，具体生效时间取决于配置中心的刷新间隔。

### Q: 如果配置中心不可用会怎样？
A: 系统会使用缓存的配置和默认值降级，保证应用可用性。

### Q: 如何查看当前所有开关的状态？
A: 可以通过 REST 接口 `GET /switch/data/cache` 查询所有缓存的开关配置。

### Q: 是否支持多个默认值？
A: 一个开关方法只能有一个默认分支（`isDefault = true`）。
