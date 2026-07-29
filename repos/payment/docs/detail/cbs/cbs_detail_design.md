# CBS联行号同步系统详细设计

## 1. 背景与目标

### 1.1 背景
联行号（CNAPS Code）是中国现代化支付系统中用于标识银行网点的唯一编码。本系统需要从外部渠道（如银行接口）同步联行号数据到本地数据库，并对外提供查询接口。

### 1.2 设计目标
- 实现外部联行号数据的定时同步
- 支持多渠道数据源的灵活切换
- 提供高效的分页查询接口
- 保证数据的一致性和可追溯性

### 1.3 参考资料
- 原始需求：https://wiki.caijj.net/pages/viewpage.action?pageId=404535031
- MySQL开发规范：https://wiki.caijj.net/pages/viewpage.action?pageId=380053956
- 详细设计模板：https://wiki.caijj.net/pages/viewpage.action?pageId=380049111

## 2. 核心功能

### 2.1 功能列表
1. **联行号数据同步Job**
   - 定时从外部渠道拉取联行号数据
   - 支持分页查询和断点续传
   - 数据本地化存储（新增/更新/逻辑删除）
   - 失败告警和手动补偿机制

2. **联行号查询接口**
   - 基于lastId的分页查询
   - 返回本地存储的联行号数据
   - 支持增量数据获取

### 2.2 核心术语

| 术语 | 说明 |
|------|------|
| CNAPS Code | 联行号，中国现代化支付系统中银行网点的唯一标识 |
| lastId | 查询起始ID，用于分页查询的游标 |
| modifyType | 变更类别：I-新增、U-更新、D-作废 |
| status | 行号状态：A-正常，其他异常 |
| maxLoop | 最大循环次数，防止无限循环 |
| 逻辑删除 | 通过标记字段标识删除状态，不物理删除数据 |

## 3. 数据库设计

### 3.1 表结构设计

#### 3.1.1 联行号数据表 (cbs_cnaps_info)

**表说明**：存储从外部渠道同步的联行号数据，支持增量更新和逻辑删除。

**字段说明**：

| 字段名 | 类型 | 长度 | 允许空 | 默认值 | 说明 |
|--------|------|------|--------|--------|------|
| id | BIGINT | - | N | 自增 | 主键ID |
| bank_code | VARCHAR | 3 | N | - | 银行行别代码 |
| city_code | VARCHAR | 6 | N | - | 6位城市码 |
| cnaps_code | VARCHAR | 30 | N | - | 联行号 |
| type | VARCHAR | 3 | N | - | 联行号类别 |
| expired_date | DATETIME | - | N | - | 结束日期 |
| full_name | VARCHAR | 124 | N | - | 网点全名 |
| modify_date | DATETIME | - | N | - | 联行号更新时间 |
| modify_type | VARCHAR | 1 | N | - | 变更类别：I-新增/U-更新/D-作废 |
| relate_code | VARCHAR | 30 | N | - | 关联联行号 |
| status | VARCHAR | 1 | N | - | 行号状态：A-正常，其他异常 |
| valid_date | datetime | - | N | - | 有效日期（时间戳） |
| bank_type_name | VARCHAR | 50 | N | - | 银行类型名称 |
| province_code | VARCHAR | 2 | N | - | 省份代码 |
| city_name | VARCHAR | 20 | N | - | 城市名称 |
| province_name | VARCHAR | 20 | N | - | 省份名称 |
| is_deleted | TINYINT | - | N | 0 | 逻辑删除标记：0-正常/1-已删除 |
| channel_type | VARCHAR | 20 | N | - | 数据来源渠道类型 |
| created_at | DATETIME | - | N | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | DATETIME | - | N | CURRENT_TIMESTAMP | 更新时间 |

**索引设计**：

