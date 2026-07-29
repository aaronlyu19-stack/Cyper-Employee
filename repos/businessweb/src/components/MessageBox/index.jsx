import React, { useEffect } from 'react';

import Dialog from '@/components/Dialog';
import { EVENT_TYPE } from '@/constant/eventType';
import { trackWithPageName } from '@/lib';
import { EVENT_KEY } from '@/pages/dcp/dcphome/constants';

import styles from './styles.less';

const ConfirmModal = ({
  visible,
  title = '',
  content = '',
  btnList = '',
  modalName,
  mask = true,
  maskClosable = true,
}) => {
  useEffect(() => {
    modalName &&
      trackWithPageName({
        pageTitle: modalName,
        eventType: EVENT_TYPE.EXPLOSURE,
        eventKey: EVENT_KEY.STAGE_MODAL_TIPS_EXPOSURE,
      });
    document.documentElement.style.overflow = 'hidden';
    return () => {
      document.documentElement.style.overflow = 'scroll';
    };
  }, []);

  return (
    <Dialog
      // 配置
      visible={visible}
      mask={mask}
      maskClosable={maskClosable}
      destroyOnClose
      dialogAnimation="fade"
      markAnimation="fade"
      dialogClassName={styles.modalContainer}
      dialogWrapClassName={styles.modalWrap}
    >
      <div className={styles['message-box-modal']}>
        <div className={styles['message-box-modal__title']}>{title}</div>
        <div className={styles['message-box-modal__content']}>{content}</div>
        <div className={styles['message-box-modal__btn-area']}>
          {btnList.map((item, index) => (
            <button
              type="button"
              className={
                btnList.length === 1
                  ? `${styles.btn}  ${styles[`${item.type}`]} ${
                      styles['one-center']
                    }`
                  : `${styles.btn} ${styles[`${item.type}`]}`
              }
              key={index}
              onClick={item.onClick}
            >
              {item.text}
            </button>
          ))}
        </div>
      </div>
    </Dialog>
  );
};

export default ConfirmModal;
