import React, { useEffect, useState } from 'react';
import CSSMotion from 'rc-motion';

import styles from '../index.less';

interface IMaskProps {
  visible: boolean;
  markAnimation?: 'zoom' | 'fade' | 'bottom-slide';
  markClassName?: string;
  markStyle?: object;
}

export default function Mask(props: IMaskProps) {
  const { visible, markClassName, markStyle = {}, markAnimation } = props;

  const getAnimationClass = (action: string) => {
    const className = `dialog-${markAnimation}-${action}`;
    return markAnimation ? styles[className] : '';
  };

  const getMarkClass = (motionClassName: string) => {
    const classNames = [styles.dialogMark];
    motionClassName && classNames.push(motionClassName);
    markClassName && classNames.push(markClassName);
    return classNames.join(' ');
  };

  return (
    <CSSMotion
      visible={visible}
      motionName={{
        appear: getAnimationClass('appear'),
        enter: getAnimationClass('enter'),
        leave: getAnimationClass('leave'),
        appearActive: getAnimationClass('appear-active'),
        enterActive: getAnimationClass('enter-active'),
        leaveActive: getAnimationClass('leave-active'),
      }}
      removeOnLeave={false}
      leavedClassName={styles['dialog-hidden']}
    >
      {({ className: motionClassName = '', style: motionStyle }) => <div className={getMarkClass(motionClassName)} style={{ ...markStyle, ...motionStyle }}></div>}
    </CSSMotion>
  );
}
