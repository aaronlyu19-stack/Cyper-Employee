import './index.less';

import device from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import PropTypes from 'prop-types';
import React, { useEffect, useState } from 'react';

import adaptAPI from '@/lib/adaptAPI';
import ComponentTrack from '@/lib/component-track/componentTrack';

import { arrowLeftBlackIcon, servicerIcon } from '../../../img';
import { bizTrack } from '../../../util';
import { TabPane, Tabs } from './tabs';

const { onComponentTrack } = ComponentTrack;

const prefixCls = 'nav-bar';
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

function NavBar(props) {
  const { tabKey, onChange, pageName } = props;

  const { p_o: po = 'i', p_i: pi = 0 } =
    ShuheAPI.allParams() || ShuheAPI.getUrlParams();

  const { navHeightInUrl = 125, statusBarHeightInUrl = 0 } =
    getNavHeightAndStatusBarHeight();

  const [navBarHeight, setNavBarHeight] = useState(navHeightInUrl);
  const [staBarHeight, setStaBarHeight] = useState(statusBarHeightInUrl);
  const navBarStyle = {
    height: `${(navBarHeight + staBarHeight) / widthRatio}vw`,
  };

  useEffect(() => {
    const dpi = window.devicePixelRatio;
    let navHeight = navHeightInUrl; // 导航栏高度
    let statusBarHeight = statusBarHeightInUrl; // 状态栏高度
    // po 表示客户端 ios / android
    // pi 表示版本号
    // app内全量还款离线包后，这段if可以删除 05/19/2023
    if ((po === 'i' && pi > 1040105) || (po === 'a' && pi > 111)) {
      // if (device.dmlife) {
      //   const params = ShuheAPI.allParams() || ShuheAPI.getUrlParams();
      //   navHeight = params?.navHeight || navHeightInUrl;
      //   statusBarHeight = params?.statusBarHeight || statusBarHeightInUrl;
      // }
      if (po === 'i') {
        // ios 导航栏高度是包括状态栏高度的，因此去掉这部分高度
        // android 两者的高度已经独立开来，无需处理
        navHeight -= statusBarHeight;
      }
      // 设备为安卓，且在dmlife环境下，将状态栏归零
      if (po === 'a' && !device.mpaas) {
        statusBarHeight = 0;
      }
    }
    setNavBarHeight(navHeight / dpi);
    setStaBarHeight(statusBarHeight / dpi);
  }, [navHeightInUrl, statusBarHeightInUrl]);

  const handleOnChange = (activeKey) => {
    if (tabKey === activeKey) return false;
    onChange(activeKey);
  };

  const handleOnlineCustomer = () => {
    onComponentTrack('click_navigation_go', { buttonText: '在线客服' });
    bizTrack(`${pageName}_在线客服_点击`);
    ShuheAPI.openUrl(
      'huanbei://onlineConsult?enterPageId=repayment_index&enterId=1',
    );
  };

  const handleBack = () => {
    onComponentTrack('click_navigation_back');
    bizTrack(`${pageName}_返回_点击`);
    adaptAPI.callbackToInvokeModule();
    if (device.android || device.hos) {
      console.log('call popWindow V1');
      // 前面页面未开启流程时，安卓callbackToInvokeModule无法关闭页面
      ShuheAPI.popWindow();
    }
  };

  useEffect(() => {
    // mpaas环境下安卓支持手势退出页面
    if (device.mpaas && (device.android || device.hos)) {
      ShuheAPI.onWindowBack(ShuheAPI.popWindow);
    }
  }, []);

  return (
    <React.Fragment>
      <div className={`${prefixCls}`} style={navBarStyle}>
        <div className={`${prefixCls}-wrapper`}>
          {!device.weWebview && !device.taroIframe && (
            <div style={{ height: `${staBarHeight / widthRatio}vw` }} />
          )}
          {(device.weWebview || device.taroIframe) && (
            <div className="divider" />
          )}
          <div
            className="nav-bar-container"
            style={{ height: `${navBarHeight / widthRatio}vw` }}
          >
            {
              // 小程序环境隐藏返回ICON
              !device.weWebview && !device.taroIframe && (
                <img src={arrowLeftBlackIcon} alt="" onClick={handleBack} />
              )
            }
            <Tabs
              defaultActiveKey={tabKey}
              onChange={handleOnChange}
              style={{ margin: '0 auto' }}
            >
              <TabPane key="SEVEN_DAY" tab="7日待还" />
              <TabPane key="TOTAL" tab="全部待还" />
            </Tabs>
            {
              // 小程序环境隐藏在线客服
              !device.weWebview && !device.taroIframe && (
                <img src={servicerIcon} alt="" onClick={handleOnlineCustomer} />
              )
            }
          </div>
        </div>
      </div>
    </React.Fragment>
  );
}

NavBar.propTypes = {
  tabKey: PropTypes.string,
  onChange: PropTypes.func,
  pageName: PropTypes.string,
};

NavBar.defaultProps = {
  tabKey: '',
  pageName: '',
  onChange: () => {},
};

export default NavBar;
