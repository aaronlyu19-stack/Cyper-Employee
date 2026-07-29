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
import { credit, gift, note, quota } from '../imgs';
import styles from './style.less';

interface EarlySettleDailogV1Props {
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
function EarlySettleDailogV1(props: EarlySettleDailogV1Props) {
  const { mountNode, visible, onCloseDialog, onConfirm, onCancel, DialogData } =
    props;
  const { title, repayCheckCouponPopUp, earlySettlePageType } =
    DialogData || {};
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
            <img className={styles.modalCloseImage} src={CLOSE_ICON} />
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
      // 上报挽留弹窗确认埋点
      flowTrack({
        eventName: FLOW_TRACK_EVENTS.RETENTION_CONFIRM_CLICK,
        eventType: EVENT_TYPE.CLICK,
        [TRACK_FIELD.RETENTION_BRANCH]: RETENTION_BRANCH.NORMAL,
      });
      onConfirm && onConfirm();
    };

    const handleCancel = () => {
      // 上报挽留弹窗取消埋点
      flowTrack({
        eventName: FLOW_TRACK_EVENTS.RETENTION_CANCEL_CLICK,
        eventType: EVENT_TYPE.CLICK,
        [TRACK_FIELD.RETENTION_BRANCH]: RETENTION_BRANCH.NORMAL,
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

  useEffect(() => {
    // 挽留弹窗曝光埋点（无优惠券）
    if (visible) {
      flowTrack({
        eventName: FLOW_TRACK_EVENTS.RETENTION_POPUP_SHOW,
        eventType: EVENT_TYPE.SHOW,
        [TRACK_FIELD.RETENTION_POPUP_TYPE]: earlySettlePageType,
      });
    }
  }, [visible, earlySettlePageType]);

  return (
    <ModalWrap visible={visible} mountNode={mountNode} type="bottom">
      <div className={styles.dialogContent}>
        {getHeaderContent(title || modalHeaderTitle)}
        {getBodyContent({
          planTitle: repayPlanTitle,
          planTips: repayPlanTips,
          planCards: cardItems,
        })}
        {getFooterContent()}
      </div>
    </ModalWrap>
  );
}

export default EarlySettleDailogV1;
