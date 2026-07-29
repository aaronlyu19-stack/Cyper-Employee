import { isDev } from './env';

/** 获取还款确认页的基础 URL (根据环境自动适配路径) */
export const getRepaymentConfirmBaseUrl = () => {
  if (isDev) {
    return `${window.origin}/repayment-confirm`;
  }
  return `${window.origin}/businessweb/repayment-confirm`;
};
