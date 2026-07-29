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
| **数据库名** | channelcore |
| **字符集** | utf8mb4 |
| **排序规则** | utf8mb4_general_ci |

---

## 核心数据表

### 表清单

#### 业务核心表（新架构 - channelcore-api 模块 JPA）

| 表名 | 说明 | 所属模块 |
|------|------|---------|
| user_mapping | 渠道用户与内部用户映射 | channelcore-api |
| credit_apply_record | 授信进件记录 | channelcore-api |
| credit_appl_detail | 授信申请明细 | channelcore-api |
| id_card_ocr_record | 身份证 OCR 识别记录 | channelcore-api |
| lend_record | 借款记录 | channelcore-api |
| lend_trial_record | 借款试算记录 | channelcore-api |
| lend_term_snapshot | 借款分期快照 | channelcore-api |
| repay_record | 还款记录 | channelcore-api |
| repay_trial_record | 还款试算记录 | channelcore-api |
| bind_card_record | 绑卡记录 | channelcore-api |
| access_record | 撞库/准入记录 | channelcore-api |
| settle_cert_record | 结清证明申请记录 | channelcore-api |
| file_record | 文件记录 | channelcore-api |
| card_operation_record | 银行卡操作记录 | channelcore-api |
| user_operation_record | 用户操作记录 | channelcore-api |
| risk_account_operation_record | 风控账户操作记录 | channelcore-api |
| user_product_info | 用户产品信息 | channelcore-api |
| loan_life_token | 贷款生命周期 Token | channelcore-api |

#### 业务核心表（旧架构 - channelcore-repository 模块 JPA）

| 表名 | 说明 | 所属模块 |
|------|------|---------|
| bus_user_info | 用户注册信息 | channelcore-repository |
| bus_user_apply | 用户授信申请 | channelcore-repository |
| bus_user_apply_log | 授信申请日志 | channelcore-repository |
| bus_lend_order | 借款订单 | channelcore-repository |
| bus_lend_order_ext | 借款订单扩展/日志 | channelcore-repository |
| bus_repay_order | 还款订单 | channelcore-repository |
| bus_repay_trail_log | 还款试算日志 | channelcore-repository |
| bus_bind_card | 用户绑卡记录 | channelcore-repository |
| bus_file_log | 文件上传记录 | channelcore-repository |
| loan_sync_record | 账务同步记录 | channelcore-repository |

#### 文件与对账表

| 表名 | 说明 | 所属模块 |
|------|------|---------|
| bus_trade_batch_file | 文件批次 | channelcore-repository |
| bus_trade_batch_detail_file | 文件批次详情 | channelcore-repository |
| loan_lend_file | 借款文件 | channelcore-api |
| loan_repay_detail_file | 还款明细文件 | channelcore-api |
| loan_term_file | 分期文件 | channelcore-api |
| loan_compensate_detail_file | 代偿明细文件 | channelcore-api |
| contract_detail_file | 合同明细文件 | channelcore-api |
| certificate_detail_file | 凭证明细文件 | channelcore-api |

#### 配置表

| 表名 | 说明 | 所属模块 |
|------|------|---------|
| encrypt_decrypt_config | 加解密配置 | channelcore-repository |
| params_map_config | 参数映射配置 | channelcore-repository |
| recon_file_config | 对账文件配置 | channelcore-repository |
| interface_config | 接口配置 | channelcore-dal |
| exception_handle_config | 异常处理配置 | channelcore-dal |

#### 系统运维表

| 表名 | 说明 | 所属模块 |
|------|------|---------|
| data_migrate_task | 数据迁移任务 | channelcore-repository |
| data_migrate_detail | 数据迁移明细 | channelcore-repository |
| file_sync_request | 文件同步请求 | channelcore-repository |
| user_close_record | 用户注销记录 | channelcore-repository |

#### MyBatis 独有表（channelcore-dal）

