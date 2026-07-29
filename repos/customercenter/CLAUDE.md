# CLAUDE.md

本文件为 Claude Code (claude.ai/code) 在此代码仓库中工作时提供指导。**务必使用中文进行交互**

## 项目概述

**客户中心** - 基于 Spring Boot 的多模块 Maven 项目、微服务系统，用于客户和银行卡管理。

**关键区别：**
- 用户中心：用户注册登录时的信息及用户操作记录的信息
- 客户中心：实名（有源通过）后用户的信息会变为客户信息

## 模块架构

这是一个多模块 Maven 项目，包含以下模块：

- **customercenter-bootstrap**: 项目启动包，应用入口点和启动配置
- **customercenter-api**: 多主体项目启动包
- **customercenter**: 核心客户和银行卡模块
  - `customer/`: 客户模块
  - `card/`: 银行卡模块
- **customercenter-operation**: 运营管理模块
- **customercenter-base**: 基础模块，具有通用性（公共 util 和 openapi 服务），其他应用可以引用的包
- **customercenter-common**: 公共 DTOs、VOs、常量和验证器，其他应用可以引用的包
- **customercenter-feignclient**: Feign 客户端接口，用于服务间通信，其他应用可以引用的包
- **customercenter-migration**: 数据迁移模块

### 包结构

每个业务模块遵循标准结构：
- `controller/`: REST API 接口
- `service/`: 业务逻辑层
- `repository/`: 数据访问层（封装 MyBatis mapper）
- `mapper/`: MyBatis mapper 接口
- `po/`: 持久化对象（数据库实体）
- `configuration/`: 模块特定配置
- `producer/`: RabbitMQ/Kafka 消息生产者
- `consumer/`: 消息消费者

通用模块结构：
- `req/`: 请求 DTOs
- `resp/`: 响应 DTOs
- `vo/`: 值对象
- `constant/`: 常量和枚举

## 编译和测试命令

### 必需的 Maven Profiles
所有 Maven 命令必须包含这些 profiles: `-P arch-v2,nexus,jdk17,sit,sit-sub`

### 编译命令

```bash
# 编译项目（跳过测试）
mvn clean compile -P arch-v2,nexus,jdk17,sit,sit-sub -DskipTests

# 打包项目（跳过测试）
mvn clean package -P arch-v2,nexus,jdk17,sit,sit-sub -DskipTests

# 编译项目（包含测试）
mvn clean compile -P arch-v2,nexus,jdk17,sit,sit-sub

# 打包项目（包含测试）
mvn clean package -P arch-v2,nexus,jdk17,sit,sit-sub
```

### 测试命令

```bash
# 运行所有单元测试
mvn test -P arch-v2,nexus,jdk17,sit,sit-sub

# 运行指定模块的单元测试（例如 customercenter-base 模块）
mvn test -P arch-v2,nexus,jdk17,sit,sit-sub -pl customercenter-base

# 运行指定测试类
mvn test -P arch-v2,nexus,jdk17,sit,sit-sub -Dtest=YourTestClassName

# 运行指定测试方法
mvn test -P arch-v2,nexus,jdk17,sit,sit-sub -Dtest=YourTestClassName#testMethodName

# 跳过编译直接运行测试（如果代码已经编译过）
mvn surefire:test -P arch-v2,nexus,jdk17,sit,sit-sub
```

### 本地运行

1. 添加 `-Dspring.profiles.active=local` 作为启动参数
2. 在 IntelliJ IDEA 中，选择 maven profiles: `arch-v2`、`sit`、`sit-sub`、`jdk17`
3. 有的 IDEA 版本只需要在 active profiles 项添加 "local" 即可

## 开发规范

### 分层架构规则

**重要规则：** 不允许在 Service 层直接使用 mapper，而应该使用 repository 来操作数据访问。
**特别注意：禁止将生产客户的数据用在测试环境**

```
Controller → Service → Repository → Mapper → Database
```

### 返回值处理

