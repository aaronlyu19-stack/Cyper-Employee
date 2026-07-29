# REQ-34783 提前结清原因问卷实现说明

## 1. 需求目标

本次需求是在借还详情页的“提前结清”流程中增加原因问卷，用于收集用户提前结清的主要原因。问卷只作为提前结清链路中的一个中间弹窗，不新增独立页面路由，也不改变原有借还详情页入口。

用户点击底部“提前结清”后，页面触发 `useEarlySettlementSurvey` 流程 Hook，由 Hook 先调用 `hbloandeal/repay/pending/repayPreCheck` 做还款预校验；该接口不读取业务返回字段，请求未抛异常即视为校验通过。预校验失败时提示用户并停止后续流程；预校验通过后再获取问卷策略。用户提交问卷或主动跳过后都会调用 `hbloandeal/repay/pending/repayCheckSubmit`，试算成功后继续主流程，失败时保留弹窗允许重试或降级跳过。问卷提交接口和跳过记录接口都是弱依赖：提交失败只记录失败埋点，不展示 Toast，也不阻断后续重新试算和主流程；跳过记录失败用户无感，前端含首次调用最多静默尝试 3 次，最终失败仅记录失败埋点，但重新试算必须等待跳过记录尝试结束后再发起。

## 2. 总体实现思路

本次实现采用“借还详情页容器 + 独立问卷组件”的方式：

- 借还详情页负责构造还款参数、判断底部入口是否启用问卷流程，并把继续还款回调交给 Hook。
- `useEarlySettlementSurvey` 负责预校验、问卷获取、策略降级、跳过、提交后重新试算和 Loading/Toast 编排。
- `EarlySettlementSurvey` 负责问卷弹窗的 UI、题目切换、选项选中、按钮交互和基础校验。
- 问卷组件放在 `src/components` 下，作为提前结清问卷业务组件，后续如果其他页面需要复用，可以通过 props 接入。
- 不新增路由，不新增 DVA model，问卷内部使用 React Hooks 管理局部状态。

这样做的原因是：问卷只依附于提前结清流程，不是一个可独立访问的页面；同时，把问卷 UI 和状态封装成独立组件，可以避免借还详情页继续膨胀。

## 3. 流程接入位置

接入点在借还详情页 `src/pages/tradeRecord/loanDetail/index.tsx`。

原流程中，用户点击底部“提前结清”按钮后，会直接进入提前结清试算和提交前检查。现在改为先预校验，再进入问卷展示判断，问卷终态后才执行原有 `repayCheckSubmit`：

1. 用户点击“提前结清”。
2. 页面触发 `useEarlySettlementSurvey`，Hook 调用 `hbloandeal/repay/pending/repayPreCheck`，接口未抛异常即代表通过。
3. 预校验失败时 Toast 提示并停止；通过后调用问卷获取逻辑，判断是否需要展示问卷。
4. 如果不需要展示问卷、问卷获取失败或问卷结构非法，直接调用 `hbloandeal/repay/pending/repayCheckSubmit` 继续原提前结清流程。
5. 如果需要展示问卷，弹出 `EarlySettlementSurvey`。
6. 用户点击“提交问卷”后，无论问卷提交接口成功或失败，页面都会重新调用 `hbloandeal/repay/pending/repayCheckSubmit`；重新试算成功后关闭问卷并继续原提前结清后续流程，失败则保留弹窗允许重试或降级跳过。
7. 用户主动跳过后，页面先后台记录跳过行为，含首次调用最多静默尝试 3 次；跳过记录失败用户无感，最终失败仅上报 `settle_survey_skip_fail`。跳过记录尝试结束后，页面再重新调用 `hbloandeal/repay/pending/repayCheckSubmit`。

该设计保证了问卷是一个插入式流程，不破坏原有主流程结构。

## 4. 组件结构

问卷组件位于 `src/components/EarlySettlementSurvey/`，核心结构如下：

```text
src/components/EarlySettlementSurvey/
├── index.tsx
├── index.less
├── constants.ts
├── types.ts
├── variables.less
├── img/
│   └── headerBg.svg
└── components/
    ├── SurveyHeader/
    ├── SurveyQuestionCard/
    └── SurveyFooter/
```

各部分职责：

