import './style.less';

import device from '@shuhejs/device';
import React, { useEffect } from 'react';

import { NavigationBar } from '@/components';
import { EVENT_TYPE } from '@/constant';
import fallbackPage from '@/pages/dcp/images/fallback_page.png';
import { back, jump, useTrack } from '@/utils';

import { EVENT_KEY } from './constants';

const App = () => {
  const track = useTrack('还享花-通用安全页');

  const onBackClick = () => {
    track({
      behaviorName: `退出_点击`,
      eventKey: EVENT_KEY.PAGE_EXIT_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
    back();
  };

  const onDownload = () => {
    track({
      behaviorName: `立即下载_点击`,
      eventKey: EVENT_KEY.DOWNLOAD_BTN_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
    jump('/hbzc/dl?channel=wechat');
  };

  useEffect(() => {
    if (device.weWebview) {
      // 在微信小程序webview环境下设置导航栏title
      // 微信小程序会读取document.title作为导航栏标题
      document.title = '还享花';
    }
    track({
      behaviorName: `⻚⾯曝光`,
      eventKey: EVENT_KEY.PAGE_EXPLOSURE,
      eventType: EVENT_TYPE.EXPLOSURE,
    });
  }, []);

  const onLineConsult = () => jump('huanbei://onlineConsult');
  return (
    <>
      {!device.weWebview && (
        <NavigationBar showBackIcon onBackClick={onBackClick} title="还享花" />
      )}
      <div className="fallback-page">
        <div className="img-box">
          <img src={fallbackPage} />
        </div>
        <div className="text-box">
          很抱歉因功能限制暂时无法在微信内完成激活，请至应用市场下载我们的“还呗”App继续激活使用
        </div>
        {!device.weWebview && (
          <button type="button" className="download-btn" onClick={onDownload}>
            立即下载
          </button>
        )}
        {device.weWebview && (
          // 微信小程序中安全页按钮显示联系在线客服
          <button
            type="button"
            className="download-btn"
            onClick={onLineConsult}
          >
            联系在线客服
          </button>
        )}
      </div>
    </>
  );
};

export default App;
