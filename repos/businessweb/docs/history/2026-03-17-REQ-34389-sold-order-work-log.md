# 20260317 - 已出让订单支持线上还款 前端工作记录

> **日期**：2026-03-17
> **需求**：已出让订单支持线上还款（REQ-34389）
> **范围**：借款详情页优化 + 合作机构详情页

---

## 一、完成内容

### 1. 借款详情页优化

#### 1.1 新增常量和Action类型

**文件**：`src/pages/tradeRecord/loanDetail/constant.ts`

- 新增按钮类型枚举：
  - `SOLD_REPAY`：前往合作机构处理
  - `SOLD_QUERY`：前往合作机构查询
- 新增动作类型：
  - `TO_SOLD_DETAIL`：前往合作机构详情

#### 1.2 顶部跑马灯（topTips）集成

**文件**：`src/pages/tradeRecord/loanDetail/components/topTipsBar/index.tsx`、`style.less`

- 独立组件展示 `topTips` 数据（顶部公告栏形式，区别于提示栏）
- 当接口返回 `topTips.title` 存在时，在页面最上方展示出让提示
- 文本超长时自动循环滚动（跑马灯效果），不超长时静止展示
- 按钮固定在右侧，浮层遮罩效果，不跟随文本滚动
- 点击公告栏任意位置触发 `TO_SOLD_DETAIL` action，跳转合作机构详情页

**集成位置**：`src/pages/tradeRecord/loanDetail/index.tsx`
- 在 `MainDetailCard` 之前渲染
- 通过 props 传递 `topTips` 数据和 `handleSoldDetail` 回调

#### 1.3 信息符（soldDesc）展示

**文件**：`src/pages/tradeRecord/loanDetail/components/mainDetailCard/index.tsx`

- 从 `dataSource.soldOrderInfo` 中取 `soldDesc` 字段
- 在还款提醒区域底部展示出让订单说明文案
- 当 `soldDesc` 不存在时不渲染

#### 1.4 底部按钮逻辑扩展

**文件**：`src/pages/tradeRecord/loanDetail/components/buttonCustom/index.tsx`

- `handleClick` 新增 `SOLD_REPAY` 和 `SOLD_QUERY` 类型处理，点击跳转合作机构详情页
- `isFixedBtn` 新增出让订单按钮的 `sticky` 字段判断逻辑（默认 `true` 吸底）

#### 1.5 页面Action映射

**文件**：`src/pages/tradeRecord/loanDetail/index.tsx`

- 新增 `handleSoldDetail` 方法，携带 `stageOrderNo` 跳转合作机构详情页
- 在 `comExtraProps.actions` 中注册 `TO_SOLD_DETAIL` action

---

### 2. 合作机构详情页（新页面）

#### 2.1 路由配置

**文件**：`src/routes.js`

- 新增路由 `/repayment-soldOrderDetail`，指向 `@/pages/repayment/soldOrderDetail/index`

#### 2.2 API接口定义

**文件**：
- `src/pages/repayment/services.js`：新增 `querySoldOrderDetail`
- `src/pages/tradeRecord/services/hbloandeal.ts`：新增 `querySoldOrderDetail`

接口：`POST /hbloandeal/repay/pending/sold/detail`
参数：`{ stageOrderNo: string }`

#### 2.3 页面组件

**文件**：`src/pages/repayment/soldOrderDetail/index.jsx`

页面模块：
- **跑马灯**：展示 `marqueeText`，固定顶部黄色背景提示栏
- **机构信息卡片**：展示受让方名称、出让时间、联系电话（可拨打）、机构提示话术
- **金额统计**：展示已成功还款笔数和累计金额
- **还款记录列表**：展示还款流水，包含金额、状态标签（SUCCESS绿/FAILED红/PROCESSING橙）、时间
- **底部按钮**：根据 `showRepayButton` 控制"发起还款"按钮显隐

金额处理：所有金额字段单位为**分**，前端统一 `/100` 转换为元展示。

#### 2.4 样式文件

**文件**：`src/pages/repayment/soldOrderDetail/index.less`

- 移动端适配，750px设计稿
- 卡片圆角24px，页面间距30px
- 底部按钮固定定位，渐变背景色
- 状态标签内联颜色映射

---

## 二、改动文件清单

