/**
 * 金额输入管理 Hook
 */
import { useState } from 'react';

import { AmountLimit } from '../constants';

interface UseAmountInputResult {
  /** 金额是否有效 */
  amountValid: boolean;
  /** 金额变化处理（amount 单位：分） */
  handleAmountChange: (
    amount: number | null,
    maxAmount: number,
    setRepayAmount: (amount: number) => void,
  ) => void;
}

/**
 * 金额输入管理Hook
 * 负责金额验证逻辑
 * @returns Hook结果
 */
export const useAmountInput = (): UseAmountInputResult => {
  const [amountValid, setAmountValid] = useState<boolean>(true);

  /**
   * 验证金额
   */
  const validateAmount = (amount: number, maxAmount: number): boolean => {
    if (amount < AmountLimit.MIN) {
      setAmountValid(false);
      return false;
    }

    if (amount > maxAmount) {
      setAmountValid(false);
      return false;
    }

    setAmountValid(true);
    return true;
  };

  /**
   * 金额修改回调
   * @param amount 金额（分），由 amountSection 传入
   */
  const handleAmountChange = (
    amount: number | null,
    maxAmount: number,
    setRepayAmount: (amount: number) => void,
  ) => {
    if (amount === null) {
      setRepayAmount(0);
      setAmountValid(false);
      return;
    }

    setRepayAmount(amount);
    validateAmount(amount, maxAmount);
  };

  return {
    amountValid,
    handleAmountChange,
  };
};
