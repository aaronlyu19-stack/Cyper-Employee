# CLAUDE.md

## 项目概述

这是一个 Spring Boot starter 库，用于增强 Consul 服务注册功能它为 `cn.caijiajia` 生态系统中的微服务提供自动服务注册/注销、动态元数据更新和优雅关闭处理。

**核心功能：**
- 自动进行 Consul 服务注册并定期健康检查
- 检测到元数据变更时自动补偿重新注册
- 应用关闭时优雅地注销服务
- 通过 HTTP 通知动态更新注册信息
- 支持灰度发布和多环境配置
- 基于环境变量的元数据注入（通过 `CONSUL_META_*` 前缀）

## 架构设计

### 核心组件

**服务注册流程：**
1. `CjjConsulRegistration`（实现 `ConsulRegistrationCustomizer`）- 使用来自 `AppInfo`、`BuildInfo` 和 `RegisterInfoRepository` 的元数据自定义 Consul 注册信息
2. `CjjConsulAutoRegisterHelper` - 封装注册/注销操作的辅助类
3. `ConsulAutoRegisterRunner`（实现 `Runnable`、`ApplicationListener<ContextClosedEvent>`）- 后台线程，定期检查注册元数据是否变更，如有变更则重新注册（默认：每 60 秒）
4. 监听器响应应用事件并触发注册更新

**数据同步：**
- `RegisterInfoRepository` - 从 `AppFeignClient` 拉取应用注册信息，当数据变更时发布 `ConsulServiceRegisterEvent` 事件
- `RepositoryThread` - 后台线程，定期调用仓储的 `pullData()` 方法
- `NoticeController`（`/cmp_rp/notice/{type}`）- HTTP 端点，用于接收关于注册变更的推送通知（权重、子环境、服务更新）

**自动配置：**
- 入口点：`RegistryplusAutoConfiguration`（在 `spring.factories` 中注册）
- 仅在满足 `@ConditionalOnConsulEnabled` 条件时启用
- 关键配置属性：`caijiajia.consul.registerIntervalInMs`（默认：60000ms）

### 按包划分的关键类

**`autoconfigure/`**
- `RegistryplusAutoConfiguration` - 主自动配置入口（导入 NoticeController、RepositoryConfiguration、FrameworkAutoConfiguration）
- `RegistryProperties` - 配置属性，前缀为 `caijiajia.consul`
- `RepositoryConfiguration` - 导入仓储相关的 bean（RegisterInfoRepository、RepositoryThread）

**`serviceregistry/`**
- `CjjConsulRegistration` - 设置服务元数据，包括：cluster_name、subEnv、grayLane、grayReleaseType、version、group、weight 以及自定义的 `CONSUL_META_*` 环境变量
- `ConsulAutoRegisterRunner` - 补偿注册循环，通过 `/v1/health/service/{serviceName}` API 比对本地元数据与 Consul 服务器状态
- 监听器：`ConsulServiceRegisterListener`、`ConsulServiceDeregisterListener`、`ConsulPropertiesListener`、`ContainerPreStopListener`

**`repository/`**
- `AbstractRepository` - 数据仓储基类
- `RegisterInfoRepository` - 拉取应用注册信息，处理权重变更和完整注册更新
- `RepositoryThread` - 用于定期数据拉取的守护线程

**`controller/`**
- `NoticeController` - REST 端点，用于接收通知（weight_change、registerinfo_change、service_change）
- `CmpRouteController` - 动态路由相关功能

**`util/`**
- `Constant` - Consul API 端点和常量
- `ClassScanner` - 类扫描工具
- `EciUtil` - ECI（弹性容器实例）工具类

### 元数据注入

服务元数据从多个来源填充（优先级顺序）：
1. 以 `CONSUL_META_*` 开头的环境变量（转换为小写键）
2. `AppInfo` 字段（appName、clusterName、subEnv、grayLane、grayReleaseType、appGroup、authGroup）
3. `BuildInfo.version`
4. `RegisterInfoRepository.getRegisterInfo()`（从远程平台拉取）
5. 静态元数据（access=internal、type=springboot、up_time）

### 事件驱动更新

Spring 应用事件驱动重新注册：
- `ConsulServiceRegisterEvent` - 当 RegisterInfoRepository 检测到变更时发布
- `ConsulServiceUpdateEvent` - 当收到 service_change 通知时发布
- `ContextClosedEvent` - 触发优雅注销

## 配置说明

### 必需属性
```properties
spring.cloud.consul.enabled=true  # 启用 Consul（默认：true）
spring.cloud.consul.discovery.healthCheckInterval=10s
server.address=<服务IP>
server.port=<服务端口>
```

### 可选属性
```properties
# 补偿注册间隔（毫秒）。设置为 0 或负数可禁用。
caijiajia.consul.registerIntervalInMs=60000
```

### 环境变量
任何以 `CONSUL_META_*` 为前缀的环境变量都会作为 Consul 服务元数据注册（键转换为小写并去除前缀）。

## 依赖项

本 starter 依赖于：
- `springboot-parent`（cn.caijiajia）
- `framework-starter`（提供 AppInfo、BuildInfo、Env）
- `mvc-starter`
- `registryplus-feignclient`（AppFeignClient，用于拉取注册信息）
- `spring-cloud-consul-discovery`（可选）
- `consul-api`（可选，用于 Consul HTTP API）
