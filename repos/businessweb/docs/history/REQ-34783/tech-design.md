# REQ-34783 技术设计文档

> **需求编号**：REQ-34783
>
> **需求名称**：提前结清问卷流程
>
> **文档版本**：v1.0
>
> **创建日期**：2026-06-05
>
> **作者**：zhangtianyu

---

## 一、概述

本需求在借还详情页底部提前结清链路中新增问卷拦截流程：用户点击底部“提前结清”后先调用 `hbloandeal/repay/pending/repayPreCheck`，接口不抛异常即视为预校验通过；通过后根据问卷策略判断是否展示弹窗，用户完成问卷、主动跳过或系统降级后再调用 `hbloandeal/repay/pending/repayCheckSubmit` 获取最新试算结果并继续还款提交。

整体实现为对现有 `src/pages/tradeRecord/loanDetail/index.tsx` 的流程改造，新增提前结清问卷业务子模块，弹窗容器与蒙层统一使用 `@shuhecomp/mobile-plus` 的 `Dialog`，视觉与交互以 Figma 原始转录为准。

---

## 二、已发现的项目约定

### 2.1 路由与导航

- 项目使用 UmiJS v3 配置式路由，路由集中在 `src/routes.js`。
- 本需求不新增独立页面路由，问卷以借还详情页内弹窗形式承载。
- 提前结清流程入口位于 `src/pages/tradeRecord/loanDetail/index.tsx`，本次只改造该页面的提前结清提交链路。

### 2.2 网络调用模式

- 还款 / 借还详情相关接口集中在 `src/pages/tradeRecord/services/hbloandeal.ts`。
- 现有还款提交接口 `repaymentPendingCheckSubmit` 已封装为 POST 请求，内部使用 `@/utils/repaymentRequest`。
- 新增 `repayPreCheck`、问卷 fetch / submit / skip 接口应与同文件内 `hbloandealPrefix`、`request` 封装保持一致；`repayPreCheck` 入参与 `repayCheckSubmit` 一致，返回 void，前端只判断请求是否抛异常。

### 2.3 状态管理模式

- 借还详情页为既有 DVA 页面，页面入口通过 `connect` 注入 `loanDetailStore` 与 `dispatch`。
- 本次不新增 DVA model；问卷展示、问卷数据、提交锁和跳过锁放在页面级 Hook 中管理，当前题号、选项选择、已选答案等答题 UI 状态放在 `EarlySettlementSurvey` 组件内部管理。
- 页面入口只负责底部提前结清入口的预校验、问卷流程触发和问卷终态后继续调用既有还款提交逻辑；页面其他还款入口不进入预校验和问卷流程。

### 2.4 样式方案

- 项目使用 Less + CSS Modules。
- 新增样式文件必须使用 `@scale` 乘法模式，设计稿基准为 750px。
- 问卷视觉以 `docs/history/REQ-34783/figma-raw/index.tsx` 和多字数状态 `docs/history/REQ-34783/figma-raw/long-text.tsx` 为准，交互以 `docs/history/REQ-34783/figma-raw/interaction.tsx` 为准，不参考 PRD 解析出的样式。

### 2.5 类似功能参考

| 文件路径                                                                  | 可参考模式                                                                   |
| ------------------------------------------------------------------------- | ---------------------------------------------------------------------------- |
| `src/pages/tradeRecord/loanDetail/index.tsx`                              | 提前结清入口、`repayCheckSubmit` 调用、还款提交成功后的弹窗 / 跳转优先级处理 |
| `src/pages/tradeRecord/services/hbloandeal.ts`                            | 还款模块 service 封装、`hbloandealPrefix`、`repaymentRequest` 使用方式       |
| `src/pages/tradeRecord/services/type/repayCheckSubmitTypes.ts`            | 借还详情还款提交响应类型维护位置                                             |
| `src/components/ProtocolGuideModal/index.tsx`                             | `@shuhecomp/mobile-plus` `Dialog` 弹窗基础用法                               |
| `src/components/InsuranceAddOn/components/InsuranceAddOnModal/index.tsx`  | `Dialog` 底部弹窗、类名注入、动画配置参考                                    |
| `src/pages/repayment/cooperationRepay/components/CardListPopup/index.tsx` | `dialogAnimation="bottom-slide"`、`maskAnimation="fade"` 的底部弹窗实现      |
| `src/utils/flowTrack/constants.ts`、`src/utils/flowTrack/trackUtils.ts`   | 一代埋点事件类型与 `flowTrack` 参数注入方式                                  |

---

## 三、架构决策

### 3.1 方案对比

#### 方案 A（最小改动）

**核心思路**：在 `loanDetail/index.tsx` 内直接新增问卷弹窗状态、接口调用、题目切换与提交逻辑，仅拆出一个展示组件。

**适用场景**：排期极紧，只追求最小文件变更。

**改动范围**：

- 新增文件：约 4 个
- 修改文件：约 3 个

**优点**：改动面最小，接入链路短。

**缺点**：`loanDetail/index.tsx` 已承担较多业务分支，继续堆叠问卷流程会降低可读性；问卷提交、跳过、埋点、重新试算等逻辑难以单独测试和维护。

---

#### 方案 B（清晰架构）

**核心思路**：新增 `src/components/EarlySettlementSurvey` 展示子模块，并在组件内收纳通用 UI/交互 Hook，统一管理答题 UI 状态、题目导航、独立状态清理和每次打开可重入；借还详情页侧按 hooks / track 分层，只保留提前结清业务流程 Hook 和弹窗组件接入。

**适用场景**：问卷包含策略获取、多题状态、提交、提交失败弱依赖、跳过、重试算、埋点与降级路径，后续可能调整题型、字段或策略。

**改动范围**：

- 新增文件：约 14 个
- 修改文件：约 4 个

**优点**：职责清晰，问卷业务边界独立；弹窗展示、流程编排、接口、埋点各自可维护；后续接口字段补齐或交互微调影响范围可控。

**缺点**：文件数量较多，初次开发成本高于最小改动方案。

---

#### 方案 C（务实平衡）

**核心思路**：新增一个问卷弹窗组件和一个流程 Hook，类型、常量与埋点尽量合并在少量文件中，不建立完整子模块目录。

**适用场景**：功能复杂度中等，但短期不考虑复用和扩展。

**改动范围**：

- 新增文件：约 8 个
- 修改文件：约 4 个

**优点**：比方案 A 清晰，比方案 B 文件更少。

**缺点**：接口字段、埋点、题目状态与 UI 仍有一定耦合；后续扩展多题、异常终态、接口字段时仍可能二次拆分。

---

### 3.2 选定方案

**选定方案**：方案 B — 清晰架构

**选定理由**：用户已选定方案 B。问卷流程不是单纯弹窗展示，而是插入提前结清核心链路，包含策略决策、结构校验、主动跳过、提交失败弱依赖、提交后重新试算、系统降级、埋点区分等多个分支；采用清晰子模块可以避免继续扩大借还详情页入口文件复杂度，并方便接口契约确认后局部补齐。

---

## 四、模块 / 目录设计

### 4.1 涉及模块

