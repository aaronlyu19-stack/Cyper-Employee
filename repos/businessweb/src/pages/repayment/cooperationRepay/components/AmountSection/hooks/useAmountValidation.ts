/**
 * useAmountValidation - 金额验证 Hook
 * 处理金额验证和提示信息管理
 */

import { useMemoizedFn } from '@shuhecomp/hooks';
import { useMemo, useState } from 'react';

import { formatAmount } from './utils';

interface UseAmountValidationOptions {
  minAmount: number; // 单位：分
  maxAmount: number; // 单位：分
}

/**
 * 金额验证 Hook
 *
 * 功能：
 * - 验证金额范围
 * - 管理错误提示
 * - 管理正常提示
 * - 动态提示信息生成
 */
export const useAmountValidation = (options: UseAmountValidationOptions) => {
  const { minAmount, maxAmount } = options;

  const [errTips, setErrTips] = useState('');
  const [normalTips, setNormalTips] = useState('');

  // 格式化的金额字符串（元）
  const minAmountYuan = useMemo(
    () => formatAmount(minAmount / 100),
    [minAmount],
  );

  const maxAmountYuan = useMemo(
    () => formatAmount(maxAmount / 100),
    [maxAmount],
  );

  /**
   * 初始化提示信息
   */
  const initTips = useMemoizedFn(() => {
    setErrTips('');
    setNormalTips(`最大还款金额${maxAmountYuan}元`);
  });

  /**
   * 验证金额并更新提示
   * @param centAmount 金额（分）
   * @returns 是否在有效范围内
   */
  const validateAmount = useMemoizedFn((centAmount: number | null): boolean => {
    // 空值（清除按钮 / 初始化）：回到默认提示，不报错
    if (centAmount === null) {
      setErrTips('');
      setNormalTips(`最大还款金额${maxAmountYuan}元`);
      return false;
    }

    // 小于最小值（包括用户输入 0）
    if (centAmount < minAmount) {
      setErrTips(`还款金额最小为${minAmountYuan}元，请重新输入`);
      setNormalTips('');
      return false;
    }

    // 大于最大值
    if (centAmount > maxAmount) {
      setErrTips(`超出全部应还金额${maxAmountYuan}元，请重新输入`);
      setNormalTips('');
      return false;
    }

    // 有效范围内
    setErrTips('');
    setNormalTips(`最大还款金额${maxAmountYuan}元`);
    return true;
  });

  /**
   * 清除所有提示
   */
  const clearTips = useMemoizedFn(() => {
    setErrTips('');
    setNormalTips('');
  });

  /**
   * 设置自定义错误提示
   */
  const setCustomErrTips = useMemoizedFn((error: string) => {
    setErrTips(error);
  });

  /**
   * 是否有提示信息
   */
  const hasTips = useMemo(() => {
    return Boolean(errTips) || Boolean(normalTips);
  }, [errTips, normalTips]);

  return {
    errTips,
    normalTips,
    hasTips,
    minAmountYuan,
    maxAmountYuan,
    initTips,
    validateAmount,
    clearTips,
    setCustomErrTips,
  };
};
