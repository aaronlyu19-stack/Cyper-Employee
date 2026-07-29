/**
 * 页面元素选择器配置
 *
 * 说明：
 * 1. 优先使用 data-testid 属性
 * 2. 格式统一：[data-testid="xxx"]
 * 3. 避免使用易变的选择器（索引、复杂层级）
 * 4. 每次需求在对应 ===REQ-XXXXX=== 注释块内追加
 */
export const SELECTORS = {
  // ========== REQ-34783 提前结清问卷流程 ==========
  /** 借还详情页底部按钮 */
  LOAN_DETAIL_BOTTOM_BUTTON: '[data-testid="loan-detail-bottom-button"]',
  /** 借还详情页中部还款按钮 */
  LOAN_DETAIL_MIDDLE_REPAY_BUTTON:
    '[data-testid="loan-detail-middle-repay-button"]',
  /** 提前结清问卷弹窗 */
  EARLY_SETTLEMENT_SURVEY: '[data-testid="early-settlement-survey"]',
  /** 问卷题目卡片 */
  EARLY_SETTLEMENT_SURVEY_QUESTION_CARD:
    '[data-testid="early-settlement-survey-question-card"]',
  /** 问卷题目滚动区域 */
  EARLY_SETTLEMENT_SURVEY_CARD_WRAPPER:
    '[data-testid="early-settlement-survey-card-wrapper"]',
  /** 问卷滚动条 */
  EARLY_SETTLEMENT_SURVEY_SCROLL_INDICATOR:
    '[data-testid="early-settlement-survey-scroll-indicator"]',
  /** 问卷滚动条滑块 */
  EARLY_SETTLEMENT_SURVEY_SCROLL_THUMB:
    '[data-testid="early-settlement-survey-scroll-thumb"]',
  /** 问卷题目标题 */
  EARLY_SETTLEMENT_SURVEY_QUESTION_TITLE:
    '[data-testid="early-settlement-survey-question-title"]',
  /** 问卷选项 */
  EARLY_SETTLEMENT_SURVEY_OPTION:
    '[data-testid="early-settlement-survey-option"]',
  /** 问卷下一题按钮 */
  EARLY_SETTLEMENT_SURVEY_NEXT: '[data-testid="early-settlement-survey-next"]',
  /** 问卷提交按钮 */
  EARLY_SETTLEMENT_SURVEY_SUBMIT:
    '[data-testid="early-settlement-survey-submit"]',
  /** 问卷取消按钮 */
  EARLY_SETTLEMENT_SURVEY_CANCEL:
    '[data-testid="early-settlement-survey-cancel"]',
  /** 问卷跳过按钮 */
  EARLY_SETTLEMENT_SURVEY_SKIP: '[data-testid="early-settlement-survey-skip"]',
} as const;

/**
 * API 路径常量
 */
export const API_PATHS = {
  // ========== REQ-34783 ==========
  /** 借还详情页提前结清还款预校验 */
  REPAY_PRE_CHECK: 'hbloandeal/repay/pending/repayPreCheck',
  /** 借还详情页还款试算 */
  REPAY_CHECK_SUBMIT: 'hbloandeal/repay/pending/repayCheckSubmit',
  /** 借还详情页中部还款多期合并判断 */
  OVERDUE_INFO: 'hbloandeal/repay/order/overdue/info',
  /** 提前结清问卷获取 */
  EARLY_SETTLEMENT_SURVEY_FETCH: 'hbloandeal/survey/fetch',
  /** 提前结清问卷提交 */
  EARLY_SETTLEMENT_SURVEY_SUBMIT: 'hbloandeal/survey/submit',
  /** 提前结清问卷跳过 */
  EARLY_SETTLEMENT_SURVEY_SKIP: 'hbloandeal/survey/skip',
} as const;
