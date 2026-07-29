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
| **数据库类型** | MySQL + TiDB |
| **数据库名** | lendengine（主库/从库/TiDB）、hbloandeal（历史库） |
| **实例名** | dslendengine |
| **字符集** | utf8mb4 |
| **排序规则** | utf8mb4_general_ci |

---

## 核心数据表

### 表清单

| 表名 | 说明 | 数据量级 | 核心索引 |
|------|------|---------|---------|
| t_lend_apply | 借款申请表 | ~1.5 亿 | uk_biz_serial, idx_uid, idx_order_no |
| t_lend_record | 放款记录表 | ~1 亿 | uk_biz_serial, idx_uid, idx_order_no |
| t_extension | 大字段信息表 | ~1.6 亿 | uk_biz_serial |
| t_lend_trans | 借款交易表 | ~5100 万 | uk_lend_trans_id, idx_uid, idx_order_no |
| t_lend_fail_log | 失败日志表 | ~4700 万 | idx_uid, idx_order_no |
| contract_trans | 协议生成流水表 | ~4700 万 | uk_req_serial, idx_biz_serial, idx_uid |
| contract_trans_param | 协议生成参数表 | ~3.7 亿 | 关联 contract_trans |
| t_lend_flow_log | 放款流程记录表 | ~4400 万 | idx_biz_serial, idx_uid |
| t_lendengine_log | 通用日志表 | ~4200 万 | idx_doc_no |
| pending_lend_request | 预借款交易流水表 | ~3000 万 | idx_uid, idx_order_no |
| t_lend_trans_extend | 交易扩展表 | ~2400 万 | 关联 t_lend_trans |
| lend_ip_proxy | 借款 IP 代理表 | ~1700 万 | idx_uid, idx_biz_serial |
| t_order_payoff | 订单结清表 | ~1000 万 | idx_order_no |
| t_oss_log | OSS 上传记录表 | ~900 万 | - |
| t_lend_equity | 权益借款表 | ~620 万 | idx_biz_serial, idx_uid |
| t_event | 异步事件表 | ~21 万 | idx_event_no |
| t_event_his | 事件历史表 | ~62 万 | 同 t_event |
| t_lend_split_record | 拆借记录表 | ~45 万 | idx_biz_serial |
| t_block_lend | 风险阻断表 | ~7.6 万 | idx_order_no |
| t_lend_route_log | 路由日志表 | ~15 万 | - |
| t_lend_hold_config | Hold 账配置表 | 367 | uk_asset_id_index |
| t_lend_fuse_config | 熔断配置表 | 331 | uk_asset_id_index |
| t_lend_reserve_config | 预约信息表 | ~5400 | - |
| t_lend_fuse_log | 熔断操作记录表 | ~4900 | - |
| t_lend_hold_log | Hold 账操作记录表 | ~7100 | - |

> 其余表（bf_flow_info_pre、bf_process_info_pre、lendengine_data_temp 等）为预发环境或临时表，数据量为 0。

---

## 表关系图

