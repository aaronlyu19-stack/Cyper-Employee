# CLAUDE.md

businessweb — DCP 开户、账单、还款、交易记录的移动端 H5 应用。

本文件为 AI 自动开发本项目时的强约束规范。所有 AI 生成的代码必须严格遵守以下规则。

## 常用命令

| 操作 | 命令 |
|------|------|
| 安装依赖 | `pnpm install` |
| 本地开发 | `pnpm start` |
| 生产构建 | `pnpm build` |
| 离线包构建 | `pnpm tar` |
| ESLint 修复 | `pnpm eslint:fix` |
| 样式检查 | `pnpm stylelint:fix` |
| 格式化 | `pnpm prettier:fix` |

## 文档索引

- 架构总览：[ARCHITECTURE.md](./ARCHITECTURE.md)

| 文档 | 说明 |
|------|------|
| [docs/modules/dcp.md](./docs/modules/dcp.md) | DCP 开户流程模块 |
| [docs/modules/dcp-bill.md](./docs/modules/dcp-bill.md) | DCP 账单模块 |
| [docs/modules/repayment.md](./docs/modules/repayment.md) | 还款模块（活跃） |
| [docs/modules/trade-record.md](./docs/modules/trade-record.md) | 交易记录模块（活跃） |
| [docs/standards/core-beliefs.md](./docs/standards/core-beliefs.md) | 核心开发原则 |
| [docs/standards/design.md](./docs/standards/design.md) | UI/CSS 设计规范 |
| [docs/standards/security.md](./docs/standards/security.md) | 安全规范 |
| [docs/standards/reliability.md](./docs/standards/reliability.md) | 可靠性规范 |
| [docs/standards/quality-score.md](./docs/standards/quality-score.md) | 模块质量评分 |
| [docs/backlog/tech-debt.md](./docs/backlog/tech-debt.md) | 技术债务跟踪 |
| [docs/runbooks/local-dev.md](./docs/runbooks/local-dev.md) | 本地开发指南 |
| [docs/runbooks/build-deploy.md](./docs/runbooks/build-deploy.md) | 构建与部署 |
| [docs/runbooks/offline-package-scripts.md](./docs/runbooks/offline-package-scripts.md) | 离线包辅助脚本 |
| [docs/references/umijs.md](./docs/references/umijs.md) | UmiJS v3 参考 |
| [docs/history/](./docs/history/) | 需求历史记录 |

---

## 〇、AI 文档导航规则

> 为避免上下文过载，按以下顺序查找信息，**禁止一次性读取所有页面的源码**，**禁止跳过已有代码直接生成全新实现**。

**开始代码开发前（强制）：**

1. 确认改动所属业务模块（`dcp`、`dcpBill`、`repayment`、`tradeRecord`）
2. 读取目标页面/组件目录结构，了解已有文件和模式
3. 读取同模块内最近新增的页面代码，保持风格一致

**查找组件/功能时：**

1. 先查 `src/components/` 目录 → 确认是否已有共享组件
2. 再查目标页面目录下的 `components/` → 确认是否已有局部组件
3. 查 `src/hooks/` 和页面级 `hooks/` → 确认是否已有相关 Hook
4. 查 `src/utils/` 和 `src/lib/` → 确认是否已有工具函数
5. 查 `src/services/` 和页面级 `services` → 确认是否已有 API 封装

**信息优先级：** 源码 TypeScript 定义 > 同模块已有代码模式 > 本文档描述。如果文档和代码冲突，以代码为准。

**架构问题：** 本文件（CLAUDE.md）已提供足够信息。

---

## 一、项目架构

### 1.1 基本信息

| 项目 | 值 |
|---|---|
| 项目名 | businessweb |
| 框架 | UmiJS v3（`umi@3.5.32`） |
| React 版本 | React 17.0.2 |
| 语言 | TypeScript + JavaScript（**新增文件必须为 `.ts`/`.tsx`，禁止新增 `.js`/`.jsx` 文件**） |
| 状态管理 | DVA（仅旧页面）/ React Hooks（新页面，**推荐**） |
| 样式方案 | Less + CSS Modules（Umi 内置） |
| CSS 单位转换 | postcss-px-to-viewport（750px 设计稿基准） |
| 包管理器 | pnpm v7（**禁止使用 npm 或 yarn**） |
| Node 版本 | v16.16.0（`.nvmrc` 锁定） |
| 路由 | Umi v3 配置式路由（`src/routes.js`） |
| 构建 | Webpack（Umi 内置） |

