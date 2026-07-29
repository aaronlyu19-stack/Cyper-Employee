import device from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import React from 'react';

import { NavigationBar } from '@/components';
import safetyPage1 from '@/pages/dcp/images/safety_page_1.png';
import safetyPage2 from '@/pages/dcp/images/safety_page_2.png';
import safetyPage3 from '@/pages/dcp/images/safety_page_3.png';
import { back, jump } from '@/utils';

const statusImgMap = {
  1: safetyPage1,
  2: safetyPage2,
  3: safetyPage3,
};

// status  1=去申请, 2=审核中， 3=开发中
const App = () => {
  const urlData = ShuheAPI.allParams()?.sh_bizParams || ShuheAPI.getUrlParams();
  const safeStatus = Number(urlData.status || 1);
  const { title } = urlData;
  if (device.weWebview) {
    // 在微信小程序webview环境下设置导航栏title
    // 微信小程序会读取document.title作为导航栏标题
    document.title = title;
  }
  const goApply = (url) => {
    jump(url);
  };
  const onBackClick = () => {
    ShuheAPI.track({ behaviorName: '退出_点击' });
    back();
  };
  const onlineConsult = () => {
    ShuheAPI.track({ behaviorName: '在线客服' });
    jump('huanbei://onlineConsult');
  };

  return (
    <>
      {!device.weWebview && (
        <NavigationBar
          showBackIcon
          onBackClick={onBackClick}
          title={title}
          menus={[
            {
              label: '在线客服',
              onClick: onlineConsult,
            },
          ]}
        />
      )}
      <div className="safety-page">
        <div className="img-box">
          <img src={statusImgMap[safeStatus]} />
        </div>
        {(safeStatus === 2 || safeStatus === 3) && (
          <div className="text-title">
            {safeStatus === 2 ? '系统审核中' : '额度逐步开发中，敬请期待'}
          </div>
        )}
        {urlData.tip && <div className="text-box">{urlData.tip}</div>}
        {safeStatus === 1 && (
          <div className="btn-box">
            <button
              type="button"
              onClick={() => goApply(urlData.buttonJumpUrl)}
            >
              {urlData.buttonName || '去申请'}
            </button>
          </div>
        )}
      </div>
    </>
  );
};

export default App;
