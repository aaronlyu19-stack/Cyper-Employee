import React, { useEffect, useState } from 'react';
import CSSMotion from 'rc-motion';

import Portal from '../Portal';
import Mask from './mask';
import styles from '../index.less';

interface IContainerProps {
  visible: boolean;
  headerNode?: React.ReactNode;
  footerNode?: React.ReactNode;
  children?: React.ReactNode;
  destroyOnClose?: boolean;
  dialogAnimation?: 'zoom' | 'fade' | 'bottom-slide';
  dialogSty?: object;
  dialogClassName?: string;
  dialogBodyClassName?: string;
  onVisibleChanged: (visible: boolean) => void;
}

export default function Container(props: IContainerProps) {
  const { visible = false, headerNode, footerNode, destroyOnClose = false, dialogAnimation = '', dialogSty = {}, dialogClassName = '', dialogBodyClassName = '', onVisibleChanged } = props;

  const getAnimationClass = (action: string) => {
    const className = `dialog-${dialogAnimation}-${action}`;
    return dialogAnimation ? styles[className] : '';
  };

  const renderBodyNode = () => {
    return <div className={`${styles.dialogBody} ${dialogBodyClassName || ''}`}>{props.children}</div>;
  };

  const renderHeaderNode = () => {
    if (headerNode) return headerNode;
    return null;
  };

  const renderFooterNode = () => {
    if (footerNode) return footerNode;
    return null;
  };

  const getDialogClass = (motionClassName: string) => {
    const classNames = [styles.dialogContainer];
    motionClassName && classNames.push(motionClassName);
    dialogClassName && classNames.push(dialogClassName);
    return classNames.join(' ');
  };

  // 弹窗区域禁止事件冒泡
  const hanldeOnClick = (e) => {
    e.stopPropagation();
  };

  return (
    <CSSMotion
      visible={visible}
      // forceRender={destroyOnClose}
      motionName={{
        appear: getAnimationClass('appear'),
        enter: getAnimationClass('enter'),
        leave: getAnimationClass('leave'),
        appearActive: getAnimationClass('appear-active'),
        enterActive: getAnimationClass('enter-active'),
        leaveActive: getAnimationClass('leave-active'),
      }}
      leavedClassName={styles['dialog-hidden']}
      removeOnLeave={destroyOnClose}
      onVisibleChanged={onVisibleChanged}
    >
      {({ className: motionClassName = '', style: motionStyle = {} }) => (
        <div className={getDialogClass(motionClassName)} style={{ ...dialogSty, ...motionStyle }} onClick={hanldeOnClick}>
          {renderHeaderNode()}
          {renderBodyNode()}
          {renderFooterNode()}
        </div>
      )}
    </CSSMotion>
  );
}
