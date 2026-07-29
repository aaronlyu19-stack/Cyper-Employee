# UI/CSS 设计规范

## 设计稿基准

- 设计稿宽度：750px（2x iPhone）
- postcss-px-to-viewport 自动将 px 转为 vw

## 尺寸编写

**新增文件强制使用 `@scale` 乘法模式**：

```less
@import '../../variables.less';  // @scale: 2;

.container {
  padding: (12px * @scale) (16px * @scale);
  font-size: (14px * @scale);
}
```

旧文件中的 750 直写值和 `@ratio` 写法仅维护时保持一致。

## 样式方案

- CSS Modules + Less
- camelCase 类名（CSS Modules 要求）
- 动态类名使用 `clsx` 组合

## 字体

| 用途 | 字体 |
|------|------|
| 正文 | PingFang SC, sans-serif |
| 品牌加粗 | shuhe-bold |
| 品牌常规 | shuhe-regular |

## 安全区域

底部固定组件必须使用 `constant()` + `env()` 双写：

```less
padding-bottom: constant(safe-area-inset-bottom);
padding-bottom: env(safe-area-inset-bottom);
```

## 单位规范

| 可用 | 禁止 |
|------|------|
| px（自动转 vw）、vw/vh、% | rem、rpx |

## 禁止使用的 CSS 特性

`display: grid`、`gap`（grid）、`position: sticky`、`:has()`、`@container`、`@layer`、`backdrop-filter`、`aspect-ratio`、logical properties
