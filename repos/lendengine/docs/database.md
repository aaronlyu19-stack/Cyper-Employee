# 数据库设计文档

**版本**: v1.0
**最后更新**: 2025-11-05
**维护者**: LendEngine Team

---

## 📑 目录

- [1. 概述](#1-概述)
  - [1.1 数据库架构](#11-数据库架构)
  - [1.2 设计原则](#12-设计原则)
- [2. 核心业务表](#2-核心业务表)
  - [2.1 借款申请表 (t_lend_apply)](#21-借款申请表-t_lend_apply)
  - [2.2 借款记录表 (t_lend_record)](#22-借款记录表-t_lend_record)
  - [2.3 借款交易表 (t_lend_trans)](#23-借款交易表-t_lend_trans)
  - [2.4 借款交易扩展表 (t_lend_trans_extend)](#24-借款交易扩展表-t_lend_trans_extend)
  - [2.5 大字段扩展表 (t_extension)](#25-大字段扩展表-t_extension)
- [3. 权益与流程表](#3-权益与流程表)
  - [3.1 借款权益表 (t_lend_equity)](#31-借款权益表-t_lend_equity)
  - [3.2 借款流程日志表 (t_lend_flow_log)](#32-借款流程日志表-t_lend_flow_log)
- [4. 日志与管理表](#4-日志与管理表)
  - [4.1 借款失败日志表 (t_lend_fail_log)](#41-借款失败日志表-t_lend_fail_log)
  - [4.2 通用日志表 (t_lendengine_log)](#42-通用日志表-t_lendengine_log)
  - [4.3 阻断借款记录表 (t_block_lend)](#43-阻断借款记录表-t_block_lend)
  - [4.4 订单还款表 (t_order_payoff)](#44-订单还款表-t_order_payoff)
- [5. 表关系](#5-表关系)
  - [5.1 ER 图](#51-er-图)
  - [5.2 主要关系链路](#52-主要关系链路)
  - [5.3 关联键说明](#53-关联键说明)
  - [5.4 数据流转](#54-数据流转)
- [6. 数据字典](#6-数据字典)
  - [6.1 业务类型 (biz_type)](#61-业务类型-biz_type)
  - [6.2 申请状态 (apply_status)](#62-申请状态-apply_status)
  - [6.3 交易状态 (trans_status)](#63-交易状态-trans_status)
  - [6.4 阻断状态 (block_status)](#64-阻断状态-block_status)
- [7. 数据一致性保障](#7-数据一致性保障)
  - [7.1 乐观锁](#71-乐观锁)
  - [7.2 唯一约束](#72-唯一约束)
  - [7.3 状态机](#73-状态机)
  - [7.4 事务边界](#74-事务边界)
- [8. 索引策略](#8-索引策略)
  - [8.1 唯一索引](#81-唯一索引)
  - [8.2 查询优化索引](#82-查询优化索引)
  - [8.3 复合索引](#83-复合索引)
- [9. 性能优化](#9-性能优化)
  - [9.1 分区策略](#91-分区策略)
  - [9.2 归档策略](#92-归档策略)
  - [9.3 查询优化](#93-查询优化)
  - [9.4 分表策略](#94-分表策略)
- [10. 数据安全](#10-数据安全)
  - [10.1 敏感信息](#101-敏感信息)
  - [10.2 访问控制](#102-访问控制)
- [11. 维护建议](#11-维护建议)

[🔙 返回文档中心](README.md)

---

## 1. 概述

LendEngine 借款引擎使用 MySQL 数据库存储核心业务数据,采用分库分表策略,支持主从复制。本文档描述核心数据表结构、关系、索引策略及性能优化建议。

### 1.1 数据库架构

系统使用 4 个主要数据库:

| 数据库 | 名称 | 读写模式 | 用途 | 事务支持 |
|-------|------|---------|------|---------|
| Database 0 | lendengine (主库) | 读写 | 核心业务数据 | ✅ 支持 |
| Database 1 | lendengine (从库) | 只读 | 查询分离 | ❌ 不支持 |
| Database 3 | hbloandeal | 读写 | 遗留/历史数据 | ✅ 支持 |
| Database 4 | TiDB | 读写 | 分布式扩展 | ✅ 支持 |

> **注意**: Database 2 (lendfacade) 已废弃,正在下线中

### 1.2 设计原则

1. **职责清晰**: 业务表、日志表、管理表分离
2. **扩展性强**: 使用扩展表支持动态字段
3. **性能优先**: 合理设计索引,支持主从分离
4. **数据安全**: 敏感信息加密,关键操作审计
5. **最终一致**: 跨库操作通过 MQ 保证一致性

[🔝 返回目录](#-目录)

---

## 2. 核心业务表

### 2.1 借款申请表 (t_lend_apply)

**用途**: 记录用户的借款申请信息,是借款流程的核心表

**主要字段**:

| 字段名 | 类型 | 必填 | 说明 |
|--------|------|-----|------|
| id | bigint(20) | ✅ | 自增主键 |
| lend_apply_no | char(45) | ✅ | 借款申请单号 (唯一标识) |
| uid | char(45) | ✅ | 用户 ID |
| order_no | varchar(64) | ❌ | 订单号 |
| parent_biz_serial | varchar(64) | ❌ | 父业务流水号 |
| biz_serial | varchar(64) | ✅ | 业务流水号 (唯一) |
| biz_type | varchar(32) | ❌ | 业务类型 (CASH, BALANCE_TRANSFER等) |
| lend_type | varchar(16) | ✅ | 借款类型 |
| lend_card_id | varchar(64) | ❌ | 放款卡 ID |
| repay_card_id | varchar(64) | ❌ | 还款卡 ID |
| asset_product_id | varchar(32) | ❌ | 资方产品 ID |
| asset_bank | varchar(32) | ❌ | 资方银行 |
| apply_time | datetime | ✅ | 申请时间 |
| apply_status | varchar(32) | ✅ | 申请状态 |
| lend_amount | int(11) | ✅ | 借款金额 (单位:分) |
| stage | tinyint(4) | ❌ | 分期期数 |
| source | varchar(16) | ✅ | 借款来源 (app/h5/外呼等) |
| channel | varchar(100) | ❌ | 渠道名称 |
| lend_purpose | varchar(64) | ❌ | 借款用途 |
| interest_type | varchar(32) | ❌ | 利息类型 |
| fee_rate | decimal(10,6) | ❌ | 费率 |
| lend_fee_rate | decimal(10,2) | ❌ | 借款费率 |
| customer_irr | decimal(10,2) | ❌ | 客户 IRR (内部收益率) |
| coupon_id | varchar(64) | ❌ | 优惠券 ID |
| coupon_type | varchar(64) | ❌ | 优惠券类型 |
| biz_type_tag | varchar(64) | ❌ | 业务类型标签 |
| hold_time | datetime | ❌ | 保留时间 |
| cus_order_no | varchar(64) | ❌ | 客户订单号 |
| corporate_payment_flag | tinyint(1) | ❌ | 对公打款标识(1:对公打款) |
| corporate_merchant_no | varchar(64) | ❌ | 对公打款的商户代码 |
| cut_line_mode | varchar(50) | ❌ | 截止线模式 |
| account_type | varchar(32) | ❌ | 账户类型 |
| ext_no | char(64) | ❌ | 扩展编号 (关联 t_extension) |
| status_desc | varchar(64) | ❌ | 状态描述 |
| version_number | int(10) | ✅ | 版本号 (乐观锁) |
| created_at | datetime | ✅ | 创建时间 |
| updated_at | datetime | ✅ | 更新时间 |
| create_by | varchar(64) | ❌ | 创建人 |
| update_by | varchar(64) | ❌ | 更新人 |

**索引**:
- PRIMARY KEY: `id`
- UNIQUE KEY: `uk_lend_apply_no` (lend_apply_no)
- UNIQUE KEY: `uk_biz_serial` (biz_serial)
- KEY: `idx_uid` (uid)
- KEY: `idx_order_no` (order_no)
- KEY: `idx_parent_biz_serial` (parent_biz_serial)
- KEY: `idx_updated_at` (updated_at)
- KEY: `idx_hold_time` (hold_time)

**业务说明**:
- 每次借款申请都会创建一条记录
- `apply_status` 记录借款申请的生命周期状态
- `ext_no` 用于关联 t_extension 表存储大字段扩展信息
- `version_number` 用于实现乐观锁,防止并发更新冲突
- 支持预借款和正式借款两种类型
- 支持断直连多种模式

[🔝 返回目录](#-目录)

---

### 2.2 借款记录表 (t_lend_record)

**用途**: 记录成功的借款记录,用于用户借款历史查询

**主要字段**:

| 字段名 | 类型 | 必填 | 说明 |
|--------|------|-----|------|
| id | bigint(20) | ✅ | 自增主键 |
| biz_type | varchar(32) | ✅ | 业务类型 |
| uid | char(45) | ✅ | 用户 ID |
| order_no | varchar(64) | ❌ | 订单号 (唯一) |
| biz_serial | varchar(64) | ✅ | 业务流水号 (唯一) |
| asset_bank | varchar(32) | ❌ | 资方银行 |
| asset_product_id | varchar(32) | ❌ | 资方产品 ID |
| lend_status | varchar(16) | ✅ | 借款状态 |
| lend_card_id | varchar(64) | ❌ | 放款卡 ID |
| fund_tag | varchar(128) | ❌ | 资金标签 |
| lend_amount | int(11) | ❌ | 借款金额 (单位:分) |
| lend_snapshot | text | ❌ | 借款快照 (JSON) |
| status_desc | varchar(64) | ❌ | 状态描述 |
| version_number | int(10) | ✅ | 版本号 |
| created_at | datetime | ✅ | 创建时间 |
| updated_at | datetime | ✅ | 更新时间 |

**索引**:
- PRIMARY KEY: `id`
- UNIQUE KEY: `uk_order_no` (order_no)
- UNIQUE KEY: `uk_bizserial` (biz_serial)
- KEY: `idx_uid` (uid)
- KEY: `uk_orderNo_asset` (order_no, asset_bank)

**业务说明**:
- 记录实际放款情况,与申请表分离
- `lend_snapshot` 存储放款时的完整快照信息 (JSON格式)
- `fund_tag` 用于标识资金来源和特征
- 与申请表通过 `order_no` 或 `biz_serial` 关联

[🔝 返回目录](#-目录)

---

### 2.3 借款交易表 (t_lend_trans)

**用途**: 记录借款过程中的交易流水,包括放款、还款等操作

**主要字段**:

| 字段名 | 类型 | 必填 | 说明 |
|--------|------|-----|------|
| id | int(11) | ✅ | 自增主键 |
| lend_trans_id | char(45) | ✅ | 借款交易 ID (唯一标识) |
| uid | char(45) | ✅ | 用户 ID |
| order_no | varchar(500) | ❌ | 订单号 |
| biz_type | varchar(32) | ❌ | 业务类型 |
| card_bank_name | varchar(32) | ❌ | 银行卡银行名称 |
| card_no | varchar(45) | ❌ | 银行卡号 (加密) |
| trans_time | datetime | ❌ | 交易时间 |
| lend_amount | int(11) | ❌ | 借款金额 (单位:分) |
| total_stage | tinyint(4) | ❌ | 总期数 |
| trans_status | varchar(32) | ✅ | 交易状态 |
| trans_status_desc | varchar(128) | ❌ | 交易状态描述 |
| account_type | varchar(32) | ❌ | 账户类型 |
| version_number | int(10) | ✅ | 版本号 |
| created_at | datetime | ✅ | 创建时间 |
| updated_at | datetime | ✅ | 更新时间 |

**索引**:
- PRIMARY KEY: `id`
- UNIQUE KEY: `uk_lend_trans_id` (lend_trans_id)
- KEY: `idx_order_no` (order_no)
- KEY: `idx_uid` (uid)
- KEY: `idx_updated_at` (updated_at)

**业务说明**:
- 记录每笔交易的详细信息
- `lend_trans_id` 与 loan 系统中的 `trans_log_id` 对应
- 支持多种交易类型

[🔝 返回目录](#-目录)

---

### 2.4 借款交易扩展表 (t_lend_trans_extend)

**用途**: 存储交易的扩展字段,采用Key-Value形式

**主要字段**:

| 字段名 | 类型 | 必填 | 说明 |
|--------|------|-----|------|
| id | int(11) | ✅ | 自增主键 |
| lend_trans_id | char(45) | ✅ | 交易记录外键 |
| key | varchar(64) | ✅ | 扩展字段的名称 |
| value | text | ❌ | 扩展字段的值 |
| created_at | datetime | ❌ | 创建时间 |
| updated_at | datetime | ❌ | 修改时间 |

**索引**:
- PRIMARY KEY: `id`
- KEY: `idx_lend_trans_id` (lend_trans_id)
- KEY: `IDX_UPDATED_AT` (updated_at)

**业务说明**:
- 灵活扩展交易相关信息
- 不同业务类型可以存储不同的扩展字段
- 通过 `lend_trans_id` 与交易表关联

[🔝 返回目录](#-目录)

---

### 2.5 大字段扩展表 (t_extension)

**用途**: 存储业务表中的大字段内容,避免主表字段过多

**主要字段**:

| 字段名 | 类型 | 必填 | 说明 |
|--------|------|-----|------|
| id | bigint(20) | ✅ | 自增主键 |
| ext_no | char(64) | ✅ | 字段编码(唯一) |
| content | text | ✅ | 字段内容(JSON格式) |
| risk_te_flag | varchar(11) | ❌ | 风控实时交易码(虚拟列) |
| apply_principal | bigint(11) | ❌ | 使用券前申请金额(虚拟列) |
| biz_serial | varchar(64) | ❌ | 业务流水号 |
| extension_key | varchar(64) | ❌ | 扩展键 |
| extension_value | text | ❌ | 扩展值 (JSON) |
| create_at | datetime | ✅ | 创建时间 |
| update_at | datetime | ✅ | 修改时间 |
| updated_at | timestamp | ❌ | 更新时间戳 |

**索引**:
- PRIMARY KEY: `id`
- UNIQUE KEY: `uk_ext_no` (ext_no)

**虚拟列说明**:
- `risk_te_flag`: 从JSON中提取 `$.teFlag`
- `apply_principal`: 从JSON中提取 `$.applyPrincipal`

**业务说明**:
- 采用JSON格式存储扩展信息
- 通过虚拟列提取常用字段,提高查询效率
- 与 `t_lend_apply` 等表通过 `ext_no` 关联
- 支持灵活的业务数据存储

[🔝 返回目录](#-目录)

---

## 3. 权益与流程表

### 3.1 借款权益表 (t_lend_equity)

**用途**: 记录借款订单关联的权益/福利信息

**主要字段**:

| 字段名 | 类型 | 必填 | 说明 |
|--------|------|-----|------|
| id | bigint(20) | ✅ | 自增主键 |
| uid | char(45) | ✅ | 用户 ID |
| biz_serial | varchar(64) | ✅ | 业务流水号 |
| equity_product_code | varchar(32) | ❌ | 权益产品编码 |
| order_no | varchar(64) | ❌ | 订单号 |
| equity_order_no | varchar(64) | ❌ | 权益订单号 |
| equity_value | int(11) | ❌ | 权益价值 (单位:分) |
| created_at | datetime | ✅ | 创建时间 |
| updated_at | datetime | ✅ | 更新时间 |

**索引**:
- PRIMARY KEY: `id`
- KEY: `idx_uid` (uid)
- KEY: `idx_order_no` (order_no)
- KEY: `idx_biz_serial` (biz_serial)

**业务说明**:
- 记录借款关联的权益信息
- 一个借款订单可能关联多个权益
- 用于权益订单追踪和对账

[🔝 返回目录](#-目录)

---

### 3.2 借款流程日志表 (t_lend_flow_log)

**用途**: 记录借款流程中的关键节点和操作日志,用于追踪和问题排查

**主要字段**:

| 字段名 | 类型 | 必填 | 说明 |
|--------|------|-----|------|
| id | bigint(20) | ✅ | 自增主键 |
| uid | char(45) | ✅ | 用户 ID |
| biz_serial | varchar(64) | ✅ | 业务流水号 |
| parent_biz_serial | varchar(64) | ❌ | 父业务流水号 |
| order_no | varchar(64) | ❌ | 订单号 |
| action | varchar(32) | ❌ | 操作动作 |
| asset_bank | varchar(32) | ❌ | 资方银行 |
| asset_id | varchar(32) | ❌ | 资方 ID |
| lend_amount | int(11) | ❌ | 借款金额 (单位:分) |
| stage | tinyint(4) | ❌ | 分期期数 |
| created_at | datetime | ✅ | 创建时间 |
| updated_at | datetime | ✅ | 更新时间 |

**索引**:
- PRIMARY KEY: `id`
- KEY: `idx_biz_serial` (biz_serial)
- KEY: `idx_order_no` (order_no)
- KEY: `idx_uid_created` (uid, created_at)

**业务说明**:
- 记录借款流程的每个关键节点
- 用于流程追踪和问题排查
- 按时间顺序记录操作日志

[🔝 返回目录](#-目录)

---

## 4. 日志与管理表

### 4.1 借款失败日志表 (t_lend_fail_log)

**用途**: 记录借款失败的详细信息,用于分析和统计

**主要字段**:

| 字段名 | 类型 | 必填 | 说明 |
|--------|------|-----|------|
| id | bigint(20) | ✅ | 自增主键 |
| uid | char(45) | ✅ | 用户 ID |
| order_no | varchar(64) | ✅ | 订单号 |
| biz_serial | varchar(64) | ❌ | 业务流水号 |
| asset_bank | varchar(32) | ❌ | 资方银行 |
| asset_product_id | varchar(32) | ❌ | 资方产品 ID |
| fail_reason | varchar(256) | ❌ | 失败原因 |
| fail_code | varchar(32) | ❌ | 失败代码 |
| failed_reason | varchar(256) | ❌ | 失败原因 (别名) |
| content | text | ❌ | 详细消息(可能包含完整上下文) |
| created_at | datetime | ✅ | 创建时间 |
| updated_at | datetime | ❌ | 更新时间 |

**索引**:
- PRIMARY KEY: `id`
- KEY: `idx_order_no` (order_no)

**业务说明**:
- 记录借款失败的详细信息,便于排查问题
- `content` 可能包含完整的请求/响应数据
- 用于失败原因分析和统计

[🔝 返回目录](#-目录)

---

### 4.2 通用日志表 (t_lendengine_log)

**用途**: 记录系统通用业务日志

**主要字段**:

| 字段名 | 类型 | 必填 | 说明 |
|--------|------|-----|------|
| id | int(11) | ✅ | 自增主键 |
| biz | varchar(32) | ✅ | 业务类型 |
| biz_no | varchar(45) | ✅ | 业务编号 |
| action | varchar(32) | ✅ | 动作 |
| action_msg | varchar(512) | ❌ | 动作说明 |
| ext_field | varchar(2048) | ❌ | 扩展字段 |
| created_at | datetime | ✅ | 创建时间 |
| created_by | varchar(64) | ❌ | 创建人 |

**索引**:
- PRIMARY KEY: `id`
- KEY: `idx_doc_no` (biz_no)

**业务说明**:
- 通用日志记录表
- 支持不同业务类型的日志记录
- `ext_field` 用于存储额外信息

[🔝 返回目录](#-目录)

---

### 4.3 阻断借款记录表 (t_block_lend)

**用途**: 记录被阻断的借款订单,用于人工处理和审核

**主要字段**:

| 字段名 | 类型 | 必填 | 说明 |
|--------|------|-----|------|
| id | int(11) | ✅ | 自增主键 |
| order_no | varchar(64) | ✅ | 订单号 |
| asset_bank | varchar(32) | ✅ | 资方银行 |
| asset_product_id | varchar(32) | ❌ | 资方产品 ID |
| asset_bank_biz_serial | varchar(64) | ✅ | 资方业务流水号 (唯一) |
| apply_time | datetime | ✅ | 申请时间 |
| block_status | varchar(32) | ✅ | 阻断状态 |
| block_desc | varchar(128) | ❌ | 阻断描述 |
| block_handle_type | varchar(32) | ✅ | 阻断处理类型 |
| handle_msg | varchar(128) | ❌ | 处理消息 |
| lend_source | varchar(32) | ✅ | 借款来源 |
| version_number | int(10) | ✅ | 版本号 |
| created_at | datetime | ✅ | 创建时间 |
| updated_at | datetime | ✅ | 更新时间 |
| create_by | varchar(64) | ✅ | 创建人 |
| update_by | varchar(64) | ✅ | 更新人 |

**索引**:
- PRIMARY KEY: `id`
- UNIQUE KEY: `uk_asset_bank_biz_serial` (asset_bank_biz_serial)
- KEY: `idx_order_no` (order_no)
- KEY: `idx_block_status` (block_status)
- KEY: `idx_asset_bank` (asset_bank)
- KEY: `idx_create_at` (created_at)

**业务说明**:
- 记录异常/阻断的借款订单
- 需要人工处理或特殊流程
- `block_handle_type` 定义处理方式

[🔝 返回目录](#-目录)

---

### 4.4 订单还款表 (t_order_payoff)

**用途**: 记录订单还款信息

**主要字段**:

| 字段名 | 类型 | 必填 | 说明 |
|--------|------|-----|------|
| id | bigint(20) | ✅ | 主键 |
| order_no | varchar(64) | ❌ | 订单号 |
| uid | char(45) | ❌ | 用户 ID |
| payoff_amount | int(11) | ❌ | 还款金额 |
| payoff_status | varchar(32) | ❌ | 还款状态 |
| payoff_time | datetime | ❌ | 还款时间 |
| created_at | datetime | ❌ | 创建时间 |
| updated_at | datetime | ❌ | 更新时间 |

**业务说明**:
- 记录订单还款相关信息
- 与借款记录表关联

[🔝 返回目录](#-目录)

---

## 5. 表关系

### 5.1 ER 图

```mermaid
erDiagram
    %% 核心实体定义
    t_lend_apply {
        Long id PK
        String lend_apply_no UK
        String uid
        String order_no
        String biz_serial UK
        String parent_biz_serial
        String biz_type
        String asset_bank
        String asset_product_id
        Integer lend_amount
        Byte stage
        String apply_status
        String lend_card_id
        String repay_card_id
        String coupon_id
        String ext_no
        Date apply_time
        Date created_at
    }

    t_lend_record {
        Long id PK
        String order_no UK
        String uid
        String biz_serial UK
        String biz_type
        String asset_bank
        String asset_product_id
        String lend_status
        String lend_card_id
        Integer lend_amount
        String lend_snapshot
        Date created_at
    }

    t_lend_equity {
        Long id PK
        String uid
        String biz_serial
        String order_no
        String equity_product_code
        String equity_order_no
        Integer equity_value
        Date created_at
    }

    t_lend_flow_log {
        Long id PK
        String uid
        String biz_serial
        String parent_biz_serial
        String order_no
        String action
        String asset_bank
        String asset_id
        Integer lend_amount
        Byte stage
        Date created_at
    }

    t_lend_trans {
        Long id PK
        String lend_trans_id UK
        String uid
        String order_no
        String biz_type
        String card_bank_name
        String card_no
        Date trans_time
        Integer lend_amount
        Byte total_stage
        String trans_status
        String account_type
        Date created_at
    }

    t_lend_trans_extend {
        Long id PK
        String lend_trans_id
        String key
        String value
        Date created_at
    }

    t_block_lend {
        Integer id PK
        String order_no
        String asset_bank
        String asset_product_id
        String block_status
        String block_desc
        String lend_source
        Date apply_time
        Date created_at
    }

    t_order_payoff {
        Long id PK
        String order_no
        String uid
        Integer payoff_amount
        String payoff_status
        Date payoff_time
        Date created_at
    }

    t_lend_fail_log {
        Long id PK
        String uid
        String order_no
        String biz_serial
        String fail_reason
        String fail_code
        String asset_bank
        Date created_at
    }

    t_extension {
        Long id PK
        String ext_no UK
        String biz_serial
        String extension_key
        String extension_value
        String content
        Date created_at
    }

    %% 关系定义
    t_lend_apply ||--o| t_lend_record : "成功后创建"
    t_lend_apply ||--o{ t_lend_equity : "关联权益"
    t_lend_apply ||--o{ t_lend_flow_log : "记录流程"
    t_lend_apply ||--o| t_lend_trans : "生成交易"
    t_lend_apply ||--o| t_block_lend : "被阻断时创建"
    t_lend_apply ||--o{ t_lend_fail_log : "失败时记录"
    t_lend_apply ||--o{ t_extension : "扩展信息"

    t_lend_record ||--o{ t_order_payoff : "还款记录"

    t_lend_trans ||--o{ t_lend_trans_extend : "交易扩展"
```

[🔝 返回目录](#-目录)

---

### 5.2 主要关系链路

#### 借款申请主流程

```
t_lend_apply (借款申请)
    ├─> t_lend_flow_log (流程日志) - 记录每个流程节点
    ├─> t_lend_trans (借款交易) - 创建放款交易
    ├─> t_lend_record (借款记录) - 成功后创建记录
    ├─> t_lend_equity (借款权益) - 关联权益订单
    ├─> t_block_lend (阻断借款) - 被阻断时创建
    ├─> t_lend_fail_log (失败日志) - 失败时记录
    └─> t_extension (扩展信息) - 存储扩展字段
```

#### 交易扩展链路

```
t_lend_trans (借款交易)
    └─> t_lend_trans_extend (交易扩展) - 存储扩展字段
```

[🔝 返回目录](#-目录)

---

### 5.3 关联键说明

| 关联字段 | 说明 | 使用场景 |
|---------|------|---------|
| order_no | 订单号 | 贯穿整个借款流程,连接申请、记录、交易、还款等表 |
| biz_serial | 业务流水号 | 唯一标识一次业务请求,用于追踪和关联 |
| uid | 用户 ID | 用户维度的数据关联和查询 |
| lend_apply_no | 借款申请单号 | t_lend_apply 表的唯一业务标识 |
| lend_trans_id | 交易 ID | 交易流水唯一标识 |
| ext_no | 扩展编号 | 关联扩展表存储大字段 |
| asset_bank + asset_product_id | 资方信息 | 标识资金提供方及其产品 |

[🔝 返回目录](#-目录)

---

### 5.4 数据流转

#### 1. 借款申请阶段
- 创建 `t_lend_apply` 记录
- 记录流程日志到 `t_lend_flow_log`

#### 2. 审核阶段
- 更新 `t_lend_apply.apply_status`
- 记录流程变更到 `t_lend_flow_log`
- 如被阻断,创建 `t_block_lend` 记录

#### 3. 放款阶段
- 创建 `t_lend_trans` 交易记录
- 创建 `t_lend_record` 借款记录
- 创建 `t_lend_equity` 权益记录(如有)

#### 4. 还款阶段
- 创建 `t_order_payoff` 还款记录
- 更新 `t_lend_record` 状态

#### 5. 失败处理
- 创建 `t_lend_fail_log` 失败日志
- 更新 `t_lend_apply` 状态

[🔝 返回目录](#-目录)

---

## 6. 数据字典

### 6.1 业务类型 (biz_type)

参考: [业务枚举文档 - 业务类型枚举](business-enums.md#1-业务类型枚举-biztypecode)

常用值:
- `CASH`: 现金贷
- `BALANCE_TRANSFER`: 余额代偿
- `LARGE_LOAN`: 大额贷
- `HUGE_LOAN`: 超大额贷
- `JXD`: 急现贷
- `FLASH_PAY`: 闪付
- `BUSINESS_LOAN`: 小微业主贷
- `HB_IMPREST`: 备用金
- `API_ASSET`: API重资产
- `API_LIGHT`: API轻资产

[🔝 返回目录](#-目录)

---

### 6.2 申请状态 (apply_status)

- `INIT`: 初始化
- `SUBMIT`: 已提交
- `AUDITING`: 审核中
- `AUDIT_PASS`: 审核通过
- `AUDIT_REJECT`: 审核拒绝
- `LENDING`: 放款中
- `LENT`: 已放款
- `LEND_FAIL`: 放款失败

[🔝 返回目录](#-目录)

---

### 6.3 交易状态 (trans_status)

- `INIT`: 初始化
- `PROCESSING`: 处理中
- `SUCCESS`: 成功
- `FAIL`: 失败
- `TIMEOUT`: 超时

[🔝 返回目录](#-目录)

---

### 6.4 阻断状态 (block_status)

- `PENDING`: 待处理
- `PROCESSING`: 处理中
- `RESOLVED`: 已解决
- `IGNORED`: 已忽略

[🔝 返回目录](#-目录)

---

## 7. 数据一致性保障

### 7.1 乐观锁

使用 `version_number` 字段实现乐观锁,防止并发更新冲突:

**应用表**:
- t_lend_apply
- t_lend_record
- t_lend_trans
- t_block_lend

**示例**:

```sql
UPDATE t_lend_apply
SET apply_status = 'AUDITING',
    version_number = version_number + 1
WHERE id = ? AND version_number = ?
```

[🔝 返回目录](#-目录)

---

### 7.2 唯一约束

关键业务字段设置唯一索引,防止重复数据:
- t_lend_apply.lend_apply_no
- t_lend_apply.biz_serial
- t_lend_record.order_no
- t_lend_record.biz_serial
- t_lend_trans.lend_trans_id
- t_extension.ext_no
- t_block_lend.asset_bank_biz_serial

[🔝 返回目录](#-目录)

---

### 7.3 状态机

核心表通过状态字段控制流转:
- t_lend_apply.apply_status: 申请状态
- t_lend_record.lend_status: 借款状态
- t_lend_trans.trans_status: 交易状态
- t_block_lend.block_status: 阻断状态

[🔝 返回目录](#-目录)

---

### 7.4 事务边界

- **单库操作**: 使用 Database 0 (主库) 的事务支持
- **跨库操作**: 通过 MQ 消息保证最终一致性
- **关键流程**: 使用消息队列实现可靠消息传递

[🔝 返回目录](#-目录)

---

## 8. 索引策略

### 8.1 唯一索引

用于保证数据唯一性:
- `lend_apply_no`: 申请编号
- `biz_serial`: 业务序列号
- `lend_trans_id`: 交易ID
- `ext_no`: 扩展字段编码
- `asset_bank_biz_serial`: 资方业务流水号

[🔝 返回目录](#-目录)

---

### 8.2 查询优化索引

高频查询字段:
- `uid`: 用户查询
- `order_no`: 订单查询
- `updated_at`: 时间范围查询
- `created_at`: 创建时间查询

[🔝 返回目录](#-目录)

---

### 8.3 复合索引

优化特定查询场景:
- `(order_no, asset_bank)`: 订单+资方查询
- `(uid, created_at)`: 用户+时间查询
- 避免索引覆盖不完全导致的回表

[🔝 返回目录](#-目录)

---

## 9. 性能优化

### 9.1 分区策略

**建议对大表进行分区**:
- `t_lend_apply`: 按 `created_at` 月度分区
- `t_lend_trans`: 按 `created_at` 月度分区
- `t_lend_flow_log`: 按 `created_at` 月度分区

[🔝 返回目录](#-目录)

---

### 9.2 归档策略

**历史数据归档**:
- `t_lend_apply`: 6个月前数据归档
- `t_lend_trans`: 1年前数据归档
- `t_lend_flow_log`: 保留近期日志,历史数据归档
- `t_lend_fail_log`: 定期清理旧失败日志

[🔝 返回目录](#-目录)

---

### 9.3 查询优化

**查询优化建议**:
1. **避免全表扫描**: 查询务必带上索引字段
2. **分页查询**: 使用主键或时间字段进行分页,避免深度分页
3. **读写分离**: 查询操作走从库 (Database 1)
4. **批量操作**: 使用批量插入/更新减少数据库交互
5. **缓存策略**: 热点数据使用 Redis 缓存

[🔝 返回目录](#-目录)

---

### 9.4 分表策略

目前系统未使用分表,但预留了扩展能力:

**潜在分表维度**:
- 按 uid 哈希分表 (用户维度)
- 按 created_at 日期分表 (时间维度)
- 按 biz_type 分表 (业务类型维度)

**历史数据归档**:
- 定期将旧数据迁移到 Database 3 (hbloandeal)
- 保留近期热数据在主库

[🔝 返回目录](#-目录)

---

## 10. 数据安全

### 10.1 敏感信息

**敏感字段**:
- `card_no`: 银行卡号(需脱敏展示)
- 用户个人信息(存储在扩展表JSON中)

**处理方式**:
- 敏感数据加密存储
- 日志中脱敏处理
- 严格的访问权限控制

[🔝 返回目录](#-目录)

---

### 10.2 访问控制

- 数据库凭证存储在 Vault
- 应用层权限控制
- 敏感操作审计日志
- 定期权限审查

[🔝 返回目录](#-目录)

---

## 11. 维护建议

### 定期清理

- t_lend_flow_log: 保留近期日志,历史数据归档
- t_lend_fail_log: 定期清理旧失败日志

### 监控指标

- 表大小增长趋势
- 慢查询监控
- 锁等待监控
- 主从延迟监控

### 备份策略

- 每日全量备份
- 实时 binlog 备份
- 定期备份恢复演练

[🔝 返回目录](#-目录)

---

## 扩展阅读

- [📖 文档中心](README.md) - 返回文档导航
- [🏗️ 架构设计文档](architecture.md) - 了解数据库在整体架构中的位置
- [💼 业务逻辑文档](business-logic.md) - 了解数据表如何支撑业务流程
- [🔌 API接口文档](api.md) - 了解如何通过API操作数据
- [📋 业务枚举文档](business-enums.md) - 了解各字段的枚举值定义
- [📦 业务对象文档](business-objects.md) - 了解业务对象与数据表的映射

---

**文档版本**: v1.0
**最后更新**: 2025-11-05
**维护者**: LendEngine Team

[🔝 返回顶部](#数据库设计文档)