### 1.2 路径别名

```
@/* → src/*
@@/* → src/.umi/*
```

### 1.3 目录结构

```
src/
├── app.js                 # Umi 运行时配置（request、onRouteChange、render）
├── routes.js              # 路由配置（online + offline）
├── config.js              # API 基础 URL 配置
├── global.less            # 全局样式（reset、自定义字体、动画）
├── pages/                 # 页面目录
│   ├── dcp/               # DCP 开户流程
│   ├── dcpBill/           # DCP 账单
│   ├── repayment/         # 还款模块
│   └── tradeRecord/       # 交易记录
├── components/            # 全局共享组件
├── hooks/                 # 全局共享 Hooks
├── utils/                 # 工具函数
├── services/              # 全局 API 服务
├── lib/                   # 内部库（adaptAPI、track、nativeAbility 等）
├── constant/              # 常量定义
├── designs/               # 设计模式（singleton-publish）
├── images/                # 静态图片
└── static/                # 静态资源（css/common.less、字体）
```

### 1.4 业务模块职责

| 模块目录 | 业务领域 | 状态 |
|---|---|---|
| `pages/dcp/` | DCP 开户流程 | 维护中 |
| `pages/dcpBill/` | DCP 账单页面 | 维护中 |
| `pages/repayment/` | 还款（协商还款、合作方还款、结清等） | 活跃 |
| `pages/tradeRecord/` | 交易/借款记录 | 活跃 |

### 1.5 内部依赖库

| 包名 | 职责 |
|---|---|
| `@shuhejs/shuheapi` | JS Bridge，mPaaS/原生通信（API 调用、导航、登录） |
| `@shuhejs/device` | 设备/环境检测（mpaas、weWebview、taroIframe） |
| `@shuhejs/router` | 客户端路由，URL schema 映射 |
| `@shuhejs/utils` | 通用工具函数 |
| `@shuhejs/flat-track` | 事件埋点 |
| `@shuhecomp/mobile-plus` | 移动端 UI 组件（Dialog 等） |
| `@shuhecomp/hooks` | 共享 React Hooks（`useMemoizedFn` 等） |
| `@shuhecomp/polyfill-js` | Polyfill + UI 基础能力（Toast、Loading） |

---

## 二、新增代码编码规范

> **以下规范从 `src/pages/repayment/cooperationRepay` 和 `src/components/InsuranceAddOn` 提炼而来，所有新增代码必须遵循。**

### 2.1 目录结构规范

**页面级目录结构：**

```
src/pages/<模块>/<页面名>/
├── index.tsx              # 页面入口（纯装配器，不含复杂逻辑）
├── index.less             # 页面样式
├── types.ts               # 页面级类型定义
├── constants.ts           # 常量定义
├── utils.ts               # 工具函数
├── variables.less         # 共享 Less 变量（可选）
├── components/            # 局部 UI 组件
│   └── XxxSection/
│       ├── index.tsx
│       ├── index.less
│       ├── types.ts       # 复杂组件的类型定义（可选）
│       ├── hooks/         # 组件级 Hooks（可选）
│       └── img/           # 静态资源（可选）
├── hooks/                 # 页面级自定义 Hooks
│   ├── useXxxInit.ts
│   ├── useXxxSubmit.ts
│   └── ...
└── track/                 # 埋点
    └── v1/
        ├── index.ts
        └── trackPoint.ts
```

**共享组件目录结构：**

```
src/components/<ComponentName>/
├── index.tsx              # 组件入口
├── hooks/
│   └── useXxx.ts          # 数据获取/逻辑 Hook
├── components/
│   └── XxxModal/
│       ├── index.tsx      # 子组件入口
│       ├── index.less     # 子组件样式
│       ├── types.ts       # 类型定义
│       ├── constants.ts   # 常量
│       ├── utils.ts       # 工具函数
│       ├── img/           # 静态资源
│       ├── track/         # 埋点
│       ├── hooks/         # 子组件级 Hooks
│       └── components/    # 更深层子组件
│           ├── Button/
│           ├── ModalContent/
│           ├── ModalHeader/
│           └── ModalFooter/
└── ...
```

### 2.2 文件命名规范

