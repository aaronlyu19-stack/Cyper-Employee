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
| **数据源数量** | 3 个（primary / bigprd / datahub） |
| **主库名** | accountingoperation |
| **字符集** | utf8 |

### 多数据源

| 数据源 | 数据库 | 读写模式 | Mapper 数量 | 用途 |
|--------|--------|---------|------------|------|
| databases[0] | accountingoperation | 读写 | 79 | 主业务库，所有核心业务表 |
| databases[1] | bigprd | 只读 | 4 | 大数据只读库，对账/BI 查询 |
| databases[2] | datahub | 读写 | 1 | 数据仓库，ABS 数据 |

---

## 核心数据表

### 表清单

#### 主库（accountingoperation）— 核心业务表

| 表名 | 说明 | 业务域 |
|------|------|--------|
| manual_deduction_flow | 人工扣款流水表 | 人工扣款 |
| manual_deduct_data_record | 扣款数据记录表 | 人工扣款 |
| manual_deduct_batch | 批量扣款表 | 人工扣款 |
| manual_deduct_task | 扣款任务表 | 人工扣款 |
| manual_deduct_task_request | 扣款任务请求表 | 人工扣款 |
| manual_deduct_task_detail | 扣款任务明细表 | 人工扣款 |
| refund | 退款主表 | 退款 |
| refund_payment | 退款支付表 | 退款 |
| refund_attachment | 退款附件表 | 退款 |
| refund_charge_up_voucher | 退款挂账凭证表 | 退款 |
| refund_compensation_order | 补偿退款锁定订单表 | 退款 |
| refund_compensation_order_log | 补偿退款订单日志表 | 退款 |
| refund_trial_result | 退款试算结果表 | 退款 |
| refund_bank_enterprises | 银企退款表 | 退款 |
| account_adjust_work_order | 调账工单表 | 工单调账 |
| account_adjust_trans_log | 调账交易日志表 | 工单调账 |
| account_adjust_auto_plan | 自动调账计划表 | 工单调账 |
| account_adjust_fee_account | 调账费用账户表 | 工单调账 |
| account_adjust_handle_info | 调账处理信息表 | 工单调账 |
| account_negotiate_flow | 协商调账流水表 | 工单调账 |
| adjust_approve_rule | 调账审批规则表 | 工单调账 |
| adjust_config_operation_log | 调账配置操作日志表 | 工单调账 |
| adjust_reason | 调账原因表 | 工单调账 |
| adjust_reason_group | 调账原因组表 | 工单调账 |
| adjust_rule | 调账规则表 | 工单调账 |
| adjust_rule_department_mapping | 调账规则部门映射表 | 工单调账 |
| adjust_rule_work_order | 调账规则工单表 | 工单调账 |
| over_flow_payment | 溢缴款记录表（核心） | 挂销账 |
| t_charge_up_pending_log | 临时挂账记录表 | 挂销账 |
| t_charge_up_trans_log | 挂账流水日志表 | 挂销账 |
| t_charge_off_trans_log | 销账流水日志表 | 挂销账 |
| t_charge_up_work_order | 挂账工单表 | 挂销账 |
| t_charge_up_update_log | 挂账修改日志表 | 挂销账 |
| t_charge_off_detail | 销账明细表 | 挂销账 |
| charge_off_work_order | 销账工单表 | 挂销账 |
| work_order_charge_off | 工单销账关联表 | 挂销账 |
| write_off_trans_log | 核销流水日志表 | 挂销账 |
| stage_order_write_off_log | 分期订单核销日志表 | 挂销账 |
| offline_repay_reserve_process | AO 预约流程表 | 预约线下还款 |
| offline_repay_reserve_info | 预约信息表 | 预约线下还款 |
| offline_repay_reserve_detail | 预约分期明细表 | 预约线下还款 |
| offline_repay_work_order | 线下还款工单表 | 预约线下还款 |
| offline_repay_order_info | 线下还款订单信息表 | 预约线下还款 |
| offline_repay_plan_deduct_status | 线下还款分期扣款状态表 | 预约线下还款 |
| offline_other_repay_feature | 线下其他还款特征表 | 预约线下还款 |
| reconciliation | 对账记录表 | 挂销帐对账 |
| online_banking_record | 网银流水表 | 挂销帐对账 |
| reconciliation_variance_details | 对账差异明细表 | 挂销帐对账 |
| reconciliation_operation_log | 对账操作日志表 | 挂销帐对账 |
| recreate_order | 重建订单表 | 重建订单 |
| recreate_order_plan_snapshot | 重建订单分期快照表 | 重建订单 |
| recreate_order_snapshot | 重建订单快照表 | 重建订单 |
| recreate_ticket | 重建工单表 | 重建订单 |
| recreate_upload_record | 重建上传记录表 | 重建订单 |
| meta_rebuild_fail_order | 重建失败订单元数据表 | 重建订单 |
| meta_repay_reverse | 还款冲正元数据表 | 还款冲正 |
| work_order_repay_reverse | 还款冲正工单表 | 还款冲正 |
| hierarchy_order | 分层订单表 | 分层还款 |
| hierarchy_repayment_entry | 分层还款条目表 | 分层还款 |
| t_remittance_order_info | 汇款订单信息表 | 汇款 |
| t_remittance_order_info_pending | 汇款待处理表 | 汇款 |
| t_remittance_work_order | 汇款工单表 | 汇款 |
| point_adjust_work | 积分调整工单表 | 积分调账 |
| point_adjust_work_detail | 积分调整明细表 | 积分调账 |
| tag_batch | 标签批次表 | 标签管理 |
| tag_batch_detail | 标签批次明细表 | 标签管理 |
| tag_data_record | 标签数据记录表 | 标签管理 |
| t_tag_work_order | 标签工单表 | 标签管理 |
| abs_data_record | ABS 数据记录表 | ABS 报送 |
| data_load_log | 数据加载日志表 | 数据管理 |
| batch_fix_data | 批量修复数据表 | 数据修复 |
| batch_rebuild_order | 批量重建订单表 | 数据修复 |
| fix_order_income_data | 修复订单收入数据表 | 数据修复 |
| bank_trans_flow_info | 银行交易流水信息表 | 银行交易 |
| t_manual_fee_info | 手工费用信息表 | 费用管理 |
| t_timing_job_info | 定时任务信息表 | 系统管理 |
| t_work_order_account_trade | 工单账户交易表 | 工单管理 |
| t_work_order_exception_record | 工单异常记录表 | 工单管理 |
| pipeline_process_info | Pipeline 流程信息表 | BizFlow |
| pipeline_task_info | Pipeline 任务信息表 | BizFlow |

#### bigprd 库（只读）

| 表名 | 说明 |
|------|------|
| BcpCommon 系列 | BCP 通用数据查询 |
| BcpCheckRepayBaseLoan 系列 | 还款基础借据校验 |
| BcpStageOrderNotEqualBaseBankgateway 系列 | 分期订单与银行网关差异 |
| TableauFOvdM2OrderPlan 系列 | Tableau BI 逾期订单计划数据 |

#### datahub 库

| 表名 | 说明 |
|------|------|
| CasFAbsData 系列 | CAS 核心账务 ABS 数据 |

---

## 表关系图

### 人工扣款域

```mermaid
erDiagram
    manual_deduction_flow ||--o{ manual_deduct_data_record : "关联扣款明细"
    manual_deduct_batch ||--o{ manual_deduct_task_request : "包含请求"
    manual_deduct_task_request ||--o{ manual_deduct_task : "包含任务"
    manual_deduct_task ||--o{ manual_deduct_task_detail : "包含明细"
    
    manual_deduction_flow {
        bigint id PK
        varchar biz_serial
        varchar uid
        varchar order_no
        decimal deduct_amount
        decimal deduct_success_amt
        varchar deduct_card
        varchar status
        varchar status_desc
        text deduct_detail
        varchar deduct_item_type
        varchar deduct_no
        varchar deduct_exec_no
        varchar bank
        varchar batch_no
        varchar asset_id
        varchar deduct_tag
        varchar created_by
        varchar created_id
        datetime created_at
        varchar updated_by
        datetime updated_at
    }
    
    manual_deduct_data_record {
        bigint id PK
        varchar deduct_no
        varchar deduct_exec_no
        varchar uid
        decimal cus_deduct_amount
        decimal deduct_amount
        varchar handle_status
        varchar batch_no
        datetime created_at
        datetime updated_at
    }
    
    manual_deduct_batch {
        bigint id PK
        varchar batch_no
        varchar order_no
        varchar handle_status
        varchar status_desc
        varchar operator_id
        varchar extra_operator
        date biz_date
        varchar created_by
        varchar updated_by
        datetime created_at
        datetime updated_at
    }
    
    manual_deduct_task_request {
        bigint id PK
        varchar request_serial
        varchar entrance
        varchar request_type
        varchar batch_no
        varchar request_status
        varchar status_desc
        varchar operator
        varchar extra_operator
        varchar deduct_type
        varchar user_required
        datetime created_at
        datetime updated_at
    }
    
    manual_deduct_task {
        bigint id PK
        varchar deduct_no
        varchar request_serial FK
        varchar uid
        int deduct_amount_order
        int deduct_amount_stmt
        int deduct_amount
        varchar status
        varchar status_desc
        varchar deduct_tag
        text card_strategy_info
        text current_card_strategy
        text deduct_detail
        datetime created_at
        datetime updated_at
    }
    
    manual_deduct_task_detail {
        bigint id PK
        varchar deduct_no FK
        varchar request_serial
        varchar trade_type
        varchar order_no
        varchar sequence
        int deduct_amount
        varchar status
        varchar status_desc
        varchar bizserial
        varchar deduct_tag
        text deduct_detail
        text support_card_strategy
        text deduct_card_strategy
        datetime created_at
        datetime updated_at
    }
```

