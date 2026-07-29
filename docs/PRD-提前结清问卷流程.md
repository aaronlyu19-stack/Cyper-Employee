# 提前结清问卷流程 — 产品需求文档

| 属性 | 内容 |
|------|------|
| **文档版本** | v1.1 |
| **创建日期** | 2026-05-11 |
| **最后更新** | 2026-05-21 |
| **作者** | 数账 |
| **状态** | 修订中 |
| **关联系统** | repayengine、repayfront、Hengine策略引擎、借还详情页（C端） |

---

## 一、背景与目标

### 1.1 背景

当前提前结清流程：用户点击「提前结清」→ 生成 flow id → 账务校验 → 试算 → 提交预审。整个链路对用户是透明的，运营侧缺乏对用户"为什么提前结清"的信息收集手段。

此外，部分用户可能因临时资金宽裕而提前结清，并非真的有流失意愿。通过在结清链路中插入问卷，可以实现两个目的：

- **信息收集**：了解用户提前结清的真实动因
- **挽留导向**：通过问卷内容本身（如展示留贷权益）传递挽留信号

### 1.2 目标

在提前结清试算成功后、预审提交前，插入一个问卷流程。问卷是否展示及展示内容由 Hengine 策略引擎实时决策，C端以弹窗形式呈现。用户可选择**完成全部问卷后提交**或**点击跳过按钮直接进入预审环节**。

---

## 二、业务流程

### 2.1 整体流程图

```
用户点击「提前结清」
       │
       ▼
  生成 flow id
       │
       ▼
  账务校验 ──失败──→ 终止，提示原因
       │成功
       ▼
  提前结清试算（trial）
       │
       ├──失败──→ 终止，提示原因
       │
       ▼成功
  调用 Hengine 策略 ←────────────────────────────────┐
  （判断是否展示问卷 + 返回问卷内容）                    │
       │                                               │
       ├──策略异常/超时──→ 跳过问卷                      │
       │                                               │
       ├──策略返回【不展示】──→ 跳过问卷                  │
       │                                               │
       ├──策略返回【展示】+问卷结构校验不通过──→ 跳过问卷+告警  │
       │                                               │
       ▼策略返回【展示】+ 问卷内容                        │
  C端弹窗展示问卷（逐题翻页）                             │
       │                                               │
       ├──用户中途关闭──→ 下次从头开始 ─────────────────┘
       │
       ├──用户点击「跳过」（右上角）──→ 记录跳过行为 → 直通预审
       │
       ▼用户完成全部题目并提交
  后端保存问卷答案（关联 flow id）
       │
       ▼
  自动重新试算（trial）  ← 关键：提交问卷后重新试算
       │
       ▼成功
  提交预审（submit pre-audit）
       │
       ▼
  后续原有流程...
```

### 2.2 关键时序说明

| 步骤 | 触发方 | 说明 |
|------|--------|------|
| ① 首次试算 | 后端 | 原有流程，返回试算结果 |
| ② 调用 Hengine | repayfront/repayengine | 入参含 uid、订单信息、当日问卷完成情况等 |
| ③ 弹窗展示 | C端前端 | 策略返回需展示时弹窗，逐题翻页 |
| ④-1 提交答案 | C端前端 → 后端 | 一次性提交全部答案 |
| ④-2 点击跳过 | C端前端 → 后端 | 记录跳过行为，直通预审 |
| ⑤ 再次试算 | 后端自动触发 | 提交答案后自动触发；跳过场景无需重新试算 |
| ⑥ 提交预审 | 后端自动触发 | 同上 |

---

## 三、Hengine 策略规范

### 3.1 策略入参

策略引擎根据以下参数决定「是否展示问卷」及「展示什么内容」，其余参数支持按照特征添加。

