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
| **数据库名** | payment |
| **实例名** | dspayment |
| **读写分离** | 主库 payment（master）+ 从库 paymentSlave（slave）+ datahub 库 |
| **字符集** | utf8mb4 |

---

## 核心数据表

### 表清单

| 表名 | 说明 | 数据量 | 主键 |
|------|------|--------|------|
| payment_trans | 支付订单表 | 3.75 亿 | order_no |
| trans_log | 交易流水表 | 1.51 亿 | trans_serial |
| payment_contract_info | 协议签约信息表 | 1.71 亿 | id |
| validation_log | 验卡交易信息 | 9000 万 | id |
| sign_contract_no_log | 协议支付签约记录 | 4188 万 | id |
| trade_operate_log | 交易操作记录历史表 | 4240 万 | - |
| account_trans_info | 账户交易明细表 | 3261 万 | - |
| reconciliation_log | 对账记录 | 1601 万 | - |
| trans_log_detail | 交易明细信息 | 1320 万 | - |
| sign_log | 非协议支付签约记录 | 885 万 | - |
| payment_trans_xd | 订单信息表（小贷分片） | 785 万 | - |
| trans_log_xd | 交易流水表（小贷分片） | 771 万 | - |
| trans_share_log | 交易分账信息表 | 458 万 | id |
| trans_share_log_xd | 交易分账表（小贷分片） | 397 万 | - |
| account_electronic_bill_info | 账户回执单信息表 | 85 万 | - |
| task | 任务表 | 87 万 | - |
| credit_card_repay_trans_log | 信用卡还款交易记录 | 55 万 | - |
| account_balance_snapshot | 账户余额表 | 18 万 | - |
| bpm_trans | BPM 审批信息 | 5672 | id |
| merchant_id | 商户号配置 | - | - |
| pay_channel | 支付渠道配置 | - | - |
| biz_code_config | 业务码配置 | - | - |
| account | 账户主表 | - | - |
| account_balance_info | 账户余额 | - | - |
| account_detail | 账户详情 | - | - |
| account_log | 账户操作日志 | - | - |

---

## 表关系图

```mermaid
erDiagram
    payment_trans ||--o{ trans_log : "order_no"
    payment_trans ||--o{ trans_share_log : "trans_serial"
    payment_trans }o--|| payment_contract_info : "uid+card_no"
    sign_contract_no_log }o--|| payment_contract_info : "uid+card_no+channel"
    validation_log }o--|| payment_contract_info : "uid+card_no"
    bpm_trans }o--|| merchant_id : "biz_serial"
    reconciliation_log }o--|| trans_log : "trans_serial"
    
    payment_trans {
        bigint id
        varchar order_no PK
        varchar biz_serial UK
        varchar uid
        varchar card_no
        bigint amount
        varchar result
        varchar trans_type
        varchar third_party_channel
        varchar third_party_merch_id
        json extend
        timestamp created_at
        timestamp updated_at
    }
    
    trans_log {
        bigint id UK
        varchar trans_serial PK
        varchar order_no FK
        varchar uid
        varchar card_no
        int amount
        varchar biz_code
        varchar third_party_channel
        varchar merch_id
        varchar result
        int code
        int hb_code
        varchar biz_serial
        json extend
        datetime created_at
        datetime updated_at
    }
    
    payment_contract_info {
        bigint id PK
        varchar uid
        varchar card_no
        varchar mobile
        varchar channel
        varchar merch_id
        varchar contract_no
        varchar source
        varchar need_resign_flag
        json extend
        datetime created_at
        datetime updated_at
    }
    
    sign_contract_no_log {
        bigint id PK
        varchar uid
        varchar card_no
        varchar biz_serial
        varchar merch_id
        varchar contract_no
        varchar pre_status
        varchar status
        varchar third_party_channel
        datetime created_at
        datetime updated_at
    }
    
    trans_share_log {
        int id PK
        varchar uid
        varchar member_id
        varchar trans_serial FK
        varchar third_party_channel
        varchar biz_code
        int share_amount
        varchar share_status
        datetime created_at
    }
    
    bpm_trans {
        int id PK
        varchar biz_dimension
        varchar biz_serial
        varchar bpm_order_no UK
        varchar bpm_status
        varchar submit_status
        int edition
    }
    
    validation_log {
        bigint id PK
        varchar uid
        varchar card_no
        varchar biz_code
        varchar third_party_channel
        varchar status
        datetime created_at
    }
```

