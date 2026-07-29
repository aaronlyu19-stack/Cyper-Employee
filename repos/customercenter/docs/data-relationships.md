# 数据表关系

> **维度 2.5**：核心数据表、表关系、数据字典
>
> **本文档职责**：描述数据层全貌——表清单、完整 ER 图（含字段）、数据字典、分库分表策略、数据生命周期
>
> **不在本文档范围**：领域实体关系（不含字段） → `business-model.md`；数据库约束和技术限制 → `constraints.md`

---

## 数据库概览

| 项目 | 内容 |
|------|------|
| **数据库类型** | MySQL |
| **数据库实例** | dscustomercenter |
| **数据库名** | customercenter |
| **字符集** | utf8mb4 |
| **排序规则** | utf8mb4_general_ci |
| **表数量** | 57 张（含 16 张分片表） |
| **核心表总数据量** | 约 30 亿行 |

---

## 核心数据表

### 表清单

#### 客户域

| 表名 | 说明 | 数据量级 | 核心索引 |
|------|------|---------|---------|
| customer_main_info | 客户主表（一级信息） | ~1.05 亿 | idx_uid, idx_certificate_no, idx_customer_no, idx_latest_mobile |
| customer_channel_info | 渠道信息（二级信息） | ~1.18 亿 | idx_channel_uid(uid,channel), idx_customer_no |
| customer_contact_info | 联系人信息 | ~2.89 亿 | idx_uid_channel(uid,channel), idx_contact_mobile |
| customer_mobile_info | 手机号信息 | ~2.52 亿 | idx_uid_channel(uid,channel), idx_mobile |
| customer_address_info | 地址信息 | ~2.46 亿 | idx_uid_channel(uid,channel), idx_address_id |
| customer_work_info | 工作信息 | ~3726 万 | idx_uid_channel(uid,channel), idx_customer_no |
| customer_education_info | 教育信息 | ~1.16 亿 | idx_channel_uid(uid,channel), idx_customer_no |
| customer_company_info | 名下公司信息 | ~132 万 | idx_uid_channel(uid,channel), idx_unified_social_credit_code |
| customer_house_info | 名下房产信息 | ~38 万 | idx_uid_channel(uid,channel), idx_customer_no |
| customer_housing_fund_info | 公积金信息 | ~1.4 万 | idx_uid_channel(uid,channel), idx_customer_no |
| customer_vehicle_info | 名下车辆信息 | ~39 万 | idx_uid_channel(uid,channel), idx_vehicle_no |
| customer_hash | 哈希反查表 | ~9138 万 | idx_uid, idx_certificate_no_md5, idx_mobile_md5 等 13 个索引 |
| customer_change_log | 变更日志 | ~1.90 亿 | idx_uid_channel(uid,channel), idx_biz |
| customer_change_detail | 变更明细 | ~8163 万 | idx_uid |
| customer_address_parse_info | 地址解析结果 | ~1.85 亿 | idx_uid_parse_type(uid,parse_type) |
| customer_supplement_info | 补件信息 | ~1877 万 | - |
| customer_no_mapping | uid-customerNo 映射 | ~1.56 亿 | - |
| customer_err_tag_record | 数据异常标签 | ~6306 万 | - |
| customer_contact_collection_fix | 号码修复记录 | ~294 万 | - |

#### 银行卡域

| 表名 | 说明 | 数据量级 | 核心索引 |
|------|------|---------|---------|
| card | 银行卡主表 | ~1.03 亿 | idx_uid, uniq_card_no_uid(card_no,uid), idx_customer_no |
| card_bin | 卡BIN表 | ~9395 | uk_card_bin(card_bin,length) |
| card_channel | 卡-渠道关系 | ~7635 万 | idx_uid, idx_card_id |
| card_bind_relation | 卡-资方关系 | ~1138 万 | idx_uid, idx_card_id |
| card_business | 卡-业务类型 | ~2020 万 | idx_uid, idx_card_id |
| card_change_log | 卡操作记录 | ~2.85 亿 | idx_uid, idx_card_no, idx_change_type, idx_card_id |
| card_sign_contract_log | 协议记录 | ~1.16 亿 | idx_uid, idx_card_id, idx_contract_serial |
| card_backup | 注销备份 | ~687 万 | idx_uid, idx_card_no, idx_card_id |

