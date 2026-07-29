# Customer Center 关键 API 接口文档

## 概述

Customer Center 系统提供了完整的客户信息管理和银行卡管理 REST API 接口，支持客户生命周期管理、银行卡绑定解绑、联系信息管理等核心业务功能。

## 接口分类

### 1. 客户信息核心接口 (CustomerController)

#### 1.1 客户创建相关

**POST /customer/preCreate**

-   功能：创建客户(未实名但发生交易的客户)
-   请求体：`CustomerPreCreateReq`
-   响应：`ResponseData<String>` - 返回客户号

**POST /customer**

-   功能：创建实名客户
-   请求体：`CustomerCreateReq`
-   响应：`ResponseData<String>` - 返回客户号

**POST /customer/realname**

-   功能：客户实名认证
-   请求体：`CustomerRealNameReq`
-   响应：`ResponseData<String>` - 返回客户号

#### 1.2 客户信息查询

**GET /customer**

-   功能：查询客户信息
-   参数：`CustomerQueryReq`
-   响应：`ResponseData<CustomerInfoDto>`

**GET /customer/mainInfo/{uid}**

-   功能：根据 UID 查询客户主要信息
-   路径参数：`uid` - 用户 ID
-   响应：`ResponseData<CustomerMainDto>`

**GET /customer/mainInfo**

-   功能：根据客户号查询客户主要信息
-   参数：`customerNo` - 客户编号
-   响应：`ResponseData<CustomerMainDto>`

**POST /customers**

-   功能：批量查询客户主要信息
-   请求体：`CustomerBatchQueryReq`
-   响应：`ResponseData<List<CustomerInfoDto>>`

**GET /customerNo**

-   功能：根据 UID 查询客户号
-   参数：`uid` - 用户 ID
-   响应：`ResponseData<String>`

#### 1.3 客户信息更新

**PUT /customer**

-   功能：更新个人信息
-   请求体：`CustomerUpdateReq`
-   响应：`ResponseData<Boolean>`

**POST /customer/education**

-   功能：更新客户学历信息
-   请求体：`CustomerEducationReq`
-   响应：`ResponseData<Boolean>`

**PUT /customer/certificate**

-   功能：更新身份证信息
-   请求体：`CustomerCertificateUpdateReq`
-   响应：`ResponseData<Boolean>`

#### 1.4 客户状态管理

**POST /customer/block**

-   功能：客户管制
-   请求体：`CustomerStatusReq`
-   响应：`ResponseData<Boolean>`

**POST /customer/unblock**

-   功能：客户解除管制
-   请求体：`CustomerStatusReq`
-   响应：`ResponseData<Boolean>`

**POST /customer/close**

-   功能：多主体注销接口，无订单校验
-   请求体：`CustomerCloseActionReq`
-   响应：`ResponseData<CustomerCloseActionResult>`

#### 1.5 变更日志查询

**GET /customer/changelogs/{uid}**

-   功能：查询客户变更日志
-   路径参数：`uid` - 用户 ID
-   查询参数：`from`, `to` - 时间范围
-   响应：`ResponseData<List<CustomerChangeLogDto>>`

**GET /customer/changelogs**

-   功能：查询客户变更日志
-   参数：`uid` - 用户 ID
-   响应：`ResponseData<UserApplyInfoChangeLogResp>`

#### 1.6 数据删除

**DELETE /customer/{uid}**

-   功能：根据 UID 删除所有客户信息
-   路径参数：`uid` - 用户 ID
-   响应：`ResponseData<String>`

### 2. 银行卡核心接口 (CardController)

#### 2.1 银行卡绑定管理

**POST /card**

-   功能：初始化绑定银行卡
-   请求体：`CardPutReq`
-   响应：`ResponseData<CardPutResp>`

**PUT /card/{cardId}**

-   功能：根据 cardId 更新卡信息
-   路径参数：`cardId` - 卡片 ID
-   请求体：`CardPutReq`
-   响应：`ResponseData<String>`

**PUT /defaultCard**

-   功能：设置默认卡绑定/解绑
-   请求体：`DefaultCardSetReq`
-   响应：`ResponseData<String>`

**PUT /bindRelation/remove**

-   功能：解绑卡绑定关系
-   请求体：`RemoveBindRelationReq`
-   响应：`ResponseData<String>`

#### 2.2 银行卡信息查询

**GET /card/{cardId}**