| 表名 | 说明 | 所属模块 |
|------|------|---------|
| bus_access_log | 访问日志 | channelcore-dal |
| bus_bind_card_bk | 绑卡备份 | channelcore-dal |
| bus_card_operation_log | 卡操作日志 | channelcore-dal |
| bus_data_repair_record | 数据修复记录 | channelcore-dal |
| bus_extend_info_tcfq | 腾讯分期扩展信息 | channelcore-dal |
| bus_lend_order_label | 借款订单标签 | channelcore-dal |
| bus_lend_trail_log | 借款试算日志 | channelcore-dal |
| bus_offline_access | 离线准入 | channelcore-dal |
| bus_user_apply_file | 用户申请文件 | channelcore-dal |
| bus_user_apply_light | 轻资产用户申请 | channelcore-dal |
| bus_user_bank_area | 用户银行地区 | channelcore-dal |
| bus_user_info_closed | 已注销用户信息 | channelcore-dal |
| bus_vcode | 验证码 | channelcore-dal |
| migrate_user | 迁移用户 | channelcore-dal |
| sensitive_cus_mob | 敏感客户手机号 | channelcore-dal |
| sy_httpin_invok_detail_log | HTTP 调用明细日志 | channelcore-dal |
| sy_pipeline_process_info | 流水线步骤信息（BizFlow） | channelcore-dal |
| sy_pipeline_task_info | 流水线任务信息（BizFlow） | channelcore-dal |

---

## 表关系图

### 新架构核心表关系（channelcore-api）

```mermaid
erDiagram
    user_mapping ||--o{ credit_apply_record : "申��授信"
    user_mapping ||--o{ lend_record : "发起借款"
    user_mapping ||--o{ repay_record : "发起还款"
    user_mapping ||--o{ bind_card_record : "绑定银行卡"
    user_mapping ||--o{ access_record : "准入检查"
    credit_apply_record ||--o{ id_card_ocr_record : "OCR 识别"
    credit_apply_record ||--o{ lend_record : "授信后借款"
    lend_record ||--o{ repay_record : "关联还款"
    lend_record ||--o{ settle_cert_record : "结清证明"
    lend_record ||--|| lend_trial_record : "借款试算"
    repay_record ||--|| repay_trial_record : "还款试算"

    user_mapping {
        bigint id PK
        varchar channel
        varchar cuid
        varchar uid
        varchar mobile_md5
        varchar id_no_md5
        varchar name_id_no_md5
        enum closed
        datetime created_at
        datetime updated_at
    }

    credit_apply_record {
        bigint id PK
        varchar request_serial
        varchar channel
        varchar cuid
        varchar uid
        varchar law_id
        enum credit_status
        enum asset_audit_status
        enum light_audit_status
        varchar outer_risk_code
        datetime created_at
        datetime updated_at
    }

    lend_record {
        bigint id PK
        varchar request_serial
        varchar lend_serial
        varchar channel
        varchar cuid
        varchar uid
        varchar order_no
        varchar channel_loan_id
        int amount
        int stage
        enum loan_status
        enum audit_status
        varchar bank
        varchar asset_id
        datetime created_at
        datetime updated_at
    }

    repay_record {
        bigint id PK
        varchar request_serial
        varchar repay_serial
        varchar channel
        varchar cuid
        varchar uid
        varchar order_no
        varchar channel_loan_id
        varchar stages
        int repay_amount
        enum repay_status
        enum repay_way
        datetime created_at
        datetime updated_at
    }

    bind_card_record {
        bigint id PK
        varchar request_serial
        varchar channel
        varchar cuid
        varchar uid
        varchar bank_card_no
        enum bind_card_scene
        enum bind_status
        enum sign_status
        datetime created_at
        datetime updated_at
    }

    access_record {
        bigint id PK
        varchar request_serial
        varchar channel
        varchar mobile_md5
        varchar id_no_md5
        varchar name_id_no_md5
        varchar uid
        enum access_status
        enum access_way
        datetime created_at
        datetime updated_at
    }

    settle_cert_record {
        bigint id PK
        varchar request_serial
        varchar channel
        varchar uid
        varchar order_no
        varchar channel_loan_id
        enum settle_cert_status
        varchar file_path
        datetime created_at
        datetime updated_at
    }

    lend_trial_record {
        bigint id PK
        varchar request_serial
        varchar channel
        varchar cuid
        varchar uid
        int lend_amount
        int stage
        varchar bank
        varchar asset_id
        enum lend_trial_status
        datetime created_at
        datetime updated_at
    }

    repay_trial_record {
        bigint id PK
        varchar request_serial
        varchar channel
        varchar cuid
        varchar uid
        varchar order_no
        varchar stages
        varchar repay_trial_status
        datetime created_at
        datetime updated_at
    }

    id_card_ocr_record {
        bigint id PK
        enum scene_type
        varchar channel
        varchar cuid
        varchar uid
        varchar biz_serial
        varchar id_card_no
        varchar name
        varchar res_code
        datetime created_at
        datetime updated_at
    }
```