| 参数域 | 参数名 | 类型 | 必填 | 说明 |
|--------|--------|------|------|------|
| 用户维度 | `uid` | String | 是 | 用户唯一标识 |
| 用户维度 | `userTags` | String[] | 否 | 用户标签/画像标签列表 |
| 借款维度 | `orderNo` | String | 是 | 订单编号 |
| 借款维度 | `remainingPrincipal` | Long | 是 | 剩余本金（分） |
| 借款维度 | `remainingInterest` | Long | 是 | 剩余利息（分）非试算 |
| 借款维度 | `remainingWarranty` | Long | 是 | 剩余担保费（分）非试算 |
| 借款维度 | `remainingAMC` | Long | 是 | 剩余AMC费（分）非试算 |
| 借款维度 | `remainingPeriods` | Integer | 是 | 剩余期数 |
| 借款维度 | `currentPeriod` | Integer | 是 | 当前期数（从1开始） |
| 产品维度 | `interestRate` | String | 否 | 对客利率 |
| 问卷状态 | `todayCompletedCountUser` | Integer | 是 | 当日该用户维度已完成问卷次数 |
| 问卷状态 | `todayCompletedCountOrder` | Integer | 是 | 当日该订单维度已完成问卷次数 |

### 3.2 策略返回值（JSON Schema）

策略返回统一 JSON，包含两个顶层字段：

```json
{
  "showSurvey": true,
  "surveyContent": { ... }
}
```

#### 3.2.1 `showSurvey`（Boolean）

- `true`：展示问卷
- `false`：不展示，流程直通预审

#### 3.2.2 `surveyContent`（Object，showSurvey=true 时必填）

```json
{
  "surveyId": "SURVEY_2026_001",
  "title": "提前结清确认",
  "description": "为更好为您服务，请完成以下问题",
  "questions": [
    {
      "questionId": "Q001",
      "sortOrder": 1,
      "title": "您提前结清的主要原因是什么？",
      "options": [
        {
          "optionId": "OPT001",
          "sortOrder": 1,
          "label": "资金充裕，不需要继续借贷"
        },
        {
          "optionId": "OPT002",
          "sortOrder": 2,
          "label": "对利率不满意"
        },
        {
          "optionId": "OPT003",
          "sortOrder": 3,
          "label": "找到了更合适的借贷产品"
        },
        {
          "optionId": "OPT004",
          "sortOrder": 4,
          "label": "其他原因"
        }
      ]
    },
    {
      "questionId": "Q002",
      "sortOrder": 2,
      "title": "是否有其他金融服务需求？",
      "options": [
        {
          "optionId": "OPT101",
          "sortOrder": 1,
          "label": "有，需要更大额度"
        },
        {
          "optionId": "OPT102",
          "sortOrder": 2,
          "label": "有，需要更长周期"
        },
        {
          "optionId": "OPT103",
          "sortOrder": 3,
          "label": "暂不需要"
        }
      ]
    }
  ]
}
```

#### 3.2.3 字段定义

| 层级 | 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|------|
| surveyContent | `surveyId` | String | 是 | 问卷模板ID，用于数据回溯 |
| surveyContent | `title` | String | 否 | 问卷弹窗标题 |
| surveyContent | `description` | String | 否 | 问卷引导文案（弹窗副标题/说明） |
| surveyContent | `questions` | Array | 是 | 题目列表，`sortOrder` 升序即为展示顺序 |
| questions[] | `questionId` | String | 是 | 题目唯一ID |
| questions[] | `sortOrder` | Integer | 是 | 题目排序序号（从1开始） |
| questions[] | `title` | String | 是 | 题目文案 |
| questions[] | `options` | Array | 是 | 选项列表（单选，≥2个选项） |
| options[] | `optionId` | String | 是 | 选项唯一ID |
| options[] | `sortOrder` | Integer | 是 | 选项排序序号（从1开始） |
| options[] | `label` | String | 是 | 选项展示文案 |

#### 3.2.4 约束规则

