/**
 * 银行卡选择管理 Hook
 */
import { Toast } from '@shuhecomp/polyfill-js';
import ShuheAPI from '@shuhejs/shuheapi';
import { parseUrl } from '@shuhejs/utils';
import { useState } from 'react';

import type { ISoldCardItem } from '@/pages/repayment/types';

import { ErrorMessages } from '../constants';

interface UseCardSelectionResult {
  /** 银行卡弹窗是否可见 */
  cardPopupVisible: boolean;
  /** 设置银行卡弹窗可见性 */
  setCardPopupVisible: (visible: boolean) => void;
  /** 选择银行卡 */
  handleSelectCard: (
    card: ISoldCardItem,
    setSelectedCard: (card: ISoldCardItem) => void,
  ) => void;
  /** 添加银行卡 */
  handleAddCard: () => void;
}

/**
 * 银行卡选择管理Hook
 * 负责银行卡弹窗展示、选择、添加等逻辑
 * @returns Hook结果
 */
export const useCardSelection = (): UseCardSelectionResult => {
  const [cardPopupVisible, setCardPopupVisible] = useState<boolean>(false);

  /**
   * 银行卡切换
   */
  const handleSelectCard = (
    card: ISoldCardItem,
    setSelectedCard: (card: ISoldCardItem) => void,
  ) => {
    if (card.available !== true) {
      Toast.info(ErrorMessages.CARD_UNAVAILABLE);
      return;
    }
    setSelectedCard(card);
    setCardPopupVisible(false);
  };

  /**
   * 添加银行卡
   */
  const handleAddCard = () => {
    const jumpUrlParams = {
      process_key: 'REPAY',
      cardType: 'DEBIT',
      subScene: 'REPAY_NEW_BIND_CARD',
      bank: '',
      assetId: '',
      repayToken: '',
      amount: '',
    };

    const { url: bindCardUrl } = parseUrl(
      `huanbei://mPaaS/bindCardMPaaS`,
      jumpUrlParams,
    );

    // 跳转到绑卡页面
    ShuheAPI.openUrl(bindCardUrl);
  };

  return {
    cardPopupVisible,
    setCardPopupVisible,
    handleSelectCard,
    handleAddCard,
  };
};
