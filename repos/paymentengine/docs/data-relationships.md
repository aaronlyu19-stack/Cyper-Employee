# 数据表关系

> **维度 2.5**：核心数据表、表关系、数据字典
>
> **本文档职责**：描述数据层全貌——表清单、完整 ER 图（含字段）、数据字典、数据生命周期
>
> **不在本文档范围**：领域实体关系（不含字段） → `business-model.md`；数据库约束和技术限制 → `constraints.md`

---

## 数据库概览

| 项目 | 内容 |
|------|------|
| **数据库类型** | MySQL |
| **数据库名** | paymentengine |
| **实例名** | dspaymentcore |
| **字符集** | utf8mb4 |

---

## 核心数据表

### 表清单

| 表名 | 说明 | 数据量级 | 核心索引 |
|------|------|---------|---------|
| card_trans | 银行卡交易主表 | ~2.48 亿 | uk_biz(biz_serial), uk_trs(trans_serial), idx_uid |
| verify_info | 验证信息表 | ~1.07 亿 | uk_vfs(verify_serial), idx_trs(trans_serial), idx_uid_typ |
| contract_trans | 协议生成记录 | ~6871 万 | uk_trs_serial(trans_serial), idx_uid, idx_card_id |
| card_feature | 卡特征表 | ~2735 万 | uk_cid_ftk(card_id,feature_key), idx_uid |
| pay_trade | 支付交易信息表 | 0（新表） | uk_biz_serial, uk_pay_trade_no, idx_front_biz_no |
| pay_trans_log | 支付交易日志信息表 | ~8272 | uk_biz_serial, uk_pay_id, idx_uid |
| t_event | 事件信息表 | 0 | - |
| t_event_his | 历史事件信息表 | 0 | - |
| corporate_deposit_apply | 对公打款信息表 | 0 | - |

---

## 表关系图

```mermaid
erDiagram
    card_trans ||--o{ verify_info : "trans_serial"
    card_trans ||--o{ contract_trans : "trans_serial"
    card_trans ||--o{ card_feature : "card_id"
    pay_trade ||--o{ pay_trans_log : "biz_serial"

    card_trans {
        bigint id PK
        varchar uid
        varchar biz_serial UK
        varchar trans_serial UK
        varchar scene_code
        varchar card_no
        varchar card_type
        varchar asset_bank
        varchar trans_type
        varchar trans_channel
        varchar trans_status
        varchar card_id
        int edtion
        timestamp created_at
        timestamp updated_at
    }

    verify_info {
        bigint id PK
        varchar verify_serial UK
        varchar trans_serial FK
        varchar uid
        varchar verify_type
        varchar verify_status
        varchar verify_token
        varchar trans_channel
        varchar asset_bank
        int edition
        timestamp created_at
        timestamp updated_at
    }

    contract_trans {
        bigint id PK
        varchar trans_serial UK
        varchar contract_serial
        varchar uid
        varchar card_id
        varchar card_no
        varchar scene_type
        varchar contract_status
        tinyint blocked
        tinyint notify_result
        datetime created_at
        datetime updated_at
    }

    card_feature {
        bigint id PK
        varchar uid
        varchar card_id
        varchar feature_key
        varchar feature_value
        int feature_level
        int edition
        timestamp created_at
        timestamp updated_at
    }

    pay_trade {
        bigint id PK
        varchar biz_serial UK
        varchar pay_trade_no UK
        varchar front_biz_no
        varchar uid
        varchar pay_biz_type
        int amount
        varchar handle_status
        int edition
        datetime created_at
        datetime updated_at
    }

    pay_trans_log {
        bigint id PK
        varchar biz_serial UK
        varchar pay_id UK
        varchar uid
        varchar pay_type
        int amount
        varchar status
        varchar result
        datetime created_at
        datetime updated_at
    }
```

---

## 数据字典

### card_trans（银行卡交易主表）

**表说明**：记录所有银行卡绑定、解绑、默认卡设置等操作的交易流水。系统核心表。