### 旧架构核心表关系（channelcore-repository）

```mermaid
erDiagram
    bus_user_info ||--o{ bus_user_apply : "用户申请"
    bus_user_info ||--o{ bus_lend_order : "用户借款"
    bus_user_info ||--o{ bus_repay_order : "用户还款"
    bus_user_info ||--o{ bus_bind_card : "用户绑卡"
    bus_lend_order ||--|| bus_lend_order_ext : "扩展信息"
    bus_lend_order ||--o{ bus_repay_order : "关联还款"

    bus_user_info {
        bigint id PK
        varchar cuid
        varchar uid
        varchar channel
        varchar name
        varchar mobile
        varchar default_repay_card
        varchar default_lend_card
        datetime created_at
        datetime updated_at
    }

    bus_user_apply {
        bigint id PK
        varchar serial
        varchar cuid
        varchar uid
        varchar channel
        varchar lawid
        varchar status
        varchar credit_limit
        datetime created_at
        datetime updated_at
    }

    bus_lend_order {
        bigint id PK
        varchar serial
        varchar channel
        varchar cuid
        varchar uid
        varchar order_no
        bigint amount
        int stage
        varchar loan_status
        varchar audit_status
        datetime created_at
        datetime updated_at
    }

    bus_lend_order_ext {
        bigint id PK
        varchar serial
        varchar channel
        varchar uid
        varchar inner_serial
        varchar order_no
        varchar first_order_no
        varchar business_type
        varchar bank
        varchar asset_id
        varchar status
        varchar message
        varchar ext_info
        varchar coupon_id
        varchar trade_model
        varchar request_info
        varchar code
        varchar contract_status
        datetime created_at
        datetime updated_at
    }

    bus_repay_order {
        bigint id PK
        varchar serial
        varchar channel
        varchar cuid
        varchar uid
        varchar order_no
        varchar stages
        varchar repay_type
        varchar status
        datetime created_at
        datetime updated_at
    }

    bus_bind_card {
        bigint id PK
        varchar serial
        varchar channel
        varchar cuid
        varchar uid
        varchar bank_card_no
        varchar sign_status
        varchar card_type
        datetime created_at
        datetime updated_at
    }
```

---

## 数据字典

### user_mapping（用户映射表）

**表说明**：渠道用户与内部用户的映射关系，是所有渠道业务的基础关联表

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| channel | varchar | 渠道标识 |
| cuid | varchar | 渠道用户 ID |
| uid | varchar | 内部用户 ID |
| name | varchar | 姓名 |
| mobile | varchar | 手机号 |
| mobile_md5 | varchar | 手机号 MD5 |
| id_no | varchar | 身份证号 |
| id_no_md5 | varchar | 身份证号 MD5 |
| name_id_no_md5 | varchar | 姓名+身份证 MD5 |
| last_repay_card | varchar | 最新扣款卡 |
| last_lend_card | varchar | 最新放款卡 |
| closed | enum | 是否注��（Y/N） |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

