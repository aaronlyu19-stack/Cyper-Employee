/**
 * 银行卡展示区域组件
 * 负责展示选中的银行卡或添加银行卡入口
 * 对齐设计稿样式
 */
import { TIP_ICON } from '@/pages/repayment/img';
import type { ISoldCardItem } from '@/pages/repayment/types';

import arrowDown from '../../img/arrowDown.svg';
import arrowRight from '../../img/arrowRight.svg';
import { getCardCheckIcon } from '../../utils';
import styles from './index.less';

interface CardSectionProps {
  /** 选中的银行卡 */
  selectedCard: ISoldCardItem | null;
  /** 银行卡点击回调 */
  onCardClick: () => void;
  /** 是否展开（控制箭头方向） */
  isExpanded?: boolean;
  /** 标题点击回调 */
  onTitleClick?: () => void;
  /** 提示信息点击回调 */
  onTipClick?: (content: string) => void;
}

/**
 * 银行卡展示区域组件
 * 展示当前选中的银行卡
 * @param props 组件Props
 * @returns 组件
 */
export const CardSection = ({
  selectedCard,
  onCardClick,
  isExpanded = true,
  onTitleClick,
  onTipClick,
}: CardSectionProps) => {
  // 如果没有选中的卡，不渲染
  if (!selectedCard) {
    return null;
  }

  const cardNoTail = selectedCard.cardNoTail || '';
  const available = selectedCard.available === true;

  return (
    <div className={styles.cardSection}>
      {/* 标题栏 */}
      <div className={styles.header} onClick={onTitleClick}>
        <span className={styles.title}>支付方式</span>
        <span
          className={`${styles.arrow} ${
            isExpanded ? styles.arrowUp : styles.arrowDown
          }`}
        >
          <img src={arrowDown} alt="" />
        </span>
      </div>

      {/* 展开内容 */}
      {isExpanded && (
        <div className={styles.content}>
          {/* 银行卡展示项 */}
          <div
            className={`${styles.cardItem} ${
              !available ? styles.cardDisabled : ''
            }`}
          >
            {/* 左侧：银行logo和信息 */}
            <div className={styles.cardLeft}>
              {selectedCard.bankIcon && (
                <img
                  src={selectedCard.bankIcon}
                  alt=""
                  className={styles.bankLogo}
                />
              )}
              <div className={styles.cardInfo}>
                <div className={styles.cardName}>
                  {selectedCard.bankName} ({cardNoTail})
                </div>
                {/* 额外信息：限额或不可用提示 */}
                {available
                  ? selectedCard.maxLimitMsg && (
                      <div className={styles.cardExtra}>
                        {selectedCard.maxLimitMsg}
                        {selectedCard.limitDesc && (
                          <span
                            className={styles.helpIcon}
                            onClick={(e) => {
                              e.stopPropagation();
                              onTipClick?.(selectedCard.limitDesc!);
                            }}
                          >
                            <img src={TIP_ICON} alt="" />
                          </span>
                        )}
                      </div>
                    )
                  : selectedCard.maxLimitMsg && (
                      <div className={styles.cardExtra}>
                        {selectedCard.maxLimitMsg}
                      </div>
                    )}
              </div>
            </div>

            {/* 右侧：选中状态图标 */}
            <div className={styles.cardRight}>
              <div className={styles.checkIcon}>
                <img src={getCardCheckIcon(selectedCard, true)} alt="" />
              </div>
            </div>
          </div>

          {/* 选择其他银行卡入口 */}
          <div className={styles.addCardEntry} onClick={onCardClick}>
            选择其他银行卡
            <span className={styles.arrowRight}>
              <img src={arrowRight} alt="" />
            </span>
          </div>
        </div>
      )}
    </div>
  );
};
