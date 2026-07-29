# customercenter - 客户中心

## 基本信息

- **仓库地址：** `git@gitlab.caijj.net:yanfayibu/server-trade/customercenter.git`
- **所属部门：** 研发一部（yanfayibu）
- **仓库路径：** `repos/customercenter/`
- **Java文件数：** 781（总文件数 1034）
- **最近更新：** 2026-05-26
- **最新提交：** `34b7fa7` - Merge branch 'feature/init_sys_doc' into 'master' (2026-05-22)

## 定位

客户信息管理、客户生命周期、权限体系。覆盖四个产品域之一。是一个多模块 Maven 项目，主业务在 `customercenter` 模块。

---

## 一、模块总览（9个模块）

| 模块 | 说明 | Java文件 |
|------|------|---------|
| `customercenter` | **核心业务模块**：卡片管理 + 客户管理 | 276 |
| `customercenter-api` | API入口（Application启动类） | 1 |
| `customercenter-bootstrap` | 启动引导模块 | 1 |
| `customercenter-base` | 基础组件：切面、配置、工具类、模板服务 | 46 |
| `customercenter-common` | 公共DTO：Req/Resp/VO/枚举/消息定义 | 168 |
| `customercenter-feignclient` | Feign客户端接口 + SDK代理层 | 37 |
| `customercenter-operation` | 运营后台：客户销户、模板管理、敏感信息、视图 | 99 |
| `customercenter-migration` | 数据迁移：老系统→新系统数据同步 | 149 |
| `customercenter-template-sdk` | 模板SDK独立模块 | 4 |

---

## 二、核心业务模块 `customercenter`

### 2.1 卡片管理（card/） — 291 Java 中的核心子包

```
card/
├── controller/
│   ├── CardController              # 银行卡管理入口（主）
│   ├── CardBinController           # 卡BIN管理
│   ├── InputItemController         # 输入项管理
│   └── TestController              # 测试接口
├── mapper/
│   ├── CardMapper                  # 银行卡表
│   ├── CardBinMapper               # 卡BIN表
│   ├── CardBackupMapper            # 卡片备份
│   ├── CardBindRelationMapper      # 卡片绑定关系
│   ├── CardBusinessMapper          # 银行卡业务
│   ├── CardChangeLogMapper         # 卡片变更日志
│   ├── CardChannelMapper           # 卡片渠道
│   └── CardSignContractLogMapper   # 签约日志
├── po/                             # 对应8个PO实体
├── repository/                     # 对应8个Repository
├── service/
│   ├── CardService                 # 银行卡核心服务
│   ├── CardBinService              # 卡BIN服务
│   ├── CardChangeLogService        # 变更日志服务
│   └── InputItemService            # 输入项服务
├── consumer/
│   ├── CardBinConsumer             # 卡BIN消息消费
│   └── DeleteCardConsumer          # 删卡消息消费
├── producer/
│   ├── CardProducer                # 卡片消息生产
│   ├── CardExchange                # 交换机定义
│   └── CardEventBuilder            # 事件构建器
├── configuration/CardConfigs       # 银行卡配置
└── bo/                             # 业务对象（CardUidCountBo、BankNameMappingRuleConfig等）
```

### 2.2 客户管理（customer/） — 核心子包

