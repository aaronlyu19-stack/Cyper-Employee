# 202604 - 已出让订单还款新增动码签约流程

## 引言

### 基本信息

| 需求提交人 | 吕旭东 | 需求所属部门 | 信贷运营产品部 |
|-----------|--------|-------------|---------------|
| 期望上线时间 | 正常排期 | 说明 | 已出让订单还款全面接入 Payment 动码签约，不论新卡旧卡均需调用 Payment 发码验码 |
| BR链接 | _待补充_ | | |
| REQ链接 | _待补充_ | | |

### 版本历史

> **注意**：PRD 正文中用 <span style="color: rgb(0,128,0);">绿色字体</span> 标识新增的内容，删除的内容用 ~~删除线~~ 标识，<span style="color: rgb(0,0,255);">蓝色字体</span> 标识出修改的内容

| 版本 | 作者 | 日期 | 变更记录 |
|------|------|------|---------|
| v1.0 | 吕旭东 | 2026-04-24 | 新增 |
| v2.0 | 吕旭东 | 2026-04-24 | 调整需求背景及核心方案：从"新增绑卡"调整为"全面动码签约" |
| v3.0 | 吕旭东 | 2026-04-27 | 调整核心方案：从"新增无策略发码/验码接口"调整为"复用现有绑卡流程，新增 subSceneCode" |

### 业务方一致性确认

| NO | 影响点 | 影响部门 | 对接人 | 确认时间 | 确认结果 | 备注 |
|----|--------|---------|--------|---------|---------|------|
| 1 | 已出让订单还款全面接入 Payment 动码签约，涉及 hbloandeal、businessweb、paymentengine、repayengine 四个服务及前端 cooperationRepay 页面 | 还款、支付、前端 | _待确认_ | | | |

### 术语与缩写解释

| 术语 | 描述 |
|------|------|
| 已出让订单 | 已将债权出让给第三方资管公司的订单 |
| 受让方 | 接收出让资产的第三方机构（资管公司） |
| bizCode | 资产受让方机构 Code |
| subSceneCode | 支付子场景码，用于区分不同业务场景的绑卡/发码策略 |
| 动码 | 动态验证码 |
| BizFlow | 业务流程引擎 |

---

## 需求背景

### 业务背景

当前已出让订单的线上还款流程中，用户提交还款后直接发起扣款，**没有经过 Payment 的动码验证和签约流程**。

### 更核心的驱动因素

1. **支付渠道签约入口扩充**：支付机构要求增加更多的签约入口，已出让订单还款场景是重要的签约入口之一，当前缺失该能力，不符合支付机构的接入要求。

2. **支付机构合规要求**：支付机构要求每笔还款交易都必须经过动码验证和签约确认，以满足监管和合规要求。

3. **现有流程缺少动码验证**：当前已出让订单还款直接扣款，没有短信验证码校验环节，用户体验和安全性不如常规还款流程。

此外，当前已出让订单还款后，**未记录卡与受让方的关联关系**，无法追溯某张卡是否为特定受让方场景下绑定的，不利于后续对账和数据分析。

## 业务价值

1. **满足支付机构合规要求**：每笔还款都经过动码验证和签约，符合支付机构接入规范
2. **提升交易安全性**：增加验证码校验环节，降低盗刷风险
3. **扩充签约入口**：增加支付渠道签约场景，提升通道覆盖率
4. **数据可追溯**：记录卡与受让方的关联关系，支持后续对账和数据分析

## 范围

1. hbloandeal — 改造已出让订单还款提交流程，新增发码/验码环节（复用 paymentengine 现有绑卡流程，传入新的 subSceneCode）
2. businessweb — cooperationRepay 页面新增动码验证交互（发码结果判断、验证码输入、验码提交）
3. paymentengine — 新增 subSceneCode「合作机构提交还款」配置，复用现有绑卡/发码/验码流程及策略引擎

---

## 需求概述

### 核心原则

**所有已出让订单还款提交（不论新卡/旧卡），都必须调用 Payment 进行发码判断：**
- Payment 返回"需要发码" → 发送验证码，用户输入后验码
- Payment 返回"无需发码" → 跳过验证码，直接进入扣款

