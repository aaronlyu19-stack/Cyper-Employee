export const SettlementSurveyTrackType = {
  SHOW: '$show',
  CLICK: '$click',
} as const;

export const SettlementSurveyTrackPoints = {
  SURVEY_SHOW: {
    eventName: 'settle_survey_show',
    eventType: SettlementSurveyTrackType.SHOW,
  },
  SURVEY_SKIP: {
    eventName: 'settle_survey_user_skip',
    eventType: SettlementSurveyTrackType.CLICK,
  },
  SURVEY_CANCEL: {
    eventName: 'early_settlement_survey_cancel_click',
    eventType: SettlementSurveyTrackType.CLICK,
  },
  SURVEY_NEXT: {
    eventName: 'settle_survey_page_turn',
    eventType: SettlementSurveyTrackType.CLICK,
  },
  SURVEY_SUBMIT: {
    eventName: 'settle_survey_submit',
    eventType: SettlementSurveyTrackType.CLICK,
  },
  SURVEY_SYSTEM_SKIP: {
    eventName: 'settle_survey_skip',
    eventType: SettlementSurveyTrackType.CLICK,
  },
  SURVEY_SUBMIT_FAIL: {
    eventName: 'settle_survey_submit_fail',
    eventType: SettlementSurveyTrackType.CLICK,
  },
  SURVEY_RETRIAL_FAIL: {
    eventName: 'settle_survey_retrial_fail',
    eventType: SettlementSurveyTrackType.CLICK,
  },
  SURVEY_SKIP_FAIL: {
    eventName: 'settle_survey_skip_fail',
    eventType: SettlementSurveyTrackType.CLICK,
  },
} as const;
