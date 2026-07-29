# useEarlySettlementSurveySubmit 提交流程说明

## 结论

如果 `submitEarlySettlementSurvey` 一直失败，当前逻辑不会卡住后续流程。提交失败只会上报 `settle_survey_submit_fail`，不会展示 Toast，也不会 `return`；随后仍会继续调用 `repaymentPendingCheckSubmit` 重新试算。只有重新试算失败时，才会展示 Toast，并保留问卷弹窗供用户重试或跳过。

## 流程

```mermaid
flowchart TD
  A["用户点击提交问卷"] --> B{"submitLock 或参数缺失?"}
  B -->|是| C["直接返回"]
  B -->|否| D["加锁并展示 Loading"]
  D --> E["上报 settle_survey_submit"]
  E --> F["调用 submitEarlySettlementSurvey"]
  F -->|失败| G["上报 settle_survey_submit_fail"]
  F -->|成功| H["继续后续流程"]
  G --> I["不展示 Toast，不阻断"]
  I --> J["调用 repaymentPendingCheckSubmit 重新试算"]
  H --> J
  J -->|失败| K["上报 settle_survey_retrial_fail 并 Toast"]
  J -->|成功| L["关闭问卷弹窗"]
  L --> M["onContinueRepay 继续原还款流程"]
  K --> N["finally 解锁并隐藏 Loading"]
  M --> N
```

## 关键代码

- `src/pages/tradeRecord/loanDetail/hooks/useEarlySettlementSurveySubmit.ts`
  - 先上报 `settle_survey_submit`，再调用问卷提交接口。
  - 问卷提交接口按 Wiki 版 `/hbloandeal/survey/submit` 契约提交 `scene=SETTLEMENT`、`bizId`、`surveyId` 和 `answers[{questionId, optionId}]`，不会向服务端回传题面或选项文案。
  - 问卷提交接口 HTTP 失败或 HTTP 200 业务失败时只执行 `onSubmitFailTrack`，没有 Toast，也没有提前返回。
  - 无论问卷提交接口成功或失败，都会继续调用 `repaymentPendingCheckSubmit(repayParams)`。
  - 重新试算成功后关闭问卷并调用 `onContinueRepay`。
  - 重新试算失败时上报 `settle_survey_retrial_fail` 并展示 Toast。

## 风险与取舍

当前实现把问卷答案提交作为弱依赖，优先保证提前结清主流程可继续。代价是数据侧可能出现“用户点击了提交问卷，但服务端未成功保存答案”的情况；该情况会通过 `settle_survey_submit_fail` 保留失败原因，方便后续统计和排查。