使用 `ResponseUtil`（位于 `customercenter-base/src/main/java/cn/caijiajia/customercenter/base/util/ResponseUtil.java`）统一封装所有 API 返回值：

```java
// 成功返回
return ResponseUtil.success(data);

// 成功返回（带数据转换）
return ResponseUtil.success(entity, TargetDto.class);

// 成功返回（列表转换）
return ResponseUtil.success(entityList, TargetDto.class);

// 失败返回
return ResponseUtil.fail(CodeEnum.ERROR_CODE);
```

支持 List<T> 的泛型结构和自动 ModelMapper 转换。

### 请求 DTOs

Http 请求 Dto 需要继承 `AbstractBaseReq`，统一封装公共请求参数。

### 错误处理

- 客户中心开发数据结构应尽量简单无冗余，避免过度设计和封装
- 任何异常抛出都必须明确知道原因
- 禁止将不明确的错误传递给上游系统
- 复杂业务逻辑需要有规范的注释

### 单测规范

**所有单元测试必须：**
1. 继承 `BaseMockTest` 类（位于 `src/test/java/base/BaseMockTest.java`）
2. 使用 Mockito 工具进行 mock
3. Mock 数据放在 `resources/mockData` 目录下作为 JSON 文件
4. 单测要覆盖类的所有函数，不要有遗漏，包括异常情况
5. 使用提供的工具方法：
   - `toObject(String path, Class<T> valueType)` - 将 JSON 文件转换为对象
   - `toList(String path, Class<T> valueType)` - 将 JSON 文件转换为列表
   - `toMap(String path, TypeReference<T> tTypeReference)` - 将 JSON 文件转换为 Map

**测试结构：**
```
src/test/
├── java/
│   └── base/
│       ├── BaseMock.java        # 提供 JSON 文件读取工具
│       └── BaseMockTest.java    # 所有测试都继承此类
└── resources/
    └── mockData/
        ├── customer/            # 客户相关 mock 数据
        └── card/                # 银行卡相关 mock 数据
```

**禁止：** 在测试类中定义魔法 mock 数据，必须使用 JSON 文件统一管理。

## 核心依赖

本项目使用 `springboot-service-dependencies`，包含：
- mvc-starter
- feign-starter
- registryplus-starter
- sysconfig-starter
- vault-starter
- traceplus-starter

消息中间件：
- rabbitmq-starter
- kafka-starter

关键类库：
- MapStruct 1.5.3.Final（对象映射）
- ModelMapper 1.1.0（ResponseUtil 使用）
- Mockito 4.3.0（测试）
- Hutool 5.8.27（工具类）
- Guava 32.0.1-jre
- libphonenumber 8.12.40（手机号处理）

## 集成测试

本地测试使用 Apifox 统一管理接口用例。

## 应用入口

主应用类：`customercenter-bootstrap/src/main/java/cn/caijiajia/customercenter/bootstrap/Application.java`

应用使用：
- `@ComponentScan({"cn.caijiajia", "cn.sunline"})` - 扫描内部和 sunline 包
- `@EnableFeignClients(basePackages = {"cn.caijiajia"})` - 启用 Feign 客户端
- `@EnableDiscoveryClient` - 服务发现
- XML 配置：`applicationContext.xml`、`applicationContext-loan-proxy.xml`

## 功能文档索引

> **编码和需求分析时，务必先查阅对应的详细文档**，获取完整的接口定义、处理流程、数据操作和外部依赖信息。

### 外部服务（Controller）

详细索引见 → [docs/external-services/README.md](docs/external-services/README.md)