```
customer/
├── controller/
│   ├── CustomerController          # 客户信息管理（主入口）
│   ├── CustomerContactController   # 客户联系方式
│   ├── ContactCollectionController # 通讯录采集
│   ├── CustomerHashController      # 客户哈希
│   ├── CustomerOpenApiController   # 对外API
│   ├── CustomerParseAddressController  # 地址解析
│   ├── CustomerPropertyController  # 资产信息
│   ├── CustomerWorkController      # 职业信息
│   ├── DistrictCodeController      # 区域编码
│   ├── SupplementController        # 补充信息
│   ├── CustomerTestController      # 测试接口
│   └── TestCustomerController      # 测试接口
├── mapper/（23个）
│   ├── CustomerMainInfoMapper       # 客户主信息
│   ├── CustomerMobileInfoMapper     # 手机信息
│   ├── CustomerAddressInfoMapper    # 地址信息
│   ├── CustomerAddressParseInfoMapper  # 地址解析
│   ├── CustomerChangeLogMapper      # 变更日志
│   ├── CustomerChangeDetailMapper   # 变更明细
│   ├── CustomerChannelInfoMapper    # 渠道信息
│   ├── CustomerCompanyInfoMapper    # 公司信息
│   ├── CustomerContactInfoMapper    # 联系人
│   ├── CustomerContactCollectionMapper  # 通讯录采集
│   ├── CustomerContactCollectionFixMapper  # 通讯录修复
│   ├── CustomerEducationInfoMapper  # 教育信息
│   ├── CustomerErrTagRecordMapper   # 错误标签
│   ├── CustomerHashMapper           # 客户哈希
│   ├── CustomerHouseInfoMapper      # 房产信息
│   ├── CustomerHousingFundInfoMapper  # 公积金
│   ├── CustomerInsuranceInfoMapper  # 保险信息
│   ├── CustomerNoMappingMapper      # 编号映射
│   ├── CustomerSupplementInfoMapper # 补充信息
│   ├── CustomerVehicleInfoMapper    # 车辆信息
│   ├── CustomerWorkInfoMapper       # 职业信息
│   ├── AddressCodeMapper            # 地址编码
│   ├── ContactPermissionMapper      # 通讯录权限
│   ├── DistrictAreaInfoMapper       # 行政区划
│   └── DistrictAreaChangeInfoMapper # 区划变更
├── po/                             # 对应25个PO实体
├── repository/                     # 对应25个Repository
├── service/
│   ├── ICustomerService / impl/CustomerServiceImpl              # 客户核心
│   ├── ICustomerMainService / impl/CustomerMainServiceImpl      # 主信息
│   ├── ICustomerContactService / impl/CustomerContactServiceImpl  # 联系人
│   ├── ICustomerContactCollectionService / impl/...             # 通讯录
│   ├── ICustomerChannelService / impl/CustomerChannelServiceImpl  # 渠道
│   ├── ICustomerHashService / impl/CustomerHashServiceImpl      # 哈希
│   ├── ICustomerEducationService / impl/...                     # 教育
│   ├── ICustomerWorkService / impl/...                          # 职业
│   ├── ICustomerSupplementService / impl/...                    # 补充信息
│   ├── ICustomerOpenApiService / impl/...                       # 开放API
│   ├── ICustomerPropertyService / impl/...                      # 资产总接口
│   ├── ICustomerAddressParseService / impl/...                  # 地址解析
│   ├── property/ICustomerPropertyInfoService                    # 资产信息接口
│   │   └── impl/
│   │       ├── CustomerCompanyServiceImpl       # 公司资产
│   │       ├── CustomerHouseInfoServiceImpl     # 房产资产
│   │       ├── CustomerHousingFundInfoServiceImpl # 公积金资产
│   │       ├── CustomerInsuranceInfoServiceImpl # 保险资产
│   │       └── CustomerVehicleInfoServiceImpl   # 车辆资产
│   ├── customerAddressParseInfo/
│   │   ├── AddressParserService        # 地址解析服务
│   │   ├── DistrictCodeService         # 区域编码服务
│   │   ├── AbstractCustomerAddressParser  # 解析器抽象
│   │   ├── ICustomerAddressParseType   # 解析类型接口
│   │   └── impl/
│   │       ├── IdCardAddressParser     # 身份证地址解析
│   │       ├── IdCardNoParser          # 身份证号解析
│   │       ├── MobileParser            # 手机号解析
│   │       ├── IpAddressParser         # IP解析
│   │       ├── LbsAddressParser        # LBS解析
│   │       ├── NetworkProxyAddressParser  # 代理地址解析
│   │       ├── CompanyNameParser       # 公司名解析
│   │       └── LocationAddressParser   # 位置解析
│   ├── district/                       # 行政区划（5个类）
│   ├── events/                         # 事件驱动
│   ├── datafix/                        # 数据修复
│   ├── CharacterFilterService          # 字符过滤
│   ├── CustomerNoService               # 编号生成
│   ├── CustomerSnapshotService         # 快照服务
│   ├── CustomerFixService              # 修复服务
│   ├── CustomerChangeLogFixService     # 变更日志修复
│   └── ImagedataService                # 图像数据
├── consumer/
│   └── CustomerConsumer           # 客户消息消费
├── producer/
│   ├── CustomerProducer                # 客户消息生产
│   ├── Exchange                        # 交换机定义
│   ├── CustomerEventBuilder            # 事件构建器
│   └── IDCardPhotoEventMsg             # 身份证照片事件
├── feignclient/
│   ├── DivisionCodeFeignClient         # 区划编码
│   ├── HiveDataFeignClient             # Hive数据
│   ├── LbsdataFeignClient              # LBS数据
│   └── UserFeignForCustomerCenterClient  # 用户服务
├── verify/                             # 校验器
│   ├── CustomerVerify                  # 客户校验
│   ├── CustomerContactVerify           # 联系人校验
│   ├── CustomerSupplementVerify        # 补充信息校验
│   └── items/                          # 6个校验项
├── job/（8个）
│   ├── CustomerJob                     # 客户定时任务
│   ├── DataFixJob                      # 数据修复Job
│   ├── CustomerCardRealNameFixJob      # 实名修复
│   ├── CustomerChangeLogFixJob         # 变更日志修复
│   ├── CustomerContactCollectionFixJob # 通讯录修复
│   ├── CustomerContactCollectionFixImportJob  # 通讯录导入修复
│   ├── CustomerImageFixJob             # 图像修复
│   └── HistoryDataCheckJob             # 历史数据检查
├── datafix/
│   ├── CustomerDataCheckService        # 数据检查
│   ├── check/CustomerDataCheckContext  # 检查上下文
│   └── FactsEnum                       # 事实枚举
├── configuration/
│   ├── CustomerConfigs                 # 客户配置
│   ├── CustomerDataCheckConfig         # 数据检查配置
│   ├── CustomerMapperConfig            # Mapper配置
│   ├── CustomerSwitchConfigs           # 开关配置
│   ├── CustomerTemplateVerifyConfig    # 模板校验配置
│   └── MailRulesConfig                 # 邮件规则
├── enums/（8个）
│   ├── ChangeLogProcessResultEnum
│   ├── CustomerNoPrefixEnum
│   ├── DataCheckTypeEnum
│   ├── DataIsolationFlagEnum
│   ├── ErrTagFixStatusEnum
│   ├── PhoneCategoryEnum
│   ├── PhoneTypeLatestEnum
│   ├── UseSceneEnum
│   └── VerifyItemEnum
├── util/
│   ├── CustomerConvertUtil
│   ├── ContactUtil
│   └── RecognitionInfoUtil
└── slavemapper + slaverepository/  # 只读副本
```

