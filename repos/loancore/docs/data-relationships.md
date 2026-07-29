# 数据表关系

> **维度 2.5**：表清单、ER 图、数据字典、分库分表策略、数据生命周期
>
> **本文档职责**：描述"数据存在哪、怎么关联"——完整表清单（含数据量）、ER 图（含字段）、MCP 查询方式
>
> **不在本文档范围**：领域关系图 → `business-model.md`；DDL 变更规则 → `constraints.md`

---

## 数据库概览

| 项目 | 内容 |
|------|------|
| **数据库类型** | MySQL |
| **主库** | loancore（实例：dsloankernel） |
| **分库** | zhxloancore_0~3（中华信资方）、loancorexd0~1（新分库） |
| **聚焦库** | focusloancore（查询优化） |
| **字符集** | utf8mb4（批量表）/ utf8（核心表，历史原因） |
| **分片中间件** | ShardingSphere |

---

## 核心数据表

### 主要业务表

| 表名 | 说明 | 数据量 | 重要程度 |
|------|------|--------|---------|
| **account** | 信贷账户表 | ~1501 万 | 核心 |
| **cls_loan** | 借据信息表 | ~1523 万 | 核心 |
| **cls_term** | 借据期供信息表 | ~1.48 亿 | 核心 |
| **cls_order** | 支付订单信息表 | ~1.60 亿 | 核心 |
| **cls_loan_reg** | 借据登记表 | ~7289 万 | 核心 |
| **cls_loan_def** | 借据定义表 | ~7318 万 | 核心 |
| **cls_loan_ext** | 订单扩展表（APR 算费） | ~1561 万 | 重要 |
| **cls_loan_log** | 借据日志表 | ~1.48 亿 | 审计 |
| **cls_loan_event** | 借据事件表 | ~3.57 亿 | 审计 |
| **cls_term_ext** | 期供扩展表 | ~6875 万 | 重要 |
| **cls_term_log** | 分期日志表 | ~5570 万 | 审计 |
| **cls_ledger_seq** | 借据台账序列表 | ~9699 万 | 核心 |
| **cls_loan_acct** | 借款账户表 | ~8793 万 | 核心 |
| **cls_txn** | 交易流水表 | ~1858 万 | 核心 |
| **cls_txn_adj_reg** | 调账登记表 | ~5513 万 | 重要 |
| **cls_txn_gl** | 交易总账流水表 | ~8300 万 | 核心 |
| **cls_stmt** | 账单表 | ~786 万 | 重要 |
| **cls_loan_tag** | 借据资产打标表 | ~138 万 | 重要 |
| **cls_term_tag** | 期供资产打标表 | ~832 万 | 重要 |
| **cls_loan_snapshot** | 订单分期快照表 | ~24 万 | 辅助 |

### 子借据相关（资方拆分）

| 表名 | 说明 | 数据量 |
|------|------|--------|
| **cls_sub_loan** | 对客子借据信息表 | ~53 万 |
| **cls_sub_loan_log** | 对客子借据日志表 | ~32 万 |
| **cls_sub_term** | 对客子期供信息表 | ~483 万 |
| **cls_sub_term_log** | 分期日志表 | ~1344 万 |
| **cls_sub_term_ext** | 子期供扩展表 | ~40 万 |

### 特殊业务表

| 表名 | 说明 | 数据量 |
|------|------|--------|
| **cls_refund_flow** | 退款流水表 | ~196 万 |
| **cls_return_flow** | 退货流水表 | ~22 万 |
| **cls_negotiate_flow** | 协商还款流水表 | 49 |
| **cls_term_negotiate** | 协商还款计划表 | 153 |
| **offline_repay_reserve_info** | 线下还款预约信息表 | ~24 万 |
| **offline_repay_reserve_detail** | 线下还款预约明细表 | ~38 万 |
| **cls_repay_plan_recon** | 外部对接方对账表 | ~8307 万 |
| **cls_user_product_tag** | 用户产品标签表 | ~1269 万 |
| **cls_user_status_msg** | 消息记录表 | ~2792 万 |
| **cls_loan_monitor** | 核心借据监控表 | ~4176 万 |
| **cls_loan_age_hst** | 借据账龄历史表 | ~4433 万 |

