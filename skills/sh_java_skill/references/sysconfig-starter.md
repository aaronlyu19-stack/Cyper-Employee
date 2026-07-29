# SysConfig Starter

基于 Spring Boot 的分布式系统配置中心 Starter，支持配置动态刷新、多环境管理和工单审批流程。

## 使用场景

系统配置中心适用于以下场景：

- **集中配置管理**：微服务的配置统一管理，避免配置分散
- **动态配置刷新**：配置变更无需重启应用，实时生效
- **配置变更审计**：通过工单流程管控配置变更，保证生产环境安全
- **配置分组管理**：支持公共配置、私有配置等不同类型配置组

## 特性

- ✅ **动态配置刷新**：基于 `@DynamicValue` 注解，配置变更自动刷新到应用字段
- ✅ **变更监听**：通过 `@SysConfigChangeListener` 注解监听配置变更事件
- ✅ **配置分组**：支持 PUBLIC、PRIVATE、RELATE、DEFAULT 四种配置组类型
- ✅ **工单审批**：配置变更支持工单审批流程，保障生产环境安全
- ✅ **Spring Boot 集成**：提供 Spring Boot Starter，开箱即用
- ✅ **配置优先级**：多配置组间支持优先级覆盖（DEFAULT < PRIVATE < RELATE < PUBLIC）

## 快速开始

### 依赖引入

在项目的 `pom.xml` 中添加依赖：

```xml
<dependency>
    <groupId>cn.caijiajia</groupId>
    <artifactId>sysconfig-starter</artifactId>
    <version>${project.service.release.version}</version>
</dependency>
```

### 配置

在 `application.properties` 或 `application.yml` 中配置应用名称：

```properties
spring.application.name=your-application
```

配置会自动从配置中心加载，无需额外配置。

## 基本使用

### 1. 使用 @DynamicValue 注解动态注入配置

使用 `@DynamicValue` 注解可以将配置中心的配置值动态注入到字段中，配置变更时自动刷新。

```java
import cn.caijiajia.sysconfig.starter.annotation.DynamicValue;
import org.springframework.stereotype.Service;

@Service
public class YourService {

    // 从默认配置组获取配置，支持默认值
    @DynamicValue("${database.url:jdbc:mysql://localhost:3306/db}")
    private String databaseUrl;

    // 指定配置组
    @DynamicValue(groupCode = "application", value = "${service.timeout:3000}")
    private Integer serviceTimeout;

    // 支持复杂类型
    @DynamicValue("${feature.enabled:false}")
    private Boolean featureEnabled;

    public void doSomething() {
        System.out.println("当前数据库地址: " + databaseUrl);
        System.out.println("服务超时时间: " + serviceTimeout);
    }
}
```

**注解参数说明：**
- `value`：配置键，支持 `${key:defaultValue}` 格式，冒号后为默认值
- `groupCode`（可选）：配置组名称，不指定则从所有配置组中查找

### 2. 监听配置变更

使用 `@SysConfigChangeListener` 注解监听配置变更事件，在配置变更时执行自定义逻辑。

```java
import cn.caijiajia.sysconfig.starter.annotation.SysConfigChangeListener;
import cn.caijiajia.sysconfig.starter.entity.SysConfigChangeEvent;
import org.springframework.stereotype.Component;

@Component
public class ConfigChangeHandler {

    // 监听指定配置组的所有变更
    @SysConfigChangeListener("application")
    public void onApplicationConfigChange(SysConfigChangeEvent event) {
        event.getChangedKeys().forEach(key -> {
            String newValue = event.getConfig().getProperty(key, null);
            System.out.println("配置变更: " + key + " = " + newValue);
        });
    }

    // 监听特定配置键的变更
    @SysConfigChangeListener(
        groupCode = "application",
        interestedKeys = {"database.url", "service.timeout"}
    )
    public void onDatabaseConfigChange(SysConfigChangeEvent event) {
        System.out.println("数据库配置发生变更，需要重新初始化连接池");
        // 执行重新初始化逻辑
    }

    // 监听配置前缀匹配的变更
    @SysConfigChangeListener(
        groupCode = "application",
        interestedKeyPrefixes = {"redis.", "cache."}
    )
    public void onCacheConfigChange(SysConfigChangeEvent event) {
        System.out.println("缓存相关配置变更，清空本地缓存");
        // 执行缓存清理逻辑
    }
}
```