| 字段名 | 类型 | 是否必填 | 说明 |
|--------|------|---------|------|
| id | bigint(20) | 是 | 主键 |
| uid | varchar(64) | 是 | 用户标识 |
| biz_serial | varchar(64) | 是 | 业务流水号（外部传入，唯一） |
| trans_serial | varchar(64) | 是 | 交易流水号（内部生成，唯一） |
| scene_code | varchar(32) | 是 | 场景码 |
| sub_scene_code | varchar(32) | 否 | 子场景码 |
| bank_code | varchar(16) | 否 | 银行编号 |
| card_no | varchar(32) | 否 | 银行卡号 |
| card_type | varchar(16) | 是 | 银行卡类型（DEBIT:储蓄卡 CREDIT:信用卡） |
| user_name | varchar(64) | 否 | 持卡人姓名 |
| certificate_type | varchar(16) | 否 | 持卡人证件类型 |
| certificate_no | varchar(64) | 否 | 持卡人证件编号 |
| bank_mobile | varchar(16) | 否 | 银行预留手机号 |
| asset_bank | varchar(32) | 是 | 资金方 |
| asset_id | varchar(32) | 否 | 资金包 |
| trans_type | varchar(32) | 是 | 交易类型（BIND_CARD/UNBIND_CARD等） |
| sub_trans_type | varchar(32) | 否 | 子交易类型 |
| trans_channel | varchar(16) | 是 | 交易渠道 |
| pay_channel | varchar(16) | 否 | 支付渠道 |
| system_no | varchar(32) | 是 | 卡所属渠道 |
| busi_type | varchar(32) | 是 | 业务类型 |
| trans_status | varchar(16) | 是 | 交易状态 |
| status_desc | varchar(64) | 否 | 状态描述 |
| trans_tag | varchar(32) | 否 | 子状态标记 |
| card_id | varchar(64) | 否 | 银行卡 ID（绑卡成功后回填） |
| bind_serial | varchar(64) | 否 | 卡系统绑卡流水号 |
| bank_name | varchar(256) | 否 | 银行名称 |
| outer_order_no | varchar(64) | 否 | 合作方唯一流水号 |
| request_source | varchar(64) | 是 | 请求来源系统名称 |
| hb_code | int(11) | 否 | 还呗 Code |
| edtion | int(11) | 是 | 版本号（乐观锁） |
| ext_info | json | 否 | 扩展域 |
| submit_at | timestamp | 否 | 提交时间 |
| finished_at | timestamp | 否 | 完成时间 |
| created_at | timestamp | 是 | 创建时间 |
| updated_at | timestamp | 是 | 更新时间 |

**索引**：

| 索引名 | 字段 | 类型 | 说明 |
|--------|------|------|------|
| PRIMARY | id | 主键 | 主键索引 |
| uk_biz | biz_serial | 唯一 | 业务流水号唯一，幂等保证 |
| uk_trs | trans_serial | 唯一 | 交易流水号唯一 |
| idx_uid | uid | 普通 | 用户维度查询 |
| idx_upd_sts | updated_at, trans_status | 普通 | 按更新时间+状态查询 |
| idx_crt_typ | created_at, trans_type | 普通 | 按创建时间+类型查询 |

**枚举值**：

| 字段 | 枚举值 | 说明 |
|------|--------|------|
| trans_type | BIND_CARD | 绑卡 |
| trans_type | UNBIND_CARD | 解绑 |
| trans_type | DEFAULT_CARD | 默认卡 |
| trans_type | PARTNER_BIND_CARD | 合作方绑卡 |
| trans_channel | PAYMENT | 支付渠道 |
| trans_channel | VCODE | 验证码渠道 |
| trans_channel | DOCKING | 对接渠道 |
| card_type | DEBIT | 储蓄卡 |
| card_type | CREDIT | 信用卡 |

---

### verify_info（验证信息表）

**表说明**：记录绑卡过程中短信验证码等验证信息。