| 模块名             | 路径                                           | 职责                                                          | 本次变更类型 |
| ------------------ | ---------------------------------------------- | ------------------------------------------------------------- | ------------ |
| 借还详情页         | `src/pages/tradeRecord/loanDetail/`            | 提前结清入口、还款提交链路、结果弹窗 / 跳转处理               | 修改         |
| 提前结清问卷子模块 | `src/components/EarlySettlementSurvey/`        | 问卷弹窗 UI、多题交互、提交与跳过事件承载                     | 新增         |
| 提前结清问卷 Hook  | `src/pages/tradeRecord/loanDetail/hooks/`      | 策略获取、结构校验、流程编排、提交锁、重新试算衔接            | 新增         |
| 借还详情服务层     | `src/pages/tradeRecord/services/hbloandeal.ts` | 新增 repayPreCheck 与问卷 fetch / submit / skip 接口封装      | 修改         |
| 借还详情类型层     | `src/pages/tradeRecord/services/type/`         | 新增问卷接口类型与还款提交衔接类型                            | 修改 / 新增  |
| 一代埋点工具       | `src/utils/flowTrack/`                         | 复用现有 `flowTrack` 上报问卷曝光、翻页、提交、跳过、失败事件 | 无结构变更   |

### 4.2 目录结构

```text
src/components/EarlySettlementSurvey/
├── index.tsx
├── index.less
├── types.ts
├── constants.ts
├── variables.less
├── hooks/
│   ├── useSurveyAnswerState.ts
│   ├── useSurveyNavigation.ts
│   └── useSurveyStateReset.ts
└── components/
    ├── SurveyHeader/
    │   ├── index.tsx
    │   └── index.less
    ├── SurveyQuestionCard/
    │   ├── index.tsx
    │   └── index.less
    └── SurveyFooter/
        ├── index.tsx
        └── index.less

src/pages/tradeRecord/loanDetail/
├── index.tsx
├── hooks/
│   ├── useEarlySettlementSurvey.ts
│   └── useEarlySettlementSurveySubmit.ts
└── track/
    └── settlementSurvey/
        ├── index.ts
        └── trackPoint.ts
```

### 4.3 共享层改动

```text
src/pages/tradeRecord/services/
├── hbloandeal.ts
└── type/
    ├── repayCheckSubmitTypes.ts
    └── earlySettlementSurveyTypes.ts
```

`EarlySettlementSurvey` 放在 `src/components` 下作为提前结清问卷业务组件，首期由借还详情提前结清流程消费；组件内部的答题状态、题目导航、状态清理等 UI/交互 Hook 下沉到组件目录，方便后续 `src/pages/repayment` 等模块在相同问卷形态下复用。

---

## 五、页面设计

### 5.1 页面：借还详情页提前结清流程

| 属性               | 值                                                                                                                                                                                                                                                                                                                             |
| ------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| **文件路径**       | `src/pages/tradeRecord/loanDetail/index.tsx`                                                                                                                                                                                                                                                                                   |
| **路由路径**       | 复用现有借还详情页路由                                                                                                                                                                                                                                                                                                         |
| **路由模式**       | 页面内弹窗                                                                                                                                                                                                                                                                                                                     |
| **Figma 节点链接** | 基础态：https://www.figma.com/design/fGU2VMLM41pjVVtm2JM0Ag/%E6%8F%90%E5%89%8D%E8%BF%98%E6%AC%BE-%E9%97%AE%E5%8D%B7%E5%BC%B9%E7%AA%97?node-id=2127-8107&m=dev；多字数态：https://www.figma.com/design/fGU2VMLM41pjVVtm2JM0Ag/%E6%8F%90%E5%89%8D%E8%BF%98%E6%AC%BE-%E9%97%AE%E5%8D%B7%E5%BC%B9%E7%AA%97?node-id=2175-1100&m=dev |
| **变更类型**       | 修改                                                                                                                                                                                                                                                                                                                           |

**职责**：在底部提前结清流程中接入问卷流程 Hook。页面负责构造还款参数、判断当前入口是否启用问卷，并把 `onContinueRepay` 回调交给 `useEarlySettlementSurvey`；预校验、问卷获取、降级、跳过和重新试算由 Hook 内聚处理。

**页面结构**：

```text
<LoanDetailPage>
├── <ExistingLoanDetailContent />
├── <ExistingRepayDialogs />
└── <EarlySettlementSurvey />
    ├── Dialog 蒙层与底部弹窗容器
    ├── SurveyHeader：跳过、标题、说明
    ├── SurveyQuestionCard：题目、进度、真实选项列表
    └── SurveyFooter：取消、下一题 / 提交问卷
```

**调用的服务端接口**：

| 接口名                        | 方法 | 路径                                        | 触发时机                                                                   |
| ----------------------------- | ---- | ------------------------------------------- | -------------------------------------------------------------------------- |
| `repaymentPendingPreCheck`    | POST | `hbloandeal/repay/pending/repayPreCheck`    | 底部“提前结清”点击后、获取问卷前                                           |
| `fetchEarlySettlementSurvey`  | POST | `/hbloandeal/survey/fetch`                  | `repayPreCheck` 未抛异常后                                                 |
| `submitEarlySettlementSurvey` | POST | `/hbloandeal/survey/submit`                 | 用户最后一题点击“提交问卷”时                                               |
| `skipEarlySettlementSurvey`   | POST | `/hbloandeal/survey/skip`                   | 用户点击右上角“跳过”时                                                     |
| `repaymentPendingCheckSubmit` | POST | `hbloandeal/repay/pending/repayCheckSubmit` | 问卷无需展示、问卷获取失败、问卷主动跳过后重新试算、用户提交问卷后重新试算 |

**依赖组件**：

| 组件名                  | 来源                     | 用途                         |
| ----------------------- | ------------------------ | ---------------------------- |
| `Dialog`                | `@shuhecomp/mobile-plus` | 弹窗蒙层与底部弹窗容器       |
| `EarlySettlementSurvey` | 本模块新增               | 问卷弹窗整体承载             |
| `Loading`               | `@shuhecomp/polyfill-js` | 问卷提交过程全屏 Loading     |
| `Toast`                 | `@shuhecomp/polyfill-js` | 未选择提示、重新试算失败提示 |

**状态定义**：

```ts
const [surveyVisible, setSurveyVisible] = useState(false);
const [surveyRenderData, setSurveyRenderData] =
  useState<IEarlySettlementSurvey | null>(null);
const submitLockRef = useRef(false);
const skipLockRef = useRef(false);
```

---

## 六、组件设计

### 6.1 组件：EarlySettlementSurvey

| 属性               | 值                                                                                                                                                                                                                                                                                                                             |
| ------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| **文件路径**       | `src/components/EarlySettlementSurvey/index.tsx`                                                                                                                                                                                                                                                                               |
| **组件层级**       | organism                                                                                                                                                                                                                                                                                                                       |
| **变更类型**       | 新增                                                                                                                                                                                                                                                                                                                           |
| **Figma 节点链接** | 基础态：https://www.figma.com/design/fGU2VMLM41pjVVtm2JM0Ag/%E6%8F%90%E5%89%8D%E8%BF%98%E6%AC%BE-%E9%97%AE%E5%8D%B7%E5%BC%B9%E7%AA%97?node-id=2127-8107&m=dev；多字数态：https://www.figma.com/design/fGU2VMLM41pjVVtm2JM0Ag/%E6%8F%90%E5%89%8D%E8%BF%98%E6%AC%BE-%E9%97%AE%E5%8D%B7%E5%BC%B9%E7%AA%97?node-id=2175-1100&m=dev |