---

## 数据字典

### payment_trans（支付订单表）

**表说明**：支付系统核心订单表，记录每笔支付交易（代扣/代付/退款），数据量 3.75 亿。

| 字段名 | 类型 | 是否必填 | 说明 |
|--------|------|---------|------|
| id | bigint(20) | 是 | 自增 ID |
| order_no | varchar(128) | 是 | 支付订单号（主键） |
| biz_serial | varchar(64) | 否 | 上游业务流水号 |
| biz_code | varchar(45) | 否 | 业务 code |
| result | varchar(45) | 否 | 交易结果：SUCCESS/FAILED/UNKNOWN |
| trans_type | varchar(45) | 否 | 交易类型 |
| amount | bigint(20) | 否 | 交易金额（分） |
| uid | varchar(64) | 否 | 用户 ID |
| name | varchar(64) | 否 | 用户姓名 |
| card_no | varchar(64) | 否 | 银行卡号 |
| card_type | varchar(32) | 否 | 卡类型 |
| mobile | varchar(64) | 否 | 手机号 |
| certificate_no | varchar(45) | 否 | 身份证号 |
| async | varchar(45) | 否 | 还款类型（同步/异步） |
| third_party_channel | varchar(64) | 否 | 支付渠道 |
| third_party_merch_id | varchar(64) | 否 | 商户号 |
| third_party_merch_serial | varchar(128) | 否 | 三方交易流水号 |
| third_party_code | varchar(64) | 否 | 渠道响应码 |
| hb_code | int(11) | 否 | 还呗内部码 |
| fee | decimal(10,3) | 否 | 费率 |
| req_param | json | 否 | 请求报文 |
| extend | json | 否 | 扩展信息 |
| created_at | timestamp | 是 | 创建时间 |
| updated_at | timestamp | 是 | 更新时间 |
| finish_at | datetime | 否 | 订单完成时间 |

**索引**：

| 索引名 | 字段 | 类型 | 说明 |
|--------|------|------|------|
| PRIMARY | order_no | 主键 | 订单号主键 |
| idx_uni_biz_serial | biz_serial, trans_type | 唯一 | 业务流水号 + 交易类型唯一 |
| idx_uid | uid | 普通 | 用户查询 |
| idx_merch_serial | third_party_merch_serial | 普通 | 三方流水查询 |
| idx_created_at | created_at | 普通 | 时间范围查询 |
| idx_updated_at | updated_at | 普通 | 更新时间查询 |

**枚举值**：

| 字段 | 枚举值 | 说明 |
|------|--------|------|
| result | SUCCESS | 交易成功 |
| result | FAILED | 交易失败 |
| result | UNKNOWN | 状态未知 |
| trans_type | USER_PAY | 代扣 |
| trans_type | MERCH_PAY | 代付 |
| trans_type | REFUND | 退款 |
| trans_type | CORPORATE_MERCH_PAY | 对公代付 |
| trans_type | CREDIT_REPAY | 信用卡还款 |

---

### trans_log（交易流水表）

**表说明**：记录每次支付渠道调用的流水详情，数据量 1.51 亿。一笔订单可因渠道切换产生多条流水。

