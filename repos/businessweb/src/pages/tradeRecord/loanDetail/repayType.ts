import { composeParams } from '@/utils/composeParams';

/**
 * 根据链接中的灰度标识获取还款类型
 * @returns 返回 'NORMAL' 或空字符串
 */
export const getRepayType = (): string => {
  const { enableRepaymentType } = composeParams(); // 从链接上的参数

  // 转换为字符串后进行判断，统一处理字符串和数字类型
  return String(enableRepaymentType) === '1' ? 'NORMAL' : '';
};