- `questions` 数量**无上限**，但单次问卷建议 ≤30 题（保障用户体验）
- 每题的 `options` 数量 ≥ 2
- 仅支持**单选题**（每个 question 下一个 option 被选中）
- `questionId`、`optionId` 在单份问卷内保持唯一

---

## 四、功能需求

### 4.1 问卷触发条件

| 条件 | 行为 |
|------|------|
| 账务校验 + 试算均成功 | 进入问卷判断 |
| Hengine 策略正常返回 `showSurvey=false` | 不展示问卷，直通预审 |
| Hengine 策略正常返回 `showSurvey=true` | 展示问卷 |
| Hengine 调用超时（建议阈值 500ms） | 降级：跳过问卷，直通预审 |
| Hengine 调用异常/返回格式非法 | 降级：跳过问卷，直通预审 + 触发告警 |

### 4.2 问卷填写规则

| 规则 | 说明 |
|------|------|
| 跳过按钮 | 弹窗右上角标题栏提供浅色「跳过」按钮，**始终可见**。用户点击后关闭弹窗、记录跳过行为、直通预审 |
| 翻页方向 | 仅支持向前，**不支持上一页** |
| 每页交互 | 用户选中选项后，点击「下一题」按钮进入下一页 |
| 最后一题 | 「下一题」按钮文案变为「提交问卷」 |
| 提交时机 | 点击「提交问卷」后，一次性提交全部答案 |
| 中途关闭 | 用户关闭弹窗/退出页面后，**下次重新进入从头开始**（不保留进度） |
| 跳过 vs 中途关闭 | **跳过**=主动点击跳过按钮→记录跳过+直通预审；**中途关闭**=系统返回键/手势/杀进程→不记录，下次从头开始 |

### 4.3 问卷提交

| 场景 | 行为 |
|------|------|
| 提交成功 | 自动重新试算 → 进入预审 |
| 提交失败（首次） | C端提示"提交失败，请重试"，允许重试 |
| 提交失败（多次，建议 ≥3次） | 降级跳过问卷，直通预审 + 触发告警 |
| 提交超时 | 同「提交失败」逻辑 |

### 4.4 用户跳过

| 场景 | 行为 |
|------|------|
| 用户点击「跳过」 | 调用跳过接口记录行为，关闭弹窗，直通预审 |
| 跳过按钮位置 | 弹窗右上角，标题栏内或紧邻标题栏，浅色文字按钮样式（如灰色 #999），始终可见 |
| 跳过确认 | **无需二次确认**，点击即生效 |
| 跳过接口调用失败 | 降级：关闭弹窗，直通预审（跳过记录写入失败不阻断主流程，但需告警） |
| 跳过后重新进入 | 同「中途关闭」逻辑：下次重新调用 Hengine 策略，从头开始 |

### 4.5 重新试算

问卷提交成功后，后端**自动触发重新试算**。C端用户无需再次点击「提前结清」按钮，感知为加载中的过渡态。

- 重新试算成功：继续提交预审（预审前的金额确认可复用现有交互）
- 重新试算失败：提示用户试算失败原因（复用现有错误提示）

> ⚠️ 注意：用户跳过问卷时，**无需重新试算**，直接用首次试算结果进入预审。

---

## 五、接口设计

### 5.1 获取问卷

```
GET/POST  /api/repay/settlement/survey/fetch
```

**入参：**

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `flowId` | String | 是 | 提前结清流程ID |
| `uid` | String | 是 | 用户ID |
| `loanId` | String | 是 | 借据ID |

**出参（正常展示问卷）：**

```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "showSurvey": true,
    "surveyContent": { /* 同 3.2.2 结构 */ }
  }
}
```

**出参（不展示问卷）：**

```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "showSurvey": false
  }
}
```

**出参（降级跳过）：**

```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "showSurvey": false,
    "skipReason": "hengine_timeout"  // timeout | error | invalid_response
  }
}
```

---