### 2.3 公共基础设施（common/）

```
common/
├── apimonitor/                    # API监控切面
├── bizflow/                       # 业务流程引擎
│   ├── ACustomerBizFlowProcess    # 流程抽象
│   ├── BizFlowConfiguration       # 流程配置
│   ├── BizFlowRunner              # 流程运行器
│   └── IExceptionContext          # 异常上下文
├── dataphin/                      # Dataphin数据导入
│   ├── annotations/DPColumn, DPTable
│   ├── interfaces/DPIFiledValueErrorProcess
│   └── service/DPDataImportService
└── oss/S3FileTransferService      # S3文件传输
```

---

## 三、运营模块 `customercenter-operation`

```
operation/
├── controller/
│   ├── CustomerOperationController      # 运营操作
│   ├── CustomerTemplateController       # 模板管理
│   ├── OperationOpenApiController       # 运营开放API
│   ├── SensitiveInfoController          # 敏感信息
│   ├── SystemSupportController          # 系统支持
│   └── ViewDetailController             # 视图详情
├── service/
│   ├── CustomerCloseOperationService    # 销户运营
│   ├── CustomerCloseService             # 销户服务
│   ├── CustomerTemplateService          # 模板服务
│   ├── CustomerTemplateLogService       # 模板日志
│   ├── CustomerViewService              # 视图服务
│   ├── SensitiveService                 # 敏感信息服务
│   ├── SystemConfigService              # 系统配置
│   ├── ApprovalService                  # 审批服务
│   ├── ApprovalLogService               # 审批日志
│   ├── InvalidBlackNameService          # 无效黑名单
│   ├── MainInfoChangeLogService         # 主信息变更日志
│   ├── UserOperationLogService          # 用户操作日志
│   ├── close/                           # 销户检查（7个）
│   │   ├── CloseCheckServiceInterface
│   │   ├── LoanCheckService             # 借款检查
│   │   ├── LightLoanCheckService        # 轻贷检查
│   │   ├── FlashPayRefundCheckService   # 闪付退款
│   │   ├── OverPayCheckService          # 溢缴检查
│   │   ├── UnrecordedLendCheckService   # 未记账
│   │   ├── VipBenefitCheckService       # VIP权益
│   │   ├── AOTaskCheckService           # AO任务
│   │   └── AuditStatusCheckService      # 审核状态
│   ├── closecheck/                      # 销户系统检查（8个）
│   │   ├── CheckServiceInterface
│   │   ├── OrderCheckService            # 订单检查
│   │   ├── PreLoanCheckService          # 贷前检查
│   │   ├── OverPaymentCheckService      # 溢付检查
│   │   ├── RefundCheckService           # 退款检查
│   │   ├── VipCheckService              # VIP检查
│   │   ├── CollectionSoldCheckService   # 催收转让
│   │   ├── CollectionLawSuitCheckService  # 诉讼
│   │   └── AssetLatteCheckService       # 资产Latte
│   ├── maskRule/                        # 数据脱敏规则（9个）
│   │   ├── IRule, DataMaskUtils
│   │   ├── AddressRule, BankCardRule, CompanyRule
│   │   ├── EmailRule, IdCardRule, NameRule, PhoneRule
│   └── viewPage/                        # 视图页面（6个）
│       ├── ICustomerViewPage, AbstractCustomerViewPage
│       ├── AddressViewPage, BasicViewPage
│       ├── CardViewPage, ContactViewPage, IdCardViewPage
├── mapper/（5个）
│   ├── ApprovalLogMapper, CustomerBlockMapper
│   ├── CustomerInvalidBlackNameMapper
│   ├── CustomerTemplateLogMapper
│   ├── SensitiveAccessLogMapper, UserOperationLogMapper
├── consumer/ApprovalMessageConsumer     # 审批消息
├── job/PushSystemConfigJob              # 系统配置推送
└── convert/                             # 数据转换
```

