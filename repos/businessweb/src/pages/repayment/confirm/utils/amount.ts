/**
 * 判断金额是否为有效的正数
 *
 * 检查金额是否存在且大于 0
 *
 * @param amount - 金额值
 * @returns 金额是否为大于 0 的数字
 */
export const isPositiveAmount = (amount?: number): boolean => {
  return typeof amount === 'number' && amount > 0;
};
