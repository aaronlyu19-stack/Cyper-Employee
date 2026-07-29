/**
 * 银行卡列表刷新 Hook
 * 封装获取银行卡列表、更新列表、自动切换选中卡的通用逻辑
 */
import { useMemoizedFn } from '@shuhecomp/hooks';
import { Toast } from '@shuhecomp/polyfill-js';

import { getSoldPaypage } from '@/pages/repayment/services';
import type { ISoldCardItem } from '@/pages/repayment/types';

import { ErrorMessages } from '../constants';
import { getDefaultCard } from '../utils';

interface UseCardListRefreshParams {
  stageOrderNo: string;
  setCardList: (cards: ISoldCardItem[]) => void;
  setSelectedCard: (card: ISoldCardItem | null) => void;
}

/**
 * 根据新卡列表和当前选中卡，决定最终选中哪张卡
 * 纯函数，不产生副作用
 *
 * 选卡优先级：
 * 1. 当前卡仍可用 → 保留（用最新数据更新）
 * 2. 当前卡不可用或不存在 → 以服务端 defaultSelected 为准
 * 3. 服务端无推荐 → 取第一张可用卡
 * 4. 全部不可用 → 保留当前卡（置灰展示）
 */
function resolveSelectedCard(
  cards: ISoldCardItem[],
  currentCard: ISoldCardItem | null,
): { card: ISoldCardItem | null; toast?: string } {
  // 无选中卡（首次加载）：以服务端 defaultSelected 为准
  if (!currentCard) {
    return { card: getDefaultCard(cards) };
  }

  // 在新列表中找到当前卡的最新状态
  const updatedCard = cards.find((c) => c.cardId === currentCard.cardId);

  // 当前卡仍可用：用最新数据更新
  if (updatedCard?.available) {
    return { card: updatedCard };
  }

  // 当前卡不可用或不存在：以服务端 defaultSelected 为准，自动切卡
  const fallback = getDefaultCard(cards);

  if (fallback && fallback.cardId !== currentCard.cardId) {
    return { card: fallback, toast: ErrorMessages.CARD_AUTO_SWITCHED };
  }

  // 没有其他可用卡：优先展示当前卡（置灰），兜底取列表第一张
  return {
    card: updatedCard || cards[0] || null,
    toast: ErrorMessages.ALL_CARD_EXCEED,
  };
}

/**
 * 银行卡列表刷新Hook
 *
 * 封装通用逻辑：
 * 1. 调用 getSoldPaypage 获取银行卡列表
 * 2. 更新银行卡列表状态
 * 3. 根据当前选中卡的可用性自动切换
 */
export const useCardListRefresh = (params: UseCardListRefreshParams) => {
  const { stageOrderNo, setCardList, setSelectedCard } = params;

  /**
   * 刷新银行卡列表并更新选中状态
   * @param repayAmount 还款金额（分），传入时后端按金额计算可用性
   * @param currentSelectedCard 当前选中的银行卡，用于判断是否需要自动切换
   */
  const refreshCardList = useMemoizedFn(
    async (
      repayAmount?: number,
      currentSelectedCard?: ISoldCardItem | null,
    ) => {
      const cardRes = await getSoldPaypage({
        stageOrderNo,
        repayAmount,
        cardId: currentSelectedCard?.cardId,
      });

      if (!cardRes?.data?.cardList?.length) {
        return;
      }

      const cards = cardRes.data.cardList;
      setCardList(cards);

      const { card, toast } = resolveSelectedCard(
        cards,
        currentSelectedCard ?? null,
      );
      setSelectedCard(card);

      if (toast) {
        Toast.info(toast);
      }
    },
  );

  return { refreshCardList };
};