- `index.tsx`：问卷弹窗主组件，负责组装 Header、QuestionCard、Footer，管理当前题、已选答案、下一题、提交、跳过和取消。
- `SurveyHeader`：展示标题、描述、跳过按钮和头部背景图。
- `SurveyQuestionCard`：展示当前题标题和选项列表，负责选项选中态展示。
- `SurveyFooter`：展示“取消”和“下一题/提交问卷”按钮。
- `constants.ts`：统一维护按钮文案和未选择答案提示文案。
- `types.ts`：维护问卷数据、答案、回调参数等类型。
- `variables.less`：维护 `@scale` 和文字截断 mixin。

## 5. 弹窗实现

弹窗使用 `@shuhecomp/mobile-plus` 的 `Dialog` 实现，原因是项目已有移动端弹窗能力，并且用户明确要求蒙层实现使用该组件。

弹窗行为如下：

- 底部弹出。
- 点击蒙层不关闭弹窗。
- 点击“取消”关闭弹窗，不保存已选问卷进度。
- 点击“跳过”后台记录主动跳过行为，前端含首次调用最多静默尝试 3 次，期间使用全局 Loading 封住用户操作；跳过记录失败用户无感，最终失败仅记录失败埋点；跳过记录尝试结束后再调用 `hbloandeal/repay/pending/repayCheckSubmit`，重新试算成功后关闭弹窗并继续提前结清主流程，失败时保留弹窗允许再次跳过或改为提交问卷。
- 问卷流程只支持向前，不提供“上一题”入口。

## 6. 布局设计

弹窗整体采用三段式布局：Header 固定、Footer 固定、中间题目区域滚动。

布局目标：

- `modalContainer` 高度固定为 607px，避免题目和选项长短变化导致弹窗高度抖动；按 607 / 812 的百分比缩放方案已在样式注释中保留，方便后续恢复。
- Header 高度固定为 110px。
- Footer 高度由按钮区和安全区 padding 决定，始终可见。
- `cardWrapper` 作为中间内容区，题目和选项较多时只滚动这一块，并通过 `overflow: hidden` 的弹窗外层限制 iOS 橡皮筋滚动越界。
- 滚动条滑块最大位移会扣除题目卡片 `margin-bottom`，避免滑块滚到底时进入卡片底部留白区。
- 切换题目时，`cardWrapper` 会恢复到顶部；如果下一题无溢出则隐藏滚动条，如果下一题仍可滚动则滚动条滑块从顶部重新展示。
- Header 和 Footer 不参与滚动，避免用户在长问卷场景下看不到操作按钮。

关键样式点：

- Header 背景图使用 `img/headerBg.svg`，以正常宽高比铺满容器。
- Header `padding-top` 为 30px。
- Header 跳过按钮 `right` 为 15px。
- 弹窗顶部圆角为 8px。
- 弹窗整体高度固定为 607px。
- `cardWrapper` 顶部 padding 为 0。
- 题目卡片最小高度为 360px。
- 题目卡片 `margin-bottom` 为 22px。
- 题目卡片顶部 padding 为 15px。
- 选项列表 `margin-top` 为 15px。
- Footer `padding-top` 为 8px，底部保持 15px 并叠加安全区。

## 7. 文本截断策略

本次需求对移动端兼容性有要求，因此没有使用 `-webkit-line-clamp`、`-webkit-box` 这类私有属性，也没有使用省略号。

所有截断都集中在 `src/components/EarlySettlementSurvey/variables.less`：

```less
.textSingleLineClip() {
  overflow: hidden;
  white-space: nowrap;
}

.textMultiLineClip(@height) {
  max-height: @height;
  overflow: hidden;
  word-break: break-all;
}
```

实际效果是“生硬截断”：

- 标题和描述超长时直接裁掉，不展示省略号。
- 问题标题最多展示两行。
- 选项文案最多展示两行。
- 选项文案通过内部 `span.optionText` 截断，而不是直接在 `button` 上截断，避免按钮 padding 导致底部露出残余文字。

## 8. 按钮交互

根据最终反馈，主按钮一直保持高亮和可点击，不再根据是否选择答案置灰。

具体规则：

- 非最后一题展示“下一题”。
- 最后一题展示“提交问卷”。
- 未选择答案时点击“下一题”，停留当前题，并弹 Toast：`请选择符合你的答案`。
- 未选择答案时点击“提交问卷”，停留当前题，并弹 Toast：`请选择符合你的答案`。
- 已选择答案时点击“下一题”，进入下一题。
- 已选择答案时点击“提交问卷”，提交所有已答题目；提交接口失败时静默记录失败埋点，并继续重新试算。