---

### credit_apply_record（授信进件记录）

**表说明**：记录渠道用户的授信申请及审批结果

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| request_serial | varchar | 进件请求流水号 |
| law_id | varchar | 内部授信流水号（AC） |
| channel | varchar | 渠道 |
| cuid | varchar | 渠道用户 ID |
| uid | varchar | 内部用户 ID |
| credit_apply_info | varchar | 进件自定义输入项 |
| credit_status | enum | 进件申请状态（INIT/PROCESSING/ACCEPTED/DENIED） |
| asset_audit_status | enum | 重资产审核状态 |
| light_audit_status | enum | 轻资产审核状态 |
| code | enum | 进件结果码 |
| message | varchar | 进件结果信息 |
| outer_risk_code | varchar | 外部风险机构码 |
| asset_bank | varchar | 轻资产资产包 |
| asset_id | varchar | 轻资产资产包 ID |
| real_name_status | enum | 实名状态 |
| channel_account_id | varchar | 渠道授信 ID |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

---

### lend_record（借款记录）

**表说明**：记录渠道用户的借款申请及放款结果

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| request_serial | varchar | 渠道借款交易号 |
| lend_serial | varchar | 内部交易号 |
| channel | varchar | 渠道 |
| cuid | varchar | 渠道用户 ID |
| uid | varchar | 内部用户 ID |
| channel_loan_id | varchar | 渠道订单号 |
| order_no | varchar | 内部订单号 |
| amount | int | 借款金额（分） |
| stage | int | 借款期数 |
| purpose | varchar | 借款用途 |
| audit_status | enum | 审核��态（audited/rejected） |
| loan_status | enum | 借款状态（P/S/F） |
| business_type | varchar | 业务类型 |
| bank | varchar | 银行 |
| asset_id | varchar | 资方 ID |
| coupon_id | varchar | 优惠券 ID |
| bank_card_no | varchar | 银行卡号 |
| lend_time | date | 借款日期 |
| lent_time | datetime | 放款时间 |
| lend_info | varchar | 借款业务对象（异步流程重拉用） |
| equity_code | varchar | 权益 code |
| equity_token | varchar | 权益 token |
| code | enum | 响应码 |
| message | varchar | 响应描述 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更���时间 |

---

### repay_record（还款记录）

**表说明**：记录渠道用户的还款申请及扣款结果

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| request_serial | varchar | 渠道还款流水号 |
| repay_serial | varchar | 内部还款流水号 |
| channel | varchar | 渠道 |
| cuid | varchar | 渠道用户 ID |
| uid | varchar | 内部用户 ID |
| channel_loan_id | varchar | 渠道订单号（NOT NULL） |
| order_no | varchar | 内部订单号 |
| stages | varchar | 还款期数（多期数组形式） |
| repay_amount | int | 还款金额（分） |
| income_amount | int | 还款入账金额（分） |
| repay_way | enum | 还款来源（MANUAL_REPAY/AUTO_DEDUCT/MANUAL_DEDUCT/AO_OFFLINE） |
| request_source | varchar | 请求来源（autodeduct/accountingoperation/hbloandeal/channel） |
| repay_mode | varchar | 还款模式 |
| repay_status | enum | 还款状态（INIT/PROCESSING/SUCCESS/FAILED/PART_SUCCESS/SUBMIT_FAILED） |
| code | enum | 响��码 |
| message | varchar | 响应描述 |
| repay_info | text | 还款业务对象（二次绑卡场景） |
| repay_result | text | 还款结果内容 |
| repay_notify_serial | varchar | 还款结果通知流水 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

---

### bind_card_record（绑卡记录）