### 5.2 提交问卷答案

```
POST  /api/repay/settlement/survey/submit
```

**入参：**

```json
{
  "flowId": "SETTLE_FLOW_20260511_001",
  "surveyId": "SURVEY_2026_001",
  "answers": [
    {
      "questionId": "Q001",
      "selectedOptionId": "OPT002"
    },
    {
      "questionId": "Q002",
      "selectedOptionId": "OPT103"
    }
  ]
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `flowId` | String | 是 | 提前结清流程ID |
| `surveyId` | String | 是 | 问卷模板ID（Hengine策略返回） |
| `answers` | Array | 是 | 答案列表，必须覆盖所有题目 |
| `answers[].questionId` | String | 是 | 题目ID |
| `answers[].selectedOptionId` | String | 是 | 选中选项ID |

**出参（成功）：**

```json
{
  "code": 0,
  "msg": "提交成功",
  "data": {
    "submitted": true,
    "needRetrial": true
  }
}
```

**出参（失败）：**

```json
{
  "code": 10001,
  "msg": "问卷答案提交失败，请重试",
  "data": {
    "submitted": false,
    "retryable": true
  }
}
```

---

### 5.3 记录跳过问卷（新增）

```
POST  /api/repay/settlement/survey/skip
```

**入参：**

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `flowId` | String | 是 | 提前结清流程ID |
| `surveyId` | String | 是 | 问卷模板ID（当前展示的问卷） |
| `uid` | String | 是 | 用户ID |

**出参（成功）：**

```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "skipped": true
  }
}
```

**出参（失败）：**

```json
{
  "code": 10002,
  "msg": "跳过记录写入失败",
  "data": {
    "skipped": false
  }
}
```

> ⚠️ 注意：跳过接口调用失败时，前端不阻塞流程——关闭弹窗，直通预审。后端在失败时需触发告警。

---

## 六、C端交互设计

> **原型图：** 以下为 Pencil 生成的高保真原型图，覆盖完整操作流程的 4 个关键页面。

### 借还详情页

![借还详情页](提前结清问卷-问卷-借还详情页.png)

> 入口页：展示借款卡片（剩余本金 ¥50,000.00、6/12 期、年化利率 12.0%、下期还款日 2026-06-15），底部蓝色「提前结清」按钮。

### 问卷弹窗 - Q1（第1题，未选中状态）

![问卷Q1弹窗](提前结清问卷-问卷Q1弹窗.png)

> 展示：右上角浅色「跳过」按钮、进度 1/3、标题「提前结清确认」、第1题「您提前结清的主要原因是什么？」、4 个选项卡片（含单选圆圈）、底部「下一题」按钮置灰（未选中时不可点击）。

### 问卷弹窗 - Q3（最后一题，已选中状态）

![问卷Q3弹窗](提前结清问卷-问卷Q3最后一题.png)

> 展示：右上角浅色「跳过」按钮、进度 3/3、第3题「是否有其他金融服务需求？」、3 个选项（第一个带蓝色选中态+蓝色填充圆点）、底部「提交问卷」按钮蓝色激活态。注意跳过按钮始终可见。

### 结果页（提交/跳过后）

![结果页](提前结清问卷-问卷-结果页.png)

> 展示：绿色对勾图标 + 「计算完成」标题、结清明细卡片（剩余本金 ¥50,000.00 / 应还利息 ¥125.00 / 违约金 ¥0.00 / 合计 ¥50,125.00）、底部蓝色「确认结清」按钮。

### 6.1 入口

- **页面**：借还详情页
- **触发**：试算成功后，接口返回 `showSurvey=true` 时自动弹窗

### 6.2 弹窗样式规范

| 属性 | 规范 |
|------|------|
| 样式 | 居中模态弹窗（Modal），半透明遮罩层 |
| 标题区 | 展示 `surveyContent.title`，若无则使用默认文案「提前结清确认」 |
| 跳过按钮 | 位于弹窗**右上角**，标题栏内或紧邻标题栏，浅色文字按钮（建议色值 #999999，字号小于标题），文案「跳过」。**始终可见**，每道题翻页不隐藏 |
| 引导文案 | 展示 `surveyContent.description` |
| 题目区 | 展示当前题目 `question.title` |
| 选项区 | 单选按钮列表，展示 `option.label`，选中态高亮 |
| 进度 | 可展示 `当前题号 / 总题数`（如 "2 / 5"） |
| 操作按钮 | 选中选项前按钮置灰不可点击；选中后「下一题」可点击 |
| 最后一题 | 按钮文案变为「提交问卷」 |
| 关闭 | 系统返回键/手势关闭，行为等同于"中途关闭"（下次从头开始，不记录跳过） |

### 6.3 状态流转

```
弹窗打开 ──┬── [用户点击右上角「跳过」] → 调用跳过接口 → 关闭弹窗 → 直通预审
           │
           ├── [用户中途关闭/返回] → 弹窗关闭 → 下次从头开始
           │
           └── [选中选项] → 点击「下一题」→ 翻页动画 → 下一题展示
                                                           ↓（最后一题）
                                                     [选中选项] → 点击「提交问卷」
                                                           ↓
                                                     提交答案 loading
                                                           ↓
                                                     成功 → 自动重新试算
                                                     失败 → 重试 / 降级跳过