| 业务域 | 入口数 | 详细文档 | 关键能力 |
|--------|-------|---------|---------|
| 客户核心管理 | 1 Controller (18方法) | [01-客户核心管理](docs/external-services/01-客户核心管理.md) | 客户创建(两阶段)、实名认证、信息更新、状态管理、注销、快照、变更日志 |
| 银行卡管理 | 3 Controller (21方法) | [02-银行卡管理](docs/external-services/02-银行卡管理.md) | 银行卡绑定/解绑、默认卡设置、卡BIN识别、实名卡认证 |
| 客户联系信息管理 | 2 Controller (12方法) | [03-客户联系信息管理](docs/external-services/03-客户联系信息管理.md) | 联系人管理、手机号管理、地址管理、号码服务(分库分表) |
| 客户辅助功能 | 5 Controller (34方法) | [04-客户辅助功能](docs/external-services/04-客户辅助功能.md) | 年龄计算、敏感词检测、身份证校验、地址解析、行政区划、补件、客户属性 |
| 运营管理 | 6 Controller + 1 Job (18方法) | [05-运营管理](docs/external-services/05-运营管理.md) | 客户注销(多系统校验)、模板配置(BPM审批)、信息视图(脱敏)、敏感日志、黑名单 |

### 内部任务（Job）

详细索引见 → [docs/internal-jobs/README.md](docs/internal-jobs/README.md)

| 业务域 | 任务数 | 详细文档 | 关键能力 |
|--------|-------|---------|---------|
| 客户数据维护任务 | 7 Job (有效6个) | [01-客户数据维护任务](docs/internal-jobs/01-客户数据维护任务.md) | 号码服务修复、实名卡刷新、变更日志修复、影像刷新、数据一致性校验 |

### 按需求关键词快速定位

在做需求分析或功能开发时，可根据以下关键词定位到对应文档：

| 需求关键词 | 定位文档 | 核心入口类 |
|-----------|---------|-----------|
| 客户创建、预创建、实名、开户 | [01-客户核心管理](docs/external-services/01-客户核心管理.md) | `CustomerController.preCreate/create` |
| 客户信息更新、学历、收入 | [01-客户核心管理](docs/external-services/01-客户核心管理.md) | `CustomerController.updateInfo` |
| 客户注销、销户 | [05-运营管理](docs/external-services/05-运营管理.md) | `CustomerOperationController.cancel` |
| 客户信息查询、详情 | [01-客户核心管理](docs/external-services/01-客户核心管理.md) | `CustomerController.getByUid/getCustomer` |
| 客户快照、数据对比 | [01-客户核心管理](docs/external-services/01-客户核心管理.md) | `CustomerController.snapshot` |
| 变更日志、操作记录 | [01-客户核心管理](docs/external-services/01-客户核心管理.md) | `CustomerController.getCustomerChangeLog` |
| 银行卡绑定、解绑、换卡 | [02-银行卡管理](docs/external-services/02-银行卡管理.md) | `CardController.dealPutCard/unbindCard` |
| 卡BIN、银行识别 | [02-银行卡管理](docs/external-services/02-银行卡管理.md) | `CardBinController.getCardBinByCardNo` |
| 默认卡、卡列表 | [02-银行卡管理](docs/external-services/02-银行卡管理.md) | `CardController.setDefaultCard/queryCard` |
| 联系人、紧急联系人 | [03-客户联系信息管理](docs/external-services/03-客户联系信息管理.md) | `CustomerContactController.addContact/queryContactInfo` |
| 手机号、客户号码 | [03-客户联系信息管理](docs/external-services/03-客户联系信息管理.md) | `CustomerContactController.addMobile/getMobiles` |
| 地址、居住地、户籍 | [03-客户联系信息管理](docs/external-services/03-客户联系信息管理.md) | `CustomerContactController.addAddress/getAddress` |
| 号码服务、通讯录采集 | [03-客户联系信息管理](docs/external-services/03-客户联系信息管理.md) | `ContactCollectionController.batchSave` |
| 年龄计算、内部员工 | [04-客户辅助功能](docs/external-services/04-客户辅助功能.md) | `CustomerOpenApiController` |
| 敏感词、黑名单 | [04-客户辅助功能](docs/external-services/04-客户辅助功能.md) + [05-运营管理](docs/external-services/05-运营管理.md) | `CustomerOpenApiController` / `SystemSupportController` |
| 地址解析、省市区 | [04-客户辅助功能](docs/external-services/04-客户辅助功能.md) | `CustomerParseAddressController` |
| 行政区划代码 | [04-客户辅助功能](docs/external-services/04-客户辅助功能.md) | `DistrictCodeController` |
| 补件、补充资料 | [04-客户辅助功能](docs/external-services/04-客户辅助功能.md) | `SupplementController` |
| 客户属性、自定义属性 | [04-客户辅助功能](docs/external-services/04-客户辅助功能.md) | `CustomerPropertyController` |
| 模板配置、审批流 | [05-运营管理](docs/external-services/05-运营管理.md) | `CustomerTemplateController` |
| 信息视图、脱敏查询 | [05-运营管理](docs/external-services/05-运营管理.md) | `ViewDetailController` |
| 敏感信息日志、审计 | [05-运营管理](docs/external-services/05-运营管理.md) | `SensitiveInfoController` |
| 系统枚举、配置推送 | [05-运营管理](docs/external-services/05-运营管理.md) | `SystemSupportController` / `PushSystemConfigJob` |
| 号码修复、数据治理 | [01-客户数据维护任务](docs/internal-jobs/01-客户数据维护任务.md) | `CustomerContactCollectionFixJob` |
| 实名卡刷新、卡数据修复 | [01-客户数据维护任务](docs/internal-jobs/01-客户数据维护任务.md) | `CustomerCardRealNameFixJob` |
| 影像刷新、照片修复 | [01-客户数据维护任务](docs/internal-jobs/01-客户数据维护任务.md) | `CustomerImageFixJob` |
| 数据一致性校验 | [01-客户数据维护任务](docs/internal-jobs/01-客户数据维护任务.md) | `HistoryDataCheckJob` |