**表说明**：记录渠道用户的银行卡绑定操作

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| request_serial | varchar | 绑卡请求流水号 |
| channel | varchar | 渠道 |
| cuid | varchar | 渠道用户 ID |
| uid | varchar | 内部用户 ID |
| id_no | varchar | 身份证号 |
| mobile | varchar | 手机号 |
| name | varchar | 姓��� |
| bank_card_no | varchar | 银行卡号 |
| card_id | varchar | 卡 ID |
| bind_card_scene | enum | 绑卡场景（BIND_CARD/BIND_CARD_SYNC/LEND/REPAY） |
| card_type | enum | 银行卡类型（DEBIT/CREDIT） |
| bind_status | enum | 绑卡状态（S/F） |
| sign_status | enum | 签约状态（Y/N） |
| asset_bank | varchar | 签约资方 |
| business_type | enum | 业务类型（API_ASSET/API_LIGHT） |
| trans_serial | varchar | 绑卡处理流水号 |
| sms_sender | enum | 短信发送方（VCODE/PAYMENT） |
| channel_lend_serial | varchar | 渠道借款流水号 |
| channel_repay_serial | varchar | 渠道还款订单号 |
| code | enum | 绑卡响应码 |
| message | varchar | 绑卡响应信息 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

---

### access_record（撞库/准入记录）

**表说明**：记录渠道用户的准入撞库检查结果

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| request_serial | varchar | 撞库请求流水号 |
| biz_serial_no | varchar | 内部流水号 |
| channel | varchar | 渠道 |
| access_scene | enum | 撞库场景 |
| access_type | enum | 撞库方式 |
| access_factor | enum | 撞库要素 |
| mobile | varchar | 手机号 |
| id_no | varchar | 身份证号 |
| mobile_md5 | varchar | 手机号 MD5 |
| id_no_md5 | varchar | 身份证 MD5 |
| name_id_no_md5 | varchar | 姓名+身份证 MD5 |
| uid | varchar | 内部用户 ID |
| access_status | enum | 撞库结果 |
| risk_access_result | enum | 风险撞库结果（Y/N） |
| light_access_result | enum | 轻资产撞库结果（Y/N） |
| access_way | enum | 撞库方式 |
| access_info | varchar | 扩展属性 |
| code | enum | 响应码 |
| message | varchar | 响应描述 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

---

### settle_cert_record（结清证明记录）

**表说明**：记录渠道用户的结清证明申请

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| request_serial | varchar | 渠道请求流水号 |
| channel | varchar | 渠道 |
| cuid | varchar | 渠道用户 ID |
| uid | varchar | 内部用户 ID |
| channel_loan_id | varchar | 渠道订单号 |
| order_no | varchar | 内部订单号 |
| bank | varchar | 资金方 |
| asset_id | varchar | 资金包 |
| settle_cert_info | varchar | 结清证明信息 |
| settle_cert_status | enum | 状态（ISSUING/ISSUED） |
| file_bucket_name | varchar | 文件桶名 |
| file_path | varchar | 文件详细地址 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

---

### bus_lend_order_ext（借款订单扩展/日志表）

**表说明**：记录借款订单的扩展信息和状态变更日志，与 bus_lend_order 一对一关联

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| serial | varchar | 渠道交易号 |
| channel | varchar | API 渠道 |
| uid | varchar | 内部用户 ID |
| inner_serial | varchar | 内部交易序列号 |
| order_no | varchar | 内部订单号 |
| first_order_no | varchar | 重构订单前的初始订单号 |
| business_type | varchar | 业务类型 |
| bank | varchar | 银行 |
| asset_id | varchar | 资方 ID |
| status | varchar | 订单状态 |
| message | varchar | 失败描述 |
| ext_info | varchar | 扩展属性 |
| coupon_id | varchar | 优惠券 ID |
| trade_model | varchar | 交易类型 |
| request_info | varchar | 请求信息 |
| code | varchar | 错误码 |
| contract_status | varchar | 协议状态 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