### 退款域

```mermaid
erDiagram
    refund ||--o{ refund_attachment : "包含附件"
    refund ||--o{ refund_charge_up_voucher : "关联挂账凭证"
    refund ||--o{ refund_payment : "关联支付"
    refund ||--o{ refund_compensation_order : "锁定补偿订单"
    refund ||--o{ refund_compensation_order_log : "补偿日志"
    refund ||--o{ refund_bank_enterprises : "银企退款"
    refund ||--o{ refund_trial_result : "试算结果"
    
    refund {
        bigint id PK
        varchar refund_no
        varchar refund_type
        varchar refund_first_reason
        varchar refund_first_reason_name
        varchar refund_second_reason
        varchar refund_second_reason_name
        varchar refund_reason_detail
        varchar status
        decimal amount
        text file_info
        varchar submit_by
        datetime submit_time
        varchar audit_no
        varchar audit_by
        varchar audit_comment
        datetime audit_time
        varchar is_complaint
        varchar compensation_work_order_no
        varchar update_by
        datetime created_at
        datetime updated_at
    }
    
    refund_payment {
        bigint id PK
        varchar refund_payment_no
        varchar refund_no FK
        varchar bank
        varchar payee_name
        varchar payee_account
        decimal amount
        varchar status
        datetime payment_time
        datetime created_at
        datetime updated_at
    }
    
    refund_attachment {
        bigint id PK
        varchar attachment_no
        varchar refund_no FK
        varchar attachment_name
        varchar attachment_url
        varchar content_type
        datetime upload_time
        varchar upload_by
        varchar update_by
        datetime created_at
        datetime updated_at
    }
    
    refund_charge_up_voucher {
        bigint id PK
        varchar voucher_no
        varchar refund_no FK
        varchar bank_serial
        varchar uid
        datetime trans_date
        int trans_amount
        varchar abstr
        varchar payment_name
        varchar payment_account
        varchar channel
        varchar status
        datetime charge_up_date
        varchar charge_up_id
        int enter_amount
        int refund_amount
        varchar work_no
        int over_flow_amount
        datetime charge_off_date
        varchar charge_off_id
        datetime created_at
        datetime updated_at
    }
    
    refund_compensation_order {
        bigint id PK
        varchar order_no
        varchar refundable
        int repay_refunded_amount
        int rebate_refunded_amount
        datetime created_at
        datetime updated_at
    }
    
    refund_compensation_order_log {
        bigint id PK
        varchar refund_no FK
        varchar order_no
        varchar uid
        varchar name
        varchar payee
        varchar identification_no
        varchar debit_card
        varchar mobile
        varchar bank
        varchar business_type
        int repaid_principal
        int repaid_fee
        int repaid_warranty_fee
        int repaid_prepayment_fee
        int repaid_late_fee
        int repaid_interest
        int repaid_amc_fee
        int repay_refunded_amount
        int repay_refundable_amount
        int rebate_refundable_amount
        int rebate_refunded_amount
        varchar re_refund_status
        int amount
        datetime created_at
        datetime updated_at
    }
    
    refund_trial_result {
        bigint id PK
        varchar order_no
        datetime settle_date
        varchar uid
        varchar bank
        varchar asset_id
        int through_interest
        int not_through_interest
        int should_refund_amount
        datetime created_at
        datetime updated_at
    }
    
    refund_bank_enterprises {
        bigint id PK
        varchar refund_no FK
        varchar orig_refund_no
        varchar bank_serial
        varchar origin_type
        varchar refund_channel
        varchar refund_reason
        int amount
        varchar channel
        varchar status
        varchar type
        varchar back_channel
        varchar error_code
        varchar error_msg
        varchar refund_payment_no
        varchar created_by
        varchar updated_by
        datetime created_at
        datetime updated_at
    }
```

### 工单调账域

```mermaid
erDiagram
    account_adjust_work_order ||--o{ account_adjust_trans_log : "包含交易日志"
    account_adjust_work_order ||--o| account_adjust_auto_plan : "自动调账计划"
    account_adjust_work_order ||--o| account_adjust_handle_info : "处理信息"
    adjust_reason_group ||--o{ adjust_reason : "包含原因"
    adjust_rule ||--o{ adjust_rule_department_mapping : "部门映射"
    adjust_rule ||--o{ adjust_rule_work_order : "关联工单"
    adjust_approve_rule }o--|| adjust_rule : "审批规则"
    
    account_adjust_work_order {
        bigint id PK
        varchar work_order_no
        varchar task_no
        varchar order_no
        varchar uid
        varchar stage_plan_no
        varchar reason
        varchar status
        varchar adjust_direction
        varchar adjust_dimension
        varchar adjust_source
        varchar system_source
        varchar busi_type
        decimal principal
        decimal fee
        decimal interest
        decimal late_fee
        decimal warranty_fee
        decimal amc_fee
        decimal early_settle
        decimal raw_principal
        decimal raw_fee
        decimal raw_interest
        decimal raw_late_fee
        decimal raw_warranty_fee
        decimal raw_amc_fee
        decimal raw_early_settle
        int overdue_days
        varchar operator
        datetime operate_date
        varchar auditor
        datetime auditor_date
        varchar reject_reason
        varchar message
        varchar biz_serial
        datetime created_at
        datetime updated_at
    }
    
    account_adjust_trans_log {
        bigint id PK
        varchar work_order_no FK
        varchar uid
        varchar stage_order_no
        varchar stage_plan_no
        varchar status
        decimal raw_principal
        decimal principal
        varchar principal_direction
        datetime created_at
        datetime updated_at
    }
    
    account_adjust_auto_plan {
        bigint id PK
        varchar work_order_no FK
        varchar auto_work_order_no
        varchar auto_adjust_status
        datetime auto_date
        varchar remark
        varchar extend
        datetime created_at
        datetime updated_at
    }
    
    account_adjust_fee_account {
        int id PK
        varchar uid
        varchar account_no
        varchar stage_order_no
        varchar bank_name
        varchar stage_plan_no
        int principal
        int fee
        int late_fee
        int interest
        int warranty_fee
        int amc_fee
        int early_settle
        varchar extend
        datetime created_at
        datetime updated_at
    }
    
    account_adjust_handle_info {
        bigint id PK
        varchar work_order_no FK
        varchar task_no
        varchar uid
        bigint handle_id
        int can_adjust_num
        int paid_adjust_num
        int unpaid_adjust_num
        int adjust_amount_rate
        int can_adjust_amount
        int used_adjust_amount
        int paid_adjust_amount
        int available_adjust_amount
        int order_max_adjust_amount
        int risk_amount_rate
        int uid_max_adjust_amount
        varchar adjust_exceed
        varchar adjust_type
        int risk_exceed_amount
        int current_adjust_amount
        int success_adjust_amount
        varchar adjust_direction
        varchar status
        int version
        datetime created_at
        datetime updated_at
    }
    
    account_negotiate_flow {
        bigint id PK
        varchar biz_serial
        varchar uid
        varchar bill_no
        int negotiate_amount
        int negotiate_stage
        datetime first_repayment_date
        varchar adjust_type
        varchar status
        varchar message
        varchar desc
        varchar adjust_work_order_no
        int left_amount
        bigint handle_id
        varchar internal_handle_id
        text negotiate_plan_info
        varchar created_by
        varchar updated_by
        datetime created_at
        datetime updated_at
    }
    
    adjust_approve_rule {
        bigint id PK
        varchar approve_rule_no
        varchar department_code
        varchar department_name
        text approve_rule
        varchar extend
        varchar created_by
        varchar update_by
        datetime created_at
        datetime updated_at
    }
    
    adjust_config_operation_log {
        bigint id PK
        varchar operation_module
        varchar operation_type
        varchar operation_detail
        varchar operation_uid
        varchar operation_user
        varchar operation_department
        datetime operation_time
        varchar work_order_no
        varchar status
        text req_info
        text pre_value
        text post_value
        datetime create_at
    }
    
    adjust_reason {
        bigint id PK
        varchar adjust_reason_code
        varchar adjust_reason_name
        varchar status
        varchar extend
        varchar created_by
        varchar update_by
        datetime created_at
        datetime updated_at
    }
    
    adjust_reason_group {
        int id PK
        varchar adjust_group_code
        varchar adjust_group_name
        varchar adjust_direction
        varchar status
        text adjust_reason
        varchar extend
        varchar created_by
        varchar update_by
        datetime created_at
        datetime updated_at
    }
    
    adjust_rule {
        bigint id PK
        varchar rule_no
        varchar rule_name
        varchar adjust_reason_group
        int overdue_begin_day
        int overdue_end_day
        varchar department_code
        varchar department_name
        varchar status
        varchar created_by
        varchar update_by
        datetime created_at
        datetime updated_at
    }
    
    adjust_rule_department_mapping {
        bigint id PK
        varchar rule_no FK
        varchar department_code
        varchar created_by
        varchar update_by
        datetime created_at
        datetime updated_at
    }
    
    adjust_rule_work_order {
        bigint id PK
        varchar work_order_no
        varchar work_order_no_type
        varchar task_no
        varchar code
        varchar status
        varchar order_reason
        varchar auditor
        datetime audit_date
        varchar reject_reason
        varchar extend
        varchar created_id
        varchar created_by
        varchar update_by
        datetime created_at
        datetime updated_at
    }
```

