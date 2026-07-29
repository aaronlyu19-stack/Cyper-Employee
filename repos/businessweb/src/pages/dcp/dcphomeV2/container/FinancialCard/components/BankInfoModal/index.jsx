import { ModalWrapper } from '@/components';

import { modalCloseIcon } from '../imgs';
import styles from './index.less';

const BankInfoModal = (props) => {
  const {
    title = '',
    serveTips = '',
    capitalSource = [],
    accountProvider = [],
    onClose,
  } = props;

  const renderModalHeader = () => {
    const handleClickClose = () => {
      onClose && onClose();
    };
    return (
      <div className={styles.modalHeader}>
        <div className={styles.modalHeaderTitle}>{title}</div>
        <div className={styles.modalHeaderClose} onClick={handleClickClose}>
          <img src={modalCloseIcon} className={styles.modalHeaderCloseIcon} />
        </div>
      </div>
    );
  };

  const renderImgItm = (imgSrc, idx) => {
    return (
      <div key={idx} className={styles.modalContentImgItm}>
        <img src={imgSrc} className={styles.modalContentImg} />
      </div>
    );
  };

  const renderModalContent = () => {
    return (
      <div className={styles.modalContent}>
        <div className={styles.modalContentServeTips}>{serveTips}</div>
        {Boolean(capitalSource.length) && (
          <div className={styles.modalContentCapitalSource}>
            <div className={styles.modalContentCapitalSourceTitle}>
              贷款提供方
            </div>
            <div className={styles.modalContentCapitalSourceList}>
              {capitalSource.map(renderImgItm)}
            </div>
          </div>
        )}
        {Boolean(accountProvider.length) && (
          <div className={styles.modalContentAccountProvider}>
            <div className={styles.modalContentAccountProviderTitle}>
              电子账户提供方
            </div>
            <div className={styles.modalContentAccountProviderList}>
              {accountProvider.map(renderImgItm)}
            </div>
          </div>
        )}
        <div className={styles.safeArea} />
      </div>
    );
  };

  return (
    <div className={styles.bankInfoModal}>
      {renderModalHeader()}
      {renderModalContent()}
    </div>
  );
};

export default ModalWrapper(BankInfoModal);
