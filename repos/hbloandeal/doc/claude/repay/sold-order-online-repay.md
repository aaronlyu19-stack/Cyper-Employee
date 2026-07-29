# 出让订单线上还款

> REQ-34389 · 2026-03-16 创建 · 2026-03-23 最后更新

## 1. 功能概述

当借款订单被出让（SOLD 状态）至合作资管机构后，用户可通过 APP 直接向合作机构线上还款。

**核心能力：**
- 合作机构详情页（查看机构信息 + 还款记录）
- 支付页（选择银行卡 + 输入金额）
- 还款提交（调用 repayengine 发起扣款）
- 还款结果轮询（前端定时查询最终状态）

**前置条件：**
- 订单状态 = `SOLD`
- confplus 开关 `hbloandeal_sold_order_repay_config.enabled` = true
- SwitchConfigService 开关 `hbloandeal_sold_order_online_repay_switch` = 1
- Themis 返回 `supportAppRepay` = true

---

## 2. 系统依赖

| 服务 | 用途 | FeignClient |
|---|---|---|
| **Themis** | 出让机构信息（机构名/Code/联系电话/出让时间/是否支持APP还款） | `ThemisFeignClient` |
| **repayengine** | 还款申请提交、还款记录分页查询、累计已还金额查询、还款结果查询 | `SoldRepayApplyFeignClient` |
| **customercenter** | 用户借记卡列表查询 | `CustomerCardFeignClient` |
| **confplus** | 配置中心（文案/开关/限额等） | `Configs` |

---

## 3. API 接口

**Controller:** `RepayPendingController`
**前缀:** `/repay/pending/sold/`
**切面:** `@AopRepaymentSlice(sliceType = {SliceType.INTERVAL})` + `@VerifySession`

| 方法 | 路径 | 功能 | 请求 | 响应 |
|---|---|---|---|---|
| POST | `/sold/detail` | 合作机构详情页 | `SoldOrderDetailReq` | `SoldOrderDetailResp` |
| POST | `/sold/paypage` | 支付页银行卡选择 | `SoldOrderPayPageReq` | `SoldOrderPayPageResp` |
| POST | `/sold/submit` | 还款提交 | `SoldOrderRepaySubmitReq` | `SoldOrderRepaySubmitResp` |
| GET | `/sold/result` | 还款结果轮询 | `?repayLogId=xxx` | `SoldOrderRepayResultResp` |

---

## 4. 核心流程

### 4.1 借款详情页 → 出让订单入口（LendDetailsBuildServiceImpl）

```
用户进入借款详情页
       │
       ▼
  订单状态 == SOLD ?
       │
    ┌──┴──┐
   否      是
   │       ▼
   │  confplus enabled == true ?
   │       │
   │    ┌──┴──┐
   │   否      是
   │   │       ▼
   │   │  调用 Themis 查询机构信息
   │   │       │
   │   │    返回 null 或 supportAppRepay == false ?
   │   │       │
   │   │    ┌──┴──┐
   │   │   是      否
   │   │   │       ▼
   │   │   │  计算 maxRepayAmount = totalPending - totalRepaid
   │   │   │  构建 soldOrderInfo + topTips
   │   │   │       │
   │   │   │       ▼
   │   │   │  maxRepayAmount > 0 ?
   │   │   │    ┌──┴──┐
   │   │   │   否      是
   │   │   │   │       │
   │   │   │   │       ▼
   │   │   │   │  按钮: SOLD_REPAY ("前往合作机构处理")
   │   │   │   ▼
   │   │   │  按钮: SOLD_QUERY ("前往合作机构查询")
   │   │   ▼
   │   │  按钮: CUSTOMER (联系客服，非吸底)
   │   ▼
   │  按钮: CUSTOMER (联系客服)
   ▼
  正常还款流程
```

**关键代码:** `LendDetailsBuildServiceImpl`
- `buildSoldOrderInfoIfNeeded()` — 构建出让订单信息（在 buildButtonButton 之前调用）
- `buildButtonButton()` — 根据 soldOrderInfo 决定底部按钮类型

### 4.2 合作机构详情页（getSoldOrderDetail）