### 核心数据表速查

| 数据表 | 所属业务域 | 说明 | 详细文档 |
|--------|-----------|------|---------|
| `customer_main_info` | 客户核心 | 客户主信息（uid、customer_no、name、certificate_no） | [01-客户核心管理](docs/external-services/01-客户核心管理.md) |
| `customer_channel_info` | 客户核心 | 渠道信息 | [01-客户核心管理](docs/external-services/01-客户核心管理.md) |
| `customer_contact_info` | 联系信息 | 联系人信息（含排序机制） | [03-客户联系信息管理](docs/external-services/03-客户联系信息管理.md) |
| `customer_mobile_info` | 联系信息 | 手机号信息（双写 contact_collection） | [03-客户联系信息管理](docs/external-services/03-客户联系信息管理.md) |
| `customer_address_info` | 联系信息 | 地址信息（多类型） | [03-客户联系信息管理](docs/external-services/03-客户联系信息管理.md) |
| `customer_contact_collection` | 联系信息 | 号码服务表（ShardingSphere 分库分表） | [03-客户联系信息管理](docs/external-services/03-客户联系信息管理.md) |
| `customer_work_info` | 客户核心 | 工作信息 | [01-客户核心管理](docs/external-services/01-客户核心管理.md) |
| `card` | 银行卡 | 银行卡主表（uid、card_no、card_type） | [02-银行卡管理](docs/external-services/02-银行卡管理.md) |
| `card_bin` | 银行卡 | 卡BIN信息（Guava Cache 缓存） | [02-银行卡管理](docs/external-services/02-银行卡管理.md) |
| `card_backup` | 银行卡 | 卡备份表 | [02-银行卡管理](docs/external-services/02-银行卡管理.md) |
| `customer_change_log` | 运营管理 | 变更日志 | [05-运营管理](docs/external-services/05-运营管理.md) |
| `customer_template_properties` | 运营管理 | 模板配置属性（JSON 结构） | [05-运营管理](docs/external-services/05-运营管理.md) |
| `customer_snapshot` | 客户核心 | 客户快照 | [01-客户核心管理](docs/external-services/01-客户核心管理.md) |
| `customer_supplement` | 辅助功能 | 补件信息 | [04-客户辅助功能](docs/external-services/04-客户辅助功能.md) |
| `customer_property` | 辅助功能 | 客户自定义属性（策略模式） | [04-客户辅助功能](docs/external-services/04-客户辅助功能.md) |

