# 无用代码清理记录

- **日期**: 2026-04-28
- **分支**: chore/cleanup-unused-code
- **类型**: 工程优化 — 死代码清理

---

## 改动总览

本次清理移除了项目中已确认无引用、无消费者的文件、组件和函数，减少代码维护负担和构建产物体积。

---

## 删除的文件与目录

| 文件/目录 | 类型 | 删除原因 |
|---|---|---|
| `src/config.js` | 配置文件 | 导出 `apiBaseUrl`，但全项目无引用（实际配置在其他位置） |
| `src/hooks/useLayout.js` | Hook 文件 | 仅在 barrel (`hooks/index.js`) 中导出，无外部消费者 |
| `src/static/css/flex.less` | 样式文件 | 全项目无 `import` 或 `@import` 引用 |
| 多个 `src/**/.DS_Store` | 系统文件 | macOS 系统产物，`.gitignore` 已配置忽略规则，属于历史误提交 |

> **注意**：`src/components/Loading/` 和 `src/components/Loading2/` 经回归测试发现仍有隐式依赖（Loading 被 `.umirc.ts` 的 `dynamicImport.loading` 配置引用，Loading2 被 `Contract` 组件通过相对路径引用），已恢复保留。

## 修改的文件

### `src/components/index.js`（barrel 导出清理）

移除以下 5 个无效的 re-export（对应组件无消费者通过 barrel 导入）：

| 移除的导出 | 原因 |
|---|---|
| `LazyComponent` | 仅通过直接路径 `import()` 动态导入，无消费者使用 barrel |
| `LazyComponentV2` | 同上 |
| `RenderComponentByType` | 同上 |
| `RenderComponentByTypeV2` | 同上 |
| `PopUpV2` | 仅通过直接路径导入，无消费者使用 barrel |

> 注：`Loading` 和 `Loading2` 的 barrel 导出也已移除（无消费者通过 barrel 导入），但组件目录保留（有其他方式引用）。

### `src/hooks/index.js`（barrel 导出清理）

移除 `useLayout` 的导入和 re-export（对应文件已删除）。

### `src/pages/tradeRecord/loanDetail/utils.ts`（死函数清理）

移除以下内容：

| 移除项 | 原因 |
|---|---|
| `formatParams()` 函数 | 仅被下方两个已删除函数调用 |
| `addNoticeToCalendar()` 导出函数 | 代码注释明确标注"已迁移到外层 utils/calendar，此处未使用" |
| `removeNoticeToCalendar()` 导出函数 | 同上，已迁移且无引用 |
| `import ShuheAPI from '@shuhejs/shuheapi'` | 上述函数删除后不再需要 |

保留的函数：`getRepayTargetStage()`、`computeDate()`（仍有外部引用）。

### `src/pages/tradeRecord/utils/calendar.ts`（死函数清理）

移除 `removeNoticeToCalendar()` 导出函数 — 已导出但全项目无消费者导入（`addNoticeToCalendar` 保留，有正常引用）。

---

## 未处理项（需团队确认）

| 文件/目录 | 原因 |
|---|---|
| `src/static/JSEngine/` 整个目录 | JS 代码内无引用，但可能被 mPaaS 原生容器构建管线消费 |
| `src/pages/repayment/result/test.jsx` | 无路由和引用，但文件注释标注"本组件无需删除" |