### 产品流程

```mermaid
flowchart TD
    A[用户选择银行卡 + 输入还款金额] --> B[点击提交还款]
    B --> C[调用 paymentengine 发码请求]
    C --> D[Payment 判断是否需要发码]
    D -->|无需发码| E[直接发起扣款]
    D -->|需要发码| F[发送验证码到用户手机]
    F --> G[用户输入验证码]
    G --> H[调用 paymentengine 验码]
    H --> I{验码是否成功?}
    I -->|成功| J[签约验证通过]
    I -->|失败| K[提示验码失败, 重新输入]
    J --> L[发起扣款]
    E --> M[Payment 扣款]
    L --> M
    K --> G
    M --> N{扣款结果?}
    N -->|成功| O[还款成功]
    N -->|失败| P[还款失败]
```

### 时序图

```mermaid
sequenceDiagram
    participant U as 用户
    participant FE as 前端<br/>cooperationRepay
    participant HB as hbloandeal
    participant RE as repayengine
    participant PE as paymentengine<br/>(现有绑卡流程)
    participant PAY as Payment

    U->>FE: 选择银行卡(新卡/旧卡)<br/>输入还款金额
    FE->>U: 点击"提交还款"
    FE->>HB: 提交还款请求(uid, stageOrderNo, repayAmount, cardId, soldToCode)
    HB->>PE: 绑卡申请/发码请求(subSceneCode=合作机构提交还款, bizCode, cardId/卡信息)
    PE->>PAY: 现有绑卡/发码流程(透传 bizCode + subSceneCode)
    PAY-->>PE: 返回: 需要发码/无需发码
    
    alt 需要发码
        PE-->>HB: 需要发码, 返回 transSerial
        HB-->>FE: 需要发码
        FE->>U: 展示验证码输入框
        U->>FE: 输入验证码
        FE->>HB: 验码请求(transSerial, verifyCode)
        HB->>PE: 验码请求(transSerial, verifyCode, subSceneCode=合作机构提交还款)
        PE->>PAY: 现有验码流程(透传 subSceneCode)
        PAY-->>PE: 验码成功(签约完成)
        PE-->>HB: 验码成功
    else 无需发码
        PE-->>HB: 无需发码, 直接通过
    end
    
    HB->>RE: 发起还款申请(uid, stageOrderNo, repayAmount, cardId, soldToCode)
    RE->>PAY: 扣款(通过 Payment)
    PAY-->>RE: 扣款结果
    RE-->>HB: 还款结果
    HB-->>FE: 还款结果
    FE->>U: 展示还款成功/失败页
```

### 产品功能

| | 功能模块 | 概述 | 优先级 |
|--|---------|------|--------|
| 1 | 前端 cooperationRepay 页面 | 提交还款后新增动码验证环节：需发码则展示验证码输入，无需发码则直接跳转处理中 | P0 |
| 2 | hbloandeal 还款流程改造 | /sold/submit 流程中新增发码判断、验码环节；调用 paymentengine 现有绑卡接口，传入 subSceneCode=合作机构提交还款 | P0 |
| 3 | paymentengine subSceneCode 配置 | 新增 subSceneCode「合作机构提交还款」，复用现有绑卡/发码/验码流程及策略路由 | P0 |
| 4 | repayment 扣款 | 接收 hbloandeal 发起的还款申请，完成实际扣款（接口不变） | P0 |

---

## 功能一 paymentengine 新增 subSceneCode「合作机构提交还款」

### 用户故事

作为还款系统，需要复用 paymentengine 现有绑卡/发码/验码流程来完成已出让订单还款的动码验证，通过新增 subSceneCode 来区分此场景。

### 功能描述

