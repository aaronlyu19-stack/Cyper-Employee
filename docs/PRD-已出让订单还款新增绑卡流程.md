# 202604 - 已出让订单还款新增绑卡流程

## 引言

### 基本信息

| 需求提交人 | 吕旭东 | 需求所属部门 | 信贷运营产品部 |
|-----------|--------|-------------|---------------|
| 期望上线时间 | 正常排期 | 说明 | 已出让订单还款新增绑卡环节，复用 paymentengine 发码验码流程，绕过策略直调 Payment |
| BR链接 | _待补充_ | | |
| REQ链接 | _待补充_ | | |

### 版本历史

> **注意**：PRD 正文中用<span style="color: rgb(0,128,0);">绿色字体</span>标识新增的内容，删除的内容用~~删除线~~标识，<span style="color: rgb(0,0,255);">蓝色字体</span>标识出修改的内容

| 版本 | 作者 | 日期 | 变更记录 |
|------|------|------|---------|
| v1.0 | 吕旭东 | 2026-04-24 | 新增 |

### 业务方一致性确认

| NO | 影响点 | 影响部门 | 对接人 | 确认时间 | 确认结果 | 备注 |
|----|--------|---------|--------|---------|---------|------|
| 1 | 新增已出让订单还款绑卡流程，涉及 repayengine、paymentengine、customercenter 三个后端服务及前端 cooperationRepay 页面 | 还款、支付、客户中心、前端 | _待确认_ | | | |

### 术语与缩写解释

| 术语 | 描述 |
|------|------|
| 已出让订单 | 已将债权出让给第三方资管公司的订单 |
| 受让方 | 接收出让资产的第三方机构（资管公司） |
| bizCode | 资产受让方机构 Code |
| 无策略绑卡 | 绕过支付策略引擎，直调 Payment 通道进行绑卡发码/验码 |
| BizFlow | 业务流程引擎 |

---

## 需求背景

### 业务背景

当前已出让订单的线上还款流程中，用户只能使用已在还呗绑定的银行卡进行还款，**没有绑卡流程**。当用户希望使用新卡还款时，无法在已出让订单还款场景下完成绑卡，导致还款体验受限。

### 更核心的驱动因素

1. **支付渠道签约入口扩充**：支付机构要求增加更多的签约入口，以提升支付通道的覆盖率和用户转化率。已出让订单还款场景是重要的签约入口之一，当前缺失该能力，不符合支付机构的接入要求。

2. **支付机构合规要求**：支付机构对绑卡签约流程有明确的规范要求，需要在更多业务场景中提供标准化的绑卡能力，以满足监管和合规要求。

3. **现有流程体验不一致**：常规还款流程支持绑卡，而已出让订单还款不支持，造成用户体验割裂。若用户原有绑定卡失效或限额，无法还款，可能引发逾期。

此外，当前已出让订单还款绑卡后，**未记录卡与受让方的关联关系**，无法追溯某张卡是否为特定受让方场景下绑定的，不利于后续对账和数据分析。

## 业务价值

1. **提升还款成功率**：用户可在还款时绑定新卡，不因无可用卡而无法还款
2. **体验一致性**：与常规还款流程对齐，降低用户学习成本
3. **数据可追溯**：记录卡与受让方的关联关系，支持后续对账和数据分析

## 范围

1. repayment — 新增已出让订单还款绑卡 BizFlow 流程
2. paymentengine — 新增无策略绑卡接口（发码/验码）
3. customercenter — 新增卡-受让方关联关系存储
4. businessweb 前端 — cooperationRepay 页面新增绑卡交互

---

## 需求概述

### 产品流程

```mermaid
flowchart TD
    A[用户点击使用新卡还款] --> B[输入银行卡信息]
    B --> C[调用 paymentengine 发码]
    C --> D[发送验证码到用户手机]
    D --> E[用户输入验证码]
    E --> F[调用 paymentengine 验码]
    F --> G{验码是否成功?}
    G -->|成功| H[绑卡成功, 返回 cardId]
    G -->|失败| I[提示验码失败]
    H --> J[调用 customercenter 记录卡-受让方关联关系]
    J --> K[使用 cardId 继续还款流程]
    K --> L[调用 Payment 扣款]
    I --> E
```

### 时序图

```mermaid
sequenceDiagram
    participant U as 用户
    participant FE as 前端<br/>cooperationRepay
    participant RE as repayengine
    participant PE as paymentengine<br/>(无策略绑卡)
    participant PAY as Payment
    participant CC as customercenter

    U->>FE: 选择"使用新卡还款"
    FE->>U: 展示绑卡表单
    U->>FE: 填写银行卡信息+手机号
    FE->>RE: 请求发送验证码(uid, orderNo, bizCode, 卡信息)
    RE->>PE: 发码请求(soldRepayFlag, bizCode, 卡信息)
    PE->>PAY: 直调通道发码(透传 bizCode)
    PAY-->>PE: 发码成功
    PE-->>RE: 返回 transSerial
    RE-->>FE: 发码成功
    FE->>U: 提示验证码已发送
    U->>FE: 输入验证码
    FE->>RE: 请求确认绑卡(uid, transSerial, verifyCode)
    RE->>PE: 验码请求(transSerial, verifyCode)
    PE->>PAY: 直调通道验码
    PAY-->>PE: 验码成功, 返回 cardId
    PE-->>RE: 返回 cardId
    RE->>CC: 记录卡-受让方关联关系(uid, cardId, bizCode)
    CC-->>RE: 记录成功
    RE-->>FE: 绑卡成功, 返回 cardId
    FE->>U: 自动回填卡信息, 继续还款
```

