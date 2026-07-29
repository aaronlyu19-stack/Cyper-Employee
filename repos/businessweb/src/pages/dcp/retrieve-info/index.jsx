import './style.less';

import device from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import React, { useEffect, useState } from 'react';

import { NavigationBar } from '@/components';
import { EVENT_TYPE } from '@/constant';
import PayBinding from '@/pages/dcp/components/payBinding';
import { copy, getUrlQueries, jump, jumpHome, useTrack } from '@/utils';

import errorImg from '../images/open-error.png';
import progressImg from '../images/progress.png';
import retrieveImg from '../images/retrieve.png';
import { getCacheFromLocal } from '../lib';
import { EVENT_KEY } from './constants';

// TEST code
// import modifyData from '../../../../mock/creditpay/dataCreditPay/account/debit/modify.json';
// const mockData = {
//   userName: '仙云',
//   userCardNumber: '6216 6962 0002 7805',
//   userPhone: '158 7095 8581',
//   ...modifyData,
// };

const RetrieveInfo = () => {
  const urlData =
    ShuheAPI.allParams()?.sh_bizParams ||
    ShuheAPI.getUrlParams() ||
    getUrlQueries(decodeURI(location.href));
  const { status } = urlData;
  const [dataObj, setDataObj] = useState();
  const [dataInfo, setDataInfo] = useState();

  const isSuccess = status === 'success';
  const isFailure = status === 'failure';
  const isProcessing = status === 'processing';

  const pageName = `还享花-更新预留信息-结果页_${
    isSuccess ? '更新成功' : '更新失败'
  }_H5`;
  const track = useTrack(pageName);

  useEffect(() => {
    const getCache = async () => {
      if (device.weWebview) {
        // 在微信小程序webview环境下设置导航栏title
        // 微信小程序会读取document.title作为导航栏标题
        document.title = '信息认证';
      }
      track({
        behaviorName: `⻚⾯曝光`,
        eventKey: isSuccess
          ? EVENT_KEY.PAGE_SUCCESS_EXPLOSURE
          : EVENT_KEY.PAGE_FAIL_EXPLOSURE,
        eventType: EVENT_TYPE.EXPLOSURE,
      });

      const cacheData = await getCacheFromLocal('retrieveInfo');
      setDataObj(cacheData);

      // TEST code
      // setDataObj(mockData);
    };

    getCache();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  useEffect(() => {
    if (dataObj && dataObj.jumpThirdButton) {
      const _dataInfo = {
        isTitle: dataObj.jumpThirdButton.bottomTipMark,
        isMark: dataObj.jumpThirdButton.bottomBtnMark,
        buttonData: dataObj.jumpThirdButton,
      };
      setDataInfo(_dataInfo);
    }
  }, [dataObj]);

  const copyCard = (card) => {
    copy(card, '卡号已复制');
  };
  const onBackClick = () => {
    track({
      behaviorName: `关闭_点击`,
      eventKey: isSuccess ? EVENT_KEY.SUCCESS_BACK_CLICK : EVENT_KEY.BACK_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
    ShuheAPI.interceptPageClose(true);
    ShuheAPI.interceptPageClose(false);
    jumpHome();
  };
  const onlineConsult = () => {
    track({ behaviorName: '在线客服' });
    jump('huanbei://onlineConsult');
  };
  const openUrl = () => {
    track({
      behaviorName: `重试_点击`,
      eventKey: EVENT_KEY.PAGE_BUTTON_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
    jump('huanbei://mPaaS/enjoyPayUpdateAccountInfo', dataObj);
  };

  const successView = () => {
    return (
      dataObj &&
      isSuccess && (
        <>
          {!device.weWebview && (
            <NavigationBar
              showBackIcon
              onBackClick={onBackClick}
              title="信息认证"
            />
          )}
          <div className="retrieve-info">
            <div className="top-box">
              <img src={retrieveImg} width="100%" alt="success" />
              <p className="p-title">{dataObj.statusTitle}</p>
              <p className="p-desc">{dataObj.statusDesc}</p>
            </div>
            <div className="hui-line" />
            <div className="user-info">
              <ul>
                {dataObj.explainInfo &&
                  dataObj.explainInfo.map((item) => (
                    <li>
                      <em>{item.key}</em>
                      <span>{item.value}</span>
                      {/* <span>{item.value.replace(/(.{4})/g, '$1&nbsp;')}</span> */}
                      {item.jumpName && (
                        <button
                          type="button"
                          onClick={() => {
                            copyCard(item.value);
                          }}
                        >
                          复制
                        </button>
                      )}
                    </li>
                  ))}
              </ul>
            </div>

            <PayBinding
              dataInfo={dataInfo}
              eventKey={EVENT_KEY}
              eventType={EVENT_TYPE}
              pageName={pageName}
            />
          </div>
        </>
      )
    );
  };

  const failureView = () => {
    return (
      dataObj &&
      isFailure && (
        <>
          {!device?.weWebview && (
            <NavigationBar
              showBackIcon
              onBackClick={onBackClick}
              title="信息认证"
              menus={[
                {
                  label: '在线客服',
                  onClick: onlineConsult,
                },
              ]}
            />
          )}
          <div className="retrieve-info">
            <div className="top-box">
              <img src={errorImg} width="100%" alt="error" />
              <p className="p-title">{dataObj.statusTitle}</p>
              <p className="p-desc">{dataObj.statusDesc}</p>
              <button type="button" className="btn" onClick={openUrl}>
                重试
              </button>
            </div>
          </div>
        </>
      )
    );
  };

  const processingView = () => {
    return (
      dataObj &&
      isProcessing && (
        <>
          {!device?.weWebview && (
            <NavigationBar
              showBackIcon
              onBackClick={onBackClick}
              title="信息认证"
              menus={[
                {
                  label: '在线客服',
                  onClick: onlineConsult,
                },
              ]}
            />
          )}
          <div className="retrieve-info">
            <div className="top-box">
              <img src={progressImg} width="100%" alt="progress" />
              <p className="p-title">{dataObj.statusTitle}</p>
              <p className="p-desc">{dataObj.statusDesc}</p>
            </div>
          </div>
        </>
      )
    );
  };

  const renderContent = () => {
    if (isSuccess) {
      return successView();
    }
    if (isFailure) {
      return failureView();
    }
    if (isProcessing) {
      return processingView();
    }

    return null;
  };

  return <>{renderContent()}</>;
};

export default RetrieveInfo;
