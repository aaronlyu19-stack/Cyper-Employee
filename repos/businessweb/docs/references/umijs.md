# UmiJS v3 参考

## 官方文档

- UmiJS 官方文档：https://v3.umijs.org/
- DVA 文档：https://dvajs.com/

## 项目配置

### 路由配置

- 文件：`src/routes.js`
- 配置式路由（非约定式）
- 在线路由 + 离线路由分离

### 运行时配置

- 文件：`src/app.js`
- 配置 `request`、`onRouteChange`、`render` 等运行时能力

### 构建配置

- 环境目录：`build/`、`dev/`、`sit/`、`prod/`
- Webpack 配置通过 Umi 扩展

## 常用模式

### 路由跳转

```typescript
// 不使用 umi 的 history
// 使用 ShuheAPI.openUrl() 进行跳转
import ShuheAPI from '@shuhejs/shuheapi';

ShuheAPI.openUrl({
  url: 'huanbei://mPaaS/...',
  dismissSelf: true,  // App 内关闭当前页
  replace: true,       // 浏览器替换历史
});
```

### URL 参数

```typescript
import { composeParams } from '@/utils/composeParams';

const params = composeParams();
const { stageOrderNo } = params;
```

### DVA 连接（旧模式）

```typescript
import { connect } from 'umi';

export default connect(({ loanDetailStore }) => ({
  ...loanDetailStore,
}))(LoanDetail);
```

## 路径别名

```
@/*  → src/*
@@/* → src/.umi/*
```
