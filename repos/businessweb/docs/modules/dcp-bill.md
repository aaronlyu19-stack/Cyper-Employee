# DCP 账单模块

## 概览

- **路径**：`src/pages/dcpBill/`
- **技术栈**：React 17 + DVA + Hooks 混合 + Less + CSS Modules
- **路由前缀**：`/dcpBill-*`, `/dcp-bill-*`, `/dcp-month-bill`
- **状态**：维护中

## 业务逻辑

DCP 账单模块，提供账单查看、月账单、交易流水等功能。

### 核心页面

```mermaid
flowchart LR
    A["账单首页\n/dcpBill"] --> B["账单详情\n/dcpBill-detail"]
    A --> C["月账单详情\n/dcpBill-monthDetail"]
    A --> D["交易详情\n/dcpBill-transactionDetail"]
    A --> E["还享花月账单\n/dcp-month-bill"]
    A --> F["还享花交易流水\n/dcp-bill-record"]
    F --> G["流水详情\n/dcp-bill-record-detail"]
    A --> H["全部账单\n/dcp-bill-all"]
    A --> I["账单详情V2\n/dcpBill-detailV2"]
    A --> J["月账单V2\n/dcpBill-monthDetailV2"]
```

### 关键功能

1. **账单首页**：展示账单概览和入口
2. **账单详情**：单笔账单的详细信息（V1 和 V2 两个版本）
3. **月账单**：按月汇总的账单视图（V1 和 V2）
4. **交易流水**：DCP 改造后的交易流水列表和详情
5. **全部账单**：历史全部账单列表

## 系统设计

### 目录结构

```
dcpBill/
├── billHome/              # 账单首页
├── billDetail/            # 账单详情 V1
├── billDetailV2/          # 账单详情 V2
├── monthDetail/           # 月账单 V1
├── monthDetailV2/         # 月账单 V2
├── transactionDetail/     # 交易详情
├── dcpMonthBill/          # 还享花月账单
├── dcpBillRecord/         # 还享花交易流水
├── dcpBillRecordDetail/   # 流水详情
├── dcpAllBill/            # 全部账单
├── components/            # 模块共享组件
├── hoc/                   # 高阶组件
├── hooks/                 # 模块共享 Hooks
├── utils/                 # 工具函数
├── imgs/                  # 静态图片
├── constant.js            # 常量
├── dcpBillUtils.js        # 账单工具函数
├── services.js            # API 服务
├── style.less             # 模块公共样式
└── trackPoint.ts          # 埋点定义
```

### 版本演进

- **V1 页面**（billDetail��monthDetail）：原始版本，DVA 状态管理
- **V2 页面**（billDetailV2、monthDetailV2）：重构版本，组件化改进
- **DCP 改造页面**（dcpMonthBill、dcpBillRecord 等）：新增的还享花相关功能

## Gaps

- V1 和 V2 页面的灰度/切换策略需要产品确认
- 账单数据的缓存策略未文档化