```mermaid
erDiagram
    t_lend_apply ||--o{ t_lend_record : "biz_serial"
    t_lend_apply ||--|| t_extension : "biz_serial"
    t_lend_apply ||--o{ t_lend_flow_log : "biz_serial"
    t_lend_apply ||--o{ t_lend_fail_log : "order_no"
    t_lend_apply ||--o{ t_lend_equity : "biz_serial"
    t_lend_apply ||--o{ t_block_lend : "order_no"
    t_lend_apply ||--o{ contract_trans : "biz_serial"
    t_lend_apply ||--o{ lend_ip_proxy : "biz_serial"
    t_lend_apply ||--o{ t_event : "biz_serial"
    t_lend_apply ||--o| pending_lend_request : "order_no"
    t_lend_record ||--|| t_lend_trans : "order_no"
    t_lend_record ||--o| t_order_payoff : "order_no"
    t_lend_trans ||--o{ t_lend_trans_extend : "lend_trans_id"
    contract_trans ||--o{ contract_trans_param : "req_serial"

    t_lend_apply {
        bigint id PK
        varchar lend_apply_no UK
        varchar uid
        varchar order_no
        varchar biz_serial UK
        varchar parent_biz_serial
        varchar biz_type
        varchar apply_status
        int lend_amount
        varchar asset_bank
        varchar asset_product_id
        tinyint stage
        decimal fee_rate
        varchar coupon_id
        datetime created_at
        datetime updated_at
    }

    t_lend_record {
        bigint id PK
        varchar biz_serial UK
        varchar uid
        varchar order_no
        varchar biz_type
        varchar asset_bank
        varchar asset_product_id
        varchar lend_status
        int lend_amount
        text lend_snapshot
        datetime created_at
        datetime updated_at
    }

    t_lend_trans {
        bigint id PK
        varchar lend_trans_id UK
        varchar uid
        varchar order_no
        varchar biz_type
        varchar trans_status
        int lend_amount
        tinyint total_stage
        datetime trans_time
        datetime created_at
        datetime updated_at
    }

    t_extension {
        bigint id PK
        varchar biz_serial UK
        text content
        datetime created_at
        datetime updated_at
    }
```

---

## 数据字典

### t_lend_apply（借款申请表）

**表说明**：借款申请主表，记录用户每次借款申请的全生命周期数据，是系统最核心的表。

| 字段名 | 类型 | 长度 | 是否必填 | 默认值 | 说明 |
|--------|------|------|---------|--------|------|
| id | bigint | 20 | 是 | 自增 | 主键 |
| lend_apply_no | varchar | 64 | 否 | - | 借款申请编号 |
| uid | varchar | 50 | 是 | - | 用户 ID |
| order_no | varchar | 50 | 否 | - | 订单号 |
| parent_biz_serial | varchar | 64 | 否 | - | 父业务流水号 |
| biz_serial | varchar | 64 | 否 | - | 业务流水号 |
| biz_type | varchar | 20 | 否 | - | 业务类型 |
| lend_type | varchar | 20 | 否 | - | 借款类型 |
| lend_card_id | varchar | 20 | 否 | - | 放款卡 ID |
| repay_card_id | varchar | 20 | 否 | - | 还款卡 ID |
| asset_product_id | varchar | 50 | 否 | - | 资方产品 ID |
| asset_bank | varchar | 50 | 否 | - | 资方编码 |
| apply_time | datetime | - | 否 | - | 申请时间 |
| apply_status | varchar | 20 | 否 | - | 申请状态 |
| lend_amount | int | 11 | 否 | - | 借款金额（分） |
| stage | tinyint | 4 | 否 | - | 借款期数 |
| source | varchar | 20 | 否 | - | 来源 |
| channel | varchar | 20 | 否 | - | 渠道 |
| interest_type | varchar | 20 | 否 | - | 利率类型 |
| fee_rate | decimal | 16,8 | 否 | - | 费率 |
| lend_fee_rate | decimal | 16,8 | 否 | - | 放款费率 |
| customer_irr | decimal | 16,8 | 否 | - | 客户 IRR |
| coupon_id | varchar | 128 | 否 | - | 优惠券 ID |
| coupon_type | varchar | 20 | 否 | - | 优惠券类型 |
| biz_type_tag | varchar | 20 | 否 | - | 业务类型标签 |
| hold_time | datetime | - | 否 | - | Hold 账到期时间 |
| cut_line_mode | varchar | 20 | 否 | - | 断直连模式 |
| account_type | varchar | 20 | 否 | - | 账户类型 |
| ext_no | varchar | 64 | 否 | - | 扩展编号 |
| cus_order_no | varchar | 64 | 否 | - | 客户订单号 |
| status_desc | varchar | 256 | 否 | - | 状态描述 |
| version_number | int | 11 | 否 | - | 乐观锁版本号 |
| created_at | datetime | - | 是 | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | datetime | - | 是 | CURRENT_TIMESTAMP | 更新时间 |
| create_by | varchar | 64 | 否 | - | 创建人 |
| update_by | varchar | 64 | 否 | - | 更新人 |

