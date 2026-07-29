## 核心架构设计

### 负载均衡架构

负载均衡的核心调用流程：

```
FeignClient 调用
  → CjjFeignClient (src/main/java/cn/caijiajia/feign/client/CjjFeignClient.java)
  → CustomLoadBalancer (src/main/java/cn/caijiajia/feign/loadbalancer/CustomLoadBalancer.java)
  → DefaultRoute.choose() (src/main/java/cn/caijiajia/feign/loadbalancer/DefaultRoute.java)
  → 服务实例选择
```

`DefaultRoute` 是核心路由策略类，实现了复杂的服务寻址逻辑：
- **子环境优先**（dev/sit 环境）：本集群子环境 > 跨集群子环境 > 主环境
- **同 VPC 寻址优先级**：本集群 IP > 本集群域名 > 跨集群同 VPC > 跨 VPC（按权重）> 信息不全兜底 > 域名兜底

### 服务发现机制

服务发现由两个关键组件实现：

- **ShuheConsulDiscoveryService** (src/main/java/cn/caijiajia/feign/discovery/ShuheConsulDiscoveryService.java)
  - 定时从 Consul 拉取服务实例（默认 20 秒间隔）
  - 缓存健康的服务实例列表
  - 仅在服务列表变化时更新缓存

- **ConsulServiceUpdateListener** 和 **ConsulHeartbeatEventListener**
  - 监听 Consul 心跳事件，触发服务发现更新
  - 生产环境需配置 `caijiajia.feign.discovery.watch=true`（默认启用）

### 实例分拣（InstanceGroup）

`DefaultRoute.processServiceInstances()` 将服务实例分为多个组：
- `localClusterIpServers` - 本集群 IP 实例（带权重）
- `localClusterHostServers` - 本集群域名实例
- `otherClusterLocalVpcServers` - 同 VPC 跨集群实例
- `otherVpcServers` - 跨 VPC 实例
- `localSubEnvServers` / `otherClusterSubEnvServers` - 子环境实例
- `mainEnvServers` - 主环境实例
- `unknownServers` - 元信息不全的兜底实例

### 权重与预热机制

- **权重路由**：本集群 IP 实例支持基于权重的随机选择（RandomSampler）
- **Pod 预热**：新启动的 Pod 前 5 分钟权重自动调节（可配置 `caijiajia.feign.prehot.seconds`）
- **VPC 权重**：支持跨 VPC 按权重路由

### 线程级别配置

通过 `HttpClientThreadLocal` (src/main/java/cn/caijiajia/feign/threadlocal/HttpClientThreadLocal.java) 支持线程级别的 HTTP 调用配置：
- `setRequestUrl(url)` - 自定义请求 URL
- `setConnectTimeout(ms)` / `setReadTimeout(ms)` - 超时设置
- `setAttachedStatisticsParam(boolean)` - 控制统计参数
- `setCookieSpec(spec)` - Cookie 配置
- `setResponseCharset(charset)` - 响应字符集

### 自动配置

`FeignAutoConfiguration` (src/main/java/cn/caijiajia/feign/autoconfigure/FeignAutoConfiguration.java) 是核心自动配置类：
- 启用 Feign 客户端扫描（basePackages = "cn.caijiajia"）
- 注册 `CjjFeignClient` 为主 Bean
- 配置负载均衡器和 OkHttp 客户端
- 禁用 Feign 默认重试（`Retryer.NEVER_RETRY`）

## HTTP 请求超时设置

### 默认超时时间

- **连接超时（Connection Timeout）**：5000 毫秒（5 秒）
- **读取超时（Read Timeout）**：300000 毫秒（5 分钟）

### 系统配置方式

#### 1. 全局超时配置

在 application.properties 中配置，对所有服务生效：

```properties
# 全局连接超时（毫秒）
caijiajia.feign.connectionTimeoutMilliSeconds=5000

# 全局读取超时（毫秒）
caijiajia.feign.readTimeoutMilliSeconds=300000
```

#### 2. 特定服务超时配置

针对特定服务设置不同的超时时间，优先级高于全局配置：

```properties
# user 服务的连接超时
caijiajia.feign.customizedConnectionTimeout.user=2222

# user 服务的读取超时
caijiajia.feign.customizedReadTimeout.user=222222

# card 服务的超时配置
caijiajia.feign.customizedConnectionTimeout.card=3333
caijiajia.feign.customizedReadTimeout.card=333333
```

### ThreadLocal 设置方式

通过 `HttpClientThreadLocal` 在线程级别动态设置超时时间，优先级最高：

// 设置连接超时（毫秒）
 HttpClientThreadLocal.setConnectTimeout(2000);
// 设置读取超时（毫秒）
 HttpClientThreadLocal.setReadTimeout(10000);

### 超时配置优先级

ThreadLocal 设置 > 特定服务配置 > 全局配置 > 默认值

### 注意事项

1. **单位统一**：所有超时配置均以毫秒为单位
2. **及时清理**：使用 ThreadLocal 设置后必须调用 `clear()` 方法清理，避免线程池场景下的数据污染
3. **合理设置**：读取超时应根据业务场景合理设置，避免过长或过短

## 关键配置项

### 连接池配置

```properties
# 最大空闲连接数
caijiajia.feign.connectionpool.maxIdleConnections=50

# 空闲连接保持时间（秒）
caijiajia.feign.connectionpool.keepAliveDurationSeconds=30
```

### 服务发现配置

```properties
# 服务发现刷新间隔
feign2.discovery.refresh.interval=20000

# Consul 监听开关（默认 true）
caijiajia.feign.discovery.watch=true
```

### 路由配置

```properties
# 忽略权重标志
caijiajia.route.ignore.weight=false
# Pod 预热时间（秒）
caijiajia.feign.prehot.seconds=300
# 自定义服务 URL
caijiajia.invoke.{serviceId}.url=http://host:port
# 域名后缀配置
caijiajia.invoke.{serviceId}.domainSuffix=.example.com
caijiajia.invoke.domainSuffix.schema=http
```

### Mock 服务配置

```properties
# 关闭 mock 服务（dev/sit 环境默认开启）
caijiajia.mockservice.enable=false
```

## 特殊注解

- `@NoAttachedStatisticsParam` - 标注在 FeignClient 接口方法上，调用时不携带公共参数和 zipkin 追踪参数

## 环境说明

- **local** - 本地开发环境，默认访问 dev 环境域名
- **dev/sit** - 开发/测试环境，支持子环境路由
- **pre/prod** - 预发布/生产环境

## 开发注意事项

1. **服务寻址优先级**：理解 DefaultRoute 中的多层寻址逻辑，避免配置冲突
2. **权重为 0 的实例**：默认不会被路由，除非设置 `caijiajia.route.ignore.weight=true`
3. **线程安全**：HttpClientThreadLocal 使用后需及时清理（调用 `clear()` 方法）
4. **自定义 URL**：有两种方式 - ThreadLocal 设置或使用 FeignHelper.newInstanceByUrl()
5. **重试策略**：仅 GET 请求支持重试，PUT/POST/DELETE 不支持
6. **日志输出**：每次 HTTP 请求都会打印 [HttpOut] 日志
