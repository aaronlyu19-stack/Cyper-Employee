# Mock 场景化配置使用说明

## 目录结构

```
mock/scenarios/
├── scenarios.ts        # 场景注册表
├── types.ts            # TypeScript 类型定义
├── helpers.ts          # 辅助工具函数（wait 等）
├── index.ts            # 场景处理核心逻辑
├── mockScenario/       # 场景目录
│   └── example/        # 示例场景
│       ├── index.ts    # 场景配置入口
│       └── json/       # mock 数据文件
└── README.md
```

## 使用步骤

### 1. 创建场景目录

在 `mock/scenarios/mockScenario/` 下新建你的场景目录，例如 `yourScenario`：

```
mock/scenarios/mockScenario/yourScenario/
```

### 2. 添加场景配置

在你的场景目录下创建 `index.ts` 文件，定义场景的配置和 mock 数据处理逻辑。

**场景示例**：

```typescript
import { wait } from '../../helpers';
import { ScenarioConfig } from '../../types';

const config: ScenarioConfig = {
  config: {
    name: '场景名称',
    description: '场景描述',
  },
  mocks: {
    overdueInfo: async (req, res) => {
      await wait(1000);
      res.status(200);
      res.send(require('./json/overdueInfo.json'));
    },
    orderDetailV2: async (req, res) => {
      await wait(1000);
      res.status(200);
      res.send(require('./json/orderDetailV2.json'));
    },
    repayCheckSubmit: async (req, res) => {
      await wait(1000);
      res.status(200);
      res.send(require('./json/repayCheckSubmit.json'));
    },
    supportStorage: async (req, res) => {
      res.status(200);
      res.send(req.body);
    },
  },
};

export default config;
```

### 3. 添加 JSON 数据

在场景目录下创建 `json/` 文件夹，存放各个接口的 mock 数据文件。

### 4. 在 scenarios.ts 中注册场景

打开 [scenarios.ts](scenarios.ts)，导入并注册你的场景：

```typescript
import yourScenario from './mockScenario/yourScenario/index';

export const scenariosConfig: Record<string, ScenarioConfig> = {
  // 添加你的场景，key 为场景标识（建议格式：scenario-xxx）
  'scenario-yourScenario': yourScenario,
};
```

### 5. 在 mock 文件中使用场景

在对应的 mock 文件中（如 hbloandeal.js），引入并使用场景处理：

```javascript
import { getScenario } from './scenarios/index';

export default {
  'POST /apimock/hbloandeal/repay/order/overdue/info': async (req, res) => {
    // 尝试使用场景化配置
    const isScenario = await getScenario(req, res, 'overdueInfo');
    if (isScenario) return;

    // 默认的 mock 数据
    res.json(defaultData);
  },
};
```

## 支持的接口

当前支持以下接口的场景化配置：

- `overdueInfo`: POST /apimock/hbloandeal/repay/order/overdue/info
- `orderDetailV2`: /apimock/hbloandeal/repay/order/detail/\*/v2
- `repayPreCheck`: POST /apimock/hbloandeal/repay/pending/repayPreCheck
- `repayCheckSubmit`: POST /apimock/hbloandeal/repay/pending/repayCheckSubmit
- `supportStorage`: apimock/hbloandeal/repay/support/storage

## 使用方式

配置完成后，通过 URL 参数 `mockScenario` 来启用对应的场景化数据：

```
http://localhost:3000/business?mockScenario=scenario-yourScenario
```
