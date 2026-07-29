## 核心架构

### 1. 自动配置机制
项目通过 `CjjMVCAutoConfiguration` 作为 Spring Boot 自动配置入口（已在 `META-INF/spring.factories` 中注册），按功能模块化导入配置：
- `AOPConfig` - AOP 相关配置（切面、拦截器）
- `ControllerConfig` - 控制器配置（GlobalControllerExceptionHandler 等）
- `ConverterConfig` - 数据转换器配置
- `FilterConfig` - 过滤器配置（ParameterFilter、RewriteUrlFilter 等）
- `TracingConfig` - 链路追踪配置（Zipkin Brave）
- `EndpointConfig` - 端点配置（健康检查、日志开关等）

### 2. ThreadLocal 请求上下文
通过 ThreadLocal 机制在整个请求生命周期内共享数据：
- `RequestThreadLocal` (`cn.caijiajia.mvc.threadlocal`)：保存请求元数据（URI、Method、Headers、Parameters、Body）
- `ParameterThreadLocal` (`cn.caijiajia.framework.threadlocal`)：保存公共参数（requestId、os、iv 等）
- `StatisticsThreadLocal` (`cn.caijiajia.framework.threadlocal`)：保存统计信息（apiName）

**注意**：这些 ThreadLocal 在 Filter 层设置，在整个请求处理过程中可用，请求结束后需清理。

### 3. 全局异常处理
`GlobalControllerExceptionHandler` (`cn.caijiajia.mvc.controller`) 统一捕获并处理所有异常：
- **请求参数异常**：`HttpMessageNotReadableException`、`MissingServletRequestParameterException`、`TypeMismatchException` → 400 Bad Request
- **参数校验异常**：`MethodArgumentNotValidException`、`BindException` → 422 Unprocessable Entity
- **业务异常**：`CjjException` 及其子类（`CjjClientException`、`CjjServerException`）→ 根据异常定义的状态码
- **HTTP 调用异常**：`HttpClientException` → 500 或根据上游状态码
- **未捕获异常**：`Exception` → 500 Internal Server Error

所有异常都返回统一的 `ErrorResponse` 格式，并记录详细的请求元信息（apiName、requestId 等）。

### 4. API 名称管理
`ApiNameAspect` (`cn.caijiajia.mvc.aspect`) 通过 AOP 拦截所有 `@RestController` 和 `@Controller` 方法：
- 自动生成 apiName（格式：`{appName}.{className}.{methodName}(..)`）
- 设置到 `StatisticsThreadLocal` 供日志使用
- 设置到响应头 `Cjj-Request-Api` 供客户端使用
- 启动时收集所有 REST API 端点缓存到 `RestAPICache`

### 5. 请求过滤器链
按顺序执行的关键过滤器：
- `ParameterFilter`：提取并设置公共参数到 `ParameterThreadLocal`
- `RewriteUrlFilter`（可选，需配置开启）：处理双斜杠 URL 问题
- `HttpLogFilter`：记录请求/响应日志（可通过 `/actuator/logSwitch` 动态控制）
- Zipkin Tracing Filter：链路追踪

### 6. 数据脱敏（Shield）
通过 `@ApiCharShield` 注解标记需要脱敏的 API 方法：
- 支持多种脱敏样式（`ShieldStyle.STAR` 等）
- `CharShieldHandlerInterceptor` 拦截器判断是否需要脱敏
- `CharShieldFilter` 在响应输出前执行脱敏处理
- 支持通过 `@EnableShield` 启用此功能

### 7. 容器优雅停机
`DelayedShutdownListener` (`cn.caijiajia.mvc.listener`) 实现延迟停机机制：
1. 收到 `ContextClosedEvent` 时先设置 `containerPreStop = true`
2. 异步发布 `ContainerPreStopEvent` 通知下游组件（如 MQ 消费者停止消费、注册中心注销等）
3. 延迟指定时间（默认 5 秒，可配置 `caijiajia.mvc.delayShutdownSeconds`）继续处理在途请求
4. 延迟期结束后才真正关闭容器

**配置范围**：生产环境 1-15 秒，本地环境 1 秒

### 8. 健康检查端点
- **Liveness**：`GET /home` - 存活探针（由 `HomeController` 提供）
- **Readiness**：`GET /actuator/health` - 就绪探针（Spring Boot Actuator 提供）
- **PreStop Hook**：`GET /cmp_ms/container/preStop` - 容器预停止回调

## 关键配置属性

### mvc-starter 自定义配置
所有配置项前缀为 `caijiajia.mvc`，定义在 `MvcProperties` 类中：

```properties
# 延迟停机时间（秒），默认 5 秒，生产环境范围 1-15 秒
caijiajia.mvc.delayShutdownSeconds=5

# 参数过滤器开关，默认 true
caijiajia.mvc.parameterFilter.enabled=true

# HTTP 日志过滤器开关，默认 true
caijiajia.mvc.httpLogFilter.enabled=true

# URL 重写过滤器开关，默认 false（启用后将 //registryplus/apps 改为 /registryplus/apps）
caijiajia.mvc.rewriteUrlFilter.enabled=false
```

### 内嵌 Tomcat 默认配置
框架已通过代码设置以下 Tomcat 参数（可在 `application.properties` 中覆盖）：

```properties
# 启用响应压缩
server.compression.enabled=true
server.compression.min-response-size=2048
server.compression.mime-types=text/html,text/xml,text/plain,text/css,text/javascript,application/javascript,application/json,application/xml

# 连接超时时间（毫秒），默认 35 秒
# 注意：不要超过 60 秒，因为 HAProxy 的超时时间为 60 秒
server.connection-timeout=35000

# Tomcat 线程池配置
server.tomcat.max-threads=500
server.tomcat.min-spare-threads=10

# 文件上传及请求体大小限制（显式设置默认值）
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB

# 应用上下文路径（通常由应用名称决定）
server.servlet.context-path=/{your-app-name}
```

### 其他重要配置

```properties
# 应用名称（用于生成 apiName 和 context-path）
spring.application.name=your-app-name

```

## 代码规范

### 异常处理
- 所有异常最终应由 `GlobalControllerExceptionHandler` 统一处理
- 业务异常使用 `CjjClientException`（客户端错误）或 `CjjServerException`（服务端错误）
- 不要在 Controller 中直接 try-catch 异常后返回自定义格式，应抛出标准异常

