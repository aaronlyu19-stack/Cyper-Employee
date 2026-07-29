import { useMemo } from 'react';

import { isPositiveAmount } from '../utils/amount';
import { RepayConfirmDataSource } from './types';

/**
 * 还款类型枚举
 * - 'legacy': 老灰度场景（normalRepayAmount 和 amcPayAmount 都不存在）
 * - 'only-amc': 仅 AMC 场景（只有 amcPayAmount）
 * - 'amc-additional': 附加 AMC 场景（normalRepayAmount 和 amcPayAmount 都存在）
 * - 'normal': 普通还款场景（只有 normalRepayAmount）
 */
export type RepayType = 'legacy' | 'only-amc' | 'amc-additional' | 'normal';

/**
 * useAmcRepayment Hook 参数类型
 */
export interface UseAmcRepaymentParams {
  /**
   * 还款确认页数据源
   */
  dataSource?: RepayConfirmDataSource;
}

/**
 * useAmcRepayment Hook 返回值类型
 */
export interface UseAmcRepaymentReturn {
  /**
   * 提交按钮显示的文案
   */
  buttonText: string;
  /**
   * 金额描述
   */
  detailDesc: string;
  /**
   * 主金额
   */
  mainAmount?: number;
  /**
   * 辅金额
   */
  subAmount?: number;
  /**
   * 主金额提示文案
   */
  mainAmountTips?: string;
  /**
   * 辅金额提示文案
   */
  subAmountTips?: string;
}

/**
 * 根据还款数据计算按钮文案、金额显示和提示信息的自定义 Hook
 * @param params - Hook 参数
 * @returns 包含按钮文案、金额描述、主辅金额及提示信息的对象
 */
export const useAmcRepayment = ({
  dataSource,
}: UseAmcRepaymentParams = {}): UseAmcRepaymentReturn => {
  const amountType = useMemo((): RepayType => {
    const normalRepayAmount = dataSource?.normalRepayAmount;
    const amcPayAmount = dataSource?.amcPayAmount;

    const hasValidNormalAmount = isPositiveAmount(normalRepayAmount);
    const hasValidAmcAmount = isPositiveAmount(amcPayAmount);

    // 老灰度（只显示一个金额）：两个金额都不存在
    if (!hasValidNormalAmount && !hasValidAmcAmount) {
      return 'legacy';
    }

    // 新灰度 - 仅 AMC 场景（只显示一个金额）：amcPayAmount > 0
    if (hasValidAmcAmount && !hasValidNormalAmount) {
      return 'only-amc';
    }

    // 新灰度 - 附加 AMC 场景（显示两个金额）：两个金额都 > 0
    if (hasValidAmcAmount && hasValidNormalAmount) {
      return 'amc-additional';
    }

    // 新灰度 - 只有 normalRepayAmount > 0（只显示1个金额）
    return 'normal';
  }, [dataSource?.normalRepayAmount, dataSource?.amcPayAmount]);

  /**
   * 金额计算结果类型
   */
  interface AmountResult {
    mainAmount?: number;
    subAmount?: number;
  }

  // 计算主金额和辅金额
  const { mainAmount, subAmount } = useMemo((): AmountResult => {
    const normalRepayAmount = dataSource?.normalRepayAmount;
    const amcPayAmount = dataSource?.amcPayAmount;
    const repayAmount = dataSource?.repayAmount;

    switch (amountType) {
      case 'legacy':
        // 老灰度：主金额是 repayAmount，辅金额不存在
        return { mainAmount: repayAmount, subAmount: undefined };

      case 'only-amc':
        // 仅 AMC 场景：主金额是 amcPayAmount，辅金额不存在
        return { mainAmount: amcPayAmount, subAmount: undefined };

      case 'amc-additional':
        // 附加 AMC 场景：主金额是 normalRepayAmount，辅金额是 amcPayAmount
        return { mainAmount: normalRepayAmount, subAmount: amcPayAmount };

      case 'normal':
        // 普通还款场景：主金额是 normalRepayAmount，辅金额不存在
        return { mainAmount: normalRepayAmount, subAmount: undefined };

      default:
        return { mainAmount: undefined, subAmount: undefined };
    }
  }, [
    amountType,
    dataSource?.normalRepayAmount,
    dataSource?.amcPayAmount,
    dataSource?.repayAmount,
  ]);

  /**
   * 提示文案结果类型
   */
  interface TipsResult {
    mainAmountTips: string;
    subAmountTips: string;
  }

  const { mainAmountTips, subAmountTips } = useMemo((): TipsResult => {
    const amcPayDesc = dataSource?.amcPayDesc ?? ''; // amc金额存在时，需要显示弹窗提示

    if (amountType === 'amc-additional') {
      // 附加amc金额时，提示弹窗在辅金额处
      return { mainAmountTips: '', subAmountTips: amcPayDesc };
    }
    if (amountType === 'only-amc') {
      // 仅amc金额时，提示弹窗在主金额处
      return { mainAmountTips: amcPayDesc, subAmountTips: '' };
    } // 其他情况，需要提示
    return { mainAmountTips: '', subAmountTips: '' };
  }, [amountType, dataSource?.amcPayDesc]);

  const buttonText = useMemo((): string => {
    if (amountType === 'only-amc') {
      return '确认支付';
    }
    return '确认还款';
  }, [amountType]);

  const detailDesc = useMemo((): string => {
    if (amountType === 'only-amc') {
      return '应付金额(元)';
    }
    return '应还金额(元)';
  }, [amountType]);

  return {
    buttonText,
    detailDesc,
    mainAmount,
    subAmount,
    mainAmountTips,
    subAmountTips,
  };
};
