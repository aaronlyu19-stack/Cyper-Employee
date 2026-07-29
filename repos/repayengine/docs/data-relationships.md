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
| **数据库名** | repayengine（主业务库）、repayenginejob（Job 库）、calendar（日历库） |
| **字符集** | utf8mb4 |
| **排序规则** | utf8mb4_general_ci |

**多数据源架构**：

| 数据源编号 | 用途 | Mapper 包路径 | 读写模式 |
|-----------|------|--------------|---------|
| databases[0] | Trade Master（主业务读写） | `repository.mapper` | 读写 |
| databases[1] | Job Slave（Job 从库） | `repository.slaver.mapper` | 只读 |
| databases[2] | Job Master（Job 主库） | `repository.master.mapper` | 读写 |
| databases[3] | Trade Slave（主业务从库） | `repository.slaveMapper` | 只读（事务禁用） |
| databases[4] | Calendar（日历库） | `repository.calendar.mapper` | 只读 |

---

## 核心数据表

### 表清单

| 表名 | 说明 | 核心索引 |
|------|------|---------|
| repay_apply | 还款申请主表 | repay_apply_no（唯一）、uid、biz_serial |
| repayment_bill | 还款单表 | repayment_bill_no（唯一）、repay_apply_no、uid |
| deduct_bill | 扣款单表 | deduct_bill_no（唯一）、repay_apply_no、repayment_bill_no |
| repayment_income_bill | 还款入账单表 | income_bill_no、repay_apply_no、repayment_bill_no |
| repay_apply_pay_item | 还款申请支付项表 | repay_apply_no |
| repay_apply_stage_plan_item | 还款申请分期计划项表 | repay_apply_no |
| repayment_pay_item | 还款支付项表 | repayment_bill_no |
| repayment_stage_plan_item | 还款分期计划项表 | repayment_bill_no |
| rebate_bill | 优惠返现单表 | rebate_bill_no（唯一）、repay_apply_no、uid |
| refund_bill | 退款单表 | refund_bill_no（唯一）、repay_apply_no、uid |
| repay_trial_bill | 还款试算单表 | repay_trial_bill_no（唯一）、repay_apply_no |
| clearing_bill | 清算单表 | clearing_bill_no（唯一）、repay_apply_no |
| income_bill | 入账单表（旧） | uid、repay_apply_no |
| t_event | 事件表 | event_no、event_type、biz_serial |
| t_event_his | 事件历史表（归档） | 同 t_event |
| repay_apply_dts_a | 还款申请分布式事务表 | - |
| deduct_bill_dts_a | 扣款单分布式事务表 | - |
| repay_arch_user | 已归档用户记录表 | uid |

---

## 表关系图