#### 号码服务（分片表）

| 表名 | 说明 | 数据量级 | 核心索引 |
|------|------|---------|---------|
| customer_contact_collection_0~15 | 号码服务（16 张分片表） | 每片 ~4000 万，合计 ~6.5 亿 | idx_upn(uid,phone_type,phone_type_latest) |

#### 运营/基础

| 表名 | 说明 | 数据量级 | 核心索引 |
|------|------|---------|---------|
| customer_template_properties | 模板字段配置 | 6 | idx_code_tenant_id(code,tenant_id) |
| customer_template_log | 模板修改日志 | 6 | - |
| customer_invalid_black_name | 姓名黑名单 | 189 | - |
| constraint_config | 约束配置 | 88 | - |
| contact_permission | 号码服务权限 | 66 | - |
| address_code | 省市区国标码 | 7212 | - |
| district_area_info | 行政区地址信息 | 6657 | - |
| district_area_change_info | 行政区划变更 | 885 | - |
| user_operation_log | 运营操作日志 | ~1.2 万 | - |
| approval_log | 审批记录 | 1 | - |
| data_sync_tracker | 数据同步追踪 | 108 | - |

---

## 表关系图

```mermaid
erDiagram
    customer_main_info ||--o{ customer_channel_info : "uid"
    customer_main_info ||--o{ customer_contact_info : "uid"
    customer_main_info ||--o{ customer_mobile_info : "uid"
    customer_main_info ||--o{ customer_address_info : "uid"
    customer_main_info ||--o| customer_work_info : "uid"
    customer_main_info ||--o| customer_education_info : "uid"
    customer_main_info ||--o{ customer_company_info : "uid"
    customer_main_info ||--o{ customer_house_info : "uid"
    customer_main_info ||--o| customer_housing_fund_info : "uid"
    customer_main_info ||--o{ customer_vehicle_info : "uid"
    customer_main_info ||--o| customer_hash : "uid"
    customer_main_info ||--o{ customer_change_log : "uid"
    customer_main_info ||--o{ customer_supplement_info : "uid"
    customer_main_info ||--o{ customer_address_parse_info : "uid"
    customer_main_info ||--o{ customer_contact_collection : "uid"
    customer_main_info ||--o{ card : "uid"
    customer_change_log ||--o{ customer_change_detail : "uid+biz_serial"
    card ||--o{ card_channel : "card_id"
    card ||--o{ card_bind_relation : "card_id"
    card ||--o{ card_business : "card_id"
    card ||--o{ card_change_log : "card_id"
    card ||--o{ card_sign_contract_log : "card_id"
    card ||--o| card_backup : "card_id"
    card_bin ||--o{ card : "card_bin"

    customer_main_info {
        bigint id PK
        varchar uid "用户唯一标识"
        varchar customer_no "客户编号"
        varchar name "客户姓名"
        varchar certificate_no "证件号码(加密)"
        varchar certificate_type "证件类型"
        varchar status "状态(ACTIVE/CLOSED/BLOCKED)"
        varchar latest_mobile "最新手机号"
        varchar highest_academic "最高学历"
        varchar marriage "婚姻状态"
        tinyint realname "实名状态"
        datetime realname_time "实名时间"
        datetime created_at
        datetime updated_at
    }

    card {
        bigint id PK
        varchar uid "用户ID"
        varchar card_id "银行卡UUID"
        varchar card_no "银行卡号(加密)"
        varchar card_type "CREDIT/DEBIT"
        varchar card_bin "发卡行识别码"
        varchar mobile "预留手机号"
        varchar name "持卡人姓名"
        timestamp created_at
        timestamp updated_at
    }

    customer_contact_info {
        bigint id PK
        varchar uid "用户ID"
        varchar channel "渠道"
        varchar contact_name "联系人姓名"
        varchar contact_mobile "联系人手机号"
        varchar contact_relation "关系"
        tinyint contact_order "顺位"
        tinyint is_valid "是否有效"
        datetime created_at
        datetime updated_at
    }

    customer_contact_collection {
        bigint id PK
        varchar uid "用户ID(分片键)"
        varchar mobile "手机号码"
        varchar mobile_md5 "手机号MD5"
        varchar phone_type "号码类型"
        varchar source_scene "来源场景"
        varchar phone_type_latest "最新标识"
        timestamp created_at
        timestamp updated_at
    }

    customer_hash {
        bigint id PK
        varchar uid "用户ID"
        varchar certificate_no_md5 "身份证MD5"
        varchar mobile_md5 "手机号MD5"
        varchar mobile_sha256 "手机号SHA256"
        varchar certificate_no_sha256 "身份证SHA256"
        datetime created_at
        datetime updated_at
    }
```