-   功能：根据 cardId 获取卡信息
-   路径参数：`cardId` - 卡片 ID
-   响应：`ResponseData<CardWrapperResp>`

**GET /getCardsByCardIds**

-   功能：根据 cardIds 批量获取卡片信息
-   参数：`cardIds` - 卡片 ID 列表
-   响应：`ResponseData<List<CardWrapperResp>>`

**GET /card**

-   功能：根据卡号获取卡片信息
-   参数：`cardNo`, `uid`, `customerNo`, `withPre`, `withClosedUser`
-   响应：`ResponseData<CardWrapperResp>`

**GET /cards**

-   功能：根据 uid 等参数获取卡片信息列表
-   参数：`uid`, `customerNo`, `bindChannels`, `cardTypes`, `withPre`
-   响应：`ResponseData<List<CardWrapperResp>>`

**GET /card/with-close**

-   功能：根据卡 ID 获取卡信息(包含注销卡)
-   参数：`cardId` - 卡片 ID
-   响应：`ResponseData<CardWrapperResp>`

#### 2.3 银行卡其他操作

**PUT /updateCardMobile**

-   功能：更新卡绑定手机号
-   请求体：`CardMobileUpdateReq`
-   响应：`ResponseData<String>`

**DELETE /deleteCard**

-   功能：根据 uid 删除所有卡信息
-   参数：`uid` - 用户 ID
-   响应：`ResponseData<String>`

**GET /getCardBindRecords**

-   功能：获取卡绑定/解绑记录
-   参数：`uid` - 用户 ID
-   响应：`ResponseData<List<CardBindLogBo>>`

**POST /card/contract**

-   功能：同步合同信息
-   请求体：`ContractSaveReq`
-   响应：`ResponseData<String>`

**POST /defaultDebitCardList**

-   功能：查询默认借记卡列表
-   请求体：`DefaultCardQueryReq`
-   响应：`ResponseData<DefaultCardQueryResp>`

**POST /queryCardBindRelation**

-   功能：查询卡绑定关系
-   请求体：`CardBindRelationQueryReq`
-   响应：`ResponseData<List<CardBindRelationBo>>`

### 3. 客户联系信息接口 (CustomerContactController)

#### 3.1 联系人管理

**POST /customer/contact**

-   功能：新增联系人
-   请求体：`CustomerContactCreateReq`
-   响应：`ResponseData<Integer>`

**GET /customer/contact**

-   功能：查询客户联系人列表
-   参数：`uid`, `channel`, `queryHistory`
-   响应：`ResponseData<List<CustomerContactDto>>`

#### 3.2 联系方式管理

**POST /customer/mobile**

-   功能：添加客户联系方式
-   请求体：`CustomerMobileReq`
-   响应：`ResponseData<Boolean>`

**GET /customer/mobile**

-   功能：查询客户联系方式
-   参数：`uid`, `channel`
-   响应：`ResponseData<List<CustomerMobileDto>>`

#### 3.3 地址管理

**POST /customer/address**

-   功能：新增用户地址
-   请求体：`CustomerAddressCreateReq`
-   响应：`ResponseData<Boolean>`

**GET /customer/address**

-   功能：查询用户地址
-   参数：`uid`, `channel`, `addressType`
-   响应：`ResponseData<List<CustomerAddressDto>>`

**GET /customer/lastApplyAddress**

-   功能：查询用户最新进件地址
-   参数：`uid` - 用户 ID
-   响应：`ResponseData<CustomerAddressDto>`

### 4. 客户工作信息核心接口 (CustomerWorkController)

**POST /customer/work**

-   功能：新增/更新客户工作信息
-   请求体：`CustomerWorkReq`
-   响应：`ResponseData<Boolean>`

**GET /customer/work**

-   功能：查询客户工作信息
-   参数：`uid`, `channel`
-   响应：`ResponseData<CustomerWorkDto>`

### 5. 客户开放接口 (CustomerOpenApiController)

**POST /checkAddressInfo**

-   功能：地址信息校验
-   请求体：地址信息
-   响应：`ResponseData<CheckAddressInfoResp>`

**POST /checkIdCardValidDate**

-   功能：身份证有效期校验
-   请求体：身份证信息
-   响应：`ResponseData<CheckIdCardValidDateResp>`

### 6. 客户地址解析服务 (CustomerParseAddressController)

**POST /parseAddress**

-   功能：解析地址信息为省市区
-   请求体：地址信息
-   响应：解析后的地址结构