| 文件路径 | 操��� | 说明 |
|---------|------|------|
| `src/routes.js` | 修改 | 新增合作机构详情页路由 |
| `src/pages/repayment/services.js` | 修改 | 新增 `querySoldOrderDetail` 接口 |
| `src/pages/tradeRecord/services/hbloandeal.ts` | 修改 | 新增 `querySoldOrderDetail` 接口 |
| `src/pages/tradeRecord/loanDetail/constant.ts` | 修改 | 新增 SOLD_REPAY/SOLD_QUERY 枚举和 TO_SOLD_DETAIL action |
| `src/pages/tradeRecord/loanDetail/index.tsx` | 修改 | 新增 handleSoldDetail 方法和 action 映射、集成 TopTipsBar 组件 |
| `src/pages/tradeRecord/loanDetail/components/topTipsBar/index.tsx` | 新增 | 顶部公告栏组件（跑马灯效果） |
| `src/pages/tradeRecord/loanDetail/components/topTipsBar/style.less` | 新增 | 顶部公告栏样式 |
| `src/pages/tradeRecord/loanDetail/components/buttonCustom/index.tsx` | 修改 | 支持 SOLD 按钮类型点击和 sticky 吸底 |
| `src/pages/tradeRecord/loanDetail/components/noticeBarCom/index.tsx` | 修改 | 移除 topTips 逻辑（已迁移到独立组件） |
| `src/pages/tradeRecord/loanDetail/components/mainDetailCard/index.tsx` | 修改 | 支持 soldDesc 信息符展示 |
| `src/pages/repayment/soldOrderDetail/index.jsx` | 新增 | 合作机构详情页组件 |
| `src/pages/repayment/soldOrderDetail/index.less` | 新增 | 合作机构详情页样式 |

---

## 三、接口依赖

| 接口 | 方法 | 说明 | 状态 |
|------|------|------|------|
| `/hbloandeal/repay/order/detail/{orderNo}/v2` | GET | 借款详情（已有，新增返回字段 soldOrderInfo / topTips / buttomButton扩展） | 后端扩展中 |
| `/hbloandeal/repay/pending/sold/detail` | POST | 合作机构详情 | 后端开发中 |

---

## 三-B、Mock数据配置

### 1. 合作机构详情页 Mock

**文件**：`mock/json/hbloandeal/repay/pending/sold/detail.json`

- 接口：`POST /apimock/hbloandeal/repay/pending/sold/detail`
- 包含完整示例数据：机构名称、联系电话、跑马灯文案、金额统计、5条还款记录（含SUCCESS/PROCESSING/FAILED三种状态）
- 金额单位为分（如 `1250000` = ¥12,500.00）

### 2. 借款详情页出让订单 Mock

**文件**：`mock/json/hbloandeal/repay/order/detail/*/v2_sold_order.json`

- 包含 `soldOrderInfo`、`topTips`、`buttomButton(SOLD_REPAY)` 完整字段
- 在 `mock/hbloandeal.js` 中已注册为可切换选项

### 3. 切换方式

在 `mock/hbloandeal.js` 中找到借款详情 v2 路由，注释/取消注释切换数据场景：

```javascript
res.json({
  // ...loanDetailPageDataV2WithNotice, // 还款引导栏+日历提醒栏（默认）
  ...loanDetailPageDataV2SoldOrder, // 已出让订单场景
});
```

### 4. 新增Mock文件清单

| 文件路径 | 说明 |
|---------|------|
| `mock/json/hbloandeal/repay/pending/sold/detail.json` | 合作机构详情页接口Mock数据 |
| `mock/json/hbloandeal/repay/order/detail/*/v2_sold_order.json` | 借款详情页出让订单场景Mock数据 |

---

## 四、待后续开发

- [ ] 合作机构还款支付页（`/repayment-soldPayPage`）
- [ ] 合作机构还款提交接口（`/repay/pending/sold/submit`）
- [ ] 合作机构还款结果轮询（`/repay/pending/sold/result`）
- [ ] 埋点接入（需产品提供埋点文档）

---

## 五、自测检查清单

### 借款详情页
- [ ] `topTips` 存在时顶部跑马灯正确展示
- [ ] 跑马灯点击"前往处理"跳转合作机构详情页
- [ ] `soldDesc` 存在时信息符正确展示
- [ ] `buttomButton.buttonType=SOLD_REPAY` 时按钮文案正确，点击跳转机构详情页
- [ ] `buttomButton.buttonType=SOLD_QUERY` 时按钮文案正确，点击跳转机构详情页
- [ ] `sticky=false` 时按钮非吸底展示
- [ ] `soldOrderInfo=null` 时无影响，正常展示联系客服

### 合作机构详情页
- [ ] 接口成功调用，数据正确展示
- [ ] 机构名称/出让时间/联系电话正确展示
- [ ] 联系电话可点击拨打
- [ ] 联系电话为空时不显示电话行
- [ ] 金额分→元转换正确
- [ ] 还款记录状态标签颜色正确
- [ ] 空记录时展示"暂无还款记录"
- [ ] `showRepayButton=true` 时展示"发起还款"按钮
- [ ] `showRepayButton=false` 时不展示按钮
- [ ] 接口失败时 Toast 提示
