import device from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import React, { useEffect, useState } from 'react';

import { NavigationBar } from '@/components';
import { EVENT_TYPE } from '@/constant';
import openError from '@/pages/dcp/images/open-error.png';
import { nextStep } from '@/pages/dcp/lib/nextStep';
import { jump, jumpHome, showToast, useTrack } from '@/utils/index';

// import Dialog from '../components/Dialog';
import EVENT_KEY from './constants/eventKey';
import Api from './services';

const App = () => {
  const track = useTrack('还享花-开户-结果页_开户失败_H5');

  const [dataObj, setDataObj] = useState();
  // const [isDialog, setIsDialog] = useState(false);
  // const [dialogInfo, setDialogInfo] = useState();
  const urlData = ShuheAPI.allParams()?.sh_bizParams || ShuheAPI.getUrlParams();

  const [btnData, setBtnData] = useState();

  const getInfo = () => {
    Api.getOpenError()
      .then((res) => {
        setDataObj(res.data.failOpenInfo);
        const _res = res.data.failOpenInfo;
        if (
          _res &&
          _res.bottomButton &&
          (_res.bottomButton.positiveInfo || _res.bottomButton.negativeInfo)
        ) {
          setBtnData(
            _res.bottomButton.positiveInfo || _res.bottomButton.negativeInfo,
          );
        }
      })
      .catch((err) => {
        showToast(err.message);
      });
  };
  const applyBtn = (obj) => {
    track({
      behaviorName: `${obj.text}_点击`,
      eventKey: EVENT_KEY.BUTTON_BTN_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
    if (obj.openAccount) {
      preOpen();
    } else {
      jump(obj.url, dataObj);
    }
  };
  const preOpen = () => {
    const params = {
      stepName: dataObj.stepName,
      payChannel: urlData.payChannel,
      openAcctChannel: urlData.openAcctChannel,
      openAcctScene: urlData.openAcctScene,
    };
    Api.getLeadBtn(params)
      .then((res) => {
        if (res.data.nextStep) {
          nextStep(res.data.nextStep, res.data, res.data.resultPageJumpUrl);
        }
      })
      .catch((err) => {
        showToast(err.message);
      });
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

    if (urlData.failOpenInfo) {
      setDataObj(urlData.failOpenInfo);
      if (
        urlData.failOpenInfo &&
        urlData.failOpenInfo.bottomButton &&
        (urlData.failOpenInfo.bottomButton.positiveInfo ||
          urlData.failOpenInfo.bottomButton.negativeInfo)
      ) {
        setBtnData(
          urlData.failOpenInfo.bottomButton.positiveInfo ||
            urlData.failOpenInfo.bottomButton.negativeInfo,
        );
      }
    } else {
      getInfo();
    }
  }, []);

  // let first = true;
  const onBackClick = () => {
    ShuheAPI.interceptPageClose(true);
    track({
      behaviorName: '退出_点击',
      eventKey: EVENT_KEY.BACK_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
    ShuheAPI.interceptPageClose(false);
    jumpHome();
  };
  const onlineConsult = () => {
    jump('huanbei://onlineConsult');
  };

  return (
    <>
      {!device.weWebview && (
        <NavigationBar
          showBackIcon
          onBackClick={onBackClick}
          title="还享花"
          menus={[
            {
              label: '在线客服',
              onClick: onlineConsult,
            },
          ]}
        />
      )}
      {/* {JSON.stringify(dataObj)} */}
      {dataObj && (
        <div className="open-erroe">
          <div className="top-box">
            <img src={openError} />
            <p>{dataObj.statusTitle}</p>
          </div>
          <div className="line-box" />
          {dataObj.failedReason && dataObj.failedReason.length > 0 && (
            <div className="cause-box">
              <h3>失败原因</h3>
              {dataObj.failedReason &&
                dataObj.failedReason.map((item, index) => (
                  <p key={index}>{item?.key || item}</p>
                ))}
            </div>
          )}
          <div className="fixed-box">
            <p>温馨提示：{dataObj.statusDesc}</p>
            {btnData && (
              <button
                type="button"
                onClick={() => {
                  applyBtn(btnData);
                }}
              >
                {btnData.text}
              </button>
            )}
          </div>
        </div>
      )}
      {/* {isDialog && <Dialog dialogInfo={dialogInfo} />} */}
    </>
  );
};

export default App;