| 字段名 | 类型 | 是否必填 | 说明 |
|--------|------|---------|------|
| id | bigint(20) | 是 | 主键 |
| verify_serial | varchar(64) | 是 | 验证流水号（唯一） |
| trans_serial | varchar(64) | 是 | 关联交易流水号 |
| uid | varchar(64) | 是 | 用户标识 |
| verify_type | varchar(32) | 是 | 验证类型 |
| verify_token | varchar(64) | 否 | 验证序列号 |
| verify_status | varchar(32) | 是 | 验证状态 |
| trans_channel | varchar(32) | 是 | 发码渠道 |
| asset_bank | varchar(16) | 是 | 资金方 |
| asset_id | varchar(32) | 否 | 资金包 |
| verify_code | varchar(32) | 否 | 验证值 |
| verify_msg | varchar(255) | 否 | 验证描述 |
| edition | int(11) | 是 | 版本控制 |

---

### contract_trans（协议生成记录）

**表说明**：记录绑卡协议、实名协议的生成流水。

**枚举值**：

| 字段 | 枚举值 | 说明 |
|------|--------|------|
| contract_status | INIT | 初始状态 |
| contract_status | PRE_REAL_NAME | 待实名 |
| contract_status | REAL_NAME_FAIL | 实名未通过 |
| contract_status | PROCESSING | 生成中 |
| contract_status | SUCCESS | 成功 |
| contract_status | FAIL | 失败 |
| blocked | 0 | 不阻塞流程 |
| blocked | 1 | 阻塞流程 |
| notify_result | 0 | 未推送客户中心 |
| notify_result | 1 | 已推送客户中心 |

---

### card_feature（卡特征表）

**表说明**：存储银行卡维度的扩展属性（如默认卡标记、排序优先级等），通过 feature_key/feature_value 实现 KV 模式。

---

### pay_trade（支付交易信息表）

**表说明**：支付交易记录（积分支付、余额支付等），金额单位为分。

**枚举值**：

| 字段 | 枚举值 | 说明 |
|------|--------|------|
| handle_status | INIT | 初始 |
| handle_status | PROCESSING | 处理中 |
| handle_status | SUCCESS | 成功 |
| handle_status | PART_SUCCESS | 部分成功 |
| handle_status | FAILURE | 失败 |
| handle_status | INIT_ABORT | 已作废 |
| pay_biz_type | POINT | 积分支付 |
| pay_biz_type | ACCOUNT | 余额支付 |
| pay_biz_type | MERCH_PAY | 商户支付 |
| pay_biz_type | USER_PAY | 用户支付 |
| pay_biz_type | WECHAT | 微信支付 |
| pay_biz_type | ALIPAY | 支付宝支付 |

---

### pay_trans_log（支付交易日志信息表）

**表说明**：支付交易的操作日志，记录每次支付请求的参数和结果。

**枚举值**：

| 字段 | 枚举值 | 说明 |
|------|--------|------|
| status | INIT | 初始化 |
| status | DONE | 已完成 |
| status | CANCEL | 已取消 |
| result | SUCCESS | 成功 |
| result | FAILED | 失败 |
| result | NOT_FOUND | 不存在 |

---

## 分库分表策略

没有。本系统不使用分库分表，所有表位于单库 `paymentengine` 中。定时 Job 使用 `id % shardingTotal = shardingItem` 模式实现任务分片，但不影响表结构。

---

## 数据生命周期

没有。未发现明确的数据归档或清理策略，所有交易记录永久保留。

---

## MCP 工具查询

> 实时表结构和数据请通过 MCP 工具查询

**查询表结构**：
```
mcp__sh_database_search__list_tables_struct
  - instanceName: dspaymentcore
  - schemaName: paymentengine
  - tableNames: card_trans,verify_info,contract_trans,card_feature,pay_trade,pay_trans_log
```

**查询表数据**：
```
mcp__sh_database_search__exec_query
  - instanceName: dspaymentcore
  - schemaName: paymentengine
  - queryStatement: SELECT ...
```

---

## 相关文档

- [系统概览](overview.md) - 数据规模
- [业务模型](business-model.md) - 实体关系
- [技术约束](constraints.md) - 数据库约束
