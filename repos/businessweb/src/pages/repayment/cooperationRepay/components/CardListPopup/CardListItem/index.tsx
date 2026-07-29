/**
 * 银行卡列表项组件
 * 负责展示单个银行卡信息
 */
import { TIP_ICON } from '@/pages/repayment/img';
import type { ISoldCardItem } from '@/pages/repayment/types';

import { getCardCheckIcon } from '../../../utils';
import styles from './index.less';

interface CardListItemProps {
  /** 银行卡信息 */
  card: ISoldCardItem;
  /** 是否选中 */
  isSelected: boolean;
  /** 选择回调 */
  onSelect: (card: ISoldCardItem) => void;
  /** 提示信息点击回调（用于显示limitDesc） */
  onTipClick?: (content: string) => void;
}

/**
 * 银行卡列表项组件
 * 用于银行卡弹窗列表展示
 * @param props 组件Props
 * @returns 组件
 */
export const CardListItem = ({
  card,
  isSelected,
  onSelect,
  onTipClick,
}: CardListItemProps) => {
  const available = card.available === true;

  return (
    <div
      className={`${styles.cardSubItem} ${
        !available ? styles.cardSubItemDisabled : ''
      }`}
      onClick={() => available && onSelect(card)}
    >
      <div className={styles.cardSubItemLeft}>
        <img src={card.bankIcon} alt="" className={styles.subCardItemLogo} />
        <div className={styles.subCardItemText}>
          <span className={styles.subCardItemName}>
            {card.bankName}（{card.cardNoTail}）
          </span>
          {available ? (
            <div className={styles.subCardItemDesc}>
              {card.maxLimitMsg}
              {card.limitDesc && (
                <img
                  className={styles.descExtraIcon}
                  src={TIP_ICON}
                  onClick={(e) => {
                    e.stopPropagation();
                    onTipClick?.(card.limitDesc!);
                  }}
                  alt="提示"
                />
              )}
            </div>
          ) : (
            <span className={styles.subCardItemDesc}>{card.maxLimitMsg}</span>
          )}
        </div>
      </div>
      <img
        style={{ marginRight: 15 }}
        src={getCardCheckIcon(card, isSelected)}
        alt=""
        className={styles.cardSubItemIcon}
      />
    </div>
  );
};