### 挂销账域

```mermaid
erDiagram
    over_flow_payment ||--o{ t_charge_up_trans_log : "挂账流水"
    over_flow_payment ||--o{ t_charge_off_trans_log : "销账流水"
    over_flow_payment ||--o{ t_charge_off_detail : "销账明细"
    over_flow_payment ||--o{ t_charge_up_update_log : "修改日志"
    t_charge_up_work_order ||--o{ t_charge_up_pending_log : "待处理记录"
    charge_off_work_order ||--o{ work_order_charge_off : "销账关联"
    write_off_trans_log ||--o{ stage_order_write_off_log : "核销明细"
    
    over_flow_payment {
        bigint id PK
        varchar bank_serial
        varchar uid
        datetime trans_date
        decimal trans_amount
        varchar abstr
        varchar payment_name
        varchar payment_account
        varchar channel
        varchar status
        datetime charge_up_date
        varchar charge_up_id
        decimal enter_amount
        decimal refund_amount
        decimal over_flow_amount
        decimal frozen_amount
        datetime charge_off_date
        varchar charge_off_id
        varchar work_no
        varchar debit_order_no
        varchar account_bank
        varchar reincome_flag
        datetime reincome_date
        decimal reincome_amount
        varchar repay_uid
        varchar repay_order_no
        varchar match_remark
        varchar flow_status
        varchar control_effect_date
        varchar remark
        text extend
        datetime created_at
        datetime updated_at
    }
    
    t_charge_up_trans_log {
        int id PK
        varchar trans_serial
        varchar bank_serial FK
        varchar biz_serial
        varchar status
        varchar charge_up_id
        int trans_amount
        datetime trans_date
        varchar abstr
        varchar file_name
        varchar payment_name
        varchar payment_account
        varchar channel
        varchar debit_order_no
        varchar account_bank
        datetime created_at
        datetime updated_at
    }
    
    t_charge_off_trans_log {
        int id PK
        varchar trans_serial
        varchar bank_serial FK
        varchar work_no
        varchar charge_off_type
        varchar status
        int amount
        datetime charge_off_date
        varchar charge_off_id
        varchar biz_serial
        datetime created_at
        datetime updated_at
    }
    
    t_charge_off_detail {
        bigint id PK
        varchar trans_serial
        varchar bank_serial FK
        varchar work_no
        varchar charge_off_type
        varchar stage_plan_no
        varchar status
        int amount
        datetime charge_off_date
        varchar charge_off_id
        varchar remark
        varchar scene
        datetime created_at
        datetime updated_at
    }
    
    t_charge_up_update_log {
        int id PK
        varchar bank_serial FK
        varchar update_parameter
        varchar before_update_value
        varchar after_update_value
        varchar operator
        varchar status
        varchar rsv1
        datetime created_at
        datetime updated_at
    }
    
    t_charge_up_work_order {
        bigint id PK
        varchar work_order_no
        varchar task_no
        varchar biz_serial
        varchar approve_biz_serial
        varchar charge_up_channel
        int charge_up_count
        bigint charge_up_total_amount
        varchar status
        varchar review_result
        int same_count
        int different_count
        varchar operator
        datetime operate_date
        varchar auditor
        datetime audit_date
        varchar reject_reason
        varchar extend
        datetime created_at
        datetime updated_at
    }
    
    t_charge_up_pending_log {
        int id PK
        varchar trans_serial
        varchar bank_serial
        varchar biz_serial
        varchar status
        varchar charge_up_id
        int trans_amount
        datetime trans_date
        varchar abstr
        varchar file_name
        varchar payment_name
        varchar payment_account
        varchar error_reason
        varchar error_value
        varchar debit_order_no
        varchar account_bank
        datetime created_at
        datetime updated_at
    }
    
    charge_off_work_order {
        int id PK
        varchar bank_serial
        varchar work_no
        varchar charge_off_type
        varchar status
        int amount
        datetime charge_off_date
        varchar operator
        varchar auditor
        varchar reject_reason
        varchar remark
        varchar extend
        varchar created_by
        varchar updated_by
        datetime created_at
        datetime updated_at
    }
    
    work_order_charge_off {
        int id PK
        varchar bank_serial
        varchar work_no FK
        int work_amount
        int available_amount
        int charge_off_amount
        varchar charge_off_id
        datetime created_at
        datetime updated_at
    }
    
    write_off_trans_log {
        int id PK
        varchar trans_serial
        varchar batch_no
        datetime sold_time
        varchar sold_to
        varchar trans_type
        varchar trans_result
        varchar fail_reason
        int order_count
        datetime created_at
        datetime updated_at
    }
    
    stage_order_write_off_log {
        int id PK
        varchar stage_order_no
        varchar batch_no FK
        varchar trans_serial
        varchar trans_type
        datetime created_at
        datetime updated_at
    }
```

### 预约线下还款域

```mermaid
erDiagram
    offline_repay_reserve_process ||--|| offline_repay_reserve_info : "关联预约信息"
    offline_repay_reserve_info ||--o{ offline_repay_reserve_detail : "包含分期明细"
    offline_repay_reserve_info ||--o{ offline_repay_order_info : "包含订单信息"
    offline_repay_reserve_info ||--o{ offline_repay_plan_deduct_status : "扣款状态"
    offline_repay_reserve_info ||--o| offline_repay_work_order : "关联工单"
    offline_repay_reserve_info ||--o| offline_other_repay_feature : "还款特征"
    
    offline_repay_reserve_process {
        bigint id PK
        varchar uid
        varchar reserve_no
        varchar reserve_status
        varchar account_adjust_work_no
        varchar offline_repay_work_no
        varchar error_code
        varchar error_msg
        varchar notice_status
        varchar sms_status
        varchar email_status
        varchar match_bank_serial
        datetime match_time
        varchar par_repayment_flag
        varchar superior_reserve_no
        varchar path_label
        varchar remark
        text extend
        varchar created_id
        varchar created_by
        datetime created_at
        varchar updated_by
        datetime updated_at
    }
    
    offline_repay_reserve_info {
        bigint id PK
        varchar uid
        varchar name
        varchar mobile
        varchar reserve_no FK
        varchar reserve_channel
        datetime reserve_date
        varchar reserve_status
        int amount
        int repay_amount
        varchar is_account_adjust
        varchar account_adjust_type
        int account_adjust_amount
        varchar account_adjust_reason
        varchar adjust_group
        varchar remark
        varchar error_code
        varchar error_msg
        varchar created_id
        varchar operator
        varchar extra_operator
        varchar created_by
        varchar updated_by
        varchar par_repayment_flag
        varchar superior_reserve_no
        int submit_amount
        varchar trade_type
        varchar extend
        datetime created_at
        datetime updated_at
    }
    
    offline_repay_reserve_detail {
        bigint id PK
        varchar reserve_no FK
        varchar bill_no
        varchar term_id
        int term_no
        int amount
        int repay_amount
        datetime repay_date
        varchar uid
        varchar stmt_no
        varchar extend
        varchar created_by
        varchar updated_by
        datetime created_at
        datetime updated_at
    }
    
    offline_repay_work_order {
        int id PK
        varchar work_order_no
        varchar task_no
        varchar customer_no
        varchar name
        int repay_amount
        int balance_amount
        varchar operator
        datetime operate_date
        varchar auditor
        datetime audit_date
        datetime balance_date
        varchar status
        varchar stage_plan_nos
        varchar adjust
        varchar repay_explain
        varchar collection_account
        varchar extend
        text certificate
        text transfer_information
        text reject_reason
        datetime created_at
        datetime updated_at
    }
    
    offline_repay_order_info {
        bigint id PK
        varchar work_order_no FK
        varchar order_no
        varchar stage_plan_no
        varchar bank
        varchar uid
        int amount
        int principal
        int fee
        int interest
        int late_fee
        int warranty_fee
        int amc_fee
        int early_settle_damages
        int early_settle_fee
        boolean early_settle_flag
        varchar message
        varchar asset_id
        varchar exceed_status
        varchar obtained_label
        varchar extend
        datetime created_at
        datetime updated_at
    }
    
    offline_repay_plan_deduct_status {
        int id PK
        varchar stage_plan_no
        varchar status
        varchar remit_serial
        varchar work_order_no FK
        int amount
        int principal
        int interest
        int late_fee
        int fee
        int amc_fee
        varchar exception_msg
        datetime created_at
        datetime updated_at
    }
    
    offline_other_repay_feature {
        int id PK
        varchar uid
        varchar reserve_no FK
        int order_repay_count
        varchar last_order_no
        varchar last_bank_serial
        varchar last_payment_name
        varchar last_payment_account
        datetime last_trans_date
        datetime income_time
        datetime created_at
        datetime updated_at
    }
```

