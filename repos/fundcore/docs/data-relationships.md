# fundcore 数据关系

## 数据库概览

| 属性 | 说明 |
|------|------|
| 主实例 | `dsbank`（MySQL，多租户共享实例） |
| 主 Schema | `fundcore`（月初银行 YUECAI 租户） |
| 多租户 Schema | 87+ 个（每家资方独立 schema，如 `citiccfc`、`cebtrust`、`aibankfund` 等） |
| 字符集 | utf8 |
| 数据规模 | trans_log: 1600 万行；stage_plan: 340 万行；stage_order: 78 万行 |

## 核心数据表

| 表名 | 中文名 | 数量级 | 说明 |
|------|--------|--------|------|
| stage_order | 订单表 | 78 万 | 借款订单主表，资金核心的核心实体 |
| trans_log | 交易日志表 | 1600 万 | 所有资金交易请求及结果记录 |
| stage_plan | 还款计划表（简化版） | 340 万 | 按期还款计划，适用于多数资方 |
| repay_plan | 还款计划表（全字段） | — | 含完整资金分账字段的详细还款计划 |
| repay_detail_log | 还款详情记录表 | 226 万 | 每次还款的分项金额明细 |
| loan_income_info_log | 入账信息日志表 | 342 万 | 资方入账通知记录 |
| reconciliation_dif_log | 对账差异日志表 | 147 万 | 平台与资方对账差异记录 |
| credit_info | 授信表 | 47.5 万 | 用户授信信息 |
| contract_log | 合同信息表 | 38 万 | 合同记录 |
| contract_sign_log | 合同回签信息表 | 3.5 万 | 合同回签记录 |
| cert_data_info | 凭证数据信息表 | — | 资方凭证数据 |
| clearing_log | 二清日志表 | — | 二清结算日志 |
| batch_job_status | 批量任务状态 | — | 定时任务执行状态 |
| operation_log | 统一日志表 | — | 操作日志 |
| bf_flow_info | 业务流程状态信息表 | 181 | BizFlow 流程状态 |
| bf_execution | 业务流程 execution 信息表 | 106 | BizFlow 执行记录 |

## 核心表关系图

```mermaid
erDiagram
    stage_order ||--o{ stage_plan : "stage_order_no"
    stage_order ||--o{ repay_plan : "stage_order_no"
    stage_order ||--o{ trans_log : "stage_order_no"
    stage_order ||--o{ repay_detail_log : "stage_order_no"
    stage_order ||--o{ loan_income_info_log : "stage_order_no"
    stage_order ||--o{ reconciliation_dif_log : "stage_order_no"
    repay_detail_log }o--|| loan_income_info_log : "income_serial"
    stage_plan }|--|| repay_plan : "stage_plan_no"
```

## 数据字典（核心表）

### stage_order（订单表）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | int(11) PK | 主键 |
| stage_order_no | varchar(45) UQ | 还呗订单号 |
| loan_receipt_no | varchar(45) | 资方借据号 |
| amount | int(11) | 借款金额（分） |
| uid | varchar(45) | 用户 uid |
| fund | varchar(45) | 资方标识（动态数据源路由依据） |
| hb_status | varchar(45) | 还呗状态 |
| fund_status | varchar(45) | 资方状态 |
| plan_sync_stat | varchar(45) | 还款计划同步状态 |
| biz_serial | varchar(45) | 借款请求编号 |
| asset_id | varchar(45) | 资方业务类型/信托资产 ID |
| recon_state | varchar(45) | 对账状态 |
| settle_up_at | datetime | 结清时间 |
| debt_transfer_label | varchar(55) | 债转标记（NONE/TRANSFER_PRE/TRANSFER_OUT/TRANSFER_IN） |
| guarantee_model | varchar(45) | 担保模式（INDEPENDENT 独立担保/UNION 联合担保） |

**索引**：PK(id)、UQ(stage_order_no, fund)、idx_uid、idx_loan_receipt_no、idx_biz_serial、idx_created_at

---

### trans_log（交易日志表）

