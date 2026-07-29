import React, { useState, useEffect } from 'react';

import styles from './index.less';
import selectedIcon from '../imgs/selected.png';

import unselectedIcon from '../imgs/unselected.png';

export interface IBankCardListItem {
  bankName: string;
  cardId: string;
  bankLogo?: string;
  disabled?: boolean;
  tips?: string;
  selected?: boolean;
  shortCardNo: string;
}

export interface IBankCardListProps {
  defaultValue?: IBankCardListItem;
  cardList: IBankCardListItem[];
  // special: number;
  onSelect: (selectedItem: IBankCardListItem) => void;
}

export default function BankCardList(props: IBankCardListProps) {
  const { cardList, onSelect, defaultValue } = props;

  const [selected, setSelected] = useState<IBankCardListItem>(defaultValue || { bankName: '', cardId: '' });

  const setClassName = (item: any) => {
    const names = [styles.bankCardItem];
    if (item.cardId === selected.cardId) names.push(styles.selectedItem);
    !item.available && names.push(styles.itmDisabled);
    return names.join(' ');
  };

  const handleOnClick = (item: any) => () => {
    if (!item.available) {
      return;
    }
    if (item.cardId === selected.cardId) {
      return;
    }
    setSelected(item);
    onSelect && onSelect(item);
  };

  useEffect(() => {
    setClassName(defaultValue);
  }, [defaultValue]);

  return (
    <>
      {cardList.length > 0
        ? cardList.map((item) => (
            <div key={item.cardId} className={setClassName(item)} onClick={handleOnClick(item)}>
              <div className={styles.label}>
                <div className={styles.icon} style={{ backgroundImage: `url(${item.bankLogo})` }} />
                <span>{item.bankName}</span>({item.shortCardNo})
              </div>

              <div className={styles.statusIcon} />
            </div>
          ))
        : null}
    </>
  );
}