### 对账域

```mermaid
erDiagram
    reconciliation ||--o{ online_banking_record : "关联网银流水"
    reconciliation ||--o{ reconciliation_variance_details : "差异明细"
    reconciliation ||--o{ reconciliation_operation_log : "操作日志"
    
    reconciliation {
        bigint id PK
        varchar reconciliation_no
        varchar reconciliation_type
        date business_date
        date reconciliation_date
        varchar upload_file_status
        varchar reconciliation_status
        varchar reconciliation_result
        int reconciliation_party_number
        decimal reconciliation_party_total_amount
        int reconciled_party_number
        decimal reconciled_party_total_amount
        int different_number
        decimal different_amount
        datetime created_at
        datetime updated_at
    }
    
    online_banking_record {
        bigint id PK
        varchar reconciliation_no FK
        varchar transfer_date
        varchar transfer_time
        int transfer_amount
        varchar serial_number
        varchar status
        varchar error_msg
        datetime created_at
        datetime updated_at
    }
    
    reconciliation_variance_details {
        bigint id PK
        varchar reconciliation_no FK
        varchar business_date
        varchar reconciliation_type
        varchar serial_number
        varchar work_order_no
        varchar difference_type
        int different_amount
        varchar repay_channel
        datetime created_at
        datetime updated_at
    }
    
    reconciliation_operation_log {
        bigint id PK
        varchar reconciliation_no FK
        varchar operator
        varchar department
        varchar operation_content
        datetime created_at
        datetime updated_at
    }
```

### 重建订单域

```mermaid
erDiagram
    recreate_ticket ||--o{ recreate_order : "包含重建订单"
    
    recreate_order {
        bigint id PK
        varchar docking_order_no
        varchar docking_bank
        varchar docking_asset_id
        varchar status
        datetime created_at
        datetime updated_at
    }
    
    recreate_ticket {
        bigint id PK
        varchar recreate_no
        varchar asset_id
        varchar status
        varchar submit_by
        varchar submit_comment
        datetime submit_time
        varchar audit_no
        varchar audit_by
        varchar audit_comment
        datetime audit_time
        varchar update_by
        datetime created_at
        datetime updated_at
    }
```

### 分层还款域

```mermaid
erDiagram
    hierarchy_order ||--o{ hierarchy_repayment_entry : "包含还款条目"
    
    hierarchy_order {
        bigint id PK
        varchar hierarchy_order_name
        varchar hierarchy_order_code
        varchar created_by
        varchar updated_by
        datetime created_at
        datetime updated_at
    }
    
    hierarchy_repayment_entry {
        int id PK
        varchar hierarchy_repayment_entry_code
        varchar hierarchy_repayment_entry_name
        varchar hierarchy_repayment_entry_desciption
        varchar hierarchy_repayment_entry_order
        varchar start
        varchar flage
        varchar entry_orders_caption
        varchar created_by
        varchar updated_by
        datetime created_at
        datetime updated_at
    }
```

### 汇款域

```mermaid
erDiagram
    t_remittance_work_order ||--o{ t_remittance_order_info : "包含汇款订单"
    
    t_remittance_order_info {
        int id PK
        varchar task_no FK
        varchar docking_order_no
        varchar contract_no
        varchar stage_order_no
        varchar identification_no
        boolean compensate_status
        varchar order_status
        varchar docking_order_status
        varchar status
        varchar message
        varchar business_type
        int amount
        int principal
        int docking_real_amount
        int reversed_amount
        int fee
        int warranty_fee
        int amc_fee
        int payed_amount
        varchar name
        varchar uid
        varchar customer_no
        varchar bank
        varchar extend
        datetime created_at
        datetime updated_at
    }
    
    t_remittance_work_order {
        int id PK
        varchar task_no
        varchar work_order_no
        varchar deal_type
        varchar deal_explain
        varchar deal_reason
        varchar certificate
        varchar operator
        datetime operator_date
        varchar approver
        datetime auditor_date
        varchar task_status
        varchar bank
        varchar asset_id
        int loan_time_sum
        int loan_amount_sum
        varchar reject_reason
        varchar message
        varchar extend
        datetime created_at
        datetime updated_at
    }
```

### 积分调账域

```mermaid
erDiagram
    point_adjust_work ||--o{ point_adjust_work_detail : "包含调整明细"
    
    point_adjust_work {
        bigint id PK
        varchar work_order_no
        varchar task_no
        varchar activity_code
        int adjust_num
        int adjust_point
        varchar adjust_direction
        varchar adjust_reason
        varchar extend
        datetime operator_date
        varchar operator_id
        varchar operator_name
        datetime auditor_date
        varchar auditor_name
        varchar reject_reason
        varchar status
        int version
        datetime created_at
        datetime updated_at
    }
    
    point_adjust_work_detail {
        bigint id PK
        varchar work_order_no FK
        varchar customer_no
        varchar uid
        varchar name
        varchar biz_serial
        varchar original_biz_serial
        int point
        int account_point
        varchar status
        varchar error_code
        varchar error_msg
        int version
        datetime created_at
        datetime updated_at
    }
```

---

## 数据字典

### manual_deduction_flow（人工扣款流水表）

**表说明**：记录每次人工扣款操作的流水信息

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| biz_serial | varchar | 业务流水号 |
| uid | varchar | 用户标识 |
| order_no | varchar | 订单号 |
| deduct_amount | decimal | 扣款金额 |
| deduct_success_amt | decimal | 扣款成功金额 |
| deduct_card | varchar | 扣款卡号 |
| status | varchar | 扣款状态 |
| status_desc | varchar | 状态描述 |
| deduct_detail | text | 扣款明细 |
| deduct_item_type | varchar | 扣款项类型 |
| deduct_no | varchar | 扣款编号 |
| deduct_exec_no | varchar | 扣款执行编号 |
| bank | varchar | 银行 |
| batch_no | varchar | 批次号 |
| asset_id | varchar | 资产标识 |
| deduct_tag | varchar | 扣款标签（O/A） |
| created_by | varchar | 创建人 |
| created_id | varchar | 创建人ID |
| created_at | datetime | 创建时间 |
| updated_by | varchar | 更新人 |
| updated_at | datetime | 更新时间 |

### manual_deduct_batch（批量扣款表）

**表说明**：记录批量扣款任务的批次信息

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| batch_no | varchar | 批次号 |
| order_no | varchar | 订单号 |
| handle_status | varchar | 处理状态 |
| status_desc | varchar | 状态描述 |
| operator_id | varchar | 操作人ID |
| extra_operator | varchar | 额外操作人 |
| biz_date | date | 业务日期 |
| created_by | varchar | 创建人 |
| updated_by | varchar | 更新人 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### manual_deduct_task（扣款任务表）

**表说明**：记录单个扣款任务的执行信息

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| deduct_no | varchar | 扣款编号 |
| request_serial | varchar | 请求流水号（关联 task_request） |
| uid | varchar | 用户标识 |
| deduct_amount_order | int | 订单维度扣款金额（分） |
| deduct_amount_stmt | int | 账单维度扣款金额（分） |
| deduct_amount | int | 扣款金额（分） |
| status | varchar | 状态 |
| status_desc | varchar | 状态��述 |
| deduct_tag | varchar | 扣款标签（O/A） |
| card_strategy_info | text | 卡策略信息（BLOB） |
| current_card_strategy | text | 当前卡策略（BLOB） |
| deduct_detail | text | 扣款明细（BLOB） |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### manual_deduct_task_request（扣款任务请求表）