### 7. 号码服务操作接口 (ContactCollectionController)

**POST /contact/saveBatch**

-   功能：批量保存联系方式
-   请求体：`List<ContactCollectionSaveReq>`
-   响应：`ResponseData<Boolean>`

## 运营系统接口

### 8. 视图详情接口 (ViewDetailController)

**GET /operation/views/maininfo**

-   功能：客户信息视图九要素查询
-   参数：`uid`, `loginMobile`, `customerNo`, `certificateNo`, `certificateType`
-   响应：`ResponseData<List<CustomerMainInfoViewResp>>`

**GET /operation/views/customer/mask**

-   功能：查询客户信息脱敏处理
-   参数：`uid`, `loginMobile`, `customerNo`, `certificateNo`, `certificateType`
-   响应：`ResponseData<CustomerInfoMaskResp>`

**GET /operation/views/maininfo/enumType**

-   功能：客户信息视图变更类型枚举
-   响应：`ResponseData<QueryTreeBo>`

**GET /operation/views/maininfo/changelogs**

-   功能：客户信息视图变更查询
-   参数：`MainInfoViewChangeLogReq`
-   响应：`ResponseData<CustomerPageInfo<CustomerChangeLogResp>>`

### 9. 客户注销管理类接口 (CustomerOperationController)

**GET /operation/close-check/{uid}**

-   功能：客户注销校验接口
-   路径参数：`uid` - 用户 ID
-   响应：`ResponseData<CustomerCloseCheckResult>`

**POST /operation/close/{uid}**

-   功能：客户注销执行接口
-   路径参数：`uid` - 用户 ID
-   响应：`ResponseData<CustomerCloseResp>`

### 10. 客户信息模板接口 (CustomerTemplateController)

**POST /operation/template**

-   功能：新增客户信息模版字段
-   请求体：`CustomerTemplateReq`
-   响应：`ResponseData<Boolean>`

**PUT /operation/template**

-   功能：修改客户信息模版字段
-   请求体：`CustomerTemplateReq`
-   响应：`ResponseData<ApprovalLogVo>`

**GET /operation/templates**

-   功能：获取模版列表
-   参数：`CustomerTemplateQueryReq`
-   响应：`ResponseData<CustomerPageInfo<CustomerTemplateVo>>`

**GET /operation/templates/logs**

-   功能：客户信息模版变更记录
-   参数：`CustomerTemplateQueryReq`
-   响应：`ResponseData<CustomerPageInfo<CustomerTemplateLogVo>>`

**GET /operation/templates/approval/logs**

-   功能：客户信息模版审批记录
-   参数：`CustomerTemplateQueryReq`
-   响应：`ResponseData<CustomerPageInfo<ApprovalLogVo>>`

### 11. OPENAPI 接口 (OperationOpenApiController)

**POST /operation/openapi/template/query**

-   功能：客户信息模版查询，供客户中心系统使用，用于校验字段是否符合规定枚举
-   请求体：`CustomerCenterTemplateReq`
-   响应：`ResponseData<List<CustomerCenterTemplateVo>>`

### 12. O 端支撑性功能接口 (SystemSupportController)

**GET /operation/system/config**

-   功能：获取系统配置
-   响应：系统配置信息

**GET /operation/system/blacklist**

-   功能：获取黑名单配置
-   响应：黑名单信息

### 13. 敏感信息查询接口 (SensitiveInfoController)

**GET /sensitive/access/logs**

-   功能：敏感信息访问日志查询
-   参数：`SensitiveAccessQueryReq`
-   响应：`ResponseData<CustomerPageInfo<SensitiveAccessLogVo>>`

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

## 错误码说明

| 错误码 | 说明           |
| ------ | -------------- |
| 200    | 操作成功       |
| 400    | 请求参数错误   |
| 401    | 未授权访问     |
| 403    | 禁止访问       |
| 404    | 资源不存在     |
| 500    | 服务器内部错误 |

## 接口监控

系统集成了 `@ApiMonitor` 注解，用于监控关键接口的调用情况，包括：

-   接口调用次数
-   响应时间
-   成功率
-   异常信息

## 安全说明

1. 所有接口都需要通过身份验证
2. 敏感信息接口有额外的权限控制
3. 支持接口级别的访问频率限制
4. 重要操作会记录审计日志

## 文档版本信息

-   API 版本：v1.0
-   文档版本：1.0.0
-   最后更新：2025 年 10 月
-   负责人：林选伟
