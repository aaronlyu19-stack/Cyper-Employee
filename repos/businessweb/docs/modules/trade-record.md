# 交易记录模块

## 概览

- **路径**：`src/pages/tradeRecord/`
- **技术栈**：React 17 + DVA + Less + CSS Modules
- **路由前缀**：`/tradeRecord-*`
- **状态**：活跃开发

## 业务逻辑

交易记录模块，展示用户的借款记录、还款明细、逾期影响等信息。

### 核心页面流程

```mermaid
flowchart LR
    A["交易记录首页\n/tradeRecord"] --> B["借款详情\n/tradeRecord-loanDetail"]
    A --> C["还款详情\n/tradeRecord-repayDetail"]
    B --> D["逾期影响\n/tradeRecord-overdueImpact"]
    B --> E["借款信息\n/tradeRecord-loanInfo"]
    B --> F["优惠券信息\n/tradeRecord-couponInfo"]
    B --> G["AMC 详情\n/tradeRecord-amcDetail"]
    B --> H["合作机构详情\n/repayment-soldOrderDetail"]
```

### 关键功能

1. **交易记录首页**（home）：借款/还款记录列表
2. **借款详情**（loanDetail）：单笔借款的完整信息，包含还款计划时间轴
3. **还款详情**（repayDetail）：单笔还款的详细信息
4. **逾期影响**（overdueImpact）：逾期对用户信用的影响说明
5. **借款信息**（loanInfo）：借款合同等详细信息
6. **AMC 详情**（amcDetail）：资产管理公司相关信息

### 出让订单集成（REQ-34389）

借款详情页已集成出让订单功能：

- **TopTipsBar**：顶部公告栏，展示出让提示和"前往处理"按钮
- **信息符**：展示 `soldDesc` 出让说明文案
- **底部按钮**：支持 `SOLD_REPAY`（前往合作机构处理）和 `SOLD_QUERY`（前往合作机构查询）

### 提前结清问卷（REQ-34783）

借款详情页底部“提前结清”入口接入提前结清原因问卷：

- 问卷只在底部按钮为“提前结清”时触发，页面其他还款入口不进入该问卷流程
- 底部“提前结清”点击后先调用 `hbloandeal/repay/pending/repayPreCheck`，请求不抛异常即视为预校验通过；预校验失败时提示用户并停止问卷和还款后续流程
- 预校验通过后再获取问卷；问卷获取失败、策略不展示或问卷结构非法时不展示弹窗，直接调用 `hbloandeal/repay/pending/repayCheckSubmit` 继续原提前结清流程
- 问卷弹窗由 `src/components/EarlySettlementSurvey/` 承载，弹窗高度固定 607px，题目卡片最小高度 360px，Header/Footer 固定，中部题目与选项区域独立滚动
- 问卷接口采用通用问卷契约：`/hbloandeal/survey/fetch`、`/hbloandeal/survey/submit`、`/hbloandeal/survey/skip`，统一传 `scene=SETTLEMENT` 与 `bizId`
- 问卷提交接口为弱依赖，提交失败仅上报 `settle_survey_submit_fail`，不展示 Toast、不阻断后续 `repaymentPendingCheckSubmit`
- 主动跳过会先记录跳过行为，再重新试算；跳过记录失败用户无感，前端含首次调用最多静默尝试 3 次，最终失败仅上报 `settle_survey_skip_fail`，3 次尝试结束后才发起 `repaymentPendingCheckSubmit`，期间使用全局 Loading 封住用户操作
- 场景 mock 位于 `mock/scenarios/mockScenario/REQ-34783/`，支持多题、多选项数量、预校验失败、问卷提交失败次数和问卷跳过失败次数控制

## 系统设计

### 目录结构

```
tradeRecord/
├── home/                 # 交易记录首页
├── loanDetail/           # 借款详情（最复杂的页面）
│   ├── components/       # topTipsBar, mainDetailCard, buttonCustom 等
│   ├── constant.ts       # 常量和枚举定义
│   └── ...
├── repayDetail/          # 还款详情
├── overdueImpact/        # 逾期影响
├── loanInfo/             # 借款信息
├── couponInfo/           # 优惠券信息
├── amcDetail/            # AMC 详情
├── components/           # 模块共享组件
├── images/               # 静态图片
├── services/             # API 服务（按后端系统分文件）
└── utils/                # 工具函数
```

### 状态管理

使用 DVA model：

- `tradeRecordHomeStore`：首页列表数据
- `loanDetailStore`：借款详情数据
- 通用 reducer `applyReduce` 进行浅合并

## Gaps

- loanDetail 页面的组件化程度需要优化（文件较大）
- AMC 详情页的业务规则需要产品补充
