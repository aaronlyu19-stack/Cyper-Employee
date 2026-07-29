# 可靠性规范

## 目标设备

- iOS 9+
- Android 4.4+
- Chrome 49+
- mPaaS WebView
- 微信内置浏览器

## 浏览器兼容性（browserslist）

```
defaults
last 2 versions
> 0.1%
not dead
chrome >= 49
ios >= 9
android >= 4.4
```

## 性能策略

- **离线包**：核心页面通过 mPaaS 离线包加载，减少网络依赖
- **懒加载**：使用 `@loadable/component` 或 `LazyComponent` 按需加载
- **DLL**：通过 `pnpm dll` 预构建公共依赖
- **代码分割**：Webpack 自动 code splitting

## 错误处理

- 接口错误使用 `Toast.info()` 展示
- 全局加载状态使用 `Loading.show()` / `Loading.hide()`
- 错误消息集中定义在 `constants.ts` 的 `ErrorMessages` 对象中
- 编写 `handleError()` 工具函数统一提取错误信息

## 防重复提交

所有提交操作使用 `useRef` 锁模式：

```typescript
const submitLock = useRef(false);
const handleSubmit = useMemoizedFn(async () => {
  if (submitLock.current) return;
  submitLock.current = true;
  try { /* ... */ } finally { submitLock.current = false; }
});
```

## 事件监听

所有 `addEventListener` 必须在组件卸载时 `removeEventListener`。

## 监控

- 使用 `alife-logger` 进行前端监控
- `@shuhe/copilot-record` 进行操作录制
- `@ether/exposure` 进行曝光监控
