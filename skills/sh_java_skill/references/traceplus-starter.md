## 配置说明

项目通过以下配置项控制功能开关:

```properties
# 启用/禁用 traceplus(默认 true)
caijiajia.traceplus.enable=true
# 启用/禁用启动分析(默认 false)
caijiajia.startup.analysis.enabled=false

# 设置启动分析缓冲区容量(默认 2048)
caijiajia.startup.analysis.capacity=2048
```

## 使用示例

### 启用启动分析

在配置中心或 `application.properties` 中添加:

```properties
caijiajia.startup.analysis.enabled=true
```

应用启动后会在日志中输出启动耗时 TOP 30 的步骤。

### 自定义收集器

继承 `AbstractDataCollector` 并实现 `collect()` 方法:

```java
@Component
public class CustomCollector extends AbstractDataCollector {

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        asyncReport();
    }

    @Override
    public InputData collect() throws Exception {
        // 实现自定义数据收集逻辑
        Map<String, Object> data = new HashMap<>();
        data.put("customField", "customValue");

        return InputData.builder()
            .type(InputData.Type.CUSTOM)
            .content(data)
            .build();
    }
}
```

### 发布自定义收集事件

应用代码可以通过发布 `CollectInfoEvent` 触发数据收集:

```java
@Autowired
private ApplicationEventPublisher eventPublisher;

public void collectCustomData() {
    Map<String, Object> data = new HashMap<>();
    data.put("businessType", "order");
    data.put("count", 100);

    CollectInfoEvent event = new CollectInfoEvent(this,
        InputData.Type.BUSINESS, data);
    eventPublisher.publishEvent(event);
}
```

## 重要注意事项

1. **仅在非 local 环境上报**: 代码会检查 `appInfo.getEnv()`,只有在非 `Env.local` 环境才会实际上报数据
2. **上报器选择策略**: 优先使用 `RabbitmqReporter`,仅在 RabbitMQ 不可用时降级到 `HttpReporter`
3. **消息体大小限制**: RabbitMQ 上报时,消息体超过 800KB 会记录警告日志(参见 `RabbitmqReporter:42`)
4. **线程池管理**: 收集器共享线程池允许核心线程超时回收,避免应用运行时占用过多线程资源
5. **延迟上报时间**: 所有数据统一延迟 2 分钟后上报,这是硬编码的常量 `ReportDataCache.DELAY_RPT_TIME`
