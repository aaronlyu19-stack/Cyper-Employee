# 客户中心核心业务枚举说明

## 概述

客户中心维护了丰富的业务枚举，用于规范和标准化各种业务数据。这些枚举涵盖了客户基本信息、证件类型、地址类型、联系人关系、资产类型、业务场景等多个维度。

## 枚举分类

### 1. 客户基本信息枚举

#### 1.1 客户状态枚举 (CustomerStatusEnum)

-   **ACTIVE**: 激活状态
-   **CLOSED**: 已注销
-   **BLOCKED**: 已冻结

#### 1.2 证件类型枚举 (CertificateType)

-   **ID_CARD(1)**: 身份证
-   **PASSPORT(2)**: 护照

#### 1.3 学历枚举 (AcademicEnum)

按级别从高到低排序：

-   **DOCTOR**: 博士 (级别 8)
-   **MASTER**: 硕士 (级别 7)
-   **BACHELOR**: 本科 (级别 6)
-   **POST_SECONDARY**: 大专 (级别 5)
-   **HIGH**: 高中 (级别 4)
-   **SECONDARY**: 中专 (级别 3)
-   **JUNIOR_HIGH**: 初中 (级别 2)
-   **ELEMENTARY**: 小学 (级别 1)
-   **OTHER**: 其他 (级别 0)

#### 1.4 学位枚举 (DegreeEnum)

按级别从高到低排序：

-   **DOCTOR**: 博士 (级别 3)
-   **MASTER**: 硕士 (级别 2)
-   **BACHELOR**: 学士 (级别 1)

#### 1.5 婚姻状态枚举 (MarriageEnum)

-   **UNMARRIED**: 未婚
-   **MARRIED**: 已婚
-   **OTHER**: 其他

#### 1.6 民族枚举 (NationEnum)

包含 56 个民族，主要包括：

-   **HAN_NATIONALITY**: 汉族
-   **ZHUANG_NATIONALITY**: 壮族
-   **HUI_NATIONALITY**: 回族
-   **CHAOXIAN_NATIONALITY**: 朝鲜族
-   **MANCHU_NATIONALITY**: 满族
-   **UYGHUR_NATIONALITY**: 维吾尔族
-   等其他 50 个民族...

### 2. 地址相关枚举

#### 2.1 客户地址类型枚举 (CustomerAddressType)

-   **APPLY_LBS_ADDRESS**: 申请 LBS 地址
-   **LEND_LBS_ADDRESS**: 借款 LBS 地址
-   **SUPPLEMENT_LBS_ADDRESS**: 补件 LBS 地址
-   **HOUSEHOLD_ADDRESS**: 户籍地址
-   **LEND_RESIDENCE_ADDRESS**: 借款居住地址
-   **WORK_ADDRESS**: 工作地址
-   **WORK_COMPANY_ADDRESS**: 工作单位地址
-   **COMMUNICATION_ADDRESS**: 通讯地址
-   **RESIDENCE_ADDRESS**: 居住地址
-   **CONTACT_ADDRESS**: 联系地址

### 3. 联系人相关枚举

#### 3.1 联系人关系枚举 (ContactRelationEnum)

-   **USER_RELATION_SELF**: 本人
-   **USER_RELATION_PARENT**: 父母
-   **USER_RELATION_CHILD**: 子女
-   **USER_RELATION_FAMILY**: 家人
-   **USER_RELATION_SPOUSE**: 配偶
-   **USER_RELATION_RELATIVES**: 其他非直系亲属
-   **USER_RELATION_FRIEND**: 朋友
-   **USER_RELATION_COLLEAGUE**: 同事
-   **USER_RELATION_STUDENT**: 同学
-   **USER_RELATION_BRO_SIS**: 兄弟姐妹
-   **USER_RELATION_OTHER**: 其他

#### 3.2 手机号类型枚举 (MobileTypeEnum)

-   **PERSONAL**: 个人手机
-   **WORK**: 工作手机
-   **HOME**: 家庭电话
-   **OTHER**: 其他

#### 3.3 手机号分类枚举 (PhoneCategoryEnum)

-   **MOBILE**: 手机号
-   **LANDLINE**: 座机号

### 4. 银行卡相关枚举

#### 4.1 银行卡类型枚举 (CardTypeEnum)

