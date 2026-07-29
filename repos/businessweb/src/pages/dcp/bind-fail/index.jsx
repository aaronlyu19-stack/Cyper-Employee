import './style.less';

import device from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { useCallback, useEffect, useState } from 'react';

import { NavigationBar } from '@/components';
import { EVENT_TYPE } from '@/constant';
import {
  back,
  jump,
  showToast,
  useTrack as generateTrack,
} from '@/utils/index';

import { EVENT_KEY } from './constants';
import Api from './services';

const BindFail = () => {
  const track = useCallback(
    generateTrack('还享花-引导绑卡-绑卡失败说明页_H5'),
    [],
  );

  const [dataInfo, setDataInfo] = useState();

  useEffect(() => {
    if (device.weWebview) {
      // 在微信小程序webview环境下设置导航栏title
      // 微信小程序会读取document.title作为导航栏标题
      document.title = '绑定失败';
    }
    track({
      behaviorName: `⻚⾯曝光`,
      eventKey: EVENT_KEY.PAGE_EXPLOSURE,
      eventType: EVENT_TYPE.EXPLOSURE,
    });

    const urlData =
      ShuheAPI.allParams()?.sh_bizParams || ShuheAPI.getUrlParams();
    const { payChannel } = urlData;

    const getData = () => {
      Api.getBindFail({ payChannel })
        .then((res) => {
          if (res.data.failBindInfos) {
            setDataInfo(res.data.failBindInfos);
          }
        })
        .catch((err) => {
          showToast(err.message);
        });
    };

    getData();
  }, [track]);

  const onBackClick = () => {
    track({
      behaviorName: `退出_点击`,
      eventKey: EVENT_KEY.BACK_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
    ShuheAPI.interceptPageClose(true);
    ShuheAPI.interceptPageClose(false);
    // jump('huanbei://enjoyPayHomeNew?__popToRoot=1');
    back();
  };

  const renderFailPageContent = (pageData) => {
    if (!pageData) {
      return null;
    }

    const jumpUrl = (link) => {
      jump(link);
    };

    const renderPageInfos = (item, index) => (
      <div key={index}>
        <p className="title">{item.title}</p>
        <p className="desc">{item.message}</p>
        <p className="btn">
          <span
            onClick={() => {
              const _mdArr = [
                EVENT_KEY.FIND_PHONE_CLICK,
                EVENT_KEY.CONSULT_CLICK,
              ];
              track({
                behaviorName: `${item.jumpName}_点击`,
                eventKey: _mdArr[index],
                eventType: EVENT_TYPE.CLICK,
              });
              jumpUrl(item.jumpUrl);
            }}
          >
            {item.jumpName}
          </span>
        </p>
        {Number(index) + 1 !== pageData.length ? (
          <div className="line-box" />
        ) : null}
      </div>
    );

    return pageData.map(renderPageInfos);
  };

  return (
    <>
      {!device.weWebview && !device.taroIframe && (
        <NavigationBar
          showBackIcon
          onBackClick={onBackClick}
          title="绑定失败"
        />
      )}
      <div className="bind-fail">{renderFailPageContent(dataInfo)}</div>
    </>
  );
};

export default BindFail;
