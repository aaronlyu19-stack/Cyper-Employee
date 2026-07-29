/**
 * useAmountInput - 金额输入管理 Hook
 * 管理金额输入状态和交互逻辑
 */

import { useMemoizedFn } from '@shuhecomp/hooks';

import { yuanToCent } from './utils';

interface UseAmountInputOptions {
  minAmount: number; // 最小金额（分）
  maxAmount: number; // 最大金额（分）
  validateAmount: (cent: number | null) => boolean; // 验证函数
  onChange?: (centAmount: number | null) => void; // 变化回调
}

/**
 * 金额输入管理 Hook
 *
 * 功能：
 * - 管理输入金额状态
 * - 处理输入变化（仅验证）
 * - 处理失焦验证并触发回调
 */
export const useAmountInput = (options: UseAmountInputOptions) => {
  const { minAmount, maxAmount, validateAmount, onChange } = options;

  /**
   * 处理输入变化（仅本地验证，不触发父组件回调）
   */
  const handleInputChange = useMemoizedFn((yuanValue: number | null) => {
    if (yuanValue === null) {
      validateAmount(null);
      return;
    }

    const centAmount = yuanToCent(yuanValue);
    validateAmount(centAmount);
  });

  /**
   * 处理失焦（最终验证并触发回调）
   * @returns 修正后的金额（分），用于调用方获取实际生效值
   */
  const handleInputBlur = useMemoizedFn(
    (
      yuanValue: number | null,
      setValue: (val: string) => void,
    ): number | null => {
      // 空值：保持空状态，不修正
      if (yuanValue === null) {
        validateAmount(null);
        onChange?.(null);
        return null;
      }

      const centAmount = yuanToCent(yuanValue);

      // 小于最小值：自动设置为最小值
      if (centAmount < minAmount) {
        const minYuan = (minAmount / 100).toFixed(2);
        setValue(minYuan);
        validateAmount(minAmount);
        onChange?.(minAmount);
        return minAmount;
      }

      // 大于最大值：自动设置为最大值
      if (centAmount > maxAmount) {
        const maxYuan = (maxAmount / 100).toFixed(2);
        setValue(maxYuan);
        validateAmount(maxAmount);
        onChange?.(maxAmount);
        return maxAmount;
      }

      // 有效范围内：格式化显示
      const formattedValue = yuanValue.toFixed(2);
      setValue(formattedValue);
      validateAmount(centAmount);
      onChange?.(centAmount);
      return centAmount;
    },
  );

  return {
    handleInputChange,
    handleInputBlur,
  };
};