---

## 四、迁移模块 `customercenter-migration`

负责从老系统（personas/card/applycenter等）迁移数据到新客户中心。

```
migration/
├── controller/
│   ├── MigrationController            # 迁移入口
│   └── TestMigrationController        # 测试
├── card/                               # 卡片侧迁移
│   ├── mapper/（8个旧表Mapper）
│   ├── po/（6个旧表PO）
│   ├── repository/（6个）
│   └── service/（7个迁移Service）
├── persona/                            # 用户侧迁移
│   ├── mapper/（12个旧表Mapper）
│   ├── po/（11个旧表PO）
│   └── repository/（2个）
├── customer/                           # 客户侧迁移
│   ├── po/（6个迁移PO）
│   └── service/（8个迁移Service，含property/）
├── job/                                # 迁移任务（11个）
│   ├── HistoryDataSynJob / HistoryDataManualSynJob
│   ├── IncrementDataSynJob / IncrementDataManualSynJob
│   ├── HistoryDataCompareJob / IncrementDataCompareJob
│   ├── DataCompareRetryJob / DataRepairJob
│   ├── HistoryDataSynRetryJob
│   ├── CardFromAppNameFixJob
│   └── ContactShardingVerifyJob
│   └── datacompare/, datarepair/, datasyn/  # 子包
├── synhandle/customer/                 # 增量同步处理器（10个）
│   ├── UserSynHandle, UserJobSynHandle
│   ├── UserRealNameSynHandle, UserApplyInfoSynHandle
│   ├── UserApplyInfoModifySynHandle
│   ├── UserContactSynHandle, UserContactLogSynHandle
│   ├── UserContactChannelSynHandle
│   ├── CustomerMainInfoSynHandle, CustomerMainInfoFixHandle
│   └── UserApplyChannelInfoSynHandle, AlipayAccountSynHandle
├── synservice/                         # 同步/对比服务（8个）
├── compareservice/                      # 对比服务（5个）
├── consumer/
│   ├── MigrationCustomerConsumer       # 迁移消息消费
│   └── IncrementDataBinLogKafkaMsgConsumer  # Binlog消费
├── paymentengine/                      # 支付引擎侧（CardFeature）
├── applycenter/mapper/                 # 申请中心
└── enums/（6个迁移枚举）
```

