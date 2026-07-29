export const REPAY_STATUS = {
  REPAY_SUCCESS: 'REPAY_SUCCESS',
  REPAY_FAILED: 'REPAY_FAILED',
  REPAY_PAYING: 'REPAY_PAYING',
} as const;

export type IRepayStatus = typeof REPAY_STATUS[keyof typeof REPAY_STATUS];