```
前端 POST /sold/detail
       │
       ▼
  requireSoldOrderInfo(uid, orderNo)  ── Themis 查询（不可用则抛 1760230）
       │
       ▼
  queryRepayRecords(uid, orderNo, pageNo, pageSize)
       │
  ┌────┴────┐
  │         │
  ▼         ▼
repayengine  repayengine
分页记录     累计已还金额
  │         │
  └────┬────┘
       ▼
  组装 SoldOrderDetailResp
  (机构信息 + 记录列表 + 跑马灯 + 机构提示)
```

### 4.3 支付页（getSoldOrderPayPage）

```
前端 POST /sold/paypage
       │
       ▼
  requireSoldOrderInfo(uid, orderNo)
       │
       ▼
  queryDebitCards(uid)  ── customercenter 查询借记卡
       │
       ▼
  applyCardLimits(cardList, repayAmount)  ── 根据 confplus 限额配置标记可用性
       │
       ▼
  按可用性排序(可用卡在前)
       │
       ▼
  selectDefaultCard(cardList, cardId)
  ┌────┴────┐
  │         │
 首次进入   切换卡
 选首张     指定卡可用? → 选中
 可用卡     否则 → 回退首张可用卡
       │
       ▼
  组装 SoldOrderPayPageResp
```

### 4.4 还款提交（submitSoldOrderRepay）

```
前端 POST /sold/submit
       │
       ▼
  参数校验
  ├─ repayAmount < minRepayAmount(100分) → 抛 "最低还款金额为1元"
  ├─ cardId 为空 → 抛 1760231 "请选择银行卡"
  └─ repayAmount > maxRepayAmount → 抛 1760232 "还款金额超过最大可还金额"
       │
       ▼
  soldToCode 为空?
  ├─ 是 → 补查 Themis → 仍为空 → 抛 1760233 "系统繁忙��请重试"
  └─ 否 → 继续
       │
       ▼
  构建 SoldRepaySubmitReq (含 bizSerial=UUID)
       │
       ▼
  soldRepayApplyFeignClient.submitRepay(req)
       │
       ▼
  SoldRepayStatusEnum.mapToFrontStatus(reResp.getRepayStatus())
       │
       ▼
  返回 SoldOrderRepaySubmitResp (status + repayLogId + describe)
```

### 4.5 还款结果轮询（getSoldOrderRepayResult）

```
前端 GET /sold/result?repayLogId=xxx
       │
       ▼
  soldRepayApplyFeignClient.queryResult(uid, repayLogId)
       │
  ┌────┴────┐
 成功       异常
  │         │
  ▼         ▼
 映射状态   返回 REPAY_PAYING (降级)
  │
  ▼
 返回 SoldOrderRepayResultResp
```

---

## 5. 状态映射

**SoldRepayStatusEnum** — repayengine 状态 → 前端状态：

| 枚举值 | engineStatus | frontStatus | 含义 |
|---|---|---|---|
| `REPAY_SUCCESS` | `SUCCESS` | `REPAY_SUCCESS` | 还款成功 |
| `REPAY_FAILED` | `FAILED` | `REPAY_FAILED` | 还款失败 |
| `REPAY_PAYING` | _(default)_ | `REPAY_PAYING` | 处理中 |

---

## 6. 配置项

### 6.1 confplus 配置 — `hbloandeal_sold_order_repay_config`

**BO:** `SoldOrderRepayConfBo`

| 字段 | 类型 | 默认值 | 使用位置 |
|---|---|---|---|
| `enabled` | Boolean | `true` | LendDetailsBuildServiceImpl — 详情页入口开关 |
| `marqueeText` | String | 通过合作机构还款产生的还款记录及金额变动，原平台借款详情页将不再同步 | 详情页跑马灯 |
| `institutionTip` | String | 本页还款记录只包含通过APP及小程序还款至合作机构的记录... | 详情页机构提示 |
| `minRepayAmount` | Integer | `100`（分） | 支付页最低金额 + 提交校验 |
| `minRepayAmountTip` | String | 最低还款金额为1元 | 提交校验错误提示 |
| `repayAmountTipTemplate` | String | 您将直接还款至%s，请仔细核对还款金额 | 支付页底部提示（%s=机构名） |
| `repayProcessingDesc` | String | 银行处理可能存在延时，请您耐心等待 | 提交结果页描述 |
| `defaultSoldToName` | String | 合作机构 | 机构名缺失时的 fallback |
| `soldDescTemplate` | String | 订单已出让至%s，剩余总待还截止%s不再更新 | 借款详情页出让描述 |
| `topTipsTitle` | String | 该笔借款已被出让，订单信息冻结不再更新，如需还款请联系合作机构 | 借款详情页顶部提示 |
| `topTipsButtonText` | String | 前往处理 | 顶部提示按钮 |
| `soldRepayButtonName` | String | 前往合作机构处理 | 底部按钮-可还款 |
| `soldQueryButtonName` | String | 前往合作机构查询 | 底部按钮-已还清 |

