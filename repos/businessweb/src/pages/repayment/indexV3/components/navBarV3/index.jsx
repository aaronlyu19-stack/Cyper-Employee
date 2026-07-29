import device from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import PropTypes from 'prop-types';
import React, { forwardRef, useEffect, useState } from 'react';

import { customerServiceBlackIcon } from '@/images/commonIcon';
import adaptAPI from '@/lib/adaptAPI';
import { useTrack } from '@/utils';
import { composeParams } from '@/utils/composeParams';

import { arrowLeftBlackIcon } from '../../../img';
import { REPAYMENT_PAGE_TRACK_POINT } from '../../trackPoint';
import styles from './index.less';

const widthRatio = (document.body.clientWidth || 375) / 100;

const getNavHeightAndStatusBarHeight = () => {
  const computedHeight = {
    navHeightInUrl: 125,
    statusBarHeightInUrl: 0,
  };

  if (device.mpaas) {
    const { sh_statusBarHeight, sh_titleBarHeight } = ShuheAPI.allParams();
    const dpi = window.devicePixelRatio;
    let navH = sh_titleBarHeight;
    if (device.ios) {
      // ios 里 sh_titleBarHeight 不等价 dmlife中给的navHeight，需要加上statusBar的高度
      // android的titleBarHeight等价 dmlife中给的navHeight是整个导航栏以上的高度
      navH = sh_statusBarHeight + sh_titleBarHeight;
    }
    // mpaas中的值为真实高度值，需要*dpi，保证最后计算出来和dmlife环境下客户端传的值一致
    computedHeight.navHeightInUrl = navH * dpi;
    computedHeight.statusBarHeightInUrl = sh_statusBarHeight * dpi;
  } else {
    const { navHeight = 125, statusBarHeight = 0 } =
      ShuheAPI.allParams() || ShuheAPI.getUrlParams();
    computedHeight.navHeightInUrl = navHeight;
    computedHeight.statusBarHeightInUrl = statusBarHeight;
  }

  return computedHeight;
};

function NavBar(props, ref) {
  const track = useTrack(REPAYMENT_PAGE_TRACK_POINT.PAGE_NAME);

  const { navHeightInUrl = 125, statusBarHeightInUrl = 0 } =
    getNavHeightAndStatusBarHeight();

  const { navTitle, leftIconClick, rightIconClick } = props;
  const [navBarHeight, setNavBarHeight] = useState(navHeightInUrl);
  const [staBarHeight, setStaBarHeight] = useState(statusBarHeightInUrl);
  const navBarStyle = {
    height: `${(navBarHeight + staBarHeight) / widthRatio}vw`,
  };

  useEffect(() => {
    const dpi = window.devicePixelRatio;
    let navHeight = navHeightInUrl; // 导航栏高度
    let statusBarHeight = statusBarHeightInUrl; // 状态栏高度
    const { p_i: pi = 0 } = composeParams();
    // pi 表示版本号
    // app内全量还款离线包后，这段if可以删除 05/19/2023
    if (
      (device.ios && pi > 1040105) ||
      ((device.android || device.hos) && pi > 111)
    ) {
      if (device.ios) {
        // ios 导航栏高度是包括状态栏高度的，因此去掉这部分高度
        // android 两者的高度已经独立开来，无需处理
        navHeight -= statusBarHeight;
      }
      // 设备为安卓，且在dmlife环境下，将状态栏归零
      if ((device.hos || device.android) && !device.mpaas) {
        statusBarHeight = 0;
      }
    }
    setNavBarHeight(navHeight / dpi);
    setStaBarHeight(statusBarHeight / dpi);
  }, []);

  const handleOnlineCustomer = () => {
    track({
      eventKey: REPAYMENT_PAGE_TRACK_POINT.ONLINE_CONSULTATION_ENTRY_CLICK.key,
      eventType:
        REPAYMENT_PAGE_TRACK_POINT.ONLINE_CONSULTATION_ENTRY_CLICK.type,
      behaviorName:
        REPAYMENT_PAGE_TRACK_POINT.ONLINE_CONSULTATION_ENTRY_CLICK.value(),
    });

    if (rightIconClick) {
      console.log('rightIconClick');
      rightIconClick();
    } else {
      ShuheAPI.openUrl(
        'huanbei://onlineConsult?enterPageId=repayment_index&enterId=1',
      );
    }
  };

  const handleBack = () => {
    if (leftIconClick) {
      console.log('leftIconClick');
      leftIconClick();
    } else {
      adaptAPI.callbackToInvokeModule();
      if (device.android || device.hos) {
        // 兼容前面页面未开启流程时，安卓callbackToInvokeModule无法关闭页面
        ShuheAPI.popWindow();
      }
    }
  };

  useEffect(() => {
    track({
      eventKey:
        REPAYMENT_PAGE_TRACK_POINT.ONLINE_CONSULTATION_ENTRY_EXPOSURE.key,
      eventType:
        REPAYMENT_PAGE_TRACK_POINT.ONLINE_CONSULTATION_ENTRY_EXPOSURE.type,
      behaviorName:
        REPAYMENT_PAGE_TRACK_POINT.ONLINE_CONSULTATION_ENTRY_EXPOSURE.value(),
    });

    // mpaas环境下安卓支持手势退出页面
    if (device.mpaas && (device.android || device.hos)) {
      ShuheAPI.onWindowBack(ShuheAPI.popWindow);
    }
  }, []);

  return (
    <>
      <div ref={ref} className={styles.navBarV3} style={navBarStyle}>
        <div className={styles.navBarWrapper}>
          <div style={{ height: `${staBarHeight / widthRatio}vw` }} />
          <div
            className={styles.navBarContainer}
            style={{ height: `${navBarHeight / widthRatio}vw` }}
          >
            <img
              className={styles.icon}
              src={arrowLeftBlackIcon}
              alt=""
              onClick={handleBack}
            />
            {navTitle || ''}
            <img
              className={styles.icon}
              src={customerServiceBlackIcon}
              alt=""
              onClick={handleOnlineCustomer}
            />
          </div>
        </div>
      </div>
    </>
  );
}

const ForwardedNavBar = forwardRef(NavBar);

ForwardedNavBar.propTypes = {
  navTitle: PropTypes.string,
  leftIconClick: PropTypes.func,
  rightIconClick: PropTypes.func,
};

export default ForwardedNavBar;
