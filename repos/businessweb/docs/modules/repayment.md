# 还款模块

## 概览

- **路径**：`src/pages/repayment/`
- **技术栈**：React 17 + DVA（旧页面）+ Hooks（新页面）+ Less + CSS Modules
- **路由前缀**：`/repayment-*`
- **状态**：活跃开发

## 业务逻辑

还款模块是项目中最活跃的模块，涵盖正常还款、协商还款、合作机构还款、贷后减免等完整还款业务。

### 核心还款流程

```mermaid
flowchart TD
    A["还款首页\n/repayment"] --> B{"还款类型"}
    B -->|"正常还款"| C["还款确认\n/repayment-confirm"]
    B -->|"协商还款"| D["协商还款详情\n/repayment-negotiateDetail"]
    B -->|"合作机构还款"| E["合作机构还款\n/repayment-cooperationRepay"]
    B -->|"公共还款"| F["公共还款\n/repayment-public"]
    B -->|"转账还款"| G["转账还款\n/repayment-transfer"]

    C --> H{"需要人脸验证?"}
    H -->|"是"| I["人脸验证\n/repayment-face"]
    H -->|"否"| J["还款结果\n/repayment-result"]
    I --> J

    D --> K["协商还款确认\n/repayment-negotiateConfirm"]
    K --> J

    E --> J
```

### 出让订单还款流程（REQ-34389）

```mermaid
sequenceDiagram
    participant User as 用户
    participant FE as 前端
    participant HB as hbloandeal
    participant RE as repayengine
    participant Pay as Payment

    User->>FE: 进入借款详情页
    FE->>HB: 获取贷款详情（含出让信息）
    HB-->>FE: 返回 soldOrderInfo / topTips / buttomButton

    User->>FE: 点击"前往合作机构处理"
    FE->>HB: POST /repay/pending/sold/detail
    HB-->>FE: 返回机构详情 + 还款记录

    User->>FE: 点击"发起还款"
    FE->>HB: 跳转还款支付页
    User->>FE: 输入金额，选择银行卡，提交
    FE->>HB: 提交还款请求
    HB->>RE: 发起还款
    RE->>Pay: 调用扣款
    Pay-->>RE: 扣款结果
    RE-->>HB: 还款状态
    HB-->>FE: 返回结果
    FE-->>User: 跳转成功/失败/处理中页面
```

### 关键功能

1. **还款首页**（index/indexV3）：展示待还账单、还款入口（indexV3 无独立路由，由 index 内部引用渲染）
2. **还款确认**（confirm）：金额输入、银行卡选择、验证码确认
3. **还款结果**（result）：成功/失败/处理中状态展示
4. **公共还款**（public）：公共还款入口页
5. **转账还款**（transfer）：线下转账还款指引
6. **协商还款**（negotiateRepay*）：逾期用户的协商还款方案
7. **合作机构还款**（cooperationRepay）：出让订单的线上还款收银台
8. **出让订单详情**（soldOrderDetail）：出让订单合作机构信息和还款记录
9. **贷后减免**（reduction）：赋强公证流程（仅微信 webview，访问路径：`/repayment-reduction?reductionNo=xxx`，[前端设计文档](http://wiki.caijj.net/pages/viewpage.action?pageId=277043311)）
10. **账单查看**（allBill、monthBill）：全部账单和月账单
11. **人脸验证**（faceVerify）：还款前的人脸识别验证
12. **协议**（showProtocol、generateProtocolList）：还款相关协议展示

## 系统设计

### 目录结构

```
repayment/
├── index/                    # 还款首页入口
├── indexV3/                  # 还款首页 V3（被 index 引用渲染）
│   ├── components/           # 12 个组件（AmcItem, CardV6, NavBarV3 等）
│   └── hooks/
├── confirm/                  # 还款确认页
│   ├── components/           # AmountInput, LoadingV2, RepayDetailV2 等
│   ├── views/                # ExceedRepay, FreeRepay 视图
│   ├── hooks/
│   └── utils/
├── result/                   # 还款结果页
├── public/                   # 公共还款页
├── transfer/                 # 转账还款页
├── allBill/                  # 全部账单
├── monthBill/                # 月账单
├── faceVerify/               # 人脸验证
├── showProtocol/             # 协议展示
├── generateProtocolList/     # 协议列表
├── negotiateRepayDetail/     # 协商还款详情
├── negotiateRepayConfirm/    # 协商还款确认
├── reduction/                # 贷后减免（微信 webview 专用）
├── soldOrderDetail/          # 出让订单合作机构详情
├── cooperationRepay/         # 合作机构还款收银台（新模式范本）
│   ├── index.tsx             # 页面入口
│   ├── index.less            # 页面样式
│   ├── types.ts
│   ├── constants.ts
│   ├── utils.ts
│   ├── variables.less
│   ├── components/           # AmountSection, CardListPopup, CardSection, MobileVcodePopup, SubmitButton, TipModal
│   ├── hooks/                # useAmountInput, useCardListRefresh, useCardSelection, useCooperationRepayInit, useRepaySubmit
│   ├── track/v1/
│   └── img/                  # 静态资源（SVG/PNG）
├── components/               # 模块共享组件（15 个）
│   ├─��� repay/                # 还款 UI 组件（Detail, Vcode, NavBar 等）
│   └── modal/                # 弹窗组件（BottomPopup, FaceModal, Settle 等）
├── hoc/                      # 高阶组件（withModal，7 处引用）
├── hooks/                    # 模块 Hooks
├── util/                     # 工具函数
├── img/                      # 静态图片（~80 个）
├── buriedPoint.js            # 全局埋点定义（旧代码）
├── contant.js                # 模块级常量（旧代码，注意文件名拼写）
├── services.js               # API 服务
└── global.less               # 模块公共样式
```

### 新旧代码模式

| 模式 | 代表页面 | 状态管理 | 新增代码应参考 |
|------|---------|---------|-------------|
| 新 Hooks 模式 | cooperationRepay | useState + useMemoizedFn + 自定义 Hooks | 是 |
| 旧 DVA 模式 | index/indexV3, confirm | DVA model + connect | 否（仅维护） |

### 关键共享组件

| 组件 | 目录路径 | 用途 | 引用页面 |
|------|---------|------|---------|
| NavBar | `components/repay/NavBar/` | 导航栏 | DCP 模块多页面 |
| BottomPopupV2 | `components/modal/BottomPopupV2/` | 底部弹窗 | negotiateRepay* |
| FaceModal | `components/modal/FaceModal/` | 人脸识别弹窗 | negotiateRepayConfirm |
| Settle | `components/modal/Settle/` | 结清弹窗 | dcpBill, confirm, indexV3, allBill, faceVerify |
| Tip | `components/modal/Tip/` | 提示弹窗 | public, confirm, indexV3, dcpBill, negotiateRepayDetail |
| Detail | `components/repay/Detail/` | 还款详情 | confirm |
| Vcode | `components/repay/Vcode/` | 验证码输入 | confirm |

## Gaps

- index 和 indexV3 的关系及灰度策略需要产品确认是否可合并
- 协商还款的完整业务规则需要产品文档补充
- cooperationRepay 还款支付页（soldPayPage）待开发