**职责**：承载问卷底部弹窗，组合头部、题目卡片和底部按钮，通过组件内通用 Hook 处理选项选择、题目导航、答案缓存和状态清理，向外暴露取消、跳过、下一题、提交事件。组件内部保存当前题、已选答案等 UI 状态，并在每次 `visible` 从 false 变为 true 时调用独立清理方法按传入问卷数据重新初始化，确保重新打开时状态与首次打开一致。

**Props 定义**：

```ts
interface EarlySettlementSurveyProps {
  /** 是否展示问卷弹窗 */
  visible: boolean;
  /** 问卷数据 */
  survey: IEarlySettlementSurvey;
  /** 是否正在提交 */
  submitting: boolean;
  /** 点击取消 */
  onCancel: () => void;
  /** 点击跳过 */
  onSkip: (currentQuestionId?: string) => void;
  /** 点击下一题 */
  onNext: (params: IEarlySettlementSurveyPageTurnParams) => void;
  /** 点击提交问卷 */
  onSubmit: (answers: IEarlySettlementSurveyAnswer[]) => void;
}
```

**调用的服务端接口**：无，由页面 Hook 负责。

**使用示例**：

```tsx
{
  surveyRenderData && (
    <EarlySettlementSurvey
      visible={surveyVisible}
      survey={surveyRenderData}
      submitting={submitting}
      onCancel={handleCancelSurvey}
      onSkip={handleSkipSurvey}
      onNext={handleSurveyNext}
      onSubmit={handleSurveySubmit}
    />
  );
}
```

`surveyRenderData` 作为最近一次问卷内容缓存，不随 `visible=false` 立即清空，避免 `Dialog` 退场动画期间组件被卸载；该策略不依赖固定定时器或 `Dialog` 关闭回调。下次展示问卷前先覆盖 `surveyRenderData`，再设置 `surveyVisible=true`。

**Figma 状态规则**：

| 状态     | 参考节点    | 触发条件                           | 布局要求                                                                                               |
| -------- | ----------- | ---------------------------------- | ------------------------------------------------------------------------------------------------------ |
| 基础态   | `2127:8107` | 标题、说明、题目、选项均为常规长度 | 弹窗主体高度固定 607px；题目卡片最小高度 360px，选项单行展示，底部按钮位置与设计稿一致                 |
| 多字数态 | `2175:1100` | 标题、说明、题目或选项出现长文案   | 弹窗主体高度固定 607px；题目卡片最小高度 360px，标题和选项允许换行，卡片内容区域可滚动并展示右侧滚动条 |

**多字数状态细节**：

- 顶部标题最多按 Figma 宽度自然截断或换行，说明文案为空时不展示，非空长文案按容器宽度换行。
- 题目卡片保持白底、浅蓝边框、8px 圆角，最小高度 360px；长题目可换行，进度固定在右上角且不遮挡题目。
- 选项按接口返回的真实数量展示，长选项支持两行展示；超过两行时按样式截断，不撑破选项高度。
- 当题目与选项总高度超过卡片可视区域时，仅卡片内部滚动，底部按钮不随内容滚动。
- 右侧滚动条按 Figma 多字数态展示为 4px 宽、浅灰色、圆角样式；无溢出内容时不展示滚动条。
- 底部“取消”和“下一题 / 提交问卷”按钮尺寸、间距和位置保持与基础态一致，并继续适配底部安全区。

---

### 6.2 组件：SurveyHeader

| 属性               | 值                                                                                                                                                                                                                                                                                                                             |
| ------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| **文件路径**       | `src/components/EarlySettlementSurvey/components/SurveyHeader/index.tsx`                                                                                                                                                                                                                                                       |
| **组件层级**       | molecule                                                                                                                                                                                                                                                                                                                       |
| **变更类型**       | 新增                                                                                                                                                                                                                                                                                                                           |
| **Figma 节点链接** | 基础态：https://www.figma.com/design/fGU2VMLM41pjVVtm2JM0Ag/%E6%8F%90%E5%89%8D%E8%BF%98%E6%AC%BE-%E9%97%AE%E5%8D%B7%E5%BC%B9%E7%AA%97?node-id=2127-8107&m=dev；多字数态：https://www.figma.com/design/fGU2VMLM41pjVVtm2JM0Ag/%E6%8F%90%E5%89%8D%E8%BF%98%E6%AC%BE-%E9%97%AE%E5%8D%B7%E5%BC%B9%E7%AA%97?node-id=2175-1100&m=dev |

**职责**：展示右上角“跳过”、标题“提前结清确认”和说明“为了为您提供更好的服务，请完成以下问题”。标题和说明支持服务端配置覆盖，说明为空时不展示。

**Props 定义**：

```ts
interface SurveyHeaderProps {
  /** 问卷标题 */
  title: string;
  /** 问卷说明 */
  description?: string;
  /** 点击跳过 */
  onSkip: () => void;
}
```

**调用的服务端接口**：无。

---

### 6.3 组件：SurveyQuestionCard

| 属性               | 值                                                                                                                                                                                                                                                                                                                             |
| ------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| **文件路径**       | `src/components/EarlySettlementSurvey/components/SurveyQuestionCard/index.tsx`                                                                                                                                                                                                                                                 |
| **组件层级**       | molecule                                                                                                                                                                                                                                                                                                                       |
| **变更类型**       | 新增                                                                                                                                                                                                                                                                                                                           |
| **Figma 节点链接** | 基础态：https://www.figma.com/design/fGU2VMLM41pjVVtm2JM0Ag/%E6%8F%90%E5%89%8D%E8%BF%98%E6%AC%BE-%E9%97%AE%E5%8D%B7%E5%BC%B9%E7%AA%97?node-id=2127-8107&m=dev；多字数态：https://www.figma.com/design/fGU2VMLM41pjVVtm2JM0Ag/%E6%8F%90%E5%89%8D%E8%BF%98%E6%AC%BE-%E9%97%AE%E5%8D%B7%E5%BC%B9%E7%AA%97?node-id=2175-1100&m=dev |

**职责**：展示当前题目、进度和接口返回的真实选项列表；选中态由 `EarlySettlementSurvey` 内部状态传入。

**Props 定义**：

```ts
interface SurveyQuestionCardProps {
  /** 当前题目 */
  question: IEarlySettlementSurveyQuestion;
  /** 当前题号，从 1 开始 */
  current: number;
  /** 总题数 */
  total: number;
  /** 当前选中选项 ID */
  selectedOptionId?: string;
  /** 选择选项 */
  onSelectOption: (option: IEarlySettlementSurveyOption) => void;
}
```

**调用的服务端接口**：无。

---

### 6.4 组件：SurveyFooter