**索引**：

| 索引名 | 字段 | 类型 | 说明 |
|--------|------|------|------|
| PRIMARY | id | 主键 | 主键索引 |
| uk_biz_serial | biz_serial | 唯一 | 业务流水号唯一 |
| idx_uid | uid | 普通 | 用户查询 |
| idx_order_no | order_no | 普通 | 订单查询 |
| idx_updated_at | updated_at | 普通 | 时间范围查询 |
| idx_parent_biz_serial | parent_biz_serial | 普通 | 父流水查询 |

**枚举值**：

| 字段 | 枚举值 | 说明 |
|------|--------|------|
| apply_status | init | 初始 |
| apply_status | confirmed | 已确认 |
| apply_status | crediting | 授信中 |
| apply_status | auditing | 审核中 |
| apply_status | audited | 审核通过 |
| apply_status | rejected | 审核拒绝（终态） |
| apply_status | signing | 签约中 |
| apply_status | lending | 放款中 |
| apply_status | lent | 已放款（终态） |
| apply_status | lendFailed | 放款失败（终态） |
| apply_status | canceled | 已取消（终态） |
| apply_status | pushHold | 推单 hold 帐 |
| apply_status | equityHold | 权益 hold 账 |
| apply_status | lendHold | 借款 hold 帐 |
| apply_status | payoff | 结清（终态） |
| biz_type | CASH | 现金贷（重资产） |
| biz_type | API_LIGHT | 轻资产 |
| biz_type | TT_CASH | 轻资产（头条现金贷） |

---

### t_lend_record（放款记录表）

**表说明**：记录每笔借款的资方放款执行情况，一次借款申请在重路由场景下可产生多条放款记录。

| 字段名 | 类型 | 长度 | 是否必填 | 默认值 | 说明 |
|--------|------|------|---------|--------|------|
| id | bigint | 20 | 是 | 自增 | 主键 |
| biz_type | varchar | 20 | 否 | - | 业务类型 |
| uid | varchar | 50 | 是 | - | 用户 ID |
| order_no | varchar | 50 | 否 | - | 订单号 |
| biz_serial | varchar | 64 | 否 | - | 业务流水号 |
| asset_bank | varchar | 50 | 否 | - | 资方编码 |
| asset_product_id | varchar | 50 | 否 | - | 资方产品 ID |
| lend_status | varchar | 20 | 否 | - | 放款状态 |
| lend_amount | int | 11 | 否 | - | 放款金额（分） |
| lend_snapshot | text | - | 否 | - | 放款快照（JSON） |
| fund_tag | varchar | 50 | 否 | - | 资金标签 |
| lend_card_id | varchar | 20 | 否 | - | 放款卡 ID |
| status_desc | varchar | 256 | 否 | - | 状态描述 |
| version_number | int | 11 | 否 | - | 乐观锁版本号 |
| created_at | datetime | - | 是 | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | datetime | - | 是 | CURRENT_TIMESTAMP | 更新时间 |

**枚举值**：

| 字段 | 枚举值 | 说明 |
|------|--------|------|
| lend_status | init | 初始化 |
| lend_status | dockingAuditing | 资方审核中 |
| lend_status | dockingAudited | 资方审核通过 |
| lend_status | dockingRejected | 资方审核拒绝（终态） |
| lend_status | lending | 放款中 |
| lend_status | lent | 已放款（终态） |
| lend_status | lendFailed | 放款失败（终态） |

---

### t_lend_trans（借款交易表）

**表说明**：记录借款交易执行结果，与 t_lend_record 一一对应。