```mermaid
erDiagram
    repay_apply ||--o{ repayment_bill : "repay_apply_no"
    repay_apply ||--o{ repay_apply_pay_item : "repay_apply_no"
    repay_apply ||--o{ repay_apply_stage_plan_item : "repay_apply_no"
    repay_apply ||--o| repay_trial_bill : "repay_apply_no"
    repayment_bill ||--o{ deduct_bill : "repayment_bill_no"
    repayment_bill ||--o{ repayment_income_bill : "repayment_bill_no"
    repayment_bill ||--o{ repayment_pay_item : "repayment_bill_no"
    repayment_bill ||--o{ repayment_stage_plan_item : "repayment_bill_no"
    repayment_bill ||--o{ rebate_bill : "repayment_bill_no"
    repayment_bill ||--o{ refund_bill : "repayment_bill_no"
    repayment_bill ||--o{ clearing_bill : "repayment_bill_no"

    repay_apply {
        bigint id PK
        varchar repay_apply_no UK
        varchar uid
        varchar biz_serial
        varchar repay_type
        varchar repay_status
        varchar repay_way
        int repay_amount
        int repay_success_amount
        int repay_failure_amount
        varchar repay_lock_serial
        int edtion
        datetime create_at
        datetime update_at
    }

    repayment_bill {
        bigint id PK
        varchar repayment_bill_no UK
        varchar repay_apply_no FK
        varchar uid
        varchar repay_type
        varchar repayment_bill_type
        int repay_amount
        int left_deduct_amount
        varchar repay_status
        boolean repay_by_seq
        int edtion
        datetime create_at
        datetime update_at
    }

    deduct_bill {
        bigint id PK
        varchar deduct_bill_no UK
        varchar repay_apply_no FK
        varchar repayment_bill_no FK
        varchar uid
        varchar deduct_bill_type
        varchar pay_type
        varchar pay_channel
        int deduct_amount
        int real_deduct_amount
        varchar deduct_status
        int deduct_seq_no
        int edtion
        datetime create_at
        datetime update_at
    }

    repayment_income_bill {
        bigint id PK
        varchar income_bill_no
        varchar repay_apply_no FK
        varchar repayment_bill_no FK
        varchar uid
        varchar income_type
        varchar income_status
        varchar synch_status
        int income_seq_no
        datetime created_at
        datetime updated_at
    }

    repay_apply_pay_item {
        bigint id PK
        varchar repay_apply_no FK
        varchar pay_type
        varchar pay_instrument_no
        int pay_amount
        datetime create_at
        datetime update_at
    }

    repay_apply_stage_plan_item {
        bigint id PK
        varchar repay_apply_no FK
        varchar stage_plan_no
        smallint stage_no
        varchar stage_order_no
        int amount
        datetime create_at
        datetime update_at
    }

    rebate_bill {
        bigint id PK
        varchar rebate_bill_no UK
        varchar repay_apply_no FK
        varchar repayment_bill_no FK
        varchar uid
        varchar rebate_type
        int rebate_amount
        varchar rebate_status
        int edtion
        datetime created_at
        datetime updated_at
    }

    refund_bill {
        bigint id PK
        varchar refund_bill_no UK
        varchar repay_apply_no FK
        varchar repayent_bill_no FK
        varchar uid
        varchar refund_type
        int refund_amount
        varchar refund_status
        int edtion
        datetime create_at
        datetime update_at
    }

    clearing_bill {
        bigint id PK
        varchar clearing_bill_no UK
        varchar repay_apply_no FK
        varchar repayment_bill_no FK
        varchar uid
        varchar clearing_system
        bigint total_amount
        varchar split_profits_type
        varchar split_biz_type
        int edition
        datetime created_at
        datetime updated_at
    }

    repay_trial_bill {
        bigint id PK
        varchar repay_trial_bill_no UK
        varchar repay_apply_no FK
        varchar uid
        varchar repay_way
        varchar repay_category
        varchar early_settle
        bigint trial_result_amount
        text trial_request
        text trial_result_component
        int edition
        datetime created_at
        datetime updated_at
    }
```

---

## 数据字典

### repay_apply（还款申请表）

**表说明**：还款业务核心主表，记录每次还款请求的完整信息和状态

**枚举值**：

| 字段 | 枚举值 | 说明 |
|------|--------|------|
| repay_status | INIT | 还款处理中 |
| repay_status | INIT_ABORT | 还款提交失败 |
| repay_status | PRE_LOCK | 还款待扣款 |
| repay_status | PROCESSING | 还款扣款中 |
| repay_status | SUCCESS | 还款成功 |
| repay_status | PART_SUCCESS | 部分还款成功 |
| repay_status | FAILURE | 还款失败 |
| repay_type | BY_STAGE_PLAN | 分期制 |
| repay_type | BY_AMOUNT | 账期制 |
| repay_way | AUTO_DEDUCT | 系统自动扣款 |
| repay_way | MANUAL_REPAY | 用户主动还款 |
| repay_way | MANUAL_DEDUCT | 手动代扣 |
| repay_way | AO_OFFLINE | 线下还款 |

### deduct_bill（扣款单表）

**表说明**：还款单拆分出的扣款执行记录，每个扣款单对应一种支付工具的一次扣款操作

**枚举值**：

| 字段 | 枚举值 | 说明 |
|------|--------|------|
| deduct_status | INIT | 已创建 |
| deduct_status | PRE_DEDUCT | 待扣款 |
| deduct_status | DEDUCTING | 扣款中 |
| deduct_status | DEDUCT_SUCCESS | 扣款成功 |
| deduct_status | DEDUCT_FAILED | 扣款失败 |
| deduct_status | RECORD_SUCCESS | 入账成功 |
| deduct_status | RECORD_FAILED | 入账失败 |
| deduct_status | ABORTED | 已作废 |
| pay_type | DEBIT_CARD | 银行卡代扣 |
| pay_type | WECHAT_PAY | 微信支付 |
| pay_type | ALIPAY_SDK | 支付宝 SDK |
| pay_type | ALIPAY_API | 支付宝 API |
| pay_type | OVER_PAY | 溢缴款 |
| pay_type | COUPON_PAY | 优惠券抵扣 |
| pay_type | AO_OFFLINE_PAY | 数禾线下支付 |
| pay_type | BGW_OFFLINE_PAY | 银行网关 |
| pay_type | FUND_OFFLINE_PAY | 资方线下支付 |
| pay_type | TOUTIAO_PAY | 头条支付 |
| pay_type | SYSTEM_PAY | 系统支付 |
| pay_type | DEDUCT_PAY | 代扣支付 |
| pay_type | ZHONGYUAN_PAY | 中原支付 |