| 属性               | 值                                                                                                                                                                                                                                                                                                                             |
| ------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| **文件路径**       | `src/components/EarlySettlementSurvey/components/SurveyFooter/index.tsx`                                                                                                                                                                                                                                                       |
| **组件层级**       | molecule                                                                                                                                                                                                                                                                                                                       |
| **变更类型**       | 新增                                                                                                                                                                                                                                                                                                                           |
| **Figma 节点链接** | 基础态：https://www.figma.com/design/fGU2VMLM41pjVVtm2JM0Ag/%E6%8F%90%E5%89%8D%E8%BF%98%E6%AC%BE-%E9%97%AE%E5%8D%B7%E5%BC%B9%E7%AA%97?node-id=2127-8107&m=dev；多字数态：https://www.figma.com/design/fGU2VMLM41pjVVtm2JM0Ag/%E6%8F%90%E5%89%8D%E8%BF%98%E6%AC%BE-%E9%97%AE%E5%8D%B7%E5%BC%B9%E7%AA%97?node-id=2175-1100&m=dev |

**职责**：展示底部“取消”和主按钮。非最后一题主按钮为“下一题”，最后一题或单题为“提交问卷”；主按钮始终高亮可点击，未选择时点击提示。

**Props 定义**：

```ts
interface SurveyFooterProps {
  /** 当前题是否已选择 */
  selected: boolean;
  /** 是否为最后一题 */
  isLastQuestion: boolean;
  /** 是否正在提交 */
  submitting: boolean;
  /** 点击取消 */
  onCancel: () => void;
  /** 点击下一题 */
  onNext: () => void;
  /** 点击提交问卷 */
  onSubmit: () => void;
}
```

**调用的服务端接口**：无。

---

### 6.5 Hook：useSurveyAnswerState

| 属性               | 值                                                                   |
| ------------------ | -------------------------------------------------------------------- |
| **文件路径**       | `src/components/EarlySettlementSurvey/hooks/useSurveyAnswerState.ts` |
| **组件层级**       | component hook                                                       |
| **变更类型**       | 新增                                                                 |
| **Figma 节点链接** | 无                                                                   |

**职责**：作为 `EarlySettlementSurvey` 内部通用 UI Hook，管理当前题选中项、已选答案缓存、答案覆盖更新，并暴露答案清理方法供 `useSurveyStateReset` 调用。该 Hook 不决定清理时机，不调用接口、不做埋点、不感知提前结清业务。

**参数定义**：

```ts
interface UseSurveyAnswerStateParams {
  /** 是否展示问卷弹窗 */
  visible: boolean;
  /** 问卷数据 */
  survey: IEarlySettlementSurvey;
}
```

**调用的服务端接口**：无。

---

### 6.6 Hook：useSurveyNavigation

| 属性               | 值                                                                  |
| ------------------ | ------------------------------------------------------------------- |
| **文件路径**       | `src/components/EarlySettlementSurvey/hooks/useSurveyNavigation.ts` |
| **组件层级**       | component hook                                                      |
| **变更类型**       | 新增                                                                |
| **Figma 节点链接** | 无                                                                  |

**职责**：作为 `EarlySettlementSurvey` 内部通用交互 Hook，管理当前题索引、是否最后一题、下一题跳转、当前题与下一题信息组装，并配合 `useSurveyAnswerState` 生成 `onNext` 所需的翻页参数。该 Hook 只处理前进式问卷导航，不处理业务提交流程。

**参数定义**：

```ts
interface UseSurveyNavigationParams {
  /** 是否展示问卷弹窗 */
  visible: boolean;
  /** 问卷数据 */
  survey: IEarlySettlementSurvey;
}
```

**调用的服务端接口**：无。

---

### 6.7 Hook：useSurveyStateReset

| 属性               | 值                                                                  |
| ------------------ | ------------------------------------------------------------------- |
| **文件路径**       | `src/components/EarlySettlementSurvey/hooks/useSurveyStateReset.ts` |
| **组件层级**       | component hook                                                      |
| **变更类型**       | 新增                                                                |
| **Figma 节点链接** | 无                                                                  |

**职责**：作为 `EarlySettlementSurvey` 内部通用状态清理 Hook，统一封装问卷 UI 状态初始化、重新打开重置和手动清理入口。默认在 `visible` 从 false 变为 true 时调用 `resetSurveyState`，也向组件内部暴露同一清理方法，方便后续在 Dialog 动画回调、父组件 ref 或其他时机调整清理策略。

**参数定义**：

```ts
interface UseSurveyStateResetParams {
  /** 是否展示问卷弹窗 */
  visible: boolean;
  /** 问卷唯一标识 */
  surveyId: string;
  /** 重置当前题索引 */
  resetNavigation: () => void;
  /** 重置答案与选中态 */
  resetAnswers: () => void;
}

interface UseSurveyStateResetResult {
  /** 手动重置问卷 UI 状态 */
  resetSurveyState: () => void;
}
```

**清理时机**：首期只在重新打开前重置状态，不在关闭瞬间清空状态，不使用固定定时器，也不强依赖 `Dialog` 动画结束回调；如果后续组件库提供稳定动画生命周期，可只调整此 Hook 的调用时机，不改动业务 Hook 与页面接入。

**调用的服务端接口**：无。

---

### 6.8 Hook：useEarlySettlementSurvey

| 属性               | 值                                                                   |
| ------------------ | -------------------------------------------------------------------- |
| **文件路径**       | `src/pages/tradeRecord/loanDetail/hooks/useEarlySettlementSurvey.ts` |
| **组件层级**       | organism                                                             |
| **变更类型**       | 新增                                                                 |
| **Figma 节点链接** | 无                                                                   |

**职责**：封装提前结清问卷流程编排。先调用 `repaymentPendingPreCheck` 做还款预校验；预校验通过后获取问卷策略、校验结构并展示弹窗；问卷获取失败、策略不展示或结构非法时直接调用 `repaymentPendingCheckSubmit` 继续主流程；同时处理取消、跳过、翻页埋点与流程继续回调。当前题、已选答案等可重入 UI 状态由 `EarlySettlementSurvey` 组件内部通用 Hook 管理。

**参数定义**：

```ts
interface UseEarlySettlementSurveyParams {
  /** 订单号 */
  orderNo: string;
  /** 页面埋点方法 */
  track: (params: Record<string, unknown>) => void;
}

interface IOpenEarlySettlementSurveyParams {
  /** 还款流程 ID */
  flowId: string;
  /** 还款试算参数 */
  repayParams: IRepayCheckSubmitParams;
  /** 继续现有还款提交成功后续流程 */
  onContinueRepay: (result: IRepayCheckSubmitResponse) => void;
}
```

**调用的服务端接口**：

| 接口名                        | 方法 | 路径                                         | 触发时机                                           |
| ----------------------------- | ---- | -------------------------------------------- | -------------------------------------------------- |
| `repaymentPendingPreCheck`    | POST | `/hbloandeal/repay/pending/repayPreCheck`    | 页面触发提前结清问卷流程后                         |
| `fetchEarlySettlementSurvey`  | POST | `/hbloandeal/survey/fetch`                   | `repayPreCheck` 未抛异常后                         |
| `skipEarlySettlementSurvey`   | POST | `/hbloandeal/survey/skip`                    | 用户点击“跳过”后                                   |
| `repaymentPendingCheckSubmit` | POST | `/hbloandeal/repay/pending/repayCheckSubmit` | 问卷获取失败、策略不展示、问卷结构非法或用户跳过后 |

