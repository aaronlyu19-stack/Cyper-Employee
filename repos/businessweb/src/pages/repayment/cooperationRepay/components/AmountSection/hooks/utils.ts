/**
 * 金额格式化工具函数
 */

/**
 * 显示2位小数
 */
export const formatAmount = (amount: number | string): string => {
  const num = Number(amount);
  if (isNaN(num)) return '';
  return num.toFixed(2);
};

/**
 * 去除小数都是0的部分
 */
export const parseAmount = (amount: number | string): number | null => {
  const amountStr = String(amount);

  if (isNaN(Number(amountStr)) || amountStr.trim() === '') {
    return null;
  }

  return parseFloat(amountStr);
};

/**
 * 字符串化金额
 */
export const stringifyAmount = (amount: number | string): string => {
  const amountStr = String(amount);
  return isNaN(Number(amountStr)) ? '' : amountStr;
};

/**
 * 分转元（格式化显示）
 */
export const centToYuan = (cent: number): string => {
  if (cent <= 0) return '';
  return formatAmount(cent / 100);
};

/**
 * 元转分（整数）
 */
export const yuanToCent = (yuan: number): number => {
  return Math.round(yuan * 100);
};