| 文件类型 | 命名规范 | 示例 |
|---|---|---|
| 组件目录 | PascalCase | `AmountSection/`、`CardListPopup/`、`InsuranceAddOnModal/` |
| 组件入口 | `index.tsx` | `AmountSection/index.tsx` |
| 样式文件 | `index.less`（与组件同目录） | `AmountSection/index.less` |
| 类型定义 | `types.ts` | `SubmitButton/types.ts` |
| 常量定义 | `constants.ts` | `cooperationRepay/constants.ts` |
| 工具函数 | `utils.ts` | `cooperationRepay/utils.ts` |
| Hook 文件 | `use` 前缀 + camelCase | `useAmountInput.ts`、`useAutoCountDown.ts` |
| 埋点文件 | `track/v1/index.ts`、`track/v1/trackPoint.ts` | — |
| Less 变量 | `variables.less` | `cooperationRepay/variables.less` |
| 静态资源目录 | `img/` 或 `imgs/` | `img/arrowDown.svg` |

### 2.3 组件编写规范

#### 组件定义

- **必须使用函数组件**，禁止 class 组件
- **新增共享组件使用命名导出**（参考 InsuranceAddOn）：
  ```tsx
  export const InsuranceAddOn: React.FC<InsuranceAddOnProps> = (props) => { ... };
  ```
- **新增页面组件使用默认导出**（参考 cooperationRepay）：
  ```tsx
  const CooperationRepay: React.FC<Props> = (props) => { ... };
  export default CooperationRepay;
  ```
- 使用 `forwardRef` 时**必须设置 `displayName`**：
  ```tsx
  const AmountInput = forwardRef<AmountSectionRef, AmountSectionProps>((props, ref) => { ... });
  AmountInput.displayName = 'AmountInput';
  ```

#### 页面组件架构模式（装配器模式）

页面入口 `index.tsx` 仅负责**装配和协调**，禁止包含复杂业务逻辑：

```tsx
// index.tsx - 页面入口
// 第三方库导入
import { useMemoizedFn } from '@shuhecomp/hooks';
import { useEffect, useRef } from 'react';

// 项目级导入
import { useNavigationBar } from '@/hooks/useNavigationBar';
import { composeParams } from '@/utils/composeParams';

// 组件导入
import { AmountSection } from './components/AmountSection';
import { CardSection } from './components/CardSection';

// 自定义 Hooks
import { useCooperationRepayInit } from './hooks/useCooperationRepayInit';
import { useRepaySubmit } from './hooks/useRepaySubmit';

// 样式
import styles from './index.less';

// 埋点
import { usePageTrack } from './track/v1';

// 类型
import type { IUrlParams } from './types';

const CooperationRepay: React.FC = () => {
  // 1. Hooks 调用
  const { data, cardList, selectedCard, setSelectedCard } = useCooperationRepayInit({ ... });
  const { handleSubmit } = useRepaySubmit({ ... });

  // 2. 事件处理（用 useMemoizedFn 包装）
  const onSubmit = useMemoizedFn(() => { handleSubmit(); });

  // 3. 渲染
  return (
    <div className={styles.page}>
      <AmountSection ... />
      <CardSection ... />
    </div>
  );
};

export default CooperationRepay;
```

#### 导入顺序（强制）

导入语句**必须**按以下顺序分组，组间用空行分隔（同组内顺序不限制）：

```tsx
// 第三方库导入
import { useMemoizedFn } from '@shuhecomp/hooks';
import React, { useState, useRef } from 'react';
import clsx from 'clsx';

// 项目级导入（@/ 开头）
import useNavigationBar from '@/hooks/useNavigationBar';
import { formatRichText } from '@/utils/richText';

// 组件导入（本地）
import { AmountSection } from './components/AmountSection';

// 自定义 Hooks（本地）
import { useCooperationRepayInit } from './hooks/useCooperationRepayInit';

// 样式
import styles from './index.less';

// 埋点
import { usePageTrack } from './track/v1';

// 类型导入（使用 import type）
import type { IUrlParams } from './types';
```

#### 容器/展示分离

- **容器组件（页面入口或顶层组件）**：负责数据获取、状态管理、Hook 编排
- **展示组件（子组件）**：通过 props 接收数据和回调，不直接调用 API 或管理全局状态
- 复杂输入组件使用 `forwardRef` + `useImperativeHandle` 暴露命令式方法（如 `focus`、`setValue`）

