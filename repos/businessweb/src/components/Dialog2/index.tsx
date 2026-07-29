import { useDelayVisible } from '@shuhecomp/hooks';
import React from 'react';
import ReactDOM from 'react-dom';

import { uuid } from '@/pages/tradeRecord/utils';

import styles from './index.less';

interface Props {
  visible?: boolean;
  title?: React.ReactNode;
  content?: React.ReactNode;
  confirmText?: string;
  cancelText?: string;
  showCancelButton?: boolean;
  onConfirm?: () => void;
  onCancel?: () => void;
  customerId?: string;
}

const Dialog2 = (props: Props) => {
  const {
    visible,
    title,
    content,
    confirmText = '确认',
    cancelText = '取消',
    showCancelButton = true,
    onConfirm,
    onCancel,
    customerId,
  } = props;

  const delayVisible = useDelayVisible(!!visible);
  return delayVisible ? (
    <div
      className={`${styles.dialog2} ${
        visible
          ? 'businessweb_customer-fade-in'
          : 'businessweb_customer-fade-out'
      }`}
      data-customer-animation-self-id={customerId}
    >
      <div className={styles.mask} />

      <div className={styles.main}>
        {title ? <div className={styles.title}>{title}</div> : null}

        <div className={styles.content}>{content}</div>

        <div className={styles.buttons}>
          {showCancelButton ? (
            <div className={styles.button} onTouchEnd={onCancel}>
              {cancelText}
            </div>
          ) : null}
          <div
            className={`${styles.button} ${styles.primary}`}
            onTouchEnd={onConfirm}
          >
            {confirmText}
          </div>
        </div>
      </div>
    </div>
  ) : null;
};

export const show = (props: Omit<Props, 'visible'> = {}) => {
  const dialogContainer = document.createElement('div');
  document.body.appendChild(dialogContainer);

  const thisDialogId = uuid();
  const hideDialog = () => {
    ReactDOM.unmountComponentAtNode(dialogContainer!);
    dialogContainer.remove();
  };
  const close = () => {
    // 为实现渐出效果，通过thisModalId 查找对应元素并添加指定类名，并延时卸载指定节点
    try {
      const thisDialog = document.querySelector(
        `[data-customer-animation-self-id="${thisDialogId}"]`,
      );
      if (thisDialog) {
        thisDialog.classList.remove('businessweb_customer-fade-in'); // 移除入场动画类名
        thisDialog.classList.add('businessweb_customer-fade-out');
        setTimeout(() => {
          hideDialog();
        }, 300);
      } else {
        hideDialog();
      }
    } catch (error) {
      hideDialog();
    }
  };

  const {
    title,
    content,
    confirmText,
    cancelText,
    showCancelButton,
    onConfirm,
    onCancel,
  } = props;

  const handleConfirm = () => {
    onConfirm?.();
    close();
  };

  const handleCancel = () => {
    onCancel?.();
    close();
  };

  ReactDOM.unmountComponentAtNode(dialogContainer);
  ReactDOM.render(
    <Dialog2
      visible
      title={title}
      content={content}
      confirmText={confirmText}
      cancelText={cancelText}
      showCancelButton={showCancelButton}
      onConfirm={handleConfirm}
      onCancel={handleCancel}
      customerId={thisDialogId}
    />,
    dialogContainer,
  );
};

Dialog2.show = show;
export default Dialog2;