### 产品功能

| | 功能模块 | 概述 | 优先级 |
|--|---------|------|--------|
| 1 | 前端 cooperationRepay 页面 | 新增"使用新卡还款"入口，绑卡表单（卡号、银行、身份证、手机号），验证码输入弹窗 | P0 |
| 2 | paymentengine 无策略绑卡 | 新增独立发码/验码接口，不走策略路由，直调 Payment，透传 bizCode | P0 |
| 3 | repayengine BizFlow 改造 | sold_repay_apply_v1 流程中新增绑卡节点 | P0 |
| 4 | customercenter 关联关系 | 新增卡-受让方关联关系存储及接口 | P0 |

---

## 功能一 paymentengine 新增无策略绑卡接口

### 用户故事

作为还款系统，需要一种绕过策略引擎的绑卡方式，用于已出让订单还款场景，直调 Payment 通道完成发码/验码。

### 功能描述

| | 功能点 | 描述 | 边界条件/非常规操作 |
|--|--------|------|-------------------|
| 1 | 新增发码接口 | `POST /sold/repay/bindcard/try`<br/>入参：uid, bizSerial, bankCardNo, bankName, idCardNo, phone, bizCode<br/>出参：transSerial, transChannel | 1. 参数校验：卡号格式、手机号格式、身份证号格式<br/>2. 幂等：同一 bizSerial 重复调用直接返回已有 transSerial<br/>3. bizCode 为空则报错 |
| 2 | 新增验码接口 | `POST /sold/repay/bindcard/confirm`<br/>入参：uid, transSerial, verifyCode<br/>出参：cardId, transStatus | 1. 验证码校验：调用 Payment 验码接口，透传 transSerial<br/>2. 验码失败返回错误码和描述<br/>3. 超时处理：验证码过期（5分钟） |
| 3 | 无策略直调逻辑 | 不经过 BizFlow 策略节点，直接调用 Payment 通道的绑卡发码/验码接口。<br/>bizCode 透传给 Payment，由 Payment 内部决定是否用于路由策略 | 1. 不改动现有 paymentengine 绑卡逻辑，独立实现<br/>2. Payment 通道异常时返回明确错误信息 |

### 数据模型

复用现有 `CardTrans`（交易流水）和 `VerifyInfo`（验证码信息）表，新增字段或在 ext_field 中记录：
- `isSoldRepay`：标识为已出让还款绑卡
- `bizCode`：资产受让方 Code

---

## 功能二 repayengine 改造 sold_repay_apply_v1 BizFlow

### 用户故事

作为还款引擎，需要在已出让订单还款流程中支持绑卡环节，使用户可在还款时绑定新银行卡。

### 功能描述

| | 功能点 | 描述 | 边界条件/非常规操作 |
|--|--------|------|-------------------|
| 1 | 新增绑卡申请节点 | BizFlow 新增节点：调 paymentengine 发码接口，参数包含 uid, orderNo, bizCode, 银行卡信息 | 1. 发码失败则流程终止，返回错误信息给前端 |
| 2 | 新增绑卡确认节点 | BizFlow 新增节点：调 paymentengine 验码接口，参数包含 transSerial, verifyCode | 1. 验码失败返回前端重新输入验证码 |
| 3 | 新增关联关系记录节点 | BizFlow 新增节点：调 customercenter 接口，记录 cardId 与 bizCode 的关联关系 | 1. 记录失败不影响绑卡成功，记录告警日志 |
| 4 | 流程状态管理 | 发码后流程 PAUSED，等待前端传入验证码后 RESTORE 继续执行 | 1. 超时未输入验证码，流程自动终止 |

### 新流程节点示意

```
原有流程：
[接收请求] → [参数校验] → [金额计算] → [创建还款记录] → [发起支付] → [等待扣款结果]

改造后流程：
[接收请求] → [参数校验] → {是否使用新卡?}
                                    ├── 是 → [发送绑卡验证码] → [PAUSED]
                                    │                              ↓
                                    │                        [确认绑卡验码]
                                    │                              ↓
                                    │                        [记录卡-受让方关联]
                                    │                              ↓
                                    └── 否 ↓
                           [金额计算] → [创建还款记录] → [发起支付] → [等待扣款结果]
```

---

## 功能三 customercenter 新增卡-受让方关联关系

### 用户故事

作为系统，需要记录在已出让订单还款场景下绑定的银行卡与受让方机构的关联关系，便于后续对账、数据分析和业务追溯。

