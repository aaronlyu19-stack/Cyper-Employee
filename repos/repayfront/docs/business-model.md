# 业务模型

> **维度 2.4**：领域模型、状态机、领域不变量
>
> **本文档职责**：描述领域实体、实体间关系（不含字段）、状态机、业务流程、领域事件、领域不变量（与实体状态直接相关的约束）
>
> **不在本文档范围**：表字段详情和数据字典 → `data-relationships.md`；技术实现模式 → `technical-architecture.md`；系统级业务规则（金额上限、频次限制等） → `constraints.md`

---

## 核心领域模型

### 实体关系图

> 仅展示实体间关系，不含字段定义。完整表结构见 [数据关系](data-relationships.md)。

```mermaid
erDiagram
    AuditPolicy ||--o{ AuditRecord : "匹配策略生成审核记录"
    PreAuditPolicy ||--o{ PreAuditRecord : "预审规则命中生成预审记录"
    AuditRecord ||--|| PreAuditRecord : "正式审核关联预审记录"
    BizMap ||--o{ BizMapChangeLog : "白名单变更日志"
    PreAuditPolicy }o--|| AuditPolicy : "预审规则引用审核策略"
```

---

## 核心实体

### AuditRecord（审核记录）

**定义**：提前结清正式审核记录，记录用户提交的提前结清审核申请及其审批结果。

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| uid | String | 用户 ID |
| stg_ord_no | String | 分期订单号 |
| audit_status | String | 审核状态（AUDITING/ACCEPTED/REJECTED） |
| applicant_type | String | 申请人类型（USER/OPERATOR） |
| approver_type | String | 审批人类型（SYSTEM/BPM） |
| bpm_process_id | String | BPM 流程实例 ID |
| flow_id | String | 全链路追踪 ID |

**领域不变量**：
- 同一用户同一订单在 AUDITING 状态下不能重复提交审核
- 审核记录一旦进入终态（ACCEPTED/REJECTED）不可回退
- BPM 审批结果消费时通过分布式锁保证幂等