---

## 数据字典

### customer_main_info（客户主表）

**表说明**：客户中心一级信息表，存储客户核心身份数据和最新汇总信息。

| 字段名 | 类型 | 是否必填 | 默认值 | 说明 |
|--------|------|---------|--------|------|
| id | bigint(20) unsigned | 是 | 自增 | 主键 |
| uid | varchar(64) | 是 | - | 用户唯一标识（业务主键） |
| customer_no | varchar(64) | 否 | - | 客户编号 |
| name | varchar(200) | 否 | - | 客户姓名 |
| gender | varchar(10) | 否 | - | 性别（男/女/未知） |
| nationality | varchar(25) | 是 | - | 国籍 |
| certificate_type | varchar(20) | 否 | - | 证件类型（身份证/护照） |
| certificate_no | varchar(25) | 否 | - | 证件号码（加密存储） |
| nation | varchar(30) | 否 | - | 民族 |
| birthday | varchar(20) | 否 | - | 出生日期（格式：1998-09-01） |
| birth_place | varchar(200) | 否 | - | 籍贯 |
| identification_address | varchar(200) | 否 | - | 身份证地址 |
| certificate_valid_from | varchar(20) | 否 | - | 证件有效期开始 |
| certificate_valid_to | varchar(20) | 否 | - | 证件有效期结束 |
| issue_group | varchar(45) | 否 | - | 发证机关 |
| face_ids | varchar(200) | 否 | - | 人脸ID列表（逗号分隔） |
| certificate_front_id | varchar(45) | 否 | - | 证件正面影像ID |
| certificate_back_id | varchar(45) | 否 | - | 证件反面影像ID |
| profession_code | varchar(25) | 否 | - | 职业代码 |
| mobile_code | varchar(10) | 是 | - | 手机国籍区号（中国:86） |
| latest_mobile | varchar(20) | 否 | - | 最新联系手机号 |
| latest_detail_address | varchar(200) | 否 | - | 最新联系地址 |
| income_upper_limit | int(11) | 否 | - | 最新收入上限 |
| income_lower_limit | int(11) | 否 | - | 最新收入下限 |
| highest_degree | varchar(32) | 否 | - | 最高学位 |
| highest_academic | varchar(128) | 否 | - | 最高学历 |
| residence_status | varchar(64) | 否 | - | 居住状况 |
| work_company_name | varchar(200) | 否 | - | 当前工作单位 |
| has_dead | tinyint(1) | 是 | - | 是否死亡 |
| death_certificate | varchar(256) | 否 | - | 死亡证明影像ID |
| realname | tinyint(1) | 是 | - | 实名状态（true:已实名） |
| realname_time | datetime | 否 | - | 实名时间 |
| status | varchar(10) | 否 | - | 客户状态 |
| marriage | varchar(45) | 否 | - | 婚姻状态 |
| email | varchar(200) | 否 | - | 最新邮箱 |
| residence_address_id | bigint(20) | 否 | - | 最新居住地址ID |
| apply_address_id | bigint(20) | 否 | - | 最新进件地址ID |
| created_at | datetime | 否 | - | 创建时间 |
| updated_at | datetime | 是 | - | 更新时间 |

**索引**：

