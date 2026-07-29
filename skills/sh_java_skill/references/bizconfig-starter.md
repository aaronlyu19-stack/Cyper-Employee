# Bizconfig Starter

## 项目简介

bizconfig-starter 是一个成熟的生产级配置管理框架，专为数禾科技微服务生态设计，提供动态业务配置、规则引擎、版本管理和多级缓存等核心能力。

### 核心特性

- **动态配置管理**：从集中式配置服务加载和刷新业务配置
- **规则引擎支持**：支持基于条件的配置值选择（A/B 测试、特性开关）
- **多应用配置**：支持从多个应用加载配置
- **智能缓存**：本地多级缓存，支持 TTL 和自动刷新
- **配置版本管理**：版本感知的配置变更追踪
- **冷热数据分离**：优化常用/非常用配置的加载策略
- **元数据驱动**：使用注解的类型安全配置模型
- **热更新**：长轮询实现配置实时更新

## 技术栈

- **框架**：Spring Boot + Spring Cloud OpenFeign
- **构建工具**：Maven
- **Java 版本**：1.8+
- **核心依赖**：
    - Caffeine（高性能缓存）
    - FastJSON（JSON 序列化）
    - Apache Commons Lang3
    - CGLib（动态代理）

## 快速开始

### Maven 依赖

```xml
<dependency>
    <groupId>cn.caijiajia</groupId>
    <artifactId>bizconfig-starter</artifactId>
</dependency>
```

### 配置属性

在 `application.properties` 或 `application.yml` 中配置：

```properties
# 缓存配置
biz.starter.maxSize=1000                              # 最大缓存配置数量
biz.starter.writeAfterExpire=60                       # 缓存过期时间（秒）
biz.starter.notFoundConfigTtl=3600                    # 未找到配置的缓存时间（秒）

# 加载策略
caijiajia.configservice.bizconfig.fullload=true       # 是否全量加载（true=全量，false=按需）
```

## 三大核心模块

### 1. 业务配置模块（Business Configuration）

复杂的、元数据驱动的业务配置管理。

#### 使用方式

```java
// 1. 定义配置模型
@BizMetadata(metadataId = "USER_LEVEL_CONFIG")
public class UserLevelConfig {
    @Unique
    private String userId;
    private Integer level;
    private List<String> permissions;
}

// 2. 获取配置
@Autowired
private BizConfigService bizConfigService;

// 根据唯一键查询
UserLevelConfig config = bizConfigService.getConfigByUnique(
    UserLevelConfig.class,
    "userId",
    "user123"
);

// 根据条件查询多个
List<UserLevelConfig> configs = bizConfigService.getConfigByCondition(
    UserLevelConfig.class,
    condition -> condition.getLevel() > 5
);
```

#### 核心组件

- `@BizMetadata`：标记类为元数据驱动的配置目标
- `@Unique`：标记字段为唯一标识符
- `BizConfigService`：业务配置服务层
- `MetadataCache`：元数据缓存，支持延迟加载和嵌套配置

### 2. 简易业务配置模块（Simple Business Configuration）

轻量级的键值对配置管理。

#### 使用方式

```java
@Autowired
private SimbusinessService simbusinessService;

// 获取配置值，带默认值
String value = simbusinessService.getValue(
    "FEATURE_SWITCH",
    "defaultValue"
);

// 执行规则引擎获取配置
String ruleValue = simbusinessService.executeRule(
    "AB_TEST_CONFIG",
    ruleParams
);

// 动态注入配置值（通过 AOP）
@DynamicSimbusinessValue(key = "MAX_RETRY_COUNT", defaultValue = "3")
private String maxRetryCount;
```

#### 核心特性

- 支持默认值和动态规则值
- 多版本配置支持
- 类型校验和验证
- 冷热数据分离（全量加载 vs 按需加载）
- Delta 轮询（仅加载变更配置）

### 3. 应用配置模块（Confplus/App Configuration）

应用级别和移动端配置管理。

#### 使用方式

```java
// 1. 启用应用配置加载
@EnabledLoadAppConfigs({"app1", "app2"})
@SpringBootApplication
public class Application {
    // ...
}

// 2. 定义配置容器
@AppConf(app = "app1")
public class AppConfig {
    @ConfElement(key = "timeout")
    private Integer timeout;

    @ConfElement(key = "apiUrl")
    private String apiUrl;
}

// 3. 使用配置
@Autowired
private AppConfManager appConfManager;

AppConfig config = appConfManager.getConfig(AppConfig.class);
```

#### 核心组件

- `@AppConf`：标记类为应用配置容器
- `@ConfElement`：标记字段为配置元素
- `@EnabledLoadAppConfigs`：启用从指定应用加载配置
- `MobileConfigService`：移动端配置服务

## 高级特性

### 1. 规则引擎集成

支持基于运行时规则的动态配置值选择：

```java
// 规则参数
Map<String, Object> ruleParams = new HashMap<>();
ruleParams.put("userId", "123");
ruleParams.put("region", "CN");

// 执行规则获取配置
String value = simbusinessService.executeRule("REGION_CONFIG", ruleParams);
```

特性：
- A/B 测试支持
- 特性开关
- 规则执行超时保护
- 支持新规则格式和版本控制

### 2. 配置轮询和热更新

自动监听配置变更并刷新本地缓存：

- 长轮询检测配置变化
- Delta 轮询支持（仅加载变更配置）
- 基于版本的变更检测
- 自动缓存刷新

### 3. 多级缓存策略

