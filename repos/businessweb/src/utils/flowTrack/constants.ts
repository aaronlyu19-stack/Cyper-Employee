/**
 * 提前结清流程埋点常量
 */

/** 埋点事件名 */
export const FLOW_TRACK_EVENTS = {
  /** 1. 提前结清按钮点击 */
  EARLY_REPAY_CLICK: 'early_repay_click',
  /** 2. 挽留弹窗展示 */
  RETENTION_POPUP_SHOW: 'retention_popup_show',
  /** 3. 挽留弹窗-确认按钮 */
  RETENTION_CONFIRM_CLICK: 'retention_confirm_click',
  /** 4. 挽留弹窗-取消按钮 */
  RETENTION_CANCEL_CLICK: 'retention_cancel_click',
  /** 5. 还款支付页曝光 */
  PAYMENT_PAGE_SHOW: 'payment_page_show',
  /** 6. 还款提交按钮 */
  PAYMENT_SUBMIT_CLICK: 'payment_submit_click',
  /** 7. 审核弹窗曝光 */
  AUDIT_POPUP_SHOW: 'audit_popup_show',
} as const;

/** 挽留弹窗分支类型 */
export const RETENTION_BRANCH = {
  /** 优惠券失效提示 */
  COUPON_EXPIRY: 'coupon_expiry',
  /** 常规挽留 */
  NORMAL: 'normal_retention',
} as const;

/** 埋点事件类型 */
export const EVENT_TYPE = {
  CLICK: '$click',
  SHOW: '$show',
  CUSTOM: '$custom',
} as const;

/** 埋点参数字段名 */
export const TRACK_FIELD = {
  FLOW_ID: 'repayFlowID',
  USER_ID: 'userId',
  ORDER_ID: 'orderId',
  RETENTION_POPUP_TYPE: 'earlySettlePageType',
  RETENTION_BRANCH: 'retentionBranch',
  PAYMENT_METHOD: 'paymentMethod',
  AUDITING_POPUP_TYPE: 'auditingPopupType',
} as const;

/** 类型导出 */
export type FlowTrackEvent =
  typeof FLOW_TRACK_EVENTS[keyof typeof FLOW_TRACK_EVENTS];
export type RetentionBranch =
  typeof RETENTION_BRANCH[keyof typeof RETENTION_BRANCH];
export type EventType = typeof EVENT_TYPE[keyof typeof EVENT_TYPE];