| 索引名 | 字段 | 类型 | 说明 |
|--------|------|------|------|
| PRIMARY | id | 主键 | 主键索引 |
| idx_uid | uid | 普通 | 业务主键查询 |
| idx_certificate_no | certificate_no | 普通 | 证件号查询 |
| idx_customer_no | customer_no | 普通 | 客户编号查询 |
| idx_latest_mobile | latest_mobile | 普通 | 手机号查询 |
| idx_email | email | 普通 | 邮箱查询 |
| idx_realname_time | realname_time | 普通 | 实名时间查询 |
| idx_created_at | created_at | 普通 | 创建时间查询 |
| idx_updated_at | updated_at | 普通 | 更新时间查询 |

**枚举值**：

| 字段 | 枚举值 | 说明 |
|------|--------|------|
| status | ACTIVE | 激活状态 |
| status | CLOSED | 已注销 |
| status | BLOCKED | 已冻结 |
| certificate_type | 身份证 | 身份证 |
| certificate_type | 护照 | 护照 |
| gender | 男 | 男性 |
| gender | 女 | 女性 |
| gender | 未知 | 未知 |

---

### card（银行卡主表）

**表说明**：绑定卡信息表，存储客户绑定的银行卡四要素及相关信息。

| 字段名 | 类型 | 是否必填 | 默认值 | 说明 |
|--------|------|---------|--------|------|
| id | bigint(20) unsigned | 是 | 自增 | 主键 |
| uid | varchar(45) | 是 | - | 用户ID |
| card_id | varchar(45) | 是 | - | 银行卡UUID（内部生成） |
| card_no | varchar(45) | 否 | - | 银行卡号（加密存储） |
| customer_no | varchar(64) | 否 | - | 客户号 |
| card_type | varchar(45) | 是 | - | 卡类型（CREDIT/DEBIT） |
| account_type | varchar(45) | 否 | - | 卡账户类型（1类户/2类户） |
| mobile | varchar(45) | 否 | - | 银行预留手机号 |
| name | varchar(45) | 否 | - | 持卡人姓名 |
| certificate_no | varchar(45) | 否 | - | 证件号 |
| certificate_type | varchar(16) | 否 | - | 证件类型 |
| owner | tinyint(1) | 否 | - | 是否属于当前用户 |
| card_bin | varchar(20) | 是 | - | 发卡行识别码 |
| credit_card_limit | int(11) | 否 | - | 信用卡额度 |
| credit_card_due_date | varchar(45) | 否 | - | 信用卡还款日 |
| data_source | varchar(45) | 否 | - | 数据来源 |
| created_at | timestamp | 是 | - | 创建时间 |
| updated_at | timestamp | 否 | - | 更新时间 |

**索引**：

| 索引名 | 字段 | 类型 | 说明 |
|--------|------|------|------|
| PRIMARY | id | 主键 | 主键索引 |
| uniq_card_no_uid | card_no, uid | 唯一 | 同一用户同一卡号唯一 |
| idx_uid | uid | 普通 | 用户查询 |
| idx_card_id | card_id | 普通 | 卡UUID查询 |
| idx_customer_no | customer_no | 普通 | 客户号查询 |
| idx_updated_at | updated_at | 普通 | 更新时间查询 |

**枚举值**：

| 字段 | 枚举值 | 说明 |
|------|--------|------|
| card_type | CREDIT | 信用卡 |
| card_type | DEBIT | 储蓄卡 |

---

### customer_contact_info（联系人信息表）

**表说明**：客户联系人信息表，存储用户手填的第一、第二等联系人。

| 字段名 | 类型 | 是否必填 | 默认值 | 说明 |
|--------|------|---------|--------|------|
| id | bigint(20) unsigned | 是 | 自增 | 主键 |
| uid | varchar(64) | 是 | - | 用户ID |
| customer_no | varchar(64) | 否 | - | 客户ID |
| channel | varchar(25) | 是 | - | 渠道 |
| contact_type | varchar(32) | 是 | - | 联系人类型（普通/亲密/紧急） |
| contact_name | varchar(200) | 是 | - | 联系人姓名 |
| contact_mobile | varchar(50) | 是 | - | 联系人手机号 |
| contact_relation | varchar(32) | 是 | - | 联系人关系 |
| contact_source_type | char(1) | 否 | - | 获取方式（R:通讯录/O:手填/T:推荐） |
| contact_order | tinyint(3) unsigned | 是 | - | 联系人顺位 |
| is_valid | tinyint(1) | 是 | - | 是否有效 |
| contact_info_remark | varchar(200) | 否 | - | 备注 |
| created_at | datetime | 是 | - | 创建时间 |
| updated_at | datetime | 是 | - | 更新时间 |