| 索引名 | 索引类型 | 字段 | 说明 |
|--------|----------|------|------|
| PRIMARY | 主键 | id | 主键索引 |
| idx_cnaps_code | 普通索引 | cnaps_code | 联行号索引，用于查询 |
| idx_modify_date | 普通索引 | modify_date | 更新时间索引，用于增量查询 |
| idx_updated_at | 普通索引 | updated_at | 创建/更新时间索引，用于分页查询 |

### 3.2 SQL DDL语句

```sql
CREATE TABLE `cbs_cnaps_info` (
                                 `id` bigint(20) NOT NULL auto_increment COMMENT '主键ID',
                                 `bank_code` varchar(3) NOT NULL COMMENT '银行行别代码',
                                 `city_code` varchar(6) NOT NULL COMMENT '6位城市码',
                                 `cnaps_code` varchar(30) NOT NULL COMMENT '联行号',
                                 `type` varchar(3) NOT NULL COMMENT '联行号类别',
                                 `expired_date` datetime NOT NULL COMMENT '结束日期',
                                 `full_name` varchar(124) NOT NULL COMMENT '网点全名',
                                 `modify_date` datetime NOT NULL COMMENT '联行号更新时间',
                                 `modify_type` varchar(1) NOT NULL COMMENT '变更类别:I-新增/U-更新/D-作废',
                                 `relate_code` varchar(30) NOT NULL COMMENT '关联联行号',
                                 `status` varchar(1) NOT NULL COMMENT '行号状态:A-正常,其他异常',
                                 `valid_date` datetime NOT NULL COMMENT '有效日期(时间戳)',
                                 `bank_type_name` varchar(50) NOT NULL COMMENT '银行类型名称',
                                 `province_code` varchar(2) NOT NULL COMMENT '省份代码',
                                 `city_name` varchar(20) NOT NULL COMMENT '城市名称',
                                 `province_name` varchar(20) NOT NULL COMMENT '省份名称',
                                 `is_deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除标记:0-正常/1-已删除',
                                 `channel_type` varchar(20) NOT NULL COMMENT '数据来源渠道类型',
                                 `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                 `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP on update CURRENT_TIMESTAMP COMMENT '更新时间',
                                 PRIMARY KEY (`id`),
                                 KEY `idx_cnaps_code` (`cnaps_code`) USING BTREE,
                                 KEY `idx_modify_date` (`modify_date`) USING BTREE,
                                 KEY `idx_updated_at` (`updated_at`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 CHARSET=utf8mb4 COMMENT='联行号数据表';

```

## 4. 核心流程设计

### 4.1 联行号数据同步Job流程

**流程说明**：
1. 定时任务触发CbsSyncJob，解析Job参数（channelType、pageSize、maxLoop）
2. 调用CbsSyncService执行同步，初始lastId=0
3. 循环分页查询（最多循环maxLoop次）：
   - 构建CbsChannelQueryRequest（包含channelType、lastId、limit）
   - 通过CbsBankDataChannel调用外部接口查询数据
   - CbsBankDataChannel内部使用PayGatewayAdaptor.sendMsg调用银行接口
   - 如果返回数据为空或少于pageSize，说明已经查询完毕
4. 调用CbsDataService批量保存或更新数据：
   - 根据cnaps_code判断记录是否已存在
   - 存在则更新记录，不存在则加入批量插入列表
   - 根据modifyType处理逻辑删除（modifyType=D时设置is_deleted=1）
5. 更新lastId为当前批次最大id，继续下一批数据
6. 失败时记录日志并告警，返回失败结果

**时序图**：详见 [mermaid/sync_job_flow.md](mermaid/sync_job_flow.md)

### 4.2 数据渠道实现

**设计说明**：
- 当前版本直接使用CbsBankDataChannel实现银行渠道数据查询
- 银行渠道使用lastId分页模式
- 通过PayGatewayAdaptor统一封装外部接口调用
- 如需扩展其他渠道，可参考CbsBankDataChannel实现新的渠道类

### 4.3 联行号查询接口流程

**流程说明**：
1. 外部调用方传入lastId和limit参数
2. 系统进行参数校验和处理
3. 查询id大于lastId的数据，按id升序返回
4. 只返回未逻辑删除的数据（is_deleted=0）
5. 客户端使用返回数据中的最大id作为下次查询的lastId

**时序图**：详见 [mermaid/query_api_flow.md](mermaid/query_api_flow.md)

## 5. 对外接口设计

### 5.1 联行号查询接口

#### 5.1.1 接口基本信息

| 项目 | 内容 |
|------|------|
| 接口名称 | 联行号数据查询接口 |
| 接口路径 | /api/cbs/cnaps/query |
| 请求方式 | GET |
| 接口描述 | 基于lastId的分页查询接口，返回本地存储的联行号数据 |

#### 5.1.2 请求参数

| 参数名 | 参数类型 | 是否必填 | 说明 | 默认值 | 备注 |
|--------|----------|----------|------|--------|------|
| lastId | Long | Y | 查询起始ID | 0 | 返回结果不包含该ID，首次查询传0 |
| limit | Integer | N | 本次希望获取的条数 | 1000 | 小于0按0处理，大于10000按10000处理 |
| beginUpdatedAt | Date | N | 更新时间起始过滤 | null | 不为空时，只返回updated_at >= beginUpdatedAt的数据 |
| isDeleted | Integer | N | 逻辑删除标记过滤 | null | 0-正常/1-已删除，不传则不过滤（返回全部数据） |

#### 5.1.3 响应参数

| 参数名 | 参数类型 | 说明 |
|--------|----------|------|
| code | String | 响应码：SUCCESS-成功，其他为失败 |
| message | String | 响应消息 |
| data | List | 联行号数据列表 |
| data[].id | Long | 主键ID |
| data[].bankCode | String | 银行行别代码 |
| data[].cityCode | String | 6位城市码 |
| data[].cnapsCode | String | 联行号 |
| data[].type | String | 联行号类别 |
| data[].expiredDate | Date | 结束日期 |
| data[].fullName | String | 网点全名 |
| data[].modifyDate | Date | 联行号更新时间 |
| data[].modifyType | String | 变更类别：I-新增/U-更新/D-作废 |
| data[].relateCode | String | 关联联行号 |
| data[].status | String | 行号状态：A-正常，其他异常 |
| data[].validDate | Long | 有效日期（时间戳） |
| data[].bankTypeName | String | 银行类型名称 |
| data[].provinceCode | String | 省份代码 |
| data[].cityName | String | 城市名称 |
| data[].provinceName | String | 省份名称 |

#### 5.1.4 响应示例

**成功响应**：
```json
{
  "code": "SUCCESS",
  "message": "查询成功",
  "data": [
    {
      "id": 1001,
      "bankCode": "102",
      "cityCode": "310000",
      "cnapsCode": "102290000012",
      "type": "001",
      "expiredDate": "2025-01-01 00:00:00",
      "fullName": "中国工商银行上海分行",
      "modifyDate": "2024-01-01 00:00:00",
      "modifyType": "U",
      "relateCode": "",
      "status": "A",
      "validDate": 1577808000000,
      "bankTypeName": "国有商业银行",
      "provinceCode": "31",
      "cityName": "上海市",
      "provinceName": "上海"
    }
  ]
}
```

**错误响应**：
```json
{
  "code": "PARAM_ERROR",
  "message": "参数错误：lastId不能为空",
  "data": null
}
```

#### 5.1.5 错误码说明

| 错误码 | 说明 | 处理建议 |
|--------|------|----------|
| SUCCESS | 成功 | - |
| PARAM_ERROR | 参数错误 | 检查请求参数是否符合规范 |
| SYSTEM_ERROR | 系统错误 | 联系技术支持 |
| DB_ERROR | 数据库错误 | 稍后重试或联系技术支持 |

## 6. 数据模型设计

### 6.1 BO对象

#### 6.1.1 CbsSyncJobParams
Job参数对象，用于解析定时任务的externalData。

| 字段 | 类型 | 说明 |
|------|------|------|
| channelType | String | 渠道类型 |
| pageSize | Integer | 每次查询的条数 |
| maxLoop | Integer | 最大循环次数 |

#### 6.1.2 CbsSyncRequest
调用外部银行接口的请求对象。

| 字段 | 类型 | 说明 |
|------|------|------|
| lastId | Long | 本地库中最大的联行号ID，首次传0 |
| limit | Integer | 本次希望同步的条数，默认1000 |

#### 6.1.3 CbsSyncResponse
外部银行接口的响应对象。

| 字段 | 类型 | 说明 |
|------|------|------|
| result | boolean | 是否成功 |
| message | String | 响应消息 |
| data | List<CbsSyncDataItem> | 联行号数据列表 |

**CbsSyncDataItem字段**：
- id: 主键ID（外部数据源）
- bankCode: 银行行别代码
- cityCode: 6位城市码
- cnapsCode: 联行号
- type: 联行号类别
- expiredDate: 结束日期
- fullName: 网点全名
- modifyDate: 联行号更新时间
- modifyType: 变更类别枚举（CbsModifyTypeEnum）
- relateCode: 关联联行号
- status: 行号状态枚举（CbsStatusEnum）
- validDate: 有效日期（时间戳）
- bankTypeName: 银行类型名称
- provinceCode: 省份代码
- cityName: 城市名称
- provinceName: 省份名称

#### 6.1.4 CbsChannelQueryRequest
内部渠道查询请求对象。

| 字段 | 类型 | 说明 |
|------|------|------|
| channel | String | 渠道类型 |
| lastId | Long | 上次查询的最大ID |
| limit | Integer | 本次查询条数 |

### 6.2 枚举定义

#### 6.2.1 CbsModifyTypeEnum
变更类别枚举：
- I: 新增
- U: 更新
- D: 作废（逻辑删除）

#### 6.2.2 CbsStatusEnum
行号状态枚举：
- A: 正常
- 其他: 异常

#### 6.2.3 BizTypeEnumV2.CBS_SYNC
业务类型枚举，用于PayGatewayAdaptor调用。

## 7. 核心类设计

### 7.1 类结构说明

| 类名 | 职责 | 说明 |
|------|------|------|
| CbsSyncJob | 同步任务调度 | 定时触发数据同步，解析Job参数，调用CbsSyncService执行同步 |
| CbsSyncService | 同步业务逻辑 | 处理联行号数据同步的核心业务逻辑，控制循环查询和数据保存 |
| CbsBankDataChannel | 银行渠道实现 | 通过PayGatewayAdaptor调用银行接口获取联行号数据 |
| CbsDataService | 数据服务层 | 处理数据的保存、更新和逻辑删除，根据cnaps_code判断新增或更新 |
| PayGatewayAdaptor | 网关适配器 | 封装网关调用逻辑，统一外部接口调用方式（已有组件） |
| CbsController | 查询接口控制器 | 对外提供联行号查询接口 |
| CbsQueryService | 查询服务层 | 处理查询业务逻辑 |

### 7.2 PayGatewayAdaptor使用说明

**调用方式**：
```java
// 在CbsBankDataChannel中注入PayGatewayAdaptor
@Autowired
private PayGatewayAdaptor payGatewayAdaptor;

// 构建请求参数
CbsSyncRequest syncRequest = CbsSyncRequest.build(lastId, limit);
String requestJson = JSON.toJSONString(syncRequest);

// 调用外部接口
CbsSyncResponse response = payGatewayAdaptor.sendMsg(
    request.getChannel(),    // 渠道代码（从Job参数获取）
    BizTypeEnumV2.CBS_SYNC,  // 业务类型
    requestJson,             // 请求JSON字符串
    CbsSyncResponse.class    // 响应类型
);
```

**参数说明**：
- **payChannelCode**：渠道代码，通过Job参数的channelType传入
- **bizTypeEnumV2**：业务类型枚举BizTypeEnumV2.CBS_SYNC
- **requestJson**：CbsSyncRequest序列化的JSON字符串
- **responseClass**：响应对象CbsSyncResponse的Class类型

**配置要求**：
- 需要在payGwMapping中配置渠道代码和业务类型的映射
- 配置格式：`{payChannelCode}_{bizType}: {"interfaceId":"xxx","appId":"xxx"}`
- interfaceId和appId由网关管理员提供

### 7.3 核心流程实现

#### 7.3.1 CbsSyncJob
```java
public JobResult execute(String externalData) {
    // 1. 解析Job参数
    CbsSyncJobParams params = parseParams(externalData);

    // 2. 执行同步
    int totalCount = cbsSyncService.executeSync(params);

    // 3. 返回结果
    return new JobResult(SUCCESS_CODE, "同步成功，共" + totalCount + "条数据");
}
```

#### 7.3.2 CbsSyncService
```java
public int executeSync(CbsSyncJobParams params) {
    Long lastId = 0L;
    int totalCount = 0;

    // 循环分页查询
    while (loopCount < params.getMaxLoop()) {
        // 1. 调用渠道查询数据
        CbsSyncResponse response = cbsBankDataChannel.queryData(request);

        // 2. 批量保存数据
        int saveCount = cbsDataService.batchSaveOrUpdate(dataList, channelType);
        totalCount += saveCount;

        // 3. 更新lastId
        lastId = dataList.stream().map(CbsSyncDataItem::getId).max(Long::compareTo).orElse(lastId);

        // 4. 判断是否结束
        if (dataList.size() < params.getPageSize()) {
            break;
        }
    }

    return totalCount;
}
```

#### 7.3.3 CbsDataService
```java
public int batchSaveOrUpdate(List<CbsSyncDataItem> dataList, String channelType) {
    for (CbsSyncDataItem item : dataList) {
        CbsCnapsInfo entity = convertToEntity(item, channelType);
        CbsCnapsInfo existing = cbsCnapsInfoMapper.selectByCnapsCode(entity.getCnapsCode());

        if (existing != null) {
            // 更新记录
            entity.setId(existing.getId());
            if (CbsModifyTypeEnum.DELETE.equals(item.getModifyType())) {
                entity.setIsDeleted(1);
            }
            cbsCnapsInfoMapper.updateByPrimaryKey(entity);
        } else {
            // 新增记录
            if (CbsModifyTypeEnum.DELETE.equals(item.getModifyType())) {
                entity.setIsDeleted(1);
            }
            insertList.add(entity);
        }
    }

    // 批量插入
    if (!insertList.isEmpty()) {
        cbsCnapsInfoMapper.batchInsert(insertList);
    }
}
```

## 8. 异常处理与监控

### 8.1 异常处理策略

| 异常场景 | 处理策略 | 说明 |
|----------|----------|------|
| 外部接口调用失败 | 记录错误日志，发送告警，任务标记为失败 | 接口返回result=false或返回null时抛出异常终止同步 |
| 数据库连接异常 | 记录错误日志，发送告警，任务标记为失败 | 检查数据库连接配置和状态 |
| 单条数据转换异常 | 记录异常数据，跳过该条数据继续处理 | 避免单条数据异常影响整体同步，记录日志便于排查 |
| 单条数据保存异常 | 记录异常数据，跳过该条数据继续处理 | 避免单条数据异常影响整体同步，记录日志便于排查 |
| 批量插入异常 | 记录错误日志，抛出异常回滚事务 | 批量插入失败需要回滚整个批次 |
| 参数校验失败 | 返回参数错误响应 | 提示调用方检查参数 |
| 达到maxLoop限制 | 记录警告日志，正常返回已同步数据量 | 可能还有未同步数据，需要检查配置或手动补偿 |

### 8.2 监控指标

| 监控项 | 指标说明 | 告警阈值 |
|--------|----------|----------|
| 同步任务执行状态 | 任务成功/失败状态 | 失败时立即告警 |
| 同步数据量 | 每次同步的数据条数 | 连续3次为0时告警 |
| 同步耗时 | 任务执行时长 | 超过30分钟告警 |
| 接口调用成功率 | 查询接口的成功率 | 低于95%告警 |
| 接口响应时间 | 查询接口的平均响应时间 | 超过3秒告警 |

## 9. Job配置说明

### 9.1 定时任务配置

| 配置项 | 配置值 | 说明 |
|--------|--------|------|
| 任务名称 | cbsSyncJob | 联行号数据同步任务 |
| 执行频率 | 0 0 2 * * ? | 每天凌晨2点执行 |
| 超时时间 | 30分钟 | 超过30分钟强制终止 |
| Job参数 | JSON格式 | {"channelType":"CMBCPAY","pageSize":1000,"maxLoop":100} |

**Job参数说明**：
- channelType: 渠道类型，如CBS_BANK
- pageSize: 每次查询的数据条数，默认1000
- maxLoop: 最大循环次数，防止无限循环，默认100

### 9.2 渠道配置

**网关配置（payGwMapping）**：

| 配置项 | 说明 | 示例值 |
|--------|------|--------|
| payChannelCode | 渠道代码 | CBS_BANK |
| bizType | 业务类型 | CBS_SYNC |
| interfaceId | 网关接口ID | cbs_cnaps_query |
| appId | 网关应用ID | payment_cbs |

**配置格式**：
```yaml
payment:
  payGwMapping:
    CBS_BANK_CBS_SYNC: '{"interfaceId":"cbs_cnaps_query","appId":"payment_cbs"}'
```

**Job参数示例**：
```json
{
  "channelType": "CBS_BANK",
  "pageSize": 1000,
  "maxLoop": 100
}
```

## 10. 部署说明

### 10.1 部署依赖

- JDK 1.8+
- MySQL 5.7+
- Spring Boot 2.x

### 10.2 部署注意事项

1. **数据库初始化**：部署前需执行SQL DDL创建表结构
2. **渠道配置**：根据实际环境配置渠道接口地址和认证信息
3. **定时任务**：根据业务需求调整任务执行频率
4. **监控告警**：配置监控指标和告警通知渠道
5. **权限申请**：确保应用有外部接口的访问权限

### 10.3 数据迁移

如果存在历史数据需要迁移：
1. 首次同步建议设置较大的pageSize（如10000）
2. 可以手动执行多次同步任务加快数据同步
3. 同步完成后恢复正常的定时任务配置

## 11. 总结

本设计文档完成了CBS联行号同步系统的详细设计，包括：

1. **数据库设计**：定义了联行号数据表结构，支持增量更新和逻辑删除
2. **同步Job设计**：实现基于lastId的分页查询和循环同步，支持maxLoop防止无限循环
3. **数据模型设计**：定义了完整的BO对象和枚举类型，规范数据交互格式
4. **核心类设计**：明确各类职责，CbsSyncJob负责调度，CbsSyncService负责业务逻辑，CbsDataService负责数据存储
5. **查询接口设计**：提供基于lastId的分页查询接口，支持增量数据获取
6. **异常处理**：定义了完善的异常处理策略和监控指标
7. **部署方案**：提供了详细的部署依赖和注意事项

**关键实现要点**：
- 通过maxLoop参数控制循环次数，防止无限循环
- 根据cnaps_code判断记录是否存在，决定新增或更新
- modifyType=D时设置is_deleted=1实现逻辑删除
- 使用PayGatewayAdaptor统一调用外部银行接口
- 批量插入提升数据保存性能

系统设计遵循简单实用原则，避免过度设计，确保功能可快速落地实施。