---

### 6.9 Hook：useEarlySettlementSurveySubmit

| 属性               | 值                                                                         |
| ------------------ | -------------------------------------------------------------------------- |
| **文件路径**       | `src/pages/tradeRecord/loanDetail/hooks/useEarlySettlementSurveySubmit.ts` |
| **组件层级**       | organism                                                                   |
| **变更类型**       | 新增                                                                       |
| **Figma 节点链接** | 无                                                                         |

**职责**：封装问卷答案提交、全屏 Loading、提交失败埋点、提交锁、提交后重新试算和继续还款提交；问卷提交接口失败时不展示 Toast、不阻断后续重新试算。

**参数定义**：

```ts
interface UseEarlySettlementSurveySubmitParams {
  /** 还款流程 ID */
  flowId: string;
  /** 问卷 ID */
  surveyId?: string;
  /** 还款试算参数 */
  repayParams?: Record<string, unknown>;
  /** 问卷提交埋点 */
  onSubmitTrack: (answers: IEarlySettlementSurveyAnswer[]) => void;
  /** 问卷提交失败埋点 */
  onSubmitFailTrack: (error: unknown) => void;
  /** 重新试算失败埋点 */
  onRetrialFailTrack: (error: unknown) => void;
  /** 提交完成后关闭问卷 */
  onCloseSurvey: () => void;
  /** 继续现有还款提交成功后续流程 */
  onContinueRepay: (result: IRepayCheckSubmitResponse) => void;
}
```

**调用的服务端接口**：

| 接口名                        | 方法 | 路径                        | 触发时机                 |
| ----------------------------- | ---- | --------------------------- | ------------------------ |
| `submitEarlySettlementSurvey` | POST | `/hbloandeal/survey/submit` | 最后一题点击“提交问卷”后 |

---

## 七、接口定义

接口契约已按服务端通用问卷设计切换为 Wiki 版：问卷获取 `/hbloandeal/survey/fetch`、问卷提交 `/hbloandeal/survey/submit`、主动跳过记录 `/hbloandeal/survey/skip`。三个接口统一 POST，使用 `scene=SETTLEMENT` 与前端生成的 `bizId` 串联流程；fetch 仅额外传 `bizParams.orderNo`，submit 的 `answers` 只传 `questionId` 和 `optionId`，题面与选项文案由服务端基于 fetch 缓存回填。还款预校验接口为 `/hbloandeal/repay/pending/repayPreCheck`，入参与 `repayCheckSubmit` 一致，返回为 void，前端只以请求是否抛异常判断是否通过。

---

## 八、变更影响与兼容性分析

### 8.1 影响范围

| 影响项               | 影响范围                                                   | 风险等级 | 说明                                                                                               |
| -------------------- | ---------------------------------------------------------- | -------- | -------------------------------------------------------------------------------------------------- |
| 提前结清主流程       | `src/pages/tradeRecord/loanDetail/index.tsx`               | 中       | 底部提前结清先执行预校验，预校验通过后进入问卷策略判断，需确保预校验失败和问卷降级路径不误触主流程 |
| 问卷弹窗 UI          | `src/components/EarlySettlementSurvey/`                    | 低       | 新增业务组件，仅由借还详情提前结清流程引用，不影响其他页面                                         |
| 服务层接口           | `src/pages/tradeRecord/services/hbloandeal.ts`             | 中       | 新增 `repayPreCheck` 与问卷接口封装，预校验只看请求是否抛异常                                      |
| 埋点                 | `src/pages/tradeRecord/loanDetail/track/settlementSurvey/` | 低       | 复用一代埋点工具，新增事件不改变已有埋点                                                           |
| 现有还款提交结果处理 | `repayCheckCallback` 相关逻辑                              | 中       | 需保留 `amcPopupInfo`、`popInfo`、`confirmInfoV2`、`handleRepayDataStore` 的原有优先级             |

### 8.2 兼容性

| 维度     | 分析结论                                                                                                                                         |
| -------- | ------------------------------------------------------------------------------------------------------------------------------------------------ |
| 目标机型 | 移动端 H5，覆盖 iOS / Android WebView、微信、手机浏览器                                                                                          |
| 屏幕适配 | 375px 视觉稿转 750px 设计基准，Less 使用 `@scale` 乘法模式                                                                                       |
| 深色模式 | 不单独适配，按现有页面与设计稿固定色值实现                                                                                                       |
| 国际化   | 不涉及                                                                                                                                           |
| 返回行为 | 点击蒙层不关闭；底部取消关闭弹窗返回父页；跳过需先记录跳过行为再重新调用 `repaymentPendingCheckSubmit`，成功后关闭弹窗并继续流程，失败时保留弹窗 |

### 8.3 回滚方案

若发布后问卷接口或流程异常，可通过服务端策略返回不展示问卷，让前端走系统降级路径并继续原提前结清流程；如前端代码需回滚，仅回滚问卷接入相关文件与 `loanDetail/index.tsx` 的问卷插入逻辑。

---

## 九、实现映射（文件变更清单）

