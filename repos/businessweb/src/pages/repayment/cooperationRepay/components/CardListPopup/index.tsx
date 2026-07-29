/**
 * 银行卡选择弹窗
 */

import { Dialog } from '@shuhecomp/mobile-plus';
import clsx from 'clsx';
import { ReactNode } from 'react';

import { ADD_ICON, CLOSE_ICON } from '@/pages/repayment/img';
import type { ISoldCardItem } from '@/pages/repayment/types';

import styles from './index.less';

export interface CardListPopupProps {
  visible: boolean;
  onCancel: () => void;
  cardDataSource: ISoldCardItem[];
  getSubCardList: (card: ISoldCardItem) => ReactNode;
  onAddCard: () => void;
}

export const CardListPopup = ({
  visible,
  onCancel,
  cardDataSource,
  getSubCardList,
  onAddCard,
}: CardListPopupProps) => {
  return (
    <Dialog
      visible={visible}
      destroyOnClose={false}
      dialogClassName={clsx(styles.cardDialog)}
      dialogWrapClassName={clsx(styles.cardWrap)}
      dialogBodyClassName={clsx(styles.cardBody)}
      dialogAnimation="bottom-slide"
      maskAnimation="fade"
      onClose={onCancel}
    >
      <div className={styles.cardContainer}>
        <div className={styles.title}>
          选择还款银行卡
          <div className={styles.closeBtn} onClick={onCancel}>
            <img src={CLOSE_ICON} alt="关闭" />
          </div>
        </div>
        <div className={styles.content}>
          <div className={styles.cardTips}>
            受资方限制，部分银行卡无法用于该笔还款
          </div>
          <div className={styles.cardTipsSpace} />
          <div className={styles.cardList}>
            {cardDataSource?.map((itm) => getSubCardList(itm))}
          </div>
          <div className={styles.cardAdd} onClick={onAddCard}>
            <img src={ADD_ICON} alt="" className={styles.addIcon} />
            添加储蓄卡
          </div>
        </div>
        <div className={styles.bottomTag} />
      </div>
    </Dialog>
  );
};

export { CardListItem } from './CardListItem';