---

## 五、入口层（全部Controller汇总）

| 模块 | Controller | 说明 |
|------|-----------|------|
| customer | `card/CardController` | 银行卡管理主入口 |
| customer | `card/CardBinController` | 卡BIN管理 |
| customer | `card/InputItemController` | 输入项管理 |
| customer | `customer/CustomerController` | 客户信息管理主入口 |
| customer | `customer/CustomerContactController` | 客户联系方式 |
| customer | `customer/ContactCollectionController` | 通讯录采集 |
| customer | `customer/CustomerHashController` | 客户哈希 |
| customer | `customer/CustomerOpenApiController` | 对外API |
| customer | `customer/CustomerParseAddressController` | 地址解析 |
| customer | `customer/CustomerPropertyController` | 资产信息 |
| customer | `customer/CustomerWorkController` | 职业信息 |
| customer | `customer/DistrictCodeController` | 区域编码 |
| customer | `customer/SupplementController` | 补充信息 |
| operation | `CustomerOperationController` | 运营操作 |
| operation | `CustomerTemplateController` | 模板管理 |
| operation | `OperationOpenApiController` | 运营开放API |
| operation | `SensitiveInfoController` | 敏感信息 |
| operation | `SystemSupportController` | 系统支持 |
| operation | `ViewDetailController` | 视图详情 |
| migration | `MigrationController` | 迁移入口 |

---

## 六、MQ消息

| 类型 | 文件 | 模块 | 说明 |
|------|------|------|------|
| 消费 | `CardBinConsumer` | customer-card | 卡BIN消息 |
| 消费 | `DeleteCardConsumer` | customer-card | 删卡消息 |
| 消费 | `CustomerConsumer` | customer-customer | 客户消息 |
| 消费 | `ApprovalMessageConsumer` | operation | 审批消息 |
| 消费 | `MigrationCustomerConsumer` | migration | 迁移消费 |
| 消费 | `IncrementDataBinLogKafkaMsgConsumer` | migration | Binlog增量 |
| 生产 | `TestIncrementDataBinLogKafkaMsgProducer` | migration | Binlog测试生产 |
| 生产 | `CardProducer` + `CardExchange` | customer-card | 卡片事件 |
| 生产 | `CustomerProducer` + `Exchange` | customer-customer | 客户事件 |

---

## 七、定时任务（Job汇总）

