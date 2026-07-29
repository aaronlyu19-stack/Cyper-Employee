export const pageTypes = {
  BILL_PAGE: 'BILL_PAGE',
  RESULT_PAGE: 'RESULT_PAGE',
} as const;

export const sceneTypes = {
  VIP_REPAY_TYING_SCENE: 'VIP_REPAY_TYING_SCENE',
} as const;

export type SCENE_TYPE = typeof sceneTypes[keyof typeof sceneTypes];
export type PAGE_TYPE = typeof pageTypes[keyof typeof pageTypes];

/**
 *  还款中会员开通资源位来源
 */
export const sceneType = {
  REPAYMENT_PAGE: 'BILL_PAGE', // 待还页
  REPAYMENT_RESULT_PAGE: 'RESULT_PAGE', // 还款结果页
} as const;

/**
 *  还款中会员开通资源位来源类型
 */
export type ISceneType = typeof sceneType[keyof typeof sceneType];
