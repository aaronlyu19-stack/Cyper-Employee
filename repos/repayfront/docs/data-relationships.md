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
| **数据库名** | repayfront |
| **字符集** | utf8mb4 |
| **连接配置** | `jdbc:mysql://${mysql.address.repayfront}/repayfront`，Vault 凭证管理 |

---

## 核心数据表

### 表清单

| 表名 | 说明 | 数据量级 | 核心索引 |
|------|------|---------|---------|
| audit_record | 提前结清正式审核记录 | 待补充 | uid, audit_submit_no, biz_serial, repay_element_no |
| pre_audit_record | 提前结清预审记录 | 待补充 | uid, stg_ord_no |
| audit_policy | 审核策略配置 | 少量（配置数据） | policy_code, status |
| pre_audit_policy | 预审规则配置 | 少量（配置数据） | rule_type, status, priority |
| biz_map | 白名单（业务映射） | 待补充 | key+value, status |
| biz_map_change_log | 白名单变更日志 | 待补充 | biz_map_id |

---

## 表关系图

```mermaid
erDiagram
    audit_policy ||--o{ audit_record : "策略匹配生成审核记录"
    pre_audit_policy ||--o{ pre_audit_record : "预审规则命中生成预审记录"
    audit_record ||--|| pre_audit_record : "正式审核关联预审"
    biz_map ||--o{ biz_map_change_log : "白名单变更日志"

    audit_record {
        bigint id PK
        varchar audit_submit_no "审核提交编号"
        varchar biz_serial "业务流水号"
        varchar uid "用户ID"
        varchar applicant_type "申请人类型"
        varchar applicant_id "申请人ID"
        varchar audit_biz_type "审核业务类型"
        varchar repay_category "还款类别"
        varchar repay_element_no "还款要素编号"
        varchar policy_code "匹配的策略编码"
        varchar policy_capture_info "策略捕获信息(JSON)"
        varchar policy_match_action "策略匹配动作"
        varchar audit_status "审核状态"
        varchar audit_status_code "审核状态码"
        varchar approver_type "审批人类型"
        varchar approver_id "审批人ID"
        varchar approver_remark "审批备注"
        datetime audit_submit_time "审核提交时间"
        datetime audit_finish_time "审核完成时间"
        varchar repay_flow_id "全链路追踪ID"
        varchar extend "扩展字段(JSON)"
        int edition "乐观锁版本号"
        datetime created_at "创建时间"
        varchar created_by "创建人"
        datetime updated_at "更新时间"
        varchar updated_by "更新人"
    }

    audit_policy {
        bigint id PK
        varchar policy_code "策略编码"
        varchar policy_name "策略名称"
        varchar policy_desc "策略描述"
        text policy_config "策略配置(JSON)"
        varchar status "状态"
        int priority "优先级"
        varchar policy_match_action "匹配动作"
        int policy_edition "策略版本"
        varchar extend "扩展字段(JSON)"
        int edition "乐观锁版本号"
        datetime created_at "创建时间"
        varchar created_by "创建人"
        datetime updated_at "更新时间"
        varchar updated_by "更新人"
    }

    biz_map {
        bigint id PK
        varchar key "业务键"
        varchar value "业务值"
        varchar status "状态"
        datetime expired_at "失效时间"
        varchar expired_reason "失效原因"
        varchar extend "扩展字段(JSON)"
        int edition "乐观锁版本号"
        datetime created_at "创建时间"
        varchar created_by "创建人"
        datetime updated_at "更新时间"
        varchar updated_by "更新人"
    }

    pre_audit_record {
        bigint id PK
        varchar repay_flow_id "全链路追踪ID"
        varchar biz_serial "业务流水号"
        varchar uid "用户ID"
        varchar repay_element_no "还款要素编号"
        decimal repay_amount "还款金额"
        varchar repay_category "还款类别(STAGE/BILL)"
        varchar policy_code "命中的规则ID"
        varchar audit_status "预审状态"
        datetime created_at "创建时间"
        varchar created_by "创建人"
        datetime updated_at "更新时间"
        varchar updated_by "更新人"
    }

    pre_audit_policy {
        bigint id PK
        varchar rule_id "规则唯一标识"
        varchar rule_name "规则名称"
        varchar rule_type "规则类型(FIXED/CUSTOM)"
        int priority "优先级(FIXED:1-10,CUSTOM:11-100)"
        varchar rule_condition "规则条件(JSON)"
        varchar status "状态(ONLINE/OFFLINE)"
        varchar description "规则描述"
        datetime created_at "创建时间"
        varchar created_by "创建人"
        datetime updated_at "更新时间"
        varchar updated_by "更新人"
    }

    biz_map_change_log {
        bigint id PK
        bigint biz_map_id "关联白名单ID"
        varchar change_type "变更类型"
        varchar operator "操作人"
        datetime created_at "创建时间"
    }
```