### repayment_income_bill（还款入账单表）

**表说明**：扣款成功后调用 LoanCore 进行入账的记录

**枚举值**：

| 字段 | 枚举值 | 说明 |
|------|--------|------|
| income_status | INIT | 待入账 |
| income_status | INCOMING | 入账中 |
| income_status | INCOME_SUCCESS | 入账成功 |
| income_status | INCOME_FAILED | 入账失败 |
| income_status | ABORTED | 已作废 |

### rebate_bill（优惠返现单表）

**表说明**：还款成功后的优惠券返现记录

**枚举值**：

| 字段 | 枚举值 | 说明 |
|------|--------|------|
| rebate_status | INIT | 待返现 |
| rebate_status | PRE_REBATE | 锁定 |
| rebate_status | REBATING | 返现处理中 |
| rebate_status | REBATE_SUCCESS | 返现成功 |
| rebate_status | REBATE_FAILED | 返现失败 |
| rebate_status | ABORTED | 废弃 |

### refund_bill（退款单表）

**表说明**：提前结清后的退款记录

**枚举值**：

| 字段 | 枚举值 | 说明 |
|------|--------|------|
| refund_status | INIT | 初始 |
| refund_status | PRE_REFUND | 待退款 |
| refund_status | REFUNDING | 退款处理中 |
| refund_status | REFUND_SUCCESS | 退款成功 |
| refund_status | REFUND_FAILED | 退款失败 |
| refund_status | ABORTED | 废弃 |

### t_event（事件表）

**表说明**：异步事件驱动处理的事件记录表，由定时 Job 扫描处理

**枚举值**：

| 字段 | 枚举值 | 说明 |
|------|--------|------|
| event_type | repayengine.repayRebate | 优惠返现事件 |
| event_type | repayengine.repayRefund | 提前结清退款事件 |
| event_type | repayengine.notice.deductResult | 扣款结果通知 |
| event_type | repayengine.notice.incomeNotify | 入账结果通知 |
| event_type | repayengine.notice.incomeResultToAs | 入账结果推送结算 |
| event_type | repayengine.common.compensate | 公共异步补偿 |
| event_type | repayengine.msg.repayResult | 还款结果消息发送 |
| handle_status | INIT | 待处理 |
| handle_status | RETRY | 重试 |
| handle_status | FAILED | 处理失败 |
| handle_status | SUCCESS | 处理成功 |

---

## 分库分表策略

没有。系统未使用 ShardingSphere 或其他分库分表方案，所有表在同一数据库实例中。

---

## 数据生命周期

### 数据保留策略

| 数据类型 | 保留期限 | 归档方式 | 说明 |
|---------|---------|---------|------|
| 还款申请及关联单据 | 热数据保留可配置天数 | HBase 归档 | RepayDataArchJob 定时归档到 HBase |
| 归档后 MySQL 数据 | 归档确认后删除 | 定时删除 | RepaySelectForDeleteJob + RepayArchDataDeleteJob |
| 事件表 | 处理完成后 | 迁移到 t_event_his | 事件处理成功后归档到历史表 |

### 数据归档流程

**归档 Job**：`RepayDataArchJob`
- 扫描已归档用户表 `repay_arch_user` 获取待归档用户
- 将以下表数据归档到 HBase：repay_apply、deduct_bill、repayment_bill、repay_apply_pay_item、repay_apply_stage_plan_item、repayment_pay_item、repayment_stage_plan_item
- HBase 表：`RepayArchInfo`（还款归档）、`DeductArchInfo`（扣款归档）

**清理 Job**：`RepaySelectForDeleteJob` + `RepayArchDataDeleteJob`
- 确认 HBase 归档成功后，从 MySQL 删除已归档数据
- 支持断点续传（通过 Redis 记录清理进度）

### 数据查询回溯

查询接口（queryRepayApply / queryDeductBill）在 MySQL 查不到数据时，自动 fallback 到 HBase 查询归档数据。通过 `repayengine_hbase_query_config`（MAP 类型 AppConf）控制 HBase 查询开关和灰度用户。

---

## MCP 工具查询

> 实时表结构和数据请通过 MCP 工具查询

**查询表结构**：
```
mcp__sh_database_search__list_tables_struct
  - instanceName: [待补充]
  - schemaName: repayengine
  - tableNames: repay_apply,deduct_bill,...
```

**查询表数据**：
```
mcp__sh_database_search__exec_query
  - instanceName: [待补充]
  - schemaName: repayengine
  - queryStatement: SELECT ...
```

---

## 相关文档

- [系统概览](overview.md) - 数据规模
- [业务模型](business-model.md) - 实体关系
- [技术约束](constraints.md) - 数据库约束