import { credit, gift, modalCloseIcon, note, quota } from '../../imgs';
import Dialog from '../dialog';
import styles from './index.less';

interface EarlySettleDailogV1Props {
  // 控制弹窗显示隐藏
  visible: boolean;
  // 控制弹窗关闭按钮回调
  onCloseDialog: () => void;
  // 控制弹窗底部取消按钮回调
  onCancel: () => void;
  // 控制弹窗底部确认按钮回调
  onConfirm: () => void;
  // 弹窗数据
  DialogData: DialogData;
}

export interface DialogData {
  repayCheckCouponPopUp: RepayCheckCouponPopUpData;
  // 提前还款弹窗类型。用于区分不同类型的弹窗，埋点用
  earlySettlePageType?: string;
}

interface RepayCheckCouponPopUpData {
  title: string;
  repayPlanTitle: string;
  repayPlanTips: string;
  raiseLimitTitle: string;
  raiseCreditTitle: string;
  welfareTitle: string;
  raiseLimitContent: string;
  raiseCreditContent: string;
  welfareContent: string;
}

// 还款拦截弹窗无优惠券
function UnUsedCouponSettleModal(props: EarlySettleDailogV1Props) {
  const { visible, onCloseDialog, onConfirm, onCancel, DialogData } = props;
  const { repayCheckCouponPopUp } = DialogData || {};
  const {
    title: modalHeaderTitle = '',
    repayPlanTitle = '',
    repayPlanTips = '',
    raiseLimitTitle = '',
    raiseLimitContent = '',
    raiseCreditTitle = '',
    raiseCreditContent = '',
    welfareTitle = '',
    welfareContent = '',
  } = repayCheckCouponPopUp || {};

  const cardItems = [
    {
      cardTitle: raiseLimitTitle,
      cardDesc: raiseLimitContent,
      bgIcon: quota,
    },
    {
      cardTitle: raiseCreditTitle,
      cardDesc: raiseCreditContent,
      bgIcon: credit,
    },
    {
      cardTitle: welfareTitle,
      cardDesc: welfareContent,
      bgIcon: gift,
    },
  ];

  const getHeaderContent = (modalTitle: string) => {
    const titleStr = modalTitle || '温馨提示';
    return (
      <div>
        <div className={styles.modalHeader}>
          <span className={styles.modalCloseImage} />
          <span className={styles.modalTitle}>{titleStr}</span>
          <div
            className={styles.modalCloseWrapper}
            onClick={() => onCloseDialog && onCloseDialog()}
          >
            <img className={styles.modalCloseImage} src={modalCloseIcon} />
          </div>
        </div>
      </div>
    );
  };

  const renderCardItem = (itm, idx) => {
    const { cardTitle: txt = '', cardDesc = '', bgIcon = '' } = itm || {};
    return txt ? (
      <div key={idx} className={styles.cardBox}>
        <div className={styles.cardTitle}>
          <div dangerouslySetInnerHTML={{ __html: txt }} />
          <div className={styles.cardTitleBg} />
        </div>
        <div className={styles.cardDesc}>{cardDesc}</div>
        <img className={styles.cardBgImage} src={bgIcon || quota} />
      </div>
    ) : null;
  };

  const getBodyContent = ({
    planTitle = '',
    planTips = '',
    planCards = [],
  }) => {
    return (
      <div className={styles.modalContent}>
        <div className={styles.tipsContent}>
          <div className={styles.tipsContentHeader}>
            <img className={styles.tipsContentHeaderIcon} src={note} />
            <div className={styles.tipsContentHeaderDesc}>{planTitle}</div>
          </div>
          <div className={styles.tipsContentBody}>{planTips}</div>
        </div>
        {planCards.map(renderCardItem)}
      </div>
    );
  };

  const getFooterContent = () => {
    const handleConfirm = () => {
      onConfirm && onConfirm();
    };

    const handleCancel = () => {
      onCancel && onCancel();
    };

    return (
      <div className={styles.modaleButtom}>
        <div
          className={`${styles.buttomBtn} ${styles.buttomBtnPrimary}`}
          onClick={handleConfirm}
        >
          仍要提前还款
        </div>
        <div
          className={`${styles.buttomBtn} ${styles.buttomBtnCancel}`}
          onClick={handleCancel}
        >
          我再想想
        </div>
      </div>
    );
  };

  return (
    <Dialog
      visible={visible}
      maskClosable
      header={getHeaderContent(modalHeaderTitle)}
      footer={getFooterContent()}
      dialogWrapperCls={styles.modalWrapper}
      dialogContentCls={styles.dialogContent}
      dialogBodyCls={styles.dialogBody}
      stopScroll
    >
      {getBodyContent({
        planTitle: repayPlanTitle,
        planTips: repayPlanTips,
        planCards: cardItems,
      })}
    </Dialog>
  );
}

export default UnUsedCouponSettleModal;