| 操作 | 文件路径                                                                        | 变更描述                                                                                       |
| ---- | ------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------- |
| 修改 | `src/pages/tradeRecord/loanDetail/index.tsx`                                    | 底部提前结清先调用 `repayPreCheck`，通过后接入问卷策略判断，问卷终态后再保留现有后续处理优先级 |
| 新增 | `src/components/EarlySettlementSurvey/index.tsx`                                | 新增问卷弹窗容器组件，使用 `@shuhecomp/mobile-plus` `Dialog`                                   |
| 新增 | `src/components/EarlySettlementSurvey/index.less`                               | 实现问卷弹窗整体样式，对齐 Figma 视觉稿                                                        |
| 新增 | `src/components/EarlySettlementSurvey/types.ts`                                 | 定义问卷组件 Props 与本地展示类型                                                              |
| 新增 | `src/components/EarlySettlementSurvey/constants.ts`                             | 定义默认文案和未选择答案提示等常量                                                             |
| 新增 | `src/components/EarlySettlementSurvey/variables.less`                           | 提供问卷组件样式使用的 `@scale` 变量                                                           |
| 新增 | `src/components/EarlySettlementSurvey/hooks/useSurveyAnswerState.ts`            | 封装问卷组件内部选中项、答案缓存和答案清理方法                                                 |
| 新增 | `src/components/EarlySettlementSurvey/hooks/useSurveyNavigation.ts`             | 封装问卷组件内部题目索引、前进导航和翻页参数组装逻辑                                           |
| 新增 | `src/components/EarlySettlementSurvey/hooks/useSurveyStateReset.ts`             | 封装重新打开重置与可外移的状态清理入口                                                         |
| 新增 | `src/components/EarlySettlementSurvey/components/SurveyHeader/index.tsx`        | 实现标题、说明、跳过区域                                                                       |
| 新增 | `src/components/EarlySettlementSurvey/components/SurveyHeader/index.less`       | 实现头部区域样式                                                                               |
| 新增 | `src/components/EarlySettlementSurvey/components/SurveyQuestionCard/index.tsx`  | 实现题目、进度、真实选项列表                                                                   |
| 新增 | `src/components/EarlySettlementSurvey/components/SurveyQuestionCard/index.less` | 实现题目卡片与选项样式                                                                         |
| 新增 | `src/components/EarlySettlementSurvey/components/SurveyFooter/index.tsx`        | 实现取消、下一题、提交问卷按钮                                                                 |
| 新增 | `src/components/EarlySettlementSurvey/components/SurveyFooter/index.less`       | 实现底部按钮样式与安全区适配                                                                   |
| 新增 | `src/pages/tradeRecord/loanDetail/hooks/useEarlySettlementSurvey.ts`            | 封装问卷获取、展示判断、翻页、跳过、取消流程                                                   |
| 新增 | `src/pages/tradeRecord/loanDetail/hooks/useEarlySettlementSurveySubmit.ts`      | 封装问卷提交、Loading、提交失败弱依赖、重新试算衔接                                            |
| 新增 | `src/pages/tradeRecord/loanDetail/track/settlementSurvey/index.ts`              | 导出问卷一代埋点方法                                                                           |
| 新增 | `src/pages/tradeRecord/loanDetail/track/settlementSurvey/trackPoint.ts`         | 定义问卷埋点事件常量                                                                           |
| 修改 | `src/pages/tradeRecord/services/hbloandeal.ts`                                  | 新增 `repayPreCheck` 与问卷 fetch / submit / skip service 方法                                 |
| 新增 | `src/pages/tradeRecord/services/type/earlySettlementSurveyTypes.ts`             | 定义问卷接口请求与响应类型                                                                     |
| 修改 | `src/pages/tradeRecord/services/type/repayCheckSubmitTypes.ts`                  | 如需补充复用的还款提交参数或响应类型，则在此维护                                               |

> **注意**：以下文件本次明确不做改动：`src/routes.js`、全局 `src/components/Dialog/`、其他还款页面、最终确认页。

---

## 十、数据流

### 10.1 完整数据流

```text
用户点击“提前结清”
  │
  ▼
loanDetail/index.tsx
  │  构建提前结清还款参数
  ▼
repaymentPendingPreCheck
  │
  ▼
hbloandeal/repay/pending/repayPreCheck 未抛异常
  │
  ├─→ 预校验失败
  │      └─→ Toast 提示并停止后续流程
  │
  └─→ 进入 useEarlySettlementSurvey
         │
         ├─→ fetchEarlySettlementSurvey
         │      ├─→ 不展示 / 异常 / 超时 / 结构非法
         │      │      ├─→ settle_survey_skip
         │      │      ├─→ repaymentPendingCheckSubmit
         │      │      └─→ 试算成功后 onContinueRepay 进入现有还款提交后续流程
         │      └─→ 展示问卷
         │             ├─→ settle_survey_show
         │             └─→ EarlySettlementSurvey
         │
         ├─→ 用户点击“跳过”
         │      ├─→ skipEarlySettlementSurvey，失败不阻断
         │      ├─→ settle_survey_user_skip / settle_survey_skip_fail
         │      ├─→ repaymentPendingCheckSubmit 重新试算
         │      └─→ 重新试算成功后 onContinueRepay 进入现有还款提交后续流程
         │
         └─→ 用户完成全部题目并点击“提交问卷”
                ├─→ Loading.show
                ├─→ submitEarlySettlementSurvey
                │      ├─→ 失败：settle_survey_submit_fail，不展示 Toast，不阻断后续流程
                │      └─→ 成功或失败后均继续 repaymentPendingCheckSubmit 重新试算
                ├─→ 重新试算失败：复用现有试算失败提示 + settle_survey_retrial_fail
                └─→ 重新试算成功：onContinueRepay 进入现有还款提交后续流程
```

### 10.2 关键交互逻辑说明

#### 10.2.1 问卷展示判断

底部提前结清预校验通过后才触发问卷获取。若策略返回不展示、接口异常、超时、问卷无题目、题目无有效选项或结构非法，均不展示弹窗，记录系统降级跳过埋点后调用 `repaymentPendingCheckSubmit` 继续现有还款提交后续流程。

#### 10.2.2 弹窗展示与关闭

弹窗使用 `@shuhecomp/mobile-plus` `Dialog`，`dialogAnimation` 使用底部滑出效果，蒙层点击不关闭。底部“取消”只将 `surveyVisible` 置为 false，不立即清空 `surveyRenderData` 或卸载 `EarlySettlementSurvey`，保证 `Dialog` 能完整执行退场动画；动画保障不依赖固定定时器，也不要求等待关闭动画回调。取消不保存当前填写进度；跳过需先记录主动跳过行为并重新调用 `repaymentPendingCheckSubmit`，重新试算成功后关闭弹窗并继续提前还款后续流程，失败时保留弹窗允许再次跳过或改为提交问卷。

#### 10.2.3 答题与翻页

每次仅展示一道题，每题单选。当前题未选择时不可进入下一题，点击主按钮时提示用户先选择；已选择后点击“下一题”进入下一题并记录翻页埋点。切换题目时中部内容区 `scrollTop` 重置为 0，并在下一帧重新计算滚动条：下一题不可滚动时隐藏滚动条，下一题仍可滚动时滑块从顶部展示；滑块最大位移扣除题目卡片 `margin-bottom`，避免滑块进入卡片底部留白区。流程只支持向前，不提供上一题。

#### 10.2.4 提交问卷

最后一题或单题已选择后，主按钮文案为“提交问卷”。点击后进入全屏 Loading，提交全部答案；提交接口失败时仅上报 `settle_survey_submit_fail`，不展示 Toast、不要求用户重试，并继续调用 `repaymentPendingCheckSubmit` 获取最新试算结果；重新试算成功后关闭问卷并继续主流程，重新试算失败时保留弹窗并展示失败提示。

#### 10.2.5 主动跳过

主动跳过调用 skip 接口记录行为，记录失败用户无感。前端把跳过记录视为弱依赖，含用户点击触发的首次调用最多静默尝试 3 次，最终仍失败时只上报 `settle_survey_skip_fail`，不展示 Toast；但重新试算必须等待跳过记录尝试全部结束后再发起，避免 skip 写入与后续试算并发。跳过处理中使用全局 Loading 封住用户操作，随后重新调用 `repaymentPendingCheckSubmit` 获取最新试算结果，再继续还款提交后续流程。主动跳过埋点需与系统降级跳过、中途关闭区分。

---

## 十一、实现步骤

### 阶段一：类型与服务层

- [ ] 新增 `earlySettlementSurveyTypes.ts`，定义问卷、题目、选项、答案、接口请求与响应类型
- [ ] 在 `hbloandeal.ts` 新增 `repayPreCheck` 与问卷 fetch / submit / skip service 方法
- [ ] 按 Wiki 版接口契约维护请求字段；`repayPreCheck` 只以请求是否抛异常作为通过判断
- [ ] 提交问卷后的重新试算明确为重新调用 `hbloandeal/repay/pending/repayCheckSubmit`，且问卷提交接口失败不阻断该调用