**表说明**：记录扣款任务的请求来源信息

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| request_serial | varchar | 请求流水号 |
| entrance | varchar | 入口来源 |
| request_type | varchar | 请求类型 |
| batch_no | varchar | 批次号（关联 batch） |
| request_status | varchar | 请求状态 |
| status_desc | varchar | 状态描述 |
| operator | varchar | 操作人 |
| extra_operator | varchar | 额外操作人 |
| deduct_type | varchar | 扣款类型 |
| user_required | varchar | 用户要求 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### manual_deduct_task_detail（扣款任务明细表）

**表说明**：记录扣款任务的订单级别明细

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| deduct_no | varchar | 扣款编号（关联 task） |
| request_serial | varchar | 请求流水号 |
| trade_type | varchar | 交易类型 |
| order_no | varchar | 订单号 |
| sequence | varchar | 序号 |
| deduct_amount | int | 扣款金额（分） |
| status | varchar | 状态 |
| status_desc | varchar | 状态描述 |
| bizserial | varchar | 业务流水号 |
| deduct_tag | varchar | 扣款标签 |
| deduct_detail | text | 扣款明细（BLOB） |
| support_card_strategy | text | 支持的卡策略（BLOB） |
| deduct_card_strategy | text | 扣款卡策略（BLOB） |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### refund（退款主表）

**表说明**：记录退款申请的全生命周期信息

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| refund_no | varchar | 退款单号 |
| refund_type | varchar | 退款类型（SINGLE/BATCH/COMPENSATION） |
| refund_first_reason | varchar | 退款一级原因编码 |
| refund_first_reason_name | varchar | 退款一级原因名称 |
| refund_second_reason | varchar | 退款二级原因编码 |
| refund_second_reason_name | varchar | 退款二级原因名称 |
| refund_reason_detail | varchar | 退款原因详情 |
| status | varchar | 退款状态 |
| amount | decimal | 退款金额 |
| file_info | text | 文件信息 |
| submit_by | varchar | 提交人 |
| submit_time | datetime | 提交时间 |
| audit_no | varchar | 审批单号 |
| audit_by | varchar | 审批人 |
| audit_comment | varchar | 审批意见 |
| audit_time | datetime | 审批时间 |
| is_complaint | varchar | 是否投诉件 |
| compensation_work_order_no | varchar | 补偿工单号 |
| update_by | varchar | 更新人 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

**枚举值**：

| 字段 | 枚举值 | 说明 |
|------|--------|------|
| refund_type | SINGLE | 单笔退款 |
| refund_type | BATCH | 批量退款 |
| refund_type | COMPENSATION | 补偿退款 |
| status | APPROVING | BPM 审批中 |
| status | SUCCESS | 审批通过 |
| status | FAIL | 支付失败 |
| status | FINISHED | 退款完成 |
| status | REJECTED | 审批拒绝 |
| status | EXPIRED | 已过期 |

### refund_payment（退款支付表）

**表说明**：记录退款的支付执行信息

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| refund_payment_no | varchar | 退款支付编号 |
| refund_no | varchar | 退款单号（关联 refund） |
| bank | varchar | 银行 |
| payee_name | varchar | 收款人姓名 |
| payee_account | varchar | 收款人账户 |
| amount | decimal | 支付金额 |
| status | varchar | 支付状态 |
| payment_time | datetime | 支付时间 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### refund_attachment（退款附件表）

**表说明**：记录退款申请的附件信息

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| attachment_no | varchar | 附件编号 |
| refund_no | varchar | 退款单号（关联 refund） |
| attachment_name | varchar | 附件名称 |
| attachment_url | varchar | 附件URL |
| content_type | varchar | 内容类型 |
| upload_time | datetime | 上传时间 |
| upload_by | varchar | 上传人 |
| update_by | varchar | 更新人 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### refund_charge_up_voucher（退款挂账凭证表）

**表说明**：记录退款关联的挂账凭证信息

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| voucher_no | varchar | 凭证编号 |
| refund_no | varchar | 退款单号（关联 refund） |
| bank_serial | varchar | 银行流水号 |
| uid | varchar | 用户标识 |
| trans_date | datetime | 转账日期 |
| trans_amount | int | 转账金额（分） |
| abstr | varchar | 摘要 |
| payment_name | varchar | 付款人姓名 |
| payment_account | varchar | 付款人账户 |
| channel | varchar | 渠道 |
| status | varchar | 状态 |
| charge_up_date | datetime | 挂账日期 |
| charge_up_id | varchar | 挂账人ID |
| enter_amount | int | 入账金额（分） |
| refund_amount | int | 退款金额（分） |
| work_no | varchar | 工单号 |
| over_flow_amount | int | 溢缴款金额（分） |
| charge_off_date | datetime | 销账日期 |
| charge_off_id | varchar | 销账人ID |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### refund_compensation_order（补偿退款锁定订单表）

**表说明**：记录补偿退款锁定的订单信息

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| order_no | varchar | 订单号 |
| refundable | varchar | 是否可退款 |
| repay_refunded_amount | int | 还款已退金额（分） |
| rebate_refunded_amount | int | 返利已退金额（分） |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### refund_compensation_order_log（补偿退款订单日志表）

**表说明**：记录补偿退款的订单级别详细信息

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| refund_no | varchar | 退款单号���关联 refund） |
| order_no | varchar | 订单号 |
| uid | varchar | 用户标识 |
| name | varchar | 姓名 |
| payee | varchar | 收款人 |
| identification_no | varchar | 身份证号 |
| debit_card | varchar | 借记卡号 |
| mobile | varchar | 手机号 |
| bank | varchar | 银行 |
| business_type | varchar | 业务类型 |
| repaid_principal | int | 已还本金（分） |
| repaid_fee | int | 已还费用（分） |
| repaid_warranty_fee | int | 已还担保费（分） |
| repaid_prepayment_fee | int | 已还提前还款费（分） |
| repaid_late_fee | int | 已还滞纳金（分） |
| repaid_interest | int | 已还利息（分） |
| repaid_amc_fee | int | 已还资管费（分） |
| repay_refunded_amount | int | 还款已退金额（分） |
| repay_refundable_amount | int | 还款可退金额（分） |
| rebate_refundable_amount | int | 返利可退金额（分） |
| rebate_refunded_amount | int | 返利已退金额（分） |
| re_refund_status | varchar | 重新退款状态 |
| amount | int | 金额（分） |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### refund_trial_result（退款试算结果表）

**表说明**：记录退款试算的计算结果

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| order_no | varchar | 订单号 |
| settle_date | datetime | 结算日期 |
| uid | varchar | 用户标识 |
| bank | varchar | 银行 |
| asset_id | varchar | 资产标识 |
| through_interest | int | 通过利息（分） |
| not_through_interest | int | 未通过利息（分） |
| should_refund_amount | int | 应退金额（分） |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### refund_bank_enterprises（银企退款表）

**表说明**：记录通过银企直连通道的退款信息

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| refund_no | varchar | 退款单号（关联 refund） |
| orig_refund_no | varchar | 原退款单号 |
| bank_serial | varchar | 银行流水号 |
| origin_type | varchar | 来源类型 |
| refund_channel | varchar | 退款渠道 |
| refund_reason | varchar | 退款原因 |
| amount | int | 退款金额（分） |
| channel | varchar | 渠道 |
| status | varchar | 状态 |
| type | varchar | 类型 |
| back_channel | varchar | 回退渠道 |
| error_code | varchar | 错误码 |
| error_msg | varchar | 错误信息 |
| refund_payment_no | varchar | 退款支付编号 |
| created_by | varchar | 创建人 |
| updated_by | varchar | 更新人 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### account_adjust_work_order（调账工单表）

**表说明**：记录运营发起的订单金额调账工单

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| work_order_no | varchar | 工单号 |
| task_no | varchar | BPM 任务号 |
| uid | varchar | 用户标识 |
| order_no | varchar | 订单号 |
| stage_plan_no | varchar | 分期计划号 |
| reason | varchar | 调账原因 |
| status | varchar | 工单状态 |
| adjust_direction | varchar | 调账方向 |
| adjust_dimension | varchar | 调账维度 |
| adjust_source | varchar | 调账来源 |
| system_source | varchar | 系统来源 |
| busi_type | varchar | 业务类型 |
| principal / fee / interest / late_fee / warranty_fee / amc_fee | decimal | 调后金额成分 |
| raw_principal / raw_fee / raw_interest / raw_late_fee / raw_warranty_fee / raw_amc_fee | decimal | 调前金额成分 |
| early_settle / raw_early_settle | decimal | 提前结清违约金 |
| overdue_days | int | 逾期天数 |
| operator | varchar | 操作人 |
| operate_date | datetime | 操作日期 |
| auditor | varchar | 审批人 |
| auditor_date | datetime | 审批日期 |
| reject_reason | varchar | 驳回原因 |
| message | varchar | 消息 |
| biz_serial | varchar | 业务流水号 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