| | 功能点 | 描述 | 边界条件/非常规操作 |
|--|--------|------|-------------------|
| 1 | 新增 subSceneCode 配置 | 在 paymentengine 配置中新增 subSceneCode「合作机构提交还款」，用于区分已出让订单还款场景的绑卡/发码策略 | 1. subSceneCode 需要配置对应的支付策略（通道、发码规则等） |
| 2 | 复用现有绑卡/发码接口 | hbloandeal 调用 paymentengine 现有绑卡申请接口（如 `TryBindCardReq` 或 `OneClickBindCardApplyReq`），传入 subSceneCode=合作机构提交还款 | 1. 复用现有接口的所有参数校验、幂等、异常处理逻辑 |
| 3 | 复用现有验码接口 | hbloandeal 调用 paymentengine 现有验码接口，传入 transSerial + verifyCode，流程与现有绑卡验码一致 | 1. 验码失败返回错误码和描述，允许重新输入 |
| 4 | 自动记录绑卡关系 | 验码通过/绑卡成功后，paymentengine 现有流程自动记录 CardRelationBo，无需额外开发 | 1. 旧卡（已有绑定关系）是否需要更新由 paymentengine 现有逻辑决定 |

### 现有接口参考

paymentengine 已有的绑卡/发码相关接口：
- `TryBindCardReq`：绑卡试算/发码申请，包含 subSceneCode 字段
- `OneClickBindCardApplyReq`：一键绑卡申请，包含 subSceneCode 字段
- 验码接口：传入 transSerial + verifyCode 完成验证码校验

### subSceneCode 说明

---

## 功能二 hbloandeal 还款流程改造（发码/验码/还款提交）

### 用户故事

作为已出让订单还款入口，需要在用户提交还款后、发起还款扣款前，通过 paymentengine 现有绑卡流程完成 Payment 动码验证，确保每笔还款都经过动码签约。

### 功能描述

| | 功能点 | 描述 | 边界条件/非常规操作 |
|--|--------|------|-------------------|
| 1 | 绑卡申请/发码判断（/sold/submit 新增环节） | 用户点击提交还款后，调 paymentengine 现有绑卡申请接口，传入 subSceneCode=合作机构提交还款，获取 needVerifyCode 和 transSerial | 1. 绑卡接口异常则流程终止，返回错误信息给前端 |
| 2 | 前端交互切换 | 当 needVerifyCode=true 时，返回前端等待验证码输入；无需发码则直接进入还款扣款流程 | 1. 超时未输入验证码，流程自动终止 |
| 3 | 验码环节 | 用户输入验证码后，调 paymentengine 现有验码接口，传入 transSerial + verifyCode | 1. 验码失败返回前端重新输入 |
| 4 | 发起还款（验码通过后） | **验码通过（或无需发码）后**，调 repayengine 还款申请接口发起实际扣款（接口与现有保持一致，repayengine 不感知验码环节） | 1. repayengine 扣款结果同步返回前端 |

### 流程状态流转（hbloandeal 侧）

```
[用户选择银行卡 + 输入还款金额]
    ↓
[点击"提交还款"]
    ↓
[参数校验: repayAmount, cardId, soldToCode]
    ↓
[绑卡申请/发码判断: 调 paymentengine 现有绑卡接口, subSceneCode=合作机构提交还款]
    ↓
{Payment 是否需要发码?}
    ├── 需要发码 → [返回前端: needVerifyCode=true, transSerial]
    │                    ↓
    │              [前端展示验证码输入框]
    │                    ↓
    │              [用户输入验证码 → 提交验码]
    │                    ↓
    │              [调 paymentengine 现有验码接口]
    │                    ↓
    │              {验码成功?}
    │                    ├── 是 → [发起还款: 调 repayengine 还款申请(与现有接口一致)]
    │                    │              ↓
    │                    │        [repayengine 扣款 → 返回结果]
    │                    │
    │                    └── 否 → [返回前端重新输入]
    │
    └── 无需发码 → [直接发起还款: 调 repayengine 还款申请]
                       ↓
                [repayengine 扣款 → 返回结果]
                       ↓
                [返回还款结果给前端]
```

---

## 功能三 前端 cooperationRepay 页面新增动码验证交互

### 用户故事

作为用户，希望在已出让订单还款提交后，根据支付机构要求完成验证码校验，确保交易安全。