这样做是为了和最终确认的交互保持一致：按钮不通过置灰表达不可点，而是在点击时做校验反馈。

## 9. 答题状态管理

问卷内部只维护当前弹窗生命周期内的答题状态。

状态管理包括：

- 当前题索引。
- 每题选中的选项。
- 当前题是否为最后一题。
- 当前题的已选答案。

每题是单选，用户点击同一题的其他选项时，会替换当前题答案。点击“取消”关闭弹窗后，不缓存本次答题进度。再次打开弹窗时，从第一题初始态开始。

## 10. 接口设计

本次问卷链路涉及四类接口：

- `/hbloandeal/repay/pending/repayPreCheck`：提前结清还款预校验，入参与 `repayCheckSubmit` 一致，返回为 void；前端只判断请求是否抛异常，不读取业务字段。
- `/hbloandeal/survey/fetch`：获取是否展示问卷及问卷题目，请求体为 `scene=SETTLEMENT`、`bizId`、`bizParams.orderNo`。
- `/hbloandeal/survey/submit`：提交问卷答案，请求体为 `scene=SETTLEMENT`、`bizId`、`surveyId`、`answers[{questionId, optionId}]`，不回传题面和选项文案。
- `/hbloandeal/survey/skip`：用户跳过问卷，请求体为 `scene=SETTLEMENT`、`bizId`、`surveyId`。

页面侧只在预校验通过后的终态继续调用 `hbloandeal/repay/pending/repayCheckSubmit`：问卷无需展示、问卷获取失败、问卷提交后、主动跳过记录尝试结束后都会进入该接口。问卷接口只负责问卷本身，不替代主流程提交接口。

提交问卷时，组件会把每一题的 `questionId`、选中的 `optionId` 和文案快照传给容器逻辑用于埋点；容器提交接口时只保留 `questionId` 和 `optionId`，题面与选项文案由服务端按 fetch 缓存回填。

## 11. Mock 场景

本次在 `mock/scenarios/mockScenario/REQ-34783/` 下增加了场景化 mock，支持本地通过以下链接验证问卷链路：

- 正常问卷链路：`http://localhost:8000/tradeRecord-loanDetail?orderNo=REQ-34783-order&mockScenario=scenario-REQ-34783`
- 提前结清预校验失败：`http://localhost:8000/tradeRecord-loanDetail?orderNo=REQ-34783-order&mockScenario=scenario-REQ-34783&mockRepayPreCheckFail=true`
- 提交问卷一直失败：`http://localhost:8000/tradeRecord-loanDetail?orderNo=REQ-34783-order&mockScenario=scenario-REQ-34783&mockSurveySubmitFail=true`
- 提交问卷前三次失败第四次成功：`http://localhost:8000/tradeRecord-loanDetail?orderNo=REQ-34783-order&mockScenario=scenario-REQ-34783&mockSurveySubmitFailTimes=3`
- 跳过问卷一直失败：`http://localhost:8000/tradeRecord-loanDetail?orderNo=REQ-34783-order&mockScenario=scenario-REQ-34783&mockSurveySkipFail=true`
- 跳过问卷前三次失败第四次成功：`http://localhost:8000/tradeRecord-loanDetail?orderNo=REQ-34783-order&mockScenario=scenario-REQ-34783&mockSurveySkipFailTimes=3`

Mock 覆盖：

- 借还详情页原有数据。
- 提前结清还款预校验。
- 提前结清试算数据。
- 提前结清主流程提交前检查。
- 问卷获取接口。
- 问卷提交接口。
- 问卷跳过接口。

问卷 mock 数据包含 5 道题，选项数量覆盖 2、2、4、6、7 个，并同时包含短题目、长题目、短选项和长选项，用于验证多题翻页、文本截断和滚动区域。

预校验失败 mock 支持通过 URL 查询参数控制：

- `mockRepayPreCheckFail=true`：预校验接口返回 HTTP 失败，前端提示用户并停止后续流程。
- `mockRepayPreCheckStatus=503`：自定义失败 HTTP 状态码，范围为 400 到 599。
- `mockRepayPreCheckCode=...`：自定义失败业务码。
- `mockRepayPreCheckMsg=...`：自定义失败提示文案。

提交失败 mock 支持通过 URL 查询参数控制：