**枚举值**：

| 字段 | 枚举值 | 说明 |
|------|--------|------|
| status | APPROVING | 审批中 |
| status | SUCCESS | 调账成功 |
| status | FAILED | 调账失败 |
| status | REJECTED | 审批拒绝 |

### account_adjust_trans_log（调账交易日志表）

**表说明**：记录调账工单中每笔分期的调账明细

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| work_order_no | varchar | 工单号（关联 work_order） |
| uid | varchar | 用户标识 |
| stage_order_no | varchar | 分期订单号 |
| stage_plan_no | varchar | 分期计划号 |
| status | varchar | 状态 |
| raw_principal | decimal | 调前本金 |
| principal | decimal | 调后本金 |
| principal_direction | varchar | 本金调账方向 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### account_adjust_handle_info（调账处理信息表）

**表说明**：记录调账额度管控和处理信息

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| work_order_no | varchar | 工单号（关联 work_order） |
| task_no | varchar | BPM 任务号 |
| uid | varchar | 用户标识 |
| handle_id | bigint | 处理ID |
| can_adjust_num | int | 可调账笔数 |
| paid_adjust_num | int | 已还调账笔数 |
| unpaid_adjust_num | int | 未还调账笔数 |
| adjust_amount_rate | int | 调账金额比例 |
| can_adjust_amount | int | 可调账金额（分） |
| used_adjust_amount | int | 已用调账金额（分） |
| paid_adjust_amount | int | 已还调账金额（分） |
| available_adjust_amount | int | 可用调账金额（分） |
| order_max_adjust_amount | int | 订单最大调账金额（分） |
| risk_amount_rate | int | 风控金额比例 |
| uid_max_adjust_amount | int | 用户最大调账金额（分） |
| adjust_exceed | varchar | 是否超额 |
| adjust_type | varchar | 调账类型 |
| risk_exceed_amount | int | 风控超额金额（分） |
| current_adjust_amount | int | 本次调账金额（分） |
| success_adjust_amount | int | 成功调账金额（分） |
| adjust_direction | varchar | 调账方向 |
| status | varchar | 状态 |
| version | int | 版本号（乐观锁） |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### account_negotiate_flow（协商调账流水表）

**表说明**：记录协商调账的流水信息

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| biz_serial | varchar | 业务流水号 |
| uid | varchar | 用户标识 |
| bill_no | varchar | 账单号 |
| negotiate_amount | int | 协商金额（分） |
| negotiate_stage | int | 协商期数 |
| first_repayment_date | datetime | 首次还款日期 |
| adjust_type | varchar | 调账类型 |
| status | varchar | 状态 |
| message | varchar | 消息 |
| desc | varchar | 描述 |
| adjust_work_order_no | varchar | 调账工单号 |
| left_amount | int | 剩余��额（分） |
| handle_id | bigint | 处理ID |
| internal_handle_id | varchar | 内部处理ID |
| negotiate_plan_info | text | 协商方案信息 |
| created_by | varchar | 创建人 |
| updated_by | varchar | 更新人 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### over_flow_payment（溢缴款记录表）

**表说明**：溢缴款的挂账/销账全生命周期记录，挂销账管理的核心表

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| bank_serial | varchar | 银行流水号 |
| uid | varchar | 用户标识 |
| trans_date | datetime | 转账日期 |
| trans_amount | decimal | 转账金额 |
| abstr | varchar | 摘要 |
| payment_name | varchar | 付款人姓名 |
| payment_account | varchar | 付款人账户 |
| channel | varchar | 渠道 |
| status | varchar | 状态 |
| charge_up_date | datetime | 挂账日期 |
| charge_up_id | varchar | 挂账人ID |
| enter_amount | decimal | 入账金额 |
| refund_amount | decimal | 退款金额 |
| over_flow_amount | decimal | 溢缴款金额 |
| frozen_amount | decimal | 冻结金额 |
| charge_off_date | datetime | 销账日期 |
| charge_off_id | varchar | 销账人ID |
| work_no | varchar | 工单号 |
| debit_order_no | varchar | 借记订单号 |
| account_bank | varchar | 开户银行 |
| reincome_flag | varchar | 重新入账标识 |
| reincome_date | datetime | 重新入账日期 |
| reincome_amount | decimal | 重新入账金额 |
| repay_uid | varchar | 还款用户ID |
| repay_order_no | varchar | 还款订单号 |
| match_remark | varchar | 匹配备注 |
| flow_status | varchar | 流转状态 |
| control_effect_date | varchar | 管控生效日期 |
| remark | varchar | 备注 |
| extend | text | 扩展字段 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### t_charge_up_work_order（挂账工单表）

**表说明**：记录挂账操作的工单信息

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| work_order_no | varchar | 工单号 |
| task_no | varchar | BPM 任务号 |
| biz_serial | varchar | 业务流水号 |
| approve_biz_serial | varchar | 审批业务流水号 |
| charge_up_channel | varchar | 挂账渠道 |
| charge_up_count | int | 挂账笔数 |
| charge_up_total_amount | bigint | 挂账总金额（分） |
| status | varchar | 工单状态 |
| review_result | varchar | 复核结果 |
| same_count | int | 一致笔数 |
| different_count | int | 差异笔数 |
| operator | varchar | 操作人 |
| operate_date | datetime | 操作日期 |
| auditor | varchar | 审批人 |
| audit_date | datetime | 审批日期 |
| reject_reason | varchar | 驳回原因 |
| extend | varchar | 扩展字段 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### t_charge_up_pending_log（临时挂账记录表）

**表说明**：Excel 上传后暂存的待确认挂账数据

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | int | 主键 |
| trans_serial | varchar | 交易流水号 |
| bank_serial | varchar | 银行流水号 |
| biz_serial | varchar | 业务流水号 |
| status | varchar | 状态 |
| charge_up_id | varchar | 挂账人ID |
| trans_amount | int | 转账金额（分） |
| trans_date | datetime | 转账日期 |
| abstr | varchar | 摘要 |
| file_name | varchar | 文件名 |
| payment_name | varchar | 付款人姓名 |
| payment_account | varchar | 付款人账户 |
| error_reason | varchar | 错误原因 |
| error_value | varchar | 错误值 |
| debit_order_no | varchar | 借记订单号 |
| account_bank | varchar | 开户银行 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### t_charge_up_trans_log（挂账流水日志表）

**表说明**：记录每笔挂账操作的流水日志

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | int | 主键 |
| trans_serial | varchar | 交易流水号 |
| bank_serial | varchar | 银行流水号（关联 over_flow_payment） |
| biz_serial | varchar | 业务流水号 |
| status | varchar | 状态 |
| charge_up_id | varchar | 挂账人ID |
| trans_amount | int | 转账金额（分） |
| trans_date | datetime | 转账日期 |
| abstr | varchar | 摘要 |
| file_name | varchar | 文件名 |
| payment_name | varchar | 付款人姓名 |
| payment_account | varchar | 付款人账户 |
| channel | varchar | 渠道 |
| debit_order_no | varchar | 借记订单号 |
| account_bank | varchar | 开户银行 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### t_charge_off_trans_log（销账流水日志表）

**表说明**：记录每笔销账操作的流水日志

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | int | 主键 |
| trans_serial | varchar | 交易流水号 |
| bank_serial | varchar | 银行流水号（关联 over_flow_payment） |
| work_no | varchar | 工单号 |
| charge_off_type | varchar | 销账类型 |
| status | varchar | 状态 |
| amount | int | 销账金额（分） |
| charge_off_date | datetime | 销账日期 |
| charge_off_id | varchar | 销账人ID |
| biz_serial | varchar | 业务流水号 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### t_charge_off_detail（销账明细表）

**表说明**：记录销账的分期级别明细

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| trans_serial | varchar | 交易流水号 |
| bank_serial | varchar | 银行流水号（关联 over_flow_payment） |
| work_no | varchar | 工单号 |
| charge_off_type | varchar | 销账类型 |
| stage_plan_no | varchar | 分期计划号 |
| status | varchar | 状态 |
| amount | int | 销账金额（分） |
| charge_off_date | datetime | 销账日期 |
| charge_off_id | varchar | 销账人ID |
| remark | varchar | 备注 |
| scene | varchar | 场景 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### t_charge_up_update_log（挂账修改日志表）