**索引**：

| 索引名 | 字段 | 类型 | 说明 |
|--------|------|------|------|
| PRIMARY | id | 主键 | 主键索引 |
| idx_uid_channel | uid, channel | 普通 | 用户+渠道查询 |
| idx_contact_mobile | contact_mobile | 普通 | 手机号查询 |
| idx_customer_no | customer_no | 普通 | 客户号查询 |
| idx_updated_at | updated_at | 普通 | 更新时间查询 |

---

### customer_channel_info（渠道信息表）

**表说明**：客户中心渠道表（二级信息表），记录每个渠道进件时提交的客户信息。

| 字段名 | 类型 | 是否必填 | 默认值 | 说明 |
|--------|------|---------|--------|------|
| id | bigint(20) unsigned | 是 | 自增 | 主键 |
| uid | varchar(64) | 是 | - | 用户ID |
| customer_no | varchar(64) | 否 | - | 客户ID |
| channel | varchar(25) | 是 | - | 渠道 |
| mobile | varchar(20) | 否 | - | 渠道给的手机号 |
| face_ids | varchar(200) | 否 | - | 人脸ID列表 |
| certificate_front_id | varchar(45) | 否 | - | 证件正面影像ID |
| certificate_back_id | varchar(45) | 否 | - | 证件反面影像ID |
| profession_code | varchar(25) | 否 | - | 职业 |
| marriage | varchar(45) | 否 | - | 婚姻状态 |
| academic | varchar(45) | 否 | - | 学历 |
| degree | varchar(32) | 否 | - | 学位 |
| income_lower_limit | int(11) | 否 | - | 收入下限（元） |
| income_upper_limit | int(11) | 否 | - | 收入上限（元） |
| email | varchar(200) | 否 | - | 邮箱 |
| wechat_account | varchar(100) | 否 | - | 微信账号 |
| alipay_account | varchar(100) | 否 | - | 支付宝账号 |
| province | varchar(200) | 否 | - | 省（LBS） |
| city | varchar(200) | 否 | - | 市（LBS） |
| longitude | varchar(50) | 否 | - | 经度 |
| latitude | varchar(50) | 否 | - | 纬度 |
| created_at | datetime | 是 | - | 创建时间 |
| updated_at | datetime | 是 | - | 更新时间 |

---

### customer_hash（哈希反查表）

**表说明**：客户信息哈希表，用于 API 撞库查询，支持通过各种 MD5/SHA256 组合反查用户。

| 字段名 | 类型 | 是否必填 | 默认值 | 说明 |
|--------|------|---------|--------|------|
| id | bigint(20) unsigned | 是 | 自增 | 主键 |
| uid | varchar(36) | 否 | - | 用户ID |
| name | varchar(45) | 否 | - | 姓名 |
| mobile | varchar(20) | 否 | - | 手机号 |
| mobile_sha256 | varchar(64) | 否 | - | 手机号SHA256 |
| certificate_no | varchar(45) | 否 | - | 身份证号 |
| certificate_no_md5 | varchar(32) | 否 | - | 身份证MD5 |
| mobile_md5 | varchar(32) | 否 | - | 手机号MD5 |
| mobile_certificate_no_md5 | varchar(32) | 否 | - | 手机号+身份证MD5 |
| certificate_no_mobile_md5 | varchar(32) | 否 | - | 身份证+手机号MD5 |
| name_mobile_md5 | varchar(32) | 否 | - | 姓名+手机号MD5 |
| name_certificate_no_md5 | varchar(32) | 否 | - | 姓名+身份证MD5 |
| mobile_certificate_no_name_md5 | varchar(32) | 否 | - | 手机号+身份证+姓名MD5 |
| certificate_no_sha256 | varchar(64) | 否 | - | 身份证SHA256 |
| created_at | datetime | 是 | - | 创建时间 |
| updated_at | datetime | 是 | - | 更新时间 |

