# 还款结果页搭售位接口依赖说明

## 搭售位分布

还款结果页共有三个搭售位，分别依赖不同的接口和字段控制显示与内容。

| 搭售位 | 内容接口 | 内容字段 | 显示开关字段 |
|---|---|---|---|
| 搭售1 会员栏位 | `vipship/tying/popup/entry` | `data.repayShowContentVo` | `data.showVipTying` |
| 搭售2 进入页面自动弹窗 | `vipship/tying/popup/entry` | `data.bottomWindowContent` | `data.showInsuranceTying` |
| 搭售3 会员弹窗（huanbei://openMemberPopup） | `vipship/tying/popup/show` | `data.repayPopupContentVo` | `data.showVipTying` |

## 交互流程

1. 进入页面 → **搭售2**（保险搭售弹窗）自动弹出
2. 关闭搭售2 → 页面露出**搭售1**（会员栏位 Banner）
3. 点击搭售1 → 触发**搭售3**（会员弹窗），此时调用 `vipship/tying/popup/show` 接口

## 接口说明

### `hbloandeal/repay/support/storage`

页面缓存数据接口，进入页面时调用一次，同时控制搭售1和搭售2的显示开关。

| 字段 | 类型 | 说明 |
|---|---|---|
| `showVipTying` | boolean | 是否显示会员栏位（搭售1）及会员弹窗（搭售3） |
| `showInsuranceTying` | boolean | 是否显示保险搭售弹窗（搭售2） |

### `vipship/tying/popup/entry`

搭售内容接口，搭售1和搭售2均从此接口获取展示内容，页面加载时各自独立调用一次（共两次）。

| 字段 | 说明 |
|---|---|
| `data.entry` | 内容级开关，为 `false` 时不渲染栏位 |
| `data.repayShowContentVo` | 搭售1 Banner 展示内容（文案、背景图、按钮、协议等） |
| `data.bottomWindowContent` | 搭售2 弹窗展示内容（标题、营销图、按钮文案等） |