**表说明**：记录挂账记录的字段修改历史

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | int | 主键 |
| bank_serial | varchar | 银行流水号（关联 over_flow_payment） |
| update_parameter | varchar | 修改字段名 |
| before_update_value | varchar | 修改前值 |
| after_update_value | varchar | 修改后值 |
| operator | varchar | 操作人 |
| status | varchar | 状态 |
| rsv1 | varchar | 预留字段1 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### charge_off_work_order（销账工单表）

**表说明**：记录销账操作的工单信息

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | int | 主键 |
| bank_serial | varchar | 银行流水号 |
| work_no | varchar | 工单号 |
| charge_off_type | varchar | 销账类型 |
| status | varchar | 状态 |
| amount | int | 销账金额（分） |
| charge_off_date | datetime | 销账日期 |
| operator | varchar | 操作人 |
| auditor | varchar | 审批人 |
| reject_reason | varchar | 驳回原因 |
| remark | varchar | 备注 |
| extend | varchar | 扩展字段 |
| created_by | varchar | 创建人 |
| updated_by | varchar | 更新人 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### work_order_charge_off（工单销账关联表）

**表说明**：记录工单与销账的关联关系及金额

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | int | 主键 |
| bank_serial | varchar | 银行流水号 |
| work_no | varchar | 工单号（关联 charge_off_work_order） |
| work_amount | int | 工单金额（分） |
| available_amount | int | 可用金额（分） |
| charge_off_amount | int | 销账金额（分） |
| charge_off_id | varchar | 销账人ID |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### write_off_trans_log（核销流水日志表）

**表说明**：记录资产核销的流水日志

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | int | 主键 |
| trans_serial | varchar | 交易流水号 |
| batch_no | varchar | 批次号 |
| sold_time | datetime | 出售时间 |
| sold_to | varchar | 出售方 |
| trans_type | varchar | 交易类型 |
| trans_result | varchar | 交易结果 |
| fail_reason | varchar | 失败原因 |
| order_count | int | 订���数量 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### stage_order_write_off_log（分期订单核销日志表）

**表说明**：记录分期订单级别的核销日志

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | int | 主键 |
| stage_order_no | varchar | 分期订单号 |
| batch_no | varchar | 批次号（关联 write_off_trans_log） |
| trans_serial | varchar | 交易流水号 |
| trans_type | varchar | 交易类型 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### offline_repay_reserve_process（AO 预约流程表）

**表说明**：记录 AO 侧线下还款预约的流程状态

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| uid | varchar | 用户标识 |
| reserve_no | varchar | 预约编号 |
| reserve_status | varchar | 预约状态 |
| account_adjust_work_no | varchar | 关联调账工单号 |
| offline_repay_work_no | varchar | 关联线下还款工单号 |
| error_code | varchar | 错误码 |
| error_msg | varchar | 错误信息 |
| notice_status | varchar | 通知状态 |
| sms_status | varchar | 短信状态 |
| email_status | varchar | 邮件状态 |
| match_bank_serial | varchar | 匹配银行流水号 |
| match_time | datetime | 匹配时间 |
| par_repayment_flag | varchar | 部分还款标识 |
| superior_reserve_no | varchar | 上级预约编号 |
| path_label | varchar | 路径标签 |
| remark | varchar | 备注 |
| extend | text | 扩展字段 |
| created_id | varchar | 创建人ID |
| created_by | varchar | 创建人 |
| created_at | datetime | 创建时间 |
| updated_by | varchar | 更新人 |
| updated_at | datetime | 更新时间 |

### offline_repay_reserve_info（预约信息表）

**表说明**：记录线下还款预约的详细信息

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| uid | varchar | 用户标识 |
| name | varchar | 姓名 |
| mobile | varchar | 手机号 |
| reserve_no | varchar | 预约编号（关联 process） |
| reserve_channel | varchar | 预约渠道 |
| reserve_date | datetime | 预约日期 |
| reserve_status | varchar | 预约状态 |
| amount | int | 金额（分） |
| repay_amount | int | 还款金额（分） |
| is_account_adjust | varchar | 是否需调账 |
| account_adjust_type | varchar | 调账类型 |
| account_adjust_amount | int | 调账金额（分） |
| account_adjust_reason | varchar | 调账原因 |
| adjust_group | varchar | 调账组 |
| remark | varchar | 备注 |
| error_code | varchar | 错误码 |
| error_msg | varchar | 错误信息 |
| created_id | varchar | 创建人ID |
| operator | varchar | 操作人 |
| extra_operator | varchar | 额外操作人 |
| created_by | varchar | 创建人 |
| updated_by | varchar | 更新人 |
| par_repayment_flag | varchar | 部分还款标识 |
| superior_reserve_no | varchar | 上级预约编号 |
| submit_amount | int | 提交金额（分） |
| trade_type | varchar | 交易类型 |
| extend | varchar | 扩展字段 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### offline_repay_reserve_detail（预约分期明细表）

**表说明**：记录预约单中每期的还款明细

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| reserve_no | varchar | 预约编号（关联 reserve_info） |
| bill_no | varchar | 账单号 |
| term_id | varchar | 期数ID |
| term_no | int | 期数 |
| amount | int | 金额（分） |
| repay_amount | int | 还款金额（分） |
| repay_date | datetime | 还款日期 |
| uid | varchar | 用户标识 |
| stmt_no | varchar | 账单号 |
| extend | varchar | 扩展字段 |
| created_by | varchar | 创建人 |
| updated_by | varchar | 更新人 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### offline_repay_work_order（线下还款工单表）

**表说明**：记录线下还款的BPM审批工单

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | int | 主键 |
| work_order_no | varchar | 工单号 |
| task_no | varchar | BPM 任务号 |
| customer_no | varchar | 客户号 |
| name | varchar | 姓名 |
| repay_amount | int | 还款金额（分） |
| balance_amount | int | 余额（分） |
| operator | varchar | 操作人 |
| operate_date | datetime | 操作日期 |
| auditor | varchar | 审批人 |
| audit_date | datetime | 审批日期 |
| balance_date | datetime | 余额日期 |
| status | varchar | 工单状态 |
| stage_plan_nos | varchar | 分期计划号列表 |
| adjust | varchar | 调账信息 |
| repay_explain | varchar | 还款说明 |
| collection_account | varchar | 收款账户 |
| extend | varchar | 扩展字段 |
| certificate | text | 凭证信息（BLOB） |
| transfer_information | text | 转账信息（BLOB，已废弃） |
| reject_reason | text | 驳回原因（BLOB） |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### offline_repay_order_info（线下还款订单信息表）

**表说明**：记录线下还款工单关联的订单金额明细

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| work_order_no | varchar | 工单号（关联 work_order） |
| order_no | varchar | 订单号 |
| stage_plan_no | varchar | 分期计划号 |
| bank | varchar | 银行 |
| uid | varchar | 用户标识 |
| amount | int | 金额（分） |
| principal | int | 本金（分） |
| fee | int | 费用（分） |
| interest | int | 利息（分） |
| late_fee | int | 滞纳金（分） |
| warranty_fee | int | 担保费（分） |
| amc_fee | int | 资管费（分） |
| early_settle_damages | int | 提前结清违约金（分） |
| early_settle_fee | int | 提前结清费（分） |
| early_settle_flag | boolean | 是否提前结清 |
| message | varchar | 消息 |
| asset_id | varchar | 资产标识 |
| exceed_status | varchar | 超额状态 |
| obtained_label | varchar | 获取标签 |
| extend | varchar | 扩展字段 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### offline_repay_plan_deduct_status（线下还款分期扣款状态表）

**表说明**：记录线下还款每期的扣款执行状态

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | int | 主键 |
| stage_plan_no | varchar | 分期计划号 |
| status | varchar | 扣款状态 |
| remit_serial | varchar | 汇款流水号 |
| work_order_no | varchar | 工单号（关联 work_order） |
| amount | int | 金额（分） |
| principal | int | 本金（分） |
| interest | int | 利息（分） |
| late_fee | int | 滞纳金（分） |
| fee | int | 费用（分） |
| amc_fee | int | 资管费（分） |
| exception_msg | varchar | 异常信息 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### offline_other_repay_feature（线下其他还款特征表）

**表说明**：记录用户线下还款的历史特征信息

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | int | 主键 |
| uid | varchar | 用户标识 |
| reserve_no | varchar | 预约编号（关联 reserve_info） |
| order_repay_count | int | 订单还款次数 |
| last_order_no | varchar | 最近订单号 |
| last_bank_serial | varchar | 最近银行流水号 |
| last_payment_name | varchar | 最近付款人姓名 |
| last_payment_account | varchar | 最近付款人账户 |
| last_trans_date | datetime | 最近转账日期 |
| income_time | datetime | 入账时间 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### reconciliation（对账记录表）