所有表遵循以下原则：
- 使用 uid 作为业务主键关联
- 包含 created_at、updated_at 审计字段
- 支持软删除

### 关键设计模式与技术方案

| 模式/方案 | 应用场景 | 涉及文档 |
|-----------|---------|---------|
| 两阶段创建（preCreate + create） | 客户创建流程 | [01-客户核心管理](docs/external-services/01-客户核心管理.md) |
| 多系统并发校验（CompletableFuture） | 客户注销流程 | [05-运营管理](docs/external-services/05-运营管理.md) |
| 策略模式（Strategy） | 地址解析、客户属性存取 | [04-客户辅助功能](docs/external-services/04-客户辅助功能.md) |
| Redis + DB 双层缓存 | 行政区划代码查询 | [04-客户辅助功能](docs/external-services/04-客户辅助功能.md) |
| ShardingSphere 分库分表 | 号码服务 contact_collection 表 | [03-客户联系信息管理](docs/external-services/03-客户联系信息管理.md) |
| 分布式锁（Redis） | 联系人操作、数据修复 Job | [03-联系信息](docs/external-services/03-客户联系信息管理.md) / [01-数据维护](docs/internal-jobs/01-客户数据维护任务.md) |
| 游标分页（Redis cursor） | 数据修复 Job 批量处理 | [01-客户数据维护任务](docs/internal-jobs/01-客户数据维护任务.md) |
| BPM 审批工作流 | 模板配置变更审批 | [05-运营管理](docs/external-services/05-运营管理.md) |
| Spring Event + @Async | 客户变更事件异步通知 | [01-客户核心管理](docs/external-services/01-客户核心管理.md) |
| BizFlow 调度引擎 | 数据一致性校验任务 | [01-客户数据维护任务](docs/internal-jobs/01-客户数据维护任务.md) |

## 外部服务依赖

系统集成了多个内部微服务：

**身份认证服务：**
- `idaas-feignclient` - 身份认证服务
- `idaas-starter-flow` - 认证流程组件

**业务服务：**
- `account-feignclient` - 账户服务
- `vipship-feignclient` - 会员服务
- `lendengine-feignclient` - 借贷引擎
- `riskbizcore-feignclient` - 风控业务核心
- `tradeorder-feignclient` - 交易订单服务
- `user-feignclient` - 用户服务

**数据服务：**
- `personas-feignclient` - 用户画像服务
- `imagedata-feignclient` - 图像数据服务
- `onemeta-feignclient` - 元数据服务

## 核心业务枚举

### 客户状态枚举
- `ACTIVE` - 激活状态
- `CLOSED` - 已注销
- `BLOCKED` - 已冻结

### 证件类型枚举
- `ID_CARD(1)` - 身份证
- `PASSPORT(2)` - 护照

### 学历枚举（按级别从高到低）
- `DOCTOR` - 博士（级别 8）
- `MASTER` - 硕士（级别 7）
- `BACHELOR` - 本科（级别 6）
- `POST_SECONDARY` - 大专（级别 5）
- `HIGH` - 高中（级别 4）
- 更多...

### 婚姻状态枚举
- `UNMARRIED` - 未婚
- `MARRIED` - 已婚
- `OTHER` - 其他

### 客户地址类型枚举
- `HOUSEHOLD_ADDRESS` - 户籍地址
- `RESIDENCE_ADDRESS` - 居住地址
- `WORK_ADDRESS` - 工作地址
- `COMMUNICATION_ADDRESS` - 通讯地址
- 更多...

