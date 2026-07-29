import React from 'react';

import styles from './index.less';

interface IModalProps {
  visible: boolean;
  mask?: boolean; // 是否显示蒙层
  maskClosable?: boolean; // 点击蒙层时是否关闭 dialog
  title?: React.ReactNode | string;
  content?: React.ReactNode | string;
  showCancel?: boolean;
  cancelText?: string;
  confirmText?: string;

  modalWrapperCls?: string;
  modalTitleCls?: string;
  modalBodyCls?: string;
  modalContentCls?: string;
  cancelBtnCls?: string;
  okBtnCls?: string;

  onCancel?: () => void;
  onOk?: () => void;
}

function Modal(props: IModalProps) {
  const {
    visible = false,
    mask = true,
    maskClosable = false,
    title,
    content,
    showCancel,
    cancelText,
    confirmText,
    modalWrapperCls,
    modalContentCls,
    modalTitleCls,
    modalBodyCls,
    cancelBtnCls,
    okBtnCls,
    onCancel,
    onOk,
  } = props;

  const renderTitle = () => {
    if (title === undefined || title === null) return;

    const getModalTitleCls = () => {
      const cls = [styles.title];
      modalTitleCls && cls.push(modalTitleCls);
      return cls.join(' ');
    };

    return <div className={getModalTitleCls()}>{title}</div>;
  };

  const renderContent = () => {
    const getModalContentCls = () => {
      const cls = [styles.modalContent];
      modalContentCls && cls.push(modalContentCls);
      return cls.join(' ');
    };

    return (
      <div className={getModalContentCls()}>
        {content === undefined ? props.children : content}
      </div>
    );
  };

  const renderFooter = () => {
    return (
      <div className={styles.footer}>
        {showCancel && (
          <div className={getCancelBtnCls()} onClick={onCancel}>
            {cancelText !== undefined ? cancelText : '取消'}
          </div>
        )}
        <div className={getOkBtnCls()} onClick={onOk}>
          {confirmText !== undefined ? confirmText : '确定'}
        </div>
      </div>
    );
  };

  const handleClickWrapper = () => {
    console.log('handleClickWrapper Close Mask');
    maskClosable && onCancel?.();
  };

  const handleClickBody = (e) => {
    // 弹窗区域禁止事件冒泡
    e.stopPropagation();
  };

  const getModalWrapperCls = () => {
    const cls = [styles.modalWrapper];
    modalWrapperCls && cls.push(modalWrapperCls);

    return cls.join(' ');
  };

  const getModalBodyCls = () => {
    const cls = [styles.modalBody];
    modalBodyCls && cls.push(modalBodyCls);

    return cls.join(' ');
  };

  const getCancelBtnCls = () => {
    const cls = [styles.cancelBtn];
    cancelBtnCls && cls.push(cancelBtnCls);

    return cls.join(' ');
  };

  const getOkBtnCls = () => {
    const cls = [styles.okBtn];
    okBtnCls && cls.push(okBtnCls);

    return cls.join(' ');
  };

  return visible ? (
    <div
      className={styles.modal}
      style={{ visibility: visible ? 'initial' : 'hidden' }}
    >
      {mask && <div className={[styles.modalMask].join(' ')} />}
      {visible && (
        <div className={getModalWrapperCls()} onClick={handleClickWrapper}>
          <div className={getModalBodyCls()} onClick={handleClickBody}>
            {renderTitle()}
            {renderContent()}
            {renderFooter()}
          </div>
          <div className={styles.safearea} />
        </div>
      )}
    </div>
  ) : null;
}

export default Modal;