### 阶段二：问卷 UI 组件

- [ ] 新增 `EarlySettlementSurvey` 组件并接入 `Dialog`
- [ ] 在 `EarlySettlementSurvey/hooks/` 中新增通用 UI/交互 Hook，管理当前题、已选答案、选中态、前进导航和独立状态清理
- [ ] 实现 `useSurveyStateReset`，将重新打开重置与手动清理入口独立封装，避免关闭瞬间卸载或固定定时器清理
- [ ] 在 `EarlySettlementSurvey` 内部保证每次重新打开时调用独立清理方法重置为初始状态
- [ ] 实现 `SurveyHeader`，包含“跳过”、标题、说明，并支持长标题 / 长说明展示
- [ ] 实现 `SurveyQuestionCard`，包含题目、进度、真实选项列表，并支持多字数状态下题目、选项换行与卡片内部滚动
- [ ] 实现 `SurveyFooter`，包含“取消”和“下一题 / 提交问卷”
- [ ] 按最终验收口径固定弹窗高度 607px、题目卡片最小高度 360px，并对齐顶部装饰图、卡片、滚动条、按钮和选中态

### 阶段三：问卷流程 Hook

- [ ] 实现 `useEarlySettlementSurvey`，处理获取、展示判断、降级、取消、跳过、翻页
- [ ] 实现 `useEarlySettlementSurveySubmit`，处理提交锁、Loading、提交失败埋点、重新试算和继续主流程
- [ ] 确保重复点击“下一题”“提交问卷”“跳过”不会产生重复终态行为
- [ ] 确保页面退出或弹窗关闭不保存中途选择进度

### 阶段四：借还详情页接入

- [ ] 在 `loanDetail/index.tsx` 引入问卷 Hook 和弹窗组件
- [ ] 在底部“提前结清”点击后先调用 `repayPreCheck`，通过后插入问卷策略判断
- [ ] 问卷提交、主动跳过、策略不展示或获取失败后调用 `repayCheckSubmit`，保留 `amcPopupInfo`、`showDialog && popInfo`、`confirmInfoV2`、`handleRepayDataStore` 的现有优先级
- [ ] 不修改最终确认页和现有还款提交接口语义

### 阶段五：埋点实现

- [ ] 新增问卷一代埋点事件常量
- [ ] 接入 `settle_survey_show`
- [ ] 接入 `settle_survey_page_turn`
- [ ] 接入 `settle_survey_submit`
- [ ] 接入 `settle_survey_user_skip`
- [ ] 接入 `settle_survey_skip`
- [ ] 接入 `settle_survey_submit_fail`
- [ ] 接入 `settle_survey_retrial_fail`
- [ ] 接入 `settle_survey_skip_fail`

### 阶段六：联调、自测与收尾

- [ ] 与后端对齐 `repayPreCheck`、问卷 fetch / submit / skip 契约，更新接口定义章节
- [ ] 自测预校验失败、不展示问卷、系统降级、正常答题提交、提交失败不阻塞、主动跳过、取消返回
- [ ] 自测单题、多题、2 到 7 个选项、非法问卷结构、超长题目和选项文案
- [ ] 移动端验证弹窗蒙层、底部安全区、小屏样式、返回行为
- [ ] 运行项目既有 lint / build 校验

---

## 十二、关键细节

### 12.1 错误处理

| 场景                     | 处理方式                                                                                                        |
| ------------------------ | --------------------------------------------------------------------------------------------------------------- |
| 提前结清预校验失败       | Toast 提示用户，不获取问卷，不调用 `repaymentPendingCheckSubmit`                                                |
| 问卷获取失败 / 超时      | 不展示问卷，记录 `settle_survey_skip`，调用 `repaymentPendingCheckSubmit` 继续主流程                            |
| 策略返回不展示           | 不展示问卷，调用 `repaymentPendingCheckSubmit` 继续主流程                                                       |
| 问卷结构非法             | 不展示问卷，记录系统降级跳过，调用 `repaymentPendingCheckSubmit` 继续主流程                                     |
| 未选择选项点击主按钮     | 停留当前题，Toast 提示用户先选择                                                                                |
| 问卷提交失败             | 记录 `settle_survey_submit_fail`，不展示 Toast，继续调用 `repaymentPendingCheckSubmit`                          |
| 问卷多次提交失败         | 每次失败均记录失败埋点并继续重新试算，不阻断主流程                                                              |
| 主动跳过记录失败         | 含首次调用最多静默尝试 3 次，最终失败记录 `settle_survey_skip_fail`，不展示 Toast，尝试全部结束后才发起重新试算 |
| 提交或跳过后重新试算失败 | Toast 提示失败，保留弹窗可重试或改为继续提交问卷                                                                |
| 用户取消 / 页面退出      | 不保存当前填写进度，不记录主动跳过                                                                              |

### 12.2 状态管理

问卷状态使用 React Hooks 管理，不新增 DVA model。`surveyVisible` 控制弹窗显隐动画，`surveyRenderData` 保存最近一次可渲染问卷结构，关闭弹窗时不立即清空，避免退场动画被卸载打断；该缓存不依赖固定定时器或关闭动画回调清理，下一次展示前先覆盖 `surveyRenderData`，再设置 `surveyVisible=true`。`currentQuestionIndex`、`answers`、当前题选中项等答题 UI 状态放在 `EarlySettlementSurvey` 组件内部，由 `useSurveyAnswerState`、`useSurveyNavigation` 管理，并通过 `useSurveyStateReset` 暴露统一的 `resetSurveyState` 清理入口。首期仅在 `visible` 每次从 false 变为 true 时重置为初始状态，保证组件可重入；后续如需改为动画结束后清理、父组件主动清理或其他时机，只调整 `useSurveyStateReset` 的调用点。`submitLockRef` 与 `skipLockRef` 防止重复终态提交。

### 12.3 性能考虑

| 项目       | 措施                                                                                                                                                                        |
| ---------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 弹窗动画   | 关闭时只切换 `visible=false`，保留 `surveyRenderData` 和组件挂载，避免退场动画被卸载打断，不依赖固定定时器或关闭动画回调                                                    |
| 状态清理   | 答题 UI 状态在下次 `visible=false -> true` 时通过 `resetSurveyState` 重置，不依赖关闭瞬间卸载，后续可集中调整清理时机                                                       |
| 多字数滚动 | 长文案仅在题目卡片内部滚动，弹窗头部和底部按钮保持固定；切题时重置滚动位置并按下一题内容决定滚动条显示，滑块底部不进入题目卡片 `margin-bottom` 留白，避免整屏滚动影响操作区 |
| 选项渲染   | 按接口返回的真实选项数量渲染，长选项最多两行展示，当前 mock 覆盖 2 到 7 个选项                                                                                              |
| 防重复提交 | 提交和跳过使用 ref 锁，Loading 期间禁止重复提交                                                                                                                             |
| 重渲染控制 | 事件处理使用 `useMemoizedFn` 保持稳定引用                                                                                                                                   |

### 12.4 安全考虑

