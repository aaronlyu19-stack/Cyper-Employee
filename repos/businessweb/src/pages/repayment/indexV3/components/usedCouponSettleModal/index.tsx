import { modalCloseIcon } from '../../imgs';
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
  repayCheckCouponUsedPopUp: RepayCheckCouponUsedPopUpData;
  // 提前还款弹窗类型。用于区分不同类型的弹窗，埋点用
  earlySettlePageType?: string;
}

interface RepayCheckCouponUsedPopUpData {
  couponName: string;
  couponAmountDesc: string;
  couponTips: string;
  couponUsedDesc: string;
  title: string;
}

// 还款拦截弹窗已使用优惠券
function UsedCouponSettleModal(props: EarlySettleDailogV1Props) {
  const { visible, onCloseDialog, onConfirm, onCancel, DialogData } = props;
  const { repayCheckCouponUsedPopUp } = DialogData || {};
  const {
    couponUsedDesc = '',
    couponName = '',
    couponAmountDesc = '',
    couponTips = '',
    title: couponModalTitle = '',
  } = repayCheckCouponUsedPopUp || {};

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

  const getBodyContent = ({
    useDesc = '',
    name = '',
    amountDesc = '',
    tips = '',
  }) => {
    return (
      <div className={styles.modalContent}>
        {useDesc && <div className={styles.headerContent}>{useDesc}</div>}
        {name && (
          <div className={styles.couponBox}>
            <div className={styles.couponDescStyl}>{name}</div>
          </div>
        )}
        <div className={styles.footerContent}>
          {amountDesc && (
            <div
              className={styles.couponAmountDescStyl}
              dangerouslySetInnerHTML={{ __html: amountDesc }}
            />
          )}
          {tips && <div className={styles.couponTipsStyl}>{tips}</div>}
        </div>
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
      header={getHeaderContent(couponModalTitle)}
      footer={getFooterContent()}
      dialogWrapperCls={styles.modalWrapper}
      dialogContentCls={styles.dialogContent}
    >
      {getBodyContent({
        useDesc: couponUsedDesc,
        name: couponName,
        amountDesc: couponAmountDesc,
        tips: couponTips,
      })}
    </Dialog>
  );
}

export default UsedCouponSettleModal;
