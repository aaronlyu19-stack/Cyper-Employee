import { setStyle } from '@shuhejs/utils';
import React, { ReactNode, useEffect } from 'react';

import styles from './index.less';

let scrollTop = 0;
export interface IDialogProps {
  visible: boolean;
  mask?: boolean; // 是否显示蒙层
  maskClosable?: boolean; // 点击蒙层时是否关闭 dialog
  grayTheme?: boolean; // 是否展示黑白主图
  header?: React.ReactNode | string;
  footer?: React.ReactNode | string;
  dialogWrapperCls?: string;
  dialogContentCls?: string;
  dialogBodyCls?: string;
  stopScroll?: boolean; // 禁止弹窗滑动
  children?: ReactNode;
  // 操作
  onClose?: () => void;
}

const Dialog = (props: IDialogProps) => {
  const {
    visible = false,
    mask = true,
    maskClosable = false,
    grayTheme = false,
    header,
    footer,
    dialogWrapperCls,
    dialogContentCls,
    dialogBodyCls,
    stopScroll = false,
    onClose,
  } = props;

  const renderHeader = () => {
    if (header) return header;
    return null;
  };

  const renderBody = () => {
    const setDialogBodyCls = () => {
      const cls = [styles.dialogBody];
      dialogBodyCls && cls.push(dialogBodyCls);
      return cls.join(' ');
    };

    return <div className={setDialogBodyCls()}>{props.children}</div>;
  };

  const renderFooter = () => {
    if (footer) return footer;
    return null;
  };

  const handleClickWrapper = () => {
    console.log('handleClickWrapper Close Mask');
    maskClosable && onClose?.();
  };

  const handleClickContent = (e) => {
    // 弹窗区域禁止事件冒泡
    e.stopPropagation();
  };

  const setDialogWrapperCls = () => {
    const cls = [styles.dialogWrapper];

    dialogWrapperCls && cls.push(dialogWrapperCls);

    return cls.join(' ');
  };

  const setDialogContentCls = () => {
    const cls = [styles.dialogContent];

    dialogContentCls && cls.push(dialogContentCls);

    return cls.join(' ');
  };

  const handleTouchMove = (e) => {
    // 当cms popup类型为图片时，禁止事件以阻止滚动穿透
    if (stopScroll) {
      e.preventDefault();
    }
    // 弹窗区域禁止滑动事件冒泡
    // e.stopPropagation();
  };

  useEffect(() => {
    const allowBodyScrolling = () => {
      setStyle(document.body, { top: '0px' });
      document.body.classList.remove(styles.pageHidden);
      if (scrollTop) {
        if (document.scrollingElement) {
          document.scrollingElement.scrollTop = scrollTop;
        } else {
          document.body.scrollTop = scrollTop;
          document.documentElement.scrollTop = scrollTop;
        }
        scrollTop = 0;
      }
    };

    const forbidBodyScrolling = () => {
      if (document.scrollingElement) {
        scrollTop = document.scrollingElement.scrollTop;
      } else {
        scrollTop = Math.max(
          window.pageYOffset,
          document.documentElement.scrollTop,
          document.body.scrollTop,
        );
      }

      setStyle(document.body, { top: `${-scrollTop}px` });
      document.body.classList.add(styles.pageHidden);
    };

    visible ? forbidBodyScrolling() : allowBodyScrolling();
  }, [visible]);

  return (
    <div
      className={styles.dialog}
      style={{ visibility: visible ? 'initial' : 'hidden' }}
    >
      {mask && <div className={[styles.dialogMask].join(' ')} />}
      {visible && (
        <div
          className={setDialogWrapperCls()}
          style={grayTheme ? { filter: 'grayscale(100%)' } : {}} // 由于设置 filter: grayscale(100%) 会影响到 fixed 布局，不能在顶层设置，此处 Dialog 中单独设置
          onClick={handleClickWrapper}
          onTouchMove={handleTouchMove}
        >
          <div className={setDialogContentCls()} onClick={handleClickContent}>
            {renderHeader()}
            {renderBody()}
            {renderFooter()}
          </div>
        </div>
      )}
    </div>
  );
};

export default Dialog;