### 2.4 TypeScript 规范

#### 类型命名

| 类型用途 | 命名规范 | 示例 |
|---|---|---|
| 数据/API 接口 | `I` 前缀 + PascalCase | `IInitData`、`IApiResponse<T>`、`ISoldCardItem` |
| 组件 Props | 组件名 + `Props`（不加 `I` 前缀） | `AmountSectionProps`、`InsuranceAddOnModalProps` |
| Ref 接口 | 组件名 + `Ref` | `AmountSectionRef`、`VcodeContentRef` |
| Hook 参数 | `Use[HookName]Params` | `UseCooperationRepayInitParams` |
| Hook 返回值 | `Use[HookName]Result` | `UseRepaySubmitResult` |
| 枚举/常量类型 | 从 `as const` 对象推导 | `type IElementType = typeof elementTypes[keyof typeof elementTypes]` |
| 状态联合类型 | `I` 前缀 + 描述性名称 | `type ISoldRepayStatus = 'REPAY_PAYING' \| 'REPAY_SUCCESS'` |

#### 类型定义要求

- 所有公共 Props 字段**必须添加中文 JSDoc 注释**：
  ```typescript
  export interface IInitData {
    /** 最大可还金额（分），从 URL 参数获取 */
    maxAmount: number;
    /** 银行卡列表 */
    cardList: ISoldCardItem[];
  }
  ```
- 简单组件的 Props 可在组件文件内定义；复杂组件**必须**拆到独立 `types.ts`
- API 接口类型的 JSDoc 注释中**应标注对应的接口路径和方法**：
  ```typescript
  /** POST /repay/pending/sold/paypage */
  export interface ISoldPaypageResponse { ... }
  ```
- **禁止使用 TypeScript `enum`**，使用 `as const` 对象代替：
  ```typescript
  // ✅ 正确
  export const ButtonLayoutType = { YSGB: 'ysgb', SKXG: 'skxg' } as const;

  // ❌ 禁止
  enum ButtonLayoutType { YSGB = 'ysgb', SKXG = 'skxg' }
  ```
- 使用 `import type` 导入仅用于类型位置的类型

### 2.5 自定义 Hooks 规范

#### 组织原则

- **一个 Hook 对应一个领域关注点**，禁止在单个 Hook 中混合不相关的逻辑
- Hook 文件放在 `hooks/` 目录下，命名遵循 `useXxx.ts` 格式
- 页面级 Hook 命名体现领域：`useCooperationRepayInit`、`useRepaySubmit`、`useCardSelection`

#### 编写规范

- **使用 `useMemoizedFn`**（来自 `@shuhecomp/hooks`）替代 `useCallback` 创建稳定的函数引用：
  ```typescript
  import { useMemoizedFn } from '@shuhecomp/hooks';

  const handleSubmit = useMemoizedFn(() => { ... });
  ```
- 使用 `useRef` 保存不触发重渲染的可变值（锁、定时器引用、取消标记等）
- 数据获取 Hook 返回 `{ data, loading, error }` 三元组
- Hook 参数和返回值**必须定义类型接口**

#### 防重复提交模式

```typescript
const submitLock = useRef(false);

const handleSubmit = useMemoizedFn(async () => {
  if (submitLock.current) return;
  submitLock.current = true;
  try {
    // ... 提交逻辑
  } finally {
    submitLock.current = false;
  }
});
```

### 2.6 状态管理规范

#### 新增页面（强制使用 Hooks 模式）

- **禁止为新增页面创建 DVA model**
- 组件级状态使用 `useState` + `useRef`
- 跨组件通信使用 props 传递或 `React.createContext`
- 复杂状态逻辑提取到自定义 Hook 中

#### 已有 DVA 页面（维护时遵循既有模式）

- DVA model 使用 `namespace` + `Store` 后缀命名：`tradeRecordHomeStore`、`loanDetailStore`
- 使用 `applyReduce` 通用 reducer 进行浅合并状态更新：
  ```typescript
  reducers: {
    applyReduce(state: any, action: any) {
      return { ...state, ...action.payload };
    },
  }
  ```
- 从 `umi` 导入 `connect`（不是从 `dva`）
- 仅页面级组件使用 `connect`，子组件通过 props 接收 `dispatch` 和 store

### 2.7 API 请求规范