| 模块 | Job | 说明 |
|------|-----|------|
| customer | `CustomerJob` | 客户定时任务 |
| customer | `DataFixJob` | 数据修复 |
| customer | `CustomerCardRealNameFixJob` | 实名修复 |
| customer | `CustomerChangeLogFixJob` | 变更日志修复 |
| customer | `CustomerContactCollectionFixJob` | 通讯录修复 |
| customer | `CustomerContactCollectionFixImportJob` | 通讯录导入修复 |
| customer | `CustomerImageFixJob` | 图像修复 |
| customer | `HistoryDataCheckJob` | 历史数据检查 |
| operation | `PushSystemConfigJob` | 系统配置推送 |
| migration | `HistoryDataSynJob` | 历史数据同步 |
| migration | `IncrementDataSynJob` | 增量数据同步 |
| migration | `HistoryDataCompareJob` | 历史比对 |
| migration | `IncrementDataCompareJob` | 增量比对 |
| migration | `DataCompareRetryJob` | 比对重试 |
| migration | `DataRepairJob` | 数据修复 |
| migration | `CardFromAppNameFixJob` | AppName修复 |
| migration | `ContactShardingVerifyJob` | 分片验证 |

---

## 八、Feign客户端

| 模块 | 客户端 | 目标服务 |
|------|--------|---------|
| feignclient | `AppnameFeignClient` | 应用名服务 |
| feignclient | `CustomerFeignClient` | 客户服务 |
| feignclient | `CustomerCardFeignClient` | 卡片服务 |
| feignclient | `CustomerContactFeignClient` | 联系人 |
| feignclient | `CustomerContactCollectionFeignClient` | 通讯录 |
| feignclient | `CustomerOpenApiFeignClient` | 开放API |
| feignclient | `CustomerOperationFeignClient` | 运营服务 |
| feignclient | `CustomerParseAddressInfoFeignClient` | 地址解析 |
| feignclient | `CustomerPropertyFeignClient` | 资产服务 |
| feignclient | `CustomerSupplementFeignClient` | 补充信息 |
| feignclient | `CustomerViewFeignClient` | 视图服务 |
| feignclient | `DistrictCodeFeignClient` | 区域编码 |
| feignclient | `TestSdkController` | SDK测试入口 |
| customer | `DivisionCodeFeignClient` | 区划编码服务 |
| customer | `HiveDataFeignClient` | Hive数据 |
| customer | `LbsdataFeignClient` | LBS位置服务 |
| customer | `UserFeignForCustomerCenterClient` | 用户服务 |

---

## 九、数据访问层（核心表 - Mapper汇总）

### 9.1 客户信息相关
| 表 | Mapper | 模块 |
|----|--------|------|
| 客户主信息 | `CustomerMainInfoMapper` | customer |
| 客户手机 | `CustomerMobileInfoMapper` | customer |
| 客户地址 | `CustomerAddressInfoMapper` | customer |
| 客户地址解析 | `CustomerAddressParseInfoMapper` | customer |
| 客户变更日志 | `CustomerChangeLogMapper` | customer |
| 客户变更明细 | `CustomerChangeDetailMapper` | customer |
| 客户渠道 | `CustomerChannelInfoMapper` | customer |
| 客户哈希 | `CustomerHashMapper` | customer |
| 客户编号映射 | `CustomerNoMappingMapper` | customer |
| 客户补充信息 | `CustomerSupplementInfoMapper` | customer |
| 客户错误标签 | `CustomerErrTagRecordMapper` | customer |
| 通讯录采集 | `CustomerContactCollectionMapper` | customer |
| 通讯录修复 | `CustomerContactCollectionFixMapper` | customer |
| 联系人 | `CustomerContactInfoMapper` | customer |
| 通讯录权限 | `ContactPermissionMapper` | customer |

### 9.2 资产信息相关
| 表 | Mapper | 模块 |
|----|--------|------|
| 公司信息 | `CustomerCompanyInfoMapper` | customer |
| 房产信息 | `CustomerHouseInfoMapper` | customer |
| 公积金 | `CustomerHousingFundInfoMapper` | customer |
| 保险信息 | `CustomerInsuranceInfoMapper` | customer |
| 车辆信息 | `CustomerVehicleInfoMapper` | customer |
| 教育信息 | `CustomerEducationInfoMapper` | customer |
| 职业信息 | `CustomerWorkInfoMapper` | customer |

