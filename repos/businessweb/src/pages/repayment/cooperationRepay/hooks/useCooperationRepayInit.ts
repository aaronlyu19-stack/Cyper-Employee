/**
 * 页面初始化 Hook
 */
import { useEffect, useState } from 'react';

import { getSoldPaypage } from '@/pages/repayment/services';
import type { ISoldCardItem } from '@/pages/repayment/types';

import { AmountLimit, ErrorMessages } from '../constants';
import type { IInitData } from '../types';
import { getDefaultCard } from '../utils';

interface UseCooperationRepayInitParams {
  /** 分期订单号 */
  stageOrderNo: string;
  /** 最大可还金额（分），从上一个页面传入 */
  maxRepayAmount?: number;
}

interface UseCooperationRepayInitResult {
  /** 是否正在加载 */
  loading: boolean;
  /** 初始化错误信息 */
  initError: string;
  /** 初始化数据 */
  initData: IInitData;
  /** 银行卡列表 */
  cardList: ISoldCardItem[];
  /** 选中的银行卡 */
  selectedCard: ISoldCardItem | null;
  /** 还款金额 */
  repayAmount: number;
  /** 设置银行卡列表 */
  setCardList: (cards: ISoldCardItem[]) => void;
  /** 设置选中的银行卡 */
  setSelectedCard: (card: ISoldCardItem | null) => void;
  /** 设置还款金额 */
  setRepayAmount: (amount: number) => void;
}

/**
 * 页面初始化Hook
 * 调用 getSoldPaypage 获取初始化数据 + 银行卡列表
 */
export const useCooperationRepayInit = (
  params: UseCooperationRepayInitParams,
): UseCooperationRepayInitResult => {
  const { stageOrderNo, maxRepayAmount } = params;

  const [loading, setLoading] = useState<boolean>(true);
  const [initError, setInitError] = useState<string>('');
  const [initData, setInitData] = useState<IInitData>({
    soldTo: '',
    soldToCode: '',
    maxRepayAmount: 0,
    minRepayAmount: AmountLimit.MIN,
    repayAmountTip: '',
    inputActivated: false,
  });

  const [cardList, setCardList] = useState<ISoldCardItem[]>([]);
  const [selectedCard, setSelectedCard] = useState<ISoldCardItem | null>(null);
  const [repayAmount, setRepayAmount] = useState<number>(0);

  useEffect(() => {
    const init = async () => {
      try {
        // 检查必要参数
        if (!stageOrderNo) {
          setInitError(ErrorMessages.PARAMS_MISSING);
          setLoading(false);
          return;
        }

        if (!maxRepayAmount || maxRepayAmount <= 0) {
          setInitError(ErrorMessages.PARAMS_MISSING);
          setLoading(false);
          return;
        }

        // 调用 getSoldPaypage 获取初始化数据 + 银行卡列表
        const res = await getSoldPaypage({
          stageOrderNo,
          // repayAmount: maxRepayAmount, // 第一次获取只传分期号
        });

        if (!res?.data) {
          setInitError(res?.message || ErrorMessages.INIT_FAILED);
          setLoading(false);
          return;
        }

        const {
          cardList: repayCards = [],
          soldTo,
          soldToCode,
          minRepayAmount,
          repayAmountTip,
          inputActivated,
        } = res.data;

        // 设置初始化数据
        setInitData({
          soldTo,
          soldToCode,
          maxRepayAmount,
          minRepayAmount: minRepayAmount || AmountLimit.MIN,
          repayAmountTip,
          inputActivated,
        });

        // 设置银行卡列表和默认选中卡
        setCardList(repayCards);
        const firstAvailable = getDefaultCard(repayCards);
        setSelectedCard(firstAvailable);
      } catch (error) {
        console.warn('Init error:', error);
        setInitError(ErrorMessages.INIT_FAILED);
      } finally {
        setLoading(false);
      }
    };

    init();
  }, [stageOrderNo, maxRepayAmount]);

  return {
    loading,
    initError,
    initData,
    cardList,
    selectedCard,
    repayAmount,
    setCardList,
    setSelectedCard,
    setRepayAmount,
  };
};