**索引**：共 13 个索引，覆盖所有 MD5/SHA256 字段，支持各种组合维度的撞库查询。

---

### customer_contact_collection（号码服务分片表）

**表说明**：号码服务表，主要由贷后系统写入的联系号码数据。按 uid 哈希分为 16 张物理表。

| 字段名 | 类型 | 是否必填 | 默认值 | 说明 |
|--------|------|---------|--------|------|
| id | bigint(20) unsigned | 是 | 自增 | 主键 |
| uid | varchar(36) | 是 | - | 用户ID（分片键） |
| customer_no | varchar(64) | 否 | - | 客户ID |
| channel | varchar(25) | 否 | - | 渠道 |
| mobile | varchar(50) | 是 | - | 手机号码 |
| mobile_md5 | varchar(32) | 是 | - | 手机号MD5 |
| mobile_sha256 | varchar(256) | 否 | - | 手机号SHA256 |
| phone_category | varchar(10) | 否 | - | 号码类别 |
| phone_type | varchar(40) | 是 | - | 号码类型 |
| source_scene | varchar(64) | 否 | - | 来源场景 |
| source_system | varchar(20) | 否 | - | 来源应用 |
| use_relation | varchar(40) | 否 | - | 号码使用者与用户关系 |
| use_name | varchar(50) | 否 | - | 号码使用者姓名 |
| extend_info | varchar(500) | 否 | - | 扩展信息 |
| phone_type_latest | varchar(45) | 是 | - | 最新记录标识（1:最新） |
| created_at | timestamp | 是 | - | 创建时间 |
| updated_at | timestamp | 是 | - | 更新时间 |

**索引**：

| 索引名 | 字段 | 类型 | 说明 |
|--------|------|------|------|
| PRIMARY | id | 主键 | 主键索引 |
| idx_upn | uid, phone_type, phone_type_latest | 普通 | 按用户+类型+最新标识查询 |
| idx_customer_no | customer_no | 普通 | 客户号查询 |
| idx_updated_at | updated_at | 普通 | 更新时间查询 |

---

### card_change_log（卡操作记录表）

**表说明**：记录银行卡的所有操作记录，包括绑卡、解绑、变更手机号、注销等。

| 字段名 | 类型 | 是否必填 | 默认值 | 说明 |
|--------|------|---------|--------|------|
| id | bigint(20) unsigned | 是 | 自增 | 主键 |
| uid | varchar(45) | 是 | - | 用户ID |
| customer_no | varchar(64) | 否 | - | 客户号 |
| card_id | varchar(45) | 否 | - | 银行卡ID |
| card_no | varchar(45) | 是 | - | 银行卡号 |
| card_type | varchar(45) | 否 | - | 卡类型 |
| old_mobile | varchar(45) | 否 | - | 旧手机号 |
| new_mobile | varchar(45) | 否 | - | 新手机号 |
| change_type | varchar(50) | 否 | - | 操作类型 |
| change_source | varchar(50) | 否 | - | 操作来源 |
| change_status | varchar(45) | 否 | - | 变更状态 |
| change_scene | varchar(45) | 否 | - | 变更场景 |
| change_channel | varchar(45) | 否 | - | 变更渠道 |
| change_serial | varchar(45) | 否 | - | 关联业务流水号 |
| asset_bank | varchar(45) | 否 | - | 所属资方 |
| asset_id | varchar(50) | 否 | - | 所属资金包 |
| reason | varchar(50) | 否 | - | 变更原因 |
| created_at | timestamp | 否 | - | 创建时间 |
| updated_at | timestamp | 否 | - | 更新时间 |

**枚举值**：

| 字段 | 枚举值 | 说明 |
|------|--------|------|
| change_type | BIND | 绑卡 |
| change_type | UNBIND | 解绑 |
| change_type | ADD_FUNCTION | 添加功能 |
| change_type | REMOVE_FUNCTION | 移除功能 |
| change_type | CLOSE_ACCOUNT | 注销卡 |