#### 服务层组织

- API 函数定义在页面级 `services/` 目录或 `services.ts` 文件中
- 全局共享 API 放在 `src/services/` 下
- 每个 API 函数对应一个接口端点
- **新增请求函数统一使用 `@/utils/repaymentRequest`**（旧代码中存在 `@/utils/request`，仅维护时保持一致）

#### 请求函数编写模式

```typescript
import request from '@/utils/repaymentRequest'; // 新增请求函数统一使用 repaymentRequest

const prefix = UI_RUNTIME_ENV === 'local' ? '/apimock/' : '/';

/** POST /repay/pending/sold/paypage - 获取还款页面数据 */
export const getSoldPaypage = (params: ISoldPaypageParams) => {
  return request(`${prefix}hbloandeal/repay/pending/sold/paypage`, {
    method: 'POST',
    body: params,
  });
};
```

#### 在 Hooks 中调用 API

```typescript
// ✅ 正确：在 Hook 中使用 async/await + try/catch/finally
const fetchData = useMemoizedFn(async () => {
  setLoading(true);
  try {
    const res = await getSoldPaypage(params);
    if (res?.data) {
      setData(res.data);
    }
  } catch (error) {
    Toast.info(handleError(error));
  } finally {
    setLoading(false);
  }
});

// ✅ 也可接受：Promise 链式调用
useEffect(() => {
  getMembershipEntryInfo({ pageType, scene })
    .then((res) => { setData(res?.data); })
    .catch((err) => { console.warn(err); })
    .finally(() => { setLoading(false); });
}, [pageType, scene]);
```

#### 错误处理

- 错误消息集中定义在 `constants.ts` 的 `ErrorMessages` 对象中
- 使用 `Toast.info()` 显示瞬态错误提示
- 使用 `Loading.show()` / `Loading.hide()` 管理全局加载状态
- 编写 `handleError()` 工具函数统一提取错误信息

### 2.8 样式规范

#### 技术方案

- **CSS Modules + Less**：所有样式文件为 `.less`，通过 `import styles from './index.less'` 引入
- **设计稿基准**：750px 宽度（2x iPhone），postcss-px-to-viewport 自动将 px 转为 vw

#### 尺寸编写方式

**新增样式文件必须使用 `@scale` 乘法模式**，禁止直接写 750 值或使用 `@ratio`。

已有文件中可能存在以下旧写法（仅维护时保持一致，不要求改写）：

| 方式 | 写法 | 状态 |
|---|---|---|
| **@scale 乘法** | `font-size: (14px * @scale);` | **新增文件强制使用** |
| 直接 750 值 | `font-size: 28px;` | 旧代码遗留，新文件禁止 |
| @ratio 乘法 | `font-size: 14px * @ratio;` | 旧代码遗留，新文件禁止 |

新增页面/组件**必须**在页面目录下创建 `variables.less`：

```less
// variables.less
// 750 设计稿相对 375 的缩放比例
@scale: 2;
```

#### Less 文件编写规则

```less
// 引入共享变量（reference 模式，不输出冗余样式）
@import (reference) '~@/static/css/common.less';
// 或引入页面级变量
@import '../../variables.less';

.pageContainer {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background: #f8f9fd;
}

.amountSection {
  padding: (12px * @scale) (16px * @scale);
  font-size: (14px * @scale);
  font-family: PingFang SC, sans-serif;
  color: #333;
}
```

#### 类名规范

- Less 文件中**使用 camelCase 类名**（因 CSS Modules 需通过 JS 对象属性访问）
- 动态类名使用 `clsx` 组合：
  ```tsx
  import clsx from 'clsx';
  className={clsx(styles.footer, styles[`footer-${layout}`])}
  ```
- 简单条件可使用模板字符串：
  ```tsx
  className={`${styles.cardItem} ${!available ? styles.cardDisabled : ''}`}
  ```

#### 安全区域适配

底部固定定位组件**必须**使用 `constant()` + `env()` 双写：

```less
padding-bottom: constant(safe-area-inset-bottom);
padding-bottom: env(safe-area-inset-bottom);
// 或配合 calc：
padding-bottom: calc((120px * @scale) + env(safe-area-inset-bottom, 0px));
```

#### 自定义字体

- 正文字体：`PingFang SC, sans-serif`
- 品牌加粗：`shuhe-bold`
- 品牌常规：`shuhe-regular`