### 6.2 开关 — SwitchConfigService

| key | 默认值 | 说明 |
|---|---|---|
| `hbloandeal_sold_order_online_repay_switch` | `0` (关) | 全局开关，与 confplus enabled 双重控制 |

---

## 7. 错误码

| 错误码 | 常量 | 消息 | 触发场景 |
|---|---|---|---|
| `1760230` | `SOLD_ORDER_SYSTEM_BUSY_*` | 系统繁忙，请稍后重试 | Themis 查询失败或返回 null |
| `1760231` | `SOLD_ORDER_SELECT_CARD_*` | 请选择银行卡 | 提交时 cardId 为空 |
| `1760232` | `SOLD_ORDER_EXCEED_MAX_AMOUNT_*` | 还款金额超过最大可还金额 | repayAmount > maxRepayAmount |
| `1760233` | `SOLD_ORDER_SOLD_TO_CODE_EMPTY_*` | 系统繁忙，请重试 | soldToCode 为空且 Themis 补查失败 |

---

## 8. Themis 字段映射

Themis `AssigneeInfoResp` → hbloandeal `ThemisSoldOrderInfoResp`：

| Themis 字段 | hbloandeal 字段 | 说明 |
|---|---|---|
| `assigneeName` | `soldTo` | 受让方机构名称 |
| `assigneeCode` | `soldToCode` | 受让方机构 Code |
| `transferTime` | `soldTime` | 出让时间 |
| `assigneePhone` | `contactPhone` | 联系电话 |
| `supportAppRepay` | `supportOnlineRepay` | 是否支持 APP 还款 |

---

## 9. 降级策略

| 场景 | 降级行为 |
|---|---|
| Themis 不可用 | `querySoldOrderInfo` 返回 null → 详情页/支付页抛 1760230；借款详情页回退 CUSTOMER 按钮 |
| repayengine 还款记录查询失败 | 返回空列表，不阻塞页面 |
| repayengine 累计金额查询失败 | 返回 0，不阻塞页面 |
| repayengine 结果查询失败 | 返回 REPAY_PAYING 状态（兜底处理中） |
| customercenter 银行卡查询失败 | 返回空卡列表，不阻塞页面 |
| 机构名称为空 | 使用 `defaultSoldToName`（默认"合作机构"）兜底 |

---

## 10. 关键文件索引

| 文件 | 路径 | 说明 |
|---|---|---|
| Controller | `hbloandeal-repay/.../controller/RepayPendingController.java` | 4 个出让订单端点 |
| Service | `hbloandeal-repay/.../service/pending/SoldOrderRepayService.java` | 核心业务逻辑 |
| 详情页集成 | `hbloandeal-repay/.../service/repaypagev3/LendDetailsBuildServiceImpl.java` | buildSoldOrderInfoIfNeeded + buildButtonButton |
| 配置 BO | `hbloandeal-common/.../repay/bo/SoldOrderRepayConfBo.java` | 13 个可配置字段 |
| 状态枚举 | `hbloandeal-common/.../enums/SoldRepayStatusEnum.java` | 3 个状态映射 |
| 错误常量 | `hbloandeal-common/.../constant/ErrorResponseConstants.java` | 4 个错误码（1760230-1760233） |
| Themis 响应 | `hbloandeal-common/.../repay/resp/ThemisSoldOrderInfoResp.java` | Themis 字段映射 DTO |
| 单测-Service | `hbloandeal-repay/.../test/.../SoldOrderRepayServiceTest.java` | 16 个测试用例 |
| 单测-详情页 | `hbloandeal-repay/.../test/.../LendDetailsBuildServiceImplTest.java` | 5 个出让订单测试用例 |