### 9.3 银行卡相关
| 表 | Mapper | 模块 |
|----|--------|------|
| 银行卡 | `CardMapper` | customer |
| 卡BIN | `CardBinMapper` | customer |
| 卡片备份 | `CardBackupMapper` | customer |
| 绑定关系 | `CardBindRelationMapper` | customer |
| 卡片业务 | `CardBusinessMapper` | customer |
| 变更日志 | `CardChangeLogMapper` | customer |
| 卡片渠道 | `CardChannelMapper` | customer |
| 签约日志 | `CardSignContractLogMapper` | customer |

### 9.4 运营相关
| 表 | Mapper | 模块 |
|----|--------|------|
| 审批日志 | `ApprovalLogMapper` | operation |
| 客户封锁 | `CustomerBlockMapper` | operation |
| 无效黑名单 | `CustomerInvalidBlackNameMapper` | operation |
| 模板日志 | `CustomerTemplateLogMapper` | operation |
| 敏感访问日志 | `SensitiveAccessLogMapper` | operation |
| 用户操作日志 | `UserOperationLogMapper` | operation |

### 9.5 基础组件
| 表 | Mapper | 模块 |
|----|--------|------|
| 客户模板 | `CustomerTemplateMapper` | base |
| 系统配置 | `SystemConfigMapper` | base |

---

## 十、Feign SDK 代理层

`customercenter-feignclient/sdk/` 提供了一层代理封装，简化外部系统对客户中心的调用：
- `CustomerCardFeignClientProxy` / `CustomerFeignClientProxy`
- `CustomerContactFeignClientProxy`
- `CustomerOpenApiFeignClientProxy`
- `CustomerParseAddressFeignClientProxy`
- `CustomerPropertyFeignClientProxy` / `CustomerSupplementFeignClientProxy`
- `CustomerHashFeignClientProxy`
- 工具类：`CustomerReqConvertUtil`, `CustomerSdkReadUtil`, `PersonasRespConvertUtil`, `ProxyHelper`
- 日志监控：`CustomerLogMonitorService`
- 灰度：`GrayUtil`
- 收入工具：`IncomeUtil`

---

## 十一、外部依赖关系图

```
customercenter
├── → cardengine             (通过 CardProducer/CardConsumer 消息交互)
├── → repayengine            (通过 CustomerProducer/CustomerConsumer 消息交互)
├── → paymentengine          (通过消息交互)
├── → user-service           (UserFeignForCustomerCenterClient)
├── → appname-service        (AppnameFeignClient)
├── → lbsdata-service        (LbsdataFeignClient)
├── → hivedata-service       (HiveDataFeignClient)
├── → divisioncode-service   (DivisionCodeFeignClient)
└── → S3/OSS                 (S3FileTransferService)
```

---

## 十二、快速定位索引

| 要找什么 | 去哪里 |
|---------|-------|
| 客户信息CRUD | `customer/customer/controller/CustomerController` → `CustomerServiceImpl` |
| 银行卡管理 | `customer/card/controller/CardController` → `CardService` |
| 客户地址解析 | `customer/customer/controller/CustomerParseAddressController` → `AddressParserService` |
| 客户销户流程 | `operation/service/CustomerCloseOperationService` + `close/` + `closecheck/` |
| 敏感信息脱敏 | `operation/service/maskRule/` |
| 客户视图 | `operation/service/viewPage/` |
| 数据迁移 | `migration/controller/MigrationController` → 各 `synhandle/` |
| 消息队列 | `customer/*/consumer/` + `*/producer/` |
| 定时任务 | `customer/*/job/` + `operation/job/` + `migration/job/` |
| Feign SDK用法 | `feignclient/sdk/CustomerFeignClientProxy` 等 |
| 业务流程引擎 | `customer/common/bizflow/` |
| 数据校验 | `customer/customer/verify/` |
| 行政区划 | `customer/customer/service/district/DistrictAreaService` |
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                      