```

### 6.4 异常态 UI

| 场景 | UI 表现 |
|------|---------|
| Hengine 超时 | 弹窗不出现，直接进入 loading → 预审（用户无感） |
| 提交失败 | Toast 提示「提交失败，请重试」（≤3次）；超过阈值隐藏弹窗进入预审 |
| 跳过接口调用失败 | 关闭弹窗，直通预审（用户无感，后端触发告警） |
| 重新试算失败 | 复用现有试算失败提示 |

---

## 七、数据存储

### 7.1 问卷答案落库

问卷答案需要持久化存储，**具体落库系统由研发定义确认**（建议 repayengine 侧新建表或在 repayfront 侧落库）。

**建议表结构：**

```sql
-- 问卷答案主表
CREATE TABLE t_settlement_survey_answer (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    flow_id         VARCHAR(64)   NOT NULL COMMENT '提前结清流程ID',
    uid             VARCHAR(32)   NOT NULL COMMENT '用户ID',
    loan_id         VARCHAR(32)   NOT NULL COMMENT '借据ID',
    order_no        VARCHAR(64)   NOT NULL COMMENT '订单编号',
    survey_id       VARCHAR(64)   NOT NULL COMMENT '问卷模板ID',
    question_id     VARCHAR(64)   NOT NULL COMMENT '题目ID',
    question_title  VARCHAR(256)  NOT NULL COMMENT '题目文案（冗余，便于回溯）',
    selected_option_id   VARCHAR(64)   NOT NULL COMMENT '选中选项ID',
    selected_option_label VARCHAR(256) NOT NULL COMMENT '选中选项文案（冗余，便于回溯）',
    created_at      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_flow_id (flow_id),
    INDEX idx_uid (uid),
    INDEX idx_loan_id (loan_id),
    INDEX idx_created_at (created_at)
) COMMENT '提前结清问卷答案表';
```

### 7.2 跳过记录落库（新增）

```sql
-- 问卷跳过记录表
CREATE TABLE t_settlement_survey_skip (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    flow_id         VARCHAR(64)   NOT NULL COMMENT '提前结清流程ID',
    uid             VARCHAR(32)   NOT NULL COMMENT '用户ID',
    loan_id         VARCHAR(32)   NOT NULL COMMENT '借据ID',
    order_no        VARCHAR(64)   NOT NULL COMMENT '订单编号',
    survey_id       VARCHAR(64)   NOT NULL COMMENT '问卷模板ID',
    skip_type       VARCHAR(32)   NOT NULL DEFAULT 'USER_SKIP' COMMENT '跳过类型：USER_SKIP-用户主动跳过，SYSTEM_FALLBACK-系统降级跳过',
    created_at      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_flow_id (flow_id),
    INDEX idx_uid (uid),
    INDEX idx_survey_id (survey_id),
    INDEX idx_created_at (created_at)
) COMMENT '提前结清问卷跳过记录表';
```

> ⚠️ 注意：`skip_type` 字段区分「用户主动跳过（USER_SKIP）」和「系统降级跳过（SYSTEM_FALLBACK）」，现有降级场景（Hengine 异常、提交失败多次等）也通过此表记录。

### 7.3 关键索引

- **按流程回溯**：`flow_id`
- **按用户回溯**：`uid` + `created_at`
- **按订单回溯**：`loan_id` / `order_no`

---

## 八、埋点方案

### 8.1 埋点事件清单

| 事件名 | 触发时机 | 携带字段 | 说明 |
|--------|----------|----------|------|
| `settle_survey_show` | 问卷弹窗曝光 | `flowId`, `surveyId`, `questionCount`, `isshow` | 包括是否曝光、题目数量和问卷ID |
| `settle_survey_page_turn` | 用户翻页（点「下一题」） | `flowId`, `surveyId`, `fromQuestionId`, `toQuestionId`, `selectedOptionId`, `question_title`, `selected_option_label` | **与提交事件区分**：翻页仅记录行为，不等同于提交 |
| `settle_survey_submit` | 用户点击「提交问卷」 | `flowId`, `surveyId`, `answers`（含 questionId + selectedOptionId + optionLabel + question_title + selected_option_label） | **与翻页事件区分**：这是终态提交 |
| `settle_survey_user_skip` | 用户点击右上角「跳过」 | `flowId`, `surveyId`, `currentQuestionId` | **与系统降级跳过区分**：记录用户在第几题时主动跳过 |
| `settle_survey_skip` | 降级跳过（Hengine异常等） | `flowId`, `skipReason` | 记录跳过原因，属系统被动跳过 |
| `settle_survey_submit_fail` | 提交答案失败 | `flowId`, `surveyId`, `errorCode`, `errorMsg` | 记录失败原因 |
| `settle_survey_retrial_fail` | 提交后重新试算失败 | `flowId`, `errorCode`, `errorMsg` | 记录试算失败原因 |
| `settle_survey_skip_fail` | 跳过接口调用失败 | `flowId`, `surveyId`, `errorCode`, `errorMsg` | 记录跳过记录写入失败（新增） |

### 8.2 埋点要求

- 埋点数据**必须包含**问卷问题ID及用户选中选项ID
- `settle_survey_page_turn` 和 `settle_survey_submit` 明确区分为两个独立事件
- `settle_survey_user_skip` 和 `settle_survey_skip` 明确区分：前者是用户主动跳过，后者是系统降级跳过
- 埋点实现方式由前端+后端协商（前端埋页面行为，后端埋接口结果）

---

## 九、异常场景矩阵

| 异常场景 | 降级策略 | 是否告警 | C端表现 |
|----------|----------|----------|---------|
| Hengine 调用超时 | 跳过问卷 | 是 | 用户无感，直通预审 |
| Hengine 返回格式异常 | 跳过问卷 | 是 | 同上 |
| Hengine 返回 0 道题 | 跳过问卷 | 是 | 同上 |
| 获取问卷接口网络异常 | 跳过问卷 | 是 | 同上 |
| 提交答案接口第1次失败 | 允许重试 | 否 | Toast提示「提交失败，请重试」 |
| 提交答案接口第N次失败（N≥3） | 跳过问卷 + 答案不保留 | 是 | 弹窗关闭，直通预审 |
| 跳过接口调用失败 | 关闭弹窗 + 直通预审 | 是 | 用户无感，跳过记录未写入 |
| 提交后重新试算失败 | 阻断流程 | 否 | 复用现有试算失败提示 |
| 试算结果在问卷期间过期 | 提交后重新试算覆盖 | 否 | 无需特殊处理 |
| 用户强制杀进程/系统回收 | 下次从头开始 | 否 | 同「中途关闭」 |
| 用户点击「跳过」按钮 | 正常流程 | 否 | 弹窗关闭，直通预审 |

---

## 十、影响范围评估

### 10.1 后端系统

| 系统 | 改动内容 | 改动量评估 |
|------|----------|-----------|
| **repayengine** | 新增问卷获取接口 + 提交答案接口 + 跳过记录接口；试算流程中插入问卷判断节点；提交后自动重新试算 | 中 |
| **repayfront**（BFF） | 如有需要，透传问卷相关接口 | 低 |
| **Hengine 策略引擎** | 新增策略输入字段（问卷完成情况）；策略平台配置问卷模板 | 低（策略平台改造） |

### 10.2 前端

| 页面/组件 | 改动内容 |
|-----------|----------|
| 借还详情页 | 新增问卷弹窗组件（Modal），含右上角浅色「跳过」按钮 |
| 提前结清交互 | 接入问卷流程：试算成功 → 判断是否弹窗 → 弹窗（可答题/可跳过） → 预审 |

### 10.3 数据

| 数据侧 | 改动内容 |
|--------|----------|
| repayengine DB（或指定库） | 新增 `t_settlement_survey_answer` 表 + `t_settlement_survey_skip` 表 |
| Dataphin 数据回流 | 问卷答案表 + 跳过记录表接入回流管道，按 `uid` / `loan_id` / `flow_id` 维度关联分析 |

### 10.4 测试关注点

- Hengine 策略各返回路径覆盖（正常展示/正常不展示/超时/格式异常/结构校验不通过）
- 问卷提交失败降级链路（第1次失败重试、第3次跳过）
- 用户主动跳过全链路（点击跳过→接口调用→直通预审）
- 跳过接口失败降级（接口不可用时关闭弹窗直通预审）
- 提交后重新试算的完整链路
- 跳过场景下不触发重新试算的验证
- 用户中途退出后重新进入 → 从头开始的验证
- 当日完成问卷次数统计的准确性（人维度 + 订单维度）

---

## 十一、附录

### 11.1 术语表

| 术语 | 说明 |
|------|------|
| flow id | 提前结清流程的唯一标识，在用户点击「提前结清」时生成 |
| 账务校验 | 提前结清前置步骤，校验用户账务状态 |
| 试算（trial） | 计算提前结清应还金额（本金+利息+可能的违约金） |
| 预审（pre-audit） | 提交前的规则审核，repayfront 的 PreAuditPolicy 控制 |
| Hengine | 策略引擎，负责实时决策"是否出问卷"及"出什么问卷" |

### 11.2 待办事项

| 待办 | 负责人 | 说明 |
|------|--------|------|
| 确认落库系统 | 研发 | repayengine / repayfront / 独立DB |
| Hengine 策略对接 | 策略平台 + 运营 | 问卷模板配置、入参字段对齐 |
| C端弹窗组件复用 | 前端 | 评估借还详情页现有弹窗组件是否可复用，右上角跳过按钮需额外开发 |
| 告警配置 | 研发 + 运维 | Hengine 超时告警、答案提交失败告警、跳过记录写入失败告警 |
| 原型更新 | 数账 | 更新 Pencil 原型，增加右上角跳过按钮 |

---

> 📌 **文档历史**
> - 2026-05-11  v1.0  初稿，基于吕旭东需求讨论产出
> - 2026-05-21  v1.1  新增用户主动跳过功能（弹窗右上角浅色跳过按钮）；同步 wiki 端微调内容（策略入参字段调整、结构校验分支、埋点字段补全）
