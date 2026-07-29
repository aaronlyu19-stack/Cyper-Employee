import React from 'react';

import CLOSE_ICON from '../../assets/img/closeIcon.png';
import styles from './style.less';

const AmtDetailPopup = (props) => {
  const { visible, dataSource, maskClosable, onClose } = props;
  console.log('debug-daees', dataSource);
  const { myBillUpPartInfo, feeDetails } = dataSource || {};
  const {
    title: popupTitle,
    upPartInfo = [],
    downPartInfo = [],
  } = feeDetails || {};
  const { title = '-', repayAmt = '-' } = myBillUpPartInfo || {};
  const onClickMask = () => {
    if (maskClosable) {
      onClose();
    }
  };

  return visible ? (
    <div className={styles.mainPopupBox} onClick={onClickMask}>
      <div
        onClick={(e) => {
          e.stopPropagation();
        }}
        className={styles.mainPopupBoxContent}
      >
        <div className={styles.mainPopupBoxTitle}>
          {popupTitle || '明细'}
          <div className={styles.mainPopupBoxTitleImg} onClick={onClose}>
            <img
              className={styles.mainPopupBoxTitleIcon}
              alt=""
              src={CLOSE_ICON}
            />
          </div>
        </div>
        <div className={styles.mainPopupBoxInfo}>
          <div className={styles.infoTitle}>{title}</div>
          <div className={styles.infoAmt}>{repayAmt}</div>
          <div className={styles.infoDetail}>
            {upPartInfo?.map((item, index) => {
              return (
                <div key={`up${index}`} className={styles.infoDetailItem}>
                  <div className={styles.itemLabel}>{item?.itemCaption}</div>
                  <div className={styles.itemValue}>{item?.itemContent}</div>
                </div>
              );
            })}
            <div className={styles.infoDevideLine} />
            {downPartInfo?.map((item, index) => {
              return (
                <div key={`down${index}`} className={styles.infoDetailItem}>
                  <div className={styles.itemLabel}>{item?.itemCaption}</div>
                  <div className={styles.itemValue}>{item?.itemContent}</div>
                </div>
              );
            })}
          </div>
        </div>
      </div>
    </div>
  ) : null;
};

export default AmtDetailPopup;
