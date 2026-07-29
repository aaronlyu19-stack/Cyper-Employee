// import Taro from '@tarojs/taro';
import React, { ReactNode, useMemo } from 'react';

import ScrollView from '../ScrollView';
import styles from './index.less';

interface IDialogProps {
  visible: boolean;
  mask?: boolean; // 是否显示蒙层
  maskClosable?: boolean; // 点击蒙层时是否关闭 dialog
  customNavBar?: boolean; // 当前页面是否是自定义导航栏（自定义导航栏会导致 Dialog fixed 定位时位置偏上，需要做校准）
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

export default function Dialog(props: IDialogProps) {
  const {
    visible = false,
    mask = true,
    maskClosable = false,
    customNavBar = false,
    grayTheme = false,
    header,
    footer,
    dialogWrapperCls,
    dialogContentCls,
    dialogBodyCls,
    stopScroll = false,
    onClose,
  } = props;

  const dialogContentStyle = useMemo(() => {
    if (customNavBar) {
      let navBarHeight;
      try {
        // TODO: 替换 taro 获取系统信息
        // const { statusBarHeight = 0 } = Taro.getSystemInfoSync();
        // const menuButtonInfo = Taro.getMenuButtonBoundingClientRect();

        const statusBarHeight = 0; // 临时方案
        const menuButtonInfo = { top: 0, height: 0 }; // 临时方案
        navBarHeight =
          (menuButtonInfo.top - statusBarHeight) * 2 +
          menuButtonInfo.height +
          statusBarHeight;

        if (navBarHeight < 60 || navBarHeight > 90) {
          navBarHeight = 60;
        }
      } catch (e) {
        navBarHeight = 60;
      }
      return { transform: `translateY(${navBarHeight / 2}px)` };
    } else {
      return {};
    }
  }, [customNavBar]);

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

    return (
      <ScrollView scrollY className={setDialogBodyCls()}>
        {props.children}
      </ScrollView>
    );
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
  };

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
          <div
            className={setDialogContentCls()}
            style={dialogContentStyle}
            onClick={handleClickContent}
          >
            {renderHeader()}
            {renderBody()}
            {renderFooter()}
          </div>
        </div>
      )}
    </div>
  );
}