-   **CREDIT**: 信用卡
-   **DEBIT**: 储蓄卡

#### 4.2 银行卡账户类型枚举 (CardAccountTypeEnum)

-   **ONE_ACCOUNT**: 一类户
-   **TWO_ACCOUNT**: 二类户

### 5. 资产相关枚举

#### 5.1 客户资产枚举 (PropertyEnum)

-   **COMPANY(1)**: 名下公司
-   **HOUSE(2)**: 名下房产
-   **HOUSING_FUND(3)**: 公积金
-   **INSURANCE(4)**: 保险
-   **VEHICLE(5)**: 车辆

### 6. 业务场景枚举

#### 6.1 业务场景枚举 (SceneEnum)

按场景类型分类：

**交易类型开户 (TRADE_TYPE)**

-   **FLASH_PAY**: 闪付二类户
-   **VIP_CUSTOMER**: VIP 交易开户
-   **POINT_CUSTOMER**: 积分交易开户

**申请类型 (APPLY_TYPE)**

-   **APPLY**: 申请
-   **REAPPLY**: 重申
-   **CHANNEL_APPLY**: API 渠道进件

**补件类型 (SUPPLEMENT_TYPE)**

-   **COMMON_SUPPLEMENT**: 通用补件
-   **SILENCE_LEND_SUPPLEMENT**: 静默贷中补件
-   **LEND_SUPPLEMENT**: 贷中补件
-   **CHANNEL_SUPPLEMENT**: 渠道补件
-   **LEND_RETRIEVE_SUPPLEMENT**: 贷中捞回补件
-   **AUTO_AGREEMENT_EMAIL**: 协议自动对账补邮箱
-   **SETTLE_CERTIFICATE_EMAIL**: 结清证明补邮箱
-   **CUSTOMER_FIX**: 客服修改资料
-   **ASSET_SUPPLEMENT**: 资产补件

**提额类型 (LIMIT_SUPPLEMENT_TYPE)**

-   **RAISE_LIMIT_SUPPLEMENT_H**: 重资产提额
-   **RAISE_LIMIT_SUPPLEMENT_L**: 轻资产提额

**绑卡类型 (BIND_CARD_TYPE)**

-   **APPLY_BIND_CARD**: 申请流程绑卡
-   **DCP_OPEN_BIND_CARD**: DCP 开户流程绑卡
-   **MY_PAGE_BIND_CARD**: 个人中心/我的银行页绑卡
-   **LEND_BIND_CARD**: 贷中/借款绑卡
-   **REPAY_BIND_CARD**: 还款绑卡
-   **REPAY_POST_BIND_CARD**: 还款后置绑卡
-   **VIP_BIND_CARD**: 会员绑卡
-   **UNBIND_CARD**: 解绑卡
-   **UPDATE_CARD**: 修改卡信息

**客服操作类型 (CUSTOMER_OPERATE_TYPE)**

-   **CUSTOMER_OPERATE**: 客服操作修改资料
-   **CUSTOMER_CLOSE_USER**: 客服注销用户

**风险类型 (RISK_TYPE)**

-   **MANNUAL_UPGRADE**: 人审完善资料

**贷后类型 (LOAN_POST_TYPE)**

-   **LOAN_POST_UPGRADE**: 贷后完善资料

**客户资料更新类型 (CUSTOMER_TYPE)**

-   **REGISTER**: 注册登录
-   **SETTING_PAGE_MODIFY**: 用户设置页面修改资料
-   **MY_PAGE_MODIFY**: 个人中心修改资料
-   **CHANGE_MOBILE_CLOSE**: 修改手机号原号码注销

**其他类型 (OTHER_TYPE)**

-   **DATA_MIGRATION**: 历史数据迁移
-   **OTHER**: 其他未知场景
-   **TEST_BEACON_DELETE**: 验证账号数据删除
-   **SYSTEM_DATA_FIX**: 系统内部数据修复

#### 6.2 客户场景枚举 (UseSceneEnum)

用于联系人信息的使用场景：

-   **CREDIT_OUTSOURCE**: 贷后委外
-   **CREDIT_LAWSUIT**: 贷后法诉
-   **CREDIT_FORECAST**: 贷后预测外呼
-   **MANUAL_CALL**: 人工催收
-   **AI_CALL**: AI 催收
-   **MANUAL_AUDIT**: 人工审核
-   **MANUAL_SERVICE**: 人工客服
-   **MANUAL_MARKETING**: 人工营销
-   **AI_MARKETING**: AI 电话营销
-   **AI_SMS_MARKETING**: AI 短信营销
-   **OTHER**: 其他