**注解参数说明：**
- `groupCode` / `value`：监听的配置组名称，支持多个
- `interestedKeys`：关注的配置键列表，只有这些键变更时才触发
- `interestedKeyPrefixes`：关注的配置键前缀，匹配前缀的键变更时触发

**事件对象 `SysConfigChangeEvent`：**
- `getConfig()`：获取变更后的完整配置对象
- `getChangedKeys()`：获取本次变更的所有配置键
- `getChangeType()`：获取变更类型（ADD、UPDATE、DELETE）

### 3. 使用 ConfigService 编程式获取配置

```java
import cn.caijiajia.sysconfig.starter.Config;
import cn.caijiajia.sysconfig.starter.ConfigService;

public class ConfigExample {

    public void getConfig() {
        // 获取指定配置组的配置
        Config config = ConfigService.getConfig("application");
        String value = config.getProperty("database.url", "default-value");

        // 获取合并后的所有配置（按优先级）
        Properties mergedProps = ConfigService.getMergedProperties();

        // 获取所有配置组代码
        Set<String> groupCodes = ConfigService.getGroupCodes();
    }
}
```

### 4. 使用 SysConfigOpenApiClient 管理配置

`SysConfigOpenApiClient` 提供了配置的增删改查和工单提交功能。

```java
import cn.caijiajia.sysconfig.starter.SysConfigOpenApiClient;
import cn.caijiajia.sysconfig.starter.bo.ConfigItem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ConfigManagementService {

    @Autowired
    private SysConfigOpenApiClient sysConfigClient;

    // 新增配置组
    public void createConfigGroup() {
        sysConfigClient.addConfGroup("your-app", "private.payment");
    }

    // 查询配置
    public void queryConfigs() {
        List<ConfigItem> configs = sysConfigClient.getConfigs("your-app", "application");
        configs.forEach(item -> {
            System.out.println(item.getPropName() + " = " + item.getPropValue());
        });
    }

    // 新增配置
    public void addConfig() {
        ConfigItem configItem = new ConfigItem();
        configItem.setPropName("payment.gateway.url");
        configItem.setPropValue("https://pay.example.com");
        sysConfigClient.addConfig("your-app", "application", configItem);
    }

    // 修改配置
    public void updateConfig() {
        List<ConfigItem> configs = sysConfigClient.getConfigs("your-app", "application");
        ConfigItem config = configs.stream()
            .filter(c -> "payment.gateway.url".equals(c.getPropName()))
            .findFirst()
            .orElseThrow();

        config.setPropValue("https://new-pay.example.com");
        sysConfigClient.updateConfig("your-app", "application", config);
    }

    // 删除配置
    public void deleteConfig() {
        sysConfigClient.deleteConfig("your-app", "application", "payment.gateway.url");
    }

    // 提交工单（需要测试人员审批）
    public void submitWithOrder() {
        String orderNo = sysConfigClient.submitOrder(
            "your-app",                          // 应用名称
            "application",                       // 配置组
            "tester-uid-123",                    // 测试人员 UID
            "更新支付网关地址以支持新版本"          // 变更原因
        );
        System.out.println("工单号: " + orderNo);
    }

    // 跳过工单审批（需要父工单号）
    public void submitSkipOrder() {
        String orderNo = sysConfigClient.submitConfigsSkipOrder(
            "your-app",                          // 应用名称
            "application",                       // 配置组
            "parent-order-001",                  // 父工单号
            "紧急修复支付问题"                    // 变更原因
        );
        System.out.println("工单号: " + orderNo);
    }

    // 获取所有测试人员
    public void getTesters() {
        List<User> testers = sysConfigClient.getTesters();
        testers.forEach(user -> {
            System.out.println(user.getName() + " - " + user.getUid());
        });
    }
}
```