### 2.9 常量定义规范

```typescript
// ✅ 正确：as const 对象，PascalCase 对象名，UPPER_SNAKE_CASE 键
export const ErrorMessages = {
  AMOUNT_EMPTY: '请输入还款金额',
  AMOUNT_TOO_LOW: '还款金额不能低于{minAmount}元',
  AMOUNT_TOO_HIGH: '本次最高可还{maxAmount}元',
} as const;

export const AmountLimit = {
  MIN: 0.01,
  MAX: 999999999,
} as const;

// ✅ 正确：顶层标量常量使用 UPPER_SNAKE_CASE
export const SOLD_REPAY_SCENE = 'soldRepay';
export const PAGE_TYPE = 'cooperationRepay';
```

### 2.10 注释规范

- **所有注释必须使用中文**（JSDoc、行内注释、TODO、Less 注释）
- 公共 API 使用 `/** */` JSDoc 格式，包含参数说明
- 行内逻辑使用 `//` 单行注释
- 文件顶部使用 JSDoc 描述文件用途
- 接口属性字段**必须添加** `/** */` 注释
- REQ/STORY 编号在文件头部标注

### 2.11 埋点规范

#### 目录结构

```
track/
└── v1/
    ├── index.ts       # 导出 usePageTrack Hook
    └── trackPoint.ts  # 埋点事件常量定义
```

#### 回调式埋点（推荐，参考 InsuranceAddOn）

组件不直接调用埋点 SDK，而是通过 props 接收 `trackFn` 回调，保持组件与埋点 SDK 的解耦：

```typescript
// 定义埋点参数类型
export interface ITrackParams {
  elementType: IElementType;
  trackType: ITrackType;
  extraData?: Record<string, any>;
}

// 组件通过 props 接收
interface Props {
  trackFn?: (params: ITrackParams) => void;
}
```

#### Hook 式埋点（参考 cooperationRepay）

```typescript
export const usePageTrack = () => {
  const { track } = useTrack();
  const trackSubmitClick = useMemoizedFn((data: { uid: string; orderNo: string }) => {
    track({ ...TrackPoints.submitClick, extraData: data });
  });
  return { trackSubmitClick };
};
```

### 2.12 导航与路由规范

- 使用 `composeParams()` 解析 URL 查询参数
- 页面跳转使用 `ShuheAPI.openUrl()`：
  - App 内：设置 `dismissSelf: true` 关闭当前页
  - 浏览器：设置 `replace: true` 替换当前历史记录
- 深链使用 `huanbei://mPaaS/...` scheme
- 设备检测**必须使用 `@shuhejs/device`**，禁止自行解析 UA
- 导航栏配置使用 `useNavigationBar` Hook

---

## 三、移动端兼容性

**本项目为移动端 H5 应用，运行在 mPaaS WebView、微信、手机浏览器中。**

### 3.1 CSS 兼容性

**布局：**
- `display: flex` 可直接使用
- **禁止** `display: grid` / `gap` / `position: sticky`

**安全区域：** 见 2.8 节

**禁止使用的 CSS 特性：**

| 特性 | 原因 |
|---|---|
| `display: grid` / `gap`（grid） | 低版本不支持 |
| `position: sticky` | 低版本不支持 |
| `:has()` / `@container` / `@layer` | 仅现代浏览器 |
| `backdrop-filter` / `aspect-ratio` | 兼容性不足 |
| `logical properties`（`margin-inline` 等） | 兼容性不足 |

**单位规范：**

| 可用 | 禁止 |
|---|---|
| `px`（postcss-px-to-viewport 自动转 vw）、`vw/vh`、`%` | `rem`、`rpx` |

### 3.2 JavaScript API 兼容性

- `Optional Chaining (?.)`、`Nullish Coalescing (??)` → 可用，编译时转换
- 设备检测**必须使用 `@shuhejs/device`**，禁止自行编写 UA 解析
- 所有 `addEventListener` **必须在组件卸载时 `removeEventListener`**

---

## 四、代码格式化

所有规则通过 `cooklint` 包统一管理，pre-commit hook 自动执行。

### 4.1 Prettier

| 规则 | 值 |
|---|---|
| 缩进 | 2 空格 |
| 引号 | 单引号 |
| 分号 | 必须 |
| 尾逗号 | 所有位置（`all`） |