### 批量/系统表

| 表名 | 说明 | 数据量 |
|------|------|--------|
| **kb_system_status** | 系统状态表（日切状态） | 1 |
| **cls_cutday_rec** | 核心日切记录表 | 1660 |
| **cls_batch_status** | 批量状态表 | 1 |
| **cls_batch_warning** | 批量警告信息表 | ~626 万 |
| **kb_job_execution** | Spring Batch 任务执行记录 | ~75 万 |
| **kb_step_execution** | Spring Batch 步骤执行记录 | ~5109 万 |
| **data_migrate_task** | 数据迁移任务 | 93 |

---

## 表关系图

```mermaid
erDiagram
    account ||--o{ cls_loan : "uid 关联"
    cls_loan ||--o{ cls_term : "loanId"
    cls_loan ||--o{ cls_order : "loanId"
    cls_loan ||--|| cls_loan_reg : "loanId"
    cls_loan ||--|| cls_loan_def : "loanId"
    cls_loan ||--|| cls_loan_ext : "loanId"
    cls_loan ||--o{ cls_loan_log : "loanId"
    cls_loan ||--o{ cls_loan_tag : "loanId"
    cls_loan ||--o{ cls_loan_event : "loanId"
    cls_loan ||--o{ cls_sub_loan : "loanId"
    cls_loan ||--o{ cls_ledger_seq : "loanId"
    cls_loan ||--o{ cls_txn : "loanId"
    cls_term ||--o{ cls_term_log : "termId"
    cls_term ||--|| cls_term_ext : "termId"
    cls_term ||--o{ cls_term_tag : "termId"
    cls_sub_loan ||--o{ cls_sub_term : "subLoanId"
    cls_txn ||--o{ cls_txn_gl : "txnId"
    cls_txn ||--o{ cls_txn_adj_reg : "txnId"

    account {
        bigint id PK
        varchar uid UK
        varchar status
    }
    cls_loan {
        bigint id PK
        varchar uid
        varchar loanStatus
        int termNo
        decimal amount
    }
    cls_term {
        bigint id PK
        bigint loanId FK
        varchar termStatus
        date pmtDueDate
    }
    cls_order {
        bigint id PK
        bigint loanId FK
        varchar orderStatus
        decimal amount
    }
```

---

## 分库分表策略

| 维度 | 规则 |
|------|------|
| **分片键** | `uid`（用户 ID）—— 所有核心表统一按 uid 分库 |
| **分库数** | 2 库（ds_0, ds_1），默认路由 ds_0 |
| **分片算法** | `UidShardingDatabaseAlgorithm`, `UidShardingTableAlgorithm` |
| **分片表** | account, cls_loan, cls_term, cls_order, cls_loan_def, cls_loan_ext, cls_loan_log, cls_loan_reg, cls_loan_tag, cls_term_ext, cls_term_log, cls_term_tag, cls_ledger_seq, cls_sub_loan, cls_sub_term 等 |
| **批量任务分片** | `batch_job_data`, `batch_skip_record` 按 `shard_num` 分 2 库 |

---

## MCP 工具查询

> 实时表结构和数据请通过 MCP 工具查询

**查询表结构**：
```
mcp__sh_database_search__list_tables_struct
  - instanceName: dsloankernel
  - schemaName: loancore
  - tableNames: cls_loan,cls_term,cls_order
```

**查询表清单**：
```
mcp__sh_database_search__get_tables
  - instanceName: dsloankernel
  - schemaName: loancore
```

**查询数据**：
```
mcp__sh_database_search__exec_query
  - instanceName: dsloankernel
  - schemaName: loancore
  - queryStatement: SELECT ...
```

---

## 相关文档

- [系统概览](overview.md) - 数据规模
- [业务模型](business-model.md) - 实体关系
- [约束](constraints.md) - 数据库约束、分库规则