### 7. 客户注销检查枚举

#### 7.1 注销检查类型枚举 (CloseCheckTypeEnum)

-   **LOAN**: 贷款检查
-   **AO_TASK**: AO 任务检查
-   **LIGHT_LOAN**: 轻贷检查
-   **FLASH_PAY_REFUND**: 闪付退款检查
-   **UNRECORDED_LEND**: 未入账借贷检查
-   **OVERPAY**: 超额支付检查
-   **VIP_BENEFIT**: VIP 权益检查
-   **AUDIT_STATUS**: 审核状态检查

### 8. 信息模板枚举

#### 8.1 模板类型枚举（运营） (TemplateTypeEnum)

-   **BASIC**: 基本信息
-   **ID_CARD**: 身份证信息
-   **MOBILE**: 联系人信息
-   **JOB**: 工作信息
-   **ADDRESS**: 地址信息
-   **CONTACT**: 号码信息
-   **COMPANY**: 企业信息
-   **CARD**: 银行卡信息
-   **ASSET**: 资产信息
-   **IMAGE_DATA**: 影像信息
-   **JUDICIAL**: 司法信息
-   **ACCOUNT**: 账户信息
-   **CONTRACT**: 协议信息
-   **LOAN**: 借贷信息
-   **PAYMENT**: 支付签约信息
-   **VIP**: 会员权益
-   **MESSAGE**: 触达信息

#### 8.2 客户视图属性枚举 (CustomerViewAttributeEnum)

-   **NAME**: 姓名
-   **GENDER**: 性别
-   **NATIONALITY**: 国籍
-   **PROFESSION_CODE**: 职业
-   **LATEST_DETAIL_ADDRESS**: 最新联系地址 (带地址脱敏规则)
-   **LATEST_MOBILE**: 最新联系电话 (带手机号脱敏规则)

### 9. 绑定关系枚举

#### 9.1 绑定关系枚举 (BindRelationEnums)

-   **BIND_CHANNEL**: 绑定渠道
-   **BIND_BUSINESS**: 绑定业务类型
-   **BIND_ASSET**: 绑定资方

### 10. 数据级别枚举

#### 10.1 数据级别枚举 (DataLevelEnum)

用于数据权限控制和分级管理

#### 10.2 敏感数据级别枚举 (SensitiveDataLevelEnum)

用于敏感数据的分级保护

### 11. 通用枚举

#### 11.1 是否枚举 （运营）(YesOrNoEnum)

-   **YES**: 是
-   **NO**: 否

#### 11.2 审批状态枚举（运营） (ApprovalStatusEnum)

-   **PENDING**: 待审批
-   **APPROVED**: 已通过
-   **REJECTED**: 已拒绝

## 枚举配置管理

### 系统枚举配置

客户中心提供了统一的枚举配置管理机制：

1. **配置存储**: 通过 `SystemConfig` 表存储枚举配置
2. **API 接口**: 提供 `/enums` 接口查询业务枚举
3. **动态配置**: 支持职业、收入等枚举的动态配置
4. **权限控制**: 支持枚举的启用/禁用状态管理

### 职业和收入枚举

-   **职业枚举**: 通过系统配置表动态维护，支持就业状况分类
-   **收入枚举**: 支持收入等级配置 (L1-L6) 和收入区间配置

## 使用说明

1. **枚举获取**: 通过相应的枚举类静态方法获取枚举值
2. **描述转换**: 大部分枚举提供 `getByDesc()` 方法进行描述到枚举的转换
3. **级别比较**: 学历和学位枚举支持级别比较功能
4. **动态配置**: 部分枚举支持通过系统配置进行动态管理

## 注意事项

1. 枚举值一旦定义，不建议随意修改，以保证数据一致性
2. 新增枚举值时需要考虑向后兼容性
3. 敏感信息相关的枚举需要配合脱敏规则使用
4. 业务场景枚举需要与对应的业务流程保持一致

## 文档版本信息

-   文档版本：1.0.0
-   最后更新：2025 年 10 月
-   负责人：吕旭东、林选伟