## 配置组类型

配置组按类型分为四个优先级（从高到低）：

| 类型 | 优先级 | 说明 |
|------|--------|------|
| PUBLIC | 1（最高） | 公共配置，对所有应用可见 |
| RELATE | 2 | 关联配置，多个应用共享 |
| PRIVATE | 3 | 私有配置，应用独享 |
| DEFAULT | 4（最低） | 默认配置，提供兜底值 |

**配置合并规则：** 当多个配置组包含相同的配置键时，高优先级配置会覆盖低优先级配置。

## 工单审批流程

配置变更需要通过工单审批流程，确保生产环境配置变更的可追溯性和安全性。

### 标准工单流程

1. 新增/修改/删除配置（草稿状态）
2. 调用 `submitOrder()` 提交工单，指定测试人员
3. 测试人员审批通过
4. 配置自动发布到生产环境

```java
// 1. 修改配置
ConfigItem config = new ConfigItem();
config.setPropName("feature.new");
config.setPropValue("enabled");
sysConfigClient.addConfig("your-app", "application", config);

// 2. 提交工单
String orderNo = sysConfigClient.submitOrder(
    "your-app",
    "application",
    "tester-uid",
    "开启新功能"
);
```

### 跳过工单审批

如果已有工单审批，可以使用 `submitConfigsSkipOrder()` 跳过审批流程：

```java
// 使用父工单号，跳过审批
String orderNo = sysConfigClient.submitConfigsSkipOrder(
    "your-app",
    "application",
    "parent-order-001",  // 父工单号
    "紧急修复"
);
```

## 项目结构

```
sysconfig-starter/
├── src/main/java/cn/caijiajia/sysconfig/starter/
│   ├── annotation/
│   │   ├── DynamicValue.java                  # 动态配置注入注解
│   │   └── SysConfigChangeListener.java       # 配置变更监听注解
│   ├── bo/
│   │   └── ConfigItem.java                    # 配置项实体
│   ├── constants/
│   │   ├── Constants.java                     # 常量定义
│   │   └── GroupTypeEnum.java                 # 配置组类型枚举
│   ├── entity/
│   │   ├── SysConfigChange.java               # 配置变更对象
│   │   └── SysConfigChangeEvent.java          # 配置变更事件
│   ├── processor/
│   │   ├── SysConfigProcessor.java            # 配置处理器
│   │   └── SysConfigEntrypointProcessor.java  # 入口处理器
│   ├── repository/
│   │   └── SysConfigRepository.java           # 配置仓储
│   ├── util/
│   │   ├── PropertiesUtil.java                # Properties 工具类
│   │   └── YamlUtil.java                      # YAML 工具类
│   ├── Config.java                            # 配置对象
│   ├── ConfigService.java                     # 配置服务
│   ├── SysConfigConfiguration.java            # 自动配置类
│   ├── SysConfigListener.java                 # 配置监听器
│   └── SysConfigOpenApiClient.java            # 配置管理客户端
└── src/main/resources/
    └── META-INF/
        └── spring.factories                   # Spring Boot 自动配置
```

## 技术栈

- Java 8+
- Spring Boot 2.x
- SnakeYAML 1.29
- Apache Commons Lang3
- Guava

## 注意事项

- **配置变更延迟**：配置变更通过长轮询机制同步，可能存在短暂延迟（通常在秒级）
- **配置键命名**：建议使用点号分隔的命名规范，如 `database.connection.pool.size`
- **默认值设置**：使用 `@DynamicValue` 时务必设置合理的默认值，避免配置中心不可用时应用启动失败
- **工单审批**：生产环境配置变更必须通过工单审批，测试/开发环境可配置自动审批
- **配置刷新范围**：只有使用 `@DynamicValue` 注解的字段会自动刷新，Spring 的 `@Value` 注解不支持动态刷新
- **线程安全**：`ConfigService` 是线程安全的，可以在多线程环境中使用