- **L1 缓存**：Caffeine 内存缓存，支持 TTL
- **L2 缓存**：Repository 级缓存，版本追踪
- **Not Found 缓存**：防止重复查询不存在的配置
- **MD5 缓存**：快速配置值校验

### 4. 配置引用和依赖

支持配置间的引用和延迟加载：

```java
@BizMetadata(metadataId = "ORDER_CONFIG")
public class OrderConfig {
    @Unique
    private String orderId;

    // 引用其他配置
    private UserConfig user;  // 延迟加载

    private List<ProductConfig> products;
}
```

特性：
- CGLib 代理实现透明依赖解析
- 循环依赖检测
- 跨元数据引用

### 5. 缓存管理接口

提供 HTTP 接口进行缓存管理：

```java
// Simple Business 配置缓存
@RestController
public class SimbusinessCacheController {
    // GET /simbusiness/cache/refresh - 刷新缓存
    // GET /simbusiness/cache/clear - 清空缓存
}

// Confplus 配置缓存
@RestController
public class ConfplusCacheController {
    // 类似的缓存管理接口
}
```

### 6. 监控和指标

集成 ServiceMetrics 进行监控：

- 配置使用追踪（找到/未找到）
- 配置值使用频率统计
- 错误指标记录

### 7. 环境特性

- SIT 环境验证
- 子环境支持（master、feature 分支）
- 集群感知的配置加载

## 架构设计

### 设计原则

1. **抽象化**：使用 `config-starter-core` 的抽象基类实现 Repository 和 Processor 模式
2. **轮询模型**：长轮询架构实现配置实时更新
3. **类型安全**：泛型支持和基于反射的解析
4. **可扩展性**：模块化设计，关注点清晰分离
5. **高性能**：多级缓存、并发数据结构
6. **容错性**：重试逻辑、本地缓存降级、优雅降级

### 核心类图

```
AbstractConfigRepository
    ├── BusinessRepository (业务配置)
    └── SimbusinessRepository (简易配置)

AutoConfiguration
    ├── BusinessStarterAutoConfiguration
    ├── SimbusinessStarterAutoConfiguration
    └── CjjConfplusAutoConfiguration

Service Layer
    ├── BizConfigService
    ├── SimbusinessService
    └── MobileConfigService
```

### Feign 客户端

配置服务端点：

```java
// ConfigService: http://configservice/configservice
@FeignClient(name = "configservice")
public interface AppSimbusinessClient {
    @GetMapping("/app/simbusiness/pull")
    List<EnableSimbusiness> pull(@RequestParam Boolean loadHotConfig);

    @GetMapping("/simbusiness/notification")
    String notification(@RequestParam String version);
}

// Confplus: http://confplus/confplus
@FeignClient(name = "confplus")
public interface AppConfigClient {
    @GetMapping("/enabledappconfigs")
    List<EnabledAppConfig> getEnabledConfigs();
}
```

## 变更监听

支持配置变更事件监听：

```java
@Component
public class ConfigChangeHandler {

    @SysConfigChangeListener
    public void onSysConfigChange(ConfigChangeEvent event) {
        // 处理系统配置变更
    }

    @EventListener
    public void onBizConfigChange(BizConfigChangeEvent event) {
        // 处理业务配置变更
    }
}
```

## 最佳实践

### 1. 选择合适的配置模块

- **业务配置**：复杂对象、嵌套结构、需要元数据管理
- **简易配置**：简单键值对、开关、参数
- **应用配置**：应用级别配置、移动端配置

### 2. 配置缓存优化

```properties
# 根据业务量调整缓存大小
biz.starter.maxSize=5000

# 根据配置更新频率调整过期时间
biz.starter.writeAfterExpire=300

# 减少不存在配置的查询压力
biz.starter.notFoundConfigTtl=7200
```

### 3. 冷热数据分离

```properties
# 启动时只加载热数据，按需加载 OpenAPI 配置
caijiajia.configservice.bizconfig.fullload=false
```

优点：
- 减少启动时间
- 降低内存占用
- 提升首次启动性能

### 4. 规则引擎使用

- 设置合理的超时时间
- 提供默认值作为降级方案
- 规则参数验证

### 5. 配置版本管理

- 使用版本号追踪配置变更
- 配置发布前进行灰度测试
- 保留配置历史记录

## 相关项目

- `cn.caijiajia:framework-starter` - 框架基础组件
- `cn.caijiajia:config-starter-core` - 配置核心抽象
- `cn.caijiajia:sysconfig-starter` - 系统配置监听器
- `cn.caijiajia:feign-starter` - Feign 客户端封装

## 注册配置

自动配置类注册在：
```
META-INF/spring.factories
```

```properties
org.springframework.boot.autoconfigure.EnableAutoConfiguration=\
cn.caijiajia.business.starter.BusinessStarterAutoConfiguration,\
cn.caijiajia.simbusiness.starter.SimbusinessStarterAutoConfiguration,\
cn.caijiajia.confplus.starter.CjjConfplusAutoConfiguration
```

## 常见问题

### Q: 如何选择全量加载还是按需加载？

A:
- **全量加载**（`fullload=true`）：适合配置数量少、启动时需要所有配置的场景
- **按需加载**（`fullload=false`）：适合配置数量多、只需部分热数据的场景

### Q: 配置更新多久能生效？

A: 取决于长轮询间隔和缓存 TTL，通常在 60 秒内生效。

### Q: 如何处理配置不存在的情况？

A: 使用默认值机制：
```java
String value = simbusinessService.getValue("KEY", "defaultValue");
```

### Q: 规则引擎执行失败如何处理？

A: 规则引擎内置超时保护和异常处理，失败时返回默认值或抛出异常（取决于配置）。