### 功能描述

| | 功能点 | 描述 | 边界条件/非常规操作 |
|--|--------|------|-------------------|
| 1 | 新增关联关系数据表 | 表名：`user_card_sold_relation`<br/>字段：id, uid, cardId, bizCode, bizCodeName, status, createdAt, updatedAt | 1. uid + cardId + bizCode 联合唯一索引<br/>2. status：有效/失效 |
| 2 | 新增关联关系记录接口 | `POST /user/card/sold/relation`<br/>入参：uid, cardId, bizCode, bizCodeName<br/>出参：success/fail | 1. 重复记录幂等处理（返回成功）<br/>2. bizCode 不存在则记录失败 |
| 3 | 查询接口（预留） | `GET /user/card/sold/relation?uid=&bizCode=`<br/>支持按用户或受让方查询关联的卡列表 | 本期可不实现，预留接口定义 |

---

## 功能四 前端 cooperationRepay 页面新增绑卡交互

### 用户故事

作为用户，希望在已出让订单还款时，可以使用新银行卡完成还款，而不是局限于已有绑定卡。

### 功能描述

| | 功能点 | 描述 | 边界条件/非常规操作 |
|--|--------|------|-------------------|
| 1 | "使用新卡还款"入口 | 在银行卡选择区域新增"使用新卡还款"选项/按钮 | 点击后展开绑卡表单 |
| 2 | 绑卡表单 | 包含：银行卡号、银行名称（自动识别或下拉）、身份证号、预留手机号 | 1. 银行卡号 Luhn 校验<br/>2. 身份证号格式校验 |
| 3 | 发送验证码 | 用户填写完整信息后，点击"获取验证码"，触发发码流程 | 1. 60 秒倒计时限制<br/>2. 信息不完整时按钮置灰 |
| 4 | 验证码输入 | 展示 6 位验证码输入框，支持自动填充 | 1. 验证码 5 分钟过期<br/>2. 支持重新发送 |
| 5 | 绑卡成功后处理 | 自动回填新卡信息到还款页面，标记为已绑卡，继续还款提交流程 | 绑卡失败时保留表单数据，允许重新尝试 |
| 6 | 异常情况处理 | 网络异常、超时、验证码错误等场景的 Toast 提示 | 发码/验码超时返回友好提示 |

### 页面状态流转

```
[选择银行卡] → 点击"使用新卡" → [绑卡表单页]
                                        ↓
                                   [发送验证码] → [输入验证码]
                                        ↓
                                  {验码成功?}
                                    ├── 成功 → [返回还款页, 自动选中新卡]
                                    └── 失败 → [提示错误, 停留验证码页]
```

---

## 接口变更汇总

| 系统 | 接口 | 类型 | 说明 |
|------|------|------|------|
| paymentengine | `POST /sold/repay/bindcard/try` | 新增 | 已出让还款绑卡发码 |
| paymentengine | `POST /sold/repay/bindcard/confirm` | 新增 | 已出让还款绑卡验码 |
| customercenter | `POST /user/card/sold/relation` | 新增 | 记录卡-受让方关联关系 |
| repayengine | BizFlow `sold_repay_apply_v1` | 改造 | 新增绑卡节点 |
| hbloandeal | 现有 `/repay/pending/sold/submit` | 不改 | 现有还款提交接口不变 |

---

## 资损风险评估

| 风险点 | 影响 | 控制措施 |
|--------|------|---------|
| 重复绑卡发码 | 用户收到多条验证码 | bizSerial 幂等控制 |
| 绑卡后还款金额错误 | 多扣/少扣 | 还款金额校验逻辑复用现有 sold_repay 校验 |
| 关联关系记录失败 | 数据缺失不影响还款主流程 | 异步记录 + 告警，不阻塞还款 |
| Payment 通道异常 | 绑卡失败 | 明确错误码返回，前端引导重试 |

---

## 埋点需求

| 埋点位置 | 埋点名称 | 记录字段 | 说明 |
|---------|---------|---------|------|
| 绑卡按钮点击 | sold_repay_bindcard_click | uid, time, orderNo, bizCode | 记录用户发起绑卡行为 |
| 发码请求 | sold_repay_bindcard_sendcode | uid, time, orderNo, result | 记录发码成功/失败 |
| 验码请求 | sold_repay_bindcard_verify | uid, time, orderNo, result | 记录验码成功/失败 |
| 关联关系记录 | sold_repay_card_relation | uid, time, cardId, bizCode | 记录关联关系创建 |

---

## 上线计划

| 阶段 | 时间 | 说明 |
|------|------|------|
| 需求评审 | _待排期_ | 产品 + 还款 + 支付 + 客户中心 + 前端 |
| 技术方案评审 | _待排期_ | 各系统接口定义、流程设计 |
| 开发 | _待排期_ | 四个系统并行开发 |
| 联调 | _待排期_ | 跨系统联调 |
| 测试 | _待排期_ | 功能测试 + 资损用例 |
| 上线 | _待排期_ | 灰度发布 |
