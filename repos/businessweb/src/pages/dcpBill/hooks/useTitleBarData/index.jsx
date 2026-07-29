import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { useEffect, useState } from 'react';

import adaptAPI from '@/lib/adaptAPI';
import { composeParams } from '@/utils/composeParams';

import { onTrack } from '../../dcpBillUtils';

const getNavHeightAndStatusBarHeight = () => {
  const computedHeight = {
    navHeightInUrl: 0,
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
    const { navHeight = 0, statusBarHeight = 0 } =
      ShuheAPI.allParams() || ShuheAPI.getUrlParams();
    computedHeight.navHeightInUrl = navHeight;
    computedHeight.statusBarHeightInUrl = statusBarHeight;
  }

  return computedHeight;
};

const dpi = window.devicePixelRatio;

function useTitleBarData() {
  const allParams = composeParams();

  const { p_i: pi = 0 } = allParams;

  const { navHeightInUrl = 0, statusBarHeightInUrl = 0 } =
    getNavHeightAndStatusBarHeight();

  const [titleBarHeight, setTitleBarHeight] = useState(0);
  const [titleBarData, setTitleBarData] = useState({});
  const rightBarItem = {
    label: '其他账单',
    callback: () => {
      onTrack('还享花_我的账单页_其他账单_点击');
      ShuheAPI.openUrl('huanbei://lc/repaymentList');
    },
  };

  useEffect(() => {
    const getTitleBarData = () => {
      let result = {};
      const navHeight = navHeightInUrl;
      let statusBarHeight = device.isInApp ? statusBarHeightInUrl : 0;
      // 这一段儿都是为了兼容app的dmlife环境
      let titleHeight = navHeight;
      if (!device.mpaas) {
        if (
          (device.ios && pi > 1040105) ||
          ((device.android || device.hos) && pi > 111)
        ) {
          if (device.ios) {
            titleHeight = navHeight - statusBarHeight;
            if (device.dmlife) {
              adaptAPI.updateNavigationBar({
                navBarHidden: true,
                showWebFullScreen: true,
              });
            }
          }
          if ((device.android || device.hos) && !device.mpaas) {
            statusBarHeight = 0;
          }
        }
      }
      const navHeightT = device.mpaas ? navHeight : titleHeight;
      result = {
        navHeight,
        statusBarHeight: statusBarHeight / dpi,
        navHeightTruly: navHeightT / dpi,
      };
      return result;
    };

    const result = getTitleBarData();
    if (Object.keys(result).length) {
      const { navHeight, statusBarHeight, navHeightTruly } = result;
      setTitleBarData({
        rightBarItem,
        statusBarHeight,
        navHeight: navHeightTruly,
      });
      setTitleBarHeight(navHeight / dpi);
    } else {
      adaptAPI.updateNavigationBar({ rightBarItem });
    }
  }, []);

  return {
    titleBarData,
    titleBarHeight,
  };
}

export default useTitleBarData;