> 系统级业务规则（金额上限、频次限制、合规要求等）见 [约束](constraints.md#业务规则)
- 创建：提前结清审核提交（`repayAuditSubmit`），经预审判定需人工审核时创建
- 更新：BPM 审批完成后消费 MQ 消息更新状态
- 终态：ACCEPTED（审核通过）或 REJECTED（审核拒绝）

---

### PreAuditRecord（预审记录）

**定义**：提前结清预审记录，记录预审阶段的自动判定结果（白名单自动通过、规则自动通过、需人工审核等）。

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| uid | String | 用户 ID |
| stg_ord_no | String | 分期订单号 |
| pre_audit_result | String | 预审结果（AUTO_PASS/MANUAL_AUDIT） |
| match_rule_id | String | 命中的预审规则 ID |
| flow_id | String | 全链路追踪 ID |

**领域不变量**：
- 预审结果为 AUTO_PASS 时不创建正式审核记录，直接通过
- 预审记录创建后不可修改

---

### AuditPolicy（审核策略）

**定义**：审核策略配置，定义不同业务场景下的审核规则（资方银行、客群、金额范围等条件组合），匹配后决定审核方式。

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| policy_name | String | 策略名称 |
| status | String | 策略状态（ONLINE/OFFLINE/DELETED） |
| priority | Integer | 优先级（数值越小优先级越高） |
| articles | JSON | 策略条款（多个条件区段的组合） |
| match_action | String | 匹配动作 |

**领域不变量**：
- 策略变更（新增/修改/上下线）需通过 BPM 审批
- 同一优先级不允许重复
- DELETED 状态为逻辑删除终态

> 系统级业务规则见 [约束](constraints.md#业务规则)
- 创建：运营后台提交 BPM 审批后创建
- 更新：BPM 审批通过后生效
- 终态：DELETED（逻辑删除）

---

### PreAuditPolicy（预审规则）

**定义**：预审规则配置，定义提前结清预审阶段的自动通过规则。分为固定规则（系统内置）和可配置规则（运营配置）。

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| rule_name | String | 规则名称 |
| rule_type | String | 规则类型（FIXED/CUSTOM） |
| status | String | 状态（ONLINE/OFFLINE） |
| priority | Integer | 优先级（FIXED: 1-10, CUSTOM: 11-100） |
| rule_condition | JSON | 规则条件（特征查询条件） |

**领域不变量**：
- FIXED 类型规则不可删除、不可调整优先级
- CUSTOM 类型规则优先级范围 11-100
- 预审规则按优先级顺序匹配，命中即停止

---

### BizMap（白名单）

**定义**：业务映射表，用于提前结清白名单管理。白名单内的用户提前结清时自动通过预审。

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| biz_key | String | 业务键（如 EARLY_SETTLE_WHITELIST） |
| biz_value | String | 业务值（如用户 UID） |
| status | String | 状态（ACTIVE/EXPIRED，NULL 兼容为 ACTIVE） |

**领域不变量**：
- 同一 biz_key + biz_value 组合唯一
- 历史数据 status=NULL 视为 ACTIVE（向下兼容）
- 白名单变更需记录到 BizMapChangeLog

---

### BizMapChangeLog（白名单变更日志）

**定义**：白名单变更审计日志，记录白名单的每次新增、修改、失效操作。

**关键属性**：

| 字段 | 类型 | 说明 |
|------|------|------|
| biz_map_id | Long | 关联的白名单记录 ID |
| change_type | String | 变更类型（ADD/UPDATE/EXPIRE） |
| operator | String | 操作人 |

**领域不变量**：
- 变更日志只追加不修改

---

## 状态机

### AuditRecord 状态流转

```mermaid
stateDiagram-v2
    [*] --> AUDITING: 提交审核（repayAuditSubmit）
    AUDITING --> ACCEPTED: BPM审批通过（MQ消费）
    AUDITING --> REJECTED: BPM审批拒绝（MQ消费）
    ACCEPTED --> [*]
    REJECTED --> [*]
```

### 状态定义

| 状态 | 值 | 说明 | 是否终态 |
|------|------|------|---------|
| 审核处理中 | AUDITING | 已提交 BPM，等待审批 | 否 |
| 审核通过 | ACCEPTED | BPM 审批通过，可继续还款 | 是 |
| 审核拒绝 | REJECTED | BPM 审批拒绝，不可还款 | 是 |

### 状态流转规则

**AUDITING → ACCEPTED**：
- 前置条件：BPM 返回审批通过结果
- 触发事件：`RepayAuditSubmitConsumer` 消费 MQ 消息
- 后置操作：发送审核结果 MQ 通知下游（`RepayAuditResultMsgHelper`）

**AUDITING → REJECTED**：
- 前置条件：BPM 返回审批拒绝结果
- 触发事件：`RepayAuditSubmitConsumer` 消费 MQ 消息
- 后置操作：发送审核结果 MQ 通知下游、发送监控 MQ（`RepayAuditMonitorMsgHelper`）

---

### AuditPolicy 状态流转

```mermaid
stateDiagram-v2
    [*] --> OFFLINE: 新建策略（BPM审批通过后）
    OFFLINE --> ONLINE: 上线（BPM审批通过）
    ONLINE --> OFFLINE: 下线（BPM审批通过）
    ONLINE --> DELETED: 删除（BPM审批通过）
    OFFLINE --> DELETED: 删除（BPM审批通过）
    DELETED --> [*]
```

### 状态定义

| 状态 | 值 | 说明 | 是否终态 |
|------|------|------|---------|
| 上线 | ONLINE | 策略生效中，参与审核匹配 | 否 |
| 下线 | OFFLINE | 策略已下线，不参与匹配 | 否 |
| 已删除 | DELETED | 逻辑删除 | 是 |

---

### BizMap 状态流转

```mermaid
stateDiagram-v2
    [*] --> ACTIVE: 新增白名单
    ACTIVE --> EXPIRED: 白名单失效（whiteListUpdate）
    EXPIRED --> ACTIVE: 重新激活（whiteListUpdate）
    ACTIVE --> [*]
    EXPIRED --> [*]
```

---

### PreAuditPolicy 状态流转

```mermaid
stateDiagram-v2
    [*] --> ONLINE: 创建规则
    ONLINE --> OFFLINE: 下线规则
    OFFLINE --> ONLINE: 上线规则
```

---

## 业务流程

### 提前结清预审流程

> 详见 [current/提前结清审核.md](current/提前结清审核.md)

```mermaid
flowchart TD
    Start([预审请求]) --> WL{白名单检查}
    WL -->|命中白名单| PASS[AUTO_PASS]
    WL -->|未命中| OT{订单类型检查}
    OT -->|无缝V2/AnyRepay| PASS
    OT -->|其他| AR{审核记录检查}
    AR -->|当日已通过| PASS
    AR -->|当日已拒绝| REJECT_CHECK{当日拒绝次数检查}
    REJECT_CHECK -->|超限| MANUAL[MANUAL_AUDIT]
    REJECT_CHECK -->|未超限| CUSTOM{自定义特征规则检查}
    AR -->|无记录| CUSTOM
    CUSTOM -->|命中自动通过规则| PASS
    CUSTOM -->|未命中| MANUAL
    PASS --> Record1[记录预审结果]
    MANUAL --> Record2[记录预审结果]
    Record1 --> End([返回结果])
    Record2 --> End
```

### 还款校验流程

> 详见 [current/还款校验.md](current/还款校验.md)

```mermaid
flowchart TD
    Start([还款校验请求]) --> BF[BizFlow 流程编排]
    BF --> DG[降级检查]
    DG --> AV[可用性检查]
    AV --> SP[分期方案校验]
    SP --> FP[资金方校验]
    FP --> DC[默认扣款卡检查]
    DC --> MORE[...更多校验节点]
    MORE --> Result{所有校验通过?}
    Result -->|是| OK[返回可还款]
    Result -->|否| FAIL[返回拒绝原因]
```

### 还款置灰流程

> 详见 [current/还款置灰.md](current/还款置灰.md)

```mermaid
flowchart TD
    Start([置灰检查请求]) --> MODE{检查模式}
    MODE -->|MULTI_SETTLE| MS[多笔结清检查]
    MODE -->|MULTI_REPAY| MR[多笔还款检查]
    MODE -->|SINGLE_REPAY| SR[单笔还款检查]
    MS --> BF[BizFlow 编排执行]
    MR --> BF
    SR --> BF
    BF --> Result{校验结果}
    Result -->|通过| ENABLE[按钮可用]
    Result -->|不通过| GRAY[按钮置灰 + 提示语]
```

---

## 领域事件

| 事件 | 触发时机 | 携带数据 | 订阅方 |
|------|---------|---------|--------|
| RepayAuditResultMsg | 审核记录状态变更为 ACCEPTED/REJECTED | uid, stg_ord_no, audit_status, flow_id | 下游系统（通过 MQ） |
| RepayAuditMonitorMsg | 审核记录状态变更 | uid, stg_ord_no, audit_status, 审核详情 | 监控系统（通过 MQ） |
| BPM 审批结果 | BPM 审批完成 | bpm_process_id, 审批结果 | RepayAuditSubmitConsumer / AuditPolicyUpdateConsumer |

---

## 相关文档

- [系统概览](overview.md) - 核心能力、业务范围
- [技术架构](technical-architecture.md) - 事件驱动架构
- [数据关系](data-relationships.md) - 完整表结构、字段定义、数据字典