---

## 数据字典

### audit_record（审核记录表）

**表说明**：提前结清正式审核记录，记录每次审核的申请信息、匹配策略、审批结果。

**枚举值**：

| 字段 | 枚举值 | 说明 |
|------|--------|------|
| audit_status | AUDITING | 审核处理中 |
| audit_status | ACCEPTED | 审核通过 |
| audit_status | REJECTED | 审核拒绝 |
| applicant_type | USER | 用户申请 |
| applicant_type | OPERATOR | 运营申请 |
| approver_type | SYSTEM | 系统自动审批 |
| approver_type | BPM | BPM 人工审批 |

---

### audit_policy（审核策略表）

**表说明**：审核策略配置，定义不同业务场景下的审核条件组合和匹配动作。策略变更需通过 BPM 审批。

**枚举值**：

| 字段 | 枚举值 | 说明 |
|------|--------|------|
| status | ONLINE | 上线（生效中） |
| status | OFFLINE | 下线（不参与匹配） |
| status | DELETED | 已删除（逻辑删除） |

---

### pre_audit_record（预审记录表）

**表说明**：提前结清预审记录，记录预审阶段的自动判定结果。对应实体类 `TPreAuditRecord`。

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| repay_flow_id | varchar | 全链路追踪ID，关联 audit_record |
| biz_serial | varchar | 业务流水号 |
| uid | varchar | 用户ID |
| repay_element_no | varchar | 还款要素编号（借款订单号/账期号） |
| repay_amount | decimal | 还款金额 |
| repay_category | varchar | 还款类别 |
| policy_code | varchar | 命中的预审规则ID，关联 pre_audit_policy.rule_id |
| audit_status | varchar | 预审状态 |
| created_by | varchar | 创建人 |
| updated_by | varchar | 更新人 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

**枚举值**：

| 字段 | 枚举值 | 说明 |
|------|--------|------|
| repay_category | STAGE | 订单制（分期） |
| repay_category | BILL | 账期制（账单） |
| audit_status | AUTO_PASS | 自动通过 |
| audit_status | MANUAL_AUDIT | 需人工审核 |
| audit_status | EXCEED_LIMIT | 超限（命中规则但超出阈值） |

---

### pre_audit_policy（预审规则表）

**表说明**：预审规则配置，定义提前结清预审阶段的自动通过规则。分为固定规则（FIXED，priority 1-10）和可配置规则（CUSTOM，priority 11-100）。对应实体类 `TPreAuditPolicy`。

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| rule_id | varchar | 规则唯一标识 |
| rule_name | varchar | 规则名称 |
| rule_type | varchar | 规则类型 |
| priority | int | 优先级（FIXED: 1-10，CUSTOM: 11-100） |
| rule_condition | varchar | 规则条件（JSON 格式） |
| status | varchar | 规则状态 |
| description | varchar | 规则描述（最大500字符） |
| created_by | varchar | 创建人 |
| updated_by | varchar | 更新人 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |

**枚举值**：

| 字段 | 枚举值 | 说明 |
|------|--------|------|
| rule_type | FIXED | 固定规则（系统内置，不可删除） |
| rule_type | CUSTOM | 可配置规则（运营配置） |
| status | ONLINE | 上线 |
| status | OFFLINE | 下线 |

---

### biz_map（白名单表）

**表说明**：业务映射表，用于提前结清白名单管理。key 为业务键（如 EARLY_SETTLE_WHITELIST），value 为业务值（如用户 UID）。

**枚举值**：

| 字段 | 枚举值 | 说明 |
|------|--------|------|
| status | ACTIVE | 生效中 |
| status | EXPIRED | 已失效 |
| status | NULL | 历史数据，视为 ACTIVE（向下兼容） |

---

### biz_map_change_log（白名单变更日志表）

**表说明**：白名单变更审计日志，记录白名单的每次新增、修改、失效操作。对应实体类 `TBizMapChangeLog`。

---

## 分库分表策略

没有。系统使用单库单表，未进行分库分表。

---

## 数据生命周期

没有。代码中未发现定时清理任务或数据归档逻辑。

---

## 数据迁移

> DDL 变更规则、审批流程见 [约束 - 数据库变更](constraints.md#数据库变更)

---

## MCP 工具查询

> 实时表结构和数据请通过 MCP 工具查询

**查询表结构**：
```
mcp__sh_database_search__list_tables_struct
  - instanceName: repayfront
  - schemaName: repayfront
  - tableNames: audit_record / audit_policy / pre_audit_record / pre_audit_policy / biz_map / biz_map_change_log
```

---

## 相关文档

- [系统概览](overview.md) - 数据规模
- [业务模型](business-model.md) - 实体关系
- [技术约束](constraints.md) - 数据库约束