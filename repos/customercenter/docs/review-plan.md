# 客户中心项目文档梳理计划

## 项目信息
- **项目名称**: customercenter（客户中心）
- **扫描时间**: 2026-03-17
- **入口总数**: Controller 15 个, Job 8 个（有效 7 个）
- **分类总数**: 6 个类别
- **计划批次**: 3 个批次
- **排除范围**: customercenter-migration 模块、Test 类

## 类别总览

| 类别ID | 类别名称 | 入口类型 | 入口数 | 所属批次 | 状态 |
|--------|---------|---------|-------|---------|------|
| CAT-01 | 客户核心管理 | Controller | 1 (18方法) | Batch-01 | ✅ 已完成 |
| CAT-02 | 银行卡管理 | Controller | 3 (21方法) | Batch-01 | ✅ 已完成 |
| CAT-03 | 客户联系信息管理 | Controller | 2 (12方法) | Batch-02 | ✅ 已完成 |
| CAT-04 | 客户辅助功能 | Controller | 5 (34方法) | Batch-02 | ✅ 已完成 |
| CAT-05 | 运营管理 | Controller+Job | 6+1 (17方法) | Batch-03 | ✅ 已完成 |
| CAT-06 | 客户数据维护任务 | Job | 7 | Batch-03 | ✅ 已完成 |

## 批次计划

### Batch-01: 核心业务功能
- **包含类别**: CAT-01（客户核心管理）, CAT-02（银行卡管理）
- **前置依赖**: 无
- **优先级**: 最高 — 系统核心功能

#### CAT-01: 客户核心管理
| 入口类 | 类型 | 方法数 | 关键方法 |
|--------|------|-------|---------|
| CustomerController | Controller | 21 | preCreate, create, realNameVerify, getByUid, updateInfo, customerCancel, snapshot |

**核心 Service**: ICustomerService, ICustomerMainService, CustomerSnapshotService, CharacterFilterService, CustomerDataCheckService

#### CAT-02: 银行卡管理
| 入口类 | 类型 | 方法数 | 关键方法 |
|--------|------|-------|---------|
| CardController | Controller | 18 | dealPutCard, buildCard, unbindCard, queryCard, setDefaultCard |
| CardBinController | Controller | 2 | pageList, getCardBinByCardNo |
| InputItemController | Controller | 3 | cancelAndActiveUserCount, cardList, queryCardInfo |

**核心 Service**: CardService, CardBinService, InputItemService

---

### Batch-02: 客户信息扩展功能
- **包含类别**: CAT-03（客户联系信息管理）, CAT-04（客户辅助功能）
- **前置依赖**: 无（与 Batch-01 互不干扰）
- **优先级**: 高

#### CAT-03: 客户联系信息管理
| 入口类 | 类型 | 方法数 | 关键方法 |
|--------|------|-------|---------|
| CustomerContactController | Controller | 7 | addContact, queryContactInfo, addMobile, getMobiles, addAddress, getAddress, lastLBSAddress |
| ContactCollectionController | Controller | 5 | batchSave, save, delete, queryLatest, queryByCondition |

**核心 Service**: ICustomerContactService, ICustomerContactCollectionService, CustomerSnapshotService

#### CAT-04: 客户辅助功能
| 入口类 | 类型 | 方法数 | 关键方法 |
|--------|------|-------|---------|
| CustomerOpenApiController | Controller | 16 | isInternalEmployee, calculateAge, verifyCertNo, sensitiveWordDetect |
| CustomerParseAddressController | Controller | 7 | parseAddress, batchParseAddress, getAddressInfo |
| SupplementController | Controller | 3 | submit, update, query |
| DistrictCodeController | Controller | 2 | getAddressCode, getDistrictCode |
| CustomerPropertyController | Controller | 2 | save, query |

**核心 Service**: ICustomerOpenApiService, ICustomerAddressParseService, ICustomerSupplementService, DistrictCodeService, ICustomerPropertyService

---

### Batch-03: 运营管理与数据维护
- **包含类别**: CAT-05（运营管理）, CAT-06（客户数据维护任务）
- **前置依赖**: 无
- **优先级**: 中

#### CAT-05: 运营管理
| 入口类 | 类型 | 方法数 | 关键方法 |
|--------|------|-------|---------|
| CustomerOperationController | Controller | 2 | checkCancel, cancel |
| CustomerTemplateController | Controller | 5 | addTemplate, updateTemplate, queryTemplate |
| OperationOpenApiController | Controller | 2 | queryTemplate, queryIdCardPhoto |
| ViewDetailController | Controller | 5 | mainInfoView, desensitizedInfo, enumTypes, changeLog |
| SensitiveInfoController | Controller | 1 | queryAccessLog |
| SystemSupportController | Controller | 2 | queryEnums, checkBlackName |
| PushSystemConfigJob | Job | 1 | 推送系统配置 |

**核心 Service**: CustomerCloseService, CustomerTemplateService, CustomerViewService, SystemConfigService

#### CAT-06: 客户数据维护任务
| 入口类 | 类型 | 方法数 | 关键方法 |
|--------|------|-------|---------|
| CustomerContactCollectionFixJob | Job | 1 | 号码服务修复 |
| CustomerContactCollectionFixImportJob | Job | 1 | 号码服务修复（导入） |
| CustomerCardRealNameFixJob | Job | 2 | 刷新实名卡信息 |
| CustomerChangeLogFixJob | Job | 1 | 变更日志修复 |
| CustomerImageFixJob | Job | 2 | 客户影像信息刷新 |
| HistoryDataCheckJob | Job | 1 | 客户数据一致性校验 |
| DataFixJob | Job | 1 | 空壳任务（无实际逻辑） |

**核心 Service**: CustomerOnceFixService, CustomerChangeLogFixService, CardService, CustomerDataCheckService

---

## 补充说明

### 排除的模块
- **customercenter-migration** — 数据迁移模块整体排除，包含 1 个 Controller（MigrationController）和 11 个 Job

### 排除的 Test 类
以下包含 "Test" 的入口类已排除，不纳入文档梳理范围：
- TestController (card 模块)
- TestCustomerController (customer 模块)
- CustomerTestController (customer 模块)
- TestSdkController (feignclient 模块)

### 空壳 Job
以下 Job 无实际业务逻辑，仅做记录：
- CustomerJob — 注释标注"后面需要被删除"
- DataFixJob — 空壳任务，直接调用父类 execute
