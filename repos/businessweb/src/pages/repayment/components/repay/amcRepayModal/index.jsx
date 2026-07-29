import './index.less';

import PropTypes from 'prop-types';
import { useCallback, useEffect, useMemo, useRef, useState } from 'react';

import Dialog from '@/components/Dialog';
import { closeCyanIcon } from '@/pages/repayment/img/index';

const prefixCls = 'amc-bottom-popup';

const delayTime = 3000;

const AmcRepayModal = (props) => {
  const {
    visible,
    amcPopupInfo,
    onCancel,
    onConfirm,
    autoConfirm = true,
  } = props;
  const {
    title,
    subTitle,
    content,
    positiveInfo,
    autoConfirmDelayTime = delayTime,
  } = amcPopupInfo || {};
  const { title: pendingTitle, description, amount } = content || {};
  const timer = useRef(null);
  const timeInterval = useRef(null);

  const delayCount = useMemo(() => {
    return autoConfirmDelayTime / 1000;
  }, [autoConfirmDelayTime]);

  const [countDown, setCountDown] = useState(delayCount);

  const clearTimer = useCallback(() => {
    setCountDown(delayCount);
    clearTimeout(timer.current);
    clearInterval(timeInterval.current);
  }, [delayCount]);

  const startTimer = useCallback(() => {
    clearTimer();
    if (autoConfirm) {
      timer.current = setTimeout(() => {
        onConfirm?.();
      }, autoConfirmDelayTime);
      timeInterval.current = setInterval(() => {
        setCountDown((prev) => prev - 1);
      }, 1000);
    }
  }, [autoConfirm, autoConfirmDelayTime, clearTimer, onConfirm]);

  useEffect(() => {
    if (visible) {
      startTimer();
    }
    return () => {
      clearTimer();
    };
  }, [clearTimer, startTimer, visible]);

  const clickClose = () => {
    clearTimer();
    onCancel?.();
  };
  const clickConfirm = () => {
    clearTimer();
    onConfirm?.();
  };

  return (
    <Dialog
      // 配置
      visible={visible}
      mask
      maskClosable={false}
      destroyOnClose
      dialogAnimation="bottom-slide"
      markAnimation="fade"
      headerNode={null}
      dialogClassName={`${prefixCls}-modalContainer`}
      dialogWrapClassName={`${prefixCls}-modalWrap`}
    >
      <div className={`${prefixCls}`}>
        <div className={`${prefixCls}-header`}>
          <img
            alt=""
            src={closeCyanIcon}
            className={`${prefixCls}-header_close`}
            onClick={clickClose}
          />
        </div>
        <div className={`${prefixCls}-title`}>{title}</div>
        <div className={`${prefixCls}-subTitle`}>{subTitle}</div>
        <div className={`${prefixCls}-content`}>
          <div className={`${prefixCls}-content-left`}>
            <div className={`${prefixCls}-content-left-title`}>
              {pendingTitle}
            </div>
            <div className={`${prefixCls}-content-left-desc`}>
              {description}
            </div>
          </div>
          <div className={`${prefixCls}-content-right`}>{amount}</div>
        </div>
        <div onClick={clickConfirm} className={`${prefixCls}-footer`}>
          {positiveInfo?.text || '我知道了'}
          {autoConfirm ? `(${countDown}s)` : ''}
        </div>
      </div>
    </Dialog>
  );
};

AmcRepayModal.propTypes = {
  visible: PropTypes.bool,
  amcPopupInfo: PropTypes.shape({
    autoConfirmDelayTime: PropTypes.number,
    title: PropTypes.string,
    subTitle: PropTypes.string,
    content: PropTypes.shape({
      title: PropTypes.string,
      description: PropTypes.string,
      amount: PropTypes.string,
    }),
    submitData: PropTypes.shape({
      repaymentList: PropTypes.arrayOf(
        PropTypes.shape({
          stageNo: PropTypes.number,
          orderNo: PropTypes.string,
          pendingNo: PropTypes.string,
        }),
      ),
      totalAmount: PropTypes.number,
    }),
    positiveInfo: PropTypes.shape({
      text: PropTypes.string,
    }),
  }), // 允许 null/undefined，不设置为 required
  onCancel: PropTypes.func,
  onConfirm: PropTypes.func,
  autoConfirm: PropTypes.bool,
};

export default AmcRepayModal;