| 项目     | 措施                                                 |
| -------- | ---------------------------------------------------- |
| 用户输入 | 仅单选服务端下发选项，不提供自由文本输入             |
| 接口参数 | 仅提交题目和选项标识，不在日志中打印完整业务敏感信息 |
| XSS 风险 | 题目和选项按普通文本渲染，不使用 HTML 注入           |
| 鉴权     | 复用统一 `repaymentRequest` 与现有登录态链路         |

### 12.5 测试要点

| 测试类型  | 测试点                                                                                                                                                    |
| --------- | --------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 预校验    | 底部提前结清先调用 `repayPreCheck`，失败时提示用户且不获取问卷、不调用 `repayCheckSubmit`                                                                 |
| 功能测试  | 正常展示问卷、逐题选择、最后一题提交、提交后重新试算并继续主流程                                                                                          |
| 跳过路径  | 点击右上角“跳过”后记录跳过并重新试算，重算成功后继续主流程，重算失败保留弹窗并提示                                                                        |
| 取消路径  | 点击底部“取消”关闭弹窗返回父级页面，不保存进度                                                                                                            |
| 降级路径  | 获取失败、超时、结构非法、不展示策略均不阻断提前结清，并继续调用 `repayCheckSubmit`                                                                       |
| 提交失败  | 问卷提交接口失败不展示 Toast，记录失败埋点后继续重新试算，成功后进入原主流程                                                                              |
| 状态重入  | 选择选项后取消、跳过或关闭，再次打开同一份或新问卷时当前题、选中态、答案缓存均恢复初始状态                                                                |
| 边界测试  | 单题、多题、2 到 7 个选项、题目或选项超长、无题目、无选项                                                                                                 |
| 多字数 UI | 校验弹窗高度固定 607px、题目卡片最小高度 360px、长标题 / 长说明换行、选项两行展示、超过两行截断、卡片内部滚动、4px 滚动条，以及切题后滚动条隐藏或回到顶部 |
| UI 测试   | 375px 视觉稿对齐、小屏适配、底部安全区、蒙层点击不关闭、Dialog 退场动画不被卸载打断                                                                       |
| 回归测试  | 现有 `amcPopupInfo`、`popInfo`、`confirmInfoV2`、还款提交成功跳转不受影响                                                                                 |

### 12.6 埋点

**埋点版本**：1 代（来源：req-analysis.md）

| 事件         | 埋点 Key                     | 触发时机                           | 附带参数                                                                                                  |
| ------------ | ---------------------------- | ---------------------------------- | --------------------------------------------------------------------------------------------------------- |
| 问卷曝光     | `settle_survey_show`         | 问卷弹窗实际展示                   | `flowId, surveyId, questionCount, isshow`                                                                 |
| 翻页         | `settle_survey_page_turn`    | 用户点击“下一题”进入下一题         | `flowId, surveyId, fromQuestionId, toQuestionId, selectedOptionId, question_title, selected_option_label` |
| 提交         | `settle_survey_submit`       | 用户点击“提交问卷”                 | `flowId, surveyId, answers`                                                                               |
| 主动跳过     | `settle_survey_user_skip`    | 用户点击右上角“跳过”               | `flowId, surveyId, currentQuestionId`                                                                     |
| 系统降级跳过 | `settle_survey_skip`         | 策略异常、超时、结构非法等系统跳过 | `flowId, skipReason`                                                                                      |
| 提交失败     | `settle_survey_submit_fail`  | 问卷答案提交失败                   | `flowId, surveyId, errorCode, errorMsg`                                                                   |
| 重新试算失败 | `settle_survey_retrial_fail` | 提交问卷或主动跳过后重新试算失败   | `flowId, errorCode, errorMsg`                                                                             |
| 跳过记录失败 | `settle_survey_skip_fail`    | 主动跳过写入失败                   | `flowId, surveyId, errorCode, errorMsg`                                                                   |

---

## 十三、需用户确认的问题

| #   | 问题类别 | 问题描述                                                                                          | 确认状态 | 确认结果                                                                                                           |
| --- | -------- | ------------------------------------------------------------------------------------------------- | -------- | ------------------------------------------------------------------------------------------------------------------ |
| 1   | 集成点   | `repayPreCheck`、问卷获取、提交、跳过四个新增接口的请求方式、字段、响应结构和错误码来源如何推进？ | 已确认   | 问卷接口已切到 Wiki 版；`repayPreCheck` 入参与 `repayCheckSubmit` 一致，返回 void，请求未抛异常即通过              |
| 2   | 错误处理 | 问卷多次提交失败后的终态处理按哪种方式设计？                                                      | 已确认   | 提交失败为弱依赖，仅记录 `settle_survey_submit_fail`，不展示 Toast、不阻断后续 `repaymentPendingCheckSubmit`       |
| 3   | 流程边界 | 提交问卷后的“重新试算”具体如何实现？                                                              | 已确认   | 直接调用服务层 `repaymentPendingCheckSubmit(repayParams)`，不复用 DVA 调用链路；问卷提交接口成功或失败均进入该步骤 |

---

## 附录

### A. 参考资料

- 需求分析文档：`docs/history/REQ-34783/req-analysis.md`
- Figma 基础态视觉转录：`docs/history/REQ-34783/figma-raw/index.tsx`
- Figma 多字数态视觉转录：`docs/history/REQ-34783/figma-raw/long-text.tsx`
- Figma 交互转录：`docs/history/REQ-34783/figma-raw/interaction.tsx`
- Figma 基础态视觉稿：https://www.figma.com/design/fGU2VMLM41pjVVtm2JM0Ag/%E6%8F%90%E5%89%8D%E8%BF%98%E6%AC%BE-%E9%97%AE%E5%8D%B7%E5%BC%B9%E7%AA%97?node-id=2127-8107&m=dev
- Figma 多字数态视觉稿：https://www.figma.com/design/fGU2VMLM41pjVVtm2JM0Ag/%E6%8F%90%E5%89%8D%E8%BF%98%E6%AC%BE-%E9%97%AE%E5%8D%B7%E5%BC%B9%E7%AA%97?node-id=2175-1100&m=dev
- Figma 交互规则：https://www.figma.com/design/fGU2VMLM41pjVVtm2JM0Ag/%E6%8F%90%E5%89%8D%E8%BF%98%E6%AC%BE-%E9%97%AE%E5%8D%B7%E5%BC%B9%E7%AA%97?node-id=2036-649&m=dev

### B. 术语说明

| 术语         | 含义                                                                                                                        |
| ------------ | --------------------------------------------------------------------------------------------------------------------------- |
| 还款预校验   | 用户点击底部提前结清后，前端先调用 `hbloandeal/repay/pending/repayPreCheck`；请求未抛异常即通过                             |
| 系统降级跳过 | 因策略不展示、接口异常、超时或问卷结构非法导致前端不展示问卷并继续主流程                                                    |
| 主动跳过     | 用户在问卷弹窗中点击右上角“跳过”                                                                                            |
| 重新试算     | 用户提交问卷或主动跳过后，前端重新调用 `hbloandeal/repay/pending/repayCheckSubmit` 获取最新提前结清试算结果，再继续还款提交 |