---

## 数据设计特征

### 双 ORM 模式下的表重叠

以下核心表同时存在 JPA Entity（channelcore-repository）和 MyBatis Model（channelcore-dal），支持两种数据访问方式：

| 表名 | JPA Entity | MyBatis Model |
|------|-----------|---------------|
| bus_user_info | repository.entity.UserInfo | dal.mybatis.model.UserInfo |
| bus_user_apply | repository.entity.UserApply | dal.mybatis.model.UserApply |
| bus_bind_card | repository.entity.BindCard | dal.mybatis.model.BindCard |
| bus_lend_order | repository.entity.LendOrder | dal.mybatis.model.LendOrder |
| bus_lend_order_ext | repository.entity.LendOrderExt | dal.mybatis.model.LendOrderExt |

### 新旧架构表对应关系

新架构（channelcore-api）和旧架构（channelcore-repository）存在功能相近但不完全相同的表：

| 新架构表 | 旧架构表 | 说明 |
|---------|---------|------|
| user_mapping | bus_user_info | 用户信息，新架构增加 MD5 脱敏字段 |
| credit_apply_record | bus_user_apply | 授信申请，新架构增加轻/重资产分离 |
| lend_record | bus_lend_order | 借款记录，新架构增加权益字段 |
| repay_record | bus_repay_order | 还款记录，新架构增加还款来源区分 |
| bind_card_record | bus_bind_card | 绑卡记录，新架构增加绑卡场景 |

### 通用设计规范

- **主键**：所有表使用 `bigint id` 自增主键（bus_vcode 使用 `int id`）
- **时间戳**：所有表包含 `created_at`、`updated_at` 字段
- **金额存储**：金额字段（amount、repay_amount、income_amount、lend_amount）以**分**为单位存储为整数
- **渠道关联**：业务表通过 `channel` + `cuid` 标识渠道用户，`uid` 关联内部用户
- **流水号幂等**：核心业务表通过 `request_serial`（新架构）或 `serial`（旧架构）实现幂等
- **JSON 扩展**：多个表使用 JSON 字符串字段存储扩展信息（credit_apply_info、lend_info、repay_info、access_info、settle_cert_info）

---

## 分库分表策略

没有

---

## 数据生命周期

### 数据迁移

系统通过 `data_migrate_task` + `data_migrate_detail` 表管理数据迁移：

- `DataMigrateJob` 定时任务驱动数据迁移执行
- 支持按表、按条件迁移数据
- 迁移状态跟踪：每条迁移任务记录处理状态和处理数量

### 用户注销

用户注销流程涉及以下数据操作：

- `user_close_record` 记录注销请求和处理结果
- `bus_user_info_closed` 存储已注销用户信息（从 bus_user_info 迁移）
- `UserClosedConsumer` 消费用户销户消息触发渠道侧数据处理

### BizFlow 流程数据

- `sy_pipeline_task_info` 记录 BizFlow 任务信息（bizKey、bizSerial、执行状态、上下文参数）
- `sy_pipeline_process_info` 记录 BizFlow 步骤信息（步骤名、执行状态、重试次数、触发时间）
- 流程支持暂停/恢复（验证码场景），上下文参数持久化到 `contextParam` 字段

---

## MCP 工具查询

> 实时表结构和数据请通过 MCP 工具查询

**查询表结构**：
```
mcp__sh_database_search__list_tables_struct
  - instanceName: [实例名]
  - schemaName: channelcore
  - tableNames: [表名]
```

**查询表数据**：
```
mcp__sh_database_search__exec_query
  - instanceName: [实例名]
  - schemaName: channelcore
  - queryStatement: SELECT ...
```

---

## 相关文档

- [系统概览](overview.md) - 数据规模
- [业务模型](business-model.md) - 实体关系
- [技术约束](constraints.md) - 数据库约束