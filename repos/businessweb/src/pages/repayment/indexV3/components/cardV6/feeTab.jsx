import { useCallback } from 'react';

import styles from './index.less';

const FeeTab = (props) => {
  const { amcListExist, activeTab, setActiveTab, amcTabTag } = props;

  const isMainTab = activeTab === 'normalBill';
  const getTabCls = useCallback(() => {
    const clsArr = [styles.billTab];
    if (isMainTab) {
      clsArr.push(styles.billTabLeft);
    } else {
      clsArr.push(styles.billTabRight);
    }
    return clsArr.join(' ');
  }, [isMainTab]);

  const tabClick = useCallback(
    (tabKey) => {
      setActiveTab?.(tabKey);
    },
    [setActiveTab],
  );

  return amcListExist ? (
    <div className={getTabCls()}>
      <div
        onClick={(e) => {
          tabClick('normalBill');
        }}
        className={`${styles.billTabText} ${
          isMainTab ? '' : styles.billTabSubText
        }`}
      >
        <div
          onClick={(e) => {
            tabClick('normalBill');
          }}
          className={styles.billTabTextPointer}
        />
        应还账单
      </div>
      <div
        onClick={(e) => {
          tabClick('amcBill');
        }}
        className={`${styles.billTabText} ${
          isMainTab ? styles.billTabSubText : ''
        }`}
      >
        <div
          onClick={(e) => {
            tabClick('amcBill');
          }}
          className={styles.billTabTextPointer}
        />
        其他服务费
        {amcTabTag && isMainTab ? (
          <span className={styles.billTabRightTag}>{amcTabTag}</span>
        ) : null}
      </div>
    </div>
  ) : null;
};

export default FeeTab;
