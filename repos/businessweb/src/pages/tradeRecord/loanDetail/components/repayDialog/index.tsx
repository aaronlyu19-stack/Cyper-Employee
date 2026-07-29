import { useEffect } from 'react';

import { ModalWrap } from '@/components/NormalModal';
import { composeParams } from '@/utils/composeParams';
import {
  EVENT_TYPE,
  FLOW_TRACK_EVENTS,
  flowTrack,
  TRACK_FIELD,
} from '@/utils/flowTrack';

import styles from './style.less';

const formatRichText = (text: any) => {
  return text;
};

export interface RepayDialogProps {
  visible: boolean;
  // 传递过来的数据源
  data: popInfo;
  // 双按钮的左边点击回调 当数据为一个的时候 就是单按钮
  onDoubleBtnLeftCLick?: () => void;
  // 双按钮的右边点击回调
  onDoubleBtnRightCLick?: () => void;
  mountNode?: any;
}

interface popInfo {
  title?: string;
  backgroundImageUrl?: string;
  message?: string;
  orderDesc?: string;
  positiveInfo?: actionData;
  negativeInfo?: actionData;
}

interface actionData {
  action?: string;
  text?: string;
}

const RepayDialog = (props: RepayDialogProps) => {
  const {
    mountNode,
    visible,
    data,
    onDoubleBtnLeftCLick,
    onDoubleBtnRightCLick,
  } = props;
  const dataInfo: popInfo = data;

  useEffect(() => {
    // 审核弹窗曝光埋点
    if (visible) {
      // 判断弹窗类型：有 SUBMIT_AUDIT action 说明是提交审核弹窗，否则是审核中弹窗
      const hasSubmitAction =
        dataInfo?.positiveInfo?.action === 'SUBMIT_AUDIT' ||
        dataInfo?.negativeInfo?.action === 'SUBMIT_AUDIT';
      const auditingPopupType = hasSubmitAction
        ? 'submit_audit'
        : 'auditing_result';

      const { p_u: uid } = composeParams();
      flowTrack({
        eventName: FLOW_TRACK_EVENTS.AUDIT_POPUP_SHOW,
        eventType: EVENT_TYPE.SHOW,
        uid,
        [TRACK_FIELD.AUDITING_POPUP_TYPE]: auditingPopupType,
      });
    }
  }, [visible, dataInfo]);

  // 有几个按钮
  // positiveInfo是右侧
  let length = 1;
  if (dataInfo.negativeInfo?.text && dataInfo.positiveInfo?.text) {
    length = 2;
  }

  const onDoubleBtnLeftCLickMethod = () => {
    onDoubleBtnLeftCLick?.();
  };

  const onDoubleBtnRightCLickMethod = () => {
    onDoubleBtnRightCLick?.();
  };

  return (
    <ModalWrap visible={visible} mountNode={mountNode} type="bottom">
      <div className={styles.modalWrapper}>
        <div className={styles.contentGroup}>
          {/* 图片 */}
          <img className={styles.img} src={dataInfo.backgroundImageUrl} />
          {/* 标题 */}
          <div
            className={styles.title}
            dangerouslySetInnerHTML={{
              __html: formatRichText(dataInfo.title),
            }}
          />
          {/* messgae 1 */}
          <div
            className={styles.message1}
            dangerouslySetInnerHTML={{
              __html: formatRichText(dataInfo.message),
            }}
          />
          {/* messgae 2 */}
          {dataInfo.orderDesc && (
            <div
              className={styles.message2}
              dangerouslySetInnerHTML={{
                __html: formatRichText(dataInfo.orderDesc),
              }}
            />
          )}

          {/* 底部一个按钮 */}
          {length == 1 && (
            <div className={styles.btnSingleContainer}>
              {/* 一个按钮 */}
              <span
                className={styles.btnSingle}
                onClick={onDoubleBtnLeftCLickMethod}
              >
                {' '}
                {dataInfo.positiveInfo?.text || '我知道了'}{' '}
              </span>
            </div>
          )}

          {/* 底部两个个按钮 */}
          {length == 2 && (
            <div className={styles.btnGroup}>
              {/* 左按钮 */}
              <span
                className={styles.btnLeft}
                onClick={onDoubleBtnLeftCLickMethod}
              >
                {' '}
                {dataInfo.negativeInfo?.text}{' '}
              </span>
              {/* 右按钮 */}
              <span
                className={styles.btnRight}
                onClick={onDoubleBtnRightCLickMethod}
              >
                {' '}
                {dataInfo.positiveInfo?.text || '我知道了'}{' '}
              </span>
            </div>
          )}
        </div>
      </div>
    </ModalWrap>
  );
};

export default RepayDialog;