### 功能描述

| | 功能点 | 描述 | 边界条件/非常规操作 |
|--|--------|------|-------------------|
| 1 | 提交还款 | 用户选择银行卡（新卡/旧卡），输入还款金额，点击"提交还款" | 提交后展示 loading 状态 |
| 2 | 发码结果判断 | 根据后端返回的 needVerifyCode 判断下一步：需发码→展示验证码输入框；无需发码→跳转处理中页面 | |
| 3 | 验证码输入 | 展示 6 位验证码输入框，支持自动填充，倒计时 60 秒可重发 | 1. 验证码 5 分钟过期 |
| 4 | 验码提交 | 用户输入验证码后提交验码 | 验码失败提示错误，停留当前页允许重新输入 |
| 5 | 处理中页面 | 验码通过后跳转处理中页面，轮询还款结果 | 超时（10s）跳转还款处理中页面 |
| 6 | 结果页 | 展示还款成功/失败结果 | |

### 页面状态流转

```
[选卡 + 输入金额] → 点击"提交还款" → [Loading]
                                        ↓
                              {needVerifyCode?}
                              ├── true → [验证码输入页]
                              │              ↓
                              │        输入验证码 → 提交验码
                              │              ↓
                              │        {验码成功?}
                              │              ├── 是 → [处理中页面] → [结果页]
                              │              └── 否 → [提示错误, 停留验证码页]
                              │
                              └── false → [处理中页面] → [结果页]
```

---

## 接口变更汇总

| 系统 | 接口 | 类型 | 说明 |
|------|------|------|------|
| paymentengine | 现有绑卡申请接口（TryBindCardReq 等） | 复用 | 新增 subSceneCode「合作机构提交还款」配置 |
| paymentengine | 现有验码接口 | 复用 | subSceneCode=合作机构提交还款场景验码 |
| hbloandeal | 现有 `/repay/pending/sold/submit` | 改造 | 新增绑卡申请/验码环节，传入 subSceneCode；验码通过后再调 repayengine 发起还款 |
| repayengine | 现有还款申请接口 | 无变更 | 不感知验码环节，保持现有逻辑 |

---

## 资损风险评估

| 风险点 | 影响 | 控制措施 |
|--------|------|---------|
| 重复发码 | 用户收到多条验证码 | bizSerial 幂等控制 |
| 验码后未扣款 | 验证码被消耗但未完成交易 | 验码凭证有有效期，超时失效 |
| 扣款金额错误 | 多扣/少扣 | 还款金额校验逻辑复用现有 sold_repay 校验 |
| 关联关系记录失败 | 数据缺失不影响还款主流程 | 异步记录 + 告警，不阻塞还款 |
| Payment 通道异常 | 发码/扣款失败 | 明确错误码返回，前端引导重试 |

---

## 埋点需求

| 埋点位置 | 埋点名称 | 记录字段 | 说明 |
|---------|---------|---------|------|
| 提交还款按钮 | sold_repay_submit_click | uid, time, orderNo, bizCode, repayAmount | 记录用户发起还款 |
| 发码请求 | sold_repay_sendcode | uid, time, orderNo, needVerifyCode, result | 记录发码成功/失败及是否需要发码 |
| 验码请求 | sold_repay_verifycode | uid, time, orderNo, result | 记录验码成功/失败 |
| 扣款请求 | sold_repay_deduct | uid, time, orderNo, amount, result | 记录扣款结果 |

---

## 上线计划

| 阶段 | 时间 | 说明 |
|------|------|------|
| 需求评审 | _待排期_ | 产品 + 还款 + 支付 + 前端 |
| 技术方案评审 | _待排期_ | 各系统接口定义、流程设计 |
| 开发 | _待排期_ | hbloandeal、paymentengine、businessweb 三端并行开发，repayengine 无需改动 |
| 联调 | _待排期_ | 跨系统联调 |
| 测试 | _待排期_ | 功能测试 + 资损用例 |
| 上线 | _待排期_ | 灰度发布 |
                                              