### 联系人关系枚举
- `USER_RELATION_SELF` - 本人
- `USER_RELATION_PARENT` - 父母
- `USER_RELATION_SPOUSE` - 配偶
- `USER_RELATION_FRIEND` - 朋友
- `USER_RELATION_COLLEAGUE` - 同事
- 更多...

### 银行卡类型枚举
- `CREDIT` - 信用卡
- `DEBIT` - 储蓄卡

### 业务场景枚举 (SceneEnum)

按场景类型分类：

**交易类型开户：**
- `FLASH_PAY` - 闪付二类户
- `VIP_CUSTOMER` - VIP 交易开户

**申请类型：**
- `APPLY` - 申请
- `REAPPLY` - 重申
- `CHANNEL_APPLY` - API 渠道进件

**补件类型：**
- `COMMON_SUPPLEMENT` - 通用补件
- `LEND_SUPPLEMENT` - 贷中补件
- `CUSTOMER_FIX` - 客服修改资料

**绑卡类型：**
- `APPLY_BIND_CARD` - 申请流程绑卡
- `MY_PAGE_BIND_CARD` - 个人中心绑卡
- `LEND_BIND_CARD` - 贷中/借款绑卡
- `REPAY_BIND_CARD` - 还款绑卡
- `UNBIND_CARD` - 解绑卡

完整枚举列表参见 `docs/business-enums.md`

## 设计模式应用

> 各模式的详细实现请查阅对应的功能文档（见上方"功能文档索引"章节）。

| 模式 | 说明 | 代码示例 |
|------|------|---------|
| Repository 模式 | Service 层通过 Repository 访问数据，禁止直接使用 Mapper | `CustomerMainRepo.getByUid(uid)` |
| Builder 模式 | 事件对象构建 | `CustomerEvent.builder().uid().eventType().build()` |
| Template Method | 客户信息处理基类 `CustomerInfoBaseBo`：`validate() → process()` | 继承并实现 `validate/process` |
| Strategy 模式 | 地址解析策略、客户属性存取策略 | `AddressParseStrategy` |

## 性能优化策略

- **数据库索引**：customer_no、certificate_no、uid、card_no 等高频查询字段
- **缓存**：Guava Cache（卡BIN、枚举）、Redis（行政区划、客户信息、分布式锁）
- **异步处理**：`@EventListener` + `@Async` 事件驱动
- **分库分表**：ShardingSphere 用于号码服务 contact_collection 表
- **游标分页**：Redis cursor 用于数据修复 Job 批量处理

## 单测特别注意事项

**重要规则：**
- 新增单元测试时不允许修改源文件
- 如果发现源文件有 bug，提示问题所在，不要擅自修改
- 单测代码要尽量做到方法复用，不要写很多重复的代码
- **所有单测都要有断言**

## SpringBoot Profile 说明

- `local` - 本地运行
- `sit` - 测试环境运行

## 通用响应格式

所有接口都使用统一的响应格式：

```json
{
    "success": true,
    "code": "200",
    "message": "操作成功",
    "data": {},
    "timestamp": "2024-01-01T00:00:00"
}
```

## 异常处理

### 统一异常处理
使用 `@ControllerAdvice` 进行全局异常处理。

### 异常分类
- `BusinessException` - 业务异常
- `ValidationException` - 参数验证异常
- `SystemException` - 系统异常
- `DataException` - 数据异常

## 安全设计

1. 所有接口都需要通过身份验证
2. 敏感信息接口有额外的权限控制
3. 支持接口级别的访问频率限制
4. 重要操作会记录审计日志
5. 敏感信息加密存储和脱敏处理

## 监控与运维

- 集成 Spring Boot Actuator
- 支持健康检查
- 提供应用信息端点
- 支持指标监控
- 关键接口使用 `@ApiMonitor` 注解进行监控

## **重要要求**
- 所有编码和单测都要依赖./docs目录的内容，不知道的不要瞎编

---

**文档维护信息：**
- 文档版本：2.0.0
- 最后更新：2026 年 3 月
- 负责人：林选伟