- `mockSurveySubmitFail=true`：提交接口一直失败。
- `mockSurveySubmitFailTimes=3`：提交接口前 3 次失败，之后恢复成功。
- `mockSurveySubmitFailTimes=always`：提交接口一直失败。
- `mockSurveySubmitFailStatus=503`：自定义失败 HTTP 状态码，范围为 400 到 599。
- `mockSurveySubmitFailCode=...`：自定义失败业务码。
- `mockSurveySubmitFailMsg=...`：自定义失败提示文案。

跳过失败 mock 支持通过 URL 查询参数控制：

- `mockSurveySkipFail=true`：跳过接口一直失败。
- `mockSurveySkipFailTimes=3`：跳过接口前 3 次失败，之后恢复成功。
- `mockSurveySkipFailTimes=always`：跳过接口一直失败。
- `mockSurveySkipFailStatus=200`：模拟 HTTP 200 但业务失败；也支持 400 到 599 的 HTTP 失败状态码。
- `mockSurveySkipFailCode=...`：自定义失败业务码。
- `mockSurveySkipFailMsg=...`：自定义失败提示文案。

## 12. E2E 测试

本次增加了 Playwright E2E 相关选择器和场景测试。

测试重点：

- 进入借还详情页。
- 点击“提前结清”。
- 验证先调用 `repayPreCheck`，通过后才获取问卷。
- 验证 `repayPreCheck` 失败时不获取问卷、不调用 `repayCheckSubmit`。
- 验证问卷获取失败或策略不展示时不弹问卷，并继续调用 `repayCheckSubmit`。
- 展示提前结清问卷。
- 校验问卷弹窗高度固定为 607px。
- 选择第一题选项。
- 点击“下一题”进入第二题。
- 选择第二题选项。
- 点击“提交问卷”。
- 覆盖问卷提交接口失败不阻断后续重新试算。
- 跳过问卷成功路径。
- 跳过问卷失败时静默重试 3 次、不提示用户，并验证第 3 次跳过尝试完成后才继续重新试算。

此外还用临时 Playwright 脚本做了更细的交互验收，覆盖 Figma 交互稿里的关键状态。

验收结果：

- Q1 初始态默认无选中项：通过。
- 未选中点击下一题提示并停留当前题：通过。
- 点击选项进入选中态：通过。
- 点击其他选项切换选中项：通过。
- 已选中点击下一题进入 Q2：通过。
- 最后一题未选中提交提示并停留：通过。
- 最后一题选中提交调用接口并关闭：通过。
- 取消关闭弹窗：通过。
- 点击蒙层不关闭弹窗：通过。
- Header/Footer 固定且中间区域滚动：通过。
- 切换题目后滚动条隐藏或回到顶部：通过。
- 问卷弹窗高度固定 607px：通过。
- 题目卡片最小高度不低于 360px：通过。
- 问卷提交失败不展示 Toast、不阻断重新试算：通过。
- 无返回上一题入口：通过。

## 13. 设计取舍

当前实现和 Figma 交互稿仍保留一个有意取舍：

- Figma 全局交互规则写的是“选项固定展示 5 个槽位，不足 5 项时保留空白占位”。
- 当前实现只渲染接口返回的真实选项，不额外渲染空白占位。

当前保留该实现，是因为真实业务问卷更适合只展示有效选项，避免用户看到不可点击的空白槽位；本地 mock 已覆盖 2、2、4、6、7 个选项的场景，用于验证真实选项数量下的布局和滚动表现。如果后续仍要求完全贴合 Figma，可以在 `SurveyQuestionCard` 中补齐空白占位渲染。

## 14. 提交记录

本次需求相关代码已通过 commit 保存：

```text
69fa2f3f fix(REQ-34783): 优化提前结清问卷弹窗交互样式
```

该提交包含问卷弹窗样式、交互校验、文本截断、Header 背景、Footer 按钮行为等最终调整。

## 15. 总结

本次需求本质是在已有提前结清流程中插入一个不阻断主流程的问卷弹窗。实现上没有新增路由，也没有改造原页面状态模型，而是通过独立的 `EarlySettlementSurvey` 组件承载问卷 UI 和局部状态，由借还详情页负责主流程衔接。

最终实现遵循了用户确认后的交互：主按钮始终高亮，未选时点击校验并 Toast 提示；问卷提交失败静默降级并继续重新试算；Header/Footer 固定，中间内容滚动；弹窗高度固定 607px，题目卡片最小高度 360px；所有长文案采用移动端兼容的硬截断策略。