**表说明**：记录挂销帐对账的执行过程和结果

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| reconciliation_no | varchar | 对账编号 |
| reconciliation_type | varchar | 对账类型 |
| business_date | date | 业务日期 |
| reconciliation_date | date | 对账日期 |
| upload_file_status | varchar | 上传文件状态 |
| reconciliation_status | varchar | 对账状态 |
| reconciliation_result | varchar | 对账结果 |
| reconciliation_party_number | int | 对账方笔数 |
| reconciliation_party_total_amount | decimal | 对账方总金额 |
| reconciled_party_number | int | 被对方笔数 |
| reconciled_party_total_amount | decimal | 被对方总金额 |
| different_number | int | 差异笔数 |
| different_amount | decimal | 差异金额 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### online_banking_record（网银流水表）

**表说明**：记录上传的网银流水数据

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| reconciliation_no | varchar | 对账编号（关联 reconciliation） |
| transfer_date | varchar | 转账日期 |
| transfer_time | varchar | 转账时间 |
| transfer_amount | int | 转账金额（分） |
| serial_number | varchar | 流水号 |
| status | varchar | 状态 |
| error_msg | varchar | 错误信息 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### reconciliation_variance_details（对账差异明细表）

**表说明**：记录对账过程中发现的差异明细

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| reconciliation_no | varchar | 对账编��（关联 reconciliation） |
| business_date | varchar | 业务日期 |
| reconciliation_type | varchar | 对账类型 |
| serial_number | varchar | 流水号 |
| work_order_no | varchar | 工单号 |
| difference_type | varchar | 差异类型 |
| different_amount | int | 差异金额（分） |
| repay_channel | varchar | 还款渠道 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### reconciliation_operation_log（对账操作日志表）

**表说明**：记录对账操作的审计日志

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| reconciliation_no | varchar | 对账编号（关联 reconciliation） |
| operator | varchar | 操作人 |
| department | varchar | 部门 |
| operation_content | varchar | 操作内容 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### recreate_order（重建订单表）

**表说明**：记录需要重建的订单信息

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| docking_order_no | varchar | 对接订单号 |
| docking_bank | varchar | 对接银行 |
| docking_asset_id | varchar | 对接资产标识 |
| status | varchar | 状态 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### recreate_ticket（重建工单表）

**表说明**：记录重建订单的审批工单

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| recreate_no | varchar | 重建编号 |
| asset_id | varchar | 资产标识 |
| status | varchar | 状态 |
| submit_by | varchar | 提交人 |
| submit_comment | varchar | 提交备注 |
| submit_time | datetime | 提交时间 |
| audit_no | varchar | 审批单号 |
| audit_by | varchar | 审批人 |
| audit_comment | varchar | 审批意见 |
| audit_time | datetime | 审批时间 |
| update_by | varchar | 更新人 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### hierarchy_order（分层订单表）

**表说明**：记录分层还款的订单配置

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| hierarchy_order_name | varchar | 分层订单名称 |
| hierarchy_order_code | varchar | 分层订单编码 |
| created_by | varchar | 创建人 |
| updated_by | varchar | 更新人 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### hierarchy_repayment_entry（分层还款条目表）

**表说明**：记录分层还款的条目配置

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | int | 主键 |
| hierarchy_repayment_entry_code | varchar | 条目编码 |
| hierarchy_repayment_entry_name | varchar | 条目名称 |
| hierarchy_repayment_entry_desciption | varchar | 条目描述 |
| hierarchy_repayment_entry_order | varchar | 条目顺序 |
| start | varchar | 起始标识 |
| flage | varchar | 标记 |
| entry_orders_caption | varchar | 条目订单标题 |
| created_by | varchar | 创建人 |
| updated_by | varchar | 更新人 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### t_remittance_order_info（汇款订单信息表）

**表说明**：记录汇款订单的详细信息

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | int | 主键 |
| task_no | varchar | 任务号（关联 work_order） |
| docking_order_no | varchar | 对接订单号 |
| contract_no | varchar | 合同号 |
| stage_order_no | varchar | 分期订单号 |
| identification_no | varchar | 身份证号 |
| compensate_status | boolean | 补偿状态 |
| order_status | varchar | 订单状态 |
| docking_order_status | varchar | 对接订单状态 |
| status | varchar | 状态 |
| message | varchar | 消息 |
| business_type | varchar | 业务类型 |
| amount | int | 金额（分） |
| principal | int | 本金（分） |
| docking_real_amount | int | 对接实际金额（分） |
| reversed_amount | int | 冲正金额（分） |
| fee | int | 费用（分） |
| warranty_fee | int | 担保费（分） |
| amc_fee | int | 资管费（分） |
| payed_amount | int | 已付金额（分） |
| name | varchar | 姓名 |
| uid | varchar | 用户标识 |
| customer_no | varchar | 客户号 |
| bank | varchar | 银行 |
| extend | varchar | 扩展字段 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### t_remittance_work_order（汇款工单表）

**表说明**：记录汇款处理的审批工单

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | int | 主键 |
| task_no | varchar | 任务号 |
| work_order_no | varchar | 工单号 |
| deal_type | varchar | 处理类型 |
| deal_explain | varchar | 处理说明 |
| deal_reason | varchar | 处理原因 |
| certificate | varchar | 凭证 |
| operator | varchar | 操作人 |
| operator_date | datetime | 操作日期 |
| approver | varchar | 审批人 |
| auditor_date | datetime | 审批日期 |
| task_status | varchar | 任务状态 |
| bank | varchar | 银行 |
| asset_id | varchar | 资产标识 |
| loan_time_sum | int | 借款次数合计 |
| loan_amount_sum | int | 借款金额合计（分） |
| reject_reason | varchar | 驳回原因 |
| message | varchar | 消息 |
| extend | varchar | 扩展字段 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### point_adjust_work（积分调整工单表）

**表说明**：记录积分调整的审批工单

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| work_order_no | varchar | 工单号 |
| task_no | varchar | BPM 任务号 |
| activity_code | varchar | 活动编码 |
| adjust_num | int | 调整笔数 |
| adjust_point | int | 调整积分 |
| adjust_direction | varchar | 调整方向 |
| adjust_reason | varchar | 调整原因 |
| extend | varchar | 扩展字段 |
| operator_date | datetime | 操作日期 |
| operator_id | varchar | 操作人ID |
| operator_name | varchar | 操作人姓名 |
| auditor_date | datetime | 审批日期 |
| auditor_name | varchar | 审批人姓名 |
| reject_reason | varchar | 驳回原因 |
| status | varchar | 状态 |
| version | int | 版本号（乐观锁） |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

### point_adjust_work_detail（积分调整明细表）

**表说明**：记录积分调整工单中每个用户的调整明细

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键 |
| work_order_no | varchar | 工单号（关联 point_adjust_work） |
| customer_no | varchar | 客户号 |
| uid | varchar | 用户标识 |
| name | varchar | 姓名 |
| biz_serial | varchar | 业务流水号 |
| original_biz_serial | varchar | 原始业务流水号 |
| point | int | 积分 |
| account_point | int | 账户积分 |
| status | varchar | 状态 |
| error_code | varchar | 错误码 |
| error_msg | varchar | 错误信息 |
| version | int | 版本号（乐观锁） |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

---

## 分库分表策略

没有。系统不使用分库分表，所有业务表在 accountingoperation 单库中。

---

## 数据生命周期

### 数据保留策略

| 数据类型 | 保留期限 | 说��� |
|---------|---------|------|
| 扣款流水 | 永久 | 金融交易数据，需长期保留 |
| 退款记录 | 永久 | 金融交易数据，需长期保留 |
| 调账工单 | 永久 | 审计追溯需要 |
| 溢缴款记录 | 永久 | 资金流转数据 |
| 对账记录 | 永久 | 审计追溯需要 |
| 定时任务信息 | 永久 | t_timing_job_info 记录任务执行状态 |

### 数据清理

没有。系统未配置自动数据清理策略，所有数据永久保留。

---

## 数据迁移

> DDL 变更规则、审批流程见 [约束 - 数据库变更](constraints.md#数据库变更)

---

## MCP 工具查询

> 实时表结构和数据请通过 MCP 工具查询

**查询表结构**：
```
mcp__sh_database_search__list_tables_struct
  - instanceName: accountingoperation 实例
  - schemaName: accountingoperation
  - tableNames: [表名]
```

**查询表数据**：
```
mcp__sh_database_search__exec_query
  - instanceName: accountingoperation 实例
  - schemaName: accountingoperation
  - queryStatement: SELECT ...
```

---

## 相关文档

- [系统概览](overview.md) - 数据规模
- [业务模型](business-model.md) - 实体关系
- [技术约束](constraints.md) - 数据库约束