| 字段 | 类型 | 说明 |
|------|------|------|
| trans_serial | varchar(45) PK | 交易唯一标识（平台流水号） |
| id | bigint UQ | 自增 ID |
| biz_serial | varchar(45) | 资方流水号 |
| trans_type | varchar(45) | 交易类型（TransType 枚举） |
| stage_order_no | varchar(45) | 订单号 |
| result | varchar(45) | 交易状态（SUCCESS/FAILED/UNKNOWN） |
| amount | int(11) | 交易金额（分） |
| bank | varchar(45) | 资方枚举 |
| reject_phase | varchar(45) | 拒绝阶段（LEND_FAILED_OUT/LEND_FAILED_IN/REPAY_FAILED_OUT/REPAY_FAILED_IN） |
| recon_state | varchar(45) | 对账状态 |

**索引**：PK(trans_serial)、UQ(id)、idx_stage_order_no、idx_biz_serial、idx_uid、merch_date(date,result,trans_type)

---

### repay_plan（还款计划表·全字段版）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint PK | 主键 |
| stage_order_no | varchar(45) | 订单号（关联 stage_order） |
| stage_no | int(11) | 分期号 |
| total_stage | int(11) | 总期数 |
| agreed_repay_date | date | 约定还款日 |
| latest_repay_date | date | 最晚还款日（含宽限期） |
| hb_status | tinyint(2) | 还呗还款状态（1未还/2部分/3全额） |
| fund_status | tinyint(2) | 资方还款状态（1未还/2部分/3全额） |
| orig_due_principal | int(11) | 原始应还本金 |
| orig_due_interest | int(11) | 原始应还利息 |
| due_total_amount | int(11) | 应还总额 |
| actual_repaid_total_amount | int(11) | 实结总额 |
| debt_transfer_label | varchar(55) | 债转标记 |
| guarantee_model | varchar(45) | 担保模式 |

**唯一索引**：uk_order_no_stage_no_fund(stage_order_no, stage_no, fund)

---

### stage_plan（还款计划表·简化版）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | int(11) PK | 主键 |
| stage_order_no | varchar(45) | 订单号 |
| stage_no | int(11) | 分期号 |
| repay_date | date | 到期还款日 |
| principal | int(11) | 本金（分） |
| interest | int(11) | 利息（分） |
| fee | int(11) | 罚息（分） |
| total_amount | int(11) | 到期还款总额 |
| hb_status | varchar(45) | 还呗还款状态 |
| fund_status | varchar(45) | 资方还款状态 |
| is_margin | tinyint(1) | 代偿标识（0 正常 1 代偿） |
| debt_transfer_label | varchar(55) | 债转标记 |

---

### repay_detail_log（还款详情记录表）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint PK | 主键 |
| income_serial | varchar(100) | 关联 loan_income_info_log |
| stage_order_no | varchar(45) | 订单号 |
| stage_no | int(11) | 分期号 |
| repay_amount | int(11) | 应还金额 |
| real_repay_amount | int(11) | 实还总金额 |
| principle | int(11) | 本金 |
| interest | int(11) | 利息 |
| fee | int(11) | 罚息 |
| warranty_fee | int(11) | 担保费 |
| late_fee | int(11) | 滞纳金 |
| merchant_fee | int(11) | 服务费 |
| prepayment_fee | int(11) | 提前结清手续费 |

**唯一索引**：uni_stage_order_no(stage_order_no, stage_no, income_serial)

## 分库策略

- **多租户分库**：每家资方独立数据库 schema（87+ 个），同一套表结构，数据完全隔离
- **动态路由**：请求时通过 `bank` 字段 + AOP 切面自动选择目标 schema
- **DataHub**：单独 schema（`DATAHUB`），用于数据分析

## 数据生命周期

- **trans_log**：只追加，不删除，用于幂等控制和对账
- **stage_order / repay_plan**：随订单状态机流转更新，结清后状态变为 PAY_OFF
- **reconciliation_dif_log**：对账完成后归档
- **bf_execution / bf_flow_info**：BizFlow 流程执行记录，按业务保留
