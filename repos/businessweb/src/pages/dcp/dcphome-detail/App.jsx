import { Loading as ApiLoading } from '@shuhecomp/polyfill-js';
import device from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import React, { useEffect, useState } from 'react';

import { NavigationBar } from '@/components';
import { trackWithPageName } from '@/lib/index';
import CircleProgress from '@/pages/dcp/components/CircleProgress';
import {
  back,
  getUrlQueries,
  group,
  jump,
  jumpAndTrack,
  showToast,
} from '@/utils/index';

import { getDetailData } from './services';

// TODO 调试专用代码
// const pu = "6a7962e0-32de-46b1-8105-744b327144c7";

const preCls = 'dcp-detail';

const convertStringToNumber = (money) =>
  money.slice(0, money.lastIndexOf('.')).replace(/,/g, '');

function DetailMain({ detail = {} }) {
  const {
    totalLimit = '',
    remainTotalLimit = '',
    blockLimit = [],
    limitTips = '',
    limitButtonName = '',
    limitButtonUrl = '',
  } = detail;
  const percent =
    convertStringToNumber(remainTotalLimit) /
      convertStringToNumber(totalLimit) || 0;

  const jumpLimit = () => {
    if (!limitButtonUrl) return false;
    ApiLoading.show();
    jumpAndTrack(limitButtonUrl, limitButtonName);
    ApiLoading.hide();
  };

  return (
    <>
      <div className={`${preCls}-main-box`}>
        <div className={`${preCls}-main`}>
          <span className={`${preCls}-main_text text-top`}>剩余总额度(元)</span>
          <span className={`${preCls}-main_total`}>{remainTotalLimit}</span>
          <span className={`${preCls}-main_total_line`} />
          <span
            className={`${preCls}-main_text text-bot ${
              limitTips ? 'text-bot-limit' : ''
            }`}
          >
            {limitTips || `总额度${totalLimit}`}
          </span>
        </div>
      </div>
      <CircleProgress percent={percent} />
      {limitButtonName && (
        <div className={`${preCls}-btn-box`}>
          <button
            type="button"
            onClick={jumpLimit}
            className={`${preCls}-btn-box_limit`}
          >
            {limitButtonName}
          </button>
        </div>
      )}
      <div className={`${preCls}-body`}>
        {blockLimit.map((itm, index) => (
          <div
            key={index}
            className={
              index === blockLimit.length - 1 ? `${preCls}-body_last` : ''
            }
          >
            <div className={`${preCls}-body_title`}>{itm.limitCount}</div>
            <div className={`${preCls}-body_box`}>
              <div className={`${preCls}-body_available`}>
                <span className={`${preCls}-body_available_label`}>
                  <span className={`${preCls}-body_available_label_title`}>
                    {itm.blockAvailableLimitDesc}
                  </span>
                  {itm.expireDate && (
                    <span
                      className={`${preCls}-body_available_label_tip ${
                        itm.theRedTag ? 'red' : ''
                      }`}
                    >
                      {itm.expireDate}
                    </span>
                  )}
                </span>
                <span className={`${preCls}-body_available_val`}>
                  {itm.blockAvailableLimit}
                </span>
              </div>
              <span className={`${preCls}-body_available_line`} />
              {group(itm.blockLimitDetail || [], 2).map((value, id) => (
                <div className={`${preCls}-body_detail`} key={id}>
                  {value.map((itm1, index1) => (
                    <div
                      className={`${preCls}-body_detail_box ${
                        (index1 + 1) % 2 === 0 || value.length < 2
                          ? ''
                          : 'line-right'
                      }`}
                      key={`${id}-${index1}`}
                    >
                      <span className={`${preCls}-body_detail_box_label`}>
                        {itm1.blockLimitLabel}
                      </span>
                      <span className={`${preCls}-body_detail_box_val`}>
                        {itm1.blockLimit}
                      </span>
                    </div>
                  ))}
                </div>
              ))}
            </div>
          </div>
        ))}
      </div>
    </>
  );
}

const App = () => {
  const [detail, setDetail] = useState({});

  useEffect(() => {
    if (device.weWebview) {
      // 在微信小程序webview环境下设置导航栏title
      // 微信小程序会读取document.title作为导航栏标题
      document.title = '额度详情';
    }
    const queryObj = getUrlQueries(location.href);
    const pu = ShuheAPI.allParams().p_u || queryObj.p_u || queryObj.uid;
    getDetailData({ uid: pu })
      .then(({ data }) => {
        setDetail(data);
      })
      .catch(({ message }) => {
        showToast(message || '系统忙不过来了，请稍后重试');
      });
  }, []);

  const onBackClick = () => {
    trackWithPageName({ pageTitle: '额度详情_退出_点击' });
    back();
  };

  const onlineConsult = () => {
    trackWithPageName({ pageTitle: '额度详情_在线客服' });
    jump('huanbei://onlineConsult');
  };

  return (
    <>
      {!device.weWebview && (
        <NavigationBar
          showBackIcon
          onBackClick={onBackClick}
          title="额度详情"
          menus={[
            {
              label: '在线客服',
              onClick: onlineConsult,
            },
          ]}
        />
      )}
      <div className={preCls}>
        {Object.keys(detail).length > 0 && <DetailMain detail={detail} />}
      </div>
    </>
  );
};

export default App;