---

### customer_change_log（客户变更日志表）

**表说明**：客户信息变更记录，记录每次变更的场景、原因、操作前后数据（JSON 格式）。

| 字段名 | 类型 | 是否必填 | 默认值 | 说明 |
|--------|------|---------|--------|------|
| id | bigint(20) unsigned | 是 | 自增 | 主键 |
| uid | varchar(64) | 是 | - | 用户ID |
| biz_serial | varchar(64) | 否 | - | 业务流水号 |
| channel | varchar(25) | 否 | - | 渠道 |
| scene | varchar(64) | 否 | - | 变更场景 |
| reason | varchar(200) | 否 | - | 变更原因 |
| action | varchar(64) | 否 | - | 操作 |
| last_info | json | 否 | - | 修改前数据 |
| curr_info | json | 否 | - | 修改后数据 |
| modify_by | varchar(64) | 否 | - | 修改系统 |
| operator | varchar(256) | 否 | - | 操作人 |
| process_result | varchar(64) | 是 | - | 处理结果（SUCCESS/ERROR） |
| error_msg | varchar(64) | 否 | - | 异常信息 |
| created_at | datetime | 是 | - | 创建时间 |
| updated_at | datetime | 是 | - | 更新时间 |

---

## 分库分表策略

### 分表规则

| 表名 | 分表策略 | 分表键 | 分表数量 | 单片数据量 |
|------|---------|--------|---------|-----------|
| customer_contact_collection | 按 uid 哈希 | uid | 16 | ~4000 万 |

### 分表命名

```
customer_contact_collection_0 ~ customer_contact_collection_15
```

### 分片算法

- **算法类**：`UidPreciseShardingAlgorithm`
- **分片逻辑**：`uid.hashCode() % 16`，取绝对值后映射到物理表编号
- **数据源**：使用独立的 ShardingSphere 数据源（databases[1]），独立事务管理器 `shardingTransaction-shardingDataSource1`
- **配置**：
  ```properties
  # SIT 环境（2 张表）
  sharding.tables.customer_contact_collection.actual-data-nodes=ds$->{0}.customer_contact_collection_$->{0..1}
  # 生产环境（16 张表）
  sharding.tables.customer_contact_collection.actual-data-nodes=ds$->{0}.customer_contact_collection_$->{0..15}
  ```

---

## 数据生命周期

### 数据保留策略

| 数据类型 | 保留期限 | 归档方式 | 说明 |
|---------|---------|---------|------|
| **客户主数据** | 永久 | 无归档 | customer_main_info 及关联表 |
| **银行卡数据** | 永久 | 解绑转 card_backup | 解绑后数据移至备份表 |
| **变更日志** | 永久 | 无归档 | customer_change_log + customer_change_detail |
| **号码服务** | 永久 | 无归档 | 分片表持续增长 |
| **地址解析缓存** | 永久 | 无归档 | customer_address_parse_info |

### 数据清理

本系统目前无定期清理策略，核心数据均为永久保留。银行卡解绑时通过数据迁移（card → card_backup）实现逻辑清理。

---

## 数据迁移

> DDL 变更规则、审批流程见 [约束 - 数据库变更](constraints.md#数据库变更)

系统包含 `customercenter-migration` 模块（已停用），历史上用于数据迁移。当前无活跃的数据迁移任务。

---

## MCP 工具查询

> 实时表结构和数据请通过 MCP 工具查询

**查询表结构**：
```
mcp__sh_database_search__list_tables_struct
  - instanceName: dscustomercenter
  - schemaName: customercenter
  - tableNames: customer_main_info
```

**查询表数据**：
```
mcp__sh_database_search__exec_query
  - instanceName: dscustomercenter
  - schemaName: customercenter
  - queryStatement: SELECT ...
```

---

## 相关文档

- [系统概览](overview.md) - 数据规模
- [业务模型](business-model.md) - 实体关系
- [技术约束](constraints.md) - 数据库约束
