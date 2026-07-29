# 背景

## 需求

中禾信人行上报迁移 - 产品管理体系

## 概要设计

## 术语表

| 术语 | 解释                      |
| --- |-------------------------|
| SHHB | 话内渠道标识                  |
| 异常UID | 由于修改手机号逻辑异常导致新注册的错误用户ID |

## 设计前提

由于历史原因，中禾信用户中心存在一些脏数据如：

1. 之前注销逻辑未正常调用，通过zhxchannelcore批量补注销后，由于注销时间是当前时间，需要修正注销时间。
2. 之前修改手机号逻辑未正常调用，导致新手机号注册了新uid。

需要对这些用户进行修正

# 「中禾信数据修正」功能设计

| 功能名 | 功能描述 | 功能分级 |
| --- | --- | --- |
| 修正注销用户注销时间 | 修正注销用户注销时间 | A-核心功能 |
| 删除异常注册的uid、修正手机号不正确uid的手机号 | 删除异常注册的uid、修正手机号不正确uid的手机号 | A-核心功能 |

## 调度任务设计

| 调度任务名称 | 应用名 | 并发数 | 执行周期 | JobExecutorClass | 调度任务说明 |
| --- | --- | --- | --- | --- | --- |
| 修正注销用户注销时间 | zhxuser | 最大全局并发数：10<br>最大单节点并发数：1<br>最大单节点分片数：10 | trigger：CRON=0 0 1 * * ? | cn.caijiajia.user.channeluser.migration.job.ClosedUserUpdateCloseTimeJob | 修正注销用户注销时间 |
| 删除异常注册的uid、修正手机号不正确uid的手机号 | zhxuser | 最大全局并发数：10<br>最大单节点并发数：1<br>最大单节点分片数：10 | trigger：CRON=0 0 1 * * ? | cn.caijiajia.user.channeluser.migration.job.DeleteErrorUserAndUpdateMobileJob | 删除异常注册的uid、修正手机号不正确uid的手机号 |

### 调度任务参数配置

```json
{
  "jobName": "Job名称",
  "bucketName": "OSS bucket名称",
  "filePathPrefix": "OSS文件路径前缀",
  "account": "OSS账号(可选)",
  "maxLinesPerExecution": 10000
}
```

### 调度任务流程图

#### ClosedUserUpdateCloseTimeJob流程

OSS文件结构：uid、closedAt（关联主营的注销时间）

```plantuml
@startuml
title 用户注销时间修复流程

start
:开始;

repeat
  :从OSS中循环获取需要修复的uid及注销时间;
  
  :根据uid查询还呗渠道用户信息;
  
  if (uid存在?) then (存在)
    if (uid已经注销?) then (已注销)
      :更新注销时间;
       if (当前uid在其他渠道还存在注销状态的uid?) is (存在) then
         :更新对应渠道的注销时间;
       endif
    else (未注销)
      :打印异常日志;
    endif
  else (不存在)
    :打印用户不存在异常日志;
  endif
  
  :处理完成;
repeat while (循环处理下一条)
stop
@enduml
```

#### DeleteErrorUserAndUpdateMobileJob流程

OSS文件结构：uid、uid1、uid2

```plantuml
@startuml
title 删除异常注册的uid、修正手机号不正确uid的手机号流程
start
repeat
  :从OSS中循环获取需要修复的“异常手机号uid”及“异常注册uid1”及“异常注册uid2”;
  :根据“异常手机号uid”查询还呗渠道用户信息;
  :根据“异常注册uid1”查询还呗渠道用户信息;
  :根据“异常注册uid2”查询还呗渠道用户信息;

   if (“异常手机号uid”未查询到数据或“异常注册uid1”、“异常注册uid2” 两个都未查询到数据) is (yes) then
     :打印异常日志;
     stop;
   endif

  :从“异常注册uid1”、“异常注册uid2”中获取创建时间更晚的数据的mobile;
  :将这个mobile更新到“异常手机号uid”的手机号上;
  :删除“异常注册uid1”、“异常注册uid2”;

repeat while (循环处理下一条)
stop
@enduml
```

## 配置项设计

### 开关配置

| 配置Key | 应用 | 默认值 | 说明 |
|---------|------|--------|------|
| zhxuser_update_closed_user_time_switch | zhxuser | 0 | 注销用户更新关闭时间任务开关<br>0=关闭, 1=开启 |
| zhxuser_delete_error_update_mobile_switch | zhxuser | 0 | 错误用户删除和手机号修正任务开关<br>0=关闭, 1=开启 |

## 数据结构设计

### 数据库表设计

#### channel_user表新增方法

**DAO方法**:

```java
// 更新注销时间(不更新updated_at)
void updateCloseAtByChannelAndUid(String channel, String uid, Date closeAt, Date currentUpdatedAt)

// 删除用户
void deleteByChannelAndUid(String channel, String uid)

// 更新手机号(不更新updated_at)
void updateMobileWithoutUpdatingTime(String channel, String uid, String newMobile, Date currentUpdatedAt)
```

**说明**: 这些方法的特殊之处在于不更新updated_at字段,通过传入原updated_at值并在SQL中设置,实现历史数据修正场景下保持原更新时间不变。

# 运维设计

## 灰度切换方案设计

1. 先在sit环境验证功能正确性
2. 生产环境先开启开关处理少量数据(100-1000条)验证
3. 观察处理结果无误后,全量开启
4. 如发现问题,关闭开关立即停止处理

## 系统和业务监控告警设计

# 权限设计

无

# 技术改造识别

| 技术改造项概要 | 涉及功能 | 风险和影响评估 | 技术改造项REQ | 计划整改完成时间 |
| --- | --- | --- | --- | --- |
| 无 | - | - | - | - |

# 参考资料

- 数据结构变更设计评审标准v2.9
- 限流服务-用户手册
- E1.2 权限系统-用户手册
- 系统设计规范V2.1-指标监控
- 8.2接口分级参考标准规范