| 字段名 | 类型 | 是否必填 | 说明 |
|--------|------|---------|------|
| trans_serial | varchar(45) | 是 | 交易流水号（主键） |
| id | bigint(20) | 是 | 自增 ID（唯一键） |
| order_no | varchar(128) | 否 | 关联订单号 |
| trans_type | varchar(45) | 否 | 交易类型 |
| uid | varchar(45) | 否 | 用户 ID |
| card_no | varchar(45) | 否 | 卡号 |
| amount | int(11) | 否 | 金额（分） |
| biz_code | varchar(45) | 否 | 业务码 |
| third_party_channel | varchar(45) | 否 | 支付渠道 |
| merch_id | varchar(45) | 否 | 商户号 |
| result | varchar(45) | 否 | 结果：SUCCESS/FAILED/UNKNOWN/INIT |
| code | int(11) | 否 | 渠道响应码 |
| hb_code | int(11) | 否 | 还呗内部码 |
| biz_serial | varchar(50) | 否 | 内部业务流水号 |
| extend | json | 否 | 扩展字段 |

---

### payment_contract_info（协议签约信息表）

**表说明**：记录用户的签约关系（协议支付），数据量 1.71 亿。

| 字段名 | 类型 | 是否必填 | 说明 |
|--------|------|---------|------|
| id | bigint(20) | 是 | 主键 |
| uid | varchar(64) | 否 | 用户 ID |
| name | varchar(64) | 否 | 用户姓名 |
| card_no | varchar(64) | 否 | 银行卡号 |
| mobile | varchar(64) | 否 | 手机号 |
| channel | varchar(512) | 否 | 可用还款渠道列表 |
| merch_id | varchar(64) | 否 | 商户号 |
| contract_no | varchar(64) | 否 | 协议号 |
| source | varchar(45) | 否 | 协议号数据来源 |
| need_resign_flag | varchar(10) | 否 | 是否失效标识 |
| silent_sign_flag | varchar(10) | 否 | 是否静默签约标识 |
| extend | json | 否 | 扩展字段 |

---

### bpm_trans（BPM 审批信息表）

**表说明**：记录商户号配置变更的 BPM 审批流程信息。

| 字段名 | 类型 | 是否必填 | 说明 |
|--------|------|---------|------|
| id | int(11) | 是 | 主键 |
| biz_dimension | varchar(32) | 是 | 业务维度 |
| biz_serial | varchar(256) | 是 | 业务编号 |
| bpm_order_no | varchar(128) | 否 | BPM 工单号（唯一） |
| bpm_status | varchar(32) | 否 | 审批状态：STATUS_APPROVED/STATUS_REJECTED |
| submit_status | varchar(32) | 是 | 提交状态：SUCCESS/FAILED |
| edition | int(11) | 是 | 版本号 |

---

## 分库分表策略

### 多主体分片表

| 表名 | 分片表 | 分片策略 | 说明 |
|------|--------|---------|------|
| payment_trans | payment_trans_xd | 按主体路由 | 小贷主体数据独立存储 |
| trans_log | trans_log_xd | 按主体路由 | 小贷交易流水独立存储 |
| trans_share_log | trans_share_log_xd | 按主体路由 | 小贷分账信息独立存储 |

通过 `merchPayMulEntityDataShardingTableService` 实现还呗/小贷多主体数据路由。

---

## 数据生命周期

### 数据保留策略

| 数据类型 | 保留期限 | 归档方式 | 说明 |
|---------|---------|---------|------|
| **支付订单** | 永久 | 冷热分离 | 核心交易数据 |
| **交易流水** | 永久 | 冷热分离 | 对账必需 |
| **签约信息** | 永久 | - | 协议支付依赖 |
| **操作日志** | 定期清理 | datapurge | 通过 datapurge 组件清理 |

---

## MCP 工具查询

> 实时表结构和数据请通过 MCP 工具查询

**查询表结构**：
```
mcp__sh_database_search__list_tables_struct
  - instanceName: dspayment
  - schemaName: payment
  - tableNames: payment_trans
```

**查询表数据**：
```
mcp__sh_database_search__exec_query
  - instanceName: dspayment
  - schemaName: payment
  - queryStatement: SELECT ...
```

---

## 相关文档

- [系统概览](overview.md) - 数据规模
- [业务模型](business-model.md) - 实体关系
- [技术约束](constraints.md) - 数据库约束
