# SchedulerPlus Starter

基于 Spring Boot 的分布式任务调度客户端框架，用于快速集成分布式任务调度功能。

## 特性

- 支持普通任务和分片任务
- 支持任务取消和状态管理
- 自动注册和心跳检测
- Spring Boot 自动配置
- 灵活的任务执行结果上报

## 技术栈

- Spring Boot
- Spring Retry

## 快速开始

### 1. 添加依赖

在项目的 `pom.xml` 中添加以下依赖：

```xml
<dependency>
    <groupId>cn.caijiajia</groupId>
    <artifactId>schedulerplus-starter</artifactId>
    <version>${schedulerplus.version}</version>
</dependency>
```


### 3. 编写任务

#### 3.1 普通任务

创建一个继承 `JobExecutor` 的类，并使用 `@JobInfo` 注解标注：

```java
package cn.caijiajia.templateapp.job;

import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;

@JobInfo
@Slf4j
public class SyncJob extends JobExecutor {

    @Override
    public JobResult execute(String externalData) {
        log.info("Do job, job param={}", externalData);
        // 执行业务逻辑
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
```

#### 3.2 分片任务

对于需要分片处理的任务，可以重写带 `ShardingContext` 参数的 `execute` 方法：

```java
@JobInfo
@Slf4j
public class ShardingJob extends JobExecutor {

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        log.info("Sharding job - item: {}, total: {}",
                 shardingContext.getShardingItem(),
                 shardingContext.getShardingTotal());
        // 执行分片任务逻辑
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
```

#### 3.3 可取消任务

对于需要支持取消功能的任务，可以重写 `cancelJob` 方法：

```java
@JobInfo
@Slf4j
public class CancelableJob extends JobExecutor {

    @Override
    public JobResult execute(String jobScheduleId, String externalData) {
        while (getRunningFlag(jobScheduleId)) {
            // 执行任务逻辑
            // 定期检查 getRunningFlag(jobScheduleId) 以支持任务取消
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    @Override
    public void cancelJob(String jobScheduleId) {
        super.cancelJob(jobScheduleId);
        // 可以添加额外的清理逻辑
    }
}
```

### 4. 在摩卡系统中配置任务

1. 登录摩卡系统
2. 进入「我的应用」-> 选择对应的应用 -> 「配置 Job」-> 「添加」
3. 配置任务名称（注意：任务名称为类名首字母小写，如 `SyncJob` 类对应 `syncJob`）
4. 填写其他必要的配置信息

### 5. 配置定时触发器

在摩卡系统中配置的任务可以手动触发。如果需要定时调度：

1. 点击已创建的任务
2. 选择「添加 Cron Trigger」
3. 配置 Cron 表达式和触发器参数

## 核心概念

### JobExecutor

所有任务都需要继承 `JobExecutor` 类，并根据需求重写以下方法：

- `execute(String externalData)`: 普通任务执行方法
- `execute(String jobScheduleId, String externalData)`: 支持取消的任务执行方法
- `execute(ShardingContext shardingContext, String externalData)`: 分片任务执行方法
- `cancelJob(String jobScheduleId)`: 任务取消方法

### JobResult

任务执行结果对象，包含：
- `code`: 执行结果代码（成功/失败）
- `message`: 执行结果消息

### ShardingContext

分片任务上下文，包含：
- `shardingItem`: 当前分片项
- `shardingTotal`: 总分片数
- `shardingId`: 分片 ID
- `compensationFlag`: 是否为补偿执行

## 依赖说明

本项目依赖以下主要组件：

- `framework-starter`: 基础框架支持
- `zookeeper-client`: ZooKeeper 客户端
- `spring-retry`: Spring 重试机制
- `feign-starter`: Feign HTTP 客户端（可选）


## 项目结构

```
schedulerplus-starter
├── src
│   ├── main
│   │   ├── java
│   │   │   └── cn/caijiajia/schedulerplus
│   │   │       ├── autoconfigure          # 自动配置
│   │   │       ├── client                 # 客户端核心组件
│   │   │       ├── common                 # 通用工具类
│   │   │       ├── constants              # 常量定义
│   │   │       ├── exceptions             # 异常定义
│   │   │       └── heartbeat              # 心跳检测
│   │   └── resources
│   │       └── META-INF
│   │           └── spring.factories       # Spring Boot 自动配置
│   └── test                               # 单元测试
└── pom.xml
```
