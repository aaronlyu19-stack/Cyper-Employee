# 核心原则

## Agent-First 开发原则

1. **代码即文档**：TypeScript 类型定义是最准确的文档，优先阅读源码中的类型和 JSDoc
2. **先查后写**：修改任何代码前，必须先阅读目标文件和同模块已有代码
3. **模式跟随**：新增代码必须跟随同模块最近新增页面的模式（参考 `cooperationRepay`、`InsuranceAddOn`）
4. **最小改动**：bug 修复不要扩展为重构，功能实现不要添加额外配置性

## 依赖哲学

- **内部优先**：优先使用 `@shuhe*` 生态包，不引入外部同类库
- **禁止新增状态管理库**：Redux、MobX、Zustand 等一律禁止
- **新页面 Hooks Only**：禁止为新页面创建 DVA model

## 代码风格偏好

- **函数组件 + Hooks**：禁止 class 组件
- **useMemoizedFn 替代 useCallback**：统一使用 `@shuhecomp/hooks` 提供的稳定引用
- **中文注释**：所有注释（JSDoc、行内、TODO、Less）必须使用中文
- **as const 替代 enum**：禁止 TypeScript enum

## 测试策略

- 当前无强制单元测试要求
- 构建验证（`pnpm build`）是代码正确性的主要保障
- 上线前需要手动功能测试和兼容性测试

## 质量标准

- 新增文件必须为 `.ts`/`.tsx`
- 所有公共 Props 字段必须有中文 JSDoc 注释
- API 接口类型注释需标注接口路径和方法
- 页面入口遵循装配器模式，不含复杂业务逻辑