| 字段名 | 类型 | 长度 | 是否必填 | 默认值 | 说明 |
|--------|------|------|---------|--------|------|
| id | bigint | 20 | 是 | 自增 | 主键 |
| lend_trans_id | varchar | 64 | 是 | - | 交易 ID |
| uid | varchar | 50 | 是 | - | 用户 ID |
| order_no | varchar | 50 | 否 | - | 订单号 |
| biz_type | varchar | 20 | 否 | - | 业务类型 |
| card_bank_name | varchar | 50 | 否 | - | 放款卡银行名称 |
| card_no | varchar | 50 | 否 | - | 放款卡号（加密） |
| trans_status | varchar | 20 | 否 | - | 交易状态 |
| trans_time | datetime | - | 否 | - | 交易时间 |
| lend_amount | int | 11 | 否 | - | 放款金额（分） |
| total_stage | tinyint | 4 | 否 | - | 总期数 |
| trans_status_desc | varchar | 256 | 否 | - | 交易状态描述 |
| account_type | varchar | 20 | 否 | - | 账户类型 |
| version_number | int | 11 | 否 | - | 乐观锁版本号 |
| created_at | datetime | - | 是 | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | datetime | - | 是 | CURRENT_TIMESTAMP | 更新时间 |

**枚举值**：

| 字段 | 枚举值 | 说明 |
|------|--------|------|
| trans_status | LEND_SUCCESS | 借款成功（终态） |
| trans_status | LEND_UNKNOWN | 借款处理中 |
| trans_status | LEND_FAILED | 借款失败（终态） |

---

### t_extension（大字段信息表）

**表说明**：存储借款申请的扩展 JSON 数据（路由结果、试算结果等大字段），与 t_lend_apply 通过 biz_serial 一一关联。

| 字段名 | 类型 | 长度 | 是否必填 | 默认值 | 说明 |
|--------|------|------|---------|--------|------|
| id | bigint | 20 | 是 | 自增 | 主键 |
| biz_serial | varchar | 64 | 是 | - | 业务流水号 |
| content | mediumtext | - | 否 | - | 扩展内容（JSON） |
| created_at | datetime | - | 是 | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | datetime | - | 是 | CURRENT_TIMESTAMP | 更新时间 |

---

## 分库分表策略

没有。本系统采用单库设计，未使用 ShardingSphere 等分库分表中间件。大表通过 TiDB 冷热分离方案处理：

| 表名 | 策略 | 说明 |
|------|------|------|
| t_lend_apply | TiDB 冷备 | 历史数据通过 Database 4（TiDB）查询，主库只保留热数据 |
| t_extension | TiDB 冷备 | 同上 |
| t_lend_record | TiDB 冷备 | 同上 |

---

## 数据生命周期

### 数据保留策略

| 数据类型 | 保留期限 | 归档方式 | 说明 |
|---------|---------|---------|------|
| 借款申请数据（t_lend_apply） | 永久 | TiDB 冷热分离 | 热数据在 MySQL，冷数据查 TiDB |
| 放款记录（t_lend_record） | 永久 | TiDB 冷热分离 | 同上 |
| 大字段扩展（t_extension） | 永久 | TiDB 冷热分离 | 同上 |
| 异步事件（t_event） | 迁移至历史表 | t_event → t_event_his | 处理完成后迁移 |
| 通用日志（t_lendengine_log） | 永久 | 无归档 | 持续增长 |
| 临时表 | 使用后清理 | 手动清理 | 如 t_lend_fix_orders_temp_0708 |

---

## 数据迁移

> DDL 变更规则、审批流程见 [约束 - 数据库变更](constraints.md#数据库变更)

---

## MCP 工具查询

> 实时表结构和数据请通过 MCP 工具查询

**查询表结构**：
```
mcp__sh_database_search__list_tables_struct
  - instanceName: dslendengine
  - schemaName: lendengine
  - tableNames: t_lend_apply,t_lend_record
```

**查询表数据**：
```
mcp__sh_database_search__exec_query
  - instanceName: dslendengine
  - schemaName: lendengine
  - queryStatement: SELECT * FROM t_lend_apply WHERE uid = 'xxx' LIMIT 10
```

---

## 相关文档

- [系统概览](overview.md) - 数据规模
- [业务模型](business-model.md) - 实体关系
- [技术约束](constraints.md) - 数据库约束
