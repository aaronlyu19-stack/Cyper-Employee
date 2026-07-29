import { useEffect } from 'react';

import { ModalWrap } from '@/components/NormalModal';
import {
  EVENT_TYPE,
  FLOW_TRACK_EVENTS,
  flowTrack,
  RETENTION_BRANCH,
  TRACK_FIELD,
} from '@/utils/flowTrack';

import { CLOSE_ICON } from '../../../images';
import styles from './style.less';

interface EarlySettleDailogV2Props {
  mountNode: any;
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
  title: string;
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
function EarlySettleDailogV2(props: EarlySettleDailogV2Props) {
  const { mountNode, visible, onCloseDialog, onConfirm, onCancel, DialogData } =
    props;
  const { title, repayCheckCouponUsedPopUp, earlySettlePageType } =
    DialogData || {};
  const {
    couponUsedDesc = '',
    couponName = '',
    couponAmountDesc = '',
    couponTips = '',
    title: couponModalTitle = '',
  } = repayCheckCouponUsedPopUp || {};

  useEffect(() => {
    // 挽留弹窗曝光埋点（有优惠券）
    if (visible) {
      flowTrack({
        eventName: FLOW_TRACK_EVENTS.RETENTION_POPUP_SHOW,
        eventType: EVENT_TYPE.SHOW,
        [TRACK_FIELD.RETENTION_POPUP_TYPE]: earlySettlePageType,
      });
    }
  }, [visible, earlySettlePageType]);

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
            <img className={styles.modalCloseImage} src={CLOSE_ICON} />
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
      // 上报挽留弹窗确认埋点
      flowTrack({
        eventName: FLOW_TRACK_EVENTS.RETENTION_CONFIRM_CLICK,
        eventType: EVENT_TYPE.CLICK,
        [TRACK_FIELD.RETENTION_BRANCH]: RETENTION_BRANCH.COUPON_EXPIRY,
      });
      onConfirm && onConfirm();
    };

    const handleCancel = () => {
      flowTrack({
        eventName: FLOW_TRACK_EVENTS.RETENTION_CANCEL_CLICK,
        eventType: EVENT_TYPE.CLICK,
        [TRACK_FIELD.RETENTION_BRANCH]: RETENTION_BRANCH.COUPON_EXPIRY,
      });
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
    <ModalWrap visible={visible} mountNode={mountNode} type="bottom">
      <div className={styles.dialogContent}>
        {getHeaderContent(title || couponModalTitle)}
        {getBodyContent({
          useDesc: couponUsedDesc,
          name: couponName,
          amountDesc: couponAmountDesc,
          tips: couponTips,
        })}
        {getFooterContent()}
      </div>
    </ModalWrap>
  );
}

export default EarlySettleDailogV2;
