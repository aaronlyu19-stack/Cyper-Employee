# 技术债务跟踪

| ID | 描述 | 严重度 | 所属模块 | 备注 |
|----|------|--------|---------|------|
| TD-001 | 大量旧文件仍为 `.js`/`.jsx`，新增文件已强制 `.ts`/`.tsx` | Low | 全局 | 不影响功能，按需渐进迁移 |
| TD-002 | DCP 模块仍使用 DVA 状态管理，新页面已切换 Hooks | Low | dcp | 仅维护，不主动改写 |
| TD-003 | repayment index 与 indexV3 双入口架构 | Medium | repayment | index 直接渲染 indexV3，考虑合并 |
| TD-004 | 组件多版本共存（V1/V2/V3/V4/V6/V7） | Low | repayment | 版本化命名清晰但语义化不足 |
| TD-005 | `src/utils/request.js` 与 `repaymentRequest.js` 两套请求工具共存 | Low | 全局 | 新增统一使用 repaymentRequest |
| TD-006 | `src/constant/` 下文件仍为 `.js` | Low | 全局 | 按需迁移为 `.ts` |
| TD-007 | `img/repaymentV4/` 和 `img/repaymentV5/` 目录命名不语义化 | Low | repayment | 建议重命名为 common-icons 等 |
| TD-008 | 部分页面样式直接使用 750 值或 `@ratio`，未使用 `@scale` 模式 | Low | 旧页面 | 新文件已强制 `@scale`，旧文件不改写 |
| TD-009 | `src/hooks/index.js` 和 `src/lib/index.js` 为 `.js` 文件 | Low | 全局 | 入口文件，影响面小 |
| TD-010 | `repayment-components-cleanup-analysis.md` 位于项目根目录 | Low | 全局 | 属于历史分析报告，已完成清理 |
