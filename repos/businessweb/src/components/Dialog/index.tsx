import React, { useEffect, useState } from 'react';

import { Container, Mask } from './componets';
import styles from './index.less';
import Portal from './Portal';
// import { removeFocus } from '@/utils';

// import { Dialog as DialogCom } from '@shuhecomp/mobile-plus';
// import React from 'react';

/**
 * *****注意： 要使用Dialog组件，请使用'@shuhecomp/mobile-plus'组件库内的Dialog组件，功能与此组件一致(有部分参数略有差异);
 *            此处组件也将替换为组件库内Dialog，此处仅为兼容旧代码（差异参数可参考'使用组件库内Dialog逻辑'中覆盖的参数名称）
 * *****注意： 此组件为应用内部组件，为了方便统一维护，请使用公共组件库的组件
 * **                 **
 *    **        注意       **
 *       **         注意        **
 *         **           注意        **
 *             **           注意         **
 */

interface IDialogProps {
  // 配置
  // eslint-disable-next-line react/no-unused-prop-types
  prefixCls?: string;
  headerNode?: React.ReactNode;
  footerNode?: React.ReactNode;
  children?: React.ReactNode;
  visible: boolean;
  mask?: boolean; // 是否显示蒙层
  maskClosable?: boolean; // 点击蒙层时是否关闭 dialog
  mountNode?: HTMLElement; // 设置挂载节点
  destroyOnClose?: boolean; // 关闭时 卸载body
  // 动画表现： 缩放/淡入淡出/底部滑入滑出
  dialogAnimation?: 'zoom' | 'fade' | 'bottom-slide';
  markAnimation?: 'zoom' | 'fade' | 'bottom-slide';
  dialogSty?: object;
  dialogClassName?: string;
  dialogWrapClassName?: string;
  dialogBodyClassName?: string;
  forceRender?: boolean; // 是否强制刷新整个dialog

  // 操作
  onClose?: () => void;
  markClassName?: string;
}

export default function Dialog(props: IDialogProps) {
  const {
    headerNode,
    footerNode,
    visible,
    mask = true,
    maskClosable,
    mountNode,
    onClose,
    markAnimation,
    destroyOnClose,
    dialogAnimation,
    dialogSty,
    dialogClassName,
    dialogWrapClassName,
    dialogBodyClassName,
    forceRender,
    markClassName,
  } = props;

  /* 使用组件库内Dialog逻辑 ↓ */
  /*
  console.log('new dialog');
  return <DialogCom {...props} mask={mask} maskAnimation={markAnimation} onMaskClick={onClose} maskClassName={markClassName}/>
  */
  /* 使用组件库内Dialog逻辑 ↑ */

  const [animationVisible, setAnimationVisible] = useState(visible);

  // useEffect(() => {
  //   visible && removeFocus();
  // }, [visible]);

  useEffect(() => {
    if (visible) setAnimationVisible(true);
  }, [visible]);

  const handleOnClose = () => {
    onClose && onClose();
  };

  const handleOnClickMark = (e) => {
    maskClosable && handleOnClose();
  };

  const handleOnVisibleChanged = (newVisible: boolean) => {
    if (newVisible === false) setAnimationVisible(false);
  };

  return (
    <Portal visible={visible} mountNode={mountNode} forceRender={forceRender}>
      <div className={styles.dialogRoot} role="dialog">
        <Mask
          markClassName={markClassName}
          visible={mask && visible}
          markAnimation={markAnimation}
        />
        <div
          className={`${styles.dialogWrap} ${dialogWrapClassName || ''}`}
          onClick={handleOnClickMark}
          style={animationVisible ? {} : { display: 'none' }}
        >
          <Container
            visible={visible}
            destroyOnClose={destroyOnClose}
            headerNode={headerNode}
            footerNode={footerNode}
            dialogAnimation={dialogAnimation}
            dialogSty={dialogSty}
            dialogClassName={dialogClassName}
            dialogBodyClassName={dialogBodyClassName}
            onVisibleChanged={handleOnVisibleChanged}
          >
            {props.children}
          </Container>
        </div>
      </div>
    </Portal>
  );
}