### 4.2 ESLint

- 预设：`react-ts`（cooklint）
- 未使用变量：报错，`_` 开头可豁免
- 全局变量：`UI_RUNTIME_ENV`、`CONTEXT_PATH`
- `no-console`：关闭

### 4.3 Stylelint

- 配置来源：`cooklint`，支持 CSS/Less/SCSS

---

## 五、Git 规范

### 5.1 提交规范

格式：`<type>(<STORY/REQ编号>): <描述>`

- 允许的 type：`feat`、`fix`、`docs`、`style`、`build`、`refactor`、`revert`、`test`、`perf`、`ci`、`chore`、`hotfix`
- 除 `hotfix` 外，**必须**关联 STORY 或 REQ 编号
- 示例：`feat(REQ-34165): 小程序端人脸识别新增原力供应商支持`

### 5.2 pre-commit

Husky 自动运行 `lint-staged`：
1. `.js/.jsx/.ts/.tsx` → Prettier → ESLint
2. `.css/.less/.scss` → Prettier → Stylelint

### 5.3 包管理器

**只允许使用 pnpm**（`preinstall` 脚本强制校验）。

---

## 六、禁止事项汇总

### 架构与依赖

| 编号 | 禁止事项 |
|---|---|
| F-01 | 禁止使用 npm 或 yarn 安装依赖 |
| F-02 | 禁止为新增页面创建 DVA model（必须使用 Hooks 模式） |
| F-03 | 禁止引入新的第三方状态管理库（Redux、MobX、Zustand 等） |
| F-04 | 禁止在不了解已有组件/Hook 的情况下重复造轮子 |

### 组件与代码

| 编号 | 禁止事项 |
|---|---|
| F-05 | 禁止使用 class 组件 |
| F-06 | 禁止使用 TypeScript `enum`，必须使用 `as const` 对象 |
| F-07 | 禁止使用 `useCallback`，统一使用 `useMemoizedFn` |
| F-08 | 禁止在页面入口文件中编写复杂业务逻辑（必须提取到 Hook） |
| F-09 | 禁止使用英文注释（统一使用中文） |
| F-10 | 禁止新增 `.js`/`.jsx` 文件，所有新增文件必须为 `.ts`/`.tsx` |

### 样式

| 编号 | 禁止事项 |
|---|---|
| F-11 | 禁止使用 `rem`、`rpx` 单位 |
| F-12 | 禁止使用 CSS-in-JS 方案 |
| F-13 | 禁止使用 `display: grid`、`position: sticky` 等不兼容特性 |
| F-14 | 禁止在 CSS Modules 中使用 kebab-case 类名（必须 camelCase） |
| F-15 | 禁止新增样式文件使用直接 750 值或 `@ratio` 写法，必须使用 `@scale` 乘法模式 |

### 工程化

| 编号 | 禁止事项 |
|---|---|
| F-16 | 禁止在 `hotfix` 以外的提交类型中省略 STORY/REQ 编号 |
| F-17 | 禁止自行编写 UserAgent 解析，必须使用 `@shuhejs/device` |
| F-18 | 禁止一次性读取所有页面源码（先定位再深入） |
| F-19 | 禁止不读取已有代码就生成新实现 |

---

## 七、新增页面完整流程

当 AI 需要新增一个页面时，**必须按以下步骤执行**：

1. **确认需求**：明确 REQ/STORY 编号、所属业务模块、页面路径
2. **查找已有代码**：检查 `src/components/`、`src/hooks/`、`src/utils/` 是否已有可复用的组件和工具
3. **创建目录结构**：按 2.1 节规范创建页面目录
4. **定义类型**：在 `types.ts` 中定义所有接口类型，遵循 2.4 节命名规范
5. **定义常量**：在 `constants.ts` 中集中定义错误消息和业务常量
6. **编写 API 服务**：在 `services/` 或页面级 `services.ts` 中定义 API 函数
7. **编写自定义 Hooks**：按领域拆分，每个 Hook 一个文件
8. **编写子组件**：纯展示组件，通过 props 接收数据
9. **编写页面入口**：仅做装配和协调，遵循装配器模式
10. **编写样式**：CSS Modules + Less，遵循 2.8 节规范
11. **配置路由**：在 `src/routes.js` 中添加路由配置
12. **提交代码**：遵循 Git 提交规范，关联 REQ/STORY